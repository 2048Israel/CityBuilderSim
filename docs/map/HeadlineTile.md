# HeadlineTile.java - 149 lines · 11 methods · 0 constants · interface

`ham/citybuildersim/ui/HeadlineTile.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its
> area's colour on the top row with its (i), and under it the figure with its change line beside it, the longest of its
> wordings that fits, or none. Its least width is the wider of its label and its figure, which are never cut; lined() is its
> width with the shortest wording beside the figure, which HeadlineRow gives every tile while the row has the room for all.
> 
> WHY its own file (UX2): a class inside UserInterface from UP2 until then; the strip's two rows and the line that yields
> grew it, and the window's class was not to grow with the frame.

**Uses:** [Kept](Kept.md) (1)

**Used by (5):** [FrameBench](FrameBench.md), [HeadlineRow](HeadlineRow.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `private final Label label` |  |
| 28 | `private final HBox labelRow` |  |
| 29 | `private final Label figure` |  |
| 30 | `private final List<Label> changes` |  |
| 32 | `private javafx.scene.Node info` | The (i) in the label's row, or null for a tile with none. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 124 | **type** `final class HeadlineTile extends Region` | One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its area's colour on the top row with its (i), and under it the figure with its change line beside it,... |
| 38 | 8 | `HeadlineTile()` | A tile's parts, made once (UP2): the picture is told its figures by set() at every draw, as the People page's Mirror is, and its parts are its own (made with new, never through Kept). |
| 54 | 26 | `void set(Headline t, javafx.scene.Node more)` | The tile told what it shows: its label, figure and change wordings set (a label whose words are the same is not laid out again), the (i) put in or taken out of the label's row. |
| 81 | 8 | `private double shortest()` |  |
| 91 | 3 | `private double beside(double wide)` | The room the change line takes beside the figure: its gap and its width, none for a tile with no line. |
| 95 | 3 | `private double changeHeight()` |  |
| 100 | 3 | `protected double computeMinWidth(double height)` | The least width: the label and the figure, which are never cut (the line beside the figure is left out first). |
| 105 | 4 | `double lined()` | The width with its shortest line beside the figure: what HeadlineRow gives every tile when the row has the room. |
| 110 | 5 | `protected double computePrefWidth(double height)` |  |
| 116 | 3 | `protected double computeMinHeight(double width)` |  |
| 120 | 4 | `protected double computePrefHeight(double width)` |  |
| 125 | 24 | `protected void layoutChildren()` |  |

