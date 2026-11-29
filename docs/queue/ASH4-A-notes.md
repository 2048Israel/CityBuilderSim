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

## Reality, for the size (a research helper, 2026-11-29)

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
