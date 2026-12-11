# KeptSizesBench.java - 309 lines · 18 methods · 5 constants · interface

`ham/citybuildersim/ui/KeptSizesBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> KMW1's pages: a node's sizes are its draw's, kept or not (KeptSizesCheck). Each page is drawn kept over its last draw's nodes and beside
> the same page built new, laid out alike on a scene of its own, and the two are compared by KeptBench's signature.
> 
> <p>WHY. A kept scope hands its nodes back by class and by order (Kept.of()), so a page whose rows before a node come or go hands the
> node to another call: KeptCheck 33's land office on MED3's path drew 316 nodes against main's 300, and its "THE LAND IS NOT BOUGHT"
> heading came back with the -fx-min-width USE_PREF_SIZE of the label that had stood there, which a page built new lacks (MED3-notes
> 5a). That city's path has moved on, and main's land office no longer shows it, so this page causes it: the land office's shape, a
> short buy's line with a size set on it said one month and not the next.

**Uses:** [Kept](Kept.md) (41), [FollowBench](FollowBench.md) (6), [Pieces](Pieces.md) (3), [KeptBench](KeptBench.md) (1)

**Used by (2):** [KeptSizesCheck](KeptSizesCheck.md), [KeptTextBench](KeptTextBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `KeptSizesBench.SIZE_NAMES` | `{ "min width", "preferred width", "max width", "min height", "preferred heigh...` | The six sizes, in Kept's order (Kept.SIZES): min, preferred and max, wide then high. |
| 31 | `KeptSizesBench.SET` | `{ Region.USE_PREF_SIZE, 180, 120, 30, 24, 18 }` | What the short buy's line sets each size to: USE_PREF_SIZE for the min width, as the land office's lines are, a figure for the others. |
| 33 | `KeptSizesBench.BORN_WIDTH` | `64` | The preferred width a node of the game's own is born with (Born). |
| 35 | `KeptSizesBench.LISTENED_HEIGHT` | `77` | The preferred height a listener gives a node after its draw, as a scroller fitted to its table is (FinancesScreen.acrossWhenNarrow()). |
| 37 | `KeptSizesBench.PICTURE_HEIGHT` | `40` | The max height a node of the game's own sets itself when its picture changes, and only then (SectorScreen.HousingPane's rule). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private static Label said, head` | What a draw of the land office made: the short buy's line (null when not said) and the heading. |
| 83 | `final StackPane root` |  |
| 207 | `final Region over` |  |
| 258 | `private double shown` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 285 | **type** `public final class KeptSizesBench` | KMW1's pages: a node's sizes are its draw's, kept or not (KeptSizesCheck). |
| 26 | 1 | `private KeptSizesBench()` |  |
| 43 | 15 | `static VBox landOffice(boolean shortSaid, int size)` | The land office's shape: the short buy's line when it is said, with a size set on it, then the heading and the offer's line, in one scope. |
| 59 | 10 | `static void set(Region r, int size, double v)` |  |
| 70 | 10 | `static double get(Region r, int size)` |  |
| 82 | 14 | **type** `private static final class Shelf` | A scene of its own a page is shown, styled and laid out on, then signed. |
| 85 | 3 | `Shelf()` _(in KeptSizesBench.Shelf)_ |  |
| 89 | 6 | `List<String> show(Node page)` _(in KeptSizesBench.Shelf)_ |  |
| 98 | 6 | `static String difference(List<String> kept, List<String> fresh)` | The first line where the kept page's signature parts from the new one's, both told; null where they are one. |
| 110 | 1 | **type** `public record Moved(boolean handedOn, boolean carried, String difference)` | The land office drawn kept with the short buy said, then without it, beside the second built new. |
| 112 | 16 | `public static Moved moved(int size) throws Exception` |  |
| 130 | 15 | `public static String months(int size, boolean...shortSaid) throws Exception` | The land office drawn kept through these months (the short buy said or not in each), against its last month built new: where they part, or null. |
| 150 | 1 | **type** `public record Unchanged(boolean same, double value, int changes, String difference)` | The land office redrawn with nothing changed, the short buy said both times. |
| 152 | 18 | `public static Unchanged unchanged(int size) throws Exception` |  |
| 171 | 8 | `private static void watch(Region r, InvalidationListener l)` |  |
| 181 | 1 | **type** `public record PrefSize(double width, double height, int changes)` | A region sized through Pieces.prefSize() at every draw, the size unchanged, redrawn: its size after, and how many of its sizes changed. |
| 183 | 15 | `public static PrefSize prefSizeUnchanged() throws Exception` |  |
| 200 | 1 | **type** `static final class Holder extends Pane` | A pane of the game's own that holds a Gauge. |
| 206 | 11 | **type** `static final class Gauge extends Region` | A region of the game's own, sized through Pieces.prefSize() at each draw, that holds a child of its own Kept never hands out and sizes it at its set() through Pieces.prefSize() too, as TimeChart sizes its `over` (Time... |
| 209 | 3 | `Gauge()` _(in KeptSizesBench.Gauge)_ |  |
| 213 | 3 | `void set(double width, double height)` _(in KeptSizesBench.Gauge)_ |  |
| 226 | 1 | **type** `public record Unasked(int holder, int gauge)` | The layouts an unchanged redraw asks (REV-KMW1's P1), counted as the times a parent comes to need one (Parent.needsLayoutProperty(): a child's requestParentLayout() marks it so, through a package-private requestLayout... |
| 228 | 24 | `public static Unasked unaskedLayouts() throws Exception` |  |
| 257 | 13 | **type** `static final class Born extends Region` | A node of the game's own that is born with a size, its constructor's, and sets its max height itself when its picture changes and only then, as SectorScreen.HousingPane does: both its own for life. |
| 260 | 3 | `Born()` _(in KeptSizesBench.Born)_ |  |
| 264 | 5 | `void picture(double height)` _(in KeptSizesBench.Born)_ |  |
| 278 | 1 | **type** `public record Owns(double born, double picture, double listened, boolean bound, double styled, double drawn)` | What a node owns itself, against what its draw set, after a second draw that sets none of it: born, the preferred width a node of the game's own was born with; picture, the max height it set itself in its first draw, ... |
| 280 | 29 | `public static Owns owns() throws Exception` |  |

