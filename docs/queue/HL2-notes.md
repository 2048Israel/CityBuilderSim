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
  only where collection is probable. Measured: the credit note was 0.64% and 0.70% of GDP (seeds 0
  and 1), and Retail's sales to the households covered it in every month (the worst month's note was
  12.7% and 14.5% of them), so "Retail's first" never needed a second seller. Of it, 36% and 43% are
  bills past each cell's shopping (`getUnfundedBeyondShopping()`, kept as the measure); they are
  Retail's too, as the brief recommends.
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
   | `+ schools Fees`, `- schools Payroll` | a Community College and a University built (each past its 1% mark) | m123, m126 | 1.5e-12, 2.8e-13 |
   | `- research Payroll` | `Research.setGrant()` in the four fields | m127 | 6.7e-12 |
   | `- treasury StudentLoansLent`, `Repaid`, `Interest` | `TaxPolicy.setStudentLoanRate()` | m128 | 2.9e-12 |
   | `- e StudentGrants` | `TaxPolicy.setGrant(TUITION_SHARE, ...)` | m129 | 5.4e-12 |
   | `- treasury FoodAssistance` | `TaxPolicy.setFoodAssistance()` | m130 | 5.8e-12 |
   | `+ e FuelDuty` | `TaxPolicy.setFuelDuty()`, then put back | m131, m132 | 1.1e-11 (was 0.7569, see below) |
   | `- fund SharesBoughtFromHouseholds`, `+ fund SharesSoldToHouseholds` | `fundPayIn()`, `fundSellShares()` | m133, m134 | 1.6e-12, 4.1e-12 |
   | `- city BuybackToHouseholds` | a bond sold, `repurchaseDebt()` between presses | m136 | 7.3e-12 |
   | `- centralbank BoughtFromHouseholds` | a bond sold, `CentralBank.setTargetShare(MAX_QE_SHARE)`, put back | m138, m139 | 1.6e-12 |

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
8. **The own lines held at nought.** HL1's table and bounds (`ownLinesOverTheRun()`, `OWN_BOUND_*`)
   replaced by "the households' own lines were not nought" in every month of `LongPlaytest.audit()`.
   Deleted with their accumulators: Unfunded, UnsettledShopping, CensusStranded, CensusCreated,
   PublicWagesRestruck. `HouseholdFlowCheck`'s census checks restated as the savings conserved.

## After (the same window, seeds 0 and 1, on the batch's model)

| | seed 0 | seed 1 |
|---|---|---|
| the own lines, every month | 0.00 (worst month 0.0000) | 0.00 |
| the households' residual | worst 1.3e-13 of what moved, no breach | 4.9e-14, no breach |
| the open chained to the last close | 661 of 661 months, worst gap 0 | 661 of 661, 0 |
| a bond's record apart from its cells | 0 | 0 |
| bankrupt household-months; savings covered | 44,864; 0 | 48,879; 0 |
| per household-month (before) | 0.731% (1.140%): -36% | 0.656% (1.089%): -40% |
| leavers on bankruptcy, per household-month (before) | 11,216, 0.183% (0.285%): -36% | 12,220, 0.164% (0.272%): -40% |

The counts are of different cities: the credit note changes Retail's cash, and from there the paths
part (seed 0's GDP over the window 5.58M before, 6.53M after; seed 1's 1.41M before, 5.42M after;
population at m900 49,214 -> 57,429 and 26,206 -> 77,083). Per household-month the bankruptcies and
the leavers fall by the share main's covered families were, the brief's prediction on today's
figures. LongPlaytest's own run passed on both (900 months, "All checks passed"). Probes:
`target/hl2probe/` and `target/hl2rate/` in the worktree (not committed).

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
    must agree); the fixture is unchanged.
  - **ScaleCheck**'s known red queued to HL2 ("...savings: the copy is K times the city's within
    0.0160") is green on HL2: worst 1.58e-3. Its cause was income and rent handed to cells too small to
    settle, then bankruptcies at K = 10,000 and none at K = 10; on HL2 the copies agree (not traced further).
- `LongPlaytest`: its own run to month 900 on seeds 0 and 1 passed whole ("All checks passed"), the
  new assertions included (own nought, the chain, the bond records), on the model before the fuel
  duty's carrier (nought at the default dial). Section 17's eight caused months: green (a driver
  running `MoneyFixtures.causedMonths()`). The 2,400-month run is the dry run's.

The early city moves most: HomePowerCheck's 1900 village has five to ten times fewer
bankruptcies than main's through 1930, and twice its people by then. The brief's "nine in ten" was HL1's
city; on today's long-run cities the covered share is a third to two fifths. The ensemble reads both.

## For the manual

- The People page counts fewer bankruptcies and fewer families leaving over them: a family whose
  savings cover its card debt now pays it off and is not declared bankrupt.
- Retail's statement can show a negative revenue line, "Sales nobody paid for": what the households
  were billed and could not pay, taken back off Retail's sales (a credit note), as a real shop writes
  off a sale it was never paid for.

## What is left for Jerus

Nothing.
