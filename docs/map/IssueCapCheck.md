# IssueCapCheck.java - 956 lines · 32 methods · 6 constants · harnesses

`ham/citybuildersim/IssueCapCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> One issue of the city's paper takes at most a quarter of the households' savings past their cushion (ASH4-A; Jerus,
> 2026-11-29, "Yes cap for now"; docs/queue/ASH4-A.md, docs/queue/ASH4-notes.md).
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. A LARGE ISSUE TAKES AT MOST A QUARTER OF EACH CELL'S SPARE. Ashbourne's owner families, who held most of the deposits,
>      put 94% of their balance into one 30-year issue in a month on 0.9.223. Through the production sale and the production
>      settlement the households' fill is exactly Auction.MAX_SPARE_IN_ONE_ISSUE of their spare, every cell pays at most that
>      share of its own, the owners' share of their balance is far under what it was, no cell pays out of its cushion, and the
>      month's money audit closes.
> 
>   2. THE REST FALLS TO THE BIDDERS AFTER THE HOUSEHOLDS, AND THE SALE CLEARS OR FALLS SHORT AS BEFORE. What the households no
>      longer take, the firms, the world and the bank take pro rata at the stop (the stop is no lower than on the households' rule
>      before the cap). On the town the production sale of four times the spare is short on both rules (the bank's room is a fraction
>      of it): it sells what was bid at the ceiling, the households' part the capped one; a sale that clears, on the same bidders with
>      the room the issue needs, is read at the auction; and the central bank's auction share (CBK2) is struck on the face the market
>      bought, by Game's own arithmetic, with the audit closed.
> 
>   3. A SMALL ISSUE UNDER THE CAP READS AS ON MAIN, TO THE BIT. An issue whose face is under the cap at every yield is the same
>      sale, to the last digit, with the cap and without it.
> 
>   4. NOTHING HOLDS THE BID. The bidders are read from the cells and the ledger each time: after a sale, after a second sale
>      before the settle, and after the settle, the reading is the bare one, bit for bit; a reading held from before the
>      settle is not the one after it; and the bidders carry the share, so the screen's kept chart, which redraws when its
>      bidders record changes, sees it.
> 
>   5. THE CAP FIRES IN A PLAYED CITY. The playtest's city (LongPlaytest.probeTodayCity()) borrows nothing at home by itself in
>      twenty years, so the harness borrows for it in turn, small and large; its own rollover then sells the paper again as it falls
>      due. Every sale booked has the households' fill within the cap, no lower a stop and no more sold than on main's rule; the
>      sales (and quotes) the cap bound are counted and printed; and what the households pay at each, in money, is within the
>      share to the cent.
> 
>   6. THE CAP IS READ IN MONEY (REV-ASH4-A). The settle charges a unit of face at the price, and a reopening sells at the
>      market's price, over par where the line's coupon is over the yield (TreasuryDirect, "Reopenings"). On the town a line
>      opened at a tail over fair and reopened at fair sells over par: the households' fill is the share of their spare over
>      the price, what they are allotted and what each cell pays is at most the share of its spare to the cent, where the cap
>      read in face would have taken more. A new line, whose coupon the sale sets, can sell a little over par on the town's
>      curve; the households read a unit of face at the dearest the sale could strike at their bid's yield or above (Auction
>      .dearestPerFaceAt()), a bid that never falls with the yield, so on the town's bidders a new line of every
>      kind, at every stop from fair to fair plus MAX_TAIL, costs the households at most their share, and every one that clears
>      over fair stops at the lowest yield the bids cover (REV-ASH4-A's short look: no second sale, no stop overstated). Main's
>      rule, the reference here and in sections 1 to 5, is the cap read in face at a share of 1 (Auction.runInFace()); the rule
>      in money at a share of 1 is not main on paper sold over par, and is checked as that.
> 
>   7. A BUSINESS'S BOND AT ISSUE READS AS ON MAIN (the orchestrator, 2026-11-29). The cap is the city's auction's alone. On the town
>      the households' bid for a business's bond (BondMarket) is the rule of 0.9.226 to the bit at every yield, at many of them more
>      than the share a city's issue takes of their spare, and at issue they pay more than that share; the month's audit closes.
> 
> Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.

**Uses:** [Auction](Auction.md) (164), [Game](Game.md) (15), [MoneyAudit](MoneyAudit.md) (15), [HouseholdBalance](HouseholdBalance.md) (12), [AshbourneCheck](AshbourneCheck.md) (11), [DebtManager](DebtManager.md) (9), [Debt](Debt.md) (8), [Household](Household.md) (7), [HoldingsRules](HoldingsRules.md) (4), [CentralBank](CentralBank.md) (3), [BondMarket](BondMarket.md) (3), [YieldCurve](YieldCurve.md) (2), [LongPlaytest](LongPlaytest.md) (2), [AuctionTally](AuctionTally.md) (2), [FloatingRateNote](FloatingRateNote.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [PriceLevel](PriceLevel.md) (1), [OwnerHousehold](OwnerHousehold.md) (1), [GameFiles](GameFiles.md) (1), [LongTermBond](LongTermBond.md) (1), [Sectors](Sectors.md) (1)

## Sections

| line | section |
|---:|---|
| 109 | what a sale was run on, and what the ledger holds of it |
| 254 | 1. one large issue takes at most a quarter of each cell's spare |
| 325 | 2. the rest falls to the bidders after the households |
| 461 | 3. a small issue under the cap reads as on main, to the bit |
| 491 | 4. nothing holds the bid |
| 553 | 5. the cap fires in a played city |
| 683 | what each cell paid, against the share of its own spare |
| 724 | 6. a reopening over par: the cap is read in money |
| 900 | 7. a business's bond at issue reads as on main |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 68 | `IssueCapCheck.GRANULE` | `100 * PriceLevel.FACTOR` | The rounding every sale here is asked at, as the harnesses ask the treasury's bond: a hundred of today's money. |
| 71 | `IssueCapCheck.EXACT` | `1e-12` | How far past a share a cell's payment may be, relative: the settle's own arithmetic, which keeps the last digits. |
| 74 | `IssueCapCheck.CB_SHARE` | `.25` | The share of the face the market bought that the central bank bids at the auction in section 2 (CBK2's dial, set as CentralBankPaceCheck sets it). |
| 77 | `IssueCapCheck.BORROWS_IN_SPARES` | `{.25, 1, 4, 16 }` | What the played city borrows at home, in times the households' spare, one in turn each BORROW_EVERY months: under the cap's reach, at it, and past what the bids cover. |
| 80 | `IssueCapCheck.BORROW_EVERY` | `12` | The months between the played city's borrowings. |
| 83 | `IssueCapCheck.PLAYED_TO` | `240` | The month section 5 plays the playtest's city to, which keeps the section to a few minutes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 63 | `static int fails` |  |
| 64 | `static PrintStream out` |  |
| 65 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 896 | **type** `public class IssueCapCheck` | One issue of the city's paper takes at most a quarter of the households' savings past their cushion (ASH4-A; Jerus, 2026-11-29, "Yes cap for now"; docs/queue/ASH4-A.md, docs/queue/ASH4-notes.md). |
| 85 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 90 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 97 | 5 | `static void within(String label, double actual, double expected, double by)` | ...to an absolute figure (a cent of the money audit), not a share of it. |
| 103 | 5 | `static void quietly(Runnable r)` |  |

### what a sale was run on, and what the ledger holds of it (lines 109-253)

| line | len | member | says |
|---:|---:|---|---|
| 116 | 1 | **type** `record Sold(Auction.Bidders bidders, Auction.Result result, double allotFace, double allotCash)` | The production sale of a 30-year bond: the bidders the auction ran on and what it came to, and the households' allotment the sale booked. |
| 118 | 3 | `static Sold sell(Game g, double ask)` |  |
| 128 | 12 | `static double shortAsk(Game g, double spare)` | The ask the town's own bids cannot cover: four times the households' spare, doubled until a new 30-year issue of it, on the bidders the game would show the auction, is short at the default ceiling on the capped rule a... |
| 142 | 19 | `static Sold sell(Game g, double ask, Auction.Cap cap)` | ...at this cap on the yield (section 6 sells at fair: Cap.at(0), which is never under fair). |
| 163 | 5 | `static double pendingFace(Game g)` | The households' allotted face, on every piece of the city's paper still to settle (what Game.auctionBidders() nets off their spare, in cash). |
| 169 | 5 | `static double pendingCash(Game g)` |  |
| 175 | 4 | `static boolean anyPending(Game g)` |  |
| 181 | 8 | `static double bareSpare(Game g)` | The households' spare as Game.auctionBidders() reads it, rebuilt from the cells and the ledger in the same order of summation. |
| 190 | 3 | `static boolean sameBits(double a, double b)` |  |
| 194 | 3 | `static String pct(double x)` |  |
| 198 | 5 | `static double savingsInAll(HouseholdBalance hb)` |  |
| 205 | 11 | `static void othersAreFilledPro(Auction.Result r, Auction.Bidders b)` | The households first and in full, the other three pro rata to their bids at the stop (Auction.run()): each fill is its bid times one share. |
| 217 | 5 | `static void closes(Game g, String what)` |  |
| 223 | 30 | `public static void main(String[] args) throws Exception` |  |

### 1. one large issue takes at most a quarter of each cell's spare (lines 254-324)

| line | len | member | says |
|---:|---:|---|---|
| 255 | 69 | `static void section1() throws Exception` |  |

### 2. the rest falls to the bidders after the households (lines 325-460)

| line | len | member | says |
|---:|---:|---|---|
| 326 | 134 | `static void section2() throws Exception` |  |

### 3. a small issue under the cap reads as on main, to the bit (lines 461-490)

| line | len | member | says |
|---:|---:|---|---|
| 462 | 28 | `static void section3() throws Exception` |  |

### 4. nothing holds the bid (lines 491-552)

| line | len | member | says |
|---:|---:|---|---|
| 492 | 60 | `static void section4() throws Exception` |  |

### 5. the cap fires in a played city (lines 553-682)

| line | len | member | says |
|---:|---:|---|---|
| 556 | 1 | **type** `record Call(int month, Auction.Bidders bidders, Auction.Result result)` | An auction the played city ran, in its month, on its bidders. |
| 558 | 102 | `static void section5() throws Exception` |  |
| 662 | 3 | `static double perFace(Auction.Result r)` | What a unit of face may cost the households at this sale's stop, as their bid read it: the dearest the sale could strike there or above, up to its ceiling. |
| 667 | 4 | `static Auction.Bidders withBank(Auction.Bidders b, double room, double extra)` | These bidders with the bank's room and the funding it asks over fair set as given, the rest as they are. |
| 673 | 3 | `static Auction.Fill mainBidsAt(double y, Auction.Bidders b, Auction.Ask a)` | The four bids at y on main's households' rule, read in face (min(want, spare x share, face), no money conversion): main's own at a share of 1. |
| 678 | 4 | `static boolean bound(Call c)` | Whether the cap held the households' bid back at the stop of this auction: what they would have bid at it on main's rule is more. |

### what each cell paid, against the share of its own spare (lines 683-723)

| line | len | member | says |
|---:|---:|---|---|
| 686 | 37 | **type** `record Cells(Household[] cells, double[] savings, double[] cushions, double[] spares)` | The cells as they stood before a payment: savings, cushion and spare for paper, each cell's for every household of it. |
| 688 | 10 | `static Cells of(HouseholdBalance hb)` _(in IssueCapCheck.Cells)_ |  |
| 700 | 3 | `double paidSince(String what)` _(in IssueCapCheck.Cells)_ | What they paid since, in all; and the assertions that each cell paid at most the share of its spare to the cent, and none out of its cushion. |
| 705 | 17 | `double paidSince(String what, double share)` _(in IssueCapCheck.Cells)_ | ...and at this share of its spare at most: 1 for a business's bond, which the cap does not reach. |

### 6. a reopening over par: the cap is read in money (lines 724-899)

| line | len | member | says |
|---:|---:|---|---|
| 725 | 174 | `static void section6() throws Exception` |  |

### 7. a business's bond at issue reads as on main (lines 900-956)

| line | len | member | says |
|---:|---:|---|---|
| 901 | 48 | `static void section7() throws Exception` |  |
| 951 | 5 | `static double businessRule(BondMarket.Demand dm, double y)` | What the households bid for a business's bond at this yield on main 0.9.226 (BondMarket.Demand.households()): the paper's share of the issue offered, out of all their spare. |

