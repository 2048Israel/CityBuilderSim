package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study).
 *
 * WHAT THIS HAS TO PROVE. Each section builds the way a player could reach one finding and states the SAFE law as its labels, so a
 * loss prints FAIL. None of it is "a save is written": SaveSlotCheck and SaveFileCheck hold that.
 *
 *   0. A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (DS-LONG2 1): a slot whose save is damaged is refused, and the city on screen,
 *      its cash, its buildings and the autosave the close writes are exactly as they were.
 *   2a. TWO PROCESSES ON ONE SLOT: a second game process that played on and saved slot 10 is not rolled back by the first, stale one
 *      saving over it twice (on 0.9.321 both copies ended at the stale city's month).
 *   2b. TWO WRITERS FOR ONE SLOT IN ONE JVM (REV-SAVE1 P1): two games asking the shared writer for slot 10 are both told how it went,
 *      and the file holds the second request.
 *   3.  A CRASH BETWEEN THE FILES OF ONE SAVE (3a after the city, 3b after the map): the city that loads and its history are of one
 *      date, or the history's loss is said, and the history goes on without a gap.
 *   5.  A FAILED RETRY KEEPS THE LAST GOOD BACKUP: a power cut leaves the primary save empty, and neither the save whose swap cannot
 *      land nor the next one that does puts that empty file over the verified backup.
 *   6.  QUIT WITH A FAILING SAVE: after an exit save that could not land the player is not told "This city is autosaved.".
 *   7.  ONE AUTOSAVE FOR EVERY CITY: the first autosaves of a second city in the same game leave the first city's autosave somewhere
 *      loadable.
 *   8.  A MONTH THAT THROWS (8; 8b is the same fault inside a skip, which already keeps the earlier autosave): the part-played month
 *      never becomes the autosave, and the status does not say the city is autosaved.
 *
 * Every fixture CAUSES its condition: a real city is saved, a real second process is started, a real file is damaged or held open.
 * The model's own printing is swallowed (-Dsavesafety.verbose=true shows it; -Dsavesafety.only=3a,3b runs the named sections alone);
 * the figures each section measured are printed beside its checks, indented. Cities are founded and played a few months, never more.
 *
 * Children: 2a, 3a and 3b start a JVM (this class with --child <mode> <folder>) that loads slot 10 of the folder the parent saved,
 * plays on and saves it, or halts the JVM in the middle of its save (Runtime.halt, as a power cut or a killed process does).
 */
public class SaveSafetyCheck {

    static int fails = 0;
    static PrintStream out;
    static PrintStream quiet;

    /** The longest a child JVM may take, in seconds: a founded city loaded, two months played and saved, about ten on a busy machine. */
    static final long CHILD_SECONDS = 240;

    /** The slot every section saves a numbered save in; slots 1 to 9 are the player's. */
    static final int SLOT = 10;

    /** What Game.autosaveStatus() says while every autosave path is working (UP6b). */
    static final String AUTOSAVED = "This city is autosaved.";

    static void check(String label, boolean ok) {
        if (!ok) fails++;
        out.println((ok ? "PASS " : "FAIL ") + label);
    }

    /** A figure the section measured, printed under its checks. */
    static void figure(String line) {
        out.println("      " + line);
    }

    /* ============================== fixtures ============================== */

    static GameFiles filesAt(Path root) {
        return new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
    }

    /** A founded default city in a folder of its own. */
    static Game found(GameFiles files) {
        Game g = new Game(files);
        g.run();
        return g;
    }

    static void playTo(Game g, int month) {
        while (g.getMonth() < month) g.toggleNextMonth();
    }

    static boolean windows() {
        return System.getProperty("os.name", "").startsWith("Windows");
    }

    static String cityOf(Game g) {
        return g.liveSaveForChecks().getCityId();
    }

    /** The file a swap leaves the one before in. */
    static Path bak(Path file) {
        return file.resolveSibling(file.getFileName() + ".bak");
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

    static String lastOf(List<Integer> axis, int n) {
        return axis.subList(Math.max(0, axis.size() - n), axis.size()).toString();
    }

    /** True when the last {@code n} months of the axis follow one another by one; vacuously true on fewer than two. */
    static boolean consecutive(List<Integer> axis, int n) {
        List<Integer> tail = axis.subList(Math.max(0, axis.size() - n), axis.size());
        for (int i = 1; i < tail.size(); i++) if (tail.get(i) != tail.get(i - 1) + 1) return false;
        return true;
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

    static String describe(Path save) {
        return save.getFileName() + " month " + monthOf(save) + " city " + cityIdOf(save) + " " + size(save) + " bytes";
    }

    static String result(GameFiles.Result r) {
        return r == null ? "no result" : "ok=" + r.ok + " unchanged=" + r.unchanged + " whole=" + r.whole() + " \"" + r.message() + "\"";
    }

    /** The inbox's notices that speak of a save, a history or a backup, as "key: title - body". */
    static List<String> saveNotices(Game g) {
        List<String> found = new ArrayList<>();
        for (Notice n : g.getInbox().all()) {
            String text = (n.getKey() + " " + n.getTitle()).toLowerCase();
            if (text.contains("save") || text.contains("history") || text.contains("backup") || text.contains("recover"))
                found.add(n.getKey() + ": " + n.getTitle() + " - " + String.join(" ", n.getBody()));
        }
        return found;
    }

    /** A game that loaded a copy of one save (and its history, when there is one) as the autosave of a folder of its own. */
    static Game loadCopy(Path save, Path history) throws IOException {
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Files.createDirectories(files.savesDirectory());
        Files.copy(save, files.saveFile(GameFiles.AUTOSAVE_SLOT), StandardCopyOption.REPLACE_EXISTING);
        if (history != null && Files.exists(history))
            Files.copy(history, files.historyFile(GameFiles.AUTOSAVE_SLOT), StandardCopyOption.REPLACE_EXISTING);
        Game g = new Game(files);
        g.loadGameSave(GameFiles.AUTOSAVE_SLOT);
        return g;
    }

    /** On Windows a plain move over a file another handle has open is refused: the premise of 5 and 6 (SaveSlotCheck 7d's probe). */
    static boolean openFileRefusesMove() throws IOException {
        if (!windows()) return false;
        Path dir = TempDirs.create("savesafety");
        Path target = dir.resolve("target.json"), probe = dir.resolve("probe.json");
        Files.writeString(target, "old");
        Files.writeString(probe, "probe");
        try (java.io.Reader held = Files.newBufferedReader(target)) {
            Files.move(probe, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return false;
        } catch (java.nio.file.FileSystemException refused) {
            return true;
        }
    }

    /** The Save a player's second process makes: the child's lines, how it ended and how long it took. */
    record Child(int exit, boolean timedOut, double seconds, List<String> lines) {
        boolean said(String text) { return lines.stream().anyMatch(l -> l.contains(text)); }
    }

    /** Starts this class in a JVM of its own on a folder the parent has saved, waits for it, and ends only that process if it overruns. */
    static Child runChild(String mode, Path root) throws Exception {
        Path log = root.resolve("child-" + mode + ".log");
        List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path")));
        for (String key : new String[] {"cbs.earth", "cbs.world"})
            if (System.getProperty(key) != null) command.add("-D" + key + "=" + System.getProperty(key));
        command.addAll(List.of("ham.citybuildersim.SaveSafetyCheck", "--child", mode, root.toString()));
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

    /** What the child JVM does: load slot 10 of the parent's folder, then play on and save, or die in the middle of its save. */
    static void child(String mode, Path root) {
        GameFiles files = filesAt(root);
        Game g = new Game(files);
        g.loadGameSave(SLOT);
        out.println("CHILD " + mode + " loaded month " + g.getMonth() + " failure=" + g.getLoadFailure());
        switch (mode) {
            case "2a" -> {
                playTo(g, g.getMonth() + 2);
                GameFiles.Result r = g.saveGame(SLOT, "process B plays on");
                out.println("CHILD 2a saved month " + g.getMonth() + " ok=" + r.ok + " " + r.message());
            }
            case "3a", "3b" -> {
                g.getCityMap();     // a player who has opened the map: its sidecar is the save's third file, between the city and the history
                playTo(g, 8);
                String haltAt = mode.equals("3a") ? "afterCity" : "afterMap";
                SaveWriter.Job.stagesForChecks.set(stage -> {
                    if (stage.equals(haltAt)) Runtime.getRuntime().halt(7);
                });
                g.save(SLOT, "the process dies in this save");
                out.println("CHILD " + mode + " the save returned without the halt at " + haltAt);
            }
            default -> out.println("CHILD " + mode + " is not a mode");
        }
        out.flush();
        System.exit(0);
    }

    /* ============================== the sections ============================== */

    interface Section { void run() throws Exception; }

    static void section(String name, Section body) {
        String only = System.getProperty("savesafety.only");     // -Dsavesafety.only=3a,3b runs those sections alone, for a mend's iteration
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
     * 0 (DS-LONG2 1). A city at month 6 with the player's slot 10 saved at month 3, whose businessDebts array is then replaced by one
     * empty object, as DS-LONG2 damaged it. The load is refused, and the city in play, its cash, its buildings and the autosave of the close
     * are what they were.
     */
    static void refusedLoad() throws Exception {
        out.println("--- 0. a refused load leaves the city in play alone ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game g = found(files);
        playTo(g, 3);
        g.saveGame(SLOT, "section 0");
        playTo(g, 6);
        g.autosave("section 0");
        g.awaitSaves();

        Path slot = files.saveFile(SLOT);
        JsonObject save = parsed(slot);
        JsonArray damaged = new JsonArray();
        damaged.add(new JsonObject());
        save.add("businessDebts", damaged);
        Files.writeString(slot, new Gson().toJson(save));

        double cash = g.getCash();
        BuildingManager buildings = g.getBuildingManager();
        g.loadGameSave(SLOT);
        figure("load failure: " + g.getLoadFailure());
        figure("in play afterwards: month " + g.getMonth() + ", cash " + g.getCash() + " (was " + cash + ")");
        check("a damaged save is refused with a reason", g.getLoadFailure() != null);
        check("the refused load leaves the city in play at its month 6", g.getMonth() == 6);
        check("...with its cash exactly as it was", Double.doubleToLongBits(g.getCash()) == Double.doubleToLongBits(cash));
        check("...and the very same buildings object, not a rebuilt one", g.getBuildingManager() == buildings);

        g.saveForClose();
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        figure("slot 0 after the close: " + describe(auto) + ", its history's last month " + lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT)));
        check("the close after a refused load autosaves the city in play: slot 0 is month 6", monthOf(auto) == 6);
        check("...and its history still reaches month 6", lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT)) >= 6);
    }

    /**
     * 2a. Slot 10 holds month 4. Game A loads it; a second JVM, B, loads it, plays two months and saves it (month 6). Then A, still at 4,
     * plays one month (5) and saves slot 10 twice: the first save may be refused or may land with B's month 6 going to the backup, and
     * the second must not put the stale city over both copies.
     */
    static void twoProcesses() throws Exception {
        out.println("--- 2a. two game processes on one slot: the stale one does not roll the other back ---");
        Path root = TempDirs.create("savesafety");
        GameFiles files = filesAt(root);
        Game seed = found(files);
        playTo(seed, 4);
        seed.saveGame(SLOT, "section 2a");
        Game a = new Game(files);
        a.loadGameSave(SLOT);
        check("fixture: game A loaded slot 10 at month 4", a.getLoadFailure() == null && a.getMonth() == 4);

        Child b = runChild("2a", root);
        b.lines().forEach(l -> figure(l));
        figure("process B: exit " + b.exit() + (b.timedOut() ? " (timed out)" : "") + ", " + String.format("%.1f s", b.seconds()));
        Path save = files.saveFile(SLOT);
        check("fixture: process B played to month 6 and saved slot 10", b.exit() == 0 && b.said("saved month 6 ok=true") && monthOf(save) == 6);

        playTo(a, 5);
        GameFiles.Result first = a.saveGame(SLOT, "stale city, first save");
        figure("A's first save at month " + a.getMonth() + ": " + result(first));
        figure("slot 10 then: primary month " + monthOf(save) + ", backup month " + monthOf(bak(save)));
        GameFiles.Result second = a.saveGame(SLOT, "stale city, second save");
        figure("A's second save at month " + a.getMonth() + ": " + result(second));
        figure("slot 10 then: primary month " + monthOf(save) + ", backup month " + monthOf(bak(save)) + "; " + listing(files, SLOT));
        check("the other process's month-6 play survives in slot 10 or its backup after a stale city saved over it twice",
                monthOf(save) == 6 || monthOf(bak(save)) == 6);
    }

    /**
     * 2b (REV-SAVE1 P1). One JVM, one shared writer, held: two games on the same folder each ask for slot 10 in the background, X's city at
     * month 3 first and Y's at month 5 second. SaveWriter.submit replaces a waiting job for the same file, so what X's callback is told
     * is what this section measures.
     */
    static void twoWriters() throws Exception {
        out.println("--- 2b. two games ask one writer for one slot: both are told, and the file holds the second ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game x = found(files);
        playTo(x, 3);
        Game y = found(files);
        playTo(y, 5);
        AtomicInteger toldX = new AtomicInteger(), toldY = new AtomicInteger();
        AtomicReference<GameFiles.Result> resultX = new AtomicReference<>(), resultY = new AtomicReference<>();

        SaveWriter writer = SaveWriter.shared();
        writer.awaitIdle();
        writer.hold();
        try {
            x.saveInBackground(SLOT, "X, asked first", r -> { toldX.incrementAndGet(); resultX.set(r); });
            y.saveInBackground(SLOT, "Y, asked second", r -> { toldY.incrementAndGet(); resultY.set(r); });
        } finally {
            writer.release();
        }
        writer.awaitIdle();

        Path save = files.saveFile(SLOT);
        figure("X is city " + cityOf(x) + " at month " + x.getMonth() + ", Y is city " + cityOf(y) + " at month " + y.getMonth());
        figure("X's callback was called " + toldX.get() + " times: " + (resultX.get() == null ? "never told" : result(resultX.get())));
        figure("Y's callback was called " + toldY.get() + " times: " + (resultY.get() == null ? "never told" : result(resultY.get())));
        figure("slot 10: " + describe(save));
        check("the first game's Save is answered exactly once, whether it was written or not", toldX.get() == 1);
        check("the second game's Save is answered exactly once", toldY.get() == 1);
        check("slot 10 holds the second request's city, Y at month 5", cityOf(y).equals(cityIdOf(save)) && monthOf(save) == 5);
    }

    /**
     * 3 (3a: the process dies after the city is written, 3b: after the map). Slot 10 holds a month-3 city and its history. A child process
     * loads it, plays to month 8 and saves it, and halts in the middle of that save. The parent then loads slot 10 as the player would.
     */
    static void crashMidSave(String variant, String haltsAfter) throws Exception {
        out.println("--- " + variant + ". the process dies in a save, after the " + haltsAfter + ": what loads is of one date ---");
        Path root = TempDirs.create("savesafety");
        GameFiles files = filesAt(root);
        Game seed = found(files);
        playTo(seed, 3);
        seed.getCityMap();  // the map is drawn on first ask: a city whose map was never opened has no sidecar, and afterCity and afterMap are then one instant
        seed.saveGame(SLOT, "section " + variant);
        Path save = files.saveFile(SLOT);
        Path history = files.historyFile(SLOT);
        check("fixture: slot 10 holds a month-3 city, its map, and a history that ends at 3",
                monthOf(save) == 3 && lastMonthOf(history) == 3 && Files.exists(files.mapFile(SLOT)));

        Child c = runChild(variant, root);
        c.lines().forEach(l -> figure(l));
        figure("process: exit " + c.exit() + (c.timedOut() ? " (timed out)" : "") + ", " + String.format("%.1f s", c.seconds()));
        check("fixture: the process was halted by the fault (exit 7) in the middle of its save", c.exit() == 7);
        figure("on disk after the crash: save month " + monthOf(save) + ", history's last month " + lastMonthOf(history) + "; " + listing(files, SLOT));

        Game p = new Game(files);
        p.loadGameSave(SLOT);
        int loaded = p.getMonth();
        List<Integer> axis = p.getHistorySave().getMonth();
        List<String> said = saveNotices(p);
        figure("the load: failure " + p.getLoadFailure() + ", city month " + loaded + ", history's last months " + lastOf(axis, 3));
        figure("the load's notices about a save, history or backup: " + said);
        boolean oneDate = !axis.isEmpty() && axis.get(axis.size() - 1) == loaded;
        check("the city that loads and its history are of one date, or the load says the history was lost",
                p.getLoadFailure() != null || oneDate || !said.isEmpty());

        playTo(p, loaded + 1);
        List<Integer> after = p.getHistorySave().getMonth();
        figure("after one more month (" + p.getMonth() + "): history's last months " + lastOf(after, 3));
        check("one month on, the history's last months follow one another: no month is appended across a gap", consecutive(after, 3));
    }

    /**
     * 5. Slot 10 saved at month 3 and again at month 5 (primary 5, backup 3). A power cut leaves the primary save empty. A game loads it,
     * then saves slot 10 while another handle holds the file open past every swap retry (so the save cannot land), then saves again
     * (which lands). The verified month-3 backup must be neither copied over by the empty primary on the failed attempt nor on the next
     * save.
     */
    static void failedRetryKeepsBackup() throws Exception {
        out.println("--- 5. a failed retry keeps the last good backup ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game g = found(files);
        playTo(g, 3);
        g.saveGame(SLOT, "section 5, month 3");
        playTo(g, 5);
        g.saveGame(SLOT, "section 5, month 5");
        Path save = files.saveFile(SLOT);
        Path backup = bak(save);
        check("fixture: slot 10's primary is month 5 and its backup month 3", monthOf(save) == 5 && monthOf(backup) == 3);
        long goodBackup = size(backup);
        figure("before the power cut: primary " + size(save) + " bytes, backup " + goodBackup + " bytes; " + listing(files, SLOT));

        Files.write(save, new byte[0]);
        Game restarted = new Game(files);
        restarted.loadGameSave(SLOT);
        figure("the load of an empty primary: failure " + restarted.getLoadFailure() + ", month " + restarted.getMonth()
                + "; primary now " + size(save) + " bytes, backup month " + monthOf(backup));
        if (size(save) != 0) {
            figure("the load repaired the primary; it is emptied again, the state the save below meets after a power cut");
            Files.write(save, new byte[0]);
        }
        Game saver = restarted.getLoadFailure() == null ? restarted : g;
        figure("the saving game is " + (saver == restarted ? "the one that loaded the backup" : "the one that was in play") + ", at month " + saver.getMonth());

        if (!openFileRefusesMove()) {
            figure("not Windows (or an open file is not refused a move here): 5 holds nothing open and asserts nothing more");
            return;
        }
        GameFiles.Result failed;
        try (java.io.Reader held = Files.newBufferedReader(save)) {
            failed = saver.saveGame(SLOT, "section 5, the swap that cannot land");
        }
        figure("the save over a held-open file: " + result(failed));
        figure("then: primary " + size(save) + " bytes, backup " + size(backup) + " bytes, month " + monthOf(backup) + "; " + listing(files, SLOT));
        check("fixture: the held-open file refused the save's swap", !failed.ok);
        check("the verified month-3 backup is still the backup after a save whose swap could not land", monthOf(backup) == 3);

        GameFiles.Result landed = saver.saveGame(SLOT, "section 5, the save that lands");
        figure("the next save: " + result(landed));
        figure("then: primary " + describe(save) + ", backup " + size(backup) + " bytes, month " + monthOf(backup) + "; " + listing(files, SLOT));
        check("fixture: the next save landed", landed.ok);
        check("the verified month-3 backup is still the backup after the next save lands: the empty primary never replaced it", monthOf(backup) == 3);
    }

    /**
     * 6. The autosave slot at month 3 and a city played on to month 5; the exit save of Quit cannot land because another handle holds
     * the autosave file open past every swap retry. saveForQuit() is void: what the caller and the player can learn is read from the game.
     */
    static void quitWithFailingSave() throws Exception {
        out.println("--- 6. quit with a failing save: the player is not told the city is autosaved ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game g = found(files);
        playTo(g, 3);
        g.autosave("section 6");
        g.awaitSaves();
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        check("fixture: the autosave is month 3", monthOf(auto) == 3);
        playTo(g, 5);
        if (!openFileRefusesMove()) {
            figure("not Windows (or an open file is not refused a move here): 6 holds nothing open and asserts nothing");
            return;
        }
        try (java.io.Reader held = Files.newBufferedReader(auto)) {
            g.saveForQuit();
        }
        GameFiles.Result last = g.getLastSaveResult();
        figure("slot 0 afterwards: " + describe(auto) + ", its history's last month " + lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT))
                + "; " + listing(files, GameFiles.AUTOSAVE_SLOT));
        figure("the writer's last result: " + result(last));
        figure("autosaveStatus(): " + g.autosaveStatus());
        figure("saveForQuit() returns " + Game.class.getMethod("saveForQuit").getReturnType() + "; save notices: " + saveNotices(g));
        check("fixture: the exit save could not land (the writer reported a failure)", last != null && !last.ok);
        check("after an exit save that failed the player is not told \"" + AUTOSAVED + "\"", !g.autosaveStatus().equals(AUTOSAVED));
        check("saveForQuit() tells its caller whether the exit save landed (it returns something, not void)",
                Game.class.getMethod("saveForQuit").getReturnType() != void.class);
    }

    /**
     * 7. City A autosaved at month 3 and 5 (slot 0 is A5, its backup A3); then the same game founds city B, plays a month and autosaves
     * it twice. Whatever slot 0 and its backup hold afterwards, city A's autosave must be in one of them and load.
     */
    static void oneAutosavePerCity() throws Exception {
        out.println("--- 7. one autosave for every city: the second city's autosaves keep the first's ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game g = found(files);
        String cityA = cityOf(g);
        playTo(g, 3);
        g.autosave("section 7, A at 3");
        g.awaitSaves();
        playTo(g, 5);
        g.autosave("section 7, A at 5");
        g.awaitSaves();
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path backup = bak(auto);
        check("fixture: slot 0 is city A at month 5 and its backup city A at month 3",
                cityA.equals(cityIdOf(auto)) && monthOf(auto) == 5 && cityA.equals(cityIdOf(backup)) && monthOf(backup) == 3);

        g.newGame();
        String cityB = cityOf(g);
        playTo(g, g.getMonth() + 1);
        g.autosave("section 7, B first");
        g.awaitSaves();
        figure("city A is " + cityA + ", city B is " + cityB);
        figure("after B's first autosave: slot 0 " + describe(auto) + "; backup " + describe(backup));
        g.autosave("section 7, B second");
        g.awaitSaves();
        figure("after B's second autosave: slot 0 " + describe(auto) + "; backup " + describe(backup) + "; " + listing(files, GameFiles.AUTOSAVE_SLOT));
        check("fixture: city B is another city than A", !cityB.equals(cityA));

        boolean survives = false;
        for (Path candidate : List.of(auto, backup)) {
            if (!cityA.equals(cityIdOf(candidate))) continue;
            Path history = candidate.equals(auto) ? files.historyFile(GameFiles.AUTOSAVE_SLOT) : bak(files.historyFile(GameFiles.AUTOSAVE_SLOT));
            Game loaded = loadCopy(candidate, history);
            figure(candidate.getFileName() + " holds city A: loaded as month " + loaded.getMonth() + ", failure " + loaded.getLoadFailure());
            survives |= loaded.getLoadFailure() == null && cityA.equals(cityOf(loaded));
        }
        check("city A's autosave survives somewhere loadable after city B's autosaves", survives);
    }

    /**
     * 8. The autosave at month 3, then a month that throws part-way after the calendar has moved (Game.failNextMonthForTest), played the
     * way a press of Next Month plays it; the close then autosaves. 8b: the same fault inside a skip of two months, which latches the
     * autosaves off (UP6b) and keeps the autosave from before the skip.
     */
    static void monthThatThrows() throws Exception {
        out.println("--- 8. a month that throws never becomes the autosave ---");
        GameFiles files = filesAt(TempDirs.create("savesafety"));
        Game g = found(files);
        playTo(g, 3);
        g.autosave("section 8");
        g.awaitSaves();
        Path auto = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        check("fixture: the autosave is month 3", monthOf(auto) == 3);
        g.failNextMonthForTest(() -> { throw new IllegalStateException("fault"); });
        boolean threw = false;
        try { g.toggleNextMonth(); }
        catch (IllegalStateException fault) { threw = true; }
        check("fixture: the month threw after the calendar moved to 4", threw && g.getMonth() == 4);
        g.saveForClose();
        figure("slot 0 after the close: " + describe(auto) + ", its history's last month " + lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT)));
        figure("autosaveStatus(): " + g.autosaveStatus());
        check("the part-played month never becomes the autosave: slot 0 is still month 3", monthOf(auto) == 3);
        check("...and the status does not say \"" + AUTOSAVED + "\" after a month that threw", !g.autosaveStatus().equals(AUTOSAVED));

        out.println("--- 8b. the same fault inside a two-month skip keeps the autosave (control) ---");
        GameFiles skipFiles = filesAt(TempDirs.create("savesafety"));
        Game s = found(skipFiles);
        playTo(s, 3);
        s.autosave("section 8b");
        s.awaitSaves();
        Path skipAuto = skipFiles.saveFile(GameFiles.AUTOSAVE_SLOT);
        s.failNextMonthForTest(() -> { throw new IllegalStateException("fault"); });
        int completed = s.simulateMonths(2);
        s.saveForClose();
        figure("the skip completed " + completed + " months, stopped at month " + s.getMonth() + "; slot 0 " + describe(skipAuto));
        figure("autosaveStatus(): " + s.autosaveStatus());
        check("a skip that stopped inside a month keeps the autosave from before it: slot 0 is still month 3", monthOf(skipAuto) == 3);
        check("...and the status does not say \"" + AUTOSAVED + "\"", !s.autosaveStatus().equals(AUTOSAVED));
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
        section("0", SaveSafetyCheck::refusedLoad);
        section("2a", SaveSafetyCheck::twoProcesses);
        section("2b", SaveSafetyCheck::twoWriters);
        section("3a", () -> crashMidSave("3a", "city"));
        section("3b", () -> crashMidSave("3b", "map"));
        section("5", SaveSafetyCheck::failedRetryKeepsBackup);
        section("6", SaveSafetyCheck::quitWithFailingSave);
        section("7", SaveSafetyCheck::oneAutosavePerCity);
        section("8", SaveSafetyCheck::monthThatThrows);

        out.printf("SaveSafetyCheck: %d failed, %.1f s%n", fails, (System.nanoTime() - began) / 1e9);
        System.exit(fails > 0 ? 1 : 0);
    }
}
