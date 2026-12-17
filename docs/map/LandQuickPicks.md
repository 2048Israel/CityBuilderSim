# LandQuickPicks.java - 679 lines · 23 methods · 6 constants · interface

`ham/citybuildersim/ui/LandQuickPicks.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, connected patches
> of the cheapest dry land joined to the city, scaled to the city's owned dry land.
> 
> Pure Java with no JavaFX dependency so {@code LandCheck} can exercise it directly and Earth
> worlds can compute it off the FX thread on {@code MapView.QUOTES} using a frozen
> {@link LandMarket.Quoter}. Recognizes dry standing offers in {@link LandMarket} (whose frozen
> listed prices may be much cheaper than today's draft price) so {@code LandMap.Picks.wholeOffers()}
> gives the player those standing-offer prices automatically. Water-only blocks and offers are
> never suggested (water is bought only when the player picks it on the map).

**Uses:** [LandMap](LandMap.md) (36), [CityLand](CityLand.md) (24), [World](World.md) (10), [LandParcel](LandParcel.md) (9), [LandGrid](LandGrid.md) (9), [LandMarket](LandMarket.md) (7), [LandManager](LandManager.md) (4), [Landmasses](Landmasses.md) (2)

**Used by (6):** [FundingBench](FundingBench.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapView](MapView.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `LandQuickPicks.TARGET_SHARES` | `{ 0.04, 0.10, 0.25 }` | Target dry area added, as a share of the city's linked dry land: Small, Medium, Large. |
| 38 | `LandQuickPicks.MIN_BLOCKS` | `{ 1, 3, 8 }` | Minimum blocks for each tier so small towns still get three distinct steps. |
| 41 | `LandQuickPicks.MAX_BLOCKS` | `{ 6, 14, 28 }` | Maximum blocks for each tier so very large cities stay snappy and readable on the map. |
| 44 | `LandQuickPicks.MAX_SEEDS` | `6` | Maximum distinct frontier seeds tried per tier (spread around the city edge). |
| 47 | `LandQuickPicks.SEED_SPACING` | `2` | Minimum Manhattan distance (in blocks) between distinct starting seeds. |
| 50 | `LandQuickPicks.MAX_FRONTIER_QUOTES` | `120` | Cap on frontier blocks quoted on huge sprawling perimeters so Earth quotes stay fast. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 32 | 648 | **type** `public final class LandQuickPicks` | The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, connected patches of the cheapest dry land joined to the city, scaled to the city's owned dry land. |
| 56 | 41 | **type** `public record Pick(List<Long> blocks, int level, double km2, double dryKm2, double freshKm2, double seaKm2,...` | One ready-to-lay quick pick. |
| 68 | 1 | `public double drySqFt()` _(in LandQuickPicks.Pick)_ | Dry area added, in square feet. |
| 71 | 1 | `public double localPrice(double rate)` _(in LandQuickPicks.Pick)_ | Local-currency price at the given exchange rate (local per USD). |
| 74 | 1 | `public int blockCount()` _(in LandQuickPicks.Pick)_ | Number of map blocks in this pick. |
| 77 | 12 | `public boolean equals(Object o)` _(in LandQuickPicks.Pick)_ |  |
| 91 | 5 | `public int hashCode()` _(in LandQuickPicks.Pick)_ |  |
| 98 | 15 | **type** `private record BlockInfo(long key, long bx, long by, double km2, double dryKm2, double freshKm2, double sea...` |  |
| 111 | 1 | `double effectiveDry()` _(in LandQuickPicks.BlockInfo)_ |  |
| 115 | 13 | **type** `private record OfferGroup(List<Long> blocks, Set<Long> blockSet, double cx, double cy, double dryKm2, doubl...` | A standing dry offer represented as its exact whole-block group at its frozen listed price. |
| 130 | 10 | **type** `private record Seed(List<Long> blocks, double cx, double cy, double dryKm2, double effectiveDry, double usd...` | A candidate starting seed on the city frontier: either a single dry block or a whole dry standing offer. |
| 141 | 1 | `private LandQuickPicks()` |  |
| 148 | 10 | `public static List<Pick> compute(LandManager manager)` | Convenience entry point on a live {@link LandManager} (used on generated worlds and by headless checks). |
| 163 | 99 | `public static List<Pick> compute(CityLand land, LandMarket.Quoter quoter, int level, double linkedOwnedSqFt, Set<Integer> unlin...` | Computes up to three compact, connected, cheapest dry-land quick picks from a frozen {@link CityLand}, {@link LandMarket.Quoter}, and standing-offer snapshot. |
| 263 | 1 | **type** `private record GrownPatch(List<Long> blocks, double dryKm2, double effectiveDry, double usd)` |  |
| 269 | 44 | `private static List<OfferGroup> buildDryOffers(CityLand land, int level, List<LandParcel> standing, Set<Long> frontierSet, Worl...` | Converts dry standing offers into atomic block groups at their frozen listed prices, matching {@link LandMap.Picks}'s whole-offer rule so picking these blocks receives the standing price. |
| 315 | 21 | `private static List<Long> orderFromFrontier(Set<Long> met, Set<Long> frontierSet)` | Orders a block group in 4-connected BFS order starting from frontier blocks when available. |
| 341 | 50 | `static List<Long> frontierBlocks(CityLand land, int level)` | Collects all free blocks on the city's frontier at {@code level}, in deterministic order. |
| 393 | 15 | `public static Set<Long> parcelBlocks(CityLand land, LandParcel parcel, int level)` | Returns the block keys at {@code level} covering the free ground of {@code parcel}. |
| 409 | 4 | `private static void addIfFree(LandGrid grid, int level, long maxIdx, long bx, long by, Set<Long> out)` |  |
| 414 | 9 | `private static List<Long> subsampleFrontier(List<Long> frontier)` |  |
| 424 | 16 | `private static List<Seed> pickSeeds(List<Seed> sortedSeeds)` |  |
| 446 | 100 | `private static GrownPatch growPatch(CityLand land, LandMarket.Quoter quoter, int level, Seed seed, double targetDryKm2, int min...` | Grows a compact 4-connected patch of dry blocks starting from {@code seed}. |
| 547 | 5 | `private static int sharedEdgesGroup(List<Long> group, Set<Long> patch)` |  |
| 553 | 17 | `private static void addDryNeighbours(CityLand land, LandMarket.Quoter quoter, int level, long maxIdx, LandGrid grid, long bx, l...` |  |
| 571 | 8 | `private static int sharedEdges(long bx, long by, Set<Long> patch)` |  |
| 581 | 31 | `private static BlockInfo quoteBlock(CityLand land, LandMarket.Quoter quoter, int level, long key, World earthWorld, Set<Integer...` | Quotes one free block once and caches it; returns null for water/ice-only or empty blocks. |
| 614 | 16 | `private static boolean isBlockUnlinked(World world, CityLand land, long[] r, Set<Integer> unlinked)` | Samples up to 5 points inside the block's free ground to detect whether it lies on an unlinked island. |
| 636 | 43 | `private static Pick pricePatch(CityLand land, LinkedHashSet<Long> blockSet, int level, LandMarket.Quoter quoter, List<LandParce...` | Quotes {@code blockSet} mirroring {@link LandMap.Picks}'s own pricing: any standing offer wholly covered by {@code blockSet} takes its listed price, and the remaining blocks are merged with {@link LandMap#rectangles} ... |

