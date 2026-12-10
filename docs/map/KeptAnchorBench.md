# KeptAnchorBench.java - 269 lines · 18 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (29), [KeptBench](KeptBench.md) (4), [KeptScrollReading](KeptScrollReading.md) (1)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 186 | `final List<String> order` |  |
| 187 | `final Label word` |  |
| 188 | `final VBox anchor` |  |
| 189 | `final javafx.scene.layout.Region spacer` |  |
| 190 | `final VBox group` |  |
| 193 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 257 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 19 | `public static List<Result> run() throws Exception` |  |
| 37 | 17 | `private static void firstOverflow(List<Result> results, boolean log)` |  |
| 55 | 19 | `private static void clearanceDuringMonth(List<Result> results)` |  |
| 75 | 22 | `private static void duplicateArrives(List<Result> results)` |  |
| 98 | 7 | `private static Label row(String text)` |  |
| 106 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log)` |  |
| 142 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 180 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's measured lifecycle; the existing 24 fixtures retain their original settle unchanged. |
| 185 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 194 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 195 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 198 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 201 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 208 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 209 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 214 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 222 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 265 | 1 | `private static double px(ScrollPane pane)` |  |
| 266 | 3 | `private static void settle(StackPane root)` |  |

