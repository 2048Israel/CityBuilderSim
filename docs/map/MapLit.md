# MapLit.java - 416 lines · 32 methods · 4 constants · interface

`ham/citybuildersim/ui/MapLit.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building
> pink, the market's in Business violet - and the one building whose card is open, in white.
> 
> <p>WHY APART FROM THE MAP. MapView draws the city's ground and nothing here changes how: this is drawn over it, from what
> CityMap says stands where (WHAT STANDS WHERE), which is what the painter draws from. Nothing is planned for it: a district
> whose plan is being drawn again keeps the boxes it was last read with until the new plan is there, so a month in play does
> not blink the set, and one not read yet is lit when its own tiles are.
> 
> <p>BY THE SCALE. Where buildings are drawn one by one each is outlined, {@link #LEAST_PX} at least; past {@link #MOST_BOXES}
> on the tiles in view those that hold any are tinted instead, since outlines that many cover the map they are drawn on; and at
> the far nodes, where a building is under a pixel, the districts that hold any.
> 
> <p>BY THE TILE (REV-UX5). A tile in view is counted once a plan of its district - and what stands in no plan, the yards, the
> shore's works, the mines and wells on their sites and the oil at sea, once a change of it - and the count says whether the
> buildings are outlined or their tiles tinted before one of them is made: a frame's cost is what is in view, never the city.

**Uses:** [CityMap](CityMap.md) (47), [World](World.md) (20), [MapFrame](MapFrame.md) (8), [MapBuildings](MapBuildings.md) (5), [Palette](Palette.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (3):** [MapBench](MapBench.md), [MapCards](MapCards.md), [MapView](MapView.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `MapLit.LEAST_PX` | `5` | The least a lit building's outline is, in pixels across: smaller is grown about its middle. |
| 41 | `MapLit.MOST_BOXES` | `4_000` | The most buildings outlined one by one, on the tiles in view: past it the tiles that hold any are tinted. |
| 44 | `MapLit.SITE_PAD` | `8` | How far past the tiles in view a site's own district is looked for, in plots: a site is under 8 wide and listed with its middle's district. |
| 50 | `MapLit.FILL_ALPHA` | `0.30, EDGE_ALPHA = 1.0, TILE_ALPHA = 0.22, DISTRICT_ALPHA = 0.34` | A lit building's fill and edge, and a tinted tile's and district's fill. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `int most` | The most buildings outlined in a view: MOST_BOXES, or a check's own, to see the line at a smaller set. |
| 52 | `private MapBuildings.Lit lit` |  |
| 53 | `private boolean[] types` |  |
| 54 | `private int jacket` |  |
| 56 | `private CityMap map` |  |
| 58 | `private List<Row> rows` | The districts that hold any, in rows, read at the far nodes alone, and the map's changes they were read at. |
| 59 | `private long rowsAt` |  |
| 60 | `private final Map<CityMap.District, Held> read` |  |
| 63 | `private final Loose yards` | The yards and the shore's works, and the oil at sea, as a frame last read them. |
| 70 | `private CityMap.Stand stand` |  |
| 71 | `private final int[] lit` |  |
| 72 | `private final List<List<CityMap.Standing>> made` |  |
| 73 | `private final Loose sites` |  |
| 85 | `private CityMap.Apart of` |  |
| 86 | `private boolean any` |  |
| 87 | `private final Map<Long, Tile> tiles` |  |
| 124 | `private final int[] lit` |  |
| 125 | `private final int citys` |  |
| 126 | `private List<CityMap.Standing> made` |  |
| 144 | `private CityMap.Standing marked` | The one building whose card is open. |
| 147 | `private List<CityMap.Standing> outlined` | What the last frame drew (the checks'): the buildings outlined, and the tiles and the districts tinted. |
| 148 | `private int tilesTinted, districtsTinted` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 35 | 382 | **type** `final class MapLit` | The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building pink, the market's in Business violet - and the one building whose card is open, in white. |
| 66 | 1 | **type** `private record Row(long dy, long first, long last, boolean citys)` | Districts side by side that hold any, all in one colour: their row, and the first's and the last's column, in districts of the world. |
| 69 | 13 | **type** `private static final class Held` | A district in view as it was last read: of each tile asked of it how many buildings are lit (-1 for not asked), how many of those are the city's, and the buildings themselves once a frame outlined them. |
| 75 | 6 | `void take(CityMap.Stand now)` _(in MapLit.Held)_ |  |
| 84 | 38 | **type** `private static final class Loose` | Buildings that stand in no plan as they were last read: of each tile asked of them how many are lit and how many of those are the city's (CityMap.Apart.count()), and the buildings themselves once a frame outlined them. |
| 89 | 6 | `void take(CityMap.Apart now, boolean[] types)` _(in MapLit.Loose)_ |  |
| 96 | 5 | `void forget()` _(in MapLit.Loose)_ |  |
| 103 | 9 | `Tile on(long tx, long ty, boolean[] types, boolean[] citys)` _(in MapLit.Loose)_ | A tile's, or null where none is lit. |
| 114 | 7 | `List<CityMap.Standing> madeOn(Tile t, long tx, long ty, boolean[] types)` _(in MapLit.Loose)_ | A tile's buildings, made the first time they are outlined. |
| 123 | 13 | **type** `private static final class Tile` |  |
| 128 | 4 | `Tile(int[] lit, int citys)` _(in MapLit.Tile)_ |  |
| 134 | 1 | `int counted(boolean firstColumn, boolean firstRow)` _(in MapLit.Tile)_ | How many are counted on it in a view whose first column, whose first row it is in: each box once, on the first of the view's tiles it reaches over. |
| 138 | 1 | **type** `private record Reach(Loose loose, long x0, long y0, long x1, long y1)` | Some that stand in no plan, and the tiles of the view they may be on, first and last. |
| 141 | 1 | **type** `private record Part(Held held, long dx, long dy, int x0, int y0, int x1, int y1)` | A district's tiles in a view: the district as read, and the tiles' columns and rows in it, first and last. |
| 151 | 20 | `boolean set(MapBuildings.Lit next)` | Lights a set, or none (null): true when what is lit moved. |
| 172 | 1 | `MapBuildings.Lit lit()` |  |
| 175 | 5 | `boolean mark(CityMap.Standing s)` | The building outlined in white, or none: true when it moved. |
| 181 | 1 | `CityMap.Standing marked()` |  |
| 183 | 1 | `List<CityMap.Standing> outlined()` |  |
| 184 | 1 | `int tilesTinted()` |  |
| 185 | 1 | `int districtsTinted()` |  |
| 187 | 8 | `private void forget()` |  |
| 197 | 7 | `void draw(GraphicsContext gc, MapFrame f, CityMap shown)` | The lit set and the marked building over the plane's picture, in the frame's scale. |
| 205 | 8 | `private void drawSet(GraphicsContext gc, MapFrame f, CityMap shown)` |  |
| 215 | 20 | `private void drawDistricts(GraphicsContext gc, MapFrame f)` | At the far nodes: the districts that hold any, tinted in the owner's colour most of theirs has. |
| 237 | 24 | `private List<Row> rows()` | The districts that hold any in rows: by what each counts, and where it counts none - the later sites of a works counted by the first one's district - by the sites worked. |
| 263 | 63 | `private void drawBuildings(GraphicsContext gc, MapFrame f)` | Nearer: each lit building outlined, or past MOST_BOXES of them the tiles they stand on tinted. |
| 327 | 3 | `private static void reach(Loose some, long x0, long y0, long x1, long y1, List<Reach> out)` |  |
| 332 | 7 | `private int litOn(Held h, int tile)` | How many of a tile's buildings are lit, counted the first time a plan of its district is asked. |
| 341 | 10 | `private List<CityMap.Standing> madeOn(Held h, int tile)` | Those buildings, made the first time they are outlined. |
| 353 | 1 | `private static long tile(double plot)` | The tile a plot's line is in. |
| 356 | 1 | `private static long district(double plot)` | The district a plot's line is in. |
| 358 | 3 | `private static boolean within(CityMap.Standing s, double x0, double y0, double x1, double y1)` |  |
| 363 | 19 | `private void tintTiles(GraphicsContext gc, MapFrame f, List<Part> parts, List<Reach> loose)` | The tiles in view that hold any, off their counts: a business's where one of theirs is, the city's where all are. |
| 383 | 1 | `private static long key(long tx, long ty)` |  |
| 385 | 1 | `private Color colour(CityMap.Standing s)` |  |
| 388 | 3 | `private Color tint(boolean citys)` | The colour a lit building, tile or district is drawn in: the set's own tone when the page gave it one (UX22), else the city's or the businesses'. |
| 393 | 12 | `static double[] screenBox(MapFrame f, CityMap.Standing s)` | A building's box on the screen, LEAST_PX across at least, or null when none of it is in view. |
| 406 | 10 | `private static void outline(GraphicsContext gc, MapFrame f, CityMap.Standing s, Color colour, double fill, double width)` |  |

