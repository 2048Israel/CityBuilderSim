# LandReads.java - 122 lines · 10 methods · 0 constants · model

`ham/citybuildersim/LandReads.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2).
> 
> WHY THIS EXISTS. MWT1 moved the drawing's reads aside; input still read cold terrain, fields and place names on the screen's
> thread. One reader belongs to a map's world and runs on its worker alone. Its World and EarthTerrain are private: their first
> build holds no monitor the month's world wants. CityLand arguments are copies made before the job is handed over. Only a
> complete answer is handed back; scene nodes and the live city's mutable records are never read here.

**Uses:** [LandMap](LandMap.md) (23), [Resource](Resource.md) (14), [World](World.md) (12), [CityLand](CityLand.md) (7), [LandParcel](LandParcel.md) (4), [Landmasses](Landmasses.md) (2), [Deposit](Deposit.md) (2), [LandMarket](LandMarket.md) (1), [LandmassView](LandmassView.md) (1), [EarthTerrain](EarthTerrain.md) (1)

**Used by (3):** [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MapWaitCheck](MapWaitCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 17 | `private final World.Key key` |  |
| 18 | `private World world` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 107 | **type** `public final class LandReads` | The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2). |
| 20 | 1 | `public LandReads(World.Key key)` |  |
| 22 | 4 | `private World world()` |  |
| 28 | 20 | **type** `public record Point(byte ground, String groundWords, List<String> earthWords, List<LandMap.FieldAt> fields,...` | A plot's ground, its place, the sites beneath it and its landmass, all from one completed read. |
| 30 | 11 | `public List<String> words(CityLand land, LandMarket market, Landmasses lms, long x, long y, int most)` _(in LandReads.Point)_ | The card composed against the city and listing that are on show now; reads no file or world. |
| 43 | 4 | `public String islandWords(Landmasses lms, LandMap.Pick p)` _(in LandReads.Point)_ | The island line against the current linked set, without reading a landmass grid. |
| 49 | 3 | `private List<Deposit> fields(CityLand land, int cell, Resource r)` |  |
| 54 | 17 | `public Point point(CityLand land, long x, long y)` | A pointer's plot. |
| 73 | 8 | `public List<String> globe(double lat, double lon, byte drawn)` | The globe's card beyond the city's plane, by fixed coordinates rather than the mutable view. |
| 83 | 1 | **type** `public record Offers(List<double[]> rings, java.util.Map<Resource, long[]> types)` | An offer card's site rings and counts by type, from the same copied holdings and offers. |
| 85 | 18 | `public Offers offers(CityLand land, List<LandParcel> parcels)` |  |
| 105 | 14 | `public List<java.util.Map<Resource, long[]>> types(CityLand land, List<LandParcel> parcels)` | Each offer's sites by type, one map per offer in the order given: the land office's rows (MWT2), CityLand.sitesOnByType()'s count on this world. |
| 121 | 1 | `public LandMap.Islands islands(CityLand land, Set<Integer> unlinked)` | The hatch's geometry. |

