# ASH4-A notes - one issue of the city's paper takes at most a quarter of a household's spare

Brief: docs/queue/ASH4-A.md (Jerus, 2026-11-29, "Yes cap for now"). Cut from origin/main d5a283570 (0.9.224); origin/main 023c5f865 (RES4, 0.9.225) merged in 6f6bfdaa8, d25256ea6 (ASH2, 0.9.226) in be31e44cb.
The orchestrator's ruling (a) of 2026-11-29: **the cap is on the city's paper alone.** The business half, which REV-ASH4-A's P1 2 had added, went out after its A/B (★1, section 7).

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
- **A business's bond at issue** (the review's, REV-ASH4-A P1 2): `BondMarket.Demand.households(y)` takes
  `min(householdSpare, share * offered)`, the paper's share of the bond offered, up to all of the households' spare in
  one issue. Its limit, `MAX_HOUSEHOLD_PAPER_SHARE`, is half of the issue's book, not a share of a household's savings.
  It reads so again (ruling (a)); whether it should be capped is ASH4-B's (section 7).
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
  It is read in one place, the city's auction, and says that a business's bond at issue has no such cap.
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
- **Taken out on ruling (a): the business half.** `BondMarket` is main's file (no diff to d25256ea6), and so are
  `BondCheck` and `CreditCrunchCheck`. IssueCapCheck 7 asserts it: the households' bid for a business's bond is main's
  rule to the bit over 321 yields, past the city's share of their spare at 294 of them, and it bought the bond.
- `Game.auctionProbeForTest`: a harness's look at every auction `runAuction` runs, with the bidders it ran on. It is null
  in play, a field like `settleProbeForTest`.
- The javadoc of `HouseholdBalance.MAX_HOUSEHOLD_PAPER_SHARE` names the city's cap in money, and that a business's bond
  has none (comment only).
- Harnesses: `IssueCapCheck` (new, seven sections, in `AllChecks` and `docs/tree.md`). Restated to the cap: `AuctionCheck` 1
  and `HoldersCheck` 9. Mended: `CentralBankCheck` 10's fixture (section 4).
- No save field and no `SAVE_FORMAT` bump: the dials are constants, and `Bidders` is never saved (`AuctionTally` saves
  its fourteen figures, not the bidders). No screen changes: no text in `ui/` describes the households' bid. The chart
  of the bids calls `Auction.bidsAt` live.

## 3. The calls

- ★1 **The city's paper only (ruling (a), 2026-11-29).** The first build capped the city's paper only, as the brief's
  finding and five proofs read. REV-ASH4-A's P1 2 read Jerus's question ("one bond issue") as naming no issuer, and the
  orchestrator took it, so a business's bond at issue was capped too. The first dry run's A/B showed that half costs
  small towns their building (section 4; Village1900Check's two lines were red by it), and Jerus's "Yes cap for now" was
  asked about the city's finding. So it went out, and BondMarket reads as on main to the bit (IssueCapCheck 7). Whether
  a business's bond should be capped is queued as ASH4-B, a question for Jerus (section 7).
- ★2 **The cap rides in the bidders.** The kept chart of the bids is keyed on the bidders record, so it sees the share.
  Main's rule is `Auction.runInFace` at a share of 1 (`withSpareInOneIssue(1)`), a call into the model rather than a
  copy of its formula, and main's sale to the bit on any paper. The rule in money at a share of 1 is main's on paper at
  par or under, and not on paper sold over par (the short look's P1 3; IssueCapCheck 6 checks it as that).
- ★3 **One issue is one auction.** A second sale before the settle bids against the spare the first left, because
  `Game.auctionBidders` nets the allotments still pending. Two sales in a month take 1 - 0.75^2 = 43.75% of the spare
  at most (section 4(d): 958k of 3,835k after 1,265k of 5,094k in face; 2,218k of 5,094k paid, 43.5%). Over the months a
  household can still build a large holding, a quarter of its spare at a time. That is not a cap on holdings: Jerus's
  question was about one issue.
- ★4 **The cap is read in money (taken, REV-ASH4-A P1 1).** The settle charges a unit of face at its price, so a cap in
  face let a reopening sold over par take more than the share. A reopening on the town at 1.1626 a unit would have
  taken 29.1% of the spare; it takes 25.0% (IssueCapCheck 6). Reopenings are real (TreasuryDirect, "Reopenings": a
  reopened issue sells at the market's price, often over par). The bid reads the dearest price the sale could strike
  at its yield or above: for a reopening and a bill, the price at its own yield, as the review asked; for paper whose
  coupon the sale sets, the `Dearest` table (section 2). The cells pay the allotment, which is the fill at what a unit
  of face raised (the proceeds over the face sold, the price less the fee's part), so they pay at most the share.
- ★5 **The settle is unchanged.** It collects the allotment, at most the spare read fresh, pro rata to each cell's own
  spare. If the spare moves between the sale and the settle, every cell pays the same share of its spare: the cap times
  the spare at the sale over the spare at the settle. In section 2 the spare fell 1.5% in the month (5,094k to 5,019k),
  so the allotment, 24.7% of the spare the sale read (a hair under the quarter, ★11), was 25.1% of the spare at the
  settle. The cap is on the bid: an auction's allotment binds, and the buyer pays what it was allotted.
- ★6 **The brief's proof 4 premise is not borne out**: nothing on the city auction's path is held (section 1). Section 4
  proves what is true. Every reading after each writer (a sale, a second sale, the settle) is the bare one, bit for bit.
  A reading held from before the settle is not the bare one after it, so a holder would need the settle as its
  invalidation. The section has teeth. With `Game.auctionBidders`' spare held for a month and no invalidation (a scratch
  mutation, reverted), 7 lines went red: section 4's (a), (d), (b) and (c)'s two, and two in section 6, whose reopening
  reads a spare held from earlier in its month. (That run was on the model with the business half in. The narrowing
  touched none of those lines, and the mutation was not run again.)
- ★7 **Proof 2 where the others have too little room.** On ASH4's town the bank bids 920k at the ceiling against a
  20,378k issue and nobody else but the households bids there, so the large sale is short on both rules at the default
  ceiling. With the cap it sells 2,186k where main's rule sells 6,015k. Nothing more falls to anyone: the sale is short
  by the households' difference, by the auction's own rule (short at the ceiling, it sells what was bid). With the room
  the issue needs (section 2, at the auction), it clears at 4.7017% on both rules, and the bank takes exactly what the
  households gave up. In section 5's played city, 5 of 115 sales cleared at a higher stop than on main's rule, and 15
  sold less (15 were short).
- ★8 **Section 5 borrows for the city.** The playtest's city (`LongPlaytest.probeTodayCity`) sells no paper at home by
  itself in 240 months. The harness asks for 0.25, 1, 4 and 16 times the spare in turn, every 12 months, and the
  city's rollover then sells the paper again as it falls due. That made 115 sales, 14 by hand and 101 by the rollover.
  The cap bound 53 of them, and 133 of 310 quotes. 42 sold over par, the dearest at 1.0000 a unit to four places, and
  the 53 the cap bound each cost the households at most their share in money (the least 99.9% of it, ★11).
- ★9 **The town is the merged head's.** Every figure here is ASH4's town at m61 on the narrowed model (main 0.9.227
  merged): the households' spare is 5,094k, the owners' 4,834k of it (94.9%). With the business half in it read 4,731k.
- ★10 **The chart draws the default cap's bid.** The chart calls `bidsAt(y, bidders, ask)`, which reads the dearest a
  unit may cost up to the default cap's ceiling. For a sale at the default cap that is the sale's own bid, exactly. For
  a sale under another cap, on paper whose coupon the sale sets and where the cap binds, the households' curve on the
  chart reads a different range than the sale did, by a fraction of a percent. Passing the cap to the chart is a
  screen change (UX2's).
- ★11 **A hair under the share, on paper whose coupon the sale sets.** The households name their face from the dearest
  price over the yields above their bid, so where the share binds they pay a little under it: on a new bond line or a
  linker by up to the price's fall within one coupon step, on an amortizing bond or a floater by up to `DEAREST_BAND`
  times the annuity. Over section 6's 1,638 sales that held them to the share, they paid at least 96.8% of it on a new
  bond line or linker and 99.7% on an amortizing bond or floater; in section 5's city at least 99.9%, and on section 1's
  30-year line 24.7% of the spare for 25%. A reopening and a bill at par or over pay the share exactly (under par, ★12).
- ★12 **Under par the cap reads the face.** `dearestPerFaceAt` is never under 1, so paper sold under par is capped at a
  quarter of the spare in face, and the households pay less than a quarter in money: 15.6% at a price of 62.44 (AUTO2
  seed 10's 228-month bond at m131, face 1,622, 1,013 of a spare of 6,490). It errs on the small side, never over the
  share; `Auction`'s `householdsAt` javadoc says so. Letting a discount up to the share in money would be another change.
- The dial's size, 0.25, is Jerus's. It is kept, and checked against reality (above).

## 4. The checks

- **IssueCapCheck, 123 OK** (about 70 s on the laptop), on ASH4's town (★9), on the narrowed model with main 0.9.227
  merged.
  1. ASH4's town at m61. The households' spare is 5,094k, of which the owner families hold 4,834k (94.9%). A 30-year
     ask of four times the spare sells 2,186k at 5.4517% and fills the households 1,265k: the quarter of the spare at
     the dearest a unit may cost there, 1.006488 (it struck 0.995369). Main's rule (`runInFace`) fills them 5,094k,
     all their spare: 93.0% of the owners' balance (94% on 0.9.223). After the production settle the owners paid 23.1%
     of their balance, and the most any cell paid was 24.7% of its spare, at 0.9952 a unit. No cell paid out of its
     cushion, the cells' payments equal the settle's figure to the cent, and the next month's audit residual is 0.
  2. The sale is short on both rules (★7). Each other bidder is filled at its bid at the stop times one share, and
     main's rule sells more by exactly the households' difference. At the auction, a sale with no bank room under a cap
     at fair is short and sells what was bid (1,274k against 5,094k). With the room the issue needs, it clears at
     4.7017% on both rules, and the bank takes what the households gave up. The central bank's auction share (CBK2,
     opened at 25%) bid 546k of the 2,186k the market bought, by Game's own arithmetic. The households paid their
     1,259k allotment, 24.7% of the spare the sale read, and both months' audits close. One line is restated here: "at
     most the share of their spare at the settle" held on the first town by luck. It now reads the spare the sale read
     (★5).
  3. A 321k issue against a cap of 1,274k: the result equals main's (`runInFace` at a share of 1), every double, and so
     does the rule in money at a share of 1, which does not bind on it either. The households paid all 96k they were
     allotted.
  4. As in ★6. The spare reads 3,835k after the sale and 2,897k after the settle, the bare reading both times. It fell
     2,198k against 2,218k paid, because a cell's spare is its savings past the cushion times its debt-free share.
  5. As in ★8. Every booked sale has the households' fill within the cap, and within the share in money to the cent.
     Against main's rule on the same bidders, 421,065k sold against 440,650k.
  6. The premium reopening. A new 30-year line sold 2,186k at 5.4517% (fair 4.4517%), at a coupon of 5.375%, and
     settled. Reopened at fair, 4.4177%, it sells at 1.1626 a unit. The households' fill is 827k of face, the share of
     their spare over the price, and they were allotted 961.41k, the fill at what a unit of face raised, to the cent.
     Read in face, the cap would have allotted 962k of face, 1,118k in money, 29.1% of their spare. At the settle every
     cell paid at most the share of its own spare to the cent (the most 25.0%), none out of its cushion, and the total
     matched to the cent. Main's rule (in face, the whole spare) fills them 3,846k of face, 4,472k in money, 116.3% of
     their spare; the rule in money at a share of 1, which is not main here, 3,308k of face, 100.0%. The section checks
     main's fill exactly and the money rule's as that, not as main's. Then the scan: 28 new lines (fourteen kinds and
     terms: six bonds, four amortizing, two floaters, two linkers; each at its own face and at four times the share,
     sold with the bank's room to clear it), each at 81 stops from fair to fair plus `MAX_TAIL`. With nobody bidding,
     the dearest is the 50-year bond, at 1.011548 a unit at 5.5013% (fair 4.6013%). On the town's bidders 812 of the
     sales sold over par, and in 527 of them the bid read in face would have cost more than the share. On every one the
     fill costs at most the share, the most exactly 100.0% of it. 1,638 sales held the households to the share (★11),
     and 499 cleared over fair: each at the lowest yield the bids cover, a bid two `STOP_TOLERANCE`s under the stop
     falling short. On every line, over 321 yields, the households' bid never falls as the yield rises, the dearest a
     unit may cost never rises, and it is never under what the sale would strike a unit at.
  7. A business's bond at issue has no such cap. Real Estate's bond on the town, 5,094k of 20,376k offered, struck at
     4.8250%: the households' bid is main's rule at every one of 321 yields to the bit, past a quarter of their spare
     (1,274k) at 294 of them. They paid their bid times the fill to the cent: 5,094k, 100.0% of their spare, each cell
     at most its own spare and none out of its cushion. The month after closes. **Teeth:** under the capped
     `BondMarket` of 33b2108b8 (compiled into its own folder), section 7 reads two lines red: the bid to the bit, and
     more than the city's share.
- **AuctionCheck**: green. The first build restated section 1's two thin-savings lines to the cap, with a line that the
  rule at a share of 1 still takes the whole spare. "The played market covers the lineup serial" (HT1-H) is green here.
- **BondCheck and CreditCrunchCheck**: main's own files, green on the narrowed model.
- **HoldersCheck**: the first build restated section 9's fixture, the ask, to 1.7 times what one issue takes of the
  purse. The four reds left are main's (`gate.txt`, named to HT1-H in `known-reds.txt`).
- **FundCheck**: one red, "a limit posts at its limit", main's (`gate.txt`, HT1-H).
- **Named harnesses on the narrowed model**, one at a time (`-Dcbs.parallel=1`), on 0.9.226 with the narrowing: `batch-check.sh` exit
  3, known reds only (HoldersCheck's four, FundCheck's one). 28 harnesses: IssueCapCheck, AuctionCheck, BondCheck,
  HoldersCheck, FundCheck, CreditCrunchCheck, Village1900Check, RateRuleCheck, and every harness `docs/harnesses.md` lists against `Auction` or
  `BondMarket` bar LongPlaytest, KeptCheck and CentralBankCheck: BankFailureCheck, CapitalGainsCheck, CurveCheck,
  FundLedgerCheck, LandCheck, MapCheck, MortgageCheck, ReadPathCheck, SaveFileCheck, SaveSlotCheck, StepsCheck,
  BuybackCheck, FloatLinkCheck, CallCheck, AskProceedsCheck, DebtMoneysCheck, DeskCheck, WorksFinanceCheck,
  NewGameCheck and AshbourneCheck.
- **On the merged head** (d9503d622, main 0.9.227 with BPM1): IssueCapCheck 123 OK, HoldersCheck (its four known), AuctionCheck,
  BondCheck, BondPremiumCheck, BankCheck, YoungBankCheck, CreditCrunchCheck and Village1900Check green. CentralBankCheck
  was matched by name and timed out at 1,740 s (about 70 min on the laptop): no FAIL before the timeout, which came in 21.
- **Village1900Check is main's reading again** (ruling (a) 2): 498 and 1,178 people at m60, 8.0 and 85.7 arrivals in
  months 56-60, 2 Manufacturing plants, the twin's cash 960.3, and section 2's lone household at 0.428 (the 0.506 and
  HG1's 0.451 are gone). Run under main's own model classes (`Auction`, `BondMarket`, `Game` and `HouseholdBalance` of
  d25256ea6, compiled into a folder of their own), its log differs from the batch's in 0 of 96 lines.
- **KeptCheck** in full (about 35 min, by hand with `AllChecks`'s flag `-XX:SoftRefLRUPolicyMSPerMB=0`): ALL OK with
  main's own file. The first dry run's red at section 80 was the business half's, so the mend went out.
- **CentralBankCheck** 1 to 10, in a copy that stops there (about 12 s): green with the mended fixture. The note is sold
  where main sells it, after section 8's reform and before the save, so it is unsettled in the legacy save (REV-ASH4-A's
  P1). The fixture first brings the bank back into business (its exit equity, plus `NOTE_ROOM` least issues of room at
  `Bank.RISK_CITY`), so it bids for the note. The section asserts the note is sold and unsettled at the save
  (534.5 there), that the loaded city owes what the sale left unsettled, that it settles in the next month (nothing owed,
  nothing unsettled, its holders holding all of it), and keeps the runoff and the audits. With main's own
  fixture on the narrowed model it is red (2 lines: "fixture: the city carries a note", "...and runs its note off"), so
  the city's cap is the cause and the mend stays. Sections 11 on play fresh Games; the merged head's run reached section 21 with no FAIL, and the dry run owes the rest.
- **On the merges with 0.9.229, 0.9.233 and 0.9.235** (afe980625, e91a861e4, 1ab49d6c0; no line of the batch's touched, the
  model's lines those bring are MKR1's, HBS1's and WM1's): IssueCapCheck and AuctionCheck green, HoldersCheck main's 4
  known reds, on each; BankRulesCheck green on the last.
- **LongPlaytest** is the dry run's, on the gate box.
- The pick is ALL (`HouseholdBalance` has 53 readers, and `AllChecks` changed), so a dry run is owed.
- **The ensemble that counts (ASH4-A-5)**, on the gate box on 1ab49d6c0 (main 0.9.235, WM1, merged), scored against
  `docs/ensemble/0.9.235.md`: 80 of 80 runs, **PASS, hard 10 of 10, 24 of 26 criteria** (one retired; AUTO2 A2, the longest
  spell of yoy over 10%, fails on both, HIGH R2 goes PASS to FAIL, an info row: .33 points for .63, against .50). **M1 0 and
  F1 0 in every policy.** Committed as `docs/ensemble/ASH4-A.md`. Every column of the 80 runs but the findings
  is ASH4-A-4's (0 of 80 differ), so the figures below are this run's too: the finding is what WM1 moved.
- **The run before it (ASH4-A-4)**, on the gate box on d498d7fd0 (main 0.9.229 merged), scored against
  `docs/ensemble/0.9.228.md` (0.9.229, UX2, moves no model line): 80 of 80 runs.
  - **M1** 0 in every policy, **T1** 16 of 16, **T2** passes in every policy. The verdict line reads **FAIL, hard 6 of 10**,
    and F1 is the whole of it: 0.9.228's AUTO2, ZERO_SLACK, SHOCK and HIGH read 0 where this reads 1 of 16 each, one event,
    seed 13 at m200, the same as ASH4-A-3's. (ZERO_HOT is at its baseline's count, 2: seeds 3, m204, and 15, m82.)
  - **Shown to be WM1's line, by the same replay on this head** (the laptop, 0 cells differing from the box's rows: AUTO2 13 to
    m206, 15,990 cells, ZERO_HOT 15 to m90, 6,942, ZERO_HOT 3 to m210, 16,302). With WM1's audit (`CentralBank` and
    `LongPlaytest` of origin/batch/WM1) none of the three reads a finding. WM1's own runs on 0.9.228 read F1 0 of 80
    (f97e372bd). So F1 reads FAIL here only because WM1 is not on main yet.
  - **Info changes**: SHOCK K2 FAIL to PASS, HIGH R2 PASS to FAIL (.33 points for .63, against a line of .50).
  - **Bank failures 174 against 159** (AUTO2 61 and 55, ZERO_SLACK 36 and 28, ZERO_HOT 18 and 24, SHOCK 30 and 26, HIGH 29 and
    26). Counted once, 81 against 79; episodes 15 against 16 before m600, 34 against 33 in AUTO2, 47 against 47 in all
    (sign-flip p .96). **So the 187 against 146 of ASH4-A-3 is gone here.** It reads as noise: MKR1 alone, which moves the
    markets' last digits, moved the baseline itself from 70 to 79 counted once (146 to 159), and AUTO2's median population
    from 7.84M to 6.98M, as much as the population gap ASH4-A-3 read (7.07M).
  - **Final populations** (medians; by seed against 0.9.228's): AUTO2 6.83M for 6.98M (up 9, down 7, median ratio 1.02),
    ZERO_SLACK 4.90M for 5.06M (8 and 8, 1.00), ZERO_HOT 15.9k for 17.4k (6 and 9, .92), SHOCK 160k for 166k (5 and 11, .90),
    HIGH 71.1k for 71.2k (5 and 10, .89). SHOCK and HIGH are the same run to m600, so mostly one sample; a sign test on
    either is past .2. One seed takes off late (AUTO2 seed 1 reaches 40,000 people at m1168, the last at 0.9.228 m804;
    0.9.226 had m1234), so SHOCK and HIGH of that seed read 9.1k and 8.7k.
- **The earlier one (ASH4-A-3)**, on the gate box on 41cd9e220 (main 0.9.227, with BPM1, merged), scored
  against `docs/ensemble/0.9.227.md`: 80 of 80 runs, **PASS, hard 10 of 10, 25 of 26 criteria** (one retired; AUTO2 A2,
  the longest spell of yoy over 10%, fails on both).
  - **M1** 0 in every policy. **T2** passes in every policy. HIGH R2 goes FAIL to PASS.
  - **F1 is at the baseline's counts, not at 0**, and passes by "at most the baseline's": AUTO2, ZERO_SLACK, SHOCK and HIGH 1 of
    16 each, ZERO_HOT 2 of 16, all "the window lent beyond eligible collateral after haircuts", WM1's finding. The four
    policies' one is one event, seed 13 at m200 (one path before they diverge), where fx went from 1.0710 to 1.1205. The
    baseline's is seed 4 at m286, which is not here. ZERO_HOT's are seeds 3 (m213, where the path is the baseline's own
    to the bit, up to m272) and 15 (m82), the baseline's own two.
    **Shown to be WM1's line, by replay** (on the laptop, whose rows equal the box's: AUTO2 seed 13 to m206, ZERO_HOT 15
    to m90 and 3 to m220, in 0 of 15,990, 6,942 and 17,082 cells differing). With WM1's audit over the batch's model
    (`CentralBank` and `LongPlaytest` of 3c499a405, scratch classes) **none of the three reads a finding**, and seed 13
    without it reads m200's. At m200, read at the month's end, the window is 18,224.10 against a cap of 18,223.09, over
    by 1.01 with nothing deferred, 0.34 and 0.26 over at m201 and m202 and under at m203; it stands a hair under the
    cap (0.46, 0.44, 0.33) at m197-199. So the window was struck inside its cap and its collateral repriced under it
    afterwards, which is what WM1's audit judges. Which move repriced it (BPM1's notes trace theirs to the foreign
    debt's revaluation) was not instrumented here.
  - **Bank failures, cumulative, read higher than 0.9.227 in four policies of five**: AUTO2 61 against 47, ZERO_SLACK 38
    against 26, SHOCK 35 against 25, HIGH 34 against 25, ZERO_HOT 19 against 23; 187 against 146. AUTO2's final population
    is 7.07M against 7.84M. Info, not criteria. (The earlier reading, fewer failures in every policy, was ASH4-A-2 against
    0.9.226, with the business half in.)
  - **What the cap costs (why).** One pair, AUTO2 seed 10 (failures 1 on 0.9.227, 12 here), replayed to m160 on both
    models, every ensemble column reproduced. Figures in thousands; measured unless marked inference.
    1. **The bank buys what the households no longer buy, at the same yield.** The first parting is m131's sale (228
       months, face 3,823, 5.945%, 62.44 a 100): households 1,622 for 3,823 (1,013 paid for 2,387 in money), bank 2,194
       for 0, firms and world 7 for 0. m133's (3,865, 5.614%): households 1,564 for 3,442, bank 2,297 for 422. All 31
       sales on main to m160 and 30 here cleared at fair and none fell short. At m159: households 8,632 for 12,378, bank
       8,862 for 4,941.
    2. **The bank's room: about 2 points of capital ratio, and it never binds.** Equity is the same (983.3 for 983.2) and
       the weighted book 439.6 larger: .2039 for .2244 at m132, .193 for .225 at m146. Room in face 37.3k for 39.5k, then
       44.2k for 50.9k, past every issue. Net interest income over m132-159 is 545 for 543 (from the city 433 for 197,
       paid on deposits 573 for 448); desk income 1,202 for 1,560.
    3. **The treasury's interest is level.** m131's proceeds and rate are main's. Interest over m132-159 is 1,260 for
       1,244 (+1.3%), total debt 17,494 for 17,320, GDP 16,591 for 16,594, cash 111.2 for 106.4 at m132. From m146
       the paths part on something else (Wood Products opens on 5,389 of its cash, a month before main's on a 5,541 bank
       loan); that the households' freed spare funded its shares is inference.
    4. **187 for 146 is mostly one sample counted four times.** AUTO2, ZERO_SLACK, SHOCK and HIGH are the same run until
       m600, and 25 to 34 there is 36 of the 41. Counted once it is 83 for 70: +9 before m600, all repeats
       within 24 months of an earlier failure (the episodes are 17 for 17), +5 in AUTO2 after it, -1 elsewhere. AUTO2's
       episodes over all months are 35 for 26. Paired by seed AUTO2 rises in 9 and falls in 3 (sign p .15, Wilcoxon .14,
       sign-flip on the sum .56). Not significant; it leans up.
    5. **No mechanism was seen for the failures or the populations.** Paired, AUTO2 ends higher in 6 seeds and lower in 10
       (median ratio .94), ZERO_SLACK 7 and 9 (.94), ZERO_HOT 5 and 10 (.98), SHOCK 9 and 7 (1.04), HIGH 9 and 6 (1.01):
       not significant. In seed 10 the first failure is the same slump on both models (m184 here, m185 on main), the bank
       better capitalised here before it (.163 for .123 at m178); over AUTO2's 16 seeds its ratio at m130-200 is higher
       in 6 and lower in 8. The cap's one measured cost is the bank's thinner ratio. Chaos of the path is consistent with
       the rest and not proved; nothing after m160 was replayed.
  - **Final populations, medians against 0.9.227**: AUTO2 7.07M against 7.84M, ZERO_SLACK 5.01M against 5.23M, ZERO_HOT 16.4k
    against 16.5k, SHOCK 207k against 204k, HIGH 78k against 87k. The least, AUTO2's and HIGH's, are 90% of the baseline's,
    against T2's line of 75%.
- **The earlier ensembles do not stand.** ASH4-A (6f6bfdaa8, against 0.9.225's: 80 of 80, PASS, hard 10 of 10) and ASH4-A-2
  (427263b27, against 0.9.226's: FAIL, hard 9 of 10, by AUTO2 seed 4's WM1, which passed by name) both ran with the
  business half in. WM1's second reproduction, on 427263b27, is `docs/queue/WM1.md`'s.
- **The first dry run** (the gate box, on 48402e33e, pick ALL): exit 1 on lines of four harnesses, green on main 0.9.226.
  An A/B by scratch classes, one cap off at a time (`BondMarket` as on main, or the city's dial at 1) traced them.
  - **CreditCrunchCheck 4 and Village1900Check's two lines**: the business half's. Out with it, both are green on main's
    own files.
  - **KeptCheck 80**: green on the narrowed model with main's file, so it came with the business half.
  - **CentralBankCheck 10**: the city's cap, on a fixture whose bank is in resolution. Section 8's reform by a hundred
    leaves it there (`Bank.isInsolvent`), so it bids nothing (`Game.auctionBidders`) and the note hangs on the households.
    They bid 0.30 (a quarter of 1.20) and the firms 0.06, against a least issue of 1.29, whose floor a reform does
    not scale, so the sale books nothing. At a share of one the same sale booked its note. (This file said before that
    the bank had no room over `Bank.RISK_CITY`; it is in resolution.)
  - **Slips of mine in this diagnosis.** Several `javac`, `Where` and harness starts had no memory reading just before them
    (the readings around them were 76 to 84%). Probes ran beside a named KeptCheck. A run of mine was ended by a PID
    found afterwards in a listing of `java.exe`, matched by its three harness names, not captured when it started.

- **The dry run** (the gate box, e9e4ad9d0 with main 2006d58fe, run /home/jerus/cbs/runs/cbs-gate-ASH4-A-vgqHmopg, pick ALL):
  gate exit 0, suite exit 3 on known reds alone (CarCheck, DeathRecordCheck, DenominationCheck, FundCheck, GroundSkipCheck,
  HoldersCheck, HousingDoorCheck, InvestCheck, KeptCheck, OrderDoorCheck, PlanCheck, PriceLevelCheck, RailDrawCheck), unnamed.txt
  empty. CentralBankCheck is green in full, IssueCapCheck and AuctionCheck with it.

## 5. For Jerus

- **The cap is yours "for now"** (`Auction.MAX_SPARE_IN_ONE_ISSUE`), on the city's paper at its auction. Where it binds
  often, D32's appetite is what is large. Real households hold 1-4% of their financial assets in bonds, and individuals
  take a few percent of a Treasury auction. In section 5's played city, borrowing large, the cap bound 53 of 115 sales.
  D32, a fifth of the issue per point of spread, is yours; it is not changed.
- **It is read in money.** A reopening priced over par fills the households with less face, so they pay a quarter of
  their spare, not a quarter in face (29.1% on the town at 1.16 a unit). On a new line, whose coupon the sale sets,
  they pay a hair under the quarter (at least 96.8% of it, ★11).
- **A large issue where the others' room is short now sells less.** On ASH4's town the 30-year ask of four times the
  households' spare raises 2,186k of face where it raised 6,015k, because the bank's room cannot take the rest at the
  default ceiling.
- **What it costs, read on one pair of long runs (section 4).** The paper the households no longer buy goes to the bank
  at the same yield, and the one cost measured is its capital ratio, about 2 points thinner, its room never short; the
  treasury's interest is +1.3%. Bank failures read 174 against main's 159 (0.9.235's) (81 against 79 with the shared months
  counted once) and the long runs end at 6.83M for 6.98M in AUTO2: no different. (ASH4-A-3 had read 187 against 146, and
  7.07M for 7.84M, against 0.9.227; that gap reads as noise: MKR1's rounding alone moves AUTO2's median as much.)
- **The open question is ASH4-B's**: whether a business's bond at issue should be capped too (section 7).

## 6. For the manual

Not this batch's (no edition). For the next one, on the city's auction: "The households bid for the city's new bonds out
of their savings past the cushion: a fifth of the issue for each point it pays over their bank's rate. They never put
more than a quarter of those savings into any one issue of the city's, counted at the price they pay. What they do not
take, the businesses, the world and the bank bid for; a bank with little capital may leave a large issue short."

## 7. ASH4-B: whether a business's bond at issue is capped (queued, a question for Jerus)

Nothing waits on it. A business's bond at issue takes the households' paper's share of the issue out of all of their
spare: on ASH4's town Real Estate's bond took 5,094k, 100.0% of it, in one issue (IssueCapCheck 7), and half of an
issue's book is its own limit. REV-ASH4-A's P1 2 read "one bond issue" as naming no issuer; with the same quarter there,
and the city's cap in as well:

- **CreditCrunchCheck's seed 13 town** (its bank held at half its leverage band): 771 homes at m270 against 1,423
  without the business cap, and 1,088 households against 1,313. A small young town's spare is up to 34, and a firm's
  bond took all of it, so the cap slows building there.
- **Today's village twin** (Village1900Check): 1,072 people at m60 against 1,178, arrivals 34.4 against 85.7 in months
  56-60, 1 Manufacturing plant against 2, the twin's cash 698.2 against 960.3. The 1900 village grew (549 people against
  498), which was not traced.
- **Long runs do not end smaller**: the ensemble's final populations were not lower than main's (AUTO2 7.36M against
  6.77M), with both halves in (ASH4-A-2 against 0.9.226's).
- The cells' later orders for a business's bond (`postHouseholds`, closing the gap at `OUT_SPEED` a month) were never
  capped; a cap on them would be another question.
