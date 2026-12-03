# BankPanel.java - 93 lines · 5 methods · 1 constants · interface

`ham/citybuildersim/ui/BankPanel.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The Bank tab in the panel (UX12): the switch of its three places (UX22), the commercial bank's Overview and the six pages behind it, the
> central bank's and the bond market's, each in the panel's 560 px. What stays at the top is the switch, the page's figures in one strip of cells, its chips and, on a
> page with two views or three books, its tabs; under them is BankScreen's own page ({@link BankScreen#sections}), drawn narrow.
> 
> <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
> the map beside them (UX1's mockup 5). Nothing here reads the model: a figure is the cell the wide page's strip shows.

**Uses:** [Kept](Kept.md) (16), [PanelPieces](PanelPieces.md) (14), [BankScreen](BankScreen.md) (11), [StatementView](StatementView.md) (7), [Pieces](Pieces.md) (2), [Palette](Palette.md) (2), [CentralBankScreen](CentralBankScreen.md) (1), [Bank](Bank.md) (1)

**Used by (1):** [BankScreen](BankScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `BankPanel.SAYS` | `BankScreen.CHIPS.clone()` | The chips as the panel's one row says them, in CHIPS' order: "Capital & owners" is its first word. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 24 | `private final BankScreen bank` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 72 | **type** `final class BankPanel` | The Bank tab in the panel (UX12): the switch of its three places (UX22), the commercial bank's Overview and the six pages behind it, the central bank's and the bond market's, each in the panel's 560 px. |
| 26 | 1 | `BankPanel(BankScreen bank)` |  |
| 29 | 12 | `void draw(boolean fresh)` | The page open, put in the window through setPage(). |
| 44 | 3 | `static { ... }` |  |
| 49 | 17 | `private VBox head()` | What stays: the switch of the three places, then the figures, the chips, the tabs. |
| 68 | 12 | `List<PanelPieces.Figure> figures()` | The commercial bank's four, the wide strip's own cells, each a door; the stance is said under the ratio it is read from. |
| 82 | 11 | `private HBox doors()` | The page's (i) and the doors its wide head has, at its foot. |

