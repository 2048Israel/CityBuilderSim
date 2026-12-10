# KeptAnchorBench.java - 143 lines · 8 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (25)

**Used by (1):** [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 131 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 17 | `public static List<Result> run()` |  |
| 35 | 17 | `private static void firstOverflow(List<Result> results, boolean log)` |  |
| 53 | 19 | `private static void clearanceDuringMonth(List<Result> results)` |  |
| 73 | 22 | `private static void duplicateArrives(List<Result> results)` |  |
| 96 | 7 | `private static Label row(String text)` |  |
| 104 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log)` |  |
| 139 | 1 | `private static double px(ScrollPane pane)` |  |
| 140 | 3 | `private static void settle(StackPane root)` |  |

