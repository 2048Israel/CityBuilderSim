package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** A native target's temporary full history, bound to the exact city that can publish beside it.
 * WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume. */
final class PendingHistories {
    private static final Gson GSON = new Gson();
    private final Path authority, target, folder, ledger;
    private final GameFiles files;
    private final int slot;
    private final SavedHistory.Coverage coverage;
    private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) { }
    private record Ledger(Binding before, Binding after) { }

    PendingHistories(Path authority, Path target) {
        this(authority, target, null);
    }

    PendingHistories(Path authority, Path target, SavedHistory.Coverage coverage) {
        this.authority = SavePaths.canonical(authority);
        this.target = SavePaths.canonical(target);
        this.coverage = coverage;
        // An optional ledger is only an address until its own read/write boundary.
        folder = directory(this.authority);
        ledger = folder.resolve(this.target.getFileName() + ".json");
        files = new GameFiles(this.authority, this.authority.resolve("no-legacy"));
        int found = SavePaths.slot(files.savesDirectory(), this.target);
        if (found < 0) throw new IllegalArgumentException("The pending native city is not a save slot.");
        slot = found;
    }

    static Path directory(Path authority) {
        return authority.resolve(GameFiles.SAVES_FOLDER).resolve(".pending-histories");
    }

    private Ledger read() throws IOException {
        if (SaveInputs.notExists(ledger, LinkOption.NOFOLLOW_LINKS)) return null;
        try (var in = SaveInputs.newBufferedReader(ledger, StandardCharsets.UTF_8)) {
            Ledger result = GSON.fromJson(in, Ledger.class);
            if (result == null) throw new IOException("The pending native history is damaged.");
            for (Binding binding : new Binding[] { result.before(), result.after() }) verified(binding);
            return result;
        }
    }

    private OptionalReads.Outcome<Ledger> inspected() {
        return OptionalReads.read("pending native history", ledger, this::read);
    }

    private Binding selected(Ledger state, String cityHash) {
        if (state == null) return null;
        if (state.after() != null && Objects.equals(cityHash, state.after().city().cityHash())) return state.after();
        return state.before() != null && Objects.equals(cityHash, state.before().city().cityHash()) ? state.before() : null;
    }

    Path path(SavedGenerations.StagedHistory history) throws IOException {
        Path relative = Path.of(history.path());
        Path path = SavePaths.appRelative(authority, history.path());
        if (relative.isAbsolute() || !SavePaths.same(folder, path.getParent())
                || !path.getFileName().toString().startsWith(target.getFileName() + ".history-")
                || !path.getFileName().toString().endsWith(".tmp")) throw new IOException("The pending native history path is invalid.");
        return path;
    }

    private boolean matches(Binding bound, SavedHistory.Reference reference) {
        SavedTimeline.Context city = bound.city().city();
        SavedHistory.Metadata axis = reference.metadata;
        return bound.history().hash().equals(reference.hash) && !reference.interpreted()
                && city.pairToken() != null && city.pairToken().equals(bound.history().pairToken())
                && SavedHistory.nativePrefix(city, axis);
    }

    private SavedHistory.Reference verified(Binding bound) throws IOException {
        if (bound == null) return null;
        if (bound.city() == null || bound.city().city() == null || bound.city().cityHash() == null
                || !bound.city().cityHash().matches("[0-9a-f]{64}") || bound.history() == null || bound.history().hash() == null)
            throw new IOException("The pending native history binding is damaged.");
        Path source = path(bound.history());
        if (OptionalReads.absent(source)) return null; // Its final rename may already have landed.
        SavedHistory.Reference reference = SavedHistory.Reference.capture(source, false);
        if (!matches(bound, reference)) throw new IOException("The pending native history does not match its city binding.");
        return reference;
    }

    /** Every proven binding remains discoverable when the player restores another exact city generation. */
    List<SavedHistory.Reference> candidates() throws IOException {
        Ledger state = read();
        if (state == null) return List.of();
        List<SavedHistory.Reference> found = new ArrayList<>();
        for (Binding binding : new Binding[] { state.before(), state.after() }) {
            SavedHistory.Reference reference = verified(binding);
            if (reference != null && found.stream().noneMatch(prior -> prior.hash.equals(reference.hash))) found.add(reference);
        }
        return List.copyOf(found);
    }

    @OptionalReads.Entry
    List<SavedHistory.Reference> optionalCandidates() {
        var result = OptionalReads.read("pending saved graphs", ledger, this::candidates);
        return result.value() == null ? List.of() : result.value();
    }

    SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException {
        return OptionalReads.read("pending native history", ledger, () -> acceptedBoundaryInputs(city, cityHash)).value();
    }

    SavedGenerations.AcceptedHistory acceptedBoundaryInputs(SavedTimeline.Context city, String cityHash) throws IOException {
        Binding bound = selected(read(), cityHash);
        if (bound == null || !bound.city().equals(new SavedGenerations.Witness(city, cityHash))
                || !Objects.equals(city.pairToken(), bound.history().pairToken())) return null;
        SavedHistory.Reference reference = verified(bound);
        return reference == null ? null : new SavedGenerations.AcceptedHistory(reference.path, reference.hash);
    }

    void protect(SavedHistory.Metadata next) throws IOException {
        protectBoundaryInputs(next);
    }

    void protectBoundaryInputs(SavedHistory.Metadata next) throws IOException {
        for (SavedHistory.Reference prior : optionalCandidates()) {
            boolean own = next != null && SavedTimeline.same(next.cityId, next.timelineId, next.pairToken,
                    prior.metadata.cityId, prior.metadata.timelineId, prior.metadata.pairToken);
            if (own && !next.contains(prior.metadata))
                throw new IOException("The history write would discard this city's earlier recorded months.");
        }
    }

    SavedGenerations.StagedHistory stage(HistorySave history) throws IOException {
        return OptionalReads.read("pending native history", ledger, () -> stageBoundaryInputs(history)).orThrow();
    }

    SavedGenerations.StagedHistory stageBoundaryInputs(HistorySave history) throws IOException {
        Files.createDirectories(folder);
        var inspected = inspected();
        Ledger state = inspected.value();
        String prefix = target.getFileName() + ".history-";
        if (inspected.available()) OptionalReads.read("pending history cleanup", ledger, () -> {
            try (var entries = SaveInputs.newDirectoryStream(folder, prefix + "*")) {
                for (Path entry : entries) if (!referenced(state, entry)) Files.deleteIfExists(entry);
            }
            return true;
        });
        Path staged = Files.createTempFile(folder, prefix, ".tmp");
        boolean complete = false;
        try {
            try (var out = Files.newBufferedWriter(staged, StandardCharsets.UTF_8)) { GSON.toJson(history, out); }
            try (FileChannel channel = SaveInputs.outputChannel(staged, StandardOpenOption.WRITE)) { channel.force(true); }
            String hash = GameFiles.fileHash(staged);
            SavedHistory.Metadata axis = SavedHistory.read(staged, true, false);
            if (!axis.axis || !axis.ordered || !Objects.equals(history.getSavePairToken(), axis.pairToken))
                throw new IOException("The staged native history is invalid.");
            complete = true;
            return new SavedGenerations.StagedHistory(SavePaths.appReference(authority, staged), hash, axis.pairToken);
        } finally { if (!complete) Files.deleteIfExists(staged); }
    }

    void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException {
        OptionalReads.read("pending native history", ledger, () -> { prepareBoundaryInputs(city, history); return true; }).orThrow();
    }

    void prepareBoundaryInputs(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException {
        var inspected = inspected();
        Ledger previous = inspected.value();
        if (!inspected.available()) {
            // Keep the unreadable ledger and its unknown sources. Make this exact
            // replacement discoverable after a city-first crash without that ledger.
            retainReplacement(history);
            return;
        }
        String oldHash = SaveInputs.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) ? GameFiles.fileHash(target) : null;
        Binding old = selected(previous, oldHash);
        Ledger pending = new Ledger(old, history == null ? null : new Binding(city, history));
        SavedHistory.Reference continuing = verified(pending.after());
        var preservation = OptionalReads.read("pending history preservation", ledger, () -> {
            preserveDiscarded(previous, pending, continuing == null ? null : continuing.metadata);
            return true;
        });
        if (!preservation.available()) { retainReplacement(history); return; }
        store(pending);
        OptionalReads.read("pending history cleanup", ledger, () -> { discard(previous, pending); return true; });
    }

    private void retainReplacement(SavedGenerations.StagedHistory history) throws IOException {
        if (history != null) OptionalReads.read("current replacement history preservation", ledger, () -> {
            Path source = path(history);
            SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "current replacement history proof", source, () -> {
                if (!history.hash().equals(GameFiles.fileHash(source))) throw new IOException("The current history staging changed.");
                return true;
            });
            files.preserveBackupHistory(slot, source, history.hash());
            return true;
        }).orThrow();
    }

    /** Physical city bytes alone choose which of the two bounded histories is still needed. */
    void settle(Path liveHistory) throws IOException {
        OptionalReads.read("pending native history", ledger, () -> { settleBoundaryInputs(liveHistory); return true; });
    }

    void settleBoundaryInputs(Path liveHistory) throws IOException {
        Ledger state = read();
        if (state == null) return;
        String hash = SaveInputs.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) ? GameFiles.fileHash(target) : null;
        Binding kept = selected(state, hash);
        SavedHistory.Reference continuing = verified(kept);
        if (kept != null && SaveInputs.isRegularFile(liveHistory, LinkOption.NOFOLLOW_LINKS)) {
            SavedHistory.Reference live = SavedHistory.Reference.capture(liveHistory, false);
            if (matches(kept, live)) { continuing = live; kept = null; }
        }
        Ledger next = kept == null ? null : new Ledger(null, kept);
        preserveDiscarded(state, next, continuing == null ? null : continuing.metadata);
        if (next == null) Files.deleteIfExists(ledger); else store(next);
        discard(state, next);
    }

    void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException {
        OptionalReads.read("pending native history", ledger, () -> { discardUnpublishedBoundaryInputs(history); return true; });
    }

    void discardUnpublishedBoundaryInputs(SavedGenerations.StagedHistory history) throws IOException {
        if (history != null && !referenced(read(), path(history))) Files.deleteIfExists(path(history));
    }

    private boolean referenced(Ledger state, Path path) throws IOException {
        return state != null && (state.before() != null && SavePaths.same(path(state.before().history()), path)
                || state.after() != null && SavePaths.same(path(state.after().history()), path));
    }

    private void preserveDiscarded(Ledger previous, Ledger next, SavedHistory.Metadata continuing) throws IOException {
        if (previous == null) return;
        for (Binding binding : new Binding[] { previous.before(), previous.after() })
            if (binding != null && !referenced(next, path(binding.history()))) {
                SavedHistory.Reference prior = verified(binding);
                if (prior != null && (continuing == null || !continuing.axis || !continuing.ordered
                        || !SavedTimeline.same(continuing.cityId, continuing.timelineId, continuing.pairToken,
                                prior.metadata.cityId, prior.metadata.timelineId, prior.metadata.pairToken)
                        || !continuing.contains(prior.metadata)) && (coverage == null || !coverage.covers(prior)))
                    files.preserveBackupHistory(slot, prior.path, prior.hash);
            }
    }

    private void discard(Ledger previous, Ledger next) throws IOException {
        if (previous == null) return;
        for (Binding binding : new Binding[] { previous.before(), previous.after() })
            if (binding != null) {
                Path source = path(binding.history());
                if (!referenced(next, source)) {
                    verified(binding);
                    Files.deleteIfExists(source);
                }
            }
    }

    private void store(Ledger state) throws IOException {
        Files.createDirectories(folder);
        Path tmp = Files.createTempFile(folder, target.getFileName() + ".ledger-", ".tmp");
        try {
            Files.writeString(tmp, GSON.toJson(state), StandardCharsets.UTF_8);
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            GameFiles.moveOver(tmp, ledger);
        } finally { Files.deleteIfExists(tmp); }
    }
}
