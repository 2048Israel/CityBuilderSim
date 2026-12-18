# FrameBench.java - 1,574 lines · 157 methods · 2 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (41), [Frame](Frame.md) (15), [PagePictures](PagePictures.md) (12), [UserInterface](UserInterface.md) (9), [AlertRow](AlertRow.md) (8), [Arrival](Arrival.md) (7), [KeptScrollReading](KeptScrollReading.md) (6), [Kept](Kept.md) (6), [Alerts](Alerts.md) (6), [MapView](MapView.md) (4), [HeadlineTile](HeadlineTile.md) (3), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [KeptAnchorBench](KeptAnchorBench.md) (1), [Notice](Notice.md) (1), [RendererBench](RendererBench.md) (1)

**Used by (36):** [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourBench](FirstHourBench.md), [FrameCheck](FrameCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptBench](KeptBench.md), [LaunchNoteBench](LaunchNoteBench.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RendererBench](RendererBench.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [SteadyBench](SteadyBench.md)

## Sections

| line | section |
|---:|---|
| 71 | · the frame's dials, for the harness to assert against |
| 81 | · readings |
| 755 | · presses |
| 1364 | · the alert row (UX3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 1081 | `FrameBench.Press.PRIMARY` |  |
| 1081 | `FrameBench.Press.SECONDARY` |  |
| 1081 | `FrameBench.Press.FLAG` |  |
| 1081 | `FrameBench.Press.CLICK` |  |
| 1175 | `FrameBench.Taken.BEFORE` |  |
| 1175 | `FrameBench.Taken.AFTER` |  |
| 1175 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `FrameBench.ARRIVE_MS` | `600` | The longest a page is left after a press before it is read (ms): its layout, and the map's first tiles; it is read sooner once still (Arrival, SSP1). |
| 871 | `FrameBench.BUSY_FX_MS` | `300` | How long workHeld() keeps the FX thread busy before the first job's reply (ms): longer than a look, so one queues behind it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private final Game g` |  |
| 41 | `UserInterface ui` |  |
| 42 | `private Stage stage` |  |
| 331 | `private final List<Word> visible, all` |  |
| 332 | `private final double top, window, height` |  |
| 1029 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 1540 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
| 45 | 20 | `public FrameBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 67 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |

### the frame's dials, for the harness to assert against (lines 71-80)

| line | len | member | says |
|---:|---:|---|---|
| 73 | 1 | `public static String ground()` |  |
| 74 | 1 | `public static double panelWidth()` |  |
| 75 | 1 | `public static double gutter()` |  |
| 76 | 1 | `public static double strip()` |  |
| 77 | 1 | `public static double rail()` |  |
| 78 | 1 | `public static String servicesHome()` |  |
| 79 | 1 | `public static List<String> governmentPages()` |  |

### readings (lines 81-754)

| line | len | member | says |
|---:|---:|---|---|
| 84 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 86 | 3 | `<T> T read(Callable<T> c) throws Exception` |  |
| 91 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 94 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 97 | 1 | `public String opensAs() throws Exception` | How a page with this one's form opens: "panel" where it has a narrow form, else "wide": the frame's own rule (Frame.narrowPage), which since UX23 also takes Policy's areas into the panel (Frame.policyPanel). |
| 100 | 1 | `public double[] window() throws Exception` | The window's size, as the stage has it. |
| 103 | 5 | `static double[] box(Node n)` | A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. |
| 110 | 1 | `public double[] groundBox() throws Exception` | The stage's middle, the map's ground: its box. |
| 113 | 1 | `public double[] sheetBox() throws Exception` | The page's sheet: its box, or null while it is put away. |
| 116 | 1 | `public double[] pathBox() throws Exception` | The path line: its box, or null while it is not shown. |
| 119 | 1 | `public double[] stripBox() throws Exception` | The strip across the top: its box. |
| 122 | 1 | `public double[] railBox() throws Exception` | The rail: its box. |
| 125 | 1 | `public boolean dimmed() throws Exception` | Whether the map under the wide sheet is dimmed. |
| 128 | 1 | `public boolean zoomShown() throws Exception` | Whether the zoom stands in the gutter. |
| 131 | 1 | `public double[] zoomBox() throws Exception` | The zoom's box: its column at the stage's bottom right. |
| 133 | 1 | `private MapView map()` |  |
| 136 | 1 | `public boolean grounded() throws Exception` | Whether the land office's map is on the ground (and not in the office's hero). |
| 139 | 1 | `public boolean landTools() throws Exception` | Whether the land office's map has its own head on the ground (the old expanded map). |
| 142 | 7 | `public double[] canvasOnGround() throws Exception` | Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. |
| 151 | 7 | `public boolean canvasInHero() throws Exception` | Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. |
| 159 | 8 | `Node canvas()` |  |
| 169 | 1 | `public double[] view() throws Exception` | The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. |
| 172 | 1 | `public boolean legendShown() throws Exception` | Whether the map's key is out. |
| 175 | 1 | `public long mapFrames() throws Exception` | Frames the map has drawn (MapView.framesDrawn()). |
| 178 | 1 | `public boolean mapPanHeld() throws Exception` | Whether W, A, S or D is held on the map (MapView.panHeld()). |
| 181 | 8 | `public boolean mapIdle(long ms) throws Exception` | Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. |
| 191 | 7 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs, first to last. |
| 200 | 13 | `public List<String> pathWords() throws Exception` | The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). |
| 215 | 1 | `public boolean escapeTakes() throws Exception` | Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. |
| 218 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 221 | 3 | `public double[] scroll() throws Exception` | The page's scroller (the one the frame files, Frame.scroller()): {px, run, window height, content height}; null with none. |
| 225 | 4 | `private static double[] scroll(ScrollPane sp)` |  |
| 231 | 3 | `public ham.citybuildersim.KeptScrollReading scrollReading() throws Exception` | Independent word-position oracle for a real month, whose alerts may also change (KAN1). |
| 235 | 3 | `public boolean holdsWords(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception` |  |
| 240 | 1 | **type** `public record WordHold(String lost, String witness)` | The same independent law, with a surviving word required by a caused monthly fixture. |
| 242 | 3 | `public WordHold wordsHeld(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception` |  |
| 247 | 1 | **type** `public record ReorderHold(boolean fixed, boolean visible, boolean held, boolean ordered, boolean restored, ...` | Native section 13 control: same-height descendant reorder on the actual Frame scroller, no model month. |
| 249 | 60 | `public ReorderHold descendantReorder() throws Exception` |  |
| 311 | 15 | `private void nativePulses(Scene on, Runnable change) throws Exception` | Two actual shown-Scene post-layout pulses, not the stageless benchmark or manual layout. |
| 327 | 1 | **type** `private record Word(String text, double y, boolean shown)` |  |
| 330 | 8 | **type** `public static final class WordBand` | Visible candidates and the original text band: uniqueness is checked in the same band before and after. |
| 334 | 3 | `private WordBand(List<Word> visible, List<Word> all, double top, double window, double height)` _(in FrameBench.WordBand)_ |  |
| 340 | 3 | `public WordBand wordsAtTop() throws Exception` | Visible word candidates for the foot proof, in top-to-bottom order; null with no words in view. |
| 344 | 9 | `static WordBand wordsAtTop(ScrollPane sp)` |  |
| 355 | 3 | `public double under(WordBand before) throws Exception` | Growth below the saved visible words, using the same oracle as the foot assertion. |
| 359 | 22 | `static double under(ScrollPane sp, WordBand before)` |  |
| 383 | 2 | **type** `public record FootOracle(String change, double[] before, double[] after, double below, double pixelBefore, ...` | Model-free controls for the foot oracle: real laid-out words and viewport, with their offset deliberately fixed. |
| 386 | 49 | `public static List<FootOracle> footOracleFixtures(double growth, double shorter) throws Exception` |  |
| 437 | 3 | `private static List<Word> wordTops(Node content)` | Matching words retain their original tops, including words outside the owner's viewport. |
| 441 | 44 | `private static List<Word> wordTops(Node content, ScrollPane initial)` |  |
| 486 | 9 | `private static boolean graphicText(javafx.scene.text.Text text)` |  |
| 497 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 508 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 525 | 9 | `public List<String> feet() throws Exception` | The strip's six feet, in the order figures() lists them: the colour of the 2 px foot an open alert gives the figure, "" for none (UX23). |
| 536 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 544 | 15 | `public String treasury() throws Exception` | The visible Treasury figure in the strip, read as drawn without refreshing the header. |
| 561 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 578 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 593 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 603 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 621 | 4 | `private static String name(Node n)` |  |
| 627 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 636 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 644 | 54 | `public Object[] fittingBoundary(double shorten) throws Exception` | A fitting native page: real routed End, then only the window becomes shorter, under the existing hold. |
| 700 | 12 | `private static double[] fittingShot(ScrollPane pane, Node content, Label word, Node target)` | Read the real viewport/content/word transforms, independently of vvalue-to-pixel and Places helpers. |
| 714 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 732 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 745 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 750 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 753 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 755-1363)

| line | len | member | says |
|---:|---:|---|---|
| 757 | 5 | `void act(Runnable r) throws Exception` |  |
| 764 | 1 | `public void arrive() throws Exception` | The wait for a page after a press: until it is still, at most ARRIVE_MS (Arrival, SSP1; it was a fixed ARRIVE_MS). |
| 771 | 1 | **type** `public record Wait(long ms, String word, long replied, long arrived)` | One of Arrival's waits in its check: the ms it took (said, not judged: a clock's figure is Timing's), the word the page showed as it ended, and two ticks of one counter, the work's last reply's as it put that word (0 ... |
| 774 | 1 | **type** `public record WorkHeld(Wait held, Wait chained, Wait pictured, String failed)` | Arrival's check (REV-SSP1 2 and its re-checks): a held job's wait, a chained job's, a planet's picture's, and the failure of a wait whose work never came back (null if none). |
| 777 | 3 | **type** `public interface Picture` | A planet's picture made for workHeld() without the Earth: `make` run as its making, `told` as those who asked are told after it, and `done` on its maker once it is done (FrameCheck's, through GlobePicture's making). |
| 778 | 1 | `void make(Runnable make, Runnable told, Runnable done)` _(in FrameBench.Picture)_ |  |
| 789 | 80 | `public WorkHeld workHeld(long holdMs, int mostMs, int limitMs, Picture picture) throws Exception` | A job handed to a worker of the interface waits for holdMs, its thread WAITING as EarthData's read waits, then puts its word on a label of the page; Arrival's wait, mostMs at most once the work is back, is read (Wait). |
| 874 | 4 | `private static void busyFx()` | workHeld()'s work ending: the FX thread made busy for BUSY_FX_MS, and half that waited, so the wait's next look queues behind it and ahead of the reply. |
| 880 | 6 | `private static void chainedReply(MapView.Worker w, long holdMs, Runnable put)` | workHeld()'s reply, on the FX thread: it hands the worker a second job, held holdMs / 2, whose own reply is `put`. |
| 888 | 6 | `private static Runnable put(Label word, AtomicLong tick, AtomicLong replied)` | workHeld()'s last reply, on the FX thread: the word put on the page, and the tick it was put at. |
| 896 | 5 | `private Wait waitFor(Label word, AtomicLong tick, AtomicLong replied, int mostMs, int limitMs) throws Exception` | Arrival's wait as workHeld() reads it: its ms, the tick of its end taken as it returns, then the page's word. |
| 902 | 7 | `private static void pause(long ms)` |  |
| 911 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 914 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 922 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 925 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 927 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 934 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 938 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 945 | 8 | `private void crumbClick(String words)` |  |
| 955 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 958 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 971 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 979 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 982 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 989 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 992 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 995 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 1000 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 1015 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 1023 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 1026 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 1037 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 1050 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 1063 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 1070 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 1081 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 1091 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 1119 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 1144 | 14 | `public long[] toastMoving(int mostMs) throws Exception` | A toast's timer as Arrival reads it (SCT1): the animations playing with one toast raised, in its hold; those Arrival counts as moving the page then; once the toast is off the stack (pushed off by a newer one, or clear... |
| 1160 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 1175 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 1185 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 1250 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 1279 | 7 | `void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 1288 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 1300 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 1314 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 1322 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 1342 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 1350 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 1362 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |

### the alert row (UX3) (lines 1364-1574)

| line | len | member | says |
|---:|---:|---|---|
| 1367 | 1 | `public static double markSide()` | The row's dials, for the harness to assert against: a mark's height (the row's band), its least width, its height in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. |
| 1368 | 1 | `public static double markWidth()` |  |
| 1369 | 1 | `public static double wideMarkSide()` |  |
| 1370 | 1 | `public static double compactMarkSide()` |  |
| 1371 | 1 | `public static double rowTop()` |  |
| 1372 | 1 | `public static double rowLeft()` |  |
| 1373 | 1 | `public static double groupGap()` |  |
| 1374 | 1 | `public static double rowGap()` |  |
| 1377 | 1 | `public List<Node> marks() throws Exception` | The row's marks, first to last, the chip of ambers last where there is one: the same objects from one draw to the next. |
| 1380 | 7 | `public List<double[]> markBoxes() throws Exception` | Each mark's box in the window, or null for one that is not shown. |
| 1389 | 7 | `public List<String> marksSay() throws Exception` | What the marks stand for, first to last: the kind, whether it is red, how many it counts (the chip of ambers is not in it). |
| 1398 | 7 | `public List<String> chipSays() throws Exception` | The alerts the chip stands for, by kind and tone, in the row's order. |
| 1407 | 1 | `public List<String> chipNames() throws Exception` | The names the chip lists, as it lists them. |
| 1410 | 1 | `public int openAlerts() throws Exception` | How many alerts are open and not put away. |
| 1413 | 8 | `public List<String> markLook() throws Exception` | The marks' look, a line a node: what a draw that changes nothing leaves as it was. |
| 1423 | 5 | `private Node markOf(Alerts.Kind kind)` | The mark of a kind, by its place in the row. |
| 1430 | 1 | `public void mark(Alerts.Kind kind, boolean left) throws Exception` | A kind's mark clicked: its card opens (left) or it is put away (right). |
| 1433 | 1 | `public Alerts.Kind cardKind() throws Exception` | The kind whose card is open, or null. |
| 1436 | 3 | `public void chipMark() throws Exception` | The chip of ambers clicked. |
| 1441 | 6 | `public void pressMap() throws Exception` | A press on the map, where no mark and no card is: the card goes. |
| 1449 | 1 | `public List<String> tipWords() throws Exception` | The card a mark opened: its words in order, or null while none is out. |
| 1452 | 1 | `public double[] tipBox() throws Exception` | The card's box, or null while none is out. |
| 1455 | 10 | `public boolean pressCard(String starts) throws Exception` | A label of the card, pressed itself (its title, a button): false with none that starts so. |
| 1468 | 1 | `public List<String> pageWords() throws Exception` | The page's words, in order. |
| 1471 | 6 | `public void raiseToast(Notice notice) throws Exception` | A real toast posted without navigating or advancing this fresh window's city. |
| 1479 | 7 | `public List<List<String>> toasts() throws Exception` | The toasts up, each its words in order. |
| 1488 | 8 | `public void undoToast() throws Exception` | The last toast's Undo clicked. |
| 1498 | 10 | `public void pageButton(String says) throws Exception` | The page's button that says this, clicked: the nearest node at or above the words with a click of its own. |
| 1510 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand on the FX thread, and the window drawn. |
| 1512 | 5 | `private static List<String> words(Node n)` |  |
| 1518 | 9 | `private static void click(Node n, boolean left)` |  |
| 1529 | 6 | `static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 1536 | 5 | `static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 1542 | 4 | `static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1548 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 1563 | 11 | `public void shut() throws Exception` | Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. |

