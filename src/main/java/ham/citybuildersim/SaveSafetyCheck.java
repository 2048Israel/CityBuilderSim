package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study).
 *
 * WHAT THIS HAS TO PROVE, AND WHY. Five findings of the study were red on 0.9.345, each reached the way a player could reach it, and
 * SVS1 mended them; each section builds that way and states the SAFE law as its labels, so a return of the loss prints FAIL. None of it
 * is "a save is written": SaveSlotCheck and SaveFileCheck hold that.
 *
 *   2a. A SECOND COPY OF THE GAME ON A FOLDER IN USE OPENS NOTHING FOR WRITING (DS-SAVE finding 2): two copies on one folder each had
 *       a writer of their own, and the one that had loaded a slot before the other saved it wrote its older city over the newer, twice
 *       (on 0.9.345 the other copy's month 6 was lost to month 5 in the slot and in its backup). SaveFolderClaim gives the folder one
 *       owner; the second program is told IN_USE and writes nothing, and a claim ends with the program that held it. The second
 *       program is the game's own start-up gate (CityBuilderSim.gate, main's first act, in a JVM of its own), and it leaves the
 *       running game's log as it was (SVS1 REV #15, #20). REV5 holds the same with in-use.lock read-only (SVS1 REV #5),
 *       REV5b with both lock files beside saves/ read-only, by the third, in saves/, and REV5c with all three read-only,
 *       the one in saves/ made writable again (SVS1 REV round 2 #5).
 *   2b. ONE WRITER, TWO REQUESTS FOR ONE SLOT: each is written in turn and each caller is told once (REV-SAVE1-r3 P1): the writer
 *       replaced a waiting job for the same file and the replaced job's caller was never told.
 *   6.  QUIT WITH A FAILING SAVE (finding 6): the exit save that could not land is returned to the caller, which does not exit on it,
 *       the player is not told "This city is autosaved.", a refused attempt changes no file, and the retry the quit dialog offers lands.
 *   7.  ONE AUTOSAVE FOR EVERY CITY (finding 7): the autosave that is a city's only copy is found, kept in a numbered slot that loads as
 *       that city, and then the next city's autosaves may take slot 0 - from inside a game, and from a cold start with no city in play.
 *   8.  A MONTH THAT THROWS (finding 8; 8b is the same fault inside a skip, which already kept the earlier autosave): the part-played
 *       month never becomes the autosave, the close writes nothing, and the player is told autosaves are off.
 *
 * Findings 3 (a crash between the files of one save), 4 (DS-LONG2 1, a refused load leaves the city in play alone) and 5 (a failed retry
 * keeps the last good backup) were green on 0.9.345, closed by SAVE1; they are recorded in docs/queue/SVS1-notes.md and are not run here.
 *
 * Every fixture CAUSES its condition: a real folder is claimed by a real second process, a real city is autosaved and its slot's writing
 * is held by another thread, a real month throws. The model's own printing is swallowed (-Dsavesafety.verbose=true shows it;
 * -Dsavesafety.only=6,7 runs the named sections alone); the figures each section measured are printed beside its checks, indented.
 *
 * ONE CITY FOR THREE SECTIONS. Founding a city is most of this harness's time, so 6, 7 and 8 share one, in a folder of its own: 6 plays
 * it to month 3 and 5, 7 keeps its month-5 autosave and founds a second city in the same game, 8 plays that city on until a month
 * throws. Each section brings the city to the month it needs (and reads the month it is at when it asserts), so any of them runs alone;
 * whichever runs first pays for the founding in its time.
 *
 * Child: 2a (twice), REV5, REV5b and REV5c (once each) start a JVM (this class with --child launch <root>) whose APPDATA, XDG_DATA_HOME and user.home
 * name a scratch root; it runs the game's start-up gate, CityBuilderSim.gate (main's first act), and says what it decided, and it
 * refuses to run it at all unless the game's folder it finds is the scratch root's. It builds no Game, and never runs main itself.
 */
public class SaveSafetyCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The longest a child JVM may take, in seconds: it runs the game's start-up to its gate and ends, about 16 s on a busy laptop. */
    static final long CHILD_SECONDS = 60;

    /** The slot the sections keep a city in; slots 1 to 9 are the player's. */
    static final int SLOT = 10;

    /** What Game.autosaveStatus() says while every autosave path is working (UP6b). */
    static final String AUTOSAVED = "This city is autosaved.";

    /** What Game.autosaveStatus() starts with after an autosave that did not land whole (SVS1). */
    static final String AUTOSAVE_FAILED = "The last autosave could not be written";

    /** What Game.autosaveStatus() starts with after a month threw and the autosaves were switched off (UP6b, SVS1). */
    static final String AUTOSAVES_OFF = "Autosaves are off";

    /** The inbox's key for the notice that autosaves are off (Inbox.autosavesPaused). */
    static final String PAUSED_KEY = "autosave-paused";

    /** The folder and the game sections 6, 7 and 8 share; made by the first of them to run. */
    static GameFiles cityFiles;
    static Game city;

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.println((ok ? "PASS " : "FAIL ") + label);
    }

    /** A figure the section measured, printed under its checks. */
    static void figure(String line) {
        out.println("      " + line);
    }

    /* ============================== fixtures ============================== */

    /** A folder of its own, in this JVM's scratch area; never the player's. */
    static GameFiles scratch() {
        return GameFiles.scratch("savesafety");
    }

    /** A founded default city in the given folder. */
    static Game found(GameFiles files) {
        Game g = new Game(files);
        g.run();
        return g;
    }

    /** The city sections 6, 7 and 8 share, founded on the first call. */
    static Game sharedCity() {
        if (city == null) {
            cityFiles = scratch();
            city = found(cityFiles);
        }
        return city;
    }

    static void playTo(Game g, int month) {
        while (g.getMonth() < month) g.toggleNextMonth();
    }

    static String cityOf(Game g) {
        return g.liveSaveForChecks().getCityId();
    }

    static long size(Path file) {
        try { return Files.exists(file) ? Files.size(file) : -1; }
        catch (IOException e) { return -2; }
    }

    /** A file parsed as one JSON object, or null when it is missing or not whole JSON. */
    static JsonObject parsed(Path file) {
        try {
            JsonElement tree = JsonParser.parseString(Files.readString(file));
            return tree.isJsonObject() ? tree.getAsJsonObject() : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** The month a save file holds, or -1 when it is missing or not whole JSON. */
    static int monthOf(Path save) {
        JsonObject json = parsed(save);
        return json == null || !json.has("month") ? -1 : json.get("month").getAsInt();
    }

    /** The city a save file is of, or null. */
    static String cityIdOf(Path save) {
        JsonObject json = parsed(save);
        return json == null || !json.has("cityId") || json.get("cityId").isJsonNull() ? null : json.get("cityId").getAsString();
    }

    /** The write a save file is of (its savePairToken), or null. */
    static String tokenOf(Path save) {
        JsonObject json = parsed(save);
        return json == null || !json.has("savePairToken") || json.get("savePairToken").isJsonNull() ? null : json.get("savePairToken").getAsString();
    }

    /** The last month a history file's axis runs to, or -1 when it is missing or not whole JSON. */
    static int lastMonthOf(Path history) {
        JsonObject json = parsed(history);
        if (json == null || !json.has("month") || json.getAsJsonArray("month").size() == 0) return -1;
        JsonArray months = json.getAsJsonArray("month");
        return months.get(months.size() - 1).getAsInt();
    }

    /** Each file of a slot with its size in bytes (a folder is shown with a slash), as "autosave.json=1234 autosave.json.bak=987". */
    static String listing(GameFiles files, int slot) throws IOException {
        String stem = files.saveFile(slot).getFileName().toString().replace(".json", "");
        StringBuilder b = new StringBuilder();
        try (var all = Files.list(files.savesDirectory())) {
            all.filter(p -> p.getFileName().toString().startsWith(stem)).sorted().forEach(p ->
                    b.append(p.getFileName()).append(Files.isDirectory(p) ? "/" : "=" + size(p)).append(' '));
        }
        return b.toString().trim();
    }

    /** The names of what a folder holds, sorted. */
    static List<String> namesIn(Path folder) throws IOException {
        try (var all = Files.list(folder)) {
            return all.map(p -> p.getFileName().toString()).sorted().toList();
        }
    }

    /** Every file under a folder, its subfolders' too, by its path from the folder with '/' between names, sorted (SVS1 REV round 2 #5: saves/'s lock). */
    static List<String> treeIn(Path folder) throws IOException {
        try (var all = Files.walk(folder)) {
            return all.filter(Files::isRegularFile).map(p -> folder.relativize(p).toString().replace('\\', '/')).sorted().toList();
        }
    }

    /** The first top-level key, past what every write stamps (GameFiles.WRITE_STAMPS), whose value differs between two saves; "none" when none does. */
    static String firstDifference(Path a, Path b) {
        JsonObject x = parsed(a), y = parsed(b);
        if (x == null || y == null) return "an unreadable file";
        for (String key : x.keySet())
            if (!GameFiles.WRITE_STAMPS.contains(key) && !x.get(key).equals(y.get(key))) return key;
        for (String key : y.keySet()) if (!x.has(key) && !GameFiles.WRITE_STAMPS.contains(key)) return key;
        return "none";
    }

    static String describe(Path save) {
        return save.getFileName() + " month " + monthOf(save) + " city " + cityIdOf(save) + " " + size(save) + " bytes";
    }

    static String result(GameFiles.Result r) {
        return r == null ? "no result" : "ok=" + r.ok + " unchanged=" + r.unchanged + " whole=" + r.whole() + " \"" + r.message() + "\"";
    }

    /** A new game on the folder that loaded one numbered save, as the player's load does. */
    static Game loaded(GameFiles files, int slot) {
        Game g = new Game(files);
        g.loadGameSave(slot);
        return g;
    }

    /** The shared city with its autosaves running: a new city in the same game when an earlier section latched them off (8b, REV 3). */
    static Game cityAutosaving() {
        Game g = sharedCity();
        if (!g.autosaveStatus().equals(AUTOSAVED)) g.newGame();
        return g;
    }

    /** The money the other city is founded with: not the default city's, so a window left writing it is seen (REV 19). */
    static final Currency OTHER_MONEY = new Currency("Crown", "Crowns", "CRN", "Kr", "CRN Kr");

    /** The folder of another city, founded with OTHER_MONEY and autosaved once: what a sync program or another build puts in the player's folder. */
    static GameFiles otherFiles;

    /** Another city's folder (REV 3, 4, 19), founded on the first call. */
    static GameFiles otherCity() {
        if (otherFiles == null) {
            GameFiles files = scratch();
            Game o = new Game(files);
            o.newGame(Founding.defaults().withCurrency(OTHER_MONEY));
            o.autosave("the other city");
            o.awaitSaves();
            otherFiles = files;
        }
        return otherFiles;
    }

    /** A slot's three files put over another slot's, as a sync program puts them: the city, its history and its map (one it lacks is removed). */
    static void syncSlot(GameFiles from, int fromSlot, GameFiles to, int toSlot) throws IOException {
        Files.createDirectories(to.savesDirectory());
        copyOver(from.saveFile(fromSlot), to.saveFile(toSlot));
        copyOver(from.historyFile(fromSlot), to.historyFile(toSlot));
        copyOver(from.mapFile(fromSlot), to.mapFile(toSlot));
    }

    static void copyOver(Path from, Path to) throws IOException {
        if (Files.exists(from)) Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
        else Files.deleteIfExists(to);
    }

    /** A file's content hash, or "missing" / "unreadable". */
    static String hashOf(Path file) {
        if (!Files.exists(file)) return "missing";
        try { return GameFiles.fileHash(file); }
        catch (IOException e) { return "unreadable"; }
    }

    /** Whether this game can read a file's bytes now. */
    static boolean readable(Path file) {
        try { Files.readAllBytes(file); return true; }
        catch (IOException e) { return false; }
    }

    /** Whether this runs on Windows, where another program's lock refuses this game's reads of a file (REV 2, REV 3). */
    static final boolean WINDOWS = System.getProperty("os.name", "").startsWith("Windows");

    /**
     * A file this game cannot read just now, as a sync program uploading it makes it: on Windows another handle's lock over all of
     * it; elsewhere, where locks only advise (the gate box), its permissions taken away. Closing gives it back. Each section asserts
     * the premise; off Windows a system that still lets the read through (a root account) skips the section, on Windows it fails.
     */
    static AutoCloseable holdLikeSync(Path file) throws IOException {
        if (WINDOWS) {
            FileChannel channel = FileChannel.open(file, StandardOpenOption.READ, StandardOpenOption.WRITE);
            channel.lock();
            return channel;
        }
        java.util.Set<java.nio.file.attribute.PosixFilePermission> was = Files.getPosixFilePermissions(file);
        Files.setPosixFilePermissions(file, java.util.Set.of());
        return () -> { if (Files.exists(file)) Files.setPosixFilePermissions(file, was); };
    }

    /** Off Windows, a held file this account can still read: the section is skipped, said once, rather than failed. */
    static boolean skipped(boolean premise, String section) {
        if (premise || WINDOWS) return false;
        out.println("SKIP " + section + ": this account reads a file with no permissions (root?), so nothing here can be held");
        return true;
    }

    /** The autosave's only copy as autosaveOnlyCopy() names it, or null. */
    static SaveHeader onlyCopy(GameFiles files) {
        return files.autosaveOnlyCopy().onlyCopy();
    }

    /** Whether autosaveOnlyCopy() tells the window there is nothing in the autosave to keep. */
    static boolean nothingToKeep(GameFiles files) {
        return files.autosaveOnlyCopy().nothingToKeep();
    }

    /** What the second program a player starts on the same folder did: its lines, how it ended and how long it took. */
    record Child(int exit, boolean timedOut, double seconds, List<String> lines) {
        boolean said(String text) { return lines.stream().anyMatch(l -> l.contains(text)); }
    }

    /**
     * The game's folder under a scratch root, found the way the game finds its own (GameFiles.defaultDirectory) when APPDATA,
     * XDG_DATA_HOME and user.home all name that root (SVS1 REV #15).
     */
    static Path gameFolderUnder(Path root) {
        String r = root.toString();
        return SavePaths.canonical(GameFiles.resolveDirectory(System.getProperty("os.name"), r, r, r));
    }

    /**
     * Starts this class in a JVM of its own on a scratch root, waits for it, and ends only that process if it overruns. The child's
     * APPDATA, XDG_DATA_HOME and user.home name the root, so the game's own start-up there finds gameFolderUnder(root) (SVS1 REV #15).
     */
    static Child runChild(String mode, Path root) throws Exception {
        Path log = TempDirs.create("savesafety-child").resolve("child-" + mode + ".log");
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"), "-Duser.home=" + root));
        for (String key : new String[] {"cbs.earth", "cbs.world"})
            if (System.getProperty(key) != null) command.add("-D" + key + "=" + System.getProperty(key));
        command.addAll(List.of("ham.citybuildersim.SaveSafetyCheck", "--child", mode, root.toString()));
        long began = System.nanoTime();
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile());
        builder.environment().put("APPDATA", root.toString());
        builder.environment().put("XDG_DATA_HOME", root.toString());
        Process p = builder.start();
        boolean finished = p.waitFor(CHILD_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
        }
        double seconds = (System.nanoTime() - began) / 1e9;
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(log, StandardCharsets.ISO_8859_1))
            if (line.startsWith("CHILD ") || line.startsWith(STARTUP_LINE) || line.contains("Exception")) lines.add(line);
        return new Child(finished ? p.exitValue() : -1, !finished, seconds, lines);
    }

    /* ============================== the child ============================== */

    /** How the child's line saying what the start-up's gate decided begins, followed by the claim's outcome (SVS1 REV #15). */
    static final String STARTUP_LINE = "START-UP ";

    /**
     * What the child JVM does (SVS1 REV #15): the game's own start-up gate, CityBuilderSim.gate (main's first act, the claim and the
     * log), then a line saying what it decided; never the rest of main, which marks a player's game (LaunchNoteCheck 7). It runs only
     * when the game's folder here is the scratch root's, never the player's.
     */
    static void child(String mode, Path root) {
        if (mode.equals("launch")) {
            Path expected = gameFolderUnder(root);
            Path found = SavePaths.canonical(GameFiles.defaultDirectory());
            Path legacy = SavePaths.canonical(GameFiles.defaultLegacyDirectory());
            if (!found.equals(expected) || !legacy.startsWith(SavePaths.canonical(root))) {
                out.println("CHILD launch refused: the game's folder here is " + found + " (legacy " + legacy + "), not under " + root);
            } else {
                System.setOut(out);
                SaveFolderClaim.Outcome claim = CityBuilderSim.gate();
                System.out.println(STARTUP_LINE + claim + (GameLog.isRunning()   // through System.out, so the log it opened has it too
                        ? ": the log is open and the game would start"
                        : ": the window would say the game is already running, and nothing of the folder was opened"));
            }
        } else out.println("CHILD " + mode + " is not a mode");
        out.flush();
        System.exit(0);
    }

    /* ============================== the sections ============================== */

    interface Section { void run() throws Exception; }

    static void section(String name, Section body) {
        String only = System.getProperty("savesafety.only");     // -Dsavesafety.only=6,7 runs those sections alone, for a mend's iteration
        if (only != null && !List.of(only.split(",")).contains(name)) return;
        long began = System.nanoTime();
        try {
            body.run();
        } catch (Throwable t) {
            check(name + " ran to its end without " + t, false);
            t.printStackTrace(out);
        }
        out.printf("      (%s: %.1f s)%n", name, (System.nanoTime() - began) / 1e9);
    }

    /** The line 2a writes in the running game's log before a second copy starts: still there, alone, after it (SVS1 REV #20). */
    static final String RUNNING_GAME_LOG = "2a: the running game's own log, which a second copy leaves as it was\n";

    /** A child's figures: its lines, then how it ended and how long it took. */
    static void childFigures(String who, Child child) {
        child.lines().forEach(l -> figure(l));
        figure(who + ": exit " + child.exit() + (child.timedOut() ? " (timed out)" : "") + ", " + String.format("%.1f s", child.seconds()));
    }

    /**
     * 2a (DS-SAVE finding 2; SVS1 REV #15, #20). This program claims a fresh game folder (and a second claim of it in this JVM is the
     * same claim), and the folder holds the running game's log. The second copy is the game's own start-up: a JVM that runs
     * CityBuilderSim.gate, main's first act (the claim, then the log), and says what it decided, before anything of JavaFX,
     * finding the folder the way the game finds it. On the folder in use it says the game is already running, adds nothing to the
     * folder (saves/ holds this program's third lock alone, SVS1 REV round 2 #5), leaves the running game's log as it was and rotates nothing. Once the folder is let go the start-up claims it and opens its log
     * there (the gate ends past the log, and the first copy's log check is not empty); the one that ended left nothing behind.
     */
    static void secondCopy() throws Exception {
        out.println("--- 2a. a second copy of the game on a folder in use opens nothing for writing, its log included ---");
        Path root = TempDirs.create("savesafety-launch");
        Path folder = gameFolderUnder(root);
        Files.createDirectories(folder);
        Path log = folder.resolve(GameLog.LOG_FILE);
        Path previousLog = folder.resolve(GameLog.PREVIOUS_LOG_FILE);
        Files.writeString(log, RUNNING_GAME_LOG, StandardCharsets.UTF_8);
        try {
            SaveFolderClaim.Outcome first = SaveFolderClaim.claim(folder);
            SaveFolderClaim.Outcome again = SaveFolderClaim.claim(folder);
            check("fixture: this program claims a fresh folder (CLAIMED)", first == SaveFolderClaim.Outcome.CLAIMED);
            check("...and a second claim of the folder it holds, in the same JVM, is CLAIMED too", again == SaveFolderClaim.Outcome.CLAIMED);

            // (SVS1 REV round 2 #5) This program's claim made saves/ for its third lock file: the second copy adds nothing to it.
            List<String> before = treeIn(folder);
            Child second = runChild("launch", root);
            childFigures("second copy", second);
            figure("the folder holds " + treeIn(folder));
            List<String> expected = new ArrayList<>(SaveFolderClaim.LOCK_FILES);
            expected.add(GameLog.LOG_FILE);
            Collections.sort(expected);
            check("a second copy started through the game's own start-up gate (CityBuilderSim.gate, main's first act) on the folder in use says it is already running (IN_USE)",
                    second.exit() == 0 && second.said(STARTUP_LINE + SaveFolderClaim.Outcome.IN_USE));
            check("...and opened nothing for writing: saves/ holds only this program's own lock, and the folder the files it had before",
                    Files.isDirectory(folder.resolve(GameFiles.SAVES_FOLDER)) && namesIn(folder.resolve(GameFiles.SAVES_FOLDER)).equals(List.of(SaveFolderClaim.LOCK_FILE)) && treeIn(folder).equals(before));
            check("...and left the running game's log as it was: the same lines, and no previous log rotated out of it",
                    Files.readString(log, StandardCharsets.UTF_8).equals(RUNNING_GAME_LOG) && !Files.exists(previousLog));
            check("...and left no file in the folder but the claim's own locks and that log", treeIn(folder).equals(expected));

            SaveFolderClaim.releaseForChecks(folder);
            Child third = runChild("launch", root);
            childFigures("the next copy, the folder let go", third);
            check("once the folder is let go the game's start-up claims it (CLAIMED): the claim is the running game's only",
                    third.exit() == 0 && third.said(STARTUP_LINE + SaveFolderClaim.Outcome.CLAIMED));
            check("...and opens its log there, the earlier log rotated out whole: the gate ends past the log",
                    Files.exists(previousLog) && Files.readString(previousLog, StandardCharsets.UTF_8).equals(RUNNING_GAME_LOG)
                            && Files.readString(log, StandardCharsets.UTF_8).contains(STARTUP_LINE));
            check("...and that program having ended, it left nothing: this program claims the folder again (CLAIMED)",
                    SaveFolderClaim.claim(folder) == SaveFolderClaim.Outcome.CLAIMED);
            // The children ran the gate alone (main marks a player's game: LaunchNoteCheck 7); that gate is main's first act.
            String launcher = Files.readString(Path.of("src", "main", "java", "ham", "citybuildersim", "CityBuilderSim.java"), StandardCharsets.UTF_8);
            java.util.regex.Matcher opens = java.util.regex.Pattern.compile("public static void main\\(String\\[\\] args\\) \\{\\s*(?:(?://[^\\n]*|/\\*(?s:.*?)\\*/)\\s*)*([^;]*);").matcher(launcher);
            boolean found = opens.find();
            check("...and that gate is the game's own start-up: main's first act is gate(), before anything else it does",
                    found && opens.group(1).trim().equals("gate()"));
            if (found) figure("main opens with " + opens.group(1).trim());
        } finally {
            SaveFolderClaim.releaseForChecks(folder);
        }
    }

    /** Whether this program can open a file for writing: the premise REV5 needs false. */
    static boolean opensForWriting(Path file) {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
            return true;
        } catch (IOException | RuntimeException refused) {
            return false;
        }
    }

    /**
     * REV5 (REV-SVS1 round 1 #5). A lock file the game cannot open made every claim UNAVAILABLE and two copies ran on writable saves.
     * Here in-use.lock is made read-only (File.setWritable(false): the Windows read-only attribute, permissions elsewhere; a lock file
     * restored from a backup or copied from a read-only medium arrives so): this program claims the folder all the same, and a second
     * copy through the game's own start-up is told IN_USE and opens nothing. Run as root the premise fails (root opens a read-only
     * file), and the fixture's check says so rather than passing.
     */
    static void rev5() throws Exception {
        out.println("--- REV5. a lock file the game cannot open still leaves one copy of the game on the folder ---");
        Path root = TempDirs.create("savesafety-readonly");
        Path folder = gameFolderUnder(root);
        Files.createDirectories(folder);
        Path lockFile = folder.resolve(SaveFolderClaim.LOCK_FILE);
        Files.createFile(lockFile);
        boolean madeReadOnly = lockFile.toFile().setWritable(false, false);
        try {
            check("fixture: in-use.lock is read-only, and this program cannot open it for writing",
                    madeReadOnly && !opensForWriting(lockFile));
            SaveFolderClaim.Outcome first = SaveFolderClaim.claim(folder);
            figure("this program's claim: " + first + "; the folder holds " + namesIn(folder));
            check("this program claims the folder whose in-use.lock it cannot open (CLAIMED, not UNAVAILABLE)",
                    first == SaveFolderClaim.Outcome.CLAIMED);

            Child second = runChild("launch", root);
            childFigures("second copy", second);
            check("a second copy through the game's own start-up on that folder says it is already running (IN_USE)",
                    second.exit() == 0 && second.said(STARTUP_LINE + SaveFolderClaim.Outcome.IN_USE));
            check("...and opened nothing there: no log, and saves/ holds only this program's own lock",
                    Files.isDirectory(folder.resolve(GameFiles.SAVES_FOLDER)) && namesIn(folder.resolve(GameFiles.SAVES_FOLDER)).equals(List.of(SaveFolderClaim.LOCK_FILE)) && !Files.exists(folder.resolve(GameLog.LOG_FILE)));
        } finally {
            SaveFolderClaim.releaseForChecks(folder);
            lockFile.toFile().setWritable(true, false);
        }
    }

    /**
     * REV5b (REV-SVS1 round 2 #5). Whatever made in-use.lock read-only can make in-use-2.lock so too, and then both copies ran
     * UNAVAILABLE on writable saves. Here both are read-only and saves/ takes a file: this program claims the folder by the third
     * lock file, the one in saves/ (SaveFolderClaim.SAVES_LOCK_FILE), and a second copy through the game's own start-up is told
     * IN_USE and adds nothing. Run as root the premise fails (root opens a read-only file), and the fixture's check says so.
     */
    static void rev5b() throws Exception {
        out.println("--- REV5b. both lock files beside saves/ read-only: the one in saves/ still leaves one copy of the game on the folder ---");
        Path root = TempDirs.create("savesafety-readonly-both");
        Path folder = gameFolderUnder(root);
        Path saves = folder.resolve(GameFiles.SAVES_FOLDER);
        Files.createDirectories(saves);
        List<Path> readOnly = List.of(folder.resolve(SaveFolderClaim.LOCK_FILE), folder.resolve(SaveFolderClaim.FALLBACK_LOCK_FILE));
        boolean madeReadOnly = true;
        for (Path lockFile : readOnly) {
            Files.createFile(lockFile);
            madeReadOnly &= lockFile.toFile().setWritable(false, false);
        }
        try {
            check("fixture: in-use.lock and in-use-2.lock are read-only, and this program can open neither for writing",
                    madeReadOnly && readOnly.stream().noneMatch(SaveSafetyCheck::opensForWriting));
            Path probe = Files.createTempFile(saves, "probe", ".tmp");   // a save's .tmp is written so
            Files.delete(probe);
            check("fixture: ...and saves/ takes a file, as a save's .tmp", namesIn(saves).isEmpty());
            SaveFolderClaim.Outcome first = SaveFolderClaim.claim(folder);
            figure("this program's claim: " + first + "; the folder holds " + treeIn(folder));
            check("this program claims the folder by the lock file in saves/, the two beside it read-only (CLAIMED, not UNAVAILABLE)",
                    first == SaveFolderClaim.Outcome.CLAIMED && Files.exists(folder.resolve(SaveFolderClaim.SAVES_LOCK_FILE)));

            List<String> before = treeIn(folder);
            Child second = runChild("launch", root);
            childFigures("second copy", second);
            check("a second copy through the game's own start-up on that folder says it is already running (IN_USE, not UNAVAILABLE)",
                    second.exit() == 0 && second.said(STARTUP_LINE + SaveFolderClaim.Outcome.IN_USE));
            check("...and opened nothing there: no log, and the folder's files are those it had before",
                    !Files.exists(folder.resolve(GameLog.LOG_FILE)) && treeIn(folder).equals(before));
        } finally {
            SaveFolderClaim.releaseForChecks(folder);
            for (Path lockFile : readOnly) lockFile.toFile().setWritable(true, false);
        }
    }

    /**
     * REV5c (REV-SVS1 round 2 #5, the third's own premise). The restore that left both lock files beside saves/ read-only can
     * leave saves/in-use.lock so too, saves/ still taking files: the claim makes the game's own lock file there writable again, so
     * this program claims the folder and a second copy is told IN_USE. Run as root the premise fails, and the fixture's check says so.
     */
    static void rev5c() throws Exception {
        out.println("--- REV5c. all three lock files read-only: the one in saves/ is made writable again, and one copy of the game holds the folder ---");
        Path root = TempDirs.create("savesafety-readonly-all");
        Path folder = gameFolderUnder(root);
        Files.createDirectories(folder.resolve(GameFiles.SAVES_FOLDER));
        List<Path> readOnly = List.of(folder.resolve(SaveFolderClaim.LOCK_FILE), folder.resolve(SaveFolderClaim.FALLBACK_LOCK_FILE),
                folder.resolve(SaveFolderClaim.SAVES_LOCK_FILE));
        boolean madeReadOnly = true;
        for (Path lockFile : readOnly) {
            Files.createFile(lockFile);
            madeReadOnly &= lockFile.toFile().setWritable(false, false);
        }
        try {
            check("fixture: in-use.lock, in-use-2.lock and saves/in-use.lock are read-only, and this program can open none for writing",
                    madeReadOnly && readOnly.stream().noneMatch(SaveSafetyCheck::opensForWriting));
            SaveFolderClaim.Outcome first = SaveFolderClaim.claim(folder);
            figure("this program's claim: " + first + "; the folder holds " + treeIn(folder));
            check("this program claims the folder by saves/in-use.lock, made writable again (CLAIMED, not UNAVAILABLE)",
                    first == SaveFolderClaim.Outcome.CLAIMED);
            check("...and the two lock files beside saves/ are left read-only, as found",
                    readOnly.subList(0, 2).stream().noneMatch(SaveSafetyCheck::opensForWriting));

            List<String> before = treeIn(folder);
            Child second = runChild("launch", root);
            childFigures("second copy", second);
            check("a second copy through the game's own start-up on that folder says it is already running (IN_USE, not UNAVAILABLE)",
                    second.exit() == 0 && second.said(STARTUP_LINE + SaveFolderClaim.Outcome.IN_USE));
            check("...and opened nothing there: no log, and the folder's files are those it had before",
                    !Files.exists(folder.resolve(GameLog.LOG_FILE)) && treeIn(folder).equals(before));
        } finally {
            SaveFolderClaim.releaseForChecks(folder);
            for (Path lockFile : readOnly) lockFile.toFile().setWritable(true, false);
        }
    }

    /**
     * 2b (REV-SAVE1-r3 P1; DS-SAVE finding 2). One writer, held: two tasks for the one slot-10 save are submitted, the first and the
     * second. The writer replaced a waiting job for the same file, so the first caller was never told; now each is written in its turn.
     */
    static void twoWriters() throws Exception {
        out.println("--- 2b. one writer, two requests for one slot: each is written in turn and each caller is told once ---");
        Path target = scratch().saveFile(SLOT);
        List<String> written = Collections.synchronizedList(new ArrayList<>());
        List<String> told = Collections.synchronizedList(new ArrayList<>());
        SaveWriter writer = new SaveWriter();
        writer.hold();
        try {
            for (String name : List.of("first", "second")) {
                writer.submit(new SaveWriter.Task() {
                    @Override public Path target() { return target; }
                    @Override public GameFiles.Result write() {
                        written.add(name);
                        return GameFiles.Result.succeeded(target);
                    }
                }, r -> told.add(name + (r != null && r.ok ? " ok" : " not ok")));
            }
            check("fixture: nothing is written while the writer is held", written.isEmpty() && writer.writes() == 0);
        } finally {
            writer.release();
        }
        writer.awaitIdle();

        figure("written: " + written + "; told: " + told + "; writes " + writer.writes() + ", most at once " + writer.mostAtOnce());
        check("both requests for the one slot are written, in the order they were asked for", written.equals(List.of("first", "second")));
        check("...and the writer counts both: two writes, never two at once", writer.writes() == 2 && writer.mostAtOnce() == 1);
        check("the first caller is told exactly once, that its save was written", Collections.frequency(told, "first ok") == 1 && !told.contains("first not ok"));
        check("the second caller is told exactly once, that its save was written", Collections.frequency(told, "second ok") == 1 && !told.contains("second not ok"));
    }

    /**
     * 6 (DS-SAVE finding 6). The city is autosaved at month 3 and played on to month 5; the exit save of Quit cannot land because another
     * thread holds slot 0's write mutex for the whole of it (the in-JVM owner of a slot: a held-open file does not refuse a swap on every
     * platform, this does). The exit save is told to the caller, which does not exit on it; the retry the quit dialog offers, once the
     * slot is free, lands. toggleQuit() is never called: it would end this JVM on success.
     */
    static void quitWithFailingSave() throws Exception {
        out.println("--- 6. quit with a failing save: the failure is returned, nothing is exited on it, and the player is not told the city is autosaved ---");
        Game g = sharedCity();
        GameFiles files = cityFiles;
        playTo(g, 3);
        g.autosave("section 6");
        g.awaitSaves();
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path history = files.historyFile(GameFiles.AUTOSAVE_SLOT);
        check("fixture: the autosave is month 3 and its history ends at 3", monthOf(auto) == 3 && lastMonthOf(history) == 3);
        playTo(g, 5);

        Path lockFile = SavePaths.canonical(files.savesDirectory().resolve("autosave.write.lock"));
        ReentrantLock mutex = writeLocks().computeIfAbsent(lockFile, ignored -> new ReentrantLock());
        CountDownLatch holding = new CountDownLatch(1), letGo = new CountDownLatch(1);
        Thread owner = new Thread(() -> {
            mutex.lock();
            try {
                holding.countDown();
                letGo.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                mutex.unlock();
            }
        }, "SaveSafetyCheck-slot-0-owner");
        owner.start();
        GameFiles.Result exit;
        String statusAfter;
        try {
            check("fixture: another thread holds slot 0's write mutex", holding.await(10, TimeUnit.SECONDS));
            exit = g.saveForQuit();
            statusAfter = g.autosaveStatus();
        } finally {
            letGo.countDown();
            owner.join(15000);
        }
        figure("the exit save: " + result(exit));
        figure("slot 0 afterwards: " + describe(auto) + ", its history's last month " + lastMonthOf(history) + "; " + listing(files, GameFiles.AUTOSAVE_SLOT));
        figure("autosaveStatus(): " + statusAfter);
        check("the exit save that could not land is returned, and it is not whole", exit != null && !exit.whole());
        check("...so the exit is not allowed on it: Game.exitAllowed is false", !Game.exitAllowed(exit));
        check("the player is not told \"" + AUTOSAVED + "\" after it", !statusAfter.equals(AUTOSAVED));
        check("...the player is told the last autosave could not be written", statusAfter.startsWith(AUTOSAVE_FAILED));
        check("the refused attempt changed no file: slot 0's city is still month 3", monthOf(auto) == 3);
        check("...and its history still ends at month 3", lastMonthOf(history) == 3);

        GameFiles.Result retry = g.saveForQuit();
        figure("the retry, the slot free: " + result(retry));
        figure("autosaveStatus(): " + g.autosaveStatus() + "; slot 0 now " + describe(auto));
        check("the retry the quit dialog offers lands whole", retry != null && retry.whole());
        check("...and the exit is allowed on it", Game.exitAllowed(retry));
        check("...and the player is told \"" + AUTOSAVED + "\"", g.autosaveStatus().equals(AUTOSAVED));
        check("...and slot 0 is the city at month 5, history and all", monthOf(auto) == 5 && lastMonthOf(history) == 5);
    }

    /** The in-JVM write mutexes by lock file, as SaveCompatibilityCheck reaches them (GameFiles.WRITE_LOCKS is private). */
    @SuppressWarnings("unchecked")
    static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception {
        var field = GameFiles.class.getDeclaredField("WRITE_LOCKS");
        field.setAccessible(true);
        return (ConcurrentMap<Path, ReentrantLock>) field.get(null);
    }

    /** What {@code body} returns while another thread holds slot 0's write mutex, as section 6 holds it: an exit's save cannot land (REV 4c). */
    static <T> T whileSlot0Held(GameFiles files, java.util.concurrent.Callable<T> body) throws Exception {
        Path lockFile = SavePaths.canonical(files.savesDirectory().resolve("autosave.write.lock"));
        ReentrantLock mutex = writeLocks().computeIfAbsent(lockFile, ignored -> new ReentrantLock());
        CountDownLatch holding = new CountDownLatch(1), letGo = new CountDownLatch(1);
        Thread owner = new Thread(() -> {
            mutex.lock();
            try {
                holding.countDown();
                letGo.await();
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            } finally {
                mutex.unlock();
            }
        }, "SaveSafetyCheck-slot-0-owner");
        owner.start();
        try {
            check("fixture: another thread holds slot 0's write mutex", holding.await(10, TimeUnit.SECONDS));
            return body.call();
        } finally {
            letGo.countDown();
            owner.join(15000);
        }
    }

    /**
     * 7 (DS-SAVE finding 7). City A is autosaved at month 5 and nothing in the player's slots keeps it: the autosave is its only copy.
     * It is kept in slot 10 (never one of the player's: the first empty slot is only read), the same game founds city B and autosaves
     * it twice - once moved the last city to the backup, twice moved it out of it - and slot 10 loads as city A at month 5. A cold
     * start has no city in play: a copy of that folder's autosave (city B) is kept in slot 10 by a game with nothing in play.
     */
    static void oneAutosavePerCity() throws Exception {
        out.println("--- 7. one autosave for every city: the autosave's only copy is kept in a numbered slot and loads ---");
        Game g = sharedCity();
        GameFiles files = cityFiles;
        String cityA = cityOf(g);
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        // The window's order (UserInterface.beforeAnotherCity): the city in play is autosaved as it stands, then the window asks. Section 6's
        // retry left slot 0 at month 5 with the inbox from before that exit's own report settled its failure notice, which no numbered
        // save then holds (REV-SVS1 #2: a copy is proved key for key, and the notices are the city's).
        playTo(g, 5);
        GameFiles.Result asItStands = g.saveBeforeAnotherCity();
        check("fixture: city A at month 5 is autosaved as it stands, as the window does before it asks", asItStands != null && asItStands.whole());
        SaveHeader only = onlyCopy(files);
        figure("city A is " + cityA + "; autosaveOnlyCopy(): " + (only == null ? "none" : "city " + only.getCityId() + " month " + only.getMonth())
                + "; first empty slot " + files.firstEmptySlot());
        check("with nothing kept, the autosave is city A's only copy, at month 5",
                only != null && cityA.equals(only.getCityId()) && only.getMonth() == 5);
        check("...and the first empty numbered slot is 1: nothing the player keeps is written", files.firstEmptySlot() == 1);
        if (only == null) return;
        GameFiles.Result kept = g.keepAutosaveIn(SLOT, only);
        figure("keepAutosaveIn(" + SLOT + "): " + result(kept));
        check("keeping the autosave in slot " + SLOT + " is a whole save", kept.whole());
        check("...and the autosave is then no longer city A's only copy", nothingToKeep(files));
        figure("slot 0 against slot " + SLOT + ": city differs at " + firstDifference(auto, files.saveFile(SLOT))
                + ", history at " + firstDifference(files.historyFile(GameFiles.AUTOSAVE_SLOT), files.historyFile(SLOT)));

        g.newGame();
        String cityB = cityOf(g);
        playTo(g, g.getMonth() + 1);
        g.autosave("section 7, B first");
        g.awaitSaves();
        g.autosave("section 7, B second");
        g.awaitSaves();
        figure("city B is " + cityB + "; slot 0 after B's two autosaves: " + describe(auto) + "; " + listing(files, GameFiles.AUTOSAVE_SLOT));
        check("fixture: city B is another city than A", !cityB.equals(cityA));
        check("fixture: slot 0 is city B after its two autosaves", cityB.equals(cityIdOf(auto)));
        Game reopened = loaded(files, SLOT);
        figure("slot " + SLOT + " loaded in a fresh game: failure " + reopened.getLoadFailure() + ", month " + reopened.getMonth());
        check("slot " + SLOT + " loads in a fresh game after B's autosaves", reopened.getLoadFailure() == null);
        check("...as city A at month 5, with city A's identity", reopened.getMonth() == 5 && cityA.equals(cityOf(reopened)));

        // A cold start: the player's autosave folder copied whole, as a player copies a save folder, and a game with no city in play.
        GameFiles cold = scratch();
        Files.createDirectories(cold.savesDirectory());
        for (Path from : List.of(auto, files.historyFile(GameFiles.AUTOSAVE_SLOT), files.mapFile(GameFiles.AUTOSAVE_SLOT)))
            if (Files.exists(from)) Files.copy(from, cold.savesDirectory().resolve(from.getFileName()));
        SaveHeader waiting = onlyCopy(cold);
        check("a cold start on the copied folder: the autosave is city B's only copy", waiting != null && cityB.equals(waiting.getCityId()));
        if (waiting == null) return;
        Game coldGame = new Game(cold);
        GameFiles.Result keptCold = coldGame.keepAutosaveIn(SLOT, waiting);
        figure("cold start, keepAutosaveIn(" + SLOT + "): " + result(keptCold) + "; month " + waiting.getMonth());
        check("...a game with no city in play keeps it in slot " + SLOT + ": a whole save", keptCold.whole());
        check("...and that game still has no city in play", !coldGame.initialized);
        Game coldReopened = loaded(cold, SLOT);
        check("...slot " + SLOT + " there loads as city B at the month the autosave held",
                coldReopened.getLoadFailure() == null && cityB.equals(cityOf(coldReopened)) && coldReopened.getMonth() == waiting.getMonth());
    }

    /**
     * 8 (DS-SAVE finding 8). The city is autosaved, then a month throws part-way after the calendar has moved (Game.failNextMonthForTest),
     * played the way a press of Next Month plays it; the close then autosaves. 8b: the same fault inside a skip of two months, which
     * latched the autosaves off already (UP6b) and kept the autosave from before the skip.
     */
    static void monthThatThrows() throws Exception {
        out.println("--- 8. a month that throws never becomes the autosave ---");
        Game g = sharedCity();
        GameFiles files = cityFiles;
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        if (!cityOf(g).equals(cityIdOf(auto)) || monthOf(auto) != g.getMonth()) {   // section 7 leaves its city autosaved as it stands: not written twice
            playTo(g, 3);
            g.autosave("section 8");
            g.awaitSaves();
        }
        int before = g.getMonth();
        Path history = files.historyFile(GameFiles.AUTOSAVE_SLOT);
        check("fixture: the autosave is month " + before + " and its history ends at it", monthOf(auto) == before && lastMonthOf(history) == before);
        g.failNextMonthForTest(() -> { throw new IllegalStateException("fault"); });
        boolean threw = false;
        try { g.toggleNextMonth(); }
        catch (IllegalStateException fault) { threw = true; }
        check("fixture: the month threw after the calendar moved on to " + (before + 1), threw && g.getMonth() == before + 1);
        GameFiles.Result close = g.saveForClose();
        figure("saveForClose(): " + result(close) + "; slot 0 after the close: " + describe(auto) + ", its history's last month " + lastMonthOf(history));
        figure("autosaveStatus(): " + g.autosaveStatus());
        // (SVS1 REV #8) It used to return no result, as if there were nothing to save; it is refused now, and REV 8 reads what it says.
        check("the close after a month that threw writes nothing: it is refused", close != null && !close.ok && close.unchanged);
        check("the part-played month never becomes the autosave: slot 0's city is still month " + before, monthOf(auto) == before);
        check("...and its history still ends at month " + before, lastMonthOf(history) == before);
        check("...and the status says autosaves are off", g.autosaveStatus().startsWith(AUTOSAVES_OFF));
        List<String> paused = new ArrayList<>();
        for (Notice n : g.getInbox().all())
            if (n.getKey().equals(PAUSED_KEY) && !n.isResolved()) paused.add(n.getTitle());
        figure("the inbox's \"" + PAUSED_KEY + "\" notices standing: " + paused);
        check("...and the inbox holds the \"" + AUTOSAVES_OFF + "\" notice", paused.contains(AUTOSAVES_OFF));

        out.println("--- 8b. the same fault inside a two-month skip keeps the autosave (control) ---");
        g.newGame();
        check("fixture: a new city turns the autosaves back on", g.autosaveStatus().equals(AUTOSAVED));
        playTo(g, 3);
        g.autosave("section 8b");
        g.awaitSaves();
        int kept = g.getMonth();
        check("fixture: the new city's autosave is month " + kept, monthOf(auto) == kept && lastMonthOf(history) == kept);
        g.failNextMonthForTest(() -> { throw new IllegalStateException("fault"); });
        int completed = g.simulateMonths(2);
        GameFiles.Result skipClose = g.saveForClose();
        figure("the skip completed " + completed + " months, stopped at month " + g.getMonth() + "; slot 0 " + describe(auto));
        figure("autosaveStatus(): " + g.autosaveStatus());
        check("a skip that stopped inside a month keeps the autosave from before it: slot 0 is still month " + kept, monthOf(auto) == kept);
        figure("the close after it: " + (skipClose == null ? "null" : skipClose.message()));
        check("...and the close after it writes nothing, and is refused for good saying the months after the skip's start are not saved",
                skipClose != null && !skipClose.whole() && !skipClose.tryAgainHelps
                        && skipClose.message().startsWith(Game.AUTOSAVES_OFF_SINCE_A_SKIP_STOPPED));
        check("...and the status does not say \"" + AUTOSAVED + "\"", !g.autosaveStatus().equals(AUTOSAVED));
    }

    /**
     * REV 2 (REV-SVS1 #2). The city is saved to slot 10 and autosaved as it stands (the control: a copy is a copy, so the window does
     * not ask too often); then the sales tax is moved with the clock paused, as Policy > Taxes moves it, and another city is asked for,
     * which autosaves first. Slot 10 is the same city at the same month without the edit. Then slot 10 is a later month of another branch
     * (slot 10 loaded, played a month, saved), then a whole copy again whose history a sync program holds so it cannot be read just now.
     */
    static void rev2() throws Exception {
        out.println("--- REV 2. a numbered slot keeps the autosave's city only when it holds it whole, as the autosave does ---");
        Game g = cityAutosaving();
        GameFiles files = cityFiles;
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path kept = files.saveFile(SLOT);
        GameFiles.Result saved = g.saveGame(SLOT, "rev 2");
        GameFiles.Result asItStands = g.saveBeforeAnotherCity();
        figure("slot " + SLOT + ": " + result(saved) + "; then the autosave: " + result(asItStands));
        check("fixture: the city is saved to slot " + SLOT + " and then autosaved as it stands, both whole",
                saved.whole() && asItStands != null && asItStands.whole());
        check("control: an autosave with nothing changed since the numbered save is kept there, so the window has nothing to ask", nothingToKeep(files));

        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        double was = tax.getSalesTaxRate();
        tax.setSalesTaxRate(was + 0.01);
        GameFiles.Result edited = g.saveBeforeAnotherCity();
        SaveHeader only = onlyCopy(files);
        figure("sales tax " + was + " -> " + tax.getSalesTaxRate() + " at month " + g.getMonth() + "; the autosave: " + result(edited)
                + "; slot 0 month " + monthOf(auto) + ", slot " + SLOT + " month " + monthOf(kept)
                + "; autosaveOnlyCopy(): " + (only == null ? "none" : "city " + only.getCityId() + " month " + only.getMonth()));
        check("fixture: the tax moved with the clock paused, and the autosave holds it at the month slot " + SLOT + " has",
                tax.getSalesTaxRate() != was && edited != null && edited.whole() && monthOf(auto) == monthOf(kept));
        check("a tax moved while paused after the numbered save: the autosave is the only copy of it, and the window is told",
                only != null && cityOf(g).equals(only.getCityId()));

        Game branch = loaded(files, SLOT);
        playTo(branch, branch.getMonth() + 1);
        GameFiles.Result later = branch.saveGame(SLOT, "rev 2 branch");
        SaveHeader divergent = onlyCopy(files);
        figure("slot " + SLOT + " loaded, played to month " + branch.getMonth() + " without the edit and saved: " + result(later)
                + "; autosaveOnlyCopy(): " + (divergent == null ? "none" : "month " + divergent.getMonth()));
        check("fixture: slot " + SLOT + " is the same city a month later on another branch", later.whole()
                && cityOf(g).equals(cityIdOf(kept)) && monthOf(kept) == monthOf(auto) + 1);
        check("a later month of another branch does not keep the autosave's edit: the window is told", divergent != null);

        GameFiles.Result again = g.saveGame(SLOT, "rev 2 again");
        check("control: slot " + SLOT + " saved again as the city stands is a copy of the autosave", again.whole() && nothingToKeep(files));
        try (AutoCloseable held = holdLikeSync(files.historyFile(SLOT))) {
            boolean premise = !readable(files.historyFile(SLOT));
            if (skipped(premise, "REV 2's held history")) return;
            SaveHeader unloadable = onlyCopy(files);
            figure("slot " + SLOT + "'s history held by another program: readable " + !premise
                    + "; autosaveOnlyCopy(): " + (unloadable == null ? "none" : "month " + unloadable.getMonth()));
            check("fixture: slot " + SLOT + "'s history cannot be read while another program holds it", premise);
            check("a slot whose history cannot be read just now is not a copy: the window is told", unloadable != null);
        }
    }

    /**
     * REV 3 (REV-SVS1 #3). 3a: the autosave is held by a sync program while the window asks. 3c: the city's own autosave while it is
     * held, then once it is free. 3b: a sync program puts another city's autosave (another folder's, whole) in slot 0, and the city in
     * play autosaves twice - once moved the last city to the backup, twice moved it out of it - and its close then tries again.
     */
    static void rev3() throws Exception {
        out.println("--- REV 3a. an autosave that cannot be read just now is not 'nothing to keep' ---");
        Game g = cityAutosaving();
        GameFiles files = cityFiles;
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path bak = auto.resolveSibling(auto.getFileName() + ".bak");
        g.autosave("rev 3");
        g.awaitSaves();
        String whole = hashOf(auto);
        String listed = listing(files, GameFiles.AUTOSAVE_SLOT);
        boolean held3;
        try (AutoCloseable held = holdLikeSync(auto)) {
            held3 = !skipped(!readable(auto), "REV 3a and 3c");
            if (held3) rev3Held(g, files, auto, listed);
        }
        if (held3) {
            figure("slot 0 once free: " + listing(files, GameFiles.AUTOSAVE_SLOT) + "; city " + (whole.equals(hashOf(auto)) ? "as it was" : "changed"));
            check("...nothing of slot 0 was rotated or replaced: its files and its city are as they were",
                    listed.equals(listing(files, GameFiles.AUTOSAVE_SLOT)) && whole.equals(hashOf(auto)));
        }
        playTo(g, g.getMonth() + 1);
        g.autosave("rev 3c, free");
        g.awaitSaves();
        check("...the next autosave, once the file is free, lands: slot 0 is this city's month " + g.getMonth(),
                monthOf(auto) == g.getMonth() && cityOf(g).equals(cityIdOf(auto)) && g.autosaveStatus().equals(AUTOSAVED));
        rev3b(g, files, auto, bak);
    }

    /** REV 3a and 3c, while the autosave is held. */
    static void rev3Held(Game g, GameFiles files, Path auto, String listed) throws Exception {
        check("fixture: the autosave cannot be read while another program holds it", !readable(auto));
        boolean nothing = nothingToKeep(files);
        figure("autosave held: autosaveOnlyCopy() says nothing to keep: " + nothing);
        check("the autosave held by another program is not read as nothing to keep", !nothing);
        String why = files.autosaveOnlyCopy().unreadable();
        figure("autosaveOnlyCopy().unreadable(): " + why);
        check("...the window is told it could not be read just now, in the model's words", GameFiles.AUTOSAVE_UNREADABLE.equals(why));

        out.println("--- REV 3c. the city's autosave over an autosave it cannot read is refused, and the next one lands ---");
        g.autosave("rev 3c, held");
        g.awaitSaves();
        figure("autosave while held: " + g.autosaveStatus() + "; slot 0 " + listing(files, GameFiles.AUTOSAVE_SLOT) + " (was " + listed + ")");
        check("...the status says the last autosave could not be written", g.autosaveStatus().startsWith(AUTOSAVE_FAILED));
    }

    /** REV 3b: another city put in slot 0 by a sync, and two autosaves of the city in play over it, then its close. */
    static void rev3b(Game g, GameFiles files, Path auto, Path bak) throws Exception {
        out.println("--- REV 3b. another city put in the autosave from outside this game is never written over ---");
        GameFiles other = otherCity();
        String otherId = cityIdOf(other.saveFile(GameFiles.AUTOSAVE_SLOT));
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, files, GameFiles.AUTOSAVE_SLOT);
        String theirs = hashOf(auto);
        String theirBackup = hashOf(bak);
        check("fixture: slot 0 holds another city, put there by a sync", otherId != null && otherId.equals(cityIdOf(auto)) && !otherId.equals(cityOf(g)));
        playTo(g, g.getMonth() + 1);
        g.autosave("rev 3b first");
        g.awaitSaves();
        String afterFirst = describe(auto) + "; backup " + describe(bak);
        g.autosave("rev 3b second");
        g.awaitSaves();
        figure("after one autosave: slot 0 " + afterFirst);
        figure("after two: slot 0 " + describe(auto) + "; backup " + describe(bak));
        figure("autosaveStatus(): " + g.autosaveStatus());
        check("two autosaves later the other city is in slot 0, byte for byte", theirs.equals(hashOf(auto)));
        check("...and slot 0's backup is as it was", theirBackup.equals(hashOf(bak)));
        check("...and the status says autosaves are off", g.autosaveStatus().startsWith(AUTOSAVES_OFF));
        List<String> paused = new ArrayList<>();
        for (Notice n : g.getInbox().all())
            if (n.getKey().equals(PAUSED_KEY) && !n.isResolved()) paused.add(n.getTitle());
        check("...and the inbox holds the \"" + AUTOSAVES_OFF + "\" notice", paused.contains(AUTOSAVES_OFF));
        GameFiles.Result close = g.saveForClose();
        figure("saveForClose(): " + result(close));
        check("the close tries the autosave, is refused, and does not let the window go", close != null && !Game.exitAllowed(close));
        check("...and the other city is still in slot 0", theirs.equals(hashOf(auto)));
    }

    /**
     * REV 3d (REV-SVS1 round 2 #1). The window asks about slot 0 before New city (Game.autosaveToKeep), then an older build writes
     * another city there while the founding screen is up (the test writes the file, as REV 3b does); the new city is founded and
     * autosaved twice. Only the generation asked about may be replaced: founding used to read slot 0 afresh and take whatever it held.
     */
    static void rev3d() throws Exception {
        out.println("--- REV 3d. a new city's autosaves replace only the generation the window asked about ---");
        Game g = autosavedNewCity("rev 3d");
        GameFiles files = cityFiles;
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path bak = auto.resolveSibling(auto.getFileName() + ".bak");
        GameFiles.AutosaveToKeep asked = g.autosaveToKeep();
        check("fixture: the window asks about slot 0 as this game wrote it", asked.generation() != null && asked.generation().equals(tokenOf(auto)));
        GameFiles other = otherCity();
        String otherId = cityIdOf(other.saveFile(GameFiles.AUTOSAVE_SLOT));
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, files, GameFiles.AUTOSAVE_SLOT);
        String theirs = hashOf(auto), theirBackup = hashOf(bak);
        check("fixture: while the founding screen is up, another build puts another city in slot 0",
                otherId != null && otherId.equals(cityIdOf(auto)) && !otherId.equals(cityOf(g)));
        g.newGame();
        playTo(g, g.getMonth() + 1);
        g.autosave("rev 3d first");
        g.awaitSaves();
        g.autosave("rev 3d second");
        g.awaitSaves();
        figure("after the new city's two autosaves: slot 0 " + describe(auto) + "; backup " + describe(bak) + "; " + g.autosaveStatus());
        check("REV 3d: two autosaves of the new city later the city put there after the ask is in slot 0, byte for byte", theirs.equals(hashOf(auto)));
        check("...and slot 0's backup is as it was", theirBackup.equals(hashOf(bak)));
        check("...and the status says autosaves are off", g.autosaveStatus().startsWith(AUTOSAVES_OFF));
    }

    /**
     * REV 3f and 3g (REV-SVS1 round 2, the game's own slot 0: guards that a tokenless autosave of the city in play and a save of slot 0 by hand stay replaceable). A city autosaved, its token then taken out of slot 0's city file
     * (SAVE1's "missing city token"), and the autosave loaded and played on: its autosaves replace the write it was loaded from (3f).
     * The same game saves slot 0 by hand (Game.saveGame), then autosaves: that is its own write too (3g).
     */
    static void rev3f() throws Exception {
        out.println("--- REV 3f. the autosave loaded with no token is replaced by its own city's autosaves ---");
        GameFiles k = scratch();
        Game first = found(k);
        playTo(first, 2);
        first.autosave("rev 3f");
        first.awaitSaves();
        Path auto = k.saveFile(GameFiles.AUTOSAVE_SLOT);
        JsonObject city = parsed(auto);
        city.remove("savePairToken");
        Files.writeString(auto, city.toString());
        Game g = loaded(k, GameFiles.AUTOSAVE_SLOT);
        check("fixture: the autosave loaded holds its city but no token", g.getLoadFailure() == null && tokenOf(auto) == null
                && cityOf(g).equals(cityIdOf(auto)));
        playTo(g, g.getMonth() + 1);
        g.autosave("rev 3f");
        g.awaitSaves();
        figure("after the loaded city's autosave: slot 0 " + describe(auto) + "; " + g.autosaveStatus());
        check("REV 3f: the autosave it was loaded from, with no token, is replaced: slot 0 is this city at month " + g.getMonth(),
                monthOf(auto) == g.getMonth() && tokenOf(auto) != null && cityOf(g).equals(cityIdOf(auto)));

        out.println("--- REV 3g. a save of slot 0 by hand is this game's own write: its next autosave replaces it ---");
        GameFiles.Result own = g.saveGame(GameFiles.AUTOSAVE_SLOT, "rev 3g");
        check("fixture: the game saves slot 0 by hand", own.ok && tokenOf(auto) != null);
        playTo(g, g.getMonth() + 1);
        g.autosave("rev 3g");
        g.awaitSaves();
        figure("after the autosave: slot 0 " + describe(auto) + "; " + g.autosaveStatus());
        check("REV 3g: the next autosave replaces the game's own save of slot 0: slot 0 is this city at month " + g.getMonth(),
                monthOf(auto) == g.getMonth() && cityOf(g).equals(cityIdOf(auto)));
    }

    /**
     * REV 3h (REV-SVS1 round 2, the unreadable card). A damaged autosave: the window asks and the player says Replace it, and the
     * next city's autosaves replace that file. The control: the same ask, then another build writes another city over the damaged
     * file before the founding; that one still pauses the autosaves.
     */
    static void rev3h() throws Exception {
        out.println("--- REV 3h. Replace it on an autosave that cannot be read lets the next city's autosaves replace that file ---");
        GameFiles k = scratch();
        Game g = new Game(k);
        Path auto = k.saveFile(GameFiles.AUTOSAVE_SLOT);
        Files.createDirectories(k.savesDirectory());
        Files.writeString(auto, "{ \"month\": 7, damaged");
        GameFiles.AutosaveToKeep asked = g.autosaveToKeep();
        check("fixture: the window is told the autosave could not be read", GameFiles.AUTOSAVE_UNREADABLE.equals(asked.unreadable()));
        g.newGame();
        playTo(g, 1);
        g.autosave("rev 3h");
        g.awaitSaves();
        figure("Replace it, then the new city's autosave: slot 0 " + describe(auto) + "; " + g.autosaveStatus());
        check("REV 3h: the next city's autosave replaces the damaged file the player let go: slot 0 is the new city",
                cityOf(g).equals(cityIdOf(auto)) && monthOf(auto) == g.getMonth());

        Files.writeString(auto, "{ \"month\": 9, damaged again");
        GameFiles.AutosaveToKeep askedAgain = g.autosaveToKeep();
        GameFiles other = otherCity();
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, k, GameFiles.AUTOSAVE_SLOT);
        String theirs = hashOf(auto);
        check("fixture: asked about a damaged autosave, which another build then replaces with another city",
                GameFiles.AUTOSAVE_UNREADABLE.equals(askedAgain.unreadable()) && !cityOf(g).equals(cityIdOf(auto)) && cityIdOf(auto) != null);
        g.newGame();
        playTo(g, 1);
        g.autosave("rev 3h, control");
        g.awaitSaves();
        figure("control: slot 0 " + describe(auto) + "; " + g.autosaveStatus());
        check("control: the city put there after the ask is not written over, and the autosaves pause",
                theirs.equals(hashOf(auto)) && g.autosaveStatus().startsWith(AUTOSAVES_OFF));
    }

    /**
     * REV 4 (REV-SVS1 #4). A folder whose autosave is the other city's only copy, with an old build's single save beside it (imported
     * into Slot 1 once and since deleted), and a game with no city in play: the window is shown the autosave, then a sync fills slot 10
     * (4a), or a sync replaces the autosave with another city (4b), before Keep.
     */
    static void rev4() throws Exception {
        out.println("--- REV 4a. Keep writes only to a slot still empty, and its throwaway game brings no old save over ---");
        GameFiles other = otherCity();
        Game g = sharedCity();
        if (!Files.exists(cityFiles.saveFile(SLOT))) g.saveGame(SLOT, "rev 4");
        GameFiles k = scratch();
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, k, GameFiles.AUTOSAVE_SLOT);
        copyOver(cityFiles.saveFile(SLOT), k.legacyFlatSave());
        Game cold = new Game(k);
        SaveHeader shown = onlyCopy(k);
        String otherId = cityIdOf(other.saveFile(GameFiles.AUTOSAVE_SLOT));
        check("fixture: the window is shown the other city as the autosave's only copy, Slot 1 is empty and slot " + SLOT + " is free",
                shown != null && otherId.equals(shown.getCityId()) && k.slotIsEmpty(1) && k.slotIsEmpty(SLOT));
        if (shown == null) return;
        syncSlot(cityFiles, SLOT, k, SLOT);
        String filled = hashOf(k.saveFile(SLOT));
        GameFiles.Result kept = cold.keepAutosaveIn(SLOT, shown);
        figure("keepAutosaveIn(" + SLOT + ") after a sync filled it: " + result(kept) + "; slot " + SLOT + " " + describe(k.saveFile(SLOT)));
        figure("Slot 1 after Keep: " + (k.slotIsEmpty(1) ? "empty" : describe(k.saveFile(1))));
        check("Keep into a slot filled since the window asked is refused, and says so", !kept.ok && kept.message().contains("no longer empty"));
        check("...and that slot's city is as the sync left it, byte for byte", filled.equals(hashOf(k.saveFile(SLOT))));
        check("Keep's throwaway game brings no old single save into Slot 1", k.slotIsEmpty(1));

        out.println("--- REV 4b. Keep saves only the autosave the player was shown ---");
        GameFiles k2 = scratch();
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, k2, GameFiles.AUTOSAVE_SLOT);
        Game cold2 = new Game(k2);
        SaveHeader shown2 = onlyCopy(k2);
        syncSlot(cityFiles, SLOT, k2, GameFiles.AUTOSAVE_SLOT);
        check("fixture: shown the other city, the autosave then holds another", shown2 != null && otherId.equals(shown2.getCityId())
                && !otherId.equals(cityIdOf(k2.saveFile(GameFiles.AUTOSAVE_SLOT))));
        if (shown2 == null) return;
        GameFiles.Result kept2 = cold2.keepAutosaveIn(SLOT, shown2);
        figure("keepAutosaveIn(" + SLOT + ") after the autosave changed: " + result(kept2) + "; slot " + SLOT + " "
                + (k2.slotIsEmpty(SLOT) ? "empty" : describe(k2.saveFile(SLOT))));
        check("Keep after the autosave changed is refused, and says so", !kept2.ok && kept2.message().contains("changed since you were asked"));
        check("...and slot " + SLOT + " is still empty: no other city was kept as the one shown", k2.slotIsEmpty(SLOT));
    }

    /**
     * REV 4c (REV-SVS1 round 2 #3). A city autosaved, its only copy, then a tax moved while paused; New city's switch save fails
     * (another thread holds slot 0's write mutex, as in section 6), the player leaves without saving and keeps the autosave shown.
     * The autosave is the same city at the same month as the city in play, which Keep used to write as it stands, the edit and all.
     */
    static void rev4c() throws Exception {
        out.println("--- REV 4c. Keep keeps the autosave the player was shown, not the paused edit a failed switch save never wrote ---");
        GameFiles k = scratch();
        Game g = found(k);
        playTo(g, 2);
        g.autosave("rev 4c");
        g.awaitSaves();
        Path auto = k.saveFile(GameFiles.AUTOSAVE_SLOT);
        String autosaved = hashOf(auto);
        TaxPolicy tax = g.getEconomyManager().getTaxPolicy();
        double was = tax.getSalesTaxRate();
        tax.setSalesTaxRate(was + 0.01);
        GameFiles.Result switched = whileSlot0Held(k, g::saveBeforeAnotherCity);
        figure("the switch's save: " + result(switched) + "; slot 0 " + describe(auto));
        check("fixture: the switch's save of the edit fails, and slot 0 is the autosave as it was",
                switched != null && !Game.exitAllowed(switched) && autosaved.equals(hashOf(auto)));
        SaveHeader shown = onlyCopy(k);
        check("fixture: Leave without saving shows the autosave as this city's only copy, at the month in play",
                shown != null && cityOf(g).equals(shown.getCityId()) && shown.getMonth() == g.getMonth() && k.slotIsEmpty(SLOT));
        if (shown == null) return;
        GameFiles.Result kept = g.keepAutosaveIn(SLOT, shown);
        Game reopened = loaded(k, SLOT);
        double keptTax = reopened.getEconomyManager().getTaxPolicy().getSalesTaxRate();
        boolean keptWhole = nothingToKeep(k);
        figure("keepAutosaveIn(" + SLOT + "): " + result(kept) + "; slot " + SLOT + " sales tax " + keptTax + " (shown " + was + ", edited " + tax.getSalesTaxRate()
                + "); the autosave then " + (keptWhole ? "kept whole" : "still the only copy"));
        check("Keep after a failed switch save is a whole save", kept.whole());
        check("REV 4c: slot " + SLOT + " holds the autosave the player was shown: its sales tax as shown, not the paused edit",
                reopened.getLoadFailure() == null && keptTax == was);
        check("...and the autosave is then no longer the city's only copy: slot " + SLOT + " keeps it whole", keptWhole);
        check("...and the city in play keeps its edit", tax.getSalesTaxRate() == was + 0.01);
    }

    /**
     * REV 16 (REV-SVS1 #16). Two recorded months, each a month file and a history (both histories to one file), are handed to the
     * shared writer while it is held. The month's second write waits inside its write until the backlog has been read with the
     * month's first landed, and the next month's first write waits until it has been read with the first month all landed.
     */
    static void rev16() throws Exception {
        out.println("--- REV 16. the recording's backlog counts recorded months in the writer's hands, a month's two writes as one ---");
        Game g = sharedCity();
        Path folder = cityFiles.recordingsDirectory().resolve("rev16");
        CountDownLatch firstMonthSecondWriting = new CountDownLatch(1), firstMonthSecondMayLand = new CountDownLatch(1);
        CountDownLatch secondMonthFirstWriting = new CountDownLatch(1), secondMonthFirstMayLand = new CountDownLatch(1);
        SaveWriter writer = SaveWriter.shared();
        writer.awaitIdle();
        int before = g.recordingBacklog();
        int queued;
        boolean twoMonths;
        writer.hold();
        try {
            Game.RecordedMonth first = g.submitRecording(0, recordingWrite(folder.resolve("month-1.json"), null, null), null);
            Game.RecordedMonth firstAgain = g.submitRecording(0,
                    recordingWrite(folder.resolve("history.json"), firstMonthSecondWriting, firstMonthSecondMayLand), first);
            Game.RecordedMonth second = g.submitRecording(0,
                    recordingWrite(folder.resolve("month-2.json"), secondMonthFirstWriting, secondMonthFirstMayLand), null);
            Game.RecordedMonth secondAgain = g.submitRecording(0, recordingWrite(folder.resolve("history.json"), null, null), second);
            twoMonths = first == firstAgain && second == secondAgain && first != second;
            queued = g.recordingBacklog();
        } finally {
            writer.release();
        }
        boolean halfWritten = firstMonthSecondWriting.await(CHILD_SECONDS, TimeUnit.SECONDS);
        int firstHalfLanded = g.recordingBacklog();
        firstMonthSecondMayLand.countDown();
        boolean nextWriting = secondMonthFirstWriting.await(CHILD_SECONDS, TimeUnit.SECONDS);
        int firstMonthLanded = g.recordingBacklog();
        secondMonthFirstMayLand.countDown();
        writer.awaitIdle();
        int bothLanded = g.recordingBacklog();
        figure("backlog before " + before + ", two months queued " + queued + ", the first month's first write landed " + firstHalfLanded
                + ", the first month landed " + firstMonthLanded + ", both landed " + bothLanded + " (RECORD_BACKLOG " + Game.RECORD_BACKLOG + ")");
        check("fixture: nothing of the recording is in the writer's hands before", before == 0);
        check("fixture: each month's second write joins its own month, and the two months are two", twoMonths);
        check("two recorded months of two writes each behind a held writer: the backlog is 2", queued == 2);
        check("...still 2 once the first month's file has landed and its history is being written", halfWritten && firstHalfLanded == 2);
        check("...1 once both of the first month's writes have landed", nextWriting && firstMonthLanded == 1);
        check("...0 once both months have landed", bothLanded == 0);
    }

    /** A recording write that lands at once, or ({@code writing} and {@code mayLand} given) says it is writing and waits to land. */
    private static SaveWriter.Task recordingWrite(Path target, CountDownLatch writing, CountDownLatch mayLand) {
        return new SaveWriter.Task() {
            @Override public Path target() { return target; }
            @Override public GameFiles.Result write() {
                if (writing != null) {
                    writing.countDown();
                    try { mayLand.await(CHILD_SECONDS, TimeUnit.SECONDS); }
                    catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                return GameFiles.Result.succeeded(target);
            }
        };
    }

    /**
     * REV 19 (REV-SVS1 #19). The window shows the shared city; a sync has put the other city (another money) in its autosave and slot
     * 10 holds a city, so Keep's throwaway game loads the other city and the keep is refused - the player then cancels.
     */
    static void rev19() throws Exception {
        out.println("--- REV 19. a Keep of another city's autosave leaves the window writing the money of the city in play ---");
        Game g = sharedCity();
        GameFiles other = otherCity();
        if (!Files.exists(cityFiles.saveFile(SLOT))) g.saveGame(SLOT, "rev 19");
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, cityFiles, GameFiles.AUTOSAVE_SLOT);
        Currency.use(g.getCurrency());
        String mine = Currency.writing().code();
        SaveHeader shown = onlyCopy(cityFiles);
        check("fixture: the window writes the city in play's money, not the other city's, and is shown the other city",
                !mine.equals(OTHER_MONEY.code()) && shown != null && !cityOf(g).equals(shown.getCityId()));
        if (shown == null) return;
        GameFiles.Result kept = g.keepAutosaveIn(SLOT, shown);
        figure("keepAutosaveIn(" + SLOT + "): " + result(kept) + "; the window writes " + Currency.writing().code() + " (the city in play's: " + mine + ")");
        check("after Keep's throwaway game loaded the other city, the window still writes the city in play's money",
                Currency.writing().code().equals(mine));
    }

    /**
     * REV 6 (REV-SVS1 #6). A slot whose city this build refuses though its pairing is whole, as a newer build sharing the folder
     * leaves it: the city saved to slot 10 by this build (it loads), then saved there by a build one save format up (the same writer,
     * stamped as that build stamps), which moves this build's copy into the backup. This build's next save into the slot is refused at
     * the city's rename, as a sync program or a scan holding the city refuses it on Windows (GameFiles.swapHeldForChecks). The backup
     * must still be this build's copy, and load: before the mend it was replaced by the newer build's city ahead of the rename.
     */
    static void rev6() throws Exception {
        out.println("--- REV 6. a save refused at the city's rename leaves the slot's backup as it was, and the backup still loads ---");
        Game g = sharedCity();
        g.awaitSaves();
        GameFiles files = cityFiles;
        Path save = files.saveFile(SLOT), bak = save.resolveSibling(save.getFileName() + ".bak");
        GameFiles.Result ours = g.saveGame(SLOT, "rev 6");
        String loadable = hashOf(save);
        int month = monthOf(save);
        SaveWriter.Job job = g.prepareSaveForChecks(SLOT, "rev 6, a newer build");
        job.data().stamp("0.99.0", GameVersion.SAVE_FORMAT + 1, System.currentTimeMillis());
        GameFiles.Result theirs = job.write();
        String newer = hashOf(save);
        String refusal = loaded(files, SLOT).getLoadFailure();
        figure("slot " + SLOT + " by this build: " + result(ours) + "; then by a build at format " + (GameVersion.SAVE_FORMAT + 1) + ": "
                + result(theirs) + "; this build's load of it: " + refusal + "; the backup is this build's copy: " + loadable.equals(hashOf(bak)));
        check("fixture: this build refuses the newer build's city in slot " + SLOT + ", and the slot's backup is this build's copy of month " + month,
                ours.whole() && theirs.whole() && refusal != null && !newer.equals(loadable) && loadable.equals(hashOf(bak)));

        Path held = SavePaths.canonical(save);
        GameFiles.Result blocked;
        GameFiles.swapHeldForChecks = file -> SavePaths.canonical(file).equals(held);
        try { blocked = g.saveGame(SLOT, "rev 6, held"); }
        finally { GameFiles.swapHeldForChecks = null; }
        figure("this build's save while the city is held at its rename: " + result(blocked) + "; slot " + SLOT + "'s city is the newer build's: "
                + newer.equals(hashOf(save)) + "; the backup: " + (loadable.equals(hashOf(bak)) ? "this build's copy" : newer.equals(hashOf(bak))
                ? "the newer build's city" : hashOf(bak)));
        check("fixture: the save is refused at the city's rename, and slot " + SLOT + "'s city is still the newer build's", !blocked.ok && newer.equals(hashOf(save)));
        check("a save refused at the city's rename leaves the slot's backup as it was: this build's copy", loadable.equals(hashOf(bak)));

        GameFiles copy = scratch();
        Files.createDirectories(copy.savesDirectory());
        for (Path member : List.of(files.saveFile(SLOT), files.historyFile(SLOT), files.mapFile(SLOT)))
            copyOver(member.resolveSibling(member.getFileName() + ".bak"), copy.savesDirectory().resolve(member.getFileName()));
        Game back = loaded(copy, SLOT);
        figure("the backup's three files loaded as a slot of their own: " + (back.getLoadFailure() == null ? "month " + back.getMonth() : back.getLoadFailure()));
        check("...and the backup still loads, at month " + month, back.getLoadFailure() == null && back.getMonth() == month);
        rev6b();
        rev6c();
    }

    /** The slot's three backup files' hashes: its city's, its map's and its history's. */
    static List<String> backupTrio(GameFiles files, int slot) {
        List<String> trio = new ArrayList<>();
        for (Path member : List.of(files.saveFile(slot), files.mapFile(slot), files.historyFile(slot)))
            trio.add(hashOf(member.resolveSibling(member.getFileName() + ".bak")));
        return trio;
    }

    /** REV 6's slot made again: this build saves the shared city, then a build one save format up saves over it. The backup trio that loads. */
    static List<String> newerOverOurs(Game g, String label) {
        Path save = cityFiles.saveFile(SLOT);
        GameFiles.Result ours = g.saveGame(SLOT, label);
        String loadable = hashOf(save);
        SaveWriter.Job job = g.prepareSaveForChecks(SLOT, label + ", a newer build");
        job.data().stamp("0.99.0", GameVersion.SAVE_FORMAT + 1, System.currentTimeMillis());
        GameFiles.Result theirs = job.write();
        check("fixture: " + label + ": a build at format " + (GameVersion.SAVE_FORMAT + 1) + " saved over this build's copy of slot " + SLOT
                + ", which became the slot's backup", ours.whole() && theirs.whole() && !loadable.equals(hashOf(save))
                && loadable.equals(hashOf(save.resolveSibling(save.getFileName() + ".bak"))));
        return backupTrio(cityFiles, SLOT);
    }

    /**
     * REV 6b (REV-SVS1 round 2 #6). REV 6's slot, and this build's next save into it cannot write its city's .tmp, as a full disk or
     * an antivirus that blocks a new file refuses it (a folder stands where the .tmp goes). The history is written after it all the
     * same (SAVE1's partial-save law); before the mend its swap installed the newer build's city as the backup, and nothing put back
     * the backup that loaded.
     */
    static void rev6b() throws Exception {
        out.println("--- REV 6b. a save whose city's .tmp cannot be written leaves the slot's backup as it was, though its history is written ---");
        Game g = sharedCity();
        List<String> loadable = newerOverOurs(g, "rev 6b");
        Path save = cityFiles.saveFile(SLOT), history = cityFiles.historyFile(SLOT);
        String newer = hashOf(save), historyBefore = hashOf(history);
        Path tmp = save.resolveSibling(save.getFileName() + ".tmp");
        Files.createDirectories(tmp);
        Files.writeString(tmp.resolve("held"), "held");
        GameFiles.Result blocked;
        try { blocked = g.saveGame(SLOT, "rev 6b, the city's .tmp blocked"); }
        finally { Files.deleteIfExists(tmp.resolve("held")); Files.deleteIfExists(tmp); }
        List<String> after = backupTrio(cityFiles, SLOT);
        figure("this build's save with the city's .tmp blocked: " + result(blocked) + "; the history written: " + !historyBefore.equals(hashOf(history))
                + "; the backup trio: " + (loadable.equals(after) ? "this build's copy, whole" : after.get(0).equals(newer) ? "the newer build's city" : after));
        check("fixture: the city's .tmp could not be written, slot " + SLOT + "'s city is still the newer build's, and its history was written",
                !blocked.ok && !blocked.unchanged && newer.equals(hashOf(save)) && !historyBefore.equals(hashOf(history)));
        check("REV 6b: a save whose city's .tmp could not be written leaves the slot's backup trio whole as it was: this build's copy", loadable.equals(after));
    }

    /**
     * REV 6c (REV-SVS1 round 2 #7). REV 6's slot, and this build's save into it stopped while its city's rename is tried again (the
     * city held, GameFiles.swapHeldForChecks), after the newer build's city became the backup: the slot's folder is copied as a crash,
     * a power cut or Quit without saving (System.exit) leaves it there. The copy's next write runs recovery where the game runs it
     * (SavedBackups.recover under the slot's write lock, GameFiles.writeLocked); before the mend nothing pointed at the backup kept aside.
     */
    static void rev6c() throws Exception {
        out.println("--- REV 6c. a save stopped between installing the backup and its city's rename: the next start puts the backup back ---");
        Game g = sharedCity();
        List<String> loadable = newerOverOurs(g, "rev 6c");
        Path save = cityFiles.saveFile(SLOT), held = SavePaths.canonical(save);
        String newer = hashOf(save);
        GameFiles crashed = scratch();
        Path from = cityFiles.savesDirectory(), to = crashed.savesDirectory();
        List<String> atStop = new ArrayList<>();
        List<String> uncopied = new ArrayList<>();
        GameFiles.swapHeldForChecks = file -> SavePaths.canonical(file).equals(held);
        GameFiles.onSwapRefused = tries -> {
            if (tries != 1) return;
            atStop.addAll(backupTrio(cityFiles, SLOT));
            try (var walk = Files.walk(from)) {
                for (Path p : walk.toList()) {
                    Path dest = to.resolve(from.relativize(p).toString());
                    if (Files.isDirectory(p)) Files.createDirectories(dest);
                    else if (!p.getFileName().toString().endsWith(".lock")) Files.copy(p, dest, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) { uncopied.add(e.toString()); }
        };
        GameFiles.Result stopped;
        try { stopped = g.saveGame(SLOT, "rev 6c, stopped at the rename"); }
        finally { GameFiles.swapHeldForChecks = null; GameFiles.onSwapRefused = null; }
        figure("this build's save, its city held at the rename: " + result(stopped) + "; the folder copied at its first retry: "
                + (uncopied.isEmpty() ? "whole" : uncopied) + "; the backup then: " + (atStop.isEmpty() ? "not reached"
                : atStop.get(0).equals(newer) ? "the newer build's city" : loadable.equals(atStop) ? "this build's copy" : atStop));
        check("fixture: the save was stopped while its city's rename was tried again, the newer build's city already the slot's backup",
                uncopied.isEmpty() && !atStop.isEmpty() && newer.equals(atStop.get(0)) && newer.equals(hashOf(crashed.saveFile(SLOT))));
        crashed.withWriteLock(crashed.saveFile(SLOT), () -> GameFiles.Result.failed(crashed.saveFile(SLOT), "recovery only"));
        List<String> recovered = backupTrio(crashed, SLOT);
        figure("the stopped folder's backup trio after the next start's recovery: " + (loadable.equals(recovered) ? "this build's copy, whole"
                : recovered.get(0).equals(newer) ? "the newer build's city" : recovered));
        check("REV 6c: the next start's recovery puts the slot's backup trio back as it was before the stopped save: this build's copy",
                loadable.equals(recovered));
    }

    /** What autosaveStatus() says after an autosave that saved the city but not its history (SVS1 REV #18). */
    static final String HISTORY_NOT_AUTOSAVED = "The last autosave saved the city, but not its history";

    /** A new city in the shared game, played to month 2 and autosaved there: REV 8, 10 and 18 begin from it. */
    static Game autosavedNewCity(String section) {
        Game g = sharedCity();
        g.newGame();
        playTo(g, 2);
        g.autosave(section);
        g.awaitSaves();
        return g;
    }

    /**
     * REV 8 (REV-SVS1 #8). A month throws part-way, played as a press of Next month plays it (Game.failNextMonthForTest), and the
     * player plays on; then Quit, the close and a switch each autosave. The autosaves are off and nothing since the autosave is in
     * any file, so each must say so rather than leave as if there were nothing to save - and offer no retry, which cannot help.
     * Section 8b is the control: a broken skip, whose return point was written just before it, still leaves quietly (UP6b).
     */
    static void rev8() throws Exception {
        out.println("--- REV 8. after a month that threw, Quit, the close and a switch say what was played since is not saved ---");
        Game g = autosavedNewCity("REV 8");
        Path auto = cityFiles.saveFile(GameFiles.AUTOSAVE_SLOT);
        int saved = g.getMonth();
        g.failNextMonthForTest(() -> { throw new IllegalStateException("fault"); });
        boolean threw = false;
        try { g.toggleNextMonth(); }
        catch (IllegalStateException fault) { threw = true; }
        check("fixture: the month threw after the calendar moved on, and the autosave is month " + saved, threw && monthOf(auto) == saved);
        GameFiles.Result quit = g.saveForQuit(), close = g.saveForClose(), other = g.saveBeforeAnotherCity();
        figure("saveForQuit(): " + result(quit));
        figure("saveForClose(): " + result(close) + "; saveBeforeAnotherCity(): " + result(other));
        figure("slot 0: " + describe(auto));
        List<GameFiles.Result> exits = new ArrayList<>(java.util.Arrays.asList(quit, close, other));
        boolean allRefused = !exits.contains(null) && exits.stream().noneMatch(Game::exitAllowed);
        check("Quit, the close and a switch after a month that threw are refused, not left as if there were nothing to save", allRefused);
        check("...each says autosaves are off since the simulation failed and what was played since is not saved", allRefused
                && exits.stream().allMatch(r -> r.message().startsWith(Game.AUTOSAVES_OFF_SINCE_A_MONTH_FAILED) && r.message().contains("not saved")));
        check("...and none offers to try again, which cannot help", allRefused && exits.stream().noneMatch(r -> r.tryAgainHelps));
        check("...and the autosave is still month " + saved, monthOf(auto) == saved);
    }

    /**
     * REV 10 (REV-SVS1 #10). A recorded city; at Quit the recording's history target is resolved where it cannot be reached - the
     * throw a recording folder that went away or was locked out gives there (Game.failNextRecordingTargetForTest) - after the
     * autosave was handed to the writer. Quit must not throw: the window's failure card is reached only through a result.
     */
    static void rev10() throws Exception {
        out.println("--- REV 10. a Quit whose recording cannot be reached returns a result the window can act on, and never throws ---");
        Game g = autosavedNewCity("REV 10");
        g.setRecording(true);
        playTo(g, 3);
        g.awaitSaves();
        Path folder = g.recordingFolder();
        check("fixture: the city records, and its recording has a month on disk", g.isRecording() && folder != null && Files.isDirectory(folder));
        g.failNextRecordingTargetForTest(() -> {
            throw new java.io.UncheckedIOException("Could not resolve the save path: " + folder,
                    new java.nio.file.AccessDeniedException(folder.toString()));
        });
        GameFiles.Result quit = null;
        Throwable thrown = null;
        try { quit = g.saveForQuit(); }
        catch (Throwable t) { thrown = t; }
        Path auto = cityFiles.saveFile(GameFiles.AUTOSAVE_SLOT);
        figure("saveForQuit(): " + (thrown != null ? "threw " + thrown : result(quit)) + "; slot 0 " + describe(auto));
        check("Quit with the recording's folder out of reach does not throw", thrown == null);
        check("...it returns a result the exit is not allowed on, so the window shows its card", quit != null && !Game.exitAllowed(quit));
        check("...which says the city was saved and the recording's history was not", quit != null && quit.ok && quit.historyError != null
                && quit.historyError.contains("recording"));
        check("...and the autosave is the city at month " + g.getMonth(), monthOf(auto) == g.getMonth());
        GameFiles.Result retry = g.saveForQuit();
        figure("the retry, the folder in reach: " + result(retry));
        check("the retry the card offers lands whole", retry != null && retry.whole());
        g.setRecording(false);
        g.awaitSaves();
    }

    /**
     * REV 18 (REV-SVS1 #18). Quit's autosave lands its city and is refused its history, as a sync program holding the history file
     * refuses its swap (GameFiles.swapHeldForChecks). The status is read in Quit's own callback, the moment it is told, before the
     * window's thread takes any report; the card's headline is read beside the message.
     */
    static void rev18() throws Exception {
        out.println("--- REV 18. a Quit whose history could not be written is said one way, the moment it ends ---");
        Game g = autosavedNewCity("REV 18");
        playTo(g, 3);
        Path held = SavePaths.canonical(cityFiles.historyFile(GameFiles.AUTOSAVE_SLOT));
        java.util.concurrent.CompletableFuture<GameFiles.Result> told = new java.util.concurrent.CompletableFuture<>();
        java.util.concurrent.atomic.AtomicReference<String> statusThen = new java.util.concurrent.atomic.AtomicReference<>();
        GameFiles.swapHeldForChecks = file -> SavePaths.canonical(file).equals(held);
        GameFiles.Result quit;
        try {
            g.saveForQuit(r -> { statusThen.set(g.autosaveStatus()); told.complete(r); });
            quit = told.get(CHILD_SECONDS, TimeUnit.SECONDS);
        } finally {
            GameFiles.swapHeldForChecks = null;
        }
        g.awaitSaves();
        figure("Quit's result: " + result(quit) + "; its headline: \"" + quit.exitHeadline() + "\"");
        figure("autosaveStatus() in Quit's callback: " + statusThen.get());
        check("fixture: the city landed and its history was refused", quit.ok && quit.historyError != null);
        check("the moment Quit is told, the status no longer says \"" + AUTOSAVED + "\"", !AUTOSAVED.equals(statusThen.get()));
        check("...it says the city was saved but not its history", statusThen.get() != null && statusThen.get().startsWith(HISTORY_NOT_AUTOSAVED));
        String card = quit.exitHeadline() + " " + quit.message();
        check("the card's headline and message say one thing: the city saved, its history not - never \"could not be saved\" beside \"Saved\"",
                card.contains("its history was not") && card.contains("Saved to") && !card.contains("could not be saved"));
    }

    /**
     * REV 11 (REV-SVS1 #11, #19). The shared writer is held, as a writer stalled on a slow disk holds it. Quit, the close and a switch
     * are asked in their callback forms from a thread that stands for the window's: each must return at once, and each be told once
     * when the writer goes on. Then Keep of another city's autosave (REV 19's: another money) in its callback form, behind a task
     * the held writer has not started, so its throwaway game waits in its load: the window's money is read until Keep reports.
     */
    static void rev11() throws Exception {
        out.println("--- REV 11. Quit, the close, a switch and Keep return at once, report once, and never change the window's money ---");
        Game g = autosavedNewCity("REV 11");
        SaveWriter writer = SaveWriter.shared();
        writer.awaitIdle();
        java.util.concurrent.atomic.AtomicInteger[] told = { new java.util.concurrent.atomic.AtomicInteger(),
                new java.util.concurrent.atomic.AtomicInteger(), new java.util.concurrent.atomic.AtomicInteger() };
        CountDownLatch allTold = new CountDownLatch(3);
        java.util.concurrent.atomic.AtomicBoolean offTheCaller = new java.util.concurrent.atomic.AtomicBoolean(true);
        Thread window = new Thread(() -> {
            Thread me = Thread.currentThread();
            java.util.function.IntFunction<java.util.function.Consumer<GameFiles.Result>> tell = i -> r -> {
                if (Thread.currentThread() == me) offTheCaller.set(false);
                told[i].incrementAndGet();
                allTold.countDown();
            };
            g.saveForQuit(tell.apply(0));
            g.saveForClose(tell.apply(1));
            g.saveBeforeAnotherCity(tell.apply(2));
        }, "SaveSafetyCheck-window");
        int toldWhileHeld;
        boolean returned;
        writer.hold();
        try {
            window.start();
            window.join(5000);
            returned = !window.isAlive();
            toldWhileHeld = told[0].get() + told[1].get() + told[2].get();
        } finally {
            writer.release();
        }
        boolean reported = allTold.await(CHILD_SECONDS, TimeUnit.SECONDS);
        window.join(CHILD_SECONDS * 1000);
        writer.awaitIdle();
        figure("with the writer held: returned " + returned + ", told " + toldWhileHeld + "; after it went on: told "
                + told[0].get() + ", " + told[1].get() + ", " + told[2].get() + " times, off the caller's thread " + offTheCaller.get());
        check("Quit, the close and a switch asked of a held writer each return at once, told nothing yet", returned && toldWhileHeld == 0);
        check("...and once it goes on each is told exactly once, off the thread that asked", reported
                && told[0].get() == 1 && told[1].get() == 1 && told[2].get() == 1 && offTheCaller.get());

        GameFiles other = otherCity();
        if (!Files.exists(cityFiles.saveFile(SLOT))) g.saveGame(SLOT, "rev 11");
        g.awaitSaves();
        syncSlot(other, GameFiles.AUTOSAVE_SLOT, cityFiles, GameFiles.AUTOSAVE_SLOT);
        Currency.use(g.getCurrency());
        String mine = Currency.writing().code();
        SaveHeader shown = onlyCopy(cityFiles);
        check("fixture: the window writes the city in play's money and is shown the other city's autosave, in another money",
                !mine.equals(OTHER_MONEY.code()) && shown != null && !cityOf(g).equals(shown.getCityId()));
        if (shown == null) return;
        java.util.concurrent.atomic.AtomicInteger keepTold = new java.util.concurrent.atomic.AtomicInteger();
        CountDownLatch kept = new CountDownLatch(1);
        java.util.Set<String> windowWrote = new java.util.TreeSet<>();
        boolean keepReturned;
        writer.hold();
        try {
            writer.submit(recordingWrite(TempDirs.create("savesafety-rev11").resolve("ahead.json"), null, null), r -> { });
            long began = System.nanoTime();
            g.keepAutosaveIn(SLOT, shown, r -> { keepTold.incrementAndGet(); kept.countDown(); });
            keepReturned = keepTold.get() == 0 && System.nanoTime() - began < 2_000_000_000L;
            long until = System.nanoTime() + 100_000_000L;   // the keeper founds its game meanwhile; its load waits for the writer
            while (System.nanoTime() < until) windowWrote.add(Currency.writing().code());
        } finally {
            writer.release();
        }
        while (!kept.await(1, TimeUnit.MILLISECONDS) && windowWrote.size() < 5) windowWrote.add(Currency.writing().code());
        windowWrote.add(Currency.writing().code());
        writer.awaitIdle();
        figure("Keep returned at once " + keepReturned + ", told " + keepTold.get() + " time(s); the window wrote " + windowWrote
                + " while it ran (the city in play's: " + mine + ")");
        check("Keep of another city's autosave returns at once, before it reports", keepReturned);
        check("...it is told exactly once", keepTold.get() == 1);
        check("...and the window writes the city in play's money all the while Keep's throwaway game loads the other city",
                windowWrote.equals(java.util.Set.of(mine)));
    }

    public static void main(String[] args) throws Exception {
        PrintStream real = System.out;
        out = real;
        quiet = new PrintStream(OutputStream.nullOutputStream());
        if (!Boolean.getBoolean("savesafety.verbose")) System.setOut(quiet);

        if (args.length == 3 && args[0].equals("--child")) {
            child(args[1], Path.of(args[2]));
            return;
        }

        long began = System.nanoTime();
        section("2a", SaveSafetyCheck::secondCopy);
        section("REV5", SaveSafetyCheck::rev5);
        section("REV5b", SaveSafetyCheck::rev5b);
        section("REV5c", SaveSafetyCheck::rev5c);
        section("2b", SaveSafetyCheck::twoWriters);
        section("6", SaveSafetyCheck::quitWithFailingSave);
        section("7", SaveSafetyCheck::oneAutosavePerCity);
        section("8", SaveSafetyCheck::monthThatThrows);
        section("REV2", SaveSafetyCheck::rev2);
        section("REV3", SaveSafetyCheck::rev3);
        section("REV3d", SaveSafetyCheck::rev3d);
        section("REV3f", SaveSafetyCheck::rev3f);
        section("REV3h", SaveSafetyCheck::rev3h);
        section("REV4", SaveSafetyCheck::rev4);
        section("REV4c", SaveSafetyCheck::rev4c);
        section("REV16", SaveSafetyCheck::rev16);
        section("REV19", SaveSafetyCheck::rev19);
        section("REV6", SaveSafetyCheck::rev6);
        section("REV8", SaveSafetyCheck::rev8);
        section("REV10", SaveSafetyCheck::rev10);
        section("REV18", SaveSafetyCheck::rev18);
        section("REV11", SaveSafetyCheck::rev11);

        out.printf("SaveSafetyCheck: %d failed, %.1f s%n", fails, (System.nanoTime() - began) / 1e9);
        System.exit(fails > 0 ? 1 : 0);
    }
}
