# FrameBench.java - 1,000 lines · 120 methods · 1 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (21), [PagePictures](PagePictures.md) (12), [Frame](Frame.md) (9), [UserInterface](UserInterface.md) (7), [Alerts](Alerts.md) (6), [AlertRow](AlertRow.md) (4), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [MapView](MapView.md) (1), [HeadlineTile](HeadlineTile.md) (1), [Kept](Kept.md) (1), [RendererBench](RendererBench.md) (1)

**Used by (16):** [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [BorrowScreenCheck](BorrowScreenCheck.md), [ConsoleBench](ConsoleBench.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FrameCheck](FrameCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NeedsBench](NeedsBench.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [RendererBench](RendererBench.md)

## Sections

| line | section |
|---:|---|
| 68 | · the frame's dials, for the harness to assert against |
| 78 | · readings |
| 386 | · presses |
| 828 | · the alert row (UX3) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 565 | `FrameBench.Press.PRIMARY` |  |
| 565 | `FrameBench.Press.SECONDARY` |  |
| 565 | `FrameBench.Press.FLAG` |  |
| 565 | `FrameBench.Press.CLICK` |  |
| 639 | `FrameBench.Taken.BEFORE` |  |
| 639 | `FrameBench.Taken.AFTER` |  |
| 639 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `FrameBench.ARRIVE_MS` | `600` | How long a page is left after it opens before it is read (ms): its layout, and the map's first tiles. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 37 | `private final Game g` |  |
| 38 | `UserInterface ui` |  |
| 39 | `private Stage stage` |  |
| 513 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 969 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
| 42 | 20 | `public FrameBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 64 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |

### the frame's dials, for the harness to assert against (lines 68-77)

| line | len | member | says |
|---:|---:|---|---|
| 70 | 1 | `public static String ground()` |  |
| 71 | 1 | `public static double panelWidth()` |  |
| 72 | 1 | `public static double gutter()` |  |
| 73 | 1 | `public static double strip()` |  |
| 74 | 1 | `public static double rail()` |  |
| 75 | 1 | `public static String servicesHome()` |  |
| 76 | 1 | `public static List<String> governmentPages()` |  |

### readings (lines 78-385)

| line | len | member | says |
|---:|---:|---|---|
| 81 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 83 | 3 | `<T> T read(Callable<T> c) throws Exception` |  |
| 88 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 91 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 94 | 1 | `public String opensAs() throws Exception` | How a page with this one's form opens: "panel" where it has a narrow form, else "wide". |
| 97 | 1 | `public double[] window() throws Exception` | The window's size, as the stage has it. |
| 100 | 5 | `static double[] box(Node n)` | A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. |
| 107 | 1 | `public double[] groundBox() throws Exception` | The stage's middle, the map's ground: its box. |
| 110 | 1 | `public double[] sheetBox() throws Exception` | The page's sheet: its box, or null while it is put away. |
| 113 | 1 | `public double[] pathBox() throws Exception` | The path line: its box, or null while it is not shown. |
| 116 | 1 | `public double[] stripBox() throws Exception` | The strip across the top: its box. |
| 119 | 1 | `public double[] railBox() throws Exception` | The rail: its box. |
| 122 | 1 | `public boolean dimmed() throws Exception` | Whether the map under the wide sheet is dimmed. |
| 125 | 1 | `public boolean zoomShown() throws Exception` | Whether the zoom stands in the gutter. |
| 128 | 1 | `public double[] zoomBox() throws Exception` | The zoom's box: its column at the stage's bottom right. |
| 130 | 1 | `private MapView map()` |  |
| 133 | 1 | `public boolean grounded() throws Exception` | Whether the land office's map is on the ground (and not in the office's hero). |
| 136 | 1 | `public boolean landTools() throws Exception` | Whether the land office's map has its own head on the ground (the old expanded map). |
| 139 | 7 | `public double[] canvasOnGround() throws Exception` | Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. |
| 148 | 7 | `public boolean canvasInHero() throws Exception` | Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. |
| 156 | 8 | `Node canvas()` |  |
| 166 | 1 | `public double[] view() throws Exception` | The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. |
| 169 | 1 | `public boolean legendShown() throws Exception` | Whether the map's key is out. |
| 172 | 1 | `public long mapFrames() throws Exception` | Frames the map has drawn (MapView.framesDrawn()). |
| 175 | 1 | `public boolean mapPanHeld() throws Exception` | Whether W, A, S or D is held on the map (MapView.panHeld()). |
| 178 | 8 | `public boolean mapIdle(long ms) throws Exception` | Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. |
| 188 | 7 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs, first to last. |
| 197 | 13 | `public List<String> pathWords() throws Exception` | The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). |
| 212 | 1 | `public boolean escapeTakes() throws Exception` | Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. |
| 215 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 218 | 6 | `public double[] scroll() throws Exception` | The page's scroller (the one the frame files, Frame.scroller()): its place in pixels from its top, its run and its window's height, {px, run, window}; null with none. |
| 226 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 237 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 254 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 262 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 279 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 294 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 304 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 322 | 4 | `private static String name(Node n)` |  |
| 328 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 337 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 345 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 363 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 376 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 381 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 384 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 386-827)

| line | len | member | says |
|---:|---:|---|---|
| 388 | 5 | `void act(Runnable r) throws Exception` |  |
| 395 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 398 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 406 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 409 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 411 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 418 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 422 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 429 | 8 | `private void crumbClick(String words)` |  |
| 439 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 442 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 455 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 463 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 466 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 473 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 476 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 479 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 484 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 499 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 507 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 510 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 521 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 534 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 547 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 554 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 565 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 575 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 603 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 624 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 639 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 649 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 714 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 743 | 7 | `void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 752 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 764 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 778 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 786 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 806 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 814 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 826 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |

### the alert row (UX3) (lines 828-1000)

| line | len | member | says |
|---:|---:|---|---|
| 831 | 1 | `public static double markSide()` | The row's dials, for the harness to assert against: a mark's side, its side in the wide sheet's path line, the row's drop under the strip and its gap from what is left of it. |
| 832 | 1 | `public static double wideMarkSide()` |  |
| 833 | 1 | `public static double rowTop()` |  |
| 834 | 1 | `public static double rowLeft()` |  |
| 837 | 1 | `public List<Node> marks() throws Exception` | The row's marks, first to last, the "+N" last where there is one: the same objects from one draw to the next. |
| 840 | 7 | `public List<double[]> markBoxes() throws Exception` | Each mark's box in the window, or null for one that is not shown. |
| 849 | 8 | `public List<String> marksSay() throws Exception` | What the marks stand for, first to last: the kind, whether it is red, how many it counts (the "+N" mark is not in it). |
| 859 | 1 | `public int openAlerts() throws Exception` | How many alerts are open and not put away. |
| 862 | 8 | `public List<String> markLook() throws Exception` | The marks' look, a line a node: what a draw that changes nothing leaves as it was. |
| 872 | 5 | `private Node markOf(Alerts.Kind kind)` | The mark of a kind, by its place in the row. |
| 879 | 1 | `public void mark(Alerts.Kind kind, boolean left) throws Exception` | A kind's mark clicked: opened (left) or put away (right). |
| 882 | 3 | `public void foldMark() throws Exception` | The "+N" mark clicked. |
| 887 | 7 | `public void pointAt(Alerts.Kind kind, boolean on) throws Exception` | The pointer comes onto a kind's mark, or leaves it. |
| 896 | 1 | `public List<String> tipWords() throws Exception` | The card under the pointer: its words in order, or null while none is out. |
| 899 | 1 | `public double[] tipBox() throws Exception` | The card's box, or null while none is out. |
| 902 | 1 | `public List<String> pageWords() throws Exception` | The page's words, in order. |
| 905 | 7 | `public List<List<String>> toasts() throws Exception` | The toasts up, each its words in order. |
| 914 | 8 | `public void undoToast() throws Exception` | The last toast's Undo clicked. |
| 924 | 10 | `public void pageButton(String says) throws Exception` | The page's button that says this, clicked: the nearest node at or above the words with a click of its own. |
| 936 | 1 | `public void change(Runnable r) throws Exception` | The city changed by the model's own hand on the FX thread, and the window drawn. |
| 938 | 5 | `private static List<String> words(Node n)` |  |
| 944 | 9 | `private static void click(Node n, boolean left)` |  |
| 955 | 6 | `static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 962 | 5 | `static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 968 | 4 | `static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 974 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 989 | 11 | `public void shut() throws Exception` | Dispose this bench's scene: its nodes leave the scene, and the window's pumps let go. |

