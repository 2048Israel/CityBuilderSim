# SankeyCheck.java - 650 lines · 25 methods · 5 constants · harnesses

`ham/citybuildersim/SankeyCheck.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The one Sankey drawer (UX24, docs/queue/UX24.md): Sankey's arithmetic and layout, Trade's river and every sector's
> Operations on it, held to the model's own figures, and ui.SankeyPane kept across the clock's redraw and its camera.
> 
> WHY (UX24, 2026-12-02). The game had three ribbon drawings of its own, and nothing held a band to the figure it drew:
> the river floored every band at two px and nobody summed them, and the Operations card had no ribbons at all. The redesign
> draws a dozen flows more on one drawer (Jerus: "diagrams like sankeydiagrams"), so the drawer is held here, once.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE ARITHMETIC, on fixtures: a node's ins and outs foot; a zero draws nothing; a negative (and a figure that is not
>      one, an end that is no node, a band that runs back) is refused and listed; a CLOSING band closes a node that would not
>      foot without it, on either side, and nothing within the unit's tolerance; MIN_PX leaves the sums alone.
> 
>   2. THE LAYOUT IS TO SCALE (as RefineryViewCheck's section 5): every ribbon leaves one node's right edge and reaches
>      another's left, inside each; each node's ribbons stack to its height at the scale, to a px; a band under MIN_PX is
>      drawn at MIN_PX and counted by hairline(); the labels of a column stand apart and inside the height.
> 
>   3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS, within a cent, on the playtest's young town month by month, on its city
>      of millions, and on a month with a deficit and one with a surplus, each caused by the policy rate under the world's and
>      over it (KFS1): the river's sold abroad is getExports(), bought abroad tradeImports(), its
>      closing band |balance()|, and THE MONTH foots; every sector's Operations has its inputs sum to inputsMoney(), its
>      outputs to revenueMoney(), each band its row's moneyHome or moneyAbroad, and the plant foots; refused() and foot()
>      are empty for every Sankey drawn, at the panel's width and Wide's.
> 
>   4. THE PANE IS KEPT: across the clock's redraw the same SankeyPane is handed back, it paints nothing on a month its
>      Sankey did not move, the page equals one built new, and the river's and the Operations page's scroll does not move.
> 
>   5. THE CAMERA: a redraw at a zoom and a pan equals a page built new at the same camera, and the camera does not move;
>      every width still foots at fit, 200% and 400%; the hairline count never rises as the zoom rises and hairline() is the
>      layout's own at each zoom; fit on open fits, and a double-click on a node puts that node in view.

**Uses:** [Sankey](Sankey.md) (105), [TradeFlow](TradeFlow.md) (23), [SectorStatements](SectorStatements.md) (15), [BankSheetFlow](BankSheetFlow.md) (11), [Game](Game.md) (10), [SankeyPane](SankeyPane.md) (9), [TradeRiver](TradeRiver.md) (9), [SectorFlow](SectorFlow.md) (7), [LongPlaytest](LongPlaytest.md) (5), [GameFiles](GameFiles.md) (3), [DebtManager](DebtManager.md) (3), [PartnerTrade](PartnerTrade.md) (3), [CapitalFlows](CapitalFlows.md) (2), [KeptCheck](KeptCheck.md) (1), [SankeyPaneSections](SankeyPaneSections.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [ForeignAccounts](ForeignAccounts.md) (1), [Sector](Sector.md) (1), [Good](Good.md) (1)

**Used by (1):** [SankeyPaneSections](SankeyPaneSections.md)

## Sections

| line | section |
|---:|---|
| 92 | 1. THE ARITHMETIC |
| 176 | 2. THE LAYOUT IS TO SCALE |
| 270 | 3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS |
| 442 | 6 AND 7 (UX22): THE BANK'S SHEET AND TRADE BY PARTNER |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `SankeyCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 50 | `SankeyCheck.CENT` | `Sankey.Unit.MONEY.tolerance` | Money is in thousands, so this is a cent. |
| 53 | `SankeyCheck.PX` | `1` | A px, for the layout's sums. |
| 275 | `SankeyCheck.MONTHS` | `24` | The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more, each month's Sankeys held. |
| 447 | `SankeyCheck.MONTHS_67` | `18` | The months sections 6 and 7 hold their laws on: the playtest's young town, as section 3 founds it, played this many months (each a sheet and a year to date). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `static int fails` |  |
| 46 | `static PrintStream out` |  |
| 277 | `static Game city` |  |
| 356 | `int months, sankeys, sectors` |  |
| 357 | `final List<String> refused` |  |
| 463 | `static Game played67` |  |
| 466 | `static boolean sheetRan` | Whether section 6 played the city its months: section 7 then plays a few more, not all of them again. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 43 | 608 | **type** `public class SankeyCheck` | The one Sankey drawer (UX24, docs/queue/UX24.md): Sankey's arithmetic and layout, Trade's river and every sector's Operations on it, held to the model's own figures, and ui.SankeyPane kept across the clock's redraw an... |
| 55 | 3 | `static void check(String label, boolean ok)` |  |
| 59 | 5 | `static void check(String label, boolean ok, Object detail)` |  |
| 65 | 4 | `static boolean runs(int section)` |  |
| 70 | 21 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ARITHMETIC (lines 92-175)

| line | len | member | says |
|---:|---:|---|---|
| 96 | 3 | `static Sankey.Node node(String key, int column)` |  |
| 100 | 3 | `static Sankey.Node closingNode(String key, int column)` |  |
| 104 | 71 | `static void arithmetic()` |  |

### 2. THE LAYOUT IS TO SCALE (lines 176-269)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 51 | `static List<String> layoutFaults(Sankey s, Sankey.Layout L)` | What is wrong with a layout of this Sankey: section 2's laws. |
| 233 | 36 | `static void toScale()` |  |

### 3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS (lines 270-441)

| line | len | member | says |
|---:|---:|---|---|
| 279 | 74 | `static void cities() throws Exception` |  |
| 355 | 30 | **type** `static final class Tally` | What section 3 found on one city, law by law. |
| 361 | 6 | `void reportLaws(String where)` _(in SankeyCheck.Tally)_ | The laws a Sankey that is not the river keeps (UX22's sheet and trade by partner): the river's own are not theirs. |
| 368 | 12 | `void report(String where)` _(in SankeyCheck.Tally)_ |  |
| 381 | 3 | `void note(List<String> list, String what)` _(in SankeyCheck.Tally)_ |  |
| 387 | 19 | `static void river(Game g, Tally t)` | The river's laws on this month. |
| 408 | 33 | `static void operations(Game g, Tally t)` | Every sector's Operations on this month. |

### 6 AND 7 (UX22): THE BANK'S SHEET AND TRADE BY PARTNER (lines 442-650)

| line | len | member | says |
|---:|---:|---|---|
| 450 | 12 | `static List<Game> months67() throws Exception` | The city sections 6 and 7 read, month by month: section 3's young town founded again, so either runs alone (-Dsankey.only=6). |
| 469 | 9 | `static void play67(Game g)` | Plays the sections' city a month, quietly. |
| 479 | 36 | `static void bankSheet() throws Exception` |  |
| 517 | 3 | `static double fig(SectorStatements.Row r, boolean then)` | A row's figure, this month's or a year ago's. |
| 521 | 3 | `static void note(List<String> list, String what)` |  |
| 531 | 29 | `static double sheetBands(Sankey s, SectorStatements.Table sheet, boolean then, String what, List<String> faults)` | Section 6's band law, restated from the statement: every line of the sheet's assets, loans and liabilities that is not nothing is one band touching the node named by its id, carrying \|its figure\|; the allowance a clos... |
| 561 | 56 | `static void tradeByPartner() throws Exception` |  |
| 619 | 5 | `static void ribbon(Sankey s, String from, String to, double amount, String what, List<String> faults)` | One ribbon's law: the band between these two nodes carries this much. |
| 626 | 10 | `static void band(Sankey s, String key, String back, Sankey.Kind kind, double money, String what, Tally t)` | One row's band: the links of this kind between the plant and the row's node (or its "back" node) carry \|money\|. |
| 638 | 12 | `static void common(Sankey s, String what, Tally t)` | The laws every Sankey drawn keeps: nothing refused, every node footed, to scale at both sizes, every tone a Palette colour. |

