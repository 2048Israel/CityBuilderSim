# FrameBench.java - 862 lines · 97 methods · 1 constants · interface

`ham/citybuildersim/ui/FrameBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail
> button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed from outside.
> 
> <p>WHY. The frame is the window's own layout, so nothing on a scene of its own (KeptBench) can show it, and the walk
> (SteadyBench) holds each page still but never presses Back, Esc or a number key. This bench is SteadyBench's window
> (UserInterface.start at 1920x1080 on a transparent stage off the screen) with the frame's handles: every reading and
> every press runs on the FX thread and is followed by the layout's pulses.

**Uses:** [FollowBench](FollowBench.md) (21), [PagePictures](PagePictures.md) (9), [Frame](Frame.md) (9), [UserInterface](UserInterface.md) (6), [Game](Game.md) (2), [Palette](Palette.md) (2), [ServicesScreen](ServicesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [MapView](MapView.md) (1), [HeadlineTile](HeadlineTile.md) (1), [Kept](Kept.md) (1)

**Used by (3):** [FrameCheck](FrameCheck.md), [MapBench](MapBench.md), [MapHooksCheck](MapHooksCheck.md)

## Sections

| line | section |
|---:|---|
| 67 | · the frame's dials, for the harness to assert against |
| 77 | · readings |
| 382 | · presses |

## Enum constants

| line | constant | says |
|---:|---|---|
| 561 | `FrameBench.Press.PRIMARY` |  |
| 561 | `FrameBench.Press.SECONDARY` |  |
| 561 | `FrameBench.Press.FLAG` |  |
| 561 | `FrameBench.Press.CLICK` |  |
| 635 | `FrameBench.Taken.BEFORE` |  |
| 635 | `FrameBench.Taken.AFTER` |  |
| 635 | `FrameBench.Taken.REDRAW` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `FrameBench.ARRIVE_MS` | `600` | How long a page is left after it opens before it is read (ms): its layout, and the map's first tiles. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private final Game g` |  |
| 37 | `private UserInterface ui` |  |
| 38 | `private Stage stage` |  |
| 509 | `private javafx.geometry.Insets padded` | The page column's padding before the first monthGrowing(), or null before it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 832 | **type** `public final class FrameBench` | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet or the panel, the path line, the keys, the zoom - asked and pressed fro... |
| 41 | 20 | `public FrameBench(Game g) throws Exception` | The game's window on this city, as it lands after a load. |
| 63 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |

### the frame's dials, for the harness to assert against (lines 67-76)

| line | len | member | says |
|---:|---:|---|---|
| 69 | 1 | `public static String ground()` |  |
| 70 | 1 | `public static double panelWidth()` |  |
| 71 | 1 | `public static double gutter()` |  |
| 72 | 1 | `public static double strip()` |  |
| 73 | 1 | `public static double rail()` |  |
| 74 | 1 | `public static String servicesHome()` |  |
| 75 | 1 | `public static List<String> governmentPages()` |  |

### readings (lines 77-381)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 1 | `UserInterface ui()` | The window, for a bench built on this one (MapBench). |
| 82 | 3 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 87 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 90 | 1 | `public String mode() throws Exception` | How the sheet is laid: "ground", "wide", "panel" or "menu" (Frame.modeName()). |
| 93 | 1 | `public double[] window() throws Exception` | The window's size, as the stage has it. |
| 96 | 5 | `private static double[] box(Node n)` | A node's box in the scene: {x, y, width, height}; null when it is not on the scene or not shown. |
| 103 | 1 | `public double[] groundBox() throws Exception` | The stage's middle, the map's ground: its box. |
| 106 | 1 | `public double[] sheetBox() throws Exception` | The page's sheet: its box, or null while it is put away. |
| 109 | 1 | `public double[] pathBox() throws Exception` | The path line: its box, or null while it is not shown. |
| 112 | 1 | `public double[] stripBox() throws Exception` | The strip across the top: its box. |
| 115 | 1 | `public double[] railBox() throws Exception` | The rail: its box. |
| 118 | 1 | `public boolean dimmed() throws Exception` | Whether the map under the wide sheet is dimmed. |
| 121 | 1 | `public boolean zoomShown() throws Exception` | Whether the zoom stands in the gutter. |
| 124 | 1 | `public double[] zoomBox() throws Exception` | The zoom's box: its column at the stage's bottom right. |
| 126 | 1 | `private MapView map()` |  |
| 129 | 1 | `public boolean grounded() throws Exception` | Whether the land office's map is on the ground (and not in the office's hero). |
| 132 | 1 | `public boolean landTools() throws Exception` | Whether the land office's map has its own head on the ground (the old expanded map). |
| 135 | 7 | `public double[] canvasOnGround() throws Exception` | Whether the map's canvas is drawn on the ground (under Frame.ground), and its box there. |
| 144 | 7 | `public boolean canvasInHero() throws Exception` | Whether the map's canvas is in the office's hero (MapView.smallNode()), on the page. |
| 152 | 8 | `private Node canvas()` |  |
| 162 | 1 | `public double[] view() throws Exception` | The map's view: {1 on Earth else 0, a, b, scale, roll} (MapView.replayView()), or null when it is not on the ground. |
| 165 | 1 | `public boolean legendShown() throws Exception` | Whether the map's key is out. |
| 168 | 1 | `public long mapFrames() throws Exception` | Frames the map has drawn (MapView.framesDrawn()). |
| 171 | 1 | `public boolean mapPanHeld() throws Exception` | Whether W, A, S or D is held on the map (MapView.panHeld()). |
| 174 | 8 | `public boolean mapIdle(long ms) throws Exception` | Waits up to this long (ms) for the map's pump to stop (MapView.tick() stops it with nothing to draw); whether it did. |
| 184 | 7 | `public List<String> crumbs() throws Exception` | The words on the path line's crumbs, first to last. |
| 193 | 13 | `public List<String> pathWords() throws Exception` | The words of the path line's buttons and crumbs as drawn, in order (the icon buttons with no words as "·"). |
| 208 | 1 | `public boolean escapeTakes() throws Exception` | Whether the frame takes Esc now (Frame.escapeTakes()), and so the game menu does not open on it. |
| 211 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 214 | 6 | `public double[] scroll() throws Exception` | The page's scroller (the one the frame files, Frame.scroller()): its place in pixels from its top, its run and its window's height, {px, run, window}; null with none. |
| 222 | 9 | `public void scrollTo(double px) throws Exception` | The page's scroller put at this many pixels from its top. |
| 233 | 15 | `public List<String[]> figures() throws Exception` | The strip's six figures: each one's words (its label first), whether it has a click, and its tooltip's text. |
| 250 | 6 | `private static boolean isMoneyBlock(Node n)` | The money block: a box in the strip with TREASURY on it and a click of its own. |
| 258 | 11 | `public List<double[]> stripParts() throws Exception` | The strip's parts, left to right (the clock, the money block, the figures' row, the right block): each {x, y, width, height, least width, wanted width}. |
| 275 | 14 | `public String layers() throws Exception` | The window's layers top down, each one's height with its least, wanted and most (a Region's): the scene, the stack over the window, the root, the strip, the stage's column, the stage (the frame's parent) and each of t... |
| 290 | 8 | `private static void layer(StringBuilder s, String name, Node n)` |  |
| 300 | 17 | `public String stripInsides() throws Exception` | The strip's parts' insides, two levels down, each with its least and wanted widths: what a harness prints when the strip does not fit. |
| 318 | 4 | `private static String name(Node n)` |  |
| 324 | 7 | `public double[] menuBox() throws Exception` | The strip's Menu: its box in the window, or null. |
| 333 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, as the player's resizing does. |
| 341 | 16 | `public List<String> stripRight() throws Exception` | What the strip holds at its right, in order: the words of each part ("Building", the rating, "Menu"...). |
| 359 | 11 | `public List<String> railParts() throws Exception` | The rail's parts: each button's word, and any other node by its class. |
| 372 | 3 | `public boolean rightEdge() throws Exception` | Whether the window has anything at its right edge beside the stage (the construction tab until UX2). |
| 377 | 1 | `public List<String> railKeys() throws Exception` | The rail's keys, top to foot. |
| 380 | 1 | `public String tabOf(String screen) throws Exception` | The screen a rail key opens (UserInterface.replayTabOf() backwards: the tab's home). |

### presses (lines 382-862)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 5 | `private void act(Runnable r) throws Exception` |  |
| 391 | 1 | `public void rail(String key) throws Exception` | A rail button pressed, as the player's click does (its page again closes it). |
| 394 | 6 | `public void key(KeyCode code) throws Exception` | A key pressed on the window, through the scene's filter as the keyboard's are; released after. |
| 402 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed on the window and held (keyUp lets it go): W held while a number key opens a page. |
| 405 | 1 | `public void keyUp(KeyCode code) throws Exception` | A held key let go, through the scene's filter. |
| 407 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 414 | 1 | `public void crumb(String words) throws Exception` | A crumb of the path line clicked, by its words: only a link has a click (the page's own crumb has none). |
| 418 | 6 | `public void crumbThenOpen(String words, String what, String area, String page) throws Exception` | A crumb clicked and, in the same turn of the FX thread, another page opened by its hand: a second navigation before the crumb's deferred scroll has run, as a quick player's or Follow's catch-up makes it. |
| 425 | 8 | `private void crumbClick(String words)` |  |
| 435 | 1 | `public void anotherCity() throws Exception` | Another city, as a load or a founding makes it: the window's state for the old city put away (UserInterface.anotherCity()). |
| 438 | 11 | `public void pathButton(String words) throws Exception` | The path line's button with these words clicked ("Wide", "Back to the panel"), or its first (Back) with null. |
| 451 | 6 | `public void close() throws Exception` | The path line's close (its last button) clicked. |
| 459 | 1 | `public void zoomButton(int which) throws Exception` | One of the zoom's three: 0 in, 1 out, 2 the legend's door. |
| 462 | 5 | `public void menu() throws Exception` | The strip's Menu clicked. |
| 469 | 1 | `public void building() throws Exception` | The strip's building chip clicked: the construction panel opens or folds. |
| 472 | 1 | `public boolean constructionOpen() throws Exception` | Whether the construction panel is open. |
| 475 | 3 | `public void open(String what, String area, String page) throws Exception` | A screen's own open hand run, as its chip does: "finances" area and page, "services" area and page. |
| 480 | 13 | `private void go(String what, String area, String page)` | A page opened by its screen's own hand, on the FX thread: what open() does inside its turn. |
| 495 | 6 | `public void narrow(String screen, boolean on) throws Exception` | The page with a narrow form for the panel (a fixture: no page has one in UX2), or none again. |
| 503 | 1 | `public void redraw() throws Exception` | The page on show drawn again, as the clock does after a month. |
| 506 | 1 | `public void month() throws Exception` | A month played and the page drawn again, as the clock does. |
| 517 | 8 | `public void monthGrowing(double px) throws Exception` | A month played and the page drawn again, the page's content made this many pixels taller at its foot in the same turn (0 takes the growth away): a page a month makes taller, then shorter, whatever the city did (FrameC... |
| 530 | 7 | `public void monthWithHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page this many pixels taller in the same turn (0 puts it back): a page whose window a month makes shorter, as a head above a scroller that gains a line d... |
| 543 | 5 | `public void monthWithLateHead(double px) throws Exception` | A month played and the page drawn again, the path line over the page made this many pixels taller (0 puts it back) only once the first frame after the draw has been laid out: a page whose sizes change after that frame... |
| 550 | 6 | `public void monthGrowingLate(double px) throws Exception` | A month played and the page drawn again, its content made this many pixels taller at its foot (0 takes it away) only once the first frame after the draw has been laid out. |
| 561 | 1 | **type** `public enum Press` | How the bench takes hold of the thumb: the window's press with the first button or the second (the pressed flag is the first's alone), the flag with no press heard, or a press let go at once. |
| 571 | 22 | `public double[] redrawPressedLate(double px, Press how) throws Exception` | The page drawn again in place, no month played; once the first frame after the draw has been laid out, the page scroller's thumb pressed where it stands, then the path line made this many pixels taller, the pointer ne... |
| 599 | 19 | `public double[][] toastComesAndGoes(double down) throws Exception` | A toast raised at this place on the page, then its timer run to its end: never the clock's wait (FrameCheck 13, F3's residue). |
| 620 | 10 | `private static boolean take(ScrollPane sp, Press how)` | The thumb taken hold of: whether it heard the press (or stands pressed, where no press is heard). |
| 635 | 1 | **type** `public enum Taken` | When toastLeavesTaken() has the player take the place: before the toast's timer ends, in its foot's first frame (the toast's own hold waits), or in the first frame of a redraw whose hold still waits, the timer ending ... |
| 645 | 58 | `public double[] toastLeavesTaken(double down, double px, Press how, Taken when) throws Exception` | A toast up, a part of the way down the page; its timer ends and the player takes the place, the thumb taken hold of and never moved or, with no way to take it named, scrolled 40 px on; and once the foot the toast gave... |
| 710 | 27 | `public double[][] monthAfterLostPress(double px) throws Exception` | The thumb pressed with the second button, its release lost as the window loses its focus, then a month played by the keyboard alone: Space starts the clock, its redraw finding the path line this many pixels taller, an... |
| 739 | 7 | `private void focus(boolean on)` | The window given the focus, or its focus taken, as its peer tells it. |
| 748 | 10 | `private Label raise() throws Exception` | A toast raised as a notice's is, its notice taken off it so that a redraw leaves it up. |
| 760 | 12 | `private void pulses(java.util.function.BooleanSupplier step)` | A step in each of the scene's post-layout pulses until it says it is done. |
| 774 | 6 | `private static Node thumb(ScrollPane sp)` | A scroller's vertical thumb. |
| 782 | 18 | `private static void press(Node thumb, Press how, boolean down)` | The thumb pressed or let go of: through the scene's own mouse entry, at the thumb's middle, or its bar's pressed flag alone. |
| 802 | 6 | `private void head(double px)` | The path line over the page made this many pixels taller than its own height. |
| 810 | 10 | `private void late(boolean month, Runnable change) throws Exception` | The month, or none, and the redraw, then the change made in the scene's post-layout pulse of the first frame after them, so the next frame is the first to lay it out. |
| 822 | 1 | `public void cinematic(boolean on) throws Exception` | Replay's cinematic mode on or off (the chrome taken away). |
| 825 | 6 | `private static void click(Node n)` | A click as the mouse makes it: the press and the release through the scene's filters (the frame files the page's scroll at the press), then the click's hand. |
| 832 | 5 | `private static MouseEvent mouse(Node n, javafx.event.EventType<MouseEvent> type, boolean down)` |  |
| 838 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 844 | 13 | `private void settle() throws Exception` | Three pulses and their layout. |
| 859 | 3 | `public void shut() throws Exception` | The stage put away. |

