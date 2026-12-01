# FinancesBench.java - 428 lines · 36 methods · 5 constants · interface

`ham/citybuildersim/ui/FinancesBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page
> of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nodes, the figures its
> head says, the tables it draws and the settings it offers.
> 
> <p>WHY. A page drawn in 560 px fails by being clipped, and a headline that contradicts its table fails by being read;
> neither throws. The readings are the window's own after its layout, so a page added to Finances is read the day it is
> added, with no list to keep.

**Uses:** [SheetTable](SheetTable.md) (31), [PagePictures](PagePictures.md) (16), [FrameBench](FrameBench.md) (15), [FinancesScreen](FinancesScreen.md) (4), [Palette](Palette.md) (3), [FundView](FundView.md) (3), [Game](Game.md) (2), [CityNeeds](CityNeeds.md) (2), [SummaryScreen](SummaryScreen.md) (2), [Settings](Settings.md) (2), [FinanceFigures](FinanceFigures.md) (1), [TimeChart](TimeChart.md) (1), [PanelPieces](PanelPieces.md) (1)

**Used by (1):** [FinancesPanelCheck](FinancesPanelCheck.md)

## Sections

| line | section |
|---:|---|
| 78 | WHAT A PAGE MUST NOT DO |
| 184 | WHAT A PAGE SAYS |
| 222 | · the head's figures |
| 249 | · the tables |
| 284 | · the settings, the doors and the boxes |
| 376 | · the fund's chart |
| 399 | · a table not written for |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `FinancesBench.SIDE_PX` | `1.0` | How far past the sheet's side a node may lie (px): the layout's rounding. |
| 30 | `FinancesBench.OVERLAP_PX` | `3.0` | How far two words' boxes may share each way (px): a line's leading and the rounding. |
| 33 | `FinancesBench.LEAST_TYPE` | `Palette.SIZE_CAPTION, LEAST_CELL = Palette.SIZE_LABEL, LEAST_PARAGRAPH = Pale...` | The least type on a page (px), the least in a table's cells, and the least in a paragraph of this many lines. |
| 34 | `FinancesBench.PARAGRAPH_LINES` | `3` |  |
| 37 | `FinancesBench.TABLE_COLUMNS` | `4` | The columns that make a grid of words a table. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `public final FrameBench frame` | The window the pages are in, and its presses. |
| 41 | `private final Game g` |  |
| 42 | `private List<PagePictures.Page> pages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 405 | **type** `public final class FinancesBench` | Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page of the walk (PagePictures) opened as the player opens it, what a page must not do read off its nod... |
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

### the head's figures (lines 222-248)

| line | len | member | says |
|---:|---:|---|---|
| 225 | 1 | **type** `public record Head(String id, String label, double raw, String shown)` | A figure at the head of the page on show: what it is, the figure it writes, the words it is drawn in. |
| 228 | 11 | `public List<Head> heads() throws Exception` | The figures the head of the page on show draws; one it was given and does not draw is left out. |
| 241 | 1 | `public int headsGiven() throws Exception` | How many figures the page on show has for its head, drawn or not. |
| 244 | 4 | `public Head head(String id) throws Exception` | A figure of the head by its name; null for one that is not drawn. |

### the tables (lines 249-283)

| line | len | member | says |
|---:|---:|---|---|
| 252 | 1 | **type** `public record Line(String id, String name, boolean section, boolean inside, java.util.Map<String, Double> raw)` | A row of a drawn table: its name, whether it is a heading or a row inside another, and the figure in each column. |
| 255 | 1 | **type** `public record Table(List<String> columns, List<String> groups, List<Line> lines, Line total, java.util.Map<...` | A drawn table: its columns, its groups of columns, its rows, its totals row (null for none), and the sums of its rows. |
| 258 | 19 | `public List<Table> tables() throws Exception` | The wide tables on the page, in drawing order. |
| 278 | 5 | `private static Line line(SheetTable.Sheet s, SheetTable.Row r)` |  |

### the settings, the doors and the boxes (lines 284-375)

| line | len | member | says |
|---:|---:|---|---|
| 287 | 9 | `public List<String> settings() throws Exception` | The options the page's settings offer, in drawing order. |
| 298 | 8 | `public void press(String option) throws Exception` | An option of a setting pressed. |
| 308 | 10 | `public boolean pressRow(String id) throws Exception` | The row of a table that opens something, pressed; false when no row on show carries the id. |
| 320 | 8 | `public void type(String words) throws Exception` | Words typed in the page's box. |
| 330 | 9 | `public List<String> doors() throws Exception` | The hub's doors, in drawing order. |
| 341 | 12 | `public double[] doorsAndRest(String heading) throws Exception` | How far down the sheet the hub's last door ends, and how far down its first other heading starts (px from the sheet's top); -1 for none. |
| 355 | 8 | `public void door(String name) throws Exception` | A door of the hub pressed. |
| 365 | 10 | `public boolean consoleSays(String words) throws Exception` | Whether the console over the page has these words. |

### the fund's chart (lines 376-398)

| line | len | member | says |
|---:|---:|---|---|
| 379 | 7 | `public ham.citybuildersim.FundView.RangeWalk fundWalk() throws Exception` | The walk between the ends of the fund's chart as the page has it; null with none. |
| 388 | 7 | `public List<String> fundChartLines() throws Exception` | The lines the fund's chart draws: those it has, less those hidden. |
| 397 | 1 | `public static String percent(double share)` | A share as the pages write one ("39.2%"). |

### a table not written for (lines 399-428)

| line | len | member | says |
|---:|---:|---|---|
| 402 | 17 | `public Table strange() throws Exception` | A table of a group, a column and rows no page has, drawn on the page on show in place of it: one row with every figure, one with fewer, one with more and a name longer than its column. |
| 420 | 8 | `private static void click(Node n)` |  |

