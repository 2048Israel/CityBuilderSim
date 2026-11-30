# PL1 - the notes

A building's power draw follows what it does. Brief: `docs/queue/PL1.md`. Branch `batch/PL1`, from main 0.9.228
(ddbe3a946), main merged at 0.9.229 (ca3527fc8). ★ marks a call taken without asking, with its reason.

## 1. What it was, and what it is

A building drew its template's `powerBought()` whatever it did: staffed or not, ordered or not, in ore or out of it.
Now its draw is `PowerDraw.factor(t, a) * t.getElectricityConsumption()`: a standing share that no output moves, and
the rest in proportion to the activity `a` its sector settled, less what its own plant makes at that activity. A full
works draws what it drew, to the bit (`factor` returns exactly 1 at an activity of 1 or more).

- `PowerDraw.java`: the standing shares, the formula. `BuildingsTemplate.drawAt/genAt/powerBought(a)/powerSold(a)`.
- `Sector`, THE POWER IT DRAWS FOLLOWS WHAT IT DOES: `settleActivity()` strikes one activity and one planned activity a
  template a month, in `Markets.clearMonth()` after every good is made and before the orders end. Saved (`SectorState`).
- The readers below read that one figure, so the load, the water works, the bill and the utility's invoice are one draw.

## 2. The readers of the draw

| reader | figure | verdict |
|---|---|---|
| `ServicesManager.gridDraw` (the load, the water works' draw, the billed draw) | settled activity | moves |
| `ServicesManager.worksPower` (what the works sell the grid) | settled activity | moves |
| `EconomyManager.setElectricityConsumption` (a sector's draw, its surplus, its high voltage share) | settled activity | moves |
| `Sector.getPowerMade/getPowerDrawn/getGridDraw`, read by `IndustryView`, `SectorStatements` | settled activity | moves |
| `Freight`/`Haulage.haulageShareOf` (the yard's power among its costs) | settled activity | moves |
| `HeavyIndustry`'s electrolyser saving, `ServicesManager.electrolyserSaving` | the works' factor | moves |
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
| `Sector.powerActivity` | `Markets.clearMonth` -> `settleActivity()` | call removed: 33 red |
| `Sector.powerPlanned` | the same | its order cut kept in (`planned`): 3 red |
| `ServicesManager.ownerSource` | `Game`'s wiring | removed: 24 red |
| the load, the water works' and the billed draw | `updateServices()` | `gridDraw` at nameplate: 24 red |
| the planned load | `updateServices()` | at the load: 3 red |
| the works' power sold | `updateServices()` | at nameplate: 2 red |
| `Sector.electricity` | `EconomyManager.setElectricityConsumption()` | at nameplate: 41 red |
| `Sector.electricityAtRun` | the same | at nameplate: 2 red |
| `Sector.powerSurplus` | the same | at nameplate: 3 red |
| `Sector.highVoltageShare` | the same | at nameplate: 1 red (a fixture's mixed sector: no sector of the catalogue holds both) |
| `ServicesManager.electrolyserSaving/Planned` | `EquipmentForms.tellTheGrid`, `HeavyIndustry.settleActivity()` | not told at the settle: 4 red |
| the activities in the save | `SectorState` out and in | each of four lines removed: 5, 2, 5, 2 red |
| `Sector.flowShares` (a flow good's shortfall, the month's) | `produceFlow()`; emptied by `planOrders()` | left out of the limit: 2 red |

The activity's parts likewise: the ground left out 9 red, the order's cut left out 7, the limit left out 10, the power's
own ratio put in 2, the refinery's units' cut left out 2. `CoalMining.runCut` is the one mutation that stays green:
nothing bought makes coking coal (the preparation plant washes the longwall's), so its order is never cut and the greater
of the two coals' orders is always 1; it is there for the day one is.

Pass-scoped holds (`WorksValue.Scope.loads`, `BuildAdvice.Warrant`, `NewUnit.HELD`, `PowerDates`, `AutoBuilder`'s
running and standing) hold nameplate figures of new units, or the load inside one pass that closes before the next
`clearMonth()`, so the activity cannot move under them.

## 4. The standing shares and their sources

The share of a plant's electricity that does not follow its output, from surveys of real end uses; each dial's sentence
in `PowerDraw.java` gives its figure.

- **Manufacturing**: EIA, MECS 2022, Table 5.4 (end uses of electricity by industry, TBtu): the nonprocess uses
  (facility HVAC, lighting, other facility support, other nonprocess) less onsite transport, over the named end uses.
  Food 49/291, wood and paper 55/404, cement 2/44, building materials 34/211, iron and steel 22/200, copper works 4/34,
  metal goods 67/211, vehicles 58/157. https://www.eia.gov/consumption/manufacturing/data/2022/xls/Table5_4.xlsx
- **Refineries**: 5.4 %, the same table's NAICS 324110.
- **Commercial**: EIA, CBECS 2018, Table E5: heating, cooling, ventilation, lighting and refrigeration over all but
  "other". Offices 143/175, shops 129/146, kitchens 38/51, yards (warehouses) 30/32.
  https://www.eia.gov/consumption/commercial/data/2018/ce/xls/e5.xlsx
- **Mining**: DOE ITP, Mining Industry Energy Bandwidth Study, June 2007, Exhibit 26 (ventilation and dewatering over
  the whole): coal 97.3/360.8, metal 27.4/355.5, quarries 24.6/73.5.
  https://www.energy.gov/sites/prod/files/2013/11/f4/mining_bandwidth.pdf
- **Farms**: ACEEE IE052, March 2005, Table A-1 (lighting): 3/12. https://www.aceee.org/sites/default/files/pdfs/ie052.pdf
- **Whole** (★ 5): homes, the city's own buildings, the Commercial Bank, rail, oil wells, forestry. No survey splits
  these, and the brief keeps homes and services.

## 5. The calls taken

1. ★ Settled once a month, at the end of `Markets.clearMonth()`'s making and before the orders end: one figure read by
   all, so the load of a month is the month's activity as the bill reads it.
2. ★ The power's own ratio is not in the activity: in it, a brownout would lower the load that caused it and hide
   itself, and the bill, already cut by the ratio, would be cut twice.
3. ★ A building that makes a traded good follows its run (staffing, water, roads, health and freight, its ground or feed,
   its month's order); one that makes none its staffing; one with no posts draws whole.
4. ★ A works' own plant follows its run: a blast furnace not blown makes no gas.
5. ★ Homes, the city's own, the bank, rail, oil and forestry draw whole (section 4).
6. ★ Forecasts plan at the activity with no order's cut in it, never under the load: a works whose month ordered nothing
   is expected to run when the plant opens. Units pending or weighed are at nameplate, so nothing is built undersized.
7. ★ The electrolysers' saving falls with the works that has them.
8. ★ `SpreadPlanner` weighs its unit's power at the rate it weighs it at; the other choosers (recipes, equipment, the
   start-up bill) compare forms of the same unit at nameplate and keep it.
9. ★ Steam coal as before: the order already cuts it; its engines' standing share is not burnt. Small.
10. ★ The order floors (`flowCostPerUnit`, FL1; the refinery's run rule) still leave power out. They now could count what
    a run saves. Not this batch's: it moves what is made, not what it draws. Queued as PWF1.
11. ★ An activity that is missing (a save from before) reads 1, as the month it was saved in drew; no save format bump.

## 6. The checks

`PowerDrawCheck` (new, 200 assertions, in AllChecks): the brief's check on an Iron Mine staffed, then with no hands, then
with no ground (draw to the standing share, the load down by the difference, the bill with it, all to 1e-9; full, its
nameplate to the bit); a copper refinery with no inputs; the refinery's units and the coal plant; what works sell; shops,
homes; a brownout; the forecast; the electrolysers; six played months of held figures against bare readings with the money
audit; a save and a reload to the bit and a save from before.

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
- `PowerWiresCheck` 2: law on and off keep the same plants and grid every month exactly; kWh served to 1e-4 (1.1e-5 at
  the most), since the draw reads prices and cash, and the two laws pay for the same orders in another order.
- `TownGridCheck` 4: the fixture's contractor had his month from orders the town happened to place; under PL1 it places
  none. The crews are held (`holdSector`) and the city pays for four schools past the threshold, so his month is caused.

Harnesses run on the branch, one at a time (exit 0 unless said): PowerDraw, PowerPlan, EssentialWorks, Substation,
PowerDispatch, Electrolyser, HydrogenSteel, Forms1900, Materials, ModernRows, BuildingData, Scale, WaterPower, Water,
WoodProducts, PowerView, PowerWires, TownGrid, PowerPrice, PowerPlants, Ashbourne, BuildCard, BuildAdvice, Equipment,
SaveFile, Reload, CoalMining, CopperMining, CopperBuffer, GroundInput, UndemandedFeed, Mining, GoldMining, SulphideLeach,
Quarrying, CementConcrete, Manufacturing, Forestry, FoodProcessing, Agriculture, BusinessServices, Oil, Refinery,
RefineryView, Recipe, NewUnit, WorksFinance, Haulage, RailDepot, Van, Port, IndustryView, SectorStatement, Books, Gdp,
Hydro, Infrastructure, Bridge, Slope, HistoricalRecipe, HistoricalLicence, LicenceFees, ModernEngineering, PublicLicence,
ReadPath, History, NewGame, BankFailure, BasketYear, Hunger, Household, HousingMarket, Foreign, Prize. Red as main is (its
lines in gate.txt): InvestCheck (the rebate line), RoadCheck (2), CopperRefiningCheck (the order rule's line; its section
11 was ended at 28 minutes by the laptop's load, FS8's line).

## 6b. REV-PL1's five points, the mends decided (2026-11-30 04:30, in progress)

1. The electrolysers' saving = the fitted works' full saving x the requested activity (a kilogram made), not x
   PowerDraw.factor: none at no activity. PowerDrawCheck 7's idle saving becomes its absence.
2. Two activities held: the requested (no power ratio; the draw) and the run (requested x the energy ratio: what it made),
   a third saved map; generation is genAt(run): bought = max(0, drawAt(asked) - genAt(run)), sold the other way, made =
   genAt(run), so made - drawn = sold - bought still holds. Forecasts keep one planned activity for both; the planned load
   keeps max(load, planned). Fixture: a rationed cogeneration works, red on 562a49a4e.
3. FARM: find a source of the whole of farm electricity (EIA's NEMS industrial module, USDA, state audits), or say the dial is
   an estimate; re-read every dial's figures as shares of ELECTRICITY and of the part classified (the DOE mining
   exhibit especially: is 360.8 TBtu electricity?).
4. PowerWiresCheck 2: the feedback held off by a test switch (PowerDraw.wholeForTest), the served comparison back at 1e-9.
5. PowerDrawCheck 9: the founding month; a mid-month save after building, closing and refitting; an old save's first billed
   month at main's nameplate bill.

## 7. For the manual

(Not this batch's edition.) Power: "A works draws power for what it makes. Idle, it draws its standing share - lighting,
heating, ventilation, pumps: a twentieth of a refinery's draw, a quarter of a coal mine's, a third of a metal works'.
Shops and offices mostly draw for their floor. Homes and the city's own buildings draw as they stand."

## 8. Left for Jerus

Nothing.
