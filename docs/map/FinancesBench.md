# FinancesBench.java - 693 lines · 65 methods · 6 constants · interface

`ham/citybuildersim/ui/FinancesBench.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page
> of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nodes, the figures its
> head says, the tables it draws and the settings it offers.
> 
> <p>WHY. A page drawn in 560 px fails by being clipped, and a headline that contradicts its table fails by being read;
> neither throws. The readings are the window's own after its layout, so a page added to Finances is read the day it is
> added, with no list to keep.

**Uses:** [SheetTable](SheetTable.md) (32), [PagePictures](PagePictures.md) (29), [FrameBench](FrameBench.md) (28), [FinancesScreen](FinancesScreen.md) (16), [Palette](Palette.md) (4), [Pieces](Pieces.md) (4), [Settings](Settings.md) (4), [CityNeeds](CityNeeds.md) (3), [SummaryScreen](SummaryScreen.md) (3), [FundView](FundView.md) (3), [Game](Game.md) (2), [FinanceFigures](FinanceFigures.md) (2), [Kept](Kept.md) (1), [Debt](Debt.md) (1), [TimeChart](TimeChart.md) (1), [PanelPieces](PanelPieces.md) (1), [PageDock](PageDock.md) (1)

**Used by (1):** [FinancesPanelCheck](FinancesPanelCheck.md)

## Sections

| line | section |
|---:|---|
| 78 | WHAT A PAGE MUST NOT DO |
| 184 | WHAT A PAGE SAYS |
| 222 | · the head's figures |
| 352 | · the tables |
| 387 | · the settings, the doors and the boxes |
| 524 | · the fund's chart |
| 547 | · a table not written for |
| 568 | THE HUB'S BALANCE SHEET, ITS BAND AND ITS STANDING ORDERS (UX22) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `FinancesBench.SIDE_PX` | `1.0` | How far past the sheet's side a node may lie (px): the layout's rounding. |
| 30 | `FinancesBench.OVERLAP_PX` | `3.0` | How far two words' boxes may share each way (px): a line's leading and the rounding. |
| 33 | `FinancesBench.LEAST_TYPE` | `Palette.SIZE_CAPTION, LEAST_CELL = Palette.SIZE_LABEL, LEAST_PARAGRAPH = Pale...` | The least type on a page (px), the least in a table's cells, and the least in a paragraph of this many lines. |
| 34 | `FinancesBench.PARAGRAPH_LINES` | `3` |  |
| 37 | `FinancesBench.TABLE_COLUMNS` | `4` | The columns that make a grid of words a table. |
| 585 | `FinancesBench.SERVICE_TOP` | `FinancesScreen.SERVICE_TOP` | How far a band runs, as a share of the take: where its lines' shares are placed (FinancesScreen.SERVICE_TOP). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `public final FrameBench frame` | The window the pages are in, and its presses. |
| 41 | `private final Game g` |  |
| 42 | `private List<PagePictures.Page> pages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 670 | **type** `public final class FinancesBench` | Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nod... |
| 44 | 5 | `public FinancesBench(Game g) throws Exception` |  |
| 51 | 1 | `public void again() throws Exception` | The walk's pages listed again: the book and the fund's holdings moved. |
| 54 | 8 | `public List<String> pages()` | The walk's names of Finances' pages ("finances-the-book-every-piece"), the wide forms and Borrow's own left out. |
| 64 | 7 | `public void open(String name) throws Exception` | A page of the walk opened, as the player's press opens it. |
| 73 | 1 | `public void wide() throws Exception` | The page on show laid wide (Wide pressed). |
| 76 | 1 | `public String at() throws Exception` | The screen's page: its area, and its page's name. |

### WHAT A PAGE MUST NOT DO (lines 78-183)

| line | len | member | says |
|---:|---:|---|---|
| 83 | 29 | `public List<String> faults() throws Exception` | The faults of the page on show, each a line: past the sheet's side, words cut, words over words, type too small. |
| 114 | 4 | `private static Text inner(Labeled l)` | A control's drawn text (its skin's), or null before its skin. |
| 119 | 7 | `private static void side(Node n, Bounds sheet, List<String> out)` |  |
| 127 | 13 | `private static void overlaps(List<Text> words, List<String> out)` |  |
| 142 | 12 | `private static Bounds seen(Node n)` | A text's box in the scene; null where a scroller it is in has it scrolled out of sight. |
| 156 | 4 | `private static boolean inTable(Node n)` | Whether a node is in a wide table, whose columns run on past the sheet's side under its own bar. |
| 162 | 10 | `private static boolean inGrid(Node n)` | Whether a text is a cell of a grid of at least TABLE_COLUMNS columns. |
| 173 | 4 | `private static String brief(Text t)` |  |
| 178 | 5 | `private static String name(Node n)` |  |

### WHAT A PAGE SAYS (lines 184-221)

| line | len | member | says |
|---:|---:|---|---|
| 189 | 11 | `public List<String> words() throws Exception` | Every word on the page on show, in drawing order. |
| 202 | 4 | `public boolean says(String part) throws Exception` | Whether the page on show says this anywhere. |
| 208 | 13 | `public double downPage(String part) throws Exception` | How far down the sheet the first words holding this part stand (px from the sheet's top), or -1. |

### the head's figures (lines 222-351)

| line | len | member | says |
|---:|---:|---|---|
| 225 | 1 | **type** `public record Head(String id, String label, double raw, String shown)` | A figure at the head of the page on show: what it is, the figure it writes, the words it is drawn in. |
| 228 | 11 | `public List<Head> heads() throws Exception` | The figures the head of the page on show draws; one it was given and does not draw is left out. |
| 244 | 16 | `public List<String> untold() throws Exception` | What the head's figures leave unsaid on the page on show, each a line: a note not written (in the panel its own, wide the whole of it), or what it means or the whole of a shortened note not said on hovering. |
| 262 | 8 | `private String tipOver(String label)` | What hovering says over the figure of this label on the page on show: the tip of the cell it stands in; null for none. |
| 271 | 7 | `private Node labelled(String label)` |  |
| 280 | 10 | `public boolean pressFigure(String label) throws Exception` | A figure of the head pressed; false when it is no door. |
| 292 | 10 | `public void column(int place) throws Exception` | The ladder's column of this place pressed ("later" is after the years'). |
| 304 | 17 | `public InView inView(String name) throws Exception` | Whether the row that names this is whole inside the window of the page's own scroller, and how far down its page that is scrolled; null with no such row. |
| 323 | 1 | `public void scrollPage(double share) throws Exception` | The page's own scroller put at this share of the way down. |
| 326 | 1 | **type** `public record InView(boolean in, double scrolled, double under)` | A row in the page's window or not, the scroller's place, and the row's height under the window's top. |
| 329 | 10 | `public List<String> listed() throws Exception` | The words of the panel's book's rows: what each line listed says of itself (its curve names lines of its own). |
| 341 | 1 | `public static String lineName(ham.citybuildersim.Debt d)` | A line of the book as its rows name it. |
| 344 | 1 | `public int headsGiven() throws Exception` | How many figures the page on show has for its head, drawn or not. |
| 347 | 4 | `public Head head(String id) throws Exception` | A figure of the head by its name; null for one that is not drawn. |

### the tables (lines 352-386)

| line | len | member | says |
|---:|---:|---|---|
| 355 | 1 | **type** `public record Line(String id, String name, boolean section, boolean inside, java.util.Map<String, Double> raw)` | A row of a drawn table: its name, whether it is a heading or a row inside another, and the figure in each column. |
| 358 | 1 | **type** `public record Table(List<String> columns, List<String> groups, List<Line> lines, Line total, java.util.Map<...` | A drawn table: its columns, its groups of columns, its rows, its totals row (null for none), and the sums of its rows. |
| 361 | 19 | `public List<Table> tables() throws Exception` | The wide tables on the page, in drawing order. |
| 381 | 5 | `private static Line line(SheetTable.Sheet s, SheetTable.Row r)` |  |

### the settings, the doors and the boxes (lines 387-523)

| line | len | member | says |
|---:|---:|---|---|
| 390 | 9 | `public List<String> settings() throws Exception` | The options the page's settings offer, in drawing order. |
| 401 | 8 | `public void press(String option) throws Exception` | An option of a setting pressed. |
| 411 | 10 | `public boolean pressRow(String id) throws Exception` | The row of a table that opens something, pressed; false when no row on show carries the id. |
| 423 | 9 | `public List<String> rowOptions() throws Exception` | The options that are rows on the page on show, in drawing order. |
| 434 | 1 | `public boolean enter(String option) throws Exception` | An option of a setting reached and pressed by the keyboard: false when Tab does not stop at it. |
| 437 | 1 | `public boolean enterRow(String id) throws Exception` | ...and a row of a table. |
| 439 | 11 | `private boolean entered(String key, String value) throws Exception` |  |
| 452 | 8 | `public void enterBox() throws Exception` | Enter pressed in the page's box. |
| 462 | 1 | `public void fundRange(int months) throws Exception` | The fund's chart over the last months (a range chip pressed), and the page drawn. |
| 465 | 1 | `public int fundFrom() throws Exception` | The first month the fund's chart shows. |
| 468 | 8 | `public void type(String words) throws Exception` | Words typed in the page's box. |
| 478 | 9 | `public List<String> doors() throws Exception` | The hub's doors, in drawing order. |
| 489 | 12 | `public double[] doorsAndRest(String heading) throws Exception` | How far down the sheet the hub's last door ends, and how far down its first other heading starts (px from the sheet's top); -1 for none. |
| 503 | 8 | `public void door(String name) throws Exception` | A door of the hub pressed. |
| 513 | 10 | `public boolean consoleSays(String words) throws Exception` | Whether the console over the page has these words. |

### the fund's chart (lines 524-546)

| line | len | member | says |
|---:|---:|---|---|
| 527 | 7 | `public ham.citybuildersim.FundView.RangeWalk fundWalk() throws Exception` | The walk between the ends of the fund's chart as the page has it; null with none. |
| 536 | 7 | `public List<String> fundChartLines() throws Exception` | The lines the fund's chart draws: those it has, less those hidden. |
| 545 | 1 | `public static String percent(double share)` | A share as the pages write one ("39.2%"). |

### a table not written for (lines 547-567)

| line | len | member | says |
|---:|---:|---|---|
| 550 | 17 | `public Table strange() throws Exception` | A table of a group, a column and rows no page has, drawn on the page on show in place of it: one row with every figure, one with fewer, one with more and a name longer than its column. |

### THE HUB'S BALANCE SHEET, ITS BAND AND ITS STANDING ORDERS (UX22) (lines 568-693)

| line | len | member | says |
|---:|---:|---|---|
| 573 | 5 | `private void onShow(java.util.function.Consumer<Node> each)` | Every node of the page on show and of the cards docked beside the panel, which are the page's own in the panel (PageDock). |
| 580 | 1 | `public String money(double thousands) throws Exception` | A sum of money as the screen writes it (FinancesScreen.d()), and signed as the gap block writes the net. |
| 582 | 1 | `public String signedMoney(double thousands) throws Exception` |  |
| 588 | 1 | **type** `public record Block(String key, String shown, boolean said, boolean red)` | A block of the balance sheet on show: what it is ("treasury", "fund", "net", "line:0", "holder:BANK", "owns-total", "owes-total"), the figure it says, whether words of it say that figure, and whether it is drawn in th... |
| 591 | 13 | `public List<Block> blocks() throws Exception` | The balance sheet's blocks, in drawing order. |
| 606 | 8 | `public void pressBlock(String key) throws Exception` | A block of the balance sheet pressed. |
| 616 | 1 | **type** `public record Band(double width, List<double[]> lines, List<double[]> marks)` | The service band on show: its width, where each of its lines stands (the share of the take it is written for, and where it is drawn as a share of the width), and each mark likewise. |
| 619 | 14 | `public Band band() throws Exception` | The band, or null where the hub draws none. |
| 635 | 10 | `public void pressBand() throws Exception` | The service band pressed: the card it stands in is the door to the position's Debt service page. |
| 647 | 1 | `public void closeStanding() throws Exception` | Every standing order's choices closed, without a press: the state a check starts a section from. |
| 650 | 9 | `public List<String[]> standingChips() throws Exception` | The standing orders' chips on show, in drawing order, by key (FinancesScreen.STANDING_*), with the words each says. |
| 661 | 8 | `public void pressStanding(String key) throws Exception` | A standing order's chip pressed. |
| 671 | 1 | `public String docked() throws Exception` | The page whose cards stand docked beside the panel, or null for none (PageDock.page()). |
| 674 | 1 | `public int dockedCards() throws Exception` | How many cards stand docked beside the panel now. |
| 677 | 7 | `public boolean dockSays(String part) throws Exception` | Whether a card docked beside the panel has these words. |
| 685 | 8 | `private static void click(Node n)` |  |

