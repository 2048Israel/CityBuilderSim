# RES4 — aggregate parking capacity and bills

Started 2026-11-29 on batch/RES4 from origin/main 2bff65900 (0.9.224, ASH3).
Brief: docs/queue/RES4.md; design: docs/studies/spec-real-estate.md sections 5, 8 (★3), 10, 12 (Parking,
Capital breakdown), 14. HO1's contract: docs/queue/HO1-real-estate.md.

## Design (decided at the start; ★ = a design call of mine)

- ★ One shared pool per housing recipe (template id), the equivalent service cohort RES2 named; no bay, car,
  lease object per space or building id. Supply S = standing structures x recipe.sharedParking; included
  rights I = standing structures x sum(count x includedParking), reserved whether used or not and whoever
  holds the title; leased L from the saved allocation; V = S - I - L >= 0. Private bays (homes x
  privateParking) sit outside the identity. A site adds nothing until it completes; capacity comes only with a
  structure built through buildFor's gates (ASH3's passesItsGates); RES4 adds no other parking writer.
- ★ Demand per housing lease (cell, class): cars per household p of the lease's cell (Household.cars, one-car
  ceiling unchanged), households per door m = lease households / doors ('#sharing' units are five households).
  Cars on a door X ~ Binomial(m, p) (fractional m mixes floor and ceil); private bays serve first, then the
  included right, the rest E[max(0, X - e)] needs a pool bay: "optional" where the home has no bay (e = 0),
  "extra" where it has one (a shared door's second car). Exact expectation, no sampling.
- ★ A need is funded when the cell's housing budget per household (the clearing's own Demand.budget) less the
  lease's rent per household covers the pool's ask; otherwise unserved (priced out). Incumbents (carried
  along the household route as the housing leases are) keep their bays first; new funded need shares the
  remaining vacancy pro rata. Unserved demand is reported (no supply, full pool, priced out, no home); no car is
  deleted and no new no-bay rule is added to the car purchase.
- ★ The ask: anchor = optional parking capital per lettable bay x LANDLORD_YIELD / 12 (section 12's $109 /
  $338 / $372 / $440 are exactly this at the catalogue's prices), moved by the housing rule's own constants
  (SCARCITY_ELASTICITY on funded demand / lettable, the carry floor at GLUT_PRESSURE, Retail.stickyPrice at
  LEASE_MONTHS). Optional capital = whole project - every home's rental capital (RES3's shares), so homes plus
  facility reconcile to the project exactly; the facility's carry is its capital share phi of the project
  carry, and the home classes' quoted carry is (1 - phi) of it.
- Bills: struck at the allocation (after the housing clearing, Game.clearTypedHousing), saved, paid by the
  households at the next settlement with their fixed bills (exact per cell, as rent is), booked by Real Estate
  at its sale (bookParkingLet, its own named revenue line). Paid parking is in the households' fixed bills, so
  their next housing budget sees it; Motoring's full cost of a car adds the expected parking a buyer's door
  would need.
- ★ Common ownership: transferToCommon(recipe, fraction) moves a share s of a pool's facility to its common
  account (HO1 calls it at condominium formation). Real Estate then books only (1 - s) of the receipts; the
  households' s share is paid into the common account at settlement, which pays Real Estate its share of the
  facility's carry as upkeep sold (cost recovery, markup 0, ★9); a shortfall is the call due (HO1 bills it);
  a surplus stays common cash and reduces the call. The common account is counted with Real Estate's audit
  pool as the trust account it manages (no new pool: the pool layout is asserted by several sector checks).

## What was built

- `Parking.java` (new): the model, pure and saved.
  - **Doors and capital:** `door(m, p, ePrivate, eIncluded)` is the exact expectation over the binomial.
    `needOf` gives one lease's need. `capital(Form, structure, land)` gives the optional capital, phi and the
    capital per bay.
  - **Allocation and price:** `allocate` builds the pools from the housing stock, keeps the incumbents' bays,
    rations new need pro rata and strikes the bills. `reprice` sets the ask by the housing rule.
  - **Bills and the common account:** `billFor`, `receipts`, `realEstateReceipts`, `settleCommon`,
    `transferToCommon`, `quote`.
  - **Save:** `forSave` and `restore` (validated), `reset`, `redenominate`.
  - **The game:** `month(Game, HousingRoute)` is the adapter.
  - Every quantity is aggregate and fractional: no bay, car or building id.
- **Wiring:**
  - `RealEstate` owns the parking and reprices it beside the rents. It books `parkingLet` at its sale
    (`Sector.bookParkingLet`, a "Parking let" statement part, saved in `SectorState`), and the common
    account's carry as upkeep sold (`parkingRecovered`).
  - `HouseholdBalance` bills a cell's bays beside its rent, on the same count (`setParkingBills`), as a
    fixed bill in `feesDue`. A zero-household cell's bays are unsettled with its rent.
  - `HouseholdAccounts` puts the row's parking in the statement's fixed bills.
  - `MoneyAudit` counts the common cash inside Real Estate's pool, with a "+ realestate ParkingCommon" line.
  - `Game` allocates at the end of `clearTypedHousing`, settles the common accounts in the live
    `syncHouseholdAccounts`, and saves and loads the state. `DataSave` has the `parking` key.
  - `Motoring` adds the ask a new car's door would pay to the car's full cost.
  - `HousingMarket.quote`: a standing form's homes carry (1 - phi) of the project's carry; an unbuilt form's
    homes carry all of it (below).
- `ParkingCheck` (new, in AllChecks after HousingMarketCheck): 21 sections, 569 checks (below; 410 at the review, the rest its mends).

## Calls taken during the build (★)

- ★ **The month's split is struck at the allocation** (`PoolState.billedShare`).
  - Real Estate books its share at its sale (#71). The common account settles at the next household
    settlement (#41).
  - A `transferToCommon` between those two would have split the same bills at two shares.
  - Both now read the share the bills were struck at, and a transfer counts from the next allocation.
    ParkingCheck 8 and 11 prove it.
- ★ **A guest's car parks on the pool.**
  - RES3c's lodgers hold no door, so a lease can carry 0.42 households on 4.2e-7 doors.
    HousingMarketCheck's door census met exactly that, and `door()` refused it at 990,766 households per
    door.
  - Past two to a share (`HousingChoice.Lease`'s own law; ten for a '#sharing' unit), the households are
    guests on their hosts' doors.
  - A host door's bays are its hosts', so a guest's car needs a pool bay: optional where the home has no
    bay, extra where it has one.
  - This is conservative: a host's unused bay is not lent to its guest. ParkingCheck 6 proves it on the
    census lease's own figures.
- ★ **An unbuilt form's homes carry the whole project; a standing form splits.**
  - A form with a structure standing has a pool. Its homes carry (1 - phi) of the project's carry and the
    pool carries phi, so the two reconcile once (ParkingCheck 15).
  - An unbuilt form has no pool and no lease income, and RES4.md allows no imaginary income. So its homes'
    quote carries the whole project, and a block let in full at its own quote still clears its hurdle.
    That is RES3c's law (`HousingMarket.unbuiltQuote`).
  - Splitting the unbuilt quote too re-broke that law. HousingCheck's staffing town went red with "rent
    does not cover a new Low-Rise Apartments": the block earned (1 - phi) of its hurdle.
  - The builders' forecast counts no parking receipts; HO1 owns the builders' quote.
  - Construction has no parking writer of its own. Capacity comes only with a completed structure built
    through ASH3's `passesItsGates` (ParkingCheck 12).
- ★ **The renters' choice does not weigh parking yet.**
  - It would need `Demand.cars` and `Offer.parking` in RES3's clearing, a wide blast radius.
  - Parking reaches the household two ways instead. Its next housing budget sees the bill as an actual fixed
    bill. The car buyer sees the expected ask in the car's full cost, which meets Motoring's transit
    comparison.
  - `Parking.quote()` is the interface for HO1's underwriting and a later renters' choice. Queued as BAY1.

## The interfaces HO1 reads

- **The pools:** `Parking.pools()` and `pool(recipe)`. Each gives:
  - S, I, L, V, the private bays and their use;
  - lettable, ask, anchor, carry, demand, unserved, receipts;
  - the common share, cash, call due, received and recovered, and the share billed.
- **Leases and bills:**
  - `leases()`: (cell, home, optional, extra, bill).
  - `billFor(cell, households)`: the cell's bill per household.
  - `receipts()` and `receipts(recipe)`: the month's bills. `realEstateReceipts()`: Real Estate's share.
- **Capital and rights:**
  - `capital(Form, structure, land)`: the homes' and the optional capital, phi, and the capital per bay.
  - `includedRights(inventory, key, owner, dwelling)`: the rights a title carries. A partial transfer moves
    them with it (ParkingCheck 14).
- **Common ownership:**
  - `transferToCommon(recipe, fraction)`, at condominium formation. It is refused past the whole, and for a
    negative, non-finite or unknown pool.
  - `settleCommon()` returns `Settlement(received, recovered)`.
  - `commonCash()` and `callDue()`; HO1 bills the call.
- **Quotes:**
  - `quote(home, dwelling, carsPerHousehold, householdsPerDoor)`: a household's monthly parking on that
    door at today's ask.
  - `newCarParking()`: what the next car would add.
- **Unserved, by reason:** `noSupply()`, `fullPool()`, `pricedOut()`, `noHome()`, `outside()`,
  `unservedByCell()`.
- **The money:** `Sector.PARKING_LET` on Real Estate's statement, `HouseholdBalance.getLastParkingBilled()`,
  `Game.getLastParkingCommonReceived()`.

## Old saves

- **No `parking` key:** no leases and no bills. The pools are rebuilt at the next allocation and the
  households lease afresh.
- **No `parkingLet` in SectorState:** it reads 0.
- **No conversion code:** both readings are correct, not wrong, so there is no SAVE_FORMAT bump.
- **The proof (ParkingCheck 16):** a save with the key removed, taken before any household leased a bay.
  That is what a pre-RES4 save holds.
- **A fixture rejected:** removing the key from a save whose households were mid-lease is not an old save.
  Real Estate's booked bays then have no payer, and the households' audit shows it.

## Held figures (AP5-AP8)

RES4 adds no writer of anything they hold:

- **BuildAdvice's need lists and school advice, the auto-builder's plan, the bank's book, the auction's
  book:** none of them reads Parking's state.
- **Real Estate's cash** moves only through the paths that already move it, at the same places in the
  month:
  - rent's own `sellOwnPriced` books the bays let;
  - `bookUpkeepSold` books the recovered carry, which is in transit to the next month (the HL1 pattern,
    counted by the audit).
- **The households' cash** moves in their existing settlement.
- **Changed formulas, not new writers:** `HousingMarket.quote`'s carry and Motoring's full cost. The held and
  the bare readings run the same code.

For the reviewer to confirm.

## Calibration against reality (sources)

A research helper read these on 2026-11-29.

- **Supply and use per dwelling:**
  - King County Metro, Right Size Parking final report (Aug 2015): 1.40 stalls supplied and 0.98 used per
    occupied unit, about 70% full at the overnight peak. The downtown core supplies 0.8 and uses 0.6.
    http://metro.kingcounty.gov/programs-projects/right-size-parking/pdf/rsp-final-report-8-2015.pdf
  - DDOT / Rogers et al., TRR 2568 (2016): 60% of stalls used across 115 buildings.
    https://ddot.dc.gov/sites/default/files/dc/sites/ddot/2016%20-%20DDOT%20TRR%20Report%20-%20Estimating%20Parking%20Utilization%20in%20Multifamily%20Residential%20Buildings%5B16%5D.pdf
  - Willson & Roberts (TRB 2011): ITE's low/mid-rise rate is 1.2 vehicles a dwelling; minimums are usually
    1-2 a unit.
  - Mobility Lab, Arlington (2013 and 2018): high-rises built at 1.12-1.55 a unit, 78-80% full at peak.
- **Cost per stall, before land:**
  - WGI via BD+C (2026): above-ground structure, $33,300 national median.
    https://www.bdcnetwork.com/building-sector-reports/transportation-facilities/article/55403221/parking-structure-construction-cost-up-6-in-2026
  - UCLA ITS, "No Such Thing as Free Parking" (Feb 2026, read through Streetsblog): underground $73,000 on
    average ($40k-$111k across 17 cities); above-ground $52,000.
  - VTPI / Litman (2026): surface $3,000-6,000; structured or underground $20,000-80,000; soft costs add
    30-40%. https://vtpi.org/park-hou.pdf, https://www.vtpi.org/tca/tca0504.pdf
- **Unbundled parking:**
  - Neighbor via Multifamily Dive (Jan 2025): an uncovered stall is $20 a month in Miami and $362.50 in San
    Francisco; Seattle $104/$139, DC $140/$221.
    https://www.multifamilydive.com/news/apartment-owners-parking-costs/736169/
  - Full-cost pricing cuts parking demand 10-30% (VTPI, citing Lehner & Peer 2019).
  - San Francisco's housing lotteries (Millard-Ball et al., Urban Studies 2022): 38% owned a car in
    buildings without parking, against over 81% with a space a unit.
  - King County's parking charges recover 6% of the parking's cost.
  - No US measurement of the share of households that lease once parking is unbundled was found.

The game against them:

- **Capital per bay: inside the range.** At the catalogue's prices, land included: C06 $22,500; C10 $70,000
  (structured or underground, just under UCLA's underground average).
- **The anchors: inside the range.**
  - At the catalogue's prices: C06 $109 a month (Seattle's range), C10 $338 (near San Francisco and NYC).
  - At a young today city's own structure and land values: $28.51 for every low-rise form (about Phoenix's
    $31); C10 $344, C12 $378, C13 $446 (docs/queue/RES4-parking.md, table a).
- **Shared bays per door: the urban-core end of the range.**
  - The catalogue's: 0.25 (C06), 0.33-0.5 (C07-C11), 0.6 (C12, C13).
  - Against: North American minimums of 1-1.65, suburban use of 0.98, the King County core's 0.8 supplied
    and 0.6 used, and a 1900 walk-up built with none.
  - Kept as the study's section 12 table. The stock is dense and older, and the one-car ceiling caps the
    need at about the households per door.
  - A city at real car ownership fills these pools: at 0.6 cars a household both measured pools are full.
- **The ask in a glut: consistent with the record.**
  - A mostly empty pool cuts its ask by the housing rule's glut pressure. At month 36 of the measured city,
    with its pools 26% let, the ask was 12% of the anchor.
  - King County's 6% cost recovery in oversupplied buildings is the same pattern.
- **The lease's price response: outside the real pattern.**
  - Lease take-up does not answer the ask: the arc elasticity is 0 from x0.5 to x2. The first funded need
    drops out only at x23.6 (x3.19 with cars held at 0.6), because the bill is 0.1-1.8% of take-home.
  - Real full-cost pricing cuts demand 10-30%, through car ownership and the choice of home. The model
    carries those only through Motoring's transit comparison and the housing budget's fixed bills.
  - A named limitation; BAY1 carries it.

## Measurements

docs/queue/RES4-parking.md, written by ParkingCheck 17:

- **(a) The recipe variants, C01-C14:** doors, private bays, included bays, shared bays, lettable bays,
  capital per bay, the anchor, phi.
- **(b) A 36-month today city**, the auto-builder on, seeded with C08 and C07:
  - **Households:** 603, 1116 and 1730 at months 12, 24 and 36, with 0.028, 0.040 and 0.102 cars each.
  - **Month 36:** C08 let 33.4 of its 128 bays (L/(S-I) 0.26) and C07 12.8 of 48 (0.27).
  - **The bill:** $3.22 and $3.84 a leasing household, 0.09% and 0.10% of take-home.
  - **Unserved:** 32.9 cars priced out (households with no slack after rent, at any ask), 1.5 with no
    supply, none for a full pool.
- **(b') The same city, households held at 0.6 cars:** both pools 100% let; the bill $41.84 and $53.89,
  1.39% and 1.78% of take-home.
- **(c) Fee sensitivity:** under the calibration above.
- **(d) 100% occupancy, a sensitivity and not a forecast:**
  - natural cars: a 0.74% yield on the optional capital, against 0.18% measured;
  - cars at 0.6: 9.29%, against 9.09% measured;
  - the anchors are struck on a landlord yield of 5.8%.
- **Low occupancy is the car model's.** A young today city has 0.03-0.10 cars a household over 36 months,
  so its occupancy sits under the real 60-80%. That is the car model's business (HT1-H holds CarCheck's
  rows), not RES4's.

## The checks

- **ParkingCheck, 569 checks in 21 sections, green (410 in 17 at the review).** Sections 1-9 test the model (117 checks):
  1. door() and addedCarNeed() against a brute-force enumeration (11).
  2. Exact capital and the study's anchors (11).
  3. Private, included, optional and extra billing (18).
  4. An unused included reservation and a no-car household (7).
  5. A full and an empty pool, low and high demand (16).
  6. Fractional quantities, S = I + L + V, and the guests (14).
  7. Incumbents and the route (11).
  8. The common pool and the struck share (14).
  9. A save round trip, and a corrupt save refused (15).
- **Sections 10-17 are city sections (293 checks),** each on a GameFiles.scratch fixture that causes its
  condition:
  10. A played city over 12 months (114). Every pool keeps S = I + L + V every month, and both money audits
      are exact. Real Estate's parking let equals the struck share, and the households' bills equal the
      receipts struck the month before.
  11. The common pool through real settlements (51). The upkeep sold reaches Real Estate's cash a month
      late, in transit, and the audit counts it.
  12. Construction (14): a site adds nothing, completion adds n x sharedParking, retirement trims.
  13. A shortage deletes no car (11).
  14. A partial transfer of rights (10).
  15. The allocated carry (57): homes plus facility equal the project.
  16. A reload and an old save (32).
  17. The measurements (4).
  18-21, the review's mends: an empty leased cell (18), the trust's interest (19), the trust as a deposit over
      ten audited months (20), and ScaleCheck's scaled copy (21). Sections 9-11 gained the mends' checks.
- **HousingMarketCheck, restated.** The unbuilt carry is allocated once, to the homes, while no bay of the
  form stands. A new check asserts that a form lets bays on a capital share only where it has bays to let.

## Limitations, left for later

- **Lease take-up does not respond to price.** Take-up is a binary affordability test, and at real prices
  the arc elasticity is 0. The price response runs only through Motoring's transit comparison and the next
  housing budget. Queued as BAY1.
- **A host's spare bay is not lent to a guest.** A guest's car needs a pool bay even where its host's door
  has a bay standing empty. This is conservative.
- **The bay ratios are the study's section 12 table, at the urban-core end of the real range.** A city that
  reaches real car ownership fills its pools.
- **The common account has no governance yet.** Its call due accrues until HO1 bills it. HO1 also forms the
  condominiums that call `transferToCommon`.
- **The builders' forecast counts no parking receipts.** HO1 owns the builders' quote. An unbuilt form's
  homes carry the whole project's carry, so building is no harder than before RES4.
- **RES4 adds no surface lot and no parking structure as a choice.** "Construction alternatives" (spec 12)
  are recipe variants, and the builders' choice of variant is HO1's and the later builder-mix experiments'
  (spec 4.5).

## For the manual

This batch does not edit the manual; these are notes for whoever next edits it.

- **Real Estate's statement** gains a "Parking let" line: the bays its pools let to households this month.
- **Households pay for their parking** with their fixed bills, beside the account fee and the home fuel. The
  People screen's fixed bills include it.
- **A car's full cost**, which Motoring weighs against a transit pass, includes the parking a new car's door
  would pay.
- **Where bays come from:**
  - Apartments with shared parking let bays to households whose cars have no bay of their own. A mixed
    building's larger homes come with an included bay.
  - Houses have their own driveway bays and pay nothing.
  - A short pool leaves cars unparked. No car is lost; the shortfall is counted.

## The review's mends (REV-RES4 on 8c5176afa, six P1s)

1. **A booked bay on an empty cell is unsettled.** A cell whose households fall to exactly zero before the
   settlement used to add its per-household bill times zero, so its struck bill was never unsettled. It now adds
   the cell's whole struck bill: `HouseholdBalance.setParkingTotals`, `billFor(key, 1)`, at HouseholdBalance.java:1604,
   wired at Game.java:17243.
   - ★ **The same zero hid the rent.** The empty cell's struck rent (`rentBill × 0`) had the same fault.
     ParkingCheck 18's households audit was off by exactly that cell's `rentFor(key, 1)` until the rent took the
     same mend (`setRentTotals`). This was RES3's line, mended here because the fixture's audit needs it.
   - **Caused** in ParkingCheck 18 (`emptyCell()`): a leased cell is held at none for a month, and struck less
     billed is the bill. It is red without the line: 2 FAIL, the households residual 0.0352 = the bill.
   - At settlement, `housingCellCount(c)` and `c.households` agree for every positive cell (a gap of 6.9e-18).
2. **Parking on the load path.**
   - `Game.wireTypedStatements()` (Game.java:4335) installs the typed rents and parking on both the month's path
     and the load's (:4326, :4373), so a loaded statement carries both before any press.
   - The month's parking billed is saved as `DataSave.householdParkingBilled` (Game.java:18578, read at :23753).
     An old save reads 0, and there is no format bump.
   - SaveFileCheck's new section (SaveFileCheck.java:4672) checks that the bill reloads to the bit, that 90 of 90
     statements are alike before a press with a nonzero parking line, and that a save without the key reads 0.
     It is red without the mend: 4 FAIL.
3. **The next car's quote follows the reprice.**
   - `month()` keeps each pool's added need (`PoolState.addedNeed`) and the weight (`newCarWeight`, saved).
     `reprice()` re-strikes `newCarParking` at the asks it sets (Parking.java:509, `newCarQuote()` :513), with no
     allocation in between.
   - **Caused** in ParkingCheck 9: a fixture's reprice moves the asks and the quote to them, to the bit, and a
     reload keeps it. ParkingCheck 10 checks every played month: the quote equals the asks the month left,
     positive in 12 of 12 months.
4. **The trust cash is a bank deposit.**
   - Every pool's `commonCash` is in `getSectorDeposits()` (Game.java:17942), so it is in M2, in the bank's
     deposit base (`bank.refresh` reads the same figure, :5318) and in `DataSave.setBankDeposits`.
   - In the sectors' interest split, the trust's share goes to the common accounts
     (`Parking.creditInterest`, Parking.java:648; `PoolState.commonInterest`, saved), never to Real Estate's cash
     (Game.java:15009).
   - ParkingCheck 19 covers the credit: pro rata, reset, saved, redenominated, refused when not finite.
     ParkingCheck 20 runs 10 audited months, with `BANK_CAPITAL` injected so the probe's bank pays interest. It
     checks deposits, M2 and the base against the trust, the interest conserved and split, and the audits exact.
     Red without the mend: 46 FAIL.
   - ParkingCheck 11's "its cash is what settleCommon leaves" is restated as cash - paid + the month's interest,
     since the interest now lands there.
5. **A snapshot must agree with itself.**
   - `validate()` refuses a pool whose lettable bays are not its supply less its included rights (Parking.java:701;
     a form with no capital lets none and asks nothing).
   - It also refuses a pool whose receipts are not exactly the sum of its leases' bills (:712). `allocate()` and
     `redenominate()` now strike the receipts as that sum, in the leases' order.
   - ParkingCheck 9 causes each case: a cent over, one bit under, lettable + 1, included + 1, each refused with
     the model intact; the model's own and the redenominated snapshots restore.
   - **The second look** (on c759c9895): the clamp let an all-included pool (C14 in `busy()`, nothing to let)
     hold one more right than its bays. `validate()` now refuses included rights above supply before the clamp
     (Parking.java:702), as HousingRecipe refuses them in a recipe. ParkingCheck 9 causes it: red (1 FAIL)
     without the guard, green with it.
6. **The ensemble** ran after the mends, on the box at 643e01499: PASS, hard 10 of 10 (below).

Also from the second slice: ScaleCheck's copy did not scale the parking state, so its K-fold city parked one
city's leases. It now scales it (ScaleCheck.java:1841, the receipts re-summed from the scaled bills), and
ParkingCheck 21 shows it: a scaled save loads, and every pool figure is classed extensive or intensive. Without
the scaler, 5 FAIL.

## The checks run

The named harnesses ran on the laptop, one at a time, with `./batch-check.sh <name>`:

- **`--fast`:** compile, maps, Stale (0 firm findings) and tree.
- ParkingCheck, HousingMarketCheck, HousingCheck, HousingInventoryCheck, HousingChoiceCheck, HouseholdCheck,
  HouseholdFlowCheck, SectorStatementCheck, SaveFileCheck, ReadPathCheck, ReloadCheck, ScaleCheck and
  MoneySignCheck: exit 0. After the unbuilt-quote mend, HousingCheck, HousingMarketCheck, ParkingCheck and
  HouseholdFlowCheck ran again; all exit 0.
- Three harnesses exit 3: their only reds are main's known ones.
  - HousingDoorCheck: 2 FAIL lines, known.
  - DenominationCheck: 8 lines, DK1's rows.
  - CarCheck: its one fixture line, HT1-H's row. Of CarCheck's three rows, only that one fails here;
    the other two pass on the laptop, and the dry run judges all three on the gate box.
- HousingCheck went red once, on "the landlords still order a home the city could not staff" ("rent does not
  cover a new Low-Rise Apartments"). That red was the unbuilt quote's (1 - phi); it was mended (the calls
  above) and is green since.
- The pick (`sh tools/pick.sh origin/main HEAD`) is ALL, because AllChecks changed; review is needed (saves:
  DataSave.java). The whole suite runs at the dry run.
- **After the review's mends (643e01499):**
  - The slices ran these, each alone, all exit 0: ParkingCheck, SaveFileCheck, HouseholdFlowCheck, ReloadCheck,
    MonetaryCheck, SectorStatementCheck, ReadPathCheck and ScaleCheck.
  - On the final tree, these ran again, each alone: HouseholdFlowCheck, ReloadCheck, HousingMarketCheck,
    MoneySignCheck and HousingCheck, all exit 0.
  - DenominationCheck and CarCheck exit 3 with the same known reds as before (DK1's 8 rows, HT1-H's one).
  - `--fast` exit 0, Stale 0 firm findings.
- **The dry run** (`sh tools/gate.sh RES4 --dry-run`, the box, run /home/jerus/cbs/runs/cbs-gate-RES4-2g6fmXw3, at
  edc6a4f5f, origin/main merged): gate exit 0. The suite took 1,453 s and exited 3: its only reds are main's known
  lines. `sh tools/known-reds.sh RES4 docs/queue/RES4-ship.md` exit 0.

## The ensemble (REV-RES4 6)

**PASS: hard criteria 10 of 10** (label RES4, the box at 643e01499, 80 of 80 runs, scored against
docs/ensemble/0.9.224.md; the baseline is docs/ensemble/RES4.md).

- **M1 (the money audit)** held in every policy: 0 months failed.
- **F1 (findings)** was 0 of 16 in AUTO2, ZERO_SLACK, SHOCK and HIGH. ZERO_HOT had 1 of 16, the same window
  finding as the baseline ("the window lent beyond eligible collateral after haircuts"). That is at the
  baseline's 1, so it is now PASS where the baseline scored FAIL.
- The second look's mend is a restore guard no played state reaches, so this run stands for the final model.

Four info verdicts changed. They are the notes' to report, not a ship stop:

| policy | criterion | RES4 | 0.9.224 |
|---|---|---|---|
| AUTO2 | A1, inflation m240-end | 2.99% [2.22 to 3.34], 9/16 in band | 2.91% [2.31 to 3.36], 12/16 in band |
| AUTO2 | A3, deflation spell; final/peak population | 0 [0 to 13]; 98.89% | 0 [0 to 4]; 99.92% |
| ZERO_HOT | H2, inflation m342-402 against the twin | +1.19% [-8.19 to 4.63], 13/16 below | +0.71% [-5.45 to 3.36] |
| SHOCK | T2, final population | 245,108 [58,095 to 775,621] | 340,984 [79,516 to 486,029] |

**Final population (T2) across the policies:**

- AUTO2: 7,360,622, down 6.6%.
- ZERO_SLACK: up 6.6%.
- ZERO_HOT: unchanged.
- HIGH: 114,255, down 21%, still a pass.
- SHOCK: down 28%.

**The two stressed policies are noisy from version to version.** SHOCK's median was 177,650, 197,311, 203,784,
159,928, 224,030 and 340,984 over the six baselines 0.9.218-0.9.224 (there is none for 0.9.220). HIGH's ran from
74,812 to 143,856 over the same six. 0.9.224 was the high point of both. RES4's medians sit between 0.9.224's and
the earlier five's, above every one of those five. This run cannot tell parking's part from that spread.

**What the mechanism would do:** a leasing household's parking bill is under 0.1% of its take-home in the
measured city, and about 1% at 0.6 cars a household (docs/queue/RES4-parking.md). That would act in the AUTO2
direction, a few percent fewer people, and no more.

