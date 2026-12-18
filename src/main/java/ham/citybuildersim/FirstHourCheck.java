package ham.citybuildersim;

import ham.citybuildersim.ui.FirstHourBench;
import ham.citybuildersim.ui.Palette;
import ham.citybuildersim.ui.LeastWindow;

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
 * founding's second step (the starting policies), the advice box's next step, and the tutorial: its offer at a founding,
 * its eight cards on the real controls and what it leaves behind (FirstHour is the one source of their words).
 *
 * What it has to prove:
 *   1. The quick start: a fresh profile's launch reaches a new player's start screen (Start with the tutorial, then New
 *      city, no Continue); its New city, or at 1920 x 1080 its Start with the tutorial, opens the founding screen with a
 *      spot chosen on the real Earth and the city named for its place, and once the spot's card is measured one press of
 *      Start the city (the tutorial's one step) founds the city with the tour on its first card, no offer, no step 2,
 *      nothing put on the city, and New city's Next goes on to step 2, whose Start founds it (GLB1-B); every choice is
 *      still there (Random, the search, the name field, the presets, and in More options the generated world), a name
 *      the player typed stays, and the page fits at 1536 x 864 and 1920 x 1080. A window made as every bench makes it
 *      opens the page as it was, so no bench waits on a globe measure it did not ask for.
 *   2. The starting policies, step 2: on a first city (no saved city in any slot nor the autosave of the window's save
 *      folder) step 2 opens on None for each of its three questions with nothing staged, and nothing is founded before
 *      Start; one press of Start founds the defaults, the city newGame() founds with the same founding (every dial, the
 *      protected sectors, the decision log), and so does Enter. Nothing is hidden, a later city's page is the same words,
 *      and the page fits, Fine-tune open too, at 1280 x 720 and 1920 x 1080 (this replaces the popup's defaults button,
 *      FirstHour.DEFAULTS, which went with the popup).
 *   3. The advice box always names a next step: the model's FirstHour.next() on cities founded as a player founds one
 *      (PLAY, then BUILD, DEBT, POLICIES as each is seen or done, then PLAY paused or QUIET running, never none); on a
 *      city played month by month, every month the row carries an alert with a page the box names the first such alert
 *      and the page the game gives it; and in the real window, at both sizes, month by month, the console's words are
 *      never "nothing to suggest", where the advice has no tile they are next()'s words whole inside the console, and a
 *      click on them does the step's own action (the clock runs; Build, Borrow and Policy open and the box moves on; an
 *      alert's page opens as its card opens it).
 *   4. The tutorial is offered when a city is founded in a player's window, once the opening policies close and the city is
 *      open (FirstHour.OFFER_TITLE and OFFER, its two buttons, the clock standing, whole in a window narrower than its row;
 *      Enter takes it and Esc skips it, section 8's); Skip is one
 *      press and the city is the city a twin founded without the offer has (month, money, buildings, the same save); it is
 *      asked at every founding; a save loaded through the Load page's own load, or by Continue, is never offered it, nor is a
 *      window made as every bench makes it.
 *   5. Eight cards (TOUR2, Jerus's picture of 2026-12-13), each on its own control where it has one: build, investors,
 *      automatic building, borrow, rules, warnings, the rest of the rail, go, each a title and at most two short sentences.
 *      The build card's chips are every building the city builds; the borrow card's ladder is every letter the game gives,
 *      the city's own marked; the rail card is the rail's own entries in its order less Build and Policy, Finances among
 *      them; the warnings are the city's own first three, as their readings word them and in their tones, or examples said
 *      to be, each in the tone the game gives its figure; the last card's words are FirstGoal's goal, live. At 1536 x 864 and
 *      1920 x 1080, walked on a founded city, each card's page is the one on show, its control is found by its id, shown and
 *      whole, the ring is round it over the shade's hole and the card covers none of it (a card with no control, or one the
 *      window cannot show, stands in the middle with no ring; the last card points at the goal card, with the goal aside under
 *      the map's key at the clock's play, back at the goal once the window lets it show), its title, words, chips, dots and buttons are drawn whole
 *      inside the window, and neither Space nor a press or the wheel on the page beneath changes anything; the card is placed
 *      again when the window is resized, automatic building's control scrolled in where a short window over a long advice
 *      list leaves it wholly below the page's view; the tour can always go on: in the least window (1280 x 720 seen, no smaller, on any screen and scale) and windows of
 *      1280 x 800, 1366 x 768 and an odd 1470 x 830, with automatic building off and on, every card's controls lie wholly in
 *      the window under their own middles, a ring's opening has its middle off the card, and a press by
 *      coordinates there or on the main button moves the tour on (REV-TOUR2 deltas 9 and 10). Automatic building's card carries the real switch, off by default: Turn it on (and Enter, section 8's)
 *      turns it on through AutoBuilder.setOn with its decision, I'll build it myself (and Right, section 8's) leaves it off,
 *      the switch turns it either way and a right-click neither way (a double-click once, section 8's), a city with it on already is told so, and nothing else
 *      of the city changes.
 *   6. Skipping leaves the city untouched and the clock as it was: the same month, money, buildings and save, the screen
 *      that was on show with the area the player had open (Build > Education, whose cards still find Build's Overview,
 *      Finances > Borrow, Policy > Taxes), the clock running at its speed or paused as it was; the last card's button (Start
 *      the city at the founding, Run the city later, on a city in its second year and off AAA, whose letter and year the
 *      cards show) starts the clock at the speed it had, the city otherwise untouched. The menu's Tutorial is a row of its
 *      column, never at the top right (TOUR2): on an empty folder's start screen it is first, big, filled and focused, with
 *      no Continue; with an autosave it follows Load a city; with only a save that cannot be read there
 *      is no new player's button and no dead Continue (New city first); pressed with no city open it opens the founding
 *      page, and the menu again leaves that; in a city it is under Settings, starts the tour there, and the column fits at
 *      1536 x 864 and at 1280 x 720 with the film control and Quit to desktop (the start screen's column at both sizes is section 1's).
 *   7. The first hour's labels say it plainly (the relabels): on a city founded as a player founds one and on a played one
 *      (a second year, in debt, its wealth past five years of revenue), in the window at both sizes, each relabelled label the
 *      city shows is on show and is its constant (the INFLATION tile's first rate, the OUT OF WORK tile's line, the GDP tile's
 *      second-year line, the console's debt link, rollover tail and OWED note, the alert chip's four names, the government's
 *      wealth bands), and none of the old words is on show anywhere in the window; where a label cannot be caused on the
 *      bench it is held through the model or the screen's own builder, and the label says so. The strip, the console and the
 *      page still fit.
 *   8. The input fence (REV-TOUR2 delta 3): every change of screen on the tutorial's path (the start screen to the founding page,
 *      the founding to the first card, a card to the next, the switch's card drawn again, the last card to the running city, a
 *      card skipped, the city menu's Tutorial, New city's founding to the opening policies, the policies to the offer, the offer
 *      taken and declined) against a held Enter, a held Esc, a held Right and a double-click: the key's repeats, or the second
 *      click, act on nothing the change brought (the screen, the tour, the clock and its speed, automatic building, the
 *      decisions, the preset, the orders on Build, what is built). Each pair is named; a pair no hands carry across says why.
 *   9. The fence reads the window (REV-TOUR2 delta 4): Enter held on the founding search's hit founds nothing once Enter is
 *      Found's; Esc held closes the borrow ticket, the console's card or the wide sheet and nothing more; a release the window
 *      is never sent (the last ring's layer gone in its own press) leaves nothing that holds a fresh key, nor the clock's
 *      redraw (deltas 6 and 7); every point of the ring's box lands in the tour's layer, and a click on its line or in its
 *      corners leaves the card and the clock as they were (delta 8); a press of another button while one from before is
 *      down is held back.
 *  10. The fence's two rules, where no list of what a key means would look (REV-TOUR2 delta 5): Esc held on Build's category
 *      steps up once and on a popover closes it alone; Enter held while the land office prices a pick, or while Random
 *      measures, buys and founds nothing when the answer lands; a double-click on Fine-tune, a letter's head, the console's
 *      knob or the map key's head acts once, its second click landing on nothing the first one showed; presses on the tour's
 *      shade leave no filter on it; and the bench routes the pointer and the keyboard as JavaFX does: a click to what the
 *      pointer was on before its release and the press's node (what it hung from, where the release took it out: delta 6),
 *      a second button's press to the first's node, the search typed a key at a time, and a node taken out and put back after
 *      its press never given the gesture back (delta 7); a release and a second press in one turn leave the second held; a
 *      press whose consuming layer goes in it is let go at its release, and the window hidden lets a press go (delta 8).
 *   11. The exit that could not save (SVS1 REV #1, #11, #15, #17), through the window's own handlers: Load's autosave with a city
 *      open asks first; Quit and the close request with slot 0's write refused show the card and exit nothing (the window's
 *      exit seam sees none); a failed numbered Save still in the writer at Quit is shown before any exit; and with the writer
 *      held Quit gives the window back at once, "Saving..." up, its Quit without saving exiting through the seam.
 *   12. The second copy's window (SVS1 REV round 2 #8): started as a player's launch starts it, with no game, the launcher's claim
 *      IN_USE, it says the game is already running, makes no Game and opens no saves folder.
 *   Where cbs.tour.pictures names a folder, section 5 writes a PNG of every card, section 4 one of the offer, and sections 1 to 3
 *   the first five minutes: the founding page as it opens, the starting policies, the advice box at
 *   the founding month and on the played city.
 *
 * WHY THIS EXISTS. A release-plan session went through Jerus's 0.9.312 screenshots of a new player's first five minutes
 * and found a name and a globe pick before Found would light, and a wall of promises before the city appeared. TOUR1
 * (Jerus, 2026-12-11, "Yes, send it") widened the tour into the first hour; each of its changes is held here in the
 * window a player has, never in a model alone. TOUR2 (Jerus, 2026-12-13, his picture) cut the tour's 18 stops to eight
 * cards, with automatic building recommended on its own.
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

    /**
     * A window too short for automatic building's card to show at the top of Build: on a screen this size, smaller than the least, which
     * the window then follows (LeastWindow's second rule), its control lies wholly below the page's view until the tour scrolls it in
     * (REV-TOUR2 2; 460 tall until the window had a least). WIN1: at the least, 720 tall, Build's panel (560 px, its advice capped at
     * BuildAdvice.MAX_SUGGESTIONS) holds the control in view, so the scroll-in is for a screen smaller than the least.
     */
    static final double[] SHORT = {1536, 540};

    /** The least window the game is let be (LeastWindow's: 1080p at 150%, WIN1), where the page is wider than the window and its sides out of it. */
    static final double[] LEAST = {LeastWindow.WIDE, LeastWindow.HIGH};

    /** Screens the window's least is checked on, {wide, high, scale} in physical px: 1366 x 768 at 100%, 1920 x 1080 at 100, 150 and 200%, 3840 x 2160 at 200 and 300% (REV-TOUR2 delta 11). */
    static final double[][] SCREENS = {{1366, 768, 1}, {1920, 1080, 1}, {1920, 1080, 1.5}, {1920, 1080, 2}, {3840, 2160, 2}, {3840, 2160, 3}};

    /** The taskbar a screen's visual bounds leave out (logical px): Windows 11's. */
    static final double TASKBAR = 48;

    /** A window's frame round its scene, {wide, high} in logical px: Windows' edges and title bar, about. */
    static final double[] FRAME = {16, 39};

    /** A work area of 1366 x 820 px at 150%, {wide, high (physical px), scale, visual wide, high (logical px), the window's scale}: as Windows JavaFX gives it, in whole logical px (547 high, which is 821 px again), and as its fractions, which Stage rounds up before scaling (REV-TOUR2 delta 12). */
    static final double[][] ROUNDED = {{1366, 820, 1.5, 911, 547, 1.5}, {1366, 820, 1.5, 1366 / 1.5, 820 / 1.5, 1.5}};

    /** A 1366 x 768 screen at 100% under a window still at 200%, as ROUNDED's and the window's scale last: Windows JavaFX rescales a window dragged onto another screen only once more than 60% of it is there (REV-TOUR2 delta 13). */
    static final double[] MIXED = {1366, 768 - TASKBAR, 1, 1366, 768 - TASKBAR, 2};

    /** Windows a player may shrink the game to above the least, the last an odd one: the tour walked in each and in LEAST by presses alone (REV-TOUR2 delta 10; WIN1: the Steam Deck's 1280 x 800, an old laptop's 1366 x 768, above the least that grew to 1280 x 720). */
    static final double[][] SMALL = {{1280, 800}, {1366, 768}, {1470, 830}};

    /** The least window the pause box must fit, with the film control and the tutorial's row. */
    static final double[] MENU_LEAST = {1280, 720};

    /** How long the city in that window has stood unbuilt (months): its advice list long enough to put automatic building's card under the fold (REV-TOUR2 2). */
    static final int FOLD_MONTHS = 36;


    /** How many presses a held key sends before it is let go, in the fixtures for a key held down (the keyboard's repeat, REV-TOUR2 4). */
    static final int HELD_PRESSES = 3;

    /** The most borrowings the fixtures make to bring a city's rating off AAA (REV-TOUR2 12), each four times the last: a bound, the fixture stopping once it is off. */
    static final int MOST_BORROWINGS = 8;

    /** The longest the ring is given to go back to the goal card once it is on show again (ms): a bound, the wait ending once it has. */
    static final long GOAL_BACK_MS = 3_000;

    /** The questions of founding's step 2, in the order drawn (OpeningPoliciesCheck's). */
    static final List<String> QUESTIONS = List.of("Pensions", "EI", "Food assistance");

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
            cards();
            leavesNothing();
            labels();
            theFence();
            theFenceReads();
            theExitThatCannotSave();
            theSecondCopysWindow();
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
            // (TOUR2) At the larger size the fresh profile takes the start screen's first button, the tutorial's; at the other, New city.
            boolean tutorial = size == WINDOWS[1];
            Game g = game("quick");
            FirstHourBench b = bench(g, true, size);
            b.toMenu();
            List<String> column = b.menuColumn();
            check(at + ": a fresh profile's launch reaches a new player's start screen: " + FirstHour.MENU_FIRST + " first, New city second, no Continue",
                    column.size() > 2 && column.subList(0, 2).equals(List.of(FirstHour.MENU_FIRST, "New city")) && !column.contains("Continue"), column.toString());
            String first = tutorial ? FirstHour.MENU_FIRST : "New city";
            b.press(first);
            check(at + ": " + first + " opens the founding screen", b.screen().equals(FirstHourBench.foundingScreen()), b.screen());
            check(at + ": the Earth's data is here, so the page stands on the real Earth", b.until(WAIT_MS, b::earthKnown) && b.onEarth());
            boolean chosen = b.until(WAIT_MS, () -> b.spotChosen() && !b.nameShown().isBlank());
            check(at + ": the page opens with a spot chosen and a name in its field, no press made", chosen, "spot " + b.spotChosen() + ", name \"" + b.nameShown() + "\"");
            String place = b.spotPlace();
            double[] spot = b.spot();
            check(at + ": the spot is a place of the Earth's data (" + place + ") on the globe, not a click", place != null && !place.isBlank()
                    && Math.abs(spot[0]) <= 90 && Math.abs(spot[1]) <= 180, java.util.Arrays.toString(spot));
            String name = b.nameShown();
            check(at + ": the name in its field is that place's, as FoundingName gives it: " + name, name.equals(FoundingName.fromPlace(place)));
            String founder = tutorial ? FOUND_IT : NEXT_IT;   // the tutorial's one step founds; New city's first goes on (GLB1-B)
            boolean lit = b.until(WAIT_MS, () -> b.enabled(founder));
            check(at + ": " + founder + " lights once the spot's card is measured", lit && b.cardMeasured(), "card measured " + b.cardMeasured());
            check(at + ": ...and the spot is a good first city (FoundingScreen.goodStart, of at most " + FirstHourBench.quickTries()
                    + " draws): a river or lake in reach, no desert or ice, ground to found on", b.goodStart(), b.cardWarnings().toString());
            // The picture once the page is ready to found: the button lit, and the globe drawn (only where pictures are asked for).
            if (PICTURES != null && !PICTURES.isBlank()) b.until(WAIT_MS, () -> b.words().stream().noneMatch(w -> w.startsWith("Drawing the Earth")));
            picture(b, "1-founding-quick-start", size);
            choicesStay(at, b);
            List<String> faults = b.faults();
            check(at + ": the page fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": " + founder + " stands inside the window, over no other button and no word", b.over(founder).isEmpty(), b.over(founder).toString());
            // (REV-TOUR2 delta 2, 1) The tutorial's founding by Enter held down, as a player's hands found from the name field: its repeats
            // reach the tour it opens (the dive between holds them back). New city's: Next, step 2, then Start (OpeningPoliciesCheck holds Enter there).
            if (tutorial) {
                quietly(() -> { b.keyHeld(KeyCode.ENTER, HELD_PRESSES); return null; });
                b.until(WAIT_MS, b::tourUp);
            } else {
                quietly(() -> { b.press(NEXT_IT); return null; });
                check(at + ": Next opens step 2, the starting policies, and nothing is founded yet", b.foundingStep() == 2 && !name.equals(g.getCityName()), b.screen() + ", step " + b.foundingStep() + ", " + g.getCityName());
                startAndWait(b);
            }
            if (tutorial) {
                check(at + ": Enter held down on the page founds the city with the tour on its first card, the tutorial's: the key's repeats skip no card; no offer, no step 2",
                        b.tourUp() && !b.offerUp() && b.tourIndex() == 0, "up " + b.tourUp() + ", offer " + b.offerUp() + ", card " + b.tourIndex() + ", " + b.screen());
                check(at + ": ...with no step 2 and so no promises: nothing put on the city, no decision",
                        g.getDecisions().size() == 0, "decisions " + g.getDecisions().size());
                quietly(() -> { b.key(KeyCode.ENTER); return null; });
                check(at + ": ...and Enter, let go and pressed again, is the card's main button: the second card", b.tourUp() && b.tourIndex() == 1, "card " + b.tourIndex());
            } else {
                check(at + ": one press of Start on step 2 founds the city and opens it on its map", b.screen().equals(FirstHourBench.mapScreen()), b.screen());
            }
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
        check(at + ": Random is still a button", b.hasButton("Random"));
        check(at + ": the search is still a field to type a place in", b.searchOnShow());
        check(at + ": the name field can still be typed in", b.nameEditable());
        check(at + ": More options is a link under the money", b.hasLink("More options"));
        b.pressLink("More options");
        said = b.words();
        check(at + ": ...and Earth and Generated are still the two chips of the world, in its panel", b.hasButton("Earth") && b.hasButton("Generated"));
        List<String> missing = new ArrayList<>();
        for (Founding.Preset p : Founding.Preset.values()) if (p != Founding.Preset.CUSTOM && !said.contains(p.label())) missing.add(p.label());
        check(at + ": the presets are still its cards: Insane, Lean, Standard and Wealthy", missing.isEmpty(), "missing " + missing);
        check(at + ": ...and Set your own amounts is still a link, in More options", said.contains("Set your own amounts"));
        b.pressLink("Fewer options");
    }

    /** What the choices do on the quick start's page: Random names the city, a typed name stays, the generated world founds as it did. */
    static void choicesWork() throws Exception {
        double[] size = WINDOWS[1];
        Game g = game("choices");
        FirstHourBench b = bench(g, true, size);
        b.toMenu();
        b.press("New city");
        letTheCityGo(b);
        b.until(WAIT_MS, b::earthKnown);
        check("Random: the quick start's spot is there and measured before it is pressed", b.until(WAIT_MS, () -> b.spotChosen() && b.enabled(NEXT_IT)));
        double[] first = b.spot();
        b.press("Random");
        boolean moved = b.until(WAIT_MS, () -> b.spotChosen() && !java.util.Arrays.equals(b.spot(), first) && b.enabled(NEXT_IT));
        String place = b.spotPlace();
        check("Random: pressed again it picks another place (" + place + ") and its card is measured", moved);
        check("Random: the city is named for the new place while nobody typed a name", b.nameShown().equals(FoundingName.fromPlace(place)), b.nameShown());

        b.typeName("Ashford");
        double[] second = b.spot();
        b.press("Random");
        moved = b.until(WAIT_MS, () -> !java.util.Arrays.equals(b.spot(), second) && b.enabled(NEXT_IT));
        check("Random: once a name is typed, another spot picked leaves it alone", moved && b.nameShown().equals("Ashford"), "moved " + moved + ", name \"" + b.nameShown() + "\"");

        // Generated pressed while the quick start still draws (REV-TOUR1 2): what the draws bring back must not land on the generated page.
        check("Generated pressed while the quick start's draws are on the worker: their spot and seed are dropped, the page keeps the seed it showed (the one Found founds)",
                b.generatedDuringQuickStart());
        check("the generated world: its chip opens the seed's page, as it did - no line under the seed (GLB1-B, Jerus 2026-12-17), its words are the seed field's tooltip",
                !b.words().contains("The same number makes the same coast, lakes and ore.") && b.seedTip().contains("The same number is the same world"), b.seedTip());
        check("...and Next is lit at once with the typed name, no spot asked for", b.enabled(NEXT_IT));
        quietly(() -> { b.press(NEXT_IT); return null; });
        startAndWait(b);
        check("...Next and Start found Ashford on a generated world, not on the Earth", b.screen().equals(FirstHourBench.mapScreen()) && g.getCityName().equals("Ashford")
                && Double.isNaN(g.getFounding().getEarthLat()), g.getCityName() + ", lat " + g.getFounding().getEarthLat());
        b.close();
    }

    /** A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. */
    static void asBenchesOpenIt() throws Exception {
        Game g = game("bench");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        b.toMenu();
        b.press("New city");
        letTheCityGo(b);
        b.until(WAIT_MS, b::earthKnown);
        Thread.sleep(BENCH_QUIET_MS);
        check("a window made as every bench makes it opens the founding page as before: on the Earth, no spot chosen, no name",
                b.onEarth() && !b.spotChosen() && b.nameShown().isEmpty(), "spot " + b.spotChosen() + ", name \"" + b.nameShown() + "\"");
        check("...with nothing measured and Next dark, so no bench waits on a globe measure it did not ask for", !b.cardMeasured() && !b.enabled(NEXT_IT));
        b.close();
    }

    /* ----- 2 ----- */

    static void defaultsButton() throws Exception {
        out.println("--- 2. the starting policies: a first city's step 2 opens on None, and Start founds the defaults ---");
        Game plain = game("plain");
        List<String> firstWords = null;
        for (double[] size : new double[][] {MENU_LEAST, WINDOWS[1]}) {
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("button");
            String cityBefore = g.getCityName();
            FirstHourBench b = bench(g, false, size);
            toStepTwo(b);
            check(at + ": Next opens step 2 on the first city: \"Starting policies\", 2 of 2", b.foundingStep() == 2 && b.words().containsAll(List.of("Starting policies", "2 of 2")), b.words().toString());
            List<String> said = b.words();
            if (firstWords == null) firstWords = said;
            List<String> gone = new ArrayList<>();
            for (String q : QUESTIONS) if (!said.contains(q)) gone.add(q);
            check(at + ": nothing is hidden: the questions " + QUESTIONS + " are there, each with None, Lean and Generous", gone.isEmpty()
                    && java.util.Collections.frequency(said, "None") == QUESTIONS.size() && java.util.Collections.frequency(said, "Lean") == QUESTIONS.size()
                    && java.util.Collections.frequency(said, "Generous") == QUESTIONS.size(), "missing " + gone + ", " + said);
            check(at + ": it opens on None: nothing is staged, and nothing is founded before Start", b.staged().isEmpty() && java.util.Objects.equals(g.getCityName(), cityBefore), b.staged() + " " + g.getCityName());
            check(at + ": the foot has Back and " + FOUND_IT + ", and the link " + "Fine-tune" + " opens the dials", b.hasButton("‹ Back") && b.hasButton(FOUND_IT) && b.hasLink("Fine-tune"), said.toString());
            picture(b, "2-starting-policies", size);
            List<String> faults = b.faults();
            check(at + ": step 2 fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            check(at + ": ...nothing scrolls, and " + FOUND_IT + " stands inside the window, over no other button and no word", b.scrollRoom() < 1 && b.over(FOUND_IT).isEmpty(),
                    b.scrollRoom() + " px over, " + b.over(FOUND_IT));
            b.pressLink("Fine-tune");
            faults = b.faults();
            check(at + ": with Fine-tune open it fits too: nothing past the window, cut short or over other words, and nothing scrolls", faults.isEmpty() && b.scrollRoom() < 1, faults + ", " + b.scrollRoom());
            b.pressLink("Hide the dials");
            if (size == WINDOWS[1]) enterOnStepTwo();
            startAndWait(b);
            check(at + ": one press of Start opens the city on its map, at its founding month, named for the page's", b.screen().equals(FirstHourBench.mapScreen()) && g.getMonth() == Game.FOUNDING_MONTH
                    && g.getCityName() != null && !g.getCityName().equals(cityBefore), b.screen() + " " + g.getCityName());
            check(at + ": the city promises nothing and has decided nothing: the city as founded", promisesNothing(g), what(g));
            if (size == WINDOWS[1]) {
                Founding founded = g.getFounding();
                quietly(() -> { plain.newGame(founded); return null; });
                sameBooks("Start's city and the city newGame() founds with the same founding, no window at all", g, plain);
                sameCity("Start's city and the city newGame() founds with the same founding are the same save", g, plain);
            }
            b.close();
        }
        laterCity(firstWords);
    }

    /** New city pressed on the main screen, the Earth known, Random pressed, Next lit and pressed: step 2 of a founding, as a player gets there. */
    static void toStepTwo(FirstHourBench b) throws Exception {
        b.toMenu();
        b.press("New city");
        letTheCityGo(b);
        b.until(WAIT_MS, b::earthKnown);
        b.press("Random");
        b.until(WAIT_MS, () -> b.enabled(NEXT_IT));
        quietly(() -> { b.press(NEXT_IT); return null; });
    }

    /**
     * New city over a city whose autosave is its only copy asks first since SVS1 (DS-SAVE finding 7); the player here lets
     * it go, Replace it, as toFounding's does (GLB1-B: these fixtures found from a city that is open). Nothing when no card comes.
     */
    static void letTheCityGo(FirstHourBench b) throws Exception {
        b.until(CARD_MS, () -> b.cardHas("Replace it") || b.screen().equals(FirstHourBench.foundingScreen()));
        if (b.cardHas("Replace it")) quietly(() -> { b.pressOnCard("Replace it"); return null; });
    }

    /** Start the city pressed on step 2, and the dive into the spot waited out: the city's map. */
    static void startAndWait(FirstHourBench b) throws Exception {
        quietly(() -> { b.press(FOUND_IT); return null; });
        b.until(WAIT_MS, () -> b.screen().equals(FirstHourBench.mapScreen()));
    }

    /** Enter on a first city's step 2, nothing answered, starts the city as it was founded: the key Enter pressed once on each step. */
    static void enterOnStepTwo() throws Exception {
        Game g = game("enter");
        FirstHourBench b = bench(g, false, WINDOWS[1]);
        b.toMenu();
        b.press("New city");
        letTheCityGo(b);
        b.until(WAIT_MS, b::earthKnown);
        b.press("Random");
        b.until(WAIT_MS, () -> b.enabled(NEXT_IT));
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        check("Enter on step 1 goes on to step 2, as Next does", b.foundingStep() == 2 && b.screen().equals(FirstHourBench.foundingScreen()), b.screen() + " " + b.foundingStep());
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        b.until(WAIT_MS, () -> b.screen().equals(FirstHourBench.mapScreen()));
        check("Enter on a first city's step 2, nothing answered, starts the city as it was founded", b.screen().equals(FirstHourBench.mapScreen()) && promisesNothing(g), what(g));
        b.close();

        // A Fine-tune rate no preset has (REV-GLB1-B round 1, 19): food assistance at 5%, where Lean is 25% and Generous 75%, set on step 2 and started by Enter alone.
        Game h = game("enter-staged");
        FirstHourBench c = bench(h, false, WINDOWS[1]);
        toStepTwo(c);
        quietly(() -> { c.pressLink("Fine-tune"); c.dialStep("foodAssistance", "+", 1); return null; });
        check("fixture: step 2 has food assistance staged at 5% and nothing else: " + c.staged(), c.foundingStep() == 2 && c.staged().size() == 1 && c.staged().get(0).startsWith("Food assistance") && c.staged().get(0).endsWith("5%"), c.staged().toString());
        quietly(() -> { c.key(KeyCode.ENTER); return null; });
        c.until(WAIT_MS, () -> c.screen().equals(FirstHourBench.mapScreen()));
        double food = FirstHourBench.dialNow("foodAssistance", h.getEconomyManager().getTaxPolicy());
        check("Enter on step 2 starts the city with the dial staged, a rate no preset has: food assistance is " + food + ", exactly 5%", c.screen().equals(FirstHourBench.mapScreen()) && food == .05, c.screen() + " " + food);
        c.close();
    }

    /** A city that is not the first: step 2 is the same page (nothing on it asks whether a city was saved before). */
    static void laterCity(List<String> firstWords) throws Exception {
        Founding f = Founding.defaults();
        for (String where : List.of("slot 10", "the autosave")) {
            Game g = game("later");
            quietly(() -> {
                g.newGame(f);
                if (where.equals("slot 10")) g.saveGame(10); else { g.autosave("first hour"); g.awaitSaves(); }
                return null;
            });
            int slot = where.equals("slot 10") ? 10 : GameFiles.AUTOSAVE_SLOT;
            check("fixture: the scratch folder holds a saved city in " + where, Files.isRegularFile(g.getGameFiles().saveFile(slot)));
            double[] size = MENU_LEAST;
            String at = where + ", " + (int) size[0] + " x " + (int) size[1];
            FirstHourBench b = bench(g, false, size);
            toStepTwo(b);
            check(at + ": step 2 is up on the new city", b.foundingStep() == 2 && b.words().contains("Starting policies"), b.words().toString());
            List<String> now = b.words(), first = firstWords;   // the lead no longer names the city (GLB1-B), so the words are the same as they stand
            check(at + ": the page is the first city's: the same words", now.equals(first), firstOff(now, first));
            List<String> faults = b.faults();
            check(at + ": ...and it fits", faults.isEmpty(), faults.toString());
            b.close();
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
    static boolean borrowed(Game g) throws Exception { return borrowed(g, 4); }

    /** A real borrowing of so many times the least the Borrow page takes, through the same issue path: whether the paper was issued. */
    static boolean borrowed(Game g, double times) throws Exception {
        Borrowing.Ask none = new Borrowing.Ask("Term", null, 10, 0, Auction.Cap.DEFAULT, false, false);
        Borrowing.Ask ask = none.with(times * Borrowing.minimum(g, none));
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
                            "If a project needs funding, check costs in Borrow."));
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
            boolean ok = n.step() == FirstHour.Step.WARNING && n.alert() == first && n.page() == page && n.words().equals(FirstHour.warningWords(g, first, page))
                    && n.words().contains(first.title()) && n.words().contains(page.label(g));
            if (!ok) wrong.add(when + ": " + n.step() + " \"" + n.words() + "\" against " + first.kind() + " \"" + FirstHour.warningWords(g, first, page) + "\"");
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
        String margin = Formats.INSTANCE.percentage(g.getAutoBuilder().getSlack(), "%.0f%%");
        check(at + ": Build explains its current spare margin against forecast demand",
                b.words().contains("Automatic building targets capacity " + margin + " above forecast demand for essential services."), margin);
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
            check(at + ": a click on the warning opens the page the alert's card button opens (" + want.page().label(played) + "): " + byLink,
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

    /** A city founded in this window as the founding page's last step founds it (UserInterface.foundCity opens the city itself since GLB1-B). */
    static void foundAndStart(FirstHourBench b, Founding f) throws Exception {
        quietly(() -> { b.found(f); return null; });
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
            check(at + ": once the city is founded in a player's window and open on its map, the offer is up", b.tourUp() && b.offerUp() && b.screen().equals(FirstHourBench.mapScreen()),
                    b.screen() + ", up " + b.tourUp() + ", offer " + b.offerUp());
            FirstHourBench.Stand st = b.stand();
            double[] win = b.windowSize();
            check(at + ": it says FirstHour.OFFER_TITLE and FirstHour.OFFER, with its two buttons " + FirstHour.SKIP + " and " + FirstHour.TAKE,
                    FirstHour.OFFER_TITLE.equals(st.title()) && FirstHour.OFFER.equals(st.words()) && st.buttons().equals(List.of(FirstHour.SKIP, FirstHour.TAKE)),
                    st.title() + " / " + st.words() + " " + st.buttons());
            check(at + ": the card stands inside the window, nothing cut short or over other words, and the layer is the last over the whole window",
                    inside(st.card(), win, FirstHourBench.cardMargin()) && st.faults().isEmpty() && st.topmost() && st.covers(), st.faults() + " card " + java.util.Arrays.toString(st.card()));
            check(at + ": the clock stands while it is up, at the founding month", !b.running() && g.getMonth() == Game.FOUNDING_MONTH, "running " + b.running() + ", month " + g.getMonth());
            quietly(() -> { b.key(KeyCode.SPACE); return null; });
            check(at + ": Space under the offer runs no clock", !b.running() && b.offerUp() && g.getMonth() == Game.FOUNDING_MONTH);
            picture(b, "offer", size);
            if (size == WINDOWS[0]) {
                // The least window: the offer stands inside it, its buttons whole (REV-TOUR2 6; at 600 x 760 until the window had a least).
                quietly(() -> { b.resize(LEAST[0], LEAST[1]); return null; });
                b.until(10_000, () -> b.windowSize()[0] == LEAST[0] && b.windowSize()[1] == LEAST[1]);
                FirstHourBench.Stand thin = b.stand();
                double[] small = b.windowSize();
                check((int) LEAST[0] + " x " + (int) LEAST[1] + ", the least window: the offer stands inside the window, its two buttons whole and nothing cut short",
                        inside(thin.card(), small, FirstHourBench.cardMargin()) && thin.faults().isEmpty() && thin.buttons().equals(List.of(FirstHour.SKIP, FirstHour.TAKE)),
                        "card " + java.util.Arrays.toString(thin.card()) + " in " + java.util.Arrays.toString(small) + ", " + thin.buttons() + ", " + thin.faults());
                quietly(() -> { b.resize(size[0], size[1]); return null; });
                b.until(10_000, () -> b.windowSize()[0] == size[0] && b.windowSize()[1] == size[1]);
            }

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
            if (size == WINDOWS[0]) againAtEveryFounding(f, b, g);
            t.close();
            b.close();
        }
        savesAreNotOffered(f);
    }

    /** A second city founded in the same player's window is offered it again: asked at every founding. */
    static void againAtEveryFounding(Founding f, FirstHourBench b, Game game) throws Exception {
        // The first city has left a save in the folder, so this one is a later city; the founding opens it on its map.
        NewGameCheck.FoundingIdentity previous = NewGameCheck.foundingIdentity(game);
        quietly(() -> { b.found(f); return null; });
        NewGameCheck.FoundingIdentity next = NewGameCheck.foundingIdentity(game);
        check("asked at every founding: the new city and history share a fresh root identity, with no prior pair, origin or session",
                next.unwritten() && next.replaces(previous));
        check("asked at every founding: a second city founded in the same window is offered the tutorial again", b.offerUp() && b.screen().equals(FirstHourBench.mapScreen()),
                b.screen() + ", offer " + b.offerUp());
        quietly(() -> { b.tourPress(FirstHour.SKIP); return null; });
        check("...and its Skip leaves it on its map with no tour up", !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()));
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

    /** The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. */
    static final List<String> BENEATH = List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl("land"), FirstHour.railControl("rankings"),
            FirstHour.railControl("policy"), FirstHour.railControl("build"));

    /** The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. */
    static final List<String> ORDER = List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, FirstHour.BORROW_CARD, FirstHour.RULES_CARD,
            FirstHour.WARNINGS_CARD, FirstHour.RAIL_CARD, FirstHour.GO_CARD);

    /** The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). */
    static final Map<String, Set<BuildingType>> SERVICE_TYPES = Map.of("power", EnumSet.of(BuildingType.ELECTRICITY, BuildingType.WATER),
            "roads", EnumSet.of(BuildingType.INFRASTRUCTURE, BuildingType.PORTS), "schools", EnumSet.of(BuildingType.EDUCATION),
            "care", EnumSet.of(BuildingType.HEALTHCARE), "police", EnumSet.of(BuildingType.SAFETY));

    /** The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). */
    static final int MOST_MONTHS_TO_AN_ALERT = 48;

    /** The most a card's words may run to (Jerus: one or two sentences, short). */
    static final int MOST_SENTENCES = 2, MOST_WORDS = 25;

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

    /** Whether the card stands in the middle of the window. */
    static boolean centred(double[] card, double[] win) {
        return card != null && Math.abs(card[0] + card[2] / 2 - win[0] / 2) < 2 && Math.abs(card[1] + card[3] / 2 - win[1] / 2) < 2;
    }

    /** How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. */
    static int sentences(String s) { return s.strip().split("[.!?](\\s+|$)").length; }

    static int wordCount(String s) { return s.strip().split("\\s+").length; }

    static void cards() throws Exception {
        out.println("--- 5. eight cards, each on its own control where it has one ---");
        Game model = founded("cards-model", 0);
        List<FirstHour.Card> cards = FirstHour.cards(model);
        List<String> ids = cards.stream().map(FirstHour.Card::id).toList();
        check("the cards are Jerus's eight, in his order: build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go", ids.equals(ORDER), ids.toString());
        boolean short_ = true;
        String longest = "";
        for (FirstHour.Card c : cards) {
            String w = FirstHour.GO_CARD.equals(c.id()) ? FirstHour.GOAL_WHERE : c.words();
            if (sentences(w) > MOST_SENTENCES || wordCount(w) > MOST_WORDS) { short_ = false; longest = c.id() + ": " + w; }
        }
        check("...each has a title and its words, " + MOST_SENTENCES + " sentences of at most " + MOST_WORDS + " words between them (the last card's goal line is FirstGoal's)",
                short_ && cards.stream().allMatch(c -> c.title() != null && !c.title().isBlank() && c.words() != null && !c.words().isBlank()), longest);
        FirstHour.Card build = cards.get(0), investors = cards.get(1), auto = cards.get(2), borrow = cards.get(3), rules = cards.get(4), warnings = cards.get(5),
                rail = cards.get(6), go = cards.get(7);
        check("...build points at the city's categories on Build, automatic building at its card on Build, borrow at the rail's Finances and opens it,"
                + " the rules at the rail's Policy and open it, the warnings at the alert row, the rest of the rail at the rail, go at the goal card (the clock's play its fallback)",
                build.control().equals(FirstHour.BUILD_CONTROL) && "build".equals(build.page()) && auto.control().equals(FirstHour.AUTO_CONTROL) && "build".equals(auto.page())
                        && borrow.control().equals(FirstHour.railControl("finances")) && "finances".equals(borrow.page())
                        && rules.control().equals(FirstHour.railControl("policy")) && "policy".equals(rules.page())
                        && warnings.control().equals(FirstHour.ALERTS_CONTROL) && warnings.page() == null && rail.control().equals(FirstHour.RAIL_CONTROL) && rail.page() == null
                        && go.control().equals(FirstHour.GOAL_CONTROL) && FirstHour.PLAY_CONTROL.equals(go.fallback()) && go.page() == null);
        check("...the investors card points at nothing and opens nothing: the market has no control of its own, so it stands in the middle", investors.control() == null && investors.page() == null);

        // The build card's chips: every type the city builds and no other.
        Set<BuildingType> named = EnumSet.noneOf(BuildingType.class), cityBuilds = EnumSet.noneOf(BuildingType.class);
        boolean known = true;
        for (FirstHour.Chip ch : build.chips()) {
            Set<BuildingType> t = SERVICE_TYPES.get(ch.key());
            if (t == null) known = false;
            else named.addAll(t);
        }
        for (BuildAdvice.Category c : BuildAdvice.categories()) if (c.cityBuilds()) cityBuilds.addAll(c.types());
        check("the build card's chips name every building the city builds itself and no other (BuildAdvice's city categories: " + cityBuilds + ")",
                known && named.equals(cityBuilds), named + " against " + cityBuilds);
        List<String> categories = BuildAdvice.categories().stream().filter(BuildAdvice.Category::cityBuilds).map(BuildAdvice.Category::name).toList();
        check("...the chips use Build's category names in order", build.chips().stream().map(FirstHour.Chip::name).toList().equals(categories), build.chips().toString());
        check("...and automatic building's words name the same services", build.chips().stream().allMatch(ch -> FirstHour.AUTO_OFF.toLowerCase().contains(ch.name().toLowerCase())
                && FirstHour.AUTO_ON.toLowerCase().contains(ch.name().toLowerCase())));

        // The borrow card's letters: the ladder holds every letter the game gives, and the city's own is the one marked.
        Set<String> given = new java.util.LinkedHashSet<>();
        for (int i = 0; i <= 100; i++) given.add(Game.ratingOf(i / 100.0, 0, 1));
        check("the borrow card's ladder is every letter Game.ratingOf gives, best to worst: " + FirstHour.LADDER, FirstHour.LADDER.equals(List.copyOf(given)), given.toString());
        boolean marked = true;
        for (String own : FirstHour.LADDER) {
            List<FirstHour.Chip> chips = FirstHour.ratingChips(own);
            List<String> names = chips.stream().map(FirstHour.Chip::name).toList();
            List<String> mine = chips.stream().filter(ch -> ch.words() != null).map(FirstHour.Chip::name).toList();
            List<String> want = FirstHour.LADDER.stream().filter(r -> FirstHour.ANCHORS.contains(r) || r.equals(own)).toList();
            marked &= mine.equals(List.of(own)) && names.equals(want) && chips.stream().filter(ch -> ch.words() != null).allMatch(ch -> FirstHour.YOURS.equals(ch.words()));
        }
        check("...at every rating, the card shows AAA, BBB and CCC with the city's own among them in the ladder's order, and only the city's own is marked \"" + FirstHour.YOURS + "\"", marked);
        check("...and on a founded city the letter marked is the city's own, Game.getCreditRating() (" + model.getCreditRating() + ")",
                borrow.chips().stream().filter(ch -> ch.words() != null).map(FirstHour.Chip::name).toList().equals(List.of(model.getCreditRating())), borrow.chips().toString());

        check("the four policy chips use the names of the corresponding Policy tabs",
                rules.chips().stream().map(FirstHour.Chip::name).toList().equals(FirstHourBench.policyTabs()), rules.chips().toString());

        // The rest of the rail: the rail's own entries in its order, less the two with cards of their own.
        List<String> railKeys = FirstHour.RAIL.stream().map(FirstHour.RailLine::key).toList();
        check("the rail card's entries are the rail less " + FirstHour.OWN_CARDS + ", which have cards of their own, and say each entry's line",
                rail.chips().stream().map(FirstHour.Chip::key).toList().equals(railKeys)
                        && rail.chips().stream().map(FirstHour.Chip::words).toList().equals(FirstHour.RAIL.stream().map(FirstHour.RailLine::words).toList()));
        check("...Finances is among them (Jerus, 12-13), and neither Build nor Policy is", railKeys.contains("finances") && !railKeys.contains("build") && !railKeys.contains("policy"));

        // The warnings card: the city's own first three where the row has any, none else.
        check("the warnings card shows none of the city's own where its row is empty (the examples instead)", FirstHour.warningsShown(null).isEmpty());
        Game played = founded("cards-played", 48);
        Alerts.View view = played.getAlerts().view(played);
        List<Alerts.Alert> shown = FirstHour.warningsShown(view);
        check("...and where it has some, its first " + FirstHour.WARNINGS_SHOWN + " in the row's order (a city played four years: " + view.row().size() + " alerts)",
                shown.equals(view.row().subList(0, Math.min(FirstHour.WARNINGS_SHOWN, view.row().size()))) && (view.row().isEmpty() || !shown.isEmpty()), shown.toString());

        // The examples: each in the tone the game gives its figure (REV-TOUR2 5: the picture's 6% hungry is amber in the game, red from a fifth).
        boolean toned = true;
        String offTone = "";
        for (FirstHour.Example x : FirstHour.EXAMPLES) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("^(\\d+(?:\\.\\d+)?)%").matcher(x.words());
            if (!m.find()) continue;
            double share = Double.parseDouble(m.group(1)) / 100;
            int level = switch (x.kind()) {
                case FOOD -> CityNeeds.level(share, CityNeeds.HUNGER_YELLOW, CityNeeds.HUNGER_RED, true);
                case OUT_OF_WORK -> CityNeeds.joblessLevel(share);
                default -> -1;
            };
            if (level < 1 || (level == 2) != x.red()) {
                toned = false;
                offTone = x.words() + " drawn " + (x.red() ? "red" : "amber") + ", the game's level " + level;
            }
        }
        check("the warnings card's examples are each in the tone the game gives its figure: hunger red from CityNeeds.HUNGER_RED, out of work amber past JOBLESS_HIGH",
                toned, offTone);

        // The last card: the goal live, and the button by the city's age.
        String goal = FirstGoal.tourLine(FirstGoal.of(model));
        check("the last card's words are the city's goal, FirstGoal's, and where its card stands: " + go.words(), go.words().equals(goal == null ? FirstHour.GOAL_WHERE : goal + " " + FirstHour.GOAL_WHERE));
        check("...its title is the city's own year (" + go.title() + "), and its button " + FirstHour.START + " at the founding, " + FirstHour.RUN + " later",
                go.title().contains(String.valueOf(CityCalendar.yearOf(model.getMonth()))) && FirstHour.START.equals(FirstHour.lastButton(model))
                        && FirstHour.RUN.equals(FirstHour.lastButton(played)), go.title());

        for (double[] size : WINDOWS) walkTheCards(size);
        warningsOfAPlayedCity();
        resizedWalk();
        belowTheFold();
        missingControl();
        theSwitch();
    }

    /**
     * Automatic building's control wholly below Build's view when its card comes up: a short window over a city whose advice list is
     * long, its unbuilt years asking for every work. The tour scrolls it in, ringed and whole over the shade's hole (REV-TOUR2 2).
     */
    static void belowTheFold() throws Exception {
        Game g = founded("fold", FOLD_MONTHS);
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        quietly(() -> { b.openCity(); return null; });
        quietly(() -> { b.clock(false, 0); return null; });
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Card> cards = FirstHour.cards(g);
        FirstHour.Card auto = cards.get(2);
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        quietly(() -> { b.onScreen(SHORT[0], SHORT[1]); b.resize(SHORT[0], SHORT[1]); return null; });
        b.until(10_000, () -> b.windowSize()[0] == SHORT[0] && b.windowSize()[1] == SHORT[1]);
        check("fixture: at " + (int) SHORT[0] + " x " + (int) SHORT[1] + ", on a screen that size, smaller than the least, on card 2 of a city " + FOLD_MONTHS + " months unbuilt, automatic building's control (" + auto.control()
                + ") lies wholly below Build's view", b.tourIndex() == 1 && b.belowView(auto.control()), "control and view (top, foot) " + java.util.Arrays.toString(b.inView(auto.control())));
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand st = cardStands("below the fold", b, g, 2, cards.size(), auto, cards.get(0).page());
        check("below the fold: ...the tour scrolled it into Build's view, so its ring stands over the control and the shade's hole", !b.belowView(auto.control()) && st.ring() != null && st.holed(),
                "control and view " + java.util.Arrays.toString(b.inView(auto.control())) + ", ring " + java.util.Arrays.toString(st.ring()));
        b.close();
    }

    /** A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. */
    static void missingControl() throws Exception {
        Game g = game("missing");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        // The map's key put out before the tour, as a player leaves it: at this size it reaches the goal card's place (GoalCard.cover).
        quietly(() -> { b.mapKey(); return null; });
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Card> cards = FirstHour.cards(g);
        // Automatic building's control is a card on the page the first card has open: with its id off it, the page is as a screen that sets no id leaves it.
        FirstHour.Card s = cards.get(2);
        quietly(() -> { b.dropId(s.control()); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand st = b.stand();
        double[] win = b.windowSize();
        check("a card whose control the window cannot show (" + s.control() + " is on no node): the card stands in the middle with its words whole, with no ring",
                b.tourIndex() == 2 && st.carriers() == 0 && st.ring() == null && s.words().equals(st.words()) && centred(st.card(), win) && inside(st.card(), win, FirstHourBench.cardMargin())
                        && st.faults().isEmpty(),
                "card " + b.tourIndex() + ", carriers " + st.carriers() + ", ring " + java.util.Arrays.toString(st.ring()) + ", card " + java.util.Arrays.toString(st.card()));
        check("...with its buttons, so the player is not stuck: " + st.buttons(), st.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.MYSELF, FirstHour.TURN_ON)), st.buttons().toString());
        quietly(() -> { b.tourPress(FirstHour.MYSELF); return null; });
        FirstHourBench.Stand after = b.stand();
        check("...and " + FirstHour.MYSELF + " goes on: the borrow card is up, with its own control ringed and whole", b.tourIndex() == 3 && after.ring() != null && after.whole() && after.same(),
                "card " + b.tourIndex());
        // The goal card stood aside under the map's key, out since before the tour: the last card points at its fallback, the clock's play.
        for (int i = 3; i < cards.size() - 1; i++) quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand last = b.stand();
        FirstHour.Card go = cards.getLast();
        check("fixture: the map's key, out since before the tour, covers the goal card's place at " + (int) win[0] + " x " + (int) win[1] + ", so the card stands aside", b.goalAside());
        check("...and with the goal card aside, the last card points at its fallback " + go.fallback() + ", ringed and whole",
                b.tourIndex() == cards.size() - 1 && go.fallback().equals(last.control()) && last.ring() != null && last.whole() && last.same(),
                "control " + last.control() + ", ring " + java.util.Arrays.toString(last.ring()) + ", whole " + last.whole() + ", same " + last.same());
        // ...and the window made larger, where the key no longer reaches the card's place: the card is back, and the ring goes back to it (REV-TOUR2 7).
        b.resize(WINDOWS[1][0], WINDOWS[1][1]);
        b.until(GOAL_BACK_MS, () -> FirstHour.GOAL_CONTROL.equals(b.stand().control()) && b.stand().same());
        FirstHourBench.Stand back = b.stand();
        check("fixture: at " + (int) WINDOWS[1][0] + " x " + (int) WINDOWS[1][1] + " the key, still out, no longer covers the card's place, so it is back", !b.goalAside());
        check("...and with the goal card back, the ring goes back to it from the clock's play, over the shade's hole",
                FirstHour.GOAL_CONTROL.equals(back.control()) && back.same() && back.ring() != null && holds(back.ring(), back.controlBox(), FirstHourBench.ringPad()) && back.holed(),
                "control " + back.control() + ", same " + back.same() + ", ring " + java.util.Arrays.toString(back.ring()));
        b.close();
    }

    /** Every card of the tour, by its main button, on a city founded in a window of this size. */
    static void walkTheCards(double[] size) throws Exception {
        String at = (int) size[0] + " x " + (int) size[1];
        Game g = game("cards");
        FirstHourBench b = bench(g, false, size);
        foundAndStart(b, Founding.defaults());
        check(at + ": automatic building is off on a city founded as a player founds one (the tour recommends it, and never turns it on unasked)", !g.getAutoBuilder().isOn());
        List<String> want = new ArrayList<>(), wantNames = new ArrayList<>();
        List<String> keys = b.railKeys(), labels = b.railLabels();
        for (int i = 0; i < keys.size(); i++) if (!FirstHour.OWN_CARDS.contains(keys.get(i))) { want.add(keys.get(i)); wantNames.add(labels.get(i)); }
        List<String> railKeys = FirstHour.RAIL.stream().map(FirstHour.RailLine::key).toList();
        check(at + ": FirstHour.RAIL's keys are the rail's own, in its order, less " + FirstHour.OWN_CARDS + ": " + want, railKeys.equals(want), railKeys + " against " + want);
        check(at + ": ...and its names are the rail's own words for them", FirstHour.RAIL.stream().map(FirstHour.RailLine::name).toList().equals(wantNames),
                FirstHour.RAIL.stream().map(FirstHour.RailLine::name).toList() + " against " + wantNames);
        check(at + ": every button the rail draws carries its stable id, FirstHour.railControl(key), in the same order", b.railIds().equals(keys.stream().map(FirstHour::railControl).toList()),
                b.railIds().toString());
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Card> cards = FirstHour.cards(g);
        check(at + ": the menu's " + FirstHour.MENU + " starts the tour at its first card of " + cards.size(), b.tourUp() && !b.offerUp() && b.tourIndex() == 0 && b.tourCount() == cards.size(),
                "up " + b.tourUp() + ", card " + b.tourIndex() + " of " + b.tourCount());
        String page = null;
        for (int i = 0; i < cards.size(); i++) {
            FirstHour.Card s = cards.get(i);
            if (s.page() != null) page = s.page();
            FirstHourBench.Stand st = cardStands(at, b, g, i, cards.size(), s, page);
            if (FirstHour.GO_CARD.equals(s.id()))
                check(at + ": the last card points at the goal card itself, on show at this size, not at its fallback (REV-TOUR2 10)",
                        FirstHour.GOAL_CONTROL.equals(st.control()) && st.same(), "control " + st.control() + ", same " + st.same());
            nothingBeneath(at + ": card " + (i + 1) + " (" + s.id() + ")", b, g, st, page);
            picture(b, String.format("card-%d-%s", i + 1, s.id()), size);
            // Automatic building's card moves on by "I'll build it myself", which leaves the switch as it is; every other by its main button.
            String button = i + 1 == cards.size() ? FirstHour.lastButton(g) : FirstHour.AUTO_CARD.equals(s.id()) ? FirstHour.MYSELF : FirstHour.NEXT;
            if (i + 1 == cards.size()) quietly(() -> { b.clock(false, 0); return null; });   // the slowest step: the clock the last button starts lands no month while the check reads it
            quietly(() -> { b.tourPress(button); return null; });
        }
        check(at + ": " + FirstHour.lastButton(g) + " at the last card ends the tour and starts the clock: nothing is up and the map, the screen from before the tour, is back",
                !b.tourUp() && b.running() && b.screen().equals(FirstHourBench.mapScreen()), "up " + b.tourUp() + ", running " + b.running() + ", " + b.screen());
        check(at + ": ...and the walk left automatic building off", !g.getAutoBuilder().isOn());
        b.close();
    }

    /** What the card on show stands on, as the window draws it. */
    static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws Exception {
        String who = at + ": card " + (i + 1) + " of " + n + " (" + s.id() + ")";
        FirstHourBench.Stand st = b.stand();
        double[] win = b.windowSize();
        String counter = (i + 1) + " of " + n;
        check(who + ": it is the card on show, its dots saying \"" + counter + "\"", s.id().equals(st.stop()) && counter.equals(st.counter()), st.stop() + " / " + st.counter());
        if (page != null) check(who + ": its page is the one on show (" + page + ")", page.equals(st.page()), "page " + st.page());
        boolean warnings = FirstHour.WARNINGS_CARD.equals(s.id());
        if (s.control() == null || warnings && b.alertCount() == 0 && !st.shown()) {
            check(who + ": it has " + (s.control() == null ? "no control of its own" : "an empty alert row to point at") + ", so it stands in the middle of the window with no ring",
                    st.ring() == null && centred(st.card(), win), "ring " + java.util.Arrays.toString(st.ring()) + ", card " + java.util.Arrays.toString(st.card()));
        } else {
            String pointed = st.control();
            check(who + ": its control " + pointed + (pointed != null && pointed.equals(s.fallback()) ? " (its fallback: " + s.control() + " is off show here)" : "")
                    + " is found by its id, on show and whole inside the window", st.carriers() > 0 && st.shown() && st.whole(),
                    "carriers " + st.carriers() + ", shown " + st.shown() + ", whole " + st.whole() + ", box " + java.util.Arrays.toString(st.controlBox()));
            check(who + ": the tour points at that control and the ring is round it, " + FirstHourBench.ringPad() + " px clear, over the shade's hole",
                    st.same() && holds(st.ring(), st.controlBox(), FirstHourBench.ringPad()) && st.holed(),
                    "same " + st.same() + ", ring " + java.util.Arrays.toString(st.ring()) + ", control " + java.util.Arrays.toString(st.controlBox()) + ", holed " + st.holed());
            check(who + ": the card covers no part of the control, and stands clear of its ring", st.controlBox() != null && st.card() != null && !overlap(st.card(), st.controlBox()) && !overlap(st.card(), st.ring()),
                    "card " + java.util.Arrays.toString(st.card()) + ", control " + java.util.Arrays.toString(st.controlBox()));
        }
        boolean autoOff = FirstHour.AUTO_CARD.equals(s.id()) && !g.getAutoBuilder().isOn();
        List<String> buttons = i + 1 == n ? List.of(FirstHour.SKIP_TOUR, FirstHour.lastButton(g))
                : autoOff ? List.of(FirstHour.SKIP_TOUR, FirstHour.MYSELF, FirstHour.TURN_ON) : List.of(FirstHour.SKIP_TOUR, FirstHour.NEXT);
        check(who + ": the card shows its title and words whole, its dots, " + buttons + ", inside the window and nothing cut short",
                s.title().equals(st.title()) && s.words().equals(st.words()) && st.buttons().equals(buttons) && inside(st.card(), win, FirstHourBench.cardMargin()) && st.faults().isEmpty(),
                "title " + st.title() + ", words " + st.words() + ", buttons " + st.buttons() + ", card " + java.util.Arrays.toString(st.card()) + ", " + st.faults());
        List<String> body = bodyOf(b, s);
        check(who + ": its chips say what the card says: " + body, st.body().equals(body), st.body() + " against " + body);
        if (warnings) check(who + ": its warnings are drawn in their tones, red for a red one, amber for an amber: " + b.warningTonesExpected(),
                b.warningTones().equals(b.warningTonesExpected()), b.warningTones().toString());
        check(who + ": the tour's layer is the last of the window's layers and covers it", st.topmost() && st.covers());
        return st;
    }

    /** The words a card's body must show, one to a label, in the order drawn. */
    static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception {
        List<String> out = new ArrayList<>();
        switch (s.id()) {
            case FirstHour.AUTO_CARD -> out.addAll(List.of(FirstHour.AUTO_SWITCH, FirstHour.AUTO_WHERE, FirstHour.RECOMMENDED));
            case FirstHour.WARNINGS_CARD -> out.addAll(b.warningsExpected());
            case FirstHour.RAIL_CARD -> s.chips().forEach(ch -> { out.add(ch.name()); out.add(ch.words()); });
            case FirstHour.GO_CARD -> s.chips().forEach(ch -> { out.addAll(List.of(ch.name().split(" "))); out.add(ch.words()); });
            default -> s.chips().forEach(ch -> { out.add(ch.name()); if (ch.words() != null) out.add(ch.words()); });
        }
        return out;
    }

    /** Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. */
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
        check(who + ": Space, a press on " + under + " beneath and the wheel change nothing: no clock, the same card, page, screen, month and money",
                !b.running() && b.tourIndex() == index && b.screen().equals(screen) && (page == null || b.railPage().equals(page)) && g.getMonth() == month && g.getCash() == cash
                        && b.pageScroll() == scroll,
                "running " + b.running() + ", card " + b.tourIndex() + " (was " + index + "), " + b.screen() + " (was " + screen + "), page " + b.railPage() + ", month " + g.getMonth() + ", scroll " + b.pageScroll() + " (was " + scroll + ")");
    }

    private static boolean inCard(FirstHourBench.Stand st, double[] point) {
        return st.card() != null && point[0] >= st.card()[0] && point[0] <= st.card()[0] + st.card()[2] && point[1] >= st.card()[1] && point[1] <= st.card()[1] + st.card()[3]
                || st.ring() != null && point[0] >= st.ring()[0] && point[0] <= st.ring()[0] + st.ring()[2] && point[1] >= st.ring()[1] && point[1] <= st.ring()[1] + st.ring()[3];
    }

    /** The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. */
    static void warningsOfAPlayedCity() throws Exception {
        Game played = game("cards-played-window");
        FirstHourBench b = bench(played, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        for (int m = 0; m < MOST_MONTHS_TO_AN_ALERT && b.alertCount() == 0; m++) quietly(() -> { b.stepMonth(); return null; });
        check("fixture: the city played month by month in the window until its alert row has alerts (month " + played.getMonth() + ", " + b.alertCount() + " alerts)", b.alertCount() > 0);
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Card> cards = FirstHour.cards(played);
        String page = null;
        for (int i = 0; i < 5; i++) {
            if (cards.get(i).page() != null) page = cards.get(i).page();
            String button = FirstHour.AUTO_CARD.equals(cards.get(i).id()) ? FirstHour.MYSELF : FirstHour.NEXT;
            quietly(() -> { b.tourPress(button); return null; });
        }
        FirstHourBench.Stand st = cardStands("a played city", b, played, 5, cards.size(), cards.get(5), page);
        check("...the warnings card stands on the alert row, and its chips are the city's own, not the examples: " + st.body(),
                FirstHour.ALERTS_CONTROL.equals(st.control()) && st.ring() != null && !st.body().contains(FirstHour.FOR_EXAMPLE) && !st.body().isEmpty(), st.control() + " / " + st.body());
        check("...and the ring goes round the row's chips, not the strip the row may fill", st.ring() != null && st.controlBox() != null
                && st.ring()[2] <= st.controlBox()[2] + 2 * FirstHourBench.ringPad() + 1, "ring " + java.util.Arrays.toString(st.ring()) + ", chips " + java.util.Arrays.toString(st.controlBox()));
        picture(b, "card-6-warnings-played", WINDOWS[0]);
        b.close();
    }

    /** A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. */
    static void resizedWalk() throws Exception {
        Game g = game("resize");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        quietly(() -> { b.clock(false, 0); return null; });   // the slowest step: the clock the last card starts lands no month while the check reads it
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        List<FirstHour.Card> cards = FirstHour.cards(g);
        String page = null;
        for (int i = 0; i < cards.size(); i++) {
            FirstHour.Card s = cards.get(i);
            if (s.page() != null) page = s.page();
            if (i == 2 || i == 3 || i == 6 || i == cards.size() - 1) {
                for (double[] size : List.of(WINDOWS[1], WINDOWS[0])) {
                    String at = "resized to " + (int) size[0] + " x " + (int) size[1];
                    quietly(() -> { b.resize(size[0], size[1]); return null; });
                    b.until(10_000, () -> b.windowSize()[0] == size[0] && b.windowSize()[1] == size[1]);
                    cardStands(at, b, g, i, cards.size(), s, page);
                }
            }
            if (i == 0 || i == cards.size() - 1) {
                // The press on the highlighted control does what the main button does (at the last card, starts the city), and the control itself is not pressed.
                FirstHourBench.Stand st = b.stand();
                double[] c = b.centreOf(st.control());
                String screen = b.screen();
                quietly(() -> { b.pressAt(c[0], c[1]); return null; });
                String map = FirstHourBench.mapScreen();
                if (i == 0) {
                    check("a press on the highlighted control (" + st.control() + ") moves on as Next does: card 2 is up, and Build is still the page on show",
                            b.tourIndex() == 1 && cards.get(1).id().equals(b.stand().stop()) && b.screen().equals(screen), "card " + b.tourIndex() + ", " + b.screen());
                } else {
                    check("...and a press on the last card's control (" + st.control() + ") is " + FirstHour.lastButton(g) + ": the tour is over, the clock runs, the screen from before"
                            + " the tour is back (the map), and what it points at was not pressed (no Rankings)",
                            !b.tourUp() && b.running() && b.screen().equals(map) && g.getMonth() == Game.FOUNDING_MONTH,
                            "up " + b.tourUp() + ", running " + b.running() + ", " + b.screen() + " (under the card " + screen + ")");
                }
            } else {
                String button = FirstHour.AUTO_CARD.equals(s.id()) ? FirstHour.MYSELF : FirstHour.NEXT;
                quietly(() -> { b.tourPress(button); return null; });
            }
        }
        smallWindows(b, g);
        b.close();
    }

    /**
     * The tour can always go on, the check of REV-TOUR2 delta 10: walked by presses alone in LEAST and each of SMALL's windows, from its
     * first card in both of automatic building's states, set afresh for each. At every card every control lies wholly in the window,
     * under its own middle by the scene's picking, and nothing on the card runs past the window or is cut short; the middle of a ring's
     * opening is off the card and a press there lands in it; and a press by coordinates, there or on the card's main button where it
     * has no ring, moves the tour on. Nothing is pressed by Button.fire(). First, leastWindow.
     */
    static void smallWindows(FirstHourBench b, Game g) throws Exception {
        List<double[]> sizes = new ArrayList<>(List.of(LEAST));
        sizes.addAll(List.of(SMALL));
        leastWindow(b);
        List<String> faults = new ArrayList<>(), walkedAt = new ArrayList<>();
        int walked = 0, ringed = 0;
        for (double[] size : sizes) {
            String at = (int) size[0] + " x " + (int) size[1];
            walkedAt.add(at);
            quietly(() -> { b.clock(false, 0); b.resize(size[0], size[1]); return null; });
            b.until(10_000, () -> b.windowSize()[0] == size[0] && b.windowSize()[1] == size[1]);
            for (boolean auto : new boolean[] {false, true}) {
                quietly(() -> { b.tourFromStart(auto); return null; });
                int n = b.tourCount();
                for (int i = 0; i < n && b.tourUp(); i++) {
                    FirstHourBench.Step st = b.step();
                    String where = at + ", automatic building " + (auto ? "on" : "off") + ", card " + (i + 1) + " " + st.stop();
                    if (FirstHour.GO_CARD.equals(st.stop())) {
                        FirstHourBench.Stand goal = b.stand();
                        if (!FirstHour.GOAL_CONTROL.equals(goal.control()) || !goal.whole())
                            faults.add(where + ": population goal outside the scene " + java.util.Arrays.toString(goal.controlBox()));
                    }
                    String main = i + 1 == n ? FirstHour.lastButton(g) : FirstHour.AUTO_CARD.equals(st.stop()) && !g.getAutoBuilder().isOn() ? FirstHour.TURN_ON : FirstHour.NEXT;
                    double[] mainBox = null;
                    walked++;
                    for (int c = 0; c < st.controls().size(); c++) {
                        String name = st.controls().get(c).name();
                        double[] x = st.controls().get(c).box();
                        if (!(x[0] >= -.5 && x[1] >= -.5 && x[0] + x[2] <= size[0] + .5 && x[1] + x[3] <= size[1] + .5)) faults.add(where + ": " + name + " past the window " + java.util.Arrays.toString(x));
                        else if (!name.equals(st.underMiddles().get(c))) faults.add(where + ": " + name + " not under its own middle (" + st.underMiddles().get(c) + ")");
                        if (name.equals(main)) mainBox = x;
                    }
                    if (!st.faults().isEmpty()) faults.add(where + ": " + st.faults());
                    double[] r = st.ring(), press;
                    if (r != null) {
                        ringed++;
                        press = new double[] {r[0] + r[2] / 2, r[1] + r[3] / 2};
                        String lands = st.ringLands();
                        if (!FirstHourBench.tourLayerId().equals(lands) || coversMiddle(st.card(), r))
                            faults.add(where + ": a press at the ring's middle lands on " + lands + (coversMiddle(st.card(), r) ? ", the card over it" : "") + " " + java.util.Arrays.toString(r));
                    } else if (mainBox != null) {
                        press = new double[] {mainBox[0] + mainBox[2] / 2, mainBox[1] + mainBox[3] / 2};
                    } else {
                        faults.add(where + ": no ring and no " + main + " on the card");
                        break;
                    }
                    quietly(() -> { b.pressOnce(press[0], press[1]); return null; });     // at the last card, the clock it starts at its slowest step lands no month before the next start stops it
                    if (!(i + 1 == n ? !b.tourUp() : b.tourUp() && b.tourIndex() == i + 1)) {
                        faults.add(where + ": a press at " + (int) press[0] + "," + (int) press[1] + (r != null ? " in the ring" : " on " + main) + " did not move the tour on");
                        break;
                    }
                }
            }
        }
        check("the tour can always go on: in " + walkedAt + ", with automatic building off and on, at every card (" + walked + ", " + ringed + " ringed) every control lies wholly in the window under"
                        + " its own middle, nothing runs past the window or is cut short, a ring's opening has its middle off the card, and a press"
                        + " by coordinates in that middle, or on the main button where there is no ring, moves the tour on",
                faults.isEmpty() && walked == walkedAt.size() * 2 * FirstHour.cards(g).size() && ringed > 0,
                faults.size() + " faults: " + faults.subList(0, Math.min(6, faults.size())));
    }

    /**
     * The window's least (REV-TOUR2 delta 11, 12): LeastWindow.least over SCREENS and ROUNDED, the scene LEAST with the frame
     * round it where a screen's work area holds it, else nearly all that area, never past it in logical px or in the physical px
     * Stage sends; LeastWindow following its stage onto another screen and scale, a clamped window with a frame grown once, and
     * a room read mid-change read a bounded number of times (FirstHourBench.leastFollows); and the game's window, asked for a
     * smaller scene, held at LEAST, measured on the scene, which is what the player sees.
     */
    static void leastWindow(FirstHourBench b) throws Exception {
        List<double[]> rooms = new ArrayList<>();
        for (double[] sc : SCREENS) rooms.add(new double[] {sc[0], sc[1] - TASKBAR * sc[2], sc[2], sc[0] / sc[2], sc[1] / sc[2] - TASKBAR, sc[2]});
        rooms.addAll(List.of(ROUNDED));
        rooms.add(MIXED);
        List<String> table = new ArrayList<>(), wrong = new ArrayList<>();
        boolean clamped = false;
        for (double[] rm : rooms) {
            double[] l = LeastWindow.least(new LeastWindow.Room(new javafx.geometry.Rectangle2D(0, 0, rm[3], rm[4]), rm[2], rm[2], rm[5], rm[5], FRAME[0], FRAME[1]));
            double pw = Math.ceil(Math.ceil(l[0]) * rm[5]), ph = Math.ceil(Math.ceil(l[1]) * rm[5]);
            clamped |= rm[3] < LEAST[0] + FRAME[0] || rm[4] < LEAST[1] + FRAME[1];
            String at = (int) rm[0] + " x " + (int) rm[1] + " px at " + Math.round(rm[2] * 100) + "% as " + fmt(rm[3]) + " x " + fmt(rm[4]) + (rm[5] == rm[2] ? "" : ", the window at " + Math.round(rm[5] * 100) + "%");
            table.add(at + ": " + fmt(l[0]) + " x " + fmt(l[1]) + " (" + (int) pw + " x " + (int) ph + " px)");
            boolean fits = l[0] <= rm[3] + 1e-9 && l[1] <= rm[4] + 1e-9 && pw <= rm[0] && ph <= rm[1];
            boolean right = l[0] >= Math.min(LEAST[0] + FRAME[0], rm[0] / rm[5] - 2) - 1e-9 && l[0] <= LEAST[0] + FRAME[0] + 1e-9
                    && l[1] >= Math.min(LEAST[1] + FRAME[1], rm[1] / rm[5] - 2) - 1e-9 && l[1] <= LEAST[1] + FRAME[1] + 1e-9;
            if (!fits || !right) wrong.add(at + (fits ? "" : ", past the work area") + (right ? "" : ", not the least the work area holds"));
        }
        check("fixture: one of the screens leaves less than the least and its frame (1920 x 1080 at 200%, under its taskbar)", clamped);
        check("fixture: the work area of 820 px at 150%, given as 547, or as its fraction rounded up, is " + (int) Math.ceil(547 * 1.5) + " px again, a px past it",
                Math.ceil(ROUNDED[0][4] * ROUNDED[0][2]) > ROUNDED[0][1] && Math.ceil(Math.ceil(ROUNDED[1][4]) * ROUNDED[1][2]) > ROUNDED[1][1]);
        check("fixture: on " + (int) MIXED[0] + " x " + (int) (MIXED[1] + TASKBAR) + " at 100%, a window still at 200% asking the scene and its frame asks for "
                + (int) ((LEAST[0] + FRAME[0]) * MIXED[5]) + " x " + (int) ((LEAST[1] + FRAME[1]) * MIXED[5]) + " px, past the work area",
                (LEAST[0] + FRAME[0]) * MIXED[5] > MIXED[0] && (LEAST[1] + FRAME[1]) * MIXED[5] > MIXED[1]);
        check("the window's least on each screen, its taskbar left out and a window's frame round the scene: the scene " + (int) LEAST[0] + " x " + (int) LEAST[1]
                + " and the frame where the work area holds them, else within 2 px of that area, never past it in logical px or in the physical px Stage sends: " + table, wrong.isEmpty(), wrong.toString());

        List<javafx.geometry.Rectangle2D> pair = List.of(new javafx.geometry.Rectangle2D(0, 0, 1920, 1080), new javafx.geometry.Rectangle2D(1920, 0, 1366, 768));
        int[] on = {LeastWindow.holding(pair, 2000, 100, 1000, 600), LeastWindow.holding(pair, 1000, 100, 1000, 600), LeastWindow.holding(pair, 1500, 100, 1000, 600), LeastWindow.holding(pair, -5000, 0, 1000, 600)};
        check("the screen a 1000 px window is on, of a 1920 x 1080 screen and a 1366 x 768 one at its right, is the one holding the most of it: wholly on the second, the second;"
                + " across both, more on the first, the first, and more on the second, the second; on neither, none (the primary's room)", java.util.Arrays.equals(on, new int[] {1, 0, 1, -1}), java.util.Arrays.toString(on));

        double[][] visuals = {{1920, 1080 - TASKBAR, 1}, {1280, 720 - TASKBAR, 1}, {1920, 1080 - TASKBAR, 2}};
        double[][] r = FirstHourBench.leastFollows(visuals, FRAME);
        int[] in = {0, 1, 0, 1, 2, 2, 1, 0, 2};
        java.util.function.IntFunction<Boolean> least = i -> Math.abs(r[i][0] - Math.min(LEAST[0] + FRAME[0], visuals[in[i]][0])) < 1e-9 && Math.abs(r[i][1] - Math.min(LEAST[1] + FRAME[1], visuals[in[i]][1])) < 1e-9;
        java.util.function.IntFunction<Boolean> agreed = i -> r[i][5] == r[i][0] && r[i][6] == r[i][1];
        String readings = java.util.Arrays.deepToString(r);
        String full = (int) (LEAST[0] + FRAME[0]) + " x " + (int) (LEAST[1] + FRAME[1]);
        check("a stage LeastWindow keeps, its scale set to 100% and a frame of " + (int) FRAME[0] + " x " + (int) FRAME[1] + " round its scene, shown on 1920 x 1080: its least is the scene "
                + (int) LEAST[0] + " x " + (int) LEAST[1] + " and the frame, " + full, least.apply(0) && r[0][3] == 1, readings);
        check("...moved onto a 1280 x 720 screen, its least follows, " + (int) visuals[1][0] + " x " + (int) visuals[1][1] + " under the taskbar, and the window shrunk to it, its scene with it (fixture)",
                least.apply(1) && agreed.apply(1) && least.apply(3) && agreed.apply(3) && least.apply(6) && agreed.apply(6), readings);
        check("...moved back onto 1920 x 1080, the window grows once, to " + full + ": the frame is not read from a stage grown before its scene (REV-TOUR2 delta 12)", least.apply(2), readings);
        check("...shrunk again and rescaled to 200% onto 3840 x 2160, from the 100% set at the start, it follows: " + full, least.apply(4) && r[4][3] == 2, readings);
        check("...and rescaled to 100% there, the least the same in logical px, it is sent again (JavaFX sends a least only as it changes, in the scale of that moment)",
                least.apply(5) && r[5][3] == 1 && r[5][2] > r[4][2], readings);
        check("...shrunk again and moved back with its room read mid-change, the frame the stage less its scene: the room is read twice at most and the least stops short of"
                + " the screen's edge, not raised a frame at a time up to it", r[7][4] <= 2 && r[7][0] < visuals[0][0], readings);
        double pw = visuals[0][0] * visuals[0][2], ph = visuals[0][1] * visuals[0][2];
        check("...back at 200% on 3840 x 2160 and moved onto 1920 x 1080, its scale left at 200% as Windows leaves it until most of the window is there: its least is what"
                + " that screen's " + (int) pw + " x " + (int) ph + " px hold at 200%, never past them (REV-TOUR2 delta 13)",
                least.apply(8) && r[8][3] == 2 && r[9][3] == 2 && Math.ceil(Math.ceil(r[9][0]) * 2) <= pw && Math.ceil(Math.ceil(r[9][1]) * 2) <= ph
                        && r[9][0] > pw / 2 - 2 && r[9][1] > ph / 2 - 2, readings);

        double[] room = b.leastRoom();
        check("fixture: the screen the game's window is on holds the least and the window's frame (" + java.util.Arrays.toString(room) + ")", room[0] >= LEAST[0] + room[2] && room[1] >= LEAST[1] + room[3]);
        quietly(() -> { b.resize(LEAST[0] - 160, LEAST[1] - 90); return null; });
        double[] got = b.windowSize();
        check("the game's window goes no smaller than its least: asked for a scene of " + (int) (LEAST[0] - 160) + " x " + (int) (LEAST[1] - 90) + ", the scene, what the player sees, is "
                + (int) LEAST[0] + " x " + (int) LEAST[1], Math.abs(got[0] - LEAST[0]) < .5 && Math.abs(got[1] - LEAST[1]) < .5, java.util.Arrays.toString(got));
    }

    /** A length as it reads: whole where it is whole, else to two places. */
    static String fmt(double v) {
        return Math.abs(v - Math.rint(v)) < 1e-9 ? String.valueOf((long) Math.rint(v)) : String.format("%.2f", v);
    }

    /** The middle of a ring's opening a card never covers where a place leaves it free: FirstHourBench.pressRoom() square round its centre, or the opening where smaller. */
    static double[] middleOf(double[] ring) {
        double side = FirstHourBench.pressRoom(), line = FirstHourBench.ringWidth(), w = Math.min(side, ring[2] - line), h = Math.min(side, ring[3] - line);
        return new double[] {ring[0] + (ring[2] - w) / 2, ring[1] + (ring[3] - h) / 2, w, h};
    }

    /** Whether a card's box covers any of the middle of a ring's opening (FirstHourBench.pressRoom() square, or the opening where smaller). */
    static boolean coversMiddle(double[] card, double[] ring) {
        if (card == null) return false;
        double[] m = middleOf(ring);
        return card[0] < m[0] + m[2] && card[0] + card[2] > m[0] && card[1] < m[1] + m[3] && card[1] + card[3] > m[1];
    }

    /**
     * Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in
     * the log) and moves on; "I'll build it myself" and Right move on and leave it off; the switch itself turns it either way and the card
     * says so; a city that already has it on is told so, with Next alone; and nothing else of the city changes.
     */
    static void theSwitch() throws Exception {
        // One window, the tour replayed from the menu for each way of meeting the card (TOUR2 review 3: four windows were one).
        Game g = game("switch");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());

        // I'll build it myself (Right, and Enter as Turn it on, held down, are section 8's).
        List<String> mine = decisions(g);
        toTheSwitch(b);
        FirstHourBench.Stand st = b.stand();
        check("the automatic building card, the switch off: it says so, recommends it, and offers " + FirstHour.TURN_ON + " and " + FirstHour.MYSELF,
                FirstHour.AUTO_OFF.equals(st.words()) && st.body().contains(FirstHour.RECOMMENDED) && (FirstHour.AUTO_SWITCH + ": off").equals(b.tourSwitchWords())
                        && st.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.MYSELF, FirstHour.TURN_ON)), st.words() + " / " + b.tourSwitchWords() + " / " + st.buttons());
        quietly(() -> { b.tourPress(FirstHour.MYSELF); return null; });
        check(FirstHour.MYSELF + " at the automatic building card moves on to the borrow card and leaves the switch off, no decision made",
                b.tourIndex() == 3 && !g.getAutoBuilder().isOn() && decisions(g).equals(mine), "card " + b.tourIndex() + ", on " + g.getAutoBuilder().isOn());
        quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });

        // The switch itself, both ways.
        List<String> was = decisions(g);
        toTheSwitch(b);
        // A right-click is no press: in the ring and on the switch, automatic building stays off and the card where it is (REV-TOUR2 3).
        FirstHourBench.Stand atSwitch = b.stand();
        double[] mid = atSwitch.ring() == null ? new double[] {0, 0} : new double[] {atSwitch.ring()[0] + atSwitch.ring()[2] / 2, atSwitch.ring()[1] + atSwitch.ring()[3] / 2};
        quietly(() -> { b.pressAt(mid[0], mid[1], javafx.scene.input.MouseButton.SECONDARY); return null; });
        boolean rightOnSwitch = b.tourSwitch(javafx.scene.input.MouseButton.SECONDARY);
        check("a right-click in the ring and on the card's switch is no press: automatic building stays off, no decision made, the same card up",
                atSwitch.ring() != null && rightOnSwitch && !g.getAutoBuilder().isOn() && decisions(g).equals(was) && b.tourIndex() == 2,
                "on " + g.getAutoBuilder().isOn() + ", card " + b.tourIndex() + ", decisions " + decisions(g).size() + " (were " + was.size() + ")");
        boolean hit = b.tourSwitch();
        FirstHourBench.Stand on = b.stand();
        check("the card's switch pressed turns automatic building on, a decision in the log, and the card says it is on, with Next alone",
                hit && g.getAutoBuilder().isOn() && decisions(g).size() == was.size() + 1 && FirstHour.AUTO_ON.equals(on.words()) && (FirstHour.AUTO_SWITCH + ": on").equals(b.tourSwitchWords())
                        && on.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.NEXT)) && b.tourIndex() == 2 && on.faults().isEmpty() && on.same(),
                "on " + g.getAutoBuilder().isOn() + ", " + on.words() + ", " + on.buttons() + ", " + on.faults());
        b.tourSwitch();
        FirstHourBench.Stand off = b.stand();
        check("...and pressed again turns it off, a second decision, the card as it was",
                !g.getAutoBuilder().isOn() && decisions(g).size() == was.size() + 2 && FirstHour.AUTO_OFF.equals(off.words())
                        && off.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.MYSELF, FirstHour.TURN_ON)) && b.tourIndex() == 2 && off.same(),
                "on " + g.getAutoBuilder().isOn() + ", " + off.words() + ", " + off.buttons());
        // A double-click on it is section 8's (the input fence holds its second click).

        // Turn it on, the switch off again on the same card.
        Books before = books(g);
        List<String> decided = decisions(g);
        quietly(() -> { b.tourPress(FirstHour.TURN_ON); return null; });
        List<String> now = decisions(g);
        check(FirstHour.TURN_ON + " turns automatic building on, through AutoBuilder.setOn: one decision in the log, automatic building's, and the borrow card is up",
                g.getAutoBuilder().isOn() && now.size() == decided.size() + 1 && now.subList(0, decided.size()).equals(decided) && now.getLast().contains(DecisionLog.CONSTRUCTION)
                        && now.getLast().contains("Automatic building on") && b.tourIndex() == 3, now.toString());
        check("...and nothing else of the city changes: the same month, money and buildings", books(g).equals(before), books(g) + " against " + before);
        quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
        check("...and it stays on once the tour is skipped", !b.tourUp() && g.getAutoBuilder().isOn());

        // Already on.
        List<String> had = decisions(g);
        toTheSwitch(b);
        FirstHourBench.Stand al = b.stand();
        check("a city with automatic building on already is told so: " + FirstHour.AUTO_ON + ", with Next alone",
                FirstHour.AUTO_ON.equals(al.words()) && al.buttons().equals(List.of(FirstHour.SKIP_TOUR, FirstHour.NEXT)), al.words() + " / " + al.buttons());
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        check("...and its Enter moves on and leaves it on, no decision made", g.getAutoBuilder().isOn() && b.tourIndex() == 3 && decisions(g).equals(had));
        b.close();
    }

    /** The tour from the menu, on to automatic building's card. */
    static void toTheSwitch(FirstHourBench b) throws Exception {
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        check("fixture: the automatic building card is up", b.tourIndex() == 2 && FirstHour.AUTO_CARD.equals(b.stand().stop()), "card " + b.tourIndex());
    }

    /* ----- 6 ----- */

    static void leavesNothing() throws Exception {
        out.println("--- 6. skipping leaves the city untouched and the clock as it was; the last card starts it ---");
        for (boolean finish : List.of(true, false)) leaves(finish);
        startedOverPages();
        theClock();
        theMenu();
    }

    /**
     * The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. The clock is
     * set to its slowest step first, so the clock the last button starts lands no month while the check reads the city.
     */
    static void leaves(boolean finish) throws Exception {
        String how = finish ? "finished" : "skipped at a middle card";
        Game g = game("untouched");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        quietly(() -> { b.clock(false, 0); return null; });
        Books before = books(g);
        com.google.gson.JsonElement saved = SaveFileCheck.handSave(g);
        String screen = b.screen();
        Set<FirstHour.Step> seen = b.seen();
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        int n = b.tourCount(), middle = n / 2;
        check(how + ": the tour is up on its first card and the clock stands", b.tourUp() && b.tourIndex() == 0 && !b.running());
        for (int i = 0; i < (finish ? n - 1 : middle); i++) {
            String button = i == 2 ? FirstHour.MYSELF : FirstHour.NEXT;
            quietly(() -> { b.tourPress(button); return null; });
        }
        if (finish) {
            String last = FirstHour.lastButton(g);
            check(how + ": the last card (" + (b.tourIndex() + 1) + " of " + n + ") has " + last, b.tourIndex() == n - 1 && b.stand().buttons().contains(last), b.stand().buttons().toString());
            quietly(() -> { b.tourPress(last); return null; });
            check(how + ": " + last + " starts the clock, at the step it had", !b.tourUp() && b.running() && b.speed() == 0, "running " + b.running() + ", speed " + b.speed());
            quietly(() -> { b.clock(false, 0); return null; });
        } else {
            check(how + ": the card is the middle one (" + (b.tourIndex() + 1) + " of " + n + "), " + b.stand().stop(), b.tourIndex() == middle);
            quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
            check(how + ": the clock is as it was: paused", !b.running());
        }
        check(how + ": nothing is up, in one press, and the screen on show is the one that was: the map", !b.tourUp() && b.screen().equals(screen), "up " + b.tourUp() + ", " + b.screen());
        check(how + ": the same month, money and buildings as before it started", books(g).equals(before), books(g) + " against " + before);
        sameSave(how + ": the city saves to the same file it did before the tour", saved, g);
        check(how + ": the first hour's seen steps are as they were (the advice box has what it had in hand)", b.seen().equals(seen), b.seen() + " against " + seen);
        b.close();
    }

    /**
     * The tour begun over a page the player chose (REV-TOUR2 1, 8): over Build > Education its cards open Build on its Overview, where
     * their controls are, and ring them, and Skip tour puts Build back on Education; over Finances > Borrow and over Policy > Taxes, left
     * after the rules card (which opened Policy at its hub, and the borrow card Finances at its), the page comes back on the player's area.
     */
    static void startedOverPages() throws Exception {
        Game g = game("untouched-page");
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        foundAndStart(b, Founding.defaults());
        quietly(() -> { b.openBuild(BuildAdvice.EDUCATION); return null; });
        String screen = b.screen();
        check("fixture: Build is on show on " + BuildAdvice.EDUCATION + ", the category the rail keeps", screen.equals(FirstHourBench.buildScreen()) && BuildAdvice.EDUCATION.equals(b.buildCategory()),
                screen + " / " + b.buildCategory());
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        FirstHourBench.Stand one = b.stand();
        check("started over Build > " + BuildAdvice.EDUCATION + ": the build card opens Build on its Overview, its control ringed and whole",
                b.tourIndex() == 0 && BuildAdvice.OVERVIEW.equals(b.buildCategory()) && one.ring() != null && one.same() && one.whole(),
                "category " + b.buildCategory() + ", control " + one.control() + ", ring " + java.util.Arrays.toString(one.ring()));
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand three = b.stand();
        check("...and automatic building's card stands on its own control there, ringed and whole", b.tourIndex() == 2 && three.ring() != null && three.same() && three.whole(),
                "card " + b.tourIndex() + ", control " + three.control() + ", ring " + java.util.Arrays.toString(three.ring()));
        quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
        check("...and Skip tour puts back Build on " + BuildAdvice.EDUCATION, !b.tourUp() && b.screen().equals(screen) && BuildAdvice.EDUCATION.equals(b.buildCategory()),
                b.screen() + " / " + b.buildCategory());
        for (String key : List.of("finances", "policy")) {
            boolean finances = key.equals("finances");
            String area = finances ? "Borrow" : "Taxes";
            quietly(() -> { if (finances) b.openFinances(area); else b.openPolicy(area); return null; });
            String over = b.screen();
            check("fixture: " + key + " is on show on " + area, area.equals(finances ? b.financeArea() : b.policyArea()), over);
            b.menu();
            quietly(() -> { b.press(FirstHour.MENU); return null; });
            for (int i = 0; i < 5; i++) {
                String button = i == 2 ? FirstHour.MYSELF : FirstHour.NEXT;
                quietly(() -> { b.tourPress(button); return null; });
            }
            check("fixture: started over " + key + " > " + area + ", the tour is past the rules card (card " + (b.tourIndex() + 1) + ")", b.tourIndex() == 5);
            quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
            String now = finances ? b.financeArea() : b.policyArea();
            check("...and left there, " + key + " is back on " + area + ", not its hub", !b.tourUp() && b.screen().equals(over) && area.equals(now), b.screen() + " / " + now);
        }
        b.close();
    }

    /** The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. */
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
            for (int i = 0; i < (finish ? n - 1 : 3); i++) {
                String button = i == 2 ? FirstHour.MYSELF : FirstHour.NEXT;
                quietly(() -> { b.tourPress(button); return null; });
            }
            check("(" + was + "): the clock still stands at card " + (b.tourIndex() + 1) + " of " + n, !b.running());
            if (finish) {
                FirstHourBench.Stand st = b.stand();
                check("(" + was + "): the last card's button is " + FirstHour.START + " at the founding month, its keys Space and the arrows",
                        st.buttons().contains(FirstHour.START) && st.body().containsAll(List.of("Space", "←", "→")), st.buttons() + " / " + st.body());
            }
            quietly(() -> { b.tourPress(finish ? FirstHour.START : FirstHour.SKIP_TOUR); return null; });
            boolean after = finish || running;
            check("(" + was + "): after the tour the clock is " + (after ? "running at the same speed" : "paused") + ", at month " + g.getMonth(),
                    !b.tourUp() && b.running() == after && b.speed() == speed && g.getMonth() == Game.FOUNDING_MONTH, "running " + b.running() + ", speed " + b.speed() + ", month " + g.getMonth());
            b.close();
        }
        // A city in its second year that has borrowed until its rating is off AAA, opened in the window as a load opens it: the borrow card
        // marks its own letter, the last card says its own year, and its button runs it, by its other name (REV-TOUR2 12).
        Game g = founded("clock-later", 14);
        for (int k = 1; k <= MOST_BORROWINGS && "AAA".equals(g.getCreditRating()); k++) borrowed(g, Math.pow(4, k));
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        quietly(() -> { b.openCity(); return null; });
        quietly(() -> { b.clock(false, 0); return null; });
        int month = g.getMonth();
        String rating = g.getCreditRating();
        check("fixture: the city is in its second year (" + CityCalendar.format(month) + ") and has borrowed until its rating is off AAA (" + rating + ")",
                CityCalendar.yearOf(month) > CityCalendar.yearOf(Game.FOUNDING_MONTH) && !"AAA".equals(rating));
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        for (int i = 0; i < 3; i++) {
            String button = i == 2 ? FirstHour.MYSELF : FirstHour.NEXT;
            quietly(() -> { b.tourPress(button); return null; });
        }
        List<String> letters = b.stand().body();
        int yours = letters.indexOf(FirstHour.YOURS);
        check("its borrow card marks the city's own letter, " + rating + ": the letter drawn over \"" + FirstHour.YOURS + "\"",
                b.tourIndex() == 3 && yours > 0 && letters.get(yours - 1).equals(rating), letters.toString());
        for (int i = 3; i < b.tourCount() - 1; i++) quietly(() -> { b.tourPress(FirstHour.NEXT); return null; });
        FirstHourBench.Stand st = b.stand();
        check("...and its last card's button is " + FirstHour.RUN + ", its title the city's own year, " + CityCalendar.yearOf(month),
                st.buttons().contains(FirstHour.RUN) && st.title() != null && st.title().contains(String.valueOf(CityCalendar.yearOf(month))), st.title() + " / " + st.buttons());
        quietly(() -> { b.tourPress(FirstHour.RUN); return null; });
        check("...and " + FirstHour.RUN + " starts its clock", !b.tourUp() && b.running(), "running " + b.running());
        b.close();
    }

    /** The main menu's Tutorial, a row of its column (TOUR2): a new player's first button, a row on the globe and in the pause box; it fits, and opens the tour. */
    static void theMenu() throws Exception {
        // A new player (TOUR2): an empty scratch folder, no city open.
        Game cold = game("menu-cold");
        FirstHourBench c = bench(cold, true, WINDOWS[0]);
        c.toMenu();
        List<String> column = c.menuColumn();
        check("an empty folder, no city open (a new player): the column opens on " + FirstHour.MENU_FIRST + ", then New city, no Continue: " + column,
                column.size() > 2 && column.subList(0, 2).equals(List.of(FirstHour.MENU_FIRST, "New city")) && !column.contains("Continue"), column.toString());
        check("...it is the filled one, with the focus, its words \"" + FirstHour.MENU_FIRST_UNDER + "\", taller than New city and at least " + (int) FirstHourBench.menuFaceBig() + " px",
                c.menuFilled(FirstHour.MENU_FIRST) && FirstHour.MENU_FIRST.equals(c.focusedButton()) && FirstHour.MENU_FIRST_UNDER.equals(c.menuUnder(FirstHour.MENU_FIRST))
                        && c.buttonHeight(FirstHour.MENU_FIRST) > c.buttonHeight("New city") + 1 && c.buttonHeight(FirstHour.MENU_FIRST) >= FirstHourBench.menuFaceBig() - .5,
                "focus " + c.focusedButton() + ", under " + c.menuUnder(FirstHour.MENU_FIRST) + ", heights " + c.buttonHeight(FirstHour.MENU_FIRST) + " / " + c.buttonHeight("New city"));
        check("...New city's words are \"" + FirstHour.MENU_OWN_UNDER + "\"; no other Tutorial anywhere, Send feedback at the foot",
                FirstHour.MENU_OWN_UNDER.equals(c.menuUnder("New city")) && c.buttonCount(FirstHour.MENU) == 0 && c.hasButton("Send feedback"), String.valueOf(c.menuUnder("New city")));
        // (REV-TOUR2 delta 2, 3) Its founding still offers the tour (section 4), so its words promise nothing of it: they say what comes.
        String ownWords = String.valueOf(c.menuUnder("New city")).toLowerCase();
        check("...they promise nothing of the tutorial, which a city founded through New city is still offered, and name what comes: the opening policies",
                !ownWords.contains("tutorial") && ownWords.contains("opening policies"), ownWords);
        check("...the steps it promises are the tour's cards", FirstHour.cardIds().equals(FirstHour.cards(cold).stream().map(FirstHour.Card::id).toList()),
                FirstHour.cardIds().toString());
        List<String> faults = c.faults();
        check("...and the start screen fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
        picture(c, "start-screen-new", WINDOWS[0]);
        // A save in the folder: the autosave of a city founded there, the window still with no city open.
        quietly(() -> { cold.newGame(Founding.defaults()); cold.saveGame(GameFiles.AUTOSAVE_SLOT); return null; });
        c.menu();
        column = c.menuColumn();
        check("an autosave in the folder, no city open: Continue, New city, Load a city, " + FirstHour.MENU + ", Continue the filled one with the focus: " + column,
                column.size() > 4 && column.subList(0, 4).equals(List.of("Continue", "New city", "Load a city", FirstHour.MENU)) && c.menuFilled("Continue") && "Continue".equals(c.focusedButton()),
                column + ", focus " + c.focusedButton());
        check("..." + FirstHour.MENU + "'s words are \"" + FirstHour.MENU_NEW_UNDER + "\", New city has none, and there is no new player's button",
                FirstHour.MENU_NEW_UNDER.equals(c.menuUnder(FirstHour.MENU)) && c.menuUnder("New city") == null && !c.hasButton(FirstHour.MENU_FIRST), c.menuUnder(FirstHour.MENU));
        picture(c, "start-screen-saves", WINDOWS[0]);
        check("a generated city stays under Load a city and has no Earth pin", c.until(WAIT_MS, () -> c.pinCount() == 0) && c.hasButton("Load a city"));
        // Two scratch saves of the same Earth founding. Only the latest gets a picture.
        Founding earth = Founding.defaults().onEarth(44.65, -63.6);
        quietly(() -> { cold.newGame(earth); cold.getCityMap(); cold.saveGame(10); c.saveForGlobe(); return null; });
        c.menu();
        check("one pin for the Earth city in both slots", c.until(WAIT_MS, () -> c.buttonCount(earth.getCityName()) == 1)
                && c.pinCount() == 1);
        GameFiles folder = cold.getGameFiles();
        int slot = GameFiles.AUTOSAVE_SLOT;
        var pictureFile = folder.nightFile(slot);
        check("a separate picture lands beside the autosave", c.until(WAIT_MS, () -> java.nio.file.Files.isRegularFile(pictureFile)));
        c.press(earth.getCityName());
        check("the pin opens Play and the older save without loading a city", c.until(WAIT_MS, () -> c.hasButton("Play"))
                && c.words().contains("Older saves") && c.screen().equals("showMainMenu") && !c.tourUp());
        check("the pin shows the latest save's night picture", c.until(WAIT_MS, c::nightShown));
        c.press("‹ Back to the globe");
        check("Back restores the globe", c.hasButton("Continue") && c.until(WAIT_MS, () -> c.pinCount() == 1));
        // The pin still has the old header. Delay the old picture past a same-month rewrite and a deletion.
        byte[] oldPhoto = java.nio.file.Files.readAllBytes(pictureFile);
        SaveHeader old = folder.readHeader(slot);
        // REV-GLB1-A. A picture must never occupy the writer's timed lock. Hold that very lock
        // while reading a token and publishing the preview. A second acquisition cannot succeed.
        java.nio.file.Files.delete(pictureFile);
        var writeLock = folder.savesDirectory().resolve("autosave.write.lock");
        try (var channel = java.nio.channels.FileChannel.open(writeLock, java.nio.file.StandardOpenOption.WRITE);
             var held = channel.lock()) {
            check("the pin checks its token independently of the writer's timed lock",
                    folder.currentPicture(slot, old.getSavePairToken()));
            folder.publishPicture(slot, old.getSavePairToken(), oldPhoto);
            check("the picture lands independently of the writer's timed lock",
                    java.nio.file.Files.isRegularFile(pictureFile)
                    && java.util.Arrays.equals(oldPhoto, java.nio.file.Files.readAllBytes(pictureFile)));
        }
        quietly(() -> { cold.saveForQuit(); return null; });
        SaveHeader newer = folder.readHeader(slot);
        folder.publishPicture(slot, old.getSavePairToken(), oldPhoto);
        check("a same-month overwrite rejects the waiting picture and invalidates the old pin",
                newer.getMonth() == old.getMonth() && !newer.getSavePairToken().equals(old.getSavePairToken())
                && !folder.currentPicture(slot, old.getSavePairToken()) && java.nio.file.Files.notExists(pictureFile));
        // A save that cannot be read, and no autosave: a player who has been here, with nothing to continue.
        java.nio.file.Files.delete(folder.saveFile(slot));
        folder.publishPicture(slot, newer.getSavePairToken(), oldPhoto);
        check("a deleted save cannot regain a preview", !folder.currentPicture(slot, newer.getSavePairToken())
                && java.nio.file.Files.notExists(pictureFile));
        java.nio.file.Files.writeString(cold.getGameFiles().saveFile(10), "not a city");
        c.menu();
        column = c.menuColumn();
        check("a save that cannot be read and no autosave: no new player's button, and no dead Continue on top: New city first, filled, with the focus, then Load a city and " + FirstHour.MENU + ": " + column,
                column.size() > 2 && column.subList(0, 3).equals(List.of("New city", "Load a city", FirstHour.MENU)) && !column.contains("Continue") && !column.contains(FirstHour.MENU_FIRST)
                        && c.menuFilled("New city") && "New city".equals(c.focusedButton()), column + ", focus " + c.focusedButton());
        // Pressed with no city open it opens the founding page (section 1 founds through it, into the tour); the menu again leaves that,
        // so the next founding opens its city as ever.
        c.press(FirstHour.MENU);
        check("...a press opens the founding page", c.screen().equals(FirstHourBench.foundingScreen()), c.screen());
        c.menu();
        quietly(() -> { c.found(Founding.defaults()); return null; });
        check("...and the menu again leaves it: the next founding opens its city with the tutorial's offer, not the tour", c.screen().equals(FirstHourBench.mapScreen()) && (!c.tourUp() || c.offerUp()), c.screen() + ", tour " + c.tourUp() + ", offer " + c.offerUp());
        c.close();
        // In a city: at the smaller of the two sizes, then at 1280 x 720; the larger only has more room (TOUR2: it paid for the folders).
        {
            double[] size = WINDOWS[0];
            String at = (int) size[0] + " x " + (int) size[1];
            Game g = game("menu");
            FirstHourBench b = bench(g, false, size);
            foundAndStart(b, Founding.defaults());
            b.menu();
            column = b.menuColumn();
            int row = column.indexOf(FirstHour.MENU);
            check(at + ": in a city " + FirstHour.MENU + " is a row of the pause box, under Settings, the word alone, and nowhere else: " + column,
                    row > 0 && column.get(row - 1).equals("Settings") && b.menuUnder(FirstHour.MENU) == null && b.buttonCount(FirstHour.MENU) == 1
                            && !b.hasButton("Send feedback") && !b.hasButton("Recordings"), column.toString());
            faults = b.faults();
            check(at + ": the menu with it fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
            {
                // GLB1-A: the film control takes the place of the two recording rows.
                quietly(() -> { b.resize(MENU_LEAST[0], MENU_LEAST[1]); return null; });
                b.until(10_000, () -> b.windowSize()[0] == MENU_LEAST[0] && b.windowSize()[1] == MENU_LEAST[1]);
                List<String> least = b.menuColumn();
                check("fixture: the pause box, Resume first, Quit to desktop last, and a film icon off the column",
                        least.equals(List.of("Resume", "Save", "Load", "Settings", FirstHour.MENU, "Main menu", "Quit to desktop"))
                                && b.film("Record this city", true), least.toString());
                check("the film starts recording and the stop square gives its size", g.isRecording() && b.film("Stop recording", false));
                check("the square stops recording and gives the film back", b.film("Stop recording", true)
                        && !g.isRecording() && b.film("Record this city", false));
                faults = b.faults();
                check("...and with the tutorial's row it fits: nothing past the window, cut short or over other words", faults.isEmpty(), faults.toString());
                picture(b, "city-menu", MENU_LEAST);
            }
            quietly(() -> { b.press(FirstHour.MENU); return null; });
            check(at + ": a press closes the menu and starts the tour at its first card, on Build's page", b.tourUp() && b.tourIndex() == 0 && b.screen().equals(FirstHourBench.buildScreen()),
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
        check("the console counts debt issues, excluding any overdraft (" + FirstHourBench.bookWords(fresh) + ")",
                fresh.getDebtManager().getDebt().isEmpty() && "Issues 0".equals(FirstHourBench.noDebts()) && FirstHourBench.bookWords(fresh).equals(FirstHourBench.noDebts() + " ›"));
        double before = fresh.getCash();
        fresh.setCashForTest(-50);
        check("a 50,000 overdraft counts as debt but adds no issues to the console",
                fresh.getDebtManager().getDebt().isEmpty() && fresh.cashShortfall() == 50
                && fresh.getCityDebt() == 50 && "Issues 0 ›".equals(FirstHourBench.bookWords(fresh)));
        fresh.setCashForTest(before);
        check("...and the console's OWED note is OWED_NOTE (" + FirstHourBench.owedNote(fresh) + ")", "Total debt".equals(FirstHourBench.owedNote(fresh)) && FirstHourBench.owedNote(fresh).equals(FirstHourBench.owedNote()));
        check("the rollover in SAME_STRUCTURE is Rollover.LIKE_FOR_LIKE in the log's words, the chip (capitalised) and the console's tail",
                Rollover.words(Rollover.Mode.SAME_STRUCTURE).equals(Rollover.LIKE_FOR_LIKE)
                && FirstHourBench.rolloverChips().get(Rollover.Mode.SAME_STRUCTURE.ordinal()).equalsIgnoreCase(Rollover.LIKE_FOR_LIKE)
                && fresh.getRolloverMode() == Rollover.Mode.SAME_STRUCTURE && FirstHourBench.rollsWords(fresh).equals(Rollover.LIKE_FOR_LIKE),
                FirstHourBench.rolloverChips() + " / " + FirstHourBench.rollsWords(fresh));
        check("the alert chip's four short names are the AlertRow constants, by kind (an amber of each cannot be caused on the bench: held through the chip's own rule)",
                FirstHourBench.shortName(Alerts.Kind.PRICES).equals(FirstHourBench.bankTrust()) && FirstHourBench.shortName(Alerts.Kind.BANK_MINIMUM).equals(FirstHourBench.bankCapital())
                && FirstHourBench.shortName(Alerts.Kind.BUSTS).equals(FirstHourBench.firmsBust()) && FirstHourBench.shortName(Alerts.Kind.DOLLAR_DEBT).equals(FirstHourBench.dollarDebt()),
                FirstHourBench.shortName(Alerts.Kind.PRICES) + ", " + FirstHourBench.shortName(Alerts.Kind.BANK_MINIMUM) + ", " + FirstHourBench.shortName(Alerts.Kind.BUSTS) + ", " + FirstHourBench.shortName(Alerts.Kind.DOLLAR_DEBT));
        check("forecast factor 13.9 means an increase of 1,290%, without a second multiplier",
                FirstHourBench.growthWords(13.9).equals(String.format("Population growth +%.1f%%", 1290.0)));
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
        check(at + ": ...the console's debt link is NO_DEBTS with no issues outstanding: " + FirstHourBench.bookWords(g), console.contains(FirstHourBench.bookWords(g)), console.toString());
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
                && FirstHourBench.bookWords(g).equals(FirstHourBench.debts() + g.getDebtManager().getDebt().size() + " ›"), console.toString());
        List<String> line = workLine(g);
        check(at + ": ...and the OUT OF WORK tile's line is its constant (" + line + ")", line.isEmpty() || showsAny(words, line), words.toString());
        labelsFit(at, b);

        // Its wealth past HOARDING_MIN (the model's own bound), a month by hand: the band's notice is raised and the alert opens.
        quietly(() -> { InboxCheck.setWealthYears(g, GovernmentView.HOARDING_MIN + 1); return null; });
        quietly(() -> { b.stepMonth(); return null; });
        check(at + ": fixture: its wealth reads past HOARDING_MIN, in the HOARDING band, a notice of it live", GovernmentView.of(g).band() == GovernmentView.Band.HOARDING
                && g.getInbox().live(Inbox.WEALTH_BAND_PREFIX + GovernmentView.Band.HOARDING.name()) != null, String.valueOf(GovernmentView.of(g).band()));
        words = b.windowWords();
        check(at + ": the alert chip names high net wealth", b.chipNames().contains("high net wealth") && words.stream().anyMatch(w -> w.contains("high net wealth")), b.chipNames().toString());
        String state = FirstHourBench.treasuryState(g);
        check(at + ": ...the strip's treasury block names the first alert about it (" + state + "), including its net wealth band", state.isEmpty() || words.contains("· " + state), words.toString());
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

    /** One city's save before and after the tour, apart from each write's metadata. */
    static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception {
        List<String> off = SaveFileCheck.jsonDiff(before.getAsJsonObject(), SaveFileCheck.handSave(after).getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp", "savePairToken"));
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

    /** Independent foundings' saves, apart from their identities and each write's metadata. */
    static void sameCity(String label, Game one, Game two) throws Exception {
        NewGameCheck.FoundingIdentity first = NewGameCheck.foundingIdentity(one), second = NewGameCheck.foundingIdentity(two);
        check(label + ": separate foundings have distinct valid city/history root identities and no inherited origin or ancestors",
                first.root() && second.root() && first.replaces(second)
                        && (first.session() != null || first.unwritten()) && (second.session() != null || second.unwritten()));
        String previousOne = NewGameCheck.writtenToken(one, SaveFileCheck.HAND_SLOT);
        String previousTwo = NewGameCheck.writtenToken(two, SaveFileCheck.HAND_SLOT);
        com.google.gson.JsonElement a = SaveFileCheck.handSave(one), b = SaveFileCheck.handSave(two);
        check(label + ": the first actual native save proves its own root identity and fresh matching city/history pair",
                NewGameCheck.nativeFoundingPair(one, SaveFileCheck.HAND_SLOT, first, previousOne, a.getAsJsonObject()));
        check(label + ": the second actual native save proves its own root identity and fresh matching city/history pair",
                NewGameCheck.nativeFoundingPair(two, SaveFileCheck.HAND_SLOT, second, previousTwo, b.getAsJsonObject())
                        && !a.getAsJsonObject().get("savePairToken").equals(b.getAsJsonObject().get("savePairToken")));
        List<String> off = SaveFileCheck.jsonDiff(a.getAsJsonObject(), b.getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp", "savePairToken", "cityId", "timelineId"));
        check(label + ", at month " + one.getMonth(), off.isEmpty() && one.getMonth() == two.getMonth(), off.toString());
    }

    static String firstOff(List<String> a, List<String> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) + " against " + b.get(i);
        return a.size() + " words against " + b.size();
    }

    /* ----- 8 ----- */

    /** What carries across a change of screen (REV-TOUR2 delta 3): a key held down, whose repeats come after the change, and a double-click, whose second click does. */
    enum Held {
        ENTER("a held Enter", KeyCode.ENTER), ESC("a held Esc", KeyCode.ESCAPE), RIGHT("a held Right", KeyCode.RIGHT), DOUBLE("a double-click", null);
        final String words;
        final KeyCode key;
        Held(String words, KeyCode key) { this.words = words; this.key = key; }
    }

    /** Every change of screen on the tutorial's path, in its order: the start screen's, the founding page's, the cards', the city menu's, and New city's. */
    enum Change {
        START("the start screen to the founding page"),
        FOUND("the tutorial's founding page to its first card"),
        CARD("a card to the next"),
        SWITCH("automatic building's card drawn again by its switch"),
        LAST("the last card to the city, its clock running"),
        SKIP("a card to the city, the tour skipped"),
        MENU("the city's menu to the first card"),
        NEW_CITY("New city's step 1 to step 2 of the founding"),
        POLICIES("step 2, Start and its dive, to the offer"),
        TAKE("the offer to the first card"),
        DECLINE("the offer to the city");
        final String words;
        Change(String words) { this.words = words; }
    }

    /**
     * The pairs of the table no player's hands carry across, and why: the key is the change's other way, or does nothing where it
     * would land. Every other pair of Change by Held, 27 of the 44, theFence() plays: 21 were red before the fence, the other 7 are
     * INERT (the notes, Review 3).
     */
    static final Map<String, String> NOT_A_PAIR = Map.ofEntries(
            Map.entry("START/ENTER", "Enter presses the start screen's button at its release, so nothing of it is down on the founding page"),
            Map.entry("START/RIGHT", "Right does nothing on the founding page"),
            Map.entry("FOUND/ESC", "Esc on the founding page is its way back"),
            Map.entry("CARD/ESC", "Esc at a card is Skip tour: SKIP's"),
            Map.entry("SWITCH/ENTER", "Enter at the card is Turn it on and Next: CARD's"),
            Map.entry("SWITCH/ESC", "Esc at a card is Skip tour: SKIP's"),
            Map.entry("SWITCH/RIGHT", "Right at a card is Next: CARD's"),
            Map.entry("LAST/ESC", "Esc at the last card is Skip tour: SKIP's"),
            Map.entry("SKIP/ENTER", "Enter at a card is its main button: CARD's and LAST's"),
            Map.entry("SKIP/RIGHT", "Right at a card is Next: CARD's and LAST's"),
            Map.entry("MENU/ESC", "Esc on the menu closes it"),
            Map.entry("NEW_CITY/ESC", "Esc on the founding page is its way back"),
            Map.entry("NEW_CITY/RIGHT", "Right does nothing on step 2"),
            Map.entry("POLICIES/ESC", "Esc on step 2 is its way back"),
            Map.entry("POLICIES/RIGHT", "Right does nothing on the offer"),
            Map.entry("TAKE/ESC", "Esc on the offer is " + FirstHour.SKIP + ": DECLINE's"),
            Map.entry("DECLINE/ENTER", "Enter on the offer is " + FirstHour.TAKE + ": TAKE's"));

    /**
     * The pairs played whose second half lands, at 1536 x 864, on nothing that takes it, so they are not red without the fence: where
     * the second click lands. Each is played all the same, and the fence must hold it back, as for every pair.
     */
    static final Map<String, String> INERT = Map.of(
            "FOUND/DOUBLE", "the tour's shade", "CARD/DOUBLE", "the tour's shade", "TAKE/DOUBLE", "the tour's shade",
            "POLICIES/DOUBLE", "the offer's shade", "SKIP/DOUBLE", "the map", "DECLINE/DOUBLE", "the map",
            "NEW_CITY/DOUBLE", "step 2's panel or the globe");

    /** The pairs played, each once, in the order played. */
    static final Set<String> PLAYED = new java.util.LinkedHashSet<>();

    /**
     * The pair played with the fence let down before its second half, its walk ending there: the mutation that shows each pair red
     * before the fence. cbs.fence.down names the pairs ("CARD/ENTER,LAST/RIGHT"), or "all" for each in turn; null in the suite.
     */
    static String unfenced;

    /** Whether the pair played unfenced went red. */
    static boolean redUnfenced;

    /** Thrown once the unfenced pair is played: its walk goes no further. */
    static final class Unfenced extends RuntimeException {
        Unfenced() { super(null, null, false, false); }
    }

    /** A window walking part of the tutorial's path, its pairs in order. */
    interface Walk { void run() throws Exception; }

    static final List<Walk> WALKS = List.of(FirstHourCheck::clicksWalk, FirstHourCheck::keysWalk, FirstHourCheck::newCityWalk);

    /** Where a change's own control is in the scene, for its click: null where it is not on show. */
    interface Target { double[] at(FirstHourBench b) throws Exception; }

    /** What the window has once the change is made, and must: the founding page lit, the tour up on its card, step 2, the offer, the map. */
    interface Ready { boolean now(FirstHourBench b) throws Exception; }

    static Target button(String... words) {
        return b -> {
            for (String w : words) { double[] at = b.buttonAt(w); if (at != null) return at; }
            return null;
        };
    }

    /** The founding page's buttons: Start the city founds from the tutorial's one step and from New city's second; Next goes on from New city's first (GLB1-B). */
    static final String FOUND_IT = "Start the city", NEXT_IT = "Next";
    static final Target RING = b -> { double[] r = b.stand().ring(); return r == null ? null : new double[] {r[0] + r[2] / 2, r[1] + r[3] / 2}; };

    /** A ring's box (x, y, width, height, as stand().ring() gives it) at nine points: its middle, its four sides 1 px in, on the line, and its four corners 2 px in. */
    static double[][] ringPoints(double[] r) {
        double x = r[0], y = r[1], w = r[2], h = r[3];
        return new double[][] {{x + w / 2, y + h / 2}, {x + w / 2, y + 1}, {x + w / 2, y + h - 1}, {x + 1, y + h / 2}, {x + w - 1, y + h / 2},
                {x + 2, y + 2}, {x + w - 2, y + 2}, {x + 2, y + h - 2}, {x + w - 2, y + h - 2}};
    }
    static final Ready LIT = b -> b.enabled(FOUND_IT);
    static final Ready NEXT_LIT = b -> b.enabled(NEXT_IT);
    static final Ready TOUR_ON = b -> b.tourUp() && !b.offerUp();
    static final Ready STEP_TWO = b -> b.screen().equals(FirstHourBench.foundingScreen()) && b.foundingStep() == 2;
    static final Ready OFFER_ON = b -> b.tourUp() && b.offerUp();
    static final Ready AT_THE_MAP = b -> !b.tourUp() && b.screen().equals(FirstHourBench.mapScreen()) && !b.running();

    /**
     * The input fence (REV-TOUR2 delta 3): every change of screen on the tutorial's path against a held Enter, a held Esc, a held Right
     * and a double-click, on three windows that walk the path. A pair is the change made by the input's first half (the key's press,
     * where it is the change's own key; else the key pressed where it does nothing and held through a click on the change's button;
     * the first click), then its second half on what came: the key's repeats and release, or the second click, a count of two at the
     * same point, on what is there now. Nothing a stray press could change does (FirstHourBench.mark()). Where the change is the key's
     * own, it is the change it should be: Enter takes the offer to the first card on Build, Esc skips a card or the offer onto the map,
     * Enter at automatic building's card turns it on and Right leaves it off, no decision made (section 4's and 5's). With cbs.fence.down, each
     * pair named is played again with the fence let down before its second half, and goes red.
     */
    static void theFence() throws Exception {
        out.println("--- 8. the input fence: a key held or a double-click begun before a change of screen acts on nothing after it ---");
        Map<String, Integer> walkOf = new java.util.LinkedHashMap<>();
        for (int w = 0; w < WALKS.size(); w++) {
            WALKS.get(w).run();
            for (String key : PLAYED) walkOf.putIfAbsent(key, w);
        }
        // The table whole: each pair played once or said to be none, with why.
        List<String> missing = new ArrayList<>();
        for (Change ch : Change.values()) for (Held in : Held.values()) {
            String key = ch.name() + "/" + in.name();
            if (NOT_A_PAIR.containsKey(key)) out.println("    no pair: " + ch.words + ", " + in.words + ": " + NOT_A_PAIR.get(key));
            else if (!PLAYED.contains(key)) missing.add(key);
        }
        check("the table is whole: every change by every input is played or is no pair, with why (" + PLAYED.size() + " played, " + NOT_A_PAIR.size() + " none)",
                missing.isEmpty() && PLAYED.size() + NOT_A_PAIR.size() == Change.values().length * Held.values().length, missing.toString());
        String down = System.getProperty("cbs.fence.down");
        if (down == null) return;
        out.println("(cbs.fence.down) each pair again, the fence let down before its second half:");
        for (String key : walkOf.keySet()) {
            if (!down.equals("all") && !List.of(down.split(",")).contains(key)) continue;
            if (INERT.containsKey(key)) { out.println("    " + key + ": inert, its second click on " + INERT.get(key)); continue; }
            PLAYED.clear();
            unfenced = key;
            redUnfenced = false;
            try { WALKS.get(walkOf.get(key)).run(); } catch (Unfenced u) { }
            check(key + ": red with the fence let down", redUnfenced);
        }
        unfenced = null;
    }

    /** The tutorial from the start screen by double-clicks and Enter, the switch, and Right off the last card. */
    static void clicksWalk() throws Exception {
        Game g = game("fence-clicks");
        FirstHourBench b = bench(g, true, WINDOWS[0]);
        try {
            b.toMenu();
            pair(b, Change.START, Held.DOUBLE, button(FirstHour.MENU_FIRST), LIT);
            pair(b, Change.FOUND, Held.ENTER, null, TOUR_ON);
            quietly(() -> { b.tourPress(FirstHour.NEXT); b.tourPress(FirstHour.NEXT); return null; });
            pair(b, Change.SWITCH, Held.DOUBLE, FirstHourBench::switchAt, null);
            quietly(b::tourSwitch);
            // Enter at automatic building's card, the switch off, is its main button, Turn it on: on, and the borrow card up, the clock standing.
            pair(b, Change.CARD, Held.ENTER, null, x -> g.getAutoBuilder().isOn() && x.tourIndex() == 3 && !x.running());
            toLastCard(b, g);
            quietly(() -> { b.clock(false, 0); return null; });
            pair(b, Change.LAST, Held.RIGHT, null, null);
        } finally { b.close(); }
    }

    /**
     * Keys held through clicks: Esc through the start screen's button, Right through Found and the menu's Tutorial, Enter through it;
     * Esc off a card, a double-click on Skip tour and on Tutorial over Build's panel; Enter off the last card over Build with an order
     * pending.
     */
    static void keysWalk() throws Exception {
        Game h = game("fence-keys");
        FirstHourBench c = bench(h, true, WINDOWS[0]);
        try {
            c.toMenu();
            pair(c, Change.START, Held.ESC, button(FirstHour.MENU_FIRST), LIT);
            pair(c, Change.FOUND, Held.RIGHT, button(FOUND_IT), TOUR_ON);
            pair(c, Change.SKIP, Held.ESC, null, AT_THE_MAP);
            c.menu();
            pair(c, Change.MENU, Held.RIGHT, button(FirstHour.MENU), null);
            pair(c, Change.SKIP, Held.DOUBLE, button(FirstHour.SKIP_TOUR), null);
            c.menu();
            pair(c, Change.MENU, Held.ENTER, button(FirstHour.MENU), null);
            quietly(() -> { c.tourPress(FirstHour.SKIP_TOUR); return null; });
            quietly(() -> { c.openBuild(BuildAdvice.EDUCATION); return null; });
            String kind = c.firstKind();
            quietly(() -> { c.order(kind, 1); return null; });
            c.menu();
            pair(c, Change.MENU, Held.DOUBLE, button(FirstHour.MENU), null);
            // Right at automatic building's card moves on to the borrow card and leaves it off, no decision made.
            quietly(() -> { c.tourPress(FirstHour.NEXT); c.tourPress(FirstHour.NEXT); return null; });
            int had = h.getDecisions().size();
            pair(c, Change.CARD, Held.RIGHT, null, x -> x.tourIndex() == 3 && !h.getAutoBuilder().isOn() && h.getDecisions().size() == had);
            toLastCard(c, h);
            quietly(() -> { c.clock(false, 0); return null; });
            pair(c, Change.LAST, Held.ENTER, null, null);
        } finally { c.close(); }
    }

    /** Double-clicks on Start and Next, and on the last ring's Play; then New city, its two steps and the offer, by every input. */
    static void newCityWalk() throws Exception {
        Game k = game("fence-new-city");
        FirstHourBench d = bench(k, true, WINDOWS[0]);
        try {
            d.toMenu();
            quietly(() -> { d.press(FirstHour.MENU_FIRST); return null; });
            d.until(WAIT_MS, () -> LIT.now(d));
            pair(d, Change.FOUND, Held.DOUBLE, button(FOUND_IT), TOUR_ON);
            pair(d, Change.CARD, Held.DOUBLE, button(FirstHour.NEXT), null);
            toLastCard(d, k);
            quietly(() -> { d.clock(false, 0); d.mapKey(); return null; });
            d.until(GOAL_BACK_MS, () -> FirstHour.PLAY_CONTROL.equals(d.stand().control()));
            pair(d, Change.LAST, Held.DOUBLE, RING, null);
            toFounding(d);
            pair(d, Change.NEW_CITY, Held.ENTER, null, STEP_TWO);
            pair(d, Change.POLICIES, Held.ENTER, null, OFFER_ON);
            pair(d, Change.TAKE, Held.ENTER, null, x -> TOUR_ON.now(x) && x.tourIndex() == 0 && x.screen().equals(FirstHourBench.buildScreen()) && !x.running());
            quietly(() -> { d.tourPress(FirstHour.SKIP_TOUR); d.found(Founding.defaults()); return null; });
            pair(d, Change.DECLINE, Held.ESC, null, AT_THE_MAP);
            toFounding(d);
            quietly(() -> { d.press(NEXT_IT); return null; });
            pair(d, Change.POLICIES, Held.DOUBLE, button(FOUND_IT), OFFER_ON);
            pair(d, Change.TAKE, Held.DOUBLE, button(FirstHour.TAKE), null);
            toOffer(d, true);
            pair(d, Change.TAKE, Held.RIGHT, button(FirstHour.TAKE), null);
            toOffer(d, true);
            pair(d, Change.DECLINE, Held.RIGHT, button(FirstHour.SKIP), null);
            toOffer(d, false);
            pair(d, Change.DECLINE, Held.DOUBLE, button(FirstHour.SKIP), null);
            toFounding(d);
            pair(d, Change.NEW_CITY, Held.DOUBLE, button(NEXT_IT), STEP_TWO);
        } finally { d.close(); }
    }

    /**
     * One pair: the change made by the input's first half, then its second half on what came; the window as the change left it. Where a
     * key is held through the change's click it changes nothing before it (a fixture, in the detail where it fails). The pair played
     * unfenced (cbs.fence.down) has the fence let down before its second half, says whether it went red, and ends its walk; the others
     * of its walk are played quietly.
     */
    static void pair(FirstHourBench b, Change change, Held in, Target target, Ready ready) throws Exception {
        String key = change.name() + "/" + in.name(), label = change.words + ", " + in.words;
        boolean down = key.equals(unfenced), quietPair = unfenced != null && !down;
        if (NOT_A_PAIR.containsKey(key) || !PLAYED.add(key)) { check(label + ": the table plays it once, and it is a pair", false); return; }
        String before = b.mark();
        double[] at = target == null ? null : target.at(b);
        if (target != null && at == null) { check(label + ": fixture: the change's control is on show", false, before); return; }
        if (in.key != null) quietly(() -> { b.keyDown(in.key); return null; });
        String quiet = target != null && in.key != null ? b.mark() : before;
        if (target != null) quietly(() -> b.clickAt(at[0], at[1], 1));
        if (ready != null) b.until(WAIT_MS, () -> ready.now(b));
        String after = b.mark(), lands = at == null ? null : b.landsOn(at[0], at[1]);
        boolean should = ready == null || ready.now(b);
        int held = b.heldBack();
        if (down) b.letFenceDown();
        if (in == Held.DOUBLE) quietly(() -> b.clickAt(at[0], at[1], 2));
        else quietly(() -> { b.keyRepeatsThenUp(in.key, HELD_PRESSES - 1); return null; });
        String now = b.mark();
        boolean made = !after.equals(before) && quiet.equals(before) && should, ok = made && now.equals(after);
        String detail = (quiet.equals(before) ? "" : "the key changed the page before the click: " + quiet + "; ") + (after.equals(before) ? "no change made; " : should ? "" : "not the change it should be; ")
                + "now " + now + ", against " + after + (lands == null ? "" : "; the second click on " + lands) + "; held back " + (b.heldBack() - held);
        if (down) {
            redUnfenced = made && !ok;
            out.println("    " + key + (redUnfenced ? " red" : " not red") + ": " + detail);
            throw new Unfenced();
        }
        // The fence held it: the window's own count of presses held back, so no control's guard of its own did.
        boolean fenced = b.heldBack() > held;
        if (!quietPair) check(label + ": " + (in == Held.DOUBLE ? "its second click" + (INERT.containsKey(key) ? ", on " + INERT.get(key) + "," : "") : "its repeats")
                + " held back by the fence, acting on nothing the change brought", ok && fenced, detail);
    }

    /** The tour walked on to its last card, past automatic building's by I'll build it myself where it is off. */
    static void toLastCard(FirstHourBench b, Game g) throws Exception {
        while (b.tourUp() && b.tourIndex() < b.tourCount() - 1) {
            int i = b.tourIndex();
            String button = i == 2 && !g.getAutoBuilder().isOn() ? FirstHour.MYSELF : FirstHour.NEXT;
            quietly(() -> { b.tourPress(button); return null; });
            if (b.tourIndex() == i) break;
        }
    }

    /* ----- 9 ----- */

    /** A place the founding search finds on the real Earth. */
    static final String PLACE = "Lon";

    /** A key held down: pressed, its repeats, then let go. */
    static void held(FirstHourBench b, KeyCode k) throws Exception {
        b.keyDown(k);
        b.keyRepeatsThenUp(k, HELD_PRESSES - 1);
    }

    /** The tutorial on its first card: through Found where the founding page is lit, else skipped and replayed from the menu. */
    static void toFirstCard(FirstHourBench b) throws Exception {
        if (LIT.now(b)) {
            quietly(() -> { b.press(FOUND_IT); return null; });
            b.until(WAIT_MS, () -> TOUR_ON.now(b));
        }
        if (TOUR_ON.now(b) && b.tourIndex() == 0) return;
        if (b.tourUp()) quietly(() -> { b.tourPress(b.offerUp() ? FirstHour.SKIP : FirstHour.SKIP_TOUR); return null; });
        b.menu();
        quietly(() -> { b.press(FirstHour.MENU); return null; });
        b.until(WAIT_MS, () -> TOUR_ON.now(b));
    }

    /** One window walked through each change no screen announces, and each button the window's account of the pointer could get wrong (REV-TOUR2 delta 4). */
    static void theFenceReads() throws Exception {
        out.println("--- 9. the fence reads the window: what a key or a click means, and what is down ---");
        Game g = game("fence-reads");
        FirstHourBench b = bench(g, true, WINDOWS[0]);
        try {
            // The founding search: Enter on a hit picks it and clears the search, after which Enter is Found's (finding 3).
            b.toMenu();
            quietly(() -> { b.press(FirstHour.MENU_FIRST); return null; });
            b.until(WAIT_MS, () -> LIT.now(b));
            int picks = b.placesPicked();
            String page = b.screen();
            b.searchFor(PLACE);
            b.keyDown(KeyCode.ENTER);
            b.until(WAIT_MS, b::readyToFound);
            check("fixture: Enter on the founding search for \"" + PLACE + "\" picks its first hit, and the site is measured, Found ready",
                    b.placesPicked() == picks + 1 && b.readyToFound() && b.screen().equals(page), "picked " + (b.placesPicked() - picks) + ", ready " + b.readyToFound());
            int was = b.heldBack();
            b.keyRepeatsThenUp(KeyCode.ENTER, HELD_PRESSES - 1);
            check("Enter held on the founding search: its repeats, Enter now Found's, found no city: the founding page stands, the repeats held back by the fence",
                    b.screen().equals(page) && !b.tourUp() && b.heldBack() > was, b.screen() + ", tour " + b.tourUp() + ", held back " + (b.heldBack() - was));
            quietly(() -> { b.key(KeyCode.ENTER); return null; });
            b.until(WAIT_MS, () -> TOUR_ON.now(b));
            check("...and a fresh Enter founds it, into the first card", TOUR_ON.now(b) && b.tourIndex() == 0, "tour " + b.tourUp() + ", card " + b.tourIndex());

            // Another button pressed while one pressed before the change is still down (finding 5).
            toFirstCard(b);
            double[] ring = RING.at(b);
            if (ring == null) ring = new double[] {0, 0};
            b.pressOnly(ring[0], ring[1], javafx.scene.input.MouseButton.PRIMARY);
            check("fixture: a press in the first card's ring, its button held, moves on to the second card", b.tourIndex() == 1, "card " + b.tourIndex());
            was = b.heldBack();
            b.pressOnly(ring[0], ring[1], javafx.scene.input.MouseButton.SECONDARY, javafx.scene.input.MouseButton.PRIMARY);
            check("a press of the other button while the first, pressed before the card changed, is still down is held back",
                    b.heldBack() == was + 1 && b.tourIndex() == 1, "held back " + (b.heldBack() - was) + ", card " + b.tourIndex());
            b.moveTo(ring[0], ring[1]);

            // The last ring's layer goes in its own press: the release goes to it apart from the window (finding 1's and 2's).
            toLastCard(b, g);
            quietly(() -> { b.clock(false, 0); b.mapKey(); return null; });
            b.until(GOAL_BACK_MS, () -> FirstHour.PLAY_CONTROL.equals(b.stand().control()));
            double[] last = RING.at(b);
            if (last == null) last = new double[] {0, 0};
            // Every point of the ring's box lands in the tour's layer: its middle and its line on the layer, its corners on the shade's rounded edge (delta 7).
            double[] box = b.stand().ring();
            List<String> lands = new ArrayList<>();
            if (box != null) for (double[] p : ringPoints(box)) lands.add(b.landsOn(p[0], p[1]));
            check("every point of the last ring's box, its middle, its line and its corners, lands in the tour's layer: on the layer, or on its shade at the corners",
                    lands.size() == 9 && lands.stream().allMatch(l -> l != null && l.startsWith(FirstHourBench.tourLayerId())), lands.toString());
            // Only the ring's opening is the card's button: a click on its line or in its corners does nothing (delta 8).
            int lastCard = b.tourIndex();
            List<String> moved = new ArrayList<>();
            double[][] points = box == null ? new double[0][] : ringPoints(box);
            for (int i = 1; i < points.length; i++) {
                double[] p = points[i];
                b.clickAt(p[0], p[1], 1);
                if (!b.tourUp() || b.tourIndex() != lastCard || b.running() || b.pressHeld()) moved.add((int) (p[0] - box[0]) + "," + (int) (p[1] - box[1]));
            }
            check("a click on the last ring's line or in its corners, at the eight points off its middle, leaves the card and the clock as they were",
                    box != null && moved.isEmpty() && b.tourUp() && b.tourIndex() == lastCard, "moved at " + moved + ", card " + b.tourIndex() + " of " + lastCard);
            b.clickAt(last[0], last[1], 1);
            boolean held = b.pressHeld();
            quietly(() -> { b.clock(false, 0); return null; });
            String s0 = b.screen();
            quietly(() -> { b.key(KeyCode.DIGIT1); return null; });
            String s1 = b.screen();
            quietly(() -> { b.key(KeyCode.DIGIT2); return null; });
            String s2 = b.screen();
            check("fixture: a click in the last card's ring ends the tour, and the rail's 1 opens its first page", !b.tourUp() && !s1.equals(s0), s0 + " -> " + s1);
            check("the last ring's release, sent to its layer out of the window, lets the window's press go before the pointer moves: the clock draws the months",
                    !held, "press held " + held);
            check("after the last ring's layer went in its own press, no button counts as down: the next fresh key, 2, opens the rail's second page",
                    !s2.equals(s1), s1 + " -> " + s2);
            b.pressOnly(ring[0], ring[1], javafx.scene.input.MouseButton.PRIMARY);
            String s3a = b.screen();
            quietly(() -> { b.key(KeyCode.DIGIT3); return null; });
            String s3 = b.screen();
            b.moveTo(ring[0], ring[1]);
            quietly(() -> { b.key(KeyCode.DIGIT4); return null; });
            String s4 = b.screen();
            check("fixture: a press whose release the window never hears, its button held, then the rail's 3 opens its third page", s3a.equals(s2) && !s3.equals(s2), s2 + " -> " + s3);
            check("...and once the pointer moves with no button down, the next fresh key, 4, opens the rail's fourth page", !s4.equals(s3), s3 + " -> " + s4);

            // Esc held on a popup or a sheet the screen's name does not change for (finding 4), the hand let go first, so nothing is down.
            b.releaseAt(ring[0], ring[1], javafx.scene.input.MouseButton.PRIMARY);
            b.toGround();
            String ground = b.screen();
            String[] popups = {"the borrow ticket", "the console's card"};
            for (int i = 0; i < popups.length; i++) {
                int which = i;
                quietly(() -> { if (which == 0) b.openTicket(); else b.openConsoleCard("debt"); return null; });
                boolean open = which == 0 ? b.ticketShowing() : b.consoleCardShowing();
                check("fixture: " + popups[i] + " opens on the ground", open && b.screen().equals(ground), "open " + open + ", " + b.screen());
                was = b.heldBack();
                held(b, KeyCode.ESCAPE);
                boolean still = which == 0 ? b.ticketShowing() : b.consoleCardShowing();
                check("Esc held on " + popups[i] + ": it closes, and its repeats open no menu: the ground stands, the repeats held back",
                        !still && b.screen().equals(ground) && b.heldBack() > was, "open " + still + ", " + b.screen() + ", held back " + (b.heldBack() - was));
            }
            quietly(() -> { b.openBuild(BuildAdvice.EDUCATION); b.openWide(); return null; });
            String build = b.screen();
            check("fixture: Build opened wide", !b.inPanel() && b.screen().equals(build), b.screen());
            was = b.heldBack();
            held(b, KeyCode.ESCAPE);
            check("Esc held on the wide sheet: it folds into the panel, and its repeats step nothing up: Build stands in the panel, the repeats held back",
                    b.inPanel() && b.screen().equals(build) && b.heldBack() > was, "panel " + b.inPanel() + ", " + b.screen() + ", held back " + (b.heldBack() - was));
            theTwoRules(b, g);
        } finally { b.close(); }
    }

    /* ----- 10 ----- */

    /** The letter section 10 folds open and shut. */
    static final String LETTER = "A letter to fold";

    /** Section 10 on section 9's window, its city founded and its tour done (REV-TOUR2 delta 5: one fixture to a finding, each red on ce3ffed01). */
    static void theTwoRules(FirstHourBench b, Game g) throws Exception {
        out.println("--- 10. the fence's two rules: a held key acts once, a second click only where the first landed ---");
        // 2. Build's category and its overview are one screen in one form: the first Esc steps up, its repeats close nothing.
        quietly(() -> { b.openBuild(BuildAdvice.EDUCATION); return null; });
        String build = b.screen();
        check("fixture: Build opened on its Education category, in the panel", b.inPanel() && BuildAdvice.EDUCATION.equals(b.buildCategory()), b.buildCategory());
        int was = b.heldBack();
        held(b, KeyCode.ESCAPE);
        check("Esc held on Build's category: it steps up to Build's overview once, Build stands in the panel, the repeats held back",
                b.screen().equals(build) && b.inPanel() && !BuildAdvice.EDUCATION.equals(b.buildCategory()) && b.heldBack() > was,
                b.screen() + ", panel " + b.inPanel() + ", " + b.buildCategory() + ", held back " + (b.heldBack() - was));

        // 5. A popover takes the first Esc before the window's filters hear it (Window's dispatcher hands a key to its popups first).
        quietly(() -> { b.openPopover(); return null; });
        check("fixture: a popover opens over Build", b.popoverShowing());
        was = b.heldBack();
        held(b, KeyCode.ESCAPE);
        check("Esc held on a popover: it closes, and its repeats close nothing behind it: Build stands in the panel, the repeats held back",
                !b.popoverShowing() && b.screen().equals(build) && b.inPanel() && b.heldBack() > was,
                "popover " + b.popoverShowing() + ", " + b.screen() + ", panel " + b.inPanel() + ", held back " + (b.heldBack() - was));

        // 6. Three folds a double-click turns: the console's knob, the map key's head, a letter's head.
        b.toGround();
        double[] knob = b.knobAt();
        check("fixture: the console's knob on the ground, unfolded", knob != null && !b.consoleFolded(), knob == null ? "none" : b.landsOn(knob[0], knob[1]) + " in " + b.pickedAt(knob[0], knob[1]));
        if (knob != null) {
            String before = b.mark();
            was = b.heldBack();
            b.clickAt(knob[0], knob[1], 1);
            boolean folded = b.consoleFolded();
            b.clickAt(knob[0], knob[1], 2);
            check("a double-click on the console's knob folds it once: its second click unfolds nothing and lands on nothing under it, held back",
                    folded && b.consoleFolded() && b.mark().equals(before) && b.heldBack() == was + 1,
                    "folded " + folded + " then " + b.consoleFolded() + ", held back " + (b.heldBack() - was) + ", on " + b.landsOn(knob[0], knob[1]) + " in " + b.pickedAt(knob[0], knob[1]));
            double[] again = b.knobAt();
            if (b.consoleFolded() && again != null) b.clickAt(again[0], again[1], 1);
        }
        double[] key = b.legendHeadAt();
        check("fixture: the map's key out on the ground", key != null && b.legendShown(), key == null ? "none" : b.landsOn(key[0], key[1]) + " in " + b.pickedAt(key[0], key[1]));
        if (key != null) {
            String before = b.mark();
            was = b.heldBack();
            b.clickAt(key[0], key[1], 1);
            boolean folded = !b.legendShown();
            b.clickAt(key[0], key[1], 2);
            check("a double-click on the map key's head folds it once: its second click, on the map under it, held back",
                    folded && !b.legendShown() && b.mark().equals(before) && b.heldBack() == was + 1,
                    "folded " + folded + ", out " + b.legendShown() + ", held back " + (b.heldBack() - was) + ", on " + b.landsOn(key[0], key[1]) + " in " + b.pickedAt(key[0], key[1]));
        }
        Notice letter = new Notice("tour2-fence-letter", LETTER, List.of("A line to unfold."), g.getMonth());
        double[] head = b.letterAt(letter);
        check("fixture: a letter folded on the Letters tab", head != null && b.letterOpen().isEmpty());
        if (head != null) {
            was = b.heldBack();
            b.clickAt(head[0], head[1], 1);
            String open = b.letterOpen();
            b.clickAt(head[0], head[1], 2);
            check("a double-click on a letter's head unfolds it once: its second click, on the head drawn open, folds nothing, held back",
                    letter.getKey().equals(open) && letter.getKey().equals(b.letterOpen()) && b.heldBack() == was + 1,
                    "open " + open + " then " + b.letterOpen() + ", held back " + (b.heldBack() - was));
        }

        // 3. The land office's buy box: Enter goes down while a pick is priced, the quote lands, the repeats buy nothing.
        b.toGround();
        double owned = b.landOwned(), debt = b.cityDebt();
        was = b.heldBack();
        boolean pricing = b.pickLandEnterDown();
        check("fixture: a block of an offer picked on the land office's map, Enter down while it is priced", pricing);
        String office = b.screen();
        b.until(WAIT_MS, b::quoteReady);
        check("fixture: the price lands, the offer is read, and the buy box holds a quote Enter would act on", b.quoteReady());
        b.keyRepeatsThenUp(KeyCode.ENTER, HELD_PRESSES - 1);
        check("Enter held through the land office's pricing: its repeats, once the quote is in, buy nothing and borrow nothing, held back",
                b.landOwned() == owned && b.cityDebt() == debt && b.screen().equals(office) && b.heldBack() > was,
                "owned " + owned + " -> " + b.landOwned() + ", debt " + debt + " -> " + b.cityDebt() + ", " + office + " -> " + b.screen()
                        + ", held back " + (b.heldBack() - was));

        toFounding(b);
        // 8. The search typed a key at a time: every character a KEY_TYPED, as a keyboard sends it.
        b.listen();
        b.searchFor(PLACE);
        long typed = b.heard().stream().filter(h -> h.startsWith("KEY_TYPED")).count();
        check("the bench types the founding search a key at a time: the window hears " + PLACE.length() + " characters typed, and the search holds them",
                typed == PLACE.length() && PLACE.equals(b.searchWords()), typed + " typed, \"" + b.searchWords() + "\"");

        b.clearSearch();
        // 4. Random measures its spot; Enter down meanwhile; its repeats, once the spot qualifies, found nothing.
        String page = b.screen();
        was = b.heldBack();
        boolean measuring = b.enterWhileMeasuring();
        check("fixture: Random pressed, Enter down while it measures", measuring);
        b.until(WAIT_MS, b::readyToFound);
        check("fixture: the spot measured, Found ready", b.readyToFound());
        b.keyRepeatsThenUp(KeyCode.ENTER, HELD_PRESSES - 1);
        check("Enter held through Random's measuring: its repeats, once Found is ready, found no city: the founding page stands on step 1, held back",
                b.screen().equals(page) && b.foundingStep() == 1 && !b.tourUp() && b.heldBack() > was,
                b.screen() + " step " + b.foundingStep() + ", tour " + b.tourUp() + ", held back " + (b.heldBack() - was));

        // 8. Next's step goes in its own release: the scene hands the press to what the page hung from, so the click goes to the scene.
        double[] found = STEP_TWO.now(b) ? null : b.buttonAt(NEXT_IT);
        if (found != null) {
            b.listen();
            quietly(() -> { b.clickAt(found[0], found[1], 1); return null; });
            b.until(WAIT_MS, () -> STEP_TWO.now(b));
            List<String> heard = b.heard();
            check("the bench sends a click as the scene does: Next clicked, step 1 gone with its release, the press goes to what the page "
                    + "hung from, and the click to the scene", STEP_TWO.now(b) && heard.stream().filter(h -> h.startsWith("MOUSE_CLICKED")).toList()
                    .equals(List.of("MOUSE_CLICKED the scene")), b.screen() + ", " + heard);
        }

        // 1. and 8. "Fine-tune" on step 2 opens the dials beside it, and the link under the pointer then reads "Hide the dials" (the sector chips and
        // "+ more" of the old popup went with it, GLB1-B): a double-click's second click on it is held back and closes nothing.
        double[] fine = b.buttonAt("Fine-tune");
        check("fixture: step 2 is on show with its Fine-tune link", STEP_TWO.now(b) && fine != null, b.screen() + ", " + b.words());
        if (fine != null) {
            was = b.heldBack();
            b.clickAt(fine[0], fine[1], 1);
            check("fixture: Fine-tune clicked opens the dials, and its link reads Hide the dials", b.hasLink("Hide the dials"), String.valueOf(b.hasLink("Hide the dials")));
            b.clickAt(fine[0], fine[1], 2);
            check("a double-click on Fine-tune: its second click, on the link the first one made read Hide the dials, closes nothing, held back",
                    b.hasLink("Hide the dials") && b.heldBack() == was + 1, "dials open " + b.hasLink("Hide the dials") + ", held back " + (b.heldBack() - was));
        }

        // 7. Presses on the tour's shade, whose layer takes their releases before the shade could hear them.
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        b.until(WAIT_MS, () -> b.screen().equals(FirstHourBench.mapScreen()));   // Enter on step 2 is Start: the dive, then the city
        toFirstCard(b);
        double[] shade = b.shadeAt();
        check("fixture: the tour's first card, a point of its shade off the card and the ring", TOUR_ON.now(b) && shade != null);
        if (shade != null) {
            int card = b.tourIndex();
            for (int i = 0; i < HELD_PRESSES; i++) b.clickAt(shade[0], shade[1], 1);
            check("presses on the tour's shade leave no filter on it: the window keeps none on a node once the button is up", b.shadeReleaseFilters() == 0 && b.tourIndex() == card,
                    b.shadeReleaseFilters() + " release filters, card " + b.tourIndex());
        }

        // Delta 7: a release and a fresh press of the same button before the release's runLater; a node taken out and put back while pressed.
        boolean stillDown = b.heldThroughQuickRepress();
        check("a press, its release and a second press in one turn: the window still counts the second down when the release's runLater has run", stillDown);
        List<String> went = b.pressPutBackRelease();
        check("the bench sends a release as the scene does: a node taken out and put back after its press does not get the gesture back, the release goes to what it hung from",
                went.equals(List.of("MOUSE_PRESSED bench-spot", "MOUSE_RELEASED bench-scratch")), went.toString());

        // Delta 8: a layer that consumes every pointer event, as the tour's does, taken out in a press on it; the window hidden with a button down.
        boolean takenHeld = b.heldAfterPressTakesItsLayer();
        check("a press whose consuming layer goes in it is let go at its release, sent out of the window: no button counts as down after", !takenHeld);
        int[] hidden = b.pressThenHidden();
        check("the window hidden with a button down, as closing it does, lets the press go and takes its release filters off the pressed node",
                hidden[0] > 0 && hidden[1] == 0 && hidden[2] == 0, hidden[0] + " filters while down, held " + hidden[1] + ", " + hidden[2] + " filters after");
    }

    /**
     * The tour left (skipped, where it is up), the menu opened and New city pressed: the founding page, its Next lit. The city
     * founded here is the autosave's only copy, so since SVS1 (DS-SAVE finding 7) New city asks first whether to keep it, and
     * the player here lets it go: Replace it.
     */
    static void toFounding(FirstHourBench b) throws Exception {
        if (b.tourUp()) quietly(() -> { b.tourPress(b.offerUp() ? FirstHour.SKIP : FirstHour.SKIP_TOUR); return null; });
        b.menu();
        quietly(() -> { b.press("Main menu"); b.press("New city"); return null; });
        b.until(CARD_MS, () -> b.cardHas("Replace it"));   // (SVS1 REV #11) the city's autosave is handed to the writer first, "Saving..." up until it lands
        boolean asked = b.cardHas("Replace it") && b.cardHas("Save it to " + GameFiles.slotLabel(1)) && b.cardHas("Cancel");
        check("New city with a founded city open asks first, its autosave the only copy: Save it to Slot 1, Replace it, Cancel", asked);
        if (asked) quietly(() -> { b.pressOnCard("Replace it"); return null; });
        b.until(WAIT_MS, () -> NEXT_LIT.now(b));
    }

    /** A city founded (the founding page's last step), so the offer is up; the tour on show left first (skipped) where told. */
    static void toOffer(FirstHourBench b, boolean leaveTour) throws Exception {
        if (leaveTour && b.tourUp()) quietly(() -> { b.tourPress(FirstHour.SKIP_TOUR); return null; });
        quietly(() -> { b.found(Founding.defaults()); return null; });
    }

    /* ----- 11 ----- */

    /** How long Quit may keep the window's thread, the writer held, before it is taken to be waiting for the writer (ms). */
    static final long RETURNS_MS = 3_000;

    /** The longest a card that follows a save's report is waited for (ms): a refused write gives up after GameFiles' one-second lock wait. */
    static final long CARD_MS = 20_000;

    /**
     * 11 (SVS1 REV #1, #11, #15, #17; round 2 #4, #9). The window's own handlers on a founded city, its autosave on disk: Load's autosave with the city
     * open asks first, and its Save then load writes nothing into a slot filled since the card offered it; Quit and the close request,
     * slot 0's write lock held by another thread (SaveSafetyCheck section 6's fixture), show the card and exit nothing; a numbered Save
     * that fails while Quit waits for the writer is shown before any exit, one whose history alone failed as saved; and with the writer
     * held Quit gives the window back at once, "Saving..." up, and its Quit without saving exits through the window's exit seam.
     */
    static void theExitThatCannotSave() throws Exception {
        out.println("--- 11. the exit that could not save: Load, Quit and the close ask, never wait, and exit nothing on a save that failed ---");
        long started = System.nanoTime();
        Game g = game("exit");
        quietly(() -> { g.newGame(Founding.defaults()); g.autosave("first hour"); g.awaitSaves(); return null; });
        GameFiles files = g.getGameFiles();
        FirstHourBench b = bench(g, false, WINDOWS[0]);
        SaveWriter writer = SaveWriter.shared();
        try {
            b.openCity();
            String name = g.getCityName();

            // REV #1: the autosave loaded over the city in play cannot autosave it first, so it asks.
            quietly(() -> { b.loadSlot(GameFiles.AUTOSAVE_SLOT); return null; });
            String saveFirst = "Save " + name + " to " + GameFiles.slotLabel(files.firstEmptySlot()) + ", then load";
            check("Load's autosave with a city open asks first: " + saveFirst + ", Load without saving, Cancel",
                    b.cardHas(saveFirst) && b.cardHas("Load without saving") && b.cardHas("Cancel"), "card " + b.cardHeadline());
            cancelCard(b);

            // REV round 2 #4: the slot that card offers filled before its press, as sync fills one: nothing written there, nothing loaded.
            int offered = files.firstEmptySlot(), autosaved = files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
            quietly(() -> { b.stepMonth(); return null; });   // the city in play a month past the autosave, so a load would show
            int inPlay = g.getMonth();
            check("fixture: the city in play is a month past the autosave", inPlay != autosaved, "month " + inPlay + ", autosave's " + autosaved);
            quietly(() -> { b.loadSlot(GameFiles.AUTOSAVE_SLOT); return null; });
            String saveInto = "Save " + name + " to " + GameFiles.slotLabel(offered) + ", then load";
            java.nio.file.Path[][] copies = {{files.saveFile(0), files.saveFile(offered)}, {files.mapFile(0), files.mapFile(offered)},
                    {files.historyFile(0), files.historyFile(offered)}};
            for (java.nio.file.Path[] copy : copies) if (Files.exists(copy[0])) Files.copy(copy[0], copy[1]);
            Map<String, String> filled = slotBytes(files, offered);
            check("fixture: the card offers " + GameFiles.slotLabel(offered) + ", which then holds a city (the autosave's files copied in, as sync puts them)",
                    b.cardHas(saveInto) && !files.slotIsEmpty(offered), "card " + b.cardHeadline() + ", files " + filled.keySet());
            quietly(() -> { b.pressOnCard(saveInto); return null; });
            boolean refused = b.until(CARD_MS, () -> b.cardSays("is no longer empty"));
            check("Save then load into " + GameFiles.slotLabel(offered) + ", filled since its card: the card says it is no longer empty, with Cancel and Load without saving",
                    refused && b.cardHas("Cancel") && b.cardHas("Load without saving"), "card " + b.cardHeadline());
            Map<String, String> after = slotBytes(files, offered);
            check("..." + GameFiles.slotLabel(offered) + "'s files and backups byte for byte as they were", filled.equals(after), filled + " then " + after);
            check("...and nothing was loaded: the city in play is still at month " + inPlay, g.getMonth() == inPlay, "month " + g.getMonth());
            cancelCard(b);

            // REV #15: Quit and the close request through the window's handlers, slot 0's write refused.
            java.util.concurrent.CountDownLatch letGo = holdSlot(files, GameFiles.AUTOSAVE_SLOT);
            try {
                int exits = b.exits();
                quietly(() -> b.quitReturnsWithin(WAIT_MS));
                boolean carded = b.until(CARD_MS, () -> b.cardHas("Try again"));
                check("Quit, slot 0's write lock held elsewhere: the card says so, with Cancel, Try again and Quit without saving",
                        carded && b.cardHas("Cancel") && b.cardHas("Quit without saving"), "card " + b.cardHeadline());
                check("...and nothing exited (the window's exit seam saw none), the window still up", b.exits() == exits && b.windowShowing(), "exits " + (b.exits() - exits));
                cancelCard(b);
                quietly(() -> { b.requestClose(); return null; });
                carded = b.until(CARD_MS, () -> b.cardHas("Try again"));
                check("the window's close request, the same lock held: the same card", carded && b.cardHas("Quit without saving"), "card " + b.cardHeadline());
                check("...and nothing exited, the window still up: the close request was consumed", b.exits() == exits && b.windowShowing(),
                        "exits " + (b.exits() - exits) + ", showing " + b.windowShowing());
                cancelCard(b);
            } finally { letGo.countDown(); }

            // REV #17: a numbered Save still in the writer at Quit, which fails, is shown before the exit.
            int slot = GameFiles.SLOT_COUNT;
            letGo = holdSlot(files, slot);
            writer.hold();
            try {
                int exits = b.exits();
                quietly(() -> { b.saveToSlot(slot); return null; });
                quietly(() -> b.quitReturnsWithin(WAIT_MS));
                writer.release();
                boolean carded = b.until(CARD_MS, () -> b.cardHas("Quit anyway"));
                check("a numbered Save in the writer at Quit that fails (" + GameFiles.slotLabel(slot) + "'s lock held) is shown first: \""
                        + GameFiles.slotLabel(slot) + " could not be saved.\", with Cancel and Quit anyway",
                        carded && (GameFiles.slotLabel(slot) + " could not be saved.").equals(b.cardHeadline()) && b.cardHas("Cancel"), "card " + b.cardHeadline());
                check("...and nothing exited while it was up", b.exits() == exits, "exits " + (b.exits() - exits));
                cancelCard(b);
            } finally {
                writer.release();
                letGo.countDown();
            }

            // REV round 2 #9: a numbered Save in the writer at Quit whose city lands and whose history is refused, as a sync program holding
            // the history file refuses its swap (GameFiles.swapHeldForChecks, SaveSafetyCheck REV 18's): the card says it was saved.
            int partly = GameFiles.SLOT_COUNT - 1;
            java.nio.file.Path historyHeld = SavePaths.canonical(files.historyFile(partly));
            writer.hold();
            GameFiles.swapHeldForChecks = file -> SavePaths.canonical(file).equals(historyHeld);
            try {
                int exits = b.exits();
                quietly(() -> { b.saveToSlot(partly); return null; });
                quietly(() -> b.quitReturnsWithin(WAIT_MS));
                writer.release();
                boolean carded = b.until(CARD_MS, () -> b.cardHas("Quit anyway"));
                check("fixture: " + GameFiles.slotLabel(partly) + "'s city landed and its history did not",
                        !files.slotIsEmpty(partly) && !Files.exists(files.historyFile(partly)), "history " + Files.exists(files.historyFile(partly)));
                String saved = GameFiles.slotLabel(partly) + " was saved, but its history was not.";
                check("a numbered Save in the writer at Quit whose city landed without its history is shown first: \"" + saved + "\", with Cancel and Quit anyway",
                        carded && saved.equals(b.cardHeadline()) && b.cardHas("Cancel"), "card " + b.cardHeadline());
                check("...its card never says \"could not be saved\" or \"was not written\"",
                        carded && !b.cardSays("could not be saved") && !b.cardSays("was not written"), "card " + b.cardHeadline());
                check("...and nothing exited while it was up", b.exits() == exits, "exits " + (b.exits() - exits));
                cancelCard(b);
            } finally {
                GameFiles.swapHeldForChecks = null;
                writer.release();
            }

            // SVS1: that failure held back for an exit which then does not go. Slot 0's lock held too, so the exit's own save is refused
            // a lock wait (GameFiles.WRITE_LOCK_WAIT_MILLIS) after the numbered Save's failure reports.
            java.util.concurrent.CountDownLatch letGoSlot = holdSlot(files, slot), letGoAutosave = holdSlot(files, GameFiles.AUTOSAVE_SLOT);
            writer.hold();
            try {
                quietly(() -> { b.saveToSlot(slot); return null; });
                quietly(() -> b.quitReturnsWithin(WAIT_MS));
                writer.release();
                boolean carded = b.until(CARD_MS, () -> b.cardHas("Try again"));
                String either = GameFiles.slotLabel(slot) + " could not be saved either";
                check("the exit's own save refused as well (slot 0's lock held too): its card says \"" + either + "\", whichever way it is left",
                        carded && b.cardSays(either), "card " + b.cardHeadline());
                cancelCard(b);
                writer.hold();
                quietly(() -> { b.saveToSlot(slot); b.menu(); return null; });   // the Save's page left for the menu, as a player goes on to Quit
                String before = b.screen();
                quietly(() -> b.quitReturnsWithin(WAIT_MS));
                writer.release();
                boolean held = b.until(CARD_MS, b::saveFailureHeld);
                if (held) cancelCard(b);   // the saving card's Cancel, the exit's save still waiting for slot 0's lock
                boolean shown = b.until(CARD_MS, () -> "showSaveResult".equals(b.screen()));
                check("Quit cancelled after the numbered Save failed while it waited: once the exit's save reports, the Save's page shows the failure",
                        held && shown && !"showSaveResult".equals(before), "held " + held + ", screen " + before + " then " + b.screen());
            } finally {
                writer.release();
                letGoAutosave.countDown();
                letGoSlot.countDown();
            }

            // REV #11: with the writer held, Quit never waits for it.
            writer.hold();
            try {
                boolean quick = quietly(() -> b.quitReturnsWithin(RETURNS_MS));
                if (!quick) writer.release();   // a window that waits keeps its thread until the writer goes on
                String saving = "Saving " + name + "…", head = b.cardHeadline();
                check("with the writer held, Quit gives the window back within " + RETURNS_MS + " ms, \"" + saving + "\" up with Quit without saving",
                        quick && saving.equals(head) && b.cardHas("Quit without saving"), "returned " + quick + ", card " + head);
                int exits = b.exits();
                if (b.cardHas("Quit without saving")) quietly(() -> { b.pressOnCard("Quit without saving"); return null; });
                check("...and its Quit without saving exits at once, through the window's exit seam, the writer still held", b.exits() == exits + 1, "exits " + (b.exits() - exits));
            } finally { writer.release(); }
        } finally {
            g.awaitSaves();
            b.close();
        }
        out.printf("    section 11 took %.1f s%n", (System.nanoTime() - started) / 1e9);
    }

    /* ----- 12 ----- */

    /**
     * 12 (SVS1 REV round 2 #8). The second copy's window. The launcher's claim found the folder IN_USE (the claim's own outcome is
     * SaveSafetyCheck 2a's and REV5's, through the game's start-up in a JVM of their own; here the window takes it, as it takes
     * main's, through SaveFolderClaim.atLaunch), and the window started as a player's launch starts it, with no game, on a scratch
     * folder, says the game is already running, makes no Game and opens no saves folder. Without its return both copies played.
     */
    static void theSecondCopysWindow() throws Exception {
        out.println("--- 12. the second copy's window: the launcher's claim IN_USE, it says the game is already running and builds no city ---");
        GameFiles files = GameFiles.scratch("first-hour-second-copy");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.save(files);
        check("fixture: the window's scratch folder has no saves folder", !java.nio.file.Files.exists(files.savesDirectory()));
        FirstHourBench.Started w;
        SaveFolderClaim.atLaunchForChecks(SaveFolderClaim.Outcome.IN_USE);
        try {
            w = quietly(() -> FirstHourBench.startedWithNoGame(files));
        } finally {
            SaveFolderClaim.atLaunchForChecks(null);
        }
        check("a window started with no game, the launcher's claim IN_USE, says the game is already running, and Close",
                w.title().equals(GameVersion.NAME + " is already running") && w.words().equals(List.of(FirstHourBench.alreadyRunningWords(), "Close")),
                w.title() + " " + w.words());
        check("...and makes no Game", !w.madeGame());
        check("...and opens no saves folder, and asks for no exit", !java.nio.file.Files.exists(files.savesDirectory()) && w.exits() == 0);
    }

    /** (SVS1 REV round 2 #4) Every file of numbered slot {@code slot} under the saves folder, its backups and journals with it, but its locks: name to bytes' hash. */
    static Map<String, String> slotBytes(GameFiles files, int slot) throws Exception {
        String stem = files.saveFile(slot).getFileName().toString().replaceFirst("\\.json$", "");
        Map<String, String> hashes = new java.util.TreeMap<>();
        try (java.util.stream.Stream<java.nio.file.Path> all = Files.walk(files.savesDirectory())) {
            for (java.nio.file.Path p : all.filter(Files::isRegularFile).toList()) {
                String n = p.getFileName().toString();
                if (n.startsWith(stem) && !n.endsWith(".lock"))
                    hashes.put(files.savesDirectory().relativize(p).toString(),
                            java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))));
            }
        }
        return hashes;
    }

    /** The card up, if any, cancelled. */
    static void cancelCard(FirstHourBench b) throws Exception {
        if (b.cardHas("Cancel")) quietly(() -> { b.pressOnCard("Cancel"); return null; });
    }

    /** Another thread holding numbered slot {@code slot}'s in-JVM write lock (slot 0 the autosave's) until the latch returned is counted down. */
    static java.util.concurrent.CountDownLatch holdSlot(GameFiles files, int slot) throws Exception {
        String stem = files.saveFile(slot).getFileName().toString().replaceFirst("\\.json$", "");
        java.nio.file.Path lockFile = SavePaths.canonical(files.savesDirectory().resolve(stem + ".write.lock"));
        java.util.concurrent.locks.ReentrantLock mutex = SaveSafetyCheck.writeLocks().computeIfAbsent(lockFile, ignored -> new java.util.concurrent.locks.ReentrantLock());
        java.util.concurrent.CountDownLatch holding = new java.util.concurrent.CountDownLatch(1), letGo = new java.util.concurrent.CountDownLatch(1);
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
        }, "FirstHourCheck-slot-" + slot + "-owner");
        owner.setDaemon(true);
        owner.start();
        check("fixture: another thread holds " + GameFiles.slotLabel(slot) + "'s write lock", holding.await(10, java.util.concurrent.TimeUnit.SECONDS));
        return letGo;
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
