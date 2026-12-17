# Borrowing.java - 451 lines · 38 methods · 7 constants · model

`ham/citybuildersim/Borrowing.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> What the city may borrow, what it is quoted, what the quote does to the city, and the one door that books it: the model behind the
> borrow screen's page and its ticket.
> 
> WHY (UX15, 2026-11-30; Jerus: "a new much better borrow screen, that shows the info, but is also very intuitive and easy to borrow
> fast, yet all availbe options iwth icons and stuff"). The old Borrow page held the ask in seven fields of a screen and struck its quote
> there, and what the issue would do to the city's debt, its rate and its rating was nowhere. Two screens now ask the same question - the
> page (Finances, Borrow) and the ticket over the map - so the ask is one value (Ask), and everything either draws of it is read here: the
> kinds and the moneys on offer with why one is not, the terms with today's fair figure, the amounts worth asking for, the quote - Game's
> own, struck on the city as it stands - and the city the moment after it is booked (effect()), which BorrowCheck holds to the books to
> the cent.
> 
> WHAT IS QUOTED IS WHAT IS BOOKED. Every booking door of Game strikes its quote again on the city as it is, so a price read before a
> month turned and pressed after it would book another one. issue() is handed the quote the player saw: it strikes the sale again, books
> it when it is that quote, or books today's where a month turned under the press and today's is no worse for the city than the one shown,
> within PRESS_TOLERANCE; past that it books nothing and hands back today's.
> 
> Nothing here is saved and nothing here moves a month: the figures are read, and the handlers are the ones every other borrower uses.

**Uses:** [Game](Game.md) (18), [DebtQuote](DebtQuote.md) (15), [Auction](Auction.md) (10), [DebtManager](DebtManager.md) (4), [LongTermBond](LongTermBond.md) (2), [Debt](Debt.md) (2), [CallTree](CallTree.md) (2), [ForeignAccounts](ForeignAccounts.md) (2), [ShortTermTBill](ShortTermTBill.md) (1), [MediumTermBond](MediumTermBond.md) (1), [FloatingRateNote](FloatingRateNote.md) (1), [InflationLinkedBond](InflationLinkedBond.md) (1), [Currency](Currency.md) (1), [BondMarket](BondMarket.md) (1), [WorldMoneys](WorldMoneys.md) (1), [EconomyManager](EconomyManager.md) (1), [MoneyDraft](MoneyDraft.md) (1), [Inbox](Inbox.md) (1)

**Used by (19):** [BorrowBench](BorrowBench.md), [BorrowCheck](BorrowCheck.md), [BorrowScreen](BorrowScreen.md), [BorrowScreenCheck](BorrowScreenCheck.md), [BorrowTicket](BorrowTicket.md), [ConsoleBench](ConsoleBench.md), [FinancesScreen](FinancesScreen.md), [FirstHourCheck](FirstHourCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [GapFunding](GapFunding.md), [GapFundingCheck](GapFundingCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [MagnitudeSteps](MagnitudeSteps.md), [MoneyReformCheck](MoneyReformCheck.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 137 | the ask, as the market can take it |
| 186 | what is on offer |
| 275 | the amounts worth asking for |
| 327 | the quote and what it does |
| 387 | the one door |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `Borrowing.KINDS` | `List.of("Note", "Term", "Serial", "Float", "Linked")` | The kinds of paper by their keys, in the order the screens draw them: bills, bonds, amortizing, floating, linked. |
| 33 | `Borrowing.FALLBACK_TERM` | `LongTermBond.MATURITIES [ 2 ]` | The term a bond falls back to where the kind asked is not sold abroad: ten years. |
| 36 | `Borrowing.RAISING_STEPS` | `6` | How many times the ask is raised to cover the gap (raising()): the proceeds close on it by the price and the fee, so a few are plenty. |
| 39 | `Borrowing.STALE` | `"The quote moved: nothing was borrowed.This is today's."` | What issue() says when the quote pressed is no longer the quote. |
| 46 | `Borrowing.PRESS_TOLERANCE` | `0.0025` | How far the rate may have moved against the city between the quote shown and the press for today's to be booked all the same: a quarter of a point. |
| 49 | `Borrowing.NOTHING_RAISED` | `"Nothing is raised after the fixed cost: nothing was borrowed."` | ...and what it says of a sale that does not cover its own fixed cost. |
| 421 | `Borrowing.REFORMED` | `Inbox.REFORMED_TITLE + "."` | What a refused draft says on the page; the inbox says it too. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 25 | 427 | **type** `public final class Borrowing` | What the city may borrow, what it is quoted, what the quote does to the city, and the one door that books it: the model behind the borrow screen's page and its ticket. |
| 27 | 1 | `private Borrowing()` |  |
| 52 | 10 | `public static int[] terms(String kind)` | The terms a kind is sold at: months for a bill, years for the rest. |
| 64 | 3 | `public static int months(String kind, int term)` | A term of a kind in months. |
| 69 | 5 | `public static int nearestTerm(String kind, int term)` | The term nearest this one that the kind is sold at; the shorter of two as near. |
| 76 | 3 | `public static boolean homeOnly(String kind)` | True for the kinds no lender abroad buys: there is no dollar amortizing bond (CD2), floater or linker (CD5). |
| 81 | 9 | `public static Auction.Kind auctionKind(String kind)` | How the auction bids for a kind. |
| 96 | 11 | **type** `public record Ask(String kind, String money, int term, double amount, Auction.Cap cap, boolean callable, bo...` | What the player asks for: the kind by its key, the money it is owed in (null: the city's own, at home), its term in the kind's unit, the amount in the model's thousands of that money, the highest yield taken at home, ... |
| 98 | 1 | `public boolean abroad()` _(in Borrowing.Ask)_ |  |
| 100 | 1 | `public int months()` _(in Borrowing.Ask)_ |  |
| 103 | 1 | `public boolean called()` _(in Borrowing.Ask)_ | True when the bond asked is sold callable: asked for, at home, and of a term that may be (CD4). |
| 105 | 1 | `public Ask with(double newAmount)` _(in Borrowing.Ask)_ |  |
| 109 | 1 | **type** `public record Choice(String key, boolean offered, String why)` | One choice of the screen: its key, whether the market has it for this ask, and why not (null when it has). |
| 112 | 1 | **type** `public record MoneyChoice(String code, boolean offered, double rate, String why)` | One money abroad: its code, whether a lender has a rate for it, the rate it is lent at for this ask (NaN without one) and why not. |
| 119 | 1 | **type** `public record TermChoice(int term, int months, double fair, double inflation, Debt reopens)` | One term on offer: the term, its months (those its open line has left where the sale would reopen one), what prices the paper at it today - a yield, a floater's margin over the policy rate, a linker's real coupon - th... |
| 122 | 3 | **type** `public record Preset(String key, String name, double amount, String none)` | One amount worth asking for: its key, its name, the figure in the ask's money (0: none), and why there is none. |
| 123 | 1 | `public boolean offered()` _(in Borrowing.Preset)_ |  |
| 127 | 6 | **type** `public record Effect(double debtBefore, double debtAfter, double gdp, double ratioBefore, double ratioAfter...` | The city before a quote and the moment after it is booked: the debt, the year's output it is set against, the two ratios, the rate, the rating and the treasury's cash. |
| 131 | 1 | `public boolean measured()` _(in Borrowing.Effect)_ | True when there is output to set the debt against. |
| 135 | 1 | **type** `public record Booked(boolean issued, boolean stale, DebtQuote quote, String words)` | What pressing Borrow did: whether the paper was issued, whether the quote had moved, the quote it was issued at - or today's, where it was not - and what the booking said. |

### the ask, as the market can take it (lines 137-185)

| line | len | member | says |
|---:|---:|---|---|
| 143 | 15 | `public static Ask fitted(Game game, Ask ask)` | The ask as the market can take it: a kind no lender abroad buys becomes a ten-year bond there, a money the world has no rate for the US$, and the term one the kind is sold at. |
| 160 | 3 | `public static double lot(Game game, Ask ask)` | The round lot the ask is issued in, in its own money (BondMarket.issueLot()). |
| 165 | 3 | `public static double minimum(Game game, Ask ask)` | The least the market will arrange in the ask's money, never under a lot. |
| 170 | 8 | `public static double carried(Game game, Ask from, String money)` | The ask's amount carried into another money (null: the city's own) at the month's cross rates and rounded to a lot there: nothing carries to nothing. |
| 180 | 5 | `public static double perUnit(Game game, String money)` | The city's money one unit of this money costs today: 1 for its own, NaN without a rate. |

### what is on offer (lines 186-274)

| line | len | member | says |
|---:|---:|---|---|
| 189 | 8 | `public static List<Choice> kinds(Ask ask)` | The five kinds, each on offer or why not: at home all of them, abroad the bills and the bonds. |
| 199 | 6 | `public static Choice callable(Ask ask)` | Whether this ask may be sold callable (CD4): a bond at home of ten years or more. |
| 207 | 4 | `public static Choice abroad(Game game)` | Whether the window abroad is open, or why not (DebtManager.foreignWindowReason()). |
| 216 | 14 | `public static List<MoneyChoice> moneys(Game game, Ask ask)` | The moneys the ask may be owed in abroad, each with the rate the world lends it at the term asked: this ask's own, carried to that money and priced with it on the books, or that money's curve where nothing is asked. |
| 232 | 4 | `private static double worldRate(Game game, Ask there)` | What the world lends an ask abroad at: its quote's rate, with it on the books; that money's curve at the term where there is no quote. |
| 238 | 1 | `public static boolean margin(Ask ask)` | True where the term's figure is a margin over the policy rate, not a yield. |
| 241 | 1 | `public static boolean real(Ask ask)` | True where the term's figure is a real coupon, not a yield. |
| 248 | 26 | `public static List<TermChoice> terms(Game game, Ask ask, DebtQuote quote)` | The terms on offer, each with what prices the paper at it today, for the amount asked: at home the fair yield (a floater's margin, a linker's real coupon), the term asked the sale's own where there is one - except a c... |

### the amounts worth asking for (lines 275-326)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 15 | `public static List<Preset> presets(Game game, Ask ask)` | The amounts worth asking for, in the ask's money, every one a getter's figure: what the treasury is overdrawn by, a year of the deficit, a month's spending, what falls due within a year (abroad, what does abroad), a y... |
| 298 | 4 | `private static Preset preset(String key, String name, double amount, String none)` |  |
| 307 | 3 | `public static double asking(Game game, Ask ask, Preset preset)` | The ask a preset sets: its figure - except "cover the gap", whose ask is raised by what the price and the fee take, so that what the treasury receives covers it. |
| 312 | 14 | `static double raising(Game game, Ask ask, double cash)` | The least ask, in lots, whose quote raises this much cash in the ask's money; the cash itself where none does. |

### the quote and what it does (lines 327-386)

| line | len | member | says |
|---:|---:|---|---|
| 330 | 7 | `public static DebtQuote quote(Game game, Ask ask)` | The quote for this ask on the city as it stands: Game's own for the same terms (a bill's ask is its cash, every other's its face); null with nothing asked. |
| 339 | 3 | `public static boolean sells(DebtQuote quote)` | True when a quote sells something. |
| 344 | 3 | `public static boolean raises(DebtQuote quote)` | True when a quote brings the treasury money: a sale that does not cover its own fixed cost raises nothing, and is not offered. |
| 355 | 21 | `public static Effect effect(Game game, Ask ask, DebtQuote quote)` | The city now and the moment after this quote is booked. |
| 378 | 8 | `public static boolean same(DebtQuote a, DebtQuote b)` | True when two quotes are the same sale: every figure the player was shown and every one that is booked, to the last bit. |

### the one door (lines 387-451)

| line | len | member | says |
|---:|---:|---|---|
| 390 | 3 | `static double toleranceInPrice(double rate, double years)` | What PRESS_TOLERANCE of rate is worth of a price: on a par bond of this rate and these years, as a share of it. |
| 398 | 9 | `public static boolean within(Ask ask, DebtQuote now, DebtQuote shown)` | Whether a press on the quote shown may book today's: the same paper, and no figure the player read worse for the city than it was shown by more than PRESS_TOLERANCE of rate - the rate, what reaches the treasury, the f... |
| 411 | 8 | `public static Booked issue(Game game, MoneyDraft sum, Ask ask, DebtQuote shown)` | issue() for an ask whose amount the screen drafted (REV-CUR1 delta 4): nothing, and the inbox's one line, when it is of another money, or when it is not the ask's own amount, a draft cleared or moved since the quote w... |
| 429 | 22 | `public static Booked issue(Game game, Ask ask, DebtQuote shown)` | Books the ask as the player was shown it: the sale is quoted again on the published market, and where it differs to the last bit - a month turned under it, or the city moved - today's is booked if it is within() the o... |

