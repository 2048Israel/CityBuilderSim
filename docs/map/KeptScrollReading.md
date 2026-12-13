# KeptScrollReading.java - 116 lines · 10 methods · 0 constants · model

`ham/citybuildersim/KeptScrollReading.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The words a player was reading, measured independently of Kept's scroll hold (KAN1).
> WHY: a pixel-only oracle blesses rows sliding when content above the window changes.

**Used by (7):** [AlertsCheck](AlertsCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptCheck](KeptCheck.md)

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
| 14 | 103 | **type** `public final class KeptScrollReading` | The words a player was reading, measured independently of Kept's scroll hold (KAN1). |
| 15 | 1 | **type** `private record Word(String text, double y)` |  |
| 16 | 1 | **type** `private record Anchor(Word before, Word after)` |  |
| 23 | 14 | `private KeptScrollReading(ScrollPane pane)` |  |
| 38 | 1 | `public static KeptScrollReading take(ScrollPane pane)` |  |
| 41 | 7 | `public double expected(ScrollPane now)` | Expected scroll from an independently measured surviving word, clamped to available travel. |
| 50 | 6 | `public String witness(ScrollPane now)` | A surviving unique word and its measured screen coordinates; null when the pixel fallback is all we have. |
| 57 | 15 | `private Anchor anchor(ScrollPane now)` |  |
| 73 | 8 | `public String lost(ScrollPane now, double tolerance)` |  |
| 82 | 4 | `public static double offset(ScrollPane pane)` |  |
| 87 | 4 | `private static double travel(ScrollPane pane)` |  |
| 92 | 5 | `private static List<Word> words(Node content)` |  |
| 98 | 18 | `private static void collect(Node content, Node node, List<Word> result)` |  |

