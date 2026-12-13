# WorldMarket.java - 3,937 lines · 258 methods · 51 constants · model

`ham/citybuildersim/WorldMarket.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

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
> The game and immutable screen snapshots share the same January-bid forecast:
> physical buyer capacities respond to native prices through one percent of world
> use. The continuous tail freezes those endpoint capacities and keeps the original
> uniform world response. WorldMarketCheck holds full quantities, each country's
> receipts and the native physical balance on both world files.

**Uses:** [Good](Good.md) (50), [Nations](Nations.md) (19), [WorldData](WorldData.md) (17), [BoundedLeastSquares](BoundedLeastSquares.md) (12), [WorldChain](WorldChain.md) (3), [World](World.md) (3), [Freight](Freight.md) (1), [PriceLevel](PriceLevel.md) (1)

**Used by (21):** [CallPartners](CallPartners.md), [CopperRefiningCheck](CopperRefiningCheck.md), [DenominationCheck](DenominationCheck.md), [ForeignCheck](ForeignCheck.md), [Game](Game.md), [GlobeCheck](GlobeCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [MapView](MapView.md), [Markets](Markets.md), [MonetaryCheck](MonetaryCheck.md), [PartnerCallsCheck](PartnerCallsCheck.md), [PartnerTrade](PartnerTrade.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md), [WorldChain](WorldChain.md), [WorldMarketCheck](WorldMarketCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md)

## Sections

| line | section |
|---:|---|
| 71 | THE DIALS - each with its source: (est.) is the game's estimate |
| 206 | THE MATH - StrictMath, so a solve is the same on every machine |
| 239 | A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration |
| 385 | THE LEGS - the city's freight to the nations, from where it stands |
| 395 | THE BASE - the file's, immutable, once a process |
| 562 | · what a caller reads |
| 638 | · places |
| 737 | · the calibration |
| 1029 | · the chain's January (CU2; docs/studies/spec-world-prices.md 3) |
| 1253 | · the hold (MA2; docs/studies/manufacturing-margin.md 7.3) |
| 1305 | THE YEAR'S INPUTS - growth and the price path, from the nations |
| 1341 | THE SOLVE - one good's January, the nations alone |
| 1772 | THE MARKET - one city's site, solved year and band |
| 3066 | · where the city stands |
| 3118 | · the January solve |
| 3206 | · what a solved year implies: prices, demand, supply, and then at the site the sorted sides |
| 3395 | · the hold: the city's view of the manufactures (MA2) |
| 3429 | · the city's month: the fills and the band |
| 3479 | · reads for the wiring and the screens |
| 3526 | · the save |
| 3598 | FOR THE CHECK - what a harness reads that the game does not |
| 3902 | SORTING - indices by a key, stable, no boxing |

## Enum constants

| line | constant | says |
|---:|---|---|
| 197 | `WorldMarket.Fit.CALIBRATED` | Both sides are the city's and both literals are met exactly. |
| 199 | `WorldMarket.Fit.ONE_SIDED` | The city has one side of it; the freight scale is its class's median and the price scale meets that side. |
| 201 | `WorldMarket.Fit.CLASS_MEDIAN` | Two sides but no freight scale reproduces their ratio; the class median stands and the price scale meets the ceiling. |
| 203 | `WorldMarket.Fit.NONE` | The city has neither side (or the world lacks the good): nothing to read. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 76 | `WorldMarket.SOLVE_TOL` | `1e-4` | How close every maker's sales must come to its supply, and the price index to its path, for a January to stop: 0.01% (spec-nations 4.3). |
| 79 | `WorldMarket.SOLVE_MAX_PASSES` | `2_000` | The most sweeps a good's January takes before it stops and says so in the log. |
| 82 | `WorldMarket.SUPPLY_ELASTICITY` | `.4` | Supply's elasticity to a maker's own mill price (est.: the nations prototype's ES). |
| 85 | `WorldMarket.DEMAND_ELASTICITY` | `.5` | Demand's elasticity to a buyer's price index (est.: the nations prototype's ED). |
| 88 | `WorldMarket.HOME_KM` | `300` | A nation's haul to itself, km by land, no handling: the city's leg to its host (est.: the prototype's). |
| 91 | `WorldMarket.ENTRY_NODES` | `6` | How many other nations' nodes, nearest by great circle, a city can enter the world through, besides its host. |
| 94 | `WorldMarket.MAX_LAND_KM` | `2_500` | The farthest, by great circle, a node is reached by land from the city, km; a city with a berth reaches a coastal node by sea at any distance (est.). |
| 97 | `WorldMarket.REFERENCE_LAT` | `44.65, REFERENCE_LON = - 63.57` | The reference city's place, Halifax: where the game's literals are the world's prices (D12). |
| 100 | `WorldMarket.REFERENCE_YEAR` | `2025` | The year the literals are set in (the Historical path's last year of data, seed-free). |
| 103 | `WorldMarket.SOLVES_KEPT` | `64` | The solved years kept in the process-wide cache, so harness cities on one world share a January. |
| 106 | `WorldMarket.BASE_MS` | `2_000` | The Base on the full file, read and calibrated, takes at most this many milliseconds. |
| 109 | `WorldMarket.SOLVE_COLD_MS` | `600` | The founding solve (the calendar's first year, every good, from p-hat = 1) takes at most this many milliseconds. |
| 112 | `WorldMarket.SOLVE_WARM_MS` | `60` | A January (every good, from last year's answer) takes at most this many milliseconds. |
| 115 | `WorldMarket.BAND_MONTH_US` | `200` | A month's bands for every good take at most this many microseconds. |
| 118 | `WorldMarket.ACCEL_MEMORY` | `5` | The steps Anderson's acceleration remembers: the solve is a fixed-point iteration that closes about a tenth of its distance a pass, and the last few steps tell it where it is going. |
| 121 | `WorldMarket.ACCEL_BACK` | `10` | The solve forgets what the acceleration remembers when a pass's worst error is this many times the pass before's (the model has stopped being linear there). |
| 124 | `WorldMarket.SHARE_FLOOR` | `1e-3` | The least share of a buyer's composite a binding supplier is taken to have, so that a supplier that sells the buyer next to nothing does not make its sink's slope infinite (est.). |
| 127 | `WorldMarket.MAX_STEP` | `1` | The most a maker's log price moves in one pass, whatever its imbalance (a factor of e: the first passes of a cold solve start far away). |
| 130 | `WorldMarket.RESOLVE_TOL` | `1e-7` | The tolerance of the re-solve the check judges the month's step against (the nations' solve with the city's tonnes delivered). |
| 133 | `WorldMarket.RESOLVE_FLOOR` | `1e-6` | The least share of a buyer's demand a delivered city can leave to the nations in the re-solve (a floor, so spending stays above zero). |
| 136 | `WorldMarket.SALE_RESPONSES_KEPT` | `64` | A snapshot retains this many exact-volume responses, shared by the live band and its Curve. |
| 138 | `WorldMarket.SALE_REACH` | `.01` | Native valuation covers WN3's documented one-percent accuracy reach; larger sales use the continuous original tail. |
| 140 | `WorldMarket.SALE_ZERO_TOL` | `1e-13` | The numerical zero is tighter than the original native response tolerance, preserving January anchors. |
| 142 | `WorldMarket.SALE_FORECAST_TOL` | `1e-9` | Internal initial-forecast target; every final answer certifies the original RESOLVE_TOL law. |
| 144 | `WorldMarket.SALE_PLAN_ATTEMPTS` | `SOLVE_MAX_PASSES` | All native systems, line-search trials, failed bases and final certificates share this per-query budget. |
| 146 | `WorldMarket.SALE_MASS_TOL` | `1e-12` | Complete requested quantity is conserved to this relative arithmetic tolerance. |
| 148 | `WorldMarket.SALE_ROOT_TOL` | `2e-13` | An early scalar root is refined by the full-request physical certificate. |
| 150 | `WorldMarket.SALE_CONTINUATION_ATTEMPTS` | `48` | Only a failed direct native solve may try this many fixed-plan continuation stages. |
| 152 | `WorldMarket.SALE_MIN_STAGE` | `0x1.0p - 20` | A continuation stage cannot be smaller than this fraction of its fixed target. |
| 155 | `WorldMarket.RHO_MIN` | `1e-5, RHO_MAX = 1e5` | The range the freight scale is looked for in, a multiple of the file's reference freight (the scan then bisects between two neighbours). |
| 158 | `WorldMarket.RHO_SCAN` | `80, RHO_BISECT = 200` | The scan's steps across RHO_MIN to RHO_MAX, and the bisection's cap. |
| 161 | `WorldMarket.PHI_FALLBACK` | `1` | The freight scale a world with no good that calibrates stands on (est.: the file's reference freight as it is). |
| 164 | `WorldMarket.CHARGE_LITERAL` | `.054` | The two charges the literals were set on (treatment and refining), over that year's copper price: 2024's benchmark over 2024's price (CU1 section 5; call star 6 (a)). |
| 167 | `WorldMarket.REFINING_PART` | `.36` | The refining charge's part of the two charges (2024's benchmark: 8.0 of 22.2 cents a pound); anode carries this part, concentrate both. |
| 170 | `WorldMarket.CHARGE_LEAVES` | `.05` | The least a charge leaves of the copper in a good (a charge is taken off the copper's cost before the floor). |
| 173 | `WorldMarket.PRICE_FLOOR` | `1e-6` | The least a made good's price ratio may be: a price is floored above zero. |
| 176 | `WorldMarket.ANCHOR_TOL` | `1e-10` | The anchor's root-find stops within this of its target, in logs, or after ANCHOR_READS reads of the reference band, whichever comes first. |
| 179 | `WorldMarket.ANCHOR_READS` | `40` | The most reads of the reference band one root's anchor takes. |
| 182 | `WorldMarket.ANCHOR_OPEN_STEPS` | `12` | The most steps the anchor takes while its bracket is open, each at most ANCHOR_STEP in the log of the move. |
| 185 | `WorldMarket.ANCHOR_STEP` | `3` | The most the anchor moves the prices in one step of its search, in logs (a factor of e cubed). |
| 188 | `WorldMarket.ANCHOR_LOW` | `- 50` | What the anchor's search reads where the band's side is not above 0 (a price below its freight): this far below the target, in logs, so the prices are moved up. |
| 191 | `WorldMarket.HELD` | `java.util.Collections.unmodifiableSet(java.util.EnumSet.of(Good.FABRICATED_ST...` | The manufactured goods held to their chain at the city's site each January (MA2; MA1's star 4, docs/studies/manufacturing-margin.md 7.3): what Manufacturing and Automotive make. |
| 406 | `WorldMarket.Base.LOADED` | `new HashMap<>()` |  |
| 407 | `WorldMarket.Base.OF` | `new IdentityHashMap<>()` |  |
| 1303 | `WorldMarket.STAND_IN` | `0x57A4D1` | Draws a stand-in's nation (Nations.scramble's "what"). |
| 1664 | `WorldMarket.GUARDS` | `new java.util.concurrent.atomic.AtomicLong()` | How many passes the solve's guard has put back, this process (see solve): 0 on a solve that never left the numbers. |
| 1782 | `WorldMarket.SOLVES` | `new LinkedHashMap<>(16,.75f, true) { @ Override protected boolean removeEldes...` |  |
| 2816 | `WorldMarket.Curve.POINTS_FROM_SHARE` | `1e-5` | Where the points() grid starts, as a share of the world's use of the good a year (WN6). |
| 2818 | `WorldMarket.Curve.POINTS_TO_SHARE` | `.30` | Where the points() grid stops at the latest, as a share of the world's use a year: sooner if the sale side's caps end first (WN6). |
| 2820 | `WorldMarket.Curve.POINTS` | `48` | How many points() draws (WN6: the chart's resolution). |
| 3446 | `WorldMarket.SCARCITY_MULTIPLE` | `4` | Where the ceiling stops when the city buys more than every seller makes, as a multiple of the cheapest landed cost: past every cap the fill has no level (infinity), and a market's strike needs a finite ceiling. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 249 | `final Good good` |  |
| 250 | `final String key, goodClass` |  |
| 251 | `final int number, n` |  |
| 252 | `final double eps, unitsPerTonne` |  |
| 254 | `final double[] v` | Each maker's base-year US$ a tonne; old files and incomplete export weights use the good's global value. |
| 255 | `final double[] make, use, ownX, ownPi` |  |
| 256 | `final int[] sStart, sBuyer, bStart, bMaker` |  |
| 257 | `final double[] sX, sPi, bX, bPi` |  |
| 258 | `final boolean sellerValues` |  |
| 259 | `final int[] makers, users` |  |
| 260 | `final double[] w, s0, d0` |  |
| 261 | `double sigma` |  |
| 262 | `Fit fit` |  |
| 264 | `double refFloor` | The reference city's floor and ceiling in the game's money, 2025, as the calibration left them. |
| 409 | `final int n` |  |
| 410 | `final String[] iso, name` |  |
| 411 | `final double[] lat, lon, baseOutput` |  |
| 412 | `final boolean[] landlocked` |  |
| 413 | `final int baseYear` |  |
| 415 | `final int standInYears` | The years the reader made before the file's first (WorldData.standInYears()): 100 for the full file. |
| 416 | `final double radius, seaUsd, landUsd, handlingUsd, landDetour, seaDetour` |  |
| 418 | `final double[] freight` | US$ a tonne between nations, row-major (from * n + to), 0 on the diagonal. |
| 420 | `final int[] areaSeller` | For an owner number above n (an area), the nation that sells its land, 1-based, or 0. |
| 421 | `final Traded[] traded` |  |
| 422 | `final int[] indexOf` |  |
| 424 | `final WorldChain chain` | The chain: which goods are made of which, their shares, and the order the January solves them in (CU2). |
| 426 | `final int muv` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled: a made good's own part follows its price path. |
| 428 | `final boolean costChain` | Seller-valued files price a recipe in one currency; the legacy file keeps its original index arithmetic. |
| 430 | `final double[] conversion` | Reference conversion (or a series good's quality factor), calibrated with its actual freight, never a seller's export unit value. |
| 432 | `final double[] quoteBasis` | A one-sided reference quote's delivery/netback basis, in calibrated money: fixed freight is not conversion and does not follow MUV. |
| 438 | `double[] refLevel, plainPhi, plainSigma` | What the calibration leaves for the January's anchor and charge: each good's Historical price level in REFERENCE_YEAR over the base year (the level the literals stand on), the same for copper and for the manufactures ... |
| 439 | `Fit[] plainFit` |  |
| 440 | `double refCopper` |  |
| 441 | `final int refHost` |  |
| 442 | `final Legs reference` |  |
| 443 | `final long buildMillis` |  |
| 444 | `private final WorldData owners` |  |
| 445 | `private final Map<Good, Double> exportLiterals` |  |
| 447 | `final int[] fits` | How many goods calibrated, and how many were one-sided, fell back to the class median, or have no side. |
| 449 | `private double[] commodity` | Each nation's commodity share of exports (commodityShare), worked on first use. |
| 1347 | `final double[] u, a, phi, h, x, g, lnMake, clearing` |  |
| 1348 | `final boolean[] spendingFloor` |  |
| 1349 | `final Accel accel` |  |
| 1351 | `double[] good` | The plain step from the last pass whose error was a number, and whether there is one: what the guard puts back (see solve). |
| 1352 | `boolean have` |  |
| 1354 | `double worst, levelError` | The worst clearing error and the level error at the last pass, for the log. |
| 1545 | `final Traded t` |  |
| 1546 | `final int n, k` |  |
| 1547 | `final double[] growth, supplyGrowth, template` |  |
| 1548 | `final double lambda` |  |
| 1549 | `final int[] makerAt` |  |
| 1550 | `final double[][] pair` |  |
| 1551 | `final int[][] pairUsers` |  |
| 1675 | `final int m` |  |
| 1676 | `final double[][] dF, dG` |  |
| 1677 | `final double[] fPrev, gPrev, f, gamma, atb` |  |
| 1678 | `final double[][] ata` |  |
| 1679 | `int cols, next` |  |
| 1680 | `boolean have` |  |
| 1795 | `final int len` |  |
| 1796 | `final double[] net, slope, cap` |  |
| 1797 | `private final int[] joinEvent` |  |
| 1798 | `private final double[] evLam, evT, evSm, evSmn, evSc` |  |
| 1872 | `final int len` |  |
| 1873 | `final double[] net, slope, cap, fall, events` |  |
| 1874 | `final double total` |  |
| 2022 | `final Traded t` |  |
| 2023 | `final double phi, lambda, world` |  |
| 2024 | `final double[] growth, supplyGrowth, start, zero, p0, pJan, demand, power, fc, fp` |  |
| 2084 | `final Fill f` |  |
| 2085 | `final boolean inferStrictBounds` |  |
| 2086 | `final double x, priceScale` |  |
| 2087 | `final int nk` |  |
| 2088 | `final NativeRepair repair` |  |
| 2089 | `final int[] buyers` |  |
| 2090 | `final double[] y, u` |  |
| 2091 | `final double limit` |  |
| 2092 | `SystemData latest` |  |
| 2093 | `final int[] face` |  |
| 2094 | `boolean nativePolish` |  |
| 2095 | `boolean conservativeProfile` |  |
| 2096 | `int sameQueryRestarts` |  |
| 2097 | `final boolean[] interior` |  |
| 2098 | `Physical certificatePhysical` |  |
| 2099 | `double w` |  |
| 2100 | `int attempts, reseeds` |  |
| 2101 | `final java.util.HashSet<String> pivotSignatures` |  |
| 2299 | `int singleSelected` |  |
| 2666 | `double[] buyerPrice, nationsBuyer` | What the cheapest landed seller asks each buyer, as the city's fills read it; nationsBuyer the nations' own (the same but for a held good, MA2). |
| 2667 | `double slope` |  |
| 2668 | `int ns, nb` |  |
| 2669 | `int[] sNation, sBuyer, bNation` |  |
| 2670 | `StaticFill sell` |  |
| 2671 | `Levels buy` |  |
| 2672 | `SaleKernel kernel` |  |
| 2674 | `volatile java.util.function.DoubleConsumer responseMissForCheck` | The cache check pauses one actual miss before its pure forecast. |
| 2675 | `private final Map<Double, SaleReply> responses` |  |
| 2842 | `private final Good good` |  |
| 2843 | `private final double sigma, unitsPerTonne, worldUse` |  |
| 2844 | `private final int n` |  |
| 2845 | `private final Fill fill` |  |
| 2846 | `private final List<Sink> sinks` |  |
| 2847 | `private final List<Seller> sellers` |  |
| 3013 | `private final Base base` |  |
| 3014 | `private final Nations nations` |  |
| 3015 | `private final int n, goodCount` |  |
| 3016 | `private final int[] priceIdx` |  |
| 3017 | `private final Work work` |  |
| 3018 | `private double[] phat, lambda, gHat` |  |
| 3019 | `private int[] passes` |  |
| 3020 | `private int year` |  |
| 3021 | `private long solveNanos` |  |
| 3022 | `private double[][] price, demand, supply, elastic, aSolved, phiSolved` |  |
| 3023 | `private Fill[] fills` |  |
| 3024 | `private boolean fillsFresh` |  |
| 3026 | `private volatile Curve[] curves` | Each good's curve (null for a good with no price scale), rebuilt with the fills and published through this field for the screen's thread (WN6). |
| 3028 | `private double siteLat` |  |
| 3029 | `private boolean berth` |  |
| 3030 | `private Legs legs` |  |
| 3032 | `private boolean holds` | Whether the city's view holds the HELD goods to their chain (MA2): always, but for the check's reading as before it (holdChain). |
| 3034 | `private double[][] met` | The mill prices the city meets each good's makers at (US$ a tonne, as price): price itself but for a held good (hold). |
| 3036 | `private double[] heldView` | The city's view of every good's prices over the base year's (goods x nations, as phat), the held goods moved; null where nothing is held. |
| 3038 | `private double[] heldMove` | Each good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read at the site. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 69 | 3869 | **type** `public final class WorldMarket` | The world market: each traded good's price in each of the 196 nations on a smooth spatial equilibrium (a CES gravity model), solved once a year, and the band the city sees in it - the import ceiling it pays and the ex... |

### THE DIALS - each with its source: (est.) is the game's estimate (lines 71-205)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 10 | **type** `public enum Fit` | How a good came by its price scale and freight scale. |

### THE MATH - StrictMath, so a solve is the same on every machine (lines 206-238)

| line | len | member | says |
|---:|---:|---|---|
| 210 | 1 | `private static double exp(double x)` |  |
| 211 | 1 | `private static double log(double x)` |  |
| 214 | 1 | `private static double monthly(double tonnes, double unitsPerTonne)` | Canonical annual physical tonnes to monthly game units, shared by public caps and native eligibility. |
| 215 | 1 | `private static double availableCapacity(double demand)` |  |
| 216 | 1 | `static boolean hasRoom(double tonnes, double cap, double unitsPerTonne)` |  |
| 219 | 9 | `static double bidRoundoff(double gross, double freight, double winningGross, double winningFreight)` | The six observed bill ULPs, summed upward so the bound itself cannot round down. |
| 234 | 4 | `static boolean sameNativeBid(double gross, double freight, double winningGross, double winningFreight)` | Certify arithmetic equality of the bills, never a relative or economic tolerance. |

### A TRADED GOOD - the base year's pairs, in two layouts, and the good's calibration (lines 239-384)

| line | len | member | says |
|---:|---:|---|---|
| 248 | 136 | **type** `static final class Traded` | One traded good as the file gives it, copied into arrays: the kept pairs by seller (sStart, sBuyer, sX, sPi) and by buyer (bStart, bMaker, bPi), the own pair apart (ownX, ownPi), make and use thousand US$ of the base ... |
| 266 | 92 | `private Traded(WorldData data, int number, Good good, int n)` _(in WorldMarket.Traded)_ |  |
| 360 | 8 | `double received(int j, double[] a, double[] phat, int from)` _(in WorldMarket.Traded)_ | Tonnes buyer j receives for one unit of its exact-hat spending factor, at each seller's current mill price. |
| 370 | 13 | `static Traded of(WorldData data, int number, int n)` _(in WorldMarket.Traded)_ | The good as the file has it, or null when it is not one the market models (a key that is no Good, a unit value or units a tonne that is no number above 0, no maker or no user). |

### THE LEGS - the city's freight to the nations, from where it stands (lines 385-394)

| line | len | member | says |
|---:|---:|---|---|
| 393 | 1 | **type** `record Legs(int host, boolean berth, double[] fc, double[] fp)` | What a site's freight comes to: its host nation (1-based), whether it has a berth, fc[j] the US$ a tonne from the city to nation j (the cheapest way in), and fp[k * n + j] the nations' freight in the city's view, min(... |

### THE BASE - the file's, immutable, once a process (lines 395-1304)

| line | len | member | says |
|---:|---:|---|---|
| 405 | 896 | **type** `public static final class Base` | What the file is to the market, copied into arrays: the nations and their nodes, the freight in US$ a tonne, every traded good's pairs and its calibration. |
| 452 | 11 | `public static synchronized Base load(Path file) throws IOException` _(in WorldMarket.Base)_ | Reads the file and keeps it open (the host lookups need it); one Base per file path, size and time, for the process. |
| 465 | 10 | `public static Base of(WorldData data)` _(in WorldMarket.Base)_ | A Base from an open file, one per file object for the process. |
| 476 | 3 | `private Base(WorldData data, long t0)` _(in WorldMarket.Base)_ |  |
| 481 | 3 | `static Base withExportLiteral(WorldData data, Good good, double literal)` _(in WorldMarket.Base)_ | A private calibration with one quoted literal changed; it never changes Good or enters either Base cache. |
| 485 | 68 | `private Base(WorldData data, long t0, Map<Good, Double> exportLiterals)` _(in WorldMarket.Base)_ |  |
| 554 | 7 | `private static double dial(WorldData data, String name, double fallback)` _(in WorldMarket.Base)_ |  |
| 565 | 1 | `public int nationCount()` _(in WorldMarket.Base)_ | How many nations there are (the file's N). |
| 568 | 5 | `public List<Good> goods()` _(in WorldMarket.Base)_ | The goods the market models, in the file's order. |
| 575 | 4 | `public boolean trades(Good g)` _(in WorldMarket.Base)_ | Whether the file has this good, traded, scaled, and the city has a side of it to trade. |
| 581 | 4 | `public Fit fit(Good g)` _(in WorldMarket.Base)_ | How a good's scales were set. |
| 587 | 4 | `public double sigma(Good g)` _(in WorldMarket.Base)_ | A good's price scale: thousands of world dollars a game unit for a dollar a tonne; NaN for a good the market does not model. |
| 593 | 4 | `public double phi(Good g)` _(in WorldMarket.Base)_ | A good's freight scale: the multiple of the file's reference freight the city's view of it uses. |
| 599 | 4 | `public double referenceFloor(Good g)` _(in WorldMarket.Base)_ | The reference city's floor, 2025, Historical, in the game's money: the literal export price for a good that calibrated. |
| 605 | 4 | `public double referenceCeiling(Good g)` _(in WorldMarket.Base)_ | The reference city's ceiling likewise. |
| 615 | 16 | `public synchronized double commodityShare(int nation)` _(in WorldMarket.Base)_ | The share of a nation's base-year exports, by value, that are goods of the class "bulk" (the file's goods layer: bulk, processed, made): what a commodity currency's terms of trade pass into its money (WN4; spec-exchan... |
| 633 | 1 | `public long buildMillis()` _(in WorldMarket.Base)_ | The time the Base took to build, milliseconds. |
| 636 | 1 | `public int referenceHost()` _(in WorldMarket.Base)_ | The nation the reference city (Halifax) stands in, 1-based. |
| 641 | 7 | `double gc(double lat1, double lon1, double lat2, double lon2)` _(in WorldMarket.Base)_ | The great circle distance in km between two points. |
| 650 | 12 | `int nearest(double la, double lo)` _(in WorldMarket.Base)_ | The nation whose node is nearest a point, 1-based. |
| 664 | 11 | `public int hostOf(double la, double lo)` _(in WorldMarket.Base)_ | The host of a site: the owner of the point when that is a nation, the nation that sells an area's land when it is one, else the nation with the nearest node (1-based). |
| 680 | 17 | `public int standIn(long groundSeed)` _(in WorldMarket.Base)_ | A generated world's stand-in (D23): a coastal nation drawn by the seed, weighted by its output in the base year, which is where the world's trade is (a uniform draw lands on a remote island one time in five). |
| 699 | 37 | `Legs legs(double la, double lo, boolean berth, int host)` _(in WorldMarket.Base)_ | The legs of a site at (la, lo) in a host nation, with or without a berth (see Legs). |
| 751 | 69 | `private void calibrate(WorldData data)` _(in WorldMarket.Base)_ | Sets every good's (sigma, phi): the reference city (Halifax, no berth) in REFERENCE_YEAR on the Historical path, trading nothing, sees floor = the literal export price and ceiling = the literal import price. |
| 821 | 4 | `private static double middle(Good g)` _(in WorldMarket.Base)_ |  |
| 827 | 78 | `private void calibrateCosts(Nations hist, double[] growth, double[][] plain, Work work)` _(in WorldMarket.Base)_ | Calibrate the conversion and freight, with the recipe's physical input bill already in the upstream goods' calibrated money. |
| 907 | 12 | `private int[] setting(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | The makers setting a zero-volume floor and ceiling, and the floor's buyer. |
| 921 | 16 | `private void fit(Traded t, double[] p)` _(in WorldMarket.Base)_ | One good's fit on its reference prices p (US$ a tonne): both sides calibrate its freight scale, one side leaves it to the class's median, none leaves it nothing. |
| 942 | 34 | `private void scale(double[][] kept)` _(in WorldMarket.Base)_ | Every good's freight scale where it has none (its class's median of the goods that calibrated, the overall median where its class has none), then its price scale and the reference floor and ceiling, from the reference... |
| 978 | 1 | `double[] referenceBand(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ | The reference city's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p (makers' mill prices): the best netback and the cheapest landed cost, with nothing traded. |
| 981 | 22 | `double[] bandAt(Traded t, double[] p, double rho, Legs legs)` _(in WorldMarket.Base)_ | A site's {floor, ceiling} in US$ a tonne at freight scale rho, for prices p, with nothing traded: referenceBand's read on that site's legs (the fill's own at no volume). |
| 1005 | 18 | `private double findRho(Traded t, double[] p, double target)` _(in WorldMarket.Base)_ | The freight scale at which the reference city's ceiling over its floor is target, or NaN when none in RHO_MIN..RHO_MAX does. |
| 1024 | 4 | `private double ratio(Traded t, double[] p, double rho)` _(in WorldMarket.Base)_ |  |
| 1032 | 3 | `int ownLevelGood(int gi)` _(in WorldMarket.Base)_ | The good whose price path a good's own part follows: its own, or for a made good with an own part the manufactures index's (machinery's); the good itself where machinery is not modelled. |
| 1041 | 16 | `double[] seen(int pg, double[] flat)` _(in WorldMarket.Base)_ | What good pg costs each nation from its finished prices in flat (goods x nations, as phat): on seller-valued files its cheapest landed quote in calibrated money over the literal mid-band price. |
| 1059 | 4 | `private static int priceNumber(Nations nations, Good g)` _(in WorldMarket.Base)_ | The price number of a good in a path's price layer (1-based), 0 where it has none. |
| 1071 | 8 | `double charge(Good g, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | The charge off a unit of copper in good g, in the copper's base-year price; 0 for a good that carries none. |
| 1081 | 3 | `private double levelOf(Nations nations, Good g, int year, int from)` _(in WorldMarket.Base)_ | A modelled good's price level in a year over the base year read, 1 where the good is not modelled. |
| 1093 | 17 | `void price(int gi, double[] slice, double[] flat, double[][] cache, Nations nations, int year, boolean calibrating)` _(in WorldMarket.Base)_ | Makes a made good's price in slice (its makers' mill prices over the base year's; its own solved part on entry, its price on leaving): in each maker's nation the sum of each input's share times what the input costs th... |
| 1117 | 11 | `void moveOntoLevel(int gi, double[] slice, double[] lam, int lamAt, double target)` _(in WorldMarket.Base)_ | A solve's start, moved as one onto the year's level: last year's answer left a root off its mean (the anchor) and a made good on its chained price, so every maker's price is scaled by target over the makers' w-weighte... |
| 1135 | 14 | `private double off(Traded t, double[] slice, double x, double[] p, double target, Legs legs)` _(in WorldMarket.Base)_ | How far the reference city's band stands off target with the makers' prices (slice) moved as one by exp(x): the log of the band over the band the calibration left (the literals where a side calibrated, 1 in the refere... |
| 1160 | 4 | `double anchor(int gi, double[] slice, double[] lam, int lamAt, double levelNow, double xStart)` _(in WorldMarket.Base)_ | A root's anchor (CU1's star 5, spec-world-prices 3.5): after its solve, its makers' prices are moved as one, its supply scale with them (a uniform move with lambda times exp(-(ES + ED) x) is the same equilibrium), unt... |
| 1166 | 86 | `double anchorTo(int gi, double[] slice, double[] lam, int lamAt, double target, double xStart, Legs legs)` _(in WorldMarket.Base)_ | The anchor's root-find on a site's legs to a target (the band with nothing traded over the calibration's): anchor's on the reference's, the hold's on the city's own (MA2). |
| 1260 | 6 | `double siteRead(int gi, double[] flat, Legs legs)` _(in WorldMarket.Base)_ | A good's band at a site with nothing traded over the band the calibration left it (the literals, at the reference), as the anchor reads it: a two-sided good's geometric middle, a one-sided good's side, from the good's... |
| 1271 | 9 | `double chainRead(int gi, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | What the chain makes of a made good's band at a site: each input's siteRead there by its share, plus its own part times the level its own part follows (ownLevel, the year's) over the level the literals stand on. |
| 1287 | 6 | `double hold(int gi, double[] slice, double[] flat, double ownLevel, Legs legs)` _(in WorldMarket.Base)_ | MA2's hold of a held good in the city's view (WorldMarket.hold): its makers' prices in slice moved as one by the anchor's root-find on the city's own legs until its band there is chainRead's, its inputs read from flat... |
| 1294 | 6 | `private static double median(List<Double> values)` _(in WorldMarket.Base)_ |  |

### THE YEAR'S INPUTS - growth and the price path, from the nations (lines 1305-1340)

| line | len | member | says |
|---:|---:|---|---|
| 1310 | 8 | `static double[] growth(Nations nations, int year, int baseYear, int n)` | Each nation's output in a year over its output in the base year; 1 where either is no number above 0. |
| 1320 | 12 | `static int[] priceIndices(Nations nations, Traded[] traded)` | For each modelled good, its number in the nations' price layer (1-based), 0 where it has none. |
| 1334 | 6 | `static double level(Nations nations, int priceIdx, int year, int baseYear)` | The mean mill price's target in a year over the base year's: the good's real price path, 1 where it has none. |

### THE SOLVE - one good's January, the nations alone (lines 1341-1771)

| line | len | member | says |
|---:|---:|---|---|
| 1346 | 23 | **type** `static final class Work` | One solve's scratch, sized for n nations: reused across goods, never kept. |
| 1356 | 12 | `Work(int n)` _(in WorldMarket.Work)_ |  |
| 1387 | 4 | `static int solve(Traded t, double[] gHat, double[] carve, boolean pin, double level, double tol, double[] phat, double[] lam, i...` | One good's solve, in place: phat[0..n) is each nation's mill price over the base year's and lam[lamAt] the world's supply scale, both the start and the answer. |
| 1403 | 139 | `static int solve(Traded t, double[] gHat, double[] supplyGrowth, double[] carve, boolean pin, double level, double tol, double[...` | The same solve with each maker's supply growth given apart from its nation's output (supplyGrowth, nullable: null is gHat, the nation's output over the base year's; demand reads gHat either way). |
| 1544 | 100 | **type** `private static final class NativeRepair` | One coupled correction of the existing fixed-scale physical equations; never a completed price by itself. |
| 1553 | 18 | `NativeRepair(Traded t, double[] growth, double[] supplyGrowth, double lambda, double[] initial)` _(in WorldMarket.NativeRepair)_ |  |
| 1572 | 1 | **type** `private record Equations(double[] f, double[][] jacobian, double merit)` _(in WorldMarket.NativeRepair)_ |  |
| 1574 | 37 | `Equations equations(double[] carve, double[] u, boolean jacobian)` _(in WorldMarket.NativeRepair)_ |  |
| 1613 | 16 | `static double[] direction(Equations equations)` _(in WorldMarket.NativeRepair)_ | Singular or nonfinite directions leave the existing rollback/failure law in charge. |
| 1630 | 13 | `double[] step(double[] carve, double[] evaluated)` _(in WorldMarket.NativeRepair)_ |  |
| 1646 | 16 | `static double physicalDiagonal(Traded t, int i, double[] phat, double[] a, double[] phi, double[] h, double[] before, double[] ...` | Derivative of a maker's log clearing residual with respect to its log price, including every physically carved buyer. |
| 1667 | 1 | `static long guards()` | How many times the solve's guard has put an iterate back in this process. |
| 1674 | 97 | **type** `static final class Accel` | Anderson acceleration of a fixed-point iteration x -> g(x): it keeps the last few steps and moves x to the point their linear model says has no residual (the least-squares combination of the last differences), which t... |
| 1682 | 10 | `Accel(int maxDim)` _(in WorldMarket.Accel)_ |  |
| 1693 | 5 | `void reset()` _(in WorldMarket.Accel)_ |  |
| 1700 | 43 | `void mix(double[] x, double[] g, int dim)` _(in WorldMarket.Accel)_ | Replaces x with the next iterate, given g = G(x). |
| 1745 | 25 | `private boolean cholesky(int n)` _(in WorldMarket.Accel)_ | Solves ata gamma = atb for the first n unknowns by Cholesky; false if the matrix is not positive definite. |

### THE MARKET - one city's site, solved year and band (lines 1772-3065)

| line | len | member | says |
|---:|---:|---|---|
| 1777 | 1 | **type** `private record Solved(double[] prices, double[] scales, int[] passes)` | A solved year kept for the next city on the same world: the answer and how many sweeps each good took. |
| 1780 | 1 | **type** `private record SolveKey(Base base, Nations.Path path, long seed, int year, int warmYear, long start)` | What a solve is a function of: the file, the path and seed, the year, and the state it started from (its year and a fingerprint of its bits; -1 and 0 for cold). |
| 1794 | 74 | **type** `static final class Levels` | A water-filling with caps: sinks sorted by netback, best first, each with a slope (tonnes a year per US$ a tonne its netback may fall) and a cap (the most tonnes a year it takes). |
| 1800 | 40 | `Levels(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.Levels)_ |  |
| 1842 | 1 | `double capacity()` _(in WorldMarket.Levels)_ | The most the sinks take together, tonnes a year. |
| 1845 | 13 | `double level(double x)` _(in WorldMarket.Levels)_ | The level at which the sinks take x tonnes a year: the best netback for 0, -infinity past the caps. |
| 1860 | 4 | `double take(int k, double lam)` _(in WorldMarket.Levels)_ | What sink k takes at a level, tonnes a year. |
| 1866 | 1 | `double joinAt(int k)` _(in WorldMarket.Levels)_ | The tonnes a year at which sink k joins the fill. |
| 1871 | 148 | **type** `static final class StaticFill` | Analytic capped January sinks; true flats share their event's jump in proportion to capacity. |
| 1875 | 11 | `StaticFill(double[] net, double[] slope, double[] cap, int len)` _(in WorldMarket.StaticFill)_ |  |
| 1886 | 1 | `double capacity()` _(in WorldMarket.StaticFill)_ |  |
| 1888 | 21 | **type** `private record Twice(double hi, double lo)` _(in WorldMarket.StaticFill)_ | Two-word affine arithmetic keeps a tiny order offset beside an absolute price. |
| 1889 | 1 | `static Twice of(double x)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1890 | 1 | `static Twice difference(double a, double b)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1891 | 5 | `Twice add(Twice b)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1896 | 1 | `Twice negate()` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1897 | 1 | `Twice subtract(Twice b)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1898 | 4 | `Twice multiply(double b)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1902 | 5 | `Twice divide(Twice b)` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1907 | 1 | `double value()` _(in WorldMarket.StaticFill.Twice)_ |  |
| 1909 | 1 | **type** `record Precise(double level, double[] orders, double[] quantities)` _(in WorldMarket.StaticFill)_ |  |
| 1911 | 27 | `Precise precise(double x)` _(in WorldMarket.StaticFill)_ | Same complete water fill, with one interior net as the affine origin. |
| 1938 | 6 | `double[] atPrice(double level)` _(in WorldMarket.StaticFill)_ |  |
| 1944 | 1 | `static double sum(double[] q)` _(in WorldMarket.StaticFill)_ |  |
| 1946 | 9 | `static double accurateSum(double[] q)` _(in WorldMarket.StaticFill)_ | Compensated measurement keeps full-request mass independent of addition order. |
| 1956 | 12 | `void repair(double[] q, double requested)` _(in WorldMarket.StaticFill)_ | Rounding residue goes to an interior sink, never through a scale of the whole plan. |
| 1968 | 31 | `double[] at(double requested)` _(in WorldMarket.StaticFill)_ |  |
| 2000 | 16 | `double level(double x)` _(in WorldMarket.StaticFill)_ | Read the event bracket analytically, without inverting rounded allocations. |
| 2016 | 1 | `double take(int k, double level)` _(in WorldMarket.StaticFill)_ |  |
| 2017 | 1 | `double joinAt(int k)` _(in WorldMarket.StaticFill)_ |  |
| 2021 | 635 | **type** `private static final class SaleKernel` | Read-only January native state. |
| 2025 | 17 | `SaleKernel(Traded t, double phi, double lambda, double[] growth, double[] supplyGrowth, double[] start, double[] pJan, Legs legs)` _(in WorldMarket.SaleKernel)_ |  |
| 2042 | 8 | `double[] actualDemand(double[] ph)` _(in WorldMarket.SaleKernel)_ |  |
| 2050 | 19 | `Physical physical(double[] q, double[] ph, double[] d)` _(in WorldMarket.SaleKernel)_ |  |
| 2069 | 1 | **type** `private record Physical(double maker, double country, int rawOver, int gameOver, double over, int floors, d...` _(in WorldMarket.SaleKernel)_ |  |
| 2074 | 8 | `SaleReply nativeSale(Fill f, double x)` _(in WorldMarket.SaleKernel)_ | A fresh current-price complementarity solve, including every trial in one budget. |
| 2083 | 546 | **type** `private final class NativeSale` _(in WorldMarket.SaleKernel)_ |  |
| 2103 | 12 | `NativeSale(Fill f, double x, boolean inferStrictBounds)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2115 | 1 | `void need(boolean ok, String why)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2116 | 1 | `void count()` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2117 | 1 | `double[] prices(double[] logs)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2118 | 1 | **type** `private record SystemData(double[] residual, double[][] jacobian, double[] q, double[] ph, double merit, do...` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2119 | 3 | `SystemData system(double[] logs, double[] coordinates, double level)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2122 | 80 | `SystemData system(double[] logs, double[] coordinates, double level, int[] proposedFaces)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2203 | 9 | `double fb(double a, double b)` _(in WorldMarket.SaleKernel.NativeSale)_ | Exact box NCP; at (0,0), the symmetric generalized derivative is used above. |
| 2212 | 4 | `boolean boundCompatible(double gross, double freight, double level, int bound)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2216 | 1 | `void activate(SystemData s)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2217 | 6 | `String exactState(int[] supplier)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2224 | 39 | `SystemData escapeBasis(SystemData s, SaleReply r)` _(in WorldMarket.SaleKernel.NativeSale)_ | A conserving quantity seed changes the active numerical basis; only a full native certificate may return it. |
| 2263 | 5 | `boolean allBoundWrongMassEligible(SystemData accepted)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2269 | 29 | `void reseedCurrentQuote(boolean[] fixed, int phase)` _(in WorldMarket.SaleKernel.NativeSale)_ | A complete fill at current quotes seeds the numerical system only; physics must be recertified. |
| 2298 | 1 | **type** `private record SinglePoint(double coordinate, double[] logs, SystemData state)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2300 | 1 | `double singlePhysicalMerit(SystemData s)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2301 | 1 | `double singleRootMerit(SystemData s)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2302 | 5 | `SystemData singleSystem(double[] logs, double coordinate, String kind)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2307 | 12 | `double[] singleDirection(SystemData s, boolean bordered, boolean derivative)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2319 | 19 | `SinglePoint singlePhysical(double coordinate, double[] initial)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2338 | 42 | `SaleReply runSingle()` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2381 | 6 | `SaleReply runReflective()` _(in WorldMarket.SaleKernel.NativeSale)_ | Each response starts cold. |
| 2387 | 3 | `double[] trfVector()` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2390 | 3 | `void installTrf(double[] z, SystemData state)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2394 | 30 | `BoundedLeastSquares.Result solveReflective(double[] base, boolean[] fixed, int reserve, String phase)` _(in WorldMarket.SaleKernel.NativeSale)_ | Reduced variables retain every original residual row; no equation is removed with a fixed column. |
| 2424 | 1 | **type** `private record ReflectiveClassification(int[] action, int changes, boolean[] interiors, int maskChanges)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2425 | 10 | `ReflectiveClassification reflectiveClassification(double[] z, SystemData accepted, int[] action, int changes)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2435 | 5 | `boolean finiteReflectiveEligibility(SystemData accepted)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2441 | 16 | `ReflectiveClassification classifyReflective(double[] z, SystemData accepted, boolean[] fixed)` _(in WorldMarket.SaleKernel.NativeSale)_ | Pure accepted-state arithmetic in every phase. |
| 2457 | 4 | `double reflectiveEndpoint(double[] z, SystemData accepted, int b)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2461 | 1 | `SaleReply reflectiveReply(SaleReply r)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2462 | 16 | `void applyReflectiveClassification(double[] z, ReflectiveClassification classification, boolean[] fixed, String phase, int rese...` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2478 | 55 | `SaleReply iterateReflective()` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2534 | 51 | `SaleReply restartConservative(double[] originalSeed, boolean[] fixed, BoundedLeastSquares.Result stopped, double tolerance, Str...` _(in WorldMarket.SaleKernel.NativeSale)_ | The conservative profile never reuses another response or starts another query budget. |
| 2586 | 8 | `ReflectiveClassification conservativeEndpointClassification(double[] z, SystemData accepted, boolean[] fixed)` _(in WorldMarket.SaleKernel.NativeSale)_ | Numerical endpoint events are scheduled only near mass balance; releases remain unconditional. |
| 2594 | 4 | `ReflectiveClassification conservativeInteriorClassification(double[] z, SystemData accepted)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2598 | 5 | `boolean conservativePhysicalReady(SaleReply r)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2603 | 4 | `boolean exactReflectiveCaps(SystemData accepted)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2607 | 3 | `IllegalStateException reflectiveFailure()` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2610 | 8 | `boolean nativeKkt(SaleReply r)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2618 | 10 | `boolean certificate(SaleReply r)` _(in WorldMarket.SaleKernel.NativeSale)_ |  |
| 2630 | 6 | `double share(int i, int j)` _(in WorldMarket.SaleKernel)_ |  |
| 2636 | 1 | **type** `private record Quotes(double[] maker, double[] buyer, int[] supplier)` _(in WorldMarket.SaleKernel)_ |  |
| 2638 | 7 | `Quotes quotes(Fill f, double[] ph, double responseScale, boolean empty)` _(in WorldMarket.SaleKernel)_ | Current native quotes without manufacturing a physical delivery. |
| 2645 | 9 | `SaleReply finish(Fill f, double[] q, double[] ph, int passes, double residual, double responseScale)` _(in WorldMarket.SaleKernel)_ |  |
| 2656 | 2 | **type** `private record SaleReply(double[] tonnes, double raw, double[] buyer, int[] supplier, double[] maker, doubl...` |  |
| 2664 | 92 | **type** `private static final class Fill` | The city's freight sides of one good at its site. |
| 2678 | 4 | `double[] referenceTonnes(double x)` _(in WorldMarket.Fill)_ |  |
| 2682 | 1 | `double[] saleTonnes(double x)` _(in WorldMarket.Fill)_ |  |
| 2683 | 10 | `SaleReply response(double x)` _(in WorldMarket.Fill)_ |  |
| 2694 | 17 | `SaleReply forecast(double x, int mutation)` _(in WorldMarket.Fill)_ | Mutation factories call the same forecast core, never a public runtime option. |
| 2711 | 1 | `double saleRaw(double x)` _(in WorldMarket.Fill)_ |  |
| 2712 | 1 | `synchronized int responseCount()` _(in WorldMarket.Fill)_ |  |
| 2720 | 8 | `double[] model(double x, double m)` _(in WorldMarket.Fill)_ | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 2730 | 9 | `double[] buyers(Good g, double unitsPerTonne, int n, double exportUnits)` _(in WorldMarket.Fill)_ | Who took a month's exports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.buyersAt() read (WN6). |
| 2741 | 14 | `double[] sellers(Good g, double unitsPerTonne, int n, double importUnits)` _(in WorldMarket.Fill)_ | Who sold a month's imports, by nation (index nation - 1, n of them), game units: the one formula allocate() and Curve.sellersAt() read (WN6). |
| 2758 | 6 | **type** `record Resolved(double step, double realised, double price, int served, int passes, double marginal, int ne...` | Actual-tonne-weighted native netback and January gross price; independent quotes use the booked NEXT domain. |
| 2759 | 1 | `{ ... }` _(in WorldMarket.Resolved)_ |  |
| 2760 | 1 | `public double[] phat()` _(in WorldMarket.Resolved)_ |  |
| 2761 | 1 | `public double[] tonnes()` _(in WorldMarket.Resolved)_ |  |
| 2762 | 1 | `public double[] demand()` _(in WorldMarket.Resolved)_ |  |
| 2764 | 2 | **type** `record SaleEvidence(Traded traded, double[] growth, double[] supplyGrowth, double lambda, double[] tonnes, ...` |  |
| 2766 | 6 | `SaleEvidence saleEvidence(int gi, double x)` |  |
| 2772 | 3 | `java.util.function.DoubleUnaryOperator forecastForCheck(int gi, int mutation)` |  |
| 2775 | 1 | `Legs legsForCheck()` |  |
| 2776 | 1 | `double saleDemand(int gi, int nation)` |  |
| 2777 | 6 | `static Curve saleCurveForCheck(double[] net, double[] slope, double[] cap, double unitsPerTonne)` |  |
| 2784 | 1 | `double saleLevelForCheck(int gi, double x)` | Actual delivery plan level, with the same endpoint capacities on the bounded tail. |
| 2786 | 1 | `double saleDemand(int gi, int nation, double x)` | Current physical demand in the native prefix, or its frozen endpoint on the tail. |
| 2788 | 1 | `double saleCapacityForCheck(int gi, double x)` | Actual delivery capacity, distinct from the January reference shown by Curve. |
| 2789 | 1 | `double rawSaleForCheck(int gi, double x)` |  |
| 2790 | 1 | `int responseCount(int gi)` |  |
| 2791 | 1 | `void responseMissForCheck(int gi, java.util.function.DoubleConsumer gate)` |  |
| 2794 | 1 | **type** `public record Allocation(double[] exportUnitsTo, double[] importUnitsFrom)` | Who took this month's exports and who sold this month's imports, by nation (index nation - 1), in game units. |
| 2814 | 198 | **type** `public static final class Curve` | One good's curve at the city's site, frozen when the fills were last rebuilt (WN6; docs/studies/spec-nations.md 8, the Trade screen's Partners board): everything the screen draws of "where the next tonne goes" - the e... |
| 2823 | 2 | **type** `public record Sink(int supplier, int buyer, double netback, double freight, double buyerPrice, double slope...` _(in WorldMarket.Curve)_ | One sink of the sale side: a binding supplier whose best buyer takes the city's tonnes. |
| 2827 | 2 | **type** `public record Seller(int nation, double mill, double landed, double freight, double slopeUnits, double capU...` _(in WorldMarket.Curve)_ | One seller of the purchase side: a maker landed at the city. |
| 2837 | 1 | **type** `public record Level(double level, int nation, int supplier, int taking)` _(in WorldMarket.Curve)_ | The level of one side at a volume, and the nation that sets it. |
| 2840 | 1 | **type** `public record Point(double share, double units, double net, double world)` _(in WorldMarket.Curve)_ | One point of the chart: a share of the world's use, the same in game units a month, the month's line (netAt) and the world's line with no imports (floorAt(units, 0)). |
| 2849 | 26 | `private Curve(Good good, double sigma, double unitsPerTonne, double worldUse, int n, Fill fill, double[] mill)` _(in WorldMarket.Curve)_ |  |
| 2876 | 1 | `public Good good()` _(in WorldMarket.Curve)_ |  |
| 2879 | 1 | `public double sigma()` _(in WorldMarket.Curve)_ | The price scale: the band's unit is sigma times US$ a tonne. |
| 2882 | 1 | `public double unitsPerTonne()` _(in WorldMarket.Curve)_ | Game units in a tonne. |
| 2885 | 1 | `public double worldUseTonnesYear()` _(in WorldMarket.Curve)_ | The world's use of the good in the year solved: every nation's demand summed (the nations' own, without the city's), tonnes a year. |
| 2888 | 1 | `public double worldUseUnitsMonth()` _(in WorldMarket.Curve)_ | The world's use of the good in game units a month. |
| 2891 | 1 | `public double worldSlope()` _(in WorldMarket.Curve)_ | The world's answer within the year, in the model's own unit: tonnes a year (sold less bought) it takes to move the world price one US$ a tonne. |
| 2894 | 1 | `public double worldSlopeUnits()` _(in WorldMarket.Curve)_ | The world's answer in the screen's units: game units a month (sold less bought) that move the band one unit. |
| 2897 | 1 | `public double shareOfWorldUse(double unitsMonth)` _(in WorldMarket.Curve)_ | A volume in game units a month as a share of the world's use a year (the share points() and the records use). |
| 2900 | 1 | `public double saleCapacityUnits()` _(in WorldMarket.Curve)_ | January's reference capacity, game units a month; actual delivery capacities respond to prices. |
| 2903 | 1 | `public double purchaseCapacityUnits()` _(in WorldMarket.Curve)_ | What the purchase side's sellers sell together, game units a month (past it the ceiling is the scarcity bound). |
| 2906 | 1 | `public List<Sink> sinks()` _(in WorldMarket.Curve)_ | January's reference sinks, best netback first (the reference order they join). |
| 2909 | 1 | `public List<Seller> sellers()` _(in WorldMarket.Curve)_ | The purchase side's sellers, cheapest landed first (the order they join). |
| 2911 | 1 | `private double tonnes(double units)` _(in WorldMarket.Curve)_ |  |
| 2914 | 4 | `double[] band(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band, {floor, ceiling}: WorldMarket.band()'s own body (it calls this), so the two agree to the bit. |
| 2920 | 3 | `public double netAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | January's reference line at this export volume; -infinity past its reference caps, NaN with no buyers. |
| 2925 | 1 | `public double floorAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's floor at last month's exports and imports: exactly band()[0]. |
| 2928 | 1 | `public double ceilingAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The band's ceiling at last month's exports and imports: exactly band()[1]. |
| 2931 | 4 | `public double worldAnswerAt(double exportUnitsMonth, double importUnitsMonth)` _(in WorldMarket.Curve)_ | The market adjustment from January's plan level to the raw bounded floor, including the original import offset; undefined past exhaustion. |
| 2937 | 1 | `public double[] buyersAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | Who takes this month's exports, game units by nation (index nation - 1): exactly allocate()'s exportUnitsTo. |
| 2940 | 8 | `public double[] referenceBuyersAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | January's reference shipment plan, game units by nation, capped at its reference capacity; actual deliveries are buyersAt(). |
| 2950 | 1 | `public double[] sellersAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | Who sells this month's imports, game units by nation (index nation - 1): exactly allocate()'s importUnitsFrom. |
| 2953 | 4 | `public int buyersTaking(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | How many actual buyers take exports at this volume, as buyersAt reads them. |
| 2959 | 11 | `public Level levelAt(double exportUnitsMonth)` _(in WorldMarket.Curve)_ | January's reference level, next uncapped reference buyer/supplier and reference buyer count; floorAt includes the native response. |
| 2972 | 8 | `public Level costLevelAt(double importUnitsMonth)` _(in WorldMarket.Curve)_ | The landed cost every taking seller asks at this volume of imports, and the seller that joined last (what sets the ceiling); at 0, the cheapest landed seller. |
| 2982 | 5 | `public List<Sink> nextBuyers(double exportUnitsMonth, int k)` _(in WorldMarket.Curve)_ | Buyers not yet taking in January's reference plan, in reference join order; actual deliveries are buyersAt(). |
| 2989 | 1 | `public List<Point> points()` _(in WorldMarket.Curve)_ | The chart's grid, POINTS of them. |
| 2996 | 15 | `public List<Point> points(int count)` _(in WorldMarket.Curve)_ | The chart's grid: count points log-spaced in the share of the world's use from POINTS_FROM_SHARE to POINTS_TO_SHARE or the sale side's capacity, whichever is less, each {share, game units a month, the month's line (ne... |
| 3041 | 24 | `public WorldMarket(Base base, Nations nations)` | A market on a Base for a world's nations, standing at the reference city (Halifax, no berth) until it is told where. |

### where the city stands (lines 3066-3117)

| line | len | member | says |
|---:|---:|---|---|
| 3069 | 8 | `public void setSite(double lat, double lon, boolean berth)` | Puts the city at a point (an Earth city), with or without a berth: its host is the owner of the point. |
| 3079 | 9 | `public void setStandIn(long groundSeed, boolean berth)` | Puts the city where a generated world's ground seed says (D23): a coastal nation drawn by its output, at its node, that nation its host. |
| 3090 | 7 | `public void setBerth(boolean berth)` | Gives the city a berth, or takes it away; the legs are worked out again only if that changes it. |
| 3099 | 1 | `public int standIn(long groundSeed)` | The nation a generated world's ground seed stands the city in (D23; see Base.standIn): the one setStandIn uses, 1-based. |
| 3102 | 1 | `public int host()` | The nation the city stands in, 1-based. |
| 3105 | 1 | `public boolean berth()` | Whether the city has a berth. |
| 3114 | 3 | `int baseYearRead()` | The year growth() and level() read as the base (EP1): the trade table's year (Base.baseYear, 2019) on Historical, whose stand-in century holds the file's first year's world, so its founding ratio is what it was; on a ... |

### the January solve (lines 3118-3205)

| line | len | member | says |
|---:|---:|---|---|
| 3130 | 56 | `public void solveYear(int year)` | Solves every good for a year, from the last year solved (or from p-hat = 1 and lambda = 1 for the first), and reads the band structures at the site. |
| 3188 | 1 | `public int solvedYear()` | The year solved, -1 before the first. |
| 3191 | 1 | `public double lastSolveMillis()` | The time the last solveYear took, milliseconds (the cache's answer included). |
| 3194 | 4 | `public int passes(Good g)` | The sweeps a good's last solve took (0 for a good the market does not model or from the cache's answer's own count). |
| 3199 | 6 | `private static long fingerprint(double[] a, double[] b)` |  |

### what a solved year implies: prices, demand, supply, and then at the site the sorted sides (lines 3206-3394)

| line | len | member | says |
|---:|---:|---|---|
| 3208 | 57 | `private void deriveSolution()` |  |
| 3266 | 21 | `private void refill()` |  |
| 3289 | 19 | `private double pairShare(int gi, Traded t, int k, int j)` | The supplier's share of what a buyer receives: physical tonnes for seller-valued files, the legacy composite share otherwise. |
| 3310 | 84 | `private Fill fill(int gi, double[] p, double[] d, double[] s)` | One good's sorted sides at the site, for mill prices p, demand d and supply s (tonnes a year). |

### the hold: the city's view of the manufactures (MA2) (lines 3395-3428)

| line | len | member | says |
|---:|---:|---|---|
| 3410 | 18 | `private void hold()` | Sets the prices the city meets each good's makers at (met): the nations' own (price), but for a HELD good, whose makers' prices the city meets moved as one (Base.hold, the anchor's root-find on the city's own legs, it... |

### the city's month: the fills and the band (lines 3429-3478)

| line | len | member | says |
|---:|---:|---|---|
| 3436 | 5 | `double[] model(int gi, double x, double m)` | A good's floor and ceiling in US$ a tonne for x tonnes a year sold and m bought: the fills, less the world's answer within the year (x - m over the world's slope). |
| 3452 | 6 | `public double[] band(Good g, double exportUnitsLastMonth, double importUnitsLastMonth)` | The band for a good in the game's money, thousands of world dollars a game unit: {floor, ceiling}, from last month's exports and imports in game units. |
| 3465 | 8 | `public Allocation allocate(Good g, double exportUnits, double importUnits)` | Who took this month's exports and who sold this month's imports, from the same fills at those volumes: the tonnes a binding supplier's sink takes are its slope times what its best buyer's netback leaves over the fill'... |
| 3474 | 4 | `private static void scale(double[] a, double sum, double total)` |  |

### reads for the wiring and the screens (lines 3479-3525)

| line | len | member | says |
|---:|---:|---|---|
| 3482 | 1 | `public boolean trades(Good g)` | Whether the market models this good and the city has a side of it. |
| 3489 | 5 | `public Curve curve(Good g)` | A good's curve at the site (WN6): null for a good the market does not model or one with no price scale, and before a year is solved. |
| 3496 | 1 | `public int nationCount()` | How many nations there are. |
| 3499 | 1 | `public String iso3(int nation)` | A nation's ISO code, 1-based. |
| 3502 | 1 | `public String name(int nation)` | A nation's name. |
| 3505 | 1 | `public double nodeLat(int nation)` | The latitude of a nation's node. |
| 3508 | 1 | `public double nodeLon(int nation)` | The longitude of a nation's node. |
| 3511 | 5 | `public double millPrice(Good g, int nation)` | A nation's mill price for a good in the game's money (sigma times the model's), NaN for a nation that makes none or a good not modelled. |
| 3518 | 7 | `public double buyerPrice(Good g, int nation)` | What the cheapest landed seller asks a nation's buyers for a good, in the game's money; NaN where none reaches. |

### the save (lines 3526-3597)

| line | len | member | says |
|---:|---:|---|---|
| 3529 | 1 | `public double[] savedPrices()` | Every modelled good's mill prices over the base year's, dense, good-major (goods x nations): what the save keeps of the solve. |
| 3532 | 1 | `public double[] savedScales()` | Every modelled good's supply scale, in the same order. |
| 3543 | 35 | `public double[] lnTermsOfTrade()` | Each nation's terms of trade in the year solved, in logs against the base year (index nation - 1; WN4, spec-exchange-rates 3.7): the log of its export price index over its import price index. |
| 3583 | 14 | `public boolean restore(int year, double[] prices, double[] scales)` | Restores a solved year from what the save kept, deriving everything without solving: the bands and allocations are bit for bit what the solve gave. |

### FOR THE CHECK - what a harness reads that the game does not (lines 3598-3901)

| line | len | member | says |
|---:|---:|---|---|
| 3602 | 1 | `Base base()` |  |
| 3605 | 1 | `int indexOf(Good g)` | A good's index among the modelled, -1 if none. |
| 3608 | 1 | `double[] phat(int gi)` | A good's mill prices over the base year's, as solved. |
| 3610 | 1 | `double lambda(int gi)` |  |
| 3612 | 1 | `double[] gHat()` |  |
| 3615 | 1 | `double levelTarget(int gi)` | The mean mill price's target for a good this year. |
| 3618 | 1 | `double[] supply(int gi)` | A good's makers' supply this year, tonnes a year, a copy: what they sell at the solved price, a root's as the solve has it. |
| 3621 | 1 | `double charge(Good g)` | The charge this year's copper carries into a good (Base.charge): 0 for a good that carries none. |
| 3624 | 1 | `double ownLevelTarget(int gi)` | The level of the price path a good's own part follows this year (the manufactures index's for a made good with an own part): the target of its solve. |
| 3627 | 1 | `double anchorTarget(int gi)` | The level a root's reference band is anchored to this year: its path's level over the level the literals stand on. |
| 3630 | 1 | `int muv()` | The manufactures index's good (machinery) among the modelled, -1 if it is not modelled. |
| 3633 | 1 | `double demand(int gi, int nation)` | A nation's use of a good this year (1-based), tonnes a year. |
| 3636 | 4 | `double worldUse(int gi)` | The world's use of a good this year, tonnes a year. |
| 3642 | 5 | `double[] extremes(int gi)` | A good's city-side figures: {first netback, cheapest landed cost, the world's slope}, US$ a tonne and tonnes a year per US$ a tonne. |
| 3649 | 6 | `double[][] sellers(int gi, double x)` | Served buyers: {nation (1-based), actual tonnes a year, January netback, January reference level, January binding supplier}; best reference netback first. |
| 3657 | 7 | `double[][] sellSide(int gi)` | January's reference sinks, best netback first: {buyer nation (1-based), slope, netback, binding supplier nation, reference capacity tonnes a year}. |
| 3666 | 7 | `double[][] buySide(int gi)` | A good's makers at the site by landed cost, cheapest first: {nation (1-based), slope, landed cost US$ a tonne, cap tonnes a year}. |
| 3675 | 5 | `double[] capacities(int gi)` | January's reference sale capacity and the sellers' purchase capacity: {tonnes a year, tonnes a year}. |
| 3682 | 5 | `static void forgetSolves()` | Forgets the solved years every market shares, so the next solve is a fresh one (a harness proves a solve repeats itself, not that the cache does). |
| 3689 | 5 | `void holdChain(boolean on)` | For the check: whether the city's view holds the HELD goods (MA2), so a harness can read the market as before it beside the hold; true unless told. |
| 3696 | 1 | `double siteRead(int gi)` | A good's band at the city's site with nothing traded over its literals', as the hold reads it, in the city's view (a held good as held). |
| 3699 | 1 | `double chainRead(int gi)` | What the chain makes of a made good's band at the city's site this year, its inputs read in the city's view (Base.chainRead, its own part on the year's level). |
| 3702 | 4 | `double heldMove(int gi)` | A good's move in the city's view this year, in logs: 0 for a good not held, NaN where its chain could not be read. |
| 3707 | 4 | `private double[] view()` |  |
| 3713 | 7 | `double servedPrice(int gi, double x)` | The landed price at the buyers the fill at x tonnes a year serves, before the sale, weighted by the tonnes; the best buyer's where it sells nothing. |
| 3722 | 6 | `double joinsAt(int gi, int nation)` | January's reference sales volume at which a buyer nation (1-based) joins, or NaN if it never does. |
| 3733 | 97 | `Resolved resolve(int gi, double x)` | The check's fresh January-seeded, fixed-booking reference; supply scale stays held. |
| 3832 | 69 | `private Resolved resolveLegacy(int gi, double x)` | The original fixed-delivery diagnostic for worlds without native sale kernels. |

### SORTING - indices by a key, stable, no boxing (lines 3902-3937)

| line | len | member | says |
|---:|---:|---|---|
| 3907 | 3 | `static void sortBy(int[] idx, int len, double[] key, boolean descending)` | Sorts idx[0..len) by key[idx], descending or ascending; equal keys keep the order they were given in. |
| 3911 | 22 | `private static void mergeSort(int[] a, int[] tmp, int lo, int hi, double[] key, boolean desc)` |  |
| 3934 | 3 | `private static boolean before(double[] key, int x, int y, boolean desc)` |  |

