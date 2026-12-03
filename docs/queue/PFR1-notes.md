# PFR1 with PWF1 - the power plants' fuel pays its freight, and the order floors count power

## Where it stands (WIP, 2026-12-02 16:20, laptop offline until 21:30)

No code changed yet. The trace so far (an Explore helper, then the source):

- Month order (Game.startOfMonthUpdate): chargeFreight() ~15771 (Freight.haul: bills LAST month's cargo from the
  sectors' BUYER rows, at the shares in force while it moved) -> payCoupons -> buyPowerFuel() ~15794 (draws the struck
  book's fuel, Markets.draw(fuel, null, Trade.CITY, ...): no buyer row) -> strikeSectors (clears rows) ->
  rowDrawsBeforeStrike (sellers' rows only, on purpose).
- Freight.haul (sectors/Freight.java ~568-666) loops sectors.all(): rail bill (units x baseFreight x fx x rail x quote,
  plus the railed home/quay part), Haulage.legTonnes(s, g, ...) (Haulage ~237: buyer rows only), tallyMoves,
  ports' sea tonnes; then haulage().billMonth(legsOf) (~480: legs x shareOf(key) scaled to capacity, x getQuote(),
  s.billForService(freight.key(), BILLED_AS, amount); freight.bookHaulage) and portDivision.billMonth(seaOf, ports).
- The need: Haulage.closeMonth -> strikeTrade(sectors) (ex/im/home shares from buyer rows: the utility's coal is
  missing from `home`, so the mine's output counts as EXPORTED in outWeight - a need nobody is billed for) ->
  nameplateNeed(sectors, needBy) -> deal(needBy, capacity) keyed by sector key (sectorShare map).
- The utility (UtilitiesHandler) has no cash: setFuelPaid(local, imported, upkeep, byGood) (~905); getFuelBill() is
  taken off getElectricityIncome() (~451); the treasury pays it via servicesNet at month end. MoneyAudit: local fuel
  is a pool paying a pool, unlisted (~1373); FuelImports/PlantUpkeep TRADE lines (~1376).
- The planner: UtilitiesHandler.marginalOf (~1170) = fuelPrice(g) x perKwh + upkeep; fuelPrice from Game ~541-547
  (import/export/local price, no leg). Works weigh tpu x Haulage.legPrice().in(g) (ProcessingSector ~383).
- PWF1: Sector.flowCostPerUnit (~3938) = unitCost(g, none); read at ~3337 (bufferSalePrice), ~3400 (export order),
  ~3914. Refining's run rule (THE RUN) not yet read.

## The plan (next step at 21:30)

1. A small interface (a shipper's row: key, unitsBoughtLocal/Imported/Exported, billForService) that Sector
   implements; Haulage.legTonnes, billMonth, strikeTrade and PortDivision.billMonth take it; Freight.haul loops the
   sectors plus the utility's fuel row. The utility's row filled in buyPowerFuel.
2. ★ Move buyPowerFuel() ahead of chargeFreight(): the plants' fuel of last month is billed in the same haul as the
   works' cargo of last month, at the shares in force while it moved; no row crosses a save.
3. The utility's freight paid: a line beside the fuel on its income; Freight's haulage revenue carries it; audit lines.
4. The need: the fuelled plants' fuel at nameplate x tpu x inWeight under the utility's key in needBy.
5. The planner: a freight price source on UtilitiesHandler, tpu x Haulage.legPrice().in(g), in marginalOf.
6. Fixture: PowerPriceCheck's city (coal mine + coal plant) or HaulageCheck's (builds a Coal Power Plant ~176):
   reproduce on main first (the month, the tonnes, the fleet's load with and without).
7. PWF1: power's variable part in flowCostPerUnit and Refining's run rule; smelter and refinery fixtures.

## The design (decided 20:20, before the slices)

- ★ `Shipper` (new, root package): key, unitsBoughtLocal/Imported/Exported, billForService. `Sector` implements it
  (its methods already have those signatures). The freight bills (`Freight.haul`, `Haulage.legTonnes/billMonth/
  strikeTrade`, `PortDivision.billMonth`) take a Shipper; a sector's figures are to the bit what they were.
- ★ The utility's fuel row (`UtilitiesHandler`), keyed `Trade.CITY` (the key the market already writes as the draws'
  buyer), filled by `buyPowerFuel()`, looped after the sectors in the haul (the sectors' order and sums unchanged).
- ★ `buyPowerFuel()` moves ahead of `chargeFreight()`: last month's fuel is billed in the same haul as last month's
  cargo, at the shares in force while it moved, and no row crosses a save. It now draws the mine's coal before the
  railway's steam coal.
- ★ The need: the plants' fuel burned in the month last struck (the book's fuel, the tonnes the haul bills) at
  `inWeight`, under `Trade.CITY` in the deal; not at nameplate: a works is sized at nameplate because its run follows
  the trucks dealt it (FR2's floor loop), while a plant's dispatch reads no truck, and a peaker's nameplate would buy
  trucks for fuel it never burns. Plants on site are not in `needOnSite`.
- ★ A short fleet bills the plants their carried part at the share dealt, as a works'; the dispatch does not read the
  trucks (the plants are not curtailed by a short fleet: a later mechanic if wanted).
- The freight paid: the utility's own line, off `getElectricityIncome()` beside the fuel, saved beside the fuel paid
  (absent in an older save: 0, what that build paid; no format bump). The audit notes it, a pool paying a pool (the
  treasury to Freight's till), as it does the coal bought of the mines; the harness holds it to the cent.
- The planner: a freight source on the utility, a unit's `tonnesPerUnit x Haulage.legPrice().in(g)` (the works'
  ProcessingSector ~383 weighing), added to the fuel price in `marginalOf()`: the delivered price.
- PWF1: the run's power, per building, `(powerBought(1) - powerBought(0)) x electric share x powerPriceFor(t) -
  (powerSold(1) - powerSold(0)) x worksTariff()` (the template's own methods: the bill's rule, a works making power
  credited its surplus at the works' price as PW1-R's ownCosts), in `inputsLessCoProducts()` and over nameplate crude
  in `Refining.runPrices().perTonne`. No cost is held today (grep: nothing caches flowCostPerUnit), so nothing to raise.
