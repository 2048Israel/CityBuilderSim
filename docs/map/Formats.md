# Formats.java - 391 lines · 43 methods · 8 constants · model

`ham/citybuildersim/Formats.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The formats the game's figures are written in, without the toolkit: money,
> a percentage, a count with its unit, an axis's tick, a factor.
> 
> Sector.operations() hands the screens lines of text, and a sector class
> must not import JavaFX to write them, so what both sides print is kept here
> and ui.Money, the screens' names for it, calls this. MoneyText applies
> the city's money precision and sign when the figure is drawn or read.

**Uses:** [Currency](Currency.md) (20), [MoneyText](MoneyText.md) (11), [Good](Good.md) (1)

**Used by (115):** [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BankScreen](BankScreen.md), [BankSheetFlow](BankSheetFlow.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowScreen](BorrowScreen.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServices](BusinessServices.md), [CarCheck](CarCheck.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ChainPane](ChainPane.md), [ChainView](ChainView.md), [CityNeeds](CityNeeds.md), [CoalMining](CoalMining.md), [Construction](Construction.md), [ConstructionScreen](ConstructionScreen.md), [CopperMining](CopperMining.md), [CopperRefining](CopperRefining.md), [CurrencyCheck](CurrencyCheck.md), [DecisionLog](DecisionLog.md), [EconomyManager](EconomyManager.md), [EconomyPage](EconomyPage.md), [ExtractionSector](ExtractionSector.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinanceSheets](FinanceSheets.md), [FinancesScreen](FinancesScreen.md), [FirstHourCheck](FirstHourCheck.md), [FittingCheck](FittingCheck.md), [FloorView](FloorView.md), [FoodProcessing](FoodProcessing.md), [FoodProcessingCheck](FoodProcessingCheck.md), [Forestry](Forestry.md), [FormatsCheck](FormatsCheck.md), [Founding](Founding.md), [Freight](Freight.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [FundScreen](FundScreen.md), [Game](Game.md), [HeavyIndustry](HeavyIndustry.md), [HistoryScreen](HistoryScreen.md), [Inbox](Inbox.md), [IndustryView](IndustryView.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandClassView](LandClassView.md), [LandMap](LandMap.md), [LandScreen](LandScreen.md), [LuxuryRetail](LuxuryRetail.md), [Manufacturing](Manufacturing.md), [MapWaitCheck](MapWaitCheck.md), [MaterialsCheck](MaterialsCheck.md), [Money](Money.md), [MoneyBench](MoneyBench.md), [MoneySignCheck](MoneySignCheck.md), [MoneyText](MoneyText.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NationsMap](NationsMap.md), [Oil](Oil.md), [OilView](OilView.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PromisesFlow](PromisesFlow.md), [Quarrying](Quarrying.md), [RankingsScreen](RankingsScreen.md), [RealEstate](RealEstate.md), [RefineryView](RefineryView.md), [Refining](Refining.md), [ReformDials](ReformDials.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [SankeyPane](SankeyPane.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorFlow](SectorFlow.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatements](SectorStatements.md), [SectorsView](SectorsView.md), [ServicesScreen](ServicesScreen.md), [Statement](Statement.md), [StatementView](StatementView.md), [SulphideLeachCheck](SulphideLeachCheck.md), [TimeChart](TimeChart.md), [TradeCostCheck](TradeCostCheck.md), [TradeRiver](TradeRiver.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WellCheck](WellCheck.md), [YearBook](YearBook.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 25 | THE FIGURES READ ONE WAY (UX8) |
| 183 | · in a city's own money, for what is kept |
| 334 | · readable percentages and changes (SX1) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 75 | `Formats.Unit.ONE` |  |
| 75 | `Formats.Unit.THOUSAND` |  |
| 75 | `Formats.Unit.MILLION` |  |
| 76 | `Formats.Unit.BILLION` |  |
| 76 | `Formats.Unit.TRILLION` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `Formats.INSTANCE` | `new Formats()` |  |
| 20 | `Formats.LARGE_PERCENT` | `10` | Past this absolute proportion (1,000%), show a multiple or a compound yearly change (SX1). |
| 59 | `Formats.WHOLE_UNTIL` | `10_000` | The whole dollars a figure in text is written with before it takes a unit: under ten thousand, "$8,736" is as short as "$8.74k" and says more. |
| 62 | `Formats.CENTS_UNTIL` | `WHOLE_UNTIL` | A price under this many dollars is written to the cent, which tells two bids or two goods apart ("$100.04", "$100.05"); from here to PRICE_WHOLE_UNTIL it is written to the dollar. |
| 65 | `Formats.PRICE_WHOLE_UNTIL` | `1_000_000` | A price takes a unit from this many dollars and never under it: one share, bond, unit or building is sold for "$10,001" or "$10,049", and "$10.0k" would be both. |
| 68 | `Formats.HALF_A_CENT` | `.005` | Half a cent in dollars, for comparisons or displays that round to cents. |
| 71 | `Formats.COLUMN_MOST` | `100_000` | The most of its unit a column's largest figure may be, so that it and its tenth fit eight characters: "99,999.9". |
| 305 | `Formats.WHOLE_DOLLARS_MOST` | `0x1p53` | The most dollars cash() prints whole (0.7.54): 2^53, about nine quadrillion, the last whole number a double holds exactly. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final NumberFormat whole` |  |
| 79 | `public final double size` | Its size, its letter after a figure ("k"), and its word in a header ("thousands", nothing for the dollar itself). |
| 80 | `public final String letter, words` |  |
| 296 | `private static volatile Figures figures` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 15 | 377 | **type** `public final class Formats` | The formats the game's figures are written in, without the toolkit: money, a percentage, a count with its unit, an axis's tick, a factor. |
| 23 | 1 | `private Formats()` |  |

### THE FIGURES READ ONE WAY (UX8) (lines 25-182)

| line | len | member | says |
|---:|---:|---|---|
| 74 | 48 | **type** `public enum Unit` | A unit a figure of money is read in, the trillion the largest: a figure past it is still in trillions. |
| 82 | 1 | `Unit(double size, String letter, String words)` _(in Formats.Unit)_ |  |
| 85 | 6 | `public static Unit of(double size)` _(in Formats.Unit)_ | The unit a figure of this size is written in, the dollar until WHOLE_UNTIL. |
| 93 | 6 | `public static Unit ofColumn(double...dollars)` _(in Formats.Unit)_ | The one unit of a column whose largest figure is this many dollars: the smallest that keeps it under COLUMN_MOST. |
| 101 | 5 | `public static Unit ofRows(double...thousands)` _(in Formats.Unit)_ | ...whose rows are these, in thousands as the model counts. |
| 108 | 1 | `public String header()` _(in Formats.Unit)_ | A column's header in the city's money: "$", "$ millions". |
| 111 | 1 | `public String header(String mark)` _(in Formats.Unit)_ | ...in a money with another mark: "US$ millions". |
| 117 | 1 | `public String rounded()` _(in Formats.Unit)_ | What a table with a sum in it says once, at its head: "in $ millions, rounded". |
| 120 | 1 | `public String roundedHeader()` _(in Formats.Unit)_ | ...as a column's head: "$ millions, rounded". |
| 124 | 4 | `private static double threeFigures(double a)` | A positive number to three significant figures. |
| 130 | 7 | `private static String three(double v)` | One to three digits and their decimals to three figures: "948", "98.4", "1.02", and "2.0" where the third says nothing. |
| 139 | 5 | `public static String figure(double size)` | How big a number is, in text and with no sign of any kind: "412", "8,736", "98.4k", "1.02T", "1,320T". |
| 146 | 9 | `public static String priceFigure(double dollars)` | A price's figure, with no sign: figure() from PRICE_WHOLE_UNTIL, under it the dollars ("10,049"), under CENTS_UNTIL the cents ("41.20", "297.45"), and under one dollar three figures, down to the cent at least ("0.75",... |
| 157 | 1 | `static boolean says(String figure)` | Whether a figure as written says more than nothing. |
| 160 | 1 | `public String sum(double thousands)` | A sum of money, in thousands as the model counts: "$412", "$8,736", "−$98.4k", "$1.02T"; "—" for one that is not a number. |
| 163 | 3 | `public String dollars(double dollars)` | ...of a figure that is in dollars already. |
| 172 | 1 | `public String amount(double thousands)` | A price, in thousands: a sum()'s shape from PRICE_WHOLE_UNTIL, under it every dollar, "$10,049", its cents under CENTS_UNTIL, "$41.20", and its three figures under a dollar, "$0.0238" (a pump price of 1900). |
| 175 | 1 | `public String reported(double thousands)` | An amount in prose, in the same shape as a sum. |
| 178 | 1 | `public String paid(double thousands, long n)` | What this many of a thing cost, in thousands: one's is its price, several's a total. |
| 181 | 1 | `public String usd(double thousands)` | A sum in the world's money: "US$12.1M", "−US$5.0M" (Currency.marked()). |

### in a city's own money, for what is kept (lines 183-333)

| line | len | member | says |
|---:|---:|---|---|
| 189 | 3 | `public String sum(double thousands, Currency own)` | sum() in this money. |
| 194 | 3 | `public String amount(double thousands, Currency own)` | amount() in this money. |
| 199 | 3 | `public String reported(double thousands, Currency own)` | reported() in this money. |
| 204 | 1 | `public String paid(double thousands, long n, Currency own)` | paid() in this money. |
| 207 | 3 | `public String usdPrice(double thousands, Currency own)` | A price in the world's money as a city of this money writes it: "US$948,454". |
| 212 | 3 | `public String usd(double thousands, Currency own)` | usd() as a city of this money writes it: the mark takes the place of the city's sign. |
| 222 | 3 | `public static String cell(double thousands, Unit u)` | A column's figure in the column's unit, with no sign of a money (its header has it): "16,765.3", "−52.0", "94,855" in the dollar itself. |
| 231 | 3 | `public static String tick(double size, double step, double top)` | A gridline's figure, with no sign: in the unit `top`, the axis's largest tick, is written in, to the places the step between two gridlines needs and no more - "0", "0.5T", "1T"; "15k"; "1.24". |
| 236 | 3 | `public static String factor(double ratio)` | A factor to three significant figures: "×0.0004", "×0.025", "×1.25", "×36.5", "×341k"; "—" for one that is not a number. |
| 241 | 3 | `public static String times(double ratio)` | ...as a sentence that says how many times reads it: "1.25×", "341k×". |
| 245 | 8 | `private static String ratio(double ratio)` |  |
| 263 | 17 | `public String read(String sentence)` | A sentence the model wrote, as a page prints it: each figure of the city's money in it of CENTS_UNTIL dollars or more rewritten as sum() writes it, and a minus the model put after the sign moved before it. |
| 282 | 12 | `private static java.util.regex.Pattern money(Currency w)` | read()'s pattern of a figure of this money, kept for the last sign it was asked for: the minus before, the minus after, the number, its letter. |
| 295 | 1 | **type** `private record Figures(String of, java.util.regex.Pattern pattern)` |  |
| 314 | 1 | `public String cash(double thousands)` | A field in thousands, every dollar of it and its cents under a million: "$502,055.54". |
| 316 | 3 | `public String cash(double thousands, Currency own)` |  |
| 328 | 1 | `public String rate(double rate)` | An exchange rate - local money per US dollar, a ratio and not money, so it is never read as thousands - written as every screen writes one (Money.fxRate() is this since 0.7.26, so the land office's receipt, written in... |
| 330 | 3 | `public String pct(double share)` |  |

### readable percentages and changes (SX1) (lines 334-391)

| line | len | member | says |
|---:|---:|---|---|
| 337 | 4 | `public String percentage(double share, String pattern)` | A proportion, with the caller's ordinary precision; large ratios are multiples of the base. |
| 348 | 10 | `public String change(double gain, int months, String pattern)` | A relative change: a multiple includes the starting value (a 1,100% gain is ×12). |
| 360 | 13 | `private String multiple(double ratio)` | A dimensionless multiple with three significant figures and a named scale, never a wall of digits. |
| 374 | 4 | `public String count(double n)` |  |
| 380 | 5 | `public String units(double n, Good g)` | "1,200 tonnes", "1 unit". |
| 387 | 4 | `public static String plural(String unit)` | "tonnes", "units" - and "kg", which is its own plural (0.7.20). |

