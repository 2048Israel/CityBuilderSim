package ham.citybuildersim;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Everything the game prints, written somewhere a player can find it.
 *
 * WHY
 *
 * This codebase talks. It prints monthly reports, "Buildings loaded from...",
 * "Autosave failed", the construction-format warning, the reason a load was
 * refused. All of it goes to System.out - and in a packaged build there is no
 * console attached, so every one of those lines is written to nowhere.
 *
 * That is the difference between a bug report and a shrug. A player says "it
 * broke"; without this there is nothing to read, and the most useful thing the
 * game already knew about its own failure was thrown away at the moment it
 * happened.
 *
 * HOW
 *
 * System.out and System.err are replaced with streams that write to BOTH the
 * original destination and a file. Nothing else in the game changes - every
 * existing println is now a log line, which is the point: a logging system that
 * needs a thousand call sites edited does not get adopted.
 *
 * TWO FILES
 *
 * On start, the previous log is moved aside rather than appended to. So there
 * are always exactly two: the run happening now, and the one before it. That
 * second file is the important one - the usual sequence is that something goes
 * wrong, the player restarts, and only then thinks to ask for the log.
 *
 * PAST THE CAP, FAILURES STILL GET THROUGH (0.7.50)
 *
 * Jerus's 0.7.49 game froze after its log had reached the cap, throwing on
 * every frame, and the file showed none of it: the trigger and the freeze
 * were both past the end. Ordinary output still stops at the cap; a failure
 * - the crash handler's, or any other failure() - is still written, each one
 * once by its first lines, until FAILURE_BYTES more have gone in.
 *
 * THE CONSOLE NEVER STOPS THE GAME (FRZ2)
 *
 * 0.9.317 froze twice run from NetBeans, its JavaFX thread waiting in
 * println on an Output window that had stopped reading. The file is still
 * written on the caller's thread, so a crash keeps its tail; the console is
 * printed on a thread of its own (Console), which drops the lines it cannot
 * hold, each whole, and says so, and never makes the game wait.
 *
 * NEVER THROWS
 *
 * If the log cannot be opened - read-only folder, disk full, no permission -
 * the game keeps its ordinary streams and carries on. A game that refuses to
 * start because it could not open its own log file would be a worse bug than
 * any it was meant to help diagnose.
 */
public final class GameLog {

    public static final String LOG_FILE = "log.txt";
    public static final String PREVIOUS_LOG_FILE = "log-previous.txt";

    /**
     * The cap on ordinary output: once either stream has written more than
     * this to the file, the file says so and from then takes failures alone,
     * FAILURE_BYTES more of them (0.7.50; until then, nothing more). It is
     * not rotated mid-run: the previous run's log is moved aside at start
     * (TWO FILES).
     *
     * A hundred-year fast-forward prints a report per month; without a cap the
     * log would be the largest thing the game ever wrote. Two megabytes is
     * thousands of months and still opens instantly in Notepad.
     */
    private static final long MAX_BYTES = 2_000_000;

    /**
     * How much more the file takes past the cap, in failures alone (0.7.50):
     * a tenth of the cap.
     */
    static final long FAILURE_BYTES = 200_000;

    /**
     * How many of a failure's lines make it the same failure as one already
     * written past the cap: what it says (without the time), the exception
     * and its message, and the first two frames.
     */
    static final int FIRST_LINES = 4;

    /**
     * What a console half holds, in bytes, while nothing reads it (FRZ2):
     * past this a line for the console is dropped rather than waited for,
     * and the file, which has every line, says so once; half the log's cap.
     */
    static final long CONSOLE_ROOM = MAX_BYTES / 2;

    /**
     * What each line a console half holds costs its room besides its bytes,
     * the queue's node and the array's header (REV-FRZ2): so a console stuck
     * behind empty lines holds no more memory than its room says.
     */
    static final long CONSOLE_LINE_COST = 64;

    /**
     * How long the game's exit waits for each console to print what it
     * still holds (FRZ2): a console that reads takes far less, and one
     * that does not is given this and no more.
     */
    static final long CONSOLE_EXIT_WAIT_MS = 1_000;

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static PrintStream originalOut;
    private static PrintStream originalErr;
    private static Path logPath;
    private static boolean started;

    /** The file both streams write to, and what it takes past the cap; null until start(). */
    private static volatile Sink sink;

    private GameLog() { }

    /** Where the log is, or null if logging never started. */
    public static Path file() {
        return logPath;
    }

    public static boolean isRunning() {
        return started;
    }

    /**
     * Begins logging into the save folder. Safe to call more than once.
     */
    public static synchronized void start(GameFiles files) {

        if (started || files == null) return;

        try {
            Path directory = files.getDirectory();
            Files.createDirectories(directory);

            Path current = directory.resolve(LOG_FILE);
            rotate(current, directory.resolve(PREVIOUS_LOG_FILE));

            OutputStream fileStream = new FileOutputStream(current.toFile(), true);
            Sink shared = new Sink(fileStream, FAILURE_BYTES);

            originalOut = System.out;
            originalErr = System.err;

            // autoflush, because the log matters most in the run that crashed -
            // and a buffered tail is exactly the part that would be lost.
            // The consoles print on threads of their own (FRZ2), and the
            // exit waits a moment for what they still hold.
            Console out = Console.start(originalOut, "cbs-console-out", CONSOLE_ROOM);
            Console err = Console.start(originalErr, "cbs-console-err", CONSOLE_ROOM);
            System.setOut(new PrintStream(
                    new TeeStream(out, shared, MAX_BYTES), true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(
                    new TeeStream(err, shared, MAX_BYTES), true, StandardCharsets.UTF_8));
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    out.finish();
                    err.finish();
                    if (out.awaitIdle(CONSOLE_EXIT_WAIT_MS)) err.awaitIdle(CONSOLE_EXIT_WAIT_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "cbs-console-exit"));
            sink = shared;

            logPath = current;
            started = true;

            System.out.println();
            System.out.println("================================================");
            System.out.println(GameVersion.title() + " started "
                    + LocalDateTime.now());
            System.out.println("Java " + System.getProperty("java.version")
                    + " on " + System.getProperty("os.name"));
            System.out.println("Saves: " + directory);
            System.out.println("================================================");

        } catch (IOException | RuntimeException e) {
            // Keep the ordinary streams and say so on them. Not fatal.
            System.out.println("Could not open the log file: " + e.getMessage());
            started = false;
        }
    }

    /** A line that is worth finding later, stamped with the time. */
    public static void note(String message) {
        System.out.println("[" + LocalDateTime.now().format(STAMP) + "] " + message);
    }

    /**
     * A failure, with its stack trace, in one place in the file - and past
     * the cap (0.7.50), still in the file, once for its first lines.
     */
    public static void failure(String context, Throwable cause) {
        String entry = entry(LocalDateTime.now().format(STAMP), context, cause);
        System.out.print(entry);
        Sink s = sink;
        if (s != null && s.capped()) s.failure(firstLines(context, cause), entry);
    }

    /** The lines failure() writes, as one string: the same lines, in the same order, it always printed one by one. */
    static String entry(String time, String context, Throwable cause) {
        String nl = System.lineSeparator();
        StringBuilder s = new StringBuilder();
        s.append(nl);
        s.append("!!! ").append(time).append("  ").append(context).append(nl);
        if (cause != null) {
            s.append("    ").append(cause.getClass().getName()).append(": ").append(cause.getMessage()).append(nl);
            for (StackTraceElement frame : cause.getStackTrace()) {
                s.append("      at ").append(frame).append(nl);
            }
            Throwable inner = cause.getCause();
            while (inner != null && inner != cause) {
                s.append("    caused by ").append(inner.getClass().getName()).append(": ")
                        .append(inner.getMessage()).append(nl);
                inner = inner.getCause();
            }
        }
        s.append(nl);
        return s.toString();
    }

    /**
     * What makes two failures the same one past the cap: FIRST_LINES of it -
     * what it says without the time, the exception and its message, and the
     * first frames. A freeze that throws on every frame is one entry.
     */
    static String firstLines(String context, Throwable cause) {
        StringBuilder s = new StringBuilder(String.valueOf(context));
        if (cause != null) {
            s.append('\n').append(cause.getClass().getName()).append(": ").append(cause.getMessage());
            StackTraceElement[] frames = cause.getStackTrace();
            for (int i = 0; i < frames.length && i < FIRST_LINES - 2; i++) s.append('\n').append(frames[i]);
        }
        return s.toString();
    }

    private static void rotate(Path current, Path previous) {
        try {
            if (SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "log rotation", current, () -> SaveInputs.exists(current))) {
                Files.move(current, previous, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            // Appending to a big old log beats not logging.
        }
    }

    /**
     * The log file, shared by the two streams (0.7.50): everything until the
     * cap, then failures alone - each once by its first lines, until
     * `failureRoom` more bytes have gone in, when it says so and closes.
     */
    static final class Sink {

        private OutputStream file;
        private final long failureRoom;
        private boolean capped;
        private long failureBytes;
        private final Set<String> seen = new HashSet<>();

        Sink(OutputStream file, long failureRoom) {
            this.file = file;
            this.failureRoom = failureRoom;
        }

        /** Ordinary output: written until the cap, and false once nothing ordinary is. */
        synchronized boolean write(byte[] b, int off, int len) {
            if (file == null || capped) return false;
            try {
                file.write(b, off, len);
                return true;
            } catch (IOException e) {
                // The disk went away mid-run. Carry on with the console.
                file = null;
                return false;
            }
        }

        /** The cap reached: said once in the file, which takes failures alone from here. */
        synchronized void reachCap(long cap) {
            if (capped || file == null) return;
            capped = true;
            try {
                // Stop rather than grow without limit. The console half
                // keeps working, and a truncated log says so.
                file.write(("\n... log size limit reached (" + cap
                        + " bytes). Further output is not being written, except failures:"
                        + " each one once, up to " + failureRoom + " bytes more.\n")
                        .getBytes(StandardCharsets.UTF_8));
                file.flush();
            } catch (IOException e) {
                file = null;
            }
        }

        synchronized boolean capped() {
            return capped;
        }

        /**
         * A failure past the cap: written whole unless one with the same
         * first lines already was, while there is room. True if it went in.
         */
        synchronized boolean failure(String firstLines, String entry) {
            if (!capped || file == null || !seen.add(firstLines)) return false;
            byte[] bytes = entry.getBytes(StandardCharsets.UTF_8);
            try {
                if (failureBytes + bytes.length > failureRoom) {
                    file.write(("\n... and the " + failureRoom + " bytes for failures past the limit"
                            + " are used up. Nothing more is written.\n").getBytes(StandardCharsets.UTF_8));
                    file.flush();
                    file.close();
                    file = null;
                    return false;
                }
                file.write(bytes);
                file.flush();
                failureBytes += bytes.length;
                return true;
            } catch (IOException e) {
                file = null;
                return false;
            }
        }

        synchronized void flush() {
            if (file != null) {
                try { file.flush(); } catch (IOException ignored) { }
            }
        }
    }

    /**
     * Writes to two places at once: the file on the caller's thread, so a
     * crash keeps its tail, and the console through its own thread (FRZ2).
     *
     * The console half is what makes this invisible when run from NetBeans -
     * the output window still works exactly as it did, as long as it reads.
     * When it does not, the game no longer waits for it (Console).
     */
    static final class TeeStream extends OutputStream {

        /**
         * Said once in the file, on a line of its own at this stream's first
         * line end after the write in which its console first lost a line
         * (FRZ2): the file takes each write before the console is offered it
         * (REV-FRZ2-r2), so the notice follows that write rather than cut it.
         */
        static final String DROPPING = "... the console stopped reading near here, so lines from about here on,"
                + " while it does not, were not sent to it. This file has every line.";

        private final Console console;
        private final Sink file;
        private final long cap;
        private long written;
        /** Whether the console has lost a line yet; guarded by the file's Sink. */
        private boolean droppingSeen;
        /** Whether the notice waits for this stream's next line end; guarded by the file's Sink. */
        private boolean droppingDue;
        /** RobustnessCheck's (REV-FRZ2-r2): run just before the notice goes in, inside the Sink's lock; null in the game. */
        Runnable beforeDropping;

        TeeStream(Console console, Sink file, long cap) {
            this.console = console;
            this.file = file;
            this.cap = cap;
        }

        @Override public void write(int b) {
            write(new byte[] { (byte) b }, 0, 1);
        }

        /**
         * The write to both: the file first and whole (cut only at a line end
         * to say there, once, that the console lost lines), then the console.
         */
        @Override public void write(byte[] b, int off, int len) {
            // The Sink's lock across the whole write (REV-FRZ2-r2): the other
            // stream's TeeStream shares the file, and a part of a line of its
            // own between this one's line end and the notice would share the
            // notice's line.
            synchronized (file) {
                int end = off + len;
                int from = off;
                if (droppingDue) {
                    int cut = from;
                    while (cut < end && b[cut] != '\n') cut++;
                    if (cut < end) {
                        cut++;
                        writeToFile(b, from, cut - from);
                        sayDropping();
                        from = cut;
                    }
                }
                // The file before the console (REV-FRZ2-r2): a crash keeps
                // this write's tail, and a console that fails cannot lose it.
                writeToFile(b, from, end - from);
                int lost;
                try {
                    lost = console.offer(b, off, len);
                } catch (RuntimeException e) {
                    lost = -1;    // the console loses this write; the file has it
                }
                if (lost < 0 || droppingSeen) return;
                droppingSeen = true;
                droppingDue = true;
                if (b[end - 1] == '\n') sayDropping();
            }
        }

        /** The notice, at a line end this stream just wrote, inside the Sink's lock, so it starts and ends a line in the file. */
        private void sayDropping() {
            droppingDue = false;
            if (beforeDropping != null) beforeDropping.run();
            byte[] said = (DROPPING + System.lineSeparator()).getBytes(StandardCharsets.UTF_8);
            writeToFile(said, 0, said.length);
        }

        private void writeToFile(byte[] b, int off, int len) {
            if (!file.write(b, off, len)) return;
            written += len;
            if (written > cap) file.reachCap(cap);
        }

        /** The file's half only: the console's thread flushes its own whenever it has printed all it holds. */
        @Override public void flush() {
            file.flush();
        }
    }

    /**
     * The console half of a TeeStream (FRZ2): the lines for the console,
     * printed on a daemon thread of their own, so a console that stops
     * reading can never stop the game.
     *
     * WHY
     *
     * 0.9.317 froze twice run from NetBeans: the JavaFX thread sat in
     * System.out.println, writing through TeeStream into a pipe that Maven
     * and NetBeans' Output window had stopped draining. The console half
     * wrote on the caller's thread, so the window waited on the Output
     * window, and so did its sound.
     *
     * HOW
     *
     * A write's whole lines are copied into a queue, and it returns; this
     * thread prints them in order and flushes whenever the queue is empty.
     * A line goes in whole or not at all (REV-FRZ2: a println longer than
     * the encoder's buffer arrives in several writes, and a byte chunk
     * dropped from its middle left a cut line): a part waits here for the
     * rest, and counts against the room before it is copied (REV-FRZ2-r2).
     * The queue and the part hold `room` at most, each line costing its bytes
     * and CONSOLE_LINE_COST: past that a line is dropped rather than waited for,
     * its TeeStream says so once in the file (which has every line), and
     * when room comes back the console is told once, on a line of its own
     * where the gap is, how many lines it lost there. Later gaps go unsaid:
     * a console that reads slowly would otherwise be sent a notice between
     * every few lines.
     */
    static final class Console implements Runnable {

        /** Said once on the console, on a line of its own where its first gap is, before the count. */
        static final String DROPPED = "... the console was not reading, so this many lines for it were dropped here"
                + " (the log file has them, and later drops are not said): ";

        private final OutputStream out;
        private final long room;
        private final LinkedBlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();
        private final Thread thread;

        /** The room taken by lines queued and not yet printed, each its bytes and CONSOLE_LINE_COST; guarded by this. */
        private long held;
        /** The line being written, until its end, never more than what is left of the room; a fresh one each line; guarded by this. */
        private ByteArrayOutputStream line = new ByteArrayOutputStream();
        /** Whether the line being written outgrew the room, so it is dropped whole at its end; guarded by this. */
        private boolean tooLong;
        /** Lines dropped in the first gap, until it is said; guarded by this. */
        private long lost;
        /** Whether the first gap has been said; guarded by this. */
        private boolean lossSaid;

        private Console(OutputStream out, String name, long room) {
            this.out = out;
            this.room = room;
            this.thread = new Thread(this, name);
            this.thread.setDaemon(true);
        }

        /** A console half printing to `out` on a daemon thread called `name`, holding at most `room` bytes while nothing reads. */
        static Console start(OutputStream out, String name, long room) {
            Console c = new Console(out, name, room);
            c.thread.start();
            return c;
        }

        /**
         * Takes a write for the console and returns at once, never waiting:
         * each line it ends is queued whole if it fits what is left of the
         * room, else dropped whole, and a part of a line waits for the rest
         * while it fits too. The index just past the end of the first line it
         * dropped, or -1.
         */
        synchronized int offer(byte[] b, int off, int len) {
            int firstLost = -1;
            int end = off + len;
            for (int from = off; from < end; ) {
                int to = from;
                while (to < end && b[to] != '\n') to++;
                boolean ends = to < end;
                if (ends) to++;
                // Measured before it is copied (REV-FRZ2-r2): one long write
                // with no line end copies nothing past the room.
                if (!tooLong && held + line.size() + (to - from) + CONSOLE_LINE_COST > room) {
                    line = new ByteArrayOutputStream();
                    tooLong = true;
                }
                if (!tooLong) line.write(b, from, to - from);
                if (ends && !endLine() && firstLost < 0) firstLost = to;
                from = to;
            }
            return firstLost;
        }

        /** The line just ended, queued whole if it fits: false if dropped. */
        private boolean endLine() {
            byte[] whole = line.toByteArray();
            boolean fits = !tooLong;
            line = new ByteArrayOutputStream();    // a long line's buffer is not kept
            tooLong = false;
            if (fits) return admit(whole);
            if (!lossSaid) lost++;
            return false;
        }

        /**
         * A line queued whole if it fits what is left of the room, behind the
         * first gap's notice if that is still to say (null: the notice alone,
         * if there is one): false if it does not fit, and is dropped.
         */
        private boolean admit(byte[] whole) {
            byte[] said = lost > 0 && !lossSaid
                    ? (DROPPED + lost + System.lineSeparator()).getBytes(StandardCharsets.UTF_8) : null;
            long need = (whole == null ? 0 : whole.length + CONSOLE_LINE_COST)
                    + (said == null ? 0 : said.length + CONSOLE_LINE_COST);
            if (held + need > room) {
                if (!lossSaid && whole != null) lost++;
                return false;
            }
            if (said != null) {
                lossSaid = true;
                queue.add(said);
            }
            if (whole != null) queue.add(whole);
            held += need;
            return true;
        }

        /**
         * The game's exit, which ends no line: the first gap said if it is
         * still to say, then the line still being written (REV-FRZ2-r2: the
         * gap before the tail, as everywhere else).
         */
        synchronized void finish() {
            byte[] tail = line.size() > 0 && !tooLong ? line.toByteArray() : null;
            line = new ByteArrayOutputStream();
            tooLong = false;
            admit(tail);
        }

        /** The room taken by lines queued for the console and not yet printed, and by the line being written (REV-FRZ2-r2). */
        synchronized long held() {
            return held + line.size();
        }

        /** Lines queued for the console and not yet taken by its thread: never more than its room over CONSOLE_LINE_COST. */
        int queued() {
            return queue.size();
        }

        /** The thread printing to the console. */
        Thread thread() {
            return thread;
        }

        /**
         * Waits until the console has printed and flushed all it holds, or
         * `ms` have passed: true if it has. The game's exit waits on it, once.
         */
        synchronized boolean awaitIdle(long ms) throws InterruptedException {
            long end = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ms);
            while (held > 0) {
                long left = end - System.nanoTime();
                if (left <= 0) return false;
                TimeUnit.NANOSECONDS.timedWait(this, left);
            }
            return true;
        }

        @Override public void run() {
            while (true) {
                byte[] next;
                try {
                    next = queue.take();
                } catch (InterruptedException e) {
                    return;
                }
                try {
                    out.write(next);
                    if (queue.isEmpty()) out.flush();
                } catch (IOException | RuntimeException e) {
                    // A console that throws loses that write; the file has it, and the thread carries on.
                }
                synchronized (this) {
                    held -= next.length + CONSOLE_LINE_COST;
                    if (held == 0) notifyAll();
                }
            }
        }
    }
}
