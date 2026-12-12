# KeptSizesCheck.java - 122 lines · 7 methods · 1 constants · harnesses

`ham/citybuildersim/KeptSizesCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> A kept node's sizes are its draw's (KMW1): a node a kept draw hands to other code than set its min, preferred or max size, wide or
> high, comes out of the draw as a node built new would, and what the code sets again, what the node was born with and what a listener
> gave it stay.
> 
> WHY (KMW1, 2026-12-07). KeptCheck 33, on MED3's path: the land office with a short buy said drew 316 nodes where main's drew 300, and its
> kept "THE LAND IS NOT BOUGHT" heading came back with -fx-min-width USE_PREF_SIZE, which a page built new lacks (MED3-notes 5a). ui.Kept
> hands a scope's nodes back by class and by order, so where a row before a node comes or goes, the node is another call's, with what that
> call set on it; the rule that a value set under a condition is set on both sides of it holds one call to itself, and no call can set
> what every other call of its scope ever set. Kept now owns a node's sizes by its draw (Kept.loosen()): what its last draw's code set and
> this draw's did not goes back to a new node's. Main's played city no longer reaches the case, so these pages cause it (ui.KeptSizesBench).
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. HANDED ON: the land office's shape, a short buy's line with one of the six sizes set on it drawn one month and not the next, so its
>      label is the heading's next month (the fixture asserts both: the heading is that node, and it had the size). The kept page equals
>      the page built new, for each size.
>   2. KEPT WHERE IT IS SET: the same page redrawn unchanged keeps the line's size on the same node, owned by its draw, and changes no size
>      of the page (the hot path: a size reset and set back would be two changes and a layout); the line said again after a month without
>      it equals a page built new; and a size set through Pieces.prefSize(), which skips an unchanged setPrefSize, stays, and asks no
>      layout unchanged of a game region or of a child Kept never hands out, with no size property made before (REV-KMW1).
>   3. THE NODE'S OWN: a size a node of the game's own was born with, and one it set itself when its picture changed (HousingPane's
>      height, KeptCheck 50 red on KMW1's first build), stay; so do a size a listener gave a stock region after the draw, a bound one and
>      one an inline style sets, through a draw that sets none of them; and one a stock region's first draw set under a condition the
>      second does not meet goes (Kept's rule on both sides of a condition, now kept by Kept).
> 
> It needs the JavaFX toolkit but no window; where the toolkit cannot start it says so in one line and exits 0.

**Uses:** [KeptSizesBench](KeptSizesBench.md) (24), [FollowBench](FollowBench.md) (1)

## Sections

| line | section |
|---:|---|
| 72 | · 1. handed on |
| 85 | · 2. kept where it is set |
| 107 | · 3. the node's own |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 41 | `KeptSizesCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 38 | 85 | **type** `public final class KeptSizesCheck` | A kept node's sizes are its draw's (KMW1): a node a kept draw hands to other code than set its min, preferred or max size, wide or high, comes out of the draw as a node built new would, and what the code sets again, w... |
| 39 | 1 | `private KeptSizesCheck()` |  |
| 44 | 5 | `static void check(String label, boolean ok, Object found)` |  |
| 50 | 17 | `public static void main(String[] args) throws Exception` |  |
| 68 | 3 | `static String value(double v)` |  |

### 1. handed on (lines 72-84)

| line | len | member | says |
|---:|---:|---|---|
| 74 | 10 | `static void handedOn() throws Exception` |  |

### 2. kept where it is set (lines 85-106)

| line | len | member | says |
|---:|---:|---|---|
| 87 | 19 | `static void keptWhereSet() throws Exception` |  |

### 3. the node's own (lines 107-122)

| line | len | member | says |
|---:|---:|---|---|
| 109 | 13 | `static void theNodesOwn() throws Exception` |  |

