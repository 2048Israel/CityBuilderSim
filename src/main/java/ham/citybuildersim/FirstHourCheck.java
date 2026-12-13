package ham.citybuildersim;

import ham.citybuildersim.ui.FirstHourBench;
import ham.citybuildersim.ui.Palette;

import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the
 * opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a founding, its stops
 * on the real controls and what it leaves behind (FirstHour is the one source of their words).
 *
 * What it has to prove:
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
 *   3. The advice box always names a next step: the model's FirstHour.next() on cities founded as a player founds one
 *      (PLAY, then BUILD, DEBT, POLICIES as each is seen or done, then PLAY paused or QUIET running, never none); on a
 *      city played month by month, every month the row carries an alert with a page the box names the first such alert
 *      and the page the game gives it; and in the real window, at both sizes, month by month, the console's words are
 *      never "nothing to suggest", where the advice has no tile they are next()'s words whole inside the console, and a
 *      click on them does the step's own action (the clock runs; Build, Borrow and Policy open and the box moves on; an
 *      alert's page opens as its card opens it).
 *   4. The tutorial is offered when a city is founded in a player's window, once the opening policies close and the city is
 *      open (FirstHour.OFFER, its two buttons, the clock standing; Enter takes it, Esc skips it); Skip is one press and
 *      the city is the city a twin founded without the offer has (month, money, buildings, the same save); it is asked at
 *      every founding; a save loaded through the Load page's own load, or by Continue, is never offered it, nor is a
 *      window made as every bench makes it.
 *   5. Every stop stands on a real control, on show: at 1536 x 864 and 1920 x 1080, walked by Next on a founded city, the
 *      stop's page is the one on show, its control is found by its id, shown and whole inside the window, the ring is round
 *      it, the card shows the stop's words whole inside the window and covers no part of the control, and neither Space nor
 *      a press or the wheel on the page beneath changes anything; the card is placed again when the window is resized.
 *      FirstHour.RAIL's keys are the rail's own, in its order, and the stops are in Jerus's order: build, auto, debt,
 *      policies, the rail, play.
 *   6. Skipping or finishing leaves the city untouched and the clock as it was: the same month, money, buildings and save,
 *      the screen that was on show, the clock running at its speed or paused as it was; the menu's Tutorial opens the tour
 *      again in a city and is not there with no city open, and the menu with it fits at both sizes.
 *   7. The first hour's labels say it plainly (the relabels): on a city founded as a player founds one and on a played one
 *      (a second year, in debt, its wealth past five years of revenue), in the window at both sizes, each relabelled label the
 *      city shows is on show and is its constant (the INFLATION tile's first rate, the OUT OF WORK tile's line, the GDP tile's
 *      second-year line, the console's debt link, rollover tail and OWED note, the alert chip's four names, the government's
 *      wealth bands), and none of the old words is on show anywhere in the window; where a label cannot be caused on the
 *      bench it is held through the model or the screen's own builder, and the label says so. The strip, the console and the
 *      page still fit.
 *   Where cbs.tour.pictures names a folder, section 5 writes a PNG of every stop, section 4 one of the offer, and sections 1 to 3
 *   the first five minutes: the founding page as it opens, the opening policies with the defaults button, the advice box at
 *   the founding month and on the played city.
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
            nextStep();
            offered();
            stops();
            leavesNothing();
            labels();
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
            check(at + ": ...and the spot is a good first city (FoundingScreen.goodStart, of at most " + FirstHourBench.quickTries()
                    + " draws): a river or lake in reach, no desert or ice, ground to found on", b.goodStart(), b.cardWarnings().toString());
            // The picture once the page is ready to found: the button lit, and the globe drawn (only where pictures are asked for).
            if (PICTURES != null && !PICTURES.isBlank()) b.until(WAIT_MS, () -> b.words().stream().noneMatch(w -> w.startsWith("Drawing the Earth")));
            picture(b, "1-founding-quick-start", size);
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

        // Generated pressed while the quick start still draws (REV-TOUR1 2): what the draws bring back must not land on the generated page.
        check("Generated pressed while the quick start's draws are on the worker: their spot and seed are dropped, the page keeps the seed it showed (the one Found founds)",
                b.generatedDuringQuickStart());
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
            picture(b, "2-opening-defaults", size);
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

    /* ----- 3 ----- */

    /** The row with nothing on it: an input of next(), for the steps that stand where no alert does. */
    static final Alerts.View NO_ALERT = new Alerts.View(List.of(), List.of());

    /** The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). */
    static final int ROW_MONTHS = 400;

    /** How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. */
    static final int SEVERAL_KINDS = 8;

    /** ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). */
    static final int ROW_LEAST = 200;

    /** The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. */
    static final double NEXT_WIDTH = FirstHourBench.nextWidth();

    /** The months of the real window stepped by hand, a city each. */
    static final int BENCH_MONTHS = 24;

    /** The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). */
    static final int PLAYED_MONTHS = 120;

    static void nextStep() throws Exception {
        out.println("--- 3. the advice box always names a next step, the game's own action ---");
        theSequence();
        everyWarningNamesItsPage();
        onTheBench();
    }

    /** A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. */
    static Game founded(String label, int months) throws Exception {
        Game g = game(label);
        quietly(() -> { g.newGame(Founding.defaults()); if (months > 0) g.simulateMonths(months); return null; });
        return g;
    }

    /** A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. */
    static boolean borrowed(Game g) throws Exception {
        Borrowing.Ask none = new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false);
        Borrowing.Ask ask = none.with(4 * Borrowing.minimum(g, none));
        DebtQuote shown = quietly(() -> Borrowing.quote(g, ask));
        Borrowing.Booked booked = quietly(() -> Borrowing.issue(g, ask, shown));
        return booked.issued();
    }

    /** What next() names for a city, its row, the clock and the steps seen. */
    static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step... seen) {
        Set<FirstHour.Step> steps = EnumSet.noneOf(FirstHour.Step.class);
        steps.addAll(List.of(seen));
        return FirstHour.next(g, row, running, steps);
    }

    static boolean names(FirstHour.Next n, FirstHour.Step step, String words) {
        return n != null && n.step() == step && words.equals(n.words()) && n.alert() == null && n.page() == null;
    }

    /** (a) The first hour's sequence, in the model, without the toolkit. */
    static void theSequence() throws Exception {
        out.println("(a) the sequence, a city founded as a player founds one");
        Game fresh = founded("next-fresh", 0);
        Alerts.View freshRow = fresh.getAlerts().view(fresh);
        check("fixture: the city founded stands at its founding month with nothing on its row", fresh.getMonth() == Game.FOUNDING_MONTH && freshRow.row().isEmpty(),
                "month " + fresh.getMonth() + ", row " + freshRow.row().size());
        check("at the founding month, paused, the step is PLAY, in FirstHour.PLAY's words", names(next(fresh, freshRow, false), FirstHour.Step.PLAY, FirstHour.PLAY),
                String.valueOf(next(fresh, freshRow, false)));
        check("...whatever the player has seen: PLAY is the first thing a founded city asks", names(next(fresh, freshRow, false, FirstHour.Step.BUILD, FirstHour.Step.DEBT, FirstHour.Step.POLICIES),
                FirstHour.Step.PLAY, FirstHour.PLAY));
        check("at the founding month with the clock running, nothing seen and no alert, the step is BUILD", names(next(fresh, freshRow, true), FirstHour.Step.BUILD, FirstHour.BUILD));

        Game g = founded("next-played", 1);
        check("fixture: a month on, the city has run, owes nothing, builds nothing by itself and has decided nothing",
                g.getMonth() > Game.FOUNDING_MONTH && g.getCityDebt() == 0 && !g.getAutoBuilder().isOn() && g.getDecisions().size() == 0,
                "month " + g.getMonth() + ", debt " + g.getCityDebt() + ", auto " + g.getAutoBuilder().isOn() + ", decisions " + g.getDecisions().size());
        for (boolean running : List.of(false, true)) {
            String clock = running ? "running" : "paused";
            check("past the founding month, " + clock + ", nothing seen and no alert: BUILD", names(next(g, NO_ALERT, running), FirstHour.Step.BUILD, FirstHour.BUILD),
                    String.valueOf(next(g, NO_ALERT, running)));
            check("...Build seen: Borrow is suggested only if a project needs funding, " + clock,
                    names(next(g, NO_ALERT, running, FirstHour.Step.BUILD), FirstHour.Step.DEBT,
                            "If a project needs funding, open Borrow to see what it would cost."));
            check("...Build and Borrow seen: POLICIES, " + clock, names(next(g, NO_ALERT, running, FirstHour.Step.BUILD, FirstHour.Step.DEBT), FirstHour.Step.POLICIES, FirstHour.POLICIES));
        }
        check("...Build, Borrow and Policy seen, the clock paused: PLAY again", names(next(g, NO_ALERT, false, FirstHour.Step.BUILD, FirstHour.Step.DEBT, FirstHour.Step.POLICIES),
                FirstHour.Step.PLAY, FirstHour.PLAY));
        check("...Build, Borrow and Policy seen, the clock running: QUIET", names(next(g, NO_ALERT, true, FirstHour.Step.BUILD, FirstHour.Step.DEBT, FirstHour.Step.POLICIES),
                FirstHour.Step.QUIET, FirstHour.QUIET));

        Game auto = founded("next-auto", 1);
        auto.getAutoBuilder().setOn(true, null);
        check("automatic building on stands for Build seen: DEBT with nothing seen", auto.getAutoBuilder().isOn() && names(next(auto, NO_ALERT, false), FirstHour.Step.DEBT, FirstHour.TRY_BORROW),
                String.valueOf(next(auto, NO_ALERT, false)));
        check("...and Borrow seen after it: POLICIES", names(next(auto, NO_ALERT, false, FirstHour.Step.DEBT), FirstHour.Step.POLICIES, FirstHour.POLICIES));

        Game owing = founded("next-owing", 1);
        boolean issued = borrowed(owing);
        check("fixture: a real borrowing (Borrowing.issue) was booked and the city owes: " + Math.round(owing.getCityDebt()), issued && owing.getCityDebt() > 0, "issued " + issued);
        FirstHour.Next afterBorrowing = next(owing, NO_ALERT, false, FirstHour.Step.BUILD);
        check("a real borrowing is not a policy: it logs a borrowing, and with Build seen the box names POLICIES next",
                names(afterBorrowing, FirstHour.Step.POLICIES, FirstHour.POLICIES)
                        && owing.getDecisions().entries().stream().anyMatch(e -> e.kind().equals(DecisionLog.BORROWING)),
                afterBorrowing + ", decisions " + owing.getDecisions().entries().stream().map(DecisionLog.Entry::kind).toList());
        Game owes = founded("next-owes", 1);
        owes.getDebtManager().addLongTermBond(1000, 120, owes.getMonth(), .05);
        owes.priceTheDebtMarket();
        owes.getDebtManager().updateInterest();
        check("fixture: a bond is on the books with no decision logged, so the city owes and has decided nothing", owes.getCityDebt() > 0 && owes.getDecisions().size() == 0,
                "debt " + owes.getCityDebt() + ", decisions " + owes.getDecisions().size());
        check("...owing stands for Borrow seen: with Build seen, POLICIES", names(next(owes, NO_ALERT, false, FirstHour.Step.BUILD), FirstHour.Step.POLICIES, FirstHour.POLICIES),
                String.valueOf(next(owes, NO_ALERT, false, FirstHour.Step.BUILD)));

        Game decided = founded("next-decided", 1);
        Sector sector = decided.getSectors().all().get(0);
        decided.setAutoSubsidised(sector, true);
        check("fixture: a real policy setter logged a decision (a standing subsidy for " + sector.key() + ")", decided.getDecisions().size() > 0, "decisions " + decided.getDecisions().size());
        check("a decision of Policy's own kinds stands for Policy seen: with Build and Borrow seen, PLAY paused", names(next(decided, NO_ALERT, false, FirstHour.Step.BUILD, FirstHour.Step.DEBT),
                FirstHour.Step.PLAY, FirstHour.PLAY));
        check("...and QUIET with the clock running", names(next(decided, NO_ALERT, true, FirstHour.Step.BUILD, FirstHour.Step.DEBT), FirstHour.Step.QUIET, FirstHour.QUIET));

        // Never none: every city above, the clock either way, every set of steps seen (2^6 of them), the row empty and as it stands.
        int cases = 0;
        List<String> bad = new ArrayList<>();
        for (Game city : List.of(fresh, g, auto, owing, owes, decided)) for (Alerts.View row : List.of(NO_ALERT, city.getAlerts().view(city))) for (boolean running : List.of(false, true)) {
            for (int mask = 0; mask < 1 << FirstHour.Step.values().length; mask++) {
                Set<FirstHour.Step> seen = EnumSet.noneOf(FirstHour.Step.class);
                for (FirstHour.Step step : FirstHour.Step.values()) if ((mask >> step.ordinal() & 1) == 1) seen.add(step);
                FirstHour.Next n = FirstHour.next(city, row, running, seen);
                cases++;
                if (n == null || n.step() == null || n.words() == null || n.words().isBlank() || n.words().toLowerCase().contains("nothing to suggest")
                        || n.step() == FirstHour.Step.WARNING && (n.alert() == null || n.page() == null)) bad.add(city.getCityName() + " " + running + " " + seen + " -> " + n);
            }
        }
        check("never none: " + cases + " cases (every city, the clock either way, every set seen, the row empty and as it stands) each name a step in words", bad.isEmpty(),
                bad.isEmpty() ? "" : bad.subList(0, Math.min(3, bad.size())).toString());
    }

    /** (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. */
    static void everyWarningNamesItsPage() throws Exception {
        out.println("(b) every advice line under a warning is the game's own action for it, by name");
        Game g = founded("next-row", 0);
        g.getAutoBuilder().setOn(true, null);
        Set<FirstHour.Step> none = EnumSet.noneOf(FirstHour.Step.class), all = EnumSet.allOf(FirstHour.Step.class);
        Set<Alerts.Kind> carried = EnumSet.noneOf(Alerts.Kind.class), named = EnumSet.noneOf(Alerts.Kind.class);
        Set<Alerts.Page> pages = EnumSet.noneOf(Alerts.Page.class);
        List<String> wrong = new ArrayList<>();
        int months = 0, withWarning = 0, behindAnother = 0, dismissed = 0, clearedRows = 0;
        List<String> quietWords = new ArrayList<>(), putAway = new ArrayList<>();
        while (months < ROW_MONTHS && (carried.size() < SEVERAL_KINDS || months < ROW_LEAST)) {
            quietly(() -> { g.simulateMonths(1); return null; });
            months++;
            Alerts.View row = g.getAlerts().view(g);
            for (Alerts.Alert a : row.row()) carried.add(a.kind());
            Alerts.Alert first = firstWithAPage(row);
            if (first != null) {
                withWarning++;
                named.add(first.kind());
                pages.add(first.reading().pages().get(0));
                if (first != row.row().get(0)) behindAnother++;
            }
            checkMonth(g, row, first, wrong);
            // Twice a hundred months the player dismisses what the box names: the box moves to the next on the row, or on to the sequence.
            if (first != null && months % 100 == 0) {
                g.getAlerts().dismiss(g, first.kind());
                dismissed++;
                Alerts.View after = g.getAlerts().view(g);
                Alerts.Alert second = firstWithAPage(after);
                if (after.row().stream().anyMatch(a -> a.kind() == first.kind())) wrong.add("m" + g.getMonth() + ": " + first.kind() + " still on the row after Dismiss");
                checkMonth(g, after, second, wrong);
                // The first time, the player puts the whole row away (REV-TOUR1's finding 1): the conditions still hold, so
                // the box may say the row is empty and never that nothing is short.
                if (clearedRows == 0) {
                    for (Alerts.Alert a : after.row()) g.getAlerts().dismiss(g, a.kind());
                    Alerts.View cleared = g.getAlerts().view(g);
                    clearedRows++;
                    FirstHour.Next n = FirstHour.next(g, cleared, true, all);
                    quietWords.add("m" + g.getMonth() + ": row " + cleared.row().size() + ", put away and open " + cleared.dismissed().size() + ", "
                            + n.step() + " \"" + n.words() + "\"");
                    if (!cleared.row().isEmpty() || cleared.dismissed().isEmpty() || n.step() != FirstHour.Step.QUIET
                            || n.words().toLowerCase(java.util.Locale.ROOT).contains("nothing is short")) putAway.add(quietWords.get(quietWords.size() - 1));
                }
            }
        }
        out.println("   played " + months + " months: " + withWarning + " with a warning the box names, the row carried " + carried.size() + " kinds " + carried
                + "; the box named " + named.size() + " kinds, " + pages.size() + " pages " + pages + "; " + behindAnother + " months the first with a page was not the row's first, "
                + dismissed + " dismissals followed");
        check("fixture: the played city's row carried several kinds (" + carried.size() + " of at least " + SEVERAL_KINDS + ") within " + ROW_MONTHS + " months", carried.size() >= SEVERAL_KINDS,
                carried.size() + " in " + months + " months");
        check("fixture: months with a warning on the row were played (" + withWarning + " of " + months + ")", withWarning > 0);
        check("every month the row has an alert with a page, next() is WARNING naming the first such alert, its page and the game's words for both: " + withWarning + " months, "
                + named.size() + " kinds", wrong.isEmpty(), wrong.isEmpty() ? "" : wrong.size() + " wrong, first " + wrong.subList(0, Math.min(2, wrong.size())));
        check("...and a month with an empty row is never WARNING: the clock and the seen steps change nothing under a warning", wrong.stream().noneMatch(w -> w.contains("on an empty row")),
                wrong.toString());
        check("with the whole row put away and its conditions still open, the clock running and every step seen, the box says QUIET in words that claim no more "
                + "than the row shows, never that nothing is short (REV-TOUR1 1; FirstHour.QUIET \"" + FirstHour.QUIET + "\")",
                clearedRows == 1 && putAway.isEmpty(), clearedRows + " rows put away: " + quietWords);
        // Every page the alerts name is one the window's alert card opens (AlertsScreen.go is a switch over Alerts.Page, whole by the compiler): none is left for the box to invent.
        check("the box names only pages the Alerts model gives: " + pages.size() + " pages seen, each one an Alerts.Page the card's button opens", EnumSet.allOf(Alerts.Page.class).containsAll(pages));
    }

    static Alerts.Alert firstWithAPage(Alerts.View row) {
        for (Alerts.Alert a : row.row()) if (!a.reading().pages().isEmpty()) return a;
        return null;
    }

    /** One month of (b): next() against the row, with the clock either way and nothing or everything seen. */
    static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong) {
        for (boolean running : List.of(false, true)) for (Set<FirstHour.Step> seen : List.of(EnumSet.noneOf(FirstHour.Step.class), EnumSet.allOf(FirstHour.Step.class))) {
            FirstHour.Next n = FirstHour.next(g, row, running, seen);
            String when = "m" + g.getMonth() + " " + (running ? "running" : "paused") + " seen " + seen.size();
            if (first == null) {
                if (n.step() != FirstHour.Step.WARNING) continue;
                if (row.row().isEmpty()) wrong.add(when + ": WARNING on an empty row");
                // No alert on the row names a page (none does today): the sequence done and the clock running, the row's first at its group's page.
                else if (!running || n.alert() != row.row().get(0)
                        || n.page() != Alerts.groupOf(n.alert().kind()).home()) wrong.add(when + ": WARNING without a page on the row, not the row's first at its group's page");
                continue;
            }
            Alerts.Page page = first.reading().pages().get(0);
            boolean ok = n.step() == FirstHour.Step.WARNING && n.alert() == first && n.page() == page && n.words().equals(FirstHour.warningWords(first, page))
                    && n.words().contains(first.title()) && n.words().contains(page.label());
            if (!ok) wrong.add(when + ": " + n.step() + " \"" + n.words() + "\" against " + first.kind() + " \"" + FirstHour.warningWords(first, page) + "\"");
        }
    }

    /* ----- 3 (c): the real window ----- */

    /** What a run of months on the bench read of the advice box. */
    static final class Tally {
        int months, tiles, links, fewestLast = Integer.MAX_VALUE;
        double widest, tallest;
        final Map<FirstHour.Step, Integer> steps = new EnumMap<>(FirstHour.Step.class);
        final List<String> said = new ArrayList<>(), off = new ArrayList<>(), notLink = new ArrayList<>(), faults = new ArrayList<>();
    }

    static void onTheBench() throws Exception {
        out.println("(c) the real window: the console's words, month by month, and a click on them");
        Game played = founded("next-bench-played", 0);
        played.getAutoBuilder().setOn(true, null);
        quietly(() -> { played.simulateMonths(PLAYED_MONTHS); return null; });
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            foundedOnTheBench(at, size);
            playedOnTheBench(at, size, played);
        }
    }

    /**
     * A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its
     * slowest, so no month lands on the way), then 24 months by hand.
     */
    static void foundedOnTheBench(String at, double[] size) throws Exception {
        Game g = game("next-bench");
        FirstHourBench b = bench(g, false, size);
        quietly(() -> { b.found(Founding.defaults()); return null; });
        quietly(() -> { b.press("Start the city"); return null; });
        b.quickOnLeft();
        check(at + ": a city founded opens on its map with the console on show", b.screen().equals(FirstHourBench.mapScreen()) && b.consoleShown(), b.screen());
        Tally t = new Tally();
        adviceNow(b, t, "founded");
        check(at + ": at the founding month, paused, the advice says PLAY in FirstHour.PLAY's words, as a link: " + b.adviceWords(),
                b.expectedNext().step() == FirstHour.Step.PLAY && (FirstHour.PLAY + " ›").equals(b.adviceWords()) && b.adviceIsLink(), b.adviceWords());
        picture(b, "3-advice-play", size);
        String style = b.adviceStyle();
        check(at + ": ...the link is the accent's, the hand under the pointer, underlined only under it", style != null && style.contains(Palette.ACCENT) && style.contains("-fx-cursor: hand")
                && style.contains("-fx-underline: false"), style);

        // The clock at its slowest (the arrows' own path): a month takes 50 seconds, so none lands while the clicks below are made.
        for (int i = 0; i < 4; i++) quietly(() -> { b.key(KeyCode.LEFT); return null; });
        quietly(() -> { b.clickAdvice(); return null; });
        check(at + ": a click on PLAY runs the clock, as the play button does", b.running());
        FirstHour.Next moved = b.expectedNext();
        check(at + ": ...and the box moves on from PLAY to " + moved.step() + ", its words on show", moved.step() == FirstHour.Step.BUILD && b.adviceWords() != null
                && (moved.words() + " ›").equals(b.adviceWords()) && g.getMonth() == Game.FOUNDING_MONTH, moved.step() + " / " + b.adviceWords() + " / month " + g.getMonth());
        adviceNow(b, t, "playing");

        quietly(() -> { b.clickAdvice(); return null; });
        check(at + ": a click on BUILD opens Build's screen, and Build is seen", b.screen().equals(FirstHourBench.buildScreen()) && b.seen().contains(FirstHour.Step.BUILD), b.screen() + " " + b.seen());
        b.toGround();
        check(at + ": ...back on the map the box has moved on to DEBT", b.expectedNext().step() == FirstHour.Step.DEBT && (FirstHour.TRY_BORROW + " ›").equals(b.adviceWords()), b.adviceWords());
        adviceNow(b, t, "debt");
        quietly(() -> { b.clickAdvice(); return null; });
        check(at + ": a click on DEBT opens the Finances tab's Borrow page, and Borrow is seen", b.screen().equals(FirstHourBench.financesScreen()) && "Borrow".equals(b.financeArea())
                && b.seen().contains(FirstHour.Step.DEBT), b.screen() + " " + b.financeArea() + " " + b.seen());
        b.toGround();
        check(at + ": ...and the box has moved on to POLICIES", b.expectedNext().step() == FirstHour.Step.POLICIES && (FirstHour.POLICIES + " ›").equals(b.adviceWords()), b.adviceWords());
        adviceNow(b, t, "policies");
        quietly(() -> { b.clickAdvice(); return null; });
        check(at + ": a click on POLICIES opens Policy, and Policy is seen", b.screen().equals(FirstHourBench.policyScreen()) && b.seen().contains(FirstHour.Step.POLICIES), b.screen() + " " + b.seen());
        b.toGround();
        check(at + ": ...and with all three seen and the clock running, the box says QUIET", b.expectedNext().step() == FirstHour.Step.QUIET && (FirstHour.QUIET + " ›").equals(b.adviceWords()),
                b.adviceWords());
        adviceNow(b, t, "quiet");
        quietly(() -> { b.clickAdvice(); return null; });
        check(at + ": a click on QUIET opens City History", b.screen().equals(FirstHourBench.historyScreen()), b.screen());
        quietly(() -> { b.key(KeyCode.SPACE); return null; });
        b.toGround();
        check(at + ": Space pauses the clock, and at the founding month the box says PLAY again", !b.running() && b.expectedNext().step() == FirstHour.Step.PLAY
                && (FirstHour.PLAY + " ›").equals(b.adviceWords()), b.running() + " / " + b.adviceWords());
        report(at + " on a city founded, the first steps by click", t);

        Tally months = new Tally();
        for (int m = 1; m <= BENCH_MONTHS; m++) {
            quietly(() -> { b.stepMonth(); return null; });
            adviceNow(b, months, "month " + g.getMonth());
        }
        report(at + " on a city founded, " + BENCH_MONTHS + " months by hand", months);
        b.close();
    }

    /** A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. */
    static void playedOnTheBench(String at, double[] size, Game played) throws Exception {
        FirstHourBench b = bench(played, false, size);
        quietly(() -> { b.openCity(); return null; });
        b.quickOnLeft();
        check(at + ": a city played " + played.getMonth() + " months opens on its map with the console on show", b.consoleShown(), b.screen());
        Tally t = new Tally();
        adviceNow(b, t, "opened");
        picture(b, "3-advice-played-" + played.getMonth(), size);
        for (int m = 1; m <= BENCH_MONTHS; m++) {
            quietly(() -> { b.stepMonth(); return null; });
            adviceNow(b, t, "month " + played.getMonth());
        }
        report(at + " on a played city, " + BENCH_MONTHS + " months by hand", t);

        FirstHour.Next want = b.expectedNext();
        check(at + ": the played city's box names a warning: " + want.words(), want.step() == FirstHour.Step.WARNING && b.adviceTiles() == 0
                && (want.words() + " ›").equals(b.adviceWords()), want.step() + " / " + b.adviceWords());
        if (want.step() == FirstHour.Step.WARNING && b.adviceTiles() == 0) {
            quietly(() -> { b.clickAdvice(); return null; });
            String byLink = b.screen();
            b.toGround();
            quietly(() -> { b.openAlertPage(want.page(), want.alert().kind()); return null; });
            String byCard = b.screen();
            check(at + ": a click on the warning opens the page the alert's card button opens (" + want.page().label() + "): " + byLink,
                    !byLink.equals(FirstHourBench.mapScreen()) && byLink.equals(byCard), byLink + " against " + byCard);
        }
        b.close();
    }

    /** One month of the console, as the player reads it. */
    static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception {
        t.months++;
        for (String w : b.consoleWords()) if (w.toLowerCase().contains("nothing to suggest")) t.said.add(when + ": \"" + w + "\"");
        FirstHour.Next want = b.expectedNext();
        if (b.adviceTiles() > 0) {
            t.tiles++;
        } else {
            t.links++;
            t.steps.merge(want.step(), 1, Integer::sum);
            String got = b.adviceWords();
            if (got == null || !got.equals(want.words() + " ›")) t.off.add(when + ": \"" + got + "\" against \"" + want.words() + " ›\"");
            if (got != null && (got.contains("…") || got.contains("..."))) t.off.add(when + ": cut with an ellipsis: \"" + got + "\"");
            if (!b.adviceIsLink()) t.notLink.add(when);
            double[] words = b.adviceBox(), wing = b.quickWingBox();
            if (words != null) {
                t.widest = Math.max(t.widest, words[2]);
                t.tallest = Math.max(t.tallest, words[3]);
            }
            t.fewestLast = Math.min(t.fewestLast, b.lastTiles());
            if (words != null && (words[0] < wing[0] - .5 || words[0] + words[2] > wing[0] + wing[2] + .5)) t.faults.add(when + ": the words stand past their wing");
        }
        for (String f : b.consoleFaults()) t.faults.add(when + ": " + f);
    }

    static void report(String what, Tally t) {
        out.println("   " + what + ": " + t.months + " readings, " + t.links + " with the next step's words, " + t.tiles + " with tiles; steps " + t.steps
                + (t.links == 0 ? "" : "; the words stood up to " + Math.round(t.widest) + " x " + Math.round(t.tallest) + " px (NEXT_WIDTH " + Math.round(NEXT_WIDTH) + ", the wing " + Math.round(FirstHourBench.wingTall()) + " px tall), YOUR LAST showed "
                + t.fewestLast + " tiles at the fewest"));
        check(what + ": the console never says \"nothing to suggest\" (" + t.months + " readings)", t.said.isEmpty(), first(t.said));
        check(what + ": fixture: the advice had no tile, so the next step stood in its place, in some months (" + t.links + " of " + t.months + ")", t.links > 0);
        check(what + ": where the advice has no tile its words are next()'s, whole, no ellipsis (" + t.links + " readings)", t.off.isEmpty(), first(t.off));
        check(what + ": ...as a link: a click and the hand (" + t.links + " readings)", t.notLink.isEmpty(), first(t.notLink));
        check(what + ": the console stands inside its window and its wing, none cut, none over other words, none nearer than its padding to the edge", t.faults.isEmpty(), first(t.faults));
    }

    static String first(List<String> list) {
        return list.isEmpty() ? "" : list.size() + " wrong, first " + list.get(0);
    }

    /* ----- 4 ----- */

    /** Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). */
    static final String PICTURES = System.getProperty("cbs.tour.pictures");

    /** A city's month, money and buildings, for "the same city" between two moments. */
    record Books(int month, double cash, String buildings) {}

    static Books books(Game g) { return new Books(g.getMonth(), g.getCash(), FirstHourBench.buildings(g)); }

    /** A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). */
    static void foundAndStart(FirstHourBench b, Founding f) throws Exception {
        quietly(() -> { b.found(f); return null; });
        quietly(() -> { b.press(FirstHour.DEFAULTS); return null; });
    }

    /** A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. */
    static void picture(FirstHourBench b, String name, double[] size) throws Exception {
        if (PICTURES == null || PICTURES.isBlank()) return;
        b.tourPicture(new java.io.File(PICTURES), name + "-" + (int) size[0] + "x" + (int) size[1]);
    }

    static void offered() throws Exception {
        out.println("--- 4. the tutorial is offered when a city is founded, and only then ---");
        Founding f = Founding.defaults();
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("offer");
            FirstHourBench b = bench(g, true, size);
            b.toMenu();
            quietly(() -> { b.found(f); return null; });
            check(at + ": founded in a player's window, the opening policies come up first, and the offer is not up over them", b.screen().equals(FirstHourBench.popup()) && !b.tourUp(), b.screen());
            quietly(() -> { b.press(FirstHour.DEFAULTS); return null; });
            check(at + ": once the opening policies close and the city is open on its map, the offer is up", b.tourUp() && b.offerUp() && b.screen().equals(FirstHourBench.mapScreen()),
                    b.screen() + ", up " + b.tourUp() + ", offer " + b.offerUp());
            FirstHourBench.Stand st = b.stand();
            double[] win = b.windowSize();
            check(at + ": it says FirstHour.OFFER, with its two buttons " + FirstHour.TAKE + " and " + FirstHour.SKIP, FirstHour.OFFER.equals(st.words()) && st.buttons().size() == 2
                    && st.buttons().containsAll(List.of(FirstHour.TAKE, FirstHour.SKIP)), st.words() + " " + st.buttons());
            check(at + ": the card stands inside the window, nothing cut short or over other words, and the layer is the last over the whole window",
                    inside(st.card(), win, FirstHourBench.cardMargin()) && st.faults().isEmpty() && st.topmost() && st.covers(), st.faults() + " card " + java.util.Arrays.toString(st.card()));
            check(at + ": the clock stands while it is up, at the founding month", !b.running() && g.getMonth() == Game.FOUNDING_MONTH, "running " + b.running() + ", month " + g.getMonth());
            quietly(() -> { b.key(KeyCode.SPACE); return null; });
            check(at + ": Space under the offer runs no clock", !b.running() && b.offerUp() && g.getMonth() == Game.FOUNDING_MONTH);
            picture(b, "offer", size);

            // The city the offer's Skip leaves is the city a twin has that was founded the same way in a window that is no player's.
            Game twin = game("offer-twin");
            FirstHourBench t = bench(twin, false, size);
            foundAndStart(t, f);
            check(at + ": a window made as every bench makes it is never offered the tutorial: the city opens on its map and nothing is up", !t.tourUp() && t.screen().equals(FirstHourBench.mapScreen()),
                    t.screen() + ", up " + t.tourUp());
            quietly(() -> { b.tourPress(FirstHour.SKIP); return null; });
            check(at + ": Skip is one press: the offer is gone, the map is on show and the clock stands", !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()) && !b.running(),
                    "up " + b.tourUp() + ", " + b.screen() + ", running " + b.running());
            check(at + ": ...the window is as the twin's is after its founding: the same layers, the same rail page", b.layerCount() == t.layerCount() && b.railPage().equals(t.railPage()),
                    b.layerCount() + " layers against " + t.layerCount());
            check(at + ": ...the same month, money and buildings as the twin", books(g).equals(books(twin)), books(g) + " against " + books(twin));
            sameBooks(at + ": the skipped city and the twin founded without the offer", g, twin);
            sameCity(at + ": the skipped city and the twin founded without the offer are the same save", g, twin);
            if (size == WINDOWS[0]) againAtEveryFounding(f, b);
            t.close();
            b.close();
        }
        keysOfTheOffer(f);
        savesAreNotOffered(f);
    }

    /** A second city founded in the same player's window is offered it again: asked at every founding. */
    static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception {
        // The first city has left a save in the folder, so this one is a later city: its popup has no defaults button, and "Start as it stands" opens it.
        quietly(() -> { b.found(f); return null; });
        quietly(() -> { b.press("Start as it stands"); return null; });
        check("asked at every founding: a second city founded in the same window is offered the tutorial again", b.offerUp() && b.screen().equals(FirstHourBench.mapScreen()),
                b.screen() + ", offer " + b.offerUp());
        quietly(() -> { b.tourPress(FirstHour.SKIP); return null; });
        check("...and its Skip leaves it on its map with no tour up", !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()));
    }

    /** Enter takes the offer, Esc skips it. */
    static void keysOfTheOffer(Founding f) throws Exception {
        Game g = game("offer-keys");
        FirstHourBench b = bench(g, true, WINDOWS[0]);
        b.toMenu();
        foundAndStart(b, f);
        check("Enter takes the offer: the tour is on its first stop (" + FirstHour.stops(g).get(0).id() + "), the offer gone, Build's page open", offerEnter(b, g));
        quietly(() -> { b.key(KeyCode.ESCAPE); return null; });
        check("...and Esc at a stop is Skip tour: nothing is up, the map is back, and Esc opened no menu", !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()), b.screen());
        b.close();

        Game h = game("offer-esc");
        FirstHourBench c = bench(h, true, WINDOWS[0]);
        c.toMenu();
        foundAndStart(c, f);
        check("fixture: the offer is up before Esc", c.offerUp());
        quietly(() -> { c.key(KeyCode.ESCAPE); return null; });
        check("Esc skips the offer: nothing is up, the map is on show, and Esc opened no menu", !c.tourUp() && c.screen().equals(FirstHourBench.mapScreen()), c.screen());
        c.close();
    }

    static boolean offerEnter(FirstHourBench b, Game g) throws Exception {
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        return b.tourUp() && !b.offerUp() && b.tourIndex() == 0 && FirstHour.stops(g).get(0).id().equals(b.stand().stop()) && b.screen().equals(FirstHourBench.buildScreen());
    }

    /** A save loaded (the Load page's own load, and Continue) is never offered the tutorial. */
    static void savesAreNotOffered(Founding f) throws Exception {
        Game g = game("offer-save");
        quietly(() -> { g.newGame(f); g.saveGame(10); g.autosave("first hour"); g.awaitSaves(); return null; });
        check("fixture: the scratch folder holds the city in slot 10 and in the autosave", Files.isRegularFile(g.getGameFiles().saveFile(10))
                && Files.isRegularFile(g.getGameFiles().saveFile(GameFiles.AUTOSAVE_SLOT)));
        FirstHourBench b = bench(g, true, WINDOWS[0]);
        b.toMenu();
        quietly(() -> { b.loadSlot(10); return null; });
        check("a save loaded as the Load page loads it (slot 10) opens on its map, and is not offered the tutorial", b.screen().equals(FirstHourBench.mapScreen()) && !b.tourUp(),
                b.screen() + ", up " + b.tourUp());
        b.close();

        Game h = game("offer-continue");
        quietly(() -> { h.newGame(f); h.autosave("first hour"); h.awaitSaves(); return null; });
        FirstHourBench c = bench(h, true, WINDOWS[0]);
        c.toMenu();
        quietly(() -> { c.press("Continue"); return null; });
        check("Continue on a cold start loads the autosave, opens on its map, and is not offered the tutorial", c.screen().equals(FirstHourBench.mapScreen()) && !c.tourUp(),
                c.screen() + ", up " + c.tourUp());
        c.close();
    }

    /* ----- 5 ----- */

    /** The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every stop. */
    static final List<String> BENEATH = List.of(FirstHour.PLAY_CONTROL, FirstHour.railControl("land"), FirstHour.railControl("rankings"), FirstHour.railControl("policy"),
            FirstHour.railControl("build"));

    static boolean inside(double[] box, double[] win, double margin) {
        return box != null && box[0] >= margin - .5 && box[1] >= margin - .5 && box[0] + box[2] <= win[0] - margin + .5 && box[1] + box[3] <= win[1] - margin + .5;
    }

    static boolean overlap(double[] a, double[] b) {
        if (a == null || b == null) return false;
        double w = Math.min(a[0] + a[2], b[0] + b[2]) - Math.max(a[0], b[0]);
        double h = Math.min(a[1] + a[3], b[1] + b[3]) - Math.max(a[1], b[1]);
        return w > 0 && h > 0;
    }

    /** Whether the outer box holds the inner one with at least this much to spare on every side. */
    static boolean holds(double[] outer, double[] inner, double pad) {
        return outer != null && inner != null && outer[0] <= inner[0] - pad + .5 && outer[1] <= inner[1] - pad + .5
                && outer[0] + outer[2] >= inner[0] + inner[2] + pad - .5 && outer[1] + outer[3] >= inner[1] + inner[3] + pad - .5;
    }

    static void stops() throws Exception {
        out.println("--- 5. every stop stands on a real control, on show ---");
        Game model = founded("stops-model", 0);
        List<FirstHour.Stop> stops = FirstHour.stops(model);
        List<String> want = new ArrayList<>(List.of("build", "auto", "debt", "policies"));
        for (FirstHour.RailLine r : FirstHour.RAIL) want.add("rail-" + r.key());
        want.add("play");
        List<String> ids = stops.stream().map(FirstHour.Stop::id).toList();
        check("the stops are in Jerus's order: build, auto, debt, policies, the rail entry by entry, play (" + stops.size() + " stops)", ids.equals(want), ids.toString());
        check("...each stop has its own id, its words and its control", new java.util.HashSet<>(ids).size() == ids.size()
                && stops.stream().allMatch(s -> s.words() != null && !s.words().isBlank() && s.control() != null && !s.control().isBlank()));
        String play = stops.getLast().words();
        check("the final stop tells the player to click Done before Space, and says how to change speed",
                play.startsWith("Click Done, then press Space") && play.contains("speed arrows") && play.contains("5×"), play);
        check("...build points at the city's categories, auto at the automatic building card, debt at the console's Borrow (no page of its own), policies at the rail's Policy, play at the clock's button",
                stops.get(0).control().equals(FirstHour.BUILD_CONTROL) && stops.get(0).page().equals("build") && stops.get(1).control().equals(FirstHour.AUTO_CONTROL) && stops.get(1).page().equals("build")
                        && stops.get(2).control().equals(FirstHour.DEBT_CONTROL) && stops.get(2).page() == null && stops.get(3).control().equals(FirstHour.railControl("policy"))
                        && stops.get(3).page().equals("policy") && stops.get(stops.size() - 1).control().equals(FirstHour.PLAY_CONTROL) && stops.get(stops.size() - 1).page() == null);
        boolean railOk = true;
        for (FirstHour.RailLine r : FirstHour.RAIL) {
            FirstHour.Stop s = stops.stream().filter(k -> k.id().equals("rail-" + r.key())).findFirst().orElse(null);
            railOk &= s != null && s.page().equals(r.key()) && s.control().equals(FirstHour.railControl(r.key())) && s.words().equals(r.words());
        }
        check("...every rail entry's stop opens its own page, points at its own button and says its own line", railOk);
        for (double[] size : WINDOWS) walkTheStops(size);
        resizedWalk();
        missingControl();
    }

    /** A control the window cannot show: the card stands in the middle with the stop's words, and Next goes on, so a player is never stuck. */
    static void missingControl() throws Exception {
        Game g = game("missing");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Stop> stops = FirstHour.stops(g);
        // The second stop's control is a card on the page the first stop has open: with its id off it, the page is as a screen that sets no id leaves it.
        FirstHour.Stop s = stops.get(1);
        quietly(() -> { b.dropId(s.control()); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand st = b.stand();
        double[] win = b.windowSize();
        boolean centred = st.card() != null && Math.abs(st.card()[0] + st.card()[2] / 2 - win[0] / 2) < 2 && Math.abs(st.card()[1] + st.card()[3] / 2 - win[1] / 2) < 2;
        check("a stop whose control the window cannot show (" + s.control() + " is on no node): the card stands in the middle with the stop's words whole, with no ring",
                b.tourIndex() == 1 && st.carriers() == 0 && st.ring() == null && s.words().equals(st.words()) && centred && inside(st.card(), win, FirstHourBench.cardMargin()) && st.faults().isEmpty(),
                "stop " + b.tourIndex() + ", carriers " + st.carriers() + ", ring " + java.util.Arrays.toString(st.ring()) + ", card " + java.util.Arrays.toString(st.card()));
        check("...with its buttons, so the player is not stuck: " + st.buttons(), st.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.NEXT)), st.buttons().toString());
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand after = b.stand();
        check("...and Next goes on: the third stop is up, with its own control ringed and whole", b.tourIndex() == 2 && after.ring() != null && after.whole() && after.same(), "stop " + b.tourIndex());
        // The console folded under the debt stop (REV-TOUR1 5): its Borrow is off show, so the stop points at its fallback, the Finances rail entry.
        quietly(() -> { b.foldConsole(); return null; });
        FirstHourBench.Stand folded = b.stand();
        FirstHour.Stop debt = stops.get(2);
        check("...and with the console folded under it, the debt stop's card points at its fallback " + debt.fallback() + ", ringed and whole",
                debt.fallback() != null && debt.fallback().equals(folded.control()) && folded.ring() != null && folded.whole() && folded.same(),
                "control " + folded.control() + ", ring " + java.util.Arrays.toString(folded.ring()) + ", whole " + folded.whole() + ", same " + folded.same());
        b.close();
    }

    /** Every stop of the tour, by Next, on a city founded in a window of this size. */
    static void walkTheStops(double[] size) throws Exception {
        String at = (int) size[0] + " x " + (int) size[1];
        Game g = game("stops");
        FirstHourBench b = bench(g, false, size);
        foundAndStart(b, Founding.defaults());
        List<String> railKeys = FirstHour.RAIL.stream().map(FirstHour.RailLine::key).toList();
        check(at + ": FirstHour.RAIL's keys are the rail's own, in its order: " + b.railKeys(), b.railKeys().equals(railKeys), b.railKeys().toString() + " against " + railKeys);
        check(at + ": every button the rail draws carries its stable id, FirstHour.railControl(key), in the same order", b.railIds().equals(railKeys.stream().map(FirstHour::railControl).toList()),
                b.railIds().toString());
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Stop> stops = FirstHour.stops(g);
        check(at + ": the menu's " + FirstHour.MENU + " starts the tour at its first stop of " + stops.size(), b.tourUp() && !b.offerUp() && b.tourIndex() == 0 && b.tourCount() == stops.size(),
                "up " + b.tourUp() + ", stop " + b.tourIndex() + " of " + b.tourCount());
        String page = null;
        for (int i = 0; i < stops.size(); i++) {
            FirstHour.Stop s = stops.get(i);
            if (s.page() != null) page = s.page();
            FirstHourBench.Stand st = stopStands(at, b, i, stops.size(), s, page);
            nothingBeneath(at + ": stop " + (i + 1) + " (" + s.id() + ")", b, g, st, page);
            picture(b, String.format("stop-%02d-%s", i + 1, s.id()), size);
            String button = i + 1 < stops.size() ? FirstHour.NEXT : FirstHour.DONE;
            quietly(() -> { b.tourPress(button); return null; });
        }
        check(at + ": " + FirstHour.DONE + " at the last stop ends the tour: nothing is up and the map is back", !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()), b.screen());
        b.close();
    }

    /** What the stop on show stands on, as the window draws it. */
    static FirstHourBench.Stand stopStands(String at, FirstHourBench b, int i, int n, FirstHour.Stop s, String page) throws Exception {
        String who = at + ": stop " + (i + 1) + " of " + n + " (" + s.id() + ")";
        FirstHourBench.Stand st = b.stand();
        double[] win = b.windowSize();
        String counter = (i + 1) + " of " + n;
        check(who + ": it is the stop on show, counted \"" + counter + "\"", s.id().equals(st.stop()) && counter.equals(st.counter()), st.stop() + " / " + st.counter());
        check(who + ": its page is the one on show (" + page + ")", page.equals(st.page()), "page " + st.page());
        check(who + ": its control " + s.control() + " is found by its id, on show and whole inside the window", st.carriers() > 0 && st.shown() && st.whole(),
                "carriers " + st.carriers() + ", shown " + st.shown() + ", whole " + st.whole() + ", box " + java.util.Arrays.toString(st.controlBox()));
        check(who + ": the tour points at that control and the ring is round it, " + FirstHourBench.ringPad() + " px clear", st.same() && holds(st.ring(), st.controlBox(), FirstHourBench.ringPad()),
                "same " + st.same() + ", ring " + java.util.Arrays.toString(st.ring()) + ", control " + java.util.Arrays.toString(st.controlBox()));
        String button = i + 1 < n ? FirstHour.NEXT : FirstHour.DONE;
        check(who + ": the card shows its words whole, its counter, " + button + " and " + FirstHour.SKIP_TOUR + ", inside the window", s.words().equals(st.words())
                && st.buttons().equals(List.of(FirstHour.SKIP_TOUR, button)) && inside(st.card(), win, FirstHourBench.cardMargin()) && st.faults().isEmpty(),
                "words " + st.words() + ", buttons " + st.buttons() + ", card " + java.util.Arrays.toString(st.card()) + ", " + st.faults());
        check(who + ": the card covers no part of the control, and stands clear of its ring", st.controlBox() != null && st.card() != null && !overlap(st.card(), st.controlBox()) && !overlap(st.card(), st.ring()),
                "card " + java.util.Arrays.toString(st.card()) + ", control " + java.util.Arrays.toString(st.controlBox()));
        check(who + ": the tour's layer is the last of the window's layers and covers it", st.topmost() && st.covers());
        return st;
    }

    /** Space, a press on a control of the page beneath and the wheel over it, with the stop on show: nothing changes. */
    static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception {
        int index = b.tourIndex(), month = g.getMonth();
        String screen = b.screen();
        double cash = g.getCash(), scroll = b.pageScroll();
        quietly(() -> { b.key(KeyCode.SPACE); return null; });
        String under = null;
        double[] point = null;
        for (String id : BENEATH) {
            if (id.equals(st.control())) continue;
            double[] c = b.centreOf(id);
            if (c == null || inCard(st, c)) continue;
            under = id;
            point = c;
            break;
        }
        check(who + ": a control of the page beneath stands out of the card and the ring, and the layer is what takes the pointer there", under != null && FirstHourBench.layerId().equals(b.pickedAt(point[0], point[1])),
                under + " / " + (point == null ? null : b.pickedAt(point[0], point[1])));
        if (point == null) return;
        double[] at = point;
        quietly(() -> { b.pressAt(at[0], at[1]); return null; });
        quietly(() -> { b.scrollAt(at[0], at[1]); return null; });
        check(who + ": Space, a press on " + under + " beneath and the wheel change nothing: no clock, the same stop, page, screen, month and money",
                !b.running() && b.tourIndex() == index && b.screen().equals(screen) && b.railPage().equals(page) && g.getMonth() == month && g.getCash() == cash && b.pageScroll() == scroll,
                "running " + b.running() + ", stop " + b.tourIndex() + " (was " + index + "), " + b.screen() + " (was " + screen + "), page " + b.railPage() + ", month " + g.getMonth() + ", scroll " + b.pageScroll() + " (was " + scroll + ")");
    }

    private static boolean inCard(FirstHourBench.Stand st, double[] point) {
        return st.card() != null && point[0] >= st.card()[0] && point[0] <= st.card()[0] + st.card()[2] && point[1] >= st.card()[1] && point[1] <= st.card()[1] + st.card()[3]
                || st.ring() != null && point[0] >= st.ring()[0] && point[0] <= st.ring()[0] + st.ring()[2] && point[1] >= st.ring()[1] && point[1] <= st.ring()[1] + st.ring()[3];
    }

    /** A press on the highlighted control moves on as Next does, and the control is not pressed; and a resize puts the card again, wherever the window goes. */
    static void resizedWalk() throws Exception {
        Game g = game("resize");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Stop> stops = FirstHour.stops(g);
        String page = null;
        for (int i = 0; i < stops.size(); i++) {
            FirstHour.Stop s = stops.get(i);
            if (s.page() != null) page = s.page();
            if (i == 2 || i == 3 || i == 8 || i == stops.size() - 1) {
                for (double[] size : List.of(WINDOWS[1], WINDOWS[0])) {
                    String at = "resized to " + (int) size[0] + " x " + (int) size[1];
                    quietly(() -> { b.resize(size[0], size[1]); return null; });
                    b.until(10_000, () -> b.windowSize()[0] == size[0] && b.windowSize()[1] == size[1]);
                    stopStands(at, b, i, stops.size(), s, page);
                }
            }
            if (i == 0 || i == stops.size() - 1) {
                // The press on the highlighted control moves on as Next does (at the last stop, as Done does), and the control itself is not pressed.
                double[] c = b.centreOf(s.control());
                boolean clock = b.running();
                quietly(() -> { b.pressAt(c[0], c[1]); return null; });
                if (i == 0) {
                    check("a press on the highlighted control (" + s.control() + ") moves on as Next does: stop 2 is up", b.tourIndex() == 1 && stops.get(1).id().equals(b.stand().stop()), "stop " + b.tourIndex());
                } else {
                    check("...and a press on the last stop's control, " + FirstHour.PLAY_CONTROL + ", is Done: the tour is over and the clock it points at was not pressed",
                            !b.tourUp() && b.running() == clock && g.getMonth() == Game.FOUNDING_MONTH, "up " + b.tourUp() + ", running " + b.running());
                }
            } else {
                quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
            }
        }
        b.close();
    }

    /* ----- 6 ----- */

    static void leavesNothing() throws Exception {
        out.println("--- 6. skipping or finishing leaves the city untouched and the clock as it was ---");
        for (boolean finish : List.of(true, false)) leaves(finish);
        startedOverAPage();
        theClock();
        theMenu();
    }

    /** The tour over a city founded and paused: finished at the last stop, or skipped at a middle one. */
    static void leaves(boolean finish) throws Exception {
        String how = finish ? "finished" : "skipped at a middle stop";
        Game g = game("untouched");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        Books before = books(g);
        com.google.gson.JsonElement saved = SaveFileCheck.handSave(g);
        String screen = b.screen();
        Set<FirstHour.Step> seen = b.seen();
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        int n = b.tourCount(), middle = n / 2;
        check(how + ": the tour is up on its first stop and the clock stands", b.tourUp() && b.tourIndex() == 0 && !b.running());
        for (int i = 0; i < (finish ? n - 1 : middle); i++) quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        if (finish) {
            check(how + ": the last stop (" + (b.tourIndex() + 1) + " of " + n + ") has " + FirstHour.DONE, b.tourIndex() == n - 1 && b.stand().buttons().contains(FirstHour.DONE), b.stand().buttons().toString());
            quietly(() -> { b.tourPress(FirstHour.DONE); return null; });
        } else {
            check(how + ": the stop is the middle one (" + (b.tourIndex() + 1) + " of " + n + "), the rail's " + b.stand().stop(), b.tourIndex() == middle);
            quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
        }
        check(how + ": nothing is up, in one press, and the screen on show is the one that was: the map", !b.tourUp() && b.screen().equals(screen), "up " + b.tourUp() + ", " + b.screen());
        check(how + ": the same month, money and buildings as before it started", books(g).equals(before), books(g) + " against " + before);
        sameSave(how + ": the city saves to the same file it did before the tour", saved, g);
        check(how + ": the clock is as it was: paused", !b.running());
        check(how + ": the first hour's seen steps are as they were (the advice box has what it had in hand)", b.seen().equals(seen), b.seen() + " against " + seen);
        b.close();
    }

    /** The tour begun over a page: skipped, it puts that page back. */
    static void startedOverAPage() throws Exception {
        Game g = game("untouched-page");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        quietly(() -> { b.rail("policy"); return null; });
        String screen = b.screen();
        check("fixture: Policy is on show", screen.equals(FirstHourBench.policyScreen()), screen);
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        for (int i = 0; i < 6; i++) quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        check("fixture: started over Policy, six stops on, the tour is up on another page (the rail stops opened theirs)", b.tourUp() && !b.screen().equals(screen), b.screen());
        quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
        check("...and Skip tour puts back the page that was on show: Policy again", !b.tourUp() && b.screen().equals(screen), b.screen());
        b.close();
    }

    /** The clock as it was: running at a speed other than 1x runs again at it, paused stays paused. */
    static void theClock() throws Exception {
        for (boolean running : List.of(true, false)) for (boolean finish : List.of(true, false)) {
            String was = (running ? "running" : "paused") + ", " + (finish ? "finished" : "skipped");
            Game g = game("clock");
            FirstHourBench b = bench(g, false, WINDOWS[0]);
            foundAndStart(b, Founding.defaults());
            quietly(() -> { b.clock(running, 0); return null; });
            int speed = b.speed();
            check("fixture (" + was + "): the clock is " + (running ? "running" : "paused") + " at a step that is not 1x (" + speed + ", 1x is " + FirstHourBench.normalSpeed() + ")",
                    b.running() == running && speed != FirstHourBench.normalSpeed());
            b.menu();
            quietly(() -> { b.press(FirstHour.MENU); return null; });
            check("(" + was + "): while the tour is up the clock stands, the speed as it was", b.tourUp() && !b.running() && b.speed() == speed, "running " + b.running() + ", speed " + b.speed());
            int n = b.tourCount();
            for (int i = 0; i < (finish ? n - 1 : 3); i++) quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
            check("(" + was + "): the clock still stands at the last stop too (" + (b.tourIndex() + 1) + " of " + n + ")", !b.running());
            if (finish) {
                String play = b.stand().words();
                check("(" + was + "): the final stop says what Done does and how to set the speed",
                        (running ? play.startsWith("Click Done to resume the city.") && !play.contains("press Space")
                                : play.startsWith("Click Done, then press Space to start the city."))
                                && play.contains("speed arrows") && play.contains("5×"), play);
            }
            quietly(() -> { b.tourPress(finish ? FirstHour.DONE : FirstHour.SKIP_TOUR); return null; });
            check("(" + was + "): after the tour the clock is " + (running ? "running again at the same speed" : "paused") + ", at month " + g.getMonth(),
                    !b.tourUp() && b.running() == running && b.speed() == speed && g.getMonth() == Game.FOUNDING_MONTH, "running " + b.running() + ", speed " + b.speed() + ", month " + g.getMonth());
            b.close();
        }
    }

    /** The main menu's Tutorial: there in a city, not with none open, fits at both sizes, and opens the tour. */
    static void theMenu() throws Exception {
        Game cold = game("menu-cold");
        FirstHourBench c = bench(cold, true, WINDOWS[0]);
        c.toMenu();
        check("with no city open the main menu has no " + FirstHour.MENU + " button (and has New city)", !c.hasButton(FirstHour.MENU) && c.hasButton("New city"), c.words().toString());
        c.close();
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("menu");
            FirstHourBench b = bench(g, false, size);
            foundAndStart(b, Founding.defaults());
            b.menu();
            check(at + ": in a city the main menu has the " + FirstHour.MENU + " button beside Send feedback", b.hasButton(FirstHour.MENU) && b.hasButton("Send feedback"));
            List<String> faults = b.faults();
            check(at + ": the menu with it fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": " + FirstHour.MENU + " stands inside the window, over no other button and no word, and on Send feedback's line", b.over(FirstHour.MENU).isEmpty()
                    && b.over("Send feedback").isEmpty() && Math.abs(b.top(FirstHour.MENU) - b.top("Send feedback")) < 1, b.over(FirstHour.MENU) + " / " + b.over("Send feedback"));
            quietly(() -> { b.press(FirstHour.MENU); return null; });
            check(at + ": a press closes the menu and starts the tour at its first stop, on Build's page", b.tourUp() && b.tourIndex() == 0 && b.screen().equals(FirstHourBench.buildScreen()),
                    "up " + b.tourUp() + ", " + b.screen());
            b.close();
        }
    }

    /* ----- 7 ----- */

    /** The phrases TOUR1 took off the screen, found in any label on show (lower-cased). */
    static final List<String> OLD_PHRASES = List.of("nobody spare", "none spare", "same structure", "the book:", "no city paper", "from m24", "healthy slack");

    /** ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). */
    static final List<String> OLD_WORDS = List.of("slack", "hoarding", "thin");

    /** ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. */
    static final List<String> OLD_LONE = List.of("trust", "capital", "busts", "owed");

    /** The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. */
    static List<String> oldWordsIn(List<String> labels) {
        List<String> found = new ArrayList<>();
        for (String label : labels) {
            String low = label.toLowerCase(java.util.Locale.ROOT);
            for (String p : OLD_PHRASES) if (low.contains(p)) found.add("\"" + p + "\" in \"" + label + "\"");
            // The old figure said "rate in ~37 mo"; the new says "first rate in ~37 months" and "in ~37 months".
            if (java.util.regex.Pattern.compile("(?<!first )rate in ~?\\d+ mo\\b").matcher(low).find()) found.add("the old first rate in \"" + label + "\"");
            for (String p : OLD_WORDS) if (java.util.regex.Pattern.compile("\\b" + p + "\\b").matcher(low).find()) found.add("\"" + p + "\" in \"" + label + "\"");
            for (String part : label.split(", | and \\d+ more")) if (OLD_LONE.contains(part.trim())) found.add("the lone name \"" + part.trim() + "\" in \"" + label + "\"");
        }
        return found;
    }

    /** What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). */
    static List<String> workLine(Game g) {
        double jobless = g.getPopulationManager().getUnemploymentRate();
        long unfilled = 0;
        for (long v : g.getPopulationManager().getJobVacancy()) unfilled += Math.max(0, v);
        if (jobless > CityNeeds.JOBLESS_HIGH) return List.of();
        if (jobless < CityNeeds.JOBLESS_SHORT) return unfilled > 0 ? List.of() : List.of(CityNeeds.NO_WORKERS_FREE, FirstHourBench.noneFree());
        return List.of(FirstHourBench.joblessNormal());
    }

    /** Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). */
    static boolean showsAny(List<String> words, List<String> options) {
        for (String o : options) if (words.contains(o)) return true;
        return false;
    }

    /** The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). */
    static void labelsByBuilders() throws Exception {
        out.println("(a) through the model and the screens' own builders");
        check("the INFLATION tile's figure is FIRST_RATE, the months and a ~ until the basket is fixed",
                FirstHourBench.firstRateFigure(false, 37, false).equals(FirstHourBench.firstRate() + "~37 months")
                && FirstHourBench.firstRateFigure(true, 12, false).equals(FirstHourBench.firstRate() + "12 months")
                && FirstHourBench.firstRateFigure(false, 1, false).equals(FirstHourBench.firstRate() + "~1 month")
                && FirstHourBench.firstRateFigure(false, 37, true).equals(FirstHourBench.firstRateNarrow() + "~37 months"),
                FirstHourBench.firstRateFigure(false, 37, false) + " / " + FirstHourBench.firstRateFigure(false, 37, true));
        check("the OUT OF WORK tile's line, the Jobs reading and the People page's note say CityNeeds.NO_WORKERS_FREE under the short line, and the page's note not above it",
                FirstHourBench.outOfWorkNote(CityNeeds.JOBLESS_SHORT / 2, 10, 5).contains(CityNeeds.NO_WORKERS_FREE)
                && FirstHourBench.outOfWorkNote(CityNeeds.JOBLESS_SHORT / 2, 10, 0).contains(CityNeeds.NO_WORKERS_FREE)
                && !FirstHourBench.outOfWorkNote((CityNeeds.JOBLESS_SHORT + CityNeeds.JOBLESS_HIGH) / 2, 10, 0).contains(CityNeeds.NO_WORKERS_FREE),
                FirstHourBench.outOfWorkNote(CityNeeds.JOBLESS_SHORT / 2, 10, 0));
        Game fresh = founded("labels-builders", 0);
        check("the console's debt link is DEBTS and the count, or NO_DEBTS while the city owes none (" + FirstHourBench.bookWords(fresh) + ")",
                fresh.getDebtManager().getDebt().isEmpty() && FirstHourBench.bookWords(fresh).equals(FirstHourBench.noDebts() + " ›"));
        check("...and the console's OWED note is OWED_NOTE, the full pages keeping \"at face\" (" + FirstHourBench.owedNote(fresh) + ")", FirstHourBench.owedNote(fresh).equals(FirstHourBench.owedNote()));
        check("the rollover in SAME_STRUCTURE is Rollover.LIKE_FOR_LIKE in the log's words, the chip (capitalised) and the console's tail",
                Rollover.words(Rollover.Mode.SAME_STRUCTURE).equals(Rollover.LIKE_FOR_LIKE)
                && FirstHourBench.rolloverChips().get(Rollover.Mode.SAME_STRUCTURE.ordinal()).equalsIgnoreCase(Rollover.LIKE_FOR_LIKE)
                && fresh.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE && FirstHourBench.rollsWords(fresh).equals(Rollover.LIKE_FOR_LIKE),
                FirstHourBench.rolloverChips() + " / " + FirstHourBench.rollsWords(fresh));
        check("the alert chip's four short names are the AlertRow constants, by kind (an amber of each cannot be caused on the bench: held through the chip's own rule)",
                FirstHourBench.shortName(Alerts.Kind.PRICES).equals(FirstHourBench.bankTrust()) && FirstHourBench.shortName(Alerts.Kind.BANK_MINIMUM).equals(FirstHourBench.bankCapital())
                && FirstHourBench.shortName(Alerts.Kind.BUSTS).equals(FirstHourBench.firmsBust()) && FirstHourBench.shortName(Alerts.Kind.DOLLAR_DEBT).equals(FirstHourBench.dollarDebt()),
                FirstHourBench.shortName(Alerts.Kind.PRICES) + ", " + FirstHourBench.shortName(Alerts.Kind.BANK_MINIMUM) + ", " + FirstHourBench.shortName(Alerts.Kind.BUSTS) + ", " + FirstHourBench.shortName(Alerts.Kind.DOLLAR_DEBT));
        check("the government's two bands are GovernmentView.THIN_WORDS and HOARDING_WORDS, and the notice keys (saved) are still the bands' names",
                GovernmentView.Band.THIN.label().equals(GovernmentView.THIN_WORDS) && GovernmentView.Band.HOARDING.label().equals(GovernmentView.HOARDING_WORDS)
                && (Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.THIN.name()).equals("wealth-band:THIN") && (Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING.name()).equals("wealth-band:HOARDING"),
                GovernmentView.Band.THIN.label() + ", " + GovernmentView.Band.HOARDING.label());
    }

    static void labels() throws Exception {
        out.println("--- 7. the first hour's labels say it plainly, found by their ids ---");
        labelsByBuilders();
        for (double[] size : WINDOWS) {
            String at = (int) size[0] + " x " + (int) size[1];
            labelsFounded(at, size);
            labelsSecondYear(at, size);
        }
    }

    /** The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. */
    static void labelsFit(String at, FirstHourBench b) throws Exception {
        List<String> words = b.windowWords();
        check(at + ": none of the old words is on show anywhere in the window", oldWordsIn(words).isEmpty(), oldWordsIn(words).toString());
        check(at + ": ...nor \"at face\" in the console, where the OWED note is OWED_NOTE", b.consoleWords().stream().noneMatch(w -> w.contains("at face")), b.consoleWords().toString());
        double[] room = b.stripRoom();
        out.printf("   %s: the strip needs %.0f of its %.0f px%n", at, room[0], room[1]);
        check(at + ": the strip's tiles, their figures whole, fit the row", room[0] <= room[1] + .5, room[0] + " against " + room[1]);
        check(at + ": ...and no word in the strip is cut, past the window or over another", b.headerFaults().isEmpty(), b.headerFaults().toString());
        check(at + ": ...the console is whole", b.consoleFaults().isEmpty(), b.consoleFaults().toString());
    }

    /** A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. */
    static void labelsFounded(String at, double[] size) throws Exception {
        Game g = game("labels-founded");
        FirstHourBench b = bench(g, false, size);
        quietly(() -> { b.found(Founding.defaults()); return null; });
        quietly(() -> { b.press("Start the city"); return null; });
        b.quickOnLeft();
        List<String> words = b.windowWords(), console = b.consoleWords();
        PriceIndex px = g.getPriceIndex();
        // The longer wording where the tile has the room for it with a line, the shorter in its place where not (HeadlineTile): the 1920 strip has the room.
        String wide = FirstHourBench.firstRateFigure(px.isBased(), px.monthsUntilRate(), false), shorter = FirstHourBench.firstRateFigure(px.isBased(), px.monthsUntilRate(), true);
        boolean roomy = size[0] >= 1920;
        check(at + ": a founded city's INFLATION figure is the first rate in FIRST_RATE's words (" + wide + "), or FIRST_RATE_NARROW's where the tile has not the room"
                + (roomy ? ": here FIRST_RATE's" : ""), !px.hasRate() && (words.contains(wide) || !roomy && words.contains(shorter)), words.toString());
        List<String> line = workLine(g);
        check(at + ": ...the OUT OF WORK tile's line is the wide or the narrow of CityNeeds.NO_WORKERS_FREE / NONE_FREE, or JOBLESS_NORMAL (" + line + ")",
                line.isEmpty() || showsAny(words, line), words.toString());
        check(at + ": ...the console's debt link is NO_DEBTS while the city owes none: " + FirstHourBench.bookWords(g), console.contains(FirstHourBench.bookWords(g)), console.toString());
        check(at + ": ...and its rollover tail says Rollover.LIKE_FOR_LIKE: " + FirstHourBench.rollsWords(g), console.stream().anyMatch(w -> w.contains(FirstHourBench.rollsWords(g))), console.toString());
        if (console.contains("OWED")) check(at + ": ...the OWED figure's note is OWED_NOTE", console.contains(FirstHourBench.owedNote()), console.toString());
        else out.println("   " + at + ": the console's wing does not draw OWED by default: its note is held through the console's own reading builder (a)");
        labelsFit(at, b);
        out.printf("   %s: the strip as it was drawn: %s%n", at, words.stream().filter(w -> w.startsWith(FirstHourBench.firstRate()) || w.startsWith(FirstHourBench.firstRateNarrow()) || w.contains("free") || w.equals("normal")).toList());
        // The narrowest window the strip was made to fit (1366 x 720): the figure, drawn at the next month, is the wording the tile has the room for, the strip whole.
        quietly(() -> { b.resize(1366, 720); return null; });
        quietly(() -> { b.stepMonth(); return null; });
        px = g.getPriceIndex();
        String narrow = FirstHourBench.firstRateFigure(px.isBased(), px.monthsUntilRate(), true), longer = FirstHourBench.firstRateFigure(px.isBased(), px.monthsUntilRate(), false);
        List<String> small = b.windowWords();
        double[] room = b.stripRoom();
        out.printf("   1366 x 720: the strip needs %.0f of its %.0f px%n", room[0], room[1]);
        check("1366 x 720: the INFLATION figure is FIRST_RATE's or FIRST_RATE_NARROW's wording: " + (small.contains(longer) ? longer : narrow), !px.hasRate() && (small.contains(narrow) || small.contains(longer)), small.toString());
        check("...and the strip's tiles, their figures whole, fit the row, no word cut or over another", room[0] <= room[1] + .5 && b.headerFaults().isEmpty(), room[0] + " against " + room[1] + " " + b.headerFaults());
        b.close();
    }

    /**
     * A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the
     * console's debt link counting the paper - and then with its wealth past five years of revenue after a month by hand: the government's band words
     * on the alert chip, in the strip where the treasury block names them, and on the Government page's scale.
     */
    static void labelsSecondYear(String at, double[] size) throws Exception {
        Game g = founded("labels-second-year", 14);
        int recorded = g.getEconomyManager().getNationalAccounts().getMonthsRecorded();
        check(at + ": fixture: the second-year city has a year of output recorded and not two (" + recorded + "), and borrowed", recorded >= 12 && recorded < 24 && borrowed(g));
        FirstHourBench b = bench(g, false, size);
        quietly(() -> { b.openCity(); return null; });
        b.quickOnLeft();
        List<String> words = b.windowWords(), console = b.consoleWords();
        String gdp = b.gdpLine();
        boolean roomy = size[0] >= 1920;
        check(at + ": a city in its second year says GROWTH_AT_24 under GDP, wide or narrow" + (roomy ? "" : ", or no line where the row has not the room for it (HeadlineRow)") + ": \"" + gdp + "\"",
                List.of(FirstHourBench.growthAt24(), FirstHourBench.growthAt24Narrow()).contains(gdp) || !roomy && gdp.isEmpty(), words.toString());
        check(at + ": ...its console's debt link counts the paper: " + FirstHourBench.bookWords(g), !g.getDebtManager().getDebt().isEmpty() && console.contains(FirstHourBench.bookWords(g))
                && FirstHourBench.bookWords(g).startsWith(FirstHourBench.debts()), console.toString());
        List<String> line = workLine(g);
        check(at + ": ...and the OUT OF WORK tile's line is its constant (" + line + ")", line.isEmpty() || showsAny(words, line), words.toString());
        labelsFit(at, b);

        // Its wealth past HOARDING_MIN (the model's own bound), a month by hand: the band's notice is raised and the alert opens.
        quietly(() -> { InboxCheck.setWealthYears(g, GovernmentView.HOARDING_MIN + 1); return null; });
        quietly(() -> { b.stepMonth(); return null; });
        check(at + ": fixture: its wealth reads past HOARDING_MIN, in the HOARDING band, a notice of it live", GovernmentView.of(g).band() == GovernmentView.Band.HOARDING
                && g.getInbox().live(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING.name()) != null, String.valueOf(GovernmentView.of(g).band()));
        words = b.windowWords();
        check(at + ": the alert chip names the band by HOARDING_WORDS", b.chipNames().contains(GovernmentView.HOARDING_WORDS) && words.stream().anyMatch(w -> w.contains(GovernmentView.HOARDING_WORDS)), b.chipNames().toString());
        String state = FirstHourBench.treasuryState(g);
        check(at + ": ...the strip's treasury block names the first alert about it (" + state + "), and says HOARDING_WORDS where that is the band's", state.isEmpty() || words.contains("· " + state), words.toString());
        labelsFit(at, b);
        quietly(() -> { b.rail("government"); return null; });
        List<String> page = b.words();
        boolean scale = true;
        for (GovernmentView.Band band : GovernmentView.Band.values()) scale &= page.contains(band.label());
        check(at + ": the Government page's band scale has every band's label whole, THIN_WORDS and HOARDING_WORDS among them", scale, page.toString());
        check(at + ": ...the page fits, no band's label cut", b.faults().isEmpty(), b.faults().toString());
        check(at + ": ...and none of the old words is on show on it", oldWordsIn(b.windowWords()).isEmpty(), oldWordsIn(b.windowWords()).toString());
        b.close();
    }

    /** Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. */
    static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception {
        List<String> off = SaveFileCheck.jsonDiff(before.getAsJsonObject(), SaveFileCheck.handSave(after).getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp"));
        check(label, off.isEmpty(), off.toString());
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
