# SectorPanel.java - 186 lines · 12 methods · 0 constants · interface

`ham/citybuildersim/ui/SectorPanel.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list, and a business's five pages under its
> five figures.
> 
> <p>WHY. The list is the wide page's own since UX21 (SectorScreen.listBody(): the gate and the shared word said once, a
> row a business with something standing, the rest folded by why) in the panel's column, under Sectors' three tabs and the
> list's four figures. A business's head is the frame's path line, its figures stand in one strip, and its investors' word
> is at the head of the page that scrolls, on every page but Investors, which says it itself. Every figure is the wide
> pages' own ({@link SectorsView#figures}, {@link SectorBooks}, {@link SectorFlow}).

**Uses:** [PanelPieces](PanelPieces.md) (28), [Kept](Kept.md) (25), [SectorScreen](SectorScreen.md) (22), [Palette](Palette.md) (21), [SectorBooks](SectorBooks.md) (9), [Sector](Sector.md) (7), [SectorsView](SectorsView.md) (6), [ChainView](ChainView.md) (2), [Money](Money.md) (2), [Pieces](Pieces.md) (2), [BuildCard](BuildCard.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (1), [StatementView](StatementView.md) (1)

**Used by (2):** [BooksBench](BooksBench.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 41 | THE LIST: the wide page's own (SectorScreen.listBody()) in the panel's column, under the three tabs and the four figures |
| 117 | A BUSINESS: who it is, its four figures, its three pages, and the page on show |
| 170 | WHAT A BUSINESS OWNS (the books' Picture draws the sheet itself: SectorScreen.ownsCard) |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `private final SectorScreen s` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 154 | **type** `final class SectorPanel` | The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list, and a business's five pages under its five figures. |
| 37 | 3 | `SectorPanel(SectorScreen s)` |  |

### THE LIST: the wide page's own (SectorScreen.listBody()) in the panel's column, under the three tabs and the four figures (lines 41-116)

| line | len | member | says |
|---:|---:|---|---|
| 45 | 15 | `void list()` |  |
| 62 | 14 | `void chain()` | The chain's tab: the three tabs and its four figures over its page (SectorScreen.chainBody()) in the panel's column. |
| 78 | 7 | `private Region chainFigures(SectorBooks books, List<Sector> order)` | The chain's four figures: the list's KEPT and LOSING, and what is bought and sold abroad (the wide strip's own). |
| 87 | 4 | `private static PanelPieces.Figure keptFigure(SectorsView.Figures l)` | KEPT, the list's first figure and the chain's. |
| 93 | 4 | `private static PanelPieces.Figure losingFigure(SectorsView.Figures l, int of)` | LOSING, the list's second figure and the chain's. |
| 99 | 10 | `private Region listFigures(SectorBooks books, List<Sector> order)` | The list's four figures: the wide strip's own. |
| 111 | 5 | `private HBox listTools()` | The list's (i). |

### A BUSINESS: who it is, its four figures, its three pages, and the page on show (lines 117-169)

| line | len | member | says |
|---:|---:|---|---|
| 122 | 16 | `void business(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.SectorInvestors si, VBox page, boo...` | The open business's page in its scroller, under what stays. |
| 140 | 17 | `private Region figures(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The four figures of a business: the wide strip's own, in the same words (SectorScreen's keptNote, cashNote, owesFigure and owesWords). |
| 159 | 9 | `private HBox tools(Sector x)` | Under the pages: the door to its buildings on Build, and on a page with a statement the switch, Picture \| Statement on The books and Summary \| Statement on Investors (the blurb is under the name now). |

### WHAT A BUSINESS OWNS (the books' Picture draws the sheet itself: SectorScreen.ownsCard) (lines 170-186)

| line | len | member | says |
|---:|---:|---|---|
| 175 | 1 | **type** `record Line(String name, double amount)` | One line of a side: its name and its figure. |
| 178 | 8 | `static List<Line> owns(SectorBooks.SectorMonth now)` | What a business owns, each part of SectorMonth.totalAssets() that is something, the largest first. |

