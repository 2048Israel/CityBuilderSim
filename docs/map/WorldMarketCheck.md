# WorldMarketCheck.java - 2,529 lines · 73 methods · 32 constants · harnesses

`ham/citybuildersim/WorldMarketCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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
>   4. A CITY MOVES ITS PRICE AS BIG AS IT IS: every original world-fraction
>      stress remains. Under 1% holds for pre-shock locally small markets and
>      a fixed local probe of every same case; CAN pig iron's actual nonlinear
>      ordinary-city response above 1% is caused and asserted. At 10% of world
>      use every good still moves by at least 5%.
>   5. THE MONTH'S STEP IS NEAR A RE-SOLVE (a made good's makers each supply
>      what they sell at its chained price, so its re-solve starts from a scale
>      a maker): the fill's netback (the band's floor)
>      within 3% of the price it is sold at of the nations' solve again with the
>      city's tonnes delivered, where the exposed markets are locally small.
>      Every original 0.1% world stress is retained, every same-case local probe
>      binds, and the pig-iron/coke nonlinear stresses are asserted. At 1% the
>      median is and lumber, crude, iron and grains each are; 5% and 10% are
>      printed, the step's reach beyond a giant city's 1%, and so is lumber at
>      all four volumes (the study's 4.4 table).
>   6. SEEDS: two seeds differ, one seed repeats to the bit, Historical's 2025
>      is the same on any seed.
>   7. THE SAVE: prices and scales restored give the bands and allocations of
>      the market they came from, to the bit, and a wrong size is refused.
> ... (46 more lines in the source)

**Uses:** [WorldMarket](WorldMarket.md) (273), [Nations](Nations.md) (136), [Good](Good.md) (135), [WorldData](WorldData.md) (37), [BuildingsTemplate](BuildingsTemplate.md) (12), [Timing](Timing.md) (6), [WorldChain](WorldChain.md) (6), [WorldDataCheck](WorldDataCheck.md) (1), [BuildingCatalog](BuildingCatalog.md) (1), [PriceLevel](PriceLevel.md) (1), [LongPlaytest](LongPlaytest.md) (1)

## Sections

| line | section |
|---:|---|
| 508 | 1. THE CHAINED SOLVE |
| 773 | 2. THE CALIBRATION |
| 895 | 3. THE FLOOR IS NEVER ABOVE THE CEILING |
| 1003 | 4. A BIG CITY MOVES ITS PRICE, A SMALL ONE BARELY |
| 1121 | 5. THE MONTH'S STEP IS NEAR A RE-SOLVE |
| 1373 | 6. SEEDS |
| 1436 | 7. THE SAVE ROUND TRIP |
| 1480 | 8. THE STAND-IN |
| 1529 | 9. THE PIECES |
| 1689 | 10. THE WOOD CASE |
| 1728 | 11. THE TIMINGS |
| 1782 | 12. THE CHAIN HOLDS |
| 2166 | 13. THE RECIPE TABLE IS buildings.json's |
| 2249 | 14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS |
| 2313 | 15. THE COPPER CHARGE |
| 2393 | 16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 127 | `WorldMarketCheck.out` | `System.out` | Where the harness prints: the console. |
| 133 | `WorldMarketCheck.BASE_SEED` | `11` | The seed the single-world sections use. |
| 136 | `WorldMarketCheck.SHARES` | `{ 0,.001,.01,.1,.5 }` | The city's yearly exports and imports in sections 3 and 4, as shares of the good's world use. |
| 139 | `WorldMarketCheck.STEPS` | `{.001,.01,.05,.10 }` | The volumes of section 5, shares of the world's use. |
| 142 | `WorldMarketCheck.STEP_TOL` | `.03` | The month's step is within this share of the price (the served buyers' landed price, tonne-weighted) of the re-solve's figure: a freight-heavy good's netback is a small remainder of its price, so a share of the netbac... |
| 145 | `WorldMarketCheck.SMALL_MOVE` | `.01, BIG_MOVE =.05` | An ordinary city (0.01% of the world's use) moves its netback by less than this share of the price it sells at, a big one (10%) by at least BIG_MOVE of it. |
| 148 | `WorldMarketCheck.ORDINARY_SHARE` | `.0001, LARGE_SHARE =.001, BIG_SHARE =.1` | The shares of a good's world use section 4 reads: an ordinary city's, a large mill town's (printed only: the host's market is small), and a big city's. |
| 151 | `WorldMarketCheck.ONE_PERCENT` | `{ Good.LUMBER, Good.CRUDE, Good.IRON, Good.GRAINS }` | The goods whose step is asserted within STEP_TOL at 1% of world use, beside the median: the study's and the brief's four. |
| 154 | `WorldMarketCheck.SAME` | `1e-9` | Two figures that should be one are the same within this share. |
| 157 | `WorldMarketCheck.STAND_IN_SEEDS` | `2_000` | Seeds drawn for the stand-in. |
| 160 | `WorldMarketCheck.SIGMAS` | `4.5` | A frequency is judged within this many standard deviations of a binomial. |
| 163 | `WorldMarketCheck.ARITHMETIC` | `1e-12` | Two figures that are one piece of arithmetic done twice (a price that is the sum of its parts, a ratio of two charges) agree within this share. |
| 166 | `WorldMarketCheck.ANCHOR_CHECK_TOL` | `10 * WorldMarket.ANCHOR_TOL` | A root's reference band stands on its path's target within this, in logs: ten times the anchor's own stop (WorldMarket.ANCHOR_TOL), the worst measured on these years being 9.4e-11 (a band off its path by percents in m... |
| 169 | `WorldMarketCheck.CHARGE_ROOM` | `1e-12` | The played 2025 band of concentrate or anode moves off its literal by the charge's whole difference, within this share of it: the worst measured is 6.0e-14 of it. |
| 172 | `WorldMarketCheck.ROD_ON_CATHODE` | `.10` | A rod quote's departure from the physical bill is within this share of its literal conversion; actual input and output freight are read separately. |
| 175 | `WorldMarketCheck.WIRE_ON_ROD_MEDIAN` | `.05` | The median over every January read of wire's floor over its literal export price, over rod's, stands within this of 1: the measured median is 1.038, main's world stands 0.12 to 0.18 off (0.82 and 0.88, 3.2); the worst... |
| 178 | `WorldMarketCheck.WORKS_MEDIAN` | `.10` | The original works' median feed/sales over its literal stays within this of1; the independent physical budget uses the same tolerance. |
| 181 | `WorldMarketCheck.RECIPE_TOL` | `.03` | A recipe row's share of an input is within this (absolute) of the works' uses and makes at the literals' mid-band prices: a few points, as the dial is rounded to the hundredth. |
| 1126 | `WorldMarketCheck.NAMED` | `{ Good.LUMBER, Good.IRON, Good.CRUDE, Good.GRAINS, Good.MACHINERY, Good.CARS }` | The goods the study and the brief name, always printed. |
| 1787 | `WorldMarketCheck.CHAIN_GROUND` | `7` | The ground seed the stand-in site of section 12 is drawn from (setStandIn: the site a generated world's city is founded at); the single-world sections use 7 as well. |
| 1790 | `WorldMarketCheck.CHAIN_SEEDS` | `{ 1, 5, 9, Nations.DEFAULT_SEED }` | The Random seeds section 12 plays beside the Historical path: 9 is the guard's world (its crude left the numbers in 2165 on main), 48213 the game's default. |
| 1793 | `WorldMarketCheck.CHAIN_LAST` | `2200, CHAIN_EVERY = 5` | The last January section 12 reads, and the years between the Januaries it reads (from the calendar's first). |
| 1796 | `WorldMarketCheck.EXTRA_WORKS` | `{ "Electrolytic Refinery", "Electric Arc Furnace" }` | The works section 12 holds beside the recipe's own: the cathode's and the arc furnace's, which no row of the table names. |
| 2254 | `WorldMarketCheck.GUARD_SEED` | `9` | The drawn world whose crude left the numbers in 2165 on main (spec-world-prices 3.7), and the last January section 14 plays it to. |
| 2255 | `WorldMarketCheck.GUARD_LAST` | `2170` |  |
| 2318 | `WorldMarketCheck.CHARGE_FROM` | `1900, CHARGE_TO = 2230` | The years the charge's swing is read over: the calendar's first to well past the paths' end. |
| 2321 | `WorldMarketCheck.PEAKS_FROM` | `1990, PEAKS_TO = 2030` | The years round the record's peaks the local maxima are listed over (printed beside them, not asserted). |
| 2398 | `WorldMarketCheck.HOLD_LAST` | `2100` | The last January section 16 reads every year of, from the calendar's first (MA2's brief: to 2100). |
| 2401 | `WorldMarketCheck.HOLD_DRAWN_SEED` | `5` | The drawn world section 16 reads beside the default and Historical paths, every CHAIN_EVERY years: a Random seed that is not the default. |
| 2404 | `WorldMarketCheck.HOLD_BERTH_YEAR` | `Nations.FIRST_YEAR + 1524 / 12` | The January the berth stands from in section 16's city that builds one: hold seed 0's tip (m1524, the study's section 6), the year of its first sea terminal. |
| 2407 | `WorldMarketCheck.HOLD_EXPORT` | `75_525.0 / 12` | The fabricated steel that city exports a month from its berth on, game units: hold seed 0's in the year to m1800 (75,525, docs/studies/manufacturing-margin/out/hold-s0.md), the scale the study saw it slip at. |
| 2410 | `WorldMarketCheck.HOLD_CAUSE` | `.10` | How far off its chain main's fabricated steel stood, at the least, at some January at the stand-in with a berth: the cause is there to read (main's stood at up to 2.19 of its chain on the default path, 2.41 on Histori... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 125 | `static int fails` |  |
| 130 | `static double sink` | What the band timing adds up, so that the optimiser cannot drop the calls it is timing. |
| 195 | `int n, bad` |  |
| 196 | `String first` |  |
| 226 | `final String name` |  |
| 227 | `final WorldData data` |  |
| 228 | `final WorldMarket.Base base` |  |
| 229 | `final double baseMillis` |  |
| 514 | `double v` |  |
| 515 | `String at` |  |
| 1800 | `final String name` |  |
| 1801 | `final BuildingsTemplate template` |  |
| 1802 | `final List<Good> used` |  |
| 1804 | `double literal` | The feed (each use at the literal import price) over the sales (each make at the literal export price); NaN where a good has no such literal, and why. |
| 1805 | `String why` |  |
| 1806 | `double low` |  |
| 1807 | `String lowAt` |  |
| 1808 | `int read, unpriced` |  |
| 1809 | `final List<Double> ratios` |  |
| 1810 | `final List<Double> budgets` |  |
| 1811 | `String budgetFirst` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 123 | 2407 | **type** `public class WorldMarketCheck` | The world market (batch WN3; the project's spec-nations.md 4): the nations' January solve held to the equations it solves, the calibration held to the game's literals, and the city's band held to what makes it a band ... |
| 183 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 188 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 194 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 198 | 7 | `void see(boolean ok, Supplier<String> what)` _(in WorldMarketCheck.Tally)_ |  |
| 207 | 6 | `static void tally(String label, Tally t)` |  |
| 214 | 1 | `static boolean near(double a, double b, double rel)` |  |
| 216 | 1 | `static boolean same(double a, double b)` |  |
| 218 | 5 | `static boolean same(double[] a, double[] b)` |  |
| 225 | 15 | **type** `static final class Scope` | The world file and what is built on it: the fixture or the full file. |
| 231 | 6 | `Scope(String name, WorldData data, WorldMarket.Base base, double baseMillis)` _(in WorldMarketCheck.Scope)_ |  |
| 238 | 1 | `WorldMarket market(Nations.Path path, long seed)` _(in WorldMarketCheck.Scope)_ |  |
| 241 | 43 | `public static void main(String[] args) throws Exception` |  |
| 291 | 28 | `static void theBaseYear(Scope sc)` | EP1: the base year growth() and level() read. |
| 320 | 17 | `static void sections(Scope sc)` |  |
| 339 | 8 | `static int[] sellerExporters(WorldData.Flows f, int n)` | Three exporters with at least two positive BACI pairs: the last one's partial weight must not price its full exports. |
| 349 | 36 | `static WorldData sellerValuesFixture(byte[] bytes, boolean enabled) throws Exception` | A private in-memory copy: uniform export unit values except two deliberately different crude makers and one incomplete maker. |
| 387 | 15 | `static double[] receivedTonnes(WorldData data, WorldMarket.Traded t, double[] phat, double[] growth)` | Physical receipts recomputed independently from the file's monetary pairs at each seller's current mill price. |
| 404 | 103 | `static void theSellerValues(byte[] bytes) throws Exception` | WD1 / WN3-D: source tonnes cause two maker prices, an incomplete export basket falls back, and the resulting calibrated market obeys its laws. |

### 1. THE CHAINED SOLVE (lines 508-772)

| line | len | member | says |
|---:|---:|---|---|
| 513 | 13 | **type** `static final class Worst` | The largest of a figure over many readings, and where it was read. |
| 517 | 6 | `void see(double x, Supplier<String> where)` _(in WorldMarketCheck.Worst)_ |  |
| 524 | 1 | `public String toString()` _(in WorldMarketCheck.Worst)_ |  |
| 528 | 6 | `static double[] madeIn(WorldData data, WorldMarket.Traded t, int n)` | What a good's makers made at the base year's prices (thousand US$), summed from the file's pairs. |
| 539 | 17 | `static double[] sales(WorldData data, WorldMarket.Traded t, double[] p, double[] gh)` | Each maker's sales of a good (thousand US$ of the base year) at the prices p it asks (a good's phat, over the base year's), recomputed from the file's pairs alone: p^-eps times the pair's flow times the buyer's spendi... |
| 558 | 17 | `static double[] residual(WorldData data, WorldMarket m, Good g)` | One good's solved state recomputed from the file's pairs alone: {the worst of sales over supply less 1 over the makers, the mean mill price over its path's level less 1 in magnitude}. |
| 580 | 17 | `static double[] landed(WorldMarket m, int pg)` | The cheapest actual landed quote, independently reconstructed from makers and routes. |
| 603 | 16 | `static double[] inputsOf(WorldMarket m, int gi, double[][] landed)` | What a made good's inputs cost in each of its makers' nations, less the copper charge where the good carries one (never below WorldMarket.CHARGE_LEAVES of the inputs' cost): the sum over its inputs of the recipe's sha... |
| 620 | 3 | `static double literalMiddle(Good g)` |  |
| 624 | 4 | `static double ownShare(WorldMarket.Base base, int gi, int maker)` |  |
| 630 | 32 | `static void physicalReceiptShares(WorldMarket m, boolean full)` | A price perturbation of bilateral physical receipts independently identifies the tonne share used by the city's displacement slope. |
| 668 | 13 | `static double anchorRead(WorldMarket m, int gi)` | The anchor's read of a root, recomputed from its makers' solved prices: the reference city's band over the band the calibration left it, a calibrated good by the geometric middle of its two sides, a one-sided good by ... |
| 682 | 90 | `static void theSolve(Scope sc)` |  |

### 2. THE CALIBRATION (lines 773-894)

| line | len | member | says |
|---:|---:|---|---|
| 777 | 117 | `static void theCalibration(Scope sc)` |  |

### 3. THE FLOOR IS NEVER ABOVE THE CEILING (lines 895-1002)

| line | len | member | says |
|---:|---:|---|---|
| 900 | 24 | `static void positiveFits(Scope sc)` | The units a month a city trades to move a good's year by tonnes. |
| 926 | 1 | `static double units(WorldMarket m, int gi, double tonnes)` | Game units a month for tonnes a year of a good. |
| 929 | 28 | `static void order(WorldMarket m, Tally order, Tally falls, Tally game, String where, int[] combos)` | Checks one solved market at its site over the grid of the city's volumes. |
| 958 | 44 | `static void theFloorUnderCeiling(Scope sc)` |  |

### 4. A BIG CITY MOVES ITS PRICE, A SMALL ONE BARELY (lines 1003-1120)

| line | len | member | says |
|---:|---:|---|---|
| 1007 | 52 | `static void theBigCity(Scope sc)` |  |
| 1060 | 1 | `static String pct(double share)` |  |
| 1062 | 1 | **type** `record CarveTerms(double[] a, double[] phi, double[] h, double[] before, double[] removed, double[] received)` |  |
| 1065 | 17 | `static CarveTerms carveTerms(WorldData data, WorldMarket.Traded t, double[] ph, double[] growth, double[] tonnes)` | Reconstruct the carved demand terms directly from the file's bilateral money and each seller's tonnes. |
| 1083 | 7 | `static double carvedResidual(WorldData data, WorldMarket.Traded t, int maker, double[] ph, double[] growth, double[] tonnes)` |  |
| 1092 | 27 | `static void physicalCarveDerivatives(Scope sc, WorldMarket m)` | Centre differences of actual clearing residuals test an interior carve, depletion, and the active spending floor. |

### 5. THE MONTH'S STEP IS NEAR A RE-SOLVE (lines 1121-1372)

| line | len | member | says |
|---:|---:|---|---|
| 1128 | 66 | `static void theStep(Scope sc)` |  |
| 1197 | 18 | `static double[] rawPhysical(Scope sc, WorldMarket.SaleEvidence e)` | Sales and supply reconstructed from the source file, without the native Work residual or its compressed arrays. |
| 1216 | 19 | `static void staticSaleEvents()` |  |
| 1237 | 78 | `static void boundedForecast(Scope sc, WorldMarket m)` | The actual production core, its package-private mutation factories and independent raw physical balance. |
| 1316 | 31 | `static void responseSnapshots(Scope sc, WorldMarket m)` |  |
| 1349 | 23 | `static void lumber(Scope sc, WorldMarket m)` | Lumber at the four volumes, as the study's 4.4 table has it: the buyers, what the city nets this month, with the world's answer, re-solved, off. |

### 6. SEEDS (lines 1373-1435)

| line | len | member | says |
|---:|---:|---|---|
| 1378 | 12 | `static double[] bands(WorldMarket m)` | Every good's {floor, ceiling} at the site, for exports and imports of 1% and 2% of the world's use, in the game's money. |
| 1391 | 44 | `static void theSeeds(Scope sc)` |  |

### 7. THE SAVE ROUND TRIP (lines 1436-1479)

| line | len | member | says |
|---:|---:|---|---|
| 1440 | 39 | `static void theSave(Scope sc)` |  |

### 8. THE STAND-IN (lines 1480-1528)

| line | len | member | says |
|---:|---:|---|---|
| 1484 | 35 | `static void theStandIn(Scope sc)` |  |
| 1521 | 7 | `static Tally merged(Tally a, Tally b)` | Two tallies as one. |

### 9. THE PIECES (lines 1529-1688)

| line | len | member | says |
|---:|---:|---|---|
| 1537 | 15 | `static double bruteLevel(double[] net, double[] slope, double[] cap, double x)` | The level at which sinks take x tonnes together, each taking min(cap, slope (net - level)+), found by bisection on the total and so with none of the market's sorted events; -infinity past the caps. |
| 1554 | 3 | `static boolean sameLevel(double a, double b, double scale)` | Two levels are the same: equal infinities, or within a share of the scale of the netbacks they are among. |
| 1558 | 116 | `static void thePieces(Scope sc)` |  |
| 1676 | 5 | `static double greatCircle(double lat1, double lon1, double lat2, double lon2)` | The great circle distance between two points, km, by the haversine. |
| 1683 | 5 | `static double scaleOf(double[] a)` | The sum of an array. |

### 10. THE WOOD CASE (lines 1689-1727)

| line | len | member | says |
|---:|---:|---|---|
| 1693 | 29 | `static void theWoodCase(Scope sc)` |  |
| 1723 | 4 | `static double demandShare(WorldMarket m, int gi, int nation)` |  |

### 11. THE TIMINGS (lines 1728-1781)

| line | len | member | says |
|---:|---:|---|---|
| 1732 | 49 | `static void theTimings(Scope sc)` |  |

### 12. THE CHAIN HOLDS (lines 1782-2165)

| line | len | member | says |
|---:|---:|---|---|
| 1799 | 51 | **type** `static final class Works` | One works as section 12 reads it: its template, the goods it uses and makes, its feed over its sales at the literals, and what the Januaries read. |
| 1813 | 20 | `Works(String name, BuildingsTemplate template)` _(in WorldMarketCheck.Works)_ |  |
| 1835 | 14 | `double margin(WorldMarket m)` _(in WorldMarketCheck.Works)_ | The feed over the sales in the game's money from the market's bands (a use at the ceiling, a make at the floor), NaN where a good is not priced there. |
| 1852 | 4 | `static double floorOver(WorldMarket m, Good g)` | A good's played floor over its literal export price, NaN where the market has no positive floor for it. |
| 1858 | 7 | `static Map<String, BuildingsTemplate> buildingsByName()` | The templates of buildings.json by name, through the game's own loader; null where it cannot be read. |
| 1870 | 24 | `static double physicalBill(WorldMarket m, Works w, Good output, int maker, double[][] landed, double[][] ownQuotes)` | Independent bills use catalogue quantities and literal conversion, never Base's fitted conversion or its input-index formula. |
| 1896 | 12 | `static double[] sourceQuote(WorldMarket m, Good g, WorldMarket.Legs legs, double[] prices)` | Read the actual zero-volume world quote's source and route, including for a counterfactual maker-price vector. |
| 1910 | 5 | `static String windowed(double[] worst)` | A figure's worst in each fifty years, as a line. |
| 1921 | 44 | `static void additivePassThrough(Scope sc, WorldMarket m, Nations nations, WorldMarket.Legs legs, String where, Tally bounds, Ta...` | Aurubis Annual Report 2022/23 p.128 prices copper products as metal plus cathode premium and a conversion surcharge. |
| 1966 | 199 | `static void theChainHolds(Scope sc)` |  |

### 13. THE RECIPE TABLE IS buildings.json's (lines 2166-2248)

| line | len | member | says |
|---:|---:|---|---|
| 2171 | 6 | `static double mid(Good g)` | A good's mid-band literal price, (import + export) / 2 for a two-sided good, its one literal otherwise, NaN for a good with neither. |
| 2178 | 70 | `static void theRecipeTable()` |  |

### 14. THE GUARD KEEPS THE SOLVE TO THE NUMBERS (lines 2249-2312)

| line | len | member | says |
|---:|---:|---|---|
| 2257 | 55 | `static void theGuard(Scope sc)` |  |

### 15. THE COPPER CHARGE (lines 2313-2392)

| line | len | member | says |
|---:|---:|---|---|
| 2323 | 69 | `static void theCopperCharge(Scope sc)` |  |

### 16. THE MANUFACTURES HELD TO THEIR CHAIN (MA2) (lines 2393-2529)

| line | len | member | says |
|---:|---:|---|---|
| 2413 | 7 | `static double bandRead(WorldMarket m, int gi)` | A good's band at the city's site with nothing traded, from the band the game reads (band(g, 0, 0)), over its literals' as the anchor reads it; NaN where it cannot be read. |
| 2429 | 91 | `static void theManufacturesHeld(Scope sc)` | MA2: the city meets fabricated steel, machinery and the four vehicles at their chain's band (WorldMarket.hold): at its site, its berth as it stands, each one's band with nothing traded is its inputs' bands there by th... |
| 2522 | 6 | `static boolean sameNations(WorldMarket a, WorldMarket b, Good g)` | Whether two markets give every nation the same mill price and buyer price for a good, to the bit. |

