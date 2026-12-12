# TradePanel.java - 47 lines · 3 methods · 0 constants · interface

`ham/citybuildersim/ui/TradePanel.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Trade &amp; the world in the panel (UX12): its four pages (UX22; six until then) in the panel's 560 px. Nothing stays at the top: each page
> opens with its own verdict and four figures, and the Overview's four doors take the place of the tab strip (the path line over the panel
> is the way back); under them is TradeScreen's own page ({@link TradeScreen#sections}), drawn narrow. The long tables - the goods, the
> partners, a nation's, the month's statement - are the wide page's, one door away.
> 
> <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
> the map beside them (UX1's mockup 5). Nothing here reads the model: a page's figures are the cells TradeScreen draws.

**Uses:** [Kept](Kept.md) (7), [TradeScreen](TradeScreen.md) (3), [PanelPieces](PanelPieces.md) (3), [StatementView](StatementView.md) (2), [Palette](Palette.md) (2), [Pieces](Pieces.md) (2), [Icons](Icons.md) (1)

**Used by (1):** [TradeScreen](TradeScreen.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 21 | `private final TradeScreen trade` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 29 | **type** `final class TradePanel` | Trade &amp; the world in the panel (UX12): its four pages (UX22; six until then) in the panel's 560 px. |
| 23 | 1 | `TradePanel(TradeScreen trade)` |  |
| 26 | 11 | `void draw(boolean fresh)` | The page open, put in the window through setPage(). |
| 39 | 8 | `private HBox doors()` | The page's (i) and the wide head's door to its lines over the years, at its foot. |

