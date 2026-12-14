# WorldMoneysCheck.java - 1,359 lines · 49 methods · 16 constants · harnesses

`ham/citybuildersim/WorldMoneysCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The world's moneys (batch WN4; spec-exchange-rates 3.7, spec-nations 5.1): WorldMoneys' monthly rate of each money to the US dollar -
> its parity path, the dollar cycle, the risk-off, the terms of trade and its own swing, with the pegs held and the soft ones broken by
> the rule - held to the dials it is drawn from, to the file where the file is the truth, and to the rule where a draw cannot be seen.
> 
> WHY. The rates were WN1's yearly draw, and a monthly model with five terms and a break rule can be wrong in ways no city would show: a
> seed that does not decide the path (a reload that continues another world), a Historical that is not the file, a cycle or a swing whose size
> or persistence is not the dial's (a world calmer or wilder than the sources say), a peg that drifts from its anchor or never breaks, a
> risk-off that moves a money by someone else's loading, a terms-of-trade step that lands in the wrong month or on the wrong money. The
> statistics are counted over seeded 26-year paths and each says against which constant it is judged; what has no constant to be judged by
> (the volatility a year, the half-life an economist fits) is printed beside the study's table.
> 
> THE DATA. On the fixture (WorldData.FIXTURE, twelve nations) always; the full world-1.bin where it is named (-Dcbs.world=<path>,
> WorldData.locate()), for the sections that need its 196 nations, 158 moneys and pegs, and a line says when it is not. The fixture has no pegs, so a
> peg is caused by giving Nations a regime (the yuan on the dollar, the peso on the yuan, a loop of the two).
> 
> What this has to prove:
>   0. THE MONEYS: every money a nation's year names on the path is carried, each with an anchor nation, and a nation's rate is a number.
>   1. ONE SEED, ONE PATH: two WorldMoneys of one path and seed step identically for 30 years (Historical: the whole replay of the file, the
>      file's own 1,200 months before 2000 included, and 48 months of the rule), bit for bit; another seed differs; a save at month 150 (and, a
>      few months into the rule, at 320 on Random and 8 months after the table's end on Historical) restored into a fresh one steps on bit for
>      bit, on both paths; a save of another file is refused.
>   2. HISTORICAL IS THE FILE to December 2025: every money with a figure of the file equals it, exactly, in every month; both paths
>      begin from their first January (the calendar's, 1900): Historical at the file's own, Random at the view's (the year 2000's world, WorldData.standInView()).
>   3. THE SWINGS ARE THE DIALS' (Random, seeded paths, the terms of trade null): the dollar cycle's innovation sd and persistence, and each
>      major's and an emerging float's own swing's, within 5% of CYCLE_SIGMA / CYCLE_HALF_LIFE and the money's sigma / OWN_HALF_LIFE; printed:
>      each one's volatility a year and the half-life an economist would fit, beside the study's table.
>   4. PEGS HOLD AND BREAK BY THE RULE: a held peg's rate over its anchor's is its ratio; a loop holds; no board ever breaks; the breaks
>      over the paths are the sum of ForeignAccounts.hazard(gap) over the held months, within 3 sd (Poisson). XR7's floating twins expose
>      each signed overshoot and its fade; the real-world paths count strong and weak break landings separately.
>   5. A RISK-OFF moves the havens up and the high yielders down by their loadings, and fades by its half-life; starts counted against RISK_OFF_RATE.
>   6. THE TERMS OF TRADE: a January's rise of 0.1 in a commodity exporter's ln terms of trade moves its money by TOT_PASS x its commodity share
>      x 0.1, a third in each of January, February and March, and no other money; the market's two reads (commodityShare, lnTermsOfTrade)
>      are held to the file's pairs.
>   7. CROSS RATES go through the dollar; the dollar's rate is 1 always.
>   8. PARITY: with every other term quiet, a float's ln rate moves by the change in ln(P_anchor / P_US), and its constant is the mean
>      real gap of the file's years.
>   9. WHAT IT COSTS: the median month's step, printed (a finding: a harness judges a time only through Timing, and the timing harnesses are the gate's).
>  10. IN A CITY (the full file only): a trading town on the file runs 24 months with its moneys in the city's month every one and the D$
>      moved by the world; saved after 13 and reloaded, it continues the moneys and the D$ to the bit to month 24; the history keeps the
>      seven majors' rates, the cycle and the risk-off; a city on the literals has no moneys.
> 
> Every fixture causes its condition: a quiet WorldMoneys has no term but the one the section adds, a peg is given by a regime, a risk-off is
> forced, and the statistics are counted over enough seeded paths that a wrong dial would show.

**Uses:** [WorldMoneys](WorldMoneys.md) (81), [Nations](Nations.md) (77), [WorldData](WorldData.md) (26), [Game](Game.md) (12), [NationsMap](NationsMap.md) (7), [ForeignCheck](ForeignCheck.md) (7), [WorldMarket](WorldMarket.md) (5), [ForeignAccounts](ForeignAccounts.md) (5), [HistorySave](HistorySave.md) (5), [Good](Good.md) (4), [PartnerTrade](PartnerTrade.md) (4), [Founding](Founding.md) (3), [PolicyRates](PolicyRates.md) (2), [GameFiles](GameFiles.md) (2), [WorldDataCheck](WorldDataCheck.md) (1), [YearBook](YearBook.md) (1), [CityCalendar](CityCalendar.md) (1)

**Used by (1):** [VaultMoneysCheck](VaultMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 257 | THE RUNS - helpers the sections share |
| 291 | 0. THE MONEYS |
| 384 | 1. ONE SEED, ONE PATH |
| 458 | 2. HISTORICAL IS THE FILE |
| 508 | THE PASS - seeded paths, counted once, read by sections 3, 4 and 5 |
| 729 | 3. THE SWINGS ARE THE DIALS' |
| 757 | 4. PEGS HOLD AND BREAK BY THE RULE |
| 816 | 5. A RISK-OFF |
| 873 | 6. THE TERMS OF TRADE |
| 1050 | 7. CROSS RATES |
| 1078 | 8. PARITY |
| 1142 | 9. WHAT IT COSTS |
| 1164 | THE FULL FILE'S OWN FINDINGS |
| 1188 | 10. IN A CITY - the moneys in the month, the D$ and the save (Game's THE WORLD'S MONEYS IN THE MONTH) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 62 | `WorldMoneysCheck.out` | `System.out` | Where the harness prints: the console. |
| 65 | `WorldMoneysCheck.BASE_SEED` | `9_101` | The seed the single-world sections use. |
| 68 | `WorldMoneysCheck.FULL_SEEDS` | `1_000, FIXTURE_SEEDS = 300` | The seeds the statistics are counted over: the full file's paths (26 years each), and the fixture's. |
| 71 | `WorldMoneysCheck.PATH_MONTHS` | `311` | The months of a Random path the statistics are counted over: the 26-year run (the first January to the November 26 years on). |
| 74 | `WorldMoneysCheck.LONG_MONTHS` | `360` | The months the identity and restore sections run on Random: thirty years. |
| 77 | `WorldMoneysCheck.RULED_MONTHS` | `48` | The months Historical's rule runs in the identity and restore sections: 48, after the table's end. |
| 85 | `WorldMoneysCheck.DIAL_TOL` | `.05` | A measured sd or persistence is within this share of the dial it is drawn from (a pooled lag-1 fit over 311 months a path is biased low by about 1.3%). |
| 88 | `WorldMoneysCheck.SIGMAS` | `3` | A count of breaks or of risk-off starts is within this many standard deviations of its expected number. |
| 91 | `WorldMoneysCheck.EXACT` | `1e-12` | Two logs or two rates that should be one differ by less than this (the rates are exp of sums of a few logs). |
| 95 | `WorldMoneysCheck.FIXTURE_PEGS` | `Map.of("CHN", "peg:USD", "COL", "peg:CNY")` | Pegs the fixture is given: the yuan on the dollar, the peso on the yuan (a chain); and the loop of the two. |
| 96 | `WorldMoneysCheck.FIXTURE_LOOP` | `Map.of("CHN", "peg:COP", "COL", "peg:CNY")` |  |
| 99 | `WorldMoneysCheck.STUDY_CODES` | `{ "EUR", "JPY", "GBP", "CHF", "CAD", "AUD" }` | The study's table (spec-exchange-rates 3.7), for the findings: volatility a year model and real, the half-life an economist measures, the worst month. |
| 100 | `WorldMoneysCheck.STUDY` | `{ { 8.9, 9.3, 4.7, 8.3 }, { 9.9, 9.4, 4.4, 10.9 }, { 8.6, 8.5, 4.5, 8.8 }, { ...` |  |
| 101 | `WorldMoneysCheck.STUDY_EMERGING` | `{ 16.6, 14, 3.5, 26.5 }` |  |
| 296 | `WorldMoneysCheck.MONTHS_MONEY` | `{ { "ECU", 2000, 3, "ECS", "the sucre to the dollar's day, 2000-09" }, { "ECU...` | A nation's money in a month on Historical, the history's: iso3, year, month, the money, why. |
| 1193 | `WorldMoneysCheck.quiet` | `new PrintStream(java.io.OutputStream.nullOutputStream())` | The game's narration sent nowhere. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `static int fails` |  |
| 110 | `int n, bad` |  |
| 111 | `String first` |  |
| 145 | `final String name` |  |
| 146 | `final WorldData data` |  |
| 147 | `final WorldMarket.Base base` |  |
| 148 | `final double[] shares` |  |
| 514 | `double xy, xx, yy` |  |
| 515 | `long n` |  |
| 541 | `final Acc cycle` |  |
| 542 | `final Acc[] own` |  |
| 543 | `final double[] sum12, sumSq12, halfLife, worst` |  |
| 544 | `final long[] n12` |  |
| 545 | `long riskStarts, ratioChecked, ratioBad, boardMonths, boardBreaks, strongBreaks, weakBreaks` |  |
| 546 | `final long[] breaks` |  |
| 547 | `final double[] hazard` |  |
| 548 | `final long[] faced` |  |
| 566 | `final Scope sc` |  |
| 567 | `final int seeds` |  |
| 568 | `final Map<String, String> regimes` |  |
| 569 | `final String[] watch` |  |
| 570 | `final String[] pegs, pegTarget` |  |
| 571 | `final boolean[] board` |  |
| 572 | `final Acc cycle` |  |
| 573 | `final Acc[] own` |  |
| 574 | `final double[] sum12, sumSq12` |  |
| 575 | `final long[] n12` |  |
| 576 | `final List<List<Double>> halfLives` |  |
| 577 | `long riskStarts, ratioChecked, ratioBad, boardMonths, boardBreaks, strongBreaks, weakBreaks` |  |
| 578 | `final long[] breaks, faced` |  |
| 579 | `final double[] hazard` |  |
| 580 | `final double millis` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 1302 | **type** `public class WorldMoneysCheck` | The world's moneys (batch WN4; spec-exchange-rates 3.7, spec-nations 5.1): WorldMoneys' monthly rate of each money to the US dollar - its parity path, the dollar cycle, the risk-off, the terms of trade and its own swi... |
| 80 | 3 | `static int longMonths(Nations.Path path)` | The last month the identity and restore sections step a path to: Random's thirty years; Historical's whole replay and RULED_MONTHS of the rule. |
| 103 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 109 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 113 | 7 | `void see(boolean ok, Supplier<String> what)` _(in WorldMoneysCheck.Tally)_ |  |
| 122 | 6 | `static void tally(String label, Tally t)` |  |
| 129 | 1 | `static boolean same(double a, double b)` |  |
| 132 | 4 | `static void within(String label, double measured, double dial, double tol)` | A measured figure judged against the constant it is drawn from, within a share of it. |
| 138 | 4 | `static void poisson(String label, double observed, double expected, double sd)` | A count judged against its expected number, within SIGMAS standard deviations of it. |
| 144 | 24 | **type** `static final class Scope` | The world file and what is built on it: the fixture or the full file, the nations' commodity shares of exports. |
| 150 | 7 | `Scope(String name, WorldData data)` _(in WorldMoneysCheck.Scope)_ |  |
| 158 | 3 | `Nations nations(Nations.Path path, long seed, Map<String, String> regimes)` _(in WorldMoneysCheck.Scope)_ |  |
| 162 | 1 | `WorldMoneys moneys(Nations nations)` _(in WorldMoneysCheck.Scope)_ |  |
| 164 | 1 | `WorldMoneys moneys(Nations.Path path, long seed, Map<String, String> regimes)` _(in WorldMoneysCheck.Scope)_ |  |
| 166 | 1 | `int nation(String iso3)` _(in WorldMoneysCheck.Scope)_ |  |
| 169 | 33 | `public static void main(String[] args) throws Exception` |  |
| 204 | 37 | `static void theSignedBreaks(Scope sc)` | XR7: a floating twin exposes the shadow before a peg's signed overshoot is added. |
| 243 | 13 | `static void sections(Scope sc, Pass floats, Pass pegs, Map<String, String> pegRegimes)` | The sections both scopes run; floats is the pass over the file's own regimes, pegs the one the pegs are counted on (the fixture's with the regimes it is given). |

### THE RUNS - helpers the sections share (lines 257-290)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 5 | `static double[] synthetic(int t, int nations)` | A January's ln terms of trade for the identity and restore sections: a made-up but deterministic figure per nation and year (the market's own are section 6's). |
| 269 | 3 | `static void run(WorldMoneys w, int last, int nations)` | Steps from the month after w's to last, with a January's terms of trade handed in each January. |
| 274 | 9 | `static boolean alike(WorldMoneys a, WorldMoneys b)` | Whether two WorldMoneys are in the same state: every money's rate, parity and shadow, the cycle, the risk-off, the swings and the terms of trade, bit for bit. |
| 285 | 5 | `static List<String> floats(WorldMoneys w)` | The floats: moneys with no peg that the rule rules (a Historical lira, with no nation on it, keeps its last rate). |

### 0. THE MONEYS (lines 291-383)

| line | len | member | says |
|---:|---:|---|---|
| 301 | 82 | `static void theMoneys(Scope sc)` |  |

### 1. ONE SEED, ONE PATH (lines 384-457)

| line | len | member | says |
|---:|---:|---|---|
| 388 | 59 | `static void theSeed(Scope sc, Map<String, String> regimes)` |  |
| 449 | 8 | `static boolean refused(WorldMoneys w, double[] saved, String word)` | Whether restoring that save throws an IllegalArgumentException whose message holds the word. |

### 2. HISTORICAL IS THE FILE (lines 458-507)

| line | len | member | says |
|---:|---:|---|---|
| 462 | 45 | `static void theFile(Scope sc)` |  |

### THE PASS - seeded paths, counted once, read by sections 3, 4 and 5 (lines 508-728)

| line | len | member | says |
|---:|---:|---|---|
| 513 | 25 | **type** `static final class Acc` | A lag-1 regression's sums: the persistence and the innovation sd. |
| 517 | 6 | `void add(double prev, double now)` _(in WorldMoneysCheck.Acc)_ |  |
| 524 | 6 | `void merge(Acc o)` _(in WorldMoneysCheck.Acc)_ |  |
| 531 | 1 | `double phi()` _(in WorldMoneysCheck.Acc)_ |  |
| 533 | 4 | `double innovationSd()` _(in WorldMoneysCheck.Acc)_ |  |
| 540 | 23 | **type** `static final class Part` | One seeded path's counts. |
| 550 | 12 | `Part(int watch, int pegs)` _(in WorldMoneysCheck.Part)_ |  |
| 565 | 163 | **type** `static final class Pass` | The paths of one scope: Random, seeds seeds, PATH_MONTHS months each, merged in seed order so that the figures do not depend on the threads. |
| 582 | 61 | `Pass(Scope sc, int seeds, Map<String, String> regimes)` _(in WorldMoneysCheck.Pass)_ |  |
| 644 | 65 | `private Part runSeed(long seed)` _(in WorldMoneysCheck.Pass)_ |  |
| 711 | 4 | `double volatility(int j)` _(in WorldMoneysCheck.Pass)_ | The sd of the 12-month log changes of a watched money, pooled over the paths. |
| 716 | 5 | `double mean(List<Double> list)` _(in WorldMoneysCheck.Pass)_ |  |
| 722 | 5 | `double median(List<Double> list)` _(in WorldMoneysCheck.Pass)_ |  |

### 3. THE SWINGS ARE THE DIALS' (lines 729-756)

| line | len | member | says |
|---:|---:|---|---|
| 733 | 23 | `static void theSwings(Scope sc, Pass pass)` |  |

### 4. PEGS HOLD AND BREAK BY THE RULE (lines 757-815)

| line | len | member | says |
|---:|---:|---|---|
| 761 | 54 | `static void thePegs(Scope sc, Pass pass, boolean given)` |  |

### 5. A RISK-OFF (lines 816-872)

| line | len | member | says |
|---:|---:|---|---|
| 820 | 52 | `static void theRiskOff(Scope sc, Pass pass)` |  |

### 6. THE TERMS OF TRADE (lines 873-1049)

| line | len | member | says |
|---:|---:|---|---|
| 878 | 8 | `static int findExporter(Scope sc, WorldMoneys w, Nations n)` | The nation of the most commodity-heavy exports that is the anchor of its money and floats: Canada on the full file, whatever the fixture has. |
| 887 | 56 | `static void theTermsOfTrade(Scope sc)` |  |
| 945 | 104 | `static void theMarketReads(Scope sc)` | The market's two reads held to the file's pairs: the share of exports in bulk goods and the ln terms of trade, recomputed from the flows. |

### 7. CROSS RATES (lines 1050-1077)

| line | len | member | says |
|---:|---:|---|---|
| 1054 | 23 | `static void theCross(Scope sc)` |  |

### 8. PARITY (lines 1078-1141)

| line | len | member | says |
|---:|---:|---|---|
| 1083 | 7 | `static double lnRelative(Nations n, int anchor, int usa, int t)` | ln(P_a / P_US) in a month, log-linear between Januaries, from Nations itself. |
| 1091 | 50 | `static void theParity(Scope sc)` |  |

### 9. WHAT IT COSTS (lines 1142-1163)

| line | len | member | says |
|---:|---:|---|---|
| 1146 | 17 | `static void theCost(Scope sc)` |  |

### THE FULL FILE'S OWN FINDINGS (lines 1164-1187)

| line | len | member | says |
|---:|---:|---|---|
| 1168 | 19 | `static void theFullOnly(Scope all, Pass pass)` |  |

### 10. IN A CITY - the moneys in the month, the D$ and the save (Game's THE WORLD'S MONEYS IN THE MONTH) (lines 1188-1359)

| line | len | member | says |
|---:|---:|---|---|
| 1196 | 5 | `static void quietly(Runnable work)` | Runs a piece of work with the game's narration sent nowhere. |
| 1203 | 1 | `static void play(Game city)` | One month of a city, the narration sent nowhere. |
| 1206 | 16 | `static Game town(String label)` | A trading town on the default founding, as ExchangeRateCheck builds it (its own copy: that one is tied to its harness's streams), on a scratch folder. |
| 1224 | 1 | `static boolean sameArray(double[] a, double[] b)` | Two arrays the same to the bit. |
| 1226 | 133 | `static void theCity()` |  |

