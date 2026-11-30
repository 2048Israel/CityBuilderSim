# FundScreen.java - 2,779 lines · 114 methods · 26 constants · interface

`ham/citybuildersim/ui/FundScreen.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The city's fund on the Finances tab, as a brokerage (0.7.39): its Portfolio - what it is worth, what it has made and on what, every holding with its average cost and P&L - a Search of the shares and bonds it can buy, a page a security with the order ticket beside the fund's position in it, its Activity, and its Rules & cash.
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
> WHAT IT IS. Four pages under Finances' frame - PAGES - and a page a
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

**Uses:** [Palette](Palette.md) (236), [Kept](Kept.md) (232), [FundView](FundView.md) (125), [Game](Game.md) (67), [TreasuryFund](TreasuryFund.md) (67), [FundLedger](FundLedger.md) (62), [Formats](Formats.md) (20), [Icons](Icons.md) (19), [Equity](Equity.md) (19), [TimeChart](TimeChart.md) (19), [ChartModel](ChartModel.md) (16), [OrderBook](OrderBook.md) (12), [FinancesScreen](FinancesScreen.md) (9), [CityCalendar](CityCalendar.md) (8), [Pieces](Pieces.md) (8), [CorporateBond](CorporateBond.md) (7), [HistoryScreen](HistoryScreen.md) (7), [HistorySave](HistorySave.md) (5), [Money](Money.md) (4), [Bank](Bank.md) (4), [PolicyPreview](PolicyPreview.md) (4), [MagnitudeSteps](MagnitudeSteps.md) (3), [UserInterface](UserInterface.md) (2), [SectorScreen](SectorScreen.md) (2), [DecisionLog](DecisionLog.md) (2), [Levers](Levers.md) (2), [Exchange](Exchange.md) (1), [DebtManager](DebtManager.md) (1), [BondMarket](BondMarket.md) (1), [BankScreen](BankScreen.md) (1)... and 2 more

**Used by (4):** [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 84 | THE PAGES |
| 124 | · what is kept across the clock's redraws: the page, the box, the ticket |
| 265 | WORDS - every figure and sentence the pages compose, worked out |
| 359 | · the hero |
| 433 | · the holdings |
| 585 | · search |
| 635 | · a security |
| 790 | · the ticket |
| 925 | · the record |
| 1106 | PORTFOLIO - what is it worth, has it made money, and on what? |
| 1136 | · · the hero: its worth, its return, since it began; the chart |
| 1170 | · · what it holds, and the rule's aim (the old Holdings page's, whole) |
| 1173 | · · every holding |
| 1176 | · · since it began, by kind; closed |
| 1181 | · · the doors |
| 1598 | SEARCH - what can the fund buy, and what is it doing? |
| 1755 | A SECURITY - what is it, what has it done, and what do we have in it? |
| 1766 | · · the left: its head, its chart, its facts, its book, its record |
| 1805 | · · the right: your position, and the ticket |
| 2064 | · the ticket |
| 2098 | · · buy or sell; by amount or by quantity |
| 2117 | · · the figure and its steps |
| 2158 | · · the price |
| 2161 | · · the quote |
| 2169 | · · the action |
| 2182 | · · this security's orders: waiting, and on the book |
| 2326 | ACTIVITY - what has the fund done, and what was done to it? |
| 2441 | RULES & CASH - how does it run, and how do I move money? |
| 2518 | · THE WITHDRAWAL (0.7.48, C2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 89 | `FundScreen.AREA` | `"The city's fund"` | The area's name on Finances. |
| 92 | `FundScreen.PAGES` | `{ "Portfolio", "Search", "Activity", "Rules & cash" }` | The fund's four pages (0.7.39; "Holdings" and "By hand" until then). |
| 94 | `FundScreen.ICONS` | `{ Icons.SAFE, Icons.EXCHANGE, Icons.REPORTS, Icons.SETTINGS }` | ...and their icons on the chips. |
| 104 | `FundScreen.ACTIVITY_MONTHS` | `12` | The months of Activity shown outside the older calendar years' folds. |
| 107 | `FundScreen.SEARCH_ROWS` | `40` | The first Search results shown, and the additional rows each Show more reveals. |
| 110 | `FundScreen.SECURITY_ROWS` | `12` | The rows of a security's own record under its book. |
| 113 | `FundScreen.CLOSED_ROWS` | `8` | The closed lots the Portfolio's CLOSED card lists before its fold. |
| 116 | `FundScreen.CLOSED_FOLD_ROWS` | `200` | The most closed lots the CLOSED card lists with its fold open, the newest; the older are counted, not drawn (CD9: a fund 2,400 months old had closed 5,562, and the fold drew every one, over a gigabyte of nodes, which ... |
| 119 | `FundScreen.MONEY_STEP` | `1_000` | The least money step in thousands for the order ticket and PAY IN, DRAW OUT; larger steps follow the amount. |
| 122 | `FundScreen.LEFT` | `812, RIGHT = 412` | The security page's two columns at the 1,389 window: the picture and its facts, then the position and the ticket. |
| 164 | `FundScreen.FAIR` | `"fair", BID = "bid", ASK = "ask", LAST = "last", OWN = "own"` | The ticket's prices. |
| 447 | `FundScreen.SHARES` | `"COMPANY SHARES", RESCUE = "THE RESCUE BOOK", BONDS = "BONDS"` | The holdings' groups, in the page's order. |
| 454 | `FundScreen.INCOME_KINDS` | `"dividends, coupons and lending fees"` | What the fund's income is made of, in words (LF1c): a share lot's income holds the lending fees the world pays for the shares the market book lent a short (FundLedger.lendingFee()) beside its dividends, and a bond's i... |
| 1123 | `FundScreen.HERO_INFO` | `"Everything the fund holds at the marks every other holder uses, and its cash...` | THE CITY'S FUND's (i). |
| 1250 | `FundScreen.COL_NAME` | `250, COL_UNITS = 120, COL_PRICE = 110, COL_VALUE = 110, COL_AVG = 110, COL_PN...` | HOLDINGS' columns: the name, units, price, worth, average cost, unrealized, and the share of the fund's bar. |
| 1253 | `FundScreen.HOLDINGS_INFO` | `"Every lot the fund holds, at its mark, with what it cost by the average-cost...` | HOLDINGS' (i). |
| 1463 | `FundScreen.POP_MILLIS` | `220` | How long a payment's pop takes each way. |
| 1490 | `FundScreen.KINDS_INFO` | `"Each kind of holding since the fund began: what the city put into it(bought ...` | SINCE IT BEGAN, BY KIND's (i). |
| 1603 | `FundScreen.FILTERS` | `{ "All", "Shares", "Bonds", "Held" }` | Search's chips. |
| 1606 | `FundScreen.SEARCH_INFO` | `"Every company listed on the exchange, every business's bond still outstandin...` | Search's (i): the spec's D1. |
| 2078 | `FundScreen.TICKET_INFO` | `"An order goes on the book at the next month's step, after every other partic...` | THE ORDER TICKET's (i). |
| 2331 | `FundScreen.GROUPS` | `{ "All", FundView.TRADES, FundView.INCOME, FundView.MONEY, FundView.EVENTS }` | Activity's chips: every row, or one group of them (FundView.groupOf()). |
| 2521 | `FundScreen.WITHDRAWAL_LADDER` | `520` | The withdrawal's ladder: the card runs the page's width, the dial at the left and what it would do beside it. |
| 2539 | `FundScreen.WITHDRAWAL_CAVEAT` | `"next month's on the fund as it stands - its prices and what the book takes w...` | The withdrawal's caveat, under what it would do. |
| 2541 | `FundScreen.WITHDRAWAL_CAVEAT_INFO` | `"Next month's withdrawal is struck on what the fund is worth at the top of " ...` | ...and the sentence behind it, its (i). |
| 2664 | `FundScreen.RESCUE_BOOK_INFO` | `"What the city holds from rescuing its bank: the shares it took when it " + "...` | The rescue book's (i). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `private final UserInterface ui` | The window this screen draws into, and the tab it is drawn on. |
| 77 | `private final FinancesScreen fin` |  |
| 127 | `String security` | The security open, by its lot key ("S:Automotive", "B:142"), or null; and the page it was opened from. |
| 128 | `String cameFrom` |  |
| 131 | `String query` | The search box's words and its chip; Activity's chip and how many months it shows. |
| 132 | `String filter` |  |
| 133 | `String group` |  |
| 134 | `int activityMonths` |  |
| 135 | `int searchRows` |  |
| 136 | `private String resultsQuery` |  |
| 139 | `final Set<String> open` | Folds and opened rows, by key. |
| 142 | `final ChartModel worthWindow` | The charts' windows and the lines their legends switched off. |
| 143 | `final Set<String> worthHidden` |  |
| 146 | `TextField box` | The search box, and whether the player was typing in it when the month redrew the page. |
| 155 | `String ticketKey` | THE TICKET, kept on the screen: which security it is for, buy or sell, by amount or by quantity, the figure, the price (FAIR, BID, ASK, LAST, or OWN - fair value moved by `steps` per cent), and whether it is at its re... |
| 156 | `boolean buy` |  |
| 157 | `boolean byAmount` |  |
| 158 | `double amount` |  |
| 159 | `String priceKind` |  |
| 160 | `int steps` |  |
| 161 | `boolean review` |  |
| 174 | `boolean here` | A MONTH LANDING (the spec's 5): whether the tab was showing before this draw (FinancesScreen sets it), the page and the month last drawn, and the worth the hero said then. |
| 175 | `private String drawnPage` |  |
| 176 | `private int drawnMonth` |  |
| 177 | `private double shownWorth` |  |
| 178 | `private boolean landed` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 2707 | **type** `final class FundScreen` | The city's fund on the Finances tab, as a brokerage (0.7.39): its Portfolio - what it is worth, what it has made and on what, every holding with its average cost and P&L - a Search of the shares and bonds it can buy, ... |
| 79 | 4 | `FundScreen(UserInterface ui, FinancesScreen fin)` |  |

### THE PAGES (lines 84-123)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 5 | `static String pageFor(String page)` | An older door's page by its new name: Holdings is Portfolio, By hand is Search (Government's doors still say Holdings). |

### what is kept across the clock's redraws: the page, the box, the ticket (lines 124-264)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 18 | `void leaveCity()` | Another city opened (FinancesScreen.leaveCity()): no security open and no ticket - a lot's key names another lot there - no month drawn, and the charts back on their range. |
| 201 | 15 | `void draw(VBox page, String name)` | Draws one of the fund's pages - or the security open - into `page`. |
| 218 | 9 | `void openSecurity(String key)` | Opens a security's page from the page drawn now. |
| 229 | 4 | `void back()` | Back to the page the security was opened from. |
| 235 | 1 | `void go(String page)` | A page of the fund, from a door. |
| 237 | 1 | `private void redraw()` |  |
| 245 | 18 | `HBox head(Node history)` | The head on a security's page: "Finances › The city's fund › Automotive", each but the last a way back; at its right the debt's history door and a way back to the page it was opened from ("‹ Portfolio", "‹ Search"). |

### WORDS - every figure and sentence the pages compose, worked out (lines 265-358)

| line | len | member | says |
|---:|---:|---|---|
| 271 | 1 | `static String sym(Game g)` | The city's sign. |
| 274 | 1 | `static String d(Game g, double thousands)` | Local money: "$2.4M", "−$725k". |
| 277 | 3 | `static String signed(Game g, double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 282 | 4 | `static String price(Game g, boolean bond, double p)` | A price a unit: a share's money ("$101,771", "$0.942"), or a bond's per 100 ("102.80 per 100"). |
| 288 | 8 | `static String shares(double n)` | Shares: two places from one ("553.73"), four under it ("0.0076"), and none at all as "0". |
| 298 | 3 | `static String units(Game g, boolean bond, double n)` | Units of a holding: shares, or face in money. |
| 303 | 3 | `static String pct1(double share)` | A share as a percentage, to one place, with a true minus. |
| 308 | 8 | `static String nth(double share)` | A unit share as "a tenth" or "a 24th": the dial the sentence names (the fund's sale of the excess, its idle cash's transfer), not a copy of it. |
| 318 | 4 | `static String signedPct(double share)` | ...signed: "+14.4%". |
| 324 | 1 | `static String move(double share)` | A move in ink with its arrow: "▲ +4.3%", or "unchanged" when it rounds to none - never a verdict's colour. |
| 327 | 6 | `static String move(double share, int months)` | An observed move over its actual span; the common formatter chooses its readable unit. |
| 335 | 6 | `static String left(int now, int maturity)` | The time a bond has left: "3y 5m left", "5 months left", "a month left", "falls due this month". |
| 343 | 1 | `static String month(int m)` | A month as the pages date things: "Apr 2197". |
| 346 | 12 | `static String securityName(Game g, String key)` | A security's name by its key: the company's, "the rescue book", or the bond's. |

### the hero (lines 359-432)

| line | len | member | says |
|---:|---:|---|---|
| 367 | 3 | **type** `record Hero(String value, String ret, String retTone, String since, String sinceInfo, String cash, String c...` | The Portfolio's hero, in words: the fund's worth; its return over the chart's window ("▲ +D$X (+Y%) over 10Y", or since when it was recorded) in P&L's colour; since it began, exactly; and its three small figures - cas... |
| 371 | 50 | `static Hero hero(Game g, ChartModel window)` |  |
| 423 | 3 | `static boolean wholeRange(ChartModel window)` | Whether a window shows the whole of a named range ("over 10Y"): picked by its chip, not moved since, not "All", and the history at least that long - else the window says its months. |
| 428 | 4 | `static String rangeName(int range)` | A range's name: "1Y", "10Y", "All". |

### the holdings (lines 433-584)

| line | len | member | says |
|---:|---:|---|---|
| 442 | 3 | **type** `record Holding(String group, String key, String name, String sub, int company, int bondId, String issuer, S...` | One row of HOLDINGS: its group, the lot's key, its name and the line under it, the units, the price and its staleness, the worth, the average cost and whether it was counted at market value, the unrealized P&L, and th... |
| 457 | 5 | `static String incomeNote(double transferLastMonth, double incomeLastMonth)` | The note under INCOME LAST MONTH: how much of the transfer the income covered when there was both, else what the income is made of. |
| 464 | 4 | `static String incomeLabel(String kind)` | The label of a lot's income on its page, by its kind: coupons for a bond; dividends and the lending fees for the market book's shares, which the fee is credited to; dividends for the rescue book's, the preferred's and... |
| 470 | 3 | `static String writtenOffWords(String name, boolean bond)` | The record's line for a security written off with what it was: a bond's face is gone, a company's shares go with the company (LF1c: it said "its face gone" of both). |
| 475 | 4 | `static String lendingFeeWords(double companies)` | The record's one line a month for the fees the world paid on the shares the market book lent a short, in this many companies (LF1c: it was the row's kind, LENDING_FEE). |
| 480 | 44 | `static List<Holding> holdings(Game g)` |  |
| 526 | 7 | `static Formats.Unit worthUnit(Game g)` | The one unit HOLDINGS' WORTH column takes (UX8): what the largest of its rows needs, an issuer's bonds being one row. |
| 535 | 8 | `static Formats.Unit kindsUnit(Game g)` | ...and SINCE IT BEGAN, BY KIND's four money columns': what the largest of them needs. |
| 545 | 4 | `static String bargain(FundLedger.Lot lot)` | "bought 26% below value": a lot whose buys paid FundLedger.BARGAIN or more under what they bought was worth at the step's value (the spec's 5); null otherwise. |
| 551 | 1 | **type** `record KindLine(String name, String putIn, String gotBack, String worth, String income, Pnl gain, String note)` | The lines of SINCE IT BEGAN, BY KIND, and its total. |
| 553 | 17 | `static List<KindLine> kinds(Game g)` |  |
| 572 | 1 | **type** `record Closed(String key, String name, String when, Pnl realized, String income)` | One closed lot: its name, the month it closed and why it closed, what it realized, what it paid. |
| 574 | 10 | `static List<Closed> closed(Game g)` |  |

### search (lines 585-634)

| line | len | member | says |
|---:|---:|---|---|
| 588 | 2 | **type** `record Found(String section, String key, String name, String sub, String tag, String price, String move, St...` | One row of Search: its section, key, name and the line under it, its kind tag, price, move or yield, what the fund holds of it, and its sparkline. |
| 591 | 3 | `static List<Found> found(Game g, String query, String filter)` |  |
| 596 | 38 | `static List<Found> found(Game g, List<FundView.Hit> hits)` | Only the hits on show need their prices, dates and moves put into words. |

### a security (lines 635-789)

| line | len | member | says |
|---:|---:|---|---|
| 638 | 1 | **type** `record Security(String name, String tag, String price, String priceNote, List<String[]> facts)` | A security's head and its eight facts, in words. |
| 640 | 70 | `static Security security(Game g, String key)` |  |
| 712 | 1 | **type** `record PositionLine(String label, String value, String tone, String note)` | The lines of YOUR POSITION: a label, a figure, its colour (null: the head's ink), and a muted line under it (null: none). |
| 714 | 75 | `static List<PositionLine> position(Game g, String key)` |  |

### the ticket (lines 790-924)

| line | len | member | says |
|---:|---:|---|---|
| 793 | 1 | **type** `record Ticket(FundView.Quote quote, List<PositionLine> lines, Press press, String held, double limit)` | What the ticket says: its quote's lines, the press, and the sentence under the button (null: none). |
| 796 | 14 | `static double limitFor(Game g, String key, boolean buy, String kind, int steps)` | The price a unit the ticket would post at for its kind, and 0 for fair value (what the rule asks at; a bond's value is its bid too). |
| 820 | 104 | `static Ticket ticket(Game g, String key, boolean buy, boolean byAmount, double figure, String kind, int steps, boolean review)` | THE TICKET'S WORDS (the spec's 4.4): FundView.quote() on today's book, said line by line - what is offered at the price and what would rest, what stands ahead of it, the price over fair value, no fee, the free cash af... |

### the record (lines 925-1105)

| line | len | member | says |
|---:|---:|---|---|
| 931 | 12 | **type** `record Act(int month, String what, String by, String units, String money, Pnl realized, String key, boolean...` | One line of Activity: its month, what happened, who, the units, the money, what it realized, the lot to open, and lines it holds (a month's rule trades together; a month's write-downs of the bonds of one sector, `down`). |
| 934 | 3 | `Act(int month, String what, String by, String units, String money, Pnl realized, String key, boolean fromLog, List<Act> inside)` _(in FundScreen.Act)_ |  |
| 939 | 3 | `String fold()` _(in FundScreen.Act)_ | What the line is kept and opened under: its month and its words, or the sector a line of write-downs holds (its words are figures). |
| 949 | 5 | `static List<Act> acts(Game g, String group, String key, int months)` | The record's lines, newest first, grouped: a month's rule trades on one side of one market are one line with the lots inside, and so are a month's write-downs of one sector's bonds. |
| 956 | 53 | `static List<Act> acts(Game g, List<FundView.Line> lines, String key)` | The visible part of the record, with the same grouping on every page. |
| 1011 | 14 | `static Act writtenDown(Game g, String sector, List<FundView.Line> down)` | A month's write-downs of one sector's bonds as one line, every figure its lots' sum, the lots inside. |
| 1027 | 69 | `static Act act(Game g, FundView.Line l)` | One line, in words. |
| 1098 | 7 | `static String markAfter(Game g, FundLedger.Activity a)` | A hand trade in shares, after it: the month's last trade is every holding's mark - "your own trade moves the mark" (the spec's 5) - while that month's is still the last. |

### PORTFOLIO - what is it worth, has it made money, and on what? (lines 1106-1597)

| line | len | member | says |
|---:|---:|---|---|
| 1111 | 10 | `static String holdsInfo()` | WHAT IT HOLDS' (i). |
| 1128 | 62 | `void portfolioPage(VBox page)` |  |
| 1192 | 9 | `static VBox mini(String cap, String value, String note, String tone)` | A small figure under the hero's: its caption, the figure, and a line under it. |
| 1203 | 19 | `TimeChart worthChart(Game g)` | The fund's worth and the net put in on City History's big chart, the FUND and BANK decisions as flags. |
| 1224 | 24 | `VBox holdsCard(Game g)` | WHAT IT HOLDS: the four parts as one bar, and the shares against the rule's aim (the Holdings page's until 0.7.39, moved whole). |
| 1260 | 53 | `VBox holdingsCard(Game g)` |  |
| 1315 | 12 | `static HBox headRow(Formats.Unit unit)` | The column heads over the holdings. |
| 1329 | 10 | `static Label cell(String text, double width, boolean right)` | A column head. |
| 1340 | 5 | `static Label groupHead(String text)` |  |
| 1347 | 27 | `static VBox figureCell(String value, String tone, String note, double width)` | A figure in a column, right-aligned, wrapping rather than cut, with a muted line under it (null: none). |
| 1376 | 7 | `String iconOf(String key)` | The icon a holding is drawn with: its sector's, the bank's, a bond's paper, the safe for the preferred. |
| 1385 | 6 | `static String colourOf(String key)` | ...and its colour. |
| 1393 | 56 | `HBox holdingRow(Game g, Holding hd, boolean indented)` | One holding as a row: a click opens its security. |
| 1451 | 10 | `static void pop(Label l)` | A label grown a little and back, once, as a month lands on it. |
| 1466 | 22 | `HBox issuerRow(Game g, String issuer, int bonds, double worth, boolean shown, Runnable toggle)` | An issuer's bonds folded into one row: "▸ Automotive · 8 bonds", its worth. |
| 1496 | 50 | `VBox kindsCard(Game g)` |  |
| 1547 | 34 | `VBox closedCard(Game g)` |  |
| 1582 | 15 | `HBox closedRow(Closed c)` |  |

### SEARCH - what can the fund buy, and what is it doing? (lines 1598-1754)

| line | len | member | says |
|---:|---:|---|---|
| 1612 | 38 | `void searchPage(VBox page)` |  |
| 1652 | 41 | `void fillResults(Game g, VBox results)` | The results, refilled in place as the box is typed in (a redraw would lose the next key). |
| 1694 | 47 | `HBox foundRow(Game g, Found f)` |  |
| 1742 | 6 | `static Region spacer(double w)` |  |
| 1750 | 4 | `static List<Integer> months(Game g, int n)` | The last `n` months of the history's axis, for a sparkline of n points. |

### A SECURITY - what is it, what has it done, and what do we have in it? (lines 1755-2063)

| line | len | member | says |
|---:|---:|---|---|
| 1759 | 64 | `void securityPage(VBox page)` |  |
| 1825 | 11 | `static String windowMove(double[] series, List<Integer> axis, ChartModel window)` | The move over a chart's window, in ink: "▲ 4.3% over 10Y". |
| 1838 | 21 | `TimeChart priceChart(Game g, int c)` | A company's price a share today, its fair value, and the fund's average cost, on City History's chart. |
| 1861 | 23 | `VBox cashFlowCard(Game g, CorporateBond b)` | A bond's chart is what it still pays (the spec's D9): a column a calendar year, its coupons and its face, the fund's part solid. |
| 1886 | 35 | `GridPane factsGrid(Game g, String key, List<String[]> facts)` | KEY STATS: eight tiles, four across; the market book against the cap as a bullet bar. |
| 1923 | 38 | `Node bookCard(Game g, String key)` | THE BOOK: today's depth, asks over bids, a row a price level, each with what rests there. |
| 1962 | 28 | `Node depthRow(Game g, OrderBook.Level l, boolean bid, double most, boolean bond)` |  |
| 1992 | 14 | `VBox recordCard(Game g, String key)` | This security's own record: its newest SECURITY_ROWS lines. |
| 2008 | 20 | `VBox positionCard(Game g, String key)` | YOUR POSITION. |
| 2036 | 16 | `static HBox narrowLine(String label, String value, String tone)` | A line in the security page's right column, 412 at the 1,389 window: its words at the left and its figure at the right, both wrapping rather than cut - FinancesScreen.cardLine()'s figure is never cut, and a long quote... |
| 2054 | 9 | `VBox stakeCard(Game g)` | The city's stake in its bank as a ring, with a door to the Bank tab's owners (the rescue book's card's, here too). |

### the ticket (lines 2064-2325)

| line | len | member | says |
|---:|---:|---|---|
| 2067 | 9 | `void resetTicket(String key)` | A new security's ticket: buy, by amount, nothing chosen, at fair value. |
| 2092 | 95 | `VBox ticketCard(Game g, String key)` |  |
| 2189 | 20 | `Node priceChips(Game g, String key, boolean bond)` | The price chips: fair value (the rule's ask; a bond's value, the rule's), the best bid, the best ask, the last trade, and a step of 1% of fair either way. |
| 2211 | 13 | `static Map<String, String> priceChoices(Game g, String key)` | The price chips' words and the kind each picks: fair value (the rule's ask; a bond's value, the rule's price both ways) first, then the best bid, the best ask and the last trade where the book has them. |
| 2226 | 7 | `static String[] ticketFigure(Game g, Ticket t, boolean bond, boolean byAmount, double amount)` | The ticket's figure in words, and the other unit it comes to: "D$1.0M" and "≈ 9.87 shares". |
| 2235 | 15 | `void press(Game g, String key, Ticket t)` | The action button's press: review, then place. |
| 2252 | 13 | `static void place(Game g, String key, boolean buy, Ticket t)` | Places the ticket's order through Game's own calls - what the reviewed press does (the probe's path too): a buy of the quote's money, a sale of its units, at the ticket's price (0 is fair value). |
| 2267 | 27 | `VBox waitingFor(Game g, String key)` | The player's orders for one security - or all, with `key` null: waiting for the step, each with Cancel, and on the book, filled so far. |
| 2295 | 5 | `static Label captionLine(String text)` |  |
| 2301 | 9 | `HBox orderRow(String words, String act, Runnable go)` |  |
| 2312 | 13 | `static String orderWords(Game g, TreasuryFund.HandOrder o, boolean posted)` | An order of the player's, in words: "Buy D$4.0M of Construction at fair value", or posted, "...: 0 of 39.47 filled". |

### ACTIVITY - what has the fund done, and what was done to it? (lines 2326-2440)

| line | len | member | says |
|---:|---:|---|---|
| 2333 | 49 | `void activityPage(VBox page)` |  |
| 2384 | 24 | `VBox activityRows(Game g, List<Act> rows)` | The months on show, the grouped lines (the rule's trades, a sector's write-downs) opening to their lots. |
| 2410 | 30 | `HBox actRow(Game g, Act a, boolean dated, String extra)` | One line of the record: what, by whom, units, money, realized, and "›" to its security; a grouped line opens. |

### RULES & CASH - how does it run, and how do I move money? (lines 2441-2517)

| line | len | member | says |
|---:|---:|---|---|
| 2449 | 22 | `void rulesPage(VBox page)` |  |
| 2473 | 6 | `static String dialInfo()` | The dial's (i). |
| 2481 | 36 | `VBox dialCard(Game g)` | THE DIAL: its share of the year's surplus, the steps, and what it reads against. |

### THE WITHDRAWAL (0.7.48, C2) (lines 2518-2779)

| line | len | member | says |
|---:|---:|---|---|
| 2524 | 13 | `static String withdrawalInfo()` | The withdrawal's (i). |
| 2551 | 12 | `static String withdrawalWords(double rate)` | The withdrawal's status line (pure: the probe reads it): nothing at 0, Norway's rule at the default, and otherwise the year it makes - twelve times the rate, the rule's own arithmetic - and how soon, earning nothing, ... |
| 2565 | 3 | `static String withdrawalShare(double rate)` | The withdrawal in a few words, as the page's head reads it: "0.25% of its worth a month". |
| 2577 | 14 | `static java.util.function.DoubleFunction<List<Pieces.Effect>> withdrawalEffects(Game g)` | What the withdrawal would do at any value of its thumb (pure: the probe reads them), each PolicyPreview.fundWithdrawalAt() against the dial in force: next month's to the treasury, what its cash pays of it, the rest - ... |
| 2593 | 13 | `VBox withdrawalCard(Game g)` | THE WITHDRAWAL (0.7.48, C2): the dial on a Levers card, as the fare's on Infrastructure - its reading, its status, the ladder, what it would do, and its Apply once staged. |
| 2608 | 10 | `static String transferInfo(TreasuryFund fund)` | The transfer's (i): the withdrawal dial in force, read. |
| 2620 | 42 | `VBox transferCard(Game g)` | TO THE TREASURY: last month's, paid and not, this year's, next month's, and what came in. |
| 2669 | 15 | `VBox rescueBookCard(Game g)` | THE RESCUE BOOK: the city's stake in its bank as a ring, the book's lines, and the preferred's terms (0.7.39). |
| 2686 | 15 | `static List<String> rescueTerms(Game g)` | The preferred's terms and its warrants', a line each (0.7.39). |
| 2703 | 32 | `VBox moveCard(Game g)` | PAY IN, DRAW OUT: the amount and its steps (FinancesScreen.fundAsk), and the two moves. |
| 2737 | 5 | `static Press payInPress(Game g, double ask)` | PAY IN's press: choose, nothing in the treasury, or what it would move. |
| 2744 | 5 | `static Press drawOutPress(Game g, double ask)` | DRAW OUT's press: only the fund's free cash - not what the player's buys hold - can be drawn. |
| 2751 | 12 | `static String capRule()` | THE RULE's sentence on the cap. |
| 2765 | 14 | `VBox ruleCard(Game g)` | THE RULE: the shares against the aim, the cap in words, and the treasury's rescue setting. |

