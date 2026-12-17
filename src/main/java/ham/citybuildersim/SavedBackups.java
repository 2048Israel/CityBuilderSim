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

    /** The journal of the slot's backups kept aside while a city swap that installed the next generation is under way (SVS1 REV 7). */
    private static Path kept(GameFiles files, int slot) {
        Path city = files.saveFile(slot);
        return SavePaths.bounded(files.getDirectory(), city.resolveSibling(city.getFileName() + ".backup-kept.json"));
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
        return read(files, slot, journal(files, slot));
    }

    private static Journal read(GameFiles files, int slot, Path journal) throws IOException {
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
    @OptionalReads.Entry
    static Path logical(GameFiles files, int slot, Path member) throws IOException {
        var result = OptionalReads.read("backup discovery", files.getDirectory(), () -> {
            Path city = files.saveFile(slot);
            probe(files, slot);
            if (OptionalReads.frozen(city)) return null;
            return OptionalReads.backup(city, () -> logicalRead(files, slot, member)).value();
        });
        if (!result.available()) OptionalReads.freezeAllBackups();
        return result.value();
    }

    private static Path logicalRead(GameFiles files, int slot, Path member) throws IOException {
        Journal state = read(files, slot);
        if (state == null) return SavePaths.canonical(member.resolveSibling(member.getFileName() + ".bak"));
        String wanted = member.getFileName() + ".bak";
        for (Member next : state.members()) if (wanted.equals(next.target()))
            return next.source() == null ? null : source(files, next);
        throw new IOException("The backup bundle member is missing.");
    }

    /** Inspect all members before any rotation, cleanup, recovery or journal replacement. */
    @OptionalReads.Entry
    private static void probe(GameFiles files, int slot) {
        var result = OptionalReads.read("backup discovery", files.getDirectory(), () -> { probeRead(files, slot); return true; });
        if (!result.available()) OptionalReads.freezeAllBackups();
    }

    private static void probeRead(GameFiles files, int slot) {
        Path city = files.saveFile(slot);
        if (!OptionalReads.firstBackupProbe(city) || OptionalReads.frozen(city)) return;
        OptionalReads.backup(city, () -> {
            for (Path member : List.of(files.saveFile(slot), files.mapFile(slot), files.historyFile(slot))) {
                Path backup = member.resolveSibling(member.getFileName() + ".bak");
                if (!Files.notExists(backup, LinkOption.NOFOLLOW_LINKS)) GameFiles.fileHash(backup);
            }
            Journal journal = read(files, slot);
            if (journal != null) for (Member member : journal.members()) if (member.source() != null) source(files, member);
            return true;
        });
    }

    static void recover(GameFiles files, int slot) throws IOException {
        Journal pending = recoveryJournal(files, slot);
        if (pending != null) optionalInstall(files, slot, pending, false);
        restoreKept(files, slot);
    }

    /**
     * (SVS1 REV 7) The slot's backups kept aside by Plan.install go back if the city swap they were kept for never landed: a crash,
     * a power cut or Quit without saving during the rename's retries left the next generation installed and nothing else to say so.
     * It never landed while the slot's city is still the copy its backup holds; once it landed, the kept copies are dropped.
     */
    private static void restoreKept(GameFiles files, int slot) {
        KeptAside pending = keptJournal(files, slot);
        if (pending == null) return;
        if (!pending.landed() && !optionalInstall(files, slot, pending.previous(), true)) return;
        dropKept(files, slot, pending.previous());
    }

    private record KeptAside(Journal previous, boolean landed) { }

    @OptionalReads.Entry
    private static KeptAside keptJournal(GameFiles files, int slot) {
        var result = OptionalReads.read("backup recovery discovery", files.getDirectory(), () -> {
            Path city = files.saveFile(slot);
            return OptionalReads.frozen(city) ? null : OptionalReads.backup(city, () -> {
                Journal previous = read(files, slot, kept(files, slot));
                if (previous == null) return null;
                Path backup = city.resolveSibling(city.getFileName() + ".bak");
                boolean landed = Files.notExists(city, LinkOption.NOFOLLOW_LINKS) || Files.notExists(backup, LinkOption.NOFOLLOW_LINKS)
                        || !GameFiles.fileHash(city).equals(GameFiles.fileHash(backup));
                return new KeptAside(previous, landed);
            }).value();
        });
        if (!result.available()) OptionalReads.freezeAllBackups();
        return result.value();
    }

    /** The kept journal goes before the copies it names, so no journal is left naming copies that are gone. */
    @OptionalReads.Entry
    private static void dropKept(GameFiles files, int slot, Journal previous) {
        var result = OptionalReads.read("backup cleanup", files.getDirectory(), () -> {
            Files.deleteIfExists(kept(files, slot));
            cleanup(files, previous);
            return true;
        });
        if (!result.available()) OptionalReads.freezeAllBackups();
    }

    /** A journal is written whole and forced before it replaces the one it names. */
    private static void writeJournal(Path journal, Journal state) throws IOException {
        Path tmp = Files.createTempFile(journal.getParent(), ".backup-journal-", ".tmp");
        try {
            Files.writeString(tmp, GSON.toJson(state), StandardCharsets.UTF_8);
            try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            GameFiles.moveOver(tmp, journal);
        } finally { Files.deleteIfExists(tmp); }
    }

    @OptionalReads.Entry
    private static Journal recoveryJournal(GameFiles files, int slot) {
        var result = OptionalReads.read("backup recovery discovery", files.getDirectory(), () -> {
            probe(files, slot);
            Path city = files.saveFile(slot);
            return OptionalReads.frozen(city) ? null : OptionalReads.backup(city, () -> read(files, slot)).value();
        });
        if (!result.available()) OptionalReads.freezeAllBackups();
        return result.value();
    }

    @OptionalReads.Entry
    private static boolean optionalInstall(GameFiles files, int slot, Journal state, boolean publish) {
        var result = OptionalReads.read("backup publication", files.getDirectory(), () -> {
            Path city = files.saveFile(slot);
            if (OptionalReads.frozen(city)) return false;
            install(files, slot, state, publish);
            return !OptionalReads.frozen(city);
        });
        if (!result.available()) OptionalReads.freezeAllBackups();
        return Boolean.TRUE.equals(result.value());
    }

    private static void install(GameFiles files, int slot, Journal state, boolean publish) throws IOException {
        Path root = files.savesDirectory();
        List<Path> ready = new ArrayList<>();
        try {
            // Every optional read and temporary copy finishes before a published backup changes.
            var staged = OptionalReads.backup(files.saveFile(slot), () -> {
              for (Member member : state.members()) if (member.source() != null) source(files, member);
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
              return true;
            });
            if (!staged.available()) return;
            if (publish) writeJournal(journal(files, slot), state);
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
        /** The slot's backups as they stood before install (SVS1 REV 6), the swap that installed, and whether they went back. */
        private Journal previous;
        private Path installedBy;
        private boolean restored;

        Plan(GameFiles files, int slot, HistorySave incoming) throws IOException {
            this.files = files; this.slot = slot;
            state = optionalPlan();
        }

        @OptionalReads.Entry
        private Journal optionalPlan() {
            var result = OptionalReads.read("backup plan", files.getDirectory(), () -> {
                probe(files, slot);
                Path target = files.saveFile(slot);
                return OptionalReads.frozen(target) ? null : OptionalReads.backup(target, this::prepare).value();
            });
            if (!result.available()) OptionalReads.freezeAllBackups();
            return result.value();
        }

        /** This operation stages only the optional backup; current conservation is checked separately. */
        private Journal prepare() throws IOException {
            Path city = files.saveFile(slot), history = files.historyFile(slot), map = files.mapFile(slot);
            if (Files.notExists(city, LinkOption.NOFOLLOW_LINKS)) return null;
            SavedHistory.Metadata saved = SavedHistory.read(city, false);
            if (saved.cityMonth == null) return null;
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
            if (!pair || saved.mapStamp != null && !matchesMap(map, saved.mapStamp, saved.cityMonth)) return null;
            // A rotating backup may itself contain the last complete older branch or wider prefix.
            Path oldBackup = logical(files, slot, history);
            SavedHistory.Metadata oldGraphs = oldBackup == null ? null : SavedHistory.optionalBackup(oldBackup, false, history);
            if (oldGraphs != null && (!SavedTimeline.same(graphs.cityId, graphs.timelineId, graphs.pairToken,
                    oldGraphs.cityId, oldGraphs.timelineId, oldGraphs.pairToken) || !graphs.contains(oldGraphs))
                    && (files.coverage() == null || !files.coverage().covers(oldBackup, false)))
                files.preserveBackupHistory(slot, oldBackup, oldGraphs.sourceHash);
            if (OptionalReads.frozen(city)) return null;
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
                return new Journal(List.copyOf(members));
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

        /** The swap of {@code file} installs the staged generation before its rename, the slot's backup as it stood kept aside first. */
        void install(Path file) throws IOException {
            if (installed || state == null) return;
            previous = optionalPrevious(file);
            if (previous == null) return;
            installedBy = file;
            installed = SavedBackups.optionalInstall(files, slot, state, true);
        }

        /**
         * The swap that installed the generation did not land: the slot's backup goes back as it stood (SVS1 REV 6). The outgoing
         * city may be one this build refuses, a newer build's; left installed, a rename a sync program refused made that city the
         * slot's only copy twice over and the backup that loaded was gone. A later member's swap installs nothing again.
         */
        void refused(Path file) {
            if (!installed || restored || previous == null || !file.equals(installedBy)) return;
            restored = true;
            if (SavedBackups.optionalInstall(files, slot, previous, true)) dropKept(files, slot, previous);
        }

        /** The swap that installed the generation landed: the backups kept aside for it are dropped with their journal (SVS1 REV 7). */
        void landed(Path file) {
            if (installed && !restored && previous != null && file.equals(installedBy)) dropKept(files, slot, previous);
        }

        @OptionalReads.Entry
        private Journal optionalPrevious(Path file) {
            var result = OptionalReads.read("backup plan", files.getDirectory(), () -> {
                Path city = files.saveFile(slot);
                // (SVS1 REV 6b) Only the city's own swap installs: a city that did not land (its .tmp unwritten) leaves the backup as
                // it stood, and its history, written after it all the same, does not make the outgoing city the slot's backup.
                if (!SavePaths.canonical(file).equals(SavePaths.canonical(city))) return null;
                return OptionalReads.frozen(city) ? null : OptionalReads.backup(city, this::stagePrevious).value();
            });
            if (!result.available()) OptionalReads.freezeAllBackups();
            return result.value();
        }

        /** Copies of the slot's three backups as they stand (an absent one recorded absent), staged as prepare() stages the outgoing city. */
        private Journal stagePrevious() throws IOException {
            Path city = files.saveFile(slot);
            Path root = SavePaths.canonical(files.savesDirectory());
            Path bundles = SavePaths.within(files.getDirectory(), root.resolve(".backup-bundles"));
            Files.createDirectories(bundles);
            Path folder = Files.createDirectory(bundles.resolve(city.getFileName() + "-previous-" + java.util.UUID.randomUUID()));
            List<Member> members = new ArrayList<>();
            try {
                for (Path original : List.of(city, files.mapFile(slot), files.historyFile(slot))) {
                    String target = original.getFileName() + ".bak";
                    Path backup = SavePaths.within(files.getDirectory(), root.resolve(target));
                    if (Files.notExists(backup, LinkOption.NOFOLLOW_LINKS)) { members.add(new Member(target, null, null)); continue; }
                    String hash = GameFiles.fileHash(backup);
                    Path copy = folder.resolve(target);
                    Files.copy(backup, copy);
                    if (!hash.equals(GameFiles.fileHash(copy))) throw new IOException("The slot's backup changed while it was kept aside.");
                    try (FileChannel channel = FileChannel.open(copy, StandardOpenOption.WRITE)) { channel.force(true); }
                    members.add(new Member(target, root.relativize(copy).toString().replace('\\', '/'), hash));
                }
                // No backup yet: nothing is kept aside, and cleanup() (which finds a folder by its members) would leave it behind.
                if (members.stream().allMatch(member -> member.source() == null)) Files.delete(folder);
                // (SVS1 REV 7) Journaled before the next generation is installed, so recovery finds them if the swap never lands.
                Journal kept = new Journal(List.copyOf(members));
                writeJournal(SavedBackups.kept(files, slot), kept);
                return kept;
            } catch (IOException | RuntimeException failure) {
                try (var entries = Files.newDirectoryStream(folder)) { for (Path entry : entries) Files.deleteIfExists(entry); }
                Files.deleteIfExists(folder);
                throw failure;
            }
        }

        @OptionalReads.Entry
        public void close() {
            if (state == null) return;
            var result = OptionalReads.read("backup cleanup", files.getDirectory(), () -> {
                Path city = files.saveFile(slot);
                if (OptionalReads.frozen(city)) return true;
                var absent = OptionalReads.backup(city, () -> OptionalReads.absent(journal(files, slot)));
                // The backups kept aside are dropped by landed() or refused(), or by recovery while their journal stands.
                if (Boolean.TRUE.equals(absent.value())) cleanup(files, state);
                return true;
            });
            if (!result.available()) OptionalReads.freezeAllBackups();
        }
    }

    private static boolean matchesMap(Path path, long expected, int month) throws IOException {
        try (var in = new DataInputStream(new InflaterInputStream(Files.newInputStream(path)))) {
            in.skipNBytes(CityMap.STAMP_AT - Integer.BYTES);
            return in.readInt() == month && in.readLong() == expected;
        }
    }
}
