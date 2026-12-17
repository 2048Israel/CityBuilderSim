package ham.citybuildersim.ui;

import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingVisual;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CameraPath;
import ham.citybuildersim.CityMap;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.Game;
import ham.citybuildersim.InputLog;
import ham.citybuildersim.MapBuildings;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.Sector;
import ham.citybuildersim.Sectors;
import ham.citybuildersim.TilePainter;
import ham.citybuildersim.World;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Region;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the
 * canvas clicked where it is drawn, and the card, the lit set and their words read as they stand.
 *
 * <p>WHY BESIDE FrameBench. FrameBench presses the frame; this presses the map in it, on the same window ({@link #frame}).
 */
public final class MapBench {

    /** The scale the buildings are clicked at, and the card's picture (px a plot): near, with the buildings one by one. */
    public static final double NEAR = 8;

    /** The scale a business's works are pictured at (px a plot): the middle view. */
    private static final double MIDDLE = 5;

    /**
     * How long the map's worker is waited for (ms), PagePictures' own: 8 s was not enough on a full PC, the worker being
     * at the lowest priority (2026-11-30, MapHooksCheck red on "the map's plans are not drawn").
     */
    private static final long WORK_WAIT_MS = 180_000;

    /** How many looks in a row (LOOK_MS apart) find the worker idle and no frame drawn before a building the map does not say is given up. */
    private static final int STILL_LOOKS = 25;

    /** Between two looks at the map while it is waited for (ms). */
    private static final int LOOK_MS = 40;

    /** A press's frames and layout (ms). */
    private static final int SETTLE_MS = 120;

    public final FrameBench frame;
    private final Game g;
    private final UserInterface ui;

    public MapBench(Game g) throws Exception {
        this.g = g;
        frame = new FrameBench(g);
        ui = frame.ui();
    }

    /* ----- the dials and the words a check asserts against ----- */

    public static int legendRows() { return MapCards.LEGEND_ROWS; }
    public static double panelWidth() { return Frame.PANEL_WIDTH; }
    public static String money(double v) { return Money.money(v); }
    public static String people(double v) { return Money.people(v); }
    public static String figure(BuildCard.Figures f) { return MapCards.figureWords(f); }
    public static String owner(MapBuildings.Card c) { return MapCards.ownerWords(c); }
    /** How much of the map's picture the dark fill takes while a set is lit (MapLit.DIM_ALPHA), and the colour it goes to as "#rrggbb". */
    public static double dimAlpha() { return MapLit.DIM_ALPHA; }
    public static String dimColour() { return Palette.PANEL; }
    public static String pct(double share) { return BuildScreen.pct(share); }
    /** Construction's screen name and its Pull down level, which the card's Pull down lands on. */
    public static String constructionScreen() { return ConstructionScreen.SCREEN; }
    public static String pullDownLevel() { return ConstructionScreen.PULL_DOWN; }
    /** An investors' card's figures as the sector page says them (SectorScreen's own functions): KEPT, and the account with what it owes. */
    public static String sectorKept(Game g, Sector s) { return SectorScreen.m(g.getSectorBooks().get(s).netIncome()); }
    public static String sectorAccount(Game g, Sector s) {
        ham.citybuildersim.SectorBooks.SectorMonth now = g.getSectorBooks().get(s);
        return SectorScreen.m(now.cash()) + " · " + SectorScreen.owesFigure(now);
    }
    /** The builders' queue in months as Construction's page reads it, NaN where it is stalled. */
    public static double queueMonths(Game g) { return ConstructionScreen.queueMonths(g); }
    /** The words the lit card gives the queue after the sites ("14 mo", or "" where none): Construction's own. */
    public static String queueWords(Game g) { return ConstructionScreen.queueWords(g); }
    /** The need the card says a city's building serves, as the sidebar's circle says it: "Schools" and "100%"; null where none. */
    public static String[] needServed(Game g, BuildingsTemplate t) {
        ham.citybuildersim.CityNeeds.Ring r = MapBuildings.served(g, t, SummaryScreen.WORDS);
        return r == null ? null : new String[] { r.circle().word() + ", the need", r.figure() };
    }
    /** The sector page's gate that cuts most and its share, as the card says them: {words, share}; null where the card leads with another figure. */
    public static String[] runsOf(Sector s) {
        MapCards.Runs r = MapCards.runsOf(s);
        return r == null ? null : new String[] { r.figure(), r.words(), r.cut() };
    }

    private <T> T fx(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    private void act(Runnable r) throws Exception {
        fx(() -> { r.run(); return null; });
        settle();
    }

    private void settle() throws Exception {
        for (int i = 0; i < 3; i++) {
            Thread.sleep(SETTLE_MS / 3);
            fx(() -> {
                if (ui.frame.ground.getScene() != null) {
                    ui.frame.ground.getScene().getRoot().applyCss();
                    ui.frame.ground.getScene().getRoot().layout();
                }
                return null;
            });
        }
    }

    private MapView map() { return ui.landScreen.mapView(); }

    /** The window, and its parts that stand only where it is shown: the frame, the alerts' row, the needs' bar, the cards, the lit set and the map. */
    public UserInterface window() { return ui; }
    public List<Object> shownParts() { return List.of(ui.frame, ui.frame.alerts, ui.frame.needs, ui.frame.cards, ui.frame.ticket, map().lit(), map()); }

    /* ----- the map ----- */

    /** How many times the districts are walked for a map's plans: a plan waits for its neighbours' and a band's packing for its plans. */
    private static final int PLAN_PASSES = 6;

    /** A map's every plan drawn, where none is on a worker's hands: whether they all are. */
    public static boolean plan(CityMap m) {
        TilePainter.Input in = new TilePainter.Input();
        boolean planned = false;
        for (int pass = 0; pass < PLAN_PASSES && !planned; pass++) {
            planned = true;
            for (CityMap.District d : m.districts()) {
                if (m.planned(d)) continue;
                long[] from = m.originOf(d);
                m.tileInput(Math.floorDiv(from[0], World.TILE), Math.floorDiv(from[1], World.TILE), in);
                planned &= m.planned(d);
            }
        }
        return planned;
    }

    /** Every building of the kinds wanted in the plans a map has drawn. */
    public static List<CityMap.Standing> standing(CityMap m, boolean[] wanted) {
        List<CityMap.Standing> out = new ArrayList<>();
        for (CityMap.District d : m.districts()) m.standingIn(d, wanted, out);
        m.standingApart(wanted, out);
        return out;
    }

    /** Every building of the kinds wanted that the city's map draws. */
    public List<CityMap.Standing> all(boolean[] wanted) throws Exception {
        // The window's worker may have a plan in hand: it is drawn when the map takes it.
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        while (!fx(() -> plan(g.getCityMap())) && System.currentTimeMillis() < until) Thread.sleep(LOOK_MS);
        return fx(() -> {
            if (!plan(g.getCityMap())) throw new IllegalStateException("the map's plans are not drawn");
            return standing(g.getCityMap(), wanted);
        });
    }

    /** The view put on a plot at a scale. */
    public void lookAt(double x, double y, double scale) throws Exception { act(() -> map().lookAt(x, y, scale)); }

    /** The view put on a building, its tile waited for: the point of the canvas where the map says the building is, or null when it says it nowhere in its box. */
    public double[] show(CityMap.Standing s, double scale) throws Exception {
        lookAt(s.x() + s.w() / 2.0, s.y() + s.h() / 2.0, scale);
        long until = System.currentTimeMillis() + WORK_WAIT_MS, last = Long.MIN_VALUE;
        int still = 0;
        while (still < STILL_LOOKS && System.currentTimeMillis() < until) {
            boolean idle = MapView.WORKER.getQueue().isEmpty() && MapView.WORKER.getActiveCount() == 0;
            double[] at = fx(() -> pointOn(s));
            if (at != null) return at;
            long frames = fx(() -> map().framesDrawn());
            still = idle && frames == last ? still + 1 : 0;
            last = frames;
            Thread.sleep(LOOK_MS);
        }
        return null;
    }

    private double[] pointOn(CityMap.Standing s) {
        MapFrame f = map().planeFrame();
        if (f == null) return null;
        for (long y = s.y(); y < s.y() + s.h(); y++) {
            for (long x = s.x(); x < s.x() + s.w(); x++) {
                double sx = f.screenX(x + 0.5), sy = f.screenY(y + 0.5);
                CityMap.Standing at = map().buildingAt(sx, sy);
                if (at != null && at.type() == s.type() && at.holds(x, y)) return new double[] { sx, sy };
            }
        }
        return null;
    }

    /** A point of the canvas in view where the map draws no building, or null. */
    public double[] bareGround() throws Exception { return bareGround(40); }

    /** The same from the canvas x given rightwards: past the panel's page (pageRight()), where a player's click beside it lands (UX18). */
    public double[] bareGround(double fromX) throws Exception {
        return fx(() -> {
            MapFrame f = map().planeFrame();
            for (double sy = 40; sy < f.height() - 40; sy += 17) {
                for (double sx = fromX; sx < f.width() - 200; sx += 17) if (map().buildingAt(sx, sy) == null) return new double[] { sx, sy };
            }
            return null;
        });
    }

    /** The building the map says is at a point of the canvas. */
    public CityMap.Standing buildingAt(double sx, double sy) throws Exception { return fx(() -> map().buildingAt(sx, sy)); }

    /** The canvas clicked at a point, as the mouse does: pressed and let go. */
    public void click(double sx, double sy) throws Exception {
        act(() -> {
            Canvas c = canvas();
            // An event is sent in the scene's own coordinates: the node's are worked out from them.
            javafx.geometry.Point2D at = c.localToScene(sx, sy);
            for (EventType<MouseEvent> t : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED)) {
                Event.fireEvent(c, mouse(t, at.getX(), at.getY(), t == MouseEvent.MOUSE_PRESSED));
            }
        });
    }

    /** The view put on a plot and the canvas clicked at a point before a frame is drawn: the click is in a view the log's poll has not seen. */
    public void lookAndClick(double x, double y, double scale, double sx, double sy) throws Exception {
        fx(() -> { map().lookAt(x, y, scale); return null; });
        click(sx, sy);
    }

    /** The wheel turned at a point of the canvas, a notch an event (positive closer), as the mouse does. */
    public void wheel(double sx, double sy, int notches) throws Exception {
        act(() -> {
            Canvas c = canvas();
            javafx.geometry.Point2D at = c.localToScene(sx, sy);
            for (int i = 0; i < Math.abs(notches); i++) {
                double dy = 40 * Integer.signum(notches);
                Event.fireEvent(c, new ScrollEvent(ScrollEvent.SCROLL, at.getX(), at.getY(), 0, 0, false, false, false, false, false, false, 0, dy, 0, dy,
                        ScrollEvent.HorizontalTextScrollUnits.NONE, 0, ScrollEvent.VerticalTextScrollUnits.NONE, 0, 0, null));
            }
        });
    }

    /** The ground dragged from a point by (dx, dy), as the mouse does: half of it and the whole in one frame - the log keeps the first alone - then, a frame later, a point where it already is, which the log keeps too. */
    public void drag(double sx, double sy, double dx, double dy) throws Exception {
        dragging(MouseEvent.MOUSE_PRESSED, sx, sy);
        fx(() -> {
            fireDrag(MouseEvent.MOUSE_DRAGGED, sx + dx / 2, sy + dy / 2);
            fireDrag(MouseEvent.MOUSE_DRAGGED, sx + dx, sy + dy);
            return null;
        });
        settle();
        dragging(MouseEvent.MOUSE_DRAGGED, sx + dx, sy + dy);
        dragging(MouseEvent.MOUSE_RELEASED, sx + dx, sy + dy);
    }

    private void dragging(EventType<MouseEvent> type, double sx, double sy) throws Exception { act(() -> fireDrag(type, sx, sy)); }

    private void fireDrag(EventType<MouseEvent> type, double sx, double sy) {
        Canvas c = canvas();
        javafx.geometry.Point2D at = c.localToScene(sx, sy);
        Event.fireEvent(c, mouse(type, at.getX(), at.getY(), type != MouseEvent.MOUSE_RELEASED));
    }

    /** The window given the focus, as its peer tells it, whatever else the machine has in front: a window without it lets every key go (EDL1). */
    public void focus() throws Exception { act(() -> frame.focus(true)); }

    /** A key held for a time (ms), as the keyboard does. */
    public void hold(javafx.scene.input.KeyCode key, long ms) throws Exception {
        key(javafx.scene.input.KeyEvent.KEY_PRESSED, key);
        Thread.sleep(ms);
        key(javafx.scene.input.KeyEvent.KEY_RELEASED, key);
    }

    private void key(EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode key) throws Exception {
        act(() -> Event.fireEvent(canvas(), new javafx.scene.input.KeyEvent(type, "", "", key, false, false, false, false)));
    }

    /** A building the view draws and the point of the canvas it is at. */
    public record Found(CityMap.Standing building, double[] at) { }

    /** The smallest building of the view that is none of these and of a kind the city has, at a point where nothing lies over the canvas, its tile waited for; or null. */
    public Found find(Set<CityMap.Standing> not) throws Exception {
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        int tries = 0;
        while (System.currentTimeMillis() < until && tries++ < FIND_TRIES) {
            Found got = fx(() -> {
                Found best = null;
                Canvas c = canvas();
                for (double sy = FIND_STEP; sy < c.getHeight(); sy += FIND_STEP) {
                    for (double sx = FIND_STEP; sx < c.getWidth(); sx += FIND_STEP) {
                        CityMap.Standing s = map().buildingAt(sx, sy);
                        if (s == null || not.contains(s) || ui.game.getBuildingManager().getQuantity(s.type()) <= 0 || best != null && s.w() * s.h() >= best.building().w() * best.building().h()) continue;
                        javafx.geometry.Point2D at = c.localToScene(sx, sy);
                        if (ui.reenactor().pick(at.getX(), at.getY()) == c) best = new Found(s, new double[] { sx, sy });
                    }
                }
                return best;
            });
            if (got != null) return got;
            Thread.sleep(LOOK_MS);
        }
        return null;
    }

    /** How far apart the points find() looks at are (px), and how often it looks before it says there is none. */
    private static final double FIND_STEP = 7;
    private static final int FIND_TRIES = 100;

    private static MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down) {
        return new MouseEvent(type, x, y, 0, 0, MouseButton.PRIMARY, 1, false, false, false, false, down, false, false, true, false, true, null);
    }

    private Canvas canvas() {
        Canvas[] found = new Canvas[1];
        walk(ui.frame.ground, n -> { if (found[0] == null && n instanceof Canvas c) found[0] = c; });
        return found[0];
    }

    /** The canvas as drawn: {its width}, its pixels. */
    public int[][] picture() throws Exception {
        return fx(() -> {
            WritableImage img = canvas().snapshot(null, null);
            int w = (int) img.getWidth(), h = (int) img.getHeight();
            int[] px = new int[w * h];
            img.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), px, 0, w);
            return new int[][] { { w }, px };
        });
    }

    /** The view's centre and scale: {x, y, scale}; null on the globe. */
    public double[] view() throws Exception {
        return fx(() -> {
            MapFrame f = map().planeFrame();
            return f == null ? null : new double[] { f.centreX(), f.centreY(), f.scale() };
        });
    }

    /** A building's box on the canvas, {left, top, right, bottom}, or null when it is off the view. */
    public double[] boxOf(CityMap.Standing s) throws Exception {
        return fx(() -> map().planeFrame() == null ? null : MapLit.screenBox(map().planeFrame(), s));
    }

    /** The globe brought over the plane, its far tier (the city on Earth); lookAt() comes back from it. */
    public void toGlobe() throws Exception {
        act(() -> {
            double[] v = map().replayView();
            map().replayShowView(new CameraPath.View(true, v[1], v[2], GLOBE_KM_PX, 0));
        });
    }

    /** Far enough out that the globe's own picture is drawn, in km a pixel. */
    private static final double GLOBE_KM_PX = 12;

    /** The level the view is drawn at (MapFrame.level()); -1 on the globe. */
    public int level() throws Exception { return fx(() -> map().planeFrame() == null ? -1 : map().planeFrame().level()); }

    /* ----- the card ----- */

    /** The building whose card is open, or null. */
    public CityMap.Standing opened() throws Exception { return fx(() -> ui.frame.cards.opened()); }

    /** The building outlined in white, or null. */
    public CityMap.Standing marked() throws Exception { return fx(() -> map().lit().marked()); }

    /** The card's box on the canvas, {x, y, width, height}, or null while it is not shown. */
    public double[] cardBox() throws Exception { return fx(() -> placed(ui.frame.cards.card)); }

    /** The card's words, in order. */
    public List<String> cardWords() throws Exception { return fx(() -> words(ui.frame.cards.card)); }

    /** The card's icon, as its outline's path. */
    public String cardIcon() throws Exception {
        return fx(() -> {
            String[] found = new String[1];
            walk(ui.frame.cards.card, n -> { if (found[0] == null && n instanceof javafx.scene.shape.SVGPath p) found[0] = p.getContent(); });
            return found[0];
        });
    }

    /** The lit legend's box on the canvas, {x, y, width, height}, or null while it is not shown. */
    public double[] legendBox() throws Exception { return fx(() -> placed(ui.frame.cards.legend)); }

    /** The lit legend's words, in order. */
    public List<String> legendWords() throws Exception { return fx(() -> words(ui.frame.cards.legend)); }

    /**
     * The card's (false) or the lit legend's (true) words drawn shorter than their own (EdgeBench.cutOf: an ellipsis, or nothing where not even that
     * fits), as "the words -> as drawn", laid out first; empty where every word on it is whole (UX23: the lit card's line and its door were cut at 320 px).
     */
    public List<String> cutWords(boolean legend) throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            Node box = legend ? ui.frame.cards.legend : ui.frame.cards.card;
            if (!PagePictures.shown(box)) return out;
            box.applyCss();
            if (box instanceof Parent p) p.layout();
            walk(box, n -> {
                String cut = n.isVisible() ? EdgeBench.cutOf(n) : null;
                if (cut != null) out.add(((javafx.scene.control.Labeled) n).getText() + " -> " + cut);
            });
            return out;
        });
    }

    private static double[] placed(Region r) {
        return !PagePictures.shown(r) ? null : new double[] { r.getTranslateX(), r.getTranslateY(), r.getWidth(), r.getHeight() };
    }

    private static List<String> words(Node box) {
        List<String> out = new ArrayList<>();
        if (!PagePictures.shown(box)) return out;
        walk(box, n -> { if (n instanceof Label l && l.isVisible() && l.getText() != null && !l.getText().isEmpty()) out.add(l.getText()); });
        return out;
    }

    /** The card's, or the lit legend's, label that starts with these words clicked: "×", a link. */
    public void press(boolean legend, String words) throws Exception {
        act(() -> {
            Node[] found = new Node[1];
            walk(legend ? ui.frame.cards.legend : ui.frame.cards.card, n -> {
                if (found[0] == null && n instanceof Label l && l.getText() != null && l.getText().startsWith(words) && n.getOnMouseClicked() != null) found[0] = n;
            });
            if (found[0] == null) throw new IllegalArgumentException("nothing to press says " + words);
            found[0].getOnMouseClicked().handle(mouse(MouseEvent.MOUSE_CLICKED, 1, 1, false));
        });
    }

    /** What the lit card lists: the whole set, where the map may have one kind of it alone (lit()). */
    public MapBuildings.Lit cardSet() throws Exception { return fx(() -> ui.frame.cards.lit()); }

    /** Whether the last frame dimmed the rest of the map. */
    public boolean dimmed() throws Exception { return fx(() -> map().lit().dimmed()); }

    /** A kind's box on the lit card pressed, as a click presses it; false where it has none or lights nothing. */
    public boolean pressKindBox(BuildingsTemplate t) throws Exception {
        boolean[] done = { false };
        act(() -> walk(ui.frame.cards.legend, n -> {
            if (!done[0] && PagePictures.shown(n) && Integer.valueOf(t.getId()).equals(n.getProperties().get(MapCards.KIND_BOX)) && n.getOnMouseClicked() != null) {
                n.getOnMouseClicked().handle(mouse(MouseEvent.MOUSE_CLICKED, 1, 1, false));
                done[0] = true;
            }
        }));
        return done[0];
    }

    /** Whether a kind's box on the lit card is ticked (it is lit on the map); false with none. */
    public boolean kindBoxOn(BuildingsTemplate t) throws Exception {
        return fx(() -> {
            boolean[] on = { false };
            walk(ui.frame.cards.legend, n -> {
                if (n instanceof Label l && Integer.valueOf(t.getId()).equals(n.getProperties().get(MapCards.KIND_BOX)) && "✓".equals(l.getText())) on[0] = true;
            });
            return on[0];
        });
    }

    /** The sites row's box on the lit card: whether it has one, and whether it has a handler (it must not). */
    public boolean[] siteBox() throws Exception {
        return fx(() -> {
            boolean[] out = { false, false };
            walk(ui.frame.cards.legend, n -> {
                if (n instanceof javafx.scene.layout.HBox row && row.getChildren().size() > 2 && row.getChildren().get(2) instanceof Label name && "Under construction".equals(name.getText())) {
                    out[0] = true;
                    out[1] = row.getChildren().get(0).getOnMouseClicked() != null;
                }
            });
            return out;
        });
    }

    /** The tip on the sites' box of the lit card, or null with none. */
    public String siteTip() throws Exception {
        return fx(() -> {
            String[] said = { null };
            walk(ui.frame.cards.legend, n -> {
                if (n instanceof javafx.scene.layout.HBox row && row.getChildren().size() > 2 && row.getChildren().get(2) instanceof Label name && "Under construction".equals(name.getText())) {
                    javafx.scene.control.Tooltip tip = Kept.tipOf(row.getChildren().get(0));
                    said[0] = tip == null ? null : tip.getText();
                }
            });
            return said[0];
        });
    }

    /** Construction's Pull down as the card's Pull down leaves it: the screen's tab and the name picked (null for none). */
    public String[] pullDownPick() throws Exception { return fx(() -> new String[] { ui.constructionScreen.tab, ui.constructionScreen.pick }); }

    /** The sector whose books are open (its key, or null), whether they are in the Statement view, and the statement they landed at. */
    public String[] booksOpen() throws Exception {
        return fx(() -> new String[] { ui.sectorScreen.openSector == null ? null : ui.sectorScreen.openSector.key(), String.valueOf(ui.sectorScreen.statementView), ui.sectorScreen.booksAt, ui.sectorScreen.sectorPage });
    }

    /** The link a kind's card has: its words. */
    public String doorOf(BuildingsTemplate t) throws Exception { return fx(() -> ui.frame.cards.doorOf(MapBuildings.card(g, t)).words()); }

    /* ----- the lit set ----- */

    /** What is lit, or null. */
    public MapBuildings.Lit lit() throws Exception { return fx(() -> map().lit().lit()); }

    /** The buildings the last frame outlined... */
    public List<CityMap.Standing> outlined() throws Exception { return fx(() -> map().lit().outlined()); }

    /** ...and how many tiles and districts it tinted: {tiles, districts}. */
    public int[] tinted() throws Exception { return fx(() -> new int[] { map().lit().tilesTinted(), map().lit().districtsTinted() }); }

    /** A set lit on the ground by hand, as a page's "On the map" does. */
    public void light(MapBuildings.Lit set) throws Exception { act(() -> ui.frame.cards.light(() -> set, null, null)); }

    /** A need lit, as the sidebar's will be (UX4): whether any building answers it. */
    public boolean lightNeed(CityNeeds.Need need) throws Exception {
        boolean did = fx(() -> ui.frame.cards.lightNeed(need));
        settle();
        return did;
    }

    /** ...and put out. */
    public void putOut() throws Exception { act(() -> ui.frame.cards.putOut()); }

    /** What the page on show would light, or null. */
    public MapBuildings.Lit pageSet() throws Exception { return fx(() -> ui.frame.cards.pageSet()); }

    /** A business's books opened on their first page. */
    public void openBooks(Sector s) throws Exception { act(() -> ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_HOME)); }

    /** An infrastructure page opened. */
    public void openInfrastructure(String page) throws Exception { act(() -> ui.infrastructureScreen.open(page)); }

    /** A kind's order on Build set to a number, the page drawn again. */
    public void order(String name, long n) throws Exception {
        act(() -> {
            if (n > 0) ui.buildScreen.orderQty.put(name, n); else ui.buildScreen.orderQty.remove(name);
            ui.redraw();
        });
    }

    /** The map's key's own head clicked, where it folds. */
    public void keyHead() throws Exception { act(() -> map().legendHead().getOnMouseClicked().handle(mouse(MouseEvent.MOUSE_CLICKED, 1, 1, false))); }

    private static void walk(Node n, java.util.function.Consumer<Node> each) {
        each.accept(n);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) walk(k, each);
    }

    /* ----- a sitting recorded and followed (REV-UX5 1) ----- */

    /** "Record this city" on or off, and the window's input log with it: open, or written and closed. */
    public void recording(boolean on) throws Exception {
        act(() -> g.setRecording(on));
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        while (on && InputLog.sittings(g.recordingFolder()).isEmpty() && System.currentTimeMillis() < until) Thread.sleep(LOOK_MS);
        settle();
    }

    /** A card Follow had open, in turn (null for none), the plot under the logged point it was opened at as the copy's view stood then, {x, y}, and that view, {x, y, scale}. */
    public record Followed(CityMap.Standing card, double[] plot, double[] view) { }

    /** Every view the ground had in the last sitting followed, in turn, {x, y, scale}. */
    public List<double[]> followedViews() { return views; }

    private List<double[]> views = new ArrayList<>();

    /** A recording entered in the window and followed from a month by the replay's own clock, until its log ends: each card it had open in turn, with the plot under the next of the points. */
    public List<Followed> follow(Path folder, int month, List<double[]> points) throws Exception {
        List<Followed> out = new ArrayList<>();
        List<double[]> had = views = new ArrayList<>();
        act(() -> ui.replayMode().enterFolder(folder));
        act(() -> {
            ui.replayMode().showMonth(month);
            ui.replayMode().setFollow(true);
        });
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        int[] opened = { 0 };
        CityMap.Standing[] last = new CityMap.Standing[1];
        while (System.currentTimeMillis() < until && fx(() -> {
            CityMap.Standing now = ui.frame.cards.opened();
            MapFrame f = map().planeFrame();
            double[] view = f == null ? null : new double[] { f.centreX(), f.centreY(), f.scale() };
            if (view != null && (had.isEmpty() || !java.util.Arrays.equals(had.get(had.size() - 1), view))) had.add(view);
            if (!java.util.Objects.equals(now, last[0])) {
                double[] at = now == null || f == null || opened[0] >= points.size() ? null : points.get(opened[0]++);
                out.add(new Followed(now, at == null ? null : new double[] { f.plotX(at[0]), f.plotY(at[1]) }, view));
                last[0] = now;
            }
            return ui.replayMode().following();
        })) Thread.sleep(FOLLOW_LOOK_MS);
        return out;
    }

    /** The ground's view as the log takes it: {1, latitude, longitude, km a pixel, roll} on the globe, {0, x, y, scale, 0} on the plane. */
    public double[] logged() throws Exception { return fx(() -> map().replayView()); }

    /** A recording entered in the window and followed from a month by the replay's own clock until its log ends: every view of logged() the ground had on the way, in turn. */
    public List<double[]> followGround(Path folder, int month) throws Exception {
        List<double[]> had = new ArrayList<>();
        act(() -> ui.replayMode().enterFolder(folder));
        act(() -> {
            ui.replayMode().showMonth(month);
            ui.replayMode().setFollow(true);
        });
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        while (System.currentTimeMillis() < until && fx(() -> {
            double[] view = map().replayView();
            if (view != null && (had.isEmpty() || !java.util.Arrays.equals(had.get(had.size() - 1), view))) had.add(view);
            return ui.replayMode().following();
        })) Thread.sleep(FOLLOW_LOOK_MS);
        return had;
    }

    /** A recording followed from a month until the copy has a card open that is neither none nor {@code but}, stopped there, mid-month, and joined again: the card at the stop and the one as it was joined. */
    public CityMap.Standing[] rejoined(Path folder, int month, CityMap.Standing but) throws Exception {
        act(() -> ui.replayMode().enterFolder(folder));
        act(() -> {
            ui.replayMode().showMonth(month);
            ui.replayMode().setFollow(true);
        });
        CityMap.Standing[] got = new CityMap.Standing[2];
        long until = System.currentTimeMillis() + WORK_WAIT_MS;
        while (System.currentTimeMillis() < until && fx(() -> {
            CityMap.Standing now = ui.frame.cards.opened();
            if (now == null || now.equals(but)) return ui.replayMode().following();
            got[0] = now;
            ui.replayMode().setFollow(false);
            return false;
        })) Thread.sleep(FOLLOW_LOOK_MS);
        Thread.sleep(REJOIN_MS);
        fx(() -> {
            ui.replayMode().setFollow(true);
            got[1] = ui.frame.cards.opened();
            ui.replayMode().setFollow(false);
            return null;
        });
        return got;
    }

    /** Between a sitting's stop and its being joined again (ms): the copy's month drawn. */
    private static final int REJOIN_MS = 400;

    /** Between two looks at a sitting followed (ms): under the replay's frame. */
    private static final int FOLLOW_LOOK_MS = 8;

    /** The replay left. */
    public void leaveReplay() throws Exception { act(() -> ui.replayMode().leave()); }

    /* ----- the card's one order and buying land from the map (UX18: placing on the map is gone, buying stays) ----- */

    /** A kind's page opened with its tile picked and its card at the foot, as Build's path opens it (BuildScreen.openOnBuilding()). */
    public void pickOnBuild(BuildingsTemplate t) throws Exception {
        act(() -> ui.buildScreen.openOnBuilding(ham.citybuildersim.BuildAdvice.categoryOf(t).name(), t.getName()));
        frame.redraw();
    }

    /** The canvas x of the page's right edge, the panel or the wide sheet over the map (UX18: a click beside the page is past it). */
    public double pageRight() throws Exception {
        return fx(() -> canvas().sceneToLocal(ui.frame.sheet.localToScene(ui.frame.sheet.getBoundsInLocal())).getMaxX());
    }

    /** Every action button on the page over the map, {main line, second line}: the card's order line among them. */
    public List<String[]> pagePresses() throws Exception {
        return fx(() -> {
            List<String[]> out = new ArrayList<>();
            walk(ui.frame.sheet, n -> { if (n instanceof Pieces.ActionButton b && b.press() != null) out.add(new String[] { b.press().main(), b.press().sub() }); });
            return out;
        });
    }

    /** What the card's Build says for n of a kind, {main line, second line}: the page's own words for the order (BuildScreen.orderPress()). */
    public String[] orderWords(BuildingsTemplate t, long n) throws Exception {
        return fx(() -> {
            Pieces.Press p = ui.buildScreen.orderPress(BuildCard.verdict(g, t, n), n, t);
            return new String[] { p.main(), p.sub() };
        });
    }

    /** The land office's tools on the map, as its Expand opens them (MapView.expand()): whether they are on. */
    public boolean landTools() throws Exception {
        act(() -> {
            ui.landScreen.showLandMenu();
            map().expand();
        });
        return fx(() -> map().landTools());
    }

    /** The land office's tools put away, the plain ground again (Frame.leaveMapTools()). */
    public void leaveLandTools() throws Exception { act(() -> ui.frame.leaveMapTools()); }

    /** A plot's middle on the canvas as the plane is drawn now; null where the plane is not drawn. */
    public double[] screenOf(long x, long y) throws Exception {
        return fx(() -> {
            MapFrame f = map().planeFrame();
            return f == null ? null : new double[] { f.screenX(x + 0.5), f.screenY(y + 0.5) };
        });
    }

    /** Active land pick in the panel's Your pick card (LND1-B): whether one is active, its parcel ids, its block keys, and its Buy button text. */
    public boolean buyShown() throws Exception { return fx(() -> map().hasPick()); }
    public List<Integer> buyFor() throws Exception { return fx(() -> List.copyOf(map().pickIds())); }
    public java.util.Set<Long> pickedBlocks() throws Exception { return fx(() -> java.util.Set.copyOf(map().pickedBlocks())); }
    public List<String> buyPresses() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.frame.sheet, n -> { if (PagePictures.shown(n) && n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null) out.add(b.press().main()); });
            return out;
        });
    }

    /** (LND1-B) Moves the pointer to a canvas point (without pressing), ticks the map, and returns the visible hover card lines. */
    public List<String> hoverAt(double sx, double sy) throws Exception {
        act(() -> {
            Canvas c = canvas();
            javafx.geometry.Point2D at = c.localToScene(sx, sy);
            Event.fireEvent(c, new MouseEvent(MouseEvent.MOUSE_MOVED, at.getX(), at.getY(), at.getX(), at.getY(),
                    MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, false, null));
        });
        return hoverCardLines();
    }

    /** (LND1-B) Returns the currently displayed map hover card lines (empty when hidden). */
    public List<String> hoverCardLines() throws Exception {
        return fx(() -> {
            java.lang.reflect.Field f = MapView.class.getDeclaredField("card");
            f.setAccessible(true);
            javafx.scene.layout.VBox c = (javafx.scene.layout.VBox) f.get(map());
            if (c == null || !c.isVisible()) return List.of();
            List<String> out = new ArrayList<>();
            for (Node n : c.getChildren()) if (n instanceof javafx.scene.control.Labeled l && l.getText() != null) out.add(l.getText());
            return out;
        });
    }

    /** (LND1-B) Legend entry words for a tier (PLANE or GROUND) as drawn by MapView. */
    public static List<String> mapLegendWords(int tier) {
        List<String> out = new ArrayList<>();
        for (String[] e : MapView.legendEntries(tier, false)) out.add(e[1]);
        return out;
    }

    /** (LND1-B) Picks a single standing offer on the map directly (for hover/splitting checks). */
    public void pickOffer(int id) throws Exception {
        fx(() -> {
            java.lang.reflect.Field f = MapView.class.getDeclaredField("picks");
            f.setAccessible(true);
            ham.citybuildersim.LandMap.Picks p = (ham.citybuildersim.LandMap.Picks) f.get(map());
            p.only(g, id);
            java.lang.reflect.Method m = MapView.class.getDeclaredMethod("onPickChanged");
            m.setAccessible(true);
            m.invoke(map());
            return null;
        });
        settle();
    }

    /** (LND1-B) Clicks a plot directly through MapView.clickOnPlot (bypassing viewport clip). */
    public boolean clickPlotDirect(long x, long y) throws Exception {
        boolean[] ok = { false };
        act(() -> ok[0] = map().clickOnPlot(x, y));
        return ok[0];
    }

    /** (LND1-B) Opens the Settings game menu page from the map. */
    public void openGameMenuPage() throws Exception { act(() -> ui.showSettingsMenu()); }

    /** (LND1-B) Whether MapView currently has landTools active. */
    public boolean landToolsNow() throws Exception { return fx(() -> map().landTools()); }

    /* ----- a set lit on a map with no window (REV-UX5 2) ----- */

    /** A lit set drawn over a map on a canvas of its own, as the window's frame draws it: what a frame costs and what it drew, with no window and no city's month. */
    public static final class Sheet {
        private final MapLit lit = new MapLit();
        private final Canvas canvas = new Canvas(PagePictures.WIDTH, PagePictures.HEIGHT);
        private final MapFrame f = new MapFrame(PagePictures.WIDTH, PagePictures.HEIGHT);
        private final CityMap map;

        public Sheet(CityMap map, MapBuildings.Lit set) {
            this.map = map;
            lit.set(set);
        }

        /** ...with its own line between the buildings outlined and their tiles tinted. */
        public Sheet(CityMap map, MapBuildings.Lit set, int most) {
            this(map, set);
            lit.most = most;
        }

        /** One frame with the view on a plot at a scale: its time (ms). */
        public double frame(double x, double y, double scale) throws Exception {
            return FollowBench.fx(() -> {
                f.set(x, y, scale);
                long t0 = System.nanoTime();
                lit.draw(canvas.getGraphicsContext2D(), f, map);
                double ms = (System.nanoTime() - t0) / 1e6;
                // Nothing shows the canvas: what it holds to draw is let go.
                canvas.snapshot(null, null);
                return ms;
            });
        }

        public int level() { return f.level(); }
        public List<CityMap.Standing> outlined() { return lit.outlined(); }
        public int tiles() { return lit.tilesTinted(); }
        public int districts() { return lit.districtsTinted(); }
        /** The plots in view: {left, top, right, bottom}. */
        public double[] inView() { return new double[] { f.plotX(0), f.plotY(0), f.plotX(f.width()), f.plotY(f.height()) }; }
        /** Whether any of a box of plots is in view. */
        public boolean sees(CityMap.Standing s) { return f.onScreen(s.x(), s.y(), s.x() + s.w(), s.y() + s.h()) != null; }
    }

    /** The most buildings outlined one by one in a view. */
    public static int mostBoxes() { return MapLit.MOST_BOXES; }

    /* ----- UXM1: a row under the pointer, the traffic lens and The chain's call-outs ----- */

    /** A row on show: its id, its words, and a point on it in the window, left of its middle. */
    public record Row(String id, List<String> words, double x, double y) { }

    /** The shown rows whose id starts with this, top first, those whose point lies inside the window and every scroller they are in: those the pointer can reach. */
    public List<Row> rows(String idStarts) throws Exception {
        return fx(() -> {
            List<Row> out = new ArrayList<>();
            walk(ui.frame.ground.getScene().getRoot(), n -> {
                if (n.getId() == null || !n.getId().startsWith(idStarts) || !PagePictures.shown(n)) return;
                javafx.geometry.Bounds b = n.localToScene(n.getLayoutBounds());
                double x = b.getMinX() + Math.min(40, b.getWidth() / 2), y = b.getCenterY();
                if (reachable(n, x, y)) out.add(new Row(n.getId(), words(n), x, y));
            });
            out.sort(java.util.Comparator.comparingDouble(Row::y));
            return out;
        });
    }

    private boolean reachable(Node n, double x, double y) {
        javafx.scene.Scene s = n.getScene();
        if (x < 0 || y < 0 || x >= s.getWidth() || y >= s.getHeight()) return false;
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (p instanceof javafx.scene.control.ScrollPane && !p.localToScene(p.getLayoutBounds()).contains(x, y)) return false;
        }
        return true;
    }

    /** The page scrolled so the first shown row whose id starts with this and whose words hold these stands in the middle of its scroller, where it can. */
    public void reveal(String idStarts, String word) throws Exception {
        act(() -> {
            Node[] found = new Node[1];
            walk(ui.frame.ground.getScene().getRoot(), n -> {
                if (found[0] == null && n.getId() != null && n.getId().startsWith(idStarts) && PagePictures.shown(n) && words(n).contains(word)) found[0] = n;
            });
            if (found[0] == null) throw new IllegalArgumentException("no row " + idStarts + " says " + word);
            for (Node p = found[0].getParent(); p != null; p = p.getParent()) if (p instanceof javafx.scene.control.ScrollPane sp && sp.getContent() != null) {
                Node content = sp.getContent();
                double y = content.sceneToLocal(found[0].localToScene(found[0].getLayoutBounds())).getCenterY();
                double ch = content.getLayoutBounds().getHeight(), vh = sp.getViewportBounds().getHeight();
                if (ch > vh) sp.setVvalue(sp.getVmin() + (sp.getVmax() - sp.getVmin()) * Math.max(0, Math.min(1, (y - vh / 2) / (ch - vh))));
                return;
            }
        });
    }

    /** The pointer moved to a point in the window as the toolkit moves it, through the scene's own mouse handling: what is under it hovered, entered and left. */
    public void pointer(double sx, double sy) throws Exception {
        act(() -> {
            MouseEvent e = new MouseEvent(MouseEvent.MOUSE_MOVED, sx, sy, sx, sy, MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, true, null);
            try {
                Class.forName("com.sun.javafx.scene.SceneHelper").getMethod("processMouseEvent", javafx.scene.Scene.class, MouseEvent.class).invoke(null, ui.frame.ground.getScene(), e);
            } catch (ReflectiveOperationException x) {
                throw new IllegalStateException(x);
            }
        });
    }

    /** The pointer put on a row: whether the scene has that row, its words the same, under it (isHover()). */
    public boolean pointAt(Row r) throws Exception {
        pointer(r.x(), r.y());
        return fx(() -> {
            boolean[] on = new boolean[1];
            walk(ui.frame.ground.getScene().getRoot(), n -> {
                if (r.id().equals(n.getId()) && PagePictures.shown(n) && n.localToScene(n.getLayoutBounds()).contains(r.x(), r.y()) && words(n).equals(r.words())) on[0] |= n.isHover();
            });
            return on[0];
        });
    }

    /** The pointer moved off every page onto the map, at a point on the canvas past the panel. */
    public void pointerOnMap() throws Exception {
        double[] at = fx(() -> {
            Canvas c = canvas();
            javafx.geometry.Point2D p = c.localToScene(Math.min(c.getWidth() - 20, Frame.PANEL_WIDTH + 200), Math.min(c.getHeight() / 2, 300));
            return new double[] { p.getX(), p.getY() };
        });
        pointer(at[0], at[1]);
    }

    /** The Sectors tab at one of its three tops: "The economy", "The list" or "The chain". */
    public void openSectorsTop(String chip) throws Exception { act(() -> { ui.frame.file(); ui.sectorScreen.openTop(chip); }); }

    /** The visible chain Picture's actual drawer, never a new pane or a camera kept off screen. FX thread only. */
    private SankeyPane chainDrawer() {
        if (!ui.sectorScreen.chainOnShow() || !"Picture".equals(ui.sectorScreen.chainView))
            throw new IllegalStateException("the chain Picture is not on show");
        List<SankeyPane> panes = new ArrayList<>();
        walk(ui.rootMenu, n -> { if (n instanceof SankeyPane p && PagePictures.shown(p)) panes.add(p); });
        if (panes.size() != 1) throw new IllegalStateException("expected one visible chain drawer, found " + panes.size());
        return panes.get(0);
    }

    /** The visible chain Picture's camera: zoom (1 at fit), left and top in layout px, read on the FX thread. */
    public double[] chainCamera() throws Exception {
        return fx(() -> {
            SankeyPane.Camera camera = chainDrawer().camera();
            return new double[] {camera.zoom(), camera.x(), camera.y()};
        });
    }

    /** One zoom-in at the visible Picture's centre, through the real drawer's camera move, then layout settled. */
    public void zoomChain() throws Exception {
        act(() -> {
            SankeyPane pane = chainDrawer();
            pane.zoomAt(pane.viewWidth() / 2, pane.viewHeight() / 2, SankeyPane.ZOOM_STEP);
        });
    }

    /** A genuine pickable sector hit target, on a box small enough for the camera's focus to zoom in. */
    public record ChainTarget(String kind, String key) { }

    private Node chainTarget(ChainTarget hit) {
        SankeyPane drawer = chainDrawer();
        Node box = drawer.boxNode(hit.key());
        for (Node n : drawer.nodeParts(hit.key())) {
            if (!(n instanceof javafx.scene.shape.Rectangle) || n.isMouseTransparent() || n.getOnMouseClicked() == null) continue;
            boolean tank = n.getUserData() instanceof ham.citybuildersim.SectorView.Held;
            if ("box".equals(hit.kind()) ? n == box : "tank".equals(hit.kind()) ? tank : n != box && !tank) return n;
        }
        return null;
    }

    public List<ChainTarget> chainTargets() throws Exception {
        return fx(() -> {
            SankeyPane drawer = chainDrawer();
            List<ChainTarget> out = new ArrayList<>();
            for (String kind : List.of("box", "works", "tank")) {
                for (ham.citybuildersim.Sankey.Node node : drawer.sankey().nodes()) {
                    var box = drawer.laidOut().box(node.key());
                    if (node.door() == null || box == null || box.h() >= drawer.viewHeight() * SankeyPane.FOCUS_SHARE) continue;
                    ChainTarget hit = new ChainTarget(kind, node.key());
                    if (chainTarget(hit) != null) { out.add(hit); break; }
                }
            }
            return out;
        });
    }

    private static void chainMouse(Node target, EventType<MouseEvent> type, int count, boolean down, boolean still) {
        var bounds = target.getLayoutBounds();
        Event.fireEvent(target, new MouseEvent(type, bounds.getCenterX(), bounds.getCenterY(), 0, 0,
                MouseButton.PRIMARY, count, false, false, false, false, down, false, false, true, false, still, null));
    }

    private static void chainTap(Node target, int count, boolean still) {
        chainMouse(target, MouseEvent.MOUSE_PRESSED, count, true, still);
        chainMouse(target, MouseEvent.MOUSE_RELEASED, count, false, still);
        chainMouse(target, MouseEvent.MOUSE_CLICKED, count, false, still);
    }

    public boolean chainPictureOpen() throws Exception {
        return fx(() -> ui.sectorScreen.chainOnShow() && "Picture".equals(ui.sectorScreen.chainView));
    }

    public boolean chainMonthOpen(ChainTarget hit) throws Exception {
        return fx(() -> "showSectorMenu".equals(ui.currentScreen)
                && ui.sectorScreen.openSector == ui.game.getSectors().byKey(hit.key())
                && SectorScreen.SECTOR_HOME.equals(ui.sectorScreen.sectorPage));
    }

    /** Real press/release/click dispatch on the real Frame; never sends click2 after click1 has navigated away. */
    public boolean chainGesture(ChainTarget hit, String action) throws Exception {
        boolean stayed = fx(() -> {
            Node target = chainTarget(hit);
            if (target == null) throw new IllegalStateException("missing real chain hit target " + hit);
            chainTap(target, "triple".equals(action) ? 3 : 1, true);
            boolean stillPicture = ui.sectorScreen.chainOnShow() && "Picture".equals(ui.sectorScreen.chainView);
            if (!stillPicture) return false;
            switch (action) {
                case "double" -> chainTap(target, 2, true);
                case "press" -> {
                    chainMouse(target, MouseEvent.MOUSE_PRESSED, 1, true, true);
                    chainMouse(target, MouseEvent.MOUSE_RELEASED, 1, false, true);
                }
                case "drag" -> {
                    chainMouse(target, MouseEvent.MOUSE_PRESSED, 1, true, true);
                    chainMouse(target, MouseEvent.MOUSE_DRAGGED, 1, true, false);
                    chainMouse(target, MouseEvent.MOUSE_RELEASED, 1, false, false);
                    chainMouse(target, MouseEvent.MOUSE_CLICKED, 1, false, false);
                }
                case "leave" -> ui.frame.showGround();
                case "fold" -> ui.frame.widen(false);
                case "redraw" -> ui.redraw();
                case "city" -> { ui.replayAnotherCity(); ui.sectorScreen.openTop("The chain"); }
                case "single", "triple" -> { }
                default -> throw new IllegalArgumentException(action);
            }
            return true;
        });
        long window = fx(SankeyPane::multiClickMillis);
        Thread.sleep(window + FrameBench.ARRIVE_MS);
        settle();
        return stayed;
    }

    /** The legend's lines under a set the row under the pointer lights in a tone ("losing $12.2k a month"). */
    public List<String> underWords() throws Exception { return fx(() -> ui.sectorScreen.underWords()); }

    /** The legend's tone line for a sector losing so much a month (thousands), in the page's own words. */
    public static String losingWords(double keptThousands) { return "losing " + SectorScreen.m(Math.abs(keptThousands)) + " a month"; }

    public static String bad() { return Palette.BAD; }

    /** The traffic lens: whether it is on, and what the last frame drew of it: the districts whose streets it tinted, their colour, the key's lines and box {x, y, w, h}. */
    public boolean trafficOn() throws Exception { return fx(() -> map().lenses().traffic()); }
    /** The traffic lens put on or out alone (BottomConsole.traffic(), what its Traffic and Roads' switch call), nothing else the console shows moved. */
    public void traffic(boolean on) throws Exception { act(() -> ui.frame.console.traffic(on)); }
    /** Whether the last frame laid the swap's globe picture over the plane and the traffic lens's streets after it, over it. */
    public boolean streetsOverSwap() throws Exception { return fx(() -> map().streetsOverSwap()); }
    /** Of the districts the last frame tinted, those from their far pictures, their plans let go. */
    public int streetsFromPictures() throws Exception { return fx(() -> map().lenses().fromPictures()); }

    /** The pixels the lens tints of a district's far picture at a pooling, PLOTS_A_PIXEL or more (MapLenses.picture()): what it draws where the plan is let go. */
    public static int pictureStreets(ham.citybuildersim.DistrictPicture pic, int pool) {
        WritableImage img = MapLenses.picture(pic, 0xffffffff, pool);
        if (img == null) return 0;
        int n = 0;
        for (int y = 0; y < (int) img.getHeight(); y++) for (int x = 0; x < (int) img.getWidth(); x++) if (img.getPixelReader().getArgb(x, y) != 0) n++;
        return n;
    }
    public int streetsTinted() throws Exception { return fx(() -> map().lenses().districtsTinted()); }
    public String streetsTone() throws Exception { return fx(() -> map().lenses().tone()); }
    public List<String> trafficKey() throws Exception { return fx(() -> map().lenses().keyLines()); }
    public double[] trafficKeyBox() throws Exception { return fx(() -> map().lenses().keyBox()); }

    /** How far apart two pixels' channels must be, at the most apart, for the eye to see another colour: 80 of 255. */
    public static final int SEEN = 80;

    /** The pixels of two pictures of one size (picture()) whose channels lie `least` or more apart, at the most apart. */
    public static int differing(int[][] a, int[][] b, int least) {
        int n = 0;
        for (int i = 0; i < Math.min(a[1].length, b[1].length); i++) {
            int p = a[1][i], q = b[1][i], most = 0;
            for (int shift = 0; shift <= 16; shift += 8) most = Math.max(most, Math.abs((p >> shift & 0xff) - (q >> shift & 0xff)));
            if (most >= least) n++;
        }
        return n;
    }

    /** How far toward the lens's tone a pixel must have moved to count as laid in it: half the streets' alpha, 0.31 - a street drawn under the swap's globe picture at 90% moves 0.06 of the way, one over it 0.62. */
    public static final double TONED = MapLenses.STREET_ALPHA / 2;

    /** How far a pixel's channel must lie from the tone for the share it moved to be read: 32 of 255. */
    static final int TONE_ROOM = 32;

    /**
     * The pixels the lens laid its tone over: of a picture with it on and one with it off (stillPicture()), those that moved
     * TONED or more of the way from the bare pixel to the tone, on the channel where the tone lies farthest from it (TONE_ROOM
     * or more), outside a box of the canvas, {x, y, w, h} (its key; null for none). A tint green over grass moves no channel
     * far, so a count of channels SEEN apart misses it; the share it moved does not.
     */
    public static int toned(int[][] on, int[][] off, String tone, double[] skip) {
        javafx.scene.paint.Color c = javafx.scene.paint.Color.web(tone);
        int[] t = { (int) Math.round(c.getBlue() * 255), (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getRed() * 255) };
        int n = 0, w = on[0][0];
        for (int i = 0; i < Math.min(on[1].length, off[1].length); i++) {
            if (skip != null && i % w >= skip[0] && i % w < skip[0] + skip[2] && i / w >= skip[1] && i / w < skip[1] + skip[3]) continue;
            int p = on[1][i], q = off[1][i], far = 0, k = -1;
            for (int ch = 0; ch < 3; ch++) {
                int room = Math.abs(t[ch] - (q >> (8 * ch) & 0xff));
                if (room > far) { far = room; k = ch; }
            }
            if (far < TONE_ROOM) continue;
            double moved = ((p >> (8 * k) & 0xff) - (q >> (8 * k) & 0xff)) / (double) (t[k] - (q >> (8 * k) & 0xff));
            if (moved >= TONED) n++;
        }
        return n;
    }

    /** What the traffic lens says of a city, from its getters alone: the key's lines, and the streets' colour. */
    public static List<String> trafficKeyOf(Game g) { return MapLenses.keyLinesOf(g.getInfrastructureManager()); }
    public static String trafficToneOf(Game g) { return MapLenses.toneOf(g.getInfrastructureManager()); }
    public static String keyGrain() { return MapLenses.KEY_GRAIN; }

    /** The map's pump waited for until the last frame owes no street picture (the lens makes MADE_A_FRAME a frame and asks another). */
    public void drawn() throws Exception {
        for (int i = 0; i < 200; i++) {
            settle();
            if (!fx(() -> map().lenses().owed())) return;
        }
    }

    /** How many pictures stillPicture() takes at most, waiting for two running to be the same: 20. */
    static final int STILL_TRIES = 20;

    /** The canvas once it holds still: drawn(), the map's pump stopped, and pictures taken until two running are the very same (what came in from the worker - the far nodes, the globe's picture at its own resolution - in), STILL_TRIES at most; null when it never held. */
    public int[][] stillPicture() throws Exception {
        int[][] last = null;
        for (int i = 0; i < STILL_TRIES; i++) {
            drawn();
            frame.mapIdle(WORK_WAIT_MS);
            int[][] now = picture();
            if (last != null && differing(last, now, 1) == 0) return now;
            last = now;
        }
        return null;
    }

    /** The console's card of all the lenses opened, its button with these words pressed ("Traffic", "None"), and the card shut. */
    public void consoleLens(String words) throws Exception {
        act(() -> ui.frame.console.open("lenses"));
        act(() -> {
            Node[] found = new Node[1];
            walk(ui.frame.console.card, n -> {
                if (found[0] == null && n instanceof Label l && words.equals(l.getText())) {
                    for (Node p = n; p != null && found[0] == null; p = p.getParent()) if (p.getOnMouseClicked() != null) found[0] = p;
                }
            });
            if (found[0] == null) throw new IllegalArgumentException("the lenses' card has no " + words);
            found[0].getOnMouseClicked().handle(mouse(MouseEvent.MOUSE_CLICKED, 1, 1, false));
        });
        act(() -> ui.frame.console.open(null));
    }

    /** Roads' "Traffic on the map" pressed, and whether it then shows on (in the accent). */
    public boolean roadsTraffic() throws Exception {
        act(() -> roadsSwitch().getOnMouseClicked().handle(mouse(MouseEvent.MOUSE_CLICKED, 1, 1, false)));
        return roadsTrafficShowsOn();
    }

    /** Whether Roads' switch is on show and in the accent. */
    public boolean roadsTrafficShowsOn() throws Exception {
        return fx(() -> {
            Node n = roadsSwitch();
            return n != null && n.getStyle() != null && n.getStyle().contains(Palette.ACCENT);
        });
    }

    private Node roadsSwitch() {
        Node[] found = new Node[1];
        walk(ui.frame.ground.getScene().getRoot(), n -> { if (found[0] == null && "roads.traffic".equals(n.getId()) && PagePictures.shown(n)) found[0] = n; });
        return found[0];
    }

    /** The chain's call-outs the last frame drew: in, out ({head and figure, rows, foot}), their boxes {x, y, w, h}, and the town's {left, top, right, bottom}. */
    public List<String> calloutIn() throws Exception { return fx(() -> map().lenses().inLines()); }
    public List<String> calloutOut() throws Exception { return fx(() -> map().lenses().outLines()); }
    public double[] calloutInBox() throws Exception { return fx(() -> map().lenses().inBox()); }
    public double[] calloutOutBox() throws Exception { return fx(() -> map().lenses().outBox()); }
    public double[] townBox() throws Exception { return fx(() -> map().lenses().townBox()); }

    /** What the call-outs say of a city, from ChainView alone: in, then out. */
    public static List<List<String>> calloutsOf(Game g) {
        ham.citybuildersim.ChainView.Chain c = ham.citybuildersim.ChainView.of(g);
        return List.of(MapLenses.inOf(c).words(), MapLenses.outOf(c).words());
    }

    /** The map's free part, on the canvas: {past the panel, the legend's top, the canvas's right, the console's top}. */
    public double[] freeMap() throws Exception {
        return fx(() -> {
            Canvas c = canvas();
            Node shell = ui.frame.console.shell;
            double consoleTop = PagePictures.shown(shell) ? c.sceneToLocal(shell.localToScene(shell.getBoundsInLocal())).getMinY() : c.getHeight();
            return new double[] { ui.frame.inPanel() ? Frame.PANEL_WIDTH : 0, MapCards.TOP, c.getWidth(), Math.min(c.getHeight(), consoleTop) };
        });
    }

    /* ----- the pictures (PagePictures) ----- */

    /** The ground with a card open: the first elementary school the map draws, else its first building of the city's, else any. */
    static void pictureCard(UserInterface ui, Game g) {
        clear(ui);
        whenPlanned(g, PLAN_TRIES, () -> openCard(ui, g));
    }

    private static void openCard(UserInterface ui, Game g) {
        BuildingsTemplate pick = null;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (g.getBuildingManager().getQuantity(t.getId()) == 0 || !BuildingVisual.of(t).drawn()) continue;
            if (pick == null || !BuildCard.citys(pick) && BuildCard.citys(t)) pick = t;
            if ("Elementary School".equals(t.getName())) {
                pick = t;
                break;
            }
        }
        CityMap.Standing s = pick == null ? null : middle(g, pick);
        if (s == null) return;
        ui.landScreen.mapView().lookAt(s.x() + s.w() / 2.0, s.y() + s.h() / 2.0, NEAR);
        ui.frame.cards.clicked(s);
    }

    /** The ground with a business's works lit, as "On the map" on its books leaves it. */
    static void pictureLit(UserInterface ui, Game g) {
        clear(ui);
        Sector s = books(g);
        ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_HOME);
        List<Frame.Crumb> path = ui.frame.path();
        ui.frame.cards.showPage(path.get(path.size() - 1));
        whenPlanned(g, PLAN_TRIES, () -> onWorks(ui, g, s));
    }

    /** A business's books in the panel beside the map, its works lit (mockup 2): the books given a narrow form for the picture. */
    static void picturePanel(UserInterface ui, Game g) {
        clear(ui);
        Sector s = books(g);
        ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_HOME);
        ui.frame.narrow.add(ui.currentScreen);
        ui.redraw();
        whenPlanned(g, PLAN_TRIES, () -> onWorks(ui, g, s));
    }

    /** (UXM1) Roads in the panel with "Traffic on the map" pressed: every street beside it tinted by the streets' flow, the key at the map's foot. */
    static void pictureTraffic(UserInterface ui, Game g) {
        leaveOpening(ui);
        clear(ui);
        ui.pressRail("infrastructure");
        ui.infrastructureScreen.open("Roads");
        ui.frame.console.traffic(true);
    }

    /**
     * (UXM1) The list in the panel with the pointer on a row: its sector's plants lit on the map beside it, red where it is losing
     * (mockup 1). The first losing sector's row the map draws works of, else the books' sector's; the pointer moved through the
     * scene's own mouse handling once the page is laid out, all in the page's turn, so a redraw finds it as it was.
     */
    static void pictureListHover(UserInterface ui, Game g) {
        leaveOpening(ui);
        clear(ui);
        ui.frame.console.traffic(false);
        ui.pressRail("sector");
        ui.sectorScreen.openTop(SectorScreen.TOP_PAGES[1]);
        javafx.scene.Scene scene = ui.frame.ground.getScene();
        if (scene == null) return;
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        Sector pick = null;
        for (ham.citybuildersim.SectorsView.Row r : ham.citybuildersim.SectorsView.rows(g)) {
            if ((r.standing() > 0 || r.onSite() > 0) && ham.citybuildersim.SectorsView.LOSING.equals(r.news()) && MapBuildings.works(g, r.sector()) != null) {
                pick = r.sector();
                break;
            }
        }
        if (pick == null) pick = books(g);
        if (pick == null) return;
        String id = "sectors.row." + pick.key();
        Node[] row = new Node[1];
        walk(scene.getRoot(), n -> { if (row[0] == null && id.equals(n.getId()) && PagePictures.shown(n)) row[0] = n; });
        if (row[0] == null) return;
        for (Node p = row[0].getParent(); p != null; p = p.getParent()) if (p instanceof javafx.scene.control.ScrollPane sp && sp.getContent() != null) {
            Node content = sp.getContent();
            double y = content.sceneToLocal(row[0].localToScene(row[0].getLayoutBounds())).getCenterY();
            double ch = content.getLayoutBounds().getHeight(), vh = sp.getViewportBounds().getHeight();
            if (ch > vh) sp.setVvalue(sp.getVmin() + (sp.getVmax() - sp.getVmin()) * Math.max(0, Math.min(1, (y - vh / 2) / (ch - vh))));
            break;
        }
        scene.getRoot().layout();
        javafx.geometry.Bounds b = row[0].localToScene(row[0].getLayoutBounds());
        double x = b.getMinX() + Math.min(40, b.getWidth() / 2), y = b.getCenterY();
        MouseEvent e = new MouseEvent(MouseEvent.MOUSE_MOVED, x, y, x, y, MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, true, null);
        try {
            Class.forName("com.sun.javafx.scene.SceneHelper").getMethod("processMouseEvent", javafx.scene.Scene.class, MouseEvent.class).invoke(null, scene, e);
        } catch (ReflectiveOperationException x2) {
            throw new IllegalStateException(x2);
        }
    }

    /** The opening policies' popup, the walk's page before these, let go as Skip leaves it, no proposal dropped. */
    private static void leaveOpening(UserInterface ui) {
        if (!ui.openingPolicies.isUp()) return;
        try {
            PagePictures.call(ui, "openCity");
        } catch (Exception x) {
            throw new IllegalStateException(x);
        }
    }

    /** How many times a picture looks whether the map's plans are drawn, PLAN_LOOK_MS apart, before it goes without. */
    private static final int PLAN_TRIES = 600, PLAN_LOOK_MS = 50;

    /** Run on the FX thread once the map's every plan is drawn: the window's worker may have one in hand. */
    private static void whenPlanned(Game g, int tries, Runnable then) {
        if (plan(g.getCityMap()) || tries <= 0) {
            then.run();
            return;
        }
        javafx.animation.PauseTransition wait = new javafx.animation.PauseTransition(javafx.util.Duration.millis(PLAN_LOOK_MS));
        wait.setOnFinished(e -> whenPlanned(g, tries - 1, then));
        wait.play();
    }

    /** The view at the middle scale on the first of a business's works the map draws. */
    private static void onWorks(UserInterface ui, Game g, Sector s) {
        MapBuildings.Lit set = MapBuildings.works(g, s);
        if (set == null) return;
        for (MapBuildings.Kind k : set.present()) {
            CityMap.Standing at = middle(g, k.template());
            if (at == null) continue;
            ui.landScreen.mapView().lookAt(at.x() + at.w() / 2.0, at.y() + at.h() / 2.0, MIDDLE);
            return;
        }
    }

    /** The window before one of these pictures: the replay's picture alone let go, no page narrow but the game's own, nothing open on the map. */
    private static void clear(UserInterface ui) {
        ui.replayCinematic(false);
        ui.frame.narrow.retainAll(Frame.NARROW);
        ui.frame.showGround();
        ui.frame.cards.close();
    }

    /** The business whose books are drawn: -Dpictures.sector=, else the one with the most buildings on the map, the landlords' homes aside. */
    private static Sector books(Game g) {
        String asked = System.getProperty("pictures.sector");
        Sector best = null;
        long most = -1;
        for (Sector s : g.getSectors().all()) {
            if (asked != null && s.getClass().getSimpleName().equals(asked)) return s;
            MapBuildings.Lit set = MapBuildings.works(g, s);
            long n = set == null ? 0 : set.standing();
            if (n > most && !s.key().equals(Sectors.REAL_ESTATE)) {
                most = n;
                best = s;
            }
        }
        return best;
    }

    /** A kind's building nearest the middle of what the city's map draws of it, or null. */
    private static CityMap.Standing middle(Game g, BuildingsTemplate t) {
        boolean[] wanted = new boolean[t.getId() + 1];
        wanted[t.getId()] = true;
        List<CityMap.Standing> all = standing(g.getCityMap(), wanted);
        if (all.isEmpty()) return null;
        double mx = 0, my = 0;
        for (CityMap.Standing s : all) {
            mx += s.x() / (double) all.size();
            my += s.y() / (double) all.size();
        }
        CityMap.Standing best = all.get(0);
        for (CityMap.Standing s : all) if (Math.hypot(s.x() - mx, s.y() - my) < Math.hypot(best.x() - mx, best.y() - my)) best = s;
        return best;
    }
}
