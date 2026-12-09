# KeptPaperFixture.java - 465 lines · 20 methods · 0 constants · model

`ham/citybuildersim/KeptPaperFixture.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

> Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1).
> WHY: a bank below even the regulator's floor can legitimately sell too few new shares; a page's
> paper fixture must also cause the households' and debt-free firms' room, rather than recapitalise it.

**Uses:** [KeptCheck](KeptCheck.md) (64), [Sectors](Sectors.md) (19), [Auction](Auction.md) (17), [Game](Game.md) (15), [MoneyAudit](MoneyAudit.md) (15), [Equity](Equity.md) (10), [Debt](Debt.md) (9), [Bank](Bank.md) (8), [BankRules](BankRules.md) (6), [BusinessDebtManager](BusinessDebtManager.md) (5), [DebtQuote](DebtQuote.md) (5), [Sector](Sector.md) (3), [Borrowing](Borrowing.md) (3), [KeptBench](KeptBench.md) (3), [CapitalFlows](CapitalFlows.md) (3), [LongPlaytest](LongPlaytest.md) (2), [OutwardInvestment](OutwardInvestment.md) (2), [Household](Household.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [LongTermBond](LongTermBond.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1), [TreasuryLine](TreasuryLine.md) (1), [DebtManager](DebtManager.md) (1), [GameFiles](GameFiles.md) (1)

**Used by (1):** [KeptCheck](KeptCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 20 | `final Game game` |  |
| 21 | `final String at` |  |
| 22 | `final double pools, households` |  |
| 23 | `final java.util.Map<String, Double> bookings` |  |
| 24 | `double in, out, toHouseholds, fromHouseholds, own` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 455 | **type** `final class KeptPaperFixture` | Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1). |
| 12 | 1 | `private KeptPaperFixture()` |  |
| 19 | 33 | **type** `private static final class FundingWindow` | Between-month fixture money has no production month line: declare it separately, never by rebasing a month's opening or subtracting a measured residual. |
| 26 | 6 | `FundingWindow(Game game, String at)` _(in KeptPaperFixture.FundingWindow)_ |  |
| 33 | 7 | `void injection(String label, double poolMoney, double householdMoney)` _(in KeptPaperFixture.FundingWindow)_ |  |
| 41 | 10 | `void close()` _(in KeptPaperFixture.FundingWindow)_ |  |
| 54 | 18 | `private static void audit(String at, MoneyAudit.Result money, MoneyAudit.Households hh)` | LongPlaytest.audit()/MoneyFixtures.householdsClose()'s ORIGINAL cent-or-1e-7 tests, for both identities. |
| 73 | 16 | `private static void auditMonth(Game game, String at)` |  |
| 90 | 3 | `static double ask(Game g)` |  |
| 95 | 24 | `static double room(Game g, String at, int sales)` | Fund eligible buyers, then read their native, pending-allotment-net room. |
| 121 | 18 | `static Sector fundBusiness(Game g, double need, String at)` | Cause a real debt-free business's room, including cash and face already committed to unsettled sales. |
| 141 | 22 | `static void fundHouseholds(Game g, double target, boolean shares)` | Credit actual eligible cells; spareForPaper/offeringMeans, rather than a copied budget formula, close the loop. |
| 165 | 24 | `static DebtQuote fullQuote(Game g, String[] paper, double face, double need)` | A native quote must offer the entire requested face; its bids at the ceiling also expose every buyer's room. |
| 190 | 3 | `static String[] longestTerm()` |  |
| 194 | 3 | `static String[] longestLinked()` |  |
| 202 | 59 | `static void underFloorMonth(Game g, boolean paidOffers)` | A genuine slice of existing RE loans, inside a played month's settlement hook. |
| 263 | 16 | `static void matureBorrower(Game g)` | Insured young-city mortgages are the treasury's loss; first grow a native uninsured RE book large enough to test the bank. |
| 281 | 14 | `static boolean fundingIsShort(Game g)` | The native bank's funding test, after an actual loss: three home offers cannot fill it and the world will not. |
| 297 | 54 | `static void scarceBankMonth(Game g, KeptBench bench) throws Exception` | Buy actual city paper before the final loss; paid holdings, rather than a cash setter, cause scarce subscribers. |
| 353 | 27 | `static void worldControl(Game g)` | Separate native world control: use the real month and GDP, and wait real played months for an existing panic. |
| 382 | 24 | `static void bankControl(Game g)` | Fund actual eligible subscribers, then sell newly issued bank shares; there is no direct bank capital fallback. |
| 408 | 57 | `static void proof() throws Exception` | Called by default KeptCheck and its focused mode: unchanged proceeds/settles/holders/lifetime laws, after a caused bank loss. |

