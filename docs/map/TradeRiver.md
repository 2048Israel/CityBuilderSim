# TradeRiver.java - 106 lines · 6 methods · 4 constants · model

`ham/citybuildersim/TradeRiver.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Trade's river as a Sankey (UX24, docs/queue/UX24.md 3): the month across the city's edge in three
> stages, what came in, THE MONTH, what went out, every band a figure ForeignAccounts keeps.
> 
> <p>WHY. The river's bands were worked out in the screen (TradeScreen.river(), 0.6.x to 0.9.258) and
> drawn by a painter of its own (bopRiver), and nothing held them to the figures they split. They are
> the same bands here, built pure and drawn by the one drawer (ui.SankeyPane), and SankeyCheck holds
> them: sold abroad is getExports(), bought abroad tradeImports(), the closing band |balance()|, and
> THE MONTH foots.
> 
> <p>THREE STAGES, not two (bopRiver's reason, kept): a two-column Sankey needs a mapping from each
> source to each use, and there is none here - exports do not pay for imports in particular, they pay
> for whatever the city bought. So every source merges into THE MONTH and the month splits into every
> use. In: sold abroad, the income from abroad when the city received more than it paid (B2), capital
> in, and the month's deficit as the closing band. Out: bought abroad, the income paid when it paid
> more, capital out, and the month's surplus as the closing band. The treasury's purchases and sales
> are the financing item below the line (the spec's D17): chips under the picture, not bands. Tones by
> kind, never a verdict (B7); the goods named live from the month's books (B8).
> 
> <p>Pure: reads the accounts handed in and changes nothing.

**Uses:** [Sankey](Sankey.md) (18), [Sectors](Sectors.md) (5), [ForeignAccounts](ForeignAccounts.md) (2), [Formats](Formats.md) (1)

**Used by (5):** [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [SankeyCheck](SankeyCheck.md), [TradeScreen](TradeScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `TradeRiver.MONTH` | `"month"` | THE MONTH's key: every band runs into it or out of it. |
| 35 | `TradeRiver.GOODS_DOOR` | `"goods"` | The door a tap on a band of goods opens: the goods' page (the screen's What we trade). |
| 38 | `TradeRiver.SOLD` | `"Sold abroad", INCOME_IN = "Income from abroad, net", CAPITAL_IN = "Capital i...` | The bands' names, as the river has always called them. |
| 43 | `TradeRiver.HEADS` | `List.of("CAME IN", "", "WENT OUT")` | The heads over its three columns. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 27 | 80 | **type** `public final class TradeRiver` | Trade's river as a Sankey (UX24, docs/queue/UX24.md 3): the month across the city's edge in three stages, what came in, THE MONTH, what went out, every band a figure ForeignAccounts keeps. |
| 29 | 1 | `private TradeRiver()` |  |
| 46 | 1 | `public static Sankey of(ForeignAccounts fx, Sectors.TradeByGood goods)` | The river's bands, built from the month's accounts and its goods (for the notes that name them). |
| 48 | 30 | `public static Sankey of(ForeignAccounts fx, Sectors.TradeByGood goods, double moneyUnit)` |  |
| 80 | 5 | `public static List<String> side(Sankey s, boolean in)` | The bands of one side as drawn: the in side's (column 0) or the out side's (column 2), by name, in order. |
| 87 | 12 | `public static String topGoods(Sectors.TradeByGood t, boolean sold)` | The two goods that moved most one way, with their money ("steel $1.2M, coal $340K"), or "" with none (B8: the words were static and untrue). |
| 101 | 5 | `private static String mostly(Sectors.TradeByGood t, boolean sold)` | A band's note: "mostly" its two goods, or null with none. |

