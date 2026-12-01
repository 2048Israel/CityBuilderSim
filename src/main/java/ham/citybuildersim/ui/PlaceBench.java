package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.Game;
import ham.citybuildersim.MapFrame;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.concurrent.Callable;

/**
 * Placing on the map in the real window, for PlaceGhostCheck: a tile picked on Build's page and its card's button pressed, the pointer
 * put on the map, and what the ghost says there (UX7).
 *
 * <p>WHY BESIDE MapBench. MapBench presses the map's own hooks; this presses Build's page and the kind being placed, on the same window.
 */
public final class PlaceBench {

    /** Between two points of the view the ghost is put on (px). */
    private static final double STEP = 9;

    /** How long the map's worker is given to paint what is in view (ms). */
    private static final long PAINT_MS = 180_000;

    /** What a point of the view is looked for by: the tag's words, and whether it fits there. */
    public interface Want { boolean of(String words, boolean fits); }

    public final MapBench map;
    private final UserInterface ui;

    public PlaceBench(Game g) throws Exception {
        map = new MapBench(g);
        ui = map.window();
    }

    private <T> T fx(Callable<T> c) throws Exception { return FollowBench.fx(c); }

    /** What the page's buttons say, and what the tag does. */
    public static String placeWords() { return BuildScreen.PLACE; }
    public static String fitsWords() { return PlaceGhost.FITS; }

    /** The kind being placed, or null. */
    public String placing() throws Exception { return fx(() -> ui.buildScreen.placing.kind() == null ? null : ui.buildScreen.placing.kind().getName()); }

    /** Whether the map draws it at the pointer and hands it a click. */
    public boolean onMap() throws Exception { return fx(() -> ui.landScreen.mapView().ghosting()); }

    /** A kind's page opened and its tile picked, as Build's path is pressed. */
    public void pick(BuildingsTemplate t) throws Exception {
        fx(() -> {
            ui.buildScreen.openCategory(BuildAdvice.categoryOf(t).name());
            ui.buildScreen.panel.picked = t.getName();
            ui.redraw();
            return null;
        });
        map.frame.redraw();
    }

    /** A kind's tile on the page clicked; false when the page has none. */
    public boolean tile(String name) throws Exception {
        boolean clicked = fx(() -> {
            Node t = tile(ui.frame.sheet, name);
            if (t == null) return false;
            Event.fireEvent(t, new MouseEvent(MouseEvent.MOUSE_CLICKED, 5, 5, 5, 5, MouseButton.PRIMARY, 1, false, false, false, false, false, false, false, true, false, true, null));
            return true;
        });
        map.frame.redraw();
        return clicked;
    }

    private static Node tile(Node n, String name) {
        if (name.equals(n.getProperties().get(BuildPanel.TILE))) return n;
        if (n instanceof javafx.scene.control.ScrollPane s && s.getContent() != null) return tile(s.getContent(), name);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
            Node found = tile(k, name);
            if (found != null) return found;
        }
        return null;
    }

    /** The card's "Place on the map" pressed, at the page's foot. */
    public boolean place() throws Exception {
        boolean pressed = fx(() -> {
            Node b = button(ui.frame.sheet);
            if (b == null) return false;
            Event.fireEvent(b, new MouseEvent(MouseEvent.MOUSE_CLICKED, 5, 5, 5, 5, MouseButton.PRIMARY, 1, false, false, false, false, false, false, false, true, false, true, null));
            return true;
        });
        map.frame.redraw();
        return pressed;
    }

    private static Node button(Node n) {
        if (n instanceof Pieces.ActionButton b && b.press() != null && b.press().main() != null && b.press().main().startsWith("Plac")) return b;
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
            Node found = button(k);
            if (found != null) return found;
        }
        return null;
    }

    /** Started from anywhere, as the console will (UX14). */
    public void start(BuildingsTemplate t) throws Exception {
        fx(() -> { ui.buildScreen.placing.start(t); return null; });
        map.frame.redraw();
    }

    /** The view once its tiles are painted. */
    public void painted() throws Exception {
        if (!map.frame.mapIdle(PAINT_MS)) throw new IllegalStateException("the map's tiles are not painted after " + PAINT_MS + " ms");
    }

    /** What the tag says with the pointer at a point of the map. */
    public String words(double sx, double sy) throws Exception { return fx(() -> ui.buildScreen.placing.fit(sx, sy).words()); }
    public boolean fits(double sx, double sy) throws Exception { return fx(() -> ui.buildScreen.placing.fit(sx, sy).fits()); }

    /** A point of the map clear of the panel where the tag says what is wanted, or null. */
    public double[] find(Want want) throws Exception {
        return fx(() -> {
            MapFrame f = ui.landScreen.mapView().planeFrame();
            if (f == null) return null;
            double left = "panel".equals(ui.frame.modeName()) ? Frame.PANEL_WIDTH + 20 : 60;
            for (double sy = 80; sy < f.height() - 80; sy += STEP) for (double sx = left; sx < f.width() - 220; sx += STEP) {
                PlaceGhost.Fit fit = ui.buildScreen.placing.fit(sx, sy);
                if (want.of(fit.words(), fit.fits())) return new double[] { sx, sy };
            }
            return null;
        });
    }

    /** What the tag says over the view, each words and how many points: a check's account of a view where what it wants is nowhere. */
    public java.util.Map<String, Integer> tags() throws Exception {
        java.util.Map<String, Integer> out = new java.util.TreeMap<>();
        find((w, f) -> {
            out.merge(w, 1, Integer::sum);
            return false;
        });
        return out;
    }

    /** The pointer put on a point of the map, as the mouse does. */
    public void hover(double sx, double sy) throws Exception {
        fx(() -> {
            Canvas c = canvas(ui.frame.ground);
            javafx.geometry.Point2D at = c.localToScene(sx, sy);
            Event.fireEvent(c, new MouseEvent(MouseEvent.MOUSE_MOVED, at.getX(), at.getY(), 0, 0, MouseButton.NONE, 0, false, false, false, false, false, false, false,
                    true, false, true, null));
            return null;
        });
        map.frame.redraw();
    }

    /** Whether the pointer is the one a kind is placed by. */
    public boolean crosshair() throws Exception { return fx(() -> canvas(ui.frame.ground).getCursor() == javafx.scene.Cursor.CROSSHAIR); }

    private static Canvas canvas(Node n) {
        if (n instanceof Canvas c) return c;
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
            Canvas found = canvas(k);
            if (found != null) return found;
        }
        return null;
    }
}
