package ham.citybuildersim;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Where the game keeps its files, and how it writes them.
 *
 * WHY THIS EXISTS AT ALL
 *
 * The save path used to be a literal - Path.of(userHome, "YourGame", "save.json")
 * - written out FOUR separate times: in DataSave, in HistorySave, in
 * Game.loadGame() and in Game.loadHistory(). Four copies of one fact is three
 * chances to change it in three places and forget the fourth, and the failure
 * mode is the nastiest kind: the game saves happily to one folder and loads an
 * older file from another, so a player loses hours and nothing anywhere reports
 * an error.
 *
 * WHY NOT user.home/YourGame
 *
 * "YourGame" is a tutorial placeholder, and dropping a folder straight into
 * someone's home directory is the kind of thing people notice and resent. More
 * practically, Steam Cloud syncs from a fixed set of known roots - %APPDATA%
 * among them - and a bare folder in the home root is not one of them, so saves
 * kept there could never be synced.
 *
 * So: %APPDATA%\CityBuilderSim on Windows, and the equivalent convention on the
 * other two platforms, because getting this right once is cheaper than
 * discovering it after players have saves worth keeping.
 *
 * THE OLD FOLDER IS NOT DELETED
 *
 * migrateLegacy() COPIES the old files across and leaves the originals exactly
 * where they were. A migration that moves files is a migration that can destroy
 * a save if it half-runs, and the disk cost of leaving a few kilobytes behind is
 * nothing against the cost of being wrong.
 *
 * WRITING
 *
 * write() never writes over a good save. It writes a .tmp beside the target,
 * copies the existing save to .bak, and only then swaps the .tmp into place -
 * atomically where the filesystem supports it. If the disk is full or the
 * process dies mid-write, the worst case is a stray .tmp file and a save that is
 * one autosave old, instead of a truncated file that loads as a corrupt city.
 */
public final class GameFiles {

    public static final String APP_NAME = "CityBuilderSim";

    public static final String SAVE_FILE = "save.json";
    public static final String HISTORY_FILE = "history.json";

    /* --------------------------------- slots ---------------------------------
     *
     * Ten numbered slots and one autosave, each with its own save and its own
     * history. The history has to be per slot: it is every month that city ever
     * lived, so a single shared history file would draw slot 3's graph using
     * slot 7's past.
     *
     * The autosave is slot 0 and is not writable from the save menu, which is
     * the whole point of it - a player cannot accidentally spend their autosave
     * on the city they were about to abandon.
     * ------------------------------------------------------------------------ */

    public static final int SLOT_COUNT = 10;
    public static final int AUTOSAVE_SLOT = 0;
    public static final String SAVES_FOLDER = "saves";

    /** The folder, beside saves/, that holds one folder per recorded city (TR1): a recording's file can never be a slot's. */
    public static final String RECORDINGS_FOLDER = "recordings";

    /** The folder the game used before this class existed. */
    static final String LEGACY_FOLDER = "YourGame";

    private final Path directory;
    private final Path legacyDirectory;
    record LegacyDestination(Path flatSave, Path flatHistory, Path save, Path history, int slot) { }
    private final LegacyDestination legacyDestination;
    private final java.util.concurrent.ConcurrentMap<Path, LoadProtection> loadProtections = new java.util.concurrent.ConcurrentHashMap<>();
    private final ThreadLocal<SavedBackups.Plan> nativeBackups = new ThreadLocal<>();
    private final ThreadLocal<SavedHistory.Coverage> nativeCoverage = new ThreadLocal<>();

    SavedHistory.Coverage coverage() { return nativeCoverage.get(); }
    Result withCoverage(SavedHistory.Coverage proof, java.util.function.Supplier<Result> action) {
        SavedHistory.Coverage previous = nativeCoverage.get();
        nativeCoverage.set(proof);
        try { return action.get(); }
        finally { if (previous == null) nativeCoverage.remove(); else nativeCoverage.set(previous); }
    }

    /** One parsed interpretation per accepted converted source; ordinary repeated autosaves only verify its forced native file. */
    private final java.util.concurrent.ConcurrentMap<SavedHistory.Reference, String> interpretedHistoryHashes = new java.util.concurrent.ConcurrentHashMap<>();
    /** At most this many explicitly rewound recording namespaces retain in-memory tail-trim permission. */
    private static final int RECORDING_TRIMS_KEPT = 32;
    private final java.util.LinkedHashMap<Path, TrimAuthority> recordingTrims = new java.util.LinkedHashMap<>(16, .75f, true) {
        @Override protected boolean removeEldestEntry(java.util.Map.Entry<Path, TrimAuthority> entry) {
            return size() > RECORDING_TRIMS_KEPT;
        }
    };

    private record TrimSource(Path source, Path original, String hash) { }
    private record CapturedHistory(TrimSource source, SavedHistory.Metadata metadata) { }
    private record TrimAuthority(String cityId, String timelineId, String token, int cutoff, int firstWriteMonth, List<TrimSource> originals,
                                 java.util.concurrent.atomic.AtomicBoolean kept) { }

    /** Acquire this before opening a lock channel: closing another channel can release a process's OS lock. */
    private static final ConcurrentMap<Path, ReentrantLock> WRITE_LOCKS = new ConcurrentHashMap<>();

    /** Graph checkpoints alone share this bounded mutex; monthly recording files add no locks or cached entries. */
    private static final ReentrantLock RECORDING_HISTORY_LOCK = new ReentrantLock();

    /** Maximum shared wait for contended JVM and OS locks, in milliseconds; free locks are always tried. */
    static final long WRITE_LOCK_WAIT_MILLIS = 1_000;

    /** An accepted conversion binds each existing source to its exact format and digest. */
    record ConversionOriginal(Path file, int format, String hash) {
        ConversionOriginal {
            java.util.Objects.requireNonNull(file);
            java.util.Objects.requireNonNull(hash);
        }
    }

    private static final class ConversionProtection {
        final List<Path> targets;
        final List<ConversionOriginal> originals;
        final List<Path> missing;
        final List<Path> unavailable;
        boolean kept;
        ConversionProtection(List<Path> targets, List<ConversionOriginal> originals) {
            this(targets, originals, List.of());
        }
        ConversionProtection(List<Path> targets, List<ConversionOriginal> originals, List<Path> unavailable) {
            this.targets = List.copyOf(targets);
            this.originals = List.copyOf(originals);
            this.unavailable = List.copyOf(unavailable);
            this.missing = targets.stream().filter(target -> originals.stream()
                    .noneMatch(original -> SavePaths.same(original.file(), target)) && !unavailable.contains(target)).toList();
        }
    }

    private record LoadProtection(ConversionProtection conversion, HistoryProtection history) { }

    private static final class HistoryProtection {
        final String hash;
        final Path file;
        Path original;
        String originalHash;
        HistoryProtection(String hash, Path file) { this.hash = hash; this.file = file; }
    }

    public GameFiles() {
        this(defaultDirectory(), defaultLegacyDirectory());
    }

    /** For tests, which must never touch the real user's save folder. */
    GameFiles(Path directory, Path legacyDirectory) {
        this(directory, legacyDirectory, 1);
    }

    private GameFiles(Path directory, Path legacyDirectory, int legacySlot) {
        if (legacySlot != 1 && legacySlot != 10) throw new IllegalArgumentException("A scratch migration may use only Slot 10");
        this.directory = SavePaths.currentOutput(directory);
        // Optional roots remain addresses until their read boundary resolves them.
        this.legacyDirectory = legacyDirectory;
        Path flat = legacySlot == 1 ? this.directory : this.directory.resolve(".legacy-import");
        legacyDestination = new LegacyDestination(flat.resolve(SAVE_FILE), flat.resolve(HISTORY_FILE),
                saveFile(legacySlot), historyFile(legacySlot), legacySlot);
        SaveInputs.registerAuthority(this, directory, legacyDirectory);
    }

    LegacyDestination legacyDestination() { return legacyDestination; }
    Path legacySourceDirectory() { return legacyDirectory; }
    GameFiles rebasedForChecks(Path directory, Path legacy) {
        return new GameFiles(directory, legacy, legacyDestination.slot());
    }

    /**
     * A throwaway folder for a harness city.
     *
     * Every harness that builds a Game and runs it a year or more has to use
     * this or an explicit temp path, never `new Game()`: the default
     * constructor points at the player's real %APPDATA% folder, and
     * Game.AUTOSAVE_MONTHS later the fixture city has overwritten their
     * autosave and its .bak. EducationCheck and LabourCheck both did exactly
     * that for a day before anyone noticed, because nothing about a passing
     * harness says whose save it just replaced.
     */
    public static GameFiles scratch(String label) {
        return scratch(label, 1);
    }

    /** The same public import parser and two hops, bound to scratch Slot 10. */
    static GameFiles scratchLegacyImport(String label) { return scratch(label, 10); }

    private static GameFiles scratch(String label, int legacySlot) {
        try {
            Path root = TempDirs.create(label);
            return new GameFiles(root.resolve("data"), root.resolve(legacySlot == 1 ? "no-legacy" : "legacy"), legacySlot);
        } catch (IOException e) {
            throw new IllegalStateException("could not create a scratch save folder", e);
        }
    }

    /* ------------------------------ locations ------------------------------ */

    public Path getDirectory()  { return directory; }

    /** The pre-slot single save. Still read on migration; never written now. */
    public Path legacyFlatSave()    { return directory.resolve(SAVE_FILE); }
    public Path legacyFlatHistory() { return directory.resolve(HISTORY_FILE); }

    public Path savesDirectory() { return directory.resolve(SAVES_FOLDER); }

    /** Where the recordings are (TR1): one folder a recorded city, named by its id (Recording). */
    public Path recordingsDirectory() { return directory.resolve(RECORDINGS_FOLDER); }

    /** Requested label only: no filesystem access, write authority or queue identity. */
    public Path requestedSaveFile(int slot) { return directory.resolve(SAVES_FOLDER).resolve(stem(slot) + ".json"); }

    public Path saveFile(int slot)    { return requestedSaveFile(slot); }
    public Path historyFile(int slot) { return savesDirectory().resolve(stem(slot) + "-history.json"); }

    /**
     * The slot's city map, beside its save (0.7.60, batch J3): slot-NN-map.bin,
     * the districts' counts deflated (CityMap's sidecar). Its stamp is in the
     * save (mapStamp), so a sidecar that is not that save's is never read as
     * if it were; a missing or stale one only means the map is drawn again.
     */
    public Path mapFile(int slot)     { return savesDirectory().resolve(stem(slot) + "-map.bin"); }

    /*
     * THE YEAR BOOK AND THE DECADE BOOK
     *
     * Beside log.txt rather than in saves/, because they are not saves: nothing
     * loads them and nothing is lost if they are deleted. One fixed name each,
     * overwritten every export, so the player always knows where the file is
     * without hunting for the newest of a pile - and the header inside names
     * the run, the month span and the build, so a file that has been carried
     * somewhere else still says what it is.
     */
    public Path yearBookFile()   { return SavePaths.currentOutput(directory.resolve("year-book.txt")); }
    public Path decadeBookFile() { return SavePaths.currentOutput(directory.resolve("decade-book.txt")); }

    /*
     * ...AND THEIR TABLES AS CSV (0.7.16), beside them under the same stem:
     * each book's main table, and its WITHIN table of the [~] columns' worst
     * and best months. The text's rules hold - one fixed name each,
     * overwritten every export, and nothing loads them.
     */
    public Path yearBookCsv()         { return SavePaths.currentOutput(directory.resolve("year-book.csv")); }
    public Path yearBookWithinCsv()   { return SavePaths.currentOutput(directory.resolve("year-book-within.csv")); }
    public Path decadeBookCsv()       { return SavePaths.currentOutput(directory.resolve("decade-book.csv")); }
    public Path decadeBookWithinCsv() { return SavePaths.currentOutput(directory.resolve("decade-book-within.csv")); }

    /**
     * Zero-padded, so the folder sorts the way a person reads it and slot 10
     * does not land between 1 and 2.
     */
    private static String stem(int slot) {
        return (slot == AUTOSAVE_SLOT) ? "autosave" : String.format("slot-%02d", slot);
    }

    public static boolean isValidSlot(int slot) {
        return slot >= AUTOSAVE_SLOT && slot <= SLOT_COUNT;
    }

    /** "Autosave", "Slot 1"... - the label, before anything is known about the city. */
    public static String slotLabel(int slot) {
        return (slot == AUTOSAVE_SLOT) ? "Autosave" : "Slot " + slot;
    }

    public static Path defaultDirectory() {
        return resolveDirectory(
                System.getProperty("os.name"),
                System.getenv("APPDATA"),
                System.getenv("XDG_DATA_HOME"),
                System.getProperty("user.home"));
    }

    public static Path defaultLegacyDirectory() {
        return Path.of(System.getProperty("user.home"), LEGACY_FOLDER);
    }

    /**
     * The convention for each platform, as a pure function of its inputs.
     *
     * Kept free of System.getenv and System.getProperty on purpose: a directory
     * chooser that reads the real environment can only be tested on the machine
     * it happens to be running on, which is exactly the machine where a mistake
     * would not show up.
     */
    static Path resolveDirectory(String osName, String appData,
                                 String xdgDataHome, String userHome) {

        String os = (osName == null) ? "" : osName.toLowerCase(Locale.ROOT);
        String home = notBlank(userHome) ? userHome : ".";

        if (os.contains("win")) {
            // %APPDATA% is Roaming, which is where saves conventionally live and
            // which Steam Cloud can sync. The fallback is only for the odd
            // environment that has the variable stripped.
            return notBlank(appData)
                    ? Path.of(appData, APP_NAME)
                    : Path.of(home, "AppData", "Roaming", APP_NAME);
        }

        if (os.contains("mac") || os.contains("darwin")) {
            return Path.of(home, "Library", "Application Support", APP_NAME);
        }

        // Linux and anything else: the XDG base directory spec.
        return notBlank(xdgDataHome)
                ? Path.of(xdgDataHome, APP_NAME)
                : Path.of(home, ".local", "share", APP_NAME);
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    /* ------------------------------ migration ------------------------------ */

    /**
     * Brings saves over from the old folder. Returns what it copied, so the
     * caller can say so rather than moving a player's game silently.
     *
     * Deliberately refuses to overwrite anything already in the new location: if
     * both exist, the new one is the one the player has been playing, and the
     * old one is a fossil.
     */
    @OptionalReads.Entry
    public List<String> migrateLegacy() {
        var result = OptionalReads.read("legacy save import", directory, () -> migrateLegacyInputs(legacyDestination)).value();
        return result == null ? List.of() : result;
    }

    private List<String> migrateLegacyInputs(LegacyDestination target) throws IOException {

        List<String> copied = new ArrayList<>();

        /*
         * Two hops, oldest first. The production destination remains Slot 1;
         * a scratch binding exercises these same copies into assistant Slot 10.
         *
         * Every step copies and refuses to overwrite. A player who has already
         * used slot 1 keeps what is in it; the old file stays where it is and
         * can be recovered by hand if it ever mattered.
         */

        // 1. user.home/YourGame -> the app folder's flat save (the pre-slot shape)
        if (legacyDirectory != null
                && !OptionalReads.missingDirectory(legacyDirectory)
                && !SavePaths.same(legacyDirectory, directory)) {

            copyIfAbsent(legacyDirectory.resolve(SAVE_FILE), target.flatSave(),
                    SAVE_FILE + " (old folder)", copied);
            copyIfAbsent(legacyDirectory.resolve(HISTORY_FILE), target.flatHistory(),
                    HISTORY_FILE + " (old folder)", copied);
        }

        // 2. the flat save -> slot 1
        copyIfAbsent(target.flatSave(), target.save(), "save into " + slotLabel(target.slot()), copied);
        copyIfAbsent(target.flatHistory(), target.history(), "history into " + slotLabel(target.slot()), copied);

        return copied;
    }

    private void copyIfAbsent(Path from, Path to, String description,
                              List<String> copied) {
        try {
            if (!OptionalReads.absent(from) && SaveInputs.notExists(to)) {
                Files.createDirectories(to.getParent());
                SaveInputs.copy(from, to);
                copied.add(description);
            }
        } catch (IOException e) {
            // Not fatal. A failed migration means the player starts fresh with
            // the old file still intact behind them, which is recoverable;
            // stopping the game over it is not.
            OptionalReads.unavailable("legacy save import", from, e);
        }
    }

    /* ------------------------------- reading ------------------------------- */

    /**
     * Reads just enough of a slot to label it, or null if the slot is empty.
     *
     * Never throws. A corrupt or half-written file in one slot must not stop the
     * menu drawing the other ten - it reads as empty, which is what the player
     * can act on anyway.
     */
    @OptionalReads.Entry
    public SaveHeader readHeader(int slot) {
        return OptionalReads.read("save label", directory, () -> {
            Path file = saveFile(slot);
            return OptionalReads.absent(file) ? null : SaveConversions.readHeader(this, slot);
        }).value();
    }

    /** No file at all. NOT the same as a file that cannot be read - see below. */
    @OptionalReads.Entry
    public boolean slotIsEmpty(int slot) {
        return Boolean.TRUE.equals(OptionalReads.read("save slot", directory, () -> OptionalReads.absent(saveFile(slot))).value());
    }

    /**
     * True when a slot holds a file the game cannot make sense of.
     *
     * This distinction is the whole bug it was written for. readHeader() fails
     * safely on a truncated or corrupt save and returns null, so the menu drew
     * the slot as "Empty" - but slotIsEmpty() asks whether the FILE exists, and
     * it does, so the Load button stayed enabled. The player clicked Load on a
     * slot labelled Empty and the game did nothing whatsoever: no message, no
     * error, no load, because the JsonSyntaxException went to a console that
     * does not exist.
     *
     * Empty and unreadable are different things and the player is entitled to
     * know which one they are looking at.
     */
    public boolean slotIsUnreadable(int slot) {
        return !slotIsEmpty(slot) && readHeader(slot) == null;
    }

    /** Loadable: something is there, and it can be read. */
    public boolean slotIsLoadable(int slot) {
        SaveHeader header = readHeader(slot);
        return header != null && header.isReadableHere();
    }

    /** An immutable original, identified by its source format and bytes, survives every later rolling .bak. */
    static Path conversionOriginal(Path file, int format, byte[] bytes) {
        return conversionOriginal(file, format, byteHash(bytes));
    }

    static String byteHash(byte[] bytes) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static Path conversionOriginal(Path file, int format, String hash) {
        return file.resolveSibling(file.getFileName() + ".format-" + format + "." + hash + ".original");
    }

    /** A restart can rediscover exact converted bytes only in this history's own immutable namespace. */
    private Path retainedConversionOriginal(Path history, String hash) throws IOException {
        Path file = SavePaths.canonical(history);
        String prefix = file.getFileName() + ".format-", suffix = "." + hash + ".original";
        if (!SaveInputs.isDirectory(file.getParent(), LinkOption.NOFOLLOW_LINKS)) return null;
        try (var originals = SaveInputs.newDirectoryStream(file.getParent(), prefix + "*" + suffix)) {
            for (Path original : originals) {
                String name = original.getFileName().toString();
                int format;
                try { format = Integer.parseInt(name.substring(prefix.length(), name.length() - suffix.length())); }
                catch (NumberFormatException malformed) { continue; }
                if (format <= 0 || !SavePaths.same(original, conversionOriginal(file, format, hash))) continue;
                if (!SaveInputs.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) || !hash.equals(fileHash(original)))
                    throw new IOException("The conversion original is damaged: " + original);
                return original;
            }
        }
        return null;
    }

    /** A streaming digest keeps old cities out of byte arrays even when preserving their originals. */
    static String fileHash(Path path) throws IOException {
        try {
            var digest = java.security.MessageDigest.getInstance("SHA-256");
            try (var in = new java.security.DigestInputStream(SaveInputs.newInputStream(path), digest)) {
                in.transferTo(java.io.OutputStream.nullOutputStream());
            }
            return java.util.HexFormat.of().formatHex(digest.digest());
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Preserve precisely the input already parsed, refusing a changed or unreadable source. */
    void preserveConversionOriginal(Path file, int format, String hash) throws IOException {
        underWriteLock(file, () -> {
            preserveFileOriginal(file, conversionOriginal(file, format, hash), hash);
            return null;
        });
    }

    private void preserveFileOriginal(Path file, Path original, String hash) throws IOException {
        if (SaveInputs.exists(original)) {
            if (!hash.equals(fileHash(original))) throw new IOException("The save original is damaged: " + original);
            return;
        }
        Path tmp = Files.createTempFile(SavePaths.canonical(original).getParent(), ".save-original-", ".tmp");
        try {
            SaveInputs.copy(file, tmp, StandardCopyOption.REPLACE_EXISTING);
            if (!hash.equals(SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "private original staging", tmp,
                    () -> fileHash(tmp)))) throw new IOException("The save input changed before preserving " + file);
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            try { Files.move(tmp, original); }
            catch (java.nio.file.FileAlreadyExistsException raced) {
                if (!hash.equals(fileHash(original))) throw raced;
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    /** Replace a slot's protection only after full validation and read-only source verification. */
    void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash) {
        acceptLoadProtection(slot, originals, unreadableHistory, historyHash, List.of());
    }

    void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory,
                              String historyHash, List<Path> unavailableOriginals) {
        Path city = SavePaths.canonical(saveFile(slot));
        Path history = SavePaths.canonical(historyFile(slot));
        ConversionProtection conversion = originals.isEmpty() ? null : new ConversionProtection(
                List.of(city, history, SavePaths.canonical(mapFile(slot))), originals, unavailableOriginals);
        HistoryProtection damaged = unreadableHistory ? new HistoryProtection(historyHash, history) : null;
        LoadProtection accepted = new LoadProtection(conversion, damaged);
        // One map replacement commits both protections together; failed preparation leaves the old one intact.
        if (conversion == null && damaged == null) loadProtections.remove(city);
        else loadProtections.put(city, accepted);
    }

    /** Native optional sidecar locations may be unavailable; the city still opens with a strict future overwrite obligation. */
    void acceptNativeLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory,
                                    String historyHash, List<Path> unavailableOriginals) {
        Path city = requiredCityTarget(slot);
        if (originals.isEmpty() && !unreadableHistory) { loadProtections.remove(city); return; }
        var locations = nativeProtectionLocations(slot, !originals.isEmpty());
        if (!locations.available()) {
            loadProtections.put(city, new LoadProtection(new ConversionProtection(List.of(city), originals, List.of(directory)), null));
            return;
        }
        List<Path> paths = locations.value();
        ConversionProtection conversion = originals.isEmpty() ? null : new ConversionProtection(
                List.of(city, paths.get(0), paths.get(1)), originals, unavailableOriginals);
        HistoryProtection damaged = unreadableHistory ? new HistoryProtection(historyHash, paths.get(0)) : null;
        loadProtections.put(city, new LoadProtection(conversion, damaged));
    }

    private Path requiredCityTarget(int slot) { return saveFile(slot); }

    @OptionalReads.Entry
    private OptionalReads.Outcome<List<Path>> nativeProtectionLocations(int slot, boolean conversion) {
        return OptionalReads.read("saved sidecar locations", directory, () -> conversion
                ? List.of(historyFile(slot), mapFile(slot)) : List.of(historyFile(slot)));
    }

    /** A verified safe history reload supersedes its old digest, retaining any conversion obligation. */
    void clearUnreadableHistory(int slot) {
        loadProtections.computeIfPresent(SavePaths.canonical(saveFile(slot)), (city, previous) ->
                previous.conversion() == null ? null : new LoadProtection(previous.conversion(), null));
    }

    /** Register a successful graph-recovery load without requiring its source folder to be writable. */
    void protectUnreadableHistory(int slot, String hash) {
        Path history = SavePaths.canonical(historyFile(slot));
        loadProtections.compute(SavePaths.canonical(saveFile(slot)), (city, previous) -> {
            HistoryProtection damaged = previous == null ? null : previous.history();
            if (damaged == null || !java.util.Objects.equals(damaged.hash, hash))
                damaged = new HistoryProtection(hash, history);
            return new LoadProtection(previous == null ? null : previous.conversion(), damaged);
        });
    }

    private List<CapturedHistory> captureHistories(Path history, boolean gzip) throws IOException {
        List<CapturedHistory> captured = new ArrayList<>();
        for (Path source : List.of(history, history.resolveSibling(history.getFileName() + ".bak"))) {
            if (!SavePaths.same(source, history)) {
                if (OptionalReads.frozen(history)) continue;
                CapturedHistory backup = captureBackup(history, source, gzip);
                if (backup != null) captured.add(backup);
                continue;
            }
            CapturedHistory current = captureCurrentHistory(history, gzip);
            if (current != null) captured.add(current);
        }
        return List.copyOf(captured);
    }

    @OptionalReads.Entry
    private CapturedHistory captureCurrentHistory(Path history, boolean gzip) throws IOException {
        return OptionalReads.read("current saved history acquisition", history,
                () -> captureHistory(history, history, gzip)).orThrow();
    }

    @OptionalReads.Entry
    private CapturedHistory captureBackup(Path history, Path source, boolean gzip) {
        return OptionalReads.backup(history, () -> captureHistory(history, source, gzip)).value();
    }

    private CapturedHistory captureHistory(Path history, Path source, boolean gzip) throws IOException {
            if (SaveInputs.notExists(source, LinkOption.NOFOLLOW_LINKS)) return null;
            if (!SaveInputs.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Not a history file: " + source);
            String hash = fileHash(source);
            var inspected = OptionalReads.read("saved graph metadata", source, () -> SavedHistory.read(source, true, gzip));
            SavedHistory.Metadata metadata = SavePaths.same(source, history) ? inspected.value() : inspected.orThrow();
            if (metadata != null && !hash.equals(metadata.sourceHash)) throw new IOException("The history input changed while reading " + source);
            Path original = history.resolveSibling(history.getFileName() + ".unreadable-history." + hash + ".original");
            return new CapturedHistory(new TrimSource(source, original, hash), metadata);
    }

    private static TrimAuthority trimAuthority(DataSave city, int cutoff, int firstWriteMonth, List<CapturedHistory> captured) {
        List<TrimSource> originals = new ArrayList<>();
        for (CapturedHistory generation : captured) {
            SavedHistory.Metadata history = generation.metadata();
            if (history != null && history.axis && history.ordered && history.aheadOf(cutoff)
                    && SavedTimeline.same(city.getCityId(), city.getTimelineId(), city.getSavePairToken(),
                            history.cityId, history.timelineId, history.pairToken))
                originals.add(generation.source());
        }
        return originals.isEmpty() ? null : new TrimAuthority(city.getCityId(), city.getTimelineId(), city.getSavePairToken(), cutoff,
                firstWriteMonth, List.copyOf(originals), new java.util.concurrent.atomic.AtomicBoolean());
    }

    private void preserveTrimSources(List<TrimSource> originals) throws IOException {
        for (TrimSource original : originals)
            preserveFileOriginal(original.source(), original.original(), original.hash());
    }

    private static void verifyTrimInputs(List<TrimSource> originals) throws IOException {
        for (TrimSource original : originals) if (!original.hash().equals(fileHash(original.source())))
            throw new IOException("The history input changed before preserving " + original.source());
    }

    private void preserveTrimAuthority(TrimAuthority trim) throws IOException {
        if (!trim.kept().get()) verifyTrimInputs(trim.originals());
        preserveTrimSources(trim.originals());
        if (!trim.kept().get()) {
            verifyTrimInputs(trim.originals());
            trim.kept().set(true);
        }
    }

    /** Explicit rewind keeps both complete graph generations durably before any future month is removed. */
    Result withRecordingRewind(Path folder, int month, DataSave city, java.util.function.Supplier<Result> action,
                               Runnable onTimelineBroken) {
        Path history = SavePaths.canonical(folder.resolve(Recording.HISTORY_FILE));
        Result result = withRecordingHistoryLock(history, () -> {
            try {
                if (city.getMonth() != month) throw new IOException("The recording rewind month does not match its city snapshot.");
                List<CapturedHistory> captured = captureHistories(history, true);
                TrimAuthority trim = trimAuthority(city, month - 1, month, captured);
                // The first checkpoint after every load also comes here; an append displaces no recorded past.
                if (trim == null && !Recording.hasMonthsFrom(folder, month)) return action.get();
                List<TrimSource> originals = captured.stream().map(CapturedHistory::source).toList();
                verifyTrimInputs(originals);
                preserveTrimSources(originals);
                verifyTrimInputs(originals);
                Result written = action.get();
                if (written.ok) {
                    if (trim == null) recordingTrims.remove(history);
                    else { trim.kept().set(true); recordingTrims.put(history, trim); }
                }
                return written;
            } catch (IOException | RuntimeException failure) {
                if (onTimelineBroken != null) onTimelineBroken.run();
                return Result.failed(history, failure);
            }
        });
        if (!result.ok && result.unchanged && onTimelineBroken != null) onTimelineBroken.run();
        return result;
    }

    private boolean permitsFutureTrim(Path target, Path priorFile, SavedHistory.Metadata next,
                                      SavedHistory.Metadata prior) throws IOException {
        return OptionalReads.read("recording trim proof", target,
                () -> permitsFutureTrimInputs(target, priorFile, next, prior)).orThrow();
    }

    private boolean permitsFutureTrimInputs(Path target, Path priorFile, SavedHistory.Metadata next,
                                            SavedHistory.Metadata prior) throws IOException {
        Path history = SavePaths.canonical(target);
        boolean recording = history.getFileName().toString().equals(Recording.HISTORY_FILE);
        TrimAuthority trim = recording ? recordingTrims.get(history) : null;
        Integer nextMonth = next.lastMonth;
        if (nextMonth == null && next.endsAt(Game.FOUNDING_MONTH)) nextMonth = Game.FOUNDING_MONTH;
        if (trim == null || nextMonth == null || nextMonth < trim.firstWriteMonth()
                || !SavedTimeline.same(trim.cityId(), trim.timelineId(), trim.token(), next.cityId, next.timelineId, next.pairToken)
                || !prior.aheadOf(trim.cutoff()) || !next.contains(prior.through(trim.cutoff()))) return false;
        TrimSource original = null;
        for (TrimSource bound : trim.originals()) if (bound.hash().equals(prior.sourceHash)) { original = bound; break; }
        if (original == null || !original.hash().equals(fileHash(priorFile))
                || !SaveInputs.isRegularFile(original.original(), LinkOption.NOFOLLOW_LINKS)
                || !original.hash().equals(fileHash(original.original()))) return false;
        return recording;
    }

    /** Every writer discovers old on-disk targets and completes source obligations before touching a target or invoking its body. */
    private void preserveBeforeWrite(Path file) throws IOException {
        preserveBeforeWrite(file, null);
    }

    private synchronized void preserveBeforeWrite(Path file, DataSave city) throws IOException {
        OptionalReads.read("save replacement inputs", file, () -> { preserveBeforeWriteBoundaryInputs(file, city); return true; }).orThrow();
    }

    private synchronized void preserveBeforeWriteBoundaryInputs(Path file, DataSave city) throws IOException {
        Path target = SavePaths.canonical(file);
        discoverConversionProtection(target);
        int slot = SavePaths.slot(savesDirectory(), target);
        boolean replacesHistory = slot >= 0 && target.getFileName().toString().endsWith("-history.json");
        boolean requiresHistory = replacesHistory || city == null && slot >= 0 && SavePaths.same(target, saveFile(slot));
        var discovery = OptionalReads.read("saved history replacement discovery", target,
                () -> { discoverHistoryProtection(target); return true; });
        if (requiresHistory) discovery.orThrow();
        Path targetLock = writeLockFile(target);
        for (var entry : loadProtections.entrySet()) {
            LoadProtection protection = entry.getValue();
            ConversionProtection conversion = protection.conversion();
            if (conversion != null && conversion.targets.contains(target)) preserveConversionOriginals(conversion);
            HistoryProtection history = protection.history();
            if (history != null && targetLock != null && SavePaths.same(targetLock, writeLockFile(entry.getKey()))) {
                // A converted bundle already keeps these exact bytes; do not make a fourth original.
                if (conversion != null && history.original == null) {
                    for (ConversionOriginal input : conversion.originals) {
                        if (SavePaths.same(input.file(), history.file) && java.util.Objects.equals(input.hash(), history.hash)) {
                            history.original = conversionOriginal(input.file(), input.format(), input.hash());
                            history.originalHash = input.hash();
                            break;
                        }
                    }
                }
                var preservation = OptionalReads.read("saved history preservation", history.file,
                        () -> { preserveUnreadableHistory(history); return true; });
                // Only a typed city snapshot can postpone optional graphs; arbitrary replacements preserve first.
                if (requiresHistory) preservation.orThrow();
            }
        }
    }

    /** The first city replacement carries its native accepted prefix and preserves both displaced branches. */
    Result writeCity(int slot, DataSave city, java.util.function.Consumer<String> stage, Body body) {
        return writeCity(slot, city, stage, body, null);
    }

    Result writeCity(int slot, DataSave city, java.util.function.Consumer<String> stage, Body body,
                     SavedGenerations.Publication publication) {
        Path file = saveFile(slot);
        return withWriteLock(file, () -> {
            try {
                LoadProtection accepted = loadProtections.get(SavePaths.canonical(file));
                if (accepted != null && accepted.conversion() != null && !accepted.conversion().kept)
                    verifyConversionInputs(accepted.conversion());
                if (stage != null) stage.accept("beforeOrigin");
                preserveNeededOrigin(slot, city, city.writeSession().sourceOrigin());
                preserveNeededOrigin(slot, city, city.getHistoryOrigin());
                for (SavedHistory.Reference source : city.interpretedHistorySources()) {
                    var preservation = preserveInterpretedHistory(slot, source);
                    // Save As does not replace an optional earlier source in another namespace.
                    var replaced = OptionalReads.read("interpreted history destination", source.path,
                            () -> SavePaths.same(source.path, historyFile(slot)));
                    if (Boolean.TRUE.equals(replaced.value())) preservation.orThrow();
                }
                if (stage != null) stage.accept("afterOrigin");
                preserveBeforeWrite(file, city);
                OptionalReads.read("displaced saved graphs", historyFile(slot), () -> {
                    preserveDisplacedHistory(historyFile(slot), false, city.getCityId(), city.getTimelineId(), city.getSavePairToken());
                    return true;
                });
                if (stage != null) stage.accept("afterPreserve");
            } catch (IOException | RuntimeException failure) {
                return Result.refused(file, Result.failed(file, failure).error);
            }
            return write(file, body, publication, city);
        });
    }

    private void preserveOrigin(int slot, SavedTimeline.Origin origin) throws IOException {
        preserveOrigin(historyFile(slot), origin);
    }

    private void preserveNeededOrigin(int slot, DataSave city, SavedTimeline.Origin origin) throws IOException {
        if (origin == null) return;
        if (city.getHistoryOriginHashes().containsAll(SavedTimeline.Origin.hashes(origin)) && origin.coveredBy(coverage())) {
            // Keep the accepted digests even when this source and the current descriptor are different objects.
            city.setHistoryOriginHashes(city.getHistoryOriginHashes());
            city.setHistoryWitnesses(city.getHistoryWitnesses());
            if (city.getHistoryOrigin() == origin) {
                // The final owned city keeps the exact proof after its redundant external descriptor is gone.
                city.setHistoryOrigin(null);
            }
            city.writeSession().originCovered(origin);
        } else preserveOrigin(slot, origin);
    }

    /** Native branch proof is installed in each slot or recording namespace before its city lands. */
    void preserveOrigin(Path history, SavedTimeline.Origin origin) throws IOException {
        OptionalReads.read("accepted history origin preservation", history, () -> { preserveOriginInputs(history, origin); return true; }).orThrow();
    }

    private void preserveOriginInputs(Path history, SavedTimeline.Origin origin) throws IOException {
        if (origin == null) return;
        Path original = history.resolveSibling(history.getFileName() + ".history-origin." + origin.snapshotHash + ".original");
        if (SaveInputs.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!origin.snapshotHash.equals(fileHash(original))) throw new IOException("The native history origin is damaged: " + original);
            return;
        }
        Files.createDirectories(SavePaths.canonical(original).getParent());
        Path tmp = Files.createTempFile(SavePaths.canonical(original).getParent(), ".history-origin-", ".tmp");
        try {
            origin.write(tmp);
            if (!origin.snapshotHash.equals(SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "private history origin staging", tmp,
                    () -> fileHash(tmp)))) throw new IOException("The accepted history origin changed before preservation.");
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            try { Files.move(tmp, original); }
            catch (java.nio.file.FileAlreadyExistsException raced) {
                if (!origin.snapshotHash.equals(fileHash(original))) throw raced;
            }
        } finally { Files.deleteIfExists(tmp); }
    }

    /** Refuse a destructive same-branch axis replacement before its city can land. */
    void preflightHistory(int slot, HistorySave history) throws IOException {
        preflightHistoryBoundaryInputs(slot, history);
    }

    void preflightHistoryBoundaryInputs(int slot, HistorySave history) throws IOException {
        SavedHistory.checkReplacement(historyFile(slot), SavedHistory.of(history), false, (prior, next, old) -> false);
        protectPendingHistory(slot, SavedHistory.of(history));
    }

    void protectPendingHistory(int slot, SavedHistory.Metadata next) throws IOException {
        protectPendingHistoryBoundaryInputs(slot, next);
    }

    void protectPendingHistoryBoundaryInputs(int slot, SavedHistory.Metadata next) throws IOException {
        new PendingHistories(directory, saveFile(slot), coverage()).protect(next);
    }

    void preserveBackupHistory(int slot, Path source, String hash) throws IOException {
        Path history = historyFile(slot);
        if (retainedConversionOriginal(history, hash) != null) return;
        preserveFileOriginal(source, history.resolveSibling(history.getFileName() + ".unreadable-history." + hash + ".original"), hash);
    }

    boolean trustedLegacyBackup(int slot, SavedHistory.Metadata city, SavedHistory.Metadata history) {
        LoadProtection accepted = loadProtections.get(SavePaths.canonical(saveFile(slot)));
        if (accepted == null || accepted.conversion() == null || accepted.history() != null
                || city.pairToken != null || history.pairToken != null || city.cityId != null || history.cityId != null) return false;
        List<ConversionOriginal> originals = accepted.conversion().originals;
        return originals.stream().anyMatch(input -> SavePaths.same(input.file(), saveFile(slot)) && input.hash().equals(city.sourceHash))
                && originals.stream().anyMatch(input -> SavePaths.same(input.file(), historyFile(slot)) && input.hash().equals(history.sourceHash));
    }

    Result withNativeBackups(int slot, HistorySave incoming, java.util.function.Supplier<Result> action) {
        try (SavedBackups.Plan plan = new SavedBackups.Plan(this, slot, incoming)) {
            nativeBackups.set(plan);
            try { return action.get(); } finally { nativeBackups.remove(); }
        } catch (IOException | RuntimeException failure) { return Result.failed(requiredCityTarget(slot), failure); }
    }

    Result installNativeHistory(int slot, SavedGenerations.StagedHistory staged) {
        Path history = historyFile(slot);
        return withWriteLock(history, () -> {
            try {
                Path source = new PendingHistories(directory, saveFile(slot), coverage()).path(staged);
                String stagedHash = SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "staged native history", source, () -> fileHash(source));
                if (!staged.hash().equals(stagedHash)) throw new IOException("The staged native history changed before installation.");
                preserveBeforeWrite(history);
                return swapIn(history, source, null, null);
            } catch (IOException | RuntimeException failure) { return Result.failed(history, failure); }
        });
    }

    /** A full converted alternative needs a current-schema immutable interpretation before its raw source can be displaced. */
    private OptionalReads.Outcome<Boolean> preserveInterpretedHistory(int slot, SavedHistory.Reference source) {
        return OptionalReads.read("interpreted history preservation", source.path, () -> {
            preserveInterpretedHistoryInputs(slot, source); return true;
        });
    }

    private void preserveInterpretedHistoryInputs(int slot, SavedHistory.Reference source) throws IOException {
        Path history = historyFile(slot);
        String known = interpretedHistoryHashes.get(source);
        if (known != null) {
            Path prior = history.resolveSibling(history.getFileName() + ".history-origin." + known + ".original");
            if (SaveInputs.exists(prior, LinkOption.NOFOLLOW_LINKS)) {
                if (!known.equals(fileHash(prior))) throw new IOException("The interpreted history original is damaged: " + prior);
                return;
            }
        }
        Files.createDirectories(SavePaths.canonical(history).getParent());
        Path tmp = Files.createTempFile(SavePaths.canonical(history).getParent(), ".history-origin-", ".tmp");
        try {
            try (var out = Files.newBufferedWriter(tmp, java.nio.charset.StandardCharsets.UTF_8)) {
                new com.google.gson.Gson().toJson(source.load(), out);
            }
            String hash = SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "private interpreted history staging", tmp,
                    () -> fileHash(tmp));
            Path original = history.resolveSibling(history.getFileName() + ".history-origin." + hash + ".original");
            if (SaveInputs.exists(original, LinkOption.NOFOLLOW_LINKS)) {
                if (!hash.equals(fileHash(original))) throw new IOException("The interpreted history original is damaged: " + original);
                interpretedHistoryHashes.put(source, hash);
                return;
            }
            try (FileChannel channel = SaveInputs.outputChannel(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            try { Files.move(tmp, original); }
            catch (java.nio.file.FileAlreadyExistsException raced) {
                if (!hash.equals(fileHash(original))) throw raced;
            }
            interpretedHistoryHashes.put(source, hash);
        } finally { Files.deleteIfExists(tmp); }
    }

    private void preserveDisplacedHistory(Path history, boolean gzip, String cityId, String timelineId, String token) throws IOException {
        OptionalReads.read("displaced history preservation", history, () -> {
            preserveDisplacedHistoryInputs(history, gzip, cityId, timelineId, token); return true;
        }).orThrow();
    }

    private void preserveDisplacedHistoryInputs(Path history, boolean gzip, String cityId, String timelineId, String token) throws IOException {
        for (CapturedHistory generation : captureHistories(SavePaths.canonical(history), gzip)) {
            SavedHistory.Metadata prior = generation.metadata();
            if (prior != null && !SavedTimeline.same(cityId, timelineId, token, prior.cityId, prior.timelineId, prior.pairToken)) {
                TrimSource source = generation.source();
                if (coverage() != null && coverage().covers(source.source(), gzip)) continue;
                if (retainedConversionOriginal(history, source.hash()) != null) continue;
                preserveFileOriginal(source.source(), source.original(), source.hash());
            }
        }
    }

    /** Rediscover quarantined native history after a restart or a write through another GameFiles instance. */
    private void discoverHistoryProtection(Path target) throws IOException {
        int slot = SavePaths.slot(savesDirectory(), target);
        if (slot < 0) return;
        {
            Path city = SavePaths.canonical(saveFile(slot));
            Path history = SavePaths.canonical(historyFile(slot));
            if (!SavePaths.same(target, city) && !SavePaths.same(target, history) && !SavePaths.same(target, mapFile(slot))) return;
            LoadProtection previous = loadProtections.get(city);
            // An accepted input still owes its original bytes; rediscovery cannot excuse their replacement.
            if (previous != null && previous.history() != null && previous.history().original == null) return;
            if (previous != null && previous.conversion() != null && !previous.conversion().kept) return;
            if (!SavedHistory.destinationNeedsPreservation(city, history)) return;
            if (coverage() != null && Boolean.TRUE.equals(OptionalReads.read("saved history coverage", history,
                    () -> coverage().covers(history, false)).value())) return;
            String hash = fileHash(history);
            if (previous != null && previous.history() != null) {
                preserveUnreadableHistory(previous.history());
                if (hash.equals(previous.history().hash)) return;
            }
            protectUnreadableHistory(slot, hash);
            return;
        }
    }

    /** A fresh GameFiles must protect an old destination even if this city was loaded or saved elsewhere. */
    private void discoverConversionProtection(Path target) throws IOException {
        int slot = SavePaths.slot(savesDirectory(), target);
        if (slot < 0) return;
        {
            Path city = SavePaths.canonical(saveFile(slot));
            LoadProtection previous = loadProtections.get(city);
            ConversionProtection prior = previous == null ? null : previous.conversion();
            int format = rawSourceFormat(city);
            // An accepted conversion still owes its exact input; rediscovery cannot excuse a changed source.
            if (prior != null && !prior.kept) return;
            if (format <= 0 || format == SaveConversions.currentFormat()) return;
            Path history = SavePaths.canonical(historyFile(slot));
            Path map = SavePaths.canonical(mapFile(slot));
            List<ConversionOriginal> originals = new ArrayList<>();
            originals.add(new ConversionOriginal(city, format, fileHash(city)));
            for (Path sidecar : List.of(history, map))
                if (!SaveInputs.notExists(sidecar)) originals.add(new ConversionOriginal(sidecar, format, fileHash(sidecar)));
            if (rawSourceFormat(city) != format)
                throw new IOException("The save format changed before preserving " + city);
            if (prior != null) {
                if (prior.originals.equals(originals)) return;
                preserveConversionOriginals(prior);
            }
            ConversionProtection conversion = new ConversionProtection(List.of(city, history, map), originals);
            loadProtections.put(city, new LoadProtection(conversion, previous == null ? null : previous.history()));
            return;
        }
    }

    /** Read only the raw source format, stopping as soon as it is found; a malformed slot may still be explicitly replaced. */
    private static int rawSourceFormat(Path city) throws IOException {
        if (SaveInputs.notExists(city)) return 0;
        try (var input = SaveInputs.newBufferedReader(city);
                var json = new com.google.gson.stream.JsonReader(input)) {
            json.beginObject();
            while (json.hasNext()) {
                if (json.nextName().equals("saveFormat")) return json.nextInt();
                json.skipValue();
            }
            return 0;
        } catch (com.google.gson.stream.MalformedJsonException | java.io.EOFException
                | IllegalStateException | NumberFormatException malformed) {
            return 0;
        }
    }

    private void preserveConversionOriginals(ConversionProtection protection) throws IOException {
        synchronized (protection) {
            if (!protection.kept) {
                verifyConversionInputs(protection);
                for (ConversionOriginal input : protection.originals)
                    preserveConversionOriginal(input.file(), input.format(), input.hash());
                protection.kept = true;
            } else {
                // Live files now contain new saves; verify only the enduring originals on later writes.
                for (ConversionOriginal input : protection.originals) {
                    Path original = conversionOriginal(input.file(), input.format(), input.hash());
                    if (!input.hash().equals(fileHash(original)))
                        throw new IOException("The save original is damaged: " + original);
                }
            }
        }
    }

    /** An accepted bundle must still be exact before even its first native origin is materialized. */
    private void verifyConversionInputs(ConversionProtection protection) throws IOException {
        OptionalReads.read("accepted conversion inputs", directory, () -> {
            verifyConversionInputsBoundaryInputs(protection); return true;
        }).orThrow();
    }

    private void verifyConversionInputsBoundaryInputs(ConversionProtection protection) throws IOException {
        if (!protection.unavailable.isEmpty())
            throw new IOException("The source original could not be read when this city was loaded: " + protection.unavailable.get(0));
        for (Path missing : protection.missing)
            if (!SaveInputs.notExists(missing, LinkOption.NOFOLLOW_LINKS))
                throw new IOException("The save input changed before preserving " + missing);
        for (ConversionOriginal input : protection.originals)
            if (!input.hash().equals(fileHash(input.file())))
                throw new IOException("The save input changed before preserving " + input.file());
    }

    /** Graph recovery must keep its damaged input before any city or history overwrite. */
    private void preserveUnreadableHistory(HistoryProtection protection) throws IOException {
        synchronized (protection) {
            if (protection.original != null) {
                if (!protection.originalHash.equals(fileHash(protection.original)))
                    throw new IOException("The unreadable history original is damaged: " + protection.original);
                return;
            }
            Path file = protection.file;
            String hash = protection.hash == null ? fileHash(file) : protection.hash;
            if (!hash.equals(fileHash(file)))
                throw new IOException("The history input changed before preserving " + file);
            Path original = retainedConversionOriginal(file, hash);
            if (original == null) {
                original = file.resolveSibling(file.getFileName() + ".unreadable-history." + hash + ".original");
                preserveFileOriginal(file, original, hash);
            }
            protection.originalHash = hash;
            protection.original = original;
        }
    }

    /* ------------------------------- writing ------------------------------- */

    /**
     * What a write attempt did. Returned rather than thrown, because every
     * caller here has to tell the player something either way, and an exception
     * that gets caught and turned into a println is just a Result with extra
     * steps.
     */
    public static final class Result {

        public final boolean ok;
        public final Path file;
        public final String error;

        /**
         * Why the history beside this save could not be written (UP6, LB3-S), or null when it was or none was written. WHY: the
         * save and its history are two files, and a slot could hold a new save beside an old history while the game said "Saved".
         */
        public final String historyError;

        /** This attempt was refused before its write action began; it changed no save files. */
        public final boolean unchanged;
        final List<OptionalReads.Issue> optionalIssues;

        private Result(boolean ok, Path file, String error, String historyError) {
            this(ok, file, error, historyError, false);
        }

        private Result(boolean ok, Path file, String error, String historyError, boolean unchanged) {
            this(ok, file, error, historyError, unchanged, List.of());
        }

        private Result(boolean ok, Path file, String error, String historyError, boolean unchanged, List<OptionalReads.Issue> issues) {
            this.ok = ok;
            this.file = file;
            this.error = error;
            this.historyError = historyError;
            this.unchanged = unchanged;
            this.optionalIssues = List.copyOf(issues);
        }

        Result withOptionalIssues(List<OptionalReads.Issue> issues) {
            return new Result(ok, file, error, historyError, unchanged, OptionalReads.merge(optionalIssues, issues));
        }

        static Result succeeded(Path file) { return new Result(true, file, null, null); }

        /** For a failure that is not an exception - see DataSave.saveGame(). */
        static Result failed(Path file, String reason) {
            return new Result(false, file, reason, null);
        }

        static Result refused(Path file, String reason) { return new Result(false, file, reason, null, true); }

        static Result failed(Path file, Throwable cause) {
            String detail = (cause.getMessage() == null)
                    ? cause.getClass().getSimpleName()
                    : cause.getMessage();
            return new Result(false, file, detail, null);
        }

        /** This save's result with its history's beside it (UP6); an attempted history can change the bundle. */
        Result withHistory(Result history) {
            if (history == null) return this;
            if (history.ok && !unchanged) return withOptionalIssues(history.optionalIssues);
            return new Result(ok, file, error, history.ok ? historyError : history.error, false,
                    OptionalReads.merge(optionalIssues, history.optionalIssues));
        }

        /** The save landed, and so did its history (or none was written). */
        public boolean whole() {
            return ok && historyError == null;
        }

        /** One line, fit to show a player. */
        public String message() {
            if (!ok) return "Could not save to " + file + " - " + error;
            if (historyError == null) return "Saved to " + file;
            return "Saved to " + file + ", but its history could not be written: " + historyError;
        }

        /** The player's headline on the Save page (UP6): the screen reads it, never builds it. */
        public String outcome() {
            if (!ok) return "Save failed.";
            if (historyError == null) return "Saved.";
            return "Saved, but its history could not be written: " + historyError;
        }
    }

    /** A numbered slot's three files and direct history backup writes share its one persistent lock. */
    private Path writeLockFile(Path file) {
        int slot = SavePaths.slot(savesDirectory(), file);
        if (slot < 0) return null;
        Path address = savesDirectory().resolve(stem(slot) + ".write.lock");
        try { return SaveInputs.address(address, () -> SavePaths.canonical(address)); }
        catch (IOException failure) { throw new java.io.UncheckedIOException(failure); }
    }

    @FunctionalInterface
    private interface LockedAction<T> {
        T run() throws IOException;
    }

    /** The JVM mutex precedes the channel and keeps nested writes on the outer OS lock. */
    private <T> T underWriteLock(Path file, LockedAction<T> action) throws IOException {
        Path lockFile = writeLockFile(file);
        if (lockFile == null) {
            Files.createDirectories(SavePaths.canonical(file).getParent());
            return action.run();
        }
        SavePaths.within(savesDirectory(), lockFile);
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(WRITE_LOCK_WAIT_MILLIS);
        String lockName = lockFile.getFileName().toString();
        int slot = lockName.startsWith("slot-") ? Integer.parseInt(lockName.substring(5, 7)) : AUTOSAVE_SLOT;
        String busy = slotLabel(slot) + " is busy; try again";
        ReentrantLock mutex = WRITE_LOCKS.computeIfAbsent(lockFile, ignored -> new ReentrantLock());
        try {
            if (!mutex.tryLock()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0 || !mutex.tryLock(remaining, TimeUnit.NANOSECONDS)) throw new IOException(busy);
            }
            try {
                if (mutex.getHoldCount() > 1) return action.run();
                Files.createDirectories(lockFile.getParent());
                try (FileChannel channel = SaveInputs.outputChannel(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                    do {
                        java.nio.channels.FileLock held;
                        try { held = channel.tryLock(); }
                        catch (OverlappingFileLockException overlap) { throw new IOException(busy, overlap); }
                        if (held != null) {
                            try (held) { return action.run(); }
                        }
                        long remaining = deadline - System.nanoTime();
                        if (remaining <= 0) throw new IOException(busy);
                        TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(10)));
                    } while (deadline - System.nanoTime() > 0);
                    throw new IOException(busy);
                }
            } finally {
                mutex.unlock();
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting to write " + file, interrupted);
        }
    }

    /** A whole save job holds this boundary through its city, map and history writes. */
    Result withWriteLock(Path file, java.util.function.Supplier<Result> action) {
        return OptionalReads.reporting(() -> {
            try { return SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "current save output", file, () -> writeLocked(file, action)); }
            catch (IOException failure) { return Result.refused(file, failure.getMessage()); }
        });
    }

    private Result writeLocked(Path file, java.util.function.Supplier<Result> action) {
        boolean[] started = { false };
        try {
            if (writeLockFile(file) != null) SavePaths.within(savesDirectory(), file);
            return underWriteLock(file, () -> {
                Path lockFile = writeLockFile(file);
                if (lockFile != null) {
                    String name = lockFile.getFileName().toString();
                    int slot = name.startsWith("slot-") ? Integer.parseInt(name.substring(5, 7)) : AUTOSAVE_SLOT;
                    SavedBackups.recover(this, slot);
                }
                started[0] = true;
                return action.get();
            });
        } catch (IOException | RuntimeException e) {
            Result failure = Result.failed(file, e);
            return new Result(false, file, failure.error, null, !started[0]);
        }
    }

    @FunctionalInterface
    private interface TemporaryBody {
        void writeTo(Path tmp) throws IOException;
    }

    /** Discovery, preservation, the temporary body and the final backup/swap all share the same lock. */
    private Result writeTemporary(Path file, TemporaryBody body) {
        String name = file.getFileName().toString();
        if (name.equals(Recording.HISTORY_FILE) || name.equals(Recording.HISTORY_FILE + ".bak")) {
            return withRecordingHistoryLock(file, () -> writeTemporaryLocked(file, body));
        }
        return writeTemporaryLocked(file, body);
    }

    private Result withRecordingHistoryLock(Path file, java.util.function.Supplier<Result> action) {
        boolean acquired = RECORDING_HISTORY_LOCK.tryLock();
        try {
            if (!acquired) acquired = RECORDING_HISTORY_LOCK.tryLock(WRITE_LOCK_WAIT_MILLIS, TimeUnit.MILLISECONDS);
            if (!acquired) return new Result(false, file, "Another recording history write is still in progress.", null, true);
            return action.get();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return new Result(false, file, "The recording history write was interrupted before it started.", null, true);
        } finally {
            if (acquired) RECORDING_HISTORY_LOCK.unlock();
        }
    }

    private Result writeTemporaryLocked(Path file, TemporaryBody body) {
        return writeTemporaryLocked(file, body, null, null);
    }

    private Result writeTemporaryLocked(Path file, TemporaryBody body, SavedGenerations.Publication publication, String cityHash) {
        return writeTemporaryLocked(file, body, publication, cityHash, null);
    }

    private Result writeTemporaryLocked(Path file, TemporaryBody body, SavedGenerations.Publication publication, String cityHash, DataSave city) {
        final Path target;
        try { target = SavePaths.currentOutput(file); }
        catch (RuntimeException failure) { return Result.refused(file, failure.getMessage()); }
        return withWriteLock(target, () -> {
            try { preserveBeforeWrite(target, city); }
            catch (IOException | RuntimeException e) { return Result.refused(target, Result.failed(target, e).error); }
            Path tmp = SavePaths.canonical(target.resolveSibling(target.getFileName() + ".tmp"));
            try {
                body.writeTo(tmp);
                return swapIn(target, tmp, publication, cityHash);
            } catch (IOException | RuntimeException e) {
                deleteQuietly(tmp);
                return Result.failed(target, e);
            }
        });
    }

    public Result write(Path file, String contents) {
        return write(file, contents.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** The same, for bytes (0.7.60: the city map's sidecar): the .tmp, the .bak, then the swap. */
    public Result write(Path file, byte[] contents) {
        return writeTemporary(file, tmp -> Files.write(tmp, contents));
    }

    Result write(Path file, byte[] contents, SavedGenerations.Publication publication, String cityHash) {
        return writeTemporaryLocked(file, tmp -> Files.write(tmp, contents), publication, cityHash);
    }

    /** Copies an optional binary sidecar through the same temporary file and backup boundary, without a byte-array snapshot. */
    public Result copy(Path file, Path source) {
        return writeTemporary(file, tmp -> OptionalReads.read("optional sidecar copy", source, () -> SaveInputs.copy(source, tmp, StandardCopyOption.REPLACE_EXISTING)).orThrow());
    }

    /** What a streamed write puts in the file, written to {@code out} (which the caller closes). */
    @FunctionalInterface
    public interface Body {
        void writeTo(java.io.Writer out) throws IOException;
    }

    /**
     * The same, streamed (UP1, 2026-10-22): the body writes straight into the
     * .tmp through a buffered UTF-8 writer instead of being built whole as a
     * String first - a 13 MB history was a String of 13 MB on the FX thread,
     * and a copy of it as bytes. The .tmp is closed before anything else
     * happens; then the rule is the byte version's: the .bak, then the swap.
     * A body that throws an IOException or any RuntimeException leaves no
     * .tmp and the old file untouched (an Error is not caught).
     */
    public Result write(Path file, Body body) {
        return write(file, body, null, null);
    }

    private Result write(Path file, Body body, SavedGenerations.Publication publication, DataSave city) {
        TemporaryBody temporary = tmp -> {
            try (java.io.Writer out = new java.io.BufferedWriter(new java.io.OutputStreamWriter(
                    Files.newOutputStream(tmp), java.nio.charset.StandardCharsets.UTF_8))) {
                body.writeTo(out);
            }
        };
        return city != null ? writeTemporaryLocked(file, temporary, publication, null, city)
                : publication == null ? writeTemporary(file, temporary) : writeTemporaryLocked(file, temporary, publication, null);
    }

    /** Times a swap is tried again when Windows refuses it because another handle has the file open: a reader, an antivirus scan, the indexer (LB3's gate review). */
    static final int SWAP_RETRIES = 10;

    /** The wait before each of those tries, in milliseconds: the ten cover half a second, long enough for a reader or a scan to let go, short enough that a write that cannot land says so. */
    static final long SWAP_RETRY_MS = 50;

    /** Swaps refused at first that landed on a later try, since the program started; each is in the log too (SaveSlotCheck 7d counts them). */
    private static final java.util.concurrent.atomic.AtomicInteger WAITED = new java.util.concurrent.atomic.AtomicInteger();

    /** How many swaps had to wait for a file another handle held open, and landed. */
    static int swapsThatWaited() {
        return WAITED.get();
    }

    /**
     * A test seam in the swap's retry (SS2): called on the swap's own thread after each refused try that will be
     * tried again, with the number of tries made so far, before the wait. SaveSlotCheck 7d lets go of the file it
     * holds from here, on the try it names, so the release is tied to the swap's own count and not to a clock
     * (WHY: 7d's reader thread let go after 100 ms of the wall clock, and under load the thread and the swap's
     * ten tries slipped against each other; it went red at RT1's gate). Null outside the check.
     */
    static volatile java.util.function.IntConsumer onSwapRefused;

    /**
     * The tail both writes share: the existing file copied to .bak, then the
     * finished .tmp moved over it. The rule is stated once, here.
     *
     * A MOVE OVER AN OPEN FILE (LB3, 2026-10-31). Windows refuses to replace a
     * file another handle has open, and says so as AccessDeniedException (or a
     * plain FileSystemException for a sharing violation). The Rankings board's
     * read of a slot, an antivirus scan and the search indexer each hold one for
     * a moment, and a refused history swap left the slot with the new save beside
     * the old history. So the move is tried again SWAP_RETRIES times,
     * SWAP_RETRY_MS apart, and only then reported (SaveSlotCheck 7d).
     */
    private Result swapIn(Path file, Path tmp, SavedGenerations.Publication publication, String cityHash) throws IOException {
        try {
            String name = file.getFileName().toString();
            String base = name.endsWith(".bak") ? name.substring(0, name.length() - 4) : name;
            Path target = SavePaths.canonical(file.resolveSibling(base));
            boolean history = base.equals(Recording.HISTORY_FILE);
            if (!history && base.endsWith("-history.json"))
                history = SavePaths.slot(savesDirectory(), target) >= 0;
            boolean rotate = !history || SavedHistory.checkReplacement(file, tmp, base.equals(Recording.HISTORY_FILE),
                    (prior, next, old) -> permitsFutureTrim(file, prior, next, old));
            if (history) {
                SavedHistory.Metadata next = SaveInputs.required(SaveInputs.Role.REQUIRED_CURRENT_OUTPUT, "staged history metadata", tmp,
                        () -> SavedHistory.read(tmp, true, base.equals(Recording.HISTORY_FILE)));
                if (next != null && next.axis && next.ordered)
                    preserveDisplacedHistory(file, base.equals(Recording.HISTORY_FILE), next.cityId, next.timelineId, next.pairToken);
            }
            SavedBackups.Plan bundle = nativeBackups.get();
            if (bundle != null && bundle.handles(file)) {
                bundle.install();
                rotate = false;
            }
            if (OptionalReads.frozen(file)) rotate = false;
            if (rotate && SaveInputs.exists(file)) {
                SaveInputs.copy(file, file.resolveSibling(file.getFileName() + ".bak"),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            if (publication != null) publication.prepare(file, tmp, cityHash);
        } catch (IOException | RuntimeException failure) {
            SaveConversions.rethrowResourceFailure(failure);
            deleteQuietly(tmp);
            return Result.refused(file, Result.failed(file, failure).error);
        }

        for (int tried = 0; ; tried++) {
            try {
                moveOver(tmp, file);
            } catch (FileSystemException e) {
                // A missing .tmp, or any other failure that waiting cannot mend, is reported at once.
                boolean held = e instanceof AccessDeniedException || e.getClass() == FileSystemException.class;
                if (!held || tried >= SWAP_RETRIES) throw e;
                java.util.function.IntConsumer seam = onSwapRefused;
                if (seam != null) seam.accept(tried + 1);
                try {
                    Thread.sleep(SWAP_RETRY_MS);
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                    throw e;
                }
                continue;
            }
            if (publication != null) { publication.swapped(); publication.committed(); }
            if (tried > 0) {
                WAITED.incrementAndGet();
                System.out.println("Wrote " + file.getFileName() + " on its try " + (tried + 1)
                        + ": another program had it open, and let go.");
            }
            return Result.succeeded(file);
        }
    }

    /** The finished .tmp moved over the file, atomically where the filesystem can. */
    static void moveOver(Path tmp, Path file) throws IOException {
        try {
            Files.move(tmp, file,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            // Some filesystems (and moves across devices) cannot do it
            // atomically. A plain replace is still better than writing the
            // target directly, because the content is already known good.
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // A leftover .tmp is untidy, not harmful. Nothing reads it.
        }
    }
}
