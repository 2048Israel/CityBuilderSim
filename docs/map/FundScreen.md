# FundScreen.java - 3,402 lines · 157 methods · 42 constants · interface

`ham/citybuildersim/ui/FundScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The city's fund on the Finances tab, as a brokerage (0.7.39), one page since UX22: a verdict, its worth over the years, what it holds as a treemap with a Search box, its cash last month as a waterfall and its rules docked beside the panel - and a page a security with the order ticket beside the fund's position in it.
> 
> WHY. Jerus, the morning after 0.7.38: "when you click buy manually i want
> it to be like wealthsimple trade type kinda like a brokerage, where you can
> search the shares and bonds and see and all, and also the city fund should
> show pnl and acb and all that". The fund was two pages in FinancesScreen:
> Holdings, which said what it held at its marks and nothing of what it had
> cost, and By hand, a company chip, a bond chip, an amount and a Buy at fair
> value - which, in both of the research cities, filled nothing, because
> nobody was asking at or under fair (the project's spec-fund-0739.md, 1.4).
> 
> WHAT IT IS. One page under Finances' frame - PAGES; its four old names, Portfolio, Search, Activity and Rules & cash, land on it, scrolled to their part (asked()) - and a page a
> security, reached from any row ("Finances › The city's fund › Automotive"),
> with a way back to the page it was opened from ("‹ Portfolio"). Every
> figure is FundView's, the model's pure door
> to the fund (and so FundLedger's cost basis): nothing here adds a column
> up. The words each page composes are worked out without a node, by the
> static methods under WORDS, so a probe reads every one of them on a played
> city. The cards that were the Holdings page - the dial, the transfer to
> the treasury, the rescue book, WHAT IT HOLDS and the rule's aim - moved
> here whole (Rules & cash, Portfolio; the withdrawal's dial joined Rules &
> cash in 0.7.48); By hand's amount, chips and buttons are the
> ticket, Search and a security's page (the spec's 4.8, nothing lost).
> 
> COLOURS. P&L is a verdict - did this purchase make or lose the city money -
> so it is green and red (Pieces.pnl(), the spec's D7), always with a sign
> and an arrow; nothing else here is: a price, its move, a yield and every
> chart line are in ink or their area's colour.

**Uses:** [Kept](Kept.md) (301), [Palette](Palette.md) (224), [FundView](FundView.md) (156), [Game](Game.md) (91), [TreasuryFund](TreasuryFund.md) (78), [FundLedger](FundLedger.md) (60), [MoneyDraft](MoneyDraft.md) (28), [Icons](Icons.md) (25), [Equity](Equity.md) (20), [TimeChart](TimeChart.md) (20), [ChartModel](ChartModel.md) (19), [Formats](Formats.md) (18), [Pieces](Pieces.md) (17), [PanelPieces](PanelPieces.md) (16), [FinancesScreen](FinancesScreen.md) (14), [LoanPackage](LoanPackage.md) (13), [OrderBook](OrderBook.md) (12), [Money](Money.md) (7), [CityCalendar](CityCalendar.md) (7), [CorporateBond](CorporateBond.md) (7), [HistoryScreen](HistoryScreen.md) (7), [Settings](Settings.md) (7), [HistorySave](HistorySave.md) (5), [FinanceSheets](FinanceSheets.md) (5), [Bank](Bank.md) (4), [PageDock](PageDock.md) (4), [SheetTable](SheetTable.md) (4), [PolicyPreview](PolicyPreview.md) (4), [UserInterface](UserInterface.md) (2), [SectorScreen](SectorScreen.md) (2)... and 8 more

**Used by (10):** [BorrowBench](BorrowBench.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [SectorScreen](SectorScreen.md), [SheetTable](SheetTable.md)

## Sections

| line | section |
|---:|---|
| 84 | THE PAGES |
| 126 | · what is kept across the clock's redraws: the page, the box, the ticket |
| 256 | WORDS - every figure and sentence the pages compose, worked out |
| 351 | · the hero |
| 425 | · the holdings |
| 584 | · search |
| 635 | · a security |
| 794 | · the ticket |
| 932 | · the record |
| 1116 | PORTFOLIO - what is it worth, has it made money, and on what? |
| 1154 | · · the hero: its worth, its return, what made it; the chart |
| 1193 | THE CITY'S FUND, ONE PAGE (UX22, mockup 6) - what is it doing, what is it |
| 1357 | · what it holds: a treemap with its search box |
| 1545 | · its cash last month: a waterfall |
| 1870 | SEARCH - what can the fund buy, and what is it doing? |
| 2064 | A SECURITY - what is it, what has it done, and what do we have in it? |
| 2075 | · · the left: its head, its chart, its facts, its book, its record |
| 2119 | · · the right: your position, and the ticket |
| 2392 | · the ticket |
| 2428 | · · buy or sell; by amount or by quantity |
| 2447 | · · the figure and its steps |
| 2489 | · · the price |
| 2492 | · · the quote |
| 2500 | · · the action |
| 2514 | · · this security's orders: waiting, and on the book |
| 2669 | ACTIVITY - what has the fund done, and what was done to it? |
| 2758 | ITS RULES, DOCKED (UX22) - how does it run, and how do I move money? |
| 2937 | · THE WITHDRAWAL (0.7.48, C2) |
| 3224 | THE BANK'S LOANS (LP4) - what does the bank sell, what does the fund take of it, and what will it order? |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 89 | `FundScreen.AREA` | `"The city's fund"` | The area's name on Finances. |
| 92 | `FundScreen.PAGES` | `{ "Portfolio" }` | The fund's one page (UX22; four until then, 0.7.39: Portfolio, Search, Activity, Rules & cash). |
| 94 | `FundScreen.ICONS` | `{ Icons.SAFE }` | ...and its icon. |
| 106 | `FundScreen.ACTIVITY_MONTHS` | `12` | The months of Activity shown outside the older calendar years' folds. |
| 109 | `FundScreen.SEARCH_ROWS` | `40` | The first Search results shown, and the additional rows each Show more reveals. |
| 112 | `FundScreen.SECURITY_ROWS` | `12` | The rows of a security's own record under its book. |
| 115 | `FundScreen.CLOSED_ROWS` | `8` | The closed lots the Portfolio's CLOSED card lists before its fold. |
| 118 | `FundScreen.CLOSED_FOLD_ROWS` | `200` | The most closed lots the CLOSED card lists with its fold open, the newest; the older are counted, not drawn (CD9: a fund 2,400 months old had closed 5,562, and the fold drew every one, over a gigabyte of nodes, which ... |
| 121 | `FundScreen.MONEY_STEP` | `1_000` | The least money step in founding thousands for transfers and fund orders; larger steps follow the amount. |
| 124 | `FundScreen.LEFT` | `812, RIGHT = 412` | The security page's two columns at the 1,389 window: the picture and its facts, then the position and the ticket. |
| 167 | `FundScreen.FAIR` | `"fair", BID = "bid", ASK = "ask", LAST = "last", OWN = "own"` | The ticket's prices. |
| 439 | `FundScreen.SHARES` | `"COMPANY SHARES", RESCUE = "THE RESCUE BOOK", BONDS = "BONDS", LOANS = "LOANS...` | The holdings' groups, in the page's order. |
| 446 | `FundScreen.INCOME_KINDS` | `"dividends, coupons and lending fees"` | What the fund's income is made of, in words (LF1c): a share lot's income holds the lending fees the world pays for the shares the market book lent a short (FundLedger.lendingFee()) beside its dividends, and a bond's i... |
| 1133 | `FundScreen.HERO_INFO` | `"Everything the fund holds at the marks every other holder uses, and its cash...` | THE CITY'S FUND's (i). |
| 1202 | `FundScreen.PART_HOLDINGS` | `"holdings", PART_MONTH = "month", PART_RULES = "rules"` | The parts of the page an old page's name scrolls to: the holdings and their box (Search, Holdings), the month's waterfall (Activity) and the rules (Rules & cash). |
| 1250 | `FundScreen.VERDICT` | `"fund.verdict"` | The key in a verdict card's properties that says it is the fund's verdict, for the bench to find it. |
| 1360 | `FundScreen.FILL_BANK` | `"#5a4a1c", FILL_BIG = "#1e4f86", FILL_SHARE = "#2b4f74", FILL_BOND = "#22405f...` | The treemap's fills, from mockup 6: the bank's block amber, a share the fund holds a tenth of or more the deep blue, the rest of the shares lighter, a bond darker, and its cash grey. |
| 1363 | `FundScreen.BIG_BLOCK` | `.10` | A holding is a big block, in the deep blue, from this share of the fund. |
| 1366 | `FundScreen.TREEMAP_NARROW` | `170, TREEMAP_WIDE = 260` | The treemap's height in the panel and laid wide. |
| 1369 | `FundScreen.BLOCK` | `"fund.block", BLOCK_WORTH = "fund.block.worth"` | The key in a block's properties that names its holding ("S:Automotive", "B:142", or CASH), and the worth it is sized by, for the bench to read. |
| 1372 | `FundScreen.CASH` | `"cash"` | The block that is the fund's cash: no security page, so no door. |
| 1548 | `FundScreen.FLOW_IN` | `Palette.MONEY, FLOW_OUT = "#b0563b"` | A waterfall step in, and out: money's blue, and the mockup's rust, which says out and not bad. |
| 1551 | `FundScreen.MONTH_INFO` | `"What came into the fund's cash and went out of it in the month just played, ...` | ITS CASH LAST MONTH's (i). |
| 1574 | `FundScreen.MONTH` | `"fund.month"` | The key in the waterfall card's properties, for the bench. |
| 1665 | `FundScreen.HOLDINGS_INFO` | `"Every lot the fund holds, at its mark, with what it cost by the average-cost...` | HOLDINGS' (i). |
| 1758 | `FundScreen.POP_MILLIS` | `220` | How long a payment's pop takes each way. |
| 1761 | `FundScreen.KINDS_INFO` | `"Each kind of holding since the fund began: what the city put into it(bought ...` | SINCE IT BEGAN, BY KIND's (i). |
| 1875 | `FundScreen.FILTERS` | `{ "All", "Shares", "Bonds", "Held" }` | Search's chips. |
| 1878 | `FundScreen.SEARCH_INFO` | `"Every company listed on the exchange, every business's bond still outstandin...` | Search's (i): the spec's D1. |
| 1885 | `FundScreen.FOUND` | `"fund.found"` | The key in a result row's properties that names its security, for the bench to read. |
| 2406 | `FundScreen.TICKET_INFO` | `"An order goes on the book at the next month's step, after every other partic...` | THE ORDER TICKET's (i). |
| 2674 | `FundScreen.GROUPS` | `{ "All", FundView.TRADES, FundView.INCOME, FundView.MONEY, FundView.EVENTS }` | Activity's chips: every row, or one group of them (FundView.groupOf()). |
| 2771 | `FundScreen.DOCK` | `"finances-fund"` | The key the fund's rules are docked under (PageDock), and the fund's other docked cards' if any come. |
| 2774 | `FundScreen.RULE_NAMES` | `{ "A share of its worth", "What it earns" }` | The withdrawal's two rules as its switch names them, in TreasuryFund.WithdrawalRule's order. |
| 2777 | `FundScreen.OWES` | `"fund.owes"` | The key in a line's properties that says it is what the rule owes, for the bench to find it: "due" for next month's transfer, "earned" for the income behind it. |
| 2790 | `FundScreen.EARNS_WORDS` | `"The month's dividends, coupons and interest on the bank's loans it holds, pa...` | The rules' sentence under What it earns: what it pays, and when. |
| 2940 | `FundScreen.WITHDRAWAL_LADDER` | `520` | The withdrawal's ladder: the card runs the page's width, the dial at the left and what it would do beside it. |
| 2958 | `FundScreen.WITHDRAWAL_CAVEAT` | `"next month's on the fund as it stands - its prices and what the book takes w...` | The withdrawal's caveat, under what it would do. |
| 2960 | `FundScreen.WITHDRAWAL_CAVEAT_INFO` | `"Next month's withdrawal is struck on what the fund is worth at the top of " ...` | ...and the sentence behind it, its (i). |
| 3083 | `FundScreen.RESCUE_BOOK_INFO` | `"What the city holds from rescuing its bank: the shares it took when it " + "...` | The rescue book's (i). |
| 3236 | `FundScreen.LOANS_TITLE` | `"THE BANK'S LOANS"` | THE BANK'S LOANS' caption (LP4): KeptBench knows the card by it. |
| 3239 | `FundScreen.LOANS_INFO` | `"Each month the bank sells part of the loans it has just made - insured mortg...` | THE BANK'S LOANS' (i). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `private final UserInterface ui` | The window this screen draws into, and the tab it is drawn on. |
| 77 | `private final FinancesScreen fin` |  |
| 129 | `String security` | The security open, by its lot key ("S:Automotive", "B:142"), or null; and the page it was opened from. |
| 130 | `String cameFrom` |  |
| 133 | `String query` | The search box's words and its chip; Activity's chip and how many months it shows. |
| 134 | `String filter` |  |
| 135 | `String group` |  |
| 136 | `int activityMonths` |  |
| 137 | `int searchRows` |  |
| 138 | `private String resultsQuery` |  |
| 141 | `final Set<String> open` | Folds and opened rows, by key. |
| 144 | `final ChartModel worthWindow` | The charts' windows and the lines their legends switched off. |
| 146 | `final Set<String> worthHidden` | ...the fund's: what was put in less what was taken out is off its chart until asked for, so the axis is the worth's own (UX11). |
| 149 | `TextField box` | The search box, and whether the player was typing in it when the month redrew the page. |
| 158 | `String ticketKey` | THE TICKET, kept on the screen: which security it is for, buy or sell, by amount or by quantity, the figure, the price (FAIR, BID, ASK, LAST, or OWN - fair value moved by `steps` per cent), and whether it is at its re... |
| 159 | `boolean buy` |  |
| 160 | `boolean byAmount` |  |
| 161 | `MoneyDraft amount` |  |
| 162 | `String priceKind` |  |
| 163 | `int steps` |  |
| 164 | `boolean review` |  |
| 177 | `boolean here` | A MONTH LANDING (the spec's 5): whether the tab was showing before this draw (FinancesScreen sets it), the page and the month last drawn, and the worth the hero said then. |
| 178 | `private String drawnPage` |  |
| 179 | `private int drawnMonth` |  |
| 180 | `private double shownWorth` |  |
| 183 | `private int shownWorthUnits` | The units shownWorth was shown in (Kept.units()): a reform since, and it is a figure of the old money, counted up from never (REV-CUR1 delta 7, 12). |
| 184 | `private boolean landed` |  |
| 187 | `String holdingAsked` | The words HOLDINGS' own box was asked for (UX11). |
| 1205 | `private String part` | The part an old page's name asked for, to scroll to once the page is drawn (asked(), landOnPart()); null for none. |
| 1208 | `private final Map<String, Node> parts` | The nodes the parts are, as the last draw made them. |
| 1211 | `boolean searched` | Whether the results of Search's box are listed: a chip was pressed, or the old Search page was named. |
| 1471 | `private double[] worth` |  |
| 3232 | `LoanPackage.Kind loansKind` | The kind of loans the order is for, and its amount: kept across the clock's redraws as the order ticket's fields are. |
| 3233 | `MoneyDraft loansAmount` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 3330 | **type** `final class FundScreen` | The city's fund on the Finances tab, as a brokerage (0.7.39), one page since UX22: a verdict, its worth over the years, what it holds as a treemap with a Search box, its cash last month as a waterfall and its rules do... |
| 79 | 4 | `FundScreen(UserInterface ui, FinancesScreen fin)` |  |

### THE PAGES (lines 84-125)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 7 | `static String pageFor(String page)` | An older door's page by its new name: Holdings is Portfolio, By hand is Search (Government's doors still say Holdings), and the four pages are the one page's (asked() says which part). |

### what is kept across the clock's redraws: the page, the box, the ticket (lines 126-255)

| line | len | member | says |
|---:|---:|---|---|
| 190 | 4 | `private void fold(String key)` | A fold's press: open, or shut again. |
| 196 | 24 | `void leaveCity()` | Another city opened (FinancesScreen.leaveCity()): no security open and no ticket - a lot's key names another lot there - no month drawn, and the charts back on their range. |
| 222 | 11 | `void draw(VBox page, String name)` | Draws one of the fund's pages - or the security open - into `page`. |
| 235 | 9 | `void openSecurity(String key)` | Opens a security's page from the page drawn now. |
| 246 | 4 | `void back()` | Back to the page the security was opened from. |
| 252 | 1 | `void go(String page)` | A page of the fund, from a door. |
| 254 | 1 | `private void redraw()` |  |

### WORDS - every figure and sentence the pages compose, worked out (lines 256-350)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 1 | `static String sym(Game g)` | The city's sign. |
| 265 | 1 | `static String d(Game g, double thousands)` | Local money: "$2.4M", "−$725k". |
| 268 | 3 | `static String signed(Game g, double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 273 | 4 | `static String price(Game g, boolean bond, double p)` | A price a unit: a share's money ("$101,771", "$0.942"), or a bond's per 100 ("102.80 per 100"). |
| 279 | 8 | `static String shares(double n)` | Shares: two places from one ("553.73"), four under it ("0.0076"), and none at all as "0". |
| 289 | 3 | `static String units(Game g, boolean bond, double n)` | Units of a holding: shares, or face in money. |
| 294 | 3 | `static String pct1(double share)` | A share as a percentage, to one place, with a true minus. |
| 299 | 8 | `static String nth(double share)` | A unit share as "a tenth" or "a 24th": the dial the sentence names (the fund's sale of the excess, its idle cash's transfer), not a copy of it. |
| 309 | 4 | `static String signedPct(double share)` | ...signed: "+14.4%". |
| 315 | 1 | `static String move(double share)` | A move in ink with its arrow: "▲ +4.3%", or "unchanged" when it rounds to none - never a verdict's colour. |
| 318 | 6 | `static String move(double share, int months)` | An observed move over its actual span; the common formatter chooses its readable unit. |
| 326 | 6 | `static String left(int now, int maturity)` | The time a bond has left: "3y 5m left", "5 months left", "a month left", "falls due this month". |
| 334 | 1 | `static String month(int m)` | A month as the pages date things: "Apr 2197". |
| 337 | 13 | `static String securityName(Game g, String key)` | A security's name by its key: the company's, "the rescue book", or the bond's. |

### the hero (lines 351-424)

| line | len | member | says |
|---:|---:|---|---|
| 359 | 3 | **type** `record Hero(String value, String ret, String retTone, String since, String sinceInfo, String cash, String c...` | The Portfolio's hero, in words: the fund's worth; its return over the chart's window ("▲ +D$X (+Y%) over 10Y", or since when it was recorded) in P&L's colour; since it began, exactly; and its three small figures - cas... |
| 363 | 50 | `static Hero hero(Game g, ChartModel window)` |  |
| 415 | 3 | `static boolean wholeRange(ChartModel window)` | Whether a window shows the whole of a named range ("over 10Y"): picked by its chip, not moved since, not "All", and the history at least that long - else the window says its months. |
| 420 | 4 | `static String rangeName(int range)` | A range's name: "1Y", "10Y", "All". |

### the holdings (lines 425-583)

| line | len | member | says |
|---:|---:|---|---|
| 434 | 3 | **type** `record Holding(String group, String key, String name, String sub, int company, int bondId, String issuer, S...` | One row of HOLDINGS: its group, the lot's key, its name and the line under it, the units, the price and its staleness, the worth, the average cost and whether it was counted at market value, the unrealized P&L, and th... |
| 449 | 5 | `static String incomeNote(double transferLastMonth, double incomeLastMonth)` | The note under INCOME LAST MONTH: how much of the transfer the income covered when there was both, else what the income is made of. |
| 456 | 5 | `static String incomeLabel(String kind)` | The label of a lot's income on its page, by its kind: coupons for a bond; dividends and the lending fees for the market book's shares, which the fee is credited to; dividends for the rescue book's, the preferred's and... |
| 463 | 3 | `static String writtenOffWords(String name, boolean bond)` | The record's line for a security written off with what it was: a bond's face is gone, a company's shares go with the company (LF1c: it said "its face gone" of both). |
| 468 | 4 | `static String lendingFeeWords(double companies)` | The record's one line a month for the fees the world paid on the shares the market book lent a short, in this many companies (LF1c: it was the row's kind, LENDING_FEE). |
| 473 | 48 | `static List<Holding> holdings(Game g)` |  |
| 523 | 7 | `static Formats.Unit worthUnit(Game g)` | The one unit HOLDINGS' WORTH column takes (UX8): what the largest of its rows needs, an issuer's bonds being one row. |
| 532 | 8 | `static Formats.Unit kindsUnit(Game g)` | ...and SINCE IT BEGAN, BY KIND's four money columns': what the largest of them needs. |
| 542 | 5 | `static String bargain(FundLedger.Lot lot, double moneyDust)` | "bought 26% below value": a lot whose buys paid FundLedger.BARGAIN or more under what they bought was worth at the step's value (the spec's 5); null otherwise. |
| 549 | 1 | **type** `record KindLine(String name, String putIn, String gotBack, String worth, String income, Pnl gain, String note)` | The lines of SINCE IT BEGAN, BY KIND, and its total. |
| 551 | 18 | `static List<KindLine> kinds(Game g)` |  |
| 571 | 1 | **type** `record Closed(String key, String name, String when, Pnl realized, String income)` | One closed lot: its name, the month it closed and why it closed, what it realized, what it paid. |
| 573 | 10 | `static List<Closed> closed(Game g)` |  |

### search (lines 584-634)

| line | len | member | says |
|---:|---:|---|---|
| 587 | 2 | **type** `record Found(String section, String key, String name, String sub, String tag, String price, String move, St...` | One row of Search: its section, key, name and the line under it, its kind tag, price, move or yield, what the fund holds of it, and its sparkline. |
| 590 | 3 | `static List<Found> found(Game g, String query, String filter)` |  |
| 595 | 39 | `static List<Found> found(Game g, List<FundView.Hit> hits)` | Only the hits on show need their prices, dates and moves put into words. |

### a security (lines 635-793)

| line | len | member | says |
|---:|---:|---|---|
| 638 | 1 | **type** `record Security(String name, String tag, String price, double raw, String priceNote, List<String[]> facts)` | A security's head and its eight facts, in words. |
| 640 | 70 | `static Security security(Game g, String key)` |  |
| 712 | 1 | **type** `record PositionLine(String label, String value, String tone, String note)` | The lines of YOUR POSITION: a label, a figure, its colour (null: the head's ink), and a muted line under it (null: none). |
| 714 | 79 | `static List<PositionLine> position(Game g, String key)` |  |

### the ticket (lines 794-931)

| line | len | member | says |
|---:|---:|---|---|
| 797 | 1 | **type** `record Ticket(FundView.Quote quote, List<PositionLine> lines, Press press, String held, double limit)` | What the ticket says: its quote's lines, the press, and the sentence under the button (null: none). |
| 800 | 14 | `static double limitFor(Game g, String key, boolean buy, String kind, int steps)` | The price a unit the ticket would post at for its kind, and 0 for fair value (what the rule asks at; a bond's value is its bid too). |
| 824 | 107 | `static Ticket ticket(Game g, String key, boolean buy, boolean byAmount, double figure, String kind, int steps, boolean review)` | THE TICKET'S WORDS (the spec's 4.4): FundView.quote() on today's book, said line by line - what is offered at the price and what would rest, what stands ahead of it, the price over fair value, no fee, the free cash af... |

### the record (lines 932-1115)

| line | len | member | says |
|---:|---:|---|---|
| 938 | 12 | **type** `record Act(int month, String what, String by, String units, String money, Pnl realized, double made, String...` | One line of Activity: its month, what happened, who, the units, the money, what it realized, the lot to open, and lines it holds (a month's rule trades together; a month's write-downs of the bonds of one sector, `down`). |
| 941 | 3 | `Act(int month, String what, String by, String units, String money, Pnl realized, double made, String key, boolean fromLog, List...` _(in FundScreen.Act)_ |  |
| 946 | 3 | `String fold()` _(in FundScreen.Act)_ | What the line is kept and opened under: its month and its words, or the sector a line of write-downs holds (its words are figures). |
| 956 | 5 | `static List<Act> acts(Game g, String group, String key, int months)` | The record's lines, newest first, grouped: a month's rule trades on one side of one market are one line with the lots inside, and so are a month's write-downs of one sector's bonds. |
| 963 | 53 | `static List<Act> acts(Game g, List<FundView.Line> lines, String key)` | The visible part of the record, with the same grouping on every page. |
| 1018 | 14 | `static Act writtenDown(Game g, String sector, List<FundView.Line> down)` | A month's write-downs of one sector's bonds as one line, every figure its lots' sum, the lots inside. |
| 1034 | 72 | `static Act act(Game g, FundView.Line l)` | One line, in words. |
| 1108 | 7 | `static String markAfter(Game g, FundLedger.Activity a)` | A hand trade in shares, after it: the month's last trade is every holding's mark - "your own trade moves the mark" (the spec's 5) - while that month's is still the last. |

### PORTFOLIO - what is it worth, has it made money, and on what? (lines 1116-1192)

| line | len | member | says |
|---:|---:|---|---|
| 1121 | 10 | `static String holdsInfo()` | WHAT IT HOLDS' (i). |
| 1139 | 53 | `Node worthCard(Game g)` | WHAT IT IS WORTH: the fund's worth and its return over the chart's window, what made it, and the worth over the years with the bank's rescue marked (the old Portfolio's hero, drawn in the one page's column). |

### THE CITY'S FUND, ONE PAGE (UX22, mockup 6) - what is it doing, what is it (lines 1193-1356)

| line | len | member | says |
|---:|---:|---|---|
| 1217 | 11 | `void asked(String page)` | An old page's name, as a door asks for it (FinancesScreen.drawPage() hands it here before the page is the one page): Search and By hand are the holdings' box and list the market, Holdings the holdings, Activity the mo... |
| 1230 | 12 | `private void landOnPart()` | The page scrolled to the part a door named, once: a month's redraw never moves it again. |
| 1244 | 4 | `private<T extends Node> T partOf(String key, T node)` | Names a part of the page for landOnPart(). |
| 1257 | 43 | `void fundPage(VBox page)` | The one page: the verdict, the fund's worth over the years, what it holds as a treemap with its search box, and its cash last month as a waterfall; its rules docked beside the panel, or in the wide page's own column b... |
| 1302 | 9 | `static String verdictTitle(double transfer, double income, boolean earns)` | The verdict's words: what the fund paid the treasury against what it earned (pure: the probe reads them). |
| 1313 | 6 | `static String verdictLine(Game g, FundView.Portfolio p)` | ...and the line under it: what went out and by which rule, and what came in against it. |
| 1325 | 7 | `private static Label strongWords(String text, int size, String tone)` | Words that wrap, in the strong face at a size, their style set once. |
| 1334 | 15 | `VBox verdictCard(Game g)` | The verdict at the top: the fund's icon in money's blue and what it is doing, in ink. |
| 1351 | 5 | `static List<ChartModel.Mark> rescueMarks(Game g)` | What the rescue of the bank drew on the fund, as marks over the worth's chart: each resolution's month and what the city paid (TreasuryFund.getResolutions()). |

### what it holds: a treemap with its search box (lines 1357-1544)

| line | len | member | says |
|---:|---:|---|---|
| 1375 | 1 | **type** `record Cell(String key, String name, String icon, double worth, String fill, String note)` | One block of the treemap: what it is, what it is worth, and how it is drawn. |
| 1378 | 18 | `static List<Cell> cells(Game g)` | The blocks the fund's holdings and its cash make, the largest first: every holding worth anything, sized by its worth (pure: the probe reads them). |
| 1401 | 28 | `VBox holdingsSection(Game g)` | WHAT IT HOLDS as a map of its worth: a block a holding, its area its worth's share of the fund, a click on one opening its page; over it the search box and its four chips, and under them the results once words are typ... |
| 1431 | 33 | `private VBox blockNode(Game g, Cell c, double whole)` | One block: its name with its icon, its worth and its share of the fund, whichever of them the block is big enough to hold (Treemap.fit()). |
| 1470 | 74 | **type** `static final class Treemap extends javafx.scene.layout.Pane` | The map of the holdings (UX22): its blocks are the children, each sized by the worth it was given - squarified (Bruls, Huizing and van Wijk), so the blocks stay near square - and laid out to the pane's own width and h... |
| 1474 | 8 | `void set(List<Region> blocks, double[] worth, double height)` _(in FundScreen.Treemap)_ | The blocks, largest first, and their worths; the height the map is held to. |
| 1483 | 15 | `protected void layoutChildren()` _(in FundScreen.Treemap)_ |  |
| 1500 | 10 | `private static void fit(Region block, double w, double h)` _(in FundScreen.Treemap)_ | The words a block has room for: each of its labels shown while it fits the block's width and the height left, none after one that does not. |
| 1515 | 28 | `static double[][] squarify(double[] area, double x, double y, double w, double h)` _(in FundScreen.Treemap)_ | The squarified layout of `area` (descending, their sum the rectangle's): rows laid along the shorter side, each row grown while it makes its worst block no less square. |

### its cash last month: a waterfall (lines 1545-1869)

| line | len | member | says |
|---:|---:|---|---|
| 1556 | 12 | `static List<Pieces.Step> monthSteps(Game g)` | The month's steps, in the order they are drawn: what came in, then what went out. |
| 1569 | 3 | `private static void step(List<Pieces.Step> out, String name, double amount, String icon)` |  |
| 1577 | 11 | `VBox monthCard(Game g)` | ITS CASH LAST MONTH: the waterfall of what came in and went out. |
| 1593 | 9 | `private VBox walkLines(Game g, FundView.RangeWalk w)` | What the window's return is, in figures (UX11): worth at its start, what was put in and taken out since, what it made, worth at its end. |
| 1604 | 9 | `private HBox pressed(HBox row, Runnable go)` | A row of the panel that opens something: its look under the pointer, and its press. |
| 1615 | 22 | `TimeChart worthChart(Game g)` | The fund's worth and the net put in on City History's big chart, the FUND and BANK decisions as flags. |
| 1639 | 24 | `VBox holdsCard(Game g)` | WHAT IT HOLDS: the four parts as one bar, and the shares against the rule's aim (the Holdings page's until 0.7.39, moved whole). |
| 1672 | 20 | `VBox holdingsCard(Game g)` |  |
| 1693 | 5 | `static Label groupHead(String text)` |  |
| 1700 | 27 | `static VBox figureCell(String value, String tone, String note, double width)` | A figure in a column, right-aligned, wrapping rather than cut, with a muted line under it (null: none). |
| 1729 | 7 | `String iconOf(String key)` | The icon a holding is drawn with: its sector's, the bank's, a bond's paper, the safe for the preferred. |
| 1738 | 6 | `static String colourOf(String key)` | ...and its colour. |
| 1746 | 10 | `static void pop(Label l)` | A label grown a little and back, once, as a month lands on it. |
| 1767 | 51 | `VBox kindsCard(Game g)` |  |
| 1819 | 34 | `VBox closedCard(Game g)` |  |
| 1854 | 15 | `HBox closedRow(Closed c)` |  |

### SEARCH - what can the fund buy, and what is it doing? (lines 1870-2063)

| line | len | member | says |
|---:|---:|---|---|
| 1888 | 1 | `boolean searching()` | Whether the results are listed: words are typed, or a chip was pressed (the old Search tab listed the market on an empty box; the page's treemap is the market of what it holds, so the list waits to be asked for). |
| 1894 | 41 | `VBox searchBlock(Game g)` | Search as the holdings' box (UX22): the box and its four chips over the results, the old Search tab's - FundView.search() on what is typed, the results refilled in place as the box is typed in, a result opening its se... |
| 1937 | 46 | `void fillResults(Game g, VBox results)` | The results, refilled in place as the box is typed in (a redraw would lose the next key). |
| 1984 | 48 | `HBox foundRow(Game g, Found f)` |  |
| 2034 | 16 | `private HBox narrowFound(Found f, VBox named)` | A result in the panel: what it is, its price and its move, and what the fund holds of it under its name. |
| 2051 | 6 | `static Region spacer(double w)` |  |
| 2059 | 4 | `static List<Integer> months(Game g, int n)` | The last `n` months of the history's axis, for a sparkline of n points. |

### A SECURITY - what is it, what has it done, and what do we have in it? (lines 2064-2391)

| line | len | member | says |
|---:|---:|---|---|
| 2068 | 80 | `void securityPage(VBox page)` |  |
| 2150 | 11 | `static String windowMove(double[] series, List<Integer> axis, ChartModel window)` | The move over a chart's window, in ink: "▲ 4.3% over 10Y". |
| 2163 | 24 | `TimeChart priceChart(Game g, int c)` | A company's price a share today, its fair value, and the fund's average cost, on City History's chart. |
| 2189 | 23 | `VBox cashFlowCard(Game g, CorporateBond b)` | A bond's chart is what it still pays (the spec's D9): a column a calendar year, its coupons and its face, the fund's part solid. |
| 2214 | 35 | `GridPane factsGrid(Game g, String key, List<String[]> facts)` | KEY STATS: eight tiles, four across; the market book against the cap as a bullet bar. |
| 2251 | 38 | `Node bookCard(Game g, String key)` | THE BOOK: today's depth, asks over bids, a row a price level, each with what rests there. |
| 2290 | 28 | `Node depthRow(Game g, OrderBook.Level l, boolean bid, double most, boolean bond)` |  |
| 2320 | 14 | `VBox recordCard(Game g, String key)` | This security's own record: its newest SECURITY_ROWS lines. |
| 2336 | 20 | `VBox positionCard(Game g, String key)` | YOUR POSITION. |
| 2364 | 16 | `static HBox narrowLine(String label, String value, String tone)` | A line in the security page's right column, 412 at the 1,389 window: its words at the left and its figure at the right, both wrapping rather than cut - FinancesScreen.cardLine()'s figure is never cut, and a long quote... |
| 2382 | 9 | `VBox stakeCard(Game g)` | The city's stake in its bank as a ring, with a door to the Bank tab's owners (the rescue book's card's, here too). |

### the ticket (lines 2392-2668)

| line | len | member | says |
|---:|---:|---|---|
| 2395 | 9 | `void resetTicket(String key)` | A new security's ticket: buy, by amount, nothing chosen, at fair value. |
| 2420 | 99 | `VBox ticketCard(Game g, String key)` |  |
| 2521 | 20 | `Node priceChips(Game g, String key, boolean bond)` | The price chips: fair value (the rule's ask; a bond's value, the rule's), the best bid, the best ask, the last trade, and a step of 1% of fair either way. |
| 2543 | 13 | `static Map<String, String> priceChoices(Game g, String key)` | The price chips' words and the kind each picks: fair value (the rule's ask; a bond's value, the rule's price both ways) first, then the best bid, the best ask and the last trade where the book has them. |
| 2558 | 7 | `static String[] ticketFigure(Game g, Ticket t, boolean bond, boolean byAmount, double amount)` | The ticket's figure in words, and the other unit it comes to: "D$1.0M" and "≈ 9.87 shares". |
| 2567 | 1 | `void press(Game g, String key, Ticket t)` | The action button's press: review, then place. |
| 2570 | 20 | `void press(Game g, String key, Ticket t, int epoch, MoneyDraft sum)` | ...the ticket drawn in the money's `epoch` from the draft `sum`: placed only in it. |
| 2592 | 16 | `static void place(Game g, String key, boolean buy, Ticket t, MoneyDraft sum)` | Places the ticket's order through Game's own calls - what the reviewed press does (the probe's path too): a buy of the quote's money, a sale of its units, at the ticket's price (0 is fair value). |
| 2610 | 27 | `VBox waitingFor(Game g, String key)` | The player's orders for one security - or all, with `key` null: waiting for the step, each with Cancel, and on the book, filled so far. |
| 2638 | 5 | `static Label captionLine(String text)` |  |
| 2644 | 9 | `HBox orderRow(String words, String act, Runnable go)` |  |
| 2655 | 13 | `static String orderWords(Game g, TreasuryFund.HandOrder o, boolean posted)` | An order of the player's, in words: "Buy D$4.0M of Construction at fair value", or posted, "...: 0 of 39.47 filled". |

### ACTIVITY - what has the fund done, and what was done to it? (lines 2669-2757)

| line | len | member | says |
|---:|---:|---|---|
| 2677 | 48 | `void recordCards(VBox page)` | The record of the fund (the old Activity page, UX22): YOUR ORDERS, the chips and the months and years as tables. |
| 2727 | 30 | `HBox actRow(Game g, Act a, boolean dated, String extra)` | One line of the record: what, by whom, units, money, realized, and "›" to its security; a grouped line opens. |

### ITS RULES, DOCKED (UX22) - how does it run, and how do I move money? (lines 2758-2936)

| line | len | member | says |
|---:|---:|---|---|
| 2780 | 3 | `static TreasuryFund.WithdrawalRule ruleNamed(String name)` | The rule a switch's name picks. |
| 2785 | 3 | `static String nameOf(TreasuryFund.WithdrawalRule rule)` | The rule's name for its switch. |
| 2797 | 58 | `VBox rulesCard(Game g, boolean docked)` | The fund's rules in the dock's card shape: the withdrawal - its switch of the two rules, what the rule owes the treasury next month, and under A share of its worth the steps dial as it was (withdrawalCard()) - then th... |
| 2861 | 19 | `void rulesDetails(VBox page, boolean narrow)` | What stands under the page after the rules (UX22): the cards of Rules & cash the docked card has no room for. |
| 2882 | 6 | `static String dialInfo()` | The yearly share's (i). |
| 2893 | 5 | `VBox dialCard(Game g)` | THE YEARLY SHARE, in full: what it reads against (UX22: its share and its steps are in the docked rules, rulesCard(); the card is what is left of the old THE YEARLY SHARE under them). |
| 2900 | 12 | `FlowPane dialSteps(Game g)` | The yearly share's four steps, as chips (UX22: the card's, and the docked rules' too). |
| 2914 | 22 | `VBox dialFacts(Game g)` | What the yearly share reads against, under its steps: the foreign debt's move left out, what the rollover keeps, the floor, the last pay-in and what it has been paid. |

### THE WITHDRAWAL (0.7.48, C2) (lines 2937-3223)

| line | len | member | says |
|---:|---:|---|---|
| 2943 | 13 | `static String withdrawalInfo()` | The withdrawal's (i). |
| 2970 | 12 | `static String withdrawalWords(double rate)` | The withdrawal's status line (pure: the probe reads it): nothing at 0, Norway's rule at the default, and otherwise the year it makes - twelve times the rate, the rule's own arithmetic - and how soon, earning nothing, ... |
| 2984 | 3 | `static String withdrawalShare(double rate)` | The withdrawal in a few words, as the page's head reads it: "0.25% of its worth a month". |
| 2996 | 14 | `static java.util.function.DoubleFunction<List<Pieces.Effect>> withdrawalEffects(Game g)` | What the withdrawal would do at any value of its thumb (pure: the probe reads them), each PolicyPreview.fundWithdrawalAt() against the dial in force: next month's to the treasury, what its cash pays of it, the rest - ... |
| 3012 | 13 | `VBox withdrawalCard(Game g, double ladderWidth, boolean stacked)` | THE WITHDRAWAL (0.7.48, C2): the dial on a Levers card, as the fare's on Infrastructure - its reading, its status, the ladder, what it would do, and its Apply once staged. |
| 3027 | 10 | `static String transferInfo(TreasuryFund fund)` | The transfer's (i): the withdrawal dial in force, read. |
| 3039 | 42 | `VBox transferCard(Game g)` | TO THE TREASURY: last month's, paid and not, this year's, next month's, and what came in. |
| 3088 | 15 | `VBox rescueBookCard(Game g)` | THE RESCUE BOOK: the city's stake in its bank as a ring, the book's lines, and the preferred's terms (0.7.39). |
| 3105 | 15 | `static List<String> rescueTerms(Game g)` | The preferred's terms and its warrants', a line each (0.7.39). |
| 3122 | 3 | `private static double[] moneySteps(Game g, double value)` | Money steps shared by the fund's transfers, securities and loan orders. |
| 3127 | 6 | `private static String moveInfo(Game g)` | What the fund can transfer, and the smallest step in the city's current money. |
| 3135 | 9 | `VBox moveCard(Game g)` | PAY IN, DRAW OUT: the amount and its steps (FinancesScreen.fundAsk), and the two moves. |
| 3146 | 33 | `List<Node> moveRows(Game g)` | What PAY IN, DRAW OUT asks and does: the amount, its steps and the two buttons (UX22: the card's, and the docked rules' too). |
| 3181 | 5 | `static Press payInPress(Game g, double ask)` | PAY IN's press: choose, nothing in the treasury, or what it would move. |
| 3188 | 5 | `static Press drawOutPress(Game g, double ask)` | DRAW OUT's press: only the fund's free cash - not what the player's buys hold - can be drawn. |
| 3195 | 12 | `static String capRule()` | THE RULE's sentence on the cap. |
| 3209 | 14 | `VBox ruleCard(Game g)` | THE RULE: the shares against the aim, the cap in words, and the treasury's rescue setting. |

### THE BANK'S LOANS (LP4) - what does the bank sell, what does the fund take of it, and what will it order? (lines 3224-3402)

| line | len | member | says |
|---:|---:|---|---|
| 3253 | 7 | `static String loansName(LoanPackage.Kind kind)` | A kind's name on its row. |
| 3262 | 1 | `static String loansWords(LoanPackage.Kind kind)` | ...in a sentence, as the order button names it. |
| 3265 | 7 | `static String loansShort(LoanPackage.Kind kind)` | ...short, as the ticket's switch names it. |
| 3274 | 1 | `static String loansRoomTitle()` | The rule's room, named. |
| 3277 | 3 | `static String loansRoomNote(Game g, FundView.PackageDesk desk)` | ...and what it is: the rule's share of the fund's worth, less what the fund holds (each row shows its own kind's holding). |
| 3282 | 7 | `static String loansNoRoom(FundView.PackageDesk desk)` | What the card says with no room: the rule buys no insured loans now, because the fund is worth nothing or holds its share already. |
| 3291 | 4 | `static String loansPastTheRule(FundView.PackageDesk desk)` | LP4 (REV-LP4): the order is the owner's, held to the fund's cash alone, so it can take the fund past the share the rule keeps to. |
| 3297 | 1 | `static String loansHeld(Game g, FundView.PackageKind k)` | What the fund holds of a kind, at par. |
| 3300 | 5 | `static String loansSale(Game g, FundView.PackageKind k)` | The month's sale of a kind: what the bank offered, what the fund took at what price per 100, and what went abroad. |
| 3307 | 1 | `static String loansOrder(Game g, double order)` | The player's order of a kind, waiting for next month's sale. |
| 3310 | 1 | `static String loansAnyOrder(Game g, double order)` | An order of any kind (only a harness or an older save places one): there is no Cancel for it here. |
| 3313 | 1 | `static String loansFree(Game g, double free)` | What the fund has free to hold for a new order. |
| 3316 | 5 | `static Press loansPress(Game g, FundView.PackageDesk desk, LoanPackage.Kind kind, double amount)` | The order button: held with no free cash, to choose with no amount, else to place (an amount past the free cash is placed as the free cash, as Game does). |
| 3326 | 10 | `VBox loansCard(Game g)` | THE BANK'S LOANS: the rule's room for insured loans, a row a kind (what the fund holds, the month's sale, and the player's order with its Cancel), an order of any kind where one waits, and the ticket that orders a kin... |
| 3338 | 10 | `VBox loansRoom(Game g, FundView.PackageDesk desk)` | The rule's room for insured loans, or that it has none. |
| 3350 | 12 | `VBox loansRow(Game g, FundView.PackageKind k)` | One kind: its name with what the fund holds of it, the month's sale, and the player's order with its Cancel while one waits. |
| 3364 | 38 | `VBox loansTicket(Game g, FundView.PackageDesk desk)` | The ticket: the kind, the amount with its steps, the free cash, that an order is held to it and not to the rule's room, and the button that orders it for next month's sale. |

