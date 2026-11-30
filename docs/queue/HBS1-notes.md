# HBS1 notes: a save right after a hand build reloads exactly

Builder: Claude (Opus), headless, batch/HBS1 on origin/main 4bda8ecc3 (0.9.227). The finding is
`docs/queue/RG1-notes.md`, REV-RG1 item 3.

## 1. What differs, measured on main

Four scratch tools (under `target/hbs1/`, not committed): the live game and its reload walked field by field by
reflection, then both pressed two months; the live city's differing fields put on the reload group by group and
bisected to the fewest that make the next two months equal; the same over the acts a player makes between two
presses; and over the foundings. "Off" is the loaded city less the live one, in $k.

**The state is the founding's, not the build's.** A city is founded in month 1 and its first press runs that month.
Saved before it, whatever has been ordered, it reloads wrongly; from the first press on it reloads to the bit, orders or
none. The hand build only changed the number.

| saved (nothing pressed) | cash off, 1 on | 2 on | people, 1 on |
|---|---|---|---|
| the founding | +1.1697 | +2.3287 | 14 for 12 |
| founded the 1900 way, on gold | +0.9914 | +1.7244 | 16 for 12 |
| a House ordered | +1.1699 | -12.5997 | 15 for 12 |
| a Gravel Road | +1.7405 | +1.1366 | equal |
| a Paved Road | +3.0645 | | equal |
| an Elementary School | +8.5435 | +3.0626 | equal |
| a Walk-in Clinic | +3.1052 | +2.9341 | equal |
| a Wind Farm ordered (cash and ground set) | +1.5777 | +2.6283 | equal |
| a Wind Farm standing (the harness's instant build) | +1.1691 | +0.2879 | 15 for 13 |
| a zone and its sales tax | +0.0033 | +0.0045 | equal |
| two orders; the same with one taken back | +0.0033 | +0.0045 | equal |
| into a game that has played another city, a House | +1.1699 | -12.5997 | 15 for 12 |

REV-RG1's own city (`FarmlandReserveCheck.city()`) is 1.1539 off at month 0 on 0.9.227 and 1.1548 with the Wind Farm
(its 0.99 and 1.33 were 0.9.218's), and 0 once a month is pressed; with this batch 0, 0, 0 and 0.

At a month already pressed (month 2, 7 and 13) every one of these is 0 on main, in cash, people, every pool and every
leaf of the two saves a month on: the sites of all the kinds, two, a cancel, a cancel a month in, a site part done, a
rush, a paving, a demolition of each city building that stands (`demolish()` closes it as the next month starts), the
policy dials, a bond.

**The fields** (706 differ at a bare founding's load; the bisect's fewest, 138 groups to these, with what each feeds):

| field | live | loaded on main | set at the load by | feeds in the first month |
|---|---|---|---|---|
| `economyManager.pricePerWatt`, `...Industry`, `pricePerWaterUnit`, and every sector's copies | 0 | the rate | `rebuildSimulationState()` | the first month's power and water bills |
| `economyManager.wageRates[]`, every sector's `fill[]` | 0 | the ladder, 1 | the rebuild's `updateEcon()` | the wage bills and the outputs planned |
| `populationManager.jobs[]`, `totalJobs` | 0 | the yard's 49 posts | the rebuild's `updateJobs()` | migration (the people) |
| `utilitiesHandler.energyRatio`, `latest*` (rows, record, grid costs) | 0, none | 1, a dispatch | the rebuild's `updateServices()` | the first strike reads "the completed flow" |
| `businessInvestment.bank` | null | the bank | the rebuild | the month's plans that ask for a branch |
| `bank.branches` | 0 | 1 | `refreshBank()` at the load's end | the bank's month |
| `retail` and `realEstate` `.expectedMonthly` | 0 | 0.00165 | `handOnExpectations()` in the load | the shelves' and the rents' drift |
| `worldMarketTried` (and the world's market, solved) | false | true, solved | `restoreWorldMarket()` | the first month's world prices |

The last is not saved state either: a founding on paper has no market until its first month builds it, and one on gold
has one not solved. None of it is a thing the save lacks: each is a figure a month strikes, which the live city does not
have yet. (`world.head`, `levels[]` and the templates' `foundingCashCost` are on the bisect's list too, coupled: put one
of the pair back alone and the other is wrong; they are no defect.)

## 2. What was built

- **Game, THE FOUNDING MONTH** (beside `rebuildSimulationState()`): a save whose month is `FOUNDING_MONTH` strikes nothing
  as it loads. `handOnExpectations()`, the rebuild and `refreshBank()` are not run; a world market is built only where
  the save says the founding built one (the gold's), and not solved. `keepTheFoundingState()` puts back what waits for
  the rebuild and is the save's own (the workforce, the households' unplaced and doubled, the landlord's and the
  builders' counts, the power book, the homes' sale, the month's fuel) and what the founding strikes and the load had only in
  the rebuild (the wage table, off the founding's ladder). `buildWorld()` has founded the Game's other figures, as it
  founded the live city's. Section 2a has every statement skipped.
- **Bank.reset()** empties `carryBook`. It was the one derived figure of the bank the reset left; `refreshBank()` hid it
  at a load. Without the line a founding loaded into a game that has played another city opened its bank on that city's
  lending abroad (162.42 in the first month's lines).
- **SaveFileCheck, HBS1's section** (318 checks, about 55 s here, scratch folders, slot 10): the founding, the 1900-gold
  founding, a plant ordered and one standing, a house, a road, a zone with its tax, a school, a clinic, two orders, two
  with one cancelled, a reform of the currency before the press (today's with a house, 1900's, 1900-gold's), a city mid-construction with a further order and with a cancel, and four loads into a game that has
  played a year of another city (today's city in the game and today's, 1900's and 1900-gold's loaded, and a 1900-gold city in the game and today's loaded; its
  drivers or homes burning fuel). Each saved, loaded and, BEFORE any
  press: every job's wage, the month's fuel, every field of the two games (`WholeState`, by reflection, the named
  exceptions with their reasons), the two cities' own saves leaf for leaf and byte for byte. Then pressed twice beside the live city;
  the cash and every pool of the money audit to the bit, the people, and the two saves after each month leaf for leaf.
- No saved field and no format bump: a month-1 save from before reads right now, as every other save reads as it did.
  The pick is ALL (`Bank.java`, 52 readers).

**★ Compute, not save.** Saving these would be dozens of figures for one month of a city's life, and an older save would
still read wrongly. They are a pure function of the save's month. **★ The same skip for every save at month 1**, hand
build or none, since the finding is the founding's.

**★ Not built: an instant build on a played city.** The player's orders are sites (`buildStack(t, n, false)`; `ui/`, the
auto-builder); `true` places a building complete and is the harnesses' and the playtest's village only. Placed between
two presses of a played city it does reload off: the live city's posts, fills, road capacity and shop and landlord water
are the last month's strike, and the rebuild reads the new building. A Wind Farm on a month-7 town: 0.0159 in cash and 9
pools; on a month-13 town with five kinds, 0.0007 and 2 pools. Withholding the placed units around the rebuild would cost a saved key and a
second path in `BuildingManager` for a state no player reaches: queued as INP1.

## 2a. What the load skips in the founding month, statement by statement (REV-HBS1)

The two P1s were one class: a thing the skipped code put back or struck that a founding does have. Every statement of the
three, marked **strikes** (the founding does; the load puts it back), **keeps** (the save's own, waiting in a pending field;
the load puts it back) or **none** (the founding month has struck none, so the live city's is what `buildWorld()` left, and so
is the loaded one's).

| `rebuildSimulationState()`, in order | founding |
|---|---|
| `jobs[]` off the buildings, `addResearchPosts()` | none (0 posts) |
| `restoreWorkforce(pendingWorkforce)`, or `recomputeWorkforce()` | **keeps**: put back |
| `updateJobs(jobs)` | none |
| `takeWagesFrom(labourMarket)` | **strikes**: the ladder's table (`initialize()`, `layTheLadder(true)`); `setWagesPerType()` at the load, in the saved unit (below). **Mended (P1 2).** ★ The founding's statement, not the rebuild's: the market's figure is an ulp off it in today's, and a minimum wage set before the first press is in the market's table and not yet in the live city's |
| `UpdateTotalWagePerType()`; the services' `updateServiceWages()`, `updateJobFillRate()`, `setPopulation()`, `updateServices()` (twice) | none |
| the economy's `setPopulation()`, `setHouseholds()`, `setOccupiedHomes()`, `setHouseholdCount()`, `setHousingSeekers()`, `setMarginalHousingCost()` | none |
| `acceptTypedHousing()` or `noteUnplaced(house())`; `restoreRentWeight()` or `setRentWeight()`, the landlord's | none (no market has cleared, no rent weight) |
| `adoptCarriedUnplaced()`, `adoptCarriedDoubling()` | **keeps**: put back |
| `businessInvestment.setFamilies()`, `.setBank()` | none (the first press hands them) |
| `setSeniors()`, `setOutsidePayments()`, `setTotalJobs()`, `setTotalWage()`, `setWageDetail()` | none |
| `seedLoadedRatio()`, `setEnergyRatio()`, `setWaterRatio()` | none |
| `setRailShare()`, `setSeaShare()`, `freight.reapplyBand()` | none |
| `setCarOwnership()`, `setCommute()`, `updateTransitFare()` | none |
| `motoring.restoreFuel()`, or `setFuelBill()` | **keeps**, and 0 where the save has none: `Motoring` outlives `buildWorld()`, so the other city's stood. **Mended (P1 1)** |
| `homeFuel.restoreSale()` | **keeps**: put back |
| `setRoadRatio()`, `setHealthRatio()`, `setHealthcare()`, `setEducation()`, `setSafety()`, `setTransit()`, `setTransitUpkeep()` | none |
| the economy's `updateJobFillRate()`, `updateWages()`, `updateEcon()` | none (fills 0, rates 0) |
| `restoreLoadedCapacity()`, `restoreLoadedWorkFill()`, `restorePendingPower()` | **keeps**: put back |
| `setPowerPrices()`, `setPowerSeason()`, `setPricePerWaterUnit()`, `refreshEconPrices()` | none (0) |
| `updateBusinessCredit()`, `priceTheDebtMarket()`, `updateInterest()` | none of the rebuild's: the load prices the debt market again at its end, with the save's own market over it |
| `setBilledRevenue()`, `setUtilityIncome()`, `refreshHouseholdAccounts()` | none; the load runs them again over the saved statements, and the first month strikes them anew |
| `refreshGovernmentAccounts()` | none; the saved month is put over it |

| `handOnExpectations()` | founding |
|---|---|
| `businessInvestment.setExpectedInflation()` | none (0 until the basket is based) |
| `retail.setExpected()`, `realEstate.setExpectedMonthly()` | none (0 until a month hands them on) |

| `refreshBank()` | founding |
|---|---|
| `bank.refresh()` (branches, deposits, loans, paper) | none; the saved deposit book and held books are put back after it, as at every load |
| `setUnearnedDiscount()`, `setWeightedBook()`, `setMortgageBook()`, `setSectorLoans()` | none (0: paper sold between presses is on no book until the settle) |
| `strikeBankBonds()` (`setBondBook()`, `setConcentration()`) | none |
| `setCarryBook()` | none; `Bank.reset()` empties it |

Found by the comparison before a press, and mended with them: four lines of the load that struck what the founding month has
not, seen in the resave or a figure (`hotMoney.setMonth()`, the land price pushed to the economy and its relief, the
concentration charges with `updateRates()`), and two objects whose month flags the load set (`foreign.forgetMonth()`,
`freight.forgetRailService()`: the rail's steam and patent for an invoice, saved as 0 for "no month hauled").

**The comparison** (scratch tool, reflection, live beside loaded before any press; 12 acts x today, 1900 and 1900-gold x a fresh game and
used games: today's of 12 and 60 months, with 0.0107 and 0.3285 of fuel, and 1900-gold's): the resave is byte for byte equal in every
case; no field differs that does not differ on main's load too, but one cache (`monthPosts`). Into a fresh game 38 to 53 groups of
fields differ against main's 148 to 157; every one is in `WholeState`'s list in the check, with its reason:

- files, writers, what a screen counts; the last order's receipt; caches filled at their first reading;
- what the load read off the save for the first month to adopt; none at a founding and restored as none (an empty table for null);
- struck by the load and again by the first month before anything reads it: the sheet's dated tables, `primeRate` and
  `insuredMortgageRate`, the utility's "billed by the statement", the households' `spendFactor` and satiation price, 1900's sickness
  factors (R6f), the `month` stamps. ★ Not gated: a press strikes each before a reader, and 88 + 80 acts made AFTER the load, then 3
  presses, are exact into fresh and used games of today, 1900 and gold (`target/hbs1/after*.txt`);
- `founding.onGold` (read at the founding alone), the land market's month, the reserve's price (struck as a reserve is set).

Into a game that has played another city the list gains about 50 fields (`PLAYED`): NGR1's, main's as much as this branch's (its load leaves
`luxuryCounter`, the last audits, the households' last purchases, `lastAdultMortality`); each month strikes them, and the pressed months are exact.

**Each line is needed** (one removed at a time, the section of 254 run): the wage table out, 6 red; the fuel 18; `forgetRailService()` 20; `forgetMonth()` 14; the landlord's
count 14; the builders' 14; the power book 14; `hotMoney.setMonth()` ungated 42; `handOnExpectations()` 43; `refreshBank()` 28. The workforce's and the
homes' sale's put-backs turn none red, a founding having 0 of each.


## 2b. Which of it is money, and in what unit (REV-HBS1's second look)

A city reformed before its first press is saved with its unit (100, say) and its money divided; what the load writes must be in
that unit. `keepTheFoundingState()` writes, by name:

| what | money? | in the saved unit by |
|---|---|---|
| the workforce, the households' unplaced and doubled, the landlord's count | no: people, homes | - |
| the builders' `restoreLoadedWorkFill()` | no: a share | - |
| the wage table (`setWagesPerType()`) | **yes**: the ladder's, in founding money | `populationManager.redenominate(1 / unit)` after it, as the reform divided the live city's. **Mended**: at unit 100 the loaded table was 100 times the live one |
| the fuel's month: the bill and the imports (litres no) | yes | the save's own figure, put back as read: 0 in a founding month, in any unit |
| the homes' sale (`restoreSale()`): bill, cost, imports | yes | the save's own, scaled by the reform (`homeFuel.redenominate()`); none in a founding month |
| the power book (`restorePendingPower()`) | yes | the save's own, scaled by the reform (`UtilitiesHandler.redenominate()`), put back as read |
| `freight.forgetRailService()`, `foreign.forgetMonth()` | no: an unset (NaN, null) and a flag | - |

The skipped strikes' replacements write no money: what `buildWorld()` founds is zeros, flags and counts, and what is in founding
money among them is seeded off the unit by the load itself (`seedConstants(unit)`, `setMoneyUnit()`, the templates' prices), at every
month, after `denomination.restore()`. The walker over a reformed city says so: one field off by a factor (the wage table, mended) and
otherwise one rounding step in the seeded constants (a load divides by the unit where the reform multiplied by its scale), 6 names at 100 and
15 at a factor of 7, main's as at every month; the check gives those six a tolerance of 1e-15 (`WholeState.RESEEDED`) and everything else none. Two
reforms in a row (10 x 10) leave the wage table one rounding step apart from `1 / unit`'s, as the seeded constants are, and
`foreignAccounts[18]` (the parity base) a step apart a month on: main's at every month, and nothing else.

**The player cannot reform before the first press**: the button needs a price index of `Denomination.UNLOCK_AT` (10) and the index is 1
in a founding (the basket is not based yet), 30 of 30 readings in three foundings, two of them 1900's; the check asserts the refusal and reforms by the
harness's door (`reformCurrencyForTest(100)`). The mend is kept for the class, and the comparison with its mutation is the check's: the line out
turns 6 red.

## 3. The checks

- **The fixture on main** (main's `Game` and `Bank` under the branch's `SaveFileCheck`): 197 of its 318 red: 36 of 40 readings of the
  cash, 36 of the pools, 36 of the saves' leaves and 22 of the people after a press, and before it 13 of 20 wage tables, 18 of 18
  whole states (212 to 221 fields off), 18 of 20 saves, leaf for leaf and byte for byte. On the branch as reviewed (7e89aba83), before the three reformed cases: 57 of 270 red, every one before a press but
  six (fuel carried into the pressed months, 0.0000454 in the households' savings), the two P1s among them. On the branch now 0 of 318; on d6af00030, 6 of 318, the three reformed wage tables and the three states.
  The mid-construction cases are green on main too, as they should be: a month had been pressed.
- **Wider, by scratch tool, on the branch:** eight foundings (default, lean, insane, the Historical path, 1900, gold,
  1900 and gold, an Earth city) each with eight acts before the first press (nothing, a house, a road, an instant
  house, land, a bond, taxes, the auto-builder on), each with a load into a game that has played another city and a load of a
  load: 0 off everywhere but the land purchase (below), pools, people and save leaves, three months on; again after the mends on 0.9.228
  (the land purchase's 4 leaves the only ones off, in seven foundings).
- **The default trace** does not move for a city never saved: six cities (default, 1900 on gold and the Historical path, bare
  and as a town) played 60 months under main's classes and the branch's give the same digest of the whole save
  (`target/hbs1/trace-main.txt`, `trace-hbs1.txt`). The code a never-saved city runs is the founding month's name for the
  literal 1 and a `carryBook = 0` that a fresh `Bank` already holds. No ensemble. The mends are in the load's path and in `Freight.resetExtras()`
  (same assignments, moved into a method): the six digests equal again on 0.9.228.
- After the mends, on main 0.9.229: `--fast` exit 0 (0 firm), and one at a time, green: SaveFileCheck (the section 270 of 270), ReloadCheck,
  SaveSlotCheck, ReadPathCheck, EarthFoundingCheck, MoneyDatesCheck, LicenceFeesCheck, HistoricalLicenceCheck, FarmlandReserveCheck,
  ZoningCheck, CarryTradeCheck, YoungBankCheck, FitoutCheck, LandNationsCheck.
- Before the mends, one at a time: SaveFileCheck, ReloadCheck, SaveSlotCheck, ReadPathCheck, FarmlandReserveCheck, BankCheck,
  EarthFoundingCheck, CarryTradeCheck, ZoningCheck, MoneyDatesCheck, YoungBankCheck: green on 0.9.227. CentralBankCheck (drawn in by BankCheck's name) was ended by the laptop's 1,740 s limit at its section 21 with no other FAIL; the dry run runs it.
- **The default playtest's eight traces** (`-Dplaytest.trace`, both data files named, 2,405 months, one JVM each): main 0.9.229's classes
  (`Game`, `Bank`, `ForeignAccounts`, `Freight` of ca3527fc8 over the branch's) and the branch's (00ce0267d): byte for byte the same, by md5 -
  t-bank b17dc762fee390f0a29891d7594ebb5d, t-bonds e7d8202f1966da022dc94abd5466c7fd, t-borrow 85e65a1f353fea983a8471301c1d2bbe, t-build
  6f749e8b13e286303b690bdde7cdd00a, t-house 666ae162b6ecb1cbfb5b7eecca2b903e, t-labour c9d7ad5b039023e74215c6aca4edbd3f, t-month
  e599abf6dfdaba032904fb9a5f5aa453, t-pop 8b933a09640ba7e95ac99d85e5028ebf. No ensemble.
- The second look's mend (the unit) is at 00ce0267d: the section 318 of 318, by scratch run.
- **The dry run** (gate box, run `cbs-gate-HBS1-cNnmD0qh`, 2026-11-30, branch 27833b5c3 on main d6b54d4e5 = 0.9.231, pick ALL): exit 0; 264 harnesses run, 247 passed, 17 known red
  (every line main's), `unnamed.txt` empty, Stale 0 firm. SaveFileCheck and CentralBankCheck green.

## 4. Found unsaved or unreset that is not a hand build's (queued)

- **LPM1** - land bought between two presses: `LandManager.landPurchasesThisMonth` is not saved, so a city that buys a plot
  and is saved before the press shows the purchase missing from the month it comes to (the government's land line, the
  balance of payments' two land lines and the treasury's residual: 3.62 at a founding, 0.106 at a month-7 town). No
  money moves: cash, pools and the next month's books are exact.
- **NGR1** - a new city founded in a game that has played another is not the city founded in a fresh one: about 100
  fields stand (`Bank.securities`, `openingEquity`, `customers`, the household prices, `retainedOpening`...), the bank's founding
  share issue (828.27) is not made, the cash is 829.30 off at its second month on and 9 people differ at its third.
  On main with or without this batch; the player reaches it by founding from the main menu after a game.
- **INP1** - above.

## 5. For the manual

Nothing: a save made before the first month is pressed now comes back as the city it was. No rule or screen changes.
