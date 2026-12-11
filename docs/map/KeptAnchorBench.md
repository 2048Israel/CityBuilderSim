# KeptAnchorBench.java - 323 lines · 19 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (33), [KeptBench](KeptBench.md) (4), [KeptScrollReading](KeptScrollReading.md) (1)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 240 | `final List<String> order` |  |
| 241 | `final Label word` |  |
| 242 | `final VBox anchor` |  |
| 243 | `final javafx.scene.layout.Region spacer` |  |
| 244 | `final VBox group` |  |
| 247 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 311 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 20 | `public static List<Result> run() throws Exception` |  |
| 38 | 17 | `private static void firstOverflow(List<Result> results, boolean log)` |  |
| 56 | 19 | `private static void clearanceDuringMonth(List<Result> results)` |  |
| 76 | 22 | `private static void duplicateArrives(List<Result> results)` |  |
| 99 | 7 | `private static Label row(String text)` |  |
| 107 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log)` |  |
| 143 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 181 | 51 | `private static void clippedWord(List<Result> results) throws Exception` | A clipped descendant must not become the reading anchor while its Region is above the window. |
| 234 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's measured lifecycle; the existing 24 fixtures retain their original settle unchanged. |
| 239 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 248 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 249 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 252 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 255 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 262 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 263 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 268 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 276 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 319 | 1 | `private static double px(ScrollPane pane)` |  |
| 320 | 3 | `private static void settle(StackPane root)` |  |

