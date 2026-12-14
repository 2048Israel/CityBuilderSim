# RealDollarCheck.java - 746 lines · 26 methods · 4 constants · harnesses

`ham/citybuildersim/RealDollarCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The two US dollars (batch WN4, D29; spec-nations 10 item 29, spec-exchange-rates 3.9): the in-game US$ inflating on the US's path, and the real US$ of
> 2015 the city's real GDP and a rate are shown in, for comparison only.
> 
> WHY. The dollar's prices were a seeded walk around a mean the founding screen's five chips set, pulled back to a flat trend: a US that inflated by one
> rule and a dollar that inflated by another. Where the city has the nations' moneys the world's price level is now the US's own, month by month, and
> the three comparison figures are made of it; a harness holds the level to the nations' path computed another way, the walk to the walk it always was,
> and each figure to the arithmetic it is defined by - a fixture that causes the condition, not the model's own number read back.
> 
> What this has to prove:
>   1. THE DOLLAR IS THE US'S (the full file): on Random and on Historical, 37 months of a city, the world's price level equals the US's price level
>      over its first January's level (the calendar's), computed from Nations' Januaries, to 1e-12 every month; the headline rate is this year's pace; the ring's realised
>      inflation is the level over the level a year ago; on Historical the Januaries equal the file's US CPI over 2000's; a pinned world holds; a
>      saved and loaded city follows the path again.
>   2. NO FILE, THE WALK (the literals): a city on the literals has the walk, its level the bare WorldEconomy's over the same months, to the bit.
>   3. D$ PER 2015 US$ is the rate times the level over the bridge (RealDollar.BRIDGE, EP1: the 2015 CPI over the founding year's, a founding US$ being
>      that many 2015 ones), and the rate over the bridge at founding.
>   4. REAL GDP IN 2015 US$ is the GDP over the index over the founding's rate, times the bridge.
>   5. THE REAL EFFECTIVE RATE: 100 at founding; the city's prices up 10% and nothing else moving reads 110; a partner's money 10% dearer against the
>      US$ with half the weight reads 100 x 1.1^-.5; the US alone with no trade; the weights are shares. And (WN5b, which names the partners on the Trade
>      screen): a town with no trade weighs no partner to name; with a finished year's trade the partners it weighs are named in nation order with
>      their shares (Game.realEffectivePartners()), the rate is made of exactly those partners to the bit, and a money that never changed is weighed at
>      its rate in the first January, else the file's first-year figure (how many nations take the fallback is counted, not assumed).
>   6. THE SHOCK (WorldEconomy.shockLevel(), the ensemble's import shock): on the path it is a factor the next month keeps, saved, and permanent; on the
>      walk it is the level times the size, which the pull then takes back, and what the old save-and-restore door did.
>   7. A CHANGE OF MONEY (WN6; pending row WN5-R): a nation that changed money since the first January (found in the file, in the Random town and in a
>      Historical one carried past a euro) is chained - RealDollar.moneyChain is [rate then / rate now] x [the US's prices then / now] x [its prices now /
>      then] for the year it changed - so that its real rate is held across the year; the town's real effective rate with trade on it alone is the chained
>      reading and not the old one; a nation that never changed reads as it did, to the bit. A partner is weighed in the money it is on in the
>      month (EP1b-A's review, delta 3): Ecuador in the sucre with 1999's chain in March 2000, in the US$ with 2000's from September.
>   8. THE HAND-OVER (MW1, WN4-W): a world saved on the US's path and loaded without the file walks on with its trend starting at the level it is handed,
>      not at 1 - so it is not pulled back toward 1 (the pre-MW1 walk is built from the same array and falls short of it); a world that never had a path,
>      and an older save's array, are as they were; a real city saved on the path and loaded on the literals does the same.

**Uses:** [RealDollar](RealDollar.md) (84), [WorldEconomy](WorldEconomy.md) (46), [Nations](Nations.md) (43), [Game](Game.md) (28), [ForeignAccounts](ForeignAccounts.md) (15), [Founding](Founding.md) (13), [WorldData](WorldData.md) (12), [ForeignCheck](ForeignCheck.md) (7), [PartnerTrade](PartnerTrade.md) (7), [GameFiles](GameFiles.md) (5), [WorldMoneys](WorldMoneys.md) (5), [Good](Good.md) (4), [NationalAccounts](NationalAccounts.md) (1)

**Used by (1):** [PartnersCheck](PartnersCheck.md)

## Sections

| line | section |
|---:|---|
| 127 | · 1 |
| 218 | · 2 |
| 242 | · 3 |
| 261 | · 4 |
| 278 | · 5 |
| 397 | · 6 |
| 477 | · 7 |
| 651 | · 8 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `RealDollarCheck.out` | `System.out` |  |
| 48 | `RealDollarCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 51 | `RealDollarCheck.SEED` | `20_261_031L` | The path seed the cities are founded on. |
| 400 | `RealDollarCheck.GROWING` | `new WorldEconomy.UsPath() { @ Override public double level(int t) { return Ma...` | A synthetic US: 0.2% a month, 2.4% a year, so a shock is read against a path that moves. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 46 | `static int fails` |  |
| 65 | `int n, bad` |  |
| 66 | `String first` |  |
| 480 | `static Game effectiveTown` | The Random town section 5 played thirty months on, kept for section 7 (null until section 5 has a file to play on). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 44 | 703 | **type** `public class RealDollarCheck` | The two US dollars (batch WN4, D29; spec-nations 10 item 29, spec-exchange-rates 3.9): the in-game US$ inflating on the US's path, and the real US$ of 2015 the city's real GDP and a rate are shown in, for comparison o... |
| 53 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 59 | 3 | `static void close(String label, double got, double want, double tol)` | A figure the arithmetic gives, judged to a tolerance. |
| 64 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 68 | 7 | `void see(boolean ok, Supplier<String> what)` _(in RealDollarCheck.Tally)_ |  |
| 77 | 6 | `static void tally(String label, Tally t)` |  |
| 84 | 5 | `static void quietly(Runnable work)` |  |
| 90 | 1 | `static void play(Game city)` |  |
| 93 | 16 | `static Game town(String label, Founding founding)` | A trading town on a founding, as WorldMoneysCheck builds it, on a scratch folder; the world's file as named. |
| 110 | 1 | `static boolean same(double a, double b)` |  |
| 112 | 14 | `public static void main(String[] args)` |  |

### 1 (lines 127-217)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 7 | `static double usLevel(Nations nations, int usa, int t)` | The US's price level in month t over its first January's level, computed here from Nations' Januaries, log-linear between them. |
| 139 | 4 | `static double usPace(Nations nations, int usa, int t)` | The US's inflation in the year of month t: January over January, less one. |
| 144 | 73 | `static void theDollarIsTheUs()` |  |

### 2 (lines 218-241)

| line | len | member | says |
|---:|---:|---|---|
| 220 | 21 | `static void noFileTheWalk()` |  |

### 3 (lines 242-260)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 16 | `static void dollarsPer2015Usd()` |  |

### 4 (lines 261-277)

| line | len | member | says |
|---:|---:|---|---|
| 263 | 14 | `static void realGdp()` |  |

### 5 (lines 278-396)

| line | len | member | says |
|---:|---:|---|---|
| 280 | 116 | `static void realEffectiveRate()` |  |

### 6 (lines 397-476)

| line | len | member | says |
|---:|---:|---|---|
| 405 | 71 | `static void theShock()` |  |

### 7 (lines 477-650)

| line | len | member | says |
|---:|---:|---|---|
| 487 | 16 | `static int[] firstChange(Nations nations)` | The first nation, in the file's order, whose money changed since the first January (its Year.money differs from the year before's), and the first year it did, preferring one whose rate really moved (by more than 1%: E... |
| 505 | 9 | `static double chainBy(Nations nations, int usa, int n, int year)` | The chain as the brief defines it, written out: the product over each year of a change in (FIRST_YEAR, year] of [rate(Y-1)/rate(Y)] x [P_US(Y-1)/P_US(Y)] x [P_n(Y)/P_n(Y-1)]. |
| 516 | 4 | `static void tradeOnlyWith(Game town, int nation)` | Hands the town a finished year's trade with one nation alone, so that the real effective rate weighs it and no other (the door section 5 uses). |
| 521 | 13 | `static void changeOfMoney()` |  |
| 541 | 30 | `static void monthsMoney()` | A partner is weighed in the money it is on in the month, chained by year as moneyChain is (EP1b-A's review, delta 3): a Historical town trading with Ecuador alone reads the sucre's rate in March 2000 with the year bef... |
| 572 | 35 | `static void oneChange(String label, Game town)` |  |
| 612 | 38 | `static void chainAndGetter(String label, Game town, int n, Nations nations, WorldMoneys moneys, int usa, boolean changed)` | Weights the town's trade on one nation alone, brings the moneys on to the year after a change if they are not there, and holds the getter: a nation that changed reads as the definition says (against the way it was rea... |

### 8 (lines 651-746)

| line | len | member | says |
|---:|---:|---|---|
| 654 | 3 | `static void advance(WorldEconomy w, int from, int to)` | The months from..to, one advanceMonth each (on the path or the walk, as the world stands). |
| 658 | 88 | `static void walkOnFromThePath()` |  |

