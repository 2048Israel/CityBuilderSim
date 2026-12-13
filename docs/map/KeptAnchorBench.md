# KeptAnchorBench.java - 486 lines · 23 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (49), [KeptScrollReading](KeptScrollReading.md) (5), [KeptBench](KeptBench.md) (4)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 403 | `final List<String> order` |  |
| 404 | `final Label word` |  |
| 405 | `final VBox anchor` |  |
| 406 | `final javafx.scene.layout.Region spacer` |  |
| 407 | `final VBox group` |  |
| 410 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 474 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 25 | `public static List<Result> run() throws Exception` |  |
| 43 | 17 | `private static void firstOverflow(List<Result> results, boolean log) throws Exception` |  |
| 61 | 19 | `private static void clearanceDuringMonth(List<Result> results) throws Exception` |  |
| 81 | 22 | `private static void duplicateArrives(List<Result> results) throws Exception` |  |
| 105 | 23 | `private static void duplicateChanges(List<Result> results) throws Exception` | A changing first alert must not be confused with its old words just above the window. |
| 130 | 46 | `private static void viewportDuplicate(List<Result> results) throws Exception` | A narrower final window can make a formerly ambiguous visible word the unique anchor. |
| 178 | 26 | `private static void lateLayout(List<Result> results) throws Exception` | The verdict is taken after the Scene's post-layout correction, including a later layout. |
| 205 | 7 | `private static Label row(String text)` |  |
| 213 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception` |  |
| 249 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 287 | 48 | `private static void overflowingWord(List<Result> results) throws Exception` | A Pane outside an ancestor's clip may have a child overflowing back into the visible clip. |
| 337 | 58 | `private static void clippedWord(List<Result> results, boolean overlapping) throws Exception` | An invisible clipped descendant must not anchor, with its parent's bounds overlapping or wholly above the window. |
| 397 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's full Scene lifecycle, including its post-layout listeners. |
| 402 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 411 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 412 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 415 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 418 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 425 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 426 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 431 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 439 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 482 | 1 | `private static double px(ScrollPane pane)` |  |
| 483 | 3 | `private static void settle(StackPane root) throws Exception` |  |

