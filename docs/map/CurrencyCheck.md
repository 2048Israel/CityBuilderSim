# CurrencyCheck.java - 1,852 lines · 56 methods · 10 constants · harnesses

`ham/citybuildersim/CurrencyCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Proves the currency under a central bank (0.7.2): the rate answers to the
> real rate, the vault is spent defending it, and the dial and the carry
> appetite have lost their stops. Not part of the game.
> 
> WHY THIS EXISTS. Jerus: "i think we need to uncap the rate... but if we
> do... what happens to everyone?" Until 0.7.2 repriceCurrency() moved the
> rate by the whole inflation differential every month, unbounded, while the
> support a high rate gave it saturated at 13 points over the world (the
> old MAX_RATE_PRESSURE .8 over the old ForeignAccounts.RATE_PULL 6), the
> hot money's appetite at six (CapitalFlows.MAX_SPREAD) and the dial at 25%
> (DebtManager.MAX_POLICY_RATE). So a city whose prices rose 40% a year saw
> its currency fall 40% a year by rule, whatever its central bank did - the
> 0.6.9 year book, a-reserve-defends-a-currency.md section 1 - and the
> vault's absorption cost nothing: no dollar ever left it. The design is
> the-central-bank.md section 8; the batch is its D.
> 
> What it has to prove, a section each, every one a fixture that causes the
> condition rather than waiting for it:
> 
>   1. THE REAL RATE HOLDS THE CURRENCY AT A LEVEL, AND THE INFLATION
>      DIFFERENTIAL REACHES IT ONLY THROUGH PARITY'S TREND (restated for XR1,
>      docs/studies/spec-exchange-rates.md 3.2-3.3: the 0.7.2 premise that
>      inflation moves no rate by rule is retired, parity's trend is followed
>      one for one). A quiet-market currency, trade in balance, the vault
>      empty (so the cover's premium is RISK_PREMIUM), parity held at 1.2
>      with the city at 20% and the world at 2%: after 120 months under each
>      of three dials the rate is the trend and the real gap's, the balance's
>      and the cover's levels reached, to the model's own getters; a dial that
>      pays over the world's real rate holds it under the neutral dial's, one
>      that pays under it over it, and the neutral dial's is parity's trend
>      times the cover's premium alone.
>   2. INFLATION MOVES THE RATE WITH PARITY'S TREND AND NO FURTHER: with the
>      real gap at nothing, no deficit, the vault at THIN_COVER or more and
>      the market quiet, ten months of 40% inflation put each month's rate on
>      getParityTrend(), and the rate ends above where it began.
>   3. THE DEFENCE SPENDS. A vault of US$10M at six months' cover against a
>      month with a US$2M deficit and a month the D$ would fall by more than
>      the deficit's cap sells exactly absorption() x US$2M; the vault falls
>      by it; the sale lifts the D$ by INTERVENTION_IMPACT x what it fetched
>      over a year of GDP (the intervention's move, which replaces the old
>      damping of a push); cover falls. An empty vault sells nothing and
>      lifts nothing. A surplus month with the currency rising sells nothing
>      and buys nothing. A vault of US$500k against the same deficit sells
>      all of it and meets 500k / 2M of it, not absorption(). New in XR1
>      (the lean smooths): a small fall sells only what takes back
>      absorption() of it.
>   4. WHAT IT FETCHES IS THE CENTRAL BANK'S CAPITAL, NOT MONEY DESTROYED.
>      On a bare balance sheet: the sale leaves M0, issued and retired
>      exactly where they were, takes equity down by exactly what the dollars
>      fetched at the rate they were sold at (the vault's fall), and leaves
>      the remittance, the loss carried and the month's profit alone. In a
>      real city, the month it is defended (CAUSED, FS10: after WARM_MONTHS
>      of the town's play, the last reprice's shadow put FALL_PLACED under
>      the rate through the saved array, and hot money placed at its largest
>      position to leave, a fall and a deficit) and every month of ten years
>      after (played): M0 moves by the money made and nothing else, nothing is retired
>      but what the named operations take back, the audit closes and
>      declares nothing for the defence, the remittance is the month's
>      profit, and equity less the vault is what the bank owes; a save keeps
>      the sale and the equity line. And every month Game hands the currency
> ... (31 more lines in the source)

**Uses:** [ForeignAccounts](ForeignAccounts.md) (64), [Currency](Currency.md) (54), [Game](Game.md) (49), [DecisionLog](DecisionLog.md) (25), [Formats](Formats.md) (17), [Good](Good.md) (17), [DebtManager](DebtManager.md) (16), [ForeignCheck](ForeignCheck.md) (14), [BusinessInvestment](BusinessInvestment.md) (11), [SpreadPlanner](SpreadPlanner.md) (11), [BuildingsTemplate](BuildingsTemplate.md) (9), [KeptBench](KeptBench.md) (8), [CapitalFlows](CapitalFlows.md) (7), [GameFiles](GameFiles.md) (7), [GoodsMarket](GoodsMarket.md) (7), [CentralBank](CentralBank.md) (6), [Founding](Founding.md) (5), [PriceIndex](PriceIndex.md) (5), [PriceLevel](PriceLevel.md) (5), [MoneyAudit](MoneyAudit.md) (4), [Sectors](Sectors.md) (4), [Forestry](Forestry.md) (4), [NewUnit](NewUnit.md) (4), [TempDirs](TempDirs.md) (3), [LandManager](LandManager.md) (3), [Resource](Resource.md) (3), [Debt](Debt.md) (2), [CoalMining](CoalMining.md) (2), [Bank](Bank.md) (2), [FoodProcessing](FoodProcessing.md) (2)... and 15 more

**Used by (6):** [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [ForeignCheck](ForeignCheck.md), [InterventionCheck](InterventionCheck.md), [VaultMoneysCheck](VaultMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 198 | 1. the real rate holds a level; inflation arrives through parity's trend |
| 272 | 2. inflation moves the rate with parity's trend, and no further |
| 314 | 3. the defence spends |
| 535 | 4. the dollars it sells are capital, not money destroyed |
| 839 | 5. the stops are gone |
| 918 | 6. the currency's guards are a billion either way |
| 1131 | 7. the city's one sign, and a foreign mark that is never it |
| 1188 | 8. what a city keeps is written in its own money, whichever city the window shows (REV-UX8) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 143 | `CurrencyCheck.OLD_DIAL_STOP` | `.25` | The dial's stop until 0.7.2, for the assertion that it is gone. |
| 146 | `CurrencyCheck.OLD_SPREAD_STOP` | `.06` | The hot money's old stop, likewise: six points. |
| 149 | `CurrencyCheck.OLD_MAX_RATE` | `100` | The currency's guard above until 0.7.3, a hundred local dollars to one of theirs - for the assertions that a rate goes past it. |
| 152 | `CurrencyCheck.OLD_MIN_RATE` | `.01` | ...and below, a hundredth. |
| 165 | `CurrencyCheck.TRADING_MONTHS` | `24 + 12` | The months a fixture trades before its test month: 24, the currency's settling months until XR1, and a year more for the trailing figures to settle. |
| 538 | `CurrencyCheck.WARM_MONTHS` | `12` | FS10: the months the real town of section 4 is played as it always was (its trade, its trailing output and its first year of a vault) before the month that is set up for the defence. |
| 541 | `CurrencyCheck.FALL_PLACED` | `8 * ForeignAccounts.MARKET_SIGMA` | ...and how far under the rate the last reprice's shadow is put (logs): eight of the market's monthly swings, more than the float's news in one month can take back, so the fall the lean reads does not hang on the seede... |
| 544 | `CurrencyCheck.SHADOW_SLOT` | `78, HELD_SLOT = 79` | ForeignAccounts.toSaveArray()'s slots for the log of the last reprice's shadow rate and whether that reprice held the rate away from it (restore() reads them so; ExchangeRateCheck's SHADOW_SLOT and HELD_SLOT). |
| 799 | `CurrencyCheck.Before.broken` | `new int [ 5 ]` |  |
| 974 | `CurrencyCheck.HISTORY_CENT` | `.006` | The history keeps a month's figure to the cent, so a sum of its months is read to within half a cent of each. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 123 | `static int fails` |  |
| 124 | `static PrintStream out` |  |
| 125 | `static PrintStream quiet` |  |
| 800 | `final double m0, equity, notVault, remittance, loss` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 121 | 1732 | **type** `public class CurrencyCheck` | Proves the currency under a central bank (0.7.2): the rate answers to the real rate, the vault is spent defending it, and the dial and the carry appetite have lost their stops. |
| 127 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 132 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 155 | 8 | `static MoneyAudit.Result month(double exports, double imports, double capitalIn, double capitalOut)` | A synthetic month: the trade and the financial account are all takeMonth() reads. |
| 168 | 7 | `static ForeignAccounts settled(double exports, double imports, double gdp)` | A currency that has traded the same month, over and over, for TRADING_MONTHS: its market quiet (a bare ForeignAccounts is unseeded) and not yet repriced. |
| 177 | 3 | `static double lift(ForeignAccounts fx)` | What a sale of what the defence fetched lifts the D$ by, in logs (ForeignAccounts, THE FLOAT, step 7): the interventions' rule (INTERVENTION_IMPACT x the local money over a year of the GDP the model weighs it against,... |
| 181 | 16 | `public static void main(String[] args) throws Exception` |  |

### 1. the real rate holds a level; inflation arrives through parity's trend (lines 198-271)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 72 | `static void realRate()` |  |

### 2. inflation moves the rate with parity's trend, and no further (lines 272-313)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 40 | `static void spiral()` |  |

### 3. the defence spends (lines 314-534)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 4 | `static ForeignAccounts defended(double exports, double imports, double gdp, double vaultUsd, double capitalOut)` | A currency past settling on a trailing deficit, a vault of this many dollars bought at 1.00, and then the month under test: the same trade and this much capital leaving. |
| 327 | 14 | `static ForeignAccounts defended(double exports, double imports, double gdp, double vaultUsd, double capitalOut, double settling...` | ...and, when `settlingOut` is more than nothing, that much capital leaving every month of the settling too: a chronic deficit, so the trailing balance is the month's own. |
| 343 | 3 | `static double need(double absorption, double fall, double gdpTrailing, double rate)` | The dollars it takes to take back `absorption` of a fall of `fall` (logs) at INTERVENTION_IMPACT, on a GDP and a rate (ForeignAccounts, THE FLOAT, step 7): the need. |
| 348 | 4 | `static double expectedSale(double absorption, double fall, double gdpTrailing, double rate, double deficitUsd, double vaultUsd)` | What the lean sells in a month the D$ would fall by `fall`: the need, at most absorption() x the month's deficit, at most the vault; nothing on a rise or with no deficit. |
| 360 | 7 | `static double firstFall(ForeignAccounts fx, double gap)` | The fall the FIRST reprice of a fixture from defended() makes, from its figures alone (the rate at 1.00, nothing repriced before, the market quiet, parity at 1): the gated gap, balance and cover levels reached in one ... |
| 368 | 166 | `static void defence()` |  |

### 4. the dollars it sells are capital, not money destroyed (lines 535-838)

| line | len | member | says |
|---:|---:|---|---|
| 551 | 8 | `static void shadowUnder(ForeignAccounts fx, double gap)` | The last reprice's shadow put this log gap UNDER the rate, through the saved array put back with that slot changed (as ExchangeRateCheck.setTheShadowGap does for a peg's): the month's fall is struck from where the sha... |
| 561 | 7 | `static void hotMoneyPlaced(Game g, double stock)` | The city's hot money placed by name up to this stock (CapitalFlows.placeArrivalForTest, as InterestAbroadCheck.setHotStock and CurrencyRegimeCheck.placeHotMoney place it), and the bank that funds it moved as Game move... |
| 569 | 223 | `static void capital() throws Exception` |  |
| 798 | 40 | **type** `static final class Before` | The central bank and the vault as a month opened, and the five claims section 4 holds each month against them. |
| 802 | 7 | `Before(CentralBank cb)` _(in CurrencyCheck.Before)_ |  |
| 810 | 27 | `void monthHeld(Game city, String named)` _(in CurrencyCheck.Before)_ |  |

### 5. the stops are gone (lines 839-917)

| line | len | member | says |
|---:|---:|---|---|
| 840 | 77 | `static void uncapped() throws Exception` |  |

### 6. the currency's guards are a billion either way (lines 918-1130)

| line | len | member | says |
|---:|---:|---|---|
| 921 | 7 | `static ForeignAccounts at(double rate)` | A settled currency, trade in balance and the vault empty, put at this rate the way a save would put it. |
| 930 | 3 | `static void month(ForeignAccounts fx, double parityLevel, double realGap)` | One month of it: the same balanced trade, the city's price level at this (so parity at it, in founding money), and this real gap, repriced. |
| 935 | 6 | `static void month(ForeignAccounts fx, double parityLevel, double realGap, double unit)` | ...in a unit this many of the founding's: the trade and the output are money, and a reform divides them. |
| 943 | 5 | `static int foreignPieces(DebtManager books)` | How many pieces the ledger carries in a foreign money. |
| 950 | 19 | `static Game dollarCity() throws Exception` | A real city (as section 4 builds one) that owes one US$ bond, sold through Game.handleForeignLogic() as the player's Borrow abroad sells it: its books opened on what the sale raised, the piece valued at the rate of th... |
| 971 | 1 | **type** `record Month(double start, double end, double booked, double expected, double unlearned)` | One real month of a city's: the rate it began on, the rate it ended on, the line it booked, and the line the pieces say it should be. |
| 982 | 19 | `static Month extremeMonth(Game city, double start)` | The city's currency put at {@code start} the way a save puts it (its debt told the same rate, as the load path does: the pieces were last valued where the currency stood), one whole month played, and then read: the bo... |
| 1002 | 128 | `static void unguarded() throws Exception` |  |

### 7. the city's one sign, and a foreign mark that is never it (lines 1131-1187)

| line | len | member | says |
|---:|---:|---|---|
| 1132 | 55 | `static void theSign()` |  |

### 8. what a city keeps is written in its own money, whichever city the window shows (REV-UX8) (lines 1188-1852)

| line | len | member | says |
|---:|---:|---|---|
| 1191 | 10 | `static Game cityOf(String label, Currency money)` | A founded city of this money with the euro's rate this month, homes and shops, and cash for a plot. |
| 1203 | 7 | `static java.util.List<String> keptBy(Game g)` | Every line the city keeps in words but a plot's receipt, whose sellers are paid in theirs: its decisions, its treasury's lines, its investors' words. |
| 1212 | 5 | `static String lastOf(Game g, String kind, String words)` | The last decision of this kind in the city that holds these words; nothing when none does. |
| 1219 | 15 | `static void decide(Game g, Currency shown)` | The player's decisions in one city with the other on the window, and a month of it. |
| 1235 | 91 | `static void twoCities() throws ReflectiveOperationException, IOException` |  |
| 1328 | 152 | `static void reformedDecisions(Game north, Game south) throws ReflectiveOperationException, IOException` | Reforms the city whose suffix money is off screen, and loads its actual decisions from slot 10. |
| 1481 | 11 | `private static Game loadReform(GameFiles files, Currency shown)` |  |
| 1494 | 13 | `private static void checkSmallDecisions(Game city, double duty, double peg, String stage)` | History prints the labels directly. |
| 1508 | 3 | `private static boolean positiveWithin(double actual, double expected, double tolerance)` |  |
| 1512 | 4 | `private static double displayedNumber(String label, String pattern)` |  |
| 1518 | 5 | `private static String recordedAmount(double thousands, Currency own)` | The expected display for a recorded total in model thousands. |
| 1524 | 3 | **type** `private record InvestmentHold(String slot, DoubleFunction<String> word, double originalCost)` |  |
| 1525 | 1 | `InvestmentHold(String slot, DoubleFunction<String> word)` _(in CurrencyCheck.InvestmentHold)_ |  |
| 1529 | 30 | `private static List<InvestmentHold> investmentHolds(Game city) throws ReflectiveOperationException` | File the planners' money refusals through the same path as the monthly investors. |
| 1560 | 18 | `private static InvestmentHold branchFeeHold(Game city, Method consider) throws ReflectiveOperationException` |  |
| 1579 | 4 | `private static String branchFeeWords(double fees, double cost, Currency own, double factor)` |  |
| 1584 | 25 | `private static InvestmentHold steelPriceHold(Game city, Method consider) throws ReflectiveOperationException` |  |
| 1610 | 35 | `private static InvestmentHold meatPriceHold(Game city, Method consider) throws ReflectiveOperationException` |  |
| 1646 | 57 | `private static void fileFarmHold(Game city, Method consider, List<InvestmentHold> holds) throws ReflectiveOperationException` |  |
| 1704 | 20 | `private static void extractionHolds(Game city, ExtractionSector sector, BuildingsTemplate building, Good product, Method consid...` |  |
| 1725 | 5 | `private static void setQuote(Game city, Good good, double quote)` |  |
| 1731 | 13 | `private static InvestmentHold fileExtractionHold(Game city, ExtractionSector sector, SpreadPlanner.Candidate candidate, String ...` |  |
| 1745 | 25 | `private static void nestedHolds(Game city, Method consider, List<InvestmentHold> holds) throws ReflectiveOperationException` |  |
| 1771 | 17 | `private static void fileNestedLoss(Game city, Method consider, BusinessInvestment.Decision decision, SpreadPlanner.Candidate ca...` |  |
| 1789 | 8 | `private static void fileHold(Game city, Method consider, BusinessInvestment.Decision decision, InvestmentHold hold, boolean mon...` |  |
| 1798 | 11 | `private static String holdWords(SpreadPlanner.Candidate candidate, double hurdle, SpreadPlanner planner, Currency own, double f...` |  |
| 1810 | 3 | `private static String lossWords(String name, double earns, Currency own, double factor)` |  |
| 1814 | 28 | `private static void checkHolds(Game city, List<InvestmentHold> holds, int factor, String stage)` |  |
| 1844 | 8 | `private static void checkSavedWords(Path file) throws IOException` | No rendered local amounts or MoneyText.Writer tokens belong in the saved JSON. |

