# FinancesPanelCheck.java - 689 lines · 33 methods · 5 constants · harnesses

`ham/citybuildersim/FinancesPanelCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is
> the model's and the row's it stands over, every table adds up to its totals row, and what the fund made is what its
> chart shows.
> 
> WHY (UX11, 2026-12-01). Study UX1's audit of Finances (docs/studies/ux1/audit-3-sectors-government-finances.md): pages drawn for
> 1,480 px, the six doors at the hub's foot, twelve chips for 173 bonds, settings drawn as tabs, "+5.9% over 10Y" beside a
> line that fell, a debt service whose headline was one measure in one city and another in the next, and two rates called
> THE RATE. A headline that contradicts its table throws nothing; it has to be read off the page and held to its row.
> 
> WHAT THIS HAS TO PROVE, on a town of today in the real window (ui.FinancesBench), its paper on the book, two businesses'
> bonds out, the fund with shares, bonds and cash:
> 
>   1. EVERY PAGE OPENS IN THE PANEL and laid wide: the path names it, the figures given to its head are all drawn, and
>      nothing is past the sheet's side, cut to an ellipsis, over other words or under the least type. At 1920 x 1080 and
>      at the laptop's 1536 x 864; and a month lands on each.
> 
>   2. EACH HEADLINE IS ITS GETTER, and the words it is drawn in are the getter's own: page by page, figure by figure.
> 
>   3. EACH TABLE ADDS UP: the rows of a column that has a total sum to it, and the total is the model's: the book, every
>      issue (by business, by due date, a business opened), the fund's holdings, what it did.
> 
>   4. A HEADLINE EQUALS ITS ROW: the book's five its totals row, a line's five its row, the bond market's its totals row, a
>      bond's its row, the fund's worth, cash and made its table's, a security's its holding.
> 
>   5. WHAT THE FUND MADE IS WHAT ITS CHART SHOWS: over each range the worth at its start, what was put in, what was taken
>      out and what was made come to the worth at its end, the made is the return's own, and the page writes all five; the
>      chart opens on the worth alone.
> 
>   6. DEBT SERVICE IS ONE MEASURE IN EVERY CITY: the same label first with paper and with none, on the take and with none.
> 
>   7. TWO RATES ARE TWO NAMES: what the city borrows at is YOUR RATE and what the central bank sets is POLICY RATE, on every
>      page with either; no page of Finances has a figure called THE RATE; no page of the fund says "the dial".
> 
>   8. SETTINGS ARE SETTINGS, the doors are first: the pages' choices are options of a setting; Pay in and Draw out stand
>      in the first screenful of Rules and cash in both forms; the hub's seven doors stand over its other cards in the panel,
>      and each opens its page.
> 
>   9. FOUND, NOT SCROLLED FOR: words typed on the issues, on the bond's book and on the holdings keep the rows that have
>      them and no others; a bond's row opens its book; a word nothing has says so.
> 
>  10. A LINE AND A COLUMN NOT WRITTEN FOR: a table takes a row with more figures than it has columns, one with fewer, a
>      name longer than its column and a group of columns of its own, and fits.

**Uses:** [FundView](FundView.md) (18), [BondMarket](BondMarket.md) (11), [CorporateBond](CorporateBond.md) (11), [Money](Money.md) (10), [FinancesBench](FinancesBench.md) (7), [FollowBench](FollowBench.md) (6), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [FrameBench](FrameBench.md) (3), [LongTermBond](LongTermBond.md) (3), [OrderBook](OrderBook.md) (2), [NationalAccounts](NationalAccounts.md) (2), [BookDesk](BookDesk.md) (2), [CityCalendar](CityCalendar.md) (2), [DebtManager](DebtManager.md) (1), [HistorySave](HistorySave.md) (1)

## Sections

| line | section |
|---:|---|
| 124 | THE CITY |
| 210 | 1: EVERY PAGE, IN BOTH FORMS |
| 249 | 2: EACH HEADLINE IS ITS GETTER |
| 351 | 3: EACH TABLE ADDS UP |
| 443 | 4: A HEADLINE EQUALS ITS ROW |
| 489 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 525 | 6: DEBT SERVICE, ONE MEASURE |
| 576 | 7: TWO RATES, TWO NAMES |
| 602 | 8: SETTINGS AND DOORS |
| 635 | 9: FOUND |
| 676 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 73 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 80 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 83 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 86 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 607 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static int fails` |  |
| 63 | `static PrintStream out` |  |
| 104 | `static Game g` |  |
| 105 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 630 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 65 | 1 | `static void check(String label, boolean ok)` |  |
| 67 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 75 | 1 | `static boolean same(double a, double b)` |  |
| 77 | 1 | `static void close(String label, double a, double b)` |  |
| 88 | 15 | `public static void main(String[] args) throws Exception` |  |
| 107 | 16 | `static void run() throws Exception` |  |

### THE CITY (lines 124-209)

| line | len | member | says |
|---:|---:|---|---|
| 129 | 18 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 148 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 159 | 7 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, a linker, a floater and one owed abroad. |
| 168 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 186 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 199 | 10 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 210-248)

| line | len | member | says |
|---:|---:|---|---|
| 214 | 27 | `static void walk() throws Exception` |  |
| 242 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 249-350)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 260 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 262 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 264 | 64 | `static void getters() throws Exception` |  |
| 329 | 5 | `static CorporateBond largest()` |  |
| 336 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 345 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 351-442)

| line | len | member | says |
|---:|---:|---|---|
| 356 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 362 | 4 | `static Line row(Table t, String id)` |  |
| 368 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 375 | 55 | `static void tables() throws Exception` |  |
| 431 | 11 | `static void issues(String what, int rows) throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 443-488)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 41 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 489-524)

| line | len | member | says |
|---:|---:|---|---|
| 493 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 525-575)

| line | len | member | says |
|---:|---:|---|---|
| 529 | 46 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 576-601)

| line | len | member | says |
|---:|---:|---|---|
| 580 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 602-634)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 25 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 635-675)

| line | len | member | says |
|---:|---:|---|---|
| 639 | 36 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 676-689)

| line | len | member | says |
|---:|---:|---|---|
| 680 | 9 | `static void strange() throws Exception` |  |

