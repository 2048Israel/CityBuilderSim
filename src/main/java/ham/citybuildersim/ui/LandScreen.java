package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The land office: whether the city has room to grow, and which ground to
 * buy - since 0.7.61 round the city's map (batch J4; the project's
 * spec-land.md 2.8): a head with how the city pays; the HERO ROW, the map
 * (MapView, 600 x 400: the city's land and its offers hatched and numbered
 * over the world, Expand to lay it over the whole window) and beside it THE
 * CITY - its size in km2, its share of the world's iron, the four sides as
 * chips (a side listing fewer than six with its count) and the chosen side's
 * six places as rows, each its place (#), its size (its blocks on hover),
 * its ground and water as a bar, its deposits, its price, its price a dry
 * km2 and Buy - or, waiting for room, one muted line (0.7.69);
 * then THE GROUND - the ground free now and the best N as one bar, "Buy the
 * best N" over it; what the ground is worth to the city in four cards - the
 * margin, the ground on top of the build, the ore and oil, who is waiting;
 * the price of ground over the city's life behind "details"; and, when the
 * city is short, the funding page in the same frame. (Until 0.7.60 the best
 * nine of the forty offers stood as a three-by-three of cards.)
 *
 * BEST VALUE is the office's best: the cheapest dry ground a square foot
 * with any ore and water in it paid for inside its price (Game.landShelf()'s
 * order) - Jerus's "the best one is always at the top left", the shelf's
 * first card until 0.7.60; since 0.7.61 the tag on its row and on its side's
 * chip, and "Buy the best N" buys the shelf's first N. It is not
 * LandMarket.bestValue(), the most dry ground a dollar among the offers not
 * mostly sea, which Build's shortcut buys for room (Game.bestOffer()). MOST
 * ORE is LandMarket.richest() in iron.
 *
 * In US dollars since 0.7.6: every offer shows its dollar price and what
 * that costs in local money at today's rate, and a chip pair at the top
 * chooses whether the treasury converts cash for it (the default) or pays
 * out of the vault. Since 0.7.13 an offer's price is in the money the toggle
 * pays in, its button stays live and, short, opens the funding page sized to
 * the gap (showLandFunding()), and a control buys the best N at once
 * (nextPlots()); since 0.7.61 its size is in square kilometres, and since
 * 0.7.64 the ground free and the bar's figures too - under a hundredth of a
 * square kilometre in square metres since 0.7.68, ground prices a square
 * metre (LandManager.areaWords(), perM2()).
 *
 * WHY THE REDRAW (0.7.26). Jerus, on the screens not yet redone: "the others
 * are still full of text and the design could be more intuitive and fun". The
 * office was a ledger round its cards - a paragraph pinned over them, a
 * hand-built position bar, four statements under them - and two of its
 * verdicts were wrong: a red "USED" at 90% of the ground built on, where a
 * city sits for centuries with nothing waiting (it takes NEEDS YOU's GROUND
 * row now, CityNeeds.ground()), and "Who is waiting", which matched a word and
 * missed a sector refused at the last moment (it reads
 * Game.getLandBlockedSectors() now). Nothing it said is gone: what is not on a
 * card is behind an (i). The design study is the project's
 * spec-land-0726.md.
 *
 * What it says is worked out in methods that make no node (strip(),
 * groundFigures(), cityLine(), sideChips(), sideRows(), margin(), and the
 * rest), so a probe without the toolkit can read every word on a played
 * city; the drawing methods lay those out. Since 0.7.137 (batch M6) it also
 * words and draws the expanded map's card for buying from the map (THE CARD
 * ON THE MAP: mapCard(), mapCardNode()), its rows' words and figures the
 * card's. Split out of UserInterface on 2026-09-18; the rail calls
 * showLandMenu(), as do Build's LAND FREE and its no-land and no-deposit
 * pages, NEEDS YOU's GROUND row, HOW THE CITY IS's GROUND USED and the
 * inbox's landlock notice.
 */
final class LandScreen {

    /** The window this screen draws into: its game, its root, its clearMenu(). */
    private final UserInterface ui;

    LandScreen(UserInterface ui) { this.ui = ui; }

    /* =====================================================================
       THE LAND OFFICE (0.7.26)

       The question is "have I room for the city to grow, and which ground
       should I buy?", and the page answers it top down (since 0.7.61):

         the head        - "Land office", its (i), the pay toggle with a line
                           under it, and the way back to Build;
         THE HERO ROW    - the map at the left, 600 x 400 (MapView), and at
                           the right THE CITY, the sides as chips and the
                           chosen side's six places as rows (THE CITY AND ITS
                           SIDES);
         THE BEST N      - the Buy-the-best-N control, then THE GROUND: four
                           cells (the ground free, who is waiting, what the
                           world asks, what investors pay) and the ground as
                           a bar: free now solid, then the best N offers as
                           numbered ghosts, on a scale of the two together so
                           the bar always reads - at "everything owned" the
                           free ground of a built-over city is a hair;
         WHAT THE GROUND IS WORTH - the margin, the ground on top of the
                           build, the ore and oil, who is waiting;
         details         - the world's price of ground over the city's life.

       NOT A RING OF "USED": the share of the ground built on sits at 95-100%
       for centuries with nothing wrong (the design study measured 120 months
       of 120 at 95% or more in the 2,400-month playtest city, none of them
       with a sector waiting), so a ring of it would be red for good and say
       nothing. Its verdict is the free ground's, NEEDS YOU's.

       PRICES ARE NEUTRAL, red only when no way pays without debt
       (canAffordParcel(): converting, the cash is short; from the vault, the
       cash cannot top it up either). A Buy button that needs a loan, or the
       vault short, says so in its label and is outlined (0.7.34; grey
       before) - where a green price sat beside "the vault is short" on the
       same card before. Since 0.7.61 a row's button says "Buy", filled, or
       "Fund", outlined, the price beside it in its own column.
       ===================================================================== */

    /** How many offers the best-N control buys; kept across redraws, held inside 1..listed. */
    int nextCount = 5;

    /** Whether "details" is open; kept while the game runs, as the page's place is. */
    boolean detailsOpen = false;

    /* ------------- what the page remembers between draws (0.7.26) -------------
     *
     * Only for the moving parts: a purchase widens the bar's solid ground
     * from what was free before it and pops "+N deposits" on the Ore card;
     * the plots the purchase brought onto the shelf carry NEW for the rest of
     * the month; and the figures the month moves (THE WORLD ASKS, a plot's
     * local price) pop when it turns. Every figure is still read from the
     * model on every draw; these only say what changed. A new city or a load
     * forgets them (forget(), from the window's anotherCity()).
     * ------------------------------------------------------------------------- */

    /** The ground free just before the purchase being drawn, or NaN: the solid segment grows from it. */
    private double freeBeforeBuying = Double.NaN;

    /** The deposits owned just before it, or -1: the Ore card pops the difference. */
    private int depositsBeforeBuying = -1;

    /** The plot ids on the shelf at the last draw, or null before the first. */
    private java.util.Set<Integer> lastShelf;

    /** An offer whose id is above this is NEW (ids only grow: LandMarket's next id)... */
    private int newAbove = Integer.MAX_VALUE;

    /** ...in this month only. */
    private int newMonth = -1;

    /** The month, the rate and the world's dollar price at the last draw: what the month's pop compares. */
    private int shownMonth = -1;
    private double shownRate = Double.NaN, shownWorldUsd = Double.NaN;

    /** The waiting card as last drawn, for the strip's click to scroll to. */
    private Region waitingCard;

    /** The map, the small view's and Expand's (MapView); made the first time the office is drawn, as the toolkit is up by then. */
    private MapView map;

    /** The side whose six places the rows show (0 north, 1 east, 2 south, 3 west), -1 until the office's best decides it; and the offer picked on it, its place (0 to 5), or -1. */
    int side = -1, place = -1;

    /**
     * The land office's kept nodes (Kept; study UP4, KP2): the office, the funding page and the page for when the
     * city fell short are one screen's three pages, so one pool serves them, and going from one to another is an
     * arrival, which forgets it. The map is not in it: MapView is made once and held in `map`.
     */
    final Kept.Pool pool = new Kept.Pool();

    /** A new city or a load: nothing on its shelf is new to the player, nothing has just been bought, and nothing of the last city's page is kept. */
    void forget() {
        pool.forget();
        leaveZoning();
        side = -1;
        place = -1;
        if (map != null) map.forget();
        freeBeforeBuying = Double.NaN;
        depositsBeforeBuying = -1;
        lastShelf = null;
        newAbove = Integer.MAX_VALUE;
        newMonth = -1;
        shownMonth = -1;
        shownRate = Double.NaN;
        shownWorldUsd = Double.NaN;
    }

    /** The term the funding page's bill card is quoted at, in months (UX16): the card's dropdown moves it; today's BUILD_NOTE_MONTHS until it does. */
    int landBillMonths = GapFunding.defaultTerm(GapFunding.Way.BILL);

    /** The term the funding page's bond card is quoted at, in years (UX16): the card's dropdown moves it; today's BUILD_BOND_YEARS until it does. */
    int landBondYears = GapFunding.defaultTerm(GapFunding.Way.BOND);

    /** Which paper card's term dropdown is unfolded on the funding page (UX16): the bill's or the bond's, null for neither. */
    GapFunding.Way landTermOpen;

    /** A funding page started afresh (UX16): today's two terms and no dropdown unfolded - what a new press opens it at, and a new city. */
    void startFunding() {
        landBillMonths = GapFunding.defaultTerm(GapFunding.Way.BILL);
        landBondYears = GapFunding.defaultTerm(GapFunding.Way.BOND);
        landTermOpen = null;
    }

    /** Another city opened (UserInterface.leaveTheLastCity()): the best-N control's count is an order's, and the funding page starts afresh. */
    void leaveCity() {
        nextCount = 5;
        startFunding();
        leaveZoning();
    }

    /* ----------------------------- THE OFFICE'S TWO TABS (UX21 S7a) -----------------------------
     *
     * "Buy ground", today's office, and "Zoning", moved in from Policy: zoning holds ground and the law keeps forest, both the city's ground, so
     * one office has them. The strip of the two is at the head of the office in both forms; showLandMenu() lands on the tab last open (kept while
     * the game runs, never saved, forgotten with the rest of the office's state). The Zoning tab is ZoningScreen's pages (study UX19 set B,
     * mockup 14) on this screen's host: the one proposal is Policy's, so the tray shows what is staged anywhere, and each tab is its own scope.
     * ------------------------------------------------------------------------------------------ */

    /** The office's two tabs: the ground to buy, and Zoning. */
    static final String[] TABS = {"Buy ground", "Zoning"};

    /** ...and their icons: the land, the plot. */
    static final String[] TAB_ICONS = {Icons.LAND, Icons.ZONING};

    /** Whether the Zoning tab is the one open. */
    boolean zoningTab = false;

    /** The page open on the Zoning tab: a zone's ("zone:Agriculture"), or null for the ground (the forest law is on it here). */
    String zoningPage = null;

    /** The lines unfolded on the Zoning tab: its sector picker. */
    final java.util.Set<String> zoningLines = new java.util.HashSet<>();

    /** Policy's Zoning pages, made for this screen the first time they are drawn. */
    private ZoningScreen zoningScreen;

    /** What Zoning's pages ask of the screen they are drawn on: the page open, a door, a redraw, the unfolded lines. */
    private final ZoningScreen.Host zoningHost = new ZoningScreen.Host() {
        @Override public String page() { return zoningPage == null ? ZoningScreen.THE_GROUND : zoningPage; }
        @Override public void open(String page) { openZoning(page); }
        @Override public void redraw() { showLandMenu(); }
        @Override public java.util.Set<String> openLines() { return zoningLines; }
    };

    /** Zoning's pages as this tab draws them. */
    ZoningScreen zoning() {
        if (zoningScreen == null) zoningScreen = new ZoningScreen(ui.policyScreen, ui, zoningHost);
        return zoningScreen;
    }

    /** A new city or a load: the office opens on the ground to buy, Zoning's pages at its ground with nothing unfolded. */
    private void leaveZoning() {
        zoningTab = false;
        zoningPage = null;
        zoningLines.clear();
    }

    /** The Zoning tab put on a page, nothing drawn: a zone's, or null for the ground (the forest law's page too, which is on it here). */
    void zoningAt(String page) {
        String sector = ZoningScreen.sectorOf(page);
        zoningTab = true;
        zoningPage = sector != null && ui.game.getSectors().byKey(sector) != null ? page : null;
    }

    /** Zoning's page `page` (null: the ground) at its top; a proposal is about the page it was made on, so it goes. Every door into zoning opens here. */
    void openZoning(String page) {
        zoningAt(page);
        ui.policyScreen.dropProposal();
        ui.innerScrollAt.remove("showLandMenu:body");
        showLandMenu();
    }

    /** The ground to buy, at its top. */
    void openBuyGround() {
        zoningTab = false;
        ui.policyScreen.dropProposal();
        ui.innerScrollAt.remove("showLandMenu:body");
        showLandMenu();
    }

    /** The Zoning tab's head in words: "Land office", "Zoning" and, on a zone's page, the zone's name. */
    List<String> zoningPath() {
        List<String> path = new ArrayList<>(List.of("Land office", "Zoning"));
        String sector = ZoningScreen.sectorOf(zoningPage);
        if (sector != null) path.add(zoning().nameOf(sector));
        return path;
    }

    /** The strip of the office's two tabs, the open one lit: at the head of both tabs, in both forms. */
    private javafx.scene.layout.FlowPane officeTabs() {
        return chipStrip(TABS, TAB_ICONS, TABS[zoningTab ? 1 : 0], Palette.SIZE_LABEL, name -> {
            if (TABS[1].equals(name)) openZoning(zoningTab ? null : zoningPage);
            else if (zoningTab) openBuyGround();
        });
    }

    void showLandMenu() {
        // The month's pop is for a page being watched as it turns, as the clock's is: arriving, nothing pops.
        if (!"showLandMenu".equals(ui.currentScreen)) shownMonth = -1;
        // Back from the funding page, or from what it fell short with (0.7.137, B5): the map it was opened from comes back.
        boolean fromFunding = "showLandFunding".equals(ui.currentScreen) || "showLandFellShort".equals(ui.currentScreen);
        noteShelf();
        waitingCard = null;
        chooseSide();
        Next next = next();
        ensureMap();
        // Kept (study UP4, KP2): the office is drawn over last time's nodes on a redraw, each section in a scope of its own.
        ui.keepMenu("showLandMenu", () -> showLandMenu(), pool, () -> drawOffice(next));

        // What was just bought has been drawn; the month's figures are the shown ones now.
        freeBeforeBuying = Double.NaN;
        depositsBeforeBuying = -1;
        shownMonth = ui.game.getMonth();
        shownRate = ui.game.getForeignAccounts().getRate();
        shownWorldUsd = ui.game.getLandManager().getGroundUsdPerSqFt();
        if (map != null) map.back(fromFunding);
    }

    /**
     * The office itself, put in the window through setPage(): what keepMenu runs as a kept draw from the
     * pool, and what KeptBench runs kept and built new for KeptCheck. `next` is what "Buy the best N"
     * buys (next(), worked out by showLandMenu() before the draw, as it holds nextCount inside what is
     * listed); the side, the place, nextCount and detailsOpen are the screen's fields, read as they stand.
     * Kept (KP2): every section is a scope of its own, so one that comes and goes (the receipt, the
     * landmasses) does not slide the rest onto its neighbours' nodes.
     */
    void drawOffice(Next next) {
        // UX9: the two forms each in a scope of their own, from the same view of the model: the panel's, with the real map beside it
        // (D1: the figures, the pay toggle, the sides and the offers; D2: the best N, the ground, what it is worth), and today's page.
        // UX21 S7a: the Zoning tab is a scope of its own in each form, so neither tab hands the other a node.
        Kept.scope("showLandMenu", () -> {
            if (zoningTab) {
                if (ui.narrowNow()) Kept.scope("panel/zoning", this::drawPanelZoning);
                else Kept.scope("zoning", this::drawWideZoning);
            } else if (ui.narrowNow()) Kept.scope("panel", () -> drawPanelOffice(next));
            else Kept.scope("wide", () -> drawWideOffice(next));
        });
    }

    /** The scope of the Zoning tab's page: a page of its own, so another opens at its top with a scroller of its own. */
    private String zoningKey() { return zoningPage == null ? ZoningScreen.THE_GROUND : zoningPage; }

    /** The Zoning tab, wide: Zoning's page in the frame Policy's has - the head, the two tabs and the four figures fixed over a scroller, the tray under it. */
    private void drawWideZoning() {
        ZoningScreen z = zoning();
        // Redrawn from scratch every pass, so the register of what is on screen is too (PolicyScreen.drawPage()): a lever from the page before is not one to apply.
        ui.policyScreen.policyLevers.clear();
        Kept.scope(zoningKey(), () -> {
            VBox page = Kept.scope("page", () -> {
                VBox p = widePage();
                z.page(p);
                return p;
            });
            VBox frame = Kept.column(Palette.GAP, Kept.scope("head", this::zoningHead));
            frame.getChildren().add(Kept.scope("tabs", this::officeTabs));
            frame.getChildren().add(Kept.scope("vitals", z::vitals));
            // ...the tray last, after the page, since it names the dials the page registered.
            Region tray = Kept.scope("tray", z::tray);
            zoningFrame(frame, page, tray);
        });
    }

    /** The Zoning tab in the panel: the two tabs, the four figures and, on a zone's page, the way back over a body that scrolls; the tray under it. */
    private void drawPanelZoning() {
        ZoningScreen z = zoning();
        ui.policyScreen.policyLevers.clear();
        Kept.scope(zoningKey(), () -> {
            VBox column = PanelPieces.column();
            z.page(column);
            javafx.scene.Node tabs = Kept.scope("tabs", this::officeTabs);
            javafx.scene.layout.GridPane figures = Kept.scope("figures", () -> PanelPieces.figures(z.figures()));
            javafx.scene.Node crumb = zoningPage == null ? null : Kept.scope("crumb", this::zoningCrumb);
            javafx.scene.control.ScrollPane scroller = PanelPieces.body(ui, column);
            Region tray = Kept.scope("tray", z::tray);
            List<javafx.scene.Node> kids = new ArrayList<>(List.of(PanelPieces.head(tabs, figures, crumb), scroller));
            if (tray != null) kids.add(tray);
            ui.setPage(PanelPieces.page(kids.toArray(new javafx.scene.Node[0])));
        });
    }

    /** "Land office › Zoning" (and "› Agriculture" on a zone's page) with the title a way back to the ground to buy, and "‹ Land office" at the right. */
    private HBox zoningHead() {
        List<String> path = zoningPath();
        Label title = doorTitle(path.get(0));
        Kept.give(title.onMouseClickedProperty(), e -> openBuyGround());
        HBox titled = Kept.row(10, title);
        titled.setAlignment(Pos.CENTER_LEFT);
        String sepStyle = Palette.words(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0;";
        Label sep = Kept.label("›");
        sep.setStyle(sepStyle);
        titled.getChildren().add(sep);
        if (path.size() == 2) {
            Label where = Kept.scope("where", () -> {
                Label w = Kept.label(path.get(1));
                w.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
                return w;
            });
            titled.getChildren().add(where);
        } else {
            // Kept (KP2b), as ZoningScreen.head(): the way back is a label of its own with its hand, and the zone's name follows it.
            Label back = Kept.scope("back", () -> {
                Label w = Kept.label(path.get(1));
                w.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0; -fx-cursor: hand;");
                w.setMinWidth(Region.USE_PREF_SIZE);
                return w;
            });
            Kept.give(back.onMouseClickedProperty(), e -> openZoning(null));
            titled.getChildren().add(back);
            titled.getChildren().addAll(Kept.scope("zone", () -> {
                Label sep2 = Kept.label("›");
                sep2.setStyle(sepStyle);
                Label last = Kept.label(path.get(2));
                last.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
                last.setMinWidth(Region.USE_PREF_SIZE);
                return List.<javafx.scene.Node>of(sep2, last);
            }));
        }
        javafx.scene.Node info = infoButton(ZoningScreen.AREA_INFO, false);
        Pieces.hMargin(info, new javafx.geometry.Insets(6, 0, 0, 0));
        titled.getChildren().add(info);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(Palette.GAP_LOOSE, titled, gap, stepChip("‹ Land office", this::openBuyGround, true));
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        head.setStyle("-fx-padding: 0 0 4 0;");
        return head;
    }

    /** The panel's way back on a zone's page: "‹ Zoning" and the zone's name (the frame's own crumb says "Land office"). */
    private HBox zoningCrumb() {
        List<String> path = zoningPath();
        Label name = Kept.label(path.get(path.size() - 1));
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_HEAD));
        HBox row = Kept.row(8, stepChip("‹ " + path.get(1), () -> openZoning(null), true), name);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The keys in a kept scroller's properties for the frame its height is bound to, the tray on show and its height, and in a kept page's for the scroller its width is bound to (zoningFrame()). */
    private static final String BOUND_TO_FRAME = "land.frame", BOUND_TO_SCROLLER = "land.scroller",
            TRAY_NODE = "land.tray", TRAY_HEIGHT = "land.trayHeight";

    /** Stands in the scroller's properties for "no tray" (a properties map takes no null). */
    private static final Object NO_TRAY = new Object();

    /**
     * The fixed frame over a scrolling page and, when one is given, the tray under it: PolicyScreen.frameOver()'s, the page as tall as what is
     * left between them. Kept (KP6): the bindings are made once per scroller, since a kept page is handed back each draw with the scroller and
     * frame it is already bound to; the tray comes and goes, so the scroller's height reads the latest tray's height through a property of its own.
     */
    private void zoningFrame(VBox frame, VBox page, Region tray) {
        frame.setMaxWidth(PAGE_WIDE);
        frame.setFillWidth(true);
        frame.setPadding(Pieces.FRAME_ROOM);
        final javafx.scene.control.ScrollPane scroller = ui.scrolled(page, PolicyScreen.FRAME_CHROME);
        javafx.beans.property.DoubleProperty trayHeight;
        if (scroller.getProperties().get(BOUND_TO_FRAME) != frame) {
            final javafx.beans.property.DoubleProperty height = new javafx.beans.property.SimpleDoubleProperty(-1);
            trayHeight = height;
            scroller.getProperties().put(TRAY_HEIGHT, height);
            scroller.getProperties().remove(TRAY_NODE);
            scroller.prefHeightProperty().unbind();
            scroller.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.max(220, ui.menuScroller.getHeight()
                            - (frame.getHeight() > 0 ? frame.getHeight() + PolicyScreen.STAGE_REST : PolicyScreen.FRAME_CHROME)
                            - (height.get() < 0 ? 0 : (height.get() > 0 ? height.get() : PolicyScreen.TRAY_CHROME) + 10)),
                    ui.menuScroller.heightProperty(), frame.heightProperty(), height));
            scroller.getProperties().put(BOUND_TO_FRAME, frame);
        } else {
            trayHeight = (javafx.beans.property.DoubleProperty) scroller.getProperties().get(TRAY_HEIGHT);
        }
        Object shown = tray == null ? NO_TRAY : tray;
        if (scroller.getProperties().get(TRAY_NODE) != shown) {
            trayHeight.unbind();
            if (tray == null) trayHeight.set(-1);
            else trayHeight.bind(tray.heightProperty());
            scroller.getProperties().put(TRAY_NODE, shown);
        }
        if (page.getProperties().get(BOUND_TO_SCROLLER) != scroller) {
            page.prefWidthProperty().unbind();
            page.prefWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> Math.min(PAGE_WIDE, Math.max(320, scroller.getViewportBounds().getWidth())),
                    scroller.viewportBoundsProperty()));
            page.getProperties().put(BOUND_TO_SCROLLER, scroller);
        }
        if (tray != null) {
            tray.setMaxWidth(PAGE_WIDE);
            ui.setPage(frame, scroller, tray);
        } else {
            ui.setPage(frame, scroller);
        }
    }

    /** The wide office: the head, the hero row with the map in it, the best N, the ground, what it is worth and the details. */
    private void drawWideOffice(Next next) {
        VBox page = widePage();
        page.getChildren().add(Kept.scope("head", () -> head(null)));
        page.getChildren().add(Kept.scope("tabs", this::officeTabs));
        page.getChildren().add(Kept.scope("hero", this::hero));
        String receipt = ui.game.getLastLandReceipt();
        if (receipt != null && !receipt.isEmpty()) page.getChildren().add(Kept.scope("receipt", () -> receiptLine(receipt)));
        page.getChildren().add(Kept.scope("best head", () -> sectionHead(BEST_HEAD, offerInfo(), nextPlots(next))));
        page.getChildren().add(Kept.scope("ground", () -> groundPanel(next)));
        // The city's ground by landmass (ET5), once it owns ground on a second: nothing for a city on one.
        Kept.scope("landmasses", () -> {
            VBox landmasses = landmassesTable();
            if (landmasses != null) {
                page.getChildren().addAll(sectionHead(LandmassView.TABLE_TITLE, hint(LandmassView.TABLE_HINT)), landmasses);
            }
        });
        page.getChildren().add(Kept.scope("worth head", () -> sectionHead("WHAT THE GROUND IS WORTH", hint("to the city, today"))));
        page.getChildren().add(Kept.scope("worth", this::worthCards));
        page.getChildren().add(Kept.scope("details", this::details));
        ui.setPage(page);
    }

    /**
     * NEW, worked out: when the shelf's ids differ from the last draw's, the
     * plots above the last draw's highest id arrived since - the refill after
     * a purchase (LandManager.buyParcel() refills the window at once). They
     * keep the tag until the month turns.
     */
    void noteShelf() {
        int month = ui.game.getMonth();
        if (newMonth != month) newAbove = Integer.MAX_VALUE;
        java.util.Set<Integer> now = new java.util.HashSet<>();
        for (LandParcel p : ui.game.landShelf()) now.add(p.getId());
        if (lastShelf != null && !now.equals(lastShelf)) {
            int highest = Integer.MIN_VALUE;
            for (int id : lastShelf) highest = Math.max(highest, id);
            newAbove = highest;
            newMonth = month;
        }
        lastShelf = now;
    }

    /** Whether this plot came onto the shelf since the player last saw it, this month. */
    boolean isNew(LandParcel p) {
        return newMonth == ui.game.getMonth() && p.getId() > newAbove;
    }

    /* =====================================================================
       THE WORDS. Everything the office says, worked out without a node -
       what a probe on a played city reads - each from the model's own
       getters. The drawing below lays these out.
       ===================================================================== */

    /** The city's sign. */
    String here() { return ui.game.getCurrency().symbol(); }

    /** A ground price, kept a square foot, a square metre in the city's money: "$501" (a square foot's $46.52; since 0.7.68, Money.groundPrice()). */
    String local(double thousandsPerSqFt) { return groundPrice(thousandsPerSqFt); }

    /** ...in the world's: "US$264.15". */
    static String dollars(double thousandsPerSqFt) { return marked(Currency.FOREIGN_SYMBOL, groundPrice(thousandsPerSqFt)); }

    /** A ground price a square metre with its direction: "+$314", "−$33.37". */
    String signedLocal(double thousandsPerSqFt) {
        return (thousandsPerSqFt < 0 ? "−" : "+") + local(Math.abs(thousandsPerSqFt));
    }

    /** The House's plot, in square feet: what "room for N houses" divides by; 0 if the catalogue has none. */
    double houseSqFt() {
        BuildingsTemplate house = ui.game.getBuildingManager().getTemplateByName("House");
        return house == null ? 0 : house.getLandSqFt();
    }

    /** "room for 1,209 houses", or "" when there is no House to count in. */
    String room(double sqFt) {
        double house = houseSqFt();
        if (house <= 0) return "";
        double n = Math.floor(sqFt / house);
        return "room for " + formatter.format(n) + (n == 1 ? " house" : " houses");
    }

    /** Some plots, as the office's notes say them: "The plot", "5 plots". */
    static String plots(int n) { return n == 1 ? "The plot" : n + " plots"; }

    /* ----------------------------- the head ----------------------------- */

    /** The page's (i): who pays for the ground, and who does not. */
    static final String WHO_PAYS = "Investors build only on ground the city owns, and pay the city for each "
            + "plot they use. The city's own buildings stand on it free.";

    /** The pay toggle's two chips: "Convert D$" and "From the vault". */
    String[] payNames() {
        return new String[] { "Convert " + here(), "From the vault" };
    }

    /** The toggle's tooltips: its 0.7.6 names, which the chips shortened. */
    static final String[] PAY_TIPS = { "Pay by converting cash", "Pay from the vault" };

    /**
     * The line under the toggle, and the whole sentence behind its (i) - the
     * "how" sentence (0.7.6; its vault half 0.7.13's), word for word:
     * converting, "D$0.7072 per US$ · vault US$6.8M untouched"; from the
     * vault, "vault holds US$6.8M (D$4.8M)".
     */
    String[] payCaption() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        if (ui.game.isLandPaidFromVault()) {
            return new String[] {
                    "vault holds " + usd(fx.getReservesUsd()) + " (" + money(fx.getReserves()) + ")",
                    String.format("Land is priced in US dollars. Paying from the vault spends its "
                            + "dollars and moves no cash; it holds %s (%s at today's rate), and a plot "
                            + "dearer than that opens the funding page: dollars borrowed abroad into the vault, or what the "
                            + "vault holds with the rest converted from cash.",
                            usdFull(fx.getReservesUsd()), moneyFull(fx.getReserves())) };
        }
        return new String[] {
                Money.write(fxRate(fx.getRate())) + " per US$ · vault " + usd(fx.getReservesUsd()) + " untouched",
                String.format("Land is priced in US dollars. Converting buys exactly the dollars "
                        + "a plot costs out of cash, at %s to the dollar today, and leaves the "
                        + "vault's %s where it is.",
                        Money.write(fxRate(fx.getRate())), usdFull(fx.getReservesUsd())) };
    }

    /* ----------------------------- the ground ----------------------------- */

    /** One cell of THE GROUND's strip: its label, its figure, its line, and the figure's colour. */
    record Cell(String label, String value, String note, String tone) { }

    /**
     * The four cells. GROUND FREE is coloured by NEEDS YOU's GROUND row
     * (CityNeeds.ground(): green, a block free or less amber, none red), as
     * Build's LAND FREE and the left panel are - not by the share used, which
     * is in its line, in no colour. WAITING ON GROUND is the ground's verdict, amber
     * at least, while any sector is (waitingTone()); INVESTORS PAY is green or red by the margin's sign.
     */
    Cell[] strip() {
        Game g = ui.game;
        LandManager land = g.getLandManager();
        double free = land.getAvailableSqFt();
        CityNeeds.Need ground = CityNeeds.ground(g, SummaryScreen.WORDS);
        java.util.Set<String> blocked = g.getLandBlockedSectors();
        int waiting = blocked.size();
        double margin = land.getMarginPerSqFt();
        return new Cell[] {
                new Cell("GROUND FREE", LandManager.areaWords(free),
                        String.format("%.1f%%", land.getUtilisation() * 100)
                                + " of " + LandManager.areaWords(land.getLinkedOwnedSqFt()) + " built on",
                        BuildScreen.verdict(ground.verdictLevel())),
                new Cell("WAITING ON GROUND", waiting + (waiting == 1 ? " sector" : " sectors"),
                        waiting == 0 ? "every sector has room" : String.join(", ", waitingNames()),
                        waiting > 0 ? waitingTone() : Palette.TEXT_HEAD),
                new Cell("THE WORLD ASKS", dollars(land.getGroundUsdPerSqFt()) + "/m²",
                        local(land.getAcquisitionCostPerSqFt()) + " today · crowding " + times(land.getCrowdingPremium()),
                        Palette.TEXT_HEAD),
                new Cell("INVESTORS PAY", local(land.getPricePerSqFt()) + "/m²",
                        signedLocal(margin) + " a m² " + (margin < 0 ? "under" : "over") + " the world",
                        margin < 0 ? Palette.BAD : Palette.GOOD) };
    }

    /** The offers "the best N" buys, in the shelf's order. */
    List<LandParcel> nextShelf(Next next) {
        List<LandParcel> out = new ArrayList<>();
        LandMarket market = ui.game.getLandManager().getMarket();
        for (int id : next.ids()) {
            LandParcel p = market.find(id);
            if (p != null) out.add(p);
        }
        return out;
    }

    /**
     * The big figures beside the strip: the ground free and what it holds,
     * then what the best N would leave free - "0.0301 km² free", "room for 40
     * houses", "→ 3.49 km² free after the best 5", "room for 4,704 houses"
     * (square feet until 0.7.64; under a hundredth of a km² in m² since
     * 0.7.68, LandManager.areaWords()).
     * The last two are empty with nothing on the shelf.
     */
    String[] groundFigures(Next next) {
        double free = ui.game.getLandManager().getAvailableSqFt();
        double after = free;
        for (LandParcel p : nextShelf(next)) after += LandmassView.roomSqFt(p);
        boolean any = !next.ids().isEmpty();
        return new String[] {
                LandManager.areaWords(free) + " free",
                room(free),
                any ? "→ " + LandManager.areaWords(after) + " free after the best " + (next.n() == 1 ? "offer" : String.valueOf(next.n())) : "",
                any ? room(after) : "" };
    }

    /**
     * What the city's relief asks of its ground (ET2), one line for each kind it owns, empty for a city whose ground
     * is all flat: the steep ground only a works may stand on and how much of it works stand on, then the foothill
     * buildings stand on and how much of that has been prepared. Every figure is LandManager's own.
     */
    List<String> reliefLines() {
        LandManager land = ui.game.getLandManager();
        List<String> lines = new ArrayList<>();
        if (land.getSlopeSqFt() > 0) {
            lines.add("Steep ground only mines, quarries and wells may use: " + LandManager.areaWords(land.getSlopeSqFt())
                    + " (" + LandManager.areaWords(land.getWorksOnSlopeSqFt()) + " of it worked)");
        }
        if (land.getFoothillSqFt() > 0) {
            lines.add("Foothill built on: " + LandManager.areaWords(land.getBuildingsOnFoothillSqFt())
                    + ", prepared: " + LandManager.areaWords(land.getPreparedSqFt()));
        }
        return lines;
    }

    /**
     * What the office charges for each class of ground (ET3, spec-earth2-terrain 5.3), one line for each class the city
     * owns or the shelf offers, empty while neither has any foothill or steep ground: LandClassView's words, from
     * LandManager's and LandMarket's own prices.
     */
    List<String> officeLines() {
        return LandClassView.officeLines(ui.game);
    }

    /** The bar's scale: the ground free and the best N together. */
    double groundScale(Next next) {
        double scale = ui.game.getLandManager().getAvailableSqFt();
        // ...with the ground no port links beside it (ET5), and each offer for the room it adds, not the whole of its size.
        double islands = ui.game.getLandManager().getUnlinkedFreeSqFt();
        if (islands > 0) scale += islands;
        for (LandParcel p : nextShelf(next)) scale += LandmassView.roomSqFt(p);
        return scale;
    }

    /**
     * The bar's segments: the ground free, solid pink; then the best N, each
     * a ghost in the light pink, numbered in the shelf's order, with a sand
     * stripe where it holds ore, its side and place, size and price on hover,
     * and a click that picks it - its side's rows, it lit on the map.
     */
    List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go) {
        return groundSegments(next, go, true);
    }

    /** ...numbered only when `numbered`: a bar whose best-offer segments are too narrow for their numbers (bestNumbered()) carries none. */
    List<Segment> groundSegments(Next next, java.util.function.IntFunction<Runnable> go, boolean numbered) {
        double free = ui.game.getLandManager().getAvailableSqFt();
        String roomFree = room(free);
        List<Segment> parts = new ArrayList<>();
        parts.add(new Segment(free, Palette.BUILDING, false, null, null,
                "free now · " + LandManager.areaWords(free) + (roomFree.isEmpty() ? "" : " · " + roomFree), null));
        // The ground the city owns that no port links (ET5): free, and no room, so a striped stretch of its own after the room.
        double islands = ui.game.getLandManager().getUnlinkedFreeSqFt();
        if (islands > 0) {
            parts.add(new Segment(islands, Palette.WARN, true, Palette.WARN, null, LandmassView.segmentWords(ui.game.getLandManager()), null));
        }
        List<LandParcel> plots = nextShelf(next);
        for (int i = 0; i < plots.size(); i++) {
            LandParcel p = plots.get(i);
            String island = LandmassView.offerLine(p, ui.game.getLandManager().getLandmasses());
            parts.add(new Segment(LandmassView.roomSqFt(p), Palette.BUILDING_LIGHT, true, p.hasIron() ? Palette.ORE : null,
                    numbered ? String.valueOf(i + 1) : null,
                    "offer " + (i + 1) + " · " + p.where() + " · " + LandManager.areaWords(p.getSizeSqFt()) + " dry · " + priceInToggle(p)
                            + (p.hasIron() ? " · ore under it" : "") + (island.isEmpty() ? "" : "\n" + island) + "\nClick to pick it on the map.",
                    go == null ? null : go.apply(i)));
        }
        return parts;
    }

    /** The bar's one tick: NEEDS YOU's line, the free ground under which the GROUND row is listed. */
    List<Tick> groundTicks() {
        CityNeeds.Need ground = CityNeeds.ground(ui.game, SummaryScreen.WORDS);
        return List.of(new Tick(ground.yellow(), Palette.TEXT_MUTED, 2, "NEEDS YOU's line",
                "NEEDS YOU lists the ground at " + LandManager.areaWords(ground.yellow()) + " free or less, and in red at none."));
    }

    /** What this many plots are asked for in US$ (Money.paid()): one's is a price, several's a total. */
    private static String usdPaid(double thousands, int n) { return n == 1 ? usdPrice(thousands) : usd(thousands); }

    /** A plot's price in the money the toggle pays in: "D$149.7M" converting, "US$211.7M" from the vault. */
    String priceInToggle(LandParcel p) {
        return ui.game.isLandPaidFromVault() ? usdPrice(p.getPriceUsd())
                : unitPrice(p.localPrice(ui.game.getForeignAccounts().getRate()));
    }

    /* ----------------------------- buy the best N ----------------------------- */

    /**
     * What "Buy the best N" buys and says: how many, out of how many listed,
     * their ids, the total in the toggle's money (neutral, red only when no
     * way pays without debt - canAffordLandParcels()), the other money small,
     * the button's words (a Pieces.Press since 0.7.34) and whether it opens
     * the funding page. The best N are the shelf's first N
     * (Game.nextLandParcels()): the cheapest dry ground a square foot, from
     * every side ("Buy the next N" until 0.7.60).
     */
    record Next(int n, int listed, List<Integer> ids, String total, String totalTone, String other,
                Pieces.Press button, String buttonTip, boolean funding) { }

    Next next() {
        Game g = ui.game;
        int listed = g.landShelf().size();
        nextCount = Math.max(1, Math.min(nextCount, Math.max(1, listed)));
        List<Integer> ids = g.nextLandParcels(nextCount);
        boolean vault = g.isLandPaidFromVault();
        double usdTotal = g.landPriceUsd(ids);
        double localTotal = g.landPriceLocal(ids);
        boolean funding = g.landNeedsFunding(ids);
        String n = nextCount == 1 ? "offer" : String.valueOf(nextCount);
        return new Next(nextCount, listed, ids,
                vault ? usd(usdTotal) : money(localTotal),
                g.canAffordLandParcels(ids) ? Palette.TEXT_HEAD : Palette.BAD,
                vault ? money(localTotal) + " at today's rate" : usd(usdTotal) + " listed",
                // The total stands just left of the button, so the button says the count, not the price again.
                !funding ? new Pieces.Press(Pieces.Look.GO, "Buy the best " + n, null)
                        : vault ? new Pieces.Press(Pieces.Look.CREDIT, "Buy the best " + n, "the vault is short: ways to pay")
                        : new Pieces.Press(Pieces.Look.CREDIT, "Buy the best " + n + " on credit", null),
                !funding ? (nextCount == 1 ? "Buys the best offer, as its own row's Buy would."
                                : "Buys the best " + nextCount + " offers, each as its own row's Buy would.")
                        : vault ? "The vault is short of them: opens the funding page - dollars borrowed abroad,"
                                + " or the vault's dollars with the rest converted from cash."
                        : "The cash is short of them: opens the funding page - a loan sized to the gap.",
                funding);
    }

    /** The section's head over THE GROUND: the best N, from every side. */
    static final String BEST_HEAD = "THE BEST OFFERS · cheapest dry ground first, from every side";

    /**
     * The section's (i): the twenty-four offers, six a side, place by place;
     * how the office ranks them (BEST VALUE, the best N); and the blocks
     * every offer is made of, as LandMarket lists them (0.7.67: whole blocks
     * of the city's level against its edge, spec-grid 2.2).
     */
    String offerInfo() {
        LandMarket market = ui.game.getLandManager().getMarket();
        return String.format("The office lists up to %d offers on each side of the city, %d in all: each a rectangle "
                        + "of whole blocks against the city's edge in one of a side's %d places. They are numbered 1 to %d "
                        + "across the city, north's first, then east's, south's and west's, each side's from the left as "
                        + "you face out, so the map and the list name an offer by one number; a place with no room waits.Pick a side by its chip or on the map to see "
                        + "its offers; the map hatches them all, and a row lights its own. "
                        + "BEST VALUE is the cheapest dry ground a km², any ore and water in an offer paid for "
                        + "inside its price; \"Buy the best N\" buys the N cheapest so, from every side. Blocks are %s "
                        + "a side now, the largest of which six fit across the city. "
                        + "An offer keeps the ground and the US$ price it was listed at; buying one lists the next in its "
                        + "place, the nearest free ground there.",
                LandMarket.OFFERS_A_SIDE, LandMarket.OFFERS, LandMarket.OFFERS_A_SIDE, LandMarket.OFFERS,
                blockSide(Math.max(LandGrid.MIN_LEVEL, market.getLevel())));
    }

    /** A block's side in words (0.7.69): metres under a kilometre - "120 m", "960 m" - and kilometres from it - "1.92 km", "245.76 km" - exact, as a block is 2^level plots of World.PLOT_M. */
    static String blockSide(int level) {
        double m = (1L << level) * World.PLOT_M;
        return m < 1000 ? String.format("%,.0f m", m)
                : BigDecimal.valueOf(m).divide(BigDecimal.valueOf(1000)).stripTrailingZeros().toPlainString() + " km";
    }

    /* ----------------------------- THE CITY AND ITS SIDES (0.7.61) -----------------------------
     *
     * Jerus's plan for the office: "click a side to see its 10 offers (km2,
     * water share, deposits with amounts, price)", the map always in view,
     * the city's total size in km2 shown. THE CITY's two lines, the four
     * sides as chips - each with its cheapest dry ground a km2, BEST VALUE on
     * the side holding the office's best, and since 0.7.69 its count when it
     * lists fewer than six ("North · 4") - and the chosen side's six places
     * as rows, 1 to 6 from the left facing out (spec-grid 2.5), a place
     * waiting for room one muted line.
     * ------------------------------------------------------------------------------------------ */

    /** A size in km2 as THE CITY writes it: a decimal from 1 km2 up, grouped - "107.8", "1,760,034.2" - three figures under it, "0.312". */
    static String km2Figure(double km2) {
        if (!(km2 > 0)) return "0";
        if (km2 >= 1) return String.format("%,.1f", km2);
        return new BigDecimal(km2).round(new MathContext(3)).stripTrailingZeros().toPlainString();
    }

    /** THE CITY's size, the land's five areas but forest: "107.8 km² · 89.6 dry · 0 fresh · 18.2 sea" (spec-land 2.8) - and since 0.7.109 (Z2), with a zone standing, the zones' sizes: "· 3.2 zoned" (ZoningView's ZONED). */
    String cityLine() {
        return cityKm2() + " · " + cityParts();
    }

    /** The city's size as the panel's first figure writes it: "107.8 km²". */
    String cityKm2() {
        return km2Figure(ui.game.getCityLand().totalKm2(CityLand.TOTAL)) + " km²";
    }

    /** ...and the rest of cityLine(), what the size is made of, the note under that figure: "89.6 dry · 0 fresh · 18.2 sea", and "· 3.2 zoned" with a zone standing. */
    String cityParts() {
        CityLand land = ui.game.getCityLand();
        String line = km2Figure(land.totalKm2(CityLand.DRY)) + " dry · " + km2Figure(land.totalKm2(CityLand.FRESH)) + " fresh · "
                + km2Figure(land.totalKm2(CityLand.SEA)) + " sea";
        if (!ui.game.getZoning().hasZones()) return line;
        return line + " · " + km2Figure(LandManager.km2(ZoningView.figures(ui.game).zonedSqFt())) + " zoned";
    }

    /** The world's line: "of the world's 1.12 Pt of iron, the city owns 0.0000452%" - its share of the world's tonnes, to three figures. */
    String worldLine() {
        LandManager land = ui.game.getLandManager();
        double world = land.getWorldTotal(Resource.IRON), owned = land.getOwnedAmount(Resource.IRON);
        String share = owned > 0 && world > 0
                ? new BigDecimal(100 * owned / world).round(new MathContext(3)).stripTrailingZeros().toPlainString() + "%"
                : "none of it";
        return "of the world's " + LandMap.tonnes(world) + " of iron, the city owns " + share;
    }

    /** Thousands of US dollars in the money the toggle pays in: as listed from the vault, at today's rate converting. */
    String inToggle(double usdThousands) { return inToggle(usdThousands, Money::usd, Money::money); }

    /** ...a price of one: of a plot, of a km². */
    String priceInToggle(double usdThousands) { return inToggle(usdThousands, Money::usdPrice, Money::unitPrice); }

    private String inToggle(double usdThousands, java.util.function.DoubleFunction<String> abroad, java.util.function.DoubleFunction<String> here) {
        return ui.game.isLandPaidFromVault() ? abroad.apply(usdThousands)
                : here.apply(usdThousands * ui.game.getForeignAccounts().getRate());
    }

    /** What a row says for the price a dry km² of an offer with no dry ground in it (UX9: in words, never a dash). */
    static final String NO_DRY = "no dry ground";

    /** An offer's price a dry km2, in the toggle's money: "D$5.6M"; NO_DRY with no dry ground. */
    String perDryKm2(LandParcel p) {
        return p.getDryKm2() > 0 ? priceInToggle(p.getPriceUsd() / p.getDryKm2()) : NO_DRY;
    }

    /** The cheapest dry ground of these offers, by the price of a dry km², or null when none has any dry ground. */
    static LandParcel cheapestDry(List<LandParcel> offers) {
        LandParcel cheapest = null;
        for (LandParcel p : offers) {
            if (p.getDryKm2() > 0 && (cheapest == null || p.getPriceUsd() / p.getDryKm2() < cheapest.getPriceUsd() / cheapest.getDryKm2())) cheapest = p;
        }
        return cheapest;
    }

    /** The cheapest dry ground on the market, every side, or null when none has any. */
    LandParcel cheapestDry() {
        LandMarket market = ui.game.getLandManager().getMarket();
        List<LandParcel> all = new ArrayList<>();
        for (int s = 0; s < CityLand.SIDES; s++) all.addAll(market.offersOn(s));
        return cheapestDry(all);
    }

    /** The office's best offer, the shelf's first (BEST VALUE), or null with nothing listed. */
    LandParcel officeBest() {
        List<LandParcel> shelf = ui.game.landShelf();
        return shelf.isEmpty() ? null : shelf.get(0);
    }

    /** The side shown before the player picks one: the office's best's, or the north. */
    void chooseSide() {
        if (side >= 0 && side < CityLand.SIDES) return;
        LandParcel best = officeBest();
        side = best == null ? 0 : best.getSide();
        place = -1;
    }

    /**
     * One side's chip: the side, its name and the chip's words - the name,
     * and since 0.7.69 " · N" when it lists fewer than six (spec-grid 2.5,
     * "North · 4") - how many it lists, its cheapest dry ground a km2 in the
     * toggle's money, whether it holds the office's best, and its tooltip.
     */
    record SideChip(int side, String name, String label, int listed, String best, boolean bestValue, String tip) { }

    List<SideChip> sideChips() {
        LandMarket market = ui.game.getLandManager().getMarket();
        LandParcel office = officeBest();
        List<SideChip> out = new ArrayList<>();
        for (int s = 0; s < CityLand.SIDES; s++) {
            List<LandParcel> on = market.offersOn(s);
            LandParcel cheapest = cheapestDry(on);
            String name = CityLand.sideName(s), best = cheapest == null ? NO_DRY : perDryKm2(cheapest) + " a km²";
            boolean bestValue = office != null && office.getSide() == s;
            int listed = on.size();
            String label = listed < LandMarket.OFFERS_A_SIDE ? name + " · " + listed : name;
            String tip = String.format("%s lists %d of its %d places%s. Its cheapest dry ground: %s%s", name, listed,
                    LandMarket.OFFERS_A_SIDE, listed < LandMarket.OFFERS_A_SIDE ? "; the rest wait for room on its edge" : "",
                    best, bestValue ? ", and the office's BEST VALUE." : ".");
            out.add(new SideChip(s, name, label, listed, best, bestValue, tip));
        }
        return out;
    }

    /** A deposit on a row: its resource's colour, its sites and amount - "3 · 38.4 Mt" - and the tooltip's line. */
    record DepositWords(String colour, String words, String tip) { }

    /**
     * One place as its row: its offer, its number (LandParcel.number(): 1 to 24 across the city, LM1), its size in km2
     * and the size's tooltip - its blocks and its ground (0.7.69, spec-grid
     * 2.5) - its dry, fresh and sea shares for the bar, its deposits (the
     * first ROW_DEPOSITS, and "+N" for the rest), its price in the toggle's
     * money and colour (red only when no way pays without debt), its price a
     * dry km2, its tag (BEST VALUE, NEW, MOST ORE or MOSTLY SEA, the first
     * that holds), Buy or Fund, and the row's tooltip. A place waiting for
     * room has no offer, and its row only its place and EMPTY_PLACE.
     */
    record Row(LandParcel parcel, String place, String km2, String sizeTip, double dry, double fresh, double sea,
               List<DepositWords> deposits, String more, String price, String priceTone, String perKm2, TagWords tag,
               String button, String buttonTip, boolean funding, String tip, String gap) { }

    /** The tag of an offer that is mostly sea and has nothing better to be tagged for: the panel's one line for them (UX9). */
    static final String MOSTLY_SEA = "MOSTLY SEA";

    /** A place waiting for room, as its row says it (spec-grid 2.5): one muted line where its offer would stand. */
    static final String EMPTY_PLACE = "no room on this edge yet: it lists when the city grows here";

    /** Deposits a row shows by name before "+N": 2... */
    static final int ROW_DEPOSITS = 2;

    /** ...while their words run to no more than this many characters together, else one: 17 - "8 · 136 Mt" and "1 · 179 kt" and "+1" measured 152.8 px in the column's 158 at 9 px Plex Mono with 20, and the row's type is 10 px now (UX9). */
    static final int ROW_DEPOSIT_CHARS = 17;

    /**
     * A side's six places, 1 to 6: its offers, and a place waiting for room as its one muted line. Their sites by type come
     * from the map's worker (MapView.rowTypes(), MWT2): until they do, each typed deposit's tooltip says READING_TYPES, and the
     * answer draws the office again. No row reads the Earth's file here.
     */
    List<Row> sideRows(int side) {
        LandMarket market = ui.game.getLandManager().getMarket();
        LandParcel office = officeBest(), richest = market.richest(Resource.IRON);
        List<LandParcel> offers = new ArrayList<>();
        for (int at = 0; at < LandMarket.OFFERS_A_SIDE; at++) {
            LandParcel p = market.offerIn(side, at);
            if (p != null) offers.add(p);
        }
        List<java.util.Map<Resource, long[]>> types = offers.isEmpty() ? List.of() : mapView().rowTypes(offers);
        List<Row> out = new ArrayList<>();
        for (int at = 0, i = 0; at < LandMarket.OFFERS_A_SIDE; at++) {
            LandParcel p = market.offerIn(side, at);
            out.add(p != null ? row(p, office, richest, types == null ? null : types.get(i++)) : emptyRow(side, at));
        }
        return out;
    }

    /** A place waiting for room: its number, EMPTY_PLACE, and a tooltip naming it. */
    Row emptyRow(int side, int at) {
        String where = CityLand.sideName(side) + " " + LandParcel.number(side, at);
        return new Row(null, String.valueOf(LandParcel.number(side, at)), "","", 0, 0, 0, List.of(), "", "", Palette.TEXT_MUTED, "", null, "", "",
                false, where + " waits: the free ground along this edge is all in the side's other offers. It lists after "
                        + "the next purchase or month that leaves room for one here.", "");
    }

    /**
     * An offer's size, its blocks and its ground (0.7.69, spec-grid 2.5):
     * "1 × 2 blocks of 120 m · 0.0288 km² · 0.0273 dry, 0.0015 fresh" - its
     * blocks across and out, each part in its whole's unit
     * (LandManager.partFigure()), fresh and sea when it has them.
     */
    static String sizeWords(LandParcel p) {
        double whole = LandManager.sqFt(p.getKm2());
        long across = p.blocksAcross(), deep = p.blocksDeep();
        StringBuilder w = new StringBuilder(across + " × " + deep + (across * deep == 1 ? " block of " : " blocks of ")
                + blockSide(p.getLevel()) + " · " + LandMap.area(p.getKm2()) + " · "
                + LandManager.partFigure(LandManager.sqFt(p.getDryKm2()), whole) + " dry");
        if (p.getKm2(CityLand.FRESH) > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(p.getKm2(CityLand.FRESH)), whole)).append(" fresh");
        if (p.getKm2(CityLand.SEA) > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(p.getKm2(CityLand.SEA)), whole)).append(" sea");
        return w.toString();
    }

    /** Each resource in fields that ground holds - its colour, its sites and amount, the tooltip's line - in Resource's order: a row's (one offer's), and since 0.7.137 the map's card's (several summed, LandMap.card()). */
    static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Resource> amounts) {
        return depositWords(sites, amounts, null);
    }

    /**
     * ...with a typed resource's sites by type on its tooltip's line (0.7.142,
     * batch I13; spec-materials 5's I13 row, "the land office's hover - field
     * types"): "Iron ore: 3 sites, 38.4 Mt - 2 hematite, 1 magnetite", off
     * CityLand.fieldsOnByType() - `byType` a resource's sites of each type in
     * Resource.typesOf()'s order, or null for none.
     */
    static List<DepositWords> depositWords(java.util.function.ToIntFunction<Resource> sites, java.util.function.ToDoubleFunction<Resource> amounts,
                                           java.util.function.Function<Resource, long[]> byType) {
        List<DepositWords> deposits = new ArrayList<>();
        for (Resource r : Resource.values()) {
            int n = sites.applyAsInt(r);
            if (!r.inFields() || n <= 0) continue;
            String amount = LandMap.amountWords(r, amounts.applyAsDouble(r));
            String types = byType == null || !r.hasTypes() ? "" : typeWords(r, byType.apply(r));
            deposits.add(new DepositWords(MapView.css(0xff000000 | r.colour()), formatter.format(n) + " · " + amount,
                    r.label() + ": " + n + (n == 1 ? " site, " : " sites, ") + amount + (types.isEmpty() ? "" : " - " + types)));
        }
        return deposits;
    }

    /** A row's sites by type while the map's worker reads them (MWT2): the one array typeWords() answers READING_TYPES for. */
    static final long[] READING = new long[0];

    /** What a typed deposit's tooltip says in place of its types until they are read: no count it has not read. */
    static final String READING_TYPES = "types: reading the ground…";

    /** A typed resource's sites by type, each with any: "2 hematite, 1 magnetite", "4 limestone"; "" with none. */
    static String typeWords(Resource r, long[] byType) {
        if (byType == READING) return READING_TYPES;
        List<String> out = new ArrayList<>();
        List<Deposit.FieldType> types = r.typesOf();
        for (int i = 0; byType != null && i < byType.length && i < types.size(); i++) {
            if (byType[i] > 0) out.add(formatter.format(byType[i]) + " " + types.get(i).name().toLowerCase(java.util.Locale.ROOT).replace('_', ' '));
        }
        return String.join(", ", out);
    }

    /**
     * One offer's row. Its sites by type are the map's worker's complete answer (MWT2), the office's (sideRows()) or the
     * map card's (mapCard()), or null while that answer is read: then the tooltip says READING_TYPES. The row has no
     * reading of its own, so no redraw can fall back to the Earth's file on the screen's thread.
     */
    private Row row(LandParcel p, LandParcel office, LandParcel richest, java.util.Map<Resource, long[]> fieldTypes) {
        Game g = ui.game;
        boolean vault = g.isLandPaidFromVault();
        double rate = g.getForeignAccounts().getRate();
        double km2 = p.getKm2();
        List<DepositWords> deposits = depositWords(p::getSites, p::getAmount,
                r -> fieldTypes == null ? READING : fieldTypes.get(r));
        int shown = Math.min(deposits.size(), ROW_DEPOSITS);
        if (shown == 2 && deposits.get(0).words().length() + deposits.get(1).words().length() > ROW_DEPOSIT_CHARS) shown = 1;
        String more = deposits.size() > shown ? "+" + (deposits.size() - shown) : "";
        // ISLAND comes first (ET5): an offer that is mostly ground no port links would otherwise be BEST VALUE and hide that it buys no room.
        TagWords tag = LandmassView.islandTagged(p) ? new TagWords(LandmassView.ISLAND_TAG, Palette.WARN)
                : office != null && office.getId() == p.getId() ? new TagWords("BEST VALUE", Palette.GOOD)
                : isNew(p) ? new TagWords("NEW", Palette.BUILDING)
                : richest != null && richest.getId() == p.getId() ? new TagWords("MOST ORE", Palette.ORE)
                : p.isMostlySea() ? new TagWords(MOSTLY_SEA, Palette.TEXT_MUTED) : null;
        boolean funding = g.landNeedsFunding(List.of(p.getId()));
        // ...and, short, by how much in the money the toggle pays in - the funding page's own figure: the reason the row's button says Fund (UX9).
        String gap = funding ? "short " + funding(List.of(p.getId())).gapMoney() : "";
        String listedUsd = usdPrice(p.getPriceUsd());
        String todayHere = unitPrice(p.localPrice(rate));
        // ...and, for an offer with foothill or steep ground, its ground by class on a line of its own (ET3; empty for an all-flat offer).
        String ground = LandClassView.offerLine(p, g.getLandManager().getMarket());
        // ...and, for an offer with dry ground on a landmass no port links, the line saying so (ET5), under it: the row's tooltip and the map card's size words carry it.
        String island = LandmassView.offerLine(p, g.getLandManager().getLandmasses());
        if (!island.isEmpty()) ground = ground.isEmpty() ? island : ground + "\n" + island;
        // ...and, for an offer not wholly the host's own, who sells it (WN5): "Sold by United States 62% · Canada 38%", under the island's line; empty on a generated world.
        String soldBy = LandSellersView.offerLine(p, g.getLandSellers());
        if (!soldBy.isEmpty()) ground = ground.isEmpty() ? soldBy : ground + "\n" + soldBy;
        String size = sizeWords(p) + (ground.isEmpty() ? "" : "\n" + ground);
        StringBuilder tip = new StringBuilder(String.format("%s: %s%nListed in month %,d at %s: %s at today's rate.",
                p.where(), size, p.getListedMonth(), listedUsd, todayHere));
        for (DepositWords d : deposits) tip.append("\n").append(d.tip()).append(WHOLE_FIELDS);
        return new Row(p, LandMap.placeLabel(p), LandMap.area(km2), size,
                km2 > 0 ? p.getKm2(CityLand.DRY) / km2 : 0, km2 > 0 ? p.getKm2(CityLand.FRESH) / km2 : 0,
                km2 > 0 ? p.getKm2(CityLand.SEA) / km2 : 0,
                deposits.subList(0, shown), more,
                vault ? listedUsd : todayHere, g.canAffordParcel(p) ? Palette.TEXT_HEAD : Palette.BAD, perDryKm2(p), tag,
                funding ? FUND_IT : "Buy",
                !funding ? "Buy " + p.where()
                        : vault ? "Buy — the vault is short\nOpens the funding page: dollars borrowed abroad, or the "
                                + "vault's dollars with the rest converted from cash."
                        : "Buy — borrow for it\nOpens the funding page: a loan sized to the gap.",
                funding, tip.toString(), gap);
    }

    /** The row's action when the money is short: the Buy pill outlined, the funding page behind it (UX9: one pill form for both). */
    static final String FUND_IT = "Fund it ›";

    /**
     * What a row's tooltip says after each resource's sites and tonnes
     * (0.7.64, batch L): an offer holds every field centred on its ground
     * whole, all its sites and tonnes, wherever its sites lie (CityLand) -
     * Jerus: "whole iron fields as one offer". Until 0.7.64 the line ended
     * "in the ground, paid for in its price", a share of each field.
     */
    static final String WHOLE_FIELDS = " in the ground: every field of it centred in this offer, whole, paid for in its price.";

    /** A tag's words and colour. */
    record TagWords(String text, String colour) { }

    /* ----------------------------- what the ground is worth ----------------------------- */

    /** One of a card's bars: its name, its figure, its colour and its share of the card's scale. */
    record BarWords(String name, String figure, String colour, double share) { }

    /**
     * The Margin card: the world's price today and what investors pay, on one
     * scale; the margin; what investors paid for ground last month
     * (NationalAccounts.getLandSales() - LandManager's own month's flow is
     * cleared at the month's strike and reads 0 on a screen); and its (i): the
     * three statement lines with their notes, as they stood, and one line on
     * why investors pay what they pay, from the model's own reads.
     */
    record Margin(BarWords world, BarWords investors, String chip, String chipTone, String lastMonth, String info,
                  String parts) { }

    /**
     * THE WORLD'S PRICE, IN ITS PARTS (0.7.55): the founding's dollars, what
     * US prices have done since, and the premium for the city's crowding -
     * "US$7.53 × 1.14 US prices × 104 crowding: 5,684 people a km² of the
     * city's land", the founding's dollars a square metre since 0.7.68 - each the model's, as the ground was last priced
     * (LandManager.getUsPriceLevel(), getCrowdingPremium(), getCrowding()).
     * A save from before 0.7.55 knows its premium and not its crowding until
     * its first month here, and says only the premium.
     */
    String partsWords() {
        LandManager land = ui.game.getLandManager();
        double crowding = land.getCrowding();
        return dollars(LandMarket.openingUsdPerSqFt()) + " × " + String.format("%.2f", land.getUsPriceLevel())
                + " US prices × " + times(land.getCrowdingPremium()).substring(1) + " crowding"
                + (crowding > 0 ? String.format(": %,.0f people a km\u00b2 of the city's land", crowding) : "");
    }

    /** A multiple as the land office writes it: "×1.65", "×36.0", "×104", "×30.7k". */
    static String times(double multiple) {
        return Formats.factor(multiple);
    }

    Margin margin() {
        Game g = ui.game;
        LandManager land = g.getLandManager();
        double world = land.getAcquisitionCostPerSqFt();
        double inside = land.getPricePerSqFt();
        double margin = land.getMarginPerSqFt();
        double scale = Math.max(world, inside);
        double sold = g.getEconomyManager().getNationalAccounts().getLandSales();
        double multiple = land.getMarket().scarcityMultiplier(land.getOwnedSqFt(), land.getAllocatedSqFt());
        String info = "Outside, you buy at " + dollars(land.getGroundUsdPerSqFt()) + "/m² (" + local(world)
                + " today): " + partsWords() + ". The more people on each km² the city owns, the dearer the"
                + " next plot - buying ground spreads them out and makes it cheaper; a bigger city as crowded pays"
                + " the same. It follows US prices, not the city's own. Asked in US"
                + " dollars, so a weaker currency makes it dearer here and a stronger one cheaper.\n\n"
                + "Inside, they buy at " + local(inside) + "/m². Supply against demand — the more land"
                + " standing free, the cheaper. Local money, and the exchange rate does not reach it.\n\n"
                + "Margin " + signedLocal(margin) + "/m². " + (margin < 0
                        ? "You are selling ground for less than it would cost you today - more of it"
                                + " stands free than anyone wants to build on, or the currency has made"
                                + " the world's price dear."
                        : "Land is tight enough that the city profits on every sale.") + "\n\n"
                + String.format("Investors pay ×%.2f the ground's price at the founding rate, because %.1f%% of"
                                + " the city's ground is built on; the world's price reaches you at %s to the US$.",
                        multiple, land.getUtilisation() * 100, Money.write(fxRate(g.getForeignAccounts().getRate())));
        return new Margin(
                new BarWords("the world, today", local(world), Palette.MONEY, scale > 0 ? world / scale : 0),
                new BarWords("investors pay", local(inside), Palette.BUILDING, scale > 0 ? inside / scale : 0),
                signedLocal(margin) + " a m²", margin < 0 ? Palette.BAD : Palette.GOOD,
                sold > 0 ? "investors paid " + money(sold) + " for ground last month"
                        : "investors paid nothing for ground last month",
                info, partsWords());
    }

    /** One stacked bar on the second card: the building, its ground and its build, and the ground's share. */
    record OnTop(String name, double ground, double build, String words, String share) { }

    /**
     * On top of the build: a House's plot and a food plant's (the Bakery's) at
     * what investors pay today, each against the building's own cash cost -
     * "House: ground D$372k · build D$266k · 58%".
     */
    List<OnTop> onTop() {
        List<OnTop> out = new ArrayList<>();
        LandManager land = ui.game.getLandManager();
        String[][] which = { { "House", "House" }, { "Bakery", "Food plant" } };
        for (String[] w : which) {
            BuildingsTemplate t = ui.game.getBuildingManager().getTemplateByName(w[0]);
            if (t == null) continue;
            // ...at the price of the ground the next plot falls on (ET3): a house on the foothill once the flat is used, a works on the steep.
            double ground = land.priceFor(t.getLandSqFt(), t.getSector(), Game.groundUse(t));
            double build = t.getCashCost();
            double all = ground + build;
            out.add(new OnTop(w[1], ground, build,
                    "ground " + money(ground) + " · build " + money(build),
                    all > 0 ? String.format("%.0f%%", ground / all * 100) : "—"));
        }
        return out;
    }

    /** The second card's (i), the 0.7.6 note word for word, and what the bars are. */
    static final String ON_TOP_INFO = "The ground is charged on top of the build, so a cheap building on"
            + " expensive land is not a cheap building.\n\nEach bar is the building's plot at what investors pay"
            + " a square metre today, then the building's own cash cost; the figure at its right is the ground's"
            + " share of the two.";

    /** The Ore card: iron's deposits, tonnes, those under mines (since 0.7.124 the sites the mines take, a large mine's twenty: Game.minesCommitted()), whether ore lies undug, and the oil (0.7.61); the other ores are otherOres(). */
    record Ore(String deposits, String tonnes, String mines, boolean undug, String popped, String oil) { }

    Ore ore() {
        LandManager land = ui.game.getLandManager();
        OreView.Ore iron = OreView.ores(ui.game).get(0);
        int deposits = iron.deposits();
        int gained = depositsBeforeBuying >= 0 ? deposits - depositsBeforeBuying : 0;
        long oilSites = ui.game.getCityLand().totalSites(Resource.OIL);
        return new Ore(formatter.format(deposits) + (deposits == 1 ? " deposit" : " deposits"),
                shortNumber(iron.tonnes()) + " t in the ground",
                formatter.format(iron.mines()) + " under mines, standing or on site",
                iron.undug(),
                gained > 0 ? "+" + gained + (gained == 1 ? " deposit" : " deposits") : null,
                oilSites > 0 ? "oil: " + formatter.format(oilSites) + (oilSites == 1 ? " site, " : " sites, ")
                        + LandMap.tonnes(land.getRemaining(Resource.OIL)) + " in the ground" : "oil: none owned");
    }

    /**
     * One of the Ore card's other ores (I13-L): coal, stone, copper or uranium, where the city owns a site of it - its name, its
     * deposits and tonnes, the sites its mines take, whether it lies undug and the words for that, and the industry that digs it
     * (null for none): every figure OreView's.
     */
    record OreLine(String name, String deposits, String tonnes, String mines, boolean undug, String undugWords, Sector industry) { }

    /** The other ores the city's ground holds, each as the card words it; none while the city owns only iron (OreView.ores() past its first row). */
    List<OreLine> otherOres() {
        List<OreLine> out = new ArrayList<>();
        List<OreView.Ore> all = OreView.ores(ui.game);
        for (OreView.Ore o : all.subList(1, all.size())) {
            Sector digger = o.hasDigger() ? ui.game.getSectors().byKey(o.sector()) : null;
            out.add(new OreLine(Character.toUpperCase(o.words().charAt(0)) + o.words().substring(1),
                    formatter.format(o.deposits()) + (o.deposits() == 1 ? " deposit" : " deposits"),
                    shortNumber(o.tonnes()) + " t in the ground",
                    formatter.format(o.mines()) + " under mines, standing or on site",
                    o.undug(), digger != null ? o.words() + " that nothing is digging" : "no industry digs " + o.words() + " yet", digger));
        }
        return out;
    }

    /** The Ore card's (i). */
    static final String ORE_INFO = "A mine stands on one deposit, a large one on twenty of one field, and each draws on the city's"
            + " tonnes of its field's type, hematite or magnetite. Deposits come only with land, a whole field at a"
            + " time: an offer holds every field whose"
            + " centre lies in it - all its sites and all its tonnes, its row says how many - and the ore is paid"
            + " for inside its price. Coal, copper and stone lie in fields the same way: each has its own lines here once"
            + " the city owns a site of it, with the sites its mines take and a warning where nothing is digging it - click"
            + " a line for the industry that digs it. Oil lies in the world's fields as ore does, sold the same way, and an Oil Well"
            + " stands on an oil site. Click the card for Build › Industry, where the mines are.";

    /** The sectors waiting on ground, by name: Game.getLandBlockedSectors(), as the sector pages and the inbox read it. */
    List<String> waitingNames() {
        List<String> out = new ArrayList<>();
        for (String key : ui.game.getLandBlockedSectors()) {
            Sector s = ui.game.getSectors().byKey(key);
            out.add(s == null ? key : s.label());
        }
        return out;
    }

    /** The Waiting card's (i), the 0.7.6 note word for word. */
    static final String WAITING_INFO = "As of last month — the sectors decide once a month, so ground bought"
            + " now shows up here next month.";

    /* ----------------------------- details ----------------------------- */

    /** The line under the chart: what the city has paid the world for ground, and how much of it the vault paid. */
    String spentLine() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        return "spent on ground since the founding: " + usd(fx.getLandUsdLifetime()) + " ("
                + usd(fx.getLandUsdFromVaultLifetime()) + " from the vault)";
    }

    /** The chart's (i). */
    static final String DETAILS_INFO = "What the world asks for a square metre of ground, as each month recorded"
            + " it - in US dollars since 0.7.6; the months an older save recorded before then are in local money,"
            + " and are drawn as they were recorded. The share of the ground built on is not drawn: it sits near"
            + " 100% for centuries.";

    /* =====================================================================
       THE DRAWING
       ===================================================================== */

    /**
     * UserInterface.pageTitle()'s title - the building area's swatch before it (the land office is on the building tab), strong, padded - with
     * the hand a way back has, written once.
     */
    private Label doorTitle(String text) {
        Region swatch = Kept.scope("pageTitle.swatch", () -> {
            Region s = Kept.region();
            s.setMinSize(10, 10);
            Pieces.prefSize(s, 10, 10);
            s.setMaxSize(10, 10);
            s.setStyle("-fx-background-color: " + Palette.BUILDING + "; -fx-background-radius: 3;");
            return s;
        });
        Label title = Kept.label(text, swatch);
        title.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0; -fx-cursor: hand;");
        title.setGraphicTextGap(10);
        return title;
    }

    /**
     * The head: "Land office" with the building area's swatch and the page's
     * (i), and at the right the pay toggle with its line, and "‹ Build". On
     * the office's own pages - "Land office › Funding", "Land office › Not
     * bought" - the title is a way back, and "‹ Land office" stands alone at
     * the right.
     */
    HBox head(String sub) {
        // Kept (KP2, KP2b): on the office's own pages the title is a way back, made with its hand - UserInterface.pageTitle() sets its style
        // afresh at every draw, and a hand added to that is a second write to the style of a node a kept page hands back.
        Label title = sub == null ? ui.pageTitle("Land office") : doorTitle("Land office");
        HBox titled = Kept.row(10, title);
        titled.setAlignment(Pos.CENTER_LEFT);
        if (sub != null) {
            Kept.give(title.onMouseClickedProperty(), e -> showLandMenu());
            Label sep = Kept.label("›");
            sep.setStyle(Palette.words(Palette.SIZE_TITLE, Palette.TEXT_MUTED) + " -fx-padding: 8 0 2 0;");
            Label where = Kept.label(sub);
            where.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 8 0 2 0;");
            titled.getChildren().addAll(sep, where);
        }
        javafx.scene.Node info = infoButton(WHO_PAYS, false);
        Pieces.hMargin(info, new javafx.geometry.Insets(6, 0, 0, 0));
        titled.getChildren().add(info);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox head = Kept.row(Palette.GAP_LOOSE, titled, gap);
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMaxWidth(Double.MAX_VALUE);
        if (sub == null) head.getChildren().add(payToggle());
        head.getChildren().add(sub == null
                ? stepChip("‹ Build", () -> ui.buildScreen.showBuildMenu(), true)
                : stepChip("‹ Land office", this::showLandMenu, true));
        head.setStyle("-fx-padding: 0 0 4 0;");
        return head;
    }

    /** The pay toggle's two chips, applied at once and saved with the city: the wide head's and the panel's. */
    javafx.scene.layout.FlowPane payChips() {
        String[] names = payNames();
        boolean vault = ui.game.isLandPaidFromVault();
        javafx.scene.layout.FlowPane chips = chipStrip(names, vault ? names[1] : names[0], Palette.SIZE_LABEL,
                name -> {
                    ui.game.setLandPaidFromVault(names[1].equals(name));
                    showLandMenu();
                });
        for (int i = 0; i < chips.getChildren().size() && i < PAY_TIPS.length; i++) {
            // Kept (KP2): through Kept.tip, so a chip handed back is given the words again and not a second tooltip.
            if (chips.getChildren().get(i) instanceof Button b) Kept.tip(b, PAY_TIPS[i], 250);
        }
        return chips;
    }

    /** The pay toggle, applied at once and saved with the city, and the line under it with its (i). */
    VBox payToggle() {
        javafx.scene.layout.FlowPane chips = payChips();
        chips.setAlignment(Pos.CENTER_RIGHT);
        chips.setPrefWrapLength(320);
        String[] caption = payCaption();
        HBox line = infoLine(caption[0], caption[1], false, Palette.SIZE_LABEL, Palette.TEXT_MUTED, 340);
        VBox box = Kept.column(3, chips, line);
        box.setAlignment(Pos.CENTER_RIGHT);
        box.setMinWidth(Region.USE_PREF_SIZE);
        return box;
    }

    /* ----------------------------- THE GROUND ----------------------------- */

    /**
     * THE GROUND: the strip and the big figures, then the bar and its scale -
     * one panel, the shape of Construction's builders' gauge. The bar is
     * redrawn with the stepper, so − and + move the ghosts and the numbers.
     */
    VBox groundPanel(Next next) {
        Cell[] cells = strip();
        VBox[] drawn = new VBox[cells.length];
        for (int i = 0; i < cells.length; i++) {
            Cell c = cells[i];
            // Kept (KP2): a scope a cell, by its label (the four are fixed); the waiting door's click reads waitingCard when it fires.
            final int at = i;
            drawn[i] = Kept.scope(c.label(), () -> at == 1
                    ? limitCell(c.label(), c.value(), c.note(), c.tone(), "Who is waiting, and on what: the card below",
                            () -> { if (waitingCard != null) scrollTo(waitingCard); })
                    : limitCell(c.label(), c.value(), c.note(), c.tone()));
        }
        HBox cellsBar = vitalsBar(drawn);
        boolean turned = shownMonth >= 0 && shownMonth != ui.game.getMonth();
        if (turned && ui.game.getLandManager().getGroundUsdPerSqFt() != shownWorldUsd
                && drawn[2].getChildren().size() > 1 && drawn[2].getChildren().get(1) instanceof Region figure) {
            UserInterface.popPip(figure);
        }

        String[] f = groundFigures(next);
        Label big = Kept.label(f[0]);
        big.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
        big.setWrapText(true);
        Label room = Kept.label(f[1]);
        room.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        room.setWrapText(true);
        VBox figures = Kept.column(1, big, room);
        // Kept (KP2): what comes and goes with the city - the best N's remainder, the relief and the office's
        // lines, the landmasses no port links - is a scope each, so the lines after it keep their own nodes.
        if (!f[2].isEmpty()) {
            Kept.scope("after", () -> {
                Label after = Kept.label(f[2]);
                after.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.BUILDING));
                after.setWrapText(true);
                Label afterRoom = Kept.label(f[3]);
                afterRoom.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                afterRoom.setWrapText(true);
                Pieces.vMargin(after, new javafx.geometry.Insets(4, 0, 0, 0));
                figures.getChildren().addAll(after, afterRoom);
            });
        }
        List<String> relieved = new ArrayList<>(reliefLines());
        relieved.addAll(officeLines());
        Kept.scope("relief", () -> {
            for (String line : relieved) {
                Label relief = Kept.label(line);
                relief.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                relief.setWrapText(true);
                Pieces.vMargin(relief, new javafx.geometry.Insets(4, 0, 0, 0));
                figures.getChildren().add(relief);
            }
        });
        // ...and a line for each landmass no port links (ET5), amber: owned, free, and no room for anyone but a port.
        Kept.scope("islands", () -> {
            for (String line : LandmassView.unlinkedLines(ui.game.getLandManager())) {
                Label island = Kept.label(line);
                island.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.WARN));
                island.setWrapText(true);
                Pieces.vMargin(island, new javafx.geometry.Insets(4, 0, 0, 0));
                figures.getChildren().add(island);
            }
        });
        figures.setMinWidth(0);
        figures.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(figures, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP_SECTION, cellsBar, figures);
        top.setAlignment(Pos.CENTER_LEFT);

        double scale = groundScale(next);
        List<LandParcel> best = nextShelf(next);
        SegmentBar bar = segmentBar(groundSegments(next, i -> () -> {
            if (i < best.size()) picked(best.get(i).getSide(), best.get(i).getPlace());
        }, bestNumbered(next, scale, WIDE_BAR)), scale, groundTicks(), 0, 18, Palette.SIZE_LABEL);
        if (Double.isFinite(freeBeforeBuying)) bar.animateFirst(freeBeforeBuying, 300);

        Label zero = Kept.label("0");
        zero.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        // Kept (KP2): each swatch of the key that comes and goes is a scope of its own.
        HBox key = Kept.row(Palette.GAP_LOOSE, Kept.scope("free now", () -> keySwatch(Palette.BUILDING, "free now", false, Palette.SIZE_LABEL)));
        key.setAlignment(Pos.CENTER);
        if (ui.game.getLandManager().getUnlinkedFreeSqFt() > 0) {
            key.getChildren().add(Kept.scope("unlinked", () -> ghostSwatch(Palette.WARN, LandmassView.SEGMENT_KEY)));
        }
        if (!next.ids().isEmpty()) {
            key.getChildren().add(Kept.scope("best", () -> ghostSwatch(Palette.BUILDING_LIGHT,
                    next.n() == 1 ? "the best offer" : "the best " + next.n() + ", cheapest dry ground first")));
            boolean ore = false;
            for (LandParcel p : nextShelf(next)) ore |= p.hasIron();
            if (ore) key.getChildren().add(Kept.scope("ore", () -> keySwatch(Palette.ORE, "ore under it", false, Palette.SIZE_LABEL)));
        }
        Label end = Kept.label(LandManager.areaWords(scale));
        end.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Region a = Kept.region(), b = Kept.region();
        HBox.setHgrow(a, Priority.ALWAYS);
        HBox.setHgrow(b, Priority.ALWAYS);
        HBox scaleRow = Kept.row(0, zero, a, key, b, end);
        scaleRow.setAlignment(Pos.CENTER_LEFT);

        VBox panel = Kept.column(8, top, bar, scaleRow);
        panel.setStyle("-fx-padding: 10 12 10 12;" + Palette.block(Palette.PANEL, Palette.EDGE));
        panel.setMaxWidth(Double.MAX_VALUE);
        return panel;
    }

    /** A key's swatch for a ghost: tinted and outlined as the ghost is drawn. */
    static HBox ghostSwatch(String colour, String name) {
        return ghostSwatch(colour, name, Palette.SIZE_LABEL);
    }

    /** ...with its words in a size of the caller's. */
    static HBox ghostSwatch(String colour, String name, int size) {
        Region dot = Kept.region();
        dot.setMinSize(10, 10);
        Pieces.prefSize(dot, 10, 10);
        dot.setMaxSize(10, 10);
        dot.setStyle("-fx-background-color: " + colour + "40; -fx-border-color: " + colour + ";"
                + " -fx-border-width: 1; -fx-background-radius: 2; -fx-border-radius: 2;");
        Label text = Kept.label(name);
        text.setStyle(Palette.words(size, Palette.TEXT_MUTED));
        HBox row = Kept.row(5, dot, text);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ----------------------------- THE LANDMASSES (ET5, 2026-10-25) ----------------------------- */

    /** A table cell's tone as a colour. */
    static String toneColour(LandmassView.Tone tone) {
        switch (tone) {
            case GOOD: return Palette.GOOD;
            case WARN: return Palette.WARN;
            case MUTED: return Palette.TEXT_MUTED;
            default:   return Palette.TEXT_LABEL;
        }
    }

    /**
     * The city's ground by landmass, a row each in SectorScreen.oilTable()'s shape: its dry ground, its free ground (the linked
     * landmasses share one figure, an island no port links says its own and "only a port"), the terminals standing on it, and
     * whether it is linked - or, in amber, what links it. Every word is LandmassView's, from LandManager's own figures. Null for
     * a city on one landmass (LandmassView.shown()): the page is the page it was.
     */
    VBox landmassesTable() {
        LandManager land = ui.game.getLandManager();
        if (!LandmassView.shown(land.getLandmasses())) return null;
        javafx.scene.layout.GridPane t = SectorScreen.oilTable(LandmassView.WIDTHS, LandmassView.HEADS, LandmassView.RIGHT);
        int row = 1;
        for (LandmassView.Line l : LandmassView.rows(land, id -> BuildAdvice.islandLink(ui.game, id))) {
            // Kept (KP2): a scope a landmass, by its id. SectorScreen's oil helpers (the table, rule, cell, words, figure and tip)
            // make their nodes through Kept since KP4, each in a scope of its own, so the row's cells and its rule are this
            // landmass's nodes, handed back to it; and the name's label here, in the row's scope, the same.
            final int at = row;
            Kept.scope(l.id(), () -> landmassRow(t, l, at));
            row += 2;
        }
        return SectorScreen.oilBox(t);
    }

    /** One landmass's two grid rows, a rule and its cells, from grid row `row` of the table. */
    private void landmassRow(javafx.scene.layout.GridPane t, LandmassView.Line l, int row) {
        t.add(SectorScreen.oilRule(), 0, row, LandmassView.WIDTHS.length, 1);
        Label name = Kept.label(l.name());
        name.setStyle(Palette.Fonts.sansMedium() + " -fx-font-size: " + OilView.CELL + "px; -fx-text-fill: " + Palette.TEXT + ";");
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox first = SectorScreen.oilCell(name, false);
        HBox dry = SectorScreen.oilCell(SectorScreen.oilFigure(l.dry(), OilView.CELL, Palette.TEXT_LABEL), true);
        HBox free = SectorScreen.oilCell(SectorScreen.oilWords(l.free(), OilView.CELL_NOTE, toneColour(l.freeTone())), false);
        HBox ports = SectorScreen.oilCell(SectorScreen.oilWords(l.ports(), OilView.CELL_NOTE, Palette.TEXT_LABEL), false);
        HBox linked = SectorScreen.oilCell(SectorScreen.oilWords(l.linked(), OilView.CELL_NOTE, toneColour(l.linkedTone())), false);
        for (HBox cell : new HBox[] { first, dry, free, ports, linked }) SectorScreen.oilTip(cell, l.tip());
        t.add(first, 0, row + 1);
        t.add(dry, 1, row + 1);
        t.add(free, 2, row + 1);
        t.add(ports, 3, row + 1);
        t.add(linked, 4, row + 1);
    }

    /** The page brought to a card: the menu's scroller set so it sits near the top. */
    private void scrollTo(javafx.scene.Node target) {
        javafx.scene.control.ScrollPane scroller = ui.menuScroller;
        if (scroller == null || target == null || target.getScene() == null) return;
        javafx.scene.Node content = scroller.getContent();
        if (content == null) return;
        javafx.geometry.Bounds at = content.sceneToLocal(target.localToScene(target.getBoundsInLocal()));
        double span = content.getBoundsInLocal().getHeight() - scroller.getViewportBounds().getHeight();
        if (at == null || span <= 0) return;
        scroller.setVvalue(Math.max(0, Math.min(1, (at.getMinY() - 12) / span)));
    }

    /* ----------------------------- BUY THE BEST N (0.7.13; "the next N" until 0.7.61) -----------------------------
     *
     * Jerus: "add a button to buy multiple, so for example buy the next 5
     * land options, and then also debt popup appears if not enough". The
     * first N offers in the office's order (Game.nextLandParcels()), their
     * price together in the money the toggle pays in with the other money
     * beside it, and a button that buys them each as its own row's button
     * would (Game.buyLandParcels()) - or, short, opens the same funding page,
     * sized to the whole gap. N starts at five and runs from one to what is
     * listed. Since 0.7.61 at the right of THE BEST OFFERS, over the bar
     * whose ghosts are the N it buys (each a click to pick on the map).
     * ---------------------------------------------------------------------------------------------------------------- */
    HBox nextPlots(Next next) {
        Label total = Kept.label(next.total());
        total.setStyle(Palette.figure(Palette.SIZE_SECTION, next.totalTone()));
        total.setMinWidth(Region.USE_PREF_SIZE);
        Label other = Kept.label(next.other());
        other.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        other.setMinWidth(Region.USE_PREF_SIZE);

        // Pieces' action button, inline (0.7.34); with nothing listed it is not drawn.
        List<Integer> ids = next.ids();
        Pieces.ActionButton buy = actionButton(Icons.LAND, Palette.BUILDING, ACTION_INLINE, next.button(),
                () -> buyOrFund(ids));
        buy.setMinWidth(Region.USE_PREF_SIZE);
        showIf(buy, !ids.isEmpty());
        Kept.tip(buy, next.buttonTip(), 250);

        HBox row = Kept.row(6, Kept.scope("stepper", () -> bestStepper(next)), total, other, buy);
        Pieces.hMargin(total, new javafx.geometry.Insets(0, 0, 0, 8));
        Pieces.hMargin(buy, new javafx.geometry.Insets(0, 0, 0, 6));
        row.setAlignment(Pos.CENTER_RIGHT);
        return row;
    }

    /** This month's receipt, under ON OFFER: a pink tick and the receipt, wrapped rather than cut. */
    HBox receiptLine(String receipt) {
        Label words = Kept.label(receipt);
        words.setWrapText(true);
        words.setMinWidth(0);
        words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        HBox.setHgrow(words, Priority.ALWAYS);
        HBox line = Kept.row(6, icon(Icons.TICK, Palette.BUILDING, 13), words);
        line.setAlignment(Pos.CENTER_LEFT);
        line.setStyle("-fx-padding: 4 10 4 8; -fx-background-color: " + Palette.BUILDING + "14;"
                + " -fx-background-radius: 6;");
        return line;
    }

    /**
     * Buys these plots the way the toggle pays, or - the city short - opens
     * the funding page for them. From the map over the window (0.7.137, the
     * card's Buy: MapView.buy()) the map stays: the office is drawn again
     * under it as its own screen, which keeps the pane it laid
     * (UserInterface.clearMenu()); the funding page, another screen, puts
     * it away, and showLandMenu() brings it back when the page is done.
     */
    void buyOrFund(List<Integer> ids) {
        if (ui.game.landNeedsFunding(ids)) {
            // A new press (UX16): the funding page opens at today's two terms, even from the funding page itself (the map's card beside it).
            startFunding();
            showLandFunding(ids);
            return;
        }
        rememberBeforeBuying();
        ui.game.buyLandParcels(ids);
        showLandMenu();
    }

    /** What a purchase is measured against when the page is drawn after it. */
    void rememberBeforeBuying() {
        freeBeforeBuying = ui.game.getLandManager().getAvailableSqFt();
        depositsBeforeBuying = ui.game.getLandManager().getIronDeposits();
    }

    /* ----------------------------- THE OFFICE IN THE PANEL (UX9, D1, 2026-12-01) -----------------------------
     *
     * Beside the map (Frame.NARROW) the office has no map of its own: the real one stands on the ground next to it, its offers hatched and
     * numbered, and a click on an offer there picks it here (MapView.pickOffer(): the side's tab and the offer's row light). Top to bottom:
     * the figures in one row (the city's size, the ground free, the offers and the cheapest dry ground, what pays) and, first of all, the
     * alarm in a sentence - who waits for room, or that none is free; then the pay toggle with its line; the four sides as tabs; the chosen
     * side's offers as rows of one shape (its place and size and tag, its ground as a bar with its shares in words, its deposits, its
     * price and its price a dry km², and the one pill: Buy, or Fund it › outlined, with "short $x" on the row); the offers that are mostly
     * sea as one muted line, the places waiting for room as another; and the door to the map's buying tools (Expand). D2 draws what is
     * under them: the best N, the ground bar, what the ground is worth, the details.
     * ---------------------------------------------------------------------------------------------------------------- */

    /** The width of a panel row's ground bar, px. */
    static final double PANEL_BAR = 96;

    /** The panel form: PanelPieces' head (the figures, the alarm) over a body that scrolls. */
    private void drawPanelOffice(Next next) {
        // The map stays on the ground beside the page (Frame.place()); it is told the side and the pick, as the hero tells it, and never moved.
        mapView().refresh(side, place);
        javafx.scene.layout.GridPane figures = Kept.scope("figures", () -> PanelPieces.figures(panelFigures()));
        String alarm = alarmWords();
        javafx.scene.Node alarmNode = alarm == null ? null : Kept.scope("alarm", () -> PanelPieces.sentence(alarm, waitingTone()));
        VBox column = PanelPieces.column();
        String receipt = ui.game.getLastLandReceipt();
        if (receipt != null && !receipt.isEmpty()) column.getChildren().add(Kept.scope("receipt", () -> receiptLine(receipt)));
        column.getChildren().add(Kept.scope("pay", this::panelPay));
        column.getChildren().add(Kept.scope("sides", this::panelSides));
        boolean turned = pricesTurned();
        column.getChildren().add(Kept.scope("offers", () -> panelOffers(sideRows(side), turned)));
        column.getChildren().add(Kept.scope("map door", this::mapDoor));
        column.getChildren().add(Kept.scope("best", () -> panelBest(next)));
        column.getChildren().add(Kept.scope("ground", () -> panelGround(next)));
        column.getChildren().add(Kept.scope("strip", () -> PanelPieces.figures(panelStrip())));
        column.getChildren().add(Kept.scope("worth", this::panelWorth));
        Kept.scope("landmasses", () -> {
            VBox landmasses = panelLandmasses();
            if (landmasses != null) column.getChildren().add(landmasses);
        });
        column.getChildren().add(Kept.scope("details", this::panelDetails));
        javafx.scene.control.ScrollPane scroller = PanelPieces.body(ui, column);
        ui.setPage(PanelPieces.page(PanelPieces.head(Kept.scope("tabs", this::officeTabs), figures, alarmNode), scroller));
    }

    /** The month moved the rate: a row's price in local money pops, as a card's did (0.7.26). */
    boolean pricesTurned() {
        return shownMonth >= 0 && shownMonth != ui.game.getMonth() && ui.game.getForeignAccounts().getRate() != shownRate
                && !ui.game.isLandPaidFromVault();
    }

    /**
     * The panel's figures, each the page's own today: the city's size and what it is made of (cityLine(); the world's iron share on hover,
     * worldLine()), the ground free with its verdict (strip()), the offers on the market with the cheapest dry ground a km² (sideChips()'
     * figure, over every side), and what pays - the treasury converting, the vault from the vault (payCaption()'s).
     */
    List<PanelPieces.Figure> panelFigures() {
        Game g = ui.game;
        Cell free = strip()[0];
        LandParcel cheapest = cheapestDry();
        int listed = 0;
        for (int s = 0; s < CityLand.SIDES; s++) listed += g.getLandManager().getMarket().offersOn(s).size();
        ForeignAccounts fx = g.getForeignAccounts();
        PanelPieces.Figure pays = g.isLandPaidFromVault()
                ? PanelPieces.Figure.of("VAULT", usd(fx.getReservesUsd()), Palette.TEXT_HEAD, "pays, " + money(fx.getReserves()) + " at today's rate")
                : PanelPieces.Figure.of("TREASURY", money(g.getCash()), Palette.TEXT_HEAD, "pays, converted at today's rate");
        return List.of(
                PanelPieces.Figure.of("CITY", cityKm2(), Palette.TEXT_HEAD, cityParts()).to(worldLine(), null),
                PanelPieces.Figure.of("GROUND FREE", free.value(), free.tone(), free.note()),
                PanelPieces.Figure.of("OFFERS", String.valueOf(listed), Palette.TEXT_HEAD,
                        cheapest == null ? "none with dry ground" : "from " + perDryKm2(cheapest) + " a dry km²"),
                pays);
    }

    /** What waiting on ground is coloured (UX17): the ground's own verdict, amber at least - the Land alert's, which says who waits, and the sidebar's circle's. It was red beside both while ground was free. */
    private String waitingTone() {
        return BuildScreen.verdict(Math.max(1, CityNeeds.ground(ui.game, SummaryScreen.WORDS).verdictLevel()));
    }

    /** The alarm, one sentence, or null: who waits for room (waitingNames()), or that no ground is free (CityNeeds.ground()'s verdict); the panel's first row after the figures. */
    String alarmWords() {
        List<String> waiting = waitingNames();
        boolean none = CityNeeds.ground(ui.game, SummaryScreen.WORDS).verdictLevel() >= 2;
        if (!waiting.isEmpty()) return (none ? "No ground is free. " : "") + "Waiting for room: " + String.join(", ", waiting) + ".";
        return none ? "No ground is free: nobody can break ground until the city buys some." : null;
    }

    /** The pay toggle as chips, and its line - what it costs and what is held - on a row of its own under them. */
    private VBox panelPay() {
        javafx.scene.layout.FlowPane chips = payChips();
        chips.setAlignment(Pos.CENTER_LEFT);
        String[] caption = payCaption();
        return Kept.column(4, chips, infoLine(caption[0], caption[1], false, Palette.SIZE_LABEL, Palette.TEXT_MUTED, PanelPieces.WIDE));
    }

    /** The four sides as tabs: its name and, when it lists fewer than six, its count; under it its cheapest dry ground a km², or in words that it has none. */
    private javafx.scene.layout.GridPane panelSides() {
        List<SideChip> chips = sideChips();
        javafx.scene.layout.GridPane grid = Pieces.equalColumns(chips.size(), 6);
        for (int i = 0; i < chips.size(); i++) {
            SideChip c = chips.get(i);
            grid.add(Kept.scope(c.side(), () -> sideTab(c)), i, 0);
        }
        return grid;
    }

    private VBox sideTab(SideChip c) {
        boolean on = c.side() == side;
        Label name = Kept.label(c.label());
        name.setStyle(Palette.strong(Palette.SIZE_HEADING, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL));
        name.setMinWidth(0);
        Label best = Kept.label(c.best());
        best.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, c.bestValue() ? Palette.GOOD : NO_DRY.equals(c.best()) ? Palette.TEXT_MUTED : Palette.TEXT_LABEL));
        best.setWrapText(true);
        best.setMinHeight(Region.USE_PREF_SIZE);
        VBox tab = Kept.column(2, name, best);
        tab.setMaxWidth(Double.MAX_VALUE);
        String base = "-fx-padding: 6 8 6 8; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-border-width: " + (on ? 2 : 1) + ";";
        String rest = base + " -fx-background-color: " + (on ? Palette.RAISED : "transparent") + "; -fx-border-color: " + (on ? Palette.BUILDING : Palette.EDGE) + ";";
        String over = base + " -fx-background-color: " + (on ? Palette.RAISED : Palette.PINNED) + "; -fx-border-color: " + (on ? Palette.BUILDING : Palette.CONTROL_EDGE) + ";";
        tab.setStyle(tab.isHover() ? over : rest);
        Kept.give(tab.onMouseEnteredProperty(), e -> tab.setStyle(over));
        Kept.give(tab.onMouseExitedProperty(), e -> tab.setStyle(rest));
        Kept.give(tab.onMouseClickedProperty(), e -> {
            side = c.side();
            place = -1;
            showLandMenu();
        });
        Kept.tip(tab, c.tip(), 250);
        return tab;
    }

    /**
     * The chosen side's offers: a row each, but those that are mostly sea (nothing else to say of them, and not the one picked) come together
     * as one muted line with the cheapest of them - their figures on its tooltip - and the places waiting for room as another.
     */
    VBox panelOffers(List<Row> rows, boolean turned) {
        VBox box = Kept.column(6);
        box.setFillWidth(true);
        List<Row> sea = new ArrayList<>(), waiting = new ArrayList<>();
        for (Row r : rows) {
            if (r.parcel() == null) {
                waiting.add(r);
                continue;
            }
            boolean picked = r.parcel().getPlace() == place && r.parcel().getSide() == side;
            if (!picked && r.tag() != null && MOSTLY_SEA.equals(r.tag().text())) {
                sea.add(r);
                continue;
            }
            box.getChildren().add(Kept.scope(r.parcel().getId(), () -> panelRow(r, turned)));
        }
        if (!sea.isEmpty()) box.getChildren().add(Kept.scope("sea", () -> seaLine(sea)));
        if (!waiting.isEmpty()) box.getChildren().add(Kept.scope("waiting", () -> waitingLine(waiting)));
        return box;
    }

    /** An offer's ground in words, its parts that it has, adding to 100%: "88% dry · 12% sea". A share under 1% is "<1%" and takes no part of the hundred. */
    static String shareWords(Row r) {
        double[] shares = { r.dry(), r.fresh(), r.sea() };
        String[] names = { " dry", " fresh", " sea" };
        double[] counted = new double[3];
        for (int k = 0; k < 3; k++) counted[k] = shares[k] * 100 < 1 ? 0 : shares[k];
        int[] whole = wholePercents(counted);
        List<String> parts = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            if (!(shares[k] > 0)) continue;
            parts.add((shares[k] * 100 < 1 ? "<1%" : whole[k] + "%") + names[k]);
        }
        return String.join(" · ", parts);
    }

    /** Whole percents of these shares that add to 100 (the largest remainder takes what rounding leaves); all 0 when the shares are. */
    static int[] wholePercents(double... shares) {
        double sum = 0;
        for (double s : shares) sum += Math.max(0, s);
        int[] whole = new int[shares.length];
        if (!(sum > 0)) return whole;
        double[] left = new double[shares.length];
        int given = 0;
        for (int k = 0; k < shares.length; k++) {
            double exact = Math.max(0, shares[k]) / sum * 100;
            whole[k] = (int) Math.floor(exact);
            left[k] = exact - whole[k];
            given += whole[k];
        }
        for (; given < 100; given++) {
            int most = 0;
            for (int k = 1; k < left.length; k++) if (left[k] > left[most]) most = k;
            whole[most]++;
            left[most] = -1;
        }
        return whole;
    }

    /** One offer as a row of the panel: hover lights it on the map, a click picks it; its price and its one pill at the right. */
    HBox panelRow(Row r, boolean turned) {
        LandParcel p = r.parcel();
        boolean picked = p.getPlace() == place && p.getSide() == side;
        Label number = Kept.label(r.place());
        number.setStyle(Palette.figure(Palette.SIZE_HEADING, picked ? Palette.BUILDING : Palette.TEXT_LABEL));
        number.setMinWidth(Region.USE_PREF_SIZE);
        Label size = Kept.label(r.km2());
        size.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        size.setMinWidth(Region.USE_PREF_SIZE);
        HistoryScreen.tip(size, r.sizeTip());
        HBox top = Kept.row(8, number, size);
        top.setAlignment(Pos.CENTER_LEFT);
        if (r.tag() != null) top.getChildren().add(Kept.scope("tag", () -> tag10(r.tag().text(), r.tag().colour())));
        Label shares = Kept.label(shareWords(r));
        shares.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        shares.setMinWidth(Region.USE_PREF_SIZE);
        HBox ground = Kept.row(8, Kept.scope("ground", () -> groundBar(r, PANEL_BAR)), shares);
        ground.setAlignment(Pos.CENTER_LEFT);
        Label perDry = Kept.label(NO_DRY.equals(r.perKm2()) ? r.perKm2() : r.perKm2() + " a dry km²");
        perDry.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        perDry.setMinWidth(Region.USE_PREF_SIZE);
        // A row with no deposits has no node for them: an empty one would indent its words by the row's gap.
        HBox third = Kept.row(10);
        if (!r.deposits().isEmpty() || !r.more().isEmpty()) third.getChildren().add(Kept.scope("deposits", () -> depositsNode(r)));
        third.getChildren().add(perDry);
        third.setAlignment(Pos.CENTER_LEFT);
        VBox left = Kept.column(4, top, ground, third);
        left.setMinWidth(0);
        HBox.setHgrow(left, Priority.ALWAYS);

        Label price = Kept.label(r.price());
        price.setStyle(Palette.figure(Palette.SIZE_HEADING, r.priceTone()));
        price.setMinWidth(Region.USE_PREF_SIZE);
        if (turned) UserInterface.popPip(price);
        Label gap = Kept.label(r.gap());
        gap.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, r.priceTone().equals(Palette.BAD) ? Palette.BAD : Palette.WARN));
        gap.setMinWidth(Region.USE_PREF_SIZE);
        Pieces.showIf(gap, !r.gap().isEmpty());
        VBox right = Kept.column(4, price, gap, buyPill(r, true));
        right.setAlignment(Pos.CENTER_RIGHT);
        right.setMinWidth(Region.USE_PREF_SIZE);

        HBox row = Kept.row(10, left, right);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMaxWidth(Double.MAX_VALUE);
        String rest = "-fx-padding: 8 10 8 10; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand; -fx-background-color: "
                + Palette.RAISED + "; -fx-border-width: " + (picked ? 2 : 1) + "; -fx-border-color: " + (picked ? Palette.BUILDING : Palette.EDGE) + ";";
        String lit = rest + " -fx-background-color: " + Palette.PINNED + ";";
        // Kept (KP2, rule 6): a row under a still pointer stays hovered across a draw and is not entered again.
        row.setStyle(row.isHover() ? lit : rest);
        Kept.give(row.onMouseEnteredProperty(), e -> {
            row.setStyle(lit);
            mapView().light(p.getSide(), p.getPlace());
        });
        Kept.give(row.onMouseExitedProperty(), e -> {
            row.setStyle(rest);
            mapView().light(-1, -1);
        });
        Kept.give(row.onMouseClickedProperty(), e -> {
            place = p.getPlace();
            showLandMenu();
        });
        Kept.tip(row, r.tip(), 400);
        return row;
    }

    /** The offers that are mostly sea, together: how many and the cheapest's price, each one's figures on the tooltip. */
    HBox seaLine(List<Row> sea) {
        Row cheapest = sea.get(0);
        StringBuilder tip = new StringBuilder();
        for (Row r : sea) {
            if (r.parcel().getPriceUsd() < cheapest.parcel().getPriceUsd()) cheapest = r;
            if (tip.length() > 0) tip.append("\n");
            tip.append(r.place()).append(": ").append(r.km2()).append(" · ").append(shareWords(r)).append(" · ").append(r.price())
                    .append(NO_DRY.equals(r.perKm2()) ? " · " + r.perKm2() : " · " + r.perKm2() + " a dry km²");
        }
        Label words = PanelPieces.sentence(sea.size() + " mostly sea: from " + cheapest.price(), Palette.TEXT_MUTED);
        HBox line = Kept.row(0, words);
        line.setStyle("-fx-padding: 4 10 4 10;");
        Kept.tip(line, tip.toString(), 400);
        return line;
    }

    /** The places waiting for room, together, in one muted line. */
    HBox waitingLine(List<Row> waiting) {
        List<String> places = new ArrayList<>();
        StringBuilder tip = new StringBuilder();
        for (Row r : waiting) {
            places.add(r.place());
            if (tip.length() > 0) tip.append("\n");
            tip.append(r.tip());
        }
        boolean one = places.size() == 1;
        Label words = PanelPieces.sentence((one ? "Place " : "Places ") + String.join(", ", places)
                + ": no room on this edge yet; " + (one ? "it lists" : "they list") + " when the city grows here.", Palette.TEXT_MUTED);
        HBox line = Kept.row(0, words);
        line.setStyle("-fx-padding: 4 10 4 10;");
        Kept.tip(line, tip.toString(), 400);
        return line;
    }

    /** The door to the map's buying tools - what Expand opens: the picks, the card, Buy beside the ground. */
    HBox mapDoor() {
        return Pieces.doorPill(PICK_ON_MAP, Icons.MAP, Palette.ACCENT, () -> mapView().expand());
    }

    /** The map door's words. */
    static final String PICK_ON_MAP = "Pick on the map";

    /* ----------------------------- THE OFFICE IN THE PANEL, UNDER THE OFFERS (UX9, D2, 2026-12-01) -----------------------------
     *
     * Under the map door: THE BEST OFFERS (the stepper, the total, "Buy the best N" across the width), the ground as one bar at the
     * panel's width with its words, the three figures of the strip the figures row has not, WHAT THE GROUND IS WORTH as four cards
     * stacked - a card with nothing in it one line - the landmasses as a card each, and the details behind their fold.
     * ---------------------------------------------------------------------------------------------------------------- */

    /** The best N's step beyond one, as MagnitudeSteps gives a count of ten or more: its leading unit. */
    static final int STEP_BIG = 10;

    /** A stepper button's side, px: the least a hand can hit (a stepper of both forms). */
    static final double STEP_SIDE = 28;

    /** The width a best-offer segment of the ground bar needs to carry its number, px: two digits at label size and the 4 px the bar keeps either side. */
    static final double NUMBER_FITS = 22;

    /** The width the wide page's ground bar is drawn at, about: the page's less its room and the panel's padding, for deciding whether the numbers fit. */
    static final double WIDE_BAR = PAGE_WIDE - 100;

    /** One button of the best-N stepper: bordered, STEP_SIDE high, its words in the head's colour while it may be pressed; a press sets the count to `to` and draws again. */
    private Button stepButton(String words, boolean on, String tip, int to) {
        Button b = Kept.of(Button.class, Button::new);
        b.setText(words);
        double w = words.length() > 1 ? STEP_SIDE + 14 : STEP_SIDE;
        b.setMinSize(w, STEP_SIDE);
        Pieces.prefSize(b, w, STEP_SIDE);
        b.setMaxSize(w, STEP_SIDE);
        Pieces.pad(b, javafx.geometry.Insets.EMPTY);
        String base = Palette.strong(Palette.SIZE_SECTION, on ? Palette.TEXT_HEAD : Palette.TEXT_MUTED)
                + " -fx-padding: 0; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand;";
        String rest = base + " -fx-background-color: " + Palette.CONTROL + "; -fx-border-color: " + Palette.CONTROL_EDGE + ";";
        String over = base + " -fx-background-color: " + Palette.PINNED + "; -fx-border-color: " + Palette.TEXT_LABEL + ";";
        b.setStyle(on && b.isHover() ? over : rest);
        Kept.give(b.onMouseEnteredProperty(), e -> b.setStyle(over));
        Kept.give(b.onMouseExitedProperty(), e -> b.setStyle(rest));
        Kept.give(b.disableProperty(), !on);
        Kept.give(b.onActionProperty(), e -> {
            nextCount = to;
            showLandMenu();
        });
        Kept.tip(b, tip, 250);
        return b;
    }

    /**
     * The best-N stepper of both forms: "−" and "+" as bordered buttons, the count between them in the figure font, and from ten on a
     * step of ten each side (a count's leading unit, MagnitudeSteps). A step stays in 1..listed, as nextCount does.
     */
    HBox bestStepper(Next next) {
        int n = next.n(), listed = next.listed();
        HBox row = Kept.row(4);
        if (n >= STEP_BIG) row.getChildren().add(Kept.scope("less ten", () -> stepButton("−" + STEP_BIG, n > 1, "Ten fewer of the best offers", Math.max(1, n - STEP_BIG))));
        row.getChildren().add(Kept.scope("less", () -> stepButton("−", n > 1, "One fewer of the best offers", Math.max(1, n - 1))));
        Label count = Kept.label(String.valueOf(n));
        count.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        count.setMinWidth(34);
        count.setAlignment(Pos.CENTER);
        row.getChildren().add(count);
        row.getChildren().add(Kept.scope("more", () -> stepButton("+", n < listed, "One more of the best offers", Math.min(listed, n + 1))));
        if (n >= STEP_BIG) row.getChildren().add(Kept.scope("more ten", () -> stepButton("+" + STEP_BIG, n < listed, "Ten more of the best offers", Math.min(listed, n + STEP_BIG))));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** "Buy the best N" (or "... on credit"): next's own words, the action both forms have; with nothing listed it is not drawn. */
    private Pieces.ActionButton bestBuy(Next next) {
        List<Integer> ids = next.ids();
        Pieces.ActionButton buy = actionButton(Icons.LAND, Palette.BUILDING, ACTION_INLINE, next.button(), () -> buyOrFund(ids));
        showIf(buy, !ids.isEmpty());
        Kept.tip(buy, next.buttonTip(), 250);
        return buy;
    }

    /** What the best offers say with none listed on any side. */
    static final String NONE_LISTED = "No ground is listed today";

    /** THE BEST OFFERS in the panel: its heading, the stepper beside the total in the toggle's money and the other money, the gap in words when short, and the button across the width. */
    VBox panelBest(Next next) {
        javafx.scene.Node heading = PanelPieces.heading("THE BEST OFFERS", offerInfo(), "cheapest dry ground first, from every side");
        // Nothing listed on any side: one line, and no stepper of nothing.
        if (next.ids().isEmpty()) return Kept.column(8, heading, Kept.scope("none", () -> PanelPieces.nothing(NONE_LISTED)));
        Label total = Kept.label(next.total());
        total.setStyle(Palette.figure(Palette.SIZE_SECTION, next.totalTone()));
        total.setMinWidth(Region.USE_PREF_SIZE);
        Label other = Kept.label(next.other());
        other.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        other.setMinWidth(Region.USE_PREF_SIZE);
        VBox money = Kept.column(1, total, other);
        money.setAlignment(Pos.CENTER_RIGHT);
        // Short, the gap as the rows say it: amber while a way pays without debt, red where none does (the total's own colour).
        if (next.funding()) {
            money.getChildren().add(Kept.scope("short", () -> {
                Label gap = Kept.label("short " + funding(next.ids()).gapMoney());
                gap.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.BAD.equals(next.totalTone()) ? Palette.BAD : Palette.WARN));
                gap.setMinWidth(Region.USE_PREF_SIZE);
                return gap;
            }));
        }
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox line = Kept.row(10, Kept.scope("stepper", () -> bestStepper(next)), push, money);
        line.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(8, heading, line);
        box.getChildren().add(Kept.scope("buy", () -> bestBuy(next)));
        return box;
    }

    /**
     * Whether every one of the best N's segments is wide enough for its number on a bar `width` px across: all are numbered or none is, and the
     * key says "the best N" either way, so a bar is never half numbered and a number is never squeezed.
     */
    boolean bestNumbered(Next next, double scale, double width) {
        if (!(scale > 0)) return false;
        for (LandParcel p : nextShelf(next)) if (LandmassView.roomSqFt(p) / scale * width < NUMBER_FITS) return false;
        return true;
    }

    /** One of the ground card's muted lines (the relief, the office's classes, an island's warning), a gap above it. */
    private Label groundLine(String words, String tone) {
        Label l = PanelPieces.note(words, tone);
        Pieces.vMargin(l, new javafx.geometry.Insets(3, 0, 0, 0));
        return l;
    }

    /**
     * THE GROUND in the panel, one card: the ground free and what it holds, what the best N would leave, the relief's lines and the islands' warnings,
     * then the bar at the card's width - the free ground solid, the best N as ghosts, numbered when they all fit - its tick named under it, its scale
     * and its key.
     */
    VBox panelGround(Next next) {
        String[] f = groundFigures(next);
        Label big = Kept.label(f[0]);
        big.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        big.setWrapText(true);
        VBox words = Kept.column(1, big);
        if (!f[1].isEmpty()) words.getChildren().add(Kept.scope("room", () -> PanelPieces.note(f[1], Palette.TEXT_MUTED)));
        if (!f[2].isEmpty()) {
            Kept.scope("after", () -> {
                Label after = Kept.label(f[2]);
                after.setStyle(Palette.figure(Palette.SIZE_HEADING, Palette.BUILDING));
                after.setWrapText(true);
                after.setMinHeight(Region.USE_PREF_SIZE);
                Pieces.vMargin(after, new javafx.geometry.Insets(4, 0, 0, 0));
                words.getChildren().addAll(after, PanelPieces.note(f[3], Palette.TEXT_MUTED));
            });
        }
        List<String> relieved = new ArrayList<>(reliefLines());
        relieved.addAll(officeLines());
        Kept.scope("relief", () -> { for (String line : relieved) words.getChildren().add(groundLine(line, Palette.TEXT_MUTED)); });
        Kept.scope("islands", () -> {
            for (String line : LandmassView.unlinkedLines(ui.game.getLandManager())) words.getChildren().add(groundLine(line, Palette.WARN));
        });

        double scale = groundScale(next);
        List<LandParcel> best = nextShelf(next);
        boolean numbered = bestNumbered(next, scale, PanelPieces.CARD_WIDE);
        SegmentBar bar = segmentBar(groundSegments(next, i -> () -> {
            if (i < best.size()) picked(best.get(i).getSide(), best.get(i).getPlace());
        }, numbered), scale, groundTicks(), PanelPieces.CARD_WIDE, 18, Palette.SIZE_LABEL);
        if (Double.isFinite(freeBeforeBuying)) bar.animateFirst(freeBeforeBuying, 300);

        Label zero = Kept.label("0");
        zero.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Label end = Kept.label(LandManager.areaWords(scale));
        end.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        Region spread = Kept.region();
        HBox.setHgrow(spread, Priority.ALWAYS);
        HBox ends = Kept.row(0, zero, spread, end);
        ends.setAlignment(Pos.CENTER_LEFT);

        javafx.scene.layout.FlowPane key = Kept.flow(Palette.GAP_LOOSE, 4);
        List<javafx.scene.Node> swatches = new ArrayList<>();
        swatches.add(Kept.scope("free now", () -> keySwatch(Palette.BUILDING, "free now", false, Palette.SIZE_LABEL)));
        if (ui.game.getLandManager().getUnlinkedFreeSqFt() > 0) swatches.add(Kept.scope("unlinked", () -> ghostSwatch(Palette.WARN, LandmassView.SEGMENT_KEY)));
        if (!next.ids().isEmpty()) {
            swatches.add(Kept.scope("best", () -> ghostSwatch(Palette.BUILDING_LIGHT, bestKey(next))));
            boolean ore = false;
            for (LandParcel p : best) ore |= p.hasIron();
            if (ore) swatches.add(Kept.scope("ore", () -> keySwatch(Palette.ORE, "ore under it", false, Palette.SIZE_LABEL)));
        }
        Kept.set(key.getChildren(), swatches);
        return ServicesScreen.card(words, bar, ends, key);
    }

    /** The ground bar's key for the best N: the offer, or "the best 5, cheapest dry ground first" (both forms'). */
    String bestKey(Next next) {
        return next.n() == 1 ? "the best offer" : "the best " + next.n() + ", cheapest dry ground first";
    }

    /** The strip's figures the figures row does not hold - who waits for ground, what the world asks, what investors pay - each with its note. */
    List<PanelPieces.Figure> panelStrip() {
        Cell[] cells = strip();
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (int i = 1; i < cells.length; i++) out.add(PanelPieces.Figure.of(cells[i].label(), cells[i].value(), cells[i].tone(), cells[i].note()));
        return out;
    }

    /** Whether the city owns no ore and no oil: its card would say only "none". */
    boolean oreEmpty() {
        for (OreView.Ore o : OreView.ores(ui.game)) if (o.deposits() > 0) return false;
        return ui.game.getCityLand().totalSites(Resource.OIL) == 0;
    }

    /**
     * WHAT THE GROUND IS WORTH in the panel: the Margin and On-top cards as the wide page's, one under the other, and the Ore and Waiting cards
     * as well - or, with no ore or oil owned and no sector waiting, one line each in place of a card of zeros.
     */
    VBox panelWorth() {
        VBox box = Kept.column(PanelPieces.GAP, PanelPieces.heading("WHAT THE GROUND IS WORTH", null, "to the city, today"));
        box.getChildren().add(Kept.scope("margin", this::marginCard));
        box.getChildren().add(Kept.scope("on top", this::onTopCard));
        if (oreEmpty()) box.getChildren().add(Kept.scope("ore none", () -> PanelPieces.nothing("Ore and oil: none owned")));
        else box.getChildren().add(Kept.scope("ore", this::oreCard));
        if (waitingNames().isEmpty()) box.getChildren().add(Kept.scope("waiting none", () -> PanelPieces.nothing("Waiting on ground: every sector has room to build")));
        else box.getChildren().add(Kept.scope("waiting", this::waitingCard));
        return box;
    }

    /** The city's ground by landmass in the panel: a card each - its name and dry ground, then its free ground, its ports and whether it is linked - or null for a city on one. */
    VBox panelLandmasses() {
        LandManager land = ui.game.getLandManager();
        if (!LandmassView.shown(land.getLandmasses())) return null;
        VBox box = Kept.column(6, PanelPieces.heading(LandmassView.TABLE_TITLE, null, LandmassView.TABLE_HINT));
        for (LandmassView.Line l : LandmassView.rows(land, id -> BuildAdvice.islandLink(ui.game, id))) {
            box.getChildren().add(Kept.scope(l.id(), () -> {
                VBox card = ServicesScreen.card(PanelPieces.lead(l.name(), l.dry() + " dry", null),
                        PanelPieces.line("Free", l.free(), toneColour(l.freeTone()), false),
                        PanelPieces.line("Ports", l.ports(), Palette.TEXT_LABEL, false),
                        PanelPieces.line("Linked", l.linked(), toneColour(l.linkedTone()), false));
                Kept.tip(card, l.tip(), 400);
                return card;
            }));
        }
        return box;
    }

    /** The details' fold in the panel: "details ▸", and open the world's price of ground over the city's life as a chart at the card's width, with what the city has paid. */
    VBox panelDetails() {
        VBox box = Kept.column(6, detailsToggle());
        if (!detailsOpen) return box;
        Kept.scope("open", () -> {
            HistorySave h = ui.game.getHistorySave();
            VBox[] chart = new VBox[1];
            StatementView.in(StatementView.PANEL_TABLE, () -> chart[0] = trendChart(h.getMonth(),
                    new String[] { "The world's price of ground" },
                    new double[][] { h.aligned("landPrice") },
                    new String[] { Palette.BUILDING },
                    v -> dollars(v) + "/m²"));
            box.getChildren().add(ServicesScreen.card(PanelPieces.heading("THE WORLD'S PRICE OF GROUND", DETAILS_INFO, null), chart[0],
                    PanelPieces.note(spentLine(), Palette.TEXT_BODY)));
        });
        return box;
    }

    /* ----------------------------- THE HERO ROW (0.7.61) -----------------------------
     *
     * The map at the left, 600 x 400 (MapView: a click on it picks a side, or
     * an offer, and Expand lays it over the window), and at the right, in
     * what the content area leaves at 1,389 x 868 (CITY_PANEL, 657 px), THE
     * CITY's two lines, the sides as chips and the chosen side's six places
     * as ROW_H rows (ten lanes until 0.7.67): hovering one lights its offer
     * on the map, a click picks it, Buy buys it - or, short, Fund opens the
     * funding page sized to it, as a card's Buy did.
     *
     * WHAT A ROW STOPPED SAYING: the 0.7.26 card's value bar against the
     * going rate and its words ("44% under the going rate"). Rows of 28 px
     * have no room for them; the price a dry km2 in its own column is the
     * same comparison read down a side, and BEST VALUE marks the best of all
     * twenty-four.
     * ---------------------------------------------------------------------------------- */

    /** The map's width and the hero row's height (spec-land 2.8). */
    static final double MAP_W = MapView.SMALL_W, HERO_H = MapView.SMALL_H;

    /** The gap between the map and THE CITY... */
    static final double HERO_GAP = 16;

    /** ...and THE CITY's width: what the content area's 1,273 px leave at 1,389 x 868 (spec-land 2.8's 657). */
    static final double CITY_PANEL = 657;

    /** A row's height: 32 px (28 in spec-land 2.8 until a short row had a second line under its price, UX9), six of them, their heads and THE CITY's inside HERO_H. */
    static final double ROW_H = 32;

    /**
     * The rows' columns, in pixels: the place (#), size, ground and water, deposits, price, a dry km2, tag, button - with the gaps,
     * CITY_PANEL. The price's holds "short " and the dearest figure under it (a sign of Currency.MAX_SIGN_LENGTH, 14 characters of
     * the 10 px mono, 84 px) and the dry km2's NO_DRY (78 px): the ground bar's column paid for both (UX9's review).
     */
    static final double[] ROW_COLUMNS = { 24, 74, 56, 158, 90, 80, 76, 58 };

    /** The gap between a row's columns. */
    static final double ROW_GAP = 4;

    /** The rows' column names. */
    static final String[] ROW_HEADS = { "#", "size", "ground", "deposits", "price", "a dry km²", "", "" };

    HBox hero() {
        ensureMap();
        map.refresh(side, place);
        VBox city = cityPanel();
        city.setPrefWidth(CITY_PANEL);
        city.setMinWidth(0);
        HBox.setHgrow(city, Priority.ALWAYS);
        // Kept (KP2): the map is the screen's own, made once; the row holds that same node on every draw.
        HBox row = Kept.row(HERO_GAP, map.smallNode(), city);
        row.setAlignment(Pos.TOP_LEFT);
        row.setMinHeight(HERO_H);
        return row;
    }

    /**
     * The map, made the first time it is asked for. showLandMenu() asks before the kept draw begins, and a
     * caller that draws the office itself (KeptBench) must too: MapView's constructor makes an icon through
     * Pieces, and inside a draw that icon's nodes would come out of the hero scope's pool.
     */
    void ensureMap() {
        if (map == null) map = new MapView(ui, this::picked, this::showLandMenu);
    }

    /** The map, made if it is not yet: the frame's ground (UX2; Frame) and the office's hero are the one MapView. Asked outside a draw, as ensureMap(). */
    MapView mapView() {
        ensureMap();
        return map;
    }

    /** The office is off the screen (UserInterface.clearMenu()): no offer stays lit for a row the pointer was on as its page was torn down, whose exit nobody hears. */
    void officeLeft() {
        if (map != null) map.light(-1, -1);
    }

    /** The map over the window on a box of plots (0.7.134: the minimap's click, UserInterface.openMapOn()), once the office is drawn. */
    void expandMapOn(MiniMapFrame.Box box) {
        if (map != null) map.expandOn(box);
    }

    /** A replay's quick step swapped the city's map (TR1, ReplayMode): the office's map, small or over the window, draws it. */
    void replayMapChanged() {
        if (map != null) map.replayChanged();
    }

    /** The map picked a side, and an offer's place on it (-1 for none): its rows, the offer's lit. */
    void picked(int side, int place) {
        this.side = side;
        this.place = place;
        showLandMenu();
    }

    /** THE CITY, its sides, and the chosen side's offers. */
    VBox cityPanel() {
        Label title = Kept.label("THE CITY");
        title.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label size = Kept.label(cityLine());
        size.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        Label world = Kept.label(worldLine());
        world.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox head = Kept.column(1, title, size, world);
        // The month moved the rate: a row's price in local money pops, as a card's did (0.7.26).
        boolean turned = shownMonth >= 0 && shownMonth != ui.game.getMonth() && ui.game.getForeignAccounts().getRate() != shownRate
                && !ui.game.isLandPaidFromVault();
        // Kept (KP2): the sides and the places are a scope each; a place is a scope of its own inside (rowsNode()).
        VBox panel = Kept.column(6, head, Kept.scope("sides", this::sideChipsNode),
                Kept.scope("places", () -> rowsNode(sideRows(side), turned)));
        panel.setMaxHeight(HERO_H);
        return panel;
    }

    /** The four sides as Pieces' chips, each its cheapest dry ground a km2 after its name - and its count when it lists fewer than six - and BEST VALUE on the best's side. */
    javafx.scene.layout.FlowPane sideChipsNode() {
        List<SideChip> chips = sideChips();
        String[] labels = new String[chips.size()];
        String current = null;
        for (int i = 0; i < labels.length; i++) {
            labels[i] = chips.get(i).label();
            if (chips.get(i).side() == side) current = labels[i];
        }
        // Kept (KP2): a scope a side chip's graphic, by its side (0 to 3), so BEST VALUE moving from one chip to
        // another takes its tag and nothing else with it; handed to chipStrip, which puts it where the chip is
        // made, so a kept chip is not stripped of it and given it back every draw.
        javafx.scene.Node[] graphics = new javafx.scene.Node[chips.size()];
        for (int i = 0; i < graphics.length; i++) {
            SideChip c = chips.get(i);
            graphics[i] = Kept.scope(c.side(), () -> {
                Label best = Kept.label(c.best());
                best.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, c.side() == side ? Palette.TEXT_HEAD : Palette.TEXT_MUTED));
                HBox g = Kept.row(5, best);
                g.setAlignment(Pos.CENTER_LEFT);
                if (c.bestValue()) g.getChildren().add(tag10("BEST VALUE", Palette.GOOD));
                return g;
            });
        }
        javafx.scene.layout.FlowPane strip = chipStrip(labels, graphics, 7, current, Palette.SIZE_LABEL, label -> {
            for (SideChip c : chips) if (c.label().equals(label)) side = c.side();
            place = -1;
            showLandMenu();
        });
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPrefWrapLength(CITY_PANEL);
        for (int i = 0; i < chips.size() && i < strip.getChildren().size(); i++) {
            if (!(strip.getChildren().get(i) instanceof Button b)) continue;
            b.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
            Kept.tip(b, chips.get(i).tip(), 250);
        }
        return strip;
    }

    /** The rows: the column names, then the side's six places, 1 to 6; `turned`, their local prices pop. */
    VBox rowsNode(List<Row> rows, boolean turned) {
        HBox heads = Kept.scope("heads", () -> {
            HBox h = Kept.row(ROW_GAP);
            for (int c = 0; c < ROW_HEADS.length; c++) {
                h.getChildren().add(column(gridCell(ROW_HEADS[c], Palette.TEXT_LABEL, Palette.SIZE_LABEL, c != 2 && c != 3), c));
            }
            h.setStyle("-fx-padding: 0 6 1 6;");
            return h;
        });
        VBox box = Kept.column(0, heads);
        // Kept (KP2): a scope a place, by its offer's id - or, a place waiting for room, by its number.
        for (Row r : rows) {
            box.getChildren().add(Kept.scope(r.parcel() != null ? (Object) r.parcel().getId() : "empty " + r.place(),
                    () -> rowNode(r, turned)));
        }
        return box;
    }

    /** A cell held to its column's width. */
    private static Region column(Region cell, int c) {
        cell.setMinWidth(ROW_COLUMNS[c]);
        cell.setPrefWidth(ROW_COLUMNS[c]);
        cell.setMaxWidth(ROW_COLUMNS[c]);
        return cell;
    }

    /** One offer's row: hover lights it on the map, a click picks it, its button buys it or opens the funding page; a place waiting for room, its muted line. */
    HBox rowNode(Row r, boolean turned) {
        LandParcel p = r.parcel();
        if (p == null) return emptyRowNode(r);
        boolean picked = p.getPlace() == place && p.getSide() == side;
        // Kept (KP2): the ground bar's parts, the deposits and the tag are a scope each, so a row whose ground
        // has one more part, or no tag, does not slide its other nodes onto each other's.
        HBox bar = Kept.scope("ground", () -> groundBar(r, ROW_COLUMNS[2] - 6));
        HBox deposits = depositsNode(r);
        Region tagCell = Kept.scope("tag", () -> r.tag() == null ? Kept.region() : tag10(r.tag().text(), r.tag().colour()));
        HBox tagBox = Kept.row(0, tagCell);
        tagBox.setAlignment(Pos.CENTER_LEFT);
        Button buy = buyPill(r, false);
        // A price red for want of money says by how much, in the column (UX9): the reason is on the row, not behind the button.
        Label price = gridCell(r.price(), r.priceTone(), Palette.SIZE_BODY, true);
        if (turned) UserInterface.popPip(price);
        Label priceGap = Kept.label(r.gap());
        priceGap.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, r.priceTone().equals(Palette.BAD) ? Palette.BAD : Palette.WARN));
        VBox priceBox = Kept.column(0, price, priceGap);
        priceBox.setAlignment(Pos.CENTER_RIGHT);
        Pieces.showIf(priceGap, !r.gap().isEmpty());
        Label sizeCell = gridCell(r.km2(), Palette.TEXT_HEAD, Palette.SIZE_BODY, true);
        HistoryScreen.tip(sizeCell, r.sizeTip());
        HBox barCell = Kept.row(0, bar);
        barCell.setAlignment(Pos.CENTER_LEFT);
        HBox row = Kept.row(ROW_GAP,
                column(gridCell(r.place(), Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), 0),
                column(sizeCell, 1),
                column(barCell, 2),
                column(deposits, 3),
                column(priceBox, 4),
                column(gridCell(r.perKm2(), Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), 5),
                column(tagBox, 6),
                column(buy, 7));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(ROW_H);
        row.setPrefHeight(ROW_H);
        row.setMaxHeight(ROW_H);
        String rest = "-fx-padding: 0 6 0 6; -fx-background-radius: 4;"
                + (picked ? " -fx-background-color: " + Palette.RAISED + "; -fx-border-color: " + Palette.BUILDING
                        + "; -fx-border-width: 0 0 0 2;" : "");
        String rested = rest + " -fx-cursor: hand;";
        String lit = rest + " -fx-cursor: hand; -fx-background-color: " + Palette.CONTROL + ";";
        // Kept (KP2, rule 6): a row under a still pointer stays hovered across a draw and is not entered again.
        row.setStyle(row.isHover() ? lit : rested);
        Kept.give(row.onMouseEnteredProperty(), e -> {
            row.setStyle(lit);
            map.light(p.getSide(), p.getPlace());
        });
        Kept.give(row.onMouseExitedProperty(), e -> {
            row.setStyle(rested);
            map.light(-1, -1);
        });
        Kept.give(row.onMouseClickedProperty(), e -> {
            place = p.getPlace();
            showLandMenu();
        });
        Kept.tip(row, r.tip(), 400);
        return row;
    }

    /** An offer's ground as a bar of its dry, fresh and sea shares at their colours, `width` px across (a row's, in either form). */
    HBox groundBar(Row r, double width) {
        HBox b = Kept.row(0);
        double[] shares = { r.dry(), r.fresh(), r.sea() };
        int[] ground = { TileRaster.GROUND[World.GRASS], TileRaster.GROUND[World.FRESH], TileRaster.GROUND[World.SALT] };
        for (int k = 0; k < 3; k++) {
            if (!(shares[k] > 0)) continue;
            Region part = Kept.region();
            double w = Math.max(1, shares[k] * width);
            part.setMinSize(w, 8);
            Pieces.prefSize(part, w, 8);
            part.setMaxSize(w, 8);
            part.setStyle("-fx-background-color: " + MapView.css(ground[k]) + ";");
            b.getChildren().add(part);
        }
        b.setAlignment(Pos.CENTER_LEFT);
        b.setMaxHeight(8);
        int[] whole = wholePercents(r.dry(), r.fresh(), r.sea());
        HistoryScreen.tip(b, "dry " + whole[0] + "% · fresh water " + whole[1] + "% · sea " + whole[2] + "%");
        return b;
    }

    /** A row's deposits: each its colour's dot and its sites and tonnes at 10 px, and "+N" for the rest. */
    HBox depositsNode(Row r) {
        HBox deposits = Kept.row(6);
        deposits.setAlignment(Pos.CENTER_LEFT);
        for (DepositWords d : r.deposits()) {
            deposits.getChildren().add(Kept.scope(d.colour(), () -> {
                Region dot = Kept.region();
                dot.setMinSize(8, 8);
                dot.setMaxSize(8, 8);
                dot.setStyle("-fx-background-color: " + d.colour() + "; -fx-background-radius: 4; -fx-border-color: #0b1118;"
                        + " -fx-border-radius: 4; -fx-border-width: 1;");
                Label words = Kept.label(d.words());
                words.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.TEXT_BODY));
                HBox one = Kept.row(3, dot, words);
                one.setAlignment(Pos.CENTER_LEFT);
                HistoryScreen.tip(one, d.tip());
                return one;
            }));
        }
        if (!r.more().isEmpty()) {
            deposits.getChildren().add(Kept.scope("more", () -> gridCell(r.more(), Palette.TEXT_MUTED, Palette.SIZE_LABEL, false)));
        }
        return deposits;
    }

    /** A tag at 10 px: Pieces.tag() is 9.5 (UX9: no type under 10 on the office's pages). */
    static Label tag10(String text, String colour) {
        Label l = Kept.label(text);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, colour) + " -fx-padding: 1 7 1 7; -fx-border-color: " + colour
                + "; -fx-border-radius: 9; -fx-background-radius: 9; -fx-background-color: " + colour + "1f;");
        l.setMinWidth(Region.USE_PREF_SIZE);
        return l;
    }

    /**
     * The row's one action, a pill in the building pink (UX9): "Buy" filled; where the money is short the same pill outlined, "Fund it ›",
     * its reason - "short D$5.2M" - on the row; its press buys the offer or opens the funding page sized to it. `roomy` is the panel's,
     * wider and taller than the wide row's.
     */
    Button buyPill(Row r, boolean roomy) {
        Button buy = Kept.of(Button.class, Button::new);
        buy.setText(r.button());
        String colour = Palette.BUILDING;
        buy.setStyle(Palette.strong(Palette.SIZE_LABEL, r.funding() ? colour : Palette.ON_FILL)
                + " -fx-background-color: " + (r.funding() ? "transparent" : colour) + "; -fx-border-color: " + colour + ";"
                + " -fx-border-radius: 12; -fx-background-radius: 12; -fx-padding: " + (roomy ? "3 14 3 14" : "2 0 2 0") + "; -fx-cursor: hand;");
        buy.setMaxWidth(roomy ? Region.USE_PREF_SIZE : Double.MAX_VALUE);
        buy.setMinWidth(Region.USE_PREF_SIZE);
        List<Integer> just = List.of(r.parcel().getId());
        Kept.give(buy.onActionProperty(), e -> buyOrFund(just));
        // The press is the button's: the row under it does not pick its offer over the page the button opened.
        Kept.give(buy.onMouseClickedProperty(), javafx.event.Event::consume);
        Kept.tip(buy, r.buttonTip(), 250);
        return buy;
    }

    /** A place waiting for room (spec-grid 2.5): its number, then EMPTY_PLACE across the rest of the row, muted. */
    HBox emptyRowNode(Row r) {
        Label words = Kept.label(EMPTY_PLACE);
        words.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        HBox row = Kept.row(ROW_GAP, column(gridCell(r.place(), Palette.TEXT_MUTED, Palette.SIZE_LABEL, true), 0), words);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(ROW_H);
        row.setPrefHeight(ROW_H);
        row.setMaxHeight(ROW_H);
        row.setStyle("-fx-padding: 0 6 0 6;");
        HistoryScreen.tip(row, r.tip());
        return row;
    }

    /* ----------------------------- WHAT THE GROUND IS WORTH ----------------------------- */

    /** The four cards, a quarter of the page each. */
    javafx.scene.layout.GridPane worthCards() {
        javafx.scene.layout.GridPane grid = equalColumns(4, TILE_GAP);
        // Kept (KP2): a card is a scope, so a line that appears on one does not slide the others' nodes.
        grid.add(Kept.scope("margin", this::marginCard), 0, 0);
        grid.add(Kept.scope("on top", this::onTopCard), 1, 0);
        grid.add(Kept.scope("ore", this::oreCard), 2, 0);
        Region waiting = Kept.scope("waiting", this::waitingCard);
        waitingCard = waiting;
        grid.add(waiting, 3, 0);
        return grid;
    }

    /** A worth card's frame: its icon square, its name and its (i), then what it says. */
    VBox worthCard(String svg, String colour, String name, String info, javafx.scene.Node... body) {
        return worthCardIn(card -> WORTH_CARD + Palette.EDGE + ";", svg, colour, name, info, body);
    }

    /** ...in the style `style` gives once the card is made (KP2b: the ore card's, a door's look, chosen from its hover): written once, not written plain and then again. */
    VBox worthCardIn(java.util.function.Function<VBox, String> style, String svg, String colour, String name, String info,
                     javafx.scene.Node... body) {
        Label title = Kept.label(name);
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox top = Kept.row(8, iconSquare(svg, colour, 28, 15), title, gap, infoButton(info, false));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox card = Kept.column(8, top);
        card.getChildren().addAll(body);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setMinHeight(140);
        card.setStyle(style.apply(card));
        return card;
    }

    /** A worth card's style, its edge's colour last. */
    private static final String WORTH_CARD = "-fx-padding: 10 12 10 12; -fx-background-color: " + Palette.RAISED + ";"
            + " -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: ";

    /** One labelled bar on a worth card: its name and figure on a line, the bar under them. */
    VBox namedBar(BarWords w) {
        Label name = Kept.label(w.name());
        name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        name.setWrapText(true);
        name.setMinWidth(0);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label figure = Kept.label(w.figure());
        figure.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        figure.setMinWidth(Region.USE_PREF_SIZE);
        HBox line = Kept.row(6, name, gap, figure);
        line.setAlignment(Pos.CENTER_LEFT);
        return Kept.column(2, line, segmentBar(List.of(Segment.of(w.share(), w.colour())), 1, null, 0, 6));
    }

    VBox marginCard() {
        Margin m = margin();
        Label chip = Kept.label(m.chip());
        chip.setStyle(Palette.figure(Palette.SIZE_BODY, m.chipTone()) + " -fx-padding: 1 8 1 8;"
                + " -fx-border-color: " + m.chipTone() + "; -fx-border-radius: 9; -fx-background-radius: 9;"
                + " -fx-background-color: " + m.chipTone() + "1f;");
        chip.setMinWidth(Region.USE_PREF_SIZE);
        Label margin = Kept.label("margin");
        margin.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        HBox chipLine = Kept.row(6, margin, chip);
        chipLine.setAlignment(Pos.CENTER_LEFT);
        Label last = Kept.label(m.lastMonth());
        last.setWrapText(true);
        last.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        // The world's price in its parts, under its bar (0.7.55), in the
        // On-top card's caption style.
        Label parts = Kept.label(m.parts());
        parts.setWrapText(true);
        parts.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return worthCard(Icons.COIN, Palette.MONEY, "Margin", m.info(),
                Kept.column(2, namedBar(m.world()), parts), namedBar(m.investors()), chipLine, last);
    }

    VBox onTopCard() {
        List<javafx.scene.Node> body = new ArrayList<>();
        for (OnTop t : onTop()) {
            // Kept (KP2): a scope a building, by its name ("House", the Bakery's).
            body.add(Kept.scope(t.name(), () -> {
                Label name = Kept.label(t.name());
                name.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
                Region gap = Kept.region();
                HBox.setHgrow(gap, Priority.ALWAYS);
                Label share = Kept.label(t.share());
                share.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.TEXT_HEAD));
                share.setMinWidth(Region.USE_PREF_SIZE);
                HBox line = Kept.row(6, name, gap, share);
                line.setAlignment(Pos.CENTER_LEFT);
                SegmentBar bar = segmentBar(List.of(
                        new Segment(t.ground(), Palette.BUILDING, false, null, null, "the ground", null),
                        new Segment(t.build(), Palette.CONTROL_EDGE, false, null, null, "the build", null)), 0, null, 0, 6);
                Label words = Kept.label(t.words());
                words.setWrapText(true);
                words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
                return Kept.column(2, line, bar, words);
            }));
        }
        body.add(Kept.scope("key", () -> Kept.row(Palette.GAP_LOOSE, keySwatch(Palette.BUILDING, "ground"), keySwatch(Palette.CONTROL_EDGE, "build"))));
        return worthCard(Icons.HOMES, Palette.BUILDING, "On top of the build", ON_TOP_INFO,
                body.toArray(new javafx.scene.Node[0]));
    }

    VBox oreCard() {
        Ore o = ore();
        Label deposits = Kept.label(o.deposits());
        deposits.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
        deposits.setMinWidth(Region.USE_PREF_SIZE);
        HBox top = Kept.row(8, deposits);
        top.setAlignment(Pos.CENTER_LEFT);
        // Kept (KP2): the "+N deposits" tag and the warning come and go, each in a scope of its own.
        Label popped = null;
        if (o.popped() != null) {
            popped = Kept.scope("popped", () -> tag(o.popped(), Palette.ORE));
            top.getChildren().add(popped);
        }
        Label tonnes = Kept.label(o.tonnes());
        tonnes.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        Label mines = Kept.label(o.mines());
        mines.setWrapText(true);
        mines.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        Label oil = Kept.label(o.oil());
        oil.setWrapText(true);
        oil.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        String rested = WORTH_CARD + Palette.EDGE + "; -fx-cursor: hand;";
        String lit = WORTH_CARD + Palette.ACCENT + "; -fx-cursor: hand;";
        // Kept (KP2, rule 6): a card under a still pointer stays hovered across a draw and is not entered again; its look is chosen from
        // isHover() where the card is made (KP2b), so its style is written once.
        VBox card = worthCardIn(c -> c.isHover() ? lit : rested, Icons.ORE, Palette.ORE, "Ore and oil", ORE_INFO, top, tonnes, mines);
        if (o.undug()) {
            card.getChildren().add(Kept.scope("undug", () -> {
                Label undug = Kept.label("ore that nothing is digging");
                undug.setWrapText(true);
                undug.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.WARN));
                return undug;
            }));
        }
        // ...then the other ores the city's ground holds (I13-L), a scope each by its name, and the oil last.
        for (OreLine line : otherOres()) card.getChildren().add(Kept.scope(line.name(), () -> oreBlock(line)));
        card.getChildren().add(oil);
        Kept.give(card.onMouseEnteredProperty(), e -> card.setStyle(lit));
        Kept.give(card.onMouseExitedProperty(), e -> card.setStyle(rested));
        Kept.tip(card, "Mines are built under Build › Industry. Click to go there.", 300);
        Kept.give(card.onMouseClickedProperty(), e -> ui.buildScreen.openCategory(BuildAdvice.INDUSTRY));
        if (popped != null) UserInterface.popPip(popped);
        return card;
    }

    /** One of the other ores on the Ore card (I13-L): its figures in two lines, a warning where nothing is digging it, and a click to the industry that digs it. */
    VBox oreBlock(OreLine l) {
        Label head = Kept.label(l.name() + ": " + l.deposits() + ", " + l.tonnes());
        head.setWrapText(true);
        head.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        Label mines = Kept.label(l.mines());
        mines.setWrapText(true);
        mines.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        VBox box = Kept.column(2, head, mines);
        if (l.undug()) {
            Label undug = Kept.label(l.undugWords());
            undug.setWrapText(true);
            undug.setStyle(Palette.words(Palette.SIZE_LABEL, l.industry() != null ? Palette.WARN : Palette.TEXT_MUTED));
            box.getChildren().add(undug);
        }
        box.setStyle("-fx-padding: 4 0 0 0;" + (l.industry() != null ? " -fx-cursor: hand;" : ""));
        Kept.tip(box, l.industry() != null ? l.industry().label() + " digs it. Click for its page."
                : "No industry digs " + l.name().toLowerCase(java.util.Locale.ROOT) + " yet.", 300);
        if (l.industry() != null) {
            Sector industry = l.industry();
            Kept.give(box.onMouseClickedProperty(), e -> {
                e.consume();
                ui.sectorScreen.openSectorBooks(industry, SectorScreen.SECTOR_PAGES[0]);
            });
        }
        return box;
    }

    VBox waitingCard() {
        List<String> keys = new ArrayList<>(ui.game.getLandBlockedSectors());
        List<String> names = waitingNames();
        boolean none = keys.isEmpty();
        List<javafx.scene.Node> body = new ArrayList<>();
        if (none) {
            body.add(Kept.scope("none", () -> {
                Label words = Kept.label("every sector has room to build");
                words.setWrapText(true);
                words.setMinWidth(0);
                words.setStyle(Palette.words(12, Palette.TEXT_HEAD));
                HBox.setHgrow(words, Priority.ALWAYS);
                HBox row = Kept.row(10, ring(1, Palette.GOOD, 40, 4, null, 0), words);
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            }));
        } else {
            for (int i = 0; i < keys.size(); i++) {
                String key = keys.get(i);
                String name = names.get(i);
                // Kept (KP2): a scope a sector, by its key.
                body.add(Kept.scope(key, () -> {
                    Label row = Kept.label(name + "  ›");
                    row.setWrapText(true);
                    row.setStyle(Palette.words(Palette.SIZE_BODY, waitingTone()) + " -fx-cursor: hand;");
                    String word = Formats.INSTANCE.read(ui.game.getLastInvestment(key));
                    Kept.tip(row, (word == null || word.isEmpty() ? "No word recorded" : word)
                            + "\nClick for its investors.", 250);
                    Sector sector = ui.game.getSectors().byKey(key);
                    if (sector != null) Kept.give(row.onMouseClickedProperty(), e -> ui.sectorScreen.openSectorBooks(sector, "Investors"));
                    return row;
                }));
            }
        }
        return worthCard(Icons.ALERT, none ? Palette.TEXT_MUTED : waitingTone(), "Waiting on ground", WAITING_INFO,
                body.toArray(new javafx.scene.Node[0]));
    }

    /* ----------------------------- details ----------------------------- */

    /** The fold's words, "details ▸" or "details ▾": a click opens and closes what is under it, in either form. */
    private Label detailsToggle() {
        Label toggle = Kept.label("details " + (detailsOpen ? Statement.OPENED : Statement.CLOSED));
        toggle.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.ACCENT) + " -fx-cursor: hand;");
        Kept.give(toggle.onMouseClickedProperty(), e -> { detailsOpen = !detailsOpen; showLandMenu(); });
        return toggle;
    }

    /** "details ▸": the world's price of ground over the city's life, and what the city has paid for it. */
    VBox details() {
        VBox box = Kept.column(4, detailsToggle());
        if (!detailsOpen) return box;
        // Kept (KP2): what the fold opens is a scope of its own, so closing it lets its nodes go and nothing else moves.
        Kept.scope("open", () -> {
            HistorySave h = ui.game.getHistorySave();
            box.getChildren().add(sectionHead("THE WORLD'S PRICE OF GROUND", DETAILS_INFO, null));
            box.getChildren().add(trendChart(h.getMonth(),
                    new String[] { "The world's price of ground" },
                    new double[][] { h.aligned("landPrice") },
                    new String[] { Palette.BUILDING },
                    v -> dollars(v) + "/m²"));
            Label spent = Kept.label(spentLine());
            spent.setWrapText(true);
            spent.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
            box.getChildren().add(spent);
        });
        return box;
    }

    /* =====================================================================
       WHEN THE CITY IS SHORT (0.7.13), the land office's own page since 0.7.26

       Jerus: "if you are on buy by converting and you dont have enough, you
       can stilll click buy, just the popup to issue debt appears, but if you
       are in buy with reserves, and click buy, then pop up to issue foreign
       debt should appear (aka the short or the 20y, like with buildings)".
       Sized to the gap in the money the toggle pays in - every figure the
       model's (Game, WHEN THE CITY IS SHORT, AND SEVERAL AT ONCE):
         - converting, the build screen's two offers in local money:
           Game.BUILD_BOND_YEARS' bond and Game.BUILD_NOTE_MONTHS' note;
         - from the vault, the same two terms in dollars on the world's
           curve, issued abroad and held in reserve, and, when the cash
           covers it, the vault's dollars with the rest converted: a choice,
           never the default. With the window abroad shut, it says why and
           offers what remains.
       Cancel leaves everything as it was. Either offer books exactly the
       quote on its card and then buys the plots.

       IN THE OFFICE'S FRAME (0.7.26): "Land office › Funding", the rail's
       Land office lit (it lit nothing), a card with the price against what
       the city holds as a bar, and the offers as cards side by side
       (Pieces.offerCard()) - the bond first, then the note, the build page's
       order and reasoning - with every line each offer had. A redraw (a month
       landing) that finds nothing needs funding any more goes back to the
       office rather than quoting a loan of nothing.
       ===================================================================== */

    /** What the funding page's card says: the price, what is held, the gap in money, and the bar's two parts. */
    record Funding(String priceLine, String heldWords, String gapMoney, double held, double gap) { }

    Funding funding(List<Integer> ids) {
        Game g = ui.game;
        String what = plots(ids.size());
        String s = ids.size() == 1 ? "s" : "";
        if (!g.isLandPaidFromVault()) {
            double gap = g.landCashGap(ids);
            double cash = g.getCash();
            return new Funding(
                    String.format("%s cost%s %s at today's rate", what, s, paid(g.landPriceLocal(ids), ids.size())),
                    "the treasury holds " + money(cash),
                    money(gap),
                    Math.max(0, Math.min(cash, g.landPriceLocal(ids))), gap);
        }
        double gapUsd = g.landVaultGapUsd(ids);
        double vault = g.getForeignAccounts().getReservesUsd();
        return new Funding(
                String.format("%s cost%s %s", what, s, usdPaid(g.landPriceUsd(ids), ids.size())),
                "the vault holds " + usd(vault),
                usd(gapUsd),
                Math.max(0, Math.min(vault, g.landPriceUsd(ids))), gapUsd);
    }

    /** The dollar offers' (i), the 0.7.13 note word for word. */
    static final String ABROAD_INFO = "Issued abroad; the dollars are in reserve, and the "
            + "vault pays for the land. On the world's curve at each term: a dollar owed is "
            + "owed in dollars, whatever the currency does.";

    /**
     * One loan on the funding page, worded - what Pieces.offerCard() draws: its name, its (i), its quote, the rate's words and colour, its ending, its button (a Pieces.Press since 0.7.34: the purchase, and the paper under it) and what the button does, and how its figures are written.
     * `way` and `term` (UX16) are the cash path's paper and the term its card is quoted at, so the page keeps the card by its way and its dropdown names the term; null and 0 for a dollar loan, which has no dropdown.
     */
    record Offer(String name, String info, DebtQuote quote, String rate, String tone, String ending, Pieces.Press action,
                 Runnable issue, java.util.function.DoubleFunction<String> written, GapFunding.Way way, int term) { }

    /** What the funding page's buttons buy (0.7.34): "Buy · D$1.0B" for a plot, "Buy 5 plots · D$9.8B" for several, in the money the toggle pays in. */
    String buyWords(List<Integer> ids) {
        Game g = ui.game;
        String price = g.isLandPaidFromVault() ? usdPaid(g.landPriceUsd(ids), ids.size()) : paid(g.landPriceLocal(ids), ids.size());
        return (ids.size() == 1 ? "Buy" : "Buy " + ids.size() + " plots") + " · " + price;
    }

    /**
     * The loans the funding page offers for these plots, in the build page's
     * order - the bond, then the bill (the cash path's note, UX16): converting,
     * in local money for the cash gap, each at the term its card's dropdown
     * names (landBondYears, landBillMonths: today's 20 years and 6 months until
     * the player picks another), quoted at the default cap as the page has
     * always quoted and booked, through GapFunding, each rate line carrying the
     * month's cost; from the vault, in dollars on the world's curve for the
     * vault's gap, or none while the window abroad is shut. Every figure is
     * the quote's; a button books exactly it, then buys the plots. Nothing is
     * booked until one is pressed. Since 0.7.137 (batch M6) the quotes at
     * today's terms are LandMap.card()'s, the map's card's own, so the card and
     * this page issue the same paper; with nothing to fund it offers none.
     */
    List<Offer> offers(List<Integer> ids) {
        return offers(ids, landBillMonths, landBondYears, true);
    }

    /** The loans the map's card offers (UX16): the same two at today's terms, whatever the funding page's dropdowns were last set to, and without the month's cost, which the card says in its own line. */
    List<Offer> cardOffers(List<Integer> ids) {
        return offers(ids, GapFunding.defaultTerm(GapFunding.Way.BILL), GapFunding.defaultTerm(GapFunding.Way.BOND), false);
    }

    /** The loans for these plots at a bill of `billMonths` and a bond of `bondYears` (the cash path; the dollar loans have one term each), with the month's cost on each rate line when `monthly`. */
    private List<Offer> offers(List<Integer> ids, int billMonths, int bondYears, boolean monthly) {
        Game game = ui.game;
        List<Offer> out = new ArrayList<>();
        String buy = buyWords(ids);
        LandMap.Card card = LandMap.card(game, ids);
        if (!card.funding()) return out;
        if (!game.isLandPaidFromVault()) {
            // The land page has always quoted and booked at the default cap, and its bond and bill at today's terms are LandMap.card()'s own.
            Auction.Cap cap = Auction.Cap.DEFAULT;
            GapFunding.Quote bondQ = GapFunding.paper(game, GapFunding.Way.BOND, card.gap(), bondYears, cap);
            GapFunding.Quote noteQ = GapFunding.paper(game, GapFunding.Way.BILL, card.gap(), billMonths, cap);
            DebtQuote bond = bondQ.paper();
            DebtQuote note = noteQ.paper();
            String bondName = GapFunding.name(GapFunding.Way.BOND, bondYears);
            String noteName = GapFunding.name(GapFunding.Way.BILL, billMonths);
            out.add(new Offer(bondName, null, bond,
                    pct2(bond.marketRate()) + " yield  ·  " + pct2(bond.couponRate()) + " coupon"
                            + (monthly ? "  ·  " + money(bondQ.monthly()) + " a month" : ""),
                    rateColour(bond, game.getDebtManager()),
                    String.format("Paid over %d years: the coupon every month, then the whole %s at the end.",
                            bond.duration(), money(bond.faceValue())),
                    new Pieces.Press(Pieces.Look.GO, buy, "issues the " + bondName + ", then buys"),
                    () -> {
                        GapFunding.issue(game, bondQ, cap);
                        buyOnTheLoan(ids, bondName);
                    }, Money::money, GapFunding.Way.BOND, bondYears));
            out.add(new Offer(noteName, null, note,
                    pct2(note.marketRate()) + " a year, taken as a discount"
                            + (monthly ? "  ·  " + money(noteQ.monthly()) + " a month, paid when it falls due" : ""),
                    rateColour(note, game.getDebtManager()),
                    String.format(game.getRollover().getMode() == Rollover.Mode.MANUAL
                                    ? "Falls due in %d months: the whole %s at once, out of the treasury."
                                    : "Falls due in %d months: the whole %s at once, refinanced then by the treasury's rollover.",
                            note.duration(), money(note.faceValue())),
                    new Pieces.Press(Pieces.Look.GO, buy, "issues the " + noteName + ", then buys"),
                    () -> {
                        GapFunding.issue(game, noteQ, cap);
                        buyOnTheLoan(ids, noteName);
                    }, Money::money, GapFunding.Way.BILL, billMonths));
        } else if (game.foreignWindowOpen()) {
            double gapUsd = card.gap();
            DebtQuote bond = card.bond();
            DebtQuote note = card.note();
            out.add(new Offer(Game.BUILD_BOND_YEARS + "-year dollar bond", ABROAD_INFO, bond,
                    pct2(bond.marketRate()) + " yield  ·  " + pct2(bond.couponRate()) + " coupon",
                    rateColour(bond, game.getDebtManager()),
                    String.format("Paid over %d years in dollars: the coupon every month, then the whole %s"
                            + " at the end.", bond.duration(), usd(bond.faceValue())),
                    new Pieces.Press(Pieces.Look.GO, buy, "issues it abroad, then buys from the vault"),
                    () -> {
                        game.handleForeignForCash("Term", gapUsd, Game.BUILD_BOND_YEARS,
                                ham.citybuildersim.BondMarket.issueLot(game, "Term", "USD"), true);
                        buyOnTheLoan(ids, "dollar bond");
                    }, Money::usd, null, 0));
            out.add(new Offer(Game.BUILD_NOTE_MONTHS + "-month dollar note", ABROAD_INFO, note,
                    pct2(note.marketRate()) + " a year, taken as a discount",
                    rateColour(note, game.getDebtManager()),
                    String.format("Falls due in %d months: the whole %s at once, in dollars.",
                            note.duration(), usd(note.faceValue())),
                    new Pieces.Press(Pieces.Look.GO, buy, "issues it abroad, then buys from the vault"),
                    () -> {
                        game.handleForeignForCash("Note", gapUsd, Game.BUILD_NOTE_MONTHS,
                                ham.citybuildersim.BondMarket.issueLot(game, "Note", "USD"), true);
                        buyOnTheLoan(ids, "dollar note");
                    }, Money::usd, null, 0));
        }
        return out;
    }

    void showLandFunding(List<Integer> ids) {
        // Nothing to fund - the cash or the vault has caught up since the page was opened.
        if (!ui.game.landNeedsFunding(ids)) {
            showLandMenu();
            return;
        }
        // Coming from another screen is a new press (the office's Buy, the map's card, the Build tab's land shortcut): the page starts at today's
        // two terms (UX16). Drawn again from itself - a month landing, a term picked - it is the page as it stands, and keeps them.
        if (!"showLandFunding".equals(ui.currentScreen)) startFunding();
        // Kept (KP2): drawn over last time's nodes on a redraw (a month landing), as the office is.
        ui.keepMenu("showLandFunding", () -> showLandFunding(ids), pool, () -> drawFunding(ids));
    }

    /**
     * The funding page itself, put in the window through setPage(): what keepMenu runs as a kept draw
     * from the pool, and what KeptBench runs kept and built new for KeptCheck. `ids` are the plots to
     * fund (the ones that need funding, as landNeedsFunding() says, or the page is the office's).
     */
    void drawFunding(List<Integer> ids) {
        // UX9: the two forms each in a scope of their own: the panel's, when the page is drawn beside the map (Frame.NARROW), and today's.
        Kept.scope("showLandFunding", () -> {
            if (ui.narrowNow()) Kept.scope("panel", () -> drawPanelFunding(ids));
            else Kept.scope("wide", () -> drawWideFunding(ids));
        });
    }

    /**
     * The funding page in the panel (UX9, D2): no title head - the path line has its crumbs and Back - the summary at the panel's width,
     * the ways to pay stacked as cards (a loan's card as the wide page's, every line of it) and Cancel.
     */
    private void drawPanelFunding(List<Integer> ids) {
        Game game = ui.game;
        boolean vaultPays = game.isLandPaidFromVault();
        Funding f = funding(ids);
        VBox column = PanelPieces.column();
        column.getChildren().add(Kept.scope("summary", () -> fundingSummary(f)));
        column.getChildren().add(Kept.scope("ways head", () -> PanelPieces.heading(
                vaultPays ? "WAYS TO PAY" : "WAYS TO PAY IT", null, "each books exactly the quote on its card, then buys")));
        column.getChildren().add(Kept.scope("offers", () -> {
            List<javafx.scene.Node> cards = new ArrayList<>();
            // The papers keyed by their way, not their name, so a term picked keeps the card's nodes (and its dropdown's) as they were (UX16).
            for (Offer o : offers(ids)) cards.add(Kept.scope(cardKey(o), () -> loanCard(o, ids)));
            if (vaultPays) {
                if (!game.foreignWindowOpen()) cards.add(Kept.scope("shut", this::shutCard));
                if (game.landTopUpCovers(ids)) cards.add(Kept.scope("top up", () -> topUpCard(ids)));
                else if (!game.foreignWindowOpen()) cards.add(Kept.scope("not even cash", this::notEvenCashCard));
            } else {
                GapFunding.Quote overdraft = overdraft(ids);
                cards.add(Kept.scope(GapFunding.Way.OVERDRAFT, () -> overdraftCard(ids, overdraft)));
            }
            return PanelPieces.cards(true, 3, cards);
        }));
        if (!vaultPays) column.getChildren().add(Kept.scope("more", () -> fundingMore(ids, true)));
        Button cancel = Kept.of(Button.class, Button::new);
        cancel.setText("Cancel");
        Kept.give(cancel.onActionProperty(), e -> showLandMenu());
        column.getChildren().add(cancel);
        ui.setPage(PanelPieces.page(PanelPieces.body(ui, column)));
    }

    /** One loan of the funding page as its card: the offer's words and figures, its button, and the red line where the auction sold too little; a cash paper's card carries its term's dropdown under its name (UX16). */
    private VBox loanCard(Offer o, List<Integer> ids) {
        return coverCash(offerCard(o.name(), o.info(), o.quote(), o.rate(), o.tone(), o.ending(), o.action(), Icons.LAND, Palette.BUILDING,
                o.issue(), o.written(), o.way() == null ? null : termPicker(o, ids)), o.quote());
    }

    /** What a card is kept by (UX16): a cash paper by its way, so a term picked keeps the card's nodes; a dollar loan by its name, as it was. */
    private static Object cardKey(Offer o) {
        return o.way() == null ? o.name() : o.way();
    }

    /**
     * The term dropdown on a cash paper's card (UX16; Build's termPicker() on the land office's page): the card's terms (GapFunding.terms()) in the
     * bill's months or the bond's years, the one quoted lit. A press on it unfolds or folds its row, a press on a term quotes the card at it; both
     * draw the funding page again as it stands (showLandFunding(): the page it is drawn from keeps its terms), and which is unfolded and which terms
     * are picked are the screen's (landTermOpen, landBillMonths, landBondYears).
     */
    private javafx.scene.Node termPicker(Offer o, List<Integer> ids) {
        GapFunding.Way way = o.way();
        int[] terms = GapFunding.terms(way);
        String[] names = new String[terms.length];
        int picked = 0;
        for (int i = 0; i < terms.length; i++) {
            names[i] = terms[i] + (way == GapFunding.Way.BILL ? " months" : " years");
            if (terms[i] == o.term()) picked = i;
        }
        boolean open = landTermOpen == way;
        return termDropdown(names, picked, open, () -> {
            landTermOpen = open ? null : way;
            showLandFunding(ids);
        }, i -> {
            if (way == GapFunding.Way.BILL) landBillMonths = terms[i];
            else landBondYears = terms[i];
            landTermOpen = null;
            showLandFunding(ids);
        });
    }

    /** The overdraft the funding page offers as a card of its own (UX16): what these plots add to it past the cash, the room left under the central bank's ceiling, its rate and a month's cost, from the model. */
    GapFunding.Quote overdraft(List<Integer> ids) {
        return GapFunding.overdraft(ui.game, ui.game.landPriceLocal(ids));
    }

    /** The funding page's overdraft card (UX16), as Build's: the figures of the quote, and its button - the plots bought on the overdraft, or why they cannot be. */
    private VBox overdraftCard(List<Integer> ids, GapFunding.Quote q) {
        boolean covers = q.covers();
        Pieces.Press press = covers ? new Pieces.Press(Pieces.Look.GO, buyWords(ids), "buys on the overdraft")
                : q.room() > 0 ? new Pieces.Press(Pieces.Look.HELD, "Short of room by " + money(q.gap() - q.room()),
                        "the central bank's ceiling leaves " + money(q.room()))
                : new Pieces.Press(Pieces.Look.HELD, "The central bank advances no more", "its ceiling is reached");
        Pieces.ActionButton go = actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL, press, covers ? () -> buyOnTheOverdraft(ids) : null);
        List<String[]> lines = List.of(
                new String[] {"Adds to the overdraft", money(q.gap()), Palette.TEXT_BODY},
                new String[] {"Room left under the central bank's ceiling", money(q.room()), covers ? Palette.TEXT_BODY : Palette.BAD});
        return figuresCard("The overdraft", BuildScreen.OVERDRAFT_INFO, pct2(q.rate()) + " a year, the policy rate  ·  " + money(q.monthly()) + " a month",
                Palette.TEXT_BODY, lines, "No term and nothing issued: it stays on the treasury's overdraft until the treasury's cash repays it.", go);
    }

    /**
     * Under the funding page's cards, what is not paper (UX16): "Only what the cash covers", the first plots in turn the cash pays for with
     * nothing borrowed (Game.landCovered(), bought as the office's own Buy buys them), held with its reason when the cash covers none; and the
     * borrow screen with the gap filled in, "More ways to borrow ›", a bond at the card's term sized to raise it. Side by side on the wide
     * page, one under the other in the panel (`narrow`).
     */
    private javafx.scene.Node fundingMore(List<Integer> ids, boolean narrow) {
        Game game = ui.game;
        List<Integer> covered = game.landCovered(ids);
        Pieces.Press press = covered.isEmpty()
                ? new Pieces.Press(Pieces.Look.HELD, "Only what the cash covers", "the cash covers none of them")
                : new Pieces.Press(Pieces.Look.CHOOSE, "Buy " + covered.size() + " of " + ids.size() + " plots · "
                        + paid(game.landPriceLocal(covered), covered.size()) + ", nothing borrowed", "only what the cash covers");
        Pieces.ActionButton cashOnly = actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL, press,
                covered.isEmpty() ? null : () -> buyOrFund(covered));
        HBox.setHgrow(cashOnly, Priority.ALWAYS);
        cashOnly.setMaxWidth(Double.MAX_VALUE);
        HBox door = doorPill("More ways to borrow", Icons.FINANCES, Palette.MONEY,
                () -> ui.openBorrowFor(GapFunding.moreAsk(game, game.landCashGap(ids), landBondYears, Auction.Cap.DEFAULT)));
        if (narrow) {
            VBox stack = Kept.column(Palette.GAP_LOOSE, cashOnly, door);
            stack.setMaxWidth(Double.MAX_VALUE);
            return stack;
        }
        HBox more = Kept.row(Palette.GAP_LOOSE, cashOnly, door);
        more.setAlignment(Pos.CENTER_LEFT);
        more.setMaxWidth(Double.MAX_VALUE);
        return more;
    }

    /** The red card for a vault paying while nobody abroad will lend the dollars: why, and that only what the city holds can pay. */
    private VBox shutCard() {
        VBox a = alert("Nobody abroad will lend the dollars", ui.game.foreignWindowReason() + ". Only what the city already has can pay.");
        a.setMaxWidth(Double.MAX_VALUE);
        a.setPrefWidth(Region.USE_COMPUTED_SIZE);
        a.setMaxHeight(Double.MAX_VALUE);
        return a;
    }

    /** The card that says the cash does not cover the rest either, where the vault is short and no window abroad is open. */
    private VBox notEvenCashCard() {
        Label none = Kept.label("The cash does not cover the rest either. Paying by converting cash borrows at home for it.");
        none.setWrapText(true);
        none.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
        VBox card = Kept.column(0, none);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setStyle(WORTH_CARD + Palette.EDGE + ";");
        return card;
    }

    /** The funding page wide: the head, the summary, the loans side by side and Cancel. */
    private void drawWideFunding(List<Integer> ids) {
        Game game = ui.game;
        boolean vaultPays = game.isLandPaidFromVault();

        VBox page = widePage();
        page.getChildren().add(Kept.scope("head", () -> head("Funding")));

        Funding f = funding(ids);
        VBox summary = Kept.scope("summary", () -> fundingSummary(f));
        page.getChildren().addAll(summary, Kept.scope("ways head", () -> sectionHead(
                vaultPays ? "WAYS TO PAY" : "WAYS TO PAY IT",
                hint("each books exactly the quote on its card, then buys"))));

        // The offers: a scope a loan - a cash paper by its way, so a term picked keeps the card's nodes (UX16); a dollar loan by its name - and one each for the cards beside them.
        javafx.scene.layout.GridPane offers = Kept.scope("offers", () -> {
            javafx.scene.layout.GridPane grid = equalColumns(3, TILE_GAP);
            List<Offer> loans = offers(ids);
            for (int i = 0; i < loans.size(); i++) {
                Offer o = loans.get(i);
                grid.add(Kept.scope(cardKey(o), () -> loanCard(o, ids)), i, 0);
            }
            if (!vaultPays) {
                // The third card on the cash path (UX16): the overdraft, as far as the central bank advances.
                GapFunding.Quote overdraft = overdraft(ids);
                grid.add(Kept.scope(GapFunding.Way.OVERDRAFT, () -> overdraftCard(ids, overdraft)), loans.size(), 0);
            }
            if (vaultPays) {
                if (!game.foreignWindowOpen()) {
                    grid.add(Kept.scope("shut", this::shutCard), 0, 0, 2, 1);
                }

                /* ...and the third way, a choice and never the default. */
                if (game.landTopUpCovers(ids)) {
                    grid.add(Kept.scope("top up", () -> topUpCard(ids)), 2, 0);
                } else if (!game.foreignWindowOpen()) {
                    grid.add(Kept.scope("not even cash", this::notEvenCashCard), 2, 0);
                }
            }
            return grid;
        });
        page.getChildren().add(offers);
        if (!vaultPays) page.getChildren().add(Kept.scope("more", () -> fundingMore(ids, false)));

        Button cancel = Kept.of(Button.class, Button::new);
        cancel.setText("Cancel");
        Kept.give(cancel.onActionProperty(), e -> showLandMenu());
        page.getChildren().add(cancel);
        ui.setPage(page);
    }

    /** The funding page's summary: what the plots cost, what the city holds and by how much it falls short, the held and the gap as one bar across the width. */
    VBox fundingSummary(Funding f) {
        Label shortChip = tag("short by " + f.gapMoney(), Palette.BAD);
        Label title = Kept.label(f.priceLine());
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        HBox.setHgrow(title, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, title, shortChip);
        top.setAlignment(Pos.CENTER_LEFT);
        SegmentBar bar = segmentBar(List.of(
                new Segment(f.held(), Palette.MONEY, false, null, null, f.heldWords(), null),
                new Segment(f.gap(), Palette.BAD, true, null, null, "short " + f.gapMoney(), null)), 0, null, 0, 14);
        Label held = Kept.label(f.heldWords());
        held.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label gapWords = Kept.label("short " + f.gapMoney());
        gapWords.setStyle(Palette.figure(Palette.SIZE_BODY, Palette.BAD));
        Region spread = Kept.region();
        HBox.setHgrow(spread, Priority.ALWAYS);
        HBox under = Kept.row(6, held, spread, gapWords);
        under.setAlignment(Pos.CENTER_LEFT);
        VBox s = Kept.column(8, top, bar, under);
        s.setStyle("-fx-padding: 12 14 12 14;" + Palette.block(Palette.PANEL, Palette.EDGE));
        s.setMaxWidth(Double.MAX_VALUE);
        return s;
    }

    /**
     * The third way, from the vault: what the vault holds, the rest converted
     * from cash - no debt. The 0.7.13 heading is its title, its note its line.
     */
    VBox topUpCard(List<Integer> ids) {
        Game game = ui.game;
        Label title = Kept.label("The vault's dollars, and the rest converted from cash");
        title.setWrapText(true);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        Label line = Kept.label("No debt: the vault is emptied and the treasury buys the rest of the "
                + "dollars out of its cash.");
        line.setWrapText(true);
        line.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        VBox figures = Kept.column(3,
                offerLine("From the vault", usd(game.getForeignAccounts().getReservesUsd()), Palette.TEXT_BODY),
                offerLine("Converted from cash", usd(game.landVaultGapUsd(ids)), Palette.TEXT_BODY),
                offerLine("...at today's rate", money(game.landTopUpLocal(ids)), Palette.TEXT_BODY));
        Region push = Kept.region();
        VBox.setVgrow(push, Priority.ALWAYS);
        Pieces.ActionButton topUp = actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL, topUpPress(ids),
                () -> buyOnTheLoan(ids, null));
        VBox card = Kept.column(6, title, figures, line, push, topUp);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMaxHeight(Double.MAX_VALUE);
        card.setStyle(WORTH_CARD + Palette.EDGE + ";");
        return card;
    }

    /** The third way's button (0.7.34): the purchase, and what it takes - the 0.7.13 button's words, under it. */
    Pieces.Press topUpPress(List<Integer> ids) {
        return new Pieces.Press(Pieces.Look.GO, buyWords(ids), "takes what the vault has and converts the rest");
    }

    /**
     * The money is in: the plots are bought, each as its own button would
     * buy it, and whatever the purchase answers is shown - the build
     * screen's rule that a refusal nobody reads is a silent one
     * (BuildScreen.goAhead()). paper is the offer taken, or null for
     * the vault's dollars with the rest converted. Short of all of them -
     * which should not happen - one red card says so, in the office's frame.
     */
    private void buyOnTheLoan(List<Integer> ids, String paper) {
        drawAfterBuying(ids, paper, buyTheLand(ids));
    }

    /** The buying of buyOnTheLoan(), with nothing drawn (UX16): what the purchase is measured against is remembered, the plots are bought as each button buys them, and how many were bought is returned. */
    private int buyTheLand(List<Integer> ids) {
        rememberBeforeBuying();
        return ui.game.buyLandParcels(ids);
    }

    /** The drawing of buyOnTheLoan() (UX16): the office when every plot was bought, the red card for what was not. */
    private void drawAfterBuying(List<Integer> ids, String paper, int bought) {
        if (bought >= ids.size()) {
            showLandMenu();
            return;
        }
        freeBeforeBuying = Double.NaN;
        depositsBeforeBuying = -1;
        // Kept (KP2) under its own screen name. A month landing draws it again (UX9): it went to the office instead, and the red card
        // that says what was not bought was gone before it was read.
        final int asked = ids.size();
        showFellShort(paper, bought, asked);
    }

    /**
     * The plots bought on the overdraft (UX16): only the buying goes inside the allowance (Game.onTheOverdraft(), the cash let under by what
     * the card says these plots add, within the central bank's room, for them alone), and the page it then draws - the office, or the red card - outside it. Nothing is issued, so
     * the overdraft is drawn at the month's turn, as every overdraft is.
     */
    private void buyOnTheOverdraft(List<Integer> ids) {
        int bought = ui.game.onTheOverdraft(ui.game.landPriceLocal(ids), () -> buyTheLand(ids));
        drawAfterBuying(ids, GapFunding.name(GapFunding.Way.OVERDRAFT, 0), bought);
    }

    /** The page for when the city fell short, kept as the funding page is: what buyOnTheLoan() opens, and the walk's pictures and checks. */
    void showFellShort(String paper, int bought, int asked) {
        ui.keepMenu("showLandFellShort", () -> showFellShort(paper, bought, asked), pool, () -> drawFellShort(paper, bought, asked));
    }

    /**
     * The page for when the city fell short, put in the window through setPage(): what keepMenu runs as a
     * kept draw, and what KeptBench runs kept and built new. `paper` is the loan taken ("20-year bond", "6-month bill",
     * "dollar bond"), "the overdraft" (UX16) or null for the vault's dollars with the rest converted; `bought` of `asked` plots were bought.
     */
    void drawFellShort(String paper, int bought, int asked) {
        // UX9: the panel's form beside the map, and today's page, each in a scope of its own.
        Kept.scope("showLandFellShort", () -> {
            if (ui.narrowNow()) Kept.scope("panel", () -> drawPanelFellShort(paper, bought, asked));
            else Kept.scope("wide", () -> drawWideFellShort(paper, bought, asked));
        });
    }

    /** The fell-short page wide: the head, the red card and the way back. */
    private void drawWideFellShort(String paper, int bought, int asked) {
        VBox page = widePage();
        page.getChildren().add(Kept.scope("head", () -> head("Not bought")));
        VBox card = Kept.scope("card", () -> fellShortCard(paper, bought, asked));
        Button back = Kept.of(Button.class, Button::new);
        back.setText("Back to the land office");
        Kept.give(back.onActionProperty(), e -> showLandMenu());
        page.getChildren().addAll(card, back);
        ui.setPage(page);
    }

    /** The fell-short page in the panel: no title head (the path line has the crumbs and Back), the card and the way back. */
    private void drawPanelFellShort(String paper, int bought, int asked) {
        VBox column = PanelPieces.column();
        column.getChildren().add(Kept.scope("card", () -> fellShortCard(paper, bought, asked)));
        Button back = Kept.of(Button.class, Button::new);
        back.setText("Back to the land office");
        Kept.give(back.onActionProperty(), e -> showLandMenu());
        column.getChildren().add(back);
        ui.setPage(PanelPieces.page(PanelPieces.body(ui, column)));
    }

    /** What the city fell short with, as the red card says it: the paper issued, how many plots were bought of those asked, and that nothing more was spent. */
    private VBox fellShortCard(String paper, int bought, int asked) {
        // The overdraft is a word of its own, "the overdraft" (UX16): it brings no cash in, so what is said of it is not a loan's.
        if (GapFunding.name(GapFunding.Way.OVERDRAFT, 0).equals(paper)) {
            return alert(bought == 0 ? "The overdraft would not carry it" : "The overdraft would not carry it all",
                    String.format("The plots were bought on the overdraft, which goes no further than its card showed and the central bank's room allows, and not all of them fitted. "
                                    + "%d of %d plot%s bought: the rest still cost more than the city could pay. "
                                    + "Nothing beyond the plots bought was spent.",
                            bought, asked, asked == 1 ? "" : "s"));
        }
        return alert(paper == null ? "The land is not bought" : "The money is in, the land is not",
                String.format("%s%d of %d plot%s bought: the rest still cost more than the city "
                                + "held. Nothing beyond %s was spent.",
                        paper == null ? "" : "The " + paper + " was issued. ",
                        bought, asked, asked == 1 ? "" : "s",
                        paper == null ? "the plots bought" : "the " + paper + " and the plots bought"));
    }

    /* =====================================================================
       THE CARD ON THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3)

       Jerus: "click brings up menu, and to issue bond if doesnt have cash".
       The expanded map's card (MapView) for the offers picked on it, in the
       office's own words: one offer is its row (row(), sizeWords()) - the
       place and its tag, its blocks and km2, the ground bar and "room for N
       houses", its deposits, the price in the toggle's money with the other
       money and the ground a m2 under it, a dry km2 - and several are summed
       as "Buy the best N" sums them (LandMap.card(), next()'s words); then
       the cash before and after, the pay toggle, and Buy, which Enter
       presses - or, short, the funding page's first offer, the bond for the
       gap (offers(), on LandMap.card()'s quotes), the note beside it, and
       the funding page itself, which comes back to the map (showLandMenu(),
       MapView.back()). "Open in the land office" puts the map away on the
       offer's row. Every figure is the model's; MapCheck 14 holds them
       against the rows.
       ===================================================================== */

    /** The map's card, its width: 320 px, the pay toggle's wrap (payToggle()), so the toggle lies on one line in it. */
    static final double MAP_CARD_W = 320;

    /** The map's card's padding, a side: the hover card's 9 px, and 3 more for the buttons' edges. */
    static final double MAP_CARD_PAD = 12;

    /**
     * What the map's card says for some picks, worked out without a node:
     * the picks still listed and the first of them, the title (the place,
     * or "3 offers") and one offer's tag, the chips of several, the size,
     * the ground's shares for the bar, the room, the deposits, the price and
     * its colour, the other money and the ground a m2 under it, a dry km2,
     * the cash before and after (or short), whether it needs a loan, Buy's
     * words, the funding page's loans, and why none is offered from the
     * vault while the window abroad is shut. Since BL1 the picks may be the
     * player's own ground, blocks of the city's grid drafted into the office
     * (LandMarket.draft(), negative ids): the offers are named by their
     * places as before, the drafts together as one - the title "Your ground -
     * 12 blocks", on its own chip when there are several picks (groundBlocks,
     * groundIds, one × for all of them) and, beside offers, a line of its own
     * with its area and price (ground); `first` is the first offer, else the
     * first draft.
     */
    record MapCard(List<Integer> ids, LandParcel first, String title, TagWords tag, List<LandParcel> chips, String size,
                   double dry, double fresh, double sea, String room, List<DepositWords> deposits, String price,
                   String priceTone, String other, String perKm2, String cash, String cashTone, boolean funding,
                   Pieces.Press buy, List<Offer> loans, String shut, int groundBlocks, List<Integer> groundIds, String ground) { }

    /**
     * The card for these picks, or null with none of them listed: with the worker's complete field-type counts, which it
     * must have (MWT2: MapView shows mapReadingNode() until they come); the rest reads the current city's records.
     */
    MapCard mapCard(List<Integer> picks, java.util.Map<Resource, long[]> fieldTypes) {
        java.util.Objects.requireNonNull(fieldTypes, "a map card's field types come from the map's worker");
        Game g = ui.game;
        LandMap.Card c = LandMap.card(g, picks);
        LandMarket market = g.getLandManager().getMarket();
        List<LandParcel> parcels = new ArrayList<>();
        for (int id : c.ids()) parcels.add(market.find(id));
        if (parcels.isEmpty()) return null;
        // The offers and the player's ground (BL1): drafts are named together, never by a place of their own.
        List<LandParcel> offerPicks = new ArrayList<>(), draftPicks = new ArrayList<>();
        for (LandParcel p : parcels) (p.getId() < 0 ? draftPicks : offerPicks).add(p);
        LandParcel first = offerPicks.isEmpty() ? parcels.get(0) : offerPicks.get(0);
        boolean one = parcels.size() == 1 && draftPicks.isEmpty(), vault = c.vault();
        Row row = one ? row(first, officeBest(), market.richest(Resource.IRON), fieldTypes) : null;
        String title = LandMap.pickTitle(parcels, market.getLevel());
        int blocks = 0;
        double dKm2 = 0, dDry = 0, dFresh = 0, dSea = 0, dUsd = 0;
        List<Integer> draftIds = new ArrayList<>();
        for (LandParcel d : draftPicks) {
            blocks += LandMap.draftBlocks(d, market.getLevel());
            dKm2 += d.getKm2();
            dDry += d.getKm2(CityLand.DRY);
            dFresh += d.getKm2(CityLand.FRESH);
            dSea += d.getKm2(CityLand.SEA);
            dUsd += d.getPriceUsd();
            draftIds.add(d.getId());
        }
        // Several picks, the drafts counting as one: their chips; offers beside the ground carry a line of the ground's own area and price.
        boolean chipped = offerPicks.size() + (draftPicks.isEmpty() ? 0 : 1) > 1;
        String ground = chipped && !draftPicks.isEmpty() && !offerPicks.isEmpty()
                ? LandMap.groundTitle(blocks) + ": " + LandMap.kindWords(dKm2, dDry, dFresh, dSea) + " · " + inToggle(dUsd) : null;
        double km2 = c.km2();
        String price = one ? row.price() : vault ? usd(c.usd()) : money(c.local());
        String other = (vault ? money(c.local()) + " at today's rate" : usd(c.usd()) + " listed")
                + (c.drySqFt() > 0 ? " · " + dollars(c.usd() / c.drySqFt()) + "/m² dry" : "");
        java.util.function.DoubleFunction<String> inMoney = v -> vault ? usd(v) : money(v);
        String cash = (vault ? "vault " : "cash ") + inMoney.apply(c.before())
                + (c.funding() ? " · short " + inMoney.apply(c.gap()) : " → " + inMoney.apply(c.after()));
        // The room the picks add is their dry ground less what lies on a landmass no port links (ET5): c.drySqFt() to the bit where none does,
        // and for several picks the line saying so, as one offer's tooltip says it.
        double roomSqFt = 0;
        boolean unlinkedPick = false;
        for (LandParcel p : parcels) {
            roomSqFt += LandmassView.roomSqFt(p);
            unlinkedPick |= p.getUnlinkedDryKm2() > 0;
        }
        String picksIsland = one ? "" : LandmassView.picksLine(parcels, g.getLandManager().getLandmasses());
        return new MapCard(c.ids(), first, title, one ? row.tag() : null, chipped ? offerPicks : List.<LandParcel>of(),
                one ? row.sizeTip() : sizeWords(c) + (picksIsland.isEmpty() ? "" : "\n" + picksIsland),
                km2 > 0 ? c.dryKm2() / km2 : 0, km2 > 0 ? c.freshKm2() / km2 : 0, km2 > 0 ? c.seaKm2() / km2 : 0,
                room(unlinkedPick ? roomSqFt : c.drySqFt()),
                depositWords(r -> c.sites()[r.ordinal()], r -> c.amounts()[r.ordinal()], fieldTypes::get),
                price, one ? row.priceTone() : g.canAffordLandParcels(c.ids()) ? Palette.TEXT_HEAD : Palette.BAD,
                other, one ? (NO_DRY.equals(row.perKm2()) ? "—" : row.perKm2()) : c.dryKm2() > 0 ? priceInToggle(c.usd() / c.dryKm2()) : "—",
                cash, c.funding() ? Palette.BAD : Palette.TEXT_BODY, c.funding(),
                new Pieces.Press(Pieces.Look.GO, "Buy " + title + " · " + price, "Enter"),
                c.funding() ? cardOffers(c.ids()) : List.<Offer>of(),
                c.funding() && vault && !g.foreignWindowOpen() ? g.foreignWindowReason() : null,
                blocks, chipped ? draftIds : List.<Integer>of(), ground);
    }

    /** Several offers' size as one: "0.0864 km² · 0.0819 dry, 0.0045 fresh" - sizeWords()' ground, its parts in the whole's unit. */
    static String sizeWords(LandMap.Card c) {
        double whole = LandManager.sqFt(c.km2());
        StringBuilder w = new StringBuilder(LandMap.area(c.km2()) + " · " + LandManager.partFigure(LandManager.sqFt(c.dryKm2()), whole) + " dry");
        if (c.freshKm2() > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(c.freshKm2()), whole)).append(" fresh");
        if (c.seaKm2() > 0) w.append(", ").append(LandManager.partFigure(LandManager.sqFt(c.seaKm2()), whole)).append(" sea");
        return w.toString();
    }

    /** What the card's main button - and Enter - does: buy them, or short issue the bond and buy them, or with no loan on offer open the funding page. */
    void mapCardPress(MapCard m, MapView map) {
        if (!m.funding()) map.buy(m.ids());
        else if (!m.loans().isEmpty()) map.buyOnLoan(m.ids(), m.loans().get(0).issue());
        else map.toFunding(m.ids());
    }

    /** The card as a node, its buttons the map's (MapView): the drawing of mapCard(). */
    VBox mapCardNode(MapCard m, MapView map) {
        VBox box = mapCardFrame(m.title(), map);
        HBox top = (HBox) box.getChildren().get(0);
        if (m.tag() != null) top.getChildren().add(1, tag(m.tag().text(), m.tag().colour()));
        // Kept (KP2): the card is laid by MapView outside any draw, where every Kept call here is a plain new; the
        // scopes (a chip by its offer's id, a deposit by its colour) are for the day it is drawn inside one.
        if (!m.chips().isEmpty() || !m.groundIds().isEmpty()) {
            javafx.scene.layout.FlowPane chips = Kept.flow(4, 4);
            chips.setPrefWrapLength(MAP_CARD_W - 2 * MAP_CARD_PAD);
            for (LandParcel p : m.chips()) {
                chips.getChildren().add(Kept.scope(p.getId(), () -> {
                    Label chip = Kept.label(p.where(), icon(Icons.CLOSE, Palette.TEXT_LABEL, 9));
                    chip.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
                    chip.setGraphicTextGap(5);
                    chip.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY) + " -fx-padding: 2 6 2 7; -fx-cursor: hand;"
                            + Palette.block(Palette.CONTROL));
                    HistoryScreen.tip(chip, "Drop " + p.where() + " from the card");
                    int id = p.getId();
                    Kept.give(chip.onMouseClickedProperty(), e -> { map.dropPick(id); e.consume(); });
                    return chip;
                }));
            }
            // The player's own ground: one chip for the drafts together, its × dropping every one of them (MapView.dropGround()).
            if (!m.groundIds().isEmpty()) {
                chips.getChildren().add(Kept.scope("ground", () -> {
                    String name = LandMap.groundTitle(m.groundBlocks());
                    Label chip = Kept.label(name, icon(Icons.CLOSE, Palette.TEXT_LABEL, 9));
                    chip.setContentDisplay(javafx.scene.control.ContentDisplay.RIGHT);
                    chip.setGraphicTextGap(5);
                    chip.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY) + " -fx-padding: 2 6 2 7; -fx-cursor: hand;"
                            + Palette.block(Palette.CONTROL));
                    HistoryScreen.tip(chip, "Drop your ground from the card");
                    List<Integer> ids = m.groundIds();
                    Kept.give(chip.onMouseClickedProperty(), e -> { map.dropGround(ids); e.consume(); });
                    return chip;
                }));
            }
            box.getChildren().add(chips);
        }
        if (m.ground() != null) {
            Label ground = Kept.label(m.ground());
            ground.setWrapText(true);
            ground.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            box.getChildren().add(ground);
        }
        Label size = Kept.label(m.size());
        size.setWrapText(true);
        size.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        box.getChildren().add(size);
        // The ground bar, dry, fresh and sea, and the room it holds.
        HBox bar = Kept.row(0);
        double[] shares = { m.dry(), m.fresh(), m.sea() };
        int[] ground = { TileRaster.GROUND[World.GRASS], TileRaster.GROUND[World.FRESH], TileRaster.GROUND[World.SALT] };
        double barW = MAP_CARD_W - 2 * MAP_CARD_PAD;
        for (int k = 0; k < 3; k++) {
            if (!(shares[k] > 0)) continue;
            Region part = Kept.region();
            double w = Math.max(1, shares[k] * barW);
            part.setMinSize(w, 8);
            Pieces.prefSize(part, w, 8);
            part.setMaxSize(w, 8);
            part.setStyle("-fx-background-color: " + MapView.css(ground[k]) + ";");
            bar.getChildren().add(part);
        }
        HistoryScreen.tip(bar, String.format("dry %.0f%% · fresh water %.0f%% · sea %.0f%%", m.dry() * 100, m.fresh() * 100, m.sea() * 100));
        box.getChildren().add(bar);
        if (!m.room().isEmpty()) box.getChildren().add(gridCell(m.room(), Palette.TEXT_LABEL, Palette.SIZE_LABEL, false));
        if (!m.deposits().isEmpty()) {
            javafx.scene.layout.FlowPane deposits = Kept.flow(8, 3);
            deposits.setPrefWrapLength(barW);
            for (DepositWords d : m.deposits()) {
                deposits.getChildren().add(Kept.scope(d.colour(), () -> {
                    Region dot = Kept.region();
                    dot.setMinSize(8, 8);
                    dot.setMaxSize(8, 8);
                    dot.setStyle("-fx-background-color: " + d.colour() + "; -fx-background-radius: 4; -fx-border-color: #0b1118;"
                            + " -fx-border-radius: 4; -fx-border-width: 1;");
                    Label words = Kept.label(d.words());
                    words.setStyle(Palette.figureRegular(Palette.SIZE_CAPTION, Palette.TEXT_BODY));
                    HBox one = Kept.row(3, dot, words);
                    one.setAlignment(Pos.CENTER_LEFT);
                    HistoryScreen.tip(one, d.tip() + WHOLE_FIELDS);
                    return one;
                }));
            }
            box.getChildren().add(deposits);
        }
        // The price, large, in the toggle's money; the other money and the ground a m2 under it; a dry km2.
        Label price = Kept.label(m.price());
        price.setStyle(Palette.figure(Palette.SIZE_SECTION + 4, m.priceTone()));
        Label other = Kept.label(m.other());
        other.setWrapText(true);
        other.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
        Label perKm2 = Kept.label(m.perKm2() + " a dry km²");
        perKm2.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        box.getChildren().addAll(price, other, perKm2);
        Label cash = Kept.label(m.cash());
        cash.setWrapText(true);
        cash.setStyle(Palette.figure(Palette.SIZE_LABEL, m.cashTone()));
        javafx.scene.layout.FlowPane pay = mapPayChips(map);
        pay.setPrefWrapLength(MAP_CARD_W - 2 * MAP_CARD_PAD);
        box.getChildren().addAll(cash, pay);
        // Buy; or, short, the bond, the note and the funding page.
        if (!m.funding()) {
            box.getChildren().add(actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL, m.buy(), () -> map.buy(m.ids())));
        } else if (!m.loans().isEmpty()) {
            // The loans' figures in the money they are issued in, marked: the funding page's cards say whose money above them.
            java.util.function.DoubleFunction<String> inMoney = ui.game.isLandPaidFromVault() ? Money::usd : v -> money(v);
            Offer bond = m.loans().get(0);
            box.getChildren().add(actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL,
                    new Pieces.Press(Pieces.Look.CREDIT, "Issue a " + bond.name() + " and buy · " + inMoney.apply(bond.quote().cashReceived()),
                            bond.rate() + "  ·  Enter"),
                    () -> map.buyOnLoan(m.ids(), bond.issue())));
            Label ending = Kept.label("The coupon " + inMoney.apply(bond.quote().monthlyInterest()) + " a month. " + bond.ending());
            ending.setWrapText(true);
            ending.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            box.getChildren().add(ending);
            HBox more = Kept.row(Palette.GAP);
            more.setAlignment(Pos.CENTER_LEFT);
            if (m.loans().size() > 1) {
                Offer note = m.loans().get(1);
                more.getChildren().add(Kept.scope("note", () -> {
                    Label noteChip = stepChip(note.name() + " · " + inMoney.apply(note.quote().cashReceived()),
                            () -> map.buyOnLoan(m.ids(), note.issue()), false);
                    HistoryScreen.tip(noteChip, note.rate() + "\n" + note.ending() + "\nIssues it, then buys.");
                    return noteChip;
                }));
            }
            more.getChildren().add(stepChip("All the ways to pay ›", () -> map.toFunding(m.ids()), true));
            box.getChildren().add(more);
        } else {
            Label shut = Kept.label(m.shut() != null ? "Nobody abroad will lend the dollars: " + m.shut() + "." : "The city is short of it.");
            shut.setWrapText(true);
            shut.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.BAD));
            box.getChildren().addAll(shut, actionButton(Icons.LAND, Palette.BUILDING, ACTION_TALL,
                    new Pieces.Press(Pieces.Look.CREDIT, "All the ways to pay ›", "the funding page · Enter"), () -> map.toFunding(m.ids())));
        }
        LandParcel at = m.first();
        box.getChildren().add(stepChip("Open in the land office ›", () -> map.toOffice(at.getSide(), at.getPlace()), true));
        return box;
    }

    /** A purchase made from the map, its receipt by the ground (spec-earth 3.1, board 6): what was bought - its title and its places, side and place - drawn as the office's receipt, the city's size now and each place listing its next ground, NEW. */
    VBox mapReceiptNode(String title, List<int[]> places, MapView map) {
        Game g = ui.game;
        VBox box = mapCardFrame("Bought " + title, map);
        HBox top = (HBox) box.getChildren().get(0);
        top.getChildren().add(0, icon(Icons.TICK, Palette.BUILDING, 14));
        String receipt = g.getLastLandReceipt();
        if (receipt != null && !receipt.isEmpty()) {
            Label words = Kept.label(receipt);
            words.setWrapText(true);
            words.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
            box.getChildren().add(words);
        }
        Label size = Kept.label("The city now: " + cityLine());
        size.setWrapText(true);
        size.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        box.getChildren().add(size);
        LandMarket market = g.getLandManager().getMarket();
        for (int[] sp : places) {
            LandParcel next = market.offerIn(sp[0], sp[1]);
            if (next == null || !isNew(next)) continue;
            box.getChildren().add(Kept.scope(next.getId(), () -> {
                Label line = Kept.label(next.where() + " lists its next ground");
                line.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_BODY));
                HBox row = Kept.row(6, line, tag("NEW", Palette.BUILDING));
                row.setAlignment(Pos.CENTER_LEFT);
                return row;
            }));
        }
        int[] at = places.isEmpty() ? new int[] { side, place } : places.get(0);
        box.getChildren().add(stepChip("Open in the land office ›", () -> map.toOffice(at[0], at[1]), true));
        return box;
    }

    /** The picked-ground card while a worker measures it: the ordinary frame and close button, no purchase yet (WN5c). */
    VBox mapPricingNode(String title, MapView map) {
        VBox box = mapCardFrame(title, map);
        Label coming = Kept.label(LandMap.QUOTING);
        coming.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
        box.getChildren().add(coming);
        return box;
    }

    /** The offer's card while its fields are being read; no offer figures or action are shown half-read (MWT2). */
    VBox mapReadingNode(MapView map) {
        VBox box = mapCardFrame("Reading the ground…", map);
        return box;
    }

    /** The card's frame: its width and padding, a title line with a close at its right. */
    private VBox mapCardFrame(String title, MapView map) {
        Label name = Kept.label(title);
        name.setStyle(Palette.strong(Palette.SIZE_HEADING + 1, Palette.TEXT_HEAD));
        name.setWrapText(true);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label close = Kept.label("", icon(Icons.CLOSE, Palette.TEXT_LABEL, 12));
        close.setStyle("-fx-padding: 2; -fx-cursor: hand;");
        HistoryScreen.tip(close, "Close the card · Esc");
        Kept.give(close.onMouseClickedProperty(), e -> { map.closeCard(); e.consume(); });
        HBox top = Kept.row(6, name, gap, close);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox box = Kept.column(6, top);
        box.setMinWidth(MAP_CARD_W);
        box.setPrefWidth(MAP_CARD_W);
        box.setMaxWidth(MAP_CARD_W);
        box.setStyle(Palette.block(Palette.PANEL, Palette.EDGE) + " -fx-padding: " + (MAP_CARD_PAD - 2) + " " + MAP_CARD_PAD + " "
                + MAP_CARD_PAD + " " + MAP_CARD_PAD + ";"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 14, 0.2, 0, 3);");
        return box;
    }

    /** The money the map's head shows, as the pane covers the window's header (spec-earth 6.1): the cash, and paying from the vault its dollars first. */
    String mapHeadMoney() {
        Game g = ui.game;
        String cash = "cash " + money(g.getCash());
        return g.isLandPaidFromVault() ? "vault " + usd(g.getForeignAccounts().getReservesUsd()) + " · " + cash : cash;
    }

    /** The pay toggle on the map, its head's and its card's: the office's chips, applied at once - the office drawn again under the map, which stays - and the map told; the caller sets where they wrap. */
    javafx.scene.layout.FlowPane mapPayChips(MapView map) {
        String[] names = payNames();
        boolean vault = ui.game.isLandPaidFromVault();
        javafx.scene.layout.FlowPane chips = chipStrip(names, vault ? names[1] : names[0], Palette.SIZE_LABEL, name -> {
            ui.game.setLandPaidFromVault(names[1].equals(name));
            showLandMenu();
            map.paidOtherwise();
        });
        chips.setAlignment(Pos.CENTER_LEFT);
        String caption = payCaption()[1];
        for (int i = 0; i < chips.getChildren().size() && i < PAY_TIPS.length; i++) {
            if (chips.getChildren().get(i) instanceof Button b) {
                // Clicked, a chip keeps no focus: Enter and Esc stay the map's.
                b.setFocusTraversable(false);
                Tooltip tip = Kept.tip(b, PAY_TIPS[i] + "\n" + caption, 250);
                tip.setWrapText(true);
                tip.setMaxWidth(MAP_CARD_W);
            }
        }
        return chips;
    }
}
