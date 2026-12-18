# LandReads.java - 274 lines · 22 methods · 6 constants · model

`ham/citybuildersim/LandReads.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2).
> 
> WHY THIS EXISTS. MWT1 moved the drawing's reads aside; input still read cold terrain, fields and place names on the screen's
> thread. One reader belongs to a map's world and runs on its worker alone. Its World and EarthTerrain are private: their first
> build holds no monitor the month's world wants. CityLand arguments are copies made before the job is handed over. Only a
> complete answer is handed back; scene nodes and the live city's mutable records are never read here.

**Uses:** [World](World.md) (24), [EarthData](EarthData.md) (23), [LandMap](LandMap.md) (23), [Resource](Resource.md) (14), [CityLand](CityLand.md) (12), [LandParcel](LandParcel.md) (5), [EarthTerrain](EarthTerrain.md) (3), [Landmasses](Landmasses.md) (3), [LandGrid](LandGrid.md) (2), [LandMarket](LandMarket.md) (2), [Deposit](Deposit.md) (2), [EarthProj](EarthProj.md) (1), [HydroSites](HydroSites.md) (1), [MoneyReform](MoneyReform.md) (1), [LandmassView](LandmassView.md) (1)

**Used by (5):** [FirstHourBench](FirstHourBench.md), [LandScreen](LandScreen.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `LandReads.Purchase.KEEP_BYTES` | `16L<<20` | At most this much inflated Earth data stays pinned for a purchase. |
| 38 | `LandReads.Purchase.CAPTURE_BYTES` | `4L<<20` | A separate bound for the world summaries and other reads the worker already makes for the counts. |
| 40 | `LandReads.Purchase.FIELD_SEA_BYTES` | `4L<<20` | A separate bound for the sea tiles used in drawing the purchase's field pools. |
| 42 | `LandReads.Purchase.KEEP_TILES` | `96` | The most degree tiles considered for a single purchase area. |
| 43 | `LandReads.Purchase.TILED` | `List.of("sea", "lake", "landcover", "shallow", "depth", EarthData.SLOPE, Eart...` |  |
| 45 | `LandReads.Purchase.WHOLE` | `List.of("geology", "provinces", "landmasses", "slope.est")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private final World.Key key` |  |
| 24 | `private World world` |  |
| 49 | `private volatile Warm ready` |  |
| 50 | `private EarthData.PurchaseCapture capture` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 253 | **type** `public final class LandReads` | The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2). |
| 26 | 1 | `public LandReads(World.Key key)` |  |
| 28 | 4 | `private World world()` |  |
| 34 | 121 | **type** `public static final class Purchase` | The worker's last purchase footprint. |
| 47 | 2 | **type** `private record Warm(World.Key world, Ground area, BitSet cells, Map<Long, byte[]> terrain, Map<Long, byte[]...` _(in LandReads.Purchase)_ |  |
| 53 | 9 | **type** `public record Ground(long x0, long y0, long x1, long y1)` _(in LandReads.Purchase)_ | Half-open bounds copied from the city or an offer on the screen's thread. |
| 54 | 1 | `public Ground(LandParcel p)` _(in LandReads.Purchase.Ground)_ |  |
| 56 | 3 | `Ground union(Ground b)` _(in LandReads.Purchase.Ground)_ |  |
| 60 | 1 | `boolean covers(Ground b)` _(in LandReads.Purchase.Ground)_ |  |
| 64 | 4 | `public int buy(World.Key world, IntSupplier action)` _(in LandReads.Purchase)_ | Applies the last ready bytes during the synchronous purchase, even if a newer read is still running. |
| 69 | 30 | `private static Map<Long, byte[]> terrain(EarthTerrain earth, Ground area, Map<Long, byte[]> old)` _(in LandReads.Purchase)_ |  |
| 100 | 22 | `private<T> T warm(World world, Ground area, BitSet cells, Supplier<T> counts)` _(in LandReads.Purchase)_ |  |
| 123 | 12 | `private static Map<Long, byte[]> fields(World world, BitSet cells, EarthData.PurchaseBlobs prior, Map<Long, byte[]> terrain)` _(in LandReads.Purchase)_ |  |
| 136 | 7 | `private void publish(World world, Ground area, BitSet cells, Map<Long, byte[]> terrain, Map<Long, byte[]> sea)` _(in LandReads.Purchase)_ |  |
| 144 | 10 | `private static int pin(EarthData data, String layer, int index, Map<Long, byte[]> old, Map<Long, byte[]> bytes, long left)` _(in LandReads.Purchase)_ |  |
| 157 | 14 | `public<T> T preparePurchase(CityLand land, List<Purchase.Ground> offers, Purchase purchase, Supplier<T> counts)` | Prepares the city's recount and offer refill before the worker publishes the rows or card. |
| 172 | 3 | `private static void addCells(BitSet cells, Purchase.Ground box)` |  |
| 177 | 23 | **type** `public record Point(byte ground, String groundWords, List<String> earthWords, List<LandMap.FieldAt> fields,...` | A plot's ground, its place, the sites beneath it and its landmass, all from one completed read. |
| 179 | 1 | `public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most)` _(in LandReads.Point)_ | The card composed against the city and listing that are on show now; reads no file or world. |
| 182 | 11 | `public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most, MoneyReform reform)` _(in LandReads.Point)_ | ...with an offer's US$ in today's units (CUR1, LandMap.ownerWords()). |
| 195 | 4 | `public String islandWords(Landmasses lms, LandMap.Pick p)` _(in LandReads.Point)_ | The island line against the current linked set, without reading a landmass grid. |
| 201 | 3 | `private List<Deposit> fields(CityLand land, int cell, Resource r)` |  |
| 206 | 17 | `public Point point(CityLand land, long x, long y)` | A pointer's plot. |
| 225 | 8 | `public List<String> globe(double lat, double lon, byte drawn)` | The globe's card beyond the city's plane, by fixed coordinates rather than the mutable view. |
| 235 | 1 | **type** `public record Offers(List<double[]> rings, java.util.Map<Resource, long[]> types)` | An offer card's site rings and counts by type, from the same copied holdings and offers. |
| 237 | 18 | `public Offers offers(CityLand land, List<LandParcel> parcels)` |  |
| 257 | 14 | `public List<java.util.Map<Resource, long[]>> types(CityLand land, List<LandParcel> parcels)` | Each offer's sites by type, one map per offer in the order given: the land office's rows (MWT2), CityLand.sitesOnByType()'s count on this world. |
| 273 | 1 | `public LandMap.Islands islands(CityLand land, Set<Integer> unlinked)` | The hatch's geometry. |

