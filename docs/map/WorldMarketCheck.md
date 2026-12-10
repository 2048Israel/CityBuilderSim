# WorldMarketCheck.java - 2,639 lines · 79 methods · 32 constants · harnesses

`ham/citybuildersim/WorldMarketCheck.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> The world market (batch WN3; the project's spec-nations.md 4): the nations'
> January solve held to the equations it solves, the calibration held to the
> game's literals, and the city's band held to what makes it a band - the
> floor under the ceiling, a small city a price-taker and a big one not, the
> month's step near a re-solve with the city's tonnes in.
> 
> WHY. The world was a price list, and the market that replaces it can be
> wrong in ways no city would show: a solve that stops before the makers clear
> (every price off by a percent and nobody the wiser), a calibration that
> leaves Halifax a different band from the literals the whole economy was
> balanced on (D12), a floor above a ceiling (a city that makes money buying
> and selling the same tonne to itself), a band that does not move with the
> city's own tonnes, a restored save that gives another band. Each is held to
> a figure the model does not compute for itself: the residuals are
> recomputed here from the file's pairs, the fill is solved a second way, the
> literals are Good's.
> 
> THE DATA. On the fixture (WorldData.FIXTURE, twelve nations) always; on the
> full world-1.bin where it is named (-Dcbs.world=<path>, WorldData.locate()),
> for every section, and a line says when it is not.
> 
> What this has to prove:
>   1. THE CHAINED SOLVE (CU2; WorldChain, spec-world-prices 3): the January
>      solves the goods inputs first, cold at the founding (the calendar's first
>      year, and again at the file's first, 2000) and warm after, on both paths,
>      and holds three claims, each to a figure recomputed from the file's pairs
>      and the freight table: a root's reference band stands on its price path
>      (the anchor); a made good is what its inputs cost the nation landed, less
>      the copper charge, plus its own part, which clears and meets the
>      manufactures index's level to SOLVE_TOL; every maker clears (a root's sales
>      over supply, a made good's supply over its sales). The sweeps are counted.
>   2. THE CALIBRATION: the reference city (Halifax, 2025, Historical) sees
>      Good's literals on every calibrated side to 1e-9, except concentrate and
>      anode, which carry the played year's charge and not 2024's the literals
>      stand on (call star 6 (a)), and are held to the charge's difference; no
>      two-sided good goes without; a good that does not calibrate keeps the
>      freight scale the plain pass gave it, its class's median.
>   3. THE FLOOR IS NEVER ABOVE THE CEILING: every good, 2000-2040, both
>      paths, at three sites, the city's exports and imports each 0, 0.1%,
>      1%, 10% and 50% of the world's use; and the floor falls with the
>      city's exports as the ceiling rises with its imports.
>   4. A CITY MOVES ITS PRICE AS BIG AS IT IS: at 0.01% of a good's world use
>      (an ordinary city) the netback moves by under 1% of the price it is
>      sold at, at 10% by at least 5% of it, every good; at 0.1% the move is
>      printed (the re-solve agrees with it: the host's market is small).
>   5. THE MONTH'S STEP IS NEAR A RE-SOLVE (a made good's makers each supply
>      what they sell at its chained price, so its re-solve starts from a scale
>      a maker): the fill's netback (the band's floor)
>      within 3% of the price it is sold at of the nations' solve again with the
>      city's tonnes delivered. At 0.1% of world use every good is; at 1% the
>      median is and lumber, crude, iron and grains each are; 5% and 10% are
>      printed, the step's reach beyond a giant city's 1%, and so is lumber at
>      all four volumes (the study's 4.4 table).
>   6. SEEDS: two seeds differ, one seed repeats to the bit, Historical's 2025
>      is the same on any seed.
>   7. THE SAVE: prices and scales restored give the bands and allocations of
>      the market they came from, to the bit, and a wrong size is refused.
>   8. THE STAND-IN: a generated world's site is a coastal nation drawn by its
>      output, the same each time.
>   9. THE PIECES: the fill against a plain water-filling, the allocation
> ... (43 more lines in the source)

**Uses:** [WorldMarket](WorldMarket.md) (279), [Good](Good.md) (152), [Nations](Nations.md) (138), [WorldData](WorldData.md) (38), [BuildingsTemplate](BuildingsTemplate.md) (12), [Timing](Timing.md) (6), [WorldChain](WorldChain.md) (6), [WorldDataCheck](WorldDataCheck.md) (1), [BuildingCatalog](BuildingCatalog.md) (1), [PriceLevel](PriceLevel.md) (1), [LongPlaytest](LongPlaytest.md) (1)

## Sections

| line | section |
|---:|---|
| 512 | 1. THE CHAINED SOLVE |
| 777 | 2. THE CALIBRATION |
| 925 | 3. THE FLOOR IS NEVER ABOVE THE CEILING |
| 1010 | 4. A BIG CITY MOVES ITS PRICE, A SMALL ONE BARELY |
| 1160 | 5. THE MONTH'S STEP IS NEAR A RE-SOLVE |
| 1484 | 6. SEEDS |
| 1547 | 7. THE SAVE ROUND TRIP |
| 1591 | 8. THE STAND-IN |
| 1640 | 9. THE PIECES |
| 1799 | 10. THE WOOD CASE |
| 1838 | 11. THE TIMINGS |
| 1892 | 12. THE CHAIN HOLDS |
| 2276 | 13. THE RECIPE TABLE IS buildings.json's |
| 2359 | 14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS |
| 2423 | 15. THE COPPER CHARGE |
| 2503 | 16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 124 | `WorldMarketCheck.out` | `System.out` | Where the harness prints: the console. |
| 130 | `WorldMarketCheck.BASE_SEED` | `11` | The seed the single-world sections use. |
| 133 | `WorldMarketCheck.SHARES` | `{ 0,.001,.01,.1,.5 }` | The city's yearly exports and imports in sections 3 and 4, as shares of the good's world use. |
| 136 | `WorldMarketCheck.STEPS` | `{.001,.01,.05,.10 }` | The volumes of section 5, shares of the world's use. |
| 139 | `WorldMarketCheck.STEP_TOL` | `.03` | The month's step is within this share of the price (the served buyers' landed price, tonne-weighted) of the re-solve's figure: a freight-heavy good's netback is a small remainder of its price, so a share of the netbac... |
| 142 | `WorldMarketCheck.SMALL_MOVE` | `.01, BIG_MOVE =.05` | An ordinary city (0.01% of the world's use) moves its netback by less than this share of the price it sells at, a big one (10%) by at least BIG_MOVE of it. |
| 145 | `WorldMarketCheck.ORDINARY_SHARE` | `.0001, LARGE_SHARE =.001, BIG_SHARE =.1` | The shares of a good's world use section 4 reads: an ordinary city's, a large mill town's (printed only: the host's market is small), and a big city's. |
| 148 | `WorldMarketCheck.ONE_PERCENT` | `{ Good.LUMBER, Good.CRUDE, Good.IRON, Good.GRAINS }` | The goods whose step is asserted within STEP_TOL at 1% of world use, beside the median: the study's and the brief's four. |
| 151 | `WorldMarketCheck.SAME` | `1e-9` | Two figures that should be one are the same within this share. |
| 154 | `WorldMarketCheck.STAND_IN_SEEDS` | `2_000` | Seeds drawn for the stand-in. |
| 157 | `WorldMarketCheck.SIGMAS` | `4.5` | A frequency is judged within this many standard deviations of a binomial. |
| 160 | `WorldMarketCheck.ARITHMETIC` | `1e-12` | Two figures that are one piece of arithmetic done twice (a price that is the sum of its parts, a ratio of two charges) agree within this share. |
| 163 | `WorldMarketCheck.ANCHOR_CHECK_TOL` | `10 * WorldMarket.ANCHOR_TOL` | A root's reference band stands on its path's target within this, in logs: ten times the anchor's own stop (WorldMarket.ANCHOR_TOL), the worst measured on these years being 9.4e-11 (a band off its path by percents in m... |
| 166 | `WorldMarketCheck.CHARGE_ROOM` | `1e-12` | The played 2025 band of concentrate or anode moves off its literal by the charge's whole difference, within this share of it: the worst measured is 6.0e-14 of it. |
| 169 | `WorldMarketCheck.ROD_ON_CATHODE` | `.10` | A rod quote's departure from the physical bill is within this share of its literal conversion; actual input and output freight are read separately. |
| 172 | `WorldMarketCheck.WIRE_ON_ROD_MEDIAN` | `.05` | The median over every January read of wire's floor over its literal export price, over rod's, stands within this of 1: the measured median is 1.038, main's world stands 0.12 to 0.18 off (0.82 and 0.88, 3.2); the worst... |
| 175 | `WorldMarketCheck.WORKS_MEDIAN` | `.10` | The original works' median feed/sales over its literal stays within this of1; the independent physical budget uses the same tolerance. |
| 178 | `WorldMarketCheck.RECIPE_TOL` | `.03` | A recipe row's share of an input is within this (absolute) of the works' uses and makes at the literals' mid-band prices: a few points, as the dial is rounded to the hundredth. |
| 1165 | `WorldMarketCheck.NAMED` | `{ Good.LUMBER, Good.IRON, Good.CRUDE, Good.GRAINS, Good.MACHINERY, Good.CARS }` | The goods the study and the brief name, always printed. |
| 1897 | `WorldMarketCheck.CHAIN_GROUND` | `7` | The ground seed the stand-in site of section 12 is drawn from (setStandIn: the site a generated world's city is founded at); the single-world sections use 7 as well. |
| 1900 | `WorldMarketCheck.CHAIN_SEEDS` | `{ 1, 5, 9, Nations.DEFAULT_SEED }` | The Random seeds section 12 plays beside the Historical path: 9 is the guard's world (its crude left the numbers in 2165 on main), 48213 the game's default. |
| 1903 | `WorldMarketCheck.CHAIN_LAST` | `2200, CHAIN_EVERY = 5` | The last January section 12 reads, and the years between the Januaries it reads (from the calendar's first). |
| 1906 | `WorldMarketCheck.EXTRA_WORKS` | `{ "Electrolytic Refinery", "Electric Arc Furnace" }` | The works section 12 holds beside the recipe's own: the cathode's and the arc furnace's, which no row of the table names. |
| 2364 | `WorldMarketCheck.GUARD_SEED` | `9` | The drawn world whose crude left the numbers in 2165 on main (spec-world-prices 3.7), and the last January section 14 plays it to. |
| 2365 | `WorldMarketCheck.GUARD_LAST` | `2170` |  |
| 2428 | `WorldMarketCheck.CHARGE_FROM` | `1900, CHARGE_TO = 2230` | The years the charge's swing is read over: the calendar's first to well past the paths' end. |
| 2431 | `WorldMarketCheck.PEAKS_FROM` | `1990, PEAKS_TO = 2030` | The years round the record's peaks the local maxima are listed over (printed beside them, not asserted). |
| 2508 | `WorldMarketCheck.HOLD_LAST` | `2100` | The last January section 16 reads every year of, from the calendar's first (MA2's brief: to 2100). |
| 2511 | `WorldMarketCheck.HOLD_DRAWN_SEED` | `5` | The drawn world section 16 reads beside the default and Historical paths, every CHAIN_EVERY years: a Random seed that is not the default. |
| 2514 | `WorldMarketCheck.HOLD_BERTH_YEAR` | `Nations.FIRST_YEAR + 1524 / 12` | The January the berth stands from in section 16's city that builds one: hold seed 0's tip (m1524, the study's section 6), the year of its first sea terminal. |
| 2517 | `WorldMarketCheck.HOLD_EXPORT` | `75_525.0 / 12` | The fabricated steel that city exports a month from its berth on, game units: hold seed 0's in the year to m1800 (75,525, docs/studies/manufacturing-margin/out/hold-s0.md), the scale the study saw it slip at. |
| 2520 | `WorldMarketCheck.HOLD_CAUSE` | `.10` | How far off its chain main's fabricated steel stood, at the least, at some January at the stand-in with a berth: the cause is there to read (main's stood at up to 2.19 of its chain on the default path, 2.41 on Histori... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 122 | `static int fails` |  |
| 127 | `static double sink` | What the band timing adds up, so that the optimiser cannot drop the calls it is timing. |
| 192 | `int n, bad` |  |
| 193 | `String first` |  |
| 223 | `final String name` |  |
| 224 | `final WorldData data` |  |
| 225 | `final WorldMarket.Base base` |  |
| 226 | `final double baseMillis` |  |
| 518 | `double v` |  |
| 519 | `String at` |  |
| 1910 | `final String name` |  |
| 1911 | `final BuildingsTemplate template` |  |
| 1912 | `final List<Good> used` |  |
| 1914 | `double literal` | The feed (each use at the literal import price) over the sales (each make at the literal export price); NaN where a good has no such literal, and why. |
| 1915 | `String why` |  |
| 1916 | `double low` |  |
| 1917 | `String lowAt` |  |
| 1918 | `int read, unpriced` |  |
| 1919 | `final List<Double> ratios` |  |
| 1920 | `final List<Double> budgets` |  |
| 1921 | `String budgetFirst` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 120 | 2520 | **type** `public class WorldMarketCheck` | The world market (batch WN3; the project's spec-nations.md 4): the nations' January solve held to the equations it solves, the calibration held to the game's literals, and the city's band held to what makes it a band ... |
| 180 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 185 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 191 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 195 | 7 | `void see(boolean ok, Supplier<String> what)` _(in WorldMarketCheck.Tally)_ |  |
| 204 | 6 | `static void tally(String label, Tally t)` |  |
| 211 | 1 | `static boolean near(double a, double b, double rel)` |  |
| 213 | 1 | `static boolean same(double a, double b)` |  |
| 215 | 5 | `static boolean same(double[] a, double[] b)` |  |
| 222 | 15 | **type** `static final class Scope` | The world file and what is built on it: the fixture or the full file. |
| 228 | 6 | `Scope(String name, WorldData data, WorldMarket.Base base, double baseMillis)` _(in WorldMarketCheck.Scope)_ |  |
| 235 | 1 | `WorldMarket market(Nations.Path path, long seed)` _(in WorldMarketCheck.Scope)_ |  |
| 238 | 48 | `public static void main(String[] args) throws Exception` |  |
| 293 | 28 | `static void theBaseYear(Scope sc)` | EP1: the base year growth() and level() read. |
| 322 | 21 | `static void sections(Scope sc)` |  |
| 345 | 8 | `static int[] sellerExporters(WorldData.Flows f, int n)` | Three exporters with at least two positive BACI pairs: the last one's partial weight must not price its full exports. |
| 355 | 36 | `static WorldData sellerValuesFixture(byte[] bytes, boolean enabled) throws Exception` | A private in-memory copy: uniform export unit values except two deliberately different crude makers and one incomplete maker. |
| 393 | 15 | `static double[] receivedTonnes(WorldData data, WorldMarket.Traded t, double[] phat, double[] growth)` | Physical receipts recomputed independently from the file's monetary pairs at each seller's current mill price. |
| 410 | 101 | `static void theSellerValues(byte[] bytes) throws Exception` | WD1 / WN3-D: source tonnes cause two maker prices, an incomplete export basket falls back, and the resulting calibrated market obeys its laws. |

### 1. THE CHAINED SOLVE (lines 512-776)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 13 | **type** `static final class Worst` | The largest of a figure over many readings, and where it was read. |
| 521 | 6 | `void see(double x, Supplier<String> where)` _(in WorldMarketCheck.Worst)_ |  |
| 528 | 1 | `public String toString()` _(in WorldMarketCheck.Worst)_ |  |
| 532 | 6 | `static double[] madeIn(WorldData data, WorldMarket.Traded t, int n)` | What a good's makers made at the base year's prices (thousand US$), summed from the file's pairs. |
| 543 | 17 | `static double[] sales(WorldData data, WorldMarket.Traded t, double[] p, double[] gh)` | Each maker's sales of a good (thousand US$ of the base year) at the prices p it asks (a good's phat, over the base year's), recomputed from the file's pairs alone: p^-eps times the pair's flow times the buyer's spendi... |
| 562 | 17 | `static double[] residual(WorldData data, WorldMarket m, Good g)` | One good's solved state recomputed from the file's pairs alone: {the worst of sales over supply less 1 over the makers, the mean mill price over its path's level less 1 in magnitude}. |
| 584 | 17 | `static double[] landed(WorldMarket m, int pg)` | The cheapest actual landed quote, independently reconstructed from makers and routes. |
| 607 | 16 | `static double[] inputsOf(WorldMarket m, int gi, double[][] landed)` | What a made good's inputs cost in each of its makers' nations, less the copper charge where the good carries one (never below WorldMarket.CHARGE_LEAVES of the inputs' cost): the sum over its inputs of the recipe's sha... |
| 624 | 3 | `static double literalMiddle(Good g)` |  |
| 628 | 4 | `static double ownShare(WorldMarket.Base base, int gi, int maker)` |  |
| 634 | 32 | `static void physicalReceiptShares(WorldMarket m, boolean full)` | A price perturbation of bilateral physical receipts independently identifies the tonne share used by the city's displacement slope. |
| 672 | 13 | `static double anchorRead(WorldMarket m, int gi)` | The anchor's read of a root, recomputed from its makers' solved prices: the reference city's band over the band the calibration left it, a calibrated good by the geometric middle of its two sides, a one-sided good by ... |
| 686 | 90 | `static void theSolve(Scope sc)` |  |

### 2. THE CALIBRATION (lines 777-924)

| line | len | member | says |
|---:|---:|---|---|
| 781 | 117 | `static void theCalibration(Scope sc)` |  |
| 900 | 24 | `static void positiveFits(Scope sc)` | Catalogue outputs, independently of the chain's recipe rows, must all have a finite positive fit. |

### 3. THE FLOOR IS NEVER ABOVE THE CEILING (lines 925-1009)

| line | len | member | says |
|---:|---:|---|---|
| 930 | 1 | `static double units(WorldMarket m, int gi, double tonnes)` | The units a month a city trades to move a good's year by tonnes. |
| 933 | 30 | `static void order(WorldMarket m, Tally order, Tally falls, Tally game, Tally routes, String where, int[] combos)` | Checks one solved market at its site over the grid of the city's volumes. |
| 964 | 45 | `static void theFloorUnderCeiling(Scope sc)` |  |

### 4. A BIG CITY MOVES ITS PRICE, A SMALL ONE BARELY (lines 1010-1159)

| line | len | member | says |
|---:|---:|---|---|
| 1014 | 54 | `static void theBigCity(Scope sc)` |  |
| 1069 | 1 | `static String pct(double share)` |  |
| 1072 | 5 | `static boolean ordinarySmall(String scope, Good g, double move, double exactMove, double stepError)` | Only a named exact-model excess can explain a smallness miss; a future result below the original bar passes directly. |
| 1078 | 3 | `static boolean stepWithin(double step, double realised, double price)` |  |
| 1082 | 1 | **type** `record CarveTerms(double[] a, double[] phi, double[] h, double[] before, double[] removed, double[] received)` |  |
| 1085 | 17 | `static CarveTerms carveTerms(WorldData data, WorldMarket.Traded t, double[] ph, double[] growth, double[] tonnes)` | Reconstruct the carved demand terms directly from the file's bilateral money and each seller's tonnes. |
| 1103 | 7 | `static double carvedResidual(WorldData data, WorldMarket.Traded t, int maker, double[] ph, double[] growth, double[] tonnes)` |  |
| 1112 | 47 | `static void physicalCarveDerivatives(Scope sc, WorldMarket m)` | Centre differences of actual clearing residuals test an interior carve, depletion, and the active spending floor. |

### 5. THE MONTH'S STEP IS NEAR A RE-SOLVE (lines 1160-1483)

| line | len | member | says |
|---:|---:|---|---|
| 1167 | 68 | `static void theStep(Scope sc)` |  |
| 1237 | 29 | `static void responseSnapshots(Scope sc, WorldMarket m)` | Query order and a later site/year rebuild cannot change a previously published response or its allocation. |
| 1268 | 21 | `static void physicalDestinationUniverse(Scope sc, WorldMarket m)` | The physical universe is every file user, while January's compressed tangent remains a separate primitive. |
| 1291 | 48 | `static void routeDirectionalDerivatives(Scope sc, WorldMarket m)` | Check the assembled inverse, supplier selection and physical-quantity scaling against fresh kernel solves. |
| 1341 | 9 | `static WorldMarket.Work productionResidual(WorldMarket.RouteState state, double[] ph, double[] tonnes)` | Evaluate the exact production pass at a supplied state; the loose stop must leave that state uniterated. |
| 1352 | 40 | `static void currentPhysicalDerivatives(Scope sc, WorldMarket m, Good good, int gi, WorldMarket.RouteDirection first)` | Both Jacobian blocks are checked against the actual production pass at a routed state. |
| 1394 | 21 | `static void competitiveGapLaw()` | An independent two-buyer transfer formula exposes the old best-offer score's missing receiver capacity. |
| 1417 | 22 | `static void competitiveBarrierLaw()` | Independent closed-form equilibria include a singular shared supplier and a min-offer kink. |
| 1440 | 25 | `static void targetResponse(Scope sc)` |  |
| 1467 | 16 | `static void lumber(Scope sc, WorldMarket m)` | Lumber at the four volumes, as the study's 4.4 table has it: the buyers, what the city nets this month, with the world's answer, re-solved, off. |

### 6. SEEDS (lines 1484-1546)

| line | len | member | says |
|---:|---:|---|---|
| 1489 | 12 | `static double[] bands(WorldMarket m)` | Every good's {floor, ceiling} at the site, for exports and imports of 1% and 2% of the world's use, in the game's money. |
| 1502 | 44 | `static void theSeeds(Scope sc)` |  |

### 7. THE SAVE ROUND TRIP (lines 1547-1590)

| line | len | member | says |
|---:|---:|---|---|
| 1551 | 39 | `static void theSave(Scope sc)` |  |

### 8. THE STAND-IN (lines 1591-1639)

| line | len | member | says |
|---:|---:|---|---|
| 1595 | 35 | `static void theStandIn(Scope sc)` |  |
| 1632 | 7 | `static Tally merged(Tally a, Tally b)` | Two tallies as one. |

### 9. THE PIECES (lines 1640-1798)

| line | len | member | says |
|---:|---:|---|---|
| 1648 | 15 | `static double bruteLevel(double[] net, double[] slope, double[] cap, double x)` | The level at which sinks take x tonnes together, each taking min(cap, slope (net - level)+), found by bisection on the total and so with none of the market's sorted events; -infinity past the caps. |
| 1665 | 3 | `static boolean sameLevel(double a, double b, double scale)` | Two levels are the same: equal infinities, or within a share of the scale of the netbacks they are among. |
| 1669 | 115 | `static void thePieces(Scope sc)` |  |
| 1786 | 5 | `static double greatCircle(double lat1, double lon1, double lat2, double lon2)` | The great circle distance between two points, km, by the haversine. |
| 1793 | 5 | `static double scaleOf(double[] a)` | The sum of an array. |

### 10. THE WOOD CASE (lines 1799-1837)

| line | len | member | says |
|---:|---:|---|---|
| 1803 | 29 | `static void theWoodCase(Scope sc)` |  |
| 1833 | 4 | `static double demandShare(WorldMarket m, int gi, int nation)` |  |

### 11. THE TIMINGS (lines 1838-1891)

| line | len | member | says |
|---:|---:|---|---|
| 1842 | 49 | `static void theTimings(Scope sc)` |  |

### 12. THE CHAIN HOLDS (lines 1892-2275)

| line | len | member | says |
|---:|---:|---|---|
| 1909 | 51 | **type** `static final class Works` | One works as section 12 reads it: its template, the goods it uses and makes, its feed over its sales at the literals, and what the Januaries read. |
| 1923 | 20 | `Works(String name, BuildingsTemplate template)` _(in WorldMarketCheck.Works)_ |  |
| 1945 | 14 | `double margin(WorldMarket m)` _(in WorldMarketCheck.Works)_ | The feed over the sales in the game's money from the market's bands (a use at the ceiling, a make at the floor), NaN where a good is not priced there. |
| 1962 | 4 | `static double floorOver(WorldMarket m, Good g)` | A good's played floor over its literal export price, NaN where the market has no positive floor for it. |
| 1968 | 7 | `static Map<String, BuildingsTemplate> buildingsByName()` | The templates of buildings.json by name, through the game's own loader; null where it cannot be read. |
| 1980 | 24 | `static double physicalBill(WorldMarket m, Works w, Good output, int maker, double[][] landed, double[][] ownQuotes)` | Independent bills use catalogue quantities and literal conversion, never Base's fitted conversion or its input-index formula. |
| 2006 | 12 | `static double[] sourceQuote(WorldMarket m, Good g, WorldMarket.Legs legs, double[] prices)` | Read the actual zero-volume world quote's source and route, including for a counterfactual maker-price vector. |
| 2020 | 5 | `static String windowed(double[] worst)` | A figure's worst in each fifty years, as a line. |
| 2031 | 44 | `static void additivePassThrough(Scope sc, WorldMarket m, Nations nations, WorldMarket.Legs legs, String where, Tally bounds, Ta...` | Aurubis Annual Report 2022/23 p.128 prices copper products as metal plus cathode premium and a conversion surcharge. |
| 2076 | 199 | `static void theChainHolds(Scope sc)` |  |

### 13. THE RECIPE TABLE IS buildings.json's (lines 2276-2358)

| line | len | member | says |
|---:|---:|---|---|
| 2281 | 6 | `static double mid(Good g)` | A good's mid-band literal price, (import + export) / 2 for a two-sided good, its one literal otherwise, NaN for a good with neither. |
| 2288 | 70 | `static void theRecipeTable()` |  |

### 14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS (lines 2359-2422)

| line | len | member | says |
|---:|---:|---|---|
| 2367 | 55 | `static void theGuard(Scope sc)` |  |

### 15. THE COPPER CHARGE (lines 2423-2502)

| line | len | member | says |
|---:|---:|---|---|
| 2433 | 69 | `static void theCopperCharge(Scope sc)` |  |

### 16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2) (lines 2503-2639)

| line | len | member | says |
|---:|---:|---|---|
| 2523 | 7 | `static double bandRead(WorldMarket m, int gi)` | A good's band at the city's site with nothing traded, from the band the game reads (band(g, 0, 0)), over its literals' as the anchor reads it; NaN where it cannot be read. |
| 2539 | 91 | `static void theManufacturesHeld(Scope sc)` | MA2: the city meets fabricated steel, machinery and the four vehicles at their chain's band (WorldMarket.hold): at its site, its berth as it stands, each one's band with nothing traded is its inputs' bands there by th... |
| 2632 | 6 | `static boolean sameNations(WorldMarket a, WorldMarket b, Good g)` | Whether two markets give every nation the same mill price and buyer price for a good, to the bit. |

