# FundScreen.java - 2,788 lines · 116 methods · 27 constants · interface

`ham/citybuildersim/ui/FundScreen.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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

**Uses:** [Kept](Kept.md) (241), [Palette](Palette.md) (204), [FundView](FundView.md) (131), [TreasuryFund](TreasuryFund.md) (68), [Game](Game.md) (67), [FundLedger](FundLedger.md) (62), [TimeChart](TimeChart.md) (22), [Equity](Equity.md) (19), [PanelPieces](PanelPieces.md) (19), [Formats](Formats.md) (18), [ChartModel](ChartModel.md) (16), [Icons](Icons.md) (15), [Money](Money.md) (12), [OrderBook](OrderBook.md) (12), [FinancesScreen](FinancesScreen.md) (8), [CityCalendar](CityCalendar.md) (8), [CorporateBond](CorporateBond.md) (7), [HistoryScreen](HistoryScreen.md) (7), [Pieces](Pieces.md) (7), [HistorySave](HistorySave.md) (5), [FinanceSheets](FinanceSheets.md) (5), [Settings](Settings.md) (5), [Bank](Bank.md) (4), [SheetTable](SheetTable.md) (4), [PolicyPreview](PolicyPreview.md) (4), [MagnitudeSteps](MagnitudeSteps.md) (3), [UserInterface](UserInterface.md) (2), [SectorScreen](SectorScreen.md) (2), [DecisionLog](DecisionLog.md) (2), [Levers](Levers.md) (2)... and 6 more

**Used by (8):** [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [SectorScreen](SectorScreen.md), [SheetTable](SheetTable.md)

## Sections

| line | section |
|---:|---|
| 84 | THE PAGES |
| 124 | · what is kept across the clock's redraws: the page, the box, the ticket |
| 250 | WORDS - every figure and sentence the pages compose, worked out |
| 344 | · the hero |
| 418 | · the holdings |
| 570 | · search |
| 620 | · a security |
| 774 | · the ticket |
| 909 | · the record |
| 1090 | PORTFOLIO - what is it worth, has it made money, and on what? |
| 1128 | · · the hero: its worth, its return, what made it; the chart |
| 1176 | · · every holding |
| 1179 | · · what it holds, and the rule's aim (the old Holdings page's, whole) |
| 1182 | · · since it began, by kind; closed |
| 1536 | SEARCH - what can the fund buy, and what is it doing? |
| 1713 | A SECURITY - what is it, what has it done, and what do we have in it? |
| 1724 | · · the left: its head, its chart, its facts, its book, its record |
| 1768 | · · the right: your position, and the ticket |
| 2039 | · the ticket |
| 2073 | · · buy or sell; by amount or by quantity |
| 2092 | · · the figure and its steps |
| 2133 | · · the price |
| 2136 | · · the quote |
| 2144 | · · the action |
| 2157 | · · this security's orders: waiting, and on the book |
| 2301 | ACTIVITY - what has the fund done, and what was done to it? |
| 2440 | RULES & CASH - how does it run, and how do I move money? |
| 2527 | · THE WITHDRAWAL (0.7.48, C2) |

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
| 165 | `FundScreen.FAIR` | `"fair", BID = "bid", ASK = "ask", LAST = "last", OWN = "own"` | The ticket's prices. |
| 432 | `FundScreen.SHARES` | `"COMPANY SHARES", RESCUE = "THE RESCUE BOOK", BONDS = "BONDS"` | The holdings' groups, in the page's order. |
| 439 | `FundScreen.INCOME_KINDS` | `"dividends, coupons and lending fees"` | What the fund's income is made of, in words (LF1c): a share lot's income holds the lending fees the world pays for the shares the market book lent a short (FundLedger.lendingFee()) beside its dividends, and a bond's i... |
| 1107 | `FundScreen.HERO_INFO` | `"Everything the fund holds at the marks every other holder uses, and its cash...` | THE CITY'S FUND's (i). |
| 1203 | `FundScreen.LARGEST` | `6` | How many of its largest holdings the panel names. |
| 1334 | `FundScreen.HOLDINGS_INFO` | `"Every lot the fund holds, at its mark, with what it cost by the average-cost...` | HOLDINGS' (i). |
| 1424 | `FundScreen.POP_MILLIS` | `220` | How long a payment's pop takes each way. |
| 1427 | `FundScreen.KINDS_INFO` | `"Each kind of holding since the fund began: what the city put into it(bought ...` | SINCE IT BEGAN, BY KIND's (i). |
| 1541 | `FundScreen.FILTERS` | `{ "All", "Shares", "Bonds", "Held" }` | Search's chips. |
| 1544 | `FundScreen.SEARCH_INFO` | `"Every company listed on the exchange, every business's bond still outstandin...` | Search's (i): the spec's D1. |
| 2053 | `FundScreen.TICKET_INFO` | `"An order goes on the book at the next month's step, after every other partic...` | THE ORDER TICKET's (i). |
| 2306 | `FundScreen.GROUPS` | `{ "All", FundView.TRADES, FundView.INCOME, FundView.MONEY, FundView.EVENTS }` | Activity's chips: every row, or one group of them (FundView.groupOf()). |
| 2362 | `FundScreen.LATEST` | `10` | How many of the record's newest lines the panel names. |
| 2530 | `FundScreen.WITHDRAWAL_LADDER` | `520` | The withdrawal's ladder: the card runs the page's width, the dial at the left and what it would do beside it. |
| 2548 | `FundScreen.WITHDRAWAL_CAVEAT` | `"next month's on the fund as it stands - its prices and what the book takes w...` | The withdrawal's caveat, under what it would do. |
| 2550 | `FundScreen.WITHDRAWAL_CAVEAT_INFO` | `"Next month's withdrawal is struck on what the fund is worth at the top of " ...` | ...and the sentence behind it, its (i). |
| 2673 | `FundScreen.RESCUE_BOOK_INFO` | `"What the city holds from rescuing its bank: the shares it took when it " + "...` | The rescue book's (i). |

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
| 144 | `final Set<String> worthHidden` | ...the fund's: what was put in less what was taken out is off its chart until asked for, so the axis is the worth's own (UX11). |
| 147 | `TextField box` | The search box, and whether the player was typing in it when the month redrew the page. |
| 156 | `String ticketKey` | THE TICKET, kept on the screen: which security it is for, buy or sell, by amount or by quantity, the figure, the price (FAIR, BID, ASK, LAST, or OWN - fair value moved by `steps` per cent), and whether it is at its re... |
| 157 | `boolean buy` |  |
| 158 | `boolean byAmount` |  |
| 159 | `double amount` |  |
| 160 | `String priceKind` |  |
| 161 | `int steps` |  |
| 162 | `boolean review` |  |
| 175 | `boolean here` | A MONTH LANDING (the spec's 5): whether the tab was showing before this draw (FinancesScreen sets it), the page and the month last drawn, and the worth the hero said then. |
| 176 | `private String drawnPage` |  |
| 177 | `private int drawnMonth` |  |
| 178 | `private double shownWorth` |  |
| 179 | `private boolean landed` |  |
| 182 | `String holdingAsked` | The words HOLDINGS' own box was asked for (UX11). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 2716 | **type** `final class FundScreen` | The city's fund on the Finances tab, as a brokerage (0.7.39): its Portfolio - what it is worth, what it has made and on what, every holding with its average cost and P&L - a Search of the shares and bonds it can buy, ... |
| 79 | 4 | `FundScreen(UserInterface ui, FinancesScreen fin)` |  |

### THE PAGES (lines 84-123)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 5 | `static String pageFor(String page)` | An older door's page by its new name: Holdings is Portfolio, By hand is Search (Government's doors still say Holdings). |

### what is kept across the clock's redraws: the page, the box, the ticket (lines 124-249)

| line | len | member | says |
|---:|---:|---|---|
| 185 | 4 | `private void fold(String key)` | A fold's press: open, or shut again. |
| 191 | 19 | `void leaveCity()` | Another city opened (FinancesScreen.leaveCity()): no security open and no ticket - a lot's key names another lot there - no month drawn, and the charts back on their range. |
| 212 | 15 | `void draw(VBox page, String name)` | Draws one of the fund's pages - or the security open - into `page`. |
| 229 | 9 | `void openSecurity(String key)` | Opens a security's page from the page drawn now. |
| 240 | 4 | `void back()` | Back to the page the security was opened from. |
| 246 | 1 | `void go(String page)` | A page of the fund, from a door. |
| 248 | 1 | `private void redraw()` |  |

### WORDS - every figure and sentence the pages compose, worked out (lines 250-343)

| line | len | member | says |
|---:|---:|---|---|
| 256 | 1 | `static String sym(Game g)` | The city's sign. |
| 259 | 1 | `static String d(Game g, double thousands)` | Local money: "$2.4M", "−$725k". |
| 262 | 3 | `static String signed(Game g, double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 267 | 4 | `static String price(Game g, boolean bond, double p)` | A price a unit: a share's money ("$101,771", "$0.942"), or a bond's per 100 ("102.80 per 100"). |
| 273 | 8 | `static String shares(double n)` | Shares: two places from one ("553.73"), four under it ("0.0076"), and none at all as "0". |
| 283 | 3 | `static String units(Game g, boolean bond, double n)` | Units of a holding: shares, or face in money. |
| 288 | 3 | `static String pct1(double share)` | A share as a percentage, to one place, with a true minus. |
| 293 | 8 | `static String nth(double share)` | A unit share as "a tenth" or "a 24th": the dial the sentence names (the fund's sale of the excess, its idle cash's transfer), not a copy of it. |
| 303 | 4 | `static String signedPct(double share)` | ...signed: "+14.4%". |
| 309 | 1 | `static String move(double share)` | A move in ink with its arrow: "▲ +4.3%", or "unchanged" when it rounds to none - never a verdict's colour. |
| 312 | 6 | `static String move(double share, int months)` | An observed move over its actual span; the common formatter chooses its readable unit. |
| 320 | 6 | `static String left(int now, int maturity)` | The time a bond has left: "3y 5m left", "5 months left", "a month left", "falls due this month". |
| 328 | 1 | `static String month(int m)` | A month as the pages date things: "Apr 2197". |
| 331 | 12 | `static String securityName(Game g, String key)` | A security's name by its key: the company's, "the rescue book", or the bond's. |

### the hero (lines 344-417)

| line | len | member | says |
|---:|---:|---|---|
| 352 | 3 | **type** `record Hero(String value, String ret, String retTone, String since, String sinceInfo, String cash, String c...` | The Portfolio's hero, in words: the fund's worth; its return over the chart's window ("▲ +D$X (+Y%) over 10Y", or since when it was recorded) in P&L's colour; since it began, exactly; and its three small figures - cas... |
| 356 | 50 | `static Hero hero(Game g, ChartModel window)` |  |
| 408 | 3 | `static boolean wholeRange(ChartModel window)` | Whether a window shows the whole of a named range ("over 10Y"): picked by its chip, not moved since, not "All", and the history at least that long - else the window says its months. |
| 413 | 4 | `static String rangeName(int range)` | A range's name: "1Y", "10Y", "All". |

### the holdings (lines 418-569)

| line | len | member | says |
|---:|---:|---|---|
| 427 | 3 | **type** `record Holding(String group, String key, String name, String sub, int company, int bondId, String issuer, S...` | One row of HOLDINGS: its group, the lot's key, its name and the line under it, the units, the price and its staleness, the worth, the average cost and whether it was counted at market value, the unrealized P&L, and th... |
| 442 | 5 | `static String incomeNote(double transferLastMonth, double incomeLastMonth)` | The note under INCOME LAST MONTH: how much of the transfer the income covered when there was both, else what the income is made of. |
| 449 | 4 | `static String incomeLabel(String kind)` | The label of a lot's income on its page, by its kind: coupons for a bond; dividends and the lending fees for the market book's shares, which the fee is credited to; dividends for the rescue book's, the preferred's and... |
| 455 | 3 | `static String writtenOffWords(String name, boolean bond)` | The record's line for a security written off with what it was: a bond's face is gone, a company's shares go with the company (LF1c: it said "its face gone" of both). |
| 460 | 4 | `static String lendingFeeWords(double companies)` | The record's one line a month for the fees the world paid on the shares the market book lent a short, in this many companies (LF1c: it was the row's kind, LENDING_FEE). |
| 465 | 44 | `static List<Holding> holdings(Game g)` |  |
| 511 | 7 | `static Formats.Unit worthUnit(Game g)` | The one unit HOLDINGS' WORTH column takes (UX8): what the largest of its rows needs, an issuer's bonds being one row. |
| 520 | 8 | `static Formats.Unit kindsUnit(Game g)` | ...and SINCE IT BEGAN, BY KIND's four money columns': what the largest of them needs. |
| 530 | 4 | `static String bargain(FundLedger.Lot lot)` | "bought 26% below value": a lot whose buys paid FundLedger.BARGAIN or more under what they bought was worth at the step's value (the spec's 5); null otherwise. |
| 536 | 1 | **type** `record KindLine(String name, String putIn, String gotBack, String worth, String income, Pnl gain, String note)` | The lines of SINCE IT BEGAN, BY KIND, and its total. |
| 538 | 17 | `static List<KindLine> kinds(Game g)` |  |
| 557 | 1 | **type** `record Closed(String key, String name, String when, Pnl realized, String income)` | One closed lot: its name, the month it closed and why it closed, what it realized, what it paid. |
| 559 | 10 | `static List<Closed> closed(Game g)` |  |

### search (lines 570-619)

| line | len | member | says |
|---:|---:|---|---|
| 573 | 2 | **type** `record Found(String section, String key, String name, String sub, String tag, String price, String move, St...` | One row of Search: its section, key, name and the line under it, its kind tag, price, move or yield, what the fund holds of it, and its sparkline. |
| 576 | 3 | `static List<Found> found(Game g, String query, String filter)` |  |
| 581 | 38 | `static List<Found> found(Game g, List<FundView.Hit> hits)` | Only the hits on show need their prices, dates and moves put into words. |

### a security (lines 620-773)

| line | len | member | says |
|---:|---:|---|---|
| 623 | 1 | **type** `record Security(String name, String tag, String price, double raw, String priceNote, List<String[]> facts)` | A security's head and its eight facts, in words. |
| 625 | 69 | `static Security security(Game g, String key)` |  |
| 696 | 1 | **type** `record PositionLine(String label, String value, String tone, String note)` | The lines of YOUR POSITION: a label, a figure, its colour (null: the head's ink), and a muted line under it (null: none). |
| 698 | 75 | `static List<PositionLine> position(Game g, String key)` |  |

### the ticket (lines 774-908)

| line | len | member | says |
|---:|---:|---|---|
| 777 | 1 | **type** `record Ticket(FundView.Quote quote, List<PositionLine> lines, Press press, String held, double limit)` | What the ticket says: its quote's lines, the press, and the sentence under the button (null: none). |
| 780 | 14 | `static double limitFor(Game g, String key, boolean buy, String kind, int steps)` | The price a unit the ticket would post at for its kind, and 0 for fair value (what the rule asks at; a bond's value is its bid too). |
| 804 | 104 | `static Ticket ticket(Game g, String key, boolean buy, boolean byAmount, double figure, String kind, int steps, boolean review)` | THE TICKET'S WORDS (the spec's 4.4): FundView.quote() on today's book, said line by line - what is offered at the price and what would rest, what stands ahead of it, the price over fair value, no fee, the free cash af... |

### the record (lines 909-1089)

| line | len | member | says |
|---:|---:|---|---|
| 915 | 12 | **type** `record Act(int month, String what, String by, String units, String money, Pnl realized, double made, String...` | One line of Activity: its month, what happened, who, the units, the money, what it realized, the lot to open, and lines it holds (a month's rule trades together; a month's write-downs of the bonds of one sector, `down`). |
| 918 | 3 | `Act(int month, String what, String by, String units, String money, Pnl realized, double made, String key, boolean fromLog, List...` _(in FundScreen.Act)_ |  |
| 923 | 3 | `String fold()` _(in FundScreen.Act)_ | What the line is kept and opened under: its month and its words, or the sector a line of write-downs holds (its words are figures). |
| 933 | 5 | `static List<Act> acts(Game g, String group, String key, int months)` | The record's lines, newest first, grouped: a month's rule trades on one side of one market are one line with the lots inside, and so are a month's write-downs of one sector's bonds. |
| 940 | 53 | `static List<Act> acts(Game g, List<FundView.Line> lines, String key)` | The visible part of the record, with the same grouping on every page. |
| 995 | 14 | `static Act writtenDown(Game g, String sector, List<FundView.Line> down)` | A month's write-downs of one sector's bonds as one line, every figure its lots' sum, the lots inside. |
| 1011 | 69 | `static Act act(Game g, FundView.Line l)` | One line, in words. |
| 1082 | 7 | `static String markAfter(Game g, FundLedger.Activity a)` | A hand trade in shares, after it: the month's last trade is every holding's mark - "your own trade moves the mark" (the spec's 5) - while that month's is still the last. |

### PORTFOLIO - what is it worth, has it made money, and on what? (lines 1090-1535)

| line | len | member | says |
|---:|---:|---|---|
| 1095 | 10 | `static String holdsInfo()` | WHAT IT HOLDS' (i). |
| 1112 | 75 | `void portfolioPage(VBox page)` |  |
| 1192 | 9 | `private VBox walkLines(Game g, FundView.RangeWalk w)` | What the window's return is, in figures (UX11): worth at its start, what was put in and taken out since, what it made, worth at its end. |
| 1206 | 23 | `VBox partsCard(Game g)` | WHAT IT HOLDS in the panel: its parts as one bar and a line each, adding up to its worth. |
| 1231 | 16 | `VBox largestCard(Game g)` | THE LARGEST HOLDINGS in the panel, and the way to every one of them. |
| 1249 | 22 | `private HBox largeRow(Holding hd)` | A holding in the panel: its name and what it is, what it is worth and what it has made. |
| 1273 | 9 | `private HBox pressed(HBox row, Runnable go)` | A row of the panel that opens something: its look under the pointer, and its press. |
| 1284 | 22 | `TimeChart worthChart(Game g)` | The fund's worth and the net put in on City History's big chart, the FUND and BANK decisions as flags. |
| 1308 | 24 | `VBox holdsCard(Game g)` | WHAT IT HOLDS: the four parts as one bar, and the shares against the rule's aim (the Holdings page's until 0.7.39, moved whole). |
| 1341 | 17 | `VBox holdingsCard(Game g)` |  |
| 1359 | 5 | `static Label groupHead(String text)` |  |
| 1366 | 27 | `static VBox figureCell(String value, String tone, String note, double width)` | A figure in a column, right-aligned, wrapping rather than cut, with a muted line under it (null: none). |
| 1395 | 7 | `String iconOf(String key)` | The icon a holding is drawn with: its sector's, the bank's, a bond's paper, the safe for the preferred. |
| 1404 | 6 | `static String colourOf(String key)` | ...and its colour. |
| 1412 | 10 | `static void pop(Label l)` | A label grown a little and back, once, as a month lands on it. |
| 1433 | 51 | `VBox kindsCard(Game g)` |  |
| 1485 | 34 | `VBox closedCard(Game g)` |  |
| 1520 | 15 | `HBox closedRow(Closed c)` |  |

### SEARCH - what can the fund buy, and what is it doing? (lines 1536-1712)

| line | len | member | says |
|---:|---:|---|---|
| 1550 | 39 | `void searchPage(VBox page)` |  |
| 1591 | 41 | `void fillResults(Game g, VBox results)` | The results, refilled in place as the box is typed in (a redraw would lose the next key). |
| 1633 | 48 | `HBox foundRow(Game g, Found f)` |  |
| 1683 | 16 | `private HBox narrowFound(Found f, VBox named)` | A result in the panel: what it is, its price and its move, and what the fund holds of it under its name. |
| 1700 | 6 | `static Region spacer(double w)` |  |
| 1708 | 4 | `static List<Integer> months(Game g, int n)` | The last `n` months of the history's axis, for a sparkline of n points. |

### A SECURITY - what is it, what has it done, and what do we have in it? (lines 1713-2038)

| line | len | member | says |
|---:|---:|---|---|
| 1717 | 78 | `void securityPage(VBox page)` |  |
| 1797 | 11 | `static String windowMove(double[] series, List<Integer> axis, ChartModel window)` | The move over a chart's window, in ink: "▲ 4.3% over 10Y". |
| 1810 | 24 | `TimeChart priceChart(Game g, int c)` | A company's price a share today, its fair value, and the fund's average cost, on City History's chart. |
| 1836 | 23 | `VBox cashFlowCard(Game g, CorporateBond b)` | A bond's chart is what it still pays (the spec's D9): a column a calendar year, its coupons and its face, the fund's part solid. |
| 1861 | 35 | `GridPane factsGrid(Game g, String key, List<String[]> facts)` | KEY STATS: eight tiles, four across; the market book against the cap as a bullet bar. |
| 1898 | 38 | `Node bookCard(Game g, String key)` | THE BOOK: today's depth, asks over bids, a row a price level, each with what rests there. |
| 1937 | 28 | `Node depthRow(Game g, OrderBook.Level l, boolean bid, double most, boolean bond)` |  |
| 1967 | 14 | `VBox recordCard(Game g, String key)` | This security's own record: its newest SECURITY_ROWS lines. |
| 1983 | 20 | `VBox positionCard(Game g, String key)` | YOUR POSITION. |
| 2011 | 16 | `static HBox narrowLine(String label, String value, String tone)` | A line in the security page's right column, 412 at the 1,389 window: its words at the left and its figure at the right, both wrapping rather than cut - FinancesScreen.cardLine()'s figure is never cut, and a long quote... |
| 2029 | 9 | `VBox stakeCard(Game g)` | The city's stake in its bank as a ring, with a door to the Bank tab's owners (the rescue book's card's, here too). |

### the ticket (lines 2039-2300)

| line | len | member | says |
|---:|---:|---|---|
| 2042 | 9 | `void resetTicket(String key)` | A new security's ticket: buy, by amount, nothing chosen, at fair value. |
| 2067 | 95 | `VBox ticketCard(Game g, String key)` |  |
| 2164 | 20 | `Node priceChips(Game g, String key, boolean bond)` | The price chips: fair value (the rule's ask; a bond's value, the rule's), the best bid, the best ask, the last trade, and a step of 1% of fair either way. |
| 2186 | 13 | `static Map<String, String> priceChoices(Game g, String key)` | The price chips' words and the kind each picks: fair value (the rule's ask; a bond's value, the rule's price both ways) first, then the best bid, the best ask and the last trade where the book has them. |
| 2201 | 7 | `static String[] ticketFigure(Game g, Ticket t, boolean bond, boolean byAmount, double amount)` | The ticket's figure in words, and the other unit it comes to: "D$1.0M" and "≈ 9.87 shares". |
| 2210 | 15 | `void press(Game g, String key, Ticket t)` | The action button's press: review, then place. |
| 2227 | 13 | `static void place(Game g, String key, boolean buy, Ticket t)` | Places the ticket's order through Game's own calls - what the reviewed press does (the probe's path too): a buy of the quote's money, a sale of its units, at the ticket's price (0 is fair value). |
| 2242 | 27 | `VBox waitingFor(Game g, String key)` | The player's orders for one security - or all, with `key` null: waiting for the step, each with Cancel, and on the book, filled so far. |
| 2270 | 5 | `static Label captionLine(String text)` |  |
| 2276 | 9 | `HBox orderRow(String words, String act, Runnable go)` |  |
| 2287 | 13 | `static String orderWords(Game g, TreasuryFund.HandOrder o, boolean posted)` | An order of the player's, in words: "Buy D$4.0M of Construction at fair value", or posted, "...: 0 of 39.47 filled". |

### ACTIVITY - what has the fund done, and what was done to it? (lines 2301-2439)

| line | len | member | says |
|---:|---:|---|---|
| 2308 | 52 | `void activityPage(VBox page)` |  |
| 2365 | 19 | `VBox latestCard(Game g, List<Act> acts, FundView.ActivityTotals totals, int years)` | The newest lines of the record in the panel, under their months, what they realized in all, and the way to the rest. |
| 2386 | 21 | `private HBox narrowAct(Act a)` | A line of the record in the panel: what was done, and its money and what it realized under each other. |
| 2409 | 30 | `HBox actRow(Game g, Act a, boolean dated, String extra)` | One line of the record: what, by whom, units, money, realized, and "›" to its security; a grouped line opens. |

### RULES & CASH - how does it run, and how do I move money? (lines 2440-2526)

| line | len | member | says |
|---:|---:|---|---|
| 2448 | 32 | `void rulesPage(VBox page)` |  |
| 2482 | 6 | `static String dialInfo()` | The yearly share's (i). |
| 2490 | 36 | `VBox dialCard(Game g)` | THE YEARLY SHARE: its share of the year's surplus, the steps, and what it reads against. |

### THE WITHDRAWAL (0.7.48, C2) (lines 2527-2788)

| line | len | member | says |
|---:|---:|---|---|
| 2533 | 13 | `static String withdrawalInfo()` | The withdrawal's (i). |
| 2560 | 12 | `static String withdrawalWords(double rate)` | The withdrawal's status line (pure: the probe reads it): nothing at 0, Norway's rule at the default, and otherwise the year it makes - twelve times the rate, the rule's own arithmetic - and how soon, earning nothing, ... |
| 2574 | 3 | `static String withdrawalShare(double rate)` | The withdrawal in a few words, as the page's head reads it: "0.25% of its worth a month". |
| 2586 | 14 | `static java.util.function.DoubleFunction<List<Pieces.Effect>> withdrawalEffects(Game g)` | What the withdrawal would do at any value of its thumb (pure: the probe reads them), each PolicyPreview.fundWithdrawalAt() against the dial in force: next month's to the treasury, what its cash pays of it, the rest - ... |
| 2602 | 13 | `VBox withdrawalCard(Game g)` | THE WITHDRAWAL (0.7.48, C2): the dial on a Levers card, as the fare's on Infrastructure - its reading, its status, the ladder, what it would do, and its Apply once staged. |
| 2617 | 10 | `static String transferInfo(TreasuryFund fund)` | The transfer's (i): the withdrawal dial in force, read. |
| 2629 | 42 | `VBox transferCard(Game g)` | TO THE TREASURY: last month's, paid and not, this year's, next month's, and what came in. |
| 2678 | 15 | `VBox rescueBookCard(Game g)` | THE RESCUE BOOK: the city's stake in its bank as a ring, the book's lines, and the preferred's terms (0.7.39). |
| 2695 | 15 | `static List<String> rescueTerms(Game g)` | The preferred's terms and its warrants', a line each (0.7.39). |
| 2712 | 32 | `VBox moveCard(Game g)` | PAY IN, DRAW OUT: the amount and its steps (FinancesScreen.fundAsk), and the two moves. |
| 2746 | 5 | `static Press payInPress(Game g, double ask)` | PAY IN's press: choose, nothing in the treasury, or what it would move. |
| 2753 | 5 | `static Press drawOutPress(Game g, double ask)` | DRAW OUT's press: only the fund's free cash - not what the player's buys hold - can be drawn. |
| 2760 | 12 | `static String capRule()` | THE RULE's sentence on the cap. |
| 2774 | 14 | `VBox ruleCard(Game g)` | THE RULE: the shares against the aim, the cap in words, and the treasury's rescue setting. |

