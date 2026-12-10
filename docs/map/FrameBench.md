# FrameBench.java - 1,247 lines · 140 methods · 2 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (30), [PagePictures](PagePictures.md) (12), [Frame](Frame.md) (10), [AlertRow](AlertRow.md) (8), [UserInterface](UserInterface.md) (7), [Alerts](Alerts.md) (6), [Arrival](Arrival.md) (5), [MapView](MapView.md) (4), [HeadlineTile](HeadlineTile.md) (3), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [Kept](Kept.md) (1), [Notice](Notice.md) (1), [RendererBench](RendererBench.md) (1)

**Used by (29):** [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FrameCheck](FrameCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RendererBench](RendererBench.md), [SingleEdgesBench](SingleEdgesBench.md)

## Sections

| line | section |
|---:|---|
| 69 | · the frame's dials, for the harness to assert against |
| 79 | · readings |
| 465 | · presses |
| 1037 | · the alert row (UX3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 774 | `FrameBench.Press.PRIMARY` |  |
| 774 | `FrameBench.Press.SECONDARY` |  |
| 774 | `FrameBench.Press.FLAG` |  |
| 774 | `FrameBench.Press.CLICK` |  |
| 848 | `FrameBench.Taken.BEFORE` |  |
| 848 | `FrameBench.Taken.AFTER` |  |
| 848 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `FrameBench.ARRIVE_MS` | `600` | The longest a page is left after a press before it is read (ms): its layout, and the map's first tiles; it is read sooner once still (Arrival, SSP1). |
| 579 | `FrameBench.BUSY_FX_MS` | `300` | How long workHeld() keeps the FX thread busy before the first job's reply (ms): longer than a look, so one queues behind it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game g` |  |
| 39 | `UserInterface ui` |  |
| 40 | `private Stage stage` |  |
| 722 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 1215 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
| 43 | 20 | `public FrameBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 65 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |

### the frame's dials, for the harness to assert against (lines 69-78)

| line | len | member | says |
|---:|---:|---|---|
| 71 | 1 | `public static String ground()` |  |
| 72 | 1 | `public static double panelWidth()` |  |
| 73 | 1 | `public static double gutter()` |  |
| 74 | 1 | `public static double strip()` |  |
| 75 | 1 | `public static double rail()` |  |
| 76 | 1 | `public static String servicesHome()` |  |
| 77 | 1 | `public static List<String> governmentPages()` |  |

### readings (lines 79-464)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 84 | 3 | `<T> T read(Callable<T> c) throws Exception` |  |
| 89 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 92 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 95 | 1 | `public String opensAs() throws Exception` | How a page with this one's form opens: "panel" where it has a narrow form, else "wide": the frame's own rule (Frame.narrowPage), which since UX23 also takes Policy's areas into the panel (Frame.policyPanel). |
| 98 | 1 | `public double[] window() throws Exception` | The window's size, as the stage has it. |
| 101 | 5 | `static double[] box(Node n)` | A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. |
| 108 | 1 | `public double[] groundBox() throws Exception` | The stage's middle, the map's ground: its box. |
| 111 | 1 | `public double[] sheetBox() throws Exception` | The page's sheet: its box, or null while it is put away. |
| 114 | 1 | `public double[] pathBox() throws Exception` | The path line: its box, or null while it is not shown. |
| 117 | 1 | `public double[] stripBox() throws Exception` | The strip across the top: its box. |
| 120 | 1 | `public double[] railBox() throws Exception` | The rail: its box. |
| 123 | 1 | `public boolean dimmed() throws Exception` | Whether the map under the wide sheet is dimmed. |
| 126 | 1 | `public boolean zoomShown() throws Exception` | Whether the zoom stands in the gutter. |
| 129 | 1 | `public double[] zoomBox() throws Exception` | The zoom's box: its column at the stage's bottom right. |
| 131 | 1 | `private MapView map()` |  |
| 134 | 1 | `public boolean grounded() throws Exception` | Whether the land office's map is on the ground (and not in the office's hero). |
| 137 | 1 | `public boolean landTools() throws Exception` | Whether the land office's map has its own head on the ground (the old expanded map). |
| 140 | 7 | `public double[] canvasOnGround() throws Exception` | Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. |
| 149 | 7 | `public boolean canvasInHero() throws Exception` | Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. |
| 157 | 8 | `Node canvas()` |  |
| 167 | 1 | `public double[] view() throws Exception` | The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. |
| 170 | 1 | `public boolean legendShown() throws Exception` | Whether the map's key is out. |
| 173 | 1 | `public long mapFrames() throws Exception` | Frames the map has drawn (MapView.framesDrawn()). |
| 176 | 1 | `public boolean mapPanHeld() throws Exception` | Whether W, A, S or D is held on the map (MapView.panHeld()). |
| 179 | 8 | `public boolean mapIdle(long ms) throws Exception` | Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. |
| 189 | 7 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs, first to last. |
| 198 | 13 | `public List<String> pathWords() throws Exception` | The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). |
| 213 | 1 | `public boolean escapeTakes() throws Exception` | Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. |
| 216 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 219 | 6 | `public double[] scroll() throws Exception` | The page's scroller (the one the frame files, Frame.scroller()): its place in pixels from its top, its run and its window's height, {px, run, window}; null with none. |
| 230 | 15 | `public Object[] wordsAtTop() throws Exception` | The first words in the page's window, at or under its top, and the page's height under them, px (GSS1: a place at the foot follows what grows under the words at the window's top, Kept.Places); null with no page or no ... |
| 247 | 13 | `public double under(String said, double near) throws Exception` | The page's height under the visible words that say this, px, of those the nearest to `near` (GSS1); NaN where none say it. |
| 262 | 13 | `private static List<Object[]> wordTops(Node content)` | Every visible label's and lone text's words on the page, with its top in the page, {words, y}. |
| 277 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 288 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 305 | 9 | `public List<String> feet() throws Exception` | The strip's six feet, in the order figures() lists them: the colour of the 2 px foot an open alert gives the figure, "" for none (UX23). |
| 316 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 324 | 15 | `public String treasury() throws Exception` | The visible Treasury figure in the strip, read as drawn without refreshing the header. |
| 341 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 358 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 373 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 383 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 401 | 4 | `private static String name(Node n)` |  |
| 407 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 416 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 424 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 442 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 455 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 460 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 463 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 465-1036)

| line | len | member | says |
|---:|---:|---|---|
| 467 | 5 | `void act(Runnable r) throws Exception` |  |
| 474 | 1 | `public void arrive() throws Exception` | The wait for a page after a press: until it is still, at most ARRIVE_MS (Arrival, SSP1; it was a fixed ARRIVE_MS). |
| 481 | 1 | **type** `public record WorkHeld(long waitedMs, String word, String failed, long chainedMs, String chainedWord, long ...` | Arrival's check (REV-SSP1 2): the ms the wait took, the word the page showed as it ended, the failure of a wait whose work never came back (null if none), and the same two for a job whose reply hands in a second job, ... |
| 484 | 3 | **type** `public interface Picture` | A planet's picture made for workHeld() without the Earth: `make` run as its making, `told` as those who asked are told after it, and `done` on its maker once it is done (FrameCheck's, through GlobePicture's making). |
| 485 | 1 | `void make(Runnable make, Runnable told, Runnable done)` _(in FrameBench.Picture)_ |  |
| 496 | 81 | `public WorkHeld workHeld(long holdMs, int mostMs, int limitMs, Picture picture) throws Exception` | A job handed to a worker of the interface waits for holdMs, its thread WAITING as EarthData's read waits, then puts its word on a label of the page; Arrival's wait, mostMs at most once the work is back, is read: how l... |
| 582 | 4 | `private static void busyFx()` | workHeld()'s work ending: the FX thread made busy for BUSY_FX_MS, and half that waited, so the wait's next look queues behind it and ahead of the reply. |
| 588 | 6 | `private static void chainedReply(MapView.Worker w, Label word, long holdMs)` | workHeld()'s reply, on the FX thread: it hands the worker a second job, held holdMs / 2, whose own reply puts the word. |
| 595 | 7 | `private static void pause(long ms)` |  |
| 604 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 607 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 615 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 618 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 620 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 627 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 631 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 638 | 8 | `private void crumbClick(String words)` |  |
| 648 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 651 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 664 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 672 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 675 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 682 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 685 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 688 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 693 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 708 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 716 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 719 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 730 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 743 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 756 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 763 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 774 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 784 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 812 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 833 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 848 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 858 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 923 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 952 | 7 | `void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 961 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 973 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 987 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 995 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 1015 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 1023 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 1035 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |

### the alert row (UX3) (lines 1037-1247)

| line | len | member | says |
|---:|---:|---|---|
| 1040 | 1 | `public static double markSide()` | The row's dials, for the harness to assert against: a mark's height (the row's band), its least width, its height in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. |
| 1041 | 1 | `public static double markWidth()` |  |
| 1042 | 1 | `public static double wideMarkSide()` |  |
| 1043 | 1 | `public static double compactMarkSide()` |  |
| 1044 | 1 | `public static double rowTop()` |  |
| 1045 | 1 | `public static double rowLeft()` |  |
| 1046 | 1 | `public static double groupGap()` |  |
| 1047 | 1 | `public static double rowGap()` |  |
| 1050 | 1 | `public List<Node> marks() throws Exception` | The row's marks, first to last, the chip of ambers last where there is one: the same objects from one draw to the next. |
| 1053 | 7 | `public List<double[]> markBoxes() throws Exception` | Each mark's box in the window, or null for one that is not shown. |
| 1062 | 7 | `public List<String> marksSay() throws Exception` | What the marks stand for, first to last: the kind, whether it is red, how many it counts (the chip of ambers is not in it). |
| 1071 | 7 | `public List<String> chipSays() throws Exception` | The alerts the chip stands for, by kind and tone, in the row's order. |
| 1080 | 1 | `public List<String> chipNames() throws Exception` | The names the chip lists, as it lists them. |
| 1083 | 1 | `public int openAlerts() throws Exception` | How many alerts are open and not put away. |
| 1086 | 8 | `public List<String> markLook() throws Exception` | The marks' look, a line a node: what a draw that changes nothing leaves as it was. |
| 1096 | 5 | `private Node markOf(Alerts.Kind kind)` | The mark of a kind, by its place in the row. |
| 1103 | 1 | `public void mark(Alerts.Kind kind, boolean left) throws Exception` | A kind's mark clicked: its card opens (left) or it is put away (right). |
| 1106 | 1 | `public Alerts.Kind cardKind() throws Exception` | The kind whose card is open, or null. |
| 1109 | 3 | `public void chipMark() throws Exception` | The chip of ambers clicked. |
| 1114 | 6 | `public void pressMap() throws Exception` | A press on the map, where no mark and no card is: the card goes. |
| 1122 | 1 | `public List<String> tipWords() throws Exception` | The card a mark opened: its words in order, or null while none is out. |
| 1125 | 1 | `public double[] tipBox() throws Exception` | The card's box, or null while none is out. |
| 1128 | 10 | `public boolean pressCard(String starts) throws Exception` | A label of the card, pressed itself (its title, a button): false with none that starts so. |
| 1141 | 1 | `public List<String> pageWords() throws Exception` | The page's words, in order. |
| 1144 | 6 | `public void raiseToast(Notice notice) throws Exception` | A real toast posted without navigating or advancing this fresh window's city. |
| 1152 | 7 | `public List<List<String>> toasts() throws Exception` | The toasts up, each its words in order. |
| 1161 | 8 | `public void undoToast() throws Exception` | The last toast's Undo clicked. |
| 1171 | 10 | `public void pageButton(String says) throws Exception` | The page's button that says this, clicked: the nearest node at or above the words with a click of its own. |
| 1183 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand on the FX thread, and the window drawn. |
| 1185 | 5 | `private static List<String> words(Node n)` |  |
| 1191 | 9 | `private static void click(Node n, boolean left)` |  |
| 1202 | 6 | `static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 1209 | 5 | `static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 1215 | 4 | `static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1221 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 1236 | 11 | `public void shut() throws Exception` | Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. |

