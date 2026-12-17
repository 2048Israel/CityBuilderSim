# VaultTable.java - 309 lines · 17 methods · 5 constants · interface

`ham/citybuildersim/ui/VaultTable.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The vault in eight moneys and gold (WN6, GD2; docs/studies/spec-nations.md 8, board 3): the first card of Trade &gt; The reserves where the vault holds, or can hold,
> more than the dollar - a table of the eight and gold (what it holds of each in the money's own mark, gold's in ounces, what that is worth in US$, its share, how it moved against
> the US$ this month, its central bank's policy rate and, where anything is owed in it, what the city owes), the total, the month's revaluation across the
> moneys in words, and under a fold the seven against the US$ and the eight's policy rates over the years. Every figure is VaultView's.
> <p>
> WHY. The reserves page said the sum, the sum's revaluation by the rate and the biggest cross mover, and a line of what was held; the vault keeps a
> balance in each of the eight (ForeignAccounts, THE VAULT IN EIGHT) and the page showed none of them in a place a player could read across. The card's
> charts are History's series (the rates are HistorySave's fx&lt;code&gt;, the policy rates policy&lt;code&gt;), drawn in TimeChart as the currency page's are.

**Uses:** [Palette](Palette.md) (48), [Kept](Kept.md) (14), [VaultView](VaultView.md) (13), [TimeChart](TimeChart.md) (13), [TradeScreen](TradeScreen.md) (9), [ForeignAccounts](ForeignAccounts.md) (7), [HistorySave](HistorySave.md) (6), [ChartModel](ChartModel.md) (4), [Money](Money.md) (3), [WorldMoneys](WorldMoneys.md) (3), [UserInterface](UserInterface.md) (2), [Icons](Icons.md) (2), [Pieces](Pieces.md) (2), [Game](Game.md) (1), [PanelPieces](PanelPieces.md) (1), [Formats](Formats.md) (1), [MoneyReform](MoneyReform.md) (1), [HistoryScreen](HistoryScreen.md) (1)

**Used by (1):** [TradeScreen](TradeScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `VaultTable.CHART_HEIGHT` | `200` | The plot's height in the two charts, pixels. |
| 65 | `VaultTable.EIGHT_INFO` | `"USD, EUR, JPY, GBP, CNY, CAD, AUD and CHF earn their policy rates.Exchange r...` |  |
| 67 | `VaultTable.YEARS_INFO` | `"Each index starts at 100.A rise means the currency strengthened against the ...` |  |
| 94 | `VaultTable.WIDE_LINE` | `"Monthly changes, policy rates, debt by currency and charts"` | What the panel's card sends to the wide page's, whose fold of the eight over the years the press opens. |
| 267 | `VaultTable.CHARTS` | `"vault.charts"` | The key in the fold's box's properties for the charts its latest draw put in it (years()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private final UserInterface ui` |  |
| 46 | `private final TradeScreen trade` |  |
| 49 | `private final ChartModel rateWindow` | The two charts' windows and hidden lines, kept across the month's redraw. |
| 50 | `private final Set<String> rateHidden` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 40 | 270 | **type** `final class VaultTable` | The vault in eight moneys and gold (WN6, GD2; docs/studies/spec-nations.md 8, board 3): the first card of Trade &gt; The reserves where the vault holds, or can hold, more than the dollar - a table of the eight and gol... |
| 52 | 4 | `VaultTable(UserInterface ui, TradeScreen trade)` |  |
| 58 | 4 | `void leaveCity()` | Another city opened (TradeScreen.leaveCity()): the two charts are back on their range. |
| 63 | 1 | `private Game game()` |  |
| 70 | 6 | `boolean applies()` | Whether the vault holds, or can hold, more than the dollar: a rate for another money, or a balance in one. |
| 78 | 14 | `VBox eightCard()` | IN THE VAULT, IN EIGHT MONEYS AND GOLD; null where only the dollar can be held. |
| 100 | 21 | `private VBox panelCard(VaultView v)` | The card in the panel (UX12): the moneys held with their units, worth and share, and the moneys owed with none of them held; the month's move, the rates and what is owed in those held are the wide page's, where anythi... |
| 123 | 28 | `private static GridPane heldTable(VaultView v, List<VaultView.Row> held)` | The panel's table: a row a money held, and the total where there are two. |
| 153 | 37 | `private GridPane table(VaultView v, boolean owed)` | The table: a row a money and a total row. |
| 191 | 4 | `private static String capital(String name)` |  |
| 197 | 4 | `static String signedPct(double move)` | A move against the US$ as a signed per cent to a place, with a true minus: "−0.9%", "+0.4%", "0.0%". |
| 206 | 7 | `private String revaluation(VaultView v)` | The month's cross revaluation under the table, as TradeScreen.moved() words it: what the vault gained or lost because the eight moved against each other, and the money that moved it most; null in a month nothing moved... |
| 215 | 50 | `private Node years()` | Under the fold: the seven against the US$, and the eight's policy rates. |
| 271 | 4 | `private static List<TimeChart> chartsOf(VBox box)` | The charts the box's latest draw put in it. |
| 277 | 14 | `private TimeChart chart(String title, String unit, List<TimeChart.Line> lines, ChartModel window, Set<String> hidden, TimeChart...` | A chart of the fold, `width` wide: kept (KP6) - made once in its scope, told the month's lines each draw. |
| 293 | 6 | `private static double[] scaled(double[] series, double factor)` | A history series of founding units, in today's: every point times `factor` (NaN stays NaN). |
| 300 | 4 | `private static boolean anyNumber(double[] series)` |  |
| 305 | 4 | `private static double firstPositive(double[] series)` |  |

