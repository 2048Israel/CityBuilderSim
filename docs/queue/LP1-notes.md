# LP1 - Banks selling loans: notes

Builder: Claude (Opus), batch/LP1 from main 1d854c312 (0.9.302). Brief: QUEUE.md's LP1 row and LP1-R (the retention
dial, LP1's own line), docs/studies/spec-credit-housing.md 2.5, 2.8, 2.9, 3, 5 C5/C6, 6 item 4, 7.

## On main before the batch
Nothing sells: a household loan stays on the bank's book from its advance to its last payment or its write-off. The
study's packages.py is the only model of a sale. HO4's notes leave the retention dial to LP1 (LP1-R).

## The design (decided at the start, 12-08)
- **A package** is one month's contract of a kind (HomeContracts: one month, kind, posted rate, amortization), or one
  month's new card credit, sold to one buyer: a share `s` of the contract's dollars first lent. Its performing balance is
  s x the city's dollars lent on the contract x what a dollar first lent owes (`Contract.owes`): read off the loans
  themselves each month, never a parallel schedule.
- **The pass-through, a month** (after the home market's month, statement 43): the holder is paid the scheduled
  interest on its share's opening balance less servicing (0.25% a year mortgages, 2% cards) and the scheduled principal
  (the bank advances what an owner in arrears has not paid, as a servicer does; the arrears stay the bank's).
  ★ Loans that leave a contract (a default, an estate, a leaver, a trade, a spare) take the holder's share with them
  into the home market's pool of loans for sale, by kind: the holders' claim on the pool is paid its share of what
  the pool settles (principal, the insured claims, interest collected) and bears its share of what is written off.
  So an insured shortfall reaches the holder as the treasury's claim (the city bears it) and an uninsured one as a loss.
- **Cards** have no vintages (one balance a cell): a card package is a share of the card book, paid its share of the
  book's interest and repayments and bearing its share of the charge-offs, for 24 months (the study's 1b), then
  bought back at par. A mortgage package is bought back at par when its contract's five-year term ends (the study's
  "the balance renews off the pool").
- **The price** (packages.py part 1, to the cent): the cash flows at the buyer's yield: the fund at the city's curve
  (DebtManager.curve()) at the package's average life plus the kind's spread, abroad at the world curve plus it.
  ★ Spreads: insured 0.20% (CMB purchases 12-29 bp, S23), uninsured 1.00%, cards 1.50%. Insured priced as guaranteed
  (recovery 100%); uninsured at 75% recovered, cards 5% (the study's).
- **When it sells:** the month's new loans of each kind, `OFFER_SHARE` of them less what it keeps (`RETENTION`, the
  Policy dial, 5%; insured packages keep nothing), at par or better, or below par when its capital rule binds
  (`lendingGrowthLimit()` finite). ★ OFFER_SHARE 0.5: the study's "sells half" row, between Canada's insured pools
  (about a third of mortgages) and the US agency share (64%, S22).
- **Buyers:** the fund by its rule (insured packages within FUND_SHARE 10% of its value, from its own cash) and by the
  player's hand (an order, any kind); abroad the rest (a financial inflow; the interest an income outflow; the
  principal a financial outflow; its losses a valuation change), through ForeignAccounts. Households later (C5).
- **The catch:** laxity lambda = the share of the kind's new loans sold over the last 12 months (net of what is kept).
  Card and uninsured approvals widen by LAX_VOLUME x lambda (30%: the uninsured tier's GDS and TDS, the card access);
  the loans made default LAX_PD x lambda more (25%): the uninsured default rate x (1 + LAX_PD x the book's lambda,
  each contract's taken when it was lent), the card hazard the same on the card book's turnover-weighted lambda.
  ★ Not built: the price fall's x(1 + 4 lambda): the game's defaults come from owners' cash, with no price-fall term
  to multiply. Buyers (uninsured, cards) price on the last 24 months' default rate against the last 120: from a
  quarter over they buy less, linearly to none at half over (packages.py part 2). Insured buyers never stay away.
- **The bank's book:** a sale takes the sold balance off the household book (and its weight) at once, books the gain
  or loss on sale as income, and refreshBank deducts every live package's balance and market claim after. The bank's
  dividend rule already holds its capital at its target over its weighted book, so a bank that sells holds little:
  the study's CAPITAL_ROOM needs no rule here (★).

## What was built, by slice (each reviewed as a stranger's diff)
- **A (Sonnet):** `LoanPackage`'s dials, kinds and pure price, mirroring packages.py; PackageCheck 1 (all 25 of part 1's
  and 1b's prices within half a cent, first run) and 5's rule. Review: nothing changed.
- **B1 (Sonnet; stopped at its turn limit as its checks began, the checks run by me):** `LoanPackage.Book` (the
  pass-through read off `HomeContracts`, the home market's pool, the sale, the buyers' memory, lambda by kind and by
  contract), `HouseholdBalance.lentByContract`, `HomeMarket`'s month tallies by kind (intake, defaults, interest
  collected, written off), `Bank.sellPackage`/`passToHolders` and four income lines appended (PACKAGE_GAINS,
  SERVICING, PASSED_INTEREST, PASSED_LOSSES, saved at the end of the month lines), `refreshBank` less what is sold,
  the fund's `buyPackages`/`receivePackages`/hand order and `Game.fundBuyPackages`, `ForeignAccounts`' month tallies
  and the stock held abroad, `MoneyAudit`'s four abroad lines on the bond market's pattern, `CreditRules.RETENTION`.
  Review changed: ★ an insured package's holders bear no loss at all (the NHA MBS timely-payment guarantee): a
  shortfall the insurer does not pay (a destroyed home, a loan with no title) is the bank's as issuer, not the
  holders' (the slice passed it on); the fund's hand buys only where the bank sells at all (par or better, or the
  capital rule binding), not at any price; the book, the fund's package sums and abroad's are redenominated with the
  bank's (the slice left the book out of `Bank.redenominate`).
- **B2 (Sonnet):** the card packages (a share of the card book for CARD_LIFE 24 months, bought back at par), the
  laxity's effects (the uninsured default rate on intake and the card arrears hazard x (1 + LAX_PD x laxity); the
  uninsured GDS/TDS limits and the card access widened by LAX_VOLUME x lambda, the access capped at 1), the bank's card
  allowance on the share of the card book it keeps (`Game.keptLossAllowance`), RETENTION's own line on Policy
  ("LOANS THE BANK SELLS"). Review: nothing changed. ★ `PolicyPreview` and `HousingView` show the unwidened terms (the
  rule as the player sets it, not the laxity the bank adds): a preview of the dial, not of the bank.
- **C (Sonnet):** the book saved whole (`DataSave.loanPackages`, beside HO1's contracts), the fund's package sums in its
  state's spare slots, abroad's stock at `PACKAGES_HELD_SLOT`; an old save loads with none; no format bump (2.9).
  SaveFileCheck's LP1 section on a city selling all three kinds to both buyers. Review changed: the book's "under a
  cent" was 0.01 in the books' thousands; it is the audit's cent (`MoneyAudit.CENT`). ★ A month's loss on a sale (a
  gain below zero) loads; any other negative figure refuses the book whole.
- **D1, D2 (Sonnet): PackageCheck 2, 3, 4, 5 played, 6, 7** on `SaveFileCheck.sellingCity` and twin cities that keep
  everything (RETENTION 1): to 1e-9, never past the cent. 2: 150 package-months, gross interest plus principal less
  the pool's payment is lent x `Contract.pays` (worst 6e-17); principal + losses + balance + in the market is the
  balance sold, every kind. 3: a price fall's insured claim, 0.98239, paid by the treasury; five insured packages
  held 0.1468 of the pool and lost nothing; the uninsured holders bore their claim's share of 0.9149 written off.
  4: the uninsured intake rate 0.113641 = 1/9 x (1 + 0.25 x 0.0827) on the seller, 1/9 on the keeper; the card hazard
  x (1 + LAX_PD x laxity) on 85 cells; the widening 1.0501. 5: past LEARN months, a fall: uninsured and cards stay
  away (offer 0, loans made) while insured sells; the band months at appetite 0.833 and 0.774. 6: a sale moves
  equity by its gain alone, the four lines are the book's tallies, the audit closes all 13 months (worst 5e-11).
  Review changed: 7's "losses per loan made no lower" is read, not asserted (below).

- **E (Sonnet): LOANS THE BANK SOLD** on Lending, straight after HO5's two books, kept (`Kept.scope("sold loans")`), drawn
  while anything is owed to the buyers or the month sold, earned, passed on or bore anything. It shows what is still
  owed to the buyers, by kind and by holder (the fund, abroad), and the month's sales, gain, servicing, interest passed
  on and losses borne. A line of words appears while the buyers of uninsured mortgages or of cards stay away or take
  less. Every figure comes through a getter (`Book.soldBalanceAll`, `proceedsAll` added). MoneyPagesCheck 18 covers
  five states, wide and in the panel. 17's mortgage card now ends at the new card (a layout premise, restated). Review:
  nothing changed.
- **F (Sonnet): the fund's packages as a holding.** `FundView`'s PACKAGES position ("L:Bank", carried at what the
  borrowers owe, as `Game.fundValue` counts it; no cost kept, so no unrealized gain; income the interest, realized the
  losses borne), its kind row "Loans from the bank" and its search hit. On the Portfolio it is LOANS FROM THE BANK,
  "at balance". FinancesPanelCheck's rows sum to the fund's worth again. Review: nothing changed.

## Measured first (the study's 6, item 4) and checked against reality
**The crunch, against 2.5's table** (PackageCheck 7: twin village cities, the selling bank's capital rule binding,
then quotes to 0.9 and a tenth of every household's homes behind for one month, 12 months on):

| bank | credit losses / loans made | bank's share | months buyers stayed away | its lending at its least |
|---|---|---|---|---|
| keeps everything (RETENTION 1), main 0.9.302 | 0.552% | 100% | 0 | 54.7% of before |
| sells, keeps 5%, main 0.9.302 | 0.573% | 79.5% | 12, all after the fall | 42.5% of before |
| keeps everything, main 0.9.303 | 0.626% | 100% | 0 | 53.5% of before |
| sells, keeps 5%, main 0.9.303 | 0.605% | 87.0% | 12, all after the fall | 55.3% of before |
| the study's "sells half, keeps 5%" | 2.80 against 1.84 | 57% | 30 | 88% against 100% |

Two of the table's directions hold on both cities: the seller bears less of its losses, and its buyers leave after the
fall. The other two turn with the city's path. The seller's losses ran 3.8% over the keeper's on 0.9.302 and 3.3% under
on 0.9.303; its lending fell further on 0.9.302 and less on 0.9.303. The only lift on a seller's losses here is
LAX_PD x its book's laxity (0.16 at this city). ★ The study's x(1 + 4 lambda) on a price fall is not built: the game's
defaults come from owners' cash, with no price-fall term to multiply (queued as LP3). A harder fall (every home
behind) turns the losses too, because the seller's lending collapses first (9.7% of before against 52%). So
PackageCheck 7 asserts the two that hold and prints the other two (review: the second was an assertion until main's
city a version on turned it).
★ FALL_SHARE 0.1 (a tenth of homes behind for one month) is the check's fall: the study's shock size, prices down a tenth.

**Ordinary play** (a probe on LongPlaytest's Medellín city, 360 months, nothing forced):
- Share of new loans sold: insured 44.0% (50.0% a year once the price is at par, years 6-30); uninsured 29.3% and cards
  32.4% (47.5% at most, OFFER_SHARE x (1 - RETENTION)). At year 30, sold balances are 29% of insured mortgages, 28% of
  uninsured ones and 42% of the card book. Abroad holds 416, the fund 109 (the fund buys nothing until the player pays
  it in).
- The capital rule bound in 131 of 360 months, none before year 16. It is the uninsured sale's usual trigger, because
  an uninsured package prices just under par (99.76 on the village).
- Buyers stayed away from uninsured loans for 107 months (years 7-13 and 20-22) and from cards for 94 (years 6-8 and
  21-22, with shorter spells), with no shock. A young city's defaults run above its own history: 0.0213 expected
  against a reference of 0.0124 in year 20, 1.7 times, past STAY_AWAY's 1.5.
- ★ Kept as the study's rule. Real buyers stay away for years: US private-label issuance averaged $368.7bn a year in
  2001-07 and $9.6bn in 2008-14 (SIFMA, "The US private label MBS market in 2015"), while agency and insured pools
  never stopped, which is the game's insured line.
- **Reality on the share sold.** The US has 64% of 1-4 family mortgages in agency pools and 3.8% in private-label ones
  (21.6% at the 2007 peak) [S22]. Canada's insured pools are about 12% of its mortgages, not verified [the study].
  The game's 29% insured and 28% uninsured sit between the two countries and well under the US private-label peak.
  The card book's 42% is near what US card pools held before FAS 166/167 put them back on banks' books in 2010; I
  did not find that share on a primary page, so it is not a target.

## The pick's reds (the whole suite, at b9fe401e1 on 0.9.303): six, all LP1's, all mended
- **CapitalFlowCheck:** in a month whose treasury cash is NaN, the city's curve is NaN, `LoanPackage.price` refused
  the yield and threw, and the month stopped at statement 43, leaving the rate NaN the month after. Now a buyer whose
  curve is not a figure makes no bid (`Book.bid`). Traced by a probe on both trees: main's month recovers.
- **DenominationCheck:** `settleUp`'s cent was in founding money, which a reform does not divide, so six card packages
  were dropped early (traced by a helper's probe). It is now `CENT / unit`. The probe's deposits agree to 2e-15
  over 30 months.
- **SlopeCheck, RunWorksCheck** ("every sector's statements held"): `SectorStatements.bankIncome` lacked the interest
  passed on, the servicing and the gains on sales. They are now three lines on the bank's statement. SectorStatementCheck
  is green too.
- **WholesaleFundingCheck:** a layout premise. BWP1's increment is no longer the vector's last number; LP1's four
  follow it.
- **FinancesPanelCheck:** the fund's worth counted its packages and its rows did not (slice F above).

## The mends' pick's reds (at 5ab7e3e45, box and laptop alike): two played cities LP1 moves
Main is green on both (HomeMarketCheck run on origin/main d36f035c6 on the laptop; SectorPictureCheck by its gates).
Both were red on b9fe401e1 too, so the mends did not cause them; the ALL pick there had shown them green.
- **HomeMarketCheck** "every figure of the two ways agrees" (three fixtures, one city): `ledger.titles has 25 rows
  against 24`. LP1's bank sells card loans in the village too (λ 0.475), which moves it: 133 cohorts against 132.
  In that city one lot is asked a single ulp over what it holds, so `ration()` scales the asks. The aggregate then
  moves the title's sum in one transfer and the one-by-one way moves each ask in turn. One twin ends the title row at
  1.7e-21 homes and the other at exactly 0, which `HousingInventory` drops. The model is right; the comparison now
  reads a title row whose every figure is within `differs()`'s own 1e-12 as no row. Traced by a helper's probe on
  both trees, matched to the digit (target/lp1-hm-probe).
- **SectorPictureCheck**, the big city (2,400 months): (a) "Freight has no 'Haulage billed' row" and the same for
  port handling. On LP1's path Freight never builds in 2,411 months, crews the city's berths with 98 workers and
  bills the shippers 36.08M; a view is drawn only with a building of its own standing (`SectorView.View.drawn()`),
  so its billed rows were skipped. The shippers' rows equal Freight's to the cent. Freight's rows are now read from
  its view drawn or not, still to the cent. That a sector with crews and revenue gets no picture is main's gap,
  queued (FRP1). (b) "the store-gap fixture has a drawn goods feed with named home sellers": on LP1's path the home
  chain closed (Agriculture m1646, Food Processing m1803, Materials m1807, Automotive m1845, Industry m2244) and
  Manufacturing imports all six inputs. The fixture now runs where a city has the condition, notes the city
  without it, and asserts it ran on one (the young town does). Traced by a helper's probe on both trees, matched to
  the digit (target/lp1-sp-probe). PW8 (0.9.307) folded the same fixture the same way on main; the merge takes
  main's text (a06def0b4).
- **For the 80 to judge:** the big city's home chain closes on both platforms on LP1's path (two samples; main's
  path closes Materials and Automotive late too). The ensemble against the baseline is the measure of whether LP1
  thins industry. The laptop's LP1 city ends bigger than main's (118,579 people against 53,765), the box's smaller.

## The review's mends (REV-LP1, a stranger's, at e739f8de3: six P1s, three P2s)
Each mend has a PackageCheck section 8 fixture that is red before it and green after, and that closes MoneyAudit to the cent.
- **P1-6, P2-8** (1cc495b46): TreasuryFund's reform scaled the package sums twice. It scales them once now. The fund's
  package interest counts in "What it earns" and in FundView's month income. Fixture: a 1000:1 reform with a live order
  and flows, then a save and reload, to the cent.
- **P1-2** (38f4df8ec): a contract that free() drops while it still owes (its last borrowers died or left) was paid to
  its holders at par. HomeContracts records it for the month (freedOwes, cleared by advance(), not saved). passThrough
  now pays the schedule's cut and turns the rest into a claim on the pool. Fixture: the 579 positions of a sold contract
  leave. Red: the 3 packages were paid par and ended.
- **P2-7** (38f4df8ec): a kind's ring slot opens in sell() after its lambda is read, so the laxity reads twelve
  completed months. Red: off by 0.0132 (eleven months); green to 1.7e-16.
- **P1-1** (beed419e8, after the CMHC NHA-MBS guide): the pool's cohorts carry their arrears (lateLoan, lateRate and
  lateInterest, saved; an old save reads 0). pay() repays the bank's advances first. The packages read only the
  contracts' part of the intake, the loans (contractLoans()) and the losses. Fixture: twin cities, one with arrears.
  Red: holders were paid up to 1.7e-4 more interest. Where a sale paid everything, principal was not paid twice
  (pro rata came out right); the double payment was in interest, and in the loss share when a sale is short.
- **P1-3** (d754c6b59): destroyed() runs between months, so what it settles is handed to the book's saved `pending`
  for the next pool(), and the market's tallies are put back. That covers the owners' payments of the contracts' loans
  as intake, and the burnt rows' interest and losses. Fixture: an empty pool and 2 of 4 structures burnt, plus a save
  and load between. Red: 8 failures; the holders were paid 0.0046 of the 0.763 their claims rose by.
- **P1-4** (c08105209): Game.refreshBank books the home loans by the contract's kind (HouseholdBalance.homeLoanBalance
  and lostHomeBalance by kind, both new getters), so a destroyed insured loan stays insured, both its gross and its sold
  share. The lost part of each kind is weighed at RISK_HOUSEHOLD in the share the bank holds. Red: the insured book was
  8.54 against 11.40. BankScreen, HousingView and the save read the insured split; no insurer reads it.
- **P1-5** (852eb8409): an uninsured loan defaults at the laxity its own contract was made at (Book.laxTilt). In a
  position whose contracts differ, each contract loses its share × its tilt over the position's mean
  (HomePosition.takeDefaultByContract). A position with one tilt takes the old O(1) path, which is unchanged to the bit.
  Red: the prudent and lax contracts both lost 0.05686, where they should lose 0.05556 and 0.06944; adding prudent loans
  moved the lax one to 0.05621. The card book keeps a book laxity: it is revolving and has no contracts.
- **DenominationCheck's desk** (e11d38817): the mends' set found six new reds, "the desk's room in <company> is shares,
  so it is untouched". A bisect puts them at c08105209 (P1-4), but no figure is left undivided. LP1's path moves the
  founding price in the 13th digit, and a reformed Retail's fair value lands one ULP over the floor struck again
  (3.2884525879320160e-13 against ...157e-13), so the desk took a worthless company's whole room (15,668 shares).
  e11d38817 read the floor to an epsilon (FLOOR_ROUNDING, 1e-12 of it); the review's delta withdrew it for a pinned
  boundary (below).
- **P2-9** is queued as LP4 (the orchestrator, 12-09), at about 250 lines. Leaving it out keeps a money-and-saves
  batch's review small, and Game.fundBuyPackages stays the seam LP4 calls. Until then only a harness places the order:
  the changelog and the manual's text no longer claim the player's order.

## The review's delta (REV-LP1 at 55cad2f29: four P1s, mended to the orchestrator's calls)
Each has a fixture red before its mend and green after; the money ones close MoneyAudit to the cent.
- **The exit month's interest** (47df27f22): an estate, a leaver or a spare home is taken in before the month's
  accrual, and the pass-through had already paid the holders that month's interest (the bank advancing it). The
  intake now owes the bank that month's interest on the contracts' part first (Cohort.lateInterest), so the holders
  are paid it once. DEFAULT and TRADE intakes come after the accrual and are untouched. PackageCheck exitMonth (twin
  cities, leavers without arrears; OUTBOUND, the same line as ESTATE and SPARE). Red: the pool's interest 0.00256 over.
- **A partial destruction** (47df27f22): what the owners pay of the principal reimburses the bank's advance first
  (HomePosition.afterPrincipal), and the pool takes in only what is past it. PackageCheck partialDestruction, within
  the advance (the bank all, the pool 0) and past it. Red: the pool took 0.19 that was the bank's.
- **What the bank holds of loans on lost homes** (7eb12a23a): per contract, from what each package owns
  (Book.soldShares, HouseholdBalance.heldLostBalance in place of lostHomeBalance by kind), never the kind's average.
  PackageCheck destroyedUnsold burns old vintages while the bank sells newer ones: the lost loans weigh whole at
  RISK_HOUSEHOLD (insured 2.628, where the average held 2.414). Red: 5 lines, here and in destroyedInsured.
- **The valuation floor** (35b000260, then b3b9f9558): FLOOR_ROUNDING withdrawn; atFloor is `fair <= valuationFloor()`
  as on main. DenominationCheck: a company at floor x (1 + 5e-13), unreformed, is not the floor and trades (red with
  the epsilon). A reform's rounding onto the floor is main's latent fault (PW8's probe, PW8-notes 18), HCT2's to mend
  (the orchestrator, 12-09), and its desk rows are on main's known-reds: on the box at b3b9f9558 DenominationCheck
  exits 3 with main's seven decade lines alone. 35b000260 had a pin (Exchange.noteFloored before the register
  scales, the floored companies put on the new floor to the bit, one ULP over kept over; 23 reforms of a fresh city
  showed 6 floored companies off the floor and 4 an ULP over onto it, each red without it), withdrawn in b3b9f9558:
  HCT2 may take it from there.

## The delta's reds (the 31 harnesses that read what the delta changed, the laptop, the box held)
The pick is ALL (Game.java); the delta's two Game spots are refreshBank's lost loans and, for a while, the reform.
The set that reads them (weightTable, homesDestroyed, atFloor, the reform, captureOutboundHomes: PackageCheck,
HomeMarketCheck, SaveFileCheck, MoneyPagesCheck, DenominationCheck, ExchangeCheck, EquityCheck, FundCheck, BankCheck
with CentralBankCheck and YoungBankCheck, MortgageCheck, HoldersCheck, OwnerCheck, RES5Check, HousingViewCheck,
LongPlaytest and the rest) is green but for main's known lines (OrderDoorCheck, DenominationCheck's seven) and one:
- **LongPlaytest** "a building on the map moved 1 time(s), months 2394-2394", at 35b000260 and again at b3b9f9558:
  3 Terraces in district (-1,0), drawn 1429 and counted 999 before and after, outside the spill's districts (the
  carry in unchanged), no run laid in the month (MF1 0) and no mine born (DM5 0). That is BMV1's class on main, THE
  MOVES' unexplained move (known-reds.txt has PFR1's at m602), and LP1 changes no map, plan or watch code: its
  economy moves the playtest's path. Filed in the ship file under BMV1; the box's line is the dry run's to say.
  After the merge with 0.9.307 (a06def0b4) it did not recur on the laptop.

On the merged tree (0.9.307, the same set and SectorPictureCheck, the laptop): green but main's known lines and two.
- **PackageCheck** "each package on a freed contract lives on": a premise, restated (below, Premises restated).
- **PriceLevelCheck** "--twin-town: the twins part only where rounding parts two cities of one level (month 65: 0
  same-level pairs and 1 across)": PLT1's class. Main is green on the laptop (twin-town not reached). A helper's probe
  of both trees (target/probe): the first parting is sector.Retail.cash at m65, 7.5123748534609530 at the factor
  against 7.5123752689025130 at today's prices nudged 1+1e-13, 4.154e-7 against the 4.0685e-7 allowance (1.021x),
  the widest same-level pair 0.82x, and same-level pairs part at m66. Retail's cash is the loan buffer's leftover
  (EconomyManager.settleBusinessCredit into BusinessDebtManager.coverShortfall), whose rounding grows 1.88x a month
  on main as well (main's onset is m71, where a same-level pair parts too). LP1 changes none of it; its package
  book is the same at both levels to 1e-11 every month (24 live by m26, matured to 0 by m64). LP1 moves the path
  (Retail's cash differs from main's from m24) and the crossing comes six months sooner. Filed under PLT1.

## The ALL dry run's reds (57ebe28f6 on 0.9.308, the box, run cbs-gate-LP1-8qC51pXt: four NEW, each traced)
- **ScaleCheck**, the bank's equity in both free copies (4.4e7 of 7.7e8, 8.7e7 of 1.5e9, 6 of 6 months): the copy is
  made by scaling the save's money fields K times, and LP1's new saved money was not in its lists: the `loanPackages`
  book (a package's dollars lent, its contract's, its balance, pool claim and life sums; the rings, the pool and card
  book as last struck, `pending`, the month's tallies), the home market cohorts' `lateLoan`, `lateRate` and
  `lateInterest`, and the foreign accounts' slot 159 (packages held abroad). The copy's packages were one city's
  against K cities' loans. The copier now scales them as `LoanPackage.Book.redenominate()` does; a share, a price
  per 100, a coupon, a laxity, `owes` (a dollar first lent's), the term and the default ring stay. The saved-field
  rule's half for a copy, as PW1's power book and FC2's claims were added.
- **ShortSellingCheck** "its income last month holds the fee beside its dividends and coupons" (0.712943026 against
  0.711116756): LP1's FundView counts the fund's package interest in the month's income (P2-8); the expectation adds
  `getMonthPackageInterest()`.
- **ForeignCrewsCheck** "the 203 Houses to be quoted at home owe more than a month of everything the city's crews and
  his could build (2,036 points, 31 months on)": the fixture's wait stopped when half the room passed the month, then
  ordered the whole Houses in it, floored; on LP1's path half the room stood 0.2 of a House past 2,036 points and 203
  whole Houses fell under it. The wait now reads the whole Houses the order asks for (`housesInHalfTheRoom()`); the
  assertion is unchanged.
- **PromisesFlowCheck** "with a sector protected and paid they were drawn and not named (0 of 6, 3 of 3, 3 of 3)":
  the fixture states Retail's loss ($5) and pays it through the real `paySubsidyIfOwed`, but a subsidy is
  discretionary, paid from `discretionaryRoom()` (cash alone once the ceiling binds or arrears are owed), and the
  fixture waited for the room. A probe in both trees, on the laptop with the world named (it reproduces the box):
  main's young town had $938-2,021 of cash and $2,770-3,402 of headroom in the six months at 0.5% and paid all six;
  LP1's found the ceiling bound, $325-510 of arrears and $27-65 overdrawn, and refused all six (it pays again at
  the maximum premiums). LP1 adds no treasury flow (its fund buys packages from its own cash, on an order the
  young town never gives); the town's path is the batch's, and the premise was never caused. Main's own tree, without
  the world, fails the same line (6 of 6, 3 of 3, 1 of 3: its city of millions bound and in arrears). The fixture now
  CAUSES the room for the stated loss with `setCashForTest` where there is none, as that hook's fixtures do; the law
  is unchanged. Green on both trees with the world (6 of 6, 3 of 3, 3 of 3).

## The ALL dry run, again (e4bd1569d on 0.9.308, the box, run cbs-gate-LP1-4wOzGQId): green
Gate exit 0, the suite in 4,070 s, no unnamed line. Known red only, all main's: CausesOfDeathCheck,
ChainPictureCheck, CopperRefiningCheck, DenominationCheck, GroundSkipCheck, MonetaryCheck, OilCheck, OrderDoorCheck,
PlanCheck, PowerPlanCheck, PriceLevelCheck (PLT1, the ship file's row), RailDrawCheck, RoadCheck, SectorStatementCheck.
LongPlaytest is green there; its row under BMV1 stays for the laptop's one move at m2394, BMV1's class.
The four restated harnesses are green. REV-LP1 said SHIP on delta 4 (e4bd1569d).

## Premises restated (each a layout or a rule LP1 changes, not a weakened check)
- **HomeMarketCheck:** the bank's month lines after HO1's four are BWP1's increment and LP1's four (LINES_AFTER_HOME 5),
  and "every rule moved" moves RETENTION too.
- **BankCheck** "by the same rule on the same borrowers, as the load reads them": the families' cards are provided for
  on the share of the card book the bank keeps. Red at 14.3346 against 14.3748 until restated.
- **MoneyPagesCheck 17:** the mortgage card's words end at the new card.
- **WholesaleFundingCheck:** the window's past-due increment is the last number before LP1's four.
- **PackageCheck homeBook** (the review's delta): the lost loans the bank holds are its own per-contract arithmetic,
  no longer the kind's average share that P1-4's mend had copied from the model.
- **PackageCheck 8, a freed contract** (on 0.9.307's path, 1fcfae47d): "each package on a freed contract lives on with
  a claim" counts a package left under a cent (on a loan and in the pool) as ended, which settleUp's rule pays at par
  and drops: package 27 (abroad) came into the month at nothing. Each one with a cent or more lives on, to the cent.
- **PackageCheck 4** (P1-5): one default rate for every uninsured position becomes each position's own, from its
  contracts' laxity (worst miss 1.8e-16), and the selling city's rates spread (0.003).

## The checks
- `./batch-check.sh PackageCheck BankCheck SaveFileCheck HomeMarketCheck CardCheck` (on the box, with CentralBankCheck
  and YoungBankCheck by name) is green: 8 harnesses. MoneyPagesCheck is green.
- The whole pick (ALL, KeptCheck among its nightly ones) ran at b9fe401e1: six reds, above, mended. The mends'
  own pick (`tools/pick.sh b9fe401e1 HEAD`, 28 harnesses, and the six) found the two played cities above.
  KeptCheck and SankeyCheck are green on the box; BankCheck, CentralBankCheck, YoungBankCheck and LongPlaytest
  green on the laptop at 5ab7e3e45. HomeMarketCheck and SectorPictureCheck green as restated.
- After merging 0.9.305 (UXE2, the interface): `tools/pick.sh 18a48d001 HEAD`, 28 harnesses, green on the laptop
  but KeptCheck (the laptop's played pages, green on the box) and SectorStatementCheck, whose one red is main's
  known (known-reds.txt, CFX1: Retail's resale off the market in 0 sector-months); `batch-check.sh KeptCheck
  SectorStatementCheck` on the box exits 3, known red only.

## The 80 (on the box, the merged tree 1fcfae47d on 0.9.307, against docs/ensemble/0.9.307.md; docs/ensemble/LP1.md)
PASS: the hard criteria 10 of 10 (M1, the money audit, 0 months failed in every policy; F1, 0 runs with a finding),
23 of 26 in all. The people are level with the base: AUTO2's final median 4,993,938 against 4,401,560 (113%),
ZERO_SLACK 102%, HIGH 103%, SHOCK 98%, ZERO_HOT 95%, and all 16 AUTO2 seeds reach 40,000 (m824 against m808), so
LP1 does not thin the cities, whatever the one big city's home chain did. Two verdicts changed, both information:
SHOCK's T2 passes now (40,680 against 75% of 41,408), and AUTO2's A3 fails: one seed has a deflation spell of 13
months after m240 against the bound's 12 (the base's longest 6; the median 0; every city finishes at 93.7% of its
peak or more). A2 and HIGH's R2 fail as they did on the base. The runs finished on the box after the local call that
holds them hit its two hours behind KCP1's gate and NRG1's dry run; they were copied home and scored here as
gate-box.sh does (ENS_PART=score).

## The hard timing (KeptTimingCheck --timing, the box alone and reserved, scratch clones, 12-09 08:32 box time)
The batch at 6036a95b8 against main at b9c7f40bb, one after the other. Both pass every budget; no budget is
raised (KeptTimingCheck is main's). The pages LP1 touches:

| page | LP1 | main | budget |
|---|---|---|---|
| the Bank's Its books, as a statement | 1.62 ms | 3.44 ms | 12 (KEPT_BANK_MS) |
| the Bank's Lending, in the panel | 2.74 ms | 2.66 ms | 12 (KEPT_BANK_MS) |
| the fund's Portfolio | 15.97 ms | 19.09 ms | 92 (KEPT_FUND_MS) |

The other 31 figures are within budget on both sides. The largest gaps: Real Estate's Operations 7.77 against
5.94 (budget 15), Household money 5.82 against 4.26 (8), and Trade's Overview in the panel 2.74 against 1.36 (10).
These are single runs, and LP1 changes none of those pages. FundScreen is unchanged by the mends (P2-9 is LP4's),
so there is no Fund re-time.

## What is left for Jerus
Nothing is his to decide now. ★ LAX_PD 25%, LAX_VOLUME 30% and the spreads are the study's estimates. The 80 and
play will say whether buyers staying away for years without a shock reads well. The study's rule says they should
(above), and RETENTION is his lever.

## For the manual
(Not this batch's; for the next edition.) The bank now sells shares of its new loans: half of each month's insured
mortgages when they fetch par, and half of its uninsured mortgages and card balances, less the share Policy makes it
keep (5%). The buyers are the city's fund (by its rule; the player's order comes with LP4) and investors abroad. The bank keeps
servicing the loans for a fee and passes on what the borrowers pay. The city's insurance still covers insured loans,
and buyers of uninsured loans and cards bear their share of what goes unpaid. Selling frees capital to lend on, and a
bank that sells most of what it lends grows careless: its approvals widen, and the loans it makes then default more. When defaults
run past half again what the buyers are used to, they stop buying, and the bank must hold its loans again (Lending's
LOANS THE BANK SOLD card says so). Policy's "Retention on loans sold" sets how much of each sold loan the bank keeps.

## Size
LoanPackage 868 lines, the rest of the model and screen 780 (HouseholdBalance 116, HomeMarket 97, Bank 92,
Household 86, TreasuryFund 82, BankScreen 52, ForeignAccounts 52, Game 50, FundView 34, FundScreen 30 ...): about
1,650 against the study's 1,200, of which the review's mends and its delta add about 380. The checks come to 2,524
(PackageCheck 2,064, SaveFileCheck 203, MoneyPagesCheck 175, DenominationCheck 30).
