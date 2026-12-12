# KeptTextCheck.java - 127 lines · 8 methods · 1 constants · harnesses

`ham/citybuildersim/KeptTextCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KLB1): the
> two states of JavaFX 21's own that no draw of the game sets, and that the kept pages' nodes carried from the draws before.
> 
> WHY (KLB1, 2026-12-07). KeptCheck 31, on RES5's path: a hidden segment label of a SegmentBar, emptied after it had words, was 0 x 15
> kept against 0 x 0 built new, because the label's skin keeps the wrap size of its last words and so leaves its empty text line unclipped.
> SectorPictureCheck 8, on RES5's path: Manufacturing's "132k t" was 36 x 15 kept against 36 x 13 built new, because PrismTextLayout's
> one JVM-wide cache of laid-out strings (keyed by the words and the font, written by centred layouts only, a label's) hands its centred
> line metrics to a plain Text of the same words and font that finds an entry; which Text finds one depends on which labels were laid out
> before it, and no state of the node carries it. ui.Kept now makes a label that can be emptied with newLabel() (its skin text shown
> only while it has words) and a picture's run with text() (a centred line's bounds, one height always). These pages go through
> Pieces.segmentBar() and SectorScreen.text(), the code that makes the nodes, so a build without those two factories fails them
> (ui.KeptTextBench).
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. A LABEL EMPTIED: a kept SegmentBar drawn with a segment labelled "12 ha", shown, then redrawn with that label gone (the fixture
>      asserts that the bar and the label are the same nodes handed back, that the label had words and is empty and hidden now) equals a
>      bar built new; so do the label told "" and not null, the segment drawn 0 wide, and a label that was hidden in the first draw
>      (its segment too narrow for its words). The stock JavaFX state it rests on is there: a plain Label told words, laid out and emptied
>      has another box than one never told any.
>   2. A TEXT AFTER A LABEL: the cache causes the height (a plain Text of "132k t" in Plex Mono 10 after a Label of those words is taller
>      than after the cache was emptied), and Manufacturing's words drawn through SectorScreen.text() kept equal the words built new in both
>      orders (a Label laid out before the kept redraw and the cache emptied before the new page; the cache emptied before the kept redraw
>      and the Label laid out before the new page), and with a halo on. Nothing drawn moves: the words as SectorScreen.text() draws them and
>      a plain Text of the same words, font, fill, x and y are the same pixels.
> 
> It needs the JavaFX toolkit but no window; where the toolkit cannot start it says so in one line and exits 0.

**Uses:** [KeptTextBench](KeptTextBench.md) (33), [RefineryView](RefineryView.md) (3), [FollowBench](FollowBench.md) (1)

## Sections

| line | section |
|---:|---|
| 66 | · 1. a label emptied |
| 96 | · 2. a text after a label |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `KeptTextCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 91 | **type** `public final class KeptTextCheck` | A kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KLB1): the two states of JavaFX 21's own that no draw of the game sets, and that the kept pag... |
| 38 | 1 | `private KeptTextCheck()` |  |
| 43 | 5 | `static void check(String label, boolean ok, Object found)` |  |
| 49 | 16 | `public static void main(String[] args) throws Exception` |  |

### 1. a label emptied (lines 66-95)

| line | len | member | says |
|---:|---:|---|---|
| 69 | 6 | `static void variant(String what, String first, double firstAmount, boolean hiddenFirst, String now, double nowAmount) throws Ex...` | One variant: the bar drawn with `first` at `firstAmount`, then with `now` at `nowAmount`; its premise lines, then the law. |
| 76 | 19 | `static void labelEmptied() throws Exception` |  |

### 2. a text after a label (lines 96-127)

| line | len | member | says |
|---:|---:|---|---|
| 98 | 14 | `static void textAfterLabel() throws Exception` |  |
| 113 | 6 | `static void order(String what, boolean emptiedFirst, boolean halo) throws Exception` |  |
| 120 | 7 | `static void pixels(String words, RefineryView.Face face, double size) throws Exception` |  |

