# WorldMarket.java - 3,002 lines · 194 methods · 47 constants · model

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
> more trader that sells to every eligible physical buyer and buys from the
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
> The game and immutable screen snapshots share the same fixed-plan forecast: native
> export valuation through one percent of world use, then the continuous January
> sink-level tail with the original uniform world response. WorldMarketCheck
> holds its physical allocation and native prefix on both world files.

**Uses:** [Good](Good.md) (50), [Nations](Nations.md) (19), [WorldData](WorldData.md) (17), [WorldChain](WorldChain.md) (3), [World](World.md) (3), [Freight](Freight.md) (1), [PriceLevel](PriceLevel.md) (1)

**Used by (21):** [CallPartners](CallPartners.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DenominationCheck](DenominationCheck.md), [ForeignCheck](ForeignCheck.md), [Game](Game.md), [GlobeCheck](GlobeCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [MapView](MapView.md), [Markets](Markets.md), [MonetaryCheck](MonetaryCheck.md), [PartnerCallsCheck](PartnerCallsCheck.md), [PartnerTrade](PartnerTrade.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [WorldChain](WorldChain.md), [WorldMarketCheck](WorldMarketCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 70 | THE DIALS - each with its source: (est.) is the game's estimate |
| 197 | THE MATH - StrictMath, so a solve is the same on every machine |
| 208 | A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration |
| 354 | THE LEGS - the city's freight to the nations, from where it stands |
| 364 | THE BASE - the file's, immutable, once a process |
| 531 | · what a caller reads |
| 607 | · places |
| 706 | · the calibration |
| 998 | · the chain's January (CU2; docs/studies/spec-world-prices.md 3) |
| 1222 | · the hold (MA2; docs/studies/manufacturing-margin.md 7.3) |
| 1274 | THE YEAR'S INPUTS - growth and the price path, from the nations |
| 1310 | THE SOLVE - one good's January, the nations alone |
| 1601 | THE MARKET - one city's site, solved year and band |
| 2249 | · where the city stands |
| 2301 | · the January solve |
| 2389 | · what a solved year implies: prices, demand, supply, and then at the site the sorted sides |
| 2578 | · the hold: the city's view of the manufactures (MA2) |
| 2612 | · the city's month: the fills and the band |
| 2662 | · reads for the wiring and the screens |
| 2709 | · the save |
| 2781 | FOR THE CHECK - what a harness reads that the game does not |
| 2967 | SORTING - indices by a key, stable, no boxing |

## Enum constants

| line | constant | says |
|---:|---|---|
| 188 | `WorldMarket.Fit.CALIBRATED` | Both sides are the city's and both literals are met exactly. |
| 190 | `WorldMarket.Fit.ONE_SIDED` | The city has one side of it; the freight scale is its class's median and the price scale meets that side. |
| 192 | `WorldMarket.Fit.CLASS_MEDIAN` | Two sides but no freight scale reproduces their ratio; the class median stands and the price scale meets the ceiling. |
| 194 | `WorldMarket.Fit.NONE` | The city has neither side (or the world lacks the good): nothing to read. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 75 | `WorldMarket.SOLVE_TOL` | `1e-4` | How close every maker's sales must come to its supply, and the price index to its path, for a January to stop: 0.01% (spec-nations 4.3). |
| 78 | `WorldMarket.SOLVE_MAX_PASSES` | `2_000` | The most sweeps a good's January takes before it stops and says so in the log. |
| 81 | `WorldMarket.SUPPLY_ELASTICITY` | `.4` | Supply's elasticity to a maker's own mill price (est.: the nations prototype's ES). |
| 84 | `WorldMarket.DEMAND_ELASTICITY` | `.5` | Demand's elasticity to a buyer's price index (est.: the nations prototype's ED). |
| 87 | `WorldMarket.HOME_KM` | `300` | A nation's haul to itself, km by land, no handling: the city's leg to its host (est.: the prototype's). |
| 90 | `WorldMarket.ENTRY_NODES` | `6` | How many other nations' nodes, nearest by great circle, a city can enter the world through, besides its host. |
| 93 | `WorldMarket.MAX_LAND_KM` | `2_500` | The farthest, by great circle, a node is reached by land from the city, km; a city with a berth reaches a coastal node by sea at any distance (est.). |
| 96 | `WorldMarket.REFERENCE_LAT` | `44.65, REFERENCE_LON = - 63.57` | The reference city's place, Halifax: where the game's literals are the world's prices (D12). |
| 99 | `WorldMarket.REFERENCE_YEAR` | `2025` | The year the literals are set in (the Historical path's last year of data, seed-free). |
| 102 | `WorldMarket.SOLVES_KEPT` | `64` | The solved years kept in the process-wide cache, so harness cities on one world share a January. |
| 105 | `WorldMarket.BASE_MS` | `2_000` | The Base on the full file, read and calibrated, takes at most this many milliseconds. |
| 108 | `WorldMarket.SOLVE_COLD_MS` | `600` | The founding solve (the calendar's first year, every good, from p-hat = 1) takes at most this many milliseconds. |
| 111 | `WorldMarket.SOLVE_WARM_MS` | `60` | A January (every good, from last year's answer) takes at most this many milliseconds. |
| 114 | `WorldMarket.BAND_MONTH_US` | `200` | A month's bands for every good take at most this many microseconds. |
| 117 | `WorldMarket.ACCEL_MEMORY` | `5` | The steps Anderson's acceleration remembers: the solve is a fixed-point iteration that closes about a tenth of its distance a pass, and the last few steps tell it where it is going. |
| 120 | `WorldMarket.ACCEL_BACK` | `10` | The solve forgets what the acceleration remembers when a pass's worst error is this many times the pass before's (the model has stopped being linear there). |
| 123 | `WorldMarket.SHARE_FLOOR` | `1e-3` | The least share of a buyer's composite a binding supplier is taken to have, so that a supplier that sells the buyer next to nothing does not make its sink's slope infinite (est.). |
| 126 | `WorldMarket.MAX_STEP` | `1` | The most a maker's log price moves in one pass, whatever its imbalance (a factor of e: the first passes of a cold solve start far away). |
| 129 | `WorldMarket.RESOLVE_TOL` | `1e-7` | The tolerance of the re-solve the check judges the month's step against (the nations' solve with the city's tonnes delivered). |
| 132 | `WorldMarket.RESOLVE_FLOOR` | `1e-6` | The least share of a buyer's demand a delivered city can leave to the nations in the re-solve (a floor, so spending stays above zero). |
| 135 | `WorldMarket.SALE_RESPONSES_KEPT` | `64` | A snapshot retains this many exact-volume responses, shared by the live band and its Curve. |
| 137 | `WorldMarket.SALE_REACH` | `.01` | Native valuation covers WN3's documented one-percent accuracy reach; larger sales use the continuous original tail. |
| 139 | `WorldMarket.SALE_ZERO_TOL` | `1e-13` | The numerical zero is tighter than the original native response tolerance, preserving January anchors. |
| 141 | `WorldMarket.SALE_CONTINUATION_ATTEMPTS` | `48` | Only a failed direct native solve may try this many fixed-plan continuation stages. |
| 143 | `WorldMarket.SALE_MIN_STAGE` | `0x1.0p - 20` | A continuation stage cannot be smaller than this fraction of its fixed target. |
| 146 | `WorldMarket.RHO_MIN` | `1e-5, RHO_MAX = 1e5` | The range the freight scale is looked for in, a multiple of the file's reference freight (the scan then bisects between two neighbours). |
| 149 | `WorldMarket.RHO_SCAN` | `80, RHO_BISECT = 200` | The scan's steps across RHO_MIN to RHO_MAX, and the bisection's cap. |
| 152 | `WorldMarket.PHI_FALLBACK` | `1` | The freight scale a world with no good that calibrates stands on (est.: the file's reference freight as it is). |
| 155 | `WorldMarket.CHARGE_LITERAL` | `.054` | The two charges the literals were set on (treatment and refining), over that year's copper price: 2024's benchmark over 2024's price (CU1 section 5; call star 6 (a)). |
| 158 | `WorldMarket.REFINING_PART` | `.36` | The refining charge's part of the two charges (2024's benchmark: 8.0 of 22.2 cents a pound); anode carries this part, concentrate both. |
| 161 | `WorldMarket.CHARGE_LEAVES` | `.05` | The least a charge leaves of the copper in a good (a charge is taken off the copper's cost before the floor). |
| 164 | `WorldMarket.PRICE_FLOOR` | `1e-6` | The least a made good's price ratio may be: a price is floored above zero. |
| 167 | `WorldMarket.ANCHOR_TOL` | `1e-10` | The anchor's root-find stops within this of its target, in logs, or after ANCHOR_READS reads of the reference band, whichever comes first. |
| 170 | `WorldMarket.ANCHOR_READS` | `40` | The most reads of the reference band one root's anchor takes. |
| 173 | `WorldMarket.ANCHOR_OPEN_STEPS` | `12` | The most steps the anchor takes while its bracket is open, each at most ANCHOR_STEP in the log of the move. |
| 176 | `WorldMarket.ANCHOR_STEP` | `3` | The most the anchor moves the prices in one step of its search, in logs (a factor of e cubed). |
| 179 | `WorldMarket.ANCHOR_LOW` | `- 50` | What the anchor's search reads where the band's side is not above 0 (a price below its freight): this far below the target, in logs, so the prices are moved up. |
| 182 | `WorldMarket.HELD` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(Good.FABRICATED_ST...` | The manufactured goods held to their chain at the city's site each January (MA2; MA1's star 4, docs/studies/manufacturing-margin.md 7.3): what Manufacturing and Automotive make. |
| 375 | `WorldMarket.Base.LOADED` | `new HashMap<>()` |  |
| 376 | `WorldMarket.Base.OF` | `new IdentityHashMap<>()` |  |
| 1272 | `WorldMarket.STAND_IN` | `0x57A4D1` | Draws a stand-in's nation (Nations.scramble's "what"). |
| 1493 | `WorldMarket.GUARDS` | `new java.util.concurrent.atomic.AtomicLong()` | How many passes the solve's guard has put back, this process (see solve): 0 on a solve that never left the numbers. |
| 1611 | `WorldMarket.SOLVES` | `new LinkedHashMap<>(16,.75f, true) { @ Override protected boolean removeEldes...` |  |
| 2010 | `WorldMarket.Curve.POINTS_FROM_SHARE` | `1e-5` | Where the points() grid starts, as a share of the world's use of the good a year (WN6). |
| 2012 | `WorldMarket.Curve.POINTS_TO_SHARE` | `.30` | Where the points() grid stops at the latest, as a share of the world's use a year: sooner if the sale side's caps end first (WN6). |
| 2014 | `WorldMarket.Curve.POINTS` | `48` | How many points() draws (WN6: the chart's resolution). |
| 2629 | `WorldMarket.SCARCITY_MULTIPLE` | `4` | Where the ceiling stops when the city buys more than every seller makes, as a multiple of the cheapest landed cost: past every cap the fill has no level (infinity), and a market's strike needs a finite ceiling. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 218 | `final Good good` |  |
| 219 | `final String key, goodClass` |  |
| 220 | `final int number, n` |  |
| 221 | `final double eps, unitsPerTonne` |  |
| 223 | `final double[] v` | Each maker's base-year US$ a tonne; old files and incomplete export weights use the good's global value. |
| 224 | `final double[] make, use, ownX, ownPi` |  |
| 225 | `final int[] sStart, sBuyer, bStart, bMaker` |  |
| 226 | `final double[] sX, sPi, bX, bPi` |  |
| 227 | `final boolean sellerValues` |  |
| 228 | `final int[] makers, users` |  |
| 229 | `final double[] w, s0, d0` |  |
| 230 | `double sigma` |  |
| 231 | `Fit fit` |  |
| 233 | `double refFloor` | The reference city's floor and ceiling in the game's money, 2025, as the calibration left them. |
| 378 | `final int n` |  |
| 379 | `final String[] iso, name` |  |
| 380 | `final double[] lat, lon, baseOutput` |  |
| 381 | `final boolean[] landlocked` |  |
| 382 | `final int baseYear` |  |
| 384 | `final int standInYears` | The years the reader made before the file's first (WorldData.standInYears()): 100 for the full file. |
| 385 | `final double radius, seaUsd, landUsd, handlingUsd, landDetour, seaDetour` |  |
| 387 | `final double[] freight` | US$ a tonne between nations, row-major (from * n + to), 0 on the diagonal. |
| 389 | `final int[] areaSeller` | For an owner number above n (an area), the nation that sells its land, 1-based, or 0. |
| 390 | `final Traded[] traded` |  |
| 391 | `final int[] indexOf` |  |
| 393 | `final WorldChain chain` | The chain: which goods are made of which, their shares, and the order the January solves them in (CU2). |
| 395 | `final int muv` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled: a made good's own part follows its price path. |
| 397 | `final boolean costChain` | Seller-valued files price a recipe in one currency; the legacy file keeps its original index arithmetic. |
| 399 | `final double[] conversion` | Reference conversion (or a series good's quality factor), calibrated with its actual freight, never a seller's export unit value. |
| 401 | `final double[] quoteBasis` | A one-sided reference quote's delivery/netback basis, in calibrated money: fixed freight is not conversion and does not follow MUV. |
| 407 | `double[] refLevel, plainPhi, plainSigma` | What the calibration leaves for the January's anchor and charge: each good's Historical price level in REFERENCE_YEAR over the base year (the level the literals stand on), the same for copper and for the manufactures ... |
| 408 | `Fit[] plainFit` |  |
| 409 | `double refCopper` |  |
| 410 | `final int refHost` |  |
| 411 | `final Legs reference` |  |
| 412 | `final long buildMillis` |  |
| 413 | `private final WorldData owners` |  |
| 414 | `private final Map<Good, Double> exportLiterals` |  |
| 416 | `final int[] fits` | How many goods calibrated, and how many were one-sided, fell back to the class median, or have no side. |
| 418 | `private double[] commodity` | Each nation's commodity share of exports (commodityShare), worked on first use. |
| 1316 | `final double[] u, a, phi, h, x, g, lnMake, clearing` |  |
| 1317 | `final boolean[] spendingFloor` |  |
| 1318 | `final Accel accel` |  |
| 1320 | `double[] good` | The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). |
| 1321 | `boolean have` |  |
| 1323 | `double worst, levelError` | The worst clearing error and the level error at the last pass, for the log. |
| 1504 | `final int m` |  |
| 1505 | `final double[][] dF, dG` |  |
| 1506 | `final double[] fPrev, gPrev, f, gamma, atb` |  |
| 1507 | `final double[][] ata` |  |
| 1508 | `int cols, next` |  |
| 1509 | `boolean have` |  |
| 1624 | `final int len` |  |
| 1625 | `final double[] net, slope, cap` |  |
| 1626 | `private final int[] joinEvent` |  |
| 1627 | `private final double[] evLam, evT, evSm, evSmn, evSc` |  |
| 1701 | `final int len` |  |
| 1702 | `final double[] net, slope, cap, fall, events` |  |
| 1703 | `final double total` |  |
| 1790 | `final Traded t` |  |
| 1791 | `final double phi, lambda, world` |  |
| 1792 | `final double[] growth, supplyGrowth, start, zero, p0, pJan, demand, power, fc, fp` |  |
| 1884 | `double[] buyerPrice, nationsBuyer` | What the cheapest landed seller asks each buyer, as the city's fills read it; nationsBuyer the nations' own (the same but for a held good, MA2). |
| 1885 | `double slope` |  |
| 1886 | `int ns, nb` |  |
| 1887 | `int[] sNation, sBuyer, bNation` |  |
| 1888 | `StaticFill sell` |  |
| 1889 | `Levels buy` |  |
| 1890 | `SaleKernel kernel` |  |
| 1891 | `private final Map<Double, SaleReply> responses` |  |
| 2036 | `private final Good good` |  |
| 2037 | `private final double sigma, unitsPerTonne, worldUse` |  |
| 2038 | `private final int n` |  |
| 2039 | `private final Fill fill` |  |
| 2040 | `private final List<Sink> sinks` |  |
| 2041 | `private final List<Seller> sellers` |  |
| 2196 | `private final Base base` |  |
| 2197 | `private final Nations nations` |  |
| 2198 | `private final int n, goodCount` |  |
| 2199 | `private final int[] priceIdx` |  |
| 2200 | `private final Work work` |  |
| 2201 | `private double[] phat, lambda, gHat` |  |
| 2202 | `private int[] passes` |  |
| 2203 | `private int year` |  |
| 2204 | `private long solveNanos` |  |
| 2205 | `private double[][] price, demand, supply, elastic, aSolved, phiSolved` |  |
| 2206 | `private Fill[] fills` |  |
| 2207 | `private boolean fillsFresh` |  |
| 2209 | `private volatile Curve[] curves` | Each good's curve (null for a good with no price scale), rebuilt with the fills and published through this field for the screen's thread (WN6). |
| 2211 | `private double siteLat` |  |
| 2212 | `private boolean berth` |  |
| 2213 | `private Legs legs` |  |
| 2215 | `private boolean holds` | Whether the city's view holds the HELD goods to their chain (MA2): always, but for the check's reading as before it (holdChain). |
| 2217 | `private double[][] met` | The mill prices the city meets each good's makers at (US$ a tonne, as price): price itself but for a held good (hold). |
| 2219 | `private double[] heldView` | The city's view of every good's prices over the base year's (goods x nations, as phat), the held goods moved; null where nothing is held. |
| 2221 | `private double[] heldMove` | Each good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read at the site. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 68 | 2935 | **type** `public final class WorldMarket` | The world market: each traded good's price in each of the 196 nations on a smooth spatial equilibrium (a CES gravity model), solved once a year, and the band the city sees in it - the import ceiling it pays and the ex... |

### THE DIALS - each with its source: (est.) is the game's estimate (lines 70-196)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 10 | **type** `public enum Fit` | How a good came by its price scale and freight scale. |

### THE MATH - StrictMath, so a solve is the same on every machine (lines 197-207)

| line | len | member | says |
|---:|---:|---|---|
| 201 | 1 | `private static double exp(double x)` |  |
| 202 | 1 | `private static double log(double x)` |  |
| 205 | 1 | `private static double monthly(double tonnes, double unitsPerTonne)` | Canonical annual physical tonnes to monthly game units, shared by public caps and native eligibility. |
| 206 | 1 | `private static boolean hasRoom(double tonnes, double cap, double unitsPerTonne)` |  |

### A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration (lines 208-353)

| line | len | member | says |
|---:|---:|---|---|
| 217 | 136 | **type** `static final class Traded` | One traded good as the file gives it, copied into arrays: the kept pairs by seller (sStart, sBuyer, sX, sPi) and by buyer (bStart, bMaker, bPi), the own pair apart (ownX, ownPi), make and use thousand US$ of the base ... |
| 235 | 92 | `private Traded(WorldData data, int number, Good good, int n)` _(in WorldMarket.Traded)_ |  |
| 329 | 8 | `double received(int j, double[] a, double[] phat, int from)` _(in WorldMarket.Traded)_ | Tonnes buyer j receives for one unit of its exact-hat spending factor, at each seller's current mill price. |
| 339 | 13 | `static Traded of(WorldData data, int number, int n)` _(in WorldMarket.Traded)_ | The good as the file has it, or null when it is not one the market models (a key that is no Good, a unit value or units a tonne that is no number above 0, no maker or no user). |

### THE LEGS - the city's freight to the nations, from where it stands (lines 354-363)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 1 | **type** `record Legs(int host, boolean berth, double[] fc, double[] fp)` | What a site's freight comes to: its host nation (1-based), whether it has a berth, fc[j] the US$ a tonne from the city to nation j (the cheapest way in), and fp[k * n + j] the nations' freight in the city's view, min(... |

### THE BASE - the file's, immutable, once a process (lines 364-1273)

| line | len | member | says |
|---:|---:|---|---|
| 374 | 896 | **type** `public static final class Base` | What the file is to the market, copied into arrays: the nations and their nodes, the freight in US$ a tonne, every traded good's pairs and its calibration. |
| 421 | 11 | `public static synchronized Base load(Path file) throws IOException` _(in WorldMarket.Base)_ | Reads the file and keeps it open (the host lookups need it); one Base per file path, size and time, for the process. |
| 434 | 10 | `public static Base of(WorldData data)` _(in WorldMarket.Base)_ | A Base from an open file, one per file object for the process. |
| 445 | 3 | `private Base(WorldData data, long t0)` _(in WorldMarket.Base)_ |  |
| 450 | 3 | `static Base withExportLiteral(WorldData data, Good good, double literal)` _(in WorldMarket.Base)_ | A private calibration with one quoted literal changed; it never changes Good or enters either Base cache. |
| 454 | 68 | `private Base(WorldData data, long t0, Map<Good, Double> exportLiterals)` _(in WorldMarket.Base)_ |  |
| 523 | 7 | `private static double dial(WorldData data, String name, double fallback)` _(in WorldMarket.Base)_ |  |
| 534 | 1 | `public int nationCount()` _(in WorldMarket.Base)_ | How many nations there are (the file's N). |
| 537 | 5 | `public List<Good> goods()` _(in WorldMarket.Base)_ | The goods the market models, in the file's order. |
| 544 | 4 | `public boolean trades(Good g)` _(in WorldMarket.Base)_ | Whether the file has this good, traded, scaled, and the city has a side of it to trade. |
| 550 | 4 | `public Fit fit(Good g)` _(in WorldMarket.Base)_ | How a good's scales were set. |
| 556 | 4 | `public double sigma(Good g)` _(in WorldMarket.Base)_ | A good's price scale: thousands of world dollars a game unit for a dollar a tonne; NaN for a good the market does not model. |
| 562 | 4 | `public double phi(Good g)` _(in WorldMarket.Base)_ | A good's freight scale: the multiple of the file's reference freight the city's view of it uses. |
| 568 | 4 | `public double referenceFloor(Good g)` _(in WorldMarket.Base)_ | The reference city's floor, 2025, Historical, in the game's money: the literal export price for a good that calibrated. |
| 574 | 4 | `public double referenceCeiling(Good g)` _(in WorldMarket.Base)_ | The reference city's ceiling likewise. |
| 584 | 16 | `public synchronized double commodityShare(int nation)` _(in WorldMarket.Base)_ | The share of a nation's base-year exports, by value, that are goods of the class "bulk" (the file's goods layer: bulk, processed, made): what a commodity currency's terms of trade pass into its money (WN4; spec-exchan... |
| 602 | 1 | `public long buildMillis()` _(in WorldMarket.Base)_ | The time the Base took to build, milliseconds. |
| 605 | 1 | `public int referenceHost()` _(in WorldMarket.Base)_ | The nation the reference city (Halifax) stands in, 1-based. |
| 610 | 7 | `double gc(double lat1, double lon1, double lat2, double lon2)` _(in WorldMarket.Base)_ | The great circle distance in km between two points. |
| 619 | 12 | `int nearest(double la, double lo)` _(in WorldMarket.Base)_ | The nation whose node is nearest a point, 1-based. |
| 633 | 11 | `public int hostOf(double la, double lo)` _(in WorldMarket.Base)_ | The host of a site: the owner of the point when that is a nation, the nation that sells an area's land when it is one, else the nation with the nearest node (1-based). |
| 649 | 17 | `public int standIn(long groundSeed)` _(in WorldMarket.Base)_ | A generated world's stand-in (D23): a coastal nation drawn by the seed, weighted by its output in the base year, which is where the world's trade is (a uniform draw lands on a remote island one time in five). |
| 668 | 37 | `Legs legs(double la, double lo, boolean berth, int host)` _(in WorldMarket.Base)_ | The legs of a site at (la, lo) in a host nation, with or without a berth (see Legs). |
| 720 | 69 | `private void calibrate(WorldData data)` _(in WorldMarket.Base)_ | Sets every good's (sigma, phi): the reference city (Halifax, no berth) in REFERENCE_YEAR on the Historical path, trading nothing, sees floor = the literal export price and ceiling = the literal import price. |
| 790 | 4 | `private static double middle(Good g)` _(in WorldMarket.Base)_ |  |
| 796 | 78 | `private void calibrateCosts(Nations hist, double[] growth, double[][] plain, Work work)` _(in WorldMarket.Base)_ | Calibrate the conversion and freight, with the recipe's physical input bill already in the upstream goods' calibrated money. |
| 876 | 12 | `private int[] setting(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | The makers setting a zero-volume floor and ceiling, and the floor's buyer. |
| 890 | 16 | `private void fit(Traded t, double[] p)` _(in WorldMarket.Base)_ | One good's fit on its reference prices p (US$ a tonne): both sides calibrate its freight scale, one side leaves it to the class's median, none leaves it nothing. |
| 911 | 34 | `private void scale(double[][] kept)` _(in WorldMarket.Base)_ | Every good's freight scale where it has none (its class's median of the goods that calibrated, the overall median where its class has none), then its price scale and the reference floor and ceiling, from the reference... |
| 947 | 1 | `double[] referenceBand(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ | The reference city's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p (makers' mill prices): the best netback and the cheapest landed cost, with nothing traded. |
| 950 | 22 | `double[] bandAt(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | A site's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p, with nothing traded: referenceBand's read on that site's legs (the fill's own at no volume). |
| 974 | 18 | `private double findRho(Traded t, double[] p, double target)` _(in WorldMarket.Base)_ | The freight scale at which the reference city's ceiling over its floor is target, or NaN when none in RHO_MIN..RHO_MAX does. |
| 993 | 4 | `private double ratio(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ |  |
| 1001 | 3 | `int ownLevelGood(int gi)` _(in WorldMarket.Base)_ | The good whose price path a good's own part follows: its own, or for a made good with an own part the manufactures index's (machinery's); the good itself where machinery is not modelled. |
| 1010 | 16 | `double[] seen(int pg, double[] flat)` _(in WorldMarket.Base)_ | What good pg costs each nation from its finished prices in flat (goods x nations, as phat): on seller-valued files its cheapest landed quote in calibrated money over the literal mid-band price. |
| 1028 | 4 | `private static int priceNumber(Nations nations, Good g)` _(in WorldMarket.Base)_ | The price number of a good in a path's price layer (1-based), 0 where it has none. |
| 1040 | 8 | `double charge(Good g, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | The charge off a unit of copper in good g, in the copper's base-year price; 0 for a good that carries none. |
| 1050 | 3 | `private double levelOf(Nations nations, Good g, int year, int from)` _(in WorldMarket.Base)_ | A modelled good's price level in a year over the base year read, 1 where the good is not modelled. |
| 1062 | 17 | `void price(int gi, double[] slice, double[] flat, double[][] cache, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | Makes a made good's price in slice (its makers' mill prices over the base year's; its own solved part on entry, its price on leaving): in each maker's nation the sum of each input's share times what the input costs th... |
| 1086 | 11 | `void moveOntoLevel(int gi, double[] slice, double[] lam, int lamAt, double target)` _(in WorldMarket.Base)_ | A solve's start, moved as one onto the year's level: last year's answer left a root off its mean (the anchor) and a made good on its chained price, so every maker's price is scaled by target over the makers' w-weighte... |
| 1104 | 14 | `private double off(Traded t, double[] slice, double x, double[] p, double target, Legs legs)` _(in WorldMarket.Base)_ | How far the reference city's band stands off target with the makers' prices (slice) moved as one by exp(x): the log of the band over the band the calibration left (the literals where a side calibrated, 1 in the refere... |
| 1129 | 4 | `double anchor(int gi, double[] slice, double[] lam, int lamAt, double levelNow, double xStart)` _(in WorldMarket.Base)_ | A root's anchor (CU1's star 5, spec-world-prices 3.5): after its solve, its makers' prices are moved as one, its supply scale with them (a uniform move with lambda times exp(-(ES + ED) x) is the same equilibrium), unt... |
| 1135 | 86 | `double anchorTo(int gi, double[] slice, double[] lam, int lamAt, double target, double xStart, Legs legs)` _(in WorldMarket.Base)_ | The anchor's root-find on a site's legs to a target (the band with nothing traded over the calibration's): anchor's on the reference's, the hold's on the city's own (MA2). |
| 1229 | 6 | `double siteRead(int gi, double[] flat, Legs legs)` _(in WorldMarket.Base)_ | A good's band at a site with nothing traded over the band the calibration left it (the literals, at the reference), as the anchor reads it: a two-sided good's geometric middle, a one-sided good's side, from the good's... |
| 1240 | 9 | `double chainRead(int gi, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | What the chain makes of a made good's band at a site: each input's siteRead there by its share, plus its own part times the level its own part follows (ownLevel, the year's) over the level the literals stand on. |
| 1256 | 6 | `double hold(int gi, double[] slice, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | MA2's hold of a held good in the city's view (WorldMarket.hold): its makers' prices in slice moved as one by the anchor's root-find on the city's own legs until its band there is chainRead's, its inputs read from flat... |
| 1263 | 6 | `private static double median(List<Double> values)` _(in WorldMarket.Base)_ |  |

### THE YEAR'S INPUTS - growth and the price path, from the nations (lines 1274-1309)

| line | len | member | says |
|---:|---:|---|---|
| 1279 | 8 | `static double[] growth(Nations nations, int year, int baseYear, int n)` | Each nation's output in a year over its output in the base year; 1 where either is no number above 0. |
| 1289 | 12 | `static int[] priceIndices(Nations nations, Traded[] traded)` | For each modelled good, its number in the nations' price layer (1-based), 0 where it has none. |
| 1303 | 6 | `static double level(Nations nations, int priceIdx, int year, int baseYear)` | The mean mill price's target in a year over the base year's: the good's real price path, 1 where it has none. |

### THE SOLVE - one good's January, the nations alone (lines 1310-1600)

| line | len | member | says |
|---:|---:|---|---|
| 1315 | 23 | **type** `static final class Work` | One solve's scratch, sized for n nations: reused across goods, never kept. |
| 1325 | 12 | `Work(int n)` _(in WorldMarket.Work)_ |  |
| 1356 | 4 | `static int solve(Traded t, double[] gHat, double[] carve, boolean pin, double level, double tol, double[] phat, double[] lam, i...` | One good's solve, in place: phat[0..n) is each nation's mill price over the base year's and lam[lamAt] the world's supply scale, both the start and the answer. |
| 1370 | 103 | `static int solve(Traded t, double[] gHat, double[] supplyGrowth, double[] carve, boolean pin, double level, double tol, double[...` | The same solve with each maker's supply growth given apart from its nation's output (supplyGrowth, nullable: null is gHat, the nation's output over the base year's; demand reads gHat either way). |
| 1475 | 16 | `static double physicalDiagonal(Traded t, int i, double[] phat, double[] a, double[] phi, double[] h, double[] before, double[] ...` | Derivative of a maker's log clearing residual with respect to its log price, including every physically carved buyer. |
| 1496 | 1 | `static long guards()` | How many times the solve's guard has put an iterate back in this process. |
| 1503 | 97 | **type** `static final class Accel` | Anderson acceleration of a fixed-point iteration x -> g(x): it keeps the last few steps and moves x to the point their linear model says has no residual (the least-squares combination of the last differences), which t... |
| 1511 | 10 | `Accel(int maxDim)` _(in WorldMarket.Accel)_ |  |
| 1522 | 5 | `void reset()` _(in WorldMarket.Accel)_ |  |
| 1529 | 43 | `void mix(double[] x, double[] g, int dim)` _(in WorldMarket.Accel)_ | Replaces x with the next iterate, given g = G(x). |
| 1574 | 25 | `private boolean cholesky(int n)` _(in WorldMarket.Accel)_ | Solves ata gamma = atb for the first n unknowns by Cholesky; false if the matrix is not positive definite. |

### THE MARKET - one city's site, solved year and band (lines 1601-2248)

| line | len | member | says |
|---:|---:|---|---|
| 1606 | 1 | **type** `private record Solved(double[] prices, double[] scales, int[] passes)` | A solved year kept for the next city on the same world: the answer and how many sweeps each good took. |
| 1609 | 1 | **type** `private record SolveKey(Base base, Nations.Path path, long seed, int year, int warmYear, long start)` | What a solve is a function of: the file, the path and seed, the year, and the state it started from (its year and a fingerprint of its bits; -1 and 0 for cold). |
| 1623 | 74 | **type** `static final class Levels` | A water-filling with caps: sinks sorted by netback, best first, each with a slope (tonnes a year per US$ a tonne its netback may fall) and a cap (the most tonnes a year it takes). |
| 1629 | 40 | `Levels(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.Levels)_ |  |
| 1671 | 1 | `double capacity()` _(in WorldMarket.Levels)_ | The most the sinks take together, tonnes a year. |
| 1674 | 13 | `double level(double x)` _(in WorldMarket.Levels)_ | The level at which the sinks take x tonnes a year: the best netback for 0, -infinity past the caps. |
| 1689 | 4 | `double take(int k, double lam)` _(in WorldMarket.Levels)_ | What sink k takes at a level, tonnes a year. |
| 1695 | 1 | `double joinAt(int k)` _(in WorldMarket.Levels)_ | The tonnes a year at which sink k joins the fill. |
| 1700 | 87 | **type** `static final class StaticFill` | Analytic capped January sinks; true flats share their event's jump in proportion to capacity. |
| 1704 | 11 | `StaticFill(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.StaticFill)_ |  |
| 1715 | 1 | `double capacity()` _(in WorldMarket.StaticFill)_ |  |
| 1716 | 6 | `double[] atPrice(double level)` _(in WorldMarket.StaticFill)_ |  |
| 1722 | 1 | `static double sum(double[] q)` _(in WorldMarket.StaticFill)_ |  |
| 1724 | 12 | `void repair(double[] q, double requested)` _(in WorldMarket.StaticFill)_ | Rounding residue goes to an interior sink, never through a scale of the whole plan. |
| 1736 | 31 | `double[] at(double requested)` _(in WorldMarket.StaticFill)_ |  |
| 1768 | 16 | `double level(double x)` _(in WorldMarket.StaticFill)_ | Read the event bracket analytically, without inverting rounded allocations. |
| 1784 | 1 | `double take(int k, double level)` _(in WorldMarket.StaticFill)_ |  |
| 1785 | 1 | `double joinAt(int k)` _(in WorldMarket.StaticFill)_ |  |
| 1789 | 86 | **type** `private static final class SaleKernel` | Read-only January native state. |
| 1793 | 16 | `SaleKernel(Traded t, double phi, double lambda, double[] growth, double[] supplyGrowth, double[] start, double[] pJan, Legs legs)` _(in WorldMarket.SaleKernel)_ |  |
| 1809 | 6 | `double share(int i, int j)` _(in WorldMarket.SaleKernel)_ |  |
| 1815 | 13 | `SaleReply finish(Fill f, double[] q, double[] ph, int passes, double residual, double responseScale)` _(in WorldMarket.SaleKernel)_ |  |
| 1828 | 5 | `SaleReply trial(Fill f, double[] q, double[] seed, double scale)` _(in WorldMarket.SaleKernel)_ |  |
| 1833 | 5 | `boolean converged(SaleReply r)` _(in WorldMarket.SaleKernel)_ |  |
| 1839 | 23 | `double physicalResidual(SaleReply r)` _(in WorldMarket.SaleKernel)_ | Reconstruct physical sales from the raw bilateral values, independently of Work's native residual. |
| 1862 | 12 | `SaleReply value(Fill f, double[] target, double scale)` _(in WorldMarket.SaleKernel)_ |  |
| 1875 | 2 | **type** `private record SaleReply(double[] tonnes, double raw, double[] buyer, int[] supplier, double[] maker, doubl...` |  |
| 1882 | 79 | **type** `private static final class Fill` | The city's freight sides of one good at its site. |
| 1894 | 4 | `double[] saleTonnes(double x)` _(in WorldMarket.Fill)_ |  |
| 1898 | 5 | `synchronized SaleReply response(double x)` _(in WorldMarket.Fill)_ |  |
| 1904 | 12 | `SaleReply forecast(double x, int mutation)` _(in WorldMarket.Fill)_ | Mutation factories call the same forecast core, never a public runtime option. |
| 1916 | 1 | `double saleRaw(double x)` _(in WorldMarket.Fill)_ |  |
| 1917 | 1 | `synchronized int responseCount()` _(in WorldMarket.Fill)_ |  |
| 1925 | 8 | `double[] model(double x, double m)` _(in WorldMarket.Fill)_ | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 1935 | 9 | `double[] buyers(Good g, double unitsPerTonne, int n, double exportUnits)` _(in WorldMarket.Fill)_ | Who took a month's exports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.buyersAt() read (WN6). |
| 1946 | 14 | `double[] sellers(Good g, double unitsPerTonne, int n, double importUnits)` _(in WorldMarket.Fill)_ | Who sold a month's imports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.sellersAt() read (WN6). |
| 1963 | 1 | **type** `record Resolved(double step, double realised, double price, int served, int passes, int firstBuyerSupplier)` | The result of a re-solve (see resolve): the month's step and the nations' answer with the city's tonnes delivered, and the gross price at the actual plan's buyers (tonne-weighted), in US$ a tonne; realised is the all-... |
| 1964 | 2 | **type** `record SaleEvidence(Traded traded, double[] growth, double[] supplyGrowth, double lambda, double[] tonnes, ...` |  |
| 1966 | 6 | `SaleEvidence saleEvidence(int gi, double x)` |  |
| 1972 | 3 | `java.util.function.DoubleUnaryOperator forecastForCheck(int gi, int mutation)` |  |
| 1975 | 1 | `Legs legsForCheck()` |  |
| 1976 | 1 | `double saleDemand(int gi, int nation)` |  |
| 1977 | 6 | `static Curve saleCurveForCheck(double[] net, double[] slope, double[] cap, double unitsPerTonne)` |  |
| 1983 | 1 | `double saleLevelForCheck(int gi, double x)` |  |
| 1984 | 1 | `double rawSaleForCheck(int gi, double x)` |  |
| 1985 | 1 | `int responseCount(int gi)` |  |
| 1988 | 1 | **type** `public record Allocation(double[] exportUnitsTo, double[] importUnitsFrom)` | Who took this month's exports and who sold this month's imports, by nation (index nation - 1), in game units. |
| 2008 | 187 | **type** `public static final class Curve` | One good's curve at the city's site, frozen when the fills were last rebuilt (WN6; docs/studies/spec-nations.md 8, the Trade screen's Partners board): everything the screen draws of "where the next tonne goes" - the e... |
| 2017 | 2 | **type** `public record Sink(int supplier, int buyer, double netback, double freight, double buyerPrice, double slope...` _(in WorldMarket.Curve)_ | One sink of the sale side: a binding supplier whose best buyer takes the city's tonnes. |
| 2021 | 2 | **type** `public record Seller(int nation, double mill, double landed, double freight, double slopeUnits, double capU...` _(in WorldMarket.Curve)_ | One seller of the purchase side: a maker landed at the city. |
| 2031 | 1 | **type** `public record Level(double level, int nation, int supplier, int taking)` _(in WorldMarket.Curve)_ | The level of one side at a volume, and the nation that sets it. |
| 2034 | 1 | **type** `public record Point(double share, double units, double net, double world)` _(in WorldMarket.Curve)_ | One point of the chart: a share of the world's use, the same in game units a month, the month's line (netAt) and the world's line with no imports (floorAt(units, 0)). |
| 2043 | 26 | `private Curve(Good good, double sigma, double unitsPerTonne, double worldUse, int n, Fill fill, double[] mill)` _(in WorldMarket.Curve)_ |  |
| 2070 | 1 | `public Good good()` _(in WorldMarket.Curve)_ |  |
| 2073 | 1 | `public double sigma()` _(in WorldMarket.Curve)_ | The price scale: the band's unit is sigma times US$ a tonne. |
| 2076 | 1 | `public double unitsPerTonne()` _(in WorldMarket.Curve)_ | Game units in a tonne. |
| 2079 | 1 | `public double worldUseTonnesYear()` _(in WorldMarket.Curve)_ | The world's use of the good in the year solved: every nation's demand summed (the nations' own, without the city's), tonnes a year. |
| 2082 | 1 | `public double worldUseUnitsMonth()` _(in WorldMarket.Curve)_ | The world's use of the good in game units a month. |
| 2085 | 1 | `public double worldSlope()` _(in WorldMarket.Curve)_ | The world's answer within the year, in the model's own unit: tonnes a year (sold less bought) it takes to move the world price one US$ a tonne. |
| 2088 | 1 | `public double worldSlopeUnits()` _(in WorldMarket.Curve)_ | The world's answer in the screen's units: game units a month (sold less bought) that move the band one unit. |
| 2091 | 1 | `public double shareOfWorldUse(double unitsMonth)` _(in WorldMarket.Curve)_ | A volume in game units a month as a share of the world's use a year (the share points() and the records use). |
| 2094 | 1 | `public double saleCapacityUnits()` _(in WorldMarket.Curve)_ | What the sale side's sinks take together, game units a month (past it the floor is 0). |
| 2097 | 1 | `public double purchaseCapacityUnits()` _(in WorldMarket.Curve)_ | What the purchase side's sellers sell together, game units a month (past it the ceiling is the scarcity bound). |
| 2100 | 1 | `public List<Sink> sinks()` _(in WorldMarket.Curve)_ | The sale side's sinks, best netback first (the order they join). |
| 2103 | 1 | `public List<Seller> sellers()` _(in WorldMarket.Curve)_ | The purchase side's sellers, cheapest landed first (the order they join). |
| 2105 | 1 | `private double tonnes(double units)` _(in WorldMarket.Curve)_ |  |
| 2108 | 4 | `double[] band(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band, {floor, ceiling}: WorldMarket.band()'s own body (it calls this), so the two agree to the bit. |
| 2114 | 3 | `public double netAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | The month's line: what the fills alone net at this volume of exports (the level), before the world's answer; -infinity past every cap, NaN with no buyers. |
| 2119 | 1 | `public double floorAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's floor at last month's exports and imports: exactly band()[0]. |
| 2122 | 1 | `public double ceilingAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's ceiling at last month's exports and imports: exactly band()[1]. |
| 2125 | 4 | `public double worldAnswerAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The market adjustment from January's plan level to the raw bounded floor, including the original import offset; undefined past exhaustion. |
| 2131 | 1 | `public double[] buyersAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Who takes this month's exports, game units by nation (index nation - 1): exactly allocate()'s exportUnitsTo. |
| 2134 | 1 | `public double[] sellersAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | Who sells this month's imports, game units by nation (index nation - 1): exactly allocate()'s importUnitsFrom. |
| 2137 | 4 | `public int buyersTaking(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | How many sinks take at a volume of exports: the first ones in join order whose netback is above the level (the same test buyersAt makes). |
| 2143 | 10 | `public Level levelAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | January's plan level and its next eligible buyer and supplier; the native price response is in floorAt. |
| 2155 | 8 | `public Level costLevelAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | The landed cost every taking seller asks at this volume of imports, and the seller that joined last (what sets the ceiling); at 0, the cheapest landed seller. |
| 2165 | 5 | `public List<Sink> nextBuyers(double exportUnitsMonth, int k)` _(in WorldMarket.Curve)_ | The next k buyers not yet taking at this volume of exports, in the order they join, each with the volume (and share of the world's use) it joins at. |
| 2172 | 1 | `public List<Point> points()` _(in WorldMarket.Curve)_ | The chart's grid, POINTS of them. |
| 2179 | 15 | `public List<Point> points(int count)` _(in WorldMarket.Curve)_ | The chart's grid: count points log-spaced in the share of the world's use from POINTS_FROM_SHARE to POINTS_TO_SHARE or the sale side's capacity, whichever is less, each {share, game units a month, the month's line (ne... |
| 2224 | 24 | `public WorldMarket(Base base, Nations nations)` | A market on a Base for a world's nations, standing at the reference city (Halifax, no berth) until it is told where. |

### where the city stands (lines 2249-2300)

| line | len | member | says |
|---:|---:|---|---|
| 2252 | 8 | `public void setSite(double lat, double lon, boolean berth)` | Puts the city at a point (an Earth city), with or without a berth: its host is the owner of the point. |
| 2262 | 9 | `public void setStandIn(long groundSeed, boolean berth)` | Puts the city where a generated world's ground seed says (D23): a coastal nation drawn by its output, at its node, that nation its host. |
| 2273 | 7 | `public void setBerth(boolean berth)` | Gives the city a berth, or takes it away; the legs are worked out again only if that changes it. |
| 2282 | 1 | `public int standIn(long groundSeed)` | The nation a generated world's ground seed stands the city in (D23; see Base.standIn): the one setStandIn uses, 1-based. |
| 2285 | 1 | `public int host()` | The nation the city stands in, 1-based. |
| 2288 | 1 | `public boolean berth()` | Whether the city has a berth. |
| 2297 | 3 | `int baseYearRead()` | The year growth() and level() read as the base (EP1): the trade table's year (Base.baseYear, 2019) on Historical, whose stand-in century holds the file's first year's world, so its founding ratio is what it was; on a ... |

### the January solve (lines 2301-2388)

| line | len | member | says |
|---:|---:|---|---|
| 2313 | 56 | `public void solveYear(int year)` | Solves every good for a year, from the last year solved (or from p-hat = 1 and lambda = 1 for the first), and reads the band structures at the site. |
| 2371 | 1 | `public int solvedYear()` | The year solved, -1 before the first. |
| 2374 | 1 | `public double lastSolveMillis()` | The time the last solveYear took, milliseconds (the cache's answer included). |
| 2377 | 4 | `public int passes(Good g)` | The sweeps a good's last solve took (0 for a good the market does not model or from the cache's answer's own count). |
| 2382 | 6 | `private static long fingerprint(double[] a, double[] b)` |  |

### what a solved year implies: prices, demand, supply, and then at the site the sorted sides (lines 2389-2577)

| line | len | member | says |
|---:|---:|---|---|
| 2391 | 57 | `private void deriveSolution()` |  |
| 2449 | 21 | `private void refill()` |  |
| 2472 | 19 | `private double pairShare(int gi, Traded t, int k, int j)` | The supplier's share of what a buyer receives: physical tonnes for seller-valued files, the legacy composite share otherwise. |
| 2493 | 84 | `private Fill fill(int gi, double[] p, double[] d, double[] s)` | One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). |

### the hold: the city's view of the manufactures (MA2) (lines 2578-2611)

| line | len | member | says |
|---:|---:|---|---|
| 2593 | 18 | `private void hold()` | Sets the prices the city meets each good's makers at (met): the nations' own (price), but for a HELD good, whose makers' prices the city meets moved as one (Base.hold, the anchor's root-find on the city's own legs, it... |

### the city's month: the fills and the band (lines 2612-2661)

| line | len | member | says |
|---:|---:|---|---|
| 2619 | 5 | `double[] model(int gi, double x, double m)` | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 2635 | 6 | `public double[] band(Good g, double exportUnitsLastMonth, double importUnitsLastMonth)` | The band for a good in the game's money, thousands of world dollars a game unit: {floor, ceiling}, from last month's exports and imports in game units. |
| 2648 | 8 | `public Allocation allocate(Good g, double exportUnits, double importUnits)` | Who took this month's exports and who sold this month's imports, from the same fills at those volumes: the tonnes a binding supplier's sink takes are its slope times what its best buyer's netback leaves over the fill'... |
| 2657 | 4 | `private static void scale(double[] a, double sum, double total)` |  |

### reads for the wiring and the screens (lines 2662-2708)

| line | len | member | says |
|---:|---:|---|---|
| 2665 | 1 | `public boolean trades(Good g)` | Whether the market models this good and the city has a side of it. |
| 2672 | 5 | `public Curve curve(Good g)` | A good's curve at the site (WN6): null for a good the market does not model or one with no price scale, and before a year is solved. |
| 2679 | 1 | `public int nationCount()` | How many nations there are. |
| 2682 | 1 | `public String iso3(int nation)` | A nation's ISO code, 1-based. |
| 2685 | 1 | `public String name(int nation)` | A nation's name. |
| 2688 | 1 | `public double nodeLat(int nation)` | The latitude of a nation's node. |
| 2691 | 1 | `public double nodeLon(int nation)` | The longitude of a nation's node. |
| 2694 | 5 | `public double millPrice(Good g, int nation)` | A nation's mill price for a good in the game's money (sigma times the model's), NaN for a nation that makes none or a good not modelled. |
| 2701 | 7 | `public double buyerPrice(Good g, int nation)` | What the cheapest landed seller asks a nation's buyers for a good, in the game's money; NaN where none reaches. |

### the save (lines 2709-2780)

| line | len | member | says |
|---:|---:|---|---|
| 2712 | 1 | `public double[] savedPrices()` | Every modelled good's mill prices over the base year's, dense, good-major (goods x nations): what the save keeps of the solve. |
| 2715 | 1 | `public double[] savedScales()` | Every modelled good's supply scale, in the same order. |
| 2726 | 35 | `public double[] lnTermsOfTrade()` | Each nation's terms of trade in the year solved, in logs against the base year (index nation - 1; WN4, spec-exchange-rates 3.7): the log of its export price index over its import price index. |
| 2766 | 14 | `public boolean restore(int year, double[] prices, double[] scales)` | Restores a solved year from what the save kept, deriving everything without solving: the bands and allocations are bit for bit what the solve gave. |

### FOR THE CHECK - what a harness reads that the game does not (lines 2781-2966)

| line | len | member | says |
|---:|---:|---|---|
| 2785 | 1 | `Base base()` |  |
| 2788 | 1 | `int indexOf(Good g)` | A good's index among the modelled, -1 if none. |
| 2791 | 1 | `double[] phat(int gi)` | A good's mill prices over the base year's, as solved. |
| 2793 | 1 | `double lambda(int gi)` |  |
| 2795 | 1 | `double[] gHat()` |  |
| 2798 | 1 | `double levelTarget(int gi)` | The mean mill price's target for a good this year. |
| 2801 | 1 | `double[] supply(int gi)` | A good's makers' supply this year, tonnes a year, a copy: what they sell at the solved price, a root's as the solve has it. |
| 2804 | 1 | `double charge(Good g)` | The charge this year's copper carries into a good (Base.charge): 0 for a good that carries none. |
| 2807 | 1 | `double ownLevelTarget(int gi)` | The level of the price path a good's own part follows this year (the manufactures index's for a made good with an own part): the target of its solve. |
| 2810 | 1 | `double anchorTarget(int gi)` | The level a root's reference band is anchored to this year: its path's level over the level the literals stand on. |
| 2813 | 1 | `int muv()` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled. |
| 2816 | 1 | `double demand(int gi, int nation)` | A nation's use of a good this year (1-based), tonnes a year. |
| 2819 | 4 | `double worldUse(int gi)` | The world's use of a good this year, tonnes a year. |
| 2825 | 5 | `double[] extremes(int gi)` | A good's city-side figures: {first netback, cheapest landed cost, the world's slope}, US$ a tonne and tonnes a year per US$ a tonne. |
| 2832 | 6 | `double[][] sellers(int gi, double x)` | The sinks the fill at x tonnes a year serves, in the order they join: rows of {the best buyer's nation (1-based), tonnes a year, its netback before the sale, the level at the end of the fill (-infinity past every cap)... |
| 2840 | 7 | `double[][] sellSide(int gi)` | A good's sinks at the site by netback, best first: {the best buyer's nation (1-based), slope (tonnes a year per US$ a tonne), its netback US$ a tonne, the binding supplier's nation, cap tonnes a year}. |
| 2849 | 7 | `double[][] buySide(int gi)` | A good's makers at the site by landed cost, cheapest first: {nation (1-based), slope, landed cost US$ a tonne, cap tonnes a year}. |
| 2858 | 5 | `double[] capacities(int gi)` | What all a good's sinks take together at the site, and all its sellers sell: {tonnes a year, tonnes a year}. |
| 2865 | 5 | `static void forgetSolves()` | Forgets the solved years every market shares, so the next solve is a fresh one (a harness proves a solve repeats itself, not that the cache does). |
| 2872 | 5 | `void holdChain(boolean on)` | For the check: whether the city's view holds the HELD goods (MA2), so a harness can read the market as before it beside the hold; true unless told. |
| 2879 | 1 | `double siteRead(int gi)` | A good's band at the city's site with nothing traded over its literals', as the hold reads it, in the city's view (a held good as held). |
| 2882 | 1 | `double chainRead(int gi)` | What the chain makes of a made good's band at the city's site this year, its inputs read in the city's view (Base.chainRead, its own part on the year's level). |
| 2885 | 4 | `double heldMove(int gi)` | A good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read. |
| 2890 | 4 | `private double[] view()` |  |
| 2896 | 7 | `double servedPrice(int gi, double x)` | The landed price at the buyers the fill at x tonnes a year serves, before the sale, weighted by the tonnes; the best buyer's where it sells nothing. |
| 2905 | 6 | `double joinsAt(int gi, int nation)` | The tonnes a year of sales at which the fill reaches a nation's buyers (1-based; it reaches them through the best buyer of their binding supplier), or NaN if it never does. |
| 2918 | 48 | `Resolved resolve(int gi, double x)` | The check's re-solve of the month's step: the fill at x tonnes a year sold, then the nations' solve again with the tonnes the fill delivers taken out of their buyers' demand (their spending on the nations' goods P-hat... |

### SORTING - indices by a key, stable, no boxing (lines 2967-3002)

| line | len | member | says |
|---:|---:|---|---|
| 2972 | 3 | `static void sortBy(int[] idx, int len, double[] key, boolean descending)` | Sorts idx[0..len) by key[idx], descending or ascending; equal keys keep the order they were given in. |
| 2976 | 22 | `private static void mergeSort(int[] a, int[] tmp, int lo, int hi, double[] key, boolean desc)` |  |
| 2999 | 3 | `private static boolean before(double[] key, int x, int y, boolean desc)` |  |

