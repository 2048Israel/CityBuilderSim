# GovernmentPlayer.java - 121 lines · 4 methods · 9 constants · model

`ham/citybuildersim/GovernmentPlayer.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The test player's annual response to the government's wealth, shared by the playtest and its measuring drivers.
> 
> WHY (GV1/GV2, spec-wealth.md 3.2). Scripted income and property tax changes ignored the government's accumulating wealth and fought the
> study's policy rule. This is a player's move, called by LongPlaytest after a successful January; Game never calls it for a live city.
> Every lever it moves is open from the founding (OP1), so its first move can come in the first eligible January, month 13, with a full
> year's revenue history.
> 
> WHY IT READS THE TREASURY'S OWN POSITION (YTR1, folded into PW8, 2026-12-09). It read GovernmentView's wealth, which counts the vault's
> foreign reserves and the fund at its marks, and it gave the taxes away while the treasury's own cash was nil. In PW8's trace the
> playtest city filled its vault from m326 (207, then 18,199, then 33,478) and read 9.8 to 22 years rich, so by m410 the profit and sales
> taxes were 0 and the pensions and EI at their caps, with the treasury's cash at -17 to -145. Seed 10's fund marked its rescue
> warrants at 3.8e11. With those taxes gone, the playtest's ground rule (a quarter of the tax income) refused every ground bond, the
> land ran out, and the city held at 5,000 to 8,000 people for a hundred years. A finance ministry gives back only what it holds: this
> player reads positionYears(), with the vault left out and the fund at book, and gives nothing back while the cash is under
> CASH_MONTHS of spending.

**Uses:** [TaxPolicy](TaxPolicy.md) (4), [Game](Game.md) (4), [TreasuryFund](TreasuryFund.md) (4), [GovernmentView](GovernmentView.md) (4), [Equity](Equity.md) (2), [Unemployment](Unemployment.md) (1), [CityCalendar](CityCalendar.md) (1), [Exchange](Exchange.md) (1)

**Used by (2):** [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [LongPlaytest](LongPlaytest.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 26 | `GovernmentPlayer.PROFIT_STEP` | `.05` | The prototype's annual profit-tax move: five percentage points, small enough to give each year's response a chance to work. |
| 28 | `GovernmentPlayer.SALES_STEP` | `.02` | The prototype's annual sales-tax move: two percentage points, since it taxes turnover rather than profit. |
| 30 | `GovernmentPlayer.TRANSFER_STEP` | `.05` | The annual pension and EI move: five percentage points, the prototype's transfer step extended to both promised benefits. |
| 32 | `GovernmentPlayer.POOR_PROFIT_MAX` | `.30` | The prototype's estimated poor-side profit-tax ceiling, to rebuild the buffer without an ever-rising tax. |
| 34 | `GovernmentPlayer.POOR_SALES_MAX` | `TaxPolicy.DEFAULT_INCOME_TAX` | The prototype's poor-side sales-tax ceiling: stop at the tax's founding rate rather than raising the whole turnover bill further. |
| 36 | `GovernmentPlayer.POOR_PENSION_MIN` | `.30` | The prototype's estimated pension floor: rebuilding the buffer can trim a promise, but does not remove it. |
| 38 | `GovernmentPlayer.POOR_EI_MIN` | `Unemployment.DEFAULT_BENEFIT_RATE` | EI's poor-side floor is its existing default replacement, so the rule unwinds its increases rather than cutting the founding benefit. |
| 40 | `GovernmentPlayer.CASH_MONTHS` | `1` | The treasury's own cash this player keeps before giving anything back, in months of its spending (Game.monthOfSpending()): one, the month of net cash flows Canada's Department of Finance holds (Debt Management Report ... |
| 43 | `GovernmentPlayer.considered` | `new WeakHashMap<>()` | The January already considered for each city; weak keys let finished scratch cities go, without sharing a player's year across cities. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 99 | **type** `public final class GovernmentPlayer` | The test player's annual response to the government's wealth, shared by the playtest and its measuring drivers. |
| 45 | 1 | `private GovernmentPlayer()` |  |
| 53 | 32 | `public static synchronized boolean step(Game g)` | Consider this completed January once, returning true only if at least one dial actually moved. |
| 91 | 6 | `public static double positionYears(Game g)` | The treasury's own position in years of revenue, as this player reads it (YTR1): the treasury's cash, plus the fund's cash and its holdings at book (fundHoldingsAtBook()), less the debt GovernmentView counts, over the... |
| 109 | 12 | `public static double fundHoldingsAtBook(Game g)` | The fund's holdings past its cash, at a value that cannot spike (YTR1): each company's shares at the lower of the register's fair value and the fund's mark, its bonds as held, its preferred at par, and the bank's warr... |

