package ham.citybuildersim.ui;

import ham.citybuildersim.FirstHour;

import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;

/**
 * The tutorial over the real window (TOUR1, Jerus 2026-12-10/11): a layer above everything the window draws - the header, the
 * rail, the console, the toasts - that shades the window, cuts a hole at one control, rings it and stands a small card beside it.
 * FirstHour is the one source of its stops and its words; this class only shows them.
 *
 * AT A STOP. The stop's page is opened as the rail opens it (UserInterface.openRail) unless the tour opened that page at the stop
 * before; the page is laid out and scrolled so the control stands whole; the card goes beside it - below, right, above, left, the
 * first that fits the window and covers none of the control - and is placed again whenever the window or the control moves (a
 * resize, a page laid late). A control the stop names but the window cannot show (an id nobody sets, a folded console) leaves the
 * card standing in the middle with its words, so a player is never stuck: FirstHourCheck is what goes red.
 *
 * THE LAYER TAKES EVERYTHING. Every press, scroll and context click lands on it, so nothing beneath can be ordered or changed while
 * it is up; a press on the highlighted control moves on as Next does and the control is not pressed. Keys: Enter or Right is Next,
 * Esc is Skip tour, every other key is swallowed (UserInterface's key filter hands them here first: Space runs no clock), typed
 * characters and releases with them. F11 stays the window's own.
 *
 * THE CLOCK AND THE SCREEN. Paused while the offer or the tour is up and put back as it was (running at the speed it had, or
 * paused); the first hour's seen steps are put back too, so a tour changes nothing of what the advice box has in hand; and when a
 * stop has opened a page, the screen on show when it began is drawn again (the way Continue goes back). The offer's Skip, that has
 * opened nothing, leaves the screen alone. Nothing here is saved.
 */
final class Tour {

    /** The ids of the tour's own nodes, for FirstHourCheck. */
    static final String LAYER_ID = "tour-layer", CARD_ID = "tour-card", RING_ID = "tour-ring", WORDS_ID = "tour-words", COUNT_ID = "tour-count",
            PRIMARY_ID = "tour-primary", QUIET_ID = "tour-quiet";

    /** How wide a stop's card stands (px): three lines for a rail entry's line, and room beside them for its two buttons. */
    static final double CARD_WIDTH = 320;

    /** How wide the offer's card stands (px): its sentence is a line longer than a stop's. */
    static final double OFFER_WIDTH = 380;

    /** The narrowest the card is let be, beside a control that leaves too little room at the full width (px). */
    static final double CARD_NARROWEST = 240;

    /** The least distance from the card to the window's edge (px). */
    static final double MARGIN = 12;

    /** The distance from the ring to the card standing beside it (px). */
    static final double GAP = 14;

    /** How far the ring stands outside its control, how round its corners are, and how thick its line is (px). */
    static final double RING_PAD = 5, RING_RADIUS = 9, RING_WIDTH = 2.5;

    /** How dark the window is shaded round the hole (the founding screen's dimmer is .72 on its backdrop). */
    static final double SHADE = .66;

    private enum Mode { DOWN, OFFER, STOP }

    private final UserInterface ui;
    private Mode mode = Mode.DOWN;

    /** The layer over the window: the shade, the ring and the card, in that order; null while the tour is down. */
    private Pane layer;
    private Shape shade;
    private Rectangle ring;
    private VBox card;
    private Label words, count;
    private Button primary, quiet;

    private List<FirstHour.Stop> stops = List.of();
    private int index;

    /** The rail page the tour opened last: a stop for the same page leaves it as it stands (the scroll the last stop gave it). */
    private String opened;

    /** The control the stop points at, and the hole's and the ring's box in the scene (null: none found, the card stands in the middle). */
    private Node control;
    private Bounds ringBox;

    /** What the window looked like when the tour began, to put back: the clock, the first hour's seen steps and how the screen is drawn again. */
    private boolean startedRunning;
    private final EnumSet<FirstHour.Step> seenBefore = EnumSet.noneOf(FirstHour.Step.class);
    private Runnable again;

    /** Where the card was last placed for: the window's size and the control's box, so a pulse places it again only when one moved. */
    private double[] placedFor;

    private EventHandler<KeyEvent> keyGate;
    private Runnable pulse;
    private Scene scene;

    Tour(UserInterface ui) { this.ui = ui; }

    /* ----- what the window and the harness ask ----- */

    /** Whether the offer or a stop is up: the window's keys are the tour's. */
    boolean up() { return layer != null; }

    /** Whether the offer is what is up. */
    boolean offering() { return mode == Mode.OFFER; }

    /** The layer, null while the tour is down. */
    Pane layer() { return layer; }

    /** The card on show, null while the tour is down. */
    VBox card() { return card; }

    /** The ring on show (not visible where no control is found), null while the tour is down. */
    Rectangle ring() { return ring; }

    /** The control the stop points at, null where none is found. */
    Node control() { return control; }

    /** The stop on show (0 for the first), and how many there are. */
    int index() { return index; }
    int count() { return stops.size(); }

    /** The stop on show, null for the offer and while the tour is down. */
    FirstHour.Stop stop() { return mode == Mode.STOP ? stops.get(index) : null; }

    /** Whether the layer is the last of the window's layers: nothing is drawn over it. */
    boolean topmost() { return layer != null && !ui.windowStack.getChildren().isEmpty() && ui.windowStack.getChildren().get(ui.windowStack.getChildren().size() - 1) == layer; }

    /* ----- the ways in ----- */

    /** The offer, when a city is founded in a player's window (UserInterface.offerTour): its words and its two buttons, over the shaded city. */
    void offer() {
        if (up()) return;
        begin();
        mode = Mode.OFFER;
        buildOffer();
        place();
    }

    /** The tour from its first stop: the menu's Tutorial, and the offer's. */
    void start() {
        if (up() && mode == Mode.STOP) return;
        if (!up()) begin();
        take();
    }

    /** The offer's Tutorial: the first stop. */
    private void take() {
        stops = FirstHour.stops(ui.game, startedRunning);
        mode = Mode.STOP;
        show(0);
    }

    /** Next: the offer's Tutorial, a stop's Next, the last stop's Done. */
    void next() {
        switch (mode) {
            case OFFER -> take();
            case STOP -> { if (index + 1 < stops.size()) show(index + 1); else end(); }
            default -> { }
        }
    }

    /** Skip, one press: the offer's, or a stop's Skip tour. */
    void skip() {
        if (up()) end();
    }

    /** A key pressed while the tour is up: Enter, or Right at a stop, is Next, Esc is Skip tour, every other is swallowed (the caller consumes it). */
    void key(KeyCode code) {
        switch (code) {
            case ENTER -> next();
            case RIGHT -> { if (mode == Mode.STOP) next(); }
            case ESCAPE -> skip();
            default -> { }
        }
    }

    /**
     * The tour let go without putting anything back: another city is opening (UserInterface.leaveTheLastCity()), and the clock and the
     * screen are its own. A tour that has ended left its last stop, page and clock in the fields too; none of it is the new city's, so
     * every field is a fresh window's (NewGameCheck 19), the layer taken down first where one is up.
     */
    void drop() {
        if (layer != null) takeDown();
        mode = Mode.DOWN;
        words = null;
        count = null;
        primary = null;
        quiet = null;
        stops = List.of();
        index = 0;
        opened = null;
        control = null;
        ringBox = null;
        startedRunning = false;
        seenBefore.clear();
        again = null;
        placedFor = null;
        scene = null;
    }

    /* ----- begin, a stop, end ----- */

    private void begin() {
        UserInterface.hideTooltips();
        startedRunning = ui.clockRunning;
        if (startedRunning) {
            ui.setClockRunning(false);
            ui.redraw();        // the header's button says play now, as a press of Space leaves it
        }
        seenBefore.clear();
        seenBefore.addAll(ui.seenSteps);
        again = ui.screenAgain();
        opened = null;
        control = null;
        ringBox = null;
        placedFor = null;
        stops = List.of();
        index = 0;

        layer = new Pane();
        layer.setId(LAYER_ID);
        layer.setMinSize(0, 0);
        layer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);       // the stack fills it over the whole window
        layer.setFocusTraversable(true);
        shade = new Rectangle();
        ring = new Rectangle();
        ring.setId(RING_ID);
        ring.setFill(null);
        ring.setStroke(Color.web(Palette.ACCENT));
        ring.setStrokeWidth(RING_WIDTH);
        ring.setMouseTransparent(true);
        ring.setManaged(false);
        shade.setManaged(false);
        card = new VBox();
        card.setManaged(false);
        layer.getChildren().addAll(shade, ring, card);

        // Everything lands on the layer: the card's own buttons are the only nodes that are let have a press, a scroll goes nowhere.
        layer.addEventFilter(MouseEvent.ANY, e -> {
            if (inCard(e.getTarget())) return;
            e.consume();
            if (e.getEventType() == MouseEvent.MOUSE_PRESSED && mode == Mode.STOP && ringBox != null && ringBox.contains(e.getSceneX(), e.getSceneY())) next();
        });
        layer.addEventFilter(ScrollEvent.ANY, e -> e.consume());
        layer.addEventFilter(ContextMenuEvent.ANY, e -> e.consume());

        ui.windowStack.getChildren().add(layer);
        scene = ui.windowStack.getScene();
        if (scene != null) {
            // The keys' other halves: UserInterface's filter has the presses; what is typed and let go must reach no field and no shortcut either.
            keyGate = e -> { if (topmost() && e.getCode() != KeyCode.F11) e.consume(); };
            scene.addEventFilter(KeyEvent.ANY, keyGate);
            pulse = this::follow;
            scene.addPostLayoutPulseListener(pulse);
        }
        layer.requestFocus();
    }

    /** One stop: its page opened as the rail opens it (once per page), laid out, the control brought whole into view, the card beside it. */
    private void show(int at) {
        index = at;
        FirstHour.Stop s = stops.get(at);
        if (s.page() != null && !s.page().equals(opened)) {
            ui.openRail(s.page());
            opened = s.page();
        }
        // Over every layer the page's own draw may have laid since: the tour is the last of them.
        layer.toFront();
        settle();
        control = null;
        buildStop(s);
        placedFor = null;
        place();
    }

    /** The tour over: the layer gone, the first hour's steps, the screen and the clock as they were when it began. */
    private void end() {
        boolean openedAPage = opened != null;
        takeDown();
        ui.seenSteps.clear();
        ui.seenSteps.addAll(seenBefore);
        // The clock first, so the screen drawn again has the header's button right (pause, where the clock runs again).
        if (startedRunning) ui.setClockRunning(true);
        if (openedAPage) again.run();
        else if (startedRunning) ui.redraw();
        if (scene != null) scene.getRoot().requestFocus();
    }

    private void takeDown() {
        if (scene != null) {
            if (keyGate != null) scene.removeEventFilter(KeyEvent.ANY, keyGate);
            if (pulse != null) scene.removePostLayoutPulseListener(pulse);
        }
        keyGate = null;
        pulse = null;
        ui.windowStack.getChildren().remove(layer);
        layer = null;
        mode = Mode.DOWN;
        control = null;
        ringBox = null;
        card = null;
        ring = null;
        shade = null;
    }

    /** The window's styles and layout brought up to date, so the page just drawn has its sizes. */
    private void settle() {
        Parent root = ui.windowStack;
        root.applyCss();
        root.layout();
    }

    /* ----- the cards ----- */

    private void buildStop(FirstHour.Stop s) {
        count = label((index + 1) + " of " + stops.size(), Palette.words(11, Palette.TEXT_MUTED));
        count.setId(COUNT_ID);
        words = label(s.words(), Palette.words(13, Palette.TEXT_HEAD));
        words.setId(WORDS_ID);
        quiet = button(FirstHour.SKIP_TOUR, false);
        primary = button(index + 1 < stops.size() ? FirstHour.NEXT : FirstHour.DONE, true);
        quiet.setOnAction(e -> skip());
        primary.setOnAction(e -> next());
        card = cardOf(CARD_WIDTH, count, words, buttons(quiet, primary));
    }

    private void buildOffer() {
        count = null;
        words = label(FirstHour.OFFER, Palette.words(15, Palette.TEXT_HEAD));
        words.setId(WORDS_ID);
        quiet = button(FirstHour.SKIP, false);
        primary = button(FirstHour.TAKE, true);
        quiet.setOnAction(e -> skip());
        primary.setOnAction(e -> next());
        card = cardOf(OFFER_WIDTH, words, buttons(quiet, primary));
    }

    /** The words as a label that wraps and is never cut short. */
    private static Label label(String text, String style) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setStyle(style);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    private static Button button(String text, boolean main) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setId(main ? PRIMARY_ID : QUIET_ID);
        b.setStyle(main
                ? "-fx-font-size: 13px; -fx-text-fill: " + Palette.ON_FILL + "; -fx-background-color: " + Palette.ACCENT + "; -fx-background-radius: 8;"
                        + " -fx-padding: 8 18 8 18; -fx-cursor: hand;"
                : "-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_LABEL + "; -fx-background-color: transparent; -fx-background-radius: 8;"
                        + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8; -fx-padding: 8 14 8 14; -fx-cursor: hand;");
        return b;
    }

    private static HBox buttons(Button left, Button right) {
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox row = new HBox(10, left, push, right);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** The card: its parts in a column at this width, on the panel's ground and the accent's edge. */
    private VBox cardOf(double width, Node... parts) {
        VBox c = new VBox(10, parts);
        c.setId(CARD_ID);
        c.setManaged(false);
        c.setPrefWidth(width);
        c.setMinWidth(Region.USE_PREF_SIZE);
        c.setMaxWidth(Region.USE_PREF_SIZE);
        c.setStyle("-fx-padding: 16; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 12;"
                + " -fx-border-color: " + Palette.ACCENT + "; -fx-border-radius: 12; -fx-border-width: 1.5;");
        layer.getChildren().set(2, c);
        return c;
    }

    /* ----- placing ----- */

    /** The shade with its hole, the ring and the card laid for the window and the control as they stand now. */
    private void place() {
        if (layer == null) return;
        double w = ui.windowStack.getWidth(), h = ui.windowStack.getHeight();
        if (w <= 0 || h <= 0) return;

        Bounds target = null;
        if (mode == Mode.STOP) {
            control = current();
            if (control != null) {
                if (scrollInto(control)) settle();
                target = visibleBounds(control);
            }
        }
        ringBox = target == null ? null
                : new BoundingBox(target.getMinX() - RING_PAD, target.getMinY() - RING_PAD, target.getWidth() + 2 * RING_PAD, target.getHeight() + 2 * RING_PAD);

        Rectangle all = new Rectangle(0, 0, w, h);
        Shape next = all;
        if (ringBox != null) {
            Rectangle hole = new Rectangle(ringBox.getMinX(), ringBox.getMinY(), ringBox.getWidth(), ringBox.getHeight());
            hole.setArcWidth(2 * RING_RADIUS);
            hole.setArcHeight(2 * RING_RADIUS);
            next = Shape.subtract(all, hole);
        }
        next.setFill(Color.rgb(0, 0, 0, SHADE));
        next.setStroke(null);
        next.setManaged(false);
        layer.getChildren().set(0, next);
        shade = next;

        ring.setVisible(ringBox != null);
        if (ringBox != null) {
            ring.setX(ringBox.getMinX());
            ring.setY(ringBox.getMinY());
            ring.setWidth(ringBox.getWidth());
            ring.setHeight(ringBox.getHeight());
            ring.setArcWidth(2 * RING_RADIUS);
            ring.setArcHeight(2 * RING_RADIUS);
        }

        double first = mode == Mode.OFFER ? OFFER_WIDTH : CARD_WIDTH;
        double[] at = null;
        double wide = first;
        for (double tryWidth : new double[] {first, Math.max(CARD_NARROWEST, first - 40), CARD_NARROWEST}) {
            wide = tryWidth;
            card.setPrefWidth(wide);
            card.applyCss();
            double tall = card.prefHeight(wide);
            at = ringBox == null ? new double[] {(w - wide) / 2, (h - tall) / 2, wide, tall} : beside(w, h, ringBox, wide, tall);
            if (at != null) break;
        }
        if (at == null) {
            // Nothing stands clear of this control in this window: the card stands in the middle, and FirstHourCheck says so.
            double tall = card.prefHeight(wide);
            at = new double[] {(w - wide) / 2, (h - tall) / 2, wide, tall};
        }
        card.setPrefWidth(at[2]);
        card.resizeRelocate(at[0], at[1], at[2], at[3]);
        card.layout();
        placedFor = keyNow();
    }

    /**
     * Where a card of this size goes beside a ring in a window: below it, to its right, above it, to its left, in that order, the first
     * place where the whole card stands MARGIN inside the window and GAP clear of the ring; across the control it is centred as far as
     * the window lets it. {x, y, width, height}, or null where no side has the room.
     */
    static double[] beside(double winW, double winH, Bounds ring, double cardW, double cardH) {
        double cx = clamp(ring.getMinX() + ring.getWidth() / 2 - cardW / 2, MARGIN, winW - MARGIN - cardW);
        double cy = clamp(ring.getMinY() + ring.getHeight() / 2 - cardH / 2, MARGIN, winH - MARGIN - cardH);
        double[][] sides = {
                {cx, ring.getMaxY() + GAP},                     // below
                {ring.getMaxX() + GAP, cy},                     // right
                {cx, ring.getMinY() - GAP - cardH},             // above
                {ring.getMinX() - GAP - cardW, cy}};            // left
        for (double[] s : sides) {
            boolean inside = s[0] >= MARGIN - 1e-6 && s[1] >= MARGIN - 1e-6 && s[0] + cardW <= winW - MARGIN + 1e-6 && s[1] + cardH <= winH - MARGIN + 1e-6;
            boolean clear = s[0] + cardW <= ring.getMinX() - GAP + 1e-6 || s[0] >= ring.getMaxX() + GAP - 1e-6
                    || s[1] + cardH <= ring.getMinY() - GAP + 1e-6 || s[1] >= ring.getMaxY() + GAP - 1e-6;
            if (inside && clear) return new double[] {s[0], s[1], cardW, cardH};
        }
        return null;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    /** A pulse's look: the card is placed again when the window or the control moved since it was. */
    private void follow() {
        if (layer == null || mode == Mode.DOWN) return;
        if (!Arrays.equals(placedFor, keyNow())) place();
    }

    /** The window's size and the control's box as they stand (NaN for no control), what place() was made for. */
    private double[] keyNow() {
        double w = ui.windowStack.getWidth(), h = ui.windowStack.getHeight();
        Bounds b = null;
        if (mode == Mode.STOP) {
            Node c = current();
            b = c == null ? null : visibleBounds(c);
        }
        return b == null ? new double[] {w, h, Double.NaN, Double.NaN, Double.NaN, Double.NaN}
                : new double[] {w, h, b.getMinX(), b.getMinY(), b.getMaxX(), b.getMaxY()};
    }

    /* ----- finding the control, and bringing it into view ----- */

    /** The control the stop names, where the window shows it: the one held while it is still on show, else the first on show with the id, else with its fallback's. */
    private Node current() {
        if (control != null && shown(control)) return control;
        FirstHour.Stop s = stops.get(index);
        Node own = find(s.control());
        return own == null && s.fallback() != null ? find(s.fallback()) : own;
    }

    /** The first node under the window's own layers (not this one) with this id that is on show, or null. */
    private Node find(String id) {
        List<Node> layers = ui.windowStack.getChildren();
        if (layers.isEmpty()) return null;
        Node[] hit = {null};
        walk(layers.get(0), n -> { if (hit[0] == null && id.equals(n.getId()) && shown(n)) hit[0] = n; });
        return hit[0];
    }

    private static void walk(Node n, Consumer<Node> each) {
        each.accept(n);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) walk(k, each);
    }

    /** Whether a node is on show: in the scene, every ancestor visible, and some of it inside every scroller it stands in. */
    static boolean shown(Node n) {
        if (n.getScene() == null) return false;
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return visibleBounds(n) != null;
    }

    /** A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. */
    static Bounds visibleBounds(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        double minX = b.getMinX(), minY = b.getMinY(), maxX = b.getMaxX(), maxY = b.getMaxY();
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (!(p instanceof ScrollPane sp)) continue;
            Bounds v = sp.localToScene(sp.getLayoutBounds());
            minX = Math.max(minX, v.getMinX());
            minY = Math.max(minY, v.getMinY());
            maxX = Math.min(maxX, v.getMaxX());
            maxY = Math.min(maxY, v.getMaxY());
        }
        return maxX - minX < .5 || maxY - minY < .5 ? null : new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Every scroller the control stands in scrolled so it stands whole in its viewport, centred where it can be; the ones it already
     * stands whole in are left where they are. Whether any moved.
     */
    private static boolean scrollInto(Node n) {
        boolean moved = false;
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (!(p instanceof ScrollPane sp) || sp.getContent() == null) continue;
            Bounds b = sp.getContent().sceneToLocal(n.localToScene(n.getLayoutBounds()));
            double view = sp.getViewportBounds().getHeight(), run = sp.getContent().getLayoutBounds().getHeight() - view, span = sp.getVmax() - sp.getVmin();
            if (b == null || view <= 0 || run <= 0 || span <= 0) continue;
            double now = (sp.getVvalue() - sp.getVmin()) / span * run;
            if (b.getMinY() >= now - .5 && b.getMaxY() <= now + view + .5) continue;
            double want = clamp(b.getHeight() >= view ? b.getMinY() : b.getMinY() - (view - b.getHeight()) / 2, 0, run);
            sp.setVvalue(sp.getVmin() + want / run * span);
            moved = true;
        }
        return moved;
    }

    private boolean inCard(Object target) {
        for (Node p = target instanceof Node at ? at : null; p != null; p = p.getParent()) if (p == card) return true;
        return false;
    }
}
