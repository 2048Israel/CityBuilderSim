package ham.citybuildersim;

import ham.citybuildersim.ui.FirstHourBench;

import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start and
 * the opening policies' defaults button now, the tour's stops and the advice box's next step as the batch's later slices
 * add them (FirstHour is the one source of their words).
 *
 * What it has to prove, so far:
 *   1. The quick start: a fresh profile's New city opens the founding screen with a spot chosen on the real Earth and
 *      the city named for its place, and once the spot's card is measured one press of Found the city founds the city
 *      and the opening policies come up; every choice is still there (Random spot, the search, the name field, the
 *      presets, the generated world), a name the player typed stays, and the page fits at 1536 x 864 and 1920 x 1080.
 *      A window made as every bench makes it opens the page as it was, so no bench waits on a globe measure it did not
 *      ask for.
 *   2. The defaults button: on a first city (no saved city in any slot nor the autosave of the window's save folder) the
 *      opening policies carry one button above the rows, FirstHour.DEFAULTS, the button Enter presses while nothing is
 *      staged; one press starts the city exactly as "Start the city" with nothing staged and "Start as it stands" do
 *      (every dial, the protected sectors, the decision log). Nothing is hidden. A later city's page is as it was, and
 *      the popup fits with the button at both sizes.
 *
 * WHY THIS EXISTS. A release-plan session went through Jerus's 0.9.312 screenshots of a new player's first five minutes
 * and found a name and a globe pick before Found would light, and a wall of promises before the city appeared. TOUR1
 * (Jerus, 2026-12-11, "Yes, send it") widened the tour into the first hour; each of its changes is held here in the
 * window a player has, never in a model alone.
 */
public class FirstHourCheck {

    static int fails = 0;

    private static final PrintStream out = System.out;

    /** The two windows every page must fit (FinancesPanelCheck's). */
    static final double[][] WINDOWS = {{1536, 864}, {1920, 1080}};

    /** The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. */
    static final long WAIT_MS = 120_000;

    /** How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. */
    static final long BENCH_QUIET_MS = 3_000;

    /** The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). */
    static final List<String> ROWS = List.of("Seniors", "The out of work", "The hungry", "Sectors");

    private FirstHourCheck() { }

    public static void main(String[] args) throws Exception {
        // Drawn in software, as the other window harnesses are.
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        String cannot = FirstHourBench.startJavaFx();
        if (cannot != null) {
            out.println("FirstHourCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            quickStart();
            defaultsButton();
        } catch (Throwable t) {
            t.printStackTrace(out);
            out.println("FAIL: " + t);
            fails++;
        }
        out.println(fails == 0 ? "FirstHourCheck: all OK" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ----- 1 ----- */

    static void quickStart() throws Exception {
        out.println("--- 1. the quick start: a fresh profile founds a city in one click ---");
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("quick");
            FirstHourBench b = bench(g, true, size);
            b.toMenu();
            check(at + ": a fresh profile's launch reaches the main menu, which has New city", b.hasButton("New city"), b.screen());
            b.press("New city");
            check(at + ": New city opens the founding screen", b.screen().equals(FirstHourBench.foundingScreen()), b.screen());
            check(at + ": the Earth's data is here, so the page stands on the real Earth", b.until(WAIT_MS, b::earthKnown) && b.onEarth());
            boolean chosen = b.until(WAIT_MS, () -> b.spotChosen() && !b.nameShown().isBlank());
            check(at + ": the page opens with a spot chosen and a name in its field, no press made", chosen, "spot " + b.spotChosen() + ", name \"" + b.nameShown() + "\"");
            String place = b.spotPlace();
            double[] spot = b.spot();
            check(at + ": the spot is a place of the Earth's data (" + place + ") on the globe, not a click", place != null && !place.isBlank()
                    && Math.abs(spot[0]) <= 90 && Math.abs(spot[1]) <= 180, java.util.Arrays.toString(spot));
            String name = b.nameShown();
            check(at + ": the name in its field is that place's, as FoundingName gives it: " + name, name.equals(FoundingName.fromPlace(place)));
            boolean lit = b.until(WAIT_MS, () -> b.enabled("Found the city"));
            check(at + ": Found the city lights once the spot's card is measured", lit && b.cardMeasured(), "card measured " + b.cardMeasured());
            choicesStay(at, b);
            List<String> faults = b.faults();
            check(at + ": the page fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": Found the city stands inside the window, over no other button and no word", b.over("Found the city").isEmpty(), b.over("Found the city").toString());
            quietly(() -> { b.press("Found the city"); return null; });
            check(at + ": one press of Found the city opens the opening policies", b.screen().equals(FirstHourBench.popup()), b.screen());
            check(at + ": ...on a city that exists: " + g.getCityName() + ", at its founding month", g.getCityName().equals(name) && g.getMonth() == Game.FOUNDING_MONTH,
                    g.getCityName() + " at month " + g.getMonth());
            double lat = g.getFounding().getEarthLat();
            check(at + ": ...founded on the spot picked, on the real Earth", Math.abs(lat - spot[0]) < 1e-3, lat + " against " + spot[0]);
            b.close();
        }
        choicesWork();
        asBenchesOpenIt();
    }

    /** Every choice the page had before is still on it, on the quick start's page. */
    static void choicesStay(String at, FirstHourBench b) throws Exception {
        List<String> said = b.words();
        check(at + ": Random spot is still a button", b.hasButton("Random spot"));
        check(at + ": the search is still a field to type a place in", b.searchOnShow());
        check(at + ": the name field can still be typed in", b.nameEditable());
        check(at + ": Earth and Generated are still the two chips of the world", b.hasButton("Earth") && b.hasButton("Generated"));
        List<String> missing = new ArrayList<>();
        for (Founding.Preset p : Founding.Preset.values()) if (p != Founding.Preset.CUSTOM && !said.contains(p.label())) missing.add(p.label());
        check(at + ": the presets are still its cards: Insane, Lean, Standard and Wealthy", missing.isEmpty(), "missing " + missing);
        check(at + ": ...and Set your own amounts is still a link", said.contains("Set your own amounts"));
    }

    /** What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. */
    static void choicesWork() throws Exception {
        double[] size = WINDOWS[1];
        Game g = game("choices");
        FirstHourBench b = bench(g, true, size);
        b.toMenu();
        b.press("New city");
        b.until(WAIT_MS, b::earthKnown);
        check("Random spot: the quick start's spot is there and measured before it is pressed", b.until(WAIT_MS, () -> b.spotChosen() && b.enabled("Found the city")));
        double[] first = b.spot();
        b.press("Random spot");
        boolean moved = b.until(WAIT_MS, () -> b.spotChosen() && !java.util.Arrays.equals(b.spot(), first) && b.enabled("Found the city"));
        String place = b.spotPlace();
        check("Random spot: pressed again it picks another place (" + place + ") and its card is measured", moved);
        check("Random spot: the city is named for the new place while nobody typed a name", b.nameShown().equals(FoundingName.fromPlace(place)), b.nameShown());

        b.typeName("Ashford");
        double[] second = b.spot();
        b.press("Random spot");
        moved = b.until(WAIT_MS, () -> !java.util.Arrays.equals(b.spot(), second) && b.enabled("Found the city"));
        check("Random spot: once a name is typed, another spot picked leaves it alone", moved && b.nameShown().equals("Ashford"), "moved " + moved + ", name \"" + b.nameShown() + "\"");

        b.press("Generated");
        check("the generated world: its chip opens the seed's page, as it did", b.words().contains("The same number makes the same coast, lakes and ore."));
        check("...and Found the city is lit at once with the typed name, no spot asked for", b.enabled("Found the city"));
        quietly(() -> { b.press("Found the city"); return null; });
        check("...one press founds Ashford on a generated world, not on the Earth", b.screen().equals(FirstHourBench.popup()) && g.getCityName().equals("Ashford")
                && Double.isNaN(g.getFounding().getEarthLat()), g.getCityName() + ", lat " + g.getFounding().getEarthLat());
        b.close();
    }

    /** A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. */
    static void asBenchesOpenIt() throws Exception {
        Game g = game("bench");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        b.toMenu();
        b.press("New city");
        b.until(WAIT_MS, b::earthKnown);
        Thread.sleep(BENCH_QUIET_MS);
        check("a window made as every bench makes it opens the founding page as before: on the Earth, no spot chosen, no name",
                b.onEarth() && !b.spotChosen() && b.nameShown().isEmpty(), "spot " + b.spotChosen() + ", name \"" + b.nameShown() + "\"");
        check("...with nothing measured and Found the city dark, so no bench waits on a globe measure it did not ask for", !b.cardMeasured() && !b.enabled("Found the city"));
        b.close();
    }

    /* ----- 2 ----- */

    static void defaultsButton() throws Exception {
        out.println("--- 2. the defaults button: a first city starts on the form's defaults in one click ---");
        Founding f = Founding.defaults();
        Game plain = game("plain");
        quietly(() -> { plain.newGame(f); return null; });
        List<String> firstWords = null;
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("button");
            FirstHourBench b = bench(g, false, size);
            quietly(() -> { b.found(f); return null; });
            check(at + ": the opening policies are up on the first city", b.screen().equals(FirstHourBench.popup()), b.screen());
            check(at + ": the button is on show: " + FirstHour.DEFAULTS, b.hasButton(FirstHour.DEFAULTS));
            check(at + ": ...it is the button Enter presses", b.isDefault(FirstHour.DEFAULTS));
            List<String> said = b.words();
            if (firstWords == null) firstWords = said;
            List<String> gone = new ArrayList<>();
            for (String row : ROWS) if (!said.contains(row)) gone.add(row);
            check(at + ": nothing is hidden: the four rows are still there", gone.isEmpty(), "missing " + gone);
            check(at + ": ...and Start as it stands and Start the city are still there", b.hasButton("Start as it stands") && b.hasButton("Start the city"));
            check(at + ": the button stands above the rows, one click past the form", b.top(FirstHour.DEFAULTS) < b.top(ROWS.get(0)),
                    b.top(FirstHour.DEFAULTS) + " against " + b.top(ROWS.get(0)));
            List<String> faults = b.faults();
            check(at + ": the popup fits with it: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": ...and its four rows still stand whole, nothing to scroll: the button takes no row of its own", b.scrollRoom() < 1, b.scrollRoom() + " px over");
            for (String button : List.of(FirstHour.DEFAULTS, "Start as it stands", "Start the city")) {
                check(at + ": \"" + button + "\" stands inside the window, over no other button and no word", b.over(button).isEmpty(), b.over(button).toString());
            }
            if (size == WINDOWS[1]) enterAndStaged(f);
            quietly(() -> { b.press(FirstHour.DEFAULTS); return null; });
            check(at + ": one press opens the city on its map, at its founding month", b.screen().equals(FirstHourBench.mapScreen()) && g.getMonth() == Game.FOUNDING_MONTH, b.screen());
            if (size == WINDOWS[1]) twins(g, f, plain);
            b.close();
        }
        laterCity(f, firstWords);
    }

    /** The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. */
    static void twins(Game byButton, Founding f, Game plain) throws Exception {
        Game start = startedBy("Start the city", f);
        Game stands = startedBy("Start as it stands", f);
        check("the defaults button's city promises nothing, protects no sector and has decided nothing: the city as founded", promisesNothing(byButton), what(byButton));
        sameBooks("the button's city and \"Start the city\" with nothing staged", byButton, start);
        sameBooks("the button's city and \"Start as it stands\"", byButton, stands);
        sameBooks("the button's city and the city newGame() founds, no window at all", byButton, plain);
        sameCity("the button's city and \"Start the city\" with nothing staged are the same save", byButton, start);
        sameCity("the button's city and \"Start as it stands\" are the same save", byButton, stands);
    }

    static Game startedBy(String button, Founding f) throws Exception {
        Game g = game("twin");
        FirstHourBench b = bench(g, false, WINDOWS[1]);
        quietly(() -> { b.found(f); return null; });
        check("the twin started by \"" + button + "\": nothing is staged on its popup", b.staged().isEmpty());
        quietly(() -> { b.press(button); return null; });
        check("...its city opens on its map", b.screen().equals(FirstHourBench.mapScreen()) && g.getMonth() == Game.FOUNDING_MONTH, b.screen());
        b.close();
        return g;
    }

    /** Enter on a first city: the defaults while nothing is staged, the staged set once something is. */
    static void enterAndStaged(Founding f) throws Exception {
        Game g = game("enter");
        FirstHourBench b = bench(g, false, WINDOWS[1]);
        quietly(() -> { b.found(f); return null; });
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        check("Enter on a first city's popup, nothing staged, opens the city as it was founded", b.screen().equals(FirstHourBench.mapScreen()) && promisesNothing(g), what(g));
        b.close();

        Game h = game("enter-staged");
        FirstHourBench c = bench(h, false, WINDOWS[1]);
        quietly(() -> { c.found(f); return null; });
        c.stage("foodAssistance", .05);
        check("with a dial staged, the defaults button is no longer the button Enter presses, and is still on show", !c.isDefault(FirstHour.DEFAULTS) && c.hasButton(FirstHour.DEFAULTS), c.staged().toString());
        quietly(() -> { c.key(KeyCode.ENTER); return null; });
        double food = FirstHourBench.dialNow("foodAssistance", h.getEconomyManager().getTaxPolicy());
        check("...and Enter starts the city with the dial staged, as it always did: food assistance is " + food, c.screen().equals(FirstHourBench.mapScreen()) && Math.abs(food - .05) < 1e-12, c.screen());
        c.close();

        Game k = game("press-staged");
        FirstHourBench d = bench(k, false, WINDOWS[1]);
        quietly(() -> { d.found(f); return null; });
        d.stage("foodAssistance", .05);
        quietly(() -> { d.press(FirstHour.DEFAULTS); return null; });
        check("the defaults button, pressed over a staged dial, is the defaults: the dial is not put on the city", d.screen().equals(FirstHourBench.mapScreen()) && promisesNothing(k), what(k));
        d.close();
    }

    /** A city that is not the first: the same page, without the button. */
    static void laterCity(Founding f, List<String> firstWords) throws Exception {
        for (String where : List.of("slot 10", "the autosave")) {
            Game g = game("later");
            quietly(() -> {
                g.newGame(f);
                if (where.equals("slot 10")) g.saveGame(10); else { g.autosave("first hour"); g.awaitSaves(); }
                return null;
            });
            int slot = where.equals("slot 10") ? 10 : GameFiles.AUTOSAVE_SLOT;
            check("fixture: the scratch folder holds a saved city in " + where, Files.isRegularFile(g.getGameFiles().saveFile(slot)));
            for (double[] size : WINDOWS) {
                String at = where + ", " + (int) size[0] + " x " + (int) size[1];
                FirstHourBench b = bench(g, false, size);
                quietly(() -> { b.found(f); return null; });
                check(at + ": the opening policies are up on the new city", b.screen().equals(FirstHourBench.popup()), b.screen());
                check(at + ": the defaults button is not on show", !b.hasButton(FirstHour.DEFAULTS));
                List<String> expected = new ArrayList<>(firstWords);
                expected.remove(FirstHour.DEFAULTS);
                check(at + ": the page is as it was: a first city's words less the button", b.words().equals(expected), firstOff(b.words(), expected));
                List<String> faults = b.faults();
                check(at + ": ...and it fits", faults.isEmpty(), faults.toString());
                if (size == WINDOWS[0]) {
                    quietly(() -> { b.key(KeyCode.ENTER); return null; });
                    check(at + ": Enter starts the city, as it always did", b.screen().equals(FirstHourBench.mapScreen()), b.screen());
                }
                b.close();
            }
        }
    }

    /* ----- what a city promises, and the saves ----- */

    /** Every dial the popup reads, in its order. */
    static List<Double> dials(Game g) {
        List<Double> out = new ArrayList<>();
        for (String key : FirstHourBench.dialKeys()) out.add(FirstHourBench.dialNow(key, g.getEconomyManager().getTaxPolicy()));
        return out;
    }

    /** The sectors protected, by key. */
    static List<String> protectedSectors(Game g) {
        return g.getSectors().all().stream().filter(g::isAutoSubsidised).map(Sector::key).sorted().toList();
    }

    /** The decision log, a line an entry. */
    static List<String> decisions(Game g) {
        return g.getDecisions().entries().stream().map(e -> e.month() + " " + e.kind() + " " + e.label()).toList();
    }

    static String what(Game g) { return "dials " + dials(g) + ", protected " + protectedSectors(g) + ", decisions " + decisions(g); }

    static boolean promisesNothing(Game g) {
        return dials(g).stream().allMatch(v -> v == 0) && protectedSectors(g).isEmpty() && decisions(g).isEmpty();
    }

    /** Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. */
    static void sameBooks(String label, Game one, Game two) {
        boolean same = dials(one).equals(dials(two)) && protectedSectors(one).equals(protectedSectors(two)) && decisions(one).equals(decisions(two));
        check(label + " have the same dials, protected sectors and decision log", same, what(one) + " against " + what(two));
    }

    /** Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). */
    static void sameCity(String label, Game one, Game two) throws Exception {
        com.google.gson.JsonElement a = SaveFileCheck.handSave(one), b = SaveFileCheck.handSave(two);
        List<String> off = SaveFileCheck.jsonDiff(a.getAsJsonObject(), b.getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp"));
        check(label + ", at month " + one.getMonth(), off.isEmpty() && one.getMonth() == two.getMonth(), off.toString());
    }

    static String firstOff(List<String> a, List<String> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) + " against " + b.get(i);
        return a.size() + " words against " + b.size();
    }

    /* ----- the fixtures ----- */

    static int used = 0;

    /** A city on its own scratch folder: never one of the real saves. */
    static Game game(String label) {
        return new Game(GameFiles.scratch("first-hour-" + label + "-" + used++));
    }

    /** The real window on a city, launched as a player's or as every bench makes it, at a size. */
    static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception {
        GamePrefs prefs = GamePrefs.load(g.getGameFiles());
        prefs.setFullScreen(false);
        prefs.save(g.getGameFiles());
        return quietly(() -> new FirstHourBench(g, launched, size[0], size[1]));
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
