# GapFundingCheck.java - 432 lines · 20 methods · 2 constants · harnesses

`ham/citybuildersim/GapFundingCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The model behind the page a short order opens (GapFunding): how the gap past the cash is paid, and for how long.
> 
> WHY (UX16, 2026-12-03). Jerus, 2026-11-27, on the page "buy on credit" opens: "should also be updated and show a few more options",
> and "a quick (change duration) dropdown". The page offered a 20-year bond and a 6-month bill; it offers now the overdraft, a bill of 3, 6
> or 12 months, a bond of 5, 10, 20 or 30 years and only what the cash covers. Money moves by each, so each must book what it quoted, and
> the card a one-click order meets must be today's to the cent.
> 
> What this has to prove (BorrowCheck's trading town, its bidders handed what fills a sale):
> 
>   1. The default is today's: the cards open at today's terms, and their quotes and what they book are the page's of before to the bit -
>      on twin towns, one paying the old page's way and one GapFunding's, the cash, the paper and the debt the same after the order and
>      after the month that follows.
>   2. Every term quotes the model's own: each bill and bond is Game's quote for the same gap, term, lot and cap, and the borrow screen's
>      (Borrowing.quote()) for the same bill's cash or bond's face; a quote is a look; its month's cost is the paper's own; the rate moves
>      as the term does.
>   3. Each choice issues exactly what it quoted: the cash raised, the face owed, the coupon a month and the debt, to the cent, and the order
>      then placed - at every term.
>   4. The overdraft: an order within its room is placed, the cash under by what the quote said it adds, the city's debt up by that to the
>      cent and its month's interest the advances' own; past the room, or with the ceiling reached, nothing is placed and nothing moves;
>      the room is the central bank's rule (discretionaryRoom()) on an overdrawn treasury too; and once the order is placed nothing else
>      goes under, even when the order throws.
>   5. Only what the cash covers: a run cut to the most the cash buys - whole orders, then the first cut - placed whole with nothing
>      borrowed, and one more of the cut order past the cash; the land office's plots the same.
>   6. "More…": the borrow screen's ask is the least whose sale raises the gap, the screen's own "cover the gap".
>   7. The months after close in the money audit, to its tolerance, with everything above on the books.

**Uses:** [GapFunding](GapFunding.md) (64), [Game](Game.md) (34), [BuildingsTemplate](BuildingsTemplate.md) (22), [Borrowing](Borrowing.md) (10), [CentralBank](CentralBank.md) (10), [Auction](Auction.md) (7), [BorrowCheck](BorrowCheck.md) (6), [DebtQuote](DebtQuote.md) (5), [TreasuryCheck](TreasuryCheck.md) (2), [DebtMoneysCheck](DebtMoneysCheck.md) (2), [DebtManager](DebtManager.md) (1), [TreasuryLine](TreasuryLine.md) (1), [PriceLevel](PriceLevel.md) (1)

**Used by (3):** [BorrowScreenCheck](BorrowScreenCheck.md), [FundingPageCheck](FundingPageCheck.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 147 | · 1. the default is today's |
| 186 | · 2. every term quotes the model's own |
| 229 | · 3. each choice issues exactly what it quoted |
| 257 | · 4. the overdraft |
| 356 | · 5. only what the cash covers |
| 419 | · 6. more… |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `GapFundingCheck.CENT` | `BorrowCheck.CENT` | The model's unit is a thousand, so a cent is a hundred-thousandth of it. |
| 47 | `GapFundingCheck.ORDER` | `6` | How many of the order the fixture asks for: several, so the cash can cover some and not all. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `static int fails` |  |
| 39 | `static int asserted` |  |
| 40 | `static PrintStream out` |  |
| 41 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 397 | **type** `public final class GapFundingCheck` | The model behind the page a short order opens (GapFunding): how the gap past the cash is paid, and for how long. |
| 49 | 5 | `static void check(String label, boolean ok)` |  |
| 55 | 6 | `static void cent(String label, double actual, double expected)` |  |
| 62 | 6 | `static void bit(String label, double actual, double expected)` |  |
| 69 | 5 | `static<T> T quietly(Supplier<T> work)` |  |
| 75 | 3 | `static Game town(String label)` |  |
| 79 | 3 | `static void month(Game g)` |  |
| 84 | 3 | `static BuildingsTemplate house(Game g)` | The order the fixtures place: Houses, a city's own build, several of them. |
| 88 | 5 | `static LinkedHashMap<BuildingsTemplate, Long> run(BuildingsTemplate t, long n)` |  |
| 95 | 8 | `static boolean place(Game g, java.util.Map<BuildingsTemplate, Long> run)` | Every order of the run placed in turn, as the page's goAhead() places it; true when all were. |
| 105 | 7 | `static double shortOf(Game g, java.util.Map<BuildingsTemplate, Long> run, double share)` | The cash set to this share of the run's invoice, between months, as BorrowCheck overdraws its town: the order is short by the rest. |
| 113 | 3 | `static boolean closes(Game g)` |  |
| 117 | 10 | **type** `record Books(double cash, double principal, double coupon, double debt, int month)` |  |
| 118 | 4 | `static Books of(Game g)` _(in GapFundingCheck.Books)_ |  |
| 122 | 4 | `boolean same(Books o)` _(in GapFundingCheck.Books)_ |  |
| 128 | 18 | `public static void main(String[] args)` |  |

### 1. the default is today's (lines 147-185)

| line | len | member | says |
|---:|---:|---|---|
| 149 | 36 | `static void theDefault()` |  |

### 2. every term quotes the model's own (lines 186-228)

| line | len | member | says |
|---:|---:|---|---|
| 188 | 40 | `static void everyTerm()` |  |

### 3. each choice issues exactly what it quoted (lines 229-256)

| line | len | member | says |
|---:|---:|---|---|
| 231 | 25 | `static void eachIssues()` |  |

### 4. the overdraft (lines 257-355)

| line | len | member | says |
|---:|---:|---|---|
| 259 | 96 | `static void overdraft()` |  |

### 5. only what the cash covers (lines 356-418)

| line | len | member | says |
|---:|---:|---|---|
| 358 | 60 | `static void cashCovers()` |  |

### 6. more… (lines 419-432)

| line | len | member | says |
|---:|---:|---|---|
| 421 | 11 | `static void more()` |  |

