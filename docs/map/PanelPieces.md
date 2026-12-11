# PanelPieces.java - 640 lines · 37 methods · 17 constants · interface

`ham/citybuildersim/ui/PanelPieces.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (113), [Kept](Kept.md) (87), [Pieces](Pieces.md) (21), [UserInterface](UserInterface.md) (4), [Icons](Icons.md) (3), [ServicesScreen](ServicesScreen.md) (2), [Frame](Frame.md) (1), [BorrowScreen](BorrowScreen.md) (1)

**Used by (32):** [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [ConstructionBench](ConstructionBench.md), [ConstructionScreen](ConstructionScreen.md), [EconomyPage](EconomyPage.md), [FinancesBench](FinancesBench.md), [FinancesPanel](FinancesPanel.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [InfrastructureScreen](InfrastructureScreen.md), [LandScreen](LandScreen.md), [MoneyBench](MoneyBench.md), [PanelBench](PanelBench.md), [PartnersPage](PartnersPage.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyScreen](PolicyScreen.md), [RankingsScreen](RankingsScreen.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [StatementView](StatementView.md), [TradePanel](TradePanel.md), [TradeScreen](TradeScreen.md), [VaultTable](VaultTable.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 61 | THE PAGE: a head that stays, and a body that scrolls under it |
| 116 | THE TABS |
| 142 | THE FIGURES: the page's own, in one row |
| 225 | THE ROW: a ring, a name and its build button, a line and a bar |
| 311 | THE LINE FOR A LONG TABLE, and a page with nothing on it |
| 504 | THE GROUPS (UX20, People's mockup 1): a head with its icon, a row of tiles, an alarm |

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
| 161 | `PanelPieces.FIGURES_ROW` | `"panel.figures"` | The key in a figures strip's properties that marks it, for the bench to read its words. |
| 264 | `PanelPieces.RING_GAP` | `12` | The gap between the ring and the words beside it. |
| 274 | `PanelPieces.RING_LABEL` | `12, RING_LONG = 3` |  |
| 291 | `PanelPieces.ROW` | `80` | How high a row of a section stands, so a ring row and a row with none are one height in it (an unbuilt school beside a built). |
| 301 | `PanelPieces.BESIDE_RING` | `CARD_WIDE - RING - RING_GAP` | The width beside the ring in a {@link #ringRow}: what a bar in it is drawn at. |
| 309 | `PanelPieces.BUILD_FOR` | `"Build for it"` | The build button's words, the same on every page. |
| 350 | `PanelPieces.OPEN_WIDE` | `"Open wide"` | "Open wide"'s words. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 608 | **type** `final class PanelPieces` | The shapes a page drawn in the panel is made of (batch UX9, mockup 1): its tabs, its figures in one row, its cards as rows with a ring, the one "Build for it" button, and the line that stands for a long table until Wide. |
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

### THE FIGURES: the page's own, in one row (lines 142-224)

| line | len | member | says |
|---:|---:|---|---|
| 150 | 9 | **type** `record Figure(String label, String value, String tone, String note, String change, String tip, Runnable go)` | One of a page's figures: its label, the figure in its tone, a note under it, how it moved, what hovering says and where a click goes; change, tip and go null for none. |
| 151 | 3 | `static Figure of(String label, String value, String tone, String note)` _(in PanelPieces.Figure)_ |  |
| 155 | 1 | `Figure to(String tip, Runnable go)` _(in PanelPieces.Figure)_ |  |
| 157 | 1 | `Figure moved(String change)` _(in PanelPieces.Figure)_ |  |
| 164 | 14 | `static GridPane figures(List<Figure> figures)` | The page's figures in one strip of equal cells: up to five in a row, six and more in two rows. |
| 179 | 27 | `private static VBox cell(Figure f, int across, boolean first, boolean top)` |  |
| 208 | 7 | `static Label note(String text, String tone)` | A note's line: label size, wrapped to the width it has. |
| 217 | 7 | `static Label sentence(String text, String tone)` | A sentence of the page's: body size, wrapped. |

### THE ROW: a ring, a name and its build button, a line and a bar (lines 225-310)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 24 | `static VBox ringRow(Node ring, String svg, String iconTone, String name, String info, Node door, Runnable go, String tip, Node....` | A card of the wide page as a row of the panel's: the ring at the left; beside it the name with the one build button, the line, the bar and what is under it. |
| 270 | 3 | `static Region ring(double arc, String tone, String figure)` | The served ring, the one drawing of a share served in the panel (UX9): {@link #RING} across, in its tone, `figure` in the middle. |
| 277 | 12 | `static HBox beside(Node ring, Node...said)` | A ring with its words beside it, with no card round it: for a card that holds several. |
| 294 | 5 | `static VBox level(VBox row)` | A row of a section whose rows stand level: at least {@link #ROW} high, its words in the middle of it. |
| 304 | 3 | `static HBox buildFor(Runnable go)` | The one build button (UX9, brief 4): "Build for it", in the building pink, opening Build at its category. |

### THE LINE FOR A LONG TABLE, and a page with nothing on it (lines 311-503)

| line | len | member | says |
|---:|---:|---|---|
| 316 | 3 | `static HBox openWide(UserInterface ui, String line, String note)` | A long table as a line: what it says in short, and "Open wide", which opens the same page over the map. |
| 321 | 27 | `static HBox openWide(UserInterface ui, String line, String note, Runnable first)` | ...with what the press does first (UX12): the fold the table is under on the wide page is opened by it. |
| 353 | 3 | `static VBox nothing(String line)` | A page with nothing built, in one line and no chart (brief 3). |
| 358 | 5 | `static VBox heading(String title, String info, String hint)` | A section's heading in the panel: its title with its (i), and under it, quiet, what would not fit at its right. |
| 368 | 15 | `static HBox line(String name, String figure, String tone, boolean total)` | One line of a statement in the panel: its name at the left and its figure at the right, as wide as the column; a total has a rule over it and its name in the head's colour. |
| 385 | 15 | `static HBox lead(String name, String figure, String tone)` | The first line of a statement in the panel, the one it comes to: the heading's size in the head's colour, with no rule over it. |
| 402 | 11 | `static Region cards(boolean narrow, int across, List<? extends Node> cards)` | Cards in a grid of `across` on the wide page, and one under another in the panel. |
| 419 | 23 | `static VBox dockCard(String svg, String tone, String title, Node right, boolean docked, Node...body)` | A docked card (UX22; docs/studies/ux19/c/lib/set.css, ".dock"): its head - the icon, the title in capitals and anything at its right - over a rule, then its body. |
| 447 | 22 | `static HBox dockHead(String path, String tip, Runnable away)` | A docked page's head (UX23, slice 18; mockups 3, 6 and 10): the way it was reached ("Taxes › Who pays") and a × that puts it away, on a card of the dock's own look. |
| 475 | 28 | `static VBox dockCardWrapping(String svg, String tone, String title, Node right, boolean docked, Node...body)` | dockCard() with a title that wraps (UX22, slice 13), for a card named by what it is about: a bond is named by its issuer's name and number, which is wider than the dock's head in the longer sectors. |

### THE GROUPS (UX20, People's mockup 1): a head with its icon, a row of tiles, an alarm (lines 504-640)

| line | len | member | says |
|---:|---:|---|---|
| 516 | 23 | `static HBox groupHead(String svg, String colour, String title, String hint, Node right)` | A group's head (UX20): its icon in the area's colour, its title, and at the right either what the caller puts there (a switch, a link) or, quiet, the hint of what the group says; `right` and `hint` may each be null. |
| 544 | 7 | **type** `record Tile(String icon, String name, String value, String tone, String note, String tip, Consumer<Node> go)` | One tile of a group's row of tiles (UX20): an icon and a name over the figure in its tone, a note under it, what hovering says and what a click does (given the tile, to anchor a popover to); tip and go null for none. |
| 545 | 3 | `static Tile of(String icon, String name, String value, String tone, String note)` _(in PanelPieces.Tile)_ |  |
| 549 | 1 | `Tile to(String tip, Consumer<Node> go)` _(in PanelPieces.Tile)_ |  |
| 553 | 8 | `static GridPane tiles(List<Tile> tiles)` | A group's tiles in one row of equal cells, each a small card of its own: the verdict tones (amber, red) tint the card they are on. |
| 562 | 32 | `private static VBox tile(Tile t)` |  |
| 600 | 22 | `static HBox alarm(String svg, String tone, String figure, String words, String why, Node door)` | One alarm of a page (UX20): an icon square in its tone, the figure and its words on a line, what lies behind it under that, and at the right the door that mends it (any node: a link, the page's one build pill). |
| 624 | 8 | `static Label iconChip(String text, String colour, String svg)` | A chip with its pictogram before the words (UX20), at label size: Pieces.chip's look, at the size the panel's words are held to. |
| 634 | 6 | `static HBox allWell(String words)` | The line an alarm row gives way to when nothing is wrong (UX20): one tick and the words. |

