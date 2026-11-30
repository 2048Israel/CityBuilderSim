# Formats.java - 353 lines · 32 methods · 6 constants · model

`ham/citybuildersim/Formats.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The formats the game's figures are written in, without the toolkit: money,
> a percentage, a count with its unit, an axis's tick, a factor.
> 
> Sector.operations() hands the screens lines of text, and a sector class
> must not import JavaFX to write them, so what both sides print is kept here
> and ui.Money, the screens' names for it, calls this (UX8; until then it
> held shapes of its own, and five more classes theirs).

**Uses:** [Currency](Currency.md) (9), [Good](Good.md) (1)

**Used by (79):** [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [Automotive](Automotive.md), [BankScreen](BankScreen.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServices](BusinessServices.md), [CarCheck](CarCheck.md), [CentralBankScreen](CentralBankScreen.md), [CityNeeds](CityNeeds.md), [CoalMining](CoalMining.md), [Construction](Construction.md), [CopperMining](CopperMining.md), [CopperRefining](CopperRefining.md), [CurrencyCheck](CurrencyCheck.md), [DecisionLog](DecisionLog.md), [ExtractionSector](ExtractionSector.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesScreen](FinancesScreen.md), [FloorView](FloorView.md), [FoodProcessing](FoodProcessing.md), [FoodProcessingCheck](FoodProcessingCheck.md), [Forestry](Forestry.md), [FormatsCheck](FormatsCheck.md), [Founding](Founding.md), [Freight](Freight.md), [FundScreen](FundScreen.md), [Game](Game.md), [GovernmentScreen](GovernmentScreen.md), [HeavyIndustry](HeavyIndustry.md), [HistoryScreen](HistoryScreen.md), [Inbox](Inbox.md), [IndustryView](IndustryView.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandCheck](LandCheck.md), [LandClassView](LandClassView.md), [LandMap](LandMap.md), [LandScreen](LandScreen.md), [LuxuryRetail](LuxuryRetail.md), [Manufacturing](Manufacturing.md), [Money](Money.md), [MoneySignCheck](MoneySignCheck.md), [Mortgage](Mortgage.md), [MortgageCheck](MortgageCheck.md), [NationsMap](NationsMap.md), [Oil](Oil.md), [OilView](OilView.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [Quarrying](Quarrying.md), [RankingsScreen](RankingsScreen.md), [RealEstate](RealEstate.md), [RefineryView](RefineryView.md), [Refining](Refining.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorScreen](SectorScreen.md), [SectorStatements](SectorStatements.md), [ServicesScreen](ServicesScreen.md), [Statement](Statement.md), [StatementView](StatementView.md), [SulphideLeachCheck](SulphideLeachCheck.md), [TradeCostCheck](TradeCostCheck.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WellCheck](WellCheck.md), [YearBook](YearBook.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 30 | THE FIGURES READ ONE WAY (UX8) |
| 296 | · readable percentages and changes (SX1) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 69 | `Formats.Unit.ONE` |  |
| 69 | `Formats.Unit.THOUSAND` |  |
| 69 | `Formats.Unit.MILLION` |  |
| 70 | `Formats.Unit.BILLION` |  |
| 70 | `Formats.Unit.TRILLION` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `Formats.INSTANCE` | `new Formats()` |  |
| 20 | `Formats.LARGE_PERCENT` | `10` | Past this absolute proportion (1,000%), show a multiple or a compound yearly change (SX1). |
| 59 | `Formats.WHOLE_UNTIL` | `10_000` | The whole dollars a figure in text is written with before it takes a unit: under ten thousand, "$8,736" is as short as "$8.74k" and says more. |
| 62 | `Formats.CENTS_UNTIL` | `100` | A price at this many dollars or more is written in whole dollars; under it, with its cents. |
| 65 | `Formats.COLUMN_MOST` | `100_000` | The most of its unit a column's largest figure may be, so that it and its tenth fit eight characters: "99,999.9". |
| 258 | `Formats.WHOLE_DOLLARS_MOST` | `0x1p53` | The most dollars cash() prints whole (0.7.54): 2^53, about nine quadrillion, the last whole number a double holds exactly. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final NumberFormat whole` |  |
| 23 | `private final NumberFormat money` |  |
| 73 | `public final double size` | Its size, its letter after a figure ("k"), and its word in a header ("thousands", nothing for the dollar itself). |
| 74 | `public final String letter, words` |  |
| 249 | `private static volatile Figures figures` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 15 | 339 | **type** `public final class Formats` | The formats the game's figures are written in, without the toolkit: money, a percentage, a count with its unit, an axis's tick, a factor. |
| 25 | 4 | `private Formats()` |  |

### THE FIGURES READ ONE WAY (UX8) (lines 30-295)

| line | len | member | says |
|---:|---:|---|---|
| 68 | 32 | **type** `public enum Unit` | A unit a figure of money is read in, the trillion the largest: a figure past it is still in trillions. |
| 76 | 1 | `Unit(double size, String letter, String words)` _(in Formats.Unit)_ |  |
| 79 | 6 | `public static Unit of(double size)` _(in Formats.Unit)_ | The unit a figure of this size is written in, the dollar until WHOLE_UNTIL. |
| 87 | 6 | `public static Unit ofColumn(double...dollars)` _(in Formats.Unit)_ | The one unit of a column whose largest figure is this many dollars: the smallest that keeps it under COLUMN_MOST. |
| 95 | 1 | `public String header()` _(in Formats.Unit)_ | A column's header in the city's money: "$", "$ millions". |
| 98 | 1 | `public String header(String mark)` _(in Formats.Unit)_ | ...in a money with another mark: "US$ millions". |
| 102 | 4 | `private static double threeFigures(double a)` | A positive number to three significant figures. |
| 108 | 7 | `private static String three(double v)` | One to three digits and their decimals to three figures: "948", "98.4", "1.02", and "2.0" where the third says nothing. |
| 117 | 5 | `public static String figure(double size)` | How big a number is, in text and with no sign of any kind: "412", "8,736", "98.4k", "1.02T", "1,320T". |
| 124 | 8 | `public static String priceFigure(double dollars)` | A price's figure, with no sign: figure() from CENTS_UNTIL, under it the cents ("41.20"), and under one dollar three figures, down to the cent at least ("0.75", "0.0238"). |
| 134 | 1 | `private static boolean says(String figure)` | Whether a figure as written says more than nothing. |
| 137 | 3 | `private static String signed(double value, String figure)` | A figure with the city's sign around it and a minus before both, for one under nothing; a figure that reads nothing has no minus. |
| 142 | 1 | `public String sum(double thousands)` | A sum of money, in thousands as the model counts: "$412", "$8,736", "−$98.4k", "$1.02T"; "—" for one that is not a number. |
| 145 | 3 | `public String dollars(double dollars)` | ...of a figure that is in dollars already. |
| 155 | 3 | `public String amount(double thousands)` | A price, in thousands: a sum()'s shape whose cents are read under a hundred dollars, "$41.20", and whose three figures are read under one, "$0.0238" (a pump price of 1900). |
| 160 | 3 | `public String usd(double thousands)` | A sum in the world's money: "US$12.1M", "−US$5.0M" (Currency.marked()). |
| 165 | 5 | `public static String cell(double thousands, Unit u)` | A column's figure in the column's unit, with no sign of a money (its header has it): "16,765.3", "−52.0", "94,855" in the dollar itself. |
| 176 | 10 | `public static String tick(double size, double step, double top)` | A gridline's figure, with no sign: in the unit `top`, the axis's largest tick, is written in, to the places the step between two gridlines needs and no more - "0", "0.5T", "1T"; "15k"; "1.24". |
| 188 | 3 | `public static String factor(double ratio)` | A factor to three significant figures: "×0.025", "×1.25", "×36.5", "×341k"; "—" for one that is not a number. |
| 193 | 3 | `public static String times(double ratio)` | ...as a sentence that says how many times reads it: "1.25×", "341k×". |
| 197 | 7 | `private static String ratio(double ratio)` |  |
| 217 | 16 | `public String read(String sentence)` | A sentence the model wrote, as a page prints it: each figure of the city's money in it of CENTS_UNTIL dollars or more rewritten as sum() writes it, and a minus the model put after the sign moved before it. |
| 235 | 12 | `private static java.util.regex.Pattern money(Currency w)` | read()'s pattern of a figure of this money, kept for the last sign it was asked for: the minus before, the minus after, the number, its letter. |
| 248 | 1 | **type** `private record Figures(String of, java.util.regex.Pattern pattern)` |  |
| 267 | 7 | `public String cash(double thousands)` | A field in thousands, every dollar of it and its cents under a million: "$502,055.54". |
| 283 | 8 | `public String rate(double rate)` | An exchange rate - local money per US dollar, a ratio and not money, so it is never read as thousands - written as every screen writes one (Money.fxRate() is this since 0.7.26, so the land office's receipt, written in... |
| 292 | 3 | `public String pct(double share)` |  |

### readable percentages and changes (SX1) (lines 296-353)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 4 | `public String percentage(double share, String pattern)` | A proportion, with the caller's ordinary precision; large ratios are multiples of the base. |
| 310 | 10 | `public String change(double gain, int months, String pattern)` | A relative change: a multiple includes the starting value (a 1,100% gain is ×12). |
| 322 | 13 | `private String multiple(double ratio)` | A dimensionless multiple with three significant figures and a named scale, never a wall of digits. |
| 336 | 4 | `public String count(double n)` |  |
| 342 | 5 | `public String units(double n, Good g)` | "1,200 tonnes", "1 unit". |
| 349 | 4 | `public static String plural(String unit)` | "tonnes", "units" - and "kg", which is its own plural (0.7.20). |

