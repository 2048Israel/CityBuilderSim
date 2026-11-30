# MapLit.java - 243 lines · 20 methods · 4 constants · interface

`ham/citybuildersim/ui/MapLit.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building
> pink, the market's in Business violet - and the one building whose card is open, in white.
> 
> <p>WHY APART FROM THE MAP. MapView draws the city's ground and nothing here changes how: this is drawn over it, from what
> CityMap says stands where (WHAT STANDS WHERE), which is what the painter draws from. Nothing is planned for it: a district
> whose plan is being drawn again keeps the boxes it was last read with until the new plan is there, so a month in play does
> not blink the set, and one not read yet is lit when its own tiles are.
> 
> <p>BY THE SCALE. Where buildings are drawn one by one each is outlined, {@link #LEAST_PX} at least; past {@link #MOST_BOXES}
> in view the tiles that hold any are tinted instead, since outlines that many cover the map they are drawn on; and at the far
> nodes, where a building is under a pixel, the districts that hold any.

**Uses:** [CityMap](CityMap.md) (35), [MapFrame](MapFrame.md) (9), [World](World.md) (9), [Palette](Palette.md) (7), [MapBuildings](MapBuildings.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (3):** [MapBench](MapBench.md), [MapCards](MapCards.md), [MapView](MapView.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `MapLit.LEAST_PX` | `5` | The least a lit building's outline is, in pixels across: smaller is grown about its middle. |
| 37 | `MapLit.MOST_BOXES` | `4_000` | The most buildings outlined one by one in a view: past it the tiles that hold any are tinted. |
| 40 | `MapLit.SITE_PAD` | `8` | How far past a district's square its sites' boxes are looked for, in plots: a site is under 8 wide and listed with its middle's district. |
| 43 | `MapLit.FILL_ALPHA` | `0.30, EDGE_ALPHA = 1.0, TILE_ALPHA = 0.22, DISTRICT_ALPHA = 0.34` | A lit building's fill and edge, and a tinted tile's and district's fill. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private MapBuildings.Lit lit` |  |
| 46 | `private boolean[] types` |  |
| 47 | `private int jacket` |  |
| 49 | `private CityMap map` |  |
| 50 | `private long at` |  |
| 52 | `private List<CityMap.District> districts` | The districts that hold any, read at the far nodes alone, and the map's changes they were read at. |
| 53 | `private long districtsAt` |  |
| 54 | `private final Map<CityMap.District, Read> read` |  |
| 60 | `private CityMap.Standing marked` | The one building whose card is open. |
| 63 | `private List<CityMap.Standing> outlined` | What the last frame drew (the checks'): the buildings outlined, and the tiles and the districts tinted. |
| 64 | `private int tilesTinted, districtsTinted` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 31 | 213 | **type** `final class MapLit` | The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building pink, the market's in Business violet - and the one building whose card is open, in white. |
| 57 | 1 | **type** `private record Read(long at, List<CityMap.Standing> standing)` | A district's lit buildings, and the map's changes they were read at. |
| 67 | 18 | `boolean set(MapBuildings.Lit next)` | Lights a set, or none (null): true when what is lit moved. |
| 86 | 1 | `MapBuildings.Lit lit()` |  |
| 89 | 5 | `boolean mark(CityMap.Standing s)` | The building outlined in white, or none: true when it moved. |
| 95 | 1 | `CityMap.Standing marked()` |  |
| 97 | 1 | `List<CityMap.Standing> outlined()` |  |
| 98 | 1 | `int tilesTinted()` |  |
| 99 | 1 | `int districtsTinted()` |  |
| 101 | 6 | `private void forget()` |  |
| 109 | 7 | `void draw(GraphicsContext gc, MapFrame f, CityMap shown)` | The lit set and the marked building over the plane's picture, in the frame's scale. |
| 117 | 9 | `private void drawSet(GraphicsContext gc, MapFrame f, CityMap shown)` |  |
| 128 | 17 | `private void drawDistricts(GraphicsContext gc, MapFrame f)` | At the far nodes: the districts that count any, tinted in the owner's colour most of theirs has. |
| 147 | 32 | `private void drawBuildings(GraphicsContext gc, MapFrame f)` | Nearer: each lit building outlined, or past MOST_BOXES of them the tiles they stand on tinted. |
| 181 | 1 | `private static long district(double plot)` | The district a plot's line is in. |
| 184 | 7 | `private void atSea(List<CityMap.Standing> out)` | The platforms' jackets and their wells, which stand on the water and in no district. |
| 192 | 3 | `private static void within(List<CityMap.Standing> from, double x0, double y0, double x1, double y1, List<CityMap.Standing> out)` |  |
| 196 | 11 | `private void tintTiles(GraphicsContext gc, MapFrame f, List<CityMap.Standing> seen)` |  |
| 208 | 8 | `private static void tint(GraphicsContext gc, MapFrame f, Set<Long> tiles, String colour)` |  |
| 217 | 1 | `private Color colour(CityMap.Standing s)` |  |
| 220 | 12 | `static double[] screenBox(MapFrame f, CityMap.Standing s)` | A building's box on the screen, LEAST_PX across at least, or null when none of it is in view. |
| 233 | 10 | `private static void outline(GraphicsContext gc, MapFrame f, CityMap.Standing s, Color colour, double fill, double width)` |  |

