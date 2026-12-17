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
            file = SavePaths.canonical(file);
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
                    .noneMatch(original -> original.file().equals(target)) && !unavailable.contains(target)).toList();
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
        this.directory = SavePaths.canonical(directory);
        this.legacyDirectory = SavePaths.canonical(legacyDirectory);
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
        try {
            Path root = TempDirs.create(label);
            return new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        } catch (IOException e) {
            throw new IllegalStateException("could not create a scratch save folder", e);
        }
    }

    /* ------------------------------ locations ------------------------------ */

    public Path getDirectory()  { return directory; }

    /** The pre-slot single save. Still read on migration; never written now. */
    public Path legacyFlatSave()    { return SavePaths.canonical(directory.resolve(SAVE_FILE)); }
    public Path legacyFlatHistory() { return SavePaths.canonical(directory.resolve(HISTORY_FILE)); }

    public Path savesDirectory() { return SavePaths.canonical(directory.resolve(SAVES_FOLDER)); }

    /** Where the recordings are (TR1): one folder a recorded city, named by its id (Recording). */
    public Path recordingsDirectory() { return SavePaths.canonical(directory.resolve(RECORDINGS_FOLDER)); }

    /** Requested label only: no filesystem access, write authority or queue identity. */
    public Path requestedSaveFile(int slot) { return directory.resolve(SAVES_FOLDER).resolve(stem(slot) + ".json"); }

    public Path saveFile(int slot)    { return SavePaths.canonical(requestedSaveFile(slot)); }

    /** A disposable preview beside the save. Use the directory's entry itself, never follow a preview link on replacement. */
    public Path nightFile(int slot) { return directory.resolve(SAVES_FOLDER).resolve(stem(slot) + ".json.night"); }

    // A Windows reader of the city by its live name can prevent the writer replacing it.
    // Open a temporary hard link instead. An open handle on that name leaves the native
    // name free to move. Check that the link still refers to the current city after reading.
    // A filesystem without hard links there can omit the optional picture.
    private static boolean samePair(Path file, String token) throws IOException {
        if (token == null || token.isBlank() || !Files.isRegularFile(file)) return false;
        if (java.io.File.separatorChar != '\\') {
            // A Unix reader can keep reading the old inode across a replacement.
            Object key = Files.readAttributes(file, java.nio.file.attribute.BasicFileAttributes.class).fileKey();
            if (key != null) return readPair(file, token)
                    && key.equals(Files.readAttributes(file, java.nio.file.attribute.BasicFileAttributes.class).fileKey());
        }
        Path alias = file.resolveSibling(".night-" + java.util.UUID.randomUUID() + ".tmp");
        Files.createLink(alias, file);
        try {
            return readPair(alias, token) && Files.isSameFile(alias, file);
        } finally {
            deleteQuietly(alias);
        }
    }

    private static boolean readPair(Path file, String token) throws IOException {
        try (var in = new com.google.gson.stream.JsonReader(Files.newBufferedReader(file))) {
            in.beginObject();
            while (in.hasNext()) {
                if ("savePairToken".equals(in.nextName())) return token.equals(in.nextString());
                in.skipValue();
            }
            return false;
        }
    }

    /** A pin can have been drawn before this slot was deleted or replaced. */
    @OptionalReads.Entry
    public boolean currentPicture(int slot, String token) {
        return Boolean.TRUE.equals(OptionalReads.read("night picture identity", directory,
                () -> samePair(SavePaths.within(directory, saveFile(slot)), token)).value());
    }

    /** A disposable picture never takes the slot's timed JVM or OS write lock. */
    @OptionalReads.Entry
    public void publishPicture(int slot, String token, byte[] picture) {
        OptionalReads.read("night picture destination", directory, () -> {
            installPicture(slot, token, picture);
            return null;
        });
    }

    // Only publishers take this lock. A slow picture can delay another picture, never the
    // save. Keep the OS lock separate too, so a late publisher cannot remove a newer PNG.
    private static final ReentrantLock PICTURE_PUBLICATION = new ReentrantLock();

    private void installPicture(int slot, String token, byte[] picture) throws IOException {
        Path target = nightFile(slot), city = SavePaths.within(directory, saveFile(slot));
        Path part = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
        try {
            Files.write(part, picture);
            PICTURE_PUBLICATION.lockInterruptibly();
            try (FileChannel channel = FileChannel.open(target.resolveSibling(".night.lock"),
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
                 var ignored = channel.lock()) {
                if (!samePair(city, token) || Thread.currentThread().isInterrupted()) return;
                Files.move(part, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                // The slot can change even during the move. The pin also verifies it on every open.
                if (!currentPicture(slot, token)) deleteQuietly(target);
            } finally {
                PICTURE_PUBLICATION.unlock();
            }
        } catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
        } finally {
            deleteQuietly(part);
        }
    }

    /** Called after releasing the save locks and before releasing the new picture. Never waits for a publisher. */
    void retirePicture(int slot) {
        try { deleteQuietly(nightFile(slot)); }
        catch (RuntimeException ignored) { /* The reader also checks the pair token. */ }
    }

    public Path historyFile(int slot) { return SavePaths.canonical(savesDirectory().resolve(stem(slot) + "-history.json")); }

    /**
     * The slot's city map, beside its save (0.7.60, batch J3): slot-NN-map.bin,
     * the districts' counts deflated (CityMap's sidecar). Its stamp is in the
     * save (mapStamp), so a sidecar that is not that save's is never read as
     * if it were; a missing or stale one only means the map is drawn again.
     */
    public Path mapFile(int slot)     { return SavePaths.canonical(savesDirectory().resolve(stem(slot) + "-map.bin")); }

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
    public Path yearBookFile()   { return SavePaths.canonical(directory.resolve("year-book.txt")); }
    public Path decadeBookFile() { return SavePaths.canonical(directory.resolve("decade-book.txt")); }

    /*
     * ...AND THEIR TABLES AS CSV (0.7.16), beside them under the same stem:
     * each book's main table, and its WITHIN table of the [~] columns' worst
     * and best months. The text's rules hold - one fixed name each,
     * overwritten every export, and nothing loads them.
     */
    public Path yearBookCsv()         { return SavePaths.canonical(directory.resolve("year-book.csv")); }
    public Path yearBookWithinCsv()   { return SavePaths.canonical(directory.resolve("year-book-within.csv")); }
    public Path decadeBookCsv()       { return SavePaths.canonical(directory.resolve("decade-book.csv")); }
    public Path decadeBookWithinCsv() { return SavePaths.canonical(directory.resolve("decade-book-within.csv")); }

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
        var result = OptionalReads.read("legacy save import", directory, this::migrateLegacyInputs).value();
        return result == null ? List.of() : result;
    }

    private List<String> migrateLegacyInputs() throws IOException {

        List<String> copied = new ArrayList<>();

        /*
         * Two hops, oldest first, and both land in slot 1 because that is the
         * only place a single save can sensibly go.
         *
         * Every step copies and refuses to overwrite. A player who has already
         * used slot 1 keeps what is in it; the old file stays where it is and
         * can be recovered by hand if it ever mattered.
         */

        // 1. user.home/YourGame -> the app folder's flat save (the pre-slot shape)
        if (legacyDirectory != null
                && !OptionalReads.missingDirectory(legacyDirectory)
                && !legacyDirectory.equals(directory)) {

            copyIfAbsent(legacyDirectory.resolve(SAVE_FILE), legacyFlatSave(),
                    SAVE_FILE + " (old folder)", copied);
            copyIfAbsent(legacyDirectory.resolve(HISTORY_FILE), legacyFlatHistory(),
                    HISTORY_FILE + " (old folder)", copied);
        }

        // 2. the flat save -> slot 1
        copyIfAbsent(legacyFlatSave(), saveFile(1), "save into Slot 1", copied);
        copyIfAbsent(legacyFlatHistory(), historyFile(1), "history into Slot 1", copied);

        return copied;
    }

    private void copyIfAbsent(Path from, Path to, String description,
                              List<String> copied) {
        try {
            if (!OptionalReads.absent(from) && Files.notExists(to)) {
                Files.createDirectories(to.getParent());
                Files.copy(from, to);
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

    /*
     * ONE AUTOSAVE FOR EVERY CITY (SVS1, 2026-12-16; DS-SAVE finding 7). There is one autosave slot, and the next city's
     * autosaves take it: the first moves the last city to the backup, the second moves it out of the backup too. A player who
     * kept a city only in the autosave and started a new one - from the menu at a cold start, or from inside a city - lost it
     * after two autosaves (SaveSafetyCheck 7 on 0.9.345: city A's month 5 in neither file). The window asks before another
     * city takes the slot whenever this reads a city (UserInterface, THE AUTOSAVE'S CITY), and keeping it is a numbered
     * save through the ordinary write (Game.keepAutosaveIn). An autosave from a newer build is not offered: this build cannot
     * open it, and SAVE1 keeps its exact bytes as an original before any write over it (discoverConversionProtection).
     */

    /**
     * What the window is told before another city's autosaves take slot 0: the autosave's city when the autosave is its only
     * copy, or why slot 0 could not be read (REV-SVS1 #3: a file held by a sync program for a moment read as "nothing to keep",
     * and the window let the next city's autosaves take it). At most one of the two is set.
     * {@code generation} is which write slot 0 held as it was read (generationOf), null when there was none: the generation the
     * next city's autosaves may replace (REV-SVS1 round 2 #1, Game.autosaveToKeep), whatever slot 0 holds by the time it begins.
     */
    public record AutosaveToKeep(SaveHeader onlyCopy, String unreadable, String generation) {
        /** Nothing to ask: no file, one from a newer build's format (SAVE1 keeps its bytes), or a city a numbered slot holds whole. */
        public boolean nothingToKeep() { return onlyCopy == null && unreadable == null; }
    }

    /** What the window is told when slot 0 holds a file this game could not read just now (REV-SVS1 #3). */
    public static final String AUTOSAVE_UNREADABLE = "The autosave could not be read just now, so the game cannot tell whether it holds a city no slot has.";

    /**
     * The autosave's city when the autosave is its only copy: slot 0 holds a city this build can open, and no numbered slot
     * holds it whole (keepsWhole). Nothing to keep when there is nothing there, a file from another build's format, or a city a
     * numbered slot keeps; a file that is there and cannot be read is said so, never taken for nothing.
     */
    public AutosaveToKeep autosaveOnlyCopy() {
        SaveHeader autosave = readHeader(AUTOSAVE_SLOT);
        if (autosave == null) return slotIsEmpty(AUTOSAVE_SLOT) ? new AutosaveToKeep(null, null, null)
                : new AutosaveToKeep(null, AUTOSAVE_UNREADABLE, generationOf(AUTOSAVE_SLOT, null));
        String generation = generationOf(AUTOSAVE_SLOT, autosave);
        if (!autosave.isReadableHere()) return new AutosaveToKeep(null, null, generation);
        for (int slot = 1; slot <= SLOT_COUNT; slot++)
            if (keepsWhole(slot, autosave)) return new AutosaveToKeep(null, null, generation);
        return new AutosaveToKeep(autosave, null, generation);
    }

    /**
     * Which write a slot's file is, as the autosave's guard tells writes apart (REV-SVS1 round 2): its token, read from {@code header};
     * for a file with no token, or one not read (header null: damaged, or held by another program), its size and last-modified
     * time. Null when there is no file or nothing of it can be read.
     */
    @OptionalReads.Entry
    public String generationOf(int slot, SaveHeader header) {
        if (header != null && header.getSavePairToken() != null) return header.getSavePairToken();
        return OptionalReads.read("save generation", directory, () -> {
            Path file = saveFile(slot);
            return OptionalReads.absent(file) ? null : "file of " + Files.size(file) + " bytes, modified " + Files.getLastModifiedTime(file);
        }).value();
    }

    /*
     * A COPY IS PROVED, NOT GUESSED (REV-SVS1 #2, 2026-12-16). The city's identity and its month were taken for a copy: a tax
     * moved while paused after a numbered save, a later month of another branch and a slot that could not be loaded all
     * "kept" the autosave, the window did not ask, and the next city's two autosaves erased the only copy (SaveSafetyCheck REV
     * 2). A numbered slot keeps the autosave only when its city file and its history are the autosave's, key for key, apart
     * from what every write stamps afresh. The history is compared too: a numbered save whose history did not land (Job.write
     * carries it as historyError and keeps the city) holds the city beside an older history, so the city file alone does not
     * prove the graphs are kept. The map's sidecar is not compared: the city's mapStamp, which is, is its proof. Read streaming,
     * nothing added to a save.
     */

    /** The top-level keys every write stamps afresh into a city file or its history (SaveWriter.Job, Game.fillSave, SavedTimeline): the write's token, when and by which build, the slot's name, the timeline stamps. */
    static final java.util.Set<String> WRITE_STAMPS = java.util.Set.of(
            "savePairToken", "savedAt", "gameVersion", "slotName", "timelineId", "timelineAncestors", "historyOrigin");

    /** Whether numbered slot {@code slot} holds the autosave's city whole: the same city, loadable here, its city and history the autosave's apart from WRITE_STAMPS. Unsure is no. */
    @OptionalReads.Entry
    boolean keepsWhole(int slot, SaveHeader autosave) {
        SaveHeader kept = readHeader(slot);
        if (kept == null || !kept.isReadableHere() || !autosave.sameCityAs(kept) || kept.getMonth() != autosave.getMonth()) return false;
        return Boolean.TRUE.equals(OptionalReads.read("save copy", directory, () ->
                sameApartFromStamps(saveFile(AUTOSAVE_SLOT), saveFile(slot))
                        && sameApartFromStamps(historyFile(AUTOSAVE_SLOT), historyFile(slot))).value());
    }

    /** Two JSON objects the same key for key, in the same order, apart from the top-level WRITE_STAMPS; two absent files are the same. */
    static boolean sameApartFromStamps(Path a, Path b) throws IOException {
        boolean hasA = !OptionalReads.absent(a), hasB = !OptionalReads.absent(b);
        if (!hasA || !hasB) return hasA == hasB;
        try (var ra = new com.google.gson.stream.JsonReader(Files.newBufferedReader(a));
             var rb = new com.google.gson.stream.JsonReader(Files.newBufferedReader(b))) {
            ra.setLenient(true);                      // a history may carry NaN, as Gson wrote it
            rb.setLenient(true);
            ra.beginObject();
            rb.beginObject();
            while (true) {
                String na = nextUnstamped(ra), nb = nextUnstamped(rb);
                if (na == null || nb == null) return na == null && nb == null;
                if (!na.equals(nb) || !sameValue(ra, rb)) return false;
            }
        }
    }

    /** The next top-level key that is not a write's stamp (its value skipped), or null at the object's end. */
    private static String nextUnstamped(com.google.gson.stream.JsonReader r) throws IOException {
        while (r.hasNext()) {
            String name = r.nextName();
            if (!WRITE_STAMPS.contains(name)) return name;
            r.skipValue();
        }
        return null;
    }

    /** One value of each reader, token for token: numbers as written, so a figure that differs in its last digit differs. */
    private static boolean sameValue(com.google.gson.stream.JsonReader a, com.google.gson.stream.JsonReader b) throws IOException {
        int depth = 0;
        do {
            var token = a.peek();
            if (token != b.peek()) return false;
            switch (token) {
                case BEGIN_OBJECT -> { a.beginObject(); b.beginObject(); depth++; }
                case END_OBJECT -> { a.endObject(); b.endObject(); depth--; }
                case BEGIN_ARRAY -> { a.beginArray(); b.beginArray(); depth++; }
                case END_ARRAY -> { a.endArray(); b.endArray(); depth--; }
                case NAME -> { if (!a.nextName().equals(b.nextName())) return false; }
                case STRING, NUMBER -> { if (!a.nextString().equals(b.nextString())) return false; }
                case BOOLEAN -> { if (a.nextBoolean() != b.nextBoolean()) return false; }
                case NULL -> { a.nextNull(); b.nextNull(); }
                default -> { return false; }
            }
        } while (depth > 0);
        return true;
    }

    /** The first numbered slot with nothing in it, or -1 when all of them hold something. */
    public int firstEmptySlot() {
        for (int slot = 1; slot <= SLOT_COUNT; slot++) if (slotIsEmpty(slot)) return slot;
        return -1;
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
        if (!Files.isDirectory(file.getParent(), LinkOption.NOFOLLOW_LINKS)) return null;
        try (var originals = Files.newDirectoryStream(file.getParent(), prefix + "*" + suffix)) {
            for (Path original : originals) {
                String name = original.getFileName().toString();
                int format;
                try { format = Integer.parseInt(name.substring(prefix.length(), name.length() - suffix.length())); }
                catch (NumberFormatException malformed) { continue; }
                if (format <= 0 || !original.equals(conversionOriginal(file, format, hash))) continue;
                if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS) || !hash.equals(fileHash(original)))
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
            try (var in = new java.security.DigestInputStream(Files.newInputStream(path), digest)) {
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
        if (Files.exists(original)) {
            if (!hash.equals(fileHash(original))) throw new IOException("The save original is damaged: " + original);
            return;
        }
        Path tmp = Files.createTempFile(SavePaths.canonical(original).getParent(), ".save-original-", ".tmp");
        try {
            Files.copy(file, tmp, StandardCopyOption.REPLACE_EXISTING);
            if (!hash.equals(fileHash(tmp))) throw new IOException("The save input changed before preserving " + file);
            try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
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
            if (!source.equals(history)) {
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

    private CapturedHistory captureCurrentHistory(Path history, boolean gzip) throws IOException {
        return captureHistory(history, history, gzip);
    }

    @OptionalReads.Entry
    private CapturedHistory captureBackup(Path history, Path source, boolean gzip) {
        return OptionalReads.backup(history, () -> captureHistory(history, source, gzip)).value();
    }

    private CapturedHistory captureHistory(Path history, Path source, boolean gzip) throws IOException {
            if (Files.notExists(source, LinkOption.NOFOLLOW_LINKS)) return null;
            if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Not a history file: " + source);
            String hash = fileHash(source);
            var inspected = OptionalReads.read("saved graph metadata", source, () -> SavedHistory.read(source, true, gzip));
            SavedHistory.Metadata metadata = source.equals(history) ? inspected.value() : inspected.orThrow();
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
                || !Files.isRegularFile(original.original(), LinkOption.NOFOLLOW_LINKS)
                || !original.hash().equals(fileHash(original.original()))) return false;
        return recording;
    }

    /** Every writer discovers old on-disk targets and completes source obligations before touching a target or invoking its body. */
    private synchronized void preserveBeforeWrite(Path file) throws IOException {
        Path target = SavePaths.canonical(file);
        discoverConversionProtection(target);
        discoverHistoryProtection(target);
        Path targetLock = writeLockFile(target);
        for (var entry : loadProtections.entrySet()) {
            LoadProtection protection = entry.getValue();
            ConversionProtection conversion = protection.conversion();
            if (conversion != null && conversion.targets.contains(target)) preserveConversionOriginals(conversion);
            HistoryProtection history = protection.history();
            if (history != null && targetLock != null && targetLock.equals(writeLockFile(entry.getKey()))) {
                // A converted bundle already keeps these exact bytes; do not make a fourth original.
                if (conversion != null && history.original == null) {
                    for (ConversionOriginal input : conversion.originals) {
                        if (input.file().equals(history.file) && java.util.Objects.equals(input.hash(), history.hash)) {
                            history.original = conversionOriginal(input.file(), input.format(), input.hash());
                            history.originalHash = input.hash();
                            break;
                        }
                    }
                }
                preserveUnreadableHistory(history);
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
                preserveNeededOrigin(slot, city.writeSession().sourceOrigin());
                preserveNeededOrigin(slot, city.getHistoryOrigin());
                for (SavedHistory.Reference source : city.interpretedHistorySources()) preserveInterpretedHistory(slot, source);
                if (stage != null) stage.accept("afterOrigin");
                preserveBeforeWrite(file);
                preserveDisplacedHistory(historyFile(slot), false, city.getCityId(), city.getTimelineId(), city.getSavePairToken());
                if (stage != null) stage.accept("afterPreserve");
            } catch (IOException | RuntimeException failure) {
                return Result.refused(file, Result.failed(file, failure).error);
            }
            return write(file, body, publication);
        });
    }

    private void preserveOrigin(int slot, SavedTimeline.Origin origin) throws IOException {
        preserveOrigin(historyFile(slot), origin);
    }

    private void preserveNeededOrigin(int slot, SavedTimeline.Origin origin) throws IOException {
        // A bound exact live history needs no external origin; genuine newly adopted/converted snapshots are still kept.
        if (origin != null && (coverage() == null || origin.inMemory())) preserveOrigin(slot, origin);
    }

    /** Native branch proof is installed in each slot or recording namespace before its city lands. */
    void preserveOrigin(Path history, SavedTimeline.Origin origin) throws IOException {
        if (origin == null) return;
        Path original = history.resolveSibling(history.getFileName() + ".history-origin." + origin.snapshotHash + ".original");
        if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
            if (!origin.snapshotHash.equals(fileHash(original))) throw new IOException("The native history origin is damaged: " + original);
            return;
        }
        Files.createDirectories(SavePaths.canonical(original).getParent());
        Path tmp = Files.createTempFile(SavePaths.canonical(original).getParent(), ".history-origin-", ".tmp");
        try {
            origin.write(tmp);
            if (!origin.snapshotHash.equals(fileHash(tmp))) throw new IOException("The accepted history origin changed before preservation.");
            try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            try { Files.move(tmp, original); }
            catch (java.nio.file.FileAlreadyExistsException raced) {
                if (!origin.snapshotHash.equals(fileHash(original))) throw raced;
            }
        } finally { Files.deleteIfExists(tmp); }
    }

    /** Refuse a destructive same-branch axis replacement before its city can land. */
    void preflightHistory(int slot, HistorySave history) throws IOException {
        SavedHistory.checkReplacement(historyFile(slot), SavedHistory.of(history), false, (prior, next, old) -> false);
        protectPendingHistory(slot, SavedHistory.of(history));
    }

    void protectPendingHistory(int slot, SavedHistory.Metadata next) throws IOException {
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
        return originals.stream().anyMatch(input -> input.file().equals(SavePaths.canonical(saveFile(slot))) && input.hash().equals(city.sourceHash))
                && originals.stream().anyMatch(input -> input.file().equals(SavePaths.canonical(historyFile(slot))) && input.hash().equals(history.sourceHash));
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
                if (!staged.hash().equals(fileHash(source))) throw new IOException("The staged native history changed before installation.");
                preserveBeforeWrite(history);
                return swapIn(history, source, null, null);
            } catch (IOException | RuntimeException failure) { return Result.failed(history, failure); }
        });
    }

    /** A full converted alternative needs a current-schema immutable interpretation before its raw source can be displaced. */
    private void preserveInterpretedHistory(int slot, SavedHistory.Reference source) throws IOException {
        Path history = historyFile(slot);
        String known = interpretedHistoryHashes.get(source);
        if (known != null) {
            Path prior = history.resolveSibling(history.getFileName() + ".history-origin." + known + ".original");
            if (Files.exists(prior, LinkOption.NOFOLLOW_LINKS)) {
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
            String hash = fileHash(tmp);
            Path original = history.resolveSibling(history.getFileName() + ".history-origin." + hash + ".original");
            if (Files.exists(original, LinkOption.NOFOLLOW_LINKS)) {
                if (!hash.equals(fileHash(original))) throw new IOException("The interpreted history original is damaged: " + original);
                interpretedHistoryHashes.put(source, hash);
                return;
            }
            try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
            try { Files.move(tmp, original); }
            catch (java.nio.file.FileAlreadyExistsException raced) {
                if (!hash.equals(fileHash(original))) throw raced;
            }
            interpretedHistoryHashes.put(source, hash);
        } finally { Files.deleteIfExists(tmp); }
    }

    private void preserveDisplacedHistory(Path history, boolean gzip, String cityId, String timelineId, String token) throws IOException {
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
        for (int slot = AUTOSAVE_SLOT; slot <= SLOT_COUNT; slot++) {
            Path city = SavePaths.canonical(saveFile(slot));
            Path history = SavePaths.canonical(historyFile(slot));
            if (!target.equals(city) && !target.equals(history) && !target.equals(SavePaths.canonical(mapFile(slot)))) continue;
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
        for (int slot = AUTOSAVE_SLOT; slot <= SLOT_COUNT; slot++) {
            Path city = SavePaths.canonical(saveFile(slot));
            Path history = SavePaths.canonical(historyFile(slot));
            Path map = SavePaths.canonical(mapFile(slot));
            if (!target.equals(city) && !target.equals(history) && !target.equals(map)) continue;
            LoadProtection previous = loadProtections.get(city);
            ConversionProtection prior = previous == null ? null : previous.conversion();
            int format = rawSourceFormat(city);
            // An accepted conversion still owes its exact input; rediscovery cannot excuse a changed source.
            if (prior != null && !prior.kept) return;
            if (format <= 0 || format == SaveConversions.currentFormat()) return;
            List<ConversionOriginal> originals = new ArrayList<>();
            originals.add(new ConversionOriginal(city, format, fileHash(city)));
            for (Path sidecar : List.of(history, map))
                if (!Files.notExists(sidecar)) originals.add(new ConversionOriginal(sidecar, format, fileHash(sidecar)));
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
        if (Files.notExists(city)) return 0;
        try (var input = Files.newBufferedReader(city);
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
        if (!protection.unavailable.isEmpty())
            throw new IOException("The source original could not be read when this city was loaded: " + protection.unavailable.get(0));
        for (Path missing : protection.missing)
            if (!Files.notExists(missing, LinkOption.NOFOLLOW_LINKS))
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

    /** Complete a permanent backup before a converted city can reach any of the writer entry points. */
    void preserveConversionOriginal(Path file, int format, byte[] bytes) throws IOException {
        underWriteLock(file, () -> {
            String hash = byteHash(bytes);
            Path original = conversionOriginal(file, format, hash);
            if (Files.exists(original)) {
                if (!hash.equals(fileHash(original)))
                    throw new IOException("The conversion original is damaged: " + original);
                return null;
            }
            Path tmp = Files.createTempFile(SavePaths.canonical(original).getParent(), ".save-original-", ".tmp");
            try {
                Files.write(tmp, bytes);
                if (!hash.equals(fileHash(tmp))) throw new IOException("The conversion original changed before preserving " + file);
                try (FileChannel channel = FileChannel.open(tmp, StandardOpenOption.WRITE)) { channel.force(true); }
                try {
                    Files.move(tmp, original);
                } catch (java.nio.file.FileAlreadyExistsException raced) {
                    if (!hash.equals(fileHash(original))) throw raced;
                }
            } finally {
                Files.deleteIfExists(tmp);
            }
            return null;
        });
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

        /**
         * Whether the same save asked again could land (SVS1 REV #8): false when nothing a retry does can change it - autosaves are
         * off since a month failed - so the window leaves "Try again" out. True for every other result.
         */
        public final boolean tryAgainHelps;
        final List<OptionalReads.Issue> optionalIssues;

        private Result(boolean ok, Path file, String error, String historyError) {
            this(ok, file, error, historyError, false);
        }

        private Result(boolean ok, Path file, String error, String historyError, boolean unchanged) {
            this(ok, file, error, historyError, unchanged, List.of());
        }

        private Result(boolean ok, Path file, String error, String historyError, boolean unchanged, List<OptionalReads.Issue> issues) {
            this(ok, file, error, historyError, unchanged, issues, true);
        }

        private Result(boolean ok, Path file, String error, String historyError, boolean unchanged, List<OptionalReads.Issue> issues,
                boolean tryAgainHelps) {
            this.ok = ok;
            this.file = file;
            this.error = error;
            this.historyError = historyError;
            this.unchanged = unchanged;
            this.optionalIssues = List.copyOf(issues);
            this.tryAgainHelps = tryAgainHelps;
        }

        Result withOptionalIssues(List<OptionalReads.Issue> issues) {
            return new Result(ok, file, error, historyError, unchanged, OptionalReads.merge(optionalIssues, issues), tryAgainHelps);
        }

        static Result succeeded(Path file) { return new Result(true, file, null, null); }

        /** For a failure that is not an exception - see DataSave.saveGame(). */
        static Result failed(Path file, String reason) {
            return new Result(false, file, reason, null);
        }

        static Result refused(Path file, String reason) { return new Result(false, file, reason, null, true); }

        /** A refusal no retry can change (SVS1 REV #8): nothing was written, and asking again writes nothing either. */
        static Result refusedForGood(Path file, String reason) { return new Result(false, file, reason, null, true, List.of(), false); }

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

        /** One line, fit to show a player; a refusal no retry can change is its reason alone, which says what to do. */
        public String message() {
            if (!ok) return tryAgainHelps ? "Could not save to " + file + " - " + error : error;
            if (historyError == null) return "Saved to " + file;
            return "Saved to " + file + ", but its history could not be written: " + historyError;
        }

        /** The player's headline on the Save page (UP6): the screen reads it, never builds it. */
        public String outcome() {
            if (!ok) return "Save failed.";
            if (historyError == null) return "Saved.";
            return "Saved, but its history could not be written: " + historyError;
        }

        /**
         * The headline of the card an exit or a switch shows when its save is not whole (SVS1 REV #18), in the same terms as message():
         * a city that was saved without its history is never headed "could not be saved" over a message that says it was saved.
         */
        public String exitHeadline() {
            if (ok) return historyError == null ? "The city was saved." : "The city was saved, but its history was not.";
            return tryAgainHelps ? "The city could not be saved." : "The city was not saved: autosaves are off.";
        }
    }

    /** A numbered slot's three files and direct history backup writes share its one persistent lock. */
    private Path writeLockFile(Path file) {
        Path target = SavePaths.canonical(file);
        Path saves = savesDirectory();
        if (!saves.equals(target.getParent())) return null;
        String name = target.getFileName().toString();
        if (name.endsWith("-history.json.bak")) target = target.resolveSibling(name.substring(0, name.length() - 4));
        for (int slot = AUTOSAVE_SLOT; slot <= SLOT_COUNT; slot++) {
            String nativeStem = stem(slot);
            if (target.equals(SavePaths.canonical(saves.resolve(nativeStem + ".json")))
                    || target.equals(SavePaths.canonical(saves.resolve(nativeStem + "-history.json")))
                    || target.equals(SavePaths.canonical(saves.resolve(nativeStem + "-map.bin"))))
                return SavePaths.canonical(saves.resolve(nativeStem + ".write.lock"));
        }
        return null;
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
        SavePaths.within(directory, lockFile);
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
                try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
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
        return OptionalReads.reporting(() -> writeLocked(file, action));
    }

    private Result writeLocked(Path file, java.util.function.Supplier<Result> action) {
        boolean[] started = { false };
        try {
            if (writeLockFile(file) != null) SavePaths.within(directory, file);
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
        Path target = SavePaths.canonical(file);
        return withWriteLock(target, () -> {
            try { preserveBeforeWrite(target); }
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
        return writeTemporary(file, tmp -> Files.copy(source, tmp, StandardCopyOption.REPLACE_EXISTING));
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
        return write(file, body, null);
    }

    private Result write(Path file, Body body, SavedGenerations.Publication publication) {
        TemporaryBody temporary = tmp -> {
            try (java.io.Writer out = new java.io.BufferedWriter(new java.io.OutputStreamWriter(
                    Files.newOutputStream(tmp), java.nio.charset.StandardCharsets.UTF_8))) {
                body.writeTo(out);
            }
        };
        return publication == null ? writeTemporary(file, temporary) : writeTemporaryLocked(file, temporary, publication, null);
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
     * A test seam (SVS1 REV 6): every try of a swap over a file it names is refused as Windows refuses a move over a file a
     * sync program or a scan holds open, on any system, so the retries run out and the write fails as it would. Null in play.
     */
    static volatile java.util.function.Predicate<Path> swapHeldForChecks;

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
        SavedBackups.Plan bundled = null;
        try {
            String name = file.getFileName().toString();
            String base = name.endsWith(".bak") ? name.substring(0, name.length() - 4) : name;
            Path target = SavePaths.canonical(file.resolveSibling(base));
            boolean history = base.equals(Recording.HISTORY_FILE);
            if (SavePaths.canonical(savesDirectory()).equals(target.getParent())) {
                for (int slot = AUTOSAVE_SLOT; !history && slot <= SLOT_COUNT; slot++)
                    history = target.equals(SavePaths.canonical(historyFile(slot)));
            }
            boolean rotate = !history || SavedHistory.checkReplacement(file, tmp, base.equals(Recording.HISTORY_FILE),
                    (prior, next, old) -> permitsFutureTrim(file, prior, next, old));
            if (history) {
                SavedHistory.Metadata next = SavedHistory.read(tmp, true, base.equals(Recording.HISTORY_FILE));
                if (next != null && next.axis && next.ordered)
                    preserveDisplacedHistory(file, base.equals(Recording.HISTORY_FILE), next.cityId, next.timelineId, next.pairToken);
            }
            SavedBackups.Plan bundle = nativeBackups.get();
            if (bundle != null && bundle.handles(file)) {
                bundled = bundle;
                bundle.install(file);
                rotate = false;
            }
            if (OptionalReads.frozen(file)) rotate = false;
            if (rotate && Files.exists(file)) {
                Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            if (publication != null) publication.prepare(file, tmp, cityHash);
        } catch (IOException | RuntimeException failure) {
            SaveConversions.rethrowResourceFailure(failure);
            deleteQuietly(tmp);
            if (bundled != null) bundled.refused(file);
            return Result.refused(file, Result.failed(file, failure).error);
        }

        // (SVS1 REV 6) A swap that installed the backup generation and then did not land puts the slot's backup back as it stood:
        // the outgoing city may be one this build refuses (a newer build's), and a rename a sync program refused left that city
        // as the slot's only copy twice over, the backup that loaded gone.
        for (int tried = 0; ; tried++) {
            try {
                java.util.function.Predicate<Path> heldForChecks = swapHeldForChecks;
                if (heldForChecks != null && heldForChecks.test(file)) throw new AccessDeniedException(file.toString());
                moveOver(tmp, file);
            } catch (FileSystemException e) {
                // A missing .tmp, or any other failure that waiting cannot mend, is reported at once.
                boolean held = e instanceof AccessDeniedException || e.getClass() == FileSystemException.class;
                if (!held || tried >= SWAP_RETRIES) {
                    if (bundled != null) bundled.refused(file);
                    throw e;
                }
                java.util.function.IntConsumer seam = onSwapRefused;
                if (seam != null) seam.accept(tried + 1);
                try {
                    Thread.sleep(SWAP_RETRY_MS);
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                    if (bundled != null) bundled.refused(file);
                    throw e;
                }
                continue;
            }
            if (bundled != null) bundled.landed(file);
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
