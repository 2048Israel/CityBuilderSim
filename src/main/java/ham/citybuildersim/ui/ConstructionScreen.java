package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The construction page (0.7.22; one page in the panel since UX23): the builders in four figures, the queue on a
 * gauge of its own, every site once in one list with its order, its crews, its finish on a time line the sites
 * share and its money, and the player's hand on it - priority, rush, foreign crews, cancel, restart - and Pull
 * down, where the city's buildings come down and a business's or a landlord's are bought out first.
 *
 * WHY. Jerus, on the play-through of 0.7.19: "whats getting built and all,
 * and what you already are building, and like not just a blue loading
 * screen" - the right panel's list of progress bars was all a player had -
 * and then "not only repirotize and cancel but also destroy buildings, like
 * you yourself destroy buildings". Built to the mockups he saw
 * (Construction.dc.html, Demolish.dc.html); every figure the mockups left
 * in brackets is the model's, read through its public getters: the plan
 * the month will apply (BuildingManager.plan()), each site's months left at
 * its pace (Game.sitePaceMonths(), ASH1), and the quotes (Game.quoteDemolition(),
 * quoteBuyOut(), quoteRestart()). The rules and their sources are
 * ConstructionControl's; the page says them in a line and an (i). Since
 * 0.7.129, while the dead wait and the city's death care is served first
 * (BuildingManager, DEATH CARE FIRST WHILE THE DEAD WAIT), the plan's own
 * line says so under the caption, and the arrows move a site within its
 * group - the death care at the top, the rest below - never across. Since
 * 0.7.130, while a depot on site would be starved by the crews' rule the
 * builders build it first, off the top of their month, and the death care
 * beside it at the same priority
 * (BuildingManager, THE BUILDERS' OWN DEPOTS FIRST): the plan's line says
 * that instead, and a depot of the city's own heads its order with the
 * death care. UX23 (mockup 10): the page went into the panel; Sites and Timeline, which drew
 * the same sites twice, are one list with each site's finish a bar on one time line; Demolish is
 * Pull down, a level of its own that the head opens (the map card's Pull down is a later slice's).
 * The old names still land: "Timeline" on the list, "Demolish" on Pull down (homeOf()).
 *
 * Reached from the right panel's "Open" and from Build's head; a build
 * card's "N on site", or a site's name on the right panel, opens it at that
 * site. The cancel, the demolition and the buy-out ask first, with the
 * money in the dialog (UserInterface.confirm()).
 */
final class ConstructionScreen {

    /** The screen's name, for clearMenu() and the rail (the Build tab owns it). */
    static final String SCREEN = "showConstruction";

    /** The page's two levels (UX23): the list of sites, which is the page, and Pull down; the old tab names are homeOf()'s. */
    static final String LIST = "Sites", PULL_DOWN = "Pull down";

    /** What the path line's button reads while Pull down is docked beside the panel (UX23, slice 18): it puts it away. */
    static final String AWAY = "× Pull down";

    /** The dock's page keys (PageDock.show; the Kept scopes of its cards are keyed by it): Pull down's picker, and its staging card, each its own, since two states never share a scope (KeptCheck 42). */
    static final String PULL_DOCK = "construction-pull-down", STAGED_DOCK = "construction-pull-down-staged";

    /** Where a name of the page's old tabs lands (UX23): Demolish on Pull down, and Timeline, Sites and any other on the list. */
    static String homeOf(String tab) {
        return "Demolish".equals(tab) || PULL_DOWN.equals(tab) ? PULL_DOWN : LIST;
    }

    /** What the page's nodes carry for a bench to read them by (Node.getProperties()): a row's site and its group, a group's head, a payer's tag, a finish bar's months, a mark's months. */
    static final String ROW = "construction.row", GROUP = "construction.group", HEAD = "construction.head", TAG = "construction.tag",
            FINISH = "construction.finish", AXIS = "construction.axis", MARK = "construction.mark", MARK_MONTHS = "construction.mark.months",
            BAR = "construction.bar", NAME = "construction.name", HELD = "construction.held";

    private final UserInterface ui;

    ConstructionScreen(UserInterface ui) { this.ui = ui; }

    /** The open level - Sites (the list) or Pull down - kept for the session; the old names Timeline and Demolish are read as homeOf() reads them. */
    String tab = LIST;

    /** The site the page was opened at from a build card or the right panel's site name, drawn raised until another tab is opened. */
    String focus;

    /* Pull down's staging: what is picked - a template's name, or a shell's - and how many. */
    String pick;
    boolean pickShell;
    long count = 1;
    String filter = "";

    /** The page, on the level it was left on. */
    void show() {
        tab = homeOf(tab);
        draw();
    }

    /** ...at one site, from a build card's "N on site" or a site's name on the right panel. */
    void showSite(String key) {
        focus = key;
        tab = LIST;
        draw();
    }

    /** Pull down with a kind picked and staged, nothing pulled down (UX23: the map card's Pull down): the staging card asks Demolish before anything is. */
    void pullDownOn(BuildingsTemplate t) {
        pick = t.getName();
        pickShell = false;
        count = 1;
        filter = "";
        showTab(PULL_DOWN);
    }

    void showTab(String which) {
        tab = homeOf(which);
        focus = null;
        draw();
    }

    /** The Construction tab's kept nodes (Kept; study UP4, KP3): the page is drawn over them on each redraw, each level in a scope of its own. */
    final Kept.Pool pool = new Kept.Pool();

    /** A new city or a load: nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): nothing of it is picked to come down, and no site is open. */
    void leaveCity() {
        pick = null;
        pickShell = false;
        count = 1;
        filter = "";
        focus = null;
    }

    private void draw() {
        // Kept (KP3): the page is drawn over last time's nodes on a redraw (a month landing, a button on a row, a pick); the
        // rail's own tab pressed, or another screen before, is an arrival, which forgets the pool and goes to the top.
        ui.keepMenu(SCREEN, this::draw, pool, this::drawPage);
    }

    /**
     * The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what
     * KeptBench runs kept and built new for KeptCheck, on the level the screen is on (the list or Pull down; an old
     * tab's name is read as homeOf() says). Each level is a scope of its own, so nothing of one is handed to another;
     * a site's row is a scope keyed by the site. The same page is drawn in the panel and, with the path line's Wide, wide.
     */
    void drawPage() {
        tab = homeOf(tab);
        Kept.scope(SCREEN, () -> {
            VBox page = Kept.column(Palette.GAP_LOOSE);
            page.setAlignment(Pos.TOP_LEFT);
            page.setPadding(new Insets(0, 18, UserInterface.PAGE_FOOT, 18));
            // Bound once in the page's life: a kept page is handed back already bound to the scroller.
            if (!page.maxWidthProperty().isBound()) {
                page.maxWidthProperty().bind(ui.menuScroller.widthProperty().subtract(24));
                page.prefWidthProperty().bind(ui.menuScroller.widthProperty().subtract(24));
            }
            // In the panel (slice 18) the list stays and Pull down docks beside it; wide, Pull down is the page. The panel's list is the list's scope
            // whichever level is on, so what is drawn under the dock is the same nodes with or without it.
            boolean beside = docked();
            page.getChildren().addAll(Kept.scope(beside ? LIST : tab, () -> {
                if (PULL_DOWN.equals(tab) && !beside) return List.<Node>of(Kept.scope("pull down", this::pullDown));
                return List.<Node>of(Kept.scope("builders", this::builders), Kept.scope("queue", this::queue), Kept.scope("sites", this::sites));
            }));
            if (beside) dockPullDown();
            else if (ui.frame != null) ui.frame.dock.hide();
            ui.setPage(page);
        });
    }

    /* =====================================================================
       THE BUILDERS: what they do a month, everything owed on site, the
       queue that makes in months, and what a point costs - four figures
       (UX23); the queue is drawn on its own gauge below.
       ===================================================================== */

    private VBox builders() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        int output = g.getBuildingOutput();
        double owed = bm.pointsOwedOnSite();
        int sites = 0; long buildings = 0;
        for (BuildingsStacks s : bm.getStacksUnderConstruction()) { sites++; buildings += s.getUnderConstruction(); }
        for (ConstructionControl.Demolition d : bm.getControl().demolitions()) { sites++; buildings += d.buildings; }
        double queue = queueMonths(g);
        long premiumPct = Math.round(bm.scarcityPremium() * 100);
        BuildingManager.ForeignTerms terms = bm.foreignTerms();
        List<PanelPieces.Figure> figures = List.of(
                PanelPieces.Figure.of("BUILDERS", String.format("%,d", output), Palette.TEXT_HEAD, "points a month, after the repairs"),
                PanelPieces.Figure.of("OWED ON SITE", String.format("%,.0f", owed), Palette.TEXT_HEAD,
                        String.format("points, %d site%s, %,d building%s", sites, sites == 1 ? "" : "s", buildings, buildings == 1 ? "" : "s")),
                PanelPieces.Figure.of("THE QUEUE", Double.isNaN(queue) ? "stalled" : String.format("≈ %.1f mo", queue),
                        Double.isNaN(queue) ? Palette.BAD : queue > BuildersShort.KNEE_MONTHS ? Palette.WARN : Palette.TEXT_HEAD, "at today's crews"),
                PanelPieces.Figure.of("A POINT COSTS", premiumPct > 0 ? String.format("+%d%%", premiumPct) : "no premium",
                        premiumPct > 0 ? Palette.WARN : Palette.TEXT_HEAD,
                        terms == null ? "no foreign crews on offer" : String.format("foreign crews +%d%%", Math.round(terms.share() * 100))));
        javafx.scene.layout.GridPane strip = PanelPieces.figures(figures);
        HBox headLine = Kept.row(Palette.GAP, sectionCaption("THE BUILDERS"), infoButton(queueInfo(g), false));
        headLine.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(4, headLine, strip);
    }

    /**
     * The queue in months: the model's months queued at home (BuildingManager.monthsQueued(), what the price of a point and the foreign crews'
     * threshold are priced by), which the Building chip says too; NaN, "stalled", where the builders have no month or no crews
     * (BuildingManager.foreignTradeOn() false) or the getter is not finite. It was the screen's own division, everything owed on site over
     * the output at every post, which counted what the foreign crews have booked and so read apart from the price's (UX23).
     */
    static double queueMonths(Game g) {
        BuildingManager bm = g.getBuildingManager();
        double months = bm.foreignTradeOn() ? bm.monthsQueued() : Double.NaN;
        return Double.isFinite(months) ? months : Double.NaN;
    }

    /** The Building chip's words for the queue, "14 mo": a whole month from ten, a tenth under; "" where nothing is queued or the builders are stalled (the page says so). */
    static String queueWords(Game g) {
        double months = queueMonths(g);
        if (!(months >= .05)) return "";
        return months >= 10 ? String.format("%,.0f mo", months) : String.format("%.1f mo", months);
    }

    /** What the queue's (i) says. */
    private static String queueInfo(Game g) {
        double limit = BuildersShort.KNEE_MONTHS;
        return
                "The queue is the work owed on site at home (what foreign crews have taken is not in it) over what the "
                + "builders' crews would do a month with every post filled, after the repairs - the reading every "
                + "order's wait is quoted at, and the one the Building chip says. Past "
                + (int) limit + " months of it the price of a point rises, and the builders build themselves "
                + "another depot. No business is held to one order or to months of the queue: each weighs that "
                + "price and the interest on its wait, and stops ordering when they do not pay. "
                + "The yard's material is free to the city's orders; the crews buy the rest as they build, from "
                + "what they salvaged, then the plant, then the world - so no site in this model is ever short "
                + "of it.\n\n" + BuildScreen.buildersShortInfo(g.getCurrency());
    }

    /* =====================================================================
       THE QUEUE: its own gauge - one bar from nothing, the queue now marked
       on it, and the two months that matter ticked: past the first a point's
       price rises (BuildersShort.KNEE_MONTHS), past the second the foreign
       crews come in (ForeignTerms.thresholdMonths()).
       ===================================================================== */

    /** How far past the farther of its two ticks and the queue the gauge's bar runs, as a multiple of it: so neither tick nor the queue sits on the bar's end. */
    static final double GAUGE_PAST = 1.2;

    /** The months the gauge's bar runs to: the knee and the half-premium months as the page always drew it, or past the farther tick and the queue if they reach beyond. */
    static double gaugeEnd(double queue, double knee, double foreign) {
        double farthest = Math.max(knee, Double.isNaN(foreign) ? 0 : foreign);
        if (!Double.isNaN(queue) && queue > farthest) farthest = queue;
        return Math.max(knee + BuildersShort.HALF_MONTHS, farthest * GAUGE_PAST);
    }

    private VBox queue() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        double atEveryPost = g.getBuildingOutputAtEveryPost();
        double queue = queueMonths(g);
        double knee = BuildersShort.KNEE_MONTHS;
        BuildingManager.ForeignTerms terms = bm.foreignTerms();
        double foreign = terms == null ? Double.NaN : terms.thresholdMonths();
        double theirs = g.getBusinessInvestment().monthsOfWorkOnSite(Sectors.REAL_ESTATE, atEveryPost);
        double end = gaugeEnd(queue, knee, foreign);
        boolean abroadNow = terms != null && terms.monthsQueued() > terms.thresholdMonths();

        Gauge gauge = Kept.of(Gauge.class, Gauge::new);
        gauge.set(queue, end, knee, foreign, Double.isNaN(queue) ? Palette.BAD : queue > knee ? Palette.WARN : Palette.BUILDING,
                Double.isNaN(queue) ? "stalled" : String.format("%.1f now", queue), String.format("%.0f mo: a point's price rises", knee),
                Double.isNaN(foreign) ? "" : String.format("%.0f: foreign crews", foreign), String.format("%.0f", end));

        // The yard and the landlords' sites' months, under the bar (the gauge's mark line, as it was).
        Label yard = caption(String.format("In the yard: %,d units of material; the rest is bought as they build, at the world's %s a unit.%s",
                bm.getConstructionMaterials(), money(bm.getConstructionMaterialPrice()),
                Double.isNaN(theirs) ? "" : String.format(" The landlords' sites alone come to about %.1f months.", theirs)));
        VBox box = Kept.column(6, gauge, yard);
        // ...and, once a foreign contractor has built anything for the city, what it built, what it was paid and what is still its own (FC1).
        var contractor = g.getSectors().construction();
        double builtAbroad = contractor.getForeignPointsThisMonth(), book = contractor.getForeignBook();
        boolean foreignNow = abroadNow;
        if (foreignNow || builtAbroad > 0 || book > 0) {
            box.getChildren().add(Kept.scope("abroad", () -> {
                // ...and (REV-FC2) the share the points still theirs were handed at, which each is billed at: its payer's quote.
                Label abroad = Kept.label(String.format("FOREIGN CREWS: %,.0f pts built last month, %s paid abroad; %,.0f pts handed them this month, %,.0f pts still theirs%s%s",
                        builtAbroad, money(contractor.getForeignBillThisMonth()), contractor.getHandedAbroadThisMonth(), book,
                        book > 0 ? String.format(" at +%d%% a point", Math.round(contractor.getForeignBookShare() * 100)) : "",
                        foreignNow ? " - taking the queue past the threshold" : book > 0 ? " - finishing what it took" : ""));
                abroad.setWrapText(true);
                abroad.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.WARN));
                return abroad;
            }));
        }
        // ...and the other way (FC2): what a spare point of the builders' fetches abroad while the queue at home is under
        // the knee, and what they sold last month; nothing past the knee, when their own queue wants every point.
        double exportPrice = terms == null ? 0 : BuildingManager.exportPriceOf(terms);
        double soldAbroad = contractor.getExportPointsThisMonth();
        if (exportPrice > 0 || soldAbroad > 0) {
            box.getChildren().add(Kept.scope("export", () -> {
                Label sold = Kept.label(String.format("SOLD ABROAD: %,.0f spare pts last month for %s; a spare point fetches %s abroad%s",
                        soldAbroad, money(contractor.getExportReceiptsThisMonth()), money(exportPrice),
                        exportPrice > 0 ? "" : " - none now, the queue at home is past the knee"));
                sold.setWrapText(true);
                sold.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                return sold;
            }));
        }
        box.setStyle("-fx-padding: 10 12 10 12;" + Palette.block(Palette.PANEL, Palette.EDGE));
        box.setMaxWidth(Double.MAX_VALUE);
        Label title = sectionCaption("THE QUEUE");
        return Kept.column(4, title, box);
    }

    /**
     * How tall the page's bars are: the gauge's queue and each site's and
     * stopped shell's progress. They are Pieces.segmentBar() since 0.7.26 -
     * this page's own bar (a track, a fill and one mark, filling its width),
     * generalised when the land office needed it with ghosts and several
     * ticks - at this band, its track and its 2 px mark as they were.
     */
    private static final double BAR_BAND = 10;

    /**
     * The queue's gauge: one bar from 0, the queue marked now on it and two ticks - where a point's price starts to rise, and where
     * the foreign crews come in (none when there is no foreign trade). Its labels sit on two rows under the bar, each put on the first
     * row it does not touch another on. A picture of the game's own, made once through Kept.of() and told its figures by set(); its
     * parts are its own, made with new, never through Kept (Kept's pool is the page's).
     */
    private static final class Gauge extends Pane {
        private static final double TOP = 18, ROW = 14, GAP_BELOW = 6, APART = 6;
        private final Region zone = new Region(), track = new Region(), fill = new Region(), knee = new Region(), foreign = new Region(), now = new Region();
        private final Label nowSays = Kept.newLabel(), zero = new Label(), end = new Label(), kneeSays = new Label(), foreignSays = Kept.newLabel();
        private double queue = Double.NaN, span = 1, kneeAt = 0, foreignAt = Double.NaN;

        Gauge() {
            for (Label l : List.of(nowSays, zero, end, kneeSays, foreignSays)) {
                l.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                l.setMinWidth(Region.USE_PREF_SIZE);
            }
            nowSays.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_HEAD));
            track.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 3;");
            zone.setStyle("-fx-background-color: " + tint(Palette.BAD, .22) + "; -fx-background-radius: 3;");
            knee.setStyle("-fx-background-color: " + Palette.TEXT_LABEL + ";");
            foreign.setStyle("-fx-background-color: " + Palette.BAD + ";");
            now.setStyle("-fx-background-color: " + Palette.TEXT_HEAD + ";");
            knee.getProperties().put(MARK, "knee");
            foreign.getProperties().put(MARK, "foreign");
            now.getProperties().put(MARK, "now");
            getChildren().addAll(track, zone, fill, knee, foreign, now, nowSays, zero, end, kneeSays, foreignSays);
            zero.setText("0");
            double h = TOP + BAR_BAND + GAP_BELOW + 2 * ROW;
            setMinHeight(h);
            setPrefHeight(h);
            setMaxHeight(h);
        }

        /** The gauge's figures: the queue in months (NaN: stalled), the bar's end, the knee and the foreign crews' months (NaN: none), the fill's colour and the words. */
        void set(double queue, double span, double kneeAt, double foreignAt, String colour, String nowWords, String kneeWords, String foreignWords, String endWords) {
            this.queue = queue;
            this.span = span;
            this.kneeAt = kneeAt;
            this.foreignAt = foreignAt;
            getProperties().put(AXIS, span);
            knee.getProperties().put(MARK_MONTHS, kneeAt);
            foreign.getProperties().put(MARK_MONTHS, foreignAt);
            now.getProperties().put(MARK_MONTHS, queue);
            boolean hasForeign = !Double.isNaN(foreignAt), hasNow = !Double.isNaN(queue);
            foreign.setVisible(hasForeign);
            zone.setVisible(hasForeign);
            foreignSays.setVisible(hasForeign);
            now.setVisible(hasNow);
            nowSays.setVisible(hasNow);
            fill.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 3;");
            nowSays.setText(hasNow ? nowWords : "");
            kneeSays.setText(kneeWords);
            foreignSays.setText(hasForeign ? foreignWords : "");
            end.setText(endWords);
            requestLayout();
        }

        @Override protected double computePrefWidth(double height) { return 400; }

        private double at(double months, double w) { return Math.max(0, Math.min(w, w * months / span)); }

        @Override protected void layoutChildren() {
            double w = getWidth();
            track.resizeRelocate(0, TOP, w, BAR_BAND);
            double fa = Double.isNaN(foreignAt) ? w : at(foreignAt, w);
            zone.resizeRelocate(fa, TOP, w - fa, BAR_BAND);
            fill.resizeRelocate(0, TOP, Double.isNaN(queue) ? w : at(queue, w), BAR_BAND);
            knee.resizeRelocate(Math.round(at(kneeAt, w)) - 1, TOP - 3, 2, BAR_BAND + 6);
            if (!Double.isNaN(foreignAt)) foreign.resizeRelocate(Math.round(at(foreignAt, w)) - 1, TOP - 3, 2, BAR_BAND + 6);
            else foreign.resizeRelocate(0, 0, 0, 0);
            if (!Double.isNaN(queue)) {
                double x = Math.round(at(queue, w));
                now.resizeRelocate(x - 1, TOP - 5, 3, BAR_BAND + 10);
                double nw = nowSays.prefWidth(-1);
                nowSays.resizeRelocate(Math.max(0, Math.min(w - nw, x - nw / 2)), 0, nw, ROW);
            } else {
                // A hidden mark and its empty label have a fresh gauge's layout (KCP1).
                now.resizeRelocate(0, 0, 0, 0);
                nowSays.resizeRelocate(0, 0, 0, 0);
            }
            double[] rowEnd = {-1e9, -1e9};
            below(zero, 0, rowEnd);
            below(kneeSays, at(kneeAt, w), rowEnd);
            if (!Double.isNaN(foreignAt)) below(foreignSays, at(foreignAt, w), rowEnd);
            else foreignSays.resizeRelocate(0, 0, 0, 0);
            below(end, w, rowEnd);
        }

        /** A label under the bar, from x on (the bar's end: ending at it), on the first row it clears the last label of. */
        private void below(Label l, double x, double[] rowEnd) {
            double w = getWidth(), lw = l.prefWidth(-1);
            double left = Math.max(0, Math.min(w - lw, l == end ? w - lw : x));
            int row = left >= rowEnd[0] + APART ? 0 : 1;
            rowEnd[row] = left + lw;
            l.resizeRelocate(left, TOP + BAR_BAND + GAP_BELOW + row * ROW, lw, ROW);
        }
    }

    /* =====================================================================
       THE SITES

       One row a site, each once, in two groups: the city's own first, in the
       order its crews serve them, with the arrows that reorder them; then
       every other owner's, shared by the crews' rule; then the stopped
       shells. Each row: what it is and who ordered it, how far along, this
       month's crews, its finish as a bar on one time line that every row
       shares, what was paid and what the builders still owe on it, and what
       the player can do to it.
       ===================================================================== */

    /** The widths, in pixels: a site's finish bar on the shared time line, its money, and the building's icon. */
    private static final double FINISH_W = 150, MONEY_W = 92, ICON = 32;

    /** The longest the time line runs, in months: fifty years; a site later than that runs off its end. */
    static final double TIMELINE_MAX = 600;

    /** Whether a site is the city's by who pays for it (BuildingsStacks.payers()): a demolition, or every payer the City (and one with no contract counts as its own, as its tag always said). */
    static boolean citysByPayers(BuildingManager bm, String key) {
        if (bm.getControl().demolitionOf(key) != null) return true;
        BuildingsStacks s = bm.stackOfKey(key);
        if (s == null) return false;
        for (String p : s.payers()) if (!"City".equals(p)) return false;
        return true;
    }

    /** The sites' groups as the page lists them: the city's in the order its crews serve them, then its own that only the foreign crews are on, then the others. */
    record Groups(List<String> ordered, List<String> abroad, List<String> others) {
        List<String> city() {
            List<String> all = new ArrayList<>(ordered);
            all.addAll(abroad);
            return all;
        }
    }

    static Groups groupsOf(BuildingManager bm) {
        List<String> ordered = bm.cityOrder(), abroad = new ArrayList<>(), others = new ArrayList<>();
        for (String key : bm.siteKeysOnSite()) {
            if (ordered.contains(key)) continue;
            (citysByPayers(bm, key) ? abroad : others).add(key);
        }
        return new Groups(ordered, abroad, others);
    }

    private VBox sites() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        ConstructionControl control = bm.getControl();
        double output = g.getBuildingOutput();
        BuildingManager.Plan plan = bm.plan(output);
        // ...and the month's plan as the advance takes it, for the months left (Game.sitesPlan(), sitePaceMonths()), struck once for every row.
        BuildingManager.Plan pace = g.sitesPlan();
        Groups groups = groupsOf(bm);

        // The one time line: it runs to the longest site, rounded up to a year, and no further than TIMELINE_MAX.
        double longest = 0;
        for (String key : bm.siteKeysOnSite()) {
            double m = g.sitePaceMonths(key, pace);
            if (!Double.isNaN(m) && m < 1e6) longest = Math.max(longest, m);
        }
        double axis = Math.min(TIMELINE_MAX, Math.max(12, Math.ceil(longest / 12) * 12));

        VBox table = Kept.column(0);
        table.setStyle(Palette.block(Palette.PANEL, Palette.EDGE));
        table.setMaxWidth(Double.MAX_VALUE);

        // Kept (KP3): the top, the plan's line, the header and each row are scopes of their own, a row keyed by its site.
        table.getChildren().add(Kept.scope("top", () -> sitesTop(g, control)));
        // ...and while the dead wait, the line that says their care goes first (0.7.129);
        // while a depot on site goes first, the one that says the builders build it
        // first (0.7.130); while water is short, the one that says its works go first
        // (SW2) - a warning only while the dead wait or water is short.
        String firstLine = plan.line();
        if (firstLine != null) {
            table.getChildren().add(Kept.scope("plan line", () -> {
                Label first = Kept.label(firstLine);
                first.setWrapText(true);
                first.setMinWidth(0);
                first.setStyle(Palette.words(Palette.SIZE_CAPTION,
                        plan.deathCareFirst.isEmpty() && plan.waterFirst.isEmpty() ? Palette.TEXT_MUTED : Palette.WARN)
                        + " -fx-padding: 0 12 6 12;");
                return first;
            }));
        }
        boolean any = !bm.siteKeysOnSite().isEmpty();
        if (any) table.getChildren().add(Kept.scope("header", () -> headerRow(axis)));

        // A row is a scope keyed by its site's key (stable while the site stands), never its place in the list.
        List<String> city = groups.city();
        if (!city.isEmpty()) {
            table.getChildren().add(Kept.scope("head city", () -> groupHead("THE CITY'S OWN · IN ORDER", "city")));
            int rank = 0;
            for (String key : groups.ordered()) {
                final int at = ++rank;
                table.getChildren().add(Kept.scope("site:" + key, () -> siteRow(key, at, groups.ordered().size(), true, plan, pace, output, axis)));
            }
            for (String key : groups.abroad()) {
                table.getChildren().add(Kept.scope("site:" + key, () -> siteRow(key, 0, 0, true, plan, pace, output, axis)));
            }
        }
        if (!groups.others().isEmpty()) {
            table.getChildren().add(Kept.scope("head theirs", () -> groupHead("INVESTORS' AND LANDLORDS' · THEIR ORDER", "theirs")));
            for (String key : groups.others()) {
                table.getChildren().add(Kept.scope("site:" + key, () -> siteRow(key, 0, 0, false, plan, pace, output, axis)));
            }
        }
        if (!control.shells().isEmpty()) {
            table.getChildren().add(Kept.scope("head shells", () -> groupHead("STOPPED SHELLS", "shells")));
            for (ConstructionControl.Shell shell : control.shells()) {
                table.getChildren().add(Kept.scope("shell:" + shell.templateId, () -> shellRow(shell)));
            }
        }
        if (!any && control.shells().isEmpty()) {
            table.getChildren().add(Kept.scope("none", () -> {
                Label none = Kept.label("Nothing on site. Order from Build, or pull one down with Pull down.");
                none.setWrapText(true);
                none.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + " -fx-padding: 14 12 14 12;");
                return none;
            }));
        }
        return table;
    }

    /** A group's head: its words, and the kind the bench reads it by. */
    private Label groupHead(String text, String kind) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + " -fx-padding: 8 12 2 12;");
        l.getProperties().put(HEAD, kind);
        return l;
    }

    /** The table's top: its caption, the (i) and, once an order is set, the way back to the crews' rule; a line on the crews' order under. */
    private VBox sitesTop(Game g, ConstructionControl control) {
        Label caption = sectionCaption("SITES");
        Label says = Kept.label(control.isPrioritySet()
                ? "The city's sites take its share of the crews in your order."
                : "Crews are shared by what each building can use. Order the city's own to serve them first.");
        says.setWrapText(true);
        says.setMinWidth(0);
        says.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        HBox line = Kept.row(Palette.GAP, caption, infoButton(crewsInfo(), true));
        line.setAlignment(Pos.CENTER_LEFT);
        Region fill = Kept.region();
        HBox.setHgrow(fill, Priority.ALWAYS);
        line.getChildren().add(fill);
        if (control.isPrioritySet()) {
            line.getChildren().add(Kept.scope("reset", () -> stepChip("Back to the crews' rule", () -> { g.resetSiteOrder(); draw(); }, true)));
        }
        VBox top = Kept.column(2, line, says);
        top.setStyle("-fx-padding: 10 12 6 12;");
        return top;
    }

    /** What the sites' (i) says. */
    private static String crewsInfo() {
        return
                "THE CREWS. Every site's share of the builders' month is the crew each of its buildings can use - "
                + "a bigger building a bigger crew, less than in proportion (Bromilow's law) - and no site takes "
                + "more than it still owes. That stays the rule for everyone.\n\n"
                + "PRIORITY. Once you set an order, the share the rule gives the city's own sites, together, is "
                + "handed out top down: the first takes what it still owes, then the next. Nobody else's site "
                + "gains or loses a point by it, and it costs nothing. A city site you order while it is set "
                + "joins it at the bottom; once none of its sites is left, it clears itself.\n\n"
                + "DEATH CARE FIRST. While anybody lies unburied, the city's own cemeteries and crematoria take "
                + "its share of the crews first - each what it still owes - ahead of your order, and the rest "
                + "of the city's sites follow in your order or, with none set, by the rule. The unburied make "
                + "people sick, and the sick do not build. Once they are buried, the order is yours again.\n\n"
                + "WATER WORKS FIRST. While the city has less water than it asks for and you have set no order, the "
                + "city's own water works that would cover the shortage take its share of the crews before its "
                + "other sites, after any death care served first. An order you set is yours: the works keep the "
                + "place you give them.\n\n"
                + "THE BUILDERS' DEPOTS FIRST. A depot on site - the builders' own, or one the city bought - that "
                + "the crews' rule would keep there longer than the "
                + String.format("%.0f", ham.citybuildersim.BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING)
                + " months of queue the builders expand at is "
                + "built before every other site, out of the builders' whole month, as long as the city could staff "
                + "it: they put their own crews on their own yard first, and the city gets the crews it adds from "
                + "the month after it opens. "
                + "While the dead wait, the death care goes first beside the depots, at the same priority: the "
                + "two share the crews by the rule, neither ahead of the other, and every other site, yours "
                + "included, shares what is left.\n\n"
                + "RUSH. A city's site on a 50-hour week: about 1.14 times a month's work the first month, 1.02 "
                + "the second and 0.94 from the third (The Business Roundtable, Report C-2, 1980), for 1.375 "
                + "times its crews' wages - hours past 40 at time and a half (Canada Labour Code, s. 174). The "
                + "city pays the 0.375, and the crews are paid it.\n\n"
                + "CANCEL. Termination for convenience (FAR 52.249-2): this month's work is done and billed, "
                + "and what the city prepaid that is not earned comes back - the work not done, the material "
                + "not drawn, and the tax on both. The half-built shell keeps its work and its ground until you "
                + "restart it at today's quote or demolish it.";
    }

    /** The header over the rows: the years of the shared time line over the finish bars, and what the money column is. */
    private HBox headerRow(double axis) {
        Years years = Kept.of(Years.class, Years::new);
        years.set(axis);
        Label paid = head("PAID · OWED");
        paid.setMinWidth(MONEY_W);
        paid.setAlignment(Pos.CENTER_RIGHT);
        Region fill = Kept.region();
        HBox.setHgrow(fill, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP, fill, years, cell(paid, MONEY_W));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 2 12 4 12;");
        return row;
    }

    /** The marks of the time line, in years, for an axis of this many months: now, then every year (every 2, 5, 10 or 20 once the line is long) so that no more than five are written. */
    static int[] marksOf(double axis) {
        int years = Math.max(1, (int) Math.round(axis / 12));
        int every = years <= 4 ? 1 : years <= 8 ? 2 : years <= 20 ? 5 : years <= 40 ? 10 : 20;
        int[] marks = new int[years / every + 1];
        for (int i = 0; i < marks.length; i++) marks[i] = i * every;
        return marks;
    }

    /**
     * The years written over the finish bars: now, +1 yr, +2 yr... at the months the bars below are drawn to. A picture of the game's own
     * (Kept.of(), told its axis by set()); its parts are its own, made with new.
     */
    private static final class Years extends Pane {
        private final List<Label> labels = new ArrayList<>();
        private double axis = 12;

        Years() {
            setMinWidth(FINISH_W);
            setPrefWidth(FINISH_W);
            setMaxWidth(FINISH_W);
            setMinHeight(14);
            setPrefHeight(14);
            setMaxHeight(14);
        }

        void set(double axis) {
            this.axis = axis;
            getProperties().put(AXIS, axis);
            int[] marks = marksOf(axis);
            if (marks.length != labels.size()) {
                getChildren().clear();
                labels.clear();
                for (int i = 0; i < marks.length; i++) {
                    Label l = new Label();
                    l.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                    l.setMinWidth(Region.USE_PREF_SIZE);
                    labels.add(l);
                }
                getChildren().addAll(labels);
            }
            for (int i = 0; i < marks.length; i++) {
                labels.get(i).setText(marks[i] == 0 ? "now" : "+" + marks[i] + " yr");
                labels.get(i).getProperties().put(MARK_MONTHS, marks[i] * 12.0);
            }
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth();
            for (Label l : labels) {
                double months = (Double) l.getProperties().get(MARK_MONTHS);
                double lw = l.prefWidth(-1), x = w * months / axis;
                l.resizeRelocate(Math.max(0, Math.min(w - lw, x - lw / 2)), 0, lw, 14);
            }
        }
    }

    /**
     * One site's finish: a bar from now to when it finishes at today's queue, on the axis every site's bar shares, with a hairline at each
     * year; the city's in its blue and everybody else's in the business violet; a stalled site has no bar. A picture of the game's own
     * (Kept.of(), told its months by set()); its parts are its own, made with new.
     */
    private static final class Finish extends Pane {
        private final Region bar = new Region();
        private final Label end = new Label();
        private final List<Region> ticks = new ArrayList<>();
        private double months = Double.NaN, axis = 12;

        Finish() {
            setMinWidth(FINISH_W);
            setPrefWidth(FINISH_W);
            setMaxWidth(FINISH_W);
            setMinHeight(18);
            setPrefHeight(18);
            setMaxHeight(18);
            end.setMinWidth(Region.USE_PREF_SIZE);
            getChildren().addAll(bar, end);
            getProperties().put(BAR, bar);
        }

        void set(double months, double axis, String colour) {
            this.months = months;
            this.axis = axis;
            getProperties().put(FINISH, months);
            getProperties().put(AXIS, axis);
            int[] marks = marksOf(axis);
            while (ticks.size() < marks.length) {
                Region r = new Region();
                r.setStyle("-fx-background-color: " + Palette.HAIRLINE + ";");
                ticks.add(r);
                getChildren().add(0, r);
            }
            while (ticks.size() > marks.length) getChildren().remove(ticks.remove(ticks.size() - 1));
            for (int i = 0; i < marks.length; i++) ticks.get(i).getProperties().put(MARK_MONTHS, marks[i] * 12.0);
            bar.setStyle("-fx-background-color: " + colour + "; -fx-opacity: 0.85; -fx-background-radius: 4;");
            end.setText(Double.isNaN(months) ? "stalled" : months > axis ? monthsWait(months) + " ›" : monthsWait(months));
            requestLayout();
        }

        @Override protected void layoutChildren() {
            double w = getWidth(), h = getHeight();
            for (Region t : ticks) t.resizeRelocate(Math.min(w - 1, Math.round(w * (Double) t.getProperties().get(MARK_MONTHS) / axis)), 0, 1, h);
            double len = Double.isNaN(months) ? 0 : Math.max(2, w * Math.min(1, months / axis));
            bar.resizeRelocate(0, 3, len, h - 6);
            bar.setVisible(!Double.isNaN(months));
            double lw = end.prefWidth(-1);
            boolean inside = len >= lw + 10;
            end.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, inside ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
            end.resizeRelocate(Math.max(0, Math.min(w - lw, inside ? len - lw - 4 : len + 4)), 2, lw, h - 4);
        }
    }

    /** A place in a list, as the order says it: 1st, 2nd, 3rd, 4th, 11th, 21st. */
    static String ordinal(int n) {
        int last = n % 10, two = n % 100;
        String suffix = two >= 11 && two <= 13 ? "th" : last == 1 ? "st" : last == 2 ? "nd" : last == 3 ? "rd" : "th";
        return n + suffix;
    }

    /** A building's icon in its tile: the building's own, or the crane's where the model has none for it. */
    private static StackPane iconTile(BuildingsTemplate t) {
        String svg = t == null ? Icons.CRANE : BuildingLook.icon(t), colour = t == null ? Palette.TEXT_LABEL : BuildingLook.colour(t);
        StackPane tile = Kept.stack(Pieces.icon(svg, colour, 18));
        tile.setMinSize(ICON, ICON);
        tile.setPrefSize(ICON, ICON);
        tile.setMaxSize(ICON, ICON);
        tile.setStyle("-fx-background-color: " + tint(colour, .14) + "; -fx-background-radius: 8;");
        return tile;
    }

    /**
     * One site on site: a stack or a demolition. `rank` is its place in the city's order, 0 for a site with none (the other owners', and
     * the city's own that only the foreign crews are on); `city` whether it is in the city's group, which is who pays (BuildingsStacks.payers()).
     * Kept (KP3): the row is drawn in the scope its caller keys by the site, each cell in a scope of its own and each
     * part that comes and goes (an arrow's number, the payers, the overtime line, the hand's buttons) in one of its own.
     */
    private Node siteRow(String key, int rank, int ranks, boolean city, BuildingManager.Plan plan, BuildingManager.Plan pace, double output, double axis) {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        ConstructionControl control = bm.getControl();
        ConstructionControl.Demolition demolition = control.demolitionOf(key);
        BuildingsStacks stack = demolition == null ? bm.stackOfKey(key) : null;
        boolean mine = rank > 0;
        String colour = city ? Palette.MONEY : Palette.BUSINESS;
        BuildingsTemplate template = demolition != null ? bm.getTemplateByName(demolition.building) : stack == null ? null : stack.getBuilding();

        // ---- what it is, who ordered it, and the order the city's own are served in ----
        VBox what = Kept.scope("what", () -> {
            String name = bm.nameOfSite(key);
            Label title = Kept.label(name);
            title.setWrapText(true);
            title.setMinWidth(0);
            title.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
            title.getProperties().put(NAME, name);
            FlowPane who = Kept.flow(6, 2);
            who.setAlignment(Pos.CENTER_LEFT);
            List<Node> tags = new ArrayList<>();
            if (demolition != null) {
                tags.add(Kept.scope("city", () -> tag("City", Palette.MONEY)));
                if (!"City".equals(demolition.from) && !"Shell".equals(demolition.from)) {
                    tags.add(Kept.scope("bought", () -> caption("bought from " + payerLabel(g, demolition.from))));
                }
            } else if (stack != null) {
                // Every payer of the site, at home and abroad (BuildingsStacks.payers(): UX23, CHECK 2), the City where none is on the books.
                List<String> payers = new ArrayList<>(stack.payers());
                if (payers.isEmpty()) payers.add("City");
                for (int i = 0; i < payers.size(); i++) {
                    String p = payers.get(i);
                    tags.add(Kept.scope("payer " + i, () -> tag(payerLabel(g, p), "City".equals(p) ? Palette.MONEY : Palette.BUSINESS)));
                }
            }
            if (mine) {
                tags.add(Kept.scope("order", () -> {
                    // While the dead wait their care heads the order (0.7.129), and a
                    // depot of the city's beside it (0.7.130): an arrow moves a site
                    // within its group, never across the line between them.
                    int dead = bm.cityOrderFirst();
                    int top = rank > dead ? dead + 1 : 1, bottom = rank > dead ? ranks : dead;
                    HBox order = Kept.row(3, arrow("▲", rank > top, () -> { g.moveSite(key, -1); draw(); }),
                            figureLabel(ordinal(rank), Palette.TEXT_LABEL),
                            arrow("▼", rank < bottom, () -> { g.moveSite(key, 1); draw(); }));
                    order.setAlignment(Pos.CENTER_LEFT);
                    return order;
                }));
            }
            Kept.set(who.getChildren(), tags);
            return Kept.column(2, title, who);
        });

        // ---- progress: done of total, the work, and this month's crews ----
        long done, total;
        double fraction;
        String doneWord;
        if (demolition != null) {
            done = 0;
            total = demolition.buildings;
            fraction = demolition.points > 0 ? demolition.progress / demolition.points : 1;
            doneWord = "down";
        } else {
            ConstructionControl.Run run = control.runOf(stack.getBuilding().getId());
            done = run == null ? 0 : run.built;
            total = done + stack.getUnderConstruction();
            double p = stack.getBuilding().getConstructionPoints();
            // ...never below nothing: a foothill site owes its preparation first, progress below nothing (ET2), and a bar below nothing is the indeterminate one.
            fraction = total > 0 && p > 0 ? Math.max(0, (done * p + stack.getConstructionProgress()) / (total * p)) : 0;
            doneWord = "built";
        }
        double share = plan.shareOf(key), work = plan.workOf(key);
        ConstructionControl.Overtime overtime = plan.overtimeOf(key);
        String crewsText = output > 0 ? String.format("crews %.1f%%", share / output * 100) : "no crews";
        VBox progressBox = Kept.scope("progress", () -> {
            Label count = Kept.label(String.format("%,d of %,d %s · %.0f%% · %s", done, total, doneWord, fraction * 100, crewsText));
            count.setWrapText(true);
            count.setMinWidth(0);
            count.setStyle(Palette.words(Palette.SIZE_CAPTION, share > 0 ? Palette.TEXT_LABEL : Palette.WARN));
            SegmentBar progress = segmentBar(List.of(Segment.of(fraction, Palette.BUILDING)), 1, null, 0, BAR_BAND);
            progress.setPrefHeight(12);
            progress.setMinHeight(12);
            return Kept.column(3, count, progress);
        });

        // ---- the finish on the shared time line ----
        // The one months-left every screen reads (Game.sitePaceMonths(), ASH1: the
        // site's pace at the month's plan, the rule's wait where it gives none):
        // the right panel, a build card and the Needs-you line give this site the
        // same months; a site the order starves says so in its status.
        double months = g.sitePaceMonths(key, pace);
        Finish finish = Kept.scope("finish", () -> {
            Finish f = Kept.of(Finish.class, Finish::new);
            f.set(months, axis, colour);
            return f;
        });

        // ---- paid and owed ----
        double paid, owedMoney;
        if (demolition != null) {
            paid = demolition.paid;
            owedMoney = demolition.value;
        } else {
            ConstructionControl.Run run = control.runOf(stack.getBuilding().getId());
            paid = run == null ? Double.NaN : run.billed;
            owedMoney = stack.getContractValue();
        }
        VBox moneyBox = Kept.scope("money", () -> {
            Label paidLabel = figureLabel(Double.isNaN(paid) ? "—" : money(paid), Palette.TEXT_HEAD);
            Label owedLabel = figureLabel(money(owedMoney) + " owed", Palette.TEXT_MUTED);
            VBox box = Kept.column(2, paidLabel, owedLabel);
            box.setAlignment(Pos.CENTER_RIGHT);
            return box;
        });

        // ---- the status, and the hand ----
        String status;
        String tone;
        boolean rushed = control.isRushed(key);
        // FC2b: a site with a record of work handed to the foreign crews (a business's or the city's own), and the city's card for one it may hand.
        ConstructionControl.Abroad abroad = control.abroadOf(key);
        Game.AbroadCard abroadCard = mine && demolition == null && !control.isCancelling(key) ? g.abroadPreview(key) : null;
        boolean handable = abroadCard != null && abroadCard.open();
        if (control.isCancelling(key)) { status = "stops at month's end"; tone = Palette.WARN; }
        else if (demolition != null && demolition.closing) { status = "closes as the month starts"; tone = Palette.WARN; }
        else if (abroad != null) { status = "with the foreign crews"; tone = Palette.BUILDING; }
        else if (rushed) { status = String.format("rushed (month %d)", control.monthsOnOvertime(key) + 1); tone = Palette.BUILDING; }
        // ...waiting when the month's plan as the advance takes it gives the site no work, the foreign contractor's crews counted (Game.siteLeft(), REV-ASH1 3).
        else if (g.siteLeft(key, pace).progress() != Game.SiteProgress.BUILDING && pace.owedOf(key) > 0) { status = "waiting for crews"; tone = Palette.WARN; }
        else if (demolition != null) { status = "demolishing"; tone = Palette.GOOD; }
        else { status = "building"; tone = Palette.GOOD; }
        boolean said = !"building".equals(status) && !"demolishing".equals(status);
        VBox hand = Kept.scope("hand", () -> {
            VBox box = Kept.column(3);
            // A flow, not a row (FC2b): the status, Rush, Foreign crews and Cancel are wider together than the row, and the last wraps under the others.
            FlowPane buttons = Kept.flow(6, 4);
            buttons.setAlignment(Pos.CENTER_LEFT);
            List<Node> kids = new ArrayList<>();
            if (said) kids.add(Kept.scope("status", () -> chip(status, tone)));
            if (mine) {
                if (rushed) {
                    kids.add(Kept.scope("stop rush", () -> action("Stop rush", Palette.TEXT_BODY, () -> { g.rushSite(key, false); draw(); })));
                } else if (plan.owedOf(key) > share) {
                    double[] next = g.rushPreview(key);
                    kids.add(Kept.scope("rush", () -> {
                        Button rush = action("Rush", Palette.TEXT_BODY, () -> { g.rushSite(key, true); draw(); });
                        tip(rush, String.format("Overtime, month %.0f: %.2f times a month's work for %.3f times the crews' "
                                + "wages - about %s more this month. From the third month a month on overtime does less "
                                + "than a normal one.", next[0], next[1], ConstructionControl.OVERTIME_WAGE_BILL, money(next[2])));
                        return rush;
                    }));
                }
                if (handable) {
                    kids.add(Kept.scope("abroad", () -> {
                        Button foreign = action("Foreign crews", Palette.TEXT_BODY, () -> confirmAbroad(key));
                        tip(foreign, abroadTip(abroadCard));
                        return foreign;
                    }));
                }
                if (demolition == null) {
                    if (control.isCancelling(key)) {
                        kids.add(Kept.scope("keep", () -> action("Keep", Palette.TEXT_BODY, () -> { g.cancelSite(key, false); draw(); })));
                    } else if (g.isPavingSite(key)) {
                        // A Paved Road site that paves gravel roads is not stopped (0.7.70; ConstructionControl, F).
                        kids.add(Kept.scope("paving", () -> {
                            Label paving = caption(String.format(PAVING_WORDS, g.pavingNow()));
                            tip(paving, PAVING_TIP);
                            return paving;
                        }));
                    } else {
                        kids.add(Kept.scope("cancel", () -> action("Cancel", Palette.BAD, () -> confirmCancel(key))));
                    }
                }
            }
            Kept.set(buttons.getChildren(), kids);
            box.getChildren().add(buttons);
            if (rushed && mine) {
                double[] next = g.rushPreview(key);
                box.getChildren().add(Kept.scope("rush numbers", () -> {
                    Label numbers = caption(String.format("next: ×%.2f the work, +%s", next[1], money(next[2])));
                    if (next[1] < 1) numbers.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.WARN));
                    return numbers;
                }));
            }
            if (overtime != null && share > 0) {
                box.getChildren().add(Kept.scope("overtime", () -> {
                    double more = (work / share - 1) * 100;
                    // caption() sets its style on every draw, so the tired crews' amber below is set on both sides of its condition.
                    Label extra = caption(more >= 0 ? String.format("+%.0f%% on overtime", more)
                            : String.format("%.0f%% on overtime: tired crews", more));
                    if (more < 0) extra.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.WARN));
                    return extra;
                }));
            }
            if (handable) {
                box.getChildren().add(Kept.scope("abroad numbers", () -> caption(String.format("abroad: %s, %s, %s interest saved",
                        plusMoney(abroadCard.extra()), soonerWords(abroadCard.monthsSaved()), Formats.INSTANCE.reported(abroadCard.interestSaved())))));
            }
            if (abroad != null) {
                box.getChildren().add(Kept.scope("crews", () -> caption(String.format("foreign crews: %,.0f of %,.0f points left at %,.0f a month, %s; paid %s",
                        abroad.owed, abroad.points, abroad.pace, wholeMonths(abroad.monthsLeft()), money(abroad.paid)))));
            }
            return box;
        });

        Node icon = Kept.scope("icon", () -> iconTile(template));
        VBox main = Kept.column(4, what, progressBox);
        main.setMinWidth(0);
        HBox.setHgrow(main, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, icon, main, cell(finish, FINISH_W), cell(moneyBox, MONEY_W));
        top.setAlignment(Pos.TOP_LEFT);
        VBox row = Kept.column(5, top);
        if (hand.getChildren().size() > 1 || !((FlowPane) hand.getChildren().get(0)).getChildren().isEmpty()) {
            VBox.setMargin(hand, new Insets(0, 0, 0, ICON + Palette.GAP));
            row.getChildren().add(hand);
        }
        boolean focused = key.equals(focus);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;"
                + (focused ? " -fx-background-color: " + Palette.RAISED + ";" : ""));
        row.getProperties().put(ROW, key);
        row.getProperties().put(GROUP, city ? "city" : "theirs");
        return row;
    }

    /** A payer's tag: its words in the group's colour, and the words the bench reads it by. */
    private Label tag(String words, String colour) {
        Label l = chip(words, colour);
        l.getProperties().put(TAG, words);
        return l;
    }

    /** A stopped shell: what it holds, and Restart or Demolish. */
    private Node shellRow(ConstructionControl.Shell shell) {
        Game g = ui.game;
        BuildingsTemplate t = g.getBuildingManager().getTemplate(shell.templateId);
        double p = t == null ? 0 : t.getConstructionPoints();
        double fraction = p > 0 && shell.buildings > 0 ? Math.max(0, shell.progress / (shell.buildings * p)) : 0;

        VBox what = Kept.scope("what", () -> {
            Label title = Kept.label(shell.building);
            title.setWrapText(true);
            title.setMinWidth(0);
            title.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_LABEL));
            title.getProperties().put(NAME, shell.building);
            FlowPane who = Kept.flow(6, 2);
            who.setAlignment(Pos.CENTER_LEFT);
            Kept.set(who.getChildren(), List.<Node>of(Kept.scope("city", () -> tag("City", Palette.MONEY)),
                    Kept.scope("half", () -> caption(String.format("%,d half-built, stopped", shell.buildings)))));
            return Kept.column(2, title, who);
        });
        VBox progressBox = Kept.scope("progress", () -> {
            Label count = Kept.label(String.format("stopped at %.0f%%", fraction * 100));
            count.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            SegmentBar bar = segmentBar(List.of(Segment.of(fraction, Palette.TEXT_SPENT)), 1, null, 0, BAR_BAND);
            bar.setPrefHeight(12);
            bar.setMinHeight(12);
            return Kept.column(3, count, bar);
        });
        VBox finishBox = Kept.scope("finish", () -> Kept.column(2, chip("stopped", Palette.TEXT_MUTED), caption("no finish until restarted")));
        VBox moneyBox = Kept.scope("money", () -> {
            VBox box = Kept.column(2, figureLabel(money(shell.refunded) + " back", Palette.TEXT_LABEL), caption("holds its ground"));
            box.setAlignment(Pos.CENTER_RIGHT);
            return box;
        });
        Game.BuildQuote restart = g.quoteRestart(shell);
        Game.DemolitionQuote down = g.quoteShellDemolition(shell);
        VBox hand = Kept.scope("hand", () -> {
            FlowPane buttons = Kept.flow(6, 4);
            List<Node> kids = new ArrayList<>();
            if (restart != null) {
                kids.add(Kept.scope("restart", () -> {
                    // Asks first, with the money in it, as a cancel and a demolition do
                    // (after the docs pass: it spent the quote at a click).
                    Button again = action("Restart", Palette.TEXT_BODY, () -> confirmRestart(shell));
                    tip(again, String.format("Back on site for its remaining work at today's quote: %s - the work at today's "
                            + "wages, the %,.0f units of material it still has to draw, and the tax.", Formats.INSTANCE.paid(restart.total, shell.buildings),
                            restart.materialsNeeded));
                    return again;
                }));
            }
            if (down != null) {
                kids.add(Kept.scope("demolish", () -> action("Demolish", Palette.BAD, () -> confirmShellDemolition(shell))));
            }
            Kept.set(buttons.getChildren(), kids);
            return Kept.column(3, buttons);
        });
        Node icon = Kept.scope("icon", () -> iconTile(t));
        VBox main = Kept.column(4, what, progressBox);
        main.setMinWidth(0);
        HBox.setHgrow(main, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, icon, main, cell(finishBox, FINISH_W), cell(moneyBox, MONEY_W));
        top.setAlignment(Pos.TOP_LEFT);
        VBox row = Kept.column(5, top);
        if (!((FlowPane) hand.getChildren().get(0)).getChildren().isEmpty()) {
            VBox.setMargin(hand, new Insets(0, 0, 0, ICON + Palette.GAP));
            row.getChildren().add(hand);
        }
        row.setStyle("-fx-padding: 8 12 8 12; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        row.getProperties().put(ROW, "shell:" + shell.templateId);
        row.getProperties().put(GROUP, "shells");
        return row;
    }

    /* =====================================================================
       PULL DOWN: the city's buildings by kind, the businesses' and the
       landlords' for a buy-out, and the stopped shells; pick one, set the
       number, and the staging card says what it would do - the tax dial's
       pattern: nothing happens until "Demolish N", and Discard puts it back.
       (Construction > Pull down; the map card's Pull down is a later slice's.)
       ===================================================================== */

    /** Whether Pull down is docked beside the panel (UX23, slice 18): its level is on and the panel is the form drawn; wide it is the page. */
    boolean docked() { return PULL_DOWN.equals(homeOf(tab)) && ui.frame != null && ui.narrowNow(); }

    /** Whether a card of the dock is being drawn: what the page lays for the page's width is laid for the dock's. */
    private boolean docking;

    /**
     * Pull down docked: its head with the way it was reached ("Construction › Pull down") and a ×, and under it what the page is - the picker
     * (the line, the find box, the kinds) or, once a kind is picked, its staging card in the list's place; Discard brings the list back. Each
     * state is its own page of the dock, so the staging card and the picker never share a scope.
     */
    private void dockPullDown() {
        settlePick();
        List<java.util.function.Supplier<Node>> cards = List.of(
                () -> PanelPieces.dockHead("Construction › " + PULL_DOWN, "Put it away: the list of sites alone", () -> showTab(LIST)),
                () -> {
                    docking = true;
                    try {
                        return pullDown();
                    } finally {
                        docking = false;
                    }
                });
        ui.frame.dock.show(pick == null ? PULL_DOCK : STAGED_DOCK, cards);
    }

    /** A pick that has gone (the building came down, the shell was restarted) is let go. */
    private void settlePick() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        BuildingsTemplate t = pick == null ? null : bm.getTemplateByName(pick);
        ConstructionControl.Shell shell = pickShell && t != null ? bm.getControl().shellOf(t.getId()) : null;
        if (t == null || (pickShell && shell == null) || (!pickShell && g.demolishable(t) <= 0)) pick = null;
    }

    private VBox pullDown() {
        settlePick();
        // Picked, the staging card is the page: with its money, Demolish and Discard, which puts the list back. A scope of its
        // own, so the page's column is never the picker's list kept from the last draw, with the list's card style on it
        // (KeptCheck 42).
        if (pick != null) return Kept.scope("staged", () -> Kept.column(Palette.GAP, Kept.scope("staging", this::stagingCard)));

        // ---- the picker ----
        // Kept (KP3): the box is the one the last draw made, its text set only where it differs and never while it has the
        // focus (the player typing owns it), its listener added once and reading the screen when it fires; typed in, it
        // draws the page (UX23, slice 19: it refilled the list outside a draw, which made the rows' and headings' nodes outside the
        // pool, and the month's draw handed the pool's back in their place), and a draw sets the box to what the screen says without saying it was typed.
        TextField find = Kept.of(TextField.class, TextField::new);
        Kept.text(find, filter);
        find.setPromptText("Find a building");
        find.setMaxWidth(Double.MAX_VALUE);
        VBox list = Kept.column(2);
        if (Kept.isNew(find)) {
            find.textProperty().addListener((o, was, now) -> {
                if (Kept.drawing()) return;
                filter = now == null ? "" : now;
                draw();
            });
        }
        fillPicker(list);
        list.setStyle("-fx-padding: 4 8 8 8;" + Palette.block(Palette.PANEL, Palette.EDGE));
        VBox page = Kept.column(Palette.GAP,
                Kept.scope("pick line", () -> PanelPieces.sentence("Pick it on the map, or find it here", Palette.TEXT_LABEL)),
                Kept.scope("rules", this::rulesLine), find, list);
        // Docked, the picker is a card of the dock's own look over the map, as the dock's head is; wide it is the page's own column.
        if (docking) page.setStyle("-fx-padding: 12; -fx-background-radius: 12; -fx-border-radius: 12;" + Palette.block(Palette.PANEL, Palette.EDGE));
        return page;
    }

    /** The picker's rows: the city's own by kind, most first, then the businesses' and the landlords' for a buy-out, then the shells. */
    private void fillPicker(VBox list) {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        list.getChildren().clear();
        String f = filter == null ? "" : filter.trim().toLowerCase();
        List<BuildingsTemplate> city = new ArrayList<>(), theirs = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t == null) continue;
            long n = g.demolishable(t);
            if (n <= 0 || (!f.isEmpty() && !t.getName().toLowerCase().contains(f))) continue;
            if (g.isCitysToDemolish(t)) city.add(t);
            else if (g.isBuyOutable(t)) theirs.add(t);
        }
        // By count, the most first; kinds of a count by name.
        Comparator<BuildingsTemplate> byCount = Comparator.<BuildingsTemplate>comparingLong(g::demolishable).reversed().thenComparing(BuildingsTemplate::getName);
        city.sort(byCount);
        theirs.sort(byCount);
        List<ConstructionControl.Shell> shells = new ArrayList<>();
        for (ConstructionControl.Shell s : bm.getControl().shells()) {
            if (!f.isEmpty() && !s.building.toLowerCase().contains(f)) continue;
            shells.add(s);
        }
        // Kept (KP3): the headings and the "none standing" lines are scopes of their own, a row one keyed by its building (pickRow()).
        list.getChildren().add(Kept.scope("city head", () -> listHead(String.format("THE CITY'S OWN · %d KIND%s", city.size(), city.size() == 1 ? "" : "S"), "city")));
        if (city.isEmpty()) list.getChildren().add(Kept.scope("city none", () -> caption("none standing")));
        for (BuildingsTemplate t : city) list.getChildren().add(pickRow(t, g.demolishable(t), false));
        list.getChildren().add(Kept.scope("theirs head", () -> listHead("BUSINESSES' AND LANDLORDS' · BOUGHT OUT FIRST", "theirs")));
        if (theirs.isEmpty()) list.getChildren().add(Kept.scope("theirs none", () -> caption("none standing")));
        for (BuildingsTemplate t : theirs) list.getChildren().add(pickRow(t, g.demolishable(t), false));
        if (!shells.isEmpty()) {
            list.getChildren().add(Kept.scope("shells head", () -> listHead("STOPPED SHELLS", "shells")));
            for (ConstructionControl.Shell s : shells) list.getChildren().add(pickRow(bm.getTemplate(s.templateId), s.buildings, true, s.building));
        }
    }

    private Label listHead(String text, String kind) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + " -fx-padding: 8 0 2 2;");
        l.getProperties().put(HEAD, kind);
        return l;
    }

    private Node pickRow(BuildingsTemplate t, long n, boolean shell) { return pickRow(t, n, shell, t.getName()); }

    private Node pickRow(BuildingsTemplate t, long n, boolean shell, String name) {
        // Kept (KP3): a row is a scope keyed by its building (a shell's apart from the standing buildings').
        return Kept.scope((shell ? "shell:" : "building:") + name, () -> {
            boolean on = name.equals(pick) && shell == pickShell;
            Node icon = Kept.scope("icon", () -> {
                String svg = t == null ? Icons.CRANE : BuildingLook.icon(t), colour = t == null ? Palette.TEXT_LABEL : BuildingLook.colour(t);
                return Pieces.icon(svg, colour, 16);
            });
            Label label = Kept.label(name);
            label.setWrapText(false);
            label.setStyle(Palette.words(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
            VBox said = Kept.column(1, label);
            // UX23 (CHECK 3): fewer than stand can go where the model keeps some back (the builders' last depot, the port that links an island), and the row says why.
            String why = shell || t == null ? null : ui.game.demolishHeldBack(t);
            if (why != null) {
                said.getChildren().add(Kept.scope("held", () -> {
                    Label held = caption(String.format("%,d of %,d can go: %s", n, ui.game.standingToDemolish(t), why));
                    held.setWrapText(false);
                    held.getProperties().put(HELD, why);
                    return held;
                }));
            }
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            Label howMany = figureLabel(String.format("%,d", n), Palette.TEXT_MUTED);
            HBox row = Kept.row(8, icon, said, gap, howMany);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-padding: 6 8 6 8; -fx-cursor: hand; -fx-background-radius: " + Palette.RADIUS + ";"
                    + (on ? " -fx-background-color: " + Palette.PINNED + "; -fx-border-color: " + Palette.BUILDING
                            + "; -fx-border-width: 0 0 0 3;" : ""));
            row.getProperties().put(ROW, (shell ? "shell:" : "building:") + name);
            Kept.give(row.onMouseClickedProperty(), e -> {
                pick = name;
                pickShell = shell;
                count = 1;
                draw();
            });
            return row;
        });
    }

    private VBox stagingCard() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        VBox card = Kept.column(Palette.GAP);
        card.setStyle("-fx-padding: 14 16 14 16;" + Palette.block(Palette.PANEL, Palette.EDGE));
        card.setMaxWidth(Double.MAX_VALUE);
        BuildingsTemplate t = bm.getTemplateByName(pick);
        ConstructionControl.Shell shell = pickShell ? bm.getControl().shellOf(t.getId()) : null;
        // Kept (KP3): what the card says depends on what is picked, and each state is a scope of its own, so a pick
        // that is made hands nothing of the old card to the new one.
        card.getChildren().addAll(Kept.scope("picked", () -> pickedParts(t, shell)));
        return card;
    }

    /** The staging card's parts for a pick: its head with the count, what it would do, the buttons, the rules. */
    private List<Node> pickedParts(BuildingsTemplate t, ConstructionControl.Shell shell) {
        Game g = ui.game;
        List<Node> out = new ArrayList<>();
        boolean buyOut = !pickShell && g.isBuyOutable(t);
        long most = pickShell ? shell.buildings : g.demolishable(t);
        count = Math.max(1, Math.min(count, most));
        long n = pickShell ? shell.buildings : count;

        out.add(Kept.scope("head", () -> {
            Label title = Kept.label((buyOut ? "Buy out and demolish " : "Demolish ") + t.getName()
                    + (pickShell ? " (the shell)" : ""));
            title.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
            title.setWrapText(true);
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            HBox head = Kept.row(Palette.GAP, title, gap);
            head.setAlignment(Pos.CENTER_LEFT);
            if (!pickShell) {
                head.getChildren().addAll(Kept.scope("count", () -> {
                    Button less = action("−", Palette.TEXT_BODY, () -> { count = Math.max(1, count - 1); draw(); });
                    Button more = action("+", Palette.TEXT_BODY, () -> { count = Math.min(most, count + 1); draw(); });
                    Kept.give(less.disableProperty(), count <= 1);
                    Kept.give(more.disableProperty(), count >= most);
                    return List.<Node>of(less, figureLabel(String.valueOf(count), Palette.TEXT_HEAD), more,
                            caption("of " + most));
                }));
            }
            return head;
        }));
        out.add(Kept.scope("what it would do", () -> sectionCaption("WHAT IT WOULD DO")));

        Game.DemolitionQuote q;
        Game.BuyOutQuote b = null;
        if (pickShell) q = g.quoteShellDemolition(shell);
        else if (buyOut) { b = g.quoteBuyOut(t, n); q = b == null ? g.quoteDemolition(t, n) : b.demolition(); }
        else q = g.quoteDemolition(t, n);
        if (q == null) {
            out.add(Kept.scope("unpriced", () -> caption("It cannot be priced now.")));
            return out;
        }
        if (buyOut && b == null) {
            out.add(effect("A buy-out", "not now",
                    "the builders have no output to time a replacement by, so its business loss cannot be struck",
                    Palette.BAD));
            out.add(Kept.scope("rules", this::rulesLine));
            return out;
        }

        if (b != null) {
            out.add(effect("The owner is paid", Formats.INSTANCE.paid(b.compensation(), n),
                    payerLabel(g, b.sector()) + " keep their debts; the cash is theirs", Palette.TEXT_HEAD));
            out.add(effect("   the building, at its value to them", Formats.INSTANCE.reported(b.buildingValue()),
                    "its cost and its material at today's price", Palette.TEXT_LABEL));
            out.add(effect("   its ground, at the land market's price", Formats.INSTANCE.reported(b.ground()),
                    LandManager.areaWords(q.landSqFt()), Palette.TEXT_LABEL));
            out.add(effect("   their business loss", Formats.INSTANCE.reported(b.businessLoss()),
                    String.format("%.1f%% of their operating profit, for the %s a replacement would take",
                            b.profitShare() * 100, monthsWait(b.replacementMonths())), Palette.TEXT_LABEL));
        }
        out.add(effect("Ground freed", LandManager.areaWords(q.landSqFt()),
                "back on the land office's books when the work is done", Palette.TEXT_HEAD));
        if (q.posts() > 0) {
            out.add(effect("Posts removed", String.format("%,d", q.posts()),
                    "gone at the start of the month", Palette.WARN));
        }
        if (q.homes() > 0) {
            out.add(effect("Homes closed", String.format("%,d", q.homes()),
                    String.format("about %,.0f households move into what stands, crowded if they must, "
                            + "unhoused past that", q.households()), Palette.WARN));
        }
        if (q.places() > 0) {
            out.add(effect(placesWord(t), String.format("%,.0f", q.places()),
                    "gone with the building", Palette.WARN));
        }
        if (q.runningCost() > 0) {
            out.add(effect("Running cost saved", money(q.runningCost()) + " a month",
                    Ports.isPort(t) ? "the city's upkeep for the berth" : "payroll at today's staffing, plus upkeep", Palette.TEXT_HEAD));
        }
        // ...the share of its material a demolition recovers (0.7.106, ConstructionControl.SALVAGE_SHARE).
        String recovered = String.format("%.0f%% of its material comes back", ConstructionControl.SALVAGE_SHARE * 100);
        out.add(effect("Material back", String.format("%,.0f units", q.salvageUnits()),
                q.salvageAffordable() + 1e-9 < q.salvageUnits()
                        ? String.format("%s; the builders could pay for %,.0f units today, %s", recovered,
                                q.salvageAffordable(), Formats.INSTANCE.reported(q.salvageProceeds()))
                        : recovered + "; the builders would pay " + Formats.INSTANCE.reported(q.salvageProceeds()) + " today, to the treasury",
                Palette.TEXT_HEAD));
        String clearCost = pickShell ? unitPrice(q.price().total) : Formats.INSTANCE.paid(q.price().total, n);
        out.add(effect("Cost to clear the site", clearCost,
                String.format("%,.0f pts of work, 5%% of %s, with the builders' tax", q.points(),
                        pickShell ? "the work it holds" : "what it took to build"), Palette.WARN));
        out.add(effect("Takes", atTodaysQueue(q.months()),
                "the builders' crews, beside everything on site", Palette.TEXT_HEAD));

        double total = b != null ? b.total() : q.price().total;
        String verb = buyOut ? "Buy out and demolish " + n : "Demolish " + n;
        final Game.BuyOutQuote bq = b;
        final Game.DemolitionQuote dq = q;
        out.add(Kept.scope("buttons", () -> {
            Button go = Kept.of(Button.class, Button::new);
            go.setText(verb);
            go.setStyle(Palette.words(Palette.SIZE_BODY, "white") + " -fx-font-weight: bold;"
                    + " -fx-background-color: " + Palette.ALERT_EDGE + "; -fx-padding: 8 16 8 16; -fx-cursor: hand;");
            Kept.give(go.disableProperty(), total > g.getCash());
            Kept.give(go.onActionProperty(), e -> {
                if (pickShell) confirmShellDemolition(shell);
                else if (bq != null) confirmBuyOut(t, n, bq);
                else confirmDemolition(t, n, dq);
            });
            Button discard = Kept.of(Button.class, Button::new);
            discard.setText("Discard");
            Kept.give(discard.onActionProperty(), e -> { pick = null; count = 1; draw(); });
            Label sure = caption(total > g.getCash()
                    ? "The treasury is short of " + Formats.INSTANCE.reported(total - g.getCash()) + "."
                    : "Nothing happens until you press it.");
            // The words under the buttons, not beside them: the panel is no wider than the two buttons and the line together.
            HBox buttons = Kept.row(Palette.GAP, go, discard);
            buttons.setAlignment(Pos.CENTER_LEFT);
            VBox box = Kept.column(4, buttons, sure);
            VBox.setMargin(box, new Insets(8, 0, 0, 0));
            return box;
        }));
        out.add(Kept.scope("rules", this::rulesLine));
        return out;
    }

    /** The rules behind the card, a line and an (i). */
    private HBox rulesLine() {
        return infoLine("The city's own come down; a business's is bought first.",
                "DEMOLITION. A site of 5% of the building's construction points - Detroit's average demolition of "
                + "July 2015, US$14,855 (SIGTARP, 2017), over the average new home of 2015, US$289,415 (NAHB) - "
                + "priced as any order: the work at the builders' rate today, no material, and the tax. The building "
                + "closes as the month starts: its staff are let go, its households move into the homes that "
                + "stand (crowded, or unhoused, never deleted), its service goes. When the work is done the "
                + "builders buy what of its material comes back at the materials market's price, as much as their "
                + "cash covers - " + String.format("%.0f%%", ConstructionControl.SALVAGE_SHARE * 100) + " of it, "
                + "the middle of the 20 to 30% of building demolition debris recovered for recycling in the US "
                + "(EPA, 1998); the rest is rubble - and its ground is the city's free land again.\n\n"
                + "BUY-OUTS. A business's or a landlord's building is bought by compulsory purchase first "
                + "(Expropriations Act, R.S.O. 1990, c. E.26, ss. 13, 14 and 19): its market value - the building at "
                + "the value its owner's books and the property tax carry, and its ground at the land market's "
                + "price - and the business loss: its share of the owner's operating profit for the months a "
                + "replacement would take at today's queue, nothing for a loss. No owner here lives in what it "
                + "owns, so the 5% residential allowance of s. 18 does not apply. The owner keeps its loans, "
                + "bonds and mortgages - they are the business's, not the building's - and the cash.",
                true, Palette.SIZE_CAPTION, Palette.TEXT_MUTED, docking ? PageDock.WIDTH - 40 : 520);
    }

    private static String placesWord(BuildingsTemplate t) {
        if (t.getTeaches() != null && t.getTeaches() != EducationType.NONE) return "School places lost";
        if (t.getCare() != null && t.getCare() != CareType.NONE) return "Places of care lost";
        if (t.getSafety() == SafetyType.POLICE) return "Officers' places lost";
        if (t.getSafety() != null && t.getSafety() != SafetyType.NONE) return "Cells lost";
        return "Places lost";
    }

    /** One line of the staging card: what, its figure, and a note under it. */
    private HBox effect(String label, String value, String note, String tone) {
        // Kept (KP3): a line is a scope keyed by what it says, so a line that comes and goes (the buy-out's, the staff let go) slides nothing.
        return Kept.scope(label, () -> {
            Label what = Kept.label(label);
            what.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
            Label says = Kept.label(note);
            says.setWrapText(true);
            says.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            VBox left = Kept.column(1, what, says);
            HBox.setHgrow(left, Priority.ALWAYS);
            Label figure = figureLabel(value, tone);
            figure.setMinWidth(Region.USE_PREF_SIZE);
            HBox row = Kept.row(Palette.GAP, left, figure);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-padding: 6 0 6 0; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 0 0 1 0;");
            return row;
        });
    }

    /* =====================================================================
       THE CONFIRMATIONS, with the money in them (UserInterface.confirm()).
       ===================================================================== */

    /** The Paved Road site's words while it paves gravel roads (0.7.70), where Cancel would be: how many, and that it runs on. */
    static final String PAVING_WORDS = "%,d paving · no stop";

    /** ...and why. */
    static final String PAVING_TIP = "Some of these Paved Roads pave gravel roads, which carry their traffic until each"
            + " opens. A road dug a half at a time is not left as a shell, so the site runs until they are done.";

    private void confirmCancel(String key) {
        Game g = ui.game;
        BuildingsStacks s = g.getBuildingManager().stackOfKey(key);
        if (s == null) return;
        double[] back = g.cancelRefundNow(key);
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Back to the treasury, at most", money(back[0]) });
        lines.add(new String[] { "...of which material not drawn", money(back[1]) });
        ui.confirm(String.format("Stop %,d %s at the month's end?", s.getUnderConstruction(), s.getName()),
                "This month's work is done and billed; the rest of the prepayment comes back. The half-built shell "
                + "keeps its work and its ground.",
                lines, "Stop it", () -> { g.cancelSite(key, true); draw(); });
    }

    /**
     * The city hands one of its sites to the foreign crews (FC2b): the card as the model strikes it now, said before it is paid. A site the
     * month has since closed the card on is refused with the card's own reason, as a hand the model refuses is.
     */
    private void confirmAbroad(String key) {
        Game g = ui.game;
        Game.AbroadCard card = g.abroadPreview(key);
        if (!card.open()) { refused(card.why()); return; }
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Their price a point", unitPrice(card.pricePerPoint()) });
        lines.add(new String[] { "The extra, paid now", plusMoney(card.extra()) });
        lines.add(new String[] { "Finished in", wholeMonths(card.monthsAbroad()) });
        lines.add(new String[] { "At home", wholeMonths(card.monthsHome()) });
        lines.add(new String[] { "Months saved", Double.isFinite(card.monthsSaved()) ? wholeMonths(card.monthsSaved()) : "it never finishes at home" });
        lines.add(new String[] { "Interest saved", Formats.INSTANCE.reported(card.interestSaved()) });
        ui.confirm(String.format("Hand %s to the foreign crews?", card.building()),
                String.format("The foreign crews build the rest of this site at their own pace, %,.0f points a month. "
                        + "The site's other work stays with the city's crews. %sIt cannot be taken back.",
                        card.pace(), g.getBuildingManager().getControl().isRushed(key) ? "Its overtime stops. " : ""),
                lines, "Hand it over", () -> {
                    String why = g.handSiteAbroad(Kept.gesture(), key);   // in the money of its gesture (REV-CUR1 delta 7, Game.Gated)
                    if (why != null) refused(why);
                    draw();
                });
    }

    /** What the Foreign crews button says it does (FC2b), from the card's own getters. */
    private static String abroadTip(Game.AbroadCard card) {
        return String.format("The foreign crews build the rest of this site at their own pace, %,.0f points a month, and price, %s a point. "
                + "The city pays %s over the home price, the builders' tax in it. %s. That saves %s of interest on its cost, at the city's long rate.",
                card.pace(), unitPrice(card.pricePerPoint()), plusMoney(card.extra()), againstHome(card), Formats.INSTANCE.reported(card.interestSaved()));
    }

    /** The months abroad against the months at home, and the months saved (FC2b): "3 months against 10 months at home, 7 months sooner", or where home never finishes, that. */
    private static String againstHome(Game.AbroadCard card) {
        return Double.isFinite(card.monthsHome())
                ? String.format("Finished in %s against %s at home, %s", wholeMonths(card.monthsAbroad()), wholeMonths(card.monthsHome()), soonerWords(card.monthsSaved()))
                : String.format("Finished in %s, where at home it never finishes", wholeMonths(card.monthsAbroad()));
    }

    /** The months the foreign crews' figures are worded in (FC2b): "1 month", "3 months", "never" for endless. */
    private static String wholeMonths(double months) {
        if (!Double.isFinite(months)) return "never";
        long n = Math.round(months);
        return n == 1 ? "1 month" : String.format("%,d months", n);
    }

    /** The months a handover saves, as the card's caption says them: "3 months sooner", or "never done at home" where the wait at home is endless. */
    private static String soonerWords(double monthsSaved) {
        return Double.isFinite(monthsSaved) ? wholeMonths(monthsSaved) + " sooner" : "never done at home";
    }

    /** A sum the city pays over, with its plus (in thousands): "+$1.2M", and "-$40K" when it is a saving. */
    private static String plusMoney(double thousands) {
        return (thousands > 0 ? "+" : "") + Formats.INSTANCE.reported(thousands);
    }

    private void confirmDemolition(BuildingsTemplate t, long n, Game.DemolitionQuote q) {
        Game g = ui.game;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Cost to clear", Formats.INSTANCE.paid(q.price().total, n) });
        lines.add(new String[] { "Material back, at today's price", Formats.INSTANCE.reported(q.salvageProceeds()) });
        lines.add(new String[] { "Ground freed", LandManager.areaWords(q.landSqFt()) });
        ui.confirm(String.format("Demolish %,d %s?", n, t.getName()),
                "They close as the month starts. This cannot be undone.",
                lines, "Demolish " + n, () -> {
                    if (!g.demolish(Kept.gesture(), t, n)) refused(g.getLastHandRefusal());
                    pick = null;
                    count = 1;
                    draw();
                });
    }

    private void confirmBuyOut(BuildingsTemplate t, long n, Game.BuyOutQuote q) {
        Game g = ui.game;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "To " + payerLabel(g, q.sector()), Formats.INSTANCE.paid(q.compensation(), n) });
        lines.add(new String[] { "   building", Formats.INSTANCE.reported(q.buildingValue()) });
        lines.add(new String[] { "   ground", Formats.INSTANCE.reported(q.ground()) });
        lines.add(new String[] { "   business loss", Formats.INSTANCE.reported(q.businessLoss()) });
        lines.add(new String[] { "Cost to clear", Formats.INSTANCE.paid(q.demolition().price().total, n) });
        lines.add(new String[] { "Altogether", Formats.INSTANCE.reported(q.total()) });
        ui.confirm(String.format("Buy out and demolish %,d %s?", n, t.getName()),
                "A compulsory purchase at market value and the business loss, then the demolition. "
                + "This cannot be undone.",
                lines, "Buy out and demolish " + n, () -> {
                    if (!g.buyOutAndDemolish(Kept.gesture(), t, n)) refused(g.getLastHandRefusal());
                    pick = null;
                    count = 1;
                    draw();
                });
    }

    private void confirmRestart(ConstructionControl.Shell shell) {
        Game g = ui.game;
        Game.BuildQuote q = g.quoteRestart(shell);
        if (q == null) return;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Today's quote", Formats.INSTANCE.paid(q.total, shell.buildings) });
        lines.add(new String[] { "   the work left, at today's wages", Formats.INSTANCE.reported(q.sticker) });
        lines.add(new String[] { "   its material, at today's price", Formats.INSTANCE.reported(q.boughtInCost())
                + (q.materialsInStock > 0 ? String.format(" (+%,.0f units from the yard)", q.materialsInStock) : "") });
        lines.add(new String[] { "   the builders' sales tax", Formats.INSTANCE.reported(q.salesTax) });
        lines.add(new String[] { "Takes", atTodaysQueue(q.months) });
        ui.confirm(String.format("Restart %,d %s?", shell.buildings, shell.building),
                "Back on site for its remaining work at today's quote, paid now as any order is.",
                lines, "Restart", () -> {
                    if (!g.restartShell(Kept.gesture(), shell.templateId)) refused(g.getLastHandRefusal());
                    draw();
                });
    }

    private void confirmShellDemolition(ConstructionControl.Shell shell) {
        Game g = ui.game;
        Game.DemolitionQuote q = g.quoteShellDemolition(shell);
        if (q == null) return;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Cost to clear", unitPrice(q.price().total) });
        lines.add(new String[] { "Material back, at today's price", Formats.INSTANCE.reported(q.salvageProceeds()) });
        lines.add(new String[] { "Ground freed", LandManager.areaWords(q.landSqFt()) });
        ui.confirm(String.format("Demolish the shell of %,d %s?", shell.buildings, shell.building),
                "Its work is lost; its material and its ground come back when the demolition is done.",
                lines, "Demolish it", () -> {
                    if (!g.demolishShell(Kept.gesture(), shell.templateId)) refused(g.getLastHandRefusal());
                    pick = null;
                    draw();
                });
    }

    /** A hand the model refused, said where the player is looking. */
    private void refused(String why) {
        if (why != null) ui.confirm("Not done", "The city could not: " + why + ".", null, null, null);
    }

    /* =====================================================================
       THE PIECES this page is drawn with.
       ===================================================================== */

    /** Who placed an order, in the player's words: the city, the landlords, or the business by its name. */
    static String payerLabel(Game g, String payer) {
        if (payer == null || "City".equals(payer)) return "City";
        if (Sectors.REAL_ESTATE.equals(payer)) return "Landlords";
        Sector s = g.getSectors().byKey(payer);
        return s == null ? payer : s.label();
    }

    // Kept (KP3): every node of the page comes through Kept (new outside a draw), and each helper sets what it sets on both
    // sides of its conditions, so a label or a button handed back from another place is made what a new one is.

    private static Label sectionCaption(String text) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_HEAD) + " -fx-letter-spacing: 1;");
        return l;
    }

    private static Label head(String text) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        return l;
    }

    private static Label caption(String text) {
        Label l = Kept.label(text);
        l.setWrapText(true);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        return l;
    }

    private static Label figureLabel(String text, String tone) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.figureRegular(Palette.SIZE_BODY, tone));
        return l;
    }

    // The chip and its tint are Pieces.chip() and Pieces.tint() since 0.7.27.

    private static Button action(String text, String tone, Runnable act) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText(text);
        b.setStyle(Palette.words(Palette.SIZE_CAPTION, tone) + " -fx-background-color: transparent;"
                + " -fx-border-color: " + tone + "; -fx-border-radius: " + Palette.RADIUS + ";"
                + " -fx-padding: 3 9 3 9; -fx-cursor: hand;");
        Kept.give(b.onActionProperty(), e -> act.run());
        return b;
    }

    private static Label arrow(String glyph, boolean live, Runnable act) {
        Label l = Kept.label(glyph);
        l.setStyle(Palette.words(Palette.SIZE_CAPTION, live ? Palette.TEXT_LABEL : Palette.TEXT_SPENT)
                + (live ? " -fx-cursor: hand;" : ""));
        // Set on both sides of the condition: a kept arrow that went dead is handed back with no click, and one that lives is given this draw's.
        Kept.give(l.onMouseClickedProperty(), live ? e -> act.run() : null);
        return l;
    }

    private static void tip(Node node, String text) {
        Kept.tip(node, text, 250);
    }

    private static Region cell(Node content, double width) {
        StackPane box = Kept.stack(content);
        StackPane.setAlignment(content, Pos.CENTER_LEFT);
        box.setMinWidth(width);
        box.setPrefWidth(width);
        box.setMaxWidth(width);
        // A cell is not a grow() (set on both sides: a stack handed back from the other form is made this one).
        HBox.setHgrow(box, null);
        return box;
    }

    private static Region grow(Node content) {
        StackPane box = Kept.stack(content);
        StackPane.setAlignment(content, Pos.CENTER_LEFT);
        box.setMinWidth(110);
        box.setPrefWidth(200);
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }
}
