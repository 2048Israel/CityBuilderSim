# WorldMarket.java - 3,357 lines · 202 methods · 47 constants · model

`ham/citybuildersim/WorldMarket.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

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

**Uses:** [Good](Good.md) (49), [Nations](Nations.md) (19), [WorldData](WorldData.md) (17), [WorldChain](WorldChain.md) (3), [World](World.md) (3), [Freight](Freight.md) (1), [PriceLevel](PriceLevel.md) (1)

**Used by (21):** [CallPartners](CallPartners.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DenominationCheck](DenominationCheck.md), [ForeignCheck](ForeignCheck.md), [Game](Game.md), [GlobeCheck](GlobeCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [MapView](MapView.md), [Markets](Markets.md), [MonetaryCheck](MonetaryCheck.md), [PartnerCallsCheck](PartnerCallsCheck.md), [PartnerTrade](PartnerTrade.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [WorldChain](WorldChain.md), [WorldMarketCheck](WorldMarketCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 67 | THE DIALS - each with its source: (est.) is the game's estimate |
| 194 | THE MATH - StrictMath, so a solve is the same on every machine |
| 201 | A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration |
| 347 | THE LEGS - the city's freight to the nations, from where it stands |
| 357 | THE BASE - the file's, immutable, once a process |
| 524 | · what a caller reads |
| 600 | · places |
| 699 | · the calibration |
| 991 | · the chain's January (CU2; docs/studies/spec-world-prices.md 3) |
| 1215 | · the hold (MA2; docs/studies/manufacturing-margin.md 7.3) |
| 1267 | THE YEAR'S INPUTS - growth and the price path, from the nations |
| 1303 | THE SOLVE - one good's January, the nations alone |
| 1594 | THE MARKET - one city's site, solved year and band |
| 2506 | · where the city stands |
| 2558 | · the January solve |
| 2646 | · what a solved year implies: prices, demand, supply, and then at the site the sorted sides |
| 2846 | · the hold: the city's view of the manufactures (MA2) |
| 2880 | · the city's month: the fills and the band |
| 2989 | · reads for the wiring and the screens |
| 3036 | · the save |
| 3108 | FOR THE CHECK - what a harness reads that the game does not |
| 3322 | SORTING - indices by a key, stable, no boxing |

## Enum constants

| line | constant | says |
|---:|---|---|
| 185 | `WorldMarket.Fit.CALIBRATED` | Both sides are the city's and both literals are met exactly. |
| 187 | `WorldMarket.Fit.ONE_SIDED` | The city has one side of it; the freight scale is its class's median and the price scale meets that side. |
| 189 | `WorldMarket.Fit.CLASS_MEDIAN` | Two sides but no freight scale reproduces their ratio; the class median stands and the price scale meets the ceiling. |
| 191 | `WorldMarket.Fit.NONE` | The city has neither side (or the world lacks the good): nothing to read. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `WorldMarket.SOLVE_TOL` | `1e-4` | How close every maker's sales must come to its supply, and the price index to its path, for a January to stop: 0.01% (spec-nations 4.3). |
| 75 | `WorldMarket.SOLVE_MAX_PASSES` | `2_000` | The most sweeps a good's January takes before it stops and says so in the log. |
| 78 | `WorldMarket.SUPPLY_ELASTICITY` | `.4` | Supply's elasticity to a maker's own mill price (est.: the nations prototype's ES). |
| 81 | `WorldMarket.DEMAND_ELASTICITY` | `.5` | Demand's elasticity to a buyer's price index (est.: the nations prototype's ED). |
| 84 | `WorldMarket.HOME_KM` | `300` | A nation's haul to itself, km by land, no handling: the city's leg to its host (est.: the prototype's). |
| 87 | `WorldMarket.ENTRY_NODES` | `6` | How many other nations' nodes, nearest by great circle, a city can enter the world through, besides its host. |
| 90 | `WorldMarket.MAX_LAND_KM` | `2_500` | The farthest, by great circle, a node is reached by land from the city, km; a city with a berth reaches a coastal node by sea at any distance (est.). |
| 93 | `WorldMarket.REFERENCE_LAT` | `44.65, REFERENCE_LON = - 63.57` | The reference city's place, Halifax: where the game's literals are the world's prices (D12). |
| 96 | `WorldMarket.REFERENCE_YEAR` | `2025` | The year the literals are set in (the Historical path's last year of data, seed-free). |
| 99 | `WorldMarket.SOLVES_KEPT` | `64` | The solved years kept in the process-wide cache, so harness cities on one world share a January. |
| 102 | `WorldMarket.BASE_MS` | `2_000` | The Base on the full file, read and calibrated, takes at most this many milliseconds. |
| 105 | `WorldMarket.SOLVE_COLD_MS` | `600` | The founding solve (the calendar's first year, every good, from p-hat = 1) takes at most this many milliseconds. |
| 108 | `WorldMarket.SOLVE_WARM_MS` | `60` | A January (every good, from last year's answer) takes at most this many milliseconds. |
| 111 | `WorldMarket.BAND_MONTH_US` | `200` | A month's bands for every good take at most this many microseconds. |
| 114 | `WorldMarket.ACCEL_MEMORY` | `5` | The steps Anderson's acceleration remembers: the solve is a fixed-point iteration that closes about a tenth of its distance a pass, and the last few steps tell it where it is going. |
| 117 | `WorldMarket.ACCEL_BACK` | `10` | The solve forgets what the acceleration remembers when a pass's worst error is this many times the pass before's (the model has stopped being linear there). |
| 120 | `WorldMarket.SHARE_FLOOR` | `1e-3` | The least share of a buyer's composite a binding supplier is taken to have, so that a supplier that sells the buyer next to nothing does not make its sink's slope infinite (est.). |
| 123 | `WorldMarket.MAX_STEP` | `1` | The most a maker's log price moves in one pass, whatever its imbalance (a factor of e: the first passes of a cold solve start far away). |
| 126 | `WorldMarket.RESOLVE_TOL` | `1e-7` | The tolerance of the re-solve the check judges the month's step against (the nations' solve with the city's tonnes delivered). |
| 129 | `WorldMarket.RESOLVE_FLOOR` | `1e-6` | The least share of a buyer's demand a delivered city can leave to the nations in the re-solve (a floor, so spending stays above zero). |
| 132 | `WorldMarket.SALE_SOLVE_TOL` | `1e-11` | Counterfactual prices converge more tightly than a January so nearly unaffected suppliers do not move with its residual error. |
| 134 | `WorldMarket.SALE_RESPONSES_KEPT` | `64` | A snapshot remembers at most this many coupled sale responses, including a screen's complete default grid. |
| 136 | `WorldMarket.SALE_ROUTE_PASSES` | `32` | At most this many projected Newton attempts seek a cap-aware competitive allocation; the residual remains independently inspectable. |
| 138 | `WorldMarket.SALE_ROUTE_DAMPING` | `.5` | A routing line search halves a rejected tangent update by this factor. |
| 140 | `WorldMarket.SALE_ROUTE_TOL` | `1e-10` | The largest feasible netback gain, as a share of this sale's quoted value, allowed when routing converges. |
| 143 | `WorldMarket.RHO_MIN` | `1e-5, RHO_MAX = 1e5` | The range the freight scale is looked for in, a multiple of the file's reference freight (the scan then bisects between two neighbours). |
| 146 | `WorldMarket.RHO_SCAN` | `80, RHO_BISECT = 200` | The scan's steps across RHO_MIN to RHO_MAX, and the bisection's cap. |
| 149 | `WorldMarket.PHI_FALLBACK` | `1` | The freight scale a world with no good that calibrates stands on (est.: the file's reference freight as it is). |
| 152 | `WorldMarket.CHARGE_LITERAL` | `.054` | The two charges the literals were set on (treatment and refining), over that year's copper price: 2024's benchmark over 2024's price (CU1 section 5; call star 6 (a)). |
| 155 | `WorldMarket.REFINING_PART` | `.36` | The refining charge's part of the two charges (2024's benchmark: 8.0 of 22.2 cents a pound); anode carries this part, concentrate both. |
| 158 | `WorldMarket.CHARGE_LEAVES` | `.05` | The least a charge leaves of the copper in a good (a charge is taken off the copper's cost before the floor). |
| 161 | `WorldMarket.PRICE_FLOOR` | `1e-6` | The least a made good's price ratio may be: a price is floored above zero. |
| 164 | `WorldMarket.ANCHOR_TOL` | `1e-10` | The anchor's root-find stops within this of its target, in logs, or after ANCHOR_READS reads of the reference band, whichever comes first. |
| 167 | `WorldMarket.ANCHOR_READS` | `40` | The most reads of the reference band one root's anchor takes. |
| 170 | `WorldMarket.ANCHOR_OPEN_STEPS` | `12` | The most steps the anchor takes while its bracket is open, each at most ANCHOR_STEP in the log of the move. |
| 173 | `WorldMarket.ANCHOR_STEP` | `3` | The most the anchor moves the prices in one step of its search, in logs (a factor of e cubed). |
| 176 | `WorldMarket.ANCHOR_LOW` | `- 50` | What the anchor's search reads where the band's side is not above 0 (a price below its freight): this far below the target, in logs, so the prices are moved up. |
| 179 | `WorldMarket.HELD` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(Good.FABRICATED_ST...` | The manufactured goods held to their chain at the city's site each January (MA2; MA1's star 4, docs/studies/manufacturing-margin.md 7.3): what Manufacturing and Automotive make. |
| 368 | `WorldMarket.Base.LOADED` | `new HashMap<>()` |  |
| 369 | `WorldMarket.Base.OF` | `new IdentityHashMap<>()` |  |
| 1265 | `WorldMarket.STAND_IN` | `0x57A4D1` | Draws a stand-in's nation (Nations.scramble's "what"). |
| 1486 | `WorldMarket.GUARDS` | `new java.util.concurrent.atomic.AtomicLong()` | How many passes the solve's guard has put back, this process (see solve): 0 on a solve that never left the numbers. |
| 1604 | `WorldMarket.SOLVES` | `new LinkedHashMap<>(16,.75f, true) { @ Override protected boolean removeEldes...` |  |
| 2199 | `WorldMarket.Curve.POINTS_FROM_SHARE` | `1e-5` | Where the points() grid starts, as a share of the world's use of the good a year (WN6). |
| 2201 | `WorldMarket.Curve.POINTS_TO_SHARE` | `.30` | Where the points() grid stops at the latest, as a share of the world's use a year: sooner if the sale side's caps end first (WN6). |
| 2203 | `WorldMarket.Curve.POINTS` | `48` | How many points() draws (WN6: the chart's resolution). |
| 2956 | `WorldMarket.SCARCITY_MULTIPLE` | `4` | Where the ceiling stops when the city buys more than every seller makes, as a multiple of the cheapest landed cost: past every cap the fill has no level (infinity), and a market's strike needs a finite ceiling. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 211 | `final Good good` |  |
| 212 | `final String key, goodClass` |  |
| 213 | `final int number, n` |  |
| 214 | `final double eps, unitsPerTonne` |  |
| 216 | `final double[] v` | Each maker's base-year US$ a tonne; old files and incomplete export weights use the good's global value. |
| 217 | `final double[] make, use, ownX, ownPi` |  |
| 218 | `final int[] sStart, sBuyer, bStart, bMaker` |  |
| 219 | `final double[] sX, sPi, bX, bPi` |  |
| 220 | `final boolean sellerValues` |  |
| 221 | `final int[] makers, users` |  |
| 222 | `final double[] w, s0, d0` |  |
| 223 | `double sigma` |  |
| 224 | `Fit fit` |  |
| 226 | `double refFloor` | The reference city's floor and ceiling in the game's money, 2025, as the calibration left them. |
| 371 | `final int n` |  |
| 372 | `final String[] iso, name` |  |
| 373 | `final double[] lat, lon, baseOutput` |  |
| 374 | `final boolean[] landlocked` |  |
| 375 | `final int baseYear` |  |
| 377 | `final int standInYears` | The years the reader made before the file's first (WorldData.standInYears()): 100 for the full file. |
| 378 | `final double radius, seaUsd, landUsd, handlingUsd, landDetour, seaDetour` |  |
| 380 | `final double[] freight` | US$ a tonne between nations, row-major (from * n + to), 0 on the diagonal. |
| 382 | `final int[] areaSeller` | For an owner number above n (an area), the nation that sells its land, 1-based, or 0. |
| 383 | `final Traded[] traded` |  |
| 384 | `final int[] indexOf` |  |
| 386 | `final WorldChain chain` | The chain: which goods are made of which, their shares, and the order the January solves them in (CU2). |
| 388 | `final int muv` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled: a made good's own part follows its price path. |
| 390 | `final boolean costChain` | Seller-valued files price a recipe in one currency; the legacy file keeps its original index arithmetic. |
| 392 | `final double[] conversion` | Reference conversion (or a series good's quality factor), calibrated with its actual freight, never a seller's export unit value. |
| 394 | `final double[] quoteBasis` | A one-sided reference quote's delivery/netback basis, in calibrated money: fixed freight is not conversion and does not follow MUV. |
| 400 | `double[] refLevel, plainPhi, plainSigma` | What the calibration leaves for the January's anchor and charge: each good's Historical price level in REFERENCE_YEAR over the base year (the level the literals stand on), the same for copper and for the manufactures ... |
| 401 | `Fit[] plainFit` |  |
| 402 | `double refCopper` |  |
| 403 | `final int refHost` |  |
| 404 | `final Legs reference` |  |
| 405 | `final long buildMillis` |  |
| 406 | `private final WorldData owners` |  |
| 407 | `private final Map<Good, Double> exportLiterals` |  |
| 409 | `final int[] fits` | How many goods calibrated, and how many were one-sided, fell back to the class median, or have no side. |
| 411 | `private double[] commodity` | Each nation's commodity share of exports (commodityShare), worked on first use. |
| 1309 | `final double[] u, a, phi, h, x, g, lnMake, clearing` |  |
| 1310 | `final boolean[] spendingFloor` |  |
| 1311 | `final Accel accel` |  |
| 1313 | `double[] good` | The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). |
| 1314 | `boolean have` |  |
| 1316 | `double worst, levelError` | The worst clearing error and the level error at the last pass, for the log. |
| 1497 | `final int m` |  |
| 1498 | `final double[][] dF, dG` |  |
| 1499 | `final double[] fPrev, gPrev, f, gamma, atb` |  |
| 1500 | `final double[][] ata` |  |
| 1501 | `int cols, next` |  |
| 1502 | `boolean have` |  |
| 1617 | `final int len` |  |
| 1618 | `final double[] net, slope, cap` |  |
| 1619 | `private final int[] joinEvent` |  |
| 1620 | `private final double[] evLam, evT, evSm, evSmn, evSc` |  |
| 1824 | `final Traded t` |  |
| 1825 | `final int n` |  |
| 1826 | `final double phi, lambda` |  |
| 1827 | `final double[] growth, supplyGrowth, start, demand, elastic, fc, fp, cityBuyer` |  |
| 1828 | `private SaleZero zero` |  |
| 2078 | `double[] buyerPrice, nationsBuyer` | What the cheapest landed seller asks each buyer, as the city's fills read it; nationsBuyer the nations' own (the same but for a held good, MA2). |
| 2079 | `double slope` |  |
| 2080 | `int ns, nb` |  |
| 2081 | `int[] sNation, sBuyer, bNation` |  |
| 2082 | `Levels sell, buy` |  |
| 2083 | `SaleKernel kernel` |  |
| 2084 | `private final Map<Double, SaleReply> responses` |  |
| 2223 | `private final Good good` |  |
| 2224 | `private final double sigma, unitsPerTonne, worldUse` |  |
| 2225 | `private final int n` |  |
| 2226 | `private final Fill fill` |  |
| 2227 | `private final List<Sink> sinks` |  |
| 2228 | `private final List<Seller> sellers` |  |
| 2453 | `private final Base base` |  |
| 2454 | `private final Nations nations` |  |
| 2455 | `private final int n, goodCount` |  |
| 2456 | `private final int[] priceIdx` |  |
| 2457 | `private final Work work` |  |
| 2458 | `private double[] phat, lambda, gHat` |  |
| 2459 | `private int[] passes` |  |
| 2460 | `private int year` |  |
| 2461 | `private long solveNanos` |  |
| 2462 | `private double[][] price, demand, supply, elastic, aSolved, phiSolved` |  |
| 2463 | `private Fill[] fills` |  |
| 2464 | `private boolean fillsFresh` |  |
| 2466 | `private volatile Curve[] curves` | Each good's curve (null for a good with no price scale), rebuilt with the fills and published through this field for the screen's thread (WN6). |
| 2468 | `private double siteLat` |  |
| 2469 | `private boolean berth` |  |
| 2470 | `private Legs legs` |  |
| 2472 | `private boolean holds` | Whether the city's view holds the HELD goods to their chain (MA2): always, but for the check's reading as before it (holdChain). |
| 2474 | `private double[][] met` | The mill prices the city meets each good's makers at (US$ a tonne, as price): price itself but for a held good (hold). |
| 2476 | `private double[] heldView` | The city's view of every good's prices over the base year's (goods x nations, as phat), the held goods moved; null where nothing is held. |
| 2478 | `private double[] heldMove` | Each good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read at the site. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 3293 | **type** `public final class WorldMarket` | The world market: each traded good's price in each of the 196 nations on a smooth spatial equilibrium (a CES gravity model), solved once a year, and the band the city sees in it - the import ceiling it pays and the ex... |

### THE DIALS - each with its source: (est.) is the game's estimate (lines 67-193)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 10 | **type** `public enum Fit` | How a good came by its price scale and freight scale. |

### THE MATH - StrictMath, so a solve is the same on every machine (lines 194-200)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 1 | `private static double exp(double x)` |  |
| 199 | 1 | `private static double log(double x)` |  |

### A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration (lines 201-346)

| line | len | member | says |
|---:|---:|---|---|
| 210 | 136 | **type** `static final class Traded` | One traded good as the file gives it, copied into arrays: the kept pairs by seller (sStart, sBuyer, sX, sPi) and by buyer (bStart, bMaker, bPi), the own pair apart (ownX, ownPi), make and use thousand US$ of the base ... |
| 228 | 92 | `private Traded(WorldData data, int number, Good good, int n)` _(in WorldMarket.Traded)_ |  |
| 322 | 8 | `double received(int j, double[] a, double[] phat, int from)` _(in WorldMarket.Traded)_ | Tonnes buyer j receives for one unit of its exact-hat spending factor, at each seller's current mill price. |
| 332 | 13 | `static Traded of(WorldData data, int number, int n)` _(in WorldMarket.Traded)_ | The good as the file has it, or null when it is not one the market models (a key that is no Good, a unit value or units a tonne that is no number above 0, no maker or no user). |

### THE LEGS - the city's freight to the nations, from where it stands (lines 347-356)

| line | len | member | says |
|---:|---:|---|---|
| 355 | 1 | **type** `record Legs(int host, boolean berth, double[] fc, double[] fp)` | What a site's freight comes to: its host nation (1-based), whether it has a berth, fc[j] the US$ a tonne from the city to nation j (the cheapest way in), and fp[k * n + j] the nations' freight in the city's view, min(... |

### THE BASE - the file's, immutable, once a process (lines 357-1266)

| line | len | member | says |
|---:|---:|---|---|
| 367 | 896 | **type** `public static final class Base` | What the file is to the market, copied into arrays: the nations and their nodes, the freight in US$ a tonne, every traded good's pairs and its calibration. |
| 414 | 11 | `public static synchronized Base load(Path file) throws IOException` _(in WorldMarket.Base)_ | Reads the file and keeps it open (the host lookups need it); one Base per file path, size and time, for the process. |
| 427 | 10 | `public static Base of(WorldData data)` _(in WorldMarket.Base)_ | A Base from an open file, one per file object for the process. |
| 438 | 3 | `private Base(WorldData data, long t0)` _(in WorldMarket.Base)_ |  |
| 443 | 3 | `static Base withExportLiteral(WorldData data, Good good, double literal)` _(in WorldMarket.Base)_ | A private calibration with one quoted literal changed; it never changes Good or enters either Base cache. |
| 447 | 68 | `private Base(WorldData data, long t0, Map<Good, Double> exportLiterals)` _(in WorldMarket.Base)_ |  |
| 516 | 7 | `private static double dial(WorldData data, String name, double fallback)` _(in WorldMarket.Base)_ |  |
| 527 | 1 | `public int nationCount()` _(in WorldMarket.Base)_ | How many nations there are (the file's N). |
| 530 | 5 | `public List<Good> goods()` _(in WorldMarket.Base)_ | The goods the market models, in the file's order. |
| 537 | 4 | `public boolean trades(Good g)` _(in WorldMarket.Base)_ | Whether the file has this good, traded, scaled, and the city has a side of it to trade. |
| 543 | 4 | `public Fit fit(Good g)` _(in WorldMarket.Base)_ | How a good's scales were set. |
| 549 | 4 | `public double sigma(Good g)` _(in WorldMarket.Base)_ | A good's price scale: thousands of world dollars a game unit for a dollar a tonne; NaN for a good the market does not model. |
| 555 | 4 | `public double phi(Good g)` _(in WorldMarket.Base)_ | A good's freight scale: the multiple of the file's reference freight the city's view of it uses. |
| 561 | 4 | `public double referenceFloor(Good g)` _(in WorldMarket.Base)_ | The reference city's floor, 2025, Historical, in the game's money: the literal export price for a good that calibrated. |
| 567 | 4 | `public double referenceCeiling(Good g)` _(in WorldMarket.Base)_ | The reference city's ceiling likewise. |
| 577 | 16 | `public synchronized double commodityShare(int nation)` _(in WorldMarket.Base)_ | The share of a nation's base-year exports, by value, that are goods of the class "bulk" (the file's goods layer: bulk, processed, made): what a commodity currency's terms of trade pass into its money (WN4; spec-exchan... |
| 595 | 1 | `public long buildMillis()` _(in WorldMarket.Base)_ | The time the Base took to build, milliseconds. |
| 598 | 1 | `public int referenceHost()` _(in WorldMarket.Base)_ | The nation the reference city (Halifax) stands in, 1-based. |
| 603 | 7 | `double gc(double lat1, double lon1, double lat2, double lon2)` _(in WorldMarket.Base)_ | The great circle distance in km between two points. |
| 612 | 12 | `int nearest(double la, double lo)` _(in WorldMarket.Base)_ | The nation whose node is nearest a point, 1-based. |
| 626 | 11 | `public int hostOf(double la, double lo)` _(in WorldMarket.Base)_ | The host of a site: the owner of the point when that is a nation, the nation that sells an area's land when it is one, else the nation with the nearest node (1-based). |
| 642 | 17 | `public int standIn(long groundSeed)` _(in WorldMarket.Base)_ | A generated world's stand-in (D23): a coastal nation drawn by the seed, weighted by its output in the base year, which is where the world's trade is (a uniform draw lands on a remote island one time in five). |
| 661 | 37 | `Legs legs(double la, double lo, boolean berth, int host)` _(in WorldMarket.Base)_ | The legs of a site at (la, lo) in a host nation, with or without a berth (see Legs). |
| 713 | 69 | `private void calibrate(WorldData data)` _(in WorldMarket.Base)_ | Sets every good's (sigma, phi): the reference city (Halifax, no berth) in REFERENCE_YEAR on the Historical path, trading nothing, sees floor = the literal export price and ceiling = the literal import price. |
| 783 | 4 | `private static double middle(Good g)` _(in WorldMarket.Base)_ |  |
| 789 | 78 | `private void calibrateCosts(Nations hist, double[] growth, double[][] plain, Work work)` _(in WorldMarket.Base)_ | Calibrate the conversion and freight, with the recipe's physical input bill already in the upstream goods' calibrated money. |
| 869 | 12 | `private int[] setting(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | The makers setting a zero-volume floor and ceiling, and the floor's buyer. |
| 883 | 16 | `private void fit(Traded t, double[] p)` _(in WorldMarket.Base)_ | One good's fit on its reference prices p (US$ a tonne): both sides calibrate its freight scale, one side leaves it to the class's median, none leaves it nothing. |
| 904 | 34 | `private void scale(double[][] kept)` _(in WorldMarket.Base)_ | Every good's freight scale where it has none (its class's median of the goods that calibrated, the overall median where its class has none), then its price scale and the reference floor and ceiling, from the reference... |
| 940 | 1 | `double[] referenceBand(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ | The reference city's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p (makers' mill prices): the best netback and the cheapest landed cost, with nothing traded. |
| 943 | 22 | `double[] bandAt(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | A site's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p, with nothing traded: referenceBand's read on that site's legs (the fill's own at no volume). |
| 967 | 18 | `private double findRho(Traded t, double[] p, double target)` _(in WorldMarket.Base)_ | The freight scale at which the reference city's ceiling over its floor is target, or NaN when none in RHO_MIN..RHO_MAX does. |
| 986 | 4 | `private double ratio(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ |  |
| 994 | 3 | `int ownLevelGood(int gi)` _(in WorldMarket.Base)_ | The good whose price path a good's own part follows: its own, or for a made good with an own part the manufactures index's (machinery's); the good itself where machinery is not modelled. |
| 1003 | 16 | `double[] seen(int pg, double[] flat)` _(in WorldMarket.Base)_ | What good pg costs each nation from its finished prices in flat (goods x nations, as phat): on seller-valued files its cheapest landed quote in calibrated money over the literal mid-band price. |
| 1021 | 4 | `private static int priceNumber(Nations nations, Good g)` _(in WorldMarket.Base)_ | The price number of a good in a path's price layer (1-based), 0 where it has none. |
| 1033 | 8 | `double charge(Good g, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | The charge off a unit of copper in good g, in the copper's base-year price; 0 for a good that carries none. |
| 1043 | 3 | `private double levelOf(Nations nations, Good g, int year, int from)` _(in WorldMarket.Base)_ | A modelled good's price level in a year over the base year read, 1 where the good is not modelled. |
| 1055 | 17 | `void price(int gi, double[] slice, double[] flat, double[][] cache, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | Makes a made good's price in slice (its makers' mill prices over the base year's; its own solved part on entry, its price on leaving): in each maker's nation the sum of each input's share times what the input costs th... |
| 1079 | 11 | `void moveOntoLevel(int gi, double[] slice, double[] lam, int lamAt, double target)` _(in WorldMarket.Base)_ | A solve's start, moved as one onto the year's level: last year's answer left a root off its mean (the anchor) and a made good on its chained price, so every maker's price is scaled by target over the makers' w-weighte... |
| 1097 | 14 | `private double off(Traded t, double[] slice, double x, double[] p, double target, Legs legs)` _(in WorldMarket.Base)_ | How far the reference city's band stands off target with the makers' prices (slice) moved as one by exp(x): the log of the band over the band the calibration left (the literals where a side calibrated, 1 in the refere... |
| 1122 | 4 | `double anchor(int gi, double[] slice, double[] lam, int lamAt, double levelNow, double xStart)` _(in WorldMarket.Base)_ | A root's anchor (CU1's star 5, spec-world-prices 3.5): after its solve, its makers' prices are moved as one, its supply scale with them (a uniform move with lambda times exp(-(ES + ED) x) is the same equilibrium), unt... |
| 1128 | 86 | `double anchorTo(int gi, double[] slice, double[] lam, int lamAt, double target, double xStart, Legs legs)` _(in WorldMarket.Base)_ | The anchor's root-find on a site's legs to a target (the band with nothing traded over the calibration's): anchor's on the reference's, the hold's on the city's own (MA2). |
| 1222 | 6 | `double siteRead(int gi, double[] flat, Legs legs)` _(in WorldMarket.Base)_ | A good's band at a site with nothing traded over the band the calibration left it (the literals, at the reference), as the anchor reads it: a two-sided good's geometric middle, a one-sided good's side, from the good's... |
| 1233 | 9 | `double chainRead(int gi, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | What the chain makes of a made good's band at a site: each input's siteRead there by its share, plus its own part times the level its own part follows (ownLevel, the year's) over the level the literals stand on. |
| 1249 | 6 | `double hold(int gi, double[] slice, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | MA2's hold of a held good in the city's view (WorldMarket.hold): its makers' prices in slice moved as one by the anchor's root-find on the city's own legs until its band there is chainRead's, its inputs read from flat... |
| 1256 | 6 | `private static double median(List<Double> values)` _(in WorldMarket.Base)_ |  |

### THE YEAR'S INPUTS - growth and the price path, from the nations (lines 1267-1302)

| line | len | member | says |
|---:|---:|---|---|
| 1272 | 8 | `static double[] growth(Nations nations, int year, int baseYear, int n)` | Each nation's output in a year over its output in the base year; 1 where either is no number above 0. |
| 1282 | 12 | `static int[] priceIndices(Nations nations, Traded[] traded)` | For each modelled good, its number in the nations' price layer (1-based), 0 where it has none. |
| 1296 | 6 | `static double level(Nations nations, int priceIdx, int year, int baseYear)` | The mean mill price's target in a year over the base year's: the good's real price path, 1 where it has none. |

### THE SOLVE - one good's January, the nations alone (lines 1303-1593)

| line | len | member | says |
|---:|---:|---|---|
| 1308 | 23 | **type** `static final class Work` | One solve's scratch, sized for n nations: reused across goods, never kept. |
| 1318 | 12 | `Work(int n)` _(in WorldMarket.Work)_ |  |
| 1349 | 4 | `static int solve(Traded t, double[] gHat, double[] carve, boolean pin, double level, double tol, double[] phat, double[] lam, i...` | One good's solve, in place: phat[0..n) is each nation's mill price over the base year's and lam[lamAt] the world's supply scale, both the start and the answer. |
| 1363 | 103 | `static int solve(Traded t, double[] gHat, double[] supplyGrowth, double[] carve, boolean pin, double level, double tol, double[...` | The same solve with each maker's supply growth given apart from its nation's output (supplyGrowth, nullable: null is gHat, the nation's output over the base year's; demand reads gHat either way). |
| 1468 | 16 | `static double physicalDiagonal(Traded t, int i, double[] phat, double[] a, double[] phi, double[] h, double[] before, double[] ...` | Derivative of a maker's log clearing residual with respect to its log price, including every physically carved buyer. |
| 1489 | 1 | `static long guards()` | How many times the solve's guard has put an iterate back in this process. |
| 1496 | 97 | **type** `static final class Accel` | Anderson acceleration of a fixed-point iteration x -> g(x): it keeps the last few steps and moves x to the point their linear model says has no residual (the least-squares combination of the last differences), which t... |
| 1504 | 10 | `Accel(int maxDim)` _(in WorldMarket.Accel)_ |  |
| 1515 | 5 | `void reset()` _(in WorldMarket.Accel)_ |  |
| 1522 | 43 | `void mix(double[] x, double[] g, int dim)` _(in WorldMarket.Accel)_ | Replaces x with the next iterate, given g = G(x). |
| 1567 | 25 | `private boolean cholesky(int n)` _(in WorldMarket.Accel)_ | Solves ata gamma = atb for the first n unknowns by Cholesky; false if the matrix is not positive definite. |

### THE MARKET - one city's site, solved year and band (lines 1594-2505)

| line | len | member | says |
|---:|---:|---|---|
| 1599 | 1 | **type** `private record Solved(double[] prices, double[] scales, int[] passes)` | A solved year kept for the next city on the same world: the answer and how many sweeps each good took. |
| 1602 | 1 | **type** `private record SolveKey(Base base, Nations.Path path, long seed, int year, int warmYear, long start)` | What a solve is a function of: the file, the path and seed, the year, and the state it started from (its year and a fingerprint of its bits; -1 and 0 for cold). |
| 1616 | 74 | **type** `static final class Levels` | A water-filling with caps: sinks sorted by netback, best first, each with a slope (tonnes a year per US$ a tonne its netback may fall) and a cap (the most tonnes a year it takes). |
| 1622 | 40 | `Levels(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.Levels)_ |  |
| 1664 | 1 | `double capacity()` _(in WorldMarket.Levels)_ | The most the sinks take together, tonnes a year. |
| 1667 | 13 | `double level(double x)` _(in WorldMarket.Levels)_ | The level at which the sinks take x tonnes a year: the best netback for 0, -infinity past the caps. |
| 1682 | 4 | `double take(int k, double lam)` _(in WorldMarket.Levels)_ | What sink k takes at a level, tonnes a year. |
| 1688 | 1 | `double joinAt(int k)` _(in WorldMarket.Levels)_ | The tonnes a year at which sink k joins the fill. |
| 1692 | 17 | `static double routingGap(double[] net, double[] q, double[] cap, double x, double scale)` | Exact linear-program dual gap on a capped sale simplex, normalized by its actual quoted value. |
| 1710 | 1 | **type** `record BarrierRoute(double[] q, double gap, double bound, int steps)` |  |
| 1713 | 7 | `static double[] affineRouteBids(double[] q, double[] initial, double[][] offers, double[][] maker, int[] supplier)` | Each offer is affine about initial; supplier minima keep their actual kinks. |
| 1722 | 1 | `static double barrierGapBound(double complementarity, double error, double priceScale)` | Nonnegative complementarity products plus stationarity bound the original capped competitive gap. |
| 1725 | 55 | `static BarrierRoute routeBarrier(double[] initial, double[] cap, double[][] offers, double[][] maker, double[] freight, double ...` | Follow strictly interior log-barrier KKT roots; the returned certificate is the original capped LP gap. |
| 1782 | 1 | **type** `record PhysicalSystem(double[][] price, double[][] tonnes)` | Clearing derivatives in log maker prices and the negative derivative in physically delivered tonnes. |
| 1784 | 33 | `static PhysicalSystem physicalSystem(Traded t, double[] phat, double[] growth, double[] tonnes)` |  |
| 1819 | 1 | **type** `private record SaleReply(double[] tonnes, double floor, double importMove, double[] buyer, int[] supplier, ...` | Physical destinations and their coupled supplier response; arrays are never exposed or changed after publication. |
| 1820 | 1 | **type** `private record SaleZero(double[] phat, double[] buyer, double imported)` |  |
| 1823 | 251 | **type** `private static final class SaleKernel` | The January state for a physical counterfactual, copied before its Curve is published. |
| 1830 | 8 | `SaleKernel(Traded t, double phi, double lambda, double[] growth, double[] supplyGrowth, double[] start, double[] demand, double...` _(in WorldMarket.SaleKernel)_ |  |
| 1839 | 25 | `SaleReply solve(double[] tonnes)` _(in WorldMarket.SaleKernel)_ |  |
| 1866 | 13 | `synchronized SaleZero zero()` _(in WorldMarket.SaleKernel)_ | Anchor a response to the same converged zero-shock world, preserving every quoted January level. |
| 1881 | 11 | `double slope(SaleReply r, int j)` _(in WorldMarket.SaleKernel)_ | Follow the new binder's physical share and supply, instead of the old binder's negligible receipt share. |
| 1894 | 8 | `double routingResidual(Fill f, SaleReply r, double x)` _(in WorldMarket.SaleKernel)_ | The competitive dual gap: a counterfactual feasible reallocation at the CURRENT offers, not future revenue. |
| 1904 | 17 | `double[] project(Fill f, double x, double[] candidate)` _(in WorldMarket.SaleKernel)_ | Euclidean projection onto the physical destination caps and the conserved sale. |
| 1923 | 7 | `double[] routeTarget(Fill f, SaleReply r, double x, double step, double scale)` _(in WorldMarket.SaleKernel)_ | A competitive fixed point: a projected price-taking transfer, with one price scale for every buyer. |
| 1932 | 5 | `double routeMerit(SaleReply r, double[] target, double x)` _(in WorldMarket.SaleKernel)_ | The squared natural complementarity residual, not the city's revenue. |
| 1939 | 19 | `static boolean routeLinear(double[][] a, double[][] b)` _(in WorldMarket.SaleKernel)_ | Solve a dense system with partial pivots; the right hand sides are overwritten by the answer. |
| 1960 | 12 | `double[][] routeMakerJacobian(Fill f, SaleReply r, double x)` _(in WorldMarket.SaleKernel)_ | Every maker's price derivative follows the same physical clearing equations. |
| 1974 | 4 | `double[][] routeJacobian(Fill f, SaleReply r, double x)` _(in WorldMarket.SaleKernel)_ | Follow the implicit physical clearing derivative through each buyer's actual cheapest supplier. |
| 1979 | 6 | `double[][] routeBuyerJacobian(SaleReply r, double[][] maker)` _(in WorldMarket.SaleKernel)_ |  |
| 1987 | 11 | `double[] routeBound(Fill f, SaleReply r, double x, double[] target)` _(in WorldMarket.SaleKernel)_ | Follow the natural-residual ray to its first physical bound, including a step longer than one. |
| 2000 | 24 | `double[] routePair(SaleReply r, double x, double[][] price)` _(in WorldMarket.SaleKernel)_ | A competitive pair transfer: the largest feasible current-bid gain, stopped by a cap or equal affine bids. |
| 2026 | 13 | `double[] routeTangent(Fill f, SaleReply base, double x, double step, double scale)` _(in WorldMarket.SaleKernel)_ | A cap-weighted log barrier regularizes only the internal affine competitive VI. |
| 2040 | 32 | `SaleReply response(Fill f, double x, double[] q)` _(in WorldMarket.SaleKernel)_ |  |
| 2076 | 96 | **type** `private static final class Fill` | The site's January tangents and a bounded memo of its coupled physical sale responses. |
| 2088 | 11 | `double[] linearTonnes(double x)` _(in WorldMarket.Fill)_ |  |
| 2100 | 5 | `double saleCapacity()` _(in WorldMarket.Fill)_ |  |
| 2106 | 8 | `synchronized SaleReply response(double x)` _(in WorldMarket.Fill)_ |  |
| 2115 | 1 | `double[] saleTonnes(double x)` _(in WorldMarket.Fill)_ |  |
| 2123 | 10 | `double[] model(double x, double m)` _(in WorldMarket.Fill)_ | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 2135 | 8 | `double[] linearModel(double x, double m)` _(in WorldMarket.Fill)_ | The original production tangent path, also used for legacy worlds and beyond the sale capacity. |
| 2145 | 10 | `double[] buyers(Good g, double unitsPerTonne, int n, double exportUnits)` _(in WorldMarket.Fill)_ | Who took a month's exports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.buyersAt() read (WN6). |
| 2157 | 14 | `double[] sellers(Good g, double unitsPerTonne, int n, double importUnits)` _(in WorldMarket.Fill)_ | Who sold a month's imports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.sellersAt() read (WN6). |
| 2174 | 1 | **type** `record Resolved(double step, double realised, double price, int served, int passes)` | The result of a re-solve (see resolve): the month's step and the nations' answer with the city's tonnes delivered, and the price they were sold at (the served buyers' landed price before the sale, tonne-weighted), in ... |
| 2177 | 1 | **type** `public record Allocation(double[] exportUnitsTo, double[] importUnitsFrom)` | Who took this month's exports and who sold this month's imports, by nation (index nation - 1), in game units. |
| 2197 | 255 | **type** `public static final class Curve` | One good's curve at the city's site, frozen when the fills were last rebuilt (WN6; docs/studies/spec-nations.md 8, the Trade screen's Partners board): everything the screen draws of "where the next tonne goes" - the e... |
| 2206 | 2 | **type** `public record Sink(int supplier, int buyer, double netback, double freight, double buyerPrice, double slope...` _(in WorldMarket.Curve)_ | One sink of the sale side: a binding supplier whose best buyer takes the city's tonnes. |
| 2210 | 2 | **type** `public record Seller(int nation, double mill, double landed, double freight, double slopeUnits, double capU...` _(in WorldMarket.Curve)_ | One seller of the purchase side: a maker landed at the city. |
| 2218 | 1 | **type** `public record Level(double level, int nation, int supplier, int taking)` _(in WorldMarket.Curve)_ | The sale side's actual weighted netback, weakest served buyer and its current supplier; at zero, January's best buyer. |
| 2221 | 1 | **type** `public record Point(double share, double units, double net, double world)` _(in WorldMarket.Curve)_ | One point of the chart: a share of the world's use, the same in game units a month, the month's line (netAt) and the world's line with no imports (floorAt(units, 0)). |
| 2230 | 25 | `private Curve(Good good, double sigma, double unitsPerTonne, double worldUse, int n, Fill fill, double[] mill)` _(in WorldMarket.Curve)_ |  |
| 2256 | 1 | `public Good good()` _(in WorldMarket.Curve)_ |  |
| 2259 | 1 | `public double sigma()` _(in WorldMarket.Curve)_ | The price scale: the band's unit is sigma times US$ a tonne. |
| 2262 | 1 | `public double unitsPerTonne()` _(in WorldMarket.Curve)_ | Game units in a tonne. |
| 2265 | 1 | `public double worldUseTonnesYear()` _(in WorldMarket.Curve)_ | The world's use of the good in the year solved: every nation's demand summed (the nations' own, without the city's), tonnes a year. |
| 2268 | 1 | `public double worldUseUnitsMonth()` _(in WorldMarket.Curve)_ | The world's use of the good in game units a month. |
| 2271 | 1 | `public double worldSlope()` _(in WorldMarket.Curve)_ | The world's answer within the year, in the model's own unit: tonnes a year (sold less bought) it takes to move the world price one US$ a tonne. |
| 2274 | 1 | `public double worldSlopeUnits()` _(in WorldMarket.Curve)_ | The world's answer in the screen's units: game units a month (sold less bought) that move the band one unit. |
| 2277 | 1 | `public double shareOfWorldUse(double unitsMonth)` _(in WorldMarket.Curve)_ | A volume in game units a month as a share of the world's use a year (the share points() and the records use). |
| 2280 | 1 | `public double saleCapacityUnits()` _(in WorldMarket.Curve)_ | What the sale side's sinks take together, game units a month (past it the floor is 0). |
| 2283 | 1 | `public double purchaseCapacityUnits()` _(in WorldMarket.Curve)_ | What the purchase side's sellers sell together, game units a month (past it the ceiling is the scarcity bound). |
| 2286 | 1 | `public List<Sink> sinks()` _(in WorldMarket.Curve)_ | January's straight-tangent sinks, best netback first; sinksAt gives the actual current offers. |
| 2289 | 1 | `public List<Seller> sellers()` _(in WorldMarket.Curve)_ | The purchase side's sellers, cheapest landed first (the order they join). |
| 2291 | 1 | `private double tonnes(double units)` _(in WorldMarket.Curve)_ |  |
| 2294 | 4 | `double[] band(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band, {floor, ceiling}: WorldMarket.band()'s own body (it calls this), so the two agree to the bit. |
| 2300 | 10 | `public double netAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | The actual destination basket valued at January's netbacks, before those same buyers' coupled price response. |
| 2312 | 1 | `double linearNetAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | January's straight water-filling primitive, before any coupled price or source response. |
| 2315 | 1 | `public double floorAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's floor at last month's exports and imports: exactly band()[0]. |
| 2318 | 1 | `public double ceilingAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's ceiling at last month's exports and imports: exactly band()[1]. |
| 2321 | 5 | `public double worldAnswerAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The same destination basket's January netback less its coupled netback, including the import offset; the sale side's world response. |
| 2328 | 5 | `public double purchaseWorldAnswerAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The purchase side's world response, before the shared no-arbitrage floor is applied to its ceiling. |
| 2335 | 9 | `public double sourceQuoteAt(double exportUnitsMonth, int supplier, int buyer)` _(in WorldMarket.Curve)_ | A maker's actual landed offer to a buyer at this sale, including the frozen city's January basis; NaN for a non-maker. |
| 2346 | 18 | `public List<Sink> sinksAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Every physical buyer's current offer, highest netback first. |
| 2366 | 4 | `public double routingResidualAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Relative value still available from reallocating this sale to a better current buyer; zero on the straight primitive. |
| 2372 | 1 | `int routingPassesAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Accepted route updates in this immutable response, for the harness's convergence diagnostics. |
| 2374 | 1 | `boolean routingStalledAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Whether every routing direction failed to improve the combined competitive and natural merit at every supported step. |
| 2377 | 1 | `public double[] buyersAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Who takes this month's exports, game units by nation (index nation - 1): exactly allocate()'s exportUnitsTo. |
| 2380 | 1 | `public double[] sellersAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | Who sells this month's imports, game units by nation (index nation - 1): exactly allocate()'s importUnitsFrom. |
| 2383 | 7 | `public int buyersTaking(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | How many actual routed buyers take a positive quantity at this sale. |
| 2392 | 14 | `public Level levelAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | The actual weighted netback and the weakest served buyer's current supplier; January's best buyer when no units are sold. |
| 2408 | 8 | `public Level costLevelAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | The landed cost every taking seller asks at this volume of imports, and the seller that joined last (what sets the ceiling); at 0, the cheapest landed seller. |
| 2418 | 9 | `public List<Sink> nextBuyers(double exportUnitsMonth, int k)` _(in WorldMarket.Curve)_ | Up to k absent buyers by current netback; coupled join volumes forecast the current local tangent, rather than January's old supplier. |
| 2429 | 1 | `public List<Point> points()` _(in WorldMarket.Curve)_ | The chart's grid, POINTS of them. |
| 2436 | 15 | `public List<Point> points(int count)` _(in WorldMarket.Curve)_ | The chart's grid: count points log-spaced in the share of the world's use from POINTS_FROM_SHARE to POINTS_TO_SHARE or the sale side's capacity, whichever is less, each {share, game units a month, the month's line (ne... |
| 2481 | 24 | `public WorldMarket(Base base, Nations nations)` | A market on a Base for a world's nations, standing at the reference city (Halifax, no berth) until it is told where. |

### where the city stands (lines 2506-2557)

| line | len | member | says |
|---:|---:|---|---|
| 2509 | 8 | `public void setSite(double lat, double lon, boolean berth)` | Puts the city at a point (an Earth city), with or without a berth: its host is the owner of the point. |
| 2519 | 9 | `public void setStandIn(long groundSeed, boolean berth)` | Puts the city where a generated world's ground seed says (D23): a coastal nation drawn by its output, at its node, that nation its host. |
| 2530 | 7 | `public void setBerth(boolean berth)` | Gives the city a berth, or takes it away; the legs are worked out again only if that changes it. |
| 2539 | 1 | `public int standIn(long groundSeed)` | The nation a generated world's ground seed stands the city in (D23; see Base.standIn): the one setStandIn uses, 1-based. |
| 2542 | 1 | `public int host()` | The nation the city stands in, 1-based. |
| 2545 | 1 | `public boolean berth()` | Whether the city has a berth. |
| 2554 | 3 | `int baseYearRead()` | The year growth() and level() read as the base (EP1): the trade table's year (Base.baseYear, 2019) on Historical, whose stand-in century holds the file's first year's world, so its founding ratio is what it was; on a ... |

### the January solve (lines 2558-2645)

| line | len | member | says |
|---:|---:|---|---|
| 2570 | 56 | `public void solveYear(int year)` | Solves every good for a year, from the last year solved (or from p-hat = 1 and lambda = 1 for the first), and reads the band structures at the site. |
| 2628 | 1 | `public int solvedYear()` | The year solved, -1 before the first. |
| 2631 | 1 | `public double lastSolveMillis()` | The time the last solveYear took, milliseconds (the cache's answer included). |
| 2634 | 4 | `public int passes(Good g)` | The sweeps a good's last solve took (0 for a good the market does not model or from the cache's answer's own count). |
| 2639 | 6 | `private static long fingerprint(double[] a, double[] b)` |  |

### what a solved year implies: prices, demand, supply, and then at the site the sorted sides (lines 2646-2845)

| line | len | member | says |
|---:|---:|---|---|
| 2648 | 57 | `private void deriveSolution()` |  |
| 2706 | 32 | `private void refill()` |  |
| 2740 | 19 | `private double pairShare(int gi, Traded t, int k, int j)` | The supplier's share of what a buyer receives: physical tonnes for seller-valued files, the legacy composite share otherwise. |
| 2761 | 84 | `private Fill fill(int gi, double[] p, double[] d, double[] s)` | One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). |

### the hold: the city's view of the manufactures (MA2) (lines 2846-2879)

| line | len | member | says |
|---:|---:|---|---|
| 2861 | 18 | `private void hold()` | Sets the prices the city meets each good's makers at (met): the nations' own (price), but for a HELD good, whose makers' prices the city meets moved as one (Base.hold, the anchor's root-find on the city's own legs, it... |

### the city's month: the fills and the band (lines 2880-2988)

| line | len | member | says |
|---:|---:|---|---|
| 2883 | 1 | **type** `record RouteState(Traded traded, double[] growth, double[] supplyGrowth, double lambda, double[] tonnes, do...` | Raw independent physical perturbations for the harness's assembled route-Jacobian check. |
| 2884 | 2 | **type** `record RouteDirection(double[] analytic, double[] base, double[] plus, double[] minus, int[] supplier, int[...` |  |
| 2887 | 28 | `RouteDirection routeDirection(int gi, double x)` |  |
| 2917 | 1 | **type** `record RouteCoverage(int candidates, int users, int bestExcluded, double excludedBid, double leastServed, d...` | Compare the January-compressed candidates with every physical destination at exactly the same response. |
| 2919 | 15 | `RouteCoverage routeCoverage(int gi, double x)` |  |
| 2936 | 4 | `double routingResidual(int gi, double x)` | The routing law for every modeled good, including ones without a public currency-scaled Curve. |
| 2946 | 5 | `double[] model(int gi, double x, double m)` | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 2962 | 6 | `public double[] band(Good g, double exportUnitsLastMonth, double importUnitsLastMonth)` | The band for a good in the game's money, thousands of world dollars a game unit: {floor, ceiling}, from last month's exports and imports in game units. |
| 2975 | 8 | `public Allocation allocate(Good g, double exportUnits, double importUnits)` | Who took this month's exports and who sold this month's imports, from the same fills at those volumes: the tonnes a binding supplier's sink takes are its slope times what its best buyer's netback leaves over the fill'... |
| 2984 | 4 | `private static void scale(double[] a, double sum, double total)` |  |

### reads for the wiring and the screens (lines 2989-3035)

| line | len | member | says |
|---:|---:|---|---|
| 2992 | 1 | `public boolean trades(Good g)` | Whether the market models this good and the city has a side of it. |
| 2999 | 5 | `public Curve curve(Good g)` | A good's curve at the site (WN6): null for a good the market does not model or one with no price scale, and before a year is solved. |
| 3006 | 1 | `public int nationCount()` | How many nations there are. |
| 3009 | 1 | `public String iso3(int nation)` | A nation's ISO code, 1-based. |
| 3012 | 1 | `public String name(int nation)` | A nation's name. |
| 3015 | 1 | `public double nodeLat(int nation)` | The latitude of a nation's node. |
| 3018 | 1 | `public double nodeLon(int nation)` | The longitude of a nation's node. |
| 3021 | 5 | `public double millPrice(Good g, int nation)` | A nation's mill price for a good in the game's money (sigma times the model's), NaN for a nation that makes none or a good not modelled. |
| 3028 | 7 | `public double buyerPrice(Good g, int nation)` | What the cheapest landed seller asks a nation's buyers for a good, in the game's money; NaN where none reaches. |

### the save (lines 3036-3107)

| line | len | member | says |
|---:|---:|---|---|
| 3039 | 1 | `public double[] savedPrices()` | Every modelled good's mill prices over the base year's, dense, good-major (goods x nations): what the save keeps of the solve. |
| 3042 | 1 | `public double[] savedScales()` | Every modelled good's supply scale, in the same order. |
| 3053 | 35 | `public double[] lnTermsOfTrade()` | Each nation's terms of trade in the year solved, in logs against the base year (index nation - 1; WN4, spec-exchange-rates 3.7): the log of its export price index over its import price index. |
| 3093 | 14 | `public boolean restore(int year, double[] prices, double[] scales)` | Restores a solved year from what the save kept, deriving everything without solving: the bands and allocations are bit for bit what the solve gave. |

### FOR THE CHECK - what a harness reads that the game does not (lines 3108-3321)

| line | len | member | says |
|---:|---:|---|---|
| 3112 | 1 | `Base base()` |  |
| 3115 | 1 | `int indexOf(Good g)` | A good's index among the modelled, -1 if none. |
| 3118 | 1 | `double[] phat(int gi)` | A good's mill prices over the base year's, as solved. |
| 3120 | 1 | `double lambda(int gi)` |  |
| 3122 | 1 | `double[] gHat()` |  |
| 3125 | 1 | `double levelTarget(int gi)` | The mean mill price's target for a good this year. |
| 3128 | 1 | `double[] supply(int gi)` | A good's makers' supply this year, tonnes a year, a copy: what they sell at the solved price, a root's as the solve has it. |
| 3131 | 1 | `double charge(Good g)` | The charge this year's copper carries into a good (Base.charge): 0 for a good that carries none. |
| 3134 | 1 | `double ownLevelTarget(int gi)` | The level of the price path a good's own part follows this year (the manufactures index's for a made good with an own part): the target of its solve. |
| 3137 | 1 | `double anchorTarget(int gi)` | The level a root's reference band is anchored to this year: its path's level over the level the literals stand on. |
| 3140 | 1 | `int muv()` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled. |
| 3143 | 1 | `double demand(int gi, int nation)` | A nation's use of a good this year (1-based), tonnes a year. |
| 3146 | 5 | `double worldUse(int gi)` | The world's use of a good this year, tonnes a year. |
| 3153 | 5 | `double[] extremes(int gi)` | A good's city-side figures: {first netback, cheapest landed cost, the world's slope}, US$ a tonne and tonnes a year per US$ a tonne. |
| 3160 | 11 | `double[][] sellers(int gi, double x)` | The sinks the fill at x tonnes a year serves, in the order they join: rows of {the best buyer's nation (1-based), tonnes a year, its netback before the sale, the level at the end of the fill (-infinity past every cap)... |
| 3173 | 11 | `double[][] linearSellers(int gi, double x)` | The straight tangent alone, retained as an independently inspectable water-filling primitive. |
| 3186 | 7 | `double[][] sellSide(int gi)` | A good's sinks at the site by netback, best first: {the best buyer's nation (1-based), slope (tonnes a year per US$ a tonne), its netback US$ a tonne, the binding supplier's nation, cap tonnes a year}. |
| 3195 | 7 | `double[][] buySide(int gi)` | A good's makers at the site by landed cost, cheapest first: {nation (1-based), slope, landed cost US$ a tonne, cap tonnes a year}. |
| 3204 | 5 | `double[] capacities(int gi)` | What all a good's sinks take together at the site, and all its sellers sell: {tonnes a year, tonnes a year}. |
| 3211 | 5 | `static void forgetSolves()` | Forgets the solved years every market shares, so the next solve is a fresh one (a harness proves a solve repeats itself, not that the cache does). |
| 3218 | 5 | `void holdChain(boolean on)` | For the check: whether the city's view holds the HELD goods (MA2), so a harness can read the market as before it beside the hold; true unless told. |
| 3225 | 1 | `double siteRead(int gi)` | A good's band at the city's site with nothing traded over its literals', as the hold reads it, in the city's view (a held good as held). |
| 3228 | 1 | `double chainRead(int gi)` | What the chain makes of a made good's band at the city's site this year, its inputs read in the city's view (Base.chainRead, its own part on the year's level). |
| 3231 | 4 | `double heldMove(int gi)` | A good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read. |
| 3236 | 4 | `private double[] view()` |  |
| 3242 | 8 | `double servedPrice(int gi, double x)` | The landed price at the buyers the fill at x tonnes a year serves, before the sale, weighted by the tonnes; the best buyer's where it sells nothing. |
| 3252 | 6 | `double joinsAt(int gi, int nation)` | The tonnes a year of sales at which the fill reaches a nation's buyers (1-based; it reaches them through the best buyer of their binding supplier), or NaN if it never does. |
| 3265 | 3 | `Resolved resolve(int gi, double x)` | The check's re-solve of the month's step: the fill at x tonnes a year sold, then the nations' solve again with the tonnes the fill delivers taken out of their buyers' demand (their spending on the nations' goods P-hat... |
| 3270 | 1 | `Resolved resolveStraight(int gi, double x)` | Independently deliver and re-solve the original production tangent's actual allocation. |
| 3272 | 49 | `private Resolved resolve(int gi, double x, boolean straight)` |  |

### SORTING - indices by a key, stable, no boxing (lines 3322-3357)

| line | len | member | says |
|---:|---:|---|---|
| 3327 | 3 | `static void sortBy(int[] idx, int len, double[] key, boolean descending)` | Sorts idx[0..len) by key[idx], descending or ascending; equal keys keep the order they were given in. |
| 3331 | 22 | `private static void mergeSort(int[] a, int[] tmp, int lo, int hi, double[] key, boolean desc)` |  |
| 3354 | 3 | `private static boolean before(double[] key, int x, int y, boolean desc)` |  |

