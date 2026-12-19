# EconomyPage.java - 374 lines · 15 methods · 12 constants · interface

`ham/citybuildersim/ui/EconomyPage.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Sectors' first chip, THE ECONOMY (UX20, mockup 12; it was Government's Output page, 0.7.31): what the city makes and who buys it,
> beside the list's who makes it. The year's output on top with the month, the real growth and the trend beside it; the two things the
> figures say, as alarms (construction's share of the month, the trade deficit the builders' materials make); the month as one bar with
> GDP as the tick and four tiles under it, each with its parts; the imports by who buys them; and the rolling year, the chart
> Government's Output drew (TimeChart over HistoryScreen.gdpStack, moved as it stood), wide - in the panel a line with the doors
> "Open wide" and "History".
> 
> <p>WHY HERE. Only one of the four parts, the government's, is the government's: the rest is what the shops sell, what the builders
> put up and what is bought abroad, which is the sectors' business. Government keeps the tax take against GDP (its own pages). Every
> figure is a getter of {@link NationalAccounts} (or the year book's real growth the header's tile reads), formatted, the
> imports' total too (getTotalImports(), the three lines the rows draw).
> 
> <p>Drawn by SectorScreen in two forms from the same sections - the panel's column, and the wide page under its frame - each node
> through Kept, so the clock's redraw hands back last month's nodes.

**Uses:** [Palette](Palette.md) (46), [Kept](Kept.md) (45), [GovernmentScreen](GovernmentScreen.md) (39), [Pieces](Pieces.md) (22), [PanelPieces](PanelPieces.md) (20), [Icons](Icons.md) (15), [NationalAccounts](NationalAccounts.md) (10), [HistoryScreen](HistoryScreen.md) (9), [SectorScreen](SectorScreen.md) (5), [Formats](Formats.md) (4), [TimeChart](TimeChart.md) (4), [YearBook](YearBook.md) (1), [Money](Money.md) (1), [Sectors](Sectors.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (2):** [BooksBench](BooksBench.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 93 | THE TWO FORMS |
| 134 | THE YEAR'S OUTPUT, ON TOP |
| 214 | WHAT THE FIGURES SAY, AS ALARMS |
| 242 | THE MONTH, AS ONE BAR, AND FOUR TILES |
| 311 | WHO BUYS ABROAD |
| 340 | THE ROLLING YEAR |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `EconomyPage.CONSTRUCTION_HEAVY` | `.5` | The share of a month's output that is construction put up, from which the page says the town is mostly building (mockup 12: three quarters of the month). |
| 38 | `EconomyPage.FRAME_CHROME` | `112` | How much of the stage the fixed frame takes above the wide page's scroller - its head and its row of chips, and their gaps - until the frame is laid out and its own height is read. |
| 41 | `EconomyPage.HERO_FIGURES_PANEL` | `220, HERO_FIGURES_WIDE = 560` | How wide the hero's four small figures are beside the year: the panel's two and two, and the wide page's four across. |
| 44 | `EconomyPage.CHART_WIDE` | `880` | The wide chart's width, as Government's Output drew it (the panel draws no chart: its line opens this page wide). |
| 47 | `EconomyPage.ECONOMY_INFO` | `"What the city makes and who buys it: this month's output as the four things ...` | The page's (i). |
| 53 | `EconomyPage.LAYERS_INFO` | `"What GDP is made of over the years, as City History draws it in layers: " + ...` | The layers caption's (i). |
| 59 | `EconomyPage.STOCK_INFO` | `"Stock built up is output that has been made and not yet sold, so it counts "...` | P34: stock built up. |
| 63 | `EconomyPage.GOVERNMENT_INFO` | `"Services with no market price, valued at cost: the utilities' staff, " + "ca...` | P35, rewritten (B5): what G is, as the model counts it. |
| 68 | `EconomyPage.TRADE_INFO` | `"What was sold abroad against what was bought: exports are every sector's; im...` | Net exports: the sum behind the tile (the three imports' lines are the model's, their total is not). |
| 73 | `EconomyPage.YEAR_INFO` | `"Output over the last twelve months against the twelve before, before prices."` | GDV2, on the nominal growth over a year. |
| 76 | `EconomyPage.YOY_INFO` | `"This month's output against the same month a year ago, in today's money - " ...` | P36's point, on the month a year ago: nominal, where the header's tile is real. |
| 81 | `EconomyPage.BUILDING_WHY` | `"construction counts in the month it is put up, so a town still building show...` | Why construction is most of the month, under its alarm. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `private final SectorScreen s` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 343 | **type** `final class EconomyPage` | Sectors' first chip, THE ECONOMY (UX20, mockup 12; it was Government's Output page, 0.7.31): what the city makes and who buys it, beside the list's who makes it. |
| 85 | 3 | `EconomyPage(SectorScreen s)` |  |
| 89 | 3 | `private NationalAccounts accounts()` |  |

### THE TWO FORMS (lines 93-133)

| line | len | member | says |
|---:|---:|---|---|
| 98 | 12 | `void panel()` | The page in the panel (UX10): the row of chips under the frame's path line, and the sections in the scroller. |
| 112 | 11 | `void wide()` | The page wide, over the map: Sectors' head and row of chips fixed, the sections in the scroller under them. |
| 125 | 8 | `private void sections(VBox page, NationalAccounts na, boolean narrow)` | The sections, top to bottom, the same in both forms but where a form needs its own (the hero's and the tiles' shape, the chart). |

### THE YEAR'S OUTPUT, ON TOP (lines 134-213)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 6 | `static String realGrowthWords(int recorded, double grew)` | The header GDP tile's real growth, in its words (UserInterface's tile), without its verdict colour - that is the tile's. |
| 147 | 52 | `Region hero(NationalAccounts na, boolean narrow)` | WHAT THE CITY MAKES: the year at the left, with the output a person, the real growth, the trend and the year on the year before beside it. |
| 201 | 12 | `private static VBox cell(String label, String value, String tone, String note, String info)` | One of the hero's small figures: its caption (with an (i) when it has one), the figure, and a note under it. |

### WHAT THE FIGURES SAY, AS ALARMS (lines 214-241)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 22 | `VBox alarms(NationalAccounts na)` | Construction's share of the month and the trade deficit, each with the door that mends it; one line when neither is out of line. |

### THE MONTH, AS ONE BAR, AND FOUR TILES (lines 242-310)

| line | len | member | says |
|---:|---:|---|---|
| 247 | 9 | **type** `record OutputBar(String[] names, double[] values, String[] colours, double adds, double less, double gdp)` | The month's output as one bar: its four parts, what the parts that add come to, what the ones below nothing take off, and GDP, which is the one less the other. |
| 248 | 7 | `static OutputBar of(NationalAccounts na)` _(in EconomyPage.OutputBar)_ |  |
| 263 | 22 | `VBox month(NationalAccounts na)` | A STACKED BAR, NOT A RING, and the reason is arithmetic rather than taste: net exports can be negative, and a ring cannot draw a wedge that subtracts. |
| 287 | 23 | `Region tiles(NationalAccounts na, boolean narrow)` | The four tiles, each with its parts: two and two in the panel, in one row wide. |

### WHO BUYS ABROAD (lines 311-339)

| line | len | member | says |
|---:|---:|---|---|
| 316 | 23 | `VBox imports(NationalAccounts na)` | The imports by who buys them, a row each, the biggest first; the goods in the name, since ScaleRow's tag sits after the bar and a full bar ran under it. |

### THE ROLLING YEAR (lines 340-374)

| line | len | member | says |
|---:|---:|---|---|
| 345 | 5 | `VBox yearLine()` | The panel's line for the chart: what it is, "Open wide", and the door to History's. |
| 352 | 22 | `VBox yearChart()` | The chart wide, as Government's Output drew it: History's layers over a rolling year in founding money, the line real GDP, and the layers' key. |

