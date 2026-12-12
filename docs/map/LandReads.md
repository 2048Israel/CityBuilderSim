# LandReads.java - 235 lines · 18 methods · 5 constants · model

`ham/citybuildersim/LandReads.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2).
> 
> WHY THIS EXISTS. MWT1 moved the drawing's reads aside; input still read cold terrain, fields and place names on the screen's
> thread. One reader belongs to a map's world and runs on its worker alone. Its World and EarthTerrain are private: their first
> build holds no monitor the month's world wants. CityLand arguments are copies made before the job is handed over. Only a
> complete answer is handed back; scene nodes and the live city's mutable records are never read here.

**Uses:** [LandMap](LandMap.md) (23), [World](World.md) (20), [EarthData](EarthData.md) (15), [Resource](Resource.md) (14), [CityLand](CityLand.md) (8), [LandParcel](LandParcel.md) (5), [EarthTerrain](EarthTerrain.md) (2), [Landmasses](Landmasses.md) (2), [Deposit](Deposit.md) (2), [EarthProj](EarthProj.md) (1), [HydroSites](HydroSites.md) (1), [LandGrid](LandGrid.md) (1), [LandMarket](LandMarket.md) (1), [LandmassView](LandmassView.md) (1)

**Used by (3):** [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `LandReads.Purchase.KEEP_BYTES` | `16L<<20` | At most this much inflated Earth data stays pinned for a purchase. |
| 37 | `LandReads.Purchase.CAPTURE_BYTES` | `4L<<20` | A separate bound for the world summaries and field reads the worker already makes for the counts. |
| 39 | `LandReads.Purchase.KEEP_TILES` | `96` | The most degree tiles considered for a single purchase area. |
| 40 | `LandReads.Purchase.TILED` | `List.of("sea", "lake", "landcover", "shallow", "depth", EarthData.SLOPE, Eart...` |  |
| 42 | `LandReads.Purchase.WHOLE` | `List.of("geology", "provinces", "landmasses", "slope.est")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final World.Key key` |  |
| 23 | `private World world` |  |
| 45 | `private volatile Warm ready` |  |
| 46 | `private EarthData.PurchaseCapture capture` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 215 | **type** `public final class LandReads` | The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2). |
| 25 | 1 | `public LandReads(World.Key key)` |  |
| 27 | 4 | `private World world()` |  |
| 33 | 96 | **type** `public static final class Purchase` | The worker's last purchase footprint. |
| 44 | 1 | **type** `private record Warm(World.Key world, Ground area, EarthData.PurchaseBlobs data)` _(in LandReads.Purchase)_ |  |
| 49 | 9 | **type** `public record Ground(long x0, long y0, long x1, long y1)` _(in LandReads.Purchase)_ | Half-open bounds copied from the city or an offer on the screen's thread. |
| 50 | 1 | `public Ground(LandParcel p)` _(in LandReads.Purchase.Ground)_ |  |
| 52 | 3 | `Ground union(Ground b)` _(in LandReads.Purchase.Ground)_ |  |
| 56 | 1 | `boolean covers(Ground b)` _(in LandReads.Purchase.Ground)_ |  |
| 60 | 4 | `public int buy(World.Key world, IntSupplier action)` _(in LandReads.Purchase)_ | Applies the last ready bytes during the synchronous purchase, even if a newer read is still running. |
| 65 | 38 | `private void warm(World.Key world, EarthTerrain earth, Ground area)` _(in LandReads.Purchase)_ |  |
| 104 | 14 | `private<T> T fields(Supplier<T> counts)` _(in LandReads.Purchase)_ |  |
| 119 | 9 | `private static int pin(EarthData data, String layer, int index, Map<Long, byte[]> old, Map<Long, byte[]> bytes, long left)` _(in LandReads.Purchase)_ |  |
| 131 | 8 | `public<T> T preparePurchase(CityLand land, List<Purchase.Ground> offers, Purchase purchase, Supplier<T> counts)` | Prepares the city's recount and offer refill before the worker publishes the rows or card. |
| 141 | 20 | **type** `public record Point(byte ground, String groundWords, List<String> earthWords, List<LandMap.FieldAt> fields,...` | A plot's ground, its place, the sites beneath it and its landmass, all from one completed read. |
| 143 | 11 | `public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most)` _(in LandReads.Point)_ | The card composed against the city and listing that are on show now; reads no file or world. |
| 156 | 4 | `public String islandWords(Landmasses lms, LandMap.Pick p)` _(in LandReads.Point)_ | The island line against the current linked set, without reading a landmass grid. |
| 162 | 3 | `private List<Deposit> fields(CityLand land, int cell, Resource r)` |  |
| 167 | 17 | `public Point point(CityLand land, long x, long y)` | A pointer's plot. |
| 186 | 8 | `public List<String> globe(double lat, double lon, byte drawn)` | The globe's card beyond the city's plane, by fixed coordinates rather than the mutable view. |
| 196 | 1 | **type** `public record Offers(List<double[]> rings, java.util.Map<Resource, long[]> types)` | An offer card's site rings and counts by type, from the same copied holdings and offers. |
| 198 | 18 | `public Offers offers(CityLand land, List<LandParcel> parcels)` |  |
| 218 | 14 | `public List<java.util.Map<Resource, long[]>> types(CityLand land, List<LandParcel> parcels)` | Each offer's sites by type, one map per offer in the order given: the land office's rows (MWT2), CityLand.sitesOnByType()'s count on this world. |
| 234 | 1 | `public LandMap.Islands islands(CityLand land, Set<Integer> unlinked)` | The hatch's geometry. |

