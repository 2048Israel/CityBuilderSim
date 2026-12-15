# FormatsCheck.java - 395 lines · 14 methods · 0 constants · harnesses

`ham/citybuildersim/FormatsCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Proves the shared readable percentage rule (SX1) and the one way a figure
> of money is written (UX8), without the toolkit.
> WHY: centuries of growth printed gains with sixteen digits; cost-basis
> returns and ratios need multiples, while an observed price span can have a CAGR.
> And the same money read "$14,155,161.0k" on a card, "16,765,275.6" in a
> statement and "$1000000B" on an axis, the minus before the sign or after it.
> 
> What it proves, a section each:
>   1. to 3. the percentages, the yearly growth, the multiples (SX1).
>   4. Every magnitude from $1 to $10^18 is written in one unit, k, M, B or T,
>      with three significant figures (whole dollars under ten thousand), and
>      reads as what it is to half of its last figure.
>   5. A price keeps its cents under $100 and three figures under $1.
>   6. A column of mixed magnitudes takes one unit, its largest's, said in its header.
>   7. An axis takes the unit its largest tick needs: to $4T it reads "$4T".
>   8. The minus is before the sign, for every writer and either side of the sign;
>      and a figure that reads nothing has none.
>   9. A factor prints three figures at most.
>  10. A planner's sentence is read in the page's figures, and nothing else in it moves.

**Uses:** [Formats](Formats.md) (87), [KeptBench](KeptBench.md) (13), [MoneyText](MoneyText.md) (10), [Currency](Currency.md) (7), [Bank](Bank.md) (2)

## Fields (state)

| line | field | says |
|---:|---|---|
| 25 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 372 | **type** `public class FormatsCheck` | Proves the shared readable percentage rule (SX1) and the one way a figure of money is written (UX8), without the toolkit. |
| 27 | 4 | `static void check(String label, boolean ok)` |  |
| 32 | 40 | `public static void main(String[] args)` |  |
| 74 | 8 | `static double readBack(String figure)` | A figure as it would be read back: its digits, its letter; NaN for one that does not parse. |
| 84 | 1 | `static int digits(String figure)` | The significant digits a figure prints: its digits less the zeros that lead it. |
| 86 | 35 | `static void oneUnit(Formats f)` |  |
| 122 | 61 | `static void prices(Formats f)` |  |
| 184 | 64 | `static void columns()` |  |
| 250 | 16 | `static Bank failed(boolean aYearAgo)` | A bank with $2M of assets that owes its depositors $400M, now or a year ago; $1.5M otherwise. |
| 268 | 5 | `static String axis(double step, double top)` | The ticks of an axis from 0 to its top, as the chart would write them. |
| 274 | 40 | `static void axes()` |  |
| 316 | 25 | `static void logAxes()` | REV-UX8: a log axis passed each gridline as its own axis's top, so "$10k", "$1M" and "$1B" stood on one axis. |
| 342 | 16 | `static void minus(Formats f)` |  |
| 359 | 23 | `static void factors()` |  |
| 383 | 12 | `static void sentences(Formats f)` |  |

