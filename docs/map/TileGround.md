# TileGround.java - 146 lines · 12 methods · 7 constants · model

`ham/citybuildersim/TileGround.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Whole tiles' exact counts, kept by region (PLN2): each 32-plot tile's plots by World's classes, its dry ground by
> relief and its shallow sea after them (CityLand.WIDE), and its buildable plots inside the tile's edge ring (the map's
> inner room, CityMap.measure()), drawn once a world and read alike by an offer's count, the sellers' split, the
> landmass recount and the map's room.
> 
> WHY. Until PLN2 the counts were kept 65,536 tiles at most (CityLand.TILE_COUNTS_KEPT, about 60,000 km2), one object
> of some 200 bytes a tile, so a purchase larger than that was drawn again by every reader in turn: PLN1's 1.51 million
> km2 square was drawn by the draft's count, again tile by tile by the sellers' split, again by the landmass recount,
> and the map drew the 159,488 km2 square a fourth time in the month after (62 s, against a steady 0.1 s). The draft
> alone took 14.5 minutes and the purchase never returned. Kept compactly by region (REGION x REGION tiles, FIELDS
> shorts a tile: 7 KB a region), REGIONS_KEPT regions hold about 4.2 million tiles, so a tile is drawn once between the
> draft and the month after it, whatever the purchase's size. The figures are a pure function of the world and the tile,
> so nothing a reader gets depends on what was kept: only how often a tile is drawn.

**Uses:** [World](World.md) (15), [CityLand](CityLand.md) (7), [EarthMemory](EarthMemory.md) (2)

**Used by (4):** [CityLand](CityLand.md), [CityMap](CityMap.md), [LandmassCheck](LandmassCheck.md), [Landmasses](Landmasses.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 26 | `TileGround.REGION` | `16` | A region's side, in tiles: 16 (512 plots, about 15 km). |
| 29 | `TileGround.FIELDS` | `CityLand.WIDE + 1` | The figures kept a tile: CityLand.WIDE counts, then the inner buildable plots (INNER). |
| 32 | `TileGround.INNER` | `CityLand.WIDE` | Where a tile's buildable plots inside its edge ring sit among its FIELDS: after the WIDE counts. |
| 35 | `TileGround.REGIONS_KEPT` | `16_384` | Regions kept before the least recently asked are let go: 16,384 (about 4.2 million tiles, some 120 MB when all are full). |
| 38 | `TileGround.DRAWN` | `new AtomicLong()` | Tiles drawn for their figures since the game's start (or forgetForTest()): a harness's count of how often the ground is drawn. |
| 41 | `TileGround.WRITTEN` | `new AtomicLong()` | Tiles whose figures were written since the game's start (or forgetForTest()): a harness's, to see a tile written once however many readers drew it. |
| 53 | `TileGround.KEPT` | `new EarthMemory<>(1024, REGIONS_KEPT)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 49 | `final short[] values` |  |
| 50 | `final AtomicLongArray filled` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 21 | 126 | **type** `final class TileGround` | Whole tiles' exact counts, kept by region (PLN2): each 32-plot tile's plots by World's classes, its dry ground by relief and its shallow sea after them (CityLand.WIDE), and its buildable plots inside the tile's edge r... |
| 23 | 1 | `private TileGround()` |  |
| 43 | 3 | **type** `private record Key(World.Key world, long rx, long ry)` |  |
| 44 | 1 | `public int hashCode()` _(in TileGround.Key)_ |  |
| 48 | 4 | **type** `private static final class Region` | One region's tiles: their FIELDS figures one after another, and a bit a tile once they are written. |
| 56 | 5 | `static long[] counts(World world, long tx, long ty)` | A whole tile's plots by World's classes, and its dry ground by relief and shallow sea after them (CityLand.WIDE): a new array. |
| 63 | 7 | `static void addCounts(World world, long tx, long ty, long[] into)` | Adds a whole tile's counts (CityLand.WIDE) into `into`, from its first entry. |
| 72 | 7 | `static int buildable(World world, long tx, long ty)` | A whole tile's buildable plots (World.buildable(): dry, flat or foothill). |
| 81 | 6 | `static int innerBuildable(World world, long tx, long ty)` | A whole tile's buildable plots inside its edge ring: neither in its first or last row nor in its first or last column (CityMap.measure()'s inner). |
| 89 | 5 | `static void forgetForTest()` | Everything kept let go, and the count of tiles drawn back to zero, as at the game's start: a check's. |
| 96 | 3 | `static void drawAsColdReaderForTest(World world, long tx, long ty)` | Draws a tile as a reader that found it unwritten would, whether or not another has written it since: a check's, for two cold readers of one tile. |
| 100 | 3 | `private static int slot(long tx, long ty)` |  |
| 104 | 3 | `private static boolean filled(Region r, int at)` |  |
| 108 | 13 | `private static Region region(World world, long tx, long ty)` |  |
| 123 | 23 | `private static void fill(World world, long tx, long ty, Region r, int at)` | Draws the tile and writes its figures: the same plots CityLand.tally() counts, and the map's inner rule. |

