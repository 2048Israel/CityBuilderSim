# GdpOverYearCheck.java - 574 lines · 31 methods · 18 constants · harnesses

`ham/citybuildersim/GdpOverYearCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Verifies that the model reads a city's GDP over twelve months, in today's money, and not one month times twelve (GDV2).
> 
> WHY (GDV1, docs/studies/GDV1.md): the debt market's price, the bond buyers, the foreign accounts and the screens read the one
> month, getMonthGdp(), times twelve, and a grown city's GDP swings 19% a month on its builders' bursts - so a burst that put 40% on
> a month made the city look 40% richer to the debt market that month, and its rate fell on it. Jerus, 2026-12-18: "i agree 12 month
> figure". Every model reader now takes EconomyManager.getMonthGdpOverYear(), NationalAccounts.getAnnualisedGdp() over twelve (a
> city younger than a year scaled up from the months it has), and GDP per person is that year over the people on average across it.
> 
> What this has to prove:
>   1. THE MONTH OVER THE YEAR (NationalAccounts alone): a month of 140 after twelve of 100 moves the year by a twelfth of the burst
>      and getGdp() by all of it; three months of 100 read 100 a month, not 25; getAnnualGrowth() is NaN under 24 months and reads
>      the year against the year before it.
>   2. THE READERS ON THE YEAR (a played city): the debt market, the bond buyers' reading and the foreign accounts each hold the
>      month over the year, which is not the month; and a burst put on the last month moves the debt market's GDP by a twelfth of it
>      and the debt's spread by far less than the one month moved it.
>   3. A CURRENCY REFORM MID-YEAR: the twelve months are all in today's money after it, none in the old; and a city founded at a
>      rate (CUR2) reads a year of output that rate times a city founded at one, as a city read the month does.
>   4. PER PERSON OVER THE YEAR'S PEOPLE: the average of the graph's population over the months the year covers, the figure the
>      screens show over it, and the graph's own series over the same mean.
>   5. THE YEAR ACROSS A SAVE (REV-GDV2 1): a new save loads the debt market and the foreign accounts the live city had, to the bit;
>      main's format-69 save, which carries the one month in the market and the foreign accounts' own mean, loads the month over the
>      year from its saved months, and every other figure as the new save does.
>   6. THE YEAR AT FOUNDING'S PRICES (REV-GDV2 2): the header's and Partners' real year is each month over its own price index, summed.
>   7. THE YEAR'S PEOPLE AT THE CITY'S MONTH (REV-GDV2 8): a graph that stops short of the city's month gives the months of the year it
>      has, not a year ending at its own end; one that has none of the year gives today's people.
>   8. A CITY YOUNGER THAN A YEAR, ITS SKIP (REV-GDV2 5): the time skip's report changes the scaled year at both ends.
>   9. THE OPTIONAL REPORT (REV-GDV2 10): the month, the year and per person as the screens read them, on the young city.
>  10. ITS CENTRAL BANK'S LENDING (REV-GDV2 4): weighed against the scaled year, so a city lending a fiftieth of its year strikes no
>      premium, and the Policy screen's share is the same ratio.

**Uses:** [Game](Game.md) (32), [NationalAccounts](NationalAccounts.md) (23), [Founding](Founding.md) (5), [HistorySave](HistorySave.md) (5), [EconomyManager](EconomyManager.md) (4), [DebtManager](DebtManager.md) (4), [YearBook](YearBook.md) (3), [ForeignAccounts](ForeignAccounts.md) (3), [Currency](Currency.md) (3), [CentralBank](CentralBank.md) (3), [Denomination](Denomination.md) (2), [GameFiles](GameFiles.md) (2), [NewGameCheck](NewGameCheck.md) (2), [RealDollar](RealDollar.md) (2), [Expectations](Expectations.md) (2)

## Sections

| line | section |
|---:|---|
| 135 | 1. the month over the year |
| 185 | 2. the readers on the year |
| 264 | 3. a currency reform mid-year |
| 305 | 4. per person over the year's people |
| 343 | 5. the year across a save |
| 394 | 6. the year at founding's prices |
| 435 | 7. the year's people at the city's month |
| 469 | 8-10. a city younger than a year |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `GdpOverYearCheck.ASSERTED` | `new int [ 11 ]` |  |
| 50 | `GdpOverYearCheck.PLAYED_MONTHS` | `14` | How many months the played city plays before the readers are read: more than a year, so the year is whole. |
| 53 | `GdpOverYearCheck.PLAY_ON_LIMIT` | `6` | How many more months the played city may play for its month and its year to part by more than DIFFER, if the first do not. |
| 56 | `GdpOverYearCheck.DIFFER` | `1e-6` | How far apart, as a fraction of the year, the month and the month over the year must sit for a reader's choice between them to show. |
| 59 | `GdpOverYearCheck.BURST` | `0.40` | How much a month's GDP is put up in the burst: the 40% GDV1 measured on one month. |
| 62 | `GdpOverYearCheck.REFORM` | `Denomination.FACTORS [ Denomination.FACTORS.length - 1 ]` | The currency reform the played city makes mid-year: the largest the game offers, Denomination.FACTORS' last. |
| 65 | `GdpOverYearCheck.MONTH_AFTER_REFORM` | `0.25` | How far the year's GDP may move in the one month played after the reform, as a fraction of what it was: far from a thousandfold. |
| 68 | `GdpOverYearCheck.FOUNDING_RATE` | `60` | The rate per US dollar the twin is founded at (CUR2, NewGameCheck.foundingRates()'s), against the founding default. |
| 71 | `GdpOverYearCheck.TWIN_MONTHS` | `4` | How many months the two founded cities each play before their years are compared. |
| 74 | `GdpOverYearCheck.SAME` | `1e-12` | The relative tolerance of two figures the model computes the one way twice. |
| 77 | `GdpOverYearCheck.YEAR` | `YearBook.MONTHS_A_YEAR` | The months in the year the accounts and the graph read: YearBook's. |
| 80 | `GdpOverYearCheck.RECOMPUTED` | `1e-9` | The relative tolerance of a figure the check recomputes from the graph's stored series. |
| 346 | `GdpOverYearCheck.SLOT` | `10` | The scratch slot the played city is saved to and loaded from, as a player's reload: a check's, never 1-9. |
| 349 | `GdpOverYearCheck.FX_GDP_SLOT` | `68` | The foreign accounts' saved slot that holds their GDP, a month of it (ForeignAccounts.restore(), XR1's slot 68). |
| 397 | `GdpOverYearCheck.INDEX_STEP` | `0.04` | How much lower the graph's price index is set each month back in section 6: the played city's index has not moved yet (PriceIndex holds 1 until it has a rate). |
| 438 | `GdpOverYearCheck.GRAPH_SHORT` | `3` | How many months short of the city's month the graph is cut in section 7: a native save may carry an exact earlier prefix of its graph. |
| 472 | `GdpOverYearCheck.YOUNG_MONTHS` | `3` | The young city's months of output before its one-month skip: three, the reviewer's case. |
| 475 | `GdpOverYearCheck.YOUNG_FINANCED` | `0.02` | The young city's central bank's lending lately after its fifth month, as a share of the year the strip shows: under FINANCING_ANCHORED, which twelve-fifths of it is past. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `static int fails` |  |
| 44 | `static int section` |  |
| 47 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 41 | 534 | **type** `public class GdpOverYearCheck` | Verifies that the model reads a city's GDP over twelve months, in today's money, and not one month times twelve (GDV2). |
| 82 | 4 | `static void section(int n, String what)` |  |
| 87 | 5 | `static void check(String label, boolean ok)` |  |
| 94 | 8 | `static void close(String label, double actual, double expected, double tolerance)` | A figure the model computes against the one the check expects, within a relative tolerance. |
| 104 | 6 | `static void within(String label, double actual, double expected, double tolerance)` | A figure the model computes against the one the check expects, within an absolute tolerance (for a rate that may be zero). |
| 111 | 5 | `static void quietly(Runnable r)` |  |
| 117 | 5 | `static<T> T quietly(Supplier<T> r)` |  |
| 124 | 4 | `static Game founded(String label, Founding founding)` | A founded city, run and ready, in a folder of its own. |
| 129 | 3 | `static void play(Game g, int months)` |  |
| 133 | 1 | `static NationalAccounts accountsOf(Game g)` |  |

### 1. the month over the year (lines 135-184)

| line | len | member | says |
|---:|---:|---|---|
| 138 | 3 | `static void month(NationalAccounts na, double retail)` | A month of the accounts with `retail` sold and nothing else, as GdpCheck feeds them. |
| 143 | 1 | `static double overTheYear(NationalAccounts na)` | What EconomyManager.getMonthGdpOverYear() is: the year the screens show over twelve. |
| 145 | 39 | `static void theMonthOverTheYear()` |  |

### 2. the readers on the year (lines 185-263)

| line | len | member | says |
|---:|---:|---|---|
| 188 | 5 | `static Game played()` | The played city: founded and played PLAYED_MONTHS, every month a whole one, for sections 2 to 4 to read in turn. |
| 194 | 27 | `static void theReadersOnTheYear(Game g)` |  |
| 223 | 40 | `static void theBurst(Game g)` | A burst put on the last month, read by the debt market on the year and, set by hand, on the month. |

### 3. a currency reform mid-year (lines 264-304)

| line | len | member | says |
|---:|---:|---|---|
| 266 | 38 | `static void aReformMidYear(Game g)` |  |

### 4. per person over the year's people (lines 305-342)

| line | len | member | says |
|---:|---:|---|---|
| 307 | 35 | `static void perPersonOverTheYear(Game g)` |  |

### 5. the year across a save (lines 343-393)

| line | len | member | says |
|---:|---:|---|---|
| 352 | 6 | `static Game reloaded(Game g)` | The city saved to its scratch folder's slot and loaded into a Game of its own. |
| 359 | 34 | `static void theYearAcrossASave(Game g)` |  |

### 6. the year at founding's prices (lines 394-434)

| line | len | member | says |
|---:|---:|---|---|
| 400 | 7 | `static double withGraph(Game g, HistorySave graph, Supplier<Double> read) throws ReflectiveOperationException` | What `read` gives with the city's graph swapped for `graph`, the city's own put back after. |
| 409 | 25 | `static void theRealYear(Game g) throws ReflectiveOperationException` |  |

### 7. the year's people at the city's month (lines 435-468)

| line | len | member | says |
|---:|---:|---|---|
| 440 | 6 | `static double meanOf(double[] values, int count)` |  |
| 448 | 3 | `static double peopleWithTheGraphCutAt(Game g, int lastMonth) throws ReflectiveOperationException` | The year's people with the graph cut at `lastMonth`. |
| 452 | 16 | `static void peopleAtTheCitysMonth(Game g) throws ReflectiveOperationException` |  |

### 8-10. a city younger than a year (lines 469-574)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 6 | `static Game young()` | A city founded and played to YOUNG_MONTHS months of output: younger than a year, so its year is scaled from the months it has. |
| 486 | 3 | `static boolean scaled(NationalAccounts na)` | Whether a city's year, scaled from the months it has, is not the months' plain sum: a reader that took the one shows. |
| 490 | 13 | `static void theSkip(Game young)` |  |
| 505 | 6 | `static String reported(double figure)` | The report's figures as it writes them: Canadian grouping, at most two places (EconomyManager's formatter). |
| 512 | 20 | `static void theReport(Game young)` |  |
| 533 | 15 | `static void theLending(Game young)` |  |
| 549 | 25 | `public static void main(String[] args) throws Exception` |  |

