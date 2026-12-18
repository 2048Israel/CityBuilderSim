package ham.citybuildersim;

import com.google.gson.JsonElement;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.OpeningBench;
import ham.citybuildersim.ui.SteadyBench;
import javafx.scene.input.KeyCode;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * The founding page's second step, "Starting policies": three questions - pensions, EI, food assistance, each None, Lean or Generous - a figure
 * for what comes off every wage, and a Fine-tune of five dials, asked before the city is founded and put on it as it is (ui/OpeningPolicies,
 * ui/FoundingScreen).
 *
 * WHY (GLB1-B, 2026-12-17). This was the opening policies' popup (FO2, 2026-11-30): a screen of its own after "Found the city", where four rows
 * by whom held five dials and a chip a sector over a city that had already been founded. Jerus (GLB1, point 3) made founding two steps on one
 * panel beside the main screen's globe, and his three questions (2026-12-14) took the dials' place: step 2 comes before the city, and the city
 * is founded when Start's dive lands, with what was answered. A founding that nobody has pressed Start on has founded nothing, and the answers
 * must reach the city to the bit: the dials a question sets are Jerus's table, the figure it shows is the city's payslip, and a city started on
 * None is the city that was founded before there was a step 2.
 *
 * WHAT THIS HAS TO PROVE, in the real window from its main screen (ui.OpeningBench: New city pressed, the Earth known, Random pressed, Next
 * lit and pressed, as a player does it):
 *
 *   1. STEP 2 COMES AFTER STEP 1, by Next's button and by Enter, and nothing is founded until Start: the game's city is what it was before New
 *      city; the Enter that went on starts nothing while it is held; Back keeps the spot, the name, the money and what step 2 answered; Esc on
 *      step 2 is Back; Esc with Fine-tune open closes Fine-tune only; Esc and Back on step 1 are the main screen. More options offers no
 *      equipment choice (SCH1), and Enter on step 2 starts a 1900 city.
 *
 *   2. ITS CONTROLS: the three questions by name with None, Lean and Generous each and None chosen at the start; no sector chip, no Apply and
 *      none of the popup's buttons; Fine-tune's five dials each on its Lever's ends and step as the slider itself has them and its reading (OpeningPolicies.DIALS), the words the
 *      PROMISES page's own card says, and no ends line drawn under a dial (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned").
 *
 *   3. EACH CHOICE SETS ITS DIALS, against Jerus's table typed here (2026-12-14: "Just go with lean is they pay pension 4% and they get 60% and
 *      generous is they pay 1% and get 95%. And ei is lean 1.6% get 75% and generous is pay 0% and get 90% and food lean is 25% generous is
 *      75%."): None 0 everywhere. A city started with Lean on all three, and with Generous on all three, has those five values from its first
 *      month and on the Policy tab, "Off every wage" as step 2 showed it is its payslip share, and it is, save for save to two months on, the
 *      city whose player set the same five on the PROMISES pages. A Fine-tune dial moved off a question's values unlights its question; moved
 *      back, it lights again. The city is founded through the page on the fixed generated 1900 founding (Danzik on seed 4127), as main's checks founded
 *      it, so the first month pays its seniors the pension promised and the first payroll takes the contribution and the premium (none for Generous), and a Fine-tune rate no
 *      question has reaches the city as it stands (REV-GLB1-B round 1, 17, 19). The EI choices' tooltips say what the game applies: the insured maximum and the months (15).
 *
 *   4. ALL NONE: THE FOUNDING AS IT WAS. Start at once, Start after choices were moved and put back to None, and Enter on None: each city is,
 *      save for save to two months on, the one newGame() founds with the 1900 Founding the harness built (with and without gold), made on the page by the
 *      same choices, so an option the page drops is a city that differs (REV-GLB1-B round 1, 18); no promise and nothing decided.
 *
 *   5. NOTHING OF THE LAST CITY: founded from a city with promises in force and a dial staged and never applied, step 2 opens on None, and
 *      Start on it untouched promises nothing.
 *
 *   6. A CITY STARTED WITH PROMISES SAVES BEFORE THE FIRST PRESS and plays on from the save to the bit (SaveFileCheck's two cities side by
 *      side, HBS1), as it does from the promises set any other way.
 *
 *   7. IT FITS AND HOLDS STILL at 1,280 x 720 and 1,920 x 1,080: step 1, step 1 with More options (and the own amounts, and the money named by hand: a field's words count), step 2 and step 2 with Fine-tune, each with
 *      no word cut, past its panel or over other words, no scroll room, every panel and button inside the window; an unchanged redraw puts
 *      every node and word where it was and takes nothing off the title layer, the globe stays.
 *
 *   8. BEFORE THE FIRST MONTH (EIF1) nobody lives here and no wage is paid, and the Policy tab's cards say so: EI's insured maximum is the
 *      one today's unskilled wage makes it, never "$0 a month"; a card whose figures come off the wages says there is no payroll, the pension
 *      that there is no senior, EI that there is no claimant, and the cover is of no pension paid; from the first month struck each reads the
 *      month's own, as it did.
 *
 *   9. ONE PREVIEW OF EVERYTHING STAGED (UX23, Checks to settle 1): with dials staged together, "Off every wage" is the payslip share of the
 *      founding policy with every staged dial on it together (OpeningPolicies.previewPolicy()), never one dial's move alone: with both payslip
 *      dials staged it is what neither shows alone, and the founded city's payslip loses exactly that.
 *
 *  10. THE CITY FOUNDED IS THE ONE SHOWN AT START (REV-GLB1-B round 1, findings 1, 2, 3, 5, 6, 7, 8 and 9), with the answers a worker owes the
 *      page and the dive's landing held where they would land, and landed late (OpeningBench.holdAnswers): step 2 locks the place, no click on
 *      the globe changes it, and Back unlocks it; a pending Earth lookup is neither world, Next and Enter wait on it; text in the search shows
 *      its hits or "No place found." with Next off, and a pick (Random, the globe) empties it; Random empties the spot until its answer, so a
 *      redraw before it lands leaves it its place; the dive locks the whole panel and a spot picked in it moves nothing and cancels nothing; a
 *      landing that finds the quit question up founds nothing and unlocks; work for a card that was left (a Random) lands on nothing in the
 *      next visit; and on a generated world the Where line follows the seed typed.
 *
 *  11. THE KEYS AND THE THUMB (REV-GLB1-B round 1, findings 4, 11 and 20): P does nothing on step 2 or in the dive, and the clock running
 *      under either plays no month of the open city; Enter, Back and Esc with a Fine-tune thumb held found and keep the rate its reading
 *      shows, and while it is held the questions' lights and "Off every wage" follow it, so the figure shown is the one the city charges
 *      (round 2); the page keeps no fence of its own, so an Enter after the window's fence is let down is the page's.
 *
 *  12. THE FOUNDING GLOBE (REV-GLB1-B round 1, findings 5, 10 and 12): its close ground is repainted for the seed the page names, typed or
 *      rolled; a click picks only the ground the picture on show has, so none left of the picture, and after the window is made larger and
 *      before the picture is drawn again the click is projected through the picture on show, stretched as it is; the globe has + and - buttons
 *      ("Closer", "Wider"), each two wheel notches and bounded as the wheel is, and the - and + keys, with the globe or the page focused and no
 *      field being typed in; the main screen's globe has none.
 */
public final class OpeningPoliciesCheck {

    static int fails = 0;
    private static final PrintStream out = System.out;

    /** The page's own words: step 1's and step 2's panels, the foot's buttons and the links that open a second panel. */
    static final String BACK = "‹ Back", NEXT = "Next", START = "Start the city", FINE = "Fine-tune", HIDE = "Hide the dials", MORE = "More options", FEWER = "Fewer options";

    /** What a question's buttons say, in their order. */
    static final String NONE = "None", LEAN = "Lean", GENEROUS = "Generous";

    /** One of Jerus's questions: its name, the dials it sets (by key) and, for each choice, the value of each dial in the order of the keys. */
    record Question(String name, List<String> keys, double[] none, double[] lean, double[] generous) {
        double[] values(String choice) { return choice.equals(LEAN) ? lean : choice.equals(GENEROUS) ? generous : none; }
    }

    /**
     * Jerus's table, 2026-12-14: "Just go with lean is they pay pension 4% and they get 60% and generous is they pay 1% and get 95%. And ei is
     * lean 1.6% get 75% and generous is pay 0% and get 90% and food lean is 25% generous is 75%." None is nothing promised.
     */
    static final List<Question> QUESTIONS = List.of(
            new Question("Pensions", List.of("contrib", "pension"), new double[] {0, 0}, new double[] {.04, .60}, new double[] {.01, .95}),
            new Question("EI", List.of("eiPremium", "eiBenefit"), new double[] {0, 0}, new double[] {.016, .75}, new double[] {0, .90}),
            new Question("Food assistance", List.of("foodAssistance"), new double[] {0}, new double[] {.25}, new double[] {.75}));

    /** The five dials: their PROMISES page, the words of the card's own button that sets them there, and where the city keeps them. */
    record Dial(String key, String page, String set, java.util.function.ToDoubleFunction<TaxPolicy> now) {
        /** The card's title on the PROMISES page: the dial's name, as the cards set their titles. */
        String card() { return OpeningBench.dialName(key).toUpperCase(Locale.ROOT); }
        /** A value as the dial's page reads it. */
        String reads(double v) { return OpeningBench.reads(key, v); }
    }

    static final List<Dial> DIALS = List.of(
            new Dial("contrib", "Pensions", "Set contributions", TaxPolicy::getContributionRate),
            new Dial("pension", "Pensions", "Set", TaxPolicy::getPensionReplacement),
            new Dial("eiPremium", "Out of work", "Set", TaxPolicy::getEiPremiumRate),
            new Dial("eiBenefit", "Out of work", "Set EI", TaxPolicy::getEiBenefitRate),
            new Dial("foodAssistance", "Food", "Set food assistance", TaxPolicy::getFoodAssistance));

    /** What a dial is to be under a choice on its question (None, Lean or Generous), by Jerus's table. */
    static double want(String key, String choice) {
        for (Question q : QUESTIONS) {
            int at = q.keys().indexOf(key);
            if (at >= 0) return q.values(choice)[at];
        }
        throw new IllegalArgumentException("no dial " + key);
    }

    /** All five dials as one choice on every question leaves them, by key. */
    static Map<String, Double> all(String choice) {
        Map<String, Double> m = new LinkedHashMap<>();
        for (Dial d : DIALS) m.put(d.key(), want(d.key(), choice));
        return m;
    }

    /** The longest a spot is given to be picked and measured, and a window to look for the Earth (ms). */
    static final long WAIT_MS = 120_000;

    /** How long the clock is left running under the page (ms): a month at its ordinary speed and more. */
    static final int CLOCK_MS = 6000;

    private OpeningPoliciesCheck() { }

    public static void main(String[] args) throws Exception {
        // Drawn in software: a window a case, each with its map, is more textures than a laptop's card holds.
        if (System.getProperty("prism.order") == null) System.setProperty("prism.order", "sw");
        String cannot = OpeningBench.startJavaFx();
        if (cannot != null) {
            out.println("OpeningPoliciesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            out.println("FAIL: " + t);
            fails++;
        }
        out.println(fails == 0 ? "OpeningPoliciesCheck: all OK" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    static void run() throws Exception {
        stepsAndKeys();
        controls();
        choices();
        none();
        lastCity();
        saved();
        beforeTheFirstMonth();
        fitsAndHoldsStill();
        onePreview();
        theCityShown();
        keysAndTheThumb();
        theGlobe();
    }

    /* ----- 1 ----- */

    static void stepsAndKeys() throws Exception {
        out.println("--- 1. step 2 comes after step 1, and nothing is founded until Start ---");
        Game g = game("steps");
        OpeningBench b = bench(g, 1920, 1080);
        String cityBefore = g.getCityName();
        String foundingBefore = signature(g);
        toStepOne(b);
        check("New city opens step 1: \"New city\", 1 of 2, Where, Name, Starting money, and Next at the foot",
                b.step() == 1 && b.words().containsAll(List.of("New city", "1 of 2", "Where", "Name", "Starting money")) && b.hasButton(NEXT) && b.hasButton(BACK), b.words().toString());
        b.typeName("Ashford");
        b.chooseMoney(Founding.Preset.WEALTHY);
        double[] spot = b.spot();
        check("fixture: a name typed, " + Founding.Preset.WEALTHY.label() + " chosen, a spot picked", b.nameShown().equals("Ashford") && b.money() == Founding.Preset.WEALTHY && b.spotChosen());
        b.press(NEXT);
        check("Next's button goes on to step 2: \"Starting policies\", 2 of 2, with Start the city at the foot", b.step() == 2
                && b.words().containsAll(List.of("Starting policies", "2 of 2")) && b.hasButton(START) && b.hasButton(BACK) && !b.words().contains("New city"), b.words().toString());
        check("...and nothing is founded: the game's city and founding are what they were before New city", unfounded(g, cityBefore, foundingBefore) && b.screen().equals(OpeningBench.foundingScreen()));
        b.press(BACK);
        check("Back goes to step 1 with the spot, the name and the money kept", b.step() == 1 && Arrays.equals(spot, b.spot()) && b.nameShown().equals("Ashford")
                && b.money() == Founding.Preset.WEALTHY, b.step() + " " + b.nameShown() + " " + b.money());

        b.keyDown(KeyCode.ENTER);
        check("Enter goes on from step 1 to step 2, as Next does", b.step() == 2 && b.words().contains("Starting policies"), b.words().toString());
        b.keyDown(KeyCode.ENTER);
        b.keyDown(KeyCode.ENTER);
        check("...and held, the Enter that went on and its repeats start nothing: step 2 stands, nothing is founded",
                b.step() == 2 && unfounded(g, cityBefore, foundingBefore) && b.screen().equals(OpeningBench.foundingScreen()));
        b.keyUp(KeyCode.ENTER);
        check("...nor does letting it go", b.step() == 2 && unfounded(g, cityBefore, foundingBefore) && b.screen().equals(OpeningBench.foundingScreen()));

        b.choose("Pensions", LEAN);
        b.press(BACK);
        b.press(NEXT);
        check("Back and Next again keep what step 2 had answered: Pensions is still " + LEAN, LEAN.equals(b.chosen("Pensions")) && b.step() == 2, String.valueOf(b.chosen("Pensions")));
        b.key(KeyCode.ESCAPE);
        check("Esc on step 2 is Back: step 1, the spot, the name and the money kept", b.step() == 1 && Arrays.equals(spot, b.spot()) && b.nameShown().equals("Ashford")
                && b.money() == Founding.Preset.WEALTHY && b.screen().equals(OpeningBench.foundingScreen()), b.step() + " " + b.screen());

        b.press(NEXT);
        b.press(FINE);
        check("Fine-tune opens the five dials beside step 2, and its link reads \"" + HIDE + "\"", b.hasButton(HIDE) && b.dial("contrib").size() > 2, b.buttons().toString());
        b.key(KeyCode.ESCAPE);
        check("Esc with Fine-tune open closes Fine-tune only: step 2 stands, its link reads \"" + FINE + "\" again", b.step() == 2 && b.hasButton(FINE) && !b.hasButton(HIDE)
                && b.screen().equals(OpeningBench.foundingScreen()), b.buttons().toString());
        b.press(BACK);

        b.press(MORE);
        check("More options opens its panel, and its link reads \"" + FEWER + "\"", b.hasButton(FEWER) && !b.hasButton(MORE) && b.panelBoxes().size() == 2, b.buttons().toString());
        check("More options offers no equipment selector", !b.words().contains("Your city's equipment")
                && !b.hasButton("1900") && !b.hasButton("All fitted"), b.words().toString());
        b.key(KeyCode.ESCAPE);
        check("Esc with More options open closes it only: step 1 stands", b.step() == 1 && b.hasButton(MORE) && b.screen().equals(OpeningBench.foundingScreen()), b.buttons().toString());
        b.press(BACK);
        check("Back on step 1 is the main screen, and nothing is founded", b.screen().equals(OpeningBench.mainMenu()) && unfounded(g, cityBefore, foundingBefore));

        toStepOne(b);
        b.key(KeyCode.ESCAPE);
        check("Esc on step 1 with nothing open is the main screen too", b.screen().equals(OpeningBench.mainMenu()) && unfounded(g, cityBefore, foundingBefore));

        toStepOne(b);
        String named = b.nameShown();
        double[] where = b.spot();
        b.key(KeyCode.ENTER);
        check("fixture: Enter went on to step 2 and was let go", b.step() == 2 && unfounded(g, cityBefore, foundingBefore));
        quietly(() -> { b.key(KeyCode.ENTER); return null; });
        check("Enter, pressed again, starts the city: the dive lands on its map", quietly(b::waitForCity));
        check("...the city is founded now, named for the page's name " + named + ", on the spot picked, at its founding month",
                g.getCityName().equals(named) && g.getMonth() == Game.FOUNDING_MONTH && Math.abs(g.getFounding().getEarthLat() - where[0]) < 1e-3,
                g.getCityName() + " " + g.getMonth() + " " + g.getFounding().getEarthLat() + " against " + where[0]);
        check("Enter on step 2 starts a 1900 city", g.foundedUnfitted());
        b.close();
    }

    /** The game's founding as words: its city, its place on the Earth and its world's seed (getFounding() makes a new object each call). */
    static String signature(Game g) {
        Founding f = g.getFounding();
        return g.getCityName() + " | " + f.getEarthLat() + " " + f.getEarthLon() + " | " + f.getWorldSeed();
    }

    /** Whether the game still has the city and the founding it had before New city was pressed: nothing is founded. */
    static boolean unfounded(Game g, String cityBefore, String foundingBefore) {
        return java.util.Objects.equals(g.getCityName(), cityBefore) && signature(g).equals(foundingBefore);
    }

    /* ----- 2 ----- */

    static void controls() throws Exception {
        out.println("--- 2. its controls: three questions, and Fine-tune's five dials ---");
        Game g = game("controls");
        OpeningBench b = bench(g, 1920, 1080);
        toStepTwo(b);
        List<String> names = QUESTIONS.stream().map(Question::name).toList();
        check("the page asks three questions by name, in order: " + b.questions(), b.questions().equals(names) && OpeningBench.questionNames().equals(names));
        for (Question q : QUESTIONS) {
            check(q.name() + ": its buttons say " + List.of(NONE, LEAN, GENEROUS) + ", and " + NONE + " is the one chosen",
                    b.options(q.name()).equals(List.of(NONE, LEAN, GENEROUS)) && OpeningBench.choiceLabels().equals(List.of(NONE, LEAN, GENEROUS)) && NONE.equals(b.chosen(q.name())),
                    b.options(q.name()) + " chosen " + b.chosen(q.name()));
        }
        check("nothing is staged and \"Off every wage\" is the founding policy's " + OpeningBench.foundingShare(), b.promises().isEmpty() && OpeningBench.foundingShare().equals(b.offEveryWage()), b.offEveryWage());
        // What the game applies to a claim (REV-GLB1-B round 1, 15): the EI choices' tooltips say the insured maximum and the months, from Unemployment's own figures.
        String limits = "up to the insured maximum of " + String.format(Locale.ROOT, "%.2f", Unemployment.MAX_INSURABLE_MULTIPLE) + " times the unskilled wage a month, for up to " + Unemployment.EI_MONTHS + " months";
        for (String choice : new String[] {LEAN, GENEROUS}) {
            String tip = b.choiceTip("EI", choice);
            check("EI " + choice + ": its tooltip says the share of the lost wage " + limits, tip != null && tip.contains(limits) && tip.contains("of the wage they lost, " + limits), String.valueOf(tip));
        }
        check("EI " + NONE + ": its tooltip is \"No EI.\", with no maximum to name", "No EI.".equals(b.choiceTip("EI", NONE)), String.valueOf(b.choiceTip("EI", NONE)));
        check("Pensions and Food assistance say nothing of EI's limits", !String.valueOf(b.choiceTip("Pensions", LEAN)).contains("insured") && !String.valueOf(b.choiceTip("Food assistance", LEAN)).contains("insured"));
        // GLB1-B (Jerus 2026-12-17: "small text below buttons is basically banned"): the lead is the one line, and what a line under a row or under the figure said is its tooltip.
        List<String> said = b.words();
        check("step 2 draws one lead, \"Change these later in Policy\", and no line under a question's buttons or under \"Off every wage\": " + said,
                said.stream().filter(w -> w.startsWith("Change these later in Policy")).count() == 1 && said.stream().noneMatch(w -> w.startsWith("What will ")
                        || w.equals("No public pension.") || w.equals("No EI.") || w.equals("No food assistance.") || w.startsWith("Workers pay ")
                        || w.equals("The treasury pays whatever the premiums do not cover.")), said.toString());
        List<String> buttons = b.buttons();
        boolean sectorChip = false;
        for (Sector s : g.getSectors().all()) sectorChip |= b.hasButton(s.label());
        check("no sector chip, no Apply and none of the popup's buttons stand on the page: " + buttons,
                !sectorChip && buttons.stream().noneMatch(w -> w.startsWith("+ ") || w.equals("fewer") || w.contains("Apply") || w.equals("Start as it stands") || w.equals("Found the city")
                        || w.startsWith("Use the defaults") || w.equals("Random spot")) && !b.hasAction("Set") && !b.hasAction("Leave it") && !b.hasAction("Protect it"));
        check("the foot has " + BACK + " and " + START + ", and the link " + FINE, buttons.containsAll(List.of(BACK, START, FINE)), buttons.toString());

        b.press(FINE);
        List<String> keys = DIALS.stream().map(Dial::key).toList();
        check("Fine-tune holds the five dials, in the order of the PROMISES pages': " + OpeningBench.dialKeys(), OpeningBench.dialKeys().equals(keys));
        check("Fine-tune's \"" + OpeningBench.dialName("eiBenefit") + "\" says, in its tooltip, the share of the wage they lost " + limits, String.valueOf(b.dialTip("eiBenefit")).contains("of the wage they lost, " + limits), String.valueOf(b.dialTip("eiBenefit")));
        String[] ends = new String[DIALS.size()];
        for (int i = 0; i < DIALS.size(); i++) {
            Dial d = DIALS.get(i);
            OpeningBench.DialView v = b.dialView(d.key());
            List<String> w = b.dial(d.key());
            // The ends line the Policy page draws under the same dial (checked at the card below): Fine-tune draws none (GLB1-B, Jerus 2026-12-17).
            ends[i] = v.readMin() + " to " + v.readMax() + "   ·   one step is " + v.readStep();
            check(d.key() + ": named \"" + OpeningBench.dialName(d.key()) + "\", its slider runs " + v.readMin() + " to " + v.readMax() + " by " + v.readStep() + " as the Lever has it",
                    w.get(0).equals(OpeningBench.dialName(d.key())) && v.step() == OpeningBench.dialStep(d.key()) && v.min() == 0
                            && v.sliderMin() == v.min() && v.sliderMax() == v.max() && v.sliderStep() == v.step(), w.toString() + " " + v);
            check(d.key() + ": it reads " + v.readCurrent() + " with the thumb at " + v.current() + ", nothing staged, nothing in the accent",
                    v.readShown().equals(d.reads(0)) && v.readCurrent().equals(d.reads(0)) && v.thumb() == v.current() && v.current() == 0 && v.tone().equals("plain"), v + " " + w);
            check(d.key() + ": no ends line is drawn under it: not its ends and step, no \"one step is\", no \"it is\"",
                    w.stream().noneMatch(x -> x.contains("one step is") || x.contains("it is") || x.contains(v.readMin() + " to " + v.readMax())), w.toString());
        }
        for (Dial d : DIALS) {
            double step = OpeningBench.dialStep(d.key());
            b.dialStep(d.key(), "+", 1);
            OpeningBench.DialView v = b.dialView(d.key());
            List<String> w = b.dial(d.key());
            check(d.key() + ": one step on, it reads " + d.reads(step) + " in the accent, the thumb moved the slider's own step, still no ends line",
                    v.readShown().equals(d.reads(step)) && Math.abs(v.thumb() - v.sliderStep()) < 1e-12 && Math.abs(v.thumb() - step) < 1e-12 && v.tone().equals("accent")
                            && w.stream().noneMatch(x -> x.contains("one step is") || x.contains("it is")), v + " " + w);
            b.dialStep(d.key(), "−", 1);
            check(d.key() + ": taken back, it reads " + d.reads(0) + " and nothing is staged", b.dialView(d.key()).readShown().equals(d.reads(0)) && b.promises().isEmpty(), b.promises().toString());
        }
        b.press(START);
        check("fixture: Start founds the city", quietly(b::waitForCity));
        for (int i = 0; i < DIALS.size(); i++) {
            Dial d = DIALS.get(i);
            String line = ends[i];
            b.promises(d.page());
            List<String> page = b.card(d.card());
            check(d.key() + ": the PROMISES page's own card says the same ends and step, word for word", page.stream().anyMatch(w -> w.startsWith(line)), page.toString());
        }
        b.close();
    }

    /* ----- 3 ----- */

    static void choices() throws Exception {
        out.println("--- 3. each choice sets its dials, by Jerus's table ---");
        Game g = game("table");
        OpeningBench b = bench(g, 1920, 1080);
        toStepTwo(b);
        for (Question q : QUESTIONS) {
            for (String choice : new String[] {LEAN, GENEROUS, NONE}) {
                b.choose(q.name(), choice);
                Map<String, Double> staged = b.promises();
                boolean right = choice.equals(b.chosen(q.name()));
                for (int i = 0; i < q.keys().size(); i++) {
                    double have = staged.getOrDefault(q.keys().get(i), 0.0), table = q.values(choice)[i];
                    right &= Math.abs(have - table) < 1e-12;
                }
                for (Question other : QUESTIONS) if (other != q) right &= NONE.equals(b.chosen(other.name()));
                check(q.name() + " " + choice + ": " + q.keys() + " are " + Arrays.toString(q.values(choice)) + ", it is the one lit, the others stay on " + NONE, right, staged.toString());
            }
        }
        check("None on every question is nothing staged", b.promises().isEmpty() && b.staged().isEmpty(), b.promises().toString());

        b.choose("Pensions", LEAN);
        b.press(FINE);
        b.dialStep("pension", "+", 1);
        check("a Fine-tune dial moved off Lean's values unlights its question: Pensions has no choice lit", b.chosen("Pensions") == null && NONE.equals(b.chosen("EI")), String.valueOf(b.chosen("Pensions")));
        b.dialStep("pension", "−", 1);
        check("...moved back, it lights " + LEAN + " again", LEAN.equals(b.chosen("Pensions")), String.valueOf(b.chosen("Pensions")));
        b.dialStep("foodAssistance", "+", 1);
        check("a dial of another question leaves Pensions lit and unlights Food assistance", LEAN.equals(b.chosen("Pensions")) && b.chosen("Food assistance") == null, b.chosen("Pensions") + " " + b.chosen("Food assistance"));
        b.close();

        for (String choice : new String[] {LEAN, GENEROUS}) started(choice);
    }

    /**
     * A city started with one choice on every question: its dials, its payslip, the Policy tab, and the city a player gives the same promises on the PROMISES pages.
     * Founded on the fixed generated founding through the page (REV-GLB1-B round 1, 17, 18), and held to the figures the dials promise: the dials equal to the bit, the
     * first month's pension paid to seniors, the first payroll's contribution and premium.
     */
    static void started(String choice) throws Exception {
        String which = choice + " on all three";
        Founding f = Founding.defaults().withUnfitted(true);
        Game g = game("started-" + choice.toLowerCase(Locale.ROOT));
        OpeningBench b = bench(g, 1920, 1080);
        toStepTwo(b, f);
        for (Question q : QUESTIONS) b.choose(q.name(), choice);
        boolean lit = true;
        for (Question q : QUESTIONS) lit &= choice.equals(b.chosen(q.name()));
        String shown = b.offEveryWage();
        check(which + ": each question lights " + choice + ", and step 2 shows \"Off every wage\" " + shown, lit && shown != null && !shown.equals(OpeningBench.foundingShare()), shown);
        start(b);
        check(which + ": the city is founded at its founding month, on its map", g.getMonth() == Game.FOUNDING_MONTH && b.screen().equals(OpeningBench.mapScreen()));
        for (Dial d : DIALS) close(which + ": " + d.key() + " is on the city", d.now().applyAsDouble(policy(g)), want(d.key(), choice));
        check(which + ": \"Off every wage\" as step 2 showed it, " + shown + ", is the city's payslip share " + OpeningBench.pct2(policy(g).payslipShare(null)),
                shown.equals(OpeningBench.pct2(policy(g).payslipShare(null))));
        check(which + ": nothing is left staged on the policy screen", b.stagedKeys() == 0);

        // The same, on the PROMISES pages by the cards' own buttons, over the same founding made by the harness, not by the page.
        Game other = game("page-" + choice.toLowerCase(Locale.ROOT));
        OpeningBench p = bench(other, 1920, 1080);
        quietly(() -> { p.found(f); return null; });
        for (Dial d : DIALS) {
            double want = want(d.key(), choice);
            if (Math.abs(want - d.now().applyAsDouble(policy(other))) < 1e-12) continue;
            p.promises(d.page());
            p.stage(d.key(), want);
            p.action(d.set());
        }
        for (Dial d : DIALS) check(which + ": the PROMISES pages' own buttons set " + d.key() + " to what Start set, to the bit",
                d.now().applyAsDouble(policy(other)) == d.now().applyAsDouble(policy(g)), d.now().applyAsDouble(policy(other)) + " against " + d.now().applyAsDouble(policy(g)));
        sameCity(which + ": the city started with them, and the one given them on the PROMISES pages", g, other);

        quietly(() -> { b.month(); return null; });
        quietly(() -> { p.month(); return null; });
        for (Dial d : DIALS) close(which + ": " + d.key() + " stands after the first month", d.now().applyAsDouble(policy(g)), want(d.key(), choice));
        check(which + ": \"Off every wage\" is still the city's payslip share after the first month", shown.equals(OpeningBench.pct2(policy(g).payslipShare(null))));
        double paid = g.getEconomyManager().getPensionsPaid();
        check(String.format("%s: the first month paid its seniors the pension promised: $%.2f among %d people, $%.2f each", which, paid * 1000, g.getPopulationManager().getPopulation(),
                policy(g).pensionPerSenior() * 1000), paid > 0 && policy(g).pensionPerSenior() > 0 && g.getEconomyManager().getSeniors() > 0, "paid " + paid);
        sameCity("...and so after the first month", g, other);
        for (Dial d : DIALS) {
            b.promises(d.page());
            p.promises(d.page());
            List<String> mine = b.card(d.card()), theirs = p.card(d.card());
            String reading = d.reads(want(d.key(), choice));
            check(which + ": the Policy tab reads " + d.key() + " " + reading, mine.equals(theirs) && mine.stream().anyMatch(w -> w.startsWith(reading)), mine + " against " + theirs);
        }
        quietly(() -> { b.month(); return null; });
        quietly(() -> { p.month(); return null; });
        EconomyManager em = g.getEconomyManager();
        check(String.format("%s: the second month, its first payroll, took the pension contribution and the EI premium: $%.2f and $%.2f", which, em.getContributions() * 1000, em.getEiPremiums() * 1000),
                em.getContributions() > 0 && (choice.equals(GENEROUS) ? em.getEiPremiums() == 0 : em.getEiPremiums() > 0), em.getContributions() + " " + em.getEiPremiums());
        sameCity("...and after the second", g, other);
        b.close();
        p.close();
    }

    /* ----- 4 ----- */

    static void none() throws Exception {
        out.println("--- 4. all None: the founding as it was ---");
        Founding historical = Founding.defaults().withUnfitted(true);
        for (String how : new String[] {"Start pressed at once on None", "Start after choices were moved and put back to None", "Enter on None"}) {
            // The fixed foundings, made by the harness and made on the page by the same choices (REV-GLB1-B round 1, 18): the city founded is held to newGame() of
            // the one the harness built, so an option the page drops is a city that differs. Both foundings are 1900, with gold also tested after returning to None.
            for (Founding f : how.startsWith("Start after") ? List.of(historical, historical.withGold(true)) : List.of(historical)) {
                String which = how + (f.isOnGold() ? ", on gold" : "");
                Game g = game("none");
                OpeningBench b = bench(g, 1920, 1080);
                toStepTwo(b, f);
                switch (how) {
                    case "Start after choices were moved and put back to None" -> {
                        for (Question q : QUESTIONS) b.choose(q.name(), LEAN);
                        b.press(FINE);
                        b.dialStep("foodAssistance", "+", 1);
                        b.dialStep("foodAssistance", "−", 1);
                        check(which + ": Lean on all three is staged first", b.promises().size() == all(LEAN).values().stream().filter(v -> v > 0).count(), b.promises().toString());
                        for (Question q : QUESTIONS) b.choose(q.name(), NONE);
                        check(which + ": ...and back on None, nothing is staged and the figure is the founding's", b.promises().isEmpty() && OpeningBench.foundingShare().equals(b.offEveryWage()), b.promises().toString());
                        start(b);
                    }
                    case "Enter on None" -> {
                        quietly(() -> { b.key(KeyCode.ENTER); return null; });
                        check(which + ": the dive lands on the city's map", quietly(b::waitForCity));
                    }
                    default -> start(b);
                }
                Founding made = g.getFounding();
                check(which + ": the page founded what the harness asked: " + f.getCityName() + ", seeds " + f.getWorldSeed() + " and " + f.getPathSeed() + ", 1900",
                        made.getCityName().equals(f.getCityName()) && made.getWorldSeed() == f.getWorldSeed() && made.getPathSeed() == f.getPathSeed() && made.isUnfitted() == f.isUnfitted()
                                && made.isOnGold() == f.isOnGold() && made.getCash() == f.getCash() && made.getReserveUsd() == f.getReserveUsd(), made.getCityName() + " " + made.getWorldSeed() + " " + made.isUnfitted() + " " + made.isOnGold());
                Game plain = game("plain");
                quietly(() -> { plain.newGame(f); return null; });
                check(which + ": the city opens on its map, no promise, nothing staged, nothing decided", b.screen().equals(OpeningBench.mapScreen()) && nothingPromised(g) && b.stagedKeys() == 0
                        && g.getDecisions().size() == 0);
                sameCity(which + ": the city and newGame()'s with the founding the harness built", g, plain);
                for (int m = 1; m <= 2; m++) {
                    quietly(() -> { b.month(); return null; });
                    quietly(() -> { plain.toggleNextMonth(); return null; });
                    sameCity(which + ": ...and " + m + " on", g, plain);
                }
                b.close();
            }
        }
    }

    /* ----- 5 ----- */

    static void lastCity() throws Exception {
        out.println("--- 5. nothing of the last city ---");
        Game g = game("last");
        OpeningBench b = bench(g, 1920, 1080);
        toStepTwo(b);
        for (Question q : QUESTIONS) b.choose(q.name(), LEAN);
        start(b);
        quietly(() -> { for (int i = 0; i < 12; i++) b.month(); return null; });
        b.promises("Pensions");
        b.step(DIALS.get(1).card(), "+", 2);
        check("fixture: a year in, the last city's promises are in force and a dial is staged, unapplied", !nothingPromised(g) && b.stagedKeys() == 1);
        toStepTwo(b);
        for (Question q : QUESTIONS) check(q.name() + ": step 2 of the new founding opens on " + NONE, NONE.equals(b.chosen(q.name())), String.valueOf(b.chosen(q.name())));
        check("...nothing is staged and \"Off every wage\" is the founding policy's " + OpeningBench.foundingShare(), b.promises().isEmpty() && OpeningBench.foundingShare().equals(b.offEveryWage()), b.promises().toString());
        b.press(FINE);
        for (Dial d : DIALS) {
            OpeningBench.DialView v = b.dialView(d.key());
            check(d.key() + " reads nothing promised in Fine-tune", v.readShown().equals(d.reads(0)) && v.thumb() == 0 && v.tone().equals("plain"), v.toString());
        }
        start(b);
        check("started untouched, the new city promises nothing and has decided nothing", nothingPromised(g) && g.getDecisions().size() == 0 && b.stagedKeys() == 0);
        b.close();
    }

    /* ----- 8 ----- */

    /** Whether a card's words hold one that starts with this. */
    static boolean says(List<String> card, String starts) { return card.stream().anyMatch(w -> w.startsWith(starts)); }

    /** The words of a founded city's card that stand on a figure no month may have struck, on the Policy tab. */
    static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception {
        EconomyManager em = g.getEconomyManager();
        Unemployment u = g.getUnemployment();
        List<String> w = b.card(card);
        boolean paid = em.getWageBill() > 0;
        switch (card) {
            case "WHAT WORKERS PAY IN", "WHAT WORKERS PAY FOR EI" -> check(where + ", " + card + ": its figures stand against " + (paid ? "last month's payroll" : "no payroll, and it says so"),
                    says(w, "Against last month's payroll.") == paid && says(w, OpeningBench.noPayroll()) == !paid, w.toString());
            case "WHAT SENIORS RECEIVE" -> check(where + ", " + card + ": against " + (em.getSeniors() > 0 ? "today's seniors" : "no senior, and it says so"),
                    says(w, "Against today's number of seniors.") == em.getSeniors() > 0 && says(w, "No senior lives here yet") == !(em.getSeniors() > 0), w.toString());
            case "WHAT EI REPLACES" -> {
                boolean struck = u.getInsuredCap() > 0;
                double cap = struck ? u.getInsuredCap() : Unemployment.insuredCapAt(g.getUnskilledWage());
                String line = "Of the wage a claimant lost, up to the insured maximum of " + Money.moneyFull(cap) + " a month" + (struck ? "." : " at today's unskilled wage.");
                check(where + ", " + card + ": \"" + line + "\"", cap > 0 && w.contains(line), w.toString());
                check(where + ", " + card + ": against " + (u.onEi() > 0 ? "today's claimants" : "no claimant, and it says so"),
                        says(w, "Against today's claimants.") == u.onEi() > 0 && says(w, "Nobody is on EI") == !(u.onEi() > 0), w.toString());
            }
            default -> { }
        }
        if (card.equals("WHAT WORKERS PAY IN")) {
            boolean drawn = em.pensionsPaidUnder(policy(g)) > 0;
            check(where + ", " + card + ": \"Covered\" is " + (drawn ? "a share" : "of no pension paid, not 100%"), w.contains("no pension paid") == !drawn && (drawn || !w.contains("100%")), w.toString());
            double[] bars = b.covered();
            check(where + ", " + card + ": ...and its bars are " + (drawn ? "drawn to it" : "empty"), bars != null && (drawn ? bars[0] == PolicyPreview.pensionCoverageUnder(g, policy(g)) : bars[0] == 0 && bars[1] == 0),
                    Arrays.toString(bars));
        }
    }

    static void beforeTheFirstMonth() throws Exception {
        out.println("--- 8. before the first month ---");
        for (boolean unfitted : new boolean[] {false, true}) {
            String city = unfitted ? "the 1900 city" : "the city";
            Game g = game(unfitted ? "first1900" : "first");
            OpeningBench b = bench(g, 1920, 1080);
            found(b, Founding.defaults().withUnfitted(unfitted));
            EconomyManager em = g.getEconomyManager();
            Unemployment u = g.getUnemployment();
            check("fixture: " + city + " has no month behind it, nobody in it, no wage paid and no insured maximum struck", g.getMonth() == Game.FOUNDING_MONTH && em.getWageBill() == 0
                    && em.getSeniors() == 0 && u.onEi() == 0 && u.getInsuredCap() == 0 && g.getUnskilledWage() > 0);
            for (Dial d : DIALS) {
                b.promises(d.page());
                standsOn(city + " on the Policy tab", b, g, d.card());
            }
            b.promises("Out of work");
            check(city + " on the Policy tab: EI's cover card is insured to the same figure, at today's unskilled wage", b.says("Insured to, at today's unskilled wage")
                    && b.says(Money.moneyFull(Unemployment.insuredCapAt(g.getUnskilledWage())) + " a month"));
            b.promises("Health");
            check(city + " on the Policy tab: the health premium's card says there is no payroll either", b.says(OpeningBench.noPayroll()) && !b.says("Against this month's payroll."));
            // ...with a pension promised and a contribution, months on: each card turns to the month's own figure in the month that strikes it.
            policy(g).setContributionRate(.0595);
            policy(g).setPensionReplacement(.45);
            policy(g).setEiBenefitRate(Unemployment.DEFAULT_BENEFIT_RATE);
            boolean noWage = false, wage = false, pension = false;
            for (int m = 0; m < 6; m++) {
                quietly(() -> { b.month(); return null; });
                check(city + ", month " + g.getMonth() + ": the month's insured maximum is the rule's at its unskilled wage", u.getInsuredCap() > 0
                        && Math.abs(u.getInsuredCap() / Unemployment.insuredCapAt(g.getUnskilledWage()) - 1) < 1e-9, u.getInsuredCap() + " " + Unemployment.insuredCapAt(g.getUnskilledWage()));
                noWage |= em.getWageBill() <= 0;
                wage |= em.getWageBill() > 0;
                pension |= em.pensionsPaidUnder(policy(g)) > 0;
                for (Dial d : DIALS) {
                    b.promises(d.page());
                    standsOn(city + ", month " + g.getMonth(), b, g, d.card());
                }
                b.promises("Health");
                check(city + ", month " + g.getMonth() + ": the health premium's card, against " + (em.getWageBill() > 0 ? "this month's payroll" : "none"),
                        b.says(OpeningBench.noPayroll()) == !(em.getWageBill() > 0) && b.says("Against this month's payroll.") == em.getWageBill() > 0);
            }
            check("fixture: " + city + "'s months had one with no wage paid, one with a payroll and one with a pension to pay", noWage && wage && pension);
            b.close();
        }
    }

    /* ----- 6 ----- */

    static void saved() throws Exception {
        out.println("--- 6. saved before the first press, it plays on from the save to the bit ---");
        Path root = TempDirs.create("openingpolicies");
        int before = SaveFileCheck.fails;
        // A mix: pensions generous, EI lean, food assistance generous, so no two questions answer alike.
        Map<String, String> answers = new LinkedHashMap<>();
        answers.put("Pensions", GENEROUS);
        answers.put("EI", LEAN);
        answers.put("Food assistance", GENEROUS);
        for (boolean used : new boolean[] {false, true}) {
            Game live = game("save");
            OpeningBench b = bench(live, 1920, 1080);
            toStepTwo(b);
            for (Map.Entry<String, String> a : answers.entrySet()) b.choose(a.getKey(), a.getValue());
            start(b);
            b.close();
            Game twin = new Game(new GameFiles(root.resolve("twin" + used), root.resolve("no-legacy")));
            if (used) quietly(() -> { twin.newGame(Founding.defaults()); twin.simulateMonths(12); return null; });
            SaveFileCheck.handPlaysOn("opening-policies" + (used ? "-used" : ""), live, twin, true);
            for (Question q : QUESTIONS) {
                for (int i = 0; i < q.keys().size(); i++) {
                    String key = q.keys().get(i);
                    Dial d = DIALS.stream().filter(x -> x.key().equals(key)).findFirst().orElseThrow();
                    close(q.name() + " " + answers.get(q.name()) + ": " + key + " came back from the save, two months on", d.now().applyAsDouble(policy(twin)),
                            q.values(answers.get(q.name()))[i]);
                }
            }
        }
        savedQuote();
        fails += SaveFileCheck.fails - before;
    }

    /** CUR2. Unlike 60, this quote changes by one bit when reconstructed from its reciprocal. */
    static void savedQuote() throws Exception {
        double rate = 49;
        Game live = game("quote");
        quietly(() -> { live.newGame(Founding.defaults().withRate(rate)); return null; });
        check("the exact opening quote differs from the inverse of the unit",
                live.getForeignAccounts().getRate() == rate && 1 / live.getDenomination().getUnit() != rate);
        SaveFileCheck.handPlaysOn("opening-quote", live, game("quote-copy"));
    }

    /* ----- 7 ----- */

    static void fitsAndHoldsStill() throws Exception {
        out.println("--- 7. it fits and holds still ---");
        for (int[] size : new int[][] {{1280, 720}, {1920, 1080}}) {
            String at = size[0] + " x " + size[1];
            Game g = game("fit");
            OpeningBench b = bench(g, size[0], size[1]);
            toStepOne(b);
            double[] window = b.windowSize();
            check(at + ": the window is the size asked", Math.abs(window[0] - size[0]) < 1 && Math.abs(window[1] - size[1]) < 1, Arrays.toString(window));
            fits(at + ", step 1", b, window, NEXT);
            b.press(MORE);
            fits(at + ", step 1 with More options open", b, window, FEWER);
            // The own amounts open on the Standard figures, and the money named by hand: the fields' own words count (REV-GLB1-B round 1, 14).
            b.press("Set your own amounts");
            fits(at + ", step 1 with More options and the own amounts open, the Standard figures in their fields", b, window, FEWER);
            b.press("Name it yourself");
            fits(at + ", step 1 with the own amounts open and the money named by hand", b, window, FEWER);
            b.press("Name it after the city");
            b.press(FEWER);
            b.press(NEXT);
            fits(at + ", step 2", b, window, START);
            for (Question q : QUESTIONS) b.choose(q.name(), GENEROUS);
            fits(at + ", step 2 with Generous on all three", b, window, START);
            b.press(FINE);
            fits(at + ", step 2 with Fine-tune open", b, window, HIDE);
            b.close();
        }
    }

    /**
     * One state of the page held to the window: whole, inside it, with no room to scroll. And still under a redraw with nothing changed (REV-GLB1-B
     * round 1, 16): no node moved, made or lost, the control that had the focus keeps it, and the page as it stands is the page a fresh draw builds.
     */
    static void fits(String how, OpeningBench b, double[] window, String focused) throws Exception {
        List<double[]> panels = b.panelBoxes();
        boolean inside = !panels.isEmpty();
        for (double[] p : panels) inside &= p[0] >= 0 && p[1] >= 0 && p[0] + p[2] <= window[0] + .5 && p[1] + p[3] <= window[1] + .5;
        check(how + ": its " + panels.size() + " panel(s) stand inside the window", inside, panels.stream().map(p -> Arrays.toString(p)).toList().toString());
        check(how + ": every button stands inside the window", b.buttonsOutside().isEmpty(), b.buttonsOutside().toString());
        check(how + ": nothing scrolls", b.scrollRoom() < 1, b.scrollRoom() + " px over");
        check(how + ": nothing is cut short, past its panel or the window, or over other words", b.faults().isEmpty(), b.faults().toString());
        b.focus(focused);
        Object owner = b.focusOwner();
        fixture(how + ": \"" + focused + "\" has the focus", owner != null, "no node has it");
        SteadyBench.Shape was = b.shape();
        List<String> kept = b.drawn();
        b.redraw();
        SteadyBench.Diff d = SteadyBench.compare(was, b.shape());
        check(how + ": an unchanged redraw moves, makes and loses no node", d.moved.isEmpty() && d.made.isEmpty() && d.lost.isEmpty() && d.scrolled.isEmpty(),
                SteadyBench.Diff.few(d.moved) + SteadyBench.Diff.few(d.made) + SteadyBench.Diff.few(d.lost));
        List<String> again = b.drawn();
        check(how + ": ...and puts every word and box where it was", kept.equals(again), firstOff(kept, again));
        check(how + ": ...and the focus stays on the node that had it, \"" + focused + "\"", b.focusOwner() == owner, String.valueOf(b.focusOwner()));
        check(how + ": ...and takes nothing off the title layer and puts nothing on it: the globe stays", b.layerChanges() == 0, b.layerChanges() + " changes");
        b.redrawNew();
        List<String> fresh = b.drawn();
        check(how + ": the page kept is the page built new, every node, word and box as a fresh draw makes it", kept.equals(fresh), firstOff(kept, fresh));
    }

    /* ----- 9 ----- */

    static void onePreview() throws Exception {
        out.println("--- 9. one preview of everything staged ---");
        Game g = game("one");
        OpeningBench b = bench(g, 1920, 1080);
        toStepTwo(b);
        b.press(FINE);
        // The two payslip dials and two others, staged by Fine-tune's own steps: three of the contribution, two of the premium.
        Map<String, Double> together = new LinkedHashMap<>();
        together.put("contrib", 3 * OpeningBench.dialStep("contrib"));
        together.put("eiPremium", 2 * OpeningBench.dialStep("eiPremium"));
        together.put("pension", 4 * OpeningBench.dialStep("pension"));
        together.put("foodAssistance", 1 * OpeningBench.dialStep("foodAssistance"));
        for (Map.Entry<String, Double> e : together.entrySet()) b.dialStep(e.getKey(), "+", (int) Math.round(e.getValue() / OpeningBench.dialStep(e.getKey())));
        double both = OpeningBench.shareWith(together), contribAlone = OpeningBench.shareWith(Map.of("contrib", together.get("contrib"))),
                premiumAlone = OpeningBench.shareWith(Map.of("eiPremium", together.get("eiPremium")));
        String founding = OpeningBench.foundingShare();
        check("fixture: both payslip dials staged (" + b.staged() + "), and together " + OpeningBench.pct2(both) + " is what neither is alone: "
                + OpeningBench.pct2(contribAlone) + " and " + OpeningBench.pct2(premiumAlone) + ", from the founding's " + founding,
                b.promises().size() == together.size() && !OpeningBench.pct2(both).equals(OpeningBench.pct2(contribAlone)) && !OpeningBench.pct2(both).equals(OpeningBench.pct2(premiumAlone))
                        && !OpeningBench.pct2(contribAlone).equals(founding) && !OpeningBench.pct2(premiumAlone).equals(founding));
        check("\"Off every wage\" is the payslip share of every staged dial together, " + OpeningBench.pct2(both), OpeningBench.pct2(both).equals(b.offEveryWage()), b.offEveryWage());
        check("...the page's own preview says the same, and neither dial's move alone", OpeningBench.pct2(b.preview()).equals(b.offEveryWage())
                && !OpeningBench.pct2(contribAlone).equals(b.offEveryWage()) && !OpeningBench.pct2(premiumAlone).equals(b.offEveryWage()), OpeningBench.pct2(b.preview()));
        // ...against the policy as a city holds it: the founding's, with the same four set by the setters.
        TaxPolicy hand = new TaxPolicy();
        hand.openAtFounding();
        hand.setContributionRate(together.get("contrib"));
        hand.setEiPremiumRate(together.get("eiPremium"));
        hand.setPensionReplacement(together.get("pension"));
        hand.setFoodAssistance(together.get("foodAssistance"));
        check("...and it is the payslip a policy with those four set by hand has: " + OpeningBench.pct2(hand.payslipShare(null)), OpeningBench.pct2(hand.payslipShare(null)).equals(b.offEveryWage()));

        // Four rates no question has, Fine-tune's alone, started with no choice pressed over them (REV-GLB1-B round 1, 19): they are what the city has.
        Game h = game("custom");
        OpeningBench c = bench(h, 1920, 1080);
        toStepTwo(c);
        c.press(FINE);
        for (Map.Entry<String, Double> e : together.entrySet()) c.dialStep(e.getKey(), "+", (int) Math.round(e.getValue() / OpeningBench.dialStep(e.getKey())));
        Map<String, Double> custom = c.promises();
        boolean noneLit = true;
        for (Question q : QUESTIONS) noneLit &= !LEAN.equals(c.chosen(q.name())) && !GENEROUS.equals(c.chosen(q.name())) && !NONE.equals(c.chosen(q.name()));
        check("fixture: the four rates are in no question's table, so no question is lit (" + custom + ")", custom.size() == together.size() && noneLit);
        String customShare = c.offEveryWage();
        start(c);
        for (Dial d : DIALS) {
            if (!custom.containsKey(d.key())) continue;
            check("started over Fine-tune's own " + d.key() + " " + d.reads(custom.get(d.key())) + ", no choice pressed: the city has exactly that", d.now().applyAsDouble(policy(h)) == custom.get(d.key()), d.now().applyAsDouble(policy(h)) + " against " + custom.get(d.key()));
        }
        check("...and pays " + customShare + " off every wage, as step 2 showed", customShare.equals(OpeningBench.pct2(policy(h).payslipShare(null))), OpeningBench.pct2(policy(h).payslipShare(null)));
        c.close();

        // The questions say it as the dials do: Lean on pensions, then on EI too.
        for (Question q : QUESTIONS) b.choose(q.name(), NONE);
        check("fixture: every question put back on " + NONE + ", nothing is staged and the figure is the founding's", b.promises().isEmpty() && founding.equals(b.offEveryWage()), b.offEveryWage());
        b.choose("Pensions", LEAN);
        double pensionsAlone = OpeningBench.shareWith(Map.of("contrib", want("contrib", LEAN), "pension", want("pension", LEAN)));
        check("Lean on pensions alone: \"Off every wage\" is " + OpeningBench.pct2(pensionsAlone), OpeningBench.pct2(pensionsAlone).equals(b.offEveryWage()), b.offEveryWage());
        b.choose("EI", LEAN);
        Map<String, Double> leanBoth = new LinkedHashMap<>(all(LEAN));
        leanBoth.remove("foodAssistance");
        double bothLean = OpeningBench.shareWith(leanBoth);
        check("...with Lean on EI too it is both together, " + OpeningBench.pct2(bothLean) + ", not pensions' " + OpeningBench.pct2(pensionsAlone),
                OpeningBench.pct2(bothLean).equals(b.offEveryWage()) && !OpeningBench.pct2(bothLean).equals(OpeningBench.pct2(pensionsAlone)), b.offEveryWage());
        String shown = b.offEveryWage();
        start(b);
        check("the city started on them pays exactly that off every wage: " + OpeningBench.pct2(policy(g).payslipShare(null)), shown.equals(OpeningBench.pct2(policy(g).payslipShare(null))));
        b.close();
    }

    /* ----- 10 ----- */

    /** The place a seed picks on the Earth, as Random does it: where the spot must be once Random's answer lands. */
    static EarthData.Place seedsPlace(String seed) {
        return EarthSite.randomPlace(EarthSite.gameData().reader(), EarthData.EARTH_2, Long.parseLong(seed));
    }

    static boolean at(double[] spot, EarthData.Place p) {
        return Math.abs(spot[0] - p.lat()) < 1e-6 && Math.abs(Math.IEEEremainder(spot[1] - p.lon(), 360)) < 1e-6;
    }

    static void theCityShown() throws Exception {
        out.println("--- 10. the city founded is the one shown ---");
        Game g = game("shown");
        OpeningBench b = bench(g, 1280, 720);
        String cityBefore = g.getCityName(), foundingBefore = signature(g), founding = OpeningBench.foundingScreen();
        toStepTwo(b);
        double[] spot = b.spot();

        // 1: step 2 locks the place.
        fixture("a click is made on the globe at step 2", b.clickGlobe(80, 0), "the globe never stood still with the spot in its picture");
        check("a click on the globe at step 2 changes nothing: the spot is the one Next went on with", Arrays.equals(spot, b.spot()), Arrays.toString(spot) + " -> " + Arrays.toString(b.spot()));
        b.press(BACK);
        fixture("a click is made on the globe at step 1", b.clickGlobe(80, 0), "the globe never stood still with the spot in its picture");
        check("Back gives the globe back: a click at step 1 picks the spot it lands on", !Arrays.equals(spot, b.spot()), Arrays.toString(b.spot()));

        // 3: the search.
        b.press("Random");
        fixture("Random's spot is measured and Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());
        b.typeSearch("zzqxj");
        check("a search with no match says \"No place found.\" and leaves Next off", b.words().contains("No place found.") && !b.enabled(NEXT), b.words().toString() + " " + b.enabled(NEXT));
        b.typeSearch("");
        check("the search emptied again, the spot's lines and Next are back", b.enabled(NEXT) && !b.words().contains("No place found."), b.words().toString());
        b.typeSearch("zz");
        b.press("Random");
        fixture("Random's second spot is measured and Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());
        check("Random empties the search: the spot it picked is what shows, not a query over it", b.searchShown().isEmpty(), "\"" + b.searchShown() + "\"");
        b.typeSearch("zz");
        double[] beforeClick = b.spot();
        fixture("a click is made on the globe with a search typed", b.clickGlobe(80, 0), "the globe never stood still with the spot in its picture");
        check("a click on the globe empties the search and picks the spot", b.searchShown().isEmpty() && !Arrays.equals(beforeClick, b.spot()), "\"" + b.searchShown() + "\" " + Arrays.toString(b.spot()));

        // 8: Random empties the spot until its answer, so a redraw before it lands asks for nothing.
        b.press("Random");
        fixture("Random's third spot is measured and Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());
        b.holdAnswers(true);
        b.press("Random");
        fixture("Random's answer is on its way", b.until(WAIT_MS, () -> b.held() > 0), "held " + b.held());
        String seed = b.worldSeed();
        b.chooseMoney(Founding.Preset.WEALTHY);
        b.holdAnswers(false);
        b.releaseHeld();
        EarthData.Place picks = seedsPlace(seed);
        check("a redraw of the page while Random's answer is out leaves it its place: the spot is the one the seed " + seed + " picks, " + picks.name().trim(),
                b.spotChosen() && at(b.spot(), picks), Arrays.toString(b.spot()));
        fixture("the spot is measured and Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());

        // 6: a spot picked in the dive, as a late answer or a search's hit picks one, moves nothing and does not cancel the landing.
        b.press(NEXT);
        fixture("Next opens step 2", b.step() == 2, b.words().toString());
        double[] shown = b.spot();
        quietly(() -> { b.startAndPick(START, shown[0] + 1, shown[1] + 1); return null; });
        boolean landed = b.until(30_000, () -> b.screen().equals(OpeningBench.mapScreen()));
        check("a spot picked in the dive neither moves it nor cancels it: the city is founded on the spot shown at Start",
                landed && Math.abs(g.getFounding().getEarthLat() - shown[0]) < 1e-3, b.screen() + " " + signature(g) + " against " + Arrays.toString(shown));
        check("Start the city on step 2 starts a 1900 city", g.foundedUnfitted());

        // 6 and 9: the dive locks the page, and a landing behind the quit question founds nothing.
        toStepTwo(b);
        String cityNow = g.getCityName(), foundingNow = signature(g);
        b.holdAnswers(true);
        b.press(START);
        fixture("the dive is made and its landing is held", b.until(WAIT_MS, () -> b.held() > 0), "held " + b.held());
        check("the dive locks the whole panel: nothing on it can be used", b.usable().isEmpty(), b.usable().toString());
        b.askQuit();
        b.holdAnswers(false);
        b.releaseHeld();
        check("a landing that finds the quit question up founds nothing: the founding page stays and the city is the one before",
                b.screen().equals(founding) && unfounded(g, cityNow, foundingNow), b.screen() + " " + signature(g));
        if (b.screen().equals(founding)) {
            check("...and the page is unlocked: Back is lit again", b.enabled(BACK) && !b.diving(), b.buttons().toString());
            quietly(() -> { b.press(START); return null; });
            check("Start with the question up begins no dive", !b.diving() && !b.flying() && unfounded(g, cityNow, foundingNow), b.screen() + " diving " + b.diving());
            b.answerQuit();
        }

        // 2: a pending Earth lookup is neither world.
        b.toMenu();
        b.holdAnswers(true);
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);
        fixture("New city opens the founding page, its Earth lookup held", b.screen().equals(founding) && !b.earthKnown(), b.screen());
        b.typeName("Ashford");
        check("while the Earth's data is being looked for, Next is off", !b.enabled(NEXT), b.buttons().toString());
        b.key(KeyCode.ENTER);
        check("...and Enter does not go on with a name typed: step 1 stands", b.step() == 1, "step " + b.step());
        b.holdAnswers(false);
        b.releaseHeld();
        check("the lookup lands on the Earth with step 1 where it was, and Next off until a spot is picked", b.earthKnown() && b.onEarth() && b.step() == 1 && !b.enabled(NEXT),
                b.earthKnown() + " " + b.onEarth() + " step " + b.step());

        // 7: work for a card that was left lands on nothing.
        if (b.step() == 2) b.press(BACK);   // (a page that went on with its lookup out is the red above; the case goes on from step 1)
        b.holdAnswers(true);
        b.press("Random");
        fixture("Random's answer is on its way from this visit", b.until(WAIT_MS, () -> b.held() > 0), "held " + b.held());
        b.toMenu();
        b.holdAnswers(false);
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);
        fixture("the next visit's page is up on the Earth", b.screen().equals(founding) && b.until(WAIT_MS, b::earthKnown) && b.onEarth(), b.screen());
        String named = b.nameShown();
        b.releaseHeld();
        check("a Random for a card that was left picks no spot for the next city", !b.spotChosen(), Arrays.toString(b.spot()));
        check("...and names nothing: the name field is what it was", b.nameShown().equals(named), named + " -> " + b.nameShown());

        // 5: the Where line says the seed the field holds.
        b.press(MORE);
        b.press("Generated");
        b.typeSeed("123456789");
        check("on a generated world the Where line follows the seed typed", b.words().contains(String.format("A generated world, seed %,d.", 123456789L)), b.words().toString());
        openingMoney(b, g);
        b.close();
    }

    /* ----- 11 ----- */

    /** CUR2 on section 10's window. Hold a real quick-start answer through the seed edit. */
    static void openingMoney(OpeningBench b, Game g) throws Exception {
        out.println("--- the founding quote follows the place until edited ---");
        check("Generated starts at par", b.choices().getRate() == ForeignAccounts.OPENING_RATE);
        b.press("Earth");
        b.holdAnswers(true);
        b.quickStart();
        fixture("the quick start owes the page a spot", b.says("Choosing a place…")
                && b.until(WAIT_MS, () -> b.held() > 0), b.words().toString());
        b.typeSeed("1234");
        b.holdAnswers(false);
        b.releaseHeld();
        check("a new seed clears the old choice and its progress line", !b.spotChosen() && !b.says("Choosing a place…"));
        b.press(FEWER);
        search(b, "Bogota");
        Founding peso = b.choices();
        double cop = FoundingMoney.at("Colombia", peso.getEarthLat(), peso.getEarthLon()).rate();
        check("Bogota shows its own peso at Colombia's rate", peso.getRate() == cop
                && peso.getCurrency().name().equals("Bogota peso") && peso.getCurrency().code().equals("BOG")
                && peso.getCurrency().qualifiedSymbol().equals("B$") && b.says("BOG")
                && b.moneyText("currencyRate").equals(String.format(java.util.Locale.US, "%,.0f", cop)));
        b.press(MORE);
        b.press("Name it yourself");
        search(b, "Ottawa");
        Founding cad = b.choices();
        check("even with the fields open, Ottawa follows Canada until edited", cad.getRate() != cop
                && cad.getRate() == FoundingMoney.at("Canada", cad.getEarthLat(), cad.getEarthLon()).rate()
                && b.moneyText("currencyName").equals("Ottawa dollar") && b.moneyText("currencyCode").equals("OTT"));
        search(b, "Bogota");
        b.typeMoney("currencyRate", "0");
        check("zero blocks Next", !b.enabled(NEXT));
        b.typeMoney("currencyRate", "60");
        search(b, "Ottawa");
        check("an edited rate keeps the whole peso after a move", b.choices().getRate() == 60
                && b.choices().getCurrency().equals(peso.getCurrency()) && b.moneyText("currencyRate").equals("60"));
        b.typeMoney("currencyCode", "COP");
        check("a reserved code falls back to the city's code in both the field and the choice",
                b.moneyText("currencyCode").equals("OTT") && b.choices().getCurrency().code().equals("OTT"));
        b.typeMoney("currencyName", "crown");
        b.typeMoney("currencySign", "kr");
        search(b, "Bogota");
        check("manual name and sign survive a move", b.choices().getCurrency().equals(Currency.typed("crown", "OTT", "kr", false)));
        b.press("Currency table");
        fits("the currency table", b, b.windowSize(), "‹ More options");
        b.typeMoney("currencySearch", "JPY");
        b.press(b.buttons().stream().filter(s -> s.startsWith("Japan ")).findFirst().orElseThrow());
        Founding yen = b.choices();
        search(b, "Ottawa");
        check("the table picks Japan's quote and keeps it on a move",
                yen.getCurrency().name().equals("Bogota yen") && yen.getCurrency().symbol().equals("¥")
                && yen.getRate() == FoundingMoney.at("Japan", 35.7, 139.7).rate()
                && b.choices().getRate() == yen.getRate() && b.choices().getCurrency().equals(yen.getCurrency()));
        b.press("Dollar 1:1");
        search(b, "Bogota");
        check("one click restores the local dollar and keeps par on a move",
                b.choices().getRate() == ForeignAccounts.OPENING_RATE && b.choices().getCurrency().name().endsWith(" dollar"));
        b.press(FEWER);
        b.typeMoney("currencyRate", ".5");
        b.focusField("rateField");
        b.key(KeyCode.ENTER);
        fixture("Enter takes the visible sub-dollar quote", b.step() == 2, b.words().toString());
        start(b);
        check("the city opens at that quote", g.getForeignAccounts().getRate() == .5
                && g.getCash() == Founding.Preset.STANDARD.cash() * .5);
        earlyMoney(b);
        b.picture();
        check("the picture city has a name and Start is enabled", !b.choices().getCityName().isBlank() && b.enabled(START));
    }

    /** A rate or table choice before the first place must stick to its first name. */
    static void earlyMoney(OpeningBench b) throws Exception {
        for (boolean table : new boolean[] { false, true }) {
            unnamedCity(b);
            b.holdAnswers(true);
            try {
                b.quickStart();
                fixture("quick start's answer is waiting for the unnamed city",
                        b.until(WAIT_MS, () -> b.held() == 1) && !b.spotChosen() && b.nameShown().isBlank(), b.words().toString());
                editEarlyMoney(b, table);
                b.releaseHeld();
                // A successful quick start brings the measured card itself. A fallback would need a second answer.
                fixture("quick start supplied the first name and card", b.spotChosen() && !b.nameShown().isBlank()
                        && b.enabled(NEXT) && b.held() == 0, b.words().toString());
            } finally {
                b.holdAnswers(false);
            }
            Founding quick = b.choices();
            String next = quick.getCurrency().code().equals("BOG") ? "Ottawa" : "Bogota";
            search(b, next);
            Founding moved = b.choices();
            check("quick start keeps the " + (table ? "yen choice" : "edited rate") + " and first currency on a move",
                    quick.getCurrency().code().equals(Currency.deriveCode(quick.getCityName()))
                            && (table ? quick.getCurrency().name().endsWith(" yen") : quick.getRate() == 60)
                            && moved.getCityName().equals(next) && moved.getCurrency().equals(quick.getCurrency())
                            && moved.getRate() == quick.getRate(), quick.getCurrency() + " -> " + moved.getCurrency());

            unnamedCity(b);
            editEarlyMoney(b, table);
            search(b, "Bogota");
            Founding first = b.choices();
            search(b, "Ottawa");
            check("before naming, " + (table ? "picking yen" : "editing the rate") + " keeps the first currency",
                    first.getCurrency().code().equals("BOG") && b.choices().getCurrency().equals(first.getCurrency())
                            && (table ? first.getCurrency().plural().equals("Bogota yen") : first.getRate() == 60)
                            && b.choices().getRate() == first.getRate() && b.nameShown().equals("Ottawa"));
            if (table) {
                b.press("Name it yourself");
                b.typeMoney("currencyCode", "QZX");
                check("a new code keeps the plural yen", b.choices().getCurrency().plural().equals(first.getCurrency().plural()));
                b.typeMoney("currencySign", "Y");
                check("a new sign keeps the plural yen", b.choices().getCurrency().plural().equals(first.getCurrency().plural()));
            } else {
                b.press("Set your own amounts");
                b.typeTreasury("2");
                check("two million US dollars show 120 million locally", b.words().stream().anyMatch(s -> s.equals("Treasury B$120M")),
                        b.words().stream().filter(s -> s.contains("Treasury")).toList().toString());
                b.typeMoney("currencyRate", "0");
                List<String> amounts = b.words().stream().filter(s -> s.startsWith("Treasury ")).toList();
                // Insane says "nothing". Each funded preset and the custom quote has a treasury.
                check("no treasury is priced at par on a bad quote", !b.enabled(NEXT)
                        && amounts.size() == Founding.Preset.values().length - 1
                        && amounts.stream().allMatch(s -> s.startsWith("Treasury —")), amounts.toString());
                b.typeMoney("currencyRate", "60");
                fits("custom local treasury", b, b.windowSize(), FEWER);
            }
            b.press("Currency table");
            if (table) {
                b.typeMoney("currencySearch", "CAD");
                b.focusMoney("currencySearch");
                b.key(KeyCode.ENTER);
                check("Enter takes the table search's first match", b.choices().getRate() == FoundingMoney.at("Canada", 45, -75).rate()
                        && b.step() == 1 && b.hasButton("Currency table"));
                b.press("Currency table");
            }
            b.typeSearch("Tokyo");
            b.focusField("searchField");
            b.key(KeyCode.ENTER);
            check("Enter still picks a place with the currency table open",
                    b.nameShown().equals("Tokyo") && b.searchShown().isBlank() && b.step() == 1);
            b.toMenu();
            check("leaving the open table releases the founding controls", b.releasedFoundingPage());
        }
    }

    static void unnamedCity(OpeningBench b) throws Exception {
        b.toMenu();
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);
        fixture("an unnamed Earth city", b.until(WAIT_MS, b::earthKnown) && b.nameShown().isBlank(), b.nameShown());
        b.press(MORE);
    }

    static void editEarlyMoney(OpeningBench b, boolean table) throws Exception {
        if (table) {
            b.press("Currency table");
            b.typeMoney("currencySearch", "JPY");
            String japan = b.buttons().stream().filter(s -> s.startsWith("Japan ")).findFirst().orElseThrow();
            b.focus(japan);
            b.key(KeyCode.ENTER);
            check("Enter picks the focused currency row", !b.hasButton(japan) && b.step() == 1);
            if (b.hasButton(japan)) b.press(japan);
        } else b.typeMoney("currencyRate", "60");
    }

    static void search(OpeningBench b, String place) throws Exception {
        b.typeSearch(place);
        b.press(b.buttons().stream().filter(s -> s.startsWith(place + " ")).findFirst().orElseThrow());
        fixture(place + " measured", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.words().toString());
    }

    /** One case of the section: a fixture or a press that cannot be made stops that case only, as a FAIL line, and the next case goes on. */
    static void caseOf(String name, Callable<Void> c) throws Exception {
        try {
            c.call();
        } catch (IllegalStateException | java.util.concurrent.ExecutionException e) {
            check(name + ": the case stopped", false, String.valueOf(e.getMessage()));
        }
    }

    static void keysAndTheThumb() throws Exception {
        out.println("--- 11. the keys and the thumb: P does nothing on step 2 or in the dive, Enter founds what the reading shows, the window's fence alone holds repeats ---");
        Game g = game("keys");
        OpeningBench b = bench(g, 1280, 720);
        String founding = OpeningBench.foundingScreen();

        // 11: P is the main screen's on step 1, as it is everywhere, and nothing on step 2.
        caseOf("P on step 1", () -> {
            toStepOne(b);
            b.focus(NEXT);
            b.key(KeyCode.P);
            check("P on step 1 is the main screen's, as it always was: the main screen shows", b.screen().equals(OpeningBench.mainMenu()), b.screen());
            return null;
        });
        caseOf("P on step 2", () -> {
            int month = g.getMonth();
            toStepTwo(b);
            b.focus(START);
            b.key(KeyCode.P);
            check("P opens no menu over step 2: the page and its step stand", b.screen().equals(founding) && b.step() == 2, b.screen() + " step " + b.step());
            b.press(FINE);
            b.focus(HIDE);
            b.key(KeyCode.P);
            check("...nor with Fine-tune open: the dials are still beside step 2", b.screen().equals(founding) && b.step() == 2 && b.hasButton(HIDE), b.screen() + " step " + b.step());
            b.clock(true);
            Thread.sleep(CLOCK_MS);
            b.clock(false);
            check("the clock, running, plays no month under step 2 in " + CLOCK_MS / 1000 + " s", g.getMonth() == month && b.screen().equals(founding), g.getMonth() + " against " + month + " on " + b.screen());
            return null;
        });
        caseOf("P in the dive", () -> {
            toStepTwo(b);
            b.focus(START);
            b.holdAnswers(true);
            b.press(START);
            fixture("the dive is made and its landing is held", b.until(WAIT_MS, () -> b.held() > 0), "held " + b.held());
            int month = g.getMonth();
            b.key(KeyCode.P);
            check("P does nothing in the dive: the page stands and the dive goes on", b.screen().equals(founding) && b.diving(), b.screen() + " diving " + b.diving());
            b.clock(true);
            Thread.sleep(CLOCK_MS);
            b.clock(false);
            check("the clock, running, plays no month under the dive in " + CLOCK_MS / 1000 + " s", g.getMonth() == month, g.getMonth() + " against " + month);
            b.holdAnswers(false);
            quietly(() -> { b.releaseHeld(); return null; });
            check("...and the dive lands on its map: P did not abort it", b.until(30_000, () -> b.screen().equals(OpeningBench.mapScreen())), b.screen());
            return null;
        });

        // 4: what the reading shows is what is staged when the page goes on, thumb held or not.
        caseOf("Enter with a thumb held", () -> {
            toStepTwo(b);
            b.press(FINE);
            b.drag("contrib", .03);
            fixture("the thumb is held at " + OpeningBench.reads("contrib", .03) + " and its reading says so", b.dialView("contrib").readShown().equals(OpeningBench.reads("contrib", .03)),
                    b.dialView("contrib").readShown());
            b.press(BACK);
            b.press(NEXT);
            check("Back with the thumb held keeps the rate its reading showed: the contribution is staged at " + OpeningBench.reads("contrib", .03),
                    Math.abs(b.promises().getOrDefault("contrib", 0.0) - .03) < 1e-9, b.promises().toString());
            b.press(FINE);
            b.drag("foodAssistance", .45);
            fixture("the thumb is held at " + OpeningBench.reads("foodAssistance", .45) + " and its reading says so", b.dialView("foodAssistance").readShown().equals(OpeningBench.reads("foodAssistance", .45)),
                    b.dialView("foodAssistance").readShown());
            quietly(() -> { b.key(KeyCode.ENTER); return null; });
            boolean landed = b.until(30_000, () -> b.screen().equals(OpeningBench.mapScreen()));
            check("Enter with the thumb held founds the rate its reading showed: food assistance " + OpeningBench.reads("foodAssistance", .45),
                    landed && Math.abs(policy(g).getFoodAssistance() - .45) < 1e-9, b.screen() + " " + policy(g).getFoodAssistance());
            check("...and the contribution Back kept: " + OpeningBench.reads("contrib", .03), landed && Math.abs(policy(g).getContributionRate() - .03) < 1e-9, String.valueOf(policy(g).getContributionRate()));
            return null;
        });
        // 4 (round 2): what the panel shows with a thumb held is what the city charges: the question's light and "Off every wage" follow the thumb.
        caseOf("the figure shown with a thumb held", () -> {
            toStepTwo(b);
            fixture("step 2 opens on " + NONE + ", nothing staged, \"Off every wage\" the founding's " + OpeningBench.foundingShare(),
                    NONE.equals(b.chosen("Pensions")) && b.promises().isEmpty() && OpeningBench.foundingShare().equals(b.offEveryWage()),
                    b.chosen("Pensions") + " " + b.promises() + " " + b.offEveryWage());
            b.press(FINE);
            b.drag("contrib", .03);
            String shown = b.offEveryWage(), lit = b.chosen("Pensions");
            check("with the contribution's thumb held at " + OpeningBench.reads("contrib", .03) + ", no answer to Pensions is lit: the dials are off every answer",
                    lit == null, String.valueOf(lit));
            check("...and \"Off every wage\" has moved with the thumb, off the founding's " + OpeningBench.foundingShare(), !OpeningBench.foundingShare().equals(shown), shown);
            quietly(() -> { b.key(KeyCode.ENTER); return null; });
            boolean landed = b.until(30_000, () -> b.screen().equals(OpeningBench.mapScreen()));
            String charged = OpeningBench.pct2(policy(g).payslipShare(null));
            check("Enter with the thumb held: the city's payslip loses " + charged + ", the figure the panel showed", landed && charged.equals(shown),
                    shown + " shown, " + charged + " charged, on " + b.screen());
            return null;
        });

        // 20: the window's fence alone holds a key's repeats, and only while it is up.
        caseOf("the fence let down", () -> {
            toStepOne(b);
            b.keyDown(KeyCode.ENTER);
            fixture("Enter goes on to step 2 and is still down", b.step() == 2, "step " + b.step());
            b.letFenceDown();
            quietly(() -> { b.keyDown(KeyCode.ENTER); return null; });
            check("with the window's fence let down, the next Enter is the page's own and starts the city: the page keeps no fence of its own",
                    b.until(5000, () -> b.diving() || b.screen().equals(OpeningBench.mapScreen())), b.screen() + " step " + b.step() + " diving " + b.diving());
            b.keyUp(KeyCode.ENTER);
            b.until(30_000, () -> b.screen().equals(OpeningBench.mapScreen()));
            return null;
        });
        b.close();
    }

    /* ----- 12 ----- */

    /** Whether two places (latitude, longitude in degrees) are the same to a metre. */
    static boolean sameGround(double[] a, double[] b) {
        return a != null && b != null && Math.abs(a[0] - b[0]) < 1e-6 && Math.abs(Math.IEEEremainder(a[1] - b[1], 360)) < 1e-6;
    }

    /** Whether two scales (km a pixel) are one, to a millionth. */
    static boolean sameScale(double a, double b) { return Math.abs(a - b) <= 1e-6 * Math.max(Math.abs(a), Math.abs(b)); }

    /** Whether the globe's picture on show was drawn on the Earth world of a seed round a spot: the world the page names for a view centred on its spot. */
    static boolean drawnOn(OpeningBench b, long seed, double[] spot) throws Exception {
        World.Key k = b.globeKey();
        return k != null && k.earth() && k.seed() == seed && Math.abs(k.lat() - spot[0]) < 1e-6 && Math.abs(Math.IEEEremainder(k.lon() - spot[1], 360)) < 1e-6;
    }

    /** More options open, where the world's seed is. */
    static void moreOpen(OpeningBench b) throws Exception {
        if (!b.hasButton(FEWER)) b.press(MORE);
        fixture("More options is open", b.hasButton(FEWER), b.buttons().toString());
    }

    /** The founding page just opened, no spot picked: the globe as the page leaves it, wide. */
    static void toTheGlobe(OpeningBench b) throws Exception {
        b.toMenu();
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);
        fixture("New city opens the founding page on the Earth", b.screen().equals(OpeningBench.foundingScreen()) && b.until(WAIT_MS, b::earthKnown) && b.onEarth(), b.screen());
    }

    static void theGlobe() throws Exception {
        out.println("--- 12. the founding globe: its ground follows the seed, a click picks only what is seen, + and - zoom ---");
        Game g = game("globe");
        OpeningBench b = bench(g, 1280, 720);

        // 5: the close ground is the new seed's.
        caseOf("a seed typed on the Earth", () -> {
            toStepOne(b);
            double[] spot = b.spot();
            fixture("the globe's picture is drawn on the spot's own world, with the seed the page holds, " + b.worldSeed(),
                    b.globeStill() && b.until(WAIT_MS, () -> drawnOn(b, Long.parseLong(b.worldSeed()), spot)), String.valueOf(b.globeKey()));
            moreOpen(b);
            b.typeSeed("123456789");
            check("a seed typed on the Earth repaints the ground close to the spot: the picture on show is drawn on the world of seed 123456789",
                    b.until(15_000, () -> drawnOn(b, 123456789L, spot)), String.valueOf(b.globeKey()));
            b.press("Random");
            fixture("Random's spot is measured and Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());
            check("Random's new seed and spot are drawn too: the picture on show is the world of the seed " + b.worldSeed() + " round the new spot",
                    b.until(WAIT_MS, () -> drawnOn(b, Long.parseLong(b.worldSeed()), b.spot())), String.valueOf(b.globeKey()));
            return null;
        });
        caseOf("a seed typed on a generated world", () -> {
            toStepOne(b);
            double[] spot = b.spot();
            fixture("the globe's picture is drawn on the spot's own world, with the seed the page holds, " + b.worldSeed(),
                    b.globeStill() && b.until(WAIT_MS, () -> drawnOn(b, Long.parseLong(b.worldSeed()), spot)), String.valueOf(b.globeKey()));
            moreOpen(b);
            b.press("Generated");
            fixture("the page is on a generated world, and the globe still has its spot", !b.onEarth() && b.spotChosen(), "earth " + b.onEarth());
            b.typeSeed("987654321");
            check("a seed typed on a generated world repaints the ground close to the spot: the picture on show is drawn on the world of seed 987654321",
                    b.until(15_000, () -> drawnOn(b, 987654321L, spot)), String.valueOf(b.globeKey()));
            return null;
        });

        // 10: a click picks what the picture on show has there, and nothing else.
        caseOf("a click left of the picture", () -> {
            toStepOne(b);
            double[] spot = b.spot();
            fixture("the globe is close, " + OpeningBench.pickedKm() + " km a pixel, and still", b.globeStill() && b.globeKm() <= OpeningBench.pickedKm() + 1e-9, "km a pixel " + b.globeKm());
            fixture("a click is made left of the picture", b.clickGlobeImage(-40, 300), "the globe never stood still with the spot in its picture");
            check("a click left of the globe's picture picks nothing: the ground there is not on show, and the spot is the one it was", Arrays.equals(spot, b.spot()),
                    Arrays.toString(spot) + " -> " + Arrays.toString(b.spot()));
            fixture("a click is made inside the picture", b.clickGlobe(80, 0), "the globe never stood still with the spot in its picture");
            check("...and a click inside it picks, as it did", !Arrays.equals(spot, b.spot()), Arrays.toString(b.spot()));
            return null;
        });
        caseOf("a click after the window grew", () -> {
            toStepOne(b);
            double[] want = b.resizeGlobeAndClick(1.25, .3, .3);
            fixture("the globe was still and a click was made in the turn it was made larger", want != null, "the globe never stood still with the spot in its picture");
            check("a click made after the window grew, before the picture is drawn again, lands on the ground the picture on show has there, " + Arrays.toString(want),
                    sameGround(b.spot(), want), "the spot is " + Arrays.toString(b.spot()));
            return null;
        });

        // 12: + and - on the founding globe, and the keys.
        caseOf("the zoom buttons", () -> {
            b.toMenu();
            check("the main screen's globe has no zoom button: its picture is as it was", b.zoomButtonsShown() == 0, "buttons " + b.zoomButtonsShown());
            toStepOne(b);
            check("the founding globe has a + and a - button", b.hasZoomButton("+") && b.hasZoomButton("-"), "buttons " + b.zoomButtonsShown());
            check("...with the tooltips main's had: \"Closer\" and \"Wider\"", "Closer".equals(b.zoomTip("+")) && "Wider".equals(b.zoomTip("-")), b.zoomTip("+") + " " + b.zoomTip("-"));
            if (b.hasZoomButton("+") && b.hasZoomButton("-")) {
                double[] window = b.windowSize();
                boolean inside = true, clear = true;
                for (String glyph : List.of("+", "-")) {
                    double[] z = b.zoomBox(glyph);
                    inside &= z[0] >= 0 && z[1] >= 0 && z[0] + z[2] <= window[0] && z[1] + z[3] <= window[1];
                    for (double[] p : b.panelBoxes()) clear &= z[0] >= p[0] + p[2] || z[0] + z[2] <= p[0] || z[1] >= p[1] + p[3] || z[1] + z[3] <= p[1];
                }
                check("...in the window and clear of the page's panels", inside && clear, "inside " + inside + " clear " + clear);
            }
            b.toMenu();
            check("the main screen's globe has none again once the page is left", b.zoomButtonsShown() == 0, "buttons " + b.zoomButtonsShown());
            return null;
        });
        caseOf("zoom by the buttons", () -> {
            toTheGlobe(b);
            double a0 = b.globeKm();
            fixture("the globe is wide enough that a button's step does not snap to whole plots, " + a0 + " km a pixel", a0 >= 3, "km a pixel " + a0);
            boolean in = b.pressZoom("+", 1);
            double a1 = b.globeKm();
            check("the + button zooms in: the scale is smaller", in && a1 < a0, "from " + a0 + " to " + a1);
            boolean out1 = b.pressZoom("-", 1);
            double a2 = b.globeKm();
            check("the - button zooms out: back to the scale it had", out1 && sameScale(a2, a0), "from " + a1 + " to " + a2 + " against " + a0);
            b.wheel(2 * OpeningBench.WHEEL_NOTCH);
            double a3 = b.globeKm();
            check("the + button zooms by two wheel notches: two notches of the wheel in give the scale it gave, " + a1, in && sameScale(a3, a1), "the wheel gave " + a3);
            b.wheel(-2 * OpeningBench.WHEEL_NOTCH);
            double a4 = b.globeKm();
            check("the - button zooms by two wheel notches: two notches of the wheel out give the scale it gave, " + a0, out1 && sameScale(a4, a0), "the wheel gave " + a4);

            b.pressZoom("-", 40);
            double widest = b.globeWidest(), out = b.globeKm();
            b.wheel(-60 * OpeningBench.WHEEL_NOTCH);
            check("the - button stops where the wheel does, at the widest view: " + widest + " km a pixel", sameScale(out, widest) && sameScale(b.globeKm(), out), "buttons " + out + ", then the wheel " + b.globeKm());
            b.pressZoom("+", 60);
            double closest = OpeningBench.globeClosest(), in2 = b.globeKm();
            b.wheel(120 * OpeningBench.WHEEL_NOTCH);
            check("the + button stops where the wheel does, at the closest view: " + closest + " km a pixel", sameScale(in2, closest) && sameScale(b.globeKm(), in2), "buttons " + in2 + ", then the wheel " + b.globeKm());
            return null;
        });
        caseOf("the - and + keys", () -> {
            toTheGlobe(b);
            double a0 = b.globeKm();
            b.pressZoom("+", 1);
            double a1 = b.globeKm();
            b.pressZoom("-", 1);
            fixture("the buttons zoom in and out again, " + a0 + " and " + a1 + " km a pixel", a1 < a0 && sameScale(b.globeKm(), a0), "km a pixel " + b.globeKm());
            b.focusGlobe();
            fixture("the globe has the focus", b.globeFocused(), "focus");
            b.key(KeyCode.PLUS);
            check("the + key, the globe focused, zooms in as the + button does", sameScale(b.globeKm(), a1), b.globeKm() + " against " + a1);
            b.key(KeyCode.MINUS);
            check("the - key, the globe focused, zooms out as the - button does", sameScale(b.globeKm(), a0), b.globeKm() + " against " + a0);
            b.key(KeyCode.EQUALS);
            check("the = key, which is + without shift, zooms in", sameScale(b.globeKm(), a1), b.globeKm() + " against " + a1);
            b.key(KeyCode.SUBTRACT);
            check("the numpad's - zooms out", sameScale(b.globeKm(), a0), b.globeKm() + " against " + a0);
            b.key(KeyCode.ADD);
            check("the numpad's + zooms in", sameScale(b.globeKm(), a1), b.globeKm() + " against " + a1);
            b.key(KeyCode.MINUS);
            b.focus("Random");
            b.key(KeyCode.PLUS);
            check("the + key with the page's button focused zooms in as well", sameScale(b.globeKm(), a1), b.globeKm() + " against " + a1);
            b.key(KeyCode.MINUS);
            check("...and the - key zooms out", sameScale(b.globeKm(), a0), b.globeKm() + " against " + a0);
            b.focusField("nameField");
            b.key(KeyCode.MINUS);
            b.key(KeyCode.EQUALS);
            check("the - and = keys zoom nothing while a name is being typed", sameScale(b.globeKm(), a0), b.globeKm() + " against " + a0);
            return null;
        });
        b.close();
    }

    /* ----- the fixtures ----- */

    static Game game(String label) { return new Game(GameFiles.scratch("opening-" + label)); }

    static OpeningBench bench(Game g, double w, double h) throws Exception {
        GamePrefs prefs = GamePrefs.load(g.getGameFiles());
        prefs.setFullScreen(false);
        prefs.save(g.getGameFiles());
        return quietly(() -> new OpeningBench(g, w, h));
    }

    /** A fixture that must hold for the case to mean anything: its failure is a FAIL line, and stops the section. */
    static void fixture(String label, boolean ok, String detail) {
        if (ok) return;
        check("fixture: " + label, false, detail);
        throw new IllegalStateException("fixture: " + label);
    }

    /** Step 1 as a player reaches it: the main screen, New city, the Earth known, Random, and Next lit. */
    static void toStepOne(OpeningBench b) throws Exception {
        b.toMenu();
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);   // (SVS1) the open city's autosave its only copy: the player lets it go
        fixture("New city opens the founding page", b.screen().equals(OpeningBench.foundingScreen()), b.screen());
        fixture("the Earth's data is here and the page stands on it", b.until(WAIT_MS, b::earthKnown) && b.onEarth(), "earth known " + b.earthKnown());
        b.press("Random");
        fixture("Random picks a spot and its card is measured, so Next is lit", b.until(WAIT_MS, () -> b.enabled(NEXT)), b.buttons().toString());
    }

    /** Step 2 as a player reaches it: step 1, then Next. */
    static void toStepTwo(OpeningBench b) throws Exception {
        toStepOne(b);
        b.press(NEXT);
        fixture("Next opens step 2", b.step() == 2 && b.words().contains("Starting policies"), b.words().toString());
    }

    /**
     * Step 2 as a player reaches it on a generated world: Generated, the city's name, the world's seed and the path's, the gold box, then Next.
     * The 1900 founding the page makes of them is the one given (REV-GLB1-B round 1, 18): the page is held to it by what it founds.
     */
    static void toStepTwo(OpeningBench b, Founding f) throws Exception {
        b.toMenu();
        b.press("New city");
        b.replaceIfAsked(WAIT_MS);
        fixture("New city opens the founding page", b.screen().equals(OpeningBench.foundingScreen()), b.screen());
        fixture("the Earth's lookup has answered", b.until(WAIT_MS, b::earthKnown), "earth known " + b.earthKnown());
        b.press(MORE);   // the world's two chips are in More options
        b.press("Generated");
        fixture("the page stands on a generated world", !b.onEarth(), "on the Earth");
        b.typeName(f.getCityName());
        b.typeSeed(String.valueOf(f.getWorldSeed()));
        b.typePathSeed(String.valueOf(f.getPathSeed()));
        if (f.isOnGold()) b.press("Start on gold");
        b.press(FEWER);
        fixture("Next is lit on the generated world with its choices made", b.enabled(NEXT), b.buttons().toString());
        b.press(NEXT);
        fixture("Next opens step 2", b.step() == 2 && b.words().contains("Starting policies"), b.words().toString());
    }

    /** Start pressed, and the dive into the spot waited out: the city is founded and open on its map. */
    static void start(OpeningBench b) throws Exception {
        quietly(() -> { b.press(START); return null; });
        fixture("Start dives into the spot and the city opens on its map", quietly(b::waitForCity), b.screen());
    }

    /** A city founded as a harness or a picture founds one, no page: the city opens on its map with nothing promised. */
    static void found(OpeningBench b, Founding f) throws Exception {
        quietly(() -> { b.found(f); return null; });
    }

    static TaxPolicy policy(Game g) { return g.getEconomyManager().getTaxPolicy(); }

    static boolean nothingPromised(Game g) {
        for (Dial d : DIALS) if (d.now().applyAsDouble(policy(g)) != 0) return false;
        return g.getSectors().all().stream().noneMatch(g::isAutoSubsidised);
    }

    static String firstOff(List<String> a, List<String> b) {
        for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) return a.get(i) + " against " + b.get(i);
        return a.size() + " nodes against " + b.size();
    }

    /** Independent foundings' saves, apart from their identities and each write's metadata. */
    static void sameCity(String label, Game one, Game two) throws Exception {
        JsonElement a = SaveFileCheck.handSave(one), b = SaveFileCheck.handSave(two);
        List<String> off = SaveFileCheck.jsonDiff(a.getAsJsonObject(), b.getAsJsonObject(), Set.of("savedAt", "slotName", "mapStamp", "savePairToken", "cityId", "timelineId"));
        check(label + " are the same save, at month " + one.getMonth(), off.isEmpty() && one.getMonth() == two.getMonth(), off.toString());
    }

    static <T> T quietly(Callable<T> c) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return c.call();
        } finally {
            System.setOut(real);
        }
    }

    static void close(String label, double actual, double expected) {
        check(String.format("%s: %s", label, actual), Math.abs(actual - expected) < 1e-12, "wanted " + expected);
    }

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        if (!ok) fails++;
        out.printf("%-110s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }
}
