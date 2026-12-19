# FinancesPanelCheck.java - 1,791 lines · 70 methods · 16 constants · harnesses

`ham/citybuildersim/FinancesPanelCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [FinancesBench](FinancesBench.md) (99), [Money](Money.md) (90), [FundView](FundView.md) (52), [LoanPackage](LoanPackage.md) (39), [TreasuryFund](TreasuryFund.md) (27), [FollowBench](FollowBench.md) (20), [BookDesk](BookDesk.md) (13), [Debt](Debt.md) (10), [LongTermBond](LongTermBond.md) (9), [CityCalendar](CityCalendar.md) (8), [BondMarket](BondMarket.md) (5), [Rollover](Rollover.md) (5), [FrameBench](FrameBench.md) (4), [Game](Game.md) (4), [GameFiles](GameFiles.md) (4), [GamePrefs](GamePrefs.md) (4), [LongPlaytest](LongPlaytest.md) (4), [Sectors](Sectors.md) (4), [FundLedger](FundLedger.md) (4), [CorporateBond](CorporateBond.md) (3), [DebtManager](DebtManager.md) (3), [CityBalance](CityBalance.md) (3), [Buyback](Buyback.md) (3), [OrderBook](OrderBook.md) (2), [NationalAccounts](NationalAccounts.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (2), [CityNeeds](CityNeeds.md) (2), [LeastWindow](LeastWindow.md) (2), [Exchange](Exchange.md) (1), [HistorySave](HistorySave.md) (1)... and 2 more

## Sections

| line | section |
|---:|---|
| 165 | THE CITY |
| 266 | 1: EVERY PAGE, IN BOTH FORMS |
| 316 | 2: EACH HEADLINE IS ITS GETTER |
| 412 | 3: EACH TABLE ADDS UP |
| 470 | 4: A HEADLINE EQUALS ITS ROW |
| 514 | 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS |
| 550 | 6: DEBT SERVICE, ONE MEASURE |
| 605 | 7: TWO RATES, TWO NAMES |
| 671 | 8: SETTINGS AND DOORS |
| 704 | 9: FOUND |
| 719 | 10: A LINE AND A COLUMN NOT WRITTEN FOR |
| 733 | 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED |
| 836 | 12: BY THE KEYBOARD |
| 873 | 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) |
| 1052 | 14: THE POSITION IS ONE PAGE (UX22) |
| 1123 | 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) |
| 1266 | 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) |
| 1496 | 17: THE BANK'S LOANS, A CARD OF THE FUND'S PAGE (LP4) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 107 | `FinancesPanelCheck.SAME` | `1e-9` | Two sums of money are the same to this share of the larger: the sums' own rounding. |
| 114 | `FinancesPanelCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 117 | `FinancesPanelCheck.PLAYED` | `72` | The month the town is played to before its fixtures. |
| 120 | `FinancesPanelCheck.AFTER` | `15` | How many months it plays with them, so the fund has months of its own. |
| 610 | `FinancesPanelCheck.AFTER_EMPTIED` | `14, SHOWN = 12` | How long after the fund is emptied its chart is read, and over how many months: the window starts after the emptying. |
| 676 | `FinancesPanelCheck.FIRST` | `900` | How far down a 1080 window the first screenful of a page runs (px from the sheet's top). |
| 738 | `FinancesPanelCheck.YEARLY` | `{ 42, 54, 66, 78, 90, 102, 114 }` | The terms in months of the lines section 11 adds, a year apart: more than the six nearest, inside the ladder's twelve years. |
| 834 | `FinancesPanelCheck.AROUND` | `30` | The lines section 11 puts before the year it has the wide table scroll to, and after it: each more than the window holds. |
| 1057 | `FinancesPanelCheck.ON_POSITION` | `FinancesBench.POSITION + " › " + FinancesBench.POSITION_PAGE` | Where the bench says the position's one page is, and the key of its first card, the debt service. |
| 1058 | `FinancesPanelCheck.DEBT_SERVICE_CARD` | `FinancesBench.POSITION_CARDS.get(0)` |  |
| 1061 | `FinancesPanelCheck.MARKET_PATH` | `"EXPECTED POLICY RATE"` | The title the page used to say on its Your rate tab for the market's path: it is the central bank's page now. |
| 1271 | `FinancesPanelCheck.ONE_FUND` | `"finances-the-city-s-fund-portfolio"` | The fund's one page, as the walk names it. |
| 1274 | `FinancesPanelCheck.TILE_PX` | `1.0` | How far a block's area may stand from its worth's share of the pane (px along its two sides: a pixel each way). |
| 1501 | `FinancesPanelCheck.LOANS_TITLE` | `"THE BANK'S LOANS", MONTH_TITLE = "CASH FLOW LAST MONTH", HOLDS_TITLE = "ASSE...` | The card's title, and the titles of the cards it stands after: the month's in the panel, what the fund holds laid wide. |
| 1504 | `FinancesPanelCheck.OFFERED_INSURED` | `800, FUND_INSURED = 300, ABROAD_INSURED = 500, PRICE_INSURED = 102.32, OFFERE...` | The month's sale the fixture gives the bank's book, in thousands: insured offered 800, of which the fund bought 300 at 102.32 and investors abroad 500; uninsured offered 400, all of it abroad; cards none. |
| 1507 | `FinancesPanelCheck.HELD_SHARES` | `{.010,.005,.002 }` | What the fixture's fund holds of each kind (insured, uninsured, cards), a share of its worth. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `static int fails` |  |
| 97 | `static PrintStream out` |  |
| 138 | `static Game g` |  |
| 139 | `static FinancesBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 94 | 1698 | **type** `public class FinancesPanelCheck` | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it stands over, every table adds up to its totals row, and what the fund... |
| 99 | 1 | `static void check(String label, boolean ok)` |  |
| 101 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 109 | 1 | `static boolean same(double a, double b)` |  |
| 111 | 1 | `static void close(String label, double a, double b)` |  |
| 122 | 15 | `public static void main(String[] args) throws Exception` |  |
| 141 | 23 | `static void run() throws Exception` |  |

### THE CITY (lines 165-265)

| line | len | member | says |
|---:|---:|---|---|
| 170 | 23 | `static void fresh() throws Exception` | A town of today played PLAYED months, its paper, its businesses' bonds and its fund put there, and AFTER months played with them. |
| 194 | 9 | `static void quietly(java.util.concurrent.Callable<Void> what) throws Exception` |  |
| 205 | 8 | `static void paper()` | The city's paper: a line falling due inside the year, two far off, and one owed abroad. |
| 215 | 6 | `static void abroad()` | UX22: one owed abroad, since the position's Who holds it draws the dollar debt and what is behind it only for paper abroad. |
| 223 | 16 | `static void bonds()` | Two businesses' bonds: one with one, one with three, held by the world. |
| 241 | 12 | `static void fund()` | The fund: money in, a part of two bonds bought by hand off the world, shares asked for at the market. |
| 254 | 11 | `static void fixture()` |  |

### 1: EVERY PAGE, IN BOTH FORMS (lines 266-315)

| line | len | member | says |
|---:|---:|---|---|
| 270 | 33 | `static void walk() throws Exception` |  |
| 304 | 4 | `static void told(String what) throws Exception` |  |
| 309 | 6 | `static void fits(String what) throws Exception` |  |

### 2: EACH HEADLINE IS ITS GETTER (lines 316-411)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 5 | `static void is(String page, String id, double model, String words) throws Exception` | A headline is its getter's figure, and the words it is drawn in are that figure's. |
| 327 | 1 | `static void money(String page, String id, double model) throws Exception` |  |
| 330 | 1 | `static void card(String card, String what, boolean said)` | A figure of a card of the position's one page (UX22) is written as the model's: the page says it. |
| 333 | 4 | `static void row(String card, String label, String model) throws Exception` | ...a figure on a row of a card: the row's own words, and the figure at its right. |
| 339 | 4 | `static void under(String card, String name, String model) throws Exception` | ...a figure under its name on a card. |
| 344 | 1 | `static void rate(String page, String id, double model) throws Exception` |  |
| 346 | 49 | `static void getters() throws Exception` |  |
| 397 | 8 | `static void on(String start, boolean wide) throws Exception` | A page of the walk by the start of its name, opened in the form asked. |
| 406 | 5 | `static List<String> fundPages()` |  |

### 3: EACH TABLE ADDS UP (lines 412-469)

| line | len | member | says |
|---:|---:|---|---|
| 417 | 5 | `static Table table() throws Exception` | The widest table on the page on show. |
| 424 | 4 | `static Table tableWith(String column) throws Exception` | The table on show that has this column: the fund's one page has the holdings' and the record's, and the widest is neither's alone. |
| 429 | 4 | `static Line row(Table t, String id)` |  |
| 435 | 6 | `static void adds(String what, Table t, String column, double model)` | A column's rows sum to its totals row, and the totals row is the model's. |
| 442 | 27 | `static void tables() throws Exception` |  |

### 4: A HEADLINE EQUALS ITS ROW (lines 470-513)

| line | len | member | says |
|---:|---:|---|---|
| 474 | 39 | `static void rows() throws Exception` |  |

### 5: WHAT THE FUND MADE IS WHAT ITS CHART SHOWS (lines 514-549)

| line | len | member | says |
|---:|---:|---|---|
| 518 | 31 | `static void made() throws Exception` |  |

### 6: DEBT SERVICE, ONE MEASURE (lines 550-604)

| line | len | member | says |
|---:|---:|---|---|
| 554 | 50 | `static void service() throws Exception` |  |

### 7: TWO RATES, TWO NAMES (lines 605-670)

| line | len | member | says |
|---:|---:|---|---|
| 613 | 35 | `static void emptied() throws Exception` | Section 5's last part, on the town of section 6 that never had a fund: one put in and taken out again, before the chart's window. |
| 649 | 21 | `static void rates() throws Exception` |  |

### 8: SETTINGS AND DOORS (lines 671-703)

| line | len | member | says |
|---:|---:|---|---|
| 678 | 25 | `static void settings() throws Exception` |  |

### 9: FOUND (lines 704-718)

| line | len | member | says |
|---:|---:|---|---|
| 708 | 10 | `static void found() throws Exception` |  |

### 10: A LINE AND A COLUMN NOT WRITTEN FOR (lines 719-732)

| line | len | member | says |
|---:|---:|---|---|
| 723 | 9 | `static void strange() throws Exception` |  |

### 11: A DOOR'S PAGE HAS WHAT THE DOOR NAMED (lines 733-835)

| line | len | member | says |
|---:|---:|---|---|
| 740 | 92 | `static void doors() throws Exception` |  |

### 12: BY THE KEYBOARD (lines 836-872)

| line | len | member | says |
|---:|---:|---|---|
| 840 | 32 | `static void keyboard() throws Exception` |  |

### 13: THE HUB IS THE CITY'S BALANCE SHEET (UX22) (lines 873-1051)

| line | len | member | says |
|---:|---:|---|---|
| 877 | 4 | `static FinancesBench.Block block(List<FinancesBench.Block> blocks, String key)` |  |
| 883 | 4 | `static void says(String form, List<FinancesBench.Block> blocks, String key, String figure)` | A block of the window says this figure, written as the screen writes it. |
| 888 | 20 | `static void sheet() throws Exception` |  |
| 910 | 77 | `static void balance(String state) throws Exception` | Every block of the balance sheet, the band and what each opens, for the city as it stands, in the panel and laid wide. |
| 989 | 62 | `static void doorsAndOrders() throws Exception` | The four doors open the pages they name; each standing order's chip opens its card beside the panel, or under the chips laid wide, and closes it. |

### 14: THE POSITION IS ONE PAGE (UX22) (lines 1052-1122)

| line | len | member | says |
|---:|---:|---|---|
| 1064 | 4 | `static boolean inView(String card) throws Exception` | Whether a card's top stands in the page's own window: under its top and over its foot. |
| 1069 | 53 | `static void onePage() throws Exception` |  |

### 15: THE BOOK IS ONE PAGE, AND A LINE'S TICKET IS DOCKED (UX22) (lines 1123-1265)

| line | len | member | says |
|---:|---:|---|---|
| 1128 | 12 | `static Debt takable()` | The line the auction takes the most of, which the ticket's figures and its action are tried on: null when no line has anything on offer. |
| 1141 | 1 | `static void cash(double amount) throws Exception` |  |
| 1143 | 122 | `static void book() throws Exception` |  |

### 16: THE CITY'S FUND IS ONE PAGE, ITS RULES DOCKED (UX22) (lines 1266-1495)

| line | len | member | says |
|---:|---:|---|---|
| 1276 | 1 | `static TreasuryFund.WithdrawalRule rule() throws Exception` |  |
| 1278 | 1 | `static void setRule(TreasuryFund.WithdrawalRule rule) throws Exception` |  |
| 1281 | 18 | `static void limitedBuy() throws Exception` | A buy larger than free cash, at both steps of review and with either input unit. |
| 1300 | 195 | `static void oneFund() throws Exception` |  |

### 17: THE BANK'S LOANS, A CARD OF THE FUND'S PAGE (LP4) (lines 1496-1791)

| line | len | member | says |
|---:|---:|---|---|
| 1510 | 8 | `static String wordOf(String method, Object...args) throws Exception` | One of FundScreen's own word methods, read through reflection (the class is the window's package's): the words the card writes for these figures. |
| 1520 | 5 | `static List<String> loansCard() throws Exception` | The words of the loans' card on show, from its title to the page's foot; none while it is not drawn. |
| 1527 | 12 | `static List<String> loansRow(List<String> card, LoanPackage.Kind kind) throws Exception` | One kind's row of the card: from its name to the next kind's, the order of any kind or the ticket's first option. |
| 1541 | 4 | `static String loansFigure(List<String> card)` | The ticket's figure: the word after the switch's last option. |
| 1547 | 1 | `static boolean ordered(List<String> row)` | Whether a row says an order of its kind waits. |
| 1550 | 5 | `static double orders(TreasuryFund fund)` | What the fund has ordered of loans, of any kind and of each. |
| 1556 | 4 | `static void walkNodes(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each)` |  |
| 1561 | 4 | `static boolean visible(javafx.scene.Node n)` |  |
| 1567 | 26 | `static boolean pressLoans(String words, boolean starts) throws Exception` | A label of the loans' card pressed as a click presses it, the first whose words are these (or start so); false while none is drawn. |
| 1595 | 5 | `static void loansCash(double step) throws Exception` | The fund's free cash made at least six of the ticket's steps, from the treasury. |
| 1602 | 10 | `static void sale(LoanPackage.Book book)` | The bank's book with its month's sale as the fixture says it (OFFERED_INSURED...): a state the loans' card has to say, whatever the city's bank sold. |
| 1614 | 8 | `static void held(LoanPackage.Book book, LoanPackage.Kind kind, double balance)` | A package of a kind the fund holds, at this balance. |
| 1624 | 39 | `static void loansSaid(String state, String form) throws Exception` | The card on show says the desk's figures: the rule's room, a row a kind with its holding, its sale and its order, the order of any kind, and the free cash. |
| 1664 | 66 | `static void loans() throws Exception` |  |
| 1732 | 32 | `static void loansOrders(String form, double step) throws Exception` | The ticket: a kind chip, a step chip and the Order button place the fund's order of that kind and hold its cash; Cancel withdraws it. |
| 1766 | 25 | `static void loansAndMonth(String form, double step) throws Exception` | Orders placed through the model show on their kind's row and on a line of any kind's; a month played takes them all away. |

