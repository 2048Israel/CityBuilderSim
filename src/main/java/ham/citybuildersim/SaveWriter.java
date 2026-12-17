package ham.citybuildersim;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Consumer;

/**
 * The one thread saves are written on, for the whole JVM: it takes a
 * finished snapshot of a city and turns it into the save, the map and the
 * history files, one file at a time, off the game's clock. No JavaFX.
 *
 * WHY IT EXISTS (UP1, 2026-10-22)
 *
 * The autosave ran inside the month, on the FX thread, and turning DataSave
 * and HistorySave into JSON and writing three files was most of what a long
 * game's frames waited on: at month 4,000 it held the thread 170 ms every
 * twelve months, 31% of the FX thread at 50x speed, the longest frame on every
 * screen, and it grew with every month played (the history is 13 MB there,
 * two thirds of the cost). Only filling the save has to happen where the model
 * is safe to read; Game does that on the FX thread, hands the writer a
 * snapshot() of the save and a snapshot of the history that is owed (GT1:
 * the writer makes its copy as its first act, and the history makes it
 * itself before it next changes), and goes on with the month. The writer
 * never sees a live object.
 *
 * ONE WRITER, ONE FILE AT A TIME, EVERY JOB WHOLE (SVS1, 2026-12-16). Jobs
 * are written in the order they were asked for, each one, and each caller is
 * told its own result once; two writes to one file never run beside each
 * other. WHY: a job for a file that already had one waiting used to replace
 * it, and the replaced job's caller was never told - another game's Save or
 * Quit to the same slot vanished with its callback and its counter
 * (REV-SAVE1-r3 P1, DS-SAVE finding 2). The thread is started when
 * there is something to write and ends when there is not; it is not a daemon,
 * so a JVM that ends by itself waits for a write in flight (System.exit does
 * not, which is why Game.saveForQuit() waits for it).
 */
public final class SaveWriter {

    /** The most the month that autosaves may hold the clock, in milliseconds: the fill of the save and the snapshot of the history. */
    public static final long CLOCK_MS = 25;

    /** The least real time, in seconds, between two autosaves (Jerus, 2026-10-22: "At most every 30 s"); a month due inside it waits for the next due month past it. */
    public static final double FLOOR_SECONDS = 30;

    /** A job's condition on what its slot holds when its turn comes (Job.onlyIf): the refusal's words for the player, or null to write. */
    @FunctionalInterface
    public interface Precondition {
        String refusal(GameFiles files, int slot);
    }

    /**
     * Anything the one writer writes (TR1, 2026-10-31): the autosave's Job, and a recording's month or history (Recording). Two
     * tasks for one target never run beside each other, and each is written in its turn (SVS1) - the recording rides the
     * thread the autosave does, so a month of it never holds the clock and never runs beside a save.
     */
    public interface Task {

        /** The file this task is for: the queue's identity, resolved once when it is submitted. */
        Path target();

        /** Writes it, on the writer's thread; the outcome is returned, not thrown. */
        GameFiles.Result write();
    }

    /**
     * One city to put on disk: the three things a save is, already taken off
     * the live model on the FX thread. Each job writes the city, its map if
     * the city landed, then its history if the city was actually replaced.
     */
    public static final class Job implements Task {

        private final GameFiles files;
        private final int slot;
        private final DataSave data;
        private final HistorySave history;
        private final HistorySave.Later laterHistory;
        private final byte[] map;
        private final String pairToken = java.util.UUID.randomUUID().toString();
        Runnable picture;  // GLB1-A: a frozen view, released after the slot locks are free
        private final SavedTimeline.Ticket ticket;
        private HistorySave preparedHistory;
        /** What the slot must hold for this job to write, or null for no condition (onlyIf). */
        private volatile Precondition precondition;
        /** The public synchronous Save constructs its own Job; capture its calling thread's scoped fixture once. */
        static final ThreadLocal<Consumer<String>> stagesForChecks = new ThreadLocal<>();
        transient Consumer<String> stageForChecks = stagesForChecks.get();

        /** Copies both DTOs before stamping; {@code map} is the city map's sidecar bytes, or null when the city has none. */
        public Job(GameFiles files, int slot, DataSave data, HistorySave history, byte[] map) {
            this.files = files;
            this.slot = slot;
            this.ticket = data.writeSession().reserve(data);
            this.data = data.snapshot();
            this.data.setSavePairToken(pairToken);
            this.history = history.snapshot();
            this.laterHistory = null;
            this.map = map;
        }

        /**
         * An autosave's job (GT1): its own history snapshot is still owed, copied by the first of this job's write() and
         * the history's next change to ask for it - see HistorySave.snapshotLater().
         */
        public Job(GameFiles files, int slot, DataSave data, HistorySave.Later history, byte[] map) {
            this.files = files;
            this.slot = slot;
            this.ticket = data.writeSession().reserve(data);
            this.data = data.snapshot();
            this.data.setSavePairToken(pairToken);
            this.history = null;
            this.laterHistory = history;
            this.map = map;
        }

        /** For SaveSlotCheck: the save this job writes. */
        DataSave data() { return data; }
        SavedTimeline.Ticket ticket() { return ticket; }

        /**
         * Writes only if {@code check} finds the slot as its caller needs it, read under the slot's write lock before anything of
         * the slot is touched (REV-SVS1 #3: the autosave never writes over another city put there from outside this game; #4:
         * Keep writes only to a slot still empty, from the autosave the player was shown). Returns this job.
         */
        Job onlyIf(Precondition check) {
            precondition = check;
            return this;
        }

        /** For SaveSlotCheck: the history this job writes (copied now, on the calling thread, if the writer has not yet). */
        synchronized HistorySave history() {
            if (preparedHistory == null) {
                preparedHistory = laterHistory != null ? laterHistory.get().snapshot() : history;
                if (preparedHistory.writeProblem(data.getMonth()) == null && !SavedHistory.aheadOf(data.getMonth(), preparedHistory))
                    preparedHistory.setSavePairToken(pairToken);
            }
            return preparedHistory;
        }

        /** For SaveSlotCheck: the map's bytes, or null when the city has none. */
        byte[] map() { return map; }

        /** The file this job is for: the save's; two jobs with the same target never run beside each other. */
        @Override
        public Path target() {
            return files.saveFile(slot);
        }

        private record OutputPaths(Path city, Path history, Path map) { }

        /** These paths name the required current outputs, rather than optional graph candidates. */
        private OutputPaths requiredOutputs() throws java.io.IOException {
            Path city = SavePaths.within(files.getDirectory(), target());
            Path history = SavePaths.within(files.getDirectory(), files.historyFile(slot));
            Path map = SavePaths.within(files.getDirectory(), files.mapFile(slot));
            return new OutputPaths(city, history, map);
        }

        /**
         * Writes all three files and returns the save's outcome with the history's beside it (UP6, LB3-S): a history that could
         * not be written is printed and carried in the result's historyError, so a new save beside an old history is never told
         * "Saved" alone. The map's failure is printed only.
         */
        @Override
        public GameFiles.Result write() {
            Path requestedTarget = null;
            final Path resolvedTarget;
            final OutputPaths outputs;
            try {
                requestedTarget = files.requestedSaveFile(slot);
                outputs = requiredOutputs();
                resolvedTarget = outputs.city();
            } catch (java.io.IOException | RuntimeException failure) {
                return GameFiles.Result.refused(requestedTarget, failure.getMessage());
            }

            try {
                // The history's copy first (GT1): the clock waits for it, if at all, only until the next month is recorded.
                HistorySave toWrite = history();
                GameFiles.Result written = SavedGenerations.withLock(files.getDirectory(), resolvedTarget, () -> files.withWriteLock(resolvedTarget, () -> {
                    // (REV-SVS1 #3, #4) What the slot must hold for this write, read under its write lock before anything is touched.
                    String refusal = precondition == null ? null : precondition.refusal(files, slot);
                    if (refusal != null) return GameFiles.Result.refused(resolvedTarget, refusal);
                    synchronized (ticket.session().writer()) {
                        SavedGenerations.Publication publication;
                        PendingHistories pending = new PendingHistories(files.getDirectory(), resolvedTarget);
                        SavedGenerations.StagedHistory staged = null;
                        try {
                            publication = ticket.session().nativeSnapshot(ticket, data, toWrite, new SavedGenerations(files.getDirectory()), slot);
                            publication.stageForChecks = stageForChecks;
                            SavedHistory.Coverage coverage = new SavedHistory.Coverage(data, toWrite, ticket.session().loaded);
                            pending = new PendingHistories(files.getDirectory(), resolvedTarget, coverage);
                            publication.coverage(coverage);
                            String historyProblem = toWrite.writeProblem(data.getMonth());
                            if (historyProblem == null) {
                                files.preflightHistory(slot, toWrite);
                                staged = pending.stage(toWrite);
                                publication.stagedHistory(staged);
                            } else files.protectPendingHistory(slot, null);
                            SavedGenerations.StagedHistory ready = staged;
                            PendingHistories prepared = pending;
                            return files.withCoverage(ready == null ? null : coverage, () -> files.withNativeBackups(slot, toWrite, () -> {
                                GameFiles.Result result = data.saveGame(files, slot, stageForChecks, publication);
                                if (result.ok) ticket.session().cityPublished(ticket, data, publication);
                                // Refused input/protection never advances H. An ordinary city IO failure
                                // still attempts its history, preserving the established partial-save law.
                                if (!result.ok && result.unchanged) return result;
                                stage("afterCity");

                                if (map != null && result.ok) {
                                    GameFiles.Result mapResult = files.write(outputs.map(), map);
                                    if (!mapResult.ok) System.out.println(mapResult.message());
                                }
                                stage("afterMap");

                                GameFiles.Result historyResult = ready != null ? files.installNativeHistory(slot, ready)
                                        : GameFiles.Result.failed(outputs.history(), historyProblem);
                                if (!historyResult.ok) System.out.println(historyResult.message());
                                if (result.ok || historyResult.ok) {
                                    try { prepared.settle(outputs.history()); }
                                    catch (java.io.IOException | RuntimeException cleanup) {
                                        System.out.println("The native history proof remains for recovery: " + cleanup);
                                    }
                                }
                                stage("afterHistory");
                                return result.withHistory(historyResult);
                            }));
                        } catch (java.io.IOException | RuntimeException failure) {
                            return GameFiles.Result.failed(resolvedTarget, failure);
                        } finally {
                            try { pending.discardUnpublished(staged); }
                            catch (java.io.IOException | RuntimeException cleanup) {
                                System.out.println("The unpublished native history proof could not be removed: " + cleanup);
                            }
                        }
                    }
                }));
                if (written.ok) files.retirePicture(slot);
                if (written.ok && picture != null) {
                    try { picture.run(); }
                    catch (RuntimeException e) { System.out.println("Could not queue the night picture: " + e); }
                }
                return written;
            } catch (RuntimeException failure) {
                return GameFiles.Result.failed(resolvedTarget, failure);
            }
        }

        private void stage(String name) { if (stageForChecks != null) stageForChecks.accept(name); }
    }

    /** A task waiting its turn, and who to tell when it has been written. */
    private static final class Waiting {
        final Task job;
        final Consumer<GameFiles.Result> done;
        final Path target;

        Waiting(Task job, Consumer<GameFiles.Result> done, Path target) {
            this.job = job;
            this.done = done;
            this.target = target;
        }
    }

    /** The one writer every city in the JVM shares: what shared() hands out. */
    private static final SaveWriter SHARED = new SaveWriter();

    /** The writer every save in this JVM goes through. */
    static SaveWriter shared() {
        return SHARED;
    }

    /* Everything below is guarded by this object's monitor. A job leaves the
       map under it and is written outside it. */

    /** Waiting jobs in the order they were asked for, every one kept whole with its caller (SVS1: never replaced by path). */
    private final Deque<Waiting> waiting = new ArrayDeque<>();

    /** The thread writing, or null when none is running. */
    private Thread worker;

    /** How many jobs are out of the map and being written right now: 1 while the writer writes, never more. */
    private int beingWritten;

    private boolean held;
    private int writes;
    private int mostAtOnce;

    SaveWriter() { }

    /**
     * Hands a job to the writer and returns at once. It waits behind every job
     * asked for before it, the same file's included (SVS1), and its caller is told
     * its own result once. The writer reports its result; a target that
     * cannot be resolved is refused immediately on the submitting thread.
     * A refused attempt reports once without entering the queue.
     */
    void submit(Task job, Consumer<GameFiles.Result> done) {
        Path label = null;
        Path target;
        try {
            if (job instanceof Job nativeJob) label = nativeJob.files.requestedSaveFile(nativeJob.slot);
            target = requiredTarget(job);
        }
        catch (Throwable failure) {
            report(done, GameFiles.Result.refused(label, GameFiles.Result.failed(label, failure).error));
            return;
        }
        synchronized (this) {
            waiting.addLast(new Waiting(job, done, target));
            startWorker();
            notifyAll();
        }
    }

    /** Queue identity is the required destination supplied by the task. */
    private static Path requiredTarget(Task job) {
        return SavePaths.canonical(job.target());
    }

    /** Blocks until nothing is waiting and nothing is being written. If interrupted it keeps the flag and returns. */
    void awaitIdle() {
        synchronized (this) {
            try {
                while (!waiting.isEmpty() || beingWritten > 0) {
                    // A writer that died with jobs left is started again here, not waited for.
                    if (!waiting.isEmpty()) startWorker();
                    wait();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** For checks: while held the writer starts no new job; one already writing finishes. */
    synchronized void hold() {
        held = true;
    }

    /** For checks: lets a held writer go on. */
    synchronized void release() {
        held = false;
        notifyAll();
    }

    /**
     * For checks: the newest task still waiting for {@code target}, or null - the job a public autosave or Save just
     * submitted, read while the writer is held (SVS1: the queue is in order, so the newest is the last one asked for).
     * {@code target} is the physical path GameFiles.saveFile gives; it is not resolved here, which would be a raw read
     * outside SAVE1's boundary (OptionalReadGuard).
     */
    synchronized Task lastWaitingFor(Path target) {
        Task last = null;
        for (Waiting w : waiting) if (w.target.equals(target)) last = w.job;
        return last;
    }

    /** For checks: how many jobs have been written since the JVM started. */
    synchronized int writes() {
        return writes;
    }

    /** For checks: the most jobs ever being written at the same moment; it must stay 1. */
    synchronized int mostAtOnce() {
        return mostAtOnce;
    }

    /** Starts the writer if none is running. Called with the monitor held. */
    private void startWorker() {
        if (worker != null) return;
        Thread thread = new Thread(this::run, "save-writer");
        thread.setDaemon(false);
        worker = thread;
        thread.start();
    }

    private static void report(Consumer<GameFiles.Result> done, GameFiles.Result result) {
        try { done.accept(result); }
        catch (Throwable failure) { System.out.println("A save's report failed: " + failure); }
    }

    private void run() {
        try {
            while (true) {
                Waiting next;
                synchronized (this) {
                    while (held && !waiting.isEmpty()) {
                        wait();
                    }
                    if (waiting.isEmpty()) {
                        // Reset in the same breath as the emptiness check, so a submit
                        // after this sees no worker and starts the next one.
                        worker = null;
                        notifyAll();
                        return;
                    }
                    next = waiting.pollFirst();
                    beingWritten++;
                    mostAtOnce = Math.max(mostAtOnce, beingWritten);
                }

                GameFiles.Result result;
                try {
                    result = next.job.write();
                } catch (Throwable t) {
                    System.out.println("A save could not be written: " + t);
                    result = GameFiles.Result.failed(next.target, t);
                }

                report(next.done, result);

                synchronized (this) {
                    beingWritten--;
                    writes++;
                    notifyAll();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            synchronized (this) {
                // A crash must not leave submits that never start a worker. (On the
                // ordinary way out the worker was reset already, and a newer one may
                // be running: it is none of this thread's business.)
                if (worker == Thread.currentThread()) {
                    worker = null;
                    beingWritten = 0;
                }
                notifyAll();
            }
        }
    }
}
