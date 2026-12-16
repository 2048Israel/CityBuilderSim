package ham.citybuildersim.ui;

import ham.citybuildersim.Formats;
import ham.citybuildersim.Sankey;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The one Sankey drawer (UX24, docs/queue/UX24.md 2): a laid-out {@link Sankey} drawn through Kept, with a camera that zooms
 * and pans. Trade's river and a sector's Operations are drawn on it, and every flow a later screen adds (the Bank's sheet,
 * Trade's goods by partner, a plant's month, the chain's picture) is drawn on it and writes no drawer of its own.
 *
 * <p>WHY. Until UX24 each flow had its own painter: the river's (TradeScreen.bopRiver, with its own ribbon, bar and label
 * code), the refinery's and the materials industries' (SectorScreen.ribbon), and the Operations card none at all (columns
 * and chevrons). Three painters drew the same ribbon three ways, and none could zoom: a band worth $347k beside one worth
 * $46M is a hair two px tall whatever the screen does. Here {@link #ribbon} is the one ribbon painter (the refinery's and the
 * materials' pictures call it too), and the camera opens the hairlines: the picture is laid out again at the zoom
 * ({@code layout(width x zoom, height x zoom)}), never magnified, so the text stays its size and a hair opens into a ribbon
 * with its label as the zoom rises (set B's mockup 20, "Zoom in and they open").
 *
 * <p>KEPT (ui/Kept.java's rules). The pane is made once through Kept.of and told its Sankey by {@link #set}, as
 * SectorScreen.RefineryPicture is; it paints again only where the Sankey, its size or the camera's zoom moved (records compare
 * by value), its shapes handed back by a pool of its own. Its controls, its viewport and its overview's frame are its own,
 * made new once in its life. THE CAMERA IS THE VIEW'S, never the model's: a {@link Camera} the screen keeps while the game
 * runs (never saved), so the clock's redraw sets the figures and never the zoom or the place, and a page built new draws at
 * the same camera. It fits on open: a camera told another subject ({@link Camera#on}) goes back to fit.
 *
 * <p>Every figure is the Sankey's (a public getter's, put there by the model's builder); the pane formats and places, and
 * works out nothing.
 */
public final class SankeyPane extends Pane {

    /** Extra marks beside a node, drawn in the drawer's kept paint scope. Equality is the paint stamp. */
    public interface NodePainter { List<Node> paint(Sankey.Node node, Sankey.Box box); }

    private NodePainter nodePainter, paintedNodePainter;
    private boolean showCents, paintedCents;
    private boolean hatchGlobeNodes, lightNodes, paintedHatchGlobeNodes, paintedLightNodes;
    private Set<Sankey.Link> selected;
    private Consumer<Sankey.Link> linkHover;
    private java.util.function.Function<Sankey.Link, String> linkTip;
    private Consumer<Sankey.Layout> layoutChanged;
    private final Map<String, List<Node>> nodeMarks = new HashMap<>();
    private final Map<Sankey.Link, Label> linkLabels = new HashMap<>();

    /** Lights these exact links and their ends; null restores the ordinary pointer light. */
    public void lit(Collection<Sankey.Link> links) { selected = links == null ? null : Set.copyOf(links); refreshLight(); }
    public void onLink(Consumer<Sankey.Link> hover) { linkHover = hover; }
    public void linkTip(java.util.function.Function<Sankey.Link, String> tip) { linkTip = tip; }
    public void onLayout(Consumer<Sankey.Layout> changed) { layoutChanged = changed; }

    /** The normal camera and drawer, with a sector's works and tank painted by its caller (UX26). */
    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, NodePainter paint) {
        return of(s, width, height, open, null, null, paint);
    }

    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera,
                                java.util.function.Function<Sankey.Node, String> icon, NodePainter paint) {
        return of(s, width, height, open, camera, icon, paint, false, false);
    }

    /** ChainPane alone opts in to globe hatching and lighting the nodes as well as the ribbons. */
    static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera,
                         java.util.function.Function<Sankey.Node, String> icon, NodePainter paint,
                         boolean hatchGlobeNodes, boolean lightNodes) {
        return of(s, width, height, open, camera, icon, paint, hatchGlobeNodes, lightNodes, false);
    }

    /** Household-sized sums (HHS2). Keep even a sub-dollar ribbon legible at the foot of a small payslip. */
    static SankeyPane withCents(Sankey s, double width, double height, Consumer<String> open, Camera camera,
                                java.util.function.Function<Sankey.Node, String> icon) {
        return of(s, width, height, open, camera, icon, null, false, false, true);
    }

    private static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera,
                                 java.util.function.Function<Sankey.Node, String> icon, NodePainter paint,
                                 boolean hatchGlobeNodes, boolean lightNodes, boolean showCents) {
        SankeyPane p = Kept.of(SankeyPane.class, SankeyPane::new);
        if (paint == null) p.deferNodeOpen(null, null);
        p.open = open;
        p.icon = icon;
        p.nodePainter = paint;
        p.hatchGlobeNodes = hatchGlobeNodes;
        p.lightNodes = lightNodes;
        p.showCents = showCents;
        if (camera != null) p.camera = camera;
        p.set(s, width, height);
        return p;
    }

    /* ================================================================
       THE SIZES
       ================================================================ */

    /** The panel's width (PanelPieces.CARD_WIDE). */
    public static final double PANEL = PanelPieces.CARD_WIDE;

    /** Wide's width. */
    public static final double WIDE = 1180;

    /** The least a drawing stands, px: the river's height since 0.7.35. */
    public static final double TALL = 260;

    /** The strip of column heads over the drawing. */
    static final double HEAD_TALL = 16;

    /** The camera's row under the drawing. */
    static final double FOOT_TALL = 24;

    /** The most the camera zooms: 800%. */
    public static final double MOST_ZOOM = 8;

    /** One press of + or −, or one notch of the wheel. */
    public static final double ZOOM_STEP = 1.25;

    /** A double-click on a node zooms until the node stands this share of the view's height (MOST_ZOOM at the most). */
    static final double FOCUS_SHARE = .5;

    /** The overview's width, in the view's corner while zoomed in. */
    static final double OVERVIEW_WIDE = 120;

    /** A ribbon's colour, see-through so a ribbon crossing another still reads as two (the river's .55). */
    static final double RIBBON_ALPHA = .55;

    /** ...lit: the bands of the node under the pointer, and the rest dimmed. */
    static final double LIT = 1, DIM = .15;

    /** A tooltip's wait, JavaFX's own default (what Tooltip.install gave the river's bars). */
    static final double TIP_MILLIS = 1000;

    /** A node's picture beside its name, px: the label's own size (Palette.SIZE_CAPTION) and the stroke's room round it. */
    static final double TAG_ICON = Palette.SIZE_CAPTION + 3;

    /* ================================================================
       THE CAMERA
       ================================================================ */

    /**
     * Where a Sankey is looked at from: its zoom (1 is fit, MOST_ZOOM the most) and the view's top-left in the zoomed layout's
     * px. The view's, never the model's: a screen keeps one for each place it draws a Sankey, while the game runs, never saved.
     */
    public static final class Camera {
        double zoom = 1, x, y;
        private Object subject;

        /** The zoom, 1 at fit. */
        public double zoom() { return zoom; }

        /** The view's left in the zoomed layout, px. */
        public double x() { return x; }

        /** The view's top in the zoomed layout, px. */
        public double y() { return y; }

        /** Back to the start: the whole Sankey in view. */
        public void fit() {
            zoom = 1;
            x = 0;
            y = 0;
        }

        /** Set whole (a bench's, to put a page built new at the same camera): clamped when it is drawn. */
        public void set(double zoom, double x, double y) {
            this.zoom = Math.max(1, Math.min(MOST_ZOOM, zoom));
            this.x = x;
            this.y = y;
        }

        /** The camera on this subject (a sector, the river): one it was not on goes back to fit. Returns itself. */
        public Camera on(Object subject) {
            if (!java.util.Objects.equals(subject, this.subject)) {
                fit();
                this.subject = subject;
            }
            return this;
        }

        @Override
        public String toString() {
            return String.format("%.0f%% at (%.1f, %.1f)", zoom * 100, x, y);
        }
    }

    /* ================================================================
       THE PANE
       ================================================================ */

    private Sankey sankey;
    private double width = PANEL, height = TALL, least = TALL;
    private Consumer<String> open;
    /** Only the combined chain opts in; other callers retain immediate navigation. All state is FX-thread only. */
    private Object nodeOpenContext;
    private java.util.function.BooleanSupplier nodeOpenActive;
    private javafx.animation.PauseTransition pendingNodeOpen;
    private long nodeOpenTicket;
    private boolean watchesNodeOpen;
    private final javafx.event.EventHandler<MouseEvent> cancelNodePress = e -> cancelNodeOpen();
    private final javafx.event.EventHandler<javafx.scene.input.ScrollEvent> cancelNodeScroll = e -> cancelNodeOpen();

    private Camera camera = new Camera();
    /** What picture each node wears beside its name (a Pieces.icon path), or null for none: set by of(), never compared as a function (see paintedIcons). */
    private java.util.function.Function<Sankey.Node, String> icon;
    /** The pictures painted last, by node key: a repaint is due where they differ, so a new function that answers the same is no repaint. */
    private Map<String, String> paintedIcons = Map.of();

    /** What was painted last: the Sankey and its layout at the camera's zoom (a bench reads them: no repaint is the same record). */
    Sankey paintedSankey;
    Sankey.Layout painted;
    /** ...and the size it was laid out at, camera's zoom included. */
    private double paintedW = -1, paintedH = -1;
    /** The layout at fit, for the overview. */
    private Sankey.Layout fitted;

    private final Kept.Pool shapes = new Kept.Pool();
    private final Pane heads = new Pane(), headsStrip = new Pane(heads);
    private final Pane canvas = new Pane(), view = new Pane(canvas);
    private final Pane overview = new Pane(), miniatures = new Pane();
    private final Rectangle overviewFrame = new Rectangle(), overviewView = new Rectangle();
    private final Rectangle viewClip = new Rectangle(), headsClip = new Rectangle();
    private final Label zoomOut = control("−"), zoomIn = control("+"), fit = control("Fit"), zoomShown = new Label("100%");
    private final HBox foot = new HBox(6);

    /** The ribbons painted last, by the link they draw, for the pointer's light. */
    private final Map<Sankey.Link, Path> ribbonsPainted = new HashMap<>();
    /** The node the pointer is over, or null. */
    private String lit;
    private double pressX, pressY, pressCameraX, pressCameraY;

    SankeyPane() {
        headsStrip.setClip(headsClip);
        headsStrip.setManaged(false);
        view.setManaged(false);
        foot.setManaged(false);
        overview.setManaged(false);
        view.setClip(viewClip);
        canvas.setManaged(false);
        heads.setManaged(false);
        overviewFrame.setFill(Color.web(Palette.PINNED, .92));
        overviewFrame.setStroke(Color.web(Palette.TEXT_SPENT));
        overviewView.setFill(Color.TRANSPARENT);
        overviewView.setStroke(Color.web(Palette.TEXT_LABEL));
        overviewView.setStrokeWidth(1.5);
        overviewView.setMouseTransparent(true);
        miniatures.setMouseTransparent(true);
        overview.getChildren().addAll(overviewFrame, miniatures, overviewView);
        overview.setVisible(false);
        overview.setCursor(Cursor.HAND);
        view.getChildren().add(overview);

        zoomShown.setStyle(Palette.figure(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        zoomShown.setMinWidth(40);
        zoomShown.setAlignment(Pos.CENTER);
        foot.setAlignment(Pos.CENTER_RIGHT);
        foot.getChildren().addAll(zoomOut, zoomShown, zoomIn, fit);
        getChildren().addAll(headsStrip, view, foot);

        // The camera's hands: made once in the pane's life, on its own nodes (never a node a pool hands back).
        zoomOut.setOnMouseClicked(e -> zoomAt(width / 2, height / 2, 1 / ZOOM_STEP));
        zoomIn.setOnMouseClicked(e -> zoomAt(width / 2, height / 2, ZOOM_STEP));
        fit.setOnMouseClicked(e -> {
            camera.fit();
            paint();
        });
        // The wheel zooms at the pointer; at fit a turn out is the page's scroll, not the picture's.
        view.setOnScroll(e -> {
            if (e.getDeltaY() == 0) return;
            double f = e.getDeltaY() > 0 ? ZOOM_STEP : 1 / ZOOM_STEP;
            if (f < 1 && camera.zoom <= 1) return;
            zoomAt(e.getX(), e.getY(), f);
            e.consume();
        });
        // A drag pans.
        view.setOnMousePressed(e -> {
            pressX = e.getX();
            pressY = e.getY();
            pressCameraX = camera.x;
            pressCameraY = camera.y;
        });
        view.setOnMouseDragged(e -> {
            if (camera.zoom <= 1) return;
            camera.x = pressCameraX - (e.getX() - pressX);
            camera.y = pressCameraY - (e.getY() - pressY);
            place();
        });
        // A click on the overview moves the view there.
        overview.setOnMousePressed(MouseEvent::consume);
        overview.setOnMouseDragged(MouseEvent::consume);
        overview.setOnMouseClicked(e -> {
            e.consume();
            double z = camera.zoom, k = width / OVERVIEW_WIDE;
            camera.x = e.getX() * k * z - width / 2;
            camera.y = e.getY() * k * z - height / 2;
            place();
        });
    }

    /** A camera control: a word in a chip. */
    static Label control(String words) {
        Label c = new Label(words);
        c.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + " -fx-padding: 1 7 1 7; -fx-background-radius: 3;"
                + " -fx-border-radius: 3; -fx-border-color: " + Palette.TEXT_SPENT + "; -fx-border-width: 1;");
        c.setCursor(Cursor.HAND);
        return c;
    }

    /**
     * The pane for this Sankey in a page's draw: the one the page made last time, told its Sankey, or a new one. {@code width}
     * is the panel's ({@link #PANEL}) or Wide's ({@link #WIDE}); the drawing stands {@code height} tall at the least, taller
     * where its labels need it ({@link Sankey#tallFor}); {@code open} opens a node's door. Its own camera, at fit.
     */
    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open) {
        return of(s, width, height, open, (Camera) null);
    }

    /** ...at the screen's camera, which a page built new shares, and the clock's redraw never moves. */
    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera) {
        return of(s, width, height, open, camera, null, null);
    }

    /**
     * ...and with a picture beside each node's name (UX20, Jerus 12-02: a flow's labels carry their pictograms): {@code icon} gives
     * the Icons path a node wears, or null for none, drawn at the label's size in the label's colour. A pane made by this and a
     * pane made by either overload above are drawn alike but for the pictures; null for {@code icon} is the overload above, its
     * camera the pane's own at fit.
     */
    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open,
                                java.util.function.Function<Sankey.Node, String> icon) {
        return of(s, width, height, open, null, icon);
    }

    /** ...at the screen's camera, with the pictures. */
    public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera,
                                java.util.function.Function<Sankey.Node, String> icon) {
        return of(s, width, height, open, camera, icon, null);
    }

    /** The month's Sankey: painted again only where it, the size or the camera's zoom moved. */
    public void set(Sankey s, double width) {
        set(s, width, least);
    }

    void set(Sankey s, double width, double least) {
        Sankey sized = s.withStyle(s.style().sizedAs(width >= WIDE ? Sankey.Style.WIDE : Sankey.Style.PANEL));
        this.least = least;
        double tall = sized.tallFor(least);
        this.sankey = sized;
        this.width = width;
        this.height = tall;
        double whole = HEAD_TALL + tall + FOOT_TALL;
        setMinSize(width, whole);
        setPrefSize(width, whole);
        setMaxSize(width, whole);
        headsStrip.resizeRelocate(0, 0, width, HEAD_TALL);
        headsClip.setWidth(width);
        headsClip.setHeight(HEAD_TALL);
        view.resizeRelocate(0, HEAD_TALL, width, tall);
        viewClip.setWidth(width);
        viewClip.setHeight(tall);
        foot.resizeRelocate(0, HEAD_TALL + tall, width, FOOT_TALL);
        paint();
    }

    /** The camera the pane draws at. */
    public Camera camera() {
        return camera;
    }

    /** The Sankey on show. */
    public Sankey sankey() {
        return sankey;
    }

    /** The layout on show, at the camera's zoom. */
    public Sankey.Layout laidOut() {
        return painted;
    }

    /** The drawing's size, px: the viewport the camera looks through. */
    public double viewWidth() { return width; }
    public double viewHeight() { return height; }

    /** What the pane holds now, for the bench (KeptBench.partsOf): the bands, the boxes and the labels, then the heads. */
    List<Node> parts() {
        List<Node> out = new ArrayList<>(canvas.getChildren());
        out.addAll(heads.getChildren());
        return out;
    }

    /** A node's box as painted, for the bench's double-click (KeptBench.sankeyClick), or null. */
    Rectangle boxNode(String key) {
        for (Node n : canvas.getChildren()) if (n instanceof Rectangle r && key.equals(r.getUserData())) return r;
        return null;
    }

    /* ================================================================
       THE CAMERA'S MOVES
       ================================================================ */

    /** Zooms by a factor, the point under (px, py) of the view held where it is. */
    public void zoomAt(double px, double py, double factor) {
        double z = camera.zoom, next = Math.max(1, Math.min(MOST_ZOOM, z * factor));
        if (next == z) return;
        double fx = (camera.x + px) / (width * z), fy = (camera.y + py) / (height * z);
        camera.zoom = next;
        camera.x = fx * width * next - px;
        camera.y = fy * height * next - py;
        paint();
    }

    /** A double-click on a node: zoomed until it stands FOCUS_SHARE of the view's height, MOST_ZOOM at the most, and centred. */
    public void focus(String key) {
        Sankey.Box at = fitted == null ? null : fitted.box(key);
        if (at == null) return;
        double z = Math.max(camera.zoom, Math.min(MOST_ZOOM, FOCUS_SHARE * height / Math.max(at.h(), 1e-9)));
        camera.zoom = Math.max(1, z);
        Sankey.Layout L = sankey.layout(width * camera.zoom, height * camera.zoom);
        Sankey.Box b = L.box(key);
        camera.x = b.x() + b.w() / 2 - width / 2;
        camera.y = b.middle() - height / 2;
        paint();
    }

    /** The camera held inside the zoomed picture. */
    private void clamp() {
        double z = camera.zoom;
        camera.x = Math.max(0, Math.min(camera.x, width * z - width));
        camera.y = Math.max(0, Math.min(camera.y, height * z - height));
    }

    /** The picture moved under the view, and the overview's frame with it: no shape painted again. */
    private void place() {
        clamp();
        canvas.setTranslateX(-camera.x);
        canvas.setTranslateY(-camera.y);
        heads.setTranslateX(-camera.x);
        double k = OVERVIEW_WIDE / width, z = camera.zoom;
        overviewView.setX(camera.x * k / z);
        overviewView.setY(camera.y * k / z);
        overviewView.setWidth(width * k / z);
        overviewView.setHeight(height * k / z);
        overview.setVisible(z > 1);
        zoomShown.setText(Math.round(z * 100) + "%");
        zoomOut.setDisable(z <= 1);
        zoomIn.setDisable(z >= MOST_ZOOM);
    }

    /* ================================================================
       THE PAINT
       ================================================================ */

    /** The Sankey laid out at the camera's zoom, painted where it moved, then placed under the view. */
    private void paint() {
        if (sankey == null) return;
        // UX20 (REV-UX20, timing): the same Sankey at the same size is the same layout, so a redraw that changed nothing lays nothing out.
        double laidW = width * camera.zoom, laidH = height * camera.zoom;
        Sankey.Layout L = painted != null && laidW == paintedW && laidH == paintedH && sankey.equals(paintedSankey) ? painted : sankey.layout(laidW, laidH);
        Map<String, String> icons = iconsOf();
        if (!(L.equals(painted) && sankey.equals(paintedSankey) && icons.equals(paintedIcons) && java.util.Objects.equals(nodePainter, paintedNodePainter)
                && hatchGlobeNodes == paintedHatchGlobeNodes && lightNodes == paintedLightNodes && showCents == paintedCents)) {
            Sankey.Layout atFit = camera.zoom == 1 ? L : sankey.layout(width, height);
            painted = L;
            paintedW = laidW;
            paintedH = laidH;
            paintedSankey = sankey;
            paintedIcons = icons;
            paintedNodePainter = nodePainter;
            paintedHatchGlobeNodes = hatchGlobeNodes;
            paintedLightNodes = lightNodes;
            paintedCents = showCents;
            fitted = atFit;
            List<Node> shown = new ArrayList<>(), words = new ArrayList<>(), small = new ArrayList<>();
            // A node under the pointer keeps its light across a repaint (a pointer that has not moved sends no mouse-entered).
            String hover = null;
            for (Node n : canvas.getChildren()) {
                if (n instanceof Rectangle r && r.isHover() && r.getUserData() instanceof String k) hover = k;
            }
            lit = hover;
            Kept.draw(shapes, () -> {
                ribbonsPainted.clear();
                nodeMarks.clear();
                linkLabels.clear();
                Kept.scope("ribbons", () -> {
                    for (Sankey.Ribbon r : L.ribbons()) shown.add(band(r));
                });
                Kept.scope("boxes", () -> {
                    for (Sankey.Box b : L.boxes()) {
                        List<Node> marks = new ArrayList<>();
                        marks.add(box(b));
                        if (nodePainter != null) {
                            List<Node> extra = Kept.scope(b.key(), () -> nodePainter.paint(sankey.node(b.key()), b));
                            for (Node mark : extra) if (!mark.isMouseTransparent()) {
                                Kept.give(mark.onMouseEnteredProperty(), e -> light(b.key()));
                                Kept.give(mark.onMouseExitedProperty(), e -> light((String) null));
                                Kept.give(mark.onMouseClickedProperty(), e -> nodeClick(b.key(), e, true));
                            }
                            marks.addAll(extra);
                        }
                        nodeMarks.put(b.key(), marks);
                        shown.addAll(marks);
                    }
                });
                Kept.scope("labels", () -> {
                    for (Sankey.Tag t : L.tags()) {
                        Node tag = Kept.scope(t.key(), () -> tag(t));
                        shown.add(tag);
                        nodeMarks.get(t.key()).add(tag);
                    }
                });
                if (nodePainter != null) Kept.scope("ribbon-labels", () -> {
                    List<javafx.geometry.Bounds> occupied = new ArrayList<>();
                    for (Sankey.Tag tag : L.tags()) occupied.add(new javafx.geometry.BoundingBox(
                            tag.x() - (tag.side() == Sankey.Side.LEFT ? tag.width() : tag.side() == Sankey.Side.CENTER ? tag.width() / 2 : 0),
                            tag.y(), tag.width(), sankey.style().labelTall()));
                    List<Sankey.Ribbon> largest = new ArrayList<>(L.ribbons());
                    largest.sort(java.util.Comparator.comparingDouble((Sankey.Ribbon r) -> r.link().amount()).reversed());
                    for (Sankey.Ribbon r : largest) {
                        if (r.link().note() == null || r.x2() <= r.x1()) continue;
                        double x = (r.x1() + r.x2()) / 2 - 85, y = (r.a0() + r.b0()) / 2;
                        javafx.geometry.Bounds bounds = new javafx.geometry.BoundingBox(x, y, 170, 28);
                        if (occupied.stream().anyMatch(b -> b.intersects(bounds))) continue;
                        occupied.add(bounds);
                        Label label = Kept.label(r.link().note());
                        label.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL) + ";-fx-background-color:" + Palette.RAISED + ";");
                        label.setMaxWidth(170);
                        label.setWrapText(true);
                        label.resizeRelocate(x, y, 170, 28);
                        label.setMouseTransparent(true);
                        shown.add(label);
                        linkLabels.put(r.link(), label);
                    }
                });
                Kept.scope("heads", () -> {
                    for (Sankey.Head h : L.heads()) if (!h.words().isEmpty()) words.add(head(h));
                });
                Kept.scope("overview", () -> {
                    double k = OVERVIEW_WIDE / width;
                    for (Sankey.Box b : atFit.boxes()) {
                        Rectangle m = Kept.of(Rectangle.class, Rectangle::new);
                        m.setX(b.x() * k);
                        m.setY(b.y() * k);
                        m.setWidth(Math.max(1, b.w() * k));
                        m.setHeight(Math.max(1, b.h() * k));
                        m.setFill(Color.web(colour(sankey.node(b.key()))));
                        m.setStroke(null);
                        small.add(m);
                    }
                });
            });
            Kept.set(canvas.getChildren(), shown);
            Kept.set(heads.getChildren(), words);
            Kept.set(miniatures.getChildren(), small);
            double k = OVERVIEW_WIDE / width;
            overviewFrame.setWidth(OVERVIEW_WIDE);
            overviewFrame.setHeight(height * k);
            overview.resizeRelocate(width - OVERVIEW_WIDE - 6, 6, OVERVIEW_WIDE, height * k);
        }
        place();
        refreshLight();
        if (layoutChanged != null) layoutChanged.accept(painted);
    }

    /** A band: the one painter, in its outer node's colour (a source's on the left, a use's on the right), hatched abroad, outlined when it closes. */
    private Path band(Sankey.Ribbon r) {
        Sankey.Link l = r.link();
        Sankey.Node a = sankey.node(l.from()), b = sankey.node(l.to());
        boolean closing = l.kind() == Sankey.Kind.CLOSING || a.closing() || b.closing();
        String c = colour(a.closing() || a.column() > 0 ? b : a);
        Path p = ribbon(r.x1(), r.a0(), r.a1(), r.x2(), r.b0(), r.b1(), closing ? Palette.TEXT_LABEL : c, closing ? Palette.TEXT_LABEL : c,
                closing ? 1 : RIBBON_ALPHA, closing || l.kind() == Sankey.Kind.ABROAD, closing);
        ribbonsPainted.put(l, p);
        p.setUserData(l);
        if (r.x2() <= r.x1()) {
            // Real returns use a lane at the foot; both attachments keep the one dollar scale.
            double lane = paintedH - 8, t = r.thickness(), x1 = r.x1(), x2 = r.x2();
            p.getElements().setAll(new MoveTo(x1, r.a0()),
                    new CubicCurveTo(x1 + 24, r.a0(), x1 + 24, lane - t, x1, lane - t), new LineTo(x2, lane - t),
                    new CubicCurveTo(x2 - 24, lane - t, x2 - 24, r.b0(), x2, r.b0()), new LineTo(x2, r.b1()),
                    new CubicCurveTo(x2 - 24, r.b1(), x2 - 24, lane, x2, lane), new LineTo(x1, lane),
                    new CubicCurveTo(x1 + 24, lane, x1 + 24, r.a1(), x1, r.a1()), new ClosePath());
        }
        Kept.give(p.onMouseEnteredProperty(), e -> {
            if (linkHover != null) linkHover.accept(l);
            if (linkTip != null) Kept.tip(p, linkTip.apply(l), TIP_MILLIS);
        });
        Kept.give(p.onMouseExitedProperty(), e -> { if (linkHover != null) linkHover.accept(null); });
        Kept.give(p.mouseTransparentProperty(), false);
        Kept.give(p.opacityProperty(), light(l));
        Kept.tip(p, l.note() != null ? l.note() : a.label() + " → " + b.label() + ": " + figure(l.amount()) + ", " + Formats.INSTANCE.pct(sankey.share(l)) + " of "
                + a.label().toLowerCase(), TIP_MILLIS);
        if (l.key() != null && l.key().startsWith("UNRECORDED:")) {
            p.setStroke(Color.web(c));
            p.getStrokeDashArray().setAll(4.0, 3.0);
        }
        return p;
    }

    /** A node's box: filled in its tone, or outlined and hatched where it is a difference; under the pointer it lifts its own bands. */
    private Rectangle box(Sankey.Box b) {
        Sankey.Node n = sankey.node(b.key());
        Rectangle r = Kept.of(Rectangle.class, Rectangle::new);
        r.setX(b.x());
        r.setY(b.y());
        r.setWidth(b.w());
        r.setHeight(Math.max(1, b.h()));
        r.setArcWidth(n.closing() ? 0 : 4);
        r.setArcHeight(n.closing() ? 0 : 4);
        if (n.closing()) {
            r.setFill(SectorScreen.hatch(Palette.TEXT_LABEL, 1));
            r.setStroke(Color.web(Palette.TEXT_LABEL));
            r.getStrokeDashArray().setAll(3.0, 2.0);
        } else {
            r.setFill(hatchGlobeNodes && n.icon() == Sankey.Icon.GLOBE ? SectorScreen.hatch(colour(n), 1) : Color.web(colour(n)));
            r.setStroke(null);
            r.getStrokeDashArray().setAll();
        }
        r.setUserData(n.key());
        String key = n.key(), door = n.door();
        Kept.give(r.onMouseEnteredProperty(), e -> light(key));
        Kept.give(r.onMouseExitedProperty(), e -> light((String) null));
        Kept.give(r.onMouseClickedProperty(), e -> nodeClick(key, e, false));
        Kept.give(r.cursorProperty(), door != null ? Cursor.HAND : Cursor.DEFAULT);
        Kept.tip(r, n.label() + "\n" + figure(sankey.value(key)) + (n.note() == null ? "" : "\n" + n.note()), TIP_MILLIS);
        return r;
    }

    /** Platform multi-click time, milliseconds; Glass requires its event thread (the FX thread here). */
    static long multiClickMillis() { return com.sun.glass.ui.View.getMultiClickTime(); }

    /** Opt in to single-open / double-focus only while this exact caller context is still current. */
    public void deferNodeOpen(Object context, java.util.function.BooleanSupplier active) {
        boolean wasActive = nodeOpenActive != null;
        if (!java.util.Objects.equals(context, nodeOpenContext) || (wasActive && active == null)) cancelNodeOpen();
        nodeOpenContext = context;
        nodeOpenActive = active;
        if (active != null && !watchesNodeOpen) {
            watchesNodeOpen = true;
            sceneProperty().addListener((o, before, after) -> nodeOpenScene(before, after));
            visibleProperty().addListener((o, before, after) -> { if (!after) cancelNodeOpen(); });
            nodeOpenScene(null, getScene());
        } else if (watchesNodeOpen && wasActive != (active != null)) {
            nodeOpenScene(getScene(), getScene());
        }
    }

    private void nodeOpenScene(javafx.scene.Scene before, javafx.scene.Scene after) {
        cancelNodeOpen();
        if (before != null) {
            before.removeEventFilter(MouseEvent.MOUSE_PRESSED, cancelNodePress);
            before.removeEventFilter(MouseEvent.MOUSE_DRAGGED, cancelNodePress);
            before.removeEventFilter(javafx.scene.input.ScrollEvent.SCROLL, cancelNodeScroll);
        }
        if (after != null && nodeOpenActive != null) {
            after.addEventFilter(MouseEvent.MOUSE_PRESSED, cancelNodePress);
            after.addEventFilter(MouseEvent.MOUSE_DRAGGED, cancelNodePress);
            after.addEventFilter(javafx.scene.input.ScrollEvent.SCROLL, cancelNodeScroll);
        }
    }

    /** Invalidate both the timer and a finished event that might already be queued. */
    public void cancelNodeOpen() {
        nodeOpenTicket++;
        if (pendingNodeOpen != null) {
            pendingNodeOpen.stop();
            pendingNodeOpen.setOnFinished(null);
            pendingNodeOpen = null;
        }
    }

    private boolean nodeOpenShown() {
        if (nodeOpenActive == null || !nodeOpenActive.getAsBoolean() || getScene() == null
                || getScene().getWindow() == null || !getScene().getWindow().isShowing()) return false;
        for (Node n = this; n != null; n = n.getParent()) if (!n.isVisible()) return false;
        return true;
    }

    private void nodeClick(String key, MouseEvent e, boolean painterMark) {
        if (e.getButton() != MouseButton.PRIMARY || !e.isStillSincePress()) return;
        Sankey.Node node = sankey.node(key);
        if (node == null) return;
        if (nodeOpenActive == null) {
            if (e.getClickCount() == 2) focus(key);
            else if ((e.getClickCount() == 1 || painterMark) && node.door() != null && open != null) open.accept(node.door());
            return;
        }
        cancelNodeOpen();
        if (!nodeOpenShown()) return;
        if (e.getClickCount() == 2) { focus(key); return; }
        if (e.getClickCount() != 1 || node.door() == null || open == null) return;
        long ticket = nodeOpenTicket;
        Object context = nodeOpenContext;
        String door = node.door();
        javafx.animation.PauseTransition timer = new javafx.animation.PauseTransition(javafx.util.Duration.millis(multiClickMillis()));
        pendingNodeOpen = timer;
        timer.setOnFinished(event -> {
            if (pendingNodeOpen != timer || nodeOpenTicket != ticket) return;
            pendingNodeOpen = null;
            timer.setOnFinished(null);
            Sankey.Node current = sankey.node(key);
            if (nodeOpenShown() && java.util.Objects.equals(context, nodeOpenContext) && current != null
                    && java.util.Objects.equals(door, current.door()) && open != null) open.accept(door);
        });
        timer.play();
    }

    /** Actual painted hit targets for the real-window guard. */
    List<Node> nodeParts(String key) { return List.copyOf(nodeMarks.getOrDefault(key, List.of())); }

    /** The picture each node wears now, by key: none where there is no function, or where it answers null. */
    private Map<String, String> iconsOf() {
        if (icon == null || sankey == null) return Map.of();
        Map<String, String> out = new HashMap<>();
        for (Sankey.Node n : sankey.nodes()) {
            String path = icon.apply(n);
            if (path != null) out.put(n.key(), path);
        }
        return out;
    }

    /** A node's words: its name over its figure, beside the first and last columns and over the middle ones on a halo. */
    private VBox tag(Sankey.Tag t) {
        Sankey.Node n = sankey.node(t.key());
        boolean left = t.side() == Sankey.Side.LEFT, centre = t.side() == Sankey.Side.CENTER;
        String mark = paintedIcons.get(n.key());
        Label name = mark == null ? Kept.label(n.label()) : Kept.label(n.label(), Pieces.icon(mark, Palette.TEXT_BODY, TAG_ICON));
        // Declare both states even without a mark: a pooled label may previously have carried an icon.
        Kept.give(name.contentDisplayProperty(), left ? ContentDisplay.RIGHT : ContentDisplay.LEFT);
        Kept.give(name.graphicTextGapProperty(), 3.0);
        name.setWrapText(true);
        name.setMaxWidth(t.width());
        name.setAlignment(left ? Pos.CENTER_RIGHT : centre ? Pos.CENTER : Pos.CENTER_LEFT);
        String halo = t.halo() ? " -fx-background-color: " + Palette.PINNED + "e0; -fx-background-radius: 3; -fx-padding: 0 3 0 3;" : "";
        name.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_BODY) + (left ? " -fx-text-alignment: right;" : centre ? " -fx-text-alignment: center;" : "") + halo);
        Label figure = Kept.label(figure(sankey.value(t.key())));
        figure.setStyle(Palette.figure(Palette.SIZE_CAPTION, n.closing() ? Palette.TEXT_LABEL : colour(n)) + halo);
        VBox box = Kept.column(-2, name, figure);
        box.setFillWidth(false);
        box.setPrefWidth(t.width());
        box.setMinWidth(t.width());
        box.setMaxWidth(t.width());
        box.setPrefHeight(sankey.style().labelTall());
        box.setAlignment(left ? Pos.CENTER_RIGHT : centre ? Pos.CENTER : Pos.CENTER_LEFT);
        box.setLayoutX(left ? t.x() - t.width() : centre ? t.x() - t.width() / 2 : t.x());
        box.setLayoutY(t.y());
        Kept.give(box.mouseTransparentProperty(), true);
        return box;
    }

    /** A column's head, centred over it. */
    private Label head(Sankey.Head h) {
        Label w = Kept.label(h.words());
        w.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_LABEL));
        w.setMinWidth(Label.USE_PREF_SIZE);
        w.setAlignment(Pos.CENTER);
        w.setPrefWidth(160);
        w.setLayoutX(h.x() - 80);
        w.setLayoutY(0);
        return w;
    }

    /** The bands' light: the node under the pointer lifts its own and dims the rest. */
    private void light(String key) {
        lit = key;
        refreshLight();
    }

    private void refreshLight() {
        for (Map.Entry<Sankey.Link, Path> e : ribbonsPainted.entrySet()) e.getValue().setOpacity(light(e.getKey()));
        for (Map.Entry<Sankey.Link, Label> e : linkLabels.entrySet()) e.getValue().setOpacity(light(e.getKey()));
        for (Map.Entry<String, List<Node>> e : nodeMarks.entrySet()) {
            boolean litNode = !lightNodes || (selected != null ? selected.stream().anyMatch(l -> l.from().equals(e.getKey()) || l.to().equals(e.getKey()))
                    : lit == null || sankey.links().stream().anyMatch(l -> (l.from().equals(lit) || l.to().equals(lit)) && (l.from().equals(e.getKey()) || l.to().equals(e.getKey()))));
            for (Node node : e.getValue()) node.setOpacity(litNode ? LIT : DIM);
        }
    }

    private double light(Sankey.Link l) {
        if (selected != null) return selected.contains(l) ? LIT : DIM;
        if (lit == null) return LIT;
        return l.from().equals(lit) || l.to().equals(lit) ? LIT : DIM;
    }

    /** A figure in the Sankey's unit: money as the game writes it, units counted. */
    private String figure(double v) {
        if (showCents && sankey.unit() == Sankey.Unit.MONEY && v > 0 && Money.toDollars(v) < .5) {
            return v < Sankey.Unit.MONEY.tolerance ? "<" + Money.unitPrice(Sankey.Unit.MONEY.tolerance) : Money.unitPrice(v);
        }
        return sankey.unit() == Sankey.Unit.MONEY ? Money.money(v) : Formats.INSTANCE.count(v);
    }

    /* ================================================================
       THE TONES AND THE ONE RIBBON PAINTER
       ================================================================ */

    /** Palette's colours by their fields' names: a Sankey's tones. */
    private static final Map<String, String> TONES;

    static {
        Map<String, String> t = new HashMap<>();
        for (Field f : Palette.class.getFields()) {
            int m = f.getModifiers();
            if (!Modifier.isStatic(m) || !Modifier.isFinal(m) || f.getType() != String.class) continue;
            try {
                Object v = f.get(null);
                if (v instanceof String s && s.matches("#[0-9a-fA-F]{6}")) t.put(f.getName(), s);
            } catch (IllegalAccessException ignored) {
                // a field not ours to read is no tone
            }
        }
        TONES = Collections.unmodifiableMap(t);
    }

    /** Whether a tone names a Palette colour (SankeyCheck: every tone drawn is one). */
    public static boolean isTone(String tone) {
        return tone != null && TONES.containsKey(tone);
    }

    /** A node's colour: its tone's. */
    static String colour(Sankey.Node n) {
        return n == null ? Palette.TEXT_SPENT : TONES.getOrDefault(n.tone(), Palette.TEXT_SPENT);
    }

    /**
     * THE ONE RIBBON PAINTER: a path of two curves with their handles at the middle x, from {@code (x1, a0..a1)} to
     * {@code (x2, b0..b1)}, filled in its colours at this opacity (a gradient where the two differ), hatched where it comes from
     * abroad, and outlined with a dash where it is a difference. The Sankey's bands and the refinery's and the materials' pictures
     * (SectorScreen.ribbon) are all painted here. Made through Kept; every value it sets is set on both sides of its conditions.
     */
    static Path ribbon(double x1, double a0, double a1, double x2, double b0, double b1, String from, String to, double opacity,
                       boolean hatched, boolean outlined) {
        double xm = (x1 + x2) / 2;
        Path path = Kept.of(Path.class, Path::new);
        path.getElements().setAll(
                new MoveTo(x1, a0),
                new CubicCurveTo(xm, a0, xm, b0, x2, b0),
                new LineTo(x2, b1),
                new CubicCurveTo(xm, b1, xm, a1, x1, a1),
                new ClosePath());
        if (outlined) {
            path.setStroke(Color.web(Palette.TEXT_LABEL));
            path.getStrokeDashArray().setAll(3.0, 3.0);
        } else {
            path.setStroke(null);
            path.getStrokeDashArray().setAll();
        }
        path.setFill(hatched ? SectorScreen.hatch(from, opacity)
                : from.equals(to) ? Color.web(from, opacity)
                : new javafx.scene.paint.LinearGradient(x1, 0, x2, 0, false, javafx.scene.paint.CycleMethod.NO_CYCLE,
                        new javafx.scene.paint.Stop(0, Color.web(from, opacity)),
                        new javafx.scene.paint.Stop(1, Color.web(to, opacity))));
        return path;
    }
}
