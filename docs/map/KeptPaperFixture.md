# KeptPaperFixture.java - 700 lines · 29 methods · 2 constants · model

`ham/citybuildersim/KeptPaperFixture.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1).
> WHY: a bank below even the regulator's floor can legitimately sell too few new shares; a page's
> paper fixture must also cause the households' and debt-free firms' room, rather than recapitalise it.

**Uses:** [KeptCheck](KeptCheck.md) (93), [Game](Game.md) (26), [Sectors](Sectors.md) (26), [MoneyAudit](MoneyAudit.md) (20), [Auction](Auction.md) (17), [Equity](Equity.md) (16), [Debt](Debt.md) (11), [Bank](Bank.md) (11), [KeptBench](KeptBench.md) (9), [BankRules](BankRules.md) (6), [BusinessDebtManager](BusinessDebtManager.md) (6), [LongPlaytest](LongPlaytest.md) (5), [DebtQuote](DebtQuote.md) (5), [GameFiles](GameFiles.md) (4), [Sector](Sector.md) (3), [Borrowing](Borrowing.md) (3), [SaveWriter](SaveWriter.md) (3), [CapitalFlows](CapitalFlows.md) (3), [OutwardInvestment](OutwardInvestment.md) (2), [HouseholdBalance](HouseholdBalance.md) (2), [Household](Household.md) (2), [DebtManager](DebtManager.md) (2), [LongTermBond](LongTermBond.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1), [TreasuryLine](TreasuryLine.md) (1), [EconomyManager](EconomyManager.md) (1)

**Used by (2):** [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `KeptPaperFixture.ISSUER_CASH` | `40_000_000` | The issuer endowment: the selector must budget the same eight asks before this cash is actually granted. |
| 18 | `KeptPaperFixture.PANEL_SALES` | `KeptCheck.PAPER.length + 2` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `final Game game` |  |
| 28 | `final String at` |  |
| 29 | `final double pools, households` |  |
| 30 | `final java.util.Map<String, Double> bookings` |  |
| 31 | `double in, out, toHouseholds, fromHouseholds, own` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 688 | **type** `final class KeptPaperFixture` | Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1). |
| 14 | 1 | `private KeptPaperFixture()` |  |
| 26 | 33 | **type** `static final class FundingWindow` | Between-month fixture money has no production month line: declare it separately, never by rebasing a month's opening or subtracting a measured residual. |
| 33 | 6 | `FundingWindow(Game game, String at)` _(in KeptPaperFixture.FundingWindow)_ |  |
| 40 | 7 | `void injection(String label, double poolMoney, double householdMoney)` _(in KeptPaperFixture.FundingWindow)_ |  |
| 48 | 10 | `void close()` _(in KeptPaperFixture.FundingWindow)_ |  |
| 61 | 18 | `private static void audit(String at, MoneyAudit.Result money, MoneyAudit.Households hh)` | LongPlaytest.audit()/MoneyFixtures.householdsClose()'s ORIGINAL cent-or-1e-7 tests, for both identities. |
| 80 | 16 | `private static void auditMonth(Game game, String at)` |  |
| 97 | 3 | `static double ask(Game g)` |  |
| 101 | 3 | `private static double askForCash(Game g, double cash)` |  |
| 106 | 24 | `static double room(Game g, String at, int sales)` | Fund eligible buyers, then read their native, pending-allotment-net room. |
| 132 | 18 | `static Sector fundBusiness(Game g, double need, String at)` | Cause a real debt-free business's room, including cash and face already committed to unsettled sales. |
| 152 | 40 | `static double fundHouseholds(Game g, double target, boolean shares)` | Pay eligible cells from an externally prefunded treasury; native buyer means close the loop. |
| 194 | 15 | `private static void highScaleHouseholds(Game g)` | A real payer at a scale where a double's step exceeds CENT, after every shortage/sale/control law and with no later tick. |
| 211 | 24 | `static DebtQuote fullQuote(Game g, String[] paper, double face, double need)` | A native quote must offer the entire requested face; its bids at the ceiling also expose every buyer's room. |
| 236 | 3 | `static String[] longestTerm()` |  |
| 240 | 3 | `static String[] longestLinked()` |  |
| 249 | 58 | `static boolean underFloorMonth(Game g, boolean paidOffers)` | A genuine slice of existing RE loans, inside a played month's settlement hook. |
| 308 | 6 | `private static boolean belowFloor(Game g)` |  |
| 316 | 20 | `static void matureBorrower(Game g) throws Exception` | Insured young-city mortgages are the treasury's loss; first grow a native uninsured RE book large enough to test the bank. |
| 338 | 15 | `static boolean fundingIsShort(Game g)` | The native bank's funding test, after an actual loss: three home offers cannot fill it and the world will not. |
| 355 | 36 | `private static java.util.Set<Debt> buyPriorPaper(Game g, KeptBench bench) throws Exception` | One bounded batch of real pending household purchases, to settle at the next audited loss month. |
| 393 | 76 | `private static void buyNonbankShares(Game g)` | Pay a listed nonbank issuer through Game.consider()'s native offer/receipt route, without another month. |
| 471 | 20 | `private static boolean prepareScarceBankMonth(Game g, KeptBench bench) throws Exception` | Keep the original three audited loss months and paid paper; cause the remaining shortage after the final loss. |
| 492 | 11 | `static double[] scarceBankMonth(Game g, KeptBench bench) throws Exception` |  |
| 504 | 10 | `private static double[] closedCredit(Game g)` |  |
| 516 | 39 | `private static double[] qualifyingClose(Game g) throws Exception` | A disposable native replay selects preparation; the live case must still pass every original proof. |
| 557 | 27 | `static void worldControl(Game g)` | Separate native world control: use the real month and GDP, and wait real played months for an existing panic. |
| 586 | 24 | `static void bankControl(Game g)` | Fund actual eligible subscribers, then sell newly issued bank shares; there is no direct bank capital fallback. |
| 612 | 15 | `static void proof() throws Exception` | Called by default KeptCheck and its focused mode: unchanged proceeds/settles/holders/lifetime laws, after a caused bank loss. |
| 629 | 71 | `private static void paperProof() throws Exception` | The owned scratch city, with its played preparation audited independently of the ordinary city. |

