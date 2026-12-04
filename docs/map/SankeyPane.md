# SankeyPane.java - 604 lines · 35 methods · 13 constants · interface

`ham/citybuildersim/ui/SankeyPane.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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

**Uses:** [Sankey](Sankey.md) (42), [Kept](Kept.md) (28), [Palette](Palette.md) (28), [Formats](Formats.md) (2), [SectorScreen](SectorScreen.md) (2), [PanelPieces](PanelPieces.md) (1), [Money](Money.md) (1)

**Used by (7):** [BankScreen](BankScreen.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorScreen](SectorScreen.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 56 | THE SIZES |
| 96 | THE CAMERA |
| 146 | THE PANE |
| 329 | THE CAMERA'S MOVES |
| 381 | THE PAINT |
| 542 | THE TONES AND THE ONE RIBBON PAINTER |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 61 | `SankeyPane.PANEL` | `PanelPieces.CARD_WIDE` | The panel's width (PanelPieces.CARD_WIDE). |
| 64 | `SankeyPane.WIDE` | `1180` | Wide's width. |
| 67 | `SankeyPane.TALL` | `260` | The least a drawing stands, px: the river's height since 0.7.35. |
| 70 | `SankeyPane.HEAD_TALL` | `16` | The strip of column heads over the drawing. |
| 73 | `SankeyPane.FOOT_TALL` | `24` | The camera's row under the drawing. |
| 76 | `SankeyPane.MOST_ZOOM` | `8` | The most the camera zooms: 800%. |
| 79 | `SankeyPane.ZOOM_STEP` | `1.25` | One press of + or −, or one notch of the wheel. |
| 82 | `SankeyPane.FOCUS_SHARE` | `.5` | A double-click on a node zooms until the node stands this share of the view's height (MOST_ZOOM at the most). |
| 85 | `SankeyPane.OVERVIEW_WIDE` | `120` | The overview's width, in the view's corner while zoomed in. |
| 88 | `SankeyPane.RIBBON_ALPHA` | `.55` | A ribbon's colour, see-through so a ribbon crossing another still reads as two (the river's .55). |
| 91 | `SankeyPane.LIT` | `1, DIM =.15` | ...lit: the bands of the node under the pointer, and the rest dimmed. |
| 94 | `SankeyPane.TIP_MILLIS` | `1000` | A tooltip's wait, JavaFX's own default (what Tooltip.install gave the river's bars). |
| 547 | `SankeyPane.TONES` |  | Palette's colours by their fields' names: a Sankey's tones. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 105 | `double zoom` |  |
| 106 | `private Object subject` |  |
| 150 | `private Sankey sankey` |  |
| 151 | `private double width` |  |
| 152 | `private Consumer<String> open` |  |
| 153 | `private Camera camera` |  |
| 156 | `Sankey paintedSankey` | What was painted last: the Sankey and its layout at the camera's zoom (a bench reads them: no repaint is the same record). |
| 157 | `Sankey.Layout painted` |  |
| 159 | `private Sankey.Layout fitted` | The layout at fit, for the overview. |
| 161 | `private final Kept.Pool shapes` |  |
| 162 | `private final Pane heads` |  |
| 163 | `private final Pane canvas` |  |
| 164 | `private final Pane overview` |  |
| 165 | `private final Rectangle overviewFrame` |  |
| 166 | `private final Rectangle viewClip` |  |
| 167 | `private final Label zoomOut` |  |
| 168 | `private final HBox foot` |  |
| 171 | `private final Map<Sankey.Link, Path> ribbonsPainted` | The ribbons painted last, by the link they draw, for the pointer's light. |
| 173 | `private String lit` | The node the pointer is over, or null. |
| 174 | `private double pressX, pressY, pressCameraX, pressCameraY` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 551 | **type** `public final class SankeyPane extends Pane` | The one Sankey drawer (UX24, docs/queue/UX24.md 2): a laid-out {@link Sankey} drawn through Kept, with a camera that zooms and pans. |

### THE SIZES (lines 56-95)

### THE CAMERA (lines 96-145)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 41 | **type** `public static final class Camera` | Where a Sankey is looked at from: its zoom (1 is fit, MOST_ZOOM the most) and the view's top-left in the zoomed layout's px. |
| 109 | 1 | `public double zoom()` _(in SankeyPane.Camera)_ | The zoom, 1 at fit. |
| 112 | 1 | `public double x()` _(in SankeyPane.Camera)_ | The view's left in the zoomed layout, px. |
| 115 | 1 | `public double y()` _(in SankeyPane.Camera)_ | The view's top in the zoomed layout, px. |
| 118 | 5 | `public void fit()` _(in SankeyPane.Camera)_ | Back to the start: the whole Sankey in view. |
| 125 | 5 | `public void set(double zoom, double x, double y)` _(in SankeyPane.Camera)_ | Set whole (a bench's, to put a page built new at the same camera): clamped when it is drawn. |
| 132 | 7 | `public Camera on(Object subject)` _(in SankeyPane.Camera)_ | The camera on this subject (a sector, the river): one it was not on goes back to fit. |
| 141 | 3 | `public String toString()` _(in SankeyPane.Camera)_ |  |

### THE PANE (lines 146-328)

| line | len | member | says |
|---:|---:|---|---|
| 176 | 67 | `SankeyPane()` |  |
| 245 | 7 | `private static Label control(String words)` | A camera control: a word in a chip. |
| 258 | 3 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open)` | The pane for this Sankey in a page's draw: the one the page made last time, told its Sankey, or a new one. |
| 263 | 7 | `public static SankeyPane of(Sankey s, double width, double height, Consumer<String> open, Camera camera)` | ...at the screen's camera, which a page built new shares, and the clock's redraw never moves. |
| 272 | 3 | `public void set(Sankey s, double width)` | The month's Sankey: painted again only where it, the size or the camera's zoom moved. |
| 276 | 20 | `void set(Sankey s, double width, double least)` |  |
| 298 | 3 | `public Camera camera()` | The camera the pane draws at. |
| 303 | 3 | `public Sankey sankey()` | The Sankey on show. |
| 308 | 3 | `public Sankey.Layout laidOut()` | The layout on show, at the camera's zoom. |
| 313 | 1 | `public double viewWidth()` | The drawing's size, px: the viewport the camera looks through. |
| 314 | 1 | `public double viewHeight()` |  |
| 317 | 5 | `List<Node> parts()` | What the pane holds now, for the bench (KeptBench.partsOf): the bands, the boxes and the labels, then the heads. |
| 324 | 4 | `Rectangle boxNode(String key)` | A node's box as painted, for the bench's double-click (KeptBench.sankeyClick), or null. |

### THE CAMERA'S MOVES (lines 329-380)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 9 | `public void zoomAt(double px, double py, double factor)` | Zooms by a factor, the point under (px, py) of the view held where it is. |
| 345 | 11 | `public void focus(String key)` | A double-click on a node: zoomed until it stands FOCUS_SHARE of the view's height, MOST_ZOOM at the most, and centred. |
| 358 | 5 | `private void clamp()` | The camera held inside the zoomed picture. |
| 365 | 15 | `private void place()` | The picture moved under the view, and the overview's frame with it: no shape painted again. |

### THE PAINT (lines 381-541)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 53 | `private void paint()` | The Sankey laid out at the camera's zoom, painted where it moved, then placed under the view. |
| 441 | 14 | `private Path band(Sankey.Ribbon r)` | A band: the one painter, in its outer node's colour (a source's on the left, a use's on the right), hatched abroad, outlined when it closes. |
| 457 | 31 | `private Rectangle box(Sankey.Box b)` | A node's box: filled in its tone, or outlined and hatched where it is a difference; under the pointer it lifts its own bands. |
| 490 | 23 | `private VBox tag(Sankey.Tag t)` | A node's words: its name over its figure, beside the first and last columns and over the middle ones on a halo. |
| 515 | 10 | `private Label head(Sankey.Head h)` | A column's head, centred over it. |
| 527 | 4 | `private void light(String key)` | The bands' light: the node under the pointer lifts its own and dims the rest. |
| 532 | 4 | `private double light(Sankey.Link l)` |  |
| 538 | 3 | `private String figure(double v)` | A figure in the Sankey's unit: money as the game writes it, units counted. |

### THE TONES AND THE ONE RIBBON PAINTER (lines 542-604)

| line | len | member | says |
|---:|---:|---|---|
| 549 | 14 | `static { ... }` |  |
| 565 | 3 | `public static boolean isTone(String tone)` | Whether a tone names a Palette colour (SankeyCheck: every tone drawn is one). |
| 570 | 3 | `static String colour(Sankey.Node n)` | A node's colour: its tone's. |
| 580 | 24 | `static Path ribbon(double x1, double a0, double a1, double x2, double b0, double b1, String from, String to, double opacity, bo...` | THE ONE RIBBON PAINTER: a path of two curves with their handles at the middle x, from {@code (x1, a0..a1)} to {@code (x2, b0..b1)}, filled in its colours at this opacity (a gradient where the two differ), hatched wher... |

