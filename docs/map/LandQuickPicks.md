# LandQuickPicks.java - 1,038 lines · 36 methods · 9 constants · interface

`ham/citybuildersim/ui/LandQuickPicks.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, 4-connected patches
> of the cheapest linked dry land joined to the city, scaled to the city's buildable dry land.
> 
> <p>Pure Java with no JavaFX dependency so {@code LandCheck} can exercise it directly and Earth
> worlds can compute it off the FX thread on {@code MapView.QUICK_PICKS} using a frozen
> {@link LandMarket.Quoter} and immutable {@link OfferSnap} records (never sharing live
> {@link LandParcel} instances with worker threads).
> 
> <p>Rules (REV-LND1-B #6, #7, #8, #12):
> <ul>
>   <li>Every individual block in every quick pick — both standalone blocks and every block inside a
>       standing offer — must be predominantly dry ({@code >= 50%} dry plots), have usable buildable
>       ground (flat or foothill), and lie wholly on linked landmasses ({@link Landmasses#linkedIds()}).
>   <li>Wholly underwater squares, predominantly wet squares, ice-only squares, and unlinked island
>       squares are never suggested. If no linked dry land borders the city, returns empty (never
>       falls back to unlinked islands).
>   <li>Scans the entire frontier with tile-cached terrain/landmass reads (no stride cap that could
>       skip the only dry site), ranks candidate patches by their actual {@link #select} cost
>       after frozen-offer substitution and live FX repricing, and requires strictly distinct sizes
>       across the three slots where available.
> </ul>

**Uses:** [LandMap](LandMap.md) (49), [LandMarket](LandMarket.md) (17), [CityLand](CityLand.md) (16), [LandGrid](LandGrid.md) (13), [World](World.md) (12), [LandManager](LandManager.md) (10), [LandParcel](LandParcel.md) (7), [Landmasses](Landmasses.md) (1)

**Used by (8):** [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `LandQuickPicks.TARGET_SHARES` | `{ 0.04, 0.10, 0.25 }` | Target dry area added, as a share of the city's linked buildable dry land: Small, Medium, Large. |
| 53 | `LandQuickPicks.MIN_BLOCKS` | `{ 1, 3, 8 }` | Minimum blocks for each tier so small towns still get three distinct steps. |
| 56 | `LandQuickPicks.MAX_BLOCKS` | `{ 6, 14, 28 }` | Maximum blocks for each tier so very large cities stay snappy and readable on the map. |
| 59 | `LandQuickPicks.MIN_DRY_SHARE` | `0.50` | Minimum dry plot fraction required for any individual block in an automatic quick pick. |
| 62 | `LandQuickPicks.MAX_SPACED_SEEDS` | `24` | Maximum spaced single-block seeds tried in addition to all standing offers and component seeds. |
| 65 | `LandQuickPicks.SEED_SPACING` | `2` | Minimum Manhattan distance (in blocks) between spaced starting seeds. |
| 157 | `LandQuickPicks.Plan.EMPTY` | `new Plan(new double [ TARGET_SHARES.length ], List.of(List.of(), List.of(), L...` |  |
| 237 | `LandQuickPicks.TileScan.T` | `World.TILE` |  |
| 238 | `LandQuickPicks.TileScan.N` | `T * T` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 159 | `private final double[] targetDryKm2` |  |
| 160 | `private final List<List<Candidate>> tierCandidates` |  |
| 240 | `private final World world` |  |
| 241 | `private final boolean hasLandmasses` |  |
| 242 | `private final boolean hasRelief` |  |
| 243 | `private final int home` |  |
| 244 | `private final Set<Integer> linked` |  |
| 245 | `private final Map<Long, TileData> tiles` |  |
| 246 | `private final Map<Long, BlockStats> blockCache` |  |
| 247 | `private final boolean[] ownedScratch` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 47 | 992 | **type** `public final class LandQuickPicks` | The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, 4-connected patches of the cheapest linked dry land joined to the city, scaled to the city's buildable dry land. |
| 72 | 28 | **type** `public record OfferSnap(int id, long x0, long y0, long x1, long y1, double km2, double dryKm2, double fresh...` | Immutable FX-thread snapshot of one standing offer from {@link LandMarket#getListing()} (REV-LND1-B #12). |
| 86 | 6 | `public static OfferSnap of(LandParcel p)` _(in LandQuickPicks.OfferSnap)_ |  |
| 93 | 6 | `public static List<OfferSnap> snapshot(List<LandParcel> listing)` _(in LandQuickPicks.OfferSnap)_ |  |
| 105 | 44 | **type** `public record Pick(List<Long> blocks, int level, double km2, double dryKm2, double freshKm2, double seaKm2,...` | One ready-to-lay quick pick. |
| 117 | 1 | `public double drySqFt()` _(in LandQuickPicks.Pick)_ | Dry area added, in square feet. |
| 120 | 1 | `public double usableKm2()` _(in LandQuickPicks.Pick)_ | Usable buildable dry area added, in square kilometres (falls back to dryKm2 when buildable is unmeasured). |
| 123 | 1 | `public double localPrice(double rate)` _(in LandQuickPicks.Pick)_ | Local-currency price at the given exchange rate (local per USD). |
| 126 | 1 | `public int blockCount()` _(in LandQuickPicks.Pick)_ | Number of map blocks in this pick. |
| 129 | 12 | `public boolean equals(Object o)` _(in LandQuickPicks.Pick)_ |  |
| 143 | 5 | `public int hashCode()` _(in LandQuickPicks.Pick)_ |  |
| 156 | 11 | **type** `public static final class Plan` | Worker-measured quick-pick candidate pool (REV-LND1-B r2 #1): holds immutable terrain/area geometry, frozen standing-offer totals, and {@link LandMarket.MeasuredQuote} draft geometry so the FX thread can reprice every... |
| 162 | 4 | `private Plan(double[] targetDryKm2, List<List<Candidate>> tierCandidates)` _(in LandQuickPicks.Plan)_ |  |
| 169 | 16 | **type** `private record Candidate(Set<Long> blockSet, List<Long> blocks, int level, double km2, double dryKm2, doubl...` | One measured candidate patch (frozen standing-offer portion + MeasuredQuote draft rectangles for live FX repricing). |
| 187 | 10 | **type** `private record BlockStats(long totalUnowned, long dryPlots, long linkedDryPlots, long unlinkedDryPlots, lon...` | Exact plot-level terrain and landmass eligibility for one block. |
| 188 | 8 | `boolean eligible()` _(in LandQuickPicks.BlockStats)_ |  |
| 198 | 10 | **type** `private record BlockInfo(long key, long bx, long by, double km2, double dryKm2, double buildableKm2, double...` |  |
| 210 | 12 | **type** `private record OfferGroup(List<Long> blocks, Set<Long> blockSet, double cx, double cy, double dryKm2, doubl...` | An eligible standing dry offer represented as its exact whole-block group at its frozen listed price. |
| 224 | 10 | **type** `private record Seed(List<Long> blocks, double cx, double cy, double dryKm2, double buildableKm2, double usd...` | A candidate starting seed on the city frontier: either a single eligible dry block or an eligible dry standing offer. |
| 236 | 99 | **type** `private static final class TileScan` | Per-compute tile cache so terrain, relief and landmass tiles are read from World at most once. |
| 249 | 1 | **type** `private record TileData(byte[] terrain, byte[] relief, int[] landmass)` _(in LandQuickPicks.TileScan)_ |  |
| 251 | 7 | `TileScan(World world, int home, Set<Integer> linked)` _(in LandQuickPicks.TileScan)_ |  |
| 259 | 20 | `private TileData tile(long tx, long ty)` _(in LandQuickPicks.TileScan)_ |  |
| 280 | 54 | `BlockStats inspectBlock(CityLand land, int level, long key)` _(in LandQuickPicks.TileScan)_ |  |
| 336 | 1 | `private LandQuickPicks()` |  |
| 339 | 8 | `public static Set<Integer> linkedIdsOf(LandManager manager)` | Captures the linked landmass IDs of a {@link LandManager} as an immutable set on the caller's thread. |
| 353 | 5 | `public static List<Pick> compute(LandManager manager)` | Convenience entry point on a live {@link LandManager} (used on generated worlds and by headless checks). |
| 360 | 12 | `public static Plan search(LandManager manager)` | Builds a reusable {@link Plan} from a live {@link LandManager} (generated worlds / headless checks). |
| 378 | 5 | `public static List<Pick> compute(CityLand land, LandMarket.Quoter quoter, int level, double linkedBuildableSqFt, int homeLandma...` | Computes up to three compact, 4-connected, cheapest linked dry-land quick picks from a frozen {@link CityLand}, {@link LandMarket.Quoter}, linked landmass set, and immutable {@link OfferSnap} list. |
| 390 | 90 | `public static Plan search(CityLand land, LandMarket.Quoter quoter, int level, double linkedBuildableSqFt, int homeLandmass, Set...` | Worker-thread candidate search (REV-LND1-B r2 #1, #2): scans the full frontier, builds candidate patches and distinct-size extensions for all three tiers, and measures every unique draft rectangle into {@link LandMark... |
| 487 | 47 | `public static List<Pick> select(Plan plan, LandMarket market)` | FX-thread selection and live repricing (REV-LND1-B r2 #1, #2): reprices every candidate's draft rectangles at {@code market}'s exact current month, ground price, US price level, and seller factors via {@link LandMarke... |
| 536 | 10 | `private static boolean distinctSize(Pick cand, List<Pick> chosen)` | True when {@code cand} has a strictly distinct size (block count, dry area, and displayed label) from every pick already chosen. |
| 547 | 16 | `private static Pick repriceCandidate(Candidate c, LandMarket market)` |  |
| 564 | 1 | **type** `private record ScoredPick(Set<Long> blockSet, Pick pick, boolean met, double score, long firstBlock)` |  |
| 571 | 42 | `private static List<OfferGroup> buildDryOffers(CityLand land, int level, List<OfferSnap> standing, Set<Long> frontierSet, TileS...` | Converts eligible dry standing offers into atomic block groups at their frozen listed prices, verifying BOTH the exact {@link LandMap.Picks} whole-offer rule AND that EVERY single block inside the offer is eligible li... |
| 615 | 18 | `public static boolean isSingleConnected(Set<Long> blocks)` | True when {@code blocks} form a single 4-connected component (empty or singleton is trivially connected). |
| 635 | 21 | `private static List<Long> orderFromFrontier(Set<Long> met, Set<Long> frontierSet)` | Orders a block group in 4-connected BFS order starting from frontier blocks when available. |
| 660 | 50 | `static List<Long> frontierBlocks(CityLand land, int level)` | Collects all free blocks on the city's frontier at {@code level}, in deterministic order. |
| 712 | 4 | `public static Set<Long> parcelBlocks(CityLand land, LandParcel parcel, int level)` | Returns the block keys at {@code level} covering the free ground of {@code parcel}. |
| 717 | 15 | `private static Set<Long> parcelBlocks(CityLand land, long x0, long y0, long x1, long y1, int level)` |  |
| 733 | 4 | `private static void addIfFree(LandGrid grid, int level, long maxIdx, long bx, long by, Set<Long> out)` |  |
| 742 | 69 | `private static List<Seed> buildSeeds(List<OfferGroup> dryOffers, List<BlockInfo> dryFrontier)` | Selects broad starting seeds: every eligible frontier standing offer, the cheapest block from every 4-connected dry frontier component, plus top spaced and absolute-cheapest blocks. |
| 817 | 97 | `private static List<List<Long>> growPatch(CityLand land, LandMarket.Quoter quoter, int level, Seed seed, double targetDryKm2, i...` | Grows a compact 4-connected patch of eligible linked dry blocks starting from {@code seed}. |
| 915 | 5 | `private static int sharedEdgesGroup(List<Long> group, Set<Long> patch)` |  |
| 921 | 15 | `private static void addEligibleNeighbours(CityLand land, LandMarket.Quoter quoter, int level, long maxIdx, LandGrid grid, long ...` |  |
| 937 | 8 | `private static int sharedEdges(long bx, long by, Set<Long> patch)` |  |
| 951 | 26 | `private static BlockInfo quoteEligibleBlock(CityLand land, LandMarket.Quoter quoter, int level, long key, TileScan scan, Map<Lo...` | Checks plot-level eligibility first (tile-cached terrain & linked landmass scan), then quotes eligible blocks once via {@code quoter}. |
| 984 | 54 | `private static Candidate measureCandidate(CityLand land, LinkedHashSet<Long> blockSet, int level, LandMarket.Quoter quoter, Lis...` | Measures {@code blockSet} on the worker, mirroring {@link LandMap.Picks}'s exact whole-offer rule: any standing offer wholly covered by {@code blockSet} keeps its frozen listed price, and each remaining draft rectangl... |

