# MapWaitBench.java - 213 lines · 31 methods · 1 constants · interface

`ham/citybuildersim/ui/MapWaitBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread
> answers, and what the map has asked for and drawn.
> 
> WHY. The map's waits are the screen's thread's: they are seen only in the window, with the map's worker, the planet's picture and the
> screen all reading the planet's data. The stage is transparent and off the screen, as SteadyBench's is.

**Uses:** [MapView](MapView.md) (6), [Deposit](Deposit.md) (6), [DepositMarks](DepositMarks.md) (5), [UserInterface](UserInterface.md) (4), [PagePictures](PagePictures.md) (4), [MapFrame](MapFrame.md) (4), [GlobeFrame](GlobeFrame.md) (3), [Game](Game.md) (2), [FollowBench](FollowBench.md) (1), [Frame](Frame.md) (1), [MapTiles](MapTiles.md) (1)

**Used by (1):** [MapWaitCheck](MapWaitCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `MapWaitBench.ANSWERS_S` | `120` | The screen's thread has stopped answering when it does not run a call in this long (s): far past a slow machine's frame, and only ever waited out by a map that waits. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 31 | `private final Game g` |  |
| 32 | `private final UserInterface ui` |  |
| 33 | `private final Stage stage` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 188 | **type** `public final class MapWaitBench` | The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread answers, and what the map has asked for and drawn. |
| 36 | 1 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 39 | 22 | `public MapWaitBench(Game g) throws Exception` | The game's window on this city as it lands after a load: the map on the ground. |
| 63 | 5 | `public static<T> T fx(Callable<T> c) throws Exception` | Runs on the screen's thread and waits for the answer, ANSWERS_S at most (a TimeoutException): what a map that waits fails. |
| 70 | 8 | `public static boolean answers() throws Exception` | Whether the screen's thread answers. |
| 79 | 1 | `private MapView map()` |  |
| 81 | 5 | `private static Object get(Object of, String field) throws Exception` |  |
| 87 | 1 | `private GlobeFrame globe() throws Exception` |  |
| 90 | 7 | `public boolean open() throws Exception` | Whether the map is over the window on the Earth: its globe made. |
| 99 | 12 | `public boolean settle(boolean held) throws Exception` | Left alone until the worker has nothing to do and has handed back what it did, four looks running: false where it was still at it after ANSWERS_S. |
| 113 | 11 | `public boolean idle() throws Exception` | Left alone until it draws no more - no frame in fifteen of the screen's turns running: false where it was drawing still after ANSWERS_S. |
| 125 | 5 | `private Object call(String method, Class<?>[] kinds, Object...with) throws Exception` |  |
| 132 | 1 | `public void deposits() throws Exception` | Nothing read for the deposits on the worker, and come back: what the map does for what it read, and no more. |
| 135 | 7 | `public boolean ground(long tx, long ty) throws Exception` | A tile's ground out of view asked of the worker: whether it was not in hand. |
| 144 | 4 | `public void opensHere() throws Exception` | The map opened at the view it has (MapView.globeOpens()), its picture not asked for, and a frame drawn. |
| 150 | 1 | `public boolean lacksNothing() throws Exception` | Whether a move's load would leave the view as it stands: it lacks nothing. |
| 153 | 8 | `public void pictureAgain() throws Exception` | The picture to be asked for again by the next frame. |
| 163 | 1 | `public void out() throws Exception` | The map zoomed a notch out, about its middle. |
| 166 | 1 | `public void in() throws Exception` | A notch in. |
| 169 | 1 | `public double kmPx() throws Exception` | Km a pixel of the view. |
| 172 | 1 | `public int level() throws Exception` | The plane's level (MapFrame), or -1 on the globe. |
| 175 | 1 | `public int tier() throws Exception` | The globe's tier (GlobeFrame). |
| 178 | 1 | `public boolean pictureAsked() throws Exception` | Whether this globe's picture has been asked for. |
| 181 | 1 | `public boolean globeDrawn() throws Exception` | Whether the globe has an image of its own drawn. |
| 184 | 1 | `public long drawn() throws Exception` | The frames the map has drawn. |
| 187 | 1 | `public List<Deposit> icons() throws Exception` | The deposits the FAR view's icons are drawn from, and those the middle views' dots are. |
| 188 | 1 | `public List<Deposit> dots() throws Exception` |  |
| 191 | 7 | `public List<Deposit> wanted() throws Exception` | The deposits a search of its own finds for the view as it stands, the world read here. |
| 200 | 4 | `public List<Deposit> drawnIcons() throws Exception` | ...and those the view draws. |
| 206 | 1 | `public void month() throws Exception` | A month played and the page redrawn, as the clock does it. |
| 209 | 1 | `public static int workerPriority() throws Exception` | The priority the map's worker runs its jobs at. |
| 212 | 1 | `public void close() throws Exception` | The window closed. |

