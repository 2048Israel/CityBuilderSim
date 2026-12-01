# PlaceGhost.java - 265 lines · 19 methods · 3 constants · interface

`ham/citybuildersim/ui/PlaceGhost.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The kind being placed on the map: its footprint follows the cursor as a ghost, its tag says "fits" or why not, every one of its kind
> that stands is lit, and a click where it fits orders one (UX7; UX1's P4 A, mockup 9).
> 
> WHY THIS EXISTS
> 
> A building was ordered from its card alone, and where it would go was nowhere on the screen. The map is the ground of every page since
> UX2, so the order can be given on it.
> 
> WHAT IT DOES NOT DO
> 
> THE MODEL HAS NO PLACE FOR A BUILDING. The map gives one its plot when it opens (CityMap), so a click orders one exactly as the card's
> "on the best plot" does, and the tag says so. What the ghost reads is what the map shows: the city's own ground, dry, with nothing
> drawn on it. A kind the map places by its own rule - a mine on its field's sites, a work on the shore or at sea, a road, a track, a
> bridge - has no ghost of a plot, and its tag says that instead.
> 
> STARTED by start() - from Build's card or from anywhere on the ground - and stopped by Esc, the card's button pressed again, another
> page, or another city (MapCards.place(), MapCards.escape()).

**Uses:** [MapFrame](MapFrame.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (9), [Palette](Palette.md) (9), [MapView](MapView.md) (6), [BuildScreen](BuildScreen.md) (6), [BuildingVisual](BuildingVisual.md) (4), [BuildCard](BuildCard.md) (3), [MapBuildings](MapBuildings.md) (3), [Pieces](Pieces.md) (3), [World](World.md) (3), [BuildAdvice](BuildAdvice.md) (3), [UserInterface](UserInterface.md) (2), [CityLand](CityLand.md) (2), [BuildingLook](BuildingLook.md) (2), [Frame](Frame.md) (1), [Game](Game.md) (1), [CityMap](CityMap.md) (1), [TimeChart](TimeChart.md) (1), [BuildingType](BuildingType.md) (1)

**Used by (3):** [BuildScreen](BuildScreen.md), [MapView](MapView.md), [PlaceBench](PlaceBench.md)

## Sections

| line | section |
|---:|---|
| 136 | WHETHER IT FITS |
| 202 | THE MAP'S HOOK (MapView.Ghost) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `PlaceGhost.SCALE` | `2 * MapFrame.L0_FROM` | The scale the map comes to, where its buildings are not drawn one by one: pixels a plot. |
| 47 | `PlaceGhost.POINTS` | `5` | Points of a footprint's side that are read, at most. |
| 50 | `PlaceGhost.FITS` | `"fits"` | What its tag says where it goes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `private final UserInterface ui` |  |
| 53 | `private final BuildScreen build` |  |
| 61 | `private BuildingsTemplate what` | The kind being placed, or null. |
| 64 | `private Read read` | What one order of it meets, as last read, and of which month and means. |
| 206 | `private final Font nameFont` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 41 | 225 | **type** `final class PlaceGhost implements MapView.Ghost` | The kind being placed on the map: its footprint follows the cursor as a ghost, its tag says "fits" or why not, every one of its kind that stands is lit, and a click where it fits orders one (UX7; UX1's P4 A, mockup 9). |
| 55 | 4 | `PlaceGhost(UserInterface ui, BuildScreen build)` |  |
| 66 | 1 | **type** `private record Read(int month, int onSite, double cash, double land, BuildCard.Verdict verdict)` |  |
| 69 | 1 | **type** `record Fit(boolean fits, String words)` | The plot under the cursor for it: whether it goes there, and in words. |
| 71 | 1 | `boolean on()` |  |
| 72 | 1 | `boolean on(BuildingsTemplate t)` |  |
| 75 | 1 | `BuildingsTemplate kind()` | The kind being placed, or null. |
| 78 | 12 | `void start(BuildingsTemplate t)` | Starts placing a kind, or goes on with another: the page folds to its panel if it is wide, and the map comes to where its buildings are drawn one by one. |
| 92 | 8 | `boolean stop()` | Nothing is being placed; true when something was. |
| 102 | 7 | `void place(String mode)` | With the frame at every draw: it goes on over the bare ground and beside Build's pages, and stops anywhere else. |
| 111 | 4 | `MapBuildings.Lit set()` | What is lit while it is placed: every one of its kind. |
| 116 | 1 | `private MapView map()` |  |
| 119 | 16 | `private void closer(MapView map)` | The map brought to where it draws its buildings one by one: about its own centre where that is the city's ground, else about the city's. |

### WHETHER IT FITS (lines 136-201)

| line | len | member | says |
|---:|---:|---|---|
| 141 | 4 | `static boolean mapPicks(BuildingsTemplate t)` | Whether the map places a kind by a rule of its own: on its field, on the shore, at sea, as a road, a track or a bridge. |
| 147 | 8 | `private BuildCard.Verdict verdict()` | What one order of it meets now (BuildCard.verdict()), read once for the same month and means. |
| 157 | 17 | `Fit fit(double sx, double sy)` | Whether it goes where the cursor is, and why not: what holds the order first, then the plots. |
| 176 | 5 | `private long[] box(MapFrame f, double sx, double sy)` | Its footprint about the cursor: the plots x0 to x1 and y0 to y1, the last not in it. |
| 183 | 10 | `private String blocked(long[] box)` | Why the ground under it is no place for it: not the city's, or wet; null for none. |
| 195 | 6 | `static long[] points(long from, long to)` | The points read along a side, both ends among them. |

### THE MAP'S HOOK (MapView.Ghost) (lines 202-265)

| line | len | member | says |
|---:|---:|---|---|
| 208 | 18 | `public void draw(GraphicsContext gc, MapFrame f, double sx, double sy)` |  |
| 228 | 25 | `private void tag(GraphicsContext gc, MapFrame f, double sx, double sy, String name, String words, Color tone)` | The tag by the cursor: the kind, "fits" or why not, and what a click and Esc do. |
| 255 | 10 | `public void click(double sx, double sy)` | A click on the ground: one ordered where it fits, through the path every order takes; where it does not, nothing - the tag has said why. |

