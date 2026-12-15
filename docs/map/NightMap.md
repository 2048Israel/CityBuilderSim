# NightMap.java - 250 lines · 10 methods · 2 constants · interface

`ham/citybuildersim/ui/NightMap.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The menu's night photograph of an Earth city (GLB1-A).
> 
> WHY: the mock-up lit a screenshot by its colours. A save can find any
> page open, the camera far away and even the centre's plans undrawn.
> Keep just the map's current far pictures or the same shares the far
> view uses without a picture. All terrain reads and drawing can then
> run away from the screen, even after the city has closed.

**Uses:** [DistrictPicture](DistrictPicture.md) (26), [World](World.md) (22), [BuildingVisual](BuildingVisual.md) (7), [CityMap](CityMap.md) (3), [Game](Game.md) (1), [LandGrid](LandGrid.md) (1)

**Used by (1):** [NightPictures](NightPictures.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 179 | `NightMap.Light.HOME` |  |
| 179 | `NightMap.Light.OFFICE` |  |
| 180 | `NightMap.Light.SHOP` |  |
| 180 | `NightMap.Light.WORKS` |  |
| 181 | `NightMap.Light.PORT` |  |
| 181 | `NightMap.Light.STREET` |  |
| 182 | `NightMap.Light.FIELD` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `NightMap.WIDTH` | `1440, HEIGHT = 810` | Size of the photograph on disk, also the menu reader's bound. |
| 30 | `NightMap.FIELD` | `5 * World.DISTRICT` | Two districts each way from the founding district keep individual blocks visible even in a metropolis. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `private final World.Key key` |  |
| 35 | `private final long west, north` |  |
| 36 | `private final int siteX, siteY` |  |
| 37 | `private final long[][] owned` |  |
| 38 | `private final List<Area> areas` |  |
| 184 | `final int roof, lamp` |  |
| 185 | `final double chance` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 226 | **type** `final class NightMap` | The menu's night photograph of an Earth city (GLB1-A). |
| 32 | 1 | **type** `private record Area(int x, int y, DistrictPicture picture, double[] shares, int step)` |  |
| 41 | 5 | `static NightMap capture(Game g)` | Between frames. |
| 47 | 27 | `private NightMap(CityMap map)` |  |
| 76 | 44 | `BufferedImage paint()` | The worker. |
| 122 | 20 | `private void blocks(byte[] plots, Area a)` | One code per picture pixel, clipped to the actual holdings even for a district drawn from shares. |
| 144 | 18 | `private void ground(byte[] plots, int left, int top, int w, int h)` | The shore cuts through a block plot by plot. |
| 163 | 13 | `private static int terrain(int ground)` |  |
| 178 | 30 | **type** `private enum Light` | Roof colour, window colour and chance of a light in a square of two pixels. |
| 187 | 5 | `Light(int roof, int lamp, double chance)` _(in NightMap.Light)_ |  |
| 193 | 14 | `static Light of(int code)` _(in NightMap.Light)_ |  |
| 209 | 27 | `private BufferedImage expose(byte[] plots, int left, int top, int w, int h)` |  |
| 237 | 13 | `private static void glow(int[] rgb, int centre, int colour, int strength)` |  |

