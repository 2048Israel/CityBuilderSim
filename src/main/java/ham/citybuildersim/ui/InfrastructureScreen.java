package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Levers.*;

/**
 * The infrastructure tab: the roads, the trams, the freight and the ports -
 * four modes, each a chip with its one figure (UX21; the five figures and the
 * Books page are gone: each mode says its own cost at its foot), each page led
 * by the one picture that answers its question.
 *
 * WHY its own class (0.7.28): it shared ServicesScreen with the Services tab
 * from the 2026-09-18 split, two rail tabs in one file of 2,550 lines, and the
 * two are redrawn one after the other - so the INFRASTRUCTURE banner and its
 * four pages moved here verbatim first. Redrawn in 0.7.29 in Build's style
 * (the project's spec-infra-0729.md): each page was a 560 px statement column
 * of label-and-figure rows, two band meters, three grids and two dozen grey
 * paragraphs. The pictures lead now - the flow curve with the city's dot on
 * it beside the walk from the trips the city makes to what is on its road; a
 * funnel through transit's three ceilings; the month's freight bill split
 * three ways; a bar a good - the old statements and grids sit behind
 * "details" and the paragraphs behind an (i). Infrastructure explains and
 * Build acts: every page has a door to Build's Infrastructure (Roads & transit until FR4), and Build's
 * rings have one back. The rail's Infrastructure tab opens
 * showInfrastructureMenu(); open() is every other door in (infraPage).
 *
 * FR4 (2026-10-19): the railway and freight pages became one Freight page with
 * a division strip (All, Haulage, Rail, Ports), and the Ports are a page of
 * their own (FREIGHT AND PORTS, below). open("The railway") is still a door in.
 */
final class InfrastructureScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    InfrastructureScreen(UserInterface ui) { this.ui = ui; }

    /** The tab opened on one of its pages, at the top of it (0.7.28): Services' road card, Build's road and transit doors, a figure or a part of a picture on this tab. "The railway" is Freight on its Rail division (FR4): the page it was, kept as a door. */
    void open(String page) {
        if ("The railway".equals(page)) {
            freightDivision = "Rail";
            page = "Freight";
        }
        infraPage = page;
        ui.innerScrollAt.remove("showInfrastructureMenu:body");
        // Kept (KP2): a page opened is at its top, as the rebuilt page was; the kept scroller of the same
        // page is still where the player left it, so the show method sends it up.
        toTop = true;
        showInfrastructureMenu();
    }

    /** The Infrastructure tab's kept nodes (Kept; study UP4, KP2): the page is drawn over them on each redraw. */
    final Kept.Pool pool = new Kept.Pool();

    /** A page was opened (open()): the page's scroller goes to its top once drawn. */
    private boolean toTop;

    /** A new city or a load: nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
    }

    /* =====================================================================
       INFRASTRUCTURE - the roads, the trams, the freight and the ports

       Jerus, 2026-09-17: "add a tab called infrastruture or transporation and
       basically it shows all the info about transportation and buses, and even
       a sub tab for specific info about the rail sector system, also in the bus
       section you can modify the price."

       NINE BATCHES SHIPPED BEFORE THIS SCREEN EXISTED, and the gap between what
       the model knew and what a player could see had got embarrassing. The road
       carried three streams and showed one number. The fare was a real dial
       with a real elasticity and NOTHING IN THE GAME COULD TURN IT. The railway
       repriced itself every month against a rule about its own capital and said
       so to nobody. A mill running at 65% because it had not taken delivery of
       its lorries yet looked, on every screen in the game, exactly like a mill
       running at 65% for no reason at all.

       FOUR PAGES, AND EACH ONE ANSWERS A QUESTION A PLAYER ACTUALLY ASKS.
       Roads: why is my flow 56%, and what is on the road. Transit: how many
       ride, what stops more, and what would the fare do. Freight (the railway
       and the freight page until FR4, one page now with a division strip): what
       does moving it add to each good's price, who has not got the lorries to
       do it, and - on its Rail division - is the railway worth anything to me.
       Ports (FR4): what the berths carry, what they cost the shippers, and the
       ships that called.

       WHAT IS NOT HERE. Nothing on this screen builds anything - the roads,
       the buses and the track are ordered on the Build tab like everything
       else, because a second place to buy a building is a second place to
       maintain. This is the instrument panel; the controls are the fare, which
       is a policy and has no other home.

       ONE ROAD, ONE VERDICT, ONE WORDING (0.7.29). The road has two figures
       and both are right: how much of its traffic it SERVES (the capacity
       over the load the curve reads - since 0.7.41, Jerus's one rule for the
       gauges; how FULL, the same fraction the other way up, until then) and
       how much it lets through, its FLOW (1 up to free flow, then free flow
       over the use, floored). They are written as a pair in whole per cents
       - "62% served · 56% flow" - here, in the drawer, on Build, on Services'
       road card and in NEEDS YOU, and coloured by one judge: the one verdict
       on what it serves (CityNeeds.verdict(); NEEDS YOU's ROADS row's level,
       amber while road sites were on the way, until 0.7.41). Nothing else on
       this tab takes a verdict colour except the railway's and the lorries'
       own verdicts - sets or lorries short, a railway too big for its city
       or losing money, every sector's lorries in hand; the streams, the
       money and the modes are categories.
       ===================================================================== */

    /** The tab's four modes, in the strip's order (UX21: the Books page is gone, each mode says its own cost at its foot); the first is the one it starts on, and falls back to for a page it does not know ("Books" among them; FR4: "The railway" and "Freight" are one page, and the Ports a new one; open("The railway") still opens Freight on its Rail division). */
    static final String[] INFRA_PAGES =
            {"Roads", "Transit", "Freight", "Ports"};

    /** Each mode's icon on its chip (0.7.29; FR4; UX21): the road, the bus, the lorry and the ship. */
    static final String[] INFRA_ICONS = {Icons.ROADS, Icons.BUS, Icons.LORRY, Icons.ANCHOR};

    /** The freight business's divisions, in the strip's order (FR4; spec-freight-and-infrastructure 6; UX9: the Ports are the Ports tab and no longer a chip here): All is today's Freight page, Haulage the trucks, Rail the railway. */
    static final String[] DIVISIONS = {"All", "Haulage", "Rail"};

    String infraPage = "Roads";

    /** Which of the Freight page's divisions is open - All, Haulage or Rail; the Ports are a page of their own - kept while the game runs, not saved (FR4, as detailsOpen). */
    String freightDivision = "All";

    /** Which "details" folds are open, by page - kept while the game runs, not saved (0.7.29). Not private: KeptBench flips them (KP2). */
    final java.util.Set<String> detailsOpen = new java.util.HashSet<>();

    /** The page's scroller, for a part of a picture that scrolls the page to where it is decided (Transit's fare). */
    private javafx.scene.control.ScrollPane body;

    /** How much of the stage the fixed frame takes above the page's scroller until the frame is laid out and its own height is read: the head, the four modes' chips and their gaps (UX21: the five figures are gone). */
    static final double FRAME_CHROME = 170;

    /** What the stage keeps around the frame and the page besides the frame (BankScreen's): the scroller's height is the stage less the laid-out frame less this. */
    private static final double STAGE_REST = 36;

    /** The keys in a kept scroller's properties for the frame its height is bound to (drawWidePage()). */
    private static final String BOUND_TO_FRAME = "infrastructure.frame";

    /** ...and what the division strip adds on the Freight and Ports pages (FR4): its chips and the gap above them. */
    static final double DIVISION_CHROME = 38;

    /** The flow curve's x scale: what the road serves, from nothing to this (0.7.41; its use, to 260%, until then), fixed so the dot's motion reads month to month; the floor ends at MIN_THROUGHPUT / FREE_FLOW, 39%, and a road serving more sits at the edge with a "›". */
    static final double CURVE_MAX = 2.0;

    /** The three streams' colours - categories, never verdicts: commuters the people teal, goods the business violet, bulk the ore sand. */
    static String streamColour(Traffic s) {
        switch (s) {
            case GOODS: return Palette.BUSINESS;
            case BULK:  return Palette.ORE;
            default:    return Palette.PEOPLE;
        }
    }

    /** The page that relieves a stream: transit for the commuters, freight (its railway) for the freight. */
    String reliefPage(Traffic s) { return s == Traffic.COMMUTERS ? "Transit" : "Freight"; }

    /** A division of the freight business opened (FR4): the Ports are their own page (UX9: no chip of the strip, but a caller may still ask for them), the others the Freight page on that division. */
    void openDivision(String division) {
        if ("Ports".equals(division)) {
            open("Ports");
            return;
        }
        freightDivision = division;
        open("Freight");
    }

    void showInfrastructureMenu() {
        if ("The railway".equals(infraPage)) {
            freightDivision = "Rail";
            infraPage = "Freight";
        }
        boolean known = false;
        for (String page : INFRA_PAGES) if (page.equals(infraPage)) known = true;
        if (!known) infraPage = INFRA_PAGES[0];
        if (!"Haulage".equals(freightDivision) && !"Rail".equals(freightDivision)) freightDivision = "All";

        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);

        // Kept (study UP4, KP2): the page is drawn over last time's nodes on a redraw, each page in a scope of its own.
        ui.keepMenu("showInfrastructureMenu", () -> showInfrastructureMenu(), pool, () -> drawPage(all));
        if (toTop) {
            toTop = false;
            if (body != null && body.getVvalue() != 0) body.setVvalue(0);
        }
    }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck, at the page `infraPage` (and, on
     * Freight, the division `freightDivision`) names. `all`: CityNeeds.measure(game, SummaryScreen.WORDS).
     */
    void drawPage(List<CityNeeds.Need> all) {
        // UX9: the two forms each in a scope of their own, from the same view of the model (PanelPieces).
        if (narrow()) Kept.scope("panel", () -> drawPanelPage(all));
        else Kept.scope("wide", () -> drawWidePage(all));
    }

    /** Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. */
    boolean narrow() { return ui.narrowNow(); }

    /** The page's scope key: its name, Freight's with its division. */
    private String pageKey() { return "Freight".equals(infraPage) ? "Freight/" + freightDivision : infraPage; }

    /* ---------------------------------------------------------------------
       THE PANEL'S FRAME (UX9, 2026-12-01)

       Beside the map the page is a head that stays (the four modes' chips,
       UX21) over a body that scrolls: the page in its column. The path line over
       it has the title and the Back and Wide buttons, so there is no title head
       here. Freight has its division strip at the top of the body; Ports has
       none.
       --------------------------------------------------------------------- */

    /** The page drawn in the panel (UX9): PanelPieces' head over its body, the figures row and the page in its column. */
    private void drawPanelPage(List<CityNeeds.Need> all) {
        VBox column = PanelPieces.column();
        Kept.scope(pageKey(), () -> {
            if ("Freight".equals(infraPage)) column.getChildren().add(Kept.scope("divisions", this::divisionStrip));
            switch (infraPage) {
                case "Transit" -> transitPage(column);
                case "Freight" -> {
                    switch (freightDivision) {
                        case "Haulage" -> haulagePage(column);
                        case "Rail"    -> railwayPage(column);
                        default        -> freightPage(column);
                    }
                }
                case "Ports"   -> portsPage(column);
                default        -> roadsPage(column, all);
            }
        });
        javafx.scene.layout.GridPane tabs = Kept.scope("pages", this::modeStrip);
        javafx.scene.control.ScrollPane scroller = PanelPieces.body(ui, column);
        body = scroller;
        ui.setPage(PanelPieces.page(PanelPieces.head(tabs), scroller));
    }

    /** The wide page: today's, the frame over the page's own scroller. */
    private void drawWidePage(List<CityNeeds.Need> all) {
        boolean freight = "Freight".equals(infraPage);
        // Kept (KP2): each page is a scope keyed by its name (Freight's by its division too), so nothing of one
        // page is handed to another, and a page opened has a scroller of its own, at its top.
        Kept.scope(pageKey(), () -> {
            VBox page = widePage();
            switch (infraPage) {
                case "Transit" -> transitPage(page);
                case "Freight" -> {
                    switch (freightDivision) {
                        case "Haulage" -> haulagePage(page);
                        case "Rail"    -> railwayPage(page);
                        default        -> freightPage(page);
                    }
                }
                case "Ports"   -> portsPage(page);
                default        -> roadsPage(page, all);
            }

            javafx.scene.layout.GridPane strip = Kept.scope("pages", this::modeStrip);

            VBox frame = freight
                    ? Kept.column(Palette.GAP, Kept.scope("head", this::head), strip, Kept.scope("divisions", this::divisionStrip))
                    : Kept.column(Palette.GAP, Kept.scope("head", this::head), strip);
            frame.setMaxWidth(PAGE_WIDE);
            frame.setFillWidth(true);
            Pieces.pad(frame, Pieces.FRAME_ROOM);

            // THE FRAME DOES NOT SCROLL (as Services' since 0.7.28): the head and the four modes
            // stay put; only the page under them moves.
            body = ui.scrolled(page, FRAME_CHROME + (freight ? DIVISION_CHROME : 0));
            final javafx.scene.control.ScrollPane scroller = body;
            // UX21: the chips are taller than the old strip and their notes wrap, so the scroller takes what the laid-out frame leaves
            // (Bank's), bound once per frame since a kept scroller is handed back each draw.
            if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
                scroller.prefHeightProperty().unbind();
                scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                        () -> Math.max(260, ui.menuScroller.getHeight()
                                - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : FRAME_CHROME + (freight ? DIVISION_CHROME : 0))),
                        ui.menuScroller.heightProperty(), frame.heightProperty()));
                scroller.getProperties().put(BOUND_TO_FRAME, frame);
            }
            // Kept (KP2): the page is bound to its scroller once; a kept page is handed back each draw with the
            // scroller it is already bound to.
            if (page.getProperties().get(BOUND_TO_SCROLLER) != scroller) {
                page.prefWidthProperty().unbind();
                page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                        () -> Math.min(PAGE_WIDE, Math.max(320, scroller.getViewportBounds().getWidth())),
                        scroller.viewportBoundsProperty()));
                page.getProperties().put(BOUND_TO_SCROLLER, scroller);
            }
            ui.setPage(frame, scroller);
        });
    }

    /** The key in a kept page's properties for the scroller its width is bound to (drawPage()). */
    private static final String BOUND_TO_SCROLLER = "infrastructure.scroller";

    /**
     * The head, in Services' form (UX9): "Infrastructure › Roads" with the people teal's swatch - the title a way back to the
     * first page - and at its right the one "Build for it", in the building pink, opening the category this page builds in
     * (buildForPage()); and the road over the years, City History on its throughput line, a quiet door.
     */
    HBox head() {
        return pageHead("Infrastructure", Palette.PEOPLE, () -> open(INFRA_PAGES[0]), infraPage, null,
                PanelPieces.buildFor(this::buildForPage),
                door("The road over the years", Palette.ACCENT, () -> ui.historyScreen.openOn("roadRatio")));
    }

    /**
     * Build opened on what this page builds in (UX9): the streets' ring on Roads and the Books, the transit ring on Transit, Freight's
     * category on Freight. The Ports are built in Infrastructure's category (BuildingType.PORTS is among its types), not Freight's.
     */
    void buildForPage() {
        switch (infraPage) {
            case "Freight" -> ui.buildScreen.openCategory(BuildAdvice.RAIL);
            case "Ports"   -> ui.buildScreen.openCategory(BuildAdvice.ROADS);
            case "Transit" -> ui.buildScreen.openOn(BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT));
            default        -> ui.buildScreen.openOn(BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS));
        }

    }
    /**
     * The division strip (FR4), under the page chips on the Freight page: All,
     * Haulage and Rail, the open one lit (UX9: the Ports are the Ports tab and
     * no longer a chip, and their page has no strip). It is one line in the
     * panel too, in the body under the five figures. The page remembers its
     * division (freightDivision).
     */
    HBox divisionStrip() {
        Label cap = Kept.label("DIVISION");
        cap.setStyle(Palette.strong(narrow() ? Palette.SIZE_LABEL : Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        cap.setMinWidth(Region.USE_PREF_SIZE);
        String current = freightDivision;
        javafx.scene.layout.FlowPane chips = chipStrip(DIVISIONS, current, narrow() ? Palette.SIZE_BODY : Palette.SIZE_CAPTION, name -> openDivision(name));
        HBox strip = Kept.row(10, cap, chips);
        strip.setAlignment(Pos.CENTER_LEFT);
        return strip;
    }

    /* ---------------------------------------------------------------------
       THE FOUR MODES (UX21; the five figures until then)

       Each mode is a chip with its one figure in its tone and the words under
       it, a door to its page, the open one lit: Roads the flow, in the road's
       verdict colour; Transit its riders; Freight the tonnes a month moved;
       Ports the berths' use. A mode with nothing in it says "none" in the
       muted tone. The panel and the wide page draw the same strip, at their
       own widths. What the five tiles said is on each mode's own page.
       --------------------------------------------------------------------- */

    /** One mode's chip: its page, its icon, its one figure, the words under it and the figure's tone. */
    record ModeChip(String page, String icon, String figure, String note, String tone) { }

    /** The four chips, each from the model's own getters (the road's, Transit's, FreightView's). */
    List<ModeChip> modeChips() {
        InfrastructureManager roads = ui.game.getInfrastructureManager();
        FreightView.View freight = FreightView.of(ui.game);
        List<ModeChip> chips = new ArrayList<>();

        CityNeeds.Served served = roadServed(roads);
        chips.add(new ModeChip("Roads", INFRA_ICONS[0], pct(roads.getThroughputRatio()),
                "flow · " + CityNeeds.servedPct(served.share()) + " " + CityNeeds.SERVED, BuildScreen.servedTone(served)));

        double riders = roads.getTransitRiders(), commuters = roads.getLoad(Traffic.COMMUTERS);
        chips.add(riders > 0
                ? new ModeChip("Transit", INFRA_ICONS[1], people(riders), pct(commuters > 0 ? riders / commuters : 0) + " of commuters ride", Palette.TEXT_HEAD)
                : new ModeChip("Transit", INFRA_ICONS[1], "none", "nobody rides", Palette.TEXT_MUTED));

        FreightView.Legs legs = freight.legs();
        List<String> by = new ArrayList<>();
        for (FreightView.Row r : legs.of(FreightView.Leg.LONG_HAUL)) {
            if (r.tonnes() > 0) by.add(r.mode() == FreightView.Mode.WORLD_LORRY ? "lorry" : r.mode().label().toLowerCase());
        }
        chips.add(legs.longHaul() > 0
                ? new ModeChip("Freight", INFRA_ICONS[2], String.format("%,.0f t", legs.longHaul()),
                        "a month, " + (by.equals(List.of("lorry")) ? "all by lorry" : "by " + String.join(", ", by)), Palette.TEXT_HEAD)
                : new ModeChip("Freight", INFRA_ICONS[2], "none", "no tonne crossed", Palette.TEXT_MUTED));

        FreightView.PortsPage ports = freight.ports();
        boolean full = ports.kinds().stream().anyMatch(FreightView.Berth::full);
        chips.add(ports.berths() > 0
                ? new ModeChip("Ports", INFRA_ICONS[3], pct(ports.use()), "of its berths · " + ports.calls() + (ports.calls() == 1 ? " call" : " calls"),
                        full ? Palette.WARN : Palette.TEXT_HEAD)
                : new ModeChip("Ports", INFRA_ICONS[3], "none", "no sea terminal", Palette.TEXT_MUTED));
        return chips;
    }

    /** What hovering a chip says: the question its page answers. */
    private static String modeTip(String page) {
        return switch (page) {
            case "Transit" -> "Transit: who rides, what stops more, and the fare";
            case "Freight" -> "Freight: what moving the goods adds to their price, and the railway";
            case "Ports"   -> "Ports: the berths, their handling and the ships that called";
            default        -> "Roads: why the flow is what it is, and what is on the road";
        };
    }

    /**
     * The four modes as one strip of equal chips (UX21), at the width it is given: the panel's head and the wide frame draw this one.
     * Each chip is its own scope, keyed by its page, and a door to it; the open one is lit as the old strip's was.
     */
    javafx.scene.layout.GridPane modeStrip() {
        javafx.scene.layout.GridPane grid = equalColumns(INFRA_PAGES.length, narrow() ? 6 : Palette.GAP);
        List<ModeChip> chips = modeChips();
        for (int i = 0; i < chips.size(); i++) {
            ModeChip c = chips.get(i);
            grid.add(Kept.scope(c.page(), () -> modeChip(c)), i, 0);
        }
        return grid;
    }

    /** One chip: the icon and the mode's name, its figure in its tone, and the words under it. */
    private VBox modeChip(ModeChip c) {
        boolean on = c.page().equals(infraPage);
        Label name = Kept.label(c.page());
        name.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(5, icon(c.icon(), on ? Palette.ACCENT : Palette.TEXT_LABEL, 13), name);
        top.setAlignment(Pos.CENTER_LEFT);
        Label figure = Kept.label(c.figure());
        figure.setStyle(Palette.figure(narrow() ? Palette.SIZE_SECTION : Palette.SIZE_LEAD, c.tone()));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        VBox chip = Kept.column(2, top, figure, PanelPieces.note(c.note(), Palette.TEXT_LABEL));
        chip.setMinWidth(0);
        chip.setMaxWidth(Double.MAX_VALUE);
        chip.setMaxHeight(Double.MAX_VALUE);
        String edge = on ? Palette.ACCENT : "transparent";
        String rest = "-fx-padding: 7 8 7 9; -fx-cursor: hand; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 0 0 2 0;"
                + " -fx-border-color: " + edge + "; -fx-background-color: " + (on ? Palette.RAISED : Palette.CONTROL) + ";";
        String over = on ? rest : rest.replace("-fx-border-color: transparent;", "-fx-border-color: " + Palette.CONTROL_EDGE + ";");
        chip.setStyle(chip.isHover() ? over : rest);
        Kept.give(chip.onMouseEnteredProperty(), e -> chip.setStyle(over));
        Kept.give(chip.onMouseExitedProperty(), e -> chip.setStyle(rest));
        Kept.give(chip.onMouseClickedProperty(), e -> open(c.page()));
        Kept.tip(chip, modeTip(c.page()), 300);
        return chip;
    }

    /**
     * What the flow does to the city, in the page's words (UX9; UX21: the alarm's): every shop, plant and site works at the flow's
     * share of its output - and, while the road is clear, that nothing is lost; "busy" while it is about to slow.
     */
    static String flowWords(InfrastructureManager roads) {
        double flow = roads.getThroughputRatio();
        if (flow < 1) return "every shop, plant and site works at " + pct(flow) + " of its output";
        return roads.isStrained() ? "busy: about to slow" : "clear: full output";
    }

    /** FLOW's change on last month, from History's road throughput (its last two months kept): "▼ 0.6 pts on last month"; null with fewer than two. */
    String flowChange() {
        double[] s = ui.game.getHistorySave().aligned("roadRatio");
        double last = Double.NaN, before = Double.NaN;
        for (int i = s.length - 1; i >= 0; i--) {
            if (!Double.isFinite(s[i])) continue;
            if (Double.isNaN(last)) last = s[i];
            else { before = s[i]; break; }
        }
        if (!Double.isFinite(last) || !Double.isFinite(before)) return null;
        double d = last - before;
        String shown = ServicesScreen.points(d);
        if (shown.equals(ServicesScreen.points(0))) return "no change on last month";
        return (d > 0 ? "▲ " : "▼ ") + shown + " on last month";
    }

    /** What the road serves and the one verdict on it (0.7.41) - the road's one judge, as every road gauge reads it; its colour was NEEDS YOU's ROADS row's level, amber while road sites were on the way, until then. */
    static CityNeeds.Served roadServed(InfrastructureManager roads) {
        return CityNeeds.verdict(CityNeeds.Kind.ROADS, CareType.NONE, roads.getServed());
    }

    /** A share as a whole per cent, as Build's rings write it. */
    static String pct(double share) { return BuildScreen.pct(share); }

    /** Money, or a dash for a figure the model does not know yet (the railway's allowed bill and its split, after loading a save from before 0.7.29, until a month runs). */
    static String moneyOr(double thousands) { return Double.isFinite(thousands) ? money(thousands) : "—"; }

    /** What a dash means, where one is shown. */
    static final String UNKNOWN_YET = "known after a month: the save predates 0.7.29";

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        // Kept (KP2): a label handed back from a figure() has its minimum width set on both sides.
        l.setMinWidth(Region.USE_COMPUTED_SIZE);
        l.setStyle(BuildScreen.wordsAt(size, tone));
        return l;
    }

    /** A figure that is never cut, at a size, in a colour. */
    static Label figure(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(BuildScreen.figureAt(size, tone));
        return l;
    }

    /** A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. */
    static HBox caption(String text, String info) {
        Label l = Kept.label(text);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL));
        l.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, l);
        if (info != null) row.getChildren().add(infoButton(info, true));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** "62% served → 56% flow" ("162% full" until 0.7.41): the two figures at 28 px, the words between them smaller. */
    static javafx.scene.layout.FlowPane pairLine(String a, String aTone, String aWords, String b, String bTone, String bWords) {
        javafx.scene.layout.FlowPane line = Kept.flow(6, 0);
        line.setPrefWrapLength(280);
        line.setAlignment(Pos.BASELINE_LEFT);
        line.setRowValignment(javafx.geometry.VPos.BASELINE);
        line.getChildren().addAll(figure(a, 28, aTone), words(aWords, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
        if (b != null) line.getChildren().addAll(figure(b, 28, bTone), words(bWords, Palette.SIZE_BODY + 1, Palette.TEXT_LABEL));
        return line;
    }

    /** A card's head: its icon in a square tinted in its colour, its name, and its (i). */
    static HBox cardHead(String svg, String colour, String name, String info) {
        Label n = Kept.label(name);
        n.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        n.setWrapText(true);
        HBox head = Kept.row(8, iconSquare(svg, colour, 28, 15), n);
        if (info != null) head.getChildren().add(infoButton(info, true));
        head.setAlignment(Pos.CENTER_LEFT);
        return head;
    }

    /** A line of figures and words that wraps: "102k trips · 135k on the road". */
    static javafx.scene.layout.FlowPane figureLine(Object... parts) {
        javafx.scene.layout.FlowPane line = Kept.flow(4, 0);
        line.setRowValignment(javafx.geometry.VPos.BASELINE);
        for (int i = 0; i < parts.length; i++) {
            String p = String.valueOf(parts[i]);
            line.getChildren().add(i % 2 == 0 ? figure(p, Palette.SIZE_BODY + 3, Palette.TEXT_HEAD)
                                               : words(p, Palette.SIZE_BODY, Palette.TEXT_LABEL));
        }
        return line;
    }

    /** A statement column, for a fold: the old rows at their old width. */
    static VBox column(Node... rows) {
        VBox c = Kept.column(0);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(STATEMENT);
        return c;
    }

    /** Scroll the page to a node on it (Transit's "the fare" step, which opens the fare card). */
    void scrollTo(Node target) {
        if (body == null || target == null || body.getContent() == null) return;
        double contentH = body.getContent().getBoundsInLocal().getHeight();
        double viewH = body.getViewportBounds().getHeight();
        if (contentH <= viewH) return;
        javafx.geometry.Bounds at = target.localToScene(target.getBoundsInLocal());
        javafx.geometry.Bounds top = body.getContent().localToScene(body.getContent().getBoundsInLocal());
        if (at == null || top == null) return;
        double y = at.getMinY() - top.getMinY() - 12;
        body.setVvalue(Math.max(0, Math.min(1, y / (contentH - viewH))));
    }

    /* =====================================================================
       ROADS (0.7.29; UX21)

       The page's question: why is my flow 43%, and what can I do about it? The
       alarm first, in the road's tone: what the flow does to every shop, plant
       and site, and the trips against the room. One curve with the month's dot.
       What is on the road as one bar, each stream a door to what takes it off.
       Three ways to lift the flow as choices: more road, a tram line, the
       railway - which says why not yet. Then the cost line and the old
       statement in its fold (no traffic lens: the console has none, and a road
       is no drawn building for the Streets need to light). One page method:
       the panel lays it in its column, the wide page at its own width.
       ===================================================================== */

    /** The flow curve's plot on the wide page (UX21: the page is one column, so the curve takes the card): the panel's is its card's less the axes. */
    private static final double WIDE_PLOT = 420;

    /** A section's heading in either form (UX21): the panel's heading, or the wide page's section head with its hint at the right. */
    private Node heading(String title, String info, String hint) {
        return narrow() ? PanelPieces.heading(title, info, hint)
                : sectionHead(title, info, hint == null ? null : hint(hint));
    }

    /**
     * An alarm or a lead, a card in the tone it is (UX21): the icon, the title and the words under it, the doors at its right and
     * anything else under the words. A good or no tone is the plain card; amber and red tint it, red in the alert's ground.
     */
    private HBox alarmCard(String svg, String tone, String title, String detail, Node door, Node... under) {
        boolean calm = tone == null || Palette.GOOD.equals(tone);
        boolean red = Palette.BAD.equals(tone);
        Label t = Kept.label(title);
        t.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        t.setWrapText(true);
        t.setMinWidth(0);
        VBox text = Kept.column(3, t, words(detail, Palette.SIZE_BODY, Palette.TEXT_LABEL));
        for (Node n : under) if (n != null) text.getChildren().add(n);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox card = Kept.row(12, iconSquare(svg, calm ? Palette.TEXT_LABEL : tone, 36, 18), text);
        if (door != null) card.getChildren().add(door);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-padding: 12 14 12 14;" + Palette.block(calm ? Palette.RAISED : red ? Palette.ALERT_GROUND : tint(tone, .12),
                calm ? Palette.EDGE : red ? Palette.ALERT_EDGE : tint(tone, .55)));
        return card;
    }

    /** One of the choices (UX21): the icon, what it is, what it does in words, and its door at the right; the quiet one is a way not open yet. */
    private VBox choiceCard(String svg, String colour, String title, String says, Node door, Runnable go, String where, boolean quiet) {
        Label t = Kept.label(title);
        t.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, quiet ? Palette.TEXT_MUTED : Palette.TEXT_HEAD));
        t.setWrapText(true);
        t.setMinWidth(0);
        VBox text = Kept.column(2, t, PanelPieces.note(says, Palette.TEXT_LABEL));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(10, iconSquare(svg, colour, 32, 16), text);
        if (door != null) row.getChildren().add(door);
        row.setAlignment(Pos.CENTER_LEFT);
        return ServicesScreen.card(go, where, row);
    }

    /**
     * The mode's cost, in ONE line at its foot (UX21): what it costs, the words under it, and a figure with its caption, a door to
     * Government › Spending (the four modes' costs are in the budget together). Every figure its caller's getter's.
     */
    private VBox costLine(String title, String words, String caption, String figure, String tone) {
        Label t = Kept.label(title);
        t.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        t.setWrapText(true);
        t.setMinWidth(0);
        VBox text = Kept.column(1, t, PanelPieces.note(words, Palette.TEXT_LABEL));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_HEADING + 1, tone));
        f.setMinWidth(Region.USE_PREF_SIZE);
        Label cap = Kept.label(caption);
        cap.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        cap.setMinWidth(Region.USE_PREF_SIZE);
        VBox amount = Kept.column(0, f, cap);
        amount.setAlignment(Pos.CENTER_RIGHT);
        Runnable spending = () -> ui.governmentScreen.open("Spending", null);
        HBox row = Kept.row(10, iconSquare(Icons.COIN, Palette.MONEY, 28, 14), text, amount, door("Spending", Palette.ACCENT, spending));
        row.setAlignment(Pos.CENTER_LEFT);
        return ServicesScreen.card(spending, "Government › Spending: the four modes' costs together", row);
    }

    /** The headline over the road (UX21): the flow's words in a sentence. */
    static String roadHeadline(InfrastructureManager roads) {
        String words = flowWords(roads);
        if (roads.getThroughputRatio() < 1) return Character.toUpperCase(words.charAt(0)) + words.substring(1);
        return roads.isStrained() ? "The road is busy: about to slow" : "The road is clear: every shop, plant and site at full output";
    }

    /** The Roads page, in both forms (UX21). */
    void roadsPage(VBox page, List<CityNeeds.Need> all) {
        InfrastructureManager roads = ui.game.getInfrastructureManager();
        InfrastructureManager.RoadBreakdown walk = roads.roadBreakdown();
        EconomyManager econ = ui.game.getEconomyManager();
        CityNeeds.Served served = roadServed(roads);
        String tone = BuildScreen.servedTone(served);
        double plot = narrow() ? PanelPieces.CARD_WIDE - FlowCurve.LEFT - FlowCurve.RIGHT : WIDE_PLOT;

        // Kept (KP2): each part of the page a scope of its own, so what comes and goes inside one shifts nothing after it.
        page.getChildren().add(Kept.scope("alarm", () -> roadAlarm(roads, walk, tone)));
        page.getChildren().add(Kept.scope("curve", () -> ServicesScreen.card(roadCurve(roads, served, tone, all, plot))));
        page.getChildren().add(Kept.scope("on it head", () -> heading("WHAT IS ON IT", WALK_INFO,
                people(walk.effective()) + " trips a month, each gets through " + pct(roads.getThroughputRatio()))));
        page.getChildren().add(Kept.scope("on it", () -> onTheRoad(roads, walk)));
        page.getChildren().add(Kept.scope("ways head", () -> heading("THREE WAYS TO LIFT THE " + pct(roads.getThroughputRatio()), null,
                "trips off the road, or room for more")));
        page.getChildren().add(Kept.scope("more road", () -> moreRoad(roads, all)));
        page.getChildren().add(Kept.scope("tram", () -> aTramLine(roads, walk)));
        page.getChildren().add(Kept.scope("railway", () -> theRailway(walk)));
        double upkeep = econ.getRoadUpkeep();
        page.getChildren().add(Kept.scope("cost", () -> upkeep > 0
                ? costLine("What the roads cost the city", ROADS_UPKEEP + "; nothing comes back", "a month", signedTight(upkeep, true), Palette.TEXT_HEAD)
                : costLine("What the roads cost the city", ROADS_NO_UPKEEP, "a month", "none", Palette.TEXT_MUTED)));
        if (narrow()) {
            page.getChildren().add(Kept.scope("statement", () -> PanelPieces.openWide(ui,
                    "The network, the streams and the cars, line by line", null)));
        } else {
            page.getChildren().add(Kept.scope("details", () -> details("roads", "the network, the streams and the cars, line by line",
                    detailsOpen, ui::redraw, () -> roadsStatement(roads, walk))));
        }
    }

    /** The alarm: what the flow does to the city, the trips against the room, and the flow on last month. */
    private HBox roadAlarm(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk, String tone) {
        String change = flowChange();
        Node last = change == null ? null : Kept.scope("change", () -> words(change, Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return alarmCard(Icons.ROADS, tone, roadHeadline(roads),
                "The city makes " + people(walk.rawTotal()) + " trips a month; " + people(walk.effective()) + " are left for the road, which carries "
                        + people(roads.getFreeFlowLoad()) + " before it slows.", null, last);
    }

    /**
     * THE ROAD: the flow curve with the month's dot, a line when a highway makes the curve the streets' own, what is on site and the
     * hollow dot it leaves, and the network's capacity and room (the old hero's left, UX9).
     */
    private VBox roadCurve(InfrastructureManager roads, CityNeeds.Served served, String tone, List<CityNeeds.Need> all, double plot) {
        double flow = roads.getThroughputRatio();
        VBox left = Kept.column(6, caption("THE ROAD", FLOW_INFO + (roads.isCongested() ? "\n\n" + congestedWords(flow) : "")));

        // The hollow dot: where the road sites on site would leave it, by Build's own figure - served (0.7.41).
        BuildAdvice.Measure m = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        BuildScreen.RingWords ring = ui.buildScreen.ringWords(m, all);
        double then = ring.units() > 0 ? BuildAdvice.served(ui.game, m, BuildAdvice.onSite(ui.game, m)) : Double.NaN;
        boolean highways = roads.getHighwayCapacity() > 0;
        left.getChildren().add(flowCurve(served.share(), then, tone, plot, highways));
        // UX9: with a highway the curve and SERVED are the streets', and the flow every trip's average, the highways' trips free
        // (InfrastructureManager.getThroughputRatio()): the two figures stood side by side unexplained.
        String streets = pct(InfrastructureManager.throughputAtServed(served.share()));
        if (highways && !streets.equals(pct(flow))) {
            left.getChildren().add(Kept.scope("streets", () -> words("the curve is the streets', " + streets
                    + " there; the trips on the highways run free: " + pct(flow) + " over every trip", Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        }
        if (ring.units() > 0) {
            left.getChildren().add(Kept.scope("site", () -> {
                HBox site = Kept.row(6, icon(Icons.CRANE, Palette.BUILDING, 13),
                        words(ring.onSite() + " · the hollow dot is where they leave it", Palette.SIZE_BODY, Palette.BUILDING));
                site.setAlignment(Pos.CENTER_LEFT);
                return site;
            }));
        }
        left.getChildren().add(Kept.scope("capacity", () -> words("capacity " + people(roads.getCapacity()) + " trips a month: "
                + people(roads.getBuiltCapacity()) + " built + " + people(InfrastructureManager.BASE_CAPACITY) + " always there · room before it slows: "
                + (roads.getHeadroom() > 0 ? people(roads.getHeadroom()) + " trips, on the load the curve reads" : "none, past the free-flow line"),
                Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        return left;
    }

    /** WHAT IS ON IT: the three streams end to end as one bar on the road's own scale, each a door, and under it what each stream puts on and what is empty. */
    private VBox onTheRoad(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk) {
        double effective = walk.effective(), cap = roads.getCapacity();
        double scale = Math.max(effective, cap) * 1.05;
        List<ScaleRow> rows = List.of(ScaleRow.of("On the road", people(effective), streams(walk.onRoad())).strong()
                .tip("The load the curve reads: " + people(effective) + " trips against a capacity of " + people(cap)));
        List<Rule> rules = List.of(
                new Rule(cap, Palette.TEXT_HEAD, false, "capacity " + shortNumber(cap),
                        String.format("Capacity %s trips a month: %s built and %s always there.\nOpens Build's roads.",
                                people(cap), people(roads.getBuiltCapacity()), people(InfrastructureManager.BASE_CAPACITY)),
                        () -> ui.buildScreen.openOn(BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS))),
                new Rule(roads.getFreeFlowLoad(), Palette.TEXT_MUTED, true, "slows past " + shortNumber(roads.getFreeFlowLoad()),
                        "Past " + pct(InfrastructureManager.FREE_FLOW) + " of capacity the traffic slows, and the flow falls", null));
        VBox box = Kept.column(8, scaleRows(rows, scale, rules, narrow() ? 84 : 120, narrow() ? 56 : 84, 14));
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        for (Traffic s : Traffic.values()) {
            key.getChildren().add(Kept.scope(s, () -> keySwatch(streamColour(s), s.label().toLowerCase() + " " + shortNumber(walk.onRoad()[s.ordinal()]))));
        }
        box.getChildren().add(key);
        // UX9: the rows with nothing in them are one line naming them, not empty tracks.
        String nothing = nothingOnTheWalk(roads, walk);
        if (!nothing.isEmpty()) {
            boolean noCars = walk.carsAdd() <= 0;
            box.getChildren().add(Kept.<Node>scope("nothing", () -> noCars
                    ? infoLine(nothing, NO_CARS_INFO, true, Palette.SIZE_BODY, Palette.TEXT_MUTED, narrow() ? PanelPieces.CARD_WIDE : 700)
                    : words(nothing, Palette.SIZE_BODY, Palette.TEXT_MUTED)));
        }
        return ServicesScreen.card(box);
    }

    /** The templates a measure's ring lists that serve it, each as what one of it adds in the measure's own unit (BuildCard.served(): the road's own capacity; a line's riders). */
    private List<Double> oneAdds(BuildAdvice.Measure m) {
        List<Double> adds = new ArrayList<>();
        for (BuildingsTemplate t : BuildAdvice.templatesOf(BuildAdvice.category(BuildAdvice.ROADS), ui.game.getBuildingManager())) {
            if (!m.serves(t)) continue;
            double v = BuildCard.served(ui.game, m, t);
            if (v > 0) adds.add(v);
        }
        return adds;
    }

    /** "one adds 1.2k", "each adds 600 to 9.4k": what a building of the ring adds, from the templates' own figures; empty with none. */
    private static String addsWords(List<Double> adds, String unit) {
        if (adds.isEmpty()) return "";
        double low = java.util.Collections.min(adds), high = java.util.Collections.max(adds);
        return shortNumber(low).equals(shortNumber(high)) ? "one adds " + shortNumber(low) + unit : "each adds " + shortNumber(low) + " to " + shortNumber(high) + unit;
    }

    /** Choice 1, more road: Build's streets ring with what it reads, and what one road adds. */
    private VBox moreRoad(InfrastructureManager roads, List<CityNeeds.Need> all) {
        BuildAdvice.Measure m = BuildAdvice.Measure.of(BuildAdvice.Kind.ROADS);
        String adds = addsWords(oneAdds(m), " trips a month");
        return choiceCard(Icons.ROADS, Palette.PEOPLE, "More road",
                ui.buildScreen.ringWords(m, all).shortLine() + (adds.isEmpty() ? "" : " · " + adds),
                PanelPieces.buildFor(() -> ui.buildScreen.openOn(m)), null, null, false);
    }

    /** Choice 2, a tram line: the commuters it takes off the road, and what a line carries. */
    private VBox aTramLine(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk) {
        BuildAdvice.Measure transit = BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT);
        String adds = addsWords(oneAdds(transit), " riders");
        String now = walk.transitOff() > 0 ? shortNumber(walk.transitOff()) + " trips of commuters are off the road already" : "no commuter rides yet";
        return choiceCard(Icons.BUS, Palette.PEOPLE, "A tram line", "takes commuters off the road: " + now + (adds.isEmpty() ? "" : " · " + adds),
                PanelPieces.buildFor(() -> ui.buildScreen.openOn(transit)), null, null, false);
    }

    /** Choice 3, the railway for the bulk, which says why not yet while no station stands, and what it carries after. */
    private VBox theRailway(InfrastructureManager.RoadBreakdown walk) {
        ham.citybuildersim.sectors.Freight freight = ui.game.getSectors().freight();
        ham.citybuildersim.sectors.Freight.FirstStation first = freight.firstStationGap();
        String says = first != null
                ? String.format("the freight is %,.0f t a month from a first station (it wants %,.0f t): not yet", first.carry(), first.wants())
                : String.format("carries %,.0f t a month and takes %s trips off the road", FreightView.of(ui.game).rail().carried(), shortNumber(walk.freightOffTotal()));
        return choiceCard(Icons.LORRY, Palette.ORE, "A railway for the bulk", says,
                door("Freight", Palette.ACCENT, () -> open("Freight")), () -> open("Freight"),
                "Freight: the railway", first != null);
    }

    /** The walk's rows with nothing in them, named in one line (UX9): "no transit yet · nobody owns a car yet · no rail or highways yet"; empty when every row has something. */
    static String nothingOnTheWalk(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk) {
        List<String> none = new ArrayList<>();
        if (walk.transitOff() <= 0) none.add(roads.getTransitCapacity() <= 0 ? "no transit yet" : "nobody rides transit");
        if (walk.carsAdd() <= 0) none.add("nobody owns a car yet");
        if (walk.freightOffTotal() <= 0) none.add("no rail or highways yet");
        return String.join(" · ", none);
    }

    /** The flow curve, made once and told its figures (Kept; a curve outside a draw is a new one): `plot` px across, the wide page's or the card's; the `streets`' own where a highway stands. */
    static FlowCurve flowCurve(double served, double then, String tone, double plot, boolean streets) {
        FlowCurve curve = Kept.of(FlowCurve.class, () -> new FlowCurve(plot));
        curve.set(served, then, tone, streets);
        return curve;
    }

    /** The flow's (i): the old page's paragraph under its big figure, said in served since 0.7.41. */
    static final String FLOW_INFO = String.format("Every business in the city multiplies its output by its "
            + "flow, and so does construction. It is 100%% while the road serves %.0f%% of its traffic or more - "
            + "free flow ends at %.0f%% of its capacity - and then falls away - traffic does not degrade in a "
            + "straight line, which is why a road that coped last month can "
            + "gridlock after one more office opens. It never falls under %.0f%%: a gridlocked city still moves. "
            + "A business loses less of it while the city rides transit: a commuter on a tram is not in the jam.\n\n"
            + "What the road serves and how much it lets through are two measures of one state: under that line "
            + "the flow is %.0f%% of what it serves. The curve under this is the model's own.",
            CityNeeds.servedLines(CityNeeds.Kind.ROADS, CareType.NONE)[1] * 100,
            InfrastructureManager.FREE_FLOW * 100, InfrastructureManager.MIN_THROUGHPUT * 100,
            InfrastructureManager.FREE_FLOW * 100);

    /** The congested alert's words (P5), now the (i)'s second half. */
    static String congestedWords(double flow) {
        return String.format("Everything standing here is producing %.0f%% of what it "
                + "could. Build streets, build a highway if the load is freight, or "
                + "build transit if it is people - and look at the mix beside the curve before "
                + "deciding which.", flow * 100);
    }

    /** The three streams laid end to end from nothing, each a door to the page that relieves it. */
    List<Run> streams(double[] amounts) {
        List<Run> runs = new ArrayList<>();
        double at = 0;
        for (Traffic s : Traffic.values()) {
            double a = amounts[s.ordinal()];
            runs.add(Run.of(at, a, streamColour(s)).tip(s.label() + ": " + people(a) + " trips")
                    .go(() -> open(reliefPage(s))));
            at += a;
        }
        return runs;
    }

    /** The walk's (i). */
    static final String WALK_INFO = "Every building makes trips - its staff to and from work, its goods and its "
            + "bulk in and out - and that is the first row, by stream. Transit takes commuters off the road; the "
            + "cars add road for every commuter still driving; the railway and the highways take part of the "
            + "freight off. What is left is the last row, the load the curve reads. The solid line is the "
            + "capacity, the dashed one where the traffic starts to slow.";

    /** The car row's (i): the old page's car paragraph (P4). */
    static final String CARS_INFO = String.format(
            "A fully motorised city asks %.1f times the commuter road a city where "
            + "nobody drives does, and it only lands on the people who did not get "
            + "on a tram. The two answers are more tarmac and more transit, and "
            + "transit is the one that also stops the next household buying a car.",
            InfrastructureManager.CAR_LOAD_AT_SATURATION);

    /** ...and with nobody driving (P3). */
    static final String NO_CARS_INFO = "Nobody in this city owns one yet, so a commuter costs the road exactly "
            + "one trip and this network is the network it has always been. That "
            + "changes on its own as households get money past their cushion.";

    /** The stream cards' "costs" (P2, rewritten: a commuter is not always one). */
    static final String COSTS_INFO = "\"Costs\" is what one trip of this kind asks of the street once it is on "
            + "it: a lorry's after the highways and the railway have taken their share, a commuter's after the "
            + "cars - a commuter who drives asks the car factor in trips of road, one on a tram none, so the "
            + "commuters' figure is the two blended. \"Gets through\" differs between streams only when somebody "
            + "is on a tram: a lorry in a jam is in a jam, and a clerk on a metro is not.";

    /** The old Roads page, line by line, in its fold: the network, the streams' grid and the cars (B3's room and B6's costs fixed). */
    VBox roadsStatement(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk) {
        double capacity = roads.getCapacity(), effective = walk.effective();
        VBox c = column(statementHead("The network"),
                statementLine("Streets the city has built", String.format("%,.0f trips", roads.getBuiltCapacity())),
                statementLine("...and the ones that were always there",
                        String.format("%,.0f trips", InfrastructureManager.BASE_CAPACITY), Palette.TEXT_MUTED),
                statementTotal("Capacity", String.format("%,.0f trips a month", capacity), Palette.TEXT_HEAD),
                statementLine("Trips everything standing generates", String.format("%,.0f", roads.getLoad()), Palette.TEXT_MUTED),
                statementLine(roads.getLoad() > effective + 1
                                ? "...and what is left for the road, after transit, cars, highways and rail"
                                : "What is actually being asked of it",
                        String.format("%,.0f", effective)),
                statementLine("Room before it starts to slow", String.format("%,.0f", roads.getHeadroom())),
                statementLine("Of it built for lorries", String.format("%.0f%%", roads.getHighwayShare() * 100),
                        Palette.TEXT_MUTED),
                statementHead("What is on it"));
        javafx.scene.layout.GridPane mix = grid(new double[] {150, 100, 70, 100, 100}, rightAfterFirst(5));
        gridHead(mix, "", "trips", "share", "costs a trip", "gets through");
        int line = 1;
        for (Traffic stream : Traffic.values()) {
            mix.add(gridCell(stream.label(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, line);
            mix.add(gridCell(String.format("%,.0f", roads.getLoad(stream)), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, line);
            mix.add(gridCell(String.format("%.0f%%", roads.getShareOf(stream) * 100), Palette.TEXT_MUTED,
                    Palette.SIZE_CAPTION, true), 2, line);
            mix.add(gridCell(String.format("%.2fx", walk.costPerTrip(stream)), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 3, line);
            mix.add(gridCell(String.format("%.0f%%", roads.throughputOf(stream) * 100), Palette.TEXT_MUTED,
                    Palette.SIZE_CAPTION, true), 4, line);
            line++;
        }
        c.getChildren().addAll(mix, statementNote(COSTS_INFO));

        double owned = roads.getCarOwnership();
        c.getChildren().add(statementHead("And the cars"));
        // Kept (KP2): the cars' lines come and go with the cars, a scope each.
        if (owned <= 0) {
            c.getChildren().add(Kept.scope("no cars", () -> statementNote(NO_CARS_INFO)));
        } else {
            c.getChildren().addAll(Kept.scope("cars", () -> List.<Node>of(
                    statementLine("Cars per household", String.format("%.0f%%", owned * 100)),
                    statementLine("What one driving commuter now costs the road", String.format("%.2f trips", walk.carFactor())),
                    statementLine("Commuters still driving",
                            String.format("%,.0f of %,.0f", walk.driving(), walk.raw()[Traffic.COMMUTERS.ordinal()])),
                    statementLine("...costing the road", String.format("%,.0f trips", walk.onRoad()[Traffic.COMMUTERS.ordinal()])),
                    statementLine("Commuters on a tram", String.format("%,.0f", walk.transitOff())),
                    statementTotal("What the road would carry with nobody driving",
                            String.format("%,.0f trips", walk.withoutCars()), Palette.TEXT_HEAD),
                    statementNote(CARS_INFO))));
        }
        return c;
    }

    /**
     * The flow curve (0.7.29): the road's flow against what it serves (0.7.41;
     * against how full it was until then), from nothing to CURVE_MAX - the
     * model's own curve (InfrastructureManager.throughputAtServed()) as a line
     * over the one verdict's three bands along its foot (red at or under
     * 1/FREE_FLOW served, amber to 1/STRAINED, green past it - NEEDS YOU's
     * lines read the other way up), so better is to the right - the city's
     * dot on it with its two figures dropped to the axes, and, with road sites
     * on site, a hollow pink dot where they would leave it. A dot past the
     * scale sits at its edge with a "›".
     *
     * <p>Kept (KP2): a picture made once, with its parts, and told each
     * month's figures by set(); it asks for a layout only when the served
     * share moved. Its constructor makes its parts with new, never through Kept.
     */
    static final class FlowCurve extends javafx.scene.layout.Pane {
        /** The plot's width on the wide page (UX9: the panel's is its card's less the axes' room), its height, and the room for the axes' figures at its left and under it. */
        static final double W = 270;
        private static final double H = 104, LEFT = 38, TOP = 10, BOTTOM = 18, RIGHT = 16, DOT = 5;
        /** The plot's width in this curve. */
        private final double plot;
        private final Label useLabel, flowLabel, xLow, xHigh, yHigh, yLow, over;
        private final javafx.scene.shape.Line xAxis, yAxis, down, across;
        private final Region[] bands = new Region[3];
        private final Tooltip[] bandTips = new Tooltip[3];
        private final javafx.scene.shape.Polyline curve;
        private final javafx.scene.shape.Circle hollow, dot;
        private final Tooltip hollowTip, dotTip;
        /** Where the dot's drops meet the axes. */
        private double dotX, dotY;
        /** What the curve was last told: the road's served share, the lines it was drawn against, the dot's colour. */
        private double served = Double.NaN;
        private double[] lines;
        private String tone;
        /** Whether the hollow dot is among the children, and whether the curve has been told anything yet. */
        private boolean hollowShown, told;

        /** Its parts, made once in its life (Kept: a kept curve is told each month's figures by set()), its plot `plot` px across. */
        FlowCurve(double plot) {
            this.plot = plot;
            xAxis = new javafx.scene.shape.Line(LEFT, TOP + H + .5, LEFT + plot, TOP + H + .5);
            yAxis = new javafx.scene.shape.Line(LEFT - .5, TOP, LEFT - .5, TOP + H);
            for (javafx.scene.shape.Line l : new javafx.scene.shape.Line[] {xAxis, yAxis}) {
                l.setStroke(javafx.scene.paint.Color.web(Palette.EDGE));
            }
            for (int k = 0; k < 3; k++) {
                bands[k] = new Region();
                bandTips[k] = new Tooltip();
                Tooltip.install(bands[k], bandTips[k]);
            }
            curve = new javafx.scene.shape.Polyline();
            curve.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_LABEL));
            curve.setStrokeWidth(2);
            curve.setFill(null);
            Kept.give(curve.mouseTransparentProperty(), true);

            down = new javafx.scene.shape.Line();
            across = new javafx.scene.shape.Line();
            for (javafx.scene.shape.Line l : new javafx.scene.shape.Line[] {down, across}) {
                l.setStroke(javafx.scene.paint.Color.web(Palette.TEXT_MUTED));
                l.getStrokeDashArray().addAll(3.0, 3.0);
                Kept.give(l.mouseTransparentProperty(), true);
            }

            hollow = new javafx.scene.shape.Circle(DOT);
            hollow.setFill(null);
            hollow.setStroke(javafx.scene.paint.Color.web(Palette.BUILDING));
            hollow.setStrokeWidth(1.5);
            hollowTip = new Tooltip();
            Tooltip.install(hollow, hollowTip);

            dot = new javafx.scene.shape.Circle(DOT);
            dot.setFill(javafx.scene.paint.Color.web(Palette.TEXT_HEAD));
            dot.setStrokeWidth(2);
            dotTip = new Tooltip();
            Tooltip.install(dot, dotTip);

            useLabel = label(Palette.TEXT_HEAD);
            flowLabel = label(Palette.TEXT_HEAD);
            xLow = label(Palette.TEXT_MUTED);
            xHigh = label(Palette.TEXT_MUTED);
            yHigh = label(Palette.TEXT_MUTED);
            yLow = label(Palette.TEXT_MUTED);
            over = label(Palette.TEXT_HEAD);

            double wide = LEFT + plot + RIGHT, tall = TOP + H + BOTTOM;
            setMinSize(wide, tall);
            Pieces.prefSize(this, wide, tall);
            setMaxSize(wide, tall);
        }

        /**
         * What the curve draws now: the road's served share, the served share the road sites on site
         * would leave it at (NaN with none), and the colour of the verdict on the dot. Laid out again
         * only when the served share moved, since only that moves the dot and its figures.
         */
        void set(double served, double then, String tone, boolean streets) {
            double u = Double.isNaN(served) ? 0 : Math.max(0, served);
            double f = InfrastructureManager.throughputAtServed(u);
            double span = 1 - InfrastructureManager.MIN_THROUGHPUT;
            double[] lines = CityNeeds.servedLines(CityNeeds.Kind.ROADS, CareType.NONE);

            // The one verdict's lines along the foot (0.7.41; NEEDS YOU's on the load, as the band meter drew them, since 0.30)
            // and the curve over them: drawn from the lines alone, so told again only if the lines moved.
            if (this.lines == null || !java.util.Arrays.equals(lines, this.lines)) {
                this.lines = lines.clone();
                double[] cuts = {0, lines[1], lines[0], CURVE_MAX};
                String[] tones = {Palette.BAD, Palette.WARN, Palette.GOOD};
                for (int k = 0; k < 3; k++) {
                    Region band = bands[k];
                    band.setStyle("-fx-background-color: " + tint(tones[k], .30) + ";");
                    band.relocate(x(cuts[k]), TOP + H - 5);
                    Pieces.prefSize(band, x(cuts[k + 1]) - x(cuts[k]), 5);
                    band.resize(x(cuts[k + 1]) - x(cuts[k]), 5);
                    bandTips[k].setText(k == 0 ? CityNeeds.servedPct(lines[1]) + " " + CityNeeds.SERVED
                                       + " or less: congested, the flow falls"
                            : k == 1 ? CityNeeds.servedPct(lines[1]) + " to " + CityNeeds.servedPct(lines[0])
                                       + ": NEEDS YOU lists the road"
                            : "past " + CityNeeds.servedPct(lines[0]) + ": clear");
                }
                List<Double> points = new ArrayList<>();
                int n = 130;
                for (int k = 0; k <= n; k++) {
                    double at = CURVE_MAX * k / n;
                    // The knee where free flow ends, drawn on the line rather than between two samples.
                    if (k > 0 && CURVE_MAX * (k - 1) / n < lines[1] && at > lines[1]) {
                        points.add(x(lines[1]));
                        points.add(y(1, span));
                    }
                    points.add(x(at));
                    points.add(y(InfrastructureManager.throughputAtServed(at), span));
                }
                curve.getPoints().setAll(points);
            }

            double dx = x(Math.min(u, CURVE_MAX)), dy = y(f, span);
            boolean moved = !told || u != this.served;
            this.served = u;
            dotX = dx;
            dotY = dy;
            down.setStartX(dx);
            down.setStartY(dy);
            down.setEndX(dx);
            down.setEndY(TOP + H);
            across.setStartX(LEFT);
            across.setStartY(dy);
            across.setEndX(dx);
            across.setEndY(dy);

            boolean showHollow = !Double.isNaN(then)
                    && Math.abs(Math.min(then, CURVE_MAX) - Math.min(u, CURVE_MAX)) > .005;
            if (showHollow) {
                double t = Math.max(0, then);
                hollow.setCenterX(x(Math.min(t, CURVE_MAX)));
                hollow.setCenterY(y(InfrastructureManager.throughputAtServed(t), span));
                hollowTip.setText("With the road sites on site finished: " + CityNeeds.servedPct(t) + " "
                        + CityNeeds.SERVED + " · " + pct(InfrastructureManager.throughputAtServed(t)) + " flow" + (streets ? " on the streets" : ""));
            }

            dot.setCenterX(dx);
            dot.setCenterY(dy);
            // Only when it moved: a Color made again is a new value to the property, and a repaint.
            if (!tone.equals(this.tone)) {
                this.tone = tone;
                dot.setStroke(javafx.scene.paint.Color.web(tone));
            }
            dotTip.setText("Today: " + CityNeeds.servedPct(u) + " " + CityNeeds.SERVED + " · " + pct(f) + " flow" + (streets ? " on the streets" : ""));

            useLabel.setText(CityNeeds.servedPct(u));
            flowLabel.setText(pct(f));
            xLow.setText("0%");
            xHigh.setText(pct(CURVE_MAX));
            yHigh.setText("100%");
            yLow.setText(pct(InfrastructureManager.MIN_THROUGHPUT));
            over.setText("›");
            Kept.give(over.visibleProperty(), u > CURVE_MAX);

            // The hollow dot is a child only while it is drawn, as it was when each month built the curve afresh.
            if (!told || showHollow != hollowShown) {
                List<Node> parts = new ArrayList<>();
                parts.add(xAxis);
                parts.add(yAxis);
                parts.addAll(java.util.Arrays.asList(bands));
                parts.add(curve);
                parts.add(down);
                parts.add(across);
                if (showHollow) parts.add(hollow);
                parts.add(dot);
                parts.addAll(List.of(xLow, xHigh, yHigh, yLow, useLabel, flowLabel, over));
                Kept.set(getChildren(), parts);
                hollowShown = showHollow;
            }
            told = true;
            if (moved) requestLayout();
        }

        private static Label label(String tone) {
            Label l = new Label();
            l.setStyle(Palette.figure(Palette.SIZE_CAPTION, tone));
            l.setMinWidth(Region.USE_PREF_SIZE);
            Kept.give(l.mouseTransparentProperty(), true);
            return l;
        }

        private double x(double served) { return LEFT + plot * Math.max(0, Math.min(CURVE_MAX, served)) / CURVE_MAX; }

        private static double y(double flow, double span) {
            return TOP + H * (1 - flow) / span;
        }

        @Override protected void layoutChildren() {
            double baseY = TOP + H + 3;
            // The dot's figures, where its drops meet the axes; the axes' own ends give way to them.
            double ux = dotX, fy = dotY;
            place(useLabel, ux - useLabel.prefWidth(-1) / 2, baseY);
            place(flowLabel, LEFT - 4 - flowLabel.prefWidth(-1), fy - flowLabel.prefHeight(-1) / 2);
            place(xLow, LEFT - xLow.prefWidth(-1) / 2, baseY);
            place(xHigh, LEFT + plot - xHigh.prefWidth(-1) / 2, baseY);
            place(yHigh, LEFT - 4 - yHigh.prefWidth(-1), TOP - yHigh.prefHeight(-1) / 2);
            place(yLow, LEFT - 4 - yLow.prefWidth(-1), TOP + H - yLow.prefHeight(-1) / 2);
            Kept.give(xLow.visibleProperty(), Math.abs(ux - LEFT) > 24);
            Kept.give(xHigh.visibleProperty(), Math.abs(ux - (LEFT + plot)) > 28);
            Kept.give(yHigh.visibleProperty(), Math.abs(fy - TOP) > 10);
            Kept.give(yLow.visibleProperty(), Math.abs(fy - (TOP + H)) > 10);
            place(over, LEFT + plot + 6, fy - over.prefHeight(-1) / 2);
        }

        private static void place(Label l, double x, double y) {
            double w = l.prefWidth(-1), h = l.prefHeight(-1);
            l.resizeRelocate(Math.max(0, x), Math.max(0, y), w, h);
        }
    }

    /* =====================================================================
       TRANSIT - and the one control on this tab (0.7.29; UX21)

       The page's question: how many ride, what stops more, and what does the
       fare do? On top, the ceiling that binds with Build on the transit ring.
       The commute as one bar: who rides, who takes the bus with a car, who
       walks and who drives, each with why (0.7.49). The three ceilings as
       lines, the lowest lit, each with what lifting it does. The fare as the
       page's one dial, then the cost line. One page method for both forms.
       ===================================================================== */


    /** The Transit page, in both forms (UX21). */
    void transitPage(VBox page) {
        InfrastructureManager roads = ui.game.getInfrastructureManager();
        EconomyManager econ = ui.game.getEconomyManager();
        TaxPolicy policy = econ.getTaxPolicy();
        BuildAdvice.Measure transit = BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT);

        // UX9: with nothing to ride and no line on site, one line and the one build button: no fare to set, no ceilings of zeros.
        if (roads.getTransitCapacity() <= 0 && !transitComing()) {
            page.getChildren().add(Kept.scope("none", this::noTransit));
            return;
        }
        if (roads.getTransitCapacity() <= 0) {
            // A line is on site: nobody rides yet, and the fare is the one thing to set before they do.
            page.getChildren().add(Kept.scope("hero none", () -> ServicesScreen.card(
                    infoLine("A line is on site: nobody rides until it stands.", NO_TRANSIT_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL,
                            narrow() ? PanelPieces.CARD_WIDE : 700),
                    PanelPieces.buildFor(() -> ui.buildScreen.openOn(transit)))));
            page.getChildren().add(Kept.scope("fare", () -> fareCard(roads, econ, policy)));
            return;
        }
        InfrastructureManager.RoadBreakdown walk = roads.roadBreakdown();
        page.getChildren().add(Kept.scope("alarm", () -> transitAlarm(roads, transit)));
        page.getChildren().add(Kept.scope("commute head", () -> heading("HOW THE " + people(roads.getLoad(Traffic.COMMUTERS)) + " COMMUTERS GO",
                RIDERS_INFO + "\n\n" + carsRideInfo(roads, policy), pct(roads.getRiderShare())
                        + " ride, at " + unitPrice(policy.chargedFare()) + " a ride")));
        page.getChildren().add(Kept.scope("commute", () -> commuteCard(roads, walk)));
        page.getChildren().add(Kept.scope("ceilings head", () -> heading("THREE CEILINGS, THE LOWEST WINS", CEILINGS_INFO, "riders a month")));
        page.getChildren().add(Kept.scope("ceilings", () -> ceilingsCard(roads, transit)));
        page.getChildren().add(Kept.scope("fare", () -> fareCard(roads, econ, policy)));
        double bill = econ.getTransitBill(), fares = econ.getTransitFares(), net = econ.getTransitNet();
        page.getChildren().add(Kept.scope("cost", () -> costLine("What transit costs the city",
                "the bill " + money(bill) + " a month, less its fares " + money(fares),
                NET_TO_THE_CITY, signedTight(Math.abs(net), net > 0), Palette.TEXT_HEAD)));
    }

    /** The ceiling that binds, on top: the riders it holds them at, the three ceilings in a line, and Build on the transit ring. */
    private HBox transitAlarm(InfrastructureManager roads, BuildAdvice.Measure transit) {
        double lowest = roads.getTransitCeiling();
        int binds = roads.getTransitBinding();
        String head = (binds == 0 ? "The vehicles hold" : binds == 1 ? "The road under the lines holds" : "The most a city's lines reach holds")
                + " the riders at " + people(lowest);
        boolean held = lowest < roads.getLoad(Traffic.COMMUTERS);
        return alarmCard(Icons.BUS, held ? Palette.WARN : null, head,
                "Of three ceilings the lowest wins: the vehicles could carry " + people(roads.getTransitCapacity()) + ", the road under them allows "
                        + people(roads.getTransitRoadCeiling()) + ", and " + pct(InfrastructureManager.TRANSIT_MAX_SHARE)
                        + " of each group is the most a city's lines reach: " + people(roads.getTransitShareCeiling()) + ".",
                PanelPieces.buildFor(() -> ui.buildScreen.openOn(transit)));
    }

    /** A line with its swatch (UX21): the colour in the bar, the reason in words, and the figure at the right. */
    private HBox swatchLine(String colour, String name, String figure) {
        Label n = Kept.label(name);
        n.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        n.setWrapText(true);
        n.setMinWidth(0);
        Label f = Kept.label(figure);
        f.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_BODY));
        f.setMinWidth(Region.USE_PREF_SIZE);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Region swatch = Kept.region();
        swatch.setMinSize(10, 10);
        swatch.setPrefSize(10, 10);
        swatch.setMaxSize(10, 10);
        swatch.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
        HBox row = Kept.row(8, swatch, n, gap, f);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * THE COMMUTE as one bar: who rides whatever the fare, who takes the bus with a car, who walks and who drives, and under it each
     * with why - the model's own split (InfrastructureManager's captive, choice, walking and driving commuters, 0.7.49).
     */
    private VBox commuteCard(InfrastructureManager roads, InfrastructureManager.RoadBreakdown walk) {
        double riding = roads.getCaptiveRiders(), chose = roads.getChoiceRiders(), walking = roads.getWalking(), drivers = roads.getDrivers();
        SegmentBar bar = segmentBar(List.of(
                new Segment(riding, Palette.PEOPLE, false, null, "ride " + shortNumber(riding),
                        people(riding) + " have no car of their own and a line reaches them: they ride whatever the fare", null),
                new Segment(chose, Palette.PEOPLE_LIGHT, false, null, null,
                        people(chose) + " own a car and chose the bus", null),
                new Segment(walking, Palette.TEXT_MUTED, false, null, "walk " + shortNumber(walking),
                        people(walking) + " have no car and no line near them or no seat", null),
                new Segment(drivers, Palette.ORE, false, null, "drive " + shortNumber(drivers),
                        people(drivers) + " chose the car", null)), 0, List.of(), 0, 18);
        VBox lines = Kept.column(3,
                swatchLine(Palette.PEOPLE, "no car of their own, in reach of a line: ride whatever the fare (" + pct(roads.getCaptiveShare()) + " have no car)",
                        people(riding)),
                swatchLine(Palette.PEOPLE_LIGHT, "with a car, chose the bus (" + people(roads.getOwnerCommuters()) + " own one)", people(chose)),
                swatchLine(Palette.TEXT_MUTED, "no car, no line near them or no seat: walk", people(walking)),
                swatchLine(Palette.ORE, "with a car, chose the car: drive", people(drivers)));
        return ServicesScreen.card(bar, lines, words("driving, the " + people(roads.getTransitRiders()) + " riders would add "
                + shortNumber(walk.ridersAsDrivers()) + " trips to a road already serving " + CityNeeds.servedPct(roads.getServed()),
                Palette.SIZE_BODY, Palette.TEXT_LABEL));
    }

    /**
     * The three ceilings as lines (UX21): the commuters, each ceiling with its figure, the lowest lit, and under each what lifting it does -
     * the first from what a line of the ring carries, the second from the road's own multiple, the third from the model's share.
     */
    VBox ceilingsCard(InfrastructureManager roads, BuildAdvice.Measure transit) {
        double commuters = roads.getLoad(Traffic.COMMUTERS);
        double stock = roads.getTransitCapacity(), road = roads.getTransitRoadCeiling(), share = roads.getTransitShareCeiling();
        int binds = roads.getTransitBinding();
        String[] names = {"the vehicles could carry",
                String.format("the road under them allows (%.0f× street capacity)", InfrastructureManager.TRANSIT_NEEDS_ROAD),
                pct(InfrastructureManager.TRANSIT_MAX_SHARE) + " of each group, the most a city's lines reach"};
        String adds = addsWords(oneAdds(transit), " riders");
        String[] lifts = {"Lifting it: build vehicles" + (adds.isEmpty() ? "" : "; " + adds),
                String.format("Lifting it: build roads; each trip of street capacity lets %.0f riders ride", InfrastructureManager.TRANSIT_NEEDS_ROAD),
                "Nothing built lifts it: it is the most of a group a city's lines reach"};
        double[] at = {stock, road, share};
        VBox lines = Kept.column(3, PanelPieces.line("Commuters", people(commuters), Palette.TEXT_HEAD, false));
        for (int k = 0; k < 3; k++) {
            final int row = k;
            lines.getChildren().add(Kept.scope("ceiling " + k, () -> Kept.column(1,
                    PanelPieces.line(names[row] + (row == binds ? "  · lowest" : ""), people(at[row]), row == binds ? Palette.PEOPLE : null, false),
                    PanelPieces.note(lifts[row], row == binds ? Palette.TEXT_LABEL : Palette.TEXT_MUTED))));
        }
        lines.getChildren().add(PanelPieces.line("Riders", people(roads.getTransitRiders()), Palette.TEXT_HEAD, true));
        return ServicesScreen.card(lines, PanelPieces.note("Build's transit ring reads " + CityNeeds.servedPct(roads.getTransitServed()) + " " + CityNeeds.SERVED
                + ": room on the stock for " + CityNeeds.servedPct(roads.getTransitServed()) + " of commuters.", Palette.TEXT_MUTED));
    }

    /** Whether a transit line is on site (UX9): the fare is drawn once there is something to ride, or a line coming. */
    boolean transitComing() {
        for (long n : BuildAdvice.onSite(ui.game, BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT)).values()) if (n > 0) return true;
        return false;
    }

    /** What Transit says with no line standing and none on site (UX9): one line, in both forms. */
    static final String NO_TRANSIT = "No transit line stands; nothing is spent and nobody rides.";

    /** Transit with nothing built (UX9): the one line, its (i), and the one build button. */
    VBox noTransit() {
        return ServicesScreen.card(infoLine(NO_TRANSIT, NO_TRANSIT_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL,
                        narrow() ? PanelPieces.CARD_WIDE : 700),
                PanelPieces.buildFor(() -> ui.buildScreen.openOn(BuildAdvice.Measure.of(BuildAdvice.Kind.TRANSIT))));
    }

    /** The no-transit card's (i) (P6). */
    static final String NO_TRANSIT_INFO = "This city has built no transit at all. A Bus Network is the cheap rung "
            + "and a Metro Line is the one that carries a city; all three are on the "
            + "Build tab under Infrastructure. Until one is standing the fare "
            + "charges nobody anything.";

    /** The ceilings' (i) (P7). */
    static final String CEILINGS_INFO = "A city that builds a metro and no streets gets a metro nobody can reach, "
            + "and no city on earth puts everybody on public transport. Those are the "
            + "second and third lines. The first is the only one a player buys.";

    /**
     * The owners' row's (i) (P8, rewritten for 0.7.49): what a ride costs
     * against a journey's fuel and the share that choose the bus on it
     * (InfrastructureManager.ownersChoosingAt()), and what the remembered
     * commute adds (ownersRidingAt()).
     */
    static String carsRideInfo(InfrastructureManager roads, TaxPolicy policy) {
        double dial = policy.getTransitFare();
        double chose = roads.ownersChoosingAt(dial), ride = roads.ownersRidingAt(dial);
        return String.format("%s against a journey's fuel %s: %s choose the bus on cost, and the jam adds "
                        + "the rest. The commute this city remembers is %s of free-flowing, so %s of the owners "
                        + "in reach would ride, and the seats the car-less leave carry %s of them. All on the bus "
                        + "at half the fuel's cost, all in the car at twice it.",
                dial <= 0 ? "A free ride" : "A ride " + unitPrice(policy.chargedFare()), unitPrice(roads.getFuelPerJourney()),
                pct(chose), pct(roads.getRememberedThroughput()), pct(ride), people(roads.getChoiceRiders()));
    }

    /** The riders' caption's (i) (0.7.49). */
    static final String RIDERS_INFO = "A household holds one car at most, so a couple's second earner and four of five "
            + "flatmates have none. Those with no car of their own ride whatever the fare if a line reaches them and "
            + "there is a seat, and walk if not - the seats go to them first. Owners weigh a ride against a journey's "
            + "fuel. The same share of each group lives in reach of a line.";

    /** The label of a net in the city's books, whichever way it falls (UX9): the sign is in the figure. */
    static final String NET_TO_THE_CITY = "Net to the city";

    /**
     * THE FARE on its dial card (0.7.38, the Policy spec's D18 step 6), as
     * Policy draws every dial: the reading and what a month of riding costs,
     * the ladder, and under it what the fare would do, before and after,
     * following the thumb - each row the model's own read at that fare
     * (fareEffects()) where the page multiplied riders by fares itself until
     * now - with the one sentence the preview owes behind its (i), and the
     * Apply once a fare is staged.
     */
    VBox fareCard(InfrastructureManager roads, EconomyManager econ, TaxPolicy policy) {
        double fare = policy.getTransitFare();
        double want = ui.policyScreen.staged("fare", fare);
        /*
         * IN TODAY'S MONEY (0.7.45; the UI spec's B7, D13): the dial is a ride's
         * price at founding prices, and the month charges it at the expected
         * price level the money constants are struck at - so the card, its
         * ladder and its Apply read the charged fare, and the dial's founding
         * figure and the level are behind the (i), as the floor card does.
         */
        double level = policy.getExpectedLevel();
        java.util.function.DoubleFunction<String> reads = r -> r <= 0 ? "free" : unitPrice(r * level);
        // ...to the cap in today's unit (B6, 0.7.47), as TaxPolicy.setTransitFare() holds it.
        Ladder ladder = ui.policyScreen.ownLadder("fare", fare, 0,
                policy.maxTransitFare(), policy.maxTransitFare() / 20, reads);
        /*
         * ...AND THE ANCHOR ON THE CARD (0.7.49): the dial's founding price
         * and the level it is charged at, which the (i) alone carried; and a
         * third line, what the fare is weighed against and who it weighs on -
         * a drive's fuel, and a month's pass against an unskilled household's
         * take-home (the transit spec's risk 1: a commuter with no car pays
         * whatever the fare is).
         */
        return dialCard(new Levers.DialCard(Icons.BUS, Palette.PEOPLE, "THE FARE", fareInfo(policy),
                        fare <= 0 ? "free" : unitPrice(policy.chargedFare()) + " a ride",
                        // UX9: the ride in today's money (the reading above) and against a drive's fuel in per cent; the dial's founding price
                        // and the price level it is scaled by - the drift of every price - stay in the (i), not as a multiplier on the card.
                        fare <= 0 ? "free: nobody pays to ride"
                                : money(policy.monthlyFare()) + " a month for " + String.format("%.0f", TaxPolicy.JOURNEYS_A_MONTH)
                                  + " journeys" + (roads.getFuelPerJourney() > 0
                                        ? " · a ride costs " + pct(policy.chargedFare() / roads.getFuelPerJourney()) + " of a drive's fuel" : ""),
                        List.of(words(fareWeighs(roads, policy), narrow() ? Palette.SIZE_BODY : Palette.SIZE_LABEL, Palette.TEXT_LABEL)),
                        ladder, want, fareEffects(roads, econ),
                        "this month's ceilings at the new fare - the second round is not in it", PREVIEW_INFO,
                        ui.policyScreen.applyFoot("fare", want <= 0 ? "Make it free" : "Set the fare to " + unitPrice(want * level),
                                () -> policy.setTransitFare(want))),
                narrow() ? PanelPieces.CARD_WIDE : FARE_LADDER, true);
    }

    /**
     * The fare card's third line (0.7.49): a drive's fuel a journey, as the
     * month struck it at the exchange rate, and a month's pass as a share of
     * an unskilled household's take-home - its row's take-home over its
     * households (HouseholdAccounts.getRowDisposable()).
     */
    String fareWeighs(InfrastructureManager roads, TaxPolicy policy) {
        HouseholdAccounts books = ui.game.getHouseholds();
        int unskilled = PayTier.UNSKILLED.ordinal();
        double homes = books.getRowHouseholds(unskilled);
        double takeHome = homes > 0 ? books.getRowDisposable(unskilled) / homes : 0;
        String fuel = "a drive's fuel: " + unitPrice(roads.getFuelPerJourney()) + " a journey at today's exchange rate";
        if (!(takeHome > 0) || policy.getTransitFare() <= 0) return fuel;
        return fuel + " · a month's pass is " + String.format("%.1f%%", policy.monthlyFare() / takeHome * 100)
                + " of an unskilled household's take-home";
    }

    /** The fare's (i) with the dial behind it (0.7.45): its founding figure and the level it is charged at. */
    static String fareInfo(TaxPolicy policy) {
        return FARE_INFO + String.format(" The dial is set at founding prices - %s a ride - and charged at the price level"
                        + " people expect, %s this month (what money constants are struck at): %s.",
                unitPrice(policy.getTransitFare()), Formats.factor(policy.getExpectedLevel()), unitPrice(policy.chargedFare()));
    }

    /** The fare's ladder, and its effects under it: the card is one of two across the page. */
    static final double FARE_LADDER = 520;

    /**
     * What the fare would do at any value of its thumb (pure: the probe reads
     * them), each the model's read at that fare against this month's: the
     * riders (InfrastructureManager.ridersAt()) and the car owners among them
     * (choiceRidersAt(), 0.7.49), a month of fares from them
     * (faresAt()), what the system then costs the city net
     * (EconomyManager.transitNetAt()), and the trips the change puts back
     * onto the road (backOnTheRoadAt()). Area colours, never a verdict: a
     * dear fare and a free one are both a policy.
     */
    java.util.function.DoubleFunction<List<Pieces.Effect>> fareEffects(InfrastructureManager roads, EconomyManager econ) {
        // The riders' (i) splits them (0.7.49): the car-less ride at any fare, the owners choose.
        String split = String.format("This month %s of the riders have no car of their own and ride whatever the fare; "
                        + "%s are car owners who chose the bus. A fare moves only the owners.",
                Money.people(roads.getCaptiveRiders()), Money.people(roads.getChoiceRiders()));
        return v -> List.of(
                Pieces.Effect.of("Riders", roads.getTransitRiders(), roads.ridersAt(v), Money::people)
                        .colour(Palette.PEOPLE).info(split),
                Pieces.Effect.of("Car owners on the bus", roads.getChoiceRiders(), roads.choiceRidersAt(v), Money::people)
                        .colour(Palette.PEOPLE),
                Pieces.Effect.of("Fares collected, a month", econ.getTransitFares(), roads.faresAt(v), Money::money)
                        .delta(PolicyScreen::moneyMove),
                Pieces.Effect.of("What it costs the city, net, a month", econ.getTransitNet(),
                        econ.transitNetAt(roads.faresAt(v)), PolicyScreen::amount).delta(PolicyScreen::moneyMove),
                Pieces.Effect.of("Trips back onto the road", 0, roads.backOnTheRoadAt(v), InfrastructureScreen::trips)
                        .colour(Palette.PEOPLE));
    }

    /** Trips put onto the road, signed with a true minus for trips taken off it: "+1,240 trips", "−310 trips", "none". */
    static String trips(double n) {
        if (Math.abs(n) < .5) return "none";
        return String.format("%+,.0f trips", n).replace('-', '\u2212');
    }

    /** The fare's (i) (P9). */
    static final String FARE_INFO = "A FARE IS A PRICE TO CAR OWNERS AND A CHARGE TO EVERYONE ELSE. Commuters with no car "
            + "of their own ride whatever it costs if a line reaches them; owners weigh it against a journey's fuel - all "
            + "on the bus at half its cost, all in the car at twice it. A dearer fare takes more money and puts owners "
            + "back on the road; it does not empty the buses.";

    /** The preview's (i) (P10). */
    static final String PREVIEW_INFO = "The riders line is this month's ceilings at the new fare, which is the "
            + "honest half of the preview. The half it cannot do is the second round: "
            + "a road that gets worse puts some of them back on the tram, and a road "
            + "that clears takes more of them off it. Both take a few months.";

    /* =====================================================================
       THE RAILWAY - the twelfth sector, and the only mode the city does not
       own (0.7.29)

       The page's question: is the railway worth it to this city? The month's
       lorry bill - what the tonnes that crossed would have cost by road - as
       one bar split three ways: what the railway billed at home, what still
       went abroad with the lorries, and what the city's shippers kept. Then
       its track and trains, what it hauls, and its business.
       ===================================================================== */

    /** What the Rail division says with no track laid (UX9: one line and the one build button, in both forms; the bill follows only while something crossed). */
    static final String NO_TRACK = "Nobody has laid a line: every tonne leaves by lorry, and the freight is paid to the world.";

    /** The quote against its floor and the lorry's rate, as a gauge. */
    SegmentBar quoteGauge(double quote, double width) {
        return segmentBar(List.of(Segment.of(Math.min(1, quote), Palette.BUSINESS)), 1,
                List.of(new Tick(ham.citybuildersim.sectors.Freight.RAIL_FLOOR, Palette.TEXT_MUTED, 1,
                                "its floor " + pct(ham.citybuildersim.sectors.Freight.RAIL_FLOOR),
                                "It never quotes under this: freight needs profit"),
                        new Tick(1, Palette.TEXT_HEAD, 2, "a lorry", "It can never charge more than a lorry")),
                width, 10);
    }

    /** What the railway's quote is set from, in the (i) line under its gauge. */
    HBox quoteLine() {
        return infoLine(String.format("set monthly from its costs + %.1f%% on its track", ham.citybuildersim.sectors.Freight.TARGET_RETURN * 100),
                QUOTE_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.CARD_WIDE - 30 : 300);
    }

    /** The Rail division, in both forms (UX9: with no track one line and the build button, and the bill only while something crossed; in the panel the figures first, the cards stacked). */
    void railwayPage(VBox page) {

        ham.citybuildersim.sectors.Freight rail = ui.game.getSectors().freight();
        InfrastructureManager roads = ui.game.getInfrastructureManager();
        double track = rail.trackTonnes();

        // Kept (KP2): the hero is two different cards, keyed by which; the cards come and go with the track.
        if (track <= 0) {
            page.getChildren().add(Kept.scope("hero none", () -> ServicesScreen.card(
                    infoLine(NO_TRACK, NO_TRACK_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.CARD_WIDE - 30 : 700),
                    PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.RAIL)))));
            if (rail.getTruckBill() > 0) page.getChildren().add(Kept.scope("bill", () -> ServicesScreen.card(freightBill(rail))));
        } else if (narrow()) {
            double quote = rail.getQuote();
            page.getChildren().add(Kept.scope("page figures", () -> PanelPieces.figures(List.of(
                    PanelPieces.Figure.of("RAILWAY CHARGES", pct(quote), Palette.TEXT_HEAD, "of a lorry"),
                    PanelPieces.Figure.of("TRACK", String.format("%,.0f t", track), Palette.TEXT_HEAD, "a month of track"),
                    PanelPieces.Figure.of("CROSSED", String.format("%,.0f t", rail.getTradeTonnes()), Palette.TEXT_HEAD, "the boundary, both ways"),
                    PanelPieces.Figure.of("BILLED AT HOME", money(rail.getHaulageBilled()), Palette.TEXT_HEAD, "by the railway")))));
            page.getChildren().add(Kept.scope("quote", () -> ServicesScreen.card(quoteGauge(quote, PanelPieces.CARD_WIDE - 30), quoteLine())));
            page.getChildren().add(Kept.scope("bill", () -> ServicesScreen.card(freightBill(rail))));
            page.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(true, 3, List.of(
                    Kept.scope("track", () -> trackCard(rail)),
                    Kept.scope("hauls", () -> haulsCard(rail)),
                    Kept.scope("business", () -> businessCard(rail))))));
        } else {
            page.getChildren().add(Kept.scope("hero", () -> {
                double quote = rail.getQuote();
                VBox left = Kept.column(8, caption("WHAT THE RAILWAY CHARGES", null),
                        pairLine(pct(quote), Palette.TEXT_HEAD, "of a lorry", null, null, null),
                        quoteGauge(quote, 260), quoteLine());
                return heroCard(left, 300, freightBill(rail));
            }));
            page.getChildren().add(Kept.scope("cards", () -> {
                javafx.scene.layout.GridPane cards = equalColumns(3, TILE_GAP);
                cards.add(Kept.scope("track", () -> trackCard(rail)), 0, 0);
                cards.add(Kept.scope("hauls", () -> haulsCard(rail)), 1, 0);
                cards.add(Kept.scope("business", () -> businessCard(rail)), 2, 0);
                return cards;
            }));
        }
        page.getChildren().add(Kept.scope("rule", () -> infoLine(String.format("It will not lay a line it cannot fill to %.0f%%, "
                        + "which is why a town does not get a spur.",
                ham.citybuildersim.sectors.Freight.MIN_LINE_UTILISATION * 100),
                LINE_RULE_INFO, true, narrow() ? Palette.SIZE_BODY : Palette.SIZE_LABEL, Palette.TEXT_MUTED, narrow() ? PanelPieces.CARD_WIDE : 600)));
        if (!narrow()) {
            page.getChildren().add(Kept.scope("details", () -> details("railway",
                    "the track, the hauling and the business, line by line",
                    detailsOpen, ui::redraw, () -> railwayStatement(rail, roads))));
        }
    }

    /** The quote's (i) (P12). */
    static final String QUOTE_INFO = "Of what a lorry would charge for the same tonne. The railway is a "
            + "private business: it sets this itself, every month, from what the "
            + "month cost it to run plus a return on the track it has sunk - and "
            + "it can never charge more than a lorry, because nobody would pay. It walks a quarter of the way "
            + "to where it should be each month, so the needle moves.";

    /** No track (P11). */
    static final String NO_TRACK_INFO = "Nobody has laid a line in this city, so every tonne that leaves "
            + "it leaves by lorry and the whole of the freight wedge is paid to "
            + "the world. A Rail Spur is on the Build tab.";

    /** The line rule (P17). */
    static final String LINE_RULE_INFO = String.format(
            "It will not lay a line it cannot fill to %.0f%%, which is why a town does "
            + "not get a spur. The full set of books is on the Sector economy tab, where "
            + "every sector's are.", ham.citybuildersim.sectors.Freight.MIN_LINE_UTILISATION * 100);

    /** The bill three ways (P21, rewritten: what neither is paid is kept, not paid abroad). */
    static final String BILL_INFO = "The month's lorry bill is what the tonnes that crossed the city's boundary "
            + "would have cost entirely by lorry. It is three things. Billed at home is the railway's revenue, "
            + "for the part it carried, and it stays in the city - somebody's wages, somebody's profit. Paid "
            + "abroad is what the lorries - and, with a port, the ships - were paid for the part it did not "
            + "carry, and it leaves the city with the cargo. Kept is what neither is paid: the railway's quote under the lorry rate, on what it "
            + "carried. Billed at home and kept stay in the city: that is the difference a railway makes to the "
            + "trade balance, before it makes any difference to the road.";

    /** The month's freight bill, three ways: one bar as long as the lorry bill, its key with the figures, and the fuel. */
    VBox freightBill(ham.citybuildersim.sectors.Freight rail) {
        double truck = rail.getTruckBill(), home = rail.getHaulageBilled(), abroad = rail.getPaidAbroad(), kept = rail.getKept();
        boolean split = Double.isFinite(abroad);
        List<Segment> parts = new ArrayList<>();
        parts.add(new Segment(home, Palette.BUSINESS, false, null, null, "billed at home " + money(home), null));
        if (split) {
            parts.add(new Segment(abroad, Palette.ORE, false, null, null, "paid abroad " + money(abroad), null));
            parts.add(new Segment(kept, Palette.MONEY, true, null, null, "kept " + money(kept), null));
        } else {
            // A save from before the split was kept: the rest of the bill, unsplit until a month runs.
            parts.add(new Segment(Math.max(0, truck - home), Palette.TEXT_SPENT, true, null, null,
                    "paid abroad or kept: " + UNKNOWN_YET, null));
        }
        SegmentBar bar = segmentBar(parts, truck > 0 ? truck : 1, List.of(), 0, 22);
        // Kept (KP2): the key's swatches and the two lines at the foot come and go, a scope each.
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        key.getChildren().add(Kept.scope("home", () -> keySwatch(Palette.BUSINESS, "billed at home " + money(home))));
        if (split) {
            key.getChildren().addAll(Kept.scope("abroad", () -> keySwatch(Palette.ORE, "paid abroad " + money(abroad))),
                    Kept.scope("kept", () -> keySwatch(Palette.MONEY, "kept " + money(kept))));
        } else {
            key.getChildren().add(Kept.scope("unsplit", () -> keySwatch(Palette.TEXT_SPENT, "paid abroad or kept: " + UNKNOWN_YET)));
        }
        VBox box = Kept.column(8, caption("THE MONTH'S FREIGHT BILL, THREE WAYS", BILL_INFO),
                figureLine(String.format("%,.0f t", rail.getTradeTonnes()), "crossed the boundary · by lorry it would have cost",
                        money(truck), ""),
                bar, key);
        if (rail.getFuelBill() > 0) {
            box.getChildren().add(Kept.scope("diesel", () -> words(money(rail.getFuelBill()) + " of the railway's own bill is diesel"
                    + abroadWords(rail.getFuelBill(), rail.getFuelImported(), " bought abroad"),
                    Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        if (truck <= 0) {
            box.getChildren().add(Kept.scope("nothing", () -> words("Nothing crossed the boundary last month.",
                    Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        return box;
    }

    /** TRACK AND TRAINS: the track, the sets against what it needs, what it can carry, and the trains it is short or the ones it wears out. */
    VBox trackCard(ham.citybuildersim.sectors.Freight rail) {
        double fleet = rail.fleet(), needs = rail.setsNeeded(), shortBy = rail.bid(Good.ROLLING_STOCK);
        VBox card = ServicesScreen.card(cardHead(Icons.RAIL, Palette.BUSINESS, "Track and trains", null),
                figureLine(String.format("%,.0f t", rail.trackTonnes()), "a month of track"),
                supplyBar(needs, fleet, fleet, Palette.BUSINESS, "needed", null,
                        String.format("%,.1f wagon sets of %,.1f needed", fleet, needs), 0, 10),
                words(String.format("%,.0f of %,.0f wagon sets · carries %,.0f t a month", fleet, needs, rail.getCapacityTonnes()),
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        // Kept (KP2): the card's last line is one of two, a scope each.
        if (shortBy > 1e-9) {
            card.getChildren().add(Kept.scope("short", () -> {
                HBox line = Kept.row(Palette.GAP, chip(String.format("%,.1f sets short", shortBy), Palette.WARN),
                        infoButton(String.format(
                                "Track with no locomotives carries nothing. This railway is holding "
                                + "%,.0f tonnes of line it cannot run, because a wagon set moves %,.0f "
                                + "tonnes a month and it is %,.1f sets short. It buys them like any "
                                + "other capital good - from a Locomotive Works if the city has one, "
                                + "and from the world if it does not.",
                                rail.trackTonnes() - rail.getCapacityTonnes(),
                                ham.citybuildersim.sectors.Freight.TONNES_PER_SET, shortBy), true));
                line.setAlignment(Pos.CENTER_LEFT);
                return line;
            }));
        } else {
            card.getChildren().add(Kept.scope("replacement", () -> infoLine(
                    String.format("%,.2f replacement sets a month", rail.replacementSets()),
                    String.format("A set lasts %.0f years, so this fleet asks for about %,.2f replacement "
                            + "sets a month for ever - which is what makes a Locomotive Works a "
                            + "business rather than a single sale.",
                            ham.citybuildersim.sectors.Freight.SET_LIFE_MONTHS / 12, rail.replacementSets()),
                    true, Palette.SIZE_LABEL, Palette.TEXT_LABEL, 360)));
        }
        return card;
    }

    /** WHAT IT HAULS: what crossed and what it took, each stream's share, and what that takes off the road. */
    VBox haulsCard(ham.citybuildersim.sectors.Freight rail) {
        double crossed = rail.getTradeTonnes(), hauled = rail.getHauledTonnes();
        double[] carried = rail.getCarried();
        SegmentBar bar = supplyBar(crossed, crossed, hauled, Palette.BUSINESS, null, null,
                String.format("%,.0f of %,.0f tonnes by rail", hauled, crossed), 0, 10);
        javafx.scene.layout.FlowPane chips = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
        for (Traffic s : new Traffic[] {Traffic.BULK, Traffic.GOODS, Traffic.COMMUTERS}) {
            double share = s.ordinal() < carried.length ? carried[s.ordinal()] : 0;
            chips.getChildren().add(Kept.scope(s, () -> chip(s.label().toLowerCase() + " " + (s.isFreight() ? pct(share) : "never"),
                    s.isFreight() ? streamColour(s) : Palette.TEXT_MUTED)));
        }
        return ServicesScreen.card(cardHead(Icons.LORRY, Palette.ORE, "What it hauls", null),
                figureLine(String.format("%,.0f t", crossed), "crossed · rail took",
                        crossed > 0 ? pct(hauled / crossed) : "none", ""),
                bar, chips,
                infoLine("takes " + pct(InfrastructureManager.RAIL_ROAD_RELIEF) + " of what it carries off the road",
                        RELIEF_INFO, true, Palette.SIZE_LABEL, Palette.TEXT_LABEL, 360));
    }

    /** The relief's (i) (P15). */
    static final String RELIEF_INFO = String.format(
            "A tonne that leaves by train does not drive across the city to leave by "
            + "lorry - but it still gets to the siding somehow, and that is a truck. So "
            + "the relief is %.0f%% and never all of it, and a terminal carries a road "
            + "load of its own on top: a Rail Spur reads as 94%% lorries.",
            InfrastructureManager.RAIL_ROAD_RELIEF * 100);

    /** THE BUSINESS: billed against what the rule allows, the fuel, the net income, the capital - and the door to its books. */
    VBox businessCard(ham.citybuildersim.sectors.Freight rail) {
        double billed = rail.getHaulageBilled(), allowed = rail.getAllowedRevenue();
        double net = rail.statement().netIncome;
        // Red only below zero, as Sectors colours it: a business losing money (D20).
        HBox netLine = Kept.row(6, figure(signedTight(Math.abs(net), net < 0), Palette.SIZE_BODY + 3,
                net < 0 ? Palette.BAD : Palette.TEXT_HEAD), words("net income a month", Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        netLine.setAlignment(Pos.BASELINE_LEFT);
        VBox card = ServicesScreen.card(cardHead(Icons.COIN, Palette.BUSINESS, "The business", null),
                bulletBar(billed, allowed, Palette.BUSINESS, 0,
                        "billed " + money(billed) + " · the rule allows "
                        + (Double.isFinite(allowed) ? money(allowed) : "— (" + UNKNOWN_YET + ")")),
                words("diesel " + money(rail.getFuelBill()) + " a month"
                        + abroadWords(rail.getFuelBill(), rail.getFuelImported(), ", bought abroad"), Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                netLine,
                words("track " + money(rail.getBuildingsValue()) + " and land " + money(rail.getLandValue()) + " on its books",
                        Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        if (rail.trackTonnes() > 0 && billed < allowed * .75) {
            card.getChildren().add(Kept.scope("bigger", () -> {
                HBox line = Kept.row(Palette.GAP, chip("bigger than its city", Palette.WARN), infoButton(BIGGER_INFO, true));
                line.setAlignment(Pos.CENTER_LEFT);
                return line;
            }));
        }
        card.getChildren().add(Kept.scope("books", () -> door("its books on Sectors", Palette.BUSINESS,
                () -> ui.sectorScreen.openSectorBooks(rail, "Income"))));
        return card;
    }

    /** The too-big railway (P16). */
    static final String BIGGER_INFO = "It bills under three quarters of what the rule allows. It is allowed to "
            + "charge for the track it has sunk and it cannot: "
            + "nobody pays more than a lorry, so it pins at the ceiling and earns "
            + "less on more capital. Over-building a railway does not make freight "
            + "cheaper; it makes a railway that cannot pay for itself.";

    /** The old railway page, line by line, in its fold. */
    VBox railwayStatement(ham.citybuildersim.sectors.Freight rail, InfrastructureManager roads) {
        double track = rail.trackTonnes(), fleet = rail.fleet(), needs = rail.setsNeeded(), capacity = rail.getCapacityTonnes();
        VBox c = column(statementHead("Track, and the trains to run on it"),
                statementLine("Track standing", String.format("%,.0f tonnes a month", track)),
                statementLine("Wagon sets owned", String.format("%,.1f", fleet), fleet + 1e-9 >= needs ? null : Palette.WARN),
                statementLine("...and the sets that track needs", String.format("%,.1f", needs), Palette.TEXT_MUTED),
                statementTotal("What it can actually carry", String.format("%,.0f tonnes a month", capacity),
                        capacity < track ? Palette.WARN : Palette.TEXT_HEAD),
                statementHead("What it is hauling"),
                statementLine("The city's cross-border freight", String.format("%,.0f tonnes", rail.getTradeTonnes())),
                statementLine("...of which the railway took", String.format("%,.0f tonnes", rail.getHauledTonnes())));
        double[] carried = rail.getCarried();
        javafx.scene.layout.GridPane byStream = grid(new double[] {170, 120, 120, 120}, rightAfterFirst(4));
        gridHead(byStream, "", "by rail", "off the road", "still on it");
        int line = 1;
        for (Traffic stream : Traffic.values()) {
            double share = stream.ordinal() < carried.length ? carried[stream.ordinal()] : 0;
            byStream.add(gridCell(stream.label(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, line);
            byStream.add(gridCell(String.format("%.0f%%", share * 100), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 1, line);
            byStream.add(gridCell(String.format("%.0f%%", InfrastructureManager.RAIL_ROAD_RELIEF * share * 100),
                    Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, line);
            byStream.add(gridCell(String.format("%.2fx", roads.roadCostOf(stream)), Palette.TEXT_MUTED,
                    Palette.SIZE_CAPTION, true), 3, line);
            line++;
        }
        c.getChildren().addAll(byStream, statementNote(RELIEF_INFO),
                statementHead("Whether it is earning it"),
                statementLine("What the rule allows it to bill", moneyOr(rail.getAllowedRevenue()), Palette.TEXT_MUTED),
                statementLine("What it actually billed", money(rail.getHaulageBilled())),
                statementLine("What those tonnes would have cost by lorry", money(rail.getTruckBill()), Palette.TEXT_MUTED),
                statementLine("...of which paid abroad, by lorry or ship", moneyOr(rail.getPaidAbroad()), Palette.TEXT_MUTED),
                statementLine("...and kept by the shippers", moneyOr(rail.getKept()), Palette.TEXT_MUTED),
                statementLine("Diesel", signedTight(rail.getFuelBill(), true)),
                statementTotal("Net income", signedTight(Math.abs(rail.statement().netIncome), rail.statement().netIncome < 0),
                        rail.statement().netIncome >= 0 ? Palette.TEXT_HEAD : Palette.BAD),
                statementLine("Track and land on its books",
                        money(rail.getBuildingsValue()) + " + " + money(rail.getLandValue()), Palette.TEXT_MUTED),
                statementNote(LINE_RULE_INFO));
        return c;
    }

    /* =====================================================================
       FREIGHT - the band, the bill, and the lorries (0.7.29)

       The page's question: what does moving it add to each good's price, and
       does anyone lack lorries? A bar a good, as a share of today's import
       price: the world's own margin, the freight still paid abroad and the
       railway's charge, with a mark at what it would be by lorry - bulk, the
       railway's, first. Then the month's freight bill in five figures, and
       the lorries in one line while nobody is short.
       ===================================================================== */

    /**
     * The Freight page's All division, in both forms (UX9): what moving each good adds to its price as a table with its heading clear above
     * it, the month's freight bill, and the lorries. The panel holds the table's first rows and "Open wide"; the wide page the whole of it,
     * with a bar beside each good's figures.
     */
    void freightPage(VBox page) {

        ham.citybuildersim.sectors.Freight rail = ui.game.getSectors().freight();
        List<GoodBar> bars = goodBars();

        // Kept (KP2): each part of the page a scope of its own.
        if (narrow()) {
            page.getChildren().add(Kept.scope("band head", () -> PanelPieces.heading(BAND_HEAD, BAND_INFO, bandHint(bars))));
            page.getChildren().add(Kept.scope("band", () -> bandCard(bars)));
        } else {
            page.getChildren().add(Kept.scope("band head", () -> sectionHead(BAND_HEAD, BAND_INFO, hint(bandHint(bars)))));
            page.getChildren().add(Kept.scope("hero", () -> heroCard(Kept.column(8,
                            words("A railway takes freight out of the band and bills it at home.", Palette.SIZE_BODY, Palette.TEXT_LABEL),
                            bandKey()), 230, Kept.scope("bars", () -> goodsTable(bars, false)))));
        }

        List<BillCell> bill = billCells(rail);
        if (narrow()) {
            page.getChildren().add(Kept.scope("bill head", () -> PanelPieces.heading(BILL_HEAD, BILL_INFO, "each figure opens the railway")));
            page.getChildren().add(Kept.scope("bill", () -> {
                List<PanelPieces.Figure> figures = new ArrayList<>();
                for (BillCell c : bill) figures.add(PanelPieces.Figure.of(c.label(), c.value(), Palette.TEXT_HEAD, c.brief())
                        .to("Open the railway", () -> open("The railway")));
                return PanelPieces.figures(figures);
            }));
        } else {
            page.getChildren().add(Kept.scope("bill head", () -> sectionHead(BILL_HEAD, BILL_INFO, hint("each figure opens the railway"))));
            HBox strip = Kept.scope("bill", () -> {
                VBox[] cells = new VBox[bill.size()];
                for (int i = 0; i < cells.length; i++) {
                    final BillCell c = bill.get(i);
                    cells[i] = Kept.scope(c.label(), () -> limitCell(c.label(), c.value(), c.note(), Palette.TEXT_HEAD, "The railway",
                            () -> open("The railway")));
                }
                return vitalsBar(cells);
            });
            strip.setAlignment(Pos.CENTER_LEFT);
            page.getChildren().add(strip);
        }

        page.getChildren().add(Kept.scope("lorries head", () -> narrow()
                ? PanelPieces.heading(LORRIES_HEAD, null, null) : sectionHead(LORRIES_HEAD, null, null)));
        page.getChildren().add(Kept.scope("lorries", this::lorriesCard));
        if (!narrow()) {
            page.getChildren().add(Kept.scope("details", () -> details("freight", "the band and the lorries, as grids",
                    detailsOpen, ui::redraw, this::freightStatement)));
        }
    }

    /** The band's heading, the bill's and the lorries' (UX9: each its own line above what it heads). */
    static final String BAND_HEAD = "WHAT MOVING IT ADDS TO EACH GOOD'S PRICE", BILL_HEAD = "THE MONTH'S FREIGHT BILL",
            LORRIES_HEAD = "AND WHO HAS THE LORRIES TO DO IT";

    /** What the band's figures are shares of, and what "same" means in the by-lorry column (UX9). */
    static final String BAND_HINT = "a share of the good's import price";

    /** The band's hint (UX9): what the figures are shares of, and what a by-lorry figure that is not drawn, or is "same", means. */
    static String bandHint(List<GoodBar> bars) {
        return BAND_HINT + (lorryDiffers(bars) ? "; \"same\" where by lorry is the delivered figure" : "; with no railway, by lorry is the delivered figure");
    }

    /** The by-lorry cell of a good the railway has taken nothing off: the delivered figure is not written twice (UX9). */
    static final String SAME = "same";

    /** What the band says with no good to draw (as before UX9: the one line, in both forms). */
    static final String NO_BAND = "Nothing this city trades has both a world buyer and a world seller yet, so there is no band to show.";

    /** The most goods of a group the panel's small table lists before "Open wide" (UX9). */
    static final int PANEL_ROWS = 4;

    /** One of the month's freight bill's five figures: its label, figure, the note under it and the note in few words, which the panel's narrow cell holds in two lines (a 10 px paragraph is no more than that). */
    record BillCell(String label, String value, String note, String brief) { }

    /** What a figure the save predates says in the narrow cell: UNKNOWN_YET in few words. */
    static final String UNKNOWN_BRIEF = "known after a month";

    /** The month's freight bill as the five figures both forms draw. */
    List<BillCell> billCells(ham.citybuildersim.sectors.Freight rail) {
        boolean abroad = Double.isFinite(rail.getPaidAbroad()), kept = Double.isFinite(rail.getKept());
        return List.of(
                new BillCell("CROSSED", String.format("%,.0f t", rail.getTradeTonnes()), "the boundary, both ways", "both ways"),
                new BillCell("BY LORRY", money(rail.getTruckBill()), "what it would all have cost", "all by lorry"),
                new BillCell("BILLED AT HOME", money(rail.getHaulageBilled()), "by the railway: stays in the city", "stays in the city"),
                new BillCell("PAID ABROAD", moneyOr(rail.getPaidAbroad()), abroad ? "to lorries and ships: leaves with the cargo" : UNKNOWN_YET, abroad ? "leaves the city" : UNKNOWN_BRIEF),
                new BillCell("KEPT", moneyOr(rail.getKept()), kept ? "what neither is paid" : UNKNOWN_YET, kept ? "neither is paid" : UNKNOWN_BRIEF));
    }

    /** The bars' (i) (P18 and P20, for bars rather than a grid). */
    static final String BAND_INFO = "Every traded good's price has a cost of MOVING it inside the gap between "
            + "what the world pays and what the world charges. A railway takes part of "
            + "that out of the band and bills it at home instead - so a city with good "
            + "logistics faces a narrower band on everything it trades, and that is "
            + "most of what a railway is worth.\n\nEach bar is the gap on one good, as a share of today's import "
            + "price: the world's own margin (grey), which no logistics touches; the freight still paid abroad "
            + "(sand), the lorries' on both sides; and the railway's charge (violet), billed at home. The first "
            + "two are \"in the band\" - the gap a local buyer and a local seller both do better inside, ALREADY "
            + "narrowed by whatever the railway carries, because that freight is no longer paid abroad. All "
            + "three are \"delivered\", the figure a business actually decides on. The white mark is what it "
            + "would be with every tonne on a lorry. With nothing railed there is no violet, and the band and "
            + "the delivered gap are the same number.";

    /** The bars' key. */
    VBox bandKey() {
        VBox key = Kept.column(4, keySwatch(Palette.TEXT_SPENT, "the world's margin"),
                keySwatch(Palette.ORE, "freight paid abroad"),
                keySwatch(Palette.BUSINESS, "the railway's charge"));
        Region mark = Kept.region();
        mark.setMinSize(2, 12);
        Pieces.prefSize(mark, 2, 12);
        mark.setMaxSize(2, 12);
        mark.setStyle("-fx-background-color: " + Palette.TEXT_HEAD + ";");
        Label by = Kept.label("by lorry");
        by.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        HBox lorry = Kept.row(9, mark, by);
        lorry.setAlignment(Pos.CENTER_LEFT);
        lorry.setStyle("-fx-padding: 0 0 0 4;");
        key.getChildren().add(lorry);
        return key;
    }

    /** One good's bar, worked out without drawing it: its shares of today's import price, and its words. */
    record GoodBar(Good good, double margin, double abroad, double rail, double byLorry, double delivered, double band,
                   String tip) { }

    /** Every good the city can both buy and sell and can move in its era (UX9: FreightView.inPlay()), as GoodBar - bulk first, then the rest, each by its delivered share, the widest first. */
    List<GoodBar> goodBars() {
        List<GoodBar> bulk = new ArrayList<>(), goods = new ArrayList<>();
        java.util.Set<Good> inPlay = FreightView.inPlay(ui.game);
        for (Good g : Good.values()) {
            if (!g.traded() || !g.exportable() || !g.importable() || !inPlay.contains(g)) continue;
            GoodsMarket m = ui.game.getMarkets().get(g);
            double imp = m.importPrice();
            if (!(imp > 0)) continue;
            double band = (m.importPrice() - m.exportPrice()) / imp;
            double delivered = (m.netImportPrice() - m.netExportPrice()) / imp;
            GoodBar b = new GoodBar(g, Math.max(0, m.worldMargin()) / imp, m.freightInBand() / imp, m.railInWedge() / imp,
                    m.bandByLorry() / imp, delivered, band,
                    String.format("%s\nworld pays %s · asks %s\nin the band %s · delivered %s · by lorry %s",
                            g.label(), unitPrice(m.exportPrice()), unitPrice(imp), pct(band), pct(delivered),
                            pct(m.bandByLorry() / imp)));
            (g.traffic() == Traffic.BULK ? bulk : goods).add(b);
        }
        java.util.Comparator<GoodBar> widest = (a, b) -> Double.compare(b.delivered(), a.delivered());
        bulk.sort(widest);
        goods.sort(widest);
        List<GoodBar> out = new ArrayList<>(bulk);
        out.addAll(goods);
        return out;
    }

    /** Whether any listed good has a by-lorry share that reads differently from its delivered one (UX9: with no railway taking anything off, the column is left out and not written as a column of "same"). */
    static boolean lorryDiffers(List<GoodBar> bars) {
        for (GoodBar b : bars) if (!pct(b.byLorry()).equals(pct(b.delivered()))) return true;
        return false;
    }

    /** Whether the railway quotes on any listed good, so the table has a by-rail column (UX9: with no railway there is none, and no column of dashes). */
    static boolean railQuotes(List<GoodBar> bars) {
        for (GoodBar b : bars) if (b.rail() > 0) return true;
        return false;
    }

    /**
     * What moving the goods adds to their price, as a table with its heading above it (UX9): a group line for the bulk goods and one for the rest,
     * a row a good with the delivered share, the share by lorry ("same" where it is the delivered one) and, where the railway quotes, the
     * railway's. `small` is the panel's: the first PANEL_ROWS of each group, in the card's width, with no bar; the wide table lists every good
     * with a bar on the page's one scale beside its figures (the world's margin, the freight paid abroad, the railway's charge, a mark at
     * what it would be by lorry).
     */
    Node goodsTable(List<GoodBar> bars, boolean small) {
        if (bars.isEmpty()) return Kept.scope("none", () -> words(NO_BAND, Palette.SIZE_BODY, Palette.TEXT_MUTED));
        boolean byRail = railQuotes(bars);
        double widest = 1;
        for (GoodBar b : bars) widest = Math.max(widest, Math.max(b.byLorry(), b.delivered()));
        final double scale = widest;
        boolean lorry = lorryDiffers(bars);
        int bar = small ? -1 : 1, first = small ? 1 : 2, figures = 1 + (lorry ? 1 : 0) + (byRail ? 1 : 0), columns = first + figures;
        double[] widths = new double[columns];
        widths[0] = small ? (figures >= 3 ? 140 : figures == 2 ? 190 : 330) : 150;
        for (int c = 1; c < columns; c++) widths[c] = c == bar ? BAND_BAR : small ? (figures >= 3 ? 100 : figures == 2 ? 110 : 140) : 90;
        javafx.geometry.HPos[] align = rightAfterFirst(columns);
        if (bar > 0) align[bar] = javafx.geometry.HPos.LEFT;
        javafx.scene.layout.GridPane table = grid(widths, align);
        String[] heads = new String[columns];
        java.util.Arrays.fill(heads, "");
        heads[first] = "delivered";
        if (lorry) heads[first + 1] = "by lorry";
        if (byRail) heads[first + 1 + (lorry ? 1 : 0)] = "by rail";
        for (int c = 0; c < columns; c++) {
            table.add(gridCell(heads[c], Palette.TEXT_LABEL, Palette.SIZE_BODY, c > 0 && c != bar, true), c, 0);
        }
        int line = 1, bulk = 0, goods = 0;
        for (GoodBar b : bars) if (b.good().traffic() == Traffic.BULK) bulk++; else goods++;
        int[] shown = {0, 0};
        for (GoodBar b : bars) {
            boolean isBulk = b.good().traffic() == Traffic.BULK;
            int group = isBulk ? 0 : 1;
            if (small && shown[group] >= PANEL_ROWS) continue;
            if (shown[group]++ == 0) {
                final int at = line++;
                final String words = isBulk ? "Bulk goods · rail-eligible · " + bulk : "Goods · " + goods;
                Kept.scope(isBulk ? "bulk" : "goods", () -> {
                    Label head = Kept.label(words);
                    head.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                    head.setMaxWidth(Double.MAX_VALUE);
                    javafx.scene.layout.GridPane.setColumnSpan(head, columns);
                    table.add(head, 0, at);
                });
            }
            final int at = line++;
            Kept.scope(b.good(), () -> {
                Label name = gridCell(b.good().label(), Palette.TEXT_BODY, Palette.SIZE_BODY, false);
                Kept.tip(name, b.tip(), 300);
                table.add(name, 0, at);
                if (bar > 0) {
                    table.add(segmentBar(List.of(Segment.of(b.margin(), Palette.TEXT_SPENT), Segment.of(b.abroad(), Palette.ORE),
                                    Segment.of(b.rail(), Palette.BUSINESS)), scale,
                            List.of(new Tick(b.byLorry(), Palette.TEXT_HEAD, 2, null, "by lorry " + pct(b.byLorry()))), BAND_BAR, 10), bar, at);
                }
                boolean same = pct(b.byLorry()).equals(pct(b.delivered()));
                table.add(gridCell(pct(b.delivered()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), first, at);
                if (lorry) table.add(gridCell(same ? SAME : pct(b.byLorry()), same ? Palette.TEXT_MUTED : Palette.TEXT_BODY, Palette.SIZE_BODY, true), first + 1, at);
                if (byRail) table.add(gridCell(b.rail() > 0 ? pct(b.rail()) : "—", b.rail() > 0 ? Palette.BUSINESS : Palette.TEXT_MUTED,
                        Palette.SIZE_BODY, true), first + 1 + (lorry ? 1 : 0), at);
            });
        }
        return Kept.scope("rows", () -> table);
    }

    /** The width of a good's bar in the wide table. */
    private static final double BAND_BAR = 250;

    /** The band in the panel (UX9): the first rows as a small table, and under it the line that stands for the rest and "Open wide". */
    VBox bandCard(List<GoodBar> bars) {
        if (bars.isEmpty()) return ServicesScreen.card(PanelPieces.sentence(NO_BAND, Palette.TEXT_LABEL));
        List<GoodBar> dearest = new ArrayList<>(bars);
        dearest.sort((a, b) -> Double.compare(b.delivered(), a.delivered()));
        StringBuilder top = new StringBuilder();
        for (int i = 0; i < Math.min(3, dearest.size()); i++) {
            top.append(i == 0 ? "" : ", ").append(dearest.get(i).good().label()).append(' ').append(pct(dearest.get(i).delivered()));
        }
        int columns = 2 + (lorryDiffers(bars) ? 1 : 0) + (railQuotes(bars) ? 1 : 0);
        String says = "the dearest to move: " + top + "; " + bars.size() + " goods in a table of " + columns + " columns";
        VBox box = Kept.column(PanelPieces.GAP, ServicesScreen.card(Kept.scope("small", () -> goodsTable(bars, true))));
        box.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, says,
                "the first " + PANEL_ROWS + " of each group are here; Wide has every good, each with its bar")));
        return box;
    }

    /** The lorries: one line while nobody is short; a bar a short sector otherwise. */
    VBox lorriesCard() {
        long owned = 0, needed = 0;
        int sectors = 0;
        List<Sector> shortOf = new ArrayList<>();
        for (Sector s : ui.game.getSectors().all()) {
            if (!shownFleet(s)) continue;
            sectors++;
            owned += Math.round(s.vanFleet());
            needed += Math.round(s.vansNeeded());
            if (s.getVanRatio() < 1) shortOf.add(s);
        }
        // Kept (KP2): the card is one of three, a scope each; a short sector's row is a scope keyed by the sector.
        final long ownedNow = owned, neededNow = needed;
        final int sectorsNow = sectors;
        VBox card;
        if (sectors == 0) {
            card = Kept.scope("none", () -> ServicesScreen.card(cardHead(Icons.LORRY, Palette.ORE, "The lorries", null),
                    words("Nothing standing in this city moves a tonne of anything yet, so nobody "
                            + "needs a lorry. The first farm, mine or mill changes that.", Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        } else if (shortOf.isEmpty()) {
            card = Kept.scope("in hand", () -> {
                HBox line = Kept.row(Palette.GAP, icon(Icons.TICK, Palette.GOOD, 16),
                        infoLine(String.format("Every sector has its lorries: %,d owned, %,d needed, across %d sectors",
                                ownedNow, neededNow, sectorsNow), LORRY_INFO, true, Palette.SIZE_BODY, Palette.TEXT_HEAD, narrow() ? PanelPieces.CARD_WIDE - 30 : 760));
                line.setAlignment(Pos.CENTER_LEFT);
                return ServicesScreen.card(line);
            });
        } else {
            card = Kept.scope("short", () -> {
                VBox c = ServicesScreen.card(cardHead(Icons.LORRY, Palette.ORE, "The lorries", LORRY_INFO));
                for (Sector s : shortOf) {
                    c.getChildren().add(Kept.scope(s.key(), () -> {
                        Label name = words(s.label(), Palette.SIZE_LABEL, Palette.TEXT_LABEL);
                        name.setMinWidth(narrow() ? 100 : 150);
                        name.setPrefWidth(narrow() ? 100 : 150);
                        name.setMaxWidth(narrow() ? 100 : 150);
                        SegmentBar bar = supplyBar(s.vansNeeded(), s.vanFleet(), s.vanFleet(), Palette.WARN, "needed", null,
                                String.format("%,.0f of %,.0f lorries", s.vanFleet(), s.vansNeeded()), 0, 10);
                        HBox.setHgrow(bar, Priority.ALWAYS);
                        Label at = figure("running at " + pct(s.getVanRatio()), Palette.SIZE_LABEL, Palette.WARN);
                        HBox row = Kept.row(Palette.GAP, name, bar, at);
                        row.setAlignment(Pos.CENTER_LEFT);
                        return row;
                    }));
                }
                HBox chipLine = Kept.row(Palette.GAP, chip("short of lorries", Palette.WARN), infoButton(String.format(
                        "A sector cannot put a whole fleet on the road in a month "
                        + "- it takes about %.0f - so anything that has just built a factory is "
                        + "running below nameplate until the vehicles arrive. It is not stopped: "
                        + "a firm short of its own lorries hires haulage and sends fuller loads, "
                        + "which is worth %.0f%% of nameplate however bad it gets. If this never "
                        + "clears, the city is not making or importing enough of them.",
                        Sector.FLEET_DELIVERY_MONTHS, Sector.MIN_VAN_RATE * 100), true));
                chipLine.setAlignment(Pos.CENTER_LEFT);
                c.getChildren().add(chipLine);
                return c;
            });
        }
        return card;
    }

    /** The lorries' (i) (P23). */
    static final String LORRY_INFO = String.format(
            "A vehicle moves about %,.0f tonnes a month and lasts %.0f years. The "
            + "tonnage is BOTH SIDES of the door - a mill that buys a hundred tonnes of "
            + "ore and ships eighty of steel runs a hundred and eighty tonnes of lorry "
            + "movements - and it is counted at nameplate, because a firm buys lorries "
            + "for the factory it has rather than for the month it is having.",
            Sector.TONNES_PER_VAN, Sector.VAN_LIFE_MONTHS / 12);

    /**
     * Whether a sector's fleet is worth a row: it moves a tonne or owns or
     * needs a lorry - and not a row of noughts (spec bug B11: a fraction of a
     * tonne or of a van got past the old test and printed "0 · 0 · 0 · 100%").
     */
    static boolean shownFleet(Sector s) {
        if (s.tonnesMoved() <= 0 && s.vanFleet() <= 0) return false;
        return Math.round(s.tonnesMoved()) != 0 || Math.round(s.vanFleet()) != 0 || Math.round(s.vansNeeded()) != 0;
    }

    /** The old Freight page's two grids, in its fold. */
    VBox freightStatement() {
        VBox c = column(statementHead("The band, good by good"));
        // Kept (KP2): the two tables are a scope each, and a row of either a scope keyed by its good or its sector.
        c.getChildren().add(Kept.<Node>scope("band", () -> {
            javafx.scene.layout.GridPane band = grid(new double[] {150, 95, 95, 95, 95}, rightAfterFirst(5));
            gridHead(band, "", "world pays", "world asks", "in the band", "delivered");
            int line = 1;
            for (GoodBar b : goodBars()) {
                final int at = line++;
                Kept.scope(b.good(), () -> {
                    GoodsMarket m = ui.game.getMarkets().get(b.good());
                    band.add(gridCell(b.good().label(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, at);
                    band.add(gridCell(unitPrice(m.exportPrice()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 1, at);
                    band.add(gridCell(unitPrice(m.importPrice()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, at);
                    band.add(gridCell(pct(b.band()), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 3, at);
                    band.add(gridCell(b.rail() > 0 ? pct(b.delivered()) : "—", Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 4, at);
                });
            }
            if (line > 1) return band;
            return Kept.scope("none", () -> statementNote("Nothing this city trades has both a world buyer and a world "
                    + "seller yet, so there is no band to show."));
        }));
        c.getChildren().add(statementHead("And who has the lorries to do it"));
        c.getChildren().add(Kept.<Node>scope("fleets", () -> {
            javafx.scene.layout.GridPane fleets = grid(new double[] {150, 110, 90, 90, 90}, rightAfterFirst(5));
            gridHead(fleets, "", "tonnes/mo", "needs", "owns", "running at");
            int line = 1;
            for (Sector s : ui.game.getSectors().all()) {
                if (!shownFleet(s)) continue;
                final int at = line++;
                Kept.scope(s.key(), () -> {
                    double ratio = s.getVanRatio();
                    fleets.add(gridCell(s.label(), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, at);
                    fleets.add(gridCell(String.format("%,.0f", s.tonnesMoved()), Palette.TEXT_HEAD, Palette.SIZE_CAPTION, true), 1, at);
                    fleets.add(gridCell(String.format("%,.0f", s.vansNeeded()), Palette.TEXT_MUTED, Palette.SIZE_CAPTION, true), 2, at);
                    fleets.add(gridCell(String.format("%,.0f", s.vanFleet()),
                            s.vanFleet() + 1e-9 >= s.vansNeeded() ? Palette.TEXT_HEAD : Palette.WARN, Palette.SIZE_CAPTION, true), 3, at);
                    fleets.add(gridCell(String.format("%.0f%%", ratio * 100), ratio >= 1 ? Palette.TEXT_MUTED : Palette.WARN,
                            Palette.SIZE_CAPTION, true), 4, at);
                });
            }
            if (line > 1) return fleets;
            return Kept.scope("none", () -> statementNote("Nothing standing in this city moves a tonne of anything yet, so "
                    + "nobody needs a lorry. The first farm, mine or mill changes that."));
        }));
        c.getChildren().add(statementNote(LORRY_INFO));
        return c;
    }

    /**
     * How much of a fuel bill was bought abroad (0.7.62), after the bill's own
     * words: all of it, `whole` (", bought abroad"); part, ", $1.2M of it
     * bought abroad"; none, ", off the city's refineries".
     */
    static String abroadWords(double bill, double imported, String whole) {
        if (!(imported < bill - 1e-9 * Math.max(1, bill))) return whole;
        if (!(imported > 0)) return ", off the city's refineries";
        return ", " + money(imported) + " of it bought abroad";
    }

    /* =====================================================================
       FREIGHT AND PORTS (FR4, 2026-10-19)

       The railway page and the freight page were two pages of one business,
       and the business grew two more divisions (FR2's Haulage, FR3's Ports):
       spec-freight-and-infrastructure 5 and 6 fold them into ONE Freight page
       with a division strip - All, Haulage, Rail, Ports. All is the freight
       page it was (the band, the month's bill, the lorries); Rail is the
       railway page it was (open("The railway") still opens it, as the doors
       that were written to it expect); Haulage is the trucks that carry the
       city leg, new; and Ports are a page of their own, new, because the sea
       terminals are the city's (the dues are its revenue), not a sector's:
       berths by kind, tonnes against their room, the handling billed and the
       dues paid, and the ships that called.

       NOTHING HERE IS WORKED OUT ON THE SCREEN. The figures come from
       FreightView (the model's own page, a pure function of the month billed)
       wherever it holds them, and from the model's getters where it does not
       (marked FR4: FreightView). The division is a field of the screen, kept
       while the game runs and not saved, as the folds are.
       ===================================================================== */

    /** Haulage's quote (i) (FR4). */
    static final String HAULAGE_QUOTE_INFO = String.format(
            "What it charges for a tonne's city leg, from the depot or the siding to the door. Haulage is a "
            + "division of the freight business: it prices as the railway does, from what the month cost it "
            + "(the drivers, the diesel, the trucks worn out and the fleet paid for) plus a return of %.1f%% "
            + "on the trucks and depots it has sunk, over the tonnes its trucks could carry - and walks a "
            + "quarter of the way to that each month, so the figure moves. Short of trucks, it asks more.",
            ham.citybuildersim.sectors.Freight.TARGET_RETURN * 100);

    /** The trucks' (i) (FR4). */
    static final String TRUCKS_INFO = String.format(
            "A truck carries about %,.0f tonnes a month on its driver's shift, and about %,.0f with no "
            + "driver, where its depot has the driverless kit. Haulage owns the fleet and buys toward what the "
            + "plant standing and the plant on site will ask of it, an eighth of the gap a month - so a "
            + "town that is growing is short for a while, and a short fleet carries only its share of the "
            + "city leg: the shippers collect the rest in their own vans.",
            ham.citybuildersim.sectors.Haulage.TONNES_A_TRUCK_MONTH,
            ham.citybuildersim.sectors.Haulage.TONNES_A_TRUCK_MONTH * ham.citybuildersim.sectors.Haulage.DRIVERLESS_HOURS
                    / ham.citybuildersim.sectors.Haulage.SHIFT_HOURS);

    /** The depots' (i) (FR4). */
    static final String DEPOTS_INFO = String.format(
            "A Truck Depot keeps trucks, and its posts are the drivers and the mechanics. A truck past the "
            + "depots' room is parked on the street: it runs, but unposted, and it wears %.0f%% faster. "
            + "The depots are on the Build tab, under Freight.",
            (ham.citybuildersim.sectors.Haulage.STREET_WEAR - 1) * 100);

    /** The ports' (i) (FR4). */
    static final String PORTS_INFO = "The sea terminals are the city's: only the player builds them. Freight works them. "
            + "Every tonne that crosses a berth is billed a handling charge - the buyer pays it for what it "
            + "lands, the exporter for what it ships - and Freight pays the city port dues on the same tonnes, "
            + "a revenue line of the treasury and a dial in Policy. A tonne sold at home, by train or by lorry "
            + "pays none: each leg is paid once.";

    /** The berths' (i) (FR4). */
    static final String BERTHS_INFO = "A berth handles one kind of cargo: liquid bulk, dry bulk, containers or "
            + "general cargo. The bar is the tonnes the month's ships put across the kind's berths, against the "
            + "tonnes a month they can handle (the white mark). A kind with more asking than room is dearer: "
            + "that is how the quote tells the city to build another.";

    /** A kind of cargo's colour on this screen: categories, never verdicts. */
    static String cargoColour(Ports.Cargo kind) {
        switch (kind) {
            case LIQUID:    return Palette.ACCENT;
            case DRY_BULK:  return Palette.ORE;
            case CONTAINER: return Palette.BUSINESS;
            default:        return Palette.MONEY;
        }
    }

    /* ----- Haulage ----- */

    /** What the Haulage division says with no depot and no truck (UX9: one line and the one build button, in both forms). */
    static final String NO_DEPOT = "No truck depot stands and no truck is owned: the shippers' own vans carry every tonne.";

    /** What the depots card says with no depot standing (UX9). */
    static final String NO_DEPOT_CARD = "No truck depot stands.";

    /** The Haulage division, in both forms: the quote, the month's city leg, and the trucks, the depots and the business against them (UX9: with no depot one line; in the panel the figures first, the cards stacked). */
    void haulagePage(VBox page) {

        ham.citybuildersim.sectors.Freight freight = ui.game.getSectors().freight();
        FreightView.HaulagePage h = FreightView.of(ui.game).haulage();
        FreightView.Quote q = h.quote();

        if (h.depots() <= 0 && h.trucks() <= 0 && h.legTonnes() <= 0) {
            page.getChildren().add(Kept.scope("none", () -> ServicesScreen.card(
                    infoLine(NO_DEPOT, DEPOTS_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.CARD_WIDE - 30 : 700),
                    PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.RAIL)))));
            return;
        }
        String setFrom = q.known() ? "set monthly from its costs + " + String.format("%.1f%%", ham.citybuildersim.sectors.Freight.TARGET_RETURN * 100)
                + " on its trucks and depots" : "an estimate: no month has struck a price yet";
        String target = q.target().isPresent() ? "the rule asks " + unitPrice(q.target().getAsDouble()) + " a tonne"
                + (h.tightness() > 1e-9 ? ", dearer for the trucks it is short of" : "") : null;
        String loads = String.format("%,.0f loads of %,.0f t · the rest the shippers' own vans, and the sidings",
                h.loads(), ham.citybuildersim.sectors.Haulage.TONNES_A_LOAD);

        // Kept (KP2): the hero and each card a scope of its own; the lines that come and go inside the hero a scope each.
        if (narrow()) {
            page.getChildren().add(Kept.scope("page figures", () -> PanelPieces.figures(List.of(
                    PanelPieces.Figure.of("A TONNE", unitPrice(q.quote()), Palette.TEXT_HEAD, "the city leg"),
                    PanelPieces.Figure.of("CITY LEG", String.format("%,.0f t", h.legTonnes()), Palette.TEXT_HEAD,
                            "trucks carried " + (h.legTonnes() > 0 ? pct(h.carried() / h.legTonnes()) : "none")),
                    PanelPieces.Figure.of("TRUCKS", String.format("%,.0f", h.trucks()), Palette.TEXT_HEAD, "owned"),
                    PanelPieces.Figure.of("DEPOTS", String.format("%,d", h.depots()), Palette.TEXT_HEAD,
                            h.depots() == 1 ? "Truck Depot" : "Truck Depots")))));
            page.getChildren().add(Kept.scope("hero", () -> {
                VBox card = ServicesScreen.card(infoLine(setFrom, HAULAGE_QUOTE_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL,
                        PanelPieces.CARD_WIDE - 30));
                if (target != null) card.getChildren().add(Kept.scope("target", () -> PanelPieces.note(target, Palette.TEXT_MUTED)));
                card.getChildren().add(supplyBar(h.legTonnes(), h.legTonnes(), h.carried(), Palette.BUSINESS, null, null,
                        String.format("%,.0f of %,.0f tonnes by truck", h.carried(), h.legTonnes()), 0, 10));
                card.getChildren().add(PanelPieces.note(loads, Palette.TEXT_LABEL));
                if (h.legTonnes() <= 0) card.getChildren().add(Kept.scope("no leg", () -> PanelPieces.note("No city leg was billed last month.", Palette.TEXT_MUTED)));
                return card;
            }));
            page.getChildren().add(Kept.scope("cards", () -> PanelPieces.cards(true, 3, List.of(
                    Kept.scope("trucks", () -> trucksCard(h)),
                    Kept.scope("depots", () -> depotsCard(h)),
                    Kept.scope("business", () -> haulageBusinessCard(freight, h))))));
            return;
        }

        page.getChildren().add(Kept.scope("hero", () -> {
            VBox left = Kept.column(8, caption("WHAT HAULAGE CHARGES", HAULAGE_QUOTE_INFO),
                    pairLine(unitPrice(q.quote()), Palette.TEXT_HEAD, "a tonne, the city leg", null, null, null),
                    infoLine(setFrom, HAULAGE_QUOTE_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, 300));
            if (target != null) left.getChildren().add(Kept.scope("target", () -> words(target, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));

            VBox right = Kept.column(8, caption("THE CITY LEG THIS MONTH", null),
                    figureLine(String.format("%,.0f t", h.legTonnes()), "of city leg · trucks carried",
                            h.legTonnes() > 0 ? pct(h.carried() / h.legTonnes()) : "none", ""),
                    supplyBar(h.legTonnes(), h.legTonnes(), h.carried(), Palette.BUSINESS, null, null,
                            String.format("%,.0f of %,.0f tonnes by truck", h.carried(), h.legTonnes()), 0, 10),
                    words(loads, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            if (h.legTonnes() <= 0) {
                right.getChildren().add(Kept.scope("no leg", () -> words("No city leg was billed last month.",
                        Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
            }
            return heroCard(left, 300, right);
        }));

        javafx.scene.layout.GridPane cards = equalColumns(3, TILE_GAP);
        cards.add(Kept.scope("trucks", () -> trucksCard(h)), 0, 0);
        cards.add(Kept.scope("depots", () -> depotsCard(h)), 1, 0);
        cards.add(Kept.scope("business", () -> haulageBusinessCard(freight, h)), 2, 0);
        page.getChildren().add(cards);
    }

    /** THE TRUCKS: owned against what the plant asks, the ones it is short, the ones it wore out. */
    VBox trucksCard(FreightView.HaulagePage h) {
        VBox card = ServicesScreen.card(cardHead(Icons.LORRY, Palette.BUSINESS, "The trucks", TRUCKS_INFO),
                figureLine(String.format("%,.0f", h.trucks()), "trucks owned"),
                supplyBar(h.needed(), h.trucks(), h.trucks(), Palette.BUSINESS, "needed", null,
                        String.format("%,.1f trucks of %,.1f needed", h.trucks(), h.needed()), 0, 10),
                words(String.format("%,.1f of %,.1f needed · %,.1f asked with the plant on site",
                        h.trucks(), h.needed(), h.asked()), Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        // Kept (KP2): the chips come and go, a scope each; their line is on the card only with one in it.
        javafx.scene.layout.FlowPane chips = Kept.scope("chips", () -> {
            javafx.scene.layout.FlowPane line = Kept.flow(Palette.GAP_TIGHT, Palette.GAP_TIGHT);
            if (h.shortBy() > 1e-9) {
                line.getChildren().add(Kept.scope("short", () -> chip(String.format("%,.1f trucks short", h.shortBy()), haulageShort())));
            }
            if (h.worn() > 1e-9) {
                line.getChildren().add(Kept.scope("worn", () -> chip(String.format("%,.1f worn out last month", h.worn()), Palette.TEXT_MUTED)));
            }
            return line;
        });
        if (!chips.getChildren().isEmpty()) card.getChildren().add(chips);
        return card;
    }

    /** THE DEPOTS: how many stand, the trucks they keep, and the ones parked on the street. */
    VBox depotsCard(FreightView.HaulagePage h) {
        if (h.depots() <= 0) {
            // UX9: no depot is one line, the trucks parked on the street if there are any, and the one build button: no bar of zeros.
            VBox none = ServicesScreen.card(cardHead(Icons.BUILD, Palette.BUILDING, "The depots", DEPOTS_INFO),
                    words(NO_DEPOT_CARD, Palette.SIZE_BODY, Palette.TEXT_LABEL));
            if (h.onStreet() > 1e-9) {
                none.getChildren().add(Kept.scope("street", () -> chip(String.format("%,.0f on the street", h.onStreet()), Palette.WARN)));
            }
            none.getChildren().add(Kept.scope("build", () -> PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.RAIL))));
            return none;
        }
        VBox card = ServicesScreen.card(cardHead(Icons.BUILD, Palette.BUILDING, "The depots", DEPOTS_INFO),
                figureLine(String.format("%,d", h.depots()), h.depots() == 1 ? "Truck Depot" : "Truck Depots"),
                supplyBar(h.trucks(), h.depotRoom(), h.depotRoom(), Palette.BUILDING, "trucks", null,
                        String.format("room for %,.0f trucks, %,.0f owned", h.depotRoom(), h.trucks()), 0, 10),
                words(String.format("room for %,.0f trucks · %,.0f spare", h.depotRoom(), h.spareRoom()),
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        if (h.onStreet() > 1e-9) {
            card.getChildren().add(Kept.scope("street", () -> chip(String.format("%,.0f on the street", h.onStreet()), Palette.WARN)));
        }
        card.getChildren().add(Kept.scope("build", () -> PanelPieces.buildFor(
                () -> ui.buildScreen.openCategory(BuildAdvice.RAIL))));
        return card;
    }

    /** What short haulage is coloured (UX17): the Freight circle's verdict (ham.citybuildersim.CityNeeds.freight()), amber at least; these two were amber beside a red circle. */
    private String haulageShort() {
        ham.citybuildersim.CityNeeds.Need freight = ham.citybuildersim.CityNeeds.freight(ui.game);
        return BuildScreen.verdict(Math.max(1, freight == null ? 0 : freight.verdictLevel()));
    }

    /** THE BUSINESS: billed against what the rule allows, the diesel, the share of the need its trucks reach, and the door to the books. */
    VBox haulageBusinessCard(ham.citybuildersim.sectors.Freight freight, FreightView.HaulagePage h) {
        VBox card = ServicesScreen.card(cardHead(Icons.COIN, Palette.BUSINESS, "The business", null),
                bulletBar(h.bill(), h.allowed(), Palette.BUSINESS, 0,
                        "billed " + money(h.bill()) + " · the rule allows " + money(h.allowed())),
                words("diesel " + money(h.diesel()) + " a month", Palette.SIZE_LABEL, Palette.TEXT_LABEL),
                words("its trucks reach " + pct(h.share()) + " of the city leg", Palette.SIZE_LABEL,
                        h.share() + 1e-9 >= 1 ? Palette.TEXT_LABEL : haulageShort()));
        card.getChildren().add(Kept.scope("books", () -> door("its books on Sectors", Palette.BUSINESS,
                () -> ui.sectorScreen.openSectorBooks(freight, "Income"))));
        return card;
    }

    /* ----- Ports ----- */

    /** What the Ports page says with no sea terminal standing (UX9): this one line, in both forms, and the one build button. */
    static final String NO_TERMINAL = "No sea terminal stands: every tonne goes by lorry or by train.";

    /** The word a kind of berth says when its tonnes are at or over its room (UX9). */
    static final String FULL = "full";

    /** The tone a kind of berth is drawn in (UX9): the warning's when its berths are full, its cargo's colour while they have room. */
    static String berthTone(FreightView.Berth b) { return b.full() ? Palette.WARN : cargoColour(b.kind()); }

    /** A kind's reading, said the same in its bar's words, the table and the first line (UX9): the tonnes against the room and the share of it. */
    static String berthReading(FreightView.Berth b) {
        return String.format("%,.0f t handled of %,.0f t · %s", b.tonnes(), b.capacity(), pct(b.use()));
    }

    /** The kinds whose berths are full, in the kinds' order, as words: "Dry bulk and Liquid bulk"; empty when none is. */
    static String fullKinds(FreightView.PortsPage p) {
        List<String> names = new ArrayList<>();
        for (FreightView.Berth b : p.kinds()) if (b.full()) names.add(b.kind().label());
        return names.size() < 2 ? String.join("", names) : String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }

    /** The first line's words for berths that are full (UX9): what is full, and what is on site beside it. */
    static String fullLine(FreightView.PortsPage p) {
        StringBuilder on = new StringBuilder();
        for (FreightView.Berth b : p.kinds()) {
            if (b.full() && b.onSite() > 0) on.append(on.length() == 0 ? " · " : ", ").append(String.format("%,.0f t more on site for %s", b.onSite(), b.kind().label()));
        }
        return fullKinds(p) + " berths full" + on;
    }

    /** A figure with its label over it (UX9): "handling billed" over $12.0B, so two figures side by side are not read as one sentence. */
    static VBox statCell(String label, String value, String tone) {
        return Kept.column(2, words(label, Palette.SIZE_LABEL, Palette.TEXT_LABEL), figure(value, 28, tone));
    }

    /** The Ports page, in both forms: the month's handling and dues, the berths by kind, then each kind's bill and the ships that called (UX9: with no terminal, one line and the build button). */
    void portsPage(VBox page) {

        ham.citybuildersim.sectors.Freight freight = ui.game.getSectors().freight();
        FreightView.PortsPage p = FreightView.of(ui.game).ports();

        // Kept (KP2): the hero, each card and the doors a scope of their own; a berth's row is keyed by its kind.
        // Nothing standing, nothing on site and nothing billed: a first terminal on site, or the last one's month, has the page.
        if (!p.listed()) {
            page.getChildren().add(Kept.scope("none", () -> ServicesScreen.card(
                    infoLine(NO_TERMINAL, PORTS_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.CARD_WIDE - 30 : 700),
                    PanelPieces.buildFor(this::buildPorts))));
            return;
        }
        if (narrow()) portsPanel(page, freight, p);
        else portsWide(page, freight, p);
        // UX21: the mode's cost in ONE line at its foot: the dues paid the city less the berths' upkeep (EconomyManager's own getters).
        EconomyManager econ = ui.game.getEconomyManager();
        double dues = econ.getPortDues(), upkeep = econ.getPortUpkeep(), net = dues - upkeep;
        if (dues > 0 || upkeep > 0) {
            page.getChildren().add(Kept.scope("cost", () -> costLine("What the ports cost the city",
                    "dues " + money(dues) + " paid to the city, less the ports' upkeep " + money(upkeep),
                    NET_TO_THE_CITY, signedTight(Math.abs(net), net < 0), Palette.TEXT_HEAD)));
        }
    }

    /** Build opened on the category the berths are built in: Infrastructure's (BuildingType.PORTS is among its types). */
    void buildPorts() { ui.buildScreen.openCategory(BuildAdvice.ROADS); }

    /** The month's line under the figures: the berths, the room they are and the dues' dial; with none, what is on site, or that the month billed was its last. */
    static String roomLine(FreightView.PortsPage p) {
        if (p.berths() <= 0) return p.onSite() > 0 ? String.format("No sea terminal stands yet · %,.0f t a month on site", p.onSite())
                : "No sea terminal stands now; the figures are the last month billed";
        return String.format("%,d berths · %,.0f t a month of room · dues at %.2f× the default", p.berths(), p.capacity(), p.dial());
    }

    /** The Ports page in the panel (UX9): the month in a row of figures, the berths with their bars, the table of handling, the ships under it. */
    private void portsPanel(VBox page, ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p) {
        boolean full = !fullKinds(p).isEmpty();
        page.getChildren().add(Kept.scope("month", () -> PanelPieces.figures(List.of(
                PanelPieces.Figure.of("HANDLING BILLED", money(p.handlingBilled()), Palette.TEXT_HEAD, "to the shippers"),
                PanelPieces.Figure.of("DUES TO THE CITY", money(p.duesPaid()), Palette.TEXT_HEAD, "paid by Freight"),
                PanelPieces.Figure.of("TONNES", String.format("%,.0f t", p.tonnes()), Palette.TEXT_HEAD, "put across the berths"),
                PanelPieces.Figure.of("SHIP CALLS", String.format("%,d", p.calls()), Palette.TEXT_HEAD, "in the month"),
                PanelPieces.Figure.of("BERTHS", String.format("%,d", p.berths()), full ? Palette.WARN : Palette.TEXT_HEAD,
                        full ? fullKinds(p) + " full" : p.berths() <= 0 ? "none stands" : "none full")))));
        page.getChildren().add(Kept.scope("room", () -> PanelPieces.note(roomLine(p), Palette.TEXT_LABEL)));
        if (full) page.getChildren().add(Kept.scope("full", () -> PanelPieces.sentence(fullLine(p), Palette.WARN)));

        page.getChildren().add(Kept.scope("berths head", () -> PanelPieces.heading("THE BERTHS, BY KIND", BERTHS_INFO, null)));
        page.getChildren().add(Kept.scope("berths", () -> {
            VBox rows = Kept.column(10);
            for (FreightView.Berth b : p.kinds()) if (b.listed()) rows.getChildren().add(Kept.scope(b.kind(), () -> berthRow(b)));
            return ServicesScreen.card(rows, PanelPieces.buildFor(this::buildPorts));
        }));
        if (p.inUse()) page.getChildren().add(Kept.scope("bill", () -> portBillCard(p)));
        if (p.inUse()) page.getChildren().add(Kept.scope("ships", () -> shipsCard(p)));
        page.getChildren().add(Kept.scope("doors", () -> portDoors(freight)));
    }

    /** The Ports page wide (UX9: today's page, with the two figures each under its own label, only the kinds in use, the full ones in the warning's tone). */
    private void portsWide(VBox page, ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p) {
        page.getChildren().add(Kept.scope("hero", () -> {
            VBox left = Kept.column(8, caption("THE PORTS' MONTH", PORTS_INFO),
                    Kept.row(24, statCell("handling billed", money(p.handlingBilled()), Palette.TEXT_HEAD),
                            statCell("dues to the city", money(p.duesPaid()), Palette.TEXT_HEAD)),
                    figureLine(String.format("%,.0f t", p.tonnes()), "put across the berths · calls",
                            String.format("%,d", p.calls()), "ships"),
                    words(roomLine(p), Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            if (!fullKinds(p).isEmpty()) left.getChildren().add(Kept.scope("full", () -> words(fullLine(p), Palette.SIZE_BODY, Palette.WARN)));

            VBox right = Kept.column(10, caption("THE BERTHS, BY KIND", BERTHS_INFO));
            for (FreightView.Berth b : p.kinds()) if (b.listed()) right.getChildren().add(Kept.scope(b.kind(), () -> berthRow(b)));
            right.getChildren().add(PanelPieces.buildFor(this::buildPorts));
            return heroCard(left, 300, right);
        }));

        if (p.inUse()) page.getChildren().add(Kept.scope("cards", () -> {
            javafx.scene.layout.GridPane cards = equalColumns(2, TILE_GAP);
            cards.add(Kept.scope("bill", () -> portBillCard(p)), 0, 0);
            cards.add(Kept.scope("ships", () -> shipsCard(p)), 1, 0);
            return cards;
        }));
        page.getChildren().add(Kept.scope("doors", () -> portDoors(freight)));
    }

    /** The two quiet doors under the Ports page: the ships on the map, the ports' books on Sectors. */
    private HBox portDoors(ham.citybuildersim.sectors.Freight freight) {
        HBox doors = Kept.row(Palette.GAP_LOOSE,
                door("The ships on the map", Palette.ACCENT, this::openMapAtPort),
                door("its books on Sectors", Palette.BUSINESS, () -> ui.sectorScreen.openSectorBooks(freight, "Income")));
        doors.setAlignment(Pos.CENTER_LEFT);
        return doors;
    }

    /**
     * One kind of berth: its name, how many stand and the room they are, and the month's tonnes against it (UX9: the same reading in the bar, the
     * words and the table; a kind at or over its room is the warning's tone with the word "full", the tonnes on site said beside it).
     */
    VBox berthRow(FreightView.Berth b) {
        String colour = berthTone(b);
        int size = narrow() ? Palette.SIZE_BODY : Palette.SIZE_LABEL;
        String says = b.berths() <= 0 ? "no berth" : String.format("%,d %s · %,.0f t a month", b.berths(), b.berths() == 1 ? "berth" : "berths", b.capacity());
        if (b.onSite() > 0) says += String.format(" · %,.0f t more on site", b.onSite());
        Region dot = Kept.region();
        dot.setMinSize(10, 10);
        Pieces.prefSize(dot, 10, 10);
        dot.setMaxSize(10, 10);
        dot.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 2;");
        Label name = Kept.label(b.kind().label());
        name.setStyle(Palette.strong(size, b.full() ? colour : Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        javafx.scene.layout.FlowPane head = Kept.flow(8, 2);
        head.getChildren().addAll(dot, name);
        if (b.full()) head.getChildren().add(Kept.scope("full", () -> {
            Label full = Kept.label(FULL);
            full.setStyle(Palette.strong(size, colour));
            full.setMinWidth(Region.USE_PREF_SIZE);
            return full;
        }));
        head.getChildren().add(words(says, size, b.berths() <= 0 ? Palette.TEXT_MUTED : Palette.TEXT_LABEL));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox row = Kept.column(3, head);
        // Kept (KP2): the bar and the reading under the name are one of two, or none.
        if (b.capacity() > 0) {
            row.getChildren().add(Kept.scope("bar", () -> bulletBar(b.tonnes(), b.capacity(), colour, 0, null)));
            row.getChildren().add(Kept.scope("reading", () -> words(berthReading(b), size, b.full() ? colour : Palette.TEXT_MUTED)));
        } else if (b.tonnes() > 0) {
            row.getChildren().add(Kept.scope("handled", () -> words(String.format("%,.0f t handled", b.tonnes()),
                    size, Palette.TEXT_MUTED)));
        }
        return row;
    }

    /** HANDLING AND DUES, BY KIND: what a tonne is billed, what the kind billed, and the dues it paid the city; the kinds with a berth or a tonne, and the All line. */
    VBox portBillCard(FreightView.PortsPage p) {
        double[] widths = narrow() ? new double[] {100, 92, 86, 86, 80} : new double[] {112, 80, 80, 92, 80};
        javafx.scene.layout.GridPane table = grid(widths, rightAfterFirst(5));
        String[] heads = {"", "handled", "a tonne", "billed", "dues"};
        for (int c = 0; c < heads.length; c++) table.add(gridCell(heads[c], Palette.TEXT_LABEL, Palette.SIZE_BODY, c > 0, true), c, 0);
        int line = 1;
        for (FreightView.Berth b : p.kinds()) {
            if (!b.inUse()) continue;
            final int at = line++;
            // Kept (KP2): a row a kind of berth, keyed by the kind.
            Kept.scope(b.kind(), () -> {
                String tone = b.full() ? Palette.WARN : Palette.TEXT_HEAD;
                table.add(gridCell(b.kind().label(), b.full() ? Palette.WARN : Palette.TEXT_BODY, Palette.SIZE_BODY, false), 0, at);
                table.add(gridCell(String.format("%,.0f t", b.tonnes()), tone, Palette.SIZE_BODY, true), 1, at);
                table.add(gridCell(b.quote().known() ? unitPrice(b.quote().quote()) : "—", Palette.TEXT_MUTED, Palette.SIZE_BODY, true), 2, at);
                table.add(gridCell(money(b.handlingBilled()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), 3, at);
                table.add(gridCell(money(b.dues()), Palette.TEXT_MUTED, Palette.SIZE_BODY, true), 4, at);
            });
        }
        table.add(gridCell("All", Palette.TEXT_LABEL, Palette.SIZE_BODY, false), 0, line);
        table.add(gridCell(String.format("%,.0f t", p.tonnes()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), 1, line);
        table.add(gridCell("", Palette.TEXT_MUTED, Palette.SIZE_BODY, true), 2, line);
        table.add(gridCell(money(p.handlingBilled()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), 3, line);
        table.add(gridCell(money(p.duesPaid()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), 4, line);
        return ServicesScreen.card(cardHead(Icons.COIN, Palette.BUSINESS, "Handling and dues", null), table,
                words("a tonne is the handling quote with the port dues in it; the billed column is what the shippers paid Freight, "
                        + "the dues column what Freight paid the city", Palette.SIZE_BODY, Palette.TEXT_MUTED));
    }

    /** THE SHIPS THAT CALLED: the month's calls by ship class, and what a call carries (UX9: under the table in the panel, beside it wide). */
    VBox shipsCard(FreightView.PortsPage p) {
        java.util.Map<Ports.Ship, Integer> byShip = callsByShip();
        VBox card = ServicesScreen.card(cardHead(Icons.TANKER, Palette.ACCENT, "The ships that called", null));
        // Kept (KP2): the note or the table, a scope each; a table's row a scope keyed by its ship class, which come and go.
        if (byShip.isEmpty()) {
            card.getChildren().add(Kept.scope("none", () -> words("No ship called last month.", Palette.SIZE_BODY, Palette.TEXT_MUTED)));
            return card;
        }
        card.getChildren().add(Kept.scope("table", () -> {
            javafx.scene.layout.GridPane table = grid(narrow() ? new double[] {130, 56, 100, 100} : new double[] {150, 60, 100, 110}, rightAfterFirst(4));
            String[] heads = {"", "calls", "a call carries", "kind"};
            for (int c = 0; c < heads.length; c++) table.add(gridCell(heads[c], Palette.TEXT_LABEL, Palette.SIZE_BODY, c > 0, true), c, 0);
            int line = 1;
            for (java.util.Map.Entry<Ports.Ship, Integer> e : byShip.entrySet()) {
                final int at = line++;
                Kept.scope(e.getKey(), () -> {
                    Ports.Ship s = e.getKey();
                    table.add(gridCell(s.label(), Palette.TEXT_BODY, Palette.SIZE_BODY, false), 0, at);
                    table.add(gridCell(String.format("%,d", e.getValue()), Palette.TEXT_HEAD, Palette.SIZE_BODY, true), 1, at);
                    table.add(gridCell(String.format("%,.0f t", s.tonnes()), Palette.TEXT_MUTED, Palette.SIZE_BODY, true), 2, at);
                    table.add(gridCell(s.cargo().label(), Palette.TEXT_MUTED, Palette.SIZE_BODY, true), 3, at);
                });
            }
            return table;
        }));
        card.getChildren().add(Kept.scope("calls", () -> words(String.format("%,d calls in the month, the ships of the map", p.calls()),
                Palette.SIZE_BODY, Palette.TEXT_MUTED)));
        return card;
    }

    /** The month's calls by ship class, in the classes' order, those with none left out. */
    java.util.Map<Ports.Ship, Integer> callsByShip() {
        // FR4: FreightView holds the calls by kind (Berth.calls()) and not by class: the schedule's own calls are counted here.
        java.util.Map<Ports.Ship, Integer> out = new java.util.EnumMap<>(Ports.Ship.class);
        if (ui.game.getWorld() == null) return out;
        for (BoatSchedule.Call c : ui.game.boats(java.util.List.of()).calls()) out.merge(c.ship(), 1, Integer::sum);
        return out;
    }

    /**
     * "The ships on the map": the land office's map over the window on the
     * city's terminals (the same door the minimap opens, UserInterface
     * .openMapOn()) - the box round every berthed work on the shore, its
     * quay's end included, with the map's margin; with none standing, the map
     * as Expand opens it.
     */
    void openMapAtPort() {
        MiniMapFrame.Box box = null;
        for (CityShore.Work w : ui.game.getCityMap().shore().works()) {
            if (!w.berthed()) continue;
            double[] end = w.berth();
            long ex = (long) Math.floor(end[0]), ey = (long) Math.floor(end[1]);
            box = MiniMapFrame.union(box, new MiniMapFrame.Box(
                    Math.min(w.x0(), ex), Math.min(w.y0(), ey),
                    Math.max(w.x0() + w.w(), ex + 1), Math.max(w.y0() + w.h(), ey + 1)));
        }
        ui.openMapOn(box == null ? null : MiniMapFrame.withMargin(box));
    }

    /* =====================================================================
       THE COST LINES' WORDS (UX21)

       The Books page is gone: each mode says its own cost in one line at its
       foot, a door to Government › Spending (costLine()). What the Books said
       is kept here where something still reads it: PanelBench.s accessors name
       ROADS_UPKEEP.
       ===================================================================== */

    /** The roads' cost line's words: the roads' repairs and the transit lines', which are one bill (EconomyManager.getRoadUpkeep(), the INFRASTRUCTURE category's). */
    static final String ROADS_UPKEEP = "Upkeep of the roads and the transit lines";

    /** ...and with no road or line built. */
    static final String ROADS_NO_UPKEEP = "No road or line is built, so nothing is kept up.";

}
