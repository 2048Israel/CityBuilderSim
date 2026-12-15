package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

/**
 * The People tab and its second page, Household money.
 *
 * Since 0.7.27 in the style Build got in 0.7.24 and 0.7.25 and the land
 * office in 0.7.26 (Jerus, on the screens not yet redone: "the others are
 * still full of text and the design could be more intuitive and fun").
 * People is one scrolling page that leads with pictures - the age pyramid
 * with a settled city's shape as a ghost, the month as a waterfall, why
 * people come as a bridge, care as Build's rings, the homes as a gauge, the
 * households as a mosaic of who lives in them, the people outside the
 * families as tiles, and the skill ladder as bars - with every table behind
 * "details" and every paragraph behind an (i). Household money is a page of
 * its own, joined to People by a two-chip strip in the head: the grid of
 * household cells with the open cell's books beside it, the city's month as
 * a waterfall, and what the households have put by.
 *
 * Nothing the old page printed is gone: the design study's inventory (the
 * project's spec-people-0727.md, section 1) says where each figure and each
 * paragraph went. What the page says is worked out in methods that make no
 * node - peopleCells(), homes(), bridge(), outsideTiles(),
 * ladder(), verdict(), cityMonth() and the rest - so a probe can read every
 * word on a played city without the toolkit; the drawing methods lay them
 * out.
 *
 * Split out of UserInterface on 2026-09-18. The panels the grid opens into
 * (THE MONEY BLOCKS BOTH PANELS SHARE) and the tier table's bar are as they
 * were, but for the fees named apart and the rows below the rule measured
 * against a basket (0.7.27). The page reveals the open cell itself now:
 * revealTop and revealBottom are its own, read by its own scroll.
 *
 * Since 0.8.26 (study UP4, docs/studies/spec-screens-in-place.md) the People
 * page is kept between redraws, the study's pilot: drawPage() runs through
 * Kept over the nodes it made last month (UserInterface.keepMenu()), so a
 * month that lands sets its figures on the page on show instead of building
 * another. Since KP7 Household money has a pool of its own too. KeptCheck
 * holds both kept pages to ones built new.
 */
final class PeopleScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    PeopleScreen(UserInterface ui) { this.ui = ui; }

    /* =====================================================================
       PEOPLE (0.7.27)

       The question is "why is my city this size, and is anything wrong with
       the people in it?", and the page answers it top down:

         the head        - "People" with the teal swatch, its (i) (what the
                           model does not do yet), and the strip to
                           Household money;
         the vitals      - five cells, each a door to where it is decided;
         who and the month - the pyramid, a settled city's shape as a ghost
                           behind it, beside the month as a waterfall;
         why they come   - the draw as a bridge, jobs and homes to the
                           target, and the city against it;
         care            - four rings, Build's, each a door to Build;
         homes and households - the homes as a gauge, the households as a
                           mosaic of who lives in them;
         outside the families - five tiles, the pool's month and EI;
         work            - the skill ladder as bars.

       ONE PAGE STILL (Jerus, 2026-09-08: "fill it up, with the population
       info so that all the info is visible"); what made the old one long was
       its eleven statement sections, five tables and twenty-seven
       paragraphs, and they are behind "details" and the (i)s now.

       VERDICT COLOURS ARE FOR VERDICTS. The pyramid's bands are three steps
       of the people teal, never green (the working bands were GOOD before);
       the waterfall's columns and the mosaic's tiles are categories. Green,
       amber and red are on the vitals, the rings, the homes' verdict and a
       shortfall of doors, the why line and its housing ring, the labour line
       and UNFILLED, the pay chips over 1.05x, the chips that name a trouble
       (the month's events, an outbreak, a shrinking trade, a profession short
       of its licences), the No home and Orphans counts, the alerts, and on
       Household money the verdict, the cells, the month's Saved and the
       put-by figures.
       ===================================================================== */

    /*
     * HOW MUCH OF THE LABOUR FORCE OUT OF WORK IS A VERDICT (named in 0.7.21,
     * when the header's OUT OF WORK tile began reading them too). Under the
     * first, nobody is spare and every new job goes unfilled: a labour
     * shortage, which is a watch, not a failure - it was red until 0.7.21,
     * the colour of a city in trouble, and "Out of work 0.0%" in a city that
     * cannot staff its jobs read as the opposite of what it was.
     *
     * THE HONEST LABEL (WG2, {next}, 2026-11-10). Jerus asked for it with
     * the wages study's call C2 (2026-11-02, "Cut the excess, honest label
     * (Recommended)"): green was 3% to 15% and red began at 25%, so a city
     * at 14% read green and one at 21% only amber, where the big
     * rich-country cities the tile is read against sit at 2.4% (Tokyo) to
     * 9% (Madrid). Green is now 3% to 7%, amber to 12%, red past it, and the
     * red is where migration stops sending people for work
     * (Migration.ARRIVALS_STOP_OUT_OF_WORK): a city the game will not feed
     * newcomers to is a city the screen calls in trouble. The header's tip
     * names the cities beside the number (docs/studies/wages/mockup.html).
     */

    /* The lines are CityNeeds' since UX4 (JOBLESS_*), which the sidebar's Jobs circle and the alert (Alerts.OUT_OF_WORK) read too. */

    /** Under this share out of work, nobody is spare: amber, "jobs going unfilled". */
    static final double OUT_OF_WORK_SHORT = CityNeeds.JOBLESS_SHORT;

    /** Over this share out of work, high: amber (Toronto runs 8.0% and Madrid 9.0%, the high end of the big rich-country cities). Arrivals already slow from Migration.HEALTHY_OUT_OF_WORK (6%), a sixth slower at 7%, which the migration word says while the tile is still green. */
    static final double OUT_OF_WORK_HIGH = CityNeeds.JOBLESS_HIGH;

    /** Over this, a city in trouble: red, and the share at which nobody moves here for work (Migration.ARRIVALS_STOP_OUT_OF_WORK). */
    static final double OUT_OF_WORK_FAR = CityNeeds.JOBLESS_FAR;

    /** The out-of-work rate's verdict: red far too high, amber high or short of hands, green between. */
    static String outOfWorkTone(double jobless) { return BuildScreen.verdict(CityNeeds.joblessLevel(jobless)); }

    /** GOING SHORT's verdict, on the share of people eating less than a basket (HouseholdBalance.getHungerRate()): NEEDS YOU's FOOD row's lines since UX4 (amber over 1%, red over 10% until then), as the sidebar's Food circle and the dashboard's HUNGRY. */
    static String goingShortTone(double hunger) {
        return BuildScreen.verdict(CityNeeds.level(hunger, CityNeeds.HUNGER_YELLOW, CityNeeds.HUNGER_RED, true));
    }

    /** OFF SICK's verdict: red over 12% of the workforce, amber over 6%. */
    static String sickTone(double sick) {
        return sick > .12 ? Palette.BAD : sick > .06 ? Palette.WARN : Palette.GOOD;
    }

    /* ------------------- what the page remembers between draws -------------------
     *
     * Only the moving parts and what the player opened. Every figure is read
     * from the model on every draw.
     * ------------------------------------------------------------------------- */

    /** The month at the last draw of the page being watched, or -1: a month landing on it counts LIVING HERE up. */
    private int shownMonth = -1;

    /** Whether the month's waterfall shows the last twelve months, from the history, instead. */
    boolean yearView = false;

    /** Which "details" are open, by name; kept while the game runs, as the page's place is. */
    final java.util.Set<String> detailsOpen = new java.util.HashSet<>();

    /** The groups the page's doors scroll to, as last drawn (UX20, REV-UX20): on the page in both forms, where a card behind Wide's "details" is not while its fold is shut. */
    Region monthAt, homesAt, workAt;

    /** The People page's kept nodes (Kept; study UP4): the page is drawn over them on each redraw. */
    final Kept.Pool pool = new Kept.Pool();

    /**
     * Household money's kept nodes (KP7): a pool of its own, since the two pages are two screens to keepMenu() - an
     * arrival at either forgets the pool it draws from, and People's nodes are never handed to Household money's.
     */
    final Kept.Pool moneyPool = new Kept.Pool();

    /** A new city or a load: nothing has just landed, and nothing of the last city's pages is kept. */
    void forget() {
        shownMonth = -1;
        pool.forget();
        moneyPool.forget();
        books = null;
        // The books' blocks' columns and the flow's height are the last city's household's (NewGameCheck 19): the next city's start as the first's did.
        placedFor = "";
        placed.clear();
        booksFlowTall = DOCK_FLOW_TALL;
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): no household of the last one's is open. */
    void leaveCity() {
        openCell = "";
        shownCell = "";
        revealOpened = false;
        // ...and the books' flow is looked at whole again, as Sectors' and Trade's are (NewGameCheck 19).
        booksCamera.fit();
    }

    void showPopulationInfoMenu() {
        // The count-up is for a page being watched as the month turns, as the clock's is: arriving, nothing moves.
        if (!"showPopulationInfoMenu".equals(ui.currentScreen)) shownMonth = -1;
        // ...and not at a clock too fast to follow (UserInterface.COUNT_UP_TOP): the figures are set at once.
        boolean landed = shownMonth >= 0 && shownMonth != ui.game.getMonth() && ui.countsUp();
        // Kept (study UP4): the page is drawn over last time's nodes on a redraw, each card in a scope of its own.
        ui.keepMenu("showPopulationInfoMenu", () -> showPopulationInfoMenu(), pool, () -> drawPage(landed));
        shownMonth = ui.game.getMonth();
    }

    /**
     * The People page itself, put in the window through setPage(): what keepMenu runs as a kept
     * draw from the pool, and what KeptBench runs kept and built new for KeptCheck. `landed`: a
     * month landed while the page was watched, and the headcount counts up and the month's bars grow.
     */
    void drawPage(boolean landed) {
        // UX9: the two forms each in a scope of their own, from the same view of the model (PanelPieces).
        if (narrow()) Kept.scope("panel", () -> drawPanelPage(landed));
        else Kept.scope("wide", () -> drawWidePage(landed));
    }

    /** Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page's methods ask this too. */
    boolean narrow() { return ui.narrowNow(); }

    /** The two pages of People, as the panel's tabs and the wide head's chips: the page itself, then Household money. */
    private static final String[] PANEL_PAGES = {"People", "Household money"};

    /** The scroller of the page drawn in the panel (PanelPieces.body), which the cells' doors scroll; null before the first panel draw. */
    private javafx.scene.control.ScrollPane panelBody;

    /* ---------------------------------------------------------------------
       THE PANEL'S FRAME (UX9, 2026-12-01)

       Beside the map the page is a head that stays (its two tabs) over a body
       that scrolls: the seven figures in two rows, who lives here, the month,
       why people come, the care, and then the rest of the page stacked as it
       stands. The path line over it has the title and the Back and Wide
       buttons, so there is no title head here.
       --------------------------------------------------------------------- */

    /** The page drawn in the panel: PanelPieces' head over its body. `landed`: a month landed while the page was watched. */
    private void drawPanelPage(boolean landed) {
        VBox column = PanelPieces.column();
        // UX20: one head, the worst three alarms, six groups, and the care as one line (mockup 1 of UX19A).
        VBox head = Kept.scope("head card", this::headCard);
        column.getChildren().add(head);
        column.getChildren().addAll(Kept.scope("alarms", this::alarmRows));
        Pieces.Waterfall[] grow = new Pieces.Waterfall[1];
        column.getChildren().add(Kept.scope("who", this::whoGroup));
        column.getChildren().add(monthAt = Kept.scope("month", this::monthGroup));
        column.getChildren().add(Kept.scope("why", this::whyGroup));
        column.getChildren().add(homesAt = Kept.scope("homes", this::homesGroup));
        column.getChildren().add(workAt = Kept.scope("work", this::workGroup));
        column.getChildren().add(Kept.scope("outside", this::outsideGroup));
        column.getChildren().add(Kept.scope("care", this::careLine));

        javafx.scene.layout.FlowPane tabs = Kept.scope("pages", () -> PanelPieces.tabs(PANEL_PAGES, PANEL_PAGES[0], name -> {
            if (name.equals(PANEL_PAGES[1])) showHouseholdMenu();
        }));
        javafx.scene.control.ScrollPane scroller = PanelPieces.body(ui, column);
        panelBody = scroller;
        ui.setPage(PanelPieces.page(PanelPieces.head(tabs), scroller));
        settle(landed, head, grow);
    }

    /** The page's two moving parts as the month turns: the headcount counts and the bars grow on a month that landed, and a count still running is stopped otherwise. */
    private void settle(boolean landed, javafx.scene.Node vitals, Pieces.Waterfall[] grow) {
        // A month that landed while the page was watched: the headcount counts and the month's bars grow.
        if (landed) {
            countUp(vitals);
            if (grow[0] != null) grow[0].animate(COUNT_MILLIS);
        } else {
            // ...and otherwise a count still running from the month before is stopped (KP1: the clock sped past
            // COUNT_UP_TOP), or it would write that month's figure over this one's. The bars may finish growing.
            Label figure = headcount(vitals);
            javafx.animation.Animation running = figure == null ? null : Kept.animationOf(figure);
            if (running != null) running.stop();
        }
    }

    /** The wide page: today's, the frame over the page's own scroller. */
    private void drawWidePage(boolean landed) {
        VBox page = widePage();
        page.getChildren().add(Kept.scope("head", () -> pageHead("People", Palette.PEOPLE, null, null, STILL_FAKED,
                pageChips(true))));

        // UX20: the same head, alarms and six groups as the panel, the groups two across, each with the page's old card behind "details".
        VBox head = Kept.scope("head card", this::headCard);
        page.getChildren().add(head);
        page.getChildren().addAll(Kept.scope("alarms", this::alarmRows));
        Pieces.Waterfall[] grow = new Pieces.Waterfall[1];
        VBox left = Kept.column(Palette.GAP);
        left.getChildren().addAll(
                Kept.scope("who", this::whoGroup),
                today("who", "the pyramid against a settled city's", this::pyramidCard),
                monthAt = Kept.scope("month", this::monthGroup),
                today("month", "the month as a waterfall, and who came and who left", () -> monthCard(grow)),
                Kept.scope("why", this::whyGroup),
                today("why", "the draw as a bridge of boxes", this::bridgeCard));
        VBox right = Kept.column(Palette.GAP);
        right.getChildren().addAll(
                homesAt = Kept.scope("homes", this::homesGroup),
                today("homes", "the homes' gauge, the households' treemap and every shape by pay tier", () ->
                        Kept.column(Palette.GAP, Kept.scope("homes card", this::homesCard), Kept.scope("households", this::householdsCard))),
                workAt = Kept.scope("work", this::workGroup),
                today("work", "the skill ladder, the licensed professions and every post in the city", () -> Kept.scope("work card", this::workCard)),
                Kept.scope("outside", this::outsideGroup),
                today("outside", "the five tiles with their histories, the pool's month and the table by age",
                        () -> Kept.column(Palette.GAP, Kept.scope("outside row", this::outsideRow).toArray(new javafx.scene.Node[0]))));
        javafx.scene.layout.GridPane columns = equalColumns(2, Palette.GAP);
        columns.add(left, 0, 0);
        columns.add(right, 1, 0);
        javafx.scene.layout.GridPane.setValignment(left, javafx.geometry.VPos.TOP);
        javafx.scene.layout.GridPane.setValignment(right, javafx.geometry.VPos.TOP);
        page.getChildren().add(columns);
        page.getChildren().add(Kept.scope("care", this::careLine));
        page.getChildren().add(today("vitals", "the seven figures the page's head had", this::vitals));

        ui.setPage(page);
        settle(landed, head, grow);
    }

    /** How long the headcount counts and the month's bars grow when a month lands (Jerus's "fun": the number moves). */
    static final double COUNT_MILLIS = 600;

    /** The two-chip strip in both pages' wide heads: People, then Household money, the open one marked and no arrows (UX9: the way back is the path line's). */
    javafx.scene.layout.FlowPane pageChips(boolean onPeople) {
        String[] names = PANEL_PAGES;
        javafx.scene.layout.FlowPane chips = chipStrip(names, onPeople ? names[0] : names[1], Palette.SIZE_LABEL,
                name -> {
                    if (name.equals(names[0]) && !onPeople) showPopulationInfoMenu();
                    else if (name.equals(names[1]) && onPeople) showHouseholdMenu();
                });
        chips.setAlignment(Pos.CENTER_RIGHT);
        chips.setPrefWrapLength(320);
        chips.setMinWidth(Region.USE_PREF_SIZE);
        return chips;
    }

    /**
     * What the model does not do yet: the four lines of the old page's eight
     * that are still true (0.7.27). Cut as no longer true: births respond to
     * care (Healthcare.birthFactor()), education gates work (the ladder and
     * the licences), the households remember (since 2026-09-11), and crowding
     * costs (RealEstate's scarcity rent and Migration.affordabilityPull()).
     */
    static final String STILL_FAKED = "What this model does not do yet:\n"
            + "· Nobody has an age. Each band holds a mean, so an intake spreads out rather than "
            + "moving through as a wave.\n"
            + "· Mortality is one figure per band, so an adult of twenty carries the same risk as "
            + "one of sixty-nine.\n"
            + "· Arrivals copy the city's age mix, so a growing city imports its own dependency "
            + "ratio. Real migrants skew young.\n"
            + "· No multi-generational households, and couples share one tier.";

    /* =====================================================================
       THE PAGE AS SIX GROUPS (UX20, UX19A's mockup 1)

       One head (who lives here, the month's move, the draw, four companions), the town's worst three alarms each with the door
       that mends it, then six groups each with its icon - who lives here, this month, why they come, homes and households,
       work, outside the families - and one line for the care, which is Services' Health's. The panel draws them one under
       another; Wide draws the same groups two across, with the page's old cards behind "details" so that nothing the page
       said is lost. What the page says is worked out here without a node (head(), alarms() and the word methods below), from
       the model's getters; the drawing lays it out.
       ===================================================================== */

    /** The page's head (UX20): the headcount, the month's move with who came and who left, the sentence of the draw, and four companions as {label, figure, note}. */
    record Head(String count, String move, String draw, List<String[]> companions) { }

    Head head() {
        PopulationCohorts cohorts = ui.game.getCohorts();
        FamilyModel families = ui.game.getFamilies();
        Month m = month(false);
        double net = m.net();
        String move = (net >= .5 ? "▲ " : net <= -.5 ? "▼ " : "") + flowText(Math.abs(net)) + " this month · "
                + flowText(m.in()) + " came, " + flowText(m.out()) + " left";
        Bridge b = bridge();
        double gap = b.living() - b.draws();
        String draw = !drawStruck() ? "The month's draw has not been struck yet."
                : gap >= .5 ? "The city draws " + people(b.draws()) + ": " + people(gap) + " more live here than it draws."
                : gap <= -.5 ? "The city draws " + people(b.draws()) + ": room for " + people(-gap) + " more."
                : "The city draws " + people(b.draws()) + ", as many as live here.";
        double total = cohorts.total();
        // No model total counts the people outside the families: the adults outside, the children who live with them and the orphans are three getters, summed.
        double outside = families.getOutsideAdults() + families.getOutsideDependantsTotal() + families.getOrphansTotal();
        List<String[]> companions = List.of(
                new String[] {"Working age", people(cohorts.workingAge()), total > 0 ? String.format("%.0f%%", cohorts.workingAge() / total * 100) : ""},
                new String[] {"Households", people(families.totalHouseholds()), String.format("%.2f a home", families.averageHouseholdSize())},
                new String[] {"Each 100 working", String.format("carry %.0f", cohorts.dependencyRatio()), ""},
                new String[] {"Live outside a family", people(outside), ""});
        return new Head(formatter.format(ui.game.getPopulationManager().getPopulation()), move, draw, companions);
    }

    /**
     * One of the town's alarms (UX20): what it is (the kind keeps its nodes), its level (2 red, 1 amber), its icon and tone,
     * the figure, its words, what lies behind it, and the door that mends it ("schools", "build", "death", "health", "books",
     * or "who:" and an outside tile's name).
     */
    record Alarm(String kind, int level, String icon, String tone, String figure, String line, String why, String door) { }

    /**
     * The alarms the model's figures raise, the worst first: red before amber, and within a level in the order of harm -
     * the dead unburied, an outbreak, the idle, the unhoused, the hungry, the doubled-up homes, the orphans, a full burial
     * ground, death care filling, the sick. The page draws the first three; none is "Nothing needs you here".
     */
    List<Alarm> alarms() {
        List<Alarm> out = new ArrayList<>();
        PopulationManager pm = ui.game.getPopulationManager();
        FamilyModel families = ui.game.getFamilies();
        Healthcare service = ui.game.getHealthcare();
        Health health = ui.game.getHealth();
        if (service.isOverwhelmed()) {
            out.add(new Alarm("unburied", 2, Icons.DEATH, Palette.BAD, people(service.getUnburied()), "lying unburied",
                    String.format("adding %.0f points to the sick rate: build a cemetery or a crematorium", health.getUnburiedRate() * 100), "death"));
        }
        if (health.isOutbreak()) {
            out.add(new Alarm("outbreak", 2, Icons.HEALTH, Palette.BAD, "Outbreak", String.format("month %d, %.1f%% off sick",
                    Math.max(1, ui.game.getMonth() - health.getOutbreakStarted() + 1), health.getSickRate() * 100),
                    "Services › Health says what drives it", "health"));
        }
        double jobless = pm.getUnemploymentRate();
        int idle = CityNeeds.joblessLevel(jobless);
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        if (idle > 0) {
            String tone = BuildScreen.verdict(idle);
            if (jobless >= OUT_OF_WORK_SHORT) {
                out.add(new Alarm("idle", idle, Icons.BRIEFCASE, tone, String.format("%.1f%%", jobless * 100),
                        "out of work: " + people(pm.getUnemployed()) + " with nothing to do", idleWhy(unfilled), "schools"));
            } else {
                out.add(new Alarm("idle", idle, Icons.BRIEFCASE, tone, people(unfilled), "posts stand empty: nobody is spare to take them",
                        idleWhy(unfilled), "schools"));
            }
        }
        double[] noDoor = unhousedByBand();
        double unhoused = 0;
        for (double v : noDoor) unhoused += v;
        if (unhoused >= .5) {
            out.add(new Alarm("nohome", 2, Icons.HOMES, Palette.BAD, people(unhoused), "with no home", byBand(noDoor), "who:No home"));
        }
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        String hungry = goingShortToneOf(bal);
        if (bal.isHungerMeasured() && bal.getHungryPeople() >= .5 && (Palette.BAD.equals(hungry) || Palette.WARN.equals(hungry))) {
            out.add(new Alarm("hunger", Palette.BAD.equals(hungry) ? 2 : 1, Icons.FOOD, hungry, String.format("%.1f%%", bal.getHungerRate() * 100),
                    "going short of food", goingShortNote(), "books"));
        }
        Homes h = homes();
        if (h.doubled() >= .5 || h.isShort()) {
            String tone = h.housed() ? Palette.WARN : h.tone();
            String why = (h.spare() < .5 ? "no spare home stands" : people(h.spare()) + " spare homes stand")
                    + (h.onSite() < .5 ? " and none is on site" : " and " + people(h.onSite()) + " are on site");
            out.add(new Alarm("homes", Palette.BAD.equals(tone) ? 2 : 1, Icons.HOMES, tone,
                    h.isShort() ? people(-h.spare()) : people(h.doubled()),
                    h.isShort() ? "households short of a door" : (isOne(h.doubled()) ? "household" : "households") + " doubled up, two to a home", why, "build"));
        }
        double orphans = families.getOrphansTotal();
        if (orphans >= .5) {
            ShortRow fed = orphansRow();
            double[] orphanBands = new double[AgeBand.values().length];
            for (AgeBand band : AgeBand.values()) orphanBands[band.ordinal()] = families.getOrphans(band);
            out.add(new Alarm("orphans", 1, Icons.CHILD, Palette.WARN, people(orphans),
                    (isOne(orphans) ? "orphan, " : "orphans, ") + (fed == null ? "no basket counted yet" : fed.gotWords().replaceFirst("^got ", "fed ")),
                    andList(byBand(orphanBands)) + ", in nobody's household", "who:Orphans"));
        }
        if (!service.isOverwhelmed() && ui.servicesScreen.groundFull()) {
            String tone = ui.servicesScreen.groundFullTone();
            out.add(new Alarm("ground", Palette.BAD.equals(tone) ? 2 : 1, Icons.DEATH, tone, "Full", "every burial plot is taken: the ground is full",
                    "the land never comes back: whoever dies now is cremated, or left where they fell, until there is a crematorium or another cemetery", "death"));
        }
        if (ui.servicesScreen.deathCareFilling()) {
            boolean crematoria = service.getCremationUtilisation() >= Healthcare.STRAINED;
            double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
            out.add(new Alarm("filling", 1, Icons.DEATH, Palette.WARN,
                    crematoria ? String.format("%.0f%%", service.getCremationUtilisation() * 100) : String.format("%,.0f", service.monthsOfPlotsLeft(plots)),
                    crematoria ? "of what the crematoria can handle is used" : "months of burial plots left at this rate",
                    "a cemetery is a stock, not a rate: it is fine until the month it is full", "death"));
        }
        double sick = health.getSickRate();
        String sickTone = sickTone(sick);
        if (Palette.BAD.equals(sickTone) || Palette.WARN.equals(sickTone)) {
            out.add(new Alarm("sick", Palette.BAD.equals(sickTone) ? 2 : 1, Icons.HEALTH, sickTone, String.format("%.1f%%", sick * 100),
                    "off sick: " + people(pm.getWorkforce() * sick) + " of the workforce", "Services › Health says what drives it", "health"));
        }
        out.sort((x, y) -> Integer.compare(y.level(), x.level()));
        return out;
    }

    /** What lies behind the idle (the alarm's, the mock's): who queues for the posts that ask no diploma, and the posts that stand empty and what they want. */
    String idleWhy(long unfilled) {
        Rung none = null;
        for (Rung r : ladder()) if (r.band() == WageBand.NONE) none = r;
        String queue = none == null ? "" : people(none.queue()) + " queue for " + people(none.open()) + " posts that ask no diploma";
        String empty = unfilled <= 0 ? "" : people(unfilled) + " posts stand empty" + (wantedBands().isEmpty() ? "" : ", wanting " + wantsWords());
        return queue.isEmpty() ? empty : empty.isEmpty() ? queue : queue + "; " + empty;
    }

    /** The bands above no diploma whose open posts outnumber everyone queueing for them: the posts that stand empty for want of the diploma, college or university. */
    List<String> wantedBands() {
        List<String> out = new ArrayList<>();
        for (Rung r : ladder()) if (r.band() != WageBand.NONE && r.open() > r.queue() + .5) out.add(r.band().label().toLowerCase());
        return out;
    }

    /** "a diploma or college": the bands wantedBands() names, as the posts want them. */
    String wantsWords() {
        List<String> wants = wantedBands();
        if (wants.size() > 2) return (wants.contains("diploma") ? "a diploma" : wants.get(0)) + " or more";
        return (wants.contains("diploma") ? "a " : "") + String.join(" or ", wants);
    }

    /** "2 babies · 2 teens" as a sentence's list: "2 babies and 2 teens". */
    static String andList(String dotted) {
        String[] parts = dotted.split(" · ");
        if (parts.length < 2) return dotted;
        return String.join(", ", java.util.Arrays.copyOf(parts, parts.length - 1)) + " and " + parts[parts.length - 1];
    }

    /** A cause of death or of leaving, short enough for a tile's note: the parts of its words that say who. */
    static String shortCause(String name) {
        return name.replace(" they did not get over", "").replace(", childbirth and the like", "").replace("aged out at 120", "aged out");
    }

    /** The three largest causes a month's slices name, of those of anybody, as a tile's note (the tip has them all); `none` where there are none. */
    static String causes(List<Slice> parts, String none) {
        List<Slice> by = new ArrayList<>(parts);
        by.sort((a, b) -> Double.compare(b.amount(), a.amount()));
        List<String> names = new ArrayList<>();
        for (Slice s : by) if (s.amount() >= .5 && names.size() < 3) names.add(shortCause(s.name()));
        return names.isEmpty() ? none : String.join("; ", names);
    }

    /** What hovering a month's tile says: each part with its figure, one under another. */
    static String partsTip(String head, List<Slice> parts) {
        StringBuilder s = new StringBuilder(head);
        for (Slice p : parts) if (p.amount() >= .5) s.append('\n').append(flowText(p.amount())).append(' ').append(p.name());
        return s.toString();
    }

    /** A band's icon on the pyramid's rows (UX20). */
    static String bandIcon(AgeBand b) {
        return switch (b) {
            case BABY -> Icons.BIRTH;
            case CHILD -> Icons.CHILD;
            case TEEN -> Icons.BACKPACK;
            case ADULT -> Icons.BRIEFCASE;
            case SENIOR -> Icons.CANE;
            default -> Icons.WHEELCHAIR;
        };
    }

    /** A household shape's icon on the households' chips (UX20), from who is in it: a baby, a child, the retired, one adult, or a home of grown people. */
    static String shapeIcon(Piece p) {
        int[] in = p.members();
        if (in[AgeBand.BABY.ordinal()] > 0) return Icons.BIRTH;
        if (in[AgeBand.CHILD.ordinal()] + in[AgeBand.TEEN.ordinal()] > 0) return Icons.CHILD;
        if (in[AgeBand.ADULT.ordinal()] == 0) return Icons.CANE;
        return in[AgeBand.ADULT.ordinal()] == 1 ? Icons.POPULATION : Icons.HOMES;
    }

    /** The households bar's three teals, taken in turn so neighbours differ. */
    private static final String[] SHADES = {Palette.PEOPLE_DARK, Palette.PEOPLE, Palette.PEOPLE_LIGHT};

    /** How many shapes of household the households' chips name before "+n more". */
    private static final int SHAPES_NAMED = 6;

    /** The fold of Wide's households card that "every shape, wide" opens. */
    private static final String HOMES_FOLD = "today-homes";

    /** The key in the head's properties that marks the headcount's label, for the count-up. */
    private static final String HEAD_COUNT = "people.head.count";

    /* ------------------------------ the page's drawing ------------------------------ */

    /** The head (UX20): LIVING HERE's count and the month's move over the draw's sentence, and the four companions beside them. */
    VBox headCard() {
        Head h = head();
        Label caption = Kept.label("LIVING HERE");
        caption.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        // Whole at any count: a short headcount (670) would otherwise leave the column narrower than the caption, and cut it.
        caption.setMinWidth(Region.USE_PREF_SIZE);
        Label count = figure(h.count(), 28, Palette.TEXT_HEAD);
        Label move = words(h.move(), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        // The caption over the count are one column of two labels (KeptBench.livingHere() reads the count as the second); the move stands beside them.
        VBox big = Kept.column(0, caption, count);
        HBox line = Kept.row(10, big, move);
        line.setAlignment(Pos.BOTTOM_LEFT);
        VBox left = Kept.column(4, line, words(h.draw(), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);
        int across = narrow() ? 2 : 4;
        javafx.scene.layout.GridPane companions = equalColumns(across, 14);
        companions.setMinWidth(Region.USE_PREF_SIZE);
        companions.setPrefWidth(narrow() ? 230 : 560);
        companions.setMaxWidth(narrow() ? 230 : 560);
        for (int i = 0; i < h.companions().size(); i++) {
            String[] c = h.companions().get(i);
            companions.add(Kept.scope(c[0], () -> companion(c)), i % across, i / across);
        }
        HBox top = Kept.row(16, left, companions);
        top.setAlignment(Pos.TOP_LEFT);
        VBox c = card(6);
        c.getChildren().add(top);
        // The count-up finds the headcount by this mark (headcount()).
        c.getProperties().put(HEAD_COUNT, count);
        return c;
    }

    /** One of the head's companions: its small caps name, its figure and its note. */
    private VBox companion(String[] c) {
        Label name = Kept.label(c[0].toUpperCase());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMinHeight(Region.USE_PREF_SIZE);
        VBox box = Kept.column(1, name, figure(c[1], Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        if (!c[2].isEmpty()) box.getChildren().add(Kept.scope("note", () -> PanelPieces.note(c[2], Palette.TEXT_MUTED)));
        box.setMinWidth(0);
        return box;
    }

    /** The town's worst three alarms, each a row with the way to mend it, or the one line when nothing is wrong. */
    List<javafx.scene.Node> alarmRows() {
        List<Alarm> all = alarms();
        List<javafx.scene.Node> out = new ArrayList<>();
        if (all.isEmpty()) {
            out.add(Kept.scope("well", () -> PanelPieces.allWell("Nothing needs you here")));
            return out;
        }
        for (int i = 0; i < Math.min(3, all.size()); i++) {
            Alarm a = all.get(i);
            out.add(Kept.scope(a.kind(), () -> PanelPieces.alarm(a.icon(), a.tone(), a.figure(), a.line(), a.why(), alarmDoor(a))));
        }
        return out;
    }

    /** The way out of an alarm: a door to the page that mends it, or the page's one build button, which is the homes' as it stands today. */
    private javafx.scene.Node alarmDoor(Alarm a) {
        if (a.door().equals("build")) return PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.HOMES));
        if (a.door().startsWith("who:")) {
            String who = a.door().substring(4);
            return Pieces.doorPill("Who they are", Icons.POPULATION, Palette.ACCENT, () -> openOutside(who));
        }
        // A door that names a page carries that page's icon (Jerus, 12-02: a pictogram wherever a page is named).
        return switch (a.door()) {
            case "schools" -> Pieces.doorPill("Schools", Icons.SCHOOLHOUSE, Palette.ACCENT, () -> ui.servicesScreen.open("Education", ServicesScreen.SCHOOLS));
            case "death" -> Pieces.doorPill("Death care", Icons.DEATH, Palette.ACCENT, () -> ui.servicesScreen.open("Health", "Death care"));
            case "health" -> Pieces.doorPill("Services › Health", Icons.HEALTH, Palette.ACCENT, () -> ui.servicesScreen.open("Health", ServicesScreen.OVERVIEW));
            default -> Pieces.doorPill("Household money", Icons.COIN, Palette.ACCENT, this::showHouseholdMenu);
        };
    }

    /** A group (UX20): its head with its icon, then what it holds, on one card. */
    private VBox group(String icon, String title, String hint, javafx.scene.Node right, javafx.scene.Node... body) {
        VBox c = card(8);
        c.getChildren().add(PanelPieces.groupHead(icon, Palette.PEOPLE, title, hint, right));
        for (javafx.scene.Node n : body) if (n != null) c.getChildren().add(n);
        return c;
    }

    /** WHO LIVES HERE: the six bands as rows, each with its icon, a bar against the adults, the count and the share. */
    VBox whoGroup() {
        PopulationCohorts cohorts = ui.game.getCohorts();
        double adults = cohorts.share(AgeBand.ADULT);
        VBox rows = Kept.column(6);
        for (AgeBand b : AgeBand.values()) rows.getChildren().add(Kept.scope(b, () -> bandRow(b, cohorts, adults)));
        return group(Icons.POPULATION, "Who lives here", "by age · the bar against the adults", null, rows);
    }

    private HBox bandRow(AgeBand b, PopulationCohorts cohorts, double adults) {
        Label name = words(b.getLabel(), Palette.SIZE_BODY, Palette.TEXT_BODY);
        name.setWrapText(false);
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label age = words(ages(b), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        age.setWrapText(false);
        age.setMinWidth(Region.USE_PREF_SIZE);
        HBox who = Kept.row(6, name, age);
        who.setAlignment(Pos.BASELINE_LEFT);
        who.setMinWidth(130);
        who.setPrefWidth(130);
        SegmentBar bar = segmentBar(List.of(Segment.of(cohorts.share(b), bandColour(b))), adults > 0 ? adults : 1, null, 0, 10);
        bar.setMinWidth(40);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label count = figure(people(cohorts.get(b)), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        count.setMinWidth(58);
        count.setAlignment(Pos.CENTER_RIGHT);
        Label share = figure(String.format("%.1f%%", cohorts.share(b) * 100), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        share.setMinWidth(48);
        share.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(8, Pieces.icon(bandIcon(b), bandColour(b), 15), who, bar, count, share);
        row.setAlignment(Pos.CENTER_LEFT);
        Kept.tip(row, String.format("%s, %s: %s people, %.1f%% of the city%nA settled city: %.1f%%%n%.0f%% of them off sick",
                b.getLabel(), ages(b), people(cohorts.get(b)), cohorts.share(b) * 100, PopulationCohorts.equilibriumShare(b) * 100,
                ui.game.getSickness().share(b) * 100), 250);
        return row;
    }

    /** THIS MONTH (or the last twelve): born, died, moved in, moved out and the net as five tiles, with why in chips; the month and year switch is the head's. */
    VBox monthGroup() {
        Month m = month(yearView);
        javafx.scene.layout.FlowPane toggle = chipStrip(new String[] {"month", "year"}, yearView ? "year" : "month",
                Palette.SIZE_CAPTION, name -> {
                    yearView = "year".equals(name);
                    ui.redraw();
                });
        toggle.setAlignment(Pos.CENTER_RIGHT);
        toggle.setPrefWrapLength(160);
        toggle.setMinWidth(Region.USE_PREF_SIZE);
        VBox c = card(8);
        c.getChildren().add(PanelPieces.groupHead(Icons.ARRIVE, Palette.PEOPLE, yearView ? "The last twelve months" : "This month", null, toggle));
        if (!m.available()) {
            c.getChildren().add(Kept.scope("unavailable", () -> words("Not a year of history yet: the year shows once the city has lived thirteen "
                    + "months.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
            return c;
        }
        c.getChildren().add(Kept.scope("tiles", () -> PanelPieces.tiles(monthTiles(m))));
        List<String[]> events = new ArrayList<>(yearView ? List.<String[]>of() : monthEvents());
        if (!yearView && m.in() < .5 && drawStruck()) {
            Bridge b = bridge();
            events.add(new String[] {"nobody moved in: " + (b.living() >= b.draws() ? "the draw is full" : "arrivals are " + b.word()), Palette.TEXT_LABEL});
        }
        if (!events.isEmpty()) {
            c.getChildren().add(Kept.scope("events", () -> {
                javafx.scene.layout.FlowPane chips = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
                for (String[] ev : events) chips.getChildren().add(Kept.scope(ev[0].replaceAll("[0-9.,]+", "#"), () -> chip(ev[0], ev[1], Palette.SIZE_LABEL)));
                return chips;
            }));
        }
        return c;
    }

    /** The month's five tiles: the figures are the month's (month(year)), the notes say what made them up, and a click on who came or left opens who they were. */
    List<PanelPieces.Tile> monthTiles(Month m) {
        boolean crime = !yearView && ui.game.getMigration().getLastCrimeDepartures() >= .5;
        boolean broke = !yearView && ui.game.getMigration().getLastBankruptcyDepartures() >= .5;
        PanelPieces.Tile born = PanelPieces.Tile.of(Icons.BIRTH, "Born", signedPeople(m.born()), Palette.TEXT_HEAD, yearView ? "in the year" : "babies");
        PanelPieces.Tile died = PanelPieces.Tile.of(Icons.DEATH, "Died", signedPeople(-m.died()), Palette.TEXT_HEAD,
                yearView ? "in the year" : causes(m.deaths(), "nobody"));
        PanelPieces.Tile in = PanelPieces.Tile.of(Icons.ARRIVE, "Moved in", signedPeople(m.in()), Palette.TEXT_HEAD,
                m.in() < .5 ? "nobody came" : yearView ? "in the year" : "came to live here");
        PanelPieces.Tile out = PanelPieces.Tile.of(Icons.LEAVE, "Moved out", signedPeople(-m.out()), crime ? Palette.BAD : broke ? Palette.WARN : Palette.TEXT_HEAD,
                m.out() < .5 ? "nobody left" : yearView ? "in the year" : causes(m.leavers(), "left"));
        PanelPieces.Tile net = PanelPieces.Tile.of(Icons.POPULATION, "Net", signedPeople(m.net()), Palette.TEXT_HEAD,
                (Double.isFinite(m.start()) ? people(m.start()) : "—") + " → " + people(m.end()));
        if (!yearView) {
            died = died.to(partsTip("Died, by cause:", m.deaths()), null);
            in = in.to("Moved in: " + flowText(m.in()) + "\nClick for who they were.", this::arrivalsPopover);
            out = out.to(partsTip("Moved out, by why:", m.leavers()) + "\nClick for who they were.", this::departuresPopover);
        }
        return List.of(born, died, in, out, net);
    }

    /** WHY THEY COME: work, room and the draw as three rows, the bars on one scale against the town's head count, then the verdict and how much of the draw finds a home. */
    VBox whyGroup() {
        if (!drawStruck()) return group(Icons.MAGNET, "Why they come", "how big a town this good draws", null,
                Kept.scope("not struck", () -> words("The month's draw has not been struck yet: nothing has been drawn.", Palette.SIZE_BODY, Palette.TEXT_MUTED)));
        Bridge b = bridge();
        double scale = Math.max(b.living(), Math.max(b.draws(), Math.max(b.jobDraw(), b.homeDraw())));
        VBox rows = Kept.column(8,
                Kept.scope("work", () -> whyRow(Icons.BRIEFCASE, "Work", "jobs " + people(b.jobs()) + " × " + String.format("%.2f", b.perJob()) + " people · ¾",
                        b.jobDraw(), scale, Palette.PEOPLE, null, people(b.jobDraw()), "rent and crime " + times(b.jobsPull()))),
                Kept.scope("room", () -> whyRow(Icons.HOMES, "Room", "room for " + people(b.homesFor()) + " · ¼",
                        b.homeDraw(), scale, Palette.PEOPLE_LIGHT, null, people(b.homeDraw()),
                        "senior care " + times(b.senior()) + " · rent " + times(b.rent()) + " · crime " + times(b.crime()))),
                Kept.scope("draw", () -> whyRow(Icons.MAGNET, "The draw", "against " + people(b.living()) + " living here",
                        b.draws(), scale, Palette.PEOPLE_DARK, new Tick(b.living(), Palette.TEXT_HEAD, 2, null, people(b.living()) + " living here"),
                        people(b.draws()), b.living() > b.draws() ? people(b.living() - b.draws()) + " short of the town" : roomWords(b.draws(), b.living()))));
        return group(Icons.MAGNET, "Why they come", "how big a town this good draws", null, rows, housingRow(b),
                whyBox(b, narrow() ? PanelPieces.CARD_WIDE - 110 : 520));
    }

    /** One row of the draw: its icon, name and what it is made of, a bar on the draw's scale, and the figure with the pulls that scale it. */
    private HBox whyRow(String icon, String name, String sub, double amount, double scale, String colour, Tick tick, String figure, String note) {
        Label n = words(name, Palette.SIZE_BODY, Palette.TEXT_HEAD);
        Label s = words(sub, Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        VBox said = Kept.column(1, n, s);
        said.setMinWidth(0);
        said.setPrefWidth(150);
        said.setMaxWidth(150);
        SegmentBar bar = segmentBar(List.of(Segment.of(amount, colour)), scale > 0 ? scale : 1, tick == null ? null : List.of(tick), 0, 10);
        bar.setMinWidth(40);
        HBox.setHgrow(bar, Priority.ALWAYS);
        VBox figures = Kept.column(1, figure(figure, Palette.SIZE_SECTION, Palette.TEXT_HEAD), PanelPieces.note(note, Palette.TEXT_MUTED));
        figures.setAlignment(Pos.CENTER_RIGHT);
        figures.setMinWidth(130);
        figures.setPrefWidth(130);
        figures.setMaxWidth(130);
        HBox row = Kept.row(8, Pieces.icon(icon, Palette.PEOPLE, 15), said, bar, figures);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** HOMES AND HOUSEHOLDS: four tiles, the households as one bar by shape with the largest named, and "light the homes on the map". */
    VBox homesGroup() {
        Homes h = homes();
        FamilyModel families = ui.game.getFamilies();
        boolean pinched = h.spare() < .5 && (h.doubled() >= .5 || h.shares() >= .5 || h.isShort());
        List<PanelPieces.Tile> tiles = List.of(
                PanelPieces.Tile.of(Icons.HOMES, "Homes", people(h.built()), Palette.TEXT_HEAD, h.spare() < .5 ? "all lived in" : people(h.spare()) + " empty").to(h.whole(), null),
                PanelPieces.Tile.of(Icons.HOUSE_TWO, "Doubled up", people(h.doubled()), h.doubled() >= .5 ? Palette.WARN : Palette.TEXT_HEAD,
                        h.doubled() >= .5 ? "two to a home" : "nobody"),
                PanelPieces.Tile.of(Icons.PLUS, "Spare", people(Math.max(0, h.spare())), pinched ? Palette.WARN : Palette.TEXT_HEAD,
                        h.spare() >= .5 ? "to move to" : "none to move to"),
                PanelPieces.Tile.of(Icons.CRANE, "On site", people(h.onSite()), Palette.TEXT_HEAD, h.onSite() >= .5 ? "homes building" : "nothing building"));
        HBox light = iconDoor(Icons.PIN, "light the homes on the map", this::lightHomes);
        light.setAlignment(Pos.CENTER_RIGHT);

        List<List<Piece>> strips = mosaic();
        List<Piece> shapes = new ArrayList<>(strips.get(0));
        shapes.addAll(strips.get(1));
        shapes.sort((a, b) -> Double.compare(b.count(), a.count()));
        double total = families.totalHouseholds(), retired = families.retiredHouseholds();
        Label said = words(people(total) + " households: " + people(retired) + " retired, " + people(total - retired) + " families", Palette.SIZE_BODY, Palette.TEXT_LABEL);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox sayLine = Kept.row(8, said);
        sayLine.setAlignment(Pos.CENTER_LEFT);
        if (narrow()) sayLine.getChildren().add(Pieces.door("every shape, wide", Palette.ACCENT, () -> {
            detailsOpen.add(HOMES_FOLD);
            if (ui.frame != null) ui.frame.widen(true);
        }));
        List<Segment> parts = new ArrayList<>();
        for (int i = 0; i < shapes.size(); i++) {
            Piece p = shapes.get(i);
            parts.add(new Segment(p.count(), SHADES[i % SHADES.length], false, null, null, p.full() + ": " + people(p.count()), null));
        }
        javafx.scene.layout.FlowPane chips = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
        for (int i = 0; i < Math.min(SHAPES_NAMED, shapes.size()); i++) {
            Piece p = shapes.get(i);
            chips.getChildren().add(Kept.scope(p.name(), () -> PanelPieces.iconChip(p.name() + " " + people(p.count()), Palette.TEXT_LABEL, shapeIcon(p))));
        }
        if (shapes.size() > SHAPES_NAMED) {
            chips.getChildren().add(Kept.scope("more", () -> chip("+" + (shapes.size() - SHAPES_NAMED) + " more", Palette.TEXT_MUTED, Palette.SIZE_LABEL)));
        }
        VBox sub = Kept.column(6, sayLine);
        if (!parts.isEmpty()) sub.getChildren().add(segmentBar(parts, 0, null, 0, 14));
        sub.getChildren().add(chips);
        sub.setStyle("-fx-padding: 9 11 9 11; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + Palette.EDGE + ";");
        return group(Icons.HOMES, "Homes and households", null, light, Kept.scope("tiles", () -> PanelPieces.tiles(tiles)), sub);
    }

    /** A door with the icon of what it opens before it (UX20: a pictogram wherever a page or a lens is named), at the label's size. */
    private static HBox iconDoor(String icon, String words, Runnable go) {
        HBox door = Kept.row(4, Pieces.icon(icon, Palette.ACCENT, 12), Pieces.door(words, Palette.ACCENT, go));
        door.setAlignment(Pos.CENTER_LEFT);
        return door;
    }

    /** "Light the homes on the map": the map's lit set is every building the homes' count counts (those with a housing recipe), and its legend leads back to this page. */
    private void lightHomes() {
        ui.frame.cards.light(() -> MapBuildings.of(ui.game, "people-homes", "Homes", t -> t.getHousingRecipe() != null),
                "People", this::showPopulationInfoMenu);
    }

    /** WORK: five tiles, the ladder by diploma with its posts open, queue, chance and pay, the licensed professions' posts as chips, and the minimum wage. */
    VBox workGroup() {
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        double jobless = pm.getUnemploymentRate();
        int idle = CityNeeds.joblessLevel(jobless);
        // The model has no getter for the workers beyond the posts: the one difference of two getters, the workforce less the posts.
        long surplus = pm.getWorkforce() - pm.getTotalJobs();
        List<PanelPieces.Tile> tiles = List.of(
                PanelPieces.Tile.of(Icons.STAFF, "Workers", people(pm.getWorkforce()), Palette.TEXT_HEAD, null),
                PanelPieces.Tile.of(Icons.BRIEFCASE, "Posts", people(pm.getTotalJobs()), Palette.TEXT_HEAD, null),
                PanelPieces.Tile.of(Icons.TICK, "In a job", people(pm.getJobsFilled()), Palette.TEXT_HEAD, null),
                PanelPieces.Tile.of(Icons.ALERT, "Unfilled", people(unfilled), unfilled > 0 ? Palette.WARN : Palette.TEXT_HEAD,
                        unfilled <= 0 ? "none stand empty" : wantedBands().isEmpty() ? "stand empty" : "want " + wantsWords()),
                PanelPieces.Tile.of(Icons.POPULATION, "Looking", people(pm.getUnemployed()), idle > 0 && jobless >= OUT_OF_WORK_SHORT ? BuildScreen.verdict(idle) : Palette.TEXT_HEAD,
                        surplus > 0 ? people(surplus) + " too many" : null));

        List<Rung> rungs = ladder();
        double scale = 0;
        for (Rung r : rungs) scale = Math.max(scale, Math.max(r.open(), r.queue()));
        double ladderScale = scale;
        String pulled = pulledWords();
        VBox ladder = Kept.column(6);
        for (Rung r : rungs) ladder.getChildren().add(Kept.scope(r.band(), () -> rungLines(r, ladderScale, pulled)));
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, Palette.GAP_TIGHT);
        key.getChildren().addAll(ladderKey());

        javafx.scene.layout.FlowPane professions = Kept.scope("professions", () -> {
            javafx.scene.layout.FlowPane f = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
            for (EducationType type : EducationType.values()) {
                if (!type.isProfessional()) continue;
                JobType job = type.licenses();
                long posts = pm.getJobs()[job.ordinal()];
                double held = pm.getLicensed(job);
                if (posts <= 0 && held < .5) continue;
                f.getChildren().add(Kept.scope(type, () -> chip(String.format("%s %s of %s · %s",
                        ui.buildScreen.jobPlural(job), people(held), people(posts), times(market.licencePremium(job))),
                        held < posts ? Palette.BAD : Palette.TEXT_LABEL, Palette.SIZE_LABEL)));
            }
            return f;
        });
        VBox licensed = Kept.scope("licensed", () -> Kept.column(Palette.GAP_TIGHT,
                words("Licensed: filled of posts, and what a licence pays", Palette.SIZE_LABEL, Palette.TEXT_LABEL), professions));
        Label wage = words(String.format("Minimum wage %s a month; unskilled work goes for %s at the going rate.%s",
                cash(market.cashMinimumWage()), cash(market.cashGoingRate()), wantedNote(ui.game.getWantedPosts())), Palette.SIZE_BODY, Palette.TEXT_MUTED);
        return group(Icons.BRIEFCASE, "Work", "is there work, and who can do it", null, Kept.scope("tiles", () -> PanelPieces.tiles(tiles)), ladder, key,
                professions.getChildren().isEmpty() ? null : licensed, wage);
    }

    /** OUTSIDE THE FAMILIES: five tiles, a click on one opens who they are, and the EI line with the way to its dial. */
    VBox outsideGroup() {
        double jobless = ui.game.getPopulationManager().getUnemploymentRate();
        int idle = CityNeeds.joblessLevel(jobless);
        List<PanelPieces.Tile> tiles = new ArrayList<>();
        for (Tile t : outsideTiles()) {
            String tone = t.name().equals("Out of work") ? (idle > 0 && jobless >= OUT_OF_WORK_SHORT ? BuildScreen.verdict(idle) : t.tone())
                    : t.name().equals("Orphans") && Palette.BAD.equals(t.tone()) ? Palette.WARN : t.tone();
            tiles.add(PanelPieces.Tile.of(t.icon(), t.name(), people(t.count()), tone, t.split()).to(outsideTip(t), n -> openOutside(t.name())));
        }
        Pool p = pool();
        String says = "EI paid " + money(p.paid()) + " this month" + (p.perClaimant() > 0 ? ", " + moneyFull(p.perClaimant()) + " a claimant" : "")
                + "; the premiums, " + String.format("%.2f%%", p.premiumRate() * 100) + " of wages. " + p.cover();
        Label eiWords = words(says, Palette.SIZE_BODY, Palette.TEXT_LABEL);
        HBox.setHgrow(eiWords, Priority.ALWAYS);
        HBox ei = Kept.row(8, Pieces.icon(Icons.COIN, Palette.TEXT_LABEL, 15), eiWords,
                iconDoor(Icons.POLICY, "the EI dial", () -> ui.governmentScreen.openPolicy("Promises", "Out of work")));
        ei.setAlignment(Pos.CENTER_LEFT);
        ei.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: " + Palette.EDGE + ";");
        return group(Icons.FLAG, "Outside the families", "nobody's household, and no wage", null, Kept.scope("tiles", () -> PanelPieces.tiles(tiles)), ei);
    }

    /** The care as one line (UX20): the four rings' figures as Services says them, and the door to Services › Health, where the four cards are. */
    HBox careLine() {
        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        String says = "general " + ui.servicesScreen.careWords(CareType.GENERAL, all).ring() + " · childcare " + ui.servicesScreen.careWords(CareType.CHILDCARE, all).ring()
                + " · senior " + ui.servicesScreen.careWords(CareType.SENIOR, all).ring() + " · death " + ui.servicesScreen.deathWords(all).ring();
        Label name = Kept.label("Care");
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label words = words(says, Palette.SIZE_BODY, Palette.TEXT_LABEL);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox row = Kept.row(8, Pieces.icon(Icons.HEALTH, Palette.PEOPLE, 15), name, words,
                Pieces.door("Services › Health", Palette.ACCENT, () -> ui.servicesScreen.open("Health", ServicesScreen.OVERVIEW)));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 12 8 12; " + Palette.block(Palette.RAISED, Palette.EDGE));
        return row;
    }

    /** A fold of Wide's holding one of the page's old cards, made only while it is open: nothing the page said before is lost. */
    private VBox today(String name, String caption, java.util.function.Supplier<javafx.scene.Node> card) {
        String key = "today-" + name;
        return Kept.scope(key, () -> details(key, caption, detailsOpen.contains(key) ? card.get() : null));
    }

    /* =====================================================================
       THE WORDS. Everything the page says, worked out without a node, each
       from the model's own getters. The drawing further down lays them out.
       ===================================================================== */

    /** One of the vitals: what it reads, its note, its verdict and where its door goes. */
    record Cell(String label, String value, String note, String tone, String where) { }

    /** The seven vitals: living here, out of work, the homes, off sick, going short, orphans, no home. */
    Cell[] peopleCells() {
        PopulationManager pm = ui.game.getPopulationManager();
        double net = month(false).net();
        double jobless = pm.getUnemploymentRate();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        Homes h = homes();
        double sick = ui.game.getHealth().getSickRate();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        double orphans = ui.game.getFamilies().getOrphansTotal();
        double[] noDoor = unhousedByBand();
        double unhoused = 0;
        for (double v : noDoor) unhoused += v;
        ShortRow fed = orphansRow();
        return new Cell[] {
            // A head count is never red: a fall shows in its note, the sign of the month's move.
            new Cell("LIVING HERE", formatter.format(pm.getPopulation()),
                    flowSigned(net >= 0 ? "+" : "-", Math.abs(net)) + " a month",
                    Palette.TEXT_HEAD, "Why the number moved: this month, below"),
            new Cell("OUT OF WORK", String.format("%.1f%%", jobless * 100),
                    outOfWorkNote(jobless, pm.getUnemployed(), unfilled), outOfWorkTone(jobless),
                    "Who works, and at what: the Work card below"),
            new Cell(!h.isShort() ? "SPARE HOMES" : h.housed() ? "DOORS SHARED" : "HOMES SHORT", people(Math.max(0, h.isShort() ? -h.spare() : h.spare())),
                    h.cellNote(), h.tone(), "Who has a door: the Homes card below"),
            new Cell("OFF SICK", String.format("%.1f%%", sick * 100),
                    people(pm.getWorkforce() * sick) + " of the workforce", sickTone(sick),
                    "Services › Health › General care"),
            new Cell("GOING SHORT", goingShortFigure(bal), goingShortNote(),
                    goingShortToneOf(bal), "Who goes short, and why: Household money - struck at the top of the month"
                    + " on the last sale, a month behind the shops' own figures\n" + goingShortWords()),
            // ORPHANS says what they ate at the last sale, the figure Household money's "who goes short" row says.
            new Cell("ORPHANS", people(orphans), orphans < .5 ? "none" : fed == null ? "no basket counted yet" : fed.gotWords(),
                    orphans >= .5 ? Palette.BAD : Palette.TEXT_HEAD, orphansWords(fed)),
            new Cell("NO HOME", people(unhoused), unhoused >= .5 ? byBand(noDoor) : "everybody has a home",
                    unhoused >= .5 ? Palette.BAD : Palette.TEXT_HEAD, unhousedWords()),
        };
    }

    /** The people with no door, by age: the children and others the families left (FamilyModel) and the adults who lost their home (Unemployment). */
    double[] unhousedByBand() {
        double[] noDoor = ui.game.getFamilies().unhousedPeopleByBand();
        noDoor[AgeBand.ADULT.ordinal()] += ui.game.getUnemployment().getUnhoused();
        return noDoor;
    }

    /** The orphans' row of Household money's "who goes short": what they ate at the last sale and whether a voucher feeds them; null with no orphan counted. */
    ShortRow orphansRow() {
        for (ShortRow r : shortRows()) if (r.row() == HouseholdAccounts.ORPHANS) return r;
        return null;
    }

    /**
     * What is true of the orphans in the model, in full: nobody's wage feeds them, food assistance (when the dial is on) does,
     * and they get sick and die as often as the unhoused (Unemployment's two constants).
     */
    String orphansWords(ShortRow fed) {
        return "The children no family took. Nobody's wage feeds them: what they ate at the last sale is "
                + (fed == null ? "not counted yet" : fed.gotWords().replaceFirst("^got ", "") + ", " + fed.chip())
                + " - food assistance is what feeds them, when the dial is on. They get sick "
                + String.format("%.1f", Unemployment.UNHOUSED_SICKNESS) + "× as often and die "
                + String.format("%.1f", Unemployment.UNHOUSED_MORTALITY) + "× as often as people with a home, as the unhoused do: both are in the sick rate and the deaths."
                + "\nClick: their books in Household money.";
    }

    /** What is true of the people with no home: they get sick and die faster (Unemployment's two constants). */
    String unhousedWords() {
        return "The adults who lost their home, and the children and others no door was found for. They get sick "
                + String.format("%.1f", Unemployment.UNHOUSED_SICKNESS) + "× as often and die "
                + String.format("%.1f", Unemployment.UNHOUSED_MORTALITY) + "× as often as people with a home: both are in the sick rate and the deaths."
                + "\nClick: their books in Household money.";
    }

    /** OUT OF WORK's note: the count, and the verdict the old page printed under it. */
    static String outOfWorkNote(double jobless, double unemployed, long unfilled) {
        if (jobless < OUT_OF_WORK_SHORT) {
            return unfilled > 0 ? CityNeeds.NO_WORKERS_FREE + " · every new job goes unfilled"
                    : people(unemployed) + " with nothing to do · " + CityNeeds.NO_WORKERS_FREE;
        }
        String n = people(unemployed) + " with nothing to do";
        return jobless > OUT_OF_WORK_FAR ? n + " · far too many"
                : jobless > OUT_OF_WORK_HIGH ? n + " · high" : n + " · a healthy slack";
    }

    /**
     * GOING SHORT's note, short enough for its cell (UX9): the money half when there is one, else what the shops handed over.
     * goingShortWords() has the split in full, for its tooltip.
     */
    String goingShortNote() {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        if (!bal.isHungerMeasured()) return HUNGER_UNMEASURED;
        if (bal.getHungryPeople() < .5) return CityNeeds.unmeasured(bal).isEmpty() ? "everybody can eat" : "everybody measured can eat";
        double money = Math.min(bal.getHungryPeople(), bal.getHungryAtFullShelves());
        double handed = bal.getDeliveredShare();
        if (handed >= 1 && money <= 0) return "eating less than a full basket";
        if (money >= .5) return flowText(money) + " can't afford a basket";
        return "shops handed over " + shareWords(handed);
    }

    /** GOING SHORT's whole, which of the two hungers it is and who was not measured: Pieces' note, for the tooltip. */
    String goingShortWords() { return Pieces.goingShortNote(ui.game.getHouseholdBalance()); }

    /** GOING SHORT's colour: no reading (HouseholdBalance.isHungerMeasured()) is no verdict. Its figure and its note are Pieces'. */
    static String goingShortToneOf(HouseholdBalance bal) {
        return bal.isHungerMeasured() ? goingShortTone(bal.getHungerRate()) : Palette.TEXT_LABEL;
    }

    /** A share in words, "under 1%" when it rounds to nothing but is not nothing. */
    static String shareWords(double share) {
        double p = share * 100;
        if (p > 0 && p < .5) return "under 1%";
        return Formats.INSTANCE.percentage(p / 100, "%.0f%%");
    }

    /* ---------------------------------- homes ---------------------------------- */

    /**
     * The homes, in one verdict (0.7.27). The old page coloured SPARE HOMES
     * amber and the sentence under Homes red for the same doubled-up
     * households - two colours for one fact. The sentence's reading wins:
     * doubling up is the last resort, red; flatsharing is what people do
     * first, amber; short of doors, red. UX4: the verdict is NEEDS YOU's
     * HOMES row's (CityNeeds.homes()), the sidebar's circle's: red or amber
     * for whoever has no home or an overcrowded one, and a city that houses
     * everybody by sharing doors is housed (`housed`).
     */
    record Homes(double built, double needed, double spare, double onSite, double shares, double doubled,
                 boolean housed, String tone, String word, String line, String whole) {
        /** SPARE HOMES' note: the old cell's words. */
        String cellNote() {
            return doubled >= .5 ? people(doubled) + " doubled up anyway"
                    : shares >= .5 ? people(shares) + " flatsharing"
                    : isShort() ? "households without a door" : "everyone has a front door";
        }

        /** Fewer doors than households by a whole one or more: the gauge's last segment, the verdict's colour unless everybody is housed (by sharing). */
        boolean isShort() { return spare <= -.5; }
    }

    /** Whether a count of households reads "1": the one that takes the singular (UX9: "1 flatshares" was said). */
    static boolean isOne(double n) { return people(n).equals("1"); }

    /** "1 flatshare", "5 flatshares". */
    static String flatshares(double n) { return people(n) + (isOne(n) ? " flatshare" : " flatshares"); }

    /** "1 household", "5 households". */
    static String households(double n) { return people(n) + (isOne(n) ? " household" : " households"); }

    Homes homes() {
        BuildingManager bm = ui.game.getBuildingManager();
        FamilyModel families = ui.game.getFamilies();
        double built = bm.getTotalHomes();
        double needed = families.homesNeeded();
        double spare = built - needed;
        double shares = families.getSharedHouseholds();
        double doubled = families.getDoubledUpHouseholds();
        String word, line, whole;
        // UX4: the colour is NEEDS YOU's HOMES row's, as the sidebar's circle - who has no home, or an overcrowded one - and the
        // chip's word says what that row says; who shares and who doubles up are the line's. It was red while anybody doubled
        // up or the doors were under the households, and amber while anybody shared, beside a row that said everybody was housed.
        CityNeeds.Need row = CityNeeds.homes(ui.game, SummaryScreen.WORDS);
        String tone = BuildScreen.verdict(row.verdictLevel());
        word = row.level() > 0 ? (families.getStillUnplaced() >= .5 ? "short of doors" : "overcrowded")
                : doubled >= .5 || shares >= .5 ? "everybody housed" : "a door each";
        if (shares < .5 && doubled < .5) {
            line = "Everyone who wants their own front door has one.";
            whole = line;
        } else if (doubled < .5) {
            line = String.format("%s %s a flatshare: five single adults to a home.", households(shares), isOne(shares) ? "is" : "are");
            whole = String.format("%s %s a flatshare — five single adults to a home, which is what "
                    + "people do first when housing is tight. They would rather live alone.", households(shares), isOne(shares) ? "is" : "are");
        } else {
            line = String.format("%s, and %s doubled up two to a home.", flatshares(shares), households(doubled));
            whole = String.format("%s, and %s %s doubled up two to a home. Doubling up is "
                    + "the last resort — the city has run out of single adults to crowd and is now crowding "
                    + "families.", flatshares(shares), households(doubled), isOne(doubled) ? "is" : "are");
        }
        if (spare <= -.5) {
            whole += String.format(" The city is short of %s homes for the households that want one.",
                    people(-spare));
        }
        return new Homes(built, needed, spare, bm.getHomesUnderConstruction(), shares, doubled, row.level() == 0, tone, word,
                line, whole);
    }

    /* --------------------------------- the month --------------------------------- */

    /**
     * The month's flows, or the year's (yearView): where the headcount
     * started, the four flows with what made up the dead and the leavers,
     * and where it ended. The month reads the model's last month - saved
     * since 0.7.27, so it reads the same after a load - and its start is
     * the history's population a month back; the year sums the history's
     * last twelve months.
     */
    record Month(boolean year, boolean available, double start, double end, double born, double died,
                 double in, double out, List<Slice> deaths, List<Slice> leavers) {
        double net() { return born - died + in - out; }
    }

    Month month(boolean year) {
        HistorySave h = ui.game.getHistorySave();
        List<Long> pop = h.getPopulation();
        int n = pop.size();
        if (year) {
            if (n < 13) return new Month(true, false, 0, 0, 0, 0, 0, 0, List.of(), List.of());
            double[] births = h.aligned("births"), deaths = h.aligned("deaths"),
                    arrivals = h.aligned("arrivals"), departures = h.aligned("departures");
            double b = 0, d = 0, i = 0, o = 0;
            for (int k = n - 12; k < n; k++) {
                b += finite(births[k]);
                d += finite(deaths[k]);
                i += finite(arrivals[k]);
                o += finite(departures[k]);
            }
            return new Month(true, true, pop.get(n - 13), pop.get(n - 1), b, d, i, o, List.of(), List.of());
        }
        PopulationCohorts cohorts = ui.game.getCohorts();
        Migration migration = ui.game.getMigration();
        Sickness sickness = ui.game.getSickness();
        /*
         * A SAVE FROM BEFORE 0.7.27, READ BEFORE ITS FIRST MONTH, carries no
         * migration month (drawStruck() is false): its arrivals and departures
         * are the history's last month instead, which the history always kept,
         * and whatever of the dead and the leavers the save did not split is
         * a grey part of its own rather than painted as one cause.
         */
        double in = migration.getLastArrivals(), out = migration.getLastDepartures();
        if (!drawStruck() && n >= 1) {
            in = finite(h.aligned("arrivals")[n - 1]);
            out = finite(h.aligned("departures")[n - 1]);
        }
        List<Slice> deaths = new ArrayList<>();
        deaths.add(new Slice("of age", cohorts.getLastDeathsOfAge(), DIED_OF_AGE));
        deaths.add(new Slice("of illness they did not get over", sickness.getLastDeaths(), DIED_OF_ILLNESS));
        // R0b: typhoid, TB, childbirth and the rest, the cohorts' count; CausesOfDeath names each cause apart.
        deaths.add(new Slice("of typhoid, TB, childbirth and the like", cohorts.getLastCauseDeaths(), DIED_OF_CAUSES));
        deaths.add(new Slice("killed", cohorts.getLastKilled(), DIED_KILLED));
        deaths.add(new Slice("aged out at 120", cohorts.getLastAgedOut(), DIED_AGED_OUT));
        unsplit(deaths, cohorts.getLastDeaths());
        List<Slice> leavers = new ArrayList<>();
        leavers.add(new Slice("for want of work", migration.getLastWorkDepartures(), LEFT_WORK));
        leavers.add(new Slice("went broke", migration.getLastBankruptcyDepartures(), LEFT_BROKE));
        leavers.add(new Slice("driven out by crime", migration.getLastCrimeDepartures(), LEFT_CRIME));
        unsplit(leavers, out);
        double start = n >= 2 ? pop.get(n - 2) : Double.NaN;
        return new Month(false, true, start, ui.game.getPopulationManager().getPopulation(),
                cohorts.getLastBirths(), cohorts.getLastDeaths(), in, out, deaths, leavers);
    }

    /** Whatever of a total its parts do not account for, as a grey part of its own: an older save's month. */
    static void unsplit(List<Slice> parts, double total) {
        double sum = 0;
        for (Slice s : parts) sum += s.amount();
        if (total - sum >= .5) parts.add(new Slice("not split: a save from before 0.7.27", total - sum, Palette.TEXT_SPENT));
    }

    /**
     * Whether Migration struck (or the save carried) this month's draw: a
     * city with people draws somebody. False for a save from before 0.7.27
     * until its first month runs - its migration month was not kept.
     */
    boolean drawStruck() {
        return ui.game.getMigration().getLastTarget() > 0 || ui.game.getPopulationManager().getPopulation() <= 0;
    }

    private static double finite(double v) { return Double.isFinite(v) ? v : 0; }

    /*
     * THE MONTH'S COLOURS ARE CATEGORIES: the people teal for who came, its
     * light step for who was born, and the other areas' colours for the
     * causes - never green for the born (bug 13 in the design study), never
     * red for the dead.
     */
    /** The born and the arrived: the people teal's light step and the teal. */
    static final String BORN = Palette.PEOPLE_LIGHT, MOVED_IN = Palette.PEOPLE;

    /**
     * The dead by cause: of age the dark teal, of illness the violet, the killed the pink, the aged out a light blue,
     * and since R0b the causes of 1900 (typhoid, TB, childbirth and the rest) CATEGORIES' sand, the fifth colour that is
     * neither an area nor a verdict.
     */
    static final String DIED_OF_AGE = Palette.PEOPLE_DARK, DIED_OF_ILLNESS = Palette.BUSINESS,
            DIED_KILLED = Palette.BUILDING, DIED_AGED_OUT = Palette.MONEY_LIGHT, DIED_OF_CAUSES = Palette.ORE;

    /** The leavers by why: for want of work the dark teal, broke the blue, driven out by crime the pink. */
    static final String LEFT_WORK = Palette.PEOPLE_DARK, LEFT_BROKE = Palette.MONEY, LEFT_CRIME = Palette.BUILDING;

    /** The month's events, as chips in the card's head: each a state of the model, nothing random. */
    List<String[]> monthEvents() {
        List<String[]> out = new ArrayList<>();
        Migration migration = ui.game.getMigration();
        if (migration.getLastCrimeDepartures() >= .5) {
            out.add(new String[] {"Crime drove out " + flowText(migration.getLastCrimeDepartures()), Palette.BAD});
        }
        if (migration.getLastBankruptcyDepartures() >= .5) {
            out.add(new String[] {flowText(migration.getLastBankruptcyDepartures()) + " went broke and left",
                    Palette.WARN});
        }
        double lost = ui.game.getUnemployment().getNewlyUnhoused();
        if (lost >= .5) out.add(new String[] {flowText(lost) + " lost their home", Palette.BAD});
        String milestone = milestone();
        if (milestone != null) out.add(new String[] {milestone, Palette.PEOPLE});
        return out;
    }

    /** "100,000 people in March 2031": the last of 1k, 10k, 100k and 1M the history's population crossed in the last twelve months, or null. */
    String milestone() {
        HistorySave h = ui.game.getHistorySave();
        List<Long> pop = h.getPopulation();
        List<Integer> axis = h.getMonth();
        String found = null;
        for (int k = Math.max(1, pop.size() - 12); k < pop.size(); k++) {
            for (int mark : new int[] {1_000, 10_000, 100_000, 1_000_000}) {
                if (pop.get(k - 1) < mark && pop.get(k) >= mark) {
                    int month = k < axis.size() ? axis.get(k) : ui.game.getMonth();
                    found = formatter.format(mark) + " people in " + CityCalendar.format(month);
                }
            }
        }
        return found;
    }

    /* ------------------------------ why they come ------------------------------ */

    /**
     * The draw as Migration struck it: the jobs' half and its pull (the rent's
     * and the crime's, never above 1), the homes' half and its pulls (senior
     * care, the rent, the crime), the target, and the city against it, with
     * the old page's why sentence - its first sentence on the card, the whole
     * behind the (i). Since WG2 the pulls no longer multiply the two halves
     * together: senior care lifts the homes' half only.
     */
    record Bridge(double jobs, double perJob, double jobDraw, double jobsPull, double homesFor, double homeDraw,
                  double homesPull, double senior, double rent, double crime, double draws,
                  double living, double crowding, String why, String whyWhole, String tone, String word) { }

    Bridge bridge() {
        Migration m = ui.game.getMigration();
        double target = m.getLastTarget();
        PopulationManager pm = ui.game.getPopulationManager();
        long population = pm.getPopulation();
        // WG2: today's out-of-work share, for the words; the brake is the one last month's arrivals took (WG2-R), so the word agrees with them.
        double outOfWork = pm.getUnemploymentRate();
        double brake = m.getLastBrake();
        String why, tone, word;
        if (m.getLastCrowding() <= 0) {
            why = "Nobody else can fit. Every flatshare and every doubled-up household "
                + "the city can form has already formed — build homes and the queue "
                + "outside starts moving again.";
            tone = Palette.BAD;
            word = "full";
        } else if (m.getLastCrowding() < .95) {
            why = String.format("Housing is tight enough to turn people away: only %.0f%% "
                    + "of the people this city attracts can find somewhere to live. The "
                    + "jobs are still pulling.", m.getLastCrowding() * 100);
            tone = Palette.WARN;
            word = "tight";
        } else if (m.getLastDepartures() > 0 && m.getLastDecliningShare() > 0) {
            why = String.format("People are leaving. %.0f%% of the city's payroll sits in "
                    + "trades that have been shrinking for a year or have stopped paying "
                    + "altogether.", m.getLastDecliningShare() * 100);
            tone = Palette.BAD;
            word = "leaving";
        } else if (target > population && brake < 1) {
            // WG2: the brake on arrivals, as the month's arrivals took it (WG2-R: getLastBrake(), not today's share, which may have crossed 6% or 12% since).
            // It comes before the plain "leaving": past the healthy rate the jobless drift away every month, so
            // the departures are the brake's other half, not news of their own.
            String drift = m.getLastDepartures() > 0
                    ? " Meanwhile the jobless over it drift away." : "";
            why = brake <= 0
                ? String.format("Nobody moved here for work last month: the out-of-work share was past the "
                    + "%.0f%% at which newcomers stay away (%.1f%% now). Arrivals pick up again as it "
                    + "falls back toward the healthy %.0f%%.%s",
                    Migration.ARRIVALS_STOP_OUT_OF_WORK * 100, outOfWork * 100,
                    Migration.HEALTHY_OUT_OF_WORK * 100, drift)
                : String.format("Arrivals ran at %.0f%% of the draw's pace last month, slowed by an "
                    + "out-of-work share past the healthy %.0f%% (%.1f%% now). They slow further as it "
                    + "climbs, stop at %.0f%%, and quicken as it falls back.%s", brake * 100,
                    Migration.HEALTHY_OUT_OF_WORK * 100, outOfWork * 100,
                    Migration.ARRIVALS_STOP_OUT_OF_WORK * 100, drift);
            tone = Palette.WARN;
            word = brake <= 0 ? "stalled" : "slowing";
        } else if (m.getLastDepartures() > 0) {
            // WG2: the jobless past the healthy rate leave too, whatever the trades are doing.
            why = outOfWork > Migration.HEALTHY_OUT_OF_WORK
                ? String.format("People are leaving, though no trade has been shrinking for a year: with "
                    + "%.1f%% of the labour force out of work, past the healthy %.0f%%, the jobless over it "
                    + "drift away, as do those that crime or empty pockets send.", outOfWork * 100,
                    Migration.HEALTHY_OUT_OF_WORK * 100)
                : "People are leaving, though no trade has been shrinking for a year: crime or empty "
                    + "pockets are sending them.";
            tone = Palette.BAD;
            word = "leaving";
        } else if (target > population) {
            why = "Work is going begging and there is room to house whoever takes it. "
                + "People are still arriving.";
            tone = Palette.GOOD;
            word = "growing";
        } else {
            why = String.format("The city is about the size its jobs and housing support. Nobody is "
                + "leaving: at no more than the healthy %.0f%% out of work the jobless stay for the next "
                + "opening.", Migration.HEALTHY_OUT_OF_WORK * 100);
            tone = Palette.TEXT_MUTED;
            word = "settled";
        }
        return new Bridge(m.getLastJobs(), m.getLastResidentsPerJob(), m.getLastJobDraw(), m.getLastJobsPull(),
                m.getLastHomeCapacity(), m.getLastHomeDraw(), m.getLastHomesPull(), m.getLastSeniorPull(),
                m.getLastAffordabilityPull(), m.getLastCrimePull(), target, population, m.getLastCrowding(),
                firstSentence(why), why, tone, word);
    }

    /** A paragraph's first sentence: what a card shows, the rest behind its (i). */
    static String firstSentence(String text) {
        int at = text.indexOf(". ");
        int colon = text.indexOf(": ");
        if (colon > 0 && (at < 0 || colon < at)) return text.substring(0, colon) + ".";
        return at < 0 ? text : text.substring(0, at + 1);
    }

    /** "1,158 room to grow", or "more than it draws by 5,989". */
    static String roomWords(double draws, double living) {
        return living > draws ? "more than it draws by " + people(living - draws)
                : people(draws - living) + " room to grow";
    }

    /** A multiplier: "×1.01". */
    static String times(double x) { return Formats.factor(x); }

    /* --------------------------- outside the families --------------------------- */

    /** One of the five tiles: its name, icon, count, its split, the history series its sparkline draws, and its door. */
    record Tile(String name, String icon, double count, String split, String tone, String series, String where) { }

    List<Tile> outsideTiles() {
        Unemployment u = ui.game.getUnemployment();
        FamilyModel families = ui.game.getFamilies();
        Crime crime = ui.game.getCrime();
        double[] noDoor = unhousedByBand();
        double unhoused = 0;
        for (double v : noDoor) unhoused += v;
        double orphans = families.getOrphansTotal();
        List<Tile> out = new ArrayList<>();
        out.add(new Tile("Out of work", Icons.STAFF, u.getPool(),
                people(u.onEi()) + " on EI · " + people(u.getOffEi()) + " run out"
                        + (u.getUnhoused() >= .5 ? " · " + people(u.getUnhoused()) + " lost their home" : ""),
                Palette.TEXT_HEAD, "outOfWork", "Their books: Household money"));
        out.add(new Tile("Students", Icons.EDUCATION, families.getSeekers(FamilyModel.Seeker.STUDENT),
                "full-time, on a grant and a loan", Palette.TEXT_HEAD, "students", "Services › Education"));
        out.add(new Tile("No home", Icons.HOMES, unhoused, byBand(noDoor),
                unhoused >= .5 ? Palette.BAD : Palette.TEXT_HEAD, "unhoused", "Their books: Household money"));
        double[] orphanBands = new double[AgeBand.values().length];
        for (AgeBand b : AgeBand.values()) orphanBands[b.ordinal()] = families.getOrphans(b);
        out.add(new Tile("Orphans", Icons.CHILD, orphans, byBand(orphanBands),
                orphans >= .5 ? Palette.BAD : Palette.TEXT_HEAD, "orphans", "Their books: Household money"));
        out.add(new Tile("In prison", Icons.SAFETY, crime.prisoners(),
                crime.getNotHeld() >= .5 ? people(crime.getNotHeld()) + " caught, not held" : "a cell for everyone caught",
                Palette.TEXT_HEAD, "prisoners", "Services › Safety"));
        return out;
    }

    /** "21 babies · 1 child · 27 teens": who, by age, where there is anybody; "nobody" where there is not. */
    static String byBand(double[] perBand) {
        StringBuilder s = new StringBuilder();
        for (AgeBand b : AgeBand.values()) {
            double n = perBand[b.ordinal()];
            if (n < .5) continue;
            if (s.length() > 0) s.append(" · ");
            s.append(people(n)).append(' ').append(Math.round(n) == 1 ? oneOf(b) : b.getLabel().toLowerCase());
        }
        return s.length() == 0 ? "nobody" : s.toString();
    }

    /** One of a band: "baby", "child", "teen". */
    static String oneOf(AgeBand b) {
        switch (b) {
            case BABY:  return "baby";
            case CHILD: return "child";
            case TEEN:  return "teen";
            case ADULT: return "adult";
            case SENIOR: return "senior";
            default:    return "elder";
        }
    }

    /** The pool's month: in, out, and the EI line under it. */
    record Pool(List<Slice> in, List<Slice> out, double droppedOffEi, double paid, double premiums,
                double perClaimant, double premiumRate, String cover, String coverWhole) {
        double inTotal()  { double s = 0; for (Slice p : in) s += p.amount(); return s; }
        double outTotal() { double s = 0; for (Slice p : out) s += p.amount(); return s; }
    }

    Pool pool() {
        Unemployment u = ui.game.getUnemployment();
        EconomyManager em = ui.game.getEconomyManager();
        List<Slice> in = List.of(
                new Slice("jobs that disappeared", u.getJobsLost(), Palette.BUILDING),
                new Slice("arrived and found no work", u.getArrivalsUnhired(), Palette.PEOPLE),
                new Slice("came of age, or finished school, with no post", u.getEntrants(), Palette.PEOPLE_LIGHT));
        List<Slice> out = List.of(
                new Slice("hired out of the pool", u.getLocalHires(), Palette.PEOPLE_DARK),
                new Slice("gave up and left the city", u.getLeftWhenBroke(), Palette.BUSINESS),
                new Slice("lost their home", u.getNewlyUnhoused(), Palette.BUILDING_DARK));
        // What the treasury PAID this month (0.7.3): the bill is paid at the top of the month on the
        // pool it opened with; the pool's own figure is next month's bill. See EconomyManager.
        double paid = em.getEiBenefits();
        double premiums = em.getEiPremiums();
        String cover, whole;
        if (paid <= 0) {
            cover = "Nobody is drawing EI, so the premiums are all revenue.";
            whole = cover;
        } else if (premiums >= paid) {
            cover = "The premiums cover what EI pays out; the rest is revenue.";
            whole = cover;
        } else {
            cover = String.format("The premiums cover %.0f%% of what EI paid.", premiums / paid * 100);
            whole = String.format("The premiums cover %.0f%% of it. The rest is general revenue - a bust costs "
                    + "the treasury twice, in EI and in the premiums on the wages that went.", premiums / paid * 100);
        }
        return new Pool(in, out, u.getDroppedOffEi(), paid, premiums,
                u.onEi() >= .5 ? u.getBenefitPerClaimant() : 0, em.getTaxPolicy().getEiPremiumRate(), cover, whole);
    }

    /* ---------------------------------- work ---------------------------------- */

    /** One rung of the skill ladder: the posts this band can be put into, everyone queueing for them, the chance, the pay and how far it reaches. */
    record Rung(WageBand band, double open, double queue, double chance, double premium, double reach) { }

    List<Rung> ladder() {
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        double[] open = pm.staffablePostsByBand();
        double[] queue = pm.supplyByBand();
        List<Rung> out = new ArrayList<>();
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            // CHANCE is the number that decides who moves here: open posts against everybody queueing.
            double chance = queue[b] > 0 ? Math.min(1, open[b] / queue[b]) : 1;
            double premium = market.bandPremium(band);
            double reach = band == WageBand.NONE || band == WageBand.DIPLOMA ? 0 : Migration.reach(premium);
            out.add(new Rung(band, open[b], queue[b], chance, premium, reach));
        }
        return out;
    }

    /** The pay chip's verdict: red over 1.05x, the city paying over the odds to staff a band (as the ladder's rows were). */
    static String payTone(double premium) {
        return premium > 1.05 ? Palette.BAD : Palette.TEXT_LABEL;
    }

    /** The labour line: surplus, shortage or balance, in the old page's words. */
    String[] labourWords() {
        PopulationManager pm = ui.game.getPopulationManager();
        long workforce = pm.getWorkforce();
        long totalJobs = pm.getTotalJobs();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        if (workforce > totalJobs) {
            return new String[] {
                String.format("Labour surplus: %s adults with nowhere to work.", people(workforce - totalJobs)),
                String.format("Labour surplus: %s adults with nowhere to work. That is unemployment, not an "
                        + "exodus — people do not leave over it until a whole trade has been dying for a year.",
                        people(workforce - totalJobs)),
                Palette.WARN };
        }
        if (unfilled > 0) {
            String s = String.format("Labour shortage: %s positions across the city stand empty, and every one of "
                    + "them is pulling people toward the city.", people(unfilled));
            return new String[] { String.format("Labour shortage: %s positions stand empty.", people(unfilled)), s,
                    Palette.GOOD };
        }
        String s = "Every position is filled and every worker has one.";
        return new String[] { s, s, Palette.TEXT_MUTED };
    }

    /** The pay chips' (i): what paying over the going rate is pulling, in the old page's words. */
    String pulledWords() {
        LabourMarket market = ui.game.getLabourMarket();
        StringBuilder pulled = new StringBuilder();
        for (WageBand wb : WageBand.values()) {
            if (wb == WageBand.NONE || wb == WageBand.DIPLOMA) continue;
            double reach = Migration.reach(market.bandPremium(wb));
            if (reach <= 0) continue;
            if (pulled.length() > 0) pulled.append(", ");
            pulled.append(String.format("%s at %.0f%% of what the world can spare",
                    wb.label().toLowerCase(), reach * 100));
        }
        return pulled.length() > 0
                ? "Paying over the going rate is pulling " + pulled + ". At the going rate "
                  + "the pull is nothing at all, which is why a school is the other answer."
                : "Nobody above a diploma is being drawn here: every band above one is paid the going "
                  + "rate or less, and the going rate is what that trade costs everywhere. "
                  + "Bid a band up or build the school that makes your own.";
    }

    /* =====================================================================
       THE DRAWING
       ===================================================================== */

    /** A card on the Build card ground: RAISED, radius 8, a 1 px EDGE. */
    static VBox card(double gap) {
        VBox c = Kept.column(gap);
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(CARD);
        return c;
    }

    /** The Build card ground every card on both pages stands on. */
    static final String CARD = "-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
            + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";";

    /** A card's own small heading, in the section heads' grey, and whatever sits at its right. */
    static HBox cardHead(String title, String info, javafx.scene.Node... right) {
        Label t = Kept.label(title);
        t.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        t.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP_TIGHT, t);
        if (info != null) row.getChildren().add(infoButton(info, false));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        row.getChildren().add(gap);
        for (javafx.scene.Node n : right) if (n != null) row.getChildren().add(n);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, int size, String colour) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setMinWidth(0);
        l.setStyle(Palette.words(size, colour));
        return l;
    }

    /** A figure, in the mono face, at a size, in a colour. */
    static Label figure(String text, int size, String colour) {
        Label l = Kept.label(text);
        l.setStyle(Palette.figure(size, colour));
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /**
     * "details ▸": a fold the player opens, remembered by `name` while the
     * game runs - every table on the page is behind one.
     */
    VBox details(String name, String caption, javafx.scene.Node... inside) {
        boolean open = detailsOpen.contains(name);
        Label toggle = Kept.label((open ? "details ▾  " : "details ▸  ") + caption);
        toggle.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
        toggle.setWrapText(true);
        VBox box = Kept.column(4, toggle);
        if (open) for (javafx.scene.Node n : inside) if (n != null) box.getChildren().add(n);
        Kept.give(toggle.onMouseClickedProperty(), e -> {
            if (!detailsOpen.remove(name)) detailsOpen.add(name);
            ui.redraw();
        });
        return box;
    }

    /** The scroller the page is in: the panel's body, or the menu's. */
    javafx.scene.control.ScrollPane scroller() { return narrow() && panelBody != null ? panelBody : ui.menuScroller; }

    /** The page brought to a card: its scroller() set so the card sits near the top. */
    void scrollTo(javafx.scene.Node target) {
        javafx.scene.control.ScrollPane scroller = scroller();
        if (scroller == null || target == null || target.getScene() == null) return;
        javafx.scene.Node content = scroller.getContent();
        if (content == null) return;
        javafx.geometry.Bounds at = content.sceneToLocal(target.localToScene(target.getBoundsInLocal()));
        double span = content.getBoundsInLocal().getHeight() - scroller.getViewportBounds().getHeight();
        if (at == null || span <= 0) return;
        scroller.setVvalue(Math.max(0, Math.min(1, (at.getMinY() - 12) / span)));
    }

    /** Services on one of its pages: an area and a page of it, as its strips name them. */
    void toServices(String area, String page) {
        ui.servicesScreen.serviceArea = area;
        ui.servicesScreen.servicePage = page;
        ui.servicesScreen.openPage();
    }

    /** Household money with a cell open: its key as openCell keeps it. */
    void toBooks(String cellKey) {
        openCell = cellKey == null ? "" : cellKey;
        revealOpened = !openCell.isEmpty();
        showHouseholdMenu();
    }

    /* ------------------------------- the vitals ------------------------------- */

    /** The seven cells, each a door: the waterfall, the Work card, the Homes card, Services, Household money, the orphans' books, the unhoused's. */
    VBox vitals() {
        Cell[] cells = peopleCells();
        Runnable[] doors = vitalDoors();
        VBox[] drawn = new VBox[cells.length];
        for (int i = 0; i < cells.length; i++) {
            Cell c = cells[i];
            drawn[i] = limitCell(c.label(), c.value(), c.note(), c.tone(), c.where(), doors[i]);
        }
        HBox bar = vitalsBar(drawn);
        VBox holder = Kept.column(0, bar);
        holder.setAlignment(Pos.CENTER);
        return holder;
    }

    /** Where each of peopleCells()' doors goes, in their order. */
    private Runnable[] vitalDoors() {
        return new Runnable[] {
            () -> scrollTo(monthAt),
            () -> scrollTo(workAt),
            () -> scrollTo(homesAt),
            () -> toServices("Health", "General care"),
            this::showHouseholdMenu,
            () -> openOutside("Orphans"),
            () -> openOutside("No home"),
        };
    }

    /**
     * LIVING HERE counts from last month's headcount to this one's (the
     * history's population a month back to the model's now) over
     * COUNT_MILLIS - only on a month that landed while the page was watched.
     */
    void countUp(javafx.scene.Node vitals) {
        Label figure = headcount(vitals);
        if (figure == null) return;
        List<Long> pop = ui.game.getHistorySave().getPopulation();
        if (pop.size() < 2) return;
        double from = pop.get(pop.size() - 2);
        double to = ui.game.getPopulationManager().getPopulation();
        if (from == to) return;
        javafx.beans.property.DoubleProperty n = new javafx.beans.property.SimpleDoubleProperty(from);
        n.addListener((o, was, now) -> figure.setText(formatter.format(Math.round(now.doubleValue()))));
        figure.setText(formatter.format(Math.round(from)));
        // Played through Kept: the figure is a kept label, and the last count-up on it is stopped first.
        Kept.play(figure, new javafx.animation.Timeline(new javafx.animation.KeyFrame(Duration.millis(COUNT_MILLIS),
                new javafx.animation.KeyValue(n, to, javafx.animation.Interpolator.EASE_OUT))));
    }

    /** LIVING HERE's figure in the head as drawn (UX20), or in the vitals (the wide bar's, or the panel's figures), or null. */
    static Label headcount(javafx.scene.Node vitals) {
        // UX20: the page's head marks its headcount (headCard()).
        if (vitals != null && vitals.getProperties().get(HEAD_COUNT) instanceof Label marked) return marked;
        javafx.scene.Node first = null;
        if (vitals instanceof javafx.scene.layout.GridPane figures) {
            first = figures.getChildren().isEmpty() ? null : figures.getChildren().get(0);
        } else if (vitals instanceof VBox holder && !holder.getChildren().isEmpty() && holder.getChildren().get(0) instanceof HBox bar) {
            first = bar.getChildren().isEmpty() ? null : bar.getChildren().get(0);
        }
        if (!(first instanceof VBox cell)) return null;
        return cell.getChildren().size() >= 2 && cell.getChildren().get(1) instanceof Label figure ? figure : null;
    }

    /* ------------------------------- the pyramid ------------------------------- */

    /** How wide half of the widest band is drawn, at most. */
    static final double PYRAMID_HALF = 200;

    /**
     * A band's colour: who it is, not how it is doing - the dependants the
     * light teal, the working age the teal, the retired the dark (0.7.27;
     * the working bands were GOOD green before, a verdict on nothing).
     */
    static String bandColour(AgeBand b) {
        if (b.isWorkingAge()) return Palette.PEOPLE;
        return b == AgeBand.SENIOR || b == AgeBand.ELDER ? Palette.PEOPLE_DARK : Palette.PEOPLE_LIGHT;
    }

    /** The ages a band holds, as its caption: "18–69", "85–120". */
    static String ages(AgeBand b) {
        return b.getFromAge() + "–" + (b.next() == null ? 120 : b.getToAge() - 1);
    }

    /**
     * WHO LIVES HERE: the six bands mirrored about an axis, widest at the
     * top's scale, each with the shape a settled city would have as a 1 px
     * outline behind it (PopulationCohorts.equilibriumShare()) - the city's
     * 68% adults against a settled 60% is a fact you see.
     */
    VBox pyramidCard() {
        PopulationCohorts cohorts = ui.game.getCohorts();
        Sickness sickness = ui.game.getSickness();
        double total = cohorts.total();
        double widest = 0;
        for (AgeBand b : AgeBand.values()) {
            widest = Math.max(widest, Math.max(cohorts.share(b), PopulationCohorts.equilibriumShare(b)));
        }
        VBox rows = Kept.column(0);
        for (int i = AgeBand.values().length - 1; i >= 0; i--) {
            AgeBand b = AgeBand.values()[i];
            Label name = figure(b.getLabel(), Palette.SIZE_BODY, Palette.TEXT_BODY);
            name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
            Label age = words(ages(b), Palette.SIZE_CAPTION, Palette.TEXT_MUTED);
            VBox who = Kept.column(0, name, age);
            who.setMinWidth(96);
            who.setPrefWidth(96);
            who.setAlignment(Pos.CENTER_LEFT);

            Mirror bar = Kept.of(Mirror.class, Mirror::new);
            bar.set(cohorts.share(b), PopulationCohorts.equilibriumShare(b), widest, bandColour(b));
            HBox.setHgrow(bar, Priority.ALWAYS);

            Label count = figure(people(cohorts.get(b)), Palette.SIZE_BODY, Palette.TEXT_HEAD);
            Label share = figure(String.format("%.1f%%", cohorts.share(b) * 100), Palette.SIZE_CAPTION,
                    Palette.TEXT_MUTED);
            VBox figures = Kept.column(0, count, share);
            figures.setAlignment(Pos.CENTER_RIGHT);
            figures.setMinWidth(86);
            figures.setPrefWidth(86);

            HBox row = Kept.row(8, who, bar, figures);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setMinHeight(34);
            row.setPrefHeight(34);
            // The adults' two stages (HS2): the young, who move up at 35, and the established, who retire at 70.
            String stages = b != AgeBand.ADULT ? "" : String.format(
                    "%n%s, %d-%d: %s (a settled city's %.0f%% of the adults)%n%s, %d-%d: %s",
                    AdultStage.YOUNG.getLabel(), AdultStage.YOUNG.getFromAge(), AdultStage.YOUNG.getToAge() - 1,
                    people(cohorts.get(AdultStage.YOUNG)),
                    PopulationCohorts.settledYoungShareOfAdults() * 100,
                    AdultStage.ESTABLISHED.getLabel(), AdultStage.ESTABLISHED.getFromAge(),
                    AdultStage.ESTABLISHED.getToAge() - 1, people(cohorts.get(AdultStage.ESTABLISHED)));
            Kept.tip(row, String.format(
                    "%s, %s: %s people, %.1f%% of the city%nA settled city: %.1f%%%n%.0f%% of them off sick"
                    + "%nDied of illness this month: %s",
                    b.getLabel(), ages(b), people(cohorts.get(b)), cohorts.share(b) * 100,
                    PopulationCohorts.equilibriumShare(b) * 100, sickness.share(b) * 100,
                    flowText(sickness.getLastDeaths(b))) + stages, 250);
            rows.getChildren().add(row);
        }

        HBox key = Kept.row(Palette.GAP_LOOSE, keySwatch(Palette.PEOPLE_LIGHT, "children"),
                keySwatch(Palette.PEOPLE, "working age"), keySwatch(Palette.PEOPLE_DARK, "retired"),
                LandScreen.ghostSwatch(Palette.TEXT_MUTED, "a settled city"));
        key.setAlignment(Pos.CENTER_LEFT);

        HBox foot = infoLine(String.format("Each 100 working adults carry %.0f", cohorts.dependencyRatio()),
                "Children and pensioners, who do not work and still eat. Ages 0-120; adults are "
                        + AgeBand.ADULT.getFromAge() + "-" + (AgeBand.ADULT.getToAge() - 1)
                        + " and are the whole workforce.",
                false, Palette.SIZE_LABEL, Palette.TEXT_LABEL, 400);

        VBox c = card(6);
        c.getChildren().addAll(
                cardHead("WHO LIVES HERE", null, words(String.format("%s of working age (%.0f%%)",
                        people(cohorts.workingAge()), total > 0 ? cohorts.workingAge() / total * 100 : 0),
                        Palette.SIZE_LABEL, Palette.TEXT_MUTED)),
                rows, key, foot);
        return c;
    }

    /** One band of the pyramid: a bar centred on the axis, `share` of the widest's scale, and the settled share's outline. */
    static final class Mirror extends javafx.scene.layout.Pane {
        private double share, settled, widest;
        private final Region bar = new Region(), ghost = new Region(), axis = new Region();

        /** Its three bars, made once in its life (Kept: a kept Mirror is told each month's figures by set()). */
        Mirror() {
            ghost.setStyle("-fx-border-color: " + Palette.TEXT_MUTED + "; -fx-border-width: 1;"
                    + " -fx-border-radius: 2; -fx-background-color: transparent;");
            Kept.give(ghost.mouseTransparentProperty(), true);
            axis.setStyle("-fx-background-color: " + Palette.EDGE + ";");
            getChildren().addAll(axis, bar, ghost);
            setMinWidth(60);
            setPrefWidth(2 * PYRAMID_HALF);
            setMinHeight(34);
            setPrefHeight(34);
        }

        /** This band's share, the settled city's, the widest band's, and its colour: laid out again only when one moved. */
        void set(double share, double settled, double widest, String colour) {
            bar.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
            if (share == this.share && settled == this.settled && widest == this.widest) return;
            this.share = share;
            this.settled = settled;
            this.widest = widest;
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            double half = Math.min(PYRAMID_HALF, w / 2 - 2);
            double mid = w / 2;
            double bh = 20, top = (h - bh) / 2;
            double bw = widest > 0 ? Math.max(2, share / widest * half) : 2;
            double gw = widest > 0 ? settled / widest * half : 0;
            axis.resizeRelocate(Math.floor(mid), 0, 1, h);
            bar.resizeRelocate(mid - bw, top, 2 * bw, bh);
            Kept.give(ghost.visibleProperty(), gw > 0);
            ghost.resizeRelocate(mid - gw, top - 3, 2 * gw, bh + 6);
        }
    }

    /* -------------------------------- the month -------------------------------- */

    /** The people a waterfall column moves, signed: "+142", "−293", "under 1". */
    static String signedPeople(double v) {
        return flowSigned(v >= 0 ? "+" : "−", Math.abs(v));
    }

    /**
     * THIS MONTH: the headcount at the start and the end over the columns,
     * and the waterfall - born, died (stacked by cause), moved in, moved out
     * (stacked by why), and the net. A click on Moved in or Moved out opens
     * who they were by skill. The toggle shows the year instead.
     */
    VBox monthCard(Pieces.Waterfall[] grow) {
        Month m = month(yearView);
        javafx.scene.layout.FlowPane toggle = chipStrip(new String[] {"month", "year"}, yearView ? "year" : "month",
                Palette.SIZE_CAPTION, name -> {
                    yearView = "year".equals(name);
                    ui.redraw();
                });
        toggle.setAlignment(Pos.CENTER_RIGHT);
        toggle.setPrefWrapLength(160);
        toggle.setMinWidth(Region.USE_PREF_SIZE);
        VBox c = card(6);
        c.getChildren().add(cardHead(yearView ? "THE LAST TWELVE MONTHS" : "THIS MONTH", null, toggle));
        // Kept: what is drawn only sometimes is a scope of its own, so its presence shifts nothing after it.
        if (!m.available()) {
            c.getChildren().add(Kept.scope("unavailable", () -> words("Not a year of history yet: the year shows once the city has lived thirteen "
                    + "months.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
            return c;
        }
        c.getChildren().add(Kept.scope("ends", () -> {
            HBox ends = Kept.row(Palette.GAP, figure(Double.isFinite(m.start()) ? people(m.start()) : "—",
                    Palette.SIZE_SECTION, Palette.TEXT_LABEL),
                    words("→", Palette.SIZE_SECTION, Palette.TEXT_MUTED),
                    figure(people(m.end()), Palette.SIZE_SECTION, Palette.TEXT_HEAD),
                    words(yearView ? "living here a year ago, and now" : "living here a month ago, and now",
                            Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            ends.setAlignment(Pos.BASELINE_LEFT);
            return ends;
        }));

        List<String[]> events = yearView ? List.of() : monthEvents();
        if (!events.isEmpty()) {
            c.getChildren().add(Kept.scope("events", () -> {
                javafx.scene.layout.FlowPane chips = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
                // Each event kept by what it says without its figures: they come and go, one by one.
                for (String[] ev : events) {
                    chips.getChildren().add(Kept.scope(ev[0].replaceAll("[0-9.,]+", "#"), () -> chip(ev[0], ev[1])));
                }
                return chips;
            }));
        }

        StringBuilder byAge = new StringBuilder();
        Sickness sickness = ui.game.getSickness();
        for (AgeBand b : AgeBand.values()) {
            if (byAge.length() > 0) byAge.append(" · ");
            byAge.append(b.getLabel().toLowerCase()).append(' ').append(flowText(sickness.getLastDeaths(b)));
        }
        List<Pieces.Step> steps = new ArrayList<>();
        steps.add(Pieces.Step.of("Born", m.born(), BORN).icon(Icons.BIRTH));
        Pieces.Step died = Pieces.Step.of("Died", -m.died(), DIED_OF_AGE).icon(Icons.DEATH);
        if (!yearView) {
            died = died.parts(negated(m.deaths()))
                    .tip("Died of illness, by age: " + byAge);
        }
        steps.add(died);
        Pieces.Step in = Pieces.Step.of("Moved in", m.in(), MOVED_IN).icon(Icons.ARRIVE);
        Pieces.Step out = Pieces.Step.of("Moved out", -m.out(), LEFT_WORK).icon(Icons.LEAVE);
        if (!yearView) {
            in = in.tip("Moved in: " + flowText(m.in()) + "\nClick for who they were.").go(this::arrivalsPopover);
            out = out.parts(negated(m.leavers())).tip("Click for who they were.").go(this::departuresPopover);
        }
        steps.add(in);
        steps.add(out);
        steps.add(Pieces.Step.total("Net", m.net(), Palette.PEOPLE));
        Pieces.Waterfall fall = Kept.scope("fall", () -> waterfall(steps, PeopleScreen::signedPeople, narrow() ? PanelPieces.CARD_WIDE : 0, 190));
        grow[0] = fall;
        c.getChildren().add(fall);

        if (!yearView) {
            javafx.scene.layout.FlowPane key = Kept.scope("key", () -> {
                javafx.scene.layout.FlowPane k = Kept.flow(Palette.GAP_LOOSE, 4);
                for (Slice s : m.deaths()) {
                    if (s.amount() >= .5) k.getChildren().add(Kept.scope("died " + s.name(), () -> keySwatch(s.colour(), "died " + s.name())));
                }
                for (Slice s : m.leavers()) {
                    if (s.amount() >= .5) k.getChildren().add(Kept.scope("left: " + s.name(), () -> keySwatch(s.colour(), "left: " + s.name())));
                }
                return k;
            });
            if (!key.getChildren().isEmpty()) c.getChildren().add(key);
        } else {
            c.getChildren().add(Kept.scope("year note", () -> words("Twelve months of the history's births, deaths and moves, in whole people "
                    + "each month.", Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
        }
        return c;
    }

    /**
     * What the bridge and the month's popovers say before the month's draw
     * has been struck: a city that has not run its first month, or one saved
     * before 0.7.27 kept the month, read before its first month here.
     */
    String notStruck() {
        return ui.game.getHistorySave().months() <= 1
                ? "Nothing yet: the draw, and who came for it, are struck when the city's first month runs."
                : "Not recorded yet: this city was saved before 0.7.27 kept the month's draw and who came and "
                  + "went by skill. The month's counts are the history's. Play a month and it is all here.";
    }

    /** The same parts taken away: a waterfall's step down is negative, and so are its parts. */
    static List<Slice> negated(List<Slice> parts) {
        List<Slice> out = new ArrayList<>();
        for (Slice s : parts) if (s.amount() > 0) out.add(new Slice(s.name(), -s.amount(), s.colour()));
        return out;
    }

    /** A skill mix as a bar, in whole people, with its table under it. */
    VBox skillBar(double[] mix) {
        List<Slice> parts = new ArrayList<>();
        String[] colours = { Palette.PEOPLE_LIGHT, Palette.PEOPLE, Palette.PEOPLE_DARK, Palette.MONEY };
        double total = 0;
        for (WageBand band : WageBand.values()) {
            double n = mix[band.ordinal()];
            total += n;
            if (n > 0) parts.add(new Slice(band.label(), n, colours[band.ordinal() % colours.length]));
        }
        VBox box = new VBox(4);
        if (!parts.isEmpty()) box.getChildren().add(keyedBar(parts, Pieces.POPOVER_WIDTH, Money::people));
        box.getChildren().add(mixTable(mix, total));
        return box;
    }

    /** Moved in's popover: who arrived by skill, which of them hold a licence, and why. */
    void arrivalsPopover(javafx.scene.Node anchor) {
        if (!drawStruck()) {
            openPopover(anchor, notStruck(), false);
            return;
        }
        Migration migration = ui.game.getMigration();
        LabourMarket market = ui.game.getLabourMarket();
        double[] inMix = migration.getLastArrivalMix();
        double[] inLic = migration.getLastArrivalLicences();
        VBox body = new VBox(6);
        body.getChildren().add(words("Moved in: " + flowText(migration.getLastArrivals()) + ", by the skill they hold",
                Palette.SIZE_BODY, Palette.TEXT_HEAD));
        body.getChildren().add(skillBar(inMix));
        boolean anyLicence = false;
        StringBuilder licensed = new StringBuilder();
        for (EducationType type : EducationType.values()) {
            if (!type.isProfessional()) continue;
            JobType job = type.licenses();
            double n = inLic[job.ordinal()];
            if (n <= 0) continue;
            anyLicence = true;
            if (licensed.length() > 0) licensed.append(" · ");
            // In whole people (0.7.27): it printed "0.02 at 1.01x".
            licensed.append(flowText(n)).append(' ').append(ui.buildScreen.jobPlural(job))
                    .append(String.format(" at %.2f× over their band", market.licencePremium(job)));
        }
        if (anyLicence) {
            body.getChildren().add(words("Already licensed: " + licensed, Palette.SIZE_LABEL, Palette.ACCENT));
        }
        body.getChildren().add(words(anyLicence
                        || inMix[WageBand.COLLEGE.ordinal()] > 0
                        || inMix[WageBand.UNIVERSITY.ordinal()] > 0
                        || inMix[WageBand.NONE.ordinal()] > 0
                ? "A diploma is what an ordinary arrival has. Anything else is bought: "
                  + "those rows are here because the city is paying over the going rate "
                  + "for them — labourers without a diploma for a dear unskilled wage, "
                  + "graduates for a dear graduate one."
                : "Nobody arrives without a diploma, and nobody above one either — at the "
                  + "going rate nobody has a reason to prefer this city. Bid a band's "
                  + "wage up, or build the school.", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        body.setMaxWidth(Pieces.POPOVER_WIDTH + 40);
        openPopover(anchor, body);
    }

    /** Moved out's popover: who left by skill, and why the educated go first. */
    void departuresPopover(javafx.scene.Node anchor) {
        if (!drawStruck()) {
            openPopover(anchor, notStruck(), false);
            return;
        }
        Migration migration = ui.game.getMigration();
        VBox body = new VBox(6);
        body.getChildren().add(words("Moved out: " + flowText(migration.getLastDepartures())
                + " - " + flowText(migration.getLastWorkDepartures()) + " for want of work, "
                + flowText(migration.getLastBankruptcyDepartures()) + " broke, "
                + flowText(migration.getLastCrimeDepartures()) + " driven out by crime",
                Palette.SIZE_BODY, Palette.TEXT_HEAD));
        body.getChildren().add(skillBar(migration.getLastDepartureMix()));
        body.getChildren().add(words("The educated leave first, and by a wide margin — their labour market is "
                + "national while a labourer's is local. A band whose wage has hit its "
                + "floor with people to spare sheds them every month.", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        body.setMaxWidth(Pieces.POPOVER_WIDTH + 40);
        openPopover(anchor, body);
    }

    /* ------------------------------ why they come ------------------------------ */

    /** WHY PEOPLE COME's (i): what the bridge is. */
    static final String WHY_INFO = "The city draws people the way Migration strikes it each month: every post "
            + "supports a number of residents - its worker and the household behind them - and the homes "
            + "comfortably hold their people; jobs weigh three parts to the homes' one. Dear rent and crime cut "
            + "both halves, and nothing raises the jobs' draw; good senior care lifts the homes' draw only. "
            + "Arrivals close part of the gap between the draw and the city each month, "
            + "slowed as housing runs out; people leave when a trade has been dying for a year, a band is pinned "
            + "with people to spare, they go broke, or crime drives them out. Once the city is "
            + Migration.BRAKE_FROM_MONTH / 12 + " years old, arrivals are also slowed as more than "
            + String.format("%.0f%%", Migration.HEALTHY_OUT_OF_WORK * 100) + " of the labour force is out of "
            + "work and stopped at " + String.format("%.0f%%", Migration.ARRIVALS_STOP_OUT_OF_WORK * 100)
            + ", and the jobless over the healthy rate drift away.";

    /** One box of the bridge: a caption over a figure, and what a click on it does. */
    VBox bridgeBox(String caption, String value, String under, String tone, Runnable go, String tip) {
        Label cap = words(caption, Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        Label fig = figure(value, Palette.SIZE_SECTION, tone);
        VBox box = Kept.column(1, cap, fig);
        if (under != null) box.getChildren().add(Kept.scope("under", () -> words(under, Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
        String rest = "-fx-padding: 6 10 6 10; -fx-background-color: " + Palette.PANEL + ";"
                + " -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: ";
        box.setStyle(rest + Palette.EDGE + ";" + (go != null ? " -fx-cursor: hand;" : ""));
        if (go != null) {
            Kept.give(box.onMouseEnteredProperty(), e -> box.setStyle(rest + Palette.ACCENT + "; -fx-cursor: hand;"));
            Kept.give(box.onMouseExitedProperty(), e -> box.setStyle(rest + Palette.EDGE + "; -fx-cursor: hand;"));
            Kept.give(box.onMouseClickedProperty(), e -> go.run());
        }
        if (tip != null) Kept.tip(box, tip, 250);
        box.setMaxWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /** An operator between the bridge's boxes. */
    static Label op(String glyph) {
        Label l = Kept.label(glyph);
        l.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_MUTED));
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** What the rent and the crime make of the jobs' draw, never above ×1: the chip's tip, the panel line's. */
    private static final String JOBS_PULL_TIP = "What the rent and the crime make of the jobs' draw, never above ×1: a dear or an unsafe "
            + "city draws fewer people for its jobs, and nothing draws more. Senior care does not lift it.";

    /** Good senior care lifts the homes' draw only: its chip's tip, the panel line's. */
    private static final String SENIOR_TIP = "Good senior care lifts the homes' draw only - a quarter of what brings people here - "
            + "and not the jobs'.";

    /** The jobs' box's tip: what a post supports, and the door to the Work card. */
    private static String jobsTip(Bridge b) {
        return "Every post supports its worker and the household behind them: "
                + String.format("%.2f", b.perJob()) + " people a post at this city's ages, "
                + "weighted three parts in four. Senior care no longer lifts this half: it "
                + "lifts the homes' draw only. Click for the Work card.";
    }

    /** The homes' box's tip. */
    private static final String ROOM_TIP = "The people the city's homes comfortably hold - people, not homes - weighted one part in "
            + "four. Click for Build › Homes.";

    /** The draw's tip: the month's target, which arrivals chase. */
    private static String drawsTip() {
        return "The month's target, which arrivals chase - slowed when more than "
                + String.format("%.0f%%", Migration.HEALTHY_OUT_OF_WORK * 100)
                + " of the labour force is out of work.";
    }

    /** The three pulls on the homes' draw together: the tip of the senior, rent and crime chips. */
    private static String pullsTip(Bridge b) { return "The three together: " + times(b.homesPull()) + " on the homes' draw."; }

    /** The housing ring and its sentence: how much of the draw can find somewhere to live. */
    private HBox housingRow(Bridge b) {
        String crowdTone = b.crowding() <= 0 ? Palette.BAD : b.crowding() < .95 ? Palette.WARN : Palette.GOOD;
        HBox housing = Kept.row(Palette.GAP, ring(b.crowding(), crowdTone, 44, 5,
                String.format("%.0f%%", b.crowding() * 100), 10.5),
                words("of the people it draws can find somewhere to live", Palette.SIZE_BODY, Palette.TEXT_LABEL));
        housing.setAlignment(Pos.CENTER_LEFT);
        return housing;
    }

    /** The draw's verdict as a chip with its reason and the (i), and under it the trades that are shrinking; `wide` is the room the reason has. */
    private VBox whyBox(Bridge b, double wide) {
        HBox whyLine = Kept.row(Palette.GAP_TIGHT, chip(b.word(), b.tone()),
                infoLine(b.why(), b.whyWhole(), false, Palette.SIZE_BODY, Palette.TEXT_BODY, wide));
        whyLine.setAlignment(Pos.CENTER_LEFT);
        VBox why = Kept.column(8, whyLine);
        Migration migration = ui.game.getMigration();
        javafx.scene.layout.FlowPane shrinking = Kept.scope("shrinking", () -> {
            javafx.scene.layout.FlowPane f = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
            for (PayTier tier : PayTier.values()) {
                if (!migration.isDeclining(tier)) continue;
                f.getChildren().add(Kept.scope(tier, () -> chip(tier.getLabel() + " work shrinking "
                        + migration.getDecliningStreak(tier) + " months", Palette.BAD)));
            }
            return f;
        });
        if (!shrinking.getChildren().isEmpty()) why.getChildren().add(shrinking);
        return why;
    }

    /** The card before the month's first draw: one sentence of why there is nothing yet. */
    private VBox bridgeNotStruck() {
        // Kept: the card before the first month is a scope of its own, so the card after it is drawn over nothing of it.
        return Kept.scope("not struck", () -> {
            VBox c = card(4);
            c.getChildren().add(words(notStruck(), Palette.SIZE_BODY, Palette.TEXT_MUTED));
            return c;
        });
    }

    VBox bridgeCard() {
        if (!drawStruck()) return bridgeNotStruck();
        Bridge b = bridge();
        javafx.scene.layout.FlowPane boxes = Kept.flow(Palette.GAP, Palette.GAP);
        boxes.setAlignment(Pos.CENTER_LEFT);
        boxes.setRowValignment(javafx.geometry.VPos.CENTER);
        // WG2: the jobs' draw has one pull, the rent's and the crime's together and never above 1; the homes' draw has
        // three, senior care among them. The chip of the first and the flow of the second are each a tip of their own.
        Label jobsPull = chip("rent and crime " + times(b.jobsPull()), Palette.TEXT_LABEL, Palette.SIZE_LABEL);
        Kept.tip(jobsPull, JOBS_PULL_TIP, 250);
        javafx.scene.layout.FlowPane pulls = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
        Label seniorChip = chip("senior care " + times(b.senior()), Palette.TEXT_LABEL, Palette.SIZE_LABEL);
        Kept.tip(seniorChip, SENIOR_TIP, 250);
        pulls.getChildren().addAll(seniorChip,
                chip("rent " + times(b.rent()), Palette.TEXT_LABEL, Palette.SIZE_LABEL),
                chip("crime " + times(b.crime()), Palette.TEXT_LABEL, Palette.SIZE_LABEL));
        Kept.tip(pulls, pullsTip(b), 250);
        pulls.setPrefWrapLength(150);
        pulls.setMaxWidth(Region.USE_PREF_SIZE);
        boxes.getChildren().addAll(
                bridgeBox("jobs " + people(b.jobs()) + " × " + String.format("%.2f", b.perJob()) + " people · ¾",
                        people(b.jobDraw()), null, Palette.TEXT_HEAD, () -> scrollTo(workAt), jobsTip(b)),
                op("×"),
                jobsPull,
                op("+"),
                // PT1: the box said "homes for 634" beside the tile "SPARE HOMES 0": 634 is people (the jobs box beside it
                // is in people too), the tile counts homes.
                bridgeBox("room for " + people(b.homesFor()) + " people · ¼", people(b.homeDraw()), null,
                        Palette.TEXT_HEAD, () -> ui.buildScreen.openCategory(BuildAdvice.HOMES), ROOM_TIP),
                op("×"),
                pulls,
                op("="),
                bridgeBox("a city this good draws", people(b.draws()), null, Palette.TEXT_HEAD, null, drawsTip()));
        HBox.setHgrow(boxes, Priority.ALWAYS);
        boxes.setMinWidth(0);
        boxes.setPrefWrapLength(720);

        VBox against = bulletBar(b.living(), b.draws(), Palette.PEOPLE, 0,
                people(b.living()) + " living here against the draw · " + roomWords(b.draws(), b.living()));
        VBox right = Kept.column(8, against, housingRow(b), whyBox(b, 360));
        right.setMinWidth(300);
        right.setPrefWidth(440);
        right.setMaxWidth(460);

        HBox body = Kept.row(Palette.GAP_SECTION, boxes, right);
        body.setAlignment(Pos.CENTER_LEFT);
        VBox c = card(0);
        c.getChildren().add(body);
        return c;
    }

    /* ---------------------------------- homes ---------------------------------- */

    /** HOMES: households wanting a door against the doors, what is on site, one verdict and one line. */
    VBox homesCard() {
        Homes h = homes();
        List<Segment> parts = new ArrayList<>();
        double scale;
        if (!h.isShort()) {
            parts.add(new Segment(h.needed(), Palette.PEOPLE, false, null, null,
                    people(h.needed()) + " households want a home", null));
            parts.add(new Segment(h.spare(), Palette.PEOPLE_LIGHT, false, null, null,
                    people(h.spare()) + " homes spare", null));
            scale = h.built() + h.onSite();
        } else {
            parts.add(new Segment(h.built(), Palette.PEOPLE, false, null, null,
                    people(h.built()) + " households with a home", null));
            parts.add(new Segment(-h.spare(), h.housed() ? Palette.PEOPLE_LIGHT : h.tone(), true, null, null,
                    people(-h.spare()) + (h.housed() ? " more households than doors, housed by sharing" : " short of a door"), null));
            scale = h.needed() + h.onSite();
        }
        if (h.onSite() >= .5) {
            parts.add(new Segment(h.onSite(), Palette.BUILDING, true, null, null,
                    people(h.onSite()) + " homes on site", null));
        }
        SegmentBar bar = segmentBar(parts, scale, null, 0, 16);

        HBox key = Kept.row(Palette.GAP, keySwatch(Palette.PEOPLE, "wanting one"),
                keySwatch(!h.isShort() || h.housed() ? Palette.PEOPLE_LIGHT : h.tone(),
                        !h.isShort() ? "spare" : h.housed() ? "sharing" : "short"),
                LandScreen.ghostSwatch(Palette.BUILDING, "on site"));
        key.setAlignment(Pos.CENTER_LEFT);

        Label figures = words(people(h.needed()) + " households want a home · " + people(h.built()) + " homes · "
                + people(h.onSite()) + " on site", Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        HBox line = infoLine(h.line(), h.whole(), false, Palette.SIZE_LABEL, Palette.TEXT_BODY, 360);
        // Kept: the two chips come and go, each in a scope of its own.
        javafx.scene.layout.FlowPane chips = Kept.scope("chips", () -> {
            javafx.scene.layout.FlowPane f = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
            if (h.shares() >= .5) f.getChildren().add(Kept.scope("flatshares", () -> chip(flatshares(h.shares()), Palette.TEXT_LABEL)));
            if (h.doubled() >= .5) f.getChildren().add(Kept.scope("doubled", () -> chip(people(h.doubled()) + " doubled up", Palette.TEXT_LABEL)));
            return f;
        });
        HBox build = PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.HOMES));

        VBox c = card(8);
        c.getChildren().addAll(cardHead("HOMES", null, chip(h.word(), h.tone())), bar, key, figures, line);
        if (!chips.getChildren().isEmpty()) c.getChildren().add(chips);
        c.getChildren().add(build);
        return c;
    }

    /* -------------------------------- households -------------------------------- */

    /** A household shape's tile words: short, the full name in its tooltip (0.7.27; the members are drawn). */
    static String shortShape(FamilyStructure s) {
        switch (s) {
            case SENIOR_ALONE:        return "senior alone";
            case SENIOR_COUPLE:       return "senior couple";
            case ELDER_ALONE:         return "elder alone";
            case ELDER_COUPLE:        return "elder couple";
            case SINGLE_ADULT:        return "single adult";
            case COUPLE:              return "couple";
            case SINGLE_PARENT:       return "single parent";
            case COUPLE_BABY:         return "+ baby";
            case COUPLE_CHILD:        return "+ child";
            case COUPLE_TEEN:         return "+ teen";
            case COUPLE_BABY_CHILD:   return "+ baby, child";
            case COUPLE_CHILD_TEEN:   return "+ child, teen";
            case COUPLE_TWO_CHILDREN: return "+ two children";
            case LARGE_FAMILY:        return "large family";
            case SHARED_ADULTS:       return "five sharing";
            default:                  return s.getLabel().toLowerCase();
        }
    }

    /**
     * A household's members, drawn: an adult a full dot, a teen and a child
     * smaller, a baby smaller still, a senior or an elder half filled - in
     * the teal's steps, so "Large family" reads as two adults and four
     * children and "Five adults sharing" as five adults.
     * Made with new, not through Kept: only a Strip's tile calls it, and a picture owns its parts.
     */
    static HBox members(int[] byBand) {
        HBox row = new HBox(2);
        row.setAlignment(Pos.CENTER_LEFT);
        AgeBand[] order = { AgeBand.ADULT, AgeBand.SENIOR, AgeBand.ELDER, AgeBand.TEEN, AgeBand.CHILD, AgeBand.BABY };
        for (AgeBand b : order) {
            for (int k = 0; k < byBand[b.ordinal()]; k++) row.getChildren().add(member(b));
        }
        return row;
    }

    /** One member's glyph. */
    static javafx.scene.Node member(AgeBand b) {
        double r = b == AgeBand.ADULT || b == AgeBand.SENIOR || b == AgeBand.ELDER ? 4
                : b == AgeBand.TEEN ? 3.2 : b == AgeBand.CHILD ? 2.6 : 1.8;
        javafx.scene.paint.Color colour = javafx.scene.paint.Color.web(
                b == AgeBand.ADULT ? Palette.PEOPLE
                        : b == AgeBand.SENIOR || b == AgeBand.ELDER ? Palette.PEOPLE_DARK : Palette.PEOPLE_LIGHT);
        javafx.scene.layout.StackPane holder = new javafx.scene.layout.StackPane();
        holder.setMinSize(9, 9);
        Pieces.prefSize(holder, 9, 9);
        holder.setMaxSize(9, 9);
        if (b == AgeBand.SENIOR || b == AgeBand.ELDER) {
            javafx.scene.shape.Circle ring = new javafx.scene.shape.Circle(r - .5);
            ring.setFill(null);
            ring.setStroke(colour);
            ring.setStrokeWidth(1);
            javafx.scene.shape.Arc half = new javafx.scene.shape.Arc(0, 0, r - .5, r - .5, 90, 180);
            half.setType(javafx.scene.shape.ArcType.ROUND);
            half.setFill(colour);
            holder.getChildren().add(new javafx.scene.Group(ring, half));
        } else {
            javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(r);
            dot.setFill(colour);
            holder.getChildren().add(dot);
        }
        Kept.give(holder.mouseTransparentProperty(), true);
        return holder;
    }

    /** The members of a shape, as members() counts them. */
    static int[] membersOf(FamilyStructure s) {
        int[] out = new int[AgeBand.values().length];
        for (AgeBand b : AgeBand.values()) out[b.ordinal()] = s.membersOf(b);
        return out;
    }

    /** One adult, for the outside strip's tiles: a household of one. */
    static int[] one(AgeBand b) {
        int[] out = new int[AgeBand.values().length];
        out[b.ordinal()] = 1;
        return out;
    }

    /** One tile of the mosaic: its members, its words, how many, its tier mix (families only) and where a click opens. */
    record Piece(String name, String full, double count, int[] members, double[] tiers, String cellKey) { }

    /** The mosaic's three strips: the retired, the families, and the people outside them. */
    List<List<Piece>> mosaic() {
        FamilyModel families = ui.game.getFamilies();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        Unemployment u = ui.game.getUnemployment();
        List<Piece> retired = new ArrayList<>(), working = new ArrayList<>(), outside = new ArrayList<>();
        for (FamilyStructure s : FamilyStructure.values()) {
            double n = families.totalOf(s);
            if (n < .5) continue;
            if (s.isRetired()) {
                // The shape's ledger the strip opens: the former tier with the most of them (HS1, six a shape).
                Household cell = null;
                if (bal != null) for (Household c : bal.cells(s)) if (cell == null || c.households() > cell.households()) cell = c;
                retired.add(new Piece(shortShape(s), s.getLabel(), n, membersOf(s), null,
                        cell == null ? null : "OUT:" + cell.key()));
            } else {
                double[] tiers = new double[PayTier.values().length];
                int biggest = 0;
                for (PayTier t : PayTier.values()) {
                    tiers[t.ordinal()] = families.get(s, t);
                    if (tiers[t.ordinal()] > tiers[biggest]) biggest = t.ordinal();
                }
                working.add(new Piece(shortShape(s), s.getLabel(), n, membersOf(s), tiers, biggest + ":" + s.name()));
            }
        }
        retired.sort((a, b) -> Double.compare(b.count(), a.count()));
        working.sort((a, b) -> Double.compare(b.count(), a.count()));
        if (bal != null) {
            String poolKey = null;
            double most = -1;
            for (UnemployedHousehold.Status st : UnemployedHousehold.Status.values()) {
                Household h = bal.unemployed(st);
                if (h != null && h.households() > most) { most = h.households(); poolKey = "OUT:" + h.key(); }
            }
            if (u.getPool() >= .5) {
                outside.add(new Piece("out of work", "Out of work", u.getPool(), one(AgeBand.ADULT), null, poolKey));
            }
            double students = families.getSeekers(FamilyModel.Seeker.STUDENT);
            if (students >= .5 && bal.students() != null) {
                outside.add(new Piece("students", "Full-time students", students, one(AgeBand.ADULT), null,
                        "OUT:" + bal.students().key()));
            }
            for (AgeBand b : AgeBand.values()) {
                double n = families.getOrphans(b);
                if (n < .5) continue;
                Household o = bal.orphans(b);
                outside.add(new Piece("orphans, " + b.getLabel().toLowerCase(), "Orphans, " + b.getLabel().toLowerCase(),
                        n, one(b), null, o == null ? null : "OUT:" + o.key()));
            }
            double prisoners = ui.game.getCrime().prisoners();
            if (prisoners >= .5) {
                outside.add(new Piece("in prison", "In prison", prisoners, one(AgeBand.ADULT), null,
                        bal.prisoners() == null ? null : "OUT:" + bal.prisoners().key()));
            }
            // The owner families (BO1-S): one per listed company, at most OWNER_ADULT_SHARE of the adults, two adults living on its dividends; no job, no tier.
            double owners = families.getOwnerFamilies();
            if (owners >= .5) {
                int[] couple = one(AgeBand.ADULT);
                couple[AgeBand.ADULT.ordinal()] = 2;
                outside.add(new Piece("owner families", "Owner families", owners, couple, null, "OUT:" + bal.owners().key()));
            }
        }
        outside.sort((a, b) -> Double.compare(b.count(), a.count()));
        return List.of(retired, working, outside);
    }

    /** The narrowest a tile is drawn; anything smaller folds into "+n more". */
    static final double TILE_MIN = 64;

    /** The room a tile has for words at its narrowest: TILE_MIN less its padding and the gap between tiles; a short name wraps to two lines in it. */
    static final double TILE_TEXT = TILE_MIN - 13;

    /** The mosaic's three strips' names, in the order mosaic() returns them. */
    private static final String[] STRIPS = { "retired", "families", "outside" };

    /** What the matrix's line says in the panel, where the treemap and the table are Wide's (UX9). */
    static final String HOUSEHOLDS_WIDE = "The treemap and every household by shape and pay tier";

    /** HOUSEHOLDS: the mosaic (the panel: a row to a shape), the totals, the (i) and the matrix behind details. */
    VBox householdsCard() {
        FamilyModel families = ui.game.getFamilies();
        List<List<Piece>> strips = mosaic();
        boolean narrow = narrow();
        VBox rows = narrow ? Kept.scope("panel strips", () -> shapeRows(strips)) : Kept.scope("wide strips", () -> stripRows(strips));

        String kept = families.hasRecord()
                ? String.format("Kept from last month, before flatmates pair up: %s. %s re-formed on their own "
                        + "(%.0f%% a month) · %s no longer fitted — a child grown, a death, a job lost · %s "
                        + "formed from the people left over. The flatshares then pair five single adults into "
                        + "one household, which is why the kept can outnumber the households after it.",
                        people(families.getLastKept()), people(families.getLastReformed()),
                        FamilyModel.REFORMING_EACH_MONTH * 100, people(families.getLastNoLongerFit()),
                        people(families.getLastNew()))
                : "The households were built this month from scratch: there is no last month to keep them from.";
        HBox totals = infoLine(String.format("%s households · average %.2f people · %s adults unplaced",
                        people(families.countedHouseholds()), families.averageHouseholdSize(),
                        people(families.getUnhousedAdults())),
                kept, false, Palette.SIZE_LABEL, Palette.TEXT_LABEL, narrow ? PanelPieces.CARD_WIDE : 600);
        // The matrix is a table of many columns: Wide's, behind "details"; the panel says so in a line (UX9).
        javafx.scene.Node matrix = narrow ? PanelPieces.openWide(ui, HOUSEHOLDS_WIDE, null)
                : details("matrix", "every household by shape and pay tier", Kept.column(2, shapeMatrix(families), statementNote(
                        "Seniors carry no tier — they have no earner — so their row sits under the "
                        + "first column by convention rather than by wage. The pay row is what one earner "
                        + "of the tier was paid this month.")));
        // The page's tabs (the panel) and its chips (Wide) go to Household money: no door inside the card's head (UX9).
        VBox c = card(8);
        c.getChildren().addAll(cardHead("HOUSEHOLDS", null, hint("click one for its books")), rows, rampKey(), totals, matrix);
        return c;
    }

    /** The wide mosaic: a strip to a line, its tiles as long as their households. */
    private VBox stripRows(List<List<Piece>> strips) {
        double widest = 0;
        for (List<Piece> s : strips) widest = Math.max(widest, count(s));
        VBox rows = Kept.column(6);
        for (int i = 0; i < strips.size(); i++) {
            double sum = count(strips.get(i));
            Label label = words(STRIPS[i] + "\n" + people(sum), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
            label.setMinWidth(64);
            label.setPrefWidth(64);
            Strip strip = Kept.of(Strip.class, Strip::new);
            strip.set(strips.get(i), sum, widest, i == 1, this);
            HBox.setHgrow(strip, Priority.ALWAYS);
            HBox row = Kept.row(Palette.GAP, label, strip);
            row.setAlignment(Pos.CENTER_LEFT);
            rows.getChildren().add(row);
        }
        return rows;
    }

    /** The households a strip holds. */
    private static double count(List<Piece> strip) {
        double sum = 0;
        for (Piece p : strip) sum += p.count();
        return sum;
    }

    /** The shape rows a panel strip has across. */
    static final int SHAPES_ACROSS = 2;

    /**
     * The panel's households (UX9): a line to a strip with its count, and under it a row to a shape, two across and the
     * biggest first: its members drawn, its short name whole, its count, and under a family its tier ramp. Each opens
     * its books, as its tile does on the wide page.
     */
    private VBox shapeRows(List<List<Piece>> strips) {
        VBox rows = Kept.column(8);
        for (int i = 0; i < strips.size(); i++) {
            List<Piece> pieces = strips.get(i);
            String name = STRIPS[i];
            rows.getChildren().add(Kept.scope(name, () -> {
                VBox strip = Kept.column(4);
                strip.getChildren().add(PanelPieces.line(capitalised(name), pieces.isEmpty() ? "nobody" : households(count(pieces)),
                        Palette.TEXT_HEAD, false));
                if (pieces.isEmpty()) return strip;
                javafx.scene.layout.GridPane grid = Pieces.equalColumns(SHAPES_ACROSS, Palette.GAP_TIGHT);
                for (int k = 0; k < pieces.size(); k++) {
                    Piece p = pieces.get(k);
                    grid.add(Kept.scope(p.name(), () -> shapeRow(p)), k % SHAPES_ACROSS, k / SHAPES_ACROSS);
                }
                strip.getChildren().add(grid);
                return strip;
            }));
        }
        return rows;
    }

    /** The width the members' dots are given in a panel row, so the names stand in a line: six dots and their gaps. */
    private static final double DOTS_WIDE = 6 * 11;

    /** One shape of household as a row of the panel: its members, its short name, its count, and its tier ramp under a family. */
    private VBox shapeRow(Piece p) {
        Dots dots = Kept.of(Dots.class, Dots::new);
        dots.set(p.members());
        Label name = words(p.name(), Palette.SIZE_BODY, Palette.TEXT_BODY);
        name.setMinHeight(Region.USE_PREF_SIZE);
        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        Label count = figure(people(p.count()), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        HBox line = Kept.row(6, dots, name, count);
        line.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(3, line);
        if (p.tiers() != null) box.getChildren().add(Kept.scope("ramp", () -> Strip.ramp(p.tiers(), true)));
        box.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 4 6 4 6; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 4;"
                + " -fx-border-radius: 4; -fx-border-color: ";
        String hand = p.cellKey() != null ? " -fx-cursor: hand;" : "";
        box.setStyle(rest + (p.cellKey() != null && box.isHover() ? Palette.ACCENT : Palette.EDGE) + ";" + hand);
        if (p.cellKey() != null) {
            Kept.give(box.onMouseEnteredProperty(), e -> box.setStyle(rest + Palette.ACCENT + ";" + hand));
            Kept.give(box.onMouseExitedProperty(), e -> box.setStyle(rest + Palette.EDGE + ";" + hand));
            Kept.give(box.onMouseClickedProperty(), e -> toBooks(p.cellKey()));
        }
        Kept.tip(box, tileTip(p), 250);
        return box;
    }

    /** A household's members, drawn in a row of a width of its own: a picture of the game's own, told who by set(). */
    static final class Dots extends HBox {
        private int[] shown;

        /** Its width is made once in its life. */
        Dots() {
            super(2);
            setAlignment(Pos.CENTER_LEFT);
            setMinWidth(DOTS_WIDE);
            setPrefWidth(DOTS_WIDE);
            setMaxWidth(DOTS_WIDE);
        }

        /** Draws these members, only where they are not the ones drawn. */
        void set(int[] byBand) {
            if (java.util.Arrays.equals(shown, byBand)) return;
            shown = byBand.clone();
            getChildren().setAll(new ArrayList<>(members(byBand).getChildren()));
        }
    }

    /** What hovering a shape's tile or row says: its full name, its households, its tiers, and where a click goes. */
    static String tileTip(Piece p) {
        StringBuilder text = new StringBuilder(p.full() + "\n" + people(p.count()) + " households");
        if (p.tiers() != null) {
            for (PayTier tier : PayTier.values()) {
                double n = p.tiers()[tier.ordinal()];
                if (n >= .5) text.append("\n  ").append(tier.getLabel()).append(": ").append(people(n));
            }
        }
        if (p.cellKey() != null) text.append("\nclick for its books");
        return text.toString();
    }

    /** The key to the ramp under a family's tile or row: a sample of the six steps and what they are. */
    static HBox rampKey() {
        HBox sample = Strip.ramp(new double[] {1, 1, 1, 1, 1, 1}, true);
        sample.setMinWidth(36);
        sample.setPrefWidth(36);
        sample.setMaxWidth(36);
        Label said = words("along a family's foot: its households by pay tier, unskilled at the left to elite",
                Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        said.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox key = Kept.row(5, sample, said);
        key.setAlignment(Pos.CENTER_LEFT);
        return key;
    }

    /**
     * One strip of the mosaic, laid out at whatever width the card gives it.
     * The strip is as long as its households on the widest strip's scale -
     * the families' fills the card, the retired's and the outside's are as
     * long as they are against it - and its tiles share that length as
     * their households do, none narrower than TILE_MIN: the biggest are
     * proportional and the rest sit at the minimum. Only when even the
     * minimums do not fit are the smallest folded into one "+n more" tile,
     * whose tooltip names them.
     */
    static final class Strip extends javafx.scene.layout.Pane {
        private List<Piece> pieces = List.of();
        private double total, widest;
        /** The households' counts at the last set(), or null before the first. */
        private double[] counts;
        private final List<TileNodes> tiles = new ArrayList<>();
        private final VBox more;
        private final Label moreLabel = new Label();
        private final Tooltip moreTip = new Tooltip();

        /**
         * What the "+n more" label says while nothing folds: a space, never nothing (PT1-M4). A Label
         * set to no words at all keeps its Text's wrapping width from the words it last had, so the
         * label of a kept strip that once folded stuck out of its box 34 pixels wide while one built
         * new did not (KeptCheck, the playtest's month 613); a space is laid out afresh each time.
         */
        private static final String UNUSED = " ";

        /** The "+n more" tile and the strip's size, made once in its life (Kept: a kept Strip is told each month's households by set()). */
        Strip() {
            moreLabel.setWrapText(true);
            moreLabel.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            more = new VBox(moreLabel);
            more.setAlignment(Pos.CENTER);
            more.setStyle("-fx-padding: 4; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 4;");
            moreTip.setShowDelay(Duration.millis(250));
            Tooltip.install(more, moreTip);
            getChildren().add(more);
            setMinHeight(TILE_TALL);
            setPrefHeight(TILE_TALL);
            setMinWidth(TILE_MIN);
            setPrefWidth(600);
        }

        /**
         * This strip's households: the tiles of the last draw kept, and filled again, for every shape
         * of household still here (a tile is its shape's: same name, members and tier ramp, wherever
         * the sort now puts it); one for a shape new to the strip is built, one for a shape that left
         * is let go. Laid out again only when the households' counts moved or the tiles changed.
         */
        void set(List<Piece> pieces, double total, double widest, boolean families, PeopleScreen screen) {
            boolean moved = counts == null || total != this.total || widest != this.widest
                    || pieces.size() != counts.length;
            for (int i = 0; !moved && i < counts.length; i++) moved = pieces.get(i).count() != counts[i];
            this.pieces = pieces;
            this.total = total;
            this.widest = widest;
            counts = new double[pieces.size()];
            for (int i = 0; i < counts.length; i++) counts[i] = pieces.get(i).count();
            java.util.Map<String, TileNodes> was = new java.util.HashMap<>();
            for (TileNodes t : tiles) was.put(t.shape, t);
            List<TileNodes> next = new ArrayList<>();
            for (Piece p : pieces) {
                String shape = shapeOf(p, families);
                TileNodes t = was.remove(shape);
                if (t == null) t = new TileNodes(p, families, shape);
                t.fill(p, screen);
                next.add(t);
            }
            boolean built = next.size() != tiles.size();
            for (int i = 0; !built && i < next.size(); i++) built = next.get(i) != tiles.get(i);
            tiles.clear();
            tiles.addAll(next);
            if (built) {
                List<javafx.scene.Node> all = new ArrayList<>();
                for (TileNodes t : tiles) all.add(t.box);
                all.add(more);
                getChildren().setAll(all);
            }
            if (moved || built) {
                // What a new strip's "+n more" starts as: the layout fills it in where tiles fold.
                Kept.give(more.visibleProperty(), true);
                String idle = pieces.isEmpty() ? "nobody" : UNUSED;
                if (!idle.equals(moreLabel.getText())) moreLabel.setText(idle);
                if (!moreTip.getText().isEmpty()) moreTip.setText("");
                requestLayout();
            }
        }

        /** What a tile's nodes are made of: its members, its words, and under a family its tier ramp. */
        private static String shapeOf(Piece p, boolean families) {
            StringBuilder s = new StringBuilder(p.name()).append('|').append(java.util.Arrays.toString(p.members()));
            if (families && p.tiers() != null) s.append('|').append(rampShape(p.tiers()));
            return s.toString();
        }

        /** How tall a strip is. */
        static final double TILE_TALL = 66;

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            int n = pieces.size();
            if (n == 0) {
                more.resizeRelocate(0, 0, Math.min(w, 120), h);
                return;
            }
            // The strip's own length: its households on the widest strip's scale, at least one tile.
            double length = Math.max(Math.min(w, TILE_MIN), Math.min(w, widest > 0 ? w * total / widest : w));
            // As many tiles as fit at the minimum, the "+n more" taking a place when any fold.
            int k = n;
            while (k > 0 && k * TILE_MIN + (k < n ? TILE_MIN : 0) > length + .5) k--;
            double room = length - (k < n ? TILE_MIN : 0);
            // The room shared as the households are, none under the minimum: the smallest are
            // floored in turn until the rest, shared proportionally, all clear it.
            double[] tw = new double[k];
            boolean[] floored = new boolean[k];
            for (int pass = 0; pass <= k; pass++) {
                double fixedWidth = 0, flexible = 0;
                for (int i = 0; i < k; i++) {
                    if (floored[i]) fixedWidth += TILE_MIN;
                    else flexible += pieces.get(i).count();
                }
                double px = flexible > 0 ? Math.max(0, room - fixedWidth) / flexible : 0;
                boolean changed = false;
                for (int i = 0; i < k; i++) {
                    if (!floored[i] && pieces.get(i).count() * px < TILE_MIN) {
                        floored[i] = true;
                        changed = true;
                    }
                }
                if (!changed || pass == k) {
                    for (int i = 0; i < k; i++) tw[i] = floored[i] ? TILE_MIN : pieces.get(i).count() * px;
                    break;
                }
            }
            double x = 0;
            for (int i = 0; i < n; i++) {
                VBox t = tiles.get(i).box;
                Kept.give(t.visibleProperty(), i < k);
                // A folded tile is laid at nothing, as the "+n more" is when nothing folds (PT1-M4):
                // a kept strip held a tile it had folded where it last stood, so it and a strip
                // built new differed in what neither shows (KeptCheck, the playtest's month 612).
                if (i >= k) { t.resizeRelocate(0, 0, 0, 0); continue; }
                double width = Math.min(tw[i], Math.max(0, w - x));
                t.resizeRelocate(x, 0, Math.max(0, width - 3), h);
                x += width;
            }
            Kept.give(more.visibleProperty(), k < n);
            if (k < n) {
                double folded = 0;
                StringBuilder names = new StringBuilder();
                for (int i = k; i < n; i++) {
                    folded += pieces.get(i).count();
                    names.append(i > k ? "\n" : "").append(pieces.get(i).full()).append(": ")
                            .append(people(pieces.get(i).count()));
                }
                String text = "+" + (n - k) + " more\n" + people(folded);
                if (!text.equals(moreLabel.getText())) moreLabel.setText(text);
                if (!names.toString().equals(moreTip.getText())) moreTip.setText(names.toString());
                more.resizeRelocate(x, 0, Math.max(0, Math.min(TILE_MIN, w - x) - 3), h);
            } else {
                // ...and with its words gone, as a strip built new has none there to lay out.
                if (!UNUSED.equals(moreLabel.getText())) moreLabel.setText(UNUSED);
                if (!moreTip.getText().isEmpty()) moreTip.setText("");
                more.resizeRelocate(0, 0, 0, 0);
            }
        }

        /**
         * One tile's nodes: the members drawn, the short name, the count, and under a family the tier
         * ramp. Made once for a shape of household (Strip.set() builds a new one when the shape at its
         * place changes) and filled again by fill() as the counts move.
         */
        private static final class TileNodes {
            final String shape;
            final VBox box;
            final Label name = new Label(), count = new Label();
            final Tooltip tip = new Tooltip();
            /** Under a family's tile, else null. */
            final HBox ramp;

            TileNodes(Piece p, boolean families, String shape) {
                this.shape = shape;
                name.setWrapText(true);
                // The two lines of a name are its own: a tile that is a little short squeezes the gap, never the words to an ellipsis.
                name.setMinHeight(Region.USE_PREF_SIZE);
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                count.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_HEAD));
                Region push = new Region();
                VBox.setVgrow(push, Priority.ALWAYS);
                box = new VBox(1, members(p.members()), name, push, count);
                ramp = families && p.tiers() != null ? Strip.ramp(p.tiers(), false) : null;
                if (ramp != null) box.getChildren().add(ramp);
                box.setMinWidth(0);
                tip.setShowDelay(Duration.millis(250));
                Tooltip.install(box, tip);
            }

            /** The piece's words, its click and its tooltip set again. */
            void fill(Piece p, PeopleScreen screen) {
                name.setText(p.name());
                count.setText(people(p.count()));
                String rest = "-fx-padding: 4 5 3 5; -fx-background-color: " + Palette.PANEL + ";"
                        + " -fx-background-radius: 4; -fx-border-radius: 4; -fx-border-color: ";
                box.setStyle(rest + Palette.EDGE + ";" + (p.cellKey() != null ? " -fx-cursor: hand;" : ""));
                if (p.cellKey() != null) {
                    Kept.give(box.onMouseEnteredProperty(), e -> box.setStyle(rest + Palette.ACCENT + "; -fx-cursor: hand;"));
                    Kept.give(box.onMouseExitedProperty(), e -> box.setStyle(rest + Palette.EDGE + "; -fx-cursor: hand;"));
                    Kept.give(box.onMouseClickedProperty(), e -> screen.toBooks(p.cellKey()));
                } else {
                    Kept.give(box.onMouseEnteredProperty(), null);
                    Kept.give(box.onMouseExitedProperty(), null);
                    Kept.give(box.onMouseClickedProperty(), null);
                }
                String text = tileTip(p);
                if (!text.equals(tip.getText())) tip.setText(text);
                if (ramp != null) fillRamp(ramp, p.tiers());
            }
        }

        /** A colour as the style sheets write it: "#93e2da". */
        static String hex(javafx.scene.paint.Color c) {
            return String.format("#%02x%02x%02x", (int) Math.round(c.getRed() * 255),
                    (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
        }

        /** A family's tiers along its foot: six segments as wide as their households, unskilled light to elite dark. */
        static HBox ramp(double[] tiers, boolean inDraw) {
            // Kept only for the key's sample, drawn in the page; a strip's tile makes its own, with new.
            HBox r = inDraw ? Kept.row(0) : new HBox(0);
            r.setMinHeight(3);
            r.setPrefHeight(3);
            r.setMaxHeight(3);
            double sum = 0;
            for (double v : tiers) sum += v;
            javafx.scene.paint.Color light = javafx.scene.paint.Color.web(Palette.PEOPLE_LIGHT);
            javafx.scene.paint.Color dark = javafx.scene.paint.Color.web(Palette.PEOPLE_DARK);
            for (int i = 0; i < tiers.length; i++) {
                if (sum <= 0 || tiers[i] <= 0) continue;
                Region seg = inDraw ? Kept.region() : new Region();
                javafx.scene.paint.Color c = light.interpolate(dark, tiers.length > 1 ? (double) i / (tiers.length - 1) : 0);
                seg.setStyle("-fx-background-color: " + hex(c) + ";");
                seg.setMinHeight(3);
                seg.setPrefHeight(3);
                seg.setMinWidth(0);
                HBox.setHgrow(seg, Priority.ALWAYS);
                r.getChildren().add(seg);
            }
            fillRamp(r, tiers);
            return r;
        }

        /** Which of a ramp's segments exist: the tiers with households, as a mask. */
        static String rampShape(double[] tiers) {
            double sum = 0;
            for (double v : tiers) sum += v;
            StringBuilder s = new StringBuilder();
            for (double v : tiers) s.append(sum > 0 && v > 0 ? '1' : '0');
            return s.toString();
        }

        /** A ramp's segments as wide as their households: the shape stands (rampShape), the widths move. */
        static void fillRamp(HBox r, double[] tiers) {
            double sum = 0;
            for (double v : tiers) sum += v;
            int k = 0;
            for (int i = 0; i < tiers.length; i++) {
                if (sum <= 0 || tiers[i] <= 0) continue;
                ((Region) r.getChildren().get(k++)).setPrefWidth(tiers[i] / sum * 1000);
            }
        }
    }

    /* --------------------------- outside the families --------------------------- */

    /** OUTSIDE THE FAMILIES' (i): who they are, the old page's words. */
    static final String OUTSIDE_INFO = "Families are built from the adults who work, and their children. "
            + "Everybody else is here: the out of work and the students keep their own books, the unhoused "
            + "have no home, the orphans are the children no family took, and the owner families, one for each "
            + "company listed on the exchange (fewer in a small town: never more than one adult in "
            + Math.round(1 / OwnerHousehold.OWNER_ADULT_SHARE) + "), live on its dividends and what they sell of its shares."
            + " Nobody's wage feeds the orphans: food assistance, when its dial is on, is what does. The orphans and the unhoused"
            + " get sick " + String.format("%.1f", Unemployment.UNHOUSED_SICKNESS) + "× as often and die "
            + String.format("%.1f", Unemployment.UNHOUSED_MORTALITY) + "× as often as people with a home; both are in the sick rate and the deaths.";

    /** The five tiles (the panel: five rows in one card), the pool's month and EI, and the table by age behind details (Wide's, in the panel). */
    List<javafx.scene.Node> outsideRow() {
        List<javafx.scene.Node> out = new ArrayList<>();
        List<Tile> tiles = outsideTiles();
        // Kept: each tile in a scope of its own, by its name; the pool and the fold in theirs.
        // UX9: five across on the wide page; in the panel five rows, icon, name, count, split and the line, one under another in a card.
        if (narrow()) {
            out.add(Kept.scope("rows", () -> {
                VBox card = card(0);
                for (int i = 0; i < tiles.size(); i++) {
                    Tile tile = tiles.get(i);
                    boolean last = i == tiles.size() - 1;
                    card.getChildren().add(Kept.scope(tile.name(), () -> outsideLine(tile, last)));
                }
                return card;
            }));
        } else {
            List<javafx.scene.Node> drawn = new ArrayList<>();
            for (Tile tile : tiles) drawn.add(Kept.scope(tile.name(), () -> outsideTile(tile)));
            out.add(Kept.scope("tiles", () -> PanelPieces.cards(false, tiles.size(), drawn)));
        }
        out.add(Kept.scope("pool", this::poolCard));
        FamilyModel families = ui.game.getFamilies();
        Unemployment u = ui.game.getUnemployment();
        // UX9: no red box here. What is true of the orphans and the unhoused is in the (i) above and the tiles' and cells' tips.
        if (narrow()) {
            out.add(Kept.scope("fold", () -> PanelPieces.openWide(ui, "Everybody outside the families, by age, is a table",
                    "the table behind \"details\" on the wide page")));
        } else {
            out.add(Kept.scope("fold", () -> details("outside", "everybody outside the families, by age",
                    outsideTable(u, families, unhousedByBand()))));
        }
        return out;
    }

    /** One tile: its icon, name, count, split, and a sparkline of the last ten years. */
    VBox outsideTile(Tile t) {
        Label name = words(t.name(), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        Label count = figure(people(t.count()), Palette.SIZE_SECTION, t.tone());
        HBox top = Kept.row(Palette.GAP, iconSquare(t.icon(), Palette.PEOPLE, 28, 15), Kept.column(0, name, count));
        top.setAlignment(Pos.CENTER_LEFT);
        Label split = words(t.split(), Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        VBox c = Kept.column(4, top, split, spark(ui.game.getHistorySave().aligned(t.series()), 120, 24));
        c.setMaxWidth(Double.MAX_VALUE);
        String rest = CARD + " -fx-cursor: hand; -fx-border-color: ";
        c.setStyle(rest + Palette.EDGE + ";");
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(rest + Palette.ACCENT + ";"));
        Kept.give(c.onMouseClickedProperty(), e -> openOutside(t.name()));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest + Palette.EDGE + ";"));
        Kept.tip(c, outsideTip(t), 250);
        return c;
    }

    /** What hovering an outside tile or row says: its count, its split, the line, where a click goes, and what is true of the orphans and the unhoused. */
    String outsideTip(Tile t) {
        return t.name() + ": " + people(t.count()) + "\n" + t.split()
                + "\nthe line: the last ten years\nClick: " + t.where()
                + ("Orphans".equals(t.name()) ? "\n\n" + orphansWords(orphansRow()) : "No home".equals(t.name()) ? "\n\n" + unhousedWords() : "");
    }

    /**
     * One outside tile as a row of the panel (UX9): its icon, its name with the count, the split in words under them, and the last ten
     * years' line at the right; a hairline under it but the last. The words are body size, the name a label's.
     */
    VBox outsideLine(Tile t, boolean last) {
        Label name = words(t.name(), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label count = figure(people(t.count()), Palette.SIZE_HEADING, t.tone());
        HBox head = Kept.row(8, name, count);
        head.setAlignment(Pos.BASELINE_LEFT);
        Label split = words(t.split(), Palette.SIZE_BODY, Palette.TEXT_MUTED);
        split.setMinHeight(Region.USE_PREF_SIZE);
        VBox said = Kept.column(1, head, split);
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox row = Kept.row(10, iconSquare(t.icon(), Palette.PEOPLE, 28, 15), said, spark(ui.game.getHistorySave().aligned(t.series()), 120, 24));
        row.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(0, row);
        c.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 7 4 7 4; -fx-cursor: hand; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 " + (last ? 0 : 1) + " 0;"
                + " -fx-background-color: ";
        c.setStyle(rest + (c.isHover() ? Palette.PINNED : "transparent") + ";");
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(rest + Palette.PINNED + ";"));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(rest + "transparent;"));
        Kept.give(c.onMouseClickedProperty(), e -> openOutside(t.name()));
        Kept.tip(c, outsideTip(t), 250);
        return c;
    }

    /** Where an outside tile's click goes: Services for the students and the prisons, the books for the rest. */
    void openOutside(String name) {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        switch (name) {
            case "Students":  toServices("Education", null); return;
            case "In prison": toServices("Safety", ServicesScreen.OVERVIEW); return;
            case "Orphans": {
                Household most = null;
                for (AgeBand b : AgeBand.values()) {
                    Household o = bal == null ? null : bal.orphans(b);
                    if (o != null && (most == null || o.households() > most.households())) most = o;
                }
                toBooks(most == null ? null : "OUT:" + most.key());
                return;
            }
            default: {
                Household most = null;
                if (bal != null) {
                    for (UnemployedHousehold.Status st : UnemployedHousehold.Status.values()) {
                        Household h = bal.unemployed(st);
                        if (h != null && (most == null || h.households() > most.households())) most = h;
                    }
                }
                toBooks(most == null ? null : "OUT:" + most.key());
            }
        }
    }

    /** A sparkline of the last `months` of a history series, in the people teal; a dash with no history. */
    javafx.scene.Node spark(double[] series, int months, double tall) {
        double w = 120;
        int from = Math.max(0, series.length - months);
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        int points = 0;
        for (int i = from; i < series.length; i++) {
            if (!Double.isFinite(series[i])) continue;
            lo = Math.min(lo, series[i]);
            hi = Math.max(hi, series[i]);
            points++;
        }
        // Kept: the two shapes of sparkline (a dash, a line) each in a scope of its own.
        if (points < 2) {
            return Kept.scope("none", () -> {
                Label none = words("no history yet", Palette.SIZE_LABEL, Palette.TEXT_SPENT);
                none.setMinHeight(tall);
                return none;
            });
        }
        lo = Math.min(lo, 0);
        double floor = lo, ceiling = hi;
        return Kept.scope("line", () -> {
            javafx.scene.shape.Polyline line = Kept.of(javafx.scene.shape.Polyline.class, javafx.scene.shape.Polyline::new);
            line.setFill(null);
            line.setStroke(javafx.scene.paint.Color.web(Palette.PEOPLE));
            line.setStrokeWidth(1.5);
            int n = series.length - from;
            List<Double> pts = new ArrayList<>();
            for (int i = from; i < series.length; i++) {
                if (!Double.isFinite(series[i])) continue;
                double x = n > 1 ? (double) (i - from) / (n - 1) * w : 0;
                double y = ceiling > floor ? tall - (series[i] - floor) / (ceiling - floor) * (tall - 2) - 1 : tall / 2;
                pts.add(x);
                pts.add(y);
            }
            line.getPoints().setAll(pts);
            javafx.scene.layout.Pane holder = Kept.plain(line);
            holder.setMinSize(w, tall);
            Pieces.prefSize(holder, w, tall);
            holder.setMaxSize(w, tall);
            Kept.give(holder.mouseTransparentProperty(), true);
            return holder;
        });
    }

    /** The pool's month, in against out, and EI: what it paid against what the premiums raised. */
    VBox poolCard() {
        Pool p = pool();
        // UX9: in the panel the two halves stand one under the other; their small words are body size in both forms (a paragraph of three lines is never 9 px).
        boolean narrow = narrow();
        int small = Palette.SIZE_BODY;
        double scale = Math.max(p.inTotal(), p.outTotal());
        VBox flows = Kept.column(4,
                poolBar("in " + flowText(p.inTotal()), p.in(), scale),
                poolBar("out " + flowText(p.outTotal()), p.out(), scale),
                infoLine(flowText(p.droppedOffEi()) + " reached the end of their EI this month",
                        "Only jobs that actually close put somebody on EI; an arrival who finds no "
                        + "work is on it too. It lasts twelve months. Past that they live on what "
                        + "they saved and what the bank will lend, and when both are gone and the "
                        + "rent is not paid, a quarter leave and the rest lose their home.",
                        false, small, Palette.TEXT_MUTED, narrow ? PanelPieces.CARD_WIDE : 520));
        HBox.setHgrow(flows, Priority.ALWAYS);
        flows.setMinWidth(0);

        String paidLine = "EI paid " + money(p.paid())
                + (p.perClaimant() > 0 ? " (" + moneyFull(p.perClaimant()) + " a claimant)" : "")
                + " · premiums " + money(p.premiums()) + String.format(" at %.2f%% of wages", p.premiumRate() * 100);
        VBox ei = Kept.column(4, words(paidLine, Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                bulletBar(p.premiums(), p.paid(), Palette.MONEY, 0, null),
                infoLine(p.cover(), p.coverWhole(), false, small, Palette.TEXT_MUTED, narrow ? PanelPieces.CARD_WIDE : 400));
        ei.setMinWidth(300);
        ei.setPrefWidth(narrow ? PanelPieces.CARD_WIDE : 440);

        javafx.scene.layout.Pane body = narrow ? Kept.column(Palette.GAP_SECTION, flows, ei) : Kept.row(Palette.GAP_SECTION, flows, ei);
        if (body instanceof HBox row) row.setAlignment(Pos.TOP_LEFT);
        VBox c = card(6);
        c.getChildren().addAll(cardHead("THE POOL THIS MONTH", null, hint("who joined the out of work, and who left")), body);
        return c;
    }

    /** One of the pool's two bars, on the two's common scale, with its parts named under it. */
    VBox poolBar(String caption, List<Slice> parts, double scale) {
        List<Segment> segs = new ArrayList<>();
        StringBuilder named = new StringBuilder(caption + ": ");
        boolean first = true;
        for (Slice s : parts) {
            segs.add(new Segment(Math.max(0, s.amount()), s.colour(), false, null, null,
                    s.name() + ": " + flowText(s.amount()), null));
            if (!first) named.append(" · ");
            named.append(flowText(s.amount())).append(' ').append(s.name());
            first = false;
        }
        SegmentBar bar = segmentBar(segs, scale > 0 ? scale : 1, null, 0, 10);
        Label words = words(named.toString(), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        return Kept.column(2, bar, words);
    }

    /* ---------------------------------- work ---------------------------------- */

    /**
     * WORK: its five figures, the labour line, the ladder drawn, the professions, three tables behind details (the panel: the
     * figures as the page's row, each rung two lines, and one line for the three tables, which are Wide's).
     */
    VBox workCard() {
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        long unfilled = 0;
        for (long v : pm.getJobVacancy()) unfilled += v;
        boolean narrow = narrow();
        VBox c = card(8);
        long open = unfilled;
        if (narrow) {
            c.getChildren().add(Kept.scope("figures", () -> PanelPieces.figures(List.of(
                    PanelPieces.Figure.of("WORKERS", people(pm.getWorkforce()), Palette.TEXT_HEAD, null),
                    PanelPieces.Figure.of("POSTS", people(pm.getTotalJobs()), Palette.TEXT_HEAD, null),
                    PanelPieces.Figure.of("UNFILLED", people(open), open > 0 ? Palette.WARN : Palette.TEXT_HEAD, null),
                    PanelPieces.Figure.of("IN A JOB", people(pm.getJobsFilled()), Palette.TEXT_HEAD, null),
                    PanelPieces.Figure.of("LOOKING", people(pm.getUnemployed()), Palette.TEXT_HEAD, null)))));
        } else {
            c.getChildren().add(Kept.scope("strip", () -> {
                HBox strip = Kept.row(Palette.GAP_SECTION,
                        mini("WORKERS", people(pm.getWorkforce()), Palette.TEXT_HEAD),
                        mini("POSTS", people(pm.getTotalJobs()), Palette.TEXT_HEAD),
                        mini("UNFILLED", people(open), open > 0 ? Palette.WARN : Palette.TEXT_HEAD),
                        mini("IN A JOB", people(pm.getJobsFilled()), Palette.TEXT_HEAD),
                        mini("LOOKING", people(pm.getUnemployed()), Palette.TEXT_HEAD));
                strip.setAlignment(Pos.CENTER_LEFT);
                return strip;
            }));
        }
        String[] labour = labourWords();
        c.getChildren().add(infoLine(labour[0], labour[1], false, narrow ? Palette.SIZE_BODY : Palette.SIZE_LABEL, labour[2],
                narrow ? PanelPieces.CARD_WIDE : 700));

        List<Rung> rungs = ladder();
        double scale = 0;
        for (Rung r : rungs) scale = Math.max(scale, Math.max(r.open(), r.queue()));
        double ladderScale = scale;
        String pulled = pulledWords();
        // Kept: a rung in a scope of its own, by its band, since the ladder's bands come and go.
        if (narrow) {
            // UX9: the ladder in the panel: its head with the (i), a rung to two lines over the bar, and the key under them.
            c.getChildren().add(cardHead("THE SKILL LADDER", LADDER_INFO));
            VBox ladder = Kept.column(6);
            for (Rung r : rungs) ladder.getChildren().add(Kept.scope(r.band(), () -> rungLines(r, ladderScale, pulled)));
            c.getChildren().add(ladder);
            javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, Palette.GAP_TIGHT);
            key.getChildren().addAll(ladderKey());
            c.getChildren().add(key);
        } else {
            VBox ladder = Kept.column(4);
            for (Rung r : rungs) ladder.getChildren().add(Kept.scope(r.band(), () -> rung(r, ladderScale, pulled)));
            HBox key = Kept.row(Palette.GAP_LOOSE);
            key.getChildren().addAll(ladderKey());
            c.getChildren().addAll(cardHead("THE SKILL LADDER", LADDER_INFO, key), ladder);
        }
        String oneMarket = oneMarketNote(pm);
        if (oneMarket != null) c.getChildren().add(Kept.scope("one market", () -> words(oneMarket, Palette.SIZE_BODY, Palette.TEXT_LABEL)));

        javafx.scene.layout.FlowPane professions = Kept.scope("professions", () -> {
            javafx.scene.layout.FlowPane f = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
            for (EducationType type : EducationType.values()) {
                if (!type.isProfessional()) continue;
                JobType job = type.licenses();
                long posts = pm.getJobs()[job.ordinal()];
                double held = pm.getLicensed(job);
                if (posts <= 0 && held < .5) continue;
                f.getChildren().add(Kept.scope(type, () -> chip(String.format("%s %s / %s · %s",
                        capitalised(ui.buildScreen.jobPlural(job)), people(held), people(posts),
                        times(market.licencePremium(job))), held < posts ? Palette.BAD : Palette.TEXT_LABEL, Palette.SIZE_LABEL)));
            }
            return f;
        });
        if (!professions.getChildren().isEmpty()) {
            c.getChildren().add(Kept.scope("licensed", () -> {
                Label said = words("Licensed:", Palette.SIZE_LABEL, Palette.TEXT_LABEL);
                // The chips run on to another line in the panel, so they stand under their word; Wide has them beside it.
                if (narrow) return Kept.column(Palette.GAP_TIGHT, said, professions);
                HBox prof = Kept.row(Palette.GAP, said, professions);
                prof.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(professions, Priority.ALWAYS);
                return prof;
            }));
        }

        if (narrow) {
            // The ladder's bands, the licensed professions and every post are tables of many columns: Wide's (UX9).
            c.getChildren().add(PanelPieces.openWide(ui, WORK_WIDE, null));
        } else {
            // Kept: each table in a scope of its own, so a table that is not drawn (no licensed posts) shifts no other's cells.
            javafx.scene.layout.GridPane gated = Kept.scope("professions table", () -> professionTable(pm, market));
            VBox ladderFold = details("ladder", "the skill ladder as a table",
                    Kept.scope("ladder table", () -> ladderTable(pm, market, ui.game.getEducation().getStudying())));
            VBox professionFold = details("professions", "the licensed professions",
                    gated != null ? gated : Kept.scope("no licensed", () -> words("No licensed posts and nobody licensed.",
                            Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
            VBox postFold = details("posts", "every post in the city",
                    Kept.scope("posts table", () -> jobTable(pm.getJobs(), pm.getJobVacancy(), pm.getJobFillRate(), pm.getWagesPerType())));
            // The three links stand on one line while all three are shut, and one under another once a table is open under its own.
            boolean allShut = !detailsOpen.contains("ladder") && !detailsOpen.contains("professions") && !detailsOpen.contains("posts");
            c.getChildren().add(allShut
                    ? Kept.scope("folds shut", () -> {
                        HBox line = Kept.row(Palette.GAP_SECTION, ladderFold, professionFold, postFold);
                        line.setAlignment(Pos.TOP_LEFT);
                        return line;
                    })
                    : Kept.scope("folds", () -> Kept.column(4, ladderFold, professionFold, postFold)));
        }
        c.getChildren().add(words(String.format("Minimum wage %s a month; unskilled work goes for %s at the going rate.%s",
                cash(market.cashMinimumWage()), cash(market.cashGoingRate()), wantedNote(ui.game.getWantedPosts())),
                narrow ? Palette.SIZE_BODY : Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return c;
    }

    /** What the panel's one line says for the work's three tables (UX9). */
    static final String WORK_WIDE = "The skill ladder, the licensed professions and every post in the city are tables";

    /** The ladder's key: what the filled bar is, and what the outlined one, in label size. */
    private List<javafx.scene.Node> ladderKey() {
        return List.of(Pieces.keySwatch(Palette.PEOPLE, "open: posts this band can be put into", false, Palette.SIZE_LABEL),
                LandScreen.ghostSwatch(Palette.PEOPLE_LIGHT, "queue: everyone who can take them", Palette.SIZE_LABEL));
    }

    /**
     * The posts the wages are priced on beyond the open ones (LD1): what the city's businesses wanted and the
     * staffing gate would not let them open for want of these workers (WantedPosts), as a sentence to follow the
     * minimum wage's; empty when there are none. In the one caption rather than a line of its own, so the page has
     * the same nodes whether or not there are any.
     */
    static String wantedNote(WantedPosts wanted) {
        if (wanted == null || !wanted.any()) return "";
        List<String> parts = new ArrayList<>();
        for (WageBand band : WageBand.values()) {
            double n = wanted.getLatent(band);
            if (n < .5) continue;
            parts.add(people(n) + " " + switch (band) {
                case NONE -> "unskilled";
                case DIPLOMA -> "diploma";
                case COLLEGE -> "college";
                case UNIVERSITY -> "university";
            });
        }
        if (parts.isEmpty()) return "";
        String list = parts.size() == 1 ? parts.get(0)
                : String.join(", ", parts.subList(0, parts.size() - 1)) + " and " + parts.get(parts.size() - 1);
        return " The tight column also counts " + list + " posts that businesses wanted and could not staff,"
                + " so those wages rise until the workers come.";
    }

    /** The ladder's (i): the old legend. */
    static final String LADDER_INFO = "open = posts this band can be put into (licensed posts are on the "
            + "chips under the ladder). queue = its own workers plus everyone over-qualified who came down for "
            + "the same jobs, less any drawn further down by better pay. chance = open/queue, which is what "
            + "decides whether anybody in this band moves here at all. tight = the posts against the queue the wage "
            + "is priced on: open, and any post a business wanted and could not staff (the note under the tables). "
            + "pay = the band's wage against the going "
            + "rate, red over 1.05x: the shortage showing up as money before it shows up as a gap.";

    /** "Doctors" from "doctors". */
    static String capitalised(String s) {
        return s == null || s.isEmpty() ? "" : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
    /** A small figure under a caption, for the Work card's strip. */
    static VBox mini(String caption, String value, String tone) {
        return Kept.column(0, words(caption, Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                figure(value, Palette.SIZE_SECTION, tone));
    }

    /** What a rung says of its bar: "414 open · 689 queue". */
    static String rungFigures(Rung r) {
        return people(r.open()) + " open · " + people(r.queue()) + " queue";
    }

    /** A rung's chance chip's words. */
    static String chanceChip(Rung r) { return String.format("chance %.0f%%", r.chance() * 100); }

    /** A rung's pay chip's words. */
    static String payChip(Rung r) { return String.format("pay %.2f×", r.premium()); }

    /** The pool's small lines as they start, for the bench to read their type: the two bars' words, the end of EI, the cover. */
    List<String> poolSmallWords() {
        Pool p = pool();
        return List.of("in " + flowText(p.inTotal()) + ": ", "out " + flowText(p.outTotal()) + ": ",
                flowText(p.droppedOffEi()) + " reached the end of their EI", p.cover());
    }

    /** A rung's chips, chance, pay and reach, and the (i) after them: label size on both forms. */
    private HBox rungChips(Rung r, String pulled) {
        HBox chips = Kept.row(Palette.GAP_TIGHT, chip(chanceChip(r), Palette.TEXT_LABEL, Palette.SIZE_LABEL),
                chip(payChip(r), payTone(r.premium()), Palette.SIZE_LABEL));
        if (r.reach() > 0) {
            chips.getChildren().add(Kept.scope("reach", () -> chip(String.format("reach %.0f%%", r.reach() * 100), Palette.TEXT_LABEL, Palette.SIZE_LABEL)));
        }
        chips.getChildren().add(infoButton(pulled, false));
        chips.setAlignment(Pos.CENTER_LEFT);
        chips.setMinWidth(Region.USE_PREF_SIZE);
        return chips;
    }

    /** One rung: its name, the queue as an outline with the open posts filled over it, the figures, the chips. */
    HBox rung(Rung r, double scale, String pulled) {
        Label name = words(r.band().label(), Palette.SIZE_LABEL, Palette.TEXT_BODY);
        name.setMinWidth(110);
        name.setPrefWidth(110);
        Pair pair = Kept.of(Pair.class, Pair::new);
        pair.set(r.open(), r.queue(), scale);
        HBox.setHgrow(pair, Priority.ALWAYS);
        Label figures = words(rungFigures(r), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        figures.setMinWidth(150);
        figures.setPrefWidth(150);
        HBox row = Kept.row(Palette.GAP, name, pair, figures, rungChips(r, pulled));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(30);
        return row;
    }

    /** One rung in the panel (UX9): its name, its figures and its chips with the (i) on a line, and the bar under it at the card's width. */
    VBox rungLines(Rung r, double scale, String pulled) {
        Label name = words(r.band().label(), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        name.setMinWidth(Region.USE_PREF_SIZE);
        Label figures = words(rungFigures(r), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        figures.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(figures, Priority.ALWAYS);
        HBox line = Kept.row(Palette.GAP_LOOSE, name, figures, rungChips(r, pulled));
        line.setAlignment(Pos.CENTER_LEFT);
        Pair pair = Kept.of(Pair.class, Pair::new);
        pair.set(r.open(), r.queue(), scale);
        pair.setPrefWidth(PanelPieces.CARD_WIDE);
        pair.setMaxWidth(PanelPieces.CARD_WIDE);
        return Kept.column(2, line, pair);
    }

    /** The queue as a tinted outline and the open posts filled over it, on one scale. */
    static final class Pair extends javafx.scene.layout.Pane {
        private double open, queue, scale;
        private final Region q = new Region(), o = new Region(), track = new Region();

        /** Its three bars, made once in its life (Kept: a kept Pair is told each month's figures by set()). */
        Pair() {
            track.setStyle("-fx-background-color: " + Palette.CONTROL + "; -fx-background-radius: 4;");
            q.setStyle("-fx-background-color: " + Palette.PEOPLE_LIGHT + "33; -fx-border-color: " + Palette.PEOPLE_LIGHT
                    + "; -fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4;");
            o.setStyle("-fx-background-color: " + Palette.PEOPLE + "; -fx-background-radius: 4;");
            getChildren().addAll(track, q, o);
            setMinWidth(80);
            setPrefWidth(640);
            setMinHeight(16);
            setPrefHeight(16);
        }

        /** The posts open, the queue for them, and the scale they share: laid out again only when one moved. */
        void set(double open, double queue, double scale) {
            if (open == this.open && queue == this.queue && scale == this.scale) return;
            this.open = open;
            this.queue = queue;
            this.scale = scale;
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            double band = 14, y = (h - band) / 2;
            track.resizeRelocate(0, y, w, band);
            double qw = scale > 0 ? w * queue / scale : 0, ow = scale > 0 ? w * open / scale : 0;
            Kept.give(q.visibleProperty(), qw > 0);
            q.resizeRelocate(0, y, Math.max(1, qw), band);
            Kept.give(o.visibleProperty(), ow > 0);
            o.resizeRelocate(0, y + 3, Math.max(1, ow), band - 6);
        }
    }

    /* =====================================================================
       THE TABLES BEHIND "details", and the pieces they share with the
       Household money page.
       ===================================================================== */

    /** Who arrived, or who left, by the skill they hold. */
    javafx.scene.layout.GridPane mixTable(double[] mix, double total) {

        javafx.scene.layout.GridPane table =
                grid(new double[] {150, 84, 70}, rightAfterFirst(3));
        gridHead(table, "skill", "people", "share");

        int line = 1;
        for (WageBand band : WageBand.values()) {
            double n = mix[band.ordinal()];
            String tone = n <= 0 ? Palette.TEXT_SPENT : Palette.TEXT_BODY;
            table.add(gridCell(band.label(), tone, Palette.SIZE_CAPTION, false), 0, line);
            table.add(gridCell(people(n), tone, Palette.SIZE_CAPTION, true), 1, line);
            table.add(gridCell(String.format("%.1f%%", total > 0 ? n / total * 100 : 0),
                    tone, Palette.SIZE_CAPTION, true), 2, line);
            line++;
        }
        return table;
    }


    /** Everybody outside the families, by age. A dot where nobody is. */
    javafx.scene.layout.GridPane outsideTable(Unemployment u, FamilyModel families,
                                                     double[] noDoor) {
        javafx.scene.layout.GridPane table = grid(
                new double[] {SHAPE_COL, 76, 70, 70, 70, 70, 70, 70}, rightAfterFirst(8));
        gridHead(table, "age", "out of work", "students", "no home", "orphans", "in prison", "owners", "total");

        double students = families.getSeekers(FamilyModel.Seeker.STUDENT);
        double prisoners = ui.game.getCrime().prisoners();
        // The owner families' adults (BO1-S), out of the families as the census counts them.
        double ownerAdults = families.getOwnerAdults();
        double[] sum = new double[7];
        int line = 1;
        for (AgeBand band : AgeBand.values()) {
            int b = band.ordinal();
            double out = band == AgeBand.ADULT ? u.getPool() : 0;
            double study = band == AgeBand.ADULT ? students : 0;
            double home = noDoor[b];
            double orphan = families.getOrphans(band);
            double inside = band == AgeBand.ADULT ? prisoners : 0;
            double owning = band == AgeBand.ADULT ? ownerAdults : 0;
            // The out of work who lost their home are in both columns; the total counts them once.
            double total = out + study + orphan + inside + owning
                    + home - (band == AgeBand.ADULT ? Math.min(home, u.getUnhoused()) : 0);
            double[] row = { out, study, home, orphan, inside, owning, total };
            table.add(gridCell(band.getLabel().toLowerCase(), Palette.TEXT_BODY,
                    Palette.SIZE_CAPTION, false), 0, line);
            for (int c = 0; c < row.length; c++) {
                String tone = row[c] < .5 ? Palette.TEXT_SPENT
                        : c == 2 || c == 3 ? Palette.BAD_SOFT : Palette.TEXT_BODY;
                table.add(gridCell(cell(row[c]), tone, Palette.SIZE_CAPTION, true), c + 1, line);
                sum[c] += row[c];
            }
            line++;
        }
        table.add(gridCell("everybody", Palette.TEXT_HEAD, Palette.SIZE_CAPTION, false), 0, line);
        for (int c = 0; c < sum.length; c++) {
            table.add(gridCell(cell(sum[c]), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), c + 1, line);
        }
        return table;
    }

    /**
     * Household shape down the side, pay tier across the top.
     *
     * The same two axes the affordability grid crosses, counting households
     * instead of dollars - so a player can read "the city's large families are
     * the poor ones" off one screen and "and here is what that costs them" off
     * the other.
     */
    javafx.scene.layout.GridPane shapeMatrix(FamilyModel families) {

        int columns = PayTier.values().length + 2;
        double[] widths = new double[columns];
        widths[0] = SHAPE_COL;
        for (int i = 1; i < columns; i++) widths[i] = 64;

        javafx.scene.layout.GridPane table = grid(widths, rightAfterFirst(columns));

        String[] heads = new String[columns];
        heads[0] = "household";
        int at = 1;
        for (PayTier tier : PayTier.values()) heads[at++] = shortTier(tier);
        heads[at] = "total";
        gridHead(table, heads);

        /*
         * WHAT ONE EARNER WAS PAID THIS MONTH (0.7.27), the household money
         * page's figure (HouseholdAccounts.wagePerEarner()). The row read
         * PayTier.getMonthlyWage(), the tiers' founding anchors - $3,460 to
         * $15,600 - beside a live wage of $3,819 to $19,563.
         */
        HouseholdAccounts hh = ui.game.getHouseholds();
        int line = 1;
        table.add(gridCell("one earner was paid", Palette.TEXT_MUTED,
                Palette.SIZE_CAPTION, false), 0, line);
        int col = 1;
        for (PayTier tier : PayTier.values()) {
            double paid = hh.wagePerEarner(families, tier);
            table.add(gridCell(paid > 0 ? tightMoney(toDollars(paid)) : ".",
                    Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), col++, line);
        }
        line++;
        double[] working = new double[PayTier.values().length];

        for (FamilyStructure shape : FamilyStructure.values()) {
            double count = families.totalOf(shape);
            if (count < .5) continue;

            // Flatshares in amber wherever they appear: they are the one shape
            // nobody chooses, so a row of them is a housing shortage with a
            // number on it.
            String tone = shape == FamilyStructure.SHARED_ADULTS
                    ? Palette.WARN : Palette.TEXT_BODY;

            // Kept: a row in a scope of its own, by its shape, since shapes come and go.
            int rowAt = line;
            Kept.scope(shape, () -> {
                table.add(gridCell(shape.getLabel(), tone, Palette.SIZE_CAPTION, false), 0, rowAt);
                int across = 1;
                for (PayTier tier : PayTier.values()) {
                    double n = families.get(shape, tier);
                    if (!shape.isRetired()) working[tier.ordinal()] += n;
                    table.add(gridCell(cell(n), n < .5 ? Palette.TEXT_SPENT : tone,
                            Palette.SIZE_CAPTION, true), across++, rowAt);
                }
                table.add(gridCell(shape.isRetired() ? "no earner" : people(count),
                        tone, Palette.SIZE_CAPTION, true), across, rowAt);
            });
            line++;
        }

        /*
         * The column totals, which is the answer to "how rich is this city" -
         * of the WORKING households, the rows above that have a tier (0.7.27).
         * FamilyModel.totalOf(tier) counts the retired in the first column,
         * where they sit by convention, so the unskilled column read 24,697
         * households of which 9,725 earned nothing. The last cell is every
         * household, the retired with them.
         */
        table.add(gridCell("working households", Palette.TEXT_HEAD,
                Palette.SIZE_CAPTION, false), 0, line);
        col = 1;
        for (PayTier tier : PayTier.values()) {
            table.add(gridCell(cell(working[tier.ordinal()]), Palette.TEXT_HEAD,
                    Palette.SIZE_CAPTION, true), col++, line);
        }
        table.add(gridCell(people(families.totalHouseholds()),
                Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), col, line);
        return table;
    }

    /**
     * The bands this month's fill joined into one market, in a sentence, or
     * null when none were (0.7.18): workers take the best-paid post they
     * qualify for, so bands paying the same share the shortage.
     */
    String oneMarketNote(PopulationManager pm) {
        PopulationManager.BandFill fill = pm.fillByBand();
        StringBuilder names = new StringBuilder();
        WageBand[] bands = WageBand.values();
        for (int b = bands.length - 1; b >= 0; b--) {
            if (!fill.joinedAbove(bands[b])) continue;
            // A run of joined bands, named from the top down.
            java.util.List<String> run = new java.util.ArrayList<>();
            run.add(bands[b + 1].label());
            while (b >= 0 && fill.joinedAbove(bands[b])) run.add(bands[b--].label());
            b++;
            if (names.length() > 0) names.append("; ");
            for (int i = 0; i < run.size(); i++) {
                names.append(i == 0 ? "" : i == run.size() - 1 ? " and " : ", ").append(run.get(i));
            }
        }
        if (names.length() == 0) return null;
        int none = WageBand.NONE.ordinal();
        double own = pm.workforceByBand()[none];
        double down = Math.max(0, fill.placed[none] - Math.min(own, fill.placed[none]));
        return names + " fill as one market this month, their wages headed for the same level: workers take the "
                + "best-paid post they qualify for, so the shortage is shared up the ladder"
                + (down >= 1 ? String.format(" (%s over-qualified workers hold unskilled posts).", people(down)) : ".");
    }

    /** The skill ladder: what each band has, what it can take, and what it costs. */
    javafx.scene.layout.GridPane ladderTable(PopulationManager pm,
                                                     LabourMarket market,
                                                     double[] studying) {

        javafx.scene.layout.GridPane table = grid(
                new double[] {96, 74, 62, 70, 74, 62, 54, 54}, rightAfterFirst(8));
        gridHead(table, "skill", "workers", "study", "open", "queue", "chance", "tight", "pay");

        double[] own = pm.workforceByBand();
        // OPEN, not posts. A doctor post is not a job an ordinary graduate can
        // take, so counting it here would say the graduate band is short when
        // what is short is doctors - and the wage is priced on this number, so
        // the column has to be the one the market used. The posts only a
        // licence holder can fill are in the professions table below.
        double[] open = pm.staffablePostsByBand();
        double[] queue = pm.supplyByBand();

        int line = 1;
        for (WageBand band : WageBand.values()) {
            int b = band.ordinal();
            // Off an ungated job: the first university job in enum order is
            // the doctor, whose own licence premium is not the band's.
            double premium = market.bandPremium(band);

            /*
             * CHANCE is the number that decides who moves here, and it is not
             * the wage. It is this band's open posts against everybody queueing
             * for them - its own people PLUS every over-qualified worker who
             * came down a rung, less (0.7.18) any drawn further down by better
             * pay - which is why a city full of graduates doing
             * diploma work is not a city an incoming diploma-holder wants.
             */
            double chance = queue[b] > 0 ? Math.min(1, open[b] / queue[b]) : 1;

            // Red when the city is paying over the odds to staff it, which is
            // the shortage showing up as money before it shows up as a gap.
            String tone = premium > 1.05 ? Palette.BAD
                    : premium < .95 ? Palette.TEXT_MUTED : Palette.TEXT_BODY;

            String[] cells = {
                people(own[b]),
                people(studying[b]),
                people(open[b]),
                people(queue[b]),
                String.format("%.0f%%", chance * 100),
                String.format("%.2f", market.getTightness(band)),
                String.format("%.2fx", premium)
            };
            table.add(gridCell(band.label(), tone, Palette.SIZE_CAPTION, false), 0, line);
            for (int i = 0; i < cells.length; i++) {
                table.add(gridCell(cells[i], tone, Palette.SIZE_CAPTION, true), i + 1, line);
            }
            line++;
        }
        return table;
    }

    /** The posts only a licence can fill. Null when the city has none of them. */
    javafx.scene.layout.GridPane professionTable(PopulationManager pm,
                                                         LabourMarket market) {
        boolean any = false;
        for (JobType job : JobType.values()) {
            if (!PopulationManager.isGated(job)) continue;
            if (pm.getJobs()[job.ordinal()] > 0 || pm.getLicensed(job) > 0) any = true;
        }
        if (!any) return null;

        javafx.scene.layout.GridPane table = grid(
                new double[] {150, 78, 66, 62, 66, 118},
                new javafx.geometry.HPos[] {
                    javafx.geometry.HPos.LEFT, javafx.geometry.HPos.RIGHT,
                    javafx.geometry.HPos.RIGHT, javafx.geometry.HPos.RIGHT,
                    javafx.geometry.HPos.RIGHT, javafx.geometry.HPos.LEFT});
        gridHead(table, "profession", "licensed", "posts", "paying", "pulling", "school");

        int line = 1;
        for (EducationType type : EducationType.values()) {
            if (!type.isProfessional()) continue;
            JobType job = type.licenses();
            long posts = pm.getJobs()[job.ordinal()];
            double held = pm.getLicensed(job);
            if (posts <= 0 && held <= 0) continue;

            boolean built = ui.game.getBuildingManager()
                    .getBuiltEducationPlaces()[type.ordinal()] > 0;

            /*
             * PAYING is the realised premium over this profession's own band -
             * what the city actually hands a doctor above what it hands an
             * ordinary graduate. PULLING is what that buys in migrants, and it
             * is its own number: a profession draws on its own shortage, so a
             * hospital can import doctors into a city drowning in graduates.
             */
            double paying = market.licencePremium(job);
            String tone = held < posts ? Palette.BAD : Palette.TEXT_BODY;

            // Kept: a row in a scope of its own, by its profession, since professions come and go.
            int at = line;
            Kept.scope(type, () -> {
                table.add(gridCell(ui.buildScreen.jobLabel(job), tone, Palette.SIZE_CAPTION, false), 0, at);
                table.add(gridCell(people(held), tone,
                        Palette.SIZE_CAPTION, true), 1, at);
                table.add(gridCell(people(posts), tone,
                        Palette.SIZE_CAPTION, true), 2, at);
                table.add(gridCell(String.format("%.2fx", paying), tone,
                        Palette.SIZE_CAPTION, true), 3, at);
                table.add(gridCell(String.format("%.0f%%", Migration.reach(paying) * 100),
                        tone, Palette.SIZE_CAPTION, true), 4, at);
                table.add(gridCell(built ? "yes" : "none — imports only",
                        built ? Palette.TEXT_MUTED : Palette.WARN,
                        Palette.SIZE_CAPTION, false), 5, at);
            });
            line++;
        }
        return table;
    }

    /** Every kind of post the city has built, and how well it is staffed. */
    javafx.scene.layout.GridPane jobTable(long[] jobs, long[] vacancies,
                                                  double[] fillRates, double[] jobWage) {

        javafx.scene.layout.GridPane table = grid(
                new double[] {150, 74, 74, 62, 74, 112}, rightAfterFirst(6));
        gridHead(table, "post", "built", "unfilled", "staffed", "wage", "payroll");

        JobType[] kinds = JobType.values();
        int line = 1;
        for (int i = 0; i < jobs.length; i++) {
            if (jobs[i] <= 0) continue;
            String tone = fillRates[i] < .9 ? Palette.BAD : Palette.TEXT_BODY;
            // Kept: a row in a scope of its own, by its kind of post, since kinds come and go.
            int at = line, k = i;
            Kept.scope(kinds[i], () -> {
                table.add(gridCell(ui.buildScreen.jobLabel(kinds[k]), tone, Palette.SIZE_CAPTION, false), 0, at);
                table.add(gridCell(people(jobs[k]), tone,
                        Palette.SIZE_CAPTION, true), 1, at);
                table.add(gridCell(people(vacancies[k]),
                        vacancies[k] > 0 ? tone : Palette.TEXT_SPENT,
                        Palette.SIZE_CAPTION, true), 2, at);
                table.add(gridCell(String.format("%.0f%%", fillRates[k] * 100), tone,
                        Palette.SIZE_CAPTION, true), 3, at);
                table.add(gridCell(cash(jobWage[k]), tone,
                        Palette.SIZE_CAPTION, true), 4, at);
                table.add(gridCell(tightMoney(toDollars(jobWage[k] * jobs[k])), tone,
                        Palette.SIZE_CAPTION, true), 5, at);
            });
            line++;
        }
        return table;
    }

    /**
     * Whether the per-tier table shows one family or the whole city.
     *
     * A screen-level toggle rather than two tables, because they answer two
     * different questions and only one of them is being asked at a time: "can a
     * family like this live here" and "where is the city's money". Per family is
     * the default because it is the one a player can act on - a total of $12.4M
     * does not tell you whether anybody is short.
     */
    boolean householdPerFamily = true;

    /* =====================================================================
       HOUSEHOLD MONEY: CAN THE PEOPLE OF THIS CITY AFFORD TO LIVE IN IT?

       That is the whole question this page exists to answer, and the old one
       answered it with two nested tables and seven clicks. It had a row per pay
       tier, and behind each row a second table of the eleven household shapes
       inside that tier - so the answer, which is "an unskilled single parent
       cannot and an unskilled couple can", was seven disclosures deep and never
       visible in one place.

       The two tables were the same data cut twice. Household shape and pay tier
       are two axes of one grid, and every cell of it is already computable -
       HouseholdAccounts.statementFor(families, shape, tier) has been there the
       whole time. So the grid is the page: a row of household for every shape
       somebody lives in, six columns of tier, and in each cell what that
       household has left at the end of the month, tinted by how badly.

       WHY THE SHAPES ARE THE ROWS. There are eleven of them and six tiers, and
       a label like "Couple, a baby and a child" needs width a column cannot
       give it. Down the side it reads in full; across the top it would have had
       to be abbreviated into something nobody could parse.

       WHAT THE GRID SAYS THAT NEITHER TABLE COULD. Rent is one figure per front
       door and the shopping basket is one figure per head, so a row gets
       cheaper to the right as income climbs, and a column gets dearer downward
       as mouths are added. The diagonal where those two meet is the line
       between a household that saves and one that does not, and on the grid you
       can see exactly where it falls.

       A PAGE OF ITS OWN SINCE 0.7.27, "People › Household money", joined to
       People by the chip strip in both heads - it was a sector report under a
       bare button below the People page's scroller. The open cell's books sit
       BESIDE the grid at 1,200 px and wider, held at the top of the view as
       the page scrolls, so opening a cell never scrolls the grid away; under
       that they stack under the grid as before, and the page brings the two
       into view itself (revealTop, revealBottom). The tier heads carry the
       wage one earner of the tier was paid (HouseholdAccounts.wagePerEarner()).
       The verdict counts every row drawn, the retired and the people outside
       the families as well as the families (it said "every kind of household
       covers its month" over five red rows), and the rows below the rule are
       measured against a basket, Household.subsistence(), not against what a
       household with savings would like to spend. The city's month is a
       waterfall, with the bank's account fees a step of their own (the
       statement left them out and did not foot).

       THE MATRIX IS THE PAGE (UX20, mockup 11), in the panel as in Wide: two
       bands of shapes (young adults, established), the retired under it by the
       tier they retired from, those outside the families a tile each, every
       cell on one scale from deep red to deep green (matrixWash, the one
       function) and a switch over it, Left over | Months of cover
       (HouseholdBalance.monthsOfCover). The panel's one-line-per-tier rows,
       the retired's twenty list rows, the "who they are" fold and the
       one-household-or-all strip went into it; the head keeps the share going
       short, the verdict's sentence and four companions.
       ===================================================================== */

    /** Which cell is open: "tier:shape", with ":YOUNG" for that stage, or "OUT:" and a ledger's key. Empty for none. */
    String openCell = "";

    /** Set by a click that opens a cell, so the panel it opened is brought into view. */
    boolean revealOpened = false;

    /** What this draw should bring into view, once, when the books stack under the grid: the grid's top and the panel's foot. */
    javafx.scene.Node revealTop = null;
    javafx.scene.Node revealBottom = null;

    /** The page's (i): what its money is counted in. */
    static final String IN_DOLLARS = "Every figure on this page is in dollars, not the thousands the rest of the "
            + "game counts in. What a household has left is its month: what came in, less the tax, the rent, the "
            + "fees and the shopping.";

    /** The order a household pays in, and what happens when it comes up short: the verdict's (i). */
    static final String PAID_IN_ORDER = "The order is fixed: the payslip first, then rent, then the fees and the card minimum, and "
            + "the shop takes what is left. A household short of the last one "
            + "spends its savings, then borrows — at a rate that climbs with what "
            + "it already owes — and only when both are gone does it eat less. "
            + "That last step is a health problem: hunger is in the sick rate.";

    /** WITHOUT ENOUGH's tooltip: what a kind of working household is, and what short of enough means. */
    static final String WITHOUT_ENOUGH = "Kinds of working household: a family shape at a pay tier and an adult stage, each kind with"
            + " households in it. One is without enough when its month, after the shopping it did, leaves it less than nothing.";

    /** The five money vitals: what they keep, what rent takes, who goes short, the income behind it, and how many kinds of working household end the month short. */
    Cell[] moneyCells() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        double savingRate = hh.getSavingRate();
        double burden = hh.getRentBurden();
        Verdict v = verdict();
        return new Cell[] {
            new Cell("THEY KEEP", String.format("%.1f%%", savingRate * 100), "of what they take home",
                    savingRate < 0 ? Palette.BAD : savingRate < .03 ? Palette.WARN : Palette.GOOD, null),
            new Cell("RENT TAKES", String.format("%.0f%%", burden * 100),
                    burden > .35 ? "over a third — rent-burdened" : "of take-home pay",
                    burden > .35 ? Palette.BAD : burden > .25 ? Palette.WARN : Palette.GOOD, null),
            // The note is People's short one and its tooltip the split in full (UX9): one figure, one set of words, on both pages.
            new Cell("GOING SHORT", goingShortFigure(bal), goingShortNote(),
                    goingShortToneOf(bal), "The shops that feed them: Build › Shops\n" + goingShortWords()),
            // INCOME PER RESIDENT (0.7.27): PER WORKER read population over workforce under a
            // caption that said "people carried by each job" - neither of the People page's two.
            new Cell("INCOME PER RESIDENT", tightMoney(toDollars(hh.getIncomePerResident())),
                    "an average filled job pays " + tightMoney(toDollars(hh.getAverageWage())),
                    Palette.TEXT_HEAD, null),
            // The verdict's own count as a figure (UX9): bad when any kind ends the month short, good when none does.
            // ...and no colour of its own while there is no working household to count.
            new Cell("WITHOUT ENOUGH", v.kinds() == 0 ? "—" : v.shortKinds() + " of " + v.kinds(),
                    v.kinds() == 0 ? "no working household yet" : "kinds of working household",
                    v.kinds() == 0 ? Palette.TEXT_HEAD : v.shortKinds() > 0 ? Palette.BAD : Palette.GOOD, WITHOUT_ENOUGH),
        };
    }

    /** The door a money vital opens, or null: GOING SHORT's is the shops that feed them. */
    private Runnable moneyDoor(Cell c) {
        return "GOING SHORT".equals(c.label()) ? () -> ui.buildScreen.openCategory(BuildAdvice.SHOPS) : null;
    }

    /**
     * The verdict over the grid (0.7.27), counting every row drawn: the
     * working households' cells by what their month leaves; the rows below
     * the rule - the retired, the out of work, the students, the orphans,
     * the prison, the owner families - by whether they could plan a basket at all (red, going
     * hungry) or cover it only out of what they had put by or borrowed
     * (amber, living on savings).
     */
    record Verdict(String tone, String word, String words, String whole, int kinds, int shortKinds,
                   List<Kind> onSavings, List<Kind> hungry) { }

    /** A kind of household below the rule that goes hungry or lives on savings: the ledger's label, its people and its households, and the key its cell opens under. */
    record Kind(String label, double people, double households, String key) {
        /** The kind and its count, as the fold of "who they are" lists it. */
        String words() { return label + " (" + Money.people(people) + " people)"; }
    }

    Verdict verdict() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        FamilyModel families = ui.game.getFamilies();
        int kinds = 0, shortKinds = 0;
        for (AdultStage stage : AdultStage.values()) for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
                HouseholdAccounts.Statement s = hh.statementFor(families, shape, PayTier.values()[t], stage);
                if (s.households() < .5) continue;
                kinds++;
                if (s.left() < 0) shortKinds++;
            }
        }
        List<Kind> savings = new ArrayList<>(), hungry = new ArrayList<>();
        for (Household own : belowTheRule(bal, families)) {
            if (rowLeft(own) >= 0) continue;
            Kind who = new Kind(own.label(), own.people(), own.households(), "OUT:" + own.key());
            if (hungry(own)) hungry.add(who);
            else savings.add(who);
        }
        // ONE sentence, money and food together (UX9): a kind's month is counted after the shopping it did, which in a city whose
        // shops hand over a fraction of a basket is a fraction of one, so "all cover their month" stood over 85.9% eating less.
        String words = kinds == 0 ? "No working household yet"
                : shortKinds == 0 ? String.format("All %d kinds of working household have money left after shopping", kinds)
                : String.format("%d of %d kinds of working household end the month in the red", shortKinds, kinds);
        List<String> beyond = new ArrayList<>();
        if (!hungry.isEmpty()) beyond.add(hungry.size() == 1 ? "1 other kind goes hungry" : hungry.size() + " other kinds go hungry");
        if (!savings.isEmpty()) {
            beyond.add(!hungry.isEmpty() ? (savings.size() == 1 ? "1 lives on savings" : savings.size() + " live on savings")
                    : savings.size() == 1 ? "1 other kind lives on savings" : savings.size() + " other kinds live on savings");
        }
        if (!beyond.isEmpty()) words += "; " + String.join(", ", beyond);
        words += " · " + Pieces.hunger(ui.game).figure();
        String whole = String.format("Rent is %s a home whoever lives in it and the basket is %s a head, so what "
                + "separates one kind of household from another is earners against mouths.\n\n"
                + "What a kind has left is counted after the shopping it did, not after a full basket: when the shops hand over "
                + "less than a basket a head, the shopping is smaller, so a kind can keep money and its people still eat less. "
                + "The other kinds are the retired and everybody outside the families: for them the month is measured against a full "
                + "basket, and the page lists each by name.\n\n%s",
                tightMoney(toDollars(hh.rentPerHousehold())),
                tightMoney(toDollars(hh.shoppingPerHead())), PAID_IN_ORDER);
        String tone = shortKinds > 0 || !hungry.isEmpty() ? Palette.BAD
                : !savings.isEmpty() ? Palette.WARN : Palette.GOOD;
        String word = shortKinds > 0 ? "short" : !hungry.isEmpty() ? "hungry"
                : !savings.isEmpty() ? "on savings" : "covered";
        return new Verdict(tone, word, words, whole, kinds, shortKinds, savings, hungry);
    }

    /**
     * Going hungry, for a row below the rule: the baskets it asked for at the
     * price were fewer than it needs - the money half of the hunger, as
     * getHungryAtFullShelves() counts it, but for the meals eaten out, which
     * that figure adds and this does not. Since 0.7.45 in baskets (the UI
     * spec's B5, D11): eating is baskets since 0.7.43, and the money plan it
     * read no longer reaches the grocer. (Household.isGoingShort() is a plan
     * short of what the household WANTED, which for a pensioner with savings
     * is a television, not a meal.)
     */
    static boolean hungry(Household own) {
        return own.households() >= .5 && own.groceriesNeed() > 0
                && own.groceriesAsked() < own.groceriesNeed() * (1 - 1e-9);
    }

    /** What a month leaves one of a row below the rule, against a basket (0.7.27; against what it wanted before). */
    static double leftAgainstBasket(Household own) {
        return own.afterFixed() - own.subsistence();
    }

    /**
     * What the grid's one wide cell says a month leaves one of a row below
     * the rule, in thousands: the retired through their statement, as their
     * pension and their rent make one, and everybody else against a basket.
     * Short of it and still able to buy a basket is LIVING ON SAVINGS - what
     * they had put by, what they sold or what they borrowed paid for it.
     */
    double rowLeft(Household own) {
        if (own instanceof RetiredHousehold r) {
            return ui.game.getHouseholds().cellStatement(ui.game.getFamilies(), own.shape(), r.formerTier()).left();
        }
        return leftAgainstBasket(own);
    }

    /** The rows below the rule, in the grid's order: the retired, then everybody outside the families. */
    List<Household> belowTheRule(HouseholdBalance bal, FamilyModel families) {
        List<Household> out = new ArrayList<>();
        if (bal == null) return out;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            // Each former tier its own row (HS1): a professional's pension years are not a labourer's.
            for (Household cell : bal.cells(shape)) if (cell.households() >= .5) out.add(cell);
        }
        for (UnemployedHousehold.Status st : UnemployedHousehold.Status.values()) {
            Household h = bal.unemployed(st);
            if (h != null && h.households() >= .5) out.add(h);
        }
        if (bal.students() != null && bal.students().households() >= .5) out.add(bal.students());
        for (AgeBand b : AgeBand.values()) {
            Household o = bal.orphans(b);
            if (o != null && o.households() >= .5) out.add(o);
        }
        if (bal.prisoners() != null && bal.prisoners().households() >= .5) out.add(bal.prisoners());
        if (bal.owners().households() >= .5) out.add(bal.owners());
        return out;
    }

    /** A family's stage key (the young append ":YOUNG"), or "OUT:" and the ledger's key for the rest. */
    static String gridKey(Household c) {
        if (c instanceof WorkingHousehold working && c.tier() != null)
            return c.tier().ordinal() + ":" + c.shape().name() + working.stage().keySuffix();
        return "OUT:" + c.key();
    }

    /**
     * The city's month, as the waterfall's steps, in dollars: the wages, what
     * comes off them and what is added, take-home, what it is spent on - the
     * bank's account fees a step of their own (0.7.27; the statement left
     * them out, and its lines left $667,264 more than "Saved" in the
     * 2,400-month city: exactly the fees) - and what is left.
     */
    List<Pieces.Step> cityMonth() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        TaxPolicy policy = ui.game.getEconomyManager().getTaxPolicy();
        List<Pieces.Step> s = new ArrayList<>();
        s.add(Pieces.Step.total("Wages", toDollars(hh.getWages()), Palette.PEOPLE).tip("Wages earned"));
        s.add(Pieces.Step.of("Wage tax", -toDollars(hh.getWageTax()), Palette.MONEY)
                .tip(String.format("Wage tax at %.0f%%", hh.getEffectiveTaxRate() * 100)));
        s.add(Pieces.Step.of("Contributions", -toDollars(hh.getContributions()), Palette.MONEY)
                .tip(String.format("Pension contributions at %.1f%%", policy.getContributionRate() * 100)));
        s.add(Pieces.Step.of("EI premiums", -toDollars(hh.getEiPremiums()), Palette.MONEY)
                .tip(String.format("EI premiums at %.2f%%", policy.getEiPremiumRate() * 100)));
        s.add(Pieces.Step.of("Health premium", -toDollars(hh.getHealthPremiums()), Palette.MONEY)
                .tip(String.format("Health premium at %.2f%%", policy.getHealthPremiumRate() * 100)));
        s.add(Pieces.Step.of("Pensions", toDollars(hh.getPensions()), Palette.MONEY_LIGHT).tip("Pensions received"));
        s.add(Pieces.Step.of("EI", toDollars(hh.getEiBenefits()), Palette.MONEY_LIGHT).tip("EI received"));
        s.add(Pieces.Step.of("Grants", toDollars(hh.getStudentGrants()), Palette.MONEY_LIGHT)
                .tip("Student grants received"));
        s.add(Pieces.Step.total("Take-home", toDollars(hh.getDisposableIncome()), Palette.PEOPLE));
        s.add(Pieces.Step.of("Rent", -toDollars(hh.getRent()), Palette.BUILDING).tip("Rent to landlords"));
        s.add(Pieces.Step.of("Healthcare", -toDollars(hh.getHealthcare()), Palette.BUSINESS).tip("Healthcare fees"));
        s.add(Pieces.Step.of("School fees", -toDollars(hh.getTuition()), Palette.BUSINESS));
        s.add(Pieces.Step.of("Fares", -toDollars(hh.getFares()), Palette.BUSINESS).tip("Transit fares"));
        // ...and the drivers' fuel (0.7.49): in getSpending() since it was paid, so the waterfall foots with it.
        s.add(Pieces.Step.of("Fuel", -toDollars(hh.getFuel()), Palette.BUSINESS).tip("Fuel for the drive to work: the city's refineries' first, the world's for the rest"));
        s.add(Pieces.Step.of("Interest", -toDollars(hh.getInterest()), Palette.BUSINESS).tip("Interest on debt"));
        s.add(Pieces.Step.of("Bank fees", -toDollars(hh.getAccountFees()), Palette.BUSINESS)
                .tip("The bank's account fees"));
        s.add(Pieces.Step.of("Shops", -toDollars(hh.getShopping()), Palette.PEOPLE_LIGHT).tip("Spent in the shops"));
        // ...and the food vouchers, paid into the households' savings at the till (0.7.45; the UI spec's B3):
        // getNetSaving() adds them, and without the step the waterfall did not foot once the dial was on.
        if (hh.getFoodAssistance() != 0) {
            s.add(Pieces.Step.of("Food vouchers", toDollars(hh.getFoodAssistance()), Palette.MONEY_LIGHT)
                    .tip("Food assistance, paid toward the baskets at the till"));
        }
        double saved = hh.getNetSaving();
        s.add(Pieces.Step.total(hh.isLivingBeyondIncome() ? "Short by" : "Saved", toDollars(saved),
                saved < 0 ? Palette.BAD : Palette.GOOD));
        return s;
    }

    /** Money on the waterfall, signed and compact: "−$36.8M". */
    static String signedMoney(double dollars) {
        String t = tightMoney(Math.abs(dollars));
        return Math.abs(dollars) < .5 ? t : (dollars < 0 ? "−" : "+") + t;
    }

    /* =====================================================================
       HOUSEHOLD MONEY, DRAWN
       ===================================================================== */

    /** The narrowest page that sets the open cell's books beside the grid; under it they stack. */
    static final double BESIDE = 1200;

    /** The books' pane as last drawn, for the scroll to hold the panel at the top of the view. */
    private Books books;

    /** HC2's survey filters persist with this page, independently of the open household. */
    final HouseholdDebtPanel debtPanel = new HouseholdDebtPanel();

    /** Whether the scroll listener is on the menu's scroller yet: once, for the window's life. */
    private boolean booksHooked = false;

    /**
     * The residents' own books - the last participant in this economy that did
     * not have any.
     *
     * REBUILT 2026-09-07 (Jerus: "that part is basically unreadable"), and as
     * a page in Build's style since 0.7.27: the head and its chips, four
     * vitals, the verdict, the grid with the open cell's books, the city's
     * month as a waterfall, and what the households have put by.
     */
    void showHouseholdMenu() {
        // Kept (KP7): the page is drawn over last time's nodes on a redraw, each card and section in a scope of its own;
        // arriving from People (or the rail) draws it afresh.
        ui.keepMenu("showHouseholdMenu", () -> showHouseholdMenu(), moneyPool, this::drawHousehold);
        reveal();
    }

    /**
     * The Household money page itself, put in the window through setPage(): what keepMenu runs as a kept draw from
     * the moneyPool, and what KeptBench runs kept and built new for KeptCheck. The scroll to a cell just opened
     * (reveal()) is the show method's, after the draw: it waits for the page to be laid out.
     */
    void drawHousehold() {
        // UX9: the two forms each in a scope of their own, from the same view of the model (PanelPieces).
        if (narrow()) Kept.scope("panel", this::drawPanelHousehold);
        else Kept.scope("wide", this::drawWideHousehold);
    }

    /** The key of the most numerous kind of working household (or, with no family, of the most numerous row below the rule); empty for none. */
    String commonCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        String best = "";
        double most = .5;
        for (AdultStage stage : AdultStage.values()) for (FamilyStructure shape : FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
                double homes = hh.statementFor(families, shape, PayTier.values()[t], stage).households();
                if (homes > most) {
                    most = homes;
                    best = t + ":" + shape.name() + stage.keySuffix();
                }
            }
        }
        if (best.isEmpty()) for (Household own : belowTheRule(bal, families)) {
            if (own.households() > most) {
                most = own.households();
                best = "OUT:" + own.key();
            }
        }
        return best;
    }

    /** What stands over the books of the household shown with no cell open: said so, with where to go for another. */
    static final String COMMON_HOUSEHOLD = "The most common household; click a cell for another";

    /** The key whose books this draw shows: the cell open, or with none open the most common household's (never kept in openCell). */
    private String shownCell = "";

    /** The key a tier's books open under, with the tier's row after it ("tier:0"): a column head's click, where a cell's key is "row:SHAPE" (UX20). */
    static final String TIER_KEY = "tier:";

    /** The two halves of an open household's books, as the switch names them (UX20, mockup 13). */
    static final String FLOW_HALF = "The month", STATEMENT_HALF = "Every number";

    /**
     * Which half of the books shows: false the month as a flow, which opens first, true its statement. Kept across a month and from one
     * cell to the next, as yearView is the month's and the year's: a field of the screen, so the clock's redraw draws what was chosen.
     */
    boolean statementView = false;

    /** Where the books' flow is looked at from: the clock's redraw never moves it, and a household another opened starts at fit (Camera.on). */
    final SankeyPane.Camera booksCamera = new SankeyPane.Camera();

    /** The room the books' two-way switch takes before its chips wrap (the flow's and the statement's, and the gap between): the rest of the line is its caption's. */
    private static final double BOOKS_SWITCH = 200;

    /** The dock's page key for a household's books docked beside the panel (HHS1): the cards PageDock holds are drawn and kept under it. */
    static final String BOOKS_DOCK = "household books";

    /** The accessible text of the docked books' x (HHS1), which closes them. */
    static final String CLOSE_BOOKS = "Close the books";

    /** The basket's rows as the docked books name them (HHS1): the full basket, what they wanted to spend, what they planned to spend, and the shops' figure. */
    static final String FULL_BASKET = "Full basket", WANTED = "Wanted to spend", PLANNED = "Planned to spend",
            AT_THE_SHOPS = "At the shops, by head";

    /** The docked books' name of the sale's baskets (groceriesGot() of groceriesNeed(), REV-HHS1 4) and of the shares' basis at the head of their column (REV-HHS1 5). */
    static final String BASKETS_GOT = "Baskets got", OF_TAKE_HOME = "Of take-home";

    /**
     * The planned line's name where the plan was capped below the want with no bill unpaid (HouseholdBooks.planCapped(): Household.plan()
     * stopped it at what they could pay for). REV-HHS1 delta 3's 2: it was a sentence across the card, two lines an ordinary family's books
     * had no room for, and Jerus's rule (WRD1) is no long text where a label will do.
     */
    static final String CAPPED_PLAN = "Planned, capped";

    /** What the books say under the shops' figure (HHS1): that it is a head's share of everyone's spending there. One that fits its column (REV-HHS1 delta 3's 2). */
    static final String PLAN_AND_SHOPS = "Shopping uses the city's spending per head from the previous sale. Food help and baskets are from the latest sale. Savings movements are separate.";

    /** Household.debt()'s one name, on the tile and in the column (REV-HHS1-c 3); Wide's long label is "Owed on their cards". */
    static final String OWED_ON_CARDS = "Owed on cards";

    /**
     * The four figures over the docked books of a household (HHS1), the captions: take-home, what is left of it, savings, and what is owed
     * on the cards (Household.debt(), the revolving credit alone: REV-HHS1-c 3, "Owed to lenders" claimed the student loan the treasury lent
     * as well, and the column called the same figure "Cards and loans").
     */
    static final String[] DOCK_TILES = {"They take home", "Left over this month", "Savings", OWED_ON_CARDS};

    /** The share of a cell's households carrying a card balance, as its line is named (REV-HHS1-c 3: "Card balance 51.16%" read as a balance). */
    static final String HOLD_A_CARD = "Hold a card balance";

    /** What one of them is worth with every debt off, the student loan's too (HouseholdBooks.worth(), REV-HHS1-c 1a), as its line is named. */
    static final String WORTH = "Worth, all debts off";

    /** The head of the docked books' block of money abroad, the city's paper and the businesses' bonds, under the shortest column (REV-HHS1-c 2). */
    static final String PAPER_HEAD = "BONDS AND MONEY ABROAD";

    /** The widest the docked books are drawn (HHS1): the picture's width at 1536, since wider would only spread the same lines. */
    static final double BOOKS_MOST = 760;

    /** The height of the flow's drawing in the docked books (HHS1): chosen so a family's card, with its three columns under it, is in one frame at 1536 x 958. */
    static final double DOCK_FLOW_TALL = 205;

    /**
     * The least the flow's drawing gives way to keep the card in one frame (REV-HHS1-c 4: at 1536 x 864 the card stood 28 px over its room
     * on the flow alone). Where even this would not do, the flow keeps DOCK_FLOW_TALL and the card scrolls.
     */
    static final double DOCK_FLOW_LEAST = 110;

    /** The docked card's padding and the gap between its blocks and between its three columns (HHS1). */
    private static final double DOCK_PAD = 14, DOCK_GAP = 4, DOCK_COLUMN_GAP = 12;
    /** The pixels a docked row keeps free before its figure goes under its name (REV-HHS1 7): the measure is a canvas's, and a row's three nodes each snap to whole pixels, which drew up to 5 px wider at a 113 px column. */
    static final double DOCK_ROW_SLACK = 8;

    /** The type of the docked books' rows (HHS1): a label's size, the floor outside the flow. */
    private static final int DOCK_ROW = Palette.SIZE_LABEL;

    /**
     * One line of the money blocks as the model has it, written once and drawn twice (HHS1): by the old blocks, call for call, and by the
     * docked books with the brief name. `dollars` is the figure's money, NaN where the figure is a share or a rate.
     */
    record BookRow(Kind kind, String label, String brief, String figure, String tone, double dollars) {
        /** What a row is: a block's head, a line, the total a block adds up to, or a note under the lines. */
        enum Kind { HEAD, LINE, TOTAL, NOTE }
    }

    /** The doors of the books' flow, as HouseholdFlow names them: the tax's and the rent's. */
    private static final String TAX_DOOR = HouseholdFlow.TAX_DOOR, HOMES_DOOR = HouseholdFlow.HOMES_DOOR;

    /** The page in Wide: the head with its chips and the money head, the matrix beside the books of a household, then the lower half. */
    private void drawWideHousehold() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        FamilyModel families = ui.game.getFamilies();
        closeGone(hh, bal, families);
        // Wide docks nothing (HHS1): its books stand beside the matrix, in the page.
        if (ui.frame != null) ui.frame.dock.hide();
        // With no cell open the books are the most common household's, said so: the half of the page they stand in is not left empty.
        boolean byDefault = openCell.isEmpty();
        shownCell = byDefault ? commonCell(hh, bal, families) : openCell;

        VBox page = widePage();
        page.getChildren().add(Kept.scope("head", () -> pageHead("People", Palette.PEOPLE, this::showPopulationInfoMenu,
                "Household money", IN_DOLLARS, pageChips(false))));
        page.getChildren().add(Kept.scope("head card", this::moneyHead));

        // The matrix is a scope, and the open cell's books a scope keyed by the cell: another cell opened is drawn from
        // nodes of its own, not over the last one's (the quiet books are the key "").
        VBox grid = Kept.scope("grid", () -> householdMatrix(hh, bal, families));
        VBox[] opened = new VBox[1];
        javafx.scene.Node panel = Kept.scope("books:" + shownCell + (byDefault ? ":common" : ""), () -> {
            opened[0] = statementOf(shownCell, hh, bal, families);
            if (opened[0] == null) return quietBooks();
            if (!byDefault) return opened[0];
            Label note = Kept.label(COMMON_HOUSEHOLD);
            note.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-padding: 0 0 4 2;");
            return Kept.column(0, note, opened[0]);
        });
        books = Kept.of(Books.class, Books::new);
        books.set(grid, panel);
        page.getChildren().add(books);
        hookBooks();
        if (revealOpened) {
            revealTop = grid;
            revealBottom = opened[0];
            revealOpened = false;
        }

        Consumption.YearPoint basket = ui.game.basketYear();
        if (basket != null) {
            page.getChildren().add(Kept.scope("year basket", () -> sentence(yearBasket(basket), Palette.TEXT_MUTED)));
        }
        page.getChildren().addAll(
                Kept.scope("short head", () -> sectionHead("WHO GOES SHORT, AND WHY",
                        hint("the two hungers, and every kind of household's baskets"))),
                Pieces.whoGoesWithout(ui.game,
                        () -> ui.sectorScreen.openSectorBooks(ui.game.getSectors().retail(), "Operations")),
                Kept.scope("short rows", this::goesShortRows),
                Kept.scope("month head", () -> sectionHead("THE CITY'S MONTH",
                        hint("every household together, from the wages to what was saved"))),
                Kept.scope("month", () -> cityMonthCard(hh)),
                Kept.scope("put by head", () -> sectionHead("WHAT THEY HAVE PUT BY", hint("every household together"))),
                Kept.scope("put by", () -> putByCards(bal)));
        page.getChildren().addAll(Kept.scope("put by chips", () -> putByChips(bal, families, false)));
        page.getChildren().addAll(
                Kept.scope("debt head", () -> sectionHead("HOUSEHOLD DEBT", hint("who carries a balance, and who struggles to pay"))),
                Kept.scope("debt", this::debtCard));

        // THEIR HOMES (HO5): the model's one reading of who owns and the market, taken once for the draw.
        HousingView.Homes housing = HousingView.homes(ui.game);
        page.getChildren().addAll(
                Kept.scope("homes head", () -> sectionHead("THEIR HOMES", hint("who owns, what a home costs, and the owners moving on"))),
                Kept.scope("homes", () -> homeCards(housing)),
                Kept.scope("homes stages", () -> homeStagesCard(housing)),
                Kept.scope("homes book", () -> sentence(ownersBook(housing), Palette.TEXT_MUTED)),
                Kept.scope("homes moving", () -> sentence(movingOn(housing), Palette.TEXT_MUTED)));

        ui.setPage(page);
    }

    /** HC2: the current month or latest annual survey, by tier, stage and counting unit. */
    VBox debtCard() {
        VBox c = card(6);
        c.getChildren().add(debtPanel.draw(ui.game, this::showHouseholdMenu, false, false));
        VBox table = detailsOpen.contains("debt")
                ? Kept.scope("debt table", () -> debtPanel.table(debtPanel.snapshot(ui.game))) : null;
        c.getChildren().add(details("debt", "by debt kind, with income and payment burdens", table));
        return c;
    }

    /** How wide the verdict's sentence runs in Wide before it wraps. */
    private static final double VERDICT_WIDE = 900;

    /** The indexes in moneyCells() of the four the head keeps and the hero it leads with (mockup 11's head has these, and not the income per resident). */
    private static final int KEEP_AT = 0, RENT_AT = 1, SHORT_AT = 2, WITHOUT_AT = 4;

    /** What the retired companion's tooltip says: the pension is the model's (HouseholdAccounts.getPensionPerSenior()), the retired's cells are under the matrix. */
    private static final String RETIRED_PAY = "What the pension pays one retired person in a month. Every retired household is a cell of the matrix, by the tier it retired from.";

    /**
     * The page's head (UX20, mockup 11): the share going short as the hero with its note, the verdict's one sentence under it, and beside
     * the hero four companions - the kinds in the red, the retired's pension, what they keep, what rent takes - each the model's own
     * figure (moneyCells(); HouseholdAccounts.getPensionPerSenior()). The form of People's head (headCard()), in both forms of the page.
     */
    VBox moneyHead() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        Cell[] cells = moneyCells();
        Cell hero = cells[SHORT_AT];
        double pension = toDollars(hh.getPensionPerSenior());
        List<Cell> beside = List.of(cells[WITHOUT_AT],
                new Cell("THE RETIRED", tightMoney(pension), "a pension a head", pension > 0 ? Palette.TEXT_HEAD : Palette.BAD, RETIRED_PAY),
                cells[KEEP_AT], cells[RENT_AT]);

        Label caption = Kept.label(hero.label());
        caption.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        caption.setMinWidth(Region.USE_PREF_SIZE);
        Label share = figure(hero.value(), 28, hero.tone());
        Label move = words(hero.note(), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        VBox big = Kept.column(0, caption, share);
        Runnable door = moneyDoor(hero);
        big.setStyle(door != null ? "-fx-cursor: hand;" : "-fx-cursor: default;");
        if (door != null) Kept.give(big.onMouseClickedProperty(), e -> door.run());
        if (hero.where() != null) Kept.tip(big, hero.where(), 250);
        HBox line = Kept.row(10, big, move);
        line.setAlignment(Pos.BOTTOM_LEFT);
        VBox left = Kept.column(0, line);
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);

        int across = narrow() ? 2 : 4;
        javafx.scene.layout.GridPane companions = equalColumns(across, 14);
        companions.setMinWidth(Region.USE_PREF_SIZE);
        companions.setPrefWidth(narrow() ? 230 : 560);
        companions.setMaxWidth(narrow() ? 230 : 560);
        for (int i = 0; i < beside.size(); i++) {
            Cell c = beside.get(i);
            companions.add(Kept.scope(c.label(), () -> moneyCompanion(c)), i % across, i / across);
        }
        HBox top = Kept.row(16, left, companions);
        top.setAlignment(Pos.TOP_LEFT);

        Verdict v = verdict();
        HBox said = Kept.scope("said", () -> {
            HBox sentence = infoLine(v.words(), v.whole(), false, Palette.SIZE_BODY, Palette.TEXT_BODY, narrow() ? PanelPieces.WIDE - 44 : VERDICT_WIDE);
            sentence.setAlignment(Pos.TOP_LEFT);
            return sentence;
        });
        VBox c = card(8);
        c.getChildren().addAll(top, said);
        return c;
    }

    /** One of the head's companions: its small caps name, its figure in its own tone and its note; the cell's words in its tooltip. */
    private VBox moneyCompanion(Cell c) {
        Label name = Kept.label(c.label());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMinHeight(Region.USE_PREF_SIZE);
        VBox box = Kept.column(1, name, figure(c.value(), Palette.SIZE_SECTION, c.tone()));
        if (!c.note().isEmpty()) box.getChildren().add(Kept.scope("note", () -> PanelPieces.note(c.note(), Palette.TEXT_MUTED)));
        if (c.where() != null) Kept.tip(box, c.where(), 250);
        box.setMinWidth(0);
        return box;
    }

    /* ---------------------------------------------------------------------
       THE PANEL'S FORM OF THE PAGE (UX9, 2026-12-01)

       Beside the map the page is the two tabs over a body that scrolls: the
       head, the open household's books, then the matrix itself (UX20,
       householdMatrix(): the same one as Wide's, its name column and its
       figures shortened to fit six tiers at 560 px) - and the lower half as
       it stands.
       --------------------------------------------------------------------- */

    /**
     * The page in the panel (UX20): the head, one line saying where the open household's books stand (docked beside the panel, HHS1), the matrix as the body -
     * the families in their two bands, the retired, those outside the families - the year's basket, and the lower half stacked as it was
     * (each card behind Open wide where it will not fit).
     */
    private void drawPanelHousehold() {
        HouseholdAccounts hh = ui.game.getHouseholds();
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        FamilyModel families = ui.game.getFamilies();
        closeGone(hh, bal, families);
        shownCell = openCell;

        VBox column = PanelPieces.column();
        column.getChildren().add(Kept.scope("grid", () -> householdMatrix(hh, bal, families)));

        // The open household's books stand docked beside the panel (HHS1), so the list stays where it was scrolled; the column keeps one line,
        // open or not, that says where they stand, so the list never shifts.
        column.getChildren().add(Kept.scope("quiet books", () -> PanelPieces.note(
                "Click a household to open its books beside this list. Click it again or the × to close them.", Palette.TEXT_MUTED)));

        column.getChildren().add(Kept.scope("head card", this::moneyHead));
        Consumption.YearPoint basket = ui.game.basketYear();
        if (basket != null) column.getChildren().add(Kept.scope("year basket", () -> PanelPieces.sentence(yearBasket(basket), Palette.TEXT_MUTED)));

        // The lower half (UX9, slice C2b): who goes short and why, the city's month, what they have put by, and the debt - each as rows or figures;
        // what is a chart or a table of many columns is a line and Open wide.
        column.getChildren().add(Kept.scope("short head", () -> PanelPieces.heading("WHO GOES SHORT, AND WHY", null, "the two hungers, and every kind of household's baskets")));
        column.getChildren().add(Pieces.whoGoesWithout(ui.game, () -> ui.sectorScreen.openSectorBooks(ui.game.getSectors().retail(), "Operations")));
        column.getChildren().add(Kept.scope("short rows", () -> panelShortRows(shortRows())));
        column.getChildren().add(Kept.scope("month head", () -> PanelPieces.heading("THE CITY'S MONTH", null, "every household together, from the wages to what was saved")));
        column.getChildren().addAll(Kept.scope("month", () -> panelMonth(hh)));
        column.getChildren().add(Kept.scope("put by head", () -> PanelPieces.heading("WHAT THEY HAVE PUT BY", null, "every household together")));
        column.getChildren().add(Kept.scope("put by", () -> putByFigures(bal)));
        column.getChildren().addAll(Kept.scope("put by chips", () -> putByChips(bal, families, true)));
        column.getChildren().add(Kept.scope("debt head", () -> PanelPieces.heading("HOUSEHOLD DEBT", null, "who carries a balance, and who struggles to pay")));
        column.getChildren().add(Kept.scope("debt", this::panelDebt));
        column.getChildren().add(Kept.scope("debt table", () -> PanelPieces.openWide(ui, DEBT_WIDE, null)));
        // THEIR HOMES (HO5): the model's one reading of who owns and the market, taken once for the draw.
        HousingView.Homes housing = HousingView.homes(ui.game);
        column.getChildren().add(Kept.scope("homes head", () -> PanelPieces.heading("THEIR HOMES", null, "who owns, what a home costs, and the owners moving on")));
        column.getChildren().add(Kept.scope("homes", () -> homeFigureRow(housing)));
        column.getChildren().add(Kept.scope("homes stages", () -> homeStageRows(housing)));
        column.getChildren().add(Kept.scope("homes book", () -> PanelPieces.sentence(ownersBook(housing), Palette.TEXT_MUTED)));
        column.getChildren().add(Kept.scope("homes moving", () -> PanelPieces.sentence(movingOn(housing), Palette.TEXT_MUTED)));

        javafx.scene.layout.FlowPane tabs = Kept.scope("pages", () -> PanelPieces.tabs(PANEL_PAGES, PANEL_PAGES[1], name -> {
            if (name.equals(PANEL_PAGES[0])) showPopulationInfoMenu();
        }));
        javafx.scene.control.ScrollPane scroller = PanelPieces.body(ui, column);
        panelBody = scroller;
        // Nothing to bring into view: the books are not in the list's column, which stays put.
        revealTop = null;
        revealBottom = null;
        revealOpened = false;
        if (ui.frame != null) {
            if (!openCell.isEmpty()) {
                dockOpen(hh, bal, families);
            } else {
                placedFor = "";
                ui.frame.dock.hide();
            }
        }
        ui.setPage(PanelPieces.page(PanelPieces.head(tabs), scroller));
    }

    /** The flow's drawing height in the docked books now: DOCK_FLOW_TALL, or less where the room is short of the card (dockOpen()). */
    private double booksFlowTall = DOCK_FLOW_TALL;

    /**
     * Docks the open household's books at the width the stage gives them, and asks the dock to call again when the stage changes size
     * (REV-HHS1-c 4: the width was the stage's at a draw alone, so a window resized while paused kept the old one until the month drew).
     * Then, on the flow, the flow's drawing as tall as keeps the card in the dock's room, between DOCK_FLOW_LEAST and DOCK_FLOW_TALL (the
     * card measured as the dock lays it, its CSS applied): where it is not that height, drawn once more at it. A card no flow height brings
     * into the room keeps DOCK_FLOW_TALL and scrolls.
     */
    private void dockOpen(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        final String key = openCell;
        final double width = Math.max(PageDock.WIDTH, Math.min(BOOKS_MOST, ui.frame.dock.across()));
        PageDock dock = ui.frame.dock;
        Runnable show = () -> dock.show(BOOKS_DOCK, List.of(() -> Kept.scope("books:" + key, () -> dockBooks(key, hh, bal, families, width))),
                width, this::redock);
        show.run();
        if (statementView || key.startsWith("OUT:") || dock.room() <= 0 || dock.box.getScene() == null) return;
        dock.box.applyCss();
        double tall = booksFlowTall + dock.room() - dock.box.prefHeight(width);
        tall = tall >= DOCK_FLOW_TALL ? DOCK_FLOW_TALL : tall < DOCK_FLOW_LEAST ? DOCK_FLOW_TALL : Math.floor(tall);
        if (tall != booksFlowTall) {
            booksFlowTall = tall;
            show.run();
        }
    }

    /** The open books docked again at the stage's new size (PageDock's resized): their width and their flow's height follow it, the month unchanged. */
    private void redock() {
        if (openCell.isEmpty() || ui.frame == null || ui.game == null) return;
        dockOpen(ui.game.getHouseholds(), ui.game.getHouseholdBalance(), ui.game.getFamilies());
    }

    /** What stands for the two things of the lower half that keep their wide form in the panel: each one line and Open wide. */
    static final String MONTH_WIDE = "The month as a chart, from the wages to what was saved";
    static final String DEBT_WIDE = "Debt by kind, with the income and payment burdens, is a table of eight columns";

    /** The room a kind's name keeps in a row of the panel's one-line form, so it wraps at words and is never crushed by the figures beside it. */
    private static final double SHORT_NAME = 110;

    /**
     * WHO GOES SHORT's rows in the panel: each kind of household's name and its voucher on one line, a bar of the baskets it got under it
     * with the words for them at its end; every row, as Wide has them. When every kind got the same share the bars would all be one
     * length: the rows are one line each, and say so.
     */
    VBox panelShortRows(List<ShortRow> rows) {
        VBox c = card(2);
        if (rows.isEmpty()) {
            c.getChildren().add(Kept.scope("nobody", () -> PanelPieces.note("Nobody needed a basket at the last sale.", Palette.TEXT_MUTED)));
            return c;
        }
        boolean same = true;
        double most = 1;
        for (ShortRow r : rows) {
            same &= r.gotWords().equals(rows.get(0).gotWords());
            most = Math.max(most, r.got());
        }
        if (same && rows.size() > 1) {
            c.getChildren().add(Kept.scope("same", () -> PanelPieces.note("Every kind got the same share, so each is a line.", Palette.TEXT_MUTED)));
        }
        final double scale = most;
        final boolean oneLine = same;
        // The two shapes a scope each: a kept row would carry the other's alignment over the month the shares part (KeptCheck 84).
        for (ShortRow r : rows) c.getChildren().add(Kept.scope((oneLine ? "line:" : "bar:") + r.row(), () -> oneLine ? shortLine(r) : shortBar(r, scale)));
        return c;
    }

    /** One kind's row with its bar: name and voucher over the bar and the baskets it got. */
    private VBox shortBar(ShortRow r, double scale) {
        HBox top = Kept.row(10, shortName(r), shortChip(r));
        Pieces.RankBar bar = Kept.of(Pieces.RankBar.class, Pieces.RankBar::new);
        bar.set(r.got(), scale, 0, Palette.PEOPLE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Kept.tip(bar, r.name() + ": " + r.gotWords() + (r.gotWords().startsWith("got") ? " needed" : ""), 200);
        HBox low = Kept.row(10, bar, shortGot(r));
        low.setAlignment(Pos.CENTER_LEFT);
        return shortRow(top, low);
    }

    /** One kind's row on a line: the name, the baskets it got, and its voucher. */
    private VBox shortLine(ShortRow r) {
        HBox line = Kept.row(10, shortName(r), shortGot(r), shortChip(r));
        line.setAlignment(Pos.CENTER_LEFT);
        return shortRow(line);
    }

    private Label shortName(ShortRow r) {
        Label name = words(r.name(), Palette.SIZE_BODY, Palette.TEXT_BODY);
        name.setMinWidth(SHORT_NAME);
        name.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        return name;
    }

    private Label shortGot(ShortRow r) {
        Label got = figure(r.gotWords(), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        got.setAlignment(Pos.CENTER_RIGHT);
        return got;
    }

    private Label shortChip(ShortRow r) {
        Label chip = Kept.label(r.chip());
        chip.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        chip.setMinWidth(Region.USE_PREF_SIZE);
        chip.setAlignment(Pos.CENTER_RIGHT);
        return chip;
    }

    private static VBox shortRow(javafx.scene.Node... lines) {
        VBox row = Kept.column(2, lines);
        row.setStyle("-fx-padding: 4 0 4 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
        return row;
    }

    /** HOUSEHOLD DEBT in the panel: the filters, the three figures and the month's line; its table by kind is Open wide. */
    private VBox panelDebt() {
        VBox c = card(6);
        c.getChildren().add(debtPanel.draw(ui.game, this::showHouseholdMenu, false, true));
        return c;
    }

    /** The open cell's books as dockBooks() draws them at `width`, inside the caller's draw (PanelBench's test of the dock's least width, REV-HHS1 7); null with none open. */
    javafx.scene.Node booksAt(double width) {
        if (openCell.isEmpty()) return null;
        return dockBooks(openCell, ui.game.getHouseholds(), ui.game.getHouseholdBalance(), ui.game.getFamilies(), width);
    }

    /**
     * The open household's books as one card docked beside the panel (HHS1; Jerus 2026-12-13: "a big sidebar such that all the info is in one
     * frame without having to scroll"), `width` wide, for a family, the retired, a kind outside the families, or a tier's head. A head with
     * the pictograms, the title, the who-line and the x; four figures in a row; the books' switch and the flow (or the statement, in two
     * columns, at the take-home); the gap note; and three columns of the basket, the position and the shares, each row with its brief name
     * and the rows of nothing named in one line at the column's foot. Every figure is the model's through the rows, none worked out here.
     * Null where the key has no households (closeGone() has put such a key away before the draw).
     */
    private javafx.scene.Node dockBooks(String key, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, double width) {
        double inner = width - 2 * DOCK_PAD;
        Household own = null;
        HouseholdAccounts.Statement s = null;
        FamilyCell at = null;
        int tierRow = -1;
        PayTier tier = null;
        String title, who;
        boolean outside = key.startsWith("OUT:");
        if (outside) {
            if (bal == null) return null;
            for (Household c : bal.cells()) if (c.key().equals(key.substring(4))) { own = c; break; }
            if (own == null || own.households() < .5) return null;
            title = own.label();
            who = whoWords(bal, own);
            if (own instanceof RetiredHousehold r) {
                tier = r.formerTier();
                s = hh.cellStatement(families, r.shape(), tier);
            }
        } else if (key.startsWith(TIER_KEY)) {
            tierRow = tierRowOf(key);
            if (tierRow < 0 || hh.getRowHouseholds(tierRow) < .5) return null;
            tier = PayTier.values()[tierRow];
            title = hh.getRowLabel(tierRow);
            who = people(hh.getRowHouseholds(tierRow)) + " households, " + people(hh.getRowPeople(tierRow)) + " people";
        } else {
            at = FamilyCell.of(key);
            if (at == null || families == null) return null;
            tier = at.tier();
            s = hh.statementFor(families, at.shape(), tier, at.stage());
            own = bal.cell(at.shape(), tier, at.stage());
            if (own == null || s.households() < .5) return null;
            title = at.shape().getLabel();
            who = hh.getRowLabel(at.row()) + "  ·  " + at.stage().getLabel() + ", " + at.stage().getAges() + "  ·  " + whoWords(bal, own);
        }
        final Household ledger = own;
        final HouseholdAccounts.Statement st = s;
        final FamilyCell cell = at;
        final PayTier payTier = tier;
        final int row = tierRow;
        final String name = title, line = who;

        VBox card = Kept.column(DOCK_GAP);
        card.setMinWidth(width);
        card.setPrefWidth(width);
        card.setMaxWidth(width);
        card.setStyle("-fx-padding: 8 " + (int) DOCK_PAD + " 8 " + (int) DOCK_PAD + ";" + Palette.block(Palette.PANEL, Palette.ACCENT));
        // The month's figures are the books' (HouseholdBooks, REV-HHS1 delta 3's 1): the screen formats them. A family's months of cover are
        // the matrix's (monthsOfCover()); a kind outside the families has its own (HouseholdBooks.outside(), REV-HHS1-c 1b).
        final HouseholdBooks books = ledger == null ? null : cell != null
                ? HouseholdBooks.of(bal, st, ledger, payTier != null && !cell.shape().isRetired()
                        ? bal.monthsOfCover(families, hh, cell.shape(), payTier, cell.stage()) : Double.NaN)
                : HouseholdBooks.outside(bal, hh, families, ledger);
        // Where the ledger and the month derived from the tier's totals disagree, said so in the head under the who-line (REV-HHS1 delta 2's 3).
        final String gap = statementView && cell != null && ledger.households() >= .5 ? gapWords(books) : null;
        // The switch of the month's two halves stands in the head, on the title's line (REV-HHS1-c 2: a row of its own took 30 px of the frame).
        card.getChildren().add(Kept.scope("head", () -> dockHead(name, line,
                cell != null ? new String[] {Icons.ofShape(cell.shape()), Icons.ofTier(payTier)}
                        : payTier != null ? new String[] {Icons.ofTier(payTier)} : new String[0], !outside || st != null, gap, inner)));

        if (!statementView && st != null) {
            addMonth(card, key, hh, bal, families, ledger, payTier, st, inner, true);
            return card;
        }

        // The four figures, the model's: take-home, what is left of it, what they have put by and what they owe.
        if (ledger != null) {
            String[] captions = cell != null ? DOCK_TILES
                    : new String[] {"Money to spend", "Left for the shopping", DOCK_TILES[2], DOCK_TILES[3]};
            double spend = ledger.disposable();
            double left = cell != null ? st.left() : ledger.afterFixed();
            double[] figures = {spend, left, ledger.savings(), ledger.debt()};
            String[] tones = {cell != null || spend > 0 ? null : Palette.TEXT_SPENT, left < 0 ? Palette.BAD : cell != null ? Palette.GOOD : null,
                ledger.savings() > 0 ? Palette.GOOD : null, ledger.debt() > 0 ? Palette.WARN : null};
            card.getChildren().add(Kept.scope("tiles", () -> dockTiles(captions, figures, tones, inner)));
        }

        // The month: its flow, or its statement, one click away (a kind outside the families has the tiles and the columns alone).
        if (!outside) {
            if (statementView) {
                card.getChildren().add(Kept.scope("statement", () -> dockStatement(key, hh, families, cell, payTier, st, row, inner)));
            } else {
                Sankey flow = HouseholdFlow.month(HouseholdFlow.ofTier(hh, row));
                card.getChildren().add(Kept.scope("flow", () -> dockFlow(flow, key, payTier, inner)));
            }
        }


        // The ledger's own books, in three columns (a tier has no ledger of its own).
        if (ledger != null && ledger.households() >= .5) {
            List<BookRow> month = new ArrayList<>(), ratio;
            double shopping = Double.NaN;
            if (cell != null) {
                shopping = toDollars(st.shopping());
                ratio = ratioRows(books, "Rent takes", SHOPPING_TAKES);
            } else {
                // The month's bills are Household.bills(), the model's (REV-HHS1 2); what is left after the plan is no figure it keeps, so
                // the shares have no "They keep" here (NaN).
                double bills = toDollars(ledger.bills());
                month.add(lineRow("Rent, fees and interest", "Rent, fees, interest", costMoney(bills),
                        bills > .005 ? Palette.WARN : Palette.TEXT_SPENT, bills));
                ratio = ratioRows(books, "The bills take", PLAN_TAKES);
            }
            // The shares' basis named once, with its figure, at the head of their column (REV-HHS1 5): each share's "of take-home" is cut to
            // fit the column, and the take-home they are of is the statement's, which may not be the ledger's on the tile above.
            if (!ratio.isEmpty()) ratio.add(1, lineRow("Shares of take-home", OF_TAKE_HOME, tightMoney(toDollars(books.takeHome())), null));
            month.addAll(basketRows(ledger, shopping));
            List<BookRow> position = positionRows(bal, ledger, books, true), student = studentRows(ledger), paper = paperRows(bal, ledger);
            card.getChildren().add(Kept.parkedScope("columns", () -> dockColumns(key, month, position, ratio, List.of(
                    new DockBlock("loan", STUDENT_HEAD, Icons.EDUCATION, student), new DockBlock("paper", PAPER_HEAD, Icons.BOND, paper)), inner)));
        }
        return card;
    }

    /**
     * The docked books' head: the pictograms, the title over the who-line, and the × that closes them; with `halves`, the switch of the
     * month's flow and statement on the title's line before the × (REV-HHS1-c 2); and `gap`, where there is one, the note that the ledger
     * and the month disagree, under the who-line.
     */
    private HBox dockHead(String title, String who, String[] icons, boolean halves, String gap, double inner) {
        HBox marks = Kept.row(DOCK_GAP);
        for (String icon : icons) marks.getChildren().add(Pieces.icon(icon, Palette.ACCENT, 20));
        marks.setAlignment(Pos.CENTER_LEFT);
        Label name = Kept.label(title);
        name.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMinHeight(Region.USE_PREF_SIZE);
        Label sub = Kept.label(who);
        sub.setWrapText(true);
        sub.setMinHeight(Region.USE_PREF_SIZE);
        sub.setMinWidth(0);
        sub.setMaxWidth(inner - icons.length * 26 - 40);
        sub.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label close = Kept.label("×");
        close.setAccessibleText(CLOSE_BOOKS);
        close.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_LABEL) + " -fx-cursor: hand; -fx-padding: 0 4 0 8;");
        Kept.give(close.onMouseClickedProperty(), e -> {
            openCell = "";
            showHouseholdMenu();
        });
        Region room = Kept.region();
        HBox.setHgrow(room, Priority.ALWAYS);
        HBox top = halves ? Kept.row(DOCK_GAP, name, room, booksToggle(), close) : Kept.row(DOCK_GAP, name, room, close);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox words;
        if (gap != null) {
            Label says = Kept.label(gap);
            says.setWrapText(true);
            says.setMinHeight(Region.USE_PREF_SIZE);
            says.setMinWidth(0);
            says.setMaxWidth(inner - icons.length * 26 - 40);
            says.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.WARN));
            words = Kept.column(1, top, sub, says);
        } else {
            words = Kept.column(1, top, sub);
        }
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox head = icons.length == 0 ? Kept.row(DOCK_GAP, words) : Kept.row(DOCK_GAP, marks, words);
        head.setAlignment(Pos.TOP_LEFT);
        return head;
    }

    /** Four figures in a row of equal tiles: a caption over the figure, the figure in the model's dollars at the headings' size. */
    private HBox dockTiles(String[] captions, double[] thousands, String[] tones, double inner) {
        boolean summary = captions == MONTH_TILES;
        double wide = (inner - 3 * DOCK_COLUMN_GAP / 2) / 4;
        HBox tiles = Kept.row(DOCK_COLUMN_GAP / 2);
        for (int i = 0; i < 4; i++) {
            final int n = i;
            tiles.getChildren().add(Kept.scope("tile " + n, () -> {
                Label caption = Kept.label(captions[n]);
                caption.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                // ...wrapped in a narrow window's tile, not cut (REV-HHS1 7).
                caption.setWrapText(true);
                caption.setMinWidth(0);
                caption.setMinHeight(Region.USE_PREF_SIZE);
                String sign = summary && n == 2 && thousands[n] >= HouseholdBooks.HALF_DOLLAR ? "+" : "";
                Label figure = Kept.label(sign + tightMoney(toDollars(thousands[n])));
                figure.setStyle(Palette.figure(summary && wide > 120 ? Palette.SIZE_LEAD : Palette.SIZE_HEADING,
                        tones[n] == null ? Palette.TEXT_HEAD : tones[n]));
                VBox tile = Kept.column(summary ? 3 : 1, caption, figure);
                tile.setMinWidth(wide);
                tile.setPrefWidth(wide);
                tile.setMaxWidth(wide);
                tile.setStyle((summary ? "-fx-padding: 8 9;" : "-fx-padding: 4 10 5 10;") + Palette.block(Palette.RAISED));
                return tile;
            }));
        }
        return tiles;
    }

    /* ===== THE MONTH (HHS2). A family's estimate and the three short cards. Every number keeps the complete ledger. ===== */

    /** Captions for the estimate above the flow. The signs are the model's, including a negative net worth. */
    private static final String[] MONTH_TILES = {"Comes in", "Goes out", "Left over", "Net worth"};

    /** Draw the same month in Wide and beside the panel, including a retired household at its former tier. */
    private void addMonth(VBox into, String key, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families,
                          Household ledger, PayTier tier, HouseholdAccounts.Statement s, double inner, boolean docked) {
        double worth = HouseholdBooks.worthOf(bal, ledger);
        double[] numbers = {s.comesIn(), s.goesOut(), s.left(), worth};
        String[] tones = {null, null, s.left() < 0 ? Palette.BAD : Palette.GOOD, worth < 0 ? Palette.BAD : null};
        AdultStage stage = ledger instanceof WorkingHousehold w ? w.stage() : AdultStage.ESTABLISHED;
        Sankey month = HouseholdFlow.month(HouseholdFlow.of(hh, families, ledger.shape(), tier, stage));
        into.getChildren().add(Kept.scope("month tiles", () -> dockTiles(MONTH_TILES, numbers, tones, inner)));
        into.getChildren().add(Kept.scope("flow", () -> docked ? dockFlow(month, key, tier, inner) : booksFlow(month, key, tier)));
        into.getChildren().add(Kept.scope("cards", () -> monthCards(bal, ledger, worth, inner)));
        into.getChildren().add(Kept.scope("estimate", () -> dockNote(
                "Left over estimates shopping at the previous sale’s city average per person. Food help is this household’s latest voucher.", inner)));
    }

    /** A column can stack a long label above its value just as it does on Every number. */
    private VBox monthCard(String title, double width) {
        Label heading = Kept.label(title);
        heading.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        heading.setWrapText(true);
        heading.setMinWidth(0);
        VBox box = Kept.column(5, heading);
        box.setMinWidth(width);
        box.setPrefWidth(width);
        box.setMaxWidth(width);
        box.setStyle("-fx-padding: 10;" + Palette.block(Palette.STAGE, Palette.EDGE));
        return box;
    }

    private void cardLine(VBox box, String label, String value, String tone, double width) {
        box.getChildren().add(Kept.scope(label, () -> dockRow(lineRow(label, label, value, tone), width)));
    }

    private HBox monthCards(HouseholdBalance bal, Household c, double worth, double inner) {
        double width = Math.floor((inner - 2 * DOCK_COLUMN_GAP) / 3), room = width - 22;
        VBox food = monthCard("Food", width);
        if (c.groceriesNeed() > 0) {
            Kept.scope("baskets", () -> {
                String got = String.format(java.util.Locale.ROOT, "%.2f", c.groceriesGot());
                String need = String.format(java.util.Locale.ROOT, "%.2f", c.groceriesNeed());
                boolean shortFood = HouseholdBooks.groceriesShort(c);
                String count = shortFood && got.equals(need) ? "Got just under " + need + " baskets" : "Got " + got + " of " + need + " baskets needed";
                food.getChildren().add(dockNote(count, room));
                food.getChildren().add(Pieces.bar(HouseholdBooks.basketsShare(c), shortFood ? Palette.WARN : Palette.GOOD, room, 7));
            });
        } else {
            food.getChildren().add(Kept.scope("no sale", () -> dockNote("No baskets recorded", room)));
        }
        cardLine(food, "Food help paid", tightMoney(toDollars(c.assistance())), null, room);
        cardLine(food, "A full month costs", tightMoney(toDollars(c.subsistence())), null, room);

        VBox assets = monthCard("What they have", width);
        cardLine(assets, "Savings", tightMoney(toDollars(c.savings())), null, room);
        cardLine(assets, "Shares", tightMoney(toDollars(bal.sharesValue(c))), null, room);
        cardLine(assets, "Bonds and money abroad", tightMoney(toDollars(HouseholdBooks.paperAndAbroad(bal, c))), null, room);
        cardLine(assets, "Card debt", costMoney(toDollars(c.debt())), c.debt() > 0 ? Palette.BAD : null, room);
        if (c.studentDebt() > 0) cardLine(assets, "Student debt", costMoney(toDollars(c.studentDebt())), Palette.BAD, room);
        assets.getChildren().add(Kept.scope("net", () -> dockRow(totalRow("Net worth", "Net worth",
                tightMoney(toDollars(worth)), worth < 0 ? Palette.BAD : null, toDollars(worth)), room)));

        VBox cards = monthCard("Cards", width);
        cardLine(cards, "With card debt", pct(c.revolving()), null, room);
        cardLine(cards, "Behind on payments", pct(c.lateShare()), null, room);
        cardLine(cards, "Could still borrow", tightMoney(toDollars(c.creditRoom(c.disposable()))), null, room);
        return Kept.row(DOCK_COLUMN_GAP, food, assets, cards);
    }

    /** The month's flow at the docked books' width and DOCK_FLOW_TALL; a household with nothing in or out says so, no drawing. */
    private javafx.scene.Node dockFlow(Sankey flow, String key, PayTier tier, double inner) {
        if (flow.empty()) return PanelPieces.note("Nothing came in or went out of it this month", Palette.TEXT_MUTED);
        return SankeyPane.withCents(flow, inner, booksFlowTall, this::flowDoor, booksCamera.on(key), n -> flowIcon(n.key(), tier));
    }

    /**
     * The statement in two columns side by side, split at the take-home: what comes in and comes off it on the left, the flow's bar and its
     * key under the take-home (a family's), what the month costs and what is left on the right; a tier's the same without the bar. REV-HHS1
     * delta 2's 3: across the foot, under the taller column, the bar and its key made an ordinary family's statement taller than the frame.
     */
    private VBox dockStatement(String key, HouseholdAccounts hh, FamilyModel families, FamilyCell cell, PayTier tier,
                               HouseholdAccounts.Statement s, int tierRow, double inner) {
        double half = (inner - DOCK_COLUMN_GAP) / 2;
        VBox in = Kept.column(0), costs = Kept.column(0);
        for (VBox side : new VBox[] {in, costs}) {
            side.setMinWidth(half);
            side.setPrefWidth(half);
            side.setMaxWidth(half);
        }
        if (cell != null) statementLines(in, costs, in, half, hh, families, cell.shape(), tier, s);
        else tierStatement(in, costs, hh, tierRow, HouseholdFlow.ofTier(hh, tierRow));
        tight(in);
        tight(costs);
        HBox two = Kept.row(DOCK_COLUMN_GAP, in, costs);
        two.setAlignment(Pos.TOP_LEFT);
        return Kept.column(0, two);
    }

    /**
     * A docked statement's half at the columns' pitch (REV-HHS1 delta 2's 3): Wide's lines keep 3 px above and below and its heads 12 px
     * over them, which at seven fee parts made an ordinary family's statement taller than the dock's frame. Each line 1 px above and below,
     * each head 4 px over (none over the first), the words and their sizes as Wide's.
     */
    private static void tight(VBox side) {
        boolean first = true;
        for (javafx.scene.Node n : side.getChildren()) {
            if (n instanceof HBox line) line.setStyle(line.getStyle().replace(LINE_ROOM, TIGHT_LINE_ROOM));
            else if (n instanceof Label head) head.setStyle(head.getStyle().replace(HEAD_ROOM, first ? FIRST_HEAD_ROOM : TIGHT_HEAD_ROOM));
            first = false;
        }
    }

    /** Wide's room about a statement line and over a head (Statement.statementLine(), panelBlockHead()), and the docked statement's (tight()). */
    private static final String LINE_ROOM = "-fx-padding: 3 0 3 0;", TIGHT_LINE_ROOM = "-fx-padding: 1 0 1 0;",
            HEAD_ROOM = "-fx-padding: 12 0 2 0;", TIGHT_HEAD_ROOM = "-fx-padding: 4 0 1 0;", FIRST_HEAD_ROOM = "-fx-padding: 0 0 1 0;";

    /** The docked books' head over a student loan's lines, under whichever column stands shortest (REV-HHS1 delta 2's 3, REV-HHS1-c 2). */
    static final String STUDENT_HEAD = "STUDENT LOAN";

    /**
     * The three columns of the ledger's books: this month's basket, what they have and owe, where the money goes; then the blocks of `more`
     * (a student loan, the holdings in paper and abroad), the tallest first, each under whichever column stands shortest when the books open
     * (or when it first shows), and there while they stay open (REV-HHS1 delta 2's 3: the loan's lines in the middle column made an ordinary family's books taller than the frame; REV-HHS1-c 2: so
     * did a well-off cell's holdings, where the middle column was already the tallest). A note that fits its column in two lines stands
     * under its own lines; the lines of nothing, named once, and the longer notes go across (a note of more than three lines must be at the
     * body's size, PanelBench's type floor).
     */
    private VBox dockColumns(String key, List<BookRow> month, List<BookRow> position, List<BookRow> ratio, List<DockBlock> more, double inner) {
        double wide = (inner - 2 * DOCK_COLUMN_GAP) / 3;
        List<List<DockBlock>> columns = List.of(
                new ArrayList<>(List.of(new DockBlock("month", "THIS MONTH", Icons.BASKET, month))),
                new ArrayList<>(List.of(new DockBlock("position", "WHAT THEY HAVE AND OWE", Icons.SAFE, position))),
                new ArrayList<>(List.of(new DockBlock("ratio", "WHERE IT GOES", Icons.PIE, ratio))));
        double[] tall = {tallOf(month, wide), tallOf(position, wide), tallOf(ratio, wide)};
        // A block keeps the column it was given while the same books stay open (REV-HHS1-c round 2's 1): the month's own rows come and go,
        // and a block moved at the clock's redraw would come back as new nodes under a new scope. One that first shows later is placed then.
        if (!key.equals(placedFor)) {
            placedFor = key;
            placed.clear();
        }
        List<DockBlock> under = new ArrayList<>();
        for (DockBlock block : more) if (shows(block.rows())) under.add(block);
        for (DockBlock block : under) {
            Integer at = placed.get(block.key());
            if (at != null) tall[at] += DOCK_GAP * 2 + tallOf(block.rows(), wide);
        }
        List<DockBlock> fresh = new ArrayList<>();
        for (DockBlock block : under) if (!placed.containsKey(block.key())) fresh.add(block);
        fresh.sort((a, b) -> Double.compare(tallOf(b.rows(), wide), tallOf(a.rows(), wide)));
        for (DockBlock block : fresh) {
            int at = 0;
            for (int i = 1; i < 3; i++) if (tall[i] < tall[at]) at = i;
            placed.put(block.key(), at);
            tall[at] += DOCK_GAP * 2 + tallOf(block.rows(), wide);
        }
        // In a column the blocks stand in `more`'s order, whichever was placed first.
        for (DockBlock block : under) columns.get(placed.get(block.key())).add(block);
        javafx.scene.Node[] parts = new javafx.scene.Node[3];
        for (int i = 0; i < 3; i++) {
            final List<DockBlock> blocks = columns.get(i);
            StringBuilder name = new StringBuilder();
            for (DockBlock block : blocks) name.append(name.length() == 0 ? "" : " and ").append(block.key());
            parts[i] = Kept.scope(name.toString(), () -> {
                if (blocks.size() == 1) return dockColumn(blocks.get(0).head(), blocks.get(0).icon(), blocks.get(0).rows(), wide);
                javafx.scene.Node[] stack = new javafx.scene.Node[blocks.size()];
                for (int j = 0; j < blocks.size(); j++) {
                    final DockBlock block = blocks.get(j);
                    stack[j] = Kept.scope(block.key(), () -> dockColumn(block.head(), block.icon(), block.rows(), wide));
                }
                VBox column = Kept.column(DOCK_GAP * 2, stack);
                column.setMinWidth(wide);
                column.setPrefWidth(wide);
                column.setMaxWidth(wide);
                return column;
            });
        }
        HBox three = Kept.row(DOCK_COLUMN_GAP, parts);
        three.setAlignment(Pos.TOP_LEFT);
        VBox lower = Kept.column(DOCK_GAP / 2, three);
        // The lines of nothing, named once across the card: a column's own foot is a third of its width, and four lines of words.
        List<String> none = new ArrayList<>();
        List<List<BookRow>> all = new ArrayList<>(List.of(month, position, ratio));
        for (DockBlock block : more) all.add(block.rows());
        for (List<BookRow> rows : all) for (BookRow r : rows) if (isNothing(r)) none.add(r.brief());
        if (!none.isEmpty()) lower.getChildren().add(Kept.scope("nothing", () -> dockNote(nothingWords(none), inner)));
        int n = 0;
        for (List<BookRow> rows : all) {
            for (BookRow r : rows) {
                if (r.kind() != BookRow.Kind.NOTE || inColumn(r.label(), wide)) continue;
                final String text = r.label();
                lower.getChildren().add(Kept.scope("note " + n++, () -> dockNote(text, inner)));
            }
        }
        return lower;
    }

    /** The books whose blocks are placed (their key, "" with none open), and the column each block of them was given (dockColumns()). */
    private String placedFor = "";
    private final java.util.Map<String, Integer> placed = new java.util.HashMap<>();

    /** A block of the docked books' columns: its scope's key, its head, the head's pictogram, its rows. */
    private record DockBlock(String key, String head, String icon, List<BookRow> rows) { }

    /** Whether rows have a line with something in it (a block of only lines of nothing is not drawn). */
    private static boolean shows(List<BookRow> rows) {
        return rows.stream().anyMatch(r -> (r.kind() == BookRow.Kind.LINE || r.kind() == BookRow.Kind.TOTAL) && !isNothing(r));
    }

    /**
     * How tall a docked column of these rows stands, in px, before it is drawn (dockColumn()'s parts, measured as dockRow() and dockNote()
     * measure their words): the head, a line for each row with something in it (two where its figure goes under its name), and the lines
     * of each note that stands in the column. What dockColumns() places the student loan and the holdings by; never what a figure says.
     */
    static double tallOf(List<BookRow> rows, double wide) {
        double line = lineTall();
        double tall = line + 2;
        for (BookRow r : rows) {
            if (r.kind() == BookRow.Kind.HEAD || isNothing(r)) continue;
            if (r.kind() == BookRow.Kind.NOTE) {
                if (inColumn(r.label(), wide)) {
                    double across = TimeChart.textWidth(r.label(), Palette.Fonts.sansFont(Palette.SIZE_LABEL));
                    tall += 3 + line * Math.max(1, Math.ceil(across / (wide * .9)));
                }
                continue;
            }
            tall += line * (stacks(r, wide) ? 2 : 1) + (r.kind() == BookRow.Kind.TOTAL ? 3 : 0);
        }
        return tall;
    }

    /** The height of a line of the docked books' words at their size. */
    private static double lineTall() {
        javafx.scene.text.Text t = new javafx.scene.text.Text("Ag");
        t.setFont(Palette.Fonts.sansFont(DOCK_ROW));
        return Math.ceil(t.getLayoutBounds().getHeight());
    }

    /** A docked row's figure as it is drawn: a share's basis cut, the column names it once at its head (REV-HHS1 5). */
    private static String dockFigure(BookRow r) {
        String figure = r.figure();
        for (String basis : new String[] {" of take-home", " of what they earn"}) {
            if (figure.endsWith(basis)) figure = figure.substring(0, figure.length() - basis.length());
        }
        return figure;
    }

    /** Whether a docked row's figure goes under its name: where the two side by side would not keep DOCK_ROW_SLACK of the column free. */
    private static boolean stacks(BookRow r, double wide) {
        boolean total = r.kind() == BookRow.Kind.TOTAL;
        double need = TimeChart.textWidth(r.brief(), total ? Palette.Fonts.sansStrongFont(DOCK_ROW) : Palette.Fonts.sansFont(DOCK_ROW))
                + DOCK_COLUMN_GAP / 2 + TimeChart.textWidth(dockFigure(r), Palette.Fonts.monoStrongFont(DOCK_ROW));
        return need > wide - DOCK_ROW_SLACK;
    }

    /**
     * Whether a note stands in its column `wide` px across, under its lines: where its words come to two widths of the column or less, so
     * wrapped they keep to three lines at the label's size (REV-HHS1 delta 2's 3: across the card the notes took 119 px of an ordinary
     * family's frame while its first column stood 71 px short of its third).
     */
    static boolean inColumn(String text, double wide) {
        return TimeChart.textWidth(text, Palette.Fonts.sansFont(Palette.SIZE_LABEL)) <= 2 * wide;
    }

    /**
     * One column: its head with a pictogram, a row for each line with something in it, and a note that fits it (inColumn()) under the lines
     * it speaks of, wrapped at the column. The lines of nothing and the longer notes are dockColumns()', across.
     */
    private VBox dockColumn(String head, String icon, List<BookRow> rows, double wide) {
        VBox column = Kept.column(0);
        column.setMinWidth(wide);
        column.setPrefWidth(wide);
        column.setMaxWidth(wide);
        column.getChildren().add(Kept.scope("head", () -> {
            Label label = Kept.label(head, Pieces.icon(icon, Palette.TEXT_LABEL, 11));
            label.setGraphicTextGap(5);
            label.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL) + " -fx-padding: 0 0 2 0;");
            // A narrow window's column wraps its head rather than cutting it or running it into the next (REV-HHS1 7).
            label.setWrapText(true);
            label.setMinWidth(0);
            label.setMaxWidth(wide);
            label.setMinHeight(Region.USE_PREF_SIZE);
            return label;
        }));
        int notes = 0;
        for (BookRow r : rows) {
            if (r.kind() == BookRow.Kind.HEAD || isNothing(r)) continue;
            if (r.kind() == BookRow.Kind.NOTE) {
                if (inColumn(r.label(), wide)) column.getChildren().add(Kept.scope("note " + notes++, () -> dockNote(r.label(), wide)));
                continue;
            }
            column.getChildren().add(Kept.scope(r.brief().replaceAll("\\d[\\d.]*%", "%"), () -> dockRow(r, wide)));
        }
        return column;
    }

    /** Whether a line's figure is nothing, which the page would write "$0" (a share or a rate has no money to ask): it is named in the line of nothing, not drawn. */
    private static boolean isNothing(BookRow r) {
        return (r.kind() == BookRow.Kind.LINE || r.kind() == BookRow.Kind.TOTAL) && !Double.isNaN(r.dollars()) && nothing(r.dollars());
    }

    /**
     * One line of a column `wide` px across: its brief name at the left, its figure at the right, on one line where the two fit; where they do
     * not (a narrow window's column, a figure with its face), the name over the figure, each wrapping at the column, so neither spills into the
     * next column nor is cut (REV-HHS1 7: both refused to shrink, and at 1280 a name and its figure ran past the column). A share's basis is cut
     * from its figure: the column names it once, at its head ("Of take-home", REV-HHS1 5).
     */
    private VBox dockRow(BookRow r, double wide) {
        boolean total = r.kind() == BookRow.Kind.TOTAL;
        String figure = dockFigure(r);
        boolean stack = stacks(r, wide);
        Label what = Kept.label(r.brief());
        what.setStyle(total ? Palette.strong(DOCK_ROW, Palette.TEXT_BODY) : Palette.words(DOCK_ROW, Palette.TEXT_LABEL));
        what.setWrapText(stack);
        what.setMinWidth(stack ? 0 : Region.USE_PREF_SIZE);
        what.setMaxWidth(stack ? wide : Region.USE_COMPUTED_SIZE);
        what.setMinHeight(Region.USE_PREF_SIZE);
        Region gap = Kept.region(), under = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox.setHgrow(under, Priority.ALWAYS);
        Label reads = Kept.label(figure);
        reads.setStyle(Palette.figure(DOCK_ROW, r.tone() == null ? Palette.TEXT_BODY : r.tone()));
        reads.setWrapText(stack);
        reads.setMinWidth(stack ? 0 : Region.USE_PREF_SIZE);
        reads.setMaxWidth(stack ? wide : Region.USE_COMPUTED_SIZE);
        reads.setMinHeight(Region.USE_PREF_SIZE);
        HBox top = Kept.row(stack ? 0 : DOCK_COLUMN_GAP / 2, stack ? new javafx.scene.Node[] {what} : new javafx.scene.Node[] {what, gap, reads});
        HBox foot = Kept.row(0, stack ? new javafx.scene.Node[] {under, reads} : new javafx.scene.Node[0]);
        top.setAlignment(Pos.CENTER_LEFT);
        foot.setAlignment(Pos.CENTER_RIGHT);
        Pieces.showIf(foot, stack);
        VBox line = Kept.column(0, top, foot);
        line.setMinWidth(0);
        line.setMaxWidth(wide);
        line.setStyle(total ? "-fx-padding: 2 0 0 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;" : "-fx-padding: 0;");
        return line;
    }

    /** A sentence of the docked books, muted, label size, wrapped at `wide`: the notes and the lines of nothing. */
    private Label dockNote(String text, double wide) {
        Label note = Kept.label(text);
        note.setWrapText(true);
        note.setMinHeight(Region.USE_PREF_SIZE);
        note.setMaxWidth(wide);
        note.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-padding: 3 0 0 0;");
        return note;
    }

    /** The year's basket, in one sentence (both forms). */
    private static String yearBasket(Consumption.YearPoint basket) {
        return String.format("The year's basket: %.0f%% of bread bought ready made; %.0f%% of homes on lamp oil, %.0f%% on coal; up to %.2f cars a household.",
                basket.bought("BREAD") * 100, basket.lampShare() * 100, basket.coalShare() * 100, basket.carCeiling());
    }

    /** One kind of household's groceries at the last sale, worked out without drawing it (pure: the probe reads them). */
    record ShortRow(int row, String name, double got, String gotWords, String chip) { }

    /** Every kind of household with anybody in it, the hungriest first: its baskets got per basket needed, and how many hold a food voucher (0.7.45). */
    List<ShortRow> shortRows() {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        HouseholdAccounts hh = ui.game.getHouseholds();
        List<HouseholdBalance.GroceryRow> rows = new ArrayList<>();
        for (HouseholdBalance.GroceryRow r : bal.groceriesByRow(PolicyPreview.lastSalePrice(ui.game))) {
            if (r.households() >= .5 && r.need() > 0) rows.add(r);
        }
        rows.sort((a, b) -> Double.compare(a.gotShare(), b.gotShare()));
        List<ShortRow> out = new ArrayList<>();
        boolean counted = ui.game.getSectors().retail().isSaleCounted();
        for (HouseholdBalance.GroceryRow r : rows) {
            out.add(new ShortRow(r.row(), hh.getRowLabel(r.row()), counted ? r.gotShare() : 0,
                    counted ? PolicyScreen.basketShare(r.gotShare()) : "not counted yet",
                    r.aided() >= .5 ? people(r.aided()) + " on food assistance" : "no food voucher"));
        }
        return out;
    }

    /** ...as ranked bars: a row a kind, its bar the baskets it got per basket needed. */
    VBox goesShortRows() {
        List<Pieces.RankRow> ranked = new ArrayList<>();
        for (ShortRow r : shortRows()) {
            ranked.add(new Pieces.RankRow("short:" + r.row(), Icons.FOOD, r.name(), r.got(), Palette.PEOPLE,
                    List.of(r.gotWords(), r.chip()), r.name() + ": " + r.gotWords() + (r.gotWords().startsWith("got") ? " needed" : ""), null, null, null, null));
        }
        VBox c = card(4);
        // Kept (KP7): the words and the bars are each a scope of their own, so one coming where the other was shifts nothing.
        if (ranked.isEmpty()) {
            c.getChildren().add(Kept.scope("nobody", () -> words("Nobody needed a basket at the last sale.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        } else {
            c.getChildren().add(Kept.scope("bars", () -> Pieces.rankBars(ranked, 1, new double[] {150, 200}, 0, new java.util.HashSet<>(), () -> { })));
        }
        return c;
    }

    /** The quiet card's first line. */
    static final String QUIET_BOOKS = "Click a cell to open its books";

    /** With no cell open, the books' place says what goes there. */
    VBox quietBooks() {
        VBox c = card(4);
        c.getChildren().addAll(words(QUIET_BOOKS, Palette.SIZE_BODY, Palette.TEXT_LABEL),
                words("What one household of that kind earned, paid and kept this month, what it has put by and "
                        + "owes, and where its money goes.", Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return c;
    }

    /**
     * The grid and the open cell's books: side by side at BESIDE and wider -
     * the grid at its own width, the books in the rest, held at the top of
     * the view while the grid scrolls past - and the books under the grid
     * below that.
     */
    static final class Books extends javafx.scene.layout.Pane {
        private VBox grid;
        private javafx.scene.Node panel;

        /** A picture on a kept page (KP7): made empty through Kept.of, and told its two children by set(). */
        Books() { }

        /**
         * The grid and the books it is told to lay out, put in as its children only where they differ (a layout is
         * asked for then; a month that changes neither the nodes nor which are there lays out as its parts ask).
         */
        void set(VBox grid, javafx.scene.Node panel) {
            this.grid = grid;
            this.panel = panel;
            if (!Kept.same(getChildren(), List.of(grid, panel))) getChildren().setAll(grid, panel);
        }

        boolean beside(double w) { return w >= BESIDE; }

        /** Its height follows its width: beside or stacked. */
        @Override public javafx.geometry.Orientation getContentBias() {
            return javafx.geometry.Orientation.HORIZONTAL;
        }

        @Override protected double computePrefHeight(double width) {
            double w = width > 0 ? width : getWidth();
            double gw = grid.prefWidth(-1);
            if (beside(w)) {
                return Math.max(grid.prefHeight(gw), panel.prefHeight(Math.max(0, w - gw - TILE_GAP)));
            }
            return grid.prefHeight(gw) + TILE_GAP + panel.prefHeight(Math.min(w, STATEMENT));
        }

        @Override protected double computeMinHeight(double width) { return computePrefHeight(width); }

        @Override protected double computePrefWidth(double height) { return grid.prefWidth(-1); }

        @Override protected void layoutChildren() {
            double w = getWidth();
            double gw = grid.prefWidth(-1);
            if (beside(w)) {
                double pw = Math.max(0, w - gw - TILE_GAP);
                double gh = grid.prefHeight(gw), ph = panel.prefHeight(pw);
                grid.resizeRelocate(0, 0, gw, gh);
                panel.resizeRelocate(gw + TILE_GAP, held(ph), pw, ph);
            } else {
                double gh = grid.prefHeight(gw);
                double pw = Math.min(w, STATEMENT);
                grid.resizeRelocate(0, 0, Math.min(w, gw), gh);
                panel.resizeRelocate(0, gh + TILE_GAP, pw, panel.prefHeight(pw));
            }
        }

        /** How far down the books sit so their top stays at the top of the view, within the grid's height. */
        private double held(double panelHeight) {
            if (getScene() == null) return 0;
            javafx.scene.control.ScrollPane scroller = scrollerOf(this);
            if (scroller == null || scroller.getContent() == null) return 0;
            javafx.scene.Node content = scroller.getContent();
            javafx.geometry.Bounds me = content.sceneToLocal(localToScene(getBoundsInLocal()));
            if (me == null) return 0;
            double view = scroller.getViewportBounds().getHeight();
            double span = content.getBoundsInLocal().getHeight() - view;
            double top = span > 0 ? scroller.getVvalue() * span : 0;
            double room = getHeight() - panelHeight;
            return Math.max(0, Math.min(room, top - me.getMinY() + 8));
        }

        /** The scroll pane this sits in - up through its skin's viewport - or null. */
        static javafx.scene.control.ScrollPane scrollerOf(javafx.scene.Node n) {
            for (javafx.scene.Node p = n.getParent(); p != null; p = p.getParent()) {
                if (p instanceof javafx.scene.control.ScrollPane s) return s;
            }
            return null;
        }
    }

    /** The menu's scroll moves the books with it: one listener, for the window's life, laying the books out again. */
    void hookBooks() {
        if (booksHooked || ui.menuScroller == null) return;
        booksHooked = true;
        javafx.beans.InvalidationListener relayout = o -> {
            if (books != null && books.getScene() != null && "showHouseholdMenu".equals(ui.currentScreen)) {
                books.requestLayout();
            }
        };
        ui.menuScroller.vvalueProperty().addListener(relayout);
        ui.menuScroller.viewportBoundsProperty().addListener(relayout);
    }

    /**
     * THE GRID AND ITS BOOKS ARE WHAT GETS REVEALED, when they stack: the top
     * of the grid to the top of the view and the panel landing under it, both
     * on screen at once - or, when they do not both fit, the panel's foot,
     * which is its total. One-shot, on the click that opened it, so a month
     * landing does not yank a page the player has scrolled. Beside the grid
     * nothing needs revealing: the books are held in view.
     */
    void reveal() {
        // In the panel (UX9) the books are one card under the verdict, and the panel's own scroller brings it to the top of the view.
        if (narrow() && revealBottom != null) {
            javafx.scene.Node card = revealBottom.getParent() != null ? revealBottom.getParent() : revealBottom;
            revealBottom = null;
            javafx.scene.control.ScrollPane scroller = panelBody;
            if (scroller != null) javafx.application.Platform.runLater(() -> {
                scroller.applyCss();
                scroller.layout();
                scrollTo(card);
            });
            return;
        }
        if (revealTop == null) return;
        javafx.scene.Node first = revealTop;
        javafx.scene.Node last = revealBottom == null ? revealTop : revealBottom;
        revealTop = null;
        revealBottom = null;
        javafx.scene.control.ScrollPane scroller = ui.menuScroller;
        if (scroller == null) return;
        javafx.application.Platform.runLater(() -> {
            scroller.applyCss();
            scroller.layout();
            if (books != null && books.beside(books.getWidth())) return;
            javafx.scene.Node content = scroller.getContent();
            if (content == null || first.getScene() == null || last.getScene() == null) return;
            double tall = content.getBoundsInLocal().getHeight();
            double view = scroller.getViewportBounds().getHeight();
            if (tall <= view) return;
            javafx.geometry.Bounds a = content.sceneToLocal(first.localToScene(first.getBoundsInLocal()));
            javafx.geometry.Bounds b = content.sceneToLocal(last.localToScene(last.getBoundsInLocal()));
            double want = Math.max(a.getMinY() - 8, b.getMaxY() + 8 - view);
            scroller.setVvalue(Math.max(0, Math.min(1, want / (tall - view))));
        });
    }

    /** What a figure of dollars is when the page would write it "$0": under half a dollar either way (signedMoney's own rule). */
    static boolean nothing(double dollars) { return Math.abs(dollars) < .5; }

    /** A line's name for the sentence that names the lines of nothing: its first letter small, unless it opens an acronym ("EI premiums"). */
    static String lower(String name) {
        if (name.length() < 2 || Character.isUpperCase(name.charAt(1))) return name;
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    /** The one line that names what is $0 this month, in both forms: the statement's, the chart's and the estates'. */
    static String nothingWords(List<String> names) { return "Nothing this month: " + String.join(", ", names); }

    /** The city's month as the chart draws it: the steps with something in them, and the names of the steps with nothing, in the chart's order. */
    record ChartMonth(List<Pieces.Step> drawn, List<String> nothing) { }

    /** cityMonth() without its $0 steps (a total is always drawn), which are named in a line under the chart instead. */
    ChartMonth chartMonth() {
        List<Pieces.Step> drawn = new ArrayList<>();
        List<String> none = new ArrayList<>();
        for (Pieces.Step s : cityMonth()) {
            if (!s.total() && nothing(s.amount())) none.add(lower(s.name()));
            else drawn.add(s);
        }
        return new ChartMonth(drawn, none);
    }

    /** THE CITY'S MONTH in Wide: the chart without its $0 steps, what was saved since the founding, the estates and taxes, and the statement behind details. */
    VBox cityMonthCard(HouseholdAccounts hh) {
        ChartMonth chart = chartMonth();
        Pieces.Waterfall fall = waterfall(chart.drawn(), PeopleScreen::signedMoney, 0, 210, Palette.SIZE_LABEL);
        String end = hh.isLivingBeyondIncome()
                ? "Spending more than they earn — nothing in the model funds this."
                : String.format("%s saved since founding. A record, not a pot.",
                        tightMoney(toDollars(hh.getCumulativeSaving())));
        // Kept (KP7): a closed fold builds nothing (its statement is a scope drawn only while it is open), as People's folds.
        VBox statement = detailsOpen.contains("statement") ? Kept.scope("statement", () -> cityStatement(hh)) : null;
        VBox c = card(6);
        c.getChildren().add(fall);
        if (!chart.nothing().isEmpty()) {
            c.getChildren().add(Kept.scope("nothing", () -> words(nothingWords(chart.nothing()), Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        c.getChildren().addAll(words(end, Palette.SIZE_LABEL, Palette.TEXT_MUTED),
                Kept.scope("lifeMoney", this::lifeMoneyLines),
                details("statement", "the month as a statement", statement));
        return c;
    }

    /** THE CITY'S MONTH in the panel: the month's net first, then the statement's lines with something in them, the lines of nothing named in one, and the chart behind Open wide. */
    private List<javafx.scene.Node> panelMonth(HouseholdAccounts hh) {
        List<MonthLine> all = monthLines(hh);
        MonthLine net = all.get(all.size() - 1);
        VBox lines = card(3);
        lines.getChildren().add(Kept.scope("net", () -> PanelPieces.lead(net.label(), tightMoney(net.dollars()), net.tone())));
        List<String> none = new ArrayList<>();
        for (MonthLine l : all.subList(0, all.size() - 1)) {
            if (l.nothing()) {
                none.add(l.shortName());
                continue;
            }
            lines.getChildren().add(Kept.scope("line:" + l.shortName(), () -> PanelPieces.line(l.label(), tightMoney(l.dollars()), l.tone(), l.total())));
        }
        if (!none.isEmpty()) lines.getChildren().add(Kept.scope("nothing", () -> PanelPieces.sentence(nothingWords(none), Palette.TEXT_MUTED)));
        if (hh.isLivingBeyondIncome()) {
            lines.getChildren().add(Kept.scope("beyond", () -> PanelPieces.sentence("Spending more than they earn — nothing in the model funds this.", Palette.TEXT_MUTED)));
        } else {
            lines.getChildren().add(Kept.scope("founding", () -> PanelPieces.line("Saved since founding", tightMoney(toDollars(hh.getCumulativeSaving())), null, false)));
            lines.getChildren().add(Kept.scope("record", () -> PanelPieces.note("A record, not a pot.", Palette.TEXT_MUTED)));
        }
        return List.of(lines, Kept.scope("estates", this::lifeMoneyPanel), Kept.scope("chart", () -> PanelPieces.openWide(ui, MONTH_WIDE, null)));
    }

    /* =====================================================================
       HOUSEHOLD MONEY BY LIFE STAGE (HS3): the month's transfers and taxes.
       These are disclosures beside the income statement: inheritances move
       existing wealth, and investment taxes are already netted from returns.
       They are never added to the wage waterfall or its saving total twice.
       ===================================================================== */

    /** The model's month, in dollars; every amount comes from its owning ledger. */
    record MoneyLine(String label, double amount) { }

    List<MoneyLine> lifeMoney() {
        HouseholdBalance bal = ui.game.getHouseholdBalance();
        return List.of(new MoneyLine("Estate cash passed to heirs", toDollars(bal.getEstatePassed())),
                new MoneyLine("Estate debt repaid", toDollars(bal.getEstateRepaid())),
                new MoneyLine("Estate debt written off", toDollars(bal.getEstateWrittenOff())),
                new MoneyLine("Tax on realised gains", toDollars(bal.getCapitalGainsTax())),
                new MoneyLine("Tax on dividends", toDollars(bal.getDividendTax())));
    }

    /** What stands under the estates and taxes in both forms. */
    static final String LIFE_NOTE = "Estates transfer existing wealth. Investment taxes are paid from investment returns; "
            + "these lines are separate from the wages and spending above.";

    /** The estates and investment taxes in Wide: the lines with something in them, the lines of nothing named in one. */
    VBox lifeMoneyLines() {
        VBox lines = Kept.column(0);
        lines.getChildren().add(panelBlockHead("Estates and investment taxes this month"));
        List<String> none = new ArrayList<>();
        for (MoneyLine line : lifeMoney()) {
            if (nothing(line.amount())) {
                none.add(lower(line.label()));
                continue;
            }
            Kept.scope(line.label(), () -> lines.getChildren().add(statementLine(line.label(), tightMoney(line.amount()))));
        }
        if (!none.isEmpty()) lines.getChildren().add(Kept.scope("nothing", () -> words(nothingWords(none), Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        lines.getChildren().add(Kept.scope("lifeNote", () -> {
            Label l = words(LIFE_NOTE, Palette.SIZE_LABEL, Palette.TEXT_MUTED);
            l.setMaxWidth(STATEMENT - 16);
            return l;
        }));
        return lines;
    }

    /** ...and in the panel, as the statement's lines are. */
    VBox lifeMoneyPanel() {
        VBox lines = card(3);
        lines.getChildren().add(Kept.scope("head", () -> PanelPieces.note("Estates and investment taxes this month", Palette.TEXT_LABEL)));
        List<String> none = new ArrayList<>();
        for (MoneyLine line : lifeMoney()) {
            if (nothing(line.amount())) {
                none.add(lower(line.label()));
                continue;
            }
            lines.getChildren().add(Kept.scope(line.label(), () -> PanelPieces.line(line.label(), tightMoney(line.amount()), null, false)));
        }
        if (!none.isEmpty()) lines.getChildren().add(Kept.scope("nothing", () -> PanelPieces.sentence(nothingWords(none), Palette.TEXT_MUTED)));
        lines.getChildren().add(Kept.scope("lifeNote", () -> PanelPieces.sentence(LIFE_NOTE, Palette.TEXT_MUTED)));
        return lines;
    }

    /**
     * One line of the city's month as the statement says it: its words, the short name the line for what is nothing uses (and a scope's key),
     * its dollars, the tone of its figure (null: plain) and whether it is a total.
     */
    record MonthLine(String label, String shortName, double dollars, String tone, boolean total) {
        /** Whether the page would write it "$0": a total never is left out. */
        boolean nothing() { return !total && PeopleScreen.nothing(dollars); }
    }

    /** The city's month as the statement it was, with the bank's account fees on a line of their own (0.7.7): every line, the zeros too, the net last. */
    List<MonthLine> monthLines(HouseholdAccounts hh) {
        TaxPolicy policy = ui.game.getEconomyManager().getTaxPolicy();
        List<MonthLine> out = new ArrayList<>();
        out.add(new MonthLine("Wages earned", "wages", toDollars(hh.getWages()), null, false));
        out.add(new MonthLine(String.format("Wage tax at %.0f%%", hh.getEffectiveTaxRate() * 100), "wage tax",
                toDollars(-hh.getWageTax()), Palette.WARN, false));
        out.add(new MonthLine(String.format("Pension contributions at %.1f%%", policy.getContributionRate() * 100), "contributions",
                toDollars(-hh.getContributions()), Palette.WARN, false));
        out.add(new MonthLine("Pensions received", "pensions", toDollars(hh.getPensions()), Palette.ACCENT, false));
        // EI and the grants (2026-09-11): off the same payslips, and in to the out of work and the students.
        out.add(new MonthLine(String.format("EI premiums at %.2f%%", policy.getEiPremiumRate() * 100), "EI premiums",
                toDollars(-hh.getEiPremiums()), Palette.WARN, false));
        // ...and the health premium (2026-09-19), off the same payslips.
        out.add(new MonthLine(String.format("Health premium at %.2f%%", policy.getHealthPremiumRate() * 100), "health premium",
                toDollars(-hh.getHealthPremiums()), Palette.WARN, false));
        out.add(new MonthLine("EI received", "EI received", toDollars(hh.getEiBenefits()), Palette.ACCENT, false));
        out.add(new MonthLine("Student grants received", "grants", toDollars(hh.getStudentGrants()), Palette.ACCENT, false));
        out.add(new MonthLine("Take-home", "take-home", toDollars(hh.getDisposableIncome()), null, true));
        out.add(new MonthLine("Rent to landlords", "rent", toDollars(-hh.getRent()), null, false));
        out.add(new MonthLine("Healthcare fees", "healthcare", toDollars(-hh.getHealthcare()), null, false));
        out.add(new MonthLine("School fees", "school fees", toDollars(-hh.getTuition()), null, false));
        // The third fee, and the one the city used to collect from nobody. See HouseholdAccounts.fares.
        out.add(new MonthLine("Transit fares", "transit fares", toDollars(-hh.getFares()), null, false));
        // ...and the fuel the drivers burned getting to work (0.7.49), the fourth fee.
        out.add(new MonthLine("Fuel for the drive to work", "fuel", toDollars(-hh.getFuel()), null, false));
        out.add(new MonthLine("Interest on debt", "interest", toDollars(-hh.getInterest()), null, false));
        // ...and the bank's account fee (0.7.7), which getSpending() always counted and this never printed.
        out.add(new MonthLine("The bank's account fees", "bank fees", toDollars(-hh.getAccountFees()), null, false));
        out.add(new MonthLine("Spent in the shops", "shops", toDollars(-hh.getShopping()), null, false));
        double saved = hh.getNetSaving();
        out.add(new MonthLine(hh.isLivingBeyondIncome() ? "Short by" : "Saved", "saved", toDollars(saved),
                saved < 0 ? Palette.BAD : Palette.GOOD, true));
        return out;
    }

    /** The statement in Wide, whole: every line of monthLines(), the zeros too. */
    VBox cityStatement(HouseholdAccounts hh) {
        VBox column = Kept.column(0);
        for (MonthLine l : monthLines(hh)) {
            column.getChildren().add(l.total() ? statementTotal(l.label(), tightMoney(l.dollars()), l.tone())
                    : statementLine(l.label(), tightMoney(l.dollars()), l.tone()));
        }
        return column;
    }

    /** The cars' (i): the old note. */
    static final String CARS_INFO = "Bought out of savings past the same cushion a share is, so income "
            + "decides who can afford one - and a city with transit that could "
            + "carry everybody sees half of its households never bother. What it "
            + "costs the road is on Infrastructure.";

    /** A small figure card: a caption, the figure, a line, and its (i). */
    static VBox statCard(String caption, String value, String tone, String line, String info) {
        VBox c = card(2);
        c.getChildren().addAll(cardHead(caption, info), figure(value, Palette.SIZE_SECTION, tone),
                words(line, Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return c;
    }

    /** One of WHAT THEY HAVE PUT BY's four figures as both forms say it: its label, the figure, its tone, the line under it and its (i) (null for none). */
    record PutBy(String label, String value, String tone, String note, String info) { }

    /** The four figures, from the model's own sums: saved, owed, the month's dividends and the cars. */
    List<PutBy> putBy(HouseholdBalance bal) {
        double saved = bal.totalSavings(), owed = bal.totalDebt(), dividends = bal.totalDividends();
        double bought = ui.game.getHouseholdCarsBought();
        return List.of(
                new PutBy("SAVED", tightMoney(toDollars(saved)), saved > 0 ? Palette.GOOD : Palette.TEXT_HEAD,
                        "put by, every household together", null),
                new PutBy("OWED", tightMoney(toDollars(owed)), owed > 0 ? Palette.BAD : Palette.TEXT_HEAD,
                        "to lenders · interest " + tightMoney(toDollars(bal.totalInterest())) + " this month", null),
                new PutBy("DIVIDENDS THIS MONTH", tightMoney(toDollars(dividends)), dividends > 0 ? Palette.GOOD : Palette.TEXT_HEAD,
                        "over the city's life " + tightMoney(toDollars(ui.game.getEquity().getLifetimeDividendsHome())), null),
                new PutBy("CARS", formatter.format(Math.round(bal.totalCars())), Palette.TEXT_HEAD,
                        String.format("%.0f%% of households", bal.carsPerHousehold() * 100)
                                + (bought > 0 ? " · " + formatter.format(Math.round(bought)) + " bought this month for "
                                        + tightMoney(toDollars(ui.game.getHouseholdCarSpend())) : ""),
                        CARS_INFO));
    }

    /** WHAT THEY HAVE PUT BY: saved, owed, the month's dividends, and the cars. */
    javafx.scene.layout.GridPane putByCards(HouseholdBalance bal) {
        javafx.scene.layout.GridPane row = equalColumns(4, TILE_GAP);
        List<PutBy> figures = putBy(bal);
        for (int i = 0; i < figures.size(); i++) {
            PutBy p = figures.get(i);
            row.add(Kept.scope(p.label(), () -> statCard(p.label(), p.value(), p.tone(), p.note(), p.info())), i, 0);
        }
        return row;
    }

    /** ...as the panel's figures in one row, with the cars' (i) as the tooltip. */
    private javafx.scene.layout.GridPane putByFigures(HouseholdBalance bal) {
        List<PanelPieces.Figure> figures = new ArrayList<>();
        for (PutBy p : putBy(bal)) figures.add(PanelPieces.Figure.of(p.label(), p.value(), p.tone(), p.note()).to(p.info(), null));
        return PanelPieces.figures(figures);
    }

    /* ===== THEIR HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, what a home costs against what a household earns, the market, and the owners whose stage moved them on =====
       Every figure is HousingView.homes()'s, through its records' getters; what is said here is the words. The methods that say them make no node
       (a probe reads every word), and the drawing sets them out in both forms. */

    /** The (i) of OWN THEIR HOME: who is counted, and the rest. */
    static final String OWN_INFO = "The households that own the home they live in, over every household in the city; the rest rent. "
            + "The stages below say how far each has come against how far the market's buyers would take it.";

    /** The (i) of A HOME COSTS: how the price is struck. */
    static final String HOME_COST_INFO = "The mean quote of the homes standing, each class's price weighted by the homes of that class. "
            + "Under it is the mean price the month's sales fetched, which can sit above or below the quote.";

    /** The (i) of PRICE OVER PAY: the years of a household's pay a home costs. */
    static final String PRICE_OVER_PAY_INFO = "The years of a household's wages and pensions a home costs: the mean home's price over "
            + "what the mean household earns in a year, gross. The higher it stands, the fewer can buy.";

    /** The (i) of HOMES SOLD: what counts as a sale, and months' supply. */
    static final String HOMES_SOLD_INFO = "Homes sold this month by every seller: owners moving on, estates, leavers, defaulters and Real Estate's own lots. "
            + "Months' supply is the homes listed over the month's sales: how long the listings would take to clear at this pace.";

    /** The (i) of the stage rows: the bar, and its mark. */
    static final String HOME_STAGES_INFO = "The share of each stage's households that own their home, as the bar. The mark is the share the market's "
            + "buyers would take that stage to; a stage under its mark has buyers still to come, one over it has sellers.";

    /** A count of homes or households, which the model holds as numbers that need not be whole: under 10 with one decimal, else whole with grouping. */
    static String homeCount(double n) {
        return n < 10 ? String.format("%.1f", Math.max(0, n)) : formatter.format(Math.round(n));
    }

    /** A count in a figure's note, which has one line of a panel's width: from 100,000 short ("1.2M"), else as homeCount. */
    private static String noteCount(double n) {
        return n >= 100_000 ? Money.shortNumber(n) : homeCount(n);
    }

    /** A share as a percent: under 10 with one decimal, else whole. */
    private static String homeShare(double share) {
        double pct = share * 100;
        return pct < 10 ? String.format("%.1f%%", pct) : String.format("%.0f%%", pct);
    }

    /** Model money as the page writes it. */
    private static String homeMoney(double model) {
        return tightMoney(toDollars(model));
    }

    /** The four figures of THEIR HOMES, from the model's own sums: who owns, what a home costs, the years of pay it takes, and the month's sales. */
    List<PutBy> homeFigures(HousingView.Homes h) {
        HousingView.Owning o = h.owning();
        HousingView.Market m = h.market();
        String months = Double.isFinite(m.monthsForSale()) ? homeCount(m.monthsForSale()) + " months' supply" : "none sold";
        return List.of(
                new PutBy("OWN THEIR HOME", homeShare(o.share()), Palette.TEXT_HEAD,
                        noteCount(o.owners()) + " of " + noteCount(o.households()) + " households · " + noteCount(o.renters()) + " rent", OWN_INFO),
                new PutBy("A HOME COSTS", m.price() > 0 ? homeMoney(m.price()) : "-", Palette.TEXT_HEAD,
                        m.soldAt() > 0 ? "sold at " + homeMoney(m.soldAt()) + " this month" : "none sold this month", HOME_COST_INFO),
                new PutBy("PRICE OVER PAY", m.priceOverIncome() > 0 ? String.format("%.1f years", m.priceOverIncome()) : "-", Palette.TEXT_HEAD,
                        m.income() > 0 ? "of a household's gross pay, " + homeMoney(m.income()) + " a year" : "no household pay to set it against", PRICE_OVER_PAY_INFO),
                new PutBy("HOMES SOLD", homeCount(m.soldHomes()), Palette.TEXT_HEAD,
                        homeCount(m.listed()) + " listed · " + months, HOMES_SOLD_INFO));
    }

    /** One stage's row: its name, the households and owners in it, the share of them that own, and the share the market's buyers would take it to. */
    record HomeStage(String name, double households, double owners, double share, double wanted) { }

    /** The three stages the market's buyers go by - the young, the established, the retired - with who owns in each and the share wanted. */
    List<HomeStage> homeStages(HousingView.Homes h) {
        HousingView.Owning o = h.owning();
        return List.of(
                new HomeStage("Young", o.young(), o.youngOwners(), o.youngShare(), HomeMarket.WANT_YOUNG),
                new HomeStage("Established", o.established(), o.establishedOwners(), o.establishedShare(), HomeMarket.WANT_ESTABLISHED),
                new HomeStage("Retired", o.retired(), o.retiredOwners(), o.retiredShare(), HomeMarket.WANT_RETIRED));
    }

    /** What a stage row says at its right: the share that own, and the share that would. */
    String stageWords(HomeStage s) {
        return (s.households() > 0 ? homeShare(s.share()) + " own" : "no households") + " · " + homeShare(s.wanted()) + " would";
    }

    /** What the mark and the bar of a stage row say when the pointer rests on them. */
    String stageTip(HomeStage s) {
        return s.name() + ": " + homeCount(s.owners()) + " of " + homeCount(s.households()) + " households own their home; the market's buyers would take it to "
                + homeShare(s.wanted());
    }

    /** What the owners owe on their homes: the book, its rate, the homes behind, what the homes are worth - one sentence; with no owner, nobody. */
    String ownersBook(HousingView.Homes h) {
        HousingView.Owning o = h.owning();
        if (!(o.owners() > 0)) return "Nobody in the city owns a home yet.";
        // The arrears whenever there are any: a home a disaster took leaves what its owner was behind on (HousingView.owning()).
        String behind = (o.homesBehind() > 0
                ? homeCount(o.homesBehind()) + " of the " + homeCount(o.homesOwned()) + " homes owned (" + homeShare(o.behindShare()) + ") are behind"
                : "no home owned is behind")
                + (o.arrears() > 0 ? ", and the owners owe " + homeMoney(o.arrears()) + " in arrears" : "");
        // The loan to value is what is owed on the homes still standing over what they are worth (owedOnStanding), said as such.
        return "The owners owe " + homeMoney(o.owed()) + " on their homes, " + homeMoney(o.insured()) + " of it insured by the city, at a mean rate of " + ratePerYear(o.bookRate())
                + "; " + behind + ". The homes owned are worth " + homeMoney(o.homeValue()) + " against " + homeMoney(o.owedOnStanding()) + " owed on them, a loan to value of "
                + homeShare(o.loanToValue()) + ".";
    }

    /** The month's stage traders: the owners whose stage moved them on, and what became of the homes they sought. */
    String movingOn(HousingView.Homes h) {
        HousingView.Market m = h.market();
        if (!(m.stageHomes() > 0)) return "No owner's stage moved them on this month.";
        return homeCount(m.stageHomes()) + " homes moved stage with their owners; " + homeCount(m.seeking()) + " sought another door: "
                + homeCount(m.bought()) + " bought one (" + homeCount(m.tradedUp()) + " traded up, " + homeCount(m.tradedDown()) + " down) and "
                + homeCount(m.kept()) + " kept theirs; their sales left the sellers " + homeMoney(m.netTrade()) + ".";
    }

    /** THEIR HOMES' figures: who owns, what a home costs, the years of pay, the month's sales. */
    javafx.scene.layout.GridPane homeCards(HousingView.Homes h) {
        javafx.scene.layout.GridPane row = equalColumns(4, TILE_GAP);
        List<PutBy> figures = homeFigures(h);
        for (int i = 0; i < figures.size(); i++) {
            PutBy p = figures.get(i);
            row.add(Kept.scope(p.label(), () -> statCard(p.label(), p.value(), p.tone(), p.note(), p.info())), i, 0);
        }
        return row;
    }

    /** ...as the panel's figures in one row, with each (i) as the tooltip. */
    private javafx.scene.layout.GridPane homeFigureRow(HousingView.Homes h) {
        List<PanelPieces.Figure> figures = new ArrayList<>();
        for (PutBy p : homeFigures(h)) figures.add(PanelPieces.Figure.of(p.label(), p.value(), p.tone(), p.note()).to(p.info(), null));
        return PanelPieces.figures(figures);
    }

    /** The three stage rows, each a scope: a name and what it says over a bar of the share that own, with a mark at the share that would. */
    private VBox homeStageRows(HousingView.Homes h) {
        VBox rows = Kept.column(2);
        for (HomeStage s : homeStages(h)) rows.getChildren().add(Kept.scope("stage:" + s.name(), () -> homeStageRow(s)));
        return rows;
    }

    private VBox homeStageRow(HomeStage s) {
        Label name = words(s.name(), Palette.SIZE_BODY, Palette.TEXT_BODY);
        name.setMinWidth(SHORT_NAME);
        name.setMinHeight(Region.USE_PREF_SIZE);
        HBox.setHgrow(name, Priority.ALWAYS);
        name.setMaxWidth(Double.MAX_VALUE);
        Label said = Kept.label(stageWords(s));
        said.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        said.setMinWidth(Region.USE_PREF_SIZE);
        said.setAlignment(Pos.CENTER_RIGHT);
        HBox top = Kept.row(10, name, said);
        top.setAlignment(Pos.CENTER_LEFT);
        SegmentBar bar = segmentBar(List.of(Segment.of(s.share(), Palette.PEOPLE)), 1,
                List.of(new Tick(s.wanted(), Palette.TEXT_HEAD, 2, null, stageTip(s))), 0, 10);
        bar.setMinWidth(40);
        return shortRow(top, bar);
    }

    /** THEIR HOMES' stage rows in Wide: a card of its own, with the bar's and the mark's (i). */
    private VBox homeStagesCard(HousingView.Homes h) {
        VBox c = card(6);
        c.getChildren().addAll(cardHead("WHO OWNS, BY STAGE", HOME_STAGES_INFO), homeStageRows(h));
        return c;
    }

    /**
     * The two chips under the figures: who is at the credit ceiling, and who flatshares because one wage won't cover a home - each opens
     * the cell. A chip is a line of its own in the panel (`lines`), and run on across the page in Wide.
     */
    List<javafx.scene.Node> putByChips(HouseholdBalance bal, FamilyModel families, boolean lines) {
        List<javafx.scene.Node> out = new ArrayList<>();
        javafx.scene.layout.Pane chips = lines ? Kept.column(Palette.GAP_TIGHT) : Kept.flow(Palette.GAP, Palette.GAP_TIGHT);
        // Every cell keeps its own books, so this can be said by household rather than by tier:
        // who the bank has stopped lending to, and who has been discharged and is waiting out the year.
        double cutOff = 0, lockedOut = 0;
        Household worst = null;
        for (Household c : bal.cells()) {
            lockedOut += c.households() * c.shutOut();
            if (c.isCutOff()) cutOff += c.households() * (1 - c.shutOut());
            if ((c.isLockedOut() || c.isCutOff()) && c.households() >= .5
                    && (worst == null || c.households() > worst.households())) worst = c;
        }
        if (cutOff + lockedOut >= .5) {
            Household open = worst;
            // Kept (KP7): each chip is a scope of its own, so one that comes or goes shifts nothing.
            final double cut = cutOff, locked = lockedOut;
            chips.getChildren().add(Kept.scope("credit", () -> stepChip(String.format("%s at their credit ceiling · %s discharged ›",
                    formatter.format(Math.round(cut)), formatter.format(Math.round(locked))),
                    () -> toBooks(open == null ? null : gridKey(open)), true, false, null, Palette.SIZE_LABEL)));
        }
        double priced = families == null ? 0 : families.getPricedOutShares();
        if (priced >= .5) {
            int biggest = 0;
            for (PayTier t : PayTier.values()) {
                if (families.get(FamilyStructure.SHARED_ADULTS, t) > families.get(FamilyStructure.SHARED_ADULTS,
                        PayTier.values()[biggest])) biggest = t.ordinal();
            }
            String key = biggest + ":" + FamilyStructure.SHARED_ADULTS.name();
            chips.getChildren().add(Kept.scope("flatshare", () -> stepChip(String.format("%s flatsharing because one wage won't cover a home ›",
                    formatter.format(Math.round(priced))), () -> toBooks(key), true, false, null, Palette.SIZE_LABEL)));
        }
        if (!chips.getChildren().isEmpty()) out.add(chips);
        return out;
    }

    /** The room over the flow bar in a cell's statement: one object (KP2b), set where it is not that already (Pieces.vMargin). */
    private static final javafx.geometry.Insets BAR_ROOM = new javafx.geometry.Insets(8, 0, 0, 0);
    /** How wide a tier column is, and the household's name column: wide enough for a cell and a head at the label's size (UX9; the page is 1,440 across). */
    static final double TIER_COL = 96;
    static final double SHAPE_COL = 244;

    /** The key a matrix grid keeps its columns under, then the count of tiers and the form: one list for each, made once in the grid's life (KP2b). */
    private static final String MATRIX_COLUMNS = "people.matrixColumns";

    /** The pay tiers drawn as columns, by index: those with earners in some family, or with households; every tier when none has (a column of dashes is worse than none). */
    List<Integer> earningTiers(HouseholdAccounts hh, FamilyModel families) {
        List<Integer> out = new ArrayList<>();
        for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
            if (hh.wagePerEarner(families, PayTier.values()[t]) > 0 || hh.getRowHouseholds(t) >= .5) out.add(t);
        }
        if (out.isEmpty()) for (int t = 0; t < HouseholdAccounts.RETIRED; t++) out.add(t);
        return out;
    }

    /** The tiers that have no column or row, said once: "No senior professional, professional or elite earns here", or null when every tier earns. */
    String noEarnersWords(HouseholdAccounts hh, List<Integer> shown) {
        List<String> names = new ArrayList<>();
        for (int t = 0; t < HouseholdAccounts.RETIRED; t++) if (!shown.contains(t)) names.add(hh.getRowLabel(t).toLowerCase());
        if (names.isEmpty()) return null;
        String list = names.size() == 1 ? names.get(0)
                : String.join(", ", names.subList(0, names.size() - 1)) + " or " + names.get(names.size() - 1);
        return "No " + list + " earns here";
    }

    /**
     * How wide the matrix's name column is: in Wide an icon and a shape's whole name; in the panel an icon and its short name
     * (shortShape), so that six tiers keep their columns at the panel's 560 px.
     */
    static final double MATRIX_NAME_WIDE = 190, MATRIX_NAME_PANEL = 104;

    /**
     * The least a tier's column is in the panel (a cell's widest word, "never short", and its room), and what a character of a tier's head takes
     * at the label's size: a head's longest word, whole, sets its column, the six of them together leaving the names theirs at 560 px.
     */
    private static final double PANEL_TIER_LEAST = 62, HEAD_CHAR = 6;

    /** The gap between the matrix's columns, and the height of a cell (px). */
    private static final double MATRIX_GAP = 2, MATRIX_ROW = 21;

    /** The room the matrix's three-way switch takes before its chips wrap: the rest of the line is its heading's. */
    private static final double MATRIX_SWITCH = 300;

    /** The matrix's views in the switch's order. */
    static final String LEFT_VIEW = "Left over", WORTH_VIEW = "Net worth", COVER_VIEW = "Months of cover";

    /** What a cell says of a household that is never short: its month leaves it nothing below nothing, so there is no end to its cover. */
    static final String NEVER_SHORT = "never short";

    /**
     * Which view the matrix shows, including net worth (HHS2). Kept across a month and from one visit to the next, a field of
     * the screen as statementView is: the clock's redraw draws what was chosen, and the switch's chips are made once.
     */
    String matrixView = LEFT_VIEW;

    /** How much of what a household takes in, kept or lacking, the left-over scale's deepest green or red stands for: a month short by half its pay is as red as it goes. */
    static final double LEFT_DEEPEST = .5;

    /** How many months of cover the cover scale takes for a household that is carried a full year; never short is above it. */
    static final double COVER_YEAR = 12;

    /** Where on the cover scale a year of cover stands (0 months is -1, never short +1): below never short, so that a cell short for a year and one never short differ. */
    static final double COVER_YEAR_SHADE = .6;

    /** How much of the verdict's colour the scale lets through over the ground at its faintest and at its deepest (an opacity). */
    static final double WASH_FAINTEST = .2, WASH_DEEPEST = .58;

    /** The scale's places the legend draws, from the deepest red to the deepest green. */
    private static final double[] LEGEND_AT = {-1, -.5, .25, .6, 1};

    /**
     * The left-over scale: where a month that leaves `left` a household taking in `base` (both dollars) stands, -1 the deepest red, +1
     * the deepest green, exactly 0 for a month that leaves exactly nothing. The share of what it takes in, so that a city of $23 wages and
     * one of $621k wages read alike; a household taking in nothing is measured against a dollar.
     */
    static double leftOverShade(double left, double base) {
        if (Math.abs(left) < .005) return 0;
        return Math.max(-1, Math.min(1, left / Math.max(Math.abs(base), 1) / LEFT_DEEPEST));
    }

    /** One scale across tiers. A year's average wages is halfway to the deepest shade, on either side of zero. */
    private double worthShade(double dollars) {
        double scale = Math.max(1, 12 * toDollars(ui.game.getHouseholds().getAverageWage()));
        return dollars / (Math.abs(dollars) + scale);
    }

    private Label worthCell(double worth, String key, String tip) {
        if (Double.isNaN(worth)) return matrixCell(null, 0, null, null, false, "");
        double dollars = toDollars(worth);
        return matrixCell(tightMoney(dollars), worthShade(dollars), key, tip, false, "");
    }

    /** The cover scale: where `months` of cover stands, 0 months the deepest red, a year of it COVER_YEAR_SHADE, never short (infinity) +1. */
    static double coverShade(double months) {
        if (Double.isInfinite(months)) return 1;
        return -1 + (1 + COVER_YEAR_SHADE) * Math.min(1, Math.max(0, months) / COVER_YEAR);
    }

    /**
     * The one function for the matrix's colour: the wash behind a cell at a place on either scale - the verdict's red (Palette.BAD) below
     * nothing and its green (Palette.GOOD) above, the deeper the further from the middle; nothing at all at the middle is a faint grey.
     */
    static String matrixWash(double at) {
        if (at == 0) return "rgba(255,255,255,0.05)";
        javafx.scene.paint.Color verdict = javafx.scene.paint.Color.web(at < 0 ? Palette.BAD : Palette.GOOD);
        double opacity = WASH_FAINTEST + (WASH_DEEPEST - WASH_FAINTEST) * Math.min(1, Math.abs(at));
        return String.format(java.util.Locale.ROOT, "rgba(%d,%d,%d,%.2f)", Math.round(verdict.getRed() * 255),
                Math.round(verdict.getGreen() * 255), Math.round(verdict.getBlue() * 255), opacity);
    }

    /**
     * A cell's months of cover in words: "never short", "0.4 mo" to a decimal under ten months, "12 mo" from ten, "3 mo" where the
     * decimal is a nought; null for NaN, a cell nobody lives in, which is blank.
     */
    static String coverWords(double months) {
        if (Double.isNaN(months)) return null;
        if (Double.isInfinite(months)) return NEVER_SHORT;
        if (months >= 1000) return ">999 mo";
        if (months >= 10) return Math.round(months) + " mo";
        String one = String.format(java.util.Locale.ROOT, "%.1f", months);
        if (months > 0 && one.equals("0.0")) return "<0.1 mo";
        return (one.endsWith(".0") ? one.substring(0, one.length() - 2) : one) + " mo";
    }

    /** The matrix's columns: the household's name, then the tiers shown, each at its width (made once for each set of widths in a grid's life, KP2b). */
    private static List<javafx.scene.layout.ColumnConstraints> matrixColumns(double name, double[] tiers) {
        List<javafx.scene.layout.ColumnConstraints> columns = new ArrayList<>();
        javafx.scene.layout.ColumnConstraints nameCol = new javafx.scene.layout.ColumnConstraints(name);
        nameCol.setHalignment(javafx.geometry.HPos.LEFT);
        columns.add(nameCol);
        for (double tier : tiers) {
            javafx.scene.layout.ColumnConstraints spec = new javafx.scene.layout.ColumnConstraints(tier);
            spec.setHalignment(javafx.geometry.HPos.RIGHT);
            columns.add(spec);
        }
        return List.copyOf(columns);
    }

    /** The pay tiers drawn as columns, by index: those with earners or households, and any a retired household retired from (no household is left without its cell). */
    private List<Integer> matrixTiers(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        List<Integer> out = new ArrayList<>(earningTiers(hh, families));
        for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
            if (out.contains(t)) continue;
            for (FamilyStructure shape : FamilyStructure.values()) {
                if (!shape.isRetired()) continue;
                Household c = bal.cell(shape, PayTier.values()[t]);
                if (c != null && c.households() >= .5) {
                    out.add(t);
                    break;
                }
            }
        }
        java.util.Collections.sort(out);
        return out;
    }

    /** The matrix's heading (i): what a cell is, and what the three views say. */
    private static final String MATRIX_INFO = "Every cell is one kind of household - a family shape at a pay tier, in a stage of adult life - and what its month "
            + "leaves it after the tax, the rent, the fees and the shopping: red where it ends short, green where something is left, deeper the more of its pay. "
            + "Left over estimates shopping at the city's rate per head and includes the cell's latest food help. "
            + "Net worth counts savings and financial holdings less card and student debt. Every household is the tier average. "
            + "Months of cover says how long what it has put by carries that shortfall. A click on a cell opens that household's books.";

    /**
     * Everyone's month (UX20, mockup 11): the page's body in both forms. Every family shape down the side in two bands, young adults and
     * established; the pay tiers across, each head its icon, its name and its wage; each cell the month's left over (or its months of
     * cover) on the one scale, blank where nobody lives; an "every household" row that foots the columns. Under it the retired by the tier
     * they retired from, then the people outside the families, a tile each. A click on a cell opens that household's books, a click on a
     * head the tier's.
     */
    VBox householdMatrix(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        boolean narrow = narrow();
        List<Integer> tiers = matrixTiers(hh, bal, families);
        double nameWidth = narrow ? MATRIX_NAME_PANEL : MATRIX_NAME_WIDE;
        // Give long heads their minimum first, then share the full panel. In Wide the books need the remaining room.
        double[] tierWidths = new double[tiers.size()];
        double used = nameWidth + MATRIX_GAP * tiers.size();
        for (int i = 0; i < tierWidths.length; i++) {
            int longest = 0;
            for (String word : hh.getRowLabel(tiers.get(i)).split(" ")) longest = Math.max(longest, word.length());
            tierWidths[i] = narrow ? Math.max(PANEL_TIER_LEAST, Math.ceil(longest * HEAD_CHAR) + 6) : TIER_COL;
            used += tierWidths[i];
        }
        if (narrow && tierWidths.length > 0) {
            int extra = (int) Math.max(0, PanelPieces.WIDE - used);
            for (int i = 0; i < tierWidths.length; i++) tierWidths[i] += extra / tierWidths.length + (i < extra % tierWidths.length ? 1 : 0);
        }
        double width = nameWidth + MATRIX_GAP * tiers.size();
        for (double w : tierWidths) width += w;
        int span = tiers.size() + 1;

        // Kept (KP7): the grid hands back its column constraints on being handed back, and takes them again here as the one list made once for
        // this count and form. Each row is a scope keyed by what it is, each cell inside it keyed by its tier.
        javafx.scene.layout.GridPane grid = Kept.grid();
        grid.setHgap(MATRIX_GAP);
        grid.setVgap(MATRIX_GAP);
        @SuppressWarnings("unchecked")
        List<javafx.scene.layout.ColumnConstraints> columns = (List<javafx.scene.layout.ColumnConstraints>) grid.getProperties()
                .computeIfAbsent(MATRIX_COLUMNS + (narrow ? "p" : "w") + java.util.Arrays.toString(tierWidths), k -> matrixColumns(nameWidth, tierWidths));
        Kept.columns(grid).addAll(columns);

        Kept.scope("head", () -> {
            for (int c = 0; c < tiers.size(); c++) {
                final int tier = tiers.get(c);
                grid.add(Kept.scope(tier, () -> tierHead(hh, families, tier, narrow)), c + 1, 0);
            }
        });

        int line = 1;
        for (AdultStage stage : AdultStage.values()) {
            boolean stageHeaded = false;
            for (FamilyStructure shape : FamilyStructure.values()) {
                if (shape.isRetired() || !stage.forms(shape)) continue;
                // A shape nobody of this stage lives in is not a row worth a line.
                boolean lived = false;
                for (int t = 0; t < HouseholdAccounts.RETIRED; t++) {
                    if (hh.statementFor(families, shape, PayTier.values()[t], stage).households() >= .5) lived = true;
                }
                if (!lived) continue;
                if (!stageHeaded) {
                    line = bandRow(grid, "stage:" + stage, stage.getLabel(), stage.getAges(), STAGE_INFO, span, line);
                    stageHeaded = true;
                }
                final int at = line;
                Kept.scope("shape:" + shape.name() + ":" + stage, () -> {
                    grid.add(shapeName(shape, narrow), 0, at);
                    for (int c = 0; c < tiers.size(); c++) {
                        final int tier = tiers.get(c);
                        grid.add(Kept.scope(tier, () -> familyCell(hh, bal, families, shape, tier, stage)), c + 1, at);
                    }
                });
                line++;
            }
        }

        // EVERY HOUSEHOLD, on the line under the bands: the average of the column above it, the household nobody lives in and the figure the
        // old page led with, ringed under where the tier is going short.
        final int footAt = line;
        Kept.scope("foot", () -> {
            grid.add(matrixName(Icons.POPULATION, "Every household", Palette.TEXT_HEAD, null), 0, footAt);
            for (int c = 0; c < tiers.size(); c++) {
                final int tier = tiers.get(c);
                grid.add(Kept.scope(tier, () -> footCell(hh, bal, families, tier)), c + 1, footAt);
            }
        });
        line++;

        // THE RETIRED, by the tier they retired from: the same columns, the same scale.
        boolean retiredHeaded = false;
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            boolean lived = false;
            for (int t : tiers) {
                Household c = bal.cell(shape, PayTier.values()[t]);
                if (c != null && c.households() >= .5) lived = true;
            }
            if (!lived) continue;
            if (!retiredHeaded) {
                line = bandRow(grid, "retired", "The retired", "by the tier they retired from · a pension of "
                        + tightMoney(toDollars(hh.getPensionPerSenior())) + " a head", BELOW_THE_RULE, span, line);
                retiredHeaded = true;
            }
            final int at = line;
            Kept.scope("retired:" + shape.name(), () -> {
                grid.add(shapeName(shape, narrow), 0, at);
                for (int c = 0; c < tiers.size(); c++) {
                    final int tier = tiers.get(c);
                    grid.add(Kept.scope(tier, () -> retiredCell(hh, bal, families, shape, tier)), c + 1, at);
                }
            });
            line++;
        }

        VBox box = Kept.column(MATRIX_GAP + 4);
        box.getChildren().add(Kept.scope("matrix head", this::matrixHead));
        box.getChildren().add(Kept.scope("legend", this::matrixLegend));
        String missing = noEarnersWords(hh, tiers);
        if (missing != null) box.getChildren().add(Kept.scope("no earners", () -> PanelPieces.note(missing, Palette.TEXT_MUTED)));
        box.getChildren().add(grid);

        // OUTSIDE THE FAMILIES: no tier and no wage, so no columns - a tile each, in a row (or rows) of their own.
        List<Other> outside = new ArrayList<>();
        for (Other o : others(hh, bal, families)) if ("outside".equals(o.section())) outside.add(o);
        if (!outside.isEmpty()) {
            box.getChildren().add(Kept.scope("outside head", () -> bandHead("Outside the families",
                    "no tier, no wage" + (COVER_VIEW.equals(matrixView) ? " · showing their month left over" : ""), BELOW_THE_RULE)));
            box.getChildren().add(Kept.scope("outside", () -> outsideTiles(outside)));
        }
        box.getChildren().add(Kept.scope("click", () -> words("A click on a cell opens that household's books. Every cell is one kind of household, nothing folded away.",
                Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        Pieces.prefSize(box, width, Region.USE_COMPUTED_SIZE);
        box.setMaxWidth(width);
        box.setStyle("-fx-padding: 2 0 8 0;");
        return box;
    }

    /** What an adult stage's band says (i): each keeps its own households and books. */
    private static final String STAGE_INFO = "Each adult stage keeps its own households and books. The columns are their pay tiers; click a cell for that stage's month and wealth.";

    /** The matrix's heading with one switch for all three views. */
    private HBox matrixHead() {
        javafx.scene.layout.FlowPane view = chipStrip(new String[] {LEFT_VIEW, WORTH_VIEW, COVER_VIEW}, matrixView,
                Palette.SIZE_LABEL, name -> {
                    matrixView = name;
                    showHouseholdMenu();
                });
        view.setAlignment(Pos.CENTER_RIGHT);
        view.setPrefWrapLength(MATRIX_SWITCH);
        view.setMinWidth(Region.USE_PREF_SIZE);
        return sectionHead("EVERYONE'S MONTH", MATRIX_INFO, view);
    }

    /** The scale's key under the heading: its two ends in words and its steps in colour, from the one function. */
    private HBox matrixLegend() {
        HBox legend = Kept.row(3);
        legend.setAlignment(Pos.CENTER_LEFT);
        boolean worth = WORTH_VIEW.equals(matrixView);
        Label low = hint(worth ? "in debt" : COVER_VIEW.equals(matrixView) ? "0 months" : "short");
        low.setMinWidth(Region.USE_PREF_SIZE);
        legend.getChildren().add(low);
        for (double at : LEGEND_AT) {
            Region swatch = Kept.region();
            swatch.setMinWidth(22);
            swatch.setMinHeight(10);
            Pieces.prefSize(swatch, 22, 10);
            swatch.setStyle("-fx-background-color: " + matrixWash(at) + "; -fx-background-radius: 2;");
            legend.getChildren().add(swatch);
        }
        Label high = hint(worth ? "ahead   ·  " : COVER_VIEW.equals(matrixView) ? NEVER_SHORT : "left over");
        high.setMinWidth(Region.USE_PREF_SIZE);
        legend.getChildren().add(high);
        Label what = hint(worth ? "savings and investments less card and student debt" : COVER_VIEW.equals(matrixView) ? "how long what a household has put by carries its shortfall" : "one household's month, deeper the more of its pay");
        what.setWrapText(true);
        what.setMinWidth(0);
        HBox.setHgrow(what, Priority.ALWAYS);
        legend.getChildren().add(what);
        return legend;
    }

    /** A band's head: its name in small capitals, what it holds in quiet words, and the (i) that says who is in it. */
    private HBox bandHead(String caption, String note, String info) {
        Label head = Kept.label(caption.toUpperCase());
        head.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        head.setMinWidth(Region.USE_PREF_SIZE);
        Label said = Kept.label(note);
        said.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        said.setWrapText(true);
        said.setMinWidth(0);
        HBox.setHgrow(said, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP_TIGHT, head, said, infoButton(info, false));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setStyle("-fx-padding: 8 0 2 0; -fx-border-color: " + Palette.EDGE + " transparent transparent transparent; -fx-border-width: 1 0 0 0;");
        return row;
    }

    /** A band's head as a line of the grid, across every column; the next line's number. */
    private int bandRow(javafx.scene.layout.GridPane grid, String key, String caption, String note, String info, int span, int line) {
        Kept.scope(key, () -> {
            HBox row = bandHead(caption, note, info);
            grid.add(row, 0, line);
            javafx.scene.layout.GridPane.setColumnSpan(row, span);
        });
        return line + 1;
    }

    /** A row's name: its icon and its words, whole (the column is made to take them). */
    private HBox matrixName(String icon, String text, String tone, String tip) {
        Label name = Kept.label(text);
        name.setStyle(Palette.words(Palette.SIZE_LABEL, tone));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(4, Pieces.icon(icon, Palette.TEXT_LABEL, 12), name);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(MATRIX_ROW);
        if (tip != null) Kept.tip(row, tip, 300);
        return row;
    }

    /** A family shape's row name: its icon (Icons.ofShape) and its name, whole in Wide and short in the panel (shortShape), the whole one in its tooltip. */
    static String matrixShape(FamilyStructure shape) {
        return switch (shape) {
            case COUPLE -> "Couple";
            case SINGLE_PARENT -> "Single parent";
            case COUPLE_BABY -> "With a baby";
            case COUPLE_CHILD -> "With a child";
            case COUPLE_TEEN -> "With a teen";
            case COUPLE_BABY_CHILD -> "Baby and child";
            case COUPLE_CHILD_TEEN -> "Child and teen";
            case COUPLE_TWO_CHILDREN -> "Two children";
            case SENIOR_ALONE -> "Senior alone";
            case ELDER_ALONE -> "Elder alone";
            case SHARED_ADULTS -> "Five sharing";
            default -> shape.getLabel();
        };
    }

    private HBox shapeName(FamilyStructure shape, boolean narrow) {
        return matrixName(Icons.ofShape(shape), narrow ? matrixShape(shape) : shape.getLabel(), Palette.TEXT_BODY, shape.getLabel());
    }

    /**
     * One cell of the matrix: its words on the wash of its place on the scale, clickable to its books where it has a key and ringed when
     * those are the books on show; blank, with no wash and no click, where `text` is null (no household of that kind lives here). A
     * figure is in the figures' face, a word ("never short") in the words'; `more` is the cell's own style after the rest.
     */
    private Label matrixCell(String text, double at, String key, String tip, boolean word, String more) {
        Label cell = Kept.label(text == null ? "" : text);
        cell.setMaxWidth(Double.MAX_VALUE);
        cell.setAlignment(Pos.CENTER_RIGHT);
        cell.setMinHeight(MATRIX_ROW);
        cell.setPrefHeight(MATRIX_ROW);
        cell.setMaxHeight(MATRIX_ROW);
        if (text == null) {
            cell.setStyle("-fx-padding: 2 3 2 3;" + more);
            return cell;
        }
        String tone = at == 0 ? Palette.TEXT_MUTED : Palette.TEXT_HEAD;
        cell.setStyle((word ? Palette.words(Palette.SIZE_LABEL, tone) : Palette.figureRegular(Palette.SIZE_LABEL, tone))
                + " -fx-padding: 2 3 2 3; -fx-background-radius: " + Palette.RADIUS_TIGHT + ";"
                + " -fx-background-color: " + matrixWash(at) + ";"
                + (key != null ? " -fx-cursor: hand;" : "")
                + (key != null && key.equals(shownCell) ? " -fx-border-color: " + Palette.ACCENT + "; -fx-border-radius: " + Palette.RADIUS_TIGHT + ";" : "")
                + more);
        if (tip != null) Kept.tip(cell, tip, 300);
        if (key != null) Kept.give(cell.onMouseClickedProperty(), e -> toggleCell(key));
        return cell;
    }

    /** A family cell: what one household of that shape, tier and stage has left (or its months of cover); blank where none lives there. */
    private Label familyCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, FamilyStructure shape, int tierIndex, AdultStage stage) {
        PayTier tier = PayTier.values()[tierIndex];
        HouseholdAccounts.Statement s = hh.statementFor(families, shape, tier, stage);
        if (s.households() < .5) return matrixCell(null, 0, null, null, false, "");
        String tip = shape.getLabel() + ", " + hh.getRowLabel(tierIndex) + ", " + stage.getLabel() + " " + stage.getAges()
                + "\n" + formatter.format(Math.round(s.households())) + " of them\nclick for the month";
        String key = tierIndex + ":" + shape.name() + stage.keySuffix();
        if (WORTH_VIEW.equals(matrixView)) return worthCell(HouseholdBooks.worthOf(bal, bal.cell(shape, tier, stage)), key, tip);
        if (COVER_VIEW.equals(matrixView)) {
            double months = bal.monthsOfCover(families, hh, shape, tier, stage);
            String words = coverWords(months);
            return matrixCell(words, coverShade(months), key, tip, NEVER_SHORT.equals(words), "");
        }
        double left = toDollars(s.left());
        return matrixCell(tightMoney(left), leftOverShade(left, toDollars(s.income())), key, tip, false, "");
    }

    /** A retired cell: what the pension leaves one household that retired from this tier (or its months of cover); blank where none did. */
    private Label retiredCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, FamilyStructure shape, int tierIndex) {
        PayTier tier = PayTier.values()[tierIndex];
        Household own = bal.cell(shape, tier);
        if (own == null || own.households() < .5) return matrixCell(null, 0, null, null, false, "");
        // One statement for both views (REV-UX20): monthsOfCover() divides by the same cellStatement() this prints.
        HouseholdAccounts.Statement s = hh.cellStatement(families, shape, tier);
        String key = "OUT:" + own.key();
        String tip = otherTip(own);
        if (WORTH_VIEW.equals(matrixView)) return worthCell(HouseholdBooks.worthOf(bal, own), key, tip);
        if (COVER_VIEW.equals(matrixView)) {
            double months = bal.monthsOfCover(families, hh, shape, tier);
            String words = coverWords(months);
            return matrixCell(words, coverShade(months), key, tip, NEVER_SHORT.equals(words), "");
        }
        double left = toDollars(s.left());
        return matrixCell(tightMoney(left), leftOverShade(left, toDollars(s.income())), key, tip, false, "");
    }

    /**
     * The foot of a tier's column, "every household of that tier": one household of it, the model's rows (HouseholdAccounts.getRowLeftOverPerHousehold,
     * the tier's flow's left over a household, against what its wages were), ringed under where the tier is going short. The cover view has no cell for
     * "every household" (its stages and its shapes are not one cell), so it says nothing there.
     */
    private Label footCell(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families, int tierIndex) {
        if (WORTH_VIEW.equals(matrixView)) return worthCell(HouseholdBooks.meanWorth(bal, PayTier.values()[tierIndex]), null,
                "Mean net worth of the working households in this tier");
        double homes = hh.getRowHouseholds(tierIndex);
        // A tier nobody earns in (its column is there for the retired) has no household to foot: blank, as its head says "no earners", never "$0".
        if (COVER_VIEW.equals(matrixView) || homes < .5 || hh.wagePerEarner(families, PayTier.values()[tierIndex]) <= 0) return matrixCell(null, 0, null, null, false, "");
        double left = toDollars(hh.getRowLeftOverPerHousehold(tierIndex));
        return matrixCell(tightMoney(left), leftOverShade(left, toDollars(hh.getRowWages(tierIndex)) / homes), null,
                hh.getRowLabel(tierIndex) + ": every household of the tier",
                false, bal.isGoingShort(tierIndex) ? " -fx-border-color: " + Palette.ALERT_EDGE + "; -fx-border-width: 0 0 2 0;" : "");
    }

    /**
     * A tier's head over its column: its icon (Icons.ofTier), its name, and under it what one earner of the tier was paid. A click on it
     * opens the tier's books (UX20), the head's underline the cell's ring; a tier nobody lives in opens nothing.
     */
    private VBox tierHead(HouseholdAccounts hh, FamilyModel families, int t, boolean narrow) {
        Label head = gridCell(hh.getRowLabel(t), Palette.TEXT_LABEL, Palette.SIZE_LABEL, true);
        head.setWrapText(true);
        // A wrapped label aligns its box, not its lines: the text inside runs right with it.
        head.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
        double paid = hh.wagePerEarner(families, PayTier.values()[t]);
        Label wage = gridCell(paid > 0 ? tightMoney(toDollars(paid)) + (narrow ? "" : " a wage") : "no earners",
                Palette.TEXT_MUTED, Palette.SIZE_LABEL, true);
        VBox heads = Kept.column(0, Pieces.icon(Icons.ofTier(PayTier.values()[t]), Palette.TEXT_LABEL, 14), head, wage);
        heads.setAlignment(Pos.BOTTOM_RIGHT);
        String key = TIER_KEY + t;
        boolean opens = hh.getRowHouseholds(t) >= .5;
        heads.setStyle("-fx-cursor: " + (opens ? "hand" : "default") + "; -fx-border-width: 0 0 2 0; -fx-border-color: "
                + (opens && key.equals(shownCell) ? Palette.ACCENT : "transparent") + ";");
        if (opens) {
            Kept.tip(heads, hh.getRowLabel(t) + ": every household of the tier\nclick for the month", 300);
            Kept.give(heads.onMouseClickedProperty(), e -> toggleCell(key));
        }
        return heads;
    }

    /** The people outside the families as tiles, a few across: each its icon and name, how many of them, and the month one of them is left. */
    private javafx.scene.Node outsideTiles(List<Other> outside) {
        int across = narrow() ? 3 : 5;
        javafx.scene.layout.GridPane tiles = equalColumns(across, 6);
        for (int i = 0; i < outside.size(); i++) {
            Other o = outside.get(i);
            tiles.add(Kept.scope("OUT:" + o.own().key(), () -> outsideTile(o)), i % across, i / across);
        }
        return tiles;
    }

    /** One outside tile: tinted by the same scale, against a full basket as the verdict measures them, and opening what its old row opened. */
    private VBox outsideTile(Other o) {
        Household own = o.own();
        boolean worth = WORTH_VIEW.equals(matrixView);
        double shown = worth ? toDollars(HouseholdBooks.worthOf(ui.game.getHouseholdBalance(), own)) : o.perHousehold();
        double base = Math.max(toDollars(own.subsistence()), Math.max(toDollars(own.disposable()), 1));
        double at = worth ? worthShade(shown) : leftOverShade(shown, base);
        String key = "OUT:" + own.key();
        // Every word of a tile is the ink the scale's wash is read in (a verdict's colour on a verdict's wash would not read); a tile that is cut off or hungry is the wash's red.
        String ink = at == 0 ? Palette.TEXT_BODY : Palette.TEXT_HEAD;

        Label name = Kept.label(o.label(), Pieces.icon(outsideIcon(own), ink, 12));
        name.setStyle(Palette.words(Palette.SIZE_LABEL, ink));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMaxWidth(Double.MAX_VALUE);
        Label many = Kept.label(ofThem(own.households()));
        many.setStyle(Palette.words(Palette.SIZE_LABEL, ink));
        many.setMinWidth(Region.USE_PREF_SIZE);
        Label figure = Kept.label(tightMoney(shown));
        figure.setStyle(Palette.figure(Palette.SIZE_LABEL, ink));
        figure.setMinWidth(Region.USE_PREF_SIZE);

        VBox tile = Kept.column(2, name, many, figure);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setMinWidth(0);
        tile.setStyle("-fx-padding: 5 7 5 7; -fx-cursor: hand; -fx-background-radius: " + Palette.RADIUS_TIGHT + ";"
                + " -fx-background-color: " + matrixWash(at) + ";"
                + (key.equals(shownCell) ? " -fx-border-color: " + Palette.ACCENT + "; -fx-border-radius: " + Palette.RADIUS_TIGHT + ";" : ""));
        Kept.tip(tile, otherTip(own), 300);
        Kept.give(tile.onMouseClickedProperty(), e -> toggleCell(key));
        return tile;
    }

    /** The icon of a household outside the families: the out of work the worker's, the students the school's, the orphans the child's, the prison the guard's, the owners the banknote. */
    private static String outsideIcon(Household own) {
        if (own instanceof UnemployedHousehold) return Icons.STAFF;
        if (own instanceof StudentHousehold) return Icons.EDUCATION;
        if (own instanceof OrphanHousehold) return Icons.CHILD;
        if (own instanceof PrisonerHousehold) return Icons.SAFETY;
        return Icons.BANKNOTE;
    }

    /** The section captions' (i): who is below the rule, and what their one cell says. */
    static final String BELOW_THE_RULE = "Below the rule: the retired, on a pension and no wage; the out of work, "
            + "on EI for twelve months and then on what they saved and what the bank will lend; students, on a "
            + "grant, their savings and a student loan that never runs out; the orphans, who have nothing; "
            + "the prison, which feeds its own; and the owner families, one for each listed company (never more than one adult in "
            + Math.round(1 / OwnerHousehold.OWNER_ADULT_SHARE) + "), on its "
            + "dividends and what they sell of its shares. None of them has a pay tier, so none of them has a row of six. "
            + "The retired's one cell is what their pension leaves after the rent, the fees and the shop a head, "
            + "worked out as a family's cell is; everybody else's is what a month leaves them against a full "
            + "basket. Green when something is left, grey when exactly nothing is, amber when only their savings "
            + "or a loan cover the gap, red when they could not buy a basket at all.";

    /**
     * One row below the rule: the section it is under (its key and its caption), the ledger, and what a month leaves one household of it,
     * in dollars. The grid draws them as rows of one wide cell and the panel as rows of its own (UX9); both read this list.
     */
    record Other(String section, String caption, String label, Household own, double perHousehold) { }

    /**
     * The retired, the out of work, the students, the orphans, the prison and
     * the owner families, as rows of the same matrix.
     *
     * Both kinds are drawn from the same two things - a Household ledger and
     * what a month leaves it - so neither can drift from the other. The retired
     * reach their figure through HouseholdAccounts.statementFor(), because a
     * pension and a rent make a statement; everybody else reaches it through
     * their own books, because they have no shape to derive one from.
     */
    List<Other> others(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        List<Other> out = new ArrayList<>();
        if (bal == null) return out;

        /* ------------------------------ the retired ------------------------------ */
        String retired = "the retired · no tier, and a pension of " + tightMoney(toDollars(hh.getPensionPerSenior())) + " a head";
        for (FamilyStructure shape : FamilyStructure.values()) {
            if (!shape.isRetired()) continue;
            HouseholdAccounts.Statement s = hh.statementFor(families, shape, PayTier.values()[0]);
            if (s.households() < .5) continue;
            // A row a former tier (HS1): the shape's statement - one pension a head - on each tier's own ledger and count.
            for (Household cell : bal.cells(shape)) {
                if (cell.households() < .5) continue;
                out.add(new Other("retired", retired, cell.label(), cell, toDollars(rowLeft(cell))));
            }
        }

        /* ------------------------ and outside the families ------------------------ */
        List<Household> rest = new ArrayList<>();
        for (UnemployedHousehold.Status st : UnemployedHousehold.Status.values()) {
            rest.add(bal.unemployed(st));
        }
        rest.add(bal.students());
        for (AgeBand b : AgeBand.values()) if (bal.orphans(b) != null) rest.add(bal.orphans(b));
        // The prisoners kept their own books from the day they were built and
        // no grid ever listed them. Out of the labour force, debts frozen.
        if (bal.prisoners() != null) rest.add(bal.prisoners());
        // The owner families (BO1-S): no wage and no tier, their month the dividends; measured against a basket as the rest are.
        rest.add(bal.owners());

        for (Household own : rest) {
            if (own == null || own.households() < .5) continue;
            /*
             * MEASURED AGAINST A FULL BASKET rather than against what they ate.
             * Orphans have no income, no bills and nothing put by: their month
             * nets to exactly zero, and a column of zeroes would paint starving
             * babies the same colour as a household that broke even. What they
             * are short of is the FOOD.
             *
             * THE BASKET IS subsistence() (0.7.27). It read want(), which is
             * what a household with savings would like to spend - one person
             * on EI wanted $5,936 against a $399 basket - and is how the
             * students reached -$29,448 in Jerus's city.
             */
            out.add(new Other("outside", "outside the families · no tier, and no wage to have one", own.label(), own,
                    toDollars(leftAgainstBasket(own))));
        }
        return out;
    }

    /** What hovering a row below the rule says. */
    private String otherTip(Household own) {
        return own.label()
                + "\n" + people(own.households()) + " of them"
                + (own.shape() != null && own.shape().isRetired()
                        ? "\nwhat the pension leaves one of them, after the rent, the fees and the shop a head"
                        : "\nwhat a month leaves one of them, against a full basket")
                + "\nclick for the month";
    }

    /** A cell clicked: its books open, or close when they are the ones open; the page is drawn again and brings them into view. */
    private void toggleCell(String key) {
        openCell = key.equals(openCell) ? "" : key;
        revealOpened = !openCell.isEmpty();
        showHouseholdMenu();
    }

    /** What "N of them" says of a row's households. */
    private static String ofThem(double homes) { return shortNumber(homes) + " of them"; }

    /**
     * What a full basket would have been, what they planned to spend, and
     * where the difference came from. In money, the household's plan: since
     * 0.7.43 the plan no longer reaches the grocer - what a household ate is
     * the baskets it was handed at the sale (groceriesGot(), WHO GOES SHORT,
     * AND WHY) - so the line under the basket says the plan, not the eating.
     *
     * SHARED BY BOTH PANELS since the families asked for it too. Every cell in
     * the game carries this - `want`, `planned`, `unfunded`, `drawn`,
     * `borrowed`, `banked` - written by the month as it happened rather than
     * derived afterwards from a shape and a tier, and until now only the
     * families' statement was drawn at all and it did not include any of it.
     * A household that ate its full basket out of its savings and one that ate
     * two thirds of it looked identical.
     */
    VBox basketBlock(Household cell, double shopping) {

        VBox block = Kept.column(0);
        drawRows(block, basketRows(cell, shopping), true);
        return block;
    }

    /**
     * The basket's lines as the model has them, in the order the books draw them (HHS1: written once, drawn twice - by basketBlock() in Wide
     * and by the docked books, with their brief names): the full basket, what they wanted to spend, what they planned to, and, where
     * `shopping` is a number (NaN: none), the shops' figure with the note that says what it is. None where there was no plan.
     */
    List<BookRow> basketRows(Household cell, double shopping) {
        List<BookRow> rows = new ArrayList<>();
        double wanted = toDollars(cell.want());
        double spent = toDollars(cell.planned());
        if (wanted <= .5 && spent <= .5) return rows;

        rows.add(headRow("The shopping, and how it was paid for"));

        double basket = toDollars(cell.subsistence());
        rows.add(lineRow("The full basket", FULL_BASKET, tightMoney(basket), Palette.TEXT_MUTED, basket));
        rows.add(lineRow("What they wanted to spend", WANTED, tightMoney(wanted), Palette.TEXT_MUTED, wanted));
        boolean capped = HouseholdBooks.planCapped(cell);
        rows.add(lineRow(capped ? "What they planned to spend, capped at what they could pay for" : "What they planned to spend",
                capped ? CAPPED_PLAN : PLANNED, tightMoney(spent),
                HouseholdBooks.planBelowWant(cell) ? Palette.BAD : Palette.GOOD, spent));
        if (!Double.isNaN(shopping)) {
            rows.add(lineRow("Spent at the shops, a head's share of the city's", AT_THE_SHOPS, tightMoney(shopping), null, shopping));
            rows.add(noteRow(PLAN_AND_SHOPS));
        }
        // ...and the treasury's food voucher on it (0.7.45), into its savings at the till.
        double voucher = toDollars(cell.assistance());
        if (voucher >= .005) {
            rows.add(lineRow("Food voucher, a household", "Food voucher", "+" + tightMoney(voucher), Palette.ACCENT, voucher));
        }

        double shortBy = toDollars(cell.unfunded());
        if (shortBy > .5) {
            rows.add(lineRow("Could not fund", "Could not fund", tightMoney(shortBy), Palette.BAD, shortBy));
        }
        // What they got at the sale, the model's record of it (REV-HHS1 4): a plan below the want is not a basket not bought.
        if (cell.groceriesNeed() > 0) {
            rows.add(lineRow("Baskets got at the last sale, of those needed", BASKETS_GOT,
                    String.format(java.util.Locale.ROOT, "%.2f of %.2f", cell.groceriesGot(), cell.groceriesNeed()),
                    HouseholdBooks.groceriesShort(cell) ? Palette.WARN : null));
        }

        double drawn = toDollars(cell.drawn());
        double borrowed = toDollars(cell.borrowed());
        double banked = toDollars(cell.banked());
        if (drawn > .5) {
            rows.add(lineRow("Drawn from savings", "Drawn from savings", tightMoney(drawn), Palette.WARN, drawn));
        }
        if (borrowed > .5) {
            rows.add(lineRow("Borrowed", "Borrowed", tightMoney(borrowed), Palette.BAD, borrowed));
        }
        if (banked > .5) {
            rows.add(lineRow("Put by", "Put into savings", tightMoney(banked), Palette.GOOD, banked));
        }
        return rows;
    }

    /**
     * A list of rows drawn in the old blocks' way (HHS1), call for call as each block drew its own before the rows were a list: a head by
     * panelBlockHead() (the basket's by its own label, `basket`), a line by statementLine(), a total by statementTotal(), a note by note().
     */
    private void drawRows(VBox into, List<BookRow> rows, boolean basket) {
        for (BookRow r : rows) {
            switch (r.kind()) {
                case HEAD -> {
                    if (basket) {
                        Label head = Kept.label(r.label());
                        head.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL)
                                + " -fx-padding: 10 0 2 0;");
                        into.getChildren().add(head);
                    } else {
                        into.getChildren().add(panelBlockHead(r.label()));
                    }
                }
                case LINE -> into.getChildren().add(statementLine(r.label(), r.figure(), r.tone()));
                case TOTAL -> into.getChildren().add(statementTotal(r.label(), r.figure(), r.tone()));
                case NOTE -> into.getChildren().add(note(r.label()));
            }
        }
    }

    /** A block's head as a row (HHS1). */
    private static BookRow headRow(String text) {
        return new BookRow(BookRow.Kind.HEAD, text, text, "", null, Double.NaN);
    }

    /** A line as a row: its words, its brief name in the docked books, its figure, the figure's tone, and the figure's money (NaN where it is a share or a rate). */
    private static BookRow lineRow(String label, String brief, String figure, String tone, double dollars) {
        return new BookRow(BookRow.Kind.LINE, label, brief, figure, tone, dollars);
    }

    /** A line of a share or a rate: no money to ask whether it is nothing. */
    private static BookRow lineRow(String label, String brief, String figure, String tone) {
        return lineRow(label, brief, figure, tone, Double.NaN);
    }

    /**
     * The money a line of two figures asks whether it is nothing (REV-HHS1 1): its value here, `value`, only when its other figure, `face`
     * (a face, a sum in US dollars), is nothing as well; NaN otherwise, so the line is drawn and never named among the lines of nothing.
     * WHY: US$2 at 0.20 is $0 here, and asked by its value alone the line went into the line of nothing and its US$2 with it.
     */
    private static double nothingIfBoth(double value, double face) {
        return nothing(face) ? value : Double.NaN;
    }

    /** The line a block adds up to, as a row. */
    private static BookRow totalRow(String label, String brief, String figure, String tone, double dollars) {
        return new BookRow(BookRow.Kind.TOTAL, label, brief, figure, tone, dollars);
    }

    /** A note under a block's lines, as a row: the sentence is its label. */
    private static BookRow noteRow(String text) {
        return new BookRow(BookRow.Kind.NOTE, text, text, "", null, Double.NaN);
    }

    /* =====================================================================
       THE MONEY BLOCKS BOTH PANELS SHARE

       Jerus: "i also want a better panel (the financial stuff) thats what i
       mean by more detailed, i want to expand that further, its great, but
       more."

       The month was six lines and the position was four. Everything added
       below was already in the model and had never been drawn: what the bank
       will still lend, what was borrowed and paid off this month, what a
       student loan has left to run, how long savings cover a shortfall, and
       what share of a pay packet each claim on it takes.

       WRITTEN ONCE AND CALLED TWICE on purpose. Two panels that have to agree
       agree because they are the same code, not because somebody kept them in
       step - the rule the rent-units bug taught this codebase.
       ===================================================================== */

    /** The length past which Wide's note is body size (HHS1): at Statement's width it is a paragraph of three lines or more, which is body size and no less. */
    private static final int NOTE_LONG = 200;

    /**
     * A statement's note under a line, in a scope of its own (Kept, KP7): a note that comes and goes in a panel
     * shifts no other label, and the notes are one kind, so any of them may be handed to any.
     */
    private Label note(String text) {
        return Kept.scope("note", () -> {
            if (!narrow()) {
                // UX20 P1: Wide's note keeps Statement's width but is label size (10 px, the books' floor outside the flow), not Statement's 9 px
                // caption; its style set once, to what it stays, so a kept redraw sets none (KeptCheck).
                Label wide = Kept.label(text);
                wide.setWrapText(true);
                wide.setMaxWidth(Statement.STATEMENT - 16);
                wide.setStyle(Palette.words(text.length() > NOTE_LONG ? Palette.SIZE_BODY : Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-padding: 0 0 6 14;");
                return wide;
            }
            // In the panel (UX9) the note is body size and wraps at the books' width: Statement's is a caption, and 3 lines of one is a paragraph.
            Label l = Kept.label(text);
            l.setWrapText(true);
            l.setMinHeight(Region.USE_PREF_SIZE);
            l.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + " -fx-padding: 0 0 6 14;");
            return l;
        });
    }

    /** How wide the open household's books are drawn: Statement's column, or the panel's own width in the panel (UX9). */
    double booksWidth() { return narrow() ? PanelPieces.WIDE : STATEMENT; }

    /** How wide the flow bar is: the books' inside, less their padding. */
    double booksBar() { return narrow() ? PanelPieces.CARD_WIDE : STATEMENT - 28; }

    /** A cost, printed negative - but a cost of nothing reads "$0", never "-$0". */
    String costMoney(double dollars) {
        double a = Math.abs(dollars);
        return a < .005 ? Money.write("0") : a < .5 ? Money.unitPrice(-a / 1000) : tightMoney(-a);
    }

    /** A stake, with enough decimals left on it to still say something. */
    static String stakePct(double share) {
        double p = share * 100;
        if (p >= 1)   return Formats.INSTANCE.percentage(p / 100, "%.1f%%");
        if (p >= .1)  return String.format("%.2f%%", p);
        if (p >= .01) return String.format("%.3f%%", p);
        return String.format("%.4f%%", p);
    }

    /**
     * A share the model gives (HouseholdBooks' shares), as the page says one: a dash for NaN, where there is no whole to be part of.
     * (It was shareOf(part, whole) until REV-HHS1 delta 3, which divided on the screen.)
     *
     * A SHARE THAT ROUNDS TO NOTHING SAYS SO IN WORDS. 1,361 out-of-work
     * households in a city of half a million printed "0% of the city's
     * households", which reads as none of them rather than as very few.
     */
    static String pct(double share) {
        if (!Double.isFinite(share)) return "—";
        double p = share * 100;
        if (p > 0 && p < .05) return "under 1%";
        if (Math.abs(p) < 10)  return Formats.INSTANCE.percentage(p / 100, "%.1f%%");
        return Formats.INSTANCE.percentage(p / 100, "%.0f%%");
    }

    /** A run of months, said the way a person would say it. */
    static String monthsRun(double months) {
        if (!Double.isFinite(months) || months >= 600) return "longer than a lifetime";
        if (months >= 24) return String.format("%.0f years", months / 12);
        if (months < 1)   return "less than a month";
        return String.format("%.0f months", months);
    }

    /** The small heading that divides a statement panel into blocks. */
    Label panelBlockHead(String text) {
        // A kind of its own (Kept, KP7): the panel's heads are one scope, whichever blocks are there.
        return Kept.scope("blockHead", () -> {
            Label head = Kept.label(text);
            head.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL)
                    + " -fx-padding: 12 0 2 0;");
            return head;
        });
    }

    /** How many of them there are, how big each one is, and how much of the city that is, in words (HHS1: the docked books' who-line says the same). */
    String whoWords(HouseholdBalance bal, Household cell) {
        return people(cell.households()) + " of them, "
                + (cell.size() == 1 ? "one person each" : cell.size() + " people each")
                + "  ·  " + pct(HouseholdBooks.householdsShare(bal, cell))
                + " of the city's households, "
                + pct(HouseholdBooks.peopleShare(bal, cell)) + " of its people";
    }

    /** How many of them there are, how big each one is, and how much of the city that is. */
    Label panelWho(HouseholdBalance bal, Household cell) {
        final String words = whoWords(bal, cell);
        return Kept.scope("who", () -> {
            Label many = Kept.label(words);
            many.setWrapText(true);
            many.setMaxWidth(booksWidth() - 28);
            many.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED)
                    + " -fx-padding: 0 0 6 0;");
            return many;
        });
    }

    /**
     * What one of these households HAS, what it OWES, what it OWNS and what
     * all of that leaves it worth.
     *
     * The month above is a flow. This is the stock behind it, and it is the
     * half that decides whether a bad month is survivable: a household short
     * $400 with six months of credit left and one at the ceiling are the same
     * red figure and completely different situations.
     */
    void positionBlock(VBox panel, HouseholdBalance bal, Household own, HouseholdBooks books) {
        drawRows(panel, positionRows(bal, own, books), false);
    }

    /**
     * A student loan's lines, as rows: what is outstanding, what was drawn and repaid this month with the interest on it, and how long it has
     * to run; none without a loan. Wide draws them in the position's block; the docked books in the third column, under their own head
     * (REV-HHS1 delta 2's 3: in the middle column they made an ordinary family's books taller than the frame).
     */
    List<BookRow> studentRows(Household own) {
        List<BookRow> rows = new ArrayList<>();
        if (own.studentDebt() > 0) {
            double student = toDollars(own.studentDebt());
            rows.add(lineRow("Student loan outstanding", "Student loan",
                    costMoney(student), Palette.WARN, student));
            if (own.studentBorrowed() > .005) {
                double drawn = toDollars(own.studentBorrowed());
                rows.add(lineRow("...drawn this month", "Loan drawn", tightMoney(drawn), Palette.WARN, drawn));
            }
            if (own.studentRepaid() > .005) {
                double repaid = toDollars(own.studentRepaid());
                rows.add(lineRow("...repaid this month", "Loan repaid", tightMoney(repaid), Palette.GOOD, repaid));
                // ...and the interest on top of it (2026-09-21), when the
                // treasury charges any: the Schools page's dial.
                if (own.studentInterest() > .005) {
                    double on = toDollars(own.studentInterest());
                    rows.add(lineRow("...and interest on it", "Loan interest", tightMoney(on), Palette.WARN, on));
                }
                rows.add(noteRow("At this month's rate it has "
                        + monthsRun(ui.game.getHouseholdBalance().studentMonthsToRun(own))
                        + " left to run."));
            } else {
                rows.add(noteRow(
                        "Nothing is coming off it: a student loan is only collected out of a wage."));
            }
        }
        return rows;
    }

    /**
     * What one of these households has, owes and owns, as rows (HHS1: written once, drawn twice - by positionBlock() in Wide and by the docked
     * books, with their brief names), each from its getter; what one of them is worth and how long the month's shortfall lasts, the books'
     * (HouseholdBooks.worth(), shortfall(), cover()). REV-HHS1 2: no line is a sum or a difference the screen made.
     */
    List<BookRow> positionRows(HouseholdBalance bal, Household own, HouseholdBooks books) { return positionRows(bal, own, books, false); }

    /**
     * ...and `docked`, the docked books' (REV-HHS1 delta 2's 3): no "Borrowed", which their first column's basket already says, no student
     * loan, which stands in a block of its own (studentRows()), and no holdings in paper or abroad, which stand in theirs (paperRows(),
     * REV-HHS1-c 2).
     */
    List<BookRow> positionRows(HouseholdBalance bal, Household own, HouseholdBooks books, boolean docked) {
        List<BookRow> rows = new ArrayList<>();
        rows.add(headRow("What one of them has"));

        double put = toDollars(own.savings());
        double owe = toDollars(own.debt());

        // (What was put in and what was drawn this month are the basket's lines, banked() and drawn(), each its own: the screen
        // no longer nets them into one "added" or "drawn down", a figure the model does not keep - REV-HHS1 2.)
        rows.add(lineRow("Put by", "Savings", tightMoney(put),
                own.savings() > 0 ? Palette.GOOD : null, put));

        rows.add(lineRow("Owed on their cards", OWED_ON_CARDS, costMoney(owe),
                own.debt() > 0 ? Palette.BAD : null, owe));
        // Two shares, two lines (REV-HHS1 7: one line of both did not fit a docked column at 1280).
        rows.add(lineRow("Households holding a card balance", HOLD_A_CARD,
                String.format("%.2f%%", 100 * own.revolving()), null));
        rows.add(lineRow("Behind on payments", "Behind on payments",
                String.format("%.2f%%", 100 * own.lateShare()), null));
        double minimumDue = toDollars(own.minimumDue());
        rows.add(lineRow("Minimum payment due this month", "Minimum due", costMoney(minimumDue), null, minimumDue));
        double minimumPaid = toDollars(own.minimumPaid());
        rows.add(lineRow("...minimum principal paid", "Minimum paid", tightMoney(minimumPaid), null, minimumPaid));
        double surprise = toDollars(own.emergencyBill());
        rows.add(lineRow("Unexpected bills paid", "Surprise bills", costMoney(surprise), null, surprise));
        if (own.debt() > 0) {
            double interest = toDollars(own.interest());
            rows.add(lineRow(
                    String.format("Interest at %.1f%% a year", own.rate() * 100),
                    String.format("Interest at %.1f%%", own.rate() * 100),
                    costMoney(interest), null, interest));
        }
        if (!docked && own.borrowed() > .005) {
            double borrowed = toDollars(own.borrowed());
            rows.add(lineRow("...borrowed this month", "Borrowed", tightMoney(borrowed), Palette.BAD, borrowed));
        }
        if (own.repaid() > .005) {
            double repaid = toDollars(own.repaid());
            rows.add(lineRow("...paid off this month", "Paid off", tightMoney(repaid), Palette.GOOD, repaid));
        }
        if (own.cardWrittenOff() > .005) {
            double off = toDollars(own.cardWrittenOff());
            rows.add(lineRow("...written off this month", "Written off", tightMoney(off), Palette.BAD, off));
        }

        /*
         * WHAT THE BANK WILL STILL LEND, which is the figure that decides
         * whether a short month is survivable or is the month they stop eating.
         * Read from Household.creditRoom - the same call the month itself
         * makes, so the screen shows the number the model used rather than a
         * second opinion about it.
         */
        double room = toDollars(own.creditRoom(own.disposable()));
        rows.add(lineRow("Room still to borrow", "Could still borrow",
                tightMoney(room), room > .5 ? null : Palette.WARN, room));

        if (!docked) rows.addAll(studentRows(own));

        /*
         * AND WHAT IT OWNS. Shares in the city's companies - bought at
         * offerings out of what was past the cushion, or held since the
         * founding. At the price - the quote on each company's book (EM2: the
         * middle of it, or the last trade held inside a side that stands), or
         * fair value before its first (0.7.12 round 2; the desk's quote until
         * then, and book with no bank). The worth and each stake are the
         * model's (HouseholdBalance.sharesValue(), stakeIn()).
         */
        int held = 0;
        StringBuilder holdings = new StringBuilder();
        StringBuilder names = new StringBuilder();
        for (int c = 0; c < Equity.COMPANIES.length; c++) {
            double stake = bal.stakeIn(own, c);
            if (stake <= 0) continue;
            held++;
            if (holdings.length() > 0) holdings.append(", ");
            holdings.append(Equity.COMPANIES[c]).append(' ').append(stakePct(stake));
            if (names.length() > 0) names.append(", ");
            names.append(Equity.COMPANIES[c]);
        }
        double shares = toDollars(bal.sharesValue(own));
        if (held > 0) {
            rows.add(lineRow(
                    "Shares, at the quote", "Shares",
                    tightMoney(shares), Palette.GOOD, shares));
            double dividends = toDollars(own.dividends());
            rows.add(lineRow("Dividends this month", "Dividends", tightMoney(dividends),
                    own.dividends() > 0 ? Palette.GOOD : null, dividends));
            if (own.sold() > 0) {
                double sold = toDollars(own.sold());
                rows.add(lineRow("Sold to cover the month", "Shares sold", tightMoney(sold), Palette.WARN, sold));
            }
            /*
             * ELEVEN SECTORS AT THE SAME STAKE IS NOT ELEVEN FACTS. A household
             * that bought at every offering owns the same sliver of everything,
             * and the line that listed them printed that sliver eleven times -
             * a wall of "0.0000%", which is the one thing a percentage cannot
             * usefully carry. What it is worth is already on the line above;
             * what this line is for is WHICH companies, so once there are more
             * than a couple of them that is all it says.
             */
            /* Every company with shares out, when a town has not listed them all
             * yet: the same fact, and one line where nine names took two. */
            int listed = 0;
            for (int c = 0; c < Equity.COMPANIES.length; c++)
                if (ui.game.getEquity().getShares(c) > 0) listed++;
            rows.add(noteRow(
                    held >= Equity.COMPANIES.length
                            ? "A slice of every company in the city."
                            : held >= 3 && held >= listed
                                    ? "A slice of every listed company, all " + held + "."
                            : held >= 3
                                    ? "A slice of " + held + " of the city's companies: "
                                            + names + "."
                                    : "Owns " + holdings + "."));
        }

        if (!docked) rows.addAll(paperRows(bal, own));

        /*
         * WHAT ONE OF THEM IS WORTH (REV-HHS1-c 1a: the line went with REV-HHS1 2, which took it for a sum the model does not keep; it keeps
         * financialAssets(), the savings and holdings at their marks): HouseholdBooks.worth(), every debt off, the cards and the student loan.
         * Main's took the cards alone off, and said nothing of the loan.
         */
        double worth = toDollars(books.worth());
        rows.add(totalRow("What one of them is worth, every debt off (the student loan too)", WORTH, tightMoney(worth),
                worth < 0 ? Palette.BAD : Palette.GOOD, worth));

        /*
         * AND HOW LONG THAT LASTS, which is the question a red cell actually raises: the month's shortfall and the months of savings behind
         * it, the books' (shortfall(), cover()): a family's the matrix's own monthsOfCover(), the retired's their matrix cell's, everybody
         * else's against a full basket as the grid measures them (REV-HHS1-c 1b: the note was the families' alone).
         */
        String shortWords = shortNote(books);
        if (shortWords != null) rows.add(noteRow(shortWords));

        if (own.isLockedOut()) {
            rows.add(noteRow(String.format(
                    "%.2f%% of this cell is excluded from card credit after a charge-off. "
                    + "The excluded share returns over a year; neighbours retain their own access.",
                    100 * own.shutOut())));
        } else if (own.isCutOff()) {
            rows.add(noteRow(
                    "At the credit ceiling: what they cannot fund, they go without."));
        } else if (own.isGoingShort()) {
            rows.add(noteRow(
                    "Buying less than they want this month."));
        }
        if (own.evicted() > .5) {
            rows.add(noteRow(people(own.evicted())
                    + " of them lost their home this month: the rent went unpaid, and a "
                    + "quarter of those evicted leave the city rather than stay in it."));
        }
        return rows;
    }

    /** The books' note of a month that leaves them short and the months of savings behind it (positionRows()); null where it does not. */
    static String shortNote(HouseholdBooks books) {
        double shortBy = toDollars(books.shortfall());
        if (!(shortBy > .005) || !Double.isFinite(books.cover())) return null;
        return books.cover() > 0
                ? "Short " + tightMoney(shortBy) + " a month, with " + monthsRun(books.cover()) + " of savings behind it."
                : "Short " + tightMoney(shortBy) + " a month, with nothing put by behind it.";
    }

    /**
     * What one of these households keeps abroad, in the city's paper and in the businesses' bonds, each at this month's value with its face,
     * and what each paid, sent or sold this month (REV-HHS1-c 2): under "What one of them has" in Wide, a block of its own in the docked
     * books, under their shortest column.
     */
    List<BookRow> paperRows(HouseholdBalance bal, Household own) {
        List<BookRow> rows = new ArrayList<>();

        /* ...AND WHAT IT KEEPS ABROAD: the world's paper, bought when the world
         * paid more than the bank. See HouseholdBalance.investAbroad(). */
        double away = 0;
        if (own.abroad() > 0) {
            away = toDollars(bal.abroadValue(own));
            rows.add(lineRow("Kept abroad", "Kept abroad",
                    tightMoney(away)
                            + " (US" + tightMoney(toDollars(own.abroad())) + ")",
                    Palette.GOOD, nothingIfBoth(away, toDollars(own.abroad()))));
            if (own.sentAbroad() > 0) {
                double sent = toDollars(own.sentAbroad());
                rows.add(lineRow("...sent out this month", "Sent abroad", tightMoney(sent), null, sent));
            }
            if (own.broughtHome() > 0) {
                double home = toDollars(own.broughtHome());
                rows.add(lineRow("...brought home this month", "Brought home", tightMoney(home), null, home));
            }
            if (own.foreignInterest() > 0) {
                double earned = toDollars(own.foreignInterest());
                rows.add(lineRow("...interest earned out there", "Interest abroad", tightMoney(earned), Palette.GOOD, earned));
            }
        }

        /* ...AND THE CITY'S OWN PAPER (0.7.1): bought when an issue paid more than
         * the bank, at this month's value - the households' book at the curve
         * over its face. See HouseholdBalance's THE CITY'S PAPER, AT HOME. */
        double bonds = 0;
        if (own.paper() > 0) {
            bonds = toDollars(bal.paperValue(own));
            rows.add(lineRow("The city's own paper", "City paper",
                    tightMoney(bonds) + " (" + tightMoney(toDollars(own.paper()))
                            + " of face)", Palette.GOOD, nothingIfBoth(bonds, toDollars(own.paper()))));
            if (own.paperIncome() > 0) {
                double paid = toDollars(own.paperIncome());
                rows.add(lineRow("...paid on it this month", "Paper paid", tightMoney(paid), Palette.GOOD, paid));
            }
            if (own.paperSold() > 0) {
                double sold = toDollars(own.paperSold());
                rows.add(lineRow("...sold to the bank this month", "Paper sold", tightMoney(sold), Palette.WARN, sold));
            }
        }

        /* ...AND THE BUSINESSES' BONDS (0.7.12): the cell's own, bond by bond
         * since round 2, at this month's value - bought when a bond's return, less
         * what a holder expects to lose, beat the deposit rate. See
         * BondMarket, THE PARTICIPANTS. */
        double corporate = 0;
        if (own.bonds() > 0) {
            corporate = toDollars(bal.bondsValue(own));
            rows.add(lineRow("The businesses' bonds", "Business bonds",
                    tightMoney(corporate) + " (" + tightMoney(toDollars(own.bonds()))
                            + " of face)", Palette.GOOD, nothingIfBoth(corporate, toDollars(own.bonds()))));
            if (own.bondIncome() > 0) {
                double paid = toDollars(own.bondIncome());
                rows.add(lineRow("...paid on them this month", "Bonds paid", tightMoney(paid), Palette.GOOD, paid));
            }
            if (own.bondsSold() > 0) {
                double sold = toDollars(own.bondsSold());
                rows.add(lineRow("...sold on their books this month", "Bonds sold", tightMoney(sold), Palette.WARN, sold));
            }
        }

        return rows;
    }

    /**
     * The same month again, as shares rather than figures.
     *
     * Two households on very different money can be in identical trouble, and
     * the figures do not say so - $400 left on $6,000 and $40 left on $600 read
     * as a tenfold difference and are the same household. The percentages are
     * the comparison the grid above cannot make.
     */
    void ratioBlock(VBox panel, HouseholdBooks books, String billsLabel, String shopLabel) {
        drawRows(panel, ratioRows(books, billsLabel, shopLabel), false);
    }

    /**
     * What the shares' shopping line says: a family's shopping, the statement's; the plan, for the people outside the families and the
     * retired, whose ledger keeps what they planned to spend and no shopping bill (REV-HHS1 delta 2's 2: it said "The shopping takes" of it).
     */
    static final String SHOPPING_TAKES = "The shopping takes", PLAN_TAKES = "Planned spending takes", SHOPPING_SHARE = "Shopping", PLAN_SHARE = "Planned";

    /**
     * The same month as shares, as rows (HHS1: written once, drawn twice - by ratioBlock() in Wide and by the docked books, with their brief
     * names); none where there is no take-home to share. A share has no money to ask whether it is nothing. `takeHome` is the model's, what
     * the shares are of: the statement's take-home (Statement.takeHome()) or the ledger's money to spend. `left` NaN: no "They keep" (the
     * people outside the families, whose ledger keeps no figure for what is left after the plan, REV-HHS1 2).
     */
    List<BookRow> ratioRows(HouseholdBooks books, String billsLabel, String shopLabel) {
        List<BookRow> rows = new ArrayList<>();
        if (toDollars(books.takeHome()) <= .005) return rows;

        rows.add(headRow("Where the money goes"));
        if (toDollars(books.tax()) > .005) {
            rows.add(lineRow("Tax and contributions take", "Tax, of earnings",
                    pct(books.taxShare()) + " of what they earn", Palette.WARN));
        }
        double burden = books.billsShare();
        rows.add(lineRow(billsLabel, billsLabel.startsWith("Rent") ? "Rent" : "Bills",
                pct(burden) + " of take-home",
                burden > .35 ? Palette.BAD : burden > .25 ? Palette.WARN : null));
        if (toDollars(books.fees()) > .005) {
            rows.add(lineRow("Fees and interest take", "Fees and interest",
                    pct(books.feesShare()) + " of take-home", null));
        }
        rows.add(lineRow(shopLabel, PLAN_TAKES.equals(shopLabel) ? PLAN_SHARE : SHOPPING_SHARE,
                pct(books.shoppingShare()) + " of take-home", null));
        if (!Double.isNaN(books.left())) {
            rows.add(lineRow("They keep", "They keep",
                    pct(books.keepShare()) + " of take-home",
                    books.left() < 0 ? Palette.BAD : Palette.GOOD));
        }
        if (books.ledger().debt() > 0) {
            rows.add(lineRow("What they owe is", "Owed, in months",
                    monthsRun(books.monthsOwed()) + " of take-home",
                    Palette.WARN));
        }
        return rows;
    }

    /**
     * One of the people outside the families, and what a month does to them.
     *
     * The families' panel is built from HouseholdAccounts.statementFor(), which
     * derives a month for a shape and a tier. These cells have no tier and no
     * shape - what they have is their OWN ledger, which the month wrote as it
     * happened. The retired come through here too since 2026-09-14: they have a
     * shape and no tier, and a pension is not a wage.
     */
    VBox outsideStatement(HouseholdBalance bal, String cellKey) {

        if (bal == null) return null;
        String want = cellKey.substring(4);
        Household cell = null;
        for (Household c : bal.cells()) if (c.key().equals(want)) { cell = c; break; }
        if (cell == null || cell.households() < .5) return null;

        VBox panel = Kept.column(0);
        panel.setMaxWidth(booksWidth());
        panel.setStyle("-fx-padding: 10 14 12 14;"
                + Palette.block(Palette.PANEL, Palette.ACCENT));

        Label who = Kept.label(cell.label());
        who.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.ACCENT)
                + " -fx-font-weight: bold;");
        panel.getChildren().add(who);
        panel.getChildren().add(panelWho(bal, cell));
        if (cell instanceof RetiredHousehold r) {
            panel.getChildren().add(Kept.scope("half", this::booksSwitch));
            if (!statementView) {
                HouseholdAccounts hh = ui.game.getHouseholds();
                FamilyModel families = ui.game.getFamilies();
                addMonth(panel, cellKey, hh, bal, families, cell, r.formerTier(),
                        hh.cellStatement(families, cell.shape(), r.formerTier()), booksBar(), false);
                return panel;
            }
        }

        /* ------------------------------ the month ------------------------------ */
        double spend = toDollars(cell.disposable());
        double after = toDollars(cell.afterFixed());
        double bills = toDollars(cell.bills());

        panel.getChildren().add(panelBlockHead("The month"));
        panel.getChildren().add(statementLine("Money to spend",
                tightMoney(spend), spend > 0 ? null : Palette.TEXT_SPENT));
        panel.getChildren().add(statementLine("Rent, fees and interest",
                costMoney(bills), bills > .005 ? Palette.WARN : Palette.TEXT_SPENT));
        panel.getChildren().add(statementTotal("Left for the shopping",
                tightMoney(after), after < 0 ? Palette.BAD : null));

        // Kept (KP7): each block is a scope of its own, so one with more lines than last month shifts none of the others'.
        final Household ledger = cell;
        panel.getChildren().add(Kept.scope("basket", () -> basketBlock(ledger, Double.NaN)));
        final HouseholdBooks books = HouseholdBooks.outside(bal, ui.game.getHouseholds(), ui.game.getFamilies(), ledger);
        Kept.scope("position", () -> positionBlock(panel, bal, ledger, books));
        Kept.scope("ratio", () -> ratioBlock(panel, books, "The bills take", PLAN_TAKES));
        return panel;
    }

    /**
     * The open cell's key put away where its households have gone, before a page is drawn: the page is then the one with no cell open, at
     * once. WHY: statementOf() put it away in the middle of the draw, after the page had chosen what to show, so the month the households
     * left drew the quiet card and the next draw the most common household's books (KeptCheck 84, on the merge with UX15).
     */
    private void closeGone(HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        if (!openCell.isEmpty() && !stands(openCell, hh, bal, families)) openCell = "";
    }

    /** Whether the cell under `cellKey` has households now, so books to show: statementOf() draws them where this says so. */
    private static boolean stands(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        if (cellKey.startsWith(TIER_KEY)) {
            int row = tierRowOf(cellKey);
            return row >= 0 && hh.getRowHouseholds(row) >= .5;
        }
        if (cellKey.startsWith("OUT:")) {
            if (bal == null) return false;
            for (Household c : bal.cells()) if (c.key().equals(cellKey.substring(4))) return c.households() >= .5;
            return false;
        }
        FamilyCell at = FamilyCell.of(cellKey);
        return at != null && families != null && bal.cell(at.shape(), at.tier(), at.stage()) != null
                && hh.statementFor(families, at.shape(), at.tier(), at.stage()).households() >= .5;
    }

    /** A cell of the grid as its key names it ("tier:SHAPE" or "tier:SHAPE:STAGE"). */
    private record FamilyCell(int row, FamilyStructure shape, AdultStage stage) {

        PayTier tier() { return PayTier.values()[row]; }

        /** ...null for a key that names none. */
        static FamilyCell of(String cellKey) {
            String[] parts = cellKey.split(":");
            try {
                int row = Integer.parseInt(parts[0]);
                FamilyStructure shape = FamilyStructure.valueOf(parts[1]);
                AdultStage stage = parts.length == 3 ? AdultStage.valueOf(parts[2]) : AdultStage.ESTABLISHED;
                return row < 0 || row >= HouseholdAccounts.RETIRED ? null : new FamilyCell(row, shape, stage);
            } catch (RuntimeException bad) {
                return null;
            }
        }
    }

    /**
     * The month of the cell under `cellKey` (the one open, or the default the page shows with none open), in full; null where it has no households.
     *
     * The detail is one click from anywhere on the grid rather than seven
     * disclosures deep, and it is one panel rather than eleven rows - so the
     * figures behind a cell can be read without losing the grid that made you
     * curious about it.
     */
    VBox statementOf(String cellKey, HouseholdAccounts hh, HouseholdBalance bal, FamilyModel families) {
        if (cellKey.isEmpty()) return null;

        /*
         * EVERYBODY OUTSIDE THE FAMILY MATRIX GETS THE SAME PANEL - the out of
         * work, the students, the orphans, the prison, and since 2026-09-14 the
         * retired as well. They have their own ledgers, which are richer than
         * anything statementFor() can derive.
         */
        if (cellKey.startsWith("OUT:")) return outsideStatement(bal, cellKey);

        // ...and a tier's head opens the tier's own books (UX20): every household of it, from the accounts' rows.
        if (cellKey.startsWith(TIER_KEY)) return tierBooks(cellKey, hh);

        FamilyCell at = FamilyCell.of(cellKey);
        if (at == null || families == null) return null;
        int tierIndex = at.row();
        FamilyStructure shape = at.shape();
        AdultStage stage = at.stage();
        PayTier tier = at.tier();
        HouseholdAccounts.Statement s = hh.statementFor(families, shape, tier, stage);
        Household own = bal.cell(shape, tier, stage);
        if (own == null || s.households() < .5) return null;

        VBox panel = Kept.column(0);
        panel.setMaxWidth(booksWidth());
        panel.setStyle("-fx-padding: 10 14 12 14;"
                + Palette.block(Palette.PANEL, Palette.ACCENT));

        // The shape's pictogram and the tier's go with the name (UX20: a household shape and a pay tier carry theirs).
        Label who = Kept.label(shape.getLabel() + "  ·  " + hh.getRowLabel(tierIndex)
                + "  ·  " + stage.getLabel() + ", " + stage.getAges(),
                Kept.row(4, Pieces.icon(Icons.ofShape(shape), Palette.ACCENT, 16), Pieces.icon(Icons.ofTier(tier), Palette.ACCENT, 16)));
        who.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.ACCENT)
                + " -fx-font-weight: bold;");
        panel.getChildren().add(who);
        panel.getChildren().add(panelWho(bal, own));
        panel.getChildren().add(Kept.scope("half", this::booksSwitch));

        // The month opens as a flow, its picture (UX20, mockup 13); "Every number" is its lines, one click away.
        if (statementView) {
            statementLines(panel, panel, panel, booksBar(), hh, families, shape, tier, s);
        } else {
            addMonth(panel, cellKey, hh, bal, families, own, tier, s, booksBar(), false);
        }

        /*
         * ...AND THE HOUSEHOLD'S OWN BOOKS, which are its own since 2026-09-10.
         * Everything above is a flow the accounts derive; everything below is
         * the cell's own ledger, written by the month as it happened.
         */
        if (statementView && own.households() >= .5) {
            /*
             * AND WHERE THE TWO DISAGREE, SAY SO. The month above is DERIVED -
             * a wage per earner off the tier's totals, a rent per door, a
             * basket per head. The ledger below was WRITTEN, by the month, as
             * it happened. On most cells the two land within a rounding of each
             * other and on some they do not, and a panel that quietly showed a
             * derived month above a written position would be inventing a
             * household that is the top half of one and the bottom half of
             * another.
             *
             * The house rule, from the reporting audit: a breakdown that
             * silently absorbs its own gap is worse than no breakdown.
             */
            HouseholdBooks books = HouseholdBooks.of(bal, s, own, bal.monthsOfCover(families, hh, shape, tier, stage));
            String gapNote = gapWords(books);
            if (gapNote != null) panel.getChildren().add(note(gapNote));
            panel.getChildren().add(Kept.scope("basket", () -> basketBlock(own, toDollars(s.shopping()))));
            Kept.scope("position", () -> positionBlock(panel, bal, own, books));
            Kept.scope("ratio", () -> ratioBlock(panel, books, "Rent takes", SHOPPING_TAKES));
        }

        VBox holder = Kept.column(0, panel);
        holder.setStyle("-fx-padding: 4 0 10 0;");
        return holder;
    }

    /**
     * What the books say where the ledger's take-home and the month derived from the tier's totals differ by more than a rounding (the house
     * rule on the gap above, HouseholdBooks.ledgerDiffers()); null where they agree. The docked books say the same words (HHS1).
     */
    private static String gapWords(HouseholdBooks books) {
        if (!books.ledgerDiffers()) return null;
        return String.format(
                "This household's own ledger opens on %s of take-home, not the %s of the month "
                + "derived from the tier's totals (%s apart): the ledger was written as the month happened.",
                tightMoney(toDollars(books.ledgerTakeHome())),
                tightMoney(toDollars(books.takeHome())),
                tightMoney(toDollars(books.ledgerApart())));
    }

    /**
     * The open household's statement, line by line (UX20: "Every number", the books' other half): what comes in, what comes off it, the
     * take-home, what the month costs - the rent, the basket and the fees by their seven parts - and what is left, the bar under them. What comes in
     * and off it goes in `panel`, what the month costs in `costs`, the bar and its key in `foot` (HHS1: the docked books lay them in two columns; Wide passes one box three times).
     */
    private void statementLines(VBox panel, VBox costs, VBox foot, double barWidth, HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier, HouseholdAccounts.Statement s) {
        int tierIndex = tier.ordinal();
        double left = toDollars(s.left());

        /*
         * WHAT COMES IN, SPLIT IN TWO. statementFor() adds a wage per earner to
         * a pension per senior and hands back the sum; they are different money
         * and a household with a grandparent in it is a different proposition
         * from one without. The split is exact - the pension side is seniors
         * times the pension, which is where the sum came from.
         */
        double pensioners = RetiredHousehold.pensionersIn(shape);
        // ...in three since HF1: an out-of-work adult at the table brings EI, not a wage (HouseholdAccounts.incomePartsFor()).
        HouseholdAccounts.IncomeParts in = hh.incomePartsFor(families, shape, tier);
        double pension = toDollars(in.pension());
        double benefit = toDollars(in.benefit());
        double wages = toDollars(in.wages());

        panel.getChildren().add(panelBlockHead("What comes in"));
        if (shape.earners() > 0) {
            panel.getChildren().add(statementLine(
                    shape.earners() == 1 ? "One wage"
                            : shape.earners() + " wages, at " + hh.getRowLabel(tierIndex).toLowerCase(),
                    tightMoney(wages)));
        }
        if (benefit > .005) {
            panel.getChildren().add(statementLine("EI, an adult at the table out of work", tightMoney(benefit), Palette.ACCENT));
        }
        if (pension > .005) {
            panel.getChildren().add(statementLine(
                    pensioners == 1 ? "A pension" : "Pensions",
                    tightMoney(pension), Palette.ACCENT));
        }

        /*
         * AND WHAT COMES OFF IT, split the same way and for the same reason:
         * the wage tax is a dial the player turns and the pension contribution
         * is not. The share between them is this tier's own - rowTax against
         * rowContributions - so the two lines add up to the tax the cell was
         * actually charged rather than to a number of this screen's invention.
         * The split, the rate and the take-home are the accounts' own
         * (wageTaxOf(), contributionsOf(), rowWageTaxRate(), Statement.takeHome()).
         */
        double wageTax = toDollars(hh.wageTaxOf(s, tier));
        double contributions = toDollars(hh.contributionsOf(s, tier));

        panel.getChildren().add(statementLine(
                String.format("Wage tax at %.0f%%", hh.rowWageTaxRate(tierIndex) * 100),
                costMoney(wageTax), Palette.WARN));
        if (contributions > .005) {
            panel.getChildren().add(statementLine(
                    String.format("Pension contributions at %.1f%%",
                            ui.game.getEconomyManager().getTaxPolicy().getContributionRate() * 100),
                    costMoney(contributions), Palette.WARN));
        }
        panel.getChildren().add(statementTotal("Take-home",
                tightMoney(toDollars(s.takeHome())), null));
        if (s.foodHelp() > 0) {
            panel.getChildren().add(statementLine("Food help", tightMoney(toDollars(s.foodHelp())), Palette.ACCENT));
        }

        /*
         * WHAT THE MONTH COSTS. The fees line was one figure covering unlike
         * things, and two of them were named wrong until 0.7.27: "Healthcare
         * and school fees" carried the fares (the per-head charge is the
         * clinics', the schools' and the buses'), and "Interest on what they
         * owe" was the rest of the line - the tier's interest AND the bank's
         * account fee, so it read interest where nobody owed anything. Each
         * is its own line now, read from the accounts' own split of the fees
         * statementFor() charges.
         *
         * ...AND THE COMMUTE AT THE ROW'S OWN PRICE (0.7.49): the fares fall
         * on the rows that ride and the fuel on the rows that drive, so a
         * cell's are its row's per head (HouseholdAccounts.rowFaresPerHead(),
         * rowFuelPerHead()), as statementFor() charges them.
         *
         * ...AND SEVEN PARTS, NOT FIVE (UX20). statementFor() charges, inside the
         * fees, the homes' lamp oil and coal (R0c) and the bays the household
         * leases (RES4) as well, and the page printed neither, so its lines left
         * $142.4k where it said $139k (the big city's unskilled single adult,
         * UX19A's CHECK). Every part is HouseholdAccounts.feePartsFor()'s, from
         * the same per-unit rates, in HouseholdFlow.FEE_PARTS' order; none is
         * worked out here, and a part of nothing is no line.
         */
        HouseholdAccounts.FeeParts fee = hh.feePartsFor(shape, tier);

        costs.getChildren().add(panelBlockHead("What the month costs"));
        costs.getChildren().add(statementLine("Rent", costMoney(toDollars(s.rent()))));
        costs.getChildren().add(statementLine("The shopping basket",
                costMoney(toDollars(s.shopping()))));
        if (toDollars(fee.fuel()) > .005) {
            costs.getChildren().add(statementLine("Fuel for the drive to work", costMoney(toDollars(fee.fuel()))));
        }
        if (toDollars(fee.fares()) > .005) {
            costs.getChildren().add(statementLine("Transit fares", costMoney(toDollars(fee.fares()))));
        }
        costs.getChildren().add(statementLine("Healthcare and school fees", costMoney(toDollars(fee.careAndSchool()))));
        if (toDollars(fee.bankFees()) > .005) {
            costs.getChildren().add(statementLine("Bank fees", costMoney(toDollars(fee.bankFees()))));
        }
        if (toDollars(fee.interest()) > .005) {
            costs.getChildren().add(statementLine("Interest on what they owe",
                    costMoney(toDollars(fee.interest())), Palette.WARN));
        }
        if (toDollars(fee.homeFuel()) > .005) {
            costs.getChildren().add(statementLine("Lamp oil and coal for the home", costMoney(toDollars(fee.homeFuel()))));
        }
        if (toDollars(fee.parking()) > .005) {
            costs.getChildren().add(statementLine("Parking bays they lease", costMoney(toDollars(fee.parking()))));
        }
        // PW8: ...and the power of the home, the household's own bill to the utility.
        if (toDollars(fee.power()) > .005) {
            costs.getChildren().add(statementLine("Power for the home", costMoney(toDollars(fee.power()))));
        }
        costs.getChildren().add(statementTotal(left < 0 ? "Short by" : "Left over",
                tightMoney(left), left < 0 ? Palette.BAD : Palette.GOOD));

        HBox bar = Kept.scope("bar", () -> flowBar(toDollars(s.tax()), toDollars(s.rent()), toDollars(s.fees()),
                toDollars(s.shopping()), left, barWidth));
        vMargin(bar, BAR_ROOM);
        foot.getChildren().add(bar);
        foot.getChildren().add(Kept.scope("key", this::flowKey));
    }

    /** The two chips of the books' halves, the flow and the statement: Wide's switch row's (dockSwitch()) and the docked head's. */
    private javafx.scene.layout.FlowPane booksToggle() {
        javafx.scene.layout.FlowPane toggle = chipStrip(new String[] {FLOW_HALF, STATEMENT_HALF}, statementView ? STATEMENT_HALF : FLOW_HALF,
                Palette.SIZE_LABEL, name -> {
                    statementView = STATEMENT_HALF.equals(name);
                    showHouseholdMenu();
                });
        toggle.setAlignment(Pos.CENTER_LEFT);
        toggle.setPrefWrapLength(BOOKS_SWITCH);
        toggle.setMinWidth(Region.USE_PREF_SIZE);
        return toggle;
    }

    /** Wide's switch (dockSwitch() with no gap note): what each half says of itself on its right. */
    private HBox booksSwitch() { return dockSwitch(null, 0); }

    /** The switch of the books' two halves, and what each says of itself on its right (UX20, mockup 13); or there, `gap`, the books' note that the ledger and the statement disagree (gapWords(), null where they agree). */
    private HBox dockSwitch(String gap, double inner) {
        javafx.scene.layout.FlowPane toggle = booksToggle();
        Region room = Kept.region();
        HBox.setHgrow(room, Priority.ALWAYS);
        // ...or, where the ledger and the statement disagree, the books' note of it in that room (gapWords()), wrapped.
        Label says = Kept.label(gap != null ? gap : statementView ? "the month, line by line" : "every width is its figure");
        says.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        // Set both ways: the kept label of a month with the note is the next month's label without it (KeptCheck 114's fresh draw).
        says.setWrapText(gap != null);
        says.setMinWidth(gap != null ? 0 : Region.USE_COMPUTED_SIZE);
        says.setMinHeight(gap != null ? Region.USE_PREF_SIZE : Region.USE_COMPUTED_SIZE);
        says.setMaxWidth(gap != null ? Math.max(0, inner - BOOKS_SWITCH - 8) : Region.USE_COMPUTED_SIZE);
        HBox row = Kept.row(8, toggle, room, says);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 4 0 6 0;");
        return row;
    }

    /**
     * A household's month, or a tier's, as the books draw it: its flow at the books' width, every label with its pictogram, the tax's door to
     * Government and the rent's to the homes. `key` is the camera's subject, so the clock's redraw never moves the view and another household
     * starts at fit. A household with nothing in or out says so, no drawing.
     */
    private javafx.scene.Node booksFlow(Sankey flow, String key, PayTier tier) {
        if (flow.empty()) return PanelPieces.note("Nothing came in or went out of it this month", Palette.TEXT_MUTED);
        return SankeyPane.withCents(flow, booksBar(), SankeyPane.TALL, this::flowDoor,
                booksCamera.on(key), n -> flowIcon(n.key(), tier));
    }

    /** Where a node's door of the books' flow goes: the tax to Government's overview, the rent to the homes on People. */
    private void flowDoor(String door) {
        if (TAX_DOOR.equals(door)) ui.governmentScreen.open(GovernmentScreen.GOV_PAGES[0], null);
        else if (HOMES_DOOR.equals(door)) openHomes();
    }

    /** People's homes group, scrolled to once the page is laid out: in the panel and in Wide, its "details" open or shut (REV-UX20: the card behind the fold is not there while it is shut). */
    void openHomes() {
        showPopulationInfoMenu();
        javafx.application.Platform.runLater(() -> {
            javafx.scene.control.ScrollPane scroller = scroller();
            if (scroller != null) {
                scroller.applyCss();
                scroller.layout();
            }
            scrollTo(homesAt);
        });
    }

    /**
     * The pictogram a node of a household's flow wears (HouseholdFlow's keys): the pay the pay tier's, the tax Government's, the rent the
     * homes', the basket the shops', the fees each part's own; null for a key it does not know.
     */
    static String flowIcon(String key, PayTier tier) {
        return switch (key) {
            case HouseholdFlow.WAGES -> Icons.ofTier(tier);
            case HouseholdFlow.PENSION -> Icons.CANE;
            case HouseholdFlow.BENEFITS, HouseholdFlow.FEES -> Icons.COIN;
            case HouseholdFlow.FOOD_AID -> Icons.FOOD;
            case HouseholdFlow.TAX -> Icons.GOVERNMENT;
            case HouseholdFlow.TAKE_HOME -> Icons.BANKNOTE;
            case HouseholdFlow.RENT -> Icons.HOMES;
            case HouseholdFlow.SHOP -> Icons.BASKET;
            case HouseholdFlow.FUEL -> Icons.FUEL_PUMP;
            case HouseholdFlow.FARES -> Icons.BUS;
            case HouseholdFlow.CARE -> Icons.HEALTH;
            case HouseholdFlow.BANK -> Icons.BANK;
            case HouseholdFlow.INTEREST -> Icons.BOND;
            case HouseholdFlow.HOME_FUEL -> Icons.FLAME;
            case HouseholdFlow.PARKING -> Icons.VEHICLES;
            case HouseholdFlow.POWER -> Icons.POWER_POLE;
            case HouseholdFlow.LEFT -> Icons.SAFE;
            default -> null;
        };
    }

    /** The row a tier's key names ("tier:2" is 2), or -1 for a key that names none. */
    static int tierRowOf(String cellKey) {
        if (!cellKey.startsWith(TIER_KEY)) return -1;
        try {
            int row = Integer.parseInt(cellKey.substring(TIER_KEY.length()));
            return row < 0 || row >= HouseholdAccounts.RETIRED ? -1 : row;
        } catch (NumberFormatException bad) {
            return -1;
        }
    }

    /**
     * A pay tier's books, opened by its column head (UX20): its month as a flow, every household of the tier, from the accounts' rows, and
     * the statement of the same rows one click away. Null where the tier has no households.
     */
    private VBox tierBooks(String cellKey, HouseholdAccounts hh) {
        int row = tierRowOf(cellKey);
        if (row < 0 || hh.getRowHouseholds(row) < .5) return null;
        PayTier tier = PayTier.values()[row];

        VBox panel = Kept.column(0);
        panel.setMaxWidth(booksWidth());
        panel.setStyle("-fx-padding: 10 14 12 14;" + Palette.block(Palette.PANEL, Palette.ACCENT));
        Label who = Kept.label(hh.getRowLabel(row) + "  ·  every household of the tier", Pieces.icon(Icons.ofTier(tier), Palette.ACCENT, 16));
        who.setStyle(Palette.words(Palette.SIZE_HEADING, Palette.ACCENT) + " -fx-font-weight: bold;");
        panel.getChildren().add(who);
        panel.getChildren().add(Kept.scope("who", () -> {
            Label many = Kept.label(people(hh.getRowHouseholds(row)) + " households, " + people(hh.getRowPeople(row)) + " people");
            many.setWrapText(true);
            many.setMaxWidth(booksWidth() - 28);
            many.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED) + " -fx-padding: 0 0 6 0;");
            return many;
        }));
        panel.getChildren().add(Kept.scope("half", this::booksSwitch));

        Sankey flow = HouseholdFlow.ofTier(hh, row);
        if (statementView) tierStatement(panel, panel, hh, row, flow);
        else panel.getChildren().add(Kept.scope("flow", () -> booksFlow(HouseholdFlow.month(flow), cellKey, tier)));

        VBox holder = Kept.column(0, panel);
        holder.setStyle("-fx-padding: 4 0 10 0;");
        return holder;
    }

    /**
     * A tier's statement, line by line, from the accounts' rows (getRowWages() and the rest, the ones HouseholdFlow.ofTier() reads): what
     * comes in, what comes off it, the take-home, what the month costs - the rent, the basket, the fees by their seven parts - and what is
     * left. The take-home, the care and school fees and the left over are the flow's own figures (the model has no row getter for them), so
     * the lines foot where the flow does; a line of nothing is no line.
     */
    private void tierStatement(VBox panel, VBox costs, HouseholdAccounts hh, int row, Sankey flow) {
        panel.getChildren().add(panelBlockHead("What comes in"));
        panel.getChildren().add(statementLine("Wages, at " + hh.getRowLabel(row).toLowerCase(), tightMoney(toDollars(hh.getRowWages(row)))));
        tierLine(panel, "Pensions", hh.getRowPensions(row), false, Palette.ACCENT);
        tierLine(panel, "EI and grants", hh.getRowBenefits(row), false, Palette.ACCENT);
        tierLine(panel, "Food vouchers", hh.tierStatement(row).foodHelp(), false, Palette.ACCENT);
        tierLine(panel, "Wage tax", hh.getRowTax(row), true, Palette.WARN);
        tierLine(panel, "Pension contributions", hh.getRowContributions(row), true, Palette.WARN);
        tierLine(panel, "EI premiums", hh.getRowEiPremiums(row), true, Palette.WARN);
        tierLine(panel, "Health premiums", hh.getRowHealthPremiums(row), true, Palette.WARN);
        // The accounts have the row's take-home before the food vouchers (getRowDisposable()) and the vouchers (rowFoodHelp()), and no
        // total of the two: their sum is the flow's take-home band, which the flow node cannot give (a short month's closing band joins it).
        panel.getChildren().add(statementTotal("Take-home",
                tightMoney(toDollars(HouseholdBooks.tierTakeHome(hh, row))), null));

        costs.getChildren().add(panelBlockHead("What the month costs"));
        costs.getChildren().add(statementLine("Rent", costMoney(toDollars(hh.getRowRent(row)))));
        costs.getChildren().add(statementLine("The shopping basket", costMoney(toDollars(hh.getRowShopping(row)))));
        tierLine(costs, "Fuel for the drive to work", hh.getRowFuel(row), true, null);
        tierLine(costs, "Transit fares", hh.getRowFares(row), true, null);
        tierLine(costs, "Healthcare and school fees", flow.value(HouseholdFlow.CARE), true, null);
        tierLine(costs, "Bank fees", hh.getRowAccountFees(row), true, null);
        tierLine(costs, "Interest on what they owe", hh.getRowInterest(row), true, Palette.WARN);
        tierLine(costs, "Lamp oil and coal for the homes", hh.getRowHomeFuel(row), true, null);
        tierLine(costs, "Parking bays they lease", hh.getRowParking(row), true, null);
        tierLine(costs, "Power for the homes", hh.getRowPower(row), true, null);   // PW8
        double left = toDollars(HouseholdFlow.left(flow));
        costs.getChildren().add(statementTotal(left < 0 ? "Short by" : "Left over",
                tightMoney(left), left < 0 ? Palette.BAD : Palette.GOOD));
    }

    /** One line of a tier's statement, in the game's thousands made dollars: a cost printed negative, and none where it is nothing. */
    private void tierLine(VBox panel, String label, double thousands, boolean cost, String tone) {
        double dollars = toDollars(thousands);
        if (Math.abs(dollars) < .005) return;
        panel.getChildren().add(statementLine(label, cost ? costMoney(dollars) : tightMoney(dollars), tone));
    }

    /* =====================================================================
       THE TIER TABLE, AS A TABLE.

       What this replaces was ten columns lined up by padding a String, and it
       had two faults that no amount of care with the padding could fix.

       THE ROW WAS ONE LABEL, so it was one colour. A tier that earns well and
       banks nothing, and a tier that earns badly and banks nothing, came out
       the same shade - because the only thing the screen could colour was the
       whole line. The one figure on the row that is NEWS is what is left at the
       end of it, and it could not be said any louder than the rest.

       AND THE ALIGNMENT WAS A GUESS. There is a comment in the old code about
       "Retired (no earner)" being nineteen characters against a nineteen-wide
       column, which shunted every figure on that row one place right and made
       the whole table unreadable. A column width should not be a fact somebody
       has to remember.

       A GridPane fixes both: the columns line up because the layout lines them
       up, and every cell is its own node with its own colour.

       AND THE BAR ON THE END is the point of the screen. Jerus's own note on
       this data: income across these rows varies about tenfold, while rent and
       the shopping basket per head do not vary at all - so the bottom rows run
       a deficit and the top rows bank almost everything. That is the finding,
       and reading it out of eight columns of figures took work. One stacked bar
       per row says it at a glance, and the figures are still there for the
       reading.
       ===================================================================== */

    /**
     * Where a household's month went, as one bar.
     *
     * Proportional to whichever is larger, what came in or what went out - so a
     * household spending more than it earns fills the bar and the shortfall
     * shows as red on the end rather than silently rescaling everything else.
     *
     * The colours are the categories, not a gradient - and since 0.7.21 the
     * four area colours, because amber and green are verdicts: tax the money
     * blue (it is the one the player sets, on the Policy tab), rent the
     * building pink, fees the business violet, the shops the people teal -
     * and what survives green, or red when nothing does, which IS a verdict.
     */
    HBox flowBar(double tax, double rent, double fees, double shops,
                         double left, double width) {

        double out = Math.max(0, tax) + Math.max(0, rent)
                   + Math.max(0, fees) + Math.max(0, shops);
        double span = out + Math.abs(left);
        if (span <= 0) return Kept.scope("none", () -> Kept.row(0));

        HBox bar = Kept.row(0);
        bar.setPrefWidth(width);
        bar.setMinWidth(width);
        bar.setMaxWidth(width);
        bar.setPrefHeight(9);
        bar.setMinHeight(9);
        bar.setStyle("-fx-background-radius: 2;");

        bar.getChildren().addAll(
                barPart(tax / span * width, Palette.MONEY, "tax"),
                barPart(rent / span * width, Palette.BUILDING, "rent"),
                barPart(fees / span * width, Palette.BUSINESS, "fees"),
                barPart(shops / span * width, Palette.PEOPLE, "the shops"),
                barPart(Math.abs(left) / span * width,
                        left < 0 ? Palette.BAD : Palette.GOOD,
                        left < 0 ? "short" : "left over"));
        return bar;
    }

    /** One segment. Zero-width segments are skipped rather than drawn as slivers. */
    Region barPart(double width, String colour, String what) {
        Region part = Kept.region();
        double w = Math.max(0, width);
        part.setPrefWidth(w);
        part.setMinWidth(w);
        part.setMaxWidth(w);
        part.setStyle("-fx-background-color: " + colour + ";");
        // A tooltip only where the segment shows; Tooltip's own delay (1,000 ms) as before.
        if (w >= 2) Kept.tip(part, what, 1000);
        return part;
    }

    /** The key under the bar, so the colours mean something the first time; it wraps where its box is narrower than its five parts (the docked statement's half, REV-HHS1 delta 2's 3). */
    javafx.scene.layout.FlowPane flowKey() {
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 2);
        key.setAlignment(Pos.CENTER_LEFT);
        key.setStyle("-fx-padding: 6 0 0 0;");
        String[][] parts = {
            {"tax", Palette.MONEY}, {"rent", Palette.BUILDING}, {"fees", Palette.BUSINESS},
            {"the shops", Palette.PEOPLE}, {"what is left", Palette.GOOD},
        };
        for (String[] part : parts) {
            Region swatch = Kept.region();
            Pieces.prefSize(swatch, 9, 9);
            swatch.setMinSize(9, 9);
            swatch.setStyle("-fx-background-color: " + part[1] + "; -fx-background-radius: 2;");
            Label what = Kept.label(part[0]);
            what.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            HBox one = Kept.row(4, swatch, what);
            one.setAlignment(Pos.CENTER_LEFT);
            key.getChildren().add(one);
        }
        return key;
    }

    /* ---------------------------------------------------------------------
       Small helpers so the report screens stay readable. Shared by the sector
       screens - Industrial and Utility can reuse these when they get ported.
       --------------------------------------------------------------------- */
}
