# StatementView.java - 730 lines · 45 methods · 16 constants · interface

`ham/citybuildersim/ui/StatementView.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A formal statement on the page (0.7.74): SectorStatements' rows set as an
> accountant sets them - a title block, the columns (note, this month, last
> month, change, common size), negatives in parentheses, one rule over a
> subtotal and two under a bottom line, a note number that opens its note in
> place - and the Summary | Statement switch the sector pages and the bank's
> two share, and the IN SHORT card every summary carries.
> 
> WHY. Jerus asked for "both a summarized and a detailed actual statement"
> (the project's spec-sector-statements.md). The pages' statement column was
> Statement's two-column book, plain words with minus signs; that stays, as
> what a Summary draws where it draws a statement at all, and this is the
> Statement view's: one shape for every sector and the bank, so a statement
> on one page lines up with every other. The figures are the model's
> thousands in the one unit its largest needs, said once in its title
> (D2; Formats.Unit since UX8), never abbreviated one by one - a statement
> whose column reads 13.6M over 940k does not line up.

**Uses:** [Palette](Palette.md) (110), [Kept](Kept.md) (71), [SectorStatements](SectorStatements.md) (40), [Formats](Formats.md) (22), [Statement](Statement.md) (2), [PanelPieces](PanelPieces.md) (1), [Money](Money.md) (1), [SectorScreen](SectorScreen.md) (1)

**Used by (12):** [BankPanel](BankPanel.md), [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [CentralBankScreen](CentralBankScreen.md), [FinanceSheets](FinanceSheets.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MoneyBench](MoneyBench.md), [Pieces](Pieces.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [TradePanel](TradePanel.md)

## Sections

| line | section |
|---:|---|
| 104 | · the switch |
| 167 | · figures |
| 200 | · the title block |
| 223 | · the toolbar |
| 265 | · the table |
| 483 | · a statement in columns |
| 668 | · IN SHORT |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `StatementView.SUMMARY` | `"Summary", STATEMENT = "Statement"` | The switch's two words: the picture, or the statement (D1: one choice for every page, kept for the session). |
| 46 | `StatementView.TABLE` | `760` | A formal statement's width: its five columns and a label of some fifty characters at the body size. |
| 49 | `StatementView.PANEL_TABLE` | `PanelPieces.WIDE - 34` | ...and in the panel (UX10): its card's inside, two columns of figures and labels that wrap. |
| 52 | `StatementView.PANEL_FIGURE` | `84` | A figure's column in the panel, and a change's where a table keeps one. |
| 74 | `StatementView.NOTE_COLUMN` | `28` | The note column. |
| 77 | `StatementView.FIGURE_COLUMN` | `100` | This month's column and last month's: "(9,999,999)" at the body size, and room. |
| 80 | `StatementView.CHANGE_COLUMN` | `96` | The change column. |
| 83 | `StatementView.SHARE_COLUMN` | `64` | The common-size column: "(100.0%)". |
| 86 | `StatementView.INDENT` | `12` | How far a line sits in under its head. |
| 89 | `StatementView.SHARE_MOST` | `10` | A share of the base past this many times it reads "n/m", not meaningful: an outside line against a month with almost no revenue. |
| 92 | `StatementView.GAP` | `Palette.GAP` | The gap between columns. |
| 98 | `StatementView.INDENTED` | `new javafx.geometry.Insets(0, 0, 0, INDENT), NOTE_ROOM = new javafx.geometry....` | The room round an indented label, and under a note's detail (KP2b): one object each. |
| 122 | `StatementView.PICTURE` | `"Picture"` | The switch's first word where the page's other view is a picture (UX22: the bank's Its books, "Picture \| Statement"), not a Summary. |
| 316 | `StatementView.AT_NOTHING` | `.45` | How faint a line at nothing is drawn when it is shown (UX22): readable, and plainly not one of the statement's own. |
| 319 | `StatementView.ROW_ID` | `"statement.row"` | The key a drawn row carries its id under, in its node's properties (UX22): what a harness finds a row by. |
| 671 | `StatementView.SHORT_LABEL` | `150, SHORT_FIGURE = 78` | IN SHORT's columns: a label, then this month, last month and the change. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `private static double wide` | How wide the statements of the draw under way are: TABLE, or what in() was given. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 38 | 693 | **type** `final class StatementView` | A formal statement on the page (0.7.74): SectorStatements' rows set as an accountant sets them - a title block, the columns (note, this month, last month, change, common size), negatives in parentheses, one rule over ... |
| 40 | 1 | `private StatementView()` |  |
| 58 | 9 | `static void in(double at, Runnable draw)` | Runs a draw with its statements `at` wide - the panel's, PANEL_TABLE - and puts the width back (UX10). |
| 69 | 1 | `static boolean narrow()` | Whether the statements of the draw under way are the panel's. |
| 71 | 1 | `private static double figureWide()` |  |
| 102 | 1 | **type** `record Columns(boolean then, boolean change, boolean share, String shareWord)` | What the columns show: last month's (off for a statement of the month's movement alone), and the change and the common-size share, each of which the toolbar turns off; `shareWord` heads the share's ("of revenue"), nul... |

### the switch (lines 104-166)

| line | len | member | says |
|---:|---:|---|---|
| 110 | 10 | `static HBox viewSwitch(boolean statement, Consumer<Boolean> pick)` | The switch, at the right of a page strip (board SectorFrame): two segments, the one shown lit. |
| 125 | 9 | `static HBox viewSwitch(String first, boolean statement, Consumer<Boolean> pick)` | The switch with its first segment in words of the page's own (UX22): "Picture \| Statement" on the bank's books; viewSwitch() says Summary. |
| 135 | 13 | `private static Button segment(String word, boolean on, boolean left, Runnable go)` |  |
| 150 | 7 | `static HBox stripWithSwitch(Node strip, String first, Boolean statement, Consumer<Boolean> pick)` | A page strip with the switch at its right end, its first segment in `first`'s words (UX22); `statement` null leaves the switch off. |
| 159 | 7 | `static HBox stripWithSwitch(Node strip, Boolean statement, Consumer<Boolean> pick)` | A page strip with the switch at its right end; `statement` null leaves the switch off (Operations, a bank page without one). |

### figures (lines 167-199)

| line | len | member | says |
|---:|---:|---|---|
| 170 | 7 | `static String figure(double thousands, Formats.Unit unit)` | A figure as the statement prints it: in its one unit (D2), grouped, negatives in parentheses (D3), nothing a dash, not known an em dash. |
| 179 | 5 | `private static boolean under(double thousands, Formats.Unit unit)` | Whether the figure is small enough to fold in this statement's unit. |
| 186 | 8 | `static String share(double part, double base)` | A part of a base as the common-size column prints it: a tenth of a per cent, in parentheses below nothing; blank on no base, "n/m" past SHARE_MOST. |
| 196 | 3 | `static String units(Formats.Unit unit)` | The units line: "in $ thousands, rounded" (D2: SectorStatements.unit()). |

### the title block (lines 200-222)

| line | len | member | says |
|---:|---:|---|---|
| 203 | 3 | `static VBox titleBlock(String company, String title, String period, Formats.Unit unit)` | The title block: the company, the statement's name, the period and the units. |
| 208 | 14 | `static VBox titleBlock(String company, String title, String period)` | ...for a report whose figures are not all money in one unit (the investor report): the period alone. |

### the toolbar (lines 223-264)

| line | len | member | says |
|---:|---:|---|---|
| 230 | 12 | `static HBox toolbar(Columns c, Runnable change, Runnable share, Runnable openAll, Runnable closeAll)` | The toolbar over a statement: the change column and the common-size column, each on or off, and every note opened or closed at once. |
| 243 | 11 | `private static Button toggle(String word, boolean on, Runnable go)` |  |
| 255 | 9 | `private static Button action(String word, Runnable go)` |  |

### the table (lines 265-482)

| line | len | member | says |
|---:|---:|---|---|
| 268 | 1 | `static String noteKey(String table, int note)` | A note's key in the screen's open set. |
| 271 | 8 | `static void openAll(SectorStatements.Table t, String table, Set<String> open, IntFunction<Node> notes)` | Every note a statement has, opened (the toolbar's "open every note"). |
| 281 | 3 | `static void closeAll(String table, Set<String> open)` | ...and closed. |
| 298 | 5 | `static VBox table(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c, double base, double baseT...` | The statement itself: its column heads, then each row it shows. |
| 308 | 6 | `static VBox table(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c, double base, double baseT...` | ...with the lines at nothing drawn too, dimmed in their places, when `showNil` is set (UX22: the bank's Its books, the fold "lines at nothing"): every row of the statement, not only those nil() keeps. |
| 322 | 6 | `static int nilCount(SectorStatements.Table t, Columns c)` | How many of a statement's rows the statement leaves off as lines at nothing (nil(), or a line the model's own rule does not show). |
| 329 | 34 | `private static VBox tableOf(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c, double base, do...` |  |
| 372 | 5 | `static boolean nil(SectorStatements.Row r, SectorStatements.Table t, Columns c, Formats.Unit unit)` | Whether a line prints as nothing in every column it has: under half the statement's unit both months (a few hundred dollars, in thousands), or not known. |
| 379 | 14 | `static HBox heads(String nowWord, String thenWord, Columns c)` | The column heads. |
| 394 | 1 | `private static String headStyle()` |  |
| 396 | 9 | `private static Label cell(String text, double width, String style, Pos at)` |  |
| 407 | 34 | `static Node row(SectorStatements.Row r, boolean known, Formats.Unit unit, Columns c, double base, double baseThen, boolean hasN...` | One row: its note number, its label, and its figures, ruled as its kind is. |
| 443 | 39 | `private static HBox lead(SectorStatements.Row r, boolean hasNote, boolean opened, Runnable toggle, String info)` | A row's note number - a door when it opens something - and its label with its (i), set in as its kind is: what row() and columnsRow() put their figures after. |

### a statement in columns (lines 483-667)

| line | len | member | says |
|---:|---:|---|---|
| 492 | 5 | `static VBox columnsTable(SectorStatements.Table t, String table, String[] heads, Set<String> open, IntFunction<Node> notes, Fun...` | A statement in columns, this month (0.7.75): each row's parts and its figure, under `heads` - the statement of changes in equity's share capital, what it kept and revalued, and the total (R3). |
| 498 | 36 | `private static VBox columnsTableOf(SectorStatements.Table t, String table, String[] heads, Set<String> open, IntFunction<Node> ...` |  |
| 536 | 7 | `static boolean nilColumns(SectorStatements.Row r, Formats.Unit unit)` | Whether a line in columns prints as nothing in every one of them (nil()'s rule); a residual never is. |
| 545 | 22 | `static Node columnsRow(SectorStatements.Row r, Formats.Unit unit, boolean hasNote, boolean opened, Runnable toggle, String info)` | One row in columns: its parts, then its figure; ruled as its kind is, and a bottom line's negatives in the verdict's colour. |
| 569 | 23 | `private static Node ruled(String text, double width, String style, String rule)` | A figure in its column, with a rule over it (a subtotal), or over it and two under it (a bottom line). |
| 593 | 9 | `private static Region line()` |  |
| 608 | 11 | `static VBox card(VBox title, HBox toolbar, VBox table)` | A formal statement as a card: its title block, the toolbar, the table. |
| 621 | 8 | `static javafx.scene.layout.FlowPane beside(Node statement, Node ratios)` | A statement card beside its ratios, wrapping the ratios under it on a window too narrow for both. |
| 631 | 31 | `static VBox noteRows(List<SectorStatements.Row> rows, Formats.Unit unit, String sentence)` | A note's rows, this month: a small list under the line it opens (D12: this month only). |
| 664 | 3 | `static VBox noteSentence(String sentence)` | A sentence as a note: what a line is, when it has no parts to list. |

### IN SHORT (lines 668-730)

| line | len | member | says |
|---:|---:|---|---|
| 680 | 4 | `static VBox inShort(String[] labels, double[] now, double[] then, boolean known, String info)` | IN SHORT (the summaries' card): five lines, this month, last month and the change, in the one unit its largest needs (UX8; $ millions until then, which read 0.0 down a young town's) - the statement's own subtotals (D1... |
| 685 | 31 | `private static VBox inShortOf(String[] labels, double[] now, double[] then, boolean known, String info)` |  |
| 718 | 5 | `static String change(double thousands, Formats.Unit unit)` | A column's figure with a sign either way, for a change (the summaries keep their signs, D3). |
| 725 | 5 | `static String sentence(String caps)` | "Gross profit" from "GROSS PROFIT": a statement's line as a sentence's words, for the summaries. |

