# BankStanceCheck.java - 578 lines · 25 methods · 1 constants · harnesses

`ham/citybuildersim/BankStanceCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The bank's stance holds across its minimum: a capital plan begins at the first close under it and ends after a year of closes in a row at or over it (BKH1).
> 
> WHY. The stance was read fresh from each month's equity, so a bank crossing its
> minimum month by month swung UNDER_MINIMUM <-> REBUILDING and took its capital
> offer and its alert with it (docs/queue/BKH1.md).
> 
> WHAT THIS HAS TO PROVE
>   1. Equity crossing the minimum every month changes the stance once, where the
>      old rule, counted on the same fixture, changes it every month.
>   2. A fall is read at once, between two closes too, and no bank and a failed one
>      always read as they are; the plan ends after RESTORATION_MONTHS closes in a
>      row at or over the minimum, no sooner; reads and a second strike move nothing.
>   3. On the plan it makes no distribution: no dividend, common or preferred, no
>      buyback, no redemption, no warrant bought back. Off it, each is made.
>   4. Its lending does not read the plan: the curve and the keep-going rule are
>      those of a bank with the same books and no plan.
>   5. The offer is the size main's rule gives, to the cent, and takes the bank to
>      its target when that is inside the rule's band.
>   6. The save carries the plan to the bit; an old record starts from its equity.
>   7. In a played city: the offer stands with the plan, answered or not, and ends
>      with it; the dividend is where it was, before the late losses; a failure and
>      a resolution read at once; the credit desk lends on the plan.
>   8. A minimum raised by the month's hot money is read at that same close.

**Uses:** [Bank](Bank.md) (90), [Game](Game.md) (20), [SaveFileCheck](SaveFileCheck.md) (15), [TreasuryFund](TreasuryFund.md) (10), [PolicyPreview](PolicyPreview.md) (4), [Equity](Equity.md) (4), [GameFiles](GameFiles.md) (3), [MoneyAudit](MoneyAudit.md) (2), [DebtManager](DebtManager.md) (2), [BankCheck](BankCheck.md) (1), [Founding](Founding.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (2):** [KeptCheck](KeptCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `BankStanceCheck.SHARES` | `1_000_000` | The shares in issue a bare bank's preferred is written and its warrants valued against: enough that the room under Bank.WARRANT_MAX_SHARE never binds here (FWR1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 31 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 30 | 549 | **type** `public final class BankStanceCheck` | The bank's stance holds across its minimum: a capital plan begins at the first close under it and ends after a year of closes in a row at or over it (BKH1). |
| 36 | 4 | `static void check(String label, boolean ok)` |  |
| 41 | 4 | `static void close(String label, double got, double want, double tolerance)` |  |
| 46 | 4 | `static void strike(Bank bank, int month)` |  |
| 51 | 3 | `static void equityAt(Bank bank, double amount)` |  |
| 56 | 3 | `static double mid(Bank bank)` | Halfway from the minimum to the target. |
| 61 | 5 | `static Bank sound()` | A standing bank with a book, its capital over its target: no plan, nothing struck. |
| 68 | 6 | `static Bank under()` | ...and one whose month 1 closed under its minimum. |
| 75 | 30 | `static void straddling()` |  |
| 106 | 61 | `static void entryAndRelease()` |  |
| 169 | 48 | `static void distributions()` | Two banks with the same books, at twice the target: one on its plan, one off it. |
| 218 | 21 | `static void lending()` |  |
| 240 | 32 | `static void offers()` |  |
| 273 | 38 | `static void savedHold()` |  |
| 313 | 10 | `static Game nativeCity(String label)` | A standing bank is built by the fixture, rather than waiting for a city's investor. |
| 329 | 14 | `static double lateDeskClose(Game g, double equityAfterMark)` | A stale desk carrying value is lost by Exchange.takeMonth's actual markSecurities writer, after the first resolve and the dividend. |
| 350 | 16 | `static void lateCloseAt(Game g, java.util.function.Predicate<Bank> there, java.util.function.ToDoubleFunction<Bank> aim) throws...` | Solve the fixture's cash, not the assertion: what the month costs a young bank can exceed half its minimum. |
| 368 | 5 | `static void lateUnderClose(Game g) throws java.io.IOException` | A month that closes under the minimum, its bank solvent. |
| 375 | 5 | `static void bandClose(Game g) throws java.io.IOException` | A month that closes between the minimum and the target. |
| 382 | 6 | `static void adequateNativeClose(Game g)` | A month that closes far over the target. |
| 389 | 18 | `static void nativeReads(Game g)` |  |
| 409 | 5 | `static void deskLends(Game g, String when)` | The credit desk's rule at the month just played: what its bank's live capital gave it, never the plan. |
| 415 | 96 | `static void nativeClose() throws java.io.IOException` |  |
| 513 | 13 | `static double minimumWithoutArrival(Game g)` | The final books with only this month's arriving hot deposits removed, using the bank's own minimum. |
| 528 | 37 | `static void lateMinimum() throws java.io.IOException` | Bound raw equity between the minimum before and after the native late hot-deposit writer. |
| 566 | 12 | `public static void main(String[] args) throws Exception` |  |

