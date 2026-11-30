# MapBench.java - 554 lines · 72 methods · 10 constants · interface

`ham/citybuildersim/ui/MapBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the
> canvas clicked where it is drawn, and the card, the lit set and their words read as they stand.
> 
> <p>WHY BESIDE FrameBench. FrameBench presses the frame; this presses the map in it, on the same window ({@link #frame}).

**Uses:** [CityMap](CityMap.md) (30), [MapBuildings](MapBuildings.md) (11), [Game](Game.md) (10), [UserInterface](UserInterface.md) (7), [Sector](Sector.md) (7), [MapFrame](MapFrame.md) (6), [PagePictures](PagePictures.md) (6), [MapLit](MapLit.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [MapCards](MapCards.md) (3), [Frame](Frame.md) (3), [BuildCard](BuildCard.md) (3), [MapView](MapView.md) (3), [SectorScreen](SectorScreen.md) (3), [FrameBench](FrameBench.md) (2), [Money](Money.md) (2), [FollowBench](FollowBench.md) (2), [TilePainter](TilePainter.md) (2), [World](World.md) (2), [CameraPath](CameraPath.md) (1), [CityNeeds](CityNeeds.md) (1), [InputLog](InputLog.md) (1), [BuildingVisual](BuildingVisual.md) (1), [Sectors](Sectors.md) (1)

**Used by (2):** [MapHooksCheck](MapHooksCheck.md), [PagePictures](PagePictures.md)

## Sections

| line | section |
|---:|---|
| 73 | · the dials and the words a check asserts against |
| 104 | · the map |
| 257 | · the card |
| 312 | · the lit set |
| 361 | · a sitting recorded and followed (REV-UX5 1) |
| 404 | · a set lit on a map with no window (REV-UX5 2) |
| 444 | · the pictures (PagePictures) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `MapBench.NEAR` | `8` | The scale the buildings are clicked at, and the card's picture (px a plot): near, with the buildings one by one. |
| 46 | `MapBench.MIDDLE` | `5` | The scale a business's works are pictured at (px a plot): the middle view. |
| 52 | `MapBench.WORK_WAIT_MS` | `180_000` | How long the map's worker is waited for (ms), PagePictures' own: 8 s was not enough on a full PC, the worker being at the lowest priority (2026-11-30, MapHooksCheck red on "the map's plans are not drawn"). |
| 55 | `MapBench.STILL_LOOKS` | `25` | How many looks in a row (LOOK_MS apart) find the worker idle and no frame drawn before a building the map does not say is given up. |
| 58 | `MapBench.LOOK_MS` | `40` | Between two looks at the map while it is waited for (ms). |
| 61 | `MapBench.SETTLE_MS` | `120` | A press's frames and layout (ms). |
| 107 | `MapBench.PLAN_PASSES` | `6` | How many times the districts are walked for a map's plans: a plan waits for its neighbours' and a band's packing for its plans. |
| 252 | `MapBench.GLOBE_KM_PX` | `12` | Far enough out that the globe's own picture is drawn, in km a pixel. |
| 399 | `MapBench.FOLLOW_LOOK_MS` | `8` | Between two looks at a sitting followed (ms): under the replay's frame. |
| 489 | `MapBench.PLAN_TRIES` | `600, PLAN_LOOK_MS = 50` | How many times a picture looks whether the map's plans are drawn, PLAN_LOOK_MS apart, before it goes without. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 63 | `public final FrameBench frame` |  |
| 64 | `private final Game g` |  |
| 65 | `private final UserInterface ui` |  |
| 408 | `private final MapLit lit` |  |
| 409 | `private final Canvas canvas` |  |
| 410 | `private final MapFrame f` |  |
| 411 | `private final CityMap map` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 515 | **type** `public final class MapBench` | The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the canvas clicked where it is drawn, and the card, the lit set and their words read as they stand. |
| 67 | 5 | `public MapBench(Game g) throws Exception` |  |

### the dials and the words a check asserts against (lines 73-103)

| line | len | member | says |
|---:|---:|---|---|
| 75 | 1 | `public static int legendRows()` |  |
| 76 | 1 | `public static double panelWidth()` |  |
| 77 | 1 | `public static String money(double v)` |  |
| 78 | 1 | `public static String people(double v)` |  |
| 79 | 1 | `public static String figure(BuildCard.Figures f)` |  |
| 80 | 1 | `public static String owner(MapBuildings.Card c)` |  |
| 82 | 1 | `private<T> T fx(Callable<T> c) throws Exception` |  |
| 84 | 4 | `private void act(Runnable r) throws Exception` |  |
| 89 | 12 | `private void settle() throws Exception` |  |
| 102 | 1 | `private MapView map()` |  |

### the map (lines 104-256)

| line | len | member | says |
|---:|---:|---|---|
| 110 | 14 | `public static boolean plan(CityMap m)` | A map's every plan drawn, where none is on a worker's hands: whether they all are. |
| 126 | 6 | `public static List<CityMap.Standing> standing(CityMap m, boolean[] wanted)` | Every building of the kinds wanted in the plans a map has drawn. |
| 134 | 9 | `public List<CityMap.Standing> all(boolean[] wanted) throws Exception` | Every building of the kinds wanted that the city's map draws. |
| 145 | 1 | `public void lookAt(double x, double y, double scale) throws Exception` | The view put on a plot at a scale. |
| 148 | 15 | `public double[] show(CityMap.Standing s, double scale) throws Exception` | The view put on a building, its tile waited for: the point of the canvas where the map says the building is, or null when it says it nowhere in its box. |
| 164 | 12 | `private double[] pointOn(CityMap.Standing s)` |  |
| 178 | 9 | `public double[] bareGround() throws Exception` | A point of the canvas in view where the map draws no building, or null. |
| 189 | 1 | `public CityMap.Standing buildingAt(double sx, double sy) throws Exception` | The building the map says is at a point of the canvas. |
| 192 | 10 | `public void click(double sx, double sy) throws Exception` | The canvas clicked at a point, as the mouse does: pressed and let go. |
| 204 | 4 | `public void lookAndClick(double x, double y, double scale, double sx, double sy) throws Exception` | The view put on a plot and the canvas clicked at a point before a frame is drawn: the click is in a view the log's poll has not seen. |
| 209 | 3 | `private static MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down)` |  |
| 213 | 5 | `private Canvas canvas()` |  |
| 220 | 9 | `public int[][] picture() throws Exception` | The canvas as drawn: {its width}, its pixels. |
| 231 | 6 | `public double[] view() throws Exception` | The view's centre and scale: {x, y, scale}; null on the globe. |
| 239 | 3 | `public double[] boxOf(CityMap.Standing s) throws Exception` | A building's box on the canvas, {left, top, right, bottom}, or null when it is off the view. |
| 244 | 6 | `public void toGlobe() throws Exception` | The globe brought over the plane, its far tier (the city on Earth); lookAt() comes back from it. |
| 255 | 1 | `public int level() throws Exception` | The level the view is drawn at (MapFrame.level()); -1 on the globe. |

### the card (lines 257-311)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 1 | `public CityMap.Standing opened() throws Exception` | The building whose card is open, or null. |
| 263 | 1 | `public CityMap.Standing marked() throws Exception` | The building outlined in white, or null. |
| 266 | 1 | `public double[] cardBox() throws Exception` | The card's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 269 | 1 | `public List<String> cardWords() throws Exception` | The card's words, in order. |
| 272 | 7 | `public String cardIcon() throws Exception` | The card's icon, as its outline's path. |
| 281 | 1 | `public double[] legendBox() throws Exception` | The lit legend's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 284 | 1 | `public List<String> legendWords() throws Exception` | The lit legend's words, in order. |
| 286 | 3 | `private static double[] placed(Region r)` |  |
| 290 | 6 | `private static List<String> words(Node box)` |  |
| 298 | 10 | `public void press(boolean legend, String words) throws Exception` | The card's, or the lit legend's, label that starts with these words clicked: "×", a link. |
| 310 | 1 | `public String doorOf(BuildingsTemplate t) throws Exception` | The link a kind's card has: its words. |

### the lit set (lines 312-360)

| line | len | member | says |
|---:|---:|---|---|
| 315 | 1 | `public MapBuildings.Lit lit() throws Exception` | What is lit, or null. |
| 318 | 1 | `public List<CityMap.Standing> outlined() throws Exception` | The buildings the last frame outlined... |
| 321 | 1 | `public int[] tinted() throws Exception` | ...and how many tiles and districts it tinted: {tiles, districts}. |
| 324 | 1 | `public void light(MapBuildings.Lit set) throws Exception` | A set lit on the ground by hand, as a page's "On the map" does. |
| 327 | 5 | `public boolean lightNeed(CityNeeds.Need need) throws Exception` | A need lit, as the sidebar's will be (UX4): whether any building answers it. |
| 334 | 1 | `public void putOut() throws Exception` | ...and put out. |
| 337 | 1 | `public MapBuildings.Lit pageSet() throws Exception` | What the page on show would light, or null. |
| 340 | 1 | `public void openBooks(Sector s) throws Exception` | A business's books opened on their first page. |
| 343 | 1 | `public void openInfrastructure(String page) throws Exception` | An infrastructure page opened. |
| 346 | 6 | `public void order(String name, long n) throws Exception` | A kind's order on Build set to a number, the page drawn again. |
| 354 | 1 | `public void keyHead() throws Exception` | The map's key's own head clicked, where it folds. |
| 356 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |

### a sitting recorded and followed (REV-UX5 1) (lines 361-403)

| line | len | member | says |
|---:|---:|---|---|
| 364 | 6 | `public void recording(boolean on) throws Exception` | "Record this city" on or off, and the window's input log with it: open, or written and closed. |
| 372 | 1 | **type** `public record Followed(CityMap.Standing card, double[] plot)` | A card Follow had open, in turn (null for none), and the plot under the logged point it was opened at as the copy's view stood then: {x, y}. |
| 375 | 22 | `public List<Followed> follow(Path folder, int month, List<double[]> points) throws Exception` | A recording entered in the window and followed from a month by the replay's own clock, until its log ends: each card it had open in turn, with the plot under the next of the points. |
| 402 | 1 | `public void leaveReplay() throws Exception` | The replay left. |

### a set lit on a map with no window (REV-UX5 2) (lines 404-443)

| line | len | member | says |
|---:|---:|---|---|
| 407 | 33 | **type** `public static final class Sheet` | A lit set drawn over a map on a canvas of its own, as the window's frame draws it: what a frame costs and what it drew, with no window and no city's month. |
| 413 | 4 | `public Sheet(CityMap map, MapBuildings.Lit set)` _(in MapBench.Sheet)_ |  |
| 419 | 11 | `public double frame(double x, double y, double scale) throws Exception` _(in MapBench.Sheet)_ | One frame with the view on a plot at a scale: its time (ms). |
| 431 | 1 | `public int level()` _(in MapBench.Sheet)_ |  |
| 432 | 1 | `public List<CityMap.Standing> outlined()` _(in MapBench.Sheet)_ |  |
| 433 | 1 | `public int tiles()` _(in MapBench.Sheet)_ |  |
| 434 | 1 | `public int districts()` _(in MapBench.Sheet)_ |  |
| 436 | 1 | `public double[] inView()` _(in MapBench.Sheet)_ | The plots in view: {left, top, right, bottom}. |
| 438 | 1 | `public boolean sees(CityMap.Standing s)` _(in MapBench.Sheet)_ | Whether any of a box of plots is in view. |
| 442 | 1 | `public static int mostBoxes()` | The most buildings outlined one by one in a view. |

### the pictures (PagePictures) (lines 444-554)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 4 | `static void pictureCard(UserInterface ui, Game g)` | The ground with a card open: the first elementary school the map draws, else its first building of the city's, else any. |
| 452 | 15 | `private static void openCard(UserInterface ui, Game g)` |  |
| 469 | 8 | `static void pictureLit(UserInterface ui, Game g)` | The ground with a business's works lit, as "On the map" on its books leaves it. |
| 479 | 8 | `static void picturePanel(UserInterface ui, Game g)` | A business's books in the panel beside the map, its works lit (mockup 2): the books given a narrow form for the picture. |
| 492 | 9 | `private static void whenPlanned(Game g, int tries, Runnable then)` | Run on the FX thread once the map's every plan is drawn: the window's worker may have one in hand. |
| 503 | 10 | `private static void onWorks(UserInterface ui, Game g, Sector s)` | The view at the middle scale on the first of a business's works the map draws. |
| 515 | 6 | `private static void clear(UserInterface ui)` | The window before one of these pictures: the replay's picture alone let go, no page narrow but the game's own, nothing open on the map. |
| 523 | 15 | `private static Sector books(Game g)` | The business whose books are drawn: -Dpictures.sector=, else the one with the most buildings on the map, the landlords' homes aside. |
| 540 | 14 | `private static CityMap.Standing middle(Game g, BuildingsTemplate t)` | A kind's building nearest the middle of what the city's map draws of it, or null. |

