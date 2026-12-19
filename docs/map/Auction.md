# Auction.java - 714 lines · 47 methods · 14 constants · model

`ham/citybuildersim/Auction.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's paper sold at auction: the bidders, each by its own rule in the
> game, and the one yield that clears them.
> 
> WHY: until CD2 the households took a share at the quoted rate and the bank
> took the rest by construction, whatever its room; nobody could say what an
> issue cost to sell. Here the city names what it offers and the highest yield
> it will take, every bidder bids by the rule it already follows elsewhere in
> the game, and the sale clears at ONE yield (D5) - the lowest at which the
> bids cover the issue. The difference between that yield and fair is the cost
> of selling, and it is a figure the screen can show before the button.
> 
> This class is the game's version of the study's auction function in
> docs/studies/city-debt/debt-model.py (spec-city-debt.md, section 4): pure,
> no Game, handed a snapshot of the bidders and the ask. The caller works out
> what the snapshot holds (the bank's room over Bank.RISK_CITY, the curve's
> fair yield with the issue on the books); nothing else in the game computes a
> clearing yield, and the screen's chart of the bids reads bidsAt() on a grid
> of yields so it draws the arithmetic that clears, not a copy of it.

**Uses:** [CapitalFlows](CapitalFlows.md) (4), [OutwardInvestment](OutwardInvestment.md) (3), [HouseholdBalance](HouseholdBalance.md) (1), [Debt](Debt.md) (1)

**Used by (60):** [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AuctionTally](AuctionTally.md), [AutoBuilder](AutoBuilder.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowBench](BorrowBench.md), [BorrowCheck](BorrowCheck.md), [BorrowScreen](BorrowScreen.md), [BorrowScreenCheck](BorrowScreenCheck.md), [Borrowing](Borrowing.md), [BuildScreen](BuildScreen.md), [Buyback](Buyback.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CallTree](CallTree.md), [CapChips](CapChips.md), [CapSetting](CapSetting.md), [CapitalGainsCheck](CapitalGainsCheck.md), [ConsoleBench](ConsoleBench.md), [DataSave](DataSave.md), [Debt](Debt.md), [DebtManager](DebtManager.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DebtQuote](DebtQuote.md), [DeskCheck](DeskCheck.md), [FinancesScreen](FinancesScreen.md), [FirstHourCheck](FirstHourCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GapFunding](GapFunding.md), [GapFundingCheck](GapFundingCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HoldersCheck](HoldersCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LandCheck](LandCheck.md), [LandScreen](LandScreen.md), [MapWaitCheck](MapWaitCheck.md), [MediumTermBond](MediumTermBond.md), [MoneyReformCheck](MoneyReformCheck.md), [NewGameCheck](NewGameCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [ReformFields](ReformFields.md), [ReformPayments](ReformPayments.md), [ReformTwin](ReformTwin.md), [Rollover](Rollover.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [ShortTermTBill](ShortTermTBill.md), [SoundCheck](SoundCheck.md), [StepsCheck](StepsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [YieldCurve](YieldCurve.md)

## Sections

| line | section |
|---:|---|
| 27 | THE DIALS (spec-city-debt.md, section 9) |
| 68 | WHAT IS SOLD, WHO BIDS, WHAT COMES OUT |
| 300 | THE BIDDERS' RULES, each the rule the game already follows |
| 543 | THE AUCTION |
| 684 | THE SCHEDULES, per 100 of face |

## Enum constants

| line | constant | says |
|---:|---|---|
| 78 | `Auction.Kind.BILL` |  |
| 78 | `Auction.Kind.BOND` |  |
| 78 | `Auction.Kind.AMORTIZING` |  |
| 78 | `Auction.Kind.FLOATING` |  |
| 78 | `Auction.Kind.LINKED` |  |
| 81 | `Auction.Mode.TAIL` |  |
| 81 | `Auction.Mode.YIELD` |  |
| 81 | `Auction.Mode.FILL` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `Auction.MAX_TAIL` | `.01` | The default highest yield the city takes over fair at its own auction: one point (D27, Jerus's to move). |
| 35 | `Auction.COUPON_STEP` | `.00125` | A new bond line's coupon is the clearing yield rounded DOWN to this, an eighth of a point, so the paper sells near par (D2). |
| 38 | `Auction.BENCHMARK_LIFE` | `.9` | A bond line takes reopenings while it has this share of its term left, nine tenths (D14). |
| 41 | `Auction.BILL_MONTHS` | `{ 1, 3, 6, 12 }` | The terms a bill is sold at, in months (D3). |
| 44 | `Auction.AMORTIZING_YEARS` | `{ 5, 10, 15, 20, 25, 30 }` | The terms an amortizing bond is sold at, in years (D3). |
| 47 | `Auction.STOP_TOLERANCE` | `1e-7` | How close the bisection finds the stop, in yield: a hundredth of a basis point is 1e-6, this is a tenth of that. |
| 50 | `Auction.MAX_STEPS` | `200` | The bisection halves a gap of under a unit of yield to STOP_TOLERANCE in a few dozen steps; this is the belt over the braces. |
| 58 | `Auction.MAX_SPARE_IN_ONE_ISSUE` | `.25` | The most of the households' savings past their cushion that one issue of the city's paper takes at its auction: a quarter (ASH4-A; Jerus, 2026-11-29, "Yes cap for now", so a later batch may restate it), in money. |
| 66 | `Auction.DEAREST_BAND` | `COUPON_STEP / 8` | The width of the yields over which the households' dearest price is bounded for paper whose coupon moves with the stop itself, an amortizing bond and a floater: a sixty-fourth of a point, an eighth of COUPON_STEP. |
| 94 | `Auction.Cap.DEFAULT` | `tail(MAX_TAIL)` | The default: fair plus MAX_TAIL. |
| 97 | `Auction.Cap.FILL` | `new Cap(Mode.FILL, Double.NaN)` | No highest yield: the stop rises until the bids cover the issue, or no rule bids more. |
| 401 | `Auction.Dearest.LEAST_BOUND` | `1e-4` | The least rate a price bound is drawn from, a year (dearestBound()): under it, or under nothing, the price is read. |
| 404 | `Auction.Dearest.UNREAD` | `new java.util.concurrent.atomic.LongAdder()` | Sales whose dearest price was never read, the cap in money over the whole issue at any of them: HeldQuotesCheck's count, never a time. |
| 407 | `Auction.Dearest.IN_FACE` | `new Dearest(null, null, null)` | Paper read in face, a unit of it costing 1 at any yield: main's rule (runInFace()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 409 | `private final Ask ask` |  |
| 411 | `private final double[] from` | Each band's lowest yield, ascending; null for paper whose payments are fixed. |
| 413 | `private final double[] most` | The dearest per face over that band and every band above it, never under 1. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 23 | 692 | **type** `public final class Auction` | The city's paper sold at auction: the bidders, each by its own rule in the game, and the one yield that clears them. |
| 25 | 1 | `private Auction()` |  |

### THE DIALS (spec-city-debt.md, section 9) (lines 27-67)

### WHAT IS SOLD, WHO BIDS, WHAT COMES OUT (lines 68-299)

| line | len | member | says |
|---:|---:|---|---|
| 78 | 1 | **type** `public enum Kind` | The kind of paper: a discount bill, a bullet bond with a monthly coupon, or an amortizing bond - and, at the end since CD5, the floating-rate note (a margin over the policy rate) and the inflation-linked bond (a real ... |
| 81 | 1 | **type** `public enum Mode` | How a cap on the yield is read: as a tail over fair, as a yield, or not at all. |
| 91 | 23 | **type** `public record Cap(Mode mode, double value)` | The highest yield the city will take (D20, D27): a tail over fair (fair is known only when the sale runs, so the tail is stored and resolved then), a named yield, or no highest yield at all (Fill it, Jerus, 2026-10-12... |
| 100 | 3 | `public static Cap tail(double overFair)` _(in Auction.Cap)_ | Fair plus this much, whatever fair is when the sale runs. |
| 105 | 3 | `public static Cap at(double yield)` _(in Auction.Cap)_ | This yield, and never under fair. |
| 110 | 3 | `public boolean fill()` _(in Auction.Cap)_ | True for Fill it. |
| 134 | 25 | **type** `public record Bidders(double depositRate, double worldRate, double countryPremium, double householdSpare, d...` | The bidders as they stand when the sale runs. |
| 140 | 7 | `public Bidders(double depositRate, double worldRate, double countryPremium, double householdSpare, double firmsIdle, double fir...` _(in Auction.Bidders)_ | The bidders as the game reads them: one issue takes at most MAX_SPARE_IN_ONE_ISSUE of the households' spare. |
| 149 | 4 | `public Bidders withSpareInOneIssue(double share)` _(in Auction.Bidders)_ | The same bidders, the households' spare in one issue at this share (1: their rule before ASH4-A). |
| 155 | 3 | `public static Bidders none()` _(in Auction.Bidders)_ | An empty city: nobody has anything to bid with. |
| 175 | 9 | **type** `public interface Pricer` | What a schedule is worth at the sale, per 100 of face, given the tail the sale cleared at - the stop over fair, in yield. |
| 176 | 1 | `double per100(double[] flowsPer100, double tail)` _(in Auction.Pricer)_ |  |
| 182 | 1 | `default double leastRate(int months)` _(in Auction.Pricer)_ | The least of the rates it discounts the first `months` months at with no tail (AP10): a tail is added to every one of them. |
| 190 | 3 | **type** `public interface Schedule` | A schedule per 100 of face as a function of the coupon the sale sets (CD5): what a floating-rate note or an inflation-linked bond pays on the paths the market expects, which depends on the margin or the real coupon an... |
| 191 | 1 | `double[] per100(double coupon)` _(in Auction.Schedule)_ |  |
| 209 | 44 | **type** `public record Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee, Pricer pr...` | What is for sale. |
| 213 | 3 | `public Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee, Pricer pricer)` _(in Auction.Ask)_ | An ask of the older kinds, priced as the caller says: no fair coupon, no schedule of its own (a bullet or the amortizing shape). |
| 218 | 3 | `public Ask(Kind kind, int months, double face, double fair, double lineCoupon, double fee)` _(in Auction.Ask)_ | An ask priced at one flat yield, the stop: the fixture's. |
| 231 | 6 | `public boolean equals(Object o)` _(in Auction.Ask)_ | Two asks are the same ask when they offer the same paper at the same fair yield and fee. |
| 239 | 3 | `public int hashCode()` _(in Auction.Ask)_ |  |
| 244 | 3 | `public boolean isNewLine()` _(in Auction.Ask)_ | True when this opens a line rather than reopens one. |
| 249 | 3 | `public int years()` _(in Auction.Ask)_ | The term in whole years, an amortizing bond's slices. |
| 255 | 7 | **type** `public record Fill(double households, double firms, double world, double bank)` | What each bidder takes: face in every field. |
| 258 | 3 | `public double total()` _(in Auction.Fill)_ | The four together. |
| 279 | 20 | **type** `public record Result(Ask ask, Cap cap, double ceiling, double stop, double tail, double cover, double sold,...` | The sale: the one stop, what it cost, what was sold and who took it. |
| 284 | 3 | `public boolean isEmpty()` _(in Auction.Result)_ | True when nothing was offered. |
| 289 | 3 | `public double shortBy()` _(in Auction.Result)_ | The face the city asked for and did not get. |
| 294 | 4 | `public double discountRate()` _(in Auction.Result)_ | A bill's discount rate, (100 - price) / 100 over the year: NaN for paper that is not a bill. |

### THE BIDDERS' RULES, each the rule the game already follows (lines 300-542)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 3 | `public static double householdsAt(double y, Bidders b, double face)` | The households (D32, Jerus, 2026-10-20): HouseholdBalance's rule at the auction's own yield - HOUSEHOLD_PAPER_APPETITE of the issue for each unit of yield over the deposit rate - out of savings past the cushion and ne... |
| 334 | 3 | `public static double householdsAt(double y, Bidders b, Ask a)` | The households' bid for this paper at y: the rule above with the cap read in money, not face (REV-ASH4-A). |
| 339 | 3 | `public static double householdsAt(double y, Bidders b, Ask a, Cap cap)` | ...for a sale under this cap: the dearest a unit of face may cost read up to its ceiling (and to y, past it). |
| 344 | 5 | `private static double householdsAt(double y, Bidders b, Ask a, Dearest dearest)` | ...a unit of face costing what this reading of the dearest price says at y. |
| 351 | 5 | `private static double householdsAt(double y, Bidders b, double face, double cashPerFace)` | D32's bid out of the spare's share in one issue, that share in face at this much money a unit of face. |
| 376 | 3 | `public static double dearestPerFaceAt(double y, Ask a, double ceiling)` | What a unit of face may cost the households at yield y, as their bid reads it (REV-ASH4-A): the dearest price per 100, over 100 and never under 1, that the sale could strike at y or at any stop above it up to the ceil... |
| 398 | 94 | **type** `static final class Dearest` | THE DEAREST A UNIT OF FACE MAY COST (REV-ASH4-A). |
| 415 | 5 | `private Dearest(Ask ask, double[] from, double[] most)` _(in Auction.Dearest)_ |  |
| 421 | 31 | `static Dearest of(Ask a, double ceiling)` _(in Auction.Dearest)_ |  |
| 466 | 7 | `static Dearest of(Ask a, double ceiling, double money)` _(in Auction.Dearest)_ | Read only where the cap can bind (AP10, 2026-12-01): IN_FACE when this much money buys the whole issue at any price the table could hold. |
| 475 | 7 | `static double dearestBound(Ask a)` _(in Auction.Dearest)_ | What a unit of face may cost at most, at any yield from fair up (of()'s bound); infinite where nothing bounds it. |
| 484 | 7 | `double at(double y)` _(in Auction.Dearest)_ | What a unit of face may cost at y. |
| 500 | 6 | `public static double firmsAt(double y, Bidders b)` | The businesses with idle cash (D33): OutwardInvestment's rule with the city's paper beside the deposit and the world - a share of their idle wealth, APPETITE per unit of what the paper pays over the better of the two,... |
| 515 | 7 | `public static double worldAt(double y, Bidders b)` | The world as hot money (D7): CapitalFlows' rule with the auction's yield as the city's rate - the stock it would hold at this excess return, less what is here, at ARRIVAL_SPEED. |
| 524 | 3 | `public static double bankAt(double y, Bidders b, double fair)` | The bank (spec 4.2), competitive: its whole room at fair plus what its funding needs past the curve, and nothing under that - a step, not a slope. |
| 529 | 3 | `public static Fill bidsAt(double y, Bidders b, Ask a)` | The four bids at one yield, for the paper on offer: what the screen's chart draws, the households read over the default cap's yields. |
| 534 | 3 | `public static Fill bidsAt(double y, Bidders b, Ask a, Cap cap)` | ...for a sale under this cap: the bids run() clears on. |
| 539 | 3 | `private static Fill bidsAt(double y, Bidders b, Ask a, Dearest dearest)` | ...the households reading a unit of face at what this reading of the dearest price says. |

### THE AUCTION (lines 543-683)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 10 | `public static double ceilingOf(Cap cap, Ask a, Bidders b)` | The highest yield the cap allows, as a yield. |
| 578 | 8 | `public static Result run(Ask a, Bidders b, Cap cap)` | Sell the ask to the bidders. |
| 592 | 4 | `static Result runInFace(Ask a, Bidders b, Cap cap)` | The sale on main's households' rule, their cap read in face - min(want, spare x share, face), with no money conversion. |
| 598 | 42 | `private static Result sale(Ask a, Bidders b, Cap cap, double ceiling, Dearest dearest)` | The sale, the households reading a unit of face at what this reading of the dearest price says. |
| 642 | 5 | `private static double[] flowsAt(Ask a, double coupon)` | The paper's payments per 100 of face at this coupon: its own schedule, or the amortizing shape, or a bullet. |
| 649 | 3 | `private static double priceAt(Ask a, double[] flows, double y)` | Those payments' value per 100 at yield y: on the ask's pricer with y over fair as the spread, or at y flat. |
| 654 | 3 | `private static boolean covered(double y, Bidders b, Ask a, Dearest dearest)` | Do the bids at this yield cover the issue, the households reading a unit of face at what the dearest price says? |
| 667 | 16 | `private static double couponFor(Ask a, double stop)` | The coupon the paper carries. |

### THE SCHEDULES, per 100 of face (lines 684-714)

| line | len | member | says |
|---:|---:|---|---|
| 693 | 6 | `public static double[] bulletPer100(double coupon, int months)` | A bill or a bullet bond: the coupon a month (a bill's is nothing) and 100 at the end. |
| 701 | 13 | `public static double[] amortizingPer100(double coupon, int years)` | An amortizing bond (MediumTermBond's shape): the principal in equal yearly slices, the coupon monthly on what is left. |

