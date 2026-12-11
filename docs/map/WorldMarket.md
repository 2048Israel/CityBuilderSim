# WorldMarket.java - 2,573 lines · 156 methods · 42 constants · model

`ham/citybuildersim/WorldMarket.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The world market: each traded good's price in each of the 196 nations on a
> smooth spatial equilibrium (a CES gravity model), solved once a year, and
> the band the city sees in it - the import ceiling it pays and the export
> floor it nets - which move with the tonnes the city itself trades (batch
> WN3; docs/studies/spec-nations.md 4).
> 
> WHY THIS EXISTS. The city's world was a price list: Good.worldImportPrice()
> and worldExportPrice(), two literals a good, the same in every city, every
> year, whatever the city sold (spec-nations 1.1 and 11, item 4). A city that
> floods a market found the market where it had left it. Now the nations make
> and use each good in the amounts BACI says (WorldData), grow on the world's
> path (Nations), and trade as the file's kernel says they do; the city is one
> more trader that sells where its binding suppliers' best buyers net most and buys from the
> cheapest landed sellers first, and its tonnes move the prices it gets. The
> game's literals stay the prices (D12): each good has a price scale and a
> freight scale (sigma, phi) set so that a Halifax city in 2025 on the
> Historical path, trading nothing, sees exactly today's floor and ceiling; a
> city elsewhere, or a year later, sees what the world makes of it.
> 
> UNITS. The model's prices are US$ a tonne (the base year's dollars times the
> good's real price path) and its quantities tonnes a year; the city's month
> is converted at the edge (tonnes a year = 12 x units a month over the good's
> units a tonne) and the band leaves in the game's money, thousands of world
> dollars a game unit, sigma times the model's.
> 
> THE JANUARY SOLVE is the nations' alone (the city is not in it): exact hat
> algebra on the base year's flows, per good, with each maker's own mill price
> p-hat and one world supply scale lambda that holds the mean mill price to the
> good's real price path (section 2). The city moves its own prices by the
> month's step (section 4) at its volume, so the solve is a pure function of
> (file, path, seed, year) and harness cities on one world share it. CU2 chains
> it (WorldChain; docs/studies/spec-world-prices.md 3): the goods are solved
> inputs first, a root is solved and then anchored so the reference city's band
> stands on the path, and a made good's price in a nation is its inputs' cost
> landed there plus its own part, solved on the manufactures index, less the
> copper charge where it carries one; its makers supply what they sell at that
> price, so the market clears by construction.
> 
> THE BASE is everything that is the file's: the pairs in two layouts, the
> freight table, the nodes, the calibration. It is immutable, built once a
> process (Base.load caches by the file's path, size and time) and shared by
> every market on that file. A WorldMarket is one city's: its site, its berth,
> its solved year. It is not thread-safe; the Base is, and so is every Curve curve() hands out (WN6: an immutable snapshot, published through a
> volatile whenever the fills are rebuilt, for a screen's thread).
> 
> Nothing in the game calls this yet (WN3's first slice): WorldMarketCheck
> holds it, on the fixture and, when it is named, on the full file.

**Uses:** [Good](Good.md) (45), [Nations](Nations.md) (18), [WorldData](WorldData.md) (15), [WorldChain](WorldChain.md) (3), [World](World.md) (3), [Freight](Freight.md) (1)

**Used by (21):** [CallPartners](CallPartners.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DenominationCheck](DenominationCheck.md), [ForeignCheck](ForeignCheck.md), [Game](Game.md), [GlobeCheck](GlobeCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [MapView](MapView.md), [Markets](Markets.md), [MonetaryCheck](MonetaryCheck.md), [PartnerCallsCheck](PartnerCallsCheck.md), [PartnerTrade](PartnerTrade.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [WorldChain](WorldChain.md), [WorldMarketCheck](WorldMarketCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 66 | THE DIALS - each with its source: (est.) is the game's estimate |
| 182 | THE MATH - StrictMath, so a solve is the same on every machine |
| 189 | A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration |
| 312 | THE LEGS - the city's freight to the nations, from where it stands |
| 322 | THE BASE - the file's, immutable, once a process |
| 468 | · what a caller reads |
| 544 | · places |
| 643 | · the calibration |
| 830 | · the chain's January (CU2; docs/studies/spec-world-prices.md 3) |
| 1050 | · the hold (MA2; docs/studies/manufacturing-margin.md 7.3) |
| 1102 | THE YEAR'S INPUTS - growth and the price path, from the nations |
| 1138 | THE SOLVE - one good's January, the nations alone |
| 1395 | THE MARKET - one city's site, solved year and band |
| 1813 | · where the city stands |
| 1865 | · the January solve |
| 1953 | · what a solved year implies: prices, demand, supply, and then at the site the sorted sides |
| 2134 | · the hold: the city's view of the manufactures (MA2) |
| 2168 | · the city's month: the fills and the band |
| 2218 | · reads for the wiring and the screens |
| 2265 | · the save |
| 2337 | FOR THE CHECK - what a harness reads that the game does not |
| 2538 | SORTING - indices by a key, stable, no boxing |

## Enum constants

| line | constant | says |
|---:|---|---|
| 173 | `WorldMarket.Fit.CALIBRATED` | Both sides are the city's and both literals are met exactly. |
| 175 | `WorldMarket.Fit.ONE_SIDED` | The city has one side of it; the freight scale is its class's median and the price scale meets that side. |
| 177 | `WorldMarket.Fit.CLASS_MEDIAN` | Two sides but no freight scale reproduces their ratio; the class median stands and the price scale meets the ceiling. |
| 179 | `WorldMarket.Fit.NONE` | The city has neither side (or the world lacks the good): nothing to read. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 71 | `WorldMarket.SOLVE_TOL` | `1e-4` | How close every maker's sales must come to its supply, and the price index to its path, for a January to stop: 0.01% (spec-nations 4.3). |
| 74 | `WorldMarket.SOLVE_MAX_PASSES` | `2_000` | The most sweeps a good's January takes before it stops and says so in the log. |
| 77 | `WorldMarket.SUPPLY_ELASTICITY` | `.4` | Supply's elasticity to a maker's own mill price (est.: the nations prototype's ES). |
| 80 | `WorldMarket.DEMAND_ELASTICITY` | `.5` | Demand's elasticity to a buyer's price index (est.: the nations prototype's ED). |
| 83 | `WorldMarket.HOME_KM` | `300` | A nation's haul to itself, km by land, no handling: the city's leg to its host (est.: the prototype's). |
| 86 | `WorldMarket.ENTRY_NODES` | `6` | How many other nations' nodes, nearest by great circle, a city can enter the world through, besides its host. |
| 89 | `WorldMarket.MAX_LAND_KM` | `2_500` | The farthest, by great circle, a node is reached by land from the city, km; a city with a berth reaches a coastal node by sea at any distance (est.). |
| 92 | `WorldMarket.REFERENCE_LAT` | `44.65, REFERENCE_LON = - 63.57` | The reference city's place, Halifax: where the game's literals are the world's prices (D12). |
| 95 | `WorldMarket.REFERENCE_YEAR` | `2025` | The year the literals are set in (the Historical path's last year of data, seed-free). |
| 98 | `WorldMarket.SOLVES_KEPT` | `64` | The solved years kept in the process-wide cache, so harness cities on one world share a January. |
| 101 | `WorldMarket.BASE_MS` | `2_000` | The Base on the full file, read and calibrated, takes at most this many milliseconds. |
| 104 | `WorldMarket.SOLVE_COLD_MS` | `600` | The founding solve (the calendar's first year, every good, from p-hat = 1) takes at most this many milliseconds. |
| 107 | `WorldMarket.SOLVE_WARM_MS` | `60` | A January (every good, from last year's answer) takes at most this many milliseconds. |
| 110 | `WorldMarket.BAND_MONTH_US` | `200` | A month's bands for every good take at most this many microseconds. |
| 113 | `WorldMarket.ACCEL_MEMORY` | `5` | The steps Anderson's acceleration remembers: the solve is a fixed-point iteration that closes about a tenth of its distance a pass, and the last few steps tell it where it is going. |
| 116 | `WorldMarket.ACCEL_BACK` | `10` | The solve forgets what the acceleration remembers when a pass's worst error is this many times the pass before's (the model has stopped being linear there). |
| 119 | `WorldMarket.SHARE_FLOOR` | `1e-3` | The least share of a buyer's composite a binding supplier is taken to have, so that a supplier that sells the buyer next to nothing does not make its sink's slope infinite (est.). |
| 122 | `WorldMarket.MAX_STEP` | `1` | The most a maker's log price moves in one pass, whatever its imbalance (a factor of e: the first passes of a cold solve start far away). |
| 125 | `WorldMarket.RESOLVE_TOL` | `1e-7` | The tolerance of the re-solve the check judges the month's step against (the nations' solve with the city's tonnes delivered). |
| 128 | `WorldMarket.RESOLVE_FLOOR` | `1e-6` | The least share of a buyer's demand a delivered city can leave to the nations in the re-solve (a floor, so spending stays above zero). |
| 131 | `WorldMarket.RHO_MIN` | `1e-5, RHO_MAX = 1e5` | The range the freight scale is looked for in, a multiple of the file's reference freight (the scan then bisects between two neighbours). |
| 134 | `WorldMarket.RHO_SCAN` | `80, RHO_BISECT = 200` | The scan's steps across RHO_MIN to RHO_MAX, and the bisection's cap. |
| 137 | `WorldMarket.PHI_FALLBACK` | `1` | The freight scale a world with no good that calibrates stands on (est.: the file's reference freight as it is). |
| 140 | `WorldMarket.CHARGE_LITERAL` | `.054` | The two charges the literals were set on (treatment and refining), over that year's copper price: 2024's benchmark over 2024's price (CU1 section 5; call star 6 (a)). |
| 143 | `WorldMarket.REFINING_PART` | `.36` | The refining charge's part of the two charges (2024's benchmark: 8.0 of 22.2 cents a pound); anode carries this part, concentrate both. |
| 146 | `WorldMarket.CHARGE_LEAVES` | `.05` | The least a charge leaves of the copper in a good (a charge is taken off the copper's cost before the floor). |
| 149 | `WorldMarket.PRICE_FLOOR` | `1e-6` | The least a made good's price ratio may be: a price is floored above zero. |
| 152 | `WorldMarket.ANCHOR_TOL` | `1e-10` | The anchor's root-find stops within this of its target, in logs, or after ANCHOR_READS reads of the reference band, whichever comes first. |
| 155 | `WorldMarket.ANCHOR_READS` | `40` | The most reads of the reference band one root's anchor takes. |
| 158 | `WorldMarket.ANCHOR_OPEN_STEPS` | `12` | The most steps the anchor takes while its bracket is open, each at most ANCHOR_STEP in the log of the move. |
| 161 | `WorldMarket.ANCHOR_STEP` | `3` | The most the anchor moves the prices in one step of its search, in logs (a factor of e cubed). |
| 164 | `WorldMarket.ANCHOR_LOW` | `- 50` | What the anchor's search reads where the band's side is not above 0 (a price below its freight): this far below the target, in logs, so the prices are moved up. |
| 167 | `WorldMarket.HELD` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(Good.FABRICATED_ST...` | The manufactured goods held to their chain at the city's site each January (MA2; MA1's star 4, docs/studies/manufacturing-margin.md 7.3): what Manufacturing and Automotive make. |
| 333 | `WorldMarket.Base.LOADED` | `new HashMap<>()` |  |
| 334 | `WorldMarket.Base.OF` | `new IdentityHashMap<>()` |  |
| 1100 | `WorldMarket.STAND_IN` | `0x57A4D1` | Draws a stand-in's nation (Nations.scramble's "what"). |
| 1287 | `WorldMarket.GUARDS` | `new java.util.concurrent.atomic.AtomicLong()` | How many passes the solve's guard has put back, this process (see solve): 0 on a solve that never left the numbers. |
| 1405 | `WorldMarket.SOLVES` | `new LinkedHashMap<>(16,.75f, true) { @ Override protected boolean removeEldes...` |  |
| 1578 | `WorldMarket.Curve.POINTS_FROM_SHARE` | `1e-5` | Where the points() grid starts, as a share of the world's use of the good a year (WN6). |
| 1580 | `WorldMarket.Curve.POINTS_TO_SHARE` | `.30` | Where the points() grid stops at the latest, as a share of the world's use a year: sooner if the sale side's caps end first (WN6). |
| 1582 | `WorldMarket.Curve.POINTS` | `48` | How many points() draws (WN6: the chart's resolution). |
| 2185 | `WorldMarket.SCARCITY_MULTIPLE` | `4` | Where the ceiling stops when the city buys more than every seller makes, as a multiple of the cheapest landed cost: past every cap the fill has no level (infinity), and a market's strike needs a finite ceiling. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 199 | `final Good good` |  |
| 200 | `final String key, goodClass` |  |
| 201 | `final int number, n` |  |
| 202 | `final double eps, v, unitsPerTonne` |  |
| 203 | `final double[] make, use, ownX, ownPi` |  |
| 204 | `final int[] sStart, sBuyer, bStart, bMaker` |  |
| 205 | `final double[] sX, sPi, bPi` |  |
| 206 | `final int[] makers, users` |  |
| 207 | `final double[] w, s0, d0` |  |
| 208 | `double sigma` |  |
| 209 | `Fit fit` |  |
| 211 | `double refFloor` | The reference city's floor and ceiling in the game's money, 2025, as the calibration left them. |
| 336 | `final int n` |  |
| 337 | `final String[] iso, name` |  |
| 338 | `final double[] lat, lon, baseOutput` |  |
| 339 | `final boolean[] landlocked` |  |
| 340 | `final int baseYear` |  |
| 342 | `final int standInYears` | The years the reader made before the file's first (WorldData.standInYears()): 100 for the full file. |
| 343 | `final double radius, seaUsd, landUsd, handlingUsd, landDetour, seaDetour` |  |
| 345 | `final double[] freight` | US$ a tonne between nations, row-major (from * n + to), 0 on the diagonal. |
| 347 | `final int[] areaSeller` | For an owner number above n (an area), the nation that sells its land, 1-based, or 0. |
| 348 | `final Traded[] traded` |  |
| 349 | `final int[] indexOf` |  |
| 351 | `final WorldChain chain` | The chain: which goods are made of which, their shares, and the order the January solves them in (CU2). |
| 353 | `final int muv` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled: a made good's own part follows its price path. |
| 359 | `double[] refLevel, plainPhi` | What the calibration leaves for the January's anchor and charge: each good's Historical price level in REFERENCE_YEAR over the base year (the level the literals stand on), the same for copper and for the manufactures ... |
| 360 | `Fit[] plainFit` |  |
| 361 | `double refCopper` |  |
| 362 | `final int refHost` |  |
| 363 | `final Legs reference` |  |
| 364 | `final long buildMillis` |  |
| 365 | `private final WorldData owners` |  |
| 367 | `final int[] fits` | How many goods calibrated, and how many were one-sided, fell back to the class median, or have no side. |
| 369 | `private double[] commodity` | Each nation's commodity share of exports (commodityShare), worked on first use. |
| 1144 | `final double[] u, a, phi, h, x, g, lnMake` |  |
| 1145 | `final Accel accel` |  |
| 1147 | `double[] good` | The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). |
| 1148 | `boolean have` |  |
| 1150 | `double worst, levelError` | The worst clearing error and the level error at the last pass, for the log. |
| 1298 | `final int m` |  |
| 1299 | `final double[][] dF, dG` |  |
| 1300 | `final double[] fPrev, gPrev, f, gamma, atb` |  |
| 1301 | `final double[][] ata` |  |
| 1302 | `int cols, next` |  |
| 1303 | `boolean have` |  |
| 1418 | `final int len` |  |
| 1419 | `final double[] net, slope, cap` |  |
| 1420 | `private final int[] joinEvent` |  |
| 1421 | `private final double[] evLam, evT, evSm, evSmn, evSc` |  |
| 1498 | `double[] buyerPrice, nationsBuyer` | What the cheapest landed seller asks each buyer, as the city's fills read it; nationsBuyer the nations' own (the same but for a held good, MA2). |
| 1499 | `double slope` |  |
| 1500 | `int ns, nb` |  |
| 1501 | `int[] sNation, sBuyer, bNation` |  |
| 1502 | `Levels sell, buy` |  |
| 1604 | `private final Good good` |  |
| 1605 | `private final double sigma, unitsPerTonne, worldUse` |  |
| 1606 | `private final int n` |  |
| 1607 | `private final Fill fill` |  |
| 1608 | `private final List<Sink> sinks` |  |
| 1609 | `private final List<Seller> sellers` |  |
| 1760 | `private final Base base` |  |
| 1761 | `private final Nations nations` |  |
| 1762 | `private final int n, goodCount` |  |
| 1763 | `private final int[] priceIdx` |  |
| 1764 | `private final Work work` |  |
| 1765 | `private double[] phat, lambda, gHat` |  |
| 1766 | `private int[] passes` |  |
| 1767 | `private int year` |  |
| 1768 | `private long solveNanos` |  |
| 1769 | `private double[][] price, demand, supply, elastic, aSolved, phiSolved` |  |
| 1770 | `private Fill[] fills` |  |
| 1771 | `private boolean fillsFresh` |  |
| 1773 | `private volatile Curve[] curves` | Each good's curve (null for a good with no price scale), rebuilt with the fills and published through this field for the screen's thread (WN6). |
| 1775 | `private double siteLat` |  |
| 1776 | `private boolean berth` |  |
| 1777 | `private Legs legs` |  |
| 1779 | `private boolean holds` | Whether the city's view holds the HELD goods to their chain (MA2): always, but for the check's reading as before it (holdChain). |
| 1781 | `private double[][] met` | The mill prices the city meets each good's makers at (US$ a tonne, as price): price itself but for a held good (hold). |
| 1783 | `private double[] heldView` | The city's view of every good's prices over the base year's (goods x nations, as phat), the held goods moved; null where nothing is held. |
| 1785 | `private double[] heldMove` | Each good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read at the site. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 2510 | **type** `public final class WorldMarket` | The world market: each traded good's price in each of the 196 nations on a smooth spatial equilibrium (a CES gravity model), solved once a year, and the band the city sees in it - the import ceiling it pays and the ex... |

### THE DIALS - each with its source: (est.) is the game's estimate (lines 66-181)

| line | len | member | says |
|---:|---:|---|---|
| 171 | 10 | **type** `public enum Fit` | How a good came by its price scale and freight scale. |

### THE MATH - StrictMath, so a solve is the same on every machine (lines 182-188)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 1 | `private static double exp(double x)` |  |
| 187 | 1 | `private static double log(double x)` |  |

### A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration (lines 189-311)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 113 | **type** `static final class Traded` | One traded good as the file gives it, copied into arrays: the kept pairs by seller (sStart, sBuyer, sX, sPi) and by buyer (bStart, bMaker, bPi), the own pair apart (ownX, ownPi), make and use thousand US$ of the base ... |
| 213 | 82 | `private Traded(WorldData data, int number, Good good, int n)` _(in WorldMarket.Traded)_ |  |
| 297 | 13 | `static Traded of(WorldData data, int number, int n)` _(in WorldMarket.Traded)_ | The good as the file has it, or null when it is not one the market models (a key that is no Good, a unit value or units a tonne that is no number above 0, no maker or no user). |

### THE LEGS - the city's freight to the nations, from where it stands (lines 312-321)

| line | len | member | says |
|---:|---:|---|---|
| 320 | 1 | **type** `record Legs(int host, boolean berth, double[] fc, double[] fp)` | What a site's freight comes to: its host nation (1-based), whether it has a berth, fc[j] the US$ a tonne from the city to nation j (the cheapest way in), and fp[k * n + j] the nations' freight in the city's view, min(... |

### THE BASE - the file's, immutable, once a process (lines 322-1101)

| line | len | member | says |
|---:|---:|---|---|
| 332 | 766 | **type** `public static final class Base` | What the file is to the market, copied into arrays: the nations and their nodes, the freight in US$ a tonne, every traded good's pairs and its calibration. |
| 372 | 11 | `public static synchronized Base load(Path file) throws IOException` _(in WorldMarket.Base)_ | Reads the file and keeps it open (the host lookups need it); one Base per file path, size and time, for the process. |
| 385 | 10 | `public static Base of(WorldData data)` _(in WorldMarket.Base)_ | A Base from an open file, one per file object for the process. |
| 396 | 63 | `private Base(WorldData data, long t0)` _(in WorldMarket.Base)_ |  |
| 460 | 7 | `private static double dial(WorldData data, String name, double fallback)` _(in WorldMarket.Base)_ |  |
| 471 | 1 | `public int nationCount()` _(in WorldMarket.Base)_ | How many nations there are (the file's N). |
| 474 | 5 | `public List<Good> goods()` _(in WorldMarket.Base)_ | The goods the market models, in the file's order. |
| 481 | 4 | `public boolean trades(Good g)` _(in WorldMarket.Base)_ | Whether the file has this good, traded, scaled, and the city has a side of it to trade. |
| 487 | 4 | `public Fit fit(Good g)` _(in WorldMarket.Base)_ | How a good's scales were set. |
| 493 | 4 | `public double sigma(Good g)` _(in WorldMarket.Base)_ | A good's price scale: thousands of world dollars a game unit for a dollar a tonne; NaN for a good the market does not model. |
| 499 | 4 | `public double phi(Good g)` _(in WorldMarket.Base)_ | A good's freight scale: the multiple of the file's reference freight the city's view of it uses. |
| 505 | 4 | `public double referenceFloor(Good g)` _(in WorldMarket.Base)_ | The reference city's floor, 2025, Historical, in the game's money: the literal export price for a good that calibrated. |
| 511 | 4 | `public double referenceCeiling(Good g)` _(in WorldMarket.Base)_ | The reference city's ceiling likewise. |
| 521 | 16 | `public synchronized double commodityShare(int nation)` _(in WorldMarket.Base)_ | The share of a nation's base-year exports, by value, that are goods of the class "bulk" (the file's goods layer: bulk, processed, made): what a commodity currency's terms of trade pass into its money (WN4; spec-exchan... |
| 539 | 1 | `public long buildMillis()` _(in WorldMarket.Base)_ | The time the Base took to build, milliseconds. |
| 542 | 1 | `public int referenceHost()` _(in WorldMarket.Base)_ | The nation the reference city (Halifax) stands in, 1-based. |
| 547 | 7 | `double gc(double lat1, double lon1, double lat2, double lon2)` _(in WorldMarket.Base)_ | The great circle distance in km between two points. |
| 556 | 12 | `int nearest(double la, double lo)` _(in WorldMarket.Base)_ | The nation whose node is nearest a point, 1-based. |
| 570 | 11 | `public int hostOf(double la, double lo)` _(in WorldMarket.Base)_ | The host of a site: the owner of the point when that is a nation, the nation that sells an area's land when it is one, else the nation with the nearest node (1-based). |
| 586 | 17 | `public int standIn(long groundSeed)` _(in WorldMarket.Base)_ | A generated world's stand-in (D23): a coastal nation drawn by the seed, weighted by its output in the base year, which is where the world's trade is (a uniform draw lands on a remote island one time in five). |
| 605 | 37 | `Legs legs(double la, double lo, boolean berth, int host)` _(in WorldMarket.Base)_ | The legs of a site at (la, lo) in a host nation, with or without a berth (see Legs). |
| 657 | 63 | `private void calibrate(WorldData data)` _(in WorldMarket.Base)_ | Sets every good's (sigma, phi): the reference city (Halifax, no berth) in REFERENCE_YEAR on the Historical path, trading nothing, sees floor = the literal export price and ceiling = the literal import price. |
| 722 | 16 | `private void fit(Traded t, double[] p)` _(in WorldMarket.Base)_ | One good's fit on its reference prices p (US$ a tonne): both sides calibrate its freight scale, one side leaves it to the class's median, none leaves it nothing. |
| 743 | 34 | `private void scale(double[][] kept)` _(in WorldMarket.Base)_ | Every good's freight scale where it has none (its class's median of the goods that calibrated, the overall median where its class has none), then its price scale and the reference floor and ceiling, from the reference... |
| 779 | 1 | `double[] referenceBand(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ | The reference city's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p (makers' mill prices): the best netback and the cheapest landed cost, with nothing traded. |
| 782 | 22 | `double[] bandAt(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | A site's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p, with nothing traded: referenceBand's read on that site's legs (the fill's own at no volume). |
| 806 | 18 | `private double findRho(Traded t, double[] p, double target)` _(in WorldMarket.Base)_ | The freight scale at which the reference city's ceiling over its floor is target, or NaN when none in RHO_MIN..RHO_MAX does. |
| 825 | 4 | `private double ratio(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ |  |
| 833 | 3 | `int ownLevelGood(int gi)` _(in WorldMarket.Base)_ | The good whose price path a good's own part follows: its own, or for a made good with an own part the manufactures index's (machinery's); the good itself where machinery is not modelled. |
| 842 | 16 | `double[] seen(int pg, double[] flat)` _(in WorldMarket.Base)_ | What good pg costs each nation over what it cost it in the base year, from the good's finished prices in flat (goods x nations, as phat): the cheapest maker's mill price landed there, over the same at base-year prices... |
| 860 | 4 | `private static int priceNumber(Nations nations, Good g)` _(in WorldMarket.Base)_ | The price number of a good in a path's price layer (1-based), 0 where it has none. |
| 872 | 8 | `double charge(Good g, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | The charge off a unit of copper in good g, in the copper's base-year price; 0 for a good that carries none. |
| 882 | 3 | `private double levelOf(Nations nations, Good g, int year, int from)` _(in WorldMarket.Base)_ | A modelled good's price level in a year over the base year read, 1 where the good is not modelled. |
| 892 | 15 | `void price(int gi, double[] slice, double[] flat, double[][] cache, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | Makes a made good's price in slice (its makers' mill prices over the base year's; its own solved part on entry, its price on leaving): in each maker's nation the sum of each input's share times what the input costs th... |
| 914 | 11 | `void moveOntoLevel(int gi, double[] slice, double[] lam, int lamAt, double target)` _(in WorldMarket.Base)_ | A solve's start, moved as one onto the year's level: last year's answer left a root off its mean (the anchor) and a made good on its chained price, so every maker's price is scaled by target over the makers' w-weighte... |
| 932 | 14 | `private double off(Traded t, double[] slice, double x, double[] p, double target, Legs legs)` _(in WorldMarket.Base)_ | How far the reference city's band stands off target with the makers' prices (slice) moved as one by exp(x): the log of the band over the band the calibration left (the literals where a side calibrated, 1 in the refere... |
| 957 | 4 | `double anchor(int gi, double[] slice, double[] lam, int lamAt, double levelNow, double xStart)` _(in WorldMarket.Base)_ | A root's anchor (CU1's star 5, spec-world-prices 3.5): after its solve, its makers' prices are moved as one, its supply scale with them (a uniform move with lambda times exp(-(ES + ED) x) is the same equilibrium), unt... |
| 963 | 86 | `double anchorTo(int gi, double[] slice, double[] lam, int lamAt, double target, double xStart, Legs legs)` _(in WorldMarket.Base)_ | The anchor's root-find on a site's legs to a target (the band with nothing traded over the calibration's): anchor's on the reference's, the hold's on the city's own (MA2). |
| 1057 | 6 | `double siteRead(int gi, double[] flat, Legs legs)` _(in WorldMarket.Base)_ | A good's band at a site with nothing traded over the band the calibration left it (the literals, at the reference), as the anchor reads it: a two-sided good's geometric middle, a one-sided good's side, from the good's... |
| 1068 | 9 | `double chainRead(int gi, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | What the chain makes of a made good's band at a site: each input's siteRead there by its share, plus its own part times the level its own part follows (ownLevel, the year's) over the level the literals stand on. |
| 1084 | 6 | `double hold(int gi, double[] slice, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | MA2's hold of a held good in the city's view (WorldMarket.hold): its makers' prices in slice moved as one by the anchor's root-find on the city's own legs until its band there is chainRead's, its inputs read from flat... |
| 1091 | 6 | `private static double median(List<Double> values)` _(in WorldMarket.Base)_ |  |

### THE YEAR'S INPUTS - growth and the price path, from the nations (lines 1102-1137)

| line | len | member | says |
|---:|---:|---|---|
| 1107 | 8 | `static double[] growth(Nations nations, int year, int baseYear, int n)` | Each nation's output in a year over its output in the base year; 1 where either is no number above 0. |
| 1117 | 12 | `static int[] priceIndices(Nations nations, Traded[] traded)` | For each modelled good, its number in the nations' price layer (1-based), 0 where it has none. |
| 1131 | 6 | `static double level(Nations nations, int priceIdx, int year, int baseYear)` | The mean mill price's target in a year over the base year's: the good's real price path, 1 where it has none. |

### THE SOLVE - one good's January, the nations alone (lines 1138-1394)

| line | len | member | says |
|---:|---:|---|---|
| 1143 | 20 | **type** `static final class Work` | One solve's scratch, sized for n nations: reused across goods, never kept. |
| 1152 | 10 | `Work(int n)` _(in WorldMarket.Work)_ |  |
| 1181 | 4 | `static int solve(Traded t, double[] gHat, double[] carve, boolean pin, double level, double tol, double[] phat, double[] lam, i...` | One good's solve, in place: phat[0..n) is each nation's mill price over the base year's and lam[lamAt] the world's supply scale, both the start and the answer. |
| 1195 | 90 | `static int solve(Traded t, double[] gHat, double[] supplyGrowth, double[] carve, boolean pin, double level, double tol, double[...` | The same solve with each maker's supply growth given apart from its nation's output (supplyGrowth, nullable: null is gHat, the nation's output over the base year's; demand reads gHat either way). |
| 1290 | 1 | `static long guards()` | How many times the solve's guard has put an iterate back in this process. |
| 1297 | 97 | **type** `static final class Accel` | Anderson acceleration of a fixed-point iteration x -> g(x): it keeps the last few steps and moves x to the point their linear model says has no residual (the least-squares combination of the last differences), which t... |
| 1305 | 10 | `Accel(int maxDim)` _(in WorldMarket.Accel)_ |  |
| 1316 | 5 | `void reset()` _(in WorldMarket.Accel)_ |  |
| 1323 | 43 | `void mix(double[] x, double[] g, int dim)` _(in WorldMarket.Accel)_ | Replaces x with the next iterate, given g = G(x). |
| 1368 | 25 | `private boolean cholesky(int n)` _(in WorldMarket.Accel)_ | Solves ata gamma = atb for the first n unknowns by Cholesky; false if the matrix is not positive definite. |

### THE MARKET - one city's site, solved year and band (lines 1395-1812)

| line | len | member | says |
|---:|---:|---|---|
| 1400 | 1 | **type** `private record Solved(double[] prices, double[] scales, int[] passes)` | A solved year kept for the next city on the same world: the answer and how many sweeps each good took. |
| 1403 | 1 | **type** `private record SolveKey(Base base, Nations.Path path, long seed, int year, int warmYear, long start)` | What a solve is a function of: the file, the path and seed, the year, and the state it started from (its year and a fingerprint of its bits; -1 and 0 for cold). |
| 1417 | 74 | **type** `static final class Levels` | A water-filling with caps: sinks sorted by netback, best first, each with a slope (tonnes a year per US$ a tonne its netback may fall) and a cap (the most tonnes a year it takes). |
| 1423 | 40 | `Levels(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.Levels)_ |  |
| 1465 | 1 | `double capacity()` _(in WorldMarket.Levels)_ | The most the sinks take together, tonnes a year. |
| 1468 | 13 | `double level(double x)` _(in WorldMarket.Levels)_ | The level at which the sinks take x tonnes a year: the best netback for 0, -infinity past the caps. |
| 1483 | 4 | `double take(int k, double lam)` _(in WorldMarket.Levels)_ | What sink k takes at a level, tonnes a year. |
| 1489 | 1 | `double joinAt(int k)` _(in WorldMarket.Levels)_ | The tonnes a year at which sink k joins the fill. |
| 1496 | 55 | **type** `private static final class Fill` | The city's freight sides of one good at its site. |
| 1510 | 8 | `double[] model(double x, double m)` _(in WorldMarket.Fill)_ | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 1520 | 14 | `double[] buyers(Good g, double unitsPerTonne, int n, double exportUnits)` _(in WorldMarket.Fill)_ | Who took a month's exports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.buyersAt() read (WN6). |
| 1536 | 14 | `double[] sellers(Good g, double unitsPerTonne, int n, double importUnits)` _(in WorldMarket.Fill)_ | Who sold a month's imports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.sellersAt() read (WN6). |
| 1553 | 1 | **type** `record Resolved(double step, double realised, double price, int served, int passes)` | The result of a re-solve (see resolve): the month's step and the nations' answer with the city's tonnes delivered, and the price they were sold at (the served buyers' landed price before the sale, tonne-weighted), in ... |
| 1556 | 1 | **type** `public record Allocation(double[] exportUnitsTo, double[] importUnitsFrom)` | Who took this month's exports and who sold this month's imports, by nation (index nation - 1), in game units. |
| 1576 | 183 | **type** `public static final class Curve` | One good's curve at the city's site, frozen when the fills were last rebuilt (WN6; docs/studies/spec-nations.md 8, the Trade screen's Partners board): everything the screen draws of "where the next tonne goes" - the e... |
| 1585 | 2 | **type** `public record Sink(int supplier, int buyer, double netback, double freight, double buyerPrice, double slope...` _(in WorldMarket.Curve)_ | One sink of the sale side: a binding supplier whose best buyer takes the city's tonnes. |
| 1589 | 2 | **type** `public record Seller(int nation, double mill, double landed, double freight, double slopeUnits, double capU...` _(in WorldMarket.Curve)_ | One seller of the purchase side: a maker landed at the city. |
| 1599 | 1 | **type** `public record Level(double level, int nation, int supplier, int taking)` _(in WorldMarket.Curve)_ | The level of one side at a volume, and the nation that sets it. |
| 1602 | 1 | **type** `public record Point(double share, double units, double net, double world)` _(in WorldMarket.Curve)_ | One point of the chart: a share of the world's use, the same in game units a month, the month's line (netAt) and the world's line with no imports (floorAt(units, 0)). |
| 1611 | 25 | `private Curve(Good good, double sigma, double unitsPerTonne, double worldUse, int n, Fill fill, double[] mill)` _(in WorldMarket.Curve)_ |  |
| 1637 | 1 | `public Good good()` _(in WorldMarket.Curve)_ |  |
| 1640 | 1 | `public double sigma()` _(in WorldMarket.Curve)_ | The price scale: the band's unit is sigma times US$ a tonne. |
| 1643 | 1 | `public double unitsPerTonne()` _(in WorldMarket.Curve)_ | Game units in a tonne. |
| 1646 | 1 | `public double worldUseTonnesYear()` _(in WorldMarket.Curve)_ | The world's use of the good in the year solved: every nation's demand summed (the nations' own, without the city's), tonnes a year. |
| 1649 | 1 | `public double worldUseUnitsMonth()` _(in WorldMarket.Curve)_ | The world's use of the good in game units a month. |
| 1652 | 1 | `public double worldSlope()` _(in WorldMarket.Curve)_ | The world's answer within the year, in the model's own unit: tonnes a year (sold less bought) it takes to move the world price one US$ a tonne. |
| 1655 | 1 | `public double worldSlopeUnits()` _(in WorldMarket.Curve)_ | The world's answer in the screen's units: game units a month (sold less bought) that move the band one unit. |
| 1658 | 1 | `public double shareOfWorldUse(double unitsMonth)` _(in WorldMarket.Curve)_ | A volume in game units a month as a share of the world's use a year (the share points() and the records use). |
| 1661 | 1 | `public double saleCapacityUnits()` _(in WorldMarket.Curve)_ | What the sale side's sinks take together, game units a month (past it the floor is 0). |
| 1664 | 1 | `public double purchaseCapacityUnits()` _(in WorldMarket.Curve)_ | What the purchase side's sellers sell together, game units a month (past it the ceiling is the scarcity bound). |
| 1667 | 1 | `public List<Sink> sinks()` _(in WorldMarket.Curve)_ | The sale side's sinks, best netback first (the order they join). |
| 1670 | 1 | `public List<Seller> sellers()` _(in WorldMarket.Curve)_ | The purchase side's sellers, cheapest landed first (the order they join). |
| 1672 | 1 | `private double tonnes(double units)` _(in WorldMarket.Curve)_ |  |
| 1675 | 4 | `double[] band(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band, {floor, ceiling}: WorldMarket.band()'s own body (it calls this), so the two agree to the bit. |
| 1681 | 3 | `public double netAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | The month's line: what the fills alone net at this volume of exports (the level), before the world's answer; -infinity past every cap, NaN with no buyers. |
| 1686 | 1 | `public double floorAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's floor at last month's exports and imports: exactly band()[0]. |
| 1689 | 1 | `public double ceilingAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's ceiling at last month's exports and imports: exactly band()[1]. |
| 1692 | 3 | `public double worldAnswerAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The world's answer within the year at these volumes, in the band's unit: what floorAt and ceilingAt are both lowered by, (sold - bought) over the world's slope. |
| 1697 | 1 | `public double[] buyersAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Who takes this month's exports, game units by nation (index nation - 1): exactly allocate()'s exportUnitsTo. |
| 1700 | 1 | `public double[] sellersAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | Who sells this month's imports, game units by nation (index nation - 1): exactly allocate()'s importUnitsFrom. |
| 1703 | 8 | `public int buyersTaking(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | How many sinks take at a volume of exports: the first ones in join order whose netback is above the level (the same test buyersAt makes). |
| 1713 | 5 | `public Level levelAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | The level every taking buyer nets at this volume of exports, and the buyer that joined last (what sets the floor). |
| 1720 | 8 | `public Level costLevelAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | The landed cost every taking seller asks at this volume of imports, and the seller that joined last (what sets the ceiling); at 0, the cheapest landed seller. |
| 1730 | 4 | `public List<Sink> nextBuyers(double exportUnitsMonth, int k)` _(in WorldMarket.Curve)_ | The next k buyers not yet taking at this volume of exports, in the order they join, each with the volume (and share of the world's use) it joins at. |
| 1736 | 1 | `public List<Point> points()` _(in WorldMarket.Curve)_ | The chart's grid, POINTS of them. |
| 1743 | 15 | `public List<Point> points(int count)` _(in WorldMarket.Curve)_ | The chart's grid: count points log-spaced in the share of the world's use from POINTS_FROM_SHARE to POINTS_TO_SHARE or the sale side's capacity, whichever is less, each {share, game units a month, the month's line (ne... |
| 1788 | 24 | `public WorldMarket(Base base, Nations nations)` | A market on a Base for a world's nations, standing at the reference city (Halifax, no berth) until it is told where. |

### where the city stands (lines 1813-1864)

| line | len | member | says |
|---:|---:|---|---|
| 1816 | 8 | `public void setSite(double lat, double lon, boolean berth)` | Puts the city at a point (an Earth city), with or without a berth: its host is the owner of the point. |
| 1826 | 9 | `public void setStandIn(long groundSeed, boolean berth)` | Puts the city where a generated world's ground seed says (D23): a coastal nation drawn by its output, at its node, that nation its host. |
| 1837 | 7 | `public void setBerth(boolean berth)` | Gives the city a berth, or takes it away; the legs are worked out again only if that changes it. |
| 1846 | 1 | `public int standIn(long groundSeed)` | The nation a generated world's ground seed stands the city in (D23; see Base.standIn): the one setStandIn uses, 1-based. |
| 1849 | 1 | `public int host()` | The nation the city stands in, 1-based. |
| 1852 | 1 | `public boolean berth()` | Whether the city has a berth. |
| 1861 | 3 | `int baseYearRead()` | The year growth() and level() read as the base (EP1): the trade table's year (Base.baseYear, 2019) on Historical, whose stand-in century holds the file's first year's world, so its founding ratio is what it was; on a ... |

### the January solve (lines 1865-1952)

| line | len | member | says |
|---:|---:|---|---|
| 1877 | 56 | `public void solveYear(int year)` | Solves every good for a year, from the last year solved (or from p-hat = 1 and lambda = 1 for the first), and reads the band structures at the site. |
| 1935 | 1 | `public int solvedYear()` | The year solved, -1 before the first. |
| 1938 | 1 | `public double lastSolveMillis()` | The time the last solveYear took, milliseconds (the cache's answer included). |
| 1941 | 4 | `public int passes(Good g)` | The sweeps a good's last solve took (0 for a good the market does not model or from the cache's answer's own count). |
| 1946 | 6 | `private static long fingerprint(double[] a, double[] b)` |  |

### what a solved year implies: prices, demand, supply, and then at the site the sorted sides (lines 1953-2133)

| line | len | member | says |
|---:|---:|---|---|
| 1955 | 54 | `private void deriveSolution()` |  |
| 2010 | 21 | `private void refill()` |  |
| 2033 | 15 | `private double pairShare(int gi, Traded t, int k, int j)` | The share a supplier k has of buyer j's composite in the solved state (its flow over the buyer's spending on the nations), 0 where the file keeps no pair. |
| 2050 | 83 | `private Fill fill(int gi, double[] p, double[] d, double[] s)` | One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). |

### the hold: the city's view of the manufactures (MA2) (lines 2134-2167)

| line | len | member | says |
|---:|---:|---|---|
| 2149 | 18 | `private void hold()` | Sets the prices the city meets each good's makers at (met): the nations' own (price), but for a HELD good, whose makers' prices the city meets moved as one (Base.hold, the anchor's root-find on the city's own legs, it... |

### the city's month: the fills and the band (lines 2168-2217)

| line | len | member | says |
|---:|---:|---|---|
| 2175 | 5 | `double[] model(int gi, double x, double m)` | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 2191 | 6 | `public double[] band(Good g, double exportUnitsLastMonth, double importUnitsLastMonth)` | The band for a good in the game's money, thousands of world dollars a game unit: {floor, ceiling}, from last month's exports and imports in game units. |
| 2204 | 8 | `public Allocation allocate(Good g, double exportUnits, double importUnits)` | Who took this month's exports and who sold this month's imports, from the same fills at those volumes: the tonnes a binding supplier's sink takes are its slope times what its best buyer's netback leaves over the fill'... |
| 2213 | 4 | `private static void scale(double[] a, double sum, double total)` |  |

### reads for the wiring and the screens (lines 2218-2264)

| line | len | member | says |
|---:|---:|---|---|
| 2221 | 1 | `public boolean trades(Good g)` | Whether the market models this good and the city has a side of it. |
| 2228 | 5 | `public Curve curve(Good g)` | A good's curve at the site (WN6): null for a good the market does not model or one with no price scale, and before a year is solved. |
| 2235 | 1 | `public int nationCount()` | How many nations there are. |
| 2238 | 1 | `public String iso3(int nation)` | A nation's ISO code, 1-based. |
| 2241 | 1 | `public String name(int nation)` | A nation's name. |
| 2244 | 1 | `public double nodeLat(int nation)` | The latitude of a nation's node. |
| 2247 | 1 | `public double nodeLon(int nation)` | The longitude of a nation's node. |
| 2250 | 5 | `public double millPrice(Good g, int nation)` | A nation's mill price for a good in the game's money (sigma times the model's), NaN for a nation that makes none or a good not modelled. |
| 2257 | 7 | `public double buyerPrice(Good g, int nation)` | What the cheapest landed seller asks a nation's buyers for a good, in the game's money; NaN where none reaches. |

### the save (lines 2265-2336)

| line | len | member | says |
|---:|---:|---|---|
| 2268 | 1 | `public double[] savedPrices()` | Every modelled good's mill prices over the base year's, dense, good-major (goods x nations): what the save keeps of the solve. |
| 2271 | 1 | `public double[] savedScales()` | Every modelled good's supply scale, in the same order. |
| 2282 | 35 | `public double[] lnTermsOfTrade()` | Each nation's terms of trade in the year solved, in logs against the base year (index nation - 1; WN4, spec-exchange-rates 3.7): the log of its export price index over its import price index. |
| 2322 | 14 | `public boolean restore(int year, double[] prices, double[] scales)` | Restores a solved year from what the save kept, deriving everything without solving: the bands and allocations are bit for bit what the solve gave. |

### FOR THE CHECK - what a harness reads that the game does not (lines 2337-2537)

| line | len | member | says |
|---:|---:|---|---|
| 2341 | 1 | `Base base()` |  |
| 2344 | 1 | `int indexOf(Good g)` | A good's index among the modelled, -1 if none. |
| 2347 | 1 | `double[] phat(int gi)` | A good's mill prices over the base year's, as solved. |
| 2349 | 1 | `double lambda(int gi)` |  |
| 2351 | 1 | `double[] gHat()` |  |
| 2354 | 1 | `double levelTarget(int gi)` | The mean mill price's target for a good this year. |
| 2357 | 1 | `double[] supply(int gi)` | A good's makers' supply this year, tonnes a year, a copy: what they sell at the solved price, a root's as the solve has it. |
| 2360 | 1 | `double charge(Good g)` | The charge this year's copper carries into a good (Base.charge): 0 for a good that carries none. |
| 2363 | 1 | `double ownLevelTarget(int gi)` | The level of the price path a good's own part follows this year (the manufactures index's for a made good with an own part): the target of its solve. |
| 2366 | 1 | `double anchorTarget(int gi)` | The level a root's reference band is anchored to this year: its path's level over the level the literals stand on. |
| 2369 | 1 | `int muv()` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled. |
| 2372 | 1 | `double demand(int gi, int nation)` | A nation's use of a good this year (1-based), tonnes a year. |
| 2375 | 5 | `double worldUse(int gi)` | The world's use of a good this year, tonnes a year. |
| 2382 | 5 | `double[] extremes(int gi)` | A good's city-side figures: {first netback, cheapest landed cost, the world's slope}, US$ a tonne and tonnes a year per US$ a tonne. |
| 2389 | 11 | `double[][] sellers(int gi, double x)` | The sinks the fill at x tonnes a year serves, in the order they join: rows of {the best buyer's nation (1-based), tonnes a year, its netback before the sale, the level at the end of the fill (-infinity past every cap)... |
| 2402 | 7 | `double[][] sellSide(int gi)` | A good's sinks at the site by netback, best first: {the best buyer's nation (1-based), slope (tonnes a year per US$ a tonne), its netback US$ a tonne, the binding supplier's nation, cap tonnes a year}. |
| 2411 | 7 | `double[][] buySide(int gi)` | A good's makers at the site by landed cost, cheapest first: {nation (1-based), slope, landed cost US$ a tonne, cap tonnes a year}. |
| 2420 | 5 | `double[] capacities(int gi)` | What all a good's sinks take together at the site, and all its sellers sell: {tonnes a year, tonnes a year}. |
| 2427 | 5 | `static void forgetSolves()` | Forgets the solved years every market shares, so the next solve is a fresh one (a harness proves a solve repeats itself, not that the cache does). |
| 2434 | 5 | `void holdChain(boolean on)` | For the check: whether the city's view holds the HELD goods (MA2), so a harness can read the market as before it beside the hold; true unless told. |
| 2441 | 1 | `double siteRead(int gi)` | A good's band at the city's site with nothing traded over its literals', as the hold reads it, in the city's view (a held good as held). |
| 2444 | 1 | `double chainRead(int gi)` | What the chain makes of a made good's band at the city's site this year, its inputs read in the city's view (Base.chainRead, its own part on the year's level). |
| 2447 | 4 | `double heldMove(int gi)` | A good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read. |
| 2452 | 4 | `private double[] view()` |  |
| 2458 | 12 | `double servedPrice(int gi, double x)` | The landed price at the buyers the fill at x tonnes a year serves, before the sale, weighted by the tonnes; the best buyer's where it sells nothing. |
| 2472 | 6 | `double joinsAt(int gi, int nation)` | The tonnes a year of sales at which the fill reaches a nation's buyers (1-based; it reaches them through the best buyer of their binding supplier), or NaN if it never does. |
| 2485 | 52 | `Resolved resolve(int gi, double x)` | The check's re-solve of the month's step: the fill at x tonnes a year sold, then the nations' solve again with the tonnes the fill delivers taken out of their buyers' demand (their spending on the nations' goods P-hat... |

### SORTING - indices by a key, stable, no boxing (lines 2538-2573)

| line | len | member | says |
|---:|---:|---|---|
| 2543 | 3 | `static void sortBy(int[] idx, int len, double[] key, boolean descending)` | Sorts idx[0..len) by key[idx], descending or ascending; equal keys keep the order they were given in. |
| 2547 | 22 | `private static void mergeSort(int[] a, int[] tmp, int lo, int hi, double[] key, boolean desc)` |  |
| 2570 | 3 | `private static boolean before(double[] key, int x, int y, boolean desc)` |  |

