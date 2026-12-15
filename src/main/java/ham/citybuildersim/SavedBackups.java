package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.zip.InflaterInputStream;

/** One recoverable rolling backup generation for a native target's city, map and history.
 * WHY: independently rotating three backups can manufacture a city/history pair that never existed. */
final class SavedBackups {
    private static final Gson GSON = new Gson();
    private record Member(String target, String source, String hash) { }
    private record Journal(List<Member> members) { }

    private static Path journal(GameFiles files, int slot) {
        Path city = files.saveFile(slot);
        return SavePaths.bounded(files.getDirectory(), city.resolveSibling(city.getFileName() + ".backup-pending.json"));
    }

    private static Path source(GameFiles files, Member member) throws IOException {
        Path relative = Path.of(member.source());
        Path root = SavePaths.canonical(files.savesDirectory());
        Path path = SavePaths.relative(root, member.source());
        if (relative.isAbsolute() || !path.startsWith(SavePaths.canonical(root.resolve(".backup-bundles"))))
            throw new IOException("The backup bundle source is invalid.");
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) || !member.hash().equals(GameFiles.fileHash(path)))
            throw new IOException("The staged backup bundle changed.");
        return path;
    }

    private static Journal read(GameFiles files, int slot) throws IOException {
        Path journal = journal(files, slot);
        if (Files.notExists(journal, LinkOption.NOFOLLOW_LINKS)) return null;
        try (var in = Files.newBufferedReader(journal, StandardCharsets.UTF_8)) {
            Journal state = GSON.fromJson(in, Journal.class);
            if (state == null || state.members() == null || state.members().size() != 3)
                throw new IOException("The backup bundle journal is damaged.");
            List<String> wanted = List.of(files.saveFile(slot).getFileName() + ".bak",
                    files.mapFile(slot).getFileName() + ".bak", files.historyFile(slot).getFileName() + ".bak");
            if (!state.members().stream().map(Member::target).toList().equals(wanted))
                throw new IOException("The backup bundle targets are invalid.");
            return state;
        }
    }

    /** Discovery follows the complete journal, never a partially installed set of .bak files. */
    static Path logical(GameFiles files, int slot, Path member) throws IOException {
        Journal state = read(files, slot);
        if (state == null) return SavePaths.canonical(member.resolveSibling(member.getFileName() + ".bak"));
        String wanted = member.getFileName() + ".bak";
        for (Member next : state.members()) if (wanted.equals(next.target()))
            return next.source() == null ? null : source(files, next);
        throw new IOException("The backup bundle member is missing.");
    }

    static void recover(GameFiles files, int slot) throws IOException {
        Journal pending = read(files, slot);
        if (pending != null) install(files, slot, pending);
    }

    private static void discardUnpublished(GameFiles files, int slot) throws IOException {
        Path root = SavePaths.within(files.getDirectory(), files.savesDirectory().resolve(".backup-bundles"));
        if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) return;
        try (var folders = Files.newDirectoryStream(root, files.saveFile(slot).getFileName() + "-*")) {
            for (Path folder : folders) if (Files.isDirectory(folder, LinkOption.NOFOLLOW_LINKS)) {
                for (Path member : List.of(files.saveFile(slot), files.mapFile(slot), files.historyFile(slot)))
                    Files.deleteIfExists(folder.resolve(member.getFileName()));
                try { Files.deleteIfExists(folder); } catch (java.nio.file.DirectoryNotEmptyException unknown) { }
            }
        }
    }

    private static void install(GameFiles files, int slot, Journal state) throws IOException {
        // Verify every source before changing even the first published backup.
        for (Member member : state.members()) if (member.source() != null) source(files, member);
        Path root = files.savesDirectory();
        List<Path> ready = new ArrayList<>();
        try {
            for (Member member : state.members()) {
                Path target = SavePaths.within(files.getDirectory(), root.resolve(member.target()));
                if (Files.exists(target, LinkOption.NOFOLLOW_LINKS) && (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) || !Files.isWritable(target)))
                    throw new IOException("The backup destination cannot be replaced: " + target);
                if (member.source() == null) { ready.add(null); continue; }
                Path tmp = Files.createTempFile(root, ".backup-install-", ".tmp");
                ready.add(tmp);
                Files.copy(source(files, member), tmp, StandardCopyOption.REPLACE_EXISTING);
                if (!member.hash().equals(GameFiles.fileHash(tmp))) throw new IOException("The backup install changed.");
                try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            }
            // Every copy and force has completed before a published backup changes.
            for (int i = 0; i < state.members().size(); i++) {
                Path target = SavePaths.within(files.getDirectory(), root.resolve(state.members().get(i).target()));
                if (ready.get(i) == null) Files.deleteIfExists(target);
                else GameFiles.moveOver(ready.get(i), target);
            }
        } finally {
            for (Path tmp : ready) if (tmp != null) Files.deleteIfExists(tmp);
        }
        Files.delete(journal(files, slot));
        cleanup(files, state);
    }

    private static void cleanup(GameFiles files, Journal state) {
        Path folder = null;
        for (Member member : state.members()) if (member.source() != null) {
            try {
                Path path = SavePaths.relative(files.savesDirectory(), member.source());
                if (!path.startsWith(SavePaths.canonical(files.savesDirectory().resolve(".backup-bundles")))) continue;
                folder = path.getParent(); Files.deleteIfExists(path);
            } catch (IOException ignored) { }
        }
        if (folder != null) try { Files.deleteIfExists(folder); } catch (IOException ignored) { }
    }

    static final class Plan implements AutoCloseable {
        private final GameFiles files;
        private final int slot;
        private final Journal state;
        private boolean installed;

        Plan(GameFiles files, int slot, HistorySave incoming) throws IOException {
            this.files = files; this.slot = slot;
            discardUnpublished(files, slot);
            Path city = files.saveFile(slot), history = files.historyFile(slot), map = files.mapFile(slot);
            if (!Files.isRegularFile(city, LinkOption.NOFOLLOW_LINKS)) { state = null; return; }
            SavedHistory.Metadata saved;
            try { saved = SavedHistory.read(city, false); }
            catch (IOException | RuntimeException damaged) {
                SaveConversions.rethrowResourceFailure(damaged);
                state = null; return;
            }
            if (saved.cityMonth == null) { state = null; return; }
            String owner = saved.cityId != null ? saved.cityId : saved.legacyCityId;
            SavedTimeline.Context context = new SavedTimeline.Context(owner, saved.timelineId, saved.pairToken,
                    saved.timelineAncestors, saved.cityMonth);
            SavedGenerations.AcceptedHistory pending = new SavedGenerations(files.getDirectory(), true)
                    .acceptedPendingHistory(city, context, saved.sourceHash);
            Path logicalHistory = pending == null ? history : pending.path();
            SavedHistory.Metadata graphs = SavedHistory.optional(logicalHistory, false);
            boolean pair = SavedHistory.nativePrefix(context, graphs)
                    || graphs != null && graphs.axis && graphs.ordered && graphs.endsAt(saved.cityMonth)
                    && !graphs.aheadOf(saved.cityMonth) && files.trustedLegacyBackup(slot, saved, graphs);
            if (!pair || saved.mapStamp != null && !matchesMap(map, saved.mapStamp, saved.cityMonth)) { state = null; return; }
            // A rotating backup may itself contain the last complete older branch or wider prefix.
            Path oldBackup = logical(files, slot, history);
            SavedHistory.Metadata oldGraphs = oldBackup == null ? null : SavedHistory.optional(oldBackup, false);
            if (oldGraphs != null && (!SavedTimeline.same(graphs.cityId, graphs.timelineId, graphs.pairToken,
                    oldGraphs.cityId, oldGraphs.timelineId, oldGraphs.pairToken) || !graphs.contains(oldGraphs))
                    && (files.coverage() == null || !files.coverage().covers(oldBackup, false)))
                files.preserveBackupHistory(slot, oldBackup, oldGraphs.sourceHash);
            Path root = SavePaths.canonical(files.savesDirectory());
            Path bundles = SavePaths.within(files.getDirectory(), root.resolve(".backup-bundles"));
            Files.createDirectories(bundles);
            Path folder = Files.createDirectory(bundles.resolve(city.getFileName() + "-" + java.util.UUID.randomUUID()));
            List<Member> members = new ArrayList<>();
            try {
                for (Path original : List.of(city, map, history)) {
                    Path input = original.equals(history) ? logicalHistory : original;
                    boolean absent = original.equals(map) && saved.mapStamp == null;
                    String target = original.getFileName() + ".bak";
                    if (absent) { members.add(new Member(target, null, null)); continue; }
                    String hash = GameFiles.fileHash(input);
                    Path copy = folder.resolve(original.getFileName());
                    Files.copy(input, copy);
                    if (!hash.equals(GameFiles.fileHash(copy))) throw new IOException("The previous save changed while staging its backup.");
                    try (FileChannel channel = FileChannel.open(copy, StandardOpenOption.WRITE)) { channel.force(true); }
                    members.add(new Member(target, root.relativize(copy).toString().replace('\\', '/'), hash));
                }
                state = new Journal(List.copyOf(members));
            } catch (IOException | RuntimeException failure) {
                try (var entries = Files.newDirectoryStream(folder)) { for (Path entry : entries) Files.deleteIfExists(entry); }
                Files.deleteIfExists(folder);
                throw failure;
            }
        }

        boolean handles(Path path) {
            Path target = SavePaths.canonical(path);
            return target.equals(SavePaths.canonical(files.saveFile(slot)))
                    || target.equals(SavePaths.canonical(files.mapFile(slot)))
                    || target.equals(SavePaths.canonical(files.historyFile(slot)));
        }

        void install() throws IOException {
            if (installed || state == null) return;
            Path journal = journal(files, slot), tmp = Files.createTempFile(journal.getParent(), ".backup-journal-", ".tmp");
            try {
                Files.writeString(tmp, GSON.toJson(state), StandardCharsets.UTF_8);
                try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
                GameFiles.moveOver(tmp, journal);
            } finally { Files.deleteIfExists(tmp); }
            SavedBackups.install(files, slot, state);
            installed = true;
        }

        public void close() {
            if (state != null && Files.notExists(journal(files, slot), LinkOption.NOFOLLOW_LINKS)) cleanup(files, state);
        }
    }

    private static boolean matchesMap(Path path, long expected, int month) {
        try (var in = new DataInputStream(new InflaterInputStream(Files.newInputStream(path)))) {
            in.skipNBytes(CityMap.STAMP_AT - Integer.BYTES);
            return in.readInt() == month && in.readLong() == expected;
        } catch (IOException | RuntimeException damaged) { return false; }
    }
}
