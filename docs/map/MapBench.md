# MapBench.java - 758 lines · 96 methods · 13 constants · interface

`ham/citybuildersim/ui/MapBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the
> canvas clicked where it is drawn, and the card, the lit set and their words read as they stand.
> 
> <p>WHY BESIDE FrameBench. FrameBench presses the frame; this presses the map in it, on the same window ({@link #frame}).

**Uses:** [CityMap](CityMap.md) (39), [MapBuildings](MapBuildings.md) (12), [Game](Game.md) (10), [UserInterface](UserInterface.md) (8), [MapFrame](MapFrame.md) (7), [Sector](Sector.md) (7), [PagePictures](PagePictures.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (6), [BuildCard](BuildCard.md) (4), [MapLit](MapLit.md) (4), [MapCards](MapCards.md) (3), [Frame](Frame.md) (3), [MapView](MapView.md) (3), [SectorScreen](SectorScreen.md) (3), [Pieces](Pieces.md) (3), [FrameBench](FrameBench.md) (2), [Money](Money.md) (2), [FollowBench](FollowBench.md) (2), [TilePainter](TilePainter.md) (2), [World](World.md) (2), [CameraPath](CameraPath.md) (1), [CityNeeds](CityNeeds.md) (1), [InputLog](InputLog.md) (1), [BuildAdvice](BuildAdvice.md) (1), [BuildingVisual](BuildingVisual.md) (1), [Sectors](Sectors.md) (1)

**Used by (2):** [MapHooksCheck](MapHooksCheck.md), [PagePictures](PagePictures.md)

## Sections

| line | section |
|---:|---|
| 75 | · the dials and the words a check asserts against |
| 110 | · the map |
| 342 | · the card |
| 397 | · the lit set |
| 446 | · a sitting recorded and followed (REV-UX5 1) |
| 546 | · the card's one order and buying land from the map (UX18: placing on the map is gone, buying stays) |
| 602 | · a set lit on a map with no window (REV-UX5 2) |
| 648 | · the pictures (PagePictures) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `MapBench.NEAR` | `8` | The scale the buildings are clicked at, and the card's picture (px a plot): near, with the buildings one by one. |
| 48 | `MapBench.MIDDLE` | `5` | The scale a business's works are pictured at (px a plot): the middle view. |
| 54 | `MapBench.WORK_WAIT_MS` | `180_000` | How long the map's worker is waited for (ms), PagePictures' own: 8 s was not enough on a full PC, the worker being at the lowest priority (2026-11-30, MapHooksCheck red on "the map's plans are not drawn"). |
| 57 | `MapBench.STILL_LOOKS` | `25` | How many looks in a row (LOOK_MS apart) find the worker idle and no frame drawn before a building the map does not say is given up. |
| 60 | `MapBench.LOOK_MS` | `40` | Between two looks at the map while it is waited for (ms). |
| 63 | `MapBench.SETTLE_MS` | `120` | A press's frames and layout (ms). |
| 113 | `MapBench.PLAN_PASSES` | `6` | How many times the districts are walked for a map's plans: a plan waits for its neighbours' and a band's packing for its plans. |
| 291 | `MapBench.FIND_STEP` | `7` | How far apart the points find() looks at are (px), and how often it looks before it says there is none. |
| 292 | `MapBench.FIND_TRIES` | `100` |  |
| 337 | `MapBench.GLOBE_KM_PX` | `12` | Far enough out that the globe's own picture is drawn, in km a pixel. |
| 538 | `MapBench.REJOIN_MS` | `400` | Between a sitting's stop and its being joined again (ms): the copy's month drawn. |
| 541 | `MapBench.FOLLOW_LOOK_MS` | `8` | Between two looks at a sitting followed (ms): under the replay's frame. |
| 693 | `MapBench.PLAN_TRIES` | `600, PLAN_LOOK_MS = 50` | How many times a picture looks whether the map's plans are drawn, PLAN_LOOK_MS apart, before it goes without. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `public final FrameBench frame` |  |
| 66 | `private final Game g` |  |
| 67 | `private final UserInterface ui` |  |
| 462 | `private List<double[]> views` |  |
| 606 | `private final MapLit lit` |  |
| 607 | `private final Canvas canvas` |  |
| 608 | `private final MapFrame f` |  |
| 609 | `private final CityMap map` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 717 | **type** `public final class MapBench` | The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the canvas clicked where it is drawn, and the card, the lit set and their words read as they stand. |
| 69 | 5 | `public MapBench(Game g) throws Exception` |  |

### the dials and the words a check asserts against (lines 75-109)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 1 | `public static int legendRows()` |  |
| 78 | 1 | `public static double panelWidth()` |  |
| 79 | 1 | `public static String money(double v)` |  |
| 80 | 1 | `public static String people(double v)` |  |
| 81 | 1 | `public static String figure(BuildCard.Figures f)` |  |
| 82 | 1 | `public static String owner(MapBuildings.Card c)` |  |
| 84 | 1 | `private<T> T fx(Callable<T> c) throws Exception` |  |
| 86 | 4 | `private void act(Runnable r) throws Exception` |  |
| 91 | 12 | `private void settle() throws Exception` |  |
| 104 | 1 | `private MapView map()` |  |
| 107 | 1 | `public UserInterface window()` | The window, and its parts that stand only where it is shown: the frame, the alerts' row, the needs' bar, the cards, the lit set and the map. |
| 108 | 1 | `public List<Object> shownParts()` |  |

### the map (lines 110-341)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 14 | `public static boolean plan(CityMap m)` | A map's every plan drawn, where none is on a worker's hands: whether they all are. |
| 132 | 6 | `public static List<CityMap.Standing> standing(CityMap m, boolean[] wanted)` | Every building of the kinds wanted in the plans a map has drawn. |
| 140 | 9 | `public List<CityMap.Standing> all(boolean[] wanted) throws Exception` | Every building of the kinds wanted that the city's map draws. |
| 151 | 1 | `public void lookAt(double x, double y, double scale) throws Exception` | The view put on a plot at a scale. |
| 154 | 15 | `public double[] show(CityMap.Standing s, double scale) throws Exception` | The view put on a building, its tile waited for: the point of the canvas where the map says the building is, or null when it says it nowhere in its box. |
| 170 | 12 | `private double[] pointOn(CityMap.Standing s)` |  |
| 184 | 9 | `public double[] bareGround() throws Exception` | A point of the canvas in view where the map draws no building, or null. |
| 195 | 1 | `public CityMap.Standing buildingAt(double sx, double sy) throws Exception` | The building the map says is at a point of the canvas. |
| 198 | 10 | `public void click(double sx, double sy) throws Exception` | The canvas clicked at a point, as the mouse does: pressed and let go. |
| 210 | 4 | `public void lookAndClick(double x, double y, double scale, double sx, double sy) throws Exception` | The view put on a plot and the canvas clicked at a point before a frame is drawn: the click is in a view the log's poll has not seen. |
| 216 | 11 | `public void wheel(double sx, double sy, int notches) throws Exception` | The wheel turned at a point of the canvas, a notch an event (positive closer), as the mouse does. |
| 229 | 11 | `public void drag(double sx, double sy, double dx, double dy) throws Exception` | The ground dragged from a point by (dx, dy), as the mouse does: half of it and the whole in one frame - the log keeps the first alone - then, a frame later, a point where it already is, which the log keeps too. |
| 241 | 1 | `private void dragging(EventType<MouseEvent> type, double sx, double sy) throws Exception` |  |
| 243 | 5 | `private void fireDrag(EventType<MouseEvent> type, double sx, double sy)` |  |
| 250 | 1 | `public void focus() throws Exception` | The window given the focus, as its peer tells it, whatever else the machine has in front: a window without it lets every key go (EDL1). |
| 253 | 5 | `public void hold(javafx.scene.input.KeyCode key, long ms) throws Exception` | A key held for a time (ms), as the keyboard does. |
| 259 | 3 | `private void key(EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode key) throws Exception` |  |
| 264 | 1 | **type** `public record Found(CityMap.Standing building, double[] at)` | A building the view draws and the point of the canvas it is at. |
| 267 | 22 | `public Found find(Set<CityMap.Standing> not) throws Exception` | The smallest building of the view that is none of these and of a kind the city has, at a point where nothing lies over the canvas, its tile waited for; or null. |
| 294 | 3 | `private static MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down)` |  |
| 298 | 5 | `private Canvas canvas()` |  |
| 305 | 9 | `public int[][] picture() throws Exception` | The canvas as drawn: {its width}, its pixels. |
| 316 | 6 | `public double[] view() throws Exception` | The view's centre and scale: {x, y, scale}; null on the globe. |
| 324 | 3 | `public double[] boxOf(CityMap.Standing s) throws Exception` | A building's box on the canvas, {left, top, right, bottom}, or null when it is off the view. |
| 329 | 6 | `public void toGlobe() throws Exception` | The globe brought over the plane, its far tier (the city on Earth); lookAt() comes back from it. |
| 340 | 1 | `public int level() throws Exception` | The level the view is drawn at (MapFrame.level()); -1 on the globe. |

### the card (lines 342-396)

| line | len | member | says |
|---:|---:|---|---|
| 345 | 1 | `public CityMap.Standing opened() throws Exception` | The building whose card is open, or null. |
| 348 | 1 | `public CityMap.Standing marked() throws Exception` | The building outlined in white, or null. |
| 351 | 1 | `public double[] cardBox() throws Exception` | The card's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 354 | 1 | `public List<String> cardWords() throws Exception` | The card's words, in order. |
| 357 | 7 | `public String cardIcon() throws Exception` | The card's icon, as its outline's path. |
| 366 | 1 | `public double[] legendBox() throws Exception` | The lit legend's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 369 | 1 | `public List<String> legendWords() throws Exception` | The lit legend's words, in order. |
| 371 | 3 | `private static double[] placed(Region r)` |  |
| 375 | 6 | `private static List<String> words(Node box)` |  |
| 383 | 10 | `public void press(boolean legend, String words) throws Exception` | The card's, or the lit legend's, label that starts with these words clicked: "×", a link. |
| 395 | 1 | `public String doorOf(BuildingsTemplate t) throws Exception` | The link a kind's card has: its words. |

### the lit set (lines 397-445)

| line | len | member | says |
|---:|---:|---|---|
| 400 | 1 | `public MapBuildings.Lit lit() throws Exception` | What is lit, or null. |
| 403 | 1 | `public List<CityMap.Standing> outlined() throws Exception` | The buildings the last frame outlined... |
| 406 | 1 | `public int[] tinted() throws Exception` | ...and how many tiles and districts it tinted: {tiles, districts}. |
| 409 | 1 | `public void light(MapBuildings.Lit set) throws Exception` | A set lit on the ground by hand, as a page's "On the map" does. |
| 412 | 5 | `public boolean lightNeed(CityNeeds.Need need) throws Exception` | A need lit, as the sidebar's will be (UX4): whether any building answers it. |
| 419 | 1 | `public void putOut() throws Exception` | ...and put out. |
| 422 | 1 | `public MapBuildings.Lit pageSet() throws Exception` | What the page on show would light, or null. |
| 425 | 1 | `public void openBooks(Sector s) throws Exception` | A business's books opened on their first page. |
| 428 | 1 | `public void openInfrastructure(String page) throws Exception` | An infrastructure page opened. |
| 431 | 6 | `public void order(String name, long n) throws Exception` | A kind's order on Build set to a number, the page drawn again. |
| 439 | 1 | `public void keyHead() throws Exception` | The map's key's own head clicked, where it folds. |
| 441 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |

### a sitting recorded and followed (REV-UX5 1) (lines 446-545)

| line | len | member | says |
|---:|---:|---|---|
| 449 | 6 | `public void recording(boolean on) throws Exception` | "Record this city" on or off, and the window's input log with it: open, or written and closed. |
| 457 | 1 | **type** `public record Followed(CityMap.Standing card, double[] plot, double[] view)` | A card Follow had open, in turn (null for none), the plot under the logged point it was opened at as the copy's view stood then, {x, y}, and that view, {x, y, scale}. |
| 460 | 1 | `public List<double[]> followedViews()` | Every view the ground had in the last sitting followed, in turn, {x, y, scale}. |
| 465 | 25 | `public List<Followed> follow(Path folder, int month, List<double[]> points) throws Exception` | A recording entered in the window and followed from a month by the replay's own clock, until its log ends: each card it had open in turn, with the plot under the next of the points. |
| 492 | 1 | `public double[] logged() throws Exception` | The ground's view as the log takes it: {1, latitude, longitude, km a pixel, roll} on the globe, {0, x, y, scale, 0} on the plane. |
| 495 | 15 | `public List<double[]> followGround(Path folder, int month) throws Exception` | A recording entered in the window and followed from a month by the replay's own clock until its log ends: every view of logged() the ground had on the way, in turn. |
| 512 | 24 | `public CityMap.Standing[] rejoined(Path folder, int month, CityMap.Standing but) throws Exception` | A recording followed from a month until the copy has a card open that is neither none nor {@code but}, stopped there, mid-month, and joined again: the card at the stop and the one as it was joined. |
| 544 | 1 | `public void leaveReplay() throws Exception` | The replay left. |

### the card's one order and buying land from the map (UX18: placing on the map is gone, buying stays) (lines 546-601)

| line | len | member | says |
|---:|---:|---|---|
| 549 | 4 | `public void pickOnBuild(BuildingsTemplate t) throws Exception` | A kind's page opened with its tile picked and its card at the foot, as Build's path opens it (BuildScreen.openOnBuilding()). |
| 555 | 7 | `public List<String[]> pagePresses() throws Exception` | Every action button on the page over the map, {main line, second line}: the card's order line among them. |
| 564 | 6 | `public String[] orderWords(BuildingsTemplate t, long n) throws Exception` | What the card's Build says for n of a kind, {main line, second line}: the page's own words for the order (BuildScreen.orderPress()). |
| 572 | 7 | `public boolean landTools() throws Exception` | The land office's tools on the map, as its Expand opens them (MapView.expand()): whether they are on. |
| 581 | 1 | `public void leaveLandTools() throws Exception` | The land office's tools put away, the plain ground again (Frame.leaveMapTools()). |
| 584 | 6 | `public double[] screenOf(long x, long y) throws Exception` | A plot's middle on the canvas as the plane is drawn now; null where the plane is not drawn. |
| 592 | 1 | `public boolean buyShown() throws Exception` | The buy card over the map: whether it is shown, the offers it is for, and what its buttons say (its Buy, or, short of cash, the ways to pay). |
| 593 | 1 | `public List<Integer> buyFor() throws Exception` |  |
| 594 | 7 | `public List<String> buyPresses() throws Exception` |  |

### a set lit on a map with no window (REV-UX5 2) (lines 602-647)

| line | len | member | says |
|---:|---:|---|---|
| 605 | 39 | **type** `public static final class Sheet` | A lit set drawn over a map on a canvas of its own, as the window's frame draws it: what a frame costs and what it drew, with no window and no city's month. |
| 611 | 4 | `public Sheet(CityMap map, MapBuildings.Lit set)` _(in MapBench.Sheet)_ |  |
| 617 | 4 | `public Sheet(CityMap map, MapBuildings.Lit set, int most)` _(in MapBench.Sheet)_ | ...with its own line between the buildings outlined and their tiles tinted. |
| 623 | 11 | `public double frame(double x, double y, double scale) throws Exception` _(in MapBench.Sheet)_ | One frame with the view on a plot at a scale: its time (ms). |
| 635 | 1 | `public int level()` _(in MapBench.Sheet)_ |  |
| 636 | 1 | `public List<CityMap.Standing> outlined()` _(in MapBench.Sheet)_ |  |
| 637 | 1 | `public int tiles()` _(in MapBench.Sheet)_ |  |
| 638 | 1 | `public int districts()` _(in MapBench.Sheet)_ |  |
| 640 | 1 | `public double[] inView()` _(in MapBench.Sheet)_ | The plots in view: {left, top, right, bottom}. |
| 642 | 1 | `public boolean sees(CityMap.Standing s)` _(in MapBench.Sheet)_ | Whether any of a box of plots is in view. |
| 646 | 1 | `public static int mostBoxes()` | The most buildings outlined one by one in a view. |

### the pictures (PagePictures) (lines 648-758)

| line | len | member | says |
|---:|---:|---|---|
| 651 | 4 | `static void pictureCard(UserInterface ui, Game g)` | The ground with a card open: the first elementary school the map draws, else its first building of the city's, else any. |
| 656 | 15 | `private static void openCard(UserInterface ui, Game g)` |  |
| 673 | 8 | `static void pictureLit(UserInterface ui, Game g)` | The ground with a business's works lit, as "On the map" on its books leaves it. |
| 683 | 8 | `static void picturePanel(UserInterface ui, Game g)` | A business's books in the panel beside the map, its works lit (mockup 2): the books given a narrow form for the picture. |
| 696 | 9 | `private static void whenPlanned(Game g, int tries, Runnable then)` | Run on the FX thread once the map's every plan is drawn: the window's worker may have one in hand. |
| 707 | 10 | `private static void onWorks(UserInterface ui, Game g, Sector s)` | The view at the middle scale on the first of a business's works the map draws. |
| 719 | 6 | `private static void clear(UserInterface ui)` | The window before one of these pictures: the replay's picture alone let go, no page narrow but the game's own, nothing open on the map. |
| 727 | 15 | `private static Sector books(Game g)` | The business whose books are drawn: -Dpictures.sector=, else the one with the most buildings on the map, the landlords' homes aside. |
| 744 | 14 | `private static CityMap.Standing middle(Game g, BuildingsTemplate t)` | A kind's building nearest the middle of what the city's map draws of it, or null. |

