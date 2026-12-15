package ham.citybuildersim;

import ham.citybuildersim.ui.LaunchNoteBench;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * CAP1's harness: the demo build's clock stops at January 1950, in the real window on a played city
 * on scratch, and the paid build plays on, a save made at the cap included.
 *
 * What it has to prove:
 *   1. The switch is the build's: off in every JVM that does not set it (this one's classpath has no
 *      marker, and the paid build's resources none); read from the jar's marker; only CityBuilderSim.main
 *      reads it and only this harness sets it; "Build EXE.bat demo" alone puts the marker in, and both
 *      builds have DemoCap's main say which they are. The cap is January 1950, fifty years after the
 *      founding; stops() holds only in the demo build, at the cap and past it. The store address is the
 *      full game's app, and docs/steam/demo.md gives the steps.
 *   2. In the demo build the window's own clock, run by its play button at the top speed, stops at
 *      January 1950 with the closing screen up: the city's fifty years, the save carrying over, the
 *      store's line, and the line under the clock, none cut short.
 *   3. The closing screen fits at 1536 x 864 and 1920 x 1080.
 *   4. No month past the cap: play there brings the closing screen back and no month; Game's own month
 *      and a skip are refused too.
 *   5. The store button notes the store's address; outside a player's game nothing reaches the browser's
 *      door, in a player's game the press hands it the store's address once (the door counted, never a
 *      real browser), and in the whole run nothing else reached it.
 *   6. Every screen stays open to read: back to the city, the History tab, still January 1950; Save this
 *      city opens the save menu and writes nothing. The tutorial walked to its end there, its last button
 *      (Run the city) is play too: the closing screen comes back, no month, and Read the city returns to the
 *      screen the tour began on (REV-TOUR2 9: the tour's own screen had replaced the closing one).
 *   7. A save made at the cap: in the demo build it loads at the cap and stays there; in the paid build it
 *      loads and plays on past 1950, into 1951.
 *   8. A new city in the demo build is founded and its clock runs, with no cap's line under it.
 *
 * Saves on scratch only (GameFiles.scratch, slot 10): never slots 1-9, never a player's saves. No
 * browser is opened and nothing posts anywhere.
 */
public class DemoCapCheck {

    static int fails = 0;

    private static final PrintStream out = System.out;

    /** The two windows the closing screen must fit (LaunchNoteCheck's). */
    static final double[][] WINDOWS = {{1536, 864}, {1920, 1080}};

    /** How many months before the cap the played city is handed to the window's clock. */
    static final int LEAD = 12;

    /** The scratch slot the cap's save goes to: the harnesses' slot, never one of 1-9. */
    static final int SLOT = 10;

    /** How long the window's clock may take to reach the cap from the played city (ms): twelve months at the top rung. */
    static final long CLOCK_MS = 180_000;

    public static void main(String[] args) throws Exception {
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        long began = System.nanoTime();
        theSwitch();

        String cannot = LaunchNoteBench.startJavaFx();
        if (cannot != null) {
            out.println("DemoCapCheck: 2-8 skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(fails == 0 ? 0 : 1);
        }
        try {
            inTheWindow();
        } finally {
            DemoCap.demoBuild(false);
            DemoCap.asPlayersGame(false);
        }
        out.printf("(DemoCapCheck ran %.0f s)%n", (System.nanoTime() - began) / 1e9);
        out.println(fails == 0 ? "DemoCapCheck: all ok" : "DemoCapCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1 ----- */

    static void theSwitch() throws Exception {
        out.println("--- 1. the switch is the build's, and the cap is January 1950 ---");
        check("no JVM is the demo build unless it sets the switch: this one is not", !DemoCap.isDemoBuild());
        check("...and is no player's game", !DemoCap.isPlayersGame());
        check("this classpath carries no demo marker", !DemoCap.marked(DemoCap.class.getClassLoader()));
        check("the paid build's resources carry none: src/main/resources has no file at the marker's path",
                !Files.exists(Path.of("src/main/resources").resolve(DemoCap.MARKER_PATH)));
        check("DemoCap's own main, which Build EXE.bat runs on the jar, says full here", mainSays().equals("full"), mainSays());

        Path folder = TempDirs.create("cap1-marker");
        Path marker = folder.resolve(DemoCap.MARKER_PATH);
        Files.createDirectories(marker.getParent());
        Files.writeString(marker, "demo");
        try (URLClassLoader withIt = new URLClassLoader(new URL[] {folder.toUri().toURL()}, null);
             URLClassLoader without = new URLClassLoader(new URL[] {TempDirs.create("cap1-none").toUri().toURL()}, null)) {
            check("a jar or folder with the marker reads as the demo build", DemoCap.marked(withIt));
            check("one without it as the paid build", !DemoCap.marked(without));
        }

        check("the cap is January 1950", CityCalendar.yearOf(DemoCap.CAP_MONTH) == DemoCap.CAP_YEAR && DemoCap.CAP_YEAR == 1950
                && CityCalendar.monthOfYear(DemoCap.CAP_MONTH) == 1, CityCalendar.format(DemoCap.CAP_MONTH));
        check("fifty years after every city's founding, January 1900", DemoCap.CAP_MONTH - Game.FOUNDING_MONTH == 50 * 12
                && CityCalendar.format(Game.FOUNDING_MONTH).equals("January 1900"));
        boolean paidNever = true;
        for (int m = 1; m <= 5_000; m++) paidNever &= !DemoCap.stops(m);
        check("the paid build stops at no month", paidNever);
        DemoCap.demoBuild(true);
        boolean below = true, atAndPast = true;
        for (int m = 1; m < DemoCap.CAP_MONTH; m++) below &= !DemoCap.stops(m);
        for (int m = DemoCap.CAP_MONTH; m <= 5_000; m++) atAndPast &= DemoCap.stops(m);
        DemoCap.demoBuild(false);
        check("the demo build plays every month before the cap", below);
        check("and none at the cap or past it (a city an older demo played on)", atAndPast);

        check("the store is the full game's Steam app, 5571850, over https", DemoCap.STEAM_APP == 5571850
                && DemoCap.STORE_ADDRESS.equals("https://store.steampowered.com/app/5571850"));

        List<String> readers = new ArrayList<>(), setters = new ArrayList<>();
        try (Stream<Path> s = Files.walk(Path.of("src/main/java"))) {
            for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList()) {
                String text = Files.readString(p);
                String name = p.getFileName().toString();
                if (text.contains("DemoCap.playersGame()") && !name.equals("DemoCapCheck.java")) readers.add(name);
                if ((text.contains("DemoCap.demoBuild(") || text.contains("DemoCap.asPlayersGame(")) && !name.equals("DemoCapCheck.java")) setters.add(name);
            }
        }
        check("only CityBuilderSim.main reads the build's switch", readers.equals(List.of("CityBuilderSim.java")), readers.toString());
        check("and nothing but this harness sets it or the player's-game flag: no harness, bench, LongPlaytest or the 80 runs as the demo", setters.isEmpty(), setters.toString());

        Path batFile = Path.of("Build EXE.bat");
        if (Files.exists(batFile)) {
            String bat = Files.readString(batFile).replace("\r", "");
            int demoBlock = bat.indexOf("if defined DEMO (\n    if exist \"build\\demo-switch\"");
            int update = bat.indexOf("\"%JDK%\\bin\\jar.exe\" --update --file \"build\\jpackage-input\\%JARNAME%\"");
            int asks = bat.indexOf("ham.citybuildersim.DemoCap\"') do set \"BUILT=%%e\"");
            int stops = bat.indexOf("if not \"%BUILT%\"==\"%EDITION%\" (");
            int jpackage = bat.indexOf("\"%JDK%\\bin\\jpackage.exe\"");
            int blockEnd = bat.indexOf("\n)\n", demoBlock);
            boolean inside = demoBlock > 0 && update > demoBlock && blockEnd > update && blockEnd < asks;
            int at = 0;
            for (String line : bat.split("\n", -1)) {
                if (!line.startsWith("rem") && line.contains("demo-build") && (at < demoBlock || at > blockEnd)) inside = false;
                at += line.length() + 1;
            }
            check("Build EXE.bat puts the marker in the packaged jar's copy only inside its demo branch",
                    inside && bat.contains(DemoCap.MARKER_PATH + "\n"));
            check("the demo branch is the argument demo's alone, and the paid build is the default",
                    bat.contains("for %%a in (%*) do if /i \"%%~a\"==\"demo\" set \"DEMO=1\"") && bat.contains("set \"EDITION=full\"\n")
                    && bat.indexOf("    set \"EDITION=demo\"\n") > bat.indexOf("if defined DEMO (\n"));
            check("both builds ask DemoCap's main of the jar they package, and a wrong answer stops the build before jpackage",
                    asks > update && stops > asks && jpackage > stops && bat.indexOf("exit /b 1", stops) < jpackage);
        } else {
            out.println("  (no Build EXE.bat here: its lines skipped)");
        }
        Path steps = Path.of("docs/steam/demo.md");
        String demoMd = Files.exists(steps) ? Files.readString(steps) : "";
        check("docs/steam/demo.md gives the demo build's steps: Build EXE.bat demo, the demo's app and the full game's",
                demoMd.contains("Build EXE.bat demo") && demoMd.contains("5801390") && demoMd.contains(String.valueOf(DemoCap.STEAM_APP)));
    }

    /* ----- 2 to 8 ----- */

    static void inTheWindow() throws Exception {
        out.println("--- 2. the demo build's clock stops at January 1950, the closing screen up ---");
        GameFiles files = GameFiles.scratch("demo-cap");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        long t0 = System.nanoTime();
        // The playtest's founding and first builds, then one skip to a year short of the cap: the cap's subject is the month, not the advisor's city.
        Game g = LongPlaytest.probeCity(files, null);
        int skip = DemoCap.CAP_MONTH - LEAD - g.getMonth();
        quietly(() -> g.simulateMonths(skip));
        out.printf("  (the played city reached %s in %.0f s)%n", CityCalendar.format(g.getMonth()), (System.nanoTime() - t0) / 1e9);
        check("the played city stands before the cap, the paid build having played it there", g.getMonth() < DemoCap.CAP_MONTH, CityCalendar.format(g.getMonth()));

        List<String> handed = LaunchNoteBench.countBrowser();      // every address that reaches the browser's door from here on; no real browser opens
        LaunchNoteBench b = quietly(() -> new LaunchNoteBench(g, false, WINDOWS[0][0], WINDOWS[0][1]));
        quietly(() -> { b.openPlayed(); return null; });
        check("its city is open in the window", b.cityOpen());

        DemoCap.demoBuild(true);
        b.fastest();
        int presses = 0;
        boolean stopped = true;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));     // the city's narration as the window's clock runs it
        // Play pressed again whenever an urgent notice stops the clock first (Settings' "Stop for anything important").
        while (g.getMonth() < DemoCap.CAP_MONTH && presses < 40 && stopped) {
            b.play();
            presses++;
            stopped = b.waitClockStops(CLOCK_MS);
        }
        System.setOut(out);
        check("the window's own clock, its play button pressed at the top speed, stops by itself", stopped && !b.clockRunning(), presses + " presses");
        check("at January 1950, the cap, and not a month past it", g.getMonth() == DemoCap.CAP_MONTH, CityCalendar.format(g.getMonth()));
        check("with the closing screen up", b.screen().equals(LaunchNoteBench.demoEndScreen()), b.screen());
        List<String> words = b.words();
        String said = String.join("\n", words);
        check("it says the demo ends at January 1950", said.contains(DemoCap.title()) && DemoCap.title().contains("January 1950"));
        check("it gives the city's fifty years, January 1900 to January 1950", said.contains(g.getCityName() + " has had its fifty years, January 1900 to January 1950"));
        check("it says to continue this city in the full game: the save carries over", said.contains("Continue this city in the full game: your save carries over."));
        check("it says every screen and the history stay open, and only the months have stopped", said.contains("Every screen and the history stay open to read; only the months have stopped."));
        check("its table heads the founding's date and the cap's", words.contains("January 1900") && words.contains("January 1950"));
        boolean rows = true;
        for (String row : List.of("People", "Jobs", "Output a month", "Treasury")) rows &= words.contains(row);
        check("and has a row each for the people, the jobs, the output and the treasury, from the city's history", rows, words.toString());
        check("it names the store", said.contains(DemoCap.storeLine()) && DemoCap.storeLine().contains("store.steampowered.com/app/5571850"));
        check("Read the city is the button Enter presses; Save this city and Open the store page beside it",
                b.isDefault("Read the city") && b.hasButton("Save this city") && b.hasButton("Open the store page"));

        out.println("--- 3. the closing screen fits at 1536 x 864 and 1920 x 1080 ---");
        for (double[] w : WINDOWS) {
            b.size(w[0], w[1]);
            List<String> faults = b.faults();
            check((int) w[0] + " x " + (int) w[1] + ": nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check((int) w[0] + " x " + (int) w[1] + ": its three buttons over nothing and inside the window",
                    b.over("Read the city").isEmpty() && b.over("Save this city").isEmpty() && b.over("Open the store page").isEmpty());
        }
        b.size(WINDOWS[0][0], WINDOWS[0][1]);

        out.println("--- 4. no month past the cap ---");
        b.play();
        check("play at the cap runs no month and leaves the clock stopped", !b.clockRunning() && g.getMonth() == DemoCap.CAP_MONTH);
        check("it brings the closing screen back", b.screen().equals(LaunchNoteBench.demoEndScreen()), b.screen());
        quietly(() -> { for (int i = 0; i < 3; i++) g.toggleNextMonth(); return null; });
        check("Game's own month is refused at the cap", g.getMonth() == DemoCap.CAP_MONTH, CityCalendar.format(g.getMonth()));
        int skipped = quietly(() -> g.simulateMonths(12));
        check("and a skip plays none of its months, and counts none", skipped == 0 && g.getMonth() == DemoCap.CAP_MONTH, skipped + " counted");

        out.println("--- 5. the store button: the browser in a player's game alone ---");
        int before = LaunchNoteBench.storeOpened().size();
        b.press("Open the store page");
        List<String> opened = LaunchNoteBench.storeOpened();
        check("it asks for the store's address, once", opened.size() == before + 1 && opened.get(opened.size() - 1).equals(DemoCap.STORE_ADDRESS), opened.toString());
        check("and, this being no player's game, nothing reaches the browser's door", !DemoCap.isPlayersGame() && handed.isEmpty(), handed.toString());
        DemoCap.asPlayersGame(true);
        try {
            b.press("Open the store page");
        } finally {
            DemoCap.asPlayersGame(false);
        }
        check("in a player's game the same press hands the browser the store's address, once", handed.equals(List.of(DemoCap.STORE_ADDRESS)), handed.toString());

        out.println("--- 6. every screen stays open to read ---");
        b.press("Read the city");
        check("Read the city goes back to the city, off the game's menus", b.cityOpen() && !LaunchNoteBench.gameMenus().contains(b.screen()), b.screen());
        check("where the line under the clock says the demo stops at January 1950", b.headerWords().contains(DemoCap.clockWords()), b.headerWords().toString());
        check("and is not cut short", b.headerCut().isEmpty(), b.headerCut().toString());
        String began = b.screen();
        String ended = b.tourToItsEnd();
        check("the tutorial walked to its last card and its button pressed at the cap: the closing screen comes back, no month, the clock stopped",
                ended.equals(LaunchNoteBench.demoEndScreen()) && !b.clockRunning() && g.getMonth() == DemoCap.CAP_MONTH, ended);
        boolean closing = ended.equals(LaunchNoteBench.demoEndScreen());
        if (closing) b.press("Read the city");
        check("...and Read the city goes back to the screen the tour began on (" + began + ")", closing && b.screen().equals(began), b.screen());
        b.history();
        check("the History tab opens and has words on show", !LaunchNoteBench.gameMenus().contains(b.screen()) && !b.words().isEmpty(), b.screen());
        check("and the city is still at January 1950", g.getMonth() == DemoCap.CAP_MONTH);
        b.play();
        b.press("Save this city");
        check("Save this city opens the save menu", b.screen().equals("showSavingMenu"), b.screen());
        boolean anySlot = false;
        for (int slot = 1; slot <= 9; slot++) anySlot |= files.readHeader(slot) != null;
        check("and writes nothing: no slot 1-9 in the scratch folder", !anySlot);
        b.press("Cancel");

        out.println("--- 7. a save made at the cap: the demo holds it there, the paid build plays on ---");
        GameFiles.Result saved = quietly(() -> g.saveGame(SLOT, "demo cap"));
        g.awaitSaves();
        check("the city at the cap saves to the scratch slot", saved != null && saved.ok, saved == null ? "null" : saved.message());
        Game demo = new Game(files);
        quietly(() -> { demo.loadGameSave(SLOT); return null; });
        check("in the demo build it loads, at January 1950", demo.getLoadFailure() == null && demo.getMonth() == DemoCap.CAP_MONTH, demo.getLoadFailure());
        quietly(() -> { demo.toggleNextMonth(); return null; });
        check("and stays there", demo.getMonth() == DemoCap.CAP_MONTH);

        DemoCap.demoBuild(false);
        Game paid = new Game(files);
        quietly(() -> { paid.loadGameSave(SLOT); return null; });
        check("in the paid build it loads, the same city at January 1950", paid.getLoadFailure() == null && paid.getMonth() == DemoCap.CAP_MONTH
                && paid.getCityName().equals(g.getCityName()), paid.getLoadFailure());
        int people = paid.getHistorySave().getPopulation().isEmpty() ? 0 : paid.getHistorySave().getPopulation().get(paid.getHistorySave().getPopulation().size() - 1).intValue();
        quietly(() -> { paid.toggleNextMonth(); paid.toggleNextMonth(); return null; });
        check("and plays on: February, then March 1950", paid.getMonth() == DemoCap.CAP_MONTH + 2 && CityCalendar.format(paid.getMonth()).equals("March 1950"),
                CityCalendar.format(paid.getMonth()));
        quietly(() -> { for (int i = 0; i < 12; i++) paid.toggleNextMonth(); return null; });
        check("and into 1951, its people still there", CityCalendar.yearOf(paid.getMonth()) == 1951 && people > 0
                && paid.getHistorySave().getPopulation().get(paid.getHistorySave().getPopulation().size() - 1).intValue() > 0, CityCalendar.format(paid.getMonth()));

        out.println("--- 8. a new city in the demo build plays its own fifty years ---");
        DemoCap.demoBuild(true);
        quietly(() -> { b.openCity(Founding.defaults()); return null; });
        check("a new city is founded in the demo build, at January 1900", b.cityOpen() && g.getMonth() == Game.FOUNDING_MONTH, CityCalendar.format(g.getMonth()));
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        b.play();
        long until = System.currentTimeMillis() + 60_000;
        while (g.getMonth() < Game.FOUNDING_MONTH + 2 && System.currentTimeMillis() < until) {
            if (!b.clockRunning()) b.play();
            Thread.sleep(100);
        }
        if (b.clockRunning()) b.play();
        System.setOut(out);
        check("its clock runs", g.getMonth() >= Game.FOUNDING_MONTH + 2, CityCalendar.format(g.getMonth()));
        check("and no cap's line under its clock: the old city's cap did not come with it", b.cityOpen() && !b.clockRunning()
                && !b.headerWords().contains(DemoCap.clockWords()), b.headerWords().toString());
        b.close();
        check("in the whole run nothing reached the browser's door but the player's-game press", handed.size() == 1, handed.toString());
    }

    /* ----- the machinery ----- */

    /** What DemoCap's main prints, as Build EXE.bat reads it. */
    static String mainSays() {
        PrintStream real = System.out;
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        System.setOut(new PrintStream(said));
        try { DemoCap.main(new String[0]); } finally { System.setOut(real); }
        return said.toString().trim();
    }

    static <T> T quietly(java.util.concurrent.Callable<T> c) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try { return c.call(); } finally { System.setOut(real); }
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-120s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail == null || detail.isEmpty() ? "" : "  " + detail);
    }
}
