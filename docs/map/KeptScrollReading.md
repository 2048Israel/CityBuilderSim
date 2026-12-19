# KeptScrollReading.java - 158 lines · 12 methods · 0 constants · model

`ham/citybuildersim/KeptScrollReading.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The words a player was reading, measured independently of Kept's scroll hold (KAN1).
> WHY: a pixel-only oracle blesses rows sliding when content above the window changes.

**Used by (9):** [AlertsCheck](AlertsCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptCheck](KeptCheck.md), [SteadyBench](SteadyBench.md), [UiSteadyCheck](UiSteadyCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 17 | `private final ScrollPane pane` |  |
| 18 | `private final Node content` |  |
| 19 | `private final double px, height, window` |  |
| 20 | `private final List<Word> marks` |  |
| 21 | `private final List<Word> beforeWords` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 145 | **type** `public final class KeptScrollReading` | The words a player was reading, measured independently of Kept's scroll hold (KAN1). |
| 15 | 1 | **type** `private record Word(String text, double y, javafx.geometry.Bounds area)` |  |
| 16 | 1 | **type** `private record Anchor(Word before, Word after)` |  |
| 23 | 15 | `private KeptScrollReading(ScrollPane pane)` |  |
| 39 | 1 | `public static KeptScrollReading take(ScrollPane pane)` |  |
| 41 | 16 | `private static javafx.geometry.Bounds readingWindow(ScrollPane pane, Node content)` |  |
| 59 | 7 | `public double expected(ScrollPane now)` | Expected scroll from an independently measured surviving word, clamped to available travel. |
| 68 | 6 | `public String witness(ScrollPane now)` | A surviving unique word and its measured screen coordinates; null when the pixel fallback is all we have. |
| 75 | 19 | `private Anchor anchor(ScrollPane now)` |  |
| 95 | 8 | `public String lost(ScrollPane now, double tolerance)` |  |
| 104 | 4 | `public static double offset(ScrollPane pane)` |  |
| 109 | 4 | `private static double travel(ScrollPane pane)` |  |
| 114 | 5 | `private static List<Word> words(Node content)` |  |
| 120 | 30 | `private static void collect(Node content, Node node, List<Word> result)` |  |
| 151 | 7 | `private static boolean independentText(Text text)` |  |

