# SheetTable.java - 569 lines · 41 methods · 14 constants · interface

`ham/citybuildersim/ui/SheetTable.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The wide sheet's table (batch UX11, mockup 3): a first column that stays where it is, the others in named groups
> with their unit under their heading, every second row shaded, and a totals row; drawn from a {@link Sheet}, which
> is figures and words and no picture.
> 
> <p>WHY. The tables of Finances were grids of up to thirteen columns of 9 px figures in one scroller: scrolled across,
> a row's name went with the rest and its figures were nobody's; a column was what it was by its heading alone; and
> the book's was the only one with a total. Each was drawn by its own code, so a table could be asked nothing: a
> headline that should be a column's sum was checked by nobody. A {@link Sheet} is made from the model's getters by
> {@link FinanceSheets}, a check adds its columns up, and this class draws any of them: a row or a column it was not
> written for is drawn like the rest.
> 
> <p>Every row is as high as its kind says, so the first column and the others stand level without either asking the
> other, and a kept redraw moves nothing.

**Uses:** [Kept](Kept.md) (62), [Palette](Palette.md) (53), [Pieces](Pieces.md) (2), [FundScreen](FundScreen.md) (1), [BankScreen](BankScreen.md) (1)

**Used by (4):** [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [KeptBench](KeptBench.md)

## Sections

| line | section |
|---:|---|
| 54 | · what a table is |
| 187 | · what is drawn |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `SheetTable.FIGURE` | `Palette.SIZE_HEADING + 1` | The size of a figure in the table. |
| 38 | `SheetTable.ROW` | `32, ROW_OF_TWO = 44, SECTION = 28, TOTAL = 38, TOTAL_OF_TWO = 48` | How high a row is: of one line, of two, a section's heading, the totals. |
| 41 | `SheetTable.GROUPS` | `24, HEADS = 40` | How high the two rows of headings are: the groups', and the columns' with the unit under. |
| 44 | `SheetTable.PAD` | `10` | The room inside a cell, left and right. |
| 47 | `SheetTable.BAR` | `14` | The room the bar across takes under the rows. |
| 50 | `SheetTable.SHOWN` | `60` | How many rows are drawn before the rest wait behind "Show the other". |
| 190 | `SheetTable.SHEET` | `"sheet.table"` | The key in a drawn table's properties for its {@link Sheet}, for a bench to read what is on the screen. |
| 193 | `SheetTable.DOOR` | `"sheet row"` | The property both halves of a row that opens something carry: its id. |
| 273 | `SheetTable.IN` | `20` | How far in a row inside another stands. |
| 276 | `SheetTable.FRAME` | `3` | What the scroller's own edge takes of its width. |
| 279 | `SheetTable.HIGH` | `"sheet.high", WIDE = "sheet.wide"` | The keys in the scroller's properties for how high and how wide what it holds is. |
| 305 | `SheetTable.PADDED` | `"-fx-padding: 0 " + PAD + " 0 " + PAD + ";"` | A cell's padding, left and right. |
| 308 | `SheetTable.EDGE_LEFT` | `"-fx-border-color: " + Palette.EDGE + "; -fx-border-width: 0 0 0 1;", NO_EDGE...` | The edge between two groups of columns. |
| 462 | `SheetTable.LETTER` | `6.6, LINE = 15` | A letter of a name's usual width, and the height a line more of it takes. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 538 | **type** `final class SheetTable` | The wide sheet's table (batch UX11, mockup 3): a first column that stays where it is, the others in named groups with their unit under their heading, every second row shaded, and a totals row; drawn from a {@link Shee... |
| 52 | 1 | `private SheetTable()` |  |

### what a table is (lines 54-186)

| line | len | member | says |
|---:|---:|---|---|
| 57 | 3 | **type** `record Column(String id, String head, String unit, double wide, boolean words)` | One column: what it is kept under, its heading, the unit under the heading (empty: none), its width, and whether it is words, which stand at the left. |
| 58 | 1 | `static Column of(String id, String head, String unit, double wide)` _(in SheetTable.Column)_ |  |
| 62 | 1 | **type** `record Group(String name, List<Column> columns)` | Columns under one heading; no name draws none. |
| 68 | 11 | **type** `record Cell(String text, double raw, String tone, String under, String tip, Supplier<? extends Region> drawn)` | One cell: its words, the figure they write (NaN for words alone), its colour (null: the body's), a quiet word under it, what hovering says, and what is drawn in place of the words (a bar, a button), or null. |
| 69 | 1 | `static Cell of(String text, double raw)` _(in SheetTable.Cell)_ |  |
| 71 | 1 | `static Cell words(String text)` _(in SheetTable.Cell)_ |  |
| 73 | 1 | `static Cell drawn(double raw, Supplier<? extends Region> drawn)` _(in SheetTable.Cell)_ |  |
| 75 | 1 | `Cell in(String tone)` _(in SheetTable.Cell)_ |  |
| 77 | 1 | `Cell over(String under, String tip)` _(in SheetTable.Cell)_ |  |
| 86 | 27 | **type** `record Row(Object id, String name, String sub, String tag, String tagTone, List<Cell> cells, String tip, Ru...` | One row: what it is kept under, its name, the line under the name, its tag and the tag's colour, its cells in the columns' order, what hovering its name says, and where a click goes; `news`, in the money's blue beside... |
| 87 | 3 | `static Row of(Object id, String name, String sub, List<Cell> cells, Runnable open)` _(in SheetTable.Row)_ |  |
| 92 | 1 | `static Row section(String name)` _(in SheetTable.Row)_ | A heading between rows: its words, and no cells. |
| 94 | 1 | `Row tagged(String tag, String tone)` _(in SheetTable.Row)_ |  |
| 96 | 1 | `Row tipped(String tip)` _(in SheetTable.Row)_ |  |
| 98 | 1 | `Row within()` _(in SheetTable.Row)_ |  |
| 100 | 1 | `Row said(String news, boolean lands)` _(in SheetTable.Row)_ |  |
| 102 | 1 | `Row askedBy(String asked)` _(in SheetTable.Row)_ |  |
| 104 | 1 | `double high()` _(in SheetTable.Row)_ |  |
| 107 | 5 | `boolean two()` _(in SheetTable.Row)_ | Whether a line stands under its name or under any of its figures. |
| 115 | 71 | **type** `record Sheet(String first, double firstWide, List<Group> groups, List<Row> rows, Row total)` | A table: what its first column is, the column's least width, its groups of columns, its rows, and its totals (null: none). |
| 117 | 5 | `List<Column> columns()` _(in SheetTable.Sheet)_ | Every column, in order. |
| 124 | 5 | `int at(String id)` _(in SheetTable.Sheet)_ | Where a column stands; -1 for one the table has not got. |
| 131 | 4 | `double raw(Row row, String id)` _(in SheetTable.Sheet)_ | A row's cell in a column: the figure it writes; NaN for none. |
| 137 | 8 | `double sum(String id)` _(in SheetTable.Sheet)_ | A column's rows, added up: what its total has to be. |
| 147 | 5 | `int lines()` _(in SheetTable.Sheet)_ | How many rows it has, its headings and the rows inside another left out. |
| 154 | 8 | `boolean openFirst()` _(in SheetTable.Sheet)_ | The first of its rows that opens something, opened (a box's Enter); false when none does. |
| 164 | 21 | `Sheet found(String asked)` _(in SheetTable.Sheet)_ | The rows whose name and what they are asked by (their tag and the line under it, or Row.asked()) have every word of `asked`, whatever the case; a heading stays when a row under it does. |

### what is drawn (lines 187-569)

| line | len | member | says |
|---:|---:|---|---|
| 196 | 1 | `static Region of(Sheet s)` | The table, every row of it. |
| 199 | 1 | `static Region of(Sheet s, BiConsumer<Object, Node> seen)` | ...and told of each row's first cell as it is drawn (`seen`: the row's id and the node), for a door that scrolls to a row. |
| 202 | 1 | `static Region of(Sheet s, boolean all, Runnable more)` | The table: `all` its rows, or the first {@link #SHOWN} and a line that shows the rest (`more`). |
| 205 | 1 | `static Region of(Sheet s, int shown, Runnable more)` | ...or so many of them (0: every one), and the line that shows the rest. |
| 207 | 1 | `private static Region of(Sheet s, boolean all, Runnable more, BiConsumer<Object, Node> seen)` |  |
| 209 | 62 | `private static Region of(Sheet s, int shown, Runnable more, BiConsumer<Object, Node> seen)` |  |
| 282 | 10 | `private static void fit(ScrollPane across)` | The scroller as high as its rows, and the bar's room under them when the rows are wider than it is. |
| 293 | 10 | `private static void fix(Region r, double wide, double high)` |  |
| 311 | 16 | `private static Region firstHead(String words, double groups)` | The first column's heading, at the foot of the two rows of headings. |
| 334 | 16 | `static double groupsHigh(List<Group> groups)` | How high the row of groups' headings is: none for one nameless group, GROUPS where every name fits its columns, else as tall as the tallest name wrapped in its group's width. |
| 352 | 31 | `private static Region heads(List<Group> groups, double named)` | The groups' headings over the columns' with their units. |
| 384 | 13 | `private static Region head(Column c)` |  |
| 399 | 49 | `private static void pair(List<Node> firsts, List<Node> rests, Row r, Sheet s, String ground, boolean total)` | A row's two halves, lit together under the pointer and opened by a click on either. |
| 450 | 4 | `static double high(Row r, double firstWide, boolean total)` | A row's height: its own, and a line more for a name longer than the column that holds it (UX11), which wraps there and is not cut. |
| 456 | 4 | `private static int lines(Row r, double firstWide)` | How many lines a row's name takes in the first column: its letters at their usual width, in the room its padding, its tag and its step in leave. |
| 465 | 44 | `private static HBox name(Row r, boolean total)` | A row's first cell: its tag, its name and the line under it. |
| 511 | 41 | `private static Region cell(Column c, Cell cell, double high, boolean total)` | One cell: a figure at the right of its column (words at the left), a quiet word under it, or what it draws. |
| 554 | 15 | `private static Region more(int hidden, Runnable more)` | "Show the other 113". |

