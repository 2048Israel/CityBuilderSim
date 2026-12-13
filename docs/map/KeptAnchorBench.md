# KeptAnchorBench.java - 818 lines · 28 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (79), [KeptScrollReading](KeptScrollReading.md) (10), [FrameBench](FrameBench.md) (10), [KeptBench](KeptBench.md) (4)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 735 | `final List<String> order` |  |
| 736 | `final Label word` |  |
| 737 | `final VBox anchor` |  |
| 738 | `final javafx.scene.layout.Region spacer` |  |
| 739 | `final VBox group` |  |
| 742 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 806 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 34 | `public static List<Result> run() throws Exception` |  |
| 53 | 53 | `private static void partialTop(List<Result> results) throws Exception` | A row already entering through the top stays the anchor when an insertion moves it down. |
| 108 | 59 | `private static void movingContentMinimum(List<Result> results) throws Exception` | Moving a Group's whole coordinate range changes neither a word's logical top nor the reader's offset. |
| 169 | 65 | `private static void viewportEdge(List<Result> results, String edge, boolean partial) throws Exception` | Exact viewport tangencies and a one-pixel overlap on each side, with no parent bounds acting as a clip. |
| 235 | 17 | `private static void firstOverflow(List<Result> results, boolean log) throws Exception` |  |
| 253 | 19 | `private static void clearanceDuringMonth(List<Result> results) throws Exception` |  |
| 273 | 22 | `private static void duplicateArrives(List<Result> results) throws Exception` |  |
| 297 | 23 | `private static void duplicateChanges(List<Result> results) throws Exception` | A changing first alert must not be confused with its old words just above the window. |
| 322 | 46 | `private static void viewportDuplicate(List<Result> results) throws Exception` | A narrower final window can make a formerly ambiguous visible word the unique anchor. |
| 370 | 60 | `private static void bottomEdge(List<Result> results) throws Exception` | The viewport is half open: a surviving word exactly at its foot was never on show. |
| 432 | 26 | `private static void lateLayout(List<Result> results) throws Exception` | The verdict is taken after the Scene's post-layout correction, including a later layout. |
| 459 | 7 | `private static Label row(String text)` |  |
| 467 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception` |  |
| 503 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 541 | 48 | `private static void overflowingWord(List<Result> results) throws Exception` | A Pane outside an ancestor's clip may have a child overflowing back into the visible clip. |
| 591 | 58 | `private static void clippedWord(List<Result> results, boolean overlapping) throws Exception` | An invisible clipped descendant must not anchor, with its parent's bounds overlapping or wholly above the window. |
| 651 | 76 | `private static void disjointClips(List<Result> results, boolean touching) throws Exception` | Separate word/clip overlaps cannot make a word visible through two disjoint ancestor clips. |
| 729 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's full Scene lifecycle, including its post-layout listeners. |
| 734 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 743 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 744 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 747 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 750 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 757 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 758 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 763 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 771 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 814 | 1 | `private static double px(ScrollPane pane)` |  |
| 815 | 3 | `private static void settle(StackPane root) throws Exception` |  |
