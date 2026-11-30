# BankStanceCheck.java - 450 lines · 19 methods · 0 constants · harnesses

`ham/citybuildersim/BankStanceCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The bank's restoration stance holds through a temporary return over its minimum (BKH1).
> WHY. The same alternate-equity fixture flickers under main's live classification;
> the monthly restoration decision must enter immediately and wait only on release.

**Uses:** [Bank](Bank.md) (65), [Game](Game.md) (18), [SaveFileCheck](SaveFileCheck.md) (14), [PolicyPreview](PolicyPreview.md) (6), [TreasuryFund](TreasuryFund.md) (5), [MoneyAudit](MoneyAudit.md) (4), [Equity](Equity.md) (4), [BankCheck](BankCheck.md) (3), [GameFiles](GameFiles.md) (3), [Sectors](Sectors.md) (3), [DebtManager](DebtManager.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [Founding](Founding.md) (1)

**Used by (2):** [KeptCheck](KeptCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 11 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 10 | 441 | **type** `public final class BankStanceCheck` | The bank's restoration stance holds through a temporary return over its minimum (BKH1). |
| 13 | 4 | `static void check(String label, boolean ok)` |  |
| 18 | 4 | `static void strike(Bank bank, int month)` |  |
| 23 | 3 | `static void equityAt(Bank bank, double amount)` |  |
| 27 | 28 | `static void straddling() throws Exception` |  |
| 56 | 6 | `static Bank under()` |  |
| 63 | 49 | `static void releaseAndReads()` |  |
| 113 | 45 | `static void offers()` |  |
| 159 | 38 | `static void savedHold()` |  |
| 199 | 10 | `static Game nativeCity(String label)` | A standing bank is built by the fixture, rather than waiting for a city's investor. |
| 215 | 15 | `static double lateDeskClose(Game g, double equityAfterMark)` | A stale desk carrying value is lost by Exchange.takeMonth's actual markSecurities writer, after the first resolve and the old dividend phase. |
| 237 | 16 | `static void lateUnderClose(Game g) throws java.io.IOException` | Solve the fixture's cash, not the assertion: native running/funding costs can exceed half a young bank's minimum. |
| 254 | 20 | `static void nativeReads(Game g)` |  |
| 275 | 6 | `static void adequateNativeClose(Game g)` |  |
| 282 | 14 | `static double[] creditEvidence(Game g)` |  |
| 297 | 20 | `static void creditReadersAgree(Game g)` |  |
| 319 | 13 | `static double minimumWithoutArrival(Game g)` | The final books with only this month's arriving hot deposits removed, using the bank's own minimum. |
| 334 | 40 | `static void lateMinimum() throws java.io.IOException` | Bound raw equity between the minimum before and after the native late hot-deposit writer. |
| 375 | 64 | `static void nativeClose() throws java.io.IOException` |  |
| 440 | 10 | `public static void main(String[] args) throws Exception` |  |

