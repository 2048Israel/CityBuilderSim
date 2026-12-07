# KMW1 - a kept node resets the sizes it does not own (2026-12-07)

The brief: QUEUE.md's KMW1 row (MED3-notes 5a, KeptCheck 33). A kept node keeps a min width it did not set, which a page built new
lacks. The mend goes in Kept, with a caused fixture that is red on main. KLB1 and KCP1 are taken only if the same mend closes them.

## 1. The account against main

KeptCheck 33 ("the land office with a short buy said ... the redraw and the next equal a page built new") is green on main.
MED3's city parted from main's at month 2, and main's month-1044 land office draws 300 nodes, not 316, so the played city no longer
reaches the case. The cause stands in `Kept.of()`, though. A scope hands its nodes back by class and by order. Where a row before a
node comes or goes, the node is handed to another call, carrying whatever that call set on it. Kept's rule that a value set under a
condition is set on both sides of it holds one call to itself. No call can set what every other call of its scope ever set. So the
fix is in Kept, not in the land office.

## 2. The mend (`ui/Kept.java`, the block "a node's sizes are its draw's (KMW1)", `loosen()` L535, `settleSizes()` L554)

★ **Sizes only.** Kept now owns a Region's six sizes (min, preferred and max, wide and high) by its draw. What the last draw's code
set and this draw's did not goes back to USE_COMPUTED_SIZE, as on a new node. Recommended: sizes and no more. I rejected two
alternatives:
- Resetting every styleable value. It costs every node every month. `Labeled.font` does not mark an equal set as the code's. The
  UA stylesheet's values would read as the code's.
- An unconditional reset at hand-back. Every kept size would be reset and set back, two invalidations and a layout per size, every
  month (KeptSizesCheck 2 counts zero).

How it tells the draw's sizes from the node's own: JavaFX's style origin. Two facts about JavaFX 21 were proven by probe:
- Once a size's property exists, `set()` marks its origin USER, even when the value is unchanged. `applyStyle(null, sameValue)`
  clears the origin without an invalidation.
- Region keeps its sizes in plain fields until `xxxProperty()` is first called. The property is then created with origin null, so
  a size set before anything read its property reads origin null. Both null and USER count as code's.

The steps:
1. **Hand-back** (`loosen`). For each size the code set (not USE_COMPUTED_SIZE, not bound, origin USER or null), if the node's
   record says its last draw owned it, the origin is cleared with no invalidation.
2. **The draw's end** (`settleSizes`). A cleared size the draw set again is USER again and stays owned. One still cleared is reset
   to USE_COMPUTED_SIZE (one invalidation, only where the size really goes). A size set this draw for the first time becomes owned.
3. **The record.** The record is a bitmask in the node's properties under `kept.owned`. A new node's sizes are recorded at the
   draw's end, less what its constructor gave it: the birth mask, taken in `of()`.

★ **Stock nodes only.** Kept owns the sizes of stock nodes only: a JavaFX class's (label() is a plain Label) or one of Kept's own
(SizedRegion, Column, Row and the other boxes). `Kept.stock()` decides, cached per class in a ClassValue. A node of the game's own
class (HousingPane, DeskCurve, SegmentBar...) keeps its sizes as on main. Its class sets them by its own rule, and Kept hands it only
to calls of its own class.

The first build owned every Region's sizes, and KeptCheck 50 found the cost. SectorScreen.HousingPane sets its min, preferred and max
height in `set()` only when its picture changes. A redraw with the picture unchanged set none of them, so the max height went:
`-fx-max-height=362` on a page built new, absent on the kept one, at month 1709. Recommended: keep the scope this narrow. A wider one
must first find every game class that sets its sizes by a rule of its own.

What stays the node's own:
- A size it was born with (a stock node's factory, as Kept.newLabel()).
- Every size of a node of the game's own class (above).
- A size a listener set between draws (FinancesScreen.acrossWhenNarrow()'s scroller, whose preferred height only its listeners
  set).
- A bound size.
- A size an inline style or a stylesheet sets.

KeptSizesCheck 3 asserts each. ★ A size set only on a new node (`if (Kept.isNew(n)) n.setPrefWidth(..)`) would be reset at its
second draw. A scan of every `Kept.isNew` block in ui/ found none. Recommended: leave it so; Kept's both-sides rule already forbids
it.

★ **The four skip sites.** A size set only when it changed would read as not set again at the next draw, and so it would go:
- `Pieces.prefSize()` (L1378) is **a shared piece**. Its else branch now calls setPrefWidth and setPrefHeight unconditionally.
  Its javadoc says why.
- `SheetTable.fit()` no longer returns early on an equal preferred height.
- `Settings.square()` sets its sizes through the three setters.
- `AlertRow.fit()` sets its max width unconditionally.

An equal set of an existing property is no invalidation, so none of these costs a layout. Two sites stay as they are:
- NeedsBar:104's skip runs outside the draw, from a listener.
- TradeScreen:861 sets the default, which is what a reset would give.

## 3. The fixture: KeptSizesCheck (new) and ui/KeptSizesBench (new)

The land office's shape: a short buy's line with one of the six sizes set on it, said one month and not the next. Its label is then
the heading's ("THE LAND IS NOT BOUGHT"). Each page is drawn kept and built new on scenes of their own and compared by KeptBench's
signature (`KeptBench.signatureOf()`, new, beside PRECISE).

- Section 1: for each size, the fixture's own premise (the heading is the line's node, and it had the size), then the equality.
- Section 2: the same page redrawn unchanged keeps the size on the same node with zero size invalidations on the page. Said, not
  said, said again equals new. `Pieces.prefSize` at an unchanged 60 x 20 stays, with zero changes.
- Section 3: a game class's born size and the size it set itself when its picture changed (HousingPane's rule) stay. A stock
  region's listened, bound and styled sizes stay. A size a stock region's first draw set under a condition the second does not
  meet goes.

**Red on main.** I compiled main's `Kept.java` over the branch's classes and ran the check: **7 FAILED of 43**, the six equality lines of
section 1 and section 3's last line, for example `kept Label "THE LAND IS NOT BOUGHT" ... -fx-min-width=-Infinity ... / new Label
"THE LAND IS NOT BOUGHT" ...`. On the branch: all OK. (The third commit's message says "7 of 26", from before section 3 grew; the
count is 43.) Registered in AllChecks.HARNESSES and DISPLAY, with its row in docs/tree.md.

## 4. KLB1 and KCP1: not taken

★ **KLB1 needs a different mend; it stays queued.** Recommended: its own batch at the call sites below. A helper traced both halves
on main:
- **A** (KeptCheck 31, the land office's receipt: a hidden empty Plex Mono label at 0 x 15 where a fresh page has 0 x 0). The
  label is SegmentBar's own (Pieces.java:1672), on LandScreen's shelf bar (LandScreen.java:2212, groundSegments :790, bestNumbered
  :2153). Its bounds are its skin's LabeledText child's. That child keeps its last text's bounds after the label empties and is
  hidden, which is no size and no style, so no Kept-wide reset of sizes reaches it. The mend belongs at the call:
  - put `labels.get(i)` on the bar (Pieces ~1745) only while `s.label()` is non-empty, as FB2 did, or
  - fall back on `Kept.give(managed)`.

  The fixture's template is KeptBench.java:7234 and KeptCheck.java:13318.
- **B** (SectorPictureCheck 8, Manufacturing's "132k t" at 15 px against 13). This does not reproduce on main. The next step is to
  dump the Text's scale, rotate, effect, wrappingWidth and font hash at month 2416 on RES5's path.

KCP1 is not on main, so there is nothing to take.

## 5. The checks

- `./batch-check.sh --fast`: compile OK. The maps were regenerated. Stale: one firm finding, CLAUDE.md's "113 files" with ui/ now
  114, mended. Tree OK.
- `./batch-check.sh KeptSizesCheck KeptCheck SectorPictureCheck KeptTimingCheck` on the final build. It ran on the laptop: HO2's dry
  run took the box. Exit 4, NEW red only in KeptCheck's three pixel lines.
  - KeptSizesCheck all OK (43). SectorPictureCheck "All checks passed". KeptTimingCheck soft-skipped (laptop).
  - KeptCheck 33 (KMW1's own known-red row, vetoed at the gate) is green, each of its three land offices.
  - KeptCheck 31 (a plot bought) is still red, KLB1's, as the known-reds row says.
  - Sections 50 and 71's pictures are equal to new at every month: the homes picture, and DeskCurve, DeskBars, PathChart and
    BuybackLadder on their pages.
  - The three NEW lines are "the kept page and the new page are the same picture at 3 months, to SHADE_LEVELS" in sections 83
    (Household money), 108 (Sectors, The chain) and 109 (Retail's The month). Their signatures are equal at every month. They are
    the laptop's D3D shape cache (UX25's trace: gone under `-Dprism.order=sw` or `-Dprism.cacheshapes=false`), red on main's laptop
    runs (UXM1's and NRD1's controls; UX21, UX23 and REU1's notes) and green on the box.
- The first build owned every Region's sizes. On it, KeptCheck on the laptop had new reds in sections 50 (the homes picture, 6
  months) and 71 (DeskCurve, DeskBars, PathChart and BuybackLadder on a line's page and Close it now). All of these are game
  classes. That run was stopped at section 72 when the stock scoping replaced it; on the final build every one of those lines is OK.
- The pick (`sh tools/pick.sh origin/main HEAD`): ALL. Kept has more than 50 readers.
- No model file is touched, so no model figure moves and no 80 is owed.

## 6. Timing (laptop A/B, KeptTimingCheck.pageCost)

Driver: a scratch class in target/ab, outside the tracked tree. It calls `KeptTimingCheck.pageCost()` (9 samples, medians) on the young town
(`LongPlaytest.probeTodayCity`, played to month 29), with the toolkit's figures soft. A is main's Kept, Pieces, SheetTable,
Settings and AlertRow compiled over the branch's classes; B is the branch. The runs alternated A B A B on the laptop under a dozen
builders. Kept month, ms (built new in brackets):

| page | A1 | A2 | B1 | B2 |
|---|---|---|---|---|
| Land (KEPT_LAND_MS) | 12.1 (60.9) | 11.9 (58.3) | 11.8 (58.4) | 11.9 (57.9) |
| Services (KEPT_SERVICES_MS) | 9.5 (52.4) | 10.1 (49.8) | 10.0 (49.2) | 10.5 (54.3) |
| Construction (KEPT_CONSTRUCTION_MS) | 1.9 (5.7) | 1.4 (5.5) | 1.7 (5.5) | 1.9 (5.5) |
| Government (KEPT_GOVERNMENT_MS) | 13.6 (56.7) | 13.1 (56.3) | 14.4 (58.8) | 13.7 (55.5) |
| Policy (KEPT_POLICY_MS) | 7.5 (34.5) | 7.2 (37.5) | 7.6 (36.4) | 6.2 (36.0) |

These figures are the first build's, which owned every Region's sizes; the final build checks stock nodes only, so it does no more
work than this. The two trees overlap on every page: each branch figure lies within main's own spread or within 0.8 ms of it (Government 14.4
against 13.1-13.6). The added work per handed-back Region is six origin reads, and a write only where a size really goes. The laptop
gives no hard verdict; that is the box's, at the dry run and nightly.


## 7. Pictures

None. The mend changes a kept page only where it carried a size its code did not set, which a page built new never shows. No page
in main's played cities is known to carry one (KeptCheck 33 is green on main), so no page visibly changes.

## 8. For the manual

Nothing the player reads changes. A page redrawn month after month no longer keeps a width or height from a row that has since
gone.
