# PartnersCheck.java - 1,057 lines · 26 methods · 7 constants · harnesses

`ham/citybuildersim/PartnersCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The model the Trade screen's Partners board, a nation's page and The reserves read (batch WN6, "Nations: the screens"; docs/studies/spec-nations.md 8,
> boards 2 and 3, 9, D29): each good's curve at the city's site (WorldMarket.Curve), the partners table and a nation's page (PartnersView), and the
> vault in eight (VaultView). No screen is drawn here and nothing in the month reads any of it: this holds the figures a screen will print, to the
> model's own getters, so that a screen never has to recompute one.
> 
> WHY. The band was two numbers and the allocation an array; the sinks, where each buyer joins, who sets the level and the world's line were in the
> market's private fills, read only by a harness on the model's thread. A screen that rebuilt them would carry its own idea of the sale side; one that
> read the live fills from its own thread would read half a rebuild. So the curve is a snapshot, published whole, whose floors and ceilings and
> allocations are the band's and allocate()'s own code, and every other board figure here is held to the getter it comes from.
> 
> What this has to prove:
>   1. THE CURVE IS THE BAND (a world-file city, Historical, a fixed seed, run to trade): for every good with a curve, at last month's exports and
>      imports and at volumes up the world's use, floorAt/ceilingAt equal band() to the bit and buyersAt/sellersAt equal allocate()'s arrays to the
>      bit; the buyers taking at a volume are the sinks above the level and each nets at least it; the joins ascend; the next buyers all join beyond the
>      volume and none is taking; the month's line never rises with the volume and the world's line is never above it; the grid ends where the level does.
>   2. A LOADED CITY HAS ITS CURVES: saved to a scratch folder and loaded, before any month, the curves are the original's to the bit (sinks, sellers,
>      floors, grid).
>   3. THE PARTNERS TABLE FOOTS, both spans: the rows plus the no-partner remainder are the snapshot's month (or year); the order is by what was sold
>      and bought, ranks 1..n; each row's money is its nation's this year and its mark the eight's or its code; a policy rate exactly where the money
>      is one of the eight; D$ a unit times units a US$ is D$ a US$; its distance is the great circle to its node.
>   4. A NATION'S PAGE: its goods foot to its year's totals; its years are the history's; its ranks are the map card's (a NationsMap built on the file)
>      and the rule's; its land is Game's tallies and the land factors'; the vault's holding of its money and what the city owes in it (CD8) are the
>      getters'; the city's GDP in real 2015 US$ stands beside its output.
>   5. THE VAULT IN EIGHT: the worths add to getReservesUsd() to the bit and the shares to 1; a vault caused to hold two moneys shows both; the month's
>      move is the history's, and a loaded city shows it; the policy rates and what is owed are the getters'.
>   6. A PUBLISHED CURVE NEVER CHANGES: a curve read before a solve is the same after it, the market publishes a new one, and a thread that reads while
>      the model solves sees only whole curves.
>   7. AN EARTH CITY (where the game's Earth is here): Halifax's distances are from its own spot, and its land factors, marks and prices are the land
>      sellers' - the branch a generated world's city (no land sellers, a stand-in's node) leaves out.
>   8. A GOOD'S BOARD (WN6, the screens' second slice): the volumes it is asked at are the tally's month (the snapshot's, which is the live record's),
>      its floor and ceiling the curve's at them, its conversion into the city's money the market's own rate, the goods it offers exactly those with
>      a curve (the sold ones, by the books, largest first), the parts of a sale or a purchase the curve's allocation, adding to 1, and what moves it the
>      curve's three differences; and Game's year of real GDP is the page's.
>   9. THE PARTNERS' MONTH AGAINST THE BALANCE OF PAYMENTS' (TPF1, built in MTI1): on the playtest's own young town, read every month it plays, TradeFoot's bridge
>      closes to the cent on each side (partners - afterTheStrike + lastMonthsLate + services = accounts), and each month's lastMonthsLate is the month
>      before's afterTheStrike in the month's money (a reform between them scales it); the timing fires, the two months do not foot as they stand, and the
>      services and the city's own goods both count alike are counted. bridgeFails() is the law LongPlaytest keeps on the playtest's young town and its big city too.

**Uses:** [PartnersView](PartnersView.md) (51), [WorldMarket](WorldMarket.md) (30), [Game](Game.md) (23), [ForeignAccounts](ForeignAccounts.md) (18), [Good](Good.md) (18), [TradeFoot](TradeFoot.md) (17), [VaultView](VaultView.md) (11), [PartnerTrade](PartnerTrade.md) (10), [Nations](Nations.md) (9), [LandNationsCheck](LandNationsCheck.md) (9), [NationsMap](NationsMap.md) (7), [WorldData](WorldData.md) (6), [LongPlaytest](LongPlaytest.md) (5), [Founding](Founding.md) (2), [PolicyRates](PolicyRates.md) (2), [GameFiles](GameFiles.md) (2), [EarthProj](EarthProj.md) (2), [LandSellers](LandSellers.md) (2), [LandFactors](LandFactors.md) (2), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [DebtManager](DebtManager.md) (2), [HistorySave](HistorySave.md) (2), [EarthSite](EarthSite.md) (2), [RealDollar](RealDollar.md) (1), [RealDollarCheck](RealDollarCheck.md) (1), [GoodsMarket](GoodsMarket.md) (1), [Sectors](Sectors.md) (1)

**Used by (2):** [LongPlaytest](LongPlaytest.md), [PlantFreightCheck](PlantFreightCheck.md)

## Sections

| line | section |
|---:|---|
| 123 | · 9, the law (section 9 and LongPlaytest keep it) |
| 292 | · 1 |
| 465 | · 2 |
| 503 | · 3 |
| 607 | · 4 |
| 733 | · 5 |
| 822 | · 6 |
| 892 | · 8 |
| 967 | · 7 |
| 1005 | · 9 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 59 | `PartnersCheck.out` | `System.out` |  |
| 60 | `PartnersCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 63 | `PartnersCheck.MONTHS` | `14` | The months the city plays before the sections look: past a January, so a year has finished and the history holds it. |
| 126 | `PartnersCheck.CENT` | `1e-5` | A cent, in the thousands the city's money is kept in. |
| 129 | `PartnersCheck.YOUNG_MONTHS` | `150` | The young town section 9 plays, the playtest's own, from its founding to this month (TPF1). |
| 132 | `PartnersCheck.MONTHS_ASKED` | `100` | The months section 9's law has to have been asked of, or the section has proved nothing. |
| 135 | `PartnersCheck.REFORM_FACTOR` | `1000` | The reform section 9 puts between two months, to see the law read the money's unit: the city's money divided by this (Game.reformCurrency()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 77 | `int n, bad` |  |
| 78 | `String first` |  |
| 183 | `int read, held, failed, across, rescaled, unread` | Months read, held and failed; the months the law across months was asked of, and those of them across a reform; months with no record to read. |
| 185 | `int timing, services, own, apart` | Months in which, on either side: the month's afterTheStrike and lastMonthsLate part; services were not nothing; the city's own goods, in both, were not nothing; the accounts and the partners parted. |
| 187 | `int servicesFailed, ownFailed` | Of the months services and the city's own fired, those the bridge failed in. |
| 189 | `double worstGap, worstAcross` | The worst gap() in any month either side, the worst miss across months, and the month of the first failure (-1 none). |
| 190 | `int firstFailure` |  |
| 192 | `int gapFailed, acrossFailed, soldAcrossFailed, boughtAcrossFailed, acrossBelow` | Months the month's own gap() failed in; months the law across months failed in, on either side, on the sold side, on the bought side, and of those with a side whose lastMonthsLate was under last month's afterTheStrike. |
| 194 | `String worstAcrossTerms` | Every term of the side and the two months of the worst miss across months. |
| 196 | `final List<String> failures` | The first three failures, every term. |
| 197 | `private TradeFoot last` |  |
| 198 | `private double lastUnit` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 1002 | **type** `public class PartnersCheck` | The model the Trade screen's Partners board, a nation's page and The reserves read (batch WN6, "Nations: the screens"; docs/studies/spec-nations.md 8, boards 2 and 3, 9, D29): each good's curve at the city's site (Wor... |
| 65 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 71 | 3 | `static void close(String label, double got, double want, double tol)` | A figure the arithmetic gives, judged to a tolerance (relative to the larger, with an absolute floor of the tolerance). |
| 76 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 80 | 7 | `void see(boolean ok, Supplier<String> what)` _(in PartnersCheck.Tally)_ |  |
| 89 | 6 | `static void tally(String label, Tally t)` |  |
| 96 | 5 | `static void quietly(Runnable work)` |  |
| 102 | 1 | `static void play(Game city)` |  |
| 105 | 1 | `static boolean same(double a, double b)` | Two figures the same to the bit (NaN is NaN). |
| 113 | 8 | `static double yearOfRealGdp(Game city)` | A year of the city's real GDP in whole 2015 US$, as the check reads it (GDV2): the year's months each over its own price index on the graph, summed and scaled to a year, over the founding's rate in today's money, time... |

### 9, the law (section 9 and LongPlaytest keep it) (lines 123-291)

| line | len | member | says |
|---:|---:|---|---|
| 138 | 3 | `static double tolerance(TradeFoot.Side s)` | What one side's terms may be off by: a cent, or a part in a million million of the largest of them. |
| 143 | 4 | `static String terms(String side, int month, TradeFoot.Side s)` | One side's every term, for a line that says what failed. |
| 149 | 1 | `static String bridgeFails(TradeFoot now, TradeFoot last)` | The bridge's law with no reform between the months: bridgeFails(now, last, 1). |
| 156 | 20 | `static String bridgeFails(TradeFoot now, TradeFoot last, double r)` | TradeFoot's bridge held, or what failed (null when it held, every term of the side that failed when not). |
| 181 | 84 | **type** `static final class Bridge` | The law kept over months, read one at a time, and what it counted: both harnesses make one and read the counts the same way. |
| 201 | 53 | `void see(TradeFoot now, double unit)` _(in PartnersCheck.Bridge)_ | The month's record (null with no world market: counted, and the chain of months broken) and the money's unit it was struck in. |
| 256 | 8 | `String counts()` _(in PartnersCheck.Bridge)_ | The counts as one line. |
| 266 | 25 | `public static void main(String[] args)` |  |

### 1 (lines 292-464)

| line | len | member | says |
|---:|---:|---|---|
| 295 | 4 | `static double[][] volumes(double lastOut, double lastIn, double use)` | The volumes a good is asked at: last month's, none, one side alone, and shares of the world's use up to all of it (game units a month). |
| 306 | 18 | `static int widenTheTrade(Game city)` | Gives the city's tally of the month a trade with many nations, the condition the board needs: a town of five hundred houses sells and buys at the nation next door and nowhere else (the first sink takes it all), so a f... |
| 325 | 139 | `static void theCurveIsTheBand(Game city)` |  |

### 2 (lines 465-502)

| line | len | member | says |
|---:|---:|---|---|
| 467 | 35 | `static Game aLoadedCityHasItsCurves(Game city)` |  |

### 3 (lines 503-606)

| line | len | member | says |
|---:|---:|---|---|
| 505 | 101 | `static void theTableFoots(Game city)` |  |

### 4 (lines 607-732)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 123 | `static void aNationsPage(Game city, Path file)` |  |

### 5 (lines 733-821)

| line | len | member | says |
|---:|---:|---|---|
| 735 | 86 | `static void theVaultInEight(Game city)` |  |

### 6 (lines 822-891)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 67 | `static void aPublishedCurveNeverChanges(Game city, Game back)` |  |

### 8 (lines 892-966)

| line | len | member | says |
|---:|---:|---|---|
| 894 | 72 | `static void aGoodsBoard(Game city)` |  |

### 7 (lines 967-1004)

| line | len | member | says |
|---:|---:|---|---|
| 969 | 35 | `static void anEarthCity()` |  |

### 9 (lines 1005-1057)

| line | len | member | says |
|---:|---:|---|---|
| 1007 | 50 | `static void theMonthAndTheServices()` |  |

