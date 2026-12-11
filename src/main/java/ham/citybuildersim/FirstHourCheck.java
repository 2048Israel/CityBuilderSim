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
 *   3. The advice box always names a next step: the model's FirstHour.next() on cities founded as a player founds one
 *      (PLAY, then BUILD, DEBT, POLICIES as each is seen or done, then PLAY paused or QUIET running, never none); on a
 *      city played month by month, every month the row carries an alert with a page the box names the first such alert
 *      and the page the game gives it; and in the real window, at both sizes, month by month, the console's words are
 *      never "nothing to suggest", where the advice has no tile they are next()'s words whole inside the console, and a
 *      click on them does the step's own action (the clock runs; Build, Borrow and Policy open and the box moves on; an
 *      alert's page opens as its card opens it).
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
            check("...Build seen: DEBT, " + clock, names(next(g, NO_ALERT, running, FirstHour.Step.BUILD), FirstHour.Step.DEBT, FirstHour.DEBT));
            check("...Build and Borrow seen: POLICIES, " + clock, names(next(g, NO_ALERT, running, FirstHour.Step.BUILD, FirstHour.Step.DEBT), FirstHour.Step.POLICIES, FirstHour.POLICIES));
        }
        check("...Build, Borrow and Policy seen, the clock paused: PLAY again", names(next(g, NO_ALERT, false, FirstHour.Step.BUILD, FirstHour.Step.DEBT, FirstHour.Step.POLICIES),
                FirstHour.Step.PLAY, FirstHour.PLAY));
        check("...Build, Borrow and Policy seen, the clock running: QUIET", names(next(g, NO_ALERT, true, FirstHour.Step.BUILD, FirstHour.Step.DEBT, FirstHour.Step.POLICIES),
                FirstHour.Step.QUIET, FirstHour.QUIET));

        Game auto = founded("next-auto", 1);
        auto.getAutoBuilder().setOn(true, null);
        check("automatic building on stands for Build seen: DEBT with nothing seen", auto.getAutoBuilder().isOn() && names(next(auto, NO_ALERT, false), FirstHour.Step.DEBT, FirstHour.DEBT),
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
        int months = 0, withWarning = 0, behindAnother = 0, dismissed = 0;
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
        check("...and a month with none is never WARNING: the clock and the seen steps change nothing under a warning", wrong.stream().noneMatch(w -> w.contains("without a page")),
                wrong.toString());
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
                if (n.step() == FirstHour.Step.WARNING) wrong.add(when + ": WARNING without a page on the row");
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
        check(at + ": ...back on the map the box has moved on to DEBT", b.expectedNext().step() == FirstHour.Step.DEBT && (FirstHour.DEBT + " ›").equals(b.adviceWords()), b.adviceWords());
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
