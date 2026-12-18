package ham.citybuildersim;

import ham.citybuildersim.ui.MapWaitBench;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;

/**
 * Proves that the map and pointer never wait for the Earth's file (MWT1, MWT2): a tile of the Earth's data in memory is handed over, and another
 * is read, while a third is in its read; the planet's picture is made when the view is about to need it, on a share of the cores; nothing
 * the screen or the month can want is held at the least priority; and the window's own thread reads nothing of the planet to draw or answer input.
 *
 * WHY THIS EXISTS. Jerus, 2026-11-30: the map froze for a minute at a time on a city of 700,000. The screen's thread was in
 * EarthData.blob()'s one lock - 110 s of 616 - behind nineteen threads of least priority reading the whole planet for a picture nobody had
 * asked for (docs/queue/MWT1-notes.md).
 *
 * THE TIMING. Every verdict is an order of events - this call came back while that thread was still in its read - and none a time: a
 * read is held (Gate) for as long as the check needs, however slow the machine. LIMIT_S is only how long a hang is waited for.
 *
 * WHAT THIS HAS TO PROVE:
 *   1. A tile that is kept is handed over, and another tile is read, while a thread is in a read; a thread that wants the tile being
 *      read waits for that reader, reads nothing itself, and has the same bytes.
 *   2. Every read's bytes are the file's, the LRU keeps its bound and its counts, and a tile is inflated once however many ask at once.
 *   3. A read that fails or is interrupted gives its tile up: the next that asks reads it, nobody is left waiting, and an interrupt
 *      shuts no handle of the file.
 *   4. Nothing of the Earth's that another thread may wait for is held at the least priority.
 *   5. The picture is made at the least priority, on a share of the cores once a city's map is open - one begun before gives its threads
 *      back - leaves no thread, and the month's ground is read past it.
 *   6. The deposits come back from the worker the same list, late, once, and never in another city.
 *   7. In the window: opening a city on Earth starts no picture until the zoom asks for it; the screen's thread reads nothing of the
 *      planet to draw the map, and draws while the worker and the picture are held; what comes late is drawn untouched.
 *   8. Complete pointer, offer and island answers match the old reads, including nonempty field sites, rings and type counts;
 *      their private world and geology reads hold no shared build monitor and keep the caller's priority outside cache locks.
 *   9. Input and cached redraws read no Earth file on FX; late answers belong only to the current point, city, month and card.
 *  10. A loaded replay keeps each island geometry through quick steps, a home-only month and a return to an earlier month.
 *  11. The land office's rows take the worker's type counts on every redraw a player reaches: a real click in the panel's form and in the wide form, and a real purchase;
 *      the screen's thread reads nothing of the file there, the rows say they read until the answer comes, and the office draws itself again with it.
 */
public final class MapWaitCheck {

    static final PrintStream out = System.out;
    static int fails;

    /** How long a call that should come back is waited for before it is a hang, seconds. */
    static final int LIMIT_S = 120;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.printf("%-112s %s%n", label, ok ? "OK" : "FAIL");
    }

    public static void main(String[] args) {
        try {
            sections();
        } catch (Throwable t) {
            t.printStackTrace(out);
            check("the check runs to its end (" + t + ")", false);
        }
        out.println(fails == 0 ? "ALL PASS" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);             // the window's thread would keep the JVM
    }

    private static void sections() throws Exception {
        byte[] fixture = EarthCheck.resource(EarthCheck.FIXTURE);
        check("fixture: the Earth's data is beside the classes", fixture != null);
        if (fixture == null) return;
        if (Boolean.getBoolean("mwt2.probe")) { pointerProbe(fixture); return; }
        reads(fixture);
        bytesAndCounts(fixture);
        failures(fixture);
        priorities(fixture);
        picture(fixture);
        deposits(fixture);
        window(fixture);
        pointerReads(fixture);
        pointerWindow(fixture);
        listedCardWindow(fixture);
        islandReplay(fixture);
        officeRows(fixture);
    }

    /* ----- the apparatus ----- */

    /** A tap on the file's reads: each noted with its thread, and those `hold` names stuck until it is let go, or failed. */
    static final class Gate implements EarthData.Tap {

        record Read(long pos, String thread, long id, int priority, String stack) { }

        private final List<Read> reads = Collections.synchronizedList(new ArrayList<>());
        private final Set<Thread> stuck = new HashSet<>();
        private volatile BiPredicate<Long, Thread> hold;
        /** Every place in the file that has been read, kept over clear(). */
        private final Set<Long> seen = Collections.synchronizedSet(new HashSet<>());
        /** What a read throws, asked after it is let go; null for a read that goes through. */
        volatile Callable<Throwable> fail;
        /** Whose reads are noted with where they came from: a thread's name. */
        volatile String traced;

        @Override public void reading(long pos, int len) throws IOException {
            Thread t = Thread.currentThread();
            String stack = "";
            if (t.getName().equals(traced)) {
                StringBuilder b = new StringBuilder();
                StackTraceElement[] at = t.getStackTrace();
                for (int i = 3; i < at.length && b.length() < 400; i++) if (at[i].getClassName().startsWith("ham.")) b.append(at[i].getFileName()).append(':').append(at[i].getLineNumber()).append(' ');
                stack = b.toString();
            }
            seen.add(pos);
            reads.add(new Read(pos, t.getName(), t.threadId(), t.getPriority(), stack));
            BiPredicate<Long, Thread> h = hold;
            if (h != null && h.test(pos, t)) {
                boolean interrupted = false;
                synchronized (this) {
                    stuck.add(t);
                    notifyAll();
                    while (hold == h) {
                        try {
                            wait();
                        } catch (InterruptedException e) {
                            interrupted = true;
                        }
                    }
                    stuck.remove(t);
                }
                if (interrupted) t.interrupt();
            }
            Callable<Throwable> f = fail;
            if (f != null) {
                Throwable e;
                try {
                    e = f.call();
                } catch (Exception x) {
                    throw new IllegalStateException(x);
                }
                if (e instanceof IOException io) throw io;
                if (e instanceof Error er) throw er;
            }
        }

        synchronized void hold(BiPredicate<Long, Thread> which) {
            hold = which;
            notifyAll();
        }

        void letGo() { hold(null); }

        /** Waits until `n` threads are stuck: false after LIMIT_S. */
        synchronized boolean stuck(int n) throws InterruptedException {
            long until = System.currentTimeMillis() + LIMIT_S * 1000L;
            while (stuck.size() < n) {
                long left = until - System.currentTimeMillis();
                if (left <= 0) return false;
                wait(left);
            }
            return true;
        }

        synchronized int stuckNow() { return stuck.size(); }

        synchronized List<Thread> stuckThreads() { return new ArrayList<>(stuck); }

        List<Read> reads() {
            synchronized (reads) { return new ArrayList<>(reads); }
        }

        long readsAt(long pos) { return reads().stream().filter(r -> r.pos == pos).count(); }

        void clear() { reads.clear(); }

        /** The places read so far. */
        Set<Long> seen() {
            synchronized (seen) { return new HashSet<>(seen); }
        }
    }

    /** A call on a thread of its own. */
    static final class Run<T> extends Thread {
        private final Callable<T> what;
        volatile T got;
        volatile Throwable threw;
        volatile boolean interruptedAfter;
        volatile int priorityAfter;

        Run(String name, int priority, Callable<T> what) {
            super(name);
            this.what = what;
            setDaemon(true);
            setPriority(priority);
        }

        @Override public void run() {
            try {
                got = what.call();
            } catch (Throwable t) {
                threw = t;
            }
            interruptedAfter = Thread.interrupted();
            priorityAfter = getPriority();
        }

        static <T> Run<T> start(String name, Callable<T> what) { return start(name, Thread.NORM_PRIORITY, what); }

        static <T> Run<T> start(String name, int priority, Callable<T> what) {
            Run<T> r = new Run<>(name, priority, what);
            r.start();
            return r;
        }

        /** Whether it came to its end, waited for LIMIT_S. */
        boolean ends() throws InterruptedException {
            join(LIMIT_S * 1000L);
            return !isAlive();
        }
    }

    /** Whether `t` comes to its end with `held` still stuck in its read: false the moment it is seen waiting for a lock `held` has. */
    static boolean endsWhileStuck(Thread t, Gate gate, Thread held) throws InterruptedException {
        long until = System.currentTimeMillis() + LIMIT_S * 1000L;
        while (t.isAlive()) {
            ThreadInfo i = ManagementFactory.getThreadMXBean().getThreadInfo(t.threadId());
            if (i != null && i.getThreadState() == Thread.State.BLOCKED && i.getLockOwnerId() == held.threadId()) return false;
            if (System.currentTimeMillis() > until) return false;
            t.join(5);
        }
        return gate.stuckThreads().contains(held);
    }

    /** Waits for something another thread will do: false after LIMIT_S. */
    static boolean until(BooleanSupplier what) throws InterruptedException {
        long until = System.currentTimeMillis() + LIMIT_S * 1000L;
        while (!what.getAsBoolean()) {
            if (System.currentTimeMillis() > until) return false;
            Thread.sleep(5);
        }
        return true;
    }

    /** Whether `t` waits for another thread: seen so, or stuck, or ended, before LIMIT_S - the first it comes to. */
    static boolean waits(Thread t, Gate gate) throws InterruptedException {
        until(() -> !t.isAlive() || t.getState() == Thread.State.WAITING || t.getState() == Thread.State.BLOCKED || gate.stuckThreads().contains(t));
        return t.isAlive() && !gate.stuckThreads().contains(t);
    }

    /** The tiles of a layer that hold a blob. */
    static List<Integer> blobs(EarthData d, String layer) {
        List<Integer> ids = new ArrayList<>();
        for (int i = 0; i < EarthData.TILES; i++) if (d.entry(layer, i) > 0) ids.add(i);
        return ids;
    }

    static long at(EarthData d, String layer, int i) { return d.layer(layer).offsets[i]; }

    static List<Thread> named(String name) {
        List<Thread> out = new ArrayList<>();
        for (Thread t : Thread.getAllStackTraces().keySet()) if (t.isAlive() && t.getName().equals(name)) out.add(t);
        return out;
    }

    /* =====================================================================
       1. A READ HOLDS NO OTHER'S
       ===================================================================== */

    static void reads(byte[] fixture) throws Exception {
        out.println("--- 1. a tile that is kept, and another that is not, are handed over while a third is in its read ---");
        EarthData plain = EarthData.of(fixture);
        Gate gate = new Gate();
        EarthData d = EarthData.of(fixture, EarthData.CACHE_BYTES, gate);
        List<Integer> sea = blobs(d, "sea");
        check("fixture: the data has four tiles of sea to read", sea.size() >= 4);
        int a = sea.get(0), b = sea.get(1), c = sea.get(2);
        byte[] kept = d.raw("sea", a);
        String id = d.identity();
        int before = d.inflations();
        long bytes = d.cachedBytes();
        long posB = at(d, "sea", b);
        gate.clear();
        gate.hold((pos, t) -> pos == posB);
        Run<byte[]> reader = Run.start("reader", () -> d.raw("sea", b));
        check("fixture: a thread is in the read of tile b", gate.stuck(1));
        Run<byte[]> hit = Run.start("hit", () -> d.raw("sea", a));
        check("a kept tile is handed over while that read runs, the bytes that were kept", endsWhileStuck(hit, gate, reader) && hit.got == kept);
        Run<byte[]> other = Run.start("other", () -> d.raw("sea", c));
        check("another tile is read while that read runs, the file's bytes", endsWhileStuck(other, gate, reader) && Arrays.equals(other.got, plain.raw("sea", c)));
        Run<String> whose = Run.start("identity", d::identity);
        check("the data's identity (the globe asks it every frame) is answered while that read runs", endsWhileStuck(whose, gate, reader) && id.equals(whose.got));
        Run<String> name = Run.start("name", d::fileName);
        check("...and its file's name", endsWhileStuck(name, gate, reader) && name.got != null);
        Run<Integer> count = Run.start("count", () -> d.inflations());
        Run<Long> held = Run.start("held", () -> d.cachedBytes());
        check("...and what it has inflated and keeps: the one tile more, b not yet among them",
                endsWhileStuck(count, gate, reader) && endsWhileStuck(held, gate, reader) && count.got == before + 1 && held.got > bytes);
        Run<byte[]> wants1 = Run.start("wants1", () -> d.raw("sea", b)), wants2 = Run.start("wants2", () -> d.raw("sea", b));
        boolean waiting = waits(wants1, gate) && waits(wants2, gate);
        check("two threads that want tile b itself wait for its reader and read nothing", waiting && gate.readsAt(posB) == 1);
        gate.letGo();
        check("the read let go, all three have the one array, the file's bytes",
                reader.ends() && wants1.ends() && wants2.ends() && reader.got != null && reader.got == wants1.got && reader.got == wants2.got && Arrays.equals(reader.got, plain.raw("sea", b)));
        check("tile b was read once and inflated once", gate.readsAt(posB) == 1 && d.inflations() == before + 2);

        // the world's own locks over a read: one thread building a world, one asking of a world that is built
        Gate g2 = new Gate();
        EarthData d2 = EarthData.of(fixture, 1 << 20, g2);
        String id2 = EarthTerrain.use(d2);
        World.Key built = World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, id2), fresh = World.Key.earth(LandmassCheck.SEED + 1, LandmassCheck.RLAT, LandmassCheck.RLON, id2);
        World w = World.of(built);
        byte[] ground = new byte[World.TILE * World.TILE], again = new byte[World.TILE * World.TILE];
        long tx = World.SIDE / World.TILE / 2, ty = tx;
        w.fieldsInCell(World.CELLS * World.CELLS / 2, Resource.IRON);
        w.tileTerrain(tx, ty, ground);
        g2.hold((pos, t) -> t.getName().equals("builder"));
        Run<Object> builder = Run.start("builder", () -> World.of(fresh).fieldsInCell(0, Resource.IRON));
        check("fixture: a thread is building another world of the same data, in a read", g2.stuck(1));
        Run<Object> month = Run.start("month", () -> { w.tileTerrain(tx, ty, again); return null; });
        check("a built world's ground is read meanwhile, the same ground", endsWhileStuck(month, g2, builder) && Arrays.equals(ground, again));
        g2.letGo();
        check("the builder comes to its end", builder.ends() && builder.threw == null);
    }

    /* =====================================================================
       2. THE BYTES, THE BOUND AND THE COUNTS
       ===================================================================== */

    static void bytesAndCounts(byte[] fixture) throws Exception {
        out.println("--- 2. every read's bytes are the file's, the bound and the counts as they were ---");
        EarthData plain = EarthData.of(fixture);
        List<String> layers = new ArrayList<>(List.of("sea", "lake", "landcover", EarthData.SLOPE));
        record Blob(String layer, int tile) { }
        List<Blob> all = new ArrayList<>();
        for (String l : layers) for (int i : blobs(plain, l)) all.add(new Blob(l, i));
        check("fixture: there are " + all.size() + " tiles to read, of " + layers.size() + " layers", all.size() >= 12);

        EarthData wide = EarthData.of(fixture, Long.MAX_VALUE);
        int threads = 8;
        AtomicInteger wrong = new AtomicInteger();
        CountDownLatch go = new CountDownLatch(1);
        List<Run<Object>> runs = new ArrayList<>();
        for (int k = 0; k < threads; k++) {
            int mine = k;
            runs.add(Run.start("wide-" + k, () -> {
                List<Blob> order = new ArrayList<>(all);
                Collections.shuffle(order, new Random(mine));
                go.await();
                for (Blob b : order) if (!Arrays.equals(wide.raw(b.layer, b.tile), plain.raw(b.layer, b.tile))) wrong.incrementAndGet();
                return null;
            }));
        }
        go.countDown();
        boolean ended = true;
        for (Run<Object> r : runs) ended &= r.ends() && r.threw == null;
        long sum = 0;
        for (Blob b : all) sum += plain.raw(b.layer, b.tile).length;
        check(threads + " threads over every tile, each in its own order, read the file's bytes", ended && wrong.get() == 0);
        check("...each tile inflated once: " + wide.inflations() + " of " + all.size() + ", their bytes kept", wide.inflations() == all.size() && wide.cachedBytes() == sum);

        long bound = 3L * plain.raw(all.get(0).layer, all.get(0).tile).length;
        EarthData tight = EarthData.of(fixture, bound);
        AtomicBoolean over = new AtomicBoolean();
        runs.clear();
        for (int k = 0; k < threads; k++) {
            int mine = k;
            runs.add(Run.start("tight-" + k, () -> {
                Random r = new Random(mine);
                for (int i = 0; i < 400; i++) {
                    Blob b = all.get(r.nextInt(all.size()));
                    if (!Arrays.equals(tight.raw(b.layer, b.tile), plain.raw(b.layer, b.tile))) wrong.incrementAndGet();
                    if (tight.cachedBytes() > bound) over.set(true);
                }
                return null;
            }));
        }
        ended = true;
        for (Run<Object> r : runs) ended &= r.ends() && r.threw == null;
        check("...and over a bound of three tiles, the file's bytes, the bound never passed (every blob is smaller than it)", ended && wrong.get() == 0 && !over.get());

        // one thread, a small bound: the order of reads an LRU gives, against one written out here
        EarthData one = EarthData.of(fixture, bound);
        java.util.LinkedHashMap<Blob, Integer> lru = new java.util.LinkedHashMap<>(16, 0.75f, true);
        long has = 0;
        int inflated = 0;
        boolean same = true;
        Random r = new Random(7);
        for (int i = 0; i < 2000; i++) {
            Blob b = all.get(r.nextInt(all.size()));
            int len = one.raw(b.layer, b.tile).length;
            if (lru.get(b) == null) {
                inflated++;
                lru.put(b, len);
                has += len;
                var it = lru.entrySet().iterator();
                while (has > bound && lru.size() > 1) {
                    var e = it.next();
                    if (e.getKey().equals(b)) break;
                    has -= e.getValue();
                    it.remove();
                }
            }
            same &= one.inflations() == inflated && one.cachedBytes() == has;
        }
        check("one thread's 2,000 reads inflate and keep, read for read, what the LRU rule gives (" + inflated + " inflations)", same);

        // off the file itself
        Path file = Files.createTempFile("mwt1-", ".bin");
        try {
            Files.write(file, fixture);
            EarthData f = EarthData.open(file, bound);
            runs.clear();
            for (int k = 0; k < threads; k++) {
                int mine = k;
                runs.add(Run.start("file-" + k, () -> {
                    Random q = new Random(mine);
                    for (int i = 0; i < 400; i++) {
                        Blob b = all.get(q.nextInt(all.size()));
                        if (!Arrays.equals(f.raw(b.layer, b.tile), plain.raw(b.layer, b.tile))) wrong.incrementAndGet();
                    }
                    return null;
                }));
            }
            ended = true;
            for (Run<Object> x : runs) ended &= x.ends() && x.threw == null;
            check(threads + " threads off one file on the disk read its bytes", ended && wrong.get() == 0);
            check("...its identity the same as in memory", f.identity().equals(plain.identity()));
            f.close();
            boolean shut = false;
            try {
                for (Blob b : all) f.raw(b.layer, b.tile);
            } catch (UncheckedIOException e) {
                shut = String.valueOf(e.getCause().getMessage()).endsWith("is closed");
            }
            check("a closed file reads no more, and says so", shut);
        } finally {
            Files.deleteIfExists(file);
        }
    }

    /* =====================================================================
       3. A READ THAT FAILS, A READ THAT IS INTERRUPTED
       ===================================================================== */

    static final class Broken extends Error {
        Broken() { super("a read that breaks", null, false, false); }
    }

    static void failures(byte[] fixture) throws Exception {
        out.println("--- 3. a read that fails or is interrupted gives its tile up ---");
        EarthData plain = EarthData.of(fixture);
        for (boolean error : new boolean[] { false, true }) {
            Gate gate = new Gate();
            EarthData d = EarthData.of(fixture, EarthData.CACHE_BYTES, gate);
            int b = blobs(d, "sea").get(1);
            long pos = at(d, "sea", b);
            AtomicInteger left = new AtomicInteger(1);
            gate.hold((p, t) -> p == pos);
            Run<byte[]> reader = Run.start("reader", () -> d.raw("sea", b));
            check("fixture: a thread is in the read", gate.stuck(1));
            Run<byte[]> w1 = Run.start("w1", () -> d.raw("sea", b)), w2 = Run.start("w2", () -> d.raw("sea", b));
            boolean waited = waits(w1, gate) && waits(w2, gate);
            gate.fail = () -> left.getAndDecrement() > 0 ? error ? new Broken() : new IOException("the disk does not answer") : null;
            gate.letGo();
            boolean ended = reader.ends() & w1.ends() & w2.ends();
            String what = error ? "an error" : "an IOException";
            check("a read that ends in " + what + " throws to its own thread", ended && (error ? reader.threw instanceof Broken : reader.threw instanceof UncheckedIOException));
            check("...and the two threads that waited for it have the tile, read once more between them",
                    waited && w1.threw == null && w2.threw == null && w1.got != null && w1.got == w2.got && Arrays.equals(w1.got, plain.raw("sea", b)) && gate.readsAt(pos) == 2 && d.inflations() == 1);
        }
        Gate gate = new Gate();
        EarthData d = EarthData.of(fixture, EarthData.CACHE_BYTES, gate);
        int b = blobs(d, "sea").get(1);
        gate.fail = () -> new IOException("the disk does not answer");
        List<Run<byte[]>> runs = new ArrayList<>();
        for (int k = 0; k < 6; k++) runs.add(Run.start("fails-" + k, () -> d.raw("sea", b)));
        boolean all = true;
        for (Run<byte[]> r : runs) all &= r.ends() && r.threw instanceof UncheckedIOException;
        check("a tile that will not read throws to each thread that asks, and leaves none waiting", all);
        gate.fail = null;
        Run<byte[]> will = Run.start("will", () -> d.raw("sea", b));
        check("...and is read when it will", will.ends() && Arrays.equals(will.got, plain.raw("sea", b)) && d.inflations() == 1);

        int e = blobs(d, "sea").get(2);
        long posE = at(d, "sea", e);
        gate.hold((p, t) -> p == posE);
        Run<byte[]> reader = Run.start("reader", () -> d.raw("sea", e));
        check("fixture: a thread is in a read", gate.stuck(1));
        Run<byte[]> waiter = Run.start("waiter", () -> d.raw("sea", e));
        boolean waited = waits(waiter, gate);
        waiter.interrupt();
        reader.interrupt();
        until(() -> !waiter.isInterrupted() && !reader.isInterrupted());        // each has taken it and waits on
        gate.letGo();
        check("a thread interrupted as it waits for a tile, and the thread interrupted as it reads it, have it, and their interrupts after",
                waited && reader.ends() && waiter.ends() && waiter.got != null && waiter.got == reader.got && waiter.interruptedAfter && reader.interruptedAfter);

        Path file = Files.createTempFile("mwt1-", ".bin");
        try {
            Files.write(file, fixture);
            List<Integer> sea = blobs(plain, "sea");
            Gate tap = new Gate();
            EarthData f = EarthData.open(file, 1, tap);
            Run<byte[]> cut = Run.start("interrupted", () -> {
                Thread.currentThread().interrupt();
                return f.raw("sea", sea.get(0));
            });
            check("a thread that is interrupted reads its tile off the file, and is interrupted still", cut.ends() && cut.threw == null && Arrays.equals(cut.got, plain.raw("sea", sea.get(0))) && cut.interruptedAfter);
            Run<byte[]> after = Run.start("after", () -> f.raw("sea", sea.get(1)));
            check("...and the file is read after it by any other: an interrupt does not shut the Earth", after.ends() && after.threw == null && Arrays.equals(after.got, plain.raw("sea", sea.get(1))));
            AtomicInteger wrong = new AtomicInteger();
            AtomicBoolean stop = new AtomicBoolean();
            Run<Object> loop = Run.start("loop", () -> {
                for (int i = 0; i < 500; i++) if (!Arrays.equals(f.raw("sea", sea.get(i % sea.size())), plain.raw("sea", sea.get(i % sea.size())))) wrong.incrementAndGet();
                return null;
            });
            Run<Object> hits = Run.start("hits", () -> {
                while (!stop.get()) {
                    loop.interrupt();
                    Thread.sleep(1);
                }
                return null;
            });
            boolean ended = loop.ends();
            stop.set(true);
            check("500 reads of a thread interrupted all the while are the file's bytes", ended && hits.ends() && loop.threw == null && wrong.get() == 0);
            check("...off the one handle there was (" + f.openedForTest() + " opened): an interrupt shuts none, so who interrupts - the screen's thread, a hover's quote - waits for no read of the disk", f.openedForTest() == 1);
            tap.hold((pos, t) -> t.getName().equals("in the file"));
            Run<byte[]> in = Run.start("in the file", () -> f.raw("sea", sea.get(0)));
            check("fixture: a thread is in a read of the file, held", sea.size() > 4 && tap.stuck(1));
            Run<byte[]> by = Run.start("by it", () -> f.raw("sea", sea.get(1)));
            check("another's read of the file goes by it, on a handle of its own", endsWhileStuck(by, tap, in) && Arrays.equals(by.got, plain.raw("sea", sea.get(1))) && f.openedForTest() == 2);
            in.interrupt();
            tap.letGo();
            check("the one held, interrupted where it was, has its tile and its interrupt, and its handle is there for the next", in.ends() && in.threw == null && Arrays.equals(in.got, plain.raw("sea", sea.get(0))) && in.interruptedAfter
                    && Arrays.equals(f.raw("sea", sea.get(2)), plain.raw("sea", sea.get(2))) && f.openedForTest() == 2);
            // the file changed under the game: a handle opened later is not of it
            tap.hold((pos, t) -> t.getName().startsWith("in the file"));
            Run<byte[]> in1 = Run.start("in the file, one", () -> f.raw("sea", sea.get(0))), in2 = Run.start("in the file, another", () -> f.raw("sea", sea.get(1)));
            check("fixture: both handles are in reads, held", tap.stuck(2) && f.openedForTest() == 2);
            Files.write(file, new byte[] { 1 }, StandardOpenOption.APPEND);
            Run<Object> third = Run.start("a third", () -> f.raw("sea", sea.get(3)));
            check("a file changed under the game is refused where it would be opened again, not read half of each",
                    third.ends() && third.threw instanceof UncheckedIOException u && String.valueOf(u.getCause().getMessage()).contains("not the file that was opened"));
            tap.letGo();
            check("...and the handles that were open of it read on", in1.ends() && in2.ends() && in1.threw == null && in2.threw == null);
            f.close();
        } finally {
            Files.deleteIfExists(file);
        }
    }

    /* =====================================================================
       4. NOTHING HELD AT THE LEAST PRIORITY
       ===================================================================== */

    /** A key that stands still as it is kept, until told. */
    record Slow(int n, CountDownLatch in, CountDownLatch go) {
        @Override public int hashCode() { return n; }

        @Override public boolean equals(Object o) {
            if (Thread.currentThread().getName().equals("keeps")) {
                in.countDown();
                try {
                    go.await();
                } catch (InterruptedException e) {
                    throw new IllegalStateException(e);
                }
            }
            return o instanceof Slow s && s.n == n;
        }
    }

    /** A key that says what priority it is asked at. */
    record Probe(int n, List<Integer> seen) {
        @Override public int hashCode() {
            seen.add(Thread.currentThread().getPriority());
            return n;
        }

        @Override public boolean equals(Object o) { return o instanceof Probe p && p.n == n; }
    }

    /** The priority a thread of least priority waits at for a lock somebody holds, which is the one it would hold it at; -1 where it never came to it. */
    static int waitsAt(Object lock, Callable<Object> what) throws Exception {
        Run<Object> r;
        int p = -1;
        synchronized (lock) {
            r = Run.start("waits for a lock", Thread.MIN_PRIORITY, what);
            if (until(() -> r.getState() == Thread.State.BLOCKED)) p = r.getPriority();
        }
        return r.ends() && r.threw == null && r.priorityAfter == Thread.MIN_PRIORITY ? p : -1;
    }

    private static java.lang.reflect.Field field(Class<?> of, String name) throws Exception {
        java.lang.reflect.Field f = of.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    static void priorities(byte[] fixture) throws Exception {
        out.println("--- 4. nothing of the Earth's is held at the least priority ---");
        Gate gate = new Gate();
        EarthData d = EarthData.of(fixture, 1 << 20, gate);
        List<Integer> sea = blobs(d, "sea");
        gate.clear();
        Run<Object> least = Run.start("least", Thread.MIN_PRIORITY, () -> {
            for (int i : sea) d.raw("sea", i);
            return null;
        });
        check("a thread of least priority that reads tiles nobody else wants reads them at its own (" + sea.size() + "): a land quote stays out of the frame's way (WN5d)",
                least.ends() && least.threw == null && gate.reads().size() == sea.size() && gate.reads().stream().allMatch(r -> r.priority == Thread.MIN_PRIORITY));
        check("...and is of least priority after", least.priorityAfter == Thread.MIN_PRIORITY);
        gate.clear();
        Run<Object> locks = Run.start("locks", Thread.MIN_PRIORITY, () -> {
            d.identity();
            return null;
        });
        check("what it reads under a lock of the Earth's it reads at normal priority", locks.ends() && locks.threw == null && !gate.reads().isEmpty()
                && gate.reads().stream().allMatch(r -> r.priority >= Thread.NORM_PRIORITY) && locks.priorityAfter == Thread.MIN_PRIORITY);

        // the tile it is in wanted by others
        EarthData e = EarthData.of(fixture, 1 << 20, gate);
        int tile = sea.get(0);
        gate.hold((pos, t) -> t.getName().equals("quote"));
        Run<byte[]> quote = Run.start("quote", Thread.MIN_PRIORITY, () -> e.raw("sea", tile));
        check("fixture: a thread of least priority is in a tile's read, held", gate.stuck(1) && quote.getPriority() == Thread.MIN_PRIORITY);
        Run<byte[]> quote2 = Run.start("quote 2", Thread.MIN_PRIORITY, () -> e.raw("sea", tile));
        check("another of least priority that waits for it leaves it where it is", until(() -> quote2.getState() == Thread.State.WAITING) && quote.getPriority() == Thread.MIN_PRIORITY);
        Run<byte[]> screen = Run.start("screen", () -> e.raw("sea", tile));
        check("one of normal priority that waits for it lifts it to its own", until(() -> quote.getPriority() == Thread.NORM_PRIORITY));
        gate.letGo();
        check("...until the tile is read, and no longer", quote.ends() && quote2.ends() && screen.ends() && quote.threw == null && screen.threw == null && Arrays.equals(screen.got, quote.got)
                && quote.priorityAfter == Thread.MIN_PRIORITY && quote2.priorityAfter == Thread.MIN_PRIORITY);

        List<Integer> kept = Collections.synchronizedList(new ArrayList<>()), asked = Collections.synchronizedList(new ArrayList<>());
        EarthMemory<Object, String> memory = new EarthMemory<>(16, 4);
        Run<Object> asks = Run.start("asks", Thread.MIN_PRIORITY, () -> {
            for (int i = 0; i < 8; i++) {
                memory.put(new Probe(i, kept), "thing " + i);
                memory.get(new Probe(i, asked));
            }
            return null;
        });
        check("the Earth's memories are kept in at normal priority, whoever asks (" + kept.size() + " keeps)", asks.ends() && asks.threw == null && kept.size() >= 8
                && kept.stream().allMatch(p -> p >= Thread.NORM_PRIORITY) && asks.priorityAfter == Thread.MIN_PRIORITY);
        check("...and looked up at the asker's own, for it takes no lock (" + asked.size() + " looks)", asked.size() >= 8 && asked.stream().allMatch(p -> p == Thread.MIN_PRIORITY));
        check("...and keep the last four asked for", memory.get(new Probe(7, asked)) != null && memory.get(new Probe(4, asked)) != null && memory.get(new Probe(3, asked)) == null);
        memory.get(new Probe(4, asked));
        memory.put(new Probe(8, kept), "thing 8");
        check("...an asking being an asking", memory.get(new Probe(4, asked)) != null && memory.get(new Probe(5, asked)) == null);
        CountDownLatch part = new CountDownLatch(1), go = new CountDownLatch(1);
        Run<Object> keeps = Run.start("keeps", Thread.MIN_PRIORITY, () -> { memory.put(new Slow(8, part, go), "thing 8 again"); return null; });
        check("fixture: a thread is part-way through keeping a thing, held", part.await(LIMIT_S, TimeUnit.SECONDS));
        Run<String> looks8 = Run.start("looks", () -> memory.get(new Probe(8, asked)));
        check("...and a look-up in the same place comes back", looks8.ends() && "thing 8".equals(looks8.got) && keeps.isAlive());
        go.countDown();
        check("...and then it has kept it", keeps.ends() && keeps.threw == null);

        Run<Object> high = Run.start("high", Thread.MAX_PRIORITY, () -> { EarthMemory.backTo(EarthMemory.ceiling()); return null; });
        check("a thread over normal priority keeps its own", high.ends() && high.priorityAfter == Thread.MAX_PRIORITY);

        String id = EarthTerrain.use(d);
        World.Key site = World.Key.earth(LandmassCheck.SEED + 100, LandmassCheck.RLAT, LandmassCheck.RLON, id);
        Map<String, Integer> at = new java.util.TreeMap<>();
        at.put("the worlds made from a seed", waitsAt(field(World.class, "KEPT").get(null), () -> World.of(LandmassCheck.SEED + 101)));
        at.put("the worlds kept of the Earth's", waitsAt(field(World.class, "KEPT_EARTH").get(null), () -> World.of(site)));
        at.put("the Earth's files in use", waitsAt(field(EarthTerrain.class, "SOURCES").get(null), () -> EarthTerrain.use(d)));
        Class<?> shares = Class.forName("ham.citybuildersim.EarthTerrain$FarShares");
        java.lang.reflect.Method sharesOf = shares.getDeclaredMethod("of", EarthData.class);
        sharesOf.setAccessible(true);
        at.put("the far slopes", waitsAt(field(shares, "OF").get(null), () -> sharesOf.invoke(null, d)));
        at.put("the geologies", waitsAt(field(Geology.class, "OF").get(null), () -> Geology.of(d)));
        Object pictures = field(GlobePicture.class, "KEPT").get(null);
        at.put("the pictures, the frame's asking", waitsAt(pictures, () -> GlobePicture.best(d)));
        at.put("the pictures, whether one is being made", waitsAt(pictures, () -> GlobePicture.making(d)));
        check("a thread of least priority waits for each of the Earth's locks, and holds it, at normal priority: " + at, at.size() == 7 && at.values().stream().allMatch(p -> p == Thread.NORM_PRIORITY));

        EarthTerrain terrain = World.of(site).earthTerrain();
        List<Integer> resolves = Collections.synchronizedList(new ArrayList<>()), nears = Collections.synchronizedList(new ArrayList<>());
        field(EarthTerrain.class, "resolved").set(terrain, new Puts<Integer>(resolves));
        field(EarthTerrain.class, "idsKept").set(terrain, new Puts<int[]>(nears));
        Run<Object> lands = Run.start("lands", Thread.MIN_PRIORITY, () -> {
            long mid = World.SIDE / World.TILE / 2;
            for (int k = 0; k < 40; k++) terrain.idsNear(mid + k, mid);
            int cpd = d.landmassCellsPerDegree();
            long g = Math.round((LandmassCheck.RLAT + 90) * cpd), c = Math.round((LandmassCheck.RLON + 180) * cpd);
            for (int k = 0; k < 4 * cpd && resolves.isEmpty(); k++) terrain.resolvedCell(g, c - k);
            return null;
        });
        boolean kept2 = lands.ends();
        check("its two memories of landmasses are kept in at normal priority (" + resolves.size() + " and " + nears.size() + " keeps)", kept2 && lands.threw == null && !resolves.isEmpty() && !nears.isEmpty()
                && resolves.stream().allMatch(p -> p == Thread.NORM_PRIORITY) && nears.stream().allMatch(p -> p == Thread.NORM_PRIORITY) && lands.priorityAfter == Thread.MIN_PRIORITY);

        Gate in = new Gate();
        EarthData fresh = EarthData.of(fixture, 1, in);
        World w = World.of(World.Key.earth(LandmassCheck.SEED + 102, LandmassCheck.RLAT, LandmassCheck.RLON, EarthTerrain.use(fresh)));
        Geology.of(fresh);        // made under a lock of its own: what is held below is the world's
        in.hold((pos, t) -> t.getName().equals("builds") && building(t));
        Run<Object> builds = Run.start("builds", Thread.MIN_PRIORITY, () -> w.fieldsInCell(0, Resource.IRON));
        check("fixture: a thread of least priority is building a world, held in a read under the world's lock", in.stuck(1) && building(builds));
        check("...at normal priority", builds.getPriority() == Thread.NORM_PRIORITY);
        in.letGo();
        check("...and of least priority after", builds.ends() && builds.threw == null && builds.priorityAfter == Thread.MIN_PRIORITY);
    }

    /** A memory that says what priority it is kept in at. */
    static final class Puts<V> extends java.util.concurrent.ConcurrentHashMap<Long, V> {
        private final transient List<Integer> at;

        Puts(List<Integer> at) { this.at = at; }

        @Override public V put(Long key, V thing) {
            at.add(Thread.currentThread().getPriority());
            return super.put(key, thing);
        }
    }

    /** Whether a thread is in a world's cells pass, which is made under the world's lock. */
    private static boolean building(Thread t) {
        for (StackTraceElement e : t.getStackTrace()) if (e.getMethodName().equals("cellsPass")) return true;
        return false;
    }

    /* =====================================================================
       5. THE PICTURE
       ===================================================================== */

    static void picture(byte[] fixture) throws Exception {
        out.println("--- 5. the planet's picture: a share of the cores, no thread left, the month's ground read past it ---");
        // the threads a making uses, told to use fewer while it runs
        AtomicInteger may = new AtomicInteger(6);
        CountDownLatch go = new CountDownLatch(1), all = new CountDownLatch(6);
        Set<Thread> late = Collections.synchronizedSet(new HashSet<>());
        AtomicInteger ran = new AtomicInteger(), low = new AtomicInteger();
        List<Runnable> jobs = new ArrayList<>();
        for (int j = 0; j < 18; j++) {
            int job = j;
            jobs.add(() -> {
                ran.incrementAndGet();
                if (Thread.currentThread().getPriority() == Thread.MIN_PRIORITY) low.incrementAndGet();
                if (job < 6) {
                    all.countDown();
                    try {
                        go.await();
                    } catch (InterruptedException e) {
                        throw new IllegalStateException(e);
                    }
                } else {
                    late.add(Thread.currentThread());
                    try {
                        Thread.sleep(50);        // for the others to come, were they let
                    } catch (InterruptedException e) {
                        throw new IllegalStateException(e);
                    }
                }
            });
        }
        Run<Object> making = Run.start("making", () -> { GlobePicture.run(jobs, may::get); return null; });
        boolean six = all.await(LIMIT_S, java.util.concurrent.TimeUnit.SECONDS);
        may.set(2);
        go.countDown();
        boolean madeAll = making.ends();
        check("a making on six threads, told to use two, goes on with two at most (" + late.size() + ") and makes every band, at the least priority",
                madeAll && low.get() == 18 && six && making.threw == null && ran.get() == 18 && late.size() <= 2 && !late.isEmpty());
        // a picture's own bands, begun on more threads than the laptop's twenty cores need, and a city opened then
        int many = 20, left = 5;
        EarthData own = EarthData.of(fixture);
        byte[] made = new byte[360 * 5 * 180 * 5];
        List<Runnable> bands = GlobePicture.jobs(new EarthTerrain(World.Key.earth(0, 0, 0, EarthTerrain.use(own))), GlobePicture.FIRST_ARCMIN, GlobePicture.BAND_DEG, made), watched = new ArrayList<>();
        AtomicInteger may20 = new AtomicInteger(many), first = new AtomicInteger();
        CountDownLatch began = new CountDownLatch(many), opened = new CountDownLatch(1);
        Set<Thread> after = Collections.synchronizedSet(new HashSet<>());
        for (Runnable band : bands) {
            watched.add(() -> {
                if (first.incrementAndGet() <= many) {
                    began.countDown();
                    try {
                        opened.await();
                    } catch (InterruptedException e) {
                        throw new IllegalStateException(e);
                    }
                } else {
                    after.add(Thread.currentThread());
                }
                band.run();
            });
        }
        Run<Object> begunOnMany = Run.start("making", () -> { GlobePicture.run(watched, may20::get); return null; });
        check("fixture: a picture begun on " + many + " threads has each in a band of its own", began.await(LIMIT_S, TimeUnit.SECONDS));
        may20.set(left);
        opened.countDown();
        boolean whole = begunOnMany.ends();
        check("the city opened then, all but " + left + " are given back at the end of the band they are in, and " + left + " at most (" + after.size() + ") make the rest: " + many + " of " + bands.size() + " bands were begun",
                whole && begunOnMany.threw == null && first.get() == bands.size() && !after.isEmpty() && after.size() <= left && many * 8 <= bands.size());
        byte[] wide = new byte[made.length];
        GlobePicture.run(GlobePicture.jobs(new EarthTerrain(World.Key.earth(0, 0, 0, EarthTerrain.use(own))), GlobePicture.FIRST_ARCMIN, 10, wide), () -> 4);
        check("...and the picture is the one made in bands of ten degrees, texel for texel", Arrays.equals(made, wide));

        AtomicInteger begun = new AtomicInteger();
        List<Runnable> bad = new ArrayList<>();
        for (int j = 0; j < 400; j++) {
            int job = j;
            bad.add(() -> {
                begun.incrementAndGet();
                if (job == 3) throw new UncheckedIOException(new IOException("the disk does not answer"));
                try {
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
        Run<Object> fails = Run.start("failing", () -> { GlobePicture.run(bad, () -> 4); return null; });
        check("a making whose band fails throws and leaves no thread of its own", fails.ends() && fails.threw != null && until(() -> named("globe-picture").isEmpty()));

        check("before any city's map the picture has every core", GlobePicture.threads() == GlobePicture.cores());
        GlobePicture.inPlay();
        int share = Math.max(1, GlobePicture.cores() / GlobePicture.PLAY_CORES_SHARE);
        check("with a city's map open it has a share of them: " + share + " of " + GlobePicture.cores(), GlobePicture.threads() == share);

        Gate gate = new Gate();
        EarthData d = EarthData.of(fixture, 1 << 20, gate);
        String id = EarthTerrain.use(d);
        World.Key key = World.Key.earth(LandmassCheck.SEED + 7, LandmassCheck.RLAT, LandmassCheck.RLON, id);
        World w = World.of(key);
        long tx = World.SIDE / World.TILE / 2, ty = tx;
        byte[] ground = new byte[World.TILE * World.TILE], again = new byte[World.TILE * World.TILE];
        w.fieldsInCell(World.CELLS * World.CELLS / 2, Resource.IRON);
        w.tileTerrain(tx, ty, ground);
        AtomicInteger told = new AtomicInteger(), toldLow = new AtomicInteger();
        gate.hold((pos, t) -> t.getName().equals("globe-picture"));
        Run<Object> asks = Run.start("asks", () -> {
            GlobePicture.prepare(d, () -> {
                if (Thread.currentThread().getPriority() < Thread.NORM_PRIORITY) toldLow.incrementAndGet();
                told.incrementAndGet();
            });
            return null;
        });
        check("fixture: the picture's threads are in their reads", gate.stuck(1));
        check("...and who asked for it waits for none of it", asks.ends() && asks.threw == null && gate.stuckNow() > 0);
        until(() -> gate.stuckNow() >= share);
        List<Thread> threads = named("globe-picture");
        check("no more than a share of the cores are at it, and one that waits for them (" + threads.size() + ")", threads.size() <= share + 1 && gate.stuckNow() <= share);
        List<Thread> askers = threads.stream().filter(t -> Arrays.stream(t.getStackTrace()).anyMatch(e -> e.getMethodName().contains("prepare"))).toList();
        check("...each in its read at the least priority, for none is waited for, and the one that waits for them too: beside the clock and the screen as it was",
                gate.stuckThreads().stream().allMatch(t -> t.getPriority() == Thread.MIN_PRIORITY) && askers.size() == 1 && askers.get(0).getPriority() == Thread.MIN_PRIORITY);
        Thread held = gate.stuckThreads().get(0);
        Run<Object> month = Run.start("month", () -> { w.tileTerrain(tx, ty, again); return null; });
        check("the month's ground, its tiles let go by the LRU, is read while the picture's reads are held", endsWhileStuck(month, gate, held) && Arrays.equals(ground, again));
        Run<GlobePicture> best = Run.start("best", () -> GlobePicture.best(d));
        check("...and the globe's frame asks for the picture and has none yet", endsWhileStuck(best, gate, held) && best.got == null && best.threw == null);
        gate.letGo();
        check("let go, the picture is made and its askers told of each, at normal priority", until(() -> told.get() == 2) && toldLow.get() == 0 && GlobePicture.best(d) != null && GlobePicture.best(d).arcmin() == GlobePicture.ARCMIN);
        check("no thread of it is left", until(() -> named("globe-picture").isEmpty()));
        GlobePicture alone = GlobePicture.make(EarthData.of(fixture), GlobePicture.FIRST_ARCMIN, 1);
        GlobePicture shared = GlobePicture.make(EarthData.of(fixture), GlobePicture.FIRST_ARCMIN, 5);
        check("the picture made on five threads is the one made on one, texel for texel", Arrays.equals(alone.texels(), shared.texels()));
    }

    /* =====================================================================
       6. THE DEPOSITS
       ===================================================================== */

    /** An Away whose reads run when the check says. */
    static final class Later implements DepositMarks.Away {
        record Job(Runnable world, Runnable back) { }
        final Deque<Job> jobs = new ArrayDeque<>();
        int asked;

        @Override public void read(Runnable world, Runnable back) {
            asked++;
            jobs.add(new Job(world, back));
        }

        /** The oldest read run on another thread, and handed back on this one. */
        boolean one() throws Exception {
            Job j = jobs.poll();
            Run<Object> r = Run.start("city-map", () -> { j.world.run(); return null; });
            boolean ended = r.ends();
            j.back.run();
            return ended && r.threw == null;
        }
    }

    static void deposits(byte[] fixture) throws Exception {
        out.println("--- 6. the deposits from the worker: the same list, late, once, and never in another city ---");
        String id = EarthTerrain.use(EarthData.of(fixture));
        LandmassCheck.City city = new LandmassCheck.City("mwt1-a", World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, id), 0);
        LandmassCheck.City other = new LandmassCheck.City("mwt1-b", World.Key.earth(LandmassCheck.SEED + 3, LandmassCheck.RLAT, LandmassCheck.RLON, id), 0);
        LandmassCheck.City twin = new LandmassCheck.City("mwt1-c", World.Key.earth(LandmassCheck.SEED, LandmassCheck.RLAT, LandmassCheck.RLON, id), 0);
        CityLand land = city.g.getCityLand(), land2 = other.g.getCityLand(), land3 = twin.g.getCityLand();
        MapFrame f = new MapFrame(MapTiles.DESIGN_W, MapTiles.DESIGN_H);
        f.set(land.siteX(), land.siteY(), f.width() / (4.0 * World.CELL));
        List<Deposit> want = new DepositMarks.Search().forView(land, 1, f);
        check("fixture: the view holds deposits (" + want.size() + "), and is the far view's", !want.isEmpty() && f.level() == MapFrame.FAR);

        Later away = new Later();
        DepositMarks.Search s = new DepositMarks.Search();
        List<Deposit> first = s.forView(land, 1, f, away);
        check("a search whose cells are not in hand answers at once with none, and asks for them once however often it is drawn",
                first.isEmpty() && s.forView(land, 1, f, away).isEmpty() && s.forView(land, 1, f, away).isEmpty() && away.asked == 1);
        check("they come back and the view has what a search on the spot has, deposit for deposit", away.one() && s.forView(land, 1, f, away).equals(want) && s.searches() == 1);
        check("the land's key moving - a month, a purchase - asks the world for nothing, and finds them again", s.forView(land, 2, f, away).equals(want) && away.asked == 1 && s.searches() == 2);
        MapFrame g = new MapFrame(MapTiles.DESIGN_W, MapTiles.DESIGN_H), h = new MapFrame(MapTiles.DESIGN_W, MapTiles.DESIGN_H);
        g.set(f.centreX() + 10.0 * World.CELL, f.centreY(), f.scale());
        h.set(f.centreX() + 20.0 * World.CELL, f.centreY(), f.scale());
        check("a view that leaves the box draws what was found last while it asks", s.forView(land, 2, g, away).equals(want) && away.asked == 2);
        check("...and one that leaves it again before that is read asks again", s.forView(land, 2, h, away).equals(want) && away.asked == 3);
        away.one();
        check("the read it no longer wants changes nothing when it comes: what was in hand is, for the view it was found for", s.forView(land, 2, h, away).equals(want)
                && s.forView(land, 2, f, away).equals(want) && s.forView(land, 2, h, away).equals(want) && away.asked == 3);
        check("...and the one it does is what it draws", away.one() && s.forView(land, 2, h, away).equals(new DepositMarks.Search().forView(land, 2, h)) && away.asked == 3);

        // a move that loads before it runs (CM1): every view's cells in hand before it, and none asked for while it runs
        DepositMarks.Search m = new DepositMarks.Search();
        Later a6 = new Later();
        MapFrame k2 = new MapFrame(MapTiles.DESIGN_W, MapTiles.DESIGN_H), between = new MapFrame(MapTiles.DESIGN_W, MapTiles.DESIGN_H);
        k2.set(f.centreX() + 6.0 * World.CELL, f.centreY(), f.scale());
        between.set(f.centreX() + 3.0 * World.CELL, f.centreY(), f.scale());
        m.pin(true);
        boolean away1 = m.loaded(land, 1, f, a6), away2 = m.loaded(land, 1, k2, a6), away3 = m.loaded(land, 1, f, a6);
        check("a move's load asks for each view's cells once, the second's over the first's", !away1 && !away2 && !away3 && a6.asked == 2);
        check("...and both come", a6.one() && a6.one() && m.loaded(land, 1, f, a6) && m.loaded(land, 1, k2, a6));
        boolean same = m.loaded(land, 1, between, a6);
        for (MapFrame v : List.of(f, k2, between, f)) same &= m.forView(land, 2, v, a6).equals(new DepositMarks.Search().forView(land, 2, v));
        check("...and the move draws every view's deposits, one between the two with them, and asks for nothing", same && a6.asked == 2);
        m.pin(false);
        check("the move over, the cells last read alone are held", m.loaded(land, 1, k2, a6) && a6.asked == 2 && !m.loaded(land, 1, f, a6) && a6.asked == 3);

        // two cities, a load
        DepositMarks.Search t = new DepositMarks.Search();
        Later a2 = new Later();
        t.forView(land, 1, f, a2);
        t.forget();                                                  // another city, its land on another world, with the first's read out
        List<Deposit> none = t.forView(land2, 1, f, a2);
        a2.one();
        check("another city opened over a read in flight draws none of the first city's, then or when it comes",
                none.isEmpty() && t.forView(land2, 1, f, a2).isEmpty() && a2.asked == 2);
        check("...and its own when they come", a2.one() && t.forView(land2, 1, f, a2).equals(new DepositMarks.Search().forView(land2, 1, f)));
        check("back in the first city, found again and not the other's", t.forView(land, 1, f, a2).isEmpty() && a2.asked == 3 && a2.one() && t.forView(land, 1, f, a2).equals(want));
        check("a second city on the same world asks the world for nothing - its cells are the world's", t.forView(land3, 1, f, a2).equals(new DepositMarks.Search().forView(land3, 1, f)) && a2.asked == 3);
        t.forget();
        check("a replay's step, which forgets the search, keeps the world's cells in hand", t.forView(land, 5, f, a2).equals(want) && a2.asked == 3);
        Later a5 = new Later();
        DepositMarks.Search steps = new DepositMarks.Search();
        for (int k = 0; k < 5; k++) {
            steps.forView(land, k, f, a5);
            steps.forget();
        }
        boolean came = a5.one();
        check("...and a step while they are being read asks no more, and has them when they come", came && a5.asked == 1 && steps.forView(land, 9, f, a5).equals(want));

        // a city that holds ground under the old world
        DepositMarks.Search old = new DepositMarks.Search();
        Later a3 = new Later();
        old.forView(land, 1, f, a3);
        a3.one();
        old.forView(land, 1, f, a3);
        land.setOldWorldHoldings(1);
        List<Deposit> oldWant = new DepositMarks.Search().forView(land, 2, f);
        old.forView(land, 2, f, a3);
        check("a city holding ground under the old world asks for that world's fields too, and sees what it saw (" + oldWant.size() + ")",
                a3.asked == 2 && a3.one() && old.forView(land, 2, f, a3).equals(oldWant));
        land.setOldWorldHoldings(0);

        // a read that fails
        DepositMarks.Search bad = new DepositMarks.Search();
        int[] asks = { 0 };
        DepositMarks.Away breaks = (world, back) -> { asks[0]++; back.run(); };
        for (int k = 0; k < 5; k++) bad.forView(land, 1, f, breaks);
        boolean onceOnly = asks[0] == 1;
        bad.forView(land, 2, f, breaks);
        check("a read that fails is not asked for every frame, and is asked again when the land's key moves", onceOnly && asks[0] == 2 && bad.forView(land, 2, f).equals(want));

        // the dots of the middle views
        double r = LandMap.offersReach(land, city.g.getLandManager().getMarket()) + 1, ox = land.siteX() + 0.5, oy = land.siteY() + 0.5;
        for (int most : new int[] { 4000, 3 }) {
            List<Deposit> dots = new ArrayList<>();
            for (Resource res : Resource.values()) if (res.inFields() && dots.size() < most) dots.addAll(LandMap.fieldsIn(land, res, ox - r, oy - r, ox + r, oy + r, most - dots.size()));
            DepositMarks.Near near = new DepositMarks.Near();
            Later a4 = new Later();
            boolean nothing = near.find(land, 1, ox - r, oy - r, ox + r, oy + r, most, a4).isEmpty() && near.found().isEmpty() && !near.holds(land, 1);
            check("the middle views' dots come late and are the same, at most " + most + " (" + dots.size() + ")",
                    nothing && a4.one() && near.find(land, 1, ox - r, oy - r, ox + r, oy + r, most, a4).equals(dots) && near.holds(land, 1) && a4.asked == 1);
            check("...found again for another key without the world, and none of them another city's",
                    near.find(land, 2, ox - r, oy - r, ox + r, oy + r, most, a4).equals(dots) && a4.asked == 1 && near.find(land2, 1, ox - r, oy - r, ox + r, oy + r, most, a4).isEmpty());
        }
    }

    /* =====================================================================
       7. THE WINDOW
       ===================================================================== */

    static final String FX = "JavaFX Application Thread";

    static long fxReads(Gate gate) {
        long n = 0;
        for (Gate.Read r : gate.reads()) {
            if (!r.thread.equals(FX)) continue;
            if (n++ < 6) out.println("      the screen's thread reads at " + r.pos + ": " + r.stack);
        }
        return n;
    }

    /** A month of the window's city, its report not printed. */
    static void month(MapWaitBench b) throws Exception {
        Exception[] threw = new Exception[1];
        LandmassCheck.quietly(() -> {
            try {
                b.month();
            } catch (Exception e) {
                threw[0] = e;
            }
        });
        if (threw[0] != null) throw threw[0];
    }

    static void window(byte[] fixture) throws Exception {
        out.println("--- 7. the window: no picture until the zoom asks, no read on the screen's thread, and what comes late is drawn ---");
        String cannot = MapWaitBench.startJavaFx();
        if (cannot != null) {
            out.println("MapWaitCheck 7: skipped, JavaFX cannot start here (" + cannot + ")");
            return;
        }
        Gate gate = new Gate();
        gate.traced = FX;
        GlobePicture.forgetForTest();                                // 5's, of the same data
        EarthData d = EarthData.of(fixture, 1 << 20, gate);
        String id = EarthTerrain.use(d);
        LandmassCheck.City city = new LandmassCheck.City("mwt1-window", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> city.g.toggleNextMonth());
        World.forgetForTest();                                       // a city loaded at the game's start: nothing has read its ground yet
        gate.clear();
        MapWaitBench b = new MapWaitBench(city.g);
        try {
            check("fixture: the city opens with its map on the ground, on Earth", b.open());
            check("the map settles", b.settle(false));
            check("opening a city on Earth asks for no picture and starts no thread for one", !b.pictureAsked() && GlobePicture.best(d) == null && named("globe-picture").isEmpty());
            check("...and the city's map being open, a picture would be made on a share of the cores", GlobePicture.threads() == Math.max(1, GlobePicture.cores() / GlobePicture.PLAY_CORES_SHARE));
            check("...and the map is drawn with no read of the planet on the screen's thread (" + fxReads(gate) + ")", fxReads(gate) == 0);
            check("the map's worker is of normal priority", MapWaitBench.workerPriority() >= Thread.NORM_PRIORITY);

            for (int k = 0; k < 20 && b.level() != MapFrame.L0; k++) {
                b.in();
                b.settle(false);
            }
            check("fixture: zoomed in to where the pointer's words are read off the painted tile", b.level() == MapFrame.L0);
            check("the pointer over a tile whose ground is not in hand waits for none of it", b.hoverAway());
            b.settle(false);

            // a tile's ground in its read as a replay's step swaps the map for another of the same world, and one whose read throws an Error
            long[] away = null;
            gate.hold((pos, t) -> t.getName().equals("city-map"));
            for (int k = 1; k <= 12 && away == null; k++) {
                long tx = city.g.getCityLand().siteX() / World.TILE + 90 * k, ty = city.g.getCityLand().siteY() / World.TILE + 50 * k;
                if (!b.ground(tx, ty)) continue;
                long soon = System.currentTimeMillis() + 2000;
                while (gate.stuckNow() == 0 && System.currentTimeMillis() < soon) Thread.sleep(20);
                if (gate.stuckNow() > 0) away = new long[] { tx, ty };
            }
            check("fixture: a tile's ground is in its read, held", away != null);
            b.stepped();
            gate.letGo();
            b.settle(false);
            check("the map swapped for another of the same world meanwhile, the ground is the new one's", away != null && b.inHand(away[0], away[1]));
            gate.fail = () -> Thread.currentThread().getName().equals("city-map") ? new StackOverflowError("a check's") : null;
            long[] over = null;
            for (int k = 1; k <= 12 && over == null; k++) {
                long tx = city.g.getCityLand().siteX() / World.TILE - 90 * k, ty = city.g.getCityLand().siteY() / World.TILE - 50 * k;
                if (b.ground(tx, ty) && b.settle(false) && b.givenUp(tx, ty)) over = new long[] { tx, ty };
            }
            gate.fail = null;
            check("a tile's ground whose read throws an Error is given up", over != null);
            b.groundAgain();
            if (over != null) b.ground(over[0], over[1]);
            b.settle(false);
            check("...to be asked for again when the view's version moves", over != null && b.inHand(over[0], over[1]));
            check("deposits whose read throws an Error come back all the same", b.depositsThrow());

            // out to the far view with the worker's reads held: the screen draws all the same
            gate.clear();
            gate.hold((pos, t) -> t.getName().equals("city-map"));
            long drawn = b.drawn();
            int notches = 0;
            boolean answered = true;
            while (answered && notches < 40 && b.level() != MapFrame.FAR && b.level() >= 0) {
                b.out();
                b.settle(true);
                answered = MapWaitBench.answers();
                notches++;
            }
            for (int k = 0; answered && k < 2; k++) {
                b.out();
                b.settle(true);
                answered = MapWaitBench.answers();
            }
            check("fixture: the map's worker is in a read of the planet, held", gate.stuck(1));
            check("zoomed out " + notches + " notches to the far view with that read held, the screen answers and draws", answered && b.level() == MapFrame.FAR && b.drawn() > drawn);
            check("...no icon drawn yet", b.drawnIcons().isEmpty());
            check("...and the screen's thread has read nothing (" + fxReads(gate) + ")", fxReads(gate) == 0);
            drawn = b.drawn();
            gate.letGo();
            boolean settled = b.settle(false);
            List<Deposit> icons = b.drawnIcons(), wanted = b.wanted();
            check("let go, the icons come and are drawn with nothing touched: " + icons.size() + ", the ones a search on the spot finds", settled && b.drawn() > drawn && !icons.isEmpty() && icons.equals(wanted));
            check("fixture: the map left alone draws no more", b.idle());
            drawn = b.drawn();
            b.deposits();
            b.settle(false);
            b.idle();
            check("deposits that come back from the worker are drawn for that alone", b.drawn() > drawn);
            drawn = b.drawn();
            boolean fresh = b.ground(city.g.getCityLand().siteX() / World.TILE + 60, city.g.getCityLand().siteY() / World.TILE);
            b.settle(false);
            b.idle();
            check("...and so is a tile's ground", fresh && b.drawn() > drawn);
            gate.clear();
            month(b);
            b.settle(false);
            check("a month later they are there still", b.drawnIcons().equals(b.wanted()));
            check("no picture has been asked for at " + String.format("%.3f", b.kmPx()) + " km a pixel", !b.pictureAsked() && GlobePicture.best(d) == null && named("globe-picture").isEmpty());

            // out to the globe, the picture's reads held: those of tiles the city has not read, so that what waits here waits for the picture's queue and not for the one tile it is in
            gate.clear();
            Set<Long> citys = gate.seen();
            gate.hold((pos, t) -> t.getName().equals("globe-picture") && !citys.contains(pos));
            while (notches++ < 60 && !b.pictureAsked() && b.level() >= 0) {
                b.out();
                b.settle(true);
            }
            double askedAt = b.kmPx();
            check("the picture is asked for as the zoom comes near the globe and before it: at " + String.format("%.3f", askedAt) + " km a pixel, the hand-over at " + GlobeFrame.HANDOFF_KM,
                    b.pictureAsked() && askedAt < GlobeFrame.HANDOFF_KM && b.level() >= 0);
            check("fixture: its threads are in their reads, held", gate.stuck(1));
            b.opensHere();
            b.settle(true);
            check("a map that opens as near the globe as that asks for none", !b.pictureAsked());
            b.out();
            b.settle(true);
            check("...until it is zoomed out", b.pictureAsked() && b.kmPx() > askedAt);
            while (notches++ < 90 && b.tier() != GlobeFrame.PICTURE) {
                b.out();
                b.settle(true);
            }
            drawn = b.drawn();
            b.in();
            b.out();
            b.settle(true);
            check("on the globe before its picture is made the screen draws on (" + MapWaitBench.ANSWERS_S + " s at most an answer), the picture not there", MapWaitBench.answers() && b.tier() == GlobeFrame.PICTURE && b.drawn() > drawn && GlobePicture.best(d) == null);
            Run<Object> month = Run.start("a month", () -> { month(b); return null; });
            check("...and a month runs with the picture's reads held", month.ends() && month.threw == null && gate.stuckNow() > 0);
            check("...its threads a share of the cores", named("globe-picture").size() <= GlobePicture.threads() + 1);
            b.settle(true);
            drawn = b.drawn();
            gate.letGo();
            boolean made = until(() -> {
                GlobePicture p = GlobePicture.best(d);
                return p != null && p.arcmin() == GlobePicture.ARCMIN;
            });
            b.settle(false);
            check("let go, the picture is made and the globe drawn from it with nothing touched", made && b.drawn() > drawn && b.globeDrawn());
            check("...and no thread of it is left", until(() -> named("globe-picture").isEmpty()));

            // the picture alone
            GlobePicture.forgetForTest();
            b.settle(false);
            gate.hold((pos, t) -> t.getName().equals("globe-picture"));
            b.pictureAgain();
            check("fixture: the picture is being made again, its reads held, and the map draws no more", gate.stuck(1) && b.idle() && GlobePicture.best(d) == null);
            check("a move's load waits for it at a view of the planet", !b.lacksNothing());
            drawn = b.drawn();
            gate.letGo();
            until(() -> GlobePicture.best(d) != null && GlobePicture.best(d).arcmin() == GlobePicture.ARCMIN && named("globe-picture").isEmpty());
            b.settle(false);
            check("a picture that is made is drawn for that alone", b.drawn() > drawn);
            check("...and the load waits no more", b.lacksNothing());
        } finally {
            gate.letGo();
            b.close();
        }
    }

    /** Negative before-code probe: deliberately calls the legacy readers on FX, and is red even here with mwt2.probe=true. */
    static void pointerProbe(byte[] fixture) throws Exception {
        String cannot = MapWaitBench.startJavaFx();
        check("probe starts JavaFX: " + cannot, cannot == null);
        if (cannot != null) return;
        EarthData setup = EarthData.of(fixture, 1 << 20, null);
        String id = EarthTerrain.use(setup);
        LandmassCheck.City c = new LandmassCheck.City("mwt2-before", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        CityLand land = c.g.getCityLand();
        long x = land.siteX(), y = land.siteY();
        out.printf("MWT2 FIXTURE month=%d cash=%.2f houses=40 at=%d,%d%n", c.g.getMonth(), c.g.getCash(), x, y);
        LandMarket market = c.lm.getMarket();
        LandParcel p = market.getListing().get(0);
        probeRead(fixture, "pick terrain", () -> LandMap.pick(land, market, x, y));
        probeRead(fixture, "plot relief", () -> LandMap.plotGroundWords(land, World.GRASS, x, y));
        probeRead(fixture, "hover fields", () -> LandMap.fieldsAt(land, x, y));
        probeRead(fixture, "place words", () -> LandMap.earthWords(land, x, y));
        probeRead(fixture, "offer fields", () -> LandMap.offerFields(land, p));
        probeRead(fixture, "offer card types", () -> MapWaitBench.offerTypes(land, List.of(p)));
        World w = World.of(land.key());
        long[] island = LandmassCheck.plotOf(w, 51.848, 3.998);
        LandmassCheck.Square square = LandmassCheck.squareWith(w, 648, island[0], island[1], 40, q -> q.pure() && q.onId() >= 2000 && q.shore() >= 20);
        check("fixture: island square", square != null);
        if (square != null) {
            c.buy(square);
            check("fixture: owns an unlinked island", c.books().anyUnlinked());
            probeRead(fixture, "island hatch", () -> LandMap.unlinkedRuns(c.books(), World.of(land.key()), land));
        }
    }

    static void probeRead(byte[] fixture, String name, Callable<Object> what) throws Exception {
        Gate gate = new Gate();
        gate.traced = FX;
        EarthTerrain.use(EarthData.of(fixture, 1 << 20, gate));
        World.forgetForTest();
        gate.hold((pos, t) -> t.getName().equals(FX));
        long start = System.nanoTime();
        Run<Object> input = Run.start("probe " + name, () -> MapWaitBench.fx(what));
        try {
            until(() -> gate.stuckNow() > 0 || !input.isAlive());
            boolean held = gate.stuckNow() > 0;
            if (held) Thread.sleep(300);
            long waiting = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            out.printf("MWT2 BEFORE %s stalled=%s held=%dms fxReads=%d stack=%s%n", name, held, waiting, fxReads(gate), gate.reads().isEmpty() ? "" : gate.reads().get(0).stack());
            check(name + " returns while Earth's read is held", !held);
        } finally { gate.letGo(); }
        check(name + " completes after release", input.ends() && input.threw == null);
        out.printf("MWT2 AFTER %s elapsed=%dms%n", name, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
    }

    /* ----- 8. The pointer, the card and the island hatch (MWT2) ----- */

    static void pointerReads(byte[] fixture) throws Exception {
        out.println("--- 8. complete pointer, offer and hatch answers match the old reads, on a private world ---");
        EarthData d = EarthData.of(fixture, 1 << 20, null);
        String id = EarthTerrain.use(d);
        LandmassCheck.City c = new LandmassCheck.City("mwt2-answers", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        CityLand land = c.g.getCityLand();
        CityLand copied = land.copy();
        LandMarket market = c.lm.getMarket();
        LandReads reads = new LandReads(land.key());
        long x = land.siteX(), y = land.siteY();
        for (long[] p : List.of(new long[] {x, y}, new long[] {x + 400, y + 200}, new long[] {-1, -1})) {
            LandReads.Point point = reads.point(copied, p[0], p[1]);
            check("a completed pointer answer is the original card at " + Arrays.toString(p),
                    point.words(land, market, c.books(), p[0], p[1], LandMap.CARD_FIELDS)
                            .equals(LandMap.hoverWords(land, market, c.books(), p[0], p[1], LandMap.CARD_FIELDS)));
            check("...the field objects and sites agree", point.fields().equals(LandMap.fieldsAt(land, p[0], p[1])));
            check("...the plot's terrain agrees", point.ground() == World.of(land.key()).terrainAt(p[0], p[1]));
        }
        List<String> globe = reads.globe(LandmassCheck.RLAT, LandmassCheck.RLON, (byte) 0);
        List<String> wantedGlobe = new ArrayList<>();
        wantedGlobe.add(LandMap.pointGroundWords(World.of(land.key()).earthTerrain(), (byte) 0, LandmassCheck.RLAT, LandmassCheck.RLON));
        wantedGlobe.add(LandMap.NOT_THE_CITYS);
        wantedGlobe.addAll(LandMap.earthWords(World.of(land.key()).earthTerrain(), LandmassCheck.RLAT, LandmassCheck.RLON));
        check("a completed globe answer is the original ground and place words", globe.equals(wantedGlobe));
        nonemptyAnswers(reads, land, market);
        List<LandParcel> parcels = List.copyOf(market.getListing().subList(0, Math.min(3, market.getListing().size())));
        LandReads.Offers offers = reads.offers(copied, parcels);
        List<double[]> rings = new ArrayList<>();
        for (LandParcel p : parcels) for (Deposit field : LandMap.offerFields(land, p)) {
            for (double[] q : LandMap.siteSquares(field)) rings.add(new double[] {q[0], q[1], q[2], q[3], 0xff000000 | field.kind().colour()});
        }
        check("the completed offer rings are the original sites in their original order", Arrays.deepEquals(offers.rings().toArray(), rings.toArray()));
        List<long[]> types = MapWaitBench.offerTypes(land, parcels);
        for (Resource r : Resource.values()) check("the completed offer card's " + r + " type counts agree", Arrays.equals(offers.types().get(r), types.get(r.ordinal())));
        World w = World.of(land.key());
        long[] island = LandmassCheck.plotOf(w, 51.848, 3.998);
        LandmassCheck.Square square = LandmassCheck.squareWith(w, 648, island[0], island[1], 40, q -> q.pure() && q.onId() >= 2000 && q.shore() >= 20);
        check("fixture: owns ground on the island", square != null);
        if (square != null) {
            c.buy(square);
            LandMap.Islands answer = reads.islands(land.copy(), Set.copyOf(c.books().unlinkedIds()));
            check("the completed hatch runs are the original owned unlinked ground", Arrays.deepEquals(answer.runs().toArray(), LandMap.unlinkedRuns(c.books(), w, land).toArray()));
            check("the completed hatch chips are the original chips", answer.chips().equals(LandMap.unlinkedChips(c.books(), w, land)));
        }
        privateReader(fixture, land);
        separateGeology(fixture);
        MapWaitBench.readLifecycle().forEach(MapWaitCheck::check);
    }

    static void privateReader(byte[] fixture, CityLand land) throws Exception {
        Gate gate = new Gate();
        EarthTerrain.use(EarthData.of(fixture, 1 << 20, gate));
        World.forgetForTest();
        World month = World.of(land.key());
        gate.hold((pos, t) -> t.getName().equals("pointer read") && building(t));
        Run<LandReads.Point> pointer = Run.start("pointer read", () -> new LandReads(land.key()).point(land.copy(), land.siteX(), land.siteY()));
        try {
            check("fixture: the pointer's private world is held in a file read", gate.stuck(1));
            Run<Boolean> lock = Run.start("month monitor", () -> { synchronized (month) { return true; } });
            check("the month's world monitor is free while the pointer's read is held", endsWhileStuck(lock, gate, pointer) && Boolean.TRUE.equals(lock.got));
        } finally { gate.letGo(); }
        check("the private pointer read completes after release", pointer.ends() && pointer.threw == null);
    }

    static void separateGeology(byte[] fixture) throws Exception {
        Gate gate = new Gate();
        EarthData a = EarthData.of(fixture, 1 << 20, gate), b = EarthData.of(fixture, 1 << 20, null);
        gate.hold((pos, t) -> t.getName().equals("pointer geology"));
        Run<Geology> pointer = Run.start("pointer geology", Thread.MIN_PRIORITY, () -> Geology.of(a));
        try {
            check("fixture: a pointer's geology is held in its file read", gate.stuck(1));
            check("a geology constructor holding no shared lock reads at its caller's least priority", gate.reads().stream().filter(r -> r.thread().equals("pointer geology")).findFirst().map(r -> r.priority() == Thread.MIN_PRIORITY).orElse(false));
            Run<Geology> other = Run.start("other data geology", () -> Geology.of(b));
            check("another data's geology finishes while the pointer's geology is held", endsWhileStuck(other, gate, pointer) && other.got != null);
        } finally { gate.letGo(); }
        check("the held geology finishes after release", pointer.ends() && pointer.threw == null);
        check("the geology lookup and publication restore the caller's least priority", pointer.priorityAfter == Thread.MIN_PRIORITY);
    }

    static Gate coldInputs(byte[] fixture, MapWaitBench b) throws Exception {
        Gate gate = new Gate();
        gate.traced = FX;
        EarthTerrain.use(EarthData.of(fixture, 1 << 20, gate));
        World.forgetForTest();
        b.coldReads();
        gate.hold((pos, t) -> t.getName().equals("city-map") || t.getName().equals(FX));
        return gate;
    }

    /** A deliberately reintroduced FX read ends the observation immediately, instead of waiting out ANSWERS_S. */
    static boolean inputReturns(Run<?> input, Gate gate) throws Exception {
        until(() -> !input.isAlive() || fxReads(gate) > 0 || fxBehindRead(gate));
        return !input.isAlive() && input.threw == null && fxReads(gate) == 0;
    }

    static boolean fxBehindRead(Gate gate) {
        for (Thread fx : named(FX)) {
            ThreadInfo info = ManagementFactory.getThreadMXBean().getThreadInfo(fx.threadId());
            if (info != null && gate.stuckThreads().stream().anyMatch(t -> info.getLockOwnerId() == t.threadId())) return true;
            if (gate.stuckNow() > 0 && (fx.getState() == Thread.State.WAITING || fx.getState() == Thread.State.BLOCKED)) {
                for (StackTraceElement at : fx.getStackTrace()) if (at.getClassName().startsWith("ham.citybuildersim.EarthData")) return true;
            }
        }
        return false;
    }

    static void pointerWindow(byte[] fixture) throws Exception {
        out.println("--- 9. pointer events, globe place words, complete offer cards and the island hatch never read on FX ---");
        EarthData d = EarthData.of(fixture, 1 << 20, null);
        String id = EarthTerrain.use(d);
        LandmassCheck.City c = new LandmassCheck.City("mwt2-window", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        CityLand land = c.g.getCityLand();
        LandParcel firstOffer = c.lm.getMarket().getListing().get(0);
        double[] free = LandMap.freeCells(land, firstOffer).get(0);
        long x = (long) Math.floor((free[0] + free[2]) / 2), y = (long) Math.floor((free[1] + free[3]) / 2);
        check("fixture: the first hover is free ground of an actual offered parcel", !land.ownsPlot(x, y)
                && LandMap.pick(land, c.lm.getMarket(), x, y, World.GRASS).owner() == LandMap.OFFER);
        MapWaitBench b = new MapWaitBench(c.g);
        Gate gate = null;
        try {
            check("fixture: pointer window settles", b.settle(false));
            check("fixture: the land office is expanded and its cursor can pick", b.landOffice());
            b.settle(false);
            gate = coldInputs(fixture, b);
            Run<Object> input = Run.start("pointer event", () -> { b.hoverPlot(x, y); return null; });
            boolean returned = inputReturns(input, gate);
            check("hover ground, relief, fields and place words return while the file is held", returned && gate.stuck(1));
            check("no card is composed from a half-read point", returned && !b.hoverVisible() && b.readPending("pointerRead"));
            Run<Object> newerPointer = null;
            if (returned) {
                newerPointer = Run.start("newer pointer event", () -> { b.hoverPlot(x + 400, y + 200); return null; });
                check("the newer hover also returns with the old read held", inputReturns(newerPointer, gate));
            }
            gate.letGo();
            check("the hover event completes after release", input.ends() && input.threw == null);
            if (newerPointer != null) check("the newer hover event completes after release", newerPointer.ends() && newerPointer.threw == null);
            b.settle(false);
            check("the newer point is shown when it comes back, with no pointer movement", b.hoverVisible()
                    && b.hoverLines().containsAll(LandMap.hoverWords(land, c.lm.getMarket(), c.books(), x + 400, y + 200, LandMap.CARD_FIELDS)));
            check("the whole hover path read nothing on FX", fxReads(gate) == 0);
            Object cachedPoint = b.pointAnswer();
            gate = coldRetained(fixture);
            Run<Object> pointRedraw = Run.start("retained point redraw", () -> { b.hoverPlot(x + 400, y + 200); return null; });
            returned = inputReturns(pointRedraw, gate);
            check("a retained point redraw reads no terrain, relief, fields or place words on FX", returned && fxReads(gate) == 0 && b.pointAnswer() == cachedPoint && !b.readPending("pointerRead"));
            gate.letGo();
            pointRedraw.ends();
            Object beforeMonth = b.pointAnswer();
            month(b);
            b.hoverPlot(x + 400, y + 200);
            b.settle(false);
            check("a new month requests a new complete point even at the same plot", b.pointAnswer() != null && b.pointAnswer() != beforeMonth);
            gate = coldInputs(fixture, b);
            Run<Object> left = Run.start("pointer leaves", () -> { b.hoverPlot(x, y); return null; });
            returned = inputReturns(left, gate);
            check("fixture: another pointer read is held", returned && gate.stuck(1));
            if (returned) b.exitPointer();
            gate.letGo();
            left.ends();
            b.settle(false);
            check("leaving before completion never restores the card", !b.hoverVisible() && b.pointAnswer() == null);
            Deposit cardField = freeField(land);
            check("fixture: a real free field for the card's lazy type callback", cardField != null);
            if (cardField == null) return;
            // Buy actual adjacent ground, so its block is a legal frontier pick; the field's centre stays free.
            LandmassCheck.quietly(() -> c.lm.buyRectForTest(cardField.x() - 1, cardField.y(), cardField.x(), cardField.y() + 1, c.g.getMonth()));
            b.settle(false);
            long fieldBlock = LandMap.blockAt(c.lm.getMarket().getLevel(), cardField.x(), cardField.y());
            check("fixture: the real field's block is a legal free frontier pick", b.blockPickable(fieldBlock));
            List<LandParcel> listing = List.copyOf(c.lm.getMarket().getListing());
            check("fixture: at least two offer cards", listing.size() >= 2);
            gate = coldInputs(fixture, b);
            Run<Object> offer = Run.start("offer card input", () -> { b.showOffer(listing.get(0).getId()); return null; });
            returned = inputReturns(offer, gate);
            check("the complete offer card returns while its fields are held", returned && gate.stuck(1));
            check("offer rings wait for the whole answer", returned && b.rings().isEmpty() && b.readPending("offerRead"));
            if (returned) check("the actual field block is selected through the normal draft path", b.pickBlock(fieldBlock));
            gate.letGo();
            offer.ends();
            b.settle(false);
            check("fixture: the picked field block finishes its normal asynchronous pricing", b.draftReady());
            b.settle(false);
            List<Integer> cardIds = b.offerIds();
            check("fixture: the picked field is a measured draft on the card", cardIds.size() == 1 && cardIds.get(0) < 0);
            LandParcel selected = cardIds.isEmpty() ? null : c.lm.getMarket().find(cardIds.get(0));
            check("fixture: the displayed card really has positive field sites", selected != null && selected.getSites(cardField.kind()) > 0);
            if (selected == null) return;
            LandReads.Offers wanted = new LandReads(land.key()).offers(land.copy(), List.of(selected));
            check("only the newer offer's rings are installed and drawn with no input", b.offerVisible() && Arrays.deepEquals(b.rings().toArray(), wanted.rings().toArray()));
            check("the offer card, its rows and best/richest reads read nothing on FX", fxReads(gate) == 0);
            Object cachedOffer = b.offerAnswer();
            gate = coldRetained(fixture);
            Run<Object> offerRedraw = Run.start("retained offer redraw", () -> { b.redrawOffer(); return null; });
            returned = inputReturns(offerRedraw, gate);
            check("a retained offer card redraw reads no field sites or types on FX", returned && fxReads(gate) == 0 && b.offerAnswer() == cachedOffer && !b.readPending("offerRead"));
            gate.letGo();
            offerRedraw.ends();
            b.closeOffer();
            World w = World.of(land.key());
            long[] island = LandmassCheck.plotOf(w, 51.848, 3.998);
            LandmassCheck.Square square = LandmassCheck.squareWith(w, 648, island[0], island[1], 40, q -> q.pure() && q.onId() >= 2000 && q.shore() >= 20);
            check("fixture: an unlinked island for the map's hatch", square != null);
            if (square != null) {
                c.buy(square);
                b.settle(false);
                long[] ownedDry = null;
                for (long py = square.y0(); py < square.y0() + LandmassCheck.SQUARE && ownedDry == null; py++) {
                    for (long px = square.x0(); px < square.x0() + LandmassCheck.SQUARE; px++) {
                        if (World.dry(World.of(land.key()).terrainAt(px, py))) { ownedDry = new long[] {px, py}; break; }
                    }
                }
                check("fixture: owned dry ground on the unlinked island", ownedDry != null);
                if (ownedDry != null) {
                    gate = coldInputs(fixture, b);
                    long ix = ownedDry[0], iy = ownedDry[1];
                    Run<Object> islandHover = Run.start("island hover input", () -> { b.hoverPlot(ix, iy); return null; });
                    returned = inputReturns(islandHover, gate);
                    check("an island's hover words return while its landmass read is held", returned && gate.stuck(1));
                    gate.letGo();
                    islandHover.ends();
                    b.settle(false);
                    check("the completed island hover names its actual landmass", b.hoverLines().containsAll(LandMap.hoverWords(land, c.lm.getMarket(), c.books(), ix, iy, LandMap.CARD_FIELDS)));
                    check("the island hover read nothing on FX", fxReads(gate) == 0);
                    Object cachedIsland = b.pointAnswer();
                    gate = coldRetained(fixture);
                    Run<Object> islandRedraw = Run.start("retained island hover", () -> { b.hoverPlot(ix, iy); return null; });
                    returned = inputReturns(islandRedraw, gate);
                    check("a retained island hover reads no landmass grid on FX", returned && fxReads(gate) == 0 && b.pointAnswer() == cachedIsland);
                    gate.letGo();
                    islandRedraw.ends();
                    b.exitPointer();
                }
                long settledUntil = System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT_S);
                boolean loadReady = b.lacksNothing();
                while (!loadReady && System.nanoTime() < settledUntil) { b.settle(false); loadReady = b.lacksNothing(); }
                check("fixture: the loader's tiles, pictures and deposits are complete before the cold hatch", loadReady);
                gate = coldInputs(fixture, b);
                Run<Object> hatch = Run.start("island hatch input", () -> { b.hatch(); return null; });
                returned = inputReturns(hatch, gate);
                check("the island hatch returns while its ground is held", returned && gate.stuck(1));
                check("a loaded move waits for a pending island hatch", returned && !b.lacksNothing());
                gate.letGo();
                hatch.ends();
                b.settle(false);
                check("the complete island hatch is drawn for its arrival alone", !b.hatchRuns().isEmpty()
                        && Arrays.deepEquals(b.hatchRuns().toArray(), LandMap.unlinkedRuns(c.books(), World.of(land.key()), land).toArray()));
                check("the island hatch read nothing on FX", fxReads(gate) == 0);
                check("the loader waits no more once the complete hatch comes back", b.lacksNothing());
            }
            gate = coldInputs(fixture, b);
            Run<Object> globe = Run.start("globe hover input", () -> { b.hoverFarGlobe(); return null; });
            returned = inputReturns(globe, gate);
            check("globe place words return while their file is held", returned && gate.stuck(1));
            gate.letGo();
            globe.ends();
            b.settle(false);
            check("globe place words appear for their arrival alone", b.hoverVisible() && b.hoverLines().contains(LandMap.NOT_THE_CITYS));
            check("the globe's pointer read nothing on FX", fxReads(gate) == 0);
        } finally {
            if (gate != null) gate.letGo();
            b.close();
        }
    }

    static void islandReplay(byte[] fixture) throws Exception {
        out.println("--- 10. a loaded island replay keeps each epoch through quick steps, a home-only month and a return ---");
        EarthData d = EarthData.of(fixture, 1 << 20, null);
        String id = EarthTerrain.use(d);
        LandmassCheck.City c = new LandmassCheck.City("mwt2-island-replay", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        World w = World.of(c.key);
        long[] at = LandmassCheck.plotOf(w, 51.848, 3.998), south = LandmassCheck.plotOf(w, 51.75, 4.20);
        LandmassCheck.Square first = LandmassCheck.squareWith(w, 648, at[0], at[1], 40, q -> q.pure() && q.onId() >= 2000 && q.shore() >= 20);
        LandmassCheck.Square second = LandmassCheck.squareWith(w, 648, south[0], south[1], 40, q -> q.pure() && q.onId() >= 3500 && q.salt() == 0);
        check("fixture: two different island rectangles", first != null && second != null && !first.equals(second));
        if (first == null || second == null) return;
        c.g.getCityMap(); // Recording keeps an existing map; a city never drawn has no replay sidecar.
        c.g.setRecording(true);
        LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        c.g.awaitSaves();
        int home = c.g.getMonth();
        check("fixture: the recorded home-only month owns no unlinked island", !c.books().anyUnlinked());
        c.buy(first);
        c.g.getCityMap();
        LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        c.g.awaitSaves();
        int a = c.g.getMonth();
        List<long[]> geometryA = new LandReads(c.key).islands(c.g.getCityLand().copy(), Set.copyOf(c.books().unlinkedIds())).runs();
        c.buy(second);
        c.g.getCityMap();
        LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        c.g.awaitSaves();
        int bmonth = c.g.getMonth();
        List<long[]> geometryB = new LandReads(c.key).islands(c.g.getCityLand().copy(), Set.copyOf(c.books().unlinkedIds())).runs();
        LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        c.g.setRecording(false);
        c.g.awaitSaves();
        int quick = c.g.getMonth();
        check("fixture: the island's owned geometry changed between the two recorded epochs", !Arrays.deepEquals(geometryA.toArray(), geometryB.toArray()));
        Recording recording = Recording.at(c.g.recordingFolder());
        check("fixture: all four recorded months have maps", recording.months().length == 4 && recording.mapOf(home) != null && recording.mapOf(quick) != null);
        MapWaitBench bench = new MapWaitBench(c.g);
        try {
            bench.startReplay(recording);
            bench.settle(false);
            check("a loaded replay preloads the first island epoch", !bench.replayHatchMonth(a));
            bench.settle(false);
            bench.hatch();
            List<long[]> loadedA = bench.hatchRuns();
            check("the first loaded epoch draws its actual island geometry", Arrays.deepEquals(loadedA.toArray(), geometryA.toArray()));
            check("a home-only month between island visits reads no island", bench.replayHatchMonth(home));
            check("a new land epoch requests its own island geometry", !bench.replayHatchMonth(bmonth));
            bench.settle(false);
            bench.hatch();
            check("the new land epoch draws the changed geometry", Arrays.deepEquals(bench.hatchRuns().toArray(), geometryB.toArray()));
            check("a real quick step of the loaded replay uses the preloaded geometry", bench.replayHatchMonth(quick) && bench.replayQuick());
            check("returning to the first preloaded epoch asks no worker", bench.replayHatchMonth(a));
            bench.hatch();
            check("returning draws that epoch's original geometry", Arrays.deepEquals(bench.hatchRuns().toArray(), geometryA.toArray()));
            check("another home-only visit leaves the other preloaded epoch in hand", bench.replayHatchMonth(home) && bench.replayHatchMonth(bmonth));
            bench.endReplayPin();
        } finally { bench.close(); }
    }

    /** The disk is cold again, but complete UI answers remain in hand: a redraw must use those answers alone. */
    static Gate coldRetained(byte[] fixture) throws IOException {
        Gate gate = new Gate();
        gate.traced = FX;
        EarthTerrain.use(EarthData.of(fixture, 1 << 20, gate));
        World.forgetForTest();
        gate.hold((pos, t) -> t.getName().equals(FX));
        return gate;
    }

    /** An actual free field and its measured parcel make empty field/ring/type mutations observable. */
    static void nonemptyAnswers(LandReads reads, CityLand land, LandMarket market) throws Exception {
        Deposit sample = freeField(land);
        check("fixture: a real free field near the fixture city", sample != null);
        if (sample == null) return;
        double[] site = LandMap.siteSquares(sample).get(0);
        long x = (long) Math.floor((site[0] + site[2]) / 2), y = (long) Math.floor((site[1] + site[3]) / 2);
        LandReads.Point point = reads.point(land.copy(), x, y);
        List<LandMap.FieldAt> expected = LandMap.fieldsAt(land, x, y);
        check("fixture: the pointer really lies over a field's site", !expected.isEmpty());
        check("the completed nonempty point keeps the field and site", !point.fields().isEmpty() && point.fields().equals(expected));
        check("the nonempty field's pointer words agree with the original card", point.words(land, market, null, x, y, LandMap.CARD_FIELDS)
                .equals(LandMap.hoverWords(land, market, x, y, LandMap.CARD_FIELDS)));
        LandMarket.Quoter quoter = market.quoter();
        check("fixture: the office can quote a copied free parcel", quoter != null);
        if (quoter == null) return;
        LandParcel parcel = quoter.quote(sample.x(), sample.y(), sample.x() + 1, sample.y() + 1);
        check("fixture: the real measured parcel contains the field's centre", parcel != null && parcel.contains(sample.x(), sample.y()));
        if (parcel == null) return;
        LandReads.Offers offers = reads.offers(land.copy(), List.of(parcel));
        List<double[]> rings = new ArrayList<>();
        for (Deposit field : LandMap.offerFields(land, parcel)) {
            for (double[] q : LandMap.siteSquares(field)) rings.add(new double[] {q[0], q[1], q[2], q[3], 0xff000000 | field.kind().colour()});
        }
        check("fixture: a real measured parcel has field rings", !rings.isEmpty());
        check("the completed nonempty offer keeps every ring", !offers.rings().isEmpty() && Arrays.deepEquals(offers.rings().toArray(), rings.toArray()));
        List<long[]> expectedTypes = MapWaitBench.offerTypes(land, List.of(parcel));
        long sites = 0;
        for (Resource r : Resource.values()) {
            for (long count : expectedTypes.get(r.ordinal())) sites += count;
            check("the nonempty parcel's " + r + " type counts agree", Arrays.equals(offers.types().get(r), expectedTypes.get(r.ordinal())));
        }
        check("fixture: the parcel has positive site counts by type", sites > 0);
        out.printf("MWT2 nonempty answers: %s cell=%d index=%d plot=%d,%d pointFields=%d rings=%d typedSites=%d%n",
                sample.kind(), sample.cell(), sample.index(), x, y, point.fields().size(), offers.rings().size(), sites);
    }

    /** The funding fixture has its own scratch city, so its default cannot affect another map law. */
    static void listedCardWindow(byte[] fixture) throws Exception {
        String id = EarthTerrain.use(EarthData.of(fixture, 1 << 20, null));
        LandmassCheck.City c = new LandmassCheck.City("mwt2-listed-card", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        Deposit field = freeField(c.g.getCityLand());
        check("fixture: the separate listed-card city has a real free field", field != null);
        if (field == null) return;
        MapWaitBench b = new MapWaitBench(c.g);
        try {
            check("fixture: the separate listed-card window settles and opens the land office", b.settle(false) && b.landOffice());
            listedCard(fixture, c, b, field);
        } finally {
            b.close();
            b.settle(false);
        }
    }

    /** Real owned ground north of a field causes GridOffers' normal frontier listing to include that field. */
    static LandParcel listedField(LandmassCheck.City c, Deposit f) {
        LandmassCheck.quietly(() -> {
            long block = 1L << c.lm.getMarket().getLevel();
            c.lm.buyRectForTest(f.x() - 1, f.y() - block, f.x(), f.y() - block + 1, c.g.getMonth());
            c.lm.getMarket().reset();
            c.lm.updateMarket(c.g.getPopulationManager().getPopulation());
        });
        for (LandParcel p : c.lm.getMarket().getListing()) {
            if (p.getId() > 0 && p.contains(f.x(), f.y()) && p.getSites(f.kind()) > 0) return p;
        }
        return null;
    }

    /** A positive single offer also takes the office's row path, and Enter uses exactly the card's complete answer. */
    static void listedCard(byte[] fixture, LandmassCheck.City c, MapWaitBench b, Deposit field) throws Exception {
        LandParcel listed = listedField(c, field);
        check("fixture: the normal market lists a positive-id offer containing the real field", listed != null && c.lm.getMarket().getListing().contains(listed));
        if (listed == null) return;
        CityLand land = c.g.getCityLand();
        LandReads.Offers wanted = new LandReads(land.key()).offers(land.copy(), List.of(listed));
        long sites = 0;
        for (long[] counts : wanted.types().values()) for (long n : counts) sites += n;
        check("fixture: the single listed offer really has positive sites by type and field rings", sites > 0 && !wanted.rings().isEmpty());
        out.printf("MWT2 listed card: id=%d field=%s plot=%d,%d typedSites=%d rings=%d%n", listed.getId(), field.kind(), field.x(), field.y(), sites, wanted.rings().size());
        double cash = c.g.getCash();
        boolean vault = c.g.isLandPaidFromVault();
        Gate gate = null;
        try {
            MapWaitBench.fx(() -> {
                c.g.setCashForTest(0);
                c.g.setLandPaidFromVault(true);
                c.g.getDebtManager().markForeignDefault();
                return null;
            });
            b.settle(false);
            check("fixture: the listed card needs funding and has no automatic loan", b.fundingOnly(listed.getId()));
            gate = coldInputs(fixture, b);
            Run<Object> show = Run.start("single listed card", () -> { b.showOffer(listed.getId()); return null; });
            boolean returned = inputReturns(show, gate);
            check("a single positive listed card returns while its field read is held", returned && gate.stuck(1));
            check("the positive listed card waits for its entire field answer", returned && b.readPending("offerRead") && b.rings().isEmpty());
            MapWaitBench.PurchaseState before = returned ? b.purchaseState() : null;
            Run<Object> enter = null;
            if (returned) {
                enter = Run.start("Enter on held listed card", () -> { b.enterOffer(); return null; });
                returned = inputReturns(enter, gate);
                check("real Enter returns while the selected listed card's fields are held", returned && gate.stuckNow() > 0);
                check("Enter on a half-read card leaves purchases, cash, receipt and card untouched", returned && before.equals(b.purchaseState()));
            }
            gate.letGo();
            check("the listed-card input finishes after the read is released", show.ends() && show.threw == null && (enter == null || enter.ends() && enter.threw == null));
            b.settle(false);
            check("the complete current positive listed offer is shown without further input", b.offerVisible() && b.offerIds().equals(List.of(listed.getId()))
                    && Arrays.deepEquals(b.rings().toArray(), wanted.rings().toArray()));
            check("the listed offer's rows and type words read nothing on FX", fxReads(gate) == 0);
            Object retained = b.offerAnswer();
            gate = coldRetained(fixture);
            Run<Object> redraw = Run.start("retained listed card", () -> { b.redrawOffer(); return null; });
            returned = inputReturns(redraw, gate);
            check("a cold retained positive listed card redraw reads no row sites or field types on FX", returned && fxReads(gate) == 0 && retained == b.offerAnswer() && !b.readPending("offerRead"));
            gate.letGo();
            redraw.ends();
            gate = coldRetained(fixture);
            Run<Object> readyEnter = Run.start("Enter on retained listed card", () -> { b.enterOffer(); return null; });
            returned = inputReturns(readyEnter, gate);
            check("real Enter on a cold retained current card reads no field sites or types on FX", returned && fxReads(gate) == 0);
            gate.letGo();
            check("ready Enter completes and routes the actual selected offer to funding", readyEnter.ends() && readyEnter.threw == null && b.fundingFor(List.of(listed.getId())));
            check("the unaffordable Enter route makes no land purchase or cash change", before != null && b.purchaseState().purchased() == before.purchased() && c.g.getCash() == before.cash());
        } finally {
            if (gate != null) gate.letGo();
            MapWaitBench.fx(() -> { c.g.setCashForTest(cash); c.g.setLandPaidFromVault(vault); return null; });
            b.landOffice();
            b.closeOffer();
            b.settle(false);
        }
    }

    /* ----- 11. The land office's rows through a real click, both forms of the office and a real purchase (MWT2c2) ----- */

    /** One typed deposit of an offer's row: what its tooltip says while its types are read, and with the model's own counts (null where none are asked). */
    record Typed(LandParcel offer, Resource kind, String reading, String complete, String words) { }

    /** The offers of one side in the office's order, as it draws them. */
    static List<LandParcel> sideOffers(LandMarket market, int side) {
        List<LandParcel> offers = new ArrayList<>();
        for (int at = 0; at < LandMarket.OFFERS_A_SIDE; at++) {
            LandParcel p = market.offerIn(side, at);
            if (p != null) offers.add(p);
        }
        return offers;
    }

    /**
     * The typed deposits of these offers' rows. With `land`, the type counts off the screen's thread by the old synchronous count
     * (MapWaitBench.offerTypes()) - which reads the file, so never while a read is held; null, none are counted.
     */
    static List<Typed> typedOf(List<LandParcel> offers, CityLand land) {
        List<Typed> all = new ArrayList<>();
        for (LandParcel p : offers) {
            List<long[]> counts = land == null ? null : MapWaitBench.offerTypes(land, List.of(p));
            for (Resource r : Resource.values()) {
                if (!MapWaitBench.typed(p, r)) continue;
                long[] by = counts == null ? null : counts.get(r.ordinal());
                all.add(new Typed(p, r, MapWaitBench.typedTip(p, r, null), counts == null ? null : MapWaitBench.typedTip(p, r, by),
                        counts == null ? null : MapWaitBench.typeWords(r, by)));
            }
        }
        return all;
    }

    /** Whether the row tooltip of each of these typed deposits' offers says its deposit: while its types are read, or complete. */
    static boolean rowsSay(List<String> tooltips, List<Typed> want, boolean complete) {
        for (Typed t : want) {
            String tip = complete ? t.complete() : t.reading();
            if (tooltips.stream().noneMatch(w -> w.contains(t.offer().where() + ": ") && MapWaitBench.rowSays(w, tip))) return false;
        }
        return true;
    }

    /** Whether any of these typed deposits' complete words is on its offer's row. */
    static boolean anyRowSays(List<String> tooltips, List<Typed> want) {
        for (Typed t : want) {
            if (tooltips.stream().anyMatch(w -> w.contains(t.offer().where() + ": ") && MapWaitBench.rowSays(w, t.complete()))) return true;
        }
        return false;
    }

    /** Whether each row's line for the resource ends in exactly the type words of the model's own count, formatted by LandScreen.typeWords(). */
    static boolean rowsSayWords(List<String> tooltips, List<Typed> want) {
        for (Typed t : want) {
            if (tooltips.stream().noneMatch(w -> w.contains(t.offer().where() + ": ") && MapWaitBench.rowSaysTypes(w, t.kind(), t.words()))) return false;
        }
        return true;
    }

    /** The plot a real click takes an offer by: the middle of its first free cell, or null where it has none. */
    static long[] clickAt(CityLand land, LandParcel p) {
        List<double[]> cells = LandMap.freeCells(land, p);
        if (cells.isEmpty()) return null;
        double[] free = cells.get(0);
        return new long[] { (long) Math.floor((free[0] + free[2]) / 2), (long) Math.floor((free[1] + free[3]) / 2) };
    }

    /** Whether a point of MapWaitBench.screenOf() is on the canvas, clear of the panel and the edges. */
    static boolean room(double[] at) { return at != null && at[0] > 40 && at[0] < at[2] - 40 && at[1] > 40 && at[1] < at[3] - 40; }

    /** An offer a real click can take on the map as it stands, with a typed deposit somewhere on its side where `typed`: the preferred one, else the first listed. */
    static LandParcel clickable(MapWaitBench b, CityLand land, LandMarket market, LandParcel prefer, boolean typed) throws Exception {
        List<LandParcel> order = new ArrayList<>();
        if (prefer != null) order.add(prefer);
        order.addAll(market.getListing());
        for (LandParcel p : order) {
            long[] at = p.getId() > 0 ? clickAt(land, p) : null;
            double[] screen = at == null ? null : b.screenOf(at[0], at[1]);
            if (Boolean.getBoolean("mwt2.coordinates")) out.println("MWT2 CANDIDATE id=" + p.getId() + " side=" + p.getSide()
                    + " typed=" + !typedOf(sideOffers(market, p.getSide()), null).isEmpty() + " plot=" + java.util.Arrays.toString(at)
                    + " screen=" + java.util.Arrays.toString(screen) + " accepted=" + room(screen)
                    + (at == null ? "" : " " + b.geometry(at[0], at[1])));
            if (at == null || !room(screen)) continue;
            if (!typed || !typedOf(sideOffers(market, p.getSide()), null).isEmpty()) return p;
        }
        return null;
    }

    /** Real offers panned to both sides of the panel: a screen coordinate cannot remove the panel from the wrong edge. */
    static void officeBounds(MapWaitBench b, CityLand land, LandMarket market) throws Exception {
        LandParcel offer = market.getListing().stream().filter(p -> p.getId() > 0 && clickAt(land, p) != null
                && !typedOf(sideOffers(market, p.getSide()), null).isEmpty()).findFirst().orElse(null);
        check("fixture: a listed typed-side offer exists for the native panel-boundary check", offer != null);
        if (offer == null) return;
        long[] at = clickAt(land, offer);
        double[] saved = b.view(), bounds = b.freeBounds();
        try {
            b.putPlot(at[0], at[1], bounds[2] - 80, bounds[3] / 2);
            b.settle(false);
            check("the real typed-side offer 80px inside the map's visible right edge is admitted", room(b.screenOf(at[0], at[1])));
            out.println("MWT2 RIGHT " + b.geometry(at[0], at[1]) + " free=" + java.util.Arrays.toString(bounds));
            b.putPlot(at[0], at[1], bounds[0] - 80, bounds[3] / 2);
            b.settle(false);
            check("the same real offer behind the left panel is excluded", !room(b.screenOf(at[0], at[1])));
            out.println("MWT2 LEFT " + b.geometry(at[0], at[1]));
        } finally {
            b.view(saved);
            b.settle(false);
        }
    }

    /** Cause section 11's real-click premise through the map's own camera, clear of the panel and sidebar. */
    static void showOffer(MapWaitBench b, CityLand land, LandMarket market, boolean typed) throws Exception {
        LandParcel offer = market.getListing().stream().filter(p -> p.getId() > 0 && clickAt(land, p) != null
                && (!typed || !typedOf(sideOffers(market, p.getSide()), null).isEmpty())).findFirst().orElse(null);
        if (offer == null) return;
        long[] at = clickAt(land, offer);
        double[] bounds = b.freeBounds();
        b.putPlot(at[0], at[1], (bounds[0] + bounds[2]) / 2, bounds[3] / 2);
        b.settle(false);
        out.println("MWT2 native offer placed id=" + offer.getId() + " side=" + offer.getSide() + " typed=" + typed
                + " plot=" + java.util.Arrays.toString(at) + " " + b.geometry(at[0], at[1]));
    }

    static void officeRows(byte[] fixture) throws Exception {
        out.println("--- 11. the land office on the main map: cold open, real click, deposit read and real purchase read nothing of the Earth's file on FX ---");
        String cannot = MapWaitBench.startJavaFx();
        check("fixture: JavaFX starts for the office's checks", cannot == null);
        if (cannot != null) return;
        String id = EarthTerrain.use(EarthData.of(fixture, 1 << 20, null));
        LandmassCheck.City c = new LandmassCheck.City("mwt2-office-rows", World.Key.earth(LandmassCheck.SEED + 11, LandmassCheck.RLAT, LandmassCheck.RLON, id), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> c.g.toggleNextMonth());
        Deposit field = freeField(c.g.getCityLand());
        check("fixture: the office city has a real free field", field != null);
        if (field == null) return;
        MapWaitBench b = new MapWaitBench(c.g);
        Gate[] gate = new Gate[1];
        try {
            check("fixture: the office window settles", b.settle(false));
            LandParcel listed = listedField(c, field);
            check("fixture: the normal market lists a positive-id offer containing the real field", listed != null && c.lm.getMarket().getListing().contains(listed));
            if (listed == null) return;
            CityLand land = c.g.getCityLand();
            LandMarket market = c.lm.getMarket();
            check("fixture: the city pays its land in cash, and has the cash to buy", !c.g.isLandPaidFromVault() && c.g.getCash() > c.g.landPriceLocal(List.of(listed.getId())));
            firstOfficeOpen(fixture, c, b, gate);
            officeBounds(b, land, market);
            long[] frontierAt = frontierPlot(b, land, market);
            check("fixture: a pickable frontier plot exists beside the city", frontierAt != null);
            if (frontierAt != null) {
                double[] bounds = b.freeBounds();
                b.putPlot(frontierAt[0], frontierAt[1], (bounds[0] + bounds[2]) / 2, bounds[3] / 2);
                b.settle(false);
                clickAndReadPick(fixture, c, b, listed, frontierAt, gate);
            }
            officePurchase(fixture, c, b, listed, gate);
        } finally {
            if (gate[0] != null) gate[0].letGo();
            b.close();
            b.settle(false);
        }
        generatedOffice();
    }

    /** An unowned plot inside a pickable frontier block bordering the city, or null. */
    static long[] frontierPlot(MapWaitBench b, CityLand land, LandMarket market) throws Exception {
        int level = market.getLevel();
        for (long key : findFrontierBlocks(land, level)) {
            if (!b.blockPickable(key)) continue;
            long[] r = LandMap.blockRect(level, key);
            long cx = (r[0] + r[2]) / 2, cy = (r[1] + r[3]) / 2;
            if (!land.ownsPlot(cx, cy)) return new long[] { cx, cy };
            for (long y = r[1]; y < r[3]; y++) for (long x = r[0]; x < r[2]; x++) if (!land.ownsPlot(x, y)) return new long[] { x, y };
        }
        return null;
    }

    /** Pickable blocks directly touching the city's owned bounding perimeter at `level`. */
    private static List<Long> findFrontierBlocks(CityLand land, int level) {
        LandGrid grid = land.grid();
        long block = 1L << level, maxIdx = (World.SIDE >> level) - 1;
        long bx0 = Math.max(0, Math.floorDiv(grid.minX(), block) - 1), bx1 = Math.min(maxIdx, Math.floorDiv(grid.maxX() - 1, block) + 1);
        long by0 = Math.max(0, Math.floorDiv(grid.minY(), block) - 1), by1 = Math.min(maxIdx, Math.floorDiv(grid.maxY() - 1, block) + 1);
        List<Long> out = new ArrayList<>();
        for (long by = by0; by <= by1; by++) {
            for (long bx = bx0; bx <= bx1; bx++) {
                long k = LandMap.blockKey(bx, by);
                if (LandMap.pickable(land, level, k, java.util.Set.of(), List.of())) out.add(k);
            }
        }
        return out;
    }

    /** LND1-B: opening the Land office cold computes Earth quick picks on dedicated QUICK_PICKS worker, never auto-retries on failure, retries on reopen (even when failed after close), and handles globe PICTURE tier (REV-LND1-B #11, #14, #15). */
    static void firstOfficeOpen(byte[] fixture, LandmassCheck.City c, MapWaitBench b, Gate[] held) throws Exception {
        Gate gate = coldInputs(fixture, b);
        gate.hold((pos, t) -> t.getName().equals("city-map") || t.getName().equals("land-quick-picks") || t.getName().equals(FX));
        held[0] = gate;
        b.coldQuickPicks();
        AtomicBoolean failed = new AtomicBoolean();
        gate.fail = () -> Thread.currentThread().getName().equals("land-quick-picks") && failed.compareAndSet(false, true)
                ? new Broken() : null;
        Run<Boolean> open = Run.start("first office draw", b::panelOffice);
        boolean returned = inputReturns(open, gate);
        check("fixture: the office opens in the panel beside the main map with buying tools active", returned && Boolean.TRUE.equals(open.got));
        if (!returned) { gate.letGo(); return; }
        boolean pending = returned && gate.stuck(1) && b.quickPicksPending();
        check("the first office draw returns while QUICK_PICKS computes dry quick picks", pending && b.quickPickButtonsShown() == 0);
        MapWaitBench.RowsRead first = b.quickPicksRead();
        gate.letGo();
        check("the office opens without waiting for quick picks to finish", open.ends() && open.threw == null);
        check("the failed first quick-pick read leaves quick picks empty without an automatic retry",
                b.settleQuickPicks() && failed.get() && !b.quickPicksPending() && first.equals(b.quickPicksRead()) && b.quickPickButtonsShown() == 0);
        // Finding 15: failed quick-pick read must NOT stay stuck on "Finding dry land…" indefinitely (must show Retry / failure state).
        List<String> failedPanel = b.panelWords();
        check("Finding 15: failed quick-pick read replaces Finding dry land… with a failure notice and Retry (" + failedPanel + ")",
                !failedPanel.contains("Finding dry land…") && failedPanel.contains("Retry"));
        // Finding 14: quick picks run on their own worker separate from hover's land-quote worker.
        check("Finding 14: quickPickRead runs on a dedicated worker separate from hover's QUOTES (land-quote) (" + b.quickPickWorkerThreadName() + ")",
                !"land-quote".equals(b.quickPickWorkerThreadName()));
        check("fixture: the office is closed back to the ground map", b.leaveOffice());
        check("fixture: the office reopens in the panel", b.panelOffice());
        boolean settled = b.settleQuickPicks();
        MapWaitBench.RowsRead retried = b.quickPicksRead();
        check("reopening the office retries the failed quick-pick read with the same key",
                first.key() != null && first.key().equals(retried.key()) && first.ticket() != retried.ticket());
        check("the retried answer populates the quick-pick buttons without another input",
                settled && !b.quickPicksPending() && b.quickPickButtonsShown() > 0);
        check("the first office draw, its reopening and the answered redraw read nothing of the Earth's file on FX", fxReads(gate) == 0);

        // Finding 14b: while QUICK_PICKS is busy with a pending quick-pick search, hovering a frontier square still completes on QUOTES (land-quote) without waiting!
        {
            long[] hov = frontierPlot(b, c.g.getCityLand(), c.g.getLandManager().getMarket());
            if (hov != null) {
                double[] bounds = b.freeBounds();
                b.putPlot(hov[0], hov[1], (bounds[0] + bounds[2]) / 2, bounds[3] / 2);
                b.settle(false);
                Gate gIso = coldInputs(fixture, b);
                gIso.hold((pos, t) -> t.getName().equals(FX));
                held[0] = gIso;
                Runnable releaseQp = b.holdQuickPicksWorker();
                try {
                    b.coldQuickPicks();
                    b.redrawOffice();
                    boolean qpWaiting = b.quickPicksPending();
                    b.hoverPlot(hov[0], hov[1]);
                    b.settle(false);
                    long deadline = System.currentTimeMillis() + 4_000;
                    boolean hoverDone = false;
                    while (System.currentTimeMillis() < deadline) {
                        if (b.hoverVisible()) {
                            List<String> hl = b.hoverLines();
                            if (hl.stream().anyMatch(l -> l.contains("Click to add")) && hl.stream().noneMatch(l -> l.contains("Pricing") || l.contains("Quoting"))) {
                                hoverDone = true;
                                break;
                            }
                        }
                        Thread.sleep(30);
                    }
                    check("Finding 14: hover quote on land-quote completes while land-quick-picks is busy (waiting=" + qpWaiting
                            + " hoverDone=" + hoverDone + " pending=" + b.quickPicksPending() + " lines=" + b.hoverLines() + ")",
                            qpWaiting && hoverDone && b.quickPicksPending() && fxReads(gIso) == 0);
                    b.exitPointer();
                } finally {
                    releaseQp.run();
                }
                b.settleQuickPicks();
            }
        }

        // Finding 15b: if quickPickRead fails AFTER closing the office, reopening must still retry with a fresh ticket!
        {
            Gate g2 = coldInputs(fixture, b);
            g2.hold((pos, t) -> t.getName().equals("city-map") || t.getName().equals("land-quick-picks") || t.getName().equals(FX));
            held[0] = g2;
            b.coldQuickPicks();
            AtomicBoolean failAfterClose = new AtomicBoolean();
            g2.fail = () -> Thread.currentThread().getName().equals("land-quick-picks")
                    && failAfterClose.compareAndSet(false, true) ? new Broken() : null;
            Run<Boolean> open2 = Run.start("open before close-fail", b::panelOffice);
            boolean ret2 = inputReturns(open2, g2);
            MapWaitBench.RowsRead beforeClose = b.quickPicksRead();
            // Close office WHILE quickPickRead is still stuck in worker, THEN let it fail after closing!
            b.leaveOfficeNow();
            g2.letGo();
            open2.ends();
            b.settleQuickPicks();
            boolean failedWhileClosed = b.quickPicksFailed();
            // Now reopen the office: must retry on open (fresh ticket) and populate buttons!
            b.panelOffice();
            boolean settled2 = b.settleQuickPicks();
            MapWaitBench.RowsRead afterReopen = b.quickPicksRead();
            check("Finding 15: a quick-pick read that fails after closing is retried on reopen (failedWhileClosed="
                    + failedWhileClosed + " sameTicket=" + (beforeClose.ticket() == afterReopen.ticket()) + " buttons=" + b.quickPickButtonsShown() + ")",
                    ret2 && failedWhileClosed && beforeClose.ticket() != afterReopen.ticket()
                            && settled2 && !b.quickPicksPending() && b.quickPickButtonsShown() > 0);
            check("the close-fail + reopen read nothing on FX", fxReads(g2) == 0);
        }

        // Finding 11: on globe PICTURE tier / far side of Earth, quick pick zooms & pans to editable tier, and Buy/Enter are disabled on PICTURE tier!
        if (b.quickPickButtonsShown() > 0) {
            boolean pic = b.zoomToGlobePicture(true);
            check("fixture: globe spun to far side at PICTURE tier", pic && !b.offersDrawnNow());
            if (pic) {
                boolean qpClicked = b.clickFirstQuickPick();
                b.draftReady();
                b.settle(false);
                check("Finding 11: clicking a quick pick from far-side PICTURE tier zooms & pans into an editable tier where the pick is visible",
                        qpClicked && b.hasPick() && b.offersDrawnNow());
                // Now zoom back out to PICTURE tier while the pick is still active: Buy must disable and Enter must not buy!
                b.zoomToGlobePicture(false);
                b.redrawOffice();
                b.settle(false);
                int purchasedBefore = c.g.getLandManager().getBlocksPurchased();
                boolean buyEnabledOnPic = b.buyButtonEnabled();
                b.enterOffer();
                b.settle(false);
                check("Finding 11: on globe PICTURE tier where the pick is invisible, Buy is disabled and Enter does not buy",
                        !b.offersDrawnNow() && !buyEnabledOnPic && c.g.getLandManager().getBlocksPurchased() == purchasedBefore);
                // Put view back on the pick and clear for subsequent tests.
                b.clickFirstQuickPick();
                b.draftReady();
                b.closeOffer();
                b.settle(false);
            }
        }

        // REV-LND1-B r2 #1 (#8/#14): moving Earth draft prices within the old 5% band must reprice cached cards AND re-rank against frozen offers with zero FX Earth I/O.
        {
            LandManager lm = c.g.getLandManager();
            LandMarket mkt = lm.getMarket();
            CityLand eLand = c.g.getCityLand();
            List<LandParcel> origListing = List.copyOf(mkt.getListing());
            double origUs = mkt.getUsPriceLevel();
            int origMonth = c.g.getMonth();
            try {
                int lvl = mkt.getLevel();
                double curG = mkt.getGroundUsdPerSqFt();
                int bucket0 = (int) Math.round(Math.log(Math.max(1e-9, curG)) / Math.log(1.05));
                double wantG0 = Math.pow(1.05, bucket0 - 0.38);
                double us0 = origUs * (wantG0 / Math.max(1e-12, curG));
                double us1 = us0 * 1.038; // +3.8%: strictly inside the SAME 5% bucket!

                // Raise all existing standing offers 10x so a clean draft wins slot 0 at us0.
                List<LandParcel> pricey = new ArrayList<>();
                for (LandParcel p : origListing) {
                    pricey.add(new LandParcel(p.getId(), p.getSide(), p.getPlace(), p.getLevel(),
                            p.getX0(), p.getY0(), p.getX1(), p.getY1(),
                            new double[] { p.getKm2(), p.getDryKm2(), p.getKm2(CityLand.FRESH), p.getKm2(CityLand.SEA), p.getKm2(CityLand.FOREST) },
                            p.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS],
                            Math.max(1.0, p.getPriceUsd()) * 10.0, p.getListedMonth()));
                }
                b.onFx(() -> {
                    mkt.putOffers(pricey);
                    mkt.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), c.g.getPopulationManager().getPopulation(), us0, origMonth);
                });
                b.coldQuickPicks();
                b.redrawOffice();
                b.settleQuickPicks();
                List<ham.citybuildersim.ui.LandQuickPicks.Pick> base = b.quickPicksList();
                ham.citybuildersim.ui.LandQuickPicks.Pick d0 = base != null && !base.isEmpty() ? base.get(0) : null;

                // Measure d0 at us1 and locate a distinct dry frontier single-block offer altKey priced strictly between us0 and us1 rates.
                long altKey = Long.MIN_VALUE;
                LandParcel altQ = null;
                double d0Usd0 = 0, d0Usd1 = 0, d0Build = 0;
                int bucket1 = -1;
                if (d0 != null && d0.blockCount() == 1) {
                    long[] r0 = LandMap.blockRect(lvl, d0.blocks().get(0));
                    LandParcel q0 = mkt.quoter().quote(r0[0], r0[1], r0[2], r0[3]);
                    d0Usd0 = q0.getPriceUsd();
                    d0Build = LandMarket.buildableKm2(q0);
                    for (long fk : findFrontierBlocks(eLand, lvl)) {
                        if (fk == d0.blocks().get(0)) continue;
                        long[] fr = LandMap.blockRect(lvl, fk);
                        LandParcel fq = mkt.quoter().quote(fr[0], fr[1], fr[2], fr[3]);
                        if (fq != null && fq.getDryKm2() >= fq.getKm2() * 0.85 && LandMarket.buildableKm2(fq) > 1e-6) {
                            altKey = fk;
                            altQ = fq;
                            break;
                        }
                    }
                    b.onFx(() -> mkt.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), c.g.getPopulationManager().getPopulation(), us1, origMonth + 1));
                    double g1 = mkt.getGroundUsdPerSqFt();
                    bucket1 = (int) Math.round(Math.log(Math.max(1e-9, g1)) / Math.log(1.05));
                    d0Usd1 = mkt.quoter().quote(r0[0], r0[1], r0[2], r0[3]).getPriceUsd();
                    b.onFx(() -> mkt.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), c.g.getPopulationManager().getPopulation(), us0, origMonth));
                }

                boolean bandFixture = d0 != null && altQ != null && bucket1 == bucket0 && d0Usd1 > d0Usd0 + 1e-4 && d0Build > 1e-6;
                check("Finding 8/14 fixture: Earth +3.8% price move stays in same 5% band (b0=" + bucket0 + " b1=" + bucket1
                        + " d0Usd=" + d0Usd0 + "->" + d0Usd1 + ")", bandFixture);

                if (bandFixture) {
                    double rate0 = d0Usd0 / d0Build;
                    double rate1 = d0Usd1 / d0Build;
                    double altBuild = LandMarket.buildableKm2(altQ);
                    double frozenPrice = altBuild * (rate0 + 0.5 * (rate1 - rate0));
                    long[] ar = LandMap.blockRect(lvl, altKey);
                    LandParcel frozenAlt = new LandParcel(99951, 0, 0, lvl, ar[0], ar[1], ar[2], ar[3],
                            new double[] { altQ.getKm2(), altQ.getDryKm2(), altQ.getKm2(CityLand.FRESH), altQ.getKm2(CityLand.SEA), altQ.getKm2(CityLand.FOREST) },
                            altQ.reliefRow(), new int[CityLand.KINDS], new double[CityLand.KINDS], frozenPrice, origMonth);
                    List<LandParcel> withFrozen = new ArrayList<>(pricey);
                    withFrozen.set(0, frozenAlt);
                    b.onFx(() -> mkt.putOffers(withFrozen));
                    b.coldQuickPicks();
                    b.redrawOffice();
                    b.settleQuickPicks();
                    List<ham.citybuildersim.ui.LandQuickPicks.Pick> pBefore = b.quickPicksList();
                    double bigUsdBefore = pBefore.get(pBefore.size() - 1).usd();
                    check("Finding 8/14 fixture: at us0, cheaper draft beats frozen standing offer for slot 0 (blocks="
                            + pBefore.get(0).blocks() + " alt=" + altKey + ")",
                            !pBefore.get(0).blocks().equals(List.of(altKey)));

                    // Now raise groundUsd by +3.8% INSIDE the same 5% bucket and verify ZERO FX reads, live card repricing, and re-ranking!
                    Gate gBand = coldInputs(fixture, b);
                    gBand.hold((pos, t) -> t.getName().equals(FX));
                    held[0] = gBand;
                    b.onFx(() -> mkt.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), c.g.getPopulationManager().getPopulation(), us1, origMonth + 1));
                    b.redrawOffice();
                    b.settle(false);
                    List<ham.citybuildersim.ui.LandQuickPicks.Pick> pAfter = b.quickPicksList();
                    List<String> pricesAfter = b.quickPickCardPrices();
                    long fxBandReads = fxReads(gBand);
                    gBand.letGo();

                    ham.citybuildersim.ui.LandQuickPicks.Pick firstAfter = pAfter.get(0);
                    ham.citybuildersim.ui.LandQuickPicks.Pick bigAfter = pAfter.get(pAfter.size() - 1);
                    // Recompute exact live price of bigAfter via quoter + frozenAlt if wholly covered.
                    double liveBigUsd = 0;
                    java.util.LinkedHashSet<Long> rem = new java.util.LinkedHashSet<>(bigAfter.blocks());
                    if (rem.remove(altKey)) liveBigUsd += frozenPrice;
                    for (long[] dr : LandMap.rectangles(rem, lvl)) {
                        liveBigUsd += mkt.quoter().quote(dr[0], dr[1], dr[2], dr[3]).getPriceUsd();
                    }
                    double rateNow = c.g.getForeignAccounts().getRate();
                    String expectedFirstLabel = Formats.INSTANCE.reported(frozenPrice * rateNow);
                    String expectedBigLabel = Formats.INSTANCE.reported(liveBigUsd * rateNow);

                    check("Finding 8/14: repricing cached Earth quick picks on a within-band month turn reads nothing on FX (fxReads=" + fxBandReads + ")",
                            fxBandReads == 0);
                    check("Finding 8/14: within-band draft price rise re-ranks frozen standing offer into slot 0 with exact price ("
                            + firstAfter.blocks() + " usd=" + firstAfter.usd() + " exp=" + frozenPrice + " card=" + pricesAfter.get(0) + " expCard=" + expectedFirstLabel + ")",
                            firstAfter.blocks().equals(List.of(altKey))
                                    && Math.abs(firstAfter.usd() - frozenPrice) <= 1e-5
                                    && pricesAfter.get(0).equals(expectedFirstLabel));
                    check("Finding 8/14: within-band draft quick-pick card displays exact repriced total, not stale cached price (before="
                            + bigUsdBefore + " after=" + bigAfter.usd() + " live=" + liveBigUsd + " card=" + pricesAfter.get(pricesAfter.size() - 1) + " expCard=" + expectedBigLabel + ")",
                            Math.abs(bigAfter.usd() - liveBigUsd) <= 1e-5
                                    && Math.abs(bigAfter.usd() - bigUsdBefore) > 1e-4
                                    && pricesAfter.get(pricesAfter.size() - 1).equals(expectedBigLabel));
                }
            } finally {
                b.onFx(() -> {
                    mkt.putOffers(origListing);
                    mkt.update(lm.getOwnedSqFt(), lm.getAllocatedSqFt(), c.g.getPopulationManager().getPopulation(), origUs, origMonth);
                });
                b.coldQuickPicks();
                b.redrawOffice();
                b.settleQuickPicks();
            }
        }
    }

    /** LND1-B: picking an offer with a typed deposit (and real map clicking beside the panel) waits off-FX for offerRead, shows READING_TYPES & disabled Buy, then updates with exact counts. */
    static void clickAndReadPick(byte[] fixture, LandmassCheck.City c, MapWaitBench b, LandParcel target, long[] at, Gate[] held) throws Exception {
        CityLand land = c.g.getCityLand();
        List<Typed> reading = typedOf(List.of(target), null), complete = typedOf(List.of(target), land);
        boolean hasTyped = !complete.isEmpty() && complete.stream().allMatch(t -> t.words() != null && !t.words().isEmpty() && !t.complete().equals(t.reading()));
        check("fixture: the target offer holds typed deposits whose types differ from the unread tooltip (" + complete.size() + ")", hasTyped);
        check("fixture: the target offer's free ground is on the map clear of the panel", at != null && room(b.screenOf(at[0], at[1])));
        if (!hasTyped || at == null) return;

        // 1. Real primary click on the main map beside the panel: returns immediately with zero FX reads and picks the square.
        Gate gate = coldInputs(fixture, b);
        gate.hold((pos, t) -> t.getName().equals("city-map") || t.getName().equals("land-quote") || t.getName().equals(FX));
        held[0] = gate;
        Run<Object> click = Run.start("real click beside panel", () -> { b.clickPlot(at[0], at[1]); return null; });
        boolean returned = inputReturns(click, gate);
        check("a real click on the main map beside the Land office returns immediately while Earth reads are held", returned);
        check("the real map click reads nothing of the Earth's file on FX", returned && fxReads(gate) == 0);
        check("the real map click picks on the map while keeping the Land office in the panel", returned && b.hasPick() && b.narrow() && "showLandMenu".equals(b.screen()));
        gate.letGo();
        check("the real map click finishes after release", click.ends() && click.threw == null);
        b.draftReady();
        b.settle(false);
        b.closeOffer();
        b.settle(false);

        // 2. Picking the typed listed offer while offerRead is held: Your pick shows disabled Reading ground… and READING_TYPES tooltip, then fills exact counts on release.
        gate = coldInputs(fixture, b);
        held[0] = gate;
        Run<Object> pick = Run.start("typed offer pick", () -> { b.showOffer(target.getId()); b.redrawOffice(); return null; });
        returned = inputReturns(pick, gate);
        check("picking a typed offer returns while offerRead is held in the worker", returned && gate.stuck(1) && b.readPending("offerRead"));
        check("picking the typed offer reads nothing of the Earth's file on FX", returned && fxReads(gate) == 0);
        MapWaitBench.PurchaseState before = returned ? b.purchaseState() : null;
        Run<Boolean> coldBuy = Run.start("cold panel Buy", () -> b.panelBuyState(true));
        boolean coldOk = returned && inputReturns(coldBuy, gate);
        check("while offerRead is held, Your pick's Buy button says Reading ground… and is disabled, and clicking it buys nothing",
                coldOk && Boolean.TRUE.equals(coldBuy.got) && before.equals(b.purchaseState()));
        String unreadTip = returned ? b.pickDepositTooltip() : null;
        check("while offerRead is held, Your pick's Deposits tooltip says " + MapWaitBench.readingTypes() + " and no unread type count",
                returned && reading.stream().allMatch(t -> MapWaitBench.pickSays(unreadTip, t.reading()))
                        && complete.stream().noneMatch(t -> MapWaitBench.pickSays(unreadTip, t.complete())));
        gate.letGo();
        check("the typed offer pick finishes after release", pick.ends() && pick.threw == null);
        b.settle(false);
        String readTip = b.pickDepositTooltip();
        check("once offerRead lands, Your pick redraws with no further event, Buy enabled and exact deposit types",
                !b.readPending("offerRead") && b.panelBuyState(false)
                        && complete.stream().allMatch(t -> MapWaitBench.pickSays(readTip, t.complete()) && MapWaitBench.pickSaysTypes(readTip, t.kind(), t.words())));
        check("once offerRead lands, Your pick's Deposits tooltip no longer says " + MapWaitBench.readingTypes(),
                readTip != null && !readTip.contains(MapWaitBench.readingTypes()));
        check("the whole typed pick and answered redraw read nothing on FX", fxReads(gate) == 0);
        b.closeOffer();
        b.settle(false);
        out.printf("MWT2 office pick: id=%d typedDeposits=%d%n", target.getId(), complete.size());
    }

    /** The screen's thread's reads from the `mark`th of the gate's on: what is read after the purchase is done. */
    static long fxReadsSince(Gate gate, int mark) {
        List<Gate.Read> all = gate.reads();
        long n = 0;
        for (Gate.Read r : all.subList(Math.min(mark, all.size()), all.size())) {
            if (!r.thread.equals(FX)) continue;
            if (n++ < 6) out.println("      the screen's thread reads at " + r.pos + ": " + r.stack);
        }
        return n;
    }

    /** LND1-B: a real purchase through Your pick's Buy button completes on FX with zero Earth reads, and post-purchase quick picks warm off-FX on QUOTES. */
    static void officePurchase(byte[] fixture, LandmassCheck.City c, MapWaitBench b, LandParcel buying, Gate[] held) throws Exception {
        check("fixture: the office is drawn in the panel again for the purchase", b.panelOffice());
        b.settleQuickPicks();
        double price = c.g.landPriceLocal(List.of(buying.getId()));
        check("fixture: the offer is affordable in cash", price > 0 && !c.g.landNeedsFunding(List.of(buying.getId())));
        b.showOffer(buying.getId());
        b.redrawOffice();
        b.settle(false);
        check("fixture: Your pick is warmed and Buy is enabled", !b.readPending("offerRead") && b.panelBuyState(false));
        MapWaitBench.PurchaseState was = b.purchaseState();
        Gate gate = coldRetained(fixture);
        gate.hold((pos, t) -> t.getName().equals("city-map") || t.getName().equals("land-quick-picks") || t.getName().equals(FX));
        held[0] = gate;
        b.coldQuickPicks();
        Run<Boolean> buy = Run.start("real Buy in Your pick", b::pressPanelBuyButton);
        boolean returned = inputReturns(buy, gate);
        check("Your pick's real Buy returns while post-purchase quick picks are held on QUICK_PICKS",
                returned && Boolean.TRUE.equals(buy.got) && gate.stuck(1) && b.quickPicksPending());
        MapWaitBench.PurchaseState now = returned ? b.purchaseState() : was;
        check("the purchase completed: cash fell by its exact price, blocks purchased rose, and the pick cleared",
                returned && was.cash() - now.cash() > 0
                        && Math.abs(was.cash() - now.cash() - price) <= 1e-6 * price
                        && now.purchased() > was.purchased() && !b.hasPick());
        check("the real Buy and its immediate panel redraw read nothing of the Earth's file on FX", returned && fxReads(gate) == 0);
        int lastHeld = gate.reads().size();
        gate.letGo();
        check("the purchase input finishes after release", buy.ends() && buy.threw == null);
        check("after release, post-purchase quick picks settle and repopulate with no further event",
                b.settleQuickPicks() && !b.quickPicksPending() && b.quickPickButtonsShown() > 0);
        check("the post-purchase answered redraw read nothing on FX either", fxReadsSince(gate, lastHeld) == 0);
        long total = fxReads(gate);
        check("the whole purchase and its post-purchase redraw read nothing on FX", total == 0);
        out.printf("MWT3 office purchase: id=%d price=%.2f cash %.2f -> %.2f blocks %d -> %d; screen reads: %d%n",
                buying.getId(), price, was.cash(), now.cash(), was.purchased(), now.purchased(), total);
    }

    /** A generated world reads no file: opening the office answers quick picks at once, and clicking on the map answers immediately with Buy enabled. */
    static void generatedOffice() throws Exception {
        LandmassCheck.City g = new LandmassCheck.City("mwt2-office-rows-generated", World.Key.generated(LandmassCheck.SEED + 11), 40);
        for (int m = 0; m < 2; m++) LandmassCheck.quietly(() -> g.g.toggleNextMonth());
        CityLand land = g.g.getCityLand();
        LandMarket market = g.lm.getMarket();
        check("fixture: the generated world's city is no Earth's, and lists offers", !land.key().earth() && !market.getListing().isEmpty());
        MapWaitBench b = new MapWaitBench(g.g);
        try {
            check("fixture: the generated world's window settles, its office drawn in the panel with buying tools on",
                    b.settle(false) && b.panelOffice());
            check("a generated world answers quick picks at once: never pending and buttons shown immediately",
                    !b.quickPicksPending() && b.quickPickButtonsShown() > 0);
            long[] at = frontierPlot(b, land, market);
            check("fixture: a pickable frontier plot exists on the generated world's map", at != null);
            if (at == null) return;
            double[] bounds = b.freeBounds();
            b.putPlot(at[0], at[1], (bounds[0] + bounds[2]) / 2, bounds[3] / 2);
            b.settle(false);
            b.clickPlot(at[0], at[1]);
            b.draftReady();
            b.settle(false);
            String tip = b.pickDepositTooltip();
            check("a generated world's real click picks immediately with Buy enabled and no reading-ground placeholder",
                    b.hasPick() && !b.readPending("offerRead") && b.panelBuyState(false)
                            && (tip == null || !tip.contains(MapWaitBench.readingTypes())));

            // Finding 21 (REV-LND1-B r2 #5): edited multi-draft L-shape Cash buy, Vault buy, AND Funded buy through the real panel buttons.
            // Zero conditional skips — every fixture is required, and Funded verifies displayed terms, exact debt added, and exact net spend to the cent.
            boolean madeCash = formEditedLShape(b, land, market);
            check("Finding 21 fixture: edited L-shaped multi-draft pick formed via panel map clicks (Cash)", madeCash);
            {
                List<Integer> multiIds = b.pickIds();
                double multiLocal = g.g.landPriceLocal(multiIds);
                b.onFx(() -> g.g.setCashForTest(multiLocal * 3 + 50_000));
                b.redrawOffice();
                b.settle(false);
                double cashBefore = g.g.getCash();
                boolean boughtMulti = madeCash && b.pressPanelBuyButton();
                b.settle(false);
                double cashDebited = cashBefore - g.g.getCash();
                check("Finding 21: edited multi-draft Cash buy via panel Buy debits exact quoted local price to the cent (quoted="
                        + multiLocal + " debited=" + cashDebited + ")",
                        madeCash && boughtMulti && !b.hasPick() && Math.abs(cashDebited - multiLocal) <= 1e-5);
            }

            // Vault buy through panel Buy button on an edited multi-draft L-shape (required unconditionally, never skipped).
            boolean madeVault = formEditedLShape(b, land, market);
            check("Finding 21 fixture: edited L-shaped multi-draft pick formed via panel map clicks (Vault)", madeVault);
            {
                List<Integer> vIds = b.pickIds();
                double vUsd = g.g.landPriceUsd(vIds);
                b.onFx(() -> {
                    g.g.setLandPaidFromVault(true);
                    double need = vUsd + 5_000;
                    double have = g.g.getForeignAccounts().getReservesUsd();
                    if (have < need) g.g.getForeignAccounts().buyReserves((need - have) * g.g.getForeignAccounts().getRate());
                });
                b.redrawOffice();
                b.settle(false);
                double resBefore = g.g.getForeignAccounts().getReservesUsd();
                double cashBeforeV = g.g.getCash();
                boolean boughtV = madeVault && b.pressPanelBuyButton();
                b.settle(false);
                double resDebited = resBefore - g.g.getForeignAccounts().getReservesUsd();
                check("Finding 21: edited multi-draft Vault buy via panel Buy debits exact quoted USD to the cent and moves no cash (quotedUsd="
                        + vUsd + " debitedUsd=" + resDebited + ")",
                        madeVault && boughtV && !b.hasPick() && Math.abs(resDebited - vUsd) <= 1e-5
                                && Math.abs(g.g.getCash() - cashBeforeV) <= 1e-6);
            }

            // Funded buy through panel Buy on credit -> unfolded Bond button on an edited multi-draft L-shape (required unconditionally).
            b.onFx(() -> g.g.setLandPaidFromVault(false));
            b.redrawOffice();
            b.settle(false);
            boolean madeFund = formEditedLShape(b, land, market);
            check("Finding 21 fixture: edited L-shaped multi-draft pick formed via panel map clicks (Funded)", madeFund);
            {
                List<Integer> fIds = b.pickIds();
                double fLocal = g.g.landPriceLocal(fIds);
                b.onFx(() -> g.g.setCashForTest(fLocal * 0.4));
                b.redrawOffice();
                b.settle(false);
                double gap = g.g.landCashGap(fIds);
                GapFunding.Quote expectedBond = GapFunding.paper(g.g, GapFunding.Way.BOND, gap,
                        GapFunding.defaultTerm(GapFunding.Way.BOND), Auction.Cap.DEFAULT);
                boolean quoteCovers = madeFund && expectedBond != null && expectedBond.covers() && expectedBond.paper() != null;
                check("Finding 21 fixture: unfolded bond quote covers edited L-shape gap (" + gap + ")", quoteCovers);

                String expectedShortRow = Formats.INSTANCE.reported(gap);
                String actualShortRow = b.landRowValue("Short by");
                int blocksBeforeF = g.lm.getBlocksPurchased();
                double cashBeforeF = g.g.getCash();
                double debtBeforeF = totalDebtPrincipal(g.g);
                boolean openedFund = quoteCovers && b.pressPanelBuyButton();
                b.settle(false);
                List<String> fundWords = b.panelWords();
                String expectedGapBanner = "short by " + ham.citybuildersim.ui.Money.money(gap);
                String expectedFaceWord = ham.citybuildersim.ui.Money.money(expectedBond.paper().faceValue());
                boolean termsShown = expectedShortRow.equals(actualShortRow)
                        && fundWords.contains(expectedGapBanner)
                        && fundWords.stream().anyMatch(w -> w.contains(expectedFaceWord));
                check("Finding 21: unfolded funding card displays exact Short by (" + expectedShortRow + "), gap banner ("
                        + expectedGapBanner + ") and bond face (" + expectedFaceWord + ")",
                        openedFund && termsShown);

                boolean issuedBond = openedFund && b.pressActionStartingWith(fIds.size() == 1 ? "Buy · " : "Buy " + fIds.size() + " plots · ");
                b.settle(false);
                double debtAdded = totalDebtPrincipal(g.g) - debtBeforeF;
                double expectedFace = expectedBond.paper().faceValue();
                double expectedProceeds = expectedBond.paper().cashReceived();
                double netSpend = cashBeforeF - g.g.getCash();
                double expectedNetSpend = fLocal - expectedProceeds;
                double expectedEndCash = cashBeforeF + expectedProceeds - fLocal;
                check("Finding 21: funded edited L-shape buy via panel Buy on credit matches displayed bond face, net spend, and ending cash to the cent ("
                        + "blocks=" + blocksBeforeF + "->" + g.lm.getBlocksPurchased()
                        + " debtAdded=" + debtAdded + " expFace=" + expectedFace
                        + " netSpend=" + netSpend + " expNet=" + expectedNetSpend
                        + " endCash=" + g.g.getCash() + " expEnd=" + expectedEndCash + ")",
                        quoteCovers && openedFund && issuedBond && !b.hasPick()
                                && g.lm.getBlocksPurchased() == blocksBeforeF + fIds.size()
                                && Math.abs(debtAdded - expectedFace) <= 1e-5
                                && Math.abs(netSpend - expectedNetSpend) <= 1e-5
                                && Math.abs(g.g.getCash() - expectedEndCash) <= 1e-5);
            }
        } finally {
            b.close();
            b.settle(false);
        }
    }

    private static boolean formEditedLShape(MapWaitBench b, CityLand land, LandMarket market) throws Exception {
        int lvl = market.getLevel();
        long maxIdx = (World.SIDE >> lvl) - 1;
        for (long baseKey : findFrontierBlocks(land, lvl)) {
            long bx0 = LandMap.blockX(baseKey), by0 = LandMap.blockY(baseKey);
            long[] p0 = unownedPlotIn(land, LandMap.blockRect(lvl, baseKey));
            if (p0 == null) continue;
            for (long[][] pair : new long[][][] {
                    { { 1, 0 }, { 0, 1 } }, { { -1, 0 }, { 0, 1 } }, { { 1, 0 }, { 0, -1 } }, { { -1, 0 }, { 0, -1 } } }) {
                long bx1 = bx0 + pair[0][0], by1 = by0 + pair[0][1];
                long bx2 = bx0 + pair[1][0], by2 = by0 + pair[1][1];
                if (bx1 < 0 || by1 < 0 || bx1 > maxIdx || by1 > maxIdx || bx2 < 0 || by2 < 0 || bx2 > maxIdx || by2 > maxIdx) continue;
                if (land.grid().cover(lvl, bx1, by1) == LandGrid.ALL || land.grid().cover(lvl, bx2, by2) == LandGrid.ALL) continue;
                long[] p1 = unownedPlotIn(land, LandMap.blockRect(lvl, LandMap.blockKey(bx1, by1)));
                long[] p2 = unownedPlotIn(land, LandMap.blockRect(lvl, LandMap.blockKey(bx2, by2)));
                if (p1 == null || p2 == null) continue;
                b.closeOffer();
                b.settle(false);
                b.clickPlotDirect(p0[0], p0[1]);
                b.clickPlotDirect(p1[0], p1[1]);
                b.clickPlotDirect(p2[0], p2[1]);
                b.draftReady();
                b.redrawOffice();
                b.settle(false);
                if (b.pickIds().stream().filter(id -> id < 0).count() >= 2) return true;
            }
        }
        return false;
    }

    private static double totalDebtPrincipal(Game g) {
        double sum = 0;
        for (Debt d : g.getDebtManager().getDebt()) sum += d.getOustandingPrincipal();
        return sum;
    }

    private static long[] unownedPlotIn(CityLand land, long[] r) {
        for (long y = r[1]; y < r[3]; y++) {
            for (long x = r[0]; x < r[2]; x++) {
                if (!land.ownsPlot(x, y)) return new long[] { x, y };
            }
        }
        return null;
    }

    static Deposit freeField(CityLand land) {
        Deposit sample = null;
        long reach = World.TILE * 256L;
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            for (Deposit field : LandMap.fieldsIn(land, r, land.siteX() - reach, land.siteY() - reach,
                    land.siteX() + reach, land.siteY() + reach, 32)) {
                if (field.cell() >= 0 && !land.isPart(field) && !land.ownsPlot(field.x(), field.y())) { sample = field; break; }
            }
            if (sample != null) break;
        }
        return sample;
    }

}
