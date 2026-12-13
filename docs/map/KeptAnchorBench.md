# KeptAnchorBench.java - 378 lines · 21 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (39), [KeptBench](KeptBench.md) (4), [KeptScrollReading](KeptScrollReading.md) (2)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 295 | `final List<String> order` |  |
| 296 | `final Label word` |  |
| 297 | `final VBox anchor` |  |
| 298 | `final javafx.scene.layout.Region spacer` |  |
| 299 | `final VBox group` |  |
| 302 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 366 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 22 | `public static List<Result> run() throws Exception` |  |
| 40 | 17 | `private static void firstOverflow(List<Result> results, boolean log) throws Exception` |  |
| 58 | 19 | `private static void clearanceDuringMonth(List<Result> results) throws Exception` |  |
| 78 | 22 | `private static void duplicateArrives(List<Result> results) throws Exception` |  |
| 102 | 23 | `private static void duplicateChanges(List<Result> results) throws Exception` | A changing first alert must not be confused with its old words just above the window. |
| 127 | 26 | `private static void lateLayout(List<Result> results) throws Exception` | The verdict is taken after the Scene's post-layout correction, including a later layout. |
| 154 | 7 | `private static Label row(String text)` |  |
| 162 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception` |  |
| 198 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 236 | 51 | `private static void clippedWord(List<Result> results) throws Exception` | A clipped descendant must not become the reading anchor while its Region is above the window. |
| 289 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's full Scene lifecycle, including its post-layout listeners. |
| 294 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 303 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 304 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 307 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 310 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 317 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 318 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 323 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 331 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 374 | 1 | `private static double px(ScrollPane pane)` |  |
| 375 | 3 | `private static void settle(StackPane root) throws Exception` |  |

