package ham.citybuildersim;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

/** Save-check fixture: obstruct the final history rename after the coherent predecessor was staged. */
final class HistoryInstallFailureFixture implements AutoCloseable, Consumer<String> {
    private final GameFiles files;
    private final int slot;
    private final Path target, kept, blocker;
    private boolean obstructed, original;
    private int attempts;

    HistoryInstallFailureFixture(GameFiles files, int slot) {
        this.files = files;
        this.slot = slot;
        target = files.historyFile(slot);
        kept = target.resolveSibling(target.getFileName() + ".SAVE1-held-history");
        blocker = target.resolve("SAVE1-final-install-obstacle");
    }

    int attempts() { return attempts; }

    @Override public void accept(String stage) {
        try {
            OptionalReads.read("history install obstruction fixture", target, () -> {
                obstruct(stage);
                return true;
            }).orThrow();
        } catch (IOException failure) { throw new UncheckedIOException(failure); }
    }

    private void obstruct(String stage) throws IOException {
        if (stage.equals("afterMap")) {
            if (SaveInputs.exists(kept) || SaveInputs.isDirectory(target)) throw new IOException("History obstruction already exists");
            original = SaveInputs.exists(target);
            if (original) Files.move(target, kept);
            obstructed = true;
            Files.createDirectory(target);
            Files.writeString(blocker, "A nonempty directory refuses the actual final history install.");
        } else if (stage.equals("afterHistory")) {
            if (!SaveInputs.isDirectory(target) || !SaveInputs.isRegularFile(blocker))
                throw new IOException("The final-install obstacle was not retained");
            attempts++;
            restore();
        }
    }

    private void attach(SaveWriter.Job job) {
        if (job == null) throw new IllegalStateException("The Game did not queue its native save");
        Consumer<String> previous = job.stageForChecks;
        job.stageForChecks = stage -> { if (previous != null) previous.accept(stage); accept(stage); };
    }

    /** Retain the actual Game job, completion callback and inbox reporting. */
    void queued(Game game, Runnable submit) throws Exception {
        game.awaitSaves();
        SaveWriter writer = SaveWriter.shared();
        writer.hold();
        try { submit.run(); attach(waiting(writer)); }
        finally { writer.release(); }
        try { game.awaitSaves(); }
        finally { restore(); }
    }

    /** Quit waits for the writer; attach to its actual queued job before releasing it. */
    void quit(Game game) throws Exception {
        game.awaitSaves();
        SaveWriter writer = SaveWriter.shared();
        var error = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        Thread quit = new Thread(() -> { try { game.saveForQuit(); } catch (Throwable failure) { error.set(failure); } }, "save-check-quit");
        try {
            writer.hold();
            try {
                synchronized (writer) {
                    quit.start();
                    long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(30);
                    SaveWriter.Job job;
                    while ((job = waiting(writer)) == null && quit.isAlive()) {
                        long remaining = deadline - System.nanoTime();
                        if (remaining <= 0) throw new IOException("Quit did not submit its native job");
                        java.util.concurrent.TimeUnit.NANOSECONDS.timedWait(writer, remaining);
                    }
                    if (job == null) throw new IOException("Quit ended without a native job", error.get());
                    attach(job);
                }
            } finally { writer.release(); }
            quit.join(30_000);
            if (quit.isAlive()) throw new IOException("Quit did not finish");
            if (error.get() != null) throw new IOException("Quit failed", error.get());
            game.awaitSaves();
        } finally {
            writer.release();
            if (quit.isAlive()) quit.join();
            restore();
        }
    }

    private SaveWriter.Job waiting(SaveWriter writer) throws ReflectiveOperationException {
        synchronized (writer) {
            var field = SaveWriter.class.getDeclaredField("waiting"); field.setAccessible(true);
            Object waiting = ((Map<?, ?>) field.get(writer)).get(files.saveFile(slot));
            if (waiting == null) return null;
            var job = waiting.getClass().getDeclaredField("job"); job.setAccessible(true);
            return (SaveWriter.Job) job.get(waiting);
        }
    }

    /** Obstruct an external job used by the undrained-result fixture, without reporting it through the live Game. */
    GameFiles.Result write(SaveWriter.Job job) throws IOException {
        attach(job);
        try { return job.write(); }
        finally { restore(); }
    }

    /** Obstruct the actual public synchronous Save after its city lands, retaining its reporting and live-history path. */
    GameFiles.Result sync(Game game, String slotName) throws IOException {
        Consumer<String> previous = SaveWriter.Job.stagesForChecks.get();
        SaveWriter.Job.stagesForChecks.set(stage -> { if (previous != null) previous.accept(stage); accept(stage); });
        try { return game.saveGame(slot, slotName); }
        finally {
            if (previous == null) SaveWriter.Job.stagesForChecks.remove();
            else SaveWriter.Job.stagesForChecks.set(previous);
            restore();
        }
    }

    private void restore() throws IOException {
        if (!obstructed) return;
        Files.deleteIfExists(blocker);
        Files.deleteIfExists(target);
        if (original) Files.move(kept, target);
        obstructed = false;
    }

    @Override public void close() throws IOException { restore(); }
}
