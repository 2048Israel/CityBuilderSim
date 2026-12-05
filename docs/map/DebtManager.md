# DebtManager.java - 4,054 lines · 329 methods · 53 constants · model

`ham/citybuildersim/DebtManager.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> The city's borrowing: every bond, note and dollar bond the treasury owes,
> the market that prices the next one, and the policy rate every price of
> money in the city is built on - the player's dial, or the rule's with the
> autopilot on (0.7.0).

**Uses:** [Debt](Debt.md) (100), [YieldCurve](YieldCurve.md) (43), [DecisionLog](DecisionLog.md) (14), [CallTree](CallTree.md) (12), [LongTermBond](LongTermBond.md) (8), [InflationLinkedBond](InflationLinkedBond.md) (8), [WorldMoneys](WorldMoneys.md) (7), [FloatingRateNote](FloatingRateNote.md) (6), [ShortTermTBill](ShortTermTBill.md) (5), [CityCalendar](CityCalendar.md) (5), [Auction](Auction.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [AuctionTally](AuctionTally.md) (4), [Ladder](Ladder.md) (4), [CentralBank](CentralBank.md) (4), [Expectations](Expectations.md) (3), [PolicyRates](PolicyRates.md) (2), [Bank](Bank.md) (2), [MediumTermBond](MediumTermBond.md) (1), [GameLog](GameLog.md) (1), [Game](Game.md) (1)

**Used by (95):** [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AuctionCheck](AuctionCheck.md), [Bank](Bank.md), [BankCheck](BankCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankStanceCheck](BankStanceCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BookDesk](BookDesk.md), [BorrowCheck](BorrowCheck.md), [BorrowScreen](BorrowScreen.md), [Borrowing](Borrowing.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankScreen](CentralBankScreen.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [CentralBankStatements](CentralBankStatements.md), [CentralDials](CentralDials.md), [CityNeeds](CityNeeds.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [Danger](Danger.md), [DataSave](DataSave.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DeskCheck](DeskCheck.md), [ER1Check](ER1Check.md), [EquityCheck](EquityCheck.md), [EstateCustody](EstateCustody.md), [ExchangeCheck](ExchangeCheck.md), [Expectations](Expectations.md), [ExpectationsCheck](ExpectationsCheck.md), [FB13Check](FB13Check.md), [FinanceFigures](FinanceFigures.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignCouponView](ForeignCouponView.md), [ForeignDebtCheck](ForeignDebtCheck.md), [FundCheck](FundCheck.md), [FundScreen](FundScreen.md), [Game](Game.md), [GapFundingCheck](GapFundingCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HousingCheck](HousingCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [MonetaryCheck](MonetaryCheck.md), [MoneyBench](MoneyBench.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NeutralRateCheck](NeutralRateCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OwnerCheck](OwnerCheck.md), [PartnersCheck](PartnersCheck.md), [PegAnchorCheck](PegAnchorCheck.md), [Pieces](Pieces.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [RateRuleCheck](RateRuleCheck.md), [ReadPathCheck](ReadPathCheck.md), [RestructureCheck](RestructureCheck.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md), [SectorScreen](SectorScreen.md), [SimulationEngine](SimulationEngine.md), [TreasuryCheck](TreasuryCheck.md), [UserInterface](UserInterface.md), [VaultView](VaultView.md), [YieldCurve](YieldCurve.md)

## Sections

| line | section |
|---:|---|
| 30 | THE POLICY RATE |
| 83 | · THE FLOOR IS REAL NOW (0.7.0), AND THE CURVE SITS ON IT (0.7.1). |
| 127 | · THE RULE SMOOTHS (ASH2, 2026-11-28) |
| 265 | · WHAT THE AUTOPILOT AIMS AT, AND THE DIAL UNDER A PEG (XR2, 2026-10-22) |
| 409 | · the rule's own neutral (ASH2-N, 2026-12-02) |
| 622 | · HOW STRICT (0.7.52) |
| 1120 | THE RATE THE FOREIGN PAPER IS VALUED AT |
| 1353 | WHAT THE WORLD CHARGES, AND WHEN IT STOPS ANSWERING |
| 2002 | · THE CITY'S BOOKS, IN TOTAL (CD3, spec-city-debt.md section 5) |
| 2108 | · WHAT THE FINANCES TAB DRAWS THE DEBT FROM (0.7.32) |
| 2436 | THE CURVE (0.7.1) |
| 2584 | · the expectations the curve is built from (CD1) |
| 2910 | · the price index, and the paths a floater and a linker are priced on (CD5) |
| 3033 | · the call (CD4, spec-city-debt.md section 6.4) |
| 3166 | · what the month's close keeps for the debt screens (CD6, spec-city-debt.md section 7) |
| 3323 | · who holds it (0.7.1) |
| 3339 | · the central bank's book, for its page (CBK1) |
| 3553 | THE RATE, TAKEN APART - for the Finances screen and nothing else. |
| 3861 | · WHAT THE AUCTION STARTS FROM, AND WHERE A SALE GOES (CD2) |
| 3892 | · FAIR AT THE SALE, FOR A FLOATER AND A LINKER (CD5, spec-city-debt.md |

## Enum constants

| line | constant | says |
|---:|---|---|
| 308 | `DebtManager.Aim.INFLATION` |  |
| 308 | `DebtManager.Aim.CURRENCY` |  |
| 308 | `DebtManager.Aim.MIX` |  |
| 308 | `DebtManager.Aim.GOLD` |  |
| 684 | `DebtManager.Strictness.VERY_LOOSE` |  |
| 685 | `DebtManager.Strictness.LOOSE` |  |
| 686 | `DebtManager.Strictness.STANDARD` |  |
| 687 | `DebtManager.Strictness.STRICT` |  |
| 688 | `DebtManager.Strictness.VERY_STRICT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `DebtManager.MIN_POLICY_RATE` | `.0` | The floor of the dial: no central bank sets a negative nominal rate by typing one. |
| 72 | `DebtManager.MAX_POLICY_RATE` | `1.00` | The top of the dial, 100% a year since 0.7.2 (25% before): a bound that never binds in play, kept so a typo cannot set 2,500%. |
| 172 | `DebtManager.RULE_HALF_LIFE` | `PolicyRates.RULE_HALF_LIFE` | The months for the rule's shadow to close half its gap to the rule's rate: the world's banks' (PolicyRates.RULE_HALF_LIFE; an estimated rule's quarterly smoothing of about 0.8, Clarida, Gali and Gertler 2000). |
| 175 | `DebtManager.RULE_STEP` | `PolicyRates.STEP` | The step the dial moves in under the rule, and the grid it stands on: a quarter point, the world's banks' (PolicyRates.STEP). |
| 178 | `DebtManager.RULE_CLOSE` | `1 - StrictMath.pow(.5, 1.0 / RULE_HALF_LIFE)` | The share of its gap to the rule's rate the shadow closes in a month: one less 0.5 to the 1 over RULE_HALF_LIFE. |
| 314 | `DebtManager.CURRENCY_WEIGHT` | `.25` | A quarter point of rate for each 1% the D$ sits past its target: the open-economy Taylor rule's weight on the exchange rate (the study's star 13, R39). |
| 317 | `DebtManager.GOLD_DEFENCE` | `.10` | The most the dial stands over the US's rate to defend the gold, a fraction a year (10 points; est.: inside the probe's K 10 and K 25, spec-gold-money 3.2). |
| 320 | `DebtManager.GOLD_DEFENCE_FROM` | `2 * ForeignAccounts.COVER_RATIO` | The gold cover the defence starts from: twice the legal floor, where the spread is nothing; it reaches GOLD_DEFENCE at the floor itself. |
| 407 | `DebtManager.NEUTRAL_RATE` | `.03` | Where the rule's neutral opens, at the default 2% target, and where an old save's opens: a one-point real rate, the rule's fixed neutral until ASH2-N (ruleRate() adds the target's distance from the default since 0.7.4... |
| 468 | `DebtManager.NEUTRAL_LEARNING` | `1.0 / 120` | The share of the month's answered miss the rule's neutral moves by (ASH2-N): 1/120, a time constant of five years at phi 1.5 and 0.23 points a year at main's 2.3-point miss, about the FOMC's longer-run dot's 1.75 poin... |
| 471 | `DebtManager.NEUTRAL_REAL_FLOOR` | `0` | The lowest neutral real rate the city's estimate takes (ASH2-N): none, so the rule never sets less than the target on target, and a deflation the floor cannot answer cannot talk it lower. |
| 474 | `DebtManager.NEUTRAL_REAL_CEILING` | `.04` | The highest neutral real rate the city's estimate takes (ASH2-N): 4%, twice Taylor's 1993 2% and twice the replays' 2.1%, a bound on the estimate rather than a figure from the world (est.). |
| 477 | `DebtManager.NAIRU_SMOOTHING` | `1.0 / 120` | How fast the labour gate's unemployment trend proxy follows the rate: 1/120 of the gap a month, a ten-year one-sided smoother (est., not an identified NAIRU). |
| 480 | `DebtManager.LABOUR_GAP_BAND` | `.005` | The labour gap must pass this half-point threshold in the inflation miss's direction to corroborate learning; within it or at its edge the estimate holds (est.). |
| 483 | `DebtManager.NEUTRAL_RELAX` | `1.0 / 120` | The share of its distance to NEUTRAL_RATE the estimate closes in a month the labour gap contradicts the miss (the labour gate): 1/120, the pace it learns at (est.). |
| 568 | `DebtManager.DEFAULT_INFLATION_TARGET` | `.02` | Where the inflation target opens, and what a save from before the dial reads: two per cent, the constant it was until 0.7.4. |
| 571 | `DebtManager.MAX_INFLATION_TARGET` | `.20` | The top of the target's dial: 20% a year, Jerus's number (0.7.15: "inflation target can be higher tgan 10%, up yo 20%"); it was 10% from 0.7.4. |
| 574 | `DebtManager.MIN_INFLATION_TARGET` | `0` | The bottom of the target's dial: stable prices to the letter - no central bank aims at falling ones. |
| 620 | `DebtManager.TAYLOR_WEIGHT` | `1.5` | How hard the advised rate reacts to inflation missing its target, at Standard - since 0.7.52 the dial beside the target sets another, never as little as one (HOW STRICT, below). |
| 671 | `DebtManager.STRICTEST_AIM` | `Expectations.TOLERANCE` | How far under the target the very strict bank aims, a fraction a year: Expectations.TOLERANCE, the furthest under it inflation can sit and still count as on target - so hitting the aim costs no trust. |
| 674 | `DebtManager.LOOSEST_BAND` | `2 * Expectations.TOLERANCE` | The band over the target the very loose bank lets be, a fraction a year (either side of it until 0.7.81; under it, it cuts as Standard does): twice Expectations.TOLERANCE, so its top is a miss trust counts and the ban... |
| 677 | `DebtManager.STRICTEST_WEIGHT` | `2.0` | The very strict bank's weight on the gap from its aim: TAYLOR_WEIGHT's margin over one, doubled. |
| 680 | `DebtManager.LOOSEST_WEIGHT` | `1.25` | The very loose bank's weight on the gap past its band: TAYLOR_WEIGHT's margin over one, halved - still over one (the Taylor principle). |
| 985 | `DebtManager.MAX_SPREAD_PER_MEASURE` | `0.05` | The most either measure alone can add to the rate. |
| 1020 | `DebtManager.FULL_STRESS_MULTIPLE` | `150` | Debt, as a multiple of a year of the thing, at which a measure maxes out. |
| 1023 | `DebtManager.MIN_RATE` | `0.005` | The cheapest money the market will ever offer, whatever the books say (public since CD1: YieldCurve clamps every forward at it). |
| 1026 | `DebtManager.MIN_FOREIGN_COUPON` | `0` | The lowest coupon a foreign bond is struck at (CD9, 2026-11-08): 0%, as the zero-coupon issues of 2015-22 were; a yield under it is paid in the price, the bond selling over par. |
| 1029 | `DebtManager.QUOTE_ITERATIONS` | `6` | How many times to walk the face-value/rate fixed point. |
| 1387 | `DebtManager.WORLD_BASE_RATE` | `.02` | The world's price of money where the city has no world file (and where its world is quieted for the D$): 2%, deliberately below the city's own floor. |
| 1399 | `DebtManager.MAX_COUNTRY_PREMIUM` | `.16` | What the world adds on top of that, at the city's very worst. |
| 1402 | `DebtManager.FULL_STRESS_EXPORT_YEARS` | `8` | USD debt at this many years of exports, and the solvency term maxes out. |
| 1409 | `DebtManager.FULL_STRESS_SERVICE_SHARE` | `.25` | A year's USD bill at this share of a year's exports, and the service term maxes out. |
| 1412 | `DebtManager.SOLVENCY_WEIGHT` | `.60, SERVICE_WEIGHT =.40` | How the two halves of country risk are weighted. |
| 1415 | `DebtManager.WINDOW_SHUT_EXPORT_YEARS` | `14` | Above this many years of exports the window shuts outright. |
| 1418 | `DebtManager.WINDOW_SHUT_SERVICE_SHARE` | `.45` | ...and above this share of exports going out in service, likewise. |
| 1421 | `DebtManager.DEFAULT_SCAR` | `.10` | What a default abroad adds to the premium the day it happens. |
| 1424 | `DebtManager.SCAR_DECAY` | `.9885` | ...and how much of the scar is left after each month. |
| 2047 | `DebtManager.BOOK_KINDS` | `{ "NOTE", "SERIAL", "TERM", "FLOAT", "LINKED" }` | The kinds of paper the interest is booked by, as Debt.getType() calls them: the notes, the serial bonds, the bonds, the floaters, the linkers. |
| 2207 | `DebtManager.LADDER_YEARS` | `12` | How many calendar years the ladder draws before it totals the rest as "later". |
| 2210 | `DebtManager.LADDER_KINDS` | `{ "NOTE", "SERIAL", "TERM" }` | The ladder's instruments, in its order: what Debt.getType() calls each, short to long. |
| 2499 | `DebtManager.TERM_PREMIUM_10Y` | `.0050` | The premium on ten-year money, in points of annual rate: Jerus's numbers to settle, roughly half a point at ten years. |
| 2502 | `DebtManager.TERM_PREMIUM_20Y` | `.0090` | ...on twenty-year money. |
| 2505 | `DebtManager.TERM_PREMIUM_30Y` | `.0115` | ...on thirty-year money. |
| 2508 | `DebtManager.TERM_PREMIUM_40Y` | `.0135` | ...on forty-year money. |
| 2511 | `DebtManager.TERM_PREMIUM_50Y` | `.0150` | ...on fifty-year money, and on anything longer: the long end, a point and a half over the dial. |
| 2514 | `DebtManager.TERM_PREMIUM` | `{ TERM_PREMIUM_10Y, TERM_PREMIUM_20Y, TERM_PREMIUM_30Y, TERM_PREMIUM_40Y, TER...` | The table, at 10, 20, 30, 40 and 50 years: the curve's points (40 is no longer a term a bond is sold at, CD2, but it still shapes the line between 30 and 50). |
| 3130 | `DebtManager.A_POINT` | `0.01` | A point on the curve (CD6): the rise in every rate that valueOfAPoint() prices a piece at, 1% a year. |
| 3177 | `DebtManager.CURVE_TENORS` | `{ 3, 6, 12, 24, 60, 120, 240, 360, 480, 600 }` | The maturities, in months, the curve is drawn and kept at: three months to fifty years. |
| 3180 | `DebtManager.CURVE_KEPT` | `25` | The months of the curve kept: today, a year ago and two years ago. |
| 3183 | `DebtManager.CURVE_ROW` | `2 + 2 * CURVE_TENORS.length` | A curve-book row: the month, the dial, the city's zero rate at each of CURVE_TENORS, the world's at each. |
| 3347 | `DebtManager.CENTRAL_BANK_LADDER` | `{ 12, 24, 60, 120 }` | The ladder's rungs, in months left: a piece falls on the first rung it is no longer than, and past the last on one more. |
| 3920 | `DebtManager.FAIR_COUPON_STEPS` | `100` | The halvings of the bisection above: far past what a double keeps of a bracket of one unit of yield. |
| 4034 | `DebtManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 21 | `private transient DecisionLog decisions` | Where the player's change to the policy rate, the rule, the inflation target or how strictly the rule holds it is written (DecisionLog, 0.7.23); null for one no city holds. |
| 75 | `private double baseRate` | What the city's central bank charges. |
| 114 | `private boolean autopilot` | THE AUTOPILOT (0.7.0): whether the rule holds the dial rather than the player. |
| 181 | `private double ruleShadow` | Where the rule has the rate, the shadow the dial stands at the step nearest; NaN before a month of it, after a hand-over and on a save from before ASH2, and then read as the dial. |
| 184 | `private java.util.function.BooleanSupplier ruleSource` | Whether the city lets the inflation rule set the dial under the autopilot (Game.theRuleCanHoldTheDial(): a year of prices, and no peg, no gold under another aim, no band under the currency's); none on a bare manager, ... |
| 309 | `public final String words` |  |
| 322 | `private Aim aim` |  |
| 334 | `private double pegSpread` | Under a peg, what the dial stands over its anchor's rate (the US's for a peg to the US$; a fraction a year, negative under it): the player's to set, to defend the peg. |
| 486 | `private double unemploymentTrend` | The labour gate's unemployment trend proxy: not a number until the first month's reading sets it. |
| 489 | `private double labourGap` | The labour gap the month's rule reads: the trend before the month less the month's unemployment, above nothing when the market runs tight. |
| 523 | `private double neutralEstimate` | The rule's neutral nominal rate at the default target (ASH2-N): the city's estimate, NEUTRAL_RATE until the rule's months move it. |
| 588 | `private double inflationTarget` | THE TARGET IS A DIAL (0.7.4). |
| 691 | `public final String words` | Its name on the dial. |
| 693 | `public final double slack` | Where the rule starts to act, against the target, a fraction a year: under nothing a strict bank's aim under it, over nothing a loose bank's band over it (either side until 0.7.81). |
| 695 | `public final double weight` | The rule's weight on the gap it answers. |
| 725 | `private Strictness strictness` | How strict the rule is: STANDARD until the player moves it. |
| 941 | `private double currentRate` |  |
| 942 | `private double GDP` |  |
| 954 | `private double monthlyTaxRevenue` | The month's tax take. |
| 966 | `private double overdraft` | How far the city is overdrawn. |
| 1031 | `private List<Debt> debts` |  |
| 1125 | `private double exchangeRate` | Local money per US$: the rate the D$ stands at, which US$ paper is valued at as it always was. |
| 1136 | `private final double[] moneyUsd` | US$ per unit of each of the eight as Game last handed them, EIGHT's order: the US$'s is 1, a money never handed is NaN. |
| 1139 | `private final double[] moneyRate` | Each money's world rate (its central bank's policy rate), a fraction a year, EIGHT's order; WORLD_BASE_RATE until handed. |
| 1142 | `private final boolean[] offered` | Whether each of the eight has a rate THIS month, so a new piece can be sold in it; the US$'s always does. |
| 1390 | `private double worldRate` | The world's price of money now: WORLD_BASE_RATE until Game hands the US's policy rate (setWorldRate). |
| 1426 | `private double monthlyExports` |  |
| 1427 | `private double importCover` |  |
| 1428 | `private double defaultScar` |  |
| 1429 | `private int monthsSinceForeignDefault` |  |
| 1784 | `private double costOfFunds` | What the bank pays for the money it lends the city. |
| 1840 | `private double advances` | What the treasury owes its central bank in advances (0.7.0), pushed in with the overdraft. |
| 1851 | `private final AuctionTally auctionTally` | THE CITY'S AUCTIONS, COUNTED (CD2, D33): every domestic sale that booked, its tail and its cover, and the last one's figures. |
| 1899 | `private double unbackedCustodyPaper` | HT1: a genuine unmatched entitlement is retained explicitly, never borrowed from another holder. |
| 2019 | `private double interestBooked` | This month's interest expense on the city's paper: every piece's carrying value at its effective rate, a month. |
| 2022 | `private double amortisedBooked` | ...and the part of it that is not coupon: the discount amortised, below nothing for a premium. |
| 2029 | `private double upliftBooked` | The month's inflation uplift on the linked bonds (CD5): the indexation each booked as its carrying value caught up with the price index (InflationLinkedBond.index()), summed. |
| 2032 | `private double upliftPaidBooked` | ...and the uplift the month PAID in cash: a linker's indexed principal over its face, in its last month. |
| 2044 | `private final double[] interestByKind` | THE INTEREST BOOKED, BY KIND (CD6): the month's interest expense on each kind of paper, in BOOK_KINDS' order, struck in processAllDebts() beside interestBooked from the same figures, so the five add up to getInterestB... |
| 2587 | `private double struckInflation` | The inflation the rule read when the month's expectations were struck (strikeExpectations()); NaN until something strikes them. |
| 2590 | `private double struckExpected` | ...and the inflation the city expected then (Expectations.getExpectedInflation()); NaN until struck. |
| 2664 | `private transient java.util.function.BooleanSupplier tiedSource` |  |
| 2671 | `private transient java.util.function.Supplier<String> tieMoneySource` |  |
| 2694 | `final double floor, inflation, expected, target, tie, shadow, neutral` |  |
| 2695 | `final Strictness strictness` |  |
| 2696 | `final double[] path` |  |
| 2704 | `final double[] path` |  |
| 2705 | `final double gdpSpread, revenueSpread, ceiling, share` |  |
| 2706 | `final YieldCurve curve` |  |
| 2713 | `private transient volatile PathEntry pathCache` |  |
| 2714 | `private transient volatile CurveEntry curveCache` |  |
| 2868 | `final YieldCurve curve` |  |
| 2869 | `final double sigma` |  |
| 2870 | `final CallTree tree` |  |
| 2874 | `private transient volatile TreeEntry treeCache` |  |
| 2908 | `private transient java.util.function.DoubleSupplier rateVolatility` |  |
| 2927 | `private transient java.util.function.DoubleSupplier priceIndexSource` |  |
| 2929 | `private transient volatile PathEntry policyPathCache` |  |
| 2969 | `final double inflation, expected, target` |  |
| 2970 | `final double[] growth` |  |
| 2976 | `private transient volatile GrowthEntry growthCache` |  |
| 3058 | `final double rate` |  |
| 3059 | `final double floor` |  |
| 3060 | `final YieldCurve curve` |  |
| 3064 | `private transient volatile WorldEntry worldCache` |  |
| 3185 | `private final java.util.ArrayList<double[]> curveBook` |  |
| 3188 | `private boolean recording` | True: the month's close records the book. |
| 3544 | `private double accretedForBank` | This month's accretion on the bank's share, struck in processAllDebts() before the month's payments; handed to the bank at the settle. |
| 3549 | `private double accretedForCentralBank` | CBAC1: this month's step on the central bank's own discount, every line's, struck beside the bank's; handed to it at the settle (CentralBank.takeAccretion()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 18 | 4037 | **type** `public class DebtManager` | The city's borrowing: every bond, note and dollar bond the treasury owes, the market that prices the next one, and the policy rate every price of money in the city is built on - the player's dial, or the rule's with t... |
| 24 | 1 | `public void recordTo(DecisionLog log)` | Wires this to its city's decision log (Game.buildWorld()). |
| 26 | 3 | `private void decided(String kind, String label)` |  |

### THE POLICY RATE (lines 30-82)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 1 | `public double getPolicyRate()` |  |
| 79 | 3 | `public void setPolicyRate(double rate)` |  |

### THE FLOOR IS REAL NOW (0.7.0), AND THE CURVE SITS ON IT (0.7.1). (lines 83-126)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 1 | `public boolean isAutopilot()` |  |
| 117 | 9 | `public void setAutopilot(boolean on)` |  |

### THE RULE SMOOTHS (ASH2, 2026-11-28) (lines 127-264)

| line | len | member | says |
|---:|---:|---|---|
| 187 | 1 | `public void setRuleSource(java.util.function.BooleanSupplier source)` | Hands the manager the city's answer to whether the rule can hold the dial (Game, at the build; ASH2). |
| 196 | 4 | `public boolean ruleHoldsTheDial()` | Who holds the dial now (REV-ASH2): true while the autopilot is on and the city lets the inflation rule set the dial (setRuleSource()), so the market prices the rule's own path from its shadow (pathFor(), expectedPolic... |
| 202 | 1 | `public double getRuleShadow()` | The rule's shadow (ASH2): where the rule has the rate, which the dial stands at the whole RULE_STEP nearest; the dial itself while the rule does not hold it. |
| 205 | 1 | `public double heldRuleShadow()` | The shadow as held, for the save (ASH2): NaN after a hand-over not yet ruled, or a save from before, so a reload starts the next ruled month exactly as the unbroken game does. |
| 208 | 1 | `public void setRuleShadow(double shadow)` | The shadow a save carried (ASH2); one that is not a number (a save from before it, or one made after a hand-over before the rule's first month) leaves the shadow at the dial. |
| 211 | 1 | `public void followDial()` | The rule does not hold the dial this month and nothing of the currency is in it (ASH2): its shadow is the dial. |
| 218 | 3 | `public void followDial(double term)` | The rule does not hold the dial this month (ASH2): its shadow is the dial less the currency's term the month's regime put in it (currencyTermInDial()), so a hand-over to the rule starts where the dial stands, and a ba... |
| 228 | 4 | `public double currencyTermInDial()` | The currency's term in the dial as the month's regime set it (ASH2): with the autopilot aiming at the currency or a mix, a band's currencyRate(), a peg's tiedRate() and gold's goldRate() are the anchor's rate plus CUR... |
| 242 | 6 | `public double ruleMonth(double inflation, double extra)` | The rule's month (ASH2): the shadow closes RULE_CLOSE of its gap to the rule's rate at this inflation (advisedPolicyRate(), the city's target and strictness), and the dial is the whole RULE_STEP nearest the shadow plu... |
| 250 | 3 | `public double ruledDial(double inflation, double extra)` | The dial ruleMonth() would set at this inflation and extra, read without setting it (ASH2): what a harness compares the month with. |
| 255 | 4 | `private double nextShadow(double inflation)` | The shadow the rule's month moves to: from the shadow held (the dial, after a hand-over or an old save), RULE_CLOSE of the way to the rule's rate. |
| 261 | 3 | `private static double onTheGrid(double aim)` | The whole RULE_STEP nearest an aim, inside the dial's bounds. |

### WHAT THE AUTOPILOT AIMS AT, AND THE DIAL UNDER A PEG (XR2, 2026-10-22) (lines 265-408)

| line | len | member | says |
|---:|---:|---|---|
| 307 | 5 | **type** `public enum Aim` | What the autopilot sets the dial to hold (XR2; the study's star 13; Defend the gold, GD3, last: saved by name). |
| 310 | 1 | `Aim(String words)` _(in DebtManager.Aim)_ |  |
| 325 | 1 | `public Aim getAim()` | What the autopilot aims at: Inflation unless the player says otherwise. |
| 327 | 5 | `public void setAim(Aim a)` |  |
| 336 | 1 | `public double getPegSpread()` |  |
| 339 | 13 | `public void setPegSpread(double spread)` | Sets the spread, inside what keeps the tied rate on the dial (MIN_POLICY_RATE to MAX_POLICY_RATE over tieRate(): the peg's anchor's rate, the US's for the US$). |
| 354 | 3 | `public double currencyRate(double gap)` | The dial that holds the currency alone: the US's rate plus CURRENCY_WEIGHT for each unit of gap (the D$ past its target, a share, positive weaker), inside the dial's bounds. |
| 359 | 4 | `public double mixRate(double inflation, double gap)` | The inflation rule's dial plus CURRENCY_WEIGHT for each unit of gap: the mix of the two aims, inside the dial's bounds. |
| 365 | 4 | `public double tiedRate(double gap)` | The dial under a peg (star 5): the anchor's rate (tieRate(): the US's for a peg to the US$) plus the spread - the player's, or with the autopilot aiming at the currency (or a mix) the one the gap asks - inside the dia... |
| 371 | 3 | `public static double goldSpread(double cover)` | The spread over the US's rate that defends the gold at this cover (the vault's gold at the mint price over M0): GOLD_DEFENCE x how far the cover is below GOLD_DEFENCE_FROM, as a share of the way down to the legal floo... |
| 381 | 4 | `public double goldRate(double gap, double cover)` | The dial under Gold: the US's rate (tieRate(): the tie money is "USD" whatever the peg's anchor) plus the spread - with the autopilot aiming at the gold, goldSpread(cover); aiming at the currency or a mix, CURRENCY_WE... |
| 387 | 3 | `public void dropGoldAim()` | A break took the city off gold: an autopilot aim at the gold becomes Inflation, with no decision line (a break is the city's fate, not a decision). |
| 396 | 9 | `public void takeTheDial(double rate)` | The player moves the dial by hand, which takes it back from the rule. |

### the rule's own neutral (ASH2-N, 2026-12-02) (lines 409-621)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 6 | `public void readLabour(double unemployment)` | The month's labour market (the labour gate; Game, every month before the dial): the gap is the trend as it stood less this unemployment, then the trend closes NAIRU_SMOOTHING of its distance to it; the first reading i... |
| 504 | 1 | `public double getUnemploymentTrend()` | The unemployment trend the labour gate reads the gap against; not a number before the first reading. |
| 507 | 1 | `public void setUnemploymentTrend(double trend)` | Sets the trend, from a save or a fixture; one that is not a number (a save from before) waits for the first reading. |
| 510 | 1 | `public double getLabourGap()` | The labour gap the month's rule reads (the labour gate): above nothing when the market runs tight. |
| 513 | 3 | `public static boolean labourContradicts(double miss, double gap)` | Whether the labour gap contradicts the miss past LABOUR_GAP_BAND (the labour gate): over target with slack, under it with a tight market. |
| 518 | 3 | `public static boolean labourCorroborates(double miss, double gap)` | Whether labour corroborates the miss past LABOUR_GAP_BAND: over target with a tight market, under target with slack. |
| 526 | 1 | `public double getNeutralEstimate()` | The rule's neutral nominal rate at the default target, the city's own estimate (ASH2-N); neutralRate() is it at the city's target. |
| 529 | 1 | `public double neutralReal()` | ...and as a real rate: the estimate less the default target, the "neutral real" the screens name (ASH2-N). |
| 532 | 3 | `public void setNeutralEstimate(double estimate)` | Sets the estimate, from a save or a fixture, held inside its bounds; one that is not a number (a save from before ASH2-N) is NEUTRAL_RATE. |
| 537 | 3 | `public static double boundNeutral(double estimate)` | An estimate held inside NEUTRAL_REAL_FLOOR and NEUTRAL_REAL_CEILING, as real rates over the default target. |
| 545 | 7 | `public static double answeredMiss(double inflation, double target, Strictness s)` | The miss a rule answers at this inflation, target and strictness (ASH2-N): what ruleRate() weighs, the inflation less the aim past the band, Standard's whole gap under a loose bank's aim; nothing inside the band. |
| 554 | 9 | `public double revisedNeutral(double inflation)` | What the rule's month does to the estimate (ASH2-N): what reviseNeutral() would set at this inflation and the month's labour gap, read without setting it. |
| 565 | 1 | `private void reviseNeutral(double inflation)` | The rule's month revises the estimate by its miss (ASH2-N; ruleMonth(), after the dial is set). |
| 591 | 1 | `public double getInflationTarget()` | What the city holds inflation to, a fraction a year: the rule aims at it, or under it at a strict setting (Strictness.aim(), 0.7.52). |
| 594 | 8 | `public void setInflationTarget(double target)` | Sets the target, held between MIN_INFLATION_TARGET and MAX_INFLATION_TARGET; not a number leaves it where it was. |
| 604 | 5 | `public static String targetWords(double target)` | A target as the screens write it: "2%", or "2.5%" on a half point. |

### HOW STRICT (0.7.52) (lines 622-1119)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 40 | **type** `public enum Strictness` | The five steps of the dial, loosest first; Strict and Loose sit halfway between Standard and their ends, in both numbers. |
| 697 | 5 | `Strictness(String words, double slack, double weight)` _(in DebtManager.Strictness)_ |  |
| 704 | 3 | `public double aim(double target)` _(in DebtManager.Strictness)_ | What it aims inflation at under a target: the target, or under it by the slack - never under MIN_INFLATION_TARGET, because no central bank aims at falling prices. |
| 709 | 1 | `public double band()` _(in DebtManager.Strictness)_ | How far over its aim it lets inflation be before it acts: nothing, or the slack. |
| 712 | 4 | `public static Strictness at(int step)` _(in DebtManager.Strictness)_ | The step at a place on the dial, 0 the loosest, held inside the ends. |
| 718 | 4 | `public static Strictness named(String name)` _(in DebtManager.Strictness)_ | By its saved name: STANDARD for null or a name this build does not know. |
| 727 | 1 | `public Strictness getStrictness()` |  |
| 730 | 5 | `public void setStrictness(Strictness s)` | Sets how strict the rule is, applied at once like the target; null leaves it where it was. |
| 737 | 7 | `public static String aimWords(double target, Strictness s)` | What a bank this strict aims at under a target, in words: "aims at 2.0%", "aims under 2.0%, at 1.0%", "acts only past 3.0% (or under 2.0%)" - under the target itself since 0.7.81, as Standard does; its band's foot, "(... |
| 746 | 1 | `public String aimWords()` | ...at the city's target and strictness. |
| 749 | 4 | `private static String pct1(double rate)` | A rate to one place, with a true minus: "2.0%", "−1.0%". |
| 771 | 3 | `public double advisedPolicyRate(double inflation)` | What a rule would set, given this month's inflation, held inside the dial's bounds - ruleRate() is the rule before them. |
| 776 | 3 | `public double advisedPolicyRate(double inflation, Strictness s)` | ...at a strictness of the caller's, at the city's target (0.7.52): the Policy tab's preview of the dial (PolicyPreview.ruleAt()) and holdingRate(). |
| 795 | 3 | `public double ruleRate(double inflation)` | What the rule itself says, before the dial's bounds (2026-09-21). |
| 800 | 3 | `public double holdingRate(double inflation)` | ...and what the Standard rule would set at it, held inside the dial's bounds: what holding the target takes, whatever the strictness - the advice Expectations measures the lean against (0.7.52, HOW STRICT). |
| 813 | 9 | `public double holdingPath(double inflation)` | What holding the target takes as a smoothing rule gets there, the advice Expectations measures the lean against (ASH2-H). |
| 841 | 3 | `public double ruleRate(double inflation, double target)` | ...and what it would say at a target of the caller's rather than the dial's (0.7.4): the monetary page's sentence, "at 0% it would set 10.5%", struck from the rule rather than restated by the screen. |
| 846 | 3 | `public double ruleRateAt(double inflation, Strictness s)` | ...at the city's target and a strictness of the caller's, on the city's neutral, before the dial's bounds (ASH2-N): the Policy tab's preview of a step (PolicyPreview.ruleAt()). |
| 860 | 3 | `public static double ruleRate(double inflation, double target, Strictness s)` | ...and at a strictness of the caller's (0.7.52): struck at the aim, as the rule is struck at a target, on the gap past the band, at the strictness's weight. |
| 869 | 8 | `public static double ruleRate(double inflation, double target, Strictness s, double neutral)` | ...and on a neutral of the caller's, the neutral nominal rate at the default target (ASH2-N): the rule a city runs on its own estimate (getNeutralEstimate()). |
| 879 | 1 | `public double neutralRate()` | The neutral nominal rate at the city's target: the neutral real rate, the city's estimate since ASH2-N, plus the target - what the Standard rule sets on target, at any strictness (0.7.45, for the screens; Expectations... |
| 887 | 25 | `public String adviceReason(double inflation)` | ...and why, in words, for the screen. |
| 914 | 4 | `private String smoothWords()` | ...and, with the rule on the dial (ASH2), how it gets there: the whole step nearest its shadow, which closes half its gap in RULE_HALF_LIFE months; nothing with the player's hand on it. |
| 920 | 21 | `private String strictReason(double inflation, double advised, String target)` | adviceReason() off Standard (0.7.52): what this strictness aims at, and what the rule says against it - a loose bank's band over its aim only (0.7.81), Standard's rule under it. |
| 1033 | 4 | `public DebtManager()` |  |
| 1038 | 3 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted)` |  |
| 1042 | 3 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted, boolean foreign)` |  |
| 1046 | 3 | `public Debt addMediumTermBond(double faceValue, int months, int monthStarted, double rate)` |  |
| 1050 | 4 | `public Debt addMediumTermBond(double faceValue, int months, int monthStarted, double rate, boolean foreign)` |  |
| 1055 | 3 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate)` |  |
| 1059 | 4 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate, boolean foreign)` |  |
| 1068 | 5 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted, String money)` | A bill written in a money of the eight (CD8): {@code money} null is paper at home, "USD" the dollar bill the boolean form books, another code the same bill in that money. |
| 1075 | 5 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate, String money)` | ...and a bond written in a money of the eight (CD8), as addShortTermTBill(face, months, start, money) books a bill. |
| 1082 | 3 | `public Debt addCallableBond(double faceValue, int months, int monthStarted, double rate, int firstCallMonth)` | A bond sold callable (CD4): the right to call it whole at 100 from the game month firstCallMonth on, its coupon the caller's, option included. |
| 1091 | 3 | `public Debt addFloatingRateNote(double faceValue, int months, int monthStarted, double margin, double index)` | A floating-rate note (CD5, spec-city-debt.md section 2.4): a coupon at the policy rate plus {@code margin}, the face at the end. |
| 1100 | 3 | `public Debt addLinkedBond(double faceValue, int months, int monthStarted, double realCoupon, double baseIndex)` | An inflation-linked bond (CD5, section 2.5): a real coupon on a principal that follows the price index, never under the face at the end. |
| 1114 | 5 | `private Debt book(Debt paper)` | The one place paper joins the list, so the one place it can be told the rate. |

### THE RATE THE FOREIGN PAPER IS VALUED AT (lines 1120-1352)

| line | len | member | says |
|---:|---:|---|---|
| 1144 | 6 | `private static double[] newMoneyUsd()` |  |
| 1151 | 5 | `private static double[] newMoneyRates()` |  |
| 1157 | 5 | `private static boolean[] newOffered()` |  |
| 1164 | 3 | `private static int moneyAt(String code)` | The index of a code in WorldMoneys.EIGHT; 0 for the US$ and for null (paper at home reads as the D$'s own US$ figures), -1 for a code that is none of the eight. |
| 1175 | 12 | `public void setMoneyUsd(double[] usdPerUnit)` | Hands the eight's US$ per unit, in WorldMoneys.EIGHT's order (Game does, each month right after the moneys step and at a load): for a money other than the US$, a finite rate above zero is taken and the money is offere... |
| 1189 | 6 | `public void setMoneyRates(double[] annual)` | Hands each of the eight's world rate - its central bank's policy rate - as a fraction a year, from index 1 (the US$'s stays on setWorldRate()); a rate that is no number reads WORLD_BASE_RATE. |
| 1197 | 4 | `public boolean offers(String code)` | Whether a new piece can be sold in this money now: the US$ always, another of the eight when it has a rate this month, anything else never. |
| 1203 | 5 | `public double worldRate(String code)` | The world's price of money in this money: the US$'s (worldRate()) for the US$ and for null, the money's central bank's policy rate (handed) for another; WORLD_BASE_RATE for a code that is none of the eight. |
| 1210 | 4 | `public double usdPer(String code)` | US$ per unit of this money as last handed: 1 for the US$ and for null, NaN for a money never handed or a code that is none of the eight. |
| 1216 | 5 | `public double rateOf(String code)` | Local money per unit of this money: the D$'s rate to the US$ (getExchangeRate()) for the US$, exactly, and that times its US$ per unit for another; NaN for a money never handed. |
| 1223 | 1 | `private double rateFor(Debt d)` | The rate a piece is valued at: its own money's (rateOf()) for foreign paper, the D$'s for paper at home. |
| 1230 | 7 | `private double rateFor(Debt d, double usdRate)` | ...the same with the D$'s rate to the US$ given (revalueForeign() asks for the rate a move would leave it at): the D$'s rate itself for a dollar piece and for paper at home, to the bit; that times the money's US$ per ... |
| 1239 | 7 | `private double usdPerPiece(Debt d)` | US$ per unit of a foreign piece's money (1 for a dollar piece); a money with no rate handed reads from the piece's own last rate. |
| 1257 | 5 | `public void setExchangeRate(double rate)` | Pushed down to every instrument, from the month tick AND from the load path. |
| 1263 | 1 | `public double getExchangeRate()` |  |
| 1287 | 9 | `public double revalueForeign(double rate)` | THE MONTH'S EXCHANGE GAIN ON THE CITY'S FOREIGN-CURRENCY PAPER (CD7): tells every piece the rate (setExchangeRate()) and returns what the move did to the local value of what the city carries in foreign money, a gain p... |
| 1298 | 5 | `public double getForeignPrincipal()` | What the city owes abroad, in local money at today's rate. |
| 1308 | 5 | `public double getForeignPrincipalUsd()` | ...and in US$, at the month's cross rates: a dollar piece's principal in the dollars it is actually owed in, which do not move, and a piece in another money its own-money principal times that money's US$ per unit (CD8... |
| 1315 | 5 | `public double getForeignPrincipalIn(String code)` | What the city owes in one money of the eight (CD8), in that money's own units: the principal of every foreign piece written in it. |
| 1322 | 5 | `public double getForeignPrincipalLocalIn(String code)` | ...and the same pieces in local money, each at the rate it is valued at (getOustandingPrincipal()): what the books carry them at, for a screen that names one money (CD8). |
| 1329 | 4 | `public boolean hasForeignDebtIn(String code)` | Whether any foreign piece on the books is written in this money (CD8). |
| 1335 | 5 | `public double getDomesticPrincipal()` | What it owes at home. |
| 1342 | 5 | `public double getForeignCouponUsd()` | Next month's coupon bill on the foreign paper, in US$ at the month's cross rates (a dollar piece's in dollars as it is owed; CD8: another money's coupon times its US$ per unit). |
| 1348 | 4 | `public boolean hasForeignDebt()` |  |

### WHAT THE WORLD CHARGES, AND WHEN IT STOPS ANSWERING (lines 1353-2001)

| line | len | member | says |
|---:|---:|---|---|
| 1393 | 1 | `public double worldRate()` | The world's price of money: the US's policy rate where the city has the world file (PolicyRates, XR4), else WORLD_BASE_RATE. |
| 1396 | 1 | `public void setWorldRate(double rate)` | Hands the world's price of money (Game does, each month and at a load): the US's policy rate; WORLD_BASE_RATE for a rate that is no number. |
| 1437 | 4 | `public void setTrade(double monthlyExportsLocal, double cover)` | The two figures the world prices the city on, handed down each month. |
| 1442 | 1 | `public double getMonthlyExports()` |  |
| 1443 | 1 | `public double getMonthlyTaxRevenue()` |  |
| 1450 | 12 | `public double repudiateForeignDebt()` | Tears every piece of foreign paper off the books. |
| 1462 | 1 | `public double getImportCover()` |  |
| 1465 | 3 | `public double solvencyStress()` | Can it pay at all: USD debt against a year of exports. |
| 1478 | 6 | `public double solvencyStressAt(double owed)` | ...priced with a proposed bond already on the books. |
| 1506 | 3 | `public double serviceStress()` | Can it pay NOW: next year's USD bill against next year's export earnings. |
| 1510 | 6 | `public double serviceStressAt(double service)` |  |
| 1518 | 9 | `public double nextYearService()` | Everything foreign paper demands over the next twelve months, in local money. |
| 1529 | 3 | `public double countryPremium()` | What the world adds to its base rate for lending to THIS city. |
| 1533 | 6 | `public double countryPremiumAt(double owed)` |  |
| 1541 | 3 | `public double foreignRate()` | The all-in annual rate on a new USD bond: the short end of the world's curve (foreignCurveRate()). |
| 1551 | 5 | `public double localWholesaleRate(int months)` | Foreign lenders' quote for term funds payable in the city's own money (CBK3). |
| 1562 | 3 | `public double foreignRate(String code)` | ...in a money of the eight (CD8): that money's world rate (its central bank's policy rate, worldRate(code)) plus the city's country premium, which stays ONE figure for the city - its local foreign principal and servic... |
| 1584 | 3 | `public double foreignCurveRate(int months)` | THE WORLD'S CURVE (0.7.2): what the world charges this city for dollar paper of this many months - the foreign rate, plus the SAME term premium table the city's own curve carries (termPremium()). |
| 1589 | 3 | `public double foreignCurveRate(String code, int months)` | ...in a money of the eight (CD8): its foreignRate(code) plus the same term premium table - the one shape for every money. |
| 1598 | 3 | `public double quoteForeignRate(double extraUsd)` | ...quoted with the proposed bond priced in. |
| 1603 | 3 | `public double quoteForeignRate(double extraUsd, int months)` | ...and at a maturity, on the world's curve (0.7.2): the quote plus the term premium for those months. |
| 1611 | 4 | `public double quoteForeignRate(String code, double extraOwn)` | ...in a money of the eight (CD8), the proposed face in that money's own units, priced into the premium in local money at its rate (rateOf()). |
| 1617 | 3 | `public double quoteForeignRate(String code, double extraOwn, int months)` | ...and at a maturity, on that money's curve: the quote plus the term premium for those months. |
| 1641 | 11 | `public double quoteForeignRate(Debt proposed, int months)` | ...and priced with the proposed paper ON THE BOOKS, its own next year of service included (0.7.2): the rate the world's curve will read for this paper, at this maturity, the moment it is booked. |
| 1660 | 3 | `public boolean foreignWindowOpen()` | Whether anybody abroad is still willing to lend. |
| 1665 | 21 | `public String foreignWindowReason()` | Why it is shut, in words, or null if it is open. |
| 1688 | 4 | `public void markForeignDefault()` | Called the month the city fails to pay abroad. |
| 1694 | 5 | `public void ageForeignStanding()` | The scar fades, slowly, and the window reopens before the price does. |
| 1700 | 1 | `public double getDefaultScar()` |  |
| 1701 | 1 | `public int getMonthsSinceForeignDefault()` |  |
| 1704 | 3 | `public double[] foreignStandingToSave()` | Carried, because a scar that heals on reload is not a scar. |
| 1708 | 5 | `public void restoreForeignStanding(double[] saved)` |  |
| 1714 | 40 | `public void printDebtInfo(int currentMonth)` |  |
| 1763 | 3 | `public double getRate()` | THE CITY'S RATE: the SHORT END of the curve - the note's rate, no term premium - which is what every screen means by "the city's rate" and what the advisor reads. |
| 1785 | 1 | `public void setCostOfFunds(double rate)` |  |
| 1786 | 1 | `public double getCostOfFunds()` |  |
| 1803 | 7 | `public double getAllPrincipal()` | Total outstanding principal across every live debt. |
| 1812 | 3 | `public void setGDP(double GDP)` | setters |
| 1817 | 3 | `public void setTaxRevenue(double monthlyTaxRevenue)` | The month's tax take - the other half of what the market prices against. |
| 1827 | 3 | `public void setCashPosition(double cash)` | How far the city is overdrawn, pushed in from Game each month. |
| 1831 | 1 | `public double getOverdraft()` |  |
| 1842 | 1 | `public void setAdvances(double owed)` |  |
| 1843 | 1 | `public double getAdvances()` |  |
| 1853 | 1 | `public AuctionTally getAuctionTally()` |  |
| 1856 | 1 | `public int auctionSales()` | Sales the treasury has booked at auction. |
| 1858 | 1 | `public int auctionTailsOverPoint()` | ...of them, the ones that cleared more than a point over fair (Auction.MAX_TAIL). |
| 1860 | 1 | `public int auctionShortSales()` | ...and the ones whose bids did not reach the issue at the city's cap. |
| 1862 | 1 | `public double largestTail()` | The largest tail any of them cleared at, in yield. |
| 1864 | 1 | `public AuctionTally.Last lastAuction()` | The sale last booked, or null before the first. |
| 1882 | 4 | `public double[] marketToSave()` | THE MARKET'S LAST STRIKE, for the save (0.7.14): the four inputs it was last handed - a month's output, a month's tax, the overdraft, the advances - and the rate it struck on them. |
| 1888 | 9 | `public void restoreMarket(double[] saved)` | ...and back, over the load path's own strike; an older save has none and keeps that strike. |
| 1900 | 1 | `public double unbackedCustodyPaper()` |  |
| 1901 | 1 | `public void restoreUnbackedCustodyPaper(double face)` |  |
| 1902 | 18 | `public double reserveCustodyPaper(double face)` |  |
| 1920 | 1 | **type** `public record CustodyRetirement(double face, double gain)` |  |
| 1921 | 10 | `public CustodyRetirement consolidateCustodyPaper()` |  |
| 1932 | 3 | `public List<Debt> getDebt()` |  |
| 1936 | 65 | `public void processAllDebts(Game game)` |  |

### THE CITY'S BOOKS, IN TOTAL (CD3, spec-city-debt.md section 5) (lines 2002-2107)

| line | len | member | says |
|---:|---:|---|---|
| 2034 | 1 | `public double getInterestBooked()` |  |
| 2035 | 1 | `public double getAmortisedBooked()` |  |
| 2050 | 4 | `static int bookKind(String type)` | A type's place in BOOK_KINDS; a type that is none of them is a term loan's, as ladderKind() reads it. |
| 2056 | 1 | `public double getInterestBookedOf(String type)` | The month's interest expense on one kind of paper (a BOOK_KINDS entry), in local money: the Government tab's row of the budget's interest line. |
| 2059 | 1 | `double[] interestByKindToSave()` | The interest by kind as a save carries it: a copy, in BOOK_KINDS' order. |
| 2062 | 4 | `void restoreInterestByKind(double[] saved)` | ...and put back by a load; null or the wrong length (an older save) reads as zeros. |
| 2068 | 1 | `public double getUpliftBooked()` | The month's inflation uplift on linked bonds, booked (CD5): an expense, not cash. |
| 2071 | 1 | `public double getUpliftPaid()` | ...and the part of it the month paid in cash (a linker's last month): in the cash coupons the holders were paid, and the uplift line's, not the interest line's. |
| 2079 | 1 | `public double getCouponBooked()` | The coupons the month's books paid: its interest expense less what was amortised. |
| 2082 | 5 | `public double getCarryingValue()` | What the city's paper is carried at, every piece together, in local money: what the balance sheet shows (face less the unamortised discount, plus the premium). |
| 2089 | 1 | `public double getFairValue()` | What the city's paper is worth on the market today, every piece together: the note a government discloses and does not book (getTotalMarketValue()). |
| 2100 | 7 | `public double getNotePrincipal()` | Face value of the discount notes outstanding. |

### WHAT THE FINANCES TAB DRAWS THE DEBT FROM (0.7.32) (lines 2108-2435)

| line | len | member | says |
|---:|---:|---|---|
| 2128 | 5 | `public double getMonthlyCoupon()` | What the paper pays in coupon next month, in cash, every piece together, in local money: the pieces' own getMonthlyCoupon(), summed - the Finances tab's COUPON. |
| 2135 | 5 | `public double getUpliftDueNextMonth()` | The inflation uplift the linked bonds pay next month, with their last coupon, every piece together, in local money (CD6): cash beside getMonthlyCoupon(), and the uplift line's in the budget. |
| 2142 | 5 | `public double getPrincipalOf(String type)` | Principal outstanding of one kind of paper, by Debt.getType() - "NOTE", "SERIAL" or "TERM" - at home and abroad, in local money. |
| 2154 | 5 | `public double getPrincipalOfLadderKind(int kind)` | Principal outstanding of one kind as the ladder draws it (CD5; LADDER_KINDS' index, 0 the notes, 1 the serial bonds, 2 the bonds): a floating-rate note's face and an inflation-linked bond's are the bonds', as ladderKi... |
| 2166 | 8 | `public double dueWithin(int months)` | Everything the city's paper asks of it over the next `months` months, coupons and principal together, in local money - the first `months` of every piece's remainingCashFlows(), the ladder's own read: the Debt service ... |
| 2176 | 10 | `public double dueAbroadWithinUsd(int months)` | ...of the foreign paper alone, in US$ at the month's cross rates (0.7.40; a dollar piece's in the dollars it is owed in, another money's in its own units times its US$ per unit, CD8): the first `months` of each foreig... |
| 2196 | 4 | `public double valuationRate(Debt paper)` | The one flat rate at which a piece's payments price to marketValue(): its yield to maturity on the price a buyback pays (CD1; until then the curve read at the months it has left, which was the rate marketValue() had d... |
| 2202 | 3 | `public double underFace(Debt paper)` | What buying a piece back today would save against its face: its principal less marketValue() - below nothing when it costs a premium to retire (the Finances tab's book, which subtracted them itself). |
| 2213 | 3 | `public static int ladderKind(String type)` | A kind's place in LADDER_KINDS: a note 0, a serial 1, anything else - a term loan - 2. |
| 2227 | 9 | **type** `public record Rung(int fromYear, int toYear, int fromMonth, int toMonth, double[] byKind, double[] abroadBy...` | One rung of the ladder: a calendar year of payments, from its first month on the ladder to its last - a whole year, but the first, which starts next month, and the one the last payment falls in, which ends with it; bo... |
| 2230 | 1 | `public double owed()` _(in DebtManager.Rung)_ | What the city's paper asks in it. |
| 2232 | 1 | `public double abroad()` _(in DebtManager.Rung)_ | ...of which in dollars. |
| 2234 | 1 | `public double total()` _(in DebtManager.Rung)_ | ...and with the proposed issue's. |
| 2243 | 4 | **type** `public record Ladder(List<Rung> years, Rung later, int heaviest, double owed, double proposed)` | The ladder: LADDER_YEARS calendar years from next month's, and what falls after them as one "later" rung (null when nothing does); which of the years is the heaviest (-1 with nothing owed in them) - never "later", whi... |
| 2245 | 1 | `public double total()` _(in DebtManager.Ladder)_ | What is owed and what the proposed issue would ask, together. |
| 2249 | 1 | `public Ladder ladder(int month)` | The ladder as the city owes it, struck in `month`. |
| 2265 | 50 | `public Ladder ladder(int month, double[] extra)` | WHEN IT FALLS DUE, BY THE CALENDAR YEAR IT IS PAID IN (0.7.32, the Finances spec's D4). |
| 2323 | 7 | `public double getPricedDebt()` | Everything the city owes, including what it is overdrawn and what it owes the central bank in advances. |
| 2337 | 7 | `public double getIndexationOwed()` | What the linked bonds owe past their face today (CD5): each one's face times how far its ratio is over 1 - nothing for a ratio at or under 1, because the deflation floor means the face is owed whatever the index did. |
| 2356 | 3 | `public boolean retire(Debt debt)` | Takes one bond off the books. |
| 2361 | 7 | `public double getTotalMarketValue()` | What every outstanding bond would cost to buy back today: marketValue() of each, every payment at its own month's factor on the curve. |
| 2381 | 12 | `private double spreadFor(double debt, double annualCapacity)` | What one measure adds to the rate: a linear ramp, then flat. |
| 2417 | 3 | `private double priceAt(double debt)` | The curve itself: a floor, plus up to ten points from each measure. |
| 2426 | 4 | `public double rateOwing(double debt, double soldAtHome)` | The city's rate with this much owed, this much of it paper sold at home today (UX15): updateInterest()'s own arithmetic, with the floor the central bank's share of all the paper makes once that paper is on the books (... |
| 2432 | 3 | `public double floorOwing(double soldAtHome)` | The floor with this much more of the city's paper sold at home: floorRate() with nothing sold (UX15). |

### THE CURVE (0.7.1) (lines 2436-2583)

| line | len | member | says |
|---:|---:|---|---|
| 2525 | 8 | `public static double termPremium(int months)` | What a lender adds for tying money up this many months, before the central bank compresses any of it. |
| 2547 | 7 | `public double compression(int months)` | What the central bank's holdings take off the premium at this many months: the premium, times the share of the city's term paper it actually holds (not its target) over CentralBank.FULL_COMPRESSION_SHARE, times Centra... |
| 2562 | 5 | `public double compressionAt(double share, int months)` | ...at a share of the term paper of the caller's (0.7.36): what holding `share` would take off the premium at this many months, compression()'s rule with the share given - the Policy tab's holdings dial, whose thirty-y... |
| 2574 | 3 | `public double curveRateAtShare(int months, double share)` | The curve at a maturity with the central bank holding `share` of the term paper (0.7.36): curveRate()'s credit judgement and premium, less compressionAt() that share - the thirty-year rate "once the book has moved" to... |
| 2579 | 4 | `private double termShapeAt(double share, int months)` | The premium less the compression at a central-bank share of the term paper: the curve's shape over the short end. |

### the expectations the curve is built from (CD1) (lines 2584-2909)

| line | len | member | says |
|---:|---:|---|---|
| 2604 | 4 | `public void strikeExpectations(double inflationNow, double expectedInflation)` | Strikes the two figures the curve's expected dial is built from: the inflation the rule reads (this month's) and the inflation the city expects (where it settles). |
| 2610 | 3 | `public boolean isStruck()` | True once the curve's expectations have been struck and are numbers. |
| 2615 | 1 | `public double getStruckInflation()` | The inflation the rule read when the month struck the curve's expectations, a fraction a year; NaN unstruck. |
| 2618 | 1 | `public double getStruckExpected()` | ...and the inflation the city expected then; NaN unstruck. |
| 2631 | 3 | `public double ruleNow()` | WHAT THE RULE WOULD SET THE DIAL TO AT TODAY'S INFLATION (CD6): the rule the market expects the dial to close on (YieldCurve.expectedPath()'s R(0)), advisedPolicyRate() at the inflation the month struck; the dial itse... |
| 2641 | 3 | `public double settledDial()` | ...and where the market expects the dial to settle (CD6): the rule at the inflation the city expects it to settle at, which the path approaches with the gap closed (expectedPath()'s limit); the dial when nothing is st... |
| 2654 | 4 | `public boolean isTied()` | IS THE DIAL TIED TO THE ANCHOR'S RATE (XR5, PRICE ON THE TIED PATH)? |
| 2660 | 3 | `public void setTiedSource(java.util.function.BooleanSupplier source)` | Hands the manager whether the city's dial is tied to its anchor's rate (Game: the peg is the regime in force), so it can price the tied path without knowing the currency. |
| 2667 | 3 | `public void setTieMoneySource(java.util.function.Supplier<String> source)` | Hands the manager the code of the money the peg is kept in (Game: ForeignAccounts.getPegAnchorCode(), WN4b), so the tied dial reads that money's central bank's rate. |
| 2674 | 4 | `public String tieMoney()` | The money the dial is tied to (WN4b): the peg's anchor's code while the dial is tied (isTied()); null when it is not, or nobody handed a source. |
| 2680 | 3 | `public double tieRate()` | The rate the tied dial stands over (WN4b): the world's rate in the anchor's money, worldRate(tieMoney()) - the US's for a peg to the US$ and for a dial not tied, to the bit. |
| 2693 | 9 | **type** `private static final class PathEntry` | The expected dial's path and the curve built on it are CACHED, because marketValue() runs for every piece several times a month and quoteRate() walks a fixed point that builds a curve in each pass. |
| 2697 | 4 | `PathEntry(double floor, double inflation, double expected, double target, double tie, double shadow, double neutral, Strictness...` _(in DebtManager.PathEntry)_ |  |
| 2703 | 9 | **type** `private static final class CurveEntry` |  |
| 2707 | 4 | `CurveEntry(double[] path, double gdpSpread, double revenueSpread, double ceiling, double share, YieldCurve curve)` _(in DebtManager.CurveEntry)_ |  |
| 2716 | 3 | `private static boolean same(double a, double b)` |  |
| 2729 | 27 | `private double[] pathFor(double floor)` | The dial the market expects from this floor: the rule's path from the struck expectations, or the floor held flat when nothing is struck - and since XR5, with the dial tied to its anchor's rate (isTied(), a peg), the ... |
| 2764 | 16 | `private YieldCurve curveAt(double debt)` | The curve this debt would be priced on: the expected dial plus the credit judgement at this debt (spreadFor() on a year of output and a year of tax, clamped at the ceiling), the shape the term premium and the central ... |
| 2782 | 3 | `public YieldCurve curve()` | THE CURVE (CD1): the city's own, on what it owes now - a discount factor for every month to fifty years. |
| 2792 | 3 | `public double curveRate(int months)` | THE CURVE: what the city's paper of this many months is worth to a lender today - the zero rate at that maturity, on what the city owes now: the compounded forward rates of the dial the market expects, plus the shape. |
| 2797 | 27 | `public double bankCollateralValue()` | Current market value of the commercial bank's government collateral, excluding every other holder. |
| 2835 | 3 | `public double marketValue(Debt paper)` | What this paper would fetch today: the present value of what it still owes, EACH PAYMENT AT ITS OWN MONTH'S FACTOR (CD1) - the city's curve() for its own paper, the world's (worldCurveAt()) for a dollar bond since 0.7... |
| 2840 | 13 | `private double marketValue(Debt paper, YieldCurve domestic, CallTree callable)` | The same price with a domestic curve and callable tree read for this operation. |
| 2862 | 4 | `private double callableValue(LongTermBond bond, YieldCurve curve, double[] flows)` | A callable bond's value (CD4): what the tree prices its remaining payments at on today's curve, with the city's right to call it at its principal from the first call month on (LongTermBond.monthsToFirstCall()), at the... |
| 2867 | 6 | **type** `private static final class TreeEntry` |  |
| 2871 | 1 | `TreeEntry(YieldCurve curve, double sigma, CallTree tree)` _(in DebtManager.TreeEntry)_ |  |
| 2883 | 7 | `private CallTree treeOn(YieldCurve curve, double sigma, int months)` | The tree fitted to this curve at this volatility, long enough for a schedule of this many months: built once and kept while the curve (one object while its inputs stand, curveAt()) and the volatility stand, and refitt... |
| 2897 | 4 | `public double rateVolatility()` | The volatility of the city's short rate, a year, that a callable piece is valued at: Game's measure of its own history (Game.rateVolatility(), handed in with setRateVolatility()), the floor (CallTree.RATE_VOL_FLOOR) f... |
| 2903 | 4 | `public void setRateVolatility(java.util.function.DoubleSupplier source)` | Hands the manager the city's volatility, so it can value a callable piece without knowing the city's history. |

### the price index, and the paths a floater and a linker are priced on (CD5) (lines 2910-3032)

| line | len | member | says |
|---:|---:|---|---|
| 2917 | 4 | `public double priceIndexLevel()` | The city's price index now (PriceIndex.getIndex()), as a linked bond is indexed on it: what Game hands in with setPriceIndexSource(), read afresh each time so a reloaded index is the one read. |
| 2923 | 3 | `public void setPriceIndexSource(java.util.function.DoubleSupplier source)` | Hands the manager the price index, so it can index a linked bond without knowing the city's prices. |
| 2940 | 27 | `public double[] expectedPolicyPath()` | THE DIAL THE MARKET EXPECTS FROM THE POLICY RATE, t = 0 the dial now (CD5): what a floating-rate note's coupons are priced on - the same expected path the curve is built on (YieldCurve.expectedPath()), started from th... |
| 2968 | 7 | **type** `private static final class GrowthEntry` |  |
| 2971 | 3 | `GrowthEntry(double inflation, double expected, double target, double[] growth)` _(in DebtManager.GrowthEntry)_ |  |
| 2986 | 19 | `public double[] expectedInflationGrowth()` | THE PRICE INDEX THE MARKET EXPECTS, month by month (CD5): entry j is the growth of the index in the month j months ahead, (1 + pi(j))^(1/12), with pi(j) = expected + (now - expected) x e^(-j / Expectations.ADAPT_MONTH... |
| 3012 | 7 | `public double[] pricingFlows(Debt paper)` | The payments the market prices a piece on (CD5): a floating-rate note's coupons at the dial it expects (expectedPolicyPath()), a linked bond's on the index it expects (expectedInflationGrowth(), the next payment on th... |
| 3028 | 4 | `public double realYieldOf(InflationLinkedBond paper)` | The real yield of a linked bond at its market value (CD5): the known schedule - the real coupon on the principal as the index stands now, held flat, and the indexed principal at the end - solved for the yield that mak... |

### the call (CD4, spec-city-debt.md section 6.4) (lines 3033-3165)

| line | len | member | says |
|---:|---:|---|---|
| 3042 | 4 | `public static double callSavingOn(YieldCurve curve, Debt paper, double fee)` | The present value a call would save, per the study: the line's remaining payments at this curve, as a bond that cannot be called, less what the call pays (its principal) and less what selling the paper again costs (th... |
| 3048 | 3 | `public double callSaving(Debt paper, double fee)` | callSavingOn() the city's curve. |
| 3053 | 3 | `public static boolean worthCalling(double saving, double principal)` | True when a saving passes CallTree.WORTH_CALLING of the principal called (D24). |
| 3057 | 6 | **type** `private static final class WorldEntry` |  |
| 3061 | 1 | `WorldEntry(double rate, double floor, YieldCurve curve)` _(in DebtManager.WorldEntry)_ |  |
| 3080 | 3 | `public YieldCurve worldCurveAt(double shortRate)` | THE WORLD'S CURVE as a YieldCurve (CD1): the world's short rate held flat, and the term premium table (termPremium()) on top - the one definition of what a dollar payment this many months away is discounted by, for th... |
| 3093 | 8 | `public YieldCurve worldCurveAt(String code, double shortRate)` | ...in a money of the eight (CD9, 2026-11-08), floored at THAT money's own policy rate (worldRate(code)), not at the city's MIN_RATE: the city's floor is the cheapest it will lend at home, and a franc sold abroad at 0.... |
| 3103 | 3 | `public double foreignFactor(int months)` | What a dollar payment this many months away is discounted by: (1 + foreignCurveRate(months)/12)^(-months), on worldCurveAt(foreignRate()). |
| 3108 | 3 | `public double foreignFactor(String code, int months)` | ...in a money of the eight (CD8): on worldCurveAt(code, foreignRate(code)), that money's level. |
| 3113 | 9 | `public double yieldOf(Debt paper)` | The yield to maturity of a piece on the price a buyback pays: a RESULT of marketValue(), not the rate it was priced at (CD1). |
| 3124 | 4 | `public double priceOfPar(Debt paper)` | Where a piece trades against par, as a percentage of what is still owed on it: marketValue() over its outstanding principal x 100; 0 when nothing is owed. |
| 3143 | 12 | `public double valueOfAPoint(Debt paper)` | WHAT A POINT MOVES (CD6): what the piece's worth falls by if every rate on its curve (the world's for dollar paper, as marketValue() uses) rises a point, A_POINT - its pricing flows (pricingFlows()) worth at the curve... |
| 3161 | 4 | `public double durationOf(Debt paper)` | ...and the piece's duration, in years (CD6): valueOfAPoint() over its worth and the point, V / (marketValue x A_POINT) - the finite difference, the one definition. |

### what the month's close keeps for the debt screens (CD6, spec-city-debt.md section 7) (lines 3166-3322)

| line | len | member | says |
|---:|---:|---|---|
| 3190 | 1 | `void setRecordingForTest(boolean on)` |  |
| 3197 | 9 | `public void recordTheBook(int month)` | Records the month's close: every piece's price against par and its carrying value per 100 of what is owed (Debt.recordPath()), then the curve (the zero rates at CURVE_TENORS, the dial and the world's rates) in the cur... |
| 3207 | 17 | `private void recordCurve(int month)` |  |
| 3226 | 6 | `private double[] curveRowAgo(int months)` | The row recorded this many months before the newest, or null when none was: the book is read by the month, not by place. |
| 3234 | 4 | `public double[] curveMonthsAgo(int months)` | The city's zero rates at CURVE_TENORS as the curve stood this many months before the newest month recorded (0 the newest); null when that month was not kept - none recorded, or more than CURVE_KEPT - 1 months back. |
| 3240 | 4 | `public double[] worldCurveMonthsAgo(int months)` | ...and the world's, at the same tenors (foreignCurveRate()); null likewise. |
| 3246 | 4 | `public double policyRateMonthsAgo(int months)` | ...and the dial that month; NaN when that month was not kept. |
| 3252 | 1 | `public int curveBookSize()` | How many months the curve book holds. |
| 3255 | 5 | `double[][] curveBookToSave()` | The curve book as a save carries it: a copy, one row a month, oldest first - [month, dial, the city's rates, the world's]. |
| 3262 | 12 | `void restoreCurveBook(double[][] saved)` | ...and put back by a load; null (an older save) or a row of the wrong length (a changed tenor list) is not kept, and the book is built afresh from the next close. |
| 3276 | 3 | `public static boolean isTermPaper(Debt paper)` | True for the city's own term paper - serial and term, not the notes: what the central bank's dial holds. |
| 3281 | 5 | `public double termPrincipal()` | The city's own term paper outstanding, at face: the base of the holdings dial. |
| 3288 | 9 | `public double centralBankShareOfTerm()` | The share of it the central bank holds - the compression's measure. |
| 3308 | 3 | `public double centralBankShareOfPaper()` | The central bank's share of ALL the city's own paper outstanding, at face, every maturity - the notes it never buys in the denominator - the floor's measure (0.7.15, floorRate()). |
| 3313 | 9 | `private double centralBankShareWith(double soldAtHome)` | ...with this much more of the city's own paper sold at home, at face, none of it to the central bank, which never bids (UX15). |

### who holds it (0.7.1) (lines 3323-3338)

| line | len | member | says |
|---:|---:|---|---|
| 3326 | 5 | `public double householdPrincipal()` | What the city's households hold of its own paper, at face. |
| 3333 | 5 | `public double centralBankPrincipal()` | ...the central bank, at face. |

### the central bank's book, for its page (CBK1) (lines 3339-3552)

| line | len | member | says |
|---:|---:|---|---|
| 3350 | 4 | `public static int ladderRung(int monthsLeft)` | The rung of the ladder a piece with this many months left falls on, 0 to CENTRAL_BANK_LADDER.length. |
| 3356 | 5 | `public double centralBankValueOf(Debt paper)` | What the central bank's share of a piece would fetch today: marketValue() pro rata to its share of what is owed. |
| 3363 | 8 | `public double[] centralBankLadder(boolean atMarket)` | Its holdings by rung of the ladder (ladderRung()), at face or at market: CENTRAL_BANK_LADDER.length + 1 figures, adding to centralBankPrincipal() at face. |
| 3373 | 8 | `public double[] centralBankCarriedLadder()` | ...and what it carries each rung at (CBAC1): the face less its own discount on every line there, its paper at amortised cost. |
| 3383 | 5 | `public double centralBankMarketValue()` | Its whole book at market: what the market would pay for every share it holds today. |
| 3393 | 3 | `public double centralBankMarkGain()` | ...and the gain (a loss negative) the market shows on it against what it carries it at, unbooked: centralBankMarketValue() less its amortised cost, the face less its own discount on every line (CBAC1; against face unt... |
| 3402 | 5 | `public double centralBankUnearnedDiscount()` | CBAC1: the central bank's own discount on its paper, every line's, signed (a premium below nothing): its face less what it carries it at. |
| 3409 | 10 | `public double centralBankMonthsLeft()` | Its holdings' average months left, weighted by face; 0 holding nothing. |
| 3421 | 5 | `public double firmPrincipal()` | ...the businesses, at face (CD2, slice 4). |
| 3428 | 5 | `public double worldPrincipal()` | ...the world, at face (CD2, slice 5). |
| 3435 | 5 | `public double bankPrincipal()` | ...and the commercial bank: the domestic principal less the other four. |
| 3448 | 5 | `public double bankBook()` | ...of which the paper the bank has PAID for: what its book carries. |
| 3455 | 15 | `public double[] bookValues()` | Each holder's book at the curve: 0 the households, 1 the central bank, 2 the bank, 3 the businesses, 4 the world. |
| 3476 | 4 | `public double householdBookRatio()` | The households' book at market over its face: ONE RATIO A MONTH, which is what their paper counts for in their net worth and what the desk pays them for it. |
| 3487 | 4 | `public double firmBookRatio()` | The businesses' book at market over its face (CD2, slice 4): the households' twin, ONE RATIO A MONTH - what a dollar of face of their paper is worth, what the desk pays them for it. |
| 3493 | 10 | `public double firmBookYield()` | What the businesses' paper yields at today's curve: the households' twin, weighted by what the businesses hold of each piece; the short rate when they hold none. |
| 3510 | 4 | `public double worldBookRatio()` | The world's book at market over its face (CD2, slice 5): the households' twin, one ratio a month - what a dollar of face of the paper it holds is worth at the curve, which is what the auction counts of it beside its h... |
| 3516 | 10 | `public double householdBookYield()` | What the households' paper yields at today's curve (each piece's yieldOf(), its yield to maturity on the price a buyback pays), weighted by what they hold of each piece; the short rate when they hold none. |
| 3534 | 8 | `public double bankUnearnedDiscount()` | The discount the bank has not yet earned on what it holds: every piece's unaccreted remainder, in the share of its principal the bank holds. |
| 3546 | 1 | `public double getAccretedForBank()` |  |
| 3551 | 1 | `public double getAccretedForCentralBank()` |  |

### THE RATE, TAKEN APART - for the Finances screen and nothing else. (lines 3553-3860)

| line | len | member | says |
|---:|---:|---|---|
| 3579 | 5 | `public double rateAtPolicy(double policy)` | What the city would be quoted if the policy rate were this instead. |
| 3591 | 1 | `public double baseComponent()` | The floor everybody pays: the policy rate, or the bank's cost of funds if that is higher - on the share of the city's paper the bank and the households hold, since 0.7.15; the central bank's share is priced at the pol... |
| 3594 | 1 | `public double gdpSpread()` | What the debt costs against the size of the economy. |
| 3597 | 1 | `public double revenueSpread()` | ...and against what the city can actually collect. |
| 3600 | 3 | `public double gdpStress()` | How much of the worst case each measure has used up, 0 to 1. |
| 3604 | 3 | `public double revenueStress()` |  |
| 3609 | 1 | `public double overTheWorld()` | What the city's own rate is over the world's (0.7.36): the short end against worldRate() - the difference hot money follows. |
| 3612 | 1 | `public double overTheWorldAt(double policy)` | ...at a policy rate of the caller's: rateAtPolicy() against the world's. |
| 3615 | 1 | `public static double maxSpreadPerMeasure()` | The most either measure can add on its own. |
| 3618 | 1 | `public static double fullStressMultiple()` | Years of GDP, or of revenue, at which a measure has said all it can. |
| 3621 | 1 | `public double annualCapacityGdp()` | A year of output, as the market is pricing it. |
| 3624 | 1 | `public double annualCapacityRevenue()` | ...and a year of tax, likewise. |
| 3627 | 3 | `public boolean atCeiling()` | True when the quoted rate is pinned at the top of the curve. |
| 3642 | 3 | `public double expectedDialOver(int months)` | The dial the market expects, averaged over this many months, and nothing else in the rate: the compounded forwards less the credit spread. |
| 3647 | 3 | `public double creditSpread()` | What the credit judgement adds to the forward, as the curve carries it: the two spreads, or the room under the ceiling if less - the same in every month, the middle term of curveRate(m) == expectedDialOver(m) + credit... |
| 3652 | 3 | `public double expectedDialIn(int monthsAhead)` | The dial the market expects this many months ahead (0 this month: the floor). |
| 3700 | 3 | `public double floorRate()` | What a spotless city pays: the policy rate - since 0.7.0, see THE FLOOR IS REAL NOW - but never less than the money costs the bank that lends it. |
| 3711 | 3 | `private double floorAt(double policy)` | ...at a policy rate of the caller's: the one definition floorRate() and rateAtPolicy() both read, so the Policy tab's "what moving the dial does" splits the floor as the market does. |
| 3716 | 6 | `private double floorAt(double policy, double share)` | ...at this share of the city's paper in the central bank's hands. |
| 3730 | 3 | `public double bankFloorRate()` | The bank's floor, unsplit: the policy rate, or the bank's cost of funds plus Bank.MIN_MARGIN if that is higher - what the share of the city's paper the central bank does not hold is priced at, and the whole floor unti... |
| 3735 | 3 | `public double ceilingRate()` | What a hopeless one pays - both measures maxed out. |
| 3746 | 10 | `public void updateInterest()` | Re-prices the standing rate off what the city owes right now. |
| 3777 | 3 | `public double quoteRate(double requested, java.util.function.DoubleUnaryOperator faceOf)` | What a NEW loan of this size would cost - priced with itself included. |
| 3789 | 3 | `public double quoteRate(double requested, java.util.function.DoubleUnaryOperator faceOf, int months)` | ...at a maturity (0.7.1): the same fixed point, read as the curve's zero rate for that many months (none: the short rate). |
| 3794 | 3 | `public double quoteRate(double requested)` | Straight-line version for instruments whose face value IS the request. |
| 3799 | 3 | `public double quoteRate(double requested, int months)` | ...at a maturity. |
| 3818 | 11 | `public YieldCurve quoteCurve(double requested, java.util.function.ToDoubleFunction<YieldCurve> faceOf)` | THE CURVE A NEW LOAN IS PRICED ON, with itself included (CD1): the fixed point quoteRate() walks, returned as the whole curve instead of one rate read off it. |
| 3831 | 3 | `public YieldCurve quoteCurve(double faceIsRequest)` | ...for an instrument whose face value IS the request: one pass, the loan priced in. |
| 3850 | 10 | `private double debtAfterProceedsOf(double received)` | The debt the loan lands ON TOP OF - which is not simply what is owed now. |

### WHAT THE AUCTION STARTS FROM, AND WHERE A SALE GOES (CD2) (lines 3861-3891)

| line | len | member | says |
|---:|---:|---|---|
| 3877 | 3 | `public double fairYield(Auction.Kind kind, int months, double extraFace)` | The yield an auction of this paper starts from - fair (spec-city-debt.md section 4): what the curve says the paper is worth with `extraFace` of new debt on the books (quoteCurve(): the issue is priced into the credit ... |
| 3882 | 9 | `public static double fairYieldOn(YieldCurve curve, Auction.Kind kind, int months)` | ...read off a curve already in hand: the one the sale is priced on (Game.runAuction() asks quoteCurve() once and reads both from it). |

### FAIR AT THE SALE, FOR A FLOATER AND A LINKER (CD5, spec-city-debt.md (lines 3892-4054)

| line | len | member | says |
|---:|---:|---|---|
| 3910 | 8 | `public static double fairMargin(YieldCurve curve, double[] policyPath, int months)` | The margin over the policy rate that prices a floating-rate note of these months at 100 on this curve: each coupon at the dial the path expects when it is paid (FloatingRateNote.flowsFor()), the face at the end, found... |
| 3932 | 8 | `public static double fairRealCoupon(YieldCurve curve, double[] growth, int months)` | The real coupon that prices a NEW inflation-linked bond of these months at 100 on this curve: the first payment on a ratio of 1, each later month's grown by the growth the market expects (InflationLinkedBond.ratiosFor... |
| 3942 | 3 | `public double fairMargin(int months, double extraFace)` | fairMargin() on the curve a sale of `extraFace` is priced on and the dial the market expects now: the Borrow page's term column. |
| 3947 | 3 | `public double fairRealCoupon(int months, double extraFace)` | fairRealCoupon() on the curve a sale of `extraFace` is priced on and the index the market expects now. |
| 3957 | 4 | `public double breakevenInflation(int months, double extraFace)` | The inflation a linked line prices in (CD5): the nominal par yield of this term less the real coupon that prices a linked bond at 100 - the breakeven the market's two lines disagree by. |
| 3969 | 3 | `public double parYield(int months, double extraFace)` | The nominal coupon a new bullet bond of these months sells at par for (CD6): the par yield of the curve a sale of `extraFace` is priced on, YieldCurve.parYield() - the figure breakevenInflation() takes fairRealCoupon(... |
| 3984 | 6 | `public static double amortizingParYield(YieldCurve curve, int years)` | The one coupon that prices an amortizing bond of these years at 100 on a curve: every payment of its schedule at its own month's factor. |
| 4000 | 3 | `public Debt benchmarkLine(int years)` | The bond line a sale at this term goes into (spec-city-debt.md section 2.2, D6, D14): the city's own LongTermBond - not dollar paper, and not a callable one (CD4: a sale that is not callable never reopens a line that ... |
| 4010 | 13 | `public Debt benchmarkLine(int years, boolean callable)` | ...of a callable sale (CD4): a callable sale reopens only a callable line of the same term whose first call sits as far from its start as the sale's would (CallTree.firstCallYears()), and a sale that is not callable n... |
| 4024 | 4 | `public void clearDebts()` |  |
| 4029 | 4 | `public void setDebt(List<Debt> debts)` |  |
| 4036 | 4 | `static { ... }` |  |
| 4042 | 11 | `public void redenominate(double scale)` | The city's debt book, in the new unit. |

