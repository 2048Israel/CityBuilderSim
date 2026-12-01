# PL1 - the notes

A building's power draw follows what it does. Brief: `docs/queue/PL1.md`. Branch `batch/PL1`, from main 0.9.228
(ddbe3a946), main merged at 0.9.229 (ca3527fc8). ★ marks a call taken without asking, with its reason.

## 1. What it was, and what it is

A building drew its template's `powerBought()` whatever it did: staffed or not, ordered or not, in ore or out of it.
Now its draw is `PowerDraw.factor(t, a) * t.getElectricityConsumption()`: a standing share that no output moves, and
the rest in proportion to the activity `a` its sector settled, less what its own plant made at its run. A full
works draws what it drew, to the bit (`factor` returns exactly 1 at an activity of 1 or more).

Two activities, since REV-PL1 (section 6b): what it ASKS the grid for (`powerActivity`, the power's ratio nowhere in it),
and the RUN it had (`powerRun`, what the month made of its nameplate, the ratio in it), which is what its own furnaces and
ovens generated at. They are one number in a month the power was whole.

- `PowerDraw.java`: the standing shares, the formula. `BuildingsTemplate.drawAt/genAt`, `powerBought/powerSold(asked, run)`.
- `Sector`, THE POWER IT DRAWS FOLLOWS WHAT IT DOES: `settleActivity()` strikes one activity, one run and one planned activity a
  template a month, in `Markets.clearMonth()` after every good is made and before the orders end. Saved (`SectorState`).
- The readers below read that one figure, so the load, the water works, the bill and the utility's invoice are one draw.

## 2. The readers of the draw

| reader | figure | verdict |
|---|---|---|
| `ServicesManager.gridDraw` (the load, the water works' draw, the billed draw) | settled activity | moves |
| `ServicesManager.worksPower` (what the works sell the grid) | the run made, past the request | moves |
| `EconomyManager.setElectricityConsumption` (a sector's draw, its surplus, its high voltage share) | settled activity | moves |
| `Sector.getPowerMade` (the run), `getPowerDrawn` and `getGridDraw` (the request), read by `IndustryView`, `SectorStatements` | settled | moves |
| `Freight`/`Haulage.haulageShareOf` (the yard's power among its costs) | settled activity | moves |
| `HeavyIndustry`'s electrolyser saving, `ServicesManager.electrolyserSaving` | the works' activity (a kilogram made) | moves |
| `UtilitiesHandler.getPlannedConsumption`: `BuildAdvice` (need, card and warrant), `WorksValue`, `AdviceValueOracle` | planned activity | moves |
| `Sector.getElectricityCostAtRun` in `getCostPerUnit`, `getMarginalCostPerUnit`; `EconomyManager.purchaseBudget` | planned activity | moves |
| `SpreadPlanner.ownCosts` | the rate it weighs the unit at | moves |
| pending and added units in `BuildAdvice`, `WorksValue`, `AdviceValueOracle` | nameplate | keeps ★ 6 |
| `BusinessInvestment.runningCostOf`, `EconomyManager`'s start-up bill, `Recipes`, `RecipeChanges`, `EquipmentFit`, `EquipmentForms`' weighing | nameplate | keeps ★ 8 |
| `BuildCard`, `BuildScreen` | nameplate | keeps: what the building needs |
| steam coal (`Sector`, R0c) | nameplate, cut by the order as before | keeps ★ 9 |
| `UtilitiesHandler`'s year running, served share | the load | keeps its formula |
| `ServicesScreen`, `SummaryScreen` | the handler's load and billed draw | moves with them |

## 3. The held figures that read the load, and when each is raised

| held | raised by | shown red by mutation (PowerDrawCheck) |
|---|---|---|
| `Sector.powerActivity` | `Markets.clearMonth` -> `settleActivity()` | call removed: 52 red |
| `Sector.powerPlanned` | the same | its order cut kept in (`planned`): 3 red |
| `ServicesManager.ownerSource` | `Game`'s wiring | removed: 43 red |
| the load, the water works' and the billed draw | `updateServices()` | `gridDraw` at nameplate: 39 red |
| the planned load | `updateServices()` | at the load: 3 red |
| the works' power sold | `updateServices()` | at nameplate: 4 red |
| `Sector.electricity` | `EconomyManager.setElectricityConsumption()` | at nameplate: 60 red |
| `Sector.electricityAtRun` | the same | at nameplate: 5 red |
| `Sector.powerSurplus` | the same | at nameplate: 8 red |
| `Sector.highVoltageShare` | the same | at nameplate: 2 red (a fixture's mixed sector: no sector of the catalogue holds both) |
| `ServicesManager.electrolyserSaving/Planned` | `EquipmentForms.tellTheGrid`, `HeavyIndustry.settleActivity()` | not told at the settle: 12 red |
| the activities in the save | `SectorState` out and in | each of four lines removed: 19, 8, 19, 8 red |
| `Sector.powerRun` | `settleActivity()`; emptied with the activity | not kept 6 red, kept past its month 5, left out of the save 7, not read back 7 |
| `Sector.wholeShares` (the order as planned with the power whole) | `planOrders()`; emptied by it and `endOrders()` | not planned 9 red, not read at the settle 7, kept past its month 3 |
| `Sector.flowShares` (a flow good's shortfall, the month's) | `produceFlow()`; emptied by `planOrders()` | left out of the limit: 3 red |
| `Sector.wholeFlowShares` (...and what of the whole power's ask the feed there was would have filled) | `produceFlow()`, before it takes any, in a month the power is short; emptied by `planOrders()` | not struck 24 red, not read 12, struck off the cut reading 20, the yard's feed left out of it 4, kept past its month 2 |
| `ExtractionSector.wholeDugShares` (...a kind of dig's) | `noteDug()` of that reading; emptied by `planOrders()` | not read 6 red, the reading digging the ground itself 12; kept past its month, none: every short month writes it again |
| `ExtractionSector.beyond` (what the whole dig would have taken past the dig) | `digFor()`; emptied by `planOrders()` | left out 8 red, not less what was dug 8, kept past its month 1 |
| `CopperRefining.wholeOldCopper` | `planOrders()` | not read 1 red, kept past its month 4 |
| `Refining.wholeCrudeFill` | `afterClearing()`, in a month the power is short | not read 1 red, its purse left out 2, kept past its month 2 |

The activity's parts likewise: the ground left out 10 red, the order's cut left out 14, the limit left out 16, the power's
own ratio put in 18, the refinery's units' cut left out 2. `CoalMining.runCut` is the one mutation that stays green:
nothing bought makes coking coal (the preparation plant washes the longwall's), so its order is never cut and the greater
of the two coals' orders is always 1; it is there for the day one is.

Pass-scoped holds (`WorksValue.Scope.loads`, `BuildAdvice.Warrant`, `NewUnit.HELD`, `PowerDates`, `AutoBuilder`'s
running and standing) hold nameplate figures of new units, or the load inside one pass that closes before the next
`clearMonth()`, so the activity cannot move under them.

## 4. The standing shares and their sources

The share of a plant's ELECTRICITY that does not follow its output, over the part of it the survey put to a use; each
dial's sentence in `PowerDraw.java` gives its figure and how much the survey left in no use.

- **Manufacturing**: EIA, MECS 2022, Table 5.4 (net demand for electricity by end use, TBtu): the nonprocess uses (facility
  HVAC, lighting, other facility support, other nonprocess) less onsite transport, over all whose use was reported
  (boilers, process, nonprocess), which is 93 % or more of each industry's. Food 49/291 (of 296), wood and paper 55/404
  (406), refineries 12/224 (all), cement 2/44 (all), building materials 34/211 (213), iron and steel 22/200 (all), copper
  works 4/34 (all), metal goods 67/211 (221), vehicles 58/157 (162).
  https://www.eia.gov/consumption/manufacturing/data/2022/xls/Table5_4.xlsx
- **Commercial**: EIA, CBECS 2018, Table E5 (electricity by end use, billion kWh): heating, cooling, ventilation, lighting
  and refrigeration, over the uses it names; its "other" class, 13 to 29 %, in neither. Offices 143/175 (of 227), shops
  129/146 (180), kitchens 38/51 (61), yards (service buildings) 30/32 (45).
  https://www.eia.gov/consumption/commercial/data/2018/ce/xls/e5.xlsx
- **Mining**: DOE ITP, Mining Industry Energy Bandwidth Study, June 2007, Exhibit 26: ventilation and dewatering over the
  lines the study runs on electricity alone (those two, electric haulage, crushing, grinding, separations): coal
  97.3/360.8, metal 27.4/355.5, quarries 24.6/73.5 TBtu, its generation losses in every line alike. Drilling, blasting,
  digging (part diesel) and the ancillary lines, whose fuel it does not give, are in neither.
  https://www.energy.gov/sites/prod/files/2013/11/f4/mining_bandwidth.pdf
- **Farms**: an ESTIMATE, and the dial says so. No survey found puts a nation's farm electricity to its uses (ACEEE IE052
  leaves 136 of 153 TBtu in no class). It is NYSERDA's Dairy Farm Energy Audit Summary (DLtech, July 2003) Table 2, 32 New
  York dairy farms, every kWh put to a use: lighting 794,607 and ventilation 729,011 of 3,361,255 kWh (.453, was .25),
  stood for every farm: a livestock barn's is like it, a greenhouse's is more, a grain farm's drying and handling less.
- **Whole** (★ 5): homes, the city's own buildings, the Commercial Bank, rail, oil wells, forestry. No survey splits
  these, and the brief keeps homes and services.

## 5. The calls taken

1. ★ Settled once a month, at the end of `Markets.clearMonth()`'s making and before the orders end: one figure read by
   all, so the load of a month is the month's activity as the bill reads it.
2. ★ The power's own ratio is not in what a works asks for: in it, a brownout would lower the load that caused it and
   hide itself, and the bill, already cut by the ratio, would be cut twice. Nor through its order or its feed: a works that
   makes for a demand under its rate made the same at half its power, and the share of the cut rate that was would read as
   a greater request the less power came. In a brownout both are read with the power whole: the order planned a second
   time at it, and the feed and the ground as they stood before the month took any (the scrap's old steel, the refinery's
   old copper, a dig's ore by its type, the quarries' rock, the crude a farm's order would have come to), in units, against
   the ask of the whole power, so a cut ask that was filled whole says nothing. Where two goods are of one ground, the
   second's reading is of what the first's whole dig would have left. The request is that reading alone: a block quarry the
   cut quarry leaves more rock makes more of its month than it would whole, and asks for what it would whole. The one
   estimate: with a farm standing and a purse too short for its orders, what the whole month's purse would have bought of
   crude, since the vans it also buys follow the crude they haul (.5281 of nameplate against .5278).
3. ★ A building that makes a traded good follows its run (staffing, water, roads, health and freight, its ground or feed,
   its month's order); one that makes none its staffing; one with no posts draws whole.
4. ★ A works' own plant follows its run, what it made with the power's ratio in it: a blast furnace not blown makes no
   gas. A brownout so lowers what a works makes itself and not what it asks for, and it buys `max(0, asked - made)`: its own
   sets' loss is asked of the grid. What it sells less what it buys is what it made less what it drew, as before.
   Forecasts keep one planned activity for both, and the planned load the greater of the two loads.
5. ★ Homes, the city's own, the bank, rail, oil and forestry draw whole (section 4).
6. ★ Forecasts plan at the activity with no order's cut in it, never under the load: a works whose month ordered nothing
   is expected to run when the plant opens. Units pending or weighed are at nameplate, so nothing is built undersized.
7. ★ The electrolysers' saving is so much a kilogram of hydrogen made (the DOE's targets), so the works' full saving in
   proportion to its activity, and none of an idle works' lights and fans.
8. ★ `SpreadPlanner` weighs its unit's power at the rate it weighs it at; the other choosers (recipes, equipment, the
   start-up bill) compare forms of the same unit at nameplate and keep it.
9. ★ Steam coal as before: the order already cuts it; its engines' standing share is not burnt. Small.
10. ★ The order floors (`flowCostPerUnit`, FL1; the refinery's run rule) still leave power out. They now could count what
    a run saves. Not this batch's: it moves what is made, not what it draws. Queued as PWF1.
11. ★ An activity that is missing (a save from before) reads 1, as the month it was saved in drew; no save format bump.

## 6. The checks

`PowerDrawCheck` (new, 426 assertions, in AllChecks): the brief's check on an Iron Mine staffed, then with no hands, then
with no ground (draw to the standing share, the load down by the difference, the bill with it, all to 1e-9; full, its
nameplate to the bit); a copper refinery with no inputs; the refinery's units and the coal plant; what works sell; shops,
homes; a brownout; the forecast; the electrolysers; six played months of held figures against bare readings with the money
audit; a save and a reload to the bit - after played months, in the founding month, in mid-month with a works ordered, one
bought out to be pulled down and one being fitted - and a save from before, its first month billed main's nameplate.

Existing harnesses judged by reality, each a law about a fixed draw or a fixture the old draw held still; none a
conservation line:

- `SubstationCheck`: the fixture's peak is under the carry (was: equal to its twin's, whose works now run at their own
  hands); the mine priced out makes no coal (was: sells none at home, which a stock sold from the month before hides).
- `ElectrolyserCheck`, `HydrogenSteelCheck`, `WaterPowerCheck`, `WoodProductsCheck`, `MaterialsCheck` 4, 6, 14, 23: the
  draw, the saving and the surplus at the activity the model settled; a statement's power sold is the month before's
  surplus, as it is paid.
- `Forms1900Check`: coal at nameplate is for the whole draw.
- `IndustryViewCheck` 6: the coke ovens' and the pulp mill's power at the activity their month settled.
- `LicenceFeesCheck` 8: the generating set handed to the mine runs as the mine does, so its licence gain takes the set's
  power at the rate weighed, at the owner's price (was: the whole set's).
- `MaterialsCheck` 20 (CY1's cycle): a mill run part of its month loses less in a trough, so at a peak of 2 the cycle's
  year pays and is no cycle whose year does not; its peak is 1.6 (`CYCLE_PEAK`).
- `PowerWiresCheck` 2: unchanged, its tolerances main's, but run with every building's draw whole (`PowerDraw.wholeForTest`,
  false in every game): its law is the wires' order's, that where nothing holds the wires nothing it does moves the city.
  A draw that follows output reads the month's prices and cash, and the two laws pay for the same orders in another order.
- `TownGridCheck` 4: the fixture's contractor had his month from orders the town happened to place; under PL1 it places
  none. The crews are held (`holdSector`) and the city pays for four schools past the threshold, so his month is caused.

After the mends, one at a time, all exit 0: PowerDraw, PowerWires, Electrolyser, HydrogenSteel, IndustryView, Materials (its
section 4's power town a month longer: a statement is paid the month before's surplus, and in the town's second month the
founding grid held the bakeries' run under their own draw), WoodProducts, WaterPower, LicenceFees, Agriculture, Substation,
TownGrid, EssentialWorks, PowerPlan, Forms1900, SaveFile, Reload, ModernRows, CopperBuffer, CoalMining, CopperMining, Refinery,
Mining, UndemandedFeed, Quarrying, GroundInput, PowerDispatch, PowerPrice, PowerView, SectorStatement, WorksFinance, ReadPath,
Books, BuildAdvice, FoodProcessing, Haulage, Equipment, Fitting, Manufacturing, CementConcrete, Scale, Water, PowerPlants,
Ashbourne, History, NewGame, Oil, RefineryView.

After the third look's, with main at 0.9.232 (HBS1), one at a time, exit 0: PowerDraw, SupplierCredit, SaveFile, Refinery,
RefineryView, Oil, PowerWires, ReadPath, Reload, Materials. Red: DenominationCheck, 8 lines, every label one of DK1's in
known-reds.txt (the same 8 of main's 16 in gate.txt, 5e-8 to 8e-7 apart here); not run on this branch before.
CopperRefiningCheck (at f95d0132d, the second look's): sections 1 to 10 no FAIL, section 11 ended at its 28 minutes, as before.

After the second look's, one at a time, all exit 0 but the founding's five lines, HBS1's (green since it shipped): PowerDraw, PowerWires, Electrolyser,
HydrogenSteel, Materials, CopperBuffer, CopperMining, SulphideLeach, Quarrying, Mining, GroundInput, UndemandedFeed, CoalMining,
GoldMining, Refinery, RefineryView, Oil, SaveFile, Reload, WoodProducts, Forestry, IndustryView, SectorStatement, ReadPath,
WaterPower, PowerPlan, EssentialWorks, Substation, BuildAdvice.

Before them (at 562a49a4e; exit 0 unless said): PowerDraw, PowerPlan, EssentialWorks, Substation,
PowerDispatch, Electrolyser, HydrogenSteel, Forms1900, Materials, ModernRows, BuildingData, Scale, WaterPower, Water,
WoodProducts, PowerView, PowerWires, TownGrid, PowerPrice, PowerPlants, Ashbourne, BuildCard, BuildAdvice, Equipment,
SaveFile, Reload, CoalMining, CopperMining, CopperBuffer, GroundInput, UndemandedFeed, Mining, GoldMining, SulphideLeach,
Quarrying, CementConcrete, Manufacturing, Forestry, FoodProcessing, Agriculture, BusinessServices, Oil, Refinery,
RefineryView, Recipe, NewUnit, WorksFinance, Haulage, RailDepot, Van, Port, IndustryView, SectorStatement, Books, Gdp,
Hydro, Infrastructure, Bridge, Slope, HistoricalRecipe, HistoricalLicence, LicenceFees, ModernEngineering, PublicLicence,
ReadPath, History, NewGame, BankFailure, BasketYear, Hunger, Household, HousingMarket, Foreign, Prize. Red as main is (its
lines in gate.txt): InvestCheck (the rebate line), RoadCheck (2), CopperRefiningCheck (the order rule's line; its section
11 was ended at 28 minutes by the laptop's load, FS8's line).

## 6b. REV-PL1's five points (2026-11-30), mended

1. The electrolysers: `HeavyIndustry.unitsSaved` is the fitted works' saving x the activity. PowerDrawCheck 7: at four tenths
   four tenths of it, idle none, and the idle works draws the whole standing share.
2. The request and the run, above. PowerDrawCheck 5b: coke ovens, a blast furnace and a steel shop at half their power ask
   for what they ask whole, and make their gas at the coke, iron and steel they made; part on steam (R1d), the same; a bakery
   whose plant makes half its draw buys its request past what its plant made. 5c: a works on part of its demand, a yard on
   part of its feed, a mine on a quarter of a month's ore, a coal plant, a refinery ask at half their power (.4, .1) for what
   they ask whole. The rest of the same fault REV-PL1 named, found here: the order's share of a cut rate (the copper refinery
   on a home demand of a quarter asked for half at half its power, and for all of it at a tenth).
3. The shares: section 4.
4. PowerWiresCheck 2: section 6.
5. PowerDrawCheck 9: the founding month, the mid-month save, the old save's first billed month. A founding load on main
   strikes the nameplates where the live city has struck nothing: HBS1's fix, which ships before this one (second look,
   below). And a save made
   by main's own classes (ddbe3a946, a steel town at month 6), loaded by main and by this branch: the bills as it loads,
   its load and its first month's five bills (Heavy Industry 509.7204204010721) the same to the bit.

Each mend undone, PowerDrawCheck's reds: 1, the saving at the works' factor 6; 2, the run not kept 6 (562a49a4e's figure:
83,700 kW made where the gas of what was made is 41,850), generation at the request in what is made 3, in what is bought 2,
in what is sold 4, the grid's ratio for the whole power's where part is on steam 1, the power's ratio back in the request 18,
the order not read whole 3, not planned whole 3, the limit not read whole 2; 5, the run out of the save 7, not restored 7.

REV-PL1's second look (at 468c8a4b7): 1, 3 and 4 closed, and two more mended.

1. A request that could still grow in a brownout: a feed over the cut ask read 1. The units there were, now, against the
   whole ask (call 2). 5c: the scrap yard and the iron mine on a quarter of a month, at half their power and at a tenth, ask
   for the quarter, and in a second month for what there is then; so do a copper mill on a third of its ore, a heap leach on
   what the mill leaves, a quarry on a quarter of its rock, a block quarry on what it leaves, a scrap refinery on a quarter of
   its old copper, and two crude units on what a farm keeps. The clamp that held the request over the run went with it (the
   leach at half its power asked for .5 against .2 whole). Reds: the table in section 3; the clamp back 4; the mends of the
   first look run again: the limit not read whole 22, the order's cut 7, not planned whole 9, the run not kept 6.
2. The founding's twins, every comparison to the bit and none skipped: draws and bills, the load, the planned load, the draw
   invoiced, the next month's bills. On this branch without HBS1 five are red (the load 2,525 kW against 0, Mining's first
   bill .155 against 0); with batch/HBS1 (882897dfb) merged into it in a scratch tree PowerDrawCheck is 417 ok and
   SaveFileCheck 0. HBS1 shipped first (0.9.232, merged): 426 ok here, SaveFileCheck 0; nothing is named.

REV-PL1's third look (at f95d0132d): both closed, and the second's own fault mended.

1. The budget read at the whole power (Markets.clearMonth(), for a crude unit's farm) was `purchaseBudget()`, which opens the
   suppliers' credit: the grocer's till and limit became the whole power's, after its orders were shared on its own.
   `readPurchaseBudget()` is the same figure and opens nothing; the live one reads `ownBudget()` and then opens, as it did, to
   the bit. What else the reading reaches, read line by line: the statement and the pending ledger, payroll, power and water
   bills, interest, both taxes, the dividend, principal due, the lender's line and the default point behind it, what is held
   abroad and in bonds, every `bid()` (Freight's trucks, the refinery's crude, the old copper), the order planned at the
   whole power, every `wouldCome()`: none writes but the whole power's own maps. 5d: two towns, every sector at a twentieth of
   its power, one whose readings are left unread; the grocer's limit, what it takes on credit and of whom, the strike's debt
   and its till, and the whole save of the city, the same to the bit. Back to f95d0132d's call: 6 red (its limit 1.562
   against 1.443, its credit 1.562 against 1.046).

## 6c. The ensemble (2026-11-30, 80 runs on the gate box, docs/ensemble/PL1.md, against docs/ensemble/0.9.237.md)

Model 58cf13ef4: main 0.9.237 (FC3, format 67) and this batch. Hard criteria 10/10: M1 0 failed months in all five policies, F1 0
runs with a finding. 24 of 26 criteria pass; A2 (a spell of inflation over 10 %) and R2 fail as in the baseline; A3 turns
FAIL to PASS. Final population against the baseline's: AUTO2 7.57m against 7.09m (T2 at 75 %), ZERO_SLACK 5.75 and 5.38,
ZERO_HOT 16.6k and 15.1k, SHOCK 198k and 175k, HIGH 75.1k and 81.4k. 64 of 64 runs match their twin before the switch.

The five places, read month by month beside the baseline's own 80 CSVs (FC3's, on the box):
- M1 and F1: none.
- Load and output: no month-on-month alternation of short and whole power four months in a row in any of the 80 (0, and 0 at the
  baseline); short months 1.47 % of AUTO2's (2.04), 2.41 % of HIGH's (4.34), ZERO_HOT 1.04 % (1.89); output's month-on-month move
  .0271 at the median and .417 at the 99th percentile (.0276 and .483).
- Shortages that end in a cut month: one-month flips of short and whole, 77 of AUTO2's 38,384 months (144), SHOCK 57 (139), HIGH 29
  (97); ZERO_HOT 7 (5). A load that fell in a cut month, so the shortage ended and came back, would show as more of these; they are
  fewer but in ZERO_HOT, by two months.
- Plant sizing: the longest shortage 31 months (119 in AUTO2, 36 against 104 in SHOCK), months under .9 of their power .64 %
  (1.47): no sign of plants built too small. The lowest month .24 (.21).
- Charges against served load: the ensemble has no column; M1 is the money's and `PowerDrawCheck` 8 holds the utility's bill to the
  load served times the price to the cent over played months.

## 6d. The dry run's reds (7f5d83b24, 0.9.238; run cbs-gate-PL1-lblUrZl4, exit 1), judged

Every red but two harnesses' was known.

- **AlertsCheck** (POWER not held, and the two lines that follow it): the harness's fixture, not the rule. It caused a power
  shortage by writing the private `consumption` by reflection, leaving `plannedConsumption` unmoved: a load above what the city
  plans to draw, which the model never has (planned is at least the load), and the alert's need is the build advice's, which reads the plan since PL1 (section 2).
  It is caused now through the utility's own `setWattsConsumption()`, which moves both. Green on the box.
- **FoodProcessingCheck**, the crash: its town loop ran to a month the test player prints at (`LongPlaytest.MARKET_MONTHS`, 600) and
  `LongPlaytest.out` was null. The loop's own lines now go where its months do. On main the loop had always stopped earlier.
- **FoodProcessingCheck**, "...and the sector still owns nothing in it" (the town never wants a first plant in its 600 months; main
  wants a Bottling Plant at m166). Reality first, played with the food sector held, both laws (`PowerDraw.wholeForTest` is main's),
  the fixture's 40 houses and its neighbours:

  | houses in the first order | main's law | PL1 |
  |---|---|---|
  | 38 | m121 | m116 |
  | 39 | m138 | m129 |
  | 40 (the fixture) | m166 | never: at m163 it could staff 74 % of a Bottling Plant, 80 % is wanted |
  | 41 | m63 | m63 |
  | 42 | m148 | m149 |

  Every other town wants its first plant, and both laws within ten months of each other. At 40 the town misses the 80 % by six
  points once, at m163, and then plays another town: its power served is .22 at m188 (.58 in main's law, .50 to .37 by m248), for
  the test player stood four desalination plants and five coke ovens where main's law's town stood none and three. So the line is
  the moved path at one house count, and it is the sweep's (FS11, "people" fixture): named in the ship file. The Meat Works
  line of the same harness is main's, FS11's.
- Found, not built: those 240,000 units of desalination for a town that uses 22,000 (the test player orders a water plant a move
  while one is on site; 180,000 of treatment for 20,000 in main's law too) draw their full power whatever they make. A water works
  is the city's own building, which the brief keeps at its draw (item 2); no player town was looked at.

- **The second dry run** (the gate box, b2ebedc69 with main 883902655, run /home/jerus/cbs/runs/cbs-gate-PL1-74ZvZqWI, pick ALL, 279
  harnesses): gate exit 0, suite exit 3 in 1,988 s on known reds alone (BondCheck, CarCheck, CopperRefiningCheck, DeathRecordCheck,
  DenominationCheck, FoodProcessingCheck, FundCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, InvestCheck, OrderDoorCheck,
  PlanCheck, PriceLevelCheck, RailDrawCheck, RoadCheck, SectorFlowCheck, UiSteadyCheck), unnamed.txt empty.

## 7. For the manual

(Not this batch's edition.) Power: "A works draws power for what it makes. Idle, it draws its standing share - lighting,
heating, ventilation, pumps: a twentieth of a refinery's draw, a quarter of a coal mine's, a third of a metal works'.
Shops and offices mostly draw for their floor. Homes and the city's own buildings draw as they stand."

## 8. Left for Jerus

Nothing.
