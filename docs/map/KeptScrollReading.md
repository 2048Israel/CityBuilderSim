# KeptScrollReading.java - 93 lines · 8 methods · 0 constants · model

`ham/citybuildersim/KeptScrollReading.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> The words a player was reading, measured independently of Kept's scroll hold (KAN1).
> WHY: a pixel-only oracle blesses rows sliding when content above the window changes.

**Used by (4):** [AlertsCheck](AlertsCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [KeptCheck](KeptCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 16 | `private final ScrollPane pane` |  |
| 17 | `private final Node content` |  |
| 18 | `private final double px, height, window` |  |
| 19 | `private final List<Word> marks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 80 | **type** `public final class KeptScrollReading` | The words a player was reading, measured independently of Kept's scroll hold (KAN1). |
| 15 | 1 | **type** `private record Word(String text, double y)` |  |
| 21 | 13 | `private KeptScrollReading(ScrollPane pane)` |  |
| 35 | 1 | `public static KeptScrollReading take(ScrollPane pane)` |  |
| 38 | 16 | `public double expected(ScrollPane now)` | Expected scroll from an independently measured surviving word, clamped to available travel. |
| 55 | 8 | `public String lost(ScrollPane now, double tolerance)` |  |
| 64 | 4 | `public static double offset(ScrollPane pane)` |  |
| 69 | 4 | `private static double travel(ScrollPane pane)` |  |
| 74 | 5 | `private static List<Word> words(Node content)` |  |
| 80 | 13 | `private static void collect(Node content, Node node, List<Word> result)` |  |

