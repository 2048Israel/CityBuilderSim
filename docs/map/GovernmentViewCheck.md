# GovernmentViewCheck.java - 503 lines · 13 methods · 0 constants · harnesses

`ham/citybuildersim/GovernmentViewCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The government's wealth bands and advice, measured without moving its books (GV1).
> 
> WHY. A ratio that omits the vault, counts the fund's cash twice, annualises
> an unfinished history or changes the market by being read misleads a player.
> 1. Boundaries and missing revenue. 2. Every asset and the debt counted once.
> 3. The last twelve months, including folded history. 4. Existing policy
> previews and buyback quotes, without changing cash, dials or debt.
> 5. A save restores the same reading before another month passes.
> 6. (UX20) The month without what is not tax: the taxes less all that was paid out, on the young town, the city of millions and a deficit.

**Uses:** [GovernmentView](GovernmentView.md) (166), [TaxPolicy](TaxPolicy.md) (12), [LongTermBond](LongTermBond.md) (11), [Game](Game.md) (9), [PolicyPreviewCheck](PolicyPreviewCheck.md) (7), [ResearchCheck](ResearchCheck.md) (6), [Debt](Debt.md) (5), [GameFiles](GameFiles.md) (4), [HistorySave](HistorySave.md) (4), [Buyback](Buyback.md) (4), [BudgetLines](BudgetLines.md) (4), [Alerts](Alerts.md) (3), [LongPlaytest](LongPlaytest.md) (3), [PolicyPreview](PolicyPreview.md) (3), [PayTier](PayTier.md) (3), [InflationLinkedBond](InflationLinkedBond.md) (2), [ShortTermTBill](ShortTermTBill.md) (2), [Equity](Equity.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [NationalAccounts](NationalAccounts.md) (1), [DebtManager](DebtManager.md) (1), [TempDirs](TempDirs.md) (1), [Unemployment](Unemployment.md) (1), [EconomyManager](EconomyManager.md) (1)

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 486 | **type** `public final class GovernmentViewCheck` | The government's wealth bands and advice, measured without moving its books (GV1). |
| 20 | 4 | `static void check(String label, boolean ok)` |  |
| 24 | 4 | `static void near(String label, double a, double b)` |  |
| 28 | 7 | `static void quiet(Runnable body)` |  |
| 37 | 52 | `static void bandMargin()` | GV1-R: a notice leaves a band only BAND_MARGIN of the bound past it; the ends are bandFor()'s, open and closed. |
| 90 | 190 | `public static void main(String[] args) throws Exception` |  |
| 287 | 26 | `static void withoutNonTax()` | UX20 (docs/queue/UX20.md 7, mockup 9): the month's result without the lines that are not tax - the overview says the surplus leans on them, and the figure is the model's: what the taxes BudgetLines names took in less ... |
| 315 | 12 | `static void taxLess(String when, Game g, boolean deficit)` | One month's withoutNonTax() against the accounts: BudgetLines' taxes less the spending, and the balance less the lines that are not tax and the gains. |
| 329 | 3 | `static void within(String label, double a, double b)` | Two sums of a budget's doubles are the same to a millionth of a thousand (revenue is in the thousands: under a cent). |
| 333 | 9 | `static<T> T quietly(java.util.concurrent.Callable<T> body)` |  |
| 344 | 71 | `static void buybackCache(Game g)` | GV1-R: the buyback quote is kept while nothing it was struck on has changed, and quoted afresh when any of it has. |
| 417 | 57 | `static void policyAdvice() throws Exception` | A played policy fixture supplies positive taxable books, followed by explicit pension and EI populations. |
| 475 | 9 | `static void setTax(TaxPolicy policy, int family, double rate)` |  |
| 486 | 17 | `static void checkTransfer(Game city, String forced)` | Both alternatives are positive in the initial fixture; caps then force each choice independently. |

