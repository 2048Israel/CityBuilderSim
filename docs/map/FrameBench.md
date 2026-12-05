# FrameBench.java - 1,026 lines · 122 methods · 1 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (22), [PagePictures](PagePictures.md) (12), [Frame](Frame.md) (9), [UserInterface](UserInterface.md) (7), [Alerts](Alerts.md) (6), [AlertRow](AlertRow.md) (4), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [MapView](MapView.md) (1), [HeadlineTile](HeadlineTile.md) (1), [Kept](Kept.md) (1), [Notice](Notice.md) (1), [RendererBench](RendererBench.md) (1)

**Used by (20):** [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FrameCheck](FrameCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [RendererBench](RendererBench.md)

## Sections

| line | section |
|---:|---|
| 69 | · the frame's dials, for the harness to assert against |
| 79 | · readings |
| 404 | · presses |
| 846 | · the alert row (UX3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 583 | `FrameBench.Press.PRIMARY` |  |
| 583 | `FrameBench.Press.SECONDARY` |  |
| 583 | `FrameBench.Press.FLAG` |  |
| 583 | `FrameBench.Press.CLICK` |  |
| 657 | `FrameBench.Taken.BEFORE` |  |
| 657 | `FrameBench.Taken.AFTER` |  |
| 657 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `FrameBench.ARRIVE_MS` | `600` | How long a page is left after it opens before it is read (ms): its layout, and the map's first tiles. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game g` |  |
| 39 | `UserInterface ui` |  |
| 40 | `private Stage stage` |  |
| 531 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 994 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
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

### readings (lines 79-403)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 84 | 3 | `<T> T read(Callable<T> c) throws Exception` |  |
| 89 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 92 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 95 | 1 | `public String opensAs() throws Exception` | How a page with this one's form opens: "panel" where it has a narrow form, else "wide". |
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
| 227 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 238 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 255 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 263 | 15 | `public String treasury() throws Exception` | The visible Treasury figure in the strip, read as drawn without refreshing the header. |
| 280 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 297 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 312 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 322 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 340 | 4 | `private static String name(Node n)` |  |
| 346 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 355 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 363 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 381 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 394 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 399 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 402 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 404-845)

| line | len | member | says |
|---:|---:|---|---|
| 406 | 5 | `void act(Runnable r) throws Exception` |  |
| 413 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 416 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 424 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 427 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 429 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 436 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 440 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 447 | 8 | `private void crumbClick(String words)` |  |
| 457 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 460 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 473 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 481 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 484 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 491 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 494 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 497 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 502 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 517 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 525 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 528 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 539 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 552 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 565 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 572 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 583 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 593 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 621 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 642 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 657 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 667 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 732 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 761 | 7 | `void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 770 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 782 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 796 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 804 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 824 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 832 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 844 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |

### the alert row (UX3) (lines 846-1026)

| line | len | member | says |
|---:|---:|---|---|
| 849 | 1 | `public static double markSide()` | The row's dials, for the harness to assert against: a mark's side, its side in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. |
| 850 | 1 | `public static double wideMarkSide()` |  |
| 851 | 1 | `public static double rowTop()` |  |
| 852 | 1 | `public static double rowLeft()` |  |
| 855 | 1 | `public List<Node> marks() throws Exception` | The row's marks, first to last, the "+N" last where there is one: the same objects from one draw to the next. |
| 858 | 7 | `public List<double[]> markBoxes() throws Exception` | Each mark's box in the window, or null for one that is not shown. |
| 867 | 8 | `public List<String> marksSay() throws Exception` | What the marks stand for, first to last: the kind, whether it is red, how many it counts (the "+N" mark is not in it). |
| 877 | 1 | `public int openAlerts() throws Exception` | How many alerts are open and not put away. |
| 880 | 8 | `public List<String> markLook() throws Exception` | The marks' look, a line a node: what a draw that changes nothing leaves as it was. |
| 890 | 5 | `private Node markOf(Alerts.Kind kind)` | The mark of a kind, by its place in the row. |
| 897 | 1 | `public void mark(Alerts.Kind kind, boolean left) throws Exception` | A kind's mark clicked: opened (left) or put away (right). |
| 900 | 3 | `public void foldMark() throws Exception` | The "+N" mark clicked. |
| 905 | 7 | `public void pointAt(Alerts.Kind kind, boolean on) throws Exception` | The pointer comes onto a kind's mark, or leaves it. |
| 914 | 1 | `public List<String> tipWords() throws Exception` | The card under the pointer: its words in order, or null while none is out. |
| 917 | 1 | `public double[] tipBox() throws Exception` | The card's box, or null while none is out. |
| 920 | 1 | `public List<String> pageWords() throws Exception` | The page's words, in order. |
| 923 | 6 | `public void raiseToast(Notice notice) throws Exception` | A real toast posted without navigating or advancing this fresh window's city. |
| 931 | 7 | `public List<List<String>> toasts() throws Exception` | The toasts up, each its words in order. |
| 940 | 8 | `public void undoToast() throws Exception` | The last toast's Undo clicked. |
| 950 | 10 | `public void pageButton(String says) throws Exception` | The page's button that says this, clicked: the nearest node at or above the words with a click of its own. |
| 962 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand on the FX thread, and the window drawn. |
| 964 | 5 | `private static List<String> words(Node n)` |  |
| 970 | 9 | `private static void click(Node n, boolean left)` |  |
| 981 | 6 | `static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 988 | 5 | `static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 994 | 4 | `static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1000 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 1015 | 11 | `public void shut() throws Exception` | Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. |

