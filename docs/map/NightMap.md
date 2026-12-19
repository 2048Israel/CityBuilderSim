# NightMap.java - 268 lines · 10 methods · 2 constants · interface

`ham/citybuildersim/ui/NightMap.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The menu's night photograph of an Earth city (GLB1-A).
> 
> WHY: the mock-up lit a screenshot by its colours. A save can find any
> page open, the camera far away and even the centre's plans undrawn.
> Keep just the map's current far pictures or the same shares the far
> view uses without a picture. All terrain reads and drawing can then
> run away from the screen, even after the city has closed.

**Uses:** [World](World.md) (27), [DistrictPicture](DistrictPicture.md) (26), [BuildingVisual](BuildingVisual.md) (7), [LandGrid](LandGrid.md) (4), [CityMap](CityMap.md) (2)

**Used by (1):** [NightPictures](NightPictures.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 197 | `NightMap.Light.HOME` |  |
| 197 | `NightMap.Light.OFFICE` |  |
| 198 | `NightMap.Light.SHOP` |  |
| 198 | `NightMap.Light.WORKS` |  |
| 199 | `NightMap.Light.PORT` |  |
| 199 | `NightMap.Light.STREET` |  |
| 200 | `NightMap.Light.FIELD` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 26 | `NightMap.WIDTH` | `1440, HEIGHT = 810` | Size of the photograph on disk, also the menu reader's bound. |
| 29 | `NightMap.FIELD` | `5 * World.DISTRICT` | Two districts each way from the founding district keep individual blocks visible even in a metropolis. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 33 | `private final World.Key key` |  |
| 34 | `private final long west, north` |  |
| 35 | `private final int siteX, siteY` |  |
| 38 | `private final List<Patch> owned` |  |
| 39 | `private final List<Area> areas` |  |
| 202 | `final int roof, lamp` |  |
| 203 | `final double chance` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 245 | **type** `final class NightMap` | The menu's night photograph of an Earth city (GLB1-A). |
| 31 | 1 | **type** `private record Area(int x, int y, DistrictPicture picture, double[] shares, int step)` |  |
| 37 | 1 | **type** `private record Patch(int x, int y, int size, boolean[] flags)` | An owned district, an owned tile or the flags of a partially owned tile. |
| 42 | 27 | `NightMap(CityMap map)` | Only the map that provided the save job's bytes. |
| 72 | 17 | `private void holdings(LandGrid grid, int x, int y, int size)` | The quadtree answers only for the district being drawn. |
| 91 | 47 | `BufferedImage paint()` | The worker. |
| 140 | 20 | `private void blocks(byte[] plots, Area a)` | One code per picture pixel, clipped to the actual holdings even for a district drawn from shares. |
| 162 | 18 | `private void ground(byte[] plots, int left, int top, int w, int h)` | The shore cuts through a block plot by plot. |
| 181 | 13 | `private static int terrain(int ground)` |  |
| 196 | 30 | **type** `private enum Light` | Roof colour, window colour and chance of a light in a square of two pixels. |
| 205 | 5 | `Light(int roof, int lamp, double chance)` _(in NightMap.Light)_ |  |
| 211 | 14 | `static Light of(int code)` _(in NightMap.Light)_ |  |
| 227 | 27 | `private BufferedImage expose(byte[] plots, int left, int top, int w, int h)` |  |
| 255 | 13 | `private static void glow(int[] rgb, int centre, int colour, int strength)` |  |

