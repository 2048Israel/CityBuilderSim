# IssueCapCheck.java - 833 lines · 26 methods · 6 constants · harnesses

`ham/citybuildersim/IssueCapCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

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
>      curve; Auction.run() reads its price at the stop and sells again at it, so on the town's bidders a new line of every
>      kind, at every stop from fair to fair plus MAX_TAIL, costs the households at most their share.
> 
>   7. A BUSINESS'S BOND TOO (REV-ASH4-A). Jerus's question was one bond issue, whoever issues it: on the town a business's
>      bond at issue (BondMarket) takes from the households at most the share of their spare, where the rule before the cap
>      took more, and each cell pays at most the share of its own; the month's audit closes.
> 
> Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.

**Uses:** [Auction](Auction.md) (116), [MoneyAudit](MoneyAudit.md) (15), [Game](Game.md) (14), [HouseholdBalance](HouseholdBalance.md) (14), [AshbourneCheck](AshbourneCheck.md) (11), [Debt](Debt.md) (8), [DebtManager](DebtManager.md) (8), [Household](Household.md) (7), [HoldingsRules](HoldingsRules.md) (4), [CentralBank](CentralBank.md) (3), [BondMarket](BondMarket.md) (3), [LongPlaytest](LongPlaytest.md) (2), [AuctionTally](AuctionTally.md) (2), [FloatingRateNote](FloatingRateNote.md) (2), [InflationLinkedBond](InflationLinkedBond.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (2), [PriceLevel](PriceLevel.md) (1), [OwnerHousehold](OwnerHousehold.md) (1), [GameFiles](GameFiles.md) (1), [YieldCurve](YieldCurve.md) (1), [LongTermBond](LongTermBond.md) (1), [Sectors](Sectors.md) (1)

## Sections

| line | section |
|---:|---|
| 105 | what a sale was run on, and what the ledger holds of it |
| 231 | 1. one large issue takes at most a quarter of each cell's spare |
| 298 | 2. the rest falls to the bidders after the households |
| 435 | 3. a small issue under the cap reads as on main, to the bit |
| 463 | 4. nothing holds the bid |
| 525 | 5. the cap fires in a played city |
| 632 | what each cell paid, against the share of its own spare |
| 668 | 6. a reopening over par: the cap is read in money |
| 778 | 7. a business's bond at issue |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `IssueCapCheck.GRANULE` | `100 * PriceLevel.FACTOR` | The rounding every sale here is asked at, as the harnesses ask the treasury's bond: a hundred of today's money. |
| 67 | `IssueCapCheck.EXACT` | `1e-12` | How far past a share a cell's payment may be, relative: the settle's own arithmetic, which keeps the last digits. |
| 70 | `IssueCapCheck.CB_SHARE` | `.25` | The share of the face the market bought that the central bank bids at the auction in section 2 (CBK2's dial, set as CentralBankPaceCheck sets it). |
| 73 | `IssueCapCheck.BORROWS_IN_SPARES` | `{.25, 1, 4, 16 }` | What the played city borrows at home, in times the households' spare, one in turn each BORROW_EVERY months: under the cap's reach, at it, and past what the bids cover. |
| 76 | `IssueCapCheck.BORROW_EVERY` | `12` | The months between the played city's borrowings. |
| 79 | `IssueCapCheck.PLAYED_TO` | `240` | The month section 5 plays the playtest's city to, which keeps the section to a few minutes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `static int fails` |  |
| 60 | `static PrintStream out` |  |
| 61 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 777 | **type** `public class IssueCapCheck` | One issue of the city's paper takes at most a quarter of the households' savings past their cushion (ASH4-A; Jerus, 2026-11-29, "Yes cap for now"; docs/queue/ASH4-A.md, docs/queue/ASH4-notes.md). |
| 81 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 86 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 93 | 5 | `static void within(String label, double actual, double expected, double by)` | ...to an absolute figure (a cent of the money audit), not a share of it. |
| 99 | 5 | `static void quietly(Runnable r)` |  |

### what a sale was run on, and what the ledger holds of it (lines 105-230)

| line | len | member | says |
|---:|---:|---|---|
| 112 | 1 | **type** `record Sold(Auction.Bidders bidders, Auction.Result result, double allotFace, double allotCash)` | The production sale of a 30-year bond: the bidders the auction ran on and what it came to, and the households' allotment the sale booked. |
| 114 | 3 | `static Sold sell(Game g, double ask)` |  |
| 119 | 19 | `static Sold sell(Game g, double ask, Auction.Cap cap)` | ...at this cap on the yield (section 6 sells at fair: Cap.at(0), which is never under fair). |
| 140 | 5 | `static double pendingFace(Game g)` | The households' allotted face, on every piece of the city's paper still to settle (what Game.auctionBidders() nets off their spare, in cash). |
| 146 | 5 | `static double pendingCash(Game g)` |  |
| 152 | 4 | `static boolean anyPending(Game g)` |  |
| 158 | 8 | `static double bareSpare(Game g)` | The households' spare as Game.auctionBidders() reads it, rebuilt from the cells and the ledger in the same order of summation. |
| 167 | 3 | `static boolean sameBits(double a, double b)` |  |
| 171 | 3 | `static String pct(double x)` |  |
| 175 | 5 | `static double savingsInAll(HouseholdBalance hb)` |  |
| 182 | 11 | `static void othersAreFilledPro(Auction.Result r, Auction.Bidders b)` | The households first and in full, the other three pro rata to their bids at the stop (Auction.run()): each fill is its bid times one share. |
| 194 | 5 | `static void closes(Game g, String what)` |  |
| 200 | 30 | `public static void main(String[] args) throws Exception` |  |

### 1. one large issue takes at most a quarter of each cell's spare (lines 231-297)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 65 | `static void section1() throws Exception` |  |

### 2. the rest falls to the bidders after the households (lines 298-434)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 135 | `static void section2() throws Exception` |  |

### 3. a small issue under the cap reads as on main, to the bit (lines 435-462)

| line | len | member | says |
|---:|---:|---|---|
| 436 | 26 | `static void section3() throws Exception` |  |

### 4. nothing holds the bid (lines 463-524)

| line | len | member | says |
|---:|---:|---|---|
| 464 | 60 | `static void section4() throws Exception` |  |

### 5. the cap fires in a played city (lines 525-631)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 1 | **type** `record Call(int month, Auction.Bidders bidders, Auction.Result result)` | An auction the played city ran, in its month, on its bidders. |
| 530 | 95 | `static void section5() throws Exception` |  |
| 627 | 4 | `static boolean bound(Call c)` | Whether the cap held the households' bid back at the stop of this auction: what they would have bid at it on main's rule is more. |

### what each cell paid, against the share of its own spare (lines 632-667)

| line | len | member | says |
|---:|---:|---|---|
| 635 | 32 | **type** `record Cells(Household[] cells, double[] savings, double[] cushions, double[] spares)` | The cells as they stood before a payment: savings, cushion and spare for paper, each cell's for every household of it. |
| 637 | 10 | `static Cells of(HouseholdBalance hb)` _(in IssueCapCheck.Cells)_ |  |
| 649 | 17 | `double paidSince(String what)` _(in IssueCapCheck.Cells)_ | What they paid since, in all; and the assertions that each cell paid at most the share of its spare to the cent, and none out of its cushion. |

### 6. a reopening over par: the cap is read in money (lines 668-777)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 108 | `static void section6() throws Exception` |  |

### 7. a business's bond at issue (lines 778-833)

| line | len | member | says |
|---:|---:|---|---|
| 779 | 54 | `static void section7() throws Exception` |  |

