# MapWaitBench.java - 162 lines · 24 methods · 1 constants · interface

`ham/citybuildersim/ui/MapWaitBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread
> answers, and what the map has asked for and drawn.
> 
> WHY. The map's waits are the screen's thread's: they are seen only in the window, with the map's worker, the planet's picture and the
> screen all reading the planet's data. The stage is transparent and off the screen, as SteadyBench's is.

**Uses:** [Deposit](Deposit.md) (6), [DepositMarks](DepositMarks.md) (5), [UserInterface](UserInterface.md) (4), [PagePictures](PagePictures.md) (4), [MapView](MapView.md) (4), [MapFrame](MapFrame.md) (4), [GlobeFrame](GlobeFrame.md) (3), [Game](Game.md) (2), [FollowBench](FollowBench.md) (1), [Frame](Frame.md) (1)

**Used by (1):** [MapWaitCheck](MapWaitCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `MapWaitBench.ANSWERS_S` | `120` | The screen's thread has stopped answering when it does not run a call in this long (s): far past a slow machine's frame, and only ever waited out by a map that waits. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private final Game g` |  |
| 31 | `private final UserInterface ui` |  |
| 32 | `private final Stage stage` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 138 | **type** `public final class MapWaitBench` | The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread answers, and what the map has asked for and drawn. |
| 35 | 1 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 38 | 22 | `public MapWaitBench(Game g) throws Exception` | The game's window on this city as it lands after a load: the map on the ground. |
| 62 | 5 | `public static<T> T fx(Callable<T> c) throws Exception` | Runs on the screen's thread and waits for the answer, ANSWERS_S at most (a TimeoutException): what a map that waits fails. |
| 69 | 8 | `public static boolean answers() throws Exception` | Whether the screen's thread answers. |
| 78 | 1 | `private MapView map()` |  |
| 80 | 5 | `private static Object get(Object of, String field) throws Exception` |  |
| 86 | 1 | `private GlobeFrame globe() throws Exception` |  |
| 89 | 7 | `public boolean open() throws Exception` | Whether the map is over the window on the Earth: its globe made. |
| 98 | 12 | `public boolean settle(boolean held) throws Exception` | Left alone until the worker has nothing to do and has handed back what it did, four looks running: false where it was still at it after ANSWERS_S. |
| 112 | 1 | `public void out() throws Exception` | The map zoomed a notch out, about its middle. |
| 115 | 1 | `public void in() throws Exception` | A notch in. |
| 118 | 1 | `public double kmPx() throws Exception` | Km a pixel of the view. |
| 121 | 1 | `public int level() throws Exception` | The plane's level (MapFrame), or -1 on the globe. |
| 124 | 1 | `public int tier() throws Exception` | The globe's tier (GlobeFrame). |
| 127 | 1 | `public boolean pictureAsked() throws Exception` | Whether this globe's picture has been asked for. |
| 130 | 1 | `public boolean globeDrawn() throws Exception` | Whether the globe has an image of its own drawn. |
| 133 | 1 | `public long drawn() throws Exception` | The frames the map has drawn. |
| 136 | 1 | `public List<Deposit> icons() throws Exception` | The deposits the FAR view's icons are drawn from, and those the middle views' dots are. |
| 137 | 1 | `public List<Deposit> dots() throws Exception` |  |
| 140 | 7 | `public List<Deposit> wanted() throws Exception` | The deposits a search of its own finds for the view as it stands, the world read here. |
| 149 | 4 | `public List<Deposit> drawnIcons() throws Exception` | ...and those the view draws. |
| 155 | 1 | `public void month() throws Exception` | A month played and the page redrawn, as the clock does it. |
| 158 | 1 | `public static int workerPriority() throws Exception` | The priority the map's worker runs its jobs at. |
| 161 | 1 | `public void close() throws Exception` | The window closed. |

