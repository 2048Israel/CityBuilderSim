package ham.citybuildersim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * The planet's picture: a code a texel on a latitude-longitude grid at ARCMIN - a World class and, since ET1, its relief - made from the Earth's data by the far rule through the grid's camera - ice and desert, the forest dithered, the rivers wide enough for a texel - and a frame of the globe drawn from it, each pixel's orthographic inverse then its texel.
 *
 * WHY THIS EXISTS (0.7.132, batch E8; docs/studies/spec-globe.md 3.6,
 * Jerus's Q5). The globe's widest views (GlobeFrame's PICTURE tier) show the
 * whole planet at 17.6 km a pixel and more; drawing every pixel through the
 * far rule would read the data afresh at every turn. The founding globe
 * (E4) kept a picture of the planet at 12' of colours blended from the
 * shares - no rivers, and a desert in the beach's colour - so both globes
 * drew the planet unlike the map. This picture is the map's own ground: the
 * far rule (EarthTerrain.farTerrain()) through a latitude-longitude grid's
 * camera (EarthTerrain.grid()), a texel the 4' far layers' own cell, its
 * class what the far view would draw there - the sea at the far land's
 * half-contour, the large lakes, ice and the desert by land cover's bits,
 * the forest dithered from the fixed grid (EarthTerrain.globeDither()), and
 * the rivers stroked at least FAR_RIVER_SHARE of a texel wide (89 m and
 * wider at 4') with the small lakes.
 *
 * Made once for each Earth file and never saved (of()): FIRST_ARCMIN first,
 * a ninth of the texels, then ARCMIN (★E8). It is a pure function of the
 * data: the seed's detail is below a texel (every noise octave at its mean),
 * and the globe's dither is the point's, not the city's.
 *
 * A FRAME (frame()) is a view's pixels, each through the view's orthographic
 * inverse (EarthProj.Ortho) to its texel and the texel's colour, space off
 * the disc - in bands of rows, one a core. GlobeCheck holds the picture's
 * land per 1-degree cell against the far layers', and a frame's time.
 *
 * ON SCREEN (0.7.135, batch E9): every frame of the globe - this picture's,
 * and the GROUND tier's composed by GlobeFrame.ground() - is cut into bands
 * on one pool of daemon threads, a core each (bands(); E8's frame() made a
 * pool a call); the pictures are made on a thread of their own the first
 * time a screen asks (prepare(), best()); and the founding screen's globe
 * is drawn by view(), the picture and then the far rule through the camera,
 * so both screens draw the same planet in the same colours (spec-globe 3.8,
 * Jerus's Q7) - MapCheck 13 holds it.
 *
 * THE RELIEF (ET1 slice D; spec-earth2-terrain 9.3): the picture's byte is a
 * CODE, the texel's World class in its low CLASS_BITS bits and its relief
 * (World.FLAT to VERY_STEEP, the far rule's: the shares of the 4' blocks
 * under the texel against the camera's dither, so a range is grey in as many
 * texels as the data's shares say) above them: relief x World.CLASSES +
 * class, 0 to CODES - 1, the order TileRaster's colour table is in
 * (TileRaster.codeColours()), so a frame colours a texel by one lookup and
 * mountains read grey from orbit while snow stays white (ice has no relief:
 * its code is its class). WHY NOT MORE CLASSES: World's classes are what
 * every reader that counts them knows; a code is this picture's own, and
 * texel(), at() and the class counts read the class alone, as they did. An
 * earth-1 file or a generated world has all FLAT: its codes are its classes.
 */
public final class GlobePicture {

    /** The picture's texel, in minutes of arc: 4, the far layers' own cell (spec-globe 3.6) - 5,400 x 2,700 texels, a byte each, 14.6 MB. */
    public static final int ARCMIN = 4;

    /** The picture made first, in minutes of arc: 12, three far cells a side, a ninth of the texels (spec-globe 3.6's est., ★E8) - the founding globe's own picture's texel until 0.7.135, when it came to draw this one. */
    public static final int FIRST_ARCMIN = 12;

    /** The picture is made a band of this many degrees of latitude at a time, one camera each, a thread a band: 1 (10 until MWT1, ★E8), since a thread told to go (run()) goes at its band's end - 18 bands were all begun at once on 18 threads and more, so none was given back; of 180, a band is 0.15 s of one core and the picture costs what it did. A whole degree, so that a 1-degree tile's slope is one band's. */
    public static final int BAND_DEG = 1;

    /** A texel's height on the ground, km: its arc on the sphere (EarthTerrain.M_A_DEGREE). */
    public static double texelKm(int arcmin) { return arcmin / 60.0 * EarthTerrain.M_A_DEGREE / 1000; }

    /** The bits of a texel's code that hold its World class: 3 (World.CLASSES is 8, 1 << CLASS_BITS - checked below); its relief is above them. */
    public static final int CLASS_BITS = 3;

    /** A code's class: its low CLASS_BITS bits. */
    public static final int CLASS_MASK = (1 << CLASS_BITS) - 1;

    /** How many codes there are: World.RELIEFS x World.CLASSES, 32 - the length of a table of colours a texel indexes (TileRaster.codeColours()). */
    public static final int CODES = World.RELIEFS << CLASS_BITS;

    static {
        if (World.CLASSES != 1 << CLASS_BITS) throw new IllegalStateException("the picture's code holds " + CLASS_BITS + " bits of class; World has " + World.CLASSES);
    }

    /** The code of a texel of World class `cover` and relief `relief`: relief x World.CLASSES + class (the class alone at FLAT). */
    public static byte code(int cover, int relief) { return (byte) (relief << CLASS_BITS | cover); }

    /** A code's World class. */
    public static int classOf(int code) { return code & CLASS_MASK; }

    /** A code's relief (World.FLAT to VERY_STEEP). */
    public static int reliefOf(int code) { return code >> CLASS_BITS; }

    private final int arcmin, cols, rows;
    private final double perDeg;
    private final byte[] texels;
    private final String identity;
    private final double madeMs;

    private GlobePicture(int arcmin, byte[] texels, String identity, double madeMs) {
        this.arcmin = arcmin;
        this.cols = 360 * 60 / arcmin;
        this.rows = 180 * 60 / arcmin;
        this.perDeg = 60.0 / arcmin;
        this.texels = texels;
        this.identity = identity;
        this.madeMs = madeMs;
    }

    /** The picture's texel, minutes of arc. */
    public int arcmin() { return arcmin; }
    /** Its texels across (from 180 W) and down (from 90 N). */
    public int cols() { return cols; }
    public int rows() { return rows; }
    /** The data it was made from, by identity. */
    public String identity() { return identity; }
    /** How long it took to make, ms on the wall clock. */
    public double madeMs() { return madeMs; }
    /** What it holds, bytes: a byte a texel. */
    public long bytes() { return texels.length; }

    /** Texel (row, col)'s World class (its code without the relief). */
    public byte texel(int row, int col) { return (byte) (texels[row * cols + col] & CLASS_MASK); }

    /** Texel (row, col)'s code: its class and relief (code()). */
    public byte texelCode(int row, int col) { return texels[row * cols + col]; }

    /** Its texels' codes, row by row from the north: shared, do not write into it (GlobeCheck's); classOf() reads a code's class. */
    byte[] texels() { return texels; }

    /** The World class of the texel (lat, lon) lies in. */
    public byte at(double lat, double lon) {
        return (byte) (texels[row(lat) * cols + col(lon)] & CLASS_MASK);
    }

    /** The code of the texel (lat, lon) lies in: its class and its relief. */
    public byte codeAt(double lat, double lon) {
        return texels[row(lat) * cols + col(lon)];
    }

    /** The relief of the texel (lat, lon) lies in: World.FLAT to VERY_STEEP. */
    public int reliefAt(double lat, double lon) {
        return reliefOf(texels[row(lat) * cols + col(lon)]);
    }

    private int row(double lat) {
        int r = (int) ((90 - lat) * perDeg);
        return r < 0 ? 0 : r >= rows ? rows - 1 : r;
    }

    private int col(double lon) {
        int c = (int) ((lon + 180) * perDeg);
        return c < 0 ? 0 : c >= cols ? cols - 1 : c;
    }

    /* ----- making it ----- */

    /** The data's picture at `arcmin` (a divisor of 60), made on `threads` threads a band each: the far rule through the grid's camera (EarthTerrain.grid()). */
    public static GlobePicture make(EarthData d, int arcmin, int threads) {
        return make(d, arcmin, () -> threads);
    }

    private static GlobePicture make(EarthData d, int arcmin, IntSupplier threads) {
        if (arcmin <= 0 || 60 % arcmin != 0) throw new IllegalArgumentException("a texel of " + arcmin + "' does not divide a degree");
        long t0 = System.nanoTime();
        String id = EarthTerrain.use(d);
        EarthTerrain e = new EarthTerrain(World.Key.earth(0, 0, 0, id));
        byte[] texels = new byte[360 * (60 / arcmin) * 180 * (60 / arcmin)];
        run(jobs(e, arcmin, BAND_DEG, texels), threads);
        return new GlobePicture(arcmin, texels, id, (System.nanoTime() - t0) / 1e6);
    }

    /** The jobs a picture is made by, into `texels`: a band of `deg` degrees of latitude each, from the north (make()'s: BAND_DEG). */
    static List<Runnable> jobs(EarthTerrain e, int arcmin, int deg, byte[] texels) {
        int perDeg = 60 / arcmin, cols = 360 * perDeg, bandRows = deg * perDeg, bands = 180 / deg;
        List<Runnable> jobs = new ArrayList<>();
        for (int b = 0; b < bands; b++) {
            int row0 = b * bandRows;
            jobs.add(() -> {
                byte[] band = new byte[cols * bandRows], relief = new byte[cols * bandRows];
                e.farTerrain(e.grid(arcmin, row0, bandRows), band, relief);
                for (int k = 0; k < band.length; k++) band[k] = code(band[k], relief[k]);
                System.arraycopy(band, 0, texels, row0 * cols, band.length);
            });
        }
        return jobs;
    }

    /** Jobs run in their order on `threads` threads (on this one alone at one), waited for: asked again before each job, so a making told to use fewer (inPlay()) lets threads go as they finish one. */
    static void run(List<Runnable> jobs, IntSupplier threads) {
        int n = threads.getAsInt();
        if (n <= 1) {
            for (Runnable r : jobs) r.run();
            return;
        }
        ExecutorService pool = Executors.newFixedThreadPool(n, r -> {
            Thread t = new Thread(r, "globe-picture");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);        // beside the clock and the screen: what they wait for of it lifts it (EarthMemory)
            return t;
        });
        AtomicInteger next = new AtomicInteger();
        try {
            List<Future<?>> fs = new ArrayList<>();
            for (int k = 0; k < n; k++) {
                int mine = k;
                fs.add(pool.submit(() -> {
                    while (mine == 0 || mine < threads.getAsInt()) {
                        int job = next.getAndIncrement();
                        if (job >= jobs.size()) return;
                        jobs.get(job).run();
                    }
                }));
            }
            for (Future<?> f : fs) f.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        } catch (java.util.concurrent.ExecutionException ex) {
            throw new IllegalStateException(ex.getCause());
        } finally {
            next.set(jobs.size());      // a job that failed, or a wait that was interrupted: no other job is begun
            pool.shutdown();
        }
    }

    /** The pictures made, by the data's identity and texel: once for each Earth file, never saved. */
    private static final Map<String, GlobePicture> KEPT = new HashMap<>();

    /** The data's picture at `arcmin`, made the first time it is asked for (on as many threads as there are cores) and kept - FIRST_ARCMIN then ARCMIN, as the globe asks. */
    public static GlobePicture of(EarthData d, int arcmin) {
        return of(d, arcmin, GlobePicture::cores);
    }

    private static GlobePicture of(EarthData d, int arcmin, IntSupplier threads) {
        String key = d.identity() + "@" + arcmin;
        GlobePicture kept = locked(() -> KEPT.get(key));
        if (kept != null) return kept;
        GlobePicture p = make(d, arcmin, threads);
        return locked(() -> {
            GlobePicture q = KEPT.putIfAbsent(key, p);
            return q != null ? q : p;
        });
    }

    /** Something done under the pictures' one lock, KEPT's and MAKING's, which the screen takes every frame: at normal priority for as long, whoever does it. */
    static <T> T locked(Supplier<T> what) {
        int was = EarthMemory.ceiling();
        try {
            synchronized (KEPT) { return what.get(); }
        } finally {
            EarthMemory.backTo(was);
        }
    }

    /* ----- a frame ----- */

    /**
     * Rows j0 to j1 - 1 of a frame of the view `f` into out (width x height,
     * a pixel an int): each pixel's centre through the view's orthographic
     * inverse to its texel, the texel's colour from `colours` - by its code
     * from a table of CODES (colours(): TileRaster.codeColours(), or the
     * screen's dimmed), by its class alone from one of World.CLASSES
     * (TileRaster.GROUND: the cover without its relief, as before ET1) -
     * `space` off the disc.
     */
    public void frame(GlobeFrame f, int[] colours, int space, int[] out, int j0, int j1) {
        int mask = colours.length >= CODES ? 0xff : CLASS_MASK;
        EarthProj.Ortho o = f.ortho();
        int w = (int) f.width();
        double m = f.kmPx() * 1000, cx = f.width() / 2, cy = f.height() / 2;
        double[] ll = new double[2];
        for (int j = j0; j < j1; j++) {
            double y = (cy - j - 0.5) * m;
            int row = j * w;
            for (int i = 0; i < w; i++) {
                if (!o.inverse((i + 0.5 - cx) * m, y, ll)) {
                    out[row + i] = space;
                    continue;
                }
                out[row + i] = colours[texels[row(ll[0]) * cols + col(ll[1])] & mask];
            }
        }
    }

    /** ...the whole frame, in bands of rows, one a thread (`threads`; this one alone at one) - on the one pool the globe's frames share (FRAMES, since 0.7.135). */
    public void frame(GlobeFrame f, int[] colours, int space, int[] out, int threads) {
        int h = (int) f.height();
        if (threads <= 1) {
            frame(f, colours, space, out, 0, h);
            return;
        }
        bands(h, threads, (j0, j1) -> frame(f, colours, space, out, j0, j1));
    }

    /* =====================================================================
       THE FRAMES' POOL (0.7.135, batch E9; E8's notes 7: frame() made a pool
       a call): one pool of daemon threads, one a core, that every frame of
       the globe is cut into bands on - the land office's map and the
       founding screen's globe alike - made the first time a frame asks
       ===================================================================== */

    /** Rows j0 to j1 - 1 of a frame. */
    public interface Rows { void run(int j0, int j1); }

    private static volatile ExecutorService frames;

    /** The pool: as many threads as there are cores, daemons, made once. */
    static ExecutorService frames() {
        ExecutorService p = frames;
        if (p != null) return p;
        synchronized (GlobePicture.class) {
            if (frames == null) {
                int n = Math.max(1, Runtime.getRuntime().availableProcessors());
                frames = Executors.newFixedThreadPool(n, r -> {
                    Thread t = new Thread(r, "globe-frames");
                    t.setDaemon(true);
                    return t;
                });
            }
            return frames;
        }
    }

    /** The threads a frame is cut into bands for: one a core. */
    public static int cores() { return Math.max(1, Runtime.getRuntime().availableProcessors()); }

    /** A frame's `rows` rows cut into `threads` bands, run on the pool and waited for (on this thread alone at one). */
    public static void bands(int rows, int threads, Rows job) {
        if (threads <= 1 || rows < 2) {
            job.run(0, rows);
            return;
        }
        List<Runnable> jobs = new ArrayList<>();
        for (int b = 0; b < threads; b++) {
            int j0 = b * rows / threads, j1 = (b + 1) * rows / threads;
            if (j1 > j0) jobs.add(() -> job.run(j0, j1));
        }
        ExecutorService pool = frames();
        try {
            List<Future<?>> fs = new ArrayList<>();
            for (Runnable r : jobs) fs.add(pool.submit(r));
            for (Future<?> f : fs) f.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);
        } catch (java.util.concurrent.ExecutionException ex) {
            throw new IllegalStateException(ex.getCause());
        }
    }

    /* ----- what both screens draw it with ----- */

    /** The ground's colours as the globe draws them, by code (CODES of them: a class and its relief, TileRaster.codeColours(), whose FLAT row is TileRaster.GROUND), or (`dimmed`) the world off the city's land as the expanded map dims it (TileRaster.UNOWNED_DIM; spec-globe 3.7) - the far nodes' own. */
    public static int[] colours(boolean dimmed) {
        int[] c = TileRaster.codeColours();
        if (dimmed) for (int k = 0; k < c.length; k++) c[k] = TileRaster.blend(c[k], TileRaster.VOID, TileRaster.UNOWNED_DIM);
        return c;
    }

    /** Space round the globe: the map's own void (TileRaster.VOID), as the plane draws past the planet's rim. */
    public static final int SPACE = TileRaster.VOID;

    /**
     * A view of the globe in its own tier, into out (a pixel an int, the
     * view's width a row), on the calling thread and the pool - the founding
     * screen's globe (0.7.135, spec-globe 3.8): in the PICTURE tier this
     * picture's frame; wider than the handoff closer, the far rule through
     * the camera (GlobeFrame.groundCodes()) on the Earth world `key` names,
     * a piece a band; `space` off the disc. Closer than the handoff the
     * founding screen draws the ground round the view's centre itself.
     */
    public void view(GlobeFrame f, World.Key key, int[] colours, int space, int[] out) {
        int w = (int) f.width(), h = (int) f.height();
        if (f.tier() == GlobeFrame.PICTURE) {
            frame(f, colours, space, out, cores());
            return;
        }
        double m = f.kmPx() * 1000, cx = f.width() / 2, cy = f.height() / 2;
        bands(h, cores(), (j0, j1) -> {
            byte[] g = f.groundCodes(key, 0, j0, w, j1 - j0);
            for (int j = j0; j < j1; j++) {
                double y = (cy - j - 0.5) * m;
                for (int i = 0; i < w; i++) {
                    out[j * w + i] = EarthProj.Ortho.onDisc((i + 0.5 - cx) * m, y) ? colours[g[(j - j0) * w + i]] : space;
                }
            }
        });
    }

    /* ----- made away from the screen ----- */

    /** Whether a city's map has been open in this run (inPlay()). */
    private static volatile boolean played;

    /** The share of the cores a picture is made on once a city's clock may run (MWT1): one in 4, one at least - the screen, the month and the month's own threads have the rest. */
    static final int PLAY_CORES_SHARE = 4;

    /** The threads a picture is made on, asked again as it goes: every core before any city's map has been open - the founding screen's, where no clock runs and the globe is what the player waits for - and a quarter of them (PLAY_CORES_SHARE) from then on, a picture begun on the founding screen too. */
    static int threads() {
        return played ? Math.max(1, cores() / PLAY_CORES_SHARE) : cores();
    }

    /** A city's map is open, so its clock may run: from now on a picture, the one being made too, is made on a share of the cores (threads()). */
    public static void inPlay() {
        if (!played) played = true;
    }

    /** The identities whose pictures are being made, and who to tell as each is kept. */
    private static final Map<String, List<Runnable>> MAKING = new HashMap<>();

    /** The Earth's data an Earth world is drawn from (the screen's way to its picture); null for a generated world. */
    public static EarthData dataOf(World.Key key) {
        World w = World.of(key);
        return w.isEarth() ? w.earthTerrain().data() : null;
    }

    /** The finest picture kept of the data: ARCMIN's once it is made, FIRST_ARCMIN's before, null before either. */
    public static GlobePicture best(EarthData d) {
        String id = d.identity();
        return locked(() -> {
            GlobePicture p = KEPT.get(id + "@" + ARCMIN);
            return p != null ? p : KEPT.get(id + "@" + FIRST_ARCMIN);
        });
    }

    /** Whether the data's pictures are being made (prepare()). */
    public static boolean making(EarthData d) {
        String id = d.identity();
        return locked(() -> MAKING.containsKey(id));
    }

    /** As at the game's start - no picture kept, no city's map opened: a check's, to see one made again. */
    static void forgetForTest() {
        locked(() -> { KEPT.clear(); return null; });
        played = false;
    }

    /** Whether a planet's picture is being made (prepare()), for a bench's wait for a page (Arrival, REV-SSP1). */
    public static boolean making() {
        return locked(() -> !MAKING.isEmpty());
    }

    /** The pictures prepare() has finished, ever, each counted after those who asked were told: a bench's wait looks once more after one (Arrival, REV-SSP1's re-check). */
    public static int made() {
        return MADE.get();
    }

    private static final AtomicInteger MADE = new AtomicInteger();

    /** The data's pictures made on a thread of their own if they are not kept - FIRST_ARCMIN, then ARCMIN (spec-globe 3.6) - and `kept` run on that thread after each (every caller's, while they are made); the screens draw best() meanwhile. */
    public static void prepare(EarthData d, Runnable kept) {
        String id = d.identity();
        prepare(id, kept, () -> KEPT.containsKey(id + "@" + ARCMIN), told -> {
            for (int arcmin : new int[] { FIRST_ARCMIN, ARCMIN }) {
                of(d, arcmin, GlobePicture::threads);
                told.run();
            }
        }, null);
    }

    /**
     * prepare()'s making for any id: none begun while `isKept` says the pictures are kept (asked under the lock), else `make` run on
     * a thread of its own, handed the step that tells every caller, and then, under the lock in one step, the id no longer making and
     * the picture counted made, so no look between the two sees neither (REV-SSP1's re-check: a look that found nothing making and the
     * count not yet moved took the page for arrived while the callers' replies still waited). `done`, Arrival's check's (FrameCheck
     * 15, a making without the Earth), runs on the maker after it: null in the game.
     */
    static void prepare(String id, Runnable kept, java.util.function.BooleanSupplier isKept, java.util.function.Consumer<Runnable> make,
            Runnable done) {
        boolean ours = locked(() -> {
            if (isKept.getAsBoolean()) return false;
            List<Runnable> told = MAKING.get(id);
            boolean none = told == null;
            if (none) MAKING.put(id, told = new ArrayList<>());
            if (kept != null) told.add(kept);
            return none;
        });
        if (!ours) return;
        Thread t = new Thread(() -> {
            try {
                make.accept(() -> tell(locked(() -> new ArrayList<>(MAKING.get(id)))));
            } catch (RuntimeException e) {
                System.out.println("The planet's picture could not be made: " + e);
            } finally {
                locked(() -> {
                    MAKING.remove(id);
                    return MADE.incrementAndGet();
                });
                if (done != null) done.run();
            }
        }, "globe-picture");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    /** Those who asked told, at normal priority: what they do may be behind a lock of the screen's. */
    private static void tell(List<Runnable> told) {
        int was = EarthMemory.ceiling();
        try {
            for (Runnable r : told) r.run();
        } finally {
            EarthMemory.backTo(was);
        }
    }
}
