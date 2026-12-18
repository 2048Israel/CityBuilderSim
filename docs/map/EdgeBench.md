# EdgeBench.java - 467 lines · 40 methods · 2 constants · interface

`ham/citybuildersim/ui/EdgeBench.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them
> against its plot, and the toasts against the bottom console.
> WHY. Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and sometimes outside, which is
> unprofessional". UX22's pictures found a chart's flag words cut at its right edge ("Bough...", "Bought $3.22B...", a mark's "ba")
> and the toast "The bank failed, and the city took it over" over the console's figures; neither can be seen off the window.

**Uses:** [FrameBench](FrameBench.md) (33), [BottomConsole](BottomConsole.md) (19), [TimeChart](TimeChart.md) (14), [PagePictures](PagePictures.md) (6), [ChartBench](ChartBench.md) (5), [ChartModel](ChartModel.md) (4), [UserInterface](UserInterface.md) (4), [YearBook](YearBook.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [GamePrefs](GamePrefs.md) (2), [CityNeeds](CityNeeds.md) (2), [BuildTiles](BuildTiles.md) (2), [BuildAdvice](BuildAdvice.md) (2), [DecisionLog](DecisionLog.md) (1), [Palette](Palette.md) (1), [Notice](Notice.md) (1), [Game](Game.md) (1), [SummaryScreen](SummaryScreen.md) (1), [Frame](Frame.md) (1)

**Used by (4):** [BorrowScreenCheck](BorrowScreenCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [MapBench](MapBench.md), [PanelPagesCheck](PanelPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 204 | · the console's wings (UXE1; Jerus's 1928 city, 2026-12-04) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `EdgeBench.BY_HAND_MONTHS` | `120, BAND_LATE = 3` | The months of byHand()'s chart; its second band starts BAND_LATE before the last, too near the edge for its name. |
| 151 | `EdgeBench.CROWN` | `BottomConsole.CROWN` | The console's shell's height unfolded (BottomConsole.CROWN): what the toasts stand over where it reaches them. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 14 | 454 | **type** `public final class EdgeBench` | The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them against its plot, and the toasts against the bottom console. |
| 15 | 1 | `private EdgeBench()` |  |
| 18 | 1 | `private static javafx.scene.layout.Region stagePane(FrameBench b)` | The stage the toasts and the console stand in: the toasts' own parent (UserInterface's stagePane). |
| 21 | 1 | **type** `public record Word(String what, String text, String whole, double at, double x, double y, double w, double h)` | One word a chart drew: what it belongs to ("flag", "mark", "band"), the words drawn ("" for a bare flag) and the whole, its stem's x, and its box on the canvas. |
| 24 | 1 | **type** `public record Chart(String key, double left, double right, double width, double height, double r, List<Word...` | One chart on show: its key, its plot's left and right edges, its canvas, its flag lane's scale, and its words. |
| 27 | 13 | `public static List<Chart> charts(FrameBench b) throws Exception` | Every chart on show in the window, as its last frame drew it. |
| 50 | 9 | `public static Chart byHand(double width, String words) throws Exception` | A big chart made by hand, `width` wide, over months 1 to BY_HAND_MONTHS shown whole, and drawn once: one line, a recession band mid-plot (room for its name) and one starting BAND_LATE months before the end (none), the... |
| 64 | 6 | `public static int[] byHandTip(double width, String words) throws Exception` | byHand()'s chart drawn, and its flag's pennant read as the pointer finds it (UXE1, the review's N1): {the flag's month, 1 if its pennant is turned to the left, the month the pointer at the pennant's tip finds or -1}. |
| 72 | 14 | `private static TimeChart handChart(double width, String words)` | byHand()'s chart, made and drawn once, on the FX thread. |
| 88 | 6 | `public static double[][] placeFlagWords(double[] xs, double[] ws, double left, double right, double r)` | The placement the charts draw by, for the check's own flags: {drawn, mirrored, x} each (TimeChart.placeFlagWords()). |
| 96 | 3 | `public static double[] flagDials()` | The chart's dials the check asserts against: {EDGE_PAD, FLAG_WORDS_GAP, PENNANT, WORDS_OFF}. |
| 101 | 10 | `public static List<double[]> toasts(FrameBench b) throws Exception` | Each toast on show: its box in the window {x, y, w, h}. |
| 113 | 3 | `public static double[] console(FrameBench b) throws Exception` | The console's shell in the window {x, y, w, h}, or null while it is not on show. |
| 118 | 3 | `public static double[] consoleCard(FrameBench b) throws Exception` | The console's open card in the window, or null while none is. |
| 123 | 3 | `public static void consoleOpen(FrameBench b, String surface) throws Exception` | The console's card opened, as its door does ("quick", "lenses", "money-left"...), or closed (null). |
| 128 | 1 | `public static boolean consoleFolded(FrameBench b) throws Exception` | Whether the console stands folded; fold() turns it. |
| 131 | 1 | `public static void consoleFold(FrameBench b) throws Exception` | The console folded or unfolded, as its knob does. |
| 134 | 3 | `public static double[] stage(FrameBench b) throws Exception` | The stage the toasts stand in (the window's middle, right of the rail and under the strip): its box in the window {x, y, w, h}. |
| 139 | 7 | `public static double[] toastColumn(FrameBench b) throws Exception` | The toasts' corner in the window: its left edge's x (the widest toast's) and its right edge's (UserInterface.TOAST_WIDTH, TOAST_RIGHT). |
| 148 | 1 | `public static double toastsLifted(FrameBench b) throws Exception` | How far over the stage's foot the toasts stand lifted (UserInterface.toastsLifted()). |
| 154 | 8 | `public static void raise(FrameBench b, ham.citybuildersim.Notice notice) throws Exception` | The stack cleared and one toast up as a notice's is, kept: its notice taken off it (a redraw leaves it) and its fade stopped (the check outlasts TOAST_SECONDS). |
| 169 | 25 | `public static List<String> frameCuts(FrameBench b) throws Exception` | The words cut in the frame every screen shares - the strip, the rail, the needs bar, the alerts' row, the console and the toasts - each a line: a control drawing less than its words (its own ellipsis, or nothing where... |
| 196 | 7 | `static String cutOf(Node n)` | A control's words as drawn where they are less than its own (its ellipsis, or nothing where not even that fits), else null. |

### the console's wings (UXE1; Jerus's 1928 city, 2026-12-04) (lines 204-467)

| line | len | member | says |
|---:|---:|---|---|
| 207 | 7 | `public static void quickOn(FrameBench b, boolean left) throws Exception` | Quick build in the left wing (or the right) and the city's paper in the other, the console drawn again (the player's wing chooser). |
| 216 | 3 | `public static void quickAs(FrameBench b, List<String> advice, List<String> last) throws Exception` | Quick build with these kinds as the advice's picks and as YOUR LAST (null: the city's own), drawn again (BottomConsole.quickAs()). |
| 220 | 6 | `private static List<ham.citybuildersim.BuildingsTemplate> kinds(FrameBench b, List<String> names)` |  |
| 228 | 14 | `public static List<String> tiledKinds(FrameBench b) throws Exception` | The player's kinds (not a sector's) that Build has a tile for in this city, in the templates' order: what quick build can show. |
| 244 | 1 | `public static int[] quickShown(FrameBench b) throws Exception` | What quick build's wing shows: {the advice's tiles, YOUR LAST's tiles} (BottomConsole.quickShown()). |
| 247 | 7 | `public static List<double[]> wings(FrameBench b) throws Exception` | The two wings' boxes in the window, the left's then the right's, while the console is unfolded. |
| 256 | 3 | **type** `public record DebtFit(double scale, double pixel, double boxWidth, double minimum, int full, double room, i...` | UXE3: actual figure minima and allocations at the fit boundary, on each tested device grid. |
| 260 | 65 | `public static List<DebtFit> debtFitThresholds(FrameBench b) throws Exception` |  |
| 326 | 4 | `private static void debtFitSize(BottomConsole c, double width)` |  |
| 331 | 5 | `private static void debtFitResize(BottomConsole c, double width)` |  |
| 337 | 7 | `private static List<javafx.scene.layout.Region> debtCells(BottomConsole c)` |  |
| 345 | 4 | `private static double debtRoom(BottomConsole c)` |  |
| 350 | 3 | `private static long debtRoomPixels(BottomConsole c, double scale)` |  |
| 354 | 7 | `private static boolean debtHasRate(BottomConsole c)` |  |
| 371 | 45 | `public static List<String> wingFaults(FrameBench b) throws Exception` | What the console's wings hold that stands where it must not, each a line, none when clean: a word, an icon or a control past its own wing's left or right edge, an icon or control over words that are not its own, or wo... |
| 421 | 12 | `private static javafx.geometry.Bounds ink(javafx.scene.text.Text t)` | A word's ink in the scene: its glyphs' box (VISUAL bounds), not its line's (LOGICAL, the font's ascent and descent beside them): a chooser 16 px tall on a 12 px caption line reaches the line box of the figure's captio... |
| 435 | 4 | `private static boolean inside(Node n, Node in)` | Whether n stands in (or is) the node `in`. |
| 441 | 5 | `private static String named(Node n)` | A node as a fault names it: a word by its words, a control by what it says to a reader, else its kind. |
| 447 | 3 | `private static String at(javafx.geometry.Bounds s)` |  |
| 452 | 9 | `public static void picture(FrameBench b, java.io.File file) throws Exception` | The window as it stands, written to `file` as a PNG (PagePictures.png()). |
| 463 | 4 | `private static boolean scrolled(Node n)` | Whether a node stands in a scroller, which shows only part of what it holds. |

