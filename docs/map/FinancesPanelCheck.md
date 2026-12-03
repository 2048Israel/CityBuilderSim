# FinancesPanelCheck.java - 1,099 lines · 42 methods · 8 constants · harnesses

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
>      in the first screenful of Rules and cash in both forms; the hub's four doors (seven until UX22) stand over its ladder in the panel,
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
>  12. BY THE KEYBOARD: every option of the hub's standing orders, opened from their chips (UX22), is one Tab stops at and
>      Enter picks, in both forms; a table's row opens on Enter; Enter in a box opens the first row it has found.
> 
>  13. THE HUB IS THE CITY'S BALANCE SHEET (UX22, mockups 9 and 10 of study UX19C): each block of what it owns and owes says
>      Game.cityBalance()'s figure, by line and by holder; the red block of the gap is there exactly when the net is below
>      nothing and says it; the service band's two lines stand at CityNeeds' 12% and 25%; the four doors open the pages they
>      name; each standing order's chip opens its card beside the panel (laid wide, under the chips) and closes it.

**Uses:** [FinancesBench](FinancesBench.md) (26), [FundView](FundView.md) (20), [CorporateBond](CorporateBond.md) (16), [Money](Money.md) (16), [FollowBench](FollowBench.md) (13), [CityCalendar](CityCalendar.md) (12), [BondMarket](BondMarket.md) (11), [LongTermBond](LongTermBond.md) (7), [BookDesk](BookDesk.md) (5), [TreasuryFund](TreasuryFund.md) (5), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [Rollover](Rollover.md) (4), [FrameBench](FrameBench.md) (3), [DebtManager](DebtManager.md) (3), [Debt](Debt.md) (3), [CityBalance](CityBalance.md) (3), [OrderBook](OrderBook.md) (2), [NationalAccounts](NationalAccounts.md) (2), [CityNeeds](CityNeeds.md) (2), [HistorySave](HistorySave.md) (1), [Ladder](Ladder.md) (1)

## Sections

| line | section |
|---:|---|
| 141 | THE CITY |
| 229 | 1: EVERY PAGE, IN BOTH FORMS |
| 279 | 2: EACH HEADLINE IS ITS GETTER |
| 381 | 3: EACH TABLE ADDS UP |
| 473 | 4: A HEADLINE EQUALS ITS ROW |
| 519 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 555 | 6: DEBT SERVICE, ONE MEASURE |
| 607 | 7: TWO RATES, TWO NAMES |
| 668 | 8: SETTINGS AND DOORS |
| 702 | 9: FOUND |
| 764 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |
| 778 | 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED |
| 881 | 12: BY THE KEYBOARD |
| 929 | 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 87 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 94 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 97 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 100 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 612 | `FinancesPanelCheck.AFTER_EMPTIED` | `14, SHOWN = 12` | How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. |
| 673 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |
| 783 | `FinancesPanelCheck.YEARLY` | `{ 42, 54, 66, 78, 90, 102, 114 }` | The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. |
| 879 | `FinancesPanelCheck.AROUND` | `30` | The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `static int fails` |  |
| 77 | `static PrintStream out` |  |
| 118 | `static Game g` |  |
| 119 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 74 | 1026 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 79 | 1 | `static void check(String label, boolean ok)` |  |
| 81 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 89 | 1 | `static boolean same(double a, double b)` |  |
| 91 | 1 | `static void close(String label, double a, double b)` |  |
| 102 | 15 | `public static void main(String[] args) throws Exception` |  |
| 121 | 19 | `static void run() throws Exception` |  |

### THE CITY (lines 141-228)

| line | len | member | says |
|---:|---:|---|---|
| 146 | 20 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 167 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 178 | 7 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, a linker, a floater and one owed abroad. |
| 187 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 205 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 218 | 10 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 229-278)

| line | len | member | says |
|---:|---:|---|---|
| 233 | 33 | `static void walk() throws Exception` |  |
| 267 | 4 | `static void told(String what) throws Exception` |  |
| 272 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 279-380)

| line | len | member | says |
|---:|---:|---|---|
| 284 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 290 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 292 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 294 | 64 | `static void getters() throws Exception` |  |
| 359 | 5 | `static CorporateBond largest()` |  |
| 366 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 375 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 381-472)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 392 | 4 | `static Line row(Table t, String id)` |  |
| 398 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 405 | 55 | `static void tables() throws Exception` |  |
| 461 | 11 | `static void issues(String what, int rows) throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 473-518)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 41 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 519-554)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 555-606)

| line | len | member | says |
|---:|---:|---|---|
| 559 | 47 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 607-667)

| line | len | member | says |
|---:|---:|---|---|
| 615 | 30 | `static void emptied() throws Exception` | Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. |
| 646 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 668-701)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 26 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 702-763)

| line | len | member | says |
|---:|---:|---|---|
| 706 | 57 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 764-777)

| line | len | member | says |
|---:|---:|---|---|
| 768 | 9 | `static void strange() throws Exception` |  |

### 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED (lines 778-880)

| line | len | member | says |
|---:|---:|---|---|
| 785 | 92 | `static void doors() throws Exception` |  |

### 12: BY THE KEYBOARD (lines 881-928)

| line | len | member | says |
|---:|---:|---|---|
| 885 | 43 | `static void keyboard() throws Exception` |  |

### 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) (lines 929-1099)

| line | len | member | says |
|---:|---:|---|---|
| 933 | 4 | `static FinancesBench.Block block(List<FinancesBench.Block> blocks, String key)` |  |
| 939 | 4 | `static void says(String form, List<FinancesBench.Block> blocks, String key, String figure)` | A block of the window says this figure, written as the screen writes it. |
| 944 | 20 | `static void sheet() throws Exception` |  |
| 966 | 74 | `static void balance(String state) throws Exception` | Every block of the balance sheet, the band and what each opens, for the city as it stands, in the panel and laid wide. |
| 1042 | 57 | `static void doorsAndOrders() throws Exception` | The four doors open the pages they name; each standing order's chip opens its card beside the panel, or under the chips laid wide, and closes it. |

