# VaultTable.java - 294 lines · 16 methods · 4 constants · interface

`ham/citybuildersim/ui/VaultTable.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The vault in eight moneys and gold (WN6, GD2; docs/studies/spec-nations.md 8, board 3): the first card of Trade &gt; The reserves where the vault holds, or can hold,
> more than the dollar - a table of the eight and gold (what it holds of each in the money's own mark, gold's in ounces, what that is worth in US$, its share, how it moved against
> the US$ this month, its central bank's policy rate and, where anything is owed in it, what the city owes), the total, the month's revaluation across the
> moneys in words, and under a fold the seven against the US$ and the eight's policy rates over the years. Every figure is VaultView's.
> <p>
> WHY. The reserves page said the sum, the sum's revaluation by the rate and the biggest cross mover, and a line of what was held; the vault keeps a
> balance in each of the eight (ForeignAccounts, THE VAULT IN EIGHT) and the page showed none of them in a place a player could read across. The card's
> charts are History's series (the rates are HistorySave's fx&lt;code&gt;, the policy rates policy&lt;code&gt;), drawn in TimeChart as the currency page's are.

**Uses:** [Palette](Palette.md) (48), [TimeChart](TimeChart.md) (14), [VaultView](VaultView.md) (12), [Kept](Kept.md) (12), [TradeScreen](TradeScreen.md) (8), [ForeignAccounts](ForeignAccounts.md) (7), [HistorySave](HistorySave.md) (6), [ChartModel](ChartModel.md) (4), [Money](Money.md) (3), [WorldMoneys](WorldMoneys.md) (3), [UserInterface](UserInterface.md) (2), [Icons](Icons.md) (2), [Pieces](Pieces.md) (2), [Game](Game.md) (1), [PanelPieces](PanelPieces.md) (1), [Formats](Formats.md) (1), [HistoryScreen](HistoryScreen.md) (1)

**Used by (1):** [TradeScreen](TradeScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `VaultTable.CHART_HEIGHT` | `200` | The plot's height in the two charts, pixels. |
| 64 | `VaultTable.EIGHT_INFO` | `"The vault keeps a balance in each of the eight moneys central banks keep: th...` |  |
| 71 | `VaultTable.YEARS_INFO` | `"The seven against the US dollar since the city was founded, as how many US d...` |  |
| 261 | `VaultTable.CHARTS` | `"vault.charts"` | The key in the fold's box's properties for the charts its latest draw put in it (years()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 44 | `private final UserInterface ui` |  |
| 45 | `private final TradeScreen trade` |  |
| 48 | `private final ChartModel rateWindow` | The two charts' windows and hidden lines, kept across the month's redraw. |
| 49 | `private final Set<String> rateHidden` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 39 | 256 | **type** `final class VaultTable` | The vault in eight moneys and gold (WN6, GD2; docs/studies/spec-nations.md 8, board 3): the first card of Trade &gt; The reserves where the vault holds, or can hold, more than the dollar - a table of the eight and gol... |
| 51 | 4 | `VaultTable(UserInterface ui, TradeScreen trade)` |  |
| 57 | 4 | `void leaveCity()` | Another city opened (TradeScreen.leaveCity()): the two charts are back on their range. |
| 62 | 1 | `private Game game()` |  |
| 75 | 6 | `boolean applies()` | Whether the vault holds, or can hold, more than the dollar: a rate for another money, or a balance in one. |
| 83 | 4 | `boolean holdsAny()` | Whether the vault holds anything at all, in any of the eight or in gold (UX12: the panel draws the wide door only for a table with rows). |
| 89 | 14 | `VBox eightCard()` | IN THE VAULT, IN EIGHT MONEYS AND GOLD; null where only the dollar can be held. |
| 105 | 41 | `private VBox panelCard(VaultView v)` | The card in the panel (UX12): the moneys held with their units, worth and share; the month's move, the rates and what is owed are the wide page's. |
| 148 | 37 | `private GridPane table(VaultView v, boolean owed)` | The table: a row a money and a total row. |
| 186 | 4 | `private static String capital(String name)` |  |
| 192 | 4 | `static String signedPct(double move)` | A move against the US$ as a signed per cent to a place, with a true minus: "−0.9%", "+0.4%", "0.0%". |
| 201 | 8 | `private String revaluation(VaultView v)` | The month's cross revaluation under the table, as TradeScreen.moved() words it: what the vault gained or lost because the eight moved against each other, and the money that moved it most; null in a month nothing moved... |
| 211 | 48 | `private Node years()` | Under the fold: the seven against the US$, and the eight's policy rates. |
| 265 | 4 | `private static List<TimeChart> chartsOf(VBox box)` | The charts the box's latest draw put in it. |
| 271 | 13 | `private TimeChart chart(String title, String unit, List<TimeChart.Line> lines, ChartModel window, Set<String> hidden, TimeChart...` | A chart of the fold, `width` wide: kept (KP6) - made once in its scope, told the month's lines each draw. |
| 285 | 4 | `private static boolean anyNumber(double[] series)` |  |
| 290 | 4 | `private static double firstPositive(double[] series)` |  |

