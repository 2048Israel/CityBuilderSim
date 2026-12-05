# SankeyCheck.java - 1,026 lines · 33 methods · 5 constants · harnesses

`ham/citybuildersim/SankeyCheck.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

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
>      are empty for every Sankey drawn, at the panel's width and Wide's. And (UX20) Household money's flows, on the same two cities: each
>      shape x tier cell's HouseholdFlow.of ends in statementFor()'s left over (a short month as its closing band in), its fees node
>      is the statement's fees and its seven parts feePartsFor()'s fields, and each tier row's HouseholdFlow.ofTier ends in the
>      row's rows' left over with its fees the row's parts, every one of them footed, to scale and in Palette tones. And (UX20) the
>      government's month, GovernmentFlow.of(the accounts), on the same two cities and on a month the city runs a deficit: refused() and foot()
>      empty, every band the BudgetLines figure of its line (a line below nothing on the other side of what was taken in), the result the
>      accounts' getBalance() within a cent (a surplus closes as SURPLUS, a deficit as DEFICIT) and every line's door a page of Government's
>      tab and a line of BudgetLines.
> 
>   4. THE PANE IS KEPT: across the clock's redraw the same SankeyPane is handed back, it paints nothing on a month its
>      Sankey did not move, the page equals one built new, and the river's and the Operations page's scroll does not move.
> 
>   5. THE CAMERA: a redraw at a zoom and a pan equals a page built new at the same camera, and the camera does not move;
>      every width still foots at fit, 200% and 400%; the hairline count never rises as the zoom rises and hairline() is the
>      layout's own at each zoom; fit on open fits, and a double-click on a node puts that node in view.

**Uses:** [Sankey](Sankey.md) (112), [SectorStatements](SectorStatements.md) (52), [TradeFlow](TradeFlow.md) (23), [HouseholdFlow](HouseholdFlow.md) (20), [GovernmentFlow](GovernmentFlow.md) (15), [Game](Game.md) (14), [SectorFlow](SectorFlow.md) (11), [BankSheetFlow](BankSheetFlow.md) (11), [SankeyPane](SankeyPane.md) (9), [TradeRiver](TradeRiver.md) (9), [LongPlaytest](LongPlaytest.md) (8), [BudgetLines](BudgetLines.md) (8), [GameFiles](GameFiles.md) (5), [DebtManager](DebtManager.md) (3), [HouseholdAccounts](HouseholdAccounts.md) (3), [PayTier](PayTier.md) (3), [PartnerTrade](PartnerTrade.md) (3), [SectorBooks](SectorBooks.md) (3), [CapitalFlows](CapitalFlows.md) (2), [BuildingManager](BuildingManager.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [MoneyPagesCheck](MoneyPagesCheck.md) (2), [FamilyStructure](FamilyStructure.md) (2), [Sector](Sector.md) (2), [KeptCheck](KeptCheck.md) (1), [SankeyPaneSections](SankeyPaneSections.md) (1), [TaxPolicy](TaxPolicy.md) (1), [NationalAccounts](NationalAccounts.md) (1), [BooksBench](BooksBench.md) (1), [ForeignAccounts](ForeignAccounts.md) (1)... and 4 more

**Used by (1):** [SankeyPaneSections](SankeyPaneSections.md)

## Sections

| line | section |
|---:|---|
| 101 | 1. THE ARITHMETIC |
| 185 | 2. THE LAYOUT IS TO SCALE |
| 279 | 3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS |
| 623 | 6 AND 7 (UX22): THE BANK'S SHEET AND TRADE BY PARTNER |
| 832 | 6. THE BOOKS' MONEY (UX21) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `SankeyCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 58 | `SankeyCheck.CENT` | `Sankey.Unit.MONEY.tolerance` | Money is in thousands, so this is a cent. |
| 61 | `SankeyCheck.PX` | `1` | A px, for the layout's sums. |
| 284 | `SankeyCheck.MONTHS` | `24` | The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more, each month's Sankeys held. |
| 628 | `SankeyCheck.MONTHS_67` | `18` | The months sections 6 and 7 hold their laws on: the playtest's young town, as section 3 founds it, played this many months (each a sheet and a year to date). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 53 | `static int fails` |  |
| 54 | `static PrintStream out` |  |
| 286 | `static Game city` |  |
| 451 | `int months, sankeys, sectors, cells, tiers, shorts, lefts, govMonths, govBands, govSurplus, govDeficit` |  |
| 452 | `final List<String> govFoot` |  |
| 453 | `final List<String> householdLeft` |  |
| 454 | `final List<String> refused` |  |
| 644 | `static Game played67` |  |
| 647 | `static boolean sheetRan` | Whether section 6 played the city its months: section 7 then plays a few more, not all of them again. |
| 852 | `final Tally base` |  |
| 854 | `final java.util.Set<String> sectors` | Which sectors were seen, and which cost rows came out as money paid back (a positive row), by id. |
| 855 | `final java.util.Map<String, Integer> backRows` |  |
| 856 | `int withPlant, seen, profits, losses, kept, drawn, overWithProfit, owners, refunds, finance, paidBack, outs...` |  |
| 857 | `final List<String> revenue` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 976 | **type** `public class SankeyCheck` | The one Sankey drawer (UX24, docs/queue/UX24.md): Sankey's arithmetic and layout, Trade's river and every sector's Operations on it, held to the model's own figures, and ui.SankeyPane kept across the clock's redraw an... |
| 63 | 3 | `static void check(String label, boolean ok)` |  |
| 67 | 5 | `static void check(String label, boolean ok, Object detail)` |  |
| 73 | 4 | `static boolean runs(int section)` |  |
| 78 | 22 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ARITHMETIC (lines 101-184)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 3 | `static Sankey.Node node(String key, int column)` |  |
| 109 | 3 | `static Sankey.Node closingNode(String key, int column)` |  |
| 113 | 71 | `static void arithmetic()` |  |

### 2. THE LAYOUT IS TO SCALE (lines 185-278)

| line | len | member | says |
|---:|---:|---|---|
| 190 | 51 | `static List<String> layoutFaults(Sankey s, Sankey.Layout L)` | What is wrong with a layout of this Sankey: section 2's laws. |
| 242 | 36 | `static void toScale()` |  |

### 3. EVERY WIDTH SUMS TO THE FIGURES IT SPLITS (lines 279-622)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 100 | `static void cities() throws Exception` |  |
| 395 | 53 | `static void government(Game g, Tally t)` | The government's month on this month (UX20, docs/queue/UX20.md "The guard"): GovernmentFlow.of(accounts), held to BudgetLines' figures and to NationalAccounts.getBalance(). |
| 450 | 52 | **type** `static final class Tally` | What section 3 found on one city, law by law. |
| 458 | 6 | `void reportLaws(String where)` _(in SankeyCheck.Tally)_ | The laws a Sankey that is not the river keeps (UX22's sheet and trade by partner): the river's own are not theirs. |
| 465 | 22 | `void report(String where)` _(in SankeyCheck.Tally)_ |  |
| 489 | 8 | `void reportGovernment(String where)` _(in SankeyCheck.Tally)_ | The government's month's laws on what section 3 found (UX20): footed, every band a BudgetLines figure, the balance, the closing band, the doors. |
| 498 | 3 | `void note(List<String> list, String what)` _(in SankeyCheck.Tally)_ |  |
| 504 | 19 | `static void river(Game g, Tally t)` | The river's laws on this month. |
| 535 | 52 | `static void households(Game g, Tally t)` | Household money's flows on this month (UX20, docs/queue/UX20.md "The guard"): HouseholdFlow.of for every shape x tier cell with households, HouseholdFlow.ofTier for every tier row with households, each held to the mod... |
| 589 | 33 | `static void operations(Game g, Tally t)` | Every sector's Operations on this month. |

### 6 AND 7 (UX22): THE BANK'S SHEET AND TRADE BY PARTNER (lines 623-831)

| line | len | member | says |
|---:|---:|---|---|
| 631 | 12 | `static List<Game> months67() throws Exception` | The city sections 6 and 7 read, month by month: section 3's young town founded again, so either runs alone (-Dsankey.only=6). |
| 650 | 9 | `static void play67(Game g)` | Plays the sections' city a month, quietly. |
| 660 | 36 | `static void bankSheet() throws Exception` |  |
| 698 | 3 | `static double fig(SectorStatements.Row r, boolean then)` | A row's figure, this month's or a year ago's. |
| 702 | 3 | `static void note(List<String> list, String what)` |  |
| 712 | 29 | `static double sheetBands(Sankey s, SectorStatements.Table sheet, boolean then, String what, List<String> faults)` | Section 6's band law, restated from the statement: every line of the sheet's assets, loans and liabilities that is not nothing is one band touching the node named by its id, carrying \|its figure\|; the allowance a clos... |
| 742 | 56 | `static void tradeByPartner() throws Exception` |  |
| 800 | 5 | `static void ribbon(Sankey s, String from, String to, double amount, String what, List<String> faults)` | One ribbon's law: the band between these two nodes carries this much. |
| 807 | 10 | `static void band(Sankey s, String key, String back, Sankey.Kind kind, double money, String what, Tally t)` | One row's band: the links of this kind between the plant and the row's node (or its "back" node) carry \|money\|. |
| 819 | 12 | `static void common(Sankey s, String what, Tally t)` | The laws every Sankey drawn keeps: nothing refused, every node footed, to scale at both sizes, every tone a Palette colour. |

### 6. THE BOOKS' MONEY (UX21) (lines 832-1026)

| line | len | member | says |
|---:|---:|---|---|
| 851 | 31 | **type** `static final class BooksTally` | What section 6 found on one city, law by law. |
| 860 | 4 | `void add(BooksTally o)` _(in SankeyCheck.BooksTally)_ |  |
| 865 | 16 | `void report(String where)` _(in SankeyCheck.BooksTally)_ |  |
| 884 | 87 | `static void booksOf(Game g, BooksTally t)` | The books' Sankey of every sector with a plant on this month, held to the statements. |
| 972 | 6 | `static void booksCounts(String where, BooksTally t)` |  |
| 979 | 47 | `static void books() throws Exception` |  |

