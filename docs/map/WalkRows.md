# WalkRows.java - 127 lines · 6 methods · 2 constants · interface

`ham/citybuildersim/ui/WalkRows.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> A waterfall of many steps in the panel's width (UX12): one row a step - its name, its bar standing where the running total was before
> it and reaching where it is after, its figure - on one scale down the page, the totals from the zero line.
> 
> <p>WHY. Pieces.waterfall() stands its steps side by side: fourteen of them in 494 px are 35 px each, their names broken mid-word and
> their figures over each other. Beside it, from the same {@link Pieces.Step}s; the columns stay where a page has the width or the
> steps are few.

**Uses:** [Kept](Kept.md) (16), [Pieces](Pieces.md) (9), [Palette](Palette.md) (9)

**Used by (2):** [BankScreen](BankScreen.md), [KeptBench](KeptBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 26 | `WalkRows.NAME` | `168, BAR = 210, LEAST = 2` | What a step's name has, what its bar has, and the least a bar is drawn (px); the figure has what is left of the card. |
| 28 | `WalkRows.GAP` | `8, HEIGHT = 12` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 105 | **type** `final class WalkRows` | A waterfall of many steps in the panel's width (UX12): one row a step - its name, its bar standing where the running total was before it and reaching where it is after, its figure - on one scale down the page, the tot... |
| 30 | 1 | `private WalkRows()` |  |
| 33 | 23 | `static VBox rows(List<Pieces.Step> steps, DoubleFunction<String> figure)` | The steps, one under the other; each a scope keyed by its name, so one that comes or goes shifts no other. |
| 57 | 46 | `private static HBox row(Pieces.Step s, double left, double wide, double zero, DoubleFunction<String> figure)` |  |
| 105 | 6 | `private static String tip(Pieces.Step s, boolean parted, DoubleFunction<String> figure)` | What the column's bars say on hover, said once for the row: the step's own words, or its name and figure, and the parts it is made of. |
| 112 | 9 | `private static Region piece(double wide, String colour)` |  |
| 122 | 5 | `private static void fixed(Region r, double wide)` |  |

