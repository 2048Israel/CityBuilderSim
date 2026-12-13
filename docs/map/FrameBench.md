# FrameBench.java - 1,460 lines · 150 methods · 2 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (40), [Frame](Frame.md) (13), [PagePictures](PagePictures.md) (12), [UserInterface](UserInterface.md) (9), [AlertRow](AlertRow.md) (8), [Arrival](Arrival.md) (7), [KeptScrollReading](KeptScrollReading.md) (6), [Kept](Kept.md) (6), [Alerts](Alerts.md) (6), [MapView](MapView.md) (4), [HeadlineTile](HeadlineTile.md) (3), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [KeptAnchorBench](KeptAnchorBench.md) (1), [Notice](Notice.md) (1), [RendererBench](RendererBench.md) (1)

**Used by (32):** [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourBench](FirstHourBench.md), [FrameCheck](FrameCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RendererBench](RendererBench.md), [SingleEdgesBench](SingleEdgesBench.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 70 | · the frame's dials, for the harness to assert against |
| 80 | · readings |
| 641 | · presses |
| 1250 | · the alert row (UX3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 967 | `FrameBench.Press.PRIMARY` |  |
| 967 | `FrameBench.Press.SECONDARY` |  |
| 967 | `FrameBench.Press.FLAG` |  |
| 967 | `FrameBench.Press.CLICK` |  |
| 1061 | `FrameBench.Taken.BEFORE` |  |
| 1061 | `FrameBench.Taken.AFTER` |  |
| 1061 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `FrameBench.ARRIVE_MS` | `600` | The longest a page is left after a press before it is read (ms): its layout, and the map's first tiles; it is read sooner once still (Arrival, SSP1). |
| 757 | `FrameBench.BUSY_FX_MS` | `300` | How long workHeld() keeps the FX thread busy before the first job's reply (ms): longer than a look, so one queues behind it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `private final Game g` |  |
| 40 | `UserInterface ui` |  |
| 41 | `private Stage stage` |  |
| 915 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 34 | 1427 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
| 44 | 20 | `public FrameBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 66 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |

### the frame's dials, for the harness to assert against (lines 70-79)

| line | len | member | says |
|---:|---:|---|---|
| 72 | 1 | `public static String ground()` |  |
| 73 | 1 | `public static double panelWidth()` |  |
| 74 | 1 | `public static double gutter()` |  |
| 75 | 1 | `public static double strip()` |  |
| 76 | 1 | `public static double rail()` |  |
| 77 | 1 | `public static String servicesHome()` |  |
| 78 | 1 | `public static List<String> governmentPages()` |  |

### readings (lines 80-640)

| line | len | member | says |
|---:|---:|---|---|
| 83 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 85 | 3 | `<T> T read(Callable<T> c) throws Exception` |  |
| 90 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 93 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 96 | 1 | `public String opensAs() throws Exception` | How a page with this one's form opens: "panel" where it has a narrow form, else "wide": the frame's own rule (Frame.narrowPage), which since UX23 also takes Policy's areas into the panel (Frame.policyPanel). |
| 99 | 1 | `public double[] window() throws Exception` | The window's size, as the stage has it. |
| 102 | 5 | `static double[] box(Node n)` | A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. |
| 109 | 1 | `public double[] groundBox() throws Exception` | The stage's middle, the map's ground: its box. |
| 112 | 1 | `public double[] sheetBox() throws Exception` | The page's sheet: its box, or null while it is put away. |
| 115 | 1 | `public double[] pathBox() throws Exception` | The path line: its box, or null while it is not shown. |
| 118 | 1 | `public double[] stripBox() throws Exception` | The strip across the top: its box. |
| 121 | 1 | `public double[] railBox() throws Exception` | The rail: its box. |
| 124 | 1 | `public boolean dimmed() throws Exception` | Whether the map under the wide sheet is dimmed. |
| 127 | 1 | `public boolean zoomShown() throws Exception` | Whether the zoom stands in the gutter. |
| 130 | 1 | `public double[] zoomBox() throws Exception` | The zoom's box: its column at the stage's bottom right. |
| 132 | 1 | `private MapView map()` |  |
| 135 | 1 | `public boolean grounded() throws Exception` | Whether the land office's map is on the ground (and not in the office's hero). |
| 138 | 1 | `public boolean landTools() throws Exception` | Whether the land office's map has its own head on the ground (the old expanded map). |
| 141 | 7 | `public double[] canvasOnGround() throws Exception` | Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. |
| 150 | 7 | `public boolean canvasInHero() throws Exception` | Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. |
| 158 | 8 | `Node canvas()` |  |
| 168 | 1 | `public double[] view() throws Exception` | The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. |
| 171 | 1 | `public boolean legendShown() throws Exception` | Whether the map's key is out. |
| 174 | 1 | `public long mapFrames() throws Exception` | Frames the map has drawn (MapView.framesDrawn()). |
| 177 | 1 | `public boolean mapPanHeld() throws Exception` | Whether W, A, S or D is held on the map (MapView.panHeld()). |
| 180 | 8 | `public boolean mapIdle(long ms) throws Exception` | Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. |
| 190 | 7 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs, first to last. |
| 199 | 13 | `public List<String> pathWords() throws Exception` | The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). |
| 214 | 1 | `public boolean escapeTakes() throws Exception` | Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. |
| 217 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 220 | 6 | `public double[] scroll() throws Exception` | The page's scroller (the one the frame files, Frame.scroller()): its place in pixels from its top, its run and its window's height, {px, run, window}; null with none. |
| 228 | 3 | `public ham.citybuildersim.KeptScrollReading scrollReading() throws Exception` | Independent word-position oracle for a real month, whose alerts may also change (KAN1). |
| 232 | 3 | `public boolean holdsWords(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception` |  |
| 237 | 1 | **type** `public record WordHold(String lost, String witness)` | The same independent law, with a surviving word required by a caused monthly fixture. |
| 239 | 3 | `public WordHold wordsHeld(ham.citybuildersim.KeptScrollReading before, double tolerance) throws Exception` |  |
| 244 | 1 | **type** `public record ReorderHold(boolean fixed, boolean visible, boolean held, boolean ordered, boolean restored, ...` | Native section 13 control: same-height descendant reorder on the actual Frame scroller, no model month. |
| 246 | 60 | `public ReorderHold descendantReorder() throws Exception` |  |
| 308 | 15 | `private void nativePulses(Scene on, Runnable change) throws Exception` | Two actual shown-Scene post-layout pulses, not the stageless benchmark or manual layout. |
| 328 | 19 | `public Object[] wordsAtTop() throws Exception` | The first unique words in the page's window and the page's height under them, px. |
| 349 | 17 | `public double under(String said, double near) throws Exception` | Height under an unambiguous surviving text in the matching band, px; NaN if absent or repeated (KAN1). |
| 368 | 13 | `private static List<Object[]> wordTops(Node content)` | Every visible label's and lone text's words on the page, with its top in the page, {words, y}. |
| 383 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 394 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 411 | 9 | `public List<String> feet() throws Exception` | The strip's six feet, in the order figures() lists them: the colour of the 2 px foot an open alert gives the figure, "" for none (UX23). |
| 422 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 430 | 15 | `public String treasury() throws Exception` | The visible Treasury figure in the strip, read as drawn without refreshing the header. |
| 447 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 464 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 479 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 489 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 507 | 4 | `private static String name(Node n)` |  |
| 513 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 522 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 530 | 54 | `public Object[] fittingBoundary(double shorten) throws Exception` | A fitting native page: real routed End, then only the window becomes shorter, under the existing hold. |
| 586 | 12 | `private static double[] fittingShot(ScrollPane pane, Node content, Label word, Node target)` | Read the real viewport/content/word transforms, independently of vvalue-to-pixel and Places helpers. |
| 600 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 618 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 631 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 636 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 639 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 641-1249)

| line | len | member | says |
|---:|---:|---|---|
| 643 | 5 | `void act(Runnable r) throws Exception` |  |
| 650 | 1 | `public void arrive() throws Exception` | The wait for a page after a press: until it is still, at most ARRIVE_MS (Arrival, SSP1; it was a fixed ARRIVE_MS). |
| 657 | 1 | **type** `public record Wait(long ms, String word, long replied, long arrived)` | One of Arrival's waits in its check: the ms it took (said, not judged: a clock's figure is Timing's), the word the page showed as it ended, and two ticks of one counter, the work's last reply's as it put that word (0 ... |
| 660 | 1 | **type** `public record WorkHeld(Wait held, Wait chained, Wait pictured, String failed)` | Arrival's check (REV-SSP1 2 and its re-checks): a held job's wait, a chained job's, a planet's picture's, and the failure of a wait whose work never came back (null if none). |
| 663 | 3 | **type** `public interface Picture` | A planet's picture made for workHeld() without the Earth: `make` run as its making, `told` as those who asked are told after it, and `done` on its maker once it is done (FrameCheck's, through GlobePicture's making). |
| 664 | 1 | `void make(Runnable make, Runnable told, Runnable done)` _(in FrameBench.Picture)_ |  |
| 675 | 80 | `public WorkHeld workHeld(long holdMs, int mostMs, int limitMs, Picture picture) throws Exception` | A job handed to a worker of the interface waits for holdMs, its thread WAITING as EarthData's read waits, then puts its word on a label of the page; Arrival's wait, mostMs at most once the work is back, is read (Wait). |
| 760 | 4 | `private static void busyFx()` | workHeld()'s work ending: the FX thread made busy for BUSY_FX_MS, and half that waited, so the wait's next look queues behind it and ahead of the reply. |
| 766 | 6 | `private static void chainedReply(MapView.Worker w, long holdMs, Runnable put)` | workHeld()'s reply, on the FX thread: it hands the worker a second job, held holdMs / 2, whose own reply is `put`. |
| 774 | 6 | `private static Runnable put(Label word, AtomicLong tick, AtomicLong replied)` | workHeld()'s last reply, on the FX thread: the word put on the page, and the tick it was put at. |
| 782 | 5 | `private Wait waitFor(Label word, AtomicLong tick, AtomicLong replied, int mostMs, int limitMs) throws Exception` | Arrival's wait as workHeld() reads it: its ms, the tick of its end taken as it returns, then the page's word. |
| 788 | 7 | `private static void pause(long ms)` |  |
| 797 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 800 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 808 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 811 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 813 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 820 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 824 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 831 | 8 | `private void crumbClick(String words)` |  |
| 841 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 844 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 857 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 865 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 868 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 875 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 878 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 881 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 886 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 901 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 909 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 912 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 923 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 936 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 949 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 956 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 967 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 977 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 1005 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 1030 | 14 | `public long[] toastMoving(int mostMs) throws Exception` | A toast's timer as Arrival reads it (SCT1): the animations playing with one toast raised, in its hold; those Arrival counts as moving the page then; once the toast is off the stack (pushed off by a newer one, or clear... |
| 1046 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 1061 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 1071 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 1136 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 1165 | 7 | `void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 1174 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 1186 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 1200 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 1208 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 1228 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 1236 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 1248 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |

### the alert row (UX3) (lines 1250-1460)

| line | len | member | says |
|---:|---:|---|---|
| 1253 | 1 | `public static double markSide()` | The row's dials, for the harness to assert against: a mark's height (the row's band), its least width, its height in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. |
| 1254 | 1 | `public static double markWidth()` |  |
| 1255 | 1 | `public static double wideMarkSide()` |  |
| 1256 | 1 | `public static double compactMarkSide()` |  |
| 1257 | 1 | `public static double rowTop()` |  |
| 1258 | 1 | `public static double rowLeft()` |  |
| 1259 | 1 | `public static double groupGap()` |  |
| 1260 | 1 | `public static double rowGap()` |  |
| 1263 | 1 | `public List<Node> marks() throws Exception` | The row's marks, first to last, the chip of ambers last where there is one: the same objects from one draw to the next. |
| 1266 | 7 | `public List<double[]> markBoxes() throws Exception` | Each mark's box in the window, or null for one that is not shown. |
| 1275 | 7 | `public List<String> marksSay() throws Exception` | What the marks stand for, first to last: the kind, whether it is red, how many it counts (the chip of ambers is not in it). |
| 1284 | 7 | `public List<String> chipSays() throws Exception` | The alerts the chip stands for, by kind and tone, in the row's order. |
| 1293 | 1 | `public List<String> chipNames() throws Exception` | The names the chip lists, as it lists them. |
| 1296 | 1 | `public int openAlerts() throws Exception` | How many alerts are open and not put away. |
| 1299 | 8 | `public List<String> markLook() throws Exception` | The marks' look, a line a node: what a draw that changes nothing leaves as it was. |
| 1309 | 5 | `private Node markOf(Alerts.Kind kind)` | The mark of a kind, by its place in the row. |
| 1316 | 1 | `public void mark(Alerts.Kind kind, boolean left) throws Exception` | A kind's mark clicked: its card opens (left) or it is put away (right). |
| 1319 | 1 | `public Alerts.Kind cardKind() throws Exception` | The kind whose card is open, or null. |
| 1322 | 3 | `public void chipMark() throws Exception` | The chip of ambers clicked. |
| 1327 | 6 | `public void pressMap() throws Exception` | A press on the map, where no mark and no card is: the card goes. |
| 1335 | 1 | `public List<String> tipWords() throws Exception` | The card a mark opened: its words in order, or null while none is out. |
| 1338 | 1 | `public double[] tipBox() throws Exception` | The card's box, or null while none is out. |
| 1341 | 10 | `public boolean pressCard(String starts) throws Exception` | A label of the card, pressed itself (its title, a button): false with none that starts so. |
| 1354 | 1 | `public List<String> pageWords() throws Exception` | The page's words, in order. |
| 1357 | 6 | `public void raiseToast(Notice notice) throws Exception` | A real toast posted without navigating or advancing this fresh window's city. |
| 1365 | 7 | `public List<List<String>> toasts() throws Exception` | The toasts up, each its words in order. |
| 1374 | 8 | `public void undoToast() throws Exception` | The last toast's Undo clicked. |
| 1384 | 10 | `public void pageButton(String says) throws Exception` | The page's button that says this, clicked: the nearest node at or above the words with a click of its own. |
| 1396 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand on the FX thread, and the window drawn. |
| 1398 | 5 | `private static List<String> words(Node n)` |  |
| 1404 | 9 | `private static void click(Node n, boolean left)` |  |
| 1415 | 6 | `static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 1422 | 5 | `static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 1428 | 4 | `static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1434 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 1449 | 11 | `public void shut() throws Exception` | Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. |

