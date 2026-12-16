# SankeyPane.java - 878 lines · 56 methods · 14 constants · interface

`ham/citybuildersim/ui/SankeyPane.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The one Sankey drawer (UX24, docs/queue/UX24.md 2): a laid-out {@link Sankey} drawn through Kept, with a camera that zooms
> and pans. Trade's river and a sector's Operations are drawn on it, and every flow a later screen adds (the Bank's sheet,
> Trade's goods by partner, a plant's month, the chain's picture) is drawn on it and writes no drawer of its own.
> 
> <p>WHY. Until UX24 each flow had its own painter: the river's (TradeScreen.bopRiver, with its own ribbon, bar and label
> code), the refinery's and the materials industries' (SectorScreen.ribbon), and the Operations card none at all (columns
> and chevrons). Three painters drew the same ribbon three ways, and none could zoom: a band worth $347k beside one worth
> $46M is a hair two px tall whatever the screen does. Here {@link #ribbon} is the one ribbon painter (the refinery's and the
> materials' pictures call it too), and the camera opens the hairlines: the picture is laid out again at the zoom
> ({@code layout(width x zoom, height x zoom)}), never magnified, so the text stays its size and a hair opens into a ribbon
> with its label as the zoom rises (set B's mockup 20, "Zoom in and they open").
> 
> <p>KEPT (ui/Kept.java's rules). The pane is made once through Kept.of and told its Sankey by {@link #set}, as
> SectorScreen.RefineryPicture is; it paints again only where the Sankey, its size or the camera's zoom moved (records compare
> by value), its shapes handed back by a pool of its own. Its controls, its viewport and its overview's frame are its own,
> made new once in its life. THE CAMERA IS THE VIEW'S, never the model's: a {@link Camera} the screen keeps while the game
> runs (never saved), so the clock's redraw sets the figures and never the zoom or the place, and a page built new draws at
> the same camera. It fits on open: a camera told another subject ({@link Camera#on}) goes back to fit.
> 
> <p>Every figure is the Sankey's (a public getter's, put there by the model's builder); the pane formats and places, and
> works out nothing.

**Uses:** [Sankey](Sankey.md) (81), [Kept](Kept.md) (41), [Palette](Palette.md) (34), [Money](Money.md) (4), [SectorScreen](SectorScreen.md) (3), [Formats](Formats.md) (2), [PanelPieces](PanelPieces.md) (1), [Pieces](Pieces.md) (1)

**Used by (18):** [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [MapBench](MapBench.md), [MoneyBench](MoneyBench.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 117 | THE SIZES |
| 160 | THE CAMERA |
| 210 | THE PANE |
| 421 | THE CAMERA'S MOVES |
| 473 | THE PAINT |
| 816 | THE TONES AND THE ONE RIBBON PAINTER |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 122 | `SankeyPane.PANEL` | `PanelPieces.CARD_WIDE` | The panel's width (PanelPieces.CARD_WIDE). |
| 125 | `SankeyPane.WIDE` | `1180` | Wide's width. |
| 128 | `SankeyPane.TALL` | `260` | The least a drawing stands, px: the river's height since 0.7.35. |
| 131 | `SankeyPane.HEAD_TALL` | `16` | The strip of column heads over the drawing. |
| 134 | `SankeyPane.FOOT_TALL` | `24` | The camera's row under the drawing. |
| 137 | `SankeyPane.MOST_ZOOM` | `8` | The most the camera zooms: 800%. |
| 140 | `SankeyPane.ZOOM_STEP` | `1.25` | One press of + or −, or one notch of the wheel. |
| 143 | `SankeyPane.FOCUS_SHARE` | `.5` | A double-click on a node zooms until the node stands this share of the view's height (MOST_ZOOM at the most). |
| 146 | `SankeyPane.OVERVIEW_WIDE` | `120` | The overview's width, in the view's corner while zoomed in. |
| 149 | `SankeyPane.RIBBON_ALPHA` | `.55` | A ribbon's colour, see-through so a ribbon crossing another still reads as two (the river's .55). |
| 152 | `SankeyPane.LIT` | `1, DIM =.15` | ...lit: the bands of the node under the pointer, and the rest dimmed. |
| 155 | `SankeyPane.TIP_MILLIS` | `1000` | A tooltip's wait, JavaFX's own default (what Tooltip.install gave the river's bars). |
| 158 | `SankeyPane.TAG_ICON` | `Palette.SIZE_CAPTION + 3` | A node's picture beside its name, px: the label's own size (Palette.SIZE_CAPTION) and the stroke's room round it. |
| 821 | `SankeyPane.TONES` |  | Palette's colours by their fields' names: a Sankey's tones. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `private NodePainter nodePainter, paintedNodePainter` |  |
| 63 | `private boolean showCents, paintedCents` |  |
| 64 | `private boolean hatchGlobeNodes, lightNodes, paintedHatchGlobeNodes, paintedLightNodes` |  |
| 65 | `private Set<Sankey.Link> selected` |  |
| 66 | `private Consumer<Sankey.Link> linkHover` |  |
| 67 | `private java.util.function.Function<Sankey.Link, String> linkTip` |  |
| 68 | `private Consumer<Sankey.Layout> layoutChanged` |  |
| 69 | `private final Map<String, List<Node>> nodeMarks` |  |
| 70 | `private final Map<Sankey.Link, Label> linkLabels` |  |
| 169 | `double zoom` |  |
| 170 | `private Object subject` |  |
| 214 | `private Sankey sankey` |  |
| 215 | `private double width` |  |
| 216 | `private Consumer<String> open` |  |
| 218 | `private Object nodeOpenContext` | Only the combined chain opts in; other callers retain immediate navigation. |
| 219 | `private java.util.function.BooleanSupplier nodeOpenActive` |  |
| 220 | `private javafx.animation.PauseTransition pendingNodeOpen` |  |
| 221 | `private long nodeOpenTicket` |  |
| 222 | `private boolean watchesNodeOpen` |  |
| 223 | `private final javafx.event.EventHandler<MouseEvent> cancelNodePress` |  |
| 224 | `private final javafx.event.EventHandler<javafx.scene.input.ScrollEvent> cancelNodeScroll` |  |
| 226 | `private Camera camera` |  |
| 228 | `private java.util.function.Function<Sankey.Node, String> icon` | What picture each node wears beside its name (a Pieces.icon path), or null for none: set by of(), never compared as a function (see paintedIcons). |
| 230 | `private Map<String, String> paintedIcons` | The pictures painted last, by node key: a repaint is due where they differ, so a new function that answers the same is no repaint. |
| 233 | `Sankey paintedSankey` | What was painted last: the Sankey and its layout at the camera's zoom (a bench reads them: no repaint is the same record). |
| 234 | `Sankey.Layout painted` |  |
| 236 | `private double paintedW` | ...and the size it was laid out at, camera's zoom included. |
| 238 | `private Sankey.Layout fitted` | The layout at fit, for the overview. |
| 240 | `private final Kept.Pool shapes` |  |
| 241 | `private final Pane heads` |  |
| 242 | `private final Pane canvas` |  |
| 243 | `private final Pane overview` |  |
| 244 | `private final Rectangle overviewFrame` |  |
| 245 | `private final Rectangle viewClip` |  |
| 246 | `private final Label zoomOut` |  |
| 247 | `private final HBox foot` |  |
| 250 | `private final Map<Sankey.Link, Path> ribbonsPainted` | The ribbons painted last, by the link they draw, for the pointer's light. |
| 252 | `private String lit` | The node the pointer is over, or null. |
| 253 | `private double pressX, pressY, pressCameraX, pressCameraY` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 822 | **type** `public final class SankeyPane extends Pane` | The one Sankey drawer (UX24, docs/queue/UX24.md 2): a laid-out {@link Sankey} drawn through Kept, with a camera that zooms and pans. |
| 60 | 1 | **type** `public interface NodePainter` | Extra marks beside a node, drawn in the drawer's kept paint scope. |
| 60 | 1 | `List<Node> paint(Sankey.Node node, Sankey.Box box)` _(in SankeyPane.NodePainter)_ |  |
| 73 | 1 | `public void lit(Collection<Sankey.Link> links)` | Lights these exact links and their ends; null restores the ordinary pointer light. |
| 74 | 1 | `public void onLink(Consumer<Sankey.Link> hover)` |  |
| 75 | 1 | `public void linkTip(java.util.function.Function<Sankey.Link, String> tip)` |  |
| 76 | 1 | `public void onLayout(Consumer<Sankey.Layout> changed)` |  |
| 79 | 3 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, NodePainter paint)` | The normal camera and drawer, with a sector's works and tank painted by its caller (UX26). |
| 83 | 4 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera, java.util.function.Fun...` |  |
| 89 | 5 | `static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera, java.util.function.Function<S...` | ChainPane alone opts in to globe hatching and lighting the nodes as well as the ribbons. |
| 96 | 4 | `static SankeyPane withCents(Sankey s, double width, double height, Consumer<String> open, Camera camera, java.util.function.Fun...` | Household-sized sums (HHS2). |
| 101 | 15 | `private static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera, java.util.function.Fu...` |  |

### THE SIZES (lines 117-159)

### THE CAMERA (lines 160-209)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 41 | **type** `public static final class Camera` | Where a Sankey is looked at from: its zoom (1 is fit, MOST_ZOOM the most) and the view's top-left in the zoomed layout's px. |
| 173 | 1 | `public double zoom()` _(in SankeyPane.Camera)_ | The zoom, 1 at fit. |
| 176 | 1 | `public double x()` _(in SankeyPane.Camera)_ | The view's left in the zoomed layout, px. |
| 179 | 1 | `public double y()` _(in SankeyPane.Camera)_ | The view's top in the zoomed layout, px. |
| 182 | 5 | `public void fit()` _(in SankeyPane.Camera)_ | Back to the start: the whole Sankey in view. |
| 189 | 5 | `public void set(double zoom, double x, double y)` _(in SankeyPane.Camera)_ | Set whole (a bench's, to put a page built new at the same camera): clamped when it is drawn. |
| 196 | 7 | `public Camera on(Object subject)` _(in SankeyPane.Camera)_ | The camera on this subject (a sector, the river): one it was not on goes back to fit. |
| 205 | 3 | `public String toString()` _(in SankeyPane.Camera)_ |  |

### THE PANE (lines 210-420)

| line | len | member | says |
|---:|---:|---|---|
| 255 | 67 | `SankeyPane()` |  |
| 324 | 7 | `static Label control(String words)` | A camera control: a word in a chip. |
| 337 | 3 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open)` | The pane for this Sankey in a page's draw: the one the page made last time, told its Sankey, or a new one. |
| 342 | 3 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera)` | ...at the screen's camera, which a page built new shares, and the clock's redraw never moves. |
| 352 | 4 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, java.util.function.Function<Sankey.No...` | ...and with a picture beside each node's name (UX20, Jerus 12-02: a flow's labels carry their pictograms): {@code icon} gives the Icons path a node wears, or null for none, drawn at the label's size in the label's col... |
| 358 | 4 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera, java.util.function.Fun...` | ...at the screen's camera, with the pictures. |
| 364 | 3 | `public void set(Sankey s, double width)` | The month's Sankey: painted again only where it, the size or the camera's zoom moved. |
| 368 | 20 | `void set(Sankey s, double width, double least)` |  |
| 390 | 3 | `public Camera camera()` | The camera the pane draws at. |
| 395 | 3 | `public Sankey sankey()` | The Sankey on show. |
| 400 | 3 | `public Sankey.Layout laidOut()` | The layout on show, at the camera's zoom. |
| 405 | 1 | `public double viewWidth()` | The drawing's size, px: the viewport the camera looks through. |
| 406 | 1 | `public double viewHeight()` |  |
| 409 | 5 | `List<Node> parts()` | What the pane holds now, for the bench (KeptBench.partsOf): the bands, the boxes and the labels, then the heads. |
| 416 | 4 | `Rectangle boxNode(String key)` | A node's box as painted, for the bench's double-click (KeptBench.sankeyClick), or null. |

### THE CAMERA'S MOVES (lines 421-472)

| line | len | member | says |
|---:|---:|---|---|
| 426 | 9 | `public void zoomAt(double px, double py, double factor)` | Zooms by a factor, the point under (px, py) of the view held where it is. |
| 437 | 11 | `public void focus(String key)` | A double-click on a node: zoomed until it stands FOCUS_SHARE of the view's height, MOST_ZOOM at the most, and centred. |
| 450 | 5 | `private void clamp()` | The camera held inside the zoomed picture. |
| 457 | 15 | `private void place()` | The picture moved under the view, and the overview's frame with it: no shape painted again. |

### THE PAINT (lines 473-815)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 109 | `private void paint()` | The Sankey laid out at the camera's zoom, painted where it moved, then placed under the view. |
| 589 | 33 | `private Path band(Sankey.Ribbon r)` | A band: the one painter, in its outer node's colour (a source's on the left, a use's on the right), hatched abroad, outlined when it closes. |
| 624 | 27 | `private Rectangle box(Sankey.Box b)` | A node's box: filled in its tone, or outlined and hatched where it is a difference; under the pointer it lifts its own bands. |
| 653 | 1 | `static long multiClickMillis()` | Platform multi-click time, milliseconds; Glass requires its event thread (the FX thread here). |
| 656 | 14 | `public void deferNodeOpen(Object context, java.util.function.BooleanSupplier active)` | Opt in to single-open / double-focus only while this exact caller context is still current. |
| 671 | 13 | `private void nodeOpenScene(javafx.scene.Scene before, javafx.scene.Scene after)` |  |
| 686 | 8 | `public void cancelNodeOpen()` | Invalidate both the timer and a finished event that might already be queued. |
| 695 | 6 | `private boolean nodeOpenShown()` |  |
| 702 | 28 | `private void nodeClick(String key, MouseEvent e, boolean painterMark)` |  |
| 732 | 1 | `List<Node> nodeParts(String key)` | Actual painted hit targets for the real-window guard. |
| 735 | 9 | `private Map<String, String> iconsOf()` | The picture each node wears now, by key: none where there is no function, or where it answers null. |
| 746 | 27 | `private VBox tag(Sankey.Tag t)` | A node's words: its name over its figure, beside the first and last columns and over the middle ones on a halo. |
| 775 | 10 | `private Label head(Sankey.Head h)` | A column's head, centred over it. |
| 787 | 4 | `private void light(String key)` | The bands' light: the node under the pointer lifts its own and dims the rest. |
| 792 | 9 | `private void refreshLight()` |  |
| 802 | 5 | `private double light(Sankey.Link l)` |  |
| 809 | 6 | `private String figure(double v)` | A figure in the Sankey's unit: money as the game writes it, units counted. |

### THE TONES AND THE ONE RIBBON PAINTER (lines 816-878)

| line | len | member | says |
|---:|---:|---|---|
| 823 | 14 | `static { ... }` |  |
| 839 | 3 | `public static boolean isTone(String tone)` | Whether a tone names a Palette colour (SankeyCheck: every tone drawn is one). |
| 844 | 3 | `static String colour(Sankey.Node n)` | A node's colour: its tone's. |
| 854 | 24 | `static Path ribbon(double x1, double a0, double a1, double x2, double b0, double b1, String from, String to, double opacity, bo...` | THE ONE RIBBON PAINTER: a path of two curves with their handles at the middle x, from {@code (x1, a0..a1)} to {@code (x2, b0..b1)}, filled in its colours at this opacity (a gradient where the two differ), hatched wher... |

