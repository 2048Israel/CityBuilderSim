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
 * a division strip, and the Ports a page of their own. UX21: the strip is gone,
 * Freight is one page (the city's carrier moved in, the trucks and the railway
 * each a door to the sector's division) and Ports another (FREIGHT and PORTS,
 * below). open("The railway") and openDivision() still land on Freight.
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

    String infraPage = "Roads";

    /** The division a caller last asked for (openDivision(); FR4). UX21: the divisions are one Freight page and nothing chooses between them, so this is only what the benches set and read; kept while the game runs, not saved. */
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

    /** The page's scope key: its name (UX21: Freight is one page, whatever division was asked for). */
    private String pageKey() { return infraPage; }

    /* ---------------------------------------------------------------------
       THE PANEL'S FRAME (UX9, 2026-12-01)

       Beside the map the page is a head that stays (the four modes' chips,
       UX21) over a body that scrolls: the page in its column. The path line over
       it has the title and the Back and Wide buttons, so there is no title head
       here. Freight is one page (UX21), and Ports another.
       --------------------------------------------------------------------- */

    /** The page drawn in the panel (UX9): PanelPieces' head over its body, the figures row and the page in its column. */
    private void drawPanelPage(List<CityNeeds.Need> all) {
        VBox column = PanelPieces.column();
        Kept.scope(pageKey(), () -> {
            switch (infraPage) {
                case "Transit" -> transitPage(column);
                case "Freight" -> freightPage(column);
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
        // Kept (KP2): each page is a scope keyed by its name, so nothing of one
        // page is handed to another, and a page opened has a scroller of its own, at its top.
        Kept.scope(pageKey(), () -> {
            VBox page = widePage();
            switch (infraPage) {
                case "Transit" -> transitPage(page);
                case "Freight" -> freightPage(page);
                case "Ports"   -> portsPage(page);
                default        -> roadsPage(page, all);
            }

            javafx.scene.layout.GridPane strip = Kept.scope("pages", this::modeStrip);

            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head), strip);
            frame.setMaxWidth(PAGE_WIDE);
            frame.setFillWidth(true);
            Pieces.pad(frame, Pieces.FRAME_ROOM);

            // THE FRAME DOES NOT SCROLL (as Services' since 0.7.28): the head and the four modes
            // stay put; only the page under them moves.
            body = ui.scrolled(page, FRAME_CHROME);
            final javafx.scene.control.ScrollPane scroller = body;
            // UX21: the chips are taller than the old strip and their notes wrap, so the scroller takes what the laid-out frame leaves
            // (Bank's), bound once per frame since a kept scroller is handed back each draw.
            if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
                scroller.prefHeightProperty().unbind();
                scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                        () -> Math.max(260, ui.menuScroller.getHeight()
                                - (frame.getHeight() > 0 ? frame.getHeight() + STAGE_REST : FRAME_CHROME)),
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

        double riders = roads.getTransitRiders();
        chips.add(riders > 0
                ? new ModeChip("Transit", INFRA_ICONS[1], people(riders), pct(roads.getRiderShare()) + " of commuters ride", Palette.TEXT_HEAD)
                : new ModeChip("Transit", INFRA_ICONS[1], "none", "nobody rides", Palette.TEXT_MUTED));

        FreightView.Legs legs = freight.legs();
        chips.add(legs.longHaul() > 0
                ? new ModeChip("Freight", INFRA_ICONS[2], String.format("%,.0f t", legs.longHaul()), "a month, " + carriedBy(legs), Palette.TEXT_HEAD)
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
        page.getChildren().add(Kept.scope("traffic", this::trafficSwitch));
        if (narrow()) {
            page.getChildren().add(Kept.scope("statement", () -> PanelPieces.openWide(ui,
                    "The network, the streams and the cars, line by line", null)));
        } else {
            page.getChildren().add(Kept.scope("details", () -> details("roads", "the network, the streams and the cars, line by line",
                    detailsOpen, ui::redraw, () -> roadsStatement(roads, walk))));
        }
    }

    /** (UXM1) The chip's words: what Roads' switch opens, the console's traffic lens (MapLenses). */
    static final String TRAFFIC_ON_MAP = "Traffic on the map";

    /**
     * "Traffic on the map" (UXM1, mockup 5): the switch of the console's traffic lens, the accent's while it is on; pressed it is
     * on or off and the page drawn again. In the panel the streets are tinted beside it; wide, once the map comes forward.
     */
    private Label trafficSwitch() {
        boolean on = ui.frame != null && ui.frame.console.trafficOn();
        String tone = on ? Palette.ACCENT : Palette.TEXT_LABEL;
        Label l = Pieces.chip(TRAFFIC_ON_MAP, tone, Pieces.icon(Icons.MAPTINT, tone, 12));
        l.setId("roads.traffic");
        Kept.give(l.cursorProperty(), javafx.scene.Cursor.HAND);
        Kept.give(l.onMouseClickedProperty(), e -> {
            e.consume();
            if (ui.frame == null) return;
            ui.frame.console.traffic(!ui.frame.console.trafficOn());
        });
        Kept.tip(l, "Tints every street on the map by the streets' flow: red congested, amber busy, green clear. The model keeps one flow "
                + "for the city's streets, so every street is one colour. The console's Traffic lens is the same.", 300);
        return l;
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
        ham.citybuildersim.sectors.Freight.FirstStation first = FreightView.firstStation(freight);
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
        Pieces.prefSize(swatch, 10, 10);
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
        Ladder ladder = ui.policyScreen.ownLadder("fare", fare,
                Ladder.money(0, TaxPolicy.MAX_TRANSIT_FARE, TaxPolicy.MAX_TRANSIT_FARE / 20, ui.game.getDenomination()), reads);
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
                                : unitPrice(policy.monthlyFare()) + " a month for " + String.format("%.0f", TaxPolicy.JOURNEYS_A_MONTH)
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
       FREIGHT (0.7.29; FR4; UX21)

       The page's question: what does moving it add to what a good costs, and
       what does the city keep of the bill? One page since UX21 (the All,
       Haulage and Rail chips are gone; a caller that asks for a division, or
       open("The railway"), lands here). The lead says what moving adds to the
       dearest good; the month's bill is one bar - paid abroad, kept, billed at
       home; the dearest goods to move are a bar each, the lorry's figure
       hatched beyond where a good comes in for less than by lorry. The Freight
       sector is the city's carrier (moves.md: its word and head figures left
       Sectors' Freight page for here): what it kept and took, its dues, what
       holds it, its investors' word, and a door to its pages. Then the trucks
       and the railway, each a door to the sector's division. No cost line:
       Freight is a business, not the city's spending.
       ===================================================================== */

    /** What the railway card says with no track laid and no station asked for (UX9: one line; the bill follows only while something crossed). */
    static final String NO_TRACK = "Nobody has laid a line: every tonne leaves by lorry, and the freight is paid to the world.";

    /** What the trucks' line says with no depot and no truck (UX9). */
    static final String NO_DEPOT = "No truck depot stands and no truck is owned: the shippers' own vans carry every tonne.";

    /** What the trucks' line says of a fleet with no depot to keep it (UX9). */
    static final String NO_DEPOT_CARD = "No truck depot stands.";

    /** The dearest goods' heading (UX21; PanelBench.bandHead() reads it) and what the bars are shares of. */
    static final String BAND_HEAD = "THE DEAREST TO MOVE";
    static final String BAND_HINT = "a share of its import price; hatched, what a lorry would add where it comes in for less";

    /** What the table says with no good to draw (as before UX9: the one line, in both forms). */
    static final String NO_BAND = "Nothing this city trades has both a world buyer and a world seller yet, so there is no band to show.";

    /** The goods of each group the panel lists before "Open wide" (UX21: the first five bulk goods and three goods; the wide page lists every one). */
    static final int PANEL_BULK = 5, PANEL_GOODS = 3;

    /** The freight business's divisions a caller may still ask openDivision() for (FR4; UX21: they are one page now, and the strip is gone). */
    static final String[] DIVISIONS = {"All", "Haulage", "Rail"};

    /**
     * How the long haul's tonnes crossed, in the page's words (UX21): "all by lorry" while only the lorries carried, else "by" and the modes
     * that did, in the legs' order ("by lorry, rail"). The Freight chip says it under its figure and the lead above the bill.
     */
    static String carriedBy(FreightView.Legs legs) {
        List<String> by = new ArrayList<>();
        for (FreightView.Row r : legs.of(FreightView.Leg.LONG_HAUL)) {
            if (r.tonnes() > 0) by.add(r.mode() == FreightView.Mode.WORLD_LORRY ? "lorry" : r.mode().label().toLowerCase());
        }
        return by.equals(List.of("lorry")) ? "all by lorry" : "by " + String.join(", ", by);
    }

    /** The Freight page, in both forms (UX21): the lead, the month's bill, the dearest goods, the carrier, the lorries, the trucks and the railway. */
    void freightPage(VBox page) {
        ham.citybuildersim.sectors.Freight freight = ui.game.getSectors().freight();
        FreightView.View view = FreightView.of(ui.game);
        List<GoodBar> bars = goodBars();
        double dearest = FreightView.dearestShare(ui.game);

        // Kept (KP2): each part of the page a scope of its own.
        page.getChildren().add(Kept.scope("lead", () -> freightLead(freight, view.legs(), dearest, !bars.isEmpty())));
        page.getChildren().add(Kept.scope("bill head", () -> heading("THE MONTH'S BILL", BILL_INFO,
                money(freight.getTruckBill()) + " if all by lorry · each figure opens the railway")));
        page.getChildren().add(Kept.scope("bill", () -> billCard(freight)));
        page.getChildren().add(Kept.scope("dearest head", () -> heading(BAND_HEAD, BAND_INFO, BAND_HINT)));
        page.getChildren().add(Kept.scope("dearest", () -> dearestCard(bars)));
        page.getChildren().add(Kept.scope("carrier", () -> carrierCard(freight, view.ports())));
        page.getChildren().add(Kept.scope("lorries", this::lorriesCard));
        page.getChildren().add(Kept.scope("trucks", () -> trucksCard(view.haulage())));
        page.getChildren().add(Kept.scope("railway", () -> railwayCard(freight, view.rail())));
    }

    /** The lead: what moving adds to the dearest good, and the tonnes that crossed with what is paid abroad. */
    private HBox freightLead(ham.citybuildersim.sectors.Freight freight, FreightView.Legs legs, double dearest, boolean anyGood) {
        boolean weighed = anyGood && dearest > 0;
        double abroad = freight.getPaidAbroad();
        String detail = legs.longHaul() > 0
                ? String.format("%,.0f t a month cross the edge, %s", legs.longHaul(), carriedBy(legs))
                        + (Double.isFinite(abroad) && abroad > 0 ? "; " + money(abroad) + " of the bill is paid abroad." : ".")
                : "No tonne crossed the edge last month.";
        return alarmCard(Icons.LORRY, weighed ? Palette.ORE : null,
                weighed ? "Moving it adds up to " + pct(dearest) + " to what a good costs" : "No good has a cost of moving it to weigh yet", detail, null);
    }

    /** THE MONTH'S BILL: the lorry bill as one bar - paid abroad, kept, billed at home - each part a door to the railway, its key with the figures under it. */
    private VBox billCard(ham.citybuildersim.sectors.Freight freight) {
        double truck = freight.getTruckBill(), home = freight.getHaulageBilled(), abroad = freight.getPaidAbroad(), kept = freight.getKept();
        if (!(truck > 0)) {
            return Kept.scope("nothing", () -> ServicesScreen.card(PanelPieces.sentence("Nothing crossed the boundary last month.", Palette.TEXT_LABEL)));
        }
        boolean split = Double.isFinite(abroad) && Double.isFinite(kept);
        Runnable rail = () -> ui.sectorScreen.openFreightAt(FreightView.Division.RAIL);
        List<Segment> parts = new ArrayList<>();
        if (split) {
            parts.add(new Segment(abroad, Palette.ORE, false, null, null, "paid abroad " + money(abroad), rail));
            parts.add(new Segment(kept, Palette.MONEY, false, null, null, "kept " + money(kept), rail));
            parts.add(new Segment(home, Palette.BUSINESS, false, null, null, "billed at home " + money(home), rail));
        } else {
            // A save from before the split was kept: the rest of the bill, unsplit until a month runs.
            parts.add(new Segment(home, Palette.BUSINESS, false, null, null, "billed at home " + money(home), rail));
            parts.add(new Segment(Math.max(0, truck - home), Palette.TEXT_SPENT, true, null, null, "paid abroad or kept: " + UNKNOWN_YET, rail));
        }
        SegmentBar bar = segmentBar(parts, truck, List.of(), 0, 22);
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        if (split) {
            key.getChildren().addAll(Kept.scope("abroad", () -> keySwatch(Palette.ORE, "paid abroad " + money(abroad))),
                    Kept.scope("kept", () -> keySwatch(Palette.MONEY, "kept " + money(kept))),
                    Kept.scope("home", () -> keySwatch(Palette.BUSINESS, "billed at home " + money(home))));
        } else {
            key.getChildren().addAll(Kept.scope("home", () -> keySwatch(Palette.BUSINESS, "billed at home " + money(home))),
                    Kept.scope("unsplit", () -> keySwatch(Palette.TEXT_SPENT, "paid abroad or kept: " + UNKNOWN_YET)));
        }
        String foot = split
                ? "paid abroad leaves the city · kept, neither is paid · billed at home " + money(home) + (home > 0 ? " stays in the city" : ": nothing goes by the city's rail")
                : "the railway billed " + money(home) + " at home; the rest is unsplit: " + UNKNOWN_YET;
        return ServicesScreen.card(Kept.column(8, bar, key, words(foot, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
    }

    /** THE DEAREST TO MOVE: a bar a good, bulk first and then the rest, each by what moving adds to it; the lorry's figure hatched beyond where it would add more. The panel lists the first rows and says where the rest are. */
    private VBox dearestCard(List<GoodBar> bars) {
        if (bars.isEmpty()) return ServicesScreen.card(PanelPieces.sentence(NO_BAND, Palette.TEXT_LABEL));
        double widest = 0.01;
        int bulk = 0, goods = 0;
        for (GoodBar b : bars) {
            widest = Math.max(widest, Math.max(b.byLorry(), b.delivered()));
            if (b.good().traffic() == Traffic.BULK) bulk++; else goods++;
        }
        final double scale = widest;
        final int bulkAll = bulk, goodsAll = goods;
        int limitBulk = narrow() ? PANEL_BULK : Integer.MAX_VALUE, limitGoods = narrow() ? PANEL_GOODS : Integer.MAX_VALUE;
        int shownBulk = 0, shownGoods = 0;
        VBox box = Kept.column(6);
        for (GoodBar b : bars) {
            boolean isBulk = b.good().traffic() == Traffic.BULK;
            if (isBulk ? shownBulk >= limitBulk : shownGoods >= limitGoods) continue;
            if (isBulk ? shownBulk++ == 0 : shownGoods++ == 0) {
                String head = isBulk ? "BULK · RAIL COULD TAKE IT · " + bulkAll + (bulkAll == 1 ? " GOOD" : " GOODS") : "GOODS · " + goodsAll;
                box.getChildren().add(Kept.scope(isBulk ? "bulk" : "goods", () -> {
                    Label l = Kept.label(head);
                    l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                    l.setMinWidth(Region.USE_PREF_SIZE);
                    return l;
                }));
            }
            box.getChildren().add(Kept.scope(b.good(), () -> goodRow(b, scale)));
        }
        VBox outer = Kept.column(PanelPieces.GAP, ServicesScreen.card(box));
        String all = bars.size() + " goods in all";
        if (shownBulk + shownGoods < bars.size()) {
            outer.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, all, "Wide has every good, each with its bar")));
        } else {
            outer.getChildren().add(Kept.scope("all", () -> words(all, Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        return outer;
    }

    /** One good: its name, its bar on the page's one scale, and what moving adds to it. */
    private HBox goodRow(GoodBar b, double scale) {
        Label name = words(b.good().label(), Palette.SIZE_BODY, Palette.TEXT_BODY);
        double w = narrow() ? 112 : 170;
        name.setMinWidth(w);
        name.setPrefWidth(w);
        name.setMaxWidth(w);
        Kept.tip(name, b.tip(), 300);
        List<Segment> parts = new ArrayList<>();
        parts.add(Segment.of(Math.max(0, b.delivered()), Palette.ORE));
        if (!pct(b.byLorry()).equals(pct(b.delivered())) && b.byLorry() > b.delivered()) {
            parts.add(new Segment(b.byLorry() - b.delivered(), Palette.ORE, true, null, null, "by lorry it would add " + pct(b.byLorry()), null));
        }
        SegmentBar bar = segmentBar(parts, scale, List.of(), 0, 10);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label at = figure(pct(b.delivered()), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        at.setMinWidth(40);
        at.setAlignment(Pos.CENTER_RIGHT);
        HBox row = Kept.row(Palette.GAP, name, bar, at);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * THE CITY'S CARRIER (moves.md): the Freight sector as the city's business - its icon, what it kept this month (Sectors' list's own
     * figure, SectorsView), what it took and the ports' handling in it, the port dues it pays the city, what holds its plant (the gate,
     * worded as SectorFlow.THROTTLES), its investors' word, and three ways into its pages.
     */
    private VBox carrierCard(ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage ports) {
        SectorsView.Row row = null;
        for (SectorsView.Row r : SectorsView.rows(ui.game)) if (r.sector() == freight) row = r;
        double kept = row == null ? 0 : row.kept();
        String subtitle = row == null || row.standing() <= 0 ? "nothing of its own stands yet"
                : String.format("%s workers · running at %s", people(row.workers()), pct(row.runsAt()))
                        + (row.gate() >= 0 ? " · held by " + SectorFlow.THROTTLES[row.gate()] + " " + pct(row.gateRatio()) : "");
        double took = ui.game.getSectorBooks().get(freight).revenue();
        double dues = ui.game.getEconomyManager().getPortDues();
        String word = BuildCard.sectorInvestors(ui.game, freight).word();

        Label name = Kept.label("Freight · the city's carrier");
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        VBox text = Kept.column(1, name, PanelPieces.note(subtitle, Palette.TEXT_LABEL));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        Label f = Kept.label(signedTight(Math.abs(kept), kept < 0));
        f.setStyle(Palette.figure(Palette.SIZE_HEADING + 1, kept < 0 ? Palette.BAD : Palette.TEXT_HEAD));
        f.setMinWidth(Region.USE_PREF_SIZE);
        Label cap = Kept.label("kept, a month");
        cap.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        cap.setMinWidth(Region.USE_PREF_SIZE);
        VBox amount = Kept.column(0, f, cap);
        amount.setAlignment(Pos.CENTER_RIGHT);
        HBox head = Kept.row(10, iconSquare(Icons.ofSector(freight), Palette.BUSINESS, 28, 14), text, amount);
        head.setAlignment(Pos.CENTER_LEFT);

        VBox card = ServicesScreen.card(head,
                moneyLine("took, a month" + (ports.handlingBilled() > 0 ? " · the ports' handling " + money(ports.handlingBilled()) : ""), money(took)),
                moneyLine("pays the city in port dues", money(dues)));
        if (!word.isEmpty()) card.getChildren().add(Kept.scope("word", () -> words(word, Palette.SIZE_LABEL, Palette.TEXT_LABEL)));
        card.getChildren().add(Kept.scope("doors", () -> {
            HBox doors = Kept.row(Palette.GAP_LOOSE,
                    door("The month", Palette.ACCENT, () -> ui.sectorScreen.openSectorBooks(freight, "Operations")),
                    door("The books", Palette.ACCENT, () -> ui.sectorScreen.openSectorBooks(freight, "Income")),
                    door("Investors", Palette.ACCENT, () -> ui.sectorScreen.openSectorBooks(freight, "Investors")));
            doors.setAlignment(Pos.CENTER_LEFT);
            return doors;
        }));
        return card;
    }

    /** A line of a card: the words that wrap and a figure at the right of them. */
    private HBox moneyLine(String says, String figure) {
        Label w = words(says, Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        w.setMinWidth(0);
        HBox.setHgrow(w, Priority.ALWAYS);
        HBox row = Kept.row(10, w, figure(figure, Palette.SIZE_BODY, Palette.TEXT_HEAD));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * THE TRUCKS: the city leg's carriers, their room and what they carried (FreightView.HaulagePage), a door to Freight's Haulage division
     * on Sectors; under the card, while the fleet is there, the share of the leg its trucks reach and the trucks short, in the Freight
     * circle's verdict colour (UX17: haulageShort(); they were amber beside a red circle).
     */
    private VBox trucksCard(FreightView.HaulagePage h) {
        boolean none = h.trucks() <= 0 && h.depots() <= 0 && h.legTonnes() <= 0;
        String says = none ? NO_DEPOT
                : String.format("%,.0f trucks, room for %,.0f · carried %,.0f t of the city leg's %,.0f t", h.trucks(), h.depotRoom(), h.carried(), h.legTonnes())
                        + (h.depots() <= 0 ? " · " + NO_DEPOT_CARD : "");
        Runnable go = () -> ui.sectorScreen.openFreightAt(FreightView.Division.HAULAGE);
        VBox box = Kept.column(PanelPieces.GAP, choiceCard(Icons.LORRY, Palette.ORE, "The city's trucks", says, door("Haulage", Palette.ACCENT, go), go,
                "Freight on Sectors: its Haulage division", none));
        if (!none || h.shortBy() > 0) {
            box.getChildren().add(Kept.scope("reach", () -> {
                javafx.scene.layout.FlowPane line = Kept.flow(6, 0);
                line.getChildren().add(words("its trucks reach " + pct(h.share()) + " of the city leg", Palette.SIZE_LABEL,
                        h.share() + 1e-9 >= 1 ? Palette.TEXT_LABEL : haulageShort()));
                if (h.shortBy() > 0) {
                    line.getChildren().add(Kept.scope("short", () -> words(String.format("%,.1f trucks short", h.shortBy()), Palette.SIZE_LABEL, haulageShort())));
                }
                return line;
            }));
        }
        return box;
    }

    /** What short haulage is coloured (UX17): the Freight circle's verdict (CityNeeds.freight()), amber at least. */
    private String haulageShort() {
        CityNeeds.Need freight = CityNeeds.freight(ui.game);
        return BuildScreen.verdict(Math.max(1, freight == null ? 0 : freight.verdictLevel()));
    }

    /** THE RAILWAY: what it carries; with no station, why not yet - the freight against what a first station wants (FreightView.firstStation()); a door to Freight's Rail division. */
    private VBox railwayCard(ham.citybuildersim.sectors.Freight freight, FreightView.RailPage r) {
        ham.citybuildersim.sectors.Freight.FirstStation first = FreightView.firstStation(freight);
        String says = first != null
                ? String.format("the freight is %,.0f t a month from a first station (it wants %,.0f t): not yet", first.carry(), first.wants())
                : r.track() <= 0 && r.carried() <= 0 ? NO_TRACK
                : String.format("carries %,.0f t a month, billed at home %s", r.carried(), money(r.billed()))
                        + (r.quote().known() ? " · charges " + pct(r.quote().quote()) + " of a lorry" : "");
        Runnable go = () -> ui.sectorScreen.openFreightAt(FreightView.Division.RAIL);
        return choiceCard(Icons.LOCOMOTIVE, Palette.ORE, "A railway for the bulk", says, door("Rail", Palette.ACCENT, go), go,
                "Freight on Sectors: its Rail division", first != null);
    }

    /** The bill three ways (P21, rewritten: what neither is paid is kept, not paid abroad). */
    static final String BILL_INFO = "The month's lorry bill is what the tonnes that crossed the city's boundary "
            + "would have cost entirely by lorry. It is three things. Billed at home is the railway's revenue, "
            + "for the part it carried, and it stays in the city - somebody's wages, somebody's profit. Paid "
            + "abroad is what the lorries - and, with a port, the ships - were paid for the part it did not "
            + "carry, and it leaves the city with the cargo. Kept is what neither is paid: the railway's quote under the lorry rate, on what it "
            + "carried. Billed at home and kept stay in the city: that is the difference a railway makes to the "
            + "trade balance, before it makes any difference to the road.";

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

    /** One good's bar, worked out without drawing it: its shares of today's import price, and its words. */
    record GoodBar(Good good, double margin, double abroad, double rail, double byLorry, double delivered, double band,
                   String tip) { }

    /** Every good the city can both buy and sell and can move in its era (FreightView.movable()), as GoodBar - bulk first, then the rest, each by its delivered share (FreightView.movingShare()), the widest first. */
    List<GoodBar> goodBars() {
        List<GoodBar> bulk = new ArrayList<>(), goods = new ArrayList<>();
        for (Good g : FreightView.movable(ui.game)) {
            GoodsMarket m = ui.game.getMarkets().get(g);
            double imp = m.importPrice();
            double band = (m.importPrice() - m.exportPrice()) / imp;
            double delivered = FreightView.movingShare(m);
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

    /* =====================================================================
       PORTS (FR4, 2026-10-19; UX21)

       The sea terminals are the city's: the dues are its revenue, not a
       sector's. The page's question: how full are the berths, and what do
       they bring? The berths as a ring with the tonnes and the ships that
       called; the money as it flows - the shippers pay Freight for handling,
       Freight pays the city its dues, the city keeps them less the upkeep -
       with a door to Policy's dial and to Freight's books; the four kinds of
       berth the game has, the city's lit; and room for more as choices, each
       opening Build on its template. The cost line is the dues less the
       upkeep. With no terminal, no tonne and none on site: one line and Build.
       ===================================================================== */

    /** What the Ports page says with no sea terminal standing (UX9): this one line, in both forms, and the one build button. */
    static final String NO_TERMINAL = "No sea terminal stands: every tonne goes by lorry or by train.";

    /** The word a kind of berth says when its tonnes are at or over its room (UX9). */
    static final String FULL = "full";

    /** The tone a kind of berth is drawn in (UX9): the warning's when its berths are full, its cargo's colour while they have room. */
    static String berthTone(FreightView.Berth b) { return b.full() ? Palette.WARN : cargoColour(b.kind()); }

    /** The four kinds of berth, in the page's order (UX21): general cargo, bulk, containers, tankers. */
    static final Ports.Cargo[] KIND_ORDER = {Ports.Cargo.GENERAL, Ports.Cargo.DRY_BULK, Ports.Cargo.CONTAINER, Ports.Cargo.LIQUID};

    /** Each kind's icon (UX21): the anchor, the ship loader, the box and the tanker. */
    static String cargoIcon(Ports.Cargo kind) {
        switch (kind) {
            case LIQUID:    return Icons.TANKER;
            case DRY_BULK:  return Icons.SHIPLOADER;
            case CONTAINER: return Icons.CONTAINER;
            default:        return Icons.ANCHOR;
        }
    }

    /** What a berth of a kind is called in a sentence (UX21). */
    static String berthName(Ports.Cargo kind) {
        switch (kind) {
            case LIQUID:    return "tanker berth";
            case DRY_BULK:  return "bulk berth";
            case CONTAINER: return "container berth";
            default:        return "general cargo berth";
        }
    }

    /** The Ports page, in both forms (UX21; with no terminal, one line and the build button). */
    void portsPage(VBox page) {
        ham.citybuildersim.sectors.Freight freight = ui.game.getSectors().freight();
        FreightView.PortsPage p = FreightView.of(ui.game).ports();

        // Nothing standing, nothing on site and nothing billed: a first terminal on site, or the last one's month, has the page.
        if (!p.listed()) {
            page.getChildren().add(Kept.scope("none", () -> ServicesScreen.card(
                    infoLine(NO_TERMINAL, PORTS_INFO, true, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.CARD_WIDE - 30 : 700),
                    PanelPieces.buildFor(this::buildPorts))));
            return;
        }
        EconomyManager econ = ui.game.getEconomyManager();
        double dues = econ.getPortDues(), upkeep = econ.getPortUpkeep(), net = dues - upkeep;

        // Kept (KP2): each part of the page a scope of its own; a kind's tile and a choice are keyed by the kind.
        page.getChildren().add(Kept.scope("berths", () -> berthCard(p)));
        page.getChildren().add(Kept.scope("flow head", () -> heading("THE MONEY AS IT FLOWS", PORTS_INFO, "the dues are a tax: Policy sets them")));
        page.getChildren().add(Kept.scope("flow", () -> flowCard(freight, p, dues, upkeep, net)));
        page.getChildren().add(Kept.scope("kinds head", () -> heading("ITS BERTHS, BY THE SHIPS THEY TAKE", BERTHS_INFO, "what the city has, and what it could build")));
        page.getChildren().add(Kept.scope("kinds", () -> kindsCard(p)));
        List<Ports.Cargo> more = new ArrayList<>();
        for (Ports.Cargo kind : KIND_ORDER) if (berthTemplate(kind) != null) more.add(kind);
        if (!more.isEmpty()) {
            page.getChildren().add(Kept.scope("more head", () -> heading("ROOM FOR MORE", null, pct(p.use()) + " of the room is used")));
            for (Ports.Cargo kind : more) page.getChildren().add(Kept.scope(kind, () -> moreBerth(kind, p.of(kind))));
        }
        // UX21: the mode's cost in ONE line at its foot: the dues paid the city less the berths' upkeep (EconomyManager's own getters).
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

    /** A kind's reading, said the same in its tile's tip and its choice (UX9): the tonnes against the room and the share of it. */
    static String berthReading(FreightView.Berth b) {
        return String.format("%,.0f t handled of %,.0f t · %s", b.tonnes(), b.capacity(), pct(b.use()));
    }

    /** The calls and what a call carries, in words (UX21): "22 ships called, each of 5,500 t"; with ships of several classes, each class's count and size. */
    String callsWords(FreightView.PortsPage p) {
        if (p.calls() <= 0) return "no ship called in the month";
        java.util.Map<Ports.Ship, Integer> by = callsByShip();
        String ships = p.calls() == 1 ? "ship" : "ships";
        if (by.size() == 1) return String.format("%,d %s called, each of %,.0f t", p.calls(), ships, by.keySet().iterator().next().tonnes());
        if (by.isEmpty()) return String.format("%,d %s called", p.calls(), ships);
        List<String> parts = new ArrayList<>();
        for (java.util.Map.Entry<Ports.Ship, Integer> e : by.entrySet()) {
            parts.add(String.format("%,d %s of %,.0f t", e.getValue(), e.getKey().label(), e.getKey().tonnes()));
        }
        return String.format("%,d %s called: %s", p.calls(), ships, String.join(", ", parts));
    }

    /** THE BERTHS AS A RING: the month's tonnes against the room, the berths in a title, the tonnes and the ships that called, the kinds that are full, and a door to the ships on the map. */
    private VBox berthCard(FreightView.PortsPage p) {
        boolean full = !fullKinds(p).isEmpty();
        String tone = full ? Palette.WARN : Palette.PEOPLE;
        Ports.Cargo only = null;
        for (FreightView.Berth b : p.kinds()) if (b.berths() > 0) only = only == null ? b.kind() : only;
        String title = p.berths() <= 0 ? "No berth stands" : p.berths() == 1 && only != null ? "One " + berthName(only) : String.format("%,d berths", p.berths());
        Label t = Kept.label(title);
        t.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        t.setWrapText(true);
        t.setMinWidth(0);
        String room = p.berths() <= 0 ? roomLine(p) + (p.tonnes() > 0 ? String.format("; %,.0f t were handled in the month", p.tonnes()) : "")
                : String.format("%,.0f t put across %s this month, of the %,.0f t a month %s room for", p.tonnes(), p.berths() == 1 ? "it" : "them",
                        p.capacity(), p.berths() == 1 ? "it has" : "they have");
        VBox text = Kept.column(3, t, words(room, Palette.SIZE_BODY, Palette.TEXT_LABEL), words(callsWords(p), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        if (full) text.getChildren().add(Kept.scope("full", () -> words(fullLine(p), Palette.SIZE_BODY, Palette.WARN)));
        text.getChildren().add(Kept.scope("map", () -> {
            HBox line = Kept.row(Palette.GAP_LOOSE, door("The ships on the map", Palette.ACCENT, this::openMapAtPort));
            line.setAlignment(Pos.CENTER_LEFT);
            return line;
        }));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = Kept.row(14, ring(p.use(), tone, 64, 7, pct(p.use()), 15), text);
        row.setAlignment(Pos.CENTER_LEFT);
        return ServicesScreen.card(row);
    }

    /** THE MONEY AS IT FLOWS: the shippers' handling, Freight's dues to the city, what the city keeps after the upkeep; the doors to Policy's dial and Freight's books. */
    private VBox flowCard(ham.citybuildersim.sectors.Freight freight, FreightView.PortsPage p, double dues, double upkeep, double net) {
        HBox flow = Kept.row(6,
                Kept.scope("handling", () -> flowCell("the shippers pay Freight", money(p.handlingBilled()), "for handling")),
                Kept.scope("arrow 1", this::arrow),
                Kept.scope("dues", () -> flowCell("Freight pays the city", money(dues), String.format("in dues, at %.2f×", p.dial()))),
                Kept.scope("arrow 2", this::arrow),
                Kept.scope("keeps", () -> flowCell("the city keeps", signedTight(Math.abs(net), net < 0), "after " + money(upkeep) + " upkeep")));
        flow.setAlignment(Pos.CENTER);
        HBox doors = Kept.row(Palette.GAP_LOOSE,
                door("Port dues", Palette.ACCENT, () -> ui.policyScreen.open(PolicyScreen.TAXES, PolicyScreen.PORT_DUES_PAGE)),
                door("Freight's books", Palette.ACCENT, () -> ui.sectorScreen.openSectorBooks(freight, "Income")));
        doors.setAlignment(Pos.CENTER_LEFT);
        return ServicesScreen.card(flow, doors);
    }

    /** One of the three cells: what the money is, its figure, and what it is for. */
    private VBox flowCell(String label, String value, String note) {
        VBox cell = Kept.column(2, words(label, Palette.SIZE_LABEL, Palette.TEXT_LABEL), figure(value, Palette.SIZE_HEADING + 2, Palette.TEXT_HEAD),
                PanelPieces.note(note, Palette.TEXT_MUTED));
        cell.setMinWidth(0);
        cell.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(cell, Priority.ALWAYS);
        cell.setStyle("-fx-padding: 7 8 7 8;" + Palette.block(Palette.CONTROL, Palette.EDGE));
        return cell;
    }

    /** The arrow between two cells. */
    private Label arrow() {
        Label l = Kept.label("›");
        l.setStyle(Palette.strong(Palette.SIZE_HEADING + 2, Palette.TEXT_MUTED));
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** ITS BERTHS, BY THE SHIPS THEY TAKE: the four kinds the game has as tiles, the city's lit with their berths and their use, the rest "none". */
    private javafx.scene.layout.GridPane kindsCard(FreightView.PortsPage p) {
        javafx.scene.layout.GridPane grid = equalColumns(KIND_ORDER.length, narrow() ? 6 : Palette.GAP);
        for (int i = 0; i < KIND_ORDER.length; i++) {
            FreightView.Berth b = p.of(KIND_ORDER[i]);
            grid.add(Kept.scope(b.kind(), () -> kindTile(b)), i, 0);
        }
        return grid;
    }

    /** One kind of berth as a tile: its icon, its name, and "1 · 75%" or "none"; at its room it is the warning's tone and says full. */
    private VBox kindTile(FreightView.Berth b) {
        boolean lit = b.berths() > 0;
        String colour = lit ? berthTone(b) : Palette.TEXT_MUTED;
        Label name = words(b.kind().label(), Palette.SIZE_LABEL, lit ? (b.full() ? Palette.WARN : Palette.TEXT_HEAD) : Palette.TEXT_LABEL);
        Label figure = figure(lit ? String.format("%,d · %s", b.berths(), pct(b.use())) : "none", Palette.SIZE_BODY, lit ? colour : Palette.TEXT_MUTED);
        VBox tile = Kept.column(3, icon(cargoIcon(b.kind()), colour, 18), name, figure);
        if (b.full()) tile.getChildren().add(Kept.scope("full", () -> words(FULL, Palette.SIZE_LABEL, Palette.WARN)));
        else if (b.onSite() > 0) tile.getChildren().add(Kept.scope("site", () -> words(String.format("%,.0f t on site", b.onSite()), Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        tile.setMinWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setMaxHeight(Double.MAX_VALUE);
        tile.setStyle("-fx-padding: 8 8 8 8;" + Palette.block(lit ? Palette.RAISED : Palette.CONTROL, lit ? colour : Palette.EDGE));
        Kept.tip(tile, b.berths() <= 0 ? "no berth" + (b.onSite() > 0 ? String.format(" · %,.0f t more on site", b.onSite()) : "")
                : berthReading(b) + (b.onSite() > 0 ? String.format(" · %,.0f t more on site", b.onSite()) : ""), 300);
        return tile;
    }

    /** The first berth of a kind the city knows how to build (the catalogue's order), or null with none: the template a choice opens Build on. */
    private BuildingsTemplate berthTemplate(Ports.Cargo kind) {
        for (BuildingsTemplate t : BuildAdvice.templatesOf(BuildAdvice.category(BuildAdvice.ROADS), ui.game.getBuildingManager())) {
            if (t.isPort() && t.berthCargo() == kind) return t;
        }
        return null;
    }

    /** One choice of ROOM FOR MORE: another berth of a kind the city has, or the first of one it has not, with what it would do, a door to Build on its template. */
    private VBox moreBerth(Ports.Cargo kind, FreightView.Berth b) {
        BuildingsTemplate t = berthTemplate(kind);
        String name = berthName(kind);
        boolean lit = b.berths() > 0;
        String says = lit
                ? String.format("%,.0f t a month more room; ", Ports.berthMonth(t))
                        + (b.full() ? "the " + kind.label().toLowerCase() + " berths are full: ships wait" : "at " + pct(b.use()) + " " + (b.berths() == 1 ? "the first is" : "the berths are") + " not yet full")
                : String.format("%s by sea costs about %.0f%% of a lorry's haul; %,.0f t a month of room", kind.label().toLowerCase(), 100 * kind.seaFreightShare(), Ports.berthMonth(t));
        return choiceCard(cargoIcon(kind), cargoColour(kind), lit ? "Another " + name : "A " + name, says,
                PanelPieces.buildFor(() -> ui.buildScreen.openOnBuilding(BuildAdvice.ROADS, t.getName())), null, null, false);
    }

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
