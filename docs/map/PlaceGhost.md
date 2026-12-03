# PlaceGhost.java - 298 lines · 20 methods · 5 constants · interface

`ham/citybuildersim/ui/PlaceGhost.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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
> "on the best plot" does, and the tag says so. What the ghost reads is what the map shows (MapView.under()): the city's own ground, dry
> and no steeper than a building stands on, with nothing drawn on it. A kind the map places by its own rule - a mine on its field's sites, a work on the shore or at sea, a road, a track, a
> bridge - has no ghost of a plot, and its tag says that instead.
> 
> STARTED by start() - from Build's card or from anywhere on the ground - and stopped by Esc, the card's button pressed again, another
> page, or another city (MapCards.place(), MapCards.escape()).

**Uses:** [MapFrame](MapFrame.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (9), [Palette](Palette.md) (9), [BuildScreen](BuildScreen.md) (8), [MapView](MapView.md) (6), [BuildingVisual](BuildingVisual.md) (4), [BuildCard](BuildCard.md) (3), [MapBuildings](MapBuildings.md) (3), [Pieces](Pieces.md) (3), [BuildAdvice](BuildAdvice.md) (3), [UserInterface](UserInterface.md) (2), [Frame](Frame.md) (2), [CityLand](CityLand.md) (2), [BuildingLook](BuildingLook.md) (2), [Game](Game.md) (1), [LandManager](LandManager.md) (1), [Landmasses](Landmasses.md) (1), [TimeChart](TimeChart.md) (1), [BuildingType](BuildingType.md) (1)

**Used by (3):** [BuildScreen](BuildScreen.md), [MapView](MapView.md), [PlaceBench](PlaceBench.md)

## Sections

| line | section |
|---:|---|
| 153 | WHETHER IT FITS |
| 212 | THE MAP'S HOOK (MapView.Ghost) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `PlaceGhost.SCALE` | `2 * MapFrame.L0_FROM` | The scale the map comes to, where its buildings are not drawn one by one: pixels a plot. |
| 47 | `PlaceGhost.POINTS` | `5` | Points of a footprint's side whose owner is asked of the land, at most. |
| 50 | `PlaceGhost.FITS` | `"fits", CLOSER = "closer in to place it", NOT_OURS = "not the city's ground",...` | What its tag says where it goes, and why it does not: too far out, or the ground's reason. |
| 53 | `PlaceGhost.EDGE` | `6, ACROSS = 16, DOWN = 18` | Between its tag and the edge of the map's room, and from the pointer to the tag: across and down (px). |
| 56 | `PlaceGhost.TAG_HEIGHT` | `63` | Its tag's height: its name and three lines (px). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `private final UserInterface ui` |  |
| 59 | `private final BuildScreen build` |  |
| 67 | `private BuildingsTemplate what` | The kind being placed, or null (kind() is the one of the city on show). |
| 70 | `private Read read` | What one order of it meets, as last read, and of which month, means and landmass (a port's, where its card picks one). |
| 216 | `private final Font nameFont` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 41 | 258 | **type** `final class PlaceGhost implements MapView.Ghost` | The kind being placed on the map: its footprint follows the cursor as a ghost, its tag says "fits" or why not, every one of its kind that stands is lit, and a click where it fits orders one (UX7; UX1's P4 A, mockup 9). |
| 61 | 4 | `PlaceGhost(UserInterface ui, BuildScreen build)` |  |
| 72 | 1 | **type** `private record Read(int month, int onSite, double cash, double land, int landmass, BuildCard.Verdict verdict)` |  |
| 75 | 1 | **type** `record Fit(boolean fits, String words)` | The plot under the cursor for it: whether it goes there, and in words. |
| 77 | 1 | `boolean on()` |  |
| 78 | 1 | `boolean on(BuildingsTemplate t)` |  |
| 81 | 10 | `BuildingsTemplate kind()` | The kind being placed, the city on show's own - a replay's month is loaded over the last one, or is another Game (REV-UX7B) - or null. |
| 93 | 13 | `void start(BuildingsTemplate t)` | Starts placing a kind, or goes on with another: the page folds to its panel if it is wide, and the map comes to where its buildings are drawn one by one. |
| 108 | 8 | `boolean stop()` | Nothing is being placed; true when something was. |
| 118 | 8 | `void place(String mode)` | With the frame at every draw: it goes on over the bare ground and beside Build's pages, and stops anywhere else. |
| 128 | 4 | `MapBuildings.Lit set()` | What is lit while it is placed: every one of its kind. |
| 133 | 1 | `private MapView map()` |  |
| 136 | 16 | `private void closer(MapView map)` | The map brought to where it draws its buildings one by one: about its own centre where that is the city's ground, else about the city's. |

### WHETHER IT FITS (lines 153-211)

| line | len | member | says |
|---:|---:|---|---|
| 158 | 4 | `static boolean mapPicks(BuildingsTemplate t)` | Whether the map places a kind by a rule of its own: on its field, on the shore, at sea, as a road, a track or a bridge. |
| 164 | 10 | `private BuildCard.Verdict verdict()` | What one order of it meets now (BuildCard.verdict()), read once for the same month and means. |
| 176 | 13 | `Fit fit(double sx, double sy)` | Whether it goes where the cursor is, and why not: nowhere the plane is not drawn (REV-UX7B), then what holds the order, then the plots. |
| 191 | 5 | `private long[] box(MapFrame f, double sx, double sy)` | Its footprint about the cursor: the plots x0 to x1 and y0 to y1, the last not in it. |
| 198 | 5 | `private boolean others(long[] box)` | Whether any of the points of its footprint is not the city's: asked of the land before the map's tiles are, which far ground may have none of. |
| 205 | 6 | `static long[] points(long from, long to)` | The points read along a side, both ends among them. |

### THE MAP'S HOOK (MapView.Ghost) (lines 212-298)

| line | len | member | says |
|---:|---:|---|---|
| 218 | 18 | `public void draw(GraphicsContext gc, MapFrame f, double sx, double sy)` |  |
| 238 | 27 | `private void tag(GraphicsContext gc, MapFrame f, double sx, double sy, String name, String words, Color tone)` | The tag by the cursor: the kind, "fits" or why not, and what a click and Esc do. |
| 271 | 15 | `static double[] tagAt(double sx, double sy, double w, double h, double left, double right, double foot, javafx.geometry.Bounds ...` | Where the tag stands, {left, top}: right of and under the pointer, or the other side of it where what stands over the map would cover it - the page at the left, the needs at the right, the ticket at the foot, which ha... |
| 288 | 10 | `public void click(double sx, double sy)` | A click on the ground: one ordered where it fits, through the path every order takes; where it does not, nothing - the tag has said why. |

