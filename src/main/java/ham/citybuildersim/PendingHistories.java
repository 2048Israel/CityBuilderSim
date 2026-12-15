package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

/** A native target's temporary full history, bound to the exact city that can publish beside it.
 * WHY: a city-first crash needs its full prefix without creating a permanent origin on ordinary Resume. */
final class PendingHistories {
    private static final Gson GSON = new Gson();
    private final Path authority, target, folder, ledger;
    private record Binding(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) { }
    private record Ledger(Binding before, Binding after) { }

    PendingHistories(Path authority, Path target) {
        this.authority = authority.toAbsolutePath().normalize();
        this.target = target.toAbsolutePath().normalize();
        folder = directory(this.authority);
        ledger = folder.resolve(this.target.getFileName() + ".json");
    }

    static Path directory(Path authority) {
        return SavedGenerations.savesDirectory(authority).resolve(".pending-histories");
    }

    private Ledger read() throws IOException {
        if (Files.notExists(ledger, LinkOption.NOFOLLOW_LINKS)) return null;
        try (var in = Files.newBufferedReader(ledger, StandardCharsets.UTF_8)) {
            Ledger result = GSON.fromJson(in, Ledger.class);
            if (result == null) throw new IOException("The pending native history is damaged.");
            return result;
        }
    }

    private Binding selected(Ledger state, String cityHash) {
        if (state == null) return null;
        if (state.after() != null && Objects.equals(cityHash, state.after().city().cityHash())) return state.after();
        return state.before() != null && Objects.equals(cityHash, state.before().city().cityHash()) ? state.before() : null;
    }

    Path path(SavedGenerations.StagedHistory history) throws IOException {
        Path relative = Path.of(history.path());
        Path path = authority.resolve(relative).normalize();
        if (relative.isAbsolute() || !folder.equals(path.getParent())) throw new IOException("The pending native history path is invalid.");
        return path;
    }

    SavedGenerations.AcceptedHistory accepted(SavedTimeline.Context city, String cityHash) throws IOException {
        Binding bound = selected(read(), cityHash);
        if (bound == null || !bound.city().equals(new SavedGenerations.Witness(city, cityHash))
                || !Objects.equals(city.pairToken(), bound.history().pairToken())) return null;
        Path source = path(bound.history());
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) return null; // The final rename may already have landed.
        if (!bound.history().hash().equals(GameFiles.fileHash(source))) throw new IOException("The pending native history changed.");
        return new SavedGenerations.AcceptedHistory(source, bound.history().hash());
    }

    SavedGenerations.StagedHistory stage(HistorySave history) throws IOException {
        Files.createDirectories(folder);
        Ledger state = read();
        String prefix = target.getFileName() + ".history-";
        try (var entries = Files.newDirectoryStream(folder, prefix + "*")) {
            for (Path entry : entries) if (!referenced(state, entry)) Files.deleteIfExists(entry);
        }
        Path staged = Files.createTempFile(folder, prefix, ".tmp");
        boolean complete = false;
        try {
            try (var out = Files.newBufferedWriter(staged, StandardCharsets.UTF_8)) { GSON.toJson(history, out); }
            try (FileChannel channel = FileChannel.open(staged, StandardOpenOption.WRITE)) { channel.force(true); }
            String hash = GameFiles.fileHash(staged);
            SavedHistory.Metadata axis = SavedHistory.read(staged, true, false);
            if (!axis.axis || !axis.ordered || !Objects.equals(history.getSavePairToken(), axis.pairToken))
                throw new IOException("The staged native history is invalid.");
            complete = true;
            return new SavedGenerations.StagedHistory(authority.relativize(staged).toString().replace('\\', '/'), hash, axis.pairToken);
        } finally { if (!complete) Files.deleteIfExists(staged); }
    }

    void prepare(SavedGenerations.Witness city, SavedGenerations.StagedHistory history) throws IOException {
        Ledger previous = read();
        String oldHash = Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) ? GameFiles.fileHash(target) : null;
        Binding old = selected(previous, oldHash);
        Ledger pending = new Ledger(old, history == null ? null : new Binding(city, history));
        store(pending);
        discard(previous, pending);
    }

    /** Physical city bytes alone choose which of the two bounded histories is still needed. */
    void settle(Path liveHistory) throws IOException {
        Ledger state = read();
        if (state == null) return;
        String hash = Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) ? GameFiles.fileHash(target) : null;
        Binding kept = selected(state, hash);
        if (kept != null && Files.isRegularFile(liveHistory, LinkOption.NOFOLLOW_LINKS)
                && kept.history().hash().equals(GameFiles.fileHash(liveHistory))) kept = null;
        Ledger next = kept == null ? null : new Ledger(null, kept);
        if (next == null) Files.deleteIfExists(ledger); else store(next);
        discard(state, next);
    }

    void discardUnpublished(SavedGenerations.StagedHistory history) throws IOException {
        if (history != null && !referenced(read(), path(history))) Files.deleteIfExists(path(history));
    }

    private boolean referenced(Ledger state, Path path) throws IOException {
        return state != null && (state.before() != null && path(state.before().history()).equals(path)
                || state.after() != null && path(state.after().history()).equals(path));
    }

    private void discard(Ledger previous, Ledger next) throws IOException {
        if (previous == null) return;
        for (Binding binding : new Binding[] { previous.before(), previous.after() })
            if (binding != null) {
                Path source = path(binding.history());
                if (!referenced(next, source)) Files.deleteIfExists(source);
            }
    }

    private void store(Ledger state) throws IOException {
        Files.createDirectories(folder);
        Path tmp = Files.createTempFile(folder, target.getFileName() + ".ledger-", ".tmp");
        try {
            Files.writeString(tmp, GSON.toJson(state), StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            GameFiles.moveOver(tmp, ledger);
        } finally { Files.deleteIfExists(tmp); }
    }
}
