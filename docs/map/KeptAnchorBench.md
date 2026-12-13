# KeptAnchorBench.java - 616 lines · 25 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (61), [KeptScrollReading](KeptScrollReading.md) (7), [KeptBench](KeptBench.md) (4), [FrameBench](FrameBench.md) (2)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 533 | `final List<String> order` |  |
| 534 | `final Label word` |  |
| 535 | `final VBox anchor` |  |
| 536 | `final javafx.scene.layout.Region spacer` |  |
| 537 | `final VBox group` |  |
| 540 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 604 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 27 | `public static List<Result> run() throws Exception` |  |
| 45 | 17 | `private static void firstOverflow(List<Result> results, boolean log) throws Exception` |  |
| 63 | 19 | `private static void clearanceDuringMonth(List<Result> results) throws Exception` |  |
| 83 | 22 | `private static void duplicateArrives(List<Result> results) throws Exception` |  |
| 107 | 23 | `private static void duplicateChanges(List<Result> results) throws Exception` | A changing first alert must not be confused with its old words just above the window. |
| 132 | 46 | `private static void viewportDuplicate(List<Result> results) throws Exception` | A narrower final window can make a formerly ambiguous visible word the unique anchor. |
| 180 | 60 | `private static void bottomEdge(List<Result> results) throws Exception` | The viewport is half open: a surviving word exactly at its foot was never on show. |
| 242 | 26 | `private static void lateLayout(List<Result> results) throws Exception` | The verdict is taken after the Scene's post-layout correction, including a later layout. |
| 269 | 7 | `private static Label row(String text)` |  |
| 277 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception` |  |
| 313 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 351 | 48 | `private static void overflowingWord(List<Result> results) throws Exception` | A Pane outside an ancestor's clip may have a child overflowing back into the visible clip. |
| 401 | 58 | `private static void clippedWord(List<Result> results, boolean overlapping) throws Exception` | An invisible clipped descendant must not anchor, with its parent's bounds overlapping or wholly above the window. |
| 461 | 64 | `private static void disjointClips(List<Result> results) throws Exception` | Separate word/clip overlaps cannot make a word visible through two disjoint ancestor clips. |
| 527 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's full Scene lifecycle, including its post-layout listeners. |
| 532 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 541 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 542 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 545 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 548 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 555 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 556 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 561 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 569 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 612 | 1 | `private static double px(ScrollPane pane)` |  |
| 613 | 3 | `private static void settle(StackPane root) throws Exception` |  |

