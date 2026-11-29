# ASH4-A notes - one issue takes at most a quarter of a household's spare

Brief: docs/queue/ASH4-A.md (Jerus, 2026-11-29, "Yes cap for now"). Cut from origin/main d5a283570 (0.9.224).

## 1. What was found

- **The households' bid for the city's paper** is `Auction.householdsAt(y, b, face)`: D32's
  `HOUSEHOLD_PAPER_APPETITE` (20, a fifth of the issue per point of spread over the deposit rate) of the issue, at most
  `b.householdSpare()` (savings past the cushion, `HouseholdBalance.spareForPaper()` less what earlier sales since the
  last settle have allotted them, `Game.auctionBidders`), at most the issue. The settle (`Game.householdsTakeTheirShare`)
  collects the allotment, at most the spare read fresh, pro rata to each cell's own spare (`HouseholdBalance.buyAtIssue`),
  so one aggregate cap of a share of the spare is the same share of every cell's spare.
- **No held figure on this path** (a read-only helper traced it). `Auction` is stateless; `Game.auctionBidders` is read
  fresh at every call; the allotment is the ledger (`Debt.allot*`), and the settle and `spareForPaper()` read the
  cells. The held readings nearby are not the city's paper's: AP8's known order (`OrderBook.bidsKnown`) and AP6's
  posting scope (`BondMarket`, `putBondFace`) hold the households' orders for the BUSINESSES' bonds, and the city's paper
  never goes through `OrderBook` (`BondMarket.java:41`: "Not the city's own paper"). The only kept picture of the bids,
  `FinancesScreen.AuctionChart`, redraws on `moved(result, bidders)` and calls `Auction.bidsAt` live; the cap rides in
  the bidders (below), so its key covers it. The brief's proof 4 premise (the auction's book held, the cap a writer) is
  not borne out; section 4 proves what is true instead (section 4 below).

## 1b. Reality, for the size (a research helper, 2026-11-29)

- Households hold little of their wealth in bonds: the Fed's Financial Accounts, all households, Q2 2026: debt
  securities 6.006T of 153.49T of financial assets, 3.9% (FRED HNODSAQ027S, TFAABSHNO); the Distributional Financial
  Accounts' top 1%: 2.216T of 53.67T, 4.1%, all of it government and municipal paper (FRED WFRBLT01008, WFRBLT01004,
  WFRBLT01009). The SCF 2022: 1.1% of families hold bonds directly, 6.4% savings bonds (Fed, "Changes in U.S. Family
  Finances from 2019 to 2022", Table 3). Statistics Canada's SFS 2023: bonds 28.2B of 2,504.6B of non-pension financial
  assets, 1.1%, 4.7% of what families hold as deposits (The Daily, 2024-10-29, Table 2). The ECB's HFCS 2021 tables
  could not be read (a PDF); its blog of 2026-09-15 says about 80% of euro-area households hold no shares, bonds or funds.
- Per-issue limits: the UCITS directive (2009/65/EC) Art. 54(1): a fund may hold up to 100% in one state's securities
  only if it holds "securities from at least six different issues, but securities from any single issue shall not
  account for more than 30% of its total assets"; Art. 52(3) caps one state issuer at 35%, Art. 52(1) any issuer at 5%.
  The US Investment Company Act s.5(b)(1)'s 75-5-10 test exempts government securities. FINRA Rule 2111 names
  "an overly concentrated position" without a number; advisers' rules of thumb (Fidelity: re-examine any position over
  5%) are about single stocks.
- At auction, individuals take little: "other investors" (banks, pension funds and individuals together) took about
  3-6% of US Treasury purchases, 2003-2012 (New York Fed, Liberty Street Economics, 2013-02).
- So a quarter of the spare in one issue is a ceiling just under the strictest real per-issue rule for government
  paper (UCITS's 30% of a fund in one issue), and well above what households typically hold. It should bind only on a
  large issue against a thin spare; where it binds often, D32's appetite is what is large, not the cap (Jerus's, D32).

## 2. What changed

- `Auction.MAX_SPARE_IN_ONE_ISSUE = .25`, the dial, with its sentence ("for now" is Jerus's: a later batch may restate it).
- `Auction.Bidders` carries it as a twelfth component, `spareInOneIssue`; the eleven-argument constructor every caller
  uses gives the dial, and `withSpareInOneIssue(share)` the same bidders at another share.
- `Auction.householdsAt`: `min(want, householdSpare * spareInOneIssue, face)`. D32's want (a fifth of the issue per point
  of spread over the deposit rate) is unchanged under it. At a share of 1 it is main's rule to the bit (`x * 1.0 == x`),
  and `x * .25` is exact too.
- `Game.auctionProbeForTest`: a harness's look at every auction `runAuction` runs, with the bidders it ran on. It is null
  in play, a field like `settleProbeForTest`.
- The javadoc of `HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE` names the cap (comment only).
- Harnesses: `IssueCapCheck` (new, in `AllChecks`, `docs/tree.md`); `AuctionCheck` 1 and `HoldersCheck` 9 restated.
- No save field and no `SAVE_FORMAT` bump: the dial is a constant, and `Bidders` is never saved (`AuctionTally` saves
  its fourteen figures, not the bidders). No screen changes: no text in `ui/` describes the households' bid. The chart
  of the bids calls `Auction.bidsAt` live.

## 3. The calls

- ★1 **The city's paper only.** The cap is D32's bid at the city's auction, as the brief's rule and its five proofs
  are. A business's bond (`BondMarket`) is not capped here. At issue the households take at most their spare and at
  most half the issue (`MAX_HOUSEHOLD_PAPER_SHARE`), and their later orders close the gap at `OUT_SPEED` a month.
  Recommended to the orchestrator: if a business issue is ever seen taking most of a household's spare, the same dial
  could go on `BondMarket`'s at-issue take, a one-line change. Not queued, since nothing has shown that case.
- ★2 **The cap rides in the bidders**, so a harness calls the rule before ASH4-A (`withSpareInOneIssue(1)`) rather than
  copying its formula. The kept chart of the bids is keyed on the bidders record, so it sees the share.
- ★3 **One issue is one auction.** A second sale before the settle bids against the spare the first left, because
  `Game.auctionBidders` nets the allotments still pending. Two sales in a month take 1 - 0.75^2 = 43.75% of the spare
  (section 4(d): 954k of 3,817k after 1,269k of 5,077k). Over the months a household can still build a large holding of
  the city's paper, a quarter of its spare at a time. That is not a cap on holdings: Jerus's question was about one issue.
- ★4 **The cap is read in face**, as D32's spare always was at the auction (`min(want, spare, face)` on main). So the
  cash a cell pays is the cap times the price per unit of face. It is under the cap at a discount or near par: a new
  line's coupon rounds down, and a bill sells at a discount. On the fixture a cell paid 24.8% at 0.9925 a unit. It is
  over the cap by the premium only at a reopening priced over par. Reading the cap in cash at every yield would make the
  households' bid jump with a new line's coupon steps, and the stop's bisection needs every bid non-decreasing in the
  yield (`Auction`, THE BIDDERS' RULES).
- ★5 **The settle is unchanged.** It collects the allotment, at most the spare read fresh, pro rata to each cell's own
  spare. If the spare moves between the sale and the settle, every cell pays the same share of its spare: the cap times
  the spare at the sale over the spare at the settle.
- ★6 **The brief's proof 4 premise is not borne out**: nothing on the city auction's path is held (section 1). Section 4
  proves what is true. Every reading after each writer (a sale, a second sale, the settle) is the bare one, bit for bit.
  A reading held from before the settle is not the bare one after it, so a holder would need the settle as its
  invalidation. The section has teeth: with `Game.auctionBidders`' spare held for a month and no invalidation (a scratch
  mutation, reverted), 3 lines go red, (b) and (c)'s two.
- ★7 **Proof 2 where the others have no room.** On ASH4's town the bank's room is 475k against a 20,308k issue, so the
  large sale was already short on main, at the default ceiling. With the cap it sells 1,754k where main sold 5,561k:
  nothing falls to anyone, and the sale is short by the households' difference, by the auction's own rule (short at the
  ceiling, sells what was bid). With the room the issue needs (section 2, at the auction), the bank takes exactly what
  the households gave up, at the same stop. In section 5's played city, whose bank is large, 0 of 115 sales cleared
  at a higher stop and 1 sold less (a short one).
- ★8 **Section 5 borrows for the city.** The playtest's city (`LongPlaytest.probeTodayCity`) sells no paper at home by
  itself in 240 months (169 quotes, 0 booked). The harness asks for 0.25, 1, 4 and 16 times the spare in turn, every 12
  months, and the city's rollover then sells the paper again as it falls due. That made 115 sales, 14 by hand and 101 by
  the rollover, and the cap bound 66 of them, and 195 of 336 quotes.
- The dial's size, 0.25, is Jerus's. It is kept, and checked against reality (above).

## 4. The checks

- **IssueCapCheck, 80 OK** (about 54 s; the sections take 9, 5, 5, 5 and 26 s).
  1. ASH4's town at m61. The households' spare is 5,077k, of which the owner families hold 4,817k (94.9%). A 30-year
     ask of four times the spare fills the households 1,269k, exactly a quarter. The rule before the cap fills them
     5,077k, all their spare: 92.7% of the owners' balance (94% on 0.9.223). After the production settle the owners
     paid 23.2% of their balance, and the most any cell paid was 24.8% of its spare. No cell paid out of its cushion,
     the cells' payments equal the settle's figure to the cent, and the next month's audit residual is 0.
  2. On the same kind of town, the sale is short on both rules (above, ★7). Each other bidder is filled at its bid at
     the stop times one share. Main's rule sells more by exactly the households' difference. At the auction, a sale with
     no bank room under a cap at fair is short and sells what was bid (1,269k against main's 5,077k). With the room the
     issue needs, it clears at 4.8338% on both rules, and the bank takes what the households gave up. The central bank's
     auction share (CBK2, opened at 25%) bid 438k of the 1,754k the market bought, by Game's own arithmetic. The
     households paid their 1,260k allotment out of a spare of 5,062k, and both months' audits close.
  3. A 318k issue against a cap of 1,269k: the result equals main's rule's, every double, and the households paid all
     103k they were allotted.
  4. Section 4 is as in ★6. The spare reads 3,817k after the sale and 2,884k after the settle, the bare reading both
     times. It fell 2,192k against 2,212k paid, because a cell's spare is its savings past the cushion times its
     debt-free share.
  5. As in ★8. Every booked sale has the households' fill within the cap (the largest exactly at it).
- **AuctionCheck** (168 s): two NEW reds, "thin savings cap them at savings past the cushion", were the old law. They
  are restated to the cap, with a line that the rule at a share of 1 still takes the whole spare. Its third red, "the
  played market covers the lineup serial", is main's, named to HT1-H.
- **HoldersCheck** (44 s): one NEW red, section 9's fixture premise ("the households the larger part"). The ask was 1.7
  purses, and the households now take only a quarter of a purse. It is restated to 1.7 times what one issue takes of the
  purse, so the households again hold 59% (202k of 344k at m62). The three reds left are main's, named to HT1-H in
  `known-reds.txt`. A fourth of main's, "...until it has none", is green here.
- **Green**: BuybackCheck, FloatLinkCheck, CallCheck, AskProceedsCheck, CapitalGainsCheck, DebtMoneysCheck, DeskCheck,
  SaveFileCheck, StepsCheck, WorksFinanceCheck, NewGameCheck, AshbourneCheck. These are every harness
  `docs/harnesses.md` lists against `Auction`, run one at a time (`-Dcbs.parallel=1`).
- **KeptCheck** timed out at 1,740 s on the laptop, with six builders running. It plays a 600-month city. Its verdict
  is the dry run's, on the gate box.
- The pick is ALL (`HouseholdBalance` has 53 readers, and `AllChecks` changed), so a dry run is owed.

## 5. For Jerus

- **The cap is yours "for now"** (`Auction.MAX_SPARE_IN_ONE_ISSUE`). Where it binds often, D32's appetite is what is
  large. Real households hold 1-4% of their financial assets in bonds, and individuals take a few percent of a
  Treasury auction. In section 5's played city, borrowing large, the cap bound 66 of 115 sales. D32, a fifth of the
  issue per point of spread, is yours; it is not changed.
- **A large issue in a town with a small bank now sells less.** On ASH4's town the 30-year ask of four times the
  households' spare raises 1,754k where it raised 5,561k, because the bank's room (its risk capital) cannot take the
  rest at the default ceiling.

## 6. For the manual

Not this batch's (no edition). For the next one, on the city's auction: "The households bid for the city's paper out
of their savings past the cushion: a fifth of the issue for each point it pays over their bank's rate, and never more
than a quarter of those savings in any one issue. What they do not take, the businesses, the world and the bank bid
for; a bank with little capital may leave a large issue short."
