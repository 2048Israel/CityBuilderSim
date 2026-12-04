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
   `billMonth()` takes the plants' row at a share of 1 whatever its key was dealt (REV-PFR1 P3: in the first haul after
   the plants start burning hauled fuel, or after a save from before PFR1, "city" has no share and `shareOf()` read the
   newest). The corner (REV-PFR1 P2, the orchestrator's call): a month whose plants' fuel alone passes the fleet in force
   has the trucks carry their capacity of it and no sector's, and the rest is hired from outside the city, billed to the
   plants as "Outside haulage" and paid abroad (`- utilities OutsideHaulage`, a TRADE line in the money audit, in the
   utility's imports and the trade table's services), as a plant short of carriers hires them; Haulage's carried never
   passes its capacity. A city with no trucks bills the plants' legs wholly outside and the sectors nothing: below the
   whole horse form it hires no teams either, whether or not the plants have legs (`billMonth()` reads h as 0 when it has
   no carriers of its own; REV-PFR1's second look, a: the first cut of the gate let the plants' legs bill every
   shipper's teams part in a truckless city at h in (0, 1), and the city without plants' legs none).
5a. ★ The outside carriers charge the month's quote, the city's own scarcity priced in, with no premium of their own and
   not a world freight rate: the plants pay a tonne the same trucked or hired, the shortage shows in the quote, and no
   new dial is needed. Real outside carriers are the spot market, which runs above contract rates while trucks are short
   and meets or falls below them when there are enough: DAT's spot van rate led contract for seven months to January
   2021, when contract overtook it with truck posts down 18% a year
   (https://www.supplychaindive.com/news/inflection-contract-spot-rates-freight-trucking/594738/), and the two stood
   equal at $2.85 a mile in September 2021
   (https://www.fleetowner.com/news/article/21178893/truckload-rates-hit-record-high-in-september-as-holiday-shipping-comes-early).
   The quote is that market's answer: in exactly the months the plants pass the trucks, the tightness is near 1 and the
   quote walks toward allowed over capacity x up to `MAX_SCARCITY_MULTIPLE`. It never reads 0 in play: before a quote
   is struck `getQuote()` is `estimate()`, a truck tonne's cost (its capital, diesel and drivers), and a struck quote
   walks toward the fleet's running costs and return over its capacity (REV-PFR1's second look, b: "with a quote of 0 the
   outside tonnes move free"; only a fleet with no costs would make it 0). The outside part is not Freight's revenue
   and not in Haulage's bill or carried; it is in `getOutsideTonnes()` and `getOutsideBill()` for a screen later (the
   UX19 study covers the Freight page).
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
  **RailCheck**, **HomeRailCheck** and **LandlordPortCheck** (found at REV-PFR1's follow-ups, below): their sums over
  the sectors' Rail freight and Port handling lines add the utility's row's.
- Named run (laptop, 2026-12-03, on 0.9.258; `--fast` exit 0 after merging 0.9.259): 18 of 19 green (PlantFreight,
  PowerFloor, Haulage, PowerPrice, FreightView, Refinery, Materials, CementConcrete, ModernEngineering, SaveFile,
  ReadPath, Gdp, PowerPlants, PowerDispatch, PowerView, PowerPlan, CopperBuffer, UndemandedFeed). CopperRefiningCheck
  1-10 green; 11 red only on `ROD_CHILD_MINUTES` (28): the laptop held at 85% committed for an hour, and the PC takes
  1,647 s for that child unloaded (LP-G1-notes, GB6). This tree's own seed 1 to m2400 ran clean (exit 0, "All checks
  passed"), so the box's dry run judges section 11.
- The 80 (the box, 2026-12-03 evening, on 067837c1a = 0.9.271 merged; `docs/ensemble/PFR1.md`, scored against
  `docs/ensemble/0.9.267.md` as the orchestrator set; 29.7 min): exit 0, batch verdict PASS, hard 10/10 (M1 0 and F1
  0/16 in all five policies), criteria 23/26. Four info verdicts changed: AUTO2 A1 PASS -> FAIL (median 2.86% against
  2.85%, 11 of 16 in band against 12), HIGH R2 PASS -> FAIL (unemployment over the twin 0.36 points against 0.52, the
  line 0.50), SHOCK K2 FAIL -> PASS, ZERO_HOT H2 VACUOUS -> PASS. T1 16/16 at m656 against m642, one seed at m1,883.
  The lag rule (tools/ensemble/README.md): AUTO2's median people over the base's, its own 16 runs against SW3's on
  the box, 0.73x / 0.85x / 1.04x / 0.83x / 0.88x at m480 / 600 / 720 / 960 / 1,200 (Welch's t on the logs -1.9, -2.2,
  -1.6, -1.4, -1.1); final 0.94x. Every gap is within 1.5x, so it says nothing and no control is owed. A lean behind
  is the direction the change points (the plants now pay their fuel's haul, and the price of power carries it).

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

REV-PFR1 gave SHIP on 0477fe583 with two follow-ups before the 80, both taken (call 5):

- **P3**: `billMonth()` read the plants' row at `shareOf(Trade.CITY)`, the newest share when "city" had no deal (the first
  haul after the plants burn hauled fuel; the first after an older save). The firm row now takes 1, whatever it was dealt.
- **P2, the cap** (the orchestrator's call): the plants alone past the fleet were carried whole, so Haulage's carried
  passed its capacity and HaulageCheck's own law broke, unasserted, at its near-empty fleet. Now the trucks carry their
  capacity of the plants' legs and no sector's, and the rest goes to outside carriers at the month's quote: the plants'
  "Outside haulage" line, Haulage's `getOutsideTonnes()`/`getOutsideBill()`, and the utility's `getFuelFreightAbroad()`,
  paid abroad (MoneyAudit `- utilities OutsideHaulage` in TRADE, the "chk" note now the freight paid at home; Game's
  `setUtilityImports()` and `tradeByGood()`'s utility abroad). A city with no trucks bills the plants' legs wholly outside.
  HaulageCheck's near-empty fleet (section 8): 31.155239 t carried of 31.155239 t capacity against the plants' 247.071 t;
  the sectors (270,112 t of legs) billed 0; the plants 0.001310k on Haulage and 0.009081k outside (215.916 t), which is
  247.071 t x 0.00004206; the utility's freight is its lines (4 lines). `predict()` and `compare()` hold the plants at
  `plantsFit()` of their legs on Haulage and the rest outside. PlantFreightCheck section 7, a game month on a fleet of
  half the plants' standing: 21,689.252 t of trucks against 40,523.811 t of legs; the trucks carry the fleet, the
  sectors' 9,559.949 t are billed 0, the plants 0.678053108k on Haulage and 0.588809234k outside (18,834.559 t), Freight
  books the Haulage alone, and the audit's outside line is the abroad part and the month closes (5 checks).
  RED BY MUTATION (`firmFit = 1`, the cap removed, run and restored): 2 of 47 red, 40,523.811 t carried on 21,689.252 t
  of trucks, the plants billed 1.26686234 on Haulage against 0.678053108, and nothing outside against 18,834.559 t.
- **Three harnesses that sum the shippers' lines were red, and I did not see it.** RailCheck, HomeRailCheck and
  LandlordPortCheck were red on every PFR1 commit from ca056dd2e, where the plants became a shipper, through 2df53ef05
  and 0477fe583, which went to review with them red, until 1e3e9c9e6. None was in my named picks: those named only the
  harnesses I had restated, and I did not search the tree for other sums over the shippers' lines. They were found by
  running RailCheck for P2's balance of payments. The dry run's ALL would have stopped the gate on them. Restated to the
  law: RailCheck's billed against charged, HomeRailCheck's relieved tonnes and its lines against the rail revenue, and
  LandlordPortCheck's remainder and summed lines now count the utility's row. Each asserts the plants' part above 0 in
  its fixture, so the footing cannot pass on an empty line (REV-PFR1's second look, c).
- Runs (laptop, batch-check, 02:36-03:05): HaulageCheck 142 OK, PlantFreightCheck 47, PowerPriceCheck, FreightViewCheck,
  Forms1900Check (the horse form and the new early return), ForeignCheck, RailCheck, HomeRailCheck, QuayRailCheck,
  IslandRailCheck, PortCheck, LandlordPortCheck green. Mailed "PFR1 mends at b673f82ff" 03:09.

REV-PFR1 gave SHIP on the cap (03:14) with three P3s, no further look needed, all done:

- **a, the early return** (call 5): `billMonth()` reads h as 0 when the city has no carriers of its own (no trucks, below
  the whole horse form), so the plants' legs go outside and no sector's teams part is billed either way. HaulageCheck,
  after the near-empty fleet: no trucks at h = .5, the plants' legs there; carried 0, the bill 0, the sectors and the
  plants' Haulage line 0, and all 247.071 t outside at the quote (0.310721k).
- **b, the outside price** (call 5a): named as a call, with DAT's spot-against-contract record; not queued.
- **c, the footings**: each asserts the plants' part above 0 in its fixture. RailCheck: the plants' rail line 1.2547k
  of 258.08k, their Haulage 0.0302k of 0.40k. LandlordPortCheck: 0.067927k of the builders' and plants' 0.427733k
  remainder; 0.0679k of 29.3277k summed. HomeRailCheck: the plants' rail line in all four months (1.630852k,
  1.493333k, 0.005059k, 0.007264k); the relieved tonnes with the yard, the plants' 66.0 t. In the depot city the plants
  relieve nothing: they bought no coal at home (it lands by sea, which no yard relieves there), so the line asserts the
  plants' part above 0 wherever they have any and 0 bought at home where they have none.
- Runs (laptop, batch-check, 03:20-03:50): HaulageCheck 143 OK, RailCheck, QuayRailCheck, IslandRailCheck, HomeRailCheck,
  LandlordPortCheck, Forms1900Check, PlantFreightCheck 47 green.

## Merging MTI1 (0.9.263): the trade record's bridge

MTI1 brought `TradeFoot`, the partners' trade record bridged to the accounts: partners - afterTheStrike +
lastMonthsLate + services = accounts, the services being what the city buys abroad with no good behind it. The
accounts' imports now hold the plants' outside haulage (P2: `setUtilityImports()`), and no partner counts it, so the
bridge would have come up short by it in any month the plants' fuel passed the trucks. `TradeFoot.of()` adds
`getFuelFreightAbroad()` to the services bought, beside the plants' upkeep (its javadoc too). PlantFreightCheck section 7
asserts the bridge holds in the outside-haulage month (`PartnersCheck.bridgeFails`), the haulage among the services.
RED BY MUTATION (TradeFoot without the term, run and restored): 1 of 48 red, month 10 bought side not bridging by
0.5888k, the month's outside haulage (0.588809234k). Only generated docs conflicted in the merge.

## Merging SW3 (0.9.267): the first works warranted at their opening

SW3 moved the power planner's order (`PowerPlan`, `BuildAdvice`, `WorksValue`); PFR1 prices the plants' fuel delivered
in it. Only Game.java was touched on both sides, in hunks far apart, and only generated docs conflicted. On 50a9d1676,
on the laptop: PowerPriceCheck 95, PlantFreightCheck 48, PowerWiresCheck (393 months' audits to the cent) and
EssentialWorksCheck all green; PowerPlanCheck's one red is main's, gate.txt's exact line (the whole-order Diesel 73).

## The dry run (3a1791af0, the box, cbs-gate-PFR1-hTXI4qkJ) and its mends

It stopped on 57 unnamed lines in seven harnesses. With `Sector.runPowerCost()` returning 0 (on scratch, not the
tree) PowerDrawCheck's, CoalMiningCheck's, HydrogenSteelCheck's and SubstationCheck's go green: PWF1's run cost.
The orchestrator's ruling (2026-12-03): fixtures that price power at 227 to 3,900 times the tariff, with no plant
of their own, are uncaused premises the run cost exposes; restate them to a real tariff, every law kept hard. The
real-world reading (Check reality): a works does not run on power at the cap when its goods cannot pay for it.

- **PlantFreightCheck** (1): "no sector" was an exact zero; the room the capped plants leave rounds to 1.1e-16
  on the box. To the cent (`TO_THE_CENT`) at d723ee0f0; since REV-PFR1's SHIP the model is mended instead and the
  exact zero restored (below).
- **PowerPlantsCheck** (1): REV-PFR1 P2 books the plants' outside haulage in services (`Game.tradeByGood`); the
  services line is now the upkeep and the outside haulage.
- **PowerDrawCheck** (36). Its fixtures billed power at 1 a kW-month, about 3,900 times `FOUNDING_TARIFF`; at 1
  the Iron Mine's run cost 12.6 times its iron's export, so nothing ran. `PRICE = UtilitiesHandler.FOUNDING_TARIFF`,
  the bills asserted times it. Section 2's mine: at the old price its purse went into debt and its vans were not bought
  back (a month's 1/300 worn). At the tariff it stays whole and buys them back after the make, and the settled activity
  reads the bought-back fleet while the make used the worn one (0.4 against 0.39867 made). `staffInDebt()` keeps the
  purse in debt (`IN_DEBT`), the premise the laws were written on: four tenths reads 0.397344 made, fleet 0.993361,
  main's figures. The gap is main's (PL1's order), queued as VBB1. 5d's grocer keeps the price of 1: its premise is a
  bill that leaves the till short, and a grocer's order is not a run PWF1 prices. `midMonth()`'s electrolyser city was
  short on the founding 10 MW of wires, its power at the cap, and its three hydrogen works idle (main: activity
  0.016032, a 1,082.1 kW saving). With 30 more Coal Power Plants (`MID_MONTH_PLANTS`), 4 Substations and a third month
  it is served at 36.9 times the tariff: activity 0.003065, a 206.9 kW saving. 426 ok.
- **HydrogenSteelCheck** (2): section 4's played city had a 483 MW works on 10 MW of wires, its power at the cap
  (227 times), and steel's run cost of 0.317 a tonne against 0.186 net abroad refused the steel. With 14 more Coal
  Power Plants (`SERVING_PLANTS`), 2 Substations and three months it is served (ratio 1) at 77.8 times (a coal
  plant's marginal in the 1900 city thrown to FE4): steel made, pellets captive. The fixture line asserts the
  served book. 13 ok.
- **CoalMiningCheck** (1): section 8's coal town's load is past the founding 10 MW, with its own coal plant behind
  the wires: 227 times the tariff, and thermal's run cost of 0.00367 against 0.000643 abroad. Two distribution
  substations (ASH1's 5 MW) and a month more: served at 2.1 times, 17,504 t of thermal and 16,046 t of coking made.
  42 ok.
- **SubstationCheck** (1), PW5-F1's three-district town. Its first dispatch runs on a plant not yet staffed, so the
  third month is at the cap. On main the lime kiln's thermal was lifted in it, and that stock covered the fourth,
  where the finding is read: "ordered and made nothing" held by the stock. PWF1 refuses the capped month's lift (the
  kiln refuses its own run too), so the thermal is lifted in the fourth (15,836 t, a 24,282 diesel bid), whatever its
  margin (a home demand runs, CPB1). From the fifth the margins are positive on main too (thermal +5.9e-5, coking
  +2.0e-4), so no month holds the old conjunction. Restated to what the wires price out: both margins negative (PFR1
  -1.38e-4 and -7.35e-4; main -5.4e-5 and -2.4e-4), the coking coal neither made nor bought at home where one
  district's is (5,418 t), and flat wires restore the chain; `WireFinding` gains `cokingMade`. The only law whose
  text moved. 33 ok.
- **LongPlaytest** (1, and its exit): "a building on the map moved", m602, district (-1,0): 1 Water Treatment Plant,
  drawn 1->1, counted 0->0. The box is carried in (the district's plan counts none), the district's carry log is the
  same both months, and no run or mine was born there: THE MOVES' unexplained move, the class BMV1 holds on main (a
  Pulp Mill, today's founding, m1204). PFR1 touches no map, plan or watch code (CityMap, DistrictPlan, CityRuns and
  LongPlaytest unchanged; its diff is the fuel's haul, Haulage and the run cost). Its economy moves the playtest's
  path, and on that path the packing moved a standing box. Named under BMV1.

VBB1, queued: `settleActivity()` reads the vans' freight ratio after the month's buy-back while the make ran on
the worn fleet, so a solvent works' settled activity overstates its make by the fleet's wear (PowerDrawCheck's mine
at four tenths, its purse whole: activity 0.4 against 0.39867 made, `PfrProbe3` on scratch). Read the ratio the make
ran at. Main's since PL1; PFR1 only uncovered it by restating the fixture's price.

## REV-PFR1's SHIP on the dry run's mends (d723ee0f0)

SHIP, with one P2 and three P3s, all taken:
- **P2, PowerDrawCheck's `midMonth()`**: its fixture line now asserts the served book (`getStruckBook().ratio == 1`),
  not only prints it. 426 ok.
- **P3, the cap's dust, mended in the model**: `Haulage.billMonth()` took the room the capped plants leave as
  capacity less firmSum x firmFit, which is rounding (1.1e-16 on the box) and carried each sector that much. The
  room is now 0 when the plants alone pass the trucks; PlantFreightCheck is back to `sectors == 0`, exactly (48 ok,
  HaulageCheck green). PWF1's cap, this batch's code. The trace cannot move: the changed
  expression is reached only when the plants pass the trucks, and LongPlaytest's default 1900 founding, played on
  the laptop with the old line and a print on that branch, never reached it in its 2,400 months (no print; the same
  one m602 move its only red). So the default trace is bit for bit as before and the 80 stands. On a seed that
  does cap the plants, a sector was carried about 1e-16 of its legs before and nothing now, which can move a
  later figure only through rounding.
- **P3, the known-red row**: the red line is `a building on the map moved` padded, `1 time(s), months 602-602`; it
  names no building (the worst-month line under it does: one Water Treatment Plant carried into district (-1,0)),
  and `KnownReds` reads only the red line. The row's part is the whole line, count and months with it, the narrowest
  it carries: a second move, or one in another month, prints NEW. docs/queue/BMV1.md gains the default 1900
  founding at d723ee0f0 as its shorter reproduction (602 months against 1,204, about 900 boxes against 21,709).
- **P3, notes and records**: the changelog block says PW5-F1's thermal "made nothing" left the law; VBB1's row says to
  drop `staffInDebt()` when it mends, so the solvent mine becomes the check. The 77.8 times split (`PfrProbe11` on
  scratch, HydrogenSteelCheck section 4's served city, its second month, each per kWh over the losses, in times the
  tariff): industry 77.81 = the coal plant's energy 66.52 (fuel 59.26, the haul 0.26, upkeep 7.00) + the wires
  11.29. No outside haulage: Haulage carried the plants' 4,711 t itself, the utility's freight abroad 0. So the fuel
  is 76% of the price, the wires 15%, upkeep 9% and the haul 0.3%; the haul is 0.4% of the delivered coal (0.000249
  a unit on 0.05675). In the capped first month (311 times) the haul was 0.9%.

Check reality: the haul does not dominate, so nothing is restated. Transport is about 41% of coal delivered to US
power plants (EIA), but that average is long rail hauls from distant basins; a mine-mouth plant pays next to nothing
for transport, and the city's haul is a truck leg inside the city, which is that case. Coal the city imports already
carries the world's freight in its price (`Good.baseFreight()`, 12.5% of thermal coal's import price), so neither
end is a long haul. A city that hauls its coal hundreds of kilometres by rail is not modelled. That is a finding for
the todo, not this batch's.

## Where it stands

Mends at 2df53ef05 mailed 2026-12-03 01:33; REV-PFR1 found no defect to hold the gate (01:45) and asked items 2-5,
mended at 0477fe583; SHIP on it with P3 and P2, both taken, mailed at b673f82ff (03:09); SHIP on the cap
(03:14) with three P3s, done here. The 80 ran on the go (21:22) on 067837c1a, against docs/ensemble/0.9.267.md
(SW3's, as the orchestrator set; HCT1 has since brought 0.9.270.md): PASS, hard 10/10, the lag within 1.5x
("The checks", above), recorded as docs/ensemble/PFR1.md; A1, R2, K2 and H2 kept as info. The dry run went red
(above): six harnesses mended, LongPlaytest named under BMV1, VBB1 queued. Next: "PFR1 mends at", REV-PFR1's
delta look at the restated fixtures, then a new dry run after MED2's gate, the gate-run line, the marker dropped,
and ready. REV-PFR1 gave the mends SHIP with one P2 and three P3s, all taken at f0a0af880 and the commit after
it ("REV-PFR1's SHIP on the dry run's mends", above). The new ALL dry run on 64dc4b035 (the box's cbs-gate-PFR1-WNEP5HNm,
2026-12-04, the suite 2,753 s) is green: known red only, LongPlaytest's the m602 row, no unnamed line. The gate-run
line is first in the ship file and the marker dropped.

## For the manual

- The power plants' coal and oil now pay their haul: Haulage's trucks carry the city leg, the railway its part, the
  quay its handling, and the utility pays it out of the electricity income beside the fuel. The Freight page lists
  "Power plants" among the shippers. The plants' fuel is priced delivered in the merit order and the planner.
- A short fleet carries the plants' fuel first; what its trucks cannot carry of it is hired from outside carriers at the
  city's freight quote, paid abroad, and the works wait for trucks.
- A works ships a flow good abroad only while its price covers the inputs and the power its run takes past the
  standing share; the refinery runs a barrel only while its products cover the crude, the vans and that power.
