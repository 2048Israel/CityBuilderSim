# SectorPanel.java - 423 lines · 27 methods · 3 constants · interface

`ham/citybuildersim/ui/SectorPanel.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list a row a business, and a business's
> five pages under its five figures.
> 
> <p>WHY. The list was a card a business three abreast, in Build's market order: thirteen of a young town's thirty-odd
> said "no plant standing", the ones losing money stood wherever their group put them, and why one was losing - "power
> 7%", "handed over 28% of what was asked" - was the smallest type on its card. In the panel the businesses losing money
> come first, the worst of them at the top and in red; those with nothing standing are one line; and the reason is a
> line of its own at reading size. A business's head is the frame's path line, its figures stand in one strip, and its
> investors' word is at the head of the page that scrolls, on every page but Investors, which says it itself. Every
> figure is the wide pages' own ({@link SectorScreen#listFigures}, {@link SectorBooks}, {@link SectorFlow}).

**Uses:** [Palette](Palette.md) (85), [Kept](Kept.md) (66), [SectorScreen](SectorScreen.md) (49), [PanelPieces](PanelPieces.md) (25), [Sector](Sector.md) (21), [SectorBooks](SectorBooks.md) (17), [BuildCard](BuildCard.md) (9), [Pieces](Pieces.md) (8), [SectorFlow](SectorFlow.md) (6), [Icons](Icons.md) (4), [Money](Money.md) (4), [Retail](Retail.md) (2), [HistorySave](HistorySave.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [StatementView](StatementView.md) (1)

**Used by (3):** [BooksBench](BooksBench.md), [KeptBench](KeptBench.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 52 | THE LIST |
| 266 | A BUSINESS: its figures, its five pages, and the page on show |
| 318 | THE BALANCE SHEET: what it owns against what it owes and its owners' part |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `SectorPanel.NOTHING` | `"nothing built"` | The list's fold of the businesses with nothing standing: its key among the open folds. |
| 41 | `SectorPanel.LIST_INFO` | `"What the city's businesses kept this month, after tax.Those losing money com...` | What the list's (i) holds. |
| 101 | `SectorPanel.NO_WORD_YET` | `"Nothing recorded since the city was loaded or founded: a month on, each row ...` | The list's one line while no business has a word for the month. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 46 | `private final SectorScreen s` |  |
| 395 | `private final Region track` |  |
| 396 | `private double share` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 35 | 389 | **type** `final class SectorPanel` | The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list a row a business, and a business's five pages under its five figures. |
| 48 | 3 | `SectorPanel(SectorScreen s)` |  |

### THE LIST (lines 52-265)

| line | len | member | says |
|---:|---:|---|---|
| 57 | 16 | **type** `record Ranked(List<Sector> losing, List<Sector> rest, List<Sector> nothing)` | The businesses as the list ranks them: those losing money, the worst first; the rest that stand, in Build's market order; and those with nothing standing. |
| 58 | 9 | `static Ranked of(SectorBooks books, List<Sector> order)` _(in SectorPanel.Ranked)_ |  |
| 69 | 3 | `private static boolean bare(Sector x)` _(in SectorPanel.Ranked)_ | Nothing standing and nobody at work: no row to read (what its cash earned is on its line). |
| 74 | 25 | `void list()` |  |
| 104 | 13 | `private Region listFigures(SectorBooks books, List<Sector> order)` | The list's four figures: the wide strip's own. |
| 119 | 9 | `private HBox listTools()` | The list's (i) and Show more. |
| 130 | 9 | `private VBox rows(String heading, List<Sector> which, SectorBooks books, java.util.Map<String, List<? extends Number>> series, ...` | A heading and its rows, on one card. |
| 141 | 44 | `private VBox row(Sector x, SectorBooks books, java.util.Map<String, List<? extends Number>> series, boolean quiet)` | One business: its icon, its name and what it kept; its workers and what its plants run at, the reason at reading size; its investors' word. |
| 187 | 7 | `private void opens(Region row, Sector x, String rest)` | A row that opens a business's books, lit under the pointer. |
| 195 | 6 | `private static Label words(String text, String tone)` |  |
| 203 | 4 | `private static String moveWords(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | What it kept against last month's. |
| 208 | 4 | `private static String moveTone(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` |  |
| 214 | 10 | `private Node word(BuildCard.SectorInvestors si)` | Its investors' word for the month: the kind's icon, its word and the sector's. |
| 226 | 16 | `private VBox nothing(List<Sector> which)` | The businesses with nothing standing, one line that opens to a line each. |
| 244 | 3 | `static String nothingWords(int count, double kept)` | "13 sectors with nothing built", and what they kept where it is something, so the rows and this come to KEPT. |
| 248 | 17 | `private HBox bare(Sector x)` |  |

### A BUSINESS: its figures, its five pages, and the page on show (lines 266-317)

| line | len | member | says |
|---:|---:|---|---|
| 271 | 15 | `void business(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, SectorFlow.Plant plant, BuildCard.SectorInve...` | The open business's page in its scroller, under what stays. |
| 288 | 17 | `private Region figures(Sector x, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, SectorFlow.Plant plant)` | The five figures of a business: the wide strip's own. |
| 307 | 10 | `private HBox tools(Sector x)` | Under the pages: what the business is, behind the (i), its buildings' door, and on a page with a statement the Summary and Statement switch. |

### THE BALANCE SHEET: what it owns against what it owes and its owners' part (lines 318-423)

| line | len | member | says |
|---:|---:|---|---|
| 323 | 1 | **type** `record Line(String name, double amount)` | One line of a side: its name and its figure. |
| 326 | 8 | `static List<Line> owns(SectorBooks.SectorMonth now)` | What a business owns, each part of SectorMonth.totalAssets() that is something, the largest first. |
| 336 | 25 | `VBox sheet(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean known)` | The sheet in two columns, one figure a line, and what moved on last month under it: the statement that fits the panel. |
| 362 | 5 | `private static Label move(String what, double by, boolean goodUp)` |  |
| 368 | 10 | `private static VBox side(String heading, List<Line> lines, String total, double sum)` |  |
| 379 | 13 | `private static HBox line(String name, String figure, String tone, boolean total)` |  |
| 394 | 29 | **type** `static final class MoveBar extends javafx.scene.layout.Pane` | A step's bar from the middle of its track: to the right for a rise, to the left for a fall, its length its share of the largest step's. |
| 398 | 10 | `MoveBar()` _(in SectorPanel.MoveBar)_ |  |
| 409 | 6 | `void set(double share, String colour)` _(in SectorPanel.MoveBar)_ |  |
| 416 | 6 | `protected void layoutChildren()` _(in SectorPanel.MoveBar)_ |  |

