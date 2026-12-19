package ham.citybuildersim.ui;

import ham.citybuildersim.Auction;
import ham.citybuildersim.Borrowing;
import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.ClockPace;
import ham.citybuildersim.Formats;
import ham.citybuildersim.FreightView;
import ham.citybuildersim.Game;
import javafx.css.CssMetaData;
import javafx.css.StyleOrigin;
import javafx.css.Styleable;
import javafx.css.StyleableProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The game's kept screens on scenes of their own, without a stage, for KeptCheck and KeptTimingCheck.
 * Each Page draws the real screen code from its retained pool or an empty pool. The methods below
 * expose controls, hover, charts, chrome and comparison state to the model-package harnesses.
 *
 * <p>WHY. A kept page is right only if every month's redraw over last month's nodes ends where
 * a page built new from the same city would; the one way to know is to build both and compare
 * them, node by node and pixel by pixel. The window cannot be used for it: it opens maximised,
 * and the suite runs on the PC beside Jerus's game. A Scene with no stage takes CSS, layout and
 * a snapshot all the same, so the bench lays the page out there, at the menu column's width.
 * The FX toolkit must be up and every call made on its thread; KeptCheck sees to both.
 */
public final class KeptBench {

    /** The width the page is laid out at: the menu column's in a 1600-pixel window (the study's renders). */
    public static final double WIDTH = 1456;

    /** A gridline of money as City History's charts write it (UX8): its value, the step between two, its axis's largest (FormatsCheck, 7). */
    public static String moneyTick(double v, double step, double top) { return HistoryScreen.axisTick("money", v, step, top); }

    /** ...and a log axis of them, given the powers of ten its gridlines are. */
    public static List<String> logMoneyTicks(List<Double> powers) { return TimeChart.logTicks((v, step, top) -> HistoryScreen.axisTick("money", v, step, top), powers); }

    /** A reading of a City History series as its card and its pin write it: "rate", 1.2345. */
    public static String historyFigure(String unit, double v) { return HistoryScreen.fmtUnit(unit, v); }

    /** What the debt desk's typed amount comes to, in thousands; NaN for words it does not read. */
    public static double typedAsk(String typed) { return FinancesScreen.askFromWords(typed); }

    /** The player's order at this place in the fund's list, as its row words it. */
    public static String orderWords(ham.citybuildersim.Game game, int i) { return FundScreen.orderWords(game, game.getFund().getHandOrders().get(i), false); }

    /** The unit a bank's balance sheet is drawn in. */
    public static ham.citybuildersim.Formats.Unit bankSheetUnit(ham.citybuildersim.Bank bank) { return BankScreen.sheetUnit(bank); }

    private final UserInterface ui;
    private final VBox column;
    private final Scene scene;
    private List<Node> kept = List.of();

    /** The window's width in KeptCheck's pictures: the header is laid out across it. */
    public static final double HEADER_WIDTH = 1600;

    /** The window's height: the rail is laid out down it. */
    public static final double RAIL_HEIGHT = 900;

    private final Scene headerScene, railScene;
    private List<Node> keptHeader = List.of(), keptRail = List.of();
    private Kept.Pool[] keptPools;

    /** The two panels' scenes (UP2, slice 2b): the city panel's 290 wide, the construction panel's 280 (the inbox's list, a third, went with UX23). */
    public static final double PANEL_HEIGHT = 900;
    private final Scene cityScene, sitesScene;
    private List<Node> keptCity = List.of(), keptSites = List.of();
    private Kept.Pool[] keptPanelPools;

    /** The construction tab (its own width, the strip's height), on a scene of its own (UP7; the drawer's bar beside it went with the drawer, UX3). */
    private final Scene tabScene;
    private List<Node> keptTab = List.of();
    private Kept.Pool keptTabPool;

    /** The bench on a city: the window's object with no stage, its menu column in a scene of its own. */
    public KeptBench(Game game) {
        Palette.Fonts.load();
        ui = new UserInterface(game);
        column = new VBox(10);
        column.setAlignment(Pos.TOP_CENTER);
        column.setPadding(new Insets(8, 0, 14, 0));
        column.setStyle("-fx-background-color: " + Palette.STAGE + ";");
        ui.rootMenu = column;
        ui.currentScreen = "showPopulationInfoMenu";
        scene = new Scene(column, WIDTH, 900);
        ui.applyTheme(scene);
        // The chrome's containers, made as start() makes them (UserInterface.headerBox() and railBox()).
        ui.header = UserInterface.headerBox();
        ui.tabRail = UserInterface.railBox();
        headerScene = new Scene(ui.header, HEADER_WIDTH, Palette.HEADER);
        railScene = new Scene(ui.tabRail, Palette.RAIL, RAIL_HEIGHT);
        ui.applyTheme(headerScene);
        ui.applyTheme(railScene);
        // ...and the two panels' (UserInterface.cityPanelBox() and constructionPanelBox()).
        ui.cityPanel = UserInterface.cityPanelBox();
        ui.constructionPanel = UserInterface.constructionPanelBox();
        cityScene = new Scene(ui.cityPanel, 290, PANEL_HEIGHT);
        sitesScene = new Scene(ui.constructionPanel, 280, PANEL_HEIGHT);
        ui.applyTheme(cityScene);
        ui.applyTheme(sitesScene);
        // ...and the construction tab (UserInterface.constructionTabBox()).
        ui.constructionTab = UserInterface.constructionTabBox();
        // The building chip in the strip since UX2 (the stage's 44 px right-edge tab until then): a strip's height, room for its row.
        tabScene = new Scene(ui.constructionTab, 160, Palette.HEADER);
        ui.applyTheme(tabScene);
    }

    /** People's page drawn kept from its pool (the first draw makes every node): the draw's own milliseconds. */
    public double drawKept() {
        long t = System.nanoTime();
        Kept.draw(ui.peopleScreen.pool, () -> ui.peopleScreen.drawPage(false));
        return (System.nanoTime() - t) / 1e6;
    }

    /** The nodes the last kept draw made new. */
    public int lastMade() {
        return ui.peopleScreen.pool.lastMade();
    }

    /** The nodes the last kept draw handed back. */
    public int lastKept() {
        return ui.peopleScreen.pool.lastKept();
    }

    /** The page's top node, kept or not: the same object from one kept draw to the next. */
    public Node top() {
        return column.getChildren().isEmpty() ? null : column.getChildren().get(0);
    }

    /**
     * The page built new in place of the kept one (no pool, every node new) and laid out, as every
     * redraw was before UP4: {its draw ms, CSS ms, layout ms}. restoreKept() puts the kept one back.
     */
    public double[] showFresh() throws Exception {
        kept = new ArrayList<>(column.getChildren());
        long t = System.nanoTime();
        ui.peopleScreen.drawPage(false);
        double ms = (System.nanoTime() - t) / 1e6;
        double[] p = passes();
        return new double[]{ms, p[0], p[1]};
    }

    /** The kept page back in the column, as it was, and laid out. */
    public void restoreKept() throws Exception {
        ui.setPage(kept.toArray(new Node[0]));
        passes();
        kept = List.of();
        release(scene);
    }

    /**
     * One figure on the page made wrong: the first label whose words hold a digit gets a "9" in
     * front (KeptCheck's proof that its comparison sees one wrong figure, and that the next kept
     * draw sets it right). Returns what it said, or null when the page has no figure.
     */
    public String spoil() {
        return spoil(new ArrayList<>(column.getChildren()));
    }

    private static String spoil(List<Node> nodes) {
        for (Node n : nodes) {
            if (n instanceof Labeled l && l.getText() != null && l.getText().matches(".*\\d.*")) {
                String was = l.getText();
                l.setText("9" + was);
                return was;
            }
            List<Node> inner = new ArrayList<>();
            if (n instanceof Labeled l && l.getGraphic() != null) inner.add(l.getGraphic());
            if (n instanceof Pane p) inner.addAll(p.getChildren());
            if (n instanceof Group g) inner.addAll(g.getChildren());
            if (n instanceof ScrollPane sp && sp.getContent() != null) inner.add(sp.getContent());
            String s = spoil(inner);
            if (s != null) return s;
        }
        return null;
    }

    /** A "details" fold opened or closed, as its toggle would (the next draw shows it). */
    public void details(String name, boolean open) {
        if (open) ui.peopleScreen.detailsOpen.add(name);
        else ui.peopleScreen.detailsOpen.remove(name);
    }

    /** The month card's year view on or off. */
    public void yearView(boolean on) {
        ui.peopleScreen.yearView = on;
    }

    /* =====================================================================
       THE CHROME (UP2): the header and the rail, kept and built new
       ===================================================================== */

    /**
     * The header and the rail drawn kept, from their pools (the first draw makes every node): the
     * draw's own milliseconds. The real refreshHeader() and refreshTabRail(), in the order the
     * window draws them.
     */
    public double drawChromeKept() {
        long t = System.nanoTime();
        ui.refreshHeader();
        ui.refreshTabRail();
        return (System.nanoTime() - t) / 1e6;
    }

    /** The envelope drawn on its own, as a notice read elsewhere draws it (refreshInboxButton()). */
    public double drawEnvelope() {
        long t = System.nanoTime();
        ui.refreshInboxButton();
        return (System.nanoTime() - t) / 1e6;
    }

    /** The nodes the last draws of each pool made new and handed back: {header made, kept, envelope made, kept, rail made, kept}. */
    public int[] chromeCounts() {
        return new int[]{ui.headerPool.lastMade(), ui.headerPool.lastKept(), ui.inboxPool.lastMade(), ui.inboxPool.lastKept(),
                ui.railPool.lastMade(), ui.railPool.lastKept()};
    }

    /** The header's top nodes and the rail's, in order: the same objects from one kept draw to the next. */
    public List<Node> chromeTops() {
        List<Node> out = new ArrayList<>(ui.header.getChildren());
        out.addAll(ui.tabRail.getChildren());
        return out;
    }

    /**
     * The chrome built new in place of the kept one - the pools swapped for empty ones, so every node
     * is made again, as every redraw did before UP2 - and laid out: {its draw ms, CSS ms, layout ms}.
     * restoreKeptChrome() puts the kept nodes and pools back.
     */
    public double[] showFreshChrome() throws Exception {
        keptHeader = new ArrayList<>(ui.header.getChildren());
        keptRail = new ArrayList<>(ui.tabRail.getChildren());
        keptPools = new Kept.Pool[]{ui.headerPool, ui.inboxPool, ui.railPool};
        ui.headerPool = new Kept.Pool();
        ui.inboxPool = new Kept.Pool();
        ui.railPool = new Kept.Pool();
        long t = System.nanoTime();
        ui.refreshHeader();
        ui.refreshTabRail();
        double ms = (System.nanoTime() - t) / 1e6;
        double[] p = chromePasses();
        return new double[]{ms, p[0], p[1]};
    }

    /** The kept chrome back where it was, with its pools, and laid out. */
    public void restoreKeptChrome() throws Exception {
        ui.headerPool = keptPools[0];
        ui.inboxPool = keptPools[1];
        ui.railPool = keptPools[2];
        ui.header.getChildren().setAll(keptHeader);
        ui.tabRail.getChildren().setAll(keptRail);
        chromePasses();
        keptHeader = keptRail = List.of();
        keptPools = null;
        release(headerScene, railScene);
    }

    /**
     * Both chrome scenes' CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}, summed.
     * The animations a draw started (the month figure's pop) are run to their ends first: a scene with
     * no window has no pulses to run them, and a chrome built new starts none.
     */
    public double[] chromePasses() throws Exception {
        finishAnimations(ui.header);
        finishAnimations(ui.tabRail);
        double[] a = passes(headerScene, ui.header), b = passes(railScene, ui.tabRail);
        return new double[]{a[0] + b[0], a[1] + b[1]};
    }

    private static void finishAnimations(Node n) {
        javafx.animation.Animation a = Kept.animationOf(n);
        if (a != null && a.getStatus() != javafx.animation.Animation.Status.STOPPED) {
            a.jumpTo(a.getTotalDuration());
            a.stop();
        }
        if (n instanceof Region r && !(n instanceof Control)) for (Node k : r.getChildrenUnmodifiable()) finishAnimations(k);
    }

    /** The header's signature, then the rail's, a line a node (see signature()). */
    public List<String> chromeSignature() {
        List<String> out = new ArrayList<>();
        out.add("--- header ---");
        for (Node n : ui.header.getChildren()) sign(n, "", out);
        out.add("--- rail ---");
        for (Node n : ui.tabRail.getChildren()) sign(n, "", out);
        return out;
    }

    /** The header's pixels and the rail's, each as pixels() gives them: {header, rail}. */
    public int[][] chromePixels() {
        return new int[][]{pixelsOf(ui.header), pixelsOf(ui.tabRail)};
    }

    private static int[] pixelsOf(Node root) {
        WritableImage img = root.snapshot(null, null);
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        int[] out = new int[2 + w * h];
        out[0] = w;
        out[1] = h;
        img.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), out, 2, w);
        return out;
    }

    /** One figure in the header made wrong: the first label with a digit gets a "9" in front (see spoil()). */
    public String spoilHeader() {
        return spoil(new ArrayList<>(ui.header.getChildren()));
    }

    /** The clock as the header shows it: running or stopped, and the line saying why it stopped itself (null for none). */
    public void clock(boolean running, String pausedBecause) {
        ui.clockRunning = running;
        ui.pausedBecause = pausedBecause;
    }

    /** What runs at the moment a Finances draw reads its alert bands, null for nothing: the harness's look at the rate the bands are read on (KBQ1). */
    public static void onBandsRead(Runnable r) { FinancesScreen.bandsRead = r; }

    /** Whether the pages are drawn in their panel form (UX10): the bench has no frame to lay the panel, so it is told (UserInterface.narrowNow()). */
    public void narrow(boolean panel) { ui.benchNarrow = panel; }

    /** The speed's rung (an index into the ladder, 0 to 8). */
    public void speed(int rung) {
        ui.speedIndex = rung;
    }

    /** The screen on show, by the name its clearMenu() call gives: the rail lights its tab; a game menu hides the rail and the clock. */
    public void screen(String name) {
        ui.currentScreen = name;
    }

    /** A node of the header's that can take the focus (the play button), given it; whether the scene has it. */
    public boolean focusPlay() {
        Node b = firstButton(ui.header);
        if (b == null) return false;
        b.requestFocus();
        return headerScene.getFocusOwner() == b;
    }

    private static Node firstButton(Node n) {
        if (n instanceof ButtonBase) return n;
        if (n instanceof ScrollPane sp && sp.getContent() != null) return firstButton(sp.getContent());
        if (n instanceof Region r && !(n instanceof Control)) {
            for (Node k : r.getChildrenUnmodifiable()) {
                Node b = firstButton(k);
                if (b != null) return b;
            }
        }
        return null;
    }

    /** Whether the focus is on a node inside the header (the header itself is the scene's root here, where the draw puts the focus). */
    public boolean headerHasFocus() {
        Node owner = headerScene.getFocusOwner();
        if (owner == ui.header) return false;
        for (Node n = owner; n != null; n = n.getParent()) if (n == ui.header) return true;
        return false;
    }

    /**
     * A draw of one pool inside a draw of another (the header's draw reaches the envelope's) gives each its
     * own nodes: the outer's three are handed back to it at the next round, the inner's one to the inner
     * pool - drawn on its own, as a notice read elsewhere draws the envelope - and nothing is made new.
     */
    public static boolean nestedDrawsKeepEach() {
        Kept.Pool outer = new Kept.Pool(), inner = new Kept.Pool();
        Node[] first = new Node[4], second = new Node[4];
        for (int round = 0; round < 2; round++) {
            Node[] into = round == 0 ? first : second;
            Kept.draw(outer, () -> {
                into[0] = Kept.label("a");
                Kept.draw(inner, () -> into[1] = Kept.label("b"));
                into[2] = Kept.label("c");
            });
            Kept.draw(inner, () -> into[3] = Kept.label("b"));
        }
        for (int i = 0; i < first.length; i++) if (first[i] == null || first[i] != second[i]) return false;
        return first[1] == first[3] && outer.lastMade() == 0 && inner.lastMade() == 0 && !Kept.drawing();
    }

    /* =====================================================================
       THE TWO PANELS (UP2, slice 2b): the city panel and the construction panel
       ===================================================================== */

    /** The two drawn kept, from their pools (the first draw makes every node): the draws' own milliseconds. */
    public double drawPanelsKept() {
        long t = System.nanoTime();
        ui.summaryScreen.refreshCityPanel();
        ui.refreshConstructionPanel();
        return (System.nanoTime() - t) / 1e6;
    }

    /** The nodes the last draws of the two made new and handed back: {city made, kept, construction made, kept}. */
    public int[] panelCounts() {
        return new int[]{ui.cityPool.lastMade(), ui.cityPool.lastKept(), ui.sitesPool.lastMade(), ui.sitesPool.lastKept()};
    }

    /** The panels' top nodes, in order: the same objects from one kept draw to the next. */
    public List<Node> panelTops() {
        List<Node> out = new ArrayList<>(ui.cityPanel.getChildren());
        out.addAll(ui.constructionPanel.getChildren());
        return out;
    }

    /**
     * The two built new in place of the kept ones - their pools swapped for empty ones, so every
     * node is made again, as every redraw did before UP2 - and laid out: {draw ms, CSS ms, layout ms}.
     * restoreKeptPanels() puts the kept nodes and pools back.
     */
    public double[] showFreshPanels() throws Exception {
        keptCity = new ArrayList<>(ui.cityPanel.getChildren());
        keptSites = new ArrayList<>(ui.constructionPanel.getChildren());
        keptPanelPools = new Kept.Pool[]{ui.cityPool, ui.sitesPool};
        ui.cityPool = new Kept.Pool();
        ui.sitesPool = new Kept.Pool();
        long t = System.nanoTime();
        ui.summaryScreen.refreshCityPanel();
        ui.refreshConstructionPanel();
        double ms = (System.nanoTime() - t) / 1e6;
        double[] p = panelPasses();
        return new double[]{ms, p[0], p[1]};
    }

    /** The kept panels back where they were, with their pools, and laid out. */
    public void restoreKeptPanels() throws Exception {
        ui.cityPool = keptPanelPools[0];
        ui.sitesPool = keptPanelPools[1];
        ui.cityPanel.getChildren().setAll(keptCity);
        ui.constructionPanel.getChildren().setAll(keptSites);
        panelPasses();
        keptCity = keptSites = List.of();
        keptPanelPools = null;
        release(cityScene, sitesScene);
    }

    /** The two scenes' CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}, summed. */
    public double[] panelPasses() throws Exception {
        double[] a = passes(cityScene, ui.cityPanel), b = passes(sitesScene, ui.constructionPanel);
        return new double[]{a[0] + b[0], a[1] + b[1]};
    }

    /** The two panels' signatures, one after the other, a line a node (see signature()). */
    public List<String> panelSignature() {
        List<String> out = new ArrayList<>();
        out.add("--- city panel ---");
        for (Node n : ui.cityPanel.getChildren()) sign(n, "", out);
        out.add("--- construction panel ---");
        for (Node n : ui.constructionPanel.getChildren()) sign(n, "", out);
        return out;
    }

    /** The two panels' pixels, each as pixels() gives them: {city, construction}. */
    public int[][] panelPixels() {
        return new int[][]{pixelsOf(ui.cityPanel), pixelsOf(ui.constructionPanel)};
    }

    /** One figure in the city panel made wrong: the first label with a digit gets a "9" in front (see spoil()). */
    public String spoilPanel() {
        return spoil(new ArrayList<>(ui.cityPanel.getChildren()));
    }

    /** The native Letters page's nodes, walked by the same identity measure as the other kept pages. */
    public static List<Node> lettersNodes(AlertsBench alerts) throws Exception {
        return FollowBench.fx(() -> nodesUnder(alerts.frame.ui.rootMenu));
    }

    /** Both readings of the native page; KeptCheck applies its usual signature and pixel laws. */
    public record LettersComparison(List<String> kept, List<String> fresh, int[] keptPixels, int[] freshPixels) { }

    /**
     * The actual Letters page against the same screen code drawn with an empty pool in its native frame.
     * Restore the original nodes and boxes without drawing them again: a bad retained value must stay bad.
     */
    public static LettersComparison lettersAgainstNew(AlertsBench alerts) throws Exception {
        UserInterface window = alerts.frame.ui;
        List<Node> original = FollowBench.fx(() -> new ArrayList<>(window.rootMenu.getChildren()));
        java.util.Map<Pane, List<Node>> boxes = new java.util.IdentityHashMap<>();
        List<String> kept = FollowBench.fx(() -> {
            for (Node node : original) boxesOf(node, boxes);
            return signLines(window.rootMenu);
        });
        int[] keptPixels = FollowBench.fx(() -> pixelsOf(window.rootMenu));
        double position = FollowBench.fx(() -> window.menuScroller.getVvalue());
        try {
            Method page = AlertsScreen.class.getDeclaredMethod("page");
            page.setAccessible(true);
            alerts.frame.act(() -> Kept.draw(new Kept.Pool(), () -> {
                try { page.invoke(window.alertsScreen); }
                catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
            }));
            return FollowBench.fx(() -> new LettersComparison(kept, signLines(window.rootMenu), keptPixels, pixelsOf(window.rootMenu)));
        } finally {
            alerts.frame.act(() -> {
                window.setPage(original.toArray(Node[]::new));
                for (var box : boxes.entrySet()) Kept.set(box.getKey().getChildren(), box.getValue());
                window.menuScroller.setVvalue(position);
            });
        }
    }

    /** The city panel's mode: Dashboard or Summary, and whether the header's chip opened it on NEEDS YOU (which draws Summary). */
    public void cityMode(boolean dashboard, boolean needsView) {
        ui.prefs.setPanelDashboard(dashboard);
        ui.summaryScreen.needsView = needsView;
    }

    /** One dashboard section opened or folded, as its header's click would. */
    public void section(String key, boolean open) {
        if (open) ui.summaryScreen.panelOpen.add(key);
        else ui.summaryScreen.panelOpen.remove(key);
    }

    /** "Open all" or "close all", as the dashboard's links do. */
    public void sectionsAll(boolean open) {
        if (open) ui.summaryScreen.panelOpen.addAll(java.util.Arrays.asList(SummaryScreen.PANEL_SECTIONS));
        else ui.summaryScreen.panelOpen.clear();
    }

    /** The first node of the city panel with a hover look given by code (a summary row), or null. */
    public Node firstHoverInCityPanel() {
        for (Node n : ui.cityPanel.getChildren()) {
            Node h = firstHover(n);
            if (h != null) return h;
        }
        return null;
    }

    private static Node firstHover(Node n) {
        if (n.getOnMouseEntered() != null) return n;
        List<Node> inner = new ArrayList<>();
        if (n instanceof Region r && !(n instanceof Control)) inner.addAll(r.getChildrenUnmodifiable());
        if (n instanceof ScrollPane sp && sp.getContent() != null) inner.add(sp.getContent());
        for (Node k : inner) {
            Node h = firstHover(k);
            if (h != null) return h;
        }
        return null;
    }

    /** The city panel's scroller (kept: the same object from one draw to the next). */
    public ScrollPane cityScroller() {
        for (Node n : ui.cityPanel.getChildren()) if (n instanceof ScrollPane sp) return sp;
        return null;
    }

    /** Every kept node of the chrome let go, as anotherCity() lets them go: the next draw makes them all new. */
    public void forgetChrome() {
        ui.forgetChrome();
    }

    /** The header's i-th child (the clock, the money block, the row of tiles, the rating and inbox). */
    public Node headerChild(int i) {
        return ui.header.getChildren().get(i);
    }

    /** The rail's i-th child (a destination's button, or the gap, the minimap, Menu). */
    public Node railChild(int i) {
        return ui.tabRail.getChildren().get(i);
    }

    /** The pointer put over a node, or taken off it, as the scene's own mouse handling does (Node.setHover). */
    public static void hover(Node n, boolean on) throws ReflectiveOperationException {
        Method m = Node.class.getDeclaredMethod("setHover", boolean.class);
        m.setAccessible(true);
        m.invoke(n, on);
    }

    /* =====================================================================
       CITY HISTORY (KP1): the page kept and built new, and the hands on its choices
       ===================================================================== */

    private List<Node> keptHistory = List.of();
    private Kept.Pool keptHistoryPool;
    /** What a page built new took from the charts the kept page holds: their pools, their chips, and where they sat. */
    private Kept.Pool[] keptChipPools;
    private List<List<Node>> keptLegend = new ArrayList<>(), keptRanges = new ArrayList<>();
    /** ...and the picker's topics and groups (UX23-C), drawn in the same pool as the chips. */
    private List<List<Node>> keptTopics = new ArrayList<>(), keptGroups = new ArrayList<>();
    private javafx.scene.Parent[] chartParents;
    private int[] chartAt;

    /**
     * City History's stage: the screen's name (its scroller is filed under it), the first-visit preset
     * (showHistoryMenu() hands it over, and the bench draws the page itself), the window's scroller the
     * page's height reads, and a stack for the chart's full screen to go in.
     */
    private void historyStage() {
        historyEnsure();
        ui.currentScreen = "showHistoryMenu";
    }

    /** ...without naming the screen on show: the real show methods name it themselves, and arriving is not being there. */
    private void historyEnsure() {
        if (!ui.historyScreen.historySeeded) {
            ui.historyScreen.historySeeded = true;
            ui.historyScreen.historyPicked.addAll(java.util.Arrays.asList(HistoryScreen.PRESETS[0].keys()));
        }
        ensureWindow();
    }

    /** The window a page reads: the stand-in scroller its height follows, and the stack a full screen goes in. */
    private void ensureWindow() {
        if (ui.menuScroller == null) {
            ScrollPane window = new ScrollPane();
            window.resize(WIDTH, 900);
            ui.menuScroller = window;
        }
        if (ui.windowStack == null) ui.windowStack = new javafx.scene.layout.StackPane();
    }

    /** City History drawn kept from its pool (the first draw makes every node): the draw's own milliseconds. */
    public double drawHistoryKept() {
        historyStage();
        long t = System.nanoTime();
        Kept.draw(ui.historyScreen.pool, () -> ui.historyScreen.drawPage(false));
        return (System.nanoTime() - t) / 1e6;
    }

    /** The nodes the last kept draw of City History made new and handed back: {made, kept}. */
    public int[] historyCounts() {
        return new int[]{ui.historyScreen.pool.lastMade(), ui.historyScreen.pool.lastKept()};
    }

    /** The page's top nodes (the frame and its scroller), kept or not: the same objects from one kept draw to the next. */
    public List<Node> historyTop() {
        return new ArrayList<>(column.getChildren());
    }

    /** The charts the page holds, for scene and parent checks: the big chart alone (the two pinned ones went with UX23's page). */
    public List<Node> historyCharts() {
        List<Node> out = new ArrayList<>();
        for (TimeChart c : ui.historyScreen.charts()) if (c != null) out.add(c);
        return out;
    }

    /**
     * City History built new in place of the kept page - its pool and the big chart's chips' pool swapped for
     * empty ones, so every node is made again, as every redraw was before KP1 - and laid out: {its draw ms,
     * CSS ms, layout ms}. The charts are the screen's own and shared by both pages, so a page built new takes
     * them off the kept one; restoreKeptHistory() puts them back.
     */
    public double[] showFreshHistory() throws Exception {
        historyStage();
        HistoryScreen screen = ui.historyScreen;
        TimeChart[] charts = screen.charts();
        keptHistory = new ArrayList<>(column.getChildren());
        keptHistoryPool = screen.pool;
        keptChipPools = new Kept.Pool[charts.length];
        keptLegend = new ArrayList<>();
        keptRanges = new ArrayList<>();
        keptTopics = new ArrayList<>();
        keptGroups = new ArrayList<>();
        chartParents = new javafx.scene.Parent[charts.length];
        chartAt = new int[charts.length];
        for (int i = 0; i < charts.length; i++) {
            TimeChart c = charts[i];
            if (c == null) {
                keptLegend.add(List.of());
                keptRanges.add(List.of());
                keptTopics.add(List.of());
                keptGroups.add(List.of());
                continue;
            }
            chartParents[i] = c.getParent();
            chartAt[i] = chartParents[i] == null ? -1 : chartParents[i].getChildrenUnmodifiable().indexOf(c);
            keptChipPools[i] = c.chipPool;
            keptLegend.add(new ArrayList<>(c.legend.getChildren()));
            keptRanges.add(new ArrayList<>(c.ranges.getChildren()));
            keptTopics.add(new ArrayList<>(c.topics.getChildren()));
            keptGroups.add(new ArrayList<>(c.groups.getChildren()));
            c.chipPool = new Kept.Pool();
        }
        screen.pool = new Kept.Pool();
        long t = System.nanoTime();
        Kept.draw(screen.pool, () -> screen.drawPage(false));
        double ms = (System.nanoTime() - t) / 1e6;
        double[] p = passes();
        return new double[]{ms, p[0], p[1]};
    }

    /** The kept page back in the column with its pool, the charts back in the boxes that held them, and laid out. */
    public void restoreKeptHistory() throws Exception {
        HistoryScreen screen = ui.historyScreen;
        screen.pool = keptHistoryPool;
        TimeChart[] charts = screen.charts();
        ui.setPage(keptHistory.toArray(new Node[0]));
        for (int i = 0; i < charts.length; i++) {
            TimeChart c = charts[i];
            if (c == null || keptChipPools[i] == null) continue;
            c.chipPool = keptChipPools[i];
            Kept.set(c.legend.getChildren(), keptLegend.get(i));
            Kept.set(c.ranges.getChildren(), keptRanges.get(i));
            Kept.set(c.topics.getChildren(), keptTopics.get(i));
            Kept.set(c.groups.getChildren(), keptGroups.get(i));
            if (chartParents[i] instanceof Pane box && c.getParent() != box) {
                box.getChildren().add(Math.max(0, Math.min(chartAt[i], box.getChildren().size())), c);
            }
        }
        passes();
        keptHistory = List.of();
        keptHistoryPool = null;
        keptChipPools = null;
        keptLegend.clear();
        keptRanges.clear();
        keptTopics.clear();
        keptGroups.clear();
        chartParents = null;
        chartAt = null;
        release(scene);
    }

    /**
     * Repeat layout until quiet, including a scroller whose changed content invalidated its bars.
     */
    public void settle() throws Exception {
        settlePasses();
        // A scroller works out its bars when it is laid out, and a bar that comes or goes narrows or widens everything in it: a kept scroller whose page
        // has grown or shrunk by hundreds of pixels since it was last settled was left a layout behind a new one (its page 13 px too wide, or too
        // narrow). Such a scroller is laid out again, and the page settled again (KP5, slice D).
        boolean kicked = false;
        for (ScrollPane sp : scrollersOnPage()) {
            double h = sp.getContent() == null ? 0 : sp.getContent().getLayoutBounds().getHeight();
            Object was = sp.getProperties().put(SETTLED_HEIGHT, h);
            if (was instanceof Double d && Math.abs(d - h) > 400) {
                sp.requestLayout();
                kicked = true;
            }
        }
        if (kicked) settlePasses();
    }

    /** The key a scroller keeps the height its content had when the page was last settled, in its properties. */
    private static final String SETTLED_HEIGHT = "keptbench.settledHeight";

    private List<ScrollPane> scrollersOnPage() {
        List<ScrollPane> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof ScrollPane sp) out.add(sp);
        });
        return out;
    }

    private void settlePasses() throws Exception {
        int was = signature().hashCode();
        int quiet = 0;
        for (int i = 0; i < SETTLE_PASSES; i++) {
            passes();
            int now = signature().hashCode();
            // Two quiet passes in a row (KP5, slice D): the scroller under a frame takes its height from the frame's, and a frame whose
            // height moves a pass after its children stop moving was read as settled at the first quiet pass - a first draw, and now
            // and then a month, then differed by a few pixels in the frame's column from a page that had been through one pass more.
            if (now == was) {
                if (++quiet >= QUIET_PASSES) return;
            } else {
                quiet = 0;
            }
            was = now;
        }
    }

    /** The most layout passes settle() runs, and the quiet ones in a row it takes to stop. */
    private static final int SETTLE_PASSES = 10, QUIET_PASSES = 2;

    /** One figure on City History made wrong: the first label whose words hold a digit gets a "9" in front (see spoil()). */
    public String spoilHistory() {
        return spoil(new ArrayList<>(column.getChildren()));
    }

    /**
     * Finish page animations and their handlers before layout, as a real pulse does on a window.
     */
    public void finishPageAnimations() {
        each(column, KeptBench::finishOne);
    }

    private static void finishOne(Node n) {
        javafx.animation.Animation a = Kept.animationOf(n);
        if (a != null && a.getStatus() != javafx.animation.Animation.Status.STOPPED) {
            a.jumpTo(a.getTotalDuration());
            a.stop();
            if (a.getOnFinished() != null) a.getOnFinished().handle(new javafx.event.ActionEvent());
        }
    }

    /** `f` on a node and everything under it, through the scroller's content and a label's graphic too. */
    private static void each(Node n, java.util.function.Consumer<Node> f) {
        f.accept(n);
        if (n instanceof Labeled l && l.getGraphic() != null) each(l.getGraphic(), f);
        if (n instanceof ScrollPane sp && sp.getContent() != null) each(sp.getContent(), f);
        if (n instanceof Group g) for (Node k : new ArrayList<>(g.getChildren())) each(k, f);
        if (n instanceof Region r && !(n instanceof Control)) for (Node k : new ArrayList<>(r.getChildrenUnmodifiable())) each(k, f);
    }

    private int graphicMoves;

    /** Every graphic of a label on the page now watched for entering or leaving the scene: how many are watched. */
    public int watchGraphics() {
        int[] n = {0};
        each(column, node -> {
            if (node instanceof Labeled l && l.getGraphic() != null) {
                l.getGraphic().sceneProperty().addListener((o, was, now) -> graphicMoves++);
                n[0]++;
            }
        });
        return n[0];
    }

    /** How many times a watched graphic left or entered the scene since this was last asked. */
    public int graphicMoves() {
        int moves = graphicMoves;
        graphicMoves = 0;
        return moves;
    }

    /** The first node of this class under the page, or null. */
    private <T extends Node> T first(Class<T> type) {
        List<T> found = new ArrayList<>();
        each(column, n -> {
            if (found.isEmpty() && type.isInstance(n)) found.add(type.cast(n));
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /* ----- the hands on what reshapes the page ----- */

    /** A line ticked or unticked, as its chip would (the next draw shows it). */
    public void historyPick(String key, boolean on) {
        if (on) ui.historyScreen.historyPicked.add(key);
        else ui.historyScreen.historyPicked.remove(key);
    }

    /** Exactly these lines drawn, none hidden (what "clear all" and a preset leave). */
    public void historyPickOnly(String... keys) {
        ui.historyScreen.historyPicked.clear();
        ui.historyScreen.historyPicked.addAll(java.util.Arrays.asList(keys));
        ui.historyScreen.hiddenLines.clear();
    }

    /** How many presets there are. */
    public static int historyPresets() {
        return HistoryScreen.PRESETS.length;
    }

    /** The i-th preset pressed, as its chip would (the lines it names, none hidden). */
    public void historyPreset(int i) {
        historyPickOnly(HistoryScreen.PRESETS[i].keys());
    }

    /** The picker's group (by name) a line is in. */
    public String historyGroupOf(String key) {
        return ui.historyScreen.traceFor(key).group();
    }

    /** A group of the big chart's picker opened or closed, as its heading would (the chart's setup keeps it; the next draw shows it; UX23-C). */
    public void historyGroup(String group, boolean open) {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big != null) big.setup().openGroup(group, open);
    }

    /** A fold of the page opened or closed ("hard times", "goods"), as its toggle would. */
    public void historyFold(String key, boolean open) {
        if (open) ui.historyScreen.folds.add(key);
        else ui.historyScreen.folds.remove(key);
    }

    /** The big chart on a log scale or off, as the chip would; why it cannot be drawn, or null when it can. */
    public String historyLog(boolean on) {
        ui.historyScreen.historyLog = on;
        return ui.historyScreen.logRefusal(ui.game.getHistorySave());
    }

    /** Real GDP's layers on or off, as the chip would. */
    public void historyLayers(boolean on) {
        ui.historyScreen.gdpLayers = on;
    }

    /** The legend chip i of the big chart clicked, as the pointer would (it hides or shows the line); false when it has none. */
    public boolean historyLegendClick(int i) {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big == null || i < 0 || i >= big.legend.getChildren().size()) return false;
        Node chip = big.legend.getChildren().get(i);
        fireMouse(chip, javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
        return true;
    }

    /** The big chart's picker opened or closed, as "+ a series" would, and its search box typed into (UX23-C). */
    public void historyPicker(boolean open, String typed) {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big == null) return;
        big.openPicker(open);
        if (typed != null) big.filterBox.setText(typed);
    }

    /** Whether the big chart's picker is drawn open (UX23-C). */
    public boolean historyPickerShown() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big != null && big.pickerShown();
    }

    /** What the big chart's picker's search box says (UX23-C). */
    public String historyPickerTyped() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? "" : big.filterBox.getText();
    }

    /** The open picker's nodes: its box, topics, groups and rows (UX23-C). */
    public List<Node> historyPickerNodes() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? List.of() : big.pickerNodes();
    }

    /** How many nodes the big chart's own pool (its legend and picker) made at its last draw (UX23-C). */
    public int historyChartMade() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? -1 : big.chipPool.lastMade();
    }

    /** The series the open picker shows a row for (UX23-C). */
    public List<String> historyPickerRows() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? List.of() : big.pickerRows();
    }

    /** The big chart's legend chips, as they are now. */
    public List<Node> historyLegend() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? List.of() : new ArrayList<>(big.legend.getChildren());
    }

    /** The tooltip installed on a node (the object, to see it is the same one from month to month), or null. */
    public static Object tooltipOf(Node n) {
        return Kept.tipOf(n);
    }

    /** The big chart's range buttons, as they are now. */
    public List<Node> historyRanges() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? List.of() : new ArrayList<>(big.ranges.getChildren());
    }

    /** How many lines the legend has switched off. */
    public int historyHidden() {
        return ui.historyScreen.hiddenLines.size();
    }

    /** The chart's window moved to these months, as a drag or an episode's row would. */
    public void historyWindow(double from, double to) {
        ui.historyScreen.chartWindow.setWindow(from, to);
    }

    /** The chart's window on one of its ranges (a number of months, as ChartModel.RANGES gives them, or ChartModel.ALL), as a range button would. */
    public void historyRange(int months) {
        ui.historyScreen.chartWindow.showRange(months);
    }

    /** The window as it is: {first month shown, last month shown}. */
    public int[] historyWindow() {
        return new int[]{ui.historyScreen.chartWindow.firstMonthShown(), ui.historyScreen.chartWindow.lastMonthShown()};
    }

    /** The history's ends: {first month, last month}. */
    public int[] historyBounds() {
        List<Integer> axis = ui.game.getHistorySave().getMonth();
        return new int[]{axis.get(0), axis.get(axis.size() - 1)};
    }

    /** The first named episode's span with a year either side, as moveChartTo(episode) would put the window, or null when the city has none. */
    public double[] historyEpisodeSpan() {
        List<ham.citybuildersim.YearBook.Episode> episodes = ham.citybuildersim.ChartModel.episodes(ui.game.getHistorySave());
        if (episodes.isEmpty()) return null;
        ham.citybuildersim.YearBook.Episode e = episodes.get(0);
        return new double[]{e.fromMonth() - 12, e.toMonth() + 12};
    }

    /** The chart's full screen on or off, as its button would (the page is drawn by the caller). */
    public void historyFull(boolean on) {
        ui.historyScreen.setChartFull(on, false);
    }

    /** The year book's card shown (with this said) or put away (null), without writing a book. */
    public void historyBook(String said) {
        ui.historyScreen.bookExportSaid = said;
    }

    /* ----- the pointer on the big chart ----- */

    /** The pointer moved over the big chart's plot, as the toolkit would: a MOUSE_MOVED fired on the canvas; whether the chart now shows its crosshair. */
    public boolean historyHoverPlot() {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big == null) return false;
        fireMouse(big.plot, javafx.scene.input.MouseEvent.MOUSE_MOVED, big.plot.getWidth() / 2, big.plot.getHeight() / 2,
                javafx.scene.input.MouseButton.NONE, 0);
        return big.hovering();
    }

    /** Whether the big chart shows its crosshair. */
    public boolean historyHovering() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big != null && big.hovering();
    }

    private static void fireMouse(Node target, javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y,
                                  javafx.scene.input.MouseButton button, int clicks) {
        javafx.event.Event.fireEvent(target, mouse(type, x, y, button, clicks));
    }

    private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y,
                                                       javafx.scene.input.MouseButton button, int clicks) {
        return new javafx.scene.input.MouseEvent(type, x, y, x, y, button, clicks,
                false, false, false, false, button == javafx.scene.input.MouseButton.PRIMARY, false, false,
                false, false, true, null);
    }

    /* ----- the real show methods, for what the clock decides (the count-up) ----- */

    /** The speed ladder, as the clock steps along it. */
    public static double[] speedLadder() {
        return UserInterface.SPEEDS.clone();
    }

    /** The fastest speed a figure still counts up at. */
    public static double countUpTop() {
        return UserInterface.COUNT_UP_TOP;
    }

    /** People shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). */
    public void showPeople() {
        ui.peopleScreen.showPopulationInfoMenu();
    }

    /** City History shown, as the rail's tab or a month landing shows it. */
    public void showHistory() {
        historyEnsure();
        ui.historyScreen.showHistoryMenu();
    }

    /** People forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetPeople() {
        ui.peopleScreen.forget();
    }

    /** City History forgotten, as another city opened would leave it. */
    public void forgetHistory() {
        ui.historyScreen.forget();
    }

    /** The count-up last started on LIVING HERE's figure on People, or null. */
    public javafx.animation.Animation peopleCount() {
        Label figure = livingHere();
        return figure == null ? null : Kept.animationOf(figure);
    }

    /** The count-up last started on the figure of the line's card on City History (the first card: its range bar's), or null. */
    public javafx.animation.Animation readingCount() {
        Label figure = readingFigure();
        return figure == null ? null : Kept.animationOf(figure);
    }

    /** The figure of the first line's card on City History: the first child of the card's figures row, found by the card's range bar. */
    private Label readingFigure() {
        Pieces.RangeBar bar = first(Pieces.RangeBar.class);
        if (bar == null || !(bar.getParent() instanceof VBox card) || card.getChildren().size() < 2) return null;
        return card.getChildren().get(1) instanceof HBox figures && !figures.getChildren().isEmpty()
                && figures.getChildren().get(0) instanceof Label figure ? figure : null;
    }

    private Label livingHere() {
        List<Label> found = new ArrayList<>();
        each(column, n -> {
            if (found.isEmpty() && n instanceof VBox v && v.getChildren().size() > 1
                    && v.getChildren().get(0) instanceof Label what && what.getText() != null
                    && what.getText().startsWith("LIVING HERE") && v.getChildren().get(1) instanceof Label figure) found.add(figure);
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /** Whether last month's headcount differs from this month's, as LIVING HERE's count-up reads them (it counts nothing from the same figure). */
    public boolean headcountMoved() {
        List<Long> pop = ui.game.getHistorySave().getPopulation();
        return pop.size() >= 2 && pop.get(pop.size() - 2) != ui.game.getPopulationManager().getPopulation();
    }

    /** The figure of the first line's card on the page now, and the figure the model gives that line now: they differ when a month has landed that the page has not drawn. */
    public String[] readingFigures(String key) {
        Label figure = readingFigure();
        return new String[]{figure == null ? null : figure.getText(), ui.historyScreen.reading(ui.game.getHistorySave(), key, null).latest()};
    }

    /* =====================================================================
       INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2): the three pages kept and built new,
       and the hands on what reshapes them, the controls on them and the pointer over them
       ===================================================================== */

    /**
     * A screen, its retained pool, its drawing code and the hand that opens its home.
     */
    public final class Page {
        private final String name, screen;
        private final java.util.function.Supplier<Kept.Pool> pool;
        private final java.util.function.ToDoubleFunction<Kept.Pool> draw;
        private final Runnable home;

        private Page(String name, String screen, java.util.function.Supplier<Kept.Pool> pool,
                     java.util.function.ToDoubleFunction<Kept.Pool> draw, Runnable home) {
            this.name = name;
            this.screen = screen;
            this.pool = pool;
            this.draw = draw;
            this.home = home;
        }

        /** What the harness's lines call the page. */
        public String name() {
            return name;
        }
    }

    /** The draw's own milliseconds, for a page's code run as a kept draw from this pool. */
    private double timed(Kept.Pool pool, Runnable page) {
        long t = System.nanoTime();
        Kept.draw(pool, page);
        return (System.nanoTime() - t) / 1e6;
    }

    /** People, under a name of the harness's own (the tab KeptCheck's first sections draw by drawKept(); a Page of it for the panel, UX9). */
    public Page people(String name) {
        PeopleScreen s = ui.peopleScreen;
        return new Page(name, "showPopulationInfoMenu", () -> s.pool, pool -> timed(pool, () -> s.drawPage(false)), () -> {
            s.forget();
            for (String fold : PEOPLE_FOLDS) s.detailsOpen.remove(fold);
        });
    }

    /** People's folds, in the page's order. */
    public static final List<String> PEOPLE_FOLDS = List.of("today-who", "today-month", "today-why", "today-homes", "today-work", "today-outside", "today-vitals");

    /** One of People's folds opened or closed, as a click on its toggle would. */
    public void peopleFold(String name, boolean open) {
        fold(ui.peopleScreen.detailsOpen, name, open);
    }

    /** Infrastructure's pages, in the strip's order. */
    public static List<String> infraPages() {
        return List.of(InfrastructureScreen.INFRA_PAGES);
    }

    /** Infrastructure's tab: the page `infraPage` (and on Freight `freightDivision`) names, over its fold state. */
    public Page infrastructure() {
        InfrastructureScreen s = ui.infrastructureScreen;
        return new Page("Infrastructure", "showInfrastructureMenu", () -> s.pool, pool -> {
            List<ham.citybuildersim.CityNeeds.Need> all = ham.citybuildersim.CityNeeds.measure(ui.game, SummaryScreen.WORDS);
            return timed(pool, () -> s.drawPage(all));
        }, () -> {
            s.infraPage = "Roads";
            s.freightDivision = "All";
            s.detailsOpen.clear();
            s.forget();
        });
    }

    /** Infrastructure's tab opened on one of its four modes (UX21 S8a): as infrastructure(), but its home is `mode` ("Roads", "Transit", "Freight" or "Ports"). */
    public Page infrastructureAt(String mode) {
        InfrastructureScreen s = ui.infrastructureScreen;
        return new Page("Infrastructure's " + mode + " mode", "showInfrastructureMenu", () -> s.pool, pool -> {
            List<ham.citybuildersim.CityNeeds.Need> all = ham.citybuildersim.CityNeeds.measure(ui.game, SummaryScreen.WORDS);
            return timed(pool, () -> s.drawPage(all));
        }, () -> {
            s.infraPage = mode;
            s.freightDivision = "All";
            s.detailsOpen.clear();
            s.forget();
        });
    }

    /** Services' tab: the sub-page `serviceArea` and `servicePage` name, over its fold state. */
    public Page services() {
        ServicesScreen s = ui.servicesScreen;
        return new Page("Services", "showServicesStatsMenu", () -> s.pool, pool -> {
            List<ham.citybuildersim.CityNeeds.Need> all = ham.citybuildersim.CityNeeds.measure(ui.game, SummaryScreen.WORDS);
            List<ServicesScreen.Event> events = s.events();
            return timed(pool, () -> s.drawPage(all, events));
        }, () -> {
            s.serviceArea = ServicesScreen.SERVICE_AREA_HOME;
            s.servicePage = ServicesScreen.SERVICE_HOME;
            s.detailsOpen.clear();
            s.forget();
        });
    }

    /** The land office: its side and place, the best-N count and its fold as the screen has them; the map is the screen's own. */
    public Page land() {
        LandScreen s = ui.landScreen;
        return new Page("the land office", "showLandMenu", () -> s.pool, pool -> {
            // What showLandMenu() works out before its draw.
            s.ensureMap();
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            return timed(pool, () -> s.drawOffice(next));
        }, () -> {
            s.forget();
            s.nextCount = 5;
            s.detailsOpen = false;
        });
    }

    /**
     * The land office's Zoning tab at a page (UX21 S7a): null for the ground, or a zone's ("zone:Agriculture"). The proposal is Policy's, as
     * on the screen; the page is drawn as the tab draws it, in the form the interface is in.
     */
    public Page landZoning(String page) {
        LandScreen s = ui.landScreen;
        return new Page("the land office's zoning", "showLandMenu", () -> s.pool, pool -> {
            // What showLandMenu() works out before its draw.
            s.ensureMap();
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            s.zoningAt(page);
            return timed(pool, () -> s.drawOffice(next));
        }, () -> {
            s.forget();
            s.nextCount = 5;
            s.detailsOpen = false;
        });
    }

    /** The land office with these plots' funding unfolded, as showLandFunding() states it (Game.landNeedsFunding() holds for them): in their row for one plot, under THE BEST OFFERS for several. */
    public Page landFunding(List<Integer> ids) {
        LandScreen s = ui.landScreen;
        return new Page("the land office with its funding unfolded", "showLandMenu", () -> s.pool, pool -> {
            // What showLandFunding() and showLandMenu() work out before the draw.
            s.ensureMap();
            s.stageFunding(ids);
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            return timed(pool, () -> s.drawOffice(next));
        }, s::forget);
    }

    /** The land office with a buy that fell short said, as showFellShort() states it: `bought` of `asked` plots, the loan `paper` taken (null: the vault's dollars), as the red line under THE BEST OFFERS. */
    public Page landFellShort(String paper, int bought, int asked) {
        LandScreen s = ui.landScreen;
        return new Page(paper == null ? "the land office with a short buy said (the vault's dollars)" : "the land office with a short buy said (a " + paper + ")", "showLandMenu", () -> s.pool, pool -> {
            // What showFellShort() and showLandMenu() work out before the draw.
            s.ensureMap();
            s.stageFellShort(List.of(), paper, bought, asked);
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            return timed(pool, () -> s.drawOffice(next));
        }, s::forget);
    }

    /** landZoning(page) under a name of the harness's own (UX21 S8a): the ground and a zone's page are two pages of the one tab, and the harness's lines say which. */
    public Page landZoning(String name, String page) {
        LandScreen s = ui.landScreen;
        return new Page(name, "showLandMenu", () -> s.pool, pool -> {
            // What showLandMenu() works out before its draw.
            s.ensureMap();
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            s.zoningAt(page);
            return timed(pool, () -> s.drawOffice(next));
        }, () -> {
            s.forget();
            s.nextCount = 5;
            s.detailsOpen = false;
        });
    }

    /**
     * landZoning(name, page) whose home leaves the Zoning tab on its page, the picker folded, nothing staged (UX23): a dial held there is drawn after the
     * home by the office's own show method, and landZoning's home forgets the office, which leaves the tab (LandScreen.forget), so the show drew Buy ground.
     */
    public Page landZoningHeld(String name, String page) {
        Page p = landZoning(name, page);
        return new Page(name, p.screen, p.pool, p.draw, () -> {
            p.home.run();
            landZoningOpen(page);
            landZoningLine("zoning:pick", false);
        });
    }

    /**
     * The land office's Zoning tab on whatever page it stands at (UX21 S8a): landZoning(page) draws the page it was made for, so a choice cannot
     * move it; this one's draw leaves the page to the hands (landZoningOpen, landZoningLine, the policy proposal), so a reshaping section walks
     * the ground, a zone's page and its picker through one Page. It opens on the ground with nothing unfolded and nothing staged.
     */
    public Page landZoningTab() {
        LandScreen s = ui.landScreen;
        return new Page("the land office's Zoning tab", "showLandMenu", () -> s.pool, pool -> {
            // What showLandMenu() works out before its draw.
            s.ensureMap();
            s.noteShelf();
            s.chooseSide();
            LandScreen.Next next = s.next();
            return timed(pool, () -> s.drawOffice(next));
        }, () -> {
            s.forget();
            s.nextCount = 5;
            s.detailsOpen = false;
            s.zoningAt(null);
            ui.policyScreen.dropProposal();
        });
    }

    /** The Zoning tab put on a page, as its door would (null: the ground; a zone's, "zone:Agriculture"), a proposal about another page dropped; the next draw shows it. */
    public void landZoningOpen(String page) {
        ui.landScreen.zoningAt(page);
        ui.policyScreen.dropProposal();
    }

    /** The office on its Buy ground tab again, as the tab chip would leave it (the Zoning tab's page and lines stay as they are); the next draw shows it. */
    public void landBuyTab() {
        ui.landScreen.zoningTab = false;
    }

    /** A line of the Zoning tab (its sector picker, "zoning:pick") unfolded or folded, as a click on it would. */
    public void landZoningLine(String key, boolean open) {
        fold(ui.landScreen.zoningLines, key, open);
    }

    /** The funding dropdown of one way ("bond" or "bill") unfolded on the office's funding, or none (null): the term a row's card is quoting. */
    public void landTermOpen(String way) {
        ui.landScreen.landTermOpen = way == null ? null : ham.citybuildersim.GapFunding.Way.valueOf(way.toUpperCase(java.util.Locale.ROOT));
    }

    /** Whether that way's term chooser lies unfolded on the page last drawn: its chip reads "▴" and a chip for each of its terms is under it (REV-CUR1 delta 4, 7). */
    public boolean landTermUnfolded(String way) {
        ham.citybuildersim.GapFunding.Way w = ham.citybuildersim.GapFunding.Way.valueOf(way.toUpperCase(java.util.Locale.ROOT));
        String unit = w == ham.citybuildersim.GapFunding.Way.BILL ? " months" : " years";
        boolean[] open = {false};
        int[] terms = {0};
        each(column, n -> {
            if (n instanceof javafx.scene.control.Labeled l && l.getText() != null) {
                if (l.getText().endsWith(unit + " ▴")) open[0] = true;
                else if (l.getText().matches("\\d+" + unit)) terms[0]++;
            }
        });
        return open[0] && terms[0] >= ham.citybuildersim.GapFunding.terms(w).length;
    }

    /** A page drawn kept from its screen's own pool (an arrival from another screen forgets it first, as keepMenu does): the draw's own milliseconds. */
    public double drawKept(Page p) {
        ensureWindow();
        ui.dropDraftsIfUnitsMoved();   // clear old drafts before the draw, as the live window does
        if (!p.screen.equals(ui.currentScreen)) p.pool.get().forget();
        ui.currentScreen = p.screen;
        return p.draw.applyAsDouble(p.pool.get());
    }

    /** A page back on the page it opens on, nothing kept: the next draw makes every node. */
    public void home(Page p) {
        p.home.run();
    }

    /**
     * What one kept draw set on the nodes it handed back (KP2b/KP2c): style, text, graphic, padding, preferred size, disabling, constraints,
     * and size/margin layout requests, including requests made by an equal raw JavaFX setter. How many times each
     * was written on a node that was on the page before the draw (`count`), those written from a file the caller names as not yet mended
     * (`ignored`, not in the count), and the sources of the first, most first (each once, with how often and the first node it wrote:
     * "x14 Pieces.java:132 < Kept.java:61 style: Column .style [...] -> [...]").
     */
    public record Sets(int count, int ignored, List<String> first) { }

    /**
     * One more kept draw of a page, the city unchanged (no month between), with a listener on every node of the page before it: on its style;
     * on a label's or a text's words and a label's graphic; on a region's padding and preferred size; on disabling and grid constraint lists. Each listener counts and reads its
     * property again, so the next write is seen too: a value set to what it already is sets nothing (a String property compares by value),
     * and a value set to another and back, or an Insets made again (an object property compares by reference), is counted at each write.
     * The page is drawn and laid out before this is called, and no CSS or layout pass runs inside it (a pass writes properties of its own).
     * A temporary observer on kept boxes also hears equal Region.setPrefSize and HBox.setMargin layout requests, which move no property.
     * The listeners are taken off before it returns. A write whose nearest line of the game's code is in one of the files `unmended` names
     * is counted apart: a screen outside the sweep's list, named by the check that asks, with its reason.
     */
    public Sets redrawSets(Page p, java.util.Set<String> unmended) {
        return redrawSets(column, () -> drawKept(p), unmended);
    }

    /**
     * ...the same for any root and any draw (UP7): the listeners go on `root` and everything under it (a label, a box and its children), `draw`
     * runs - a screen's refresh, the header's, the speed's repaint - and they come off. redrawSets(Page, ...) is this over the page's column.
     */
    public static Sets redrawSets(Node root, Runnable draw, java.util.Set<String> unmended) {
        int[] count = {0, 0};
        java.util.Map<String, Object[]> sources = new java.util.LinkedHashMap<>();
        List<Runnable> off = new ArrayList<>();
        java.util.Set<Node> watched = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        each(root, n -> {
            watched.add(n);
            watchSets(n, "style", n.styleProperty(), count, sources, unmended, off);
            if (n instanceof Labeled l) {
                watchSets(n, "text", l.textProperty(), count, sources, unmended, off);
                watchSets(n, "graphic", l.graphicProperty(), count, sources, unmended, off);
            } else if (n instanceof Text t) {
                watchSets(n, "text", t.textProperty(), count, sources, unmended, off);
            }
            if (n instanceof Region r) {
                watchSets(n, "padding", r.paddingProperty(), count, sources, unmended, off);
                watchSets(n, "prefWidth", r.prefWidthProperty(), count, sources, unmended, off);
                watchSets(n, "prefHeight", r.prefHeightProperty(), count, sources, unmended, off);
            }
            watchSets(n, "disable", n.disableProperty(), count, sources, unmended, off);
            if (n instanceof javafx.scene.layout.GridPane grid) {
                watchList(n, "columns", grid.getColumnConstraints(), count, sources, unmended, off);
                watchList(n, "rows", grid.getRowConstraints(), count, sources, unmended, off);
            }
        });
        java.util.function.Consumer<Node> previous = Kept.layoutObserver;
        java.util.function.Consumer<Node> previousSize = Kept.sizeObserver;
        Kept.sizeObserver = n -> {
            if (watched.contains(n)) heardSet(n, "setPrefSize", null, "layout requested", count, sources, unmended);
        };
        Kept.layoutObserver = n -> {
            if (!watched.contains(n)) return;
            for (StackTraceElement at : new Throwable().getStackTrace()) {
                if (at.getClassName().equals("javafx.scene.layout.HBox") && at.getMethodName().equals("setMargin")) {
                    heardSet(n, at.getMethodName(), null, "layout requested", count, sources, unmended);
                    break;
                }
            }
        };
        try {
            draw.run();
        } finally {
            Kept.layoutObserver = previous;
            Kept.sizeObserver = previousSize;
            for (Runnable r : off) r.run();
        }
        List<String> first = new ArrayList<>();
        sources.entrySet().stream().sorted((a, b) -> (int) b.getValue()[0] - (int) a.getValue()[0]).limit(SETS_NAMED)
                .forEach(e -> first.add("x" + e.getValue()[0] + " " + e.getKey() + ": " + e.getValue()[1]));
        return new Sets(count[0], count[1], first);
    }

    /** ...with nothing unmended. */
    public Sets redrawSets(Page p) {
        return redrawSets(p, java.util.Set.of());
    }

    /** KP2c's draw-end fixture: equal constraints and a greyed button stay put; omissions reset once. */
    public boolean[] drawEndState() throws Exception {
        Kept.Pool pool = new Kept.Pool();
        javafx.scene.control.Button[] button = new javafx.scene.control.Button[1];
        javafx.scene.layout.GridPane[] grid = new javafx.scene.layout.GridPane[1];
        Node[] root = new Node[1];
        boolean[] give = {true};
        Runnable draw = () -> Kept.draw(pool, () -> {
            button[0] = Kept.of(javafx.scene.control.Button.class, javafx.scene.control.Button::new);
            grid[0] = Kept.grid();
            if (give[0]) {
                Kept.give(button[0].disableProperty(), true);
                Kept.give(button[0].managedProperty(), false);
                Kept.give(button[0].mouseTransparentProperty(), true);
                Kept.give(button[0].visibleProperty(), false);
                Kept.give(button[0].opacityProperty(), .5);
                Kept.give(button[0].cursorProperty(), javafx.scene.Cursor.HAND);
                Kept.give(button[0].onActionProperty(), e -> { });
                Kept.columns(grid[0]).add(new javafx.scene.layout.ColumnConstraints(Statement.STATEMENT));
                Kept.rows(grid[0]).add(new javafx.scene.layout.RowConstraints(Palette.SIZE_BODY));
            }
            root[0] = Kept.column(0, button[0], grid[0]);
        });
        draw.run();
        ui.setPage(root[0]);
        passes();
        Object columnBefore = grid[0].getColumnConstraints().get(0), rowBefore = grid[0].getRowConstraints().get(0);
        int[] toggles = {0};
        button[0].disableProperty().addListener((o, a, b) -> toggles[0]++);
        Sets unchanged = redrawSets(root[0], draw, java.util.Set.of());
        boolean quiet = unchanged.count() == 0 && toggles[0] == 0 && button[0].isDisable()
                && grid[0].getColumnConstraints().get(0) == columnBefore && grid[0].getRowConstraints().get(0) == rowBefore;
        give[0] = false;
        draw.run();
        boolean omitted = !button[0].isDisable() && button[0].isManaged() && !button[0].isMouseTransparent()
                && button[0].isVisible() && button[0].getOpacity() == 1 && button[0].getCursor() == null
                && button[0].getOnAction() == null && grid[0].getColumnConstraints().isEmpty() && grid[0].getRowConstraints().isEmpty();
        int resetCount = toggles[0];
        draw.run();
        return new boolean[]{quiet, omitted, toggles[0] == resetCount && resetCount == 1};
    }

    /** A non-limitCell maker reapplies its own style before vitalsBar on each draw (KP2b's review). */
    public boolean foreignVitalsCell() {
        Kept.Pool pool = new Kept.Pool();
        VBox[] cell = new VBox[1];
        Runnable draw = () -> Kept.draw(pool, () -> {
            cell[0] = Kept.column(0);
            cell[0].setStyle("-fx-padding: 99;");
            Pieces.vitalsBar(cell[0]);
        });
        draw.run();
        VBox first = cell[0];
        String expected = cell[0].getStyle();
        draw.run();
        return first == cell[0] && expected.equals(cell[0].getStyle());
    }

    /** Real pages twice kept: retold pictures and controls must give their own optional state each draw. */
    public boolean[] keptPageInteractions() throws Exception {
        Page page = rankings();
        home(page);
        drawKept(page);
        passes();
        Pane rows = rankingsRows();
        boolean firstRows = rows != null && rowsHandlers(rows) && rows.getCursor() == javafx.scene.Cursor.HAND;
        for (int i = 0; i < 2; i++) { drawKept(page); passes(); }
        boolean keptRows = rankingsRows() == rows && rows != null && rowsHandlers(rows) && rows.getCursor() == javafx.scene.Cursor.HAND;
        forgetHistory();
        drawHistoryKept();
        passes();
        Pieces.ActionButton action = find(column, Pieces.ActionButton.class, n -> true);
        boolean firstAction = action != null && action.getCursor() == javafx.scene.Cursor.HAND;
        for (int i = 0; i < 2; i++) { drawHistoryKept(); passes(); }
        boolean keptAction = action != null && find(column, Pieces.ActionButton.class, n -> true) == action && action.getCursor() == javafx.scene.Cursor.HAND;
        forgetChrome();
        drawChromeKept();
        chromePasses();
        List<UserInterface.Sparkline> sparks = new ArrayList<>();
        each(ui.header, n -> { if (n instanceof UserInterface.Sparkline s) sparks.add(s); });
        // The strip's figures draw no sparkline since UX2 (the header's tiles had one from 0.7.23): none at the first draw, none after two kept redraws.
        boolean firstSparks = sparks.isEmpty();
        for (int i = 0; i < 2; i++) { drawChromeKept(); chromePasses(); }
        sparks.clear();
        each(ui.header, n -> { if (n instanceof UserInterface.Sparkline s) sparks.add(s); });
        boolean keptSparks = sparks.isEmpty();
        Kept.Pool sparkPool = new Kept.Pool();
        Region[] direct = new Region[1];
        Runnable drawSpark = () -> Kept.draw(sparkPool, () -> direct[0] = Pieces.sparkline(
                new double[]{1, 2, 3}, List.of(0, 1, 2), Palette.MONEY, UserInterface.SPARK_WIDTH, UserInterface.SPARK_HEIGHT));
        drawSpark.run();
        Region firstDirect = direct[0];
        ui.setPage(firstDirect);
        passes();
        boolean firstPooled = firstDirect.isMouseTransparent();
        for (int i = 0; i < 2; i++) { drawSpark.run(); passes(); }
        boolean keptPooled = direct[0] == firstDirect && firstDirect.isMouseTransparent();
        return new boolean[]{firstRows, keptRows, firstAction, keptAction, firstSparks, keptSparks, firstPooled, keptPooled};
    }

    private static boolean rowsHandlers(Node n) {
        return n.getOnMouseMoved() != null && n.getOnMouseEntered() != null
                && n.getOnMouseExited() != null && n.getOnMouseClicked() != null;
    }

    /** Equal raw JavaFX setters cause layout, and the same redraw through the screens' helpers does not. */
    public int[] sizeAndMarginSets() throws Exception {
        Kept.Pool pool = new Kept.Pool();
        Region[] icon = new Region[1];
        javafx.scene.layout.HBox[] row = new javafx.scene.layout.HBox[1];
        Runnable draw = () -> Kept.draw(pool, () -> {
            icon[0] = Pieces.icon(Icons.POPULATION, Palette.PEOPLE, Palette.SIZE_BODY);
            Pieces.hMargin(icon[0], Pieces.FRAME_ROOM);
            row[0] = Kept.row(0, icon[0]);
        });
        draw.run();
        ui.setPage(row[0]);
        passes();
        Sets equal = redrawSets(row[0], draw, java.util.Set.of());
        Sets rawSize = redrawSets(row[0], () -> icon[0].setPrefSize(icon[0].getPrefWidth(), icon[0].getPrefHeight()), java.util.Set.of());
        passes();
        Sets rawMargin = redrawSets(row[0], () -> javafx.scene.layout.HBox.setMargin(icon[0], javafx.scene.layout.HBox.getMargin(icon[0])), java.util.Set.of());
        return new int[]{equal.count(), rawSize.count(), rawMargin.count()};
    }

    /** Saved comparison roots must end with the restore; they otherwise hold whole retired pages. */
    public int comparisonRoots() {
        return kept.size() + keptHeader.size() + keptRail.size() + keptCity.size() + keptSites.size()
                + keptHistory.size() + keptPage.size() + keptBoxes.size() + keptTab.size()
                + (keptPools == null ? 0 : keptPools.length) + (keptPanelPools == null ? 0 : keptPanelPools.length)
                + (keptTabPool == null ? 0 : 1) + (keptHistoryPool == null ? 0 : 1)
                + (keptChipPools == null ? 0 : keptChipPools.length) + keptLegend.size() + keptRanges.size() + keptTopics.size() + keptGroups.size()
                + (chartParents == null ? 0 : chartParents.length) + (keptReferenceOwner == null ? 0 : 1)
                + (keptScreenBody == null ? 0 : 1) + (keptScreenTargets == null ? 0 : 1 + keptScreenTargets.size());
    }

    /** An unattached picture counted by the bench: only the diagnostic map could keep it alive. */
    public java.lang.ref.WeakReference<Pane> retiredPicture() {
        Pane picture = new Pane();
        repaints(picture);
        return new java.lang.ref.WeakReference<>(picture);
    }

    /** A rendered temporary header child retired by restore: a no-stage scene must drain its dirty list too. */
    public java.lang.ref.WeakReference<Node> retiredChrome() throws Exception {
        drawChromeKept();
        showFreshChrome();
        Node retired = new Label("retired header child");
        ui.header.getChildren().add(retired);
        chromePasses();
        restoreKeptChrome();
        return new java.lang.ref.WeakReference<>(retired);
    }

    /** A physical release caught by the scene while a disabled slider cannot hear its own handler. */
    public static void releaseElsewhere(Node n) {
        javafx.event.Event.fireEvent(n.getScene(), new javafx.scene.input.MouseEvent(MouseEvent.MOUSE_RELEASED,
                0, 0, 0, 0, MouseButton.PRIMARY, 1, false, false, false, false, false, false, false, false, false, false, null));
    }

    /** The most sources redrawSets names. */
    private static final int SETS_NAMED = Integer.getInteger("keptbench.named", 12);

    private static void watchSets(Node n, String what, javafx.beans.value.ObservableValue<?> property, int[] count,
                                  java.util.Map<String, Object[]> sources, java.util.Set<String> unmended, List<Runnable> off) {
        Object[] was = {property.getValue()};
        javafx.beans.InvalidationListener l = o -> {
            Object now = property.getValue();
            heardSet(n, what, was[0], now, count, sources, unmended);
            was[0] = now;
        };
        property.addListener(l);
        off.add(() -> property.removeListener(l));
    }

    private static void watchList(Node n, String what, javafx.collections.ObservableList<?> list, int[] count,
                                  java.util.Map<String, Object[]> sources, java.util.Set<String> unmended, List<Runnable> off) {
        javafx.collections.ListChangeListener<Object> listener = c ->
                heardSet(n, what, null, "list changed", count, sources, unmended);
        list.addListener(listener);
        off.add(() -> list.removeListener(listener));
    }

    private static void heardSet(Node n, String what, Object was, Object now, int[] count,
                                 java.util.Map<String, Object[]> sources, java.util.Set<String> unmended) {
            String[] at2 = whereSet();
            String where = at2[0];
            if (unmended.contains(at2[1])) {
                count[1]++;
            } else {
                count[0]++;
                Object[] at = sources.computeIfAbsent(where + " " + what, k -> new Object[]{0, describeSet(n) + " ." + what + differ(was, now)});
                at[0] = (int) at[0] + 1;
            }
    }

    /**
     * Where the write that is being counted comes from: {the two nearest lines of the game's own code on the stack that are not the bench's,
     * "Pieces.java:132 < Kept.java:61"; the file of the nearest that is not Kept's, the plumbing every make and every label goes through}.
     */
    private static String[] whereSet() {
        StringBuilder b = new StringBuilder();
        String owner = "";
        int found = 0;
        for (StackTraceElement e : new Throwable().getStackTrace()) {
            if (!e.getClassName().startsWith("ham.citybuildersim") || e.getClassName().startsWith("ham.citybuildersim.ui.KeptBench")) continue;
            if (owner.isEmpty() && !e.getClassName().equals("ham.citybuildersim.ui.Kept")) owner = e.getFileName();
            if (found < 2) b.append(found++ == 0 ? "" : " < ").append(e.getFileName()).append(':').append(e.getLineNumber());
            if (found == 2 && !owner.isEmpty()) break;
        }
        return new String[]{b.length() == 0 ? "(no line of the game's)" : b.toString(), owner};
    }

    /** What changed between two values, as the report writes it: from where they part, each cut. A graphic says only what it was and is. */
    private static String differ(Object was, Object now) {
        String a = String.valueOf(was), b = String.valueOf(now);
        if (was instanceof Node || now instanceof Node) return " " + (was == null ? "none" : was.getClass().getSimpleName()) + " -> "
                + (now == null ? "none" : now.getClass().getSimpleName());
        // From a little before the place they part: a style built on another shows its tail, a text its words.
        int start = 0;
        while (start < a.length() && start < b.length() && a.charAt(start) == b.charAt(start)) start++;
        int at = Math.max(0, start - 12);
        String x = a.substring(at), y = b.substring(at);
        return " [" + (at > 0 ? "..." : "") + (x.length() > 70 ? x.substring(0, 70) + "..." : x) + "] -> ["
                + (at > 0 ? "..." : "") + (y.length() > 70 ? y.substring(0, 70) + "..." : y) + "]";
    }

    /** A node as the report of redrawSets names it: its class, its words (cut) and its first style class. */
    private static String describeSet(Node n) {
        StringBuilder b = new StringBuilder(n.getClass().getSimpleName());
        String words = n instanceof Labeled l ? l.getText() : n instanceof Text t ? t.getText() : null;
        if (words != null) b.append(" \"").append(words.length() > 24 ? words.substring(0, 24) + "..." : words).append('"');
        if (!n.getStyleClass().isEmpty()) b.append(" .").append(n.getStyleClass().get(0));
        return b.toString();
    }

    /**
     * A berth kind's row, as the Ports page draws it (SectorScreen.berthRow in the scope berthScope() names), drawn kept with two berths
     * standing and then with none, and the same row built new with none (KP2b): the signature of each, the kept row's and the new one's,
     * with where layout put them. The city has no Ports page with a kind gone to none, so the rows are drawn from a berth made by hand; the
     * code is the page's own.
     */
    public List<List<String>> berthRowGoesToNone() throws Exception {
        ensureWindow();
        SectorScreen s = ui.sectorScreen;
        FreightView.Quote quoted = new FreightView.Quote(FreightView.Unit.PER_TONNE, 4.2, true, java.util.OptionalDouble.of(.5), java.util.OptionalDouble.of(.7));
        FreightView.Quote unquoted = new FreightView.Quote(FreightView.Unit.PER_TONNE, 0, false, java.util.OptionalDouble.empty(), java.util.OptionalDouble.empty());
        FreightView.Berth standing = new FreightView.Berth(ham.citybuildersim.Ports.Cargo.CONTAINER, 2, 1200, 1200, 1000, .83, 0, 0, 3, 10, .4, 40, 60, quoted);
        FreightView.Berth none = new FreightView.Berth(ham.citybuildersim.Ports.Cargo.CONTAINER, 0, 0, 0, 0, 0, 0, 0, 0, 0, .4, 0, 0, unquoted);
        Kept.Pool pool = new Kept.Pool();
        List<List<String>> out = new ArrayList<>();
        for (Object[] draw : new Object[][]{{pool, standing, false}, {pool, none, true}, {new Kept.Pool(), none, true}}) {
            Node[] row = new Node[1];
            FreightView.Berth b = (FreightView.Berth) draw[1];
            Kept.draw((Kept.Pool) draw[0], () -> row[0] = Kept.scope(SectorScreen.berthScope(b), () -> s.berthRow(b)));
            ui.setPage(row[0]);
            passes();
            if ((boolean) draw[2]) out.add(signature());
        }
        return out;
    }

    /** The nodes the last kept draw of the page made new and handed back: {made, kept}. */
    public int[] counts(Page p) {
        Kept.Pool pool = p.pool.get();
        return new int[]{pool.lastMade(), pool.lastKept()};
    }

    /** The page's top nodes, kept or not: the same objects from one kept draw to the next. */
    public List<Node> pageTop() {
        return new ArrayList<>(column.getChildren());
    }

    /** What the kept page held when a page was built new in its place: its top nodes, and what every box under it held. */
    private List<Node> keptPage = List.of();
    private java.util.Map<Pane, List<Node>> keptBoxes = new java.util.IdentityHashMap<>();
    private Object keptReferenceOwner, keptScreenBody;
    private java.util.Map<String, Node> keptScreenTargets;

    /** FS5: Bank and Government fresh draws overwrite their body/target owners. Restore them without a healing redraw. */
    @SuppressWarnings("unchecked")
    private void screenReferences(Object owner, boolean save) throws ReflectiveOperationException {
        var body = owner.getClass().getDeclaredField("body");
        var targets = owner.getClass().getDeclaredField("targets");
        body.setAccessible(true);
        targets.setAccessible(true);
        var live = (java.util.Map<String, Node>) targets.get(owner);
        if (save) {
            Object originalBody = body.get(owner);
            var originalTargets = new java.util.HashMap<>(live);
            keptReferenceOwner = owner;
            keptScreenBody = originalBody;
            keptScreenTargets = originalTargets;
        } else {
            body.set(owner, keptScreenBody);
            live.clear();
            live.putAll(keptScreenTargets);
        }
    }


    /**
     * Draw with an empty pool, saving the kept boxes and proven screen owners for exact restore.
     */
    public double[] showFresh(Page p) throws Exception {
        ensureWindow();
        ui.currentScreen = p.screen;
        keptPage = new ArrayList<>(column.getChildren());
        keptBoxes = new java.util.IdentityHashMap<>();
        for (Node n : keptPage) boxesOf(n, keptBoxes);
        Object owner = p.screen.equals("showGovernmentMenu") ? ui.governmentScreen
                : p.screen.equals("showBankMenu") ? ui.bankScreen : null;
        try {
            if (owner != null) screenReferences(owner, true);
            double ms = p.draw.applyAsDouble(new Kept.Pool());
            double[] pass = passes();
            return new double[]{ms, pass[0], pass[1]};
        } catch (Exception | Error failure) {
            if (owner != null) {
                try { restoreKeptPage(); }
                catch (Exception | Error cleanup) { failure.addSuppressed(cleanup); }
            }
            throw failure;
        }
    }

    /** The kept page and its captured owners back, without a redraw that could heal a faulty kept value. */
    public void restoreKeptPage() throws Exception {
        try {
            ui.setPage(keptPage.toArray(new Node[0]));
            for (java.util.Map.Entry<Pane, List<Node>> e : keptBoxes.entrySet()) Kept.set(e.getKey().getChildren(), e.getValue());
            passes();
        } finally {
            try {
                if (keptReferenceOwner != null) screenReferences(keptReferenceOwner, false);
            } finally {
                keptReferenceOwner = null;
                keptScreenBody = null;
                keptScreenTargets = null;
                keptPage = List.of();
                keptBoxes.clear();
                release(scene);
            }
        }
    }

    public record ReleasedComparison(List<java.lang.ref.WeakReference<Node>> fresh, boolean signature,
                                     boolean counters, boolean nodes, boolean roots, boolean aborted) { }

    /** An actual temporary page held deliberately by the release guard's negative control. */
    private List<Node> retainedComparisonControl = List.of();

    /** Drop only the negative control's deliberately retained roots. */
    public void clearComparisonReleaseControl() {
        retainedComparisonControl = List.of();
        release();
    }

    /** Eight comparisons of an already active Government page; the last deliberately aborts after making its fresh graph. */
    public ReleasedComparison retiredGovernmentComparisons() throws Exception {
        return retiredGovernmentComparisons(false);
    }

    /** The same release fixture, optionally retaining its first actual fresh page as a leak control. */
    public ReleasedComparison retiredGovernmentComparisons(boolean retain) throws Exception {
        if (!"showGovernmentMenu".equals(ui.currentScreen)) throw new IllegalStateException("Government must already be active");
        return retiredComparisons(government(), retain);
    }

    /** The same ordinary/aborted/leaked-page fixture for the Bank's proven body and target owners. */
    public ReleasedComparison retiredBankComparisons(boolean retain) throws Exception {
        if (!"showBankMenu".equals(ui.currentScreen)) throw new IllegalStateException("Bank must already be active");
        return retiredComparisons(bank(), retain);
    }

    private ReleasedComparison retiredComparisons(Page page, boolean retain) throws Exception {
        finishPageAnimations();
        settle();
        var keptNodes = nodesOnPage();
        var signature = signature();
        int[] counts = counts(page);
        List<java.lang.ref.WeakReference<Node>> fresh = new ArrayList<>();
        Runnable remember = () -> {
            var distinct = nodesOnPage().stream().filter(n -> !keptNodes.contains(n)).toList();
            if (retain && retainedComparisonControl.isEmpty()) retainedComparisonControl = distinct;
            for (Node n : distinct) fresh.add(new java.lang.ref.WeakReference<>(n));
        };
        boolean sameSignature = true, sameCounters = true, sameNodes = true, cleared = true, aborted = false;
        for (int i = 0; i < 8; i++) {
            if (i == 7) {
                Page failing = new Page(page.name, page.screen, page.pool, pool -> {
                    page.draw.applyAsDouble(pool);
                    finishPageAnimations();
                    remember.run();
                    throw new IllegalStateException("FS5 comparison abort fixture");
                }, page.home);
                try { showFresh(failing); }
                catch (IllegalStateException expected) {
                    if (!"FS5 comparison abort fixture".equals(expected.getMessage())) throw expected;
                    aborted = true;
                }
            } else {
                showFresh(page);
                finishPageAnimations();
                settle();
                remember.run();
                restoreKeptPage();
            }
            sameSignature &= signature.equals(signature());
            sameCounters &= java.util.Arrays.equals(counts, counts(page));
            sameNodes &= keptNodes.equals(nodesOnPage());
            cleared &= comparisonRoots() == 0;
        }
        release();
        return new ReleasedComparison(fresh, sameSignature, sameCounters, sameNodes, cleared, aborted);
    }

    private final WritableImage tiny = new WritableImage(1, 1);
    private final javafx.scene.SnapshotParameters tinyView = new javafx.scene.SnapshotParameters();

    /**
     * KP5: one-pixel snapshots drain dirty-node lists on scenes that have no window to pulse them.
     */
    public void release() {
        release(scene, headerScene, railScene, cityScene, sitesScene, tabScene);
    }

    private void release(Scene... scenes) {
        tinyView.setViewport(new javafx.geometry.Rectangle2D(0, 0, 1, 1));
        for (Scene s : scenes) s.getRoot().snapshot(tinyView, tiny);
    }

    /**
     * FS5/GB5: {canvases, targets, heap targets, heap bytes} reachable from the UI and its scenes.
     * Read NGCanvas texture buffers; software stores pixels on heap while D3D/ES2 use video memory.
     * This measures found buffers only; unexplained residual bytes remain subject to the hard heap bound.
     */
    public long[] canvasTargets() {
        return canvasTargetsProbe(null);
    }

    /** Actual live Canvas textures: the cache purge must preserve these exact objects. */
    public java.util.Set<Object> canvasTargetIdentities() {
        var targets = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Object, Boolean>());
        canvasTargetsProbe(targets);
        return targets;
    }

    private List<Node> retainedNodes() {
        if (!javafx.application.Platform.isFxApplicationThread()) throw new IllegalStateException("node discovery needs the FX thread");
        java.util.Set<Object> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        java.util.Set<Class<?>> classes = new java.util.HashSet<>();
        java.util.ArrayDeque<Object> todo = new java.util.ArrayDeque<>();
        java.util.function.Consumer<Object> push = o -> { if (o != null) todo.push(o); };
        push.accept(ui);
        for (Scene sc : new Scene[]{scene, headerScene, railScene, cityScene, sitesScene, tabScene}) if (sc != null) push.accept(sc.getRoot());
        List<Node> nodes = new ArrayList<>();
        while (!todo.isEmpty()) {
            Object o = todo.pop();
            if (!seen.add(o)) continue;
            if (o instanceof Node n) {
                nodes.add(n);
                push.accept(n.getParent());
                if (n instanceof javafx.scene.Parent pa) for (Node k : pa.getChildrenUnmodifiable()) push.accept(k);
                if (n instanceof Labeled l) push.accept(l.getGraphic());
                if (n instanceof ScrollPane sp) push.accept(sp.getContent());
                push.accept(n.getClip());
                if (n.hasProperties()) for (Object v : n.getProperties().values()) push.accept(v);
            }
            if (o instanceof java.util.Collection<?> c) { for (Object v : c) push.accept(v); continue; }
            if (o instanceof java.util.Map<?, ?> m) { for (java.util.Map.Entry<?, ?> e : m.entrySet()) { push.accept(e.getKey()); push.accept(e.getValue()); } continue; }
            if (o instanceof Object[] a) { for (Object v : a) push.accept(v); continue; }
            for (Class<?> k = o.getClass(); k != null && k.getName().startsWith("ham.citybuildersim.ui."); k = k.getSuperclass()) {
                boolean first = classes.add(k);
                for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                    if (f.getType().isPrimitive()) continue;
                    boolean isStatic = java.lang.reflect.Modifier.isStatic(f.getModifiers());
                    if (isStatic && !first) continue;
                    try {
                        f.setAccessible(true);
                        push.accept(f.get(isStatic ? null : o));
                    } catch (ReflectiveOperationException | RuntimeException skip) {
                        // a field the walk may not read (a hidden class's): what it holds is not counted
                    }
                }
            }
        }
        return nodes;
    }

    /** Reconstructible bitmap caches on the exact retained node graph, including skin viewport children. */
    public java.util.Set<Object> bitmapCaches() throws ReflectiveOperationException {
        return bitmapCaches(retainedNodes());
    }

    private static java.util.Set<Object> bitmapCaches(List<Node> nodes) throws ReflectiveOperationException {
        if (!javafx.application.Platform.isFxApplicationThread()) throw new IllegalStateException("cache discovery needs the FX thread");
        var peer = Node.class.getDeclaredField("peer");
        var filter = Class.forName("com.sun.javafx.sg.prism.NGNode").getDeclaredField("cacheFilter");
        peer.setAccessible(true);
        filter.setAccessible(true);
        var caches = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<Object, Boolean>());
        for (Node node : nodes) {
            Object ng = peer.get(node);
            if (ng != null && filter.get(ng) != null) caches.add(filter.get(ng));
        }
        return caches;
    }

    private long[] canvasTargetsProbe(java.util.Set<Object> identities) {
        var canvases = retainedNodes().stream().filter(javafx.scene.canvas.Canvas.class::isInstance)
                .map(javafx.scene.canvas.Canvas.class::cast).toList();
        long holding = 0, onHeap = 0, bytes = 0;
        try {
            java.lang.reflect.Field peerField = Node.class.getDeclaredField("peer");
            peerField.setAccessible(true);
            Class<?> texture = Class.forName("com.sun.prism.Texture");
            java.lang.reflect.Method w = texture.getMethod("getPhysicalWidth"), h = texture.getMethod("getPhysicalHeight");
            for (javafx.scene.canvas.Canvas c : canvases) {
                Object peer = peerField.get(c);
                if (peer == null) continue;
                boolean any = false, heap = false;
                for (Class<?> k = peer.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                    for (java.lang.reflect.Field f : k.getDeclaredFields()) {
                        if (f.getType().isPrimitive() || java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                        f.setAccessible(true);
                        Object buf = f.get(peer);
                        if (buf == null) continue;
                        List<Object> targets = new ArrayList<>();
                        if (texture.isInstance(buf)) targets.add(buf);
                        else if (buf.getClass().getName().startsWith("com.sun.javafx.sg.prism.NGCanvas$")) {
                            for (java.lang.reflect.Field g : buf.getClass().getDeclaredFields()) {
                                if (g.getType().isPrimitive() || java.lang.reflect.Modifier.isStatic(g.getModifiers())) continue;
                                g.setAccessible(true);
                                Object t = g.get(buf);
                                if (texture.isInstance(t)) targets.add(t);
                            }
                        }
                        for (Object t : targets) {
                            if (identities != null) identities.add(t);
                            any = true;
                            if (t.getClass().getName().startsWith("com.sun.prism.sw.")) {
                                heap = true;
                                bytes += 4L * ((Number) w.invoke(t)).longValue() * ((Number) h.invoke(t)).longValue();
                            }
                        }
                    }
                }
                if (any) holding++;
                if (heap) onHeap++;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            return new long[]{canvases.size(), -1, -1, -1};
        }
        return new long[]{canvases.size(), holding, onHeap, bytes};
    }

    /** The renderer Prism draws with (its pipeline's class: SWPipeline in software, D3DPipeline on Direct3D, ES2Pipeline), or why it could not be asked. */
    public static String renderer() {
        try {
            Object p = Class.forName("com.sun.prism.GraphicsPipeline").getMethod("getPipeline").invoke(null);
            return p == null ? "none" : p.getClass().getSimpleName();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return "not asked (" + e.getClass().getSimpleName() + ")";
        }
    }

    /**
     * FS5: release only reusable, unlocked Decora images before weighing live UI ownership.
     * ImagePool.pruneCache leaves locked images and every node/Canvas/CacheFilter reference intact.
     * Called on the harness thread after an FX drain; Prism owns the textures on its render thread.
     * Returns {pools, idle before/after, locked before/after, filters, cached before/after}.
     */
    public static int[] releaseIdleEffectImages() throws Exception {
        return releaseRendererImages(java.util.Set.of(), true);
    }

    /** Release only reconstructible node bitmaps, leaving their nodes, cached flags and Canvas drawing buffers intact. */
    public static int[] invalidateBitmapImages(java.util.Set<Object> caches) throws Exception {
        return releaseRendererImages(caches, false);
    }

    /** Normalize reconstructible node bitmaps and idle pool images before the fixed object budget. */
    public static int[] releaseRendererImages(java.util.Set<Object> caches) throws Exception {
        return releaseRendererImages(caches, true);
    }

    /** REV-FS5: a missing render callback must fail the check rather than wait forever. */
    private static final int RENDER_RELEASE_SECONDS = 60;

    private static int[] releaseRendererImages(java.util.Set<Object> caches, boolean pruneIdle) throws Exception {
        if (javafx.application.Platform.isFxApplicationThread()) throw new IllegalStateException("cache release needs the harness thread");
        int[] counts = new int[8];
        var done = new java.util.concurrent.CountDownLatch(1);
        var error = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        Runnable release = () -> {
            try {
                Class<?> renderer = Class.forName("com.sun.scenario.effect.impl.Renderer");
                Class<?> poolType = Class.forName("com.sun.scenario.effect.impl.ImagePool");
                var map = renderer.getDeclaredField("rendererMap");
                var imagePool = renderer.getDeclaredField("imagePool");
                var idle = poolType.getDeclaredField("unlocked");
                var locked = poolType.getDeclaredField("locked");
                var prune = poolType.getDeclaredMethod("pruneCache");
                for (var f : new java.lang.reflect.Field[]{map, imagePool, idle, locked}) f.setAccessible(true);
                prune.setAccessible(true);
                java.util.Set<Object> pools = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                synchronized (renderer) {
                    for (Object r : ((java.util.Map<?, ?>) map.get(null)).values()) pools.add(imagePool.get(r));
                }
                for (Object pool : pools) synchronized (pool) {
                    counts[0]++;
                    counts[1] += ((java.util.List<?>) idle.get(pool)).size();
                    counts[3] += ((java.util.List<?>) locked.get(pool)).size();
                }
                Class<?> filter = Class.forName("com.sun.javafx.sg.prism.CacheFilter");
                var image = filter.getDeclaredField("cachedImageData");
                var invalidate = filter.getMethod("invalidate");
                image.setAccessible(true);
                for (Object cache : caches) {
                    counts[5]++;
                    if (image.get(cache) != null) counts[6]++;
                    invalidate.invoke(cache);
                    if (image.get(cache) != null) counts[7]++;
                }
                for (Object pool : pools) synchronized (pool) {
                    if (pruneIdle) prune.invoke(pool);
                    counts[2] += ((java.util.List<?>) idle.get(pool)).size();
                    counts[4] += ((java.util.List<?>) locked.get(pool)).size();
                }
            } catch (Throwable failure) {
                error.set(failure);
            } finally {
                done.countDown();
            }
        };
        Class<?> toolkit = Class.forName("com.sun.javafx.tk.Toolkit");
        Class<?> job = Class.forName("com.sun.javafx.tk.RenderJob");
        toolkit.getMethod("addRenderJob", job).invoke(toolkit.getMethod("getToolkit").invoke(null),
                job.getConstructor(Runnable.class).newInstance(release));
        // RenderJob.run() uses runAndReset(), so its Future never completes; wait on our own completion.
        if (!done.await(RENDER_RELEASE_SECONDS, java.util.concurrent.TimeUnit.SECONDS))
            throw new java.util.concurrent.TimeoutException("Prism cache release did not finish within " + RENDER_RELEASE_SECONDS + " seconds");
        if (error.get() != null) throw new Exception("idle effect-image release failed", error.get());
        return counts;
    }

    /** The actual fixture UI remains usable after its bench ends, then must release when its owner drops. */
    public record FixtureLifecycle(java.lang.ref.WeakReference<KeptBench> bench,
            java.lang.ref.WeakReference<?> ui, Object[] heldUi, boolean started, boolean stopped) {
        public void drop() { heldUi[0] = null; }
    }

    public static FixtureLifecycle retiredRendererFixture() throws Exception {
        KeptBench other = new KeptBench(null);
        // The actual rail attached, without a city or a window. Until UX2 it made the minimap and started its AnimationTimer, which the
        // layout stopped; since UX2 the rail is its buttons alone and starts no timer: drawn with every button, and nothing running.
        other.ui.refreshTabRail();
        boolean started = other.ui.tabRail.getChildren().size() == other.ui.railKeys().size();
        other.passes();
        boolean stopped = other.ui.tabRail.getChildren().stream().noneMatch(n -> n instanceof javafx.scene.canvas.Canvas);
        other.release();
        return new FixtureLifecycle(new java.lang.ref.WeakReference<>(other),
                new java.lang.ref.WeakReference<>(other.ui), new Object[]{other.ui}, started, stopped);
    }

    /** A real skin viewport's reconstructible bitmap, containing a non-reconstructible Canvas drawing. */
    public record BitmapPicture(javafx.scene.layout.StackPane root, ScrollPane pane, Label label) {
        public int[] pixels() throws Exception { passes(root.getScene(), root); return pixelsOf(root); }
        public Node viewport() { return pane.lookup(".viewport"); }
        public java.util.Set<Object> caches() throws ReflectiveOperationException { return bitmapCaches(List.of(viewport())); }
        public void state(String text) { label.setText(text); }
    }

    /** ScrollPaneSkin itself enables the viewport bitmap cache; no production cache flag is changed. */
    public BitmapPicture bitmapCachePicture() throws Exception {
        var label = new Label("state A");
        var canvas = new javafx.scene.canvas.Canvas(80, 60);
        canvas.getGraphicsContext2D().setFill(javafx.scene.paint.Color.RED);
        canvas.getGraphicsContext2D().fillRect(3, 4, 40, 30);
        var content = new VBox(4, label, canvas);
        for (int i = 0; i < 40; i++) content.getChildren().add(new Label("row " + i));
        var pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        var host = new javafx.scene.layout.StackPane(pane);
        var sc = new Scene(host, 640, 360);
        ui.applyTheme(sc);
        passes(sc, host);
        return new BitmapPicture(host, pane, label);
    }

    /** Every box (Pane) under a node and the children it holds now. */
    private static void boxesOf(Node n, java.util.Map<Pane, List<Node>> out) {
        if (n instanceof Pane p) out.put(p, new ArrayList<>(p.getChildren()));
        if (n instanceof Labeled l && l.getGraphic() != null) boxesOf(l.getGraphic(), out);
        if (n instanceof ScrollPane sp && sp.getContent() != null) boxesOf(sp.getContent(), out);
        if (n instanceof Group g) for (Node k : new ArrayList<>(g.getChildren())) boxesOf(k, out);
        if (n instanceof Region r && !(n instanceof Control)) for (Node k : new ArrayList<>(r.getChildrenUnmodifiable())) boxesOf(k, out);
    }

    /** One figure on the page made wrong (see spoil()). */
    public String spoilPage() {
        return spoil(new ArrayList<>(column.getChildren()));
    }

    /** A fold's key put in a set or taken out of it. */
    private static void fold(java.util.Set<String> open, String key, boolean on) {
        if (on) open.add(key);
        else open.remove(key);
    }

    /* ----- the hands on what reshapes the pages ----- */

    /** Infrastructure on one of its pages (and on Freight, a division), as its strip would (the show method normalises the two; the draw does not). */
    public void infraOpen(String page, String division) {
        ui.infrastructureScreen.infraPage = page;
        ui.infrastructureScreen.freightDivision = division;
    }

    /** One of Infrastructure's folds ("roads", "transit", "railway", "freight") opened or closed. */
    public void infraFold(String name, boolean open) {
        fold(ui.infrastructureScreen.detailsOpen, name, open);
    }

    /** Every sub-page of Services as {system, page}, in the strips' order. */
    public static List<String[]> servicesPages() {
        List<String[]> out = new ArrayList<>();
        for (ServicesScreen.ServiceArea area : ServicesScreen.serviceAreas()) {
            for (String page : area.pages()) out.add(new String[]{area.name(), page});
        }
        return out;
    }

    /** Services on one sub-page, as the two strips would. */
    public void servicesOpen(String area, String page) {
        ui.servicesScreen.serviceArea = area;
        ui.servicesScreen.servicePage = page;
    }

    /** Whether the page has what this fold lays out: the ladder's table where a stage has a seat, the prisons' statement where one stands (UX9: else the page is one line); the rest always. */
    public boolean servicesFoldStands(String key) {
        return switch (key) {
            case "education:ladder" -> !ui.servicesScreen.noBasicStands();
            case "safety:prisons" -> !ui.servicesScreen.noPrison();
            default -> true;
        };
    }

    /** One of Services' folds ("health:sick", "safety:police"...) opened or closed. */
    public void servicesFold(String key, boolean open) {
        fold(ui.servicesScreen.detailsOpen, key, open);
    }

    /* ----- UX20 (H-K1): Services' tabs, the parts of a page, its folds' toggles and After school's switch ----- */

    /** The page every system's books sheet is (Services' "Books"), a page no tab lists: the door "The books, wide" opens it. */
    public static String servicesBooks() {
        return ServicesScreen.BOOKS;
    }

    /**
     * One of Services' four system tabs as the page drew it: its chip, its name, its worst figure and its dot, with what the model says the
     * figure and the dot are now (ServicesScreen.areaWorstFigure() over CityNeeds.measure(): the row CityNeeds.figure() writes, and that row's verdict).
     */
    public record Tab(String area, Node chip, Label name, Label figure, Node dot, String words, boolean dotShowsLevel) { }

    /** The tabs of the strip the page has drawn, one per system in the strip's order; a tab the page does not show is left out. */
    public List<Tab> servicesTabs() {
        List<ham.citybuildersim.CityNeeds.Need> all = ham.citybuildersim.CityNeeds.measure(ui.game, SummaryScreen.WORDS);
        List<Tab> out = new ArrayList<>();
        for (ServicesScreen.ServiceArea a : ServicesScreen.serviceAreas()) {
            Tab[] found = {null};
            each(column, n -> {
                if (found[0] != null || !(n instanceof Label name) || !a.name().equals(name.getText())) return;
                // The tab's top row is [icon, name, dot], over the figure in a two-row column inside the chip.
                if (!(name.getParent() instanceof HBox top) || top.getChildren().size() < 3 || !(top.getParent() instanceof VBox stack)
                        || stack.getChildren().size() != 2 || stack.getChildren().get(0) != top
                        || !(stack.getChildren().get(1) instanceof Label figure) || stack.getParent() == null) return;
                Node dot = top.getChildren().get(2);
                ServicesScreen.Worst worst = ServicesScreen.areaWorstFigure(a.name(), all);
                boolean level = dot.getStyle() != null && dot.getStyle().contains("-fx-background-color: " + BuildScreen.verdict(worst.level()));
                found[0] = new Tab(a.name(), stack.getParent(), name, figure, dot, worst.words(), level);
            });
            if (found[0] != null) out.add(found[0]);
        }
        return out;
    }

    /** The scroller of the Services page as drawn (the outermost one in the page), or null when there is none. */
    public ScrollPane servicesScroller() {
        ScrollPane[] found = {null};
        each(column, n -> {
            if (found[0] == null && n instanceof ScrollPane sp) found[0] = sp;
        });
        return found[0];
    }

    /**
     * The page's parts by name, in the page's order: each child of the page's box (what the scroller holds, under its padding), named by its
     * class and the first words on it with no figure in them (a group's title, a card's caption), a second of one name "#2". A part
     * with no such words (a row of figures) is named by the titled part it follows, so a row that comes and goes does not rename the
     * ones after it. A part the page does not hold is absent, so a part that went missing is a part the harness did not find.
     */
    public java.util.Map<String, Node> servicesParts() {
        java.util.Map<String, Node> out = new java.util.LinkedHashMap<>();
        ScrollPane sc = servicesScroller();
        if (sc == null || !(sc.getContent() instanceof javafx.scene.Parent content) || content.getChildrenUnmodifiable().isEmpty()
                || !(content.getChildrenUnmodifiable().get(0) instanceof Pane page)) return out;
        java.util.Map<String, Integer> seen = new java.util.HashMap<>();
        String after = "the top";
        for (Node part : page.getChildren()) {
            String[] title = {""};
            each(part, n -> {
                if (title[0].isEmpty() && n instanceof Labeled l && l.getText() != null && !l.getText().isBlank()
                        && l.getText().chars().noneMatch(c -> Character.isDigit(c) || c == '%')) title[0] = l.getText();
            });
            String name = part.getClass().getSimpleName() + ": " + (title[0].isEmpty() ? "(after " + after + ")" : title[0]);
            if (!title[0].isEmpty()) after = name;
            int k = seen.merge(name, 1, Integer::sum);
            out.put(k == 1 ? name : name + " #" + k, part);
        }
        return out;
    }

    /** Every fold's toggle on the page (the line a click opens or closes), in the page's order. */
    public List<Labeled> foldToggles() {
        List<Labeled> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof Labeled l && l.getText() != null && (l.getText().startsWith("details ▸") || l.getText().startsWith("details ▾"))) out.add(l);
        });
        return out;
    }

    /** Whether a fold's toggle says it is open. */
    public static boolean foldOpen(Labeled toggle) {
        return toggle.getText().startsWith("details ▾");
    }

    /** The two chips of After school's switch of the adult's working life (Young adults, Established adults), as the page draws them. */
    public List<javafx.scene.control.Button> afterSchoolSwitch() {
        return chips(ham.citybuildersim.AdultStage.YOUNG.getLabel(), ham.citybuildersim.AdultStage.ESTABLISHED.getLabel());
    }

    /** After school's switch put on a stage as a click on its chip would (the screen's field; the next draw shows it). */
    public void afterSchoolStage(ham.citybuildersim.AdultStage stage) {
        try {
            java.lang.reflect.Field f = ServicesScreen.class.getDeclaredField("schoolingStage");
            f.setAccessible(true);
            f.set(ui.servicesScreen, stage);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("After school's stage field: " + e);
        }
    }

    /** The stage After school's switch is on, as the screen holds it. */
    public ham.citybuildersim.AdultStage afterSchoolStage() {
        try {
            java.lang.reflect.Field f = ServicesScreen.class.getDeclaredField("schoolingStage");
            f.setAccessible(true);
            return (ham.citybuildersim.AdultStage) f.get(ui.servicesScreen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("After school's stage field: " + e);
        }
    }

    /** The land office's side (0 north to 3 west) picked, as its chip or the map would: no place on it yet. */
    public void landSide(int side) {
        ui.landScreen.side = side;
        ui.landScreen.place = -1;
    }

    /** The offer at a place (0 to 5) on the side shown picked, as its row would. */
    public void landPlace(int place) {
        ui.landScreen.place = place;
    }

    /** The side the office shows. */
    public int landSide() {
        return ui.landScreen.side;
    }

    /** How many offers "Buy the best N" is set to buy (the draw holds it inside what is listed). */
    public void landCount(int n) {
        ui.landScreen.nextCount = n;
    }

    /** The office's "details" fold opened or closed. */
    public void landDetails(boolean open) {
        ui.landScreen.detailsOpen = open;
    }

    /** How the office pays: from the vault (true) or by converting cash (false), as its toggle sets it. */
    public void landPay(boolean fromVault) {
        ui.game.setLandPaidFromVault(fromVault);
    }

    /** Whether the office pays from the vault. */
    public boolean landPaidFromVault() {
        return ui.game.isLandPaidFromVault();
    }

    /** How many offers are listed. */
    public int landListed() {
        return ui.game.landShelf().size();
    }

    /** The first count of the best offers the city cannot pay for as it stands, or null when none needs funding or none has dry ground. */
    public List<Integer> landFundingIds() {
        List<Integer> dryAll = ui.game.nextLandParcels(Integer.MAX_VALUE);
        for (int n = 1; n <= dryAll.size(); n++) {
            List<Integer> ids = List.copyOf(dryAll.subList(0, n));
            if (ui.game.landNeedsFunding(ids)) return ids;
        }
        return null;
    }

    /** The best offer bought through the model, as its row's Buy would (the receipt shows until the month turns); why not, or null when it was. */
    public String landBuy() {
        List<Integer> ids = ui.game.nextLandParcels(1);
        if (ids.isEmpty()) return "nothing is listed";
        if (ui.game.landNeedsFunding(ids)) return "the city cannot pay for the best offer";
        return ui.game.buyLandParcels(ids) == 1 ? null : "the best offer was not bought";
    }

    /**
     * Offers bought, the best first through the model (Game.buyLandParcels(), as a row's Buy), until the city cannot pay for the
     * best one as it stands, so that the funding page exists: how many it took, or -1 when the limit came first or nothing was left.
     */
    public int landBuyUntilShort(int limit) {
        for (int i = 0; i < limit; i++) {
            List<Integer> ids = ui.game.nextLandParcels(1);
            if (ids.isEmpty()) return -1;
            if (ui.game.landNeedsFunding(ids)) return i;
            if (ui.game.buyLandParcels(ids) != 1) return -1;
        }
        return -1;
    }

    /** How many sectors wait on ground (the office's waiting card lists them). */
    public int landWaiting() {
        return ui.landScreen.waitingNames().size();
    }

    /** Whether the land office holds a receipt now. */
    public boolean landReceipt() {
        String r = ui.game.getLastLandReceipt();
        return r != null && !r.isEmpty();
    }

    /** Whether the city owns no ore and no oil: the office draws one line, "Ore and oil: none owned", where it would draw the Ore card (UX9). */
    public boolean landOreEmpty() {
        return ui.landScreen.oreEmpty();
    }

    /** Whether the city owns ground on a second landmass, so that the office lists its ground by landmass (a table kept since KP4: SectorScreen.oilTable, whose rows are scopes). */
    public boolean landLandmasses() {
        return ui.landScreen.landmassesTable() != null;
    }

    /* ----- the controls (the rule: a control keeps the player's hand) ----- */

    /** Infrastructure shown, as the rail's tab or a month landing shows it: the real show method (the chrome, then the page kept). */
    public void showInfrastructure() {
        ensureWindow();
        ui.infrastructureScreen.showInfrastructureMenu();
    }

    /** The first slider on the page - Transit's fare - or null. */
    public javafx.scene.control.Slider slider() {
        return first(javafx.scene.control.Slider.class);
    }

    /** Whether the player holds a node (Kept.held). */
    public static boolean held(Node n) {
        return Kept.held(n);
    }

    /** The reading beside a slider, as the latest draw made it (the label the slider's listener writes). */
    public static Label readingOf(javafx.scene.control.Slider s) {
        for (Object v : s.getProperties().values()) if (v instanceof Label l) return l;
        return null;
    }

    /** What the dial's ladder says its thumb shows, as the latest draw built it (Ladder.shown()). */
    public static double shownBy(javafx.scene.control.Slider s) {
        for (Object v : s.getProperties().values()) if (v instanceof Ladder l) return l.shown();
        return Double.NaN;
    }

    /** A primary press on a node, as the pointer's. */
    public static void press(Node n) {
        fireMouse(n, javafx.scene.input.MouseEvent.MOUSE_PRESSED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
    }

    /** ...and the release (the node's own release handler runs: for the fare dial, it stages the thumb and redraws the screen). */
    public static void release(Node n) {
        fireMouse(n, javafx.scene.input.MouseEvent.MOUSE_RELEASED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
    }

    /** The staged fare, or NaN when none is. */
    public double stagedFare() {
        return ui.policyScreen.isStaged("fare") ? ui.policyScreen.staged("fare", Double.NaN) : Double.NaN;
    }

    /** The fare put back as it is, as the card's "Leave it as it is" does (it drops the proposal). */
    public void unstageFare() {
        ui.policyScreen.unstage("fare");
    }

    /** The fare staged at a value, as a release on the dial stages it. */
    public void stageFare(double value) {
        ui.policyScreen.stage("fare", value);
    }

    /**
     * The filter box of City History as it is now, or null when the page has none: the page's first text field
     * outside its charts (since UX23-C the big chart has boxes of its own, From, To and its picker's search).
     */
    private javafx.scene.control.TextField filter() {
        List<javafx.scene.control.TextField> found = new ArrayList<>();
        each(column, n -> {
            if (found.isEmpty() && n instanceof javafx.scene.control.TextField f && !inChart(f)) found.add(f);
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /** Whether a node stands inside a TimeChart (UX23-C). */
    private static boolean inChart(Node n) {
        for (Node p = n.getParent(); p != null; p = p.getParent()) if (p instanceof TimeChart) return true;
        return false;
    }

    /**
     * The big chart's From box given the focus and then, unless `text` is null, words typed into it, as the player
     * would (UX23-C): the focus by requestFocus, or by reflection where the scene has no window. Returns what the
     * box showed before.
     */
    public String historyFromFocus(String text) throws ReflectiveOperationException {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big == null) return null;
        javafx.scene.control.TextField box = big.fromBox;
        String was = box.getText();
        box.requestFocus();
        if (!box.isFocused()) {
            Method m = Node.class.getDeclaredMethod("setFocused", boolean.class);
            m.setAccessible(true);
            m.invoke(box, true);
        }
        if (text != null) {
            box.setText(text);
            box.positionCaret(text.length());
        }
        return was;
    }

    /** The big chart's From box: the node, its text and whether it has the focus (UX23-C). */
    public Object[] historyFromState() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? null : new Object[]{big.fromBox, big.fromBox.getText(), big.fromBox.isFocused()};
    }

    /** The From box left, its focus taken off with whatever it holds, as the player leaves it (UX23-C). */
    public void historyFromBlur() throws ReflectiveOperationException {
        TimeChart big = ui.historyScreen.charts()[0];
        if (big == null) return;
        Method m = Node.class.getDeclaredMethod("setFocused", boolean.class);
        m.setAccessible(true);
        m.invoke(big.fromBox, false);
    }

    /** The big chart's window's first month as its From box writes it, and whether the window is on its range (UX23-C). */
    public String historyFromShown() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? null : ham.citybuildersim.CityCalendar.formatShort(big.window().firstMonthShown());
    }

    public boolean historyWindowOnRange() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big != null && big.window().onRange();
    }

    /** The range the big chart's window was last put on, in months (UX23-C; historyRange() puts it on one). */
    public int historyRangeOn() {
        return ui.historyScreen.chartWindow.range();
    }

    /**
     * The box the player types in on City History, which since UX23 is the big chart's picker's search field (the page's own filter
     * box went): null where the page has no chart. The picker has to be open for the box to take the focus (historyPicker()).
     */
    private javafx.scene.control.TextField search() {
        TimeChart big = ui.historyScreen.charts()[0];
        return big == null ? null : big.filterBox;
    }

    /**
     * Words typed into City History's picker search and the box given the focus: how it got it - "requestFocus" when the
     * scene took it, "setFocused by reflection" when this scene has no window to give it (a scene with no stage leaves
     * isFocused() false), or why it could not be given.
     */
    public String historyFilterFocus(String text) throws ReflectiveOperationException {
        return boxFocus(search(), text);
    }

    /** The focus taken off City History's picker search, as another click would. */
    public void historyFilterBlur() throws ReflectiveOperationException {
        javafx.scene.control.TextField box = search();
        if (box != null) boxBlur(box);
    }

    /** City History's picker search: the node, its text, its caret and whether it has the focus. */
    public Object[] historyFilterState() {
        return boxState(search());
    }

    /** Kept.text on City History's picker search: the text it holds after. */
    public String historyFilterSet(String text) {
        return boxSet(search(), text);
    }

    /* =====================================================================
       BUILD AND THE CONSTRUCTION PAGE (KP3): the Build screen's pages and the construction page, kept and built new,
       the hands on what reshapes them, the controls on them and the pointer over them
       ===================================================================== */

    /** The pages the Build tab has: the Overview, then the categories in the strip's order. */
    public static List<String> buildPages() {
        List<String> out = new ArrayList<>();
        out.add(BuildAdvice.OVERVIEW);
        for (BuildAdvice.Category c : BuildAdvice.categories()) out.add(c.name());
        return out;
    }

    /** Whether a Build page is one of the city's five (rings, and a card on each), else the Overview or a market category. */
    public static boolean buildIsCity(String name) {
        BuildAdvice.Category c = BuildAdvice.category(name);
        return c != null && c.cityBuilds();
    }

    /** The rings a city category has, by their labels in the page's order (none for the Overview and the market's). */
    public static List<String> buildRings(String category) {
        List<String> out = new ArrayList<>();
        for (BuildAdvice.Measure m : BuildAdvice.measuresOf(category)) out.add(m.label());
        return out;
    }

    /**
     * The Build screen as BuildScreen has it: whichever page `buildCategory` names, the Overview or a category, set up as its
     * show method sets it up and drawn by its draw; a page other than the one the pool last drew is the arrival that forgets
     * the pool, as keepBuild() makes it (BuildScreen.arrival(): a page built new has a pool of its own and forgets nothing).
     * It opens on `start` with `orders` (a building's name to the count dialled up on its card), the stat cards of `pins` (building names)
     * pinned open, and no ring picked. The shared state a page leaves on the screen (the order bar, the keyboard's cards) is the last
     * page drawn's: a kept draw sets it right before a stepper is used.
     */
    public Page build(String name, String start, java.util.Map<String, Long> orders) {
        return build(name, start, orders, java.util.Set.of());
    }

    /** ...with the details of these buildings opened, the first of them picked. */
    public Page build(String name, String start, java.util.Map<String, Long> orders, java.util.Set<String> pins) {
        BuildScreen s = ui.buildScreen;
        return new Page(name, "handleAllBuildingMenus", () -> s.pool, pool -> {
            String at = BuildAdvice.category(s.buildCategory) == null ? BuildAdvice.OVERVIEW : s.buildCategory;
            Runnable draw = s.drawOf(at);
            if (pool == s.pool) s.arrival(at);
            return timed(pool, draw);
        }, () -> {
            s.forget();
            s.buildCategory = start;
            s.measurePicked.clear();
            s.orderQty.clear();
            s.orderQty.putAll(orders);
            s.pinnedStats.clear();
            s.pinnedStats.addAll(pins);
            s.panel.leaveCity();
            if (!pins.isEmpty()) s.panel.picked = pins.iterator().next();
        });
    }

    /** The Build screen on a page, as a tile or the strip's chip opens it (the next draw is the arrival). */
    public void buildOpen(String name) {
        ui.buildScreen.buildCategory = name;
    }

    /** The page the Build screen is on. */
    public String buildPage() {
        return ui.buildScreen.buildCategory;
    }

    /** The ring at a place on a city category picked, as its card's click does (the click then draws the page again). */
    public void buildRing(String category, int i) {
        ui.buildScreen.measurePicked.put(category, BuildAdvice.measuresOf(category).get(i));
    }

    /** Automatic building turned on or off through the model, as its switch does. */
    public void buildAuto(boolean on) {
        ui.game.getAutoBuilder().setOn(on, ui.game.getDecisions());
    }

    /** Whether automatic building is on. */
    public boolean buildAuto() {
        return ui.game.getAutoBuilder().isOn();
    }

    /** The names of the buildings with a card on the page as the last draw laid it, in the page's order (the keyboard's list). */
    public List<String> buildCardNames() {
        List<String> out = new ArrayList<>();
        for (BuildScreen.PageCard c : ui.buildScreen.pageCards) out.add(c.template().getName());
        return out;
    }

    /** The buildings' tiles on the page now - the catalogue's rows in its wide form - in the order the page laid them out (BuildPanel.TILE). */
    private List<Region> tileNodes() {
        List<Region> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof Region r && r.getProperties().get(BuildPanel.TILE) instanceof String) out.add(r);
        });
        return out;
    }

    /** The first node of a class under a root that passes a test, or null. */
    private static <T extends Node> T find(Node root, Class<T> type, java.util.function.Predicate<T> test) {
        List<T> found = new ArrayList<>();
        each(root, n -> {
            if (found.isEmpty() && type.isInstance(n) && test.test(type.cast(n))) found.add(type.cast(n));
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /** The buildings with a tile on the page, in the order it lays them out. */
    public List<String> buildTileNames() {
        List<String> out = new ArrayList<>();
        for (Region r : tileNodes()) out.add((String) r.getProperties().get(BuildPanel.TILE));
        return out;
    }

    /** Whether the Build screen shows NEW on a template's tile now (R5): its one rule, which the tile, the category's dot and the strip all ask. */
    public boolean buildShowsNew(BuildingsTemplate t) {
        return ui.buildScreen.showsNew(t);
    }

    /** The rule alone (R5): NEW while the model says so and the card was not first drawn in an earlier month than `month`. */
    public static boolean buildShowsNew(boolean modelNew, Integer firstDrawn, int month) {
        return BuildScreen.showsNew(modelNew, firstDrawn, month);
    }

    /** The month a template's card was first drawn in while it was NEW (R5), or null for one the screen has not drawn. */
    public Integer buildNewSeen(BuildingsTemplate t) {
        return ui.buildScreen.newSeen.get(t.getId());
    }

    /** The templates that show NEW on the Build screen now (R5), in the templates' order. */
    public List<BuildingsTemplate> buildShownNew() {
        return ui.buildScreen.shownNew();
    }

    /** How many NEW marks the Build page shows (R5): the tiles that say NEW in their corners, and the card picked. */
    public int buildNewChips() {
        int[] n = {0};
        each(column, node -> {
            if (node instanceof Label l && "NEW".equals(l.getText())) n[0]++;
        });
        return n[0];
    }

    /** The words of the strip under the Build page's head that says what is new on the page (R5), or null when there is none. */
    public String buildNewStrip() {
        Label l = find(column, Label.class, x -> x.getText() != null && x.getText().startsWith("New · "));
        return l == null ? null : l.getText();
    }

    /** How many of those strips the page has (UX7). */
    public int buildNewStrips() {
        int[] n = {0};
        each(column, node -> {
            if (node instanceof Label l && l.getText() != null && l.getText().startsWith("New · ")) n[0]++;
        });
        return n[0];
    }

    /** The category buttons at the Build page's head that carry the discovery's dot (R5), ringed so that it is told from a need's, by their names. */
    public List<String> buildNewDots() {
        List<String> out = new ArrayList<>();
        each(column, node -> {
            if (node instanceof javafx.scene.layout.StackPane b && b.getProperties().get(BuildPanel.CATEGORY) instanceof String name
                    && b.getChildren().stream().anyMatch(k -> k.getStyle() != null && k.getStyle().contains("-fx-border-color: " + Palette.TEXT_HEAD))) {
                out.add(name);
            }
        });
        return out;
    }

    /** How many tiles on the Build page have the discovery's violet for their square's edge (R5). */
    public int buildNewEdges() {
        int[] n = {0};
        for (Region tile : tileNodes()) {
            Node square = tile instanceof Pane p && !p.getChildren().isEmpty() ? p.getChildren().get(0) : null;
            if (square != null && square.getStyle() != null && square.getStyle().contains("-fx-border-color: " + Palette.DISCOVERY)) n[0]++;
        }
        return n[0];
    }

    /** A building's tile picked, as its click does (the click then draws the page again). False when the page has no such tile. */
    public boolean buildPick(int tile) {
        List<String> names = buildTileNames();
        return tile < names.size() && buildPick(names.get(tile));
    }

    /** ...or by its name, wherever it is on the screen; none for null. */
    public boolean buildPick(String building) {
        ui.buildScreen.panel.picked = building;
        return true;
    }

    /** The building picked, whose card is at the page's foot; null for none. */
    public String buildPicked() {
        return ui.buildScreen.panel.picked;
    }

    /** A click on a tile, as the pointer's, which draws the page again. False when the page has no tile of it. */
    public boolean buildClick(String building) {
        for (Region r : tileNodes()) {
            if (!building.equals(r.getProperties().get(BuildPanel.TILE))) continue;
            fireMouse(r, javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
            return true;
        }
        return false;
    }

    /** The count's field on the card at the page's foot; null with no card there. */
    public javafx.scene.control.TextField buildField() {
        return find(column, javafx.scene.control.TextField.class, f -> "1".equals(f.getPromptText()));
    }

    /** A count typed in the foot's field, with its actual repricing and order-bar refill. False when no card is there. */
    public boolean buildType(String words) {
        javafx.scene.control.TextField f = buildField();
        if (f == null) return false;
        f.setText(words);
        return true;
    }

    /** The arrow up or down in the foot's count, as the player's key. */
    public boolean buildArrow(boolean up) {
        javafx.scene.control.TextField f = buildField();
        if (f == null || f.getOnKeyPressed() == null) return false;
        javafx.scene.input.KeyCode key = up ? javafx.scene.input.KeyCode.UP : javafx.scene.input.KeyCode.DOWN;
        f.getOnKeyPressed().handle(new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
        return true;
    }

    /** The "×n" in a tile's corner, as the page shows it now; null with none dialled. */
    public String buildMark(int tile) {
        List<Region> tiles = tileNodes();
        if (tile >= tiles.size()) return null;
        Label l = find(tiles.get(tile), Label.class, x -> x.getText() != null && x.getText().matches("×[0-9.,]+[kMBTPE]?"));
        return l == null ? null : l.getText();
    }

    /** The filters as the player sets them (the press then draws the page again): by the filter's name, and whether the city's own alone. */
    public void buildShow(String filter, boolean mine) {
        ui.buildScreen.panel.show = BuildTiles.Show.valueOf(filter);
        ui.buildScreen.panel.mine = mine;
    }

    /** The sort, as the player sets it, by its name. */
    public void buildSort(String by) {
        ui.buildScreen.panel.sort = BuildTiles.Sort.valueOf(by);
    }

    /** Every family folded, or none. */
    public void buildFold(boolean all) {
        ui.buildScreen.panel.folded.clear();
        if (all) ui.buildScreen.panel.folded.addAll(java.util.EnumSet.allOf(BuildingLook.Family.class));
    }

    /** What the filter may be. */
    public static List<String> buildFilters() {
        return java.util.Arrays.stream(BuildTiles.Show.values()).map(Enum::name).toList();
    }

    /** ...and the sort. */
    public static List<String> buildSorts() {
        return java.util.Arrays.stream(BuildTiles.Sort.values()).map(Enum::name).toList();
    }

    /* ----- pressed, as the player's pointer and keys do (UX7) ----- */

    /** A family's header clicked, by its name: folds or unfolds it. False when the page has none such. */
    public boolean buildPressFamily(String name) {
        return clicked(find(column, Region.class, r -> r.getProperties().get(BuildPanel.FAMILY) instanceof BuildingLook.Family f && f.label().equals(name)));
    }

    /** Whether a family's header says words, in a label of its own. */
    public boolean buildFamilySays(String name, String words) {
        Region head = find(column, Region.class, r -> r.getProperties().get(BuildPanel.FAMILY) instanceof BuildingLook.Family f && f.label().equals(name));
        return head != null && find(head, Label.class, l -> words.equals(l.getText())) != null;
    }

    /** A filter clicked - "All", "Needed now", "Can staff", "The city's own" - or a column's head of the catalogue, by the words it starts with. */
    public boolean buildPress(String words) {
        return clicked(find(column, Label.class, l -> l.getText() != null && l.getText().startsWith(words) && l.getOnMouseClicked() != null));
    }

    private static boolean clicked(Node n) {
        if (n == null) return false;
        click(n);
        return true;
    }

    /** Enter on the page (UserInterface's key filter): whether there was anything to build. */
    public boolean buildEnter() { return ui.buildScreen.buildPending(); }

    /** ...and Backspace: whether anything was cleared. */
    public boolean buildBackspace() { return ui.buildScreen.clearPending(); }

    /** Whether the keys' caption is on the page. */
    public boolean buildHint() {
        Label l = find(column, Label.class, x -> x.getText() != null && x.getText().startsWith("↵ builds"));
        return l != null && l.isVisible() && l.isManaged();
    }

    /** What the page's buttons say, each Build among them: the card's and the order bar's. */
    public List<String> buildPresses() {
        List<String> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null && b.press().main().startsWith("Build")) out.add(b.press().main());
        });
        return out;
    }

    /** A ring opened from another screen's door (BuildScreen.openOn()), by its place on a city category. */
    public void buildOpenOn(String category, int i) { ui.buildScreen.openOn(BuildAdvice.measuresOf(category).get(i)); }

    /** The count a building has dialled up on its card. */
    public long buildOrdered(String building) {
        return ui.buildScreen.orderQty.getOrDefault(building, 0L);
    }

    /** Whether the page shows a label with exactly these words (the order bar's line of the order, "3 × Walk-in Clinic"). */
    public boolean buildBarShows(String words) {
        return find(column, Label.class, x -> words.equals(x.getText())) != null;
    }

    /** A building's details opened under its card, or put away, as the card's (i) does (the click then draws the page again). */
    public void buildDetails(String building, boolean open) {
        if (open) ui.buildScreen.pinnedStats.add(building);
        else ui.buildScreen.pinnedStats.remove(building);
    }

    /** A click on the card's (i), as the pointer's, which draws the page again. False with no card at the foot. */
    public boolean buildInfo() {
        Label info = find(column, Label.class, x -> "i".equals(x.getText()) && x.getOnMouseClicked() != null);
        if (info == null) return false;
        fireMouse(info, javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
        return true;
    }

    /** How many times the order bar has been filled since the screen was made (BuildScreen.barFills). */
    public int buildBarFills() {
        return ui.buildScreen.barFills;
    }

    /**
     * The order on the Build page's card as the last draw laid it (QN1, NewUnitCheck 7; UX7: the card of the building picked, at the
     * page's foot): the building it orders, its reprice, its Build button and its count's field (BuildScreen.orderControls()). The nodes
     * are kept draw after draw and carry the last draw's closures, so a caller can hold them through a month and a changed fitting input
     * and press them there, as a player does; the reprice is the last draw's own, made afresh at each.
     */
    public record BuildOrder(BuildingsTemplate template, Runnable reprice, Node button, javafx.scene.control.TextField count) { }

    /** The order on the card of this building, as the last draw laid it; null unless it is the one picked. */
    public BuildOrder buildOrder(String building) {
        if (!building.equals(buildPicked())) return null;
        for (BuildScreen.PageCard c : ui.buildScreen.pageCards) {
            if (!c.template().getName().equals(building)) continue;
            Pieces.ActionButton button = find(column, Pieces.ActionButton.class,
                    b -> b.press() != null && b.press().main() != null && b.press().main().startsWith("Build"));
            return new BuildOrder(c.template(), c.reprice(), button, buildField());
        }
        return null;
    }

    /** A primary click on a node, as the pointer's: a Build button's press runs on the click (Pieces.ActionButton). */
    public static void click(Node n) {
        fireMouse(n, javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
    }

    /** Whether the page shows a label whose words contain these (the order bar's posts, "600 unskilled workers"). */
    public boolean buildBarSays(String part) {
        return find(column, Label.class, x -> x.getText() != null && x.getText().contains(part)) != null;
    }

    /** The heading, number and breakdown in the selected Build card's staff figure. */
    public List<String> buildStaffFigure() {
        VBox figure = find(column, VBox.class, box -> box.getChildren().size() == 3
                && box.getChildren().getFirst() instanceof Label title
                && ("STAFF".equals(title.getText()) || "NET STAFF".equals(title.getText())));
        return figure == null ? List.of() : List.of(((Label) figure.getChildren().getFirst()).getText(),
                ((Label) ((HBox) figure.getChildren().get(1)).getChildren().getLast()).getText(),
                ((Label) figure.getChildren().getLast()).getText());
    }

    /** The order bar's needs label, under the combined price. */
    public String buildOrderNeeds() {
        VBox quote = find(column, VBox.class, box -> box.getChildren().size() == 3
                && box.getChildren().get(1) instanceof Label price && price.getText().contains(" total · Treasury ")
                && box.getChildren().getLast() instanceof Label);
        return quote == null ? "" : ((Label) quote.getChildren().getLast()).getText();
    }

    /** Whether the selected card's open needs line starts with these posts. */
    public boolean buildCardNeedsSays(String posts) {
        return find(column, Label.class, label -> label.getText() != null && label.getText().startsWith(posts)
                && (label.getText().contains(" · Upkeep and wages ") || label.getText().contains(" · saves ")
                    || label.getText().endsWith(" · No upkeep or wages"))) != null;
    }

    /** The value next to the named stat in the open Build card. */
    public String buildStatValue(String name) {
        HBox row = find(column, HBox.class, box -> box.getChildren().size() == 3
                && box.getChildren().getFirst() instanceof Label title && name.equals(title.getText())
                && box.getChildren().getLast() instanceof Label);
        return row == null ? null : ((Label) row.getChildren().getLast()).getText();
    }

    /** What is dialled up of a building now (BuildScreen.orderQty). */
    public long buildDialled(String building) {
        return ui.buildScreen.orderQty.getOrDefault(building, 0L);
    }

    /** The words under a card's hero figure (BuildScreen.heroDetail()): a maker's other goods and what it is made from. */
    public String buildHeroDetail(ham.citybuildersim.BuildCard.Figures f) {
        return ui.buildScreen.heroDetail(f);
    }

    /** The words beside a market group's heading (BuildScreen.groupSubtitle()): what a maker group makes and what from. */
    public String buildGroupSubtitle(ham.citybuildersim.BuildCard.Group group) {
        return ui.buildScreen.groupSubtitle(group);
    }

    /** A card's sentences, as its details lay them (BuildScreen.whatItDoes(t, unit)): of the card's new unit. */
    public List<String> buildWhatItDoes(ham.citybuildersim.BuildCard.Figures f) {
        return ui.buildScreen.whatItDoes(f.template(), f.newUnit());
    }

    /** Whether the stat card of a building is pinned open. */
    public boolean buildPinned(String building) {
        return ui.buildScreen.pinnedStats.contains(building);
    }

    /** The Build screen shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showBuild() {
        ensureWindow();
        BuildScreen s = ui.buildScreen;
        BuildAdvice.Category c = BuildAdvice.category(s.buildCategory);
        if (c == null) s.showOverview();
        else s.showCityCategory(c);
    }

    /** The stopped pages' kinds, by the way the model refuses an order. */
    public static final List<String> STOPPED = List.of("deposit", "coast", "river", "bridge", "licence", "land", "water");

    private static Game.BuildResult refusalOf(String kind) {
        return switch (kind) {
            case "deposit" -> Game.BuildResult.NO_DEPOSIT;
            case "coast" -> Game.BuildResult.NO_COAST;
            case "river" -> Game.BuildResult.NO_RIVER;
            case "water" -> Game.BuildResult.NO_WATER;
            case "bridge" -> Game.BuildResult.NO_BRIDGE;
            case "licence" -> Game.BuildResult.NO_LICENCE;
            case "land" -> Game.BuildResult.NO_LAND;
            default -> throw new IllegalArgumentException(kind);
        };
    }

    /** Whether a building is of the kind that can meet this refusal at all (it names the page): a mine for ore, a plant or terminal for the sea... */
    private boolean namesRefusal(String kind, BuildingsTemplate t) {
        return switch (kind) {
            case "deposit" -> Game.siteOf(t) != null;
            case "coast" -> ham.citybuildersim.Ports.isPort(t) || t.getName().equals("Desalination Plant");
            case "river" -> ham.citybuildersim.BuildCard.hydro(ui.game, t) != null;
            case "water" -> t.cooling();
            case "bridge" -> t.isBridge();
            case "licence" -> t.getRequiresLicence() != null;
            default -> true;
        };
    }

    /**
     * A building and a count the model refuses for this reason (Game.buildRunStop(), the check an order passes before money),
     * found by trying every building at a few counts: {the building, the count, true}. Where the city has none it is a building
     * that merely names the page (a mine for the deposit, a plant for the coast...) at a count of one: {the building, 1, false};
     * null when no building names it either.
     */
    public Object[] stoppedFor(String kind) {
        Game g = ui.game;
        Game.BuildResult want = refusalOf(kind);
        BuildingsTemplate named = null;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t == null) continue;
            if (named == null && namesRefusal(kind, t)) named = t;
            for (int q : new int[]{1, 100, 10_000}) {
                if (g.buildRunStop(BuildScreen.runOf(t, q)) == want) return new Object[]{t, q, true};
            }
        }
        return named == null ? null : new Object[]{named, 1, false};
    }

    /** The page a build is stopped on, for this kind (STOPPED), this building and count, as it is drawn when the order came from the building's own category. */
    public Page buildStopped(String kind, BuildingsTemplate t, int quantity) {
        BuildScreen s = ui.buildScreen;
        BuildAdvice.Category from = BuildAdvice.categoryOf(t);
        String title = from == null ? BuildAdvice.OVERVIEW : from.name();
        java.util.EnumSet<BuildingType> types = from == null ? java.util.EnumSet.noneOf(BuildingType.class) : from.types();
        String screen = switch (kind) {
            case "deposit" -> "showNoDepositMenu";
            case "coast" -> "showNoCoastMenu";
            case "river" -> "showNoRiverMenu";
            case "water" -> "showNoWaterMenu";
            case "bridge" -> "showNoBridgeMenu";
            case "licence" -> "showNoLicenceMenu";
            case "land" -> "showNoLandMenu";
            default -> throw new IllegalArgumentException(kind);
        };
        return new Page("the no-" + kind + " page (" + quantity + " x " + t.getName() + ")", screen, () -> s.pool, pool -> timed(pool, switch (kind) {
            case "deposit" -> () -> s.drawNoDeposit(t, quantity, title, types);
            case "coast" -> () -> s.drawNoCoast(t, quantity, title, types);
            case "river" -> () -> s.drawNoRiver(t, quantity, title, types);
            case "water" -> () -> s.drawNoWater(t, quantity, title, types);
            case "bridge" -> () -> s.drawNoBridge(t, quantity, title, types);
            case "licence" -> () -> s.drawNoLicence(t, quantity, title, types);
            default -> () -> s.drawNoLand(t, quantity, title, types);
        }), s::forget);
    }

    /**
     * A run the city cannot pay for, for the funding page: the first building and count (a few, the smallest first) such that
     * the model lets some of it ahead and the part it funds costs more than the cash; {the building, the count}, or null when
     * the city can pay for every one of them.
     */
    public Object[] fundingRun() {
        Game g = ui.game;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t == null) continue;
            for (int q : new int[]{1, 10, 100, 1_000, 10_000}) {
                java.util.LinkedHashMap<BuildingsTemplate, Long> run = BuildScreen.runOf(t, q);
                int ahead = g.buildRunAhead(run);
                if (ahead > 0 && g.buildFundingGap(BuildScreen.firstOf(run, ahead)) > 0) return new Object[]{t, q};
            }
        }
        return null;
    }

    /**
     * A run the market cannot lend for, for the funding page with its shortfall (FB6, KBF1): fundingRun()'s building first and then the
     * others, each at ten times the count until the model lets none of it ahead, the first whose two offers, quoted at the cap the page is
     * set to as runOffers() quotes them, are both short with the bids reaching at most one part in `shortBy` of the gap. A run short that
     * many times over stays short through a month's moves in the market and the cash, so the shortfall's lines and the cap's chips are
     * on the page from its first draw to its last; {the building, the count, the gap, what the bond's bids reach, what the bill's reach},
     * or null when no run the model lets ahead is.
     */
    public Object[] fundingRunShort(double shortBy) {
        Object[] first = fundingRun();
        if (first == null) return null;
        Game g = ui.game;
        Auction.Cap cap = ui.buildScreen.fundingCap();
        List<BuildingsTemplate> order = new ArrayList<>();
        order.add((BuildingsTemplate) first[0]);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t != null && !order.contains(t)) order.add(t);
        for (BuildingsTemplate t : order) {
            for (int q = 1; q <= 100_000_000; q *= 10) {
                java.util.LinkedHashMap<BuildingsTemplate, Long> run = BuildScreen.runOf(t, q);
                int ahead = g.buildRunAhead(run);
                if (ahead <= 0) break;
                double gap = g.buildFundingGap(BuildScreen.firstOf(run, ahead));
                if (!(gap > 0)) continue;
                ham.citybuildersim.DebtQuote bond = g.quoteLongBondForCash(gap, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
                ham.citybuildersim.DebtQuote note = g.quoteTBill(gap, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
                if (bond.isShort() && note.isShort() && bond.cashReceived() * shortBy <= gap && note.cashReceived() * shortBy <= gap) {
                    return new Object[]{t, q, gap, bond.cashReceived(), note.cashReceived()};
                }
            }
        }
        return null;
    }

    /**
     * The usual funding page's run, an offer covering the gap (REV-FB6-1): fundingRun()'s building first and then the others, each at ten
     * times the count until the model lets none of it ahead, the first with a gap whose two offers, quoted at the page's cap as runOffers()
     * quotes them, would each still cover `coverBy` times that gap, or since FS4 the largest count inside that decade whose gap they
     * would (found by halves when the decade's own gap is more than the market covers). A run covered that many times over stays covered through a month's moves
     * in the market and the cash, so no shortfall line is on the page from its first draw to its last; {the building, the count, the gap},
     * or null when no run the model lets ahead is.
     */
    public Object[] fundingRunCovered(double coverBy) {
        Object[] first = fundingRun();
        if (first == null) {
            System.out.println("CBK3 BUILD4X no nonempty eligible funding run at m" + ui.game.getMonth());
            return null;
        }
        Game g = ui.game;
        Auction.Cap cap = ui.buildScreen.fundingCap();
        List<String> ineligible = new ArrayList<>(), rejected = new ArrayList<>();
        int[] counts = new int[3]; // no run ahead, no positive gap, rejected quote pairs
        List<BuildingsTemplate> order = new ArrayList<>();
        order.add((BuildingsTemplate) first[0]);
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (t != null && !order.contains(t)) order.add(t);
        for (BuildingsTemplate t : order) {
            int clear = 0;
            for (int q = 1; q <= 100_000_000; q *= 10) {
                double gap = coveredGap(g, t, q);
                if (Double.isNaN(gap)) {
                    counts[0]++;
                    if (ineligible.size() < 8) ineligible.add(t.getName() + " q=" + q + " ahead=0");
                    break;
                }
                if (!(gap > 0)) {
                    counts[1]++;
                    clear = q;
                    continue;
                }
                if (covers(g, gap * coverBy, cap, rejected, counts,
                        t.getName() + " q=" + q + " gap=" + gap + " invoiceFromGap=" + (g.getCash() + gap))) return new Object[]{t, q, gap};
                // FS4: the decade's gap is more than the market covers coverBy times over (a city whose cash buys thousands of the
                // building first has a gap of thousands of them): the largest count since the last with no gap whose gap it still
                // covers, by halves. The gap only grows with the count and an offer only shortens with the sum, so the halves find it;
                // the largest is the one furthest from both edges, the month's cash and the market's bids.
                Object[] best = null;
                int a = clear, b = q;
                while (b - a > 1) {
                    int m = a + (b - a) / 2;
                    double at = coveredGap(g, t, m);
                    if (!Double.isNaN(at) && !(at > 0)) a = m;
                    else if (!Double.isNaN(at) && covers(g, at * coverBy, cap, rejected, counts,
                            t.getName() + " q=" + m + " gap=" + at + " invoiceFromGap=" + (g.getCash() + at))) {
                        best = new Object[]{t, m, at};
                        a = m;
                    } else b = m;
                }
                if (best != null) return best;
                break;
            }
        }
        System.out.println("CBK3 BUILD4X m=" + g.getMonth() + " cash=" + g.getCash()
                + " coverBy=" + coverBy + " cap=" + cap + " lots=" + g.issueLot("Term") + "/" + g.issueLot("Note")
                + " minimum=" + g.minimumIssueSize() + " noAhead=" + counts[0]
                + " noGap=" + counts[1] + " rejectedPairs=" + counts[2] + " loggedPairs=" + rejected.size()
                + " bankEquity=" + g.getBank().equity() + " stableRoom=" + g.getBank().stableDeskRoom());
        for (String row : ineligible) System.out.println("CBK3 BUILD4X eligibility " + row);
        for (String row : rejected) System.out.println("CBK3 BUILD4X rejected " + row);
        return null;
    }

    /** Opening inputs for a real eligible covered run; native quotes/caps/minimums are unchanged. */
    public Object[] causeFundingRunCovered(double coverBy, java.util.function.DoubleConsumer setOpeningCash) {
        Object[] ready = fundingRunCovered(coverBy);
        if (ready != null) return ready;
        Object[] first = fundingRun();
        if (first == null || !(coverBy > 0)) return null;
        Game g = ui.game;
        BuildingsTemplate t = (BuildingsTemplate) first[0];
        Auction.Cap cap = ui.buildScreen.fundingCap();
        double cashWas = g.getCash(), depositWas = g.getBank().depositRate();
        boolean accepted = false;
        try {
            int q = (int) first[1];
            double originalGap = coveredGap(g, t, q);
            var b = g.quoteLongBondForCash(coverBy * originalGap, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
            var n = g.quoteTBill(coverBy * originalGap, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
            double available = Math.min(b.cashReceived(), n.cashReceived());
            double raise = Math.max(g.minimumIssueSize() + g.issueLot("Note"), 2 * g.issueLot("Term"));
            if (b.isEmpty() || n.isEmpty() || !(available >= raise)) return null;
            double goalGap = raise / coverBy;
            int lo = 0, hi = q;
            while (hi - lo > 1) {
                int mid = lo + (hi - lo) / 2;
                double gap = coveredGap(g, t, mid);
                if (Double.isNaN(gap)) return null;
                if (gap >= goalGap) hi = mid; else lo = mid;
            }
            q = hi;
            var run = BuildScreen.runOf(t, q);
            int ahead = g.buildRunAhead(run);
            if (ahead <= 0) return null;
            double invoice = g.buildRunInvoice(BuildScreen.firstOf(run, ahead));
            double opening = invoice - goalGap;
            if (!(opening >= cashWas)) return null;
            setOpeningCash.accept(opening);
            double actualGap = coveredGap(g, t, q);
            if (!(actualGap > 0)) return null;
            raise = coverBy * actualGap;
            b = g.quoteLongBondForCash(raise, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
            n = g.quoteTBill(raise, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
            if (b.auction() == null || n.auction() == null) return null;
            double fair = Math.min(b.auction().ask().fair(), n.auction().ask().fair());
            double fullSpread = 1 / ham.citybuildersim.HouseholdBalance.HOUSEHOLD_PAPER_APPETITE;
            // Solve household demand at FAIR, with half the excess spread as a buffer; never set a negative rate.
            g.getBank().setDepositRate(Math.min(depositWas, Math.max(0, (fair - fullSpread) / 2)));
            b = g.quoteLongBondForCash(raise, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
            n = g.quoteTBill(raise, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
            System.out.println("CBK3 BUILD4X caused " + t.getName() + " q=" + q + " invoice=" + invoice
                    + " gap=" + actualGap + " raise=" + raise + " available=" + available
                    + " cash=" + cashWas + "->" + g.getCash() + " deposit=" + depositWas + "->" + g.getBank().depositRate()
                    + "\n  bond " + fundingQuoteOperands(g, b) + "\n  bill " + fundingQuoteOperands(g, n));
            if (b.isEmpty() || n.isEmpty() || b.isShort() || n.isShort()
                    || b.cashReceived() < raise || n.cashReceived() < raise) return null;
            if (!(coveredGap(g, t, q) > 0) || g.buildRunAhead(run) <= 0) return null;
            accepted = true;
            return new Object[]{t, q, actualGap};
        } finally {
            if (!accepted) {
                setOpeningCash.accept(cashWas);
                g.getBank().setDepositRate(depositWas);
            }
        }
    }

    public record FundingCoverage(boolean okay, String detail) { }

    /** Read current inputs/quotes only; never re-cause cash, rates, bids or an order after the watched month. */
    public FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy) {
        return fundingCoverage(t, q, coverBy, false);
    }

    /** After the real watched month, cash may cover the invoice; a borrowing shortfall need not persist. */
    public FundingCoverage fundingCoverageAfterMonth(BuildingsTemplate t, int q, double coverBy) {
        return fundingCoverage(t, q, coverBy, true);
    }

    private FundingCoverage fundingCoverage(BuildingsTemplate t, int q, double coverBy, boolean allowPaidByCash) {
        Game g = ui.game;
        var run = BuildScreen.runOf(t, q);
        int ahead = g.buildRunAhead(run);
        if (ahead <= 0) return new FundingCoverage(false, "m=" + g.getMonth() + " " + t.getName()
                + " q=" + q + " ahead=" + ahead + " cash=" + g.getCash());
        var eligible = BuildScreen.firstOf(run, ahead);
        double invoice = g.buildRunInvoice(eligible), cash = g.getCash();
        double gap = g.buildFundingGap(eligible), needed = coverBy * gap;
        Auction.Cap cap = ui.buildScreen.fundingCap();
        String detail = "m=" + g.getMonth() + " " + t.getName() + " q=" + q + " ahead=" + ahead
                + " invoice=" + invoice + " cash=" + cash + " gap=" + gap + " needed=" + needed
                + " cap=" + cap + " deposit=" + g.getBank().depositRate() + " policy=" + g.getDebtManager().getPolicyRate();
        if (!(invoice > 0) || !Double.isFinite(invoice) || !Double.isFinite(cash) || !Double.isFinite(needed))
            return new FundingCoverage(false, detail + " invalid invoice/cash/need");
        if (gap == 0) {
            boolean noShortfall = fundingShortWords(t, q).isEmpty();
            return new FundingCoverage(allowPaidByCash && cash >= invoice && noShortfall,
                    detail + " branch=covered-by-actual-cash noShortfall=" + noShortfall);
        }
        if (!(gap > 0)) return new FundingCoverage(false, detail + " invalid gap");
        var b = g.quoteLongBondForCash(needed, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
        var n = g.quoteTBill(needed, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
        boolean okay = !b.isEmpty() && !n.isEmpty() && !b.isShort() && !n.isShort()
                && b.cashReceived() >= needed && n.cashReceived() >= needed;
        return new FundingCoverage(okay, detail + " branch=fourfold-native-offers"
                + "\n  bond " + fundingQuoteOperands(g, b) + "\n  bill " + fundingQuoteOperands(g, n));
    }

    /** A run's funding gap as fundingRunCovered() reads it: the gap on the part the model lets ahead, or NaN when it lets none. */
    private static double coveredGap(Game g, BuildingsTemplate t, int q) {
        java.util.LinkedHashMap<BuildingsTemplate, Long> run = BuildScreen.runOf(t, q);
        int ahead = g.buildRunAhead(run);
        return ahead <= 0 ? Double.NaN : g.buildFundingGap(BuildScreen.firstOf(run, ahead));
    }

    /** Whether both the funding page's offers, quoted at its cap as runOffers() quotes them, would raise this sum. */
    private static boolean covers(Game g, double sum, Auction.Cap cap, List<String> rejected, int[] counts, String where) {
        ham.citybuildersim.DebtQuote bond = g.quoteLongBondForCash(sum, Game.BUILD_BOND_YEARS, g.issueLot("Term"), cap);
        ham.citybuildersim.DebtQuote note = g.quoteTBill(sum, Game.BUILD_NOTE_MONTHS, g.issueLot("Note"), cap);
        boolean covered = !bond.isShort() && !note.isShort();
        if (!covered) {
            counts[2]++;
            if (rejected.size() < 12) rejected.add(where + " cash=" + g.getCash() + " raise=" + sum
                    + "\n  bond " + fundingQuoteOperands(g, bond)
                    + "\n  bill " + fundingQuoteOperands(g, note));
        }
        return covered;
    }

    private static String fundingQuoteOperands(Game g, ham.citybuildersim.DebtQuote q) {
        Auction.Result a = q.auction();
        return "requested=" + q.requested() + " face=" + q.faceValue() + " cash=" + q.cashReceived()
                + " empty=" + q.isEmpty() + " short=" + q.isShort()
                + (a == null ? " auction=null" : " askFace=" + a.ask().face() + " months=" + a.ask().months()
                    + " fair=" + a.ask().fair() + " fee=" + a.ask().fee() + " ceiling=" + a.ceiling()
                    + " stop=" + a.stop() + " sold=" + a.sold() + " proceeds=" + a.proceeds() + " fills=" + a.fills()
                    + " biddersNow=" + g.auctionBidders(a.ask().months(), a.ask().face()));
    }

    /** The title over the funding page's cap chips, as BuildScreen.shortAnswers() writes it. */
    public static final String FUNDING_CAP_TITLE = "THE HIGHEST YIELD YOU WILL TAKE";

    /** The funding page's shortfall lines for a run, as its answers draw them (BuildScreen.shortWords() over runOffers()): none when both offers cover it. */
    public List<String> fundingShortWords(BuildingsTemplate t, int quantity) {
        BuildScreen s = ui.buildScreen;
        return BuildScreen.shortWords(s.runOffers(BuildScreen.runOf(t, quantity), fundingFrom(t)));
    }

    /** Where a run of one building is placed from, as buildFunding() draws it. */
    private static BuildScreen.RunFrom fundingFrom(BuildingsTemplate t) {
        BuildAdvice.Category from = BuildAdvice.categoryOf(t);
        return new BuildScreen.RunFrom(from == null ? BuildAdvice.OVERVIEW : from.name(),
                from == null ? java.util.EnumSet.noneOf(BuildingType.class) : from.types(), true);
    }

    /** The build funding page for a run of one order (the run must have a gap: fundingRun() finds one). */
    public Page buildFunding(BuildingsTemplate t, int quantity) {
        BuildScreen s = ui.buildScreen;
        BuildScreen.RunFrom where = fundingFrom(t);
        return new Page("the build funding page (" + quantity + " x " + t.getName() + ")", "showBuildFunding", () -> s.pool, pool -> {
            s.fundChips.noteFocus();
            return timed(pool, () -> s.drawFunding(BuildScreen.runOf(t, quantity), where));
        }, () -> {
            s.forget();
            s.fundCap = null;
        });
    }

    /** The page for when the loan went through and an order was still not built: `built` of one building and `left` of another, the loan `paper` ("20-year bond"). */
    public Page buildFellShort(BuildingsTemplate built, int builtCount, BuildingsTemplate left, int leftCount, String paper) {
        BuildScreen s = ui.buildScreen;
        BuildAdvice.Category from = BuildAdvice.categoryOf(left);
        BuildScreen.RunFrom where = new BuildScreen.RunFrom(from == null ? BuildAdvice.OVERVIEW : from.name(),
                from == null ? java.util.EnumSet.noneOf(BuildingType.class) : from.types(), true);
        return new Page("the build fell-short page (" + (builtCount > 0 ? builtCount + " x " + built.getName() + " built, " : "none built, ")
                + leftCount + " x " + left.getName() + " left)", "showBuildFellShort", () -> s.pool, pool -> timed(pool, () -> s.drawFellShort(
                builtCount > 0 ? BuildScreen.runOf(built, builtCount) : new java.util.LinkedHashMap<>(),
                BuildScreen.runOf(left, leftCount), where, paper)), s::forget);
    }

    /* ----- the construction page ----- */

    /** The construction page, on the tab the screen is on; it opens on Sites with nothing picked and the find box empty. */
    public Page construction() {
        return construction("Sites");
    }

    /** ...opening on a tab ("Sites", "Timeline" or "Demolish"), with nothing picked and the find box empty. */
    public Page construction(String opensOn) {
        ConstructionScreen s = ui.constructionScreen;
        return new Page(opensOn.equals("Sites") ? "the construction page" : "the construction page, " + opensOn + " tab", ConstructionScreen.SCREEN,
                () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.tab = opensOn;
            s.focus = null;
            s.pick = null;
            s.pickShell = false;
            s.count = 1;
            s.filter = "";
        });
    }

    /** The construction page on a tab ("Sites", "Timeline" or "Demolish"), as its tab chip opens it (the next draw is the page). */
    public void constructionTab(String tab) {
        ui.constructionScreen.tab = tab;
        ui.constructionScreen.focus = null;
    }

    /** A building on the Demolish tab picked, as its row's click picks it, and how many of it to bring down. */
    public void constructionPick(String name, boolean shell, int count) {
        ConstructionScreen s = ui.constructionScreen;
        s.pick = name;
        s.pickShell = shell;
        s.count = count;
    }

    /** The screen's own find filter set, as a change that is not the player's typing (the box is then set by the next draw, never while it has the focus). */
    public void constructionFilter(String filter) {
        ui.constructionScreen.filter = filter;
    }

    /** The first building the city may demolish (buyOut false) or must buy out first (buyOut true) and has standing, by name; null when it has none. */
    public String constructionPickable(boolean buyOut) {
        Game g = ui.game;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (t == null || g.demolishable(t) <= 0) continue;
            if (buyOut ? g.isBuyOutable(t) && !g.isCitysToDemolish(t) : g.isCitysToDemolish(t)) return t.getName();
        }
        return null;
    }

    /** The construction page shown through its real show method, on its tab (the chrome, then the page kept). */
    public void showConstruction() {
        ensureWindow();
        ui.constructionScreen.show();
    }

    /** How many sites the city has on (the rows of the Sites tab and the bars of the timeline). */
    public int sitesOn() {
        return ui.game.getBuildingManager().siteKeysOnSite().size();
    }

    /* ----- the first text field on a page: the yield box on the Overview, the find box on Demolish ----- */

    /** Text typed into the page's first text field and the box given the focus (see boxFocus()): how it got the focus. */
    public String fieldFocus(String text) throws ReflectiveOperationException {
        return boxFocus(filter(), text);
    }

    /** The focus taken off the page's first text field. */
    public void fieldBlur() throws ReflectiveOperationException {
        javafx.scene.control.TextField box = filter();
        if (box != null) boxBlur(box);
    }

    /** The page's first text field: the node, its text, its caret and whether it has the focus; null when it has none. */
    public Object[] fieldState() {
        return boxState(filter());
    }

    /** Text typed into the page's first text field as keys would, its listener running (outside a draw); the text it holds after. */
    public String fieldType(String text) {
        javafx.scene.control.TextField box = filter();
        box.setText(text);
        return box.getText();
    }

    /** Kept.text on the page's first text field: the text it holds after. */
    public String fieldSet(String text) {
        return boxSet(filter(), text);
    }

    /* ----- the pointer over what a hover styles ----- */

    /** What hoverKept() says when the page has no node of the kind asked for. */
    public static final String ABSENT = "absent";

    /**
     * The first node of a kind on the page, or null: "rowGoes" (City History's row that moves the chart), "door"
     * (Pieces.door: words and a "›"), "limitCell" (a vitals cell that is a door),
     * "landRow" (an offer's row), "oreCard" (the land office's ore card), "doorCard"
     * (Services' card made a door), and since KP3 Build's "jobTile" (the wide Overview's tile for a city category) and "marketTile" (its row's tile for a market
     * category), since UX7 its "buildTile" (a building's tile), "buildRow" (its row in the catalogue), "buildCategory" (a category's button) and "buildFamily" (a family's header), and since KP4 the
     * Sectors list's "sectorCard" (a business's card), since KP5 the money screens' "bankCard", "rungName", "financeCard", "bookRow" and "sheetRow" (UX11: a table's row that opens),
     * and since KP6 "ringKeyRow", "bridgeRow", "rankRow", "mirrorGround" and "policyRow".
     */
    public Node hoverTarget(String kind) {
        List<Node> found = new ArrayList<>();
        each(column, n -> {
            if (!found.isEmpty() || n.getOnMouseEntered() == null || n.getOnMouseExited() == null) return;
            String style = n.getStyle() == null ? "" : n.getStyle();
            boolean it = switch (kind) {
                case "rowGoes" -> n instanceof Pane && style.contains("-fx-padding: 4 6 4 6; -fx-background-radius: 6");
                case "door" -> n instanceof Label l && l.getText() != null && l.getText().endsWith(" ›") && style.contains("-fx-cursor: hand");
                case "limitCell" -> n instanceof VBox && n.getOnMouseClicked() != null && style.contains("-fx-padding: 0 14 0 14");
                case "landRow" -> n instanceof Pane && style.contains("-fx-padding: 0 6 0 6; -fx-background-radius: 4");
                case "oreCard" -> n instanceof Pane && Kept.tipOf(n) != null && Kept.tipOf(n).getText().startsWith("Mines are built under Build");
                // LND1-B: the Buy land tab's quick-pick card ("Pick it for me": VBox with hover style and click handler).
                case "landOffer" -> n instanceof VBox && n.getOnMouseClicked() != null
                        && style.contains("-fx-padding: 8 10 8 10; -fx-background-radius: 8") && style.contains("-fx-cursor: hand");
                case "doorCard" -> n instanceof VBox && n.getOnMouseClicked() != null && style.contains("-fx-background-radius: 8")
                        && style.contains("-fx-cursor: hand");
                case "jobTile" -> n instanceof VBox && n.getOnMouseClicked() != null && style.contains("-fx-border-width: 3 1 1 1");
                case "marketTile" -> n instanceof HBox && n.getOnMouseClicked() != null && style.contains("-fx-padding: 8 8 8 8; -fx-background-color: " + Palette.PANEL);
                case "buildTile" -> n instanceof VBox && n.getProperties().containsKey(BuildPanel.TILE);
                case "buildRow" -> n instanceof HBox && n.getProperties().containsKey(BuildPanel.TILE);
                case "buildCategory" -> n.getProperties().containsKey(BuildPanel.CATEGORY);
                case "buildFamily" -> n.getProperties().containsKey(BuildPanel.FAMILY);
                case "sectorCard" -> n instanceof VBox && n.getOnMouseClicked() != null
                        && n.getId() != null && n.getId().startsWith("sectors.row.");
                // KP5: the Bank's door cards (BankScreen.doorCard), a rung's name on the rate ladder (a door with " ›", in a row of the ladder),
                // Finances' area cards and the hub's rows of the book, and since UX11 a row of a wide table that opens (the bond market's issues, the fund's holdings).
                case "bankCard" -> n instanceof VBox && n.getOnMouseClicked() != null
                        && style.contains("-fx-padding: 12; -fx-background-color: " + Palette.RAISED) && style.contains("-fx-cursor: hand");
                case "rungName" -> n instanceof Label l && l.getText() != null && l.getText().endsWith(" ›") && style.contains("-fx-cursor: hand")
                        && l.getParent() instanceof HBox named && named.getParent() instanceof HBox row && row.getMinHeight() == Pieces.RUNG_ROW;
                case "financeCard" -> n instanceof VBox && n.getOnMouseClicked() != null && n.getProperties().containsKey(FinancesScreen.DOOR);
                case "bookRow" -> n instanceof HBox && n.getOnMouseClicked() != null
                        && style.contains("-fx-padding: 2 4 2 4; -fx-background-radius: 4; -fx-cursor: hand");
                case "sheetRow" -> n instanceof HBox && n.getOnMouseClicked() != null && n.getProperties().containsKey(SheetTable.DOOR);
                // KP6: the key rows of the Government tab's split ring (Pieces.ringKey), its bridge's rows (Pieces.bridgeRow), the rows of its ranked bars
                // (Pieces.rankBars, which carry their line's key), the grounds of Trade's mirror rows (Pieces.MirrorRows), and the tall rows of Policy that
                // are clicked (a payer's, a course's, a zone's).
                case "ringKeyRow" -> n instanceof HBox && n.getOnMouseClicked() != null
                        && style.contains("-fx-padding: 1 4 1 4; -fx-background-radius: 4; -fx-cursor: hand");
                case "bridgeRow" -> n instanceof HBox && n.getOnMouseClicked() != null && style.startsWith("-fx-background-radius: 4; -fx-cursor: hand");
                case "rankRow" -> n instanceof HBox && n.getOnMouseClicked() != null && n.getProperties().containsKey(Pieces.RANK_KEY);
                case "mirrorGround" -> n instanceof Region && !(n instanceof Pane) && n.getCursor() == javafx.scene.Cursor.HAND
                        && n.getOnMouseClicked() != null && style.startsWith("-fx-background-radius: 4;");
                case "policyRow" -> n instanceof HBox && n.getOnMouseClicked() != null && !n.getProperties().containsKey(Pieces.RANK_KEY)
                        && (n.getProperties().containsKey("policy.payer") || style.contains("-fx-padding: 4 6 4 6; -fx-background-radius: 6;"))
                        && style.contains("-fx-cursor: hand");
                default -> throw new IllegalArgumentException(kind);
            };
            if (it) found.add(n);
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /**
     * The pointer put over the first node of a kind, the page drawn kept again (`redraw`), and the node looked at; then the
     * pointer taken off and the page drawn again. Null when each time the node was the same node, in the look its own
     * handler gives (read its style, run the handler, read it again: unchanged) and the two looks differ; else what
     * differed. ABSENT when the page has no such node.
     */
    public String hoverKept(String kind, Runnable redraw) throws Exception {
        Node n = hoverTarget(kind);
        if (n == null) return ABSENT;
        hover(n, true);
        redraw.run();
        passes();
        if (hoverTarget(kind) != n) return "the node under the pointer was handed away or made new by the redraw";
        String over = look(n).getStyle();
        n.getOnMouseEntered().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_ENTERED, 5, 5, javafx.scene.input.MouseButton.NONE, 0));
        if (!java.util.Objects.equals(over, look(n).getStyle())) return "under the pointer the draw left " + clip(over) + " where its own mouse-entered sets " + clip(look(n).getStyle());
        hover(n, false);
        redraw.run();
        passes();
        if (hoverTarget(kind) != n) return "the node the pointer left was handed away or made new by the redraw";
        String rest = look(n).getStyle();
        n.getOnMouseExited().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_EXITED, 5, 5, javafx.scene.input.MouseButton.NONE, 0));
        if (!java.util.Objects.equals(rest, look(n).getStyle())) return "off the pointer the draw left " + clip(rest) + " where its own mouse-exited sets " + clip(look(n).getStyle());
        if (java.util.Objects.equals(over, rest)) return "the hover changes nothing in the node's style, so there is no look to keep";
        return null;
    }

    /** The node whose style a hover sets: the node itself, or the square of a building's tile (UX7). */
    private static Node look(Node n) {
        return n instanceof VBox tile && tile.getProperties().containsKey(BuildPanel.TILE) ? tile.getChildren().get(0) : n;
    }

    /**
     * The pointer put over the crumb on a business's page ("Sectors ›", whose hover is its tooltip), the page drawn kept again
     * (`redraw`), and the crumb looked at; then the pointer taken off and the page drawn again. Null when each time the crumb was the
     * same node and its tooltip the same one, with the same words, still under the pointer in the first case and not in the second;
     * else what differed. ABSENT when the page has no crumb.
     */
    public String hoverCrumb(Runnable redraw) throws Exception {
        Node crumb = crumb();
        if (crumb == null) return ABSENT;
        Tooltip tip = Kept.tipOf(crumb);
        if (tip == null) return "the crumb has no tooltip to keep";
        String words = tip.getText();
        hover(crumb, true);
        redraw.run();
        passes();
        if (crumb() != crumb) return "the crumb under the pointer was handed away or made new by the redraw";
        if (!crumb.isHover()) return "the pointer over the crumb was lost by the redraw";
        if (Kept.tipOf(crumb) != tip) return "the crumb's tooltip was made new by the redraw";
        if (!java.util.Objects.equals(words, tip.getText())) return "the crumb's tooltip's words changed to " + clip(tip.getText());
        hover(crumb, false);
        redraw.run();
        passes();
        if (crumb() != crumb) return "the crumb the pointer left was handed away or made new by the redraw";
        if (crumb.isHover()) return "the pointer gone, the redraw put it back over the crumb";
        if (Kept.tipOf(crumb) != tip) return "the crumb's tooltip was made new by the redraw";
        return null;
    }

    /** The crumb on a business's page: the label that goes back to the list. */
    private Node crumb() {
        return find(column, Label.class, l -> "Sectors".equals(l.getText()) && l.getGraphic() != null && Kept.tipOf(l) != null);
    }

    private static String clip(String s) {
        return s == null ? "null" : s.length() > 120 ? s.substring(0, 120) + "..." : s;
    }

    /* =====================================================================
       THE BANK (KP5): the Overview and the six pages behind it, in both views, kept and built new, the hands on what
       reshapes them (a page and view picked, a line or a fold opened, the waterfall's year) and the real show method
       ===================================================================== */

    /** The Bank tab on its Overview: nothing opened, the waterfall on this month, the Summary view. */
    public Page bank() {
        return bank("the Bank Overview", null, null, false);
    }

    /**
     * The Bank tab as a Page, as the screen draws it from its pool (the Overview when `area` is null, else the page `page` names
     * behind it, in the Summary or the Statement view - which only Profit and Balance sheet have): it opens with nothing folded
     * open and the waterfall on this month.
     */
    public Page bank(String name, String area, String page, boolean statement) {
        BankScreen s = ui.bankScreen;
        return new Page(name, "showBankMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.openLines.clear();
            s.profitYear = false;
            bankOpen(area, page, statement);
        });
    }

    /**
     * The Bank tab on its other places as a Page, as the screen draws it from its pool (CBK1; UX22): the bond market when `page`
     * is null, else the central bank's page `page` names (one of centralPages()), with nothing opened on its statements.
     */
    public Page central(String name, String page) {
        BankScreen s = ui.bankScreen;
        return new Page(name, "showBankMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.central.openLines.clear();
            s.openLines.clear();
            if (page == null) bankBonds();
            else centralOpen(page);
        });
    }

    /** A chip of the central bank picked, as a click on it would: the page at its top (BankScreen.openCentral). */
    public void centralPick(String page) {
        ui.bankScreen.openCentral(page);
    }

    /** "Bank" in a bank's head picked, as a click on it would: the commercial bank's Overview at its top (BankScreen.openOverview; the choice of the two banks until UX22). */
    public void bankHomePick() {
        ui.bankScreen.openOverview();
    }

    /** The six pages behind the Overview, in the chip strip's order. */
    public static List<String> bankPages() {
        return List.of(BankScreen.BANK_PAGE_NAMES);
    }

    /** The keys of the six pages' "details" folds, in the pages' order. */
    public static List<String> bankFolds() {
        return List.of("profit:statement", "sheet:statement", "lending:tables", "lending:bonds", "funding:lines", "capital:lines");
    }

    /** The screen on its Overview (`area` null), or on a page behind it in a view, as a chip or the switch would put it (the next draw shows it). */
    public void bankOpen(String area, String page, boolean statement) {
        BankScreen s = ui.bankScreen;
        s.side = BankScreen.COMMERCIAL;
        s.bankArea = area == null ? null : BankScreen.BANK_PAGES;
        s.bankPage = page == null ? BankScreen.BANK_HOME : page;
        ui.sectorScreen.statementView = statement;
    }

    /** The Bank tab on its bond market, the switch's third place, as the switch would put it (the next draw shows it). */
    public void bankBonds() {
        ui.bankScreen.side = BankScreen.BONDS;
    }

    /** The Bank tab on one page of the central bank, as a chip would put it (the next draw shows it). */
    public void centralOpen(String page) {
        BankScreen s = ui.bankScreen;
        s.side = BankScreen.CENTRAL;
        s.central.page = page;
    }

    /** The central bank's pages, in the chip strip's order. */
    public static List<String> centralPages() {
        return List.of(CentralBankScreen.PAGES);
    }

    /** The central bank's The dials page (UX22): the policy rate, the target, how strictly, the holdings, the advances, the currency and its reform - central(name, CENTRAL_DIALS) draws it. */
    public static final String CENTRAL_DIALS = CentralBankScreen.DIALS;

    /** A fold ("details"), a statement line or a borrower's sectors opened or closed, by its key, as a click on it would. */
    public void bankLine(String key, boolean open) {
        fold(ui.bankScreen.openLines, key, open);
    }

    /** The Profit page's waterfall on the last twelve months or on this month, as its chip would put it. */
    public void bankYear(boolean year) {
        ui.bankScreen.profitYear = year;
    }

    /** The Bank tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showBank() {
        ensureWindow();
        ui.bankScreen.showBankMenu();
    }

    /** The Bank tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetBank() {
        ui.bankScreen.forget();
    }

    /* =====================================================================
       FINANCES (KP5): the hub and the six areas' pages, kept and built new, the hands on what reshapes them (an area and a
       page picked, a line's page and Close it now opened for a piece and closed, a fold, what is typed in the boxes) and the
       real show method
       ===================================================================== */

    /** The Finances tab on its hub: nothing opened, nothing folded open. */
    public Page finances() {
        return finances("the Finances hub", null, null);
    }

    /**
     * The Finances tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page`
     * names, or its first page when `page` is null): it opens with nothing folded open, no line's page and no Close it now open, the
     * boxes empty.
     */
    public Page finances(String name, String area, String page) {
        FinancesScreen s = ui.financesScreen;
        return new Page(name, "showFinanceMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.open.clear();
            s.lineOpen = null;
            s.closing = null;
            s.closeFromLine = false;
            s.closeFace = FinancesScreen.FaceDraft.NONE;
            s.closeMaxText = "";
            s.closeFaceField = null;
            s.closeMaxField = null;
            s.bondAsked = "";
            financesOpen(area, page);
        });
    }

    /** The six areas, in the hub's order. */
    public static List<String> financeAreas() {
        return List.of(FinancesScreen.AREAS);
    }

    /** An area's pages, in its chip strip's order (the book's one page, Money's one, the fund's four). */
    public static List<String> financePages(String area) {
        return List.of(FinancesScreen.pagesOf(area));
    }

    /** What opens on the bond market's pages: every bond a row of the issues' table ("By due date"), and a bond's bids and asks as tables. */
    public static List<String> financeFolds() {
        return List.of(FinancesScreen.EVERY_BOND, "bond:levels");
    }

    /**
     * The screen on its hub (`area` null), or on an area and a page as a chip or a door would put it (the next draw shows it): the
     * fund on no security, no line's page and no Close it now open.
     */
    public void financesOpen(String area, String page) {
        FinancesScreen s = ui.financesScreen;
        s.financeArea = area;
        s.financePage = page == null ? FinancesScreen.FINANCE_HOME : page;
        s.bookYear = 0;
        s.bookOn = false;
        s.fundScreen.security = null;
    }

    /** The book opened on a calendar year's lines, or with `on` every line from it on, as a column of the ladder would (the next draw shows it). */
    public void financesYear(int year, boolean on) {
        FinancesScreen s = ui.financesScreen;
        financesLine(null);
        s.bookYear = year;
        s.bookOn = on;
    }

    /** Words asked in the bonds' box, as typed (the next draw shows them). */
    public void financesBondAsked(String words) { ui.financesScreen.bondAsked = words; }

    /** The pieces of paper on the city's books, as the book lists them (the desk sorts them by when they fall due). */
    public List<ham.citybuildersim.Debt> financesPieces() {
        return new ArrayList<>(ui.game.getDebtManager().getDebt());
    }

    /** A piece's own page opened under The book, as its desk row would (the next draw shows it); null puts the book back. */
    public void financesLine(ham.citybuildersim.Debt piece) {
        FinancesScreen s = ui.financesScreen;
        s.financeArea = "The book";
        s.fundScreen.security = null;
        if (piece == null) {
            s.lineOpen = null;
            s.financePage = FinancesScreen.BOOK_PAGES[0];
        } else {
            s.lineOpen = piece;
            s.closeFromLine = false;
            s.financePage = FinancesScreen.LINE_PAGE;
        }
    }

    /**
     * Close it now opened on a piece, as its Close it now button would (the next draw shows it): its two boxes empty, and the back
     * door to the line's page when that was open on the same piece.
     */
    public void financesClose(ham.citybuildersim.Debt piece) {
        FinancesScreen s = ui.financesScreen;
        s.closeFromLine = s.lineOpenNow() && s.lineOpen == piece;
        s.closing = piece;
        s.closeFace = FinancesScreen.FaceDraft.NONE;
        s.closeMaxText = "";
        s.financeArea = "The book";
        s.fundScreen.security = null;
        s.financePage = FinancesScreen.CLOSE_PAGE;
    }

    /** What is typed in Close it now's two boxes (1 the face to buy back, 2 the most to pay), as the page keeps it: the next draw puts it in the box. */
    public void financesTyped(int which, String text) {
        if (which == 1) ui.financesScreen.closeFace = new FinancesScreen.FaceDraft(text, ui.game.moneyEpoch());
        else ui.financesScreen.closeMaxText = text;
    }

    /** Close it now's two boxes as the last draw made them (null before one has drawn them). */
    public javafx.scene.control.TextField[] financesCloseBoxes() {
        return new javafx.scene.control.TextField[] {ui.financesScreen.closeFaceField, ui.financesScreen.closeMaxField};
    }

    /**
     * The hub's standing order "the highest yield it will take" opened, or every standing order closed, as a press on its chip would (UX22: the
     * rollover's yield box is on that order's card, and the card shows only while it is open); the next draw shows it.
     */
    public void financesRolloverCap(boolean open) {
        ui.financesScreen.standing = open ? FinancesScreen.STANDING_CAP : null;
    }

    /** A "details" fold on a Finances page opened or closed, by its key, as a click on it would. */
    public void financesFold(String key, boolean open) {
        fold(ui.financesScreen.open, key, open);
    }

    /** The Finances tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showFinances() {
        ensureWindow();
        ui.financesScreen.showFinanceMenu();
    }

    /** The Finances tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetFinances() {
        ui.financesScreen.forget();
    }

    /* ----- Borrow, the bond market's book, the city's fund (KP5, slice C) ----- */

    /** The kinds of paper Borrow offers, by key, in its tiles' order. */
    public static List<String> borrowKinds() {
        List<String> out = new ArrayList<>();
        for (FinancesScreen.Instrument kit : FinancesScreen.INSTRUMENTS) out.add(kit.key());
        return out;
    }

    /** The terms a kind is sold at (a bill's in months, a bond's in years). */
    public static List<Integer> borrowTerms(String kind) {
        List<Integer> out = new ArrayList<>();
        for (int t : FinancesScreen.instrument(kind).terms()) out.add(t);
        return out;
    }

    /** The eight moneys the paper abroad may be asked in, by code. */
    public static List<String> borrowMoneys() {
        return new ArrayList<>(ham.citybuildersim.WorldMoneys.EIGHT);
    }

    /**
     * Borrow's choices as its tiles, columns, chips and switches would set them (the next draw shows them): the kind of paper, its term,
     * the money it is asked in (abroad), the ask (0: none), whether a bond is asked callable and whether the dollars are held; the
     * typed box empty and its refusal gone.
     */
    public void financesBorrow(String kind, int term, String money, double ask, boolean callable, boolean hold) {
        FinancesScreen s = ui.financesScreen;
        s.borrowType = kind;
        s.borrowTerm = term;
        s.borrowMoney = money;
        s.borrowAsk = ui.game.draft(ask);
        s.borrowCallable = callable;
        s.borrowHold = hold;
        s.askTyped = null;
        s.askRefused = null;
        // The rarer settings open (UX15), so the highest yield, the finer steps, the bids and the ladder are on the page that is checked.
        s.borrowMore = true;
    }

    /** Borrow's rarer settings (More) open or folded, as a press on their row would. */
    public void financesMore(boolean open) {
        ui.financesScreen.borrowMore = open;
    }

    /** What is typed in Borrow's ask box and not yet set, over the ask as it stands (null: nothing typed), and what the box said of an entry it could not read. */
    public void financesAskTyped(String typed, String refused) {
        FinancesScreen s = ui.financesScreen;
        s.askTyped = typed;
        s.askTypedOver = s.borrowAsk.amount();
        s.askRefused = refused;
    }

    /** Borrow's ask box as the last draw made it (null before one has). */
    public javafx.scene.control.TextField financesAskBox() {
        return ui.financesScreen.askField;
    }

    /** The highest yield the sale will take, as its chips would set it. */
    public void financesCap(boolean fill, double value) {
        ui.financesScreen.borrowCap = fill ? Auction.Cap.FILL : Auction.Cap.at(value);
    }

    /** The numbers of the businesses' bonds outstanding, the largest first (the bond market's book names one). */
    public List<Integer> bondIds() {
        List<ham.citybuildersim.CorporateBond> bonds = new ArrayList<>(ui.game.getBondMarket().getBonds());
        bonds.sort((a, b) -> Double.compare(b.face(), a.face()));
        List<Integer> out = new ArrayList<>();
        for (ham.citybuildersim.CorporateBond b : bonds) out.add(b.id());
        return out;
    }

    /** A bond's book opened on the Bank's bond market, as a click on its issuer's row would (the next draw shows it). */
    public void financesBondBook(int id) {
        FinancesScreen s = ui.financesScreen;
        s.bookBondId = id;
        ui.bankScreen.side = BankScreen.BONDS;
        s.fundScreen.security = null;
    }

    /** The securities the fund's Search lists with nothing typed, by lot key (the shares by value, then the bonds): the pages it may open. */
    public List<String> fundSecurities() {
        List<String> out = new ArrayList<>();
        for (FundScreen.Found f : FundScreen.found(ui.game, "", "All")) if (!out.contains(f.key())) out.add(f.key());
        for (FundScreen.Holding h : FundScreen.holdings(ui.game)) if (!out.contains(h.key())) out.add(h.key());
        return out;
    }

    /* ----- the fund's words, read without a window (LF1c): a harness reads them on a played city ----- */

    /** What the fund's Activity page says on each line of its record, newest first, the rule's folded lines opened. */
    public static List<String> fundActivityWords(Game g) {
        List<String> out = new ArrayList<>();
        for (FundScreen.Act a : FundScreen.acts(g, "All", null, 0)) {
            out.add(a.what());
            for (FundScreen.Act in : a.inside()) out.add(in.what());
        }
        return out;
    }

    /** One line of the fund's record as its page draws it: the month, what it says, its money and realized figures, and the lines it opens to. */
    public record FundLine(int month, String what, String money, String realized, List<FundLine> inside) { }

    /** The lines of the fund's record, newest first, as Activity draws them (`key` null) or as the security under a lot key does (FAR1). */
    public static List<FundLine> fundLines(Game g, String key) {
        return FundScreen.acts(g, "All", key, 0).stream().map(KeptBench::fundLine).toList();
    }

    private static FundLine fundLine(FundScreen.Act a) {
        return new FundLine(a.month(), a.what(), a.money(), a.realized() == null ? "" : a.realized().text(), a.inside().stream().map(KeptBench::fundLine).toList());
    }

    /** An amount as the fund's pages write it. */
    public static String fundMoney(Game g, double thousands) { return FundScreen.d(g, thousands); }

    /** The first label on the page that says this, or null. */
    public javafx.scene.control.Label labelOf(String words) { return find(column, javafx.scene.control.Label.class, l -> words.equals(l.getText())); }

    /** The label and the figure on each line of a security's YOUR POSITION, by its lot key. */
    public static List<String[]> fundPositionLines(Game g, String key) {
        List<String[]> out = new ArrayList<>();
        for (FundScreen.PositionLine l : FundScreen.position(g, key)) out.add(new String[] { l.label(), l.value() });
        return out;
    }

    /** What the INCOME LAST MONTH card says under its figure on this city's fund. */
    public static String fundHeroIncomeNote(Game g) { return FundScreen.hero(g, null).incomeNote(); }

    /** ...and the note itself, by the transfer last month and the income: how much it covered, or with no transfer to cover what the income is made of. */
    public static String fundIncomeNote(double transferLastMonth, double incomeLastMonth) { return FundScreen.incomeNote(transferLastMonth, incomeLastMonth); }

    /** The label of a lot's income on its page, by the lot's kind (FundView.SHARE, RESCUE, BOND, PREFERRED, WARRANTS). */
    public static String fundIncomeLabel(String kind) { return FundScreen.incomeLabel(kind); }

    /** The record's line for a security written off with what it was: a bond's face, or a company's shares. */
    public static String fundWrittenOffWords(String name, boolean bond) { return FundScreen.writtenOffWords(name, bond); }

    /** The Trade screen's words for a valuation change (the month's) and for what has been written off since founding: the chip, the sentence behind it, and the statement's note (LF1c). */
    public static String[] tradeValuationWords(double change, String shown) { return new String[] { TradeScreen.valuationChip(change, shown), TradeScreen.valuationInfo(change, shown), TradeScreen.valuationNote(change) }; }
    public static String[] tradeForgivenWords(double forgiven, String shown) { return new String[] { TradeScreen.forgivenChip(forgiven, shown), TradeScreen.forgivenInfo(forgiven) }; }

    /** The lots the fund holds, by key. */
    public List<String> fundHoldings() {
        List<String> out = new ArrayList<>();
        for (FundScreen.Holding h : FundScreen.holdings(ui.game)) out.add(h.key());
        return out;
    }

    /** The fund on one of its four pages (the next draw shows it): no security open. */
    public void fundPage(String page) {
        FinancesScreen s = ui.financesScreen;
        s.financeArea = FundScreen.AREA;
        s.financePage = page;
        s.fundScreen.security = null;
    }

    /** A security's page opened by its lot key, as a row would (the next draw shows it), from the page named; the ticket for it fresh. */
    public void fundOpen(String key, String from) {
        FinancesScreen s = ui.financesScreen;
        FundScreen f = s.fundScreen;
        s.financeArea = FundScreen.AREA;
        s.financePage = from;
        f.cameFrom = from;
        f.security = key;
        f.resetTicket(key);
    }

    /** The ticket on the security open set as its chips, steps and press would: buy or sell, by amount or by quantity, the figure, the price's kind and steps, and whether it is at its review. */
    public void fundTicket(boolean buy, boolean byAmount, double amount, String priceKind, int steps, boolean review) {
        FundScreen f = ui.financesScreen.fundScreen;
        f.buy = buy;
        f.byAmount = byAmount;
        f.amount = ui.game.draft(amount);
        f.priceKind = priceKind;
        f.steps = steps;
        f.review = review;
    }

    /** The ticket's price kinds, in the chips' words: fair, bid, ask, last and the player's own. */
    public static List<String> fundPriceKinds() {
        return List.of(FundScreen.FAIR, FundScreen.BID, FundScreen.ASK, FundScreen.LAST, FundScreen.OWN);
    }

    /** Search's words and chip, as the box and the chips would set them (the next draw shows them). */
    public void fundSearch(String query, String filter) {
        FundScreen f = ui.financesScreen.fundScreen;
        f.query = query;
        f.filter = filter;
    }

    /** Search's chips. */
    public static List<String> fundFilters() {
        return List.of(FundScreen.FILTERS);
    }

    /** Activity's chip and how many months it shows. */
    public void fundActivity(String group, int months) {
        FundScreen f = ui.financesScreen.fundScreen;
        f.group = group;
        f.activityMonths = months;
    }

    /** Activity's chips. */
    public static List<String> fundGroups() {
        return List.of(FundScreen.GROUPS);
    }

    /** The fund's search box as the last draw made it (null before one has). */
    public javafx.scene.control.TextField fundSearchBox() {
        return ui.financesScreen.fundScreen.box;
    }

    /** A fold or an opened row of the fund, by its key ("fund:closed", "fund:life", "fund:issuer:...", "fund:small:...", "fund:act:..."), as a click on it would. */
    public void fundFold(String key, boolean open) {
        fold(ui.financesScreen.fundScreen.open, key, open);
    }

    /** The keys of the fund's folds and opened rows that exist before anything is held: the closed lots' and the Rules & cash page's. */
    public static List<String> fundFolds() {
        return List.of("fund:closed", "fund:life");
    }

    /** What the fund's PAY IN, DRAW OUT asks for, as its steps would set it. */
    public void fundAsk(double ask) {
        ui.financesScreen.fundAsk = ui.game.draft(ask);
    }

    /** The amount after a press on PAY IN, DRAW OUT's actual steps. */
    public double fundAsk() {
        return ui.financesScreen.fundAsk.amount();
    }

    /** The positive cash-step labels of PAY IN, DRAW OUT on the fund page, as the player sees them. */
    public List<String> fundStepLabels() {
        List<String> labels = new ArrayList<>();
        each(column, n -> {
            // LP4: THE BANK'S LOANS' ticket steps an amount of its own on the same page, and is not PAY IN, DRAW OUT's.
            if (n instanceof Label l && l.getText().startsWith("+") && !l.getText().contains("point") && l.getOnMouseClicked() != null && !inCard(l, FundScreen.LOANS_TITLE))
                labels.add(l.getText());
        });
        return labels;
    }

    /** Whether a node stands in the card captioned with these words: a card's first row is its caption, its title the caption's first label (FinancesScreen.caption). */
    private static boolean inCard(Node n, String title) {
        for (Node p = n.getParent(); p != null; p = p.getParent())
            if (p instanceof VBox card && !card.getChildren().isEmpty() && card.getChildren().get(0) instanceof HBox head && !head.getChildren().isEmpty()
                    && head.getChildren().get(0) instanceof Label l && title.equals(l.getText())) return true;
        return false;
    }

    /** The order ticket's or PAY IN, DRAW OUT's least money step, in the model's thousands. */
    public static double fundMoneyStep() { return FundScreen.MONEY_STEP; }

    /**
     * Whether the fund's tab was on show before the next draw, as the show method tells it (FinancesScreen sets it): only then does the
     * worth count on and a holding's payment pop when the month has moved, and (UserInterface.countsUp()) at a speed a figure can follow.
     */
    public void fundOnShow(boolean here) {
        ui.financesScreen.fundScreen.here = here;
    }

    /** What the fund has opened so far (folds, grouped lines, bond issuers), for the harness to open every one of them. */
    public List<String> fundOpenRows() {
        return new ArrayList<>(ui.financesScreen.fundScreen.open);
    }

    /* ----- the foreign default menu and the debt result menu (KP5, slice C) ----- */

    /** The foreign default menu: the page that asks twice before the city walks away from what it owes abroad. */
    public Page foreignDefault() {
        FinancesScreen s = ui.financesScreen;
        return new Page("the foreign default menu", "showForeignDefaultMenu", () -> s.pool, pool -> timed(pool, s::drawForeignDefault), s::forget);
    }

    /** What the last booking the bench made quoted and said: the receipt's two inputs. */
    private ham.citybuildersim.DebtQuote bookedQuote;
    private String bookedSummary, bookedMoney;
    private boolean bookedForeign;

    /**
     * Paper sold as the Borrow page's own button sells it, through the same calls (the quote struck on the city as it stands, then the
     * booking the quote's card hands it to): the receipt's inputs are kept for the debt result menu to draw. Returns what the booking
     * said. `foreign` sells in `money` abroad, else at home at the default highest yield.
     */
    public String financesBook(String kind, int term, double ask, boolean foreign, String money) {
        Game g = ui.game;
        Borrowing.Ask asked = new Borrowing.Ask(kind, foreign ? money : null, term, ask, Auction.Cap.DEFAULT, false, false);
        bookedQuote = Borrowing.quote(g, asked);
        bookedSummary = Borrowing.issue(g, asked, bookedQuote).words();
        bookedForeign = foreign;
        bookedMoney = money;
        return bookedSummary;
    }

    /** The receipt for nothing issued: no quote, the booking's words only (null: the page's own "Nothing issued."). */
    public void financesBookedNothing(String summary) {
        bookedQuote = null;
        bookedSummary = summary;
        bookedForeign = false;
        bookedMoney = null;
    }

    /** The debt result menu, drawn on what financesBook() last quoted and said. */
    public Page debtResult() {
        FinancesScreen s = ui.financesScreen;
        return new Page("the debt result menu", "showDebtResultMenu", () -> s.pool,
                pool -> timed(pool, () -> s.drawDebtResult(bookedQuote, bookedForeign, bookedMoney, bookedSummary, null)), s::forget);
    }

    /* =====================================================================
       THE MONEY SCREENS' HANDS (KP5, slice D): what KeptCheck's sections 55 to 68 reach that the slices' hands did not - the
       scroller a chip lands at the top of, paper sold of every kind, the boxes given the focus and the chips pressed under
       it, the pictures and how often they draw, the animations a month starts on the page, and the nodes a pointer rests on
       ===================================================================== */

    /** The page's scroller (a Bank, Finances or fund page is a frame over a scroller), or null. */
    public ScrollPane pageScroller() {
        for (Node n : column.getChildren()) if (n instanceof ScrollPane sp) return sp;
        return null;
    }

    /** A chip of the Bank tab picked, as a click on it would: "Overview" or one of the six pages, at its top (BankScreen.pick). */
    public void bankPick(String chip) {
        ui.bankScreen.pick(chip);
    }

    /** The Bank's Summary | Statement switch picked, as a click on it would (BankScreen.pickView). */
    public void bankPickView(boolean statement) {
        ui.bankScreen.pickView(statement);
    }

    /** A chip of the Finances tab picked, as a click on it would: the area's page at its top (FinancesScreen.open, no anchor). */
    public void financesPick(String area, String page) {
        ui.financesScreen.open(area, page, null);
    }

    /**
     * Paper sold at home as the Borrow page's own button sells it (Borrowing.issue() of the quote it struck, at the default highest yield):
     * what the booking said. A callable bond is `callable` on a Term. Nothing is kept for the debt result menu (financesBook does that).
     */
    public String financesSell(String kind, int term, double ask, boolean callable) {
        Borrowing.Ask asked = new Borrowing.Ask(kind, null, term, ask, Auction.Cap.DEFAULT, callable, false);
        return Borrowing.issue(ui.game, asked, Borrowing.quote(ui.game, asked)).words();
    }

    /* ----- the boxes, given the focus and pressed under ----- */

    /** Every text field on the page, in the page's order. */
    public List<javafx.scene.control.TextField> textFields() {
        List<javafx.scene.control.TextField> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof javafx.scene.control.TextField f) out.add(f);
        });
        return out;
    }

    /** The yield box of a cap's chips ("type a yield, 4.5": the rollover's on the hub, Borrow's at home) on the page now, or null. */
    public javafx.scene.control.TextField yieldBox() {
        return find(column, javafx.scene.control.TextField.class, t -> t.getPromptText() != null && t.getPromptText().startsWith("type a yield"));
    }

    /**
     * Words typed into a box and the box given the focus (see historyFilterFocus()): how it got it - "requestFocus" when the scene
     * took it, "setFocused by reflection" when this scene has no window to give it, or why it could not be given.
     */
    public static String boxFocus(javafx.scene.control.TextField box, String text) throws ReflectiveOperationException {
        if (box == null) return "the page has no such box";
        box.setText(text);
        box.requestFocus();
        String how = "requestFocus";
        if (!box.isFocused()) {
            Method m = Node.class.getDeclaredMethod("setFocused", boolean.class);
            m.setAccessible(true);
            m.invoke(box, true);
            how = box.isFocused() ? "setFocused by reflection" : "the box would not take the focus";
        }
        // The caret at the end of what was typed, as typing leaves it (taking the focus may have moved it).
        box.positionCaret(text.length());
        return how;
    }

    /** The focus taken off a box, as another click would. */
    public static void boxBlur(javafx.scene.control.TextField box) throws ReflectiveOperationException {
        Method m = Node.class.getDeclaredMethod("setFocused", boolean.class);
        m.setAccessible(true);
        m.invoke(box, false);
    }

    /** A box: the node, its text, its caret and whether it has the focus. */
    public static Object[] boxState(javafx.scene.control.TextField box) {
        return box == null ? null : new Object[]{box, box.getText(), box.getCaretPosition(), box.isFocused()};
    }

    /** Text typed into a box as keys would, its listener running (outside a draw); the text it holds after. */
    public static String boxType(javafx.scene.control.TextField box, String text) {
        box.setText(text);
        return box.getText();
    }

    /** Kept.text on a box: the text it holds after. */
    public static String boxSet(javafx.scene.control.TextField box, String text) {
        Kept.text(box, text);
        return box.getText();
    }

    /**
     * A chip pressed on the page, as the pointer would press it: the first button or label with exactly these words that can be
     * pressed (a chip strip's Button is fired, a step chip's Label is clicked). False when the page has none.
     */
    public boolean pressChip(String words) {
        Labeled chip = find(column, Labeled.class, l -> words.equals(l.getText()) && (l instanceof ButtonBase || l.getOnMouseClicked() != null || tableRow(l) != null));
        if (chip == null) return false;
        if (chip instanceof ButtonBase b) b.fire();
        else fireMouse(chip.getOnMouseClicked() != null ? chip : tableRow(chip), javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
        return true;
    }

    /** The words of the first chip or step on the page that pass a test (its label), or null. */
    public String chipWith(java.util.function.Predicate<String> test) {
        Labeled chip = find(column, Labeled.class, l -> l.getText() != null && test.test(l.getText())
                && (l instanceof ButtonBase || l.getOnMouseClicked() != null || tableRow(l) != null));
        return chip == null ? null : chip.getText();
    }

    /** The row of a table that opens something and holds this, whose press is the row's (UX11); null for none. */
    private static javafx.scene.Node tableRow(javafx.scene.Node n) {
        for (javafx.scene.Node at = n; at != null; at = at.getParent()) if (at.getProperties().containsKey(SheetTable.DOOR)) return at;
        return null;
    }

    /**
     * Every foldable row of the fund's page clicked open, as the pointer would (a holding's bond issuer "▸ ...", the "and N more
     * under ..." row, an activity line that groups): how many were opened. A click redraws the tab through its real show method.
     */
    public int fundUnfold() {
        int opened = 0;
        for (int i = 0; i < 40; i++) {
            Labeled row = find(column, Labeled.class, l -> l.getText() != null && (l.getText().startsWith("▸ ")
                    || (l.getText().startsWith("and ") && l.getText().contains(" more under "))));
            if (row == null) break;
            fireMouse(row, javafx.scene.input.MouseEvent.MOUSE_CLICKED, 5, 5, javafx.scene.input.MouseButton.PRIMARY, 1);
            opened++;
        }
        return opened;
    }

    /** Every fold and row the fund has opened closed again (its page drawn on the next draw). */
    public void fundFoldsClosed() {
        ui.financesScreen.fundScreen.open.clear();
    }

    /* ----- the pictures, and how often they draw ----- */

    /** The kinds of picture KeptCheck's section 64 watches. */
    public static List<String> pictureKinds() {
        return List.of("CurveChart", "DeskCurve", "DeskBars", "PathChart", "BuybackLadder", "AuctionChart", "Columns", "RankBar", "TimeChart");
    }

    private static boolean isPicture(String kind, Node n) {
        return switch (kind) {
            case "CurveChart" -> n instanceof FinancesScreen.CurveChart;
            case "DeskCurve" -> n instanceof FinancesScreen.DeskCurve;
            case "DeskBars" -> n instanceof FinancesScreen.DeskBars;
            case "PathChart" -> n instanceof FinancesScreen.PathChart;
            case "BuybackLadder" -> n instanceof FinancesScreen.BuybackLadder;
            case "AuctionChart" -> n instanceof FinancesScreen.AuctionChart;
            case "Columns" -> n instanceof Pieces.Columns;
            case "RankBar" -> n instanceof Pieces.RankBar;
            case "TimeChart" -> n instanceof TimeChart;
            default -> throw new IllegalArgumentException(kind);
        };
    }

    /** Every picture of a kind on the page now, in the page's order. */
    public List<Pane> pictures(String kind) {
        List<Pane> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof Pane p && isPicture(kind, n)) out.add(p);
        });
        return out;
    }

    // A picture owns its counter; observing one must not keep it and its retired page alive.
    private final java.util.Map<Pane, int[]> repaintCounts = new java.util.WeakHashMap<>();

    /**
     * How many times a picture has drawn itself since the bench first asked about it (0 at that first asking): a chart counts its
     * frames (TimeChart.paints); a picture that clears its children and builds them again when it draws (a Drawn, the ladder, the
     * columns) counts those clearings, which the bench listens to from the first asking on; a bar that keeps its parts
     * (RankBar) counts nothing, and layoutRequested() is its draw.
     */
    public int repaints(Pane picture) {
        if (picture instanceof TimeChart t) return t.paints;
        int[] c = repaintCounts.get(picture);
        if (c == null) {
            int[] counter = new int[1];
            picture.getChildren().addListener((javafx.collections.ListChangeListener<Node>) change -> {
                while (change.next()) {
                    if (change.wasRemoved()) {
                        counter[0]++;
                        break;
                    }
                }
            });
            repaintCounts.put(picture, counter);
            return 0;
        }
        return c[0];
    }

    /** What a bar was last told (RankBar): its figures, for comparing one month with the next; the picture's signature for any other. */
    public static String figuresOf(Pane picture) {
        if (picture instanceof Pieces.RankBar r) return r.amount + "," + r.pos + "," + r.neg;
        return pictureSignature(picture);
    }

    /** Why a picture is waiting for a layout: itself, or which of its parts, and the figures it was last told. */
    public static String layoutReason(Pane picture) {
        StringBuilder b = new StringBuilder(picture.isNeedsLayout() ? "itself" : "not itself");
        for (Node k : picture.getChildrenUnmodifiable()) if (k instanceof javafx.scene.Parent p && p.isNeedsLayout()) b.append(", ").append(k.getClass().getSimpleName());
        return b + "; told " + figuresOf(picture) + "; managed " + picture.isManaged() + ", visible " + picture.isVisible() + ", parent " + (picture.getParent() == null ? null : picture.getParent().getClass().getSimpleName());
    }

    /** Whether a picture has asked to be laid out again (a bar told a figure that moved: RankBar.set). */
    public static boolean layoutRequested(Pane picture) {
        return picture.isNeedsLayout();
    }

    /**
     * What a picture and everything in it show now, a line a node: two pictures with the same lines draw the same. A chart that paints on
     * a canvas (TimeChart) is also its pixels, which no node of it records.
     */
    public static String pictureSignature(Node picture) {
        List<String> out = new ArrayList<>();
        preciseNow = true;
        try {
            sign(picture, "", out);
        } finally {
            preciseNow = false;
        }
        if (picture instanceof TimeChart) out.add("pixels " + java.util.Arrays.hashCode(pixelsOf(picture)));
        return String.join("\n", out);
    }

    /* ----- the animations a month starts ----- */

    /** Every animation a kept draw has played (Kept.play) on a node of the page: the last on each node. */
    public List<javafx.animation.Animation> pageAnimations() {
        List<javafx.animation.Animation> out = new ArrayList<>();
        each(column, n -> {
            javafx.animation.Animation a = Kept.animationOf(n);
            if (a != null) out.add(a);
        });
        return out;
    }

    /** Whether any animation of the page is running. */
    public boolean animating() {
        for (javafx.animation.Animation a : pageAnimations()) if (a.getStatus() != javafx.animation.Animation.Status.STOPPED) return true;
        return false;
    }

    /** How many nodes of the page that were popped are not at rest (a scale other than 1). */
    public int notAtRest() {
        int[] n = {0};
        each(column, node -> {
            if (Kept.animationOf(node) != null && (node.getScaleX() != 1 || node.getScaleY() != 1)) n[0]++;
        });
        return n[0];
    }

    /** The PROFIT figure on the page (the Overview's scorecard, or a page's status strip): the node under the word, or null. */
    public Node bankProfitFigure() {
        VBox cell = find(column, VBox.class, v -> v.getChildren().size() > 1 && saysProfit(v.getChildren().get(0)));
        return cell == null ? null : cell.getChildren().get(1);
    }

    private static boolean saysProfit(Node first) {
        if (first instanceof Label l) return l.getText() != null && l.getText().startsWith("PROFIT");
        return first instanceof HBox row && !row.getChildren().isEmpty() && row.getChildren().get(0) instanceof Label l
                && l.getText() != null && l.getText().startsWith("PROFIT");
    }

    /** The Overview's capital gauge: the bar in the card that opens "CAPITAL", or null. */
    public Pieces.SegmentBar bankGauge() {
        VBox card = find(column, VBox.class, v -> !v.getChildren().isEmpty() && v.getChildren().get(0) instanceof Label l
                && l.getText() != null && l.getText().startsWith("CAPITAL"));
        return card == null ? null : find(card, Pieces.SegmentBar.class, b -> true);
    }

    /**
     * Whether the capital gauge would grow on the month that has just landed, by the screen's own reading: the measure that binds is
     * the risk-weighted one, it is finite, and the ratio of the month before (the history's last two) differs from this month's.
     */
    public boolean bankGaugeMoved() {
        ham.citybuildersim.Bank bank = ui.game.getBank();
        if (bank.leverageBinds()) return false;
        double[] g = gaugeNumbers();
        double now = g[0], before = g[1], scale = g[2];
        if (!Double.isFinite(now) || !(now > 0)) return false;
        return Double.isFinite(before) && Math.abs(Math.min(before, scale) - Math.min(now, scale)) > 0;
    }

    /** The gauge's figure now, the risk-weighted ratio of the month before it (the history's second last), and the scale the bar is drawn on: for a failure to say what it saw. */
    public double[] gaugeNumbers() {
        double now = ui.bankScreen.gauge().value();
        double[] s = ui.game.getHistorySave().aligned("bankCapitalRatio");
        double before = Double.NaN;
        int seen = 0;
        for (int i = s.length - 1; i >= 0 && seen < 2; i--) {
            if (!Double.isFinite(s[i])) continue;
            if (++seen == 2) before = s[i];
        }
        return new double[]{now, before, ui.bankScreen.gauge().top() * Pieces.BAND_SCALE};
    }

    /** The numbers of the businesses' bonds outstanding, the ones that fall due last first (the largest first among those): books that outlast a long section. */
    public List<Integer> bondIdsLasting() {
        List<ham.citybuildersim.CorporateBond> bonds = new ArrayList<>(ui.game.getBondMarket().getBonds());
        bonds.sort((a, b) -> a.maturityMonth() != b.maturityMonth() ? Integer.compare(b.maturityMonth(), a.maturityMonth()) : Double.compare(b.face(), a.face()));
        List<Integer> out = new ArrayList<>();
        for (ham.citybuildersim.CorporateBond b : bonds) out.add(b.id());
        return out;
    }

    /** The fund's worth as the hero says it (the page's one 28-point figure), or null. */
    public String fundWorth() {
        Label l = find(column, Label.class, x -> x.getStyle() != null && x.getStyle().contains("-fx-font-size: 28.0px"));
        return l == null ? null : l.getText();
    }

    /** The yield box's text for a cap, as a page built new shows it (CapChips.yieldText): 0.045 is "4.500" (KP2b). */
    public static String yieldText(Auction.Cap cap) {
        return CapChips.yieldText(cap);
    }

    /** The cap a typed yield names, as Enter in the yield box sets it (CapChips.fromWords, in per cent): "4.5" is the cap at 4.5% (KP2b). */
    public static Auction.Cap yieldCapOf(String typed) {
        return Auction.Cap.at(CapChips.fromWords(typed));
    }

    /** The highest yield Borrow's sale will take, as the page keeps it (KP2b). */
    public Auction.Cap borrowCap() {
        return ui.financesScreen.borrowCap;
    }

    /** The highest yield the sale will take put back to what Borrow opens with (fair and the tail). */
    public void financesCapDefault() {
        ui.financesScreen.borrowCap = Auction.Cap.DEFAULT;
    }

    /** How many holdings the fund's page says paid something in the month just landed ("Income +D$26k this month"). */
    public int paidLines() {
        int[] n = {0};
        each(column, node -> {
            if (node instanceof Label l && l.getText() != null && l.getText().startsWith("Income +")) n[0]++;
        });
        return n[0];
    }

    /** The Bank tab forgotten and the Finances tab forgotten, as another city opened would leave them. */
    public void forgetMoney() {
        ui.bankScreen.forget();
        ui.financesScreen.forget();
    }

    /* =====================================================================
       SECTORS (KP4): the list and a business's five pages, kept and built new, the hands on what reshapes them, the
       pictures they hold (the refinery's, a materials industry's, a leg's bar), the count-up the clock allows and the
       pointer over a card, a door and the crumb
       ===================================================================== */

    /** The list the Sectors tab opens on: folded to its first row (Show more), nothing opened, the Summary view. */
    public Page sectors() {
        return sectors("the Sectors list", null, SectorScreen.SECTOR_HOME, false);
    }

    /**
     * The Sectors tab as a Page, as the screen draws it from its pool (the list when `key` is null, else the business and its page, in the
     * Summary or the Statement view): it opens with nothing folded open or noted, the statements' two columns on and Freight on All.
     */
    public Page sectors(String name, String key, String page, boolean statement) {
        SectorScreen s = ui.sectorScreen;
        return new Page(name, "showSectorMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.listOrder = ham.citybuildersim.SectorsView.Order.FAMILY;
            s.topPage = SectorScreen.TOP_PAGES[1];
            s.detailsOpen.clear();
            for (ham.citybuildersim.Sector each : ui.game.getSectors().all()) s.linesOpen(each).clear();
            s.showChange = true;
            s.showShare = true;
            s.freightDivision = ham.citybuildersim.FreightView.Division.ALL;
            sectorsOpen(key, page, statement);
        });
    }

    /** The five pages of a business, in the strip's order. */
    public static List<String> sectorPages() {
        return List.of(SectorScreen.SECTOR_PAGES);
    }

    /** Freight's divisions by the words on their chips: All, Haulage, Rail, Ports. */
    public static List<String> freightDivisions() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.FreightView.Division d : ham.citybuildersim.FreightView.Division.values()) out.add(d.label());
        return out;
    }

    /** The screen on the list (`key` null), or on a business's page in a view, as a card's click, a chip or the switch would put it (the next draw shows it). */
    public void sectorsOpen(String key, String page, boolean statement) {
        SectorScreen s = ui.sectorScreen;
        s.openSector = key == null ? null : ui.game.getSectors().byKey(key);
        s.sectorPage = page;
        s.statementView = statement;
    }

    /** The list sorted by what the businesses kept (the old Show more: UX21 took the card's second row away) or by family (Show less). */
    public void sectorsMore(boolean more) {
        ui.sectorScreen.listOrder = more ? ham.citybuildersim.SectorsView.Order.KEPT : ham.citybuildersim.SectorsView.Order.FAMILY;
    }

    /** The list sorted by what the businesses run at (the old open line for the businesses with nothing built: UX21 folds them by why) or by family. */
    public void sectorsNothing(boolean open) {
        ui.sectorScreen.listOrder = open ? ham.citybuildersim.SectorsView.Order.RUNS : ham.citybuildersim.SectorsView.Order.FAMILY;
    }

    /** The Sectors tab's three top pages by the words on their tabs (UX21 S8a): The economy, The list, The chain. */
    public static List<String> sectorsTops() {
        return List.of(SectorScreen.TOP_PAGES);
    }

    /** The list's three orders by the words on their chips (UX21 S8a): By family, By what it kept, By what it runs at. */
    public static List<String> sectorsOrders() {
        return List.of(SectorScreen.ORDER_WORDS);
    }

    /** The chain's views by the words on their chips (UX21 S8a). */
    public static List<String> sectorsChainViews() {
        return List.of(SectorScreen.CHAIN_VIEWS);
    }

    /** The order book behind the Investors page's ITS SHARE card (UX21 S5c: "Order book ▸") of a business unfolded or folded, as a click on its switch would; a business with no shares has none. */
    public void sectorsShareBook(String key, boolean open) {
        fold(ui.sectorScreen.detailsOpen, "share:" + ham.citybuildersim.Equity.indexOf(key), open);
    }

    /** The screen on a top page (by its tab's words), no business open, as a tab would put it; the next draw shows it. */
    public void sectorsTop(String top) {
        ui.sectorScreen.openSector = null;
        ui.sectorScreen.topPage = top;
    }

    /** The list in one of its orders (by the words on its chip: sectorsOrders()), as the chip would sort it. */
    public void sectorsOrder(String word) {
        ui.sectorScreen.listOrder = ham.citybuildersim.SectorsView.Order.values()[Math.max(0, sectorsOrders().indexOf(word))];
    }

    /** The chain on one of its views (by the words on its chip: sectorsChainViews()). */
    public void sectorsChainView(String view) {
        ui.sectorScreen.chainView = view;
    }

    /** Freight's Operations page on one of its divisions, by the words on its chip. */
    public void sectorsDivision(String label) {
        for (ham.citybuildersim.FreightView.Division d : ham.citybuildersim.FreightView.Division.values()) {
            if (d.label().equals(label)) ui.sectorScreen.freightDivision = d;
        }
    }

    /**
     * One of the pages' folds opened or closed: "every" (the fold of every line, on a business's Operations page), "foods" (the goods
     * a column folds into one row, on the shops' and the kitchens'), "book" (the order book, on the Balance sheet's owners card).
     */
    public void sectorsFold(String kind, String key, boolean open) {
        String name = switch (kind) {
            case "every" -> key + ":every";
            case "foods" -> key + ":foods";
            case "book" -> "book:" + ham.citybuildersim.Equity.indexOf(key);
            default -> throw new IllegalArgumentException(kind);
        };
        fold(ui.sectorScreen.detailsOpen, name, open);
    }

    /** Every note of a business's four statements opened or closed, as the toolbar's "open every note" would. */
    public void sectorsNotes(String key, boolean open) {
        java.util.Set<String> notes = ui.sectorScreen.linesOpen(ui.game.getSectors().byKey(key));
        for (String table : new String[]{SectorScreen.INCOME, SectorScreen.SHEET, SectorScreen.EQUITY, SectorScreen.CASH}) {
            for (int n = 0; n <= 24; n++) fold(notes, StatementView.noteKey(table, n), open);
        }
    }

    /** One note of one statement of a business opened or closed, as a click on its line would. */
    public void sectorsNote(String key, String table, int note, boolean open) {
        fold(ui.sectorScreen.linesOpen(ui.game.getSectors().byKey(key)), StatementView.noteKey(table, note), open);
    }

    /**
     * The first note of a business's income statement a click opens on lines this month, or 0 when none does: its line drawn
     * (shown, and not nil in the statement's columns) and its note not empty, the statement's own test for a caret. A note
     * with nothing in it this month draws no caret and opens nothing (the revenue note of a business with one named part,
     * Construction's on 0.9.19), so a fold check that chose it would cause nothing.
     */
    public int sectorsNoteOf(String key) {
        ham.citybuildersim.Sector s = ui.game.getSectors().byKey(key);
        ham.citybuildersim.SectorBooks books = ui.game.getSectorBooks();
        ham.citybuildersim.SectorStatements.Table t = ui.sectorScreen.incomeTable(s, books.get(s), books.previous(s));
        ham.citybuildersim.Formats.Unit unit = ham.citybuildersim.SectorStatements.unit(t);
        StatementView.Columns c = ui.sectorScreen.columns("of revenue");
        java.util.function.IntFunction<Node> notes = ui.sectorScreen.incomeNotes(s, t, unit);
        for (ham.citybuildersim.SectorStatements.Row r : t.rows()) {
            if (r.note() <= 0 || !r.shown() || StatementView.nil(r, t, c, unit)) continue;
            Node detail = notes.apply(r.note());
            if (detail == null || detail instanceof Pane p && p.getChildren().isEmpty()) continue;
            return r.note();
        }
        return 0;
    }

    /** The statements' change and common-size columns on or off, as the toolbar's two chips would. */
    public void sectorsColumns(boolean change, boolean share) {
        ui.sectorScreen.showChange = change;
        ui.sectorScreen.showShare = share;
    }

    /* ----- UX21 S8b: a business's The books ----- */

    /** A business's statement of cash flows unfolded from its bottom lines, or folded to them, as a click on its toggle would (the key SectorScreen.foldKey makes). */
    public void sectorsCashFold(String key, boolean open) {
        fold(ui.sectorScreen.detailsOpen, key + ":" + SectorScreen.CASH + ":fold", open);
    }

    /** A business's page opened by a name of today's five through the screen's real door (openSectorBooks): "Cash & debt" lands The books at its statement and its scroll lands there once the page is laid out. */
    public void sectorsDoor(String key, String name) {
        ensureWindow();
        ui.sectorScreen.openSectorBooks(ui.game.getSectors().byKey(key), name);
    }

    /** The statement a door landed The books at (null before one did), and the part of the page its scroll landed on (null before one has). */
    public String sectorsBooksAt() {
        return ui.sectorScreen.booksAt;
    }

    public String sectorsBooksLanded() {
        return ui.sectorScreen.booksLanded;
    }

    /** The open business's page scroller (null with none drawn). */
    public ScrollPane sectorsScroller() {
        return ui.sectorScreen.body;
    }

    /** The node on the page with this id (a card of The books: "sector.books.cashflows"), or null. */
    public Node sectorsBooksNode(String id) {
        return find(column, Node.class, n -> id.equals(n.getId()));
    }

    /** Every word under a node, in the order it is laid out (a card's labels). */
    public static List<String> wordsUnder(Node root) {
        List<String> out = new ArrayList<>();
        each(root, n -> {
            if (n instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText());
        });
        return out;
    }

    /** The Sectors tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showSectors() {
        ensureWindow();
        ui.sectorScreen.showSectorMenu();
    }

    /** The Sectors tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetSectors() {
        ui.sectorScreen.forget();
    }

    /* ----- the pictures ----- */

    /** The refinery's picture on the page, or null. */
    public Pane refineryPicture() {
        return first(SectorScreen.RefineryPicture.class);
    }

    /** A materials industry's picture on the page, or null. */
    public Pane industryPane() {
        return first(SectorScreen.IndustryPane.class);
    }

    /** The landlords' homes picture on the page (REU1), or null. */
    public Pane housingPane() {
        return first(SectorScreen.HousingPane.class);
    }

    /** Every leg's bar on the page. */
    public List<Pane> legBars() {
        List<Pane> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof SectorScreen.LegBar bar) out.add(bar);
        });
        return out;
    }

    /** What a picture last painted, by identity (null before a first paint): another object only where the month's view moved or the width did. */
    public static Object painted(Node picture) {
        if (picture instanceof SectorScreen.RefineryPicture r) return r.painted;
        if (picture instanceof SectorScreen.IndustryPane i) return i.painted;
        if (picture instanceof SectorScreen.HousingPane h) return h.painted;
        if (picture instanceof SankeyPane s) return s.painted;
        if (picture instanceof SectorScreen.SectorPane s) return s.painted;
        return null;
    }

    /** What a picture (or a bar) holds now, in its order. */
    public static List<Node> partsOf(Pane picture) {
        if (picture instanceof SankeyPane s) return s.parts();
        if (picture instanceof SectorScreen.SectorPane s) return s.parts();
        return new ArrayList<>(picture.getChildren());
    }

    /* ----- UX25: a sector's picture's hands ----- */

    /** Every sector's picture on the page (SectorScreen.SectorPane: first on The month of a business with no other picture). */
    public List<Pane> sectorPanes() {
        List<Pane> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof SectorScreen.SectorPane p) out.add(p);
        });
        return out;
    }

    /** The sector pictures' camera: the screen's one, on the business shown (UX24's Camera). */
    public SankeyPane.Camera sectorCamera() {
        return ui.sectorScreen.pictureCamera;
    }

    /** What a sector's picture last painted (null before its first paint, or for another pane). */
    public static ham.citybuildersim.IndustryPicture.Picture sectorPainted(Pane pane) {
        return pane instanceof SectorScreen.SectorPane s ? s.painted : null;
    }

    /** A sector's picture's window, px: {width, height}. */
    public static double[] sectorView(Pane pane) {
        return pane instanceof SectorScreen.SectorPane s ? new double[]{s.viewWidth(), s.viewHeight()} : null;
    }

    /** The wheel turned on a sector's picture at (x, y), zooming it by `factor`, as the pointer would. */
    public static void sectorWheel(Pane pane, double x, double y, double factor) {
        if (pane instanceof SectorScreen.SectorPane s) s.wheel(x, y, factor);
    }

    /* ----- UX24: the Sankey drawer's hands ----- */

    /** An iconless first-column refund comes and goes while the sector icons stay put. */
    public record SankeyTagOwnership(boolean condition, int[] graphics, int[] detached,
                                     boolean samePane, boolean signatures, boolean pixels) { }

    public static SankeyTagOwnership sankeyTagOwnership() throws Exception {
        Palette.Fonts.load();
        VBox host = new VBox();
        host.setStyle("-fx-background-color:" + Palette.STAGE);
        Scene scene = new Scene(host, WIDTH, 450);
        Kept.Pool pool = new Kept.Pool();
        SankeyPane pane = tagOwnershipPane(pool, true), first = pane;
        host.getChildren().setAll(pane);
        passes(scene, host);
        pixelsOf(host); // give the initial labels real skins before their ordinal moves
        boolean condition = tagKeys(pane, true), samePane = true, signatures = true, pixels = true;
        int[] graphics = new int[3], detached = new int[3];
        for (int i = 0; i < 3; i++) {
            boolean returned = i == 1;
            pane = tagOwnershipPane(pool, returned);
            host.getChildren().setAll(pane);
            passes(scene, host);
            int[] keptPixels = pixelsOf(host);
            String keptSignature = pictureSignature(pane);
            condition &= tagKeys(pane, returned);
            samePane &= pane == first;
            int[] owners = tagGraphicOwners(pane);
            graphics[i] = owners[0]; detached[i] = owners[1];
            SankeyPane fresh = tagOwnershipPane(new Kept.Pool(), returned);
            host.getChildren().setAll(fresh);
            passes(scene, host);
            int[] freshPixels = pixelsOf(host);
            signatures &= keptSignature.equals(pictureSignature(fresh));
            pixels &= java.util.Arrays.equals(keptPixels, freshPixels);
            host.getChildren().setAll(pane);
        }
        return new SankeyTagOwnership(condition, graphics, detached, samePane, signatures, pixels);
    }

    private static SankeyPane tagOwnershipPane(Kept.Pool pool, boolean returned) {
        ham.citybuildersim.Sankey.Builder b = ham.citybuildersim.Sankey.builder(ham.citybuildersim.Sankey.Unit.MONEY)
                .style(ham.citybuildersim.Sankey.Style.WIDE).showEmpty();
        if (returned) b.node("refund", "Returned work", 0, "MONEY", ham.citybuildersim.Sankey.Icon.WORK, null, false, null);
        for (int i = 0; i < 4; i++) b.node("icon" + i, "Fixed label " + i, i + 1, "BUSINESS",
                ham.citybuildersim.Sankey.Icon.SECTOR, null, false, null);
        for (int i = 0; i < 3; i++) b.flow("icon" + i, "icon" + (i + 1), 100);
        SankeyPane[] pane = new SankeyPane[1];
        Kept.draw(pool, () -> pane[0] = SankeyPane.of(b.build(), SankeyPane.WIDE, SankeyPane.TALL, null,
                new SankeyPane.Camera(), n -> n.icon() == ham.citybuildersim.Sankey.Icon.SECTOR ? Icons.SECTOR : null, null));
        return pane[0];
    }

    private static boolean tagKeys(SankeyPane pane, boolean returned) {
        java.util.Set<String> expected = new java.util.HashSet<>(java.util.List.of("icon0", "icon1", "icon2", "icon3"));
        if (returned) expected.add("refund");
        java.util.List<ham.citybuildersim.Sankey.Tag> tags = pane.laidOut().tags();
        java.util.Set<String> actual = new java.util.HashSet<>();
        for (ham.citybuildersim.Sankey.Tag tag : tags) actual.add(tag.key());
        return tags.size() == expected.size() && actual.equals(expected);
    }

    private static int[] tagGraphicOwners(Node node) {
        int graphics = 0, detached = 0;
        if (node instanceof Label label && label.getGraphic() != null) {
            graphics++;
            if (label.getGraphic().getParent() != label || label.getGraphic().getScene() != label.getScene()) detached++;
        }
        if (node instanceof javafx.scene.Parent parent) for (Node child : parent.getChildrenUnmodifiable()) {
            int[] part = tagGraphicOwners(child);
            graphics += part[0]; detached += part[1];
        }
        return new int[]{graphics, detached};
    }

    /** Every Sankey drawn on the page (ui.SankeyPane: Trade's river, a business's Operations). */
    public List<Pane> sankeyPanes() {
        List<Pane> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof SankeyPane p) out.add(p);
        });
        return out;
    }

    /** Trade's Overview with its month card on the river (UX22: The month is the Overview's card), as the card's chip would open it: at fit. */
    public Page tradeRiverPage(String name) {
        Page p = trade(name, TradeScreen.OVERVIEW);
        Runnable home = p.home;
        return new Page(name, p.screen, p.pool, p.draw, () -> {
            home.run();
            ui.tradeScreen.showRiver = true;
            ui.tradeScreen.riverCamera.fit();
        });
    }

    /** The river's chip on the Month page picked, as the pointer would (it fits the river, and the screen is shown again). */
    public void tradeRiverChip() {
        javafx.scene.control.Button chip = find(column, javafx.scene.control.Button.class, b -> "Flow".equals(b.getText()));
        if (chip != null) chip.fire();
    }

    /** UX26's chain presentation must be opt-in on the shared drawer, including a pooled caller change. */
    public record SankeyPresentation(int globes, int hatched, int unrelatedBoxes, int unrelatedLabels,
                                     int dimBoxes, int dimLabels, int litRibbons, int dimRibbons,
                                     boolean ribbons, boolean chainHatches, boolean chainLights, boolean transitions, boolean fresh) { }

    public static SankeyPresentation sankeyPresentation(Game game) throws Exception {
        ham.citybuildersim.Sankey river = ham.citybuildersim.TradeRiver.of(game.getForeignAccounts(), game.getTradeByGood());
        SankeyPane[] ordinary = new SankeyPane[1];
        Kept.draw(new Kept.Pool(), () -> ordinary[0] = SankeyPane.of(river, 1300, 650, null));
        SankeyPane pane = ordinary[0];
        int globes = 0, hatched = 0, boxes = 0, labels = 0, dimBoxes = 0, dimLabels = 0, lit = 0, dim = 0;
        for (ham.citybuildersim.Sankey.Node n : river.nodes()) if (!n.closing() && n.icon() == ham.citybuildersim.Sankey.Icon.GLOBE) {
            globes++;
            if (pane.boxNode(n.key()).getFill() instanceof javafx.scene.paint.ImagePattern) hatched++;
        }
        String hover = ham.citybuildersim.TradeRiver.SOLD;
        fireMouse(pane.boxNode(hover), MouseEvent.MOUSE_ENTERED, 2, 2, MouseButton.NONE, 0);
        for (ham.citybuildersim.Sankey.Node n : river.nodes()) {
            boolean related = n.key().equals(hover) || river.links().stream().anyMatch(l ->
                    (l.from().equals(hover) || l.to().equals(hover)) && (l.from().equals(n.key()) || l.to().equals(n.key())));
            if (!related) for (Node mark : pane.nodeParts(n.key())) {
                if (mark instanceof Rectangle) { boxes++; if (mark.getOpacity() != 1) dimBoxes++; }
                if (mark instanceof VBox) { labels++; if (mark.getOpacity() != 1) dimLabels++; }
            }
        }
        boolean ribbonLaw = true;
        for (Node mark : pane.parts()) if (mark.getUserData() instanceof ham.citybuildersim.Sankey.Link link) {
            boolean related = link.from().equals(hover) || link.to().equals(hover);
            ribbonLaw &= mark.getOpacity() == (related ? SankeyPane.LIT : SankeyPane.DIM);
            if (related) lit++; else dim++;
        }
        fireMouse(pane.boxNode(hover), MouseEvent.MOUSE_EXITED, 2, 2, MouseButton.NONE, 0);
        Kept.Pool chainPool = new Kept.Pool();
        ham.citybuildersim.ChainView.Chain chain = ham.citybuildersim.ChainView.picture(game);
        ChainPane.State state = new ChainPane.State();
        ChainPane[] combined = new ChainPane[1];
        Runnable drawChain = () -> Kept.draw(chainPool, () -> combined[0] = ChainPane.of(chain, 1300, 650, state, null));
        drawChain.run();
        SankeyPane drawer = combined[0].drawer();
        boolean chainHatches = globePaint(drawer, true);
        var abroad = ham.citybuildersim.ChainView.abroad(chain).stream().map(ham.citybuildersim.ChainView::link).toList();
        drawer.lit(abroad);
        boolean chainLights = nodeLight(drawer, abroad);
        var path = ham.citybuildersim.ChainView.path(chain, chain.edges().stream().filter(e -> e.good() != null).findFirst().orElseThrow().good())
                .stream().map(ham.citybuildersim.ChainView::link).toList();
        drawer.lit(path);
        chainLights &= nodeLight(drawer, path);

        // Seed an ordinary caller's pool with the real chain drawer, preserving its painter for the style-only case.
        var painterField = SankeyPane.class.getDeclaredField("nodePainter");
        painterField.setAccessible(true);
        SankeyPane.NodePainter painter = (SankeyPane.NodePainter) painterField.get(drawer);
        java.util.function.Function<ham.citybuildersim.Sankey.Node, String> icons = n -> n.icon() == ham.citybuildersim.Sankey.Icon.SECTOR
                ? Icons.SECTOR : n.icon() == ham.citybuildersim.Sankey.Icon.GLOBE ? Icons.GLOBE : null;
        boolean transitions = true, fresh = true;
        for (int mode = 0; mode < 6; mode++) {
            drawChain.run();
            drawer.lit(abroad);
            Kept.Pool ordinaryPool = new Kept.Pool();
            Kept.draw(ordinaryPool, () -> Kept.of(SankeyPane.class, () -> combined[0].drawer()));
            ham.citybuildersim.Sankey same = drawer.sankey();
            SankeyPane plain = presentationPlain(ordinaryPool, same, state.camera, icons, painter, mode);
            transitions &= plain == drawer && globePaint(plain, false) && allNodeOpacity(plain, 1);
            SankeyPane builtNew = presentationPlain(new Kept.Pool(), same, state.camera, icons, painter, mode);
            builtNew.lit(abroad);
            fresh &= pictureSignature(plain).equals(pictureSignature(builtNew));
            drawChain.run();
            drawer.lit(abroad);
            transitions &= combined[0].drawer() == drawer && globePaint(drawer, true) && nodeLight(drawer, abroad);
        }
        return new SankeyPresentation(globes, hatched, boxes, labels, dimBoxes, dimLabels, lit, dim,
                ribbonLaw, chainHatches, chainLights, transitions, fresh);
    }

    private static SankeyPane presentationPlain(Kept.Pool pool, ham.citybuildersim.Sankey s, SankeyPane.Camera camera,
            java.util.function.Function<ham.citybuildersim.Sankey.Node, String> icons, SankeyPane.NodePainter painter, int mode) {
        SankeyPane[] p = new SankeyPane[1];
        Kept.draw(pool, () -> p[0] = switch (mode) {
            case 0 -> SankeyPane.of(s, 1300, 650, null);
            case 1 -> SankeyPane.of(s, 1300, 650, null, camera);
            case 2 -> SankeyPane.of(s, 1300, 650, null, icons);
            case 3 -> SankeyPane.of(s, 1300, 650, null, camera, icons);
            case 4 -> SankeyPane.of(s, 1300, 650, null, painter);
            default -> SankeyPane.of(s, 1300, 650, null, camera, icons, painter);
        });
        return p[0];
    }

    private static boolean globePaint(SankeyPane pane, boolean hatch) {
        int count = 0;
        for (ham.citybuildersim.Sankey.Node n : pane.sankey().nodes()) if (!n.closing() && n.icon() == ham.citybuildersim.Sankey.Icon.GLOBE) {
            count++;
            if ((pane.boxNode(n.key()).getFill() instanceof javafx.scene.paint.ImagePattern) != hatch) return false;
        }
        return count > 0;
    }

    private static boolean allNodeOpacity(SankeyPane pane, double opacity) {
        return pane.sankey().nodes().stream().flatMap(n -> pane.nodeParts(n.key()).stream()).allMatch(n -> n.getOpacity() == opacity);
    }

    private static boolean nodeLight(SankeyPane pane, java.util.Collection<ham.citybuildersim.Sankey.Link> links) {
        int dim = 0, lit = 0;
        for (ham.citybuildersim.Sankey.Node n : pane.sankey().nodes()) {
            boolean related = links.stream().anyMatch(l -> l.from().equals(n.key()) || l.to().equals(n.key()));
            for (Node mark : pane.nodeParts(n.key())) {
                if (mark.getOpacity() != (related ? SankeyPane.LIT : SankeyPane.DIM)) return false;
                if (related) lit++; else dim++;
            }
        }
        return lit > 0 && dim > 0;
    }

    /** A node's box on a Sankey clicked, once or twice, as the pointer would: a door opens, a double-click focuses. */
    public static void sankeyClick(Pane sankey, String key, int clicks) {
        if (!(sankey instanceof SankeyPane p) || p.boxNode(key) == null) return;
        fireMouse(p.boxNode(key), javafx.scene.input.MouseEvent.MOUSE_CLICKED, 2, 2, javafx.scene.input.MouseButton.PRIMARY, clicks);
    }

    /* ----- the count-up and the sweep ----- */

    /** The KEPT figure on the page now: the list's first cell, or the open business's. */
    public Label sectorsKept() {
        VBox cell = find(column, VBox.class, v -> v.getChildren().size() > 1 && v.getChildren().get(1) instanceof Label
                && saysKept(v.getChildren().get(0)));
        return cell == null ? null : (Label) cell.getChildren().get(1);
    }

    /** Whether a label says KEPT, or "KEPT  ›" (the cell that is a door says its name and a chevron). */
    private static boolean isKept(Label l) {
        return l.getText() != null && (l.getText().equals("NET INCOME") || l.getText().startsWith("NET INCOME  "));
    }

    /** Whether a cell's first node is its "KEPT" label, or the row that holds it beside an (i). */
    private static boolean saysKept(Node first) {
        if (first instanceof Label l) return isKept(l);
        return first instanceof HBox row && !row.getChildren().isEmpty() && row.getChildren().get(0) instanceof Label l && isKept(l);
    }

    /** The net income each card on the list shows, in the order the grid has them: its figure's label. */
    public List<Label> sectorsCardFigures() {
        List<Label> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof VBox card && card.getOnMouseClicked() != null && card.getStyle() != null
                    && card.getStyle().contains("-fx-padding: 12; -fx-cursor: hand; -fx-background-color: " + Palette.RAISED)
                    && !card.getChildren().isEmpty() && card.getChildren().get(0) instanceof HBox top && top.getChildren().size() > 2
                    && top.getChildren().get(2) instanceof VBox right && !right.getChildren().isEmpty()
                    && right.getChildren().get(0) instanceof Label figure) out.add(figure);
        });
        return out;
    }

    /**
     * The words the figures read this month, from the model as the screen reads it, with last month's beside: {the list's KEPT, then
     * the open business's KEPT}, each as {last month's, this month's}, and the cards' as {last, this} in the card order. A business's is
     * null when none is open (`key` null).
     */
    public String[][] sectorsWords(String key) {
        ham.citybuildersim.SectorBooks books = ui.game.getSectorBooks();
        List<ham.citybuildersim.Sector> order = ui.sectorScreen.marketOrder();
        ham.citybuildersim.SectorsView.Figures l = ham.citybuildersim.SectorsView.figures(books, order, ui.game.getDenomination());
        List<String[]> out = new ArrayList<>();
        out.add(new String[]{SectorScreen.m(l.before()) + "/mo", SectorScreen.m(l.kept()) + "/mo"});
        if (key == null) {
            out.add(null);
        } else {
            ham.citybuildersim.Sector s = ui.game.getSectors().byKey(key);
            out.add(new String[]{SectorScreen.m(books.previous(s).netIncome()), SectorScreen.m(books.get(s).netIncome())});
        }
        for (ham.citybuildersim.Sector s : order) {
            out.add(new String[]{SectorScreen.m(books.previous(s).netIncome()) + "/mo", SectorScreen.m(books.get(s).netIncome()) + "/mo"});
        }
        return out.toArray(new String[0][]);
    }

    /** Whether a count-up is running on a figure now (one was started and has not finished or been stopped). */
    public static boolean counting(Node figure) {
        javafx.animation.Animation a = Kept.animationOf(figure);
        return a != null && a.getStatus() != javafx.animation.Animation.Status.STOPPED;
    }

    /** The count-up last started on a figure: the animation object, or null. */
    public static javafx.animation.Animation countOf(Node figure) {
        return Kept.animationOf(figure);
    }

    /** Whether the page has an income waterfall. */
    public boolean hasFall() {
        return first(Pieces.Waterfall.class) != null;
    }

    /** The growth last started on the page's income waterfall (a new month that animates starts one), or null. */
    public javafx.animation.Animation fallGrowth() {
        Pieces.Waterfall fall = first(Pieces.Waterfall.class);
        return fall == null ? null : Kept.animationOf(fall);
    }

    /** The sweep last started on a ring of the page (the plant's), or null. */
    public javafx.animation.Animation ringSweep() {
        List<javafx.animation.Animation> found = new ArrayList<>();
        each(column, n -> {
            if (n instanceof javafx.scene.shape.Arc a && Kept.animationOf(a) != null) found.add(Kept.animationOf(a));
        });
        return found.isEmpty() ? null : found.get(0);
    }

    /** Whether the page has a ring with an arc to sweep (a plant that runs). */
    public boolean hasRing() {
        boolean[] has = {false};
        each(column, n -> {
            if (n instanceof javafx.scene.shape.Arc) has[0] = true;
        });
        return has[0];
    }

    /* ----- the controls (the two dials of the oil reserve) ----- */

    /** Every slider on the page, in the page's order: the oil reserve's FILL dial first, then its RELEASE dial. */
    public List<javafx.scene.control.Slider> sliders() {
        List<javafx.scene.control.Slider> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof javafx.scene.control.Slider s) out.add(s);
        });
        return out;
    }

    /** What a policy dial has staged under its key ("reserveFill", "reserveRelease"), or NaN when nothing is. */
    public double staged(String key) {
        return ui.policyScreen.isStaged(key) ? ui.policyScreen.staged(key, Double.NaN) : Double.NaN;
    }

    /** A policy dial's staged value dropped. */
    public void unstage(String key) {
        ui.policyScreen.unstage(key);
    }

    private static Method doCSSPass;
    private static java.lang.reflect.Field scenePulseListener, registeredScenePulseListeners;

    /**
     * Dispatch this Scene's complete framework pulse through Toolkit, including its pre/CSS/layout/post phases,
     * bounds and synchronization (OpenJFX 21, Scene.ScenePulseListener.pulse()). A stageless Scene's real framework
     * listener is temporarily registered, not invoked here; an existing registration is retained. No production
     * callback is selected. The toolkit dispatcher also pulses any already registered scenes in this JVM.
     * All registration, repeated clean CSS, dispatch and sync are inside passes()'s layout stopwatch.
     */
    private static void scenePulse(Scene sc) throws ReflectiveOperationException {
        com.sun.javafx.tk.Toolkit tk = com.sun.javafx.tk.Toolkit.getToolkit();
        tk.checkFxUserThread();
        if (scenePulseListener == null) {
            java.lang.reflect.Field listener = Scene.class.getDeclaredField("scenePulseListener");
            java.lang.reflect.Field registered = com.sun.javafx.tk.Toolkit.class.getDeclaredField("scenePulseListeners");
            listener.setAccessible(true);
            registered.setAccessible(true);
            scenePulseListener = listener;
            registeredScenePulseListeners = registered;
        }
        Object actual = scenePulseListener.get(sc);
        if (!(actual instanceof com.sun.javafx.tk.TKPulseListener listener))
            throw new IllegalStateException("Scene has no framework pulse listener");
        boolean registered;
        synchronized (tk) {
            Object registrations = registeredScenePulseListeners.get(tk);
            if (!(registrations instanceof java.util.Map<?, ?> map))
                throw new IllegalStateException("Toolkit has no Scene pulse registry");
            registered = map.containsKey(listener);
        }
        boolean ours = false;
        Throwable failed = null;
        try {
            if (!registered) {
                tk.addSceneTkPulseListener(listener);
                ours = true;
            }
            tk.firePulse();
        } catch (RuntimeException | Error e) {
            failed = e;
            throw e;
        } finally {
            if (ours) try {
                tk.removeSceneTkPulseListener(listener);
            } catch (RuntimeException | Error cleanup) {
                if (failed != null) failed.addSuppressed(cleanup);
                else throw cleanup;
            }
        }
    }

    /**
     * The scene's CSS and layout, as a frame's pulse runs them (Scene.doCSSPass and doLayoutPass,
     * which touch only what is dirty), followed by its full Scene/Toolkit lifecycle: {CSS ms, layout ms}.
     * The lifecycle replaces the separate layout call; its repeated CSS, pre/post listeners, bounds and sync,
     * including dispatch/registration, are charged to layout. If the CSS method cannot open, applyCss() costs more;
     * a framework lifecycle that cannot open fails rather than silently skipping its work.
     */
    public double[] passes() throws Exception {
        return passes(scene, column);
    }

    public static double[] passes(Scene sc, javafx.scene.Parent root) throws Exception {
        long a = System.nanoTime();
        boolean pulse = false;
        try {
            if (doCSSPass == null) {
                doCSSPass = Scene.class.getDeclaredMethod("doCSSPass");
                doCSSPass.setAccessible(true);
            }
            pulse = true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            pulse = false;
        }
        if (pulse) doCSSPass.invoke(sc);
        else root.applyCss();
        long b = System.nanoTime();
        scenePulse(sc);
        long c = System.nanoTime();
        return new double[]{(b - a) / 1e6, (c - b) / 1e6};
    }

    /** The page as pixels, ARGB, row by row: the menu column's snapshot, with its width and height first. */
    public int[] pixels() {
        WritableImage img = column.snapshot(null, null);
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        int[] out = new int[2 + w * h];
        out[0] = w;
        out[1] = h;
        img.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), out, 2, w);
        return out;
    }

    /**
     * The page as it is now, a line a node in the order its code made them: the node's class; its
     * words; its inline style; the values code set on it (the styleable ones whose origin is code);
     * whether it has a click, a hover and an action; its tooltip's words; and where layout put it.
     * Two pages that print the same lines show the same thing.
     */
    public List<String> signature() {
        List<String> out = new ArrayList<>();
        for (Node n : column.getChildren()) sign(n, "", out);
        return out;
    }

    /**
     * WHO GOES SHORT's rows in the panel in the two shapes a month can draw them in - every kind at one share, a line each; the
     * kinds parted, a bar each - kept from the one into the other and back, beside the same rows built new: the lines of the
     * kept that are not the new's, none when every draw is what a new page shows (KeptCheck 84).
     */
    public List<String> shortRowsReshaped() {
        List<PeopleScreen.ShortRow> same = List.of(new PeopleScreen.ShortRow(0, "One adult", 1, "got the whole basket", "no food voucher"),
                new PeopleScreen.ShortRow(1, "A couple, one child", 1, "got the whole basket", "3 on food assistance"));
        List<PeopleScreen.ShortRow> parted = List.of(new PeopleScreen.ShortRow(0, "One adult", .5, "got 50% of the basket", "12 on food assistance"),
                new PeopleScreen.ShortRow(1, "A couple, one child", 1, "got the whole basket", "no food voucher"));
        Kept.Pool kept = new Kept.Pool();
        List<String> out = new ArrayList<>();
        for (List<PeopleScreen.ShortRow> rows : List.of(same, parted, same)) {
            Node[] drawn = new Node[2];
            Kept.draw(kept, () -> drawn[0] = ui.peopleScreen.panelShortRows(rows));
            Kept.draw(new Kept.Pool(), () -> drawn[1] = ui.peopleScreen.panelShortRows(rows));
            List<String> a = new ArrayList<>(), b = new ArrayList<>();
            sign(drawn[0], "", a);
            sign(drawn[1], "", b);
            if (a.size() != b.size()) out.add(a.size() + " lines kept, " + b.size() + " new");
            for (int i = 0; i < Math.min(a.size(), b.size()); i++) if (!a.get(i).equals(b.get(i))) out.add(a.get(i) + " / new: " + b.get(i));
        }
        return out;
    }

    /** A single building's equipment row, isolated from other users of the same piece. */
    public List<String> equipmentCard(ham.citybuildersim.ResearchView.PieceRow row) {
        return signatureOf(ui.sectorScreen.equipmentCards(List.of(row)));
    }

    /** Any node's signature as signature() writes a page's, a line a node, the node first (KMW1's pages, KeptSizesBench). */
    public static List<String> signatureOf(Node root) {
        List<String> out = new ArrayList<>();
        sign(root, "", out);
        return out;
    }

    /** Whether a signature writes a node's place and size to four decimals instead of one (-Dkeptbench.precise=true). */
    static final boolean PRECISE = Boolean.getBoolean("keptbench.precise");

    /** Whether a picture's signature is being written (KeptCheck 64): to four decimals, so that a bar that moved by a hair is told from one that did not. */
    private static boolean preciseNow;

    private static void sign(Node n, String path, List<String> out) {
        sign(n, path, out, false);
    }

    /**
     * One node and what is under it. `unlaid` is true inside a node that is hidden and unmanaged: nobody lays it out and nobody sees it, so
     * where it sits is what it was last laid out at (a kept fold's detail, closed after it was open) or its default (the same fold built
     * new), and neither is the page's. Its words, style, handlers and values are still compared; only its place and size are not (KP5, slice D).
     */
    private static void sign(Node n, String path, List<String> out, boolean unlaid) {
        unlaid |= !n.isVisible() && !n.isManaged();
        StringBuilder b = new StringBuilder(path).append(n.getClass().getSimpleName());
        if (n instanceof Labeled l) b.append(" \"").append(l.getText()).append('"');
        if (n instanceof Text t) b.append(" \"").append(t.getText()).append('"');
        if (n.getStyle() != null && !n.getStyle().isEmpty()) b.append(" style{").append(n.getStyle()).append('}');
        if (!n.isVisible()) b.append(" hidden");
        if (!n.isManaged()) b.append(" unmanaged");
        b.append(codeSet(n));
        b.append(shape(n));
        if (n.getOnMouseClicked() != null) b.append(" click");
        if (n.getOnMouseEntered() != null || n.getOnMouseExited() != null) b.append(" hover");
        if (n instanceof ButtonBase bb && bb.getOnAction() != null) b.append(" action");
        Tooltip tip = Kept.tipOf(n);
        if (tip != null) b.append(" tip{").append(tip.getText()).append('}');
        if (n instanceof Control c && c.getTooltip() != null) b.append(" ctip{").append(c.getTooltip().getText()).append('}');
        if (unlaid) {
            b.append(" (not laid out)");
        } else {
            Bounds at = n.getBoundsInParent();
            b.append(String.format(Locale.ROOT, PRECISE || preciseNow ? " at %.4f,%.4f %.4fx%.4f" : " at %.1f,%.1f %.1fx%.1f", at.getMinX(), at.getMinY(), at.getWidth(), at.getHeight()));
        }
        out.add(b.toString());
        String inner = path + "  ";
        if (n instanceof Labeled l && l.getGraphic() != null) sign(l.getGraphic(), inner + "graphic: ", out, unlaid);
        // A Pane's children, and those of the game's own pictures that are a Region and no Pane (the header's tile).
        if (n instanceof Region r && !(n instanceof Control)) for (Node k : r.getChildrenUnmodifiable()) sign(k, inner, out, unlaid);
        if (n instanceof ScrollPane sp && sp.getContent() != null) sign(sp.getContent(), inner + "content: ", out, unlaid);
        if (n instanceof Group g) for (Node k : g.getChildren()) sign(k, inner, out, unlaid);
    }

    /**
     * Every styleable value a node has now, by property, where it is not the property's initial
     * value: what code set and what its style made of it, both pages styled and laid out alike. A
     * value printed with an identity (an effect's object) is compared by its class alone.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static String codeSet(Styleable n) {
        StringBuilder b = new StringBuilder();
        for (CssMetaData m : n.getCssMetaData()) {
            if ("-fx-skin".equals(m.getProperty())) continue;
            StyleableProperty p = m.getStyleableProperty(n);
            if (p == null) continue;
            Object v = p.getValue();
            if (java.util.Objects.equals(v, m.getInitialValue(n))) continue;
            b.append(' ').append(m.getProperty()).append('=').append(String.valueOf(v).replaceAll("@[0-9a-f]+", ""));
        }
        return b.toString();
    }

    /** A shape's own geometry, which no style sets. */
    private static String shape(Node n) {
        if (n instanceof Line l) return String.format(Locale.ROOT, " line %.2f,%.2f-%.2f,%.2f", l.getStartX(), l.getStartY(), l.getEndX(), l.getEndY());
        if (n instanceof Circle c) return String.format(Locale.ROOT, " circle %.2f,%.2f r%.2f", c.getCenterX(), c.getCenterY(), c.getRadius());
        if (n instanceof Arc a) return String.format(Locale.ROOT, " arc %.2f+%.2f", a.getStartAngle(), a.getLength());
        if (n instanceof Rectangle r) return String.format(Locale.ROOT, " rect %.2fx%.2f", r.getWidth(), r.getHeight());
        if (n instanceof Polyline p) return " points" + p.getPoints();
        if (n instanceof SVGPath s) return " svg " + s.getContent();
        // KP6: a kept path (Trade's river ribbons, a Sector's curve) is handed back with last month's elements unless the draw sets them.
        if (n instanceof javafx.scene.shape.Path p) return " path" + pathOf(p);
        return "";
    }

    /** A path's elements as figures: each element's kind and its end point (and a curve's controls). */
    private static String pathOf(javafx.scene.shape.Path p) {
        StringBuilder b = new StringBuilder();
        for (javafx.scene.shape.PathElement e : p.getElements()) {
            if (e instanceof javafx.scene.shape.MoveTo m) b.append(String.format(Locale.ROOT, " M%.2f,%.2f", m.getX(), m.getY()));
            else if (e instanceof javafx.scene.shape.LineTo l) b.append(String.format(Locale.ROOT, " L%.2f,%.2f", l.getX(), l.getY()));
            else if (e instanceof javafx.scene.shape.CubicCurveTo c) b.append(String.format(Locale.ROOT, " C%.2f,%.2f %.2f,%.2f %.2f,%.2f",
                    c.getControlX1(), c.getControlY1(), c.getControlX2(), c.getControlY2(), c.getX(), c.getY()));
            else if (e instanceof javafx.scene.shape.QuadCurveTo q) b.append(String.format(Locale.ROOT, " Q%.2f,%.2f %.2f,%.2f", q.getControlX(), q.getControlY(), q.getX(), q.getY()));
            else if (e instanceof javafx.scene.shape.HLineTo h) b.append(String.format(Locale.ROOT, " H%.2f", h.getX()));
            else if (e instanceof javafx.scene.shape.VLineTo v) b.append(String.format(Locale.ROOT, " V%.2f", v.getY()));
            else if (e instanceof javafx.scene.shape.ClosePath) b.append(" Z");
            else b.append(' ').append(e.getClass().getSimpleName());
        }
        return b.toString();
    }

    /* =====================================================================
       TRADE & THE WORLD (KP6, slice B): the six pages and a nation's page behind Partners, kept and built new, the hands on
       what reshapes them (a page or a nation picked, the span, the good, a fold or a line opened, the river and the goods'
       toggles, the exchange's ask) and the real show method
       ===================================================================== */

    /** The Trade tab on its Overview: nothing folded open, the steps, goods rather than businesses, the exchange buying and asking nothing. */
    public Page trade() {
        return trade("the Trade Overview", TradeScreen.OVERVIEW);
    }

    /**
     * The Trade tab as a Page, as the screen draws it from its pool: the page `page` names (one of tradePages()), and on Partners the
     * nation tradeNationPick() names - it opens with nothing folded open, the steps, goods, the month's table and the exchange buying.
     */
    public Page trade(String name, String page) {
        TradeScreen s = ui.tradeScreen;
        return new Page(name, "showForeignMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.openLines.clear();
            s.showRiver = false;
            s.byBusiness = false;
            s.tradeBuying = true;
            s.tradeExchange = ham.citybuildersim.MoneyDraft.NONE;
            s.tradeMoney = null;
            s.partners.nation = 0;
            s.partners.span = ham.citybuildersim.PartnersView.Span.MONTH;
            s.partners.good = null;
            tradeOpen(page);
        });
    }

    /** A nation's page behind Partners (the number from 1: tradePartners() names some), as the table's link would open it. */
    public Page tradeNation(String name, int nation) {
        Page p = trade(name, TradeScreen.PARTNERS);
        Runnable home = p.home;
        return new Page(name, p.screen, p.pool, p.draw, () -> {
            home.run();
            tradeNationPick(nation);
        });
    }

    /** The four pages, in the strip's order (UX22; six until then). */
    public static List<String> tradePages() {
        return List.of(TradeScreen.PAGES);
    }

    /** The keys of the "details" folds and "more" lines a page of the tab has, outermost first (a fold inside a fold needs the one it is in open). */
    public static List<String> tradeFolds(String page) {
        return switch (page) {
            case TradeScreen.OVERVIEW -> List.of("month:ledger");
            case TradeScreen.GOODS    -> List.of("goods:all", "goods:prices", "goods:band", "band:all");
            case TradeScreen.PARTNERS -> List.of("partners:all", "partners:goods");
            case TradeScreen.VAULT    -> List.of("currency:rule", "reserves:eight", "reserves:claims");
            default                   -> List.of();
        };
    }

    /** The key of the fold of the rest of a nation's goods on its page. */
    public static String tradeNationFold(int nation) {
        return "partners:goods:" + nation;
    }

    /** The screen on a page, as a chip would put it (the next draw shows it): a nation's page only by tradeNationPick(). */
    public void tradeOpen(String page) {
        TradeScreen s = ui.tradeScreen;
        s.tradeArea = null;
        s.tradePage = page;
        s.partners.nation = 0;
    }

    /** The screen on a nation's page behind Partners, as a row's link would put it (the next draw shows it); 0 is the table. */
    public void tradeNationPick(int nation) {
        TradeScreen s = ui.tradeScreen;
        s.tradePage = TradeScreen.PARTNERS;
        s.partners.nation = nation;
    }

    /** The nations the month's table ranks first, at most `limit`, by number: the ones a row, a strip card or a link opens. */
    public List<Integer> tradePartners(int limit) {
        ham.citybuildersim.PartnersView.Table table = ham.citybuildersim.PartnersView.table(ui.game, ham.citybuildersim.PartnersView.Span.MONTH);
        List<Integer> out = new ArrayList<>();
        if (table != null) for (ham.citybuildersim.PartnersView.Row r : table.rows()) if (out.size() < limit) out.add(r.nation());
        return out;
    }

    /** The goods the Partners board offers, those the city sold first. */
    public List<ham.citybuildersim.Good> tradeGoods() {
        ham.citybuildersim.PartnersView.Goods goods = ham.citybuildersim.PartnersView.goods(ui.game);
        List<ham.citybuildersim.Good> out = new ArrayList<>(goods.sold());
        out.addAll(goods.others());
        return out;
    }

    /** The Partners board of a good, as its chip would pick it. */
    public void tradeGood(ham.citybuildersim.Good good) {
        ui.tradeScreen.partners.good = good;
    }

    /** The Partners table of the year so far or of the month, as its chip would pick it. */
    public void tradeSpan(boolean year) {
        ui.tradeScreen.partners.span = year ? ham.citybuildersim.PartnersView.Span.YEAR : ham.citybuildersim.PartnersView.Span.MONTH;
    }

    /** A fold, or a "more" line, opened or closed by its key, as a click on it would. */
    public void tradeLine(String key, boolean open) {
        fold(ui.tradeScreen.openLines, key, open);
    }

    /** The Month page on the river or on the steps, as its chip would put it. */
    public void tradeRiver(boolean river) {
        ui.tradeScreen.showRiver = river;
    }

    /** What we trade by business or by good, as its chip would put it. */
    public void tradeByBusiness(boolean business) {
        ui.tradeScreen.byBusiness = business;
    }

    /** The exchange buying or selling, as its toggle would put it (an ask the other way cleared). */
    public void tradeBuying(boolean buying) {
        TradeScreen s = ui.tradeScreen;
        if (buying != s.tradeBuying) {
            s.tradeExchange = ham.citybuildersim.MoneyDraft.NONE;
            s.tradeMoney = null;
        }
        s.tradeBuying = buying;
    }

    /** The exchange asked for this much (thousands of the city's money; the card keeps it to what there is to deal). */
    public void tradeAsk(double thousands) {
        ui.tradeScreen.tradeExchange = ui.game.draft(thousands);
    }

    /** The words of the exchange's warning past the bound for the ask now made - title, line, what is behind its (i) - or null under the bound (XI2; pure). */
    public String[] tradePastBound() {
        TradeScreen.PastBound p = ui.tradeScreen.pastBound();
        return p == null ? null : new String[] {p.title(), p.line(), p.whole()};
    }

    /** The exchange dealing in one of the eight moneys by its code (null: the mix when buying, the largest holding when selling). */
    public void tradeMoney(String code) {
        ui.tradeScreen.tradeMoney = code;
    }

    /** A door of the tab to a page and a card on it (TradeScreen.open(page, target)): the real open, which draws the screen through its show method. */
    public void tradeDoor(String page, String target) {
        ensureWindow();
        ui.tradeScreen.open(page, target);
    }

    /** The Trade tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showTrade() {
        ensureWindow();
        ui.tradeScreen.showForeignMenu();
    }

    /** The Trade tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetTrade() {
        ui.tradeScreen.forget();
    }

    /* =====================================================================
       THE GOVERNMENT TAB (KP6, slice A): its four pages, kept and built new, the hands on what reshapes them (a page picked, a
       fold or a line opened, a door's target) and the real show method
       ===================================================================== */

    /** The Government tab on its Overview: nothing folded open, no line opened. */
    public Page government() {
        return government("the Government Overview", "Overview");
    }

    /**
     * The Government tab as a Page, as the screen draws it from its pool, on the page `page` names (its first page when null): it
     * opens with nothing folded open and no line opened.
     */
    public Page government(String name, String page) {
        GovernmentScreen s = ui.governmentScreen;
        return new Page(name, "showGovernmentMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.open.clear();
            s.govPage = page == null ? GovernmentScreen.GOV_PAGES[0] : page;
        });
    }

    /** The tab's four pages, in the chip strip's order. */
    public static List<String> governmentPages() {
        return List.of(GovernmentScreen.GOV_PAGES);
    }

    /** The keys of the folds the pages hold: the treasury's month, the paper, the bridge's two columns' "N more", and (UX10) the claims and the three ways of giving back (UX20: the output's months recorded left with Output). */
    public static List<String> governmentFolds() {
        return List.of("treasury", "debt", "bridge:0", "bridge:1", "claims", "ways back");
    }

    /** The lines of Revenue or Spending that open into who pays (the other pages have none). */
    public static List<String> governmentLines(String page) {
        return switch (page) {
            case "Revenue" -> List.of("Business tax", "Sales tax", "Wage tax", "Property tax", "Pension contributions",
                    "Healthcare fees", "School fees", "Mortgage insurance premiums", "Transfer from the fund");
            case "Spending" -> List.of("Healthcare", "Education", "Pensions", "Interest on the city's paper", "Land bought",
                    "Mortgage insurance claims", "Food assistance", "Research");
            default -> List.of();
        };
    }

    /** The screen on the page `page` names, as a chip would put it (the next draw shows it). */
    public void governmentOpen(String page) {
        ui.governmentScreen.govPage = page;
    }

    /** A fold ("details" or a bridge column's "N more"), by its key, opened or closed, as a click on it would. */
    public void governmentFold(String key, boolean open) {
        fold(ui.governmentScreen.open, key, open);
    }

    /** A line of Revenue or Spending opened or closed into who pays, by its name, as a click on its row would. */
    public void governmentLine(String page, String line, boolean open) {
        fold(ui.governmentScreen.open, GovernmentScreen.lineKey(page, line), open);
    }

    /** A chip of the Government tab picked, as a click on it would: the page, at its top (GovernmentScreen.open, no line). */
    public void governmentPick(String page) {
        ui.governmentScreen.open(page, null);
    }

    /** A door of the tab used, as its click would: the page opened with `line` opened and scrolled to (a budget line's name, or the Overview's BRIDGE or BALANCE). */
    public void governmentDoor(String page, String line) {
        ui.governmentScreen.open(page, line);
    }

    /** The Government tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showGovernment() {
        ensureWindow();
        ui.governmentScreen.showGovernmentMenu();
    }

    /** The Government tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetGovernment() {
        ui.governmentScreen.forget();
    }

    /* =====================================================================
       UX20 (H-K2): SECTORS' THE ECONOMY, and the hands that hold the redone Government pages and The economy through a month
       ===================================================================== */

    /**
     * Sectors' The economy (UX20: it was Government's Output) as a Page, as the first chip of the Sectors row puts it: no business open, drawn from the
     * Sectors screen's pool in the panel's form ("panel/economy") or Wide's ("economy") by the form the bench is in. The screen's flag is set for each
     * draw, kept or built new, and put back after it, so no other Page of the Sectors tab (the list, a business) is drawn as The economy by a flag left on.
     */
    public Page economy(String name) {
        SectorScreen s = ui.sectorScreen;
        return new Page(name, "showSectorMenu", () -> s.pool, pool -> {
            s.openSector = null;
            s.economy = true;
            try {
                return timed(pool, s::drawPage);
            } finally {
                s.economy = false;
            }
        }, () -> {
            s.forget();
            s.openSector = null;
        });
    }

    /** The economy shown through Sectors' real show path, with the Page adapter's temporary selection. */
    public void showEconomy() {
        SectorScreen s = ui.sectorScreen;
        s.openSector = null;
        s.economy = true;
        try {
            showSectors();
        } finally {
            s.economy = false;
        }
    }

    /** Every fold the three Government pages hold: governmentFolds() and the Overview's "the bridge, line by line" ("bridge lines"), which it leaves out. */
    public static List<String> governmentAllFolds() {
        List<String> out = new ArrayList<>(governmentFolds());
        out.add("bridge lines");
        return out;
    }

    /** The scroller of the page on show, whichever screen drew it (servicesScroller() reads the window's page, not Services'): Government's, Sectors' The economy, either form. */
    public ScrollPane shownScroller() {
        return servicesScroller();
    }

    /** The parts of the page on show, by name and in the page's order (servicesParts() reads the window's page, not Services'): what a card or group is called by its first words. */
    public java.util.Map<String, Node> shownParts() {
        return servicesParts();
    }

    /** The time charts on the page on show (the rolling year of The economy, wide only), in the page's order. */
    public List<Node> shownCharts() {
        List<Node> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof TimeChart) out.add(n);
        });
        return out;
    }

    /** The Overview's flow looked at from fit (the camera is the screen's, held by a month; a page's first look starts there). */
    public void governmentFlowFit() {
        ui.governmentScreen.flowCamera.fit();
    }

    /* =====================================================================
       POLICY AND ZONING (KP6, slice C): the hub and every page of the five areas, kept and built new, the hands on what reshapes them (an
       area and page picked, a fold or a line opened, a zone's page, a change staged), the controls on them and the real show method
       ===================================================================== */

    /** The Policy tab on its hub: nothing opened, nothing staged. */
    public Page policy() {
        return policy("the Policy hub", null, null);
    }

    /**
     * The Policy tab as a Page, as the screen draws it from its pool (the hub when `area` is null, else the area and the page `page`
     * names, or the area's first page when `page` is null; a zone's page of Zoning is "zone:" and its sector's key): it opens with
     * nothing folded open and nothing staged. Zoning's pages are drawn from the same pool.
     */
    public Page policy(String name, String area, String page) {
        return policy(name, area, page, new String[0]);
    }

    /** The line Taxes keeps open while the together row's card is open under it (PolicyScreen.TOGETHER, TXS1; it replaced the Unlink door's line): policy(...)'s `open`. */
    public static final String TAXES_TOGETHER = PolicyScreen.TOGETHER;

    /** ...with the lines `open` opened after it (a fold, or Taxes' "taxes:together", which draws the together card under its row). */
    public Page policy(String name, String area, String page, String[] open) {
        PolicyScreen s = ui.policyScreen;
        return new Page(name, "showPolicyMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.openLines.clear();
            s.dropProposal();
            policyOpen(area, page);
            for (String line : open) s.openLines.add(line);
        });
    }

    /** Every fixed page of the five areas as {area, page}, in the tabs' order, then those of the old doors (Money's one: Zoning left for the land office with UX21, see landZoning()). */
    public static List<String[]> policyPages() {
        List<String[]> out = new ArrayList<>();
        for (String area : PolicyScreen.AREAS) {
            for (String page : PolicyScreen.pagesOf(area)) out.add(new String[]{area, page});
        }
        for (String area : PolicyScreen.OLD_DOORS) {
            for (String page : PolicyScreen.pagesOf(area)) out.add(new String[]{area, page});
        }
        return out;
    }

    /** The area and page an old door's names stand for now (PolicyScreen.homeOf): Research's Funding is Research's one page. */
    public static String[] policyHomeOf(String area, String page) {
        return PolicyScreen.homeOf(area, page);
    }

    /** The page of the zone of a sector, as the area's tabs name it. */
    public static String policyZonePage(String sector) {
        return ZoningScreen.zonePage(sector);
    }

    /** Every sector's key, in the registry's order: each has a zone's page, zoned or not. */
    public static List<String> policySectors() {
        return List.of(ham.citybuildersim.Sectors.KEYS);
    }

    /** Policy on an area and page (`area` null: the hub), as a door or a tab would put it; the staged set dropped (the next draw shows it). */
    public void policyOpen(String area, String page) {
        PolicyScreen s = ui.policyScreen;
        s.policyArea = area;
        s.policyPage = area == null ? PolicyScreen.POLICY_HOME : page == null ? PolicyScreen.pagesOf(area)[0] : page;
        s.dropProposal();
    }

    /** A door of the tab pressed (PolicyScreen.open): the area and page at their top, through the real show method. */
    public void policyPick(String area, String page) {
        ensureWindow();
        ui.currentScreen = "showPolicyMenu";
        ui.policyScreen.open(area, page);
    }

    /** The hub's door pressed (PolicyScreen.openHub). */
    public void policyPickHub() {
        ensureWindow();
        ui.currentScreen = "showPolicyMenu";
        ui.policyScreen.openHub();
    }

    /** A fold, a payer's own dial, a course's own price or the folded zero payers (by its key) opened or closed, as a click on it would. */
    public void policyLine(String key, boolean open) {
        fold(ui.policyScreen.openLines, key, open);
    }

    /** The keys of the lines open now: what a page's folds hold. */
    public java.util.Set<String> policyLines() {
        return new java.util.TreeSet<>(ui.policyScreen.openLines);
    }

    /** A change staged under a lever's key, as a release on its dial stages it (the next draw shows it). */
    public void policyStage(String key, double value) {
        ui.policyScreen.stage(key, value);
    }

    /** A staged change taken back, as the tray's × does. */
    public void policyUnstage(String key) {
        ui.policyScreen.unstage(key);
    }

    /** Everything staged dropped, as "Discard" or "Leave it as it is" does. */
    public void policyDrop() {
        ui.policyScreen.dropProposal();
    }

    /** What is staged now, by key, in the order it was staged. */
    public java.util.Map<String, Double> policyStaged() {
        return new java.util.LinkedHashMap<>(ui.policyScreen.policyStaged);
    }

    /** The keys of the dials the page on show has registered, in the order drawn: what the tray can name and apply. */
    public List<String> policyLevers() {
        return new ArrayList<>(ui.policyScreen.policyLevers.keySet());
    }

    /** The tray under the page, or null with nothing staged to show: the page's third top node. */
    public Node policyTray() {
        List<Node> top = column.getChildren();
        return top.size() > 2 ? top.get(2) : null;
    }

    /** Every slider on the page, in the page's order (the dials': the first is the first card's). */
    public List<javafx.scene.control.Slider> policySliders() {
        List<javafx.scene.control.Slider> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof javafx.scene.control.Slider s) out.add(s);
        });
        return out;
    }

    /** The slider of a research lever's line (a field's grant or prize, by the key it is staged under: researchGrantKey, researchPrizeKey), or null where the page draws none. */
    public javafx.scene.control.Slider researchSlider(String leverKey) {
        javafx.scene.control.Slider[] found = {null};
        each(column, n -> {
            if (found[0] == null && leverKey.equals(n.getProperties().get(ResearchScreen.LEVER_OF))) found[0] = find(n, javafx.scene.control.Slider.class, s -> true);
        });
        return found[0];
    }

    /** The research lever lines the page draws (a field's grant and prize), by the key each is staged under, in the order drawn: a field has them only where a problem is in reach or one is set. */
    public List<String> researchLeverLines() {
        List<String> out = new ArrayList<>();
        each(column, n -> {
            if (n.getProperties().get(ResearchScreen.LEVER_OF) instanceof String key) out.add(key);
        });
        return out;
    }

    /** How many "→" arrows the page shows: one a dial card's effect that has moved, so a card drawn at its thumb shows its after. */
    public int policyArrows() {
        int[] n = {0};
        each(column, node -> {
            if (node instanceof Label l && "→".equals(l.getText())) n[0]++;
        });
        return n[0];
    }

    /** The clickable hub cards and tax rows whose hover style must survive the next draw. */
    public List<Node> policyDoors() {
        List<Node> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof VBox v && v.getOnMouseClicked() != null && v.getStyle().contains("-fx-cursor: hand") && v.getStyle().contains("-fx-background-radius: 8")) out.add(v);
            if (n instanceof HBox && n.getOnMouseClicked() != null && n.getProperties().containsKey(PolicyScreen.TAX_ROW_OF)) out.add(n);
        });
        return out;
    }

    /** The payer's visible estimate and a held slider in page order (TXS2). */
    public List<Node> estimateAndDial(String payer, Node held) {
        List<Node> order = new ArrayList<>();
        each(column, n -> {
            if (n == held || payer.equals(n.getProperties().get("policy.estimate")) && n instanceof VBox v && !v.getChildren().isEmpty()) order.add(n);
        });
        return order;
    }

    /** What HOW STRICT's line says for a thumb at a place on the dial (KP2b): the words under the dial at that step, as the screen's own function makes them. */
    public static String strictLine(Game g, double thumb) {
        return PolicyScreen.strictWords(ham.citybuildersim.PolicyPreview.ruleAt(g, PolicyScreen.strictAt(thumb)));
    }

    /** Whether a label on the page says exactly these words (KP2b). */
    public boolean pageSays(String words) {
        return find(column, Label.class, l -> words.equals(l.getText())) != null;
    }

    /** The key a zone's tax dial stages under, as Policy's Taxes rows have it: the same dial, the sector's own offset (KP2b). */
    public static String policyZoneTaxKey(ham.citybuildersim.Zoning.Tax tax, String sector) {
        return ZoningScreen.taxKey(tax, sector);
    }

    /** A sector zoned through the model (a share of the dry ground, at the going price), as the zone's page applies it; false while zoning is shut. */
    public boolean policyZone(String sector, double share) {
        ui.game.setZone(sector, ham.citybuildersim.Zoning.Size.SHARE, share, ham.citybuildersim.Zoning.MAX_PRICE_SHARE);
        return ui.game.getZoning().zone(sector) != null;
    }

    /** A zone taken off through the model. */
    public void policyUnzone(String sector) {
        ui.game.removeZone(sector);
    }

    /** The sectors with a zone now. */
    public List<String> policyZoned() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.Zoning.Zone z : ui.game.getZoning().zones()) out.add(z.sector());
        return out;
    }

    /** The Policy tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showPolicy() {
        ensureWindow();
        ui.policyScreen.showPolicyMenu();
    }

    /** The Policy tab forgotten, as another city opened would leave it: nothing kept. */
    public void forgetPolicy() {
        ui.policyScreen.forget();
    }

    /* =====================================================================
       THE RESEARCH AREA AND CITY HISTORY'S FLAGS (R5, slice B1): the pure helpers the Found page and the History flags are made of, reached
       from the harness (the screens are package-private)
       ===================================================================== */

    /* ----- the Overview, Funding and the schools' lines (R3b, slice B) ----- */

    /** The key a field's grant is staged under on Policy > Research > Funding. */
    public static String researchGrantKey(ham.citybuildersim.ResearchCatalog.Field f) {
        return ResearchScreen.grantKey(f);
    }

    /** ...and its prize. */
    public static String researchPrizeKey(ham.citybuildersim.ResearchCatalog.Field f) {
        return ResearchScreen.prizeKey(f);
    }

    /** What a kind of school's card says of the research posts it carries (ResearchScreen.postsWords()), or null for none. */
    public static String researchPostsWords(List<ham.citybuildersim.ResearchView.SchoolPosts> posts) {
        return ResearchScreen.postsWords(posts);
    }

    /** What a field's head says of its finds under its schools (ResearchScreen.findsWords()): "2 found here, 8 from abroad". */
    public static String researchFindsWords(ham.citybuildersim.ResearchView.FieldReach r) {
        return ResearchScreen.findsWords(r);
    }

    /** Whether the page draws a field's prize and grant lines (ResearchScreen.drawsLevers()): a problem in reach, or a lever set. */
    public static boolean researchDrawsLevers(ham.citybuildersim.ResearchView.FieldReach r, ham.citybuildersim.ResearchView.Funding fu) {
        return ResearchScreen.drawsLevers(r, fu);
    }

    /** The line under a field's grant dial where a school hosts the field (ResearchScreen.grantSub()). */
    public static String researchGrantSub(ham.citybuildersim.ResearchView.Funding fu) {
        return ResearchScreen.grantSub(fu);
    }

    /** The line under a field's prize dial where no lab's threshold is marked on it (ResearchScreen.prizeSub()). */
    public static String researchPrizeSub(ham.citybuildersim.ResearchView.Funding fu, boolean researching) {
        return ResearchScreen.prizeSub(fu, researching);
    }

    /** The sentence a Funding card ends in for this read of the field (ResearchScreen.sayWords()). */
    public static String researchSay(ham.citybuildersim.ResearchView.Card card) {
        return ResearchScreen.sayWords(card);
    }

    /** A door card of the page (policyDoors()) that has a label with these words, clicked as a press on it would: false if there is none. */
    public boolean policyDoorClick(String title) {
        for (Node door : policyDoors()) {
            if (find(door, Label.class, l -> title.equals(l.getText())) != null && door.getOnMouseClicked() != null) {
                FrameBench.click(door);
                return true;
            }
        }
        return false;
    }

    /** Where Policy is: the area and page the screen has open, "Research/Overview" (the hub: "/"). */
    public String policyWhere() {
        PolicyScreen s = ui.policyScreen;
        return (s.policyArea == null ? "" : s.policyArea) + "/" + (s.policyArea == null ? "" : s.policyPage);
    }

    /** Everything staged applied through the tray's own path (PolicyScreen.applyStaged()), as Apply does; the next draw shows it. */
    public void policyApplyStaged() {
        ui.policyScreen.applyStaged();
    }

    /** The tray's chips as the tray words them ("Engineering grant $1.2M → $1.4M"), in the order staged. */
    public List<String> policyTrayWords() {
        List<String> out = new ArrayList<>();
        for (PolicyScreen.TrayItem item : ui.policyScreen.trayItems()) out.add(item.words());
        return out;
    }

    /** The names of the lines of the Government tab's Spending list, in order (GovernmentScreen.spendingNames()). */
    public static List<String> governmentSpendingNames() {
        return GovernmentScreen.spendingNames();
    }

    /** The amounts of those lines in this month's accounts, in the same order (GovernmentScreen.spendingAmounts()). */
    public List<Double> governmentSpendingAmounts() {
        return ui.governmentScreen.spendingAmounts(ui.game.getEconomyManager().getNationalAccounts());
    }

    /** Where a budget line of the Government tab is decided on Policy, {area, page}, or null (GovernmentScreen.policyPlace()). */
    public static String[] governmentPlace(String line) {
        return GovernmentScreen.policyPlace(line);
    }

    /** How high each dot of a timeline row stands (ResearchScreen.levels()) for the months given, at the width a plot is given: the dot and its gap are the screen's. */
    public static int[] researchLevels(int[] months, int first, int last, double plotWidth) {
        return ResearchScreen.levels(months, first, last, plotWidth, ResearchScreen.DOT + ResearchScreen.DOT_GAP);
    }

    /** What two dots must be apart not to stack, in pixels (the dot and its gap). */
    public static double researchSlot() {
        return ResearchScreen.DOT + ResearchScreen.DOT_GAP;
    }

    /** The months the timeline's year ticks stand at (ResearchScreen.yearTicks()), and the least width between two of them. */
    public static int[] researchTicks(int first, int last, double plotWidth) {
        return ResearchScreen.yearTicks(first, last, plotWidth);
    }

    /** The least width between two year ticks of the timeline, in pixels. */
    public static double researchTickRoom() {
        return ResearchScreen.TICK_ROOM;
    }

    /** Where a month stands across a plot (ResearchScreen.xOf()). */
    public static double researchX(int month, int first, int last, double plotWidth) {
        return ResearchScreen.xOf(month, first, last, plotWidth);
    }

    /** Every dot of the Found page's timeline, in the order drawn: {its left, top, width and height in its pane, then the pane's width and height}. */
    public List<double[]> researchDots() {
        List<double[]> out = new ArrayList<>();
        each(column, n -> {
            if (!(n instanceof ResearchScreen.Timeline t)) return;
            for (Node d : t.dots()) {
                Bounds b = d.getBoundsInParent();
                out.add(new double[]{b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight(), t.getWidth(), t.getHeight()});
            }
        });
        return out;
    }

    /** A flag's head counts, decisions and discoveries apart (TimeChart.flagCounts()). */
    public static String flagCounts(int decisions, int discoveries) {
        return TimeChart.flagCounts(decisions, discoveries);
    }

    /** The colour a flag of this kind is drawn in (TimeChart.flagColour()). */
    public static String flagColour(String kind) {
        return TimeChart.flagColour(kind);
    }

    /** The decisions of a window of flags, newest first, a discovery's left out (HistoryScreen.decisionsInView()). */
    public static List<ham.citybuildersim.DecisionLog.Entry> decisionsInView(List<ham.citybuildersim.ChartModel.Flag> flags, int from, int to) {
        return HistoryScreen.decisionsInView(flags, from, to);
    }

    /** How many decisions a flag holds, its discoveries left out (HistoryScreen.decisionsIn()). */
    public static int decisionsIn(ham.citybuildersim.ChartModel.Flag flag) {
        return HistoryScreen.decisionsIn(flag);
    }

    /* =====================================================================
       THE HANDS THE KP6 HARNESS ADDS (KP6, slice D): what Trade counts up, and the width of its charts
       ===================================================================== */

    /** The head word of a limit cell (Pieces.limitCell): its first child's words, whether that is a label or a row that starts with one. */
    private static String headOf(VBox cell) {
        if (cell.getChildren().isEmpty()) return "";
        Node first = cell.getChildren().get(0);
        if (first instanceof Label l) return l.getText() == null ? "" : l.getText();
        if (first instanceof HBox row && !row.getChildren().isEmpty() && row.getChildren().get(0) instanceof Label l) return l.getText() == null ? "" : l.getText();
        return "";
    }

    /** The two figures of Trade's strip that count up from last month's when a month lands: SOLD ABROAD's and BOUGHT ABROAD's, in that order (empty when the page has no such cells). */
    public List<Label> tradeFigures() {
        List<Label> out = new ArrayList<>();
        for (String head : List.of("SOLD ABROAD", "BOUGHT ABROAD")) {
            VBox cell = find(column, VBox.class, v -> v.getChildren().size() > 1 && v.getChildren().get(1) instanceof Label && headOf(v).startsWith(head));
            if (cell != null) out.add((Label) cell.getChildren().get(1));
        }
        return out;
    }

    /**
     * The words the strip's two counted figures read, from the model as the screen reads them (TradeScreen.countFrom): {SOLD ABROAD, BOUGHT ABROAD},
     * each {last month's, this month's}; last month's is null while History holds fewer than two points.
     */
    public String[][] tradeWords() {
        ham.citybuildersim.ForeignAccounts fx = ui.game.getForeignAccounts();
        ham.citybuildersim.HistorySave h = ui.game.getHistorySave();
        String[][] out = new String[2][];
        String[] series = {"exportsAbroad", "importsAbroad"};
        double[] now = {fx.getExports(), fx.tradeImports()};
        for (int i = 0; i < 2; i++) {
            double[] s = h.aligned(series[i]);
            String before = s.length < 2 || !Double.isFinite(s[s.length - 2]) ? null : ui.tradeScreen.d(s[s.length - 2]);
            out[i] = new String[]{before, ui.tradeScreen.d(now[i])};
        }
        return out;
    }

    /** The mirror-row pictures on the page (the bars of what the city bought and sold abroad), in the page's order: the ones that grow out of their axis when a month lands. */
    public List<Pieces.MirrorRows> tradeBars() {
        List<Pieces.MirrorRows> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof Pieces.MirrorRows m) out.add(m);
        });
        return out;
    }

    /** Every tooltip on the page by the node that carries it, by identity: Kept.tip keeps a node's own tooltip from draw to draw, Tooltip.install on a draw's node makes a new one each time. */
    public java.util.Map<Node, Tooltip> tooltips() {
        java.util.Map<Node, Tooltip> out = new java.util.IdentityHashMap<>();
        each(column, n -> {
            Tooltip t = Kept.tipOf(n);
            if (t != null) out.put(n, t);
        });
        return out;
    }

    /** Every node on the page, by identity. */
    public java.util.Set<Node> nodesOnPage() {
        java.util.Set<Node> out = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        each(column, out::add);
        return out;
    }

    /** The keys of a tax's payers that show a row with a dial of their own (a payer's fold is "payer:" and its key), in the ranking's order: the first is the row at the top. */
    public List<String> policyPayers(String tax) {
        List<String> out = new ArrayList<>();
        for (PolicyScreen.Payer p : ui.policyScreen.payersOf(tax, ui.game.getEconomyManager().getTaxPolicy())) {
            if (p.lever() != null && !PolicyScreen.paidNothing(p)) out.add(p.key());
        }
        return out;
    }

    /** What WHO GOES WITHOUT (Pieces.whoGoesWithout) says now: {its figure's words, whether the door to the shops is "drawn" or "not drawn"}. */
    public String[] hunger() {
        Pieces.Hunger h = Pieces.hunger(ui.game);
        return new String[]{h.figure(), h.shortLarger() ? "drawn" : "not drawn"};
    }

    /** Every time chart on the page with the width of the box it sits in: {the chart's width, the box's width}, in the page's order. */
    public List<double[]> chartWidths() {
        List<double[]> out = new ArrayList<>();
        each(column, n -> {
            if (n instanceof TimeChart c) out.add(new double[]{c.getWidth(), c.getParent() instanceof Region box ? box.getWidth() : Double.NaN});
        });
        return out;
    }

    /* =====================================================================
       THE CLOCK ON EVERY RAIL SCREEN (KP7, slice D): the window's count of screens rebuilt in place, what the clock does after
       a month lands, the condition that moves the count, and the show hands of the two rail tabs the bench had none for
       ===================================================================== */

    /** How many draws rebuilt the screen on show in place - the same screen drawn again with its page emptied - since the window was made (UserInterface.rebuiltInPlace). */
    public int rebuiltInPlace() {
        return ui.rebuiltInPlace;
    }

    /** What the clock does after a month lands: the screen on show drawn again by its own redraw (UserInterface.redraw(), the call the clock's drawPaced() makes). */
    public void clockRedraw() {
        ui.redraw();
    }

    /** The name the screen on show gives the window: the one its show method passes to clearMenu() or keepMenu(). */
    public String screenShowing() {
        return ui.currentScreen;
    }

    /**
     * The condition that moves rebuiltInPlace, caused: a page drawn the old way (clearMenu() and a page put in the menu column) twice
     * under one name, then People shown through its real show method, an arrival from that name. {the moves the two old-way draws
     * made together - one, the second being the rebuild and the first an arrival - and the moves the arrival made - none}.
     */
    public int[] rebuildProbe() {
        ensureWindow();
        int start = ui.rebuiltInPlace;
        for (int i = 0; i < 2; i++) {
            ui.clearMenu("keptcheck-probe", () -> { });
            ui.rootMenu.getChildren().add(new Label("a page drawn the old way"));
        }
        int pair = ui.rebuiltInPlace - start;
        ui.peopleScreen.showPopulationInfoMenu();
        return new int[]{pair, ui.rebuiltInPlace - start - pair};
    }

    /** The pool of the screen on show, by the name it gives the window, or null for a screen this does not know (a page drawn the old way, a menu). */
    private Kept.Pool poolOnShow() {
        return switch (ui.currentScreen) {
            case "handleAllBuildingMenus" -> ui.buildScreen.pool;
            case ConstructionScreen.SCREEN -> ui.constructionScreen.pool;
            case "showLandMenu" -> ui.landScreen.pool;
            case "showPopulationInfoMenu" -> ui.peopleScreen.pool;
            case "showServicesStatsMenu" -> ui.servicesScreen.pool;
            case "showInfrastructureMenu" -> ui.infrastructureScreen.pool;
            case "showSectorMenu" -> ui.sectorScreen.pool;
            case "showGovernmentMenu" -> ui.governmentScreen.pool;
            case "showFinanceMenu" -> ui.financesScreen.pool;
            case "showBankMenu" -> ui.bankScreen.pool;
            case "showForeignMenu" -> ui.tradeScreen.pool;
            case "showPolicyMenu" -> ui.policyScreen.pool;
            case "showHistoryMenu" -> ui.historyScreen.pool;
            case "showHouseholdMenu" -> ui.peopleScreen.moneyPool;
            case "showRankingsMenu" -> ui.rankingsScreen.pool;
            default -> null;
        };
    }

    /**
     * The nodes the last kept draw of the screen on show made new and handed back: {made, kept}, or null where the screen on show draws
     * through no pool this knows. After the clock's redraw, kept above nought is the proof that the redraw ran the screen's page over its own nodes.
     */
    public int[] drawnOnShow() {
        Kept.Pool pool = poolOnShow();
        return pool == null ? null : new int[]{pool.lastMade(), pool.lastKept()};
    }

    /** The land office shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showLand() {
        ensureWindow();
        ui.landScreen.showLandMenu();
    }

    /** The Services tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showServices() {
        ensureWindow();
        ui.servicesScreen.showServicesStatsMenu();
    }

    /** The page `p` under a name of the harness's own, with `more` run after its home as well: the harness's state on top of what the page opens on (a cell open, the measures column unfolded). */
    public Page withHome(Page p, String name, Runnable more) {
        return new Page(name, p.screen, p.pool, p.draw, () -> {
            p.home.run();
            more.run();
        });
    }

    /**
     * The pointer put over the node `target` finds, the page drawn kept again (`redraw`), and the node looked at; then the pointer taken off
     * and the page drawn again (the same as hoverKept(), for a node the kinds there do not name). Null when each time the node was the same
     * node, in the look its own handler gives, and the two looks differ; else what differed. ABSENT when the page has no such node.
     */
    private String hoverLook(java.util.function.Supplier<Node> target, Runnable redraw) throws Exception {
        Node n = target.get();
        if (n == null) return ABSENT;
        hover(n, true);
        redraw.run();
        passes();
        if (target.get() != n) return "the node under the pointer was handed away or made new by the redraw";
        String over = n.getStyle();
        n.getOnMouseEntered().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_ENTERED, 5, 5, javafx.scene.input.MouseButton.NONE, 0));
        if (!java.util.Objects.equals(over, n.getStyle())) return "under the pointer the draw left " + clip(over) + " where its own mouse-entered sets " + clip(n.getStyle());
        hover(n, false);
        redraw.run();
        passes();
        if (target.get() != n) return "the node the pointer left was handed away or made new by the redraw";
        String rest = n.getStyle();
        n.getOnMouseExited().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_EXITED, 5, 5, javafx.scene.input.MouseButton.NONE, 0));
        if (!java.util.Objects.equals(rest, n.getStyle())) return "off the pointer the draw left " + clip(rest) + " where its own mouse-exited sets " + clip(n.getStyle());
        if (java.util.Objects.equals(over, rest)) return "the hover changes nothing in the node's style, so there is no look to keep";
        return null;
    }

    /**
     * The page's canvases as one picture, in the order the page holds them, one under another ({width, height, then the pixels},
     * KeptCheck.alike()'s form; the empty part of a narrower canvas's row is nought): what no signature reads - the Rankings
     * table's tiles and its rank line. A canvas is a few hundred pixels tall where the page is thousands, so this can be taken at
     * every choice; a snapshot of the whole page at each of the Rankings tab's choices wore out the renderer's texture pool on its
     * long list, and every snapshot after it failed (a NullPointerException in D3DTexture on the render thread, the run of 2026-11-06).
     */
    public int[] canvasPixels() {
        List<javafx.scene.canvas.Canvas> found = new ArrayList<>();
        each(column, n -> {
            if (n instanceof javafx.scene.canvas.Canvas c && c.isVisible() && c.getWidth() >= 1 && c.getHeight() >= 1) found.add(c);
        });
        List<int[]> shots = new ArrayList<>();
        int w = 0, h = 0;
        for (javafx.scene.canvas.Canvas c : found) {
            WritableImage img = c.snapshot(null, null);
            int cw = (int) img.getWidth(), ch = (int) img.getHeight();
            int[] px = new int[cw * ch];
            img.getPixelReader().getPixels(0, 0, cw, ch, PixelFormat.getIntArgbInstance(), px, 0, cw);
            shots.add(new int[]{cw, ch});
            shots.add(px);
            w = Math.max(w, cw);
            h += ch;
        }
        int[] out = new int[2 + w * h];
        out[0] = w;
        out[1] = h;
        int row = 0;
        for (int i = 0; i < shots.size(); i += 2) {
            int cw = shots.get(i)[0], ch = shots.get(i)[1];
            int[] px = shots.get(i + 1);
            for (int y = 0; y < ch; y++) System.arraycopy(px, y * cw, out, 2 + (row + y) * w, cw);
            row += ch;
        }
        return out;
    }

    /** The first measure line on the Rankings tab's measures column that is not the one shown (the shown one is lit and has no hover): an HBox with a mouse-entered and a mouse-exited. */
    private Node rankingsLine() {
        return find(column, HBox.class, h -> h.getOnMouseEntered() != null && h.getOnMouseExited() != null && h.getOnMouseClicked() != null
                && h.getStyle() != null && h.getStyle().contains("-fx-padding: 3 4 3 8; -fx-cursor: hand;"));
    }

    /** The Rankings tab's measure line under the pointer: hoverKept()'s test, on the first line that is not lit (see hoverLook()). ABSENT when the page has none. */
    public String hoverRankingsLine(Runnable redraw) throws Exception {
        return hoverLook(this::rankingsLine, redraw);
    }

    /** The table's picture (the rows are painted on canvases, with one region under them for the row the pointer is over), or null. */
    private Pane rankingsRows() {
        return find(column, Pane.class, p -> "RowsPicture".equals(p.getClass().getSimpleName()));
    }

    /**
     * The pointer moved over the first row of the Rankings table that lights under it, the page drawn kept again (`redraw`): the picture is the
     * same node and the same row is lit, with no mouse-moved sent (a pointer that has not moved sends none); then the pointer gone with no
     * mouse-exited (a page torn down swallows the exits) and the page drawn again: no row is lit. Null when so; else what differed. ABSENT
     * when the page has no table.
     */
    public String hoverRankingsRows(Runnable redraw) throws Exception {
        Pane rows = rankingsRows();
        if (rows == null) return ABSENT;
        Region lit = find(rows, Region.class, r -> r != rows && r.isMouseTransparent() && !r.isManaged());
        if (lit == null) return "the table's picture has no region for the lit row";
        hover(rows, true);
        double at = -1;
        int count = (int) Math.round(rows.getPrefHeight() / RankingsScreen.ROW_H);
        for (int i = 0; i < count && at < 0; i++) {
            double y = (i + .5) * RankingsScreen.ROW_H;
            fireMouse(rows, javafx.scene.input.MouseEvent.MOUSE_MOVED, 40, y, javafx.scene.input.MouseButton.NONE, 0);
            if (lit.isVisible()) at = lit.getLayoutY();
        }
        if (at < 0) {
            hover(rows, false);
            return "no row of the table lights under the pointer in this city (" + count + " rows), so there is no look to keep";
        }
        redraw.run();
        passes();
        if (rankingsRows() != rows) return "the table's picture under the pointer was handed away or made new by the redraw";
        if (!lit.isVisible()) return "under a still pointer the draw left the row unlit";
        if (lit.getLayoutY() != at) return "under a still pointer the draw lit the row at " + lit.getLayoutY() + " where the pointer is, at " + at;
        hover(rows, false);
        redraw.run();
        passes();
        if (rankingsRows() != rows) return "the table's picture the pointer left was handed away or made new by the redraw";
        if (lit.isVisible()) return "the pointer gone, the draw left a row lit";
        return null;
    }

    /**
     * The table's picture drawn kept once more, the city unchanged (KP2b): how many times its cursor was written by the draw, and the cursor after
     * it. A cursor set by code is reset by Kept when a node is handed back and set again by the draw, a change at each; one in the picture's style
     * is the style's, which Kept leaves alone. Null when the draw wrote it none and it is the hand; else what differed. ABSENT without a table.
     */
    public String rankingsRowsCursor(Runnable redraw) throws Exception {
        Pane rows = rankingsRows();
        if (rows == null) return ABSENT;
        passes();
        if (rows.getCursor() != javafx.scene.Cursor.HAND) return "the table's picture has not the hand before the draw (" + rows.getCursor() + ")";
        int[] writes = {0};
        javafx.beans.InvalidationListener on = o -> {
            writes[0]++;
            rows.getCursor();
        };
        rows.cursorProperty().addListener(on);
        try {
            redraw.run();
        } finally {
            rows.cursorProperty().removeListener(on);
        }
        passes();
        if (rankingsRows() != rows) return "the table's picture was handed away or made new by the redraw";
        if (writes[0] != 0) return "the draw wrote the table's cursor " + writes[0] + " times";
        if (rows.getCursor() != javafx.scene.Cursor.HAND) return "after the draw the table's cursor is " + rows.getCursor() + ", not the hand";
        return null;
    }

    /** The scroller the table's picture sits in, or null. */
    private ScrollPane rankingsScroller(Pane rows) {
        for (Node n = rows; n != null; n = n.getParent()) if (n instanceof ScrollPane s) return s;
        return null;
    }

    /**
     * The pointer over a row of the Rankings table while the page scrolls under it (KP2b): a wheel scrolls the page, the rows move under the
     * pointer, and JavaFX sends the table no mouse-moved (it re-picks at a pulse and sends entered and exited to what changed). Each row is tried
     * first for whether the band lights under a pointer on it (the city's own and the open row are raised already, a gap is no row); then the
     * pointer is put on a row that lights, a ScrollEvent is fired at the table's canvas (the scroller moves the page as a wheel does), and then the
     * page is drawn again as a month landing draws it: after each, the band is lit if the row now under the pointer lights, and on that row, and
     * not left on the row the pointer was over before the scroll. Null when so; else what differed. ABSENT without a table.
     */
    public String hoverRankingsScroll(Runnable redraw) throws Exception {
        Pane rows = rankingsRows();
        if (rows == null) return ABSENT;
        Region lit = find(rows, Region.class, r -> r != rows && r.isMouseTransparent() && !r.isManaged());
        if (lit == null) return "the table's picture has no region for the lit row";
        ScrollPane scroller = rankingsScroller(rows);
        javafx.scene.canvas.Canvas canvas = find(rows, javafx.scene.canvas.Canvas.class, c -> true);
        if (scroller == null || canvas == null) return "the table's picture has no scroller or no canvas to scroll through";
        passes();
        hover(rows, true);
        double vvalue = scroller.getVvalue();
        try {
            int count = (int) Math.round(rows.getPrefHeight() / RankingsScreen.ROW_H);
            boolean[] lights = new boolean[count];
            int first = -1;
            for (int i = 0; i < count; i++) {
                fireMouse(rows, javafx.scene.input.MouseEvent.MOUSE_MOVED, 40, rows.localToScene(0, (i + .5) * RankingsScreen.ROW_H).getY(),
                        javafx.scene.input.MouseButton.NONE, 0);
                lights[i] = lit.isVisible();
                if (lights[i] && first < 0) first = i;
            }
            if (first < 0) return "no row of the table lights under the pointer in this city (" + count + " rows), so there is no look to keep";
            // The pointer on that row, at its place in the scene (the synthetic event takes its coordinates as the scene's).
            double sceneY = rows.localToScene(0, (first + .5) * RankingsScreen.ROW_H).getY();
            fireMouse(rows, javafx.scene.input.MouseEvent.MOUSE_MOVED, 40, sceneY, javafx.scene.input.MouseButton.NONE, 0);
            double before = lit.getLayoutY();
            if (!lit.isVisible() || before != first * RankingsScreen.ROW_H) return "the fixture's premise failed: the pointer on row " + first + " did not light it";
            double top = rows.localToScene(0, 0).getY();
            // The wheel: a ScrollEvent through the canvas, bubbling to the scroller, which moves the page by the delta (down: the rows go up).
            double by = -4 * RankingsScreen.ROW_H;
            javafx.event.Event.fireEvent(canvas, new javafx.scene.input.ScrollEvent(javafx.scene.input.ScrollEvent.SCROLL, 40, sceneY, 40, sceneY,
                    false, false, false, false, true, false, 0, by, 0, by, javafx.scene.input.ScrollEvent.HorizontalTextScrollUnits.NONE, 0,
                    javafx.scene.input.ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
            passes();
            double moved = top - rows.localToScene(0, 0).getY();
            if (moved < 2 * RankingsScreen.ROW_H) return "the fixture's premise failed: the wheel moved the rows by " + moved + " pixels (it was " + -by + ")";
            String scrolled = bandNow(rows, lit, sceneY, lights, before);
            redraw.run();
            passes();
            if (rankingsRows() != rows) return "the table's picture was handed away or made new by the redraw";
            String landed = bandNow(rows, lit, sceneY, lights, before);
            if (scrolled == null && landed == null) return null;
            return (scrolled == null ? "" : "after the wheel, with no month landed: " + scrolled)
                    + (scrolled != null && landed != null ? "; " : "") + (landed == null ? "" : "a month landing after the wheel: " + landed);
        } finally {
            hover(rows, false);
            scroller.setVvalue(vvalue);
            redraw.run();
            passes();
        }
    }

    /** The band against the row under a pointer at this place in the scene: null when it is lit on that row (or not lit, where that row does not light), else the difference. */
    private static String bandNow(Pane rows, Region lit, double sceneY, boolean[] lights, double before) {
        int at = (int) Math.floor(rows.sceneToLocal(0, sceneY).getY() / RankingsScreen.ROW_H);
        boolean should = at >= 0 && at < lights.length && lights[at];
        if (!should) return lit.isVisible() ? "the band is on the row at " + lit.getLayoutY() + ", and the row under the pointer (" + at + ") does not light" : null;
        if (!lit.isVisible()) return "the band is not lit, and the row under the pointer (" + at + ") lights";
        if (lit.getLayoutY() == before && before != at * RankingsScreen.ROW_H) {
            return "the band stayed on the row the pointer was over before the scroll (at " + before + "; the pointer is on row " + at + ")";
        }
        return lit.getLayoutY() == at * RankingsScreen.ROW_H ? null : "the band is on the row at " + lit.getLayoutY() + ", the pointer is on row " + at;
    }

    /* =====================================================================
       THE RANKINGS TAB (KP7, slice B): the tab as it opens, kept and built new, the hands on what reshapes it (a board, the money, the
       prices and the conversion, Now / Your age, a measure, a filter and a view, a pin, a place's drawer), the read of the saved
       cities and the real show method
       ===================================================================== */

    /**
     * The Rankings tab as a Page, as the screen draws it from its pool: it opens on GDP and the full list, Real world 2025 in the real
     * US dollar, per year and at this month's rate, the first six measures pinned, nothing folded open and no drawer. The saved cities
     * the screen has read stay (they are the folder's, not the page's).
     */
    public Page rankings() {
        RankingsScreen s = ui.rankingsScreen;
        return new Page("the Rankings tab", "showRankingsMenu", () -> s.pool, pool -> timed(pool, s::drawPage), () -> {
            s.forget();
            s.settings = ham.citybuildersim.Rankings.Settings.OPENING;
            s.measure = RankingsScreen.OPENS_ON;
            s.aroundYou = false;
            s.filter = RankingsScreen.Filter.ALL;
            s.pinned.clear();
            s.pinned.addAll(RankingsScreen.PINNED_AT_FIRST);
            s.drawer = null;
            s.browseAll = false;
            s.atAge = false;
        });
    }

    /** The measures of the file, by their key, in the file's order: the ones the tab can show. */
    public static List<String> rankingsMeasures() {
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.WorldMeasures.Measure m : ham.citybuildersim.WorldMeasures.load().measures()) out.add(m.key());
        return out;
    }

    /** Whether the measure ranks on Real world 2025 against real places (false: only the player's cities rank on it). */
    public static boolean rankingsSourced(String key) {
        ham.citybuildersim.WorldMeasures.Measure m = ham.citybuildersim.WorldMeasures.load().measure(key);
        return m != null && m.sourced();
    }

    /** The boards, by name: Real world 2025 and Your world. */
    public static List<String> rankingsBoards() {
        return enumNames(ham.citybuildersim.Rankings.Board.values());
    }

    /** The moneys, by name: the city's, the game's US dollar and the real one. */
    public static List<String> rankingsMoneys() {
        return enumNames(ham.citybuildersim.Rankings.Money.values());
    }

    /** The prices, by name: per year and static. */
    public static List<String> rankingsPrices() {
        return enumNames(ham.citybuildersim.Rankings.Prices.values());
    }

    /** The conversions, by name: this month's rate, constant 2015 and PPP. */
    public static List<String> rankingsConverts() {
        return enumNames(ham.citybuildersim.Rankings.Convert.values());
    }

    /** The filters of the table, by name: All, Nations, Cities, Your size and Your cities. */
    public static List<String> rankingsFilters() {
        return enumNames(RankingsScreen.Filter.values());
    }

    private static List<String> enumNames(Enum<?>[] values) {
        List<String> out = new ArrayList<>();
        for (Enum<?> e : values) out.add(e.name());
        return out;
    }

    /** Whether the city has nations of its own, so that Your world is a board it can show (else the screen draws Real world 2025 in its place). */
    public boolean rankingsHasNations() {
        return ui.game.getNations() != null;
    }

    /** The measure shown, by its key, as a line on the measures column or a pinned rank on the card would show it. */
    public void rankingsMeasure(String key) {
        ui.rankingsScreen.measure = key;
    }

    /** The board picked, by name, as its chip would (the money, the prices and the conversion as they are). */
    public void rankingsBoard(String board) {
        RankingsScreen s = ui.rankingsScreen;
        s.settings = new ham.citybuildersim.Rankings.Settings(ham.citybuildersim.Rankings.Board.valueOf(board), s.settings.money(), s.settings.prices(), s.settings.convert());
    }

    /** The money picked, by name, as its chip would. */
    public void rankingsMoney(String money) {
        RankingsScreen s = ui.rankingsScreen;
        s.settings = new ham.citybuildersim.Rankings.Settings(s.settings.board(), ham.citybuildersim.Rankings.Money.valueOf(money), s.settings.prices(), s.settings.convert());
    }

    /** The prices picked, by name, as its chip would (they move only the saved cities' rows, and are locked in other cases). */
    public void rankingsPrice(String prices) {
        RankingsScreen s = ui.rankingsScreen;
        s.settings = new ham.citybuildersim.Rankings.Settings(s.settings.board(), s.settings.money(), ham.citybuildersim.Rankings.Prices.valueOf(prices), s.settings.convert());
    }

    /** The conversion picked, by name, as its chip would. */
    public void rankingsConvert(String convert) {
        RankingsScreen s = ui.rankingsScreen;
        s.settings = new ham.citybuildersim.Rankings.Settings(s.settings.board(), s.settings.money(), s.settings.prices(), ham.citybuildersim.Rankings.Convert.valueOf(convert));
    }

    /** The filter picked, by name, as its chip would. */
    public void rankingsFilter(String filter) {
        ui.rankingsScreen.filter = RankingsScreen.Filter.valueOf(filter);
    }

    /** Full list or Around you, as its chip would put it. */
    public void rankingsAround(boolean around) {
        ui.rankingsScreen.aroundYou = around;
    }

    /** Your cities at Now (false) or Your age (true), as its chip would put it. */
    public void rankingsAtAge(boolean atAge) {
        ui.rankingsScreen.atAge = atAge;
    }

    /** The measures column folded to the pinned and the group shown (false) or opened on every group (true), as "Browse all" would put it. */
    public void rankingsBrowseAll(boolean all) {
        ui.rankingsScreen.browseAll = all;
    }

    /** A measure pinned or unpinned, by its key, as the pin on its line would. */
    public void rankingsPin(String key, boolean on) {
        if (on) ui.rankingsScreen.pinned.add(key);
        else ui.rankingsScreen.pinned.remove(key);
    }

    /** A place's drawer opened, by its id (a nation's or a region's in the file, "city", or a saved city's "saved:" and its slot), as its row or a neighbour on the card would; null closes it. */
    public void rankingsDrawer(String place) {
        ui.rankingsScreen.drawer = place;
    }

    /** The ids a drawer can be opened on: the city, the file's first nation and first region, and the saved cities the screen has read. */
    public List<String> rankingsDrawers() {
        List<String> out = new ArrayList<>();
        out.add(ham.citybuildersim.Rankings.PLACE_CITY);
        ham.citybuildersim.WorldMeasures.Place nation = null, region = null;
        for (ham.citybuildersim.WorldMeasures.Place p : ham.citybuildersim.WorldMeasures.load().places()) {
            if (p.kind() == ham.citybuildersim.WorldMeasures.Kind.NATION && nation == null) nation = p;
            if (p.kind() != ham.citybuildersim.WorldMeasures.Kind.NATION && region == null) region = p;
        }
        if (nation != null) out.add(nation.id());
        if (region != null) out.add(region.id());
        ham.citybuildersim.SavedCities saved = ui.rankingsScreen.saved;
        if (saved != null) for (ham.citybuildersim.Rankings.Saved sv : saved.now(ham.citybuildersim.SavedCities.Played.NONE)) out.add(sv.id());
        return out;
    }

    /**
     * The city saved into slot 10 of the folder it plays in, so that the Your cities board has a row to read. Refused (false) for the player's own
     * save folder: only a scratch folder (GameFiles.scratch) is ever written, and only its slot 10.
     */
    public boolean rankingsSaveSlot10() {
        ham.citybuildersim.GameFiles files = ui.game.getGameFiles();
        if (files.getDirectory().equals(ham.citybuildersim.GameFiles.defaultDirectory())) return false;
        return ui.game.saveGame(10, "KP7 bench").ok;
    }

    /** A read of the saved cities started on the screen's worker, as an entry to the tab starts one: its answer comes back through the FX thread (see rankingsReadLanded()). */
    public void rankingsRead() {
        ui.rankingsScreen.readSaved();
    }

    /** Whether a read has landed: none is on the worker and the screen holds a snapshot. Asked from the FX thread, between sleeps of the caller's, never waited for on it. */
    public boolean rankingsReadLanded() {
        RankingsScreen s = ui.rankingsScreen;
        return !s.reading && s.saved != null;
    }

    /** What the screen's snapshot left off the board, by why (SavedCities.left()), or "no snapshot" before a read has landed (FB6, KS1-Saved's trace). */
    public String rankingsSavedLeft() {
        ham.citybuildersim.SavedCities saved = ui.rankingsScreen.saved;
        return saved == null ? "no snapshot" : String.valueOf(saved.left());
    }

    /** The read's state on the screen, for a read that has not landed: on the worker or not, and a snapshot held or none. */
    public String rankingsReadState() {
        RankingsScreen s = ui.rankingsScreen;
        return (s.reading ? "on the worker" : "not on the worker") + (s.saved == null ? ", no snapshot" : ", a snapshot held");
    }

    /** How many saved cities the screen's snapshot puts on the board (0 before the first read has landed). */
    public int rankingsSavedOnBoard() {
        ham.citybuildersim.SavedCities saved = ui.rankingsScreen.saved;
        return saved == null ? 0 : saved.now(ham.citybuildersim.SavedCities.Played.NONE).size();
    }

    /** The snapshot of the saved cities let go, as a tab not yet entered has it ("Your cities (reading...)" and no saved row). */
    public void rankingsUnread() {
        ui.rankingsScreen.saved = null;
    }

    /** The Rankings tab shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showRankings() {
        ensureWindow();
        ui.rankingsScreen.showRankingsMenu();
    }

    /** The Rankings tab forgotten, as another city opened would leave it: nothing kept, nothing just landed. */
    public void forgetRankings() {
        ui.rankingsScreen.forget();
    }

    /* =====================================================================
       HOUSEHOLD MONEY (KP7, slice A): People's second page, kept and built new, the hands on what reshapes it (the view, a cell of
       the grid opened by its key, the city's month's statement), the page laid out narrower than the books sit beside the grid at,
       and the real show method
       ===================================================================== */

    /** Household money as it opens: no cell open, the matrix on Left over, the open books on The flow, the city's month's statement folded. */
    public Page householdMoney() {
        return householdMoney("Household money");
    }

    /** ...under a name of the harness's own. */
    public Page householdMoney(String name) {
        PeopleScreen s = ui.peopleScreen;
        return new Page(name, "showHouseholdMenu", () -> s.moneyPool, pool -> timed(pool, s::drawHousehold), () -> {
            s.forget();
            s.openCell = "";
            s.revealOpened = false;
            s.detailsOpen.remove("statement");
            // UX20: the matrix on Left over, the open books on The flow, their camera at fit: the page as it opens.
            s.matrixView = PeopleScreen.LEFT_VIEW;
            s.statementView = false;
            s.booksCamera.fit();
            householdColumnWidth(0);
        });
    }

    /** The matrix's three views, in the switch's order: Left over, Net worth, Months of cover (UX20: they were One household and All of them before the matrix). */
    public static List<String> householdViews() {
        return List.of(PeopleScreen.LEFT_VIEW, PeopleScreen.WORTH_VIEW, PeopleScreen.COVER_VIEW);
    }

    /** The view picked, as the switch's chip would put it (the next draw shows it). */
    public void householdView(String view) {
        ui.peopleScreen.matrixView = view;
    }

    /**
     * The cells of the grid that can be opened on the city as it is, by the key the grid opens them under, in the grid's order: a
     * family's cell in each adult stage ("tier:SHAPE", the young append ":YOUNG"), then the rows below the rule ("OUT:" and the ledger's key -
     * the retired, the out of work, the students, the orphans, the prison).
     */
    public List<String> householdCells() {
        ham.citybuildersim.HouseholdAccounts hh = ui.game.getHouseholds();
        ham.citybuildersim.HouseholdBalance bal = ui.game.getHouseholdBalance();
        ham.citybuildersim.FamilyModel families = ui.game.getFamilies();
        List<String> out = new ArrayList<>();
        for (ham.citybuildersim.AdultStage stage : ham.citybuildersim.AdultStage.values())
        for (ham.citybuildersim.FamilyStructure shape : ham.citybuildersim.FamilyStructure.values()) {
            if (shape.isRetired()) continue;
            for (int t = 0; t < ham.citybuildersim.HouseholdAccounts.RETIRED; t++) {
                if (hh.statementFor(families, shape, ham.citybuildersim.PayTier.values()[t], stage).households() >= .5)
                    out.add(t + ":" + shape.name() + stage.keySuffix());
            }
        }
        for (ham.citybuildersim.Household h : ui.peopleScreen.belowTheRule(bal, families)) out.add("OUT:" + h.key());
        return out;
    }

    /** A cell of the grid opened by its key (see householdCells()), or none ("" - the quiet books), as a click on it would (the next draw shows it). */
    public void householdCell(String key) {
        ui.peopleScreen.openCell = key;
        ui.peopleScreen.revealOpened = !key.isEmpty();
    }

    /** The cell the grid has open now: a draw closes one whose households have gone, so this is the answer after a draw. */
    public String householdOpenCell() {
        return ui.peopleScreen.openCell;
    }

    /** The city's month's statement ("the month as a statement") opened or closed, as a click on its toggle would. */
    public void householdStatement(boolean open) {
        fold(ui.peopleScreen.detailsOpen, "statement", open);
    }

    /** HC2's visible debt-survey filters, with its comparison opened as its details chip does. */
    public void householdDebt(String tier, String stage, boolean adult, boolean annual) {
        ui.peopleScreen.debtPanel.tier = tier;
        ui.peopleScreen.debtPanel.stage = stage;
        ui.peopleScreen.debtPanel.adult = adult;
        ui.peopleScreen.debtPanel.annual = annual;
        fold(ui.peopleScreen.detailsOpen, "debt", true);
    }

    /**
     * The menu column laid out `width` wide (its side padding takes the rest of WIDTH) or, for 0 or less, at WIDTH again: the books
     * sit beside the grid from PeopleScreen.BESIDE and stack under it below that. The next pass lays the page out at it.
     */
    public void householdColumnWidth(double width) {
        double side = width <= 0 ? 0 : Math.max(0, (WIDTH - width) / 2);
        column.setPadding(new Insets(8, side, 14, side));
    }

    /** Whether the open cell's books sit beside the grid on the page as laid out, or null when the page has no books pane. */
    public Boolean householdBeside() {
        List<PeopleScreen.Books> found = new ArrayList<>();
        each(column, n -> {
            if (n instanceof PeopleScreen.Books b) found.add(b);
        });
        return found.isEmpty() ? null : found.get(0).beside(found.get(0).getWidth());
    }

    /** Household money shown through its real show method, as the rail's tab or a month landing shows it (the chrome, then the page kept). */
    public void showHousehold() {
        ensureWindow();
        ui.peopleScreen.showHouseholdMenu();
    }

    /** Household money forgotten, as another city opened would leave it: nothing kept (People's page too, which shares the screen's forget()). */
    public void forgetHousehold() {
        ui.peopleScreen.forget();
    }

    /** The window's scroller used by Household money's real redraw (HS3). */
    public ScrollPane householdScroller() {
        ensureWindow();
        return ui.menuScroller;
    }

    /* =====================================================================
       THEIR HOMES (HO5): what Household money's section and Lending's two cards of the families say of the city now, read as words
       ===================================================================== */

    /** THEIR HOMES' four figures as the screen says them of the city now (PeopleScreen.homeFigures over HousingView.homes()): each one's label, value and note. */
    public List<String[]> homeFigures() {
        List<String[]> out = new ArrayList<>();
        for (PeopleScreen.PutBy p : ui.peopleScreen.homeFigures(ham.citybuildersim.HousingView.homes(ui.game))) out.add(new String[]{p.label(), p.value(), p.note()});
        return out;
    }

    /** THEIR HOMES' stage rows as the screen says them of the city now: each row's name and what it says at its right (PeopleScreen.stageWords). */
    public List<String[]> homeStageWords() {
        PeopleScreen s = ui.peopleScreen;
        ham.citybuildersim.HousingView.Homes h = ham.citybuildersim.HousingView.homes(ui.game);
        List<String[]> out = new ArrayList<>();
        for (PeopleScreen.HomeStage st : s.homeStages(h)) out.add(new String[]{st.name(), s.stageWords(st)});
        return out;
    }

    /** THEIR HOMES' two sentences as the screen says them of the city now: the owners' book (PeopleScreen.ownersBook), then the month's movers (movingOn). */
    public List<String> homeSentences() {
        ham.citybuildersim.HousingView.Homes h = ham.citybuildersim.HousingView.homes(ui.game);
        return List.of(ui.peopleScreen.ownersBook(h), ui.peopleScreen.movingOn(h));
    }

    /** Every word on the page on show, in the page's order (a Labeled's text, a Text's), as a reader of the page would meet them. */
    public List<String> shownWords() {
        List<String> out = new ArrayList<>();
        each(column, n -> {
            String w = n instanceof Labeled l ? l.getText() : n instanceof Text t ? t.getText() : null;
            if (w != null && !w.isBlank()) out.add(w);
        });
        return out;
    }

    /** The first node on the page on show that says exactly these words, or null. */
    public Node shownNode(String words) {
        Node[] found = {null};
        each(column, n -> {
            if (found[0] == null && (n instanceof Labeled l && words.equals(l.getText()) || n instanceof Text t && words.equals(t.getText()))) found[0] = n;
        });
        return found[0];
    }

    /* =====================================================================
       UX20 (H-A2): PEOPLE'S HEAD, ALARMS AND GROUPS; HOUSEHOLD MONEY'S MATRIX, ITS SWITCH, AND THE BOOKS OF A HOUSEHOLD OR A TIER

       What the redone pages hand back across a month, read as nodes: the head card, each alarm row and the six groups; the matrix's
       cells, one object each; the switch of the matrix (Left over, Net worth, Months of cover) and of the books (The flow, The statement), each chip
       a button the strip lights by its accent edge; and the open books' card, its SankeyPane and its camera. The hands set the screen's
       fields as a click on the chip or the cell would (the next draw shows them), the readers look at what the page drew.
       ===================================================================== */

    /** People's six groups, each by the title its head carries (PanelPieces.groupHead upper-cases it): the month's is the year's too while the year view is on. */
    public static final List<String> PEOPLE_GROUPS = List.of("POPULATION BY AGE", "THIS MONTH", "MIGRATION", "HOMES AND HOUSEHOLDS", "WORK",
            "OUTSIDE THE FAMILIES");

    /**
     * People's kept parts as the page draws them now, by name and in the page's order: "head" (the head card), "alarm:KIND" for each alarm row
     * the page draws (or "alarm:well" for its one line when nothing is wrong), then each group by its title. A part the page does not hold is
     * absent from the map, so a part that went missing is a part the harness did not find.
     */
    public java.util.Map<String, Node> peopleParts() {
        java.util.Map<String, Node> out = new java.util.LinkedHashMap<>();
        Label figure = livingHere();
        Node head = null;
        for (Node n = figure; n != null && head == null; n = n.getParent()) if (n.getProperties().containsValue(figure)) head = n;
        if (head == null) return out;
        out.put("head", head);
        List<PeopleScreen.Alarm> alarms = ui.peopleScreen.alarms();
        List<Node> siblings = head.getParent() instanceof Pane p ? p.getChildren() : List.of();
        int at = siblings.indexOf(head);
        int rows = Math.max(1, Math.min(3, alarms.size()));
        for (int i = 0; i < rows && at + 1 + i < siblings.size(); i++) {
            out.put("alarm:" + (alarms.isEmpty() ? "well" : alarms.get(i).kind()), siblings.get(at + 1 + i));
        }
        for (String title : PEOPLE_GROUPS) {
            List<String> heads = "THIS MONTH".equals(title) ? List.of(title, "THE LAST TWELVE MONTHS") : List.of(title);
            Node[] card = {null};
            each(column, n -> {
                if (card[0] == null && n instanceof Labeled l && l.getText() != null && heads.contains(l.getText())
                        && l.getParent() instanceof HBox row && row.getParent() instanceof VBox group) card[0] = group;
            });
            if (card[0] != null) out.put(title, card[0]);
        }
        return out;
    }

    /** One child of the matrix's grid: where it sits (and how many columns it spans: a band's head spans the row), the node, and the words on it and under it. */
    public record GridCell(int row, int column, int span, Node node, String words) { }

    /** The matrix grid ("every household" is its foot row's name), or null when the page has none drawn. */
    private javafx.scene.layout.GridPane matrixGrid() {
        javafx.scene.layout.GridPane[] found = {null};
        each(column, n -> {
            if (!(n instanceof javafx.scene.layout.GridPane grid)) return;
            each(grid, k -> {
                if (k instanceof Labeled l && "Every household".equals(l.getText())) found[0] = grid;
            });
        });
        return found[0];
    }

    /** Every child of the matrix's grid in the grid's order (row, then column): heads, row names, cells and the foot; empty when the page has no matrix. */
    public List<GridCell> householdMatrix() {
        javafx.scene.layout.GridPane grid = matrixGrid();
        List<GridCell> out = new ArrayList<>();
        if (grid == null) return out;
        for (Node n : grid.getChildren()) {
            Integer r = javafx.scene.layout.GridPane.getRowIndex(n), c = javafx.scene.layout.GridPane.getColumnIndex(n),
                    span = javafx.scene.layout.GridPane.getColumnSpan(n);
            StringBuilder words = new StringBuilder();
            each(n, k -> {
                if (k instanceof Labeled l && l.getText() != null && !l.getText().isEmpty()) words.append(words.length() == 0 ? "" : " ").append(l.getText());
            });
            out.add(new GridCell(r == null ? 0 : r, c == null ? 0 : c, span == null ? 1 : span, n, words.toString()));
        }
        out.sort(java.util.Comparator.comparingInt(GridCell::row).thenComparingInt(GridCell::column));
        return out;
    }

    /**
     * The matrix's children by what they are rather than where they sit: "band / row name / column", the band being the head that spans the row above
     * them (rows come and go with the households, so a row's place moves while its cells stay what they were). The grid's top row is "head / column".
     */
    public static java.util.Map<String, GridCell> householdMatrixByName(List<GridCell> cells) {
        java.util.Map<Integer, String> names = new java.util.HashMap<>();
        java.util.Map<Integer, String> bands = new java.util.HashMap<>();
        String band = "";
        int bandOf = -1;
        for (GridCell c : cells) {
            if (c.column() == 0) {
                if (c.span() > 1) band = c.words();
                names.put(c.row(), c.words());
                bands.put(c.row(), band);
                bandOf = c.row();
            }
        }
        java.util.Map<String, GridCell> out = new java.util.LinkedHashMap<>();
        for (GridCell c : cells) {
            String key = c.row() == 0 ? "head / " + c.column() : bands.getOrDefault(c.row(), "") + " / " + names.getOrDefault(c.row(), "") + " / " + c.column();
            out.putIfAbsent(key, c);
        }
        return out;
    }

    /** The chips of a two-way strip by their words, in the order asked; a chip the page does not show is null in its place. */
    public List<javafx.scene.control.Button> chips(String... names) {
        List<javafx.scene.control.Button> out = new ArrayList<>();
        for (String name : names) out.add(find(column, javafx.scene.control.Button.class, b -> name.equals(b.getText())));
        return out;
    }

    /** The matrix's switch: Left over, Net worth, Months of cover. */
    public List<javafx.scene.control.Button> householdSwitch() {
        return chips(PeopleScreen.LEFT_VIEW, PeopleScreen.WORTH_VIEW, PeopleScreen.COVER_VIEW);
    }

    /** The words of the matrix's three views and of the books' two halves, as the page's chips say them. */
    public static String leftViewName() { return PeopleScreen.LEFT_VIEW; }

    public static String worthViewName() { return PeopleScreen.WORTH_VIEW; }
    public static String coverViewName() { return PeopleScreen.COVER_VIEW; }

    public static String flowHalf() { return PeopleScreen.FLOW_HALF; }

    public static String statementHalf() { return PeopleScreen.STATEMENT_HALF; }

    /** The books' switch: The flow, The statement. */
    public List<javafx.scene.control.Button> booksSwitch() {
        return chips(PeopleScreen.FLOW_HALF, PeopleScreen.STATEMENT_HALF);
    }

    /** The words of the chip a strip lights (its chosen chip has the accent edge), or null when none is lit or a chip is missing. */
    public static String lit(List<javafx.scene.control.Button> chips) {
        String found = null;
        for (javafx.scene.control.Button b : chips) {
            if (b == null) return null;
            if (b.getStyle() != null && b.getStyle().contains("-fx-border-color: " + Palette.ACCENT)) {
                if (found != null) return null;
                found = b.getText();
            }
        }
        return found;
    }

    /** The selected view of the matrix, as the screen holds it. */
    public String householdMatrixView() {
        return ui.peopleScreen.matrixView;
    }

    /** Whether the open books show the statement half, as the screen holds it. */
    public boolean householdStatementHalf() {
        return ui.peopleScreen.statementView;
    }

    /** The books' half picked, as a click on its chip would put it (the next draw shows it): "The flow" or "The statement". */
    public void householdBooksHalf(String half) {
        ui.peopleScreen.statementView = PeopleScreen.STATEMENT_HALF.equals(half);
    }

    /** The keys a tier's books open under, one per tier with households ("tier:" and its row), as a click on a tier's head would open them. */
    public List<String> householdTiers() {
        List<String> out = new ArrayList<>();
        ham.citybuildersim.HouseholdAccounts hh = ui.game.getHouseholds();
        for (int t = 0; t < ham.citybuildersim.HouseholdAccounts.RETIRED; t++) {
            if (hh.getRowHouseholds(t) >= .5) out.add(PeopleScreen.TIER_KEY + t);
        }
        return out;
    }

    /** The open books' card: the column that holds the switch of the two halves, or null when no household's or tier's books are open on the page. */
    public VBox householdBooks() {
        javafx.scene.control.Button flow = find(column, javafx.scene.control.Button.class, b -> PeopleScreen.FLOW_HALF.equals(b.getText()));
        for (Node n = flow; n != null; n = n.getParent()) if (n.getParent() instanceof VBox v) return v;
        return null;
    }

    /** A node and every node under it (the harness's own count of what a draw handed back). */
    public static List<Node> nodesUnder(Node root) {
        List<Node> out = new ArrayList<>();
        if (root != null) each(root, out::add);
        return out;
    }

    /* =====================================================================
       THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7)

       The tab is a box made once (UserInterface.constructionTabBox()), on a scene of its own, drawn by the real
       refreshConstructionTab(inCity, open) - kept, or with every node new (the
       pools swapped for empty ones). The speed's reading is the header's label, put in a known state by swapping the pace
       the window reads for one KeptCheck drives on a clock it moves by hand.
       ===================================================================== */

    /**
     * The tab drawn kept, from its pool (the first draw makes every node): the draw's own milliseconds. The
     * construction panel is set open or folded as the tab's click leaves it, and the tab is drawn for a city on show or a game menu.
     */
    public double drawFrameKept(boolean inCity, boolean open) {
        ui.prefs.setConstructionOpen(open);
        long t = System.nanoTime();
        ui.refreshConstructionTab(inCity, open);
        return (System.nanoTime() - t) / 1e6;
    }

    /** Whether the construction panel is open now, as the tab's click leaves it. */
    public boolean frameOpen() {
        return ui.prefs.isConstructionOpen();
    }

    /** The nodes the last draw made new and handed back: {made, kept}. */
    public int[] frameCounts() {
        return new int[]{ui.tabPool.lastMade(), ui.tabPool.lastKept()};
    }

    /** The tab's boxed nodes, in order: the same objects from one kept draw to the next. */
    public List<Node> frameKids() {
        return new ArrayList<>(ui.constructionTab.getChildren());
    }

    /** The construction tab, made once. */
    public Node tab() {
        return ui.constructionTab;
    }

    /** The tab's count (the kinds of building on site). */
    public Label tabCount() {
        return (Label) ui.constructionTab.getChildren().get(2);
    }

    /**
     * The tab built new in place of the kept one - the pool swapped for an empty one, so every node is made again, as every
     * redraw did before UP7 - and laid out. restoreKeptFrame() puts the kept nodes and pool back.
     */
    public void showFreshFrame(boolean inCity, boolean open) throws Exception {
        keptTab = new ArrayList<>(ui.constructionTab.getChildren());
        keptTabPool = ui.tabPool;
        ui.tabPool = new Kept.Pool();
        ui.refreshConstructionTab(inCity, open);
        framePasses();
    }

    /** The kept nodes and pool back where they were, and laid out. */
    public void restoreKeptFrame() throws Exception {
        ui.tabPool = keptTabPool;
        ui.constructionTab.getChildren().setAll(keptTab);
        framePasses();
        keptTab = List.of();
        keptTabPool = null;
        release(tabScene);
    }

    /** The scene's CSS and layout, as a frame's pulse runs them: {CSS ms, layout ms}. */
    public double[] framePasses() throws Exception {
        return passes(tabScene, ui.constructionTab);
    }

    /** The tab's signature, a line a node (see signature()); the box itself is signed too: its style, its tooltip, its handlers. */
    public List<String> frameSignature() {
        List<String> out = new ArrayList<>();
        sign(ui.constructionTab, "", out);
        return out;
    }

    /** The tab's pixels, as pixels() gives them. */
    public int[] framePixels() {
        return pixelsOf(ui.constructionTab);
    }

    /** The tab's count made wrong by hand: the first label with a digit gets a "9" in front (see spoil()); what it said, or null. */
    public String spoilFrame() {
        return spoil(new ArrayList<>(ui.constructionTab.getChildren()));
    }

    /**
     * A second draw of the tab, the city unchanged, with a listener on every node of it (redrawSets): what
     * it wrote. The draw is laid out before this is called.
     */
    public Sets frameSets(boolean inCity, boolean open) {
        return redrawSets(ui.constructionTab, () -> ui.refreshConstructionTab(inCity, open), java.util.Set.of());
    }

    /** The header's pace swapped for this one: a ClockPace on a clock KeptCheck moves by hand puts the speed's reading in a known state. */
    public void pace(ClockPace pace) {
        ui.pace = pace;
    }

    /** The speed ladder's rungs, in times real speed, lowest first: the index speed(int) takes. */
    public static double[] speedRungs() {
        return UserInterface.SPEEDS.clone();
    }

    /** A rung's words as the header writes them ("0.25×", "50×"). */
    public static String speedWords(int rung) {
        return UserInterface.speedLabel(rung);
    }

    /** The header's speed reading, kept: the same label from one draw to the next. */
    public Label speedLabel() {
        return ui.speedReading;
    }

    /** The one width the reading holds, as the window measures it. */
    public double speedWidth() {
        return ui.speedWidth();
    }

    /** The reading repainted in place, as the clock does between redraws. */
    public void paintSpeed() {
        ui.paintSpeed();
    }

    /** A string's width in the reading's own font (the figures' face, 11 px), as the window measures the reading's widest text. */
    public static double speedTextWidth(String text) {
        return TimeChart.textWidth(text, Palette.Fonts.monoFont(11));
    }

    /** Whether the reading's words are cut short: the text its skin draws is not the text it was given. Laid out first. */
    public boolean speedClipped() {
        Label label = ui.speedReading;
        return !(label.lookup(".text") instanceof Text drawn) || !drawn.getText().equals(label.getText());
    }

    /**
     * A label made as the reading was before UP7 - min width 34, the same style, this text - laid out alone on a scene of its own, as a
     * row lays it out: {its width, its preferred height}.
     */
    public double[] speedOldWay(String text) throws Exception {
        Label old = new Label(text);
        old.setMinWidth(34);
        old.setAlignment(Pos.CENTER);
        old.setStyle("-fx-font-family: " + Palette.mono() + "; -fx-font-size: 11px;"
                + " -fx-text-fill: " + Palette.TEXT_HEAD + ";");
        HBox row = new HBox(old);
        Scene sc = new Scene(row, 200, 40);
        ui.applyTheme(sc);
        passes(sc, row);
        return new double[]{old.getWidth(), old.prefHeight(-1)};
    }

    /** The reading's preferred height, as laid out. */
    public double speedHeight() {
        return ui.speedReading.prefHeight(-1);
    }

    /** What the reading and the nodes round it wrote while `draw` ran, by redrawSets (the header's second draw, or paintSpeed()). */
    public Sets speedSets(Runnable draw) {
        return redrawSets(ui.speedReading, draw, java.util.Set.of());
    }

    /** The x of the header's i-th child, as laid out. */
    public double headerChildX(int i) {
        return ui.header.getChildren().get(i).getBoundsInParent().getMinX();
    }

    /* =====================================================================
       FB2: THE CAUSAL FIXTURES OF THE REPAIRS (KL1, KS1-UI, BF1-K)

       Each probe builds the picture it is about on a scene of its own, tells it two or more states in turn - a kept picture
       told one after another - and hands back what a picture built new in the last state of each step looks like, beside
       what the kept one looks like: the caller (KeptCheck's section 100) compares them. The states are chosen to cause the
       condition the repair mends, whatever the city's path: a screen that was right only on the path it was found on
       (KS1, GW1, HW1, BF1) is not mended.
       ===================================================================== */

    /** A node on a scene of its own, themed as the bench's pages are, so that its CSS and layout can be run. */
    private Pane probeHost(Node n, double w, double h) {
        Pane host = new Pane(n);
        Scene sc = new Scene(host, w, h);
        ui.applyTheme(sc);
        return host;
    }

    /** ...with the node left to be sized by hand: a plain Pane autosizes its managed children to their preferred sizes at every layout. */
    private Pane probeFixed(Region n, double w, double h) {
        n.setManaged(false);
        return probeHost(n, w, h);
    }

    private static List<String> signLines(Node n) {
        List<String> out = new ArrayList<>();
        sign(n, "", out);
        return out;
    }

    /** FS5H: actual native signatures through rendered words, empty words, an unchanged draw and raw CountUp text return. */
    public record BlankLabels(String name, List<List<String>> signatures, boolean rendered,
                              boolean identities, int made, boolean pixels, boolean graphic) { }

    public List<BlankLabels> blankLabelsProbe() throws Exception {
        var schedule = SectorScreen.class.getDeclaredMethod("scheduleRow", String.class, double[].class,
                double.class, double.class, Formats.Unit.class, boolean.class);
        schedule.setAccessible(true);
        List<BlankLabels> out = new ArrayList<>();
        for (int kind = 0; kind < 3; kind++) for (boolean scroll : kind == 2 ? new boolean[]{false} : new boolean[]{false, true}) {
            final int at = kind;
            boolean[] blank = {false};
            javafx.scene.text.Text graphic = kind == 2 ? new javafx.scene.text.Text("real Text graphic") : null;
            Node[] node = new Node[1];
            Kept.Pool pool = new Kept.Pool();
            Runnable draw = () -> Kept.draw(pool, () -> node[0] = blankLabelNode(at, blank[0], graphic, schedule));
            draw.run();
            Node original = node[0];
            Pane host = blankLabelHost(original, scroll);
            blankLabelPasses(host);
            Label reading = kind == 0 ? (Label) ((Pane) original).getChildren().getFirst()
                    : kind == 1 ? (Label) ((Pane) original).getChildren().get(2) : (Label) original;
            String words = reading.getText();
            boolean rendered = reading.getChildrenUnmodifiable().stream().anyMatch(n ->
                    n instanceof javafx.scene.text.Text t && n != graphic && n.isVisible() && !t.getText().isEmpty());
            List<Node> originals = new ArrayList<>();
            each(original, originals::add);
            List<List<String>> signatures = new ArrayList<>();
            boolean identities = true, pixels = true, visible = true;
            int made = 0;
            for (int phase = 0; phase < 4; phase++) {
                blank[0] = phase < 2;
                if (phase == 2) reading.setText(words); // CountUp writes this way: no Kept.label call.
                else draw.run();
                blankLabelPasses(host);
                made += pool.lastMade();
                List<Node> now = new ArrayList<>();
                each(node[0], now::add);
                identities &= node[0] == original && originals.equals(now);
                visible &= graphic == null || graphic.isVisible() && graphic.getBoundsInParent().getWidth() > 0;
                Node[] fresh = new Node[1];
                javafx.scene.text.Text freshGraphic = kind == 2 ? new javafx.scene.text.Text("real Text graphic") : null;
                Kept.draw(new Kept.Pool(), () -> fresh[0] = blankLabelNode(at, blank[0], freshGraphic, schedule));
                Pane freshHost = blankLabelHost(fresh[0], scroll);
                blankLabelPasses(freshHost);
                signatures.add(signLines(node[0]));
                signatures.add(signLines(fresh[0]));
                pixels &= java.util.Arrays.equals(pixelsOf(host), pixelsOf(freshHost));
                freshHost.getChildren().clear();
            }
            out.add(new BlankLabels((kind == 0 ? "Lending's 150px blank header" : kind == 1 ? "the debt schedule's "
                    + (SectorScreen.DEBT_KIND + 5 * SectorScreen.DEBT_FIGURE + SectorScreen.SCHEDULE_RATE
                    + SectorScreen.SCHEDULE_RUNS + 7 * Palette.GAP) + "px row" : "a label with a real Text graphic")
                    + (scroll ? " inside a ScrollPane" : ""), signatures, rendered, identities, made, pixels, visible));
            host.getChildren().clear();
        }
        return out;
    }

    private static Node blankLabelNode(int kind, boolean blank, javafx.scene.text.Text graphic, java.lang.reflect.Method schedule) {
        if (kind == 0) {
            javafx.scene.layout.GridPane grid = Pieces.grid(new double[]{150, 100, 100, 96, 90}, Pieces.rightAfterFirst(5));
            Pieces.gridHead(grid, blank ? "" : "Construction", "this month", "in total", "went under", "status");
            return grid;
        }
        if (kind == 2) {
            Label label = Kept.label(blank ? "" : "a rendered reading", graphic);
            label.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_BODY));
            return label;
        }
        try {
            return (Node) schedule.invoke(null, "Its suppliers", new double[]{123, blank ? Double.NaN : 456, 789, 0, 0},
                    Double.NaN, 0d, Formats.Unit.THOUSAND, false);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private Pane blankLabelHost(Node node, boolean scroll) {
        VBox page = new VBox(node);
        page.setFillWidth(false);
        page.setMaxWidth(Region.USE_PREF_SIZE);
        if (!scroll) return probeHost(page, WIDTH, 900);
        ScrollPane pane = new ScrollPane(page);
        pane.setFitToWidth(true);
        pane.setPrefSize(WIDTH, 700);
        return probeHost(pane, WIDTH, 900);
    }

    private static void blankLabelPasses(Pane host) throws Exception {
        for (int i = 0; i < SETTLE_PASSES; i++) passes(host.getScene(), host);
    }

    /** A quote of the buyback ladder: six slices of Buyback.Holder's four, their faces times `scale`, the face taken (when `taken`) too. */
    private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken) {
        return ladderQuote(scale, taken, -1, 0);
    }

    /** ...with `add` more face on slice `only` (none: -1). */
    private static ham.citybuildersim.Buyback.Result ladderQuote(double scale, boolean taken, int only, double add) {
        ham.citybuildersim.Buyback.Holder[] who = {ham.citybuildersim.Buyback.Holder.BANK, ham.citybuildersim.Buyback.Holder.HOUSEHOLDS,
                ham.citybuildersim.Buyback.Holder.FIRMS, ham.citybuildersim.Buyback.Holder.WORLD, ham.citybuildersim.Buyback.Holder.BANK,
                ham.citybuildersim.Buyback.Holder.HOUSEHOLDS};
        double[] face = {5.0e11, 4.1e11, 3.2e11, 1.9e11, 1.3e11, 0.9e11}, price = {98.6, 99.1, 99.7, 100.4, 100.9, 101.5};
        List<ham.citybuildersim.Buyback.Offer> ladder = new ArrayList<>();
        for (int i = 0; i < face.length; i++) ladder.add(new ham.citybuildersim.Buyback.Offer(who[i], face[i] * scale + (i == only ? add : 0), price[i]));
        return new ham.citybuildersim.Buyback.Result(ladder, 1.0e12, 1.3265e12 * scale, taken ? 6.0e11 * scale : 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                taken ? 99.1 : 0, 0, 100.0, 0, 0, 0);
    }

    /**
     * KL1: a kept BuybackLadder told a quote and then the same quote with every face moved by 1.4e-8 of itself (what GW1's city moved them
     * by in months 2 and 6 with nothing typed), with nothing taken and with part of it taken, and then a quote whose faces moved by a
     * hundredth. For each of the two cities, in order: the nodes it holds after the drift are the ones it held (1), the nodes it holds
     * after the hundredth are other nodes (1: it drew again), what it shows after the drift equals a ladder built new and told the
     * drifted quote (1), and the same after the hundredth (1).
     */
    public int[] ladderProbe() throws Exception {
        java.util.function.DoubleFunction<String> money = ui.financesScreen::d;
        int[] out = new int[8];
        for (int k = 0; k < 2; k++) {
            boolean taken = k == 1;
            FinancesScreen.BuybackLadder kept = new FinancesScreen.BuybackLadder();
            Pane host = probeHost(kept, 1000, 400);
            kept.set(ladderQuote(1, taken), 98.5, money);
            passes(host.getScene(), host);
            List<Node> first = new ArrayList<>(kept.getChildren());
            kept.set(ladderQuote(1 + 1.4e-8, taken), 98.5, money);
            passes(host.getScene(), host);
            out[k * 4] = first.equals(kept.getChildren()) ? 1 : 0;
            FinancesScreen.BuybackLadder fresh = new FinancesScreen.BuybackLadder();
            Pane host2 = probeHost(fresh, 1000, 400);
            fresh.set(ladderQuote(1 + 1.4e-8, taken), 98.5, money);
            passes(host2.getScene(), host2);
            out[k * 4 + 2] = pictureSignature(kept).equals(pictureSignature(fresh)) ? 1 : 0;
            kept.set(ladderQuote(1.01, taken), 98.5, money);
            passes(host.getScene(), host);
            out[k * 4 + 1] = first.equals(kept.getChildren()) ? 0 : 1;
            FinancesScreen.BuybackLadder fresh2 = new FinancesScreen.BuybackLadder();
            Pane host3 = probeHost(fresh2, 1000, 400);
            fresh2.set(ladderQuote(1.01, taken), 98.5, money);
            passes(host3.getScene(), host3);
            out[k * 4 + 3] = pictureSignature(kept).equals(pictureSignature(fresh2)) ? 1 : 0;
        }
        return out;
    }

    /**
     * KS1-UI: a header tile told the same words at widths that make it show its longest wording, then the next, then the shortest, and
     * back (the RATE tile's "D$1,000,000,000.00 per US$" at the rate's ceiling is the longest of its wordings): after each width,
     * the kept tile's signature then the signature of a tile built new and laid out at that width alone.
     */
    public List<List<String>> headerTileProbe() throws Exception {
        UserInterface.Headline h = new UserInterface.Headline("RATE", Palette.MONEY, "D$1.00", Palette.TEXT_HEAD,
                new String[]{"D$1,000,000,000.00 per US$ and a good many words after it", "D$1,000,000,000.00 per US$", "per US$"},
                Palette.TEXT_MUTED, null, null, new String[]{"rate"});
        List<List<String>> out = new ArrayList<>();
        HeadlineTile kept = new HeadlineTile();
        kept.set(h, null);
        Pane host = probeFixed(kept, 1000, 80);
        for (double w : new double[]{420, 230, 110, 60, 420, 230, 60, 110}) {
            kept.resizeRelocate(0, 0, w, 60);
            passes(host.getScene(), host);
            HeadlineTile fresh = new HeadlineTile();
            fresh.set(h, null);
            Pane host2 = probeFixed(fresh, 1000, 80);
            fresh.resizeRelocate(0, 0, w, 60);
            passes(host2.getScene(), host2);
            out.add(signLines(kept));
            out.add(signLines(fresh));
        }
        return out;
    }

    /**
     * HW1's Your rate, mended under KS1-UI: a SegmentBar whose dial tick is named when the rate is away from the dial and not when it is near
     * (FinancesScreen.realCard's `near ? null : "the dial ..."`), told the two states in turn: the kept bar's signature and a bar built new's
     * after each.
     */
    public List<List<String>> segmentBarProbe() throws Exception {
        List<List<String>> out = new ArrayList<>();
        Pieces.SegmentBar kept = new Pieces.SegmentBar();
        Pane host = probeHost(kept, 700, 80);
        List<Pieces.Segment> parts = List.of(Pieces.Segment.of(.02, Palette.MONEY_DARK), Pieces.Segment.of(.015, Palette.MONEY),
                Pieces.Segment.of(.01, Palette.MONEY_LIGHT));
        for (boolean near : new boolean[]{false, true, false, true, true, false}) {
            List<Pieces.Tick> ticks = List.of(new Pieces.Tick(.03, Palette.TEXT_MUTED, 2, near ? null : "the dial 3.00%", null),
                    new Pieces.Tick(near ? .031 : .0345, Palette.TEXT_HEAD, 3, near ? "you 3.10% · the dial 3.00%" : "you 3.45%", null));
            kept.set(parts, .06, ticks, 600, 10);
            passes(host.getScene(), host);
            Pieces.SegmentBar fresh = new Pieces.SegmentBar();
            Pane host2 = probeHost(fresh, 700, 80);
            fresh.set(parts, .06, ticks, 600, 10);
            passes(host2.getScene(), host2);
            out.add(signLines(kept));
            out.add(signLines(fresh));
        }
        return out;
    }

    /**
     * BF1-K: Partners' chart told where the next buyers join, then other places (a fraction of a pixel on), then the first again: for each
     * telling, how the kept chart's picture and a chart built new's, told the last, part - {pixels that differ at all, pixels that differ
     * by more than `levels` in a channel, and the box round the differing ones: x0, y0, x1, y1}.
     */
    public int[][] partnersChartProbe(int levels) throws Exception {
        double[] xs = {1e-4, 1e-3, 1e-2, 1e-1}, net = {5, 4, 2.5, 1}, world = {3, 3, 3, 3};
        java.util.function.DoubleFunction<String> money = v -> String.format(Locale.ROOT, "%.1f", v), share = v -> String.format(Locale.ROOT, "%.4f", v);
        double[][] places = {{.00123, .00337, .0113}, {.00131, .00347, .0119}, {.00127, .00341, .0117}, {.00123, .00337, .0113}, {.00139, .00359, .0121}};
        PartnersPage.CurveChart kept = new PartnersPage.CurveChart();
        Pane host = probeFixed(kept, 900, 300);
        int[][] out = new int[places.length][];
        for (int i = 0; i < places.length; i++) {
            List<PartnersPage.CurveChart.Join> joins = new ArrayList<>();
            for (int j = 0; j < places[i].length; j++) joins.add(new PartnersPage.CurveChart.Join(places[i][j], "buyer " + (j + 1)));
            kept.set(xs, net, world, null, joins, money, share);
            kept.resizeRelocate(0, 0, 877.3, PartnersPage.CurveChart.HEIGHT);
            passes(host.getScene(), host);
            PartnersPage.CurveChart fresh = new PartnersPage.CurveChart();
            Pane host2 = probeFixed(fresh, 900, 300);
            fresh.set(xs, net, world, null, joins, money, share);
            fresh.resizeRelocate(0, 0, 877.3, PartnersPage.CurveChart.HEIGHT);
            passes(host2.getScene(), host2);
            int[] a = pixelsOf(kept), b = pixelsOf(fresh);
            if (a[0] != b[0] || a[1] != b[1]) {
                out[i] = new int[]{-1, -1, 0, 0, 0, 0};
                continue;
            }
            int w = a[0], total = 0, past = 0, x0 = w, y0 = a[1], x1 = -1, y1 = -1;
            for (int p = 2; p < a.length; p++) {
                if (a[p] == b[p]) continue;
                total++;
                int x = (p - 2) % w, y = (p - 2) / w;
                x0 = Math.min(x0, x);
                y0 = Math.min(y0, y);
                x1 = Math.max(x1, x);
                y1 = Math.max(y1, y);
                for (int sh = 0; sh < 32; sh += 8) {
                    if (Math.abs(((a[p] >> sh) & 255) - ((b[p] >> sh) & 255)) > levels) {
                        past++;
                        break;
                    }
                }
            }
            out[i] = new int[]{total, past, x0, y0, x1, y1};
        }
        return out;
    }

    /**
     * BF1-K: Fund Search's rows told securities whose price, move and held words come and go (a bond has a price and none held, a share
     * held has both...) at the same places, as FP1's rows are kept in their place when the market changes: the kept page's signature and a
     * page built new's after each state.
     */
    public List<List<String>> fundRowsProbe() throws Exception {
        FundScreen fs = ui.financesScreen.fundScreen;
        Game g = ui.game;
        String[][][] states = {
                {{"D$98.50", "+1.2% a year", "12 bonds"}, {"D$99.10", "", ""}, {"", "", "3 shares held"}},
                {{"", "", ""}, {"D$99.12", "−0.4% a year", "5 bonds"}, {"D$1.20", "", ""}},
                {{"D$98.50", "+1.2% a year", "12 bonds"}, {"D$99.10", "", ""}, {"", "", "3 shares held"}},
                {{"", "", "7 bonds held by the fund"}, {"", "", ""}, {"D$1.20", "+3% a year", "3 shares held"}}};
        Kept.Pool pool = new Kept.Pool();
        VBox page = new VBox();
        Pane host = probeHost(page, 900, 500);
        List<List<String>> out = new ArrayList<>();
        for (String[][] state : states) {
            Kept.draw(pool, () -> page.getChildren().setAll(foundRows(fs, g, state)));
            passes(host.getScene(), host);
            Kept.Pool pool2 = new Kept.Pool();
            VBox page2 = new VBox();
            Pane host2 = probeHost(page2, 900, 500);
            Kept.draw(pool2, () -> page2.getChildren().setAll(foundRows(fs, g, state)));
            passes(host2.getScene(), host2);
            out.add(signLines(page));
            out.add(signLines(page2));
        }
        return out;
    }

    private static Node foundRows(FundScreen fs, Game g, String[][] state) {
        VBox list = Kept.column(2);
        for (int i = 0; i < state.length; i++) {
            FundScreen.Found f = new FundScreen.Found(null, "B:" + (3200 + i), "Issuer " + i, "bond #" + (3200 + i), "Bond", state[i][0], state[i][1],
                    state[i][2], null, -1, null);
            list.getChildren().add(Kept.scope("found:" + i, () -> fs.foundRow(g, f)));
        }
        return list;
    }

    /** The independently caused native gutter boundary, including both prior scrollbar histories. */
    public record GutterProof(boolean controls, boolean dimensions, boolean pixels, boolean retained,
                              boolean unchanged, String detail) { }

    private static final class GutterGraph {
        final Kept.Pool pool = new Kept.Pool();
        VBox frame, page;
        Label label;
        Region filler;
        ScrollPane body;
    }

    private record GutterShot(List<String> signature, int[] pixels, Bounds viewport, Bounds page,
                              double contentHeight, boolean vertical) { }

    /** An isolated bench calls the real frameOver; controls alone replace its policy with AS_NEEDED. */
    public GutterProof governmentGutterProbe() throws Exception {
        ensureWindow();
        ui.currentScreen = "showGovernmentMenu";
        ui.governmentScreen.govPage = "Spending";
        Method frameOver = GovernmentScreen.class.getDeclaredMethod("frameOver", VBox.class, VBox.class);
        frameOver.setAccessible(true);
        var bodyField = GovernmentScreen.class.getDeclaredField("body");
        bodyField.setAccessible(true);
        GutterGraph measure = new GutterGraph();
        gutterDraw(measure, "i", 0, ScrollPane.ScrollBarPolicy.NEVER, frameOver, bodyField);
        double wide = measure.body.getViewportBounds().getWidth();
        gutterDraw(measure, "i", 0, ScrollPane.ScrollBarPolicy.ALWAYS, frameOver, bodyField);
        double narrow = measure.body.getViewportBounds().getWidth(), gutter = wide - narrow;
        String text = null;
        double low = 0, high = 0;
        for (int words = 1; words <= 512; words++) {
            String candidate = "i ".repeat(words);
            measure.label.setText(candidate);
            double a = measure.page.prefHeight(wide), b = measure.page.prefHeight(narrow);
            if (b > a) { text = candidate; low = a; high = b; break; }
        }
        if (!(gutter > 0) || text == null)
            return new GutterProof(false, false, false, false, false, "No actual native gutter/wrap boundary: " + gutter);
        double foot = ((Region) measure.body.getContent()).getInsets().getTop()
                + ((Region) measure.body.getContent()).getInsets().getBottom();
        double filler = measure.body.getViewportBounds().getHeight() / 2;
        double target = filler + (low + high) / 2 + foot, delta = high - low;
        double skin = measure.body.getInsets().getTop() + measure.body.getInsets().getBottom();
        ui.menuScroller.resize(WIDTH, target + skin + measure.frame.getHeight() + GovernmentScreen.STAGE_REST);
        double shortFill = Math.max(0, filler - 2 * delta), tallFill = filler + 2 * delta;
        GutterGraph controlShort = new GutterGraph(), controlTall = new GutterGraph();
        gutterDraw(controlShort, text, shortFill, ScrollPane.ScrollBarPolicy.AS_NEEDED, frameOver, bodyField);
        gutterFill(controlShort.filler, filler); passes(); settle();
        GutterShot cw = gutterShot(controlShort);
        gutterDraw(controlTall, text, tallFill, ScrollPane.ScrollBarPolicy.AS_NEEDED, frameOver, bodyField);
        gutterFill(controlTall.filler, filler); passes(); settle();
        GutterShot cn = gutterShot(controlTall);
        boolean controls = !cw.vertical() && cn.vertical()
                && cw.viewport().getWidth() > cn.viewport().getWidth()
                && cw.contentHeight() < cw.viewport().getHeight() && cn.contentHeight() > cn.viewport().getHeight()
                && !cw.signature().equals(cn.signature());
        GutterGraph keptShort = new GutterGraph(), keptTall = new GutterGraph();
        gutterDraw(keptShort, text, shortFill, null, frameOver, bodyField);
        var shortNodes = nodesOnPage();
        gutterDraw(keptTall, text, tallFill, null, frameOver, bodyField);
        var tallNodes = nodesOnPage();
        boolean dimensions = true, pictures = true, retained = true, unchanged = true;
        for (double height : new double[]{filler, shortFill, tallFill}) {
            gutterDraw(keptShort, text, height, null, frameOver, bodyField);
            GutterShot a = gutterShot(keptShort);
            retained &= shortNodes.equals(nodesOnPage()) && keptShort.pool.lastMade() == 0;
            gutterDraw(keptShort, text, height, null, frameOver, bodyField);
            GutterShot again = gutterShot(keptShort);
            unchanged &= a.signature().equals(again.signature()) && java.util.Arrays.equals(a.pixels(), again.pixels())
                    && shortNodes.equals(nodesOnPage()) && keptShort.pool.lastMade() == 0;
            gutterDraw(keptTall, text, height, null, frameOver, bodyField);
            GutterShot b = gutterShot(keptTall);
            retained &= tallNodes.equals(nodesOnPage()) && keptTall.pool.lastMade() == 0;
            gutterDraw(keptTall, text, height, null, frameOver, bodyField);
            GutterShot bAgain = gutterShot(keptTall);
            unchanged &= b.signature().equals(bAgain.signature()) && java.util.Arrays.equals(b.pixels(), bAgain.pixels())
                    && tallNodes.equals(nodesOnPage()) && keptTall.pool.lastMade() == 0;
            GutterGraph fresh = new GutterGraph();
            gutterDraw(fresh, text, height, null, frameOver, bodyField);
            GutterShot c = gutterShot(fresh);
            dimensions &= a.vertical() && b.vertical() && c.vertical() && a.signature().equals(b.signature()) && a.signature().equals(c.signature())
                    && a.viewport().equals(b.viewport()) && a.viewport().equals(c.viewport())
                    && a.page().equals(b.page()) && a.page().equals(c.page());
            pictures &= java.util.Arrays.equals(a.pixels(), b.pixels()) && java.util.Arrays.equals(a.pixels(), c.pixels());
        }
        return new GutterProof(controls, dimensions, pictures, retained, unchanged,
                "native gutter=" + gutter + " wrap=" + low + "/" + high + " target=" + target
                + " controls viewport=" + cw.viewport() + "/" + cn.viewport()
                + " content=" + cw.contentHeight() + "/" + cn.contentHeight());
    }

    private void gutterDraw(GutterGraph graph, String text, double height, ScrollPane.ScrollBarPolicy control,
                            Method frameOver, java.lang.reflect.Field bodyField) throws Exception {
        Kept.draw(graph.pool, () -> {
            graph.frame = Kept.scope("frame", () -> Kept.column(0, Kept.label("Government gutter")));
            graph.page = Kept.scope("page", () -> {
                VBox page = Pieces.widePage();
                page.setSpacing(0);
                graph.label = Kept.label(text);
                graph.label.setWrapText(true);
                graph.label.setMinWidth(0);
                graph.label.setMaxWidth(Double.MAX_VALUE);
                graph.filler = Kept.of(Region.class, Region::new);
                gutterFill(graph.filler, height);
                page.getChildren().setAll(graph.label, graph.filler);
                return page;
            });
            try {
                frameOver.invoke(ui.governmentScreen, graph.frame, graph.page);
                graph.body = (ScrollPane) bodyField.get(ui.governmentScreen);
                if (control != null) graph.body.setVbarPolicy(control);
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        });
        passes();
        settle();
    }

    private static void gutterFill(Region filler, double height) {
        filler.setMinHeight(height); filler.setPrefHeight(height); filler.setMaxHeight(height);
    }

    private GutterShot gutterShot(GutterGraph graph) {
        boolean vertical = graph.body.lookupAll(".scroll-bar").stream()
                .anyMatch(n -> n instanceof javafx.scene.control.ScrollBar b
                        && b.getOrientation() == javafx.geometry.Orientation.VERTICAL && b.isVisible());
        return new GutterShot(signature(), pixels(), graph.body.getViewportBounds(), graph.page.getLayoutBounds(),
                graph.body.getContent().getLayoutBounds().getHeight(), vertical);
    }

    /** KS1-Gov's probe: what each state's draw made new and what its unchanged redraw made, and the page's signature, kept beside built new. */
    public record RowsProbe(List<List<String>> signatures, int[] made, int[] madeAgain) { }

    /**
     * KS1-Gov: the pieces the Government Overview's lines come and go in - the ring's arcs and its key's rows (a slice a line), the
     * bridge's steps (a step a line, the ones at nothing left out) and the treasury statement's rows - told states in which the same lines
     * leave and come back, as a tax's slice and a month's paper raised and repaid do: the nodes each draw made, the nodes its unchanged
     * redraw made, and the page's signature beside a page built new's. The first state draws the lines of a quiet month; the second the
     * lines come (made once: it is the first time); the third they go; the fourth they come back (made none: they are kept); the fifth
     * is the fourth again; the sixth brings one line back and two lines never seen (made: those two alone).
     */
    public RowsProbe governmentRowsProbe() throws Exception {
        String[][] ringStates = {{"Income tax", "Property tax"}, {"Income tax", "Property tax", "Sales tax", "Land sold"},
                {"Income tax", "Property tax"}, {"Income tax", "Property tax", "Sales tax", "Land sold"},
                {"Income tax", "Property tax", "Sales tax", "Land sold"}, {"Income tax", "Sales tax", "Central bank remittance"}};
        String[][] stepStates = {{"Interest that was no cash"}, {"Interest that was no cash", "Raised by issuing paper", "Principal repaid"},
                {"Interest that was no cash"}, {"Interest that was no cash", "Raised by issuing paper", "Principal repaid"},
                {"Interest that was no cash", "Raised by issuing paper", "Principal repaid"},
                {"Interest that was no cash", "Arrears paid down"}};
        int n = ringStates.length;
        int[] made = new int[n], madeAgain = new int[n];
        List<List<String>> out = new ArrayList<>();
        Kept.Pool pool = new Kept.Pool();
        VBox page = new VBox();
        Pane host = probeHost(page, 1000, 900);
        for (int i = 0; i < n; i++) {
            final int at = i;
            Runnable draw = () -> page.getChildren().setAll(governmentRows(ringStates[at], stepStates[at]));
            Kept.draw(pool, draw);
            made[i] = pool.lastMade();
            passes(host.getScene(), host);
            Kept.draw(pool, draw);
            madeAgain[i] = pool.lastMade();
            passes(host.getScene(), host);
            Kept.Pool pool2 = new Kept.Pool();
            VBox page2 = new VBox();
            Pane host2 = probeHost(page2, 1000, 900);
            Kept.draw(pool2, () -> page2.getChildren().setAll(governmentRows(ringStates[at], stepStates[at])));
            passes(host2.getScene(), host2);
            out.add(signLines(page));
            out.add(signLines(page2));
        }
        return new RowsProbe(out, made, madeAgain);
    }

    /**
     * KPZ1's probe of one move: a waterfall's rows kept from one walk and handed another, beside the other walk built new - where the
     * axis stood after the first walk, the kept axis's translateX and the fresh one's, the first signature line that parts, the first node and
     * property whose bits part and the first whose bounds part (null where none does), whether the pixels are one, and what an unchanged
     * redraw made.
     */
    public record WalkAxisMove(double fromAxis, double keptAxis, double freshAxis, String signatureDifference, String bitsDifference,
                               String boundsDifference, boolean samePixels, int madeAgain) { }

    /** KPZ1's probe: a walk below zero kept and handed one that never is and a zero range, each beside the walk built new, and the two controls that do part. */
    public record WalkAxisProbe(WalkAxisMove neverBelow, WalkAxisMove zeroRange, WalkAxisMove control, WalkAxisMove moved) { }

    /** What one comparison of a kept waterfall page with one built new found: signature, bits, bounds, pixels. */
    private record WalkSame(String signature, String bits, String bounds, boolean pixels) { }

    /** The money the walks of walkAxisProbe() are made of, and the width a page gives a figure beside the name and the bar. */
    private static final double WALK_UNIT = 100, WALK_FIGURE_ROOM = 100;

    /** The names of what bitDifference() compares: a node's look, a region's size beyond it, a node's bounds in its parent. */
    private static final String[] LOOK_PROPERTIES = {"translateX", "translateY", "translateZ", "layoutX", "layoutY", "scaleX", "scaleY", "scaleZ", "rotate", "opacity"},
            SIZE_PROPERTIES = {"minWidth", "prefWidth", "maxWidth", "minHeight", "prefHeight", "maxHeight"},
            BOUNDS_PROPERTIES = {"minX", "minY", "minZ", "width", "height", "depth"};

    /**
     * KPZ1: the Bank's Profit page draws a waterfall's rows (WalkRows) whose one-pixel axis stands at the walk's zero line. Three walks of
     * one name each, in units of money: below zero (a gain, a larger loss, a negative total: its axis stands right of the bar's edge), one
     * that never goes below zero (its zero line at the edge) and a zero range (every amount nothing); and a fourth, below zero by another
     * low, the control. Each move draws the first walk kept, hands the second to the same pool, lays out, draws it again unchanged (made
     * none), and compares the page with the second walk drawn once on a page of its own (signature, bits, bounds, pixels). A move is a
     * pool of its own. The control hands the fourth walk and compares with the one that never goes below zero: an axis kept somewhere else.
     * The moved control hands the one that never goes below zero, then sets its axis's translateX to a pixel (kept inside the bar, as WalkRows
     * keeps its own) and nothing else, and compares with the same walk built new: only the axis moved; it is not drawn again (made
     * -1).
     */
    public WalkAxisProbe walkAxisProbe() throws Exception {
        List<Pieces.Step> below = walkOf(2, -5), deeper = walkOf(1, -5), never = walkOf(5, -2), none = walkOf(0, 0);
        return new WalkAxisProbe(walkAxisMove(below, never, never, false), walkAxisMove(below, none, none, false),
                walkAxisMove(below, deeper, never, false), walkAxisMove(below, never, never, true));
    }

    /** A walk of the names every month has - takings, costs, the profit as a total - the takings and the costs in units of WALK_UNIT. */
    private static List<Pieces.Step> walkOf(double takings, double costs) {
        return List.of(Pieces.Step.of("Takings", takings * WALK_UNIT, Palette.GOOD), Pieces.Step.of("Costs", costs * WALK_UNIT, Palette.BAD),
                Pieces.Step.total("Profit", (takings + costs) * WALK_UNIT, Palette.TEXT_HEAD));
    }

    private static Node walkPage(List<Pieces.Step> steps) {
        return Kept.scope("walk", () -> WalkRows.rows(steps, v -> String.format(Locale.ROOT, "%.0f", v)));
    }

    private WalkAxisMove walkAxisMove(List<Pieces.Step> from, List<Pieces.Step> to, List<Pieces.Step> built, boolean nudge) throws Exception {
        double wide = WalkRows.NAME + WalkRows.BAR + WALK_FIGURE_ROOM;
        Kept.Pool pool = new Kept.Pool();
        VBox page = new VBox();
        Pane host = probeHost(page, wide, 400);
        Kept.draw(pool, () -> page.getChildren().setAll(walkPage(from)));
        passes(host.getScene(), host);
        double fromAxis = walkAxisOf(page).getTranslateX();
        Kept.draw(pool, () -> page.getChildren().setAll(walkPage(to)));
        passes(host.getScene(), host);
        Kept.Pool pool2 = new Kept.Pool();
        VBox page2 = new VBox();
        Pane host2 = probeHost(page2, wide, 400);
        Kept.draw(pool2, () -> page2.getChildren().setAll(walkPage(built)));
        passes(host2.getScene(), host2);
        if (nudge) {
            walkAxisOf(page).setTranslateX(Math.min(1, WalkRows.BAR - 1));
            passes(host.getScene(), host);
        }
        WalkSame drawn = walkAgainst(host, host2);
        double keptAxis = walkAxisOf(page).getTranslateX(), freshAxis = walkAxisOf(page2).getTranslateX();
        if (nudge) return new WalkAxisMove(fromAxis, keptAxis, freshAxis, drawn.signature(), drawn.bits(), drawn.bounds(), drawn.pixels(), -1);
        Kept.draw(pool, () -> page.getChildren().setAll(walkPage(to)));
        int made = pool.lastMade();
        passes(host.getScene(), host);
        WalkSame again = walkAgainst(host, host2);
        return new WalkAxisMove(fromAxis, keptAxis, freshAxis, drawn.signature() != null ? drawn.signature() : again.signature(),
                drawn.bits() != null ? drawn.bits() : again.bits(), drawn.bounds() != null ? drawn.bounds() : again.bounds(),
                drawn.pixels() && again.pixels(), made);
    }

    private static WalkSame walkAgainst(Pane kept, Pane fresh) {
        return new WalkSame(lineDifference(signLines(kept), signLines(fresh)), bitDifference(kept, fresh, "", 0, false),
                bitDifference(kept, fresh, "", 0, true), java.util.Arrays.equals(pixelsOf(kept), pixelsOf(fresh)));
    }

    /** The first line of a signature that parts from the other's, both told, or how many lines each has; null where the two are one. */
    private static String lineDifference(List<String> kept, List<String> fresh) {
        for (int i = 0; i < Math.min(kept.size(), fresh.size()); i++) {
            if (!kept.get(i).equals(fresh.get(i))) return "line " + i + " kept [" + kept.get(i) + "] against built new [" + fresh.get(i) + "]";
        }
        return kept.size() == fresh.size() ? null : kept.size() + " lines kept against " + fresh.size() + " built new";
    }

    /** The one-pixel axis of a waterfall's first row: the first region under the node that is styled in the axis's edge colour. */
    private static Region walkAxisOf(Node n) {
        Region axis = findWalkAxis(n);
        if (axis == null) throw new IllegalStateException("no waterfall axis under " + n);
        return axis;
    }

    private static Region findWalkAxis(Node n) {
        if (n instanceof Region r && r.getStyle() != null && r.getStyle().contains(Palette.EDGE)) return r;
        if (n instanceof javafx.scene.Parent p) {
            for (Node k : p.getChildrenUnmodifiable()) {
                Region found = findWalkAxis(k);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * The first node, walked in one order through two trees, whose look and size (or, for bounds, its boundsInParent) parts from the
     * other's by a bit of a double (-0.0 is not 0.0), as "path property kept against built new"; null where none does.
     */
    private static String bitDifference(Node kept, Node fresh, String path, int at, boolean bounds) {
        String here = path + "/" + kept.getClass().getSimpleName() + "[" + at + "]";
        if (kept.getClass() != fresh.getClass()) return here + " is a " + fresh.getClass().getSimpleName() + " in the page built new";
        double[] a = bitsOf(kept, bounds), b = bitsOf(fresh, bounds);
        for (int i = 0; i < a.length; i++) {
            if (Double.doubleToRawLongBits(a[i]) == Double.doubleToRawLongBits(b[i])) continue;
            String name = bounds ? BOUNDS_PROPERTIES[i] : i < LOOK_PROPERTIES.length ? LOOK_PROPERTIES[i] : SIZE_PROPERTIES[i - LOOK_PROPERTIES.length];
            return here + " " + (bounds ? "bounds " : "") + name + " " + a[i] + " against " + b[i];
        }
        if (kept instanceof javafx.scene.Parent pk && fresh instanceof javafx.scene.Parent pf) {
            List<Node> ka = pk.getChildrenUnmodifiable(), kb = pf.getChildrenUnmodifiable();
            if (ka.size() != kb.size()) return here + " has " + ka.size() + " children, " + kb.size() + " in the page built new";
            for (int i = 0; i < ka.size(); i++) {
                String d = bitDifference(ka.get(i), kb.get(i), here, i, bounds);
                if (d != null) return d;
            }
        }
        return null;
    }

    private static double[] bitsOf(Node n, boolean bounds) {
        if (bounds) {
            Bounds at = n.getBoundsInParent();
            return new double[]{at.getMinX(), at.getMinY(), at.getMinZ(), at.getWidth(), at.getHeight(), at.getDepth()};
        }
        double[] look = {n.getTranslateX(), n.getTranslateY(), n.getTranslateZ(), n.getLayoutX(), n.getLayoutY(), n.getScaleX(), n.getScaleY(),
                n.getScaleZ(), n.getRotate(), n.getOpacity()};
        if (!(n instanceof Region r)) return look;
        double[] out = java.util.Arrays.copyOf(look, look.length + SIZE_PROPERTIES.length);
        double[] size = {r.getMinWidth(), r.getPrefWidth(), r.getMaxWidth(), r.getMinHeight(), r.getPrefHeight(), r.getMaxHeight()};
        System.arraycopy(size, 0, out, look.length, size.length);
        return out;
    }

    private static Node governmentRows(String[] lines, String[] steps) {
        List<Pieces.Slice> slices = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) slices.add(new Pieces.Slice(lines[i], 100 + 40 * i, Palette.CATEGORIES[i % Palette.CATEGORIES.length]));
        Node ring = Pieces.splitRing(slices, "taken in", "D$1.2T", Palette.TEXT_HEAD, 180, null);
        Node key = Pieces.ringKey(slices, 260, null);
        List<Pieces.BridgeStep> col = new ArrayList<>();
        for (int i = 0; i < steps.length; i++) col.add(Pieces.BridgeStep.of(steps[i], (i % 2 == 0 ? 1 : -1) * (50 + 30 * i), Icons.FINANCES));
        List<Pieces.Anchor> anchors = List.of(new Pieces.Anchor("EARNED", Icons.COIN, "D$1.0T", "the header's figure", null, null),
                new Pieces.Anchor("BANKED", Icons.FINANCES, "D$1.1T", "the cash", null, null));
        Node bridge = Pieces.bridge(anchors, List.of(col), v -> String.format(Locale.ROOT, "%,.0f", v), Palette.MONEY, Palette.MONEY_DARK, 5,
                new java.util.HashSet<>(), "probe", () -> { });
        javafx.scene.layout.GridPane grid = Kept.grid();
        int row = 0;
        for (String step : steps) row = GovernmentScreen.moved(grid, row, step, 12.5, false);
        return Kept.column(8, Kept.row(8, ring, key), bridge, grid);
    }

    /**
     * KS1-Gov: the rows a scope parks are the ones last asked for. A page whose lines recur (fourteen, asked every fourth draw) and whose other
     * lines are asked once and never again (a step named with its figure, "Bought land with D$12.4M of reserves": a key a draw each), over
     * three times the most a scope parks. Returns the nodes the draws that ask for the recurring lines made beyond the one-off's own: 0
     * when every recurring line was kept (a one-off's are never asked for again, so they are what a full scope lets go) and the number of
     * recurring lines made anew when the scope let go the wrong ones, then the one-offs parked in all and the most a scope parks.
     */
    private static final String[] RECURRING_LINES = {"Raised by issuing paper", "Principal repaid", "Interest that was no cash",
            "Gain (loss) on paper bought back", "Inflation uplift not yet paid", "Exchange gain (loss) that was no cash", "Arrears paid down",
            "Not accounted for", "Sales tax", "Business tax", "Income tax", "Property tax", "Central bank remittance", "Land sold"};

    public int[] parkedCullProbe() {
        Kept.Pool pool = new Kept.Pool();
        VBox page = new VBox();
        int excess = 0, draws = 3 * Kept.PARKED_MAX;
        for (int d = 0; d < draws; d++) {
            final int at = d;
            Kept.draw(pool, () -> {
                List<Node> rows = new ArrayList<>();
                if (at % 4 == 0) {
                    for (String line : RECURRING_LINES) rows.add(Kept.parkedScope(line, () -> Kept.label(line)));
                }
                String once = "Bought land with D$" + (12 + at) + ".4M of reserves";
                rows.add(Kept.parkedScope(once, () -> Kept.label(once)));
                page.getChildren().setAll(rows);
            });
            if (at % 4 == 0 && at > 0) excess += pool.lastMade() - 1;
        }
        return new int[]{excess, draws, Kept.PARKED_MAX};
    }

    /** KL1's quantum probe: what a face's drift does to a bar, against the picture's own quantum. */
    public record LadderQuantum(double quantum, double tinyPx, double bigPx, boolean tinyKept, boolean tinyEqualsNew, boolean bigRedrawn,
                                boolean bigEqualsNew) { }

    /**
     * KL1: one holder's face moved so that its bar moves by a hundredth of a pixel (under FinancesScreen.BuybackLadder.PIXEL_QUANTUM: the ladder
     * is the picture it was, the nodes it held) and by half a pixel (over it: it is drawn again), each equal to a ladder built new and told the
     * same quote. The faces are written to a tenth of a trillion, so only the bar can tell the quotes apart.
     */
    public LadderQuantum ladderQuantumProbe() throws Exception {
        java.util.function.DoubleFunction<String> money = v -> String.format(Locale.ROOT, "D$%.1fT", v / 1e12);
        FinancesScreen.BuybackLadder kept = new FinancesScreen.BuybackLadder();
        Pane host = probeHost(kept, 1000, 400);
        kept.set(ladderQuote(1, false, 1, 0), 98.5, money);
        passes(host.getScene(), host);
        double plot = Math.max(FinancesScreen.BuybackLadder.LEAST_W, kept.getWidth()) - FinancesScreen.BuybackLadder.LEFT
                - FinancesScreen.BuybackLadder.FACE_ROOM - FinancesScreen.BuybackLadder.MARKS;
        double biggest = 5.0e11;
        // A hundredth of a pixel the way that keeps the bar in the cell of the quantum it is in (the bar's snap is a round, and a hundredth can cross a cell's edge).
        double q = FinancesScreen.BuybackLadder.PIXEL_QUANTUM, was = plot * 4.1e11 / biggest;
        double tiny = Math.round((was + .01) / q) == Math.round(was / q) ? .01 : -.01;
        double tinyAdd = tiny / plot * biggest, bigAdd = .5 / plot * biggest;
        List<Node> first = new ArrayList<>(kept.getChildren());
        kept.set(ladderQuote(1, false, 1, tinyAdd), 98.5, money);
        passes(host.getScene(), host);
        boolean tinyKept = first.equals(kept.getChildren());
        FinancesScreen.BuybackLadder fresh = new FinancesScreen.BuybackLadder();
        Pane host2 = probeHost(fresh, 1000, 400);
        fresh.set(ladderQuote(1, false, 1, tinyAdd), 98.5, money);
        passes(host2.getScene(), host2);
        boolean tinyEquals = pictureSignature(kept).equals(pictureSignature(fresh));
        kept.set(ladderQuote(1, false, 1, bigAdd), 98.5, money);
        passes(host.getScene(), host);
        boolean bigRedrawn = !first.equals(kept.getChildren());
        FinancesScreen.BuybackLadder fresh2 = new FinancesScreen.BuybackLadder();
        Pane host3 = probeHost(fresh2, 1000, 400);
        fresh2.set(ladderQuote(1, false, 1, bigAdd), 98.5, money);
        passes(host3.getScene(), host3);
        boolean bigEquals = pictureSignature(kept).equals(pictureSignature(fresh2));
        return new LadderQuantum(FinancesScreen.BuybackLadder.PIXEL_QUANTUM, .01, .5, tinyKept, tinyEquals, bigRedrawn, bigEquals);
    }
}
