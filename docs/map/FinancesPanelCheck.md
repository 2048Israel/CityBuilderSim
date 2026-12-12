# FinancesPanelCheck.java - 1,735 lines · 68 methods · 16 constants · harnesses

`ham/citybuildersim/FinancesPanelCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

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
>   3. EACH TABLE ADDS UP: the rows of a column that has a total sum to it, and the total is the model's: the book,
>      the fund's holdings, what it did. (Every issue's table moved to the Bank with the bond market in UX22: MoneyPagesCheck section 10 has it.)
> 
>   4. A HEADLINE EQUALS ITS ROW: the book's five its totals row, a line's five its row (the bond market's and a bond's: MoneyPagesCheck 10), the
>      fund's worth, cash and made its table's, a security's its holding.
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
>   9. FOUND, NOT SCROLLED FOR: words typed on the holdings keep the rows that have them and no others (the bond market's box: MoneyPagesCheck 10).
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
>      card; the market's path for the dial is not on it; the ten-year rate taken apart is docked beside the panel and, laid wide,
>      stands in the page's own column.
> ... (15 more lines in the source)

**Uses:** [FinancesBench](FinancesBench.md) (96), [Money](Money.md) (79), [FundView](FundView.md) (48), [LoanPackage](LoanPackage.md) (39), [FollowBench](FollowBench.md) (19), [TreasuryFund](TreasuryFund.md) (18), [BookDesk](BookDesk.md) (13), [Debt](Debt.md) (10), [LongTermBond](LongTermBond.md) (9), [CityCalendar](CityCalendar.md) (8), [BondMarket](BondMarket.md) (5), [FrameBench](FrameBench.md) (4), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [Rollover](Rollover.md) (4), [CorporateBond](CorporateBond.md) (3), [DebtManager](DebtManager.md) (3), [CityBalance](CityBalance.md) (3), [Buyback](Buyback.md) (3), [FundLedger](FundLedger.md) (3), [OrderBook](OrderBook.md) (2), [NationalAccounts](NationalAccounts.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (2), [CityNeeds](CityNeeds.md) (2), [Exchange](Exchange.md) (1), [HistorySave](HistorySave.md) (1), [Ladder](Ladder.md) (1)... and 1 more

## Sections

| line | section |
|---:|---|
| 164 | THE CITY |
| 256 | 1: EVERY PAGE, IN BOTH FORMS |
| 306 | 2: EACH HEADLINE IS ITS GETTER |
| 402 | 3: EACH TABLE ADDS UP |
| 460 | 4: A HEADLINE EQUALS ITS ROW |
| 504 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 540 | 6: DEBT SERVICE, ONE MEASURE |
| 595 | 7: TWO RATES, TWO NAMES |
| 661 | 8: SETTINGS AND DOORS |
| 694 | 9: FOUND |
| 709 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |
| 723 | 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED |
| 826 | 12: BY THE KEYBOARD |
| 863 | 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) |
| 1035 | 14: THE POSITION IS ONE PAGE (UX22) |
| 1103 | 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) |
| 1246 | 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) |
| 1442 | 17: THE BANK'S LOANS, A CARD OF THE FUND'S PAGE (LP4) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 106 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 113 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 116 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 119 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 600 | `FinancesPanelCheck.AFTER_EMPTIED` | `14, SHOWN = 12` | How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. |
| 666 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |
| 728 | `FinancesPanelCheck.YEARLY` | `{ 42, 54, 66, 78, 90, 102, 114 }` | The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. |
| 824 | `FinancesPanelCheck.AROUND` | `30` | The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. |
| 1040 | `FinancesPanelCheck.ON_POSITION` | `FinancesBench.POSITION + " › " + FinancesBench.POSITION_PAGE` | Where the bench says the position's one page is, and the key of its first card, the debt service. |
| 1041 | `FinancesPanelCheck.DEBT_SERVICE_CARD` | `FinancesBench.POSITION_CARDS.get(0)` |  |
| 1044 | `FinancesPanelCheck.MARKET_PATH` | `"WHAT THE MARKET EXPECTS THE DIAL TO DO"` | The title the page used to say on its Your rate tab for the market's path: it is the central bank's page now. |
| 1251 | `FinancesPanelCheck.ONE_FUND` | `"finances-the-city-s-fund-portfolio"` | The fund's one page, as the walk names it. |
| 1254 | `FinancesPanelCheck.TILE_PX` | `1.0` | How far a block's area may stand from its worth's share of the pane (px along its two sides: a pixel each way). |
| 1447 | `FinancesPanelCheck.LOANS_TITLE` | `"THE BANK'S LOANS", MONTH_TITLE = "ITS CASH LAST MONTH", HOLDS_TITLE = "WHAT ...` | The card's title, and the titles of the cards it stands after: the month's in the panel, what the fund holds laid wide. |
| 1450 | `FinancesPanelCheck.OFFERED_INSURED` | `800, FUND_INSURED = 300, ABROAD_INSURED = 500, PRICE_INSURED = 102.32, OFFERE...` | The month's sale the fixture gives the bank's book, in thousands: insured offered 800, of which the fund bought 300 at 102.32 and investors abroad 500; uninsured offered 400, all of it abroad; cards none. |
| 1453 | `FinancesPanelCheck.HELD_SHARES` | `{.010,.005,.002 }` | What the fixture's fund holds of each kind (insured, uninsured, cards), a share of its worth. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 95 | `static int fails` |  |
| 96 | `static PrintStream out` |  |
| 137 | `static Game g` |  |
| 138 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 93 | 1643 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 98 | 1 | `static void check(String label, boolean ok)` |  |
| 100 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 108 | 1 | `static boolean same(double a, double b)` |  |
| 110 | 1 | `static void close(String label, double a, double b)` |  |
| 121 | 15 | `public static void main(String[] args) throws Exception` |  |
| 140 | 23 | `static void run() throws Exception` |  |

### THE CITY (lines 164-255)

| line | len | member | says |
|---:|---:|---|---|
| 169 | 20 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 190 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 201 | 11 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, and one owed abroad. |
| 214 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 232 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 245 | 10 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 256-305)

| line | len | member | says |
|---:|---:|---|---|
| 260 | 33 | `static void walk() throws Exception` |  |
| 294 | 4 | `static void told(String what) throws Exception` |  |
| 299 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 306-401)

| line | len | member | says |
|---:|---:|---|---|
| 311 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 317 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 320 | 1 | `static void card(String card, String what, boolean said)` | A figure of a card of the position's one page (UX22) is written as the model's: the page says it. |
| 323 | 4 | `static void row(String card, String label, String model) throws Exception` | ...a figure on a row of a card: the row's own words, and the figure at its right. |
| 329 | 4 | `static void under(String card, String name, String model) throws Exception` | ...a figure under its name on a card. |
| 334 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 336 | 49 | `static void getters() throws Exception` |  |
| 387 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 396 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 402-459)

| line | len | member | says |
|---:|---:|---|---|
| 407 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 414 | 4 | `static Table tableWith(String column) throws Exception` | The table on show that has this column: the fund's one page has the holdings' and the record's, and the widest is neither's alone. |
| 419 | 4 | `static Line row(Table t, String id)` |  |
| 425 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 432 | 27 | `static void tables() throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 460-503)

| line | len | member | says |
|---:|---:|---|---|
| 464 | 39 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 504-539)

| line | len | member | says |
|---:|---:|---|---|
| 508 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 540-594)

| line | len | member | says |
|---:|---:|---|---|
| 544 | 50 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 595-660)

| line | len | member | says |
|---:|---:|---|---|
| 603 | 35 | `static void emptied() throws Exception` | Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. |
| 639 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 661-693)

| line | len | member | says |
|---:|---:|---|---|
| 668 | 25 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 694-708)

| line | len | member | says |
|---:|---:|---|---|
| 698 | 10 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 709-722)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 9 | `static void strange() throws Exception` |  |

### 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED (lines 723-825)

| line | len | member | says |
|---:|---:|---|---|
| 730 | 92 | `static void doors() throws Exception` |  |

### 12: BY THE KEYBOARD (lines 826-862)

| line | len | member | says |
|---:|---:|---|---|
| 830 | 32 | `static void keyboard() throws Exception` |  |

### 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) (lines 863-1034)

| line | len | member | says |
|---:|---:|---|---|
| 867 | 4 | `static FinancesBench.Block block(List<FinancesBench.Block> blocks, String key)` |  |
| 873 | 4 | `static void says(String form, List<FinancesBench.Block> blocks, String key, String figure)` | A block of the window says this figure, written as the screen writes it. |
| 878 | 20 | `static void sheet() throws Exception` |  |
| 900 | 74 | `static void balance(String state) throws Exception` | Every block of the balance sheet, the band and what each opens, for the city as it stands, in the panel and laid wide. |
| 976 | 58 | `static void doorsAndOrders() throws Exception` | The four doors open the pages they name; each standing order's chip opens its card beside the panel, or under the chips laid wide, and closes it. |

### 14: THE POSITION IS ONE PAGE (UX22) (lines 1035-1102)

| line | len | member | says |
|---:|---:|---|---|
| 1047 | 4 | `static boolean inView(String card) throws Exception` | Whether a card's top stands in the page's own window: under its top and over its foot. |
| 1052 | 50 | `static void onePage() throws Exception` |  |

### 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) (lines 1103-1245)

| line | len | member | says |
|---:|---:|---|---|
| 1108 | 12 | `static Debt takable()` | The line the auction takes the most of, which the ticket's figures and its action are tried on: null when no line has anything on offer. |
| 1121 | 1 | `static void cash(double amount) throws Exception` |  |
| 1123 | 122 | `static void book() throws Exception` |  |

### 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) (lines 1246-1441)

| line | len | member | says |
|---:|---:|---|---|
| 1256 | 1 | `static TreasuryFund.WithdrawalRule rule() throws Exception` |  |
| 1258 | 1 | `static void setRule(TreasuryFund.WithdrawalRule rule) throws Exception` |  |
| 1260 | 181 | `static void oneFund() throws Exception` |  |

### 17: THE BANK'S LOANS, A CARD OF THE FUND'S PAGE (LP4) (lines 1442-1735)

| line | len | member | says |
|---:|---:|---|---|
| 1456 | 8 | `static String wordOf(String method, Object...args) throws Exception` | One of FundScreen's own word methods, read through reflection (the class is the window's package's): the words the card writes for these figures. |
| 1466 | 5 | `static List<String> loansCard() throws Exception` | The words of the loans' card on show, from its title to the page's foot; none while it is not drawn. |
| 1473 | 12 | `static List<String> loansRow(List<String> card, LoanPackage.Kind kind) throws Exception` | One kind's row of the card: from its name to the next kind's, the order of any kind or the ticket's first option. |
| 1487 | 4 | `static String loansFigure(List<String> card)` | The ticket's figure: the word after the switch's last option. |
| 1493 | 1 | `static boolean ordered(List<String> row)` | Whether a row says an order of its kind waits. |
| 1496 | 5 | `static double orders(TreasuryFund fund)` | What the fund has ordered of loans, of any kind and of each. |
| 1502 | 4 | `static void walkNodes(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each)` |  |
| 1507 | 4 | `static boolean visible(javafx.scene.Node n)` |  |
| 1513 | 26 | `static boolean pressLoans(String words, boolean starts) throws Exception` | A label of the loans' card pressed as a click presses it, the first whose words are these (or start so); false while none is drawn. |
| 1541 | 5 | `static void loansCash(double step) throws Exception` | The fund's free cash made at least six of the ticket's steps, from the treasury. |
| 1548 | 10 | `static void sale(LoanPackage.Book book)` | The bank's book with its month's sale as the fixture says it (OFFERED_INSURED...): a state the loans' card has to say, whatever the city's bank sold. |
| 1560 | 8 | `static void held(LoanPackage.Book book, LoanPackage.Kind kind, double balance)` | A package of a kind the fund holds, at this balance. |
| 1570 | 37 | `static void loansSaid(String state, String form) throws Exception` | The card on show says the desk's figures: the rule's room, a row a kind with its holding, its sale and its order, the order of any kind, and the free cash. |
| 1608 | 66 | `static void loans() throws Exception` |  |
| 1676 | 32 | `static void loansOrders(String form, double step) throws Exception` | The ticket: a kind chip, a step chip and the Order button place the fund's order of that kind and hold its cash; Cancel withdraws it. |
| 1710 | 25 | `static void loansAndMonth(String form, double step) throws Exception` | Orders placed through the model show on their kind's row and on a line of any kind's; a month played takes them all away. |

