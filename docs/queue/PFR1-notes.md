# PFR1 with PWF1 - the power plants' fuel pays its freight, and the order floors count power

Two rows: PFR1 (`docs/queue/PW1-R-notes.md` section 4, the lows' item 4) and PWF1 (`docs/queue/PWF1.md`).

## What was found (on main, before any change)

- **PFR1, as the brief said, and one thing more.** `Game.buyPowerFuel()` draws the struck book's fuel with
  `Markets.draw(fuel, null, Trade.CITY, ...)`: no buyer, so no buyer's row, and `Freight.haul()` bills a month's cargo
  from the buyers' rows alone. The plants' coal was neither billed nor carried. It was counted in the fleet's need
  after a fashion: `Haulage.strikeTrade()` read the utility's coal as missing from `home`, so a mine's coal sold to
  the plants counted as EXPORTED in `outWeight()`, a need nobody was billed for. A sector named as the buyer would not
  have mended it: the draw ran after the haul and the strike clears the rows before the next one.
- **Reproduced** (PlantFreightCheck section 1 on the unchanged model, red): month 9 of a city whose plants burn coal
  from its own mine; the plants burned 4,106.010 t, all drawn at home. Haulage billed and carried 66,772.945 t,
  exactly the sectors' own legs (the plants' 0); the need 100,005.250 t, the sectors' nameplates alone. After: billed
  70,878.956 t = the sectors' 66,772.946 + the plants' 4,106.010; the need 98,300.156 t = the sectors' 94,194.146 +
  the plants' 4,106.010 (the sectors' part falls because the mine's coal sold to the plants is no longer weighed as
  shipped); the utility paid 0.180820 of freight, all Haulage's line; Freight's other revenue 3.121364 = the sectors'
  2.940543 + the plants'.
- **PWF1, as its brief said.** `flowCostPerUnit()` and Refining's `runPrices().perTonne` left the run's power out.
  PowerFloorCheck on the unchanged model, red 8 of 20: the anode's floor 0.239776445 with and without power (the run's
  power 0.000313881 a tonne at the founding tariff); at net export prices strictly between the two floors (0.239779584,
  0.239933385, 0.240087187) the smelters ordered share 1.0 and bid 66,000 t of concentrate. The refinery's perTonne
  6.47e-6 with or without power; at crude prices beating the crude and the vans but not the power the run went whole.

## What changed

- **`Shipper`** (new, root package): what the freight bills read of a party (key, units bought at home, landed,
  shipped, `billForService`). `Sector` implements it (its methods already had those signatures). `Freight.haul()`,
  `Haulage.legTonnes()/billMonth()/strikeTrade()` and `PortDivision.billMonth()` take a Shipper; a sector's figures are
  to the bit what they were.
- **The plants' fuel row**, `UtilitiesHandler.FuelRow`, keyed `Trade.CITY` (the key the market already writes as the
  draws' buyer): `buyPowerFuel()` resets it and adds each draw's units at home and abroad; `Freight.haul()` loops it
  after the sectors (their order and sums unchanged), billing Haulage's leg, the railway's and the quay's. The freight
  paid (`getFuelFreight()`, by line `getFuelFreightBy()`) is taken off `getElectricityIncome()` beside the fuel bill;
  `getFuelBill()` is unchanged. Saved in `PowerState` beside the fuel paid, scaled by a reform.
- **The month**: `buyPowerFuel()` moved from after `chargeFreight()` to just before it (no twin in SimulationEngine).
- **The need**: `Haulage.nameplateNeed()` adds the plants' legs after the sectors', under `Trade.CITY` in the deal
  (`plantsNeed()`, saved in Haulage's extras as `haul.plantsNeed`, written only when positive).
- **The audit**: `MoneyAudit` notes `chk - utilities Freight` beside the utility's fuel lines: a pool paying a pool
  (the treasury, through the utility's income, to Freight's till, banked at the strike), noted and not summed, as the
  coal bought of the mines is not listed. PlantFreightCheck holds it to the cent and the audit closed in all 9 months.
- **The planner**: `UtilitiesHandler.setFuelFreight()` (wired in Game beside `setFuelPrice()`): a unit's tonnes x
  `Haulage.legPrice().in(g)`, as the works are weighed (ProcessingSector's legs); `marginalOf()` = (price + haul) x
  fuel a kWh + upkeep. It feeds the merit order and the clearing price as well as the planner's year (`yearRunning`).
- **FreightView** lists the plants as a shipper (`FreightView.PLANTS`, "Power plants") after the sectors, so its list
  foots to the divisions' bills. The Freight page's SHIPPERS BILLED card shows it as words with no door: its `shipperRow`
  gives the " ›" mark only to a row with a page to open, and the card's javadoc, info and empty caption say shippers
  (REV-PFR1 item 4; three lines of `ui/SectorScreen.java`, no redraw).
- **PWF1**: `Sector.runPowerCost(t)`, a month of one building's run in power past its standing draw:
  `(powerBought(1) - powerBought(0)) x getElectricShare() x powerPriceFor(t) - (powerSold(1) - powerSold(0)) x
  worksTariff()`, 0 for a building not billed. Added in `inputsLessCoProducts()` (so `flowCostPerUnit()`, the buffer
  gate, the ship's line and `forecastOrder()` read it), and over nameplate crude in `Refining.runPrices().perTonne`
  (every refinery building's draw follows the run; a credit kept, the whole clamped at 0 as the vans' was).

## The calls (★ a design choice)

1. ★ A `Shipper` interface rather than a fake sector: the bills read five things of a party; a sector in
   `sectors.all()` would have touched KEYS' order, the audit's pools and every sector loop.
2. ★ `Trade.CITY` as the row's key: the market already names the utility's draws so; nothing else ships under it
   (the strategic reserve pays no freight).
3. ★ `buyPowerFuel()` ahead of `chargeFreight()`: the plants' fuel of last month is billed in the same haul as last
   month's cargo, at the shares in force while it moved, and no row crosses a save. It now draws the mine's coal
   before the railway's steam coal (the railway draws after, in the haul).
4. ★ The plants' need is the fuel burned in the month last struck at `inWeight`, not at nameplate: a works is sized at
   nameplate because its run follows the trucks dealt it (FR2's floor loop); a plant's dispatch reads no truck, and a
   peaker's nameplate would buy trucks for fuel it never burns. Plants on site are not in `needOnSite`.
5. ★ (REV-PFR1 item 2, reversing the first draft's call) A short fleet serves the plants' fuel first and whole: its legs
   come off the top of the fleet at a literal 1 in `Haulage.deal()`, the sectors are dealt the room left (smallest first,
   the largest cut, growth pro rata, as before), and `billMonth()` carries the plants' row whole and fits only the
   sectors into the room it leaves. The first draft dealt the plants like a works and billed their carried part; but the
   dispatch reads no truck, so the cut part was burned all the same and moved free, and where the plants were the largest
   standing demand they took the whole shortfall and the works kept a literal 1. Firm means served first, not served free.
   Two corners, recorded: a month whose plants' fuel alone passes the fleet in force carries it all the same (Haulage's
   carried then passes its capacity; the fleet buys to the need within months), and a city with no trucks bills nothing
   at all (billMonth()'s early return, as for the sectors).
6. ★ The freight is its own line on the utility, not inside `getFuelBill()`: the fuel's lines on a page stay the
   fuel's, and the net income takes both.
7. ★ No `SAVE_FORMAT` bump: an older save reads the freight paid and the plants' need as 0, which is what its build
   paid and counted (Gson leaves a missing key alone); the next haul strikes both.
8. ★ PWF1's power is the bill's own rule through the template's methods, a works making power credited its surplus at
   the works' price (PW1-R's `ownCosts` rule), not the brief's shorter `(1 - standing) x draw - gen` at one price:
   identical for a works that makes none (PowerFloorCheck asserts the brief's form for the smelter to 1e-9), and right
   for the Coke Ovens' 8,000 kW past a 2,200 kW draw (asserted as a credit).
9. Nothing holds `flowCostPerUnit()` (grep: its three readers call it live), so the brief's "a held cost raises" has
   nothing to raise.
10. The plants' moves are tallied under `"city"` in Haulage's moves (the map's trucks carry them); nothing reads the key.

## Check reality

- A power plant's fuel cost is its delivered cost. EIA reports the cost of coal to the electric power sector
  delivered, and measures its transportation cost as the delivered cost less the commodity's: in 2022, $18.69 of a
  $45.78 delivered short ton, about 41%; in 2023, $18.77 a ton (2023 dollars)
  (https://www.eia.gov/todayinenergy/detail.php?id=64564; https://www.eia.gov/todayinenergy/detail.php?id=43695).
  More than three quarters of it moves by rail, all or part of the way. The planner now prices the plants' fuel
  delivered.
- A works' marginal cost includes the electricity a unit takes, and a refinery's run margin is net of its utilities
  (PWF1). In CopperRefiningCheck's played fixture the run's power is 29% of the anode's floor (a struck industry price
  of 0.0589 a kW-month, the short grid MaterialsCheck 23 also strikes, against anode at 0.2484 a tonne), far above a
  real smelter's share at an industrial tariff. That is the town's short grid pricing its power (PW1's merit order),
  not this batch's; at the founding tariff the share is 0.13%.

## The checks

- New: **PlantFreightCheck** (42): section 1 red on main (above); the haul to the cent, the income, the audit closing in
  all 9 months; the need and the deal; a half-imported month hauled too; the planner's delivered price (the marginal
  with the freight less without is a unit's tonnes x the leg price x the fuel a kWh, to 1e-12; `yearRunning` higher); section 6 (REV-PFR1 item 2) below.
- New: **PowerFloorCheck** (23): `runPowerCost` held to the brief's law for the smelter and as a credit for the Coke
  Ovens; the anode's floor dearer by the smelters' run power over their anode; at three net export prices between the
  two floors the smelters order none for export and no concentrate, and over both the whole spare; the refinery's
  perTonne dearer by the units' run power over nameplate crude; at crude prices between, the run is none, and past
  both it runs.
- Restated to every shipper (the real law: a carrier bills a power plant for its coal), each with an assertion that
  the plants' part is there: **HaulageCheck** (its 14 reds were all the plants: 0 with the row disabled for one run):
  the sums over sectors in its helpers (`sum`, `tradeShares`, `nameplate`, `predict`, `compare`, the Town's
  `standingTotal`), the deal's key counts (+1, the plants'), the plants' share a literal 1 among the smallest standing
  demands, the reload compares the sectors' legs to the bit and asserts the plants' row is empty after a load while
  their need and share are saved. **PowerPriceCheck** section 5: income less `getFuelFreight()`; section 4: the coal
  row's marginal adds the haul of a unit, and the shock's term is SHOCK x the price at the mine. **FreightViewCheck**:
  the strips' sums add the plants' moves and lines; the shippers' lines read the plants' row against the utility's
  freight paid, and the plants are listed. **CopperRefiningCheck**: the anode's cost by hand adds the run's power
  (`(1 - standing) x draw x electric share x industry price`).
- Named run (laptop, 2026-12-03, on 0.9.258; `--fast` exit 0 after merging 0.9.259): 18 of 19 green (PlantFreight,
  PowerFloor, Haulage, PowerPrice, FreightView, Refinery, Materials, CementConcrete, ModernEngineering, SaveFile,
  ReadPath, Gdp, PowerPlants, PowerDispatch, PowerView, PowerPlan, CopperBuffer, UndemandedFeed). CopperRefiningCheck
  1-10 green; 11 red only on `ROD_CHILD_MINUTES` (28): the laptop held at 85% committed for an hour, and the PC takes
  1,647 s for that child unloaded (LP-G1-notes, GB6). This tree's own seed 1 to m2400 ran clean (exit 0, "All checks
  passed"), so the box's dry run judges section 11.

## The review (REV-PFR1, on 2df53ef05) and its mends

No code defect held the gate; money to the cent, old saves, the fleet, view and deal, the planner and both PWF1 floors
were confirmed. Mended before the 80:

- **Item 2, the short fleet** (call 5, reversed): the plants first and whole in `Haulage.deal()` and `billMonth()`.
  PlantFreightCheck section 6: PowerPriceCheck's coal town at ask `PLANTS_LARGEST_ASK` (0.5), the plants' coal the
  largest standing demand (43,378.503 t against the mine's 15,425.790 t and Retail's 9.6 t at the last haul with the
  fleet sufficing); the fleet cut to the standing less `SHORT_OF_MINE` (half) of the mine's, 51,100.998 t. The haul deals
  the plants a literal 1 (40,523.811 t), Retail 1, and the mine the room left (0.553913); the next haul (month 10) bills
  the plants all 36,514.962 t of their legs at the tonne's price (1.17099758) and the mine its cut share, Haulage's bill
  = the sectors' lines + the plants' line, the utility's lines = its freight, both months' audits closed (8 checks).
  RED BY MUTATION (the committed, unmended Haulage.java, run and restored): 3 of 42 red, the plants dealt 0.880233
  (35,670.408 t of 40,523.811 t: they took the whole shortfall) and billed 1.03075108 against 1.17099758 whole, about
  4,379 t of coal moving free; the mine's share 0.808194.
  HaulageCheck restated to the law: the deal's section d (the standing share is the room the plants leave over the
  sectors' standing: 250,652 t less 252 t over 311,300 t, 0.804369; the plants and every sector but the largest keep a
  literal 1, whatever the plants' size); its "trucks half short" line (after a fleet of none the half fleet is the
  sectors' growth pro rata from the room the plants leave: 0.4980 of the city's 0.5000, the newest share); `predict()`
  and `compare()` (the plants billed at a whole 1 of their share, only the sectors at the common fit).
- **Item 3, the save**: HaulageCheck's reload asserts the utility's freight of the last haul round-trips in all and by
  line (0.022296488k), and that the next month bills the loaded city's plants what it bills the live city's, to the bit
  (0.052731712k, "Haulage" both), the plants burning hauled coal.
- **Item 4**: `SectorScreen.shipperRow` gives " ›" only to a row with a page; the card's javadoc, info and caption.
- **Item 5**: `Sector.exportsAtNoLoss()` and `flowCostPerUnit()`'s javadocs: a works that draws power has a floor above 0.
- Runs (laptop, direct, 02:00-02:10): HaulageCheck 138 OK, PlantFreightCheck 42, FreightViewCheck 122, HealthCheck,
  VanCheck, Forms1900Check, PowerPriceCheck all green (the four that read the deal or the plants' freight); `--fast` 0.

## Where it stands

Mends at 2df53ef05 mailed 2026-12-03 01:33; REV-PFR1 found no defect to hold the gate (01:45) and asked items 2-5,
mended here. Next: mail "PFR1 mends at <commit>"; REV-PFR1 looks at item 2's delta, and its SHIP is the go for the 80
(merge origin/main first; the box against docs/ensemble/0.9.255.md; docs/ensemble/PFR1.md and the "Named run" from it);
then "PFR1 dry run?" (pick ALL); then drop the marker and mail ready.

## For the manual

- The power plants' coal and oil now pay their haul: Haulage's trucks carry the city leg, the railway its part, the
  quay its handling, and the utility pays it out of the electricity income beside the fuel. The Freight page lists
  "Power plants" among the shippers. The plants' fuel is priced delivered in the merit order and the planner.
- A works ships a flow good abroad only while its price covers the inputs and the power its run takes past the
  standing share; the refinery runs a barrel only while its products cover the crude, the vans and that power.
