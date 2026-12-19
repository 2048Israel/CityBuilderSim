# GdpOverYearCheck.java - 349 lines · 18 methods · 12 constants · harnesses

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

**Uses:** [NationalAccounts](NationalAccounts.md) (17), [Game](Game.md) (14), [Founding](Founding.md) (4), [YearBook](YearBook.md) (3), [DebtManager](DebtManager.md) (3), [Denomination](Denomination.md) (2), [GameFiles](GameFiles.md) (2), [EconomyManager](EconomyManager.md) (2), [NewGameCheck](NewGameCheck.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [HistorySave](HistorySave.md) (1)

## Sections

| line | section |
|---:|---|
| 125 | 1. the month over the year |
| 175 | 2. the readers on the year |
| 254 | 3. a currency reform mid-year |
| 295 | 4. per person over the year's people |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `GdpOverYearCheck.ASSERTED` | `new int [ 5 ]` |  |
| 40 | `GdpOverYearCheck.PLAYED_MONTHS` | `14` | How many months the played city plays before the readers are read: more than a year, so the year is whole. |
| 43 | `GdpOverYearCheck.PLAY_ON_LIMIT` | `6` | How many more months the played city may play for its month and its year to part by more than DIFFER, if the first do not. |
| 46 | `GdpOverYearCheck.DIFFER` | `1e-6` | How far apart, as a fraction of the year, the month and the month over the year must sit for a reader's choice between them to show. |
| 49 | `GdpOverYearCheck.BURST` | `0.40` | How much a month's GDP is put up in the burst: the 40% GDV1 measured on one month. |
| 52 | `GdpOverYearCheck.REFORM` | `Denomination.FACTORS [ Denomination.FACTORS.length - 1 ]` | The currency reform the played city makes mid-year: the largest the game offers, Denomination.FACTORS' last. |
| 55 | `GdpOverYearCheck.MONTH_AFTER_REFORM` | `0.25` | How far the year's GDP may move in the one month played after the reform, as a fraction of what it was: far from a thousandfold. |
| 58 | `GdpOverYearCheck.FOUNDING_RATE` | `60` | The rate per US dollar the twin is founded at (CUR2, NewGameCheck.foundingRates()'s), against the founding default. |
| 61 | `GdpOverYearCheck.TWIN_MONTHS` | `4` | How many months the two founded cities each play before their years are compared. |
| 64 | `GdpOverYearCheck.SAME` | `1e-12` | The relative tolerance of two figures the model computes the one way twice. |
| 67 | `GdpOverYearCheck.YEAR` | `YearBook.MONTHS_A_YEAR` | The months in the year the accounts and the graph read: YearBook's. |
| 70 | `GdpOverYearCheck.RECOMPUTED` | `1e-9` | The relative tolerance of a figure the check recomputes from the graph's stored series. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `static int fails` |  |
| 34 | `static int section` |  |
| 37 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 319 | **type** `public class GdpOverYearCheck` | Verifies that the model reads a city's GDP over twelve months, in today's money, and not one month times twelve (GDV2). |
| 72 | 4 | `static void section(int n, String what)` |  |
| 77 | 5 | `static void check(String label, boolean ok)` |  |
| 84 | 8 | `static void close(String label, double actual, double expected, double tolerance)` | A figure the model computes against the one the check expects, within a relative tolerance. |
| 94 | 6 | `static void within(String label, double actual, double expected, double tolerance)` | A figure the model computes against the one the check expects, within an absolute tolerance (for a rate that may be zero). |
| 101 | 5 | `static void quietly(Runnable r)` |  |
| 107 | 5 | `static<T> T quietly(Supplier<T> r)` |  |
| 114 | 4 | `static Game founded(String label, Founding founding)` | A founded city, run and ready, in a folder of its own. |
| 119 | 3 | `static void play(Game g, int months)` |  |
| 123 | 1 | `static NationalAccounts accountsOf(Game g)` |  |

### 1. the month over the year (lines 125-174)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 3 | `static void month(NationalAccounts na, double retail)` | A month of the accounts with `retail` sold and nothing else, as GdpCheck feeds them. |
| 133 | 1 | `static double overTheYear(NationalAccounts na)` | What EconomyManager.getMonthGdpOverYear() is: the year the screens show over twelve. |
| 135 | 39 | `static void theMonthOverTheYear()` |  |

### 2. the readers on the year (lines 175-253)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 5 | `static Game played()` | The played city: founded and played PLAYED_MONTHS, every month a whole one, for sections 2 to 4 to read in turn. |
| 184 | 27 | `static void theReadersOnTheYear(Game g)` |  |
| 213 | 40 | `static void theBurst(Game g)` | A burst put on the last month, read by the debt market on the year and, set by hand, on the month. |

### 3. a currency reform mid-year (lines 254-294)

| line | len | member | says |
|---:|---:|---|---|
| 256 | 38 | `static void aReformMidYear(Game g)` |  |

### 4. per person over the year's people (lines 295-349)

| line | len | member | says |
|---:|---:|---|---|
| 297 | 35 | `static void perPersonOverTheYear(Game g)` |  |
| 333 | 16 | `public static void main(String[] args)` |  |

