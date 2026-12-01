package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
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
 * The construction page (0.7.22): the builders' gauge, every site with its
 * order, its crews, its time and its money and the player's hand on it -
 * priority, rush, cancel, restart - a timeline of when each finishes, and
 * the Demolish tab, where the city's buildings come down and a business's
 * or a landlord's are bought out first.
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
 * death care.
 *
 * Reached from the right panel's "Open" and from Build's head; a build
 * card's "N on site", or a site's name on the right panel, opens it at that
 * site. The cancel, the demolition and the buy-out ask first, with the
 * money in the dialog (UserInterface.confirm()).
 */
final class ConstructionScreen {

    /** The screen's name, for clearMenu() and the rail (the Build tab owns it). */
    static final String SCREEN = "showConstruction";

    private final UserInterface ui;

    ConstructionScreen(UserInterface ui) { this.ui = ui; }

    /** The open tab - Sites, Timeline or Demolish - kept for the session. */
    String tab = "Sites";

    /** The site the page was opened at from a build card or the right panel's site name, drawn raised until another tab is opened. */
    String focus;

    /* The Demolish tab's staging: what is picked - a template's name, or a shell's - and how many. */
    String pick;
    boolean pickShell;
    long count = 1;
    String filter = "";

    /** The page, on the tab it was left on. */
    void show() { draw(); }

    /** ...at one site, from a build card's "N on site" or a site's name on the right panel. */
    void showSite(String key) {
        focus = key;
        tab = "Sites";
        draw();
    }

    void showTab(String which) {
        tab = which;
        focus = null;
        draw();
    }

    /** The Construction tab's kept nodes (Kept; study UP4, KP3): the page is drawn over them on each redraw, each tab in a scope of its own. */
    final Kept.Pool pool = new Kept.Pool();

    /** A new city or a load: nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
        pickerList = null;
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
     * KeptBench runs kept and built new for KeptCheck, on the tab the screen is on (Sites, Timeline or Demolish).
     * Each tab is a scope of its own, so nothing of one is handed to another; a site's row is a scope keyed by the site.
     */
    void drawPage() {
        Kept.scope(SCREEN, () -> {
            VBox page = Kept.column(Palette.GAP_LOOSE);
            page.setAlignment(Pos.TOP_LEFT);
            page.setPadding(new Insets(0, 18, UserInterface.PAGE_FOOT, 18));
            // Bound once in the page's life: a kept page is handed back already bound to the scroller.
            if (!page.maxWidthProperty().isBound()) {
                page.maxWidthProperty().bind(ui.menuScroller.widthProperty().subtract(24));
                page.prefWidthProperty().bind(ui.menuScroller.widthProperty().subtract(24));
            }
            page.getChildren().add(Kept.scope("head", () -> head()));
            page.getChildren().addAll(Kept.scope(tab, () -> {
                switch (tab) {
                    case "Timeline":
                        return List.<Node>of(Kept.scope("gauge", this::gauge), Kept.scope("timeline", this::timeline));
                    case "Demolish":
                        return List.<Node>of(Kept.scope("demolish", this::demolish));
                    default:
                        return List.<Node>of(Kept.scope("gauge", this::gauge), Kept.scope("sites", this::sites));
                }
            }));
            ui.setPage(page);
        });
    }

    /* =====================================================================
       THE HEAD: the title with the building area's swatch, the three tabs,
       and the way back to Build.
       ===================================================================== */

    private HBox head() {
        Label title = ui.pageTitle("CONSTRUCTION");
        HBox tabs = Kept.row(4);
        tabs.setAlignment(Pos.CENTER_LEFT);
        for (String name : new String[] { "Sites", "Timeline", "Demolish" }) {
            boolean on = name.equals(tab);
            Button b = Kept.of(Button.class, Button::new);
            b.setText(name);
            b.setStyle(Palette.words(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                    + " -fx-background-color: " + (on ? Palette.PINNED : "transparent") + ";"
                    + " -fx-background-radius: " + Palette.RADIUS + ";"
                    + " -fx-border-color: " + (on ? Palette.BUILDING : "transparent") + ";"
                    + " -fx-border-width: 0 0 2 0; -fx-padding: 6 12 6 12; -fx-cursor: hand;");
            Kept.give(b.onActionProperty(), e -> showTab(name));
            tabs.getChildren().add(b);
        }
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label back = stepChip("‹ Build", () -> ui.buildScreen.showBuildMenu(), true);
        HBox head = Kept.row(18, title, tabs, gap, back);
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        return head;
    }

    /* =====================================================================
       THE BUILDERS' GAUGE: what they do a month, everything owed on site,
       the queue that makes in months against the knee where the price of a
       point starts to rise (FC1; BA1, the landlords' twelve before it), and the
       material - and the bar that draws the queue.
       ===================================================================== */

    private VBox gauge() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        int output = g.getBuildingOutput();
        double atEveryPost = g.getBuildingOutputAtEveryPost();
        double owed = bm.pointsOwedOnSite();
        int sites = 0; long buildings = 0;
        for (BuildingsStacks s : bm.getStacksUnderConstruction()) { sites++; buildings += s.getUnderConstruction(); }
        for (ConstructionControl.Demolition d : bm.getControl().demolitions()) { sites++; buildings += d.buildings; }
        double queue = atEveryPost > 0 ? owed / atEveryPost : Double.NaN;
        // The knee of the price of a point (BuildersShort.KNEE_MONTHS): past it every order pays a premium, and the builders expand.
        double limit = BuildersShort.KNEE_MONTHS;
        double theirs = g.getBusinessInvestment().monthsOfWorkOnSite(Sectors.REAL_ESTATE, atEveryPost);

        // Kept (KP3): each cell of the bar is a scope of its own (limitCell() makes its nodes in the scope it is called in).
        final long siteCount = sites, buildingCount = buildings;
        VBox builders = Kept.scope("builders", () -> limitCell("BUILDERS", String.format("%,d pts", output), "a month, after the repairs",
                Palette.TEXT_HEAD));
        VBox onSite = Kept.scope("owed", () -> limitCell("OWED ON SITE", String.format("%,.0f pts", owed),
                String.format("across %d site%s, %,d building%s", siteCount, siteCount == 1 ? "" : "s",
                        buildingCount, buildingCount == 1 ? "" : "s"), Palette.TEXT_HEAD));
        VBox months = Kept.scope("queue", () -> limitCell("QUEUE", Double.isNaN(queue) ? "stalled" : String.format("≈ %.1f months", queue),
                "at today's crews",
                Double.isNaN(queue) ? Palette.BAD : queue > limit ? Palette.WARN : Palette.TEXT_HEAD));
        VBox material = Kept.scope("material", () -> limitCell("MATERIAL", String.format("%,d in the yard", bm.getConstructionMaterials()),
                "the rest bought as they build; the world's at " + money(bm.getConstructionMaterialPrice())
                        + " a unit", Palette.TEXT_HEAD));
        // The price of a point (FC1): the premium the queue at home's months set (FC2: the foreign crews' book is not in it).
        long premiumPct = Math.round(bm.scarcityPremium() * 100);
        VBox price = Kept.scope("price", () -> limitCell("PRICE OF A POINT",
                premiumPct > 0 ? String.format("+%d%%", premiumPct) : "no premium",
                "the queue at home's months set it", premiumPct > 0 ? Palette.WARN : Palette.TEXT_HEAD));
        // ...and the foreign crews' offer beside it (FC2): their excess now and the months past which the queue is theirs,
        // in Palette.WARN while an order placed now sends work abroad; "not on offer" with no trade on (the founding's first month).
        BuildingManager.ForeignTerms terms = bm.foreignTerms();
        boolean abroadNow = terms != null && terms.monthsQueued() > terms.thresholdMonths();
        VBox foreignCell = Kept.scope("foreign", () -> limitCell("FOREIGN CREWS",
                terms == null ? "not on offer" : String.format("+%d%%", Math.round(terms.share() * 100)),
                terms == null ? "no builders' month yet" : String.format("a point, for the queue past %.1f months", terms.thresholdMonths()),
                abroadNow ? Palette.WARN : Palette.TEXT_HEAD));
        HBox cells = vitalsBar(builders, onSite, months, material, price, foreignCell);

        // The bar: the queue up to where the premium is half its ceiling, a mark at the knee.
        double span = limit + BuildersShort.HALF_MONTHS;
        SegmentBar bar = segmentBar(List.of(Segment.of(Double.isNaN(queue) ? 1 : Math.min(1, queue / span),
                        Double.isNaN(queue) || queue > limit ? Palette.WARN : Palette.BUILDING)), 1,
                List.of(new Tick(limit / span, Palette.TEXT_LABEL, 2, null, null)), 0, BAR_BAND);
        Label zero = caption("0");
        Label mark = caption(String.format("%.0f months: the price of a point rises past it%s", limit,
                Double.isNaN(theirs) ? "" : String.format(" (the landlords' sites ≈ %.1f)", theirs)));
        Label end = caption(String.format("%.0f months", span));
        Region a = Kept.region(), b = Kept.region();
        HBox.setHgrow(a, Priority.ALWAYS);
        HBox.setHgrow(b, Priority.ALWAYS);
        HBox scale = Kept.row(0, zero, a, mark, b, end);
        HBox whole = Kept.row(Palette.GAP, infoButton(
                "The queue is everything owed on site over what the builders' crews would do a month with every "
                + "post filled, after the repairs - the reading every order's wait is quoted at. Past "
                + (int) limit + " months of it the price of a point rises, and the builders build themselves "
                + "another depot. No business is held to one order or to months of the queue: each weighs that "
                + "price and the interest on its wait, and stops ordering when they do not pay. "
                + "The yard's material is free to the city's orders; the crews buy the rest as they build, from "
                + "what they salvaged, then the plant, then the world - so no site in this model is ever short "
                + "of it.\n\n" + BuildScreen.buildersShortInfo(g.getCurrency()), false));
        VBox box = Kept.column(6, cells, bar, scale);
        // ...and, once a foreign contractor has built anything for the city, what it built, what it was paid and what is still its own (FC1).
        var contractor = g.getSectors().construction();
        double builtAbroad = contractor.getForeignPointsThisMonth(), book = contractor.getForeignBook();
        boolean foreign = abroadNow;
        if (foreign || builtAbroad > 0 || book > 0) {
            box.getChildren().add(Kept.scope("abroad", () -> {
                // ...and (REV-FC2) the share the points still theirs were handed at, which each is billed at: its payer's quote.
                Label abroad = Kept.label(String.format("FOREIGN CREWS: %,.0f pts built last month, %s paid abroad; %,.0f pts handed them this month, %,.0f pts still theirs%s%s",
                        builtAbroad, money(contractor.getForeignBillThisMonth()), contractor.getHandedAbroadThisMonth(), book,
                        book > 0 ? String.format(" at +%d%% a point", Math.round(contractor.getForeignBookShare() * 100)) : "",
                        foreign ? " - taking the queue past the threshold" : book > 0 ? " - finishing what it took" : ""));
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
        HBox headLine = Kept.row(Palette.GAP, sectionCaption("THE BUILDERS"), whole);
        headLine.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(4, headLine, box);
    }

    /**
     * How tall the page's bars are: the gauge's queue and each site's and
     * stopped shell's progress. They are Pieces.segmentBar() since 0.7.26 -
     * this page's own bar (a track, a fill and one mark, filling its width),
     * generalised when the land office needed it with ghosts and several
     * ticks - at this band, its track and its 2 px mark as they were.
     */
    private static final double BAR_BAND = 10;

    /* =====================================================================
       THE SITES

       One row a site: the city's own first, in the order its crews serve
       them, with the arrows that reorder them; then every other owner's,
       shared by the crews' rule; then the stopped shells. Each row: what it
       is and who ordered it, how far along, this month's crews, the time
       left at today's queue, what was paid and what the builders still owe
       on it, its status, and what the player can do to it.
       ===================================================================== */

    /** The columns, by width: the order, the building, its progress, crews and time, money, status and the hand. */
    private static final double COL_RANK = 34, COL_PROGRESS = 140, COL_CREWS = 100, COL_MONEY = 104,
            COL_STATUS = 168;

    private VBox sites() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        ConstructionControl control = bm.getControl();
        double output = g.getBuildingOutput();
        BuildingManager.Plan plan = bm.plan(output);
        // ...and the month's plan as the advance takes it, for the months left (Game.sitesPlan(), sitePaceMonths()), struck once for every row.
        BuildingManager.Plan pace = g.sitesPlan();
        double atEveryPost = g.getBuildingOutputAtEveryPost();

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
        table.getChildren().add(Kept.scope("header", this::headerRow));

        // A row is a scope keyed by its site's key (stable while the site stands), never its place in the list.
        List<String> cityOrder = bm.cityOrder();
        int rank = 0;
        for (String key : cityOrder) {
            final int at = ++rank;
            table.getChildren().add(Kept.scope("site:" + key, () -> siteRow(key, at, cityOrder.size(), plan, pace, output, atEveryPost)));
        }
        for (String key : bm.siteKeysOnSite()) {
            if (cityOrder.contains(key)) continue;
            table.getChildren().add(Kept.scope("site:" + key, () -> siteRow(key, 0, 0, plan, pace, output, atEveryPost)));
        }
        for (ConstructionControl.Shell shell : control.shells()) {
            table.getChildren().add(Kept.scope("shell:" + shell.templateId, () -> shellRow(shell)));
        }
        if (bm.siteKeysOnSite().isEmpty() && control.shells().isEmpty()) {
            table.getChildren().add(Kept.scope("none", () -> {
                Label none = Kept.label("Nothing on site. Order from Build, or demolish from the Demolish tab.");
                none.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + " -fx-padding: 14 12 14 12;");
                return none;
            }));
        }
        return table;
    }

    /** The table's top: its caption, a line on the crews' order, the (i) and, once an order is set, the way back to the crews' rule. */
    private HBox sitesTop(Game g, ConstructionControl control) {
        Label caption = sectionCaption("SITES");
        Label says = Kept.label(control.isPrioritySet()
                ? "The city's sites take its share of the crews in your order."
                : "Crews are shared by what each building can use. Order the city's own to serve them first.");
        says.setWrapText(true);
        says.setMinWidth(0);
        says.setMaxWidth(420);
        says.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        HBox top = Kept.row(Palette.GAP, caption, says, infoButton(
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
                + "restart it at today's quote or demolish it.", true));
        top.setAlignment(Pos.CENTER_LEFT);
        Region fill = Kept.region();
        HBox.setHgrow(fill, Priority.ALWAYS);
        top.getChildren().add(fill);
        if (control.isPrioritySet()) {
            top.getChildren().add(Kept.scope("reset", () -> stepChip("Back to the crews' rule", () -> { g.resetSiteOrder(); draw(); }, true)));
        }
        top.setStyle("-fx-padding: 10 12 6 12;");
        return top;
    }

    private HBox headerRow() {
        HBox row = Kept.row(Palette.GAP,
                cell(head(""), COL_RANK),
                grow(head("BUILDING")),
                cell(head("PROGRESS"), COL_PROGRESS),
                cell(head("CREWS · TIME LEFT"), COL_CREWS),
                cell(head("PAID · OWED"), COL_MONEY),
                cell(head("STATUS"), COL_STATUS));
        row.setStyle("-fx-padding: 2 12 4 12;");
        return row;
    }

    /**
     * One site on site: a stack or a demolition. `rank` is its place in the city's order, 0 for another owner's.
     * Kept (KP3): the row is drawn in the scope its caller keys by the site, each cell in a scope of its own and each
     * part that comes and goes (an arrow's number, the payers, the overtime line, the hand's buttons) in one of its own.
     */
    private Node siteRow(String key, int rank, int ranks, BuildingManager.Plan plan, BuildingManager.Plan pace, double output, double atEveryPost) {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        ConstructionControl control = bm.getControl();
        ConstructionControl.Demolition demolition = control.demolitionOf(key);
        BuildingsStacks stack = demolition == null ? bm.stackOfKey(key) : null;
        boolean mine = rank > 0;

        // ---- the order: the arrows on the city's own ----
        VBox order = Kept.scope("order", () -> {
            VBox box = Kept.column(0);
            box.setAlignment(Pos.CENTER);
            if (mine) {
                // While the dead wait their care heads the order (0.7.129), and a
                // depot of the city's beside it (0.7.130): an arrow moves a site
                // within its group, never across the line between them.
                int dead = bm.cityOrderFirst();
                int top = rank > dead ? dead + 1 : 1, bottom = rank > dead ? ranks : dead;
                box.getChildren().addAll(
                        arrow("▲", rank > top, () -> { g.moveSite(key, -1); draw(); }),
                        figureLabel(String.valueOf(rank), Palette.TEXT_LABEL),
                        arrow("▼", rank < bottom, () -> { g.moveSite(key, 1); draw(); }));
            }
            return box;
        });

        // ---- what it is, and who ordered it ----
        VBox what = Kept.scope("what", () -> {
            String name = bm.nameOfSite(key);
            Label title = Kept.label(name);
            title.setWrapText(true);
            title.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
            HBox who = Kept.row(6);
            who.setAlignment(Pos.CENTER_LEFT);
            if (demolition != null) {
                who.getChildren().add(Kept.scope("city", () -> chip("City", Palette.MONEY)));
                if (!"City".equals(demolition.from) && !"Shell".equals(demolition.from)) {
                    who.getChildren().add(Kept.scope("bought", () -> caption("bought from " + payerLabel(g, demolition.from))));
                }
            } else if (stack != null) {
                List<String> payers = new ArrayList<>();
                for (BuildingsStacks.Contract c : stack.getContracts()) payers.add(c.payer);
                if (payers.isEmpty()) payers.add("City");
                for (int i = 0; i < payers.size(); i++) {
                    String p = payers.get(i);
                    who.getChildren().add(Kept.scope("payer " + i, () -> chip(payerLabel(g, p), "City".equals(p) ? Palette.MONEY : Palette.BUSINESS)));
                }
            }
            return Kept.column(2, title, who);
        });

        // ---- progress: done of total, and the work ----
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
        VBox progressBox = Kept.scope("progress", () -> {
            Label count = Kept.label(String.format("%,d of %,d %s", done, total, doneWord));
            count.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            Label pct = figureLabel(String.format("%.0f%%", fraction * 100), Palette.TEXT_LABEL);
            Region spread = Kept.region();
            HBox.setHgrow(spread, Priority.ALWAYS);
            HBox countLine = Kept.row(4, count, spread, pct);
            SegmentBar progress = segmentBar(List.of(Segment.of(fraction, Palette.BUILDING)), 1, null, 0, BAR_BAND);
            progress.setPrefHeight(12);
            progress.setMinHeight(12);
            return Kept.column(3, countLine, progress);
        });

        // ---- this month's crews, and the time left ----
        double share = plan.shareOf(key), work = plan.workOf(key);
        ConstructionControl.Overtime overtime = plan.overtimeOf(key);
        String crewsText = output > 0 ? String.format("%.1f%% of crews", share / output * 100) : "no crews";
        // The one months-left every screen reads (Game.sitePaceMonths(), ASH1: the
        // site's pace at the month's plan, the rule's wait where it gives none):
        // the right panel, a build card and the Needs-you line give this site the
        // same months; a site the order starves says so in its status.
        double months = g.sitePaceMonths(key, pace);
        String left = demolition != null && demolition.closing ? "closes, then " + monthsWait(months)
                : monthsWait(months);
        VBox crewsBox = Kept.scope("crews", () -> {
            Label crews = figureLabel(crewsText, share > 0 ? Palette.TEXT_BODY : Palette.WARN);
            Label time = figureLabel(left, Palette.TEXT_BODY);
            VBox box = Kept.column(2, crews, time);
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
            return box;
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
            Label paidLabel = figureLabel(Double.isNaN(paid) ? "—" : money(paid), Palette.TEXT_LABEL);
            Label owedLabel = figureLabel(money(owedMoney) + " owed", Palette.TEXT_MUTED);
            return Kept.column(2, paidLabel, owedLabel);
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
        VBox statusBox = Kept.scope("status", () -> {
            VBox box = Kept.column(4);
            box.getChildren().add(chip(status, tone));
            // A flow, not a row (FC2b): Rush, Foreign crews and Cancel are wider together than the column, and the last wraps under the others.
            FlowPane hand = Kept.flow(4, 4);
            if (mine) {
                if (rushed) {
                    double[] next = g.rushPreview(key);
                    hand.getChildren().add(Kept.scope("stop rush", () -> action("Stop rush", Palette.TEXT_BODY, () -> { g.rushSite(key, false); draw(); })));
                    box.getChildren().add(Kept.scope("rush numbers", () -> {
                        Label numbers = caption(String.format("next: ×%.2f the work, +%s", next[1], money(next[2])));
                        if (next[1] < 1) numbers.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.WARN));
                        return numbers;
                    }));
                } else if (plan.owedOf(key) > share) {
                    double[] next = g.rushPreview(key);
                    hand.getChildren().add(Kept.scope("rush", () -> {
                        Button rush = action("Rush", Palette.TEXT_BODY, () -> { g.rushSite(key, true); draw(); });
                        tip(rush, String.format("Overtime, month %.0f: %.2f times a month's work for %.3f times the crews' "
                                + "wages - about %s more this month. From the third month a month on overtime does less "
                                + "than a normal one.", next[0], next[1], ConstructionControl.OVERTIME_WAGE_BILL, money(next[2])));
                        return rush;
                    }));
                }
                if (handable) {
                    hand.getChildren().add(Kept.scope("abroad", () -> {
                        Button foreign = action("Foreign crews", Palette.TEXT_BODY, () -> confirmAbroad(key));
                        tip(foreign, abroadTip(abroadCard));
                        return foreign;
                    }));
                }
                if (demolition == null) {
                    if (control.isCancelling(key)) {
                        hand.getChildren().add(Kept.scope("keep", () -> action("Keep", Palette.TEXT_BODY, () -> { g.cancelSite(key, false); draw(); })));
                    } else if (g.isPavingSite(key)) {
                        // A Paved Road site that paves gravel roads is not stopped (0.7.70; ConstructionControl, F).
                        hand.getChildren().add(Kept.scope("paving", () -> {
                            Label paving = caption(String.format(PAVING_WORDS, g.pavingNow()));
                            tip(paving, PAVING_TIP);
                            return paving;
                        }));
                    } else {
                        hand.getChildren().add(Kept.scope("cancel", () -> action("Cancel", Palette.BAD, () -> confirmCancel(key))));
                    }
                }
            } else if (demolition == null && (abroad == null || !"City".equals(abroad.payer))) {
                // The city's own site handed abroad is no one's order to speak of: the crews' line below says whose it is now.
                hand.getChildren().add(Kept.scope("theirs", () -> caption("their order")));
            }
            box.getChildren().add(hand);
            if (handable) {
                box.getChildren().add(Kept.scope("abroad numbers", () -> caption(String.format("abroad: %s, %s, %s interest saved",
                        plusMoney(abroadCard.extra()), soonerWords(abroadCard.monthsSaved()), money(abroadCard.interestSaved())))));
            }
            if (abroad != null) {
                // Under the hand rather than in it: the hand is a column's width, and a line this long beside "their order" would squeeze both.
                box.getChildren().add(Kept.scope("crews", () -> caption(String.format("foreign crews: %,.0f of %,.0f points left at %,.0f a month, %s; paid %s",
                        abroad.owed, abroad.points, abroad.pace, wholeMonths(abroad.monthsLeft()), money(abroad.paid)))));
            }
            return box;
        });

        HBox row = Kept.row(Palette.GAP,
                cell(order, COL_RANK),
                grow(what),
                cell(progressBox, COL_PROGRESS),
                cell(crewsBox, COL_CREWS),
                cell(moneyBox, COL_MONEY),
                cell(statusBox, COL_STATUS));
        row.setAlignment(Pos.CENTER_LEFT);
        boolean focused = key.equals(focus);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;"
                + (focused ? " -fx-background-color: " + Palette.RAISED + ";" : ""));
        return row;
    }

    /** A stopped shell: what it holds, and Restart or Demolish. */
    private Node shellRow(ConstructionControl.Shell shell) {
        Game g = ui.game;
        BuildingsTemplate t = g.getBuildingManager().getTemplate(shell.templateId);
        double p = t == null ? 0 : t.getConstructionPoints();
        double fraction = p > 0 && shell.buildings > 0 ? Math.max(0, shell.progress / (shell.buildings * p)) : 0;

        VBox what = Kept.scope("what", () -> {
            Label title = Kept.label(shell.building);
            title.setWrapText(false);
            title.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_LABEL));
            return Kept.column(2, title, Kept.row(6, chip("City", Palette.MONEY),
                    caption(String.format("%,d half-built, stopped", shell.buildings))));
        });
        VBox progressBox = Kept.scope("progress", () -> {
            Label count = Kept.label(String.format("stopped at %.0f%%", fraction * 100));
            count.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
            SegmentBar bar = segmentBar(List.of(Segment.of(fraction, Palette.TEXT_SPENT)), 1, null, 0, BAR_BAND);
            bar.setPrefHeight(12);
            bar.setMinHeight(12);
            return Kept.column(3, count, bar);
        });
        VBox crewsBox = Kept.scope("crews", () -> Kept.column(2, figureLabel("no crews", Palette.TEXT_MUTED), figureLabel("—", Palette.TEXT_MUTED)));
        VBox moneyBox = Kept.scope("money", () -> Kept.column(2, figureLabel(money(shell.refunded) + " back", Palette.TEXT_LABEL),
                caption("holds its ground")));
        Game.BuildQuote restart = g.quoteRestart(shell);
        Game.DemolitionQuote down = g.quoteShellDemolition(shell);
        VBox statusBox = Kept.scope("status", () -> {
            HBox hand = Kept.row(4);
            if (restart != null) {
                hand.getChildren().add(Kept.scope("restart", () -> {
                    // Asks first, with the money in it, as a cancel and a demolition do
                    // (after the docs pass: it spent the quote at a click).
                    Button again = action("Restart", Palette.TEXT_BODY, () -> confirmRestart(shell));
                    tip(again, String.format("Back on site for its remaining work at today's quote: %s - the work at today's "
                            + "wages, the %,.0f units of material it still has to draw, and the tax.", money(restart.total),
                            restart.materialsNeeded));
                    return again;
                }));
            }
            if (down != null) {
                hand.getChildren().add(Kept.scope("demolish", () -> action("Demolish", Palette.BAD, () -> confirmShellDemolition(shell))));
            }
            return Kept.column(4, chip("stopped", Palette.TEXT_MUTED), hand);
        });
        HBox row = Kept.row(Palette.GAP, cell(Kept.column(0), COL_RANK), grow(what), cell(progressBox, COL_PROGRESS),
                cell(crewsBox, COL_CREWS), cell(moneyBox, COL_MONEY), cell(statusBox, COL_STATUS));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 12 8 12; -fx-border-color: " + Palette.HAIRLINE + "; -fx-border-width: 1 0 0 0;");
        return row;
    }

    /* =====================================================================
       THE TIMELINE: a bar a site, from now to when it finishes at today's
       queue, the city's in its blue and everybody else's in the business
       violet; a stopped shell has no finish to draw.
       ===================================================================== */

    private VBox timeline() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        double atEveryPost = g.getBuildingOutputAtEveryPost();
        List<String> keys = new ArrayList<>(bm.cityOrder());
        for (String k : bm.siteKeysOnSite()) if (!keys.contains(k)) keys.add(k);
        List<String> names = new ArrayList<>();
        List<Double> months = new ArrayList<>();
        List<String> colours = new ArrayList<>();
        double longest = 0;
        BuildingManager.Plan pace = g.sitesPlan();
        for (String k : keys) {
            double m = g.sitePaceMonths(k, pace);
            names.add(bm.nameOfSite(k));
            months.add(m);
            colours.add(bm.isCitySite(k) ? Palette.MONEY : Palette.BUSINESS);
            if (!Double.isNaN(m) && m < 1e6) longest = Math.max(longest, m);
        }
        double axis = Math.min(TIMELINE_MAX, Math.max(12, Math.ceil(longest / 12) * 12));

        Label caption = sectionCaption("WHEN EACH FINISHES");
        HBox key = Kept.row(Palette.GAP_LOOSE, keySwatch(Palette.MONEY, "the city"),
                keySwatch(Palette.BUSINESS, "investors and landlords"));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, caption, infoButton("Each bar runs from now to when the site's last "
                + "building finishes at today's queue: this month's crews, held steady - orders placed later "
                + "take crews from it, and a site finishing frees crews for the rest. The city's sites with an "
                + "order set are timed in that order; a rushed one at each month's overtime.", false), gap, key);
        top.setAlignment(Pos.CENTER_LEFT);

        VBox box = Kept.column(6, top);
        box.setStyle("-fx-padding: 10 12 12 12;" + Palette.block(Palette.PANEL, Palette.EDGE));
        // Kept (KP3): what comes and goes is a scope of its own; the bars are a picture, told their figures.
        if (keys.isEmpty()) {
            box.getChildren().add(Kept.scope("nothing", () -> caption("Nothing on site.")));
        } else {
            box.getChildren().add(Kept.scope("bars", () -> {
                Timeline bars = Kept.of(Timeline.class, Timeline::new);
                bars.set(names, months, colours, axis);
                return bars;
            }));
        }
        if (!bm.getControl().shells().isEmpty()) {
            box.getChildren().add(Kept.scope("shells", () -> caption(bm.getControl().shells().size() + " stopped shell(s): no finish until restarted.")));
        }
        return box;
    }

    /** The longest the timeline's axis runs, in months: fifty years; a site later than that runs off its end. */
    static final double TIMELINE_MAX = 600;

    /**
     * The bars, laid out to the width they are given. Kept (KP3): a picture of the game's own, made once through
     * Kept.of() and told its figures by set(), which keeps its parts while the number of ticks and of sites holds
     * (the common month: the sites the same, their months moved) and builds them afresh when either changes. Its
     * parts are its own, made with new, never through Kept (Kept's pool is the page's).
     */
    private static final class Timeline extends Pane {
        /** The names' column, a row, and the band the years are labelled in above the bars, in pixels. */
        private static final double NAME = 210, ROW = 26, TOP = 18;
        private List<Double> months = List.of();
        private double axis = 12;
        private final List<Region> bars = new ArrayList<>();
        private final List<Label> names = new ArrayList<>(), ends = new ArrayList<>();
        private final List<Region> ticks = new ArrayList<>();
        private final List<Label> tickNames = new ArrayList<>();
        /** How many ticks and how many sites the parts were made for at the last set(); -1 before the first. */
        private int tickCount = -1, siteCount = -1;

        Timeline() { }

        /** The sites drawn now: their names, months to finish (NaN: stalled), bar colours, and the axis' length in months. */
        void set(List<String> siteNames, List<Double> months, List<String> colours, double axis) {
            boolean moved = this.axis != axis || !months.equals(this.months);
            this.months = months;
            this.axis = axis;
            int years = (int) Math.round(axis / 12);
            int every = years <= 6 ? 1 : years <= 15 ? 2 : years <= 30 ? 5 : 10;
            int wantTicks = years / every + 1;
            if (wantTicks != tickCount || siteNames.size() != siteCount) {
                tickCount = wantTicks;
                siteCount = siteNames.size();
                build();
            }
            int t = 0;
            for (int y = 0; y <= years; y += every, t++) {
                tickNames.get(t).setText(y == 0 ? "now" : "+" + y + " yr");
                Object was = tickNames.get(t).getUserData();
                double at = (double) y * 12;
                if (!(was instanceof Double d) || d != at) {
                    tickNames.get(t).setUserData(at);
                    moved = true;
                }
            }
            for (int i = 0; i < siteNames.size(); i++) {
                names.get(i).setText(siteNames.get(i));
                bars.get(i).setStyle("-fx-background-color: " + colours.get(i) + "; -fx-opacity: 0.85;"
                        + " -fx-background-radius: 4;");
                double m = months.get(i);
                ends.get(i).setText(Double.isNaN(m) ? "stalled" : m > axis ? monthsWait(m) + " ›" : monthsWait(m));
            }
            double h = TOP + ROW * siteNames.size() + 6;
            setMinHeight(h);
            setPrefHeight(h);
            if (moved) requestLayout();
        }

        /** The parts for tickCount ticks and siteCount sites: their text and colours are set() at once after. */
        private void build() {
            getChildren().clear();
            bars.clear();
            names.clear();
            ends.clear();
            ticks.clear();
            tickNames.clear();
            for (int t = 0; t < tickCount; t++) {
                Region tick = new Region();
                tick.setStyle("-fx-background-color: " + Palette.HAIRLINE + ";");
                ticks.add(tick);
                Label n = new Label();
                n.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
                tickNames.add(n);
            }
            getChildren().addAll(ticks);
            getChildren().addAll(tickNames);
            for (int i = 0; i < siteCount; i++) {
                Label name = new Label();
                name.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
                name.setMaxWidth(NAME - 10);
                Region bar = new Region();
                Label end = new Label();
                end.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
                names.add(name);
                bars.add(bar);
                ends.add(end);
            }
            getChildren().addAll(names);
            getChildren().addAll(bars);
            getChildren().addAll(ends);
        }

        @Override protected double computePrefWidth(double height) { return 600; }

        @Override protected void layoutChildren() {
            double w = getWidth();
            double x0 = NAME, span = Math.max(40, w - NAME - 90);
            double bottom = TOP + ROW * names.size();
            for (int i = 0; i < ticks.size(); i++) {
                double m = (Double) tickNames.get(i).getUserData();
                double x = x0 + span * m / axis;
                ticks.get(i).resizeRelocate(Math.round(x), TOP - 2, 1, bottom - TOP + 2);
                Label n = tickNames.get(i);
                double nw = n.prefWidth(-1);
                n.resizeRelocate(x - nw / 2, 0, nw, 14);
            }
            for (int i = 0; i < names.size(); i++) {
                double y = TOP + ROW * i + 4;
                Label name = names.get(i);
                name.resizeRelocate(0, y, NAME - 10, 18);
                double m = months.get(i);
                double len = Double.isNaN(m) ? 0 : span * Math.min(1, m / axis);
                bars.get(i).resizeRelocate(x0, y, Math.max(2, len), 18);
                Label end = ends.get(i);
                end.resizeRelocate(x0 + len + 6, y + 1, end.prefWidth(-1), 16);
            }
        }
    }

    /* =====================================================================
       DEMOLISH: the city's buildings by type, the stopped shells, and the
       businesses' and landlords' for a buy-out; pick one, set the number,
       and the staging card says what it would do - the tax dial's pattern:
       nothing happens until "Demolish N", and Discard puts it back.
       ===================================================================== */

    /** The picker's list of rows as the last draw made it, which the find box refills in place as it is typed in. */
    private VBox pickerList;

    private HBox demolish() {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();

        // ---- the picker ----
        // Kept (KP3): the box is the one the last draw made, its text set only where it differs and never while it has the
        // focus (the player typing owns it), its listener added once and reading the screen when it fires; typed in, it
        // refills the list in place as it always did, and a draw sets the box to what the screen says without saying it was typed.
        TextField find = Kept.of(TextField.class, TextField::new);
        Kept.text(find, filter);
        find.setPromptText("Find a building");
        find.setMaxWidth(Double.MAX_VALUE);
        VBox list = Kept.column(2);
        pickerList = list;
        if (Kept.isNew(find)) {
            find.textProperty().addListener((o, was, now) -> {
                if (Kept.drawing()) return;
                filter = now == null ? "" : now;
                fillPicker(pickerList);
            });
        }
        fillPicker(list);
        javafx.scene.control.ScrollPane scroller = Kept.of(javafx.scene.control.ScrollPane.class,
                javafx.scene.control.ScrollPane::new);
        if (scroller.getContent() != list) scroller.setContent(list);
        scroller.setFitToWidth(true);
        scroller.setPrefHeight(460);
        scroller.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox picker = Kept.column(6, Kept.scope("picker caption", () -> sectionCaption("WHAT TO PULL DOWN")), find, scroller);
        picker.setPrefWidth(290);
        picker.setMinWidth(250);
        picker.setStyle("-fx-padding: 10 10 10 10;" + Palette.block(Palette.PANEL, Palette.EDGE));

        // ---- the staging card ----
        VBox stage = Kept.scope("staging", this::stagingCard);
        HBox.setHgrow(stage, Priority.ALWAYS);
        HBox both = Kept.row(Palette.GAP_LOOSE, picker, stage);
        both.setMaxWidth(Double.MAX_VALUE);
        return both;
    }

    /** The picker's rows: the city's buildings, the shells, then the businesses' and the landlords'. */
    private void fillPicker(VBox list) {
        Game g = ui.game;
        BuildingManager bm = g.getBuildingManager();
        list.getChildren().clear();
        String f = filter == null ? "" : filter.trim().toLowerCase();
        List<Node> city = new ArrayList<>(), theirs = new ArrayList<>(), shells = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (t == null) continue;
            long n = g.demolishable(t);
            if (n <= 0 || (!f.isEmpty() && !t.getName().toLowerCase().contains(f))) continue;
            if (g.isCitysToDemolish(t)) city.add(pickRow(t.getName(), n, false));
            else if (g.isBuyOutable(t)) theirs.add(pickRow(t.getName(), n, false));
        }
        for (ConstructionControl.Shell s : bm.getControl().shells()) {
            if (!f.isEmpty() && !s.building.toLowerCase().contains(f)) continue;
            shells.add(pickRow(s.building, s.buildings, true));
        }
        // Kept (KP3): the headings and the "none standing" lines are scopes of their own, a row one keyed by its building (pickRow()).
        list.getChildren().add(Kept.scope("city head", () -> listHead("THE CITY'S BUILDINGS")));
        if (city.isEmpty()) list.getChildren().add(Kept.scope("city none", () -> caption("none standing")));
        list.getChildren().addAll(city);
        if (!shells.isEmpty()) {
            list.getChildren().add(Kept.scope("shells head", () -> listHead("STOPPED SHELLS")));
            list.getChildren().addAll(shells);
        }
        list.getChildren().add(Kept.scope("theirs head", () -> listHead("BUSINESSES' AND LANDLORDS' - BUY OUT FIRST")));
        if (theirs.isEmpty()) list.getChildren().add(Kept.scope("theirs none", () -> caption("none standing")));
        list.getChildren().addAll(theirs);
    }

    private Label listHead(String text) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setStyle(Palette.strong(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + " -fx-padding: 8 0 2 2;");
        return l;
    }

    private Node pickRow(String name, long n, boolean shell) {
        // Kept (KP3): a row is a scope keyed by its building (a shell's apart from the standing buildings').
        return Kept.scope((shell ? "shell:" : "building:") + name, () -> {
            boolean on = name.equals(pick) && shell == pickShell;
            Label label = Kept.label(name);
            label.setWrapText(false);
            label.setStyle(Palette.words(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
            Region gap = Kept.region();
            HBox.setHgrow(gap, Priority.ALWAYS);
            Label howMany = figureLabel(String.format("%,d", n), Palette.TEXT_MUTED);
            HBox row = Kept.row(6, label, gap, howMany);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-padding: 6 8 6 8; -fx-cursor: hand; -fx-background-radius: " + Palette.RADIUS + ";"
                    + (on ? " -fx-background-color: " + Palette.PINNED + "; -fx-border-color: " + Palette.BUILDING
                            + "; -fx-border-width: 0 0 0 3;" : ""));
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
        BuildingsTemplate t = pick == null ? null : bm.getTemplateByName(pick);
        ConstructionControl.Shell shell = pickShell && t != null ? bm.getControl().shellOf(t.getId()) : null;
        // Kept (KP3): what the card says depends on what is picked, and each state is a scope of its own, so a pick
        // that is let go (the building came down) or made hands nothing of the old card to the new one.
        if (t == null || (pickShell && shell == null) || (!pickShell && g.demolishable(t) <= 0)) {
            pick = null;
            card.getChildren().addAll(Kept.scope("nothing picked", () -> {
                Label none = Kept.label("Pick a building on the left.");
                none.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
                return List.<Node>of(sectionCaption("WHAT IT WOULD DO"), none, rulesLine());
            }));
            return card;
        }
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
            out.add(effect("The owner is paid", money(b.compensation()),
                    payerLabel(g, b.sector()) + " keep their debts; the cash is theirs", Palette.TEXT_HEAD));
            out.add(effect("   the building, at its value to them", money(b.buildingValue()),
                    "its cost and its material at today's price", Palette.TEXT_LABEL));
            out.add(effect("   its ground, at the land market's price", money(b.ground()),
                    LandManager.areaWords(q.landSqFt()), Palette.TEXT_LABEL));
            out.add(effect("   their business loss", money(b.businessLoss()),
                    String.format("%.1f%% of their operating profit, for the %s a replacement would take",
                            b.profitShare() * 100, monthsWait(b.replacementMonths())), Palette.TEXT_LABEL));
        }
        out.add(effect("Ground freed", LandManager.areaWords(q.landSqFt()),
                "back on the land office's books when the work is done", Palette.TEXT_HEAD));
        if (q.posts() > 0) {
            out.add(effect("Staff let go", String.format("%,d", q.posts()),
                    "the month starts without their posts", Palette.WARN));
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
                    "its staff and its upkeep", Palette.TEXT_HEAD));
        }
        // ...the share of its material a demolition recovers (0.7.106, ConstructionControl.SALVAGE_SHARE).
        String recovered = String.format("%.0f%% of its material comes back", ConstructionControl.SALVAGE_SHARE * 100);
        out.add(effect("Material back", String.format("%,.0f units", q.salvageUnits()),
                q.salvageAffordable() + 1e-9 < q.salvageUnits()
                        ? String.format("%s; the builders could pay for %,.0f units today, %s", recovered,
                                q.salvageAffordable(), money(q.salvageProceeds()))
                        : recovered + "; the builders would pay " + money(q.salvageProceeds()) + " today, to the treasury",
                Palette.TEXT_HEAD));
        out.add(effect("Cost to clear the site", money(q.price().total),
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
                    ? "The treasury is short of " + money(total - g.getCash()) + "."
                    : "Nothing happens until you press it.");
            HBox buttons = Kept.row(Palette.GAP, go, discard, sure);
            buttons.setAlignment(Pos.CENTER_LEFT);
            VBox.setMargin(buttons, new Insets(8, 0, 0, 0));
            return buttons;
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
                true, Palette.SIZE_CAPTION, Palette.TEXT_MUTED, 520);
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
        lines.add(new String[] { "Their price a point", money(card.pricePerPoint()) });
        lines.add(new String[] { "The extra, paid now", plusMoney(card.extra()) });
        lines.add(new String[] { "Finished in", wholeMonths(card.monthsAbroad()) });
        lines.add(new String[] { "At home", wholeMonths(card.monthsHome()) });
        lines.add(new String[] { "Months saved", Double.isFinite(card.monthsSaved()) ? wholeMonths(card.monthsSaved()) : "it never finishes at home" });
        lines.add(new String[] { "Interest saved", money(card.interestSaved()) });
        ui.confirm(String.format("Hand %s to the foreign crews?", card.building()),
                String.format("The foreign crews build the rest of this site at their own pace, %,.0f points a month. "
                        + "The site's other work stays with the city's crews. %sIt cannot be taken back.",
                        card.pace(), g.getBuildingManager().getControl().isRushed(key) ? "Its overtime stops. " : ""),
                lines, "Hand it over", () -> {
                    String why = g.handSiteAbroad(key);
                    if (why != null) refused(why);
                    draw();
                });
    }

    /** What the Foreign crews button says it does (FC2b), from the card's own getters. */
    private static String abroadTip(Game.AbroadCard card) {
        return String.format("The foreign crews build the rest of this site at their own pace, %,.0f points a month, and price, %s a point. "
                + "The city pays %s over the home price, the builders' tax in it. %s. That saves %s of interest on its cost, at the city's long rate.",
                card.pace(), money(card.pricePerPoint()), plusMoney(card.extra()), againstHome(card), money(card.interestSaved()));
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

    /** A sum the city pays over, with its plus (thousands, as money() takes them): "+$1.2M", and "-$40K" when it is a saving. */
    private static String plusMoney(double thousands) {
        return (thousands > 0 ? "+" : "") + money(thousands);
    }

    private void confirmDemolition(BuildingsTemplate t, long n, Game.DemolitionQuote q) {
        Game g = ui.game;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Cost to clear", money(q.price().total) });
        lines.add(new String[] { "Material back, at today's price", money(q.salvageProceeds()) });
        lines.add(new String[] { "Ground freed", LandManager.areaWords(q.landSqFt()) });
        ui.confirm(String.format("Demolish %,d %s?", n, t.getName()),
                "They close as the month starts. This cannot be undone.",
                lines, "Demolish " + n, () -> {
                    if (!g.demolish(t, n)) refused(g.getLastHandRefusal());
                    pick = null;
                    count = 1;
                    draw();
                });
    }

    private void confirmBuyOut(BuildingsTemplate t, long n, Game.BuyOutQuote q) {
        Game g = ui.game;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "To " + payerLabel(g, q.sector()), money(q.compensation()) });
        lines.add(new String[] { "   building", money(q.buildingValue()) });
        lines.add(new String[] { "   ground", money(q.ground()) });
        lines.add(new String[] { "   business loss", money(q.businessLoss()) });
        lines.add(new String[] { "Cost to clear", money(q.demolition().price().total) });
        lines.add(new String[] { "Altogether", money(q.total()) });
        ui.confirm(String.format("Buy out and demolish %,d %s?", n, t.getName()),
                "A compulsory purchase at market value and the business loss, then the demolition. "
                + "This cannot be undone.",
                lines, "Buy out and demolish " + n, () -> {
                    if (!g.buyOutAndDemolish(t, n)) refused(g.getLastHandRefusal());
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
        lines.add(new String[] { "Today's quote", money(q.total) });
        lines.add(new String[] { "   the work left, at today's wages", money(q.sticker) });
        lines.add(new String[] { "   its material, at today's price", money(q.boughtInCost())
                + (q.materialsInStock > 0 ? String.format(" (+%,.0f units from the yard)", q.materialsInStock) : "") });
        lines.add(new String[] { "   the builders' sales tax", money(q.salesTax) });
        lines.add(new String[] { "Takes", atTodaysQueue(q.months) });
        ui.confirm(String.format("Restart %,d %s?", shell.buildings, shell.building),
                "Back on site for its remaining work at today's quote, paid now as any order is.",
                lines, "Restart", () -> {
                    if (!g.restartShell(shell.templateId)) refused(g.getLastHandRefusal());
                    draw();
                });
    }

    private void confirmShellDemolition(ConstructionControl.Shell shell) {
        Game g = ui.game;
        Game.DemolitionQuote q = g.quoteShellDemolition(shell);
        if (q == null) return;
        List<String[]> lines = new ArrayList<>();
        lines.add(new String[] { "Cost to clear", money(q.price().total) });
        lines.add(new String[] { "Material back, at today's price", money(q.salvageProceeds()) });
        lines.add(new String[] { "Ground freed", LandManager.areaWords(q.landSqFt()) });
        ui.confirm(String.format("Demolish the shell of %,d %s?", shell.buildings, shell.building),
                "Its work is lost; its material and its ground come back when the demolition is done.",
                lines, "Demolish it", () -> {
                    if (!g.demolishShell(shell.templateId)) refused(g.getLastHandRefusal());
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
