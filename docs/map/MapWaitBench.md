# MapWaitBench.java - 1,072 lines · 132 methods · 1 constants · interface

`ham/citybuildersim/ui/MapWaitBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread
> answers, and what the map has asked for and drawn.
> 
> WHY. The map's waits are the screen's thread's: they are seen only in the window, with the map's worker, the planet's picture and the
> screen all reading the planet's data. The stage is transparent and off the screen, as SteadyBench's is.

**Uses:** [MapFrame](MapFrame.md) (22), [MapView](MapView.md) (13), [GlobeFrame](GlobeFrame.md) (12), [MapRead](MapRead.md) (11), [PagePictures](PagePictures.md) (10), [Pieces](Pieces.md) (10), [MapTiles](MapTiles.md) (9), [LandParcel](LandParcel.md) (8), [Resource](Resource.md) (7), [LandScreen](LandScreen.md) (7), [Deposit](Deposit.md) (6), [LandMap](LandMap.md) (6), [UserInterface](UserInterface.md) (5), [DepositMarks](DepositMarks.md) (5), [Game](Game.md) (4), [ReplayMode](ReplayMode.md) (4), [Frame](Frame.md) (3), [Kept](Kept.md) (3), [World](World.md) (2), [CityLand](CityLand.md) (2), [Recording](Recording.md) (2), [LandQuickPicks](LandQuickPicks.md) (2), [FollowBench](FollowBench.md) (1), [LandReads](LandReads.md) (1)

**Used by (1):** [MapWaitCheck](MapWaitCheck.md)

## Sections

| line | section |
|---:|---|
| 579 | · MWT2c2: the land office's rows through the real click and the real Buy |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `MapWaitBench.ANSWERS_S` | `120` | The screen's thread has stopped answering when it does not run a call in this long (s): far past a slow machine's frame, and only ever waited out by a map that waits. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `private final Game g` |  |
| 33 | `private final UserInterface ui` |  |
| 34 | `private final Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 1046 | **type** `public final class MapWaitBench` | The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread answers, and what the map has asked for and drawn. |
| 37 | 1 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 40 | 22 | `public MapWaitBench(Game g) throws Exception` | The game's window on this city as it lands after a load: the map on the ground. |
| 64 | 5 | `public static<T> T fx(Callable<T> c) throws Exception` | Runs on the screen's thread and waits for the answer, ANSWERS_S at most (a TimeoutException): what a map that waits fails. |
| 71 | 8 | `public static boolean answers() throws Exception` | Whether the screen's thread answers. |
| 80 | 1 | `private MapView map()` |  |
| 82 | 5 | `private static Object get(Object of, String field) throws Exception` |  |
| 88 | 1 | `private GlobeFrame globe() throws Exception` |  |
| 91 | 7 | `public boolean open() throws Exception` | Whether the map is over the window on the Earth: its globe made. |
| 100 | 12 | `public boolean settle(boolean held) throws Exception` | Left alone until the worker has nothing to do and has handed back what it did, four looks running: false where it was still at it after ANSWERS_S. |
| 114 | 11 | `public boolean idle() throws Exception` | Left alone until it draws no more - no frame in fifteen of the screen's turns running: false where it was drawing still after ANSWERS_S. |
| 126 | 5 | `private Object call(String method, Class<?>[] kinds, Object...with) throws Exception` |  |
| 133 | 1 | `public void deposits() throws Exception` | Nothing read for the deposits on the worker, and come back: what the map does for what it read, and no more. |
| 136 | 7 | `public boolean ground(long tx, long ty) throws Exception` | A tile's ground out of view asked of the worker: whether it was not in hand. |
| 145 | 1 | `public boolean inHand(long tx, long ty) throws Exception` | Whether a tile's ground is in hand. |
| 148 | 1 | `public boolean givenUp(long tx, long ty) throws Exception` | Whether a tile's ground came back unread. |
| 151 | 1 | `public void groundAgain() throws Exception` | The view's version moved: what the map does about the ground that could not be read. |
| 154 | 9 | `public void stepped() throws Exception` | The tiles a replay's quick step leaves: another map's of the same world, the ground in hand theirs (TR1). |
| 165 | 10 | `public boolean hoverAway() throws Exception` | The pointer over the middle of the view, every tile's ground let go first: whether the one under it is still not in hand. |
| 177 | 5 | `public boolean depositsThrow() throws Exception` | Deposits asked of the worker whose reading throws an Error: whether they come back. |
| 184 | 4 | `public void opensHere() throws Exception` | The map opened at the view it has (MapView.globeOpens()), its picture not asked for, and a frame drawn. |
| 190 | 1 | `public boolean lacksNothing() throws Exception` | Whether a move's load would leave the view as it stands: it lacks nothing. |
| 193 | 8 | `public void pictureAgain() throws Exception` | The picture to be asked for again by the next frame. |
| 203 | 1 | `public void out() throws Exception` | The map zoomed a notch out, about its middle. |
| 206 | 1 | `public void in() throws Exception` | A notch in. |
| 209 | 1 | `public double kmPx() throws Exception` | Km a pixel of the view. |
| 212 | 1 | `public int level() throws Exception` | The plane's level (MapFrame), or -1 on the globe. |
| 215 | 1 | `public int tier() throws Exception` | The globe's tier (GlobeFrame). |
| 218 | 1 | `public boolean pictureAsked() throws Exception` | Whether this globe's picture has been asked for. |
| 221 | 1 | `public boolean globeDrawn() throws Exception` | Whether the globe has an image of its own drawn. |
| 224 | 1 | `public long drawn() throws Exception` | The frames the map has drawn. |
| 227 | 1 | `public List<Deposit> icons() throws Exception` | The deposits the FAR view's icons are drawn from, and those the middle views' dots are. |
| 228 | 1 | `public List<Deposit> dots() throws Exception` |  |
| 231 | 7 | `public List<Deposit> wanted() throws Exception` | The deposits a search of its own finds for the view as it stands, the world read here. |
| 240 | 4 | `public List<Deposit> drawnIcons() throws Exception` | ...and those the view draws. |
| 246 | 1 | `public void month() throws Exception` | A month played and the page redrawn, as the clock does it. |
| 249 | 1 | `public static int workerPriority() throws Exception` | The priority the map's worker runs its jobs at. |
| 252 | 1 | `public void close() throws Exception` | The window closed. |
| 254 | 13 | `public static List<long[]> offerTypes(ham.citybuildersim.CityLand land, List<ham.citybuildersim.LandParcel> parcels)` |  |
| 269 | 66 | `public static java.util.Map<String, Boolean> readLifecycle() throws Exception` | The handoff itself, with the reading and returning queues driven independently. |
| 337 | 42 | `private static java.util.Map<String, Boolean> queuePressure() throws Exception` | Pointer motion while a disk read is held retains one queued job, whose input is the latest when it starts. |
| 380 | 6 | `private static void runRead(Runnable job) throws Exception` |  |
| 388 | 12 | `public void coldReads() throws Exception` | Cold MWT2 input memories, with the world's file not read by this setup. |
| 401 | 1 | `private javafx.scene.canvas.Canvas canvas() throws Exception` |  |
| 403 | 4 | `private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y)` |  |
| 408 | 8 | `public void hoverPlot(long x, long y) throws Exception` |  |
| 417 | 3 | `public void exitPointer() throws Exception` |  |
| 421 | 1 | `public boolean hoverVisible() throws Exception` |  |
| 423 | 7 | `public List<String> hoverLines() throws Exception` |  |
| 431 | 1 | `public Object pointAnswer() throws Exception` |  |
| 432 | 1 | `public Object offerAnswer() throws Exception` |  |
| 434 | 7 | `public void showOffer(int id) throws Exception` |  |
| 442 | 1 | `public void closeOffer() throws Exception` |  |
| 443 | 1 | **type** `public record PurchaseState(double cash, int purchased, boolean receipt, Object bought, List<?> card, List<...` |  |
| 444 | 4 | `public PurchaseState purchaseState() throws Exception` |  |
| 449 | 8 | `public void enterOffer() throws Exception` | Enter through the same Scene filter as a real key, including its typing/card routing: pressed and let go, as a key is (the window's fence holds a second press with no release between, TOUR2). |
| 457 | 4 | `public boolean fundingOnly(int id) throws Exception` |  |
| 461 | 4 | `public boolean fundingFor(List<Integer> ids) throws Exception` |  |
| 465 | 3 | `public boolean offerVisible() throws Exception` |  |
| 468 | 1 | `public List<double[]> rings() throws Exception` |  |
| 469 | 1 | `public boolean readPending(String name) throws Exception` |  |
| 471 | 9 | `public void hatch() throws Exception` |  |
| 481 | 1 | `public List<long[]> hatchRuns() throws Exception` |  |
| 483 | 10 | `public void hoverFarGlobe() throws Exception` |  |
| 494 | 26 | `private static java.util.Map<String, Boolean> pinLifecycle() throws Exception` |  |
| 521 | 5 | `private ReplayMode replayMode() throws Exception` |  |
| 527 | 13 | `public void startReplay(ham.citybuildersim.Recording recording) throws Exception` |  |
| 542 | 9 | `public boolean replayHatchMonth(int month) throws Exception` | One real replay step followed by the loader's own island readiness check, in the same FX turn. |
| 552 | 1 | `public boolean replayQuick() throws Exception` |  |
| 553 | 1 | `public void endReplayPin() throws Exception` |  |
| 556 | 3 | `public boolean landOffice() throws Exception` | The real Expand action turns on the land office's cursor and picking path. |
| 560 | 1 | `public boolean blockPickable(long block) throws Exception` |  |
| 561 | 7 | `public boolean pickBlock(long block) throws Exception` |  |
| 568 | 8 | `public boolean draftReady() throws Exception` |  |
| 576 | 1 | `public List<Integer> offerIds() throws Exception` |  |
| 577 | 1 | `public void redrawOffer() throws Exception` |  |

### MWT2c2: the land office's rows through the real click and the real Buy (lines 579-1072)

| line | len | member | says |
|---:|---:|---|---|
| 582 | 1 | `public void coldRows() throws Exception` | The office's rows' answer forgotten as coldReads() forgets the other inputs' (kept apart, so the earlier windows' fixtures stay as they were). |
| 585 | 1 | `public boolean rowsPending() throws Exception` | Whether the office's rows' read is still out. |
| 587 | 1 | **type** `public record RowsRead(Object key, Object ticket)` |  |
| 589 | 6 | `public RowsRead rowsRead() throws Exception` |  |
| 596 | 5 | `private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double...` |  |
| 603 | 8 | `public double[] screenOf(long x, long y) throws Exception` | A plot's middle relative to the map's free left edge, and the free width/height: the panel covers the left, the sidebar the right. |
| 613 | 13 | `public String geometry(long x, long y) throws Exception` | Native candidate coordinates and the actual window/canvas geometry, for a fixture's provenance. |
| 628 | 8 | `public double[] freeBounds() throws Exception` | The panel's real left obstruction and the map's right obstruction, in canvas pixels. |
| 638 | 6 | `public double[] view() throws Exception` | The real plane's centre and scale, to restore a fixture's view after a native pan. |
| 645 | 1 | `public void view(double[] v) throws Exception` |  |
| 648 | 8 | `public void putPlot(long x, long y, double across, double down) throws Exception` | Pan the actual MapView so this plot, rather than invented screen coordinates, occupies the requested pixel. |
| 658 | 1 | `public int officePlace() throws Exception` | The place the office has picked on its side (-1 for none). |
| 661 | 15 | `public void clickPlot(long x, long y) throws Exception` | A real primary press and release on the map canvas over a plot, fired at the canvas through the Scene, so the map's own mouse handlers take it as a click. |
| 678 | 3 | `public void redrawOffice() throws Exception` | (LND1-B) Redraws the Land office panel without leaving map tools or clearing the active pick. |
| 683 | 8 | `public boolean panelOffice() throws Exception` | The land office as the Land button opens it, beside the main map with buying tools active, drawn twice (the first draw lays the sheet that the second draws in). |
| 693 | 1 | `public void coldQuickPicks() throws Exception` | (LND1-B) Forgets the office's quick-picks read so the next draw computes them cold on QUOTES. |
| 696 | 1 | `public boolean quickPicksPending() throws Exception` | (LND1-B) Whether the office's quick-picks read on QUOTES is still out. |
| 699 | 6 | `public RowsRead quickPicksRead() throws Exception` | (LND1-B) The key and ticket of quickPickRead, to test failure non-retry and reopen retry. |
| 707 | 8 | `public boolean settleQuickPicks() throws Exception` | (LND1-B) Waits until quickPickRead and WORKER are both idle. |
| 717 | 10 | `public int quickPickButtonsShown() throws Exception` | (LND1-B) How many "Pick it for me" quick-pick cards are currently visible in the Land office panel. |
| 729 | 1 | `public boolean hasPick() throws Exception` | (LND1-B) Whether the main map currently has an active land pick. |
| 732 | 11 | `public List<String> panelWords() throws Exception` | (LND1-B) Visible label strings inside the Land office panel sheet. |
| 745 | 7 | `public String quickPickWorkerThreadName() throws Exception` | (LND1-B) Name of the worker thread executor backing quickPickRead (must be separate from QUOTES / land-quote). |
| 754 | 3 | `public boolean quickPicksFailed() throws Exception` | (LND1-B) Current panel quickPickRead failure flag (read via reflection so it works before & after mend). |
| 759 | 3 | `public void leaveOfficeNow() throws Exception` | (LND1-B) Leaves the office while quickPickRead is still pending, without waiting for it to finish. |
| 764 | 12 | `public boolean zoomToGlobePicture(boolean farSide) throws Exception` | (LND1-B) Zooms the globe out to its PICTURE tier (and optionally spins to the far side of Earth). |
| 778 | 6 | `public boolean offersDrawnNow() throws Exception` | (LND1-B) Whether the map is currently in an editable tier (not globe PICTURE). |
| 786 | 15 | `public boolean clickFirstQuickPick() throws Exception` | (LND1-B) Clicks the first rendered quick-pick button in the Land office panel. |
| 803 | 12 | `public boolean buyButtonEnabled() throws Exception` | (LND1-B) Whether Your pick currently has an enabled Buy button. |
| 817 | 3 | `public List<Integer> pickIds() throws Exception` | (LND1-B) Active pick parcel ids from MapView. |
| 822 | 3 | `public boolean clickPlotDirect(long x, long y) throws Exception` | (LND1-B) Clicks a plot directly through MapView.clickOnPlot (for multi-square L-shape edit tests). |
| 827 | 15 | `public boolean pressActionStartingWith(String prefix) throws Exception` | (LND1-B) Clicks the first enabled ActionButton inside the Land office panel matching a prefix (e.g. "Buy 2 plots"). |
| 844 | 10 | `public Runnable holdQuickPicksWorker() throws Exception` | (LND1-B) Occupies the dedicated quick-picks worker until the returned Runnable is called (proves hover on QUOTES is not blocked; REV-LND1-B #14). |
| 856 | 3 | `public void onFx(Runnable r) throws Exception` | (LND1-B) Runs an action on the FX thread and redraws the Land office panel cleanly. |
| 861 | 6 | `public List<LandQuickPicks.Pick> quickPicksList() throws Exception` | (LND1-B) Current quick picks returned by MapView.quickPicks() on FX. |
| 869 | 15 | `public List<String> quickPickCardPrices() throws Exception` | (LND1-B) Rendered price labels of visible quick-pick buttons in the Land office panel. |
| 886 | 15 | `public String landRowValue(String label) throws Exception` | (LND1-B) Value text of the visible Your pick row whose left label equals {@code label}. |
| 903 | 19 | `public boolean panelBuyState(boolean cold) throws Exception` | (LND1-B) Checks the Your pick Buy button's state (cold: disabled "Reading ground…", firing buys nothing; warm: enabled "Buy for …"). |
| 924 | 12 | `public boolean pressPanelBuyButton() throws Exception` | (LND1-B) Fires the enabled Your pick Buy button in the Land office panel. |
| 938 | 13 | `public String pickDepositTooltip() throws Exception` | (LND1-B) The tooltip text on the "Deposits" row in Your pick, or null when no deposits row is shown. |
| 953 | 5 | `public static boolean pickSays(String tooltip, String depositTip)` | (LND1-B) Whether Your pick's Deposits tooltip contains this deposit line. |
| 960 | 5 | `public static boolean pickSaysTypes(String tooltip, ham.citybuildersim.Resource r, String words)` | (LND1-B) Whether Your pick's Deposits tooltip has the resource's line end in exactly these type words. |
| 966 | 6 | `public boolean leaveOffice() throws Exception` |  |
| 974 | 1 | `public boolean narrow() throws Exception` | Whether the office is drawn in the panel now, and not in its wide form. |
| 977 | 1 | `public int officeSide() throws Exception` | The side the office shows. |
| 980 | 1 | `public String screen() throws Exception` | The screen the window shows. |
| 983 | 3 | `private static void walk(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each)` | Every node under `n` once - a scroll pane's content is its child through the skin too - each handed to `each`. |
| 987 | 6 | `private static void walk(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each, java.util.Set<javafx.scene.N...` |  |
| 995 | 10 | `public List<String> tooltips() throws Exception` | Every tooltip's words anywhere in the window: what a player would read hovering each thing. |
| 1006 | 8 | `private List<javafx.scene.control.Button> buyPills(ham.citybuildersim.LandParcel p)` |  |
| 1016 | 1 | `public int buyPillCount(ham.citybuildersim.LandParcel p) throws Exception` | How many Buy pills the window draws for an offer. |
| 1019 | 17 | `public boolean officeBuys(ham.citybuildersim.LandParcel p, boolean cold) throws Exception` | The affordable pills and Best N control in the office, including those waiting for the first warm. |
| 1038 | 8 | `public boolean pressBuy(ham.citybuildersim.LandParcel p) throws Exception` | The row Buy pill of an offer pressed: the button the office draws for it, fired as its press does. |
| 1048 | 1 | `public static boolean typed(ham.citybuildersim.LandParcel p, ham.citybuildersim.Resource r)` | Whether an offer holds sites of a resource that has types: the deposits whose tooltip says them. |
| 1054 | 3 | `public static String typedTip(ham.citybuildersim.LandParcel p, ham.citybuildersim.Resource r, long[] counts)` | What a typed deposit of an offer says on its row's tooltip (DepositWords.tip()) with its sites by type `counts`, or while they are still being read (null): "Iron ore: 56 sites, 38.4 Mt - 30 hematite, 26 magnetite" and... |
| 1059 | 1 | `public static boolean rowSays(String tooltip, String depositTip)` | Whether a tooltip is an offer's row's and says this deposit tip: the row's tip has each deposit's on a line of its own. |
| 1062 | 4 | `public static boolean rowSaysTypes(String tooltip, ham.citybuildersim.Resource r, String words)` | Whether a row's tooltip has the resource's line end in exactly these type words: "... |
| 1068 | 1 | `public static String typeWords(ham.citybuildersim.Resource r, long[] byType)` | A typed resource's sites by type in words (LandScreen.typeWords()). |
| 1071 | 1 | `public static String readingTypes()` | What a typed deposit's tooltip says in place of its types until they are read. |

