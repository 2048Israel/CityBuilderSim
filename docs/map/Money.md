# Money.java - 364 lines · 39 methods · 2 constants · interface

`ham/citybuildersim/ui/Money.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Every figure the interface prints as money, in one place.
> 
> These were instance methods of UserInterface that read nothing but their
> arguments and one number formatter; they are static here so that every
> screen - the shell and the screen classes split out of it - can call
> money(x) as it always did, through an import static, without holding a
> reference to the window. The model counts in THOUSANDS; toDollars() is the
> one conversion and everything else calls it.

**Uses:** [Formats](Formats.md) (9), [Currency](Currency.md) (4), [Denomination](Denomination.md) (3), [MoneyText](MoneyText.md) (2), [PriceLevel](PriceLevel.md) (1), [LandManager](LandManager.md) (1), [Alerts](Alerts.md) (1)

**Used by (79):** [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [BorrowTicket](BorrowTicket.md), [BottomConsole](BottomConsole.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [CentralDials](CentralDials.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [CreditRulesPane](CreditRulesPane.md), [DemoEndScreen](DemoEndScreen.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EconomyPage](EconomyPage.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FoundingMoney](FoundingMoney.md), [FundScreen](FundScreen.md), [FundingBench](FundingBench.md), [GovernmentScreen](GovernmentScreen.md), [HistoryScreen](HistoryScreen.md), [HoldingsRulesPane](HoldingsRulesPane.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapLenses](MapLenses.md), [MapView](MapView.md), [MapWaitCheck](MapWaitCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NewUnitCheck](NewUnitCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PriceLevelCheck](PriceLevelCheck.md), [Rankings](Rankings.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ResearchScreen](ResearchScreen.md), [RunWorksCheck](RunWorksCheck.md), [SankeyPane](SankeyPane.md), [SchoolingProbe](SchoolingProbe.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [StatementView](StatementView.md), [SummaryScreen](SummaryScreen.md), [TradeBandCheck](TradeBandCheck.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [WorldData](WorldData.md), [WorldDataCheck](WorldDataCheck.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 22 | THE ONE PLACE MODEL MONEY BECOMES A STRING. |
| 55 | NO NEGATIVE ZERO (0.7.20). |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 49 | `Money.formatter` | `withoutNegativeZero(NumberFormat.getNumberInstance(Locale.CANADA))` | Thousands separators, Canadian style; every figure below goes through it. |
| 182 | `Money.NOTHING` | `.5 * PriceLevel.FACTOR` | A money figure under this either way, thousands, is too small for a line or a word of its own on a screen: half a thousand of today's (2025's) dollars, priced at the founding's level (times PriceLevel.FACTOR, as every... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 185 | `private static volatile Denomination denomination` | The denomination of the city bound to the window, read live after a reform. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 20 | 345 | **type** `public final class Money` | Every figure the interface prints as money, in one place. |

### THE ONE PLACE MODEL MONEY BECOMES A STRING. (lines 22-54)

| line | len | member | says |
|---:|---:|---|---|
| 50 | 4 | `static { ... }` |  |

### NO NEGATIVE ZERO (0.7.20). (lines 55-364)

| line | len | member | says |
|---:|---:|---|---|
| 69 | 11 | `private static NumberFormat withoutNegativeZero(NumberFormat base)` | The same format, except that a negative which rounds to nothing prints with no sign. |
| 85 | 5 | `public static double unsigned0(double value, int decimals)` | A value for String.format at `decimals` places, with a negative that rounds to nothing there - and -0.0 itself - made a plain zero. |
| 91 | 1 | `public static String pct2(double rate)` |  |
| 104 | 1 | `public static String ratePerYear(double rate)` | A yearly rate: "2.37% a year", "0.008% a year". |
| 107 | 5 | `public static String ratePct(double rate)` | ...without its unit, for a column headed "a year": "2.37%". |
| 114 | 3 | `public static String share1(double share)` | A share or a ratio that is not a yearly rate, to one place, grouped: "14.1%", "1,991.3%". |
| 119 | 5 | `public static String points(double spread)` | A spread between two rates, signed, to the rates' own two places: "+2.06 points", "−0.22 points", "0.00 points". |
| 130 | 4 | `public static String pts(double points)` | TWO DECIMALS SINCE THE LADDER. |
| 145 | 3 | `public static String people(double count)` | A headcount, as a whole number of people. |
| 150 | 1 | `public static String cash(double thousands)` | A wage or a price the model holds in thousands, in the dollars it is: unitPrice(). |
| 163 | 1 | `public static double toDollars(double thousands)` | Thousands into dollars, for the one screen that has to talk about a family. |
| 171 | 1 | `public static String tightMoney(double dollars)` | Money given in dollars, in the compact shape of a sum (Formats.dollars()). |
| 174 | 3 | `public static String money(double thousands)` | City money. |
| 179 | 1 | `public static String moneyFull(double thousands)` | ...the same since UX8: until then every digit up to a million, so one column read "$948,454" beside "$1.0M". |
| 187 | 1 | `static void use(Denomination unit)` |  |
| 190 | 4 | `static double foldAt(double foundingThousands)` | A founding-money threshold for folding optional detail, in the window's current unit. |
| 195 | 1 | `static double foldAt()` |  |
| 198 | 1 | `public static boolean nothing(double thousands)` | Whether a local amount is small enough to fold into its summary. |
| 201 | 1 | `public static boolean something(double thousands)` | Whether a local amount is large enough to give it a separate detail row. |
| 218 | 3 | `public static String marked(String prefix, String amount)` | Somebody else's money, marked as such: "US$" in place of the city's sign. |
| 223 | 1 | `public static boolean isZero(String shown)` | Whether a money figure as the screens show it is the city's zero: what money(0) writes, "$0" with the "$" before (FM1: not a test for the character). |
| 226 | 1 | `public static String write(String number)` | An already formatted number with the city's sign put around it (Currency.write()): the one door a screen's own figure takes to be money. |
| 229 | 1 | `public static String ours()` | The city's sign, for prose that names the city's money: "the $" - the one sign every page writes (UX8; until then "D$" where a foreign one was in sight, so one vault was $5.3T on a page and D$5.3T on the next). |
| 232 | 1 | `public static String sign()` | The city's bare sign, "$" unless it chose another (FM1): for a legend or a field's caption, never for a figure - write() places the sign. |
| 235 | 1 | `public static String signedTight(double thousands, boolean negate)` | signed(), and since UX8 the same: until then the one of the two that abbreviated. |
| 243 | 3 | `public static String signed(double thousands, boolean negate)` | A movement, signed - and a zero movement is written without one. |
| 248 | 3 | `public static String usd(double thousands)` | Foreign money, abbreviated. |
| 253 | 1 | `public static String usdFull(double thousands)` | ...the same since UX8, as moneyFull() is. |
| 256 | 1 | `public static String usdPrice(double thousands)` | A price in foreign money, every dollar of it under a million (Formats.PRICE_WHOLE_UNTIL): what one plot is asked for. |
| 259 | 1 | `public static String paid(double thousands, long n)` | What this many of a thing cost (Formats.paid()): one's is a price, unitPrice(); several's a total, money(). |
| 270 | 1 | `public static String unitPrice(double thousands)` | A price: what one of a thing is asked or sold for - a unit on the shelf, a wage, a share, a building - with every dollar of it under a million and its cents under ten thousand, down to anything a lopped currency has j... |
| 278 | 3 | `public static String groundPrice(double thousandsPerSqFt)` | A ground price as the player reads it since 0.7.68: a square metre (LandManager.perM2()) of what the model keeps a square foot in thousands, as unitPrice() writes it - "$20,882", "$7.53". |
| 297 | 3 | `public static String fxRate(double rate)` | An exchange rate - local dollars per US dollar, a ratio and not money, so it never goes through toDollars(). |
| 302 | 6 | `public static String shortNumber(double value)` | 12.4k rather than 12,400 - the panel is narrow and these are two to a row. |
| 318 | 7 | `public static String power(double kW)` | Power, from the model's kilowatts (0.7.28): "900 kW", "38.9 MW", "199 MW", "1.18 GW" - three figures at most, the unit scaled to fit. |
| 327 | 6 | `private static String scaled(double v)` | A figure of one to three digits before its unit: 8.1, 38.9, 199, 1.18 - its three significant figures, under 10 to two places only when they say something. |
| 343 | 5 | `public static String coverMonths(double months)` | Months of import cover in words a player can act on (Trade's since 0.7.35, every screen's since 0.7.38): "over 10 years" past ten years (a city with D$100M in the vault and D$36k a month of imports has 2,777 months, w... |
| 357 | 3 | `public static String rate1(double rate)` | A yearly rate to one place, with a true minus: "2.2%", "−0.5%". |
| 362 | 1 | `public static String trust(double credibility)` | How far the city believes the bank, a whole per cent (Expectations.getCredibility()): "82%" - floored, so a trust under CityNeeds.TRUST_RED never reads as half. |

