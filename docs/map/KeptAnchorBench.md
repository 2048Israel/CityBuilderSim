# KeptAnchorBench.java - 1,004 lines · 30 methods · 1 constants · interface

`ham/citybuildersim/ui/KeptAnchorBench.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1).
> WHY: top, middle, foot, ambiguous words and a log's different intent need both sides proved.

**Uses:** [Kept](Kept.md) (91), [FrameBench](FrameBench.md) (14), [KeptScrollReading](KeptScrollReading.md) (12), [KeptBench](KeptBench.md) (4)

**Used by (2):** [FrameBench](FrameBench.md), [KeptCheck](KeptCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `KeptAnchorBench.ROW` | `32` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 921 | `final List<String> order` |  |
| 922 | `final Label word` |  |
| 923 | `final VBox anchor` |  |
| 924 | `final javafx.scene.layout.Region spacer` |  |
| 925 | `final VBox group` |  |
| 928 | `final VBox content` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 992 | **type** `public final class KeptAnchorBench` | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). |
| 14 | 1 | **type** `public record Result(String label, boolean ok)` |  |
| 17 | 40 | `public static List<Result> run() throws Exception` |  |
| 59 | 53 | `private static void partialTop(List<Result> results) throws Exception` | A row already entering through the top stays the anchor when an insertion moves it down. |
| 114 | 59 | `private static void movingContentMinimum(List<Result> results) throws Exception` | Moving a Group's whole coordinate range changes neither a word's logical top nor the reader's offset. |
| 175 | 85 | `private static void tallWord(List<Result> results, double top, String duplicate) throws Exception` | A selected wrapped word's original top stays in its own matching band, however far above the viewport. |
| 262 | 91 | `private static void graphicWords(List<Result> results, String kind) throws Exception` | Real Button skins: captions count once, while visible words anywhere in a graphic remain readable. |
| 355 | 65 | `private static void viewportEdge(List<Result> results, String edge, boolean partial) throws Exception` | Exact viewport tangencies and a one-pixel overlap on each side, with no parent bounds acting as a clip. |
| 421 | 17 | `private static void firstOverflow(List<Result> results, boolean log) throws Exception` |  |
| 439 | 19 | `private static void clearanceDuringMonth(List<Result> results) throws Exception` |  |
| 459 | 22 | `private static void duplicateArrives(List<Result> results) throws Exception` |  |
| 483 | 23 | `private static void duplicateChanges(List<Result> results) throws Exception` | A changing first alert must not be confused with its old words just above the window. |
| 508 | 46 | `private static void viewportDuplicate(List<Result> results) throws Exception` | A narrower final window can make a formerly ambiguous visible word the unique anchor. |
| 556 | 60 | `private static void bottomEdge(List<Result> results) throws Exception` | The viewport is half open: a surviving word exactly at its foot was never on show. |
| 618 | 26 | `private static void lateLayout(List<Result> results) throws Exception` | The verdict is taken after the Scene's post-layout correction, including a later layout. |
| 645 | 7 | `private static Label row(String text)` |  |
| 653 | 34 | `private static void fixture(List<Result> results, double at, boolean below, boolean repeated, boolean log) throws Exception` |  |
| 689 | 36 | `private static void descendantReorder(List<Result> results) throws Exception` | A same-height descendant moves while the top content's bounds do not: the Revenue7109 missing-pulse case. |
| 727 | 48 | `private static void overflowingWord(List<Result> results) throws Exception` | A Pane outside an ancestor's clip may have a child overflowing back into the visible clip. |
| 777 | 58 | `private static void clippedWord(List<Result> results, boolean overlapping) throws Exception` | An invisible clipped descendant must not anchor, with its parent's bounds overlapping or wholly above the window. |
| 837 | 76 | `private static void disjointClips(List<Result> results, boolean touching) throws Exception` | Separate word/clip overlaps cannot make a word visible through two disjoint ancestor clips. |
| 915 | 3 | `private static void benchmarkPasses(StackPane root) throws Exception` | Use the benchmark's full Scene lifecycle, including its post-layout listeners. |
| 920 | 35 | **type** `static final class ReorderFixture` | Shared geometry only; FrameBench drives this through a shown Frame's real native Scene pulses. |
| 929 | 1 | `void reorder()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 930 | 3 | `double y(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 933 | 3 | `double viewportY(ScrollPane pane)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 936 | 7 | `boolean visible()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 943 | 1 | `boolean ordered()` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 944 | 5 | `private static VBox fixed(double height, javafx.scene.Node child)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 949 | 5 | `private static javafx.scene.layout.Region blank(double height)` _(in KeptAnchorBench.ReorderFixture)_ |  |
| 957 | 42 | `private static void pulseOwnership(List<Result> results) throws Exception` | Temporary registration, an existing registration, and the primary error when a post listener throws. |
| 1000 | 1 | `private static double px(ScrollPane pane)` |  |
| 1001 | 3 | `private static void settle(StackPane root) throws Exception` |  |

