# HeadlineTile.java - 235 lines · 17 methods · 2 constants · interface

`ham/citybuildersim/ui/HeadlineTile.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its
> area's colour on the top row with its (i), and under it the figure with its change line beside it, the longest of its
> wordings that fits, or none. Its least width is the wider of its label and its figure, which are never cut; lined() is its
> width with the shortest wording beside the figure, which HeadlineRow gives every tile while the row has the room for all.
> A figure with a shorter wording (Headline.shorter, TOUR1: the first rate's "first rate in ~37 months" and "in ~37 months")
> is measured by its shorter, and the longer is drawn only where it stands with the shortest line beside it: the longer
> takes no tile's line, and no window's strip is wider for it.
> 
> WHY its own file (UX2): a class inside UserInterface from UP2 until then; the strip's two rows and the line that yields
> grew it, and the window's class was not to grow with the frame.

**Uses:** [Alerts](Alerts.md) (15), [Kept](Kept.md) (3), [Palette](Palette.md) (2), [AlertRow](AlertRow.md) (1)

**Used by (7):** [AlertsBench](AlertsBench.md), [FirstHourBench](FirstHourBench.md), [FrameBench](FrameBench.md), [HeadlineRow](HeadlineRow.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [UserInterface](UserInterface.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 36 | `HeadlineTile.Tile.TREASURY` |  |
| 36 | `HeadlineTile.Tile.POPULATION` |  |
| 36 | `HeadlineTile.Tile.GDP` |  |
| 36 | `HeadlineTile.Tile.INFLATION` |  |
| 36 | `HeadlineTile.Tile.OUT_OF_WORK` |  |
| 36 | `HeadlineTile.Tile.POLICY_RATE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `HeadlineTile.ABOUT` | `Collections.unmodifiableMap(new EnumMap<>(Map.ofEntries(Map.entry(Alerts.Kind...` | Which tile each kind of alert is about, the one place it is said: the figure the tile prints is the figure the alert's line is about (the treasury's month for its cash, the budget and the government's wealth; the year... |
| 53 | `HeadlineTile.FOOT` | `"alert.foot"` | The key a tile's (or the treasury block's) foot colour is kept under in its properties, "" for none: what a check reads. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 87 | `private final Label label` |  |
| 88 | `private final HBox labelRow` |  |
| 89 | `private final Label figure` |  |
| 91 | `private final Label shorter` | The figure's shorter wording, drawn in its place where the tile has not the room for the longer (Headline.shorter). |
| 92 | `private final List<Label> changes` |  |
| 94 | `private javafx.scene.Node info` | The (i) in the label's row, or null for a tile with none. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 203 | **type** `final class HeadlineTile extends Region` | One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its area's colour on the top row with its (i), and under it the figure with its change line beside it,... |
| 36 | 1 | **type** `enum Tile` | The strip's six figures, the treasury's block among them: what an alert can be about (UX23). |
| 56 | 11 | `static String footOf(Alerts.View view, Tile tile)` | The foot under a tile: red where an alert on the row is about it and any of them is red, amber where only ambers are, "" where none is open (a put-away alert is not on the row). |
| 69 | 12 | `static String stateOf(Alerts.View view, Tile tile)` | The word an open alert gives the treasury's line ("high net wealth", "low net wealth"): the first alert about it on the row (red before amber), its title's state where it has one, else the kind's own; "" for a tile th... |
| 83 | 3 | `static String edge(String side, String foot)` | A border's four sides for a tile's colour with a foot under it: top, right, bottom, left. |
| 100 | 9 | `HeadlineTile()` | A tile's parts, made once (UP2): the picture is told its figures by set() at every draw, as the People page's Mirror is, and its parts are its own (made with new, never through Kept). |
| 117 | 28 | `void set(Headline t, javafx.scene.Node more)` | The tile told what it shows: its label, figure and change wordings set (a label whose words are the same is not laid out again), the (i) put in or taken out of the label's row. |
| 146 | 8 | `private double shortest()` |  |
| 156 | 3 | `private double beside(double wide)` | The room the change line takes beside the figure: its gap and its width, none for a tile with no line. |
| 160 | 3 | `private double changeHeight()` |  |
| 165 | 3 | `protected double computeMinWidth(double height)` | The least width: the label and the figure, which are never cut (the line beside the figure is left out first). |
| 170 | 3 | `private double least()` | The figure's width as the tile is measured: its shorter wording's where it has one. |
| 175 | 3 | `double linedLonger()` | The width with the figure's longer wording and its shortest line beside it: lined() for a tile whose figure has one wording. |
| 180 | 3 | `private boolean whole(double w)` | Whether the figure's longer wording is drawn in a width: where it stands with the shortest line beside it, or it is the only wording. |
| 185 | 4 | `double lined()` | The width with its shortest line beside the figure: what HeadlineRow gives every tile when the row has the room. |
| 190 | 5 | `protected double computePrefWidth(double height)` |  |
| 196 | 3 | `protected double computeMinHeight(double width)` |  |
| 200 | 4 | `protected double computePrefHeight(double width)` |  |
| 205 | 30 | `protected void layoutChildren()` |  |

