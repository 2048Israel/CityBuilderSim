# FinancesPanelCheck.java - 1,527 lines · 54 methods · 13 constants · harnesses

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
> 
>  14. THE POSITION IS ONE PAGE (UX22, mockup 3 of study UX19C), in the panel and laid wide: it has one page, its cards stand in the
>      mockup's order under a head of the cash, what is owed, the net and the debt against output; each jump chip, pressed, scrolls
>      its card into the page's window; each old page name a door opens it by (Debt service, Home & abroad, Your rate) lands on that
> ... (9 more lines in the source)

**Uses:** [FinancesBench](FinancesBench.md) (92), [Money](Money.md) (53), [FundView](FundView.md) (33), [FollowBench](FollowBench.md) (17), [CorporateBond](CorporateBond.md) (16), [BookDesk](BookDesk.md) (13), [TreasuryFund](TreasuryFund.md) (13), [CityCalendar](CityCalendar.md) (12), [BondMarket](BondMarket.md) (11), [Debt](Debt.md) (10), [LongTermBond](LongTermBond.md) (9), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [Rollover](Rollover.md) (4), [FrameBench](FrameBench.md) (3), [DebtManager](DebtManager.md) (3), [CityBalance](CityBalance.md) (3), [Buyback](Buyback.md) (3), [OrderBook](OrderBook.md) (2), [NationalAccounts](NationalAccounts.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (2), [CityNeeds](CityNeeds.md) (2), [HistorySave](HistorySave.md) (1), [Ladder](Ladder.md) (1)

## Sections

| line | section |
|---:|---|
| 157 | THE CITY |
| 249 | 1: EVERY PAGE, IN BOTH FORMS |
| 299 | 2: EACH HEADLINE IS ITS GETTER |
| 418 | 3: EACH TABLE ADDS UP |
| 516 | 4: A HEADLINE EQUALS ITS ROW |
| 570 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 606 | 6: DEBT SERVICE, ONE MEASURE |
| 661 | 7: TWO RATES, TWO NAMES |
| 722 | 8: SETTINGS AND DOORS |
| 757 | 9: FOUND |
| 819 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |
| 833 | 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED |
| 936 | 12: BY THE KEYBOARD |
| 984 | 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) |
| 1156 | 14: THE POSITION IS ONE PAGE (UX22) |
| 1219 | 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) |
| 1362 | 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 100 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 107 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 110 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 113 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 666 | `FinancesPanelCheck.AFTER_EMPTIED` | `14, SHOWN = 12` | How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. |
| 727 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |
| 838 | `FinancesPanelCheck.YEARLY` | `{ 42, 54, 66, 78, 90, 102, 114 }` | The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. |
| 934 | `FinancesPanelCheck.AROUND` | `30` | The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. |
| 1161 | `FinancesPanelCheck.ON_POSITION` | `FinancesBench.POSITION + " › " + FinancesBench.POSITION_PAGE` | Where the bench says the position's one page is, and the key of its first card, the debt service. |
| 1162 | `FinancesPanelCheck.DEBT_SERVICE_CARD` | `FinancesBench.POSITION_CARDS.get(0)` |  |
| 1165 | `FinancesPanelCheck.MARKET_PATH` | `"WHAT THE MARKET EXPECTS THE DIAL TO DO"` | The title the page used to say on its Your rate tab for the market's path: it is the central bank's page now. |
| 1367 | `FinancesPanelCheck.ONE_FUND` | `"finances-the-city-s-fund-portfolio"` | The fund's one page, as the walk names it. |
| 1370 | `FinancesPanelCheck.TILE_PX` | `1.0` | How far a block's area may stand from its worth's share of the pane (px along its two sides: a pixel each way). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 89 | `static int fails` |  |
| 90 | `static PrintStream out` |  |
| 131 | `static Game g` |  |
| 132 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 87 | 1441 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 92 | 1 | `static void check(String label, boolean ok)` |  |
| 94 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 102 | 1 | `static boolean same(double a, double b)` |  |
| 104 | 1 | `static void close(String label, double a, double b)` |  |
| 115 | 15 | `public static void main(String[] args) throws Exception` |  |
| 134 | 22 | `static void run() throws Exception` |  |

### THE CITY (lines 157-248)

| line | len | member | says |
|---:|---:|---|---|
| 162 | 20 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 183 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 194 | 11 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, and one owed abroad. |
| 207 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 225 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 238 | 10 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 249-298)

| line | len | member | says |
|---:|---:|---|---|
| 253 | 33 | `static void walk() throws Exception` |  |
| 287 | 4 | `static void told(String what) throws Exception` |  |
| 292 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 299-417)

| line | len | member | says |
|---:|---:|---|---|
| 304 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 310 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 313 | 1 | `static void card(String card, String what, boolean said)` | A figure of a card of the position's one page (UX22) is written as the model's: the page says it. |
| 316 | 4 | `static void row(String card, String label, String model) throws Exception` | ...a figure on a row of a card: the row's own words, and the figure at its right. |
| 322 | 4 | `static void under(String card, String name, String model) throws Exception` | ...a figure under its name on a card. |
| 327 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 329 | 66 | `static void getters() throws Exception` |  |
| 396 | 5 | `static CorporateBond largest()` |  |
| 403 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 412 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 418-515)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 430 | 4 | `static Table tableWith(String column) throws Exception` | The table on show that has this column: the fund's one page has the holdings' and the record's, and the widest is neither's alone. |
| 435 | 4 | `static Line row(Table t, String id)` |  |
| 441 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 448 | 55 | `static void tables() throws Exception` |  |
| 504 | 11 | `static void issues(String what, int rows) throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 516-569)

| line | len | member | says |
|---:|---:|---|---|
| 520 | 49 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 570-605)

| line | len | member | says |
|---:|---:|---|---|
| 574 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 606-660)

| line | len | member | says |
|---:|---:|---|---|
| 610 | 50 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 661-721)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 30 | `static void emptied() throws Exception` | Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. |
| 700 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 722-756)

| line | len | member | says |
|---:|---:|---|---|
| 729 | 27 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 757-818)

| line | len | member | says |
|---:|---:|---|---|
| 761 | 57 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 819-832)

| line | len | member | says |
|---:|---:|---|---|
| 823 | 9 | `static void strange() throws Exception` |  |

### 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED (lines 833-935)

| line | len | member | says |
|---:|---:|---|---|
| 840 | 92 | `static void doors() throws Exception` |  |

### 12: BY THE KEYBOARD (lines 936-983)

| line | len | member | says |
|---:|---:|---|---|
| 940 | 43 | `static void keyboard() throws Exception` |  |

### 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) (lines 984-1155)

| line | len | member | says |
|---:|---:|---|---|
| 988 | 4 | `static FinancesBench.Block block(List<FinancesBench.Block> blocks, String key)` |  |
| 994 | 4 | `static void says(String form, List<FinancesBench.Block> blocks, String key, String figure)` | A block of the window says this figure, written as the screen writes it. |
| 999 | 20 | `static void sheet() throws Exception` |  |
| 1021 | 74 | `static void balance(String state) throws Exception` | Every block of the balance sheet, the band and what each opens, for the city as it stands, in the panel and laid wide. |
| 1097 | 58 | `static void doorsAndOrders() throws Exception` | The four doors open the pages they name; each standing order's chip opens its card beside the panel, or under the chips laid wide, and closes it. |

### 14: THE POSITION IS ONE PAGE (UX22) (lines 1156-1218)

| line | len | member | says |
|---:|---:|---|---|
| 1168 | 4 | `static boolean inView(String card) throws Exception` | Whether a card's top stands in the page's own window: under its top and over its foot. |
| 1173 | 45 | `static void onePage() throws Exception` |  |

### 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) (lines 1219-1361)

| line | len | member | says |
|---:|---:|---|---|
| 1224 | 12 | `static Debt takable()` | The line the auction takes the most of, which the ticket's figures and its action are tried on: null when no line has anything on offer. |
| 1237 | 1 | `static void cash(double amount) throws Exception` |  |
| 1239 | 122 | `static void book() throws Exception` |  |

### 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) (lines 1362-1527)

| line | len | member | says |
|---:|---:|---|---|
| 1372 | 1 | `static TreasuryFund.WithdrawalRule rule() throws Exception` |  |
| 1374 | 1 | `static void setRule(TreasuryFund.WithdrawalRule rule) throws Exception` |  |
| 1376 | 151 | `static void oneFund() throws Exception` |  |

