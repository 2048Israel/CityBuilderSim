package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/** Bounded publication transactions whose exact content witnesses identify their timelines.
 * WHY: a destination path locates the transaction and never licenses a loaded session to continue an identity. */
final class SavedGenerations {
    private static final Gson GSON = new Gson();
    private static final String UNRESOLVED = "unresolved-legacy-generation";
    /** Interrupted publication metadata is small; an oversized optional ledger remains untouched. */
    private static final int MAX_HEAD_BYTES = 1024 * 1024;
    private static final ConcurrentHashMap<Path, ReentrantLock> LOCKS = new ConcurrentHashMap<>();
    private final Path authority;

    record Witness(SavedTimeline.Context city, String cityHash) { }
    record StagedHistory(String path, String hash, String pairToken) { }
    record AcceptedHistory(Path path, String hash) { }
    record Generation(String writer, long ordinal, List<Witness> witnesses) {
        Generation { witnesses = List.copyOf(witnesses); }
        SavedTimeline.Context city() { return witnesses.get(0).city(); }
        boolean unresolved() { return UNRESOLVED.equals(writer); }
        boolean accepts(SavedTimeline.Loaded loaded) {
            return loaded != null && !unresolved()
                    && witnesses.stream().anyMatch(witness -> Objects.equals(witness.cityHash(), loaded.cityHash())
                    && sameTimeline(witness.city(), loaded.city()) && witness.city().month() == loaded.city().month()
                    && Objects.equals(witness.city().pairToken(), loaded.city().pairToken())
                    && witness.city().ancestors().equals(loaded.city().ancestors()));
        }
        boolean same(Generation other) {
            if (other == null || unresolved() || other.unresolved()) return false;
            if (writer != null && other.writer != null) return writer.equals(other.writer) && ordinal == other.ordinal;
            return witnesses.stream().anyMatch(other.witnesses::contains);
        }
    }
    private record Pending(Generation before, Generation after, String target, String oldHash, String newHash) { }
    private record Head(String authority, Generation current, Pending pending, String target, String hash) { }
    private record PublicationInputs(Path destination, String newHash, String oldHash) { }

    SavedGenerations(Path authority) { this(authority, false); }
    SavedGenerations(Path authority, boolean readOnly) {
        this.authority = canonical(authority);
    }
    Path authority() { return authority; }

    static Path canonical(Path folder) {
        return SavePaths.canonical(folder);
    }

    /** An exact committed content witness, independent of the folder's spelling or location. */
    boolean committed(SavedTimeline.Loaded loaded) {
        if (loaded == null) return false;
        Generation head = recover(loaded.city(), null);
        return head != null && head.accepts(loaded);
    }

    static Path savesDirectory(Path authority) {
        return SavePaths.canonical(SavePaths.canonical(authority).resolve(GameFiles.SAVES_FOLDER));
    }

    private static Generation unresolved(SavedTimeline.Context city) {
        return new Generation(UNRESOLVED, 0, List.of(new Witness(city, null)));
    }

    /** Only the destination is locked: a read-only Save As source never acquires a write obligation. */
    static GameFiles.Result withLock(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action) {
        try { return SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "current timeline output", target, () -> withLockBoundaryInputs(authority, target, action)); }
        catch (IOException failure) { return GameFiles.Result.refused(target, failure.getMessage()); }
    }

    static GameFiles.Result withLockBoundaryInputs(Path authority, Path target, java.util.function.Supplier<GameFiles.Result> action) {
        Path lockFile;
        try {
            SavePaths.publication(authority, target);
            lockFile = SavePaths.within(savesDirectory(authority), savesDirectory(authority).resolve(".timeline-write.lock"));
        } catch (IOException | RuntimeException failure) { return GameFiles.Result.refused(target, failure.getMessage()); }
        ReentrantLock mutex = LOCKS.computeIfAbsent(lockFile, ignored -> new ReentrantLock());
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(GameFiles.WRITE_LOCK_WAIT_MILLIS);
        boolean acquired = false, started = false;
        try {
            acquired = mutex.tryLock();
            if (!acquired) {
                long left = deadline - System.nanoTime();
                acquired = left > 0 && mutex.tryLock(left, TimeUnit.NANOSECONDS);
            }
            if (!acquired) throw new IOException("The save folder is busy; try again");
            if (mutex.getHoldCount() > 1) { started = true; return action.get(); }
            Files.createDirectories(lockFile.getParent());
            try (FileChannel channel = SaveInputs.outputChannel(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                while (true) {
                    java.nio.channels.FileLock held;
                    try { held = channel.tryLock(); }
                    catch (OverlappingFileLockException overlap) { throw new IOException("The save folder is busy; try again", overlap); }
                    if (held != null) {
                        try (held) { started = true; return action.get(); }
                    }
                    long left = deadline - System.nanoTime();
                    if (left <= 0) throw new IOException("The save folder is busy; try again");
                    TimeUnit.NANOSECONDS.sleep(Math.min(left, TimeUnit.MILLISECONDS.toNanos(10)));
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return started ? GameFiles.Result.failed(target, "The save folder write was interrupted.")
                    : GameFiles.Result.refused(target, "The save folder write was interrupted.");
        } catch (IOException | RuntimeException failure) {
            GameFiles.Result failed = GameFiles.Result.failed(target, failure);
            return started ? failed : GameFiles.Result.refused(target, failed.error);
        } finally { if (acquired) mutex.unlock(); }
    }

    private Path legacyFile(SavedTimeline.Context city) {
        String key = city.cityId() + "\u0000" + SavedTimeline.effective(city.cityId(), city.timelineId());
        return SavePaths.bounded(savesDirectory(authority), savesDirectory(authority).resolve(".timeline-heads").resolve(GameFiles.byteHash(key.getBytes(StandardCharsets.UTF_8)) + ".json"));
    }

    /** Fixed target names locate transactions; only the witnesses identify their cities. */
    private Path file(Path target) throws IOException {
        Path physical = SavePaths.publication(authority, target);
        String name;
        Path folder = physical.getParent();
        if (folder != null && SavePaths.same(folder, savesDirectory(authority))) name = physical.getFileName().toString();
        else {
            if (folder == null || folder.getParent() == null
                    || !SavePaths.same(folder.getParent(), authority.resolve(GameFiles.RECORDINGS_FOLDER))
                    || !Recording.isId(folder.getFileName().toString()))
                throw new IOException("The city publication target is invalid.");
            name = "recording-" + GameFiles.byteHash(folder.getFileName().toString().getBytes(StandardCharsets.UTF_8)) + ".json";
        }
        return SavePaths.within(savesDirectory(authority), savesDirectory(authority).resolve(".timeline-heads").resolve(name));
    }

    private Generation recoverFile(Path file, SavedTimeline.Context wanted) throws IOException {
        if (SaveInputs.notExists(file, LinkOption.NOFOLLOW_LINKS)) return null;
        Head head;
        try (var in = SaveInputs.newBufferedReader(file, StandardCharsets.UTF_8)) { head = GSON.fromJson(in, Head.class); }
        if (head == null || head.current() == null && head.pending() == null)
            throw new IOException("The saved timeline head is damaged: " + file);
        verify(head.current(), null);
        if (head.pending() == null) {
            if (wanted != null && !sameTimeline(wanted, head.current().city())) return null;
            if (head.target() != null) {
                Path target = SavePaths.appRelative(authority, head.target());
                if (!SavePaths.same(file(target), file)) throw new IOException("The committed city target is invalid.");
                if (!Objects.equals(head.hash(), hashAt(target))) return null;
            }
            return head.current();
        }
        Pending pending = head.pending();
        verify(pending.before(), null); verify(pending.after(), null);
        if (pending.after() == null || pending.newHash() == null)
            throw new IOException("The interrupted city publication is damaged.");
        if (wanted != null && !sameTimeline(wanted, pending.after().city())
                && (pending.before() == null || !sameTimeline(wanted, pending.before().city()))) return null;
        Path target = SavePaths.appRelative(authority, pending.target());
        if (!file.getFileName().toString().matches("[0-9a-f]{64}\\.json") && !SavePaths.same(file(target), file))
            throw new IOException("The interrupted city target is invalid.");
        String actual = hashAt(target);
        Generation selected;
        if (Objects.equals(actual, pending.newHash())) selected = pending.after();
        else if (Objects.equals(actual, pending.oldHash())) selected = pending.before();
        else throw new IOException("The interrupted city publication cannot yet be verified: " + target);
        return selected == null || wanted == null || sameTimeline(wanted, selected.city()) ? selected : null;
    }

    private static String hashAt(Path target) throws IOException {
        return SaveInputs.notExists(target, LinkOption.NOFOLLOW_LINKS) ? null : GameFiles.fileHash(target);
    }

    @OptionalReads.Entry
    private Generation recover(SavedTimeline.Context city, Path recording) {
        return OptionalReads.read("saved timeline heads", authority, () -> recoverHeads(city, recording)).value();
    }

    private Generation recoverHeads(SavedTimeline.Context city, Path recording) {
        Generation known = null;
        try {
            // Old heads are read only: moves never invalidate their content witnesses.
            known = recoverFile(legacyFile(city), city);
            GameFiles files = new GameFiles(authority, authority.resolve("no-legacy"));
            for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++)
                known = merge(known, recoverFile(file(files.saveFile(slot)), city), city);
            if (recording != null)
                known = merge(known, recoverFile(file(recording.resolve(Recording.MONTH_PREFIX + "0000000" + Recording.MONTH_SUFFIX)), city), city);
            return known;
        } catch (IOException | RuntimeException damaged) {
            OptionalReads.unavailable("saved timeline heads", authority, damaged);
            return null;
        }
    }

    private static Generation merge(Generation first, Generation second, SavedTimeline.Context city) {
        if (first == null) return second;
        if (second == null) return first;
        if (first.unresolved() || second.unresolved()) return unresolved(city);
        if (first.writer() != null && first.writer().equals(second.writer()))
            return first.ordinal() >= second.ordinal() ? first : second;
        if (first.same(second)) return first;
        if (first.city().month() != second.city().month())
            return first.city().month() > second.city().month() ? first : second;
        return unresolved(city);
    }

    private static void verify(Generation generation, SavedTimeline.Context city) throws IOException {
        if (generation != null && (generation.unresolved() || generation.ordinal() < 0 || generation.witnesses().isEmpty()
                || generation.witnesses().stream().anyMatch(witness -> witness == null || witness.city() == null
                        || witness.cityHash() == null || city != null && !sameTimeline(city, witness.city()))))
            throw new IOException("The saved timeline generation is damaged.");
    }

    /** Bootstrap streams at most the 22 native city files and the recording's latest checkpoint. */
    @OptionalReads.Entry
    Generation current(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException {
        return OptionalReads.read("saved generation discovery", authority, () -> currentRead(city, loaded, recording)).value();
    }

    private Generation currentRead(SavedTimeline.Context city, SavedTimeline.Loaded loaded, Path recording) throws IOException {
        Generation known = recover(city, recording);
        if (known != null) return known;
        List<Witness> candidates = new ArrayList<>();
        GameFiles files = new GameFiles(authority, authority.resolve("no-legacy"));
        for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++) {
            Path nativeFile = files.saveFile(slot);
            addNative(candidates, city, nativeFile);
            try {
                Path backup = SavedBackups.logical(files, slot, nativeFile);
                if (backup != null) addNative(candidates, city, backup);
            } catch (IOException | RuntimeException damaged) {
                OptionalReads.unavailable("backup generation discovery", authority, damaged);
            }
        }
        Witness latest = latest(recording);
        if (latest != null && sameTimeline(city, latest.city())) candidates.add(latest);
        if (loaded != null && sameTimeline(city, loaded.city())) candidates.add(new Witness(loaded.city(), loaded.cityHash()));
        if (candidates.isEmpty()) return null;
        int month = candidates.stream().mapToInt(next -> next.city().month()).max().orElseThrow();
        List<Witness> tips = candidates.stream().filter(next -> next.city().month() == month).distinct().toList();
        // Different legacy same-month writes have no ordering proof. Certifying either would join independent edits.
        String token = tips.get(0).city().pairToken();
        boolean ambiguous = tips.stream().anyMatch(next -> !Objects.equals(token, next.city().pairToken()));
        return new Generation(ambiguous ? UNRESOLVED : null, 0, tips);
    }

    private static boolean sameTimeline(SavedTimeline.Context first, SavedTimeline.Context second) {
        return SavedTimeline.same(first.cityId(), first.timelineId(), first.pairToken(),
                second.cityId(), second.timelineId(), second.pairToken());
    }

    private static void addNative(List<Witness> candidates, SavedTimeline.Context wanted, Path path) {
        try {
            if (SaveInputs.notExists(path)) return;
            SavedHistory.Metadata metadata = SavedHistory.read(path, false);
            String owner = metadata.cityId != null ? metadata.cityId : metadata.legacyCityId;
            if (owner == null || metadata.cityMonth == null) return;
            SavedTimeline.Context city = SavedTimeline.context(metadata, metadata.cityMonth);
            if (sameTimeline(wanted, city)) candidates.add(new Witness(city, metadata.sourceHash));
        } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("saved city generation", path, damaged); }
    }

    @OptionalReads.Entry
    private static Witness latest(Path folder) throws IOException {
        return OptionalReads.read("recording generation", folder, () -> latestRead(folder)).value();
    }

    private static Witness latestRead(Path folder) throws IOException {
        if (folder == null || OptionalReads.missingDirectory(folder)) return null;
        try {
            Recording recording = Recording.at(folder);
            int last = recording.lastMonth();
            return last < 0 ? null : Recording.generation(recording.monthFile(last), last);
        } catch (IOException | RuntimeException damaged) {
            OptionalReads.unavailable("recording generation", folder, damaged);
            return null;
        }
    }

    /** A rewind cannot erase the only witness that the old timeline reached a later generation. */
    void rememberLatest(Path folder) throws IOException {
        Witness latest = latest(folder);
        if (latest == null) return;
        var inspected = OptionalReads.read("recording timeline head", authority, () -> {
            Path ledger = file(folder.resolve(Recording.MONTH_PREFIX + "0000000" + Recording.MONTH_SUFFIX));
            return new InspectedHead(ledger, recoverFile(ledger, latest.city()));
        });
        if (!inspected.available()) return;
        Path ledger = inspected.value().path();
        Generation prior = inspected.value().generation();
        if (prior == null || prior.city().month() < latest.city().month())
            store(ledger, new Head(null, new Generation(null, 0, List.of(latest)), null, null, null));
    }

    private record InspectedHead(Path path, Generation generation) { }

    Publication publication(SavedTimeline.Context city, String writer, long ordinal, Generation before) {
        return new Publication(city, writer, ordinal, before);
    }

    /** A load may use only the private history bound to its exact accepted city, and never changes its source folder. */
    AcceptedHistory acceptedPendingHistory(Path target, SavedTimeline.Context city, String cityHash) throws IOException {
        return new PendingHistories(authority, target).accepted(city, cityHash);
    }

    /** Explicitly passed only to a native city or recording checkpoint's final swap. */
    final class Publication {
        private final SavedTimeline.Context city;
        private final String writer;
        private final long ordinal;
        private final Generation before;
        private Generation published;
        private StagedHistory stagedHistory;
        private SavedHistory.Coverage coverage;
        private Path ledger;
        private String targetName, targetHash;
        private boolean swapped;
        private boolean headAvailable;
        java.util.function.Consumer<String> stageForChecks;
        Publication(SavedTimeline.Context city, String writer, long ordinal, Generation before) {
            this.city = city; this.writer = writer; this.ordinal = ordinal; this.before = before;
        }
        void stagedHistory(StagedHistory history) { stagedHistory = history; }
        void coverage(SavedHistory.Coverage proof) { coverage = proof; }
        boolean wasSwapped() { return swapped; }
        @OptionalReads.Entry
        private OptionalReads.Outcome<Generation> inspectHead(Path destination) {
            return OptionalReads.read("saved timeline head", authority, () -> {
                ledger = file(destination);
                if (!OptionalReads.absent(ledger) && SaveInputs.size(ledger) > MAX_HEAD_BYTES)
                    throw new IOException("The saved timeline head is too large.");
                Generation recovered = recoverFile(ledger, null);
                preservePendingHead(ledger, recovered);
                return recovered;
            });
        }
        /** These are the actual current city and staged replacement inputs, never optional graph evidence. */
        private PublicationInputs requiredInputs(Path target, Path tmp) throws IOException {
            Path destination = SavePaths.publication(authority, target);
            String newHash = SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "current city staging", tmp, () -> GameFiles.fileHash(tmp));
            String oldHash = SaveInputs.notExists(target, LinkOption.NOFOLLOW_LINKS) ? null : GameFiles.fileHash(target);
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            return new PublicationInputs(destination, newHash, oldHash);
        }
        void prepare(Path target, Path tmp, String cityHash) throws IOException {
            PublicationInputs inputs = requiredInputs(target, tmp);
            Path destination = inputs.destination();
            var inspected = inspectHead(destination);
            headAvailable = inspected.available();
            Generation prior = inspected.value();
            if (prior == null) prior = before;
            if (prior != null && prior.unresolved()) prior = null;
            if (prior != null && sameTimeline(city, prior.city()) && writer.equals(prior.writer()) && ordinal < prior.ordinal()) return;
            String newHash = inputs.newHash();
            Witness witness = new Witness(city, cityHash == null ? newHash : cityHash);
            List<Witness> witnesses = new ArrayList<>();
            if (prior != null && sameTimeline(city, prior.city()) && writer.equals(prior.writer()) && ordinal == prior.ordinal()) witnesses.addAll(prior.witnesses());
            if (!witnesses.contains(witness)) witnesses.add(witness);
            published = new Generation(writer, ordinal, witnesses);
            String oldHash = inputs.oldHash();
            String relative = SavePaths.appReference(authority, destination);
            if (cityHash == null) new PendingHistories(authority, destination, coverage).prepare(witness, stagedHistory);
            targetName = relative; targetHash = newHash;
            if (headAvailable) {
                Generation preceding = prior;
                headAvailable = OptionalReads.read("saved timeline head publication", authority, () -> {
                    store(ledger, new Head(null, preceding, new Pending(preceding, published, relative, oldHash, newHash), null, null));
                    return true;
                }).available();
            }
        }
        void committed() throws IOException {
            if (published != null && headAvailable) OptionalReads.read("saved timeline head publication", authority, () -> {
                store(ledger, new Head(null, published, null, targetName, targetHash)); return true;
            });
        }
        void swapped() { swapped = true; if (stageForChecks != null) stageForChecks.accept("afterCitySwap"); }
        Generation generation() { return published; }
        Path authority() { return authority; }
    }

    /** Keep the old interrupted witness before reusing the mutable target ledger; never copy full history here. */
    private void preservePendingHead(Path ledger, Generation recovered) throws IOException {
        if (OptionalReads.absent(ledger)) return;
        if (SaveInputs.size(ledger) > MAX_HEAD_BYTES) throw new IOException("The saved timeline head is too large.");
        byte[] bytes;
        try (var input = SaveInputs.newInputStream(ledger)) { bytes = input.readNBytes(MAX_HEAD_BYTES + 1); }
        if (bytes.length > MAX_HEAD_BYTES) throw new IOException("The saved timeline head grew while reading.");
        Head previous = GSON.fromJson(new String(bytes, StandardCharsets.UTF_8), Head.class);
        if (previous == null) throw new IOException("The saved timeline head is empty.");
        if (previous.pending() == null) return;
        String hash = GameFiles.byteHash(bytes);
        if (!hash.equals(GameFiles.fileHash(ledger))) throw new IOException("The saved timeline head changed while reading.");
        Pending pending = previous.pending();
        String actual = hashAt(SavePaths.appRelative(authority, pending.target()));
        if (Objects.equals(actual, pending.newHash()) && pending.after() != null && pending.after().equals(recovered)) {
            // The exact after-city witness already landed. This drops no history binding:
            // Publication.prepare still verifies/preserves the independent PendingHistories proof before the next swap.
            return;
        }
        if (!Objects.equals(actual, pending.oldHash()))
            throw new IOException("The interrupted timeline witness changed before conservation.");
        Path kept = SavePaths.within(savesDirectory(authority), ledger.resolveSibling(ledger.getFileName() + ".pending." + hash + ".original"));
        if (OptionalReads.absent(kept)) {
            Path tmp = SavePaths.within(savesDirectory(authority), kept.resolveSibling(kept.getFileName() + ".tmp"));
            boolean created = false;
            try {
                Files.write(tmp, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
                created = true;
                try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
                Files.move(tmp, kept);
            } finally { if (created) Files.deleteIfExists(tmp); }
        }
        if (!hash.equals(GameFiles.fileHash(kept)) || !hash.equals(GameFiles.fileHash(ledger)))
            throw new IOException("The interrupted timeline witness could not be preserved exactly.");
    }

    private void store(Path file, Head head) throws IOException {
        Path tmp = SavePaths.within(savesDirectory(authority), file.resolveSibling(file.getFileName() + ".tmp"));
        Files.createDirectories(file.getParent());
        try {
            Files.writeString(tmp, GSON.toJson(head), StandardCharsets.UTF_8);
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            GameFiles.moveOver(tmp, file);
        } finally { Files.deleteIfExists(tmp); }
    }
}
