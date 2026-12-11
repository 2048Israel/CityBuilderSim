# HeadlineRow.java - 109 lines · 7 methods · 0 constants · interface

`ham/citybuildersim/ui/HeadlineRow.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The tiles, side by side: equal shares of the row, except that a tile
> never gets less than its least width - its figure until 0.7.24, the
> widest of its label, its figure and its shortest change line since
> (HeadlineTile) - and the rest share what is left. An HBox gives its
> spare room equally from each child's preferred width, which leaves
> tiles of five different widths; this is the mockups' "flex: 1 1 0"
> with a floor. Its own file since UX2 (a class inside UserInterface
> from 0.7.24 until then), with HeadlineTile, so the window's class did not
> grow with the strip.
> 
> Since UX2 the floor is a tile's width with its shortest line beside
> the figure (HeadlineTile.lined()) while every tile can have it; in a
> row too narrow for that (the laptop's 1,536 window, the right block
> holding Building and Menu) each tile starts from its label and figure
> alone (its least width), the lines are given to the tiles whose line
> costs least first, as far as the room goes, and what is left is
> shared. A line that does not fit is left out, its words in the
> tooltip; the strip never runs off the window.

**Uses:** [HeadlineTile](HeadlineTile.md) (1)

**Used by (1):** [UserInterface](UserInterface.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `private double gap` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 26 | 84 | **type** `final class HeadlineRow extends Pane` | The tiles, side by side: equal shares of the row, except that a tile never gets less than its least width - its figure until 0.7.24, the widest of its label, its figure and its shortest change line since (HeadlineTile... |
| 28 | 1 | `HeadlineRow()` |  |
| 29 | 1 | `HeadlineRow(double gap)` |  |
| 32 | 5 | `void setGap(double gap)` | The gap between the tiles, set at every draw: the layout is asked for only when it moved. |
| 38 | 5 | `protected double computeMinWidth(double height)` |  |
| 44 | 5 | `protected double computePrefWidth(double height)` |  |
| 50 | 5 | `protected double computePrefHeight(double width)` |  |
| 56 | 53 | `protected void layoutChildren()` |  |

