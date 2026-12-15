package ham.citybuildersim;

import com.google.gson.Gson;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * One recorded city on disk (TR1, 2026-10-31): the folder {@code recordings/<id>/} that "Record this city" keeps, and the one
 * place that knows its files. A month is one file ({@code month-0000123.bin}: a head, the map's sidecar as the game made it,
 * then the save as compact JSON, gzipped), the history one more ({@code history.json.gz}), the meta
 * ({@code recording.json}) says whose it is, and each sitting's input is a log ({@code input-<epochMs>.bin.gz}, InputLog).
 * Reading is by month: the map comes first, and replay verifies its checkpoint's branch proof before showing its graphs. Writing is two
 * {@link SaveWriter.Task}s built on the FX thread from snapshots and run on the save writer's thread, so a month pays only
 * its fill. No JavaFX.
 *
 * WHY IT EXISTS (TR1)
 *
 * Jerus is filming the game's trailer, and a live take cannot be repeated: a peg breaks by chance
 * ({@code ForeignAccounts.BREAK_BASE}, {@code BREAK_SLOPE}), a collapse comes when it comes, and a big city's month takes
 * time. So the city is played once, reloading earlier saves until the story happens, and every month of the timeline last
 * played is kept; the replay (ReplayCity) shows any month of it on a throwaway copy, as often as he likes. The history is not
 * written every month (his is 6 to 27 MB): it goes at the autosave's pace and when recording stops, and the replay cuts it at
 * the month on screen (HistorySave.cutAt).
 */
public final class Recording {

    /** The first four bytes of a month's file: "CREC". */
    public static final int MAGIC = 0x43524543;

    /** The month file's layout: 1 is the head (magic, format, month, map length), the map's sidecar, then the save's gzipped JSON. */
    public static final int FORMAT = 1;

    /** What a month's file name starts with; the month follows in seven digits, so the folder sorts the way the months run. */
    public static final String MONTH_PREFIX = "month-";

    /** What a month's file name ends with. */
    public static final String MONTH_SUFFIX = ".bin";

    /** The history's file in the folder: its compact JSON, gzipped. */
    public static final String HISTORY_FILE = "history.json.gz";

    /** The meta's file in the folder: who the recording is of, as JSON. */
    public static final String META_FILE = "recording.json";

    /** What a sitting's input log starts with in the folder; the sitting's start in epoch milliseconds follows. */
    public static final String INPUT_PREFIX = "input-";

    /** What a sitting's input log ends with. */
    public static final String INPUT_SUFFIX = ".bin.gz";

    /** How hard the save's JSON is deflated (java.util.zip): the default, 6 - ReplayCheck prints the size and time of 6 and of 1 on a grown city. */
    public static final int DEFLATE_LEVEL = java.util.zip.Deflater.DEFAULT_COMPRESSION;

    /** The longest the name part of an id is, so a long city name does not make a long folder name. */
    static final int ID_NAME_LENGTH = 40;

    /** Who a recording is of: kept in recording.json when the first month is written. {@code earth}: the city stands on the real Earth. */
    public record Meta(String id, String cityName, String version, int saveFormat, long startedAt, boolean earth) { }

    private static final Gson GSON = new Gson();

    private final Path folder;
    private final Meta meta;

    private Recording(Path folder, Meta meta) {
        this.folder = folder;
        this.meta = meta;
    }

    /* ------------------------------ ids and listing ------------------------------ */

    /**
     * A file-safe id for a new recording: the city's name in lower case without accents, its words joined by hyphens, then
     * the moment as {@code yyyyMMdd-HHmmss} - "medellin-20261031-142355". A name with no letters or digits gives "city".
     */
    public static String newId(String cityName, long epochMs) {
        String plain = cityName == null ? "" : Normalizer.normalize(cityName, Normalizer.Form.NFD);
        StringBuilder slug = new StringBuilder();
        boolean gap = false;
        for (int i = 0; i < plain.length(); i++) {
            char c = Character.toLowerCase(plain.charAt(i));
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                if (gap && slug.length() > 0) slug.append('-');
                slug.append(c);
                gap = false;
            } else if (Character.getType(c) != Character.NON_SPACING_MARK) {
                gap = true;
            }
        }
        if (slug.length() > ID_NAME_LENGTH) slug.setLength(ID_NAME_LENGTH);
        while (slug.length() > 0 && slug.charAt(slug.length() - 1) == '-') slug.setLength(slug.length() - 1);
        String name = slug.length() == 0 ? "city" : slug.toString();
        LocalDateTime at = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMs), ZoneId.systemDefault());
        return name + "-" + at.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss", Locale.ROOT));
    }

    /** The shape {@link #newId} writes: words of letters and digits joined by hyphens, the day, the time. */
    private static final java.util.regex.Pattern ID_SHAPE = java.util.regex.Pattern.compile("([a-z0-9]+(?:-[a-z0-9]+)*)-\\d{8}-\\d{6}");

    /**
     * Whether {@code id} is exactly the shape {@link #newId} writes (TR2): a recording's id comes back from a save a player can
     * edit, and it names a folder under {@code recordings/}, so nothing else - no separator, no dot, no drive - is accepted.
     */
    public static boolean isId(String id) {
        if (id == null) return false;
        java.util.regex.Matcher m = ID_SHAPE.matcher(id);
        return m.matches() && m.group(1).length() <= ID_NAME_LENGTH;
    }

    /** The recording in a folder; its meta() is null when the folder holds none that can be read. */
    @OptionalReads.Entry
    public static Recording at(Path folder) {
        Recording result = OptionalReads.read("recording metadata", folder, () -> atRead(folder)).value();
        return result == null ? new Recording(folder, null) : result;
    }

    private static Recording atRead(Path folder) {
        folder = SavePaths.canonical(folder);
        Meta meta = null;
        try {
            Path file = folder.resolve(META_FILE);
            if (!OptionalReads.absent(file)) meta = GSON.fromJson(SaveInputs.readString(file, StandardCharsets.UTF_8), Meta.class);
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recording metadata", folder, e); meta = null;
        }
        return new Recording(folder, meta);
    }

    /** Every folder in {@code recordingsDirectory} that holds a meta, newest started first; empty when the folder is missing. */
    @OptionalReads.Entry
    public static List<Recording> all(Path recordingsDirectory) {
        var result = OptionalReads.read("recordings", recordingsDirectory, () -> allRead(recordingsDirectory)).value();
        return result == null ? List.of() : result;
    }

    private static List<Recording> allRead(Path recordingsDirectory) throws IOException {
        List<Recording> found = new ArrayList<>();
        if (recordingsDirectory == null || OptionalReads.missingDirectory(recordingsDirectory)) return found;
        try (DirectoryStream<Path> entries = SaveInputs.newDirectoryStream(recordingsDirectory)) {
            for (Path entry : entries) {
                if (!SaveInputs.readAttributes(entry, java.nio.file.attribute.BasicFileAttributes.class).isDirectory()) continue;
                Recording r = at(entry);
                if (r.meta != null) found.add(r);
            }
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recordings", recordingsDirectory, e);
        }
        found.sort(Comparator.comparingLong((Recording r) -> r.meta.startedAt()).reversed().thenComparing(Recording::id));
        return found;
    }

    /* --------------------------------- reading ---------------------------------- */

    public Path folder() { return folder; }

    /** The recording's id: its folder's name. */
    public String id() { return folder.getFileName().toString(); }

    /** Who it is of, or null in a folder with no readable meta. */
    public Meta meta() { return meta; }

    /** The file a month is in; it may not exist. */
    public Path monthFile(int month) {
        return folder.resolve(MONTH_PREFIX + String.format(Locale.ROOT, "%07d", month) + MONTH_SUFFIX);
    }

    /** The months on disk, ascending, from the folder's listing (a .bak or .tmp beside a month is not one). */
    @OptionalReads.Entry
    public int[] months() {
        int[] result = OptionalReads.read("recorded months", folder, this::monthsRead).value();
        return result == null ? new int[0] : result;
    }

    private int[] monthsRead() throws IOException {
        List<Integer> found = new ArrayList<>();
        if (!OptionalReads.missingDirectory(folder)) {
            try (DirectoryStream<Path> entries = SaveInputs.newDirectoryStream(folder, MONTH_PREFIX + "*" + MONTH_SUFFIX)) {
                for (Path entry : entries) {
                    int m = monthOf(entry.getFileName().toString());
                    if (m >= 0) found.add(m);
                }
            } catch (IOException | RuntimeException e) {
                OptionalReads.unavailable("recorded months", folder, e);
            }
        }
        return found.stream().sorted().mapToInt(Integer::intValue).toArray();
    }

    /** The month a file name stands for, or -1 when it is not exactly a month file's name. */
    static int monthOf(String name) {
        if (!name.startsWith(MONTH_PREFIX) || !name.endsWith(MONTH_SUFFIX)) return -1;
        String digits = name.substring(MONTH_PREFIX.length(), name.length() - MONTH_SUFFIX.length());
        if (digits.length() != 7) return -1;
        for (int i = 0; i < digits.length(); i++) if (digits.charAt(i) < '0' || digits.charAt(i) > '9') return -1;
        return Integer.parseInt(digits);
    }

    /** The first month on disk, or -1 with none. */
    public int firstMonth() {
        int[] m = months();
        return m.length == 0 ? -1 : m[0];
    }

    /** The last month on disk, or -1 with none. */
    public int lastMonth() {
        int[] m = months();
        return m.length == 0 ? -1 : m[m.length - 1];
    }

    /** Every file in the folder, in bytes (the logs and the .bak beside a rewritten month too). */
    @OptionalReads.Entry
    public long bytes() {
        Long result = OptionalReads.read("recording size", folder, this::bytesRead).value();
        return result == null ? 0 : result;
    }

    private long bytesRead() throws IOException {
        long total = 0;
        if (OptionalReads.missingDirectory(folder)) return 0;
        try (DirectoryStream<Path> entries = SaveInputs.newDirectoryStream(folder)) {
            for (Path entry : entries) {
                var attributes = SaveInputs.readAttributes(entry, java.nio.file.attribute.BasicFileAttributes.class);
                if (attributes.isRegularFile()) total += attributes.size();
            }
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recording size", folder, e);
        }
        return total;
    }

    /**
     * The map sidecar of a month, as the game made it (deflated), or null: no file for the month, the city had no map then, or
     * the file will not read. Reads the head of the file and the map and no more.
     */
    @OptionalReads.Entry
    public byte[] mapOf(int month) {
        return OptionalReads.read("recorded map", folder, () -> mapRead(month)).value();
    }

    private byte[] mapRead(int month) throws IOException {
        Path file = monthFile(month);
        if (OptionalReads.absent(file)) return null;
        try (DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(SaveInputs.newInputStream(file)))) {
            int length = readHead(in, month);
            if (length < 0) return null;
            byte[] map = in.readNBytes(length);
            return map.length == length ? map : null;
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recorded map", file, e); return null;
        }
    }

    /** The month's save as compact JSON, or null when there is no file for it or it will not read. */
    @OptionalReads.Entry
    public String saveJsonOf(int month) {
        return OptionalReads.read("recorded city", folder, () -> saveJsonRead(month)).value();
    }

    private String saveJsonRead(int month) throws IOException {
        Path file = monthFile(month);
        if (OptionalReads.absent(file)) return null;
        try (DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(SaveInputs.newInputStream(file)))) {
            int length = readHead(in, month);
            if (length == -2) return null;
            if (length > 0) in.skipNBytes(length);
            try (GZIPInputStream gz = new GZIPInputStream(in)) {
                return new String(gz.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recorded city", file, e); return null;
        }
    }

    /** Reads a month file's head: the map's length (-1: none), or -2 when it is not this recording's format or this month's. */
    private static int readHead(DataInputStream in, int month) throws IOException {
        if (in.readInt() != MAGIC) return -2;
        if (in.readInt() != FORMAT) return -2;
        if (in.readInt() != month) return -2;
        int length = in.readInt();
        return length < 0 ? -1 : length;
    }

    /** The history, parsed, or null when there is none yet or it will not read. */
    public HistorySave history() {
        return history(null, null, false);
    }

    /** The full recording axis, selected only from generations proven to belong to the expected city. */
    public HistorySave history(String cityId, String cityToken) {
        return history(cityId, cityToken, true);
    }

    record ProvenHistory(HistorySave history, String sourceHash) { }

    /** The exact decompressed city JSON is what a replay scratch load actually accepts. */
    static SavedGenerations.Witness generation(Path file, int month) throws IOException {
        String before = GameFiles.fileHash(file);
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            SavedHistory.Metadata city;
            try (var in = new DataInputStream(new java.io.BufferedInputStream(SaveInputs.newInputStream(file)))) {
                int length = readHead(in, month);
                if (length == -2) return null;
                if (length > 0) in.skipNBytes(length);
                try (var raw = new java.security.DigestInputStream(new GZIPInputStream(in), digest);
                     var reader = new java.io.BufferedReader(new java.io.InputStreamReader(raw, StandardCharsets.UTF_8))) {
                    city = SavedHistory.read(reader, false);
                    char[] tail = new char[8192];
                    while (reader.read(tail) != -1) { }
                }
            }
            if (!before.equals(GameFiles.fileHash(file))) throw new IOException("The recording checkpoint changed while reading.");
            String owner = city.cityId != null ? city.cityId : city.legacyCityId;
            if (owner == null || city.cityMonth == null || city.cityMonth != month) return null;
            return new SavedGenerations.Witness(SavedTimeline.context(city, month),
                    java.util.HexFormat.of().formatHex(digest.digest()));
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    /** An existing recording master can already protect the accepted native prefix without another full origin. */
    @OptionalReads.Entry
    static boolean hasPrefix(Path folder, HistorySave accepted, SavedTimeline.Context through) {
        Boolean result = OptionalReads.read("recorded graph prefix", folder, () -> hasPrefixRead(folder, accepted, through)).value();
        return Boolean.TRUE.equals(result);
    }

    private static boolean hasPrefixRead(Path folder, HistorySave accepted, SavedTimeline.Context through) {
        if (accepted == null) return false;
        try {
            SavedHistory.Metadata prior = SavedHistory.optional(folder.resolve(HISTORY_FILE), true);
            return prior != null && prior.axis && prior.ordered
                    && SavedTimeline.admittedThrough(through, prior, prior.sourceHash, through.month()) == through.month()
                    && prior.contains(SavedHistory.of(accepted).through(through.month()))
                    && SavedHistory.Reference.capture(folder.resolve(HISTORY_FILE), true).load()
                            .containsRecordedPrefix(accepted.cutAt(through.month()), through.month());
        } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graph prefix", folder, damaged); return false; }
    }

    /** A quick step's map and immutable branch proof come from the same verified checkpoint bytes. */
    record Checkpoint(byte[] map, SavedTimeline.Context context) { }

    Checkpoint quickCheckpoint(int month) { return readCheckpoint(month, true); }

    /** Stream a recorded checkpoint's immutable owner and branch proof, verifying its exact recorded bytes. */
    SavedTimeline.Context checkpoint(int month) {
        Checkpoint saved = readCheckpoint(month, false);
        return saved == null ? null : saved.context();
    }

    @OptionalReads.Entry
    private Checkpoint readCheckpoint(int month, boolean keepMap) {
        return OptionalReads.read("recorded checkpoint", folder, () -> readCheckpointInput(month, keepMap)).value();
    }

    private Checkpoint readCheckpointInput(int month, boolean keepMap) {
        Path file = monthFile(month);
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            SavedHistory.Metadata city;
            byte[] map = null;
            try (var raw = new java.security.DigestInputStream(SaveInputs.newInputStream(file), digest);
                 var in = new DataInputStream(new java.io.BufferedInputStream(raw))) {
                int length = readHead(in, month);
                if (length == -2) return null;
                if (keepMap) {
                    if (length < 0) return null;
                    map = in.readNBytes(length);
                    if (map.length != length) return null;
                }
                byte[] skipped = new byte[8192];
                for (int remaining = keepMap ? 0 : Math.max(0, length); remaining > 0;) {
                    int read = in.read(skipped, 0, Math.min(remaining, skipped.length));
                    if (read < 0) return null;
                    remaining -= read;
                }
                try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(new GZIPInputStream(in), StandardCharsets.UTF_8))) {
                    city = SavedHistory.read(reader, false);
                    in.transferTo(OutputStream.nullOutputStream());
                }
            }
            if (!java.util.HexFormat.of().formatHex(digest.digest()).equals(GameFiles.fileHash(file))) return null;
            String owner = city.cityId != null ? city.cityId : city.legacyCityId;
            if (owner == null || city.cityMonth == null || city.cityMonth != month) return null;
            return new Checkpoint(map, SavedTimeline.context(city, month));
        } catch (java.security.NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
        catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded checkpoint", file, damaged); return null; }
    }

    /** Candidate coverage follows the latest recorded branch; the loaded checkpoint separately proves admission. */
    @OptionalReads.Entry
    ProvenHistory history(SavedTimeline.Context checkpoint, int shownMonth) {
        return OptionalReads.read("recorded graphs", folder, () -> historyRead(checkpoint, shownMonth)).value();
    }

    private ProvenHistory historyRead(SavedTimeline.Context checkpoint, int shownMonth) {
        try {
            if (checkpoint.pairToken() == null && checkpoint.originHashes().isEmpty()) {
                OptionalReads.unavailable("earlier recorded graphs", folder,
                        new IOException("Earlier graphs are not proven this city's: this legacy checkpoint has no content witness."));
                return null;
            }
            int last = lastMonth();
            if (last < 0) return null;
            SavedTimeline.Context latest = checkpoint(last);
            java.util.function.Predicate<SavedTimeline.Context> admitsShown = anchor -> {
                return SavedTimeline.descendsFrom(anchor, checkpoint, shownMonth);
            };
            java.util.Map<Integer, SavedTimeline.Context> tips = new java.util.HashMap<>();
            tips.put(last, latest);
            tips.put(shownMonth, checkpoint);
            Path current = SavePaths.canonical(folder.resolve(HISTORY_FILE));
            record Candidate(SavedHistory.Reference source, int through) { }
            List<Candidate> readable = new ArrayList<>();
            for (Path candidate : SavedHistory.graphCandidates(folder, HISTORY_FILE)) {
                if (SaveInputs.notExists(candidate) || candidate.getFileName().toString().contains(".format-")) continue;
                try {
                    var next = SavedHistory.Reference.capture(candidate, !candidate.getFileName().toString().contains(".history-origin."));
                    var axis = next.metadata;
                    if (!axis.ordered || !java.util.Objects.equals(checkpoint.cityId(), axis.cityId)) continue;
                    boolean same = SavedTimeline.same(checkpoint.cityId(), checkpoint.timelineId(), checkpoint.pairToken(),
                            axis.cityId, axis.timelineId, axis.pairToken);
                    Integer descendantCut = axis.timelineAncestors.get(SavedTimeline.effective(checkpoint.cityId(), checkpoint.timelineId()));
                    if (!same && !(descendantCut != null && shownMonth <= descendantCut)
                            && SavedTimeline.admittedThrough(checkpoint, axis, next.hash, shownMonth) != shownMonth) continue;
                    SavedTimeline.Context anchor = null;
                    int tipMonth = axis.lastMonth == null ? shownMonth : Math.min(last, axis.lastMonth);
                    for (int probe : new int[] { last, tipMonth, shownMonth }) {
                        if (!tips.containsKey(probe)) tips.put(probe, checkpoint(probe));
                        SavedTimeline.Context proof = tips.get(probe);
                        boolean nativeBranch = proof != null && proof.timelineId() != null && !proof.timelineId().isBlank()
                                && axis.timelineId != null && !axis.timelineId.isBlank()
                                && proof.timelineId().equals(axis.timelineId) && java.util.Objects.equals(proof.cityId(), axis.cityId);
                        boolean bound = proof != null && (nativeBranch || SavedHistory.nativePrefix(proof, axis)
                                || proof.originHashes().contains(next.hash));
                        if (bound && admitsShown.test(proof) && SavedTimeline.admittedThrough(proof, axis, next.hash, probe) == probe) {
                            anchor = proof;
                            break;
                        }
                    }
                    if (anchor == null) continue;
                    int through = SavedTimeline.admittedThrough(anchor, axis, next.hash, anchor.month());
                    if (through != Integer.MIN_VALUE) readable.add(new Candidate(next, through));
                } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graphs", candidate, damaged); }
            }
            while (!readable.isEmpty()) {
                Candidate best = readable.get(0);
                SavedHistory.Metadata coverage = best.source().metadata.through(best.through());
                for (var next : readable) {
                    SavedHistory.Metadata nextCoverage = next.source().metadata.through(next.through());
                    if (SavedHistory.better(nextCoverage, coverage)
                            || !SavedHistory.better(coverage, nextCoverage) && SavePaths.same(next.source().path, current)) {
                        best = next;
                        coverage = nextCoverage;
                    }
                }
                try {
                    HistorySave history = best.source().load().cutAt(best.through());
                    // The latest compatible checkpoint, or this retained branch's exact tip, proves G's later figures.
                    // Equal coverage favors the current master; a failed master can use a longer proven fallback.
                    // ReplayCity.historyAt cuts and restamps the separate model prefix at the shown checkpoint.
                    return new ProvenHistory(history, best.source().hash);
                } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graphs", best.source().path, damaged); readable.remove(best); }
            }
        } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graphs", folder, damaged); }
        return null;
    }

    @OptionalReads.Entry
    private HistorySave history(String cityId, String cityToken, boolean requireOwner) {
        return OptionalReads.read("recorded graphs", folder, () -> historyRead(cityId, cityToken, requireOwner)).value();
    }

    private HistorySave historyRead(String cityId, String cityToken, boolean requireOwner) {
        Path file = folder.resolve(HISTORY_FILE);
        try {
            int last = lastMonth();
            List<SavedHistory.Reference> readable = new ArrayList<>();
            for (Path candidate : List.of(file, file.resolveSibling(HISTORY_FILE + ".bak"))) {
                if (SaveInputs.notExists(candidate)) continue;
                try {
                    var next = SavedHistory.Reference.capture(candidate, true);
                    if (next.metadata.ordered && (!requireOwner || SavedTimeline.same(cityId, null, cityToken,
                            next.metadata.cityId, next.metadata.timelineId, next.metadata.pairToken))) readable.add(next);
                } catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graphs", candidate, damaged); }
            }
            while (!readable.isEmpty()) {
                SavedHistory.Reference best = readable.get(0);
                SavedHistory.Metadata bestCoverage = last < 0 ? best.metadata : best.metadata.through(last);
                for (var next : readable) {
                    SavedHistory.Metadata coverage = last < 0 ? next.metadata : next.metadata.through(last);
                    if (SavedHistory.better(coverage, bestCoverage)) { best = next; bestCoverage = coverage; }
                }
                try { return best.load(); }
                catch (IOException | RuntimeException damaged) { OptionalReads.unavailable("recorded graphs", best.path, damaged); readable.remove(best); }
            }
            return null;
        } catch (IOException | RuntimeException e) {
            OptionalReads.unavailable("recorded graphs", file, e);
            return null;
        }
    }

    /* --------------------------------- writing ---------------------------------- */

    /**
     * A month to write: built on the FX thread from a snapshot, run on the save writer's thread. It makes the folder, writes the
     * meta when the folder has none, then the month's file (the .tmp and the swap). With {@code dropLater} - the rewind: the
     * recording is always the timeline last played - it first deletes every month file numbered this month or above, BEFORE it
     * writes its own (TR2): a write that then fails leaves the timeline up to the month before, one timeline, and never the old
     * one's later months beside a new one's. If a delete fails the old timeline cannot be cleared, so nothing is written and
     * {@code onTimelineBroken} (may be null) is called on the writer's thread - the caller ends the recording. {@code map} is the
     * sidecar's bytes or null for none.
     */
    public static SaveWriter.Task monthTask(GameFiles files, Path folder, Meta meta, int month, DataSave snapshot, byte[] map, boolean dropLater,
                                            Runnable onTimelineBroken) {
        return monthTask(files, folder, meta, month, snapshot, map, dropLater, onTimelineBroken, null, null);
    }

    /** A live recording shares its load's private branch with every native save. */
    static SaveWriter.Task monthTask(GameFiles files, Path folder, Meta meta, int month, DataSave snapshot, byte[] map, boolean dropLater,
                                    Runnable onTimelineBroken, SavedTimeline.Ticket ticket, HistorySave.Later originHistory) {
        DataSave owned = snapshot.snapshot();
        return new SaveWriter.Task() {
            @Override public Path target() {
                return requiredMonthTarget(folder, month);
            }

            @Override public GameFiles.Result write() {
                boolean completed = false;
                try {
                    GameFiles.Result outcome = OptionalReads.read("recording checkpoint task", folder,
                            this::writeInputs).orThrow();
                    completed = outcome.ok;
                    return outcome;
                } catch (IOException | RuntimeException failure) {
                    Path label = folder.resolve(MONTH_PREFIX + String.format(Locale.ROOT, "%07d", month) + MONTH_SUFFIX);
                    return GameFiles.Result.failed(label, failure);
                } finally {
                    if (dropLater && !completed && onTimelineBroken != null) onTimelineBroken.run();
                }
            }

            private GameFiles.Result writeInputs() {
                return SavedGenerations.withLock(files.getDirectory(), target(), () -> {
                    SavedGenerations heads = new SavedGenerations(files.getDirectory());
                    try { if (dropLater) heads.rememberLatest(folder); }
                    catch (IOException | RuntimeException failure) { return GameFiles.Result.failed(target(), failure); }
                    if (ticket == null) return writeResolved(null);
                    synchronized (ticket.session().writer()) {
                        try {
                            HistorySave firstHistory = ticket.session().needsOrigin() && originHistory != null
                                    ? originHistory.get().snapshot() : null;
                            SavedTimeline.Origin origin = ticket.session().archive(ticket, owned, firstHistory, heads, folder);
                            files.preserveOrigin(folder.resolve(HISTORY_FILE), origin);
                            SavedGenerations.Publication publication = ticket.session().publication(ticket, owned, heads, true);
                            GameFiles.Result result = writeResolved(publication);
                            if (result.ok) {
                                ticket.session().cityPublished(ticket, owned, publication);
                                ticket.session().archivePublished();
                            }
                            return result;
                        } catch (IOException | RuntimeException failure) { return GameFiles.Result.failed(target(), failure); }
                    }
                });
            }

            private GameFiles.Result writeResolved(SavedGenerations.Publication publication) {
                if (dropLater) return files.withRecordingRewind(folder, month, owned, () -> writeMonth(publication), onTimelineBroken);
                return writeMonth(publication);
            }

            private GameFiles.Result writeMonth(SavedGenerations.Publication publication) {
                Path path = target();
                try {
                    Files.createDirectories(folder);
                } catch (IOException e) {
                    return GameFiles.Result.failed(path, e);
                }
                if (dropLater && !dropMonthsFrom(folder, month)) {
                    if (onTimelineBroken != null) onTimelineBroken.run();
                    return GameFiles.Result.failed(path, "the months of the old timeline could not all be deleted, so month " + month + " is not written");
                }
                Path metaFile = folder.resolve(META_FILE);
                var metaExists = OptionalReads.read("recording metadata", folder, () -> SaveInputs.isRegularFile(folder.resolve(META_FILE)));
                if (Boolean.FALSE.equals(metaExists.value()) && meta != null) {
                    GameFiles.Result metaResult = files.write(metaFile, GSON.toJson(meta));
                    if (!metaResult.ok) return metaResult;
                }
                MonthBytes bytes;
                try {
                    bytes = encodedMonth(owned, map, month, DEFLATE_LEVEL);
                } catch (IOException e) {
                    return GameFiles.Result.failed(path, e);
                } catch (RuntimeException e) {
                    return GameFiles.Result.failed(path, "the city's numbers cannot be written down"
                            + owned.describeUnwritable() + " (" + e.getClass().getSimpleName() + ")");
                }
                return files.write(path, bytes.bytes(), publication, bytes.cityHash());
            }
        };
    }

    /** A month file's bytes: the head, the map, then the save's compact JSON gzipped at {@code level}. A number JSON cannot hold throws the RuntimeException Gson does. */
    static byte[] monthBytes(DataSave snapshot, byte[] map, int month, int level) throws IOException {
        return encodedMonth(snapshot, map, month, level).bytes();
    }

    private record MonthBytes(byte[] bytes, String cityHash) { }

    private static MonthBytes encodedMonth(DataSave snapshot, byte[] map, int month, int level) throws IOException {
        ByteArrayOutputStream raw = new ByteArrayOutputStream(map == null ? 1 << 18 : map.length + (1 << 18));
        DataOutputStream out = new DataOutputStream(raw);
        out.writeInt(MAGIC);
        out.writeInt(FORMAT);
        out.writeInt(month);
        out.writeInt(map == null ? -1 : map.length);
        if (map != null) out.write(map);
        out.flush();
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            try (Writer json = new OutputStreamWriter(new java.security.DigestOutputStream(new Gz(raw, level), digest), StandardCharsets.UTF_8)) {
                GSON.toJson(snapshot, json);
            }
            return new MonthBytes(raw.toByteArray(), java.util.HexFormat.of().formatHex(digest.digest()));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** The history to write: built on the FX thread from a snapshot; written whole (the .tmp and the swap), a newer one replacing one still waiting. */
    public static SaveWriter.Task historyTask(GameFiles files, Path folder, HistorySave snapshot) {
        return historyTask(files, folder, snapshot, null);
    }

    /** The context is captured with the snapshot, never read back from a later live game. */
    static SaveWriter.Task historyTask(GameFiles files, Path folder, HistorySave snapshot, SavedTimeline.Ticket ticket) {
        HistorySave owned = snapshot.snapshot();
        return new SaveWriter.Task() {
            @Override public Path target() {
                return requiredHistoryTarget(folder);
            }

            @Override public GameFiles.Result write() {
                var result = OptionalReads.read("recording history task", folder, this::writeInputs);
                return result.available() ? result.value() : GameFiles.Result.failed(folder.resolve(HISTORY_FILE), result.problem());
            }

            private GameFiles.Result writeInputs() {
                if (ticket == null) return writeResolved();
                return SavedGenerations.withLock(files.getDirectory(), target(), () -> {
                    synchronized (ticket.session().writer()) {
                        try {
                            SavedTimeline.Origin origin = ticket.session().archive(ticket, null, owned,
                                    new SavedGenerations(files.getDirectory()), folder);
                            files.preserveOrigin(target(), origin);
                            GameFiles.Result result = writeResolved();
                            if (result.ok) ticket.session().archivePublished();
                            return result;
                        } catch (IOException | RuntimeException failure) { return GameFiles.Result.failed(target(), failure); }
                    }
                });
            }

            private GameFiles.Result writeResolved() {
                Path path = target();
                if (owned.isUntrusted() || !owned.orderedAxis())
                    return GameFiles.Result.failed(path, "The loaded history could not be confirmed as this city's history; the recording's history was left unchanged.");
                try {
                    Files.createDirectories(folder);
                    ByteArrayOutputStream raw = new ByteArrayOutputStream(1 << 20);
                    try (Writer json = new OutputStreamWriter(new Gz(raw, DEFLATE_LEVEL), StandardCharsets.UTF_8)) {
                        GSON.toJson(owned, json);
                    }
                    byte[] bytes = raw.toByteArray();
                    if (ticket == null) return files.write(path, bytes);
                    // A newly stamped child can replace its exact inherited observations without another full original.
                    SavedTimeline.Context stamped = new SavedTimeline.Context(owned.getCityId(), owned.getTimelineId(),
                            owned.getSavePairToken(), owned.getTimelineAncestors(), ticket.city().month(), ticket.city().originHashes(),
                            ticket.city().historyWitnesses());
                    SavedHistory.Coverage coverage = new SavedHistory.Coverage(stamped, owned, ticket.session().loaded);
                    return files.withCoverage(coverage, () -> files.write(path, bytes));
                } catch (IOException e) {
                    return GameFiles.Result.failed(path, e);
                } catch (RuntimeException e) {
                    return GameFiles.Result.failed(path, "the history's numbers cannot be written down ("
                            + e.getClass().getSimpleName() + ")");
                }
            }
        };
    }

    /** Recording tasks resolve these required output identities before joining the writer queue. */
    private static Path requiredMonthTarget(Path folder, int month) {
        return SavePaths.currentOutput(folder.resolve(MONTH_PREFIX + String.format(Locale.ROOT, "%07d", month) + MONTH_SUFFIX));
    }

    private static Path requiredHistoryTarget(Path folder) {
        return SavePaths.currentOutput(folder.resolve(HISTORY_FILE));
    }

    private static boolean monthAtOrAfter(Path entry, int month) {
        String name = entry.getFileName().toString();
        if (name.length() < MONTH_PREFIX.length() + 7) return false;
        String digits = name.substring(MONTH_PREFIX.length(), MONTH_PREFIX.length() + 7);
        return digits.chars().allMatch(c -> c >= '0' && c <= '9') && Integer.parseInt(digits) >= month;
    }

    /** A first append after Load has no checkpoint, backup or temporary month to prune. Called under the recording locks. */
    @OptionalReads.Entry
    static boolean hasMonthsFrom(Path folder, int month) throws IOException {
        return OptionalReads.read("recorded rewind months", folder, () -> {
            if (SaveInputs.notExists(folder)) return false;
            try (DirectoryStream<Path> entries = SaveInputs.newDirectoryStream(folder, MONTH_PREFIX + "*")) {
                for (Path entry : entries) if (monthAtOrAfter(entry, month)) return true;
            }
            return false;
        }).orThrow();
    }

    /**
     * Deletes the month files numbered {@code month} or above (and a .bak or .tmp of one): the timeline last played is the one
     * kept, and the month about to be written is the new timeline's, so the old one's goes too. False when any could not be deleted
     * or the folder could not be listed - the old timeline is then not gone.
     */
    @OptionalReads.Entry
    private static boolean dropMonthsFrom(Path folder, int month) {
        var acquired = OptionalReads.read("recorded month pruning", folder, () -> {
            List<Path> months = new ArrayList<>();
            try (DirectoryStream<Path> entries = SaveInputs.newDirectoryStream(folder, MONTH_PREFIX + "*")) {
                for (Path entry : entries) if (monthAtOrAfter(entry, month)) months.add(entry);
            }
            return List.copyOf(months);
        });
        if (!acquired.available()) return false;
        boolean all = true;
        for (Path entry : acquired.value()) {
            try {
                Files.deleteIfExists(entry);
            } catch (IOException e) {
                System.out.println("A recorded month of the old timeline could not be deleted: " + entry + " - " + e);
                all = false;
            }
        }
        return all;
    }

    /** A gzip stream at a chosen deflate level (GZIPOutputStream has no constructor for one). */
    private static final class Gz extends GZIPOutputStream {
        Gz(OutputStream out, int level) throws IOException {
            super(out);
            def.setLevel(level);
        }
    }
}
