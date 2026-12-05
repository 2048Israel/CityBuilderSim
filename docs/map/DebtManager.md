# DebtManager.java - 4,105 lines · 334 methods · 55 constants · model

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
| 128 | · THE RULE SMOOTHS (ASH2, 2026-11-28) |
| 276 | · WHAT THE AUTOPILOT AIMS AT, AND THE DIAL UNDER A PEG (XR2, 2026-10-22) |
| 420 | · the rule's own neutral (ASH2-N, 2026-12-02) |
| 673 | · HOW STRICT (0.7.52) |
| 1171 | THE RATE THE FOREIGN PAPER IS VALUED AT |
| 1404 | WHAT THE WORLD CHARGES, AND WHEN IT STOPS ANSWERING |
| 2053 | · THE CITY'S BOOKS, IN TOTAL (CD3, spec-city-debt.md section 5) |
| 2159 | · WHAT THE FINANCES TAB DRAWS THE DEBT FROM (0.7.32) |
| 2487 | THE CURVE (0.7.1) |
| 2635 | · the expectations the curve is built from (CD1) |
| 2961 | · the price index, and the paths a floater and a linker are priced on (CD5) |
| 3084 | · the call (CD4, spec-city-debt.md section 6.4) |
| 3217 | · what the month's close keeps for the debt screens (CD6, spec-city-debt.md section 7) |
| 3374 | · who holds it (0.7.1) |
| 3390 | · the central bank's book, for its page (CBK1) |
| 3604 | THE RATE, TAKEN APART - for the Finances screen and nothing else. |
| 3912 | · WHAT THE AUCTION STARTS FROM, AND WHERE A SALE GOES (CD2) |
| 3943 | · FAIR AT THE SALE, FOR A FLOATER AND A LINKER (CD5, spec-city-debt.md |

## Enum constants

| line | constant | says |
|---:|---|---|
| 319 | `DebtManager.Aim.INFLATION` |  |
| 319 | `DebtManager.Aim.CURRENCY` |  |
| 319 | `DebtManager.Aim.MIX` |  |
| 319 | `DebtManager.Aim.GOLD` |  |
| 735 | `DebtManager.Strictness.VERY_LOOSE` |  |
| 736 | `DebtManager.Strictness.LOOSE` |  |
| 737 | `DebtManager.Strictness.STANDARD` |  |
| 738 | `DebtManager.Strictness.STRICT` |  |
| 739 | `DebtManager.Strictness.VERY_STRICT` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `DebtManager.MIN_POLICY_RATE` | `.0` | The floor of the dial: no central bank sets a negative nominal rate by typing one. |
| 72 | `DebtManager.MAX_POLICY_RATE` | `1.00` | The top of the dial, 100% a year since 0.7.2 (25% before): a bound that never binds in play, kept so a typo cannot set 2,500%. |
| 173 | `DebtManager.RULE_HALF_LIFE` | `PolicyRates.RULE_HALF_LIFE` | The months for the rule's shadow to close half its gap to the rule's rate: the world's banks' (PolicyRates.RULE_HALF_LIFE; an estimated rule's quarterly smoothing of about 0.8, Clarida, Gali and Gertler 2000). |
| 176 | `DebtManager.RULE_STEP` | `PolicyRates.STEP` | The step the dial moves in under the rule, and the grid it stands on: a quarter point, the world's banks' (PolicyRates.STEP). |
| 179 | `DebtManager.RULE_CLOSE` | `1 - StrictMath.pow(.5, 1.0 / RULE_HALF_LIFE)` | The share of its gap to the rule's rate the shadow closes in a month: one less 0.5 to the 1 over RULE_HALF_LIFE. |
| 325 | `DebtManager.CURRENCY_WEIGHT` | `.25` | A quarter point of rate for each 1% the D$ sits past its target: the open-economy Taylor rule's weight on the exchange rate (the study's star 13, R39). |
| 328 | `DebtManager.GOLD_DEFENCE` | `.10` | The most the dial stands over the US's rate to defend the gold, a fraction a year (10 points; est.: inside the probe's K 10 and K 25, spec-gold-money 3.2). |
| 331 | `DebtManager.GOLD_DEFENCE_FROM` | `2 * ForeignAccounts.COVER_RATIO` | The gold cover the defence starts from: twice the legal floor, where the spread is nothing; it reaches GOLD_DEFENCE at the floor itself. |
| 418 | `DebtManager.NEUTRAL_RATE` | `.03` | Where the rule's neutral opens, at the default 2% target, and where an old save's opens: a one-point real rate, the rule's fixed neutral until ASH2-N (ruleRate() adds the target's distance from the default since 0.7.4... |
| 480 | `DebtManager.NEUTRAL_LEARNING` | `1.0 / 120` | The share of the month's answered miss the rule's neutral moves by (ASH2-N): 1/120, a time constant of five years at phi 1.5 and 0.23 points a year at main's 2.3-point miss, about the FOMC's longer-run dot's 1.75 poin... |
| 483 | `DebtManager.NEUTRAL_REAL_FLOOR` | `0` | The lowest neutral real rate the city's estimate takes (ASH2-N): none, so the rule never sets less than the target on target, and a deflation the floor cannot answer cannot talk it lower. |
| 486 | `DebtManager.NEUTRAL_REAL_CEILING` | `.04` | The highest neutral real rate the city's estimate takes (ASH2-N): 4%, twice Taylor's 1993 2% and twice the replays' 2.1%, a bound on the estimate rather than a figure from the world (est.). |
| 489 | `DebtManager.NAIRU_SMOOTHING` | `1.0 / 120` | How fast the labour gate's unemployment trend proxy follows the rate: 1/120 of the gap a month, a ten-year one-sided smoother (est., not an identified NAIRU). |
| 492 | `DebtManager.LABOUR_GAP_BAND` | `.002` | The labour signal begins past 0.2 percentage points of trend minus unemployment, so a quarter-point opposing gap vetoes learning; its edge is neutral (est.). |
| 495 | `DebtManager.NEUTRAL_INFLATION_BAND` | `.0005` | The persistent inflation signal begins past 0.05 percentage points of year-over-year headline minus target, half a tenth-point reporting step; its edge is neutral (est.). |
| 498 | `DebtManager.NEUTRAL_OVERRIDE_GAP` | `.01` | A year-over-year miss must exceed one percentage point to override opposing labour after a full year, retaining material deviations while the reviewer's exact one-point miss stays at the neutral edge (est.). |
| 501 | `DebtManager.NEUTRAL_OVERRIDE_MONTHS` | `12` | The large annual miss must persist in one direction through twelve consecutive rule months before it overrides labour (est.). |
| 618 | `DebtManager.DEFAULT_INFLATION_TARGET` | `.02` | Where the inflation target opens, and what a save from before the dial reads: two per cent, the constant it was until 0.7.4. |
| 621 | `DebtManager.MAX_INFLATION_TARGET` | `.20` | The top of the target's dial: 20% a year, Jerus's number (0.7.15: "inflation target can be higher tgan 10%, up yo 20%"); it was 10% from 0.7.4. |
| 624 | `DebtManager.MIN_INFLATION_TARGET` | `0` | The bottom of the target's dial: stable prices to the letter - no central bank aims at falling ones. |
| 671 | `DebtManager.TAYLOR_WEIGHT` | `1.5` | How hard the advised rate reacts to inflation missing its target, at Standard - since 0.7.52 the dial beside the target sets another, never as little as one (HOW STRICT, below). |
| 722 | `DebtManager.STRICTEST_AIM` | `Expectations.TOLERANCE` | How far under the target the very strict bank aims, a fraction a year: Expectations.TOLERANCE, the furthest under it inflation can sit and still count as on target - so hitting the aim costs no trust. |
| 725 | `DebtManager.LOOSEST_BAND` | `2 * Expectations.TOLERANCE` | The band over the target the very loose bank lets be, a fraction a year (either side of it until 0.7.81; under it, it cuts as Standard does): twice Expectations.TOLERANCE, so its top is a miss trust counts and the ban... |
| 728 | `DebtManager.STRICTEST_WEIGHT` | `2.0` | The very strict bank's weight on the gap from its aim: TAYLOR_WEIGHT's margin over one, doubled. |
| 731 | `DebtManager.LOOSEST_WEIGHT` | `1.25` | The very loose bank's weight on the gap past its band: TAYLOR_WEIGHT's margin over one, halved - still over one (the Taylor principle). |
| 1036 | `DebtManager.MAX_SPREAD_PER_MEASURE` | `0.05` | The most either measure alone can add to the rate. |
| 1071 | `DebtManager.FULL_STRESS_MULTIPLE` | `150` | Debt, as a multiple of a year of the thing, at which a measure maxes out. |
| 1074 | `DebtManager.MIN_RATE` | `0.005` | The cheapest money the market will ever offer, whatever the books say (public since CD1: YieldCurve clamps every forward at it). |
| 1077 | `DebtManager.MIN_FOREIGN_COUPON` | `0` | The lowest coupon a foreign bond is struck at (CD9, 2026-11-08): 0%, as the zero-coupon issues of 2015-22 were; a yield under it is paid in the price, the bond selling over par. |
| 1080 | `DebtManager.QUOTE_ITERATIONS` | `6` | How many times to walk the face-value/rate fixed point. |
| 1438 | `DebtManager.WORLD_BASE_RATE` | `.02` | The world's price of money where the city has no world file (and where its world is quieted for the D$): 2%, deliberately below the city's own floor. |
| 1450 | `DebtManager.MAX_COUNTRY_PREMIUM` | `.16` | What the world adds on top of that, at the city's very worst. |
| 1453 | `DebtManager.FULL_STRESS_EXPORT_YEARS` | `8` | USD debt at this many years of exports, and the solvency term maxes out. |
| 1460 | `DebtManager.FULL_STRESS_SERVICE_SHARE` | `.25` | A year's USD bill at this share of a year's exports, and the service term maxes out. |
| 1463 | `DebtManager.SOLVENCY_WEIGHT` | `.60, SERVICE_WEIGHT =.40` | How the two halves of country risk are weighted. |
| 1466 | `DebtManager.WINDOW_SHUT_EXPORT_YEARS` | `14` | Above this many years of exports the window shuts outright. |
| 1469 | `DebtManager.WINDOW_SHUT_SERVICE_SHARE` | `.45` | ...and above this share of exports going out in service, likewise. |
| 1472 | `DebtManager.DEFAULT_SCAR` | `.10` | What a default abroad adds to the premium the day it happens. |
| 1475 | `DebtManager.SCAR_DECAY` | `.9885` | ...and how much of the scar is left after each month. |
| 2098 | `DebtManager.BOOK_KINDS` | `{ "NOTE", "SERIAL", "TERM", "FLOAT", "LINKED" }` | The kinds of paper the interest is booked by, as Debt.getType() calls them: the notes, the serial bonds, the bonds, the floaters, the linkers. |
| 2258 | `DebtManager.LADDER_YEARS` | `12` | How many calendar years the ladder draws before it totals the rest as "later". |
| 2261 | `DebtManager.LADDER_KINDS` | `{ "NOTE", "SERIAL", "TERM" }` | The ladder's instruments, in its order: what Debt.getType() calls each, short to long. |
| 2550 | `DebtManager.TERM_PREMIUM_10Y` | `.0050` | The premium on ten-year money, in points of annual rate: Jerus's numbers to settle, roughly half a point at ten years. |
| 2553 | `DebtManager.TERM_PREMIUM_20Y` | `.0090` | ...on twenty-year money. |
| 2556 | `DebtManager.TERM_PREMIUM_30Y` | `.0115` | ...on thirty-year money. |
| 2559 | `DebtManager.TERM_PREMIUM_40Y` | `.0135` | ...on forty-year money. |
| 2562 | `DebtManager.TERM_PREMIUM_50Y` | `.0150` | ...on fifty-year money, and on anything longer: the long end, a point and a half over the dial. |
| 2565 | `DebtManager.TERM_PREMIUM` | `{ TERM_PREMIUM_10Y, TERM_PREMIUM_20Y, TERM_PREMIUM_30Y, TERM_PREMIUM_40Y, TER...` | The table, at 10, 20, 30, 40 and 50 years: the curve's points (40 is no longer a term a bond is sold at, CD2, but it still shapes the line between 30 and 50). |
| 3181 | `DebtManager.A_POINT` | `0.01` | A point on the curve (CD6): the rise in every rate that valueOfAPoint() prices a piece at, 1% a year. |
| 3228 | `DebtManager.CURVE_TENORS` | `{ 3, 6, 12, 24, 60, 120, 240, 360, 480, 600 }` | The maturities, in months, the curve is drawn and kept at: three months to fifty years. |
| 3231 | `DebtManager.CURVE_KEPT` | `25` | The months of the curve kept: today, a year ago and two years ago. |
| 3234 | `DebtManager.CURVE_ROW` | `2 + 2 * CURVE_TENORS.length` | A curve-book row: the month, the dial, the city's zero rate at each of CURVE_TENORS, the world's at each. |
| 3398 | `DebtManager.CENTRAL_BANK_LADDER` | `{ 12, 24, 60, 120 }` | The ladder's rungs, in months left: a piece falls on the first rung it is no longer than, and past the last on one more. |
| 3971 | `DebtManager.FAIR_COUPON_STEPS` | `100` | The halvings of the bisection above: far past what a double keeps of a bracket of one unit of yield. |
| 4085 | `DebtManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 21 | `private transient DecisionLog decisions` | Where the player's change to the policy rate, the rule, the inflation target or how strictly the rule holds it is written (DecisionLog, 0.7.23); null for one no city holds. |
| 75 | `private double baseRate` | What the city's central bank charges. |
| 114 | `private boolean autopilot` | THE AUTOPILOT (0.7.0): whether the rule holds the dial rather than the player. |
| 182 | `private double ruleShadow` | Where the rule has the rate, the shadow the dial stands at the step nearest; NaN before a month of it, after a hand-over and on a save from before ASH2, and then read as the dial. |
| 185 | `private java.util.function.BooleanSupplier ruleSource` | Whether the city lets the inflation rule set the dial under the autopilot (Game.theRuleCanHoldTheDial(): a year of prices, and no peg, no gold under another aim, no band under the currency's); none on a bare manager, ... |
| 320 | `public final String words` |  |
| 333 | `private Aim aim` |  |
| 345 | `private double pegSpread` | Under a peg, what the dial stands over its anchor's rate (the US's for a peg to the US$; a fraction a year, negative under it): the player's to set, to defend the peg. |
| 504 | `private int neutralInflationRun` | Signed consecutive rule months of a large annual inflation miss, capped at the required year; saved, zero before this gate. |
| 523 | `private double unemploymentTrend` | The labour gate's unemployment trend proxy: not a number until the first month's reading sets it. |
| 526 | `private double labourGap` | The labour gap the month's rule reads: the trend before the month less the month's unemployment, above nothing when the market runs tight. |
| 560 | `private double neutralEstimate` | The rule's neutral nominal rate at the default target (ASH2-N): the city's estimate, NEUTRAL_RATE until the rule's months move it. |
| 638 | `private double inflationTarget` | THE TARGET IS A DIAL (0.7.4). |
| 742 | `public final String words` | Its name on the dial. |
| 744 | `public final double slack` | Where the rule starts to act, against the target, a fraction a year: under nothing a strict bank's aim under it, over nothing a loose bank's band over it (either side until 0.7.81). |
| 746 | `public final double weight` | The rule's weight on the gap it answers. |
| 776 | `private Strictness strictness` | How strict the rule is: STANDARD until the player moves it. |
| 992 | `private double currentRate` |  |
| 993 | `private double GDP` |  |
| 1005 | `private double monthlyTaxRevenue` | The month's tax take. |
| 1017 | `private double overdraft` | How far the city is overdrawn. |
| 1082 | `private List<Debt> debts` |  |
| 1176 | `private double exchangeRate` | Local money per US$: the rate the D$ stands at, which US$ paper is valued at as it always was. |
| 1187 | `private final double[] moneyUsd` | US$ per unit of each of the eight as Game last handed them, EIGHT's order: the US$'s is 1, a money never handed is NaN. |
| 1190 | `private final double[] moneyRate` | Each money's world rate (its central bank's policy rate), a fraction a year, EIGHT's order; WORLD_BASE_RATE until handed. |
| 1193 | `private final boolean[] offered` | Whether each of the eight has a rate THIS month, so a new piece can be sold in it; the US$'s always does. |
| 1441 | `private double worldRate` | The world's price of money now: WORLD_BASE_RATE until Game hands the US's policy rate (setWorldRate). |
| 1477 | `private double monthlyExports` |  |
| 1478 | `private double importCover` |  |
| 1479 | `private double defaultScar` |  |
| 1480 | `private int monthsSinceForeignDefault` |  |
| 1835 | `private double costOfFunds` | What the bank pays for the money it lends the city. |
| 1891 | `private double advances` | What the treasury owes its central bank in advances (0.7.0), pushed in with the overdraft. |
| 1902 | `private final AuctionTally auctionTally` | THE CITY'S AUCTIONS, COUNTED (CD2, D33): every domestic sale that booked, its tail and its cover, and the last one's figures. |
| 1950 | `private double unbackedCustodyPaper` | HT1: a genuine unmatched entitlement is retained explicitly, never borrowed from another holder. |
| 2070 | `private double interestBooked` | This month's interest expense on the city's paper: every piece's carrying value at its effective rate, a month. |
| 2073 | `private double amortisedBooked` | ...and the part of it that is not coupon: the discount amortised, below nothing for a premium. |
| 2080 | `private double upliftBooked` | The month's inflation uplift on the linked bonds (CD5): the indexation each booked as its carrying value caught up with the price index (InflationLinkedBond.index()), summed. |
| 2083 | `private double upliftPaidBooked` | ...and the uplift the month PAID in cash: a linker's indexed principal over its face, in its last month. |
| 2095 | `private final double[] interestByKind` | THE INTEREST BOOKED, BY KIND (CD6): the month's interest expense on each kind of paper, in BOOK_KINDS' order, struck in processAllDebts() beside interestBooked from the same figures, so the five add up to getInterestB... |
| 2638 | `private double struckInflation` | The inflation the rule read when the month's expectations were struck (strikeExpectations()); NaN until something strikes them. |
| 2641 | `private double struckExpected` | ...and the inflation the city expected then (Expectations.getExpectedInflation()); NaN until struck. |
| 2715 | `private transient java.util.function.BooleanSupplier tiedSource` |  |
| 2722 | `private transient java.util.function.Supplier<String> tieMoneySource` |  |
| 2745 | `final double floor, inflation, expected, target, tie, shadow, neutral` |  |
| 2746 | `final Strictness strictness` |  |
| 2747 | `final double[] path` |  |
| 2755 | `final double[] path` |  |
| 2756 | `final double gdpSpread, revenueSpread, ceiling, share` |  |
| 2757 | `final YieldCurve curve` |  |
| 2764 | `private transient volatile PathEntry pathCache` |  |
| 2765 | `private transient volatile CurveEntry curveCache` |  |
| 2919 | `final YieldCurve curve` |  |
| 2920 | `final double sigma` |  |
| 2921 | `final CallTree tree` |  |
| 2925 | `private transient volatile TreeEntry treeCache` |  |
| 2959 | `private transient java.util.function.DoubleSupplier rateVolatility` |  |
| 2978 | `private transient java.util.function.DoubleSupplier priceIndexSource` |  |
| 2980 | `private transient volatile PathEntry policyPathCache` |  |
| 3020 | `final double inflation, expected, target` |  |
| 3021 | `final double[] growth` |  |
| 3027 | `private transient volatile GrowthEntry growthCache` |  |
| 3109 | `final double rate` |  |
| 3110 | `final double floor` |  |
| 3111 | `final YieldCurve curve` |  |
| 3115 | `private transient volatile WorldEntry worldCache` |  |
| 3236 | `private final java.util.ArrayList<double[]> curveBook` |  |
| 3239 | `private boolean recording` | True: the month's close records the book. |
| 3595 | `private double accretedForBank` | This month's accretion on the bank's share, struck in processAllDebts() before the month's payments; handed to the bank at the settle. |
| 3600 | `private double accretedForCentralBank` | CBAC1: this month's step on the central bank's own discount, every line's, struck beside the bank's; handed to it at the settle (CentralBank.takeAccretion()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 18 | 4088 | **type** `public class DebtManager` | The city's borrowing: every bond, note and dollar bond the treasury owes, the market that prices the next one, and the policy rate every price of money in the city is built on - the player's dial, or the rule's with t... |
| 24 | 1 | `public void recordTo(DecisionLog log)` | Wires this to its city's decision log (Game.buildWorld()). |
| 26 | 3 | `private void decided(String kind, String label)` |  |

### THE POLICY RATE (lines 30-82)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 1 | `public double getPolicyRate()` |  |
| 79 | 3 | `public void setPolicyRate(double rate)` |  |

### THE FLOOR IS REAL NOW (0.7.0), AND THE CURVE SITS ON IT (0.7.1). (lines 83-127)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 1 | `public boolean isAutopilot()` |  |
| 117 | 10 | `public void setAutopilot(boolean on)` |  |

### THE RULE SMOOTHS (ASH2, 2026-11-28) (lines 128-275)

| line | len | member | says |
|---:|---:|---|---|
| 188 | 1 | `public void setRuleSource(java.util.function.BooleanSupplier source)` | Hands the manager the city's answer to whether the rule can hold the dial (Game, at the build; ASH2). |
| 197 | 4 | `public boolean ruleHoldsTheDial()` | Who holds the dial now (REV-ASH2): true while the autopilot is on and the city lets the inflation rule set the dial (setRuleSource()), so the market prices the rule's own path from its shadow (pathFor(), expectedPolic... |
| 203 | 1 | `public double getRuleShadow()` | The rule's shadow (ASH2): where the rule has the rate, which the dial stands at the whole RULE_STEP nearest; the dial itself while the rule does not hold it. |
| 206 | 1 | `public double heldRuleShadow()` | The shadow as held, for the save (ASH2): NaN after a hand-over not yet ruled, or a save from before, so a reload starts the next ruled month exactly as the unbroken game does. |
| 209 | 1 | `public void setRuleShadow(double shadow)` | The shadow a save carried (ASH2); one that is not a number (a save from before it, or one made after a hand-over before the rule's first month) leaves the shadow at the dial. |
| 212 | 1 | `public void followDial()` | The rule does not hold the dial this month and nothing of the currency is in it (ASH2): its shadow is the dial. |
| 219 | 4 | `public void followDial(double term)` | The rule does not hold the dial this month (ASH2): its shadow is the dial less the currency's term the month's regime put in it (currencyTermInDial()), so a hand-over to the rule starts where the dial stands, and a ba... |
| 230 | 4 | `public double currencyTermInDial()` | The currency's term in the dial as the month's regime set it (ASH2): with the autopilot aiming at the currency or a mix, a band's currencyRate(), a peg's tiedRate() and gold's goldRate() are the anchor's rate plus CUR... |
| 245 | 3 | `public double ruleMonth(double inflation, double extra)` | A one-price fixture uses the same annual inflation for its core and headline; Game supplies both explicitly. |
| 250 | 9 | `public double ruleMonth(double inflation, double extra, double yearInflation)` | The native month: core sets the dial, while the existing year-over-year headline corroborates neutral learning. |
| 261 | 3 | `public double ruledDial(double inflation, double extra)` | The dial ruleMonth() would set at this inflation and extra, read without setting it (ASH2): what a harness compares the month with. |
| 266 | 4 | `private double nextShadow(double inflation)` | The shadow the rule's month moves to: from the shadow held (the dial, after a hand-over or an old save), RULE_CLOSE of the way to the rule's rate. |
| 272 | 3 | `private static double onTheGrid(double aim)` | The whole RULE_STEP nearest an aim, inside the dial's bounds. |

### WHAT THE AUTOPILOT AIMS AT, AND THE DIAL UNDER A PEG (XR2, 2026-10-22) (lines 276-419)

| line | len | member | says |
|---:|---:|---|---|
| 318 | 5 | **type** `public enum Aim` | What the autopilot sets the dial to hold (XR2; the study's star 13; Defend the gold, GD3, last: saved by name). |
| 321 | 1 | `Aim(String words)` _(in DebtManager.Aim)_ |  |
| 336 | 1 | `public Aim getAim()` | What the autopilot aims at: Inflation unless the player says otherwise. |
| 338 | 5 | `public void setAim(Aim a)` |  |
| 347 | 1 | `public double getPegSpread()` |  |
| 350 | 13 | `public void setPegSpread(double spread)` | Sets the spread, inside what keeps the tied rate on the dial (MIN_POLICY_RATE to MAX_POLICY_RATE over tieRate(): the peg's anchor's rate, the US's for the US$). |
| 365 | 3 | `public double currencyRate(double gap)` | The dial that holds the currency alone: the US's rate plus CURRENCY_WEIGHT for each unit of gap (the D$ past its target, a share, positive weaker), inside the dial's bounds. |
| 370 | 4 | `public double mixRate(double inflation, double gap)` | The inflation rule's dial plus CURRENCY_WEIGHT for each unit of gap: the mix of the two aims, inside the dial's bounds. |
| 376 | 4 | `public double tiedRate(double gap)` | The dial under a peg (star 5): the anchor's rate (tieRate(): the US's for a peg to the US$) plus the spread - the player's, or with the autopilot aiming at the currency (or a mix) the one the gap asks - inside the dia... |
| 382 | 3 | `public static double goldSpread(double cover)` | The spread over the US's rate that defends the gold at this cover (the vault's gold at the mint price over M0): GOLD_DEFENCE x how far the cover is below GOLD_DEFENCE_FROM, as a share of the way down to the legal floo... |
| 392 | 4 | `public double goldRate(double gap, double cover)` | The dial under Gold: the US's rate (tieRate(): the tie money is "USD" whatever the peg's anchor) plus the spread - with the autopilot aiming at the gold, goldSpread(cover); aiming at the currency or a mix, CURRENCY_WE... |
| 398 | 3 | `public void dropGoldAim()` | A break took the city off gold: an autopilot aim at the gold becomes Inflation, with no decision line (a break is the city's fate, not a decision). |
| 407 | 9 | `public void takeTheDial(double rate)` | The player moves the dial by hand, which takes it back from the rule. |

### the rule's own neutral (ASH2-N, 2026-12-02) (lines 420-672)

| line | len | member | says |
|---:|---:|---|---|
| 506 | 1 | `public int getNeutralInflationRun()` |  |
| 509 | 3 | `public void setNeutralInflationRun(int months)` | Restores the gate's persistence, bounded to one year; missing old-save state opens at zero. |
| 514 | 7 | `private int nextNeutralInflationRun(double yearInflation)` | This month's persistence reading, without advancing the clock; a reversal or a month inside the large band breaks the spell. |
| 533 | 6 | `public void readLabour(double unemployment)` | The month's labour market (the labour gate; Game, every month before the dial): the gap is the trend as it stood less this unemployment, then the trend closes NAIRU_SMOOTHING of its distance to it; the first reading i... |
| 541 | 1 | `public double getUnemploymentTrend()` | The unemployment trend the labour gate reads the gap against; not a number before the first reading. |
| 544 | 1 | `public void setUnemploymentTrend(double trend)` | Sets the trend, from a save or a fixture; one that is not a number (a save from before) waits for the first reading. |
| 547 | 1 | `public double getLabourGap()` | The labour gap the month's rule reads (the labour gate): above nothing when the market runs tight. |
| 550 | 3 | `public static boolean labourContradicts(double miss, double gap)` | Whether the labour gap contradicts the miss past LABOUR_GAP_BAND (the labour gate): over target with slack, under it with a tight market. |
| 555 | 3 | `public static boolean labourCorroborates(double miss, double gap)` | Whether labour corroborates the miss past LABOUR_GAP_BAND: over target with a tight market, under target with slack. |
| 563 | 1 | `public double getNeutralEstimate()` | The rule's neutral nominal rate at the default target, the city's own estimate (ASH2-N); neutralRate() is it at the city's target. |
| 566 | 1 | `public double neutralReal()` | ...and as a real rate: the estimate less the default target, the "neutral real" the screens name (ASH2-N). |
| 569 | 3 | `public void setNeutralEstimate(double estimate)` | Sets the estimate, from a save or a fixture, held inside its bounds; one that is not a number (a save from before ASH2-N) is NEUTRAL_RATE. |
| 574 | 3 | `public static double boundNeutral(double estimate)` | An estimate held inside NEUTRAL_REAL_FLOOR and NEUTRAL_REAL_CEILING, as real rates over the default target. |
| 582 | 7 | `public static double answeredMiss(double inflation, double target, Strictness s)` | The miss a rule answers at this inflation, target and strictness (ASH2-N): what ruleRate() weighs, the inflation less the aim past the band, Standard's whole gap under a loose bank's aim; nothing inside the band. |
| 591 | 3 | `public double revisedNeutral(double inflation)` | A one-price fixture's revision: its annual inflation is its core; native months supply the separate annual headline. |
| 596 | 10 | `public boolean neutralEvidence(double miss, double yearInflation)` | Either signal corroborates and neither opposes, except a full year of large inflation misses overrides lagging labour; both neutral holds. |
| 608 | 8 | `public double revisedNeutral(double inflation, double yearInflation)` | The core miss revises the estimate only with corroborating labour or annual inflation evidence, and no opposing signal. |
| 641 | 1 | `public double getInflationTarget()` | What the city holds inflation to, a fraction a year: the rule aims at it, or under it at a strict setting (Strictness.aim(), 0.7.52). |
| 644 | 9 | `public void setInflationTarget(double target)` | Sets the target, held between MIN_INFLATION_TARGET and MAX_INFLATION_TARGET; not a number leaves it where it was. |
| 655 | 5 | `public static String targetWords(double target)` | A target as the screens write it: "2%", or "2.5%" on a half point. |

### HOW STRICT (0.7.52) (lines 673-1170)

| line | len | member | says |
|---:|---:|---|---|
| 734 | 40 | **type** `public enum Strictness` | The five steps of the dial, loosest first; Strict and Loose sit halfway between Standard and their ends, in both numbers. |
| 748 | 5 | `Strictness(String words, double slack, double weight)` _(in DebtManager.Strictness)_ |  |
| 755 | 3 | `public double aim(double target)` _(in DebtManager.Strictness)_ | What it aims inflation at under a target: the target, or under it by the slack - never under MIN_INFLATION_TARGET, because no central bank aims at falling prices. |
| 760 | 1 | `public double band()` _(in DebtManager.Strictness)_ | How far over its aim it lets inflation be before it acts: nothing, or the slack. |
| 763 | 4 | `public static Strictness at(int step)` _(in DebtManager.Strictness)_ | The step at a place on the dial, 0 the loosest, held inside the ends. |
| 769 | 4 | `public static Strictness named(String name)` _(in DebtManager.Strictness)_ | By its saved name: STANDARD for null or a name this build does not know. |
| 778 | 1 | `public Strictness getStrictness()` |  |
| 781 | 5 | `public void setStrictness(Strictness s)` | Sets how strict the rule is, applied at once like the target; null leaves it where it was. |
| 788 | 7 | `public static String aimWords(double target, Strictness s)` | What a bank this strict aims at under a target, in words: "aims at 2.0%", "aims under 2.0%, at 1.0%", "acts only past 3.0% (or under 2.0%)" - under the target itself since 0.7.81, as Standard does; its band's foot, "(... |
| 797 | 1 | `public String aimWords()` | ...at the city's target and strictness. |
| 800 | 4 | `private static String pct1(double rate)` | A rate to one place, with a true minus: "2.0%", "−1.0%". |
| 822 | 3 | `public double advisedPolicyRate(double inflation)` | What a rule would set, given this month's inflation, held inside the dial's bounds - ruleRate() is the rule before them. |
| 827 | 3 | `public double advisedPolicyRate(double inflation, Strictness s)` | ...at a strictness of the caller's, at the city's target (0.7.52): the Policy tab's preview of the dial (PolicyPreview.ruleAt()) and holdingRate(). |
| 846 | 3 | `public double ruleRate(double inflation)` | What the rule itself says, before the dial's bounds (2026-09-21). |
| 851 | 3 | `public double holdingRate(double inflation)` | ...and what the Standard rule would set at it, held inside the dial's bounds: what holding the target takes, whatever the strictness - the advice Expectations measures the lean against (0.7.52, HOW STRICT). |
| 864 | 9 | `public double holdingPath(double inflation)` | What holding the target takes as a smoothing rule gets there, the advice Expectations measures the lean against (ASH2-H). |
| 892 | 3 | `public double ruleRate(double inflation, double target)` | ...and what it would say at a target of the caller's rather than the dial's (0.7.4): the monetary page's sentence, "at 0% it would set 10.5%", struck from the rule rather than restated by the screen. |
| 897 | 3 | `public double ruleRateAt(double inflation, Strictness s)` | ...at the city's target and a strictness of the caller's, on the city's neutral, before the dial's bounds (ASH2-N): the Policy tab's preview of a step (PolicyPreview.ruleAt()). |
| 911 | 3 | `public static double ruleRate(double inflation, double target, Strictness s)` | ...and at a strictness of the caller's (0.7.52): struck at the aim, as the rule is struck at a target, on the gap past the band, at the strictness's weight. |
| 920 | 8 | `public static double ruleRate(double inflation, double target, Strictness s, double neutral)` | ...and on a neutral of the caller's, the neutral nominal rate at the default target (ASH2-N): the rule a city runs on its own estimate (getNeutralEstimate()). |
| 930 | 1 | `public double neutralRate()` | The neutral nominal rate at the city's target: the neutral real rate, the city's estimate since ASH2-N, plus the target - what the Standard rule sets on target, at any strictness (0.7.45, for the screens; Expectations... |
| 938 | 25 | `public String adviceReason(double inflation)` | ...and why, in words, for the screen. |
| 965 | 4 | `private String smoothWords()` | ...and, with the rule on the dial (ASH2), how it gets there: the whole step nearest its shadow, which closes half its gap in RULE_HALF_LIFE months; nothing with the player's hand on it. |
| 971 | 21 | `private String strictReason(double inflation, double advised, String target)` | adviceReason() off Standard (0.7.52): what this strictness aims at, and what the rule says against it - a loose bank's band over its aim only (0.7.81), Standard's rule under it. |
| 1084 | 4 | `public DebtManager()` |  |
| 1089 | 3 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted)` |  |
| 1093 | 3 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted, boolean foreign)` |  |
| 1097 | 3 | `public Debt addMediumTermBond(double faceValue, int months, int monthStarted, double rate)` |  |
| 1101 | 4 | `public Debt addMediumTermBond(double faceValue, int months, int monthStarted, double rate, boolean foreign)` |  |
| 1106 | 3 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate)` |  |
| 1110 | 4 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate, boolean foreign)` |  |
| 1119 | 5 | `public Debt addShortTermTBill(double faceValue, int months, int monthStarted, String money)` | A bill written in a money of the eight (CD8): {@code money} null is paper at home, "USD" the dollar bill the boolean form books, another code the same bill in that money. |
| 1126 | 5 | `public Debt addLongTermBond(double faceValue, int months, int monthStarted, double rate, String money)` | ...and a bond written in a money of the eight (CD8), as addShortTermTBill(face, months, start, money) books a bill. |
| 1133 | 3 | `public Debt addCallableBond(double faceValue, int months, int monthStarted, double rate, int firstCallMonth)` | A bond sold callable (CD4): the right to call it whole at 100 from the game month firstCallMonth on, its coupon the caller's, option included. |
| 1142 | 3 | `public Debt addFloatingRateNote(double faceValue, int months, int monthStarted, double margin, double index)` | A floating-rate note (CD5, spec-city-debt.md section 2.4): a coupon at the policy rate plus {@code margin}, the face at the end. |
| 1151 | 3 | `public Debt addLinkedBond(double faceValue, int months, int monthStarted, double realCoupon, double baseIndex)` | An inflation-linked bond (CD5, section 2.5): a real coupon on a principal that follows the price index, never under the face at the end. |
| 1165 | 5 | `private Debt book(Debt paper)` | The one place paper joins the list, so the one place it can be told the rate. |

### THE RATE THE FOREIGN PAPER IS VALUED AT (lines 1171-1403)

| line | len | member | says |
|---:|---:|---|---|
| 1195 | 6 | `private static double[] newMoneyUsd()` |  |
| 1202 | 5 | `private static double[] newMoneyRates()` |  |
| 1208 | 5 | `private static boolean[] newOffered()` |  |
| 1215 | 3 | `private static int moneyAt(String code)` | The index of a code in WorldMoneys.EIGHT; 0 for the US$ and for null (paper at home reads as the D$'s own US$ figures), -1 for a code that is none of the eight. |
| 1226 | 12 | `public void setMoneyUsd(double[] usdPerUnit)` | Hands the eight's US$ per unit, in WorldMoneys.EIGHT's order (Game does, each month right after the moneys step and at a load): for a money other than the US$, a finite rate above zero is taken and the money is offere... |
| 1240 | 6 | `public void setMoneyRates(double[] annual)` | Hands each of the eight's world rate - its central bank's policy rate - as a fraction a year, from index 1 (the US$'s stays on setWorldRate()); a rate that is no number reads WORLD_BASE_RATE. |
| 1248 | 4 | `public boolean offers(String code)` | Whether a new piece can be sold in this money now: the US$ always, another of the eight when it has a rate this month, anything else never. |
| 1254 | 5 | `public double worldRate(String code)` | The world's price of money in this money: the US$'s (worldRate()) for the US$ and for null, the money's central bank's policy rate (handed) for another; WORLD_BASE_RATE for a code that is none of the eight. |
| 1261 | 4 | `public double usdPer(String code)` | US$ per unit of this money as last handed: 1 for the US$ and for null, NaN for a money never handed or a code that is none of the eight. |
| 1267 | 5 | `public double rateOf(String code)` | Local money per unit of this money: the D$'s rate to the US$ (getExchangeRate()) for the US$, exactly, and that times its US$ per unit for another; NaN for a money never handed. |
| 1274 | 1 | `private double rateFor(Debt d)` | The rate a piece is valued at: its own money's (rateOf()) for foreign paper, the D$'s for paper at home. |
| 1281 | 7 | `private double rateFor(Debt d, double usdRate)` | ...the same with the D$'s rate to the US$ given (revalueForeign() asks for the rate a move would leave it at): the D$'s rate itself for a dollar piece and for paper at home, to the bit; that times the money's US$ per ... |
| 1290 | 7 | `private double usdPerPiece(Debt d)` | US$ per unit of a foreign piece's money (1 for a dollar piece); a money with no rate handed reads from the piece's own last rate. |
| 1308 | 5 | `public void setExchangeRate(double rate)` | Pushed down to every instrument, from the month tick AND from the load path. |
| 1314 | 1 | `public double getExchangeRate()` |  |
| 1338 | 9 | `public double revalueForeign(double rate)` | THE MONTH'S EXCHANGE GAIN ON THE CITY'S FOREIGN-CURRENCY PAPER (CD7): tells every piece the rate (setExchangeRate()) and returns what the move did to the local value of what the city carries in foreign money, a gain p... |
| 1349 | 5 | `public double getForeignPrincipal()` | What the city owes abroad, in local money at today's rate. |
| 1359 | 5 | `public double getForeignPrincipalUsd()` | ...and in US$, at the month's cross rates: a dollar piece's principal in the dollars it is actually owed in, which do not move, and a piece in another money its own-money principal times that money's US$ per unit (CD8... |
| 1366 | 5 | `public double getForeignPrincipalIn(String code)` | What the city owes in one money of the eight (CD8), in that money's own units: the principal of every foreign piece written in it. |
| 1373 | 5 | `public double getForeignPrincipalLocalIn(String code)` | ...and the same pieces in local money, each at the rate it is valued at (getOustandingPrincipal()): what the books carry them at, for a screen that names one money (CD8). |
| 1380 | 4 | `public boolean hasForeignDebtIn(String code)` | Whether any foreign piece on the books is written in this money (CD8). |
| 1386 | 5 | `public double getDomesticPrincipal()` | What it owes at home. |
| 1393 | 5 | `public double getForeignCouponUsd()` | Next month's coupon bill on the foreign paper, in US$ at the month's cross rates (a dollar piece's in dollars as it is owed; CD8: another money's coupon times its US$ per unit). |
| 1399 | 4 | `public boolean hasForeignDebt()` |  |

### WHAT THE WORLD CHARGES, AND WHEN IT STOPS ANSWERING (lines 1404-2052)

| line | len | member | says |
|---:|---:|---|---|
| 1444 | 1 | `public double worldRate()` | The world's price of money: the US's policy rate where the city has the world file (PolicyRates, XR4), else WORLD_BASE_RATE. |
| 1447 | 1 | `public void setWorldRate(double rate)` | Hands the world's price of money (Game does, each month and at a load): the US's policy rate; WORLD_BASE_RATE for a rate that is no number. |
| 1488 | 4 | `public void setTrade(double monthlyExportsLocal, double cover)` | The two figures the world prices the city on, handed down each month. |
| 1493 | 1 | `public double getMonthlyExports()` |  |
| 1494 | 1 | `public double getMonthlyTaxRevenue()` |  |
| 1501 | 12 | `public double repudiateForeignDebt()` | Tears every piece of foreign paper off the books. |
| 1513 | 1 | `public double getImportCover()` |  |
| 1516 | 3 | `public double solvencyStress()` | Can it pay at all: USD debt against a year of exports. |
| 1529 | 6 | `public double solvencyStressAt(double owed)` | ...priced with a proposed bond already on the books. |
| 1557 | 3 | `public double serviceStress()` | Can it pay NOW: next year's USD bill against next year's export earnings. |
| 1561 | 6 | `public double serviceStressAt(double service)` |  |
| 1569 | 9 | `public double nextYearService()` | Everything foreign paper demands over the next twelve months, in local money. |
| 1580 | 3 | `public double countryPremium()` | What the world adds to its base rate for lending to THIS city. |
| 1584 | 6 | `public double countryPremiumAt(double owed)` |  |
| 1592 | 3 | `public double foreignRate()` | The all-in annual rate on a new USD bond: the short end of the world's curve (foreignCurveRate()). |
| 1602 | 5 | `public double localWholesaleRate(int months)` | Foreign lenders' quote for term funds payable in the city's own money (CBK3). |
| 1613 | 3 | `public double foreignRate(String code)` | ...in a money of the eight (CD8): that money's world rate (its central bank's policy rate, worldRate(code)) plus the city's country premium, which stays ONE figure for the city - its local foreign principal and servic... |
| 1635 | 3 | `public double foreignCurveRate(int months)` | THE WORLD'S CURVE (0.7.2): what the world charges this city for dollar paper of this many months - the foreign rate, plus the SAME term premium table the city's own curve carries (termPremium()). |
| 1640 | 3 | `public double foreignCurveRate(String code, int months)` | ...in a money of the eight (CD8): its foreignRate(code) plus the same term premium table - the one shape for every money. |
| 1649 | 3 | `public double quoteForeignRate(double extraUsd)` | ...quoted with the proposed bond priced in. |
| 1654 | 3 | `public double quoteForeignRate(double extraUsd, int months)` | ...and at a maturity, on the world's curve (0.7.2): the quote plus the term premium for those months. |
| 1662 | 4 | `public double quoteForeignRate(String code, double extraOwn)` | ...in a money of the eight (CD8), the proposed face in that money's own units, priced into the premium in local money at its rate (rateOf()). |
| 1668 | 3 | `public double quoteForeignRate(String code, double extraOwn, int months)` | ...and at a maturity, on that money's curve: the quote plus the term premium for those months. |
| 1692 | 11 | `public double quoteForeignRate(Debt proposed, int months)` | ...and priced with the proposed paper ON THE BOOKS, its own next year of service included (0.7.2): the rate the world's curve will read for this paper, at this maturity, the moment it is booked. |
| 1711 | 3 | `public boolean foreignWindowOpen()` | Whether anybody abroad is still willing to lend. |
| 1716 | 21 | `public String foreignWindowReason()` | Why it is shut, in words, or null if it is open. |
| 1739 | 4 | `public void markForeignDefault()` | Called the month the city fails to pay abroad. |
| 1745 | 5 | `public void ageForeignStanding()` | The scar fades, slowly, and the window reopens before the price does. |
| 1751 | 1 | `public double getDefaultScar()` |  |
| 1752 | 1 | `public int getMonthsSinceForeignDefault()` |  |
| 1755 | 3 | `public double[] foreignStandingToSave()` | Carried, because a scar that heals on reload is not a scar. |
| 1759 | 5 | `public void restoreForeignStanding(double[] saved)` |  |
| 1765 | 40 | `public void printDebtInfo(int currentMonth)` |  |
| 1814 | 3 | `public double getRate()` | THE CITY'S RATE: the SHORT END of the curve - the note's rate, no term premium - which is what every screen means by "the city's rate" and what the advisor reads. |
| 1836 | 1 | `public void setCostOfFunds(double rate)` |  |
| 1837 | 1 | `public double getCostOfFunds()` |  |
| 1854 | 7 | `public double getAllPrincipal()` | Total outstanding principal across every live debt. |
| 1863 | 3 | `public void setGDP(double GDP)` | setters |
| 1868 | 3 | `public void setTaxRevenue(double monthlyTaxRevenue)` | The month's tax take - the other half of what the market prices against. |
| 1878 | 3 | `public void setCashPosition(double cash)` | How far the city is overdrawn, pushed in from Game each month. |
| 1882 | 1 | `public double getOverdraft()` |  |
| 1893 | 1 | `public void setAdvances(double owed)` |  |
| 1894 | 1 | `public double getAdvances()` |  |
| 1904 | 1 | `public AuctionTally getAuctionTally()` |  |
| 1907 | 1 | `public int auctionSales()` | Sales the treasury has booked at auction. |
| 1909 | 1 | `public int auctionTailsOverPoint()` | ...of them, the ones that cleared more than a point over fair (Auction.MAX_TAIL). |
| 1911 | 1 | `public int auctionShortSales()` | ...and the ones whose bids did not reach the issue at the city's cap. |
| 1913 | 1 | `public double largestTail()` | The largest tail any of them cleared at, in yield. |
| 1915 | 1 | `public AuctionTally.Last lastAuction()` | The sale last booked, or null before the first. |
| 1933 | 4 | `public double[] marketToSave()` | THE MARKET'S LAST STRIKE, for the save (0.7.14): the four inputs it was last handed - a month's output, a month's tax, the overdraft, the advances - and the rate it struck on them. |
| 1939 | 9 | `public void restoreMarket(double[] saved)` | ...and back, over the load path's own strike; an older save has none and keeps that strike. |
| 1951 | 1 | `public double unbackedCustodyPaper()` |  |
| 1952 | 1 | `public void restoreUnbackedCustodyPaper(double face)` |  |
| 1953 | 18 | `public double reserveCustodyPaper(double face)` |  |
| 1971 | 1 | **type** `public record CustodyRetirement(double face, double gain)` |  |
| 1972 | 10 | `public CustodyRetirement consolidateCustodyPaper()` |  |
| 1983 | 3 | `public List<Debt> getDebt()` |  |
| 1987 | 65 | `public void processAllDebts(Game game)` |  |

### THE CITY'S BOOKS, IN TOTAL (CD3, spec-city-debt.md section 5) (lines 2053-2158)

| line | len | member | says |
|---:|---:|---|---|
| 2085 | 1 | `public double getInterestBooked()` |  |
| 2086 | 1 | `public double getAmortisedBooked()` |  |
| 2101 | 4 | `static int bookKind(String type)` | A type's place in BOOK_KINDS; a type that is none of them is a term loan's, as ladderKind() reads it. |
| 2107 | 1 | `public double getInterestBookedOf(String type)` | The month's interest expense on one kind of paper (a BOOK_KINDS entry), in local money: the Government tab's row of the budget's interest line. |
| 2110 | 1 | `double[] interestByKindToSave()` | The interest by kind as a save carries it: a copy, in BOOK_KINDS' order. |
| 2113 | 4 | `void restoreInterestByKind(double[] saved)` | ...and put back by a load; null or the wrong length (an older save) reads as zeros. |
| 2119 | 1 | `public double getUpliftBooked()` | The month's inflation uplift on linked bonds, booked (CD5): an expense, not cash. |
| 2122 | 1 | `public double getUpliftPaid()` | ...and the part of it the month paid in cash (a linker's last month): in the cash coupons the holders were paid, and the uplift line's, not the interest line's. |
| 2130 | 1 | `public double getCouponBooked()` | The coupons the month's books paid: its interest expense less what was amortised. |
| 2133 | 5 | `public double getCarryingValue()` | What the city's paper is carried at, every piece together, in local money: what the balance sheet shows (face less the unamortised discount, plus the premium). |
| 2140 | 1 | `public double getFairValue()` | What the city's paper is worth on the market today, every piece together: the note a government discloses and does not book (getTotalMarketValue()). |
| 2151 | 7 | `public double getNotePrincipal()` | Face value of the discount notes outstanding. |

### WHAT THE FINANCES TAB DRAWS THE DEBT FROM (0.7.32) (lines 2159-2486)

| line | len | member | says |
|---:|---:|---|---|
| 2179 | 5 | `public double getMonthlyCoupon()` | What the paper pays in coupon next month, in cash, every piece together, in local money: the pieces' own getMonthlyCoupon(), summed - the Finances tab's COUPON. |
| 2186 | 5 | `public double getUpliftDueNextMonth()` | The inflation uplift the linked bonds pay next month, with their last coupon, every piece together, in local money (CD6): cash beside getMonthlyCoupon(), and the uplift line's in the budget. |
| 2193 | 5 | `public double getPrincipalOf(String type)` | Principal outstanding of one kind of paper, by Debt.getType() - "NOTE", "SERIAL" or "TERM" - at home and abroad, in local money. |
| 2205 | 5 | `public double getPrincipalOfLadderKind(int kind)` | Principal outstanding of one kind as the ladder draws it (CD5; LADDER_KINDS' index, 0 the notes, 1 the serial bonds, 2 the bonds): a floating-rate note's face and an inflation-linked bond's are the bonds', as ladderKi... |
| 2217 | 8 | `public double dueWithin(int months)` | Everything the city's paper asks of it over the next `months` months, coupons and principal together, in local money - the first `months` of every piece's remainingCashFlows(), the ladder's own read: the Debt service ... |
| 2227 | 10 | `public double dueAbroadWithinUsd(int months)` | ...of the foreign paper alone, in US$ at the month's cross rates (0.7.40; a dollar piece's in the dollars it is owed in, another money's in its own units times its US$ per unit, CD8): the first `months` of each foreig... |
| 2247 | 4 | `public double valuationRate(Debt paper)` | The one flat rate at which a piece's payments price to marketValue(): its yield to maturity on the price a buyback pays (CD1; until then the curve read at the months it has left, which was the rate marketValue() had d... |
| 2253 | 3 | `public double underFace(Debt paper)` | What buying a piece back today would save against its face: its principal less marketValue() - below nothing when it costs a premium to retire (the Finances tab's book, which subtracted them itself). |
| 2264 | 3 | `public static int ladderKind(String type)` | A kind's place in LADDER_KINDS: a note 0, a serial 1, anything else - a term loan - 2. |
| 2278 | 9 | **type** `public record Rung(int fromYear, int toYear, int fromMonth, int toMonth, double[] byKind, double[] abroadBy...` | One rung of the ladder: a calendar year of payments, from its first month on the ladder to its last - a whole year, but the first, which starts next month, and the one the last payment falls in, which ends with it; bo... |
| 2281 | 1 | `public double owed()` _(in DebtManager.Rung)_ | What the city's paper asks in it. |
| 2283 | 1 | `public double abroad()` _(in DebtManager.Rung)_ | ...of which in dollars. |
| 2285 | 1 | `public double total()` _(in DebtManager.Rung)_ | ...and with the proposed issue's. |
| 2294 | 4 | **type** `public record Ladder(List<Rung> years, Rung later, int heaviest, double owed, double proposed)` | The ladder: LADDER_YEARS calendar years from next month's, and what falls after them as one "later" rung (null when nothing does); which of the years is the heaviest (-1 with nothing owed in them) - never "later", whi... |
| 2296 | 1 | `public double total()` _(in DebtManager.Ladder)_ | What is owed and what the proposed issue would ask, together. |
| 2300 | 1 | `public Ladder ladder(int month)` | The ladder as the city owes it, struck in `month`. |
| 2316 | 50 | `public Ladder ladder(int month, double[] extra)` | WHEN IT FALLS DUE, BY THE CALENDAR YEAR IT IS PAID IN (0.7.32, the Finances spec's D4). |
| 2374 | 7 | `public double getPricedDebt()` | Everything the city owes, including what it is overdrawn and what it owes the central bank in advances. |
| 2388 | 7 | `public double getIndexationOwed()` | What the linked bonds owe past their face today (CD5): each one's face times how far its ratio is over 1 - nothing for a ratio at or under 1, because the deflation floor means the face is owed whatever the index did. |
| 2407 | 3 | `public boolean retire(Debt debt)` | Takes one bond off the books. |
| 2412 | 7 | `public double getTotalMarketValue()` | What every outstanding bond would cost to buy back today: marketValue() of each, every payment at its own month's factor on the curve. |
| 2432 | 12 | `private double spreadFor(double debt, double annualCapacity)` | What one measure adds to the rate: a linear ramp, then flat. |
| 2468 | 3 | `private double priceAt(double debt)` | The curve itself: a floor, plus up to ten points from each measure. |
| 2477 | 4 | `public double rateOwing(double debt, double soldAtHome)` | The city's rate with this much owed, this much of it paper sold at home today (UX15): updateInterest()'s own arithmetic, with the floor the central bank's share of all the paper makes once that paper is on the books (... |
| 2483 | 3 | `public double floorOwing(double soldAtHome)` | The floor with this much more of the city's paper sold at home: floorRate() with nothing sold (UX15). |

### THE CURVE (0.7.1) (lines 2487-2634)

| line | len | member | says |
|---:|---:|---|---|
| 2576 | 8 | `public static double termPremium(int months)` | What a lender adds for tying money up this many months, before the central bank compresses any of it. |
| 2598 | 7 | `public double compression(int months)` | What the central bank's holdings take off the premium at this many months: the premium, times the share of the city's term paper it actually holds (not its target) over CentralBank.FULL_COMPRESSION_SHARE, times Centra... |
| 2613 | 5 | `public double compressionAt(double share, int months)` | ...at a share of the term paper of the caller's (0.7.36): what holding `share` would take off the premium at this many months, compression()'s rule with the share given - the Policy tab's holdings dial, whose thirty-y... |
| 2625 | 3 | `public double curveRateAtShare(int months, double share)` | The curve at a maturity with the central bank holding `share` of the term paper (0.7.36): curveRate()'s credit judgement and premium, less compressionAt() that share - the thirty-year rate "once the book has moved" to... |
| 2630 | 4 | `private double termShapeAt(double share, int months)` | The premium less the compression at a central-bank share of the term paper: the curve's shape over the short end. |

### the expectations the curve is built from (CD1) (lines 2635-2960)

| line | len | member | says |
|---:|---:|---|---|
| 2655 | 4 | `public void strikeExpectations(double inflationNow, double expectedInflation)` | Strikes the two figures the curve's expected dial is built from: the inflation the rule reads (this month's) and the inflation the city expects (where it settles). |
| 2661 | 3 | `public boolean isStruck()` | True once the curve's expectations have been struck and are numbers. |
| 2666 | 1 | `public double getStruckInflation()` | The inflation the rule read when the month struck the curve's expectations, a fraction a year; NaN unstruck. |
| 2669 | 1 | `public double getStruckExpected()` | ...and the inflation the city expected then; NaN unstruck. |
| 2682 | 3 | `public double ruleNow()` | WHAT THE RULE WOULD SET THE DIAL TO AT TODAY'S INFLATION (CD6): the rule the market expects the dial to close on (YieldCurve.expectedPath()'s R(0)), advisedPolicyRate() at the inflation the month struck; the dial itse... |
| 2692 | 3 | `public double settledDial()` | ...and where the market expects the dial to settle (CD6): the rule at the inflation the city expects it to settle at, which the path approaches with the gap closed (expectedPath()'s limit); the dial when nothing is st... |
| 2705 | 4 | `public boolean isTied()` | IS THE DIAL TIED TO THE ANCHOR'S RATE (XR5, PRICE ON THE TIED PATH)? |
| 2711 | 3 | `public void setTiedSource(java.util.function.BooleanSupplier source)` | Hands the manager whether the city's dial is tied to its anchor's rate (Game: the peg is the regime in force), so it can price the tied path without knowing the currency. |
| 2718 | 3 | `public void setTieMoneySource(java.util.function.Supplier<String> source)` | Hands the manager the code of the money the peg is kept in (Game: ForeignAccounts.getPegAnchorCode(), WN4b), so the tied dial reads that money's central bank's rate. |
| 2725 | 4 | `public String tieMoney()` | The money the dial is tied to (WN4b): the peg's anchor's code while the dial is tied (isTied()); null when it is not, or nobody handed a source. |
| 2731 | 3 | `public double tieRate()` | The rate the tied dial stands over (WN4b): the world's rate in the anchor's money, worldRate(tieMoney()) - the US's for a peg to the US$ and for a dial not tied, to the bit. |
| 2744 | 9 | **type** `private static final class PathEntry` | The expected dial's path and the curve built on it are CACHED, because marketValue() runs for every piece several times a month and quoteRate() walks a fixed point that builds a curve in each pass. |
| 2748 | 4 | `PathEntry(double floor, double inflation, double expected, double target, double tie, double shadow, double neutral, Strictness...` _(in DebtManager.PathEntry)_ |  |
| 2754 | 9 | **type** `private static final class CurveEntry` |  |
| 2758 | 4 | `CurveEntry(double[] path, double gdpSpread, double revenueSpread, double ceiling, double share, YieldCurve curve)` _(in DebtManager.CurveEntry)_ |  |
| 2767 | 3 | `private static boolean same(double a, double b)` |  |
| 2780 | 27 | `private double[] pathFor(double floor)` | The dial the market expects from this floor: the rule's path from the struck expectations, or the floor held flat when nothing is struck - and since XR5, with the dial tied to its anchor's rate (isTied(), a peg), the ... |
| 2815 | 16 | `private YieldCurve curveAt(double debt)` | The curve this debt would be priced on: the expected dial plus the credit judgement at this debt (spreadFor() on a year of output and a year of tax, clamped at the ceiling), the shape the term premium and the central ... |
| 2833 | 3 | `public YieldCurve curve()` | THE CURVE (CD1): the city's own, on what it owes now - a discount factor for every month to fifty years. |
| 2843 | 3 | `public double curveRate(int months)` | THE CURVE: what the city's paper of this many months is worth to a lender today - the zero rate at that maturity, on what the city owes now: the compounded forward rates of the dial the market expects, plus the shape. |
| 2848 | 27 | `public double bankCollateralValue()` | Current market value of the commercial bank's government collateral, excluding every other holder. |
| 2886 | 3 | `public double marketValue(Debt paper)` | What this paper would fetch today: the present value of what it still owes, EACH PAYMENT AT ITS OWN MONTH'S FACTOR (CD1) - the city's curve() for its own paper, the world's (worldCurveAt()) for a dollar bond since 0.7... |
| 2891 | 13 | `private double marketValue(Debt paper, YieldCurve domestic, CallTree callable)` | The same price with a domestic curve and callable tree read for this operation. |
| 2913 | 4 | `private double callableValue(LongTermBond bond, YieldCurve curve, double[] flows)` | A callable bond's value (CD4): what the tree prices its remaining payments at on today's curve, with the city's right to call it at its principal from the first call month on (LongTermBond.monthsToFirstCall()), at the... |
| 2918 | 6 | **type** `private static final class TreeEntry` |  |
| 2922 | 1 | `TreeEntry(YieldCurve curve, double sigma, CallTree tree)` _(in DebtManager.TreeEntry)_ |  |
| 2934 | 7 | `private CallTree treeOn(YieldCurve curve, double sigma, int months)` | The tree fitted to this curve at this volatility, long enough for a schedule of this many months: built once and kept while the curve (one object while its inputs stand, curveAt()) and the volatility stand, and refitt... |
| 2948 | 4 | `public double rateVolatility()` | The volatility of the city's short rate, a year, that a callable piece is valued at: Game's measure of its own history (Game.rateVolatility(), handed in with setRateVolatility()), the floor (CallTree.RATE_VOL_FLOOR) f... |
| 2954 | 4 | `public void setRateVolatility(java.util.function.DoubleSupplier source)` | Hands the manager the city's volatility, so it can value a callable piece without knowing the city's history. |

### the price index, and the paths a floater and a linker are priced on (CD5) (lines 2961-3083)

| line | len | member | says |
|---:|---:|---|---|
| 2968 | 4 | `public double priceIndexLevel()` | The city's price index now (PriceIndex.getIndex()), as a linked bond is indexed on it: what Game hands in with setPriceIndexSource(), read afresh each time so a reloaded index is the one read. |
| 2974 | 3 | `public void setPriceIndexSource(java.util.function.DoubleSupplier source)` | Hands the manager the price index, so it can index a linked bond without knowing the city's prices. |
| 2991 | 27 | `public double[] expectedPolicyPath()` | THE DIAL THE MARKET EXPECTS FROM THE POLICY RATE, t = 0 the dial now (CD5): what a floating-rate note's coupons are priced on - the same expected path the curve is built on (YieldCurve.expectedPath()), started from th... |
| 3019 | 7 | **type** `private static final class GrowthEntry` |  |
| 3022 | 3 | `GrowthEntry(double inflation, double expected, double target, double[] growth)` _(in DebtManager.GrowthEntry)_ |  |
| 3037 | 19 | `public double[] expectedInflationGrowth()` | THE PRICE INDEX THE MARKET EXPECTS, month by month (CD5): entry j is the growth of the index in the month j months ahead, (1 + pi(j))^(1/12), with pi(j) = expected + (now - expected) x e^(-j / Expectations.ADAPT_MONTH... |
| 3063 | 7 | `public double[] pricingFlows(Debt paper)` | The payments the market prices a piece on (CD5): a floating-rate note's coupons at the dial it expects (expectedPolicyPath()), a linked bond's on the index it expects (expectedInflationGrowth(), the next payment on th... |
| 3079 | 4 | `public double realYieldOf(InflationLinkedBond paper)` | The real yield of a linked bond at its market value (CD5): the known schedule - the real coupon on the principal as the index stands now, held flat, and the indexed principal at the end - solved for the yield that mak... |

### the call (CD4, spec-city-debt.md section 6.4) (lines 3084-3216)

| line | len | member | says |
|---:|---:|---|---|
| 3093 | 4 | `public static double callSavingOn(YieldCurve curve, Debt paper, double fee)` | The present value a call would save, per the study: the line's remaining payments at this curve, as a bond that cannot be called, less what the call pays (its principal) and less what selling the paper again costs (th... |
| 3099 | 3 | `public double callSaving(Debt paper, double fee)` | callSavingOn() the city's curve. |
| 3104 | 3 | `public static boolean worthCalling(double saving, double principal)` | True when a saving passes CallTree.WORTH_CALLING of the principal called (D24). |
| 3108 | 6 | **type** `private static final class WorldEntry` |  |
| 3112 | 1 | `WorldEntry(double rate, double floor, YieldCurve curve)` _(in DebtManager.WorldEntry)_ |  |
| 3131 | 3 | `public YieldCurve worldCurveAt(double shortRate)` | THE WORLD'S CURVE as a YieldCurve (CD1): the world's short rate held flat, and the term premium table (termPremium()) on top - the one definition of what a dollar payment this many months away is discounted by, for th... |
| 3144 | 8 | `public YieldCurve worldCurveAt(String code, double shortRate)` | ...in a money of the eight (CD9, 2026-11-08), floored at THAT money's own policy rate (worldRate(code)), not at the city's MIN_RATE: the city's floor is the cheapest it will lend at home, and a franc sold abroad at 0.... |
| 3154 | 3 | `public double foreignFactor(int months)` | What a dollar payment this many months away is discounted by: (1 + foreignCurveRate(months)/12)^(-months), on worldCurveAt(foreignRate()). |
| 3159 | 3 | `public double foreignFactor(String code, int months)` | ...in a money of the eight (CD8): on worldCurveAt(code, foreignRate(code)), that money's level. |
| 3164 | 9 | `public double yieldOf(Debt paper)` | The yield to maturity of a piece on the price a buyback pays: a RESULT of marketValue(), not the rate it was priced at (CD1). |
| 3175 | 4 | `public double priceOfPar(Debt paper)` | Where a piece trades against par, as a percentage of what is still owed on it: marketValue() over its outstanding principal x 100; 0 when nothing is owed. |
| 3194 | 12 | `public double valueOfAPoint(Debt paper)` | WHAT A POINT MOVES (CD6): what the piece's worth falls by if every rate on its curve (the world's for dollar paper, as marketValue() uses) rises a point, A_POINT - its pricing flows (pricingFlows()) worth at the curve... |
| 3212 | 4 | `public double durationOf(Debt paper)` | ...and the piece's duration, in years (CD6): valueOfAPoint() over its worth and the point, V / (marketValue x A_POINT) - the finite difference, the one definition. |

### what the month's close keeps for the debt screens (CD6, spec-city-debt.md section 7) (lines 3217-3373)

| line | len | member | says |
|---:|---:|---|---|
| 3241 | 1 | `void setRecordingForTest(boolean on)` |  |
| 3248 | 9 | `public void recordTheBook(int month)` | Records the month's close: every piece's price against par and its carrying value per 100 of what is owed (Debt.recordPath()), then the curve (the zero rates at CURVE_TENORS, the dial and the world's rates) in the cur... |
| 3258 | 17 | `private void recordCurve(int month)` |  |
| 3277 | 6 | `private double[] curveRowAgo(int months)` | The row recorded this many months before the newest, or null when none was: the book is read by the month, not by place. |
| 3285 | 4 | `public double[] curveMonthsAgo(int months)` | The city's zero rates at CURVE_TENORS as the curve stood this many months before the newest month recorded (0 the newest); null when that month was not kept - none recorded, or more than CURVE_KEPT - 1 months back. |
| 3291 | 4 | `public double[] worldCurveMonthsAgo(int months)` | ...and the world's, at the same tenors (foreignCurveRate()); null likewise. |
| 3297 | 4 | `public double policyRateMonthsAgo(int months)` | ...and the dial that month; NaN when that month was not kept. |
| 3303 | 1 | `public int curveBookSize()` | How many months the curve book holds. |
| 3306 | 5 | `double[][] curveBookToSave()` | The curve book as a save carries it: a copy, one row a month, oldest first - [month, dial, the city's rates, the world's]. |
| 3313 | 12 | `void restoreCurveBook(double[][] saved)` | ...and put back by a load; null (an older save) or a row of the wrong length (a changed tenor list) is not kept, and the book is built afresh from the next close. |
| 3327 | 3 | `public static boolean isTermPaper(Debt paper)` | True for the city's own term paper - serial and term, not the notes: what the central bank's dial holds. |
| 3332 | 5 | `public double termPrincipal()` | The city's own term paper outstanding, at face: the base of the holdings dial. |
| 3339 | 9 | `public double centralBankShareOfTerm()` | The share of it the central bank holds - the compression's measure. |
| 3359 | 3 | `public double centralBankShareOfPaper()` | The central bank's share of ALL the city's own paper outstanding, at face, every maturity - the notes it never buys in the denominator - the floor's measure (0.7.15, floorRate()). |
| 3364 | 9 | `private double centralBankShareWith(double soldAtHome)` | ...with this much more of the city's own paper sold at home, at face, none of it to the central bank, which never bids (UX15). |

### who holds it (0.7.1) (lines 3374-3389)

| line | len | member | says |
|---:|---:|---|---|
| 3377 | 5 | `public double householdPrincipal()` | What the city's households hold of its own paper, at face. |
| 3384 | 5 | `public double centralBankPrincipal()` | ...the central bank, at face. |

### the central bank's book, for its page (CBK1) (lines 3390-3603)

| line | len | member | says |
|---:|---:|---|---|
| 3401 | 4 | `public static int ladderRung(int monthsLeft)` | The rung of the ladder a piece with this many months left falls on, 0 to CENTRAL_BANK_LADDER.length. |
| 3407 | 5 | `public double centralBankValueOf(Debt paper)` | What the central bank's share of a piece would fetch today: marketValue() pro rata to its share of what is owed. |
| 3414 | 8 | `public double[] centralBankLadder(boolean atMarket)` | Its holdings by rung of the ladder (ladderRung()), at face or at market: CENTRAL_BANK_LADDER.length + 1 figures, adding to centralBankPrincipal() at face. |
| 3424 | 8 | `public double[] centralBankCarriedLadder()` | ...and what it carries each rung at (CBAC1): the face less its own discount on every line there, its paper at amortised cost. |
| 3434 | 5 | `public double centralBankMarketValue()` | Its whole book at market: what the market would pay for every share it holds today. |
| 3444 | 3 | `public double centralBankMarkGain()` | ...and the gain (a loss negative) the market shows on it against what it carries it at, unbooked: centralBankMarketValue() less its amortised cost, the face less its own discount on every line (CBAC1; against face unt... |
| 3453 | 5 | `public double centralBankUnearnedDiscount()` | CBAC1: the central bank's own discount on its paper, every line's, signed (a premium below nothing): its face less what it carries it at. |
| 3460 | 10 | `public double centralBankMonthsLeft()` | Its holdings' average months left, weighted by face; 0 holding nothing. |
| 3472 | 5 | `public double firmPrincipal()` | ...the businesses, at face (CD2, slice 4). |
| 3479 | 5 | `public double worldPrincipal()` | ...the world, at face (CD2, slice 5). |
| 3486 | 5 | `public double bankPrincipal()` | ...and the commercial bank: the domestic principal less the other four. |
| 3499 | 5 | `public double bankBook()` | ...of which the paper the bank has PAID for: what its book carries. |
| 3506 | 15 | `public double[] bookValues()` | Each holder's book at the curve: 0 the households, 1 the central bank, 2 the bank, 3 the businesses, 4 the world. |
| 3527 | 4 | `public double householdBookRatio()` | The households' book at market over its face: ONE RATIO A MONTH, which is what their paper counts for in their net worth and what the desk pays them for it. |
| 3538 | 4 | `public double firmBookRatio()` | The businesses' book at market over its face (CD2, slice 4): the households' twin, ONE RATIO A MONTH - what a dollar of face of their paper is worth, what the desk pays them for it. |
| 3544 | 10 | `public double firmBookYield()` | What the businesses' paper yields at today's curve: the households' twin, weighted by what the businesses hold of each piece; the short rate when they hold none. |
| 3561 | 4 | `public double worldBookRatio()` | The world's book at market over its face (CD2, slice 5): the households' twin, one ratio a month - what a dollar of face of the paper it holds is worth at the curve, which is what the auction counts of it beside its h... |
| 3567 | 10 | `public double householdBookYield()` | What the households' paper yields at today's curve (each piece's yieldOf(), its yield to maturity on the price a buyback pays), weighted by what they hold of each piece; the short rate when they hold none. |
| 3585 | 8 | `public double bankUnearnedDiscount()` | The discount the bank has not yet earned on what it holds: every piece's unaccreted remainder, in the share of its principal the bank holds. |
| 3597 | 1 | `public double getAccretedForBank()` |  |
| 3602 | 1 | `public double getAccretedForCentralBank()` |  |

### THE RATE, TAKEN APART - for the Finances screen and nothing else. (lines 3604-3911)

| line | len | member | says |
|---:|---:|---|---|
| 3630 | 5 | `public double rateAtPolicy(double policy)` | What the city would be quoted if the policy rate were this instead. |
| 3642 | 1 | `public double baseComponent()` | The floor everybody pays: the policy rate, or the bank's cost of funds if that is higher - on the share of the city's paper the bank and the households hold, since 0.7.15; the central bank's share is priced at the pol... |
| 3645 | 1 | `public double gdpSpread()` | What the debt costs against the size of the economy. |
| 3648 | 1 | `public double revenueSpread()` | ...and against what the city can actually collect. |
| 3651 | 3 | `public double gdpStress()` | How much of the worst case each measure has used up, 0 to 1. |
| 3655 | 3 | `public double revenueStress()` |  |
| 3660 | 1 | `public double overTheWorld()` | What the city's own rate is over the world's (0.7.36): the short end against worldRate() - the difference hot money follows. |
| 3663 | 1 | `public double overTheWorldAt(double policy)` | ...at a policy rate of the caller's: rateAtPolicy() against the world's. |
| 3666 | 1 | `public static double maxSpreadPerMeasure()` | The most either measure can add on its own. |
| 3669 | 1 | `public static double fullStressMultiple()` | Years of GDP, or of revenue, at which a measure has said all it can. |
| 3672 | 1 | `public double annualCapacityGdp()` | A year of output, as the market is pricing it. |
| 3675 | 1 | `public double annualCapacityRevenue()` | ...and a year of tax, likewise. |
| 3678 | 3 | `public boolean atCeiling()` | True when the quoted rate is pinned at the top of the curve. |
| 3693 | 3 | `public double expectedDialOver(int months)` | The dial the market expects, averaged over this many months, and nothing else in the rate: the compounded forwards less the credit spread. |
| 3698 | 3 | `public double creditSpread()` | What the credit judgement adds to the forward, as the curve carries it: the two spreads, or the room under the ceiling if less - the same in every month, the middle term of curveRate(m) == expectedDialOver(m) + credit... |
| 3703 | 3 | `public double expectedDialIn(int monthsAhead)` | The dial the market expects this many months ahead (0 this month: the floor). |
| 3751 | 3 | `public double floorRate()` | What a spotless city pays: the policy rate - since 0.7.0, see THE FLOOR IS REAL NOW - but never less than the money costs the bank that lends it. |
| 3762 | 3 | `private double floorAt(double policy)` | ...at a policy rate of the caller's: the one definition floorRate() and rateAtPolicy() both read, so the Policy tab's "what moving the dial does" splits the floor as the market does. |
| 3767 | 6 | `private double floorAt(double policy, double share)` | ...at this share of the city's paper in the central bank's hands. |
| 3781 | 3 | `public double bankFloorRate()` | The bank's floor, unsplit: the policy rate, or the bank's cost of funds plus Bank.MIN_MARGIN if that is higher - what the share of the city's paper the central bank does not hold is priced at, and the whole floor unti... |
| 3786 | 3 | `public double ceilingRate()` | What a hopeless one pays - both measures maxed out. |
| 3797 | 10 | `public void updateInterest()` | Re-prices the standing rate off what the city owes right now. |
| 3828 | 3 | `public double quoteRate(double requested, java.util.function.DoubleUnaryOperator faceOf)` | What a NEW loan of this size would cost - priced with itself included. |
| 3840 | 3 | `public double quoteRate(double requested, java.util.function.DoubleUnaryOperator faceOf, int months)` | ...at a maturity (0.7.1): the same fixed point, read as the curve's zero rate for that many months (none: the short rate). |
| 3845 | 3 | `public double quoteRate(double requested)` | Straight-line version for instruments whose face value IS the request. |
| 3850 | 3 | `public double quoteRate(double requested, int months)` | ...at a maturity. |
| 3869 | 11 | `public YieldCurve quoteCurve(double requested, java.util.function.ToDoubleFunction<YieldCurve> faceOf)` | THE CURVE A NEW LOAN IS PRICED ON, with itself included (CD1): the fixed point quoteRate() walks, returned as the whole curve instead of one rate read off it. |
| 3882 | 3 | `public YieldCurve quoteCurve(double faceIsRequest)` | ...for an instrument whose face value IS the request: one pass, the loan priced in. |
| 3901 | 10 | `private double debtAfterProceedsOf(double received)` | The debt the loan lands ON TOP OF - which is not simply what is owed now. |

### WHAT THE AUCTION STARTS FROM, AND WHERE A SALE GOES (CD2) (lines 3912-3942)

| line | len | member | says |
|---:|---:|---|---|
| 3928 | 3 | `public double fairYield(Auction.Kind kind, int months, double extraFace)` | The yield an auction of this paper starts from - fair (spec-city-debt.md section 4): what the curve says the paper is worth with `extraFace` of new debt on the books (quoteCurve(): the issue is priced into the credit ... |
| 3933 | 9 | `public static double fairYieldOn(YieldCurve curve, Auction.Kind kind, int months)` | ...read off a curve already in hand: the one the sale is priced on (Game.runAuction() asks quoteCurve() once and reads both from it). |

### FAIR AT THE SALE, FOR A FLOATER AND A LINKER (CD5, spec-city-debt.md (lines 3943-4105)

| line | len | member | says |
|---:|---:|---|---|
| 3961 | 8 | `public static double fairMargin(YieldCurve curve, double[] policyPath, int months)` | The margin over the policy rate that prices a floating-rate note of these months at 100 on this curve: each coupon at the dial the path expects when it is paid (FloatingRateNote.flowsFor()), the face at the end, found... |
| 3983 | 8 | `public static double fairRealCoupon(YieldCurve curve, double[] growth, int months)` | The real coupon that prices a NEW inflation-linked bond of these months at 100 on this curve: the first payment on a ratio of 1, each later month's grown by the growth the market expects (InflationLinkedBond.ratiosFor... |
| 3993 | 3 | `public double fairMargin(int months, double extraFace)` | fairMargin() on the curve a sale of `extraFace` is priced on and the dial the market expects now: the Borrow page's term column. |
| 3998 | 3 | `public double fairRealCoupon(int months, double extraFace)` | fairRealCoupon() on the curve a sale of `extraFace` is priced on and the index the market expects now. |
| 4008 | 4 | `public double breakevenInflation(int months, double extraFace)` | The inflation a linked line prices in (CD5): the nominal par yield of this term less the real coupon that prices a linked bond at 100 - the breakeven the market's two lines disagree by. |
| 4020 | 3 | `public double parYield(int months, double extraFace)` | The nominal coupon a new bullet bond of these months sells at par for (CD6): the par yield of the curve a sale of `extraFace` is priced on, YieldCurve.parYield() - the figure breakevenInflation() takes fairRealCoupon(... |
| 4035 | 6 | `public static double amortizingParYield(YieldCurve curve, int years)` | The one coupon that prices an amortizing bond of these years at 100 on a curve: every payment of its schedule at its own month's factor. |
| 4051 | 3 | `public Debt benchmarkLine(int years)` | The bond line a sale at this term goes into (spec-city-debt.md section 2.2, D6, D14): the city's own LongTermBond - not dollar paper, and not a callable one (CD4: a sale that is not callable never reopens a line that ... |
| 4061 | 13 | `public Debt benchmarkLine(int years, boolean callable)` | ...of a callable sale (CD4): a callable sale reopens only a callable line of the same term whose first call sits as far from its start as the sale's would (CallTree.firstCallYears()), and a sale that is not callable n... |
| 4075 | 4 | `public void clearDebts()` |  |
| 4080 | 4 | `public void setDebt(List<Debt> debts)` |  |
| 4087 | 4 | `static { ... }` |  |
| 4093 | 11 | `public void redenominate(double scale)` | The city's debt book, in the new unit. |

