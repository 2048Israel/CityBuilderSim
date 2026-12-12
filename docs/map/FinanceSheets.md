# FinanceSheets.java - 411 lines · 27 methods · 5 constants · interface

`ham/citybuildersim/ui/FinanceSheets.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The wide tables of Finances, made from the model's getters and drawn by {@link SheetTable} (batch UX11, mockup 3).
> 
> <p>WHY. A table drawn cell by cell inside its screen can be asked nothing. These are lists of figures first: a check
> adds a column up and asks that it is the totals row, the page's headline and the model's getter, and that a row it
> was not written for (an instrument the city never sold) is a row like the rest.

**Uses:** [Formats](Formats.md) (45), [FundScreen](FundScreen.md) (22), [Palette](Palette.md) (14), [CorporateBond](CorporateBond.md) (13), [FundView](FundView.md) (13), [CityCalendar](CityCalendar.md) (11), [Money](Money.md) (9), [BookDesk](BookDesk.md) (8), [Debt](Debt.md) (8), [StatementView](StatementView.md) (5), [FinancesScreen](FinancesScreen.md) (4), [Kept](Kept.md) (4), [Game](Game.md) (4), [BondMarket](BondMarket.md) (4), [FloatingRateNote](FloatingRateNote.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (1), [LongTermBond](LongTermBond.md) (1)

**Used by (6):** [BottomConsole](BottomConsole.md), [ConsoleBench](ConsoleBench.md), [FinanceFigures](FinanceFigures.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [MoneyBench](MoneyBench.md)

## Sections

| line | section |
|---:|---|
| 28 | · the book |
| 150 | · a line's months on the books |
| 180 | · the bond market |
| 275 | · the fund's holdings |
| 369 | · what the fund did |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 113 | `FinanceSheets.FLOATER_YIELD` | `"A floater has no fixed yield: this is the return on the payments the market ...` |  |
| 114 | `FinanceSheets.LINKED_YIELD` | `"A linked bond's real yield: the return over the price index.Its nominal yiel...` |  |
| 237 | `FinanceSheets.NO_MARKET` | `List.of(Cell.words(""), Cell.words(""), Cell.words(""))` | A row of many bonds has no one price. |
| 349 | `FinanceSheets.HOLDING_WIDE` | `320` |  |
| 397 | `FinanceSheets.ACTIVITY_WIDE` | `640` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 388 | **type** `final class FinanceSheets` | The wide tables of Finances, made from the model's getters and drawn by {@link SheetTable} (batch UX11, mockup 3). |
| 26 | 1 | `private FinanceSheets()` |  |

### the book (lines 28-149)

| line | len | member | says |
|---:|---:|---|---|
| 31 | 1 | `static String header(Formats.Unit unit)` | The unit a table's money columns are in, for a heading: "$ millions". |
| 34 | 3 | `static Cell gain(double v, Formats.Unit unit)` | A signed figure in a table, green for a gain and red for a loss; nothing at all is a dash. |
| 39 | 3 | `static String gainTone(double v)` | A gain's colour, a loss's, and nothing's. |
| 44 | 4 | `static String ofCarried(double share)` | A share of what a line is carried at, signed, for the quiet word under a gain; ten times it and over, how many times it is worth. |
| 50 | 6 | `static Formats.Unit bookUnit(BookDesk desk)` | The unit of the book's money columns: what the largest of its lines and its totals needs, closing it included. |
| 61 | 51 | `static Sheet book(BookDesk desk, Consumer<Debt> open, Consumer<Debt> close)` | EVERY LINE of the city's paper, by when it falls due, and the book's own totals under them: the desk's, struck once (Game.bookDesk()), so every total is the sum of its column. |
| 117 | 8 | `static String coupon(BookDesk.Line l)` | A line's coupon in the table: a bill "discount", a floater "policy + 18 bp", a linker "1.63% real", the rest in hundredths, so no coupon is a fraction's glyph the figures' face has not got. |
| 127 | 8 | `static String lineSub(BookDesk.Line l)` | The line under a line's name: its term, when it was sold, what it has left, and whether it was reopened or can be called. |
| 136 | 13 | `private static Button closeButton(BookDesk.Line l, Consumer<Debt> close)` |  |

### a line's months on the books (lines 150-179)

| line | len | member | says |
|---:|---:|---|---|
| 153 | 26 | `static Sheet months(List<Debt.BooksMonth> ahead, int month, Formats.Unit unit)` | THE NEXT SIX MONTHS ON THE BOOKS: a row a month, what each opens and closes at and what moves it between; the months' own sums under them. |

### the bond market (lines 180-274)

| line | len | member | says |
|---:|---:|---|---|
| 183 | 1 | `static String bondName(CorporateBond b)` | How a bond is named in its tables and its picker: its issuer and its number. |
| 189 | 43 | `static Sheet issues(Game g, String asked, boolean flat, java.util.Set<String> open, Consumer<String> fold, java.util.function.I...` | EVERY ISSUE on the bond market: a business a row that opens to its bonds (`open`'s "bonds:" and its name), or with `flat` every bond a row by when it falls due; asked for some (`asked`), those bonds and no totals. |
| 234 | 1 | `private static String asked(CorporateBond b)` | What the bonds' boxes find one by beside its name, in both tables: the month and the year it falls due, and its coupon. |
| 239 | 11 | `private static Row bond(BondMarket market, CorporateBond b, int month, Formats.Unit unit, boolean kept, java.util.function.IntC...` |  |
| 251 | 3 | `private static Cell held(double v, Formats.Unit unit)` |  |
| 256 | 18 | `static Sheet bondPicker(Game g, String asked, int shown, java.util.function.IntConsumer book)` | The bonds to pick a book from, the largest first and the one on show marked: some of them when asked. |

### the fund's holdings (lines 275-368)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 66 | `static Sheet holdings(Game g, String asked, boolean landed, java.util.Set<String> open, Consumer<String> fold, Consumer<String>...` | EVERY HOLDING of the fund by its kind, a bond's issuer as one row that opens to its bonds and the shares too small to name as one that opens to them, its cash, and under them the fund's worth (Game.fundValue()): the w... |
| 351 | 9 | `private static Row holding(FundScreen.Holding h, FundView.Position p, Formats.Unit unit, boolean landed, Consumer<String> secur...` |  |
| 361 | 1 | `private static Cell shareOf(double share)` |  |
| 363 | 1 | `private static double cost(FundView.Position p)` |  |
| 365 | 1 | `private static double gained(FundView.Position p)` |  |
| 367 | 1 | `private static double earned(FundView.Position p)` |  |

### what the fund did (lines 369-411)

| line | len | member | says |
|---:|---:|---|---|
| 375 | 21 | `static Sheet activity(Game g, List<FundScreen.Act> acts, FundView.ActivityTotals totals, String whose, java.util.Set<String> op...` | WHAT THE FUND DID over some months, newest first: a month is a heading, a line a row, and a line of many (the rule's trades on one side of one market, a month's write-downs of one sector) a row that opens to them; the... |
| 400 | 4 | `private static String nth(java.util.Map<String, Integer> twice, String key)` | A row's key, told from another line of the same month and words. |
| 405 | 4 | `private static List<Cell> done(FundScreen.Act a)` |  |
| 410 | 1 | `private static String signedWords(double v)` |  |

