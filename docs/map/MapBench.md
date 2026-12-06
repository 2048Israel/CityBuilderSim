# MapBench.java - 1,190 lines · 148 methods · 17 constants · interface

`ham/citybuildersim/ui/MapBench.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the
> canvas clicked where it is drawn, and the card, the lit set and their words read as they stand.
> 
> <p>WHY BESIDE FrameBench. FrameBench presses the frame; this presses the map in it, on the same window ({@link #frame}).

**Uses:** [CityMap](CityMap.md) (39), [Game](Game.md) (15), [PagePictures](PagePictures.md) (14), [MapBuildings](MapBuildings.md) (13), [UserInterface](UserInterface.md) (11), [SankeyPane](SankeyPane.md) (10), [Sector](Sector.md) (8), [MapFrame](MapFrame.md) (7), [MapLenses](MapLenses.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (6), [SectorScreen](SectorScreen.md) (6), [Frame](Frame.md) (5), [MapCards](MapCards.md) (4), [BuildCard](BuildCard.md) (4), [MapLit](MapLit.md) (4), [FrameBench](FrameBench.md) (3), [MapView](MapView.md) (3), [Pieces](Pieces.md) (3), [SectorsView](SectorsView.md) (3), [Money](Money.md) (2), [FollowBench](FollowBench.md) (2), [TilePainter](TilePainter.md) (2), [World](World.md) (2), [Palette](Palette.md) (2), [ChainView](ChainView.md) (2), [CameraPath](CameraPath.md) (1), [CityNeeds](CityNeeds.md) (1), [InputLog](InputLog.md) (1), [BuildAdvice](BuildAdvice.md) (1), [SectorView](SectorView.md) (1)... and 4 more

**Used by (2):** [MapHooksCheck](MapHooksCheck.md), [PagePictures](PagePictures.md)

## Sections

| line | section |
|---:|---|
| 75 | · the dials and the words a check asserts against |
| 110 | · the map |
| 345 | · the card |
| 400 | · the lit set |
| 449 | · a sitting recorded and followed (REV-UX5 1) |
| 549 | · the card's one order and buying land from the map (UX18: placing on the map is gone, buying stays) |
| 610 | · a set lit on a map with no window (REV-UX5 2) |
| 656 | · UXM1: a row under the pointer, the traffic lens and The chain's call-outs |
| 1015 | · the pictures (PagePictures) |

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
| 294 | `MapBench.FIND_STEP` | `7` | How far apart the points find() looks at are (px), and how often it looks before it says there is none. |
| 295 | `MapBench.FIND_TRIES` | `100` |  |
| 340 | `MapBench.GLOBE_KM_PX` | `12` | Far enough out that the globe's own picture is drawn, in km a pixel. |
| 541 | `MapBench.REJOIN_MS` | `400` | Between a sitting's stop and its being joined again (ms): the copy's month drawn. |
| 544 | `MapBench.FOLLOW_LOOK_MS` | `8` | Between two looks at a sitting followed (ms): under the replay's frame. |
| 884 | `MapBench.SEEN` | `80` | How far apart two pixels' channels must be, at the most apart, for the eye to see another colour: 80 of 255. |
| 898 | `MapBench.TONED` | `MapLenses.STREET_ALPHA / 2` | How far toward the lens's tone a pixel must have moved to count as laid in it: half the streets' alpha, 0.31 - a street drawn under the swap's globe picture at 90% moves 0.06 of the way, one over it 0.62. |
| 901 | `MapBench.TONE_ROOM` | `32` | How far a pixel's channel must lie from the tone for the share it moved to be read: 32 of 255. |
| 941 | `MapBench.STILL_TRIES` | `20` | How many pictures stillPicture() takes at most, waiting for two running to be the same: 20. |
| 1125 | `MapBench.PLAN_TRIES` | `600, PLAN_LOOK_MS = 50` | How many times a picture looks whether the map's plans are drawn, PLAN_LOOK_MS apart, before it goes without. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `public final FrameBench frame` |  |
| 66 | `private final Game g` |  |
| 67 | `private final UserInterface ui` |  |
| 465 | `private List<double[]> views` |  |
| 614 | `private final MapLit lit` |  |
| 615 | `private final Canvas canvas` |  |
| 616 | `private final MapFrame f` |  |
| 617 | `private final CityMap map` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 1149 | **type** `public final class MapBench` | The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the canvas clicked where it is drawn, and the card, the lit set and their words read as they stand. |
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

### the map (lines 110-344)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 14 | `public static boolean plan(CityMap m)` | A map's every plan drawn, where none is on a worker's hands: whether they all are. |
| 132 | 6 | `public static List<CityMap.Standing> standing(CityMap m, boolean[] wanted)` | Every building of the kinds wanted in the plans a map has drawn. |
| 140 | 9 | `public List<CityMap.Standing> all(boolean[] wanted) throws Exception` | Every building of the kinds wanted that the city's map draws. |
| 151 | 1 | `public void lookAt(double x, double y, double scale) throws Exception` | The view put on a plot at a scale. |
| 154 | 15 | `public double[] show(CityMap.Standing s, double scale) throws Exception` | The view put on a building, its tile waited for: the point of the canvas where the map says the building is, or null when it says it nowhere in its box. |
| 170 | 12 | `private double[] pointOn(CityMap.Standing s)` |  |
| 184 | 1 | `public double[] bareGround() throws Exception` | A point of the canvas in view where the map draws no building, or null. |
| 187 | 9 | `public double[] bareGround(double fromX) throws Exception` | The same from the canvas x given rightwards: past the panel's page (pageRight()), where a player's click beside it lands (UX18). |
| 198 | 1 | `public CityMap.Standing buildingAt(double sx, double sy) throws Exception` | The building the map says is at a point of the canvas. |
| 201 | 10 | `public void click(double sx, double sy) throws Exception` | The canvas clicked at a point, as the mouse does: pressed and let go. |
| 213 | 4 | `public void lookAndClick(double x, double y, double scale, double sx, double sy) throws Exception` | The view put on a plot and the canvas clicked at a point before a frame is drawn: the click is in a view the log's poll has not seen. |
| 219 | 11 | `public void wheel(double sx, double sy, int notches) throws Exception` | The wheel turned at a point of the canvas, a notch an event (positive closer), as the mouse does. |
| 232 | 11 | `public void drag(double sx, double sy, double dx, double dy) throws Exception` | The ground dragged from a point by (dx, dy), as the mouse does: half of it and the whole in one frame - the log keeps the first alone - then, a frame later, a point where it already is, which the log keeps too. |
| 244 | 1 | `private void dragging(EventType<MouseEvent> type, double sx, double sy) throws Exception` |  |
| 246 | 5 | `private void fireDrag(EventType<MouseEvent> type, double sx, double sy)` |  |
| 253 | 1 | `public void focus() throws Exception` | The window given the focus, as its peer tells it, whatever else the machine has in front: a window without it lets every key go (EDL1). |
| 256 | 5 | `public void hold(javafx.scene.input.KeyCode key, long ms) throws Exception` | A key held for a time (ms), as the keyboard does. |
| 262 | 3 | `private void key(EventType<javafx.scene.input.KeyEvent> type, javafx.scene.input.KeyCode key) throws Exception` |  |
| 267 | 1 | **type** `public record Found(CityMap.Standing building, double[] at)` | A building the view draws and the point of the canvas it is at. |
| 270 | 22 | `public Found find(Set<CityMap.Standing> not) throws Exception` | The smallest building of the view that is none of these and of a kind the city has, at a point where nothing lies over the canvas, its tile waited for; or null. |
| 297 | 3 | `private static MouseEvent mouse(EventType<MouseEvent> type, double x, double y, boolean down)` |  |
| 301 | 5 | `private Canvas canvas()` |  |
| 308 | 9 | `public int[][] picture() throws Exception` | The canvas as drawn: {its width}, its pixels. |
| 319 | 6 | `public double[] view() throws Exception` | The view's centre and scale: {x, y, scale}; null on the globe. |
| 327 | 3 | `public double[] boxOf(CityMap.Standing s) throws Exception` | A building's box on the canvas, {left, top, right, bottom}, or null when it is off the view. |
| 332 | 6 | `public void toGlobe() throws Exception` | The globe brought over the plane, its far tier (the city on Earth); lookAt() comes back from it. |
| 343 | 1 | `public int level() throws Exception` | The level the view is drawn at (MapFrame.level()); -1 on the globe. |

### the card (lines 345-399)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 1 | `public CityMap.Standing opened() throws Exception` | The building whose card is open, or null. |
| 351 | 1 | `public CityMap.Standing marked() throws Exception` | The building outlined in white, or null. |
| 354 | 1 | `public double[] cardBox() throws Exception` | The card's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 357 | 1 | `public List<String> cardWords() throws Exception` | The card's words, in order. |
| 360 | 7 | `public String cardIcon() throws Exception` | The card's icon, as its outline's path. |
| 369 | 1 | `public double[] legendBox() throws Exception` | The lit legend's box on the canvas, {x, y, width, height}, or null while it is not shown. |
| 372 | 1 | `public List<String> legendWords() throws Exception` | The lit legend's words, in order. |
| 374 | 3 | `private static double[] placed(Region r)` |  |
| 378 | 6 | `private static List<String> words(Node box)` |  |
| 386 | 10 | `public void press(boolean legend, String words) throws Exception` | The card's, or the lit legend's, label that starts with these words clicked: "×", a link. |
| 398 | 1 | `public String doorOf(BuildingsTemplate t) throws Exception` | The link a kind's card has: its words. |

### the lit set (lines 400-448)

| line | len | member | says |
|---:|---:|---|---|
| 403 | 1 | `public MapBuildings.Lit lit() throws Exception` | What is lit, or null. |
| 406 | 1 | `public List<CityMap.Standing> outlined() throws Exception` | The buildings the last frame outlined... |
| 409 | 1 | `public int[] tinted() throws Exception` | ...and how many tiles and districts it tinted: {tiles, districts}. |
| 412 | 1 | `public void light(MapBuildings.Lit set) throws Exception` | A set lit on the ground by hand, as a page's "On the map" does. |
| 415 | 5 | `public boolean lightNeed(CityNeeds.Need need) throws Exception` | A need lit, as the sidebar's will be (UX4): whether any building answers it. |
| 422 | 1 | `public void putOut() throws Exception` | ...and put out. |
| 425 | 1 | `public MapBuildings.Lit pageSet() throws Exception` | What the page on show would light, or null. |
| 428 | 1 | `public void openBooks(Sector s) throws Exception` | A business's books opened on their first page. |
| 431 | 1 | `public void openInfrastructure(String page) throws Exception` | An infrastructure page opened. |
| 434 | 6 | `public void order(String name, long n) throws Exception` | A kind's order on Build set to a number, the page drawn again. |
| 442 | 1 | `public void keyHead() throws Exception` | The map's key's own head clicked, where it folds. |
| 444 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |

### a sitting recorded and followed (REV-UX5 1) (lines 449-548)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 6 | `public void recording(boolean on) throws Exception` | "Record this city" on or off, and the window's input log with it: open, or written and closed. |
| 460 | 1 | **type** `public record Followed(CityMap.Standing card, double[] plot, double[] view)` | A card Follow had open, in turn (null for none), the plot under the logged point it was opened at as the copy's view stood then, {x, y}, and that view, {x, y, scale}. |
| 463 | 1 | `public List<double[]> followedViews()` | Every view the ground had in the last sitting followed, in turn, {x, y, scale}. |
| 468 | 25 | `public List<Followed> follow(Path folder, int month, List<double[]> points) throws Exception` | A recording entered in the window and followed from a month by the replay's own clock, until its log ends: each card it had open in turn, with the plot under the next of the points. |
| 495 | 1 | `public double[] logged() throws Exception` | The ground's view as the log takes it: {1, latitude, longitude, km a pixel, roll} on the globe, {0, x, y, scale, 0} on the plane. |
| 498 | 15 | `public List<double[]> followGround(Path folder, int month) throws Exception` | A recording entered in the window and followed from a month by the replay's own clock until its log ends: every view of logged() the ground had on the way, in turn. |
| 515 | 24 | `public CityMap.Standing[] rejoined(Path folder, int month, CityMap.Standing but) throws Exception` | A recording followed from a month until the copy has a card open that is neither none nor {@code but}, stopped there, mid-month, and joined again: the card at the stop and the one as it was joined. |
| 547 | 1 | `public void leaveReplay() throws Exception` | The replay left. |

### the card's one order and buying land from the map (UX18: placing on the map is gone, buying stays) (lines 549-609)

| line | len | member | says |
|---:|---:|---|---|
| 552 | 4 | `public void pickOnBuild(BuildingsTemplate t) throws Exception` | A kind's page opened with its tile picked and its card at the foot, as Build's path opens it (BuildScreen.openOnBuilding()). |
| 558 | 3 | `public double pageRight() throws Exception` | The canvas x of the page's right edge, the panel or the wide sheet over the map (UX18: a click beside the page is past it). |
| 563 | 7 | `public List<String[]> pagePresses() throws Exception` | Every action button on the page over the map, {main line, second line}: the card's order line among them. |
| 572 | 6 | `public String[] orderWords(BuildingsTemplate t, long n) throws Exception` | What the card's Build says for n of a kind, {main line, second line}: the page's own words for the order (BuildScreen.orderPress()). |
| 580 | 7 | `public boolean landTools() throws Exception` | The land office's tools on the map, as its Expand opens them (MapView.expand()): whether they are on. |
| 589 | 1 | `public void leaveLandTools() throws Exception` | The land office's tools put away, the plain ground again (Frame.leaveMapTools()). |
| 592 | 6 | `public double[] screenOf(long x, long y) throws Exception` | A plot's middle on the canvas as the plane is drawn now; null where the plane is not drawn. |
| 600 | 1 | `public boolean buyShown() throws Exception` | The buy card over the map: whether it is shown, the offers it is for, and what its buttons say (its Buy, or, short of cash, the ways to pay). |
| 601 | 1 | `public List<Integer> buyFor() throws Exception` |  |
| 602 | 7 | `public List<String> buyPresses() throws Exception` |  |

### a set lit on a map with no window (REV-UX5 2) (lines 610-655)

| line | len | member | says |
|---:|---:|---|---|
| 613 | 39 | **type** `public static final class Sheet` | A lit set drawn over a map on a canvas of its own, as the window's frame draws it: what a frame costs and what it drew, with no window and no city's month. |
| 619 | 4 | `public Sheet(CityMap map, MapBuildings.Lit set)` _(in MapBench.Sheet)_ |  |
| 625 | 4 | `public Sheet(CityMap map, MapBuildings.Lit set, int most)` _(in MapBench.Sheet)_ | ...with its own line between the buildings outlined and their tiles tinted. |
| 631 | 11 | `public double frame(double x, double y, double scale) throws Exception` _(in MapBench.Sheet)_ | One frame with the view on a plot at a scale: its time (ms). |
| 643 | 1 | `public int level()` _(in MapBench.Sheet)_ |  |
| 644 | 1 | `public List<CityMap.Standing> outlined()` _(in MapBench.Sheet)_ |  |
| 645 | 1 | `public int tiles()` _(in MapBench.Sheet)_ |  |
| 646 | 1 | `public int districts()` _(in MapBench.Sheet)_ |  |
| 648 | 1 | `public double[] inView()` _(in MapBench.Sheet)_ | The plots in view: {left, top, right, bottom}. |
| 650 | 1 | `public boolean sees(CityMap.Standing s)` _(in MapBench.Sheet)_ | Whether any of a box of plots is in view. |
| 654 | 1 | `public static int mostBoxes()` | The most buildings outlined one by one in a view. |

### UXM1: a row under the pointer, the traffic lens and The chain's call-outs (lines 656-1014)

| line | len | member | says |
|---:|---:|---|---|
| 659 | 1 | **type** `public record Row(String id, List<String> words, double x, double y)` | A row on show: its id, its words, and a point on it in the window, left of its middle. |
| 662 | 13 | `public List<Row> rows(String idStarts) throws Exception` | The shown rows whose id starts with this, top first, those whose point lies inside the window and every scroller they are in: those the pointer can reach. |
| 676 | 8 | `private boolean reachable(Node n, double x, double y)` |  |
| 686 | 16 | `public void reveal(String idStarts, String word) throws Exception` | The page scrolled so the first shown row whose id starts with this and whose words hold these stands in the middle of its scroller, where it can. |
| 704 | 10 | `public void pointer(double sx, double sy) throws Exception` | The pointer moved to a point in the window as the toolkit moves it, through the scene's own mouse handling: what is under it hovered, entered and left. |
| 716 | 10 | `public boolean pointAt(Row r) throws Exception` | The pointer put on a row: whether the scene has that row, its words the same, under it (isHover()). |
| 728 | 8 | `public void pointerOnMap() throws Exception` | The pointer moved off every page onto the map, at a point on the canvas past the panel. |
| 738 | 1 | `public void openSectorsTop(String chip) throws Exception` | The Sectors tab at one of its three tops: "The economy", "The list" or "The chain". |
| 741 | 8 | `private SankeyPane chainDrawer()` | The visible chain Picture's actual drawer, never a new pane or a camera kept off screen. |
| 751 | 6 | `public double[] chainCamera() throws Exception` | The visible chain Picture's camera: zoom (1 at fit), left and top in layout px, read on the FX thread. |
| 759 | 6 | `public void zoomChain() throws Exception` | One zoom-in at the visible Picture's centre, through the real drawer's camera move, then layout settled. |
| 767 | 1 | **type** `public record ChainTarget(String kind, String key)` | A genuine pickable sector hit target, on a box small enough for the camera's focus to zoom in. |
| 769 | 10 | `private Node chainTarget(ChainTarget hit)` |  |
| 780 | 15 | `public List<ChainTarget> chainTargets() throws Exception` |  |
| 796 | 5 | `private static void chainMouse(Node target, EventType<MouseEvent> type, int count, boolean down, boolean still)` |  |
| 802 | 5 | `private static void chainTap(Node target, int count, boolean still)` |  |
| 808 | 3 | `public boolean chainPictureOpen() throws Exception` |  |
| 812 | 5 | `public boolean chainMonthOpen(ChainTarget hit) throws Exception` |  |
| 819 | 33 | `public boolean chainGesture(ChainTarget hit, String action) throws Exception` | Real press/release/click dispatch on the real Frame; never sends click2 after click1 has navigated away. |
| 854 | 1 | `public List<String> underWords() throws Exception` | The legend's lines under a set the row under the pointer lights in a tone ("losing $12.2k a month"). |
| 857 | 1 | `public static String losingWords(double keptThousands)` | The legend's tone line for a sector losing so much a month (thousands), in the page's own words. |
| 859 | 1 | `public static String bad()` |  |
| 862 | 1 | `public boolean trafficOn() throws Exception` | The traffic lens: whether it is on, and what the last frame drew of it: the districts whose streets it tinted, their colour, the key's lines and box {x, y, w, h}. |
| 864 | 1 | `public void traffic(boolean on) throws Exception` | The traffic lens put on or out alone (BottomConsole.traffic(), what its Traffic and Roads' switch call), nothing else the console shows moved. |
| 866 | 1 | `public boolean streetsOverSwap() throws Exception` | Whether the last frame laid the swap's globe picture over the plane and the traffic lens's streets after it, over it. |
| 868 | 1 | `public int streetsFromPictures() throws Exception` | Of the districts the last frame tinted, those from their far pictures, their plans let go. |
| 871 | 7 | `public static int pictureStreets(ham.citybuildersim.DistrictPicture pic, int pool)` | The pixels the lens tints of a district's far picture at a pooling, PLOTS_A_PIXEL or more (MapLenses.picture()): what it draws where the plan is let go. |
| 878 | 1 | `public int streetsTinted() throws Exception` |  |
| 879 | 1 | `public String streetsTone() throws Exception` |  |
| 880 | 1 | `public List<String> trafficKey() throws Exception` |  |
| 881 | 1 | `public double[] trafficKeyBox() throws Exception` |  |
| 887 | 9 | `public static int differing(int[][] a, int[][] b, int least)` | The pixels of two pictures of one size (picture()) whose channels lie `least` or more apart, at the most apart. |
| 909 | 17 | `public static int toned(int[][] on, int[][] off, String tone, double[] skip)` | The pixels the lens laid its tone over: of a picture with it on and one with it off (stillPicture()), those that moved TONED or more of the way from the bare pixel to the tone, on the channel where the tone lies farth... |
| 928 | 1 | `public static List<String> trafficKeyOf(Game g)` | What the traffic lens says of a city, from its getters alone: the key's lines, and the streets' colour. |
| 929 | 1 | `public static String trafficToneOf(Game g)` |  |
| 930 | 1 | `public static String keyGrain()` |  |
| 933 | 6 | `public void drawn() throws Exception` | The map's pump waited for until the last frame owes no street picture (the lens makes MADE_A_FRAME a frame and asks another). |
| 944 | 11 | `public int[][] stillPicture() throws Exception` | The canvas once it holds still: drawn(), the map's pump stopped, and pictures taken until two running are the very same (what came in from the worker - the far nodes, the globe's picture at its own resolution - in), S... |
| 957 | 14 | `public void consoleLens(String words) throws Exception` | The console's card of all the lenses opened, its button with these words pressed ("Traffic", "None"), and the card shut. |
| 973 | 4 | `public boolean roadsTraffic() throws Exception` | Roads' "Traffic on the map" pressed, and whether it then shows on (in the accent). |
| 979 | 6 | `public boolean roadsTrafficShowsOn() throws Exception` | Whether Roads' switch is on show and in the accent. |
| 986 | 5 | `private Node roadsSwitch()` |  |
| 993 | 1 | `public List<String> calloutIn() throws Exception` | The chain's call-outs the last frame drew: in, out ({head and figure, rows, foot}), their boxes {x, y, w, h}, and the town's {left, top, right, bottom}. |
| 994 | 1 | `public List<String> calloutOut() throws Exception` |  |
| 995 | 1 | `public double[] calloutInBox() throws Exception` |  |
| 996 | 1 | `public double[] calloutOutBox() throws Exception` |  |
| 997 | 1 | `public double[] townBox() throws Exception` |  |
| 1000 | 4 | `public static List<List<String>> calloutsOf(Game g)` | What the call-outs say of a city, from ChainView alone: in, then out. |
| 1006 | 8 | `public double[] freeMap() throws Exception` | The map's free part, on the canvas: {past the panel, the legend's top, the canvas's right, the console's top}. |

### the pictures (PagePictures) (lines 1015-1190)

| line | len | member | says |
|---:|---:|---|---|
| 1018 | 4 | `static void pictureCard(UserInterface ui, Game g)` | The ground with a card open: the first elementary school the map draws, else its first building of the city's, else any. |
| 1023 | 15 | `private static void openCard(UserInterface ui, Game g)` |  |
| 1040 | 8 | `static void pictureLit(UserInterface ui, Game g)` | The ground with a business's works lit, as "On the map" on its books leaves it. |
| 1050 | 8 | `static void picturePanel(UserInterface ui, Game g)` | A business's books in the panel beside the map, its works lit (mockup 2): the books given a narrow form for the picture. |
| 1060 | 7 | `static void pictureTraffic(UserInterface ui, Game g)` | (UXM1) Roads in the panel with "Traffic on the map" pressed: every street beside it tinted by the streets' flow, the key at the map's foot. |
| 1073 | 40 | `static void pictureListHover(UserInterface ui, Game g)` | (UXM1) The list in the panel with the pointer on a row: its sector's plants lit on the map beside it, red where it is losing (mockup 1). |
| 1115 | 8 | `private static void leaveOpening(UserInterface ui)` | The opening policies' popup, the walk's page before these, let go as Skip leaves it, no proposal dropped. |
| 1128 | 9 | `private static void whenPlanned(Game g, int tries, Runnable then)` | Run on the FX thread once the map's every plan is drawn: the window's worker may have one in hand. |
| 1139 | 10 | `private static void onWorks(UserInterface ui, Game g, Sector s)` | The view at the middle scale on the first of a business's works the map draws. |
| 1151 | 6 | `private static void clear(UserInterface ui)` | The window before one of these pictures: the replay's picture alone let go, no page narrow but the game's own, nothing open on the map. |
| 1159 | 15 | `private static Sector books(Game g)` | The business whose books are drawn: -Dpictures.sector=, else the one with the most buildings on the map, the landlords' homes aside. |
| 1176 | 14 | `private static CityMap.Standing middle(Game g, BuildingsTemplate t)` | A kind's building nearest the middle of what the city's map draws of it, or null. |

