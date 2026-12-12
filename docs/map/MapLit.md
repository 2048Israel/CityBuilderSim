# MapLit.java - 433 lines · 33 methods · 5 constants · interface

`ham/citybuildersim/ui/MapLit.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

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

**Uses:** [CityMap](CityMap.md) (47), [World](World.md) (20), [MapFrame](MapFrame.md) (8), [MapBuildings](MapBuildings.md) (5), [Palette](Palette.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (3):** [MapBench](MapBench.md), [MapCards](MapCards.md), [MapView](MapView.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `MapLit.LEAST_PX` | `5` | The least a lit building's outline is, in pixels across: smaller is grown about its middle. |
| 41 | `MapLit.MOST_BOXES` | `4_000` | The most buildings outlined one by one, on the tiles in view: past it the tiles that hold any are tinted. |
| 44 | `MapLit.SITE_PAD` | `8` | How far past the tiles in view a site's own district is looked for, in plots: a site is under 8 wide and listed with its middle's district. |
| 47 | `MapLit.DIM_ALPHA` | `0.55` | How much of the map's own picture the dark fill takes while a set is lit (UX23, mockup 16): 0 leaves it, 1 is black; nothing dims with no set lit. |
| 53 | `MapLit.FILL_ALPHA` | `0.30, EDGE_ALPHA = 1.0, TILE_ALPHA = 0.22, DISTRICT_ALPHA = 0.34` | A lit building's fill and edge, and a tinted tile's and district's fill. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `int most` | The most buildings outlined in a view: MOST_BOXES, or a check's own, to see the line at a smaller set. |
| 55 | `private MapBuildings.Lit lit` |  |
| 56 | `private boolean[] types` |  |
| 57 | `private int jacket` |  |
| 59 | `private CityMap map` |  |
| 61 | `private List<Row> rows` | The districts that hold any, in rows, read at the far nodes alone, and the map's changes they were read at. |
| 62 | `private long rowsAt` |  |
| 63 | `private final Map<CityMap.District, Held> read` |  |
| 66 | `private final Loose yards` | The yards and the shore's works, and the oil at sea, as a frame last read them. |
| 73 | `private CityMap.Stand stand` |  |
| 74 | `private final int[] lit` |  |
| 75 | `private final List<List<CityMap.Standing>> made` |  |
| 76 | `private final Loose sites` |  |
| 88 | `private CityMap.Apart of` |  |
| 89 | `private boolean any` |  |
| 90 | `private final Map<Long, Tile> tiles` |  |
| 127 | `private final int[] lit` |  |
| 128 | `private final int citys` |  |
| 129 | `private List<CityMap.Standing> made` |  |
| 147 | `private CityMap.Standing marked` | The one building whose card is open. |
| 150 | `private List<CityMap.Standing> outlined` | What the last frame drew (the checks'): the buildings outlined, and the tiles and the districts tinted. |
| 151 | `private int tilesTinted, districtsTinted` |  |
| 154 | `private boolean dimmed` | Whether the last frame dimmed the rest of the map (a set lit with something standing). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 35 | 399 | **type** `final class MapLit` | The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building pink, the market's in Business violet - and the one building whose card is open, in white. |
| 69 | 1 | **type** `private record Row(long dy, long first, long last, boolean citys)` | Districts side by side that hold any, all in one colour: their row, and the first's and the last's column, in districts of the world. |
| 72 | 13 | **type** `private static final class Held` | A district in view as it was last read: of each tile asked of it how many buildings are lit (-1 for not asked), how many of those are the city's, and the buildings themselves once a frame outlined them. |
| 78 | 6 | `void take(CityMap.Stand now)` _(in MapLit.Held)_ |  |
| 87 | 38 | **type** `private static final class Loose` | Buildings that stand in no plan as they were last read: of each tile asked of them how many are lit and how many of those are the city's (CityMap.Apart.count()), and the buildings themselves once a frame outlined them. |
| 92 | 6 | `void take(CityMap.Apart now, boolean[] types)` _(in MapLit.Loose)_ |  |
| 99 | 5 | `void forget()` _(in MapLit.Loose)_ |  |
| 106 | 9 | `Tile on(long tx, long ty, boolean[] types, boolean[] citys)` _(in MapLit.Loose)_ | A tile's, or null where none is lit. |
| 117 | 7 | `List<CityMap.Standing> madeOn(Tile t, long tx, long ty, boolean[] types)` _(in MapLit.Loose)_ | A tile's buildings, made the first time they are outlined. |
| 126 | 13 | **type** `private static final class Tile` |  |
| 131 | 4 | `Tile(int[] lit, int citys)` _(in MapLit.Tile)_ |  |
| 137 | 1 | `int counted(boolean firstColumn, boolean firstRow)` _(in MapLit.Tile)_ | How many are counted on it in a view whose first column, whose first row it is in: each box once, on the first of the view's tiles it reaches over. |
| 141 | 1 | **type** `private record Reach(Loose loose, long x0, long y0, long x1, long y1)` | Some that stand in no plan, and the tiles of the view they may be on, first and last. |
| 144 | 1 | **type** `private record Part(Held held, long dx, long dy, int x0, int y0, int x1, int y1)` | A district's tiles in a view: the district as read, and the tiles' columns and rows in it, first and last. |
| 157 | 21 | `boolean set(MapBuildings.Lit next)` | Lights a set, or none (null): true when what is lit moved. |
| 179 | 1 | `MapBuildings.Lit lit()` |  |
| 182 | 5 | `boolean mark(CityMap.Standing s)` | The building outlined in white, or none: true when it moved. |
| 188 | 1 | `CityMap.Standing marked()` |  |
| 190 | 1 | `List<CityMap.Standing> outlined()` |  |
| 191 | 1 | `int tilesTinted()` |  |
| 192 | 1 | `int districtsTinted()` |  |
| 193 | 1 | `boolean dimmed()` |  |
| 195 | 8 | `private void forget()` |  |
| 205 | 16 | `void draw(GraphicsContext gc, MapFrame f, CityMap shown)` | The lit set and the marked building over the plane's picture, in the frame's scale. |
| 222 | 8 | `private void drawSet(GraphicsContext gc, MapFrame f, CityMap shown)` |  |
| 232 | 20 | `private void drawDistricts(GraphicsContext gc, MapFrame f)` | At the far nodes: the districts that hold any, tinted in the owner's colour most of theirs has. |
| 254 | 24 | `private List<Row> rows()` | The districts that hold any in rows: by what each counts, and where it counts none - the later sites of a works counted by the first one's district - by the sites worked. |
| 280 | 63 | `private void drawBuildings(GraphicsContext gc, MapFrame f)` | Nearer: each lit building outlined, or past MOST_BOXES of them the tiles they stand on tinted. |
| 344 | 3 | `private static void reach(Loose some, long x0, long y0, long x1, long y1, List<Reach> out)` |  |
| 349 | 7 | `private int litOn(Held h, int tile)` | How many of a tile's buildings are lit, counted the first time a plan of its district is asked. |
| 358 | 10 | `private List<CityMap.Standing> madeOn(Held h, int tile)` | Those buildings, made the first time they are outlined. |
| 370 | 1 | `private static long tile(double plot)` | The tile a plot's line is in. |
| 373 | 1 | `private static long district(double plot)` | The district a plot's line is in. |
| 375 | 3 | `private static boolean within(CityMap.Standing s, double x0, double y0, double x1, double y1)` |  |
| 380 | 19 | `private void tintTiles(GraphicsContext gc, MapFrame f, List<Part> parts, List<Reach> loose)` | The tiles in view that hold any, off their counts: a business's where one of theirs is, the city's where all are. |
| 400 | 1 | `private static long key(long tx, long ty)` |  |
| 402 | 1 | `private Color colour(CityMap.Standing s)` |  |
| 405 | 3 | `private Color tint(boolean citys)` | The colour a lit building, tile or district is drawn in: the set's own tone when the page gave it one (UX22), else the city's or the businesses'. |
| 410 | 12 | `static double[] screenBox(MapFrame f, CityMap.Standing s)` | A building's box on the screen, LEAST_PX across at least, or null when none of it is in view. |
| 423 | 10 | `private static void outline(GraphicsContext gc, MapFrame f, CityMap.Standing s, Color colour, double fill, double width)` |  |

