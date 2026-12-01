# PanelPieces.java - 323 lines · 19 methods · 14 constants · interface

`ham/citybuildersim/ui/PanelPieces.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The shapes a page drawn in the panel is made of (batch UX9, mockup 1): its tabs, its figures in one row, its
> cards as rows with a ring, the one "Build for it" button, and the line that stands for a long table until Wide.
> 
> <p>WHY. The pages were drawn for a sheet 1,480 px wide: five limit cells of 190, cards three abreast, tables
> of six columns. The panel beside the map is {@link Frame#PANEL_WIDTH}, and each tab drawn narrow on its own
> would have made its own tabs, its own figures and its own build button: the four tabs People, Services,
> Infrastructure and the Land office already had four of each. The shapes are here once, so a page of any tab
> reads as the same page.
> 
> <p>A page asks {@code ui.narrowNow()} and draws one of two forms, each in a {@link Kept} scope of its own, from
> the same view of the model. The narrow form keeps every figure: what is a table of many columns is
> {@link #openWide a line and "Open wide"}, which opens the same page over the map.

**Uses:** [Palette](Palette.md) (43), [Kept](Kept.md) (39), [Pieces](Pieces.md) (6), [UserInterface](UserInterface.md) (3), [ServicesScreen](ServicesScreen.md) (2), [Icons](Icons.md) (2), [Frame](Frame.md) (1)

**Used by (6):** [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [Pieces](Pieces.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [StatementView](StatementView.md)

## Sections

| line | section |
|---:|---|
| 61 | THE PAGE: a head that stays, and a body that scrolls under it |
| 116 | THE TABS |
| 142 | THE FIGURES: the page's own, in one row |
| 221 | THE ROW: a ring, a name and its build button, a line and a bar |
| 273 | THE LINE FOR A LONG TABLE, and a page with nothing on it |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `PanelPieces.ROOM` | `18` | The room at either side of a panel page. |
| 39 | `PanelPieces.WIDE` | `Frame.PANEL_WIDTH - 2 * ROOM` | The width a panel page is drawn at: the panel less its two sides. |
| 42 | `PanelPieces.CARD_WIDE` | `WIDE - 30` | The width inside one of the panel's cards: the page's less the card's padding (14 a side) and its edge. |
| 45 | `PanelPieces.GAP` | `10` | The gap between a panel page's cards. |
| 48 | `PanelPieces.RING` | `52, RING_STROKE = 5` | The served ring's size and stroke in the panel: one size on every page. |
| 51 | `PanelPieces.FIGURES` | `4` | The most figures in one row; more run on to a second row of the same cells. |
| 54 | `PanelPieces.LONG_FIGURE` | `8` | A figure longer than this is written a size smaller, so four fit the panel's width. |
| 56 | `PanelPieces.SIDES` | `new Insets(0, ROOM, 0, ROOM)` |  |
| 57 | `PanelPieces.BODY` | `new Insets(0, 0, UserInterface.PAGE_FOOT, ROOM)` |  |
| 114 | `PanelPieces.BODY_LEAST` | `160` | The height a body asks for before it grows into what the window leaves it. |
| 260 | `PanelPieces.RING_GAP` | `12` | The gap between the ring and the words beside it. |
| 263 | `PanelPieces.BESIDE_RING` | `CARD_WIDE - RING - RING_GAP` | The width beside the ring in a {@link #ringRow}: what a bar in it is drawn at. |
| 271 | `PanelPieces.BUILD_FOR` | `"Build for it"` | The build button's words, the same on every page. |
| 304 | `PanelPieces.OPEN_WIDE` | `"Open wide"` | "Open wide"'s words. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 291 | **type** `final class PanelPieces` | The shapes a page drawn in the panel is made of (batch UX9, mockup 1): its tabs, its figures in one row, its cards as rows with a ring, the one "Build for it" button, and the line that stands for a long table until Wide. |
| 59 | 1 | `private PanelPieces()` |  |

### THE PAGE: a head that stays, and a body that scrolls under it (lines 61-115)

| line | len | member | says |
|---:|---:|---|---|
| 66 | 7 | `static VBox page(Node...kids)` | The page's column: what stays at the top, then the scroller the body is in. |
| 75 | 7 | `static VBox head(Node...kids)` | What stays at the top of a panel page: its systems, its tabs. |
| 84 | 8 | `static VBox column()` | The column a panel page's body is drawn in. |
| 98 | 14 | `static ScrollPane body(UserInterface ui, VBox column)` | The body in its scroller, which takes the height the head leaves. |

### THE TABS (lines 116-141)

| line | len | member | says |
|---:|---:|---|---|
| 121 | 7 | `static FlowPane tabs(String[] names, String current, Consumer<String> go)` | The page's tabs: words, the one on show underlined, as many rows as they need. |
| 129 | 12 | `private static Label tab(String name, boolean on, Consumer<String> go)` |  |

### THE FIGURES: the page's own, in one row (lines 142-220)

| line | len | member | says |
|---:|---:|---|---|
| 150 | 9 | **type** `record Figure(String label, String value, String tone, String note, String change, String tip, Runnable go)` | One of a page's figures: its label, the figure in its tone, a note under it, how it moved, what hovering says and where a click goes; change, tip and go null for none. |
| 151 | 3 | `static Figure of(String label, String value, String tone, String note)` _(in PanelPieces.Figure)_ |  |
| 155 | 1 | `Figure to(String tip, Runnable go)` _(in PanelPieces.Figure)_ |  |
| 157 | 1 | `Figure moved(String change)` _(in PanelPieces.Figure)_ |  |
| 161 | 13 | `static GridPane figures(List<Figure> figures)` | The page's figures in one strip of equal cells: up to five in a row, six and more in two rows. |
| 175 | 27 | `private static VBox cell(Figure f, int across, boolean first, boolean top)` |  |
| 204 | 7 | `static Label note(String text, String tone)` | A note's line: label size, wrapped to the width it has. |
| 213 | 7 | `static Label sentence(String text, String tone)` | A sentence of the page's: body size, wrapped. |

### THE ROW: a ring, a name and its build button, a line and a bar (lines 221-272)

| line | len | member | says |
|---:|---:|---|---|
| 234 | 24 | `static VBox ringRow(Node ring, String svg, String iconTone, String name, String info, Node door, Runnable go, String tip, Node....` | A card of the wide page as a row of the panel's: the ring at the left; beside it the name with the one build button, the line, the bar and what is under it. |
| 266 | 3 | `static HBox buildFor(Runnable go)` | The one build button (UX9, brief 4): "Build for it", in the building pink, opening Build at its category. |

### THE LINE FOR A LONG TABLE, and a page with nothing on it (lines 273-323)

| line | len | member | says |
|---:|---:|---|---|
| 278 | 24 | `static HBox openWide(UserInterface ui, String line, String note)` | A long table as a line: what it says in short, and "Open wide", which opens the same page over the map. |
| 307 | 3 | `static VBox nothing(String line)` | A page with nothing built, in one line and no chart (brief 3). |
| 312 | 11 | `static Region cards(boolean narrow, int across, List<? extends Node> cards)` | Cards in a grid of `across` on the wide page, and one under another in the panel. |

