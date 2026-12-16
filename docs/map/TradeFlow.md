# TradeFlow.java - 157 lines · 13 methods · 7 constants · model

`ham/citybuildersim/TradeFlow.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> What the city trades across its edge, by good and by partner, as a Sankey (UX22, docs/queue/UX22.md 14; mockup 19):
> from the nations it bought from, through the goods it bought, the city and the goods it sold, to the nations it sold
> to - every ribbon a cell of PartnerTrade's year, so the drawer (ui.SankeyPane) adds nothing.
> 
> <p>WHY. What we trade showed the goods as bars and the partners as a list a tab away, so "who sold us the steel we
> sell on" took two pages and arithmetic. A cell is (good, nation, value out, value in): read left to right it is the
> whole year's trade in one picture.
> 
> <p>THE SHAPE. Column 0, the nations bought from, each at its yearImportValue; column 1, the six largest goods bought
> by the year's value, named, and the rest one node; column 2, the city; column 3, the four largest goods sold, and
> the rest one node; column 4, the nations sold to, each at its yearExportValue. A ribbon from a nation to a named good
> (or from a named good to a nation) is that one cell; a ribbon to or from the rest is the nation's cells of the goods
> it holds, summed. The city foots with one closing band: sold past bought in from column 1, or bought past sold out to
> column 3. Services have no good, so no partner, and are not here (PartnerTrade.noPartnerImports(), the snapshot's).
> 
> <p>THE MONTH. byPartnerMonth() draws the same shape off PartnerTrade.monthCells(), the month's cells kept since UX22.
> The partners' month is held to its own sums, not to ForeignAccounts': the two do not foot yet (the brief's figures:
> $106.8B sold by nation against $103.6B of exports at month 2,406), and the screen draws the two apart.
> 
> <p>Pure: reads the snapshot handed in and changes nothing.

**Uses:** [Sankey](Sankey.md) (21), [Good](Good.md) (15), [PartnerTrade](PartnerTrade.md) (11)

**Used by (3):** [MoneyPagesCheck](MoneyPagesCheck.md), [SankeyCheck](SankeyCheck.md), [TradeScreen](TradeScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `TradeFlow.NAMED_BOUGHT` | `6` | How many goods bought are named; the rest are one node. |
| 41 | `TradeFlow.NAMED_SOLD` | `4` | How many goods sold are named; the rest are one node. |
| 44 | `TradeFlow.CITY` | `"city"` | The city's node. |
| 47 | `TradeFlow.REST_IN` | `"in:rest", REST_OUT = "out:rest"` | The rest of the goods bought, and of the goods sold, one node a side. |
| 50 | `TradeFlow.SOLD_PAST` | `"soldPast", BOUGHT_PAST = "boughtPast"` | The closing bands' nodes: sold past what it bought (in, column 1), bought past what it sold (out, column 3). |
| 53 | `TradeFlow.PARTNERS_DOOR` | `"partners"` | The door a tap on a nation opens: the partners' page. |
| 56 | `TradeFlow.HEADS` | `List.of("BOUGHT FROM", "WHAT WE BOUGHT", "THE CITY", "WHAT WE SOLD", "SOLD TO")` | The heads over its five columns. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 125 | **type** `public final class TradeFlow` | What the city trades across its edge, by good and by partner, as a Sankey (UX22, docs/queue/UX22.md 14; mockup 19): from the nations it bought from, through the goods it bought, the city and the goods it sold, to the ... |
| 35 | 1 | `private TradeFlow()` |  |
| 59 | 1 | `public static String from(int nation)` | A nation's node on the bought side, keyed by its number. |
| 62 | 1 | `public static String to(int nation)` | ...and on the sold side. |
| 65 | 1 | `public static String in(Good g)` | A good's node bought (its key after the ':' the Good's name, for its icon). |
| 68 | 1 | `public static String out(Good g)` | ...and sold. |
| 71 | 1 | `public static Sankey byPartner(PartnerTrade.Snapshot s)` | This year's trade by partner, off the snapshot's year cells. |
| 73 | 3 | `public static Sankey byPartner(PartnerTrade.Snapshot s, double moneyUnit)` |  |
| 78 | 1 | `public static Sankey byPartnerMonth(PartnerTrade.Snapshot s)` | ...and the month's, off its month cells (PartnerTrade.monthCells()). |
| 80 | 3 | `public static Sankey byPartnerMonth(PartnerTrade.Snapshot s, double moneyUnit)` |  |
| 85 | 9 | `public static List<Good> named(List<PartnerTrade.Cell> cells, boolean sold)` | The goods named on one side, the largest first by the cells' value: the first `named` with any trade. |
| 95 | 9 | `private static Map<Good, Double> totals(List<PartnerTrade.Cell> cells, boolean sold)` |  |
| 105 | 45 | `private static Sankey build(PartnerTrade.Snapshot s, List<PartnerTrade.Cell> cells, String when, double moneyUnit)` |  |
| 152 | 5 | `private static void nation(Sankey.Builder b, PartnerTrade.Snapshot s, int n, boolean sold)` | A nation's node, once, on its side. |

