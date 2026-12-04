package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The services tab: the four systems the city runs for its people - health,
 * education, utilities and safety - each opening on an Overview whose one
 * picture answers the system's question, then the pages behind it and the
 * books it keeps, under the four figures for whichever is open.
 *
 * WHY. Split out of UserInterface on 2026-09-18, the banners from SERVICES
 * to THE BOOKS exactly as they were; redrawn in 0.7.28 in Build's style
 * (the project's spec-services-0728.md). Each page was a 560 px statement
 * column of label-and-figure rows with a grey paragraph under most of them,
 * and more than half the centre stood empty. The pictures lead now - the
 * sick rate as its causes over the care the city runs, the schools as a
 * pipeline, the utilities as capacity rows, the crime as its causes - the
 * tables sit behind "details" and the paragraphs behind an (i). Services
 * shows what the city's buildings DO and why; what is on site and what to
 * order is Build's, one door away both ways. The Infrastructure tab shared
 * this file until 0.7.28 (InfrastructureScreen). The shell reads which
 * system and page are open (serviceArea, servicePage) for the rail and the
 * scroll memory.
 */
final class ServicesScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    ServicesScreen(UserInterface ui) { this.ui = ui; }

    /* =====================================================================
       SERVICES - WHAT THE CITY PROVIDES, AND HOW WELL IT COVERS.

       Three systems that had no home. Healthcare was reachable only as a build
       menu, so a player could see what a clinic COSTS and never what the
       city's clinics were COVERING. The schools were behind a tuition slider on
       the policy screen. The utilities were filed under private enterprise,
       which is not who owns them (they are the city's: AN OVERVIEW FIRST,
       below) and is useless to somebody asking whether the lights are on.

       COVERAGE IS THE FIGURE, not spending. What a city spends on clinics says
       nothing about whether anybody can see a doctor; a percentage of the
       people who need care and can get it says exactly that, and it is the
       number that moves the mortality rates.

       TWO RAILS, per Jerus. The first version was one scroll with three
       headings on it, and it showed a coverage percentage for each of nine
       things and nothing else - which is a table of contents, not a screen. The
       top strip picks the system and the second picks the part of it, and every
       part now gets the room to say what it actually does: what it is measured
       against, what it buys, what it costs, and - for the schools - which of
       the three enrolment gates is the one holding it shut.

       CONSTRUCTION IS NOT HERE. Jerus: "construction goes in the business, not
       service, in this game construction is private." It is a sector with a
       balance sheet and a borrowing rate, and it already sits on the sector
       economy screen with the mills and the mines.

       AN OVERVIEW FIRST (0.7.28). Every system opens on the one picture that
       answers its question - why are people off sick, where do the city's
       skills come from, is there enough power, water and road, where does the
       crime come from - and the old pages stay behind it as chips, so the
       scroll memory and every door into them still land. Utilities is its
       Overview and its books: power and water are rows on it, and the road
       is one card (0.7.29; a row until then) whose door is Infrastructure's
       Roads page, which owns the road. The utilities are the city's own plants, not a
       private business (their net income is the city's cash, Game's month).
       ===================================================================== */

    /** A system, and the parts of it the second strip offers. */
    record ServiceArea(String name, String[] pages) { }

    /** The page every system opens on (0.7.28), and the last chip of each, its books. */
    static final String OVERVIEW = "Overview", BOOKS = "Books";

    static ServiceArea[] serviceAreas() {
        return new ServiceArea[] {
            new ServiceArea("Health",
                    new String[] {OVERVIEW, "General care", "Childcare", "Senior care",
                                  "Death care"}),
            new ServiceArea("Education",
                    new String[] {OVERVIEW, SCHOOLS, AFTER_SCHOOL}),
            new ServiceArea("Utilities",
                    new String[] {OVERVIEW, POWER_PAGE, WATER_PAGE}),
            new ServiceArea("Safety",
                    new String[] {OVERVIEW}),
        };
    }

    /** Which system, and which part of it - remembered like the build category. */
    static final String SERVICE_AREA_HOME = "Health";
    String serviceArea = SERVICE_AREA_HOME;
    /** ...and every system opens on its Overview (0.7.28; General care until then). */
    static final String SERVICE_HOME  = OVERVIEW;
    String servicePage = SERVICE_HOME;

    ServiceArea currentArea() {
        for (ServiceArea area : serviceAreas()) {
            if (area.name().equals(serviceArea)) return area;
        }
        return serviceAreas()[0];
    }

    /** Which "details" folds are open, by name - remembered while the game runs, not saved. Not private: KeptBench flips them (KP2). */
    final java.util.Set<String> detailsOpen = new java.util.HashSet<>();

    /** The events whose system has been opened since they happened, so their "!" goes (by kind and month). */
    private final java.util.Set<String> seen = new java.util.HashSet<>();

    /* =====================================================================
       THE FRAME (0.7.28)

       The head, the strip of systems, the four figures and the strip of
       pages stay where they are; only the page under them scrolls - as
       since the first version (THE RAILS DO NOT SCROLL, below), and not
       Build's whole-page scroll, which would lose the strips again.
       ===================================================================== */

    /** How much of the stage the fixed frame takes above the page's scroller: the head, the systems, the four figures with their sparklines and changes, the pages, and their gaps. */
    static final double FRAME_CHROME = 268;

    /**
     * The services tab's kept nodes (Kept; study UP4, KP2): the page is drawn over last month's on each
     * redraw, each system's sub-page a scope of its own. Another screen, or another city (forget()), lets
     * them go.
     */
    final Kept.Pool pool = new Kept.Pool();

    /** A new city or a load: nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): none of its news has been read. */
    void leaveCity() {
        seen.clear();
    }

    void showServicesStatsMenu() {
        ServiceArea area = currentArea();
        servicePage = homeOf(serviceArea, servicePage);

        // A page name left over from another area would render nothing at all,
        // so the second strip always falls back to its own first entry.
        boolean known = false;
        for (String page : area.pages()) if (page.equals(servicePage)) known = true;
        if (!known && !hiddenPage(serviceArea, servicePage)) servicePage = area.pages()[0];

        List<CityNeeds.Need> all = CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        List<Event> events = events();
        // Opening a system is seeing its news: its "!" goes.
        for (Event e : events) if (e.area().equals(serviceArea)) seen.add(e.key());

        // Kept (study UP4, KP2): the page is drawn over last month's nodes on a redraw, a system's sub-page
        // in a scope of its own, every card and row in one inside it.
        ui.keepMenu("showServicesStatsMenu", () -> showServicesStatsMenu(), pool, () -> drawPage(all, events));

        // A page the player just picked opens at the top of itself (openPage()): the scroller is kept now,
        // so forgetting where it was (the scroll memory) no longer puts it there.
        if (atTop) {
            atTop = false;
            if (scroller != null) scroller.setVvalue(0);
        }
    }

    /** Whether the page just drawn was picked by the player and opens at its top; and the scroller drawPage() last made. */
    private boolean atTop;
    private javafx.scene.control.ScrollPane scroller;

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck. `all` is CityNeeds.measure() of the
     * month and `events` is events(), as showServicesStatsMenu() reads them; the area and sub-page drawn
     * are serviceArea and servicePage, which must be one of the area's pages.
     */
    void drawPage(List<CityNeeds.Need> all, List<Event> events) {
        ServiceArea area = currentArea();
        // UX9: the two forms each in a scope of their own, from the same view of the model (PanelPieces).
        if (narrow()) Kept.scope("panel", () -> drawPanelPage(area, all, events));
        else Kept.scope("wide", () -> drawWidePage(area, all, events));
    }

    /** Whether the page is drawn in the panel beside the map, so in its narrow form (UX9): the page methods ask this too. */
    boolean narrow() { return ui.narrowNow(); }

    /** The wide page: today's, the frame over the page's own scroller. */
    private void drawWidePage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events) {
        VBox page = widePage();
        // Kept (KP2): a system's sub-page is a scope keyed by both, so nothing of one is handed to another.
        Kept.scope(serviceArea + "/" + servicePage, () -> {
            switch (serviceArea) {
                case "Education" -> educationPage(page, all, events);
                case "Utilities" -> utilityPage(page, all, events);
                case "Safety"    -> safetyPage(page, all, events);
                default          -> healthPage(page, all, events);
            }
        });

        javafx.scene.layout.FlowPane pages = area.pages().length < 2 ? null : Kept.scope("pages", () -> {
            javafx.scene.layout.FlowPane strip = chipStrip(area.pages(), servicePage, Palette.SIZE_LABEL, name -> {
                servicePage = name;
                openPage();
            });
            strip.setAlignment(Pos.CENTER_LEFT);
            return strip;
        });

        VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::head),
                Kept.scope("systems", () -> areaStrip(all, events)));
        // A system with one page (Safety, UX20) has no strip of pages.
        if (pages != null) frame.getChildren().add(pages);
        // Every system's pages open on their own head (UX20); their books sheets keep the four figures over them.
        if (BOOKS.equals(servicePage)) frame.getChildren().add(2, Kept.scope("figures", () -> areaVitals(all)));
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        Pieces.pad(frame, Pieces.FRAME_ROOM);

        /*
         * THE RAILS DO NOT SCROLL. They were inside the scroller in the first
         * version and vanished off the top of it the moment you read anything,
         * so switching from senior care to death care meant scrolling back up
         * to find the strip you had just used. Only the page moves; the four
         * figures and both strips stay where you left them. The page is as
         * wide as the scroller shows, up to PAGE_WIDE (0.7.28).
         */
        javafx.scene.control.ScrollPane body = ui.scrolled(page, FRAME_CHROME);
        // Kept (KP2): scrolled() hands back the scroller the last draw made, so the page's width is bound to
        // it once, and again only if the scroller is another (as HistoryScreen.frameOver does).
        if (page.getProperties().get(BOUND_TO_SCROLLER) != body) {
            page.prefWidthProperty().unbind();
            page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.min(PAGE_WIDE, Math.max(320, body.getViewportBounds().getWidth())),
                    body.viewportBoundsProperty()));
            page.getProperties().put(BOUND_TO_SCROLLER, body);
        }
        scroller = body;
        ui.setPage(frame, body);
    }

    /** The key in the page's properties for the scroller its width is bound to (drawPage()). */
    private static final String BOUND_TO_SCROLLER = "services.scroller";

    /**
     * Draw a page the player just picked, at the top of itself.
     *
     * The scroll machinery keeps a position per screen, which is right for
     * everything it was built for - a monthly redraw should not move a screen
     * you scrolled on purpose - and wrong for a strip that swaps the whole
     * page underneath the same screen name. Opening death care three quarters
     * of the way down death care is not where anybody wants to arrive.
     */

    void openPage() {
        ui.innerScrollAt.remove(ui.currentScreen + ":body");
        atTop = true;
        showServicesStatsMenu();
    }

    /** One system on one of its pages, at the top of it (0.7.28): every door into Services - the left panel's OFF SICK, Build's "why ›", a card, a part of a bar. */
    void open(String area, String page) {
        serviceArea = area;
        servicePage = homeOf(area, page);
        ui.innerScrollAt.remove("showServicesStatsMenu:body");
        atTop = true;
        showServicesStatsMenu();
    }

    /**
     * The page that explains a Build ring (0.7.28), as {system, page}: Build's
     * "why ›". The road and transit rings are Infrastructure's, and land on
     * the Utilities Overview if asked here.
     */
    static String[] pageFor(BuildAdvice.Measure m) {
        switch (m.kind()) {
            case CARE:
                return new String[] {"Health", m.care() == CareType.CHILDCARE ? "Childcare"
                        : m.care() == CareType.SENIOR ? "Senior care" : "General care"};
            case DEATH: case PLOTS:
                return new String[] {"Health", "Death care"};
            case SCHOOL:
                return new String[] {"Education", m.school().isBasic() ? SCHOOLS : AFTER_SCHOOL};
            case POLICE: case CELLS:
                return new String[] {"Safety", OVERVIEW};
            case POWER: case GRID:
                return new String[] {"Utilities", POWER_PAGE};
            case WATER:
                return new String[] {"Utilities", WATER_PAGE};
            default:
                return new String[] {"Utilities", OVERVIEW};
        }
    }

    static String[] areaNames() {
        ServiceArea[] areas = serviceAreas();
        String[] names = new String[areas.length];
        for (int i = 0; i < areas.length; i++) names[i] = areas[i].name();
        return names;
    }

    static ServiceArea currentAreaFor(String name) {
        for (ServiceArea area : serviceAreas()) {
            if (area.name().equals(name)) return area;
        }
        return serviceAreas()[0];
    }

    /** The head: "Services › Health" with the people teal's swatch - the title a way back to the system's Overview - and Build's door at the right (a pill since 0.7.34; UX9: the one "Build for it", on the open system's category). */
    HBox head() {
        return pageHead("Services", Palette.PEOPLE, () -> open(serviceArea, OVERVIEW), serviceArea, null,
                PanelPieces.buildFor(() -> ui.buildScreen.openCategory(buildCategory(serviceArea))));
    }

    /** The Build category a system is built in, or Build's Overview where it has none (UX9). */
    static String buildCategory(String area) {
        return switch (area) {
            case "Education" -> BuildAdvice.EDUCATION;
            case "Utilities" -> BuildAdvice.UTILITIES;
            case "Safety"    -> BuildAdvice.SAFETY;
            case "Health"    -> BuildAdvice.HEALTHCARE;
            default          -> BuildAdvice.OVERVIEW;
        };
    }

    /** A system's icon: the Build category's it is built in, Utilities the power's. */
    static String areaIcon(String area) {
        switch (area) {
            case "Education": return Icons.EDUCATION;
            case "Utilities": return Icons.UTILITIES;
            case "Safety":    return Icons.SAFETY;
            default:          return Icons.HEALTH;
        }
    }

    /** The NEEDS YOU rows a system answers: Health's healthcare, Education's, Utilities' power and water, Safety's (UX9: the road is Infrastructure's, so a red street need does not light Utilities' dot). */
    static boolean answers(String area, CityNeeds.Go go) {
        switch (area) {
            case "Education": return go == CityNeeds.Go.EDUCATION;
            case "Utilities": return go == CityNeeds.Go.UTILITIES;
            case "Safety":    return go == CityNeeds.Go.SAFETY;
            default:          return go == CityNeeds.Go.HEALTHCARE;
        }
    }

    /** A system's verdict: the worst of the rows it answers, of equals the least met since UX4 (CityNeeds.least(), the sidebar's circle and Build's tile) - by each row's colour since 0.7.41 (Need.verdictLevel(): a served row short of 100% is amber though not listed) - and that row (null when none is near its line). */
    static CityNeeds.Need areaWorst(String area, List<CityNeeds.Need> all) {
        return CityNeeds.least(all, n -> answers(area, n.go()));
    }

    /** A system's tab words and level (UX20): its worst row's figure as the sidebar writes it, with the row's name where the figure alone would not say which (power or water). */
    record Worst(String words, int level) { }

    /** What a tab says of a system nothing asks anything of. */
    static final String NOTHING_ASKED = "nothing asked";

    /** One tab's width in the panel: the row of four, the gaps between them taken out. */
    static final double PANEL_TAB = (PanelPieces.WIDE - 3 * 6) / 4;

    /**
     * A system's worst figure and its level (UX20, mockup 4's tabs): the row areaWorst() picks, written by CityNeeds.figure() as the
     * sidebar's circle writes it ("2% · short", "none", "2 unheld") with Utilities' row named, and that row's verdict level; the
     * model's figure and level, nothing worked out here beyond picking the worst.
     */
    static Worst areaWorstFigure(String area, List<CityNeeds.Need> all) {
        CityNeeds.Need worst = areaWorst(area, all);
        if (worst == null) return new Worst(NOTHING_ASKED, 0);
        boolean named = worst.kind() == CityNeeds.Kind.POWER || worst.kind() == CityNeeds.Kind.WATER;
        return new Worst((named ? worst.label().toLowerCase() + " " : "") + CityNeeds.figure(worst, SummaryScreen.WORDS), worst.verdictLevel());
    }

    /**
     * A system's dot: the worst row's verdict, all of it. What the page added to it in UX9 - a month that left load unserved, crime
     * above Canada's, a person caught and not held - is the rows' own since UX17 (CityNeeds.Need.met()), as the sidebar's circles read.
     */
    int areaLevel(String area, List<CityNeeds.Need> all) {
        CityNeeds.Need worst = areaWorst(area, all);
        return worst == null ? 0 : worst.verdictLevel();
    }

    /**
     * The systems, as chips (0.7.28): each its icon, its name and a dot in
     * the colour of the worst NEEDS YOU row it answers, and a "!" while
     * something happened there this month that the player has not opened.
     * A click opens the system's Overview. Left, as Build's strip is.
     */
    javafx.scene.layout.FlowPane areaStrip(List<CityNeeds.Need> all, List<Event> events) {
        javafx.scene.layout.FlowPane strip = Kept.flow(6, 6);
        strip.setAlignment(Pos.CENTER_LEFT);
        List<Node> chips = new ArrayList<>();
        for (ServiceArea a : serviceAreas()) chips.add(areaChip(a, all, events));
        strip.getChildren().setAll(chips);
        return strip;
    }

    /** One system's chip: icon, name, dot (UX9: the panel's row of four draws the same). */
    HBox areaChip(ServiceArea a, List<CityNeeds.Need> all, List<Event> events) {
        // Kept (KP2): a system's chip is a scope keyed by its name, so the "!" that comes and goes on one
        // does not move another's labels.
        return Kept.scope(a.name(), () -> {
                boolean on = a.name().equals(serviceArea);
                CityNeeds.Need worst = areaWorst(a.name(), all);
                int level = areaLevel(a.name(), all);
                boolean news = false;
                for (Event e : events) if (e.area().equals(a.name()) && !seen.contains(e.key())) news = true;

                Label name = Kept.label(a.name());
                name.setStyle(Palette.words(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_BODY));
                name.setMinWidth(Region.USE_PREF_SIZE);
                Worst worstFigure = areaWorstFigure(a.name(), all);
                Label figureLine = Kept.label(worstFigure.words());
                figureLine.setStyle(Palette.figure(Palette.SIZE_CAPTION, worstFigure.level() > 0 ? BuildScreen.verdict(worstFigure.level()) : Palette.TEXT_LABEL));
                figureLine.setMinWidth(0);
                Region dot = Kept.region();
                dot.setMinSize(7, 7);
                Pieces.prefSize(dot, 7, 7);
                dot.setMaxSize(7, 7);
                dot.setStyle("-fx-background-color: " + BuildScreen.verdict(level) + "; -fx-background-radius: 4;");
                HBox top = Kept.row(6, icon(areaIcon(a.name()), on ? Palette.PEOPLE : Palette.TEXT_LABEL, 14), name, dot);
                top.setAlignment(Pos.CENTER_LEFT);
                if (news) top.getChildren().add(Kept.scope("news", () -> chip("!", Palette.WARN)));
                // The tab carries its worst figure under its name (UX20): a month changes the words, not the nodes.
                HBox inside = Kept.row(0, Kept.column(2, top, figureLine));
                if (narrow()) {
                    inside.setMinWidth(0);
                    inside.setPrefWidth(PANEL_TAB);
                    inside.setMaxWidth(PANEL_TAB);
                }
                inside.setStyle("-fx-padding: 5 12 5 10; -fx-cursor: hand;"
                        + " -fx-background-color: " + (on ? Palette.RAISED : Palette.CONTROL) + ";"
                        + " -fx-background-radius: " + Palette.RADIUS_TIGHT + ";"
                        + " -fx-border-color: " + (on ? Palette.ACCENT : "transparent") + "; -fx-border-width: 0 0 2 0;");
                Kept.tip(inside, a.name() + (worst != null && worst.verdictLevel() > 0 ? ": " + worst.label().toLowerCase() + " · " + worst.reading()
                        : ": nothing near its line")
                        + (news ? "\nSomething happened here this month." : ""), 300);
                Kept.give(inside.onMouseClickedProperty(), e -> open(a.name(), OVERVIEW));
                return inside;
        });
    }

    /* =====================================================================
       THE PANEL'S FRAME (UX9, 2026-12-01)

       Beside the map the page is a head that stays (the four systems as
       chips on one line, the page's tabs) over a body that scrolls: the
       events, the page's figures in one row, then the page. The path line
       over it has the title, so there is none here.
       ===================================================================== */

    /** The page drawn in the panel (UX9): PanelPieces' head over its body, the system's page in its column. */
    private void drawPanelPage(ServiceArea area, List<CityNeeds.Need> all, List<Event> events) {
        VBox column = PanelPieces.column();
        Kept.scope(serviceArea + "/" + servicePage, () -> {
            // Another system's page is still its wide content, after its four figures, until it has a panel form.
            switch (serviceArea) {
                case "Education" -> educationPanel(column, all, events);
                case "Utilities" -> utilityPanel(column, all, events);
                case "Safety"    -> safetyPanel(column, all, events);
                default          -> healthPanel(column, all, events);
            }
        });
        javafx.scene.layout.HBox systems = Kept.scope("systems", () -> areaRow(all, events));
        javafx.scene.layout.FlowPane tabs = area.pages().length < 2 ? null : Kept.scope("pages", () -> PanelPieces.tabs(area.pages(), servicePage, name -> {
            servicePage = name;
            openPage();
        }));
        javafx.scene.control.ScrollPane body = PanelPieces.body(ui, column);
        scroller = body;
        ui.setPage(PanelPieces.page(tabs == null ? PanelPieces.head(systems) : PanelPieces.head(systems, tabs), body));
    }

    /** The four systems as chips on one line, each its icon, its name and its dot (UX9): areaStrip()'s, in the panel's width. */
    HBox areaRow(List<CityNeeds.Need> all, List<Event> events) {
        HBox row = Kept.row(6);
        row.setAlignment(Pos.CENTER_LEFT);
        List<Node> chips = new ArrayList<>();
        for (ServiceArea a : serviceAreas()) chips.add(areaChip(a, all, events));
        row.getChildren().setAll(chips);
        return row;
    }

    /** The system's four figures as the panel's one row: each Kpi's label, figure, note and change on last month, a door with its words for a tip (UX9). */
    javafx.scene.layout.GridPane panelFigures(List<CityNeeds.Need> all) {
        List<PanelPieces.Figure> figures = new ArrayList<>();
        for (Kpi k : kpis(serviceArea, all)) {
            figures.add(PanelPieces.Figure.of(k.label(), k.value(), k.tone() == null ? Palette.TEXT_HEAD : k.tone(), k.note())
                    .moved(change(k.series(), k.change())).to(k.go() == null ? null : k.where(), k.go()));
        }
        return PanelPieces.figures(figures);
    }

    /* =====================================================================
       THE FOUR FIGURES FOR WHICHEVER SYSTEM IS OPEN.

       They stay put while the second strip moves underneath them, so drilling
       into senior care never costs you sight of the sick rate that senior care
       is one of the answers to. Each is a door (0.7.28): the bills to their
       books, the least served care (THINNEST COVER until 0.7.41) to Build
       on that ring, the roads to
       Infrastructure, the rest to the page that explains them. Where the
       history keeps the figure, a sparkline of ten years and its change on
       last month.
       ===================================================================== */

    /**
     * One of the four: its label, figure, note and colour (a verdict only
     * where a NEEDS YOU row judges it), its door - where, and what it opens -
     * the history series its sparkline draws (null: none kept) and how its
     * change on last month is written.
     */
    record Kpi(String label, String value, String note, String tone, String where, Runnable go,
               String series, java.util.function.DoubleFunction<String> change) { }

    HBox areaVitals(List<CityNeeds.Need> all) {
        List<Kpi> kpis = kpis(serviceArea, all);
        VBox[] cells = new VBox[kpis.size()];
        // Kept (KP2): each of the four is a scope keyed by its label (the third of Health's is the unburied or the ground).
        for (int i = 0; i < cells.length; i++) {
            Kpi k = kpis.get(i);
            cells[i] = Kept.scope(k.label(), () -> kpiCell(k));
        }
        return vitalsBar(cells);
    }

    List<Kpi> kpis(String area, List<CityNeeds.Need> all) {
        return switch (area) {
            case "Education" -> educationKpis(all);
            case "Utilities" -> utilityKpis(all);
            case "Safety"    -> safetyKpis(all);
            default          -> healthKpis(all);
        };
    }

    /** A limit cell with its sparkline at the right of its figure and its change under the note. */
    VBox kpiCell(Kpi k) {
        VBox cell = limitCell(k.label(), k.value(), k.note(), k.tone(), k.where(), k.go());
        if (k.series() == null) return cell;
        HistorySave history = ui.game.getHistorySave();
        Node figure = cell.getChildren().get(1);
        cell.getChildren().remove(1);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(6, figure, gap, sparkline(history.aligned(k.series()), history.getMonth(), Palette.PEOPLE, 64, 16));
        top.setAlignment(Pos.CENTER_LEFT);
        cell.getChildren().add(1, top);
        String d = change(k.series(), k.change());
        if (d != null) {
            cell.getChildren().add(Kept.scope("change", () -> {
                Label change = Kept.label(d);
                change.setWrapText(true);
                change.setMaxWidth(LIMIT_CELL - 28);
                change.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                return change;
            }));
        }
        return cell;
    }

    /** The last two months a series recorded, oldest first; NaN where it has fewer. */
    double[] lastTwo(String series) {
        double[] s = ui.game.getHistorySave().aligned(series);
        double last = Double.NaN, before = Double.NaN;
        for (int i = s.length - 1; i >= 0; i--) {
            if (!Double.isFinite(s[i])) continue;
            if (Double.isNaN(last)) last = s[i];
            else { before = s[i]; break; }
        }
        return new double[] {before, last};
    }

    /** A figure's change on last month, from its history: "▲ 0.1 pts on last month", "no change on last month"; null with under two months kept. */
    String change(String series, java.util.function.DoubleFunction<String> written) {
        if (series == null || written == null) return null;
        double[] two = lastTwo(series);
        if (!Double.isFinite(two[0]) || !Double.isFinite(two[1])) return null;
        double d = two[1] - two[0];
        String shown = written.apply(Math.abs(d));
        if (shown.equals(written.apply(0))) return "no change on last month";
        return (d > 0 ? "▲ " : "▼ ") + shown + " on last month";
    }

    /** A share of the workforce or a rate, in points: "13.8 pts", "0.03 pts" under a tenth. */
    static String points(double rate) {
        double p = Math.abs(rate) * 100;
        return (p > 0 && p < .1 ? String.format("%.2f", p) : String.format("%.1f", p)) + " pts";
    }

    /** A share, as Build's rings write it. */
    static String pct(double share) { return BuildScreen.pct(share); }

    /** The one verdict on a kind's row (Need.verdictLevel()): 0 with no row of it. */
    static int verdictOf(List<CityNeeds.Need> all, CityNeeds.Kind kind) {
        CityNeeds.Need n = need(all, kind, null, null);
        return n == null ? 0 : n.verdictLevel();
    }

    /** A row's verdict colour - the one verdict on what it serves (Need.verdictLevel(), UX17), its struck level where it has no share - or the plain figure's where no row judges it. */
    static String tone(CityNeeds.Need n) { return n == null ? Palette.TEXT_HEAD : BuildScreen.verdict(n.verdictLevel()); }

    /** The NEEDS YOU row of a kind - for CARE, of a care type; for HIGHER_SCHOOL, of a school - or null. */
    static CityNeeds.Need need(List<CityNeeds.Need> all, CityNeeds.Kind kind, CareType care, EducationType school) {
        for (CityNeeds.Need n : all) {
            if (n.kind() != kind) continue;
            if (care != null && n.care() != care) continue;
            if (school != null && n.school() != school) continue;
            return n;
        }
        return null;
    }

    /* =====================================================================
       EVENTS (0.7.28)

       What happened this month, said once: a line at the top of its
       system's Overview for the month it happens, and a "!" on its chip
       until the system is opened. Read off the history and the state a save
       already keeps, so a loaded city says the same: an outbreak begins, a
       brownout begins, the last plot is taken, the first of the dead lie
       unburied, the basic ladder passes its line. (A profession's first
       licence needs each profession's licences kept month by month, which
       the history does not; it waits for that.)
       ===================================================================== */

    /** One event: its system, a key unique to it and its month, the line, its (i) (null: none) and its colour - a verdict, the event is news. */
    record Event(String area, String key, String words, String whole, String tone) { }

    List<Event> events() {
        List<Event> out = new ArrayList<>();
        int month = ui.game.getMonth();
        Health health = ui.game.getHealth();
        Healthcare service = ui.game.getHealthcare();

        if (health.isOutbreak() && health.getOutbreakStarted() == month) {
            out.add(new Event("Health", "outbreak:" + month, String.format(
                    "An outbreak began this month: +%s on the sick rate. It fades on its own in a few months.",
                    points(health.getOutbreakSeverity())), outbreakWhole(), Palette.BAD));
        }
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        if (plots > 0 && Healthcare.plotsRemaining(plots, service.getPlotsUsed()) < .5 && service.getBurials() > 0) {
            out.add(new Event("Health", "ground:" + month,
                    "The last burial plot was taken this month: from now the dead go to the crematoria, or wait.",
                    PLOTS_INFO, Palette.BAD));
        }
        double[] unburied = lastTwo("unburied");
        if (service.getUnburied() >= .5 && Double.isFinite(unburied[0]) && unburied[0] < .5) {
            out.add(new Event("Health", "unburied:" + month, String.format(
                    "The dead have nowhere to go: %s lie unburied this month, where last month none did.",
                    people(service.getUnburied())), null, Palette.BAD));
        }
        double[] power = lastTwo("energyRatio");
        if (power[1] < 1 && power[0] >= 1) {
            out.add(new Event("Utilities", "brownout:" + month, String.format(
                    "A brownout began this month: the grid serves %s of what the city asks.", pct(power[1])),
                    BROWNOUT_INFO, Palette.BAD));
        }
        double[] ladder = lastTwo("schoolCoverage");
        if (ladder[1] > CityNeeds.SCHOOLS_YELLOW && ladder[0] <= CityNeeds.SCHOOLS_YELLOW) {
            out.add(new Event("Education", "ladder:" + month, String.format(
                    "The basic ladder passed %s this month: every stage has a seat for nearly every child.",
                    pct(CityNeeds.SCHOOLS_YELLOW)), null, Palette.GOOD));
        }
        return out;
    }

    /** An event, or a state worth a line: a tinted line with its icon, its words wrapping, and its (i). */
    HBox eventLine(String words, String whole, String tone) {
        Label says = Kept.label(words);
        says.setWrapText(true);
        says.setStyle(Palette.words(Palette.SIZE_BODY, tone.equals(Palette.BAD) ? Palette.BAD_TEXT : Palette.TEXT_HEAD));
        HBox.setHgrow(says, Priority.ALWAYS);
        says.setMaxWidth(Double.MAX_VALUE);
        HBox line = Kept.row(Palette.GAP, icon(tone.equals(Palette.GOOD) ? Icons.TICK : Icons.ALERT, tone, 15), says);
        if (whole != null) line.getChildren().add(Kept.scope("whole", () -> infoButton(whole, false)));
        line.setAlignment(Pos.CENTER_LEFT);
        line.setMinHeight(28);
        line.setStyle("-fx-padding: 4 10 4 10; -fx-background-color: " + tint(tone, .10) + ";"
                + " -fx-background-radius: 6; -fx-border-color: " + tint(tone, .45) + "; -fx-border-radius: 6;");
        return line;
    }

    /** This system's events as lines. */
    void eventLines(VBox page, String area, List<Event> events) {
        for (Event e : events) if (e.area().equals(area)) page.getChildren().add(eventScope(e));
    }

    /**
     * One event's line, in a scope keyed by its kind (its key less the month it began in, "outbreak:412"
     * being "outbreak"), so a line that comes and goes does not move the others' nodes.
     */
    HBox eventScope(Event e) {
        int colon = e.key().indexOf(':');
        return Kept.scope("event " + (colon < 0 ? e.key() : e.key().substring(0, colon)),
                () -> eventLine(e.words(), e.whole(), e.tone()));
    }

    /* ----------------------------- the screen's own pieces ----------------------------- */

    /** Words that wrap, at a size, in a colour. */
    static Label words(String text, double size, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(true);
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

    /** A card on the Build ground: raised, rounded, a hairline edge. */
    static VBox card(Node... children) {
        return card(null, null, children);
    }

    /** A plain card or a door, styled once, with its whole look chosen before it is written. */
    static VBox card(Runnable go, String where, Node... children) {
        VBox c = Kept.column(8);
        for (Node n : children) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 12 14 12 14; -fx-background-color: " + Palette.RAISED + ";"
                + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: " + Palette.EDGE + ";";
        if (go == null) {
            c.setStyle(rest);
            return c;
        }
        rest += " -fx-cursor: hand;";
        final String resting = rest;
        String over = rest.replace("-fx-border-color: " + Palette.EDGE, "-fx-border-color: " + Palette.ACCENT);
        // Kept (KP2, rule 6): a card under a still pointer stays hovered across a draw and no mouse-entered comes.
        c.setStyle(c.isHover() ? over : rest);
        Kept.give(c.onMouseEnteredProperty(), e -> c.setStyle(over));
        Kept.give(c.onMouseExitedProperty(), e -> c.setStyle(resting));
        Kept.give(c.onMouseClickedProperty(), e -> go.run());
        if (where != null) Kept.tip(c, where, 300);
        return c;
    }

    /** A card's head: its icon in a teal square, its name, and its (i) at the right. */
    static HBox cardHead(String svg, String name, String info, Node right) {
        Label n = Kept.label(name);
        n.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        n.setWrapText(true);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(8, iconSquare(svg, Palette.PEOPLE, 28, 15), n, gap);
        if (right != null) head.getChildren().add(right);
        if (info != null) head.getChildren().add(Kept.scope("info", () -> infoButton(info, false)));
        head.setAlignment(Pos.CENTER_LEFT);
        return head;
    }

    /**
     * A fold: "details ▸ caption", and what is inside when it is open -
     * remembered by name while the game runs (the land office's and the
     * People page's way). The old statements live in these, verbatim but for
     * the fixes, so nothing the screen said before 0.7.28 is gone.
     *
     * Kept (KP2): the fold is a scope keyed by its name, and what is inside is made by `inside` only while it
     * is open, in a scope of its own, so a closed fold keeps and updates no table it does not show; opening
     * one redraws, as it did.
     */
    VBox details(String name, String caption, java.util.function.Supplier<Node[]> inside) {
        return Kept.scope("fold " + name, () -> {
            boolean open = detailsOpen.contains(name);
            Label toggle = Kept.label((open ? "details ▾  " : "details ▸  ") + caption);
            toggle.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
            toggle.setWrapText(true);
            VBox box = Kept.column(4, toggle);
            if (open) {
                for (Node n : Kept.scope("open", inside)) if (n != null) box.getChildren().add(n);
            }
            Kept.give(toggle.onMouseClickedProperty(), e -> {
                if (!detailsOpen.remove(name)) detailsOpen.add(name);
                ui.redraw();
            });
            box.setStyle("-fx-padding: 4 0 0 0;");
            return box;
        });
    }

    /** A statement column, for a fold: the old rows at their old width. */
    static VBox column(Node... rows) {
        VBox c = Kept.column(0);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        c.setMaxWidth(STATEMENT);
        return c;
    }

    /** "fee $10 a visit · Set the fee ›": a price, and the door to the dial on the Policy tab. */
    HBox priceLine(String text, String whole, String door, String policyPage) {
        // UX9: in the panel the line wraps in the room the door leaves it.
        HBox line = Kept.row(Palette.GAP, infoLine(text, whole, false, Palette.SIZE_BODY, Palette.TEXT_LABEL,
                narrow() ? PanelPieces.WIDE - PRICE_DOOR : 700),
                Pieces.door(door, Palette.MONEY, () -> {
                    ui.policyScreen.policyArea = "Promises";
                    ui.policyScreen.policyPage = policyPage;
                    ui.policyScreen.dropProposal();
                    ui.policyScreen.showPolicyMenu();
                }));
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /**
     * Two stacked bars on one money scale, each with its total at the
     * right, a key under them, and the bottom line beside them (0.7.28): the
     * books' cost against what came back, a utility's sales against its
     * wages. Money in the model's thousands.
     */
    VBox moneyBars(String topName, List<Slice> top, String bottomName, List<Slice> bottom, Node right) {
        double a = 0, b = 0;
        for (Slice s : top) a += Math.max(0, s.amount());
        for (Slice s : bottom) b += Math.max(0, s.amount());
        double scale = Math.max(a, b);
        // UX9: in the panel the names are narrower, and the bottom line stands under the bars rather than beside them.
        double nameWidth = narrow() ? MONEY_NAME_NARROW : MONEY_NAME;
        VBox bars = Kept.column(6, moneyRow(topName, top, a, scale, nameWidth), moneyRow(bottomName, bottom, b, scale, nameWidth));
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        // Kept (KP2): each swatch a scope keyed by its part's name, as the parts come and go with the books.
        for (Slice s : top) key.getChildren().add(Kept.scope("key " + s.name(), () -> keySwatch(s.colour(), s.name())));
        for (Slice s : bottom) key.getChildren().add(Kept.scope("key " + s.name(), () -> keySwatch(s.colour(), s.name())));
        bars.getChildren().add(key);
        HBox.setHgrow(bars, Priority.ALWAYS);
        bars.setMaxWidth(Double.MAX_VALUE);
        if (narrow()) {
            VBox stack = Kept.column(10, bars);
            if (right != null) stack.getChildren().add(right);
            return card(stack);
        }
        HBox row = Kept.row(24, bars);
        if (right != null) row.getChildren().add(right);
        row.setAlignment(Pos.CENTER_LEFT);
        return card(row);
    }

    /** The width of a money row's name, wide and in the panel. */
    private static final double MONEY_NAME = 130, MONEY_NAME_NARROW = 78;

    /** One of moneyBars()'s rows: its name, the bar of its parts, its total. */
    static HBox moneyRow(String name, List<Slice> parts, double total, double scale) {
        return moneyRow(name, parts, total, scale, MONEY_NAME);
    }

    /** ...with its name `nameWidth` wide. */
    static HBox moneyRow(String name, List<Slice> parts, double total, double scale, double nameWidth) {
        Label n = words(name, Palette.SIZE_LABEL, Palette.TEXT_LABEL);
        n.setMinWidth(nameWidth);
        n.setPrefWidth(nameWidth);
        n.setMaxWidth(nameWidth);
        List<Segment> segs = new ArrayList<>();
        for (Slice s : parts) {
            segs.add(new Segment(Math.max(0, s.amount()), s.colour(), false, null, null,
                    s.name() + "\n" + money(s.amount()), null));
        }
        SegmentBar bar = segmentBar(segs, scale > 0 ? scale : 1, List.of(), 0, 16);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label t = figure(money(total), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        HBox row = Kept.row(Palette.GAP, n, bar, t);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The bottom line beside a books card: a figure, its name and a line under. */
    static VBox bottomLine(String value, String name, String line, String tone) {
        VBox box = Kept.column(1, figure(value, 20, tone), words(name, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        if (line != null) box.getChildren().add(Kept.scope("line", () -> words(line, Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
        box.setMinWidth(180);
        box.setMaxWidth(220);
        return box;
    }

    /** "Build for it ›": Build's category opened on this ring, in the building pink - a pill since 0.7.34 (Pieces.doorPill()). */
    HBox buildFor(BuildAdvice.Measure m) {
        return PanelPieces.buildFor(() -> ui.buildScreen.openOn(m));
    }

    /** A double[] in one figure - the education arrays are per-type. */
    static double sum(double[] values) {
        if (values == null) return 0;
        double total = 0;
        for (double v : values) total += v;
        return total;
    }

    /* =====================================================================
       HEALTH

       The Overview's question: why are people off sick, and who goes
       without care? The sick rate as one bar of its causes - the floor no
       care takes away, what the missing doctors add, then hunger, no home,
       the unburied, an outbreak and violence - each a door to where it is
       fixed; then the four kinds of care the city runs as cards, each its
       ring (the coverage the month applied), the one thing it buys, and its
       places against the people it serves. Behind them, a page each: the
       long sick, what childcare and senior care buy, the ground.
       ===================================================================== */

    /** The four figures: the sick rate, the thinnest care, the ground (or the unburied), the bill. */
    List<Kpi> healthKpis(List<CityNeeds.Need> all) {
        Health health = ui.game.getHealth();
        Healthcare service = ui.game.getHealthcare();
        double sick = health.getSickRate();
        List<Kpi> out = new ArrayList<>();

        out.add(new Kpi("OFF SICK", String.format("%.1f%%", sick * 100),
                people(ui.game.getPopulationManager().getWorkforce() * sick) + " of the workforce",
                BuildScreen.verdict(CityNeeds.level(sick, CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED, true)),
                "Where the sick rate comes from", () -> open("Health", OVERVIEW),
                "sickRate", ServicesScreen::points));

        /* WHICH ONE IS THINNEST, and named. The old screen printed three
         * coverages and left the comparison to the player; the useful output of
         * three coverages is the smallest of them, because that is the one that
         * names a building. */
        CareType worst = thinnest(all);
        // SERVED (0.7.41), in the one verdict - "everything covered" read at 99.5% until then. UX4: NEEDS YOU's
        // own row, as Build's ring and the sidebar read it; it was the coverage the month applied, held to 100%.
        CityNeeds.Served least = careMet(worst, all);
        out.add(new Kpi("LEAST SERVED", least.figure(),
                // Nothing to build next when every kind is served (0.7.20); it read
                // "100% general care - build that next".
                least.enough() ? "every kind served, enough"
                        : worst.getLabel().toLowerCase() + " " + BuildScreen.servedWords(least) + " — build that next",
                BuildScreen.servedTone(least),
                "Build › Healthcare, on " + worst.getLabel().toLowerCase(),
                () -> ui.buildScreen.openOn(BuildAdvice.Measure.care(worst)), null, null));

        if (service.getUnburied() > 0) {
            out.add(new Kpi("UNBURIED", people(service.getUnburied()), "nowhere to put them",
                    tone(need(all, CityNeeds.Kind.DEAD, null, null)), "Death care",
                    () -> open("Health", "Death care"), "unburied", Money::people));
        } else {
            CityNeeds.Need plots = need(all, CityNeeds.Kind.PLOTS, null, null);
            // UX9: a full ground is never a calm figure, whether or not NEEDS YOU lists a plots row (it lists none while nobody is buried).
            out.add(new Kpi("GROUND LEFT", groundWords(), groundNote(),
                    groundFull() ? groundFullTone() : tone(plots), "Death care", () -> open("Health", "Death care"), null, null));
        }

        out.add(new Kpi(service.getNetCost() > 0 ? "NET COST" : "NET SURPLUS", tightMoney(toDollars(-service.getNetCost())) + "/mo",
                tightMoney(toDollars(service.getFees())) + " back in fees", Palette.TEXT_HEAD,
                "Health's overview, the bill", () -> open("Health", OVERVIEW), "healthBill", Money::money));
        return out;
    }

    /** The living care least served (UX4: the least met of NEEDS YOU's three rows, CityNeeds.least(); the least coverage the month applied until then): general care first of equals. */
    static CareType thinnest(List<CityNeeds.Need> all) {
        CityNeeds.Need least = CityNeeds.least(all, n -> n.kind() == CityNeeds.Kind.CARE);
        return least == null ? CareType.GENERAL : least.care();
    }

    /** A care's verdict as every ring shows it (UX4): its NEEDS YOU row's, as Build's ring. */
    CityNeeds.Served careMet(CareType care, List<CityNeeds.Need> all) {
        return BuildAdvice.shown(ui.game, BuildAdvice.Measure.care(care), all);
    }

    /**
     * The ground in a few words. It read "plenty" on the strip and "not for
     * centuries" on the page whenever nobody was buried - including a city
     * whose every plot was taken, the crematorium burning the rest
     * (monthsOfPlotsLeft() is the largest double with no burials) - so: no
     * ground, full, not in use, a century and more, or the months.
     */
    String groundWords() {
        Healthcare service = ui.game.getHealthcare();
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double left = Healthcare.plotsRemaining(plots, service.getPlotsUsed());
        double months = service.monthsOfPlotsLeft(plots);
        if (plots <= 0) return "no ground";
        if (left < .5) return "full";
        if (!(service.getBurials() > 0) || months > 1e9) return "not in use";
        if (months >= 1200) return "100+ years";
        return String.format("%,.0f mo", months);
    }

    /** ...and the line under it. */
    String groundNote() {
        String g = groundWords();
        switch (g) {
            case "no ground":  return "no burial ground built";
            case "full":       return GROUND_FULL_WORDS;
            case "not in use": return "nobody is being buried";
            default:           return "before the plots run out";
        }
    }

    /** Health's pages on the wide page (UX20): the panel's drawing, in the wide column (healthPanel). */
    void healthPage(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        healthPanel(page, all, events);
    }

    /* ------------------------------ the Overview ------------------------------ */

    /** The sick rate's (i): what the bar is, its floor and its cap, and why it is a cost of output and not of wages. */
    static final String SICK_INFO = String.format(
            "The bar is today's sick rate split into what makes it, in points of the workforce. "
            + "With nobody covered by general care the rate is %.0f%%; with everybody covered it settles "
            + "near %.0f%%, the floor no care takes away. Hunger, no home, the unburied, an outbreak and "
            + "violent crime add their own points on top.%n%n"
            + "They stay on the payroll and still get paid — what the city loses is their output, not "
            + "their wages. Capped at %.0f%%.",
            Health.UNTREATED_RATE * 100, Health.WELL_SERVED_RATE * 100, Health.MAX_SICK_RATE * 100);

    /**
     * The sick rate's parts, in points, in the order the bar draws them -
     * the floor, what the missing doctors add, hunger, no home, the
     * unburied, an outbreak, violence, the 1918 influenza in its months
     * (R0b) - and anything left over, hatched:
     * Health's own figures, the floor its constant (the doctors' part is
     * the rate from coverage less it). A part with a door opens where it is
     * fixed. AND WHATEVER IS LEFT OVER, said out loud: Health adds its parts
     * and caps the sum, so a breakdown that does not reconcile is a
     * breakdown that is lying (the trimmed part is sickTrimmed()).
     */
    List<Part> sickParts() {
        Health h = ui.game.getHealth();
        double floor = Math.min(Health.WELL_SERVED_RATE, h.getBaselineRate());
        List<Part> parts = new ArrayList<>();
        parts.add(Part.of("the floor", floor, Palette.RAMP_REST)
                .tip("the floor\n" + points(floor) + "\nWhat the rate settles near with everybody covered: no care takes it away."));
        parts.add(Part.of("no doctor", h.getBaselineRate() - floor, Palette.MONEY)
                .go(() -> open("Health", "General care")));
        parts.add(Part.of("hunger", h.getHungerRate(), Palette.PEOPLE)
                .go(() -> ui.peopleScreen.showHouseholdMenu()));
        parts.add(Part.of("no home", h.getUnhousedRate(), Palette.ORE)
                .go(() -> ui.buildScreen.openCategory(BuildAdvice.HOMES)));
        parts.add(Part.of("the unburied", h.getUnburiedRate(), Palette.BUILDING)
                .go(() -> open("Health", "Death care")));
        parts.add(Part.of("outbreak", h.getOutbreakSeverity(), Palette.BUSINESS)
                .tip("outbreak\n" + (h.isOutbreak() ? points(h.getOutbreakSeverity())
                        + "\nIt fades on its own over a few months." : "none")));
        parts.add(Part.of("violence", h.getInjuryRate(), Palette.PEOPLE_DARK)
                .go(() -> open("Safety", OVERVIEW)));
        // ...and the 1918 influenza's sick (R0b), in its months only: a part at nothing would be keyed "none" in every other year.
        if (h.getInfluenzaRate() > 0) {
            parts.add(Part.of("the 1918 influenza", h.getInfluenzaRate(), Palette.BUSINESS_DARK)
                    .tip("the 1918 influenza\n" + points(h.getInfluenzaRate())
                            + "\nA quarter of the people were ill over its three waves, October 1918 to March 1920."));
        }
        double gap = h.getSickRate() - named(h);
        if (gap > .0005) parts.add(Part.of("not accounted for", gap, Palette.RAMP_REST).leftOver());
        return parts;
    }

    /** Health's named parts, added: what the old breakdown summed. */
    static double named(Health h) {
        return h.getBaselineRate() + h.getOutbreakSeverity() + h.getUnburiedRate() + h.getHungerRate()
                + h.getUnhousedRate() + h.getInjuryRate() + h.getInfluenzaRate();
    }

    /** What the cap took off the parts, as a positive rate; 0 when it took nothing. */
    double sickTrimmed() {
        Health h = ui.game.getHealth();
        double gap = h.getSickRate() - named(h);
        return gap < -.0005 ? -gap : 0;
    }

    /** The old breakdown, every line as it was: the fold under the bar. */
    VBox sickStatement() {
        Health health = ui.game.getHealth();
        VBox col = column();
        col.getChildren().add(statementLine("Baseline, from coverage",
                String.format("%.1f pts", health.getBaselineRate() * 100)));
        col.getChildren().add(statementLine("Outbreak",
                health.isOutbreak() ? String.format("%.1f pts", health.getOutbreakSeverity() * 100) : "none",
                health.isOutbreak() ? Palette.BAD : Palette.TEXT_SPENT));
        col.getChildren().add(statementLine("The unburied",
                health.getUnburiedRate() > 0 ? String.format("%.1f pts", health.getUnburiedRate() * 100) : "none",
                health.getUnburiedRate() > 0 ? Palette.BAD : Palette.TEXT_SPENT));
        col.getChildren().add(statementLine("Hunger",
                health.getHungerRate() > 0 ? String.format("%.1f pts", health.getHungerRate() * 100) : "none",
                health.getHungerRate() > 0 ? Palette.BAD : Palette.TEXT_SPENT));
        col.getChildren().add(statementLine("No home",
                health.getUnhousedRate() > 0 ? String.format("%.1f pts", health.getUnhousedRate() * 100) : "none",
                health.getUnhousedRate() > 0 ? Palette.BAD : Palette.TEXT_SPENT));
        // ...and the injured, since the police (2026-09-11).
        col.getChildren().add(statementLine("Hurt by violent crime",
                health.getInjuryRate() > 0 ? String.format("%.2f pts", health.getInjuryRate() * 100) : "none",
                health.getInjuryRate() > .0005 ? Palette.WARN : Palette.TEXT_SPENT));
        // ...and the 1918 influenza's, in its months only (R0b).
        if (health.getInfluenzaRate() > 0) {
            col.getChildren().add(statementLine("The 1918 influenza",
                    String.format("%.1f pts", health.getInfluenzaRate() * 100), Palette.BAD));
        }
        double gap = health.getSickRate() - named(health);
        if (Math.abs(gap) > .0005) {
            col.getChildren().add(Kept.scope("gap", () -> statementLine(gap > 0 ? "Not accounted for" : "Trimmed by the cap",
                    String.format("%+.1f pts", gap * 100), Palette.WARN)));
        }
        double sick = health.getSickRate();
        col.getChildren().add(statementTotal("Off sick", String.format("%.1f%%", sick * 100),
                BuildScreen.verdict(CityNeeds.level(sick, CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED, true))));
        return col;
    }

    /* ----- what people die of (R0b) ----- */

    /**
     * What people die of's (i): the seven causes of 1900, that each follows
     * Canada's own history, that a city short of water, food or care dies of
     * them sooner, and that the children's share sits inside childcare's deaths.
     */
    static final String CAUSES_OF_DEATH_INFO = "What people died of in 1900, and how many still do. Each cause "
            + "follows Canada's own history: typhoid fell when the water was chlorinated, TB when there was food "
            + "and care and then streptomycin, mothers' deaths with sulfa and penicillin. A city short of water, "
            + "food or general care dies of them sooner than history did. Babies' and children's deaths are "
            + "counted inside childcare's: the causes name the part of them that history took away.";

    /** What takes a cause away, in a few words: the catalogue's finds and the care that blunts it. */
    static String lowers(CausesOfDeath.Cause cause) {
        return switch (cause) {
            case TYPHOID    -> "clean water: chlorination from 1910";
            case DIARRHOEA  -> "clean water and milk";
            case OUTBREAK   -> "general care blunts them; the toxoid from 1925";
            case TB         -> "food, care; streptomycin from 1948";
            case PNEUMONIA  -> "general care; sulfa from 1937";
            case CHILDBIRTH -> "a doctor at the birth; sulfa, penicillin";
            case INFLUENZA  -> "nothing then: it passed";
            case HEART      -> "less smoking; coronary care from 1962";
            case STROKE     -> "blood-pressure drugs from the 1960s";
            case CANCER     -> "less smoking; the Pap test from 1948";
            case DIABETES   -> "insulin from 1922";
            case KIDNEY     -> "blood-pressure care; dialysis";
        };
    }

    /** The section: its heading, and the table of the causes in a card (the seven of 1900, today's five since MED2). */
    void causesOfDeathSection(VBox page) {
        // Kept (KP2): the heading and the card each a scope; the table's rows are the era's causes, so in one.
        page.getChildren().add(Kept.scope("causes head",
                () -> sectionHead("WHAT PEOPLE DIE OF", CAUSES_OF_DEATH_INFO, hint("the last twelve months"))));
        page.getChildren().add(Kept.scope("causes", () -> card(causesOfDeathTable(), causesOfDeathNotes())));
    }

    /**
     * One row a cause: its name over what lowers it, the dead of it in the
     * last twelve months, that as a rate a year (per 100,000 people; mothers
     * per 1,000 births), and what it was in 1900. Every figure is a getter
     * of CausesOfDeath or of the cohorts; the rate is the division for display.
     */
    javafx.scene.layout.GridPane causesOfDeathTable() {
        CausesOfDeath causes = ui.game.getCausesOfDeath();
        double people = ui.game.getCohorts().total();
        double births = yearBirths();
        // UX9: only the causes of the era - killed in the last twelve months, or able to kill now (CausesOfDeath.belonging()).
        List<CausesOfDeath.Cause> era = causes.belonging(ui.game.getMonth());
        if (era.isEmpty()) return null;
        javafx.scene.layout.GridPane table = grid(CAUSES_WIDTHS, rightAfterFirst(CAUSES_WIDTHS.length));
        tableHead(table, Palette.SIZE_LABEL, "cause, and what lowers it", "died", "a year", "then");
        int row = 1;
        for (CausesOfDeath.Cause cause : era) {
            final int at = row;
            Kept.scope(cause, () -> causeRow(table, cause, at, causes, people, births));
            row++;
        }
        return table;
    }

    /** A table's column names at `size`, aligned as their columns are (Pieces.gridHead's, which are 9 px: too small for a table's heads, UX9). */
    static void tableHead(javafx.scene.layout.GridPane table, int size, String... names) {
        for (int i = 0; i < names.length; i++) {
            boolean right = Kept.columns(table).get(i).getHalignment() == javafx.geometry.HPos.RIGHT;
            table.add(gridCell(names[i], Palette.TEXT_LABEL, size, right, false), i, 0);
        }
    }

    /** One cause's row of the table (UX9: each in a scope of its own, as the causes come and go with the years). */
    private void causeRow(javafx.scene.layout.GridPane table, CausesOfDeath.Cause cause, int row, CausesOfDeath causes,
                          double people, double births) {
        double dead = causes.getYearDeaths(cause);
        String tone = dead >= .5 ? Palette.TEXT_BODY : Palette.TEXT_SPENT;
        String per100k = String.format("%,.1f per 100,000", people > 0 ? dead / people * 100_000 : 0);
        String rate = per100k;
        String then;
        if (cause == CausesOfDeath.Cause.CHILDBIRTH) {
            if (births >= 1) rate = String.format("%,.1f per 1,000 births", dead / births * 1000);
            then = String.format("%.1f per 1,000 births", CausesOfDeath.MOTHERS_1900);
        } else if (cause == CausesOfDeath.Cause.INFLUENZA) {
            then = String.format("%.1f%% of the people, 1918-20", CausesOfDeath.INFLUENZA_DEATHS * 100);
        } else {
            // MED2: today's causes' 1900 rate is the model's own, each band's share of today's base at its 1900 factor.
            then = String.format("1900: %,.1f", CausesOfDeath.ratePer100k1900(cause));
        }
        VBox name = Kept.column(0, gridCell(cause.label(), tone, Palette.SIZE_LABEL, false),
                words(lowers(cause), Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        table.add(name, 0, row);
        table.add(gridCell(flowText(dead), tone, Palette.SIZE_LABEL, true), 1, row);
        table.add(gridCell(rate, tone, Palette.SIZE_LABEL, true), 2, row);
        table.add(gridCell(then, Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), 3, row);
    }

    /** Under the table: the TB sick while TB kills above today's level, and, once none of 1900's does, that they are down. */
    VBox causesOfDeathNotes() {
        CausesOfDeath causes = ui.game.getCausesOfDeath();
        double tb = causes.getTbSick();
        VBox notes = Kept.column(4);
        // UX9: the TB sick are a figure of TB's 1900 excess (MED2: today's TB has none), so they show while it can kill or any are sick.
        if (tbSickShown()) {
            notes.getChildren().add(Kept.scope("tb", () -> words("Sick of TB a year or more: " + people(tb)
                    + (Math.round(tb) == 1 ? " person." : " people."), Palette.SIZE_LABEL, Palette.TEXT_LABEL)));
        }
        if (diseasesGone()) {
            // HO1: in a scope of its own, as the table's and TB's labels are: the month the last cause goes, the table's first head label (as wide as its column) was handed on to it.
            notes.getChildren().add(Kept.scope("gone", () -> words(DISEASES_GONE, Palette.SIZE_LABEL, Palette.TEXT_HEAD)));
        }
        return notes;
    }

    /** Whether the diseases of 1900 are down to today's level, as the model says (CausesOfDeath.diseasesOf1900Down). */
    boolean diseasesGone() {
        return ui.game.getCausesOfDeath().diseasesOf1900Down(ui.game.getMonth());
    }

    /** Whether the TB sick show: while TB's 1900 excess can kill, or a person is sick of it (MED2). */
    boolean tbSickShown() {
        CausesOfDeath causes = ui.game.getCausesOfDeath();
        return CausesOfDeath.killsAboveToday(CausesOfDeath.Cause.TB, ui.game.getMonth()) || Math.round(causes.getTbSick()) >= 1;
    }

    /** The births of the last twelve months, from the history's series; 0 when none are kept. */
    double yearBirths() {
        double sum = 0;
        for (double b : ui.game.getHistorySave().alignedTail("births", 12)) if (Double.isFinite(b)) sum += b;
        return sum;
    }

    /** At the right of the care's heading: which of the city's healthcare buildings' staff it fills worst (Build's note, on what stands). */
    Node careScarceNote() {
        return hint(careScarceWords());
    }

    /** ...its words. */
    String careScarceWords() {
        BuildingManager bm = ui.game.getBuildingManager();
        List<BuildingsTemplate> standing = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplatesByCategory(java.util.EnumSet.of(BuildingType.HEALTHCARE))) {
            if (bm.getQuantity(t.getId()) > 0) standing.add(t);
        }
        if (standing.isEmpty()) return "nothing built yet: the founding doctor, nursery, almshouse and churchyard";
        return ui.buildScreen.scarceWords(standing, ui.game.getPopulationManager().getJobFillRate());
    }

    /* ------------------------------- the care cards ------------------------------- */

    /**
     * What one care card says, worked out without drawing it (a probe reads
     * it): its ring - its NEEDS YOU row's share and verdict, as Build's ring
     * since UX4 (careMet(); the coverage the month applied,
     * Healthcare.getCoverage(), until then) - the one thing it buys and that
     * figure's range, its places (to serve, built, staffed) and the line
     * under them, its (i), the ring Build opens on, and its page.
     */
    record CareWords(String name, String icon, String ring, double arc, String tone, String buys, String buysWords,
                     String range, double serve, double built, double staffed, String caption, String info,
                     BuildAdvice.Measure measure, String page, boolean warns) { }

    CareWords careWords(CareType care, List<CityNeeds.Need> all) {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] fill = ui.game.getPopulationManager().getJobFillRate();
        double served = care.populationServed(ui.game.getCohorts());
        double built = bm.getCareCapacity(care);
        double staffed = bm.getStaffedCareCapacity(care, fill);
        double cover = service.getCoverage(care);
        // SERVED (0.7.41), in the one verdict; UX4: the row's own share, as every other ring of it.
        CityNeeds.Served v = careMet(care, all);
        String tone = BuildScreen.servedTone(v);
        String toServe = care.countsPlaces() ? " places needed" : " to serve";
        String caption = v.opens() + people(staffed) + " staffed of " + people(built) + " built · "
                + people(served) + toServe;
        String buys, buysWords, range, icon, page;
        switch (care) {
            case CHILDCARE: {
                buys = times(Healthcare.mortalityFactor(AgeBand.BABY, cover, .5, 0));
                buysWords = " infant deaths";
                range = times(Healthcare.mortalityFactor(AgeBand.BABY, 0, .5, 0)) + " → "
                        + times(Healthcare.mortalityFactor(AgeBand.BABY, 1, .5, 0)) + " if everyone";
                icon = Icons.CHILD;
                page = "Childcare";
                break;
            }
            case SENIOR: {
                buys = String.format("%+.1f%%", (Migration.seniorCarePull(cover) - 1) * 100);
                buysWords = " on the homes' draw";
                range = String.format("%+.0f%% → %+.0f%% if everyone",
                        (Migration.seniorCarePull(0) - 1) * 100, (Migration.seniorCarePull(1) - 1) * 100);
                icon = Icons.CANE;
                page = "Senior care";
                break;
            }
            default: {
                buys = pct(ui.game.getSickness().getLastRecovery());
                buysWords = " of the sick get better";
                range = pct(Sickness.RECOVERY_UNTREATED) + " → " + pct(ui.game.getSickness().servedRecovery()) + " if everyone";
                icon = Icons.HEALTH;
                page = "General care";
            }
        }
        return new CareWords(care.getLabel(), icon, v.figure(), v.arc(), tone, buys, buysWords, range,
                served, built, staffed, caption, careInfo(care, v), BuildAdvice.Measure.care(care), page, false);
    }

    /** A factor, as the care pages write one: "×36.5", "×0.025". */
    static String times(double factor) {
        return Formats.factor(factor);
    }

    /** Who a kind of care serves, and what its ring is (the old page's three notes, and what it serves). */
    String careInfo(CareType care, CityNeeds.Served met) {
        String who = care == CareType.CHILDCARE ? childNeedWords()
                : care == CareType.SENIOR ? seniorNeedWords()
                : "Everybody in the city. General care is not means-tested or age-banded.";
        return who + "\n\nThe ring is what it serves, " + met.figure() + ": the staffed "
                + "places, but nobody the fee turned away, over who needs one. A place with no staff treats nobody — "
                + "check the professions table on the People screen.";
    }

    /**
     * SENIOR CARE'S DENOMINATOR IS PLACES, not people (0.7.28; the page read
     * "People to serve" over a figure of places): a senior needs a fifth of
     * a place, an elder a whole one (CareType.placesPerHead()).
     */
    String seniorNeedWords() {
        PopulationCohorts cohorts = ui.game.getCohorts();
        return String.format("Everybody over the retirement age, in places: a senior (70-84) needs %.2f of a "
                + "place, an elder (85 and over) a whole one. This city has %s seniors and %s elders, "
                + "so it needs %s places.",
                CareType.SENIOR.placesPerHead(AgeBand.SENIOR), people(cohorts.get(AgeBand.SENIOR)),
                people(cohorts.get(AgeBand.ELDER)), people(CareType.SENIOR.populationServed(cohorts)));
    }

    /**
     * CHILDCARE'S DENOMINATOR IS PLACES TOO (0.7.139, batch CC1): a baby
     * wants about a third of a place - the share of under-6s in a centre -
     * and a child a little under a fifth, the share of 6-to-12s in a before-
     * or after-school programme (CareType.placesPerHead()).
     */
    String childNeedWords() {
        PopulationCohorts cohorts = ui.game.getCohorts();
        return String.format("Babies and children, in places: a baby (under 6) needs %.2f of a place, the share "
                + "of under-6s in a daycare or preschool, and a child (6 to 12) %.2f, the share in a before- or "
                + "after-school programme. This city has %s babies and %s children, so it needs %s places.",
                CareType.CHILDCARE.placesPerHead(AgeBand.BABY), CareType.CHILDCARE.placesPerHead(AgeBand.CHILD),
                people(cohorts.get(AgeBand.BABY)), people(cohorts.get(AgeBand.CHILD)),
                people(CareType.CHILDCARE.populationServed(cohorts)));
    }

    /** Death care's card: the dead dealt with as its ring, the ground left as what it buys, the plots as its bar. */
    CareWords deathWords(List<CityNeeds.Need> all) {
        Healthcare service = ui.game.getHealthcare();
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double used = service.getPlotsUsed();
        double free = Healthcare.plotsRemaining(plots, used);
        double ratio = service.getDeathCareRatio();
        BuildAdvice.Measure m = BuildAdvice.Measure.of(BuildAdvice.Kind.DEATH);
        // UX4: the ring is Build's - the dead dealt with, or the plots left once they are what is short - in one verdict; its
        // colour was the plots' over a ring of the dead.
        BuildScreen.RingWords ring = ui.buildScreen.ringWords(m, all);
        String g = groundWords();
        String buys = g.endsWith(" mo") ? g.substring(0, g.length() - 3) + " months" : g;
        // UX9: a full ground is one story in the ring, the figure and the bar, and said so: the ring's own arc (the dead dealt
        // with) saying "full" in the ground's own colour. Where NEEDS YOU lists a plots row, or somebody is lying unburied, the
        // ring is already that, and Build's.
        boolean full = groundFull();
        boolean said = full && !(ratio < 1) && need(all, CityNeeds.Kind.PLOTS, null, null) == null;
        return new CareWords("Death care", Icons.DEATH, said ? "full" : ring.figure(), ring.arc(),
                said ? groundFullTone() : ring.tone(), buys,
                full ? " " + GROUND_FULL_WORDS : g.endsWith(" mo") || g.equals("100+ years") ? " of ground" : "",
                flowText(service.getDeaths()) + " died · " + pct(ratio) + " dealt with",
                0, plots, used, people(used) + " used of " + people(plots) + " plots · " + people(free) + " free",
                BURIAL_INFO, m, "Death care", full);
    }

    /** The burial choice (the death care page's note). */
    static final String BURIAL_INFO = "A household that can save a plot's price over ten years chooses burial; "
            + "the ones that cannot are cremated. Which is to say the split is set by how much your households "
            + "have left over, not by anything on this screen.\n\nThe ring is how much of this month's dead "
            + "the city dealt with; the bar is the burial ground, the plots used inside the plots built. Once the ground is what is "
            + "short, the ring is the months of it left.";

    /** A run of text in a flow: a figure in mono, or words. */
    static javafx.scene.text.Text textRun(String text, double size, String tone, boolean mono) {
        javafx.scene.text.Text t = Kept.of(javafx.scene.text.Text.class, javafx.scene.text.Text::new);
        t.setText(text);
        t.setStyle((mono ? Palette.Fonts.monoSemiBold() : "-fx-font-family: " + Palette.Fonts.sans() + ";")
                + " -fx-font-size: " + size + "px; -fx-fill: " + tone + ";");
        return t;
    }

    /* ------------------------------- general care ------------------------------- */

    /** The outbreak's events, or its running line where its news is already seen. */
    void outbreakLines(VBox page, List<Event> events) {
        for (Event e : events) if (e.key().startsWith("outbreak:")) page.getChildren().add(eventScope(e));
        if (ui.game.getHealth().isOutbreak() && events.stream().noneMatch(e -> e.key().startsWith("outbreak:"))) {
            page.getChildren().add(Kept.scope("event running", () -> eventLine("An outbreak is running: "
                    + points(ui.game.getHealth().getOutbreakSeverity()) + " on the sick rate.", outbreakWhole(), Palette.BAD)));
        }
    }

    /** The long sick, a bar a slot: everybody ill under a month to a year or more, in people (Sickness.peopleInSlot()). */
    double[] longSick() {
        double[] out = new double[Sickness.RING];
        for (int k = 0; k < out.length; k++) out[k] = ui.game.getSickness().peopleInSlot(ui.game.getCohorts(), k);
        return out;
    }

    /** The long sick's (i): who can die of it, at what chance by age (the elders' too, which the old note left out). */
    static final String LONG_SICK_INFO = String.format(
            "Everybody sick this month, by how long they have been ill: the left bar fell ill this month, "
            + "the right one has been ill a year or more. Each month the bars move one to the right, less "
            + "whoever got better.%n%nAnyone ill for more than two months can die of it: %.0f%% a month for "
            + "babies and seniors, %.0f%% for elders, %.0f%% for adults, %.0f%% for children and teenagers.",
            Sickness.deathChance(AgeBand.BABY) * 100, Sickness.deathChance(AgeBand.ELDER) * 100,
            Sickness.deathChance(AgeBand.ADULT) * 100, Sickness.deathChance(AgeBand.CHILD) * 100);

    /** What care cures, in words. */
    static final String RECOVERY_INFO = String.format(
            "The share of the sick who get better in a month: %.0f%% with no general care, %.0f%% with "
            + "everybody covered, and in between by the coverage the month applied. The rest stay ill "
            + "another month; from two months on they can die of it. A city founded the 1900 way cures "
            + "less with everybody covered until it knows the medicine that shortens a hospital stay: "
            + "penicillin, then hip replacement, the CT scanner, keyhole surgery and statins.",
            Sickness.RECOVERY_UNTREATED * 100, Sickness.RECOVERY_SERVED * 100);

    /** The death chances by age, with the share of each band past two months and its dead last month. */
    javafx.scene.layout.GridPane deathChances(int size, double[] widths) {
        Sickness sickness = ui.game.getSickness();
        javafx.scene.layout.GridPane table = grid(widths, rightAfterFirst(4));
        tableHead(table, size, "age", "chance", "past two months", "died last month");
        int row = 1;
        for (AgeBand b : AgeBand.values()) {
            table.add(gridCell(b.getLabel(), Palette.TEXT_BODY, size, false), 0, row);
            table.add(gridCell(String.format("%.0f%%", Sickness.deathChance(b) * 100), Palette.TEXT_MUTED, size, true), 1, row);
            table.add(gridCell(String.format("%.1f%%", sickness.pastTwoMonths(b) * 100), Palette.TEXT_BODY, size, true), 2, row);
            table.add(gridCell(flowText(sickness.getLastDeaths(b)), Palette.TEXT_BODY, size, true), 3, row);
            row++;
        }
        return table;
    }

    /**
     * Who a kind of care reaches, as a funnel: the people (or, for senior
     * care, the places) it is measured against, the places built, the places
     * staffed, and those it treated - with the people the fee turned away as
     * a step when there are any. Healthcare.getServed() is the month's, kept
     * by a save since 0.7.46 (A3): until a month runs after loading an older
     * save, the last step says so rather than nought.
     */
    VBox careFunnel(CareType care, List<CityNeeds.Need> all, double wide) {
        BuildingManager bm = ui.game.getBuildingManager();
        double served = care.populationServed(ui.game.getCohorts());
        double staffed = bm.getStaffedCareCapacity(care, ui.game.getPopulationManager().getJobFillRate());
        // Kept (KP2): the funnel's steps come and go (the priced-out one), so it is a scope of its own.
        VBox box = Kept.scope("funnel", () -> funnel(careSteps(care), 0, -1, Palette.PEOPLE));
        double built = bm.getCareCapacity(care);
        /*
         * STAFFED, NOT BUILT, and the gap is worth its own line. Pouring
         * concrete was the one way in this game to get output for free, and a
         * player who has built the wards and seen nothing change has no other
         * way to find out that nobody is in them.
         */
        if (built - staffed > .5) {
            box.getChildren().add(Kept.scope("empty", () -> infoLine(people(built - staffed) + " places stand empty for want of staff",
                    "A ward with no doctors treats nobody — check the professions table on the People screen.",
                    false, Palette.SIZE_LABEL, Palette.TEXT_HEAD, wide)));
        }
        // UX9: who is short is the ring's own figure (careMet()): the share it serves, of those who need it - not the places
        // staffed against them, which leave out whom the fee turned away and said "enough" under a ring that said "short".
        double gap = shortBy(care, all);
        double fee = Math.min(gap, ui.game.getHealthcare().getPricedOut(care));
        box.getChildren().add(words(gap >= .5 ? "short by " + people(gap) + (care.countsPlaces() && fee < .5 ? " places" : " people")
                + (fee >= .5 ? ", " + people(fee) + " of them priced out" : "")
                : "enough places for everyone", Palette.SIZE_LABEL, gap >= .5 ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        return box;
    }

    /** How many of those a kind of care serves it does not reach, from the ring's share (UX9): nobody while the ring is full. */
    double shortBy(CareType care, List<CityNeeds.Need> all) {
        CityNeeds.Served met = careMet(care, all);
        return met.share() >= 1 ? 0 : Math.max(0, care.populationServed(ui.game.getCohorts()) * (1 - met.share()));
    }

    /** ...its steps, worked out without drawing them. */
    List<FunnelStep> careSteps(CareType care) {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] fill = ui.game.getPopulationManager().getJobFillRate();
        double served = care.populationServed(ui.game.getCohorts());
        double built = bm.getCareCapacity(care);
        double staffed = bm.getStaffedCareCapacity(care, fill);
        double priced = service.getPricedOut(care);
        boolean measured = !healthNotRunYet();
        List<FunnelStep> steps = new ArrayList<>();
        steps.add(new FunnelStep(care.countsPlaces() ? "places needed" : "to serve", served, people(served), null));
        steps.add(new FunnelStep("places built", built, people(built), null));
        steps.add(new FunnelStep("staffed", staffed, people(staffed),
                built - staffed > .5 ? people(built - staffed) + " places stand empty for want of staff" : null));
        if (priced > .5) steps.add(new FunnelStep("priced out", priced, people(priced),
                "turned away at the door for want of the fee"));
        steps.add(new FunnelStep("treated", measured ? service.getServed(care) : 0,
                measured ? people(service.getServed(care)) : "after a month", measured ? null
                : "Not measured yet: a save from before 0.7.46 did not keep who was treated - a month run counts them."));
        return steps;
    }

    /**
     * True when a save from before 0.7.46 has been loaded and no month has
     * run since: care that stands treated nobody, by the count (Healthcare's
     * served[] was not saved until A3), while the fees it raised were. The
     * Health books read "—" for it.
     */
    boolean healthNotRunYet() {
        Healthcare service = ui.game.getHealthcare();
        double seen = 0;
        for (CareType care : new CareType[]{CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) seen += service.getServed(care);
        return seen <= 0 && service.getTreatmentFees() > 0;
    }

    /** "fee $10 a visit · Set the fee ›": the price of a kind of care, and the dial (Policy › Promises › Health). */
    HBox feeLine(CareType care, String per) {
        Healthcare service = ui.game.getHealthcare();
        return priceLine("fee " + cash(service.feeNow(care)) + " " + per + " · fees at "
                        + String.format("x%.2f", service.getFeeScale()) + " the founding fee",
                String.format("Fees cover %.0f%% of what care costs. The city funds the rest — it runs at a "
                        + "deficit by design, and the return is on the People screen rather than on this page.",
                        service.getCostRecovery() * 100),
                "Set the fee", "Health");
    }

    /* ---------------------------- childcare and senior care ---------------------------- */

    /** What each effect of childcare and senior care says behind its (i), on the wide page and in the panel. */
    static final String INFANT_DEATHS_INFO = "The largest single effect in the health model — an uncovered city loses babies at many "
            + "times the rate a covered one does.",
            BABIES_ILL_INFO = "Babies get sick twice as often as everybody else with no childcare, and no more often with "
            + "enough of it — and a baby ill for more than two months can die of it.",
            BIRTHS_INFO = "Nurseries make a city somewhere people are willing to have children.",
            SENIOR_DEATHS_INFO = "The seniors' death rate (70-84), as a multiple of the band's own rate - what half covered gives it.",
            ELDER_DEATHS_INFO = "The elders' death rate (85 and over), which senior care moves further than the seniors'.",
            SENIORS_ILL_INFO = "Seniors and elders get sick twice as often as everybody else with no senior care, and no more "
            + "often with enough of it.",
            PULL_INFO = "Somewhere to grow old is a reason to settle here. It lifts the homes' draw - a quarter "
            + "of what brings people - and not the jobs'; it is the only care type that pulls "
            + "people rather than just keeping them alive.";

    /** The old page's first block - covers, the people or places it serves, built, staffed, short by - as it was. */
    VBox careStatement(CareType care, List<CityNeeds.Need> all) {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double served = care.populationServed(ui.game.getCohorts());
        double built = bm.getCareCapacity(care);
        double staffed = bm.getStaffedCareCapacity(care, staffing);
        double cover = service.getCoverage(care);
        VBox col = column(statementHead(care.getLabel()),
                statementLine("Serves", careMet(care, all).figure()),
                statementLine(care.countsPlaces() ? "Places needed" : "People to serve", people(served)),
                statementLine("Places built", people(built)),
                statementLine("Places staffed", people(staffed), staffed < built * .95 ? Palette.WARN : null));
        if (built - staffed > .5) {
            col.getChildren().add(Kept.scope("empty", () -> statementNote(String.format(
                    "%s places stand empty for want of staff. A ward with no doctors "
                    + "treats nobody — check the professions table on the People screen.",
                    people(built - staffed)))));
        }
        col.getChildren().add(statementTotal("Short by",
                shortBy(care, all) < .5 ? "nothing" : people(shortBy(care, all)), null));
        return col;
    }

    /* ------------------------------- death care ------------------------------- */

    /** The funeral fees' line, with the door to the dial. */
    HBox deathFeeLine() {
        Healthcare service = ui.game.getHealthcare();
        return priceLine("a burial " + cash(service.feeNow(CareType.BURIAL)) + " · a cremation "
                        + cash(service.feeNow(CareType.CREMATION)) + " · funeral fees "
                        + tightMoney(toDollars(service.getFuneralFees())) + " this month",
                "The funeral fees are not on the dial: the Policy tab's Health page scales the three care fees, and the "
                + "cemetery against the crematorium is its own design.",
                "Set the fee", "Health");
    }

    /** The events of the ground: nowhere to put the dead, the plots running out. */
    void groundLines(VBox page, List<Event> events) {
        for (Event e : events) {
            if (e.key().startsWith("ground:") || e.key().startsWith("unburied:")) {
                page.getChildren().add(eventScope(e));
            }
        }
    }

    /** Plots are permanent (the ground's note). */
    static final String PLOTS_INFO = "Plots are consumed permanently — the land never comes back, and a cemetery "
            + "cannot be un-filled. This is the only capacity in the game that is spent rather than used.";

    /** The crematoria's note. */
    static final String CREMATORIA_INFO = "A rate rather than a stock, and it needs almost no land — which makes it "
            + "the answer when the ground has run out and the answer when it is about to.";

    /** The two alerts the death care page always had - nowhere to bury them, filling up - as lines, on that page and on Health's Overview. */
    void deathNotices(VBox page) {
        Healthcare service = ui.game.getHealthcare();
        Health health = ui.game.getHealth();
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        double left = Healthcare.plotsRemaining(plots, service.getPlotsUsed());
        if (service.getUnburied() > 0) {
            page.getChildren().add(Kept.scope("nowhere to bury", () -> eventLine(String.format("Nowhere to bury them: %s people are lying unburied, adding %s to the sick rate.",
                    people(service.getUnburied()), points(health.getUnburiedRate())), String.format(
                    "%s people are lying unburied, adding %.1f points to the sick rate — "
                    + "a health problem, not a decency one, and it does not go away on its "
                    + "own. %s The backlog stops growing at %d months' worth, which is a cap "
                    + "on the bookkeeping and not on the damage.",
                    people(service.getUnburied()), health.getUnburiedRate() * 100,
                    left <= 0 && plots > 0
                            ? "Every plot in the city is full, so a cemetery or a crematorium."
                            : "Build a cemetery or a crematorium.",
                    Healthcare.MAX_BACKLOG_MONTHS), Palette.BAD)));
        } else if (groundFull()) {
            // UX9: no plot free is a warning on its own, whether or not anybody was buried this month.
            page.getChildren().add(Kept.scope("ground full", () -> eventLine("Every burial plot is taken: the ground is full.",
                    "The land never comes back and a cemetery cannot be un-filled. Whoever dies now is cremated, or "
                    + "is left where they fell until there is a crematorium or another cemetery.", groundFullTone())));
        }
        if (deathCareFilling()) {
            page.getChildren().add(Kept.scope("filling up", () -> eventLine("Death care is filling up.",
                    service.getCremationUtilisation() >= Healthcare.STRAINED
                        ? String.format("The crematoria are at %.0f%% of what they can handle. "
                                + "Past full, the overflow has nowhere to go but the ground.",
                                service.getCremationUtilisation() * 100)
                        : String.format("The ground runs out in about %,.0f months at this "
                                + "rate, and it is fine until the month it is not.",
                                service.monthsOfPlotsLeft(plots)), Palette.WARN)));
        }
    }

    /** The outbreak's (i), as the old alert said it. */
    String outbreakWhole() {
        Health health = ui.game.getHealth();
        return String.format("It began in %s and is adding %.1f points on top of the usual %.1f%%. "
                + "It fades on its own over a few months. Hospitals make an outbreak "
                + "milder rather than shorter — coverage cuts it by up to %.0f%%.",
                CityCalendar.format(health.getOutbreakStarted()), health.getOutbreakSeverity() * 100,
                health.getBaselineRate() * 100, Health.OUTBREAK_MITIGATION * 100);
    }

    /** The old page's three blocks - this month, the ground, the crematoria - as they were, but for the ground's words. */
    VBox deathStatement() {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double plots = bm.getCareCapacity(CareType.BURIAL);
        double ovens = bm.getStaffedCareCapacity(CareType.CREMATION, staffing);
        double left = Healthcare.plotsRemaining(plots, service.getPlotsUsed());
        return column(statementHead("This month"),
                statementLine("Died", flowText(service.getDeaths())),
                statementLine("Buried", flowText(service.getBurials())),
                statementLine("Cremated", flowText(service.getCremations())),
                statementTotal("Dealt with", String.format("%.1f%%", service.getDeathCareRatio() * 100), null),
                statementHead("The ground"),
                statementLine("Plots built", people(plots)),
                statementLine("Plots used", people(service.getPlotsUsed())),
                statementLine("Left", people(left)),
                statementLine("Full", String.format("%.0f%%", service.getPlotUtilisation() * 100)),
                statementTotal("Runs out in", groundWords(), null),
                statementHead("The crematoria"),
                statementLine("Capacity", people(ovens) + " a month"),
                statementLine("Used", String.format("%.0f%%", service.getCremationUtilisation() * 100)));
    }

    /* =====================================================================
       HEALTH IN BOTH FORMS (UX20, B1; mockups 4 and 5)

       Health's overview and its four care pages as one drawing for the panel and for Wide: a head (the page's
       big figure and four companions), the alarms where the eye goes, then groups with an icon each. The panel
       draws them at PanelPieces.CARD_WIDE; Wide with its bars filling the page, with what the panel opens wide (the
       causes' table, the sick by months ill, the death chances, the old statements) laid out under them. Every
       node goes through Kept, a figure through a public getter.

       Health has no Books tab: the bill is the overview's last line, and "The books, wide" opens today's sheet
       (healthBooksPage, kept as it was) in Wide, by that door only (openHealthBooks()).
       ===================================================================== */

    /** A card's width for bars: the panel's, or 0 on the wide page, where a bar fills what holds it. */
    private double cardWide() { return narrow() ? PanelPieces.CARD_WIDE : 0; }

    /** The funnel's width: the panel's card, or the wide card's old 560. */
    private double funnelWide() { return narrow() ? PanelPieces.CARD_WIDE : 560; }

    /** One of Health's pages in either form (UX20): its events, its head and alarms, its groups. */
    void healthPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        switch (servicePage) {
            case "General care" -> generalCarePanel(page, all, events);
            case "Childcare"    -> livingCarePanel(page, CareType.CHILDCARE, all);
            case "Senior care"  -> livingCarePanel(page, CareType.SENIOR, all);
            case "Death care"   -> deathCarePanel(page, all, events);
            case BOOKS          -> { if (narrow()) figuresRow(page, all); healthBooksPage(page); }
            default             -> healthOverviewPanel(page, all, events);
        }
    }

    /** The system's four figures, as the first thing after the events (the panel's Education, Utilities and Safety, and Health's books sheet). */
    private void figuresRow(VBox page, List<CityNeeds.Need> all) {
        page.getChildren().add(Kept.scope("figures", () -> panelFigures(all)));
    }

    /**
     * The door to the Health books sheet (UX20): Health has no Books tab, so the sheet is reached from the bill's line and opens
     * wide, with every line it has. In Wide already, the sheet is drawn in place.
     */
    void openHealthBooks() {
        serviceArea = "Health";
        servicePage = BOOKS;
        atTop = true;
        ui.innerScrollAt.remove("showServicesStatsMenu:body");
        if (narrow() && ui.frame != null) ui.frame.widen(true);
        else showServicesStatsMenu();
    }

    /** A page the tabs do not list but a door opens: every system's books sheet (UX20). */
    static boolean hiddenPage(String area, String page) {
        return ("Health".equals(area) || "Education".equals(area) || "Utilities".equals(area) || "Safety".equals(area)) && BOOKS.equals(page);
    }

    /* ------------------------------ the pieces ------------------------------ */

    /** One of a head's four companions: its name, figure, the figure's tone and its note. */
    private record Companion(String name, String value, String tone, String note) {
        Companion(String name, String value, String note) { this(name, value, Palette.TEXT_HEAD, note); }
    }

    /** A word with its first letter up. */
    private static String firstUp(String s) { return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    /**
     * A page's head (UX20, mockups 4 and 5): its icon and name over the big figure, its unit and the sentence under them, and the
     * companions beside, two across in the panel and up to four on the wide page, each a name over its figure and its note.
     */
    private VBox healthHead(String icon, String caption, String big, String tone, String unit, String sentence, List<Companion> companions) {
        Label name = Kept.label(caption.toUpperCase());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(6, Pieces.icon(icon, Palette.PEOPLE, 14), name);
        top.setAlignment(Pos.CENTER_LEFT);
        Label bigFigure = figure(big, 30, tone);
        bigFigure.setMinWidth(Region.USE_PREF_SIZE);
        HBox line = Kept.row(8, bigFigure, words(unit, Palette.SIZE_BODY, Palette.TEXT_LABEL));
        line.setAlignment(Pos.BOTTOM_LEFT);
        VBox left = Kept.column(4, top, line, words(sentence, Palette.SIZE_BODY, Palette.TEXT_LABEL));
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);
        int across = narrow() ? 2 : Math.max(1, Math.min(4, companions.size()));
        javafx.scene.layout.GridPane grid = equalColumns(across, 14);
        double width = narrow() ? 230 : 140 * across;
        grid.setMinWidth(Region.USE_PREF_SIZE);
        grid.setPrefWidth(width);
        grid.setMaxWidth(width);
        for (int i = 0; i < companions.size(); i++) {
            Companion c = companions.get(i);
            grid.add(Kept.scope(c.name(), () -> companion(c)), i % across, i / across);
        }
        HBox row = Kept.row(16, left, grid);
        row.setAlignment(Pos.TOP_LEFT);
        return card(row);
    }

    private VBox companion(Companion c) {
        Label name = Kept.label(c.name().toUpperCase());
        name.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setMinHeight(Region.USE_PREF_SIZE);
        VBox box = Kept.column(1, name, figure(c.value(), Palette.SIZE_SECTION, c.tone()));
        if (!c.note().isEmpty()) box.getChildren().add(Kept.scope("note", () -> PanelPieces.note(c.note(), Palette.TEXT_MUTED)));
        box.setMinWidth(0);
        return box;
    }

    /** A group (UX20): its head with its icon, its (i) where it has one, then what it holds, on one card. */
    private VBox healthGroup(String icon, String title, String hint, String info, Node... body) {
        VBox c = card();
        c.getChildren().add(PanelPieces.groupHead(icon, Palette.PEOPLE, title, hint, info == null ? null : Pieces.infoButton(info, false)));
        for (Node n : body) if (n != null) c.getChildren().add(n);
        return c;
    }

    /** A page's alarms, one under another, each in its own scope; or the one line when nothing is wrong. */
    private VBox alarmColumn(List<Node> alarms, String well) {
        VBox column = Kept.column(6);
        if (alarms.isEmpty()) column.getChildren().add(Kept.scope("well", () -> PanelPieces.allWell(well)));
        else column.getChildren().addAll(alarms);
        return column;
    }

    /** A door to a page of Services, with the page's icon (Jerus, 12-02: a pictogram wherever a page is named). */
    private HBox pageDoor(String text, String icon, String area, String page) {
        return Pieces.doorPill(text, icon, Palette.ACCENT, () -> open(area, page));
    }

    /** The fees of a page, folded at its foot, shut until it is opened: the line says what it is and the fold holds today's fee line. */
    private VBox feeFold(String key, String caption, java.util.function.Supplier<HBox> line) {
        return details("health:fee:" + key, caption, () -> new Node[] {line.get()});
    }

    /** One row of the ground's group: its name and figure over a bar and a note, and its door where it has one. */
    private VBox groundRow(String name, Node bar, String figure, String note, Node door) {
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox top = Kept.row(8, words(name, Palette.SIZE_BODY, Palette.TEXT_HEAD), push, figure(figure, Palette.SIZE_BODY, Palette.TEXT_HEAD));
        if (door != null) top.getChildren().add(door);
        top.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(4, top, bar, PanelPieces.note(note, Palette.TEXT_LABEL));
    }

    /* ------------------------------ the overview ------------------------------ */

    private void healthOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Health", events);
        page.getChildren().add(Kept.scope("head", () -> overviewHead(all)));
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(overviewAlarms(all), "No care is short and the ground has room.")));
        page.getChildren().add(Kept.scope("sick", this::sickGroup));
        page.getChildren().add(Kept.scope("care", () -> careGroup(all)));
        if (narrow()) {
            page.getChildren().add(Kept.scope("causes head", () -> PanelPieces.groupHead(Icons.DEATH, Palette.PEOPLE, "What people die of",
                    "the last twelve months", Pieces.infoButton(CAUSES_OF_DEATH_INFO, false))));
            page.getChildren().add(Kept.scope("causes", this::causesOfDeathLine));
        } else {
            causesOfDeathSection(page);
            page.getChildren().add(details("health:sick", "the sick rate, line by line", () -> new Node[] {sickStatement()}));
        }
        // The bill is the last line of the page: where the money goes, and the door to the books sheet, wide.
        page.getChildren().add(Kept.scope("bill", () -> billGroup(all)));
    }

    /** The overview's head (mockup 4): the sick rate, with what drives it, and beside it the least served care, the ground, the bill and what comes back. */
    private VBox overviewHead(List<CityNeeds.Need> all) {
        Health h = ui.game.getHealth();
        Healthcare service = ui.game.getHealthcare();
        double sick = h.getSickRate();
        String tone = BuildScreen.verdict(CityNeeds.level(sick, CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED, true));
        CareType worst = thinnest(all);
        CityNeeds.Served least = careMet(worst, all);
        String moved = change("sickRate", ServicesScreen::points);
        Part driver = biggestDriver(sickParts());
        String says = people(ui.game.getPopulationManager().getWorkforce() * sick) + " workers off sick" + (moved == null ? "" : " · " + moved) + "."
                + (driver == null ? "" : " " + firstUp(driver.name()) + " puts " + points(driver.amount()) + " of it there.");
        List<Companion> beside = new ArrayList<>();
        beside.add(new Companion("Least served", least.figure(), BuildScreen.servedTone(least), worst.getLabel().toLowerCase()));
        if (service.getUnburied() > 0) {
            beside.add(new Companion("Unburied", people(service.getUnburied()), tone(need(all, CityNeeds.Kind.DEAD, null, null)), "nowhere to put them"));
        } else {
            beside.add(new Companion("Burial ground", groundWords(), groundFull() ? groundFullTone() : Palette.TEXT_HEAD, groundFull() ? "" : groundNote()));
        }
        // UX20 P1: the bill is the gross (Healthcare.getGrossCost(), as Crime's head says it) and its note the net worded by its sign, as Education's money line.
        beside.add(new Companion("The bill", tightMoney(toDollars(-service.getGrossCost())), Palette.MONEY_OUT, netPhrase(service.getNetCost())));
        beside.add(new Companion("Back in fees", pct(service.getCostRecovery()), tightMoney(toDollars(service.getFees()))));
        return healthHead(Icons.HEALTH, "Off sick", String.format("%.1f%%", sick * 100), tone, "of the workforce", says, beside);
    }

    /** The part of the sick rate that is largest among those with a place where they are mended; null when none is above nothing. */
    private static Part biggestDriver(List<Part> parts) {
        Part best = null;
        for (Part p : parts) if (p.go() != null && p.amount() > 0 && (best == null || p.amount() > best.amount())) best = p;
        return best;
    }

    /** The overview's alarms (mockup 4): each living care short of its need, with what it costs in deaths and its Build, then the ground. */
    private List<Node> overviewAlarms(List<CityNeeds.Need> all) {
        List<Node> out = new ArrayList<>();
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            CityNeeds.Served met = careMet(care, all);
            if (met.enough()) continue;
            out.add(Kept.scope(care, () -> careAlarm(care, careWords(care, all), met)));
        }
        if (groundAlarming()) out.add(Kept.scope("ground", this::groundAlarm));
        return out;
    }

    /** One short care as an alarm: its share served, who it is for, its places against the need and what the shortfall costs, and the page's Build. */
    private HBox careAlarm(CareType care, CareWords w, CityNeeds.Served met) {
        double c = ui.game.getHealthcare().getCoverage(care);
        String who = care == CareType.CHILDCARE ? "of the children who need childcare get it"
                : care == CareType.SENIOR ? "of the seniors who need care get it" : "of the people who need a doctor get one";
        String cost = care == CareType.CHILDCARE ? "infant deaths " + times(Healthcare.mortalityFactor(AgeBand.BABY, c, .5, 0)) + " the floor"
                : care == CareType.SENIOR ? "seniors die " + times(Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, c)) + " as often"
                : pct(ui.game.getSickness().getLastRecovery()) + " of the sick get better a month, " + pct(ui.game.getSickness().servedRecovery()) + " with everybody served";
        return PanelPieces.alarm(w.icon(), w.tone(), met.figure(), who,
                people(w.built()) + " places for " + people(w.serve()) + " needed; " + cost, buildFor(w.measure()));
    }

    /** Whether the ground has an alarm: somebody lying unburied, every plot taken, or death care filling up. */
    private boolean groundAlarming() {
        return ui.game.getHealthcare().getUnburied() > 0 || groundFull() || deathCareFilling();
    }

    /** The ground as an alarm (mockup 4): somebody lying unburied, every plot taken, or the crematoria and the ground filling; null when death care is easy. */
    private HBox groundAlarm() {
        Healthcare service = ui.game.getHealthcare();
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        HBox door = pageDoor("Death care", Icons.DEATH, "Health", "Death care");
        if (service.getUnburied() > 0) {
            return PanelPieces.alarm(Icons.URN, BuildScreen.verdict(2), people(service.getUnburied()), "lie unburied",
                    "nowhere to put them: they add " + points(ui.game.getHealth().getUnburiedRate()) + " to the sick rate", door);
        }
        if (groundFull()) {
            return PanelPieces.alarm(Icons.URN, groundFullTone(), "full", "every burial plot is taken",
                    people(service.getPlotsUsed()) + " of " + people(plots) + " used; the " + flowText(service.getDeaths()) + " dead "
                    + (service.getDeathCareRatio() < 1 ? "were not all dealt with" : "were dealt with") + ", the crematoria at " + pct(service.getCremationUtilisation()), door);
        }
        if (deathCareFilling()) {
            return PanelPieces.alarm(Icons.URN, Palette.WARN, pct(service.getCremationUtilisation()), "of what the crematoria can handle",
                    "the ground runs out in about " + String.format("%,.0f", service.monthsOfPlotsLeft(plots)) + " months at this rate", door);
        }
        return null;
    }

    /** WHERE THE SICK RATE COMES FROM (mockup 4): one bar of its parts, and the link to where the largest is mended. */
    private VBox sickGroup() {
        Health h = ui.game.getHealth();
        List<Part> parts = sickParts();
        Part driver = biggestDriver(parts);
        VBox c = healthGroup(Icons.HEART_PULSE, "Where the sick rate comes from", null, SICK_INFO,
                Kept.scope("bar", () -> causeBar(parts, cardWide(), 24, ServicesScreen::points)));
        double trimmed = sickTrimmed();
        if (trimmed > 0) {
            c.getChildren().add(Kept.scope("trimmed", () -> PanelPieces.note("The parts come to " + points(h.getSickRate() + trimmed)
                    + "; the cap at " + pct(Health.MAX_SICK_RATE) + " trimmed " + points(trimmed) + ".", Palette.TEXT_MUTED)));
        }
        if (driver != null) {
            String[] mend = switch (driver.name()) {
                case "hunger"       -> new String[] {"Household money", Icons.COIN};
                case "no doctor"    -> new String[] {"General care", Icons.STETHOSCOPE};
                case "no home"      -> new String[] {"Homes, in Build", Icons.HOMES};
                case "the unburied" -> new String[] {"Death care", Icons.DEATH};
                default             -> new String[] {"Safety", Icons.SAFETY};
            };
            Region push = Kept.region();
            HBox.setHgrow(push, Priority.ALWAYS);
            HBox link = Kept.row(8, PanelPieces.note("the largest part opens where it is mended", Palette.TEXT_MUTED), push,
                    Pieces.doorPill(firstUp(driver.name()) + ": " + mend[0], mend[1], Palette.ACCENT, driver.go()));
            link.setAlignment(Pos.CENTER_LEFT);
            c.getChildren().add(Kept.scope("mend", () -> link));
        }
        return c;
    }

    /** THE FOUR KINDS OF CARE (mockup 4): General care, Childcare, Senior care and Death care as cards, each opening its page. */
    private VBox careGroup(List<CityNeeds.Need> all) {
        List<Node> cards = new ArrayList<>();
        for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR}) {
            cards.add(Kept.scope(care, () -> careCard(careWords(care, all), !careMet(care, all).enough())));
        }
        cards.add(Kept.scope("death", () -> { CareWords w = deathWords(all); return careCard(w, w.warns()); }));
        return Kept.column(8, PanelPieces.groupHead(Icons.STETHOSCOPE, Palette.PEOPLE, "The four kinds of care", careScarceWords(), null),
                PanelPieces.cards(narrow(), 2, cards));
    }

    /**
     * One care as a card (mockup 4): its ring, its icon and name, what it buys with its range and the places under it, and its Build
     * where it is short; a click opens its page.
     */
    VBox careCard(CareWords w, boolean short_) {
        Node ring = ring(w.arc(), w.tone(), PanelPieces.RING, PanelPieces.RING_STROKE, w.ring(), 12);
        javafx.scene.text.TextFlow runs = Kept.of(javafx.scene.text.TextFlow.class, javafx.scene.text.TextFlow::new);
        Kept.set(runs.getChildren(), List.of(textRun(w.buys(), 14, w.warns() ? w.tone() : Palette.TEXT_HEAD, true),
                textRun(w.buysWords() + "  ", Palette.SIZE_BODY, Palette.TEXT_LABEL, false),
                textRun("(" + w.range() + ")", Palette.SIZE_LABEL, Palette.TEXT_MUTED, false)));
        // The Build door is a node of its own scope: a care that is short one month and met the next must not hand its pill's nodes to the name row (the kept page showed a row in a pill's frame).
        return PanelPieces.ringRow(ring, w.icon(), Palette.PEOPLE, w.name(), w.info(), short_ ? Kept.scope("build", () -> buildFor(w.measure())) : null,
                () -> open("Health", w.page()), w.name() + ": click for its page.", runs, PanelPieces.note(w.caption(), Palette.TEXT_LABEL));
    }

    /**
     * THE BILL (mockup 4), the overview's last line: where the money goes, and the door to the books sheet, wide. The care it names is
     * the one the books' own split table gives most (BuildingManager's payroll and upkeep of each kind), its figures the books'.
     */
    private VBox billGroup(List<CityNeeds.Need> all) {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] wages = ui.game.getPopulationManager().getWagesPerType();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        String words;
        if (healthBooksEmpty()) {
            words = healthBooksNothing();
        } else {
            CareType top = null;
            double most = 0;
            for (CareType care : new CareType[] {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR, CareType.BURIAL, CareType.CREMATION}) {
                double cost = bm.getCarePayroll(care, wages, staffing) + bm.getCareUpkeep(care);
                if (cost > most) { top = care; most = cost; }
            }
            boolean living = top == CareType.GENERAL || top == CareType.CHILDCARE || top == CareType.SENIOR;
            words = tightMoney(toDollars(service.getPayroll())) + " wages, " + tightMoney(toDollars(service.getUpkeep())) + " buildings, "
                    + tightMoney(toDollars(service.getFees())) + " back in fees (" + pct(service.getCostRecovery()) + "): " + netPhrase(service.getNetCost()) + "."
                    + (top == null ? "" : " " + top.getLabel() + " takes " + tightMoney(toDollars(most)) + " of it"
                            + (living ? ", at " + careMet(top, all).figure() + " served" : "") + ".");
        }
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_BODY);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.BANKNOTE, Palette.MONEY_OUT, 14), said,
                Pieces.doorPill("The books, wide", Icons.EXPAND, Palette.ACCENT, this::openHealthBooks));
        line.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(6, PanelPieces.groupHead(Icons.BANKNOTE, Palette.MONEY_OUT, "The bill",
                tightMoney(toDollars(-service.getGrossCost())) + " a month", null), card(line));
    }

    /* ------------------------------ general care ------------------------------ */

    private void generalCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        Healthcare service = ui.game.getHealthcare();
        Sickness sickness = ui.game.getSickness();
        PopulationCohorts cohorts = ui.game.getCohorts();
        outbreakLines(page, events);
        CareWords w = careWords(CareType.GENERAL, all);
        page.getChildren().add(Kept.scope("head", () -> healthHead(Icons.STETHOSCOPE, "General care", w.ring(), w.tone(), CityNeeds.SERVED,
                w.caption() + ". " + pct(sickness.getLastRecovery()) + " of the sick get better each month: " + pct(Sickness.RECOVERY_UNTREATED)
                        + " with nobody served, " + pct(sickness.servedRecovery()) + " with everybody.",
                List.of(new Companion("Sick", people(sickness.peopleSick(cohorts)), "this month"),
                        new Companion("Got better", pct(sickness.getLastRecovery()), "a month"),
                        new Companion("Ill two months", people(sickness.peoplePastTwoMonths(cohorts)), "can die of it"),
                        new Companion("Died of it", flowText(sickness.getLastDeaths()), "last month")))));
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(generalAlarms(w, all), "Every post is filled and the money buys what it should.")));
        page.getChildren().add(Kept.scope("cures", () -> healthGroup(Icons.STETHOSCOPE, "What care cures", null, null,
                effectPanel("Get better a month", false, sickness.getLastRecovery(), Sickness.RECOVERY_UNTREATED, sickness.servedRecovery(),
                        false, ServicesScreen::pct, RECOVERY_INFO))));
        page.getChildren().add(Kept.scope("doctor", () -> healthGroup(Icons.POPULATION, "Who gets a doctor", null,
                careInfo(CareType.GENERAL, careMet(CareType.GENERAL, all)), careFunnel(CareType.GENERAL, all, funnelWide()))));
        if (!narrow()) page.getChildren().add(Kept.scope("long", this::longSickGroup));
        page.getChildren().add(Kept.scope("fee", () -> feeFold("general", "fees · " + cash(service.feeNow(CareType.GENERAL)) + " a visit",
                () -> feeLine(CareType.GENERAL, "a visit"))));
        if (narrow()) {
            page.getChildren().add(Kept.scope("wide", () -> PanelPieces.openWide(ui, "The chance of dying by age, and the sick by months ill", null,
                    () -> detailsOpen.add("health:general"))));
        } else {
            page.getChildren().add(details("health:general", "death chances by age, and the sick rate",
                    () -> new Node[] {deathChances(Palette.SIZE_LABEL, new double[] {110, 80, 110, 110}), column(statementLine("The sick rate",
                            String.format("%.1f%%", ui.game.getHealth().getSickRate() * 100)),
                            statementNote(String.format("With nobody covered it is %.0f%%; fully covered it settles near %.0f%%.",
                                    Health.UNTREATED_RATE * 100, Health.WELL_SERVED_RATE * 100)))}));
        }
    }

    /**
     * General care's alarms (mockup 5): the staff and the money, not the places. The empty places are the buildings' capacity less
     * what the staffing fills (the two getters the care funnel prints), mended by a medical school; the money is what the books
     * say general care costs, said where its places outrun the people.
     */
    private List<Node> generalAlarms(CareWords w, List<CityNeeds.Need> all) {
        List<Node> out = new ArrayList<>();
        double empty = w.built() - w.staffed();
        if (empty >= .5) {
            boolean school = !noneStands(t -> "Medical School".equals(t.getName()));
            out.add(Kept.scope("staff", () -> PanelPieces.alarm(Icons.STAFF, Palette.WARN, people(empty), "places stand empty for want of staff",
                    careScarceWords() + (school ? "; more posts filled take more medical school places" : "; the city has no medical school to train more")
                            + ": the Build is the medical school's",
                    PanelPieces.buildFor(() -> ui.buildScreen.openOnBuilding(BuildAdvice.EDUCATION, "Medical School")))));
        }
        BuildingManager bm = ui.game.getBuildingManager();
        double cost = bm.getCarePayroll(CareType.GENERAL, ui.game.getPopulationManager().getWagesPerType(),
                ui.game.getPopulationManager().getJobFillRate()) + bm.getCareUpkeep(CareType.GENERAL);
        if (cost > 0 && w.built() > w.serve()) {
            out.add(Kept.scope("money", () -> PanelPieces.alarm(Icons.BANKNOTE, Palette.MONEY_OUT, tightMoney(toDollars(cost)),
                    "a month on general care, with places to spare",
                    "past 100% served a place buys nothing more; childcare and senior care are at " + careMet(CareType.CHILDCARE, all).figure()
                            + " and " + careMet(CareType.SENIOR, all).figure(),
                    Pieces.doorPill("The books, wide", Icons.EXPAND, Palette.ACCENT, this::openHealthBooks))));
        }
        return out;
    }

    /** One of the long sick's three counts: its figure over its words. */
    private static VBox countCell(String value, String words) {
        return Kept.column(1, figure(value, 16, Palette.TEXT_HEAD), words(words, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
    }

    /** The sick by how long they have been ill, the counts and the bars (Wide's; the panel opens it wide). */
    private VBox longSickGroup() {
        Sickness sickness = ui.game.getSickness();
        PopulationCohorts cohorts = ui.game.getCohorts();
        HBox counts = Kept.row(22, countCell(people(sickness.peopleSick(cohorts)), "sick this month"),
                countCell(people(sickness.peoplePastTwoMonths(cohorts)), "past two months"),
                countCell(flowText(sickness.getLastDeaths()), "died of it last month"));
        CohortBars bars = cohortBars(longSick(), cardWide(), 100, Palette.PEOPLE, Sickness.DEADLY_FROM,
                Palette.PEOPLE_DARK, "can die from here", "under a month", "a year or more", Money::people,
                k -> k == Sickness.RING - 1 ? "ill a year or more" : k == 0 ? "ill under a month" : "ill " + k + (k == 1 ? " month" : " months"));
        return healthGroup(Icons.POPULATION, "The sick, by how long they have been ill", "from two months on, they can die of it", LONG_SICK_INFO, counts, bars);
    }

    /** One effect of childcare or senior care: its name and which way is better, today's figure, and the scale under them. */
    private VBox effectPanel(String label, boolean lowerIsBetter, double now, double atNone, double atAll, boolean log,
                             java.util.function.DoubleFunction<String> written, String whole) {
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox top = Kept.row(8, words(label, Palette.SIZE_BODY, Palette.TEXT_HEAD),
                PanelPieces.note(lowerIsBetter ? "lower is better" : "higher is better", Palette.TEXT_MUTED), push,
                infoLine(written.apply(now) + " now", whole, false, Palette.SIZE_BODY, Palette.TEXT_HEAD, 190));
        top.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(0, top, effectScale("", now, atNone, atAll, log, written, Palette.PEOPLE, 0, null, 0));
    }

    /* ------------------------- childcare and senior care ------------------------- */

    private void livingCarePanel(VBox page, CareType care, List<CityNeeds.Need> all) {
        Healthcare service = ui.game.getHealthcare();
        double c = service.getCoverage(care);
        CareWords w = careWords(care, all);
        CityNeeds.Served met = careMet(care, all);
        boolean child = care == CareType.CHILDCARE;
        double shortBy = shortBy(care, all);
        String who = child ? "children who need one" : "seniors and elders who need one";
        String says = people(w.built()) + " places, " + (w.staffed() >= w.built() - .5 ? "all staffed" : people(w.staffed()) + " staffed") + ", for "
                + people(w.serve()) + " " + who + (met.enough() ? "" : ": short by " + people(shortBy));
        String fee = cash(service.feeNow(care));
        List<Companion> beside = new ArrayList<>();
        if (child) {
            beside.add(new Companion("Infant deaths", times(Healthcare.mortalityFactor(AgeBand.BABY, c, .5, 0)), met.enough() ? Palette.TEXT_HEAD : w.tone(), ""));
            beside.add(new Companion("Babies ill", times(1 + Sickness.EXTRA_SICKNESS * (1 - c)), ""));
            beside.add(new Companion("Births", times(Healthcare.birthFactor(c)), ""));
            beside.add(new Companion("A place's fee", fee, "a month"));
        } else {
            beside.add(new Companion("Senior deaths", times(Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, c)), met.enough() ? Palette.TEXT_HEAD : w.tone(), ""));
            beside.add(new Companion("Homes' draw", String.format("%+.1f%%", (Migration.seniorCarePull(c) - 1) * 100), ""));
        }
        page.getChildren().add(Kept.scope("head", () -> healthHead(w.icon(), care.getLabel(), w.ring(), w.tone(), CityNeeds.SERVED, says, beside)));
        page.getChildren().add(Kept.scope("buys", () -> healthGroup(w.icon(), "What " + care.getLabel().toLowerCase() + " buys",
                "the dot is today; the ends nobody served and everybody", null, buysScales(care, c))));
        page.getChildren().add(Kept.scope("reaches", () -> healthGroup(Icons.POPULATION, "Who it reaches", null, careInfo(care, met),
                careFunnel(care, all, funnelWide()))));
        if (!met.enough()) {
            page.getChildren().add(Kept.scope("short", () -> {
                Region push = Kept.region();
                HBox.setHgrow(push, Priority.ALWAYS);
                HBox row = Kept.row(8, PanelPieces.iconChip("short by " + people(shortBy) + " places", w.tone(), w.icon()), push, buildFor(w.measure()));
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            }));
        }
        page.getChildren().add(Kept.scope("fee", () -> feeFold(care.name(), "fees · " + fee + " a month", () -> feeLine(care, "a month"))));
        if (!narrow()) page.getChildren().add(details("health:" + care.name(), "the places, as a statement", () -> new Node[] {careStatement(care, all)}));
    }

    /** What childcare or senior care buys: each thing drawn from nobody served to everybody, today's dot on it. */
    private VBox buysScales(CareType care, double c) {
        VBox scales = Kept.column(10);
        if (care == CareType.CHILDCARE) {
            scales.getChildren().add(effectPanel("Infant deaths", true, Healthcare.mortalityFactor(AgeBand.BABY, c, .5, 0),
                    Healthcare.mortalityFactor(AgeBand.BABY, 0, .5, 0), Healthcare.mortalityFactor(AgeBand.BABY, 1, .5, 0),
                    true, ServicesScreen::times, INFANT_DEATHS_INFO));
            scales.getChildren().add(effectPanel("How often babies fall ill", true, 1 + Sickness.EXTRA_SICKNESS * (1 - c),
                    1 + Sickness.EXTRA_SICKNESS, 1, false, ServicesScreen::times, BABIES_ILL_INFO));
            scales.getChildren().add(effectPanel("Births", false, Healthcare.birthFactor(c), Healthcare.birthFactor(0),
                    Healthcare.birthFactor(1), false, ServicesScreen::times, BIRTHS_INFO));
        } else {
            scales.getChildren().add(effectPanel("Senior deaths", true, Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, c),
                    Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, 0), Healthcare.mortalityFactor(AgeBand.SENIOR, 0, .5, 1),
                    false, ServicesScreen::times, SENIOR_DEATHS_INFO));
            scales.getChildren().add(effectPanel("Elder deaths", true, Healthcare.mortalityFactor(AgeBand.ELDER, 0, .5, c),
                    Healthcare.mortalityFactor(AgeBand.ELDER, 0, .5, 0), Healthcare.mortalityFactor(AgeBand.ELDER, 0, .5, 1),
                    false, ServicesScreen::times, ELDER_DEATHS_INFO));
            scales.getChildren().add(effectPanel("How often seniors fall ill", true, 1 + Sickness.EXTRA_SICKNESS * (1 - c),
                    1 + Sickness.EXTRA_SICKNESS, 1, false, ServicesScreen::times, SENIORS_ILL_INFO));
            scales.getChildren().add(effectPanel("Lift on the homes' draw", false, Migration.seniorCarePull(c),
                    Migration.seniorCarePull(0), Migration.seniorCarePull(1), false,
                    v -> String.format("%+.1f%%", (v - 1) * 100), PULL_INFO));
        }
        return scales;
    }

    /* ------------------------------- death care ------------------------------- */

    private void deathCarePanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double ovens = bm.getStaffedCareCapacity(CareType.CREMATION, ui.game.getPopulationManager().getJobFillRate());
        double plots = bm.getCareCapacity(CareType.BURIAL);
        double used = service.getPlotsUsed();
        CareWords w = deathWords(all);
        groundLines(page, events);
        deathNotices(page);
        double ratio = service.getDeathCareRatio();
        String says = flowText(service.getDeaths()) + " died this month and " + (ratio >= 1 ? "every one was dealt with" : pct(ratio) + " were dealt with")
                + ": " + flowText(service.getCremations()) + " cremated, " + flowText(service.getBurials()) + " buried"
                + (service.getUnburied() > 0 ? ", " + flowText(service.getUnburied()) + " lying unburied" : "") + ".";
        String ground = groundWords();
        page.getChildren().add(Kept.scope("head", () -> healthHead(Icons.DEATH, "Death care", ground, w.tone(), "the burial ground", says,
                List.of(new Companion("Crematoria", pct(service.getCremationUtilisation()), "used"),
                        new Companion("Funeral fees", tightMoney(toDollars(service.getFuneralFees())), "a month")))));
        List<Part> dead = List.of(Part.of("cremated", service.getCremations(), Palette.PEOPLE),
                Part.of("buried", service.getBurials(), Palette.PEOPLE_LIGHT),
                Part.of("lying unburied", service.getUnburied(), Palette.BUILDING));
        page.getChildren().add(Kept.scope("dead", () -> healthGroup(Icons.URN, "Where the dead went", flowText(service.getDeaths()) + " this month",
                BURIAL_INFO, causeBar(dead, cardWide(), 14, Pieces::flowText))));
        // No staffed oven and nobody cremated is a line, not an empty track.
        boolean none = ovens <= 0 && service.getCremations() <= 0;
        page.getChildren().add(Kept.scope("ground", () -> {
            VBox rows = Kept.column(10, groundRow("Burial plots",
                    supplyBar(0, plots, used, w.warns() ? w.tone() : Palette.PEOPLE, null, null, people(used) + " plots used of " + people(plots), cardWide(), 8),
                    people(plots), people(Healthcare.plotsRemaining(plots, used)) + " free · " + flowText(service.getBurials()) + " buried a month · "
                            + pct(service.getPlotUtilisation()) + " full", w.warns() ? Kept.scope("build", () -> buildFor(w.measure())) : null));
            rows.getChildren().add(Kept.scope(none ? "no crematoria" : "crematoria", () -> none
                    ? PanelPieces.note("No crematorium is staffed, and nobody was cremated this month.", Palette.TEXT_LABEL)
                    : groundRow("Crematoria", supplyBar(0, ovens, service.getCremations(), Palette.PEOPLE, null, null,
                            flowText(service.getCremations()) + " cremated of " + people(ovens) + " the staffed ovens take", cardWide(), 8),
                            pct(service.getCremationUtilisation()), flowText(service.getCremations()) + " of " + people(ovens), null)));
            return healthGroup(Icons.LAND, "The ground and the crematoria", null, PLOTS_INFO, rows);
        }));
        page.getChildren().add(Kept.scope("fee", () -> feeFold("death", "fees · a burial " + cash(service.feeNow(CareType.BURIAL))
                + " · a cremation " + cash(service.feeNow(CareType.CREMATION)), this::deathFeeLine)));
        if (!narrow()) page.getChildren().add(details("health:death", "the dead and the ground, as a statement", () -> new Node[] {deathStatement()}));
    }

    /**
     * What people die of, in the panel (UX9): the causes with a death in the last twelve months and their counts, the
     * largest first, and what the table is; the table itself is Wide's. The era is never empty: today's causes always belong (MED2).
     */
    VBox causesOfDeathLine() {
        CausesOfDeath causes = ui.game.getCausesOfDeath();
        List<CausesOfDeath.Cause> era = causes.belonging(ui.game.getMonth());
        StringBuilder said = new StringBuilder();
        for (CausesOfDeath.Cause c : causes.killers()) {
            if (said.length() > 0) said.append(" · ");
            said.append(c.label()).append(' ').append(flowText(causes.getYearDeaths(c)));
        }
        String line = said.length() == 0 ? "Nobody died of them in the last twelve months." : said.toString();
        String table = era.size() + (era.size() == 1 ? " cause" : " causes") + " in a table of " + CAUSES_WIDTHS.length + " columns"
                + (tbSickShown() ? " · sick of TB a year or more: " + people(causes.getTbSick()) : "");
        return card(PanelPieces.openWide(ui, line, table));
    }

    /* =====================================================================
       THE BOOKS' LINES in the panel's width, and the one voice on a full cemetery
       ===================================================================== */

    /** The ground has no plot free: a burial ground stands and every plot in it is taken (groundWords()' "full"). */
    boolean groundFull() {
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        return plots > 0 && Healthcare.plotsRemaining(plots, ui.game.getHealthcare().getPlotsUsed()) < .5;
    }

    /**
     * A full ground's colour: a warning while the city deals with all of its dead (the ovens take them), NEEDS YOU's own step
     * in the month it counts the plots' months left (the last plot's), and red while somebody is lying unburied.
     */
    String groundFullTone() {
        Healthcare service = ui.game.getHealthcare();
        double plots = ui.game.getBuildingManager().getCareCapacity(CareType.BURIAL);
        return BuildScreen.verdict(service.getDeathCareRatio() < 1 ? 2
                : Math.max(1, CityNeeds.level(service.monthsOfPlotsLeft(plots), CityNeeds.PLOTS_YELLOW, CityNeeds.PLOTS_RED, false)));
    }

    /** Death care is filling up: the ovens near full, whatever the ground, or the ground running out while a plot is free (with none, the full ground's own notice says it). */
    boolean deathCareFilling() {
        Healthcare service = ui.game.getHealthcare();
        return service.isStrained() && (service.getCremationUtilisation() >= Healthcare.STRAINED || !groundFull());
    }

    /** What a ground with no plot free says under its figure and beside its ring. */
    static final String GROUND_FULL_WORDS = "every plot is taken";

    /** What the wide page says where the diseases of 1900 are down to today's level, and which of them still kill (MED2). */
    static final String DISEASES_GONE = diseasesDownWords();

    /* the words of DISEASES_GONE from the model: the causes of 1900 that today's base still names */
    private static String diseasesDownWords() {
        List<String> still = new ArrayList<>();
        for (CausesOfDeath.Cause c : CausesOfDeath.of1900StillKilling()) still.add(c.label());
        if (still.isEmpty()) return "The diseases of 1900 are gone.";
        int n = still.size();
        String list = n == 1 ? still.get(0) : String.join(", ", still.subList(0, n - 1)) + " and " + still.get(n - 1);
        return "The diseases of 1900 are down to today's level; of them, " + list + (n == 1 ? " still kills." : " still kill.");
    }

    /** The columns of the causes' table: its widths. */
    private static final double[] CAUSES_WIDTHS = {300, 64, 150, 215};

    /** Health's books with nothing in them: nothing is spent and nothing comes back (UX9). */
    boolean healthBooksEmpty() {
        Healthcare service = ui.game.getHealthcare();
        return service.getGrossCost() <= 0 && service.getFees() <= 0;
    }

    /** ...and the one line it is: that nothing stands, or, where something does, that its month cost nothing. */
    String healthBooksNothing() { return noCareStands() ? HEALTH_BOOKS_NOTHING : HEALTH_BOOKS_NOT_RUN; }

    /** No care building of any kind stands (the founding's own plots are no building). */
    boolean noCareStands() { return noneStands(t -> t.getCare() != CareType.NONE); }

    /** No building of these stands. */
    private boolean noneStands(java.util.function.Predicate<BuildingsTemplate> which) {
        for (BuildingsStacks stack : ui.game.getBuildingManager().getStacksView()) {
            if (stack.getQuantity() > 0 && which.test(stack.getBuilding())) return false;
        }
        return true;
    }

    static final String HEALTH_BOOKS_NOTHING = "No care building stands; nothing is spent.",
            HEALTH_BOOKS_NOT_RUN = "Nothing was spent on care this month, and no fee came back.";

    /* =====================================================================
       EDUCATION: THE FACTS THE PAGES ASK (UX9, 2026-12-01)

       What a stage, a course or a school is worth saying of: whether no school
       stands, whether a stage is short, whether a school is built, who would
       come to it, the one served ring. The pages are drawn from them in
       EDUCATION IN BOTH FORMS (UX20), below. A city with no school standing
       says so in one line, where the pages would draw charts of zeros.
       ===================================================================== */

    /** What the first figure's note says of a city with no school of any kind (the Alerts' SCHOOLS and COLLEGES marks are on the tab). */
    static final String NO_SCHOOL = "no school stands";

    /** The three stages a child passes through, in order. */
    private static final EducationType[] STAGES = {EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH};

    /** Whether no school of any kind stands: not one seat built for any course. */
    boolean noSchoolStands() { return sum(ui.game.getBuildingManager().getBuiltEducationPlaces()) <= 0; }

    /** The places of the founding schools (EDU2), every course of them: they were there before the city and cost it nothing. */
    double foundingSeats() {
        double seats = 0;
        for (EducationType t : EducationType.values()) seats += ui.game.getBuildingManager().foundingPlaces(t);
        return seats;
    }

    /** Whether the founding schools' are all the places there are: the city has built no school of its own. */
    boolean onlyFoundingSchools() { return !noSchoolStands() && sum(ui.game.getBuildingManager().getBuiltEducationPlaces()) <= foundingSeats(); }

    /** Whether no stage of the basic ladder has a seat built. */
    boolean noBasicStands() {
        double[] built = ui.game.getBuildingManager().getBuiltEducationPlaces();
        for (EducationType t : STAGES) if (built[t.ordinal()] > 0) return false;
        return true;
    }

    /** Whether a stage of the ladder is short: the narrowest stage's coverage (Education.basicCoverage()) is under all of it. */
    boolean basicShort() { return ui.game.getEducation().basicCoverage() < 1; }

    /** "held up by elementary", said only while a stage is short; null while every stage is served. */
    String heldUpBy() {
        return basicShort() ? "held up by " + ui.game.getEducation().basicBottleneck().getLabel().toLowerCase() : null;
    }

    /** The ladder page's one line where no stage has a seat. */
    String noLadderWords() {
        return noSchoolStands() ? "No school stands: no child is taught." : "No school for the children stands: no child is taught.";
    }

    /** Whether a school of this kind is not built at all: no seat, nobody in class (gate()'s "built"). */
    boolean unbuilt(EducationType t) { return gate(t).binding().equals("built"); }

    /** The fewest people who would come to a school for it to be worth a button to build it: half a person, which people() writes as one. */
    private static final double WOULD_COME_LEAST = .5;

    /** Whether anybody would come to a school of this kind built today (CityNeeds.wouldCome()). */
    boolean wouldAnyoneCome(EducationType t) { return CityNeeds.wouldCome(ui.game, t) >= WOULD_COME_LEAST; }

    /**
     * "156 openings for graduates": what a school's graduates would fill (CityNeeds.hires(): the vacancies plus the holders leaving during the
     * course). Never "posts": that is the ladder's and People > Work's word, a different figure (UX20).
     */
    String postsWords(EducationType t) {
        double openings = CityNeeds.hires(ui.game, t, 1);
        return people(openings) + (Math.round(openings) == 1 ? " opening for graduates" : " openings for graduates");
    }

    /** What the two gauges are, said once where a page has several courses (the Professions), and at the foot of a course not built. */
    static final String GAUGES_WORDS = "The wage return and who can afford it read off live wages, so they answer the question "
            + "before the money is spent: a school built where neither is above zero teaches nobody.";

    /** What a course page says first where nobody would come: the school would teach nobody. */
    static final String NOBODY_WOULD_COME = "Nobody would come, at today's wages and tuition: a school built now would teach nobody.";

    /** A school's served ring as the panel reads it (UX9): its figure, how much of the ring is drawn, its tone. */
    record ServedRing(String figure, double arc, String tone) { }

    /** The one served reading of a school, as NEEDS YOU's row and Build's ring show it: seats over who would come, a stage's coverage. */
    ServedRing servedRing(EducationType t, List<CityNeeds.Need> all) {
        CityNeeds.Served v = BuildAdvice.shown(ui.game, BuildAdvice.Measure.school(t), all);
        return new ServedRing(CityNeeds.servedPct(v.share()), v.arc(), BuildScreen.servedTone(v));
    }

    /* =====================================================================
       EDUCATION IN BOTH FORMS (UX20, B2; mockup 6)

       Three pages for the panel and for Wide, one drawing: Overview (the head is the basic ladder, the alarms
       with their mends, the ladder in short, what would come to the schools above it, and the bill as the last
       line), Schools (the basic ladder as steps, a ring each, the narrowest in its verdict, each step's own
       seat price and who pays it) and After school (the qualification ladder that was Policy > Wages > The
       ladder, with College, University and the professions on it, each not built with its Build). The panel
       draws them at PanelPieces.CARD_WIDE and Wide with its bars filling the page. Every node goes through
       Kept, every figure through a public getter.

       Education has no Books tab: the bill is the overview's last line, and "The books, wide" opens today's
       sheet (educationBooksPage, kept as it was but for its labels, which now follow the sign) in Wide, by that
       door only (openEducationBooks()).
       ===================================================================== */

    /** Education's pages after the overview (UX20): the basic ladder as steps, and the qualification ladder with the schools above it. */
    static final String SCHOOLS = "Schools", AFTER_SCHOOL = "After school";

    /** Which stage of an adult's working life the qualification ladder is struck for: kept across a month, as the page's switch left it (it was Policy's). */
    private AdultStage schoolingStage = AdultStage.YOUNG;

    /** Where a page of Education that is gone now has gone (UX20): any door that still says one of the old names opens its new home. */
    static String homeOf(String area, String page) {
        if (page == null) return page;
        // Safety is one page now (UX20): Police and Prisons are its overview.
        if ("Safety".equals(area)) return "Police".equals(page) || "Prisons".equals(page) ? OVERVIEW : page;
        if (!"Education".equals(area)) return page;
        return switch (page) {
            case "Basic ladder" -> SCHOOLS;
            case "College", "University", "Professions" -> AFTER_SCHOOL;
            default -> page;
        };
    }

    /** One of Education's pages in either form (UX20): its events, its head and alarms, its groups. */
    void educationPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        if (educationNotRunYet()) {
            page.getChildren().add(Kept.scope("not run", () -> eventLine("Nothing measured yet: advance a month and this fills in.",
                    "This city was loaded and no month has run since. Coverage, enrolment and the bill are worked out when a month runs.",
                    Palette.WARN)));
        }
        switch (servicePage) {
            case SCHOOLS      -> schoolsPanel(page, all, events);
            case AFTER_SCHOOL -> afterSchoolPanel(page, all, events);
            case BOOKS        -> { if (narrow()) figuresRow(page, all); educationBooksPage(page); }
            default           -> educationOverviewPanel(page, all, events);
        }
    }

    /**
     * The door to the Education books sheet (UX20): Education has no Books tab, so the sheet is reached from the bill's line and opens
     * wide, with every line it has. In Wide already, the sheet is drawn in place.
     */
    void openEducationBooks() {
        serviceArea = "Education";
        servicePage = BOOKS;
        atTop = true;
        ui.innerScrollAt.remove("showServicesStatsMenu:body");
        if (narrow() && ui.frame != null) ui.frame.widen(true);
        else showServicesStatsMenu();
    }

    /** The stage the ladder is held up by (the narrowest), or null while every stage is served. */
    private EducationType heldStage() { return basicShort() ? ui.game.getEducation().basicBottleneck() : null; }

    /** The places of one stage that are staffed: what the month teaches in. */
    private double staffedSeats(EducationType stage) {
        return ui.game.getBuildingManager().getStaffedEducationPlaces(ui.game.getPopulationManager().getJobFillRate())[stage.ordinal()];
    }

    /** Who a stage has to teach (BuildAdvice's demand for it). */
    private double toTeach(EducationType stage) {
        return BuildAdvice.supplyDemand(ui.game, BuildAdvice.Measure.school(stage), java.util.Map.of())[1];
    }

    /** "1 seat", "3 seats". */
    private static String seatsWords(double seats) { return people(seats) + (Math.round(seats) == 1 ? " seat" : " seats"); }

    /** A signed sum of money: "+$360k" where it comes in, its own minus where it goes out. */
    private static String plus(double dollars) { return (dollars > 0 ? "+" : "") + tightMoney(dollars); }

    /** What the head says under its figure: where the ladder is held up and what that means for the children. */
    private String ladderSentence() {
        Education schools = ui.game.getEducation();
        if (noBasicStands()) return noLadderWords();
        EducationType held = heldStage();
        if (held == null) return "Every stage has a seat for every child. The ladder is as wide as its narrowest stage.";
        return firstUp(held.getLabel()) + (staffedSeats(held) <= 0 ? " has no seat for any of its " + people(toTeach(held)) + "."
                : " teaches " + people(schools.getEnrolled(held)) + " of its " + people(toTeach(held)) + ".")
                + " The ladder is as wide as its narrowest stage" + (schools.basicCoverage() <= 0 ? ": no child leaves with a diploma." : ".");
    }

    /** The overview's head (mockup 6): the basic ladder served, and why, with the diplomas, the adults in class, the licences and the tuition in. */
    private VBox educationHead(List<CityNeeds.Need> all) {
        Education schools = ui.game.getEducation();
        double basic = schools.basicCoverage();
        String tone = noSchoolStands() ? Palette.BAD : BuildScreen.servedTone(CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, basic));
        double diplomas = schools.getNewDiplomas();
        boolean struck = Double.isFinite(diplomas);
        List<Companion> beside = new ArrayList<>();
        beside.add(new Companion("Diplomas", struck ? flowText(diplomas) : "—",
                struck && basicShort() && diplomas < WOULD_COME_LEAST ? Palette.BAD : Palette.TEXT_HEAD, struck ? "this month" : "not recorded yet"));
        beside.add(new Companion("Adults in class", people(sum(schools.getStudying())), "out of the workforce"));
        beside.add(new Companion("New licences", struck ? flowText(sum(schools.getLicences())) : "—", struck ? "this month" : "not recorded yet"));
        beside.add(new Companion("Tuition in", plus(toDollars(schools.getFees())), Palette.MONEY, "a month"));
        return healthHead(Icons.SCHOOLHOUSE, "The basic ladder", CityNeeds.servedPct(basic), tone, CityNeeds.SERVED, ladderSentence(), beside);
    }

    /* ------------------------------ the alarms ------------------------------ */

    /** The overview's alarms (mockup 6): the stage that holds the ladder up, with its Build, then the diploma-holders with no college or university to take them. */
    private List<Node> educationAlarms(List<CityNeeds.Need> all, boolean withAfter) {
        List<Node> out = new ArrayList<>();
        EducationType held = heldStage();
        if (held != null) {
            ServedRing r = servedRing(held, all);
            if (Palette.BAD.equals(r.tone()) || Palette.WARN.equals(r.tone())) out.add(Kept.scope("short", () -> ladderAlarm(held, r)));
        }
        if (withAfter && !waitingCourses().isEmpty()) out.add(Kept.scope("after", this::afterSchoolAlarm));
        return out;
    }

    /** The narrowest stage as an alarm: its staffed seats against who it has to teach, what the other stages teach, and its Build. */
    private HBox ladderAlarm(EducationType stage, ServedRing r) {
        Education schools = ui.game.getEducation();
        StringBuilder why = new StringBuilder();
        for (EducationType t : STAGES) {
            if (t == stage) continue;
            if (why.length() > 0) why.append(", ");
            why.append(t.getLabel().toLowerCase()).append(" teaches ").append(people(schools.getEnrolled(t))).append(" of its ").append(people(toTeach(t)));
        }
        return PanelPieces.alarm(Icons.ofSchool(stage), r.tone(), seatsWords(staffedSeats(stage)),
                "in " + stage.getLabel().toLowerCase() + ", for " + people(toTeach(stage)) + (stage == EducationType.HIGH ? " teenagers" : " children"),
                why.toString(), buildFor(BuildAdvice.Measure.school(stage)));
    }

    /** The courses above the ladder that stand unbuilt while somebody would come to them, the most wanted first: college and university. */
    private List<EducationType> waitingCourses() {
        List<EducationType> out = new ArrayList<>();
        for (EducationType t : new EducationType[] {EducationType.COLLEGE, EducationType.UNIVERSITY}) {
            if (unbuilt(t) && wouldAnyoneCome(t)) out.add(t);
        }
        out.sort((a, b) -> Double.compare(CityNeeds.wouldCome(ui.game, b), CityNeeds.wouldCome(ui.game, a)));
        return out;
    }

    /** The diploma-holders with no college or university to go on to, and how many would go, at today's wages and tuition. */
    private HBox afterSchoolAlarm() {
        double holders = ui.game.getEducation().eligibleFor(EducationType.COLLEGE, ui.game.getPopulationManager());
        boolean noCollege = unbuilt(EducationType.COLLEGE), noUniversity = unbuilt(EducationType.UNIVERSITY);
        StringBuilder why = new StringBuilder();
        for (EducationType t : waitingCourses()) {
            boolean first = why.length() == 0;
            why.append(first ? "" : " and ").append(people(CityNeeds.wouldCome(ui.game, t)))
                    .append(first ? " would go on to a " : " to a ").append(t.getLabel().toLowerCase());
        }
        return PanelPieces.alarm(Icons.CAP_CROSS, Palette.WARN, people(holders),
                (Math.round(holders) == 1 ? "diploma-holder" : "diploma-holders") + " and no "
                        + (noCollege && noUniversity ? "college or university" : noCollege ? "college" : "university"),
                why + ", at today's wages and tuition",
                pageDoor("After school", Icons.CAP_CROSS, "Education", AFTER_SCHOOL));
    }

    /* ------------------------------ the ladder ------------------------------ */

    /** A step's colours: its own verdict while it is the narrowest (red where it is red), the raised card otherwise. */
    private static String stepStyle(boolean narrowest, String tone) {
        boolean red = Palette.BAD.equals(tone);
        return "-fx-padding: 8 6 8 6; " + (narrowest
                ? Palette.block(red ? Palette.ALERT_GROUND : tint(tone, .12), red ? Palette.ALERT_EDGE : tint(tone, .55))
                : Palette.block(Palette.RAISED, Palette.EDGE));
    }

    /**
     * One step of the basic ladder (mockup 6): its ring, its icon and name, who it teaches and out of how many, and under them its own
     * seat's price a month and who pays it: the household's share and the city's, the subsidy dial (Education.feeFor() of THIS step,
     * outOfPocket() and getTuitionSubsidy(): the high school's price was every step's until UX20).
     */
    private VBox ladderStep(EducationType stage, List<CityNeeds.Need> all, boolean door) {
        Education schools = ui.game.getEducation();
        ServedRing r = servedRing(stage, all);
        boolean narrowest = stage == heldStage();
        Label name = Kept.label(stage.getLabel());
        name.setStyle(Palette.strong(Palette.SIZE_BODY, narrowest ? r.tone() : Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        name.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        HBox title = Kept.row(5, Pieces.icon(Icons.ofSchool(stage), narrowest ? r.tone() : Palette.PEOPLE, 13), name);
        title.setAlignment(Pos.CENTER);
        double seats = staffedSeats(stage);
        VBox box = Kept.column(3, Pieces.ring(r.arc(), r.tone(), 44, 4, r.figure(), 11), title,
                centred(PanelPieces.note(seats <= 0 ? "no seats" : "taught " + people(schools.getEnrolled(stage)), narrowest ? r.tone() : Palette.TEXT_LABEL)),
                centred(PanelPieces.note("of " + people(toTeach(stage)), Palette.TEXT_MUTED)),
                Kept.scope("price", () -> {
                    VBox price = Kept.column(1,
                            figureCentred(cash(schools.feeFor(stage)), Palette.SIZE_BODY, Palette.TEXT_HEAD),
                            centred(PanelPieces.note("a seat, a month", Palette.TEXT_MUTED)),
                            centred(PanelPieces.note("the household pays " + cash(schools.outOfPocket(stage)), Palette.TEXT_MUTED)),
                            centred(PanelPieces.note("the city pays " + pct(schools.getTuitionSubsidy()), Palette.TEXT_MUTED)));
                    price.setAlignment(Pos.TOP_CENTER);
                    return price;
                }));
        box.setAlignment(Pos.TOP_CENTER);
        box.setMinWidth(0);
        box.setPrefWidth(100);
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setStyle(stepStyle(narrowest, r.tone()) + (door ? " -fx-cursor: hand;" : ""));
        if (door) Kept.give(box.onMouseClickedProperty(), e -> open("Education", SCHOOLS));
        Kept.tip(box, stage.getLabel() + (door ? ": click for the stage by stage page." : ""), 260);
        return box;
    }

    /** A label's words centred under a ring. */
    private static Label centred(Label l) {
        l.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        l.setAlignment(Pos.CENTER);
        l.setMinWidth(0);
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    /** A figure that is never cut, centred over what it stands on. */
    private static Label figureCentred(String text, double size, String tone) {
        Label l = figure(text, size, tone);
        l.setMaxWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /** The ladder's end as a step (mockup 6): the diplomas the school leavers took this month, or "not recorded yet" after a load. */
    private VBox diplomaStep() {
        double d = ui.game.getEducation().getNewDiplomas();
        Label name = Kept.label("Diplomas");
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox title = Kept.row(5, Pieces.icon(Icons.ARRIVE, Palette.PEOPLE, 13), name);
        title.setAlignment(Pos.CENTER);
        HBox said = Kept.row(4, centred(PanelPieces.note(Double.isFinite(d) ? "this month" : "not recorded yet", Palette.TEXT_MUTED)),
                Kept.scope("info", () -> Pieces.infoButton(DIPLOMA_INFO, false)));
        said.setAlignment(Pos.CENTER);
        VBox box = Kept.column(4, figureCentred(Double.isFinite(d) ? flowText(d) : "—", 18, Palette.TEXT_HEAD), title, said,
                centred(PanelPieces.note("from the leavers", Palette.TEXT_MUTED)));
        box.setAlignment(Pos.TOP_CENTER);
        box.setMinWidth(0);
        box.setPrefWidth(104);
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setStyle("-fx-padding: 8 6 8 6;");
        return box;
    }

    /** The chevron between two steps (Icons.RIGHT), centred on the height of the steps. */
    private static VBox between() {
        VBox arrow = Kept.column(0, Pieces.icon(Icons.RIGHT, Palette.TEXT_MUTED, 14));
        arrow.setAlignment(Pos.CENTER);
        arrow.setMinWidth(Region.USE_PREF_SIZE);
        return arrow;
    }

    /** The seat share, said once with its door: the subsidy is one dial for every course, and its one home is Policy > Promises. */
    private HBox subsidyLine(String words) {
        Education schools = ui.game.getEducation();
        Label said = words(words.replace("%s", pct(schools.getTuitionSubsidy())), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.SLIDERS, Palette.MONEY_OUT, 14), said, Kept.scope("info", () -> Pieces.infoButton(SUBSIDY_INFO, false)),
                Pieces.doorPill("Policy › Promises", Icons.POLICY, Palette.ACCENT, () -> {
                    ui.policyScreen.policyArea = "Promises";
                    ui.policyScreen.policyPage = "Schools";
                    ui.policyScreen.dropProposal();
                    ui.policyScreen.showPolicyMenu();
                }));
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /** What the subsidy is, as the seat's price line said it: one dial, and what its ends do. */
    static final String SUBSIDY_INFO = "The subsidy is one dial for every course in the city, on the Policy screen, beside the price of a place, "
            + "the grant and the loan's rate. At nothing, only the top pay tiers attend; at everything, education becomes one of the largest "
            + "lines on the budget.";

    /** The ladder as a group (mockup 6): the three stages and the diplomas as steps with a chevron between, the seat share under them; a ladder with no seat is one line. */
    private VBox ladderGroup(List<CityNeeds.Need> all, boolean onSchools) {
        List<Node> body = new ArrayList<>();
        if (noBasicStands()) {
            body.add(Kept.scope("none", () -> PanelPieces.sentence(noLadderWords(), Palette.BAD)));
        } else {
            body.add(Kept.scope("steps", () -> {
                HBox strip = Kept.row(2);
                strip.setAlignment(Pos.TOP_CENTER);
                for (EducationType stage : STAGES) {
                    strip.getChildren().add(Kept.scope(stage, () -> ladderStep(stage, all, !onSchools)));
                    strip.getChildren().add(Kept.scope("then " + stage, ServicesScreen::between));
                }
                strip.getChildren().add(Kept.scope("diplomas", this::diplomaStep));
                return strip;
            }));
        }
        body.add(Kept.scope("subsidy", () -> subsidyLine("A seat is billed at its own step's price: the city pays %s of it, and the household the rest.")));
        return healthGroup(Icons.SCHOOLHOUSE, "The ladder", "every child, elementary to high school", LADDER_INFO, body.toArray(new Node[0]));
    }

    /** The stages one by one (the Schools page): the ring, the stage's name with its Build, its seats against who it has to teach, and what is in class. */
    private VBox stagesGroup(List<CityNeeds.Need> all) {
        List<Node> rows = new ArrayList<>();
        for (EducationType stage : STAGES) rows.add(Kept.scope(stage, () -> stageDetail(stage, all)));
        return healthGroup(Icons.BACKPACK, "Seats, stage by stage", heldUpBy(), null, rows.toArray(new Node[0]));
    }

    /** One stage's seats: its ring, its name with "Build for it", its bar at the width beside the ring, its figures. */
    private HBox stageDetail(EducationType stage, List<CityNeeds.Need> all) {
        Education schools = ui.game.getEducation();
        double staffed = staffedSeats(stage);
        double built = ui.game.getBuildingManager().getBuiltEducationPlaces()[stage.ordinal()];
        double need = toTeach(stage);
        ServedRing r = servedRing(stage, all);
        Label name = Kept.label(stage.getLabel());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        name.setMinWidth(0);
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox head = Kept.row(7, Pieces.icon(Icons.ofSchool(stage), Palette.PEOPLE, 14), name, push, buildFor(BuildAdvice.Measure.school(stage)));
        head.setAlignment(Pos.CENTER_LEFT);
        SegmentBar bar = supplyBar(need, built, staffed, Palette.PEOPLE, "to teach",
                List.of(new Tick(schools.getEnrolled(stage), Palette.PEOPLE_LIGHT, 2, null, "in class")), null, narrow() ? PanelPieces.BESIDE_RING : 0, 8);
        return PanelPieces.beside(PanelPieces.ring(r.arc(), r.tone(), r.figure()), head, bar,
                PanelPieces.note(people(built) + " seats · " + people(staffed) + " staffed · " + people(schools.getEnrolled(stage)) + " in class · "
                        + people(need) + " to teach" + (stage == heldStage() ? " · the narrowest stage" : ""), Palette.TEXT_LABEL));
    }

    /* ------------------------------ the schools above the ladder ------------------------------ */

    /** The courses above the ladder, built or not, as a count: (built, all). */
    private int[] coursesBuilt() {
        int built = 0, all = 0;
        for (EducationType t : EducationType.values()) {
            if (!t.isAdult()) continue;
            all++;
            if (!unbuilt(t)) built++;
        }
        return new int[] {built, all};
    }

    /** "4 years", "1 year": a course's length (EducationType.months()). */
    private static String yearsWords(EducationType t) {
        double years = t.months() / 12.0;
        return String.format("%.0f", years) + (Math.round(years) == 1 ? " year" : " years");
    }

    /** The overview's group of the schools above the ladder not built (mockup 6): ranked by who would come, each with its Build; the rest in one line. */
    private VBox wouldComeGroup(List<CityNeeds.Need> all) {
        List<EducationType> unbuilt = new ArrayList<>();
        for (EducationType t : EducationType.values()) if (t.isAdult() && unbuilt(t)) unbuilt.add(t);
        unbuilt.sort((a, b) -> Double.compare(CityNeeds.wouldCome(ui.game, b), CityNeeds.wouldCome(ui.game, a)));
        int[] built = coursesBuilt();
        List<Node> body = new ArrayList<>();
        double most = unbuilt.isEmpty() ? 1 : Math.max(1, CityNeeds.wouldCome(ui.game, unbuilt.get(0)));
        StringBuilder rest = new StringBuilder();
        int rows = 0;
        for (EducationType t : unbuilt) {
            if (wouldAnyoneCome(t) && rows < WOULD_COME_ROWS) {
                rows++;
                body.add(Kept.scope(t, () -> wouldComeRow(t, most)));
            } else {
                rest.append(rest.length() == 0 ? "" : ", ").append(t.getLabel()).append(' ').append(wouldAnyoneCome(t) ? people(CityNeeds.wouldCome(ui.game, t)) : "nobody");
            }
        }
        String words = unbuilt.isEmpty() ? "Every school above the ladder is built: what each pays back is on After school."
                : rest.length() == 0 ? "What each school pays back, once the course is paid for." : rest + ": what each pays back.";
        body.add(Kept.scope("rest", () -> {
            Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_LABEL);
            HBox.setHgrow(said, Priority.ALWAYS);
            said.setMinWidth(0);
            HBox line = Kept.row(10, Pieces.icon(Icons.BRIEFCASE, Palette.TEXT_LABEL, 14), said, pageDoor("After school", Icons.CAP_CROSS, "Education", AFTER_SCHOOL));
            line.setAlignment(Pos.CENTER_LEFT);
            return line;
        }));
        return healthGroup(Icons.CAP_CROSS, "After school: what would come, if built", built[0] == 0 ? "none built" : built[0] + " of " + built[1] + " built",
                PROFESSIONS_INFO, body.toArray(new Node[0]));
    }

    /** The most rows the overview's group draws: the rest are one line. */
    static final int WOULD_COME_ROWS = 4;

    /** One school not built as a row (mockup 6): its icon, name and length, a bar of who would come against the most wanted, the figure, and its Build. */
    private HBox wouldComeRow(EducationType t, double most) {
        double come = CityNeeds.wouldCome(ui.game, t);
        boolean comes = wouldAnyoneCome(t);
        Label name = Kept.label(t.getLabel());
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinHeight(Region.USE_PREF_SIZE);
        name.setMinWidth(0);
        VBox who = Kept.column(1, name, PanelPieces.note(yearsWords(t), Palette.TEXT_MUTED));
        who.setMinWidth(narrow() ? 112 : 170);
        who.setPrefWidth(narrow() ? 112 : 170);
        who.setMaxWidth(narrow() ? 112 : 170);
        SegmentBar track = segmentBar(List.of(Segment.of(come, Palette.PEOPLE)), most, List.of(), 0, 8);
        HBox.setHgrow(track, Priority.ALWAYS);
        VBox num = Kept.column(0, figure(comes ? people(come) : "nobody", Palette.SIZE_SECTION, comes ? Palette.TEXT_HEAD : Palette.TEXT_MUTED),
                PanelPieces.note("would come", Palette.TEXT_MUTED));
        num.setAlignment(Pos.CENTER_RIGHT);
        num.setMinWidth(narrow() ? 64 : 90);
        HBox row = Kept.row(10, Pieces.icon(Icons.ofSchool(t), Palette.PEOPLE, 14), who, track, num);
        if (comes) row.getChildren().add(Kept.scope("door", () -> buildFor(BuildAdvice.Measure.school(t))));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ------------------------------ the money ------------------------------ */

    /** The net as a phrase worded by its sign (UX20: the tile and the books printed -getNetCost() under a cost label, so a surplus stood under "cost"). */
    private static String netPhrase(double net) {
        double dollars = toDollars(net);
        return dollars >= 1 ? "net cost " + tightMoney(dollars) + " a month" : dollars <= -1 ? "net surplus " + tightMoney(-dollars) + " a month" : "net nothing a month";
    }

    /**
     * THE MONEY (mockup 6), the overview's last line: the bill (the teachers' wages and the buildings, Education.getGrossCost()), the
     * tuition in (the households', getFees()) and the net, worded surplus or cost by its sign; where the schools cost nothing (the founding
     * schools alone) it says that, and the tuition billed and what the city forgave. The door is "The books, wide".
     */
    private VBox educationBillGroup() {
        Education schools = ui.game.getEducation();
        double net = schools.getNetCost();
        String words;
        if (educationBooksEmpty()) {
            words = noSchoolStands() ? EDUCATION_BOOKS_NOTHING : onlyFoundingSchools() ? EDUCATION_BOOKS_FOUNDING : EDUCATION_BOOKS_NOT_RUN;
        } else if (schools.getGrossCost() <= 0) {
            words = "The founding schools cost nothing. Tuition billed " + tightMoney(toDollars(schools.billedAt(schools::getTuitionScaleOf)))
                    + ": households paid " + tightMoney(toDollars(schools.getFees())) + ", the city forgave " + tightMoney(toDollars(schools.getSubsidy())) + ".";
        } else {
            words = "The bill " + tightMoney(toDollars(schools.getGrossCost())) + ": teachers " + tightMoney(toDollars(schools.getPayroll()))
                    + ", buildings " + tightMoney(toDollars(schools.getUpkeep())) + ". Tuition in " + tightMoney(toDollars(schools.getFees()))
                    + " (the city forgave " + tightMoney(toDollars(schools.getSubsidy())) + " of the tuition billed): " + netPhrase(net) + ".";
        }
        Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_BODY);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.COIN, net > 0 ? Palette.MONEY_OUT : Palette.MONEY, 14), said,
                Pieces.doorPill("The books, wide", Icons.EXPAND, Palette.ACCENT, this::openEducationBooks));
        line.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(6, PanelPieces.groupHead(Icons.BANKNOTE, net > 0 ? Palette.MONEY_OUT : Palette.MONEY, "The money",
                educationBooksEmpty() ? null : plus(toDollars(-net)) + " a month", null), card(line));
    }

    /* ------------------------------ the pages ------------------------------ */

    /** Education's overview (mockup 6): its events, the head, the alarms with their mends, the ladder in short, what would come above it, and the bill. */
    private void educationOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Education", events);
        page.getChildren().add(Kept.scope("head", () -> educationHead(all)));
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(educationAlarms(all, true), "Every stage has a seat, and no diploma-holder waits for a college.")));
        page.getChildren().add(Kept.scope("ladder", () -> ladderGroup(all, false)));
        page.getChildren().add(Kept.scope("after", () -> wouldComeGroup(all)));
        page.getChildren().add(Kept.scope("bill", this::educationBillGroup));
    }

    /** The Schools page: the basic ladder as steps, each stage's seats, and the ladder as a table behind its fold. */
    private void schoolsPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        Education schools = ui.game.getEducation();
        eventLines(page, "Education", events);
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(educationAlarms(all, false), "Every stage has a seat for every child.")));
        page.getChildren().add(Kept.scope("ladder", () -> ladderGroup(all, true)));
        if (noBasicStands()) return;
        page.getChildren().add(Kept.scope("stages", () -> stagesGroup(all)));
        page.getChildren().add(details("education:ladder", "the ladder as a table, and the diplomas since the founding",
                () -> new Node[] {ladderTable(), column(
                        statementTotal("The ladder serves", CityNeeds.servedPct(schools.basicCoverage()), null),
                        statementLine("Diploma-holders gained since the founding",
                                people(schools.getEverGraduated()[WageBand.DIPLOMA.ordinal()])),
                        statementNote("A running total of the months the diploma band grew, net of those who "
                                + "finished college or university - the months it shrank are not taken off, and the "
                                + "months it grew count only the growth. Not a count of diplomas handed out."))}));
    }

    /** What the qualification ladder is and how it is struck, as Policy's page said it (moved with the page). */
    static final String QUALIFICATION_INFO =
            "Pay after cost is a whole path: every fee along it after subsidy, and nothing earned while it studies, valued at the dearer of the loan rate, "
            + "the policy rate and a three percent annual floor (an estimate of a family's price of waiting). The wages forgone are what the step below earns meanwhile, "
            + "so they are already in the gap between two bars, not taken off again. A licence follows the university years; each row's details show its own course's bill. "
            + "A diploma's fees precede adult work; high-school enrollment keeps its coverage and affordability rule. Wages and fees stay at today's level, not a forecast.\n\n"
            + "Both adult stages may study; the shorter working life changes what a course is worth. Enrollment applies the same return curve to each stage's "
            + "after-cost gain, then weights those decisions by the city's current adult-stage shares. Qualification pools are split pro rata, as in the households "
            + "model; no adult stage means no applicants. Holder counts are the band's labour supply, or the recorded holders of a professional licence. "
            + "The bars compare the selected stage's expected work left, not everybody's actual age. Steps can invert. A far-above verdict means the gain reaches "
            + "full willingness on the model's curve; seats or affordability can still stop people.";

    /**
     * The posts a step of the ladder has, the figure People > Work shows (UX20: three getters gave three figures under the word "posts"):
     * a band's staffable posts (PopulationManager.staffablePostsByBand(): the licensed posts added, capped at the holders) in the band's
     * row, and a licence's own posts (getJobs()) in its row, as that page's profession table has them.
     */
    private static double postsOf(SchoolingLadder.Row row, PopulationManager pm) {
        return row.qualification().isProfessional() ? pm.getJobs()[row.job().ordinal()] : pm.staffablePostsByBand()[WageBand.of(row.job()).ordinal()];
    }

    /**
     * What one step of the qualification ladder draws, worked out without drawing it (SchoolingProbe reads it, as it read Policy's bars):
     * the bar's two runs (what is left of the pay after the course, what the course costs of it), the figure at the bar's end, the
     * caption under it and the verdict in the caption's last line. {@code openings} is the unbuilt school's "N openings for graduates", or null.
     */
    record RungFacts(double left, double cost, double after, String line, SchoolingLadder.Verdict verdict) { }

    static RungFacts rungFacts(SchoolingLadder.Row row, SchoolingLadder.View view, PopulationManager pm, String openings) {
        double left = Math.max(0, row.afterCost());
        double cost = Math.max(0, row.paid() - left);
        double posts = postsOf(row, pm), holders = SchoolingLadder.holders(row, pm);
        // The verdict is the model's own, struck on the ladder's own standing posts (SchoolingLadder.posts(): licensed jobs are no prospect of a degree).
        SchoolingLadder.Verdict verdict = view.verdict(row.qualification(), SchoolingLadder.posts(row, pm));
        String course = row.months() == 0 ? "no course" : row.months() + " months · fees " + money(row.fees()) + " · wages forgone " + money(row.forgone());
        String line = "pays " + money(row.paid()) + " · " + course + " · " + people(posts) + (Math.round(posts) == 1 ? " post" : " posts") + " · "
                + people(holders) + (Math.round(holders) == 1 ? " holder" : " holders")
                + (openings == null ? "" : " · " + openings);
        return new RungFacts(left, cost, row.afterCost(), line, verdict);
    }

    /** The ladder's common scale: the most any step pays a month, so every bar is drawn on one. */
    static double rungScale(SchoolingLadder.View view) {
        double most = 1e-6;
        for (SchoolingLadder.Row row : view.rows()) most = Math.max(most, row.paid());
        return most;
    }

    /** The tone a verdict of the ladder is said in: no posts red, a step under or far above the one below amber, the rest the quiet grey. */
    private static String verdictTone(SchoolingLadder.Verdict v) {
        return switch (v) {
            case NO_POSTS -> Palette.BAD;
            case UNDER, FAR -> Palette.WARN;
            case BASE, ABOVE -> Palette.TEXT_LABEL;
        };
    }

    /** The After school page: the head, the qualification ladder, and each course's funnel behind a fold. */
    private void afterSchoolPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Education", events);
        SchoolingLadder.View view = ui.game.getEducation().schoolingLadder(ui.game.getLabourMarket(), schoolingStage);
        page.getChildren().add(Kept.scope("head", () -> afterSchoolHead(view)));
        page.getChildren().add(Kept.scope("ladder", () -> qualificationGroup(view, all)));
        page.getChildren().add(details("education:courses", "each course: why that many and not more", this::courseFold));
    }

    /** After school's head (mockup 6): how many of the schools above the ladder are built, what the page says, the diploma-holders and the seat subsidy. */
    private VBox afterSchoolHead(SchoolingLadder.View view) {
        Education schools = ui.game.getEducation();
        int[] built = coursesBuilt();
        List<Companion> beside = new ArrayList<>();
        beside.add(new Companion("Diploma-holders", people(schools.eligibleFor(EducationType.COLLEGE, ui.game.getPopulationManager())), "who could go on"));
        beside.add(new Companion("Seat subsidy", pct(schools.getTuitionSubsidy()), "the city's share"));
        return healthHead(Icons.CAP_CROSS, "After school", built[0] == 0 ? "none" : String.valueOf(built[0]), Palette.TEXT_HEAD, "built",
                "Each step up the ladder: what it pays a month, and what is left once the course, its fees and the wages forgone are paid for, over "
                        + String.format("%,d", view.workingMonths()) + " working months left.", beside);
    }

    /** The qualification ladder (moved from Policy > Wages > The ladder, UX20): each step's pay after its course's cost, its posts and holders, a Young adults / Established switch. */
    private VBox qualificationGroup(SchoolingLadder.View view, List<CityNeeds.Need> all) {
        String[] stages = java.util.Arrays.stream(AdultStage.values()).map(AdultStage::getLabel).toArray(String[]::new);
        Node switcher = Kept.scope("switch", () -> chipStrip(stages, schoolingStage.getLabel(), Palette.SIZE_LABEL, picked -> {
            for (AdultStage stage : AdultStage.values()) if (stage.getLabel().equals(picked)) schoolingStage = stage;
            showServicesStatsMenu();
        }));
        HBox right = Kept.row(6, Kept.scope("info", () -> Pieces.infoButton(QUALIFICATION_INFO, false)), switcher);
        right.setAlignment(Pos.CENTER_RIGHT);
        final double scale = rungScale(view);
        VBox c = card();
        c.getChildren().add(PanelPieces.groupHead(Icons.CAP_CROSS, Palette.PEOPLE, "The ladder of qualifications", null, right));
        for (SchoolingLadder.Row row : view.rows()) c.getChildren().add(Kept.scope(row.qualification(), () -> rung(row, view, scale, all)));
        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        key.getChildren().add(Kept.scope("key pay", () -> keySwatch(Palette.MONEY, "what it pays a month, after the course's cost")));
        key.getChildren().add(Kept.scope("key cost", () -> keySwatch(Palette.MONEY_OUT, "what the course costs of it")));
        c.getChildren().add(key);
        c.getChildren().add(Kept.scope("rate", () -> PanelPieces.note("money at " + Formats.INSTANCE.pct(view.annualRate()) + " a year · "
                + people(view.workingMonths()) + " working months left", Palette.TEXT_MUTED)));
        c.getChildren().add(Kept.scope("subsidy", () -> subsidyLine("The city pays %s of every seat, one share for every course.")));
        return c;
    }

    /**
     * One step of the qualification ladder: its icon and name, a bar of what it pays a month (what is left after the course's cost in the
     * money blue, what the course costs of it in the spending orange), what is left; under them its months, fees and wages forgone, its
     * posts and holders and its verdict; at the right who would come and its Build while it is not built, "built" while it is.
     */
    private VBox rung(SchoolingLadder.Row row, SchoolingLadder.View view, double scale, List<CityNeeds.Need> all) {
        EducationType t = row.qualification();
        PopulationManager pm = ui.game.getPopulationManager();
        RungFacts facts = rungFacts(row, view, pm, t.isAdult() && unbuilt(t) && wouldAnyoneCome(t) ? postsWords(t) : null);
        double left = facts.left(), cost = facts.cost();
        SegmentBar bar = segmentBar(List.of(
                new Segment(left, Palette.MONEY, false, null, null, "what it pays a month after the course's cost: " + moneyFull(row.afterCost()), null),
                new Segment(cost, Palette.MONEY_OUT, false, null, null, "what the course costs of it: " + moneyFull(cost), null)), scale, List.of(), 0, 10);
        HBox.setHgrow(bar, Priority.ALWAYS);
        Label name = Kept.label(row.label());
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinHeight(Region.USE_PREF_SIZE);
        name.setMinWidth(narrow() ? 110 : 150);
        name.setPrefWidth(narrow() ? 110 : 150);
        name.setMaxWidth(narrow() ? 110 : 150);
        Label after = figure(moneyFull(row.afterCost()), Palette.SIZE_BODY, row.afterCost() < 0 ? Palette.WARN : Palette.TEXT_HEAD);
        after.setMinWidth(58);
        after.setAlignment(Pos.CENTER_RIGHT);
        HBox top = Kept.row(8, Pieces.icon(Icons.ofSchool(t), Palette.PEOPLE, 15), name, bar, after);
        top.setAlignment(Pos.CENTER_LEFT);

        SchoolingLadder.Verdict verdict = facts.verdict();
        VBox left_ = Kept.column(3, top, PanelPieces.note(facts.line(), Palette.TEXT_LABEL),
                Kept.scope("verdict", () -> PanelPieces.note(verdict.words(), verdictTone(verdict))));
        left_.setMinWidth(0);
        HBox.setHgrow(left_, Priority.ALWAYS);

        VBox right = Kept.column(3);
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(narrow() ? 96 : 130);
        right.setPrefWidth(narrow() ? 96 : 130);
        if (t == EducationType.HIGH) {
            right.getChildren().add(Kept.scope("door", () -> pageDoor("Schools", Icons.SCHOOLHOUSE, "Education", SCHOOLS)));
        } else if (t.isAdult() && unbuilt(t)) {
            if (wouldAnyoneCome(t)) {
                right.getChildren().add(Kept.scope("come", () -> PanelPieces.note(people(CityNeeds.wouldCome(ui.game, t)) + " would come", Palette.TEXT_LABEL)));
                right.getChildren().add(Kept.scope("door", () -> buildFor(BuildAdvice.Measure.school(t))));
            } else {
                right.getChildren().add(Kept.scope("nobody", () -> PanelPieces.note("not built · nobody would come", Palette.TEXT_MUTED)));
            }
        } else if (t.isAdult()) {
            right.getChildren().add(Kept.scope("built", () -> PanelPieces.note("built", Palette.TEXT_MUTED)));
            right.getChildren().add(Kept.scope("gate", () -> PanelPieces.note(gate(t).words(), schoolNode(t, all).gateTone())));
        }
        HBox both = Kept.row(10, left_, right);
        both.setAlignment(Pos.CENTER_LEFT);
        VBox rung = Kept.column(0, both);
        rung.setStyle("-fx-padding: 6 0 6 0; -fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 1 0;");
        return rung;
    }

    /** Each course's funnel, its two gauges and everybody part way through (the old College, University and Professions pages), behind one fold. */
    private Node[] courseFold() {
        List<Node> out = new ArrayList<>();
        for (EducationType t : EducationType.values()) {
            if (!t.isAdult()) continue;
            out.add(Kept.scope(t, () -> {
                Label title = Kept.label(t.getLabel().toUpperCase() + " · " + courseHead(t));
                title.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_HEAD));
                title.setWrapText(true);
                title.setMinWidth(0);
                HBox head = Kept.row(6, Pieces.icon(Icons.ofSchool(t), Palette.PEOPLE, 14), title, Kept.scope("info", () -> Pieces.infoButton(GATES_INFO, false)));
                head.setAlignment(Pos.CENTER_LEFT);
                VBox box = Kept.column(6, head, Kept.scope("course", () -> narrow() ? courseBody(t) : courseView(t, false)));
                if (!narrow()) box.getChildren().add(Kept.scope("statement", () -> courseStatement(t)));
                return box;
            }));
        }
        return out.toArray(new Node[0]);
    }

    /**
     * What a course is, in the panel's card: not built, the sentence, who would come and the two gauges as bars - with
     * the door only while somebody would come, and where nobody would, the sentence that says so first (a door beside
     * "teaches nobody" contradicts it); built, the funnel, the gauges, and everybody part way through.
     */
    private VBox courseBody(EducationType course) {
        Education schools = ui.game.getEducation();
        PopulationManager pm = ui.game.getPopulationManager();
        BuildingManager bm = ui.game.getBuildingManager();
        double seats = bm.getStaffedEducationPlaces(pm.getJobFillRate())[course.ordinal()];
        double built = bm.getBuiltEducationPlaces()[course.ordinal()];
        double inFlight = schools.getEnrolled(course);
        if (seats <= 0 && inFlight <= 0) {
            boolean comes = wouldAnyoneCome(course);
            VBox none = Kept.column(8);
            if (!comes) none.getChildren().add(Kept.scope("nobody", () -> PanelPieces.sentence(NOBODY_WOULD_COME, Palette.TEXT_HEAD)));
            none.getChildren().add(Kept.scope("not built", () -> PanelPieces.sentence(built > 0
                    ? "The building is up and nobody is teaching in it — every seat here is discounted by how much of the staff turned up, "
                      + "and none of them did."
                    : "The city has not built one. " + (course.requires() == null ? ""
                      : "It would take " + course.requires().label().toLowerCase() + "-holders as students, and the city has "
                        + people(schools.eligibleFor(course, pm)) + " of them."), Palette.TEXT_LABEL)));
            if (comes) {
                none.getChildren().add(Kept.scope("would come", () -> Kept.row(Palette.GAP,
                        figure(people(CityNeeds.wouldCome(ui.game, course)), 18, Palette.TEXT_HEAD),
                        PanelPieces.note("would come, at today's wages and tuition · " + postsWords(course), Palette.TEXT_LABEL))));
            }
            none.getChildren().add(Kept.scope("gauges", () -> gaugeBars(course, ui.game.getLabourMarket(), PanelPieces.CARD_WIDE, false)));
            none.getChildren().add(Kept.scope("both", () -> PanelPieces.sentence(GAUGES_WORDS, Palette.TEXT_MUTED)));
            if (built <= 0 && comes) none.getChildren().add(Kept.scope("door", () -> buildFor(BuildAdvice.Measure.school(course))));
            return none;
        }
        double[] queue = schools.cohortsInFlight(course);
        VBox funnel = funnel(courseSteps(course), PanelPieces.CARD_WIDE, gate(course).binding().equals("seats") ? 3 : 2, Palette.PEOPLE);
        if (built - seats > .5) {
            funnel.getChildren().add(Kept.scope("empty", () -> infoLine(people(built - seats) + " seats stand empty for want of teachers",
                    "A school with no teachers teaches nobody, exactly as a hospital with no doctors treats nobody.",
                    false, Palette.SIZE_LABEL, Palette.TEXT_HEAD, PanelPieces.CARD_WIDE)));
        }
        String line = "in class " + people(inFlight) + " of " + people(seats) + " staffed seats"
                + (built - seats > .5 ? " (" + people(built) + " built)" : "") + " · "
                + (queue.length > 0 && queue[0] > 0 ? flowText(queue[0]) + " finish next month" : "nobody finishes next month");
        return Kept.column(10, funnel, Kept.scope("gauges", () -> gaugeBars(course, ui.game.getLabourMarket(), PanelPieces.CARD_WIDE, false)),
                PanelPieces.heading("EVERYBODY PART WAY THROUGH", null, line),
                cohortBars(queue, PanelPieces.CARD_WIDE, 70, Palette.PEOPLE, -1, null, null, "finish next month", "just enrolled", Pieces::flowText,
                        k -> k == 0 ? "finishes next month" : "finishes in " + (k + 1) + " months"));
    }

    /** The widths a course's two gauges are drawn at in the wide page's card and in the professions' cards. */
    static final double GAUGE_WIDE = 260, GAUGE_COMPACT = 200;

    /** The two reasons somebody is willing (the wage return, who can afford it) as bars of a share: stacked, or side by side at half the width each. */
    Region gaugeBars(EducationType course, LabourMarket market, double width, boolean across) {
        Education schools = ui.game.getEducation();
        double back = schools.studyReturn(course, market), afford = schools.studyAffordability(course, market);
        double each = across ? (width - GAUGE_GAP) / 2 : width;
        Node first = Kept.scope("return", () -> shareBar("wage return", back, RETURN_INFO_PREFIX + returnNote(course, market, back), each));
        Node second = Kept.scope("afford", () -> shareBar("can afford it", afford, affordNote(afford), each));
        if (across) {
            HBox row = Kept.row(GAUGE_GAP, first, second);
            row.setAlignment(Pos.TOP_LEFT);
            return row;
        }
        return Kept.column(8, first, second);
    }

    /** The gap between two gauges side by side. */
    private static final double GAUGE_GAP = 12;

    /** A share as a bar: its name and its (i) over it at the left, its figure at the right; held to one (a return past a doubling is full participation already). */
    static VBox shareBar(String name, double share, String info, double width) {
        double s = Double.isFinite(share) ? Math.max(0, Math.min(1, share)) : 0;
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(Palette.GAP_TIGHT, words(name, Palette.SIZE_LABEL, Palette.TEXT_LABEL), infoButton(info, false), gap,
                figure(pct(share), Palette.SIZE_BODY, Palette.TEXT_HEAD));
        head.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(3, head, segmentBar(List.of(Segment.of(s, Palette.PEOPLE)), 1, List.of(), width, 8));
        box.setMinWidth(width);
        box.setPrefWidth(width);
        box.setMaxWidth(width);
        return box;
    }

    /* =====================================================================
       EDUCATION

       The system with the most model behind it and the least of it on screen.
       Until now the whole of it was three lines - a coverage percentage, an
       enrolment count and a net cost - for a class that runs a real pipeline
       with course lengths, an affordability gate and a return-on-study
       calculation that reads live wages.

       The question these pages answer is the one the old screen could not:
       THE UNIVERSITY IS BUILT AND EMPTY, WHY. There are exactly three
       possible answers - no seats free, nobody eligible, or nobody willing -
       and every course page names which of the three is the binding one.

       THE PIPELINE (0.7.28), redrawn in UX20: the Overview's steps and the
       schools above the ladder are drawn by EDUCATION IN BOTH FORMS; what is
       here is each school's facts, the gate that holds it and a course's
       funnel.
       ===================================================================== */

    List<Kpi> educationKpis(List<CityNeeds.Need> all) {
        Education schools = ui.game.getEducation();
        double basic = schools.basicCoverage();
        List<Kpi> out = new ArrayList<>();
        CityNeeds.Served ladder = CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, basic);
        // UX9: no school standing is the figure's note, in the bad tone; "held up by" is said only while a stage is short.
        String held = heldUpBy();
        out.add(new Kpi("BASIC LADDER", CityNeeds.servedPct(basic),
                noSchoolStands() ? NO_SCHOOL : held == null ? ladder.words() : ladder.opens() + held,
                noSchoolStands() ? Palette.BAD : BuildScreen.servedTone(ladder),
                "Education's Overview", () -> open("Education", OVERVIEW),
                "schoolCoverage", ServicesScreen::points));
        out.add(new Kpi("IN CLASS", people(sum(schools.getStudying())), "adults out of the workforce",
                Palette.TEXT_HEAD, "Education's Overview", () -> open("Education", OVERVIEW),
                "students", Money::people));
        /*
         * NEW LICENCES, not TAUGHT EVER (0.7.28): the running total added
         * only the months a band grew, net of those who moved on, so it
         * undercounted every band (it is on the basic ladder's page, said
         * for what it is); the licences are a gross flow, kept month by month.
         */
        double licences = sum(schools.getLicences());
        // The month's licences are not kept by a save, as the diplomas are not:
        // until a month runs after a load, say so rather than "none".
        boolean struck = !Double.isNaN(schools.getNewDiplomas());
        out.add(new Kpi("NEW LICENCES", struck ? flowText(licences) : "—",
                !struck ? "not recorded yet: advance a month"
                        : licences > 0 ? "from the professional schools this month" : "none this month",
                Palette.TEXT_HEAD, "Education's Overview", () -> open("Education", OVERVIEW),
                "licences", Pieces::flowText));
        out.add(new Kpi(schools.getNetCost() > 0 ? "NET COST" : "NET SURPLUS", tightMoney(toDollars(-schools.getNetCost())) + "/mo",
                schools.getGrossCost() > 0 ? String.format("%.0f%% back in tuition", schools.getCostRecovery() * 100)
                        : schools.getFees() > 0 ? "in tuition: they cost nothing" : "nothing spent",
                Palette.TEXT_HEAD, "Education's books, wide", this::openEducationBooks,
                "schoolBill", Money::money));
        return out;
    }

    /**
     * True when a save has been loaded and no month has run since.
     *
     * Education carries only the dial, the running totals and the students in
     * flight; coverage, enrolment and the bill are this month's flow and are
     * rebuilt from the buildings and the pyramid on the first month back. Which
     * is a defensible saving - but it means a freshly loaded city shows a
     * hundred per cent staffed school with nobody in it and a bill of nothing,
     * and that reads as a broken screen rather than as an empty variable.
     *
     * The test is a school that exists and a bill of zero: the payroll of a
     * staffed school is never nought once a month has actually been run.
     */
    boolean educationNotRunYet() {
        double[] places = ui.game.getBuildingManager()
                .getStaffedEducationPlaces(ui.game.getPopulationManager().getJobFillRate());
        // ...a school the city built: the founding schools' places (EDU2) cost it nothing in any month.
        return sum(places) > foundingSeats() && ui.game.getEducation().getGrossCost() <= 0;
    }

    /** Education's pages on the wide page (UX20): the panel's drawing, in the wide column (educationPanel). */
    void educationPage(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        educationPanel(page, all, events);
    }

    /* ------------------------------- the pipeline ------------------------------- */

    /**
     * One school as the pipeline draws it, worked out without drawing it: its
     * ring - since 0.7.41 what it serves in the one verdict on it: a basic
     * stage's coverage, a school above the ladder its seats over who would
     * come (its seats in use, in the people teal, until then) - its two
     * lines, and the gate that holds it with that gate's colour (grey; a
     * verdict only where NEEDS YOU lists the school for its seats).
     */
    record SchoolNode(EducationType type, String ring, double arc, String ringTone, String line1, String line2,
                      String gate, String gateTone, String page) { }

    SchoolNode schoolNode(EducationType t, List<CityNeeds.Need> all) {
        Education schools = ui.game.getEducation();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] fill = ui.game.getPopulationManager().getJobFillRate();
        double seats = bm.getStaffedEducationPlaces(fill)[t.ordinal()];
        double built = bm.getBuiltEducationPlaces()[t.ordinal()];
        String page = t.isBasic() ? SCHOOLS : AFTER_SCHOOL;
        if (t.isBasic()) {
            // Served (0.7.41), in the one verdict - the stage's as Build's ring and the sidebar's circle show it (UX4).
            CityNeeds.Served v = BuildAdvice.shown(ui.game, BuildAdvice.Measure.school(t), all);
            double[] sd = BuildAdvice.supplyDemand(ui.game, BuildAdvice.Measure.school(t), java.util.Map.of());
            boolean narrowest = t == schools.basicBottleneck() && basicShort();   // UX9: the narrowest is named only while a stage is short
            return new SchoolNode(t, v.figure(), v.arc(), BuildScreen.servedTone(v),
                    "taught " + people(schools.getEnrolled(t)), "of " + people(sd[1]) + " to teach",
                    narrowest ? "the narrowest stage" : null,
                    narrowest ? BuildScreen.servedTone(v) : Palette.TEXT_LABEL, page);
        }
        Gate g = gate(t);
        double inFlight = schools.getEnrolled(t);
        double[] queue = schools.cohortsInFlight(t);
        // SEATS OVER WHO WOULD COME, served (0.7.41): it was the seats in use, in the people teal, a load.
        CityNeeds.Served v = BuildAdvice.shown(ui.game, BuildAdvice.Measure.school(t), all);
        // ...and one NEEDS YOU would not list, short of who would come, is not needed yet: no figure and no arc (UX4; it read "0%").
        boolean notYet = v.level() < 0 && v.share() < 1;
        String ring = notYet ? "—" : v.figure();
        CityNeeds.Need row = need(all, CityNeeds.Kind.HIGHER_SCHOOL, null, t);
        String gateTone = g.binding().equals("seats") && row != null && row.level() > 0
                ? BuildScreen.verdict(row.verdictLevel()) : Palette.TEXT_LABEL;
        return new SchoolNode(t, ring, notYet ? 0 : v.arc(), BuildScreen.servedTone(v),
                seats <= 0 && inFlight <= 0 ? (built > 0 ? people(built) + " seats, none staffed" : "not built")
                        : "in class " + people(inFlight) + " of " + people(seats),
                queue.length > 0 && queue[0] > 0 ? flowText(queue[0]) + " finish next month" : "nobody finishes next month",
                g.words(), gateTone, page);
    }

    /**
     * Which gate holds a course above the ladder, from the reads the course
     * page draws its funnel from: no seats built (how many would come, and
     * since 0.7.51 the posts for them, CityNeeds.hires()),
     * built and unstaffed, the seats, nobody able to afford it, or the
     * students - with the wage return that is not drawing them.
     */
    record Gate(String binding, String words) { }

    Gate gate(EducationType t) {
        Education schools = ui.game.getEducation();
        BuildingManager bm = ui.game.getBuildingManager();
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        double seats = bm.getStaffedEducationPlaces(pm.getJobFillRate())[t.ordinal()];
        double built = bm.getBuiltEducationPlaces()[t.ordinal()];
        double inFlight = schools.getEnrolled(t);
        if (seats <= 0 && inFlight <= 0) {
            return built > 0 ? new Gate("staff", "built: no teachers")
                    : new Gate("built", "not built: " + people(CityNeeds.wouldCome(ui.game, t)) + " would come, " + postsWords(t));
        }
        double free = Math.max(0, seats - inFlight);
        double wanted = schools.eligibleFor(t, pm) * schools.willingShare(t, market) * Education.ENROLMENT_RATE;
        if (free <= wanted) return new Gate("seats", "held by seats");
        if (schools.studyAffordability(t, market) <= 0) return new Gate("afford", "nobody can afford it");
        return new Gate("students", "held by students: " + pct(schools.studyReturn(t, market)) + " return");
    }

    /**
     * A lane of nodes that wraps rather than overflowing a narrow window. Kept (KP2): given the nodes, not
     * a row to take them from, which a kept row would hold as children too and the two would take them
     * from each other every draw.
     */
    static Node lane(List<? extends Node> nodes) {
        javafx.scene.layout.FlowPane flow = Kept.flow(6, 8);
        flow.getChildren().addAll(nodes);
        flow.setAlignment(Pos.CENTER_LEFT);
        return flow;
    }

    /** The diplomas' (i): the teens' note, and what the figure is (and is not). */
    static final String DIPLOMA_INFO = "Teens age out at a steady rate and the ones who were in school leave with "
            + "a diploma. Every arrival to this city already has one unless a dear unskilled wage brought them "
            + "in — otherwise the unskilled band is only ever your own children, so this line is the only "
            + "thing that grows it.\n\nThe school leavers' diplomas, gross. The band's own movement nets off "
            + "the diploma-holders who finished college or university, so it can fall in a month a high school handed "
            + "diplomas out. Not kept by a save: after a load it reads \"not recorded yet\" until a month runs.";

    /** The basic ladder's notes: the minimum of three, and the four-and-three split. */
    static final String LADDER_INFO = String.format(
            "The ladder serves the minimum of its three stages, not the average — the narrowest is the one "
            + "holding the rest up, and spare places anywhere else cannot make up for it.%n%n"
            + "Elementary and middle both teach the child band, so it is split %.0f/%.0f between them — the "
            + "real four years then three.%n%n"
            + "The first places are the founding schools': they were there before the city, cost it nothing and never "
            + "close. The schools built add to them.",
            Education.ELEMENTARY_SHARE * 100, (1 - Education.ELEMENTARY_SHARE) * 100);

    /** The professions page's sentence. */
    static final String PROFESSIONS_INFO = "A band row on the People screen can say the city has eight hundred "
            + "graduates and two hundred graduate posts, and every one of those posts still stands empty if "
            + "they are doctor posts and nobody is a doctor. These four schools are the only way to make your "
            + "own — and the only other source is migration, which brings a licence roughly one time in ten.";

    /* ------------------------------- the basic ladder ------------------------------- */

    /** The old ladder table: stage, to teach, seats, staffed, in class, served ("covered" until 0.7.41). */
    javafx.scene.layout.GridPane ladderTable() {
        Education schools = ui.game.getEducation();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double[] staffed = bm.getStaffedEducationPlaces(staffing);
        double[] built = bm.getBuiltEducationPlaces();
        javafx.scene.layout.GridPane table = grid(new double[] {124, 74, 74, 74, 74, 78}, rightAfterFirst(6));
        gridHead(table, "stage", "to teach", "seats", "staffed", "in class", CityNeeds.SERVED);
        EducationType[] stages = {EducationType.ELEMENTARY, EducationType.MIDDLE, EducationType.HIGH};
        for (int i = 0; i < stages.length; i++) {
            EducationType stage = stages[i];
            double[] sd = BuildAdvice.supplyDemand(ui.game, BuildAdvice.Measure.school(stage), java.util.Map.of());
            // UX17: the narrowest stage in its own verdict while it is short, as the ladder above it says; it was amber whatever it served.
            String tone = stage == schools.basicBottleneck() && basicShort()
                    ? BuildScreen.servedTone(CityNeeds.verdict(CityNeeds.Kind.BASIC_SCHOOLS, CareType.NONE, schools.getCoverage(stage))) : Palette.TEXT_BODY;
            table.add(gridCell(stage.getLabel(), tone, Palette.SIZE_CAPTION, false), 0, i + 1);
            table.add(gridCell(people(sd[1]), tone, Palette.SIZE_CAPTION, true), 1, i + 1);
            table.add(gridCell(people(built[stage.ordinal()]), tone, Palette.SIZE_CAPTION, true), 2, i + 1);
            table.add(gridCell(people(staffed[stage.ordinal()]), tone, Palette.SIZE_CAPTION, true), 3, i + 1);
            table.add(gridCell(people(schools.getEnrolled(stage)), tone, Palette.SIZE_CAPTION, true), 4, i + 1);
            table.add(gridCell(CityNeeds.servedPct(schools.getCoverage(stage)), tone, Palette.SIZE_CAPTION, true), 5, i + 1);
        }
        return table;
    }

    /* ------------------------------- a course ------------------------------- */

    /** A course's heading line: its length and who it takes. */
    static String courseHead(EducationType course) {
        return String.format("%d months (%.0f years)", course.months(), course.months() / 12.0)
                + (course.requires() == null ? "" : " · takes " + course.requires().label().toLowerCase() + "-holders");
    }

    /**
     * The course's picture: the funnel (could enrol, willing, start a month,
     * seats free, enrolling) with the gate that binds outlined, the two
     * gauges (the wage return, who can afford it), and the cohort bars - or,
     * for a course the city has not built, the gauges and how many would
     * come, with Build's door. `compact` is the professions page's card.
     */
    VBox courseView(EducationType course, boolean compact) {
        Education schools = ui.game.getEducation();
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] staffing = pm.getJobFillRate();
        double seats = bm.getStaffedEducationPlaces(staffing)[course.ordinal()];
        double built = bm.getBuiltEducationPlaces()[course.ordinal()];
        double[] queue = schools.cohortsInFlight(course);
        double inFlight = schools.getEnrolled(course);
        double eligible = schools.eligibleFor(course, pm);
        double willing = schools.willingShare(course, market);

        // UX9: the two gauges are two bars of a share, as the panel draws them (the half rings were a third kind of share drawn).
        Region gauges = Kept.scope("gauges", () -> gaugeBars(course, market, compact ? GAUGE_COMPACT : GAUGE_WIDE, false));

        // Kept (KP2): the course not built and the course running are two pages in scopes of their own.
        if (seats <= 0 && inFlight <= 0) {
            return Kept.scope("unbuilt", () -> {
                // UX9: the professions' cards say "not built · N would come" in their chip and the footnote under them says the
                // rest once; a course page where nobody would come draws the sentence that says so first, and no build button
                // beside it: a door to build what would teach nobody is the page contradicting itself.
                boolean comes = wouldAnyoneCome(course);
                VBox none = Kept.column(8);
                if (compact) {
                    none.getChildren().add(gauges);
                } else {
                    if (!comes) none.getChildren().add(Kept.scope("nobody", () -> words(NOBODY_WOULD_COME, Palette.SIZE_BODY, Palette.TEXT_HEAD)));
                    none.getChildren().add(Kept.scope("not built", () -> words(built > 0
                            ? "The building is up and nobody is teaching in it — every seat here is "
                              + "discounted by how much of the staff turned up, and none of them did."
                            : "The city has not built one. " + (course.requires() == null ? ""
                              : "It would take " + course.requires().label().toLowerCase()
                                + "-holders as students, and the city has " + people(eligible) + " of them."),
                            Palette.SIZE_BODY, Palette.TEXT_LABEL)));
                    if (comes) {
                        none.getChildren().add(Kept.scope("would come", () -> Kept.row(Palette.GAP,
                                figure(people(CityNeeds.wouldCome(ui.game, course)), 18, Palette.TEXT_HEAD),
                                words("would come, at today's wages and tuition · " + postsWords(course), Palette.SIZE_LABEL, Palette.TEXT_LABEL))));
                    }
                    none.getChildren().add(gauges);
                    none.getChildren().add(Kept.scope("both", () -> words(GAUGES_WORDS, Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
                    if (built <= 0 && comes) none.getChildren().add(Kept.scope("door", () -> buildFor(BuildAdvice.Measure.school(course))));
                }
                return compact ? none : card(none);
            });
        }

        return Kept.scope("built", () -> {
            List<FunnelStep> steps = courseSteps(course);
            boolean seatsBind = gate(course).binding().equals("seats");
            VBox funnel = funnel(steps, 0, seatsBind ? 3 : 2, Palette.PEOPLE);
            HBox.setHgrow(funnel, Priority.ALWAYS);

            CohortBars bars = cohortBars(queue, 0, compact ? 44 : 90, Palette.PEOPLE, -1, null, null,
                    "finish next month", "just enrolled", Pieces::flowText,
                    k -> k == 0 ? "finishes next month" : "finishes in " + (k + 1) + " months");
            String line = "in class " + people(inFlight) + " of " + people(seats) + " staffed seats"
                    + (built - seats > .5 ? " (" + people(built) + " built)" : "") + " · "
                    + (queue.length > 0 && queue[0] > 0 ? flowText(queue[0]) + " finish next month" : "nobody finishes next month");
            if (built - seats > .5) {
                funnel.getChildren().add(Kept.scope("empty", () -> infoLine(people(built - seats) + " seats stand empty for want of teachers",
                        "A school with no teachers teaches nobody, exactly as a hospital with no doctors treats nobody.",
                        false, Palette.SIZE_LABEL, Palette.TEXT_HEAD, 560)));
            }
            if (compact) {
                return Kept.column(8, funnel, gauges, bars, words(line, Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            }
            HBox top = Kept.row(24, funnel, gauges);
            top.setAlignment(Pos.CENTER_LEFT);
            return card(top, sectionHead("EVERYBODY PART WAY THROUGH", null, hint(line)), bars);
        });
    }

    /**
     * A course's gates as funnel steps, worked out without drawing them:
     * who could enrol, of whom willing, who start in a month, the seats
     * free and who enrols - the old page's figures, from the same reads.
     */
    List<FunnelStep> courseSteps(EducationType course) {
        Education schools = ui.game.getEducation();
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        double seats = ui.game.getBuildingManager().getStaffedEducationPlaces(pm.getJobFillRate())[course.ordinal()];
        double inFlight = schools.getEnrolled(course);
        double eligible = schools.eligibleFor(course, pm);
        double willing = schools.willingShare(course, market);
        double free = Math.max(0, seats - inFlight);
        double wanted = eligible * willing * Education.ENROLMENT_RATE;
        double intake = Math.min(free, wanted);
        boolean seatsBind = free <= wanted;
        return List.of(
                new FunnelStep("could enrol", eligible, people(eligible), COULD_ENROL),
                new FunnelStep("willing", eligible * willing, pct(willing), "of whom willing: the two gauges, multiplied"),
                new FunnelStep("start a month", wanted, flowText(wanted), String.format(
                        "About one in %.0f of the willing starts in any given month — a person spends roughly "
                        + "five years of a working life in a position to consider going back to study.",
                        1 / Education.ENROLMENT_RATE)),
                new FunnelStep("seats free", free, people(free), "seats not taken by the students in flight"),
                new FunnelStep("enrolling", intake, flowText(intake), seatsBind
                        ? "The seats are the binding constraint: more people want in than the city can teach. "
                          + "Another school is the answer."
                        : "The students are the binding constraint: there are seats going spare. Another school "
                          + "changes nothing — the two gauges are what to move."));
    }

    /** The gates' (i): why that many and not more, as the old page said it under its five lines. */
    static final String GATES_INFO = String.format(
            "The funnel is why that many and not more. Who could enrol holds the level the course takes, "
            + "in the workforce - for a professional school, those who do not already hold its licence: "
            + "nobody trains twice. The two gauges, multiplied, are who of them is willing. About one in "
            + "%.0f of the willing starts in any given month — a person spends roughly five years of a "
            + "working life in a position to consider going back to study. The seats free are those the "
            + "students in flight do not fill, and the smaller of the last two is who enrols: the outlined "
            + "step is the one holding it shut. Seats binding, another school is the answer; students "
            + "binding, another school changes nothing — the gauges are what to move.",
            1 / Education.ENROLMENT_RATE);

    /** Who could enrol, in words (the old page's note). */
    static final String COULD_ENROL = "Who holds the level this course takes, in the workforce - and for a "
            + "professional school, those who do not already hold its licence: nobody trains twice.";

    /** The wage return's (i) opens on this, then says what the return is measured against (returnNote()). */
    static final String RETURN_INFO_PREFIX = "How much better off somebody is for doing it - 0 means not worth it.\n\n";

    /** Who can afford it, in words. */
    static String affordNote(double afford) {
        return (afford <= 0
                ? "Nobody. The un-subsidised part is more than "
                  + String.format("%.0f%%", Education.MAX_BURDEN * 100)
                  + " of what these people earn, which is the point where enrolment stops "
                  + "entirely. Raise the subsidy or raise their wages."
                : "Falls straight from everybody at no burden to nobody at "
                  + String.format("%.0f%%", Education.MAX_BURDEN * 100)
                  + " of a month's pay. This is the poverty trap, stated: a city of "
                  + "unskilled workers produces no graduates however many schools it builds.")
                + "\n\nMultiplied, not averaged — either one being zero is a complete answer on "
                + "its own. A degree that pays no more than the job you have is not worth "
                + "doing at any price, and one you cannot pay for is not worth doing at "
                + "any salary.";
    }

    /** What the wage return is actually comparing, in words. */
    String returnNote(EducationType course, LabourMarket market, double back) {
        if (back <= 0) {
            return course.isProfessional()
                    ? "The licence pays no better than the best job these graduates can "
                      + "already hold without it. Nobody studies for years to stand still."
                    : "The level above pays no better than the level these people are on. "
                      + "Nobody studies for years to stand still.";
        }
        return course.isProfessional()
                ? "Measured against the best job a graduate can hold WITHOUT the licence — "
                  + "not against the licensed salary they are studying for, which would "
                  + "compare the wage to itself. Read off live wages, so a city short of "
                  + "this profession is a city whose people are choosing it."
                : "Read off live wages, so a city short of a skill is a city whose people "
                  + "are choosing to learn it — the labour market's scarcity signal arriving "
                  + "in the classroom with nothing connecting them deliberately. A doubling "
                  + "of the return is full participation; past that the answer is already yes.";
    }

    /** The old course block's lines - the pipeline, the gates, the two things that move it - as they were. */
    VBox courseStatement(EducationType course) {
        Education schools = ui.game.getEducation();
        PopulationManager pm = ui.game.getPopulationManager();
        LabourMarket market = ui.game.getLabourMarket();
        BuildingManager bm = ui.game.getBuildingManager();
        double seats = bm.getStaffedEducationPlaces(pm.getJobFillRate())[course.ordinal()];
        double built = bm.getBuiltEducationPlaces()[course.ordinal()];
        double[] queue = schools.cohortsInFlight(course);
        double inFlight = schools.getEnrolled(course);
        double eligible = schools.eligibleFor(course, pm);
        double willing = schools.willingShare(course, market);
        double free = Math.max(0, seats - inFlight);
        double wanted = eligible * willing * Education.ENROLMENT_RATE;
        double intake = Math.min(free, wanted);
        return column(statementHead(course.getLabel()),
                statementLine("Seats", people(built)),
                built - seats > .5 ? Kept.scope("staffed", () -> statementLine("...staffed", people(seats))) : null,
                statementLine("Course length", String.format("%d months  (%.0f years)", course.months(), course.months() / 12.0)),
                statementLine("In class now", people(inFlight)),
                statementLine("Graduating next month", queue.length > 0 ? flowText(queue[0]) : "nobody"),
                statementLine("Seats free this month", people(free)),
                statementLine("Who could enrol", people(eligible)),
                statementLine("Of whom willing", String.format("%.1f%%", willing * 100)),
                statementLine("Who start in a month", people(wanted)),
                statementTotal("Enrolling this month", people(intake), null),
                statementLine("The wage return", pct(schools.studyReturn(course, market))),
                statementLine("Who can afford it", pct(schools.studyAffordability(course, market))));
    }

    /* =====================================================================
       UTILITIES

       Coverage, load and what a shortage throttles: the answer to "are the
       lights on", which is a different question from "did the power company
       make money" and has a different answer. The utilities are the city's
       own plants - what they sell less their wages goes into the city's cash
       (Game's month) - and their books are this system's last chip.

       TWO CAPACITY ROWS (0.7.28): power and water, each what it could do at full
       staff, what it does now and what the city asks of it, on one bar; under
       each, who draws it; at its right how short or spare it is, and its door.
       The road was a third since 0.7.28; since UX9 it is Infrastructure's alone
       (answers()), and so are its figures and its upkeep.
       ===================================================================== */

    /*
     * SERVED (0.7.41): POWER and WATER read what they serve, in the one verdict - they were the share supplied, held to 100%,
     * in NEEDS YOU's colour for the load (ui9's decision 5). No sparkline and no change under them: City History keeps the
     * share supplied, not what they serve, and a line under a figure draws that figure.
     *
     * UX9: the road is Infrastructure's (answers()), so its figure is not here; the page's own is what the grid left unserved,
     * from the dispatch's own book, and the power's figure is the one story of the peak hour and of that dispatch.
     */
    List<Kpi> utilityKpis(List<CityNeeds.Need> all) {
        ServicesManager services = ui.game.getServicesManager();
        // UX4: NEEDS YOU's own rows, as Build's rings and the sidebar's circles. POWER is the lesser of the plants and the wires
        // at the peak hour (CityNeeds.powerPeak()); it was the month's average, which read 362% over hours nobody was served.
        PowerStory power = powerStory(all);
        CityNeeds.Served water = met(need(all, CityNeeds.Kind.WATER, null, null));
        PowerView.View grid = PowerView.of(ui.game);
        double net = services.getServiceNetIncome();
        List<Kpi> out = new ArrayList<>();
        out.add(new Kpi("POWER", power.served().figure(), power.note(),
                BuildScreen.servedTone(power.served()), "The utilities: power and water",
                () -> open("Utilities", OVERVIEW), null, null));
        out.add(new Kpi("WATER", water.figure(),
                BuildScreen.servedWords(water) + (services.getWaterRatio() < 1 ? " · rationing" : ""),
                BuildScreen.servedTone(water), "The utilities: power and water",
                () -> open("Utilities", OVERVIEW), null, null));
        out.add(new Kpi("UNSERVED", energy(grid.unservedKwh()), grid.cleared() ? "of " + energy(grid.askedKwh()) + " asked at the grid" : "no month has cleared yet",
                grid.unservedKwh() >= .5 ? Palette.BAD : Palette.TEXT_HEAD, "How the power ran",
                () -> open("Utilities", OVERVIEW), null, null));
        out.add(new Kpi("THEY EARN", tightMoney(toDollars(net)) + "/mo", "the city's own, after wages",
                Palette.TEXT_HEAD, "The utilities' books", () -> openUtilityBooks(), null, null));
        return out;
    }

    /** A month's energy in MWh, whole, for a figure (the dispatch's own lines keep their tenths): under half a MWh, its kWh. */
    static String energy(double kwh) { return kwh >= .5 && kwh < 500 ? people(kwh) + " kWh" : people(kwh / 1000) + " MWh"; }

    /**
     * The power as the page tells it, once (UX9): `served` is the ring and the figure - the peak hour's share, or the share of
     * the load asked at the grid that the month's dispatch delivered, whichever is smaller (CityNeeds.powerDelivered()) - `words`
     * says what it is read at and, under it, the other of the two; `note` is the first alone, for a figure's cell; `left` is
     * whether the dispatch left load unserved. Without it the story is NEEDS YOU's row as it stood.
     */
    record PowerStory(CityNeeds.Served served, String words, String note, boolean left, double delivered) { }

    PowerStory powerStory(List<CityNeeds.Need> all) {
        // UX17: the row's own verdict is the smaller of the two (Need.met()), so the circle, the alert and this page are one.
        CityNeeds.Need row = need(all, CityNeeds.Kind.POWER, null, null);
        CityNeeds.Served shown = met(row);
        double delivered = row == null ? 1 : row.delivered();
        if (!(delivered < 1)) return new PowerStory(shown, powerWords(shown, all), powerWords(shown, all), false, 1);
        CityNeeds.Served peak = CityNeeds.verdict(CityNeeds.Kind.POWER, CareType.NONE, CityNeeds.servedShare(row.a(), row.b()));
        String peakWords = powerWords(peak, all);
        String sent = CityNeeds.servedPct(delivered) + CityNeeds.OF_THE_MONTH;
        boolean byTheMonth = delivered <= peak.share();
        String first = byTheMonth ? shown.words() + " · " + sent : peakWords;
        String other = byTheMonth ? (Double.isFinite(peak.share()) ? CityNeeds.servedPct(peak.share()) + CityNeeds.AT_THE_PEAK_HOUR
                + (row != null && row.wires() ? CityNeeds.BY_THE_WIRES : "") : null) : sent;
        return new PowerStory(shown, other == null ? first : first + " · " + other, first, true, delivered);
    }

    VBox powerRun(PowerView.Row row) {
        UtilitiesHandler.RowRecord r = row.record();
        String fuel = r.fuel() == null ? "no fuel burned" : String.format("%,.3f", r.fuelUnits()) + " "
                + (r.fuel() == Good.THERMAL_COAL ? "t thermal coal" : r.fuel().name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '));
        return Kept.column(3,
                words(row.name(), Palette.SIZE_BODY, powerColour(r.id())),
                words(powerEnergy(r.kwh()) + " generated · " + fuel + " · clearing receipts " + tightMoney(toDollars(r.receipts())), Palette.SIZE_BODY, Palette.TEXT_LABEL),
                words("Offered " + power(r.offeredKw()) + (r.id() >= 0 ? " · nameplate " + power(r.nameplateKw()) : "")
                        + " · dispatch marginal cost " + powerPrice(r.marginal()), Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
    }

    static String powerMonth(int month) { return month < 0 ? "not recorded" : CityCalendar.format(month); }
    static String powerEnergy(double kwh) { return String.format("%,.1f MWh", kwh / 1000); }
    static String powerPrice(double thousandsPerKwh) { return tightMoney(toDollars(thousandsPerKwh * 1000)) + "/MWh"; }
    static String powerColour(int id) {
        if (id == UtilitiesHandler.WORKS_ID) return Palette.BUSINESS;
        String[] tones = {Palette.PEOPLE, Palette.MONEY, Palette.BUILDING, Palette.PEOPLE_LIGHT, Palette.MONEY_LIGHT, Palette.BUILDING_LIGHT};
        return tones[Math.floorMod(id, tones.length)];
    }

    /** A row's verdict; with no row - nothing built and nothing asked - all of it met. */
    static CityNeeds.Served met(CityNeeds.Need n) {
        CityNeeds.Served s = n == null ? null : n.met();
        return s != null ? s : new CityNeeds.Served(Double.POSITIVE_INFINITY, 0, CityNeeds.ENOUGH);
    }

    /** The power's words (UX4): the verdict's, and what it is read at - the peak hour, by the wires when they serve the less of it. */
    static String powerWords(CityNeeds.Served power, List<CityNeeds.Need> all) {
        if (!Double.isFinite(power.share())) return power.words();
        CityNeeds.Need n = need(all, CityNeeds.Kind.POWER, null, null);
        return power.words() + CityNeeds.AT_THE_PEAK_HOUR + (n != null && n.wires() ? CityNeeds.BY_THE_WIRES : "");
    }

    /**
     * One capacity row, worked out without drawing it: its name and icon;
     * the verdict figure - what it serves, unclamped, in the one verdict on it
     * (0.7.41; the share supplied, held to 100%, in NEEDS YOU's colour for the
     * load until then); what it could do at full staff, what it does
     * now and what is asked, in its unit, with its other ticks; who draws it;
     * how short or spare; its door; its (i); and the old page's lines; and
     * since 0.7.59 a line under the bar when a limit holds the plants back
     * (the water's fresh water limit, CityNeeds.freshLimitLine()), null when
     * none does.
     */
    record UtilityRow(String name, String icon, String figure, String figureWords, String tone,
                      double could, double now, double asked, List<Tick> ticks, List<Part> draws,
                      String shortWords, String info, Runnable go,
                      java.util.function.DoubleFunction<String> unit, String key, String limit, CityNeeds.Served served) { }

    List<UtilityRow> utilityRows(List<CityNeeds.Need> all) {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        List<UtilityRow> out = new ArrayList<>();

        double asked = uh.getConsumption(), now = uh.getProduction(), could = uh.getBaseProduction();
        double billed = uh.getBilledElectricityDraw(), homes = uh.getHomesElectricityDraw();
        // UX4: NEEDS YOU's row - the peak hour's, the lesser of the plants and the wires - over the bar of the month's average, and
        // how short or spare is the peak's. The bar's tick is gone: it marked NEEDS YOU's line on the average, and the row is not read there.
        CityNeeds.Need powerRow = need(all, CityNeeds.Kind.POWER, null, null);
        // UX9: the ring and its words are the one story of the peak hour and of what the month's dispatch delivered (powerStory()).
        PowerStory power = powerStory(all);
        double peakGap = powerRow == null ? 0 : powerRow.b() - powerRow.a();
        boolean wires = powerRow != null && powerRow.wires();
        out.add(new UtilityRow("Power", Icons.UTILITIES, power.served().figure(), power.words(),
                BuildScreen.servedTone(power.served()), could, now, asked,
                List.of(),
                List.of(Part.of("business, billed", billed, Palette.BUSINESS),
                        Part.of("homes", homes, Palette.PEOPLE),
                        Part.of("the city's own", Math.max(0, asked - billed - homes), Palette.MONEY)),
                (peakGap > 0 ? "short " : "spare ") + Money.power(Math.abs(peakGap)) + CityNeeds.AT_THE_PEAK_HOUR
                        + (wires ? CityNeeds.BY_THE_WIRES : "") + (power.left() ? " · " + energy(uh.getUnservedKwh()) + " unserved this month" : ""), POWER_INFO,
                () -> ui.buildScreen.openOn(BuildAdvice.Measure.of(wires ? BuildAdvice.Kind.GRID : BuildAdvice.Kind.POWER)),
                Money::power, "power", null, power.served()));

        // "At full staff" is held to the fresh water limit (0.7.59): a plant the lakes cannot feed adds nothing.
        double wAsked = uh.getWaterConsumption(), wNow = uh.getWaterProduction(), wCould = uh.getWaterAtFullStaff();
        double wBilled = uh.getBilledWaterDraw(), wHomes = uh.getHomesWaterDraw();
        CityNeeds.Served water = met(need(all, CityNeeds.Kind.WATER, null, null));
        double[] lines = CityNeeds.servedLines(CityNeeds.Kind.WATER, CareType.NONE);   // the water's own (UX4): it named the power's line
        out.add(new UtilityRow("Water", Icons.DROP, water.figure(), water.words(),
                BuildScreen.servedTone(water), wCould, wNow, wAsked,
                List.of(new Tick(CityNeeds.NETWORK_YELLOW * wNow, Palette.TEXT_MUTED, 1, null,
                        "NEEDS YOU lists the water once the city asks past here: then it serves "
                                + CityNeeds.servedPct(lines[0]) + " or less of what it asks")),
                List.of(Part.of("business, billed", wBilled, Palette.BUSINESS),
                        Part.of("homes", wHomes, Palette.PEOPLE),
                        Part.of("residents", uh.getResidentWaterDraw(), Palette.PEOPLE_LIGHT),
                        Part.of("the city's own", Math.max(0, uh.getBuildingWaterDraw() - wBilled - wHomes), Palette.MONEY)),
                shortWords(wAsked, wNow, wCould, v -> people(v) + " units"), WATER_INFO,
                () -> ui.buildScreen.openOn(BuildAdvice.Measure.of(BuildAdvice.Kind.WATER)),
                v -> people(v) + " units", "water", CityNeeds.freshLimitLine(uh), water));
        return out;
    }

    /**
     * How short or spare a supply is, both ways (spec bug 17: the page's
     * "Short by" was full staff against the draw and its alert was now
     * against the draw, and neither said which): "short 38.9 MW now · 26.6
     * MW even fully staffed", "short 12 MW now · none at full staff", or
     * "spare 4.1 MW now".
     */
    static String shortWords(double asked, double now, double could, java.util.function.DoubleFunction<String> unit) {
        if (asked > now) {
            return "short " + unit.apply(asked - now) + " now · "
                    + (asked > could ? unit.apply(asked - could) + " even fully staffed" : "none at full staff");
        }
        return "spare " + unit.apply(now - asked) + " now";
    }

    /** A capacity row's bar: now solid, at full staff light, the city's ask the white tick. */
    SegmentBar capacityBar(UtilityRow r, double width, double band) {
        double scale = Math.max(r.asked(), r.could()) * 1.05;
        List<Tick> ticks = new ArrayList<>(r.ticks());
        ticks.add(new Tick(r.asked(), Palette.TEXT_HEAD, 2, "asked", "the city asks " + r.unit().apply(r.asked())));
        List<Segment> segs = List.of(new Segment(r.now(), Palette.PEOPLE, false, null, null, "now " + r.unit().apply(r.now()), null),
                new Segment(Math.max(0, r.could() - r.now()), Palette.PEOPLE + "59", false, null, null,
                        "at full staff " + r.unit().apply(r.could()), null));
        return segmentBar(segs, scale > 0 ? scale : 1, ticks, width, band);
    }

    /** ...and what it says: now, at full staff, and what the city asks. */
    static String capacityWords(UtilityRow r) {
        return "now " + r.unit().apply(r.now()) + " · at full staff " + r.unit().apply(r.could()) + " · the city asks " + r.unit().apply(r.asked());
    }

    /** The power row's (i): the unit, the staff discount, one workforce, who is billed. */
    static final String POWER_INFO = "Power is counted in kilowatts, a rate - the screens wrote watts until "
            + "0.7.28, a thousand times out.\n\nGeneration is discounted by how much of the plant's staff "
            + "turned up, so what it makes now can sit under what it could with every station built. One "
            + "workforce runs power and water both.\n\nOnly businesses are invoiced. Households are not billed "
            + "for power or water, so the homes' draw, and the city's own buildings', is real load and no "
            + "revenue.\n\nShort, every industrial and commercial building's output is cut in proportion — a "
            + "brownout shows up as a smaller economy, not as a dark screen, which is why it can run for years "
            + "unnoticed.";

    /** A brownout's (i), as the grid's old alert said it. */
    static final String BROWNOUT_INFO = "Every industrial and commercial building's output is cut in proportion "
            + "— a brownout shows up as a smaller economy, not as a dark screen, which is why it can run for "
            + "years unnoticed.";

    /** The water row's (i). */
    static final String WATER_INFO = "Water is counted in units of 10,000 gallons a month. The people draw "
            + "their own (residents), and every building standing draws its own on top - landscaping, cooling, "
            + "process water - split here by who: the businesses, which are billed; the homes; and the city's own "
            + "buildings. Splitting the residents from the buildings is the difference between \"stop building "
            + "housing\" and \"stop building food plants\", and no single total says which.\n\nOnly commercial and "
            + "industrial draw is invoiced; households are not billed for water. Short, industrial and "
            + "commercial output is cut in proportion.\n\nA Water Treatment Plant treats fresh water, and the plants "
            + "together treat no more than the city's lakes and river yield - "
            + String.format("%,.0f", UtilitiesHandler.FRESH_UNITS_PER_KM2) + " units a month for each km² "
            + "owned, plus what an older city already pumped; a new city is founded with the lake one plant needs. "
            + "Past that limit the rest of their nameplate idles: "
            + "buy lake or river at the land office, or build a Desalination Plant on owned sea, which the limit "
            + "does not reach.";

    /** A row's old lines, in its fold - kW for watts, and the homes for "resident draw". */
    VBox utilityStatement(String key) {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        if (key.equals("power")) {
            // Lines that come and go with the month are a scope each (Kept): the lines after them keep their nodes.
            double coalBurned = uh.getFuelBurned(Good.THERMAL_COAL);
            double windTurnedAwayMwh = uh.getCurtailedKwh() / 1000, unservedMwh = uh.getUnservedKwh() / 1000;
            int halfBlocksShort = uh.getHalfBlocksShort();
            return sColumn(sLine("Price per kW a month, shops, offices and light industry", cash(uh.getPricePerWatt())),
                    sLine("...Heavy Industry and Mining, at high voltage", cash(uh.getIndustryPricePerWatt())),
                    sLine("...paid the works for their surplus", cash(uh.getWorksPricePerWatt())),
                    // PW1-R: a bill is the kWh served, the price a kW of the year's mean draw times the season the book's month was dispatched at.
                    sLine("Billed on the kWh served: the month's load, of the year's mean", pct(uh.getPowerSeason())),
                    sLine("Energy, a MWh, at the month's clearing prices", cash(uh.getEnergyPricePerMwh())),
                    uh.isFoundingBook() ? Kept.scope("founding", () -> sNote("Still at founding: no month has cleared.")) : null,
                    coalBurned > 0 ? Kept.scope("coal burned", () -> sLine("Coal burned", String.format("%,.0f t", coalBurned))) : null,
                    windTurnedAwayMwh > 0 ? Kept.scope("wind turned away", () -> sLine("Wind and the works' surplus turned away", String.format("%,.0f MWh", windTurnedAwayMwh))) : null,
                    unservedMwh > 0 ? Kept.scope("load not served", () -> sLine("Load not served",
                            String.format("%,.0f MWh in %d of the month's six half-blocks", unservedMwh, halfBlocksShort))) : null,
                    sLine("Billed draw, the businesses", power(uh.getBilledElectricityDraw())),
                    sLine("Unbilled draw, the homes and the city's own buildings", power(uh.getUnbilledElectricityDraw())),
                    sLine("...of which the homes", power(uh.getHomesElectricityDraw())),
                    sLine("Staff turnout", pct(uh.getAverageUtilityFill())),
                    sNote("The businesses pay the market's price: the energy at each half-block's clearing "
                            + "price plus the wires — shops and offices both wires, heavy industry and mines the long "
                            + "ones alone, on the kWh the month served them: a month of peak load bills more than its "
                            + "kW at the prices above, a mild one less. Households are not billed for power or water, so the homes' draw is real "
                            + "load and no revenue. One workforce runs power and water both."));
        }
        // The water's; the road's statement went with its row (0.7.29: Infrastructure › Roads has it).
        double worksPower = uh.getWaterPowerPerUnit();
        return sColumn(sLine("Price per unit", cash(uh.getPricePerWaterUnit())),
                // ...and the sea works' power in it, while the sea is needed (PW1-W): their draw at the market's price over the water the sea delivered.
                worksPower != 0 ? Kept.scope("water price power", () -> sLine("...of which the sea works' power", cash(worksPower))) : null,
                sLine("Residents", people(uh.getResidentWaterDraw()) + " units"),
                sLine("Buildings", people(uh.getBuildingWaterDraw()) + " units"),
                sTotal("Total draw", people(uh.getWaterConsumption()) + " units", null),
                sLine("Billed", people(uh.getBilledWaterDraw()) + " units"),
                sLine("Unbilled", people(uh.getUnbilledWaterDraw()) + " units"),
                sLine("Produced", people(uh.getWaterProduction()) + " units"),
                sLine("Could produce", people(uh.getWaterAtFullStaff()) + " units"),
                sLine("...of which fresh water, treated", people(uh.getFreshDrawn()) + " units"),
                sLine("...and the sea, desalinated", people(uh.getDesalOutput()) + " units"),
                sLine("Fresh water limit", Double.isFinite(uh.getFreshCap())
                        ? people(uh.getFreshCap()) + " units" : "none"));
    }

    /* =====================================================================
       SAFETY (2026-09-11)

       Crime, the police and the prisons. The page a player opens to ask why
       there is crime has to answer with the reasons first, because the reasons
       are the only thing that removes it - Jerus: "if there is a reason for
       crime there is no way to actually remove it without changing the
       underlying reason." The police come second, as what they take off, and
       the prisons third, as whether the people the police catch can be held.

       THE OVERVIEW (0.7.28) is the crime page it always was, drawn: the
       month's crime as one bar of its reasons beside how it stands against
       Canada's, then the police, the cells and what it did as three cards.
       ===================================================================== */

    List<Kpi> safetyKpis(List<CityNeeds.Need> all) {
        Crime crime = ui.game.getCrime();
        double vs = crime.getRateVsCanada();
        // UX17: the two rows' verdicts, which read the crime against Canada's rate and the caught to the whole person (Need.met()).
        int notHeld = verdictOf(all, CityNeeds.Kind.CELLS);
        String founding = foundingWords();
        List<Kpi> out = new ArrayList<>();
        out.add(new Kpi("CRIME", people(crime.getRatePer100k()),
                String.format("a year per 100,000 — %.1fx Canada's", vs),
                BuildScreen.verdict(verdictOf(all, CityNeeds.Kind.CRIME)), "Where the crime comes from",
                () -> open("Safety", OVERVIEW), "crimeRate", Money::people));
        out.add(new Kpi("POLICE COVER", pct(crime.getCoverage()),
                people(policeFigures()[0]) + " officers on shift", Palette.TEXT_HEAD, "The police",
                () -> open("Safety", OVERVIEW), "policeCoverage", ServicesScreen::points));
        out.add(new Kpi("IN PRISON", people(crime.prisoners()),
                notHeld > 0 ? people(crime.getNotHeld()) + " caught and not held" : "every one caught was held",
                notHeld > 0 ? BuildScreen.verdict(notHeld) : Palette.TEXT_HEAD, "The prisons",
                () -> open("Safety", OVERVIEW), "prisoners", Money::people));
        out.add(new Kpi("THE BILL", tightMoney(toDollars(-crime.getGrossCost())) + "/mo",
                founding != null ? foundingShort() : "police and prisons, no fees", Palette.TEXT_HEAD, "Safety's books",
                () -> openSafetyBooks(), "safetyBill", Money::money));
        return out;
    }

    /** ...in the few words a figure's cell holds (two lines at the label's size): "4 founding officers, not on the payroll". */
    String foundingShort() {
        double officers = policeFigures()[0];
        return people(officers) + (Math.round(officers) == 1 ? " founding officer" : " founding officers") + ", not on the payroll";
    }

    /**
     * "4 officers of the founding constabulary, not on the city's payroll" (UX9): said only while officers are on shift and the
     * police cost nothing - the constabulary is not a building and nobody is paid for it (BuildingManager.getFoundingOfficers()) -
     * and null once a station is staffed or none is on shift.
     */
    String foundingWords() {
        double officers = policeFigures()[0];
        BuildingManager bm = ui.game.getBuildingManager();
        double[] wages = ui.game.getPopulationManager().getWagesPerType();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double cost = bm.getSafetyPayroll(SafetyType.POLICE, wages, staffing) + bm.getSafetyUpkeep(SafetyType.POLICE);
        if (!(officers > 0) || cost > 0) return null;
        return people(officers) + (Math.round(officers) == 1 ? " officer" : " officers")
                + " of the founding constabulary, not on the city's payroll";
    }

    /**
     * The officers on shift and the officers full cover takes (UX9), both of the month the crime was struck on, as
     * Crime.getCoverage() - the one over the other - is: the figures row, the ring, the bar and the words are one reading, where
     * the words read today's staffing beside last month's cover. Before the first month's crime, today's (BuildAdvice).
     */
    double[] policeFigures() {
        double[] today = BuildAdvice.supplyDemand(ui.game, BuildAdvice.Measure.of(BuildAdvice.Kind.POLICE), java.util.Map.of());
        Crime crime = ui.game.getCrime();
        return crime.getPopulation() > 0 ? new double[] {crime.getOfficers(), today[1]} : today;
    }

    /** ...and the staffed cells with the cells the month's caught need, the same month's: the prisoners beside them were put in these. */
    double[] cellFigures() {
        double[] today = BuildAdvice.supplyDemand(ui.game, BuildAdvice.Measure.of(BuildAdvice.Kind.CELLS), java.util.Map.of());
        Crime crime = ui.game.getCrime();
        return crime.getPopulation() > 0 ? new double[] {crime.getCells(), today[1]} : today;
    }

    /**
     * The crime's reasons as parts of the month's crime: Crime's own split
     * (getCrimes(cause), each cause's share of the pressure), in the causes'
     * order and the categories' colours - never a verdict's. Too few police
     * is a door to the police; no home and crowding to Build's homes.
     */
    List<Part> crimeParts() {
        Crime crime = ui.game.getCrime();
        String[] colours = {Palette.MONEY, Palette.PEOPLE, Palette.BUILDING, Palette.BUSINESS, Palette.ORE,
                            Palette.MONEY_LIGHT, Palette.PEOPLE_LIGHT, Palette.BUILDING_LIGHT, Palette.BUSINESS_LIGHT};
        List<Part> parts = new ArrayList<>();
        int i = 0;
        for (Crime.Cause cause : Crime.Cause.values()) {
            Part p = Part.of(cause.label(), crime.getCrimes(cause), colours[i++ % colours.length]);
            if (cause == Crime.Cause.NO_HOME || cause == Crime.Cause.CROWDED) p = p.go(() -> ui.buildScreen.openCategory(BuildAdvice.HOMES));
            parts.add(p);
        }
        return parts;
    }

    /**
     * A cause bar of the parts that are something, and the parts that are nothing said in one line under it (UX9): the bar's
     * key greyed "none" entries out beside the live ones, in a row of their own. Each part keeps its door.
     */
    VBox liveCauses(List<Part> parts, double width, double band, java.util.function.DoubleFunction<String> figure) {
        List<Part> live = new ArrayList<>();
        List<String> none = new ArrayList<>();
        for (Part p : parts) {
            if (p.amount() > 0) live.add(p);
            else none.add(p.name());
        }
        VBox box = Kept.column(4);
        if (!live.isEmpty()) box.getChildren().add(Kept.scope("live", () -> causeBar(live, width, band, figure)));
        if (!none.isEmpty()) {
            String line = "none: " + String.join(", ", none);
            box.getChildren().add(Kept.scope("none", () -> narrow() ? PanelPieces.note(line, Palette.TEXT_MUTED) : words(line, Palette.SIZE_CAPTION, Palette.TEXT_MUTED)));
        }
        return box;
    }

    /** The causes' (i). */
    static final String CAUSES_INFO = "Every adult at liberty is counted once, at the heaviest reason they have. The"
            + " last part is not a group: it is every adult, tempted by the police the city"
            + " does not have. Police take a share off all of it; only work, homes and money"
            + " take the reasons away.";

    /** What is stolen, and the injured (the old "what it did" note). */
    static final String STOLEN_INFO = "What is stolen goes to the offenders' households. The killings are next"
            + " month's deaths among the adults; the injured are on this month's sick rate.";

    /** Anybody caught with no cell (the prisons' note). */
    static final String CAUGHT_INFO = "Anybody caught with no staffed cell free stays on the street and keeps"
            + " offending. The released go looking for work like anyone. A sentence is "
            + Crime.SENTENCE_MONTHS + " months, so the cells needed are six months of the caught.";

    /** The officers against Canada, and the founding constabulary. */
    static final java.util.function.Function<Crime, String> OFFICERS_INFO = crime ->
            String.format("%s officers per 100,000 people. Canada has %s; full coverage is twice that.",
                    people(crime.getOfficersPer100k()), people(Crime.CANADA_OFFICERS_PER_100K))
            + (SafetyType.POLICE.foundingCapacity() > 0 ? String.format(
                    " The first %s officers are the constabulary the city was founded with, enough for %s people.",
                    String.format("%.1f", SafetyType.POLICE.foundingCapacity()), people(Healthcare.FOUNDING_CITY)) : "");

    /** The old "Where it comes from" table: reason, adults, weight, crimes. */
    VBox causesTable() {
        Crime crime = ui.game.getCrime();
        javafx.scene.layout.GridPane from = grid(new double[] {170, 80, 64, 80}, rightAfterFirst(4));
        gridHead(from, "reason", "adults", "weight", "crimes");
        int line = 1;
        for (Crime.Cause cause : Crime.Cause.values()) {
            double crimes = crime.getCrimes(cause);
            double adults = cause.isGroup() ? crime.getPressure(cause) / cause.weight() : crime.getAdultsAtLiberty();
            double weight = cause.isGroup() ? cause.weight() : cause.weight() * (1 - crime.getCoverage());
            if (adults < .5 && crimes < .05) continue;
            // Kept (KP2): a reason that drops out of the table takes its own four cells with it.
            final int at = line;
            Kept.scope(cause, () -> {
                from.add(gridCell(cause.label(), Palette.TEXT_BODY, Palette.SIZE_LABEL, false), 0, at);
                from.add(gridCell(people(adults), Palette.TEXT_BODY, Palette.SIZE_LABEL, true), 1, at);
                from.add(gridCell(String.format("%.2f", weight), Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), 2, at);
                from.add(gridCell(String.format("%,.1f", crimes),
                        cause == Crime.Cause.NO_CAUSE ? Palette.TEXT_MUTED : Palette.TEXT_BODY, Palette.SIZE_LABEL, true), 3, at);
            });
            line++;
        }
        return sColumn(from, sNote(CAUSES_INFO));
    }

    private VBox policeStatement(double[] police) {
        Crime crime = ui.game.getCrime();
        BuildingManager bm = ui.game.getBuildingManager();
        double without = crime.crimesWithoutPolice();
        return sColumn(
                sLine("Officers the buildings hold", people(bm.getSafetyCapacity(SafetyType.POLICE))),
                sLine("...on shift, with the staff the city has", people(police[0])),
                sLine("Full coverage for this city", people(police[1])),
                sTotal("Coverage", pct(crime.getCoverage()), null),
                sLine("Crimes with no police at all", String.format("%,.1f", without)),
                sLine("Crimes with these police", String.format("%,.1f", crime.getCrimes())),
                sTotal("Taken off", without > 0 ? pct(1 - crime.getCrimes() / without) : "—", null));
    }

    /** Whether no prison stands: no cell built and nobody inside. */
    boolean noPrison() {
        return ui.game.getBuildingManager().getSafetyCapacity(SafetyType.PRISON) <= 0 && ui.game.getCrime().prisoners() < .5;
    }

    /** The one line a city with no prison gets (UX9): nothing is spent, and how many of the caught were let go. */
    String noPrisonWords() {
        double letGo = ui.game.getCrime().getNotHeld();
        return "No prison stands; nothing is spent" + (letGo >= .5 ? ", and " + people(letGo) + " caught " + (Math.round(letGo) == 1 ? "was" : "were")
                + " let go this month." : ".");
    }

    /**
     * Who is inside, and whether the city can hold who the police catch, in both forms (UX9): the cells against the cells needed as one
     * supply bar, with what is spare said; with no prison standing, one line and no bar or chart.
     */
    void prisonsPage(VBox page) {
        Crime crime = ui.game.getCrime();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] cells = cellFigures();
        if (noPrison()) {
            boolean door = crime.getNotHeld() >= .5;
            page.getChildren().add(Kept.scope("nothing", () -> card(PanelPieces.sentence(noPrisonWords(), Palette.TEXT_LABEL),
                    door ? Kept.scope("build", () -> buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.CELLS))) : null)));
            return;
        }
        double built = bm.getSafetyCapacity(SafetyType.PRISON), w = narrow() ? PanelPieces.CARD_WIDE : 0;
        final String hold = people(crime.prisoners()) + " in prison · " + people(crime.getPrisonersPer100k())
                + " per 100,000 · Canada holds about " + people(Crime.CANADA_PRISONERS_PER_100K);
        page.getChildren().add(Kept.scope("hold head", () -> narrow() ? PanelPieces.heading("CAN THE CITY HOLD WHO THE POLICE CATCH", CAUGHT_INFO, hold)
                : sectionHead("CAN THE CITY HOLD WHO THE POLICE CATCH", CAUGHT_INFO, hint(hold))));
        // The cells needed are the one mark on the bar of the cells built: a city that built past its need shows it, and says what is spare.
        String spare = built >= cells[1] ? "spare " + people(built - cells[1]) : "short " + people(cells[1] - built);
        String says = people(cells[0]) + " staffed cells of " + people(built) + " built · " + people(cells[1]) + " needed, six months of the caught · " + spare;
        page.getChildren().add(Kept.scope("hold", () -> card(supplyBar(cells[1], built, cells[0], Palette.PEOPLE, "needed", null, null, w, 12),
                narrow() ? PanelPieces.note(says, Palette.TEXT_LABEL) : words(says, Palette.SIZE_CAPTION, Palette.TEXT_MUTED),
                buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.CELLS)))));

        final String newest = "the newest at the left; each month they move one along";
        page.getChildren().add(Kept.scope("months head", () -> narrow() ? PanelPieces.heading("BY MONTHS SERVED", null, newest)
                : sectionHead("BY MONTHS SERVED", null, hint(newest))));
        page.getChildren().add(Kept.scope("months", () -> {
            double[] months = new double[Crime.SENTENCE_MONTHS];
            for (int m = 0; m < months.length; m++) months[m] = crime.cohort(m);
            return card(cohortBars(months, w, narrow() ? 70 : 90, Palette.PEOPLE, -1, null, null, "went in this month",
                    "out next month", Pieces::flowText, m -> m == 0 ? "went in this month" : "month " + (m + 1)));
        }));

        String month = "This month: " + flowText(crime.getCaught()) + " caught · " + flowText(crime.getAdmitted()) + " sent down · "
                + flowText(crime.getNotHeld()) + " caught and not held · " + flowText(crime.getReleased()) + " released, sentence served"
                + (crime.getReleasedEarly() > .05 ? " · " + flowText(crime.getReleasedEarly()) + " released early, no staffed cell" : "");
        page.getChildren().add(Kept.scope("this month", () -> infoLine(month, CAUGHT_INFO, false, Palette.SIZE_BODY, Palette.TEXT_HEAD, narrow() ? PanelPieces.WIDE : 1000)));
        PrisonerHousehold ledger = ui.game.getHouseholdBalance().prisoners();
        page.getChildren().add(Kept.scope("ledger", () -> infoLine("The prisoners' ledger: " + money(ledger.totalSavings()) + " of savings held · "
                        + money(ledger.totalDebt()) + " of debt, frozen",
                "A prisoner's money waits for them: no interest runs on the debt, nothing is"
                + " invested, and it goes back out with them.", false, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.WIDE : 900)));
        page.getChildren().add(details("safety:prisons", "the prisons as a statement", () -> {
            javafx.scene.layout.GridPane ring = grid(new double[] {120, 90}, rightAfterFirst(2));
            gridHead(ring, "month", "prisoners");
            for (int m = 0; m < Crime.SENTENCE_MONTHS; m++) {
                ring.add(gridCell(m == 0 ? "went in this month" : "month " + (m + 1), Palette.TEXT_BODY, Palette.SIZE_CAPTION, false), 0, m + 1);
                ring.add(gridCell(flowText(crime.cohort(m)), Palette.TEXT_BODY, Palette.SIZE_CAPTION, true), 1, m + 1);
            }
            return new Node[] {sColumn(
                    sLine("Cells the buildings hold", people(bm.getSafetyCapacity(SafetyType.PRISON))),
                    sLine("...staffed", people(crime.getCells())),
                    sTotal("In prison", people(crime.prisoners()), null),
                    sNote(String.format("%s per 100,000 people. Canada holds about %s.",
                            people(crime.getPrisonersPer100k()), people(Crime.CANADA_PRISONERS_PER_100K)))), ring};
        }));
    }

    /* =====================================================================
       THE BOOKS.

       One per system, and every service in this game has a set now. They are
       written as statements rather than as the old INCOME STATEMENT blocks of
       padded Courier, and they all say the same three things in the same order:
       what came in, what went out, and what it left the city carrying.

       WHAT THESE ARE NOT is the business income statements on the sector
       screen. A hospital is not trying to make money and neither is a school -
       the useful figure is not profit, it is what share of the cost comes back
       and where the rest of it went. So the bottom line here is NET COST and
       the line under it is cost recovery, and both are stated as costs rather
       than dressed up as revenue.

       DRAWN FIRST (0.7.28): each set opens on its cost against what came
       back, two bars on one money scale, the net beside them; every line and
       table it printed is in the fold under them.
       ===================================================================== */

    /** One line of a set of books: label, figure, and a colour when it matters. */
    HBox bookRow(String label, double thousands, String tone) {
        return sLine(label, tightMoney(toDollars(thousands)), tone);
    }

    /*
     * A statement's pieces in the two forms (UX9): the wide page's are Statement's, 560 px wide with their 9 px notes; the
     * panel's are PanelPieces', as wide as the column and at the body's size.
     */

    /** A statement's line: its name and its figure. */
    HBox sLine(String label, String value, String tone) {
        return narrow() ? PanelPieces.line(label, value, tone, false) : statementLine(label, value, tone);
    }

    /** A statement's line with no tone. */
    HBox sLine(String label, String value) { return sLine(label, value, null); }

    /** A statement's column: its lines one under another, as wide as the page (the panel's) or as the old statement (STATEMENT). */
    VBox sColumn(Node... rows) {
        if (!narrow()) return column(rows);
        VBox c = Kept.column(3);
        for (Node n : rows) if (n != null) c.getChildren().add(n);
        return c;
    }

    /** A statement's total: a rule, then its figure in full. */
    Node sTotal(String label, String value, String tone) {
        return narrow() ? PanelPieces.line(label, value, tone, true) : statementTotal(label, value, tone);
    }

    /** A statement's block heading. */
    Node sHead(String title) {
        return narrow() ? PanelPieces.heading(title.toUpperCase(), null, null) : statementHead(title);
    }

    /** A statement's sub-heading. */
    Node sSub(String title) {
        return narrow() ? PanelPieces.heading(title.toUpperCase(), null, null) : subHead(title);
    }

    /** A note under a statement's lines. */
    Node sNote(String text) {
        return narrow() ? PanelPieces.sentence(text, Palette.TEXT_MUTED) : statementNote(text);
    }

    /* --------------------------------- HEALTH --------------------------------- */

    /**
     * Health's books, in both forms (UX9): what care costs against what comes back as a chart, and under it the
     * statement, open, every line with its amount. With nothing spent and nothing back, one line and no chart.
     */
    void healthBooksPage(VBox page) {
        Healthcare service = ui.game.getHealthcare();
        if (healthBooksEmpty()) {
            page.getChildren().add(Kept.scope("nothing", () -> PanelPieces.nothing(healthBooksNothing())));
            return;
        }
        String recovery = "fees cover " + pct(service.getCostRecovery()) + " of it";
        page.getChildren().add(Kept.scope("cost head", () -> narrow()
                ? PanelPieces.heading("WHAT CARE COSTS, AND WHAT COMES BACK", null, recovery)
                : sectionHead("WHAT CARE COSTS, AND WHAT COMES BACK", null, hint(recovery))));
        page.getChildren().add(Kept.scope("cost", () -> moneyBars("it costs",
                List.of(new Slice("wages", service.getPayroll(), Palette.MONEY),
                        new Slice("buildings", service.getUpkeep(), Palette.MONEY_LIGHT)),
                "fees back",
                List.of(new Slice("treatment fees", service.getTreatmentFees(), Palette.PEOPLE),
                        new Slice("funeral fees", service.getFuneralFees(), Palette.PEOPLE_LIGHT)),
                bottomLine(tightMoney(toDollars(-service.getNetCost())), service.getNetCost() > 0 ? "net cost to the city a month" : "net surplus to the city a month",
                        pct(service.getCostRecovery()) + " comes back in fees", Palette.TEXT_HEAD))));
        page.getChildren().add(Kept.scope("priced out", () -> infoLine(service.getPricedOutTotal() >= PRICED_OUT_SHOWN
                        ? people(service.getPricedOutTotal()) + " priced out of care this month"
                        : "nobody priced out of care this month", pricedOutWords(), false,
                Palette.SIZE_BODY, Palette.TEXT_HEAD, narrow() ? PanelPieces.WIDE : 900)));
        // UX9: the books themselves are on the page, not behind "details": every line, with its amount.
        page.getChildren().add(Kept.scope("statement", this::healthBooksStatement));
    }

    /** What a "Set the fee" door and its gap take of a price line's width in the panel. */
    private static final double PRICE_DOOR = 120;

    /** The fewest people priced out that the books say so of: half a person, which people() writes as one (a figure under it wrote "0 priced out"). */
    private static final double PRICED_OUT_SHOWN = .5;

    /** ...and who the price turned away (2026-09-19): the dial is on the Policy tab's Health page; this line says what it did. */
    String pricedOutWords() {
        Healthcare service = ui.game.getHealthcare();
        return service.getPricedOutTotal() >= PRICED_OUT_SHOWN
                ? String.format("Fees at x%.2f the founding fee. %s were priced out of care this month "
                        + "(childcare %s, general %s, senior %s): a household that cannot pay after its "
                        + "savings, its shares and its credit goes without care rather than without food.",
                        service.getFeeScale(), people(service.getPricedOutTotal()),
                        people(service.getPricedOut(CareType.CHILDCARE)),
                        people(service.getPricedOut(CareType.GENERAL)),
                        people(service.getPricedOut(CareType.SENIOR)))
                : String.format("Fees at x%.2f the founding fee, and nobody was priced out of care this month.",
                        service.getFeeScale());
    }

    /**
     * The old Health books, every line: what care charges for, what it costs,
     * where the money goes. AFTER LOADING A SAVE FROM BEFORE 0.7.46 the
     * month's patients are not known (Healthcare's served[] was not saved
     * until A3), so "seen" and "raised" read "—" until a month runs, where
     * they read nought beside the saved fees.
     */
    VBox healthBooksStatement() {
        Healthcare service = ui.game.getHealthcare();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] wages = ui.game.getPopulationManager().getWagesPerType();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        boolean measured = !healthNotRunYet();
        final int cell = narrow() ? Palette.SIZE_BODY : Palette.SIZE_LABEL;
        VBox column = narrow() ? Kept.column(3) : column();

        column.getChildren().add(sHead("What care charges for"));
        javafx.scene.layout.GridPane earns = grid(narrow() ? new double[] {150, 90, 110, 110} : new double[] {124, 86, 82, 96}, rightAfterFirst(4));
        tableHead(earns, cell, "care", "seen", "fee each", "raised");
        CareType[] living = {CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR};
        int line = 1;
        for (CareType care : living) {
            earns.add(gridCell(care.getLabel(), Palette.TEXT_BODY, cell, false), 0, line);
            earns.add(gridCell(measured ? people(service.getServed(care)) : "—", Palette.TEXT_BODY,
                    cell, true), 1, line);
            earns.add(gridCell(cash(service.feeNow(care)), Palette.TEXT_MUTED, cell, true), 2, line);
            earns.add(gridCell(measured ? tightMoney(toDollars(service.feesFrom(care))) : "—",
                    Palette.TEXT_BODY, cell, true), 3, line);
            line++;
        }
        earns.add(gridCell("burials", Palette.TEXT_BODY, cell, false), 0, line);
        earns.add(gridCell(people(service.getBurials()), Palette.TEXT_BODY, cell, true), 1, line);
        earns.add(gridCell(cash(service.feeNow(CareType.BURIAL)), Palette.TEXT_MUTED, cell, true), 2, line);
        earns.add(gridCell(tightMoney(toDollars(service.getBurials() * service.feeNow(CareType.BURIAL))),
                Palette.TEXT_BODY, cell, true), 3, line);
        line++;
        earns.add(gridCell("cremations", Palette.TEXT_BODY, cell, false), 0, line);
        earns.add(gridCell(people(service.getCremations()), Palette.TEXT_BODY, cell, true), 1, line);
        earns.add(gridCell(cash(service.feeNow(CareType.CREMATION)), Palette.TEXT_MUTED, cell, true), 2, line);
        earns.add(gridCell(tightMoney(toDollars(service.getCremations() * service.feeNow(CareType.CREMATION))),
                Palette.TEXT_BODY, cell, true), 3, line);
        column.getChildren().add(earns);
        if (!measured) {
            column.getChildren().add(Kept.scope("not measured", () -> sNote("This city was loaded and no month has run since: who was "
                    + "treated is counted when a month runs, so \"seen\" and \"raised\" wait for it. The month's "
                    + "treatment fees below were kept by the save.")));
        }

        column.getChildren().add(bookRow("Treatment fees", service.getTreatmentFees(), null));
        column.getChildren().add(bookRow("Funeral fees", service.getFuneralFees(), null));
        column.getChildren().add(sTotal("Fees collected", tightMoney(toDollars(service.getFees())), null));
        column.getChildren().add(sNote(pricedOutWords()));

        /* ------------------------------ what it costs ------------------------------ */
        column.getChildren().add(sHead("What it costs"));
        column.getChildren().add(bookRow("Wages", -service.getPayroll(), null));
        column.getChildren().add(bookRow("Buildings", -service.getUpkeep(), null));
        column.getChildren().add(sTotal("Gross cost", tightMoney(toDollars(-service.getGrossCost())), null));
        column.getChildren().add(bookRow("Fees back", service.getFees(), null));
        column.getChildren().add(sTotal(service.getNetCost() > 0 ? "Net cost to the city" : "Net surplus to the city", tightMoney(toDollars(-service.getNetCost())), null));
        column.getChildren().add(sNote(String.format(
                "Fees cover %.0f%% of it. A hospital is not trying to make money — what "
                + "the rest buys is on the four pages behind this one, in deaths avoided "
                + "and work done.", service.getCostRecovery() * 100)));

        /* --------------------------- where the money goes --------------------------- */
        column.getChildren().add(sSub("Which kind of care the money goes on"));
        javafx.scene.layout.GridPane split = grid(narrow() ? new double[] {110, 76, 96, 96, 92} : new double[] {124, 78, 86, 82, 90}, rightAfterFirst(5));
        tableHead(split, cell, "care", "places", "wages", "buildings", "net");
        line = 1;
        double namedCost = 0;
        for (CareType care : new CareType[]{CareType.GENERAL, CareType.CHILDCARE, CareType.SENIOR,
                                            CareType.BURIAL, CareType.CREMATION}) {
            double pay = bm.getCarePayroll(care, wages, staffing);
            double keep = bm.getCareUpkeep(care);
            if (pay <= 0 && keep <= 0 && bm.getCareCapacity(care) <= 0) continue;
            namedCost += pay + keep;
            double back = care == CareType.BURIAL ? service.getBurials() * service.feeNow(care)
                    : care == CareType.CREMATION ? service.getCremations() * service.feeNow(care)
                    : service.feesFrom(care);
            double net = pay + keep - back;
            // Kept (KP2): a kind of care that drops out of the table takes its own cells with it.
            final int at = line;
            Kept.scope(care, () -> {
                split.add(gridCell(care.getLabel(), Palette.TEXT_BODY, cell, false), 0, at);
                split.add(gridCell(people(bm.getCareCapacity(care)), Palette.TEXT_BODY, cell, true), 1, at);
                split.add(gridCell(tightMoney(toDollars(pay)), Palette.TEXT_BODY, cell, true), 2, at);
                split.add(gridCell(tightMoney(toDollars(keep)), Palette.TEXT_BODY, cell, true), 3, at);
                split.add(gridCell(measured || care == CareType.BURIAL || care == CareType.CREMATION
                        ? tightMoney(toDollars(-net)) : "—", Palette.TEXT_BODY, cell, true), 4, at);
            });
            line++;
        }
        column.getChildren().add(split);
        column.getChildren().add(sNote(
                "Wages here are the posts each building holds, discounted by how many of "
                + "them are filled — the same figure the coverage pages are discounted by, "
                + "so an understaffed ward is cheap and useless at the same time."));

        /*
         * THE ENDOWMENT, which has no building and therefore no cost. Worth a
         * line, because a player reading this table and adding it up will be
         * short of the gross cost by exactly the founding capacity's share and
         * will go looking for the missing money.
         */
        double gap = service.getGrossCost() - namedCost;
        if (Math.abs(toDollars(gap)) > 1) {
            column.getChildren().add(Kept.scope("gap", () -> sLine("Not in the table above", tightMoney(toDollars(gap)), Palette.TEXT_MUTED)));
            column.getChildren().add(Kept.scope("gap note", () -> sNote(
                    "Healthcare buildings that provide no care type of their own, and the "
                    + "doctor, nursery, almshouse and churchyard the city was founded with "
                    + "— those have capacity and no payroll, which is why the coverage "
                    + "pages count them and this table does not.")));
        }
        return column;
    }

    /* -------------------------------- EDUCATION -------------------------------- */

    /**
     * Education's books, in both forms (UX9), as Health's: what the schools cost against what comes back as a chart, and
     * under it the statement, open, every line with its amount. With no school and nothing spent, one line and no chart.
     */
    void educationBooksPage(VBox page) {
        Education schools = ui.game.getEducation();
        if (educationBooksEmpty()) {
            page.getChildren().add(Kept.scope("nothing", () -> PanelPieces.nothing(noSchoolStands() ? EDUCATION_BOOKS_NOTHING
                    : onlyFoundingSchools() ? EDUCATION_BOOKS_FOUNDING : EDUCATION_BOOKS_NOT_RUN)));
            return;
        }
        String dial = "the subsidy dial is at " + pct(schools.getTuitionSubsidy());
        page.getChildren().add(Kept.scope("cost head", () -> narrow()
                ? PanelPieces.heading("WHAT THE SCHOOLS COST, AND WHO PAYS THE TUITION", null, dial)
                : sectionHead("WHAT THE SCHOOLS COST, AND WHO PAYS THE TUITION", null, hint(dial))));
        page.getChildren().add(Kept.scope("cost", () -> moneyBars("they cost",
                List.of(new Slice("teachers", schools.getPayroll(), Palette.MONEY),
                        new Slice("buildings", schools.getUpkeep(), Palette.MONEY_LIGHT)),
                // Only the households' part comes back: what the city forgave is tuition it did not charge (the line under the bar says it).
                "tuition back",
                List.of(new Slice("households paid", schools.getFees(), Palette.PEOPLE)),
                bottomLine(tightMoney(toDollars(-schools.getNetCost())), schools.getNetCost() > 0 ? "net cost to the city a month" : "net surplus to the city a month",
                        schools.getGrossCost() > 0 ? pct(schools.getCostRecovery()) + " comes back in tuition" : "the founding schools cost it nothing",
                        Palette.TEXT_HEAD))));
        page.getChildren().add(Kept.scope("forgave", () -> infoLine("What the city forgave is tuition it did not charge, not a cost: "
                        + money(schools.getSubsidy()) + " this month",
                "The schools ARE the city, so the subsidy is the city declining to bill itself - forgone revenue, "
                + "not a second cheque. It is not in the cost (Education.getGrossCost() is staff and buildings); a "
                + "higher subsidy means less tuition collected, so the city recovers less of the same cost.",
                false, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.WIDE : 900)));
        // UX9: the books themselves are on the page, not behind "details": every line, with its amount.
        page.getChildren().add(Kept.scope("statement", this::educationBooksStatement));
    }

    /** Whether the schools' books hold nothing: nothing spent, no tuition billed and none forgiven. */
    boolean educationBooksEmpty() {
        Education schools = ui.game.getEducation();
        return schools.getGrossCost() <= 0 && schools.getFees() <= 0 && schools.getSubsidy() <= 0;
    }

    /** ...and the one line it is: no school standing, the founding schools alone, or a school standing in a loaded city that has not run a month. */
    static final String EDUCATION_BOOKS_NOTHING = "No school stands; nothing is spent.",
            EDUCATION_BOOKS_FOUNDING = "Only the founding schools stand: they cost the city nothing.",
            EDUCATION_BOOKS_NOT_RUN = "Nothing is spent on the schools yet: advance a month and the books fill in.";

    /**
     * The old Education books, every line but two: "Tuition the city covers"
     * listed as a cost and the alert that the subsidy was counted twice. The
     * model stopped counting it (Education.getGrossCost()), so the lines over
     * "Gross cost" no longer added up to it, and the alert compared a figure
     * with itself.
     */
    VBox educationBooksStatement() {
        Education schools = ui.game.getEducation();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] wages = ui.game.getPopulationManager().getWagesPerType();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double subsidy = schools.getTuitionSubsidy();
        // UX9: both forms at a table's least type (the label's), the panel's at the body's, as Health's books.
        final int cell = narrow() ? Palette.SIZE_BODY : Palette.SIZE_LABEL;
        VBox column = narrow() ? Kept.column(3) : column();

        column.getChildren().add(sHead("What tuition raises"));
        javafx.scene.layout.GridPane fees = grid(narrow() ? new double[] {150, 62, 70, 100, 90} : new double[] {130, 74, 74, 84, 84}, rightAfterFirst(5));
        tableHead(fees, cell, "course", "in class", "a seat", "households", "the city");
        int line = 1;
        double billed = 0;
        for (EducationType course : EducationType.values()) {
            if (course == EducationType.NONE) continue;
            double students = schools.getEnrolled(course);
            if (students < .5) continue;
            double charge = schools.feeFor(course) * students;
            billed += charge;
            // Kept (KP2): a course that empties takes its own cells with it.
            final int at = line;
            Kept.scope("fees " + course, () -> {
                fees.add(gridCell(course.getLabel(), Palette.TEXT_BODY, cell, false), 0, at);
                fees.add(gridCell(people(students), Palette.TEXT_BODY, cell, true), 1, at);
                fees.add(gridCell(cash(schools.feeFor(course)), Palette.TEXT_MUTED, cell, true), 2, at);
                fees.add(gridCell(tightMoney(toDollars(charge * (1 - subsidy))), Palette.TEXT_BODY, cell, true), 3, at);
                fees.add(gridCell(tightMoney(toDollars(charge * subsidy)), Palette.ACCENT, cell, true), 4, at);
            });
            line++;
        }
        if (line == 1) {
            column.getChildren().add(Kept.scope("nobody", () -> sentence("Nobody is in a classroom this month, so nothing was billed.", Palette.TEXT_MUTED)));
        } else {
            column.getChildren().add(fees);
        }
        column.getChildren().add(bookRow("Billed in tuition", billed, null));
        column.getChildren().add(bookRow("Households paid", schools.getFees(), null));
        column.getChildren().add(bookRow("The city forgave", schools.getSubsidy(), Palette.ACCENT));
        column.getChildren().add(sNote(String.format(
                "The subsidy dial is at %.0f%%, so that is the split. It is one dial for "
                + "every course in the city.", subsidy * 100)));

        /* ------------------------------ what it costs ------------------------------ */
        column.getChildren().add(sHead("What it costs"));
        column.getChildren().add(bookRow("Teachers", -schools.getPayroll(), null));
        column.getChildren().add(bookRow("Buildings", -schools.getUpkeep(), null));
        column.getChildren().add(sTotal("Gross cost", tightMoney(toDollars(-schools.getGrossCost())), null));
        column.getChildren().add(bookRow("Tuition collected", schools.getFees(), null));
        column.getChildren().add(sTotal(schools.getNetCost() > 0 ? "Net cost to the city" : "Net surplus to the city", tightMoney(toDollars(-schools.getNetCost())), null));
        column.getChildren().add(sNote(String.format("Tuition covers %.0f%% of it.", schools.getCostRecovery() * 100)));

        /* --------------------------- where the money goes --------------------------- */
        column.getChildren().add(sSub("Which schools the money goes on"));
        javafx.scene.layout.GridPane split = grid(narrow() ? new double[] {150, 60, 90, 90, 90} : new double[] {130, 74, 86, 82, 90}, rightAfterFirst(5));
        tableHead(split, cell, "course", "seats", "teachers", "buildings", "net");
        line = 1;
        for (EducationType course : EducationType.values()) {
            if (course == EducationType.NONE) continue;
            double pay = bm.getSchoolPayroll(course, wages, staffing);
            double keep = bm.getSchoolUpkeep(course);
            if (pay <= 0 && keep <= 0) continue;
            double back = schools.feeFor(course) * schools.getEnrolled(course) * (1 - subsidy);
            double net = pay + keep - back;
            final int at = line;
            Kept.scope("split " + course, () -> {
                split.add(gridCell(course.getLabel(), Palette.TEXT_BODY, cell, false), 0, at);
                split.add(gridCell(people(bm.getBuiltEducationPlaces()[course.ordinal()]), Palette.TEXT_BODY, cell, true), 1, at);
                split.add(gridCell(tightMoney(toDollars(pay)), Palette.TEXT_BODY, cell, true), 2, at);
                split.add(gridCell(tightMoney(toDollars(keep)), Palette.TEXT_BODY, cell, true), 3, at);
                split.add(gridCell(tightMoney(toDollars(-net)), Palette.TEXT_BODY, cell, true), 4, at);
            });
            line++;
        }
        if (line > 1) column.getChildren().add(split);
        column.getChildren().add(sNote(
                "A course with seats and no students still costs its teachers and its "
                + "upkeep every month — which is what makes a school built in the wrong "
                + "city expensive rather than merely idle."));
        return column;
    }

    /* -------------------------------- UTILITIES -------------------------------- */

    /** Whether the utilities' books hold nothing: nothing sold, no wages, nothing bought. */
    boolean utilityBooksEmpty() {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        return uh.getElectricityRevenue() == 0 && uh.getElectricityPayroll() == 0 && uh.getWaterRevenue() == 0 && uh.getWaterPayroll() == 0
                && uh.getFuelBill() == 0 && uh.getPowerBought() == 0 && uh.getWaterPowerPaid() == 0;
    }

    /** ...and the one line it is. */
    static final String UTILITY_BOOKS_NOTHING = "The plants sell nothing and cost nothing this month.";

    /**
     * Why power sold nothing while load is billed (UX9), or null while it sold something or billed nothing: sales are the kWh
     * served at the month's clearing price, and the price is nothing while the founding grid, which runs free, makes all of it.
     */
    String powerSalesWords(UtilitiesHandler uh) {
        if (uh.getElectricityRevenue() != 0 || !(uh.getBilledElectricityDraw() > 0)) return null;
        return uh.getPricePerWatt() <= 0
                ? "Power sells at the month's clearing price, and it cleared at " + tightMoney(0) + ": the founding grid runs free. "
                        + power(uh.getBilledElectricityDraw()) + " is billed, and nothing is charged for it."
                : "Nothing was sold: none of the " + power(uh.getBilledElectricityDraw()) + " billed was served this month.";
    }

    /** The share of a draw that is billed: the measured share, where the books said "four fifths" (0.7.28). */
    static double billedShare(double billed, double draw) { return draw > 0 ? billed / draw : 0; }

    /* --------------------------------- SAFETY --------------------------------- */

    /**
     * What safety costs, in both forms (UX9): the police against the prisons as two bars, and under them the statement, open, every
     * line with its amount, and what crime took. With no police station and no prison standing, one line instead of the bars and the
     * costs - the founding constabulary, which nobody pays, said in it.
     */
    void safetyBooksPage(VBox page) {
        Crime crime = ui.game.getCrime();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] wages = ui.game.getPopulationManager().getWagesPerType();
        double[] staffing = ui.game.getPopulationManager().getJobFillRate();
        double policePay = bm.getSafetyPayroll(SafetyType.POLICE, wages, staffing);
        double policeKeep = bm.getSafetyUpkeep(SafetyType.POLICE);
        double prisonPay = bm.getSafetyPayroll(SafetyType.PRISON, wages, staffing);
        double prisonKeep = bm.getSafetyUpkeep(SafetyType.PRISON);
        String founding = foundingWords();

        if (crime.getGrossCost() <= 0) {
            page.getChildren().add(Kept.scope("nothing", () -> PanelPieces.nothing(safetyBooksNothing() + (founding == null ? "" : " " + capital(founding) + "."))));
        } else {
            final String nofees = "no fees: the city pays all of it";
            page.getChildren().add(Kept.scope("cost head", () -> narrow() ? PanelPieces.heading("WHAT SAFETY COSTS", null, nofees)
                    : sectionHead("WHAT SAFETY COSTS", null, hint(nofees))));
            page.getChildren().add(Kept.scope("cost", () -> moneyBars("the police",
                    List.of(new Slice("police wages", policePay, Palette.MONEY),
                            new Slice("police buildings", policeKeep, Palette.MONEY_LIGHT)),
                    "the prisons",
                    List.of(new Slice("prison wages", prisonPay, Palette.PEOPLE),
                            new Slice("prison upkeep, food included", prisonKeep, Palette.PEOPLE_LIGHT)),
                    bottomLine(tightMoney(toDollars(-crime.getGrossCost())), "cost to the city a month",
                            perHead(crime, policePay + policeKeep, prisonPay + prisonKeep), Palette.TEXT_HEAD))));
        }
        String took = "Crime took " + money(crime.getStolenFromHouseholds()) + " from households and "
                + money(crime.getStolenFromBusinesses()) + " from businesses this month";
        page.getChildren().add(Kept.scope("stolen", () -> infoLine(took,
                "A theft moves money; it does not destroy it. What the businesses lose shows on"
                + " their cash flow as its own line.", false, Palette.SIZE_BODY, Palette.TEXT_LABEL, narrow() ? PanelPieces.WIDE : 900)));
        // UX9: the books themselves are on the page, not behind "details": every line, with its amount.
        page.getChildren().add(Kept.scope("statement", () -> safetyBooksStatement(policePay, policeKeep, prisonPay, prisonKeep)));
    }

    /** What the safety books say with nothing spent on a station or a cell, one line: that none stands, or, where one does, that its month cost nothing. */
    String safetyBooksNothing() { return noneStands(t -> t.getSafety() != SafetyType.NONE) ? SAFETY_BOOKS_NOTHING : SAFETY_BOOKS_NOT_RUN; }

    static final String SAFETY_BOOKS_NOTHING = "No police station or prison stands; nothing is spent.",
            SAFETY_BOOKS_NOT_RUN = "Nothing was spent on the police or the prisons this month.";

    private static String capital(String words) { return words.substring(0, 1).toUpperCase() + words.substring(1); }

    /** The books' statement, every line, in both forms; the cost lines only while something is spent. */
    private VBox safetyBooksStatement(double policePay, double policeKeep, double prisonPay, double prisonKeep) {
        Crime crime = ui.game.getCrime();
        boolean spent = crime.getGrossCost() > 0;
        return sColumn(
                spent ? Kept.scope("costs", () -> sColumn(
                        sHead("What it costs"),
                        bookRow("Police wages", -policePay, null),
                        bookRow("Police buildings", -policeKeep, null),
                        bookRow("Prison wages", -prisonPay, null),
                        bookRow("Prison upkeep, food included", -prisonKeep, null),
                        sTotal("Cost to the city", tightMoney(toDollars(-crime.getGrossCost())), null),
                        crime.getOfficers() > 0 ? Kept.scope("per head", () -> sNote(perHead(crime, policePay + policeKeep, prisonPay + prisonKeep) + ".")) : null)) : null,
                sHead("What crime cost the city's people"),
                bookRow("Stolen from households", -crime.getStolenFromHouseholds(), null),
                bookRow("Stolen from businesses", -crime.getStolenFromBusinesses(), null),
                bookRow("...handed to the offenders' households", crime.getStolen(), null),
                sNote("A theft moves money; it does not destroy it. What the businesses lose shows on"
                        + " their cash flow as its own line."));
    }

    /**
     * "$X an officer on shift a year, and $Y a prisoner a year" - the officers past the founding constabulary, which costs nothing;
     * while the police cost nothing it says so instead (foundingWords()), not "$0 an officer" with four on shift (UX9).
     */
    String perHead(Crime crime, double police, double prisons) {
        if (crime.getOfficers() <= 0) return null;
        String prisoner = crime.prisoners() >= .5 ? tightMoney(toDollars(prisons * 12 / crime.prisoners())) + " a prisoner a year" : null;
        String founding = foundingWords();
        if (founding != null) return founding + (prisoner == null ? "" : ", and " + prisoner);
        return String.format("%s an officer on shift a year, and %s",
                tightMoney(toDollars(police * 12 / Math.max(1, crime.getOfficers() - SafetyType.POLICE.foundingCapacity()))),
                prisoner == null ? "nothing a prisoner a year" : prisoner);
    }

    /* =====================================================================
       UTILITIES AND SAFETY IN BOTH FORMS (UX20, C; mockups 7 and 8)

       Utilities is Overview, Power and Water; Safety is one page, what was Overview, Police, Prisons and Books.
       Each is drawn once for the panel (PanelPieces.CARD_WIDE) and for Wide (bars filling the page): a head (the
       page's big figure and four companions), the alarms with their mends, then groups with an icon each. Every
       node goes through Kept, every figure through a public getter.

       Neither has a Books tab: the bill is the page's last line, and "The books, wide" opens today's sheet
       (utilityBooksPage, safetyBooksPage) in Wide, by that door only (openUtilityBooks(), openSafetyBooks()).
       ===================================================================== */

    /** Utilities' pages after the overview (UX20): the power's and the water's. */
    static final String POWER_PAGE = "Power", WATER_PAGE = "Water";

    /** The share of the month's crimes that a reason homes mend (no home, crowding) must make before Safety raises an alarm of its own: a quarter of them. */
    static final double HOMES_ALARM_SHARE = .25;

    /** The wide page's utilities, as the panel's. */
    void utilityPage(VBox page, List<CityNeeds.Need> all, List<Event> events) { utilityPanel(page, all, events); }

    /** The wide page's safety, as the panel's. */
    void safetyPage(VBox page, List<CityNeeds.Need> all, List<Event> events) { safetyPanel(page, all, events); }

    /** The door to the Utilities books sheet (UX20): Utilities has no Books tab, so the sheet is reached from the money line and opens wide. */
    void openUtilityBooks() { openBooksSheet("Utilities"); }

    /** The door to the Safety books sheet (UX20): Safety has no Books tab, so the sheet is reached from the bill's line and opens wide. */
    void openSafetyBooks() { openBooksSheet("Safety"); }

    private void openBooksSheet(String area) {
        serviceArea = area;
        servicePage = BOOKS;
        atTop = true;
        ui.innerScrollAt.remove("showServicesStatsMenu:body");
        if (narrow() && ui.frame != null) ui.frame.widen(true);
        else showServicesStatsMenu();
    }

    /** A sum of money in thousands, as a figure: "$7.56B", "-$618M". */
    private static String tm(double thousands) { return tightMoney(toDollars(thousands)); }

    /** What power nets from outside the city: the books' net income (getElectricityIncome() carries the water works' payment to it) less that payment, which is made inside the city and counts nowhere in the treasury. */
    static double powerNetOutside(UtilitiesHandler uh) { return uh.getElectricityIncome() - uh.getWaterPowerPaid(); }

    /** ...and what water nets from outside: its books' net income (less the same payment) with the payment put back. */
    static double waterNetOutside(UtilitiesHandler uh) { return uh.getWaterIncome() + uh.getWaterPowerPaid(); }

    /** One of Utilities' pages in either form (UX20): the overview, the power's page, the water's, or the books sheet by its door. */
    void utilityPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        switch (servicePage) {
            case POWER_PAGE -> powerPagePanel(page, all, events);
            case WATER_PAGE -> waterPagePanel(page, all, events);
            case BOOKS      -> { if (narrow()) figuresRow(page, all); utilityBooksPage(page); }
            default         -> utilityOverviewPanel(page, all, events);
        }
    }

    /** The overview (mockup 7): the head, the alarms, power and water as cards, who draws them, how the power ran, and the money. */
    private void utilityOverviewPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Utilities", events);
        page.getChildren().add(Kept.scope("head", () -> utilityHead(all)));
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(utilityAlarms(all), "The plants make what the city asks, and the wires carry it.")));
        page.getChildren().add(Kept.scope("enough", () -> healthGroup(Icons.UTILITIES, "Is there enough for what the city draws", "the tick is what the city asks", null,
                supplyCards(all))));
        page.getChildren().add(Kept.scope("draws", () -> utilityDrawsGroup(all)));
        page.getChildren().add(Kept.scope("ran", this::powerRanGroup));
        page.getChildren().add(Kept.scope("money", this::utilityMoneyGroup));
    }

    /** The overview's head: the share of the load delivered, with the power, the water, what the grid left unserved and what they earn beside it. */
    private VBox utilityHead(List<CityNeeds.Need> all) {
        ServicesManager services = ui.game.getServicesManager();
        UtilitiesHandler uh = services.getUtilitiesHandler();
        PowerStory power = powerStory(all);
        CityNeeds.Need row = need(all, CityNeeds.Kind.POWER, null, null);
        CityNeeds.Served water = met(need(all, CityNeeds.Kind.WATER, null, null));
        PowerView.View grid = PowerView.of(ui.game);
        double asked = uh.getConsumption(), made = uh.getProduction(), net = services.getServiceNetIncome();
        boolean nothing = !(asked > 0) && !(made > 0);
        boolean wires = row != null && row.wires();
        String says = nothing ? "No plant stands and nothing is asked of the grid yet."
                : "The plants make " + Money.power(made) + " against the " + Money.power(asked) + " the city asks"
                + (power.left() ? (made >= asked ? ", yet " : ", and ") + (wires ? "the wires carried " : "the month delivered ")
                        + CityNeeds.servedPct(power.delivered()) + " of its load: " + energy(grid.unservedKwh()) + " went unserved."
                        : "; every MWh asked of the grid was delivered.");
        List<Companion> beside = new ArrayList<>();
        beside.add(new Companion("Power", power.served().figure(), BuildScreen.servedTone(power.served()), "at the peak"));
        beside.add(new Companion("Water", water.figure(), BuildScreen.servedTone(water), BuildScreen.servedWords(water)));
        beside.add(new Companion("Unserved", energy(grid.unservedKwh()), grid.unservedKwh() >= .5 ? Palette.BAD : Palette.TEXT_HEAD,
                grid.cleared() ? "of " + energy(grid.askedKwh()) + " asked" : "no month has cleared yet"));
        beside.add(new Companion("They earn", tm(net), net < 0 ? Palette.MONEY_OUT : Palette.MONEY, "a month"));
        return healthHead(Icons.UTILITIES, "Power delivered", nothing ? "—" : CityNeeds.servedPct(power.delivered()),
                BuildScreen.servedTone(power.served()), "of the load asked", says, beside);
    }

    /** The overview's alarms (mockup 7): the power short at the peak, by the wires where that is the cause, and the water when it is tight or short; each with its Build. */
    private List<Node> utilityAlarms(List<CityNeeds.Need> all) {
        List<Node> out = new ArrayList<>();
        PowerStory power = powerStory(all);
        if (!power.served().enough()) out.add(Kept.scope("power", () -> powerAlarm(all, power)));
        for (UtilityRow r : utilityRows(all)) {
            if ("water".equals(r.key()) && !r.served().enough()) out.add(Kept.scope("water", () -> waterAlarm(r)));
        }
        return out;
    }

    /** The power's alarm: the gap at the peak and its cause, where the model names one: the wires, whose units carry less of the peak than the plants make. */
    private HBox powerAlarm(List<CityNeeds.Need> all, PowerStory power) {
        CityNeeds.Need row = need(all, CityNeeds.Kind.POWER, null, null);
        PowerView.View grid = PowerView.of(ui.game);
        double gap = row == null ? 0 : row.b() - row.a();
        boolean wires = row != null && row.wires();
        String tone = BuildScreen.servedTone(power.served());
        if (gap > 0) {
            String thrown = grid.curtailedKwh() >= .5 ? ": " + energy(grid.curtailedKwh()) + " made this month was thrown away" : "";
            return PanelPieces.alarm(wires ? Icons.PYLON : Icons.UTILITIES, tone, Money.power(gap), "short at the peak" + (wires ? ", by the wires" : ""),
                    wires ? "the grid's units carry less of the peak than the plants make" + thrown
                            : "the plants make less than the city asks at the peak hour" + thrown,
                    buildFor(BuildAdvice.Measure.of(wires ? BuildAdvice.Kind.GRID : BuildAdvice.Kind.POWER)));
        }
        return PanelPieces.alarm(Icons.UTILITIES, tone, energy(grid.unservedKwh()), "of the month's load went unserved",
                "the peak hour is met, a block of the month is not: the Power page has each block",
                buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.POWER)));
    }

    /** The water's alarm: the units spare while it is tight, or short; its figures and the limit that holds the plants back. */
    private HBox waterAlarm(UtilityRow r) {
        boolean spare = r.now() >= r.asked();
        String why = people(r.now()) + " made for " + people(r.asked()) + " asked; " + people(r.could()) + " at full staff" + (r.limit() == null ? "" : " · " + r.limit());
        return PanelPieces.alarm(Icons.DROP, BuildScreen.servedTone(r.served()), people(Math.abs(r.now() - r.asked())),
                spare ? "units of water spare" + (r.served().word() == null ? "" : ": " + r.served().word()) : "units of water short", why,
                buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.WATER)));
    }

    /** Power and water as cards (mockup 7): each its ring, its bar with the city's ask as the tick, how short or spare it is, and its page on a click. */
    private Node[] supplyCards(List<CityNeeds.Need> all) {
        List<Node> cards = new ArrayList<>();
        for (UtilityRow r : utilityRows(all)) cards.add(Kept.scope(r.key(), () -> supplyCard(r)));
        return cards.toArray(new Node[0]);
    }

    private VBox supplyCard(UtilityRow r) {
        Node ring = PanelPieces.ring(r.served().arc(), r.tone(), r.figure());
        String page = "power".equals(r.key()) ? POWER_PAGE : WATER_PAGE;
        return PanelPieces.ringRow(ring, r.icon(), Palette.PEOPLE, r.name(), r.info(), PanelPieces.buildFor(r.go()), () -> open("Utilities", page),
                "The " + r.name().toLowerCase() + ": click for its page.",
                PanelPieces.sentence(r.figureWords(), Palette.TEXT_HEAD),
                capacityBar(r, cardWide() == 0 ? 0 : PanelPieces.BESIDE_RING, 12),
                PanelPieces.note(capacityWords(r), Palette.TEXT_LABEL),
                r.limit() == null ? null : Kept.scope("limit", () -> PanelPieces.note(r.limit(), Palette.WARN)),
                PanelPieces.sentence(r.shortWords(), Palette.TEXT_HEAD));
    }

    /** Who draws the power and the water, one bar each: homes are not billed for either, said once. */
    private VBox utilityDrawsGroup(List<CityNeeds.Need> all) {
        List<Node> body = new ArrayList<>();
        for (UtilityRow r : utilityRows(all)) {
            String total = r.name() + ", " + ("power".equals(r.key()) ? Money.power(r.asked()) : people(r.asked()) + " units");
            body.add(Kept.scope(r.key() + " label", () -> PanelPieces.note(total, Palette.TEXT_LABEL)));
            body.add(Kept.scope(r.key() + " draws", () -> liveCauses(r.draws(), cardWide(), 10, r.unit())));
        }
        return healthGroup(Icons.ARRIVE, "Who draws it", "homes are not billed for either", null, body.toArray(new Node[0]));
    }

    /** The month's power as one bar (delivered, lost on the wires, unserved) with generation, curtailment and the price as chips. */
    private VBox powerRanGroup() {
        PowerView.View v = PowerView.of(ui.game);
        if (!v.cleared()) {
            return healthGroup(Icons.PYLON, "How the power ran, this month", null, null,
                    PanelPieces.sentence("No month has cleared yet. Businesses still use the founding tariff.", Palette.TEXT_MUTED));
        }
        // "Lost on the wires" is the model's generated energy less what it delivered (PowerView has no total for it): both are its getters.
        List<Part> ran = List.of(Part.of("delivered", v.deliveredKwh(), Palette.PEOPLE),
                Part.of("lost on the wires", Math.max(0, v.generatedKwh() - v.deliveredKwh()), Palette.TEXT_MUTED),
                Part.of("unserved", v.unservedKwh(), Palette.BAD));
        javafx.scene.layout.FlowPane chips = Kept.flow(6, 6);
        chips.getChildren().add(Kept.scope("generated", () -> PanelPieces.iconChip("generated " + energy(v.generatedKwh()), Palette.TEXT_LABEL, Icons.GENERATOR)));
        boolean thrown = v.curtailedKwh() >= .5;
        chips.getChildren().add(Kept.scope("curtailed", () -> PanelPieces.iconChip("curtailed " + energy(v.curtailedKwh()) + (thrown ? ": made and thrown away" : ""),
                thrown ? Palette.WARN : Palette.TEXT_LABEL, Icons.PYLON)));
        chips.getChildren().add(Kept.scope("price", () -> PanelPieces.iconChip("cleared at " + priceRange(v), Palette.TEXT_LABEL, Icons.COIN)));
        return healthGroup(Icons.PYLON, "How the power ran, this month", energy(v.askedKwh()) + " asked", null,
                Kept.scope("bar", () -> liveCauses(ran, cardWide(), 14, ServicesScreen::energy)), chips);
    }

    /** The prices the month's six blocks cleared at: one where they agree, "from" and "to" where they do not. */
    private static String priceRange(PowerView.View v) {
        double lo = Double.MAX_VALUE, hi = 0;
        for (PowerView.Half h : v.halves()) { lo = Math.min(lo, h.price()); hi = Math.max(hi, h.price()); }
        if (v.halves().isEmpty()) return powerPrice(0);
        return hi - lo > Math.abs(lo) * 1e-9 ? powerPrice(lo) + " to " + powerPrice(hi) : powerPrice(lo);
    }

    /** The money line (mockup 7): what power and water net from outside the city, the internal transfer between them, and the two together; the books open wide from it. */
    private VBox utilityMoneyGroup() {
        ServicesManager services = ui.game.getServicesManager();
        UtilitiesHandler uh = services.getUtilitiesHandler();
        double net = services.getServiceNetIncome(), transfer = uh.getWaterPowerPaid();
        String words = "Power nets " + tm(powerNetOutside(uh)) + " and water " + tm(waterNetOutside(uh)) + " from outside the city"
                + (transfer != 0 ? "; power's " + tm(transfer) + " sale to the city's own water works is an internal transfer, " + tightMoney(0) + " together" : "")
                + ". Together " + tm(net) + ".";
        Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_BODY);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.COIN, net < 0 ? Palette.MONEY_OUT : Palette.MONEY, 14), said,
                Pieces.doorPill("The books, wide", Icons.EXPAND, Palette.ACCENT, this::openUtilityBooks));
        line.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(6, PanelPieces.groupHead(Icons.BANKNOTE, net < 0 ? Palette.MONEY_OUT : Palette.MONEY, "The money", tm(net) + " a month", null), card(line));
    }

    /* ------------------------------- the power's page ------------------------------- */

    private void powerPagePanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Utilities", events);
        page.getChildren().add(Kept.scope("head", () -> powerHead(all)));
        page.getChildren().add(Kept.scope("plants", () -> {
            double made = ui.game.getServicesManager().getUtilitiesHandler().getProduction();
            return plantsGroup("The plants", Icons.GENERATOR, BuildingType.ELECTRICITY, noWorks("power plant", made > 0 ? Money.power(made) : null),
                    BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), BuildAdvice.Measure.of(BuildAdvice.Kind.GRID));
        }));
        page.getChildren().add(Kept.scope("blocks", this::blocksGroup));
        page.getChildren().add(Kept.scope("tariff", this::tariffLine));
        page.getChildren().add(Kept.scope("earns", this::powerEarnsGroup));
        page.getChildren().add(details("utilities:power", "price, billed, unbilled and staff turnout", () -> new Node[] {utilityStatement("power")}));
        page.getChildren().add(details("utilities:dispatch", "the dispatch, plant by plant", () -> new Node[] {powerDispatchFold(PowerView.of(ui.game))}));
    }

    private VBox powerHead(List<CityNeeds.Need> all) {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        PowerStory power = powerStory(all);
        CityNeeds.Need row = need(all, CityNeeds.Kind.POWER, null, null);
        PowerView.View v = PowerView.of(ui.game);
        boolean everyBlock = v.recorded() && !v.halves().isEmpty();
        for (PowerView.Half h : v.halves()) if (!(h.unservedKw() > 0)) everyBlock = false;
        String says = row != null && row.wires()
                ? "Short by the wires: the grid's units carry less of the peak than the plants make" + (everyBlock ? ", at every hour of the month" : "")
                : power.words();
        List<Companion> beside = List.of(
                new Companion("Plants", Money.power(uh.getProduction()), "at full staff " + Money.power(uh.getBaseProduction())),
                new Companion("Asked", Money.power(uh.getConsumption()), "by the city"));
        return healthHead(Icons.UTILITIES, "Power", power.served().figure(), BuildScreen.servedTone(power.served()),
                power.left() ? "served at the peak" : "served", says, beside);
    }

    /**
     * The plants (or the works) that stand, a row each with its count, and what is on site: the first measure's buildings are the
     * plants, the others' (the grid's units) are listed under them. Its Build is the first measure's.
     */
    private VBox plantsGroup(String title, String icon, BuildingType category, String none, BuildAdvice.Measure... kinds) {
        BuildingManager bm = ui.game.getBuildingManager();
        List<BuildingsStacks> built = new ArrayList<>();
        long standing = 0, most = 1;
        for (int k = 0; k < kinds.length; k++) {
            for (BuildingsStacks s : bm.getStacksView()) {
                if (s.getQuantity() <= 0 || !kinds[k].serves(s.getBuilding())) continue;
                built.add(s);
                most = Math.max(most, s.getQuantity());
                if (k == 0) standing += s.getQuantity();
            }
        }
        final long widest = most;
        List<Node> body = new ArrayList<>();
        for (BuildingsStacks s : built) body.add(Kept.scope(s.getBuilding().getName(), () -> plantRow(s.getBuilding(), s.getQuantity(), widest)));
        if (body.isEmpty()) body.add(Kept.scope("none", () -> PanelPieces.sentence(none, Palette.TEXT_LABEL)));
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox foot = Kept.row(Palette.GAP, push, buildFor(kinds[0]));
        foot.setAlignment(Pos.CENTER_LEFT);
        body.add(foot);
        int onSite = bm.getUnderConstructionByCategory(category);
        return healthGroup(icon, title, standing + " stand" + (onSite > 0 ? ", " + onSite + " on site" : ""), null, body.toArray(new Node[0]));
    }

    /** What a page says where none of its buildings stands: that, and what the founding supply makes, where it makes some. */
    private static String noWorks(String what, String made) {
        return "No " + what + " stands" + (made == null ? "." : "; the founding supply makes " + made + ".");
    }

    /** One kind of building standing: its icon and name, a bar on the widest count, and the count. */
    private HBox plantRow(BuildingsTemplate t, long quantity, long widest) {
        Label name = words(t.getName(), Palette.SIZE_BODY, Palette.TEXT_HEAD);
        name.setMinWidth(narrow() ? 150 : 190);
        name.setPrefWidth(narrow() ? 150 : 190);
        SegmentBar bar = segmentBar(List.of(Segment.of(quantity, Palette.PEOPLE)), widest, List.of(), 0, 8);
        HBox.setHgrow(bar, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, Pieces.icon(BuildingLook.icon(t), Palette.PEOPLE, 14), name, bar, figure(people(quantity), Palette.SIZE_BODY, Palette.TEXT_HEAD));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Each block of the month, the load it asked at the grid and what went unserved: "Short in every block" where each did. */
    private VBox blocksGroup() {
        PowerView.View v = PowerView.of(ui.game);
        if (!v.cleared() || !v.recorded()) {
            return healthGroup(Icons.PYLON, "The month's blocks", null, null, PanelPieces.sentence(v.cleared()
                    ? "This save did not record the dispatch's blocks. They appear after another month clears."
                    : "No month has cleared yet. Businesses still use the founding tariff.", Palette.TEXT_MUTED));
        }
        int blocks = v.halves().size(), short_ = 0;
        for (PowerView.Half h : v.halves()) if (h.unservedKw() > 0) short_++;
        String title = short_ == 0 ? "Every block was served" : short_ == blocks ? "Short in every block" : "Short in " + short_ + " of " + blocks + " blocks";
        List<Node> rows = new ArrayList<>();
        for (int s = 0; s < blocks; s++) {
            final int half = s;
            rows.add(Kept.scope("half " + s, () -> blockRow(v, half)));
        }
        return healthGroup(Icons.PYLON, title, "windy hours and calm, each block of the month", null, rows.toArray(new Node[0]));
    }

    private HBox blockRow(PowerView.View v, int half) {
        PowerView.Half h = v.halves().get(half);
        VBox name = Kept.column(0, words(h.name(), Palette.SIZE_BODY, Palette.TEXT_HEAD),
                words(String.format("%,.0f hours", h.hours()), Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        name.setMinWidth(narrow() ? 120 : 150);
        name.setPrefWidth(narrow() ? 120 : 150);
        double scale = v.peakKw();
        SegmentBar bar = segmentBar(List.of(
                new Segment(Math.max(0, h.askedKw() - h.unservedKw()), Palette.PEOPLE, false, null, null, "served " + Money.power(Math.max(0, h.askedKw() - h.unservedKw())), null),
                new Segment(h.unservedKw(), Palette.BAD, false, null, null, "unserved " + Money.power(h.unservedKw()), null)),
                scale > 0 ? scale : 1, List.of(), 0, 10);
        HBox.setHgrow(bar, Priority.ALWAYS);
        VBox unserved = Kept.column(0, figure(Money.power(h.unservedKw()), Palette.SIZE_BODY, h.unservedKw() > 0 ? Palette.BAD : Palette.TEXT_HEAD),
                words("unserved", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        unserved.setAlignment(Pos.CENTER_RIGHT);
        unserved.setMinWidth(Region.USE_PREF_SIZE);
        HBox row = Kept.row(Palette.GAP, name, bar, unserved);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The tariff line: what the blocks cleared at, and the months the dispatch, the tariffs and the bills are of. */
    private VBox tariffLine() {
        PowerView.View v = PowerView.of(ui.game);
        boolean same = priceRange(v).indexOf(" to ") < 0;
        String words = !v.cleared() ? "No month has cleared yet. Businesses still use the founding tariff."
                : (same ? "Every block cleared at " : "The blocks cleared at ") + priceRange(v) + ". Dispatch " + powerMonth(v.dispatchMonth()) + ", tariffs set "
                + powerMonth(v.struckMonth()) + ", billed " + powerMonth(v.struckMonth() < 0 ? -1 : v.struckMonth() + 1);
        Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_BODY);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.BANKNOTE, Palette.TEXT_LABEL, 14), said);
        line.setAlignment(Pos.CENTER_LEFT);
        return card(line);
    }

    /** One line of what a utility earns: its name and the sum, in the money's blue where it comes in and the spending orange where it goes out. */
    private Node earnLine(String name, double thousands) {
        return Kept.scope(name, () -> PanelPieces.line(name, tm(thousands), thousands < 0 ? Palette.MONEY_OUT : Palette.MONEY, false));
    }

    /** What power earns from outside the city, line by line, with the sale to the water works as the one separate line under it: an internal transfer. */
    private VBox powerEarnsGroup() {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        double transfer = uh.getWaterPowerPaid(), out = powerNetOutside(uh);
        List<Node> lines = new ArrayList<>();
        lines.add(earnLine("sales to business", uh.getElectricityRevenue()));
        lines.add(earnLine("wages", -uh.getElectricityPayroll()));
        if (uh.getPowerBought() != 0) lines.add(earnLine("power bought from the works", -uh.getPowerBought()));
        if (uh.getFuelLocal() != 0) lines.add(earnLine("fuel, bought in the city", -uh.getFuelLocal()));
        if (uh.getFuelImported() != 0) lines.add(earnLine("fuel, imported", -uh.getFuelImported()));
        if (uh.getUpkeepPaid() != 0) lines.add(earnLine("plant upkeep, paid abroad", -uh.getUpkeepPaid()));
        lines.add(Kept.scope("net", () -> PanelPieces.line("net income, outside the city", tm(out), out < 0 ? Palette.MONEY_OUT : Palette.MONEY, true)));
        if (transfer != 0) {
            lines.add(Kept.scope("transfer", () -> PanelPieces.line("internal transfer: sold to the water works", tm(transfer), Palette.TEXT_MUTED, false)));
            lines.add(Kept.scope("transfer note", () -> PanelPieces.note("The city's own buildings are not billed: the water works' power is paid by the water's books to the power's, "
                    + "in neither one's outside income, and the treasury never sees it.", Palette.TEXT_MUTED)));
        }
        return healthGroup(Icons.BANKNOTE, "What power earns", null, null, lines.toArray(new Node[0]));
    }

    /**
     * What is left of the old dispatch card, folded: the firm capacity against the peak, each plant's run, fuel and receipts in merit
     * order, the tariff's parts and the fuel paid. The month's head, its blocks and its price are the page's own now.
     */
    VBox powerDispatchFold(PowerView.View v) {
        VBox body = Kept.column(12);
        final double bw = narrow() ? PanelPieces.CARD_WIDE : 0;
        if (!v.cleared() || !v.recorded()) {
            body.getChildren().add(words(v.cleared() ? "This save did not record the dispatch rows or firm capacity. Those details will appear after another month clears."
                    : "No month has cleared yet. Businesses still use the founding tariff.", Palette.SIZE_BODY, Palette.TEXT_MUTED));
            return body;
        }
        body.getChildren().add(words("Load and generation include grid losses. Delivered energy is what reaches the meters.", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        if (v.firmKw() >= 0) body.getChildren().add(Kept.scope("reserve", () -> Kept.column(4,
                words("Firm capacity " + power(v.firmKw()) + " against peak " + power(v.peakKw()), Palette.SIZE_BODY, Palette.TEXT_HEAD),
                segmentBar(List.of(new Segment(v.firmKw(), Palette.PEOPLE, false, null, null, "firm " + power(v.firmKw()), null)),
                        Math.max(1, Math.max(v.firmKw(), v.peakKw())),
                        List.of(new Tick(v.peakKw(), Palette.TEXT_HEAD, 2, null, "peak " + power(v.peakKw()))), bw, 12),
                words("Firm is the build planner's staffed dependable supply; wind counts at its calm output. Nameplate is listed separately for each plant.",
                        Palette.SIZE_CAPTION, Palette.TEXT_MUTED))));
        body.getChildren().add(words("MERIT ORDER · RUN, FUEL AND RECEIPTS", Palette.SIZE_LABEL, Palette.TEXT_HEAD));
        for (PowerView.Row row : v.rows()) body.getChildren().add(Kept.scope(row.record().id(), () -> powerRun(row)));
        body.getChildren().add(words("Receipts are generation valued at each half's clearing price, before fuel, upkeep and payroll. They are not plant profit or customers' total bills.",
                Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        PowerView.Bill b = v.bill();
        body.getChildren().add(words("WHAT THE TARIFF PAYS FOR · per MWh delivered", Palette.SIZE_LABEL, Palette.TEXT_HEAD));
        body.getChildren().add(words("Energy including grid losses " + powerPrice(b.energy())
                + " · transmission " + powerPrice(b.transmission()) + " · distribution " + powerPrice(b.distribution()), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        body.getChildren().add(words("Commerce and light industry " + powerPrice(b.commerce()) + " · Heavy Industry and Mining " + powerPrice(b.industry()),
                Palette.SIZE_BODY, Palette.TEXT_HEAD));
        body.getChildren().add(words("Heavy Industry and Mining pay transmission only. Homes draw power but receive no household power bill.", Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        PowerView.Payment p = v.paid();
        body.getChildren().add(words("Fuel and variable upkeep paid " + powerMonth(p.month()) + " for dispatch " + powerMonth(p.dispatchMonth())
                + ": local fuel " + tm(p.localFuel()) + " · imported fuel " + tm(p.importedFuel()) + " · upkeep " + tm(p.upkeep()), Palette.SIZE_BODY, Palette.TEXT_LABEL));
        return body;
    }

    /* ------------------------------- the water's page ------------------------------- */

    private void waterPagePanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        eventLines(page, "Utilities", events);
        page.getChildren().add(Kept.scope("head", () -> waterHead(all)));
        page.getChildren().add(Kept.scope("plants", () -> {
            double made = ui.game.getServicesManager().getUtilitiesHandler().getWaterProduction();
            return plantsGroup("The works", Icons.DROP, BuildingType.WATER, noWorks("water works", made > 0 ? people(made) + " units" : null),
                    BuildAdvice.Measure.of(BuildAdvice.Kind.WATER));
        }));
        page.getChildren().add(Kept.scope("sources", this::waterSourcesGroup));
        page.getChildren().add(Kept.scope("earns", this::waterEarnsGroup));
        page.getChildren().add(details("utilities:water", "price, billed, unbilled and staff turnout", () -> new Node[] {utilityStatement("water")}));
    }

    private UtilityRow waterRow(List<CityNeeds.Need> all) {
        for (UtilityRow r : utilityRows(all)) if ("water".equals(r.key())) return r;
        throw new IllegalStateException("no water row");
    }

    private VBox waterHead(List<CityNeeds.Need> all) {
        UtilityRow r = waterRow(all);
        String says = firstUp(r.shortWords()) + "." + (r.limit() == null ? "" : " " + r.limit());
        List<Companion> beside = List.of(
                new Companion("Made", people(r.now()) + " units", "at full staff " + people(r.could())),
                new Companion("Asked", people(r.asked()) + " units", "by the city"));
        return healthHead(Icons.DROP, "Water", r.figure(), r.tone(), "served", says, beside);
    }

    /** Where the water comes from: the lakes' and the river's fresh water against the sea's, and the limit on the first. */
    private VBox waterSourcesGroup() {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        List<Part> from = List.of(Part.of("fresh water, treated", uh.getFreshDrawn(), Palette.PEOPLE), Part.of("the sea, desalinated", uh.getDesalOutput(), Palette.PEOPLE_LIGHT));
        String limit = CityNeeds.freshLimitLine(uh);
        List<Node> body = new ArrayList<>();
        body.add(Kept.scope("bar", () -> liveCauses(from, cardWide(), 14, v -> people(v) + " units")));
        if (limit != null) body.add(Kept.scope("limit", () -> PanelPieces.note(limit, Palette.WARN)));
        return healthGroup(Icons.DROP, "Where the water comes from", Double.isFinite(uh.getFreshCap()) ? "fresh limit " + people(uh.getFreshCap()) + " units" : "no fresh limit",
                null, body.toArray(new Node[0]));
    }

    /** What water earns from outside the city, with the power it buys of the power utility as the one separate line: an internal transfer. */
    private VBox waterEarnsGroup() {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        double transfer = uh.getWaterPowerPaid(), out = waterNetOutside(uh);
        List<Node> lines = new ArrayList<>();
        lines.add(earnLine("sales to business", uh.getWaterRevenue()));
        lines.add(earnLine("wages", -uh.getWaterPayroll()));
        lines.add(Kept.scope("net", () -> PanelPieces.line("net income, outside the city", tm(out), out < 0 ? Palette.MONEY_OUT : Palette.MONEY, true)));
        if (transfer != 0) {
            lines.add(Kept.scope("transfer", () -> PanelPieces.line("internal transfer: power bought from the power utility", tm(-transfer), Palette.TEXT_MUTED, false)));
            lines.add(Kept.scope("transfer note", () -> PanelPieces.note("The works' power is paid to the power utility, the city's own: it is in neither one's outside income, "
                    + "and the treasury never sees it.", Palette.TEXT_MUTED)));
        }
        return healthGroup(Icons.BANKNOTE, "What water earns", null, null, lines.toArray(new Node[0]));
    }

    /* ------------------------------- Safety, one page ------------------------------- */

    /** Safety's one page (mockup 8): the head, the alarms, where the crime comes from, the police, what it did, the prison where one stands, and the bill. */
    void safetyPanel(VBox page, List<CityNeeds.Need> all, List<Event> events) {
        if (BOOKS.equals(servicePage)) {
            if (narrow()) figuresRow(page, all);
            safetyBooksPage(page);
            return;
        }
        eventLines(page, "Safety", events);
        page.getChildren().add(Kept.scope("head", () -> crimeHead(all)));
        page.getChildren().add(Kept.scope("alarms", () -> alarmColumn(crimeAlarms(all), "Every crime caught is held, and the homes are enough.")));
        page.getChildren().add(Kept.scope("causes", this::causesGroup));
        page.getChildren().add(Kept.scope("police", this::policeGroup));
        page.getChildren().add(Kept.scope("did", this::didGroup));
        if (!noPrison()) page.getChildren().add(Kept.scope("prison", () -> {
            VBox inner = Kept.column(Palette.GAP);
            prisonsPage(inner);
            return inner;
        }));
        page.getChildren().add(details("safety:causes", "the reasons as a table", () -> new Node[] {causesTable()}));
        page.getChildren().add(details("safety:police", "the police as a statement", () -> new Node[] {policeStatement(policeFigures())}));
        page.getChildren().add(Kept.scope("bill", this::safetyBillGroup));
    }

    /** One station's forecast, the model's (Crime.oneMoreStation()): null with no station to build or nobody to police. */
    private Crime.Forecast stationForecast() {
        BuildingsTemplate station = ui.game.getBuildingManager().getTemplateByName("Police Station");
        return station == null ? null : ui.game.getCrime().oneMoreStation(station.getCapacity());
    }

    /** One more police station, as the model works it: "One more police station: coverage 89% → 100%, crimes a month 196.8 → 61.3"; null with no station to build or nobody to police. */
    String forecastWords() {
        Crime.Forecast f = stationForecast();
        if (f == null) return null;
        return String.format("One more police station: coverage %.0f%% → %.0f%%, crimes a month %,.1f → %,.1f",
                f.coverageNow() * 100, f.coverageWith() * 100, f.crimesNow(), f.crimesWith());
    }

    /** A group whose head says both a quiet hint and has its (i): the hint, then the (i), at the head's right (healthGroup() gives the (i) alone). */
    private VBox hintedGroup(String icon, String title, String hint, String info, Node... body) {
        if (info == null || hint == null || hint.isEmpty()) return healthGroup(icon, title, hint, info, body);
        Label said = Kept.label(hint);
        said.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        said.setWrapText(true);
        said.setMinWidth(0);
        said.setMinHeight(Region.USE_PREF_SIZE);
        said.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
        HBox right = Kept.row(6, said, Pieces.infoButton(info, false));
        right.setAlignment(Pos.CENTER_RIGHT);
        VBox c = card();
        c.getChildren().add(PanelPieces.groupHead(icon, Palette.PEOPLE, title, null, right));
        for (Node n : body) if (n != null) c.getChildren().add(n);
        return c;
    }

    /** The head: the crime a month and what makes it, with the police's cover, what they take off, the prison and the bill beside it. */
    private VBox crimeHead(List<CityNeeds.Need> all) {
        Crime crime = ui.game.getCrime();
        double vs = crime.getRateVsCanada(), without = crime.crimesWithoutPolice();
        String tone = BuildScreen.verdict(verdictOf(all, CityNeeds.Kind.CRIME));
        double[] police = policeFigures();
        Part top = null;
        for (Part p : crimeParts()) if (p.amount() > 0 && (top == null || p.amount() > top.amount())) top = p;
        Crime.Forecast more = stationForecast();
        String moved = change("crimeRate", Money::people);
        String says = people(crime.getRatePer100k()) + " a year per 100,000, " + String.format("%.2fx", vs) + " Canada's" + (moved == null ? "" : " · " + moved) + "."
                + (top == null ? "" : " " + top.name() + " makes " + flowText(top.amount()) + " of the " + flowText(crime.getCrimes())
                        + (more != null && more.crimesWith() >= more.crimesNow() - .05 ? ": no more police would take any of it off." : "."));
        List<Companion> beside = new ArrayList<>();
        beside.add(new Companion("Police cover", pct(crime.getCoverage()), people(police[0]) + " on shift"));
        beside.add(new Companion("Taken off", without > 0 ? pct(1 - crime.getCrimes() / without) : "—", "of " + flowText(without)));
        boolean letGo = crime.getNotHeld() >= .5;
        beside.add(new Companion("In prison", people(crime.prisoners()), letGo ? Palette.WARN : Palette.TEXT_HEAD, letGo ? people(crime.getNotHeld()) + " let go" : "none let go"));
        beside.add(new Companion("The bill", tm(-crime.getGrossCost()), Palette.MONEY_OUT, "a month"));
        return healthHead(Icons.SAFETY, "Crime", flowText(crime.getCrimes()), tone, "a month", says, beside);
    }

    /** The alarms (mockup 8): the caught let go for want of a prison, and a reason homes mend (no home, crowding) that makes a share of the crime. */
    private List<Node> crimeAlarms(List<CityNeeds.Need> all) {
        Crime crime = ui.game.getCrime();
        List<Node> out = new ArrayList<>();
        if (crime.getNotHeld() >= .5) out.add(Kept.scope("let go", () -> letGoAlarm(all)));
        for (Crime.Cause cause : new Crime.Cause[] {Crime.Cause.CROWDED, Crime.Cause.NO_HOME}) {
            double made = crime.getCrimes(cause);
            if (crime.getCrimes() > 0 && made >= HOMES_ALARM_SHARE * crime.getCrimes()) out.add(Kept.scope(cause, () -> homesAlarm(cause, made)));
        }
        return out;
    }

    /** The caught let go: how many, and why (no prison, or the cells full), with the Build of cells. */
    private HBox letGoAlarm(List<CityNeeds.Need> all) {
        Crime crime = ui.game.getCrime();
        int level = verdictOf(all, CityNeeds.Kind.CELLS);
        double[] cells = cellFigures();
        return PanelPieces.alarm(Icons.CELL, level > 0 ? BuildScreen.verdict(level) : Palette.WARN, flowText(crime.getNotHeld()),
                "caught this month, and let go" + (noPrison() ? ": no prison stands" : ": the cells are full"),
                noPrison() ? "nothing is spent on prisons, so nobody caught is held" : people(cells[0]) + " staffed cells for " + people(cells[1]) + " needed",
                buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.CELLS)));
    }

    /** A reason homes mend: its share of the crime, who it is, and the way to mend it, which is homes, not police. */
    private HBox homesAlarm(Crime.Cause cause, double made) {
        Crime crime = ui.game.getCrime();
        boolean crowded = cause == Crime.Cause.CROWDED;
        String who = crowded ? people(ui.game.getFamilies().getDoubledUpHouseholds()) + " households are doubled up"
                : people(crime.getPressure(cause) / cause.weight()) + " adults have no home";
        return PanelPieces.alarm(Icons.HOMES, Palette.WARN, flowText(made), "of the " + flowText(crime.getCrimes()) + " crimes come from "
                + (crowded ? "crowding" : "having no home"), who + ": homes take this off, police cannot",
                PanelPieces.buildFor(() -> ui.buildScreen.openCategory(BuildAdvice.HOMES)));
    }

    /** Where the crime comes from, one bar of the reasons; the ones at nothing are said in a line under it. */
    private VBox causesGroup() {
        Crime crime = ui.game.getCrime();
        return hintedGroup(Icons.ALERT, "Where the crime comes from", flowText(crime.getCrimes()) + " a month", CAUSES_INFO,
                Kept.scope("bar", () -> liveCauses(crimeParts(), cardWide(), 14, v -> String.format("%,.1f", v))));
    }

    /** The police against full cover as one bar, the crimes with none and with these, and a station's forecast on its Build. */
    private VBox policeGroup() {
        Crime crime = ui.game.getCrime();
        BuildingManager bm = ui.game.getBuildingManager();
        double[] police = policeFigures();
        double built = bm.getSafetyCapacity(SafetyType.POLICE), without = crime.crimesWithoutPolice();
        SegmentBar bar = supplyBar(police[1], built, police[0], Palette.PEOPLE, "full cover", null, null, cardWide(), 12);
        String on = people(police[0]) + " on shift · " + people(built) + " the stations hold · " + people(police[1]) + " for full cover";
        String founding = foundingWords();
        javafx.scene.layout.FlowPane foot = Kept.flow(8, 6);
        foot.getChildren().add(Kept.scope("without", () -> PanelPieces.iconChip("no police: " + String.format("%,.1f", without) + " a month", Palette.TEXT_LABEL, Icons.SAFETY)));
        foot.getChildren().add(Kept.scope("with", () -> PanelPieces.iconChip("these police: " + String.format("%,.1f", crime.getCrimes()), Palette.TEXT_HEAD, Icons.SAFETY)));
        Crime.Forecast more = stationForecast();
        if (more != null) foot.getChildren().add(Kept.scope("forecast", () -> forecastChip(more)));
        foot.getChildren().add(Kept.scope("build", () -> buildFor(BuildAdvice.Measure.of(BuildAdvice.Kind.POLICE))));
        return hintedGroup(Icons.SAFETY, "The police", pct(crime.getCoverage()) + " of full cover", OFFICERS_INFO.apply(crime),
                bar, PanelPieces.note(on, Palette.TEXT_LABEL),
                founding == null ? null : Kept.scope("founding", () -> PanelPieces.sentence(founding + ".", Palette.TEXT_HEAD)), foot);
    }

    /**
     * A station's forecast, the model's (Crime.oneMoreStation()): "A station: 21.7 → 21.7", the crimes a month now and with one more, beside
     * the page's one Build button, which says "Build for it" as every Build does (PanelPagesCheck.build()). Its words in full on hover.
     */
    private Node forecastChip(Crime.Forecast f) {
        Label chip = PanelPieces.iconChip(String.format("A station: %,.1f → %,.1f", f.crimesNow(), f.crimesWith()), Palette.BUILDING, Icons.BUILD);
        Kept.tip(chip, forecastWords() + ". Past full coverage another station adds nothing: the rest of the crime is the city's reasons.", 300);
        return chip;
    }

    /** What it did this month, three tiles (violent, killed, property), the caught and the held under them, the totals since the founding in the group's line. */
    private VBox didGroup() {
        Crime crime = ui.game.getCrime();
        List<PanelPieces.Tile> tiles = List.of(
                PanelPieces.Tile.of(Icons.ALERT, "Violent", flowText(crime.getViolent()), Palette.TEXT_HEAD,
                        String.format("%.2f%% of the city injured, off work", crime.getInjuredShare() * 100)),
                PanelPieces.Tile.of(Icons.DEATH, "Killed", flowText(crime.getKilled()), Palette.TEXT_HEAD, "among next month's adult deaths"),
                PanelPieces.Tile.of(Icons.SAFE, "Property", flowText(crime.getProperty()), Palette.TEXT_HEAD,
                        money(crime.getStolenFromHouseholds()) + " from households, " + money(crime.getStolenFromBusinesses()) + " from firms"));
        javafx.scene.layout.FlowPane chips = Kept.flow(6, 6);
        chips.getChildren().add(Kept.scope("caught", () -> PanelPieces.iconChip(flowText(crime.getCaught()) + " caught and sentenced, "
                + String.format("%.1f", 100 * Crime.caughtShare(crime.getCoverage())) + "% of crimes", Palette.TEXT_LABEL, Icons.GAVEL)));
        boolean letGo = crime.getNotHeld() >= .5;
        chips.getChildren().add(Kept.scope("held", () -> PanelPieces.iconChip(people(crime.prisoners()) + " held", letGo ? Palette.WARN : Palette.TEXT_LABEL, Icons.CELL)));
        return hintedGroup(Icons.GAVEL, "What it did, this month", "since the founding: " + people(crime.getEverCrimes()) + " crimes, " + people(crime.getEverKilled())
                        + " killed, " + money(crime.getEverStolen()) + " stolen", STOLEN_INFO,
                Kept.scope("tiles", () -> PanelPieces.tiles(tiles)), chips);
    }

    /** The bill, the page's last line: what safety costs a month, or that nothing is spent, and the books opened wide. */
    private VBox safetyBillGroup() {
        Crime crime = ui.game.getCrime();
        double gross = crime.getGrossCost();
        String founding = foundingWords();
        String words;
        if (gross <= 0) {
            words = safetyBooksNothing() + (founding == null ? "" : " " + capital(founding) + ".");
        } else {
            String d = change("safetyBill", Money::money);
            words = "The bill " + tm(-gross) + " a month, police and prisons, no fees" + (d == null ? "" : "; " + d) + ".";
        }
        Label said = words(words, Palette.SIZE_BODY, Palette.TEXT_BODY);
        HBox.setHgrow(said, Priority.ALWAYS);
        said.setMinWidth(0);
        HBox line = Kept.row(10, Pieces.icon(Icons.BANKNOTE, Palette.MONEY_OUT, 14), said,
                Pieces.doorPill("The books, wide", Icons.EXPAND, Palette.ACCENT, this::openSafetyBooks));
        line.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(6, PanelPieces.groupHead(Icons.BANKNOTE, Palette.MONEY_OUT, "The bill", gross <= 0 ? null : tm(-gross) + " a month", null), card(line));
    }

    /* ------------------------------- the utilities' books, wide ------------------------------- */

    /**
     * The utilities' books, in both forms (UX9; UX20): what each plant sells to the outside against what it costs as two bars, the sum of
     * the two, and under them the statement, open, every line with its amount. With nothing sold and nothing spent, one line and no chart.
     * Each book leads with its outside figures: power's sale to the city's own water works is paid inside the city (city buildings are not
     * billed), so it stands once, as an internal transfer, on no bar and in no net (powerNetOutside(), waterNetOutside()).
     */
    void utilityBooksPage(VBox page) {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        if (utilityBooksEmpty()) {
            page.getChildren().add(Kept.scope("nothing", () -> PanelPieces.nothing(UTILITY_BOOKS_NOTHING)));
            return;
        }
        double elecSales = uh.getElectricityRevenue(), elecPay = uh.getElectricityPayroll();
        double waterSales = uh.getWaterRevenue(), waterPay = uh.getWaterPayroll();
        double net = ui.game.getServicesManager().getServiceNetIncome();
        double transfer = uh.getWaterPowerPaid(), powerOut = powerNetOutside(uh), waterOut = waterNetOutside(uh);

        final String pays = "the city's own plants: what they sell less their wages is the city's";
        page.getChildren().add(Kept.scope("plants head", () -> narrow() ? PanelPieces.heading("DO THE PLANTS PAY FOR THEMSELVES", null, pays)
                : sectionHead("DO THE PLANTS PAY FOR THEMSELVES", null, hint(pays))));
        // The power plants' costs: the wages, and what they bought (the works' power, the fuel and the upkeep) when they bought any.
        List<Slice> powerCosts = new ArrayList<>(List.of(new Slice("power wages", elecPay, Palette.MONEY)));
        if (uh.getPowerBought() != 0) powerCosts.add(new Slice("power bought", uh.getPowerBought(), Palette.MONEY_LIGHT));
        if (uh.getFuelBill() != 0) powerCosts.add(new Slice("fuel and upkeep", uh.getFuelBill(), Palette.MONEY_DARK));
        page.getChildren().add(Kept.scope("power", () -> moneyBars("power: sales",
                List.of(new Slice("power sales", elecSales, Palette.PEOPLE)),
                "power: costs",
                powerCosts,
                bottomLine(tightMoney(toDollars(powerOut)), "power's net income, outside the city",
                        power(uh.getBilledElectricityDraw()) + " billed, " + pct(billedShare(uh.getBilledElectricityDraw(), uh.getConsumption())) + " of the draw",
                        Palette.TEXT_HEAD))));
        String unsold = powerSalesWords(uh);
        if (unsold != null) page.getChildren().add(Kept.scope("unsold", () -> narrow() ? PanelPieces.sentence(unsold, Palette.TEXT_LABEL)
                : words(unsold, Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        // The sale to the city's own water works, once: a line of its own between the two books, on no bar.
        if (transfer != 0) {
            String moved = "Internal transfer: power sold the city's own water works " + tightMoney(toDollars(transfer)) + " of power. It is in neither bar and neither net: "
                    + "city buildings are not billed, so the two books pay each other and the treasury never sees it.";
            page.getChildren().add(Kept.scope("transfer", () -> narrow() ? PanelPieces.sentence(moved, Palette.TEXT_LABEL)
                    : words(moved, Palette.SIZE_BODY, Palette.TEXT_LABEL)));
        }
        page.getChildren().add(Kept.scope("water", () -> moneyBars("water: sales",
                List.of(new Slice("water sales", waterSales, Palette.PEOPLE)),
                "water: costs",
                List.of(new Slice("water wages", waterPay, Palette.MONEY)),
                bottomLine(tightMoney(toDollars(waterOut)), "water's net income, outside the city",
                        pct(billedShare(uh.getBilledWaterDraw(), uh.getWaterConsumption())) + " of it billed",
                        Palette.TEXT_HEAD))));
        // The sum of the two, the figure THEY EARN is: the power's net and the water's net, said so.
        page.getChildren().add(Kept.scope("both", () -> card(bottomLine(tightMoney(toDollars(net)), "both together, a month",
                "power " + tightMoney(toDollars(powerOut)) + " + water " + tightMoney(toDollars(waterOut))
                        + " · staff turnout " + pct(uh.getAverageUtilityFill()), Palette.TEXT_HEAD))));
        // UX9: the books themselves are on the page, not behind "details": every line, with its amount.
        page.getChildren().add(Kept.scope("statement", this::utilityBooksStatement));
    }

    /**
     * The utilities' books, every line (UX9; UX20): kW for watts; the unbilled draw is the homes and the city's own buildings, not "resident
     * draw"; households are not billed; the water's "four fifths" unpaid for is the measured share. Each book leads with its outside
     * figures and shows the sale to the water works as ONE separate internal-transfer line; "Both together" shows it once, +X and -X, netting to $0.
     */
    VBox utilityBooksStatement() {
        UtilitiesHandler uh = ui.game.getServicesManager().getUtilitiesHandler();
        double elecSales = uh.getElectricityRevenue(), elecPay = uh.getElectricityPayroll();
        double waterSales = uh.getWaterRevenue(), waterPay = uh.getWaterPayroll();
        double net = ui.game.getServicesManager().getServiceNetIncome();
        double powerBought = uh.getPowerBought(), fuelHome = uh.getFuelLocal(), fuelAbroad = uh.getFuelImported(), upkeepAbroad = uh.getUpkeepPaid();
        double fuelBill = uh.getFuelBill(), waterPower = uh.getWaterPowerPaid();
        double powerOut = powerNetOutside(uh), waterOut = waterNetOutside(uh);
        double sold = waterPower, bought = -waterPower;
        return sColumn(sHead("Electric power"),
                bookRow("Sales to business", elecSales, null),
                bookRow("Wages", -elecPay, null),
                powerBought != 0 ? Kept.scope("power bought", () -> bookRow("Power bought from the works", -powerBought, null)) : null,
                fuelHome != 0 ? Kept.scope("fuel home", () -> bookRow("Fuel, bought in the city", -fuelHome, null)) : null,
                fuelAbroad != 0 ? Kept.scope("fuel abroad", () -> bookRow("Fuel, imported", -fuelAbroad, null)) : null,
                upkeepAbroad != 0 ? Kept.scope("upkeep abroad", () -> bookRow("Plant upkeep, paid abroad", -upkeepAbroad, null)) : null,
                sTotal("Net income, outside the city", tightMoney(toDollars(powerOut)), null),
                waterPower != 0 ? Kept.scope("sold to the water", () -> bookRow("Internal transfer: sold to the water works", waterPower, Palette.TEXT_MUTED)) : null,
                // The transfer's own note, under its line: one sentence of its own, so the tariff's note stays two lines in the wide sheet (PanelPagesCheck 7).
                waterPower != 0 ? Kept.scope("transfer note", () -> sNote("The water works' power, which the water's books pay: in neither book's outside income, and "
                        + tightMoney(0) + " in the treasury.")) : null,
                sNote(String.format("%s billed at the month's market price, %s a kW for shops and offices, "
                        + "%s for heavy industry. The other %s is the homes and the city's own "
                        + "buildings, which is real load and no outside revenue.",
                        power(uh.getBilledElectricityDraw()), cash(uh.getPricePerWatt()), cash(uh.getIndustryPricePerWatt()),
                        power(uh.getUnbilledElectricityDraw()))),
                sHead("Water"),
                bookRow("Sales to business", waterSales, null),
                bookRow("Wages", -waterPay, null),
                sTotal("Net income, outside the city", tightMoney(toDollars(waterOut)), null),
                waterPower != 0 ? Kept.scope("water works power", () -> bookRow("Internal transfer: power bought from the power utility, at the market's price", -waterPower, Palette.TEXT_MUTED)) : null,
                sNote(String.format("%s of %s units billed, %s of it. Households are not billed for "
                        + "power or water, so the rest is supplied and never paid for.",
                        people(uh.getBilledWaterDraw()), people(uh.getWaterConsumption()),
                        pct(billedShare(uh.getBilledWaterDraw(), uh.getWaterConsumption())))),
                sHead("Both together"),
                bookRow("Revenue", elecSales + waterSales, null),
                bookRow("Payroll", -(elecPay + waterPay), null),
                // ...so the lines still add up to the net when the power plants bought something.
                powerBought != 0 ? Kept.scope("both power bought", () -> bookRow("Power bought from the works", -powerBought, null)) : null,
                fuelBill != 0 ? Kept.scope("both fuel bill", () -> bookRow("Fuel and upkeep", -fuelBill, null)) : null,
                // The sale once: the power utility's +X and the water works' -X, which net to $0.
                waterPower != 0 ? Kept.scope("both transfer", () -> sColumn(
                        bookRow("Internal transfer: the power utility sold the water works", sold, Palette.TEXT_MUTED),
                        bookRow("Internal transfer: the water works bought of the power utility", bought, Palette.TEXT_MUTED),
                        sLine("The transfer, together", tightMoney(toDollars(sold + bought))))) : null,
                sTotal("Net income", tightMoney(toDollars(net)), null),
                sLine("Staff turnout", pct(uh.getAverageUtilityFill())),
                sNote("One workforce runs both, so they cannot be short-staffed independently."),
                sNote("These are the utilities' own books. The plants are the city's own: what they "
                        + "sell less their wages goes into the city's cash each month, which is why this page "
                        + "has an income at the bottom and the other three have a cost."));
    }
}
