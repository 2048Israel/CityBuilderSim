package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The first hour's words, in one place: the tour's stops and the advice box's next steps read the same strings, and
 * the advice box's next step for a city is chosen here (TOUR1, 2026-12-11).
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
 * THE TOUR'S STOPS are a list: a stop's stable id, the id of the control it points at (a JavaFX node id the interface
 * sets), the rail page it opens first, and its words. Adding or dropping a rail entry is one line of RAIL. TourCheck
 * (FirstHourCheck) walks every stop on a founded city and is red where a control is missing or not shown.
 *
 * HONEST ABOUT THE FIRST HALF HOUR (TOUR1 step 0, docs/queue/TOUR1-notes.md): the 80's default city booms to about
 * 1917-20 and then stalls - people about 12% off their peak, real GDP a little down, one in nine out of work - near month
 * 325, thirty minutes in. Nothing here says the city grows. The Output, Population and Out of work warnings say it as the
 * model measures it, and under a warning the box shows the page the game names for it.
 *
 * Pure: no JavaFX, so the harness holds it without the toolkit. Nothing here is saved: which steps the player has seen
 * is the window's, for the session.
 */
public final class FirstHour {

    private FirstHour() {}

    /* ===== THE WORDS (one source: the tour's stops and the advice box's steps) ===== */

    /** The clock's step: the city founded paused, nothing runs until play. */
    public static final String PLAY = "Press play (Space) to run the months.";

    /** ...and the tour's last stop says how fast, past the shared line. */
    public static final String PLAY_MORE = "At 1× a month takes five seconds; the arrows beside it change the speed.";
    private static final String TOUR_SPEED = "Use the speed arrows to choose 5× for about one month a second.";
    static final String TOUR_PLAY = "Click Done, then press Space to start the city. " + TOUR_SPEED;

    /** Where the city builds: the five categories the city builds (BuildAdvice.Category.cityBuilds()), and how an order finds its ground. */
    public static final String BUILD = "Build is where the city orders its works: power, water, roads, care, schools and police. "
            + "Pick one, and the city finds the ground.";

    /** Automatic building, and the investors (Build's THE MARKET BUILDS THESE: the categories the city does not build). */
    public static final String AUTO = "Automatic building orders those works for you as the city grows. "
            + "Investors build the homes, shops, farms and firms on their own.";

    /** Where the city borrows: the console's Borrow, the Finances tab's Borrow page. */
    public static final String DEBT = "Borrow issues the city's bonds: cash now for what it builds, repaid with interest.";
    static final String TRY_BORROW = "If a project needs funding, open Borrow to see what it would cost.";

    /** Where the policies are, briefly: PolicyScreen's dials. The defaults are what the 80 plays (AUTO2), and its cities grow. */
    public static final String POLICIES = "Policy holds every number the city sets: taxes, the wage floor, the rate and the promises. "
            + "The defaults run a city.";

    /**
     * The row empty, the clock running: the step is the city's year, where History draws it. It says only what the row
     * shows: an alert the player put away stays open while its condition holds (Alerts' return rule), so "nothing is
     * short" would be the invented advice this class must never give (REV-TOUR1, 2026-12-12).
     */
    public static final String QUIET = "No warning is up. History shows how the city's year went.";

    /** Whether a city founded in a player's window is offered the tutorial: the one switch (LN1's way); a bench's window never is. */
    public static final boolean OFFERED = true;

    /** The offer, when a city is founded: its words. */
    public static final String OFFER = "New to " + GameVersion.NAME + "? A short tutorial shows where things are.";

    /** The offer's two buttons. */
    public static final String TAKE = "Tutorial", SKIP = "Skip";

    /** A stop's two buttons, and the last stop's. */
    public static final String NEXT = "Next", SKIP_TOUR = "Skip tour", DONE = "Done";

    /** The menu's button that opens the tour again, in a city. */
    public static final String MENU = "Tutorial";

    /** The opening policies' one button on a first city: the city as founded, nothing staged, with where the promises are set later. */
    public static final String DEFAULTS = "Use the defaults (change later in Policy > Promises)";

    /* ===== THE RAIL, ONE LINE AN ENTRY ===== */

    /** One rail entry's line: the rail key (UserInterface's Tab key, in the rail's order) and "This is where X and Y". */
    public record RailLine(String key, String words) {}

    /** The rail in its order, a line each. FirstHourCheck holds these keys equal to the rail's, in order. */
    public static final List<RailLine> RAIL = List.of(
            new RailLine("build",          "This is where the city orders its works, and where the advice says what it needs next."),
            new RailLine("land",           "This is where the city buys the ground it grows on, and zones it."),
            new RailLine("population",     "This is where the people are counted: their jobs, their homes and their money."),
            new RailLine("services",       "This is where health, schools, utilities and safety stand against what the people need."),
            new RailLine("infrastructure", "This is where the roads, the trams, the freight and the ports are."),
            new RailLine("sector",         "This is where every business in the city shows what it makes, sells and earns."),
            new RailLine("government",     "This is where the city's money came from and where it went: the budget, from earned to banked."),
            new RailLine("finances",       "This is where the city borrows: what it owes, when it falls due and what it costs."),
            new RailLine("bank",           "This is where the city's bank lends, and where the central bank sets the price of money."),
            new RailLine("trade",          "This is where the city trades with the world: what it sells and buys, and its currency."),
            new RailLine("policy",         "This is where the city sets its taxes, its wage floor, its rate and its promises."),
            new RailLine("reports",        "This is where the city's past is drawn, month by month."),
            new RailLine("rankings",       "This is where the city stands against the real world's nations and city regions."));

    /* ===== THE TOUR'S STOPS ===== */

    /**
     * One stop: its stable id, the id of the control it points at (UserInterface sets it on the node), the rail key of the
     * page it opens first (null: the page stays), its words, and the control it points at where its own is not on show
     * (null: none, the card stands in the middle).
     */
    public record Stop(String id, String control, String page, String words, String fallback) {
        public Stop(String id, String control, String page, String words) { this(id, control, page, words, null); }
    }

    /** The control id of a rail entry's button. */
    public static String railControl(String key) { return "tour-rail-" + key; }

    /** The control ids the interface sets, beside the rail's: Build's Overview categories, its automatic building, the console's Borrow, the clock's play. */
    public static final String BUILD_CONTROL = "tour-build-categories", AUTO_CONTROL = "tour-build-auto",
            DEBT_CONTROL = "tour-console-borrow", PLAY_CONTROL = "tour-clock-play";

    /**
     * The tour, in Jerus's order: where to build; automatic building and the investors; issuing debt; policies, briefly;
     * the rail, one entry at a time; and play. A city's goal line (FG1: FirstGoal) joins the last stop's words where
     * goalLine() has one.
     */
    public static List<Stop> stops(Game g) {
        return stops(g, false);
    }

    /** The last stop says what Done does for the clock state the tour started in. */
    public static List<Stop> stops(Game g, boolean startedRunning) {
        List<Stop> out = new ArrayList<>();
        out.add(new Stop("build", BUILD_CONTROL, "build", BUILD));
        out.add(new Stop("auto", AUTO_CONTROL, "build", AUTO));
        // The console's Borrow is on show only with its DEBT wing, unfolded (the default): else the Finances rail entry, where Borrow is a page (REV-TOUR1).
        out.add(new Stop("debt", DEBT_CONTROL, null, DEBT, railControl("finances")));
        out.add(new Stop("policies", railControl("policy"), "policy", POLICIES));
        for (RailLine r : RAIL) out.add(new Stop("rail-" + r.key(), railControl(r.key()), r.key(), r.words()));
        String goal = goalLine(g);
        String play = startedRunning ? "Click Done to resume the city. " + TOUR_SPEED : TOUR_PLAY;
        out.add(new Stop("play", PLAY_CONTROL, null, play + (goal == null ? "" : " " + goal)));
        return out;
    }

    /** FG1's seam: the city's next goal in a line, for the tour's last stop (FirstGoal.tourLine()); null past the top. */
    static String goalLine(Game g) { return FirstGoal.tourLine(FirstGoal.of(g)); }

    /* ===== THE ADVICE BOX'S NEXT STEP ===== */

    /**
     * What the advice box names where Build has nothing to suggest. PLAY, BUILD, DEBT and POLICIES are the first hour's
     * sequence, the tour's stops in its order; WARNING is the game's own page for an alert on the row; QUIET is an empty
     * row with the clock running.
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
