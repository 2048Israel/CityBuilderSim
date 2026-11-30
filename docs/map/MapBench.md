# MapBench.java - 437 lines · 58 methods · 6 constants · interface

`ham/citybuildersim/ui/MapBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the
> canvas clicked where it is drawn, and the card, the lit set and their words read as they stand.
> 
> <p>WHY BESIDE FrameBench. FrameBench presses the frame; this presses the map in it, on the same window ({@link #frame}).

**Uses:** [CityMap](CityMap.md) (22), [Game](Game.md) (10), [MapBuildings](MapBuildings.md) (10), [UserInterface](UserInterface.md) (7), [Sector](Sector.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (4), [MapCards](MapCards.md) (3), [Frame](Frame.md) (3), [BuildCard](BuildCard.md) (3), [MapFrame](MapFrame.md) (3), [SectorScreen](SectorScreen.md) (3), [FrameBench](FrameBench.md) (2), [Money](Money.md) (2), [TilePainter](TilePainter.md) (2), [World](World.md) (2), [PagePictures](PagePictures.md) (2), [FollowBench](FollowBench.md) (1), [MapView](MapView.md) (1), [MapLit](MapLit.md) (1), [CityNeeds](CityNeeds.md) (1), [BuildingVisual](BuildingVisual.md) (1), [Sectors](Sectors.md) (1)

**Used by (2):** [MapHooksCheck](MapHooksCheck.md), [PagePictures](PagePictures.md)

## Sections

| line | section |
|---:|---|
| 61 | · the dials and the words a check asserts against |
| 92 | · the map |
| 223 | · the card |
| 278 | · the lit set |
| 327 | · the pictures (PagePictures) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `MapBench.NEAR` | `8` | The scale the buildings are clicked at, and the card's picture (px a plot): near, with the buildings one by one. |
| 43 | `MapBench.MIDDLE` | `5` | The scale a business's works are pictured at (px a plot): the middle view. |
| 46 | `MapBench.TILE_WAIT_MS` | `8_000` | How long a building's tile is waited for (ms). |
| 49 | `MapBench.SETTLE_MS` | `120` | A press's frames and layout (ms). |
| 95 | `MapBench.PLAN_PASSES` | `6` | How many times the districts are walked for a map's plans: a plan waits for its neighbours' and a band's packing for its plans. |
| 372 | `MapBench.PLAN_TRIES` | `600, PLAN_LOOK_MS = 50` | How many times a picture looks whether the map's plans are drawn, PLAN_LOOK_MS apart, before it goes without. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `public final FrameBench frame` |  |
| 52 | `private final Game g` |  |
| 53 | `private final UserInterface ui` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 401 | **type** `public final class MapBench` | The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the canvas clicked where it is drawn, and the card, the lit set and their words read as they stand. |
| 55 | 5 | `public MapBench(Game g) throws Exception` |  |

### the dials and the words a check asserts against (lines 61-91)

| line | len | member | says |
|---:|---:|---|---|
| 63 | 1 | `public static int legendRows()` |  |
| 64 | 1 | `public static double panelWidth()` |  |
| 65 | 1 | `public static String money(double v)` |  |
| 66 | 1 | `public static String people(double v)` |  |
| 67 | 1 | `public static String figure(BuildCard.Figures f)` |  |
| 68 | 1 | `public static String owner(MapBuildings.Card c)` |  |
| 70 | 1 | `private<T> T fx(Callable<T> c) throws Exception` |  |
| 72 | 4 | `private void act(Runnable r) throws Exception` |  |
| 77 | 12 | `private void settle() throws Exception` |  |
| 90 | 1 | `private MapView map()` |  |

### the map (lines 92-222)

| line | len | member | says |
|---:|---:|---|---|
| 98 | 14 | `public static boolean plan(CityMap m)` | A map's every plan drawn, where none is on a worker's hands: whether they all are. |
| 114 | 6 | `public static List<CityMap.Standing> standing(CityMap m, boolean[] wanted)` | Every building of the kinds wanted in the plans a map has drawn. |
| 122 | 9 | `public List<CityMap.Standing> all(boolean[] wanted) throws Exception` | Every building of the kinds wanted that the city's map draws. |
| 133 | 1 | `public void lookAt(double x, double y, double scale) throws Exception` | The view put on a plot at a scale. |
| 136 | 10 | `public double[] show(CityMap.Standing s, double scale) throws Exception` | The view put on a building, its tile waited for: the point of the canvas where the map says the building is, or null when it says it nowhere in its box. |
| 147 | 12 | `private double[] pointOn(CityMap.Standing s)` |  |
| 161 | 9 | `public double[] bareGround() throws Exception` | A point of the canvas in view where the map draws no building, or null. |
| 172 | 1 | `public CityMap.Standing buildingAt(double sx, double sy) throws Exception` | The building the map says is at a point of the canvas. |
| 175 | 10 | `public void click(double sx, double sy) throws Exception` | The canvas clicked at a point, as the mouse does: pressed and let go. |
| 186 | 3 | `private static MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down)` |  |
| 190 | 5 | `private Canvas canvas()` |  |
| 197 | 9 | `public int[][] picture() throws Exception` | The canvas as drawn: {its width}, its pixels. |
| 208 | 6 | `public double[] view() throws Exception` | The view's centre and scale: {x, y, scale}; null on the globe. |
| 216 | 3 | `public double[] boxOf(CityMap.Standing s) throws Exception` | A building's box on the canvas, {left, top, right, bottom}, or null when it is off the view. |
| 221 | 1 | `public int level() throws Exception` | The level the view is drawn at (MapFrame.level()); -1 on the globe. |

### the card (lines 223-277)

| line | len | member | says |
|---:|---:|---|---|
| 226 | 1 | `public CityMap.Standing opened() throws Exception` | The building whose card is open, or null. |
| 229 | 1 | `public CityMap.Standing marked() throws Exception` | The building outlined in white, or null. |
| 232 | 1 | `public double[] cardBox() throws Exception` | The card's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 235 | 1 | `public List<String> cardWords() throws Exception` | The card's words, in order. |
| 238 | 7 | `public String cardIcon() throws Exception` | The card's icon, as its outline's path. |
| 247 | 1 | `public double[] legendBox() throws Exception` | The lit legend's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 250 | 1 | `public List<String> legendWords() throws Exception` | The lit legend's words, in order. |
| 252 | 3 | `private static double[] placed(Region r)` |  |
| 256 | 6 | `private static List<String> words(Node box)` |  |
| 264 | 10 | `public void press(boolean legend, String words) throws Exception` | The card's, or the lit legend's, label that starts with these words clicked: "×", a link. |
| 276 | 1 | `public String doorOf(BuildingsTemplate t) throws Exception` | The link a kind's card has: its words. |

### the lit set (lines 278-326)

| line | len | member | says |
|---:|---:|---|---|
| 281 | 1 | `public MapBuildings.Lit lit() throws Exception` | What is lit, or null. |
| 284 | 1 | `public List<CityMap.Standing> outlined() throws Exception` | The buildings the last frame outlined... |
| 287 | 1 | `public int[] tinted() throws Exception` | ...and how many tiles and districts it tinted: {tiles, districts}. |
| 290 | 1 | `public void light(MapBuildings.Lit set) throws Exception` | A set lit on the ground by hand, as a page's "On the map" does. |
| 293 | 5 | `public boolean lightNeed(CityNeeds.Need need) throws Exception` | A need lit, as the sidebar's will be (UX4): whether any building answers it. |
| 300 | 1 | `public void putOut() throws Exception` | ...and put out. |
| 303 | 1 | `public MapBuildings.Lit pageSet() throws Exception` | What the page on show would light, or null. |
| 306 | 1 | `public void openBooks(Sector s) throws Exception` | A business's books opened on their first page. |
| 309 | 1 | `public void openInfrastructure(String page) throws Exception` | An infrastructure page opened. |
| 312 | 6 | `public void order(String name, long n) throws Exception` | A kind's order on Build set to a number, the page drawn again. |
| 320 | 1 | `public void keyHead() throws Exception` | The map's key's own head clicked, where it folds. |
| 322 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |

### the pictures (PagePictures) (lines 327-437)

| line | len | member | says |
|---:|---:|---|---|
| 330 | 4 | `static void pictureCard(UserInterface ui, Game g)` | The ground with a card open: the first elementary school the map draws, else its first building of the city's, else any. |
| 335 | 15 | `private static void openCard(UserInterface ui, Game g)` |  |
| 352 | 8 | `static void pictureLit(UserInterface ui, Game g)` | The ground with a business's works lit, as "On the map" on its books leaves it. |
| 362 | 8 | `static void picturePanel(UserInterface ui, Game g)` | A business's books in the panel beside the map, its works lit (mockup 2): the books given a narrow form for the picture. |
| 375 | 9 | `private static void whenPlanned(Game g, int tries, Runnable then)` | Run on the FX thread once the map's every plan is drawn: the window's worker may have one in hand. |
| 386 | 10 | `private static void onWorks(UserInterface ui, Game g, Sector s)` | The view at the middle scale on the first of a business's works the map draws. |
| 398 | 6 | `private static void clear(UserInterface ui)` | The window before one of these pictures: the replay's picture alone let go, no page narrow but the game's own, nothing open on the map. |
| 406 | 15 | `private static Sector books(Game g)` | The business whose books are drawn: -Dpictures.sector=, else the one with the most buildings on the map, the landlords' homes aside. |
| 423 | 14 | `private static CityMap.Standing middle(Game g, BuildingsTemplate t)` | A kind's building nearest the middle of what the city's map draws of it, or null. |

