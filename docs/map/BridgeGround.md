# BridgeGround.java - 130 lines · 10 methods · 0 constants · model

`ham/citybuildersim/BridgeGround.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The ground a bridge is surveyed over, read from the World and the city's land: the Earth's terrain, relief and landmass a
> tile at a time, the city's ownership from the land's grid, and the linked set from the books by landmass.
> 
> WHY THIS EXISTS. BridgeSurvey is a function of a small interface so that the harness can hand it a grid of its own
> making; this is the interface's one reader of the real thing (ET6, spec-earth2-terrain 6.3: the model reads World and
> CityLand, never the map). It reads nothing it does not need: a tile's relief and landmass only where the city owns dry
> ground in it, and the landmass of a plot the data names none for is home's, as Landmasses counts it.
> 
> WHY THE SEEDS ARE KEPT (AP13, Jerus 2026-12-06: slot 6 "very slow"). Each survey asked mayHold() - World.idsNear() - of
> every tile the city owns, to find the few hundred that can hold the far landmass: at 119,808 owned tiles, past
> EarthTerrain.IDS_KEPT's 100,000, the memory was cleared inside every pass and each survey drew every tile's window again,
> about 1 s a survey, twelve to forty-two surveys a month. Now one pass finds the seed tiles of every landmass (Seeds),
> kept by the game under the key its kept surveys have (Game.bridgeGround()), so a ground the key stamps pays it once.

**Uses:** [World](World.md) (12), [BridgeSurvey](BridgeSurvey.md) (4), [CityLand](CityLand.md) (3), [Landmasses](Landmasses.md) (3), [LandGrid](LandGrid.md) (2)

**Used by (2):** [BridgeCheck](BridgeCheck.md), [Game](Game.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final World world` |  |
| 23 | `private final CityLand land` |  |
| 24 | `private final Landmasses landmasses` |  |
| 25 | `private final Seeds seeds` |  |
| 26 | `private final int[] ids` |  |
| 27 | `private final int[] held` |  |
| 30 | `static int seedPasses` | How many seed passes have been made in this process (AP13): a harness reads that a ground the key stamps is passed over once. |
| 39 | `private long[] owned` |  |
| 40 | `private final java.util.HashMap<Integer, long[]> near` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 111 | **type** `final class BridgeGround implements BridgeSurvey.Ground` | The ground a bridge is surveyed over, read from the World and the city's land: the Earth's terrain, relief and landmass a tile at a time, the city's ownership from the land's grid, and the linked set from the books by... |
| 38 | 4 | **type** `static final class Seeds` | The seed tiles of every landmass a survey can seed from, found in one pass over ownedTiles() on the first ask and kept: the owned tiles in order, and for each landmass off home those whose window of cells (World.idsNe... |
| 43 | 3 | `BridgeGround(World world, CityLand land, Landmasses landmasses)` |  |
| 48 | 6 | `BridgeGround(World world, CityLand land, Landmasses landmasses, Seeds seeds)` | A ground whose seed tiles are found once into `seeds` and read from there after (null: asked of every owned tile each time, as the interface does). |
| 55 | 1 | `public int home()` |  |
| 57 | 1 | `public int[] linkedIds()` |  |
| 59 | 13 | `public long[] ownedTiles()` |  |
| 74 | 5 | `public boolean mayHold(long tx, long ty, int landmass)` | A tile can hold dry ground of a landmass off home only where the landmass layer has a cell of it within the reach of the tile (World.idsNear(): a window of cells, no plot read); home's ground can lie anywhere. |
| 81 | 8 | `public long[] seedTiles(int landmass)` | The owned tiles that may hold the landmass (mayHold()), in order: from the kept Seeds, found in one pass on the first ask. |
| 91 | 19 | `private void pass(Seeds into)` | The one pass: every owned tile's window of cells read once (idsNear() is each id once, ascending), the tile filed under each landmass it names but home, whose ground can lie anywhere: its seeds are every owned tile. |
| 111 | 17 | `public void tile(long tx, long ty, BridgeSurvey.Tile out)` |  |
| 129 | 1 | `public double depthM(long x, long y)` |  |

