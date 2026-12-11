# HL2 - The households' own faults mended: notes

Built 2026-12-10 on main 1c938305f (LP4, 0.9.311), from `docs/queue/HL2.md` (2026-11-11) and HL1's
notes. The brief's figures are HL1's; these are today's.

## On main before the batch (months 240-900 of LongPlaytest's city, seeds 0 and 1)

HL1 named nine households' own lines: money the households' settling made or lost with no pool on the
other side. On today's main three struck:

| | seed 0 | seed 1 |
|---|---|---|
| `+ households Unfunded` (bills the sellers booked and no savings paid) | 55,225 in 650 months, 0.99% of GDP | 9,772 in 599 months, 0.70% |
| `+ households UnsettledShopping` | 34.47 in 90 months | 31.47 in 87 |
| `+ households PublicWagesRestruck` | 1,246 (595 months) | 285 |
| the other six (UnsettledIncome, Rent, Fees, CensusStranded, CensusCreated, BondFaceOrphaned) | 0 | 0 |
| bankrupt household-months; of them savings covered the debt | 44,621; 14,922 (33%) | 29,276; 11,943 (41%) |
| bankrupt household-months per household-month | 1.140% | 1.089% |
| leavers on bankruptcy, per household-month | 11,155, 0.285% | 7,319, 0.272% |

The brief expected ★2 to take about nine bankruptcies in ten away (HL1's model). On today's main a
third to two fifths of them are families whose savings covered the debt; the rest are the share that
cannot pay.

## The calls (★)

- ★1 **A sale nobody paid for was never a sale.** Taken as recommended: what the month's settlement
  found no household paid of what the sellers booked as sold to the households (the bills a household
  could not fund, `Household.settle`'s `unfunded`, and the shopping no settled cell was there to pay)
  is a credit note on the sellers, Retail's first: `HouseholdBalance.getUnpaidSales()`, booked by
  `Game.syncHouseholdAccounts()` through `Sector.bookUnpaidSales()` on Retail's pending ledger, struck
  as a negative revenue part `Sales nobody paid for` (`Sector.UNPAID_SALES`, saved in
  `SectorState.LedgerState`), and read by the audit as `- sectors SalesUnpaid` (DOMESTIC) at the strike
  and carried in `householdsInTransit()` until it is. Reality: a seller does not keep the tax on a sale
  it was never paid for, and books no revenue it does not expect to collect. The UK's VAT bad-debt
  relief (HMRC VAT Notice 700/18) and Canada's GST/HST bad-debt deduction (Excise Tax Act s. 231) give
  the seller back the tax on a supply written off as unpaid; IFRS 15 (para. 9(e)) recognises revenue
  only where collection is probable. Measured on the first build: the credit note was 0.64% and
  0.70% of GDP (seeds 0 and 1). Retail's sales to the households covered it in every month, and the
  worst month's note was 12.7% and 14.5% of them.

  **Each bill back to its own seller (REV-HL2, P2 and r2).** The first build put the whole note on
  Retail and said the fixed bills were "Retail's too". That was wrong: ★1 covered the shopping, but a
  rent, a power bill or a fee nobody paid is the landlord's, the utility's or the city's, not the
  shop's. Now each seller takes back its own. A cell's shortfall (`unfunded`) falls on its shopping
  first, and only what is past the shopping is spread pro rata over the fixed bills
  (`HouseholdBalance.spreadUnfunded()`, the parts by `HouseholdBalance.Unpaid`). `Household.settle`
  charges the fixed bills to the income first (`afterFixed`) and funds only the gap past them, so a
  family whose income covered its rent paid it. Reality is the same: a family in distress pays the
  rent and the power and cuts the food (the UK's "priority debts", the heat-or-eat studies; settle's
  own "the household went without"). A pro-rata spread over every bill (REV-HL2 r2, the second
  build's) booked 30% of the hole as unpaid rent, so landlords, the city and the bank wrote off bills
  that had been paid. `Game.routeUnpaid()` hands each part back:

  - **the shopping**, and the board and anything past the bills, to Retail, as the first build did;
  - **the rent** to Real Estate, booked exempt (`Sector.bookUnpaidSales(amount, true)`,
    `Ledger.unpaidExempt`): the rent was never in the VAT base, so its note leaves the base alone
    (`EconomyManager.settleSalesTax()` adds it back);
  - **the parking** to Real Estate, as a taxed sale (its bays are other revenue, in the VAT base);
  - **the row fees** split by each row's own mix: the healthcare, the tuition, the fares and the fuel
    duty's share of the petrol are the city's, and the rest of the petrol is Retail's. The city's part
    leaves the treasury on a spending line of the budget's own, "Fees nobody paid"
    (`NationalAccounts.getFeesUnpaid()`, the government block's 59th figure; a bad debt written off,
    the revenue lines keeping what was charged), struck at the bottom of the month as HO1's home lines
    are, so the cash bridge foots and a quiet city's journal stays empty (TreasuryCheck). The audit
    reads it as `- treasury FeesUnpaid` (DOMESTIC);
  - **the account fees** to the bank, which books what was paid; the customers it counts stay as
    billed;
  - **the card's interest** stays owed (REV-HL2 r2): what a cell could not fund of it goes on the
    card's balance (`Household.keepOwed()`), lent with the month's borrowing, and the bank books the
    interest in full, as a card issuer adds unpaid interest to the balance. It is no sale nobody paid.
    It is late on the balance too (REV-HL2 r3): a payment missed at the ceiling is arrears, which
    `chargeOff()` ends or cures as any late balance;
  - **the student instalment** goes back on the loan as arrears (`keepOwed()`): the treasury books the
    instalments paid and writes nothing off, as main did. The student loan's interest a cell could not
    fund is given up, the treasury booking what was paid (nought at the default rate; not REV-HL2's
    ask, and named here). Owed, not gone without, the card's interest and the instalment kept come off
    the cell's unfunded (REV-HL2 r3), so `isCutOff()` and the eviction read what it went without;
  - **the power** to the utility, which books the paid bill (`getLastPowerPaid()`, the billed less the
    unpaid, saved in `DataSave.householdPowerUnpaid`).

  VAT comes back only where it was charged: Retail's part and the parking. The rent is exempt, and the
  city's fees, the bank's and the utility's bills carry none. Of the shortfall over months 240-600
  (1,810 and 2,589 in all, seeds 0 and 1, on the final model), the shopping was 98% and 76%, the rent
  1.9% and 19%, the row fees 0.26% and 2.3%, the account fees 0.04% and 0.5%, the power 0.03% and
  0.36%; kept owed, the card interest 0.15% and 1.4% and the student instalment 0.02% and 0.003%.
  The board, the parking, the student interest and anything past the bills came to nought on both
  seeds. (Pro rata over every bill it had been 46% and 42% shopping, 30% and 31% rent; the seeds'
  cities differ from build to build, so the shares are of different cities.) Reality: the landlord writes off the rent
  it was not paid, the bank its fee, the utility the bill; each owns its bad debt (IFRS 9's expected
  credit losses are on the lender's own receivables). LongPlaytest checks the routing every month
  ("every bill nobody paid went back to its own seller", `routedMonth()`), each seller's share to
  the cent: the city's part of the row fees row by row, the budget's line, the bank's card interest
  in full and the cards lent the unpaid part, the treasury's instalments paid and none written off.

  The owners too (REV-HL2 r3). HO1's `payOwnerBills()` took an owner cell's hole for its home bills
  before the shopping, the opposite order: an owner whose income covered its mortgage was booked in
  arrears for a hole that was groceries, its homes behind ramping toward default, and Retail kept
  sales the family went without. It now takes the owners' share of the hole past the shopping only
  (`max(0, unfunded - shopping)`), the mortgage the first of the priority debts once the food is cut;
  what it books is arrears on the homes, no seller's write-off, so the routing is not touched. The
  mortgage comes first against the shopping only (REV-HL2 r4, a note): past the shopping an owner's
  hole falls on its home bills whole, and only what is left is spread pro rata over the fixed bills,
  the card's interest among them, so the home is put before the card and not beside it.
- ★2 **A household whose savings cover its debt repays it and is not discharged.** Taken as
  recommended (`Household.chargeOff`): a share whose savings cover the share's debt repays it in full
  and is neither bankrupt, shut out nor leaving; only one that cannot is discharged, its savings to the
  bank first (HL1's rule, kept). Reality: a real household that can pay is not bankrupt. Canada's
  Bankruptcy and Insolvency Act (s. 2) admits only an "insolvent person", one who cannot meet
  obligations as they fall due or whose property would not pay them; the US Bankruptcy Code's means
  test (11 U.S.C. s. 707(b)) dismisses a liquidation by a debtor who can pay.

## The items without a call

3. **The splits.** Counted first, as the brief asks: the splits already weigh by the households that
   settle, so only a row with no settling cell can leave money unhanded, and none did on either seed
   (UnsettledIncome, Rent and Fees nought in all 1,322 months). The three lines stay as guards held at
   nought, not code no city runs.
4. **One figure for the public payrolls.** The households are handed the public pay, the pensions and
   the wage tax as the strike read them: `Game.keepHandOn()` keeps the three from the final strike's
   figures, the save keeps them (`DataSave.setHandOn()`), the next sync hands them over, and the
   carrier reads the same three. `PublicWagesRestruck` is deleted.
5. **The window and the restrike.** Mended by making what the restrike moved stable rather than
   moving the open: the rollover and the fund's steps between the restrike and the open are
   between-press steps by design, and with item 4 the restrike moves nothing the households are owed.
   `LongPlaytest.audit()` now asserts each month's open is the last month's close
   (`chainOpen()`, "the households' open is not their last close").
6. **The caused months**, `LongPlaytest.MoneyFixtures` section 17 (MoneyCheck moved there in HA1).
   One scratch founding city, a lever the model owns for each line, both identities read every press:

   | line | lever | fired | households' residual |
   |---|---|---|---|
   | `+ schools Fees`, `- schools Payroll` | a Community College and a University built (each past its 1% mark) | m123, m126 | 2.5e-12, 4.6e-12 |
   | `- research Payroll` | `Research.setGrant()` in the four fields | m127 | 2.3e-13 |
   | `- treasury StudentLoansLent`, `Repaid`, `Interest` | `TaxPolicy.setStudentLoanRate()` | m128 | 3.8e-12 |
   | `- e StudentGrants` | `TaxPolicy.setGrant(TUITION_SHARE, ...)` | m129 | 8.0e-12 |
   | `- treasury FoodAssistance` | `TaxPolicy.setFoodAssistance()` | m130 | 2.1e-12 |
   | `+ e FuelDuty` | `TaxPolicy.setFuelDuty()`, then put back | m131, m132 | 6.8e-13 (was 0.7569, see below) |
   | `- fund SharesBoughtFromHouseholds`, `+ fund SharesSoldToHouseholds` | `fundPayIn()`, `fundSellShares()` on a falling ask | m134, m137 | 4.7e-12, 5.6e-12 |
   | `- city BuybackToHouseholds` | a bond sold, `buyBack()` between presses for what the cash covers | m139 | 9.0e-13 |
   | `- centralbank BoughtFromHouseholds` | a bond sold, `CentralBank.setTargetShare(MAX_QE_SHARE)`, put back | m141, m142 | 1.3e-11 |

   The figures are the run on the routing (REV-HL2's P2). Two fixtures were restated for it, because
   the routing changes the founding city's path and two levers had relied on the old one:

   - **The fund's sale.** The hand's ask was a fifth of fair value. On the new path, the fund's one
     holding worth a cent (Materials) earned 5.85% at a fifth: under the households' hurdle
     (`Exchange.HOUSEHOLD_PREMIUM` over their best alternative, `BAND` over that). At a twentieth, the
     world bought it all in the month: it bids first in `Exchange.takeMonth()` and clears its own
     hurdle sooner. The households buy only in the window between the two hurdles, and that window
     moves with the city's rates. So the ask is now a ladder: from half of fair value down a step of
     1.4 each press, offered again before every press (a hand's ask stands for its month,
     `CausedMonth.press(Runnable, ...)`). The households took 49.44 at the fifth press.
   - **The buyback.** `repurchaseDebt()` asks the whole piece, quoted 6,858 against a treasury of
     6,435 (the fund's pay-in had taken half of it), and a buyback the cash does not cover buys
     nothing (`Game.buyBack()`). The fixture now asks for the face the treasury's cash covers, the
     cheapest slices first. The households were paid 5,911.76 of the price.

   **The fuel duty was a press out of step**, as HL1 found the payslips: the treasury banks it at the
   strike, and the households pay it with the fuel bill at the next sync (`setCommute()`, last month's
   bill). The caused month's residual was this month's duty less last month's (+0.7569 the month the
   dial was set, -0.7569 the month it was put back). It is carried now (`householdsInTransit()`,
   `- e.getFuelDuty()`), and the section is green. No measured city had a fuel duty (nothing at the
   default dial).
7. **A bond's record follows its cells.** `BondMarket.followCells()` after the census and at the
   record date: a bond's households' face is its cells' own, the face no cell holds going to the world
   as a leaver's does (`getStrandedFace()`). `BondFaceOrphaned` stays as a guard (a coupon on a cell
   emptied between the record date and the payment). `LongPlaytest.audit()` compares the two records
   every month ("a bond's households' face is not its cells' own"); MoneyFixtures 15 restated to it.
   Its cost (REV-HL2, P3), measured on seed 0's city, twice a month: a bond's cells are found by a
   binary search, so a call costs about bonds times cells. At m317 there were 9 bonds over 141 cells,
   14.8 us a call, 0.018% of a 166 ms month. At m617, 21 bonds, 60.3 us, 0.046% of 260 ms. At m917,
   87 bonds, 464 us, 0.26% of 358 ms. It grows with the bonds the households hold, as the month
   does, and stays a quarter of a percent of it.
8. **The own lines held at nought.** HL1's table and bounds (`ownLinesOverTheRun()`, `OWN_BOUND_*`)
   replaced by "the households' own lines were not nought" in every month of `LongPlaytest.audit()`.
   Deleted with their accumulators: Unfunded, UnsettledShopping, CensusStranded, CensusCreated,
   PublicWagesRestruck. `HouseholdFlowCheck`'s census checks restated as the savings conserved.
   REV-HL2 (P2) found `ownIsNought()` held the lines' signed sum, so two that offset (an income handed
   to a row with nobody to settle, and the same rent charged to nobody) passed as nought. It holds
   each line now, and the audit's flag names the worst. MoneyFixtures section 18 (`ownLinesEach()`)
   makes a closed month whose two lines stand at 5 each with a nought sum: red under the old test
   ("the own lines are not nought that month: each line is held, so the pair is caught", FAILS 1),
   green under the new one.
9. **The wage tax's split is a month off; its total is exact (REV-HL2, P3).** The households pay
   the wage tax the treasury struck (item 4), last strike's figure to the cent. It is spread over the
   tiers by `shiftedBy()` as this month's live wages would bear it. So a tier's share follows this
   month's fill while the total is the strike's: the split can be a month off, the sum never. The
   identity holds on the total. The comment on `Game.updateHouseholdAccounts()` said the tax was
   computed from this month's wage bill; it says this now.

## After (the same window, seeds 0 and 1, on the batch's model)

| | seed 0 | seed 1 |
|---|---|---|
| the own lines, every month | 0.00 (worst month 0.0000) | 0.00 |
| the households' residual | worst 7.9e-14 of what moved, no breach | 2.5e-14, no breach |
| the open chained to the last close | 661 of 661 months, worst gap 0 | 661 of 661, 0 |
| a bond's record apart from its cells | 0 | 0 |
| bills nobody paid, given back to their sellers | 28,004, 0.88% of GDP (640 months) | 20,242, 0.30% (641) |
| bankrupt household-months; savings covered | 21,971; 0 | 34,875; 0 |
| per household-month (before) | 0.751% (1.140%): -34% | 0.543% (1.089%): -50% |
| leavers on bankruptcy, per household-month (before) | 5,493, 0.188% (0.285%): -34% | 8,719, 0.136% (0.272%): -50% |

The figures are the final model's (REV-HL2 r3): each bill back to its own seller, the hole on the
shopping first for renters and owners alike, the card's interest and the student instalment kept
owed, the interest late on the card. The earlier builds gave: every unpaid bill on Retail -36% and
-40% (0.731% and 0.656%, leavers 0.183% and 0.164%); pro rata over every bill -32% and -38% (0.772%
and 0.680%, leavers 0.193% and 0.170%); the owners' bills before the shopping (r2) -36% and -23%
(0.731% and 0.842%, leavers 0.183% and 0.211%). The counts are of different cities: the credit notes
change the sellers' cash, and from there the paths part. Population at m900 was 49,214 on main,
57,429 on the first build, 42,860 on the pro-rata one, 60,551 on r2 and 32,538 on the final one
(seed 0); 26,206, 77,083, 74,824, 41,049 and 108,082 (seed 1). Per household-month the bankruptcies
and the leavers fall by at least the share main's covered families were (33% and 41%), the brief's
prediction: -34% and -50% on the final model, seed 1's city past four times main's by m900.
LongPlaytest's own run passed whole on both seeds, 900 months on the final model ("All checks
passed", 170 s and 180 s), the routing's month check and section 17's caused months included.
Probes: `target/hl2probe/`, `target/hl2rate/`, `target/hl2parts/` and `target/hl2lp/` in the
worktree (not committed).

## The checks

- `./batch-check.sh --fast` green (compile, maps, Stale 0 firm).
- Named, on the laptop (the gate box did not answer): BankCheck, HouseholdFlowCheck, CardCheck and
  BuildCardCheck, SectorStatementCheck, SaveFileCheck, HousingMarketCheck, HousingChoiceCheck,
  HousingDoorCheck, HomeMarketCheck, HouseholdStageCheck, OutsideCheck, BondCheck, CapitalGainsCheck,
  DenominationCheck, StaleCheck, BankRulesCheck, BusinessServicesCheck, CarCheck, LargeExposureCheck,
  PublicLicenceCheck, ScaleCheck, ShortSellingCheck, Forms1900Check, HoldersCheck, FundCheck,
  ExchangeCheck and DebtExchangeCheck, ParkingCheck, EducationCheck, HomePowerCheck: green but two.
  - **EducationCheck**, "the tiers' wages go to the rows that hold households, every cent of what the
    tiers were owed" (TG2's stray wages): owed was the live fill, the public posts struck again, which
    is HL1's `PublicWagesRestruck`, money made. Checked against reality: a payroll is paid as the
    employer paid it, and a post filled after the pay run is paid at the next. Restated to "every cent
    of what the payers paid them": the live fill with the public part as the last strike paid it
    (`getHandOnPublicPay()`). Green; the row was handed 615.96 of the 729.79 the live fill read.
  - **HomePowerCheck** 11 (i), "played to the month it opens, a House more stands": main's build
    quote, exposed by HL2's path, passed by name (contract rule 3) with a known-reds row naming BTL1.
    Traced by a helper on both trees: the trees part at month 3-5 (a 0.80 credit note on Retail, then
    bankruptcies 0.1085 on main against 0.0014 on HL2 at m5, five to ten times fewer through 1930); by
    1930 the village has 4,243 people to main's 2,063 and 622 Houses to 804, and its repairs take
    729.8 of the builders' 730 points. The card quotes the House at one month on the crews at every
    post (752 points for sites); the month's sites get today's crews less the repairs, none, and it
    opens at m363. A fixture that waited for crews to spare (52 points at m369) did not hold: a
    Boutique ordered the next month shared m370's 55 points by weight and the House opened at m371.
    No House was removed on either tree. Filed in BTL1's brief, SW5's area (the quote and the opening
    must agree); the fixture is unchanged. On the final model (REV-HL2 r3) the premise passes on the
    box (month 363 of 363, Houses 725 to 726), so its known-reds row is dropped: by the same test as
    a restatement, kept only while red on the mended flow. The quote's fault stands in BTL1's brief.
  - **ScaleCheck**'s known red queued to HL2 ("...savings: the copy is K times the city's within
    0.0160") is green on HL2: worst 1.58e-3. Its cause was income and rent handed to cells too small to
    settle, then bankruptcies at K = 10,000 and none at K = 10; on HL2 the copies agree (not traced further).
- After REV-HL2's routing, seven checks were red because of new behaviour. Each was checked against
  reality and restated or met in the model; none was hidden:
  - **BankCheck (4)**, "what the households' books show they paid in account fees is what the bank
    took" (0.0906 apart): the households' books show the fee charged, and the bank now books what
    was collected. Restated to the charge less what no savings paid (`Unpaid.ACCOUNT_FEE`), as a
    real bank books the fees it collected. Green.
  - **PowerPriceCheck 5** and its July and April checks, "the revenue is what the sectors'
    statements charged and the households' bills for their homes'" (94.30 against 46.08 and 89.27):
    the town's Houses are set to draw a plant's worth of power between them (`town()`), past what
    many families can pay, and the utility now books only what was paid (41.05 was not on the
    pro-rata spread; 39.77 of 89.18 with the hole on the shopping first, so main's form is red on the
    mended flow too: the families' take-home is short of their fixed bills). Restated to the bills
    less what no savings paid. Green.
  - **MortgageCheck 12**, "a month whose income beat the principal its mortgages took": the town's
    first tenants (133 people, 1.85 saved) did not pay their first rent in full (2.53 of it on the
    pro-rata spread), and the landlords took that back at the next strike. The fixture's "beat" month
    was that next month, so its income was -1.04. With the hole on the shopping first main's form is
    still red (the same -1.04: their take-home is short of the rent itself). The start is now the
    first month that earned and left no rent unpaid. Green: 1.35 against 0.14 of principal.
  - **HomeMarketCheck 32**, Real Estate's VAT base is its other revenue less what it paid on for the
    owners: the rent no savings paid now comes off its other revenue as a credit note, and since rent
    is exempt the note takes no tax back. Restated to put that rent back in the expected base
    (`Statement.unpaidExempt`), as a landlord's exempt rent written off leaves its VAT alone. Green.
  - **BondCheck 5c**, the short a sector is set to borrow is a quarter of the desk's room: the room was
    read on assets that included the cash the fixture then takes. On the routed path Retail, no longer
    bearing the other sellers' unpaid bills, held 418 of its 701 in cash, so the room on 701 was 620
    and the desk's at the month's end 121, and the short passed the ceiling (10.70 not lent). Restated
    to read the room on the assets without the cash taken, as a lender sizes a loan on the balance
    sheet it will see. Green.
  - **HomePowerCheck** (four), the utility's electricity revenue is the sectors' charges and the homes'
    bill, the grid twin's revenue over the lamp twin's, and the audit's `+ utilities HomePower` credit:
    the utility now books what the households paid (`getLastPowerPaid()`), as PowerPriceCheck's town
    does. Restated to the paid bill, the premise that the homes were billed kept. Green.
  - **TreasuryCheck** (185 lines), "nothing the budget cannot explain" and "a city that did nothing has
    an empty journal": the city's share of the fees nobody paid left the treasury as a journal entry
    outside the budget. Met in the model, not the check: a budget line of its own, "Fees nobody paid"
    (spending, `NationalAccounts.getFeesUnpaid()`), struck at the bottom of the month, saved as the
    government block's 59th figure, listed in `BudgetLines` and walked from EARNED
    (`getEarnedToBudget()`); no journal entry. A city that did nothing does have families who cannot
    pay a fee (0.0021 in its third month), and that is now a budget line, not a journal one. Green, with
    HomeMarketCheck's EARNED walk, SaveFileCheck and BooksPanelCheck. The line is spending, so what
    reads the balance or the running spend (CityNeeds, `AutoBuilder.costs()`) reads the fees nobody
    paid with it; the before and after above were measured on the routed model before the line, and
    the 80 reads the whole.
- **REV-HL2 r2's mends, and their checks.**
  - The shopping first (P2): the spread above. BankCheck 6b causes it: a family whose take-home is
    short of its rent, with a card and a student loan, settled until the card is spent (month 8). All
    its shopping went unpaid (500 of 500) before any fixed bill; past it the rent (146.93 of 1,000),
    the card's interest and the instalment each bore the same share (0.1469); the unfunded is the
    bills' parts alone, and the card's unpaid interest was lent on its balance. Green.
  - The card's interest and the student instalment stay owed (P3): `Household.keepOwed()`, the bank
    books the interest in full (`Game`, as main's line) and lends the unpaid part on the cards, the
    treasury's instalments repaid and written off are main's lines again. The industrial city never
    meets an instalment in arrears now (no graduate there falls short of its fixed bills), so its
    "every seller took a share back" check reads the five routes it takes (`ROUTES_IN_THE_CITY`) and
    BankCheck 6b is the student loans' caused month.
  - `routedMonth()` holds each share to the cent (P3): the city's part of the row fees by equality,
    row by row from the rows' own clinic, school, fare and duty, and the budget's "Fees nobody paid"
    the same; the bank's card interest in full and its lending equal to the cards'; the treasury's
    instalments paid and nothing written off. Red by mutation on the short play (`-Dplaytest.months=60`,
    seed 0): half the city's part handed to Retail, "every cent" still whole, red at m122 ("the city
    gave back its own part of the row fees, row by row: off by -0.012793"), where the old upper bound
    passed; the bank booking the interest less the unpaid part, red at m122 ("the bank booked the
    cards' interest in full: off by -0.004376"). Both green unmutated.
  - An older save's government block (P3): SaveFileCheck's `feesUnpaidCrossesASave()`, the block 59
    long with the line last, read back, and a 58-long block reads none. Green.
  - KeptCheck's "the Spending list has a Research line (the last of 21)": "Fees nobody paid" follows
    Research now, so the check finds the line by its name. Restated, every other clause kept.
  - KeptCheck's "Lending in the panel, the families' two books: ...the scroll is where it was put
    after every month" (3 of 4, at the foot) is main's, filed for KAN1 in the ship file's known reds.
    On HL2's path Retail's firms default at m7388 and its row comes into WHO OWES IT in Construction's
    place, 57 px taller (the list's foot 719 -> 776 px), wholly above the window (2275-2990 of 2990).
    The place went 2275 -> 2332, the new foot, every word in the window 57 px lower with it: the
    slide KAN1's row names (REV-GSS1 1, a foot place slides by a row above the window), against
    `Kept.Places`' own rule that what grows above the window leaves the pixel. Traced on the box with
    the page's landmarks each month; the trace is not committed. On the final path (REV-HL2 r3) the
    panel slides at m7383 (2401 -> 2432 px) and the wide page at m7389 (1769 -> 1841 px), both filed
    for KAN1; the wide one was not traced apart.
  - KeptCheck's KPB1, three lines on one premise ("nonbank subscriptions start after a completed
    solvent below-floor loss"), are red on the final path and green on r2's: `KeptPaperFixture`'s
    third RE loss month (m1132 -> 1133) is sized to leave the bank solvent under CAPITAL_MINIMUM's
    floor, but that month's own settlement raised bank capital at home (46,838, none the month
    before) and the bank closed at 4.70% of its weighted book against the 4% floor. Households buying
    a bank's new shares is reality, so the fixture must cause its shortfall in its own month: filed
    for CKP1 (KeptCheck's premises caused in their own fixtures) in the ship file's known reds.
- **REV-HL2 r3's mends, and their checks** (SHIP with no P1; one P2 outside the diff and two P3s,
  folded in so the 80 judges the households' final flows once).
  - An owner's hole on the shopping first (P2): `payOwnerBills()` takes the owners' share of the hole
    past the cell's shopping (`spentPer`). HomeMarketCheck causes it on HO1's own fixture (a fifth of
    a cell owing on a lost home, `settleOwners(c, hole, shopping)`): a hole as deep as the month's
    shopping leaves the home's bill paid, nobody behind and the whole hole the shops'; half a payment
    past it leaves half the owing households' bill unpaid, and they go behind toward that share. Red
    by mutation (main's line): 322.09 owed and 0.067 behind where nothing should be, four lines red.
    Green.
  - The kept card interest is late (P3): `keepOwed()` adds it to `lateDebt` with the balance, so
    `chargeOff()` ends or cures it. BankCheck 6b: kept on the fixture's cell, the late balance and the
    balance rise by it alike. Red by mutation (0 against 0.0096). Green.
  - The kept part off the cell's unfunded (P3): `spreadUnfunded()` takes the interest and the
    instalment kept off `c.unfunded`, which the eviction and `isCutOff()` read; `getUnfunded()` is
    unchanged. BankCheck 6b: the cell's own unfunded is the bills' parts alone (646.93). Red by
    mutation (670.26). Green.
  - Main's forms of the restated checks, rerun against the final flow, are each still red, so each
    restatement stays: MortgageCheck 12 (the landlords' till against the dividend, -0.47),
    PowerPriceCheck 5 (95.64 billed against 46.22 and 89.18, 3 of 98) and HomeMarketCheck's landlord's
    taxable sales without the exempt rent put back (1 of 1,723).
  - On the box: BankCheck, CentralBankCheck, YoungBankCheck, MortgageCheck, PowerPriceCheck,
    HomePowerCheck, TreasuryCheck, SaveFileCheck, HouseholdFlowCheck, MoneyPagesCheck and
    HomeMarketCheck, 11 of 11 green. LongPlaytest, seeds 0 and 1 to 900 months: all checks passed.
- **LongPlaytest's chain** (item 5, HL2's own check), seed 1 to 2,400 months: the open was not the last
  close twice, at m1066 (7.98) and m2151 (45.74). A probe of every in-transit term at each close and
  the next open found the savings alone moved, by the land payment the owners of the homes lost take
  when the playtest demolishes ten Houses every nineteenth stop (`HomeMarket.destroyed()`): a
  player's act between months, which the check's premise ("a playtest does nothing between presses")
  had missed. The playtest now counts what the demolition handed the households (`chainActs`) and
  reads the gap without it, so the check still holds every press to the cent. Seed 1 to 2,400 months
  on the final tree: "All checks passed".
- **KeptCheck** (nightly, run by name on the laptop) ran out of its 2 GB heap in section 63, the
  fund's Activity years, opening and shutting every year of the record against a page built new. On
  HL2's path the played city's fund has paid in since 2034, 42 years of record against main's 3, and
  all the years ran in one FX call, so no pulse let any year's two fresh pages and their canvases'
  pictures go: the live heap climbed about 30 MB a year to 2 GB at the 35th. Main's code, exposed by
  HL2's path. Mended in the harness, every assertion kept: a year a call, a pulse asked for after
  each, as every other section's choices run. All 42 years green (378 checks), peak live heap
  1,043 MB. Its other red on the laptop, "the same picture at 3 months", is main's on the laptop too
  (a control run of main beside it); the box is its judge.
- `LongPlaytest`: its own run to month 900 on seeds 0 and 1 passed whole ("All checks passed") on the
  final model, the new assertions included (own nought line by line, the chain, the bond records, the
  routing). Section 17's caused months: green (a driver running `MoneyFixtures.causedMonths()`,
  FAILS 0). In the industrial run's 240 months, each seller took back a share in some month: Real
  Estate, the city, the bank and the utility in 237, Retail in 235 (on the pro-rata spread the student
  loans too, in 47; with the shopping first none, and BankCheck 6b causes it). Rerun on r2's tree,
  both seeds to month 900: "All checks passed". The 2,400-month run is the dry run's.

The early city moves most: HomePowerCheck's 1900 village has five to ten times fewer
bankruptcies than main's through 1930, and twice its people by then. The brief's "nine in ten" was HL1's
city; on today's long-run cities the covered share is a third to two fifths. The ensemble reads both.

## The ensemble (80 cities, on 1538f9a49: HL2 on 0.9.313, against docs/ensemble/0.9.309.md)

Run on the gate box on 12-11 (28 minutes), after the merge with R3b-R's 0.9.313, so the 80 judges
what ships; committed as `docs/ensemble/HL2.md`. Batch verdict PASS: the hard criteria 10 of 10 (the
money audit failed in no month of any run, no LongPlaytest finding in any of the 80), 23 of 25 in
all. The two FAILs are info criteria that fail on the baseline too: AUTO2 A2 (the longest spell of
yoy above 10% from m240, 20 months against the baseline's 24) and HIGH R2. **R2**, unemployment at
15% minus its twin: median +0.18 points [-4.18 to +6.03] against +0.50 wanted, 0.9.309's +0.20 and
R3b-R's own 80's +0.26: unmoved by HL2. AUTO2 A3 went FAIL to PASS (the deflation spell's longest
13 months on the baseline, 8 here); ZERO_HOT H2 is vacuous (no burst to stop).

The cities on autopilot end larger and lose fewer banks. AUTO2's final population 6,628,887 median
[4,756,295 to 8,896,020] against 0.9.309's 4,993,938 and R3b-R's own 80's 4,946,555 (the seeds do
not pair; within one and a half times); 40,000 people at m781 against m824; bank failures 31 in 13
runs of 16 against 33 in 15. The other four end as large or larger (ZERO_SLACK 3,499,552 against
2,754,018, SHOCK 55,907 against 40,680, ZERO_HOT and HIGH within 2%), and their bank failures fall
too (23, 18, 18, 17 against 25, 22, 21, 21). Inflation holds:
AUTO2 A1 2.69% a year from m240 (2.68% on the baseline); SHOCK, HIGH and ZERO_SLACK pass as before.

## The ALL dry run on 67606461e (the box, 12-11) and its mends

It stopped on 29 unnamed lines in eight harnesses. Each is mended, restated or named:

- **LandmassCheck: HL2's own, mended.** UnsettledFees stood at 1.63 in m1178 of the Rotterdam city's
  1,200: row 3 was billed fees with no household left in it to charge, so no cell settled them and they
  fell on the households' own line. `HouseholdBalance` now gives such a row's fees back to their seller
  as that row's unpaid fees (`getUnpaidRowFees`), in what nobody paid (`getUnpaidSales`, with
  `getFeesToNobody()`), which `Game.routeUnpaid` already returns. BankCheck 6b's fixture bills an empty
  row (green; red by mutation, the three lines 1.63 against nought). A flow change in that rare case
  only. LongPlaytest's city never meets it: its own-line audit held nought through the dry run, and the
  80's F1 was 0 of 16 in every policy under that audit. So the trace is unmoved and the 80 is not owed.
- **EducationCheck and OutsideCheck: fixture premises, restated.** The graduates' month put a rent of .1
  against an unskilled pay of 0.0896. Since r2, a cell short of its instalment keeps the rest owed, as a
  real borrower does, so the instalment the check reads came in short. The fixtures now ask a rent of
  .05 and assert that nothing went unfunded.
- **HealthCheck WN3: restated (check reality).** A shut lender still charges its interest, and since
  HL2 the card interest a cell cannot fund stays owed on its balance (arrears, not new credit). The
  closed card's draws are now counted net of `getCardInterestKept()`, which the line prints.
- **SubstationCheck PW5-F1: restated.** Its "trade" leg compared all crossed tonnes. The omitted
  town carries a pulp mill's ~34,000 t on both trees, and that mill's trade swung the total (main:
  54,435 omitted against 70,249 with the wires; HL2: 70,365 against 65,723). The steel chain the
  squeeze is about is ~24,000 t without the wires and 55,000-56,000 t with them on both trees. The leg
  now reads the heavy-industry and manufacturing tonnes.
- **ReloadCheck: fixture, mended.** The caused House order was refused "no money" at m1208 on HL2's
  path: the fixture's cash floor, the wealthy founding's 64,709, was under the order's quote of 72,802
  (the same before and after the ground is bought; the ground's own 478,513 was put up and spent). The
  floor is now the larger of that cash and twice the quote, put up before the ground's price.
- **ChainPictureCheck 7: restated.** The pixels that differed were between a page's first paint and
  its second, with nothing redrawn between. A probe drawing the steel city (m29) first in its JVM has
  1,257 of them, all on the edge of its hatched closing ribbon and up to 4 levels of 255 in a channel
  (1,055 of them by 1). Main's tree has 1,256, up to 5 levels, so main passed on the order its suite
  draws in. From the second paint on, the kept page and a page built new agree to the pixel on both
  trees. We take it for JavaFX's first rasterization of a shape against its cached mask; that is
  inferred, not traced into JavaFX. `ChainPaneCheck` now paints the page, and the page built new, once
  before taking their pixels, still holds them equal to the pixel, and prints the counts.
- **CausesOfDeathCheck 1951 adults, seniors and elders: named under HDT1.** The default city takes
  another path on HL2's households. In December 1951 it is smaller, 2,697 people against main's 3,992,
  and its care thinner: senior care 3.3% against 14.9%, general care 0.655 against 0.795, 38% of its
  people priced out of care against 22%, the sick 28.4% against 25.5%. Both cities' dead are unburied
  at the 0.15 cap that year, so the unburied are not the gap; the thinner care is, which
  ELDERS_1951_ABOVE's note names, HDT1's class (the rows in the ship file). REV-HL2 r6 held the naming:
  at m612 of the 80 the default city's 0.68 times main's is within what 38 of 96 build pairs do, and
  HL2's cities are lower in 8 of 16 seeds (geometric mean 1.03 times). **Which of HL2's flows moved the path is not isolated.**
  It is not a poorer treasury: main's closed 1951 at -3,605, HL2's at -1,749 (first below nought in
  June 1915 and in June 1911). Nor is it the city's own unpaid fees, `Game.routeUnpaid`'s
  `cash -= toCity` (REV-HL2 r5): 24 in all when HL2's treasury first stood below nought, at -2,944,
  and 141 by the end of 1951. All the sales nobody paid sum to 35,166 by then: the shopping 16,243,
  the rent 16,433, the rows' fees 2,207 (the city's 141 among them, the rest Retail's) and the bank's
  account fee 278. The own lines' largest month in that city is under 1e-11, and no row was billed
  with nobody in it.

**The merge with 0.9.314 (LN1) and the 80.** LN1 adds the launch note and Send feedback; no file the
month runs is in its diff, and the rest of main since 0.9.313 is records. Of the mends above only
LandmassCheck's touches the model, and REV-HL2 r5 found it cannot move the 80. So the 80 on 1538f9a49
stands. The ALL dry run on 61bd72969 (run grHezX6t, green) confirms it: LongPlaytest's city ends where
the first dry run's did, at 3,315,885 people and 473 home-market rows at m2405.

**The early cities are smaller (REV-HL2 r6).** At m120 (December 1910) the 80's AUTO2 cities are 0.87
times the four builds' before HL2 (16 seeds, p .02), lower in 12 of 16 against R3b-R's, and 0.97 times
by m240. Replayed on the laptop from the same driver (`tools/ensemble/Ensemble.java`, AUTO2, seeds 0-31
to m121; seed 0 matches the 80's to the digit at m60, m120 and m240), with each of HL2's flows
switched off in a scratch copy (a property read in `Game.routeUnpaid()`, `Household.chargeOff()` and
`Household.keepOwed()`), the geometric mean of the population against main's at m120, with two
standard errors:

| build | against main | against HL2 |
|---|---|---|
| HL2 | 0.931 [0.845 to 1.025], lower in 21 of 32 | |
| ★1's credit notes off (`routeUnpaid` gives nothing back) | 0.934 | 1.003 [0.926 to 1.086] |
| ★2 off (a share whose savings cover its debt discharged, as before) | 1.060 | **1.138 [1.038 to 1.248]** |
| the card interest and instalment not kept owed | 0.982 | 1.055 [0.979 to 1.136] |
| all three off | 1.001 [0.917 to 1.093] | 1.076 [0.965 to 1.198] |

So the gap at m120 is HL2's three flows, and most of it is ★2. At m60 it runs the other way, though:
there HL2 is 0.944 [0.895 to 0.995] and ★2 off is 0.950 times HL2's [0.897 to 1.007]. ★2's early
effect changes sign within the decade, and its mechanism is not traced. The families it keeps are
neither shut out of credit nor sent away; what they do after is untraced.

**The month's cost** on the ALL dry run: 18.56 yardsticks (103.2 ms) against main's 26.42 (161.7 ms).

The first dry run measured 17.18 yardsticks, so there is no rise to explain. The fall is not isolated either: the city
is another one (3,315,885 people against 4,404,729, 473 home-market rows against 7,299), and no change
of HL2's was made for speed.

## For the manual

- The People page counts fewer bankruptcies and fewer families leaving over them: a family whose
  savings cover its card debt now pays it off and is not declared bankrupt.
- A seller's statement can show a negative revenue line, "Sales nobody paid for": what the
  households were billed and could not pay, taken back off its sales (a credit note), as a real
  business writes off a sale it was never paid for. Retail's carries the shopping and the petrol;
  Real Estate's the rent and the parking.
- Government's Spending can show a line "Fees nobody paid": the city's own healthcare fees,
  tuition, fares and fuel duty that families were charged and could not pay, written off.
- The bank's fee income and the utility's power income count only what the families paid. A
  family's card interest it could not pay is added to its card balance, as a late payment, and a
  student instalment it could not pay stays on its loan.
- A family short of money cuts its shopping before it misses its rent or its mortgage: a homeowner
  whose income covers the mortgage is no longer counted behind on it.

## What is left for Jerus

Nothing.
