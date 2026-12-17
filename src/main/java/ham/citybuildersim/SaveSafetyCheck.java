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
 *       owner; the second program is told IN_USE and writes nothing, and a claim ends with the program that held it.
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
 * Child: 2a starts a JVM (this class with --child claim <folder>) that claims the folder and says how it went; it builds no Game.
 */
public class SaveSafetyCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The longest a child JVM may take, in seconds: it only claims a folder and ends, about a second on a busy machine. */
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

    /** Starts this class in a JVM of its own on a folder, waits for it, and ends only that process if it overruns. */
    static Child runChild(String mode, Path folder) throws Exception {
        Path log = TempDirs.create("savesafety-child").resolve("child-" + mode + ".log");
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path")));
        for (String key : new String[] {"cbs.earth", "cbs.world"})
            if (System.getProperty(key) != null) command.add("-D" + key + "=" + System.getProperty(key));
        command.addAll(List.of("ham.citybuildersim.SaveSafetyCheck", "--child", mode, folder.toString()));
        long began = System.nanoTime();
        Process p = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        boolean finished = p.waitFor(CHILD_SECONDS, TimeUnit.SECONDS);
        if (!finished) {
            p.destroyForcibly();
            p.waitFor(10, TimeUnit.SECONDS);
        }
        double seconds = (System.nanoTime() - began) / 1e9;
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(log, StandardCharsets.ISO_8859_1))
            if (line.startsWith("CHILD ") || line.contains("Exception")) lines.add(line);
        return new Child(finished ? p.exitValue() : -1, !finished, seconds, lines);
    }

    /* ============================== the child ============================== */

    /** What the child JVM does: claim the folder the parent holds (or let go of) and say how it went. It builds no Game. */
    static void child(String mode, Path folder) {
        if (mode.equals("claim")) out.println("CHILD claim " + SaveFolderClaim.claim(folder));
        else out.println("CHILD " + mode + " is not a mode");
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

    /**
     * 2a (DS-SAVE finding 2). This program claims a fresh folder (and a second claim of it in this JVM is the same claim); a second
     * JVM that claims it is told IN_USE, builds no game and leaves no saves folder and no file in the folder but the claim's own lock.
     * Once the folder is let go a JVM claims it: the claim is the running game's only, and the one that ended left nothing behind.
     */
    static void secondCopy() throws Exception {
        out.println("--- 2a. a second copy of the game on a folder in use opens nothing for writing ---");
        GameFiles files = scratch();
        Path folder = files.getDirectory();
        try {
            SaveFolderClaim.Outcome first = SaveFolderClaim.claim(folder);
            SaveFolderClaim.Outcome again = SaveFolderClaim.claim(folder);
            check("fixture: this program claims a fresh folder (CLAIMED)", first == SaveFolderClaim.Outcome.CLAIMED);
            check("...and a second claim of the folder it holds, in the same JVM, is CLAIMED too", again == SaveFolderClaim.Outcome.CLAIMED);

            Child second = runChild("claim", folder);
            second.lines().forEach(l -> figure(l));
            figure("second program: exit " + second.exit() + (second.timedOut() ? " (timed out)" : "") + ", " + String.format("%.1f s", second.seconds()));
            figure("the folder holds " + namesIn(folder));
            check("a second program on the folder in use is told IN_USE", second.exit() == 0 && second.said("CHILD claim " + SaveFolderClaim.Outcome.IN_USE));
            check("...and opened nothing for writing: no saves folder", !Files.exists(files.savesDirectory()));
            check("...and left no file in the folder but the claim's own lock", namesIn(folder).equals(List.of(SaveFolderClaim.LOCK_FILE)));

            SaveFolderClaim.releaseForChecks(folder);
            Child third = runChild("claim", folder);
            third.lines().forEach(l -> figure(l));
            check("once the folder is let go a program claims it (CLAIMED): the claim is the running game's only",
                    third.exit() == 0 && third.said("CHILD claim " + SaveFolderClaim.Outcome.CLAIMED));
            check("...and that program having ended, it left nothing: this program claims the folder again (CLAIMED)",
                    SaveFolderClaim.claim(folder) == SaveFolderClaim.Outcome.CLAIMED);
        } finally {
            SaveFolderClaim.releaseForChecks(folder);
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
        check("the close after a month that threw writes nothing: it returns no result", close == null);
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
        check("...and the close after it writes nothing", skipClose == null);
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
        section("2b", SaveSafetyCheck::twoWriters);
        section("6", SaveSafetyCheck::quitWithFailingSave);
        section("7", SaveSafetyCheck::oneAutosavePerCity);
        section("8", SaveSafetyCheck::monthThatThrows);
        section("REV2", SaveSafetyCheck::rev2);
        section("REV3", SaveSafetyCheck::rev3);
        section("REV4", SaveSafetyCheck::rev4);
        section("REV16", SaveSafetyCheck::rev16);
        section("REV19", SaveSafetyCheck::rev19);
        section("REV6", SaveSafetyCheck::rev6);

        out.printf("SaveSafetyCheck: %d failed, %.1f s%n", fails, (System.nanoTime() - began) / 1e9);
        System.exit(fails > 0 ? 1 : 0);
    }
}
