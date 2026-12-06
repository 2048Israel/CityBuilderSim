# MapHooksCheck.java - 2,214 lines · 57 methods · 22 constants · harnesses

`ham/citybuildersim/MapHooksCheck.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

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
>  13. THE GLOBE HIDES THE CARD, whose building it does not draw, and the plane shows it again (REV-UX5); and (UXM1) a notch
>      inside the handoff, where the globe's picture is laid over the plane, the traffic lens's streets are laid after it, over it.
> 
>  14. NOTHING IS PLACED ON THE MAP, AND LAND IS STILL BOUGHT FROM IT (UX18; UX7's placing, which this section proved until then,
>      is gone: Jerus, 2026-12-02, "get rid of it and remove the option to place it on the map"). Build's card has one way to order,
>      its Build, which says the order in the page's own words (BuildScreen.orderPress()) and no plot to tell it from; no button on
>      the page places on the map; a click on the plain ground's bare plots beside it orders nothing and opens no card. With the land
> ... (28 more lines in the source)

**Uses:** [CityMap](CityMap.md) (155), [MapBench](MapBench.md) (126), [World](World.md) (96), [MapBuildings](MapBuildings.md) (62), [BuildingsTemplate](BuildingsTemplate.md) (30), [Game](Game.md) (25), [InputLog](InputLog.md) (24), [BuildingVisual](BuildingVisual.md) (20), [MapCheck](MapCheck.md) (14), [DistrictPicture](DistrictPicture.md) (11), [CityNeeds](CityNeeds.md) (11), [BuildCard](BuildCard.md) (10), [Founding](Founding.md) (10), [TilePainter](TilePainter.md) (8), [GameFiles](GameFiles.md) (6), [GamePrefs](GamePrefs.md) (6), [SectorsView](SectorsView.md) (6), [FollowBench](FollowBench.md) (5), [LandMap](LandMap.md) (5), [Sectors](Sectors.md) (5), [Recording](Recording.md) (5), [FrameBench](FrameBench.md) (4), [BuildingManager](BuildingManager.md) (4), [NewGameCheck](NewGameCheck.md) (4), [JobType](JobType.md) (4), [BuildingCatalog](BuildingCatalog.md) (4), [MapFrame](MapFrame.md) (4), [EarthSite](EarthSite.md) (4), [LongPlaytest](LongPlaytest.md) (3), [Sector](Sector.md) (3)... and 17 more

**Used by (1):** [MapCheck](MapCheck.md)

## Sections

| line | section |
|---:|---|
| 322 | · 1 and 2: the model |
| 450 | · 3: the map against the painter |
| 550 | · 4 and 5: the card in the window |
| 712 | · 6: a set lit |
| 823 | · 7: what a page lights |
| 903 | · 14: nothing is placed on the map, and land is still bought from it (UX18) |
| 974 | · 18 to 21: a row under the pointer, the traffic lens and The chain's call-outs (UXM1) |
| 1248 | · 8 and 9 |
| 1300 | · 11: a grown city |
| 1663 | · 12: a sitting recorded and followed |
| 1850 | · 13: the globe |
| 1893 | · 15: a tile in view is counted whole (EDL1) |
| 2007 | · 16: what stands on the sea (EDL1) |
| 2114 | · 17: the globe's view is held too (EDL1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 124 | `MapHooksCheck.GROUND` | `2 * World.DISTRICT, GROUND_FROM = World.DISTRICT` | The ground bought for the town's kinds: a square of twice GROUND plots a side, from GROUND_FROM plots east of its middle. |
| 127 | `MapHooksCheck.OUTLINE_PX` | `4` | How far past a lit building's box its outline may draw, in pixels: the stroke, and a pixel's blending. |
| 130 | `MapHooksCheck.MIDDLE` | `2, FAR = 0.02` | The middle view's scale, at L1 (a window this wide has no L2: it holds too many tiles), and the far one's, in pixels a plot. |
| 133 | `MapHooksCheck.LAID_OFF` | `0.437` | The share of their posts the builders offer in section 2's layoffs: of hardly any kind's posts a whole number. |
| 136 | `MapHooksCheck.GROWN_VIEW` | `1.5, GROWN_NEAR = 16` | Section 11's wide view, at L1 on its sheet, and its near one, with fewer than the most outlined in it, in pixels a plot. |
| 139 | `MapHooksCheck.GROWN_SIDE` | `5, GROWN_EACH = 1_200, POINTED = 400` | Section 11's city: the districts a side, the buildings of each small kind it is given, and how many of its buildings the pointer is put on. |
| 142 | `MapHooksCheck.SITED_MOST` | `24, SITED_SIDE = 8` | The most works of a kind that takes several sites that section 11 stands on its ground, and that ground's districts a side. |
| 145 | `MapHooksCheck.EDGE_SIDE` | `14` | The coast section 15 works every site of, in districts a side: enough that a site reaches over each side of its district. |
| 148 | `MapHooksCheck.MINED_SIDE` | `8, MINED_LEAST = 300, MINED_IN_VIEW = 100` | The coast section 11 works every site of: the districts a side, the least sites and the least boxes in its view. |
| 151 | `MapHooksCheck.STEP_MS` | `900` | Before a step of section 12's sitting (ms), so that the log's events and the copy's frames are apart. |
| 154 | `MapHooksCheck.HELD_MS` | `120` | How long section 12 holds a key (ms). |
| 157 | `MapHooksCheck.WRITTEN_MS` | `60_000` | How long section 12 waits for the recording's months to be written (ms). |
| 160 | `MapHooksCheck.BUY_SCALE` | `1.5` | Section 14's scale on the land office's map (pixels a plot): an offer's ground drawn and picked there. |
| 163 | `MapHooksCheck.EARTH_SPOT` | `"Medellin"` | The place on Earth section 13's city is founded at. |
| 166 | `MapHooksCheck.SWAP_DEPTH` | `0.1` | How far inside the handoff section 13 looks at the traffic lens, in notches of the wheel: 0.1, where the globe's picture is laid over the plane at 90% (GlobeFrame.crossfade()). |
| 169 | `MapHooksCheck.PAVED_AT` | `96, HIGHWAY_AT = 200` | Where section 20's far picture has its paved band across (its band down at half of it) and its highway's, in plots: 96 and 200, on whole pixels of DistrictPicture.PLOTS_A_PIXEL. |
| 172 | `MapHooksCheck.STILL_FRAMES` | `5, MONTHS_MOVED = 3, MONTHS_BUILT = 6, HOMES_BUILT = 40` | Frames drawn with nothing moved, the most months waited for a map whose plots have moved, and the houses opened in each for one whose tile has. |
| 175 | `MapHooksCheck.EDGE_IN` | `20` | How far into the tile the view of section 15 begins or ends, in plots: past where a site's own district was looked for, and past the site. |
| 178 | `MapHooksCheck.PLAN_PASSES` | `6` | How many times section 15 asks a view's plans: one waits for its neighbours'. |
| 181 | `MapHooksCheck.EDGE_SITES` | `12` | The most sites section 15 puts a view beside on each of its sides. |
| 184 | `MapHooksCheck.PAINTED_LEAST` | `150, CLICKED_LEAST = 100` | The least kinds the coast's map has to paint for section 3, and the young town's ground has to hold for section 4. |
| 187 | `MapHooksCheck.IDLE_MS` | `8000` | How long the map is given to stop drawing before its picture is taken (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 113 | `static int fails` |  |
| 114 | `static PrintStream out` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 111 | 2104 | **type** `public class MapHooksCheck` | The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page that lights its buildings lights those and nothing else (UX5: MapBuildings, CityMap's WHAT S... |
| 116 | 1 | `static void check(String label, boolean ok)` |  |
| 118 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 189 | 15 | `public static void main(String[] args) throws Exception` |  |
| 206 | 1 | **type** `interface Act<T>` | Run with the game's own lines to the console kept out of the check's. |
| 206 | 1 | `T run() throws Exception` _(in MapHooksCheck.Act)_ |  |
| 208 | 9 | `static<T> T quiet(Act<T> a) throws Exception` |  |
| 218 | 4 | `static BuildingsTemplate kind(Game g, String name)` |  |
| 223 | 65 | `static void run() throws Exception` |  |
| 290 | 31 | `static List<String> keeps(MapBench b, Set<String> names) throws Exception` | What the map and the parts over it keep of a city (NewGameCheck 19's question, in a window shown): each number, flag, word and choice set to what it is not, another city opened as Found and Load open one, and what is ... |

### 1 and 2: the model (lines 322-449)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 25 | `static void whose(Game g)` |  |
| 350 | 65 | `static void figures(Game g)` |  |
| 417 | 32 | `static void layoffs(Game g)` | The builders laid off to a share that is no whole number of most kinds' posts: the cards add up to the books all the same (REV-UX5 3). |

### 3: the map against the painter (lines 450-549)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 97 | `static void whatStandsWhere()` |  |

### 4 and 5: the card in the window (lines 550-711)

| line | len | member | says |
|---:|---:|---|---|
| 552 | 3 | `static boolean inside(double[] inner, double[] view)` |  |
| 557 | 3 | `static boolean clear(double[] card, double[] b)` | Whether a card's box {x, y, w, h} and a building's {left, top, right, bottom} have no point in common. |
| 562 | 8 | `static List<CityMap.Standing> oneOfEach(Game g, MapBench b) throws Exception` | One building of each kind the city's map draws. |
| 571 | 1 | `static BuildingsTemplate template(Game g, int type)` |  |
| 573 | 46 | `static void clicks(Game g, MapBench b) throws Exception` |  |
| 621 | 13 | `static boolean openOn(Game g, MapBench b, String name) throws Exception` | The card of a kind opened by a click; whether it opened. |
| 635 | 76 | `static void closes(Game g, MapBench b) throws Exception` |  |

### 6: a set lit (lines 712-822)

| line | len | member | says |
|---:|---:|---|---|
| 714 | 4 | `static boolean of(MapBuildings.Lit set, List<CityMap.Standing> seen)` |  |
| 720 | 5 | `static Set<CityMap.Standing> inView(MapBench b, MapBuildings.Lit set) throws Exception` | The buildings of a set whose boxes are in the view. |
| 727 | 15 | `static CityMap.Standing carried(Game g, MapBench b) throws Exception` | A building in the plan of a district that counts none of its kind, or null. |
| 743 | 79 | `static void lit(Game g, MapBench b) throws Exception` |  |

### 7: what a page lights (lines 823-902)

| line | len | member | says |
|---:|---:|---|---|
| 825 | 77 | `static void pages(Game g, MapBench b) throws Exception` |  |

### 14: nothing is placed on the map, and land is still bought from it (UX18) (lines 903-973)

| line | len | member | says |
|---:|---:|---|---|
| 906 | 6 | `static long onSite(Game g)` | Every building on site, the city's and the market's: what an order adds to. |
| 914 | 11 | `static long[] offerPlot(Game g, LandParcel p)` | A plot of an offer's free ground, as the map's click picks it (LandMap.pick(), from the city's records alone); null where none is found. |
| 926 | 47 | `static void buyingStays(Game g, MapBench b) throws Exception` |  |

### 18 to 21: a row under the pointer, the traffic lens and The chain's call-outs (UXM1) (lines 974-1247)

| line | len | member | says |
|---:|---:|---|---|
| 977 | 45 | `static void listRows(Game g, MapBench b) throws Exception` |  |
| 1024 | 8 | `static MapBench.Row rowOf(MapBench b, String id, String word) throws Exception` | A row on show with this id and these words, scrolled into the page's view; null where there is none. |
| 1033 | 25 | `static void monthRows(Game g, MapBench b) throws Exception` |  |
| 1059 | 76 | `static void trafficLens(Game g, MapBench b) throws Exception` |  |
| 1136 | 101 | `static void callouts(Game g, MapBench b) throws Exception` |  |
| 1239 | 3 | `static boolean within(double[] box, double[] room)` | Whether a box {x, y, w, h} lies inside {left, top, right, bottom}. |
| 1244 | 3 | `static boolean meet(double[] a, double[] c)` | Whether two boxes {x, y, w, h} overlap. |

### 8 and 9 (lines 1248-1299)

| line | len | member | says |
|---:|---:|---|---|
| 1250 | 35 | `static void needs(Game g, MapBench b) throws Exception` |  |
| 1286 | 13 | `static void key(MapBench b) throws Exception` |  |

### 11: a grown city (lines 1300-1662)

| line | len | member | says |
|---:|---:|---|---|
| 1303 | 7 | `static MapBuildings.Lit every(List<BuildingsTemplate> catalog, long[] counts)` | A set of every kind a map counts, as a page's would be. |
| 1312 | 4 | `static long[] read(CityMap m, long[] before)` | What was read since: {boxes, buildings made, times the yards and the shore's works were indexed, times sites were}. |
| 1318 | 3 | `static CityMap.Standing tileOf(CityMap.Standing s)` | The tile a box's first plot is on, as a box of plots. |
| 1322 | 122 | `static void grown() throws Exception` |  |
| 1446 | 4 | `static long[] tilesOf(double[] v)` | The tiles a view's plots {left, top, right, bottom} lie on: {first column, first row, last column, last row}. |
| 1452 | 4 | `static boolean onTiles(CityMap.Standing s, long[] t)` | Whether a box reaches over any tile of these. |
| 1457 | 1 | `static boolean inView(CityMap.Standing s, double[] v)` |  |
| 1460 | 168 | `static void inNoPlan(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception` | What stands in no plan - mines and wells on their sites, the shore's works, the railway's yard - is counted by the tile too, and made only to be outlined (REV-UX5 2). |
| 1630 | 32 | `static void laterSites(List<BuildingsTemplate> catalog, BuildingVisual.Type[] types, World w) throws Exception` | Far out, every district with a site of a works that stands on several, not its first one's alone (REV-UX5 7). |

### 12: a sitting recorded and followed (lines 1663-1849)

| line | len | member | says |
|---:|---:|---|---|
| 1666 | 159 | `static Path followed(Game g, MapBench b) throws Exception` | Its recording's folder, or null. |
| 1826 | 1 | `static List<Double> asList(double[] v)` |  |
| 1829 | 1 | `static Path without(Path folder, List<InputLog.Event> log, Set<InputLog.Kind> kinds) throws Exception` | A copy of a recording whose log has none of the kinds. |
| 1832 | 17 | `static Path without(Path folder, List<InputLog.Event> log, java.util.function.Predicate<InputLog.Event> left) throws Exception` | A copy of a recording whose log has none of the events left out. |

### 13: the globe (lines 1850-1892)

| line | len | member | says |
|---:|---:|---|---|
| 1852 | 40 | `static void onTheGlobe() throws Exception` |  |

### 15: a tile in view is counted whole (EDL1) (lines 1893-2006)

| line | len | member | says |
|---:|---:|---|---|
| 1896 | 16 | `static boolean planned(CityMap m, double[] v)` | Whether the plans of a view's districts and of those about it are drawn, drawing them: a map keeps CityMap.PLANS_KEPT of them, fewer than section 15's coast has. |
| 1914 | 15 | `static CityMap worked(BuildingVisual.Type[] types) throws Exception` | A coast with every site of its ground worked and nothing else. |
| 1930 | 76 | `static void pastTheEdge() throws Exception` |  |

### 16: what stands on the sea (EDL1) (lines 2007-2113)

| line | len | member | says |
|---:|---:|---|---|
| 2010 | 1 | `static long plotOf(long x, long y)` | A plot as a jacket's wells are kept. |
| 2012 | 101 | `static void atSea() throws Exception` |  |

### 17: the globe's view is held too (EDL1) (lines 2114-2214)

| line | len | member | says |
|---:|---:|---|---|
| 2116 | 92 | `static void heldOnTheGlobe() throws Exception` |  |
| 2209 | 5 | `static List<Double> listed(double[] v)` |  |

