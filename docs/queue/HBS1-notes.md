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
  builders' counts, the power book, the homes' sale). `buildWorld()` has founded the Game's figures, as it founded the
  live city's.
- **Bank.reset()** empties `carryBook`. It was the one derived figure of the bank the reset left; `refreshBank()` hid it
  at a load. Without the line a founding loaded into a game that has played another city opened its bank on that city's
  lending abroad (162.42 in the first month's lines).
- **SaveFileCheck, HBS1's section** (154 checks, about 20 s, scratch folders, slot 10): the founding, the 1900-gold
  founding, a plant ordered and one standing, a house, a road, a zone with its tax, a school, a clinic, two orders, two
  with one cancelled, a city mid-construction with a further order and with a cancel, and a load into a used game.
  Each saved, loaded, pressed twice beside the live city; the cash and every pool of the money audit to the bit, the
  people, and the two cities' own saves after each month leaf for leaf (the households, the goods and the rest).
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

## 3. The checks

- **The fixture on main** (main's `Game` and `Bank` under the branch's `SaveFileCheck`): 82 of its 154 red, 24 of its 28 readings of the
  cash (the table above), 24 of the pools, 24 of the saves' leaves (588 to 1,709 off) and 10 of the people. On the branch 0 of 154.
  The two mid-construction cases (four readings) are green on both, as they should be: a month had been pressed.
- **Wider, by scratch tool, on the branch:** eight foundings (default, lean, insane, the Historical path, 1900, gold,
  1900 and gold, an Earth city) each with eight acts before the first press (nothing, a house, a road, an instant
  house, land, a bond, taxes, the auto-builder on), each with a load into a game that has played another city and a load of a
  load: 0 off everywhere but the land purchase (below), pools, people and save leaves, three months on.
- **The default trace** does not move for a city never saved: six cities (default, 1900 on gold and the Historical path, bare
  and as a town) played 60 months under main's classes and the branch's give the same digest of the whole save
  (`target/hbs1/trace-main.txt`, `trace-hbs1.txt`). The code a never-saved city runs is the founding month's name for the
  literal 1 and a `carryBook = 0` that a fresh `Bank` already holds. No ensemble.
- After the merge of main 0.9.228 (MKR1, the clearing): the section 154 of 154 again, SaveFileCheck green, `--fast` exit 0 (0 firm).
- The harnesses run one at a time: SaveFileCheck, ReloadCheck, SaveSlotCheck, ReadPathCheck, FarmlandReserveCheck, BankCheck,
  EarthFoundingCheck, CarryTradeCheck, ZoningCheck, MoneyDatesCheck, YoungBankCheck: green on 0.9.227. CentralBankCheck (drawn in by BankCheck's name) was ended by the laptop's 1,740 s limit at its section 21 with no other FAIL; the dry run runs it.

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
