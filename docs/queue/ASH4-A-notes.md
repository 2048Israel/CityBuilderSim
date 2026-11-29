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
- **A business's bond at issue** (the review's, REV-ASH4-A P1 2): `BondMarket.Demand.households(y)` took
  `min(householdSpare, share * offered)`, the paper's share of the bond offered, up to all of the households' spare in
  one issue. Its limit, `MAX_HOUSEHOLD_PAPER_SHARE`, is half of the issue's book, not a share of a household's savings.
  The bond sells at par, so the cap there is the same in face and in money.
- **The settle charges cash, the first build's cap was in face** (the review's, REV-ASH4-A P1 1). The ledger allots a
  unit of face at what it raised, so a reopening sold over par (1.20 a unit) let a quarter in face take 30% of the
  spare in money.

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
  It names both places it is read: the city's auction and a business's bond at issue.
- `Auction.Bidders` carries it as a twelfth component, `spareInOneIssue`; the eleven-argument constructor every caller
  uses gives the dial, and `withSpareInOneIssue(share)` the same bidders at another share.
- **The cap in money (REV-ASH4-A P1 1, remade on the short look).** The households' bid is `min(want, householdSpare *
  spareInOneIssue / dearestPerFaceAt(y, ask, ceiling), face)`. D32's want (a fifth of the issue per point of spread over
  the deposit rate) is unchanged under it. `dearestPerFaceAt` is what a unit of face may cost them at the bid's yield:
  the dearest price per 100, over 100 and never under 1, that the sale could strike at that yield or at any stop above
  it up to the ceiling. A household that limits its spend names its face from the dearest price it could pay, as a
  non-competitive bidder names a face amount and pays the stop's price (TreasuryDirect). It never rises with the yield,
  so the bid never falls with it, and one bisection finds the stop. At the stop it is at least the price struck, so the
  households pay at most their share. It is a pure function of the yield: no second sale, no fallback.
  - Paper whose payments are fixed before the sale (a reopening keeps its line's coupon; a bill pays none) costs its
    price at the yield itself, which falls as the yield rises: the review's own form.
  - Paper whose coupon the sale sets is read off a table built once a sale (`Auction.Dearest`), from fair to the
    ceiling. A new bond line's and a linker's bands are the coupon's own steps. Within one the coupon is fixed and the
    price falls with the yield, so each band's dearest is its coupon priced at its bottom, exactly. An amortizing bond's
    and a floater's coupon moves with the stop, so each `DEAREST_BAND`-wide band (an eighth of `COUPON_STEP`, a new
    dial) is bounded by its top's coupon priced at its bottom. A yield reads the dearest of its own band and every band
    above it.
  - **Why not the review's bound "from the coupon step".** A new line sells over par not because of the coupon's rounding,
    which rounds down, but because of the curve: priced at the zero curve plus the tail, a line whose coupon is the stop
    is worth more than par where the curve slopes (on ASH4's town, a new 50-year line at 1.0079 at fair plus
    `MAX_TAIL`). No bound follows from the step alone, and a dial would be a claim some curve could break. The table
    is the bound the curve gives, and costs a handful of pricings a sale (nine for a bond at the default cap).
- `householdsAt(y, b, ask, cap)` and `bidsAt(y, b, ask, cap)` are the bids a sale under that cap clears on. The
  three-argument forms, the screen chart's, read the default cap's range, so the chart is the sale's exactly at the
  default cap (★10).
- **Main's rule as the reference (the short look's P1 3).** `Auction.runInFace(ask, b, cap)` is the sale with the
  households' cap read in face, `min(want, spare x share, face)`, with no money conversion. At a share of 1 it is main's
  sale to the bit, for any paper. IssueCapCheck compares against it; the rule in money at a share of 1 is not main on
  paper sold over par, and is checked as that (section 6).
- **Taken out:** the first mend's re-sale loop (`run()`'s passes, `MAX_PASSES`, `SHARE_TOLERANCE`) and its fallback.
  The short look found it overstated the stop: within one coupon step the price falls, but the households stayed held
  at the higher earlier price. It also invented a short sale past its last pass. `run()` is again one sale; its pricing
  moved into `flowsAt` and `priceAt` with main's arithmetic.
- **A business's bond at issue (REV-ASH4-A, P1 2).** `BondMarket.Demand.households(y)` is `min(householdSpare *
  MAX_SPARE_IN_ONE_ISSUE, share * offered)`. The bond sells at par, so the cap in face is the cap in money. The book's
  ceiling, the yield past which no bid grows, is unchanged: past it the share is at its most, and the cap does not move.
- `Game.auctionProbeForTest`: a harness's look at every auction `runAuction` runs, with the bidders it ran on. It is null
  in play, a field like `settleProbeForTest`.
- The javadoc of `HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE` names the cap in money and the business issue (comment only).
- Harnesses: `IssueCapCheck` (new, seven sections, in `AllChecks` and `docs/tree.md`). Restated: `AuctionCheck` 1,
  `HoldersCheck` 9 and `BondCheck` 2.
- No save field and no `SAVE_FORMAT` bump: the dials are constants, and `Bidders` is never saved (`AuctionTally` saves
  its fourteen figures, not the bidders). No screen changes: no text in `ui/` describes the households' bid. The chart
  of the bids calls `Auction.bidsAt` live.

## 3. The calls

- ★1 **Every bond issue: the city's at its auction, a business's at issue (taken, REV-ASH4-A P1 2).** The first build
  capped the city's paper only, as the brief's five proofs read. The review read Jerus's question and the brief's rule
  ("one bond issue", "a household cell's bid for one issue") as naming no issuer. A business's bond at issue took
  `min(spare, share * offered)`, up to all of the spare. Its half-the-issue limit limits the issue's book, not a
  household's concentration. The same dial now caps `BondMarket`'s at-issue take, the one line this call named before
  (IssueCapCheck 7). The cells' later orders for a business's bond (`postHouseholds`, closing the gap at `OUT_SPEED` a
  month) are not capped: they build a holding over months, not one issue (★3).
- ★2 **The cap rides in the bidders.** The kept chart of the bids is keyed on the bidders record, so it sees the share.
  Main's rule is `Auction.runInFace` at a share of 1 (`withSpareInOneIssue(1)`), a call into the model rather than a
  copy of its formula, and main's sale to the bit on any paper. The rule in money at a share of 1 is main's on paper at
  par or under, and not on paper sold over par (the short look's P1 3; IssueCapCheck 6 checks it as that).
- ★3 **One issue is one auction.** A second sale before the settle bids against the spare the first left, because
  `Game.auctionBidders` nets the allotments still pending. Two sales in a month take 1 - 0.75^2 = 43.75% of the spare
  (section 4(d): 889k of 3,554k after 1,183k of 4,731k). Over the months a household can still build a large holding,
  a quarter of its spare at a time. That is not a cap on holdings: Jerus's question was about one issue.
- ★4 **The cap is read in money (taken, REV-ASH4-A P1 1).** The settle charges a unit of face at its price, so a cap in
  face let a reopening sold over par take more than the share. A reopening on the town at 1.1422 a unit would have
  taken 28.6% of the spare; it takes 25.0% (IssueCapCheck 6). Reopenings are real (TreasuryDirect, "Reopenings": a
  reopened issue sells at the market's price, often over par). The bid reads the dearest price the sale could strike
  at its yield or above: for a reopening and a bill, the price at its own yield, as the review asked; for paper whose
  coupon the sale sets, the `Dearest` table (section 2). The cells pay the allotment, which is the fill at what a unit
  of face raised (the proceeds over the face sold, the price less the fee's part), so they pay at most the share.
- ★5 **The settle is unchanged.** It collects the allotment, at most the spare read fresh, pro rata to each cell's own
  spare. If the spare moves between the sale and the settle, every cell pays the same share of its spare: the cap times
  the spare at the sale over the spare at the settle. In section 2 the spare fell 1.1% in the month (4,731k to 4,678k),
  so the allotment, a quarter of the spare the sale read, was 25.2% of the spare at the settle. The cap is on the bid:
  an auction's allotment binds, and the buyer pays what it was allotted.
- ★6 **The brief's proof 4 premise is not borne out**: nothing on the city auction's path is held (section 1). Section 4
  proves what is true. Every reading after each writer (a sale, a second sale, the settle) is the bare one, bit for bit.
  A reading held from before the settle is not the bare one after it, so a holder would need the settle as its
  invalidation. The section has teeth. With `Game.auctionBidders`' spare held for a month and no invalidation (a scratch
  mutation, reverted), 5 lines go red: (a), (d), (b) and (c)'s two, re-run on the new town.
- ★7 **Proof 2 where the others have too little room.** On ASH4's town the bank's room is 9,082k against an 18,926k
  issue, so the large sale is short on both rules at the default ceiling. With the cap it sells 10,273k where the rule
  before sold 13,821k. Nothing more falls to anyone: the sale is short by the households' difference, by the auction's
  own rule (short at the ceiling, it sells what was bid). With the room the issue needs (section 2, at the auction), it
  clears at 4.8167% on both rules, and the bank takes exactly what the households gave up. In section 5's played city,
  9 of 112 sales cleared at a higher stop than on the rule before, and 13 sold less (15 were short).
- ★8 **Section 5 borrows for the city.** The playtest's city (`LongPlaytest.probeTodayCity`) sells no paper at home by
  itself in 240 months. The harness asks for 0.25, 1, 4 and 16 times the spare in turn, every 12 months, and the
  city's rollover then sells the paper again as it falls due. That made 112 sales, 14 by hand and 98 by the rollover.
  The cap bound 60 of them, and 152 of 298 quotes. 40 sold over par, the dearest at 1.0000 a unit to four places, and
  each cost the households at most their share in money.
- ★9 **The town moved.** BondMarket's cap is in play from month one, so ASH4's town as played to m61 is not the town the
  first build measured. Its households' spare is 4,731k (it was 5,077k), the owners' 4,538k of it (95.9%), and the
  bank's room 9,082k (it was 475k). Every figure here is the new town's.
- ★10 **The chart draws the default cap's bid.** The chart calls `bidsAt(y, bidders, ask)`, which reads the dearest a
  unit may cost up to the default cap's ceiling. For a sale at the default cap that is the sale's own bid, exactly. For
  a sale under another cap, on paper whose coupon the sale sets and where the cap binds, the households' curve on the
  chart reads a different range than the sale did, by a fraction of a percent. Passing the cap to the chart is a
  screen change (UX2's).
- ★11 **A hair under the share, on paper whose coupon the sale sets.** The households name their face from the dearest
  price over the yields above their bid, so where the share binds they pay a little under it: on a new bond line or a
  linker by up to the price's fall within one coupon step, on an amortizing bond or a floater by up to `DEAREST_BAND`
  times the annuity. IssueCapCheck 6 and 5 print the least, HAIR_HERE. A reopening and a bill pay the share exactly.
- The dial's size, 0.25, is Jerus's. It is kept, and checked against reality (above).

## 4. The checks

- **IssueCapCheck, 115 OK** (about 110 s on the laptop, with other builders running), on ASH4's town as it now plays (★9).
  1. ASH4's town at m61. The households' spare is 4,731k, of which the owner families hold 4,538k (95.9%). A 30-year
     ask of four times the spare fills the households 1,183k, exactly a quarter. The rule before the cap fills them
     4,731k, all their spare: 92.8% of the owners' balance (94% on 0.9.223). After the production settle the owners
     paid 23.2% of their balance, and the most any cell paid was 24.9% of its spare, at 0.9952 a unit. No cell paid out
     of its cushion, the cells' payments equal the settle's figure to the cent, and the next month's audit residual is 0.
  2. The sale is short on both rules (★7). Each other bidder is filled at its bid at the stop times one share, and the
     rule before sells more by exactly the households' difference. At the auction, a sale with no bank room under a cap
     at fair is short and sells what was bid (1,183k against 4,731k). With the room the issue needs, it clears at
     4.8167% on both rules, and the bank takes what the households gave up. The central bank's auction share (CBK2,
     opened at 25%) bid 2,568k of the 10,273k the market bought, by Game's own arithmetic. The households paid their
     1,177k allotment, 24.9% of the spare the sale read, and both months' audits close. One line is restated here: "at
     most the share of their spare at the settle" held on the first town by luck. It now reads the spare the sale read
     (★5).
  3. A 298k issue against a cap of 1,183k: the result equals the rule before's, every double, and the households paid
     all 96k they were allotted.
  4. As in ★6. The spare reads 3,554k after the sale and 2,694k after the settle, the bare reading both times. It fell
     2,037k against 2,052k paid, because a cell's spare is its savings past the cushion times its debt-free share.
  5. As in ★8. Every booked sale has the households' fill within the cap, and within the share in money to the cent.
  6. The premium reopening. A new 30-year line sold 10,273k at 5.5667% (fair 4.5667%), at a coupon of 5.5%, and
     settled. Reopened at fair, 4.6364%, it sells at 1.1422 a unit. The households' fill is 780k of face, the share of
     their spare over the price. They were allotted 890.66k, the fill at what a unit of face raised: under the share
     (890.69k) by the fee's part. Read in face, the cap would have allotted 891k of face, 1,017k in money, 28.6% of
     their spare. At the settle every cell paid at most the share of its own spare to the cent (the most 25.0%), none
     out of its cushion, and the total matched to the cent. Then the scan: 14 new lines (six bonds, four amortizing,
     two floaters, two linkers), each at 81 stops from fair to fair plus `MAX_TAIL`. With nobody bidding, the dearest
     is the 50-year bond, at 1.007911 a unit at fair plus 0.99%. On the town's bidders, 295 of the sales sold over
     par, and in 294 of them the bid read at par would have cost more than the share. On every one the fill costs at
     most the share, the most exactly 100.0% of it.
  7. Real Estate's bond on the town, struck against the loan's price less the bond's costs (5.1559%). There the
     households want 31.6% of the issue: the rule before would bid 4,731k, all their spare, and the cap bids 1,183k.
     The book then strikes the coupon at 3.8881%, the lowest yield that fills the 1,183k bond, where the households'
     bid reaches the share. At issue the cells paid 1,183k, 25.0% of the spare, each at most the share of its own to
     the cent and none out of its cushion. The month after closes.
  The mutation for section 4 (★6) was re-run on the new town: 5 red.
- **AuctionCheck** (168 s): green. The first build restated section 1's two thin-savings lines to the cap, with a line
  that the rule at a share of 1 still takes the whole spare. The red of main's, "the played market covers the lineup
  serial" (HT1-H), is green here on the moved city.
- **BondCheck**: green. Section 2's two households' lines are restated to the cap: "...a point over it, the paper's
  rule" and "...never more than MAX_HOUSEHOLD_PAPER_SHARE of it, nor than MAX_SPARE_IN_ONE_ISSUE of their spare".
- **HoldersCheck**: the first build restated section 9's fixture, the ask, to 1.7 times what one issue takes of the
  purse. The three reds left are main's (`gate.txt`, named to HT1-H in `known-reds.txt`).
- **FundCheck**: one red, "a limit posts at its limit", main's (`gate.txt`, HT1-H).
- **Green**, one at a time (`-Dcbs.parallel=1`), 25 harnesses in all with the four above and IssueCapCheck. These are
  every harness `docs/harnesses.md` lists against `Auction` or `BondMarket`, bar LongPlaytest and KeptCheck:
  BankFailureCheck, CapitalGainsCheck, CurveCheck, FundLedgerCheck, LandCheck, MapCheck, MortgageCheck, ReadPathCheck,
  SaveFileCheck, SaveSlotCheck, StepsCheck, BuybackCheck, FloatLinkCheck, CallCheck, AskProceedsCheck,
  DebtMoneysCheck, DeskCheck, WorksFinanceCheck, NewGameCheck and AshbourneCheck. `batch-check.sh` exit 3: known reds
  only.
- **LongPlaytest and KeptCheck** are the dry run's, on the gate box. KeptCheck plays a 600-month city and timed out at
  1,740 s on the laptop with six builders running.
- The pick is ALL (`HouseholdBalance` has 53 readers, and `AllChecks` changed), so a dry run is owed.
- **The 80-run ensemble**, on the gate box against `docs/ensemble/0.9.224.md`: ENSEMBLE_HERE

## 5. For Jerus

- **The cap is yours "for now"** (`Auction.MAX_SPARE_IN_ONE_ISSUE`), now on every bond issue: the city's at its auction,
  and a business's at issue (the review's reading of your question). Where it binds often, D32's appetite is what is
  large. Real households hold 1-4% of their financial assets in bonds, and individuals take a few percent of a
  Treasury auction. In section 5's played city, borrowing large, the cap bound 60 of 112 sales. D32, a fifth of the
  issue per point of spread, is yours; it is not changed.
- **It is read in money.** A reopening priced over par fills the households with less face, so they pay a quarter of
  their spare, not a quarter in face (28.6% on the town at 1.14 a unit).
- **A large issue where the others' room is short now sells less.** On ASH4's town the 30-year ask of four times the
  households' spare raises 10,273k of face where it raised 13,821k, because the bank's room cannot take the rest at the
  default ceiling.

## 6. For the manual

Not this batch's (no edition). For the next one, on the city's auction and the bond market: "The households bid for a
new bond out of their savings past the cushion: for the city's paper, a fifth of the issue for each point it pays over
their bank's rate. They never put more than a quarter of those savings into any one issue, the city's or a business's,
counted at the price they pay. What they do not take, the businesses, the world and the bank bid for; a bank with
little capital may leave a large issue short."
