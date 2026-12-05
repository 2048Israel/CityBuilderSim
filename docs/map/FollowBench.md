# FollowBench.java - 930 lines · 34 methods · 14 constants · interface

`ham/citybuildersim/ui/FollowBench.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> The Reenactor on the real window (TR2, 2026-11-09): a city's window made as the game makes it (UserInterface.start on an
> undecorated stage that is invisible and off every screen, laid out at 1600 x 900), and logged events played into it, with
> what each one did read back. {@link #check} gives the findings as {label, "true"/"false"} pairs for a harness to print, and
> must be called on the FX thread; {@link #main} makes a small city of its own in a scratch folder and prints them. {@link #followCheck}
> (ReplayCheck section 10) enters a copy of a recording in the window and follows a sitting logged over it, frame by frame.
> 
> <p>WHY (TR2): the Reenactor fires events into the scene by hand, and whether the scene answers them as it answers a pointer
> - a tab switches on a click, a handler sees the pointer enter, a wheel moves a pane, a key reaches the game's filter - can only
> be known by doing it to the real window. Run: {@code java -cp "target/classes;$(cat target/classpath.txt)"
> ham.citybuildersim.ui.FollowBench}; the exit code is the number of failures.

**Uses:** [InputLog](InputLog.md) (57), [Frame](Frame.md) (25), [UserInterface](UserInterface.md) (22), [ReplayCheck](ReplayCheck.md) (10), [Reenactor](Reenactor.md) (8), [FollowRules](FollowRules.md) (8), [ReplayMode](ReplayMode.md) (7), [GamePrefs](GamePrefs.md) (7), [Game](Game.md) (6), [Recording](Recording.md) (5), [GameFiles](GameFiles.md) (3), [LongPlaytest](LongPlaytest.md) (1), [TempDirs](TempDirs.md) (1), [InputTimeline](InputTimeline.md) (1)

**Used by (32):** [AllChecks](AllChecks.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainPictureCheck](ChainPictureCheck.md), [ChartBench](ChartBench.md), [ConsoleBench](ConsoleBench.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [KeptCheck](KeptCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MapWaitBench](MapWaitBench.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OpeningBench](OpeningBench.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [RendererBench](RendererBench.md), [ReplayCheck](ReplayCheck.md), [ReplayMoveProbe](ReplayMoveProbe.md), [SteadyBench](SteadyBench.md), [TimingCheck](TimingCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md)

## Sections

| line | section |
|---:|---|
| 460 | · a sitting followed in the window |
| 835 | · the copy's clicks and the player's prefs (TR2-G) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 65 | `FollowBench.WIDTH` | `1600` | The window's width the bench lays the scene out at. |
| 68 | `FollowBench.HEIGHT` | `900` | The window's height the bench lays the scene out at. |
| 101 | `FollowBench.DISPLAY_PROPERTY` | `"cbs.display"` | GB5: set on the runs of a machine with no screen (the gate box's, tools/gate-box.sh), it names the display they draw on. |
| 463 | `FollowBench.RAIL_WORDS` | `{ "People", "Policy", "Services", "Bank", "Trade", "Finances", "Sectors" }` | The rail's words the sitting clicks, in the order tried: the first few the window has, whose clicks open different screens. |
| 466 | `FollowBench.LOGGED_MONTHS` | `4` | How many of the recording's months the sitting logs, one after the other from its fourth. |
| 469 | `FollowBench.MONTH_MS` | `2_400` | How long a month lasts in the sitting's own time, ms. |
| 472 | `FollowBench.MENU_MONTH` | `1` | The month of the sitting (counting from 0) in which the player also clicked the rail's Menu. |
| 475 | `FollowBench.REJOIN_MONTH` | `2` | The month of the sitting (counting from 0) in which Follow is stopped and joined again. |
| 478 | `FollowBench.REJOIN_STOP_FRAMES` | `30` | The frames of the rejoin's first stretch: 990 ms into the month, after the click (560 ms) and its SCREEN marker (760 ms). |
| 481 | `FollowBench.REJOIN_END_FRAMES` | `60` | The frames from the month's start to where the rejoin and the run without a stop are compared: 1,980 ms, after the month's last move (1,800 ms). |
| 484 | `FollowBench.FRAME_MS` | `33` | One Follow frame, in ms of the player's time (about 30 a second); the window check steps by it. |
| 487 | `FollowBench.MAX_FRAMES` | `3_000` | The most frames one stretch of stepping may take: a Follow that never gets going ends the check rather than hangs it. |
| 490 | `FollowBench.SITTING_AT` | `1_790_000_000_000L` | The epoch of the sitting's start in its file's name: any, but one no real sitting has. |
| 493 | `FollowBench.GHOST_PX` | `2` | How near, in pixels, the ghost's tip has to be to the logged pointer. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 71 | `private static int failures` | The findings that failed: what a bench prints as the exit code. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 871 | **type** `public final class FollowBench` | The Reenactor on the real window (TR2, 2026-11-09): a city's window made as the game makes it (UserInterface.start on an undecorated stage that is invisible and off every screen, laid out at 1600 x 900), and logged ev... |
| 62 | 1 | `private FollowBench()` |  |
| 77 | 22 | `public static void main(String[] args) throws Exception` | The bench on a small city of its own; {@code args[0]}, if given, is a recording's folder (the copy of one is followed in the window too: {@link #followCheck}). |
| 109 | 9 | `public static String startJavaFx()` | Why JavaFX cannot start here, in a few words, or null when it is up; every display harness starts the toolkit here. |
| 119 | 23 | `private static String start(boolean askAwt)` |  |
| 144 | 5 | `public static<T> T fx(Callable<T> c) throws Exception` | Runs on the FX thread and waits for the answer; an exception in it comes back here. |
| 151 | 15 | `public static List<String[]> check(Game game)` | The findings, on the FX thread, for the city {@code game}: the window is built on it and hidden again at the end. |
| 168 | 8 | `private static Stage invisibleStage()` | A stage as the game's, undecorated, that nobody sees: invisible and off every screen. |
| 178 | 9 | `private static void startWindow(UserInterface ui, Stage stage)` | The interface started on the stage as the game starts it, the city opened and the scene laid out at the bench's size. |
| 189 | 6 | `private static void layout(UserInterface ui)` | The scene's CSS and layout at the bench's size, as a pulse would do them. |
| 196 | 3 | `private static void add(List<String[]> out, String label, boolean ok)` |  |
| 200 | 194 | `private static void run(UserInterface ui, List<String[]> out)` |  |
| 395 | 3 | `private static int code(KeyCode k)` |  |
| 399 | 3 | `private static InputLog.Event key(long ms, boolean down, KeyCode k, String text)` |  |
| 404 | 7 | `private static void sized(javafx.scene.layout.Region n, double w, double h, Pos at, Insets margin)` | A probe node of a fixed size, set in the window's stack at a corner or an edge. |
| 413 | 4 | `private static double[] centre(Node n)` | The scene point at the middle of a node. |
| 419 | 5 | `private static Node railCell(UserInterface ui, String word)` | The rail's button with this word under its icon. |
| 426 | 8 | `private static Node railCellOrNull(UserInterface ui, String word)` | The rail's button with this word under its icon, or null when the rail has none. |
| 436 | 8 | `private static Node menuCell(UserInterface ui)` | The strip's Menu (UX2; the rail's foot until then): the header's label with that word, marked for the ghost to drop. |
| 445 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 451 | 8 | `private static Node clockButton(UserInterface ui)` | The header's play button, the first button in its clock block. |

### a sitting followed in the window (lines 460-834)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 1 | **type** `private record Tab(String word, double[] at, String screen)` | A rail tab the sitting clicks: its word, its middle in the scene, and the screen a click on it opens. |
| 499 | 2 | **type** `private record Plan(int month, long start, Tab tab, long pressMs, long releaseMs, long markerMs, long lastM...` | What one month of the sitting logged, in the sitting's own ms: the click on a tab, its SCREEN marker, the month's last move and the Menu click (-1: none). |
| 503 | 1 | **type** `private record Frame(double t, String screen, String logged, int month, int gameMonth, boolean following, b...` | One frame of Follow in the window: the player's time, what the copy shows, what the log has open and what the ghost does. |
| 512 | 16 | `public static List<String[]> followCheck(Game game, Path recording)` | A sitting followed in the real window, on the FX thread, for the city {@code game}: a copy of the recording's folder (its own input logs left out) gets one synthetic sitting written with the log writer, in which the p... |
| 529 | 218 | `private static void followSitting(Game game, UserInterface ui, Path recording, List<String[]> out) throws Exception` |  |
| 749 | 15 | `private static void copyWithoutLogs(Path from, Path to) throws IOException` | The recording's folder copied to {@code to}, its input logs left out. |
| 766 | 20 | `private static List<Tab> learnTabs(UserInterface ui, int want)` | The first rail tabs the window has, in {@link #RAIL_WORDS}' order, that a click opens a screen of its own from, found by clicking each through the Reenactor. |
| 791 | 11 | `private static double stepTo(UserInterface ui, ReplayMode mode, double from, double to, List<Frame> out)` | Follow stepped by frames from the player's time {@code from} while it is on and the next frame ends by {@code to}: the window stepped by the frame, then laid out as a pulse would, each frame kept. |
| 804 | 4 | `private static Frame firstAtOrAfter(List<Frame> frames, double t)` | The first frame at or after the time, or null. |
| 810 | 7 | `private static Frame lastBefore(List<Frame> frames, double t)` | The last frame before the time, or null. |
| 819 | 5 | `private static List<String> collapsed(List<String> words)` | The list with each run of the same word as one. |
| 826 | 4 | `private static boolean within(Node n, Node ancestor)` | Whether the node is the ancestor or a node inside it. |
| 831 | 3 | `private static boolean near(double[] at, double x, double y)` |  |

### the copy's clicks and the player's prefs (TR2-G) (lines 835-930)

| line | len | member | says |
|---:|---:|---|---|
| 843 | 16 | `public static List<String[]> prefsCheck(Game game, Path recording)` | What the copy's clicks do to the player's prefs, in the real window, on the FX thread, for the city {@code game} (TR2-G, ReplayCheck section 11): the construction tab clicked outside the copy, in it, and outside it ag... |
| 860 | 54 | `private static void prefsSitting(Game game, UserInterface ui, Path recording, List<String[]> out) throws Exception` |  |
| 916 | 6 | `private static void clicked(UserInterface ui, Node target)` | A click the way the scene delivers one to the node's handler: the event the node's onMouseClicked is given. |
| 924 | 6 | `private static void fireMouse(UserInterface ui, Node target, javafx.event.EventType<MouseEvent> type, double x, double y)` | A real mouse event of the viewer's, not the Reenactor's (it is not counted as firing), sent to the node through the scene. |

