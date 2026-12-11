# FinancesPanel.java - 118 lines · 6 methods · 1 constants · interface

`ham/citybuildersim/ui/FinancesPanel.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Finances in the panel (batch UX11): the page's figures in a row and its tabs, which stay, and under them the page in
> one column, a card's width. The pages are {@link FinancesScreen}'s own, which lay themselves in one column here and
> in two on the wide sheet; this is the frame round them, and the hub's four doors.
> 
> <p>WHY. Finances opened over the whole map at any size of the window. Its hub put the way on at the foot: the six
> cards were under the ladder and the two settings, cut off at 1600 by 1000 until the page was scrolled, so the first
> thing a player came for was the last thing on the page.

**Uses:** [Kept](Kept.md) (15), [PanelPieces](PanelPieces.md) (12), [Palette](Palette.md) (10), [FinancesScreen](FinancesScreen.md) (8), [Pieces](Pieces.md) (4), [FinanceFigures](FinanceFigures.md) (3), [CityNeeds](CityNeeds.md) (1)

**Used by (1):** [FinancesScreen](FinancesScreen.md)

## Sections

| line | section |
|---:|---|
| 82 | · the hub's doors |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `FinancesPanel.DOORS_ACROSS` | `4` | How many of the hub's four doors (UX22; seven until then) stand in a row of the panel: all of them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private final FinancesScreen fin` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 25 | 94 | **type** `final class FinancesPanel` | Finances in the panel (batch UX11): the page's figures in a row and its tabs, which stay, and under them the page in one column, a card's width. |
| 32 | 3 | `FinancesPanel(FinancesScreen fin)` |  |
| 37 | 22 | `void draw(String[] pages, String current, List<CityNeeds.Need> all, Consumer<VBox> drawn)` | The page on show: its figures and its tabs, which stay, and the page under them in its scroller. |
| 61 | 9 | `List<PanelPieces.Figure> cells(List<FinanceFigures.Fig> figs)` | The page's figures as the panel's cells, a click on one opening the page it names. |
| 72 | 9 | `private HBox foot()` | What the page is, behind its (i), and the debt and the rate over the years. |

### the hub's doors (lines 82-118)

| line | len | member | says |
|---:|---:|---|---|
| 88 | 11 | `GridPane doors(List<FinancesScreen.AreaCard> words)` | The four, under "what you can do" on the hub (UX22; seven tiles until then): a tile each, its figure and its line, in one row of the panel and of the wide sheet. |
| 100 | 17 | `private VBox tile(FinancesScreen.Door d, FinancesScreen.AreaCard w)` |  |

