# FundView.java - 1,018 lines · 46 methods · 8 constants · model

`ham/citybuildersim/FundView.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The city's fund as the screens read it (0.7.39): every holding with its average cost and P&L, what the fund has made since it began and by kind, its return over a chart's window, the market to search, a hand order's quote on today's book, and its record - pure, and the screens' only door to the fund's cost basis.
> 
> WHY. Jerus, the morning after 0.7.38: "when you click buy manually i want it
> to be like wealthsimple trade type kinda like a brokerage, where you can
> search the shares and bonds and see and all, and also the city fund should
> show pnl and acb and all that". The Fund page showed what the fund held at
> its marks and nothing of what it had cost; a hand order was a chip and a
> button at fair value, with nothing to say what it would meet on the book.
> The project's spec-fund-0739.md, sections 3.4 and 4.
> 
> EVERY FIGURE IS THE MODEL'S. A holding's units are the register's and the
> bonds' (Equity, CorporateBond.city()), its price the city's mark - the
> exchange's last trade, or fair value before one or once it is a year old
> (Exchange.cityMark(), 0.7.48) - or the bond market's valuation
> (BondMarket.modelPrice()), its cost FundLedger's (or TreasuryFund's for the
> rescue book), its income the ledger's and the counters'. The fund's gain
> since it began, and by kind, is the counters' alone - exact on any save,
> whatever the ledger knows. Nothing here writes anything: BuildCard's shape,
> so a probe reads every figure a page draws.

**Uses:** [FundLedger](FundLedger.md) (55), [Game](Game.md) (21), [Equity](Equity.md) (21), [HistorySave](HistorySave.md) (14), [LoanPackage](LoanPackage.md) (12), [Exchange](Exchange.md) (11), [TreasuryFund](TreasuryFund.md) (11), [BondMarket](BondMarket.md) (10), [OrderBook](OrderBook.md) (10), [ChartModel](ChartModel.md) (9), [CorporateBond](CorporateBond.md) (7), [DecisionLog](DecisionLog.md) (7), [CityCalendar](CityCalendar.md) (4), [Bank](Bank.md) (3), [PriceLevel](PriceLevel.md) (2)

**Used by (15):** [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [LongPlaytest](LongPlaytest.md), [PackageCheck](PackageCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [ShortSellingCheck](ShortSellingCheck.md)

## Sections

| line | section |
|---:|---|
| 33 | the dials |
| 53 | a position |
| 192 | · the bank's loans for sale, and the player's hand on them (LP4) |
| 281 | the fund |
| 339 | the return over a window |
| 413 | a security's history |
| 486 | search |
| 683 | the quote |
| 896 | the record |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `FundView.STALE_MONTHS` | `3` | A share's quote that is its last trade (Exchange.quoteIsLastTrade(): no bid or ask rests that sets or bounds it, EM2), older than this many months, is called stale on every page that shows it (the spec's B3: a price i... |
| 39 | `FundView.MIN_RECORDED_PRICE` | `.01 * PriceLevel.FACTOR` | The least a price per founding share, as the history records it to four places, can be and still carry three significant figures: a move off less is not shown (the spec's B6 - a consolidated share records 0.0000). |
| 42 | `FundView.FOLD_UNDER` | `1 * PriceLevel.FACTOR` | A holding worth less than this, money, is folded into "and N more" on the Portfolio page: a thousand of today's (2025's) dollars, priced at the founding's level (times PriceLevel.FACTOR: EP2). |
| 45 | `FundView.MOVE_MONTHS` | `12` | The months a hit's sparkline and its move cover: a year. |
| 48 | `FundView.SHARE` | `"share", RESCUE = "rescue", BOND = "bond", PREFERRED = "preferred", WARRANTS ...` | What a holding is. |
| 51 | `FundView.CLOSED` | `"closed"` | A search hit that is a lot the fund closed on a bond no longer on any book: found only when named (the spec's D1). |
| 489 | `FundView.HELD` | `"YOUR HOLDINGS", SHARES_SECTION = "SHARES", BONDS_SECTION = "BONDS"` | What a search hit is for: the market's sections when the box is empty. |
| 899 | `FundView.TRADES` | `"Trades", INCOME = "Income", MONEY = "Money in and out", EVENTS = "Events"` | The activity page's chips: what each kind of row is filed under. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 990 | **type** `public final class FundView` | The city's fund as the screens read it (0.7.39): every holding with its average cost and P&L, what the fund has made since it began and by kind, its return over a chart's window, the market to search, a hand order's q... |
| 31 | 1 | `private FundView()` |  |

### the dials (lines 33-52)

### a position (lines 53-191)

| line | len | member | says |
|---:|---:|---|---|
| 67 | 14 | **type** `public record Position(String key, String name, String kind, int company, int bondId, double units, double ...` | One holding, as the pages draw it: its key and name, what it is (and for a share the company's index, for a bond its id); the units held (shares, or face), its price a unit and the month of that price (-1: fair value,... |
| 73 | 3 | `public double totalReturn()` _(in FundView.Position)_ | Unrealized, realized and income together: what the holding has made since its cost began. |
| 76 | 1 | `public boolean isShare()` _(in FundView.Position)_ |  |
| 77 | 1 | `public boolean isBond()` _(in FundView.Position)_ |  |
| 79 | 1 | `public boolean stale(int month)` _(in FundView.Position)_ | True when its price is a last trade older than STALE_MONTHS. |
| 83 | 20 | `public static List<Position> positions(Game g)` | Every holding the fund has now, each lot its own row: the market books, the rescue book, each bond, the preferred, the warrants and the packages of the bank's loans while held - in register order, then bonds by id. |
| 109 | 4 | `public static int quoteMonth(Exchange ex, int c, int now)` | The month a share's price was struck (EM2): -1 before its first trade; the last trade's month while the quote IS that trade, no bid or ask resting that sets or bounds it (Exchange.quoteIsLastTrade(), the one quote tha... |
| 115 | 23 | `public static Position sharePosition(Game g, int c, boolean rescue)` | One company's market book (rescue false) or rescue book, or null when it holds none. |
| 140 | 15 | `public static Position bondPosition(Game g, CorporateBond b)` | One bond the fund holds face of, or null. |
| 157 | 10 | `public static Position preferredPosition(Game g)` | The bank's preferred while any is outstanding: at par, its cost (the treasury paid par), its dividends; realized what a failure cancelled. |
| 169 | 8 | `public static Position warrantsPosition(Game g)` | The warrants on the bank's shares while any are out: they cost nothing, so all they are worth is unrealized and all they brought back realized. |
| 183 | 8 | `public static Position packagesPosition(Game g)` | The packages of the bank's loans the fund holds while any are (LP1): shares of its mortgages and card balances, carried at the balance the borrowers owe, as Game.fundValue() counts them. |

### the bank's loans for sale, and the player's hand on them (LP4) (lines 192-280)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 1 | **type** `public record PackageKind(LoanPackage.Kind kind, double offered, double fundBought, double fundPrice, doubl...` | One kind of the bank's loan packages as the Fund page's desk reads it: the month's sale (what the bank offered of its new loans, the balance the fund bought and the last price it paid per 100, 0 where it bought none, ... |
| 206 | 4 | **type** `public record PackageDesk(List<PackageKind> kinds, double room, double ruleShare, double worth, double anyO...` | The desk (LP4): each kind in LoanPackage.Kind's order (insured, uninsured, cards); the room the rule has for insured packages (LoanPackage.Book.fundRoom()) on the fund's worth, the share of its worth the rule holds th... |
| 208 | 1 | `public PackageKind of(LoanPackage.Kind kind)` _(in FundView.PackageDesk)_ | The kind's row. |
| 212 | 11 | `public static PackageDesk packageDesk(Game g)` | The desk as the fund and the bank's book stand: every figure their own getters', none added up here but the rule's room, which the book works out. |
| 225 | 5 | `static double preferredCancelled(TreasuryFund f)` | The par a failure cancelled, every resolution together. |
| 232 | 4 | `public static String bondName(CorporateBond b)` | A bond's name: "#142 Automotive 2.81% 2059". |
| 238 | 13 | `public static Position position(Game g, String key)` | One position by its key, held now, or null. |
| 253 | 7 | `public static int companyOf(String key)` | The company a share key names, or -1. |
| 262 | 4 | `public static int bondIdOf(String key)` | The bond a bond key names, or -1. |
| 268 | 6 | `public static List<FundLedger.Lot> closedLots(Game g)` | A lot the fund has closed - sold out, repaid, written off, passed to the rescue book - with what it realized and paid. |
| 276 | 4 | `public static double yieldOnCost(Game g, Position p)` | The dividend a share pays a year over what a share cost: the rescue book's yield on cost (the spec's 5). |

### the fund (lines 281-338)

| line | len | member | says |
|---:|---:|---|---|
| 284 | 1 | **type** `public record Kind(String name, double putIn, double gotBack, double worth, double income, double gain, Str...` | One kind's line of SINCE IT BEGAN, BY KIND: what went into it, what came back out, what it is worth, its income and its gain. |
| 294 | 4 | **type** `public record Portfolio(double value, double cash, double incomeLastMonth, double transferLastMonth, double...` | The fund as a whole: its worth and cash; last month's income and its transfer (and what of it went unpaid); since it began - what the city put in (pay-ins, rescues paid, preferred bought), what it took out (transfers,... |
| 299 | 39 | `public static Portfolio portfolio(Game g)` |  |

### the return over a window (lines 339-412)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 3 | **type** `public record RangeReturn(double gain, double pct, int fromMonth, int toMonth, int recordedFrom)` | What the fund made over a window of months: the gain in money - its worth at the end less at the start less what was put in net between - and as a return, Modified Dietz (each month's net flow weighted by the share of... |
| 350 | 1 | `public boolean recorded()` _(in FundView.RangeReturn)_ |  |
| 353 | 28 | `public static RangeReturn rangeReturn(HistorySave h, int fromMonth, int toMonth)` |  |
| 383 | 1 | **type** `public record RangeWalk(int fromMonth, int toMonth, double start, double putIn, double takenOut, double mad...` | What the fund's worth did between the two ends of a window (UX11): worth `start` at the first, plus what was put in, less what was taken out, plus what it made, is `end`. |
| 389 | 15 | `public static RangeWalk rangeWalk(HistorySave h, RangeReturn r)` | The walk between the ends of the window a return was struck over: the same months and the same flows as rangeReturn()'s, so its `made` is that return's gain and the four add up. |
| 406 | 6 | `public static double[] netPutIn(HistorySave h)` | The fund's net put in, month by month - what went in less what came out, cumulative (HistorySave's fundPutIn less fundTakenOut) - for the Portfolio chart's second line; NaN where not recorded. |

### a security's history (lines 413-485)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 20 | `public static double[][] sharePrices(Game g, int c)` | A company's price history a share as it is today: the last trade and fair value per founding share (the history's sharePrice and shareValue) over today's split factor, so the line runs through every split at today's c... |
| 445 | 1 | **type** `public record YearFlow(int year, double coupons, double face, double fundCoupons, double fundFace)` | One calendar year of what a bond still pays: the coupons and the face, the whole bond's and the fund's part. |
| 453 | 19 | `public static List<YearFlow> bondCashFlows(Game g, CorporateBond b)` | WHAT A BOND STILL PAYS, a calendar year at a time (the spec's D9: no bond's price is kept month by month, so its chart is its cash): a twelfth of its coupon on its face every month it has left, and the face in its las... |
| 474 | 11 | `public static List<ChartModel.Flag> flagsFor(Game g, String words)` | The FUND decisions that name a company or a bond - its own orders - as flags on its chart; the founding month's on the axis. |

### search (lines 486-682)

| line | len | member | says |
|---:|---:|---|---|
| 501 | 3 | **type** `public record Hit(String key, String name, String kind, int company, int bondId, double price, int priceMon...` | One hit: its key and name, what it is, the company or bond, its price a unit and the month of it, its move over MOVE_MONTHS (a share's, per founding share so a split is no move; NaN when its record is shorter or not p... |
| 517 | 64 | `public static List<Hit> search(Game g, String query, String filter)` | The market, searched (the spec's D1): every listed company, every bond outstanding, and the preferred, warrants and packages of the bank's loans while the fund holds them. |
| 582 | 4 | `private static Hit withSection(Hit h, String section)` |  |
| 587 | 5 | `private static boolean startsWith(Hit h, String q)` |  |
| 594 | 17 | `static boolean matches(Hit h, String q)` | Whether a hit answers a query: its name or issuer, "#id", a coupon, a maturity year, or a kind word. |
| 613 | 33 | `public static List<Hit> market(Game g)` | Every instrument the fund could look at: the listed companies, the bonds outstanding, and its own preferred and warrants while it holds them. |
| 653 | 7 | `static double move(HistorySave h, String company, int months, double minimumPrice)` | A share's move over the last `months` months, per founding share (the history's), so a split is no move: NaN when either end was not recorded or was recorded under MIN_RECORDED_PRICE (four places of a consolidated sha... |
| 668 | 6 | `public static boolean recordShort(HistorySave h, String company, int months)` | ...and why there is none, when the reason is that the record does not reach back `months` months: a city younger than that (its history has fewer months), or a price whose series began since (an end not recorded at all). |
| 676 | 6 | `public static double[] spark(HistorySave h, String company, int months)` | ...and its last `months` + 1 calendar prices, for a sparkline (NaN where not recorded). |

### the quote (lines 683-895)

| line | len | member | says |
|---:|---:|---|---|
| 691 | 1 | **type** `public record Order(String key, boolean buy, boolean byAmount, double figure, double limit)` | An order the ticket would place: the lot's key, buy or sell, the figure - money on a buy by amount, units (shares or face) otherwise - and the price a unit it is to post at (0: fair value, what the rule asks at; a bon... |
| 720 | 7 | **type** `public record Quote(boolean buy, double price, double fair, double units, double money, double offeredUnits...` | WHAT THE ORDER WOULD DO, NOW, ON TODAY'S BOOK (the spec's 4.4). |
| 728 | 92 | `public static Quote quote(Game g, Order o)` |  |
| 822 | 73 | `static Quote bondQuote(Game g, Order o)` | ...a bond's: at its value a unit of face, or the price named; no cap (the rule's 30% is of its book, not of the bond). |

### the record (lines 896-1018)

| line | len | member | says |
|---:|---:|---|---|
| 906 | 4 | **type** `public record Line(int month, String kind, String group, FundLedger.Activity row, DecisionLog.Entry entry, ...` | One line of the record, newest first: a ledger row, or before the ledger began one of the save's own dated records - a resolution, a FUND or BANK decision - marked `fromLog`. |
| 908 | 1 | `public boolean fromLog()` _(in FundView.Line)_ |  |
| 912 | 8 | `public static String groupOf(String kind)` | The group a ledger row is filed under. |
| 927 | 28 | `public static List<Line> activity(Game g, String group, String key)` | The record, newest first, filtered by group ("All" for every one) and, when `key` is not null, to one lot's rows (a share's market and rescue books together). |
| 957 | 1 | **type** `public record ActivityYear(int year, int months, double net, List<Line> lines)` | An older calendar year's recorded months and their realized gains plus income, under the selected Activity chip. |
| 960 | 1 | **type** `public record ActivityRecord(List<Line> recent, List<ActivityYear> years)` | Activity's latest months and older calendar years, newest first, with each line in exactly one period. |
| 963 | 1 | **type** `public record ActivityTotals(int lines, double units, double money, double realized)` | How many lines one Activity line opens to - the rule's trades on one side of one market, a sector's write-downs - and the ledger's units, money and realized result over them. |
| 966 | 10 | `public static ActivityTotals activityTotals(List<Line> lines)` | The figures on a grouped Activity row, read from its own ledger rows. |
| 978 | 6 | `public static String writtenDownSector(Game g, Line line)` | The sector whose bond a write-down's row took face from, by the lot's own record (a closed lot still says it); null for any other line, a company's shares gone with it among them. |
| 986 | 24 | `public static ActivityRecord activityRecord(Game g, String group, int recentMonths)` | The periods Activity draws, with counts and net figures worked out here before any screen is drawn. |
| 1012 | 6 | `public static boolean sameLot(String key, String rowKey)` | Whether a row's key is the lot a security page shows: a share's books together. |

