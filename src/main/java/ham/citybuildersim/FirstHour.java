package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The first hour's words, in one place: the tour's cards and the advice box's next steps read the same strings, and
 * the advice box's next step for a city is chosen here (TOUR1, 2026-12-11; the tour in eight cards, TOUR2, 2026-12-13).
 *
 * WHY. A new player's first five minutes on 0.9.312 (Jerus's screenshots): month 1 paused on an empty plan, the advice
 * box saying "nothing to suggest" - and at month 325, with four warnings up, saying the same. Jerus, 2026-12-10: "just a
 * screen tutorial like when starting city player can click tuorial or not ... shows the player where to build a quick
 * note about auto construction and how investors build, and then shows how to issue debt, and then shows policies ...
 * and then just one by ine in the rail with clicking but not explaining inside just click on the rail and says, this is
 * where this and this". Widened 12-11 ("Yes, send it"): the advice box always names a next step, from one source of
 * wording with the tour, and never invents one - wrong advice is worse than an empty box. So every next step here is the
 * game's own action: the clock's play, Build, Borrow, Policy, History, or the page the Alerts model names as mending a
 * warning (Alerts.Page). The interface holds the door for each; this class only says which, and in what words.
 *
 * EIGHT CARDS, NOT EIGHTEEN STOPS (TOUR2). Jerus, 2026-12-13, shown the picture, "Yes do it": "tutorial refernces policy
 * twice ... when mentioning auto construction say that recommend turning it on ... the tutorial is worded in a way that
 * makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more creative".
 * TOUR1's tour was eighteen stops of one long sentence each: build, automatic building, debt, policies, thirteen "This is
 * where" stops down the rail (Policy a second time among them, and Build), and play. Now each card is an icon, a short
 * title, a sentence or two and a row of chips: the rail is one card of its eleven other entries, automatic building's
 * card carries the switch itself and recommends it (off by default still: AutoBuilder's own rule), and the last card's
 * button starts the clock. His words on the picture are the words here, but where the game says otherwise (the policy
 * rate is set on the Bank's dials since UX22, not in Policy; automatic building orders police too), the game's.
 *
 * THE CARDS are a list: a card's stable id, the id of the control it points at (a JavaFX node id the interface sets;
 * null for none, the card standing in the middle), the rail page it opens first, its title, its words, its chips, and
 * the control it points at where its own is not on show. ui.Tour draws them, icons included (an icon is the interface's:
 * a chip's key names it); FirstHourCheck walks every card on a founded city and is red where a control is missing.
 *
 * HONEST ABOUT THE FIRST HALF HOUR (TOUR1 step 0, docs/queue/TOUR1-notes.md): the 80's default city booms to about
 * 1917-20 and then stalls - people about 12% off their peak, real GDP a little down, one in nine out of work - near month
 * 325, thirty minutes in. Nothing here says the city grows. The one claim of growth is automatic building's, and it is
 * measured: 16 quick-start towns on 0.9.328, nobody playing, on against off - people ahead in 16 of 16 after a year and
 * 11 of 16 after thirty, monthly GDP ahead in 15 of 16 at thirty, no borrowing at the median (docs/queue/TOUR2-notes.md).
 *
 * Pure: no JavaFX, so the harness holds it without the toolkit. Nothing here is saved: which steps the player has seen
 * is the window's, for the session.
 */
public final class FirstHour {

    private FirstHour() {}

    /* ===== THE ADVICE BOX'S WORDS (each a next step: short, and true of the game) ===== */

    /** The clock's step: the city founded paused, nothing runs until play. */
    public static final String PLAY = "Press play (Space) to run the months.";

    /** Where the city builds, and automatic building recommended (Jerus, TOUR2: "say that recommend turning it on"). */
    public static final String BUILD = "Open Build: order what the town needs, or turn on automatic building (recommended).";

    /** Where the city borrows: the console's Borrow, the Finances tab's Borrow page. */
    static final String TRY_BORROW = "If a project needs funding, open Borrow to see what it would cost.";

    /**
     * Where the policies are: Policy's areas (PolicyScreen.AREAS: Taxes, Wages, Credit, Promises, Research). The policy rate is
     * not one of them since UX22 (the Bank's dials), so TOUR1's "the rate" left. The defaults are what the 80 plays (AUTO2).
     */
    public static final String POLICIES = "Policy sets the taxes, the lowest wage, the lending rules and the promises. The defaults already work.";

    /**
     * The row empty, the clock running: the step is the city's year, where History draws it. It says only what the row
     * shows: an alert the player put away stays open while its condition holds (Alerts' return rule), so "nothing is
     * short" would be the invented advice this class must never give (REV-TOUR1, 2026-12-12).
     */
    public static final String QUIET = "No warning is up. History shows how the city's year went.";

    /* ===== THE OFFER, AND THE BUTTONS ===== */

    /** Whether a city founded in a player's window is offered the tutorial: the one switch (LN1's way); a bench's window never is. */
    public static final boolean OFFERED = true;

    /** The offer, when a city is founded: its title and its line (Jerus's picture, TOUR2). */
    public static final String OFFER_TITLE = "Your town is waiting, Mayor.", OFFER = "Want the one-minute tour?";

    /** The offer's two buttons: the tour, and none. */
    public static final String TAKE = "Show me", SKIP = "I’ll find my way";

    /** A card's button on to the next, and the card's quiet way out (its × in the corner, and Esc). */
    public static final String NEXT = "Next", SKIP_TOUR = "Skip tour";

    /** The last card's button, which starts the clock: on a city that has not run a month, and on one that has. */
    public static final String START = "Start the city", RUN = "Run the city";

    /** Automatic building's card's two buttons while it is off: on, through the switch's own path; and on, leaving it off. */
    public static final String TURN_ON = "Turn it on", MYSELF = "I’ll build it myself";

    /** The menu's row that opens the tour: on the start screen (a new town founded for it) and in a city (that city). */
    public static final String MENU = "Tutorial";

    /**
     * The start screen's first button for a new player, with no save file in the folder (TOUR2, Jerus 2026-12-13: "if it sees there
     * are no saves, the tutorial button is really visible"), and the words under it: the cards' number from the cards themselves.
     */
    public static final String MENU_FIRST = "Start with the tutorial";
    public static final String MENU_FIRST_UNDER = "New here? Your first city, in " + cardIds().size() + " short steps.";

    /** New city's words under it on that screen: what comes, the opening policies; the tour is still offered once it is founded. */
    public static final String MENU_OWN_UNDER = "Found your own and choose its opening policies.";

    /** The Tutorial row's words under it with saves and no city open (a new town, founded for it); in a city it has none. */
    public static final String MENU_NEW_UNDER = "a new town, with a guide";

    /** The opening policies' one button on a first city: the city as founded, nothing staged, with where the promises are set later. */
    public static final String DEFAULTS = "Use the defaults (change later in Policy > Promises)";

    /* ===== THE CARDS ===== */

    /** One chip on a card: the key its icon is drawn by (the interface's), its name, and a few muted words after it (null: none). */
    public record Chip(String key, String name, String words) {
        public Chip(String key, String name) { this(key, name, null); }
    }

    /**
     * One card: its stable id, the id of the control it points at (UserInterface sets it on the node; null: none, the card
     * stands in the middle), the rail key of the page it opens first (null: the page stays), its title, its words, its chips,
     * and the control it points at where its own is not on show (null: none).
     */
    public record Card(String id, String control, String page, String title, String words, List<Chip> chips, String fallback) {}

    /** The cards' ids, in their order. */
    public static final String BUILD_CARD = "build", INVESTORS_CARD = "investors", AUTO_CARD = "auto", BORROW_CARD = "borrow",
            RULES_CARD = "rules", WARNINGS_CARD = "warnings", RAIL_CARD = "rail", GO_CARD = "go";

    /** The cards' ids, in their order: what cards() lays, and how many steps the start screen promises a new player. */
    public static List<String> cardIds() {
        return List.of(BUILD_CARD, INVESTORS_CARD, AUTO_CARD, BORROW_CARD, RULES_CARD, WARNINGS_CARD, RAIL_CARD, GO_CARD);
    }

    /** The control id of a rail entry's button. */
    public static String railControl(String key) { return "tour-rail-" + key; }

    /**
     * The control ids the interface sets, beside the rail entries': Build's Overview categories and its automatic building card,
     * the alert row, the rail itself, the goal card under Needs and the clock's play. DEBT_CONTROL, the console's Borrow, is
     * TOUR1's: the borrow card points at Finances on the rail, where its words send the player ("You borrow in Finances").
     */
    public static final String BUILD_CONTROL = "tour-build-categories", AUTO_CONTROL = "tour-build-auto",
            DEBT_CONTROL = "tour-console-borrow", PLAY_CONTROL = "tour-clock-play", ALERTS_CONTROL = "tour-alert-row",
            RAIL_CONTROL = "tour-rail", GOAL_CONTROL = "tour-goal";

    /* ----- 1. you build the bones ----- */

    public static final String BUILD_TITLE = "You build the bones";
    public static final String BUILD_WORDS = "Pick what the town needs. The city finds the ground for it.";

    /** What the city builds: BuildAdvice's five city categories, Utilities as its two (FirstHourCheck holds them to the categories). */
    public static final List<Chip> BONES = List.of(new Chip("power", "Power"), new Chip("water", "Water"), new Chip("roads", "Roads"),
            new Chip("schools", "Schools"), new Chip("care", "Care"), new Chip("police", "Police"));

    /* ----- 2. investors build the rest ----- */

    public static final String INVESTORS_TITLE = "Investors build the rest";
    public static final String INVESTORS = "Homes, shops, farms and factories go up by themselves, wherever there is money to be made.";

    /** What the investors build, four of Build's THE MARKET BUILDS THESE (categories the city does not build). */
    public static final List<Chip> MARKET = List.of(new Chip("homes", "Homes"), new Chip("shops", "Shops"), new Chip("farms", "Farms"),
            new Chip("factories", "Factories"));

    /* ----- 3. hand over the boring part: automatic building ----- */

    public static final String AUTO_TITLE = "Hand over the boring part";

    /** What automatic building orders (AutoBuilder: power, water, the roads and their lines, care, schools and safety), off and on. */
    public static final String AUTO_OFF = "Power, water, roads, care, schools and police get built for you, with the city's money. "
            + "Most towns grow faster with it on.";
    public static final String AUTO_ON = "It is on: power, water, roads, care, schools and police get built for you, with the city's money.";

    /** The switch's row on the card: its name, where it is in the game, and the recommendation. */
    public static final String AUTO_SWITCH = "Automatic building", AUTO_WHERE = "On Build, any time", RECOMMENDED = "RECOMMENDED";

    /** The card's words for the switch as it stands. */
    public static String autoWords(boolean on) { return on ? AUTO_ON : AUTO_OFF; }

    /* ----- 4. short of cash? borrow ----- */

    public static final String BORROW_TITLE = "Short of cash? Borrow";
    public static final String BORROW = "You borrow in Finances: money today, paid back with interest. The letters show how much lenders trust you.";

    /** Game.ratingOf()'s letters, best first (FirstHourCheck holds every letter it gives to this list). */
    public static final List<String> LADDER = List.of("AAA", "AA", "A", "BBB", "BB", "B", "CCC");

    /** The letters the card always draws: the top, the last called investment grade, and the bottom. */
    public static final List<String> ANCHORS = List.of("AAA", "BBB", "CCC");

    /** The word under the city's own letter. */
    public static final String YOURS = "yours";

    /** The card's letters: the anchors, with the city's own (Game.getCreditRating()) in its place among them where it is not one; its chip's words say whose. */
    public static List<Chip> ratingChips(String own) {
        List<Chip> out = new ArrayList<>();
        for (String r : LADDER) {
            boolean mine = r.equals(own);
            if (mine || ANCHORS.contains(r)) out.add(new Chip(r, r, mine ? YOURS : null));
        }
        return out;
    }

    /* ----- 5. you set the rules ----- */

    public static final String RULES_TITLE = "You set the rules";
    public static final String RULES = "They already work, so change one when you have a reason to.";

    /** Four of Policy's areas, in plain words: Taxes, Wages' floor, Credit, Promises. */
    public static final List<Chip> RULE_CHIPS = List.of(new Chip("taxes", "Taxes"), new Chip("wage", "Lowest wage"),
            new Chip("lending", "Lending rules"), new Chip("promises", "Pensions, aid"));

    /* ----- 6. the town will complain ----- */

    public static final String WARNINGS_TITLE = "The town will complain";
    public static final String WARNINGS = "Red can’t wait; yellow can, a little. Press one to see what fixes it.";

    /** How many of the city's own warnings the card draws, the row's first (the row's order: red first). */
    public static final int WARNINGS_SHOWN = 3;

    /** A warning drawn as an example where the city's row has none: its kind (its icon), red or amber, and its words. */
    public record Example(Alerts.Kind kind, boolean red, String words) {}

    /**
     * The examples, drawn after FOR_EXAMPLE so nobody reads them as the city's, each in the tone the game would give it: hunger red from
     * CityNeeds.HUNGER_RED (a fifth, so 24% and not the picture's 6%, which is amber, REV-TOUR2 5), out of work amber past JOBLESS_HIGH.
     */
    public static final List<Example> EXAMPLES = List.of(new Example(Alerts.Kind.FOOD, true, "24% hungry"),
            new Example(Alerts.Kind.OUT_OF_WORK, false, "11% idle"), new Example(Alerts.Kind.GENERAL_CARE, false, "care is short"));
    public static final String FOR_EXAMPLE = "For example";

    /** The city's own warnings the card draws: the row's first WARNINGS_SHOWN (none: the examples are drawn). */
    public static List<Alerts.Alert> warningsShown(Alerts.View row) {
        if (row == null || row.row().isEmpty()) return List.of();
        return List.copyOf(row.row().subList(0, Math.min(WARNINGS_SHOWN, row.row().size())));
    }

    /* ----- 7. the rest of the rail ----- */

    public static final String RAIL_TITLE = "Want to know more? It’s on the left";
    public static final String RAIL_WORDS = "Open these when you get curious. Nothing here needs you yet.";

    /** One rail entry on the card: the rail key (UserInterface's Tab key), its name on the rail, and what is there. */
    public record RailLine(String key, String name, String words) {}

    /** The rail entries with cards of their own, not on the rail's card again (Jerus: "references policy twice"). */
    public static final List<String> OWN_CARDS = List.of("build", "policy");

    /** The rail in its order less OWN_CARDS, a line each. FirstHourCheck holds these keys and names equal to the rail's, in order. */
    public static final List<RailLine> RAIL = List.of(
            new RailLine("land",           "Land office",    "buy ground"),
            new RailLine("population",     "People",         "who lives here"),
            new RailLine("services",       "Services",       "care, schools, power"),
            new RailLine("infrastructure", "Infrastructure", "roads, ports"),
            new RailLine("sector",         "Sectors",        "every business"),
            new RailLine("government",     "Government",     "the budget"),
            new RailLine("finances",       "Finances",       "your cash and debt"),
            new RailLine("bank",           "Bank",           "rates and bonds"),
            new RailLine("trade",          "Trade",          "imports, exports"),
            new RailLine("reports",        "History",        "your charts"),
            new RailLine("rankings",       "Rankings",       "who to beat"));

    /* ----- 8. go ----- */

    /** The last card's title, in the city's own year. */
    public static String goTitle(Game g) { return "It’s " + CityCalendar.yearOf(g.getMonth()) + ". Go"; }

    /** Where the goal card stands (GoalCard: under the needs bar, at the window's right). */
    public static final String GOAL_WHERE = "Your score sits under Needs, on the right.";

    /** The clock's keys (UserInterface's key filter: Space runs and stops it, Left and Right step the speed ladder). */
    public static final List<Chip> KEYS = List.of(new Chip("space", "Space", "play and pause"), new Chip("speed", "← →", "slower, faster"));

    /** The last card's words: the city's goal (FG1: FirstGoal.tourLine(), live) and where its card is. */
    public static String goWords(Game g) {
        String goal = goalLine(g);
        return goal == null ? GOAL_WHERE : goal + " " + GOAL_WHERE;
    }

    /** The last card's button, which starts the clock: START on a city that has not run a month, RUN on one that has. */
    public static String lastButton(Game g) { return g.getMonth() <= Game.FOUNDING_MONTH ? START : RUN; }

    /** FG1's seam: the city's next goal in a line, for the last card (FirstGoal.tourLine()); null past the top. */
    static String goalLine(Game g) { return FirstGoal.tourLine(FirstGoal.of(g)); }

    /** The tour, in its order: what you build, what investors build, automatic building, borrowing, the rules, the warnings, the rail, go. */
    public static List<Card> cards(Game g) {
        List<Card> out = new ArrayList<>();
        out.add(new Card(BUILD_CARD, BUILD_CONTROL, "build", BUILD_TITLE, BUILD_WORDS, BONES, null));
        // The investors have no control of their own: the card stands in the middle, over the town they build.
        out.add(new Card(INVESTORS_CARD, null, null, INVESTORS_TITLE, INVESTORS, MARKET, null));
        out.add(new Card(AUTO_CARD, AUTO_CONTROL, "build", AUTO_TITLE, autoWords(g.getAutoBuilder().isOn()), List.of(), null));
        out.add(new Card(BORROW_CARD, railControl("finances"), "finances", BORROW_TITLE, BORROW, ratingChips(g.getCreditRating()), null));
        out.add(new Card(RULES_CARD, railControl("policy"), "policy", RULES_TITLE, RULES, RULE_CHIPS, null));
        // The alert row is on every page where it has a warning; with none it is away, and the card stands in the middle.
        out.add(new Card(WARNINGS_CARD, ALERTS_CONTROL, null, WARNINGS_TITLE, WARNINGS, List.of(), null));
        List<Chip> rail = new ArrayList<>();
        for (RailLine r : RAIL) rail.add(new Chip(r.key(), r.name(), r.words()));
        out.add(new Card(RAIL_CARD, RAIL_CONTROL, null, RAIL_TITLE, RAIL_WORDS, rail, null));
        // The goal card is away under the wide sheet and where the map's key covers it: the clock's play then.
        out.add(new Card(GO_CARD, GOAL_CONTROL, null, goTitle(g), goWords(g), KEYS, PLAY_CONTROL));
        return out;
    }

    /* ===== THE ADVICE BOX'S NEXT STEP ===== */

    /**
     * What the advice box names where Build has nothing to suggest. PLAY, BUILD, DEBT and POLICIES are the first hour's
     * sequence, in the tour's order; WARNING is the game's own page for an alert on the row; QUIET is an empty row with the
     * clock running.
     */
    public enum Step { PLAY, WARNING, BUILD, DEBT, POLICIES, QUIET }

    /** The step named: what it is, its alert and the page that mends it where it is a warning (else null), and its words. */
    public record Next(Step step, Alerts.Alert alert, Alerts.Page page, String words) {}

    /** A warning's words in the box: its title, and the page the game names for it ("Out of work · People: work"). */
    public static String warningWords(Alerts.Alert a, Alerts.Page page) { return a.title() + " · " + page.label(); }

    /**
     * The next step for a city, where Build has nothing to suggest - never none, so the box never says "nothing to suggest":
     * <ol>
     * <li>PLAY while the city has not run a month (founded paused at Game.FOUNDING_MONTH);</li>
     * <li>WARNING for the first alert on the row (red before amber, the row's own order) that the Alerts model gives a page;</li>
     * <li>the first of BUILD, DEBT and POLICIES not yet done: BUILD done once Build was opened this session or automatic
     * building is on; DEBT once the Borrow page was opened or the city owes anything (Game.getCityDebt()); POLICIES once
     * Policy was opened or the city's log has a decision of POLICY_KINDS (a borrowing is not one);</li>
     * <li>with all of them done, PLAY while the clock stands; while it runs, WARNING for the row's first alert at its
     * group's page (Alerts.Group.home(), the Alerts page's own link) where no alert on the row names a page - every
     * reading that holds names one today, so this keeps QUIET to an empty row and nothing more - and QUIET on an empty row.</li>
     * </ol>
     *
     * @param row     the alert row as the interface draws it (Alerts.view(game)): dismissed alerts are not on it
     * @param running whether the clock runs
     * @param seen    the steps whose page the player opened this session
     */
    public static Next next(Game g, Alerts.View row, boolean running, Set<Step> seen) {
        if (g.getMonth() <= Game.FOUNDING_MONTH && !running) return new Next(Step.PLAY, null, null, PLAY);
        if (row != null) for (Alerts.Alert a : row.row()) {
            List<Alerts.Page> pages = a.reading().pages();
            if (!pages.isEmpty()) return new Next(Step.WARNING, a, pages.get(0), warningWords(a, pages.get(0)));
        }
        if (!done(g, Step.BUILD, seen)) return new Next(Step.BUILD, null, null, BUILD);
        if (!done(g, Step.DEBT, seen)) return new Next(Step.DEBT, null, null, TRY_BORROW);
        if (!done(g, Step.POLICIES, seen)) return new Next(Step.POLICIES, null, null, POLICIES);
        if (!running) return new Next(Step.PLAY, null, null, PLAY);
        if (row != null && !row.row().isEmpty()) {
            Alerts.Alert a = row.row().get(0);
            Alerts.Page home = Alerts.groupOf(a.kind()).home();
            return new Next(Step.WARNING, a, home, warningWords(a, home));
        }
        return new Next(Step.QUIET, null, null, QUIET);
    }

    /** The decisions that stand for Policy seen: the taxes, and the promises with the wage floor and the standing subsidies (DecisionLog's kinds). */
    static final Set<String> POLICY_KINDS = Set.of(DecisionLog.TAX, DecisionLog.PROMISE);

    /** Whether a step of the sequence is done for this city: its page opened this session, or the model shows it done. */
    static boolean done(Game g, Step step, Set<Step> seen) {
        if (seen.contains(step)) return true;
        return switch (step) {
            case PLAY -> g.getMonth() > Game.FOUNDING_MONTH;
            case BUILD -> g.getAutoBuilder().isOn();
            case DEBT -> g.getCityDebt() > 0;
            case POLICIES -> g.getDecisions().entries().stream().anyMatch(e -> POLICY_KINDS.contains(e.kind()));
            case WARNING, QUIET -> true;
        };
    }
}
