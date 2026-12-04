# TradePanel.java - 62 lines · 4 methods · 0 constants · interface

`ham/citybuildersim/ui/TradePanel.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> Trade &amp; the world in the panel (UX12): its six pages in the panel's 560 px. What stays at the top is the tab's five figures in one
> strip of cells, each a door, and its six chips in one row; under them is TradeScreen's own page ({@link TradeScreen#sections}), drawn
> narrow. The long tables - the goods, the partners, a nation's - are the wide page's, one door away.
> 
> <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
> the map beside them (UX1's mockup 5). Nothing here reads the model: a figure is the cell the wide page's strip shows.

**Uses:** [Kept](Kept.md) (10), [PanelPieces](PanelPieces.md) (8), [TradeScreen](TradeScreen.md) (6), [Pieces](Pieces.md) (3), [Palette](Palette.md) (3), [StatementView](StatementView.md) (2), [Icons](Icons.md) (1)

**Used by (1):** [TradeScreen](TradeScreen.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 22 | `private final TradeScreen trade` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 43 | **type** `final class TradePanel` | Trade &amp; the world in the panel (UX12): its six pages in the panel's 560 px. |
| 24 | 1 | `TradePanel(TradeScreen trade)` |  |
| 27 | 13 | `void draw(boolean fresh)` | The page open, put in the window through setPage(). |
| 42 | 10 | `List<PanelPieces.Figure> figures()` | The tab's five, the wide strip's own cells with their figure and note as the panel says them; the currency's says how far it is from parity. |
| 54 | 8 | `private HBox doors()` | The page's (i) and the wide head's door to its lines over the years, at its foot. |

