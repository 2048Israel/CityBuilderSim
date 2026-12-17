# MagnitudeSteps.java - 62 lines · 8 methods · 0 constants · model

`ham/citybuildersim/MagnitudeSteps.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The steps of a count, an area or an amount, following its leading digit.
> 
> WHY: fixed +10/+100 counts and million-dollar transfers took hundreds of
> presses in a large city (SZ1). One pure rule serves every magnitude control.

**Uses:** [Denomination](Denomination.md) (2), [Borrowing](Borrowing.md) (2), [Game](Game.md) (1)

**Used by (7):** [BondMarket](BondMarket.md), [BorrowScreen](BorrowScreen.md), [BuildScreen](BuildScreen.md), [FundScreen](FundScreen.md), [Pieces](Pieces.md), [StepsCheck](StepsCheck.md), [TradeScreen](TradeScreen.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 54 | **type** `public final class MagnitudeSteps` | The steps of a count, an area or an amount, following its leading digit. |
| 10 | 1 | `private MagnitudeSteps()` |  |
| 13 | 3 | `public static double[] count(double value)` | Leading steps for a count, in whole items. |
| 18 | 3 | `public static double[] money(double value, double foundingStep, Denomination denomination)` | Leading steps for local money, in model thousands today. |
| 23 | 6 | `public static double[] money(double value, double foundingStep, Denomination denomination, double reach)` | As above, with each step capped at the positive reach in today's thousands. |
| 31 | 3 | `public static double[] debtLot(double value, Game city, Borrowing.Ask ask)` | Leading debt steps against the live lot in the paper's own currency. |
| 36 | 9 | `private static double[] of(double value, double least)` | Leading unit, then its tenth, without duplicates or a step below least; an empty figure has just least. |
| 47 | 4 | `public static long count(long value, double step)` | A count moved by a step, clamped at zero and saturated before long arithmetic could wrap. |
| 53 | 9 | `public static double roundDown125(double value)` | The largest 1, 2 or 5 times a power of ten no greater than value. |

