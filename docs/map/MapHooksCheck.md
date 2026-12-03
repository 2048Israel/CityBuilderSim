# MapHooksCheck.java - 2,287 lines · 61 methods · 25 constants · harnesses

`ham/citybuildersim/MapHooksCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page
> that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT STANDS WHERE, ui/MapLit,
> ui/MapCards).
> 
> WHY (UX5, 2026-11-30). UX1's mockups 2, 5 and 9 make the map the pages' ground, so it has to say what stands on it: whose a
> building is, what it does and costs, and where the buildings a page is about are. A card that names the wrong owner, a figure
> worked out in the screen, or an outline on a building that is not of the set says something false of the city in front of the
> player's eyes, and no other harness reads the map against the model.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. WHOSE. Every kind of the catalog is the city's, a sector's or the bank's, by the model's own ownership: a school and a
>      police station the city's, the Strategic Reserve and a sea terminal the city's though a market page builds them, a
>      fabrication shop Manufacturing's, a house the landlords', a bank branch the bank's.
> 
>   2. THE CARD'S FIGURES ARE THE MODEL'S. For every kind: what it does is BuildCard's of one that stands, its posts the
>      template's, its cost BuildCard.runningCost() where its employer offers every post, its counts the building manager's;
>      and a sector's kinds' filled posts add up to the sector's workers.
> 
>   3. WHAT STANDS WHERE IS WHAT THE MAP PAINTS, plot for plot, on a coast with every kind the map can place: every plot the
>      painter gives a building lies in a box of that kind, every box holds a plot of it, and asking for one kind finds no other.
> 
>   4. A CLICK OPENS THE CARD, in the real window, for every kind the city's map draws: its kind, its owner, its figure, its
>      staff and its cost as the getters have them, beside the building and inside the view, the building outlined.
> 
>   5. THE CARD CLOSES on Esc (which opens no menu), on its ×, on a click on no building, with the land office's tools, when
>      its building is pulled down, and with another city; another building's click replaces it; a month keeps it, sets its
>      figures and keeps the view; its link opens its page.
> 
>   6. A SET LIT IS LIT AND NOTHING ELSE. The buildings outlined are every one of the set in view and no other, and the canvas
>      differs from the same view unlit inside their outlines alone; far out, the districts that hold any are tinted; put out,
>      the picture is the one before.
> 
>   7. A PAGE LIGHTS ITS BUILDINGS. A business's books in the panel light its works while the page is up; laid wide, "On the
>      map" brings the map forward with them lit and a legend that leads back; a system's page, the infrastructure's and Build's
>      order light theirs; a page about no building lights nothing and has no such button; Esc puts a set lit by hand out.
> 
>   8. A NEED LIGHTS THE KINDS THAT ANSWER IT, and no district is tinted by it (the model has no need's figure by district).
> 
>   9. THE KEY FOLDS TO ITS DOOR by the zoom, from its own head too.
> 
>  10. ANOTHER CITY FORGETS what was open and lit, and every figure, flag and word of the map and the parts over it (NGR1).
> 
>  11. A GROWN CITY COSTS WHAT IS IN VIEW (REV-UX5): past the most outlined no building is made, a frame drawn again reads no box,
>      a change elsewhere reads none but indexes the yards and the shore's works again once, and a pointer reads its own tile; and
>      so for what stands in no plan, hundreds of mines and wells on their sites, the shore's works and the railway's yard, each
>      counted once however many tiles it reaches over.
> 
>  12. A SITTING ON THE PLAIN GROUND REPLAYS TO THE SAME BUILDINGS (REV-UX5): its view is logged with the click, Follow puts it on,
>      and the cards open in their turn, a month loaded or not; after a turn of the wheel, a drag and a key held too, which a replay
>      eases in, each click is in the view it was made in, to the last digit, and opens its building with no card logged;
>      a Follow joined again mid-month has the log's card.
> 
>  13. THE GLOBE HIDES THE CARD, whose building it does not draw, and the plane shows it again (REV-UX5).
> 
>  14. A KIND IS PLACED ON THE MAP (UX7): the button on Build's card starts it, the page in the panel and the map where its buildings
>      are drawn one by one, every one of the kind lit; its tag says "fits" on the city's bare dry ground, and why not on a building,
>      on water, past the city's ground and too far out, in the Build button's words where the order is held, and that the map picks
>      where a road stands; a click where it fits orders one, and none where it does not, nor opens a card; another kind's tile goes
>      on with that kind; Esc, another category, another page and another city stop it, and from the bare ground it goes on there.
> ... (14 more lines in the source)

**Uses:** [CityMap](CityMap.md) (157), [World](World.md) (108), [MapBench](MapBench.md) (100), [MapBuildings](MapBuildings.md) (53), [BuildingsTemplate](BuildingsTemplate.md) (34), [Game](Game.md) (24), [InputLog](InputLog.md) (24), [BuildingVisual](BuildingVisual.md) (20), [BuildCard](BuildCard.md) (17), [PlaceBench](PlaceBench.md) (16), [Founding](Founding.md) (15), [MapCheck](MapCheck.md) (14), [FollowBench](FollowBench.md) (13), [CityNeeds](CityNeeds.md) (11), [TilePainter](TilePainter.md) (8), [GameFiles](GameFiles.md) (6), [GamePrefs](GamePrefs.md) (6), [Recording](Recording.md) (6), [Sectors](Sectors.md) (5), [FrameBench](FrameBench.md) (4), [NewGameCheck](NewGameCheck.md) (4), [JobType](JobType.md) (4), [BuildingCatalog](BuildingCatalog.md) (4), [MapFrame](MapFrame.md) (4), [CityLand](CityLand.md) (4), [EarthSite](EarthSite.md) (4), [LongPlaytest](LongPlaytest.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildAdvice](BuildAdvice.md) (3), [LandMap](LandMap.md) (2)... and 15 more

**Used by (1):** [MapCheck](MapCheck.md)

## Sections

| line | section |
|---:|---|
| 307 | · 1 and 2: the model |
| 435 | · 3: the map against the painter |
| 535 | · 4 and 5: the card in the window |
| 697 | · 6: a set lit |
| 808 | · 7: what a page lights |
| 888 | · 14: a kind is placed on the map (UX7) |
| 1250 | · 14 in a replay |
| 1270 | · 8 and 9 |
| 1322 | · 11: a grown city |
| 1685 | · 12: a sitting recorded and followed |
| 1872 | · 13: the globe |
| 1966 | · 15: a tile in view is counted whole (EDL1) |
| 2080 | · 16: what stands on the sea (EDL1) |
| 2187 | · 17: the globe's view is held too (EDL1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 111 | `MapHooksCheck.GROUND` | `2 * World.DISTRICT, GROUND_FROM = World.DISTRICT` | The ground bought for the town's kinds: a square of twice GROUND plots a side, from GROUND_FROM plots east of its middle. |
| 114 | `MapHooksCheck.OUTLINE_PX` | `4` | How far past a lit building's box its outline may draw, in pixels: the stroke, and a pixel's blending. |
| 117 | `MapHooksCheck.MIDDLE` | `2, FAR = 0.02` | The middle view's scale, at L1 (a window this wide has no L2: it holds too many tiles), and the far one's, in pixels a plot. |
| 120 | `MapHooksCheck.LAID_OFF` | `0.437` | The share of their posts the builders offer in section 2's layoffs: of hardly any kind's posts a whole number. |
| 123 | `MapHooksCheck.GROWN_VIEW` | `1.5, GROWN_NEAR = 16` | Section 11's wide view, at L1 on its sheet, and its near one, with fewer than the most outlined in it, in pixels a plot. |
| 126 | `MapHooksCheck.GROWN_SIDE` | `5, GROWN_EACH = 1_200, POINTED = 400` | Section 11's city: the districts a side, the buildings of each small kind it is given, and how many of its buildings the pointer is put on. |
| 129 | `MapHooksCheck.SITED_MOST` | `24, SITED_SIDE = 8` | The most works of a kind that takes several sites that section 11 stands on its ground, and that ground's districts a side. |
| 132 | `MapHooksCheck.EDGE_SIDE` | `14` | The coast section 15 works every site of, in districts a side: enough that a site reaches over each side of its district. |
| 135 | `MapHooksCheck.MINED_SIDE` | `8, MINED_LEAST = 300, MINED_IN_VIEW = 100` | The coast section 11 works every site of: the districts a side, the least sites and the least boxes in its view. |
| 138 | `MapHooksCheck.STEP_MS` | `900` | Before a step of section 12's sitting (ms), so that the log's events and the copy's frames are apart. |
| 141 | `MapHooksCheck.HELD_MS` | `120` | How long section 12 holds a key (ms). |
| 144 | `MapHooksCheck.WRITTEN_MS` | `60_000` | How long section 12 waits for the recording's months to be written (ms). |
| 147 | `MapHooksCheck.PLACE_NEAR` | `8, PLACE_FAR = 1.5` | Section 14's scales, its buildings drawn one by one and not (pixels a plot), and how far out of the city it looks for water (plots). |
| 148 | `MapHooksCheck.WATER_OUT` | `4_000` |  |
| 151 | `MapHooksCheck.EARTH_SPOT` | `"Medellin"` | The place on Earth section 13's city is founded at. |
| 154 | `MapHooksCheck.STEEP_OUT` | `1_000` | How far from its centre the Earth city's steep ground is looked for (plots). |
| 157 | `MapHooksCheck.STILL_FRAMES` | `5, MONTHS_MOVED = 3, MONTHS_BUILT = 6, HOMES_BUILT = 40` | Frames drawn with nothing moved, the most months waited for a map whose plots have moved, and the houses opened in each for one whose tile has. |
| 160 | `MapHooksCheck.TAG_SHARE` | `0.9` | The share of the tag's middle that is another colour than the map's under it: its ground is all but opaque. |
| 163 | `MapHooksCheck.EDGE_IN` | `20` | How far into the tile the view of section 15 begins or ends, in plots: past where a site's own district was looked for, and past the site. |
| 166 | `MapHooksCheck.PLAN_PASSES` | `6` | How many times section 15 asks a view's plans: one waits for its neighbours'. |
| 169 | `MapHooksCheck.EDGE_SITES` | `12` | The most sites section 15 puts a view beside on each of its sides. |
| 172 | `MapHooksCheck.PAINTED_LEAST` | `150, CLICKED_LEAST = 100` | The least kinds the coast's map has to paint for section 3, and the young town's ground has to hold for section 4. |
| 175 | `MapHooksCheck.IDLE_MS` | `8000` | How long the map is given to stop drawing before its picture is taken (ms). |
| 1134 | `MapHooksCheck.TAG_BY` | `25` | The most between a pointer and its tag (px). |
| 1180 | `MapHooksCheck.OFF_MIDDLE` | `2.3` | How far off a building's middle the pointer is put (px). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 100 | `static int fails` |  |
| 101 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 98 | 2190 | **type** `public class MapHooksCheck` | The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT S... |
| 103 | 1 | `static void check(String label, boolean ok)` |  |
| 105 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 177 | 15 | `public static void main(String[] args) throws Exception` |  |
| 194 | 1 | **type** `interface Act<T>` | Run with the game's own lines to the console kept out of the check's. |
| 194 | 1 | `T run() throws Exception` _(in MapHooksCheck.Act)_ |  |
| 196 | 9 | `static<T> T quiet(Act<T> a) throws Exception` |  |
| 206 | 4 | `static BuildingsTemplate kind(Game g, String name)` |  |
| 211 | 62 | `static void run() throws Exception` |  |
| 275 | 31 | `static List<String> keeps(MapBench b, Set<String> names) throws Exception` | What the map and the parts over it keep of a city (NewGameCheck 19's question, in a window shown): each number, flag, word and choice set to what it is not, another city opened as Found and Load open one, and what is ... |

### 1 and 2: the model (lines 307-434)

| line | len | member | says |
|---:|---:|---|---|
| 309 | 25 | `static void whose(Game g)` |  |
| 335 | 65 | `static void figures(Game g)` |  |
| 402 | 32 | `static void layoffs(Game g)` | The builders laid off to a share that is no whole number of most kinds' posts: the cards add up to the books all the same (REV-UX5 3). |

### 3: the map against the painter (lines 435-534)

| line | len | member | says |
|---:|---:|---|---|
| 437 | 97 | `static void whatStandsWhere()` |  |

### 4 and 5: the card in the window (lines 535-696)

| line | len | member | says |
|---:|---:|---|---|
| 537 | 3 | `static boolean inside(double[] inner, double[] view)` |  |
| 542 | 3 | `static boolean clear(double[] card, double[] b)` | Whether a card's box {x, y, w, h} and a building's {left, top, right, bottom} have no point in common. |
| 547 | 8 | `static List<CityMap.Standing> oneOfEach(Game g, MapBench b) throws Exception` | One building of each kind the city's map draws. |
| 556 | 1 | `static BuildingsTemplate template(Game g, int type)` |  |
| 558 | 46 | `static void clicks(Game g, MapBench b) throws Exception` |  |
| 606 | 13 | `static boolean openOn(Game g, MapBench b, String name) throws Exception` | The card of a kind opened by a click; whether it opened. |
| 620 | 76 | `static void closes(Game g, MapBench b) throws Exception` |  |

### 6: a set lit (lines 697-807)

| line | len | member | says |
|---:|---:|---|---|
| 699 | 4 | `static boolean of(MapBuildings.Lit set, List<CityMap.Standing> seen)` |  |
| 705 | 5 | `static Set<CityMap.Standing> inView(MapBench b, MapBuildings.Lit set) throws Exception` | The buildings of a set whose boxes are in the view. |
| 712 | 15 | `static CityMap.Standing carried(Game g, MapBench b) throws Exception` | A building in the plan of a district that counts none of its kind, or null. |
| 728 | 79 | `static void lit(Game g, MapBench b) throws Exception` |  |

### 7: what a page lights (lines 808-887)

| line | len | member | says |
|---:|---:|---|---|
| 810 | 77 | `static void pages(Game g, MapBench b) throws Exception` |  |

### 14: a kind is placed on the map (UX7) (lines 888-1249)

| line | len | member | says |
|---:|---:|---|---|
| 891 | 10 | `static long[] water(CityLand land)` | The nearest wet plot to the city's centre on a ring of the points of a square, or null. |
| 903 | 4 | `static void look(PlaceBench b, long x, long y, double scale) throws Exception` | The view put so that a plot is at the middle of what the panel leaves in sight, and painted. |
| 908 | 1 | `static long onSite(Game g, BuildingsTemplate t)` |  |
| 910 | 135 | `static void placing(Game g, MapBench m) throws Exception` |  |
| 1047 | 26 | `static void overTheGround(Game g, PlaceBench b, BuildingsTemplate t, long cx, long cy) throws Exception` | What an order given on the bare ground leaves as it was: the ticket, a set lit by hand, the page Build was left on; and the tag clear of the ticket. |
| 1075 | 35 | `static void ghost(PlaceBench b, BuildingsTemplate t, double[] on, double[] bare) throws Exception` | 14.5: the ghost on the map's own picture. |
| 1112 | 20 | `static void tagRoom()` | Where its tag stands, by its numbers: beside Build's page, by the needs, and round the ticket, which stands at the foot with ground at its left and right. |
| 1137 | 22 | `static void tagStands(PlaceBench b, String label, double[] room, double[]...points) throws Exception` | The tag with the pointer at each point: nothing of it outside the map's room. |
| 1161 | 7 | `static int edge(int[][] picture, double[] box, boolean fits)` | Pixels of the edge's colour along a box's left side, its outermost kept clear of the tag, which stands right of the pointer. |
| 1170 | 8 | `static double changed(int[][] a, int[][] b, double[] box)` | The share of a box's pixels that two pictures differ in. |
| 1183 | 66 | `static void kept(Game g, PlaceBench b) throws Exception` | 14.6: what it read of the plots under it is kept while they are as it read them, and read again when they are not. |

### 14 in a replay (lines 1250-1269)

| line | len | member | says |
|---:|---:|---|---|
| 1252 | 17 | `static void inAReplay(Game g, MapBench m, Path folder) throws Exception` |  |

### 8 and 9 (lines 1270-1321)

| line | len | member | says |
|---:|---:|---|---|
| 1272 | 35 | `static void needs(Game g, MapBench b) throws Exception` |  |
| 1308 | 13 | `static void key(MapBench b) throws Exception` |  |

### 11: a grown city (lines 1322-1684)

| line | len | member | says |
|---:|---:|---|---|
| 1325 | 7 | `static MapBuildings.Lit every(List<BuildingsTemplate> catalog, long[] counts)` | A set of every kind a map counts, as a page's would be. |
| 1334 | 4 | `static long[] read(CityMap m, long[] before)` | What was read since: {boxes, buildings made, times the yards and the shore's works were indexed, times sites were}. |
| 1340 | 3 | `static CityMap.Standing tileOf(CityMap.Standing s)` | The tile a box's first plot is on, as a box of plots. |
| 1344 | 122 | `static void grown() throws Exception` |  |
| 1468 | 4 | `static long[] tilesOf(double[] v)` | The tiles a view's plots {left, top, right, bottom} lie on: {first column, first row, last column, last row}. |
| 1474 | 4 | `static boolean onTiles(CityMap.Standing s, long[] t)` | Whether a box reaches over any tile of these. |
| 1479 | 1 | `static boolean inView(CityMap.Standing s, double[] v)` |  |
| 1482 | 168 | `static void inNoPlan(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception` | What stands in no plan - mines and wells on their sites, the shore's works, the railway's yard - is counted by the tile too, and made only to be outlined (REV-UX5 2). |
| 1652 | 32 | `static void laterSites(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception` | Far out, every district with a site of a works that stands on several, not its first one's alone (REV-UX5 7). |

### 12: a sitting recorded and followed (lines 1685-1871)

| line | len | member | says |
|---:|---:|---|---|
| 1688 | 159 | `static Path followed(Game g, MapBench b) throws Exception` | Its recording's folder, or null. |
| 1848 | 1 | `static List<Double> asList(double[] v)` |  |
| 1851 | 1 | `static Path without(Path folder, List<InputLog.Event> log, Set<InputLog.Kind> kinds) throws Exception` | A copy of a recording whose log has none of the kinds. |
| 1854 | 17 | `static Path without(Path folder, List<InputLog.Event> log, java.util.function.Predicate<InputLog.Event> left) throws Exception` | A copy of a recording whose log has none of the events left out. |

### 13: the globe (lines 1872-1965)

| line | len | member | says |
|---:|---:|---|---|
| 1874 | 26 | `static void onTheGlobe() throws Exception` |  |
| 1902 | 48 | `static void placedOnEarth(Game g, MapBench m) throws Exception` | 14's on Earth: steep ground is no place for a building, and on the globe, where no ghost is drawn, no click orders. |
| 1952 | 13 | `static long[] steep(CityLand land)` | A plot of steep dry ground, with another beside it, near a city's centre; null for none. |

### 15: a tile in view is counted whole (EDL1) (lines 1966-2079)

| line | len | member | says |
|---:|---:|---|---|
| 1969 | 16 | `static boolean planned(CityMap m, double[] v)` | Whether the plans of a view's districts and of those about it are drawn, drawing them: a map keeps CityMap.PLANS_KEPT of them, fewer than section 15's coast has. |
| 1987 | 15 | `static CityMap worked(BuildingVisual.Type[] types) throws Exception` | A coast with every site of its ground worked and nothing else. |
| 2003 | 76 | `static void pastTheEdge() throws Exception` |  |

### 16: what stands on the sea (EDL1) (lines 2080-2186)

| line | len | member | says |
|---:|---:|---|---|
| 2083 | 1 | `static long plotOf(long x, long y)` | A plot as a jacket's wells are kept. |
| 2085 | 101 | `static void atSea() throws Exception` |  |

### 17: the globe's view is held too (EDL1) (lines 2187-2287)

| line | len | member | says |
|---:|---:|---|---|
| 2189 | 92 | `static void heldOnTheGlobe() throws Exception` |  |
| 2282 | 5 | `static List<Double> listed(double[] v)` |  |

