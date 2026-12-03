# FinancesPanelCheck.java - 918 lines · 37 methods · 8 constants · harnesses

`ham/citybuildersim/FinancesPanelCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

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
>   2. EACH HEADLINE IS ITS GETTER, and the words it is drawn in are the getter's own: page by page, figure by figure. Its note
>      is written, whole where there is room, and what it means is said on hovering, in both forms (section 1's walk).
> 
>   3. EACH TABLE ADDS UP: the rows of a column that has a total sum to it, and the total is the model's: the book, every
>      issue (by business, by due date, a business opened), the fund's holdings, what it did.
> 
>   4. A HEADLINE EQUALS ITS ROW: the book's five its totals row, a line's five its row, the bond market's its totals row, a
>      bond's its row, the fund's worth, cash and made its table's, a security's its holding.
> 
>   5. WHAT THE FUND MADE IS WHAT ITS CHART SHOWS: over each range the worth at its start, what was put in, what was taken
>      out and what was made come to the worth at its end, the made is the return's own, and the page writes all five; the
>      chart opens on the worth alone. A fund emptied before the chart's window is not told that nothing was ever paid in.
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
>      them and no others; a year is the year a bond falls due, on both of the bonds' tables; a bond's row opens its book; a word
>      nothing has says so.
> 
>  10. A LINE AND A COLUMN NOT WRITTEN FOR: a table takes a row with more figures than it has columns, one with fewer, a
>      name longer than its column and a group of columns of its own, and fits.
> 
>  11. A DOOR'S PAGE HAS WHAT THE DOOR NAMED, in the panel: a column of the ladder opens the book on its year's lines, every
>      one of them, "later" on every line from its first year, and a year with none on the next; the hub's OWED and COUPON
>      open the book and the debt service, as the wide strip's do.
> 
>  12. BY THE KEYBOARD: every option of the hub's two long settings is one Tab stops at and Enter picks, in both forms; a
>      table's row opens on Enter; Enter in a box opens the first row it has found.

**Uses:** [FundView](FundView.md) (20), [CorporateBond](CorporateBond.md) (16), [Money](Money.md) (16), [FinancesBench](FinancesBench.md) (15), [CityCalendar](CityCalendar.md) (12), [FollowBench](FollowBench.md) (11), [BondMarket](BondMarket.md) (11), [LongTermBond](LongTermBond.md) (6), [BookDesk](BookDesk.md) (5), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [Rollover](Rollover.md) (4), [TreasuryFund](TreasuryFund.md) (4), [FrameBench](FrameBench.md) (3), [Debt](Debt.md) (3), [OrderBook](OrderBook.md) (2), [DebtManager](DebtManager.md) (2), [NationalAccounts](NationalAccounts.md) (2), [HistorySave](HistorySave.md) (1), [Ladder](Ladder.md) (1)

## Sections

| line | section |
|---:|---|
| 135 | THE CITY |
| 223 | 1: EVERY PAGE, IN BOTH FORMS |
| 273 | 2: EACH HEADLINE IS ITS GETTER |
| 375 | 3: EACH TABLE ADDS UP |
| 467 | 4: A HEADLINE EQUALS ITS ROW |
| 513 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 549 | 6: DEBT SERVICE, ONE MEASURE |
| 601 | 7: TWO RATES, TWO NAMES |
| 662 | 8: SETTINGS AND DOORS |
| 695 | 9: FOUND |
| 757 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |
| 771 | 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED |
| 874 | 12: BY THE KEYBOARD |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 82 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 89 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 92 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 95 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 606 | `FinancesPanelCheck.AFTER_EMPTIED` | `14, SHOWN = 12` | How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. |
| 667 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |
| 776 | `FinancesPanelCheck.YEARLY` | `{ 42, 54, 66, 78, 90, 102, 114 }` | The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. |
| 872 | `FinancesPanelCheck.AROUND` | `30` | The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 71 | `static int fails` |  |
| 72 | `static PrintStream out` |  |
| 113 | `static Game g` |  |
| 114 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 69 | 850 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 74 | 1 | `static void check(String label, boolean ok)` |  |
| 76 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 84 | 1 | `static boolean same(double a, double b)` |  |
| 86 | 1 | `static void close(String label, double a, double b)` |  |
| 97 | 15 | `public static void main(String[] args) throws Exception` |  |
| 116 | 18 | `static void run() throws Exception` |  |

### THE CITY (lines 135-222)

| line | len | member | says |
|---:|---:|---|---|
| 140 | 20 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 161 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 172 | 7 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, a linker, a floater and one owed abroad. |
| 181 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 199 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 212 | 10 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 223-272)

| line | len | member | says |
|---:|---:|---|---|
| 227 | 33 | `static void walk() throws Exception` |  |
| 261 | 4 | `static void told(String what) throws Exception` |  |
| 266 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 273-374)

| line | len | member | says |
|---:|---:|---|---|
| 278 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 284 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 286 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 288 | 64 | `static void getters() throws Exception` |  |
| 353 | 5 | `static CorporateBond largest()` |  |
| 360 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 369 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 375-466)

| line | len | member | says |
|---:|---:|---|---|
| 380 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 386 | 4 | `static Line row(Table t, String id)` |  |
| 392 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 399 | 55 | `static void tables() throws Exception` |  |
| 455 | 11 | `static void issues(String what, int rows) throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 467-512)

| line | len | member | says |
|---:|---:|---|---|
| 471 | 41 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 513-548)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 549-600)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 47 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 601-661)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 30 | `static void emptied() throws Exception` | Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. |
| 640 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 662-694)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 25 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 695-756)

| line | len | member | says |
|---:|---:|---|---|
| 699 | 57 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 757-770)

| line | len | member | says |
|---:|---:|---|---|
| 761 | 9 | `static void strange() throws Exception` |  |

### 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED (lines 771-873)

| line | len | member | says |
|---:|---:|---|---|
| 778 | 92 | `static void doors() throws Exception` |  |

### 12: BY THE KEYBOARD (lines 874-918)

| line | len | member | says |
|---:|---:|---|---|
| 878 | 40 | `static void keyboard() throws Exception` |  |

