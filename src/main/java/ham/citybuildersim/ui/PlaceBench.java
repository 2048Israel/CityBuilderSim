package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.MapFrame;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.util.concurrent.Callable;

/**
 * Placing on the map in the real window, for MapHooksCheck 14: a tile picked on Build's page and its card's button pressed, the pointer
 * put on the map, and what the ghost says there (UX7).
 *
 * <p>WHY BESIDE MapBench. MapBench presses the map's own hooks; this presses Build's page and the kind being placed, on the same window.
 */
public final class PlaceBench {

    /** Between two points of the view the ghost is put on (px). */
    private static final double STEP = 9;

    /** How long the map's worker is given to paint what is in view (ms). */
    private static final long PAINT_MS = 180_000;

    /** The longest the map's pulses are waited for to draw what was asked of them, and between two looks (ms). */
    private static final int FRAME_MS = 60_000, LOOK_MS = 5;

    /** What a point of the view is looked for by: the tag's words, and whether it fits there. */
    public interface Want { boolean of(String words, boolean fits); }

    public final MapBench map;
    private final UserInterface ui;

    public PlaceBench(MapBench map) {
        this.map = map;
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

    /** Started from anywhere, as the console will (UX14); by its name, the city on show's. */
    public void start(String building) throws Exception {
        start(fx(() -> ui.game.getBuildingManager().getTemplateByName(building)));
    }
    public void start(BuildingsTemplate t) throws Exception {
        fx(() -> { ui.buildScreen.placing.start(t); return null; });
        map.frame.redraw();
    }

    /** The view once a frame of it as the city now stands is drawn and its tiles are painted. */
    public void painted() throws Exception {
        frames(1);
        long until = System.currentTimeMillis() + PAINT_MS;
        // Not mapIdle(): boats and trains in view keep its frames going for ever.
        while (!fx(() -> ui.landScreen.mapView().viewSettled())) {
            if (System.currentTimeMillis() > until) throw new IllegalStateException("the map's tiles are not painted after " + PAINT_MS + " ms");
            Thread.sleep(40);
        }
        frame();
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
        frame();
    }

    /** Whether the pointer is the one a kind is placed by. */
    public boolean crosshair() throws Exception { return fx(() -> canvas(ui.frame.ground).getCursor() == javafx.scene.Cursor.CROSSHAIR); }

    /** The pointer taken off the map, as the mouse does. */
    public void leave() throws Exception {
        fx(() -> {
            Event.fireEvent(canvas(ui.frame.ground), new MouseEvent(MouseEvent.MOUSE_EXITED, 0, 0, 0, 0, MouseButton.NONE, 0, false, false, false, false, false, false, false,
                    true, false, true, null));
            return null;
        });
        frame();
    }

    /** A frame of the map's own, and nothing drawn for it: the pulses a press is given. */
    /** The frame that was asked for, drawn: no draw is owed (MapView.dirty), and the pointer's last move is read (MapView.hoverAt). */
    private void frame() throws Exception {
        java.lang.reflect.Field dirty = MapView.class.getDeclaredField("dirty"), hover = MapView.class.getDeclaredField("hoverAt");
        dirty.setAccessible(true);
        hover.setAccessible(true);
        long until = System.currentTimeMillis() + FRAME_MS;
        while (fx(() -> dirty.getBoolean(ui.landScreen.mapView()) || hover.get(ui.landScreen.mapView()) != null)) {
            if (System.currentTimeMillis() > until) throw new IllegalStateException("the map's frame is not drawn after " + FRAME_MS + " ms");
            Thread.sleep(LOOK_MS);
        }
    }

    /** A point pressed and let go as many times over as a quick hand does it: the window counts the presses, 1, 2 and on, and a release has no count, as a sitting followed fires it (Reenactor.release()). */
    public void clicks(double sx, double sy, int times) throws Exception {
        fx(() -> {
            Canvas c = canvas(ui.frame.ground);
            javafx.geometry.Point2D at = c.localToScene(sx, sy);
            for (int i = 1; i <= times; i++) for (javafx.event.EventType<MouseEvent> e : java.util.List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED)) {
                Event.fireEvent(c, new MouseEvent(e, at.getX(), at.getY(), 0, 0, MouseButton.PRIMARY, e == MouseEvent.MOUSE_PRESSED ? i : 0, false, false, false, false, e == MouseEvent.MOUSE_PRESSED, false, false,
                        true, false, true, null));
            }
            return null;
        });
        map.frame.redraw();
    }

    /** The colours its edge is drawn in: where it goes, and where it does not. */
    public static int edge(boolean fits) {
        javafx.scene.paint.Color c = javafx.scene.paint.Color.web(fits ? Palette.GOOD : Palette.BAD);
        return 0xff000000 | (int) Math.round(c.getRed() * 255) << 16 | (int) Math.round(c.getGreen() * 255) << 8 | (int) Math.round(c.getBlue() * 255);
    }

    /** Its footprint's box on the canvas with the pointer at a point, {left, top, right, bottom}. */
    public double[] boxAt(double sx, double sy) throws Exception {
        return fx(() -> {
            MapFrame f = ui.landScreen.mapView().planeFrame();
            int[] side = ham.citybuildersim.BuildingVisual.footprint(ham.citybuildersim.BuildingVisual.of(ui.buildScreen.placing.kind()));
            long x = Math.round(f.plotX(sx) - side[0] / 2.0), y = Math.round(f.plotY(sy) - side[1] / 2.0);
            return new double[] { f.screenX(x), f.screenY(y), f.screenX(x + side[0]), f.screenY(y + side[1]) };
        });
    }

    /** The map's room clear of what stands over it: {left, foot, right, and the ticket's left and right, over whose width alone the foot is its top}. */
    public double[] room() throws Exception {
        return fx(() -> {
            MapView m = ui.landScreen.mapView();
            Canvas c = canvas(ui.frame.ground);
            double foot = c.getHeight(), from = 0, to = c.getWidth();
            if (ui.frame.ticket.showing()) {
                javafx.geometry.Bounds t = c.sceneToLocal(ui.frame.ticket.box.localToScene(ui.frame.ticket.box.getLayoutBounds()));
                foot = t.getMinY();
                from = t.getMinX();
                to = t.getMaxX();
            }
            return new double[] { "panel".equals(ui.frame.modeName()) ? Frame.PANEL_WIDTH : 0, foot, m.cardsWidth(), from, to };
        });
    }

    /** Where its tag stands with the pointer at a point, {left, top, right, foot}, in a room of a width and a foot with a ticket {left, top, right} at its foot, or null. */
    public static double[] tagAt(double sx, double sy, double wide, double left, double right, double foot, double[] ticket) {
        double[] at = PlaceGhost.tagAt(sx, sy, wide, PlaceGhost.TAG_HEIGHT, left, right, foot,
                ticket == null ? null : new javafx.geometry.BoundingBox(ticket[0], ticket[1], ticket[2] - ticket[0], foot - ticket[1]));
        return new double[] { at[0], at[1], at[0] + wide, at[1] + PlaceGhost.TAG_HEIGHT };
    }

    /** The borrow ticket opened over the bare ground, and whether it is out. */
    public void ticket() throws Exception {
        fx(() -> { ui.frame.ticket.open(); return null; });
        map.frame.redraw();
    }
    public boolean ticketOut() throws Exception { return fx(() -> ui.frame.ticket.showing()); }

    /** The category Build is on, which its rail button opens. */
    public String category() throws Exception { return fx(() -> ui.buildScreen.buildCategory); }

    /** The card's count on the page's foot typed into, the focus left in it; whether the window says a field is being typed in. */
    public boolean type(String words) throws Exception {
        boolean typed = fx(() -> {
            Node n = field(ui.frame.sheet);
            if (!(n instanceof javafx.scene.control.TextField f)) return false;
            f.requestFocus();
            f.setText(words);
            return ui.typingNow();
        });
        map.frame.redraw();
        return typed;
    }

    /** Whether the focus is in a field. */
    public boolean typing() throws Exception { return fx(() -> ui.typingNow()); }

    /** The last field of the page: the card's count at its foot. */
    private static Node field(Node n) {
        Node last = null;
        if (n instanceof javafx.scene.control.TextField f && f.isVisible()) last = n;
        if (n instanceof javafx.scene.control.ScrollPane s && s.getContent() != null) last = field(s.getContent());
        else if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
            Node found = field(k);
            if (found != null) last = found;
        }
        return last;
    }


    /** Another city opened by the player, as a founding and a load that went through begin it (UserInterface.leaveTheLastCity(), anotherCity()). */
    public void anotherCity() throws Exception {
        fx(() -> {
            PagePictures.call(ui, "leaveTheLastCity");
            PagePictures.call(ui, "anotherCity");
            return null;
        });
        map.frame.redraw();
    }

    /** Whether the kind being placed is the city on show's own. */
    public boolean ofThisCity() throws Exception {
        return fx(() -> {
            BuildingsTemplate t = ui.buildScreen.placing.kind();
            return t != null && ui.game.getBuildingManager().getTemplate(t.getId()) == t;
        });
    }

    /** A recording entered from the window, and one of its months shown, loaded whole: false when it did not come. */
    public void enter(java.nio.file.Path folder) throws Exception {
        fx(() -> { ui.replayMode().enterFolder(folder); return null; });
        map.frame.redraw();
    }
    public boolean showMonth(int month) throws Exception {
        if (fx(() -> ui.replayOn() && ui.game.getMonth() == month)) return true;
        fx(() -> { ui.replayMode().showMonth(month); return null; });
        // Its map is swapped in first and the month loaded whole once it has stood still, into the same Game or another.
        long until = System.currentTimeMillis() + PAINT_MS;
        while (System.currentTimeMillis() < until && !fx(() -> ui.game.getMonth() == month)) Thread.sleep(40);
        map.frame.redraw();
        return fx(() -> ui.game.getMonth() == month);
    }

    /** What the map last read under the ghost, the thing itself: the same one from frame to frame while nothing it is read off has moved. */
    public Object underRead() throws Exception {
        return fx(() -> {
            java.lang.reflect.Field f = MapView.class.getDeclaredField("under");
            f.setAccessible(true);
            return f.get(ui.landScreen.mapView());
        });
    }

    /** ...and let go, so the next look reads the plots themselves. */
    public void forgetUnder() throws Exception {
        fx(() -> {
            java.lang.reflect.Field f = MapView.class.getDeclaredField("under");
            f.setAccessible(true);
            f.set(ui.landScreen.mapView(), null);
            return null;
        });
    }

    /** Whether a reading of underRead()'s is of the map's own tiles, {the map's tiles, as their inputs are now}. */
    public boolean[] underNow(Object read) throws Exception {
        return fx(() -> {
            ham.citybuildersim.MapTiles tiles = (ham.citybuildersim.MapTiles) part(read, "tiles");
            java.lang.reflect.Field f = MapView.class.getDeclaredField("tiles");
            f.setAccessible(true);
            long x0 = (long) part(read, "x0"), y0 = (long) part(read, "y0"), x1 = (long) part(read, "x1"), y1 = (long) part(read, "y1");
            long side = ham.citybuildersim.World.TILE;
            java.util.List<Long> now = new java.util.ArrayList<>(), then = new java.util.ArrayList<>();
            for (long k : (long[]) part(read, "keys")) then.add(k);
            for (long ty = Math.floorDiv(y0, side); ty <= Math.floorDiv(y1 - 1, side); ty++) {
                for (long tx = Math.floorDiv(x0, side); tx <= Math.floorDiv(x1 - 1, side); tx++) now.add(tiles.tileKey(tx, ty));
            }
            return new boolean[] { f.get(ui.landScreen.mapView()) == tiles, now.equals(then) };
        });
    }
    private static Object part(Object record, String name) throws Exception {
        java.lang.reflect.Method m = record.getClass().getDeclaredMethod(name);
        m.setAccessible(true);
        return m.invoke(record);
    }

    /** Frames drawn with nothing moved. */
    public void frames(int n) throws Exception {
        for (int i = 0; i < n; i++) {
            fx(() -> {
                java.lang.reflect.Method m = MapView.class.getDeclaredMethod("requestDraw");
                m.setAccessible(true);
                return m.invoke(ui.landScreen.mapView());
            });
            frame();
        }
    }

    /** The plot of the plane under a point of the canvas. */
    public long[] plotAt(double sx, double sy) throws Exception {
        return fx(() -> {
            MapFrame f = ui.landScreen.mapView().planeFrame();
            return new long[] { (long) Math.floor(f.plotX(sx)), (long) Math.floor(f.plotY(sy)) };
        });
    }

    /** Every tile's ground let go, and the pointer at a point: whether it says that the map is being drawn, does not fit, and has the ground still not in hand (MWT1). */
    public boolean groundGone(double sx, double sy) throws Exception {
        long[] plot = plotAt(sx, sy);
        return fx(() -> {
            java.lang.reflect.Field tf = MapView.class.getDeclaredField("tiles"), gf = ham.citybuildersim.MapTiles.class.getDeclaredField("terrain");
            tf.setAccessible(true);
            gf.setAccessible(true);
            ham.citybuildersim.MapTiles t = (ham.citybuildersim.MapTiles) tf.get(ui.landScreen.mapView());
            ((java.util.Map<?, ?>) gf.get(t)).clear();
            PlaceGhost.Fit fit = ui.buildScreen.placing.fit(sx, sy);
            return !fit.fits() && "the map is being drawn".equals(fit.words())
                    && t.groundAway(Math.floorDiv(plot[0], ham.citybuildersim.World.TILE), Math.floorDiv(plot[1], ham.citybuildersim.World.TILE));
        });
    }

    /** What the card's count has typed in it. */
    public String typed() throws Exception { return fx(() -> field(ui.frame.sheet) instanceof javafx.scene.control.TextField f ? f.getText() : null); }

    private static Canvas canvas(Node n) {
        if (n instanceof Canvas c) return c;
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) {
            Canvas found = canvas(k);
            if (found != null) return found;
        }
        return null;
    }
}
