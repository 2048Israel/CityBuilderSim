<!-- readiness: provisional -->
## changelog
### {next} — PFR1, the power plants' fuel pays its freight, and the order floors count power (with PWF1) — 2026-12-03, ready, see docs/queue/PFR1-notes.md
The plants' coal and oil reached them through `Markets.draw()` with no buyer's row, so no haul was billed or carried
for them: in month 9 of a city burning its own mine's coal, 4,106 t moved free. They are now a shipper (`Shipper`,
`UtilitiesHandler.FuelRow` keyed `"city"`; `buyPowerFuel()` runs just before `chargeFreight()`): Haulage's leg, the
railway's and the quay's are billed and paid out of the electricity income, to the cent and noted in the audit;
Haulage's fleet counts the fuel burned and, short, carries it first, hiring outside carriers (paid abroad) for what its
trucks cannot; the merit order and the planner price it delivered (EIA: the transport was 41% of coal's delivered cost
to power plants in 2022). The Freight page lists "Power plants" among the shippers.
PWF1: `Sector.runPowerCost()` puts a run's power past the standing draw (a works making power credited its surplus)
in `flowCostPerUnit()`, so the buffer gate, the export bound and the forecast see it, and in the refinery's cost of a
barrel. New PlantFreightCheck and PowerFloorCheck; HaulageCheck, PowerPriceCheck, FreightViewCheck, the three rail and
port sums and CopperRefiningCheck restated to the plants' haul and the run's power. No save format bump.
<!-- PWF1's Queued row goes out by the orchestrator's records push, as KBQ1's and FPA1's did for KPZ1. -->
## queued
| VBB1 | `settleActivity()` reads the vans' freight ratio after the month's buy-back while the make ran on the worn fleet, so a solvent works' settled activity overstates its make by the wear (PowerDrawCheck's mine at four tenths, its purse whole: 0.4 against 0.39867 made); read the ratio the make ran at | docs/queue/PFR1-notes.md, "The dry run" |
## known-reds
LongPlaytest | a building on the map moved | BMV1 | 2026-12-03 | THE MOVES' unexplained move, BMV1's class on main: at m602 one Water Treatment Plant carried into district (-1,0) (drawn 1->1, counted 0->0) moved with the district's carry log the same and no run or mine born there; PFR1 changes no map, plan or watch code, its economy moves the playtest's path (PFR1-notes.md, "The dry run")
