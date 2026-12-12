# KeptTextBench.java - 362 lines · 27 methods · 14 constants · interface

`ham/citybuildersim/ui/KeptTextBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> KLB1's pages: a kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new
> is (KeptTextCheck). Each page is drawn kept over its last draw's nodes and beside the same page built new, laid out alike on a scene of
> its own, and the two are compared by KeptBench's signature. The pages go through the game's own code, Pieces.segmentBar() and
> SectorScreen.text(), never through Kept.newLabel() or Kept.text(), so that a build without them shows the fault.
> 
> <p>WHY. (A) JavaFX 21's label skin keeps the wrap size of its last words (LabeledSkinBase's wrapWidth and wrapHeight), set only while
> there are words, and clips its text to that size only where the line is taller: a Label emptied after it had words keeps its empty text
> line unclipped, 15 px high at 10 px under modena's centred bounds, so a hidden segment label of a SegmentBar was 0 x 15 kept against
> 0 x 0 built new (KeptCheck 31 on RES5's path). (B) JavaFX 21's PrismTextLayout keeps one JVM-wide cache of laid-out strings, keyed by the
> words and the font; only layouts in centred bounds write it (a label's), and a plain Text in the default LOGICAL bounds that finds an
> entry takes the centred line's metrics: "132k t" in Plex Mono 10 is 15 px high where one that finds none is 13 (SectorPictureCheck 8 on
> RES5's path: Manufacturing's "132k t" 36 x 15 kept against 36 x 13 built new). The cache empties when the strings laid out since pass
> PrismFontFactory.cacheLayoutSize characters, which these pages do by laying out strings of their own.

**Uses:** [Kept](Kept.md) (16), [RefineryView](RefineryView.md) (11), [Palette](Palette.md) (10), [Pieces](Pieces.md) (9), [FollowBench](FollowBench.md) (5), [SectorScreen](SectorScreen.md) (3), [KeptBench](KeptBench.md) (1), [KeptSizesBench](KeptSizesBench.md) (1)

**Used by (1):** [KeptTextCheck](KeptTextCheck.md)

## Sections

| line | section |
|---:|---|
| 118 | · A: a segment label emptied after it had words |
| 217 | · B: a Text laid out after a label of its words |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `KeptTextBench.SAID` | `"12 ha"` | The words a segment label says before it is emptied. |
| 42 | `KeptTextBench.CAPTION` | `10` | The size of the numbers on the bar's segments, as the land office's bar sets them (UX9: no type under 10 px). |
| 44 | `KeptTextBench.BAR_SCALE` | `100` | The bar's units: its segments' amounts add up to this. |
| 46 | `KeptTextBench.BAR_WIDTH` | `300, BAR_BAND = 18` | The bar's width and its band, px. |
| 48 | `KeptTextBench.WIDE` | `60, NARROW = 3` | A segment's amount wide enough to show its words, and one too narrow to (9 px of the bar, under the 4 px and the words' width the label needs). |
| 51 | `KeptTextBench.STOCK` | `"132k t"` | The run a picture's cell says in Plex Mono 10, as Manufacturing's "132k t" is. |
| 53 | `KeptTextBench.STOCK_SIZE` | `10` | The size of that run's font, px. |
| 55 | `KeptTextBench.BEFORE` | `"Iron ore"` | The words a picture says before it says the stock, and their face and size. |
| 56 | `KeptTextBench.BEFORE_SIZE` | `12` |  |
| 58 | `KeptTextBench.X` | `20, Y = 40` | Where a run's baseline starts, and its colour, a dark one on the white of the plate. |
| 59 | `KeptTextBench.INK` | `"#1c2430"` |  |
| 61 | `KeptTextBench.PLATE_WIDTH` | `140, PLATE_HEIGHT = 60` | The plate a run is drawn alone on for the pixels: fixed in size and opaque. |
| 63 | `KeptTextBench.PLATE_ARGB` | `0xFFFFFFFF` | The white of the plate: a pixel of another colour is ink. |
| 65 | `KeptTextBench.FILLER` | `256` | The longest string the layout cache takes (PrismTextLayout.MAX_STRING_SIZE), so the longest a filler is. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `final StackPane root` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 327 | **type** `public final class KeptTextBench` | KLB1's pages: a kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KeptTextCheck). |
| 37 | 1 | `private KeptTextBench()` |  |
| 68 | 18 | **type** `private static final class Shelf` | A scene of its own a page is shown, styled and laid out on, then signed. |
| 71 | 3 | `Shelf()` _(in KeptTextBench.Shelf)_ |  |
| 75 | 4 | `List<String> show(Node page)` _(in KeptTextBench.Shelf)_ |  |
| 80 | 5 | `void lay(Node page)` _(in KeptTextBench.Shelf)_ |  |
| 88 | 3 | `public static int cacheLimit()` | The characters the cache holds before it empties itself: Prism's own dial, read where JavaFX keeps it. |
| 97 | 15 | `static int emptyCache()` | Empties JavaFX's cache of laid-out strings: lays out, in centred bounds (the only layouts that write it), strings of FILLER characters none of which another has, until they come to more than the cache holds, whatever ... |
| 114 | 3 | `static String difference(List<String> kept, List<String> fresh)` | The first difference between two signatures, or null: as KeptSizesBench writes it. |

### A: a segment label emptied after it had words (lines 118-216)

| line | len | member | says |
|---:|---:|---|---|
| 121 | 9 | `private static Pane barPage(String label, double amount)` | The page a land office's bar sits on: a bar of two segments, the first saying `label` (null: nothing) at `amount` of the bar's units. |
| 131 | 3 | `private static Pieces.SegmentBar barOf(Pane page)` |  |
| 136 | 4 | `private static Label labelOf(Pieces.SegmentBar bar)` | The first segment's label: the first Label on a bar that has no ticks. |
| 147 | 6 | **type** `public record Emptied(boolean sameBar, boolean sameLabel, String first, boolean shownFirst, String now, boo...` | A bar drawn kept with its first segment saying `saidFirst` at `firstAmount`, shown, then with `saidNow` at `nowAmount`, beside the second built new. |
| 149 | 3 | `public boolean emptiedAndHidden()` _(in KeptTextBench.Emptied)_ | The first draw told the label words and the second left it empty and hidden: what the fixture is for. |
| 154 | 22 | `public static Emptied emptied(String saidFirst, double firstAmount, String saidNow, double nowAmount) throws Exception` |  |
| 178 | 1 | **type** `public record Boxes(double emptied, double never)` | What a plain Label's box is, in a parent that sizes it as a bar sizes its labels: after words, emptied, and never told any. |
| 181 | 14 | **type** `private static final class Sizer extends Pane` | A pane that sizes a label to its words, and to nothing and hidden when it has none, as SegmentBar does its segment labels. |
| 182 | 3 | `Sizer(Node...kids)` _(in KeptTextBench.Sizer)_ |  |
| 186 | 8 | `protected void layoutChildren()` _(in KeptTextBench.Sizer)_ |  |
| 200 | 16 | `public static Boxes boxes() throws Exception` | The state of JavaFX's own the fixtures rest on, with no code of the game's: a Label told words, laid out, then emptied, against one that was never told any, on one shelf, styled alike and sized as a bar sizes its labe... |

### B: a Text laid out after a label of its words (lines 217-362)

| line | len | member | says |
|---:|---:|---|---|
| 220 | 5 | `private static void layOutLabel()` | A label of the stock words in the stock font, shown and laid out on a shelf of its own: the layout that writes the cache. |
| 227 | 5 | `private static double plainHeight()` | A Text of the stock words in the stock font, in the default LOGICAL bounds, laid out: its height. |
| 237 | 1 | **type** `public record Cache(double afterLabel, double afterEmptied, int laid, int limit)` | What puts a Text on its own at a height: afterLabel, a plain Text of the stock words laid out right after a Label of them; afterEmptied, one laid out after the cache was emptied; laid, the characters of fillers laid o... |
| 239 | 10 | `public static Cache cache() throws Exception` |  |
| 251 | 3 | `private static RefineryView.Words words(String text, RefineryView.Face face, double size, boolean halo)` | The picture's run of words at the stock place, as the model hands one to SectorScreen. |
| 255 | 3 | `private static RefineryView.Words before(boolean halo)` |  |
| 259 | 3 | `private static RefineryView.Words stock(boolean halo)` |  |
| 264 | 5 | `private static Pane wordsPage(RefineryView.Words w)` | The page a picture's words sit on: what SectorScreen.text() draws for them. |
| 271 | 5 | `private static Text runOf(Pane page)` | The run itself: the last Text on the page (a halo is drawn under it). |
| 282 | 1 | **type** `public record Redrawn(boolean sameText, double keptHeight, double freshHeight, String difference)` | A picture's words drawn kept as BEFORE, then redrawn as the stock words, beside the stock words built new. |
| 288 | 23 | `public static Redrawn redrawn(boolean emptiedFirst, boolean halo) throws Exception` | emptiedFirst false: a Label of the stock words is laid out before the kept redraw, and the cache emptied before the page is built new; true: the cache is emptied before the kept redraw, and the Label laid out after it... |
| 317 | 1 | **type** `public record Pixels(int width, int height, int inked, int differing)` | A run of words alone on a plate, drawn as SectorScreen.text() draws it and as a plain Text of the same words, font, fill, x and y does, each on a plate of PLATE_WIDTH x PLATE_HEIGHT: width, height, the pixels of the f... |
| 319 | 28 | `public static Pixels pixels(String text, RefineryView.Face face, double size) throws Exception` |  |
| 349 | 8 | `private static Pane plate()` | A pane of one size, whatever holds it, and opaque. |
| 358 | 4 | `private static WritableImage snapshotOf(Pane plate)` |  |

