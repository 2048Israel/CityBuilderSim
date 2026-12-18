# LandQuickPicks.java - 925 lines · 32 methods · 8 constants · interface

`ham/citybuildersim/ui/LandQuickPicks.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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
>       skip the only dry site), ranks candidate patches by their actual {@link #pricePatch} cost
>       after frozen-offer substitution, and tries runner-up candidates (or extensions from smaller
>       tiers) before dropping any size tier.
> </ul>

**Uses:** [LandMap](LandMap.md) (51), [CityLand](CityLand.md) (15), [LandGrid](LandGrid.md) (13), [World](World.md) (12), [LandMarket](LandMarket.md) (10), [LandParcel](LandParcel.md) (6), [LandManager](LandManager.md) (6), [Landmasses](Landmasses.md) (1)

**Used by (6):** [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapHooksCheck](MapHooksCheck.md), [MapView](MapView.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `LandQuickPicks.TARGET_SHARES` | `{ 0.04, 0.10, 0.25 }` | Target dry area added, as a share of the city's linked buildable dry land: Small, Medium, Large. |
| 53 | `LandQuickPicks.MIN_BLOCKS` | `{ 1, 3, 8 }` | Minimum blocks for each tier so small towns still get three distinct steps. |
| 56 | `LandQuickPicks.MAX_BLOCKS` | `{ 6, 14, 28 }` | Maximum blocks for each tier so very large cities stay snappy and readable on the map. |
| 59 | `LandQuickPicks.MIN_DRY_SHARE` | `0.50` | Minimum dry plot fraction required for any individual block in an automatic quick pick. |
| 62 | `LandQuickPicks.MAX_SPACED_SEEDS` | `24` | Maximum spaced single-block seeds tried in addition to all standing offers and component seeds. |
| 65 | `LandQuickPicks.SEED_SPACING` | `2` | Minimum Manhattan distance (in blocks) between spaced starting seeds. |
| 201 | `LandQuickPicks.TileScan.T` | `World.TILE` |  |
| 202 | `LandQuickPicks.TileScan.N` | `T * T` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 204 | `private final World world` |  |
| 205 | `private final boolean hasLandmasses` |  |
| 206 | `private final boolean hasRelief` |  |
| 207 | `private final int home` |  |
| 208 | `private final Set<Integer> linked` |  |
| 209 | `private final Map<Long, TileData> tiles` |  |
| 210 | `private final Map<Long, BlockStats> blockCache` |  |
| 211 | `private final boolean[] ownedScratch` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 47 | 879 | **type** `public final class LandQuickPicks` | The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, 4-connected patches of the cheapest linked dry land joined to the city, scaled to the city's buildable dry land. |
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
| 151 | 10 | **type** `private record BlockStats(long totalUnowned, long dryPlots, long linkedDryPlots, long unlinkedDryPlots, lon...` | Exact plot-level terrain and landmass eligibility for one block. |
| 152 | 8 | `boolean eligible()` _(in LandQuickPicks.BlockStats)_ |  |
| 162 | 10 | **type** `private record BlockInfo(long key, long bx, long by, double km2, double dryKm2, double buildableKm2, double...` |  |
| 174 | 12 | **type** `private record OfferGroup(List<Long> blocks, Set<Long> blockSet, double cx, double cy, double dryKm2, doubl...` | An eligible standing dry offer represented as its exact whole-block group at its frozen listed price. |
| 188 | 10 | **type** `private record Seed(List<Long> blocks, double cx, double cy, double dryKm2, double buildableKm2, double usd...` | A candidate starting seed on the city frontier: either a single eligible dry block or an eligible dry standing offer. |
| 200 | 99 | **type** `private static final class TileScan` | Per-compute tile cache so terrain, relief and landmass tiles are read from World at most once. |
| 213 | 1 | **type** `private record TileData(byte[] terrain, byte[] relief, int[] landmass)` _(in LandQuickPicks.TileScan)_ |  |
| 215 | 7 | `TileScan(World world, int home, Set<Integer> linked)` _(in LandQuickPicks.TileScan)_ |  |
| 223 | 20 | `private TileData tile(long tx, long ty)` _(in LandQuickPicks.TileScan)_ |  |
| 244 | 54 | `BlockStats inspectBlock(CityLand land, int level, long key)` _(in LandQuickPicks.TileScan)_ |  |
| 300 | 1 | `private LandQuickPicks()` |  |
| 303 | 8 | `public static Set<Integer> linkedIdsOf(LandManager manager)` | Captures the linked landmass IDs of a {@link LandManager} as an immutable set on the caller's thread. |
| 317 | 12 | `public static List<Pick> compute(LandManager manager)` | Convenience entry point on a live {@link LandManager} (used on generated worlds and by headless checks). |
| 335 | 111 | `public static List<Pick> compute(CityLand land, LandMarket.Quoter quoter, int level, double linkedBuildableSqFt, int homeLandma...` | Computes up to three compact, 4-connected, cheapest linked dry-land quick picks from a frozen {@link CityLand}, {@link LandMarket.Quoter}, linked landmass set, and immutable {@link OfferSnap} list. |
| 447 | 1 | **type** `private record ScoredPick(Set<Long> blockSet, Pick pick, boolean met, double score, long firstBlock)` |  |
| 449 | 5 | `private static double centroidX(List<Long> blocks)` |  |
| 455 | 5 | `private static double centroidY(List<Long> blocks)` |  |
| 466 | 42 | `private static List<OfferGroup> buildDryOffers(CityLand land, int level, List<OfferSnap> standing, Set<Long> frontierSet, TileS...` | Converts eligible dry standing offers into atomic block groups at their frozen listed prices, verifying BOTH the exact {@link LandMap.Picks} whole-offer rule AND that EVERY single block inside the offer is eligible li... |
| 510 | 18 | `public static boolean isSingleConnected(Set<Long> blocks)` | True when {@code blocks} form a single 4-connected component (empty or singleton is trivially connected). |
| 530 | 21 | `private static List<Long> orderFromFrontier(Set<Long> met, Set<Long> frontierSet)` | Orders a block group in 4-connected BFS order starting from frontier blocks when available. |
| 555 | 50 | `static List<Long> frontierBlocks(CityLand land, int level)` | Collects all free blocks on the city's frontier at {@code level}, in deterministic order. |
| 607 | 4 | `public static Set<Long> parcelBlocks(CityLand land, LandParcel parcel, int level)` | Returns the block keys at {@code level} covering the free ground of {@code parcel}. |
| 612 | 15 | `private static Set<Long> parcelBlocks(CityLand land, long x0, long y0, long x1, long y1, int level)` |  |
| 628 | 4 | `private static void addIfFree(LandGrid grid, int level, long maxIdx, long bx, long by, Set<Long> out)` |  |
| 637 | 69 | `private static List<Seed> buildSeeds(List<OfferGroup> dryOffers, List<BlockInfo> dryFrontier)` | Selects broad starting seeds: every eligible frontier standing offer, the cheapest block from every 4-connected dry frontier component, plus top spaced and absolute-cheapest blocks. |
| 712 | 97 | `private static List<List<Long>> growPatch(CityLand land, LandMarket.Quoter quoter, int level, Seed seed, double targetDryKm2, i...` | Grows a compact 4-connected patch of eligible linked dry blocks starting from {@code seed}. |
| 810 | 5 | `private static int sharedEdgesGroup(List<Long> group, Set<Long> patch)` |  |
| 816 | 15 | `private static void addEligibleNeighbours(CityLand land, LandMarket.Quoter quoter, int level, long maxIdx, LandGrid grid, long ...` |  |
| 832 | 8 | `private static int sharedEdges(long bx, long by, Set<Long> patch)` |  |
| 846 | 26 | `private static BlockInfo quoteEligibleBlock(CityLand land, LandMarket.Quoter quoter, int level, long key, TileScan scan, Map<Lo...` | Checks plot-level eligibility first (tile-cached terrain & linked landmass scan), then quotes eligible blocks once via {@code quoter}. |
| 878 | 47 | `private static Pick pricePatch(CityLand land, LinkedHashSet<Long> blockSet, int level, LandMarket.Quoter quoter, List<OfferSnap...` | Quotes {@code blockSet} mirroring {@link LandMap.Picks}'s exact pricing: any standing offer wholly covered by {@code blockSet} takes its frozen listed price, and the remaining blocks are merged with {@link LandMap#rec... |

