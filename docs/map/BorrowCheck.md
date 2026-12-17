# BorrowCheck.java - 843 lines · 34 methods · 6 constants · harnesses

`ham/citybuildersim/BorrowCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The model behind the borrow screen (Borrowing): what it offers, what it quotes, what it says the quote does to the city, and the one
> door that books it.
> 
> WHY (UX15, 2026-11-30). Two screens ask the same question - the page and the ticket - and the player presses Borrow on what they read,
> so every figure either shows has to be the model's: the quote Game strikes for the same terms, and the city's debt, its ratio to GDP, its
> rate and its rating as the books have them the moment after the paper is issued, to the cent. And a quote read before a month turned must
> not book another sale after it.
> 
> What this has to prove (one trading town, its households' savings and its bank's room handed so its auctions fill):
> 
>   1. Every option of the old page is on offer - each kind at home at each of its terms, callable where it may be, each of the eight moneys'
>      bills and bonds abroad, at the three highest yields - and its quote is Game's own for the same terms, figure for figure; a quote is a
>      look: struck twice it is the same to the bit, and the city's cash, paper and month are where they were.
>   2. Every one of them can be issued, and the issue books what the quote said to the cent: the cash, the face, the coupon the books pay a
>      month, the cost over its life; and the city's debt, its ratio to GDP, its rate and its rating are the effect's.
>   3. The same for an overdrawn treasury (a sale under and over the overdraft, at home and abroad, held and spent), for a city whose central
>      bank holds its paper, and for one that owes its central bank advances.
>   4. A quote does not go stale: pressed after a month has turned it books nothing and today's is handed back, which then books; the same
>      when another sale moved the city under it; and nothing is asked, or the window is shut, nothing is booked.
>   5. The presets are the getters' figures in the ask's money, nothing is offered at nothing, and "cover the gap" raises the gap.
>   6. What is not on offer says why: the home kinds abroad, the call on paper that cannot carry one, the window shut, a money with no rate;
>      and the ask is fitted to what the market has.
>   7. Debt to GDP is the debt over a year's output, a young city's scaled to a year, and the rate and the rating at today's debt are today's.
>   8. The months after close in the money audit, to its tolerance, with everything above on the books.
>   9. A month with a rollover publishes its closing market. Reading it in either order leaves it as posted, and a sale publishes its proceeds.

**Uses:** [Borrowing](Borrowing.md) (214), [Game](Game.md) (32), [DebtQuote](DebtQuote.md) (28), [Auction](Auction.md) (24), [DebtManager](DebtManager.md) (7), [TaxPolicy](TaxPolicy.md) (6), [Debt](Debt.md) (5), [EconomyManager](EconomyManager.md) (5), [NationalAccounts](NationalAccounts.md) (4), [DebtMoneysCheck](DebtMoneysCheck.md) (3), [Rollover](Rollover.md) (3), [ShortTermTBill](ShortTermTBill.md) (3), [BuildAdvice](BuildAdvice.md) (3), [FloatLinkCheck](FloatLinkCheck.md) (2), [MoneyAudit](MoneyAudit.md) (2), [BondMarket](BondMarket.md) (2), [BookDesk](BookDesk.md) (2), [WageBand](WageBand.md) (2), [CallTree](CallTree.md) (1), [WorldMoneys](WorldMoneys.md) (1), [Founding](Founding.md) (1), [PriceIndex](PriceIndex.md) (1), [DecisionLog](DecisionLog.md) (1), [GameFiles](GameFiles.md) (1)

**Used by (7):** [BorrowScreenCheck](BorrowScreenCheck.md), [CalendarCheck](CalendarCheck.md), [ConsoleBench](ConsoleBench.md), [FundingPageCheck](FundingPageCheck.md), [GapFundingCheck](GapFundingCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [SoundCheck](SoundCheck.md)

## Sections

| line | section |
|---:|---|
| 275 | · 1. every option's quote |
| 342 | · 2. every option issued |
| 361 | · 3. the treasury overdrawn, the central bank on the books |
| 426 | · 4. the quote under a month that turns |
| 485 | · 5. the presets |
| 521 | · 6. what is not on offer |
| 569 | · 7. debt to GDP |
| 587 | · 8. the months after |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `BorrowCheck.CENT` | `1e-5` | The model's unit is a thousand, so a cent is a hundred-thousandth of it. |
| 50 | `BorrowCheck.EXPORTS` | `500_000` | The month's exports (thousands) the window abroad is judged on here: the town sells nothing abroad and the window would shut. |
| 53 | `BorrowCheck.SPARE` | `5_000_000` | What the households could put into paper and the bank has room for, handed so a sale fills: many times everything sold here. |
| 56 | `BorrowCheck.NAMED_YIELD` | `.60` | The highest yield named where one is: far over any fair here. |
| 59 | `BorrowCheck.BIG` | `2_000` | How many times a plain ask the large one is: enough to move the town's rating. |
| 62 | `BorrowCheck.DEAR_FUNDS` | `.05` | How far over the dial the bank's money is made to cost where the floor is read, a fraction a year. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `static int fails` |  |
| 42 | `static int asserted` |  |
| 43 | `static PrintStream out` |  |
| 44 | `static PrintStream quiet` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 39 | 805 | **type** `public final class BorrowCheck` | The model behind the borrow screen (Borrowing): what it offers, what it quotes, what it says the quote does to the city, and the one door that books it. |
| 64 | 5 | `static void check(String label, boolean ok)` |  |
| 71 | 6 | `static void cent(String label, double actual, double expected)` | Equal to the cent, the figures printed where they are not. |
| 79 | 6 | `static void bit(String label, double actual, double expected)` | Equal to the last bit. |
| 86 | 5 | `static void quietly(Runnable work)` |  |
| 93 | 3 | `static void open(Game g)` | The window abroad open, as a city that exports has it. |
| 98 | 4 | `static void rich(Game g)` | The bidders handed what fills a sale, between months: the households' spare and the bank's room. |
| 103 | 5 | `static void press(Game g)` |  |
| 109 | 4 | `static boolean closes(Game g)` |  |
| 115 | 7 | `static Game town(String label)` | A trading town three months old with the world's moneys on, the rollover off so nothing but the player borrows. |
| 124 | 4 | `static Borrowing.Ask home(Game g, String kind, int term, Auction.Cap cap, boolean callable)` | An ask at home: the smallest issue, many times over, so a sale of any kind raises money past its fee. |
| 129 | 4 | `static Borrowing.Ask abroad(Game g, String kind, String money, int term, boolean hold)` |  |
| 135 | 11 | `static DebtQuote games(Game g, Borrowing.Ask a)` | Game's own quote for these terms, asked for through its own doors. |
| 148 | 10 | `static List<Borrowing.Ask> atHome(Game g, Auction.Cap cap)` | Every option the old page offered, at one cap: five kinds at home at each term, the bonds that may be called called too. |
| 160 | 7 | `static List<Borrowing.Ask> overseas(Game g, boolean hold)` | ...and abroad: the bills and the bonds in each of the eight moneys, at each term. |
| 168 | 4 | `static String name(Borrowing.Ask a)` |  |
| 174 | 1 | **type** `record Moved(double cash, double face, double coupon, double debt)` | What an issue did, read off the books either side of it. |
| 177 | 34 | `static String sale(Game g, Borrowing.Ask a)` | One sale through the one door, every figure the screens show held to the books after it. |
| 212 | 3 | `static void is(Consumer<String> bad, String what, double actual, double expected)` |  |
| 216 | 5 | `static Borrowing.Booked booked(Game g, Borrowing.Ask a, DebtQuote q)` |  |
| 223 | 8 | `static double par(double rate, double years)` | What a point of rate is worth of a par bond's price at this rate over these years: the annuity, year by year. |
| 233 | 6 | `static boolean stands(Borrowing.Ask a, DebtQuote now, DebtQuote shown)` | Today's quote against the one shown, worked out here: the same paper and no figure worse for the city by more than the tolerance of rate. |
| 241 | 4 | `static DebtQuote shown(DebtQuote q, double rate, double cash, double face, double month)` | Today's quote as it would have been shown with its rate, its cash and face scaled, and its month moved. |
| 247 | 8 | `static void pressed(Game g, Borrowing.Ask a, String label, boolean books, java.util.function.UnaryOperator<DebtQuote> shown)` | A press on a quote shown, made from today's: today's is booked, or nothing moves. |
| 257 | 9 | `static void allSell(String label, Game g, List<Borrowing.Ask> asks)` | Every one of these sold, the ones that went wrong named. |
| 267 | 336 | `public static void main(String[] args)` |  |
| 604 | 3 | `static boolean why(Borrowing.Choice c)` |  |
| 609 | 5 | `static double[] liveMarket(Game g)` | The five closing figures in marketToSave() order, read live without repricing. |
| 615 | 85 | `static void closingMarket(Game g, Auction.Cap fill)` |  |
| 701 | 65 | `static void payrollMarket(Game g, Borrowing.Ask ask)` |  |
| 768 | 34 | `static void savedPayrollMarket(Game g, Borrowing.Ask ask)` | Reuse the staffed town from the closing-market checks, founded on GameFiles.scratch. |
| 803 | 8 | `static void payrollChange(Game g, String dial, Runnable move)` |  |
| 812 | 5 | `static void leavesPostedMarket(DebtManager ledger, double[] sentinel, String label, Runnable read)` |  |
| 819 | 3 | `static double ledgerFace(Game g, String money)` | What is owed in a money, in its own units. |
| 823 | 4 | `static Borrowing.Preset preset(Game g, Borrowing.Ask a, String key)` |  |
| 829 | 14 | `static void presets(Game g, Borrowing.Ask a)` | Each preset against the getter it is, in the ask's money. |

