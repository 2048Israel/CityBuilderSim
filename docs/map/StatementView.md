# StatementView.java - 649 lines · 38 methods · 11 constants · interface

`ham/citybuildersim/ui/StatementView.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (109), [Kept](Kept.md) (67), [SectorStatements](SectorStatements.md) (36), [Formats](Formats.md) (22), [Statement](Statement.md) (2), [SectorScreen](SectorScreen.md) (1)

**Used by (5):** [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [FinancesScreen](FinancesScreen.md), [KeptBench](KeptBench.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 79 | · the switch |
| 119 | · figures |
| 151 | · the title block |
| 174 | · the toolbar |
| 216 | · the table |
| 404 | · a statement in columns |
| 587 | · IN SHORT |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `StatementView.SUMMARY` | `"Summary", STATEMENT = "Statement"` | The switch's two words: the picture, or the statement (D1: one choice for every page, kept for the session). |
| 46 | `StatementView.TABLE` | `760` | A formal statement's width: its five columns and a label of some fifty characters at the body size. |
| 49 | `StatementView.NOTE_COLUMN` | `28` | The note column. |
| 52 | `StatementView.FIGURE_COLUMN` | `100` | This month's column and last month's: "(9,999,999)" at the body size, and room. |
| 55 | `StatementView.CHANGE_COLUMN` | `96` | The change column. |
| 58 | `StatementView.SHARE_COLUMN` | `64` | The common-size column: "(100.0%)". |
| 61 | `StatementView.INDENT` | `12` | How far a line sits in under its head. |
| 64 | `StatementView.SHARE_MOST` | `10` | A share of the base past this many times it reads "n/m", not meaningful: an outside line against a month with almost no revenue. |
| 67 | `StatementView.GAP` | `Palette.GAP` | The gap between columns. |
| 73 | `StatementView.INDENTED` | `new javafx.geometry.Insets(0, 0, 0, INDENT), NOTE_ROOM = new javafx.geometry....` | The room round an indented label, and under a note's detail (KP2b): one object each. |
| 590 | `StatementView.SHORT_LABEL` | `150, SHORT_FIGURE = 78` | IN SHORT's columns: a label, then this month, last month and the change. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 38 | 612 | **type** `final class StatementView` | A formal statement on the page (0.7.74): SectorStatements' rows set as an accountant sets them - a title block, the columns (note, this month, last month, change, common size), negatives in parentheses, one rule over ... |
| 40 | 1 | `private StatementView()` |  |
| 77 | 1 | **type** `record Columns(boolean then, boolean change, boolean share, String shareWord)` | What the columns show: last month's (off for a statement of the month's movement alone), and the change and the common-size share, each of which the toolbar turns off; `shareWord` heads the share's ("of revenue"), nul... |

### the switch (lines 79-118)

| line | len | member | says |
|---:|---:|---|---|
| 85 | 10 | `static HBox viewSwitch(boolean statement, Consumer<Boolean> pick)` | The switch, at the right of a page strip (board SectorFrame): two segments, the one shown lit. |
| 96 | 13 | `private static Button segment(String word, boolean on, boolean left, Runnable go)` |  |
| 111 | 7 | `static HBox stripWithSwitch(Node strip, Boolean statement, Consumer<Boolean> pick)` | A page strip with the switch at its right end; `statement` null leaves the switch off (Operations, a bank page without one). |

### figures (lines 119-150)

| line | len | member | says |
|---:|---:|---|---|
| 122 | 7 | `static String figure(double thousands, Formats.Unit unit)` | A figure as the statement prints it: in its one unit (D2), grouped, negatives in parentheses (D3), nothing a dash, not known an em dash. |
| 131 | 4 | `private static boolean under(double thousands, Formats.Unit unit)` | Whether a figure is under what its unit's one decimal can say: "<0.1" where its line is on the statement, and no reason to keep a line on it. |
| 137 | 8 | `static String share(double part, double base)` | A part of a base as the common-size column prints it: a tenth of a per cent, in parentheses below nothing; blank on no base, "n/m" past SHARE_MOST. |
| 147 | 3 | `static String units(Formats.Unit unit)` | The units line: "in $ thousands, rounded" (D2: SectorStatements.unit()). |

### the title block (lines 151-173)

| line | len | member | says |
|---:|---:|---|---|
| 154 | 3 | `static VBox titleBlock(String company, String title, String period, Formats.Unit unit)` | The title block: the company, the statement's name, the period and the units. |
| 159 | 14 | `static VBox titleBlock(String company, String title, String period)` | ...for a report whose figures are not all money in one unit (the investor report): the period alone. |

### the toolbar (lines 174-215)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 12 | `static HBox toolbar(Columns c, Runnable change, Runnable share, Runnable openAll, Runnable closeAll)` | The toolbar over a statement: the change column and the common-size column, each on or off, and every note opened or closed at once. |
| 194 | 11 | `private static Button toggle(String word, boolean on, Runnable go)` |  |
| 206 | 9 | `private static Button action(String word, Runnable go)` |  |

### the table (lines 216-403)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 1 | `static String noteKey(String table, int note)` | A note's key in the screen's open set. |
| 222 | 8 | `static void openAll(SectorStatements.Table t, String table, Set<String> open, IntFunction<Node> notes)` | Every note a statement has, opened (the toolbar's "open every note"). |
| 232 | 3 | `static void closeAll(String table, Set<String> open)` | ...and closed. |
| 249 | 6 | `static VBox table(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c, double base, double baseT...` | The statement itself: its column heads, then each row it shows. |
| 256 | 29 | `private static VBox tableOf(SectorStatements.Table t, String table, String nowWord, String thenWord, Columns c, double base, do...` |  |
| 294 | 5 | `static boolean nil(SectorStatements.Row r, SectorStatements.Table t, Columns c, Formats.Unit unit)` | Whether a line prints as nothing in every column it has: under half the statement's unit both months (a few hundred dollars, in thousands), or not known. |
| 301 | 14 | `static HBox heads(String nowWord, String thenWord, Columns c)` | The column heads. |
| 316 | 1 | `private static String headStyle()` |  |
| 318 | 9 | `private static Label cell(String text, double width, String style, Pos at)` |  |
| 329 | 34 | `static Node row(SectorStatements.Row r, boolean known, Formats.Unit unit, Columns c, double base, double baseThen, boolean hasN...` | One row: its note number, its label, and its figures, ruled as its kind is. |
| 365 | 38 | `private static HBox lead(SectorStatements.Row r, boolean hasNote, boolean opened, Runnable toggle, String info)` | A row's note number - a door when it opens something - and its label with its (i), set in as its kind is: what row() and columnsRow() put their figures after. |

### a statement in columns (lines 404-586)

| line | len | member | says |
|---:|---:|---|---|
| 413 | 5 | `static VBox columnsTable(SectorStatements.Table t, String table, String[] heads, Set<String> open, IntFunction<Node> notes, Fun...` | A statement in columns, this month (0.7.75): each row's parts and its figure, under `heads` - the statement of changes in equity's share capital, what it kept and revalued, and the total (R3). |
| 419 | 36 | `private static VBox columnsTableOf(SectorStatements.Table t, String table, String[] heads, Set<String> open, IntFunction<Node> ...` |  |
| 457 | 7 | `static boolean nilColumns(SectorStatements.Row r, Formats.Unit unit)` | Whether a line in columns prints as nothing in every one of them (nil()'s rule); a residual never is. |
| 466 | 22 | `static Node columnsRow(SectorStatements.Row r, Formats.Unit unit, boolean hasNote, boolean opened, Runnable toggle, String info)` | One row in columns: its parts, then its figure; ruled as its kind is, and a bottom line's negatives in the verdict's colour. |
| 490 | 23 | `private static Node ruled(String text, double width, String style, String rule)` | A figure in its column, with a rule over it (a subtotal), or over it and two under it (a bottom line). |
| 514 | 9 | `private static Region line()` |  |
| 529 | 11 | `static VBox card(VBox title, HBox toolbar, VBox table)` | A formal statement as a card: its title block, the toolbar, the table. |
| 542 | 8 | `static javafx.scene.layout.FlowPane beside(Node statement, Node ratios)` | A statement card beside its ratios, wrapping the ratios under it on a window too narrow for both. |
| 552 | 29 | `static VBox noteRows(List<SectorStatements.Row> rows, Formats.Unit unit, String sentence)` | A note's rows, this month: a small list under the line it opens (D12: this month only). |
| 583 | 3 | `static VBox noteSentence(String sentence)` | A sentence as a note: what a line is, when it has no parts to list. |

### IN SHORT (lines 587-649)

| line | len | member | says |
|---:|---:|---|---|
| 599 | 4 | `static VBox inShort(String[] labels, double[] now, double[] then, boolean known, String info)` | IN SHORT (the summaries' card): five lines, this month, last month and the change, in the one unit its largest needs (UX8; $ millions until then, which read 0.0 down a young town's) - the statement's own subtotals (D1... |
| 604 | 31 | `private static VBox inShortOf(String[] labels, double[] now, double[] then, boolean known, String info)` |  |
| 637 | 5 | `static String change(double thousands, Formats.Unit unit)` | A column's figure with a sign either way, for a change (the summaries keep their signs, D3). |
| 644 | 5 | `static String sentence(String caps)` | "Gross profit" from "GROSS PROFIT": a statement's line as a sentence's words, for the summaries. |

