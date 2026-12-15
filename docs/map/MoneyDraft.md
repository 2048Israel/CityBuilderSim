# MoneyDraft.java - 37 lines · 4 methods · 1 constants · model

`ham/citybuildersim/MoneyDraft.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A sum of money the player can release - typed, or put there by a preset, a step, a quote, a shortfall or a funding gap - with the
> money's epoch (Game.moneyEpoch()) of the figures it was worked out from.
> 
> WHY THIS EXISTS. REV-CUR1 delta 4, 2026-12-14: guarding each money-taking action against a reform missed every place a sum was
> worked out before the reform and put back after it. A preset chip held down while the month reformed the money wrote its old sum
> into the draft the reform had just cleared, the next draw took it for today's, and Borrow sent a hundred times the cash meant; a
> funding bond's quote, struck before, raised the old gap and the order built on it. The epoch now travels with the sum, never with
> the draw that shows it, and the model refuses a sum from another epoch (Game.current()).
> 
> A sum worked out in a draw takes that draw's epoch; one read off the model at the moment it is set, or typed into a box on show,
> today's. Two sums put together keep the older epoch, so a step drawn before a reform poisons the total it is added to.

**Used by (14):** [BorrowBench](BorrowBench.md), [BorrowScreen](BorrowScreen.md), [Borrowing](Borrowing.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [Game](Game.md), [GapFunding](GapFunding.md), [Kept](Kept.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MoneyReformCheck](MoneyReformCheck.md), [PolicyScreen](PolicyScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 19 | `MoneyDraft.NONE` | `new MoneyDraft(0, 0)` | Nothing: a draft cleared. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 22 | **type** `public record MoneyDraft(double amount, int epoch)` | A sum of money the player can release - typed, or put there by a preset, a step, a quote, a shortfall or a funding gap - with the money's epoch (Game.moneyEpoch()) of the figures it was worked out from. |
| 22 | 1 | `public MoneyDraft with(double to)` | The same sum's epoch with another amount: a draft cleared or replaced by what its own figures say. |
| 25 | 3 | `public MoneyDraft plus(double by, int stepEpoch)` | This plus a step worked out in `stepEpoch`: the older epoch of the two, so a stale part makes the whole stale; nothing has no epoch to give. |
| 30 | 4 | `public MoneyDraft less(double by, int stepEpoch)` | This less a step worked out in `stepEpoch`, never below nothing. |
| 36 | 1 | `public MoneyDraft pressedIn(int press)` | This sum as a press lets it go: the older of its own epoch and the press's (REV-CUR1 delta 5), so a press taken before a reform is refused. |

