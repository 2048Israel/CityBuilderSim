# HomeRowsCheck.java - 1,144 lines · 53 methods · 13 constants · harnesses

`ham/citybuildersim/HomeRowsCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> A lot's sale takes its rows whole, oldest first (WRS1, HomeMarket.sellLot()): the rows of one seller kind and class at one ask are sold in the
> order they have been listed longest; the rows the sale reaches past are sold whole and leave the book; the rows it ends in, listed as many
> months as each other, share what is left pro rata to their homes; each row sold is paid its homes at its own ask, and a row the sale does
> not reach is not touched. And a seller who must sell is cut to the market (WRS1, HomeMarket.markAsksDown()): at the month's markdown a row of an
> estate, an outbound, a default, a spare home or a trade never asks over the class's quote read down to the grid, and never rises; but a spare
> home's owners and a trader live on and nobody has defaulted, so their row is cut no lower than what its homes owe (REV-WRS1, owesPoint()).
> 
> WHY: a city's rows grew with its age, not its homes: SSP1's KeptCheck city held 143,312 rows for 864 homes at month 1,224. A sale that took a
> share of every row (pro rata to homes) never emptied one, so a seller kept a row for every spell of its homes unsold; and in a falling market
> each row stayed on its own schedule over the market, unsold, while each month's fresh homes entered under it as a row of their own (KeptCheck's
> city on the laptop: main 50,750 rows at month 1,229 at a median 2.0 times the quote; a twin with whole rows alone 143,837 at month 1,129 at 11.8
> times), so whole rows alone did not bound them. A seller who must sell does not hold out over the market.
> 
> What this has to prove (the brief of WRS1):
>  1. a lot of five rows from five cells, listed four, three, two, one and no months, sold less than its rows and more than its oldest: the oldest
>     rows the sale reaches past are gone, the row it ends in sold the rest, every row it did not reach keeps its homes, balance, owed claims, months
>     listed and ask to the bit; and the same again for a second sale. This FAILS on main's pro rata, where every row shrank and none emptied;
>  2. two rows listed as many months, the sale ending in them: each sells the same share of its homes and both stay; and the same book with its
>     rows in the reverse order sells each row the same homes: no seller goes first by the rows' order;
>  3. every price kept: each row sold is paid its homes times its own ask, read per row in the defaulted cells' savings; the lot's ask is each row's
>     to the bit, and no row's ask in the whole book moved through the sale;
>  4. the homes sold are main's, given the same buyers: a city whose lot is five rows and a city whose lot is those rows' homes and claims as one row
>     close the same homes, value, loan, premium, tax and down payment, to Real Estate and to a household, and make the class the same trade;
>     and what the rows sold adds to what was bought;
>  5. money is conserved: what the buyer paid is what the sellers booked (the claims paid and the nets), for an estate's, a default's and an
>     outbound's lot, rows with loans and claims, with none, and one whose loan is over its price, sold to Real Estate and to a household;
>  6. an old save's many rows empty as they sell: sixty-four rows of one lot in eight ages, saved and loaded, then ten months of sales and
>     months: the rows never rise in number, each month's emptied rows are the oldest, and once the sales have taken as many homes as the oldest
>     rows held those rows are gone;
>  7. the market cut: rows of each of the five kinds a seller who must sells by (an estate's, an outbound's, a default's, a spare home's and a
>     trade's), put up at a held quote, then the quote 30% down and held, one month: every row that stood over the new market point asks exactly
>     the class's quote read down to the grid, to the bit; a row under it stepped one point down, uncut; no row's ask rose; an exit over the market
>     keeps its own schedule, uncut; the asked value's fall is the month's markdown flow; no money moved; and the cut lands on the market's
>     point, never on another row's ask. This FAILS on main, where the rows stay over the market;
>  8. a falling market keeps a seller's rows few: one seller taking in homes every month for 24 months while the held quote falls 4% a month
>     (faster than the markdown) holds at most JOIN_STEPS + 1 rows at the end, each at or under the market, and every home. On main it held a
>     row a month, 24;
>  9. down only: after the cut, the held quote raised 20% a month for six months lifts no row's ask in any month, the rows step down their
>     schedule from the cut point, and the months listed are kept through the cut;
> 10. a seller who lives on (REV-WRS1): a spare home's and a trader's rows under their loans, over the market the month falls to, are cut no
>     lower than the least point of the grid that pays what each home will owe at its next sale, and never over their schedule; a deeper one keeps
>     its schedule; an estate's and a default's rows under water alike are cut to the market; and each of the first two, sold whole at its ask after
>     the month's accrual, is not sold short: nothing from its owners' savings, nothing owed still. This FAILS without HomeMarket.owesPoint().
> 11. two of one seller's asks survive a rising market, then meet within a discount band after a quote cycle; the price, age, homes and claims
>     of the meeting hold through a save and the next sale, while another cell, insurance or an owner's debt keeps its own row.
> 12. a row with a discount already taken stays within the same allowance through a second possible meeting, including after reload;
> 13. fresh homes keep a quote cycle of their own schedule, even after joining an older row whose average age already exceeds that cycle;
> 14. a trade arriving after listing finishes a quote cycle of actual listings before the row it joined can meet a lower ask.
> 
> The fixtures are built through the model: rows taken in (HomeMarket.takeIn()) month by month, a month between (HomeMarket.month(), listing them
> and marking them down), with the class's quote held (as RES5Check.putUp() holds it) at the grid point the older rows have been marked down to, so
> a fresh row enters at the older rows' ask: one lot, of rows of different cells and months listed. Nothing is set but that quote and, in
> section 2's twin, the order of the book as a save holds it. Real Estate is the buyer of most sales (its cash set high), a household of some.
> WRS1: every fixture holds the classes' quotes through its months (HomeMarket.holdQuotes(), again on section 6's reloaded twin: the switch is not
> saved): the quote a fixture sets is the market its rows are built against, and unheld a quote set over the lender's value (ASK_OVER times it)
> leans back about 8% within the month, so the market at the markdown would be far under the rows, and the cut would take them there.

**Uses:** [HomeMarket](HomeMarket.md) (66), [HomeMarketCheck](HomeMarketCheck.md) (26), [Game](Game.md) (9), [EconomyManager](EconomyManager.md) (4), [RES5Check](RES5Check.md) (3), [Household](Household.md) (2), [HousingInventory](HousingInventory.md) (1)

## Sections

| line | section |
|---:|---|
| 144 | fixtures |
| 317 | 1 |
| 360 | 2 |
| 407 | 3 |
| 460 | 4 |
| 518 | 5 |
| 555 | 6 |
| 631 | 7 to 9: the market cut (WRS1, HomeMarket.markAsksDown()) |
| 858 | 10: a seller who lives on (REV-WRS1 P1, HomeMarket.owesPoint()) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 85 | `HomeRowsCheck.ASK_OVER` | `50` | What the rows ask, in times the class's quote: over the lender's value, so Real Estate's month buys none of them while the rows are built. |
| 87 | `HomeRowsCheck.TITLES` | `20` | The homes the households are given to hand to the sellers: a freehold class holds this many vacant (RES5Check.freehold()), and no fixture's rows come to more. |
| 89 | `HomeRowsCheck.RE_CASH` | `1e8` | Real Estate's cash for a sale: more than any lot here costs. |
| 91 | `HomeRowsCheck.TOL` | `1e-12` | What a figure may differ from its twin's before a check calls it moved: a rounding of the arithmetic. |
| 93 | `HomeRowsCheck.HOUSEHOLDS` | `1000, RICH_SAVINGS = 1e6` | The households of each cell, and what each saves when a household buys (a seller's cell is given none: its receipts are then read whole). |
| 363 | `HomeRowsCheck.TIED` | `{ Row.owing(Kind.ESTATE, 0, 0, 3.0, true, 1), Row.owing(Kind.ESTATE, 2, 1, 2....` | The book of section 2: an estate's row listed three months, two rows listed one month (the tie, of other homes), and a row not listed. |
| 558 | `HomeRowsCheck.SALE_MONTHS` | `10, SALES_OF_THE_BOOK = 12, BOOK_AGES = 8, ROWS_AN_AGE = 8` | Section 6: the months of sales, the sales a book of homes would take to sell out (each a share of it), the ages of its rows and the rows of an age. |
| 560 | `HomeRowsCheck.DUST` | `1e-9` | The slack a sum of homes may differ from the rows' before a month is said to have sold one more: the model's own dust. |
| 637 | `HomeRowsCheck.AT_MID` | `.85, AT_LO =.5, FALLS_TO =.7` | The market a staged book is put up at, as fractions of the first quote held (the grid's point n0): a second estate's row between, the rows that will stand under the market at half, and the market the month then falls ... |
| 639 | `HomeRowsCheck.MUST` | `{ Kind.ESTATE, Kind.DEFAULT, Kind.SPARE, Kind.TRADE, Kind.OUTBOUND }` | The sellers who must, as the book takes them in: an estate's, a default's, a spare home's, a trade's (the cells 0 to 3) and an outbound's (no cell). |
| 641 | `HomeRowsCheck.OVER_HOMES` | `1.5, UNDER_HOMES = 1, MID_HOMES = 1.2` | A staged book's rows in homes: each kind's row that stands over the market, each kind's under it, and the second estate's between. |
| 643 | `HomeRowsCheck.MID` | `Row.plain(Kind.ESTATE, 0, 4, MID_HOMES)` | The second estate's row, a cell of its own (its seller's row between the first estate's and the market). |
| 861 | `HomeRowsCheck.UNDER_WATER` | `.9, DEEP = 1.2` | Section 10: the loans of the rows under water, in times the first quote held: over the market the month falls to and under the rows' schedule; and deeper, over their schedule too. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 81 | `static int fails` |  |
| 82 | `static int checks` |  |
| 160 | `final Game g` |  |
| 161 | `final HomeMarket hm` |  |
| 162 | `final Key key` |  |
| 163 | `final double rate` |  |
| 164 | `final List<Household> cells` |  |
| 165 | `final int n0` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 79 | 1066 | **type** `public class HomeRowsCheck` | A lot's sale takes its rows whole, oldest first (WRS1, HomeMarket.sellLot()): the rows of one seller kind and class at one ask are sold in the order they have been listed longest; the rows the sale reaches past are so... |
| 95 | 5 | `static void check(String label, boolean ok)` |  |
| 101 | 3 | `static void close(String label, double got, double want, double rel)` |  |
| 105 | 4 | `static void section(String title)` |  |
| 110 | 33 | `public static void main(String[] args)` |  |

### fixtures (lines 144-316)

| line | len | member | says |
|---:|---:|---|---|
| 150 | 7 | **type** `record Row(Kind kind, int month, int cell, double homes, boolean insured, double loan, double owedLoan, dou...` | One row to take in: its seller kind, the month it comes in (0 the first), the cell it comes from (an outbound's none), its homes, whether its loan is insured, and its claims as multiples of the lot's ask per home: the... |
| 151 | 1 | `static Row plain(Kind kind, int month, int cell, double homes)` _(in HomeRowsCheck.Row)_ |  |
| 153 | 3 | `static Row owing(Kind kind, int month, int cell, double homes, boolean insured, double k)` _(in HomeRowsCheck.Row)_ | A row with a loan and a month of each claim, each the more for k, so no two rows' claims are alike. |
| 159 | 37 | **type** `static final class Book` | A home city, a freehold class, its cells (each of a thousand households) and the grid point the first rows ask. |
| 168 | 8 | `Book(Game g, Key key)` _(in HomeRowsCheck.Book)_ | A city loaded from a save, its class: no cells, and no titles handed out again. |
| 177 | 15 | `Book(Game g, Key key, boolean rich)` _(in HomeRowsCheck.Book)_ |  |
| 194 | 1 | `String cellName(Row r)` _(in HomeRowsCheck.Book)_ | A row's cell as the market keys it: a working cell's, or past the cells there are a name no household answers to (section 6's); an outbound's none. |
| 197 | 9 | `static Book book(String label, boolean rich, int cells)` |  |
| 208 | 5 | `static void quote(Book b, double q)` | Holds the class's quote, as a save would: the rows that come in next ask it (read down to the grid). |
| 215 | 3 | `static void takeIn(Book b, Row r, double ask)` | Takes a row in, as a leaver's, an estate's or a default's homes come in: its claims in multiples of `ask`, the lot's ask per home. |
| 219 | 8 | `static void takeIn(Book b, Row r, double ask, double lateShare)` |  |
| 233 | 8 | `static void build(Book b, Row[] rows, int months)` | The rows built month by month: at month m the quote is held at the grid point the rows already in have been marked down to, and the rows of month m come in at it; a month's market then lists and marks down every row. |
| 242 | 1 | `static boolean bits(double a, double b)` |  |
| 244 | 4 | `static Cohort row(List<Cohort> rows, Kind kind, String cell, boolean insured)` |  |
| 249 | 1 | `static Cohort at(Book b, List<Cohort> rows, Row r)` |  |
| 252 | 5 | `static boolean same(Cohort a, Cohort b)` | Two copies of a row alike in every figure, to the bit. |
| 258 | 1 | `static Listing lot(Book b, Kind kind)` |  |
| 261 | 26 | `static boolean fixture(String what, Book b, Row[] rows, int months)` | The book as built: every row in, its homes, its months listed (the months since it came in), one ask to the bit, and each kind's rows one lot. |
| 289 | 5 | `static double booked(HomeMarket hm)` | What the sellers book of a sale: the claims they were paid and the nets they were left, less what their owners paid in from their savings. |
| 296 | 1 | **type** `record Sale(Closed closed, double ask, List<Cohort> before, List<Cohort> after, double reFall, double booked)` | A sale as it was made: what closed, the lot's ask, the book before and after, Real Estate's cash fall and what the sellers booked. |
| 299 | 12 | `static Sale sell(Book b, Kind kind, double q, String buyer)` | A lot of a kind sold q homes, to Real Estate (buyer null: its cash set high) or to a household cell (the first tier, the bank given room). |
| 312 | 1 | `static double total(List<Cohort> rows)` |  |
| 315 | 1 | `static double lost(Sale s)` | The homes the rows lost in a sale, summed. |

### 1 (lines 317-359)

| line | len | member | says |
|---:|---:|---|---|
| 325 | 34 | `static void wholeRows()` | Five rows of one lot (an estate's, five cells, listed four, three, two, one and no months, each with its own loan and claims), then two sales to Real Estate, each reaching past some rows and ending in the next. |

### 2 (lines 360-406)

| line | len | member | says |
|---:|---:|---|---|
| 370 | 36 | `static void ties()` | Rows listed as many months, the sale ending in them: built through the model, in two cities alike. |

### 3 (lines 407-459)

| line | len | member | says |
|---:|---:|---|---|
| 415 | 44 | `static void prices()` | Five defaulted rows of five cells (their households keep no savings, so what a cell is paid is what its savings come to), no loan on them, listed four, three, one, one and no months; an estate's row at another ask bes... |

### 4 (lines 460-517)

| line | len | member | says |
|---:|---:|---|---|
| 463 | 4 | `static double[] trade(Book b)` | What a class traded in the month so far: the homes and the value its closings made. |
| 473 | 44 | `static void twins()` | Two cities built the same way, the same purchases: one holds an estate's lot of four rows (four cells, four months listed, claims on each), the other the same homes and claims as ONE row asking the same, where the old... |

### 5 (lines 518-554)

| line | len | member | says |
|---:|---:|---|---|
| 526 | 28 | `static void money()` | Three lots, an estate's of four rows, a defaulted of three and a leaver's of two, listed a few months each: loans and claims on some rows, none on others, a loan on one over what its homes ask (an insured one, the tre... |

### 6 (lines 555-630)

| line | len | member | says |
|---:|---:|---|---|
| 568 | 62 | `static void oldBook()` | An old save's book (a long city's on main held rows for every spell of its homes unsold): sixty-four rows of an estate's lot, eight a month for eight months, so eight months listed, eight rows of each, at one ask. |

### 7 to 9: the market cut (WRS1, HomeMarket.markAsksDown()) (lines 631-857)

| line | len | member | says |
|---:|---:|---|---|
| 646 | 1 | `static Row over(int i)` | Each kind's row that will stand over the market. |
| 649 | 1 | `static Row under(int i)` | ...and its row that will stand under it (an insured loan's: a row of its own beside the over row, of the same seller). |
| 651 | 4 | `static HomeMarket.Exit exitOf(Book b)` |  |
| 657 | 1 | `static boolean sameSeller(Cohort a, Cohort c)` | Whether two rows are one seller's, of one insurance: the rows no sale or markdown moves homes between. |
| 663 | 9 | `static boolean noRise(List<Cohort> before, List<Cohort> after)` | No home's ask rose through a month: in each seller's rows the homes asking at least a price are no more after than before, at every price an after row asks (the rows are the same homes: nothing came in and nothing sold). |
| 679 | 22 | `static Book staged(String label)` | The book the market-cut sections cut: every kind of seller who must has a row under the market (put up at half the first quote held) and a row over it (put up at that quote, the month's markdown has stepped both a poi... |
| 707 | 54 | `static void marketCut()` | A staged book, the held quote then 30% down, one month: no intake, no sale, and every standing the section reads is the model's (the market's point is the class's quote read down to the grid after the month, hm.gridFl... |
| 768 | 27 | `static void fallingMarket()` | One seller of the sellers who must, an estate, taking in a tenth of a home every month for 24 months while the held quote falls 4% a month, faster than the markdown (1%): each month's homes enter at the quote's point ... |
| 801 | 56 | `static void downOnly()` | A staged book cut by a quote 30% down, held; then the quote raised 20% a month for six months, held, the market going far over every row (a lift of the rows to the market would show). |

### 10: a seller who lives on (REV-WRS1 P1, HomeMarket.owesPoint()) (lines 858-1144)

| line | len | member | says |
|---:|---:|---|---|
| 864 | 1 | `static Row wet(Kind kind, int cell, boolean insured, double loan)` | A row of section 10, put up at the first quote held: its loan in times that quote, and a month of each claim. |
| 867 | 7 | `static Listing lotWith(Book b, Row r)` | The lot that holds a row, and the row alone in it: null otherwise. |
| 876 | 1 | `static double owed(Cohort c)` | What a row's homes owe in all, as a sale counts it (HomeMarket.soldShort()): the loan and every claim. |
| 887 | 69 | `static void livesOn()` | A book of five rows put up at a held quote and listed a month, each with a loan: a spare home's and a trader's under water (their loans 0.9 times that quote, over the market the month then falls to and under their sch... |
| 958 | 64 | `static void seasonedRows()` | A rising quote strands two asks past the intake band, then both sell-side rows finish one quote cycle unsold. |
| 1023 | 17 | `static void claimsAfterMeeting(Cohort a, Cohort b, HomeMarket.ClassRow charges, Cohort joined)` |  |
| 1041 | 4 | `static boolean positiveClaims(Cohort c)` |  |
| 1046 | 5 | `static void putHalfHome(Book b, Kind kind, int point)` |  |
| 1052 | 4 | `static void listAt(Book b, int quotePoint, int months)` |  |
| 1057 | 3 | `static boolean offers(Book b, int point, double homes)` |  |
| 1062 | 23 | `static void cumulativeDiscount()` | At a band boundary, the same half home would use up its allowance twice in two months without a cumulative limit. |
| 1086 | 27 | `static void freshInAnOldRow()` |  |
| 1114 | 30 | `static void tradeAfterListing()` |  |

