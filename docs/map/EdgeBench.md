# EdgeBench.java - 160 lines · 17 methods · 1 constants · interface

`ham/citybuildersim/ui/EdgeBench.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them
> against its plot, and the toasts against the bottom console.
> WHY. Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and sometimes outside, which is
> unprofessional". UX22's pictures found a chart's flag words cut at its right edge ("Bough...", "Bought $3.22B...", a mark's "ba")
> and the toast "The bank failed, and the city took it over" over the console's figures; neither can be seen off the window.

**Uses:** [FrameBench](FrameBench.md) (20), [TimeChart](TimeChart.md) (8), [UserInterface](UserInterface.md) (4), [PagePictures](PagePictures.md) (3), [BottomConsole](BottomConsole.md) (1), [Notice](Notice.md) (1)

**Used by (1):** [DrawnEdgeCheck](DrawnEdgeCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 105 | `EdgeBench.CROWN` | `BottomConsole.CROWN` | The console's shell's height unfolded (BottomConsole.CROWN): what the toasts stand over where it reaches them. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 147 | **type** `public final class EdgeBench` | The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them against its plot, and the toasts against the bottom console. |
| 15 | 1 | `private EdgeBench()` |  |
| 18 | 1 | `private static javafx.scene.layout.Region stagePane(FrameBench b)` | The stage the toasts and the console stand in: the toasts' own parent (UserInterface's stagePane). |
| 21 | 1 | **type** `public record Word(String what, String text, String whole, double at, double x, double y, double w, double h)` | One word a chart drew: what it belongs to ("flag", "mark", "band"), the words drawn ("" for a bare flag) and the whole, its stem's x, and its box on the canvas. |
| 24 | 1 | **type** `public record Chart(String key, double left, double right, double width, double height, double r, List<Word...` | One chart on show: its key, its plot's left and right edges, its canvas, its flag lane's scale, and its words. |
| 27 | 13 | `public static List<Chart> charts(FrameBench b) throws Exception` | Every chart on show in the window, as its last frame drew it. |
| 42 | 6 | `public static double[][] placeFlagWords(double[] xs, double[] ws, double left, double right, double r)` | The placement the charts draw by, for the check's own flags: {drawn, mirrored, x} each (TimeChart.placeFlagWords()). |
| 50 | 3 | `public static double[] flagDials()` | The chart's dials the check asserts against: {EDGE_PAD, FLAG_WORDS_GAP, PENNANT, WORDS_OFF}. |
| 55 | 10 | `public static List<double[]> toasts(FrameBench b) throws Exception` | Each toast on show: its box in the window {x, y, w, h}. |
| 67 | 3 | `public static double[] console(FrameBench b) throws Exception` | The console's shell in the window {x, y, w, h}, or null while it is not on show. |
| 72 | 3 | `public static double[] consoleCard(FrameBench b) throws Exception` | The console's open card in the window, or null while none is. |
| 77 | 3 | `public static void consoleOpen(FrameBench b, String surface) throws Exception` | The console's card opened, as its door does ("quick", "lenses", "money-left"...), or closed (null). |
| 82 | 1 | `public static boolean consoleFolded(FrameBench b) throws Exception` | Whether the console stands folded; fold() turns it. |
| 85 | 1 | `public static void consoleFold(FrameBench b) throws Exception` | The console folded or unfolded, as its knob does. |
| 88 | 3 | `public static double[] stage(FrameBench b) throws Exception` | The stage the toasts stand in (the window's middle, right of the rail and under the strip): its box in the window {x, y, w, h}. |
| 93 | 7 | `public static double[] toastColumn(FrameBench b) throws Exception` | The toasts' corner in the window: its left edge's x (the widest toast's) and its right edge's (UserInterface.TOAST_WIDTH, TOAST_RIGHT). |
| 102 | 1 | `public static double toastsLifted(FrameBench b) throws Exception` | How far over the stage's foot the toasts stand lifted (UserInterface.toastsLifted()). |
| 108 | 8 | `public static void raise(FrameBench b, ham.citybuildersim.Notice notice) throws Exception` | The stack cleared and one toast up as a notice's is, kept: its notice taken off it (a redraw leaves it) and its fade stopped (the check outlasts TOAST_SECONDS). |
| 123 | 31 | `public static List<String> frameCuts(FrameBench b) throws Exception` | The words cut in the frame every screen shares - the strip, the rail, the needs bar, the alerts' row, the console and the toasts - each a line: a control drawing less than its words (its own ellipsis, or nothing where... |
| 156 | 4 | `private static boolean scrolled(Node n)` | Whether a node stands in a scroller, which shows only part of what it holds. |

