# KeptScrollReading.java - 107 lines · 10 methods · 0 constants · model

`ham/citybuildersim/KeptScrollReading.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The words a player was reading, measured independently of Kept's scroll hold (KAN1).
> WHY: a pixel-only oracle blesses rows sliding when content above the window changes.

**Used by (6):** [AlertsCheck](AlertsCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [KeptAnchorBench](KeptAnchorBench.md), [KeptCheck](KeptCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 17 | `private final ScrollPane pane` |  |
| 18 | `private final Node content` |  |
| 19 | `private final double px, height, window` |  |
| 20 | `private final List<Word> marks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 94 | **type** `public final class KeptScrollReading` | The words a player was reading, measured independently of Kept's scroll hold (KAN1). |
| 15 | 1 | **type** `private record Word(String text, double y)` |  |
| 16 | 1 | **type** `private record Anchor(Word before, Word after)` |  |
| 22 | 13 | `private KeptScrollReading(ScrollPane pane)` |  |
| 36 | 1 | `public static KeptScrollReading take(ScrollPane pane)` |  |
| 39 | 7 | `public double expected(ScrollPane now)` | Expected scroll from an independently measured surviving word, clamped to available travel. |
| 48 | 6 | `public String witness(ScrollPane now)` | A surviving unique word and its measured screen coordinates; null when the pixel fallback is all we have. |
| 55 | 13 | `private Anchor anchor(ScrollPane now)` |  |
| 69 | 8 | `public String lost(ScrollPane now, double tolerance)` |  |
| 78 | 4 | `public static double offset(ScrollPane pane)` |  |
| 83 | 4 | `private static double travel(ScrollPane pane)` |  |
| 88 | 5 | `private static List<Word> words(Node content)` |  |
| 94 | 13 | `private static void collect(Node content, Node node, List<Word> result)` |  |

