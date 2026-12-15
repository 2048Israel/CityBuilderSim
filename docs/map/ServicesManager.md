# ServicesManager.java - 512 lines · 43 methods · 0 constants · model

`ham/citybuildersim/ServicesManager.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (25), [BuildingType](BuildingType.md) (16), [Sector](Sector.md) (7), [Traffic](Traffic.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [InfrastructureManager](InfrastructureManager.md) (3), [BuildingManager](BuildingManager.md) (2), [Sectors](Sectors.md) (1), [EquipmentForms](EquipmentForms.md) (1), [Substations](Substations.md) (1), [Good](Good.md) (1)

**Used by (16):** [AshbourneCheck](AshbourneCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [Game](Game.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ReadPathCheck](ReadPathCheck.md), [ServicesScreen](ServicesScreen.md), [SimulationEngine](SimulationEngine.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterStaffCheck](WaterStaffCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 13 | `private final BuildingManager buildingManager` |  |
| 15 | `private final UtilitiesHandler utilitiesHandler` |  |
| 16 | `private final InfrastructureManager infrastructureManager` |  |
| 19 | `private final double[] fillRate` | universal |
| 23 | `private final double[] utilityWages` | utilities labor - kept split so the utilities report can attribute payroll to electricity or water rather than showing one lump |
| 24 | `private final long[] electricityJobs` |  |
| 25 | `private final long[] waterJobs` |  |
| 41 | `private DoubleSupplier freshCapSource` | Where the fresh water limit comes from (0.7.59, batch J2): the city's land and rights, read each time the services update - Game hands in Game.getFreshCap() - so every path that updates them (the month, the load, the ... |
| 52 | `private java.util.function.ToDoubleFunction<String> steamShareSource` | The steam share of a sector, by its key (R0c, the steam form; Sector.setSteamShare()): Game hands in the sectors' own. |
| 63 | `private java.util.function.Function<String, Sector> ownerSource` | The sector of a key, which holds the activity each of its buildings' draw was settled at (PL1; Sector, THE POWER IT DRAWS FOLLOWS WHAT IT DOES): Game hands in the registry's. |
| 112 | `private double electrolyserSaving` | The grid units a month the Hydrogen Steel Works fitted with FE10's electrolysers no longer draw, net of their sector's steam share (R6d, REV-R6d P1): EquipmentForms sets it from the works' counts at every pass (HeavyI... |
| 115 | `private double electrolyserPlanned` | ...and what they save of the load a forecast plans for (PL1). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 502 | **type** `public class ServicesManager` |  |
| 27 | 5 | `public ServicesManager(BuildingManager buildingManager)` |  |
| 43 | 3 | `public void setFreshCapSource(DoubleSupplier source)` |  |
| 54 | 3 | `public void setSteamShareSource(java.util.function.ToDoubleFunction<String> source)` |  |
| 65 | 3 | `public void setOwnerSource(java.util.function.Function<String, Sector> source)` |  |
| 70 | 3 | `private Sector ownerOf(BuildingsTemplate t)` | The sector that holds a building's activity, or null for one that draws whole. |
| 75 | 4 | `private double homeDrawScale(BuildingsTemplate t)` | The share of an unbilled home's own draw the year lets it draw (Sector.drawScale(), PW8): Real Estate's, which holds the year; 1 in a bare fixture. |
| 81 | 4 | `private double gridDraw(BuildingsTemplate t)` | What a building draws from the grid at the activity the month settled (Sector.powerBought(), PL1), less the part its sector turns with steam (R0c). |
| 87 | 4 | `private double plannedDraw(BuildingsTemplate t)` | ...at the activity a forecast plans for (Sector.plannedActivity(), PL1). |
| 93 | 4 | `private double worksPower(BuildingsTemplate t)` | What a building's works sell the grid at the activity the month settled (Sector.powerSold(), PL1). |
| 99 | 5 | `private double lessSteam(BuildingsTemplate t, double draw)` | A building's draw from the grid, less the part its sector turns with steam: the draw itself while no share is set. |
| 117 | 3 | `public void setElectrolyserSaving(double units)` |  |
| 122 | 4 | `public void setElectrolyserSaving(double units, double planned)` | ...at the settled activity, and at the one a forecast plans for (PL1). |
| 127 | 1 | `public double getElectrolyserSaving()` |  |
| 130 | 3 | `private double lessElectrolysers(double draw)` | A draw the grid is asked for, less the electrolysers' saving, kept at 0 or more; the draw itself, to the bit, while none is saved. |
| 135 | 3 | `private double plannedLessElectrolysers(double draw)` | ...and the load a forecast plans for, less what they save of it (PL1). |
| 143 | 7 | `public void updateServices()` | =============================== MAIN UPDATE =============================== |
| 155 | 94 | `private void updateProduction()` | =============================== UPDATE PHASES =============================== |
| 278 | 54 | `public void updateInfrastructure()` | Recomputes the road network from what is standing right now. |
| 334 | 3 | `public void updateTransitFare(double fare)` | The fare the player set, which decides how many of them ride. |
| 338 | 5 | `private void updateLabor()` |  |
| 344 | 3 | `private void updateHandlers()` |  |
| 357 | 17 | `public void updateServiceWages(double[] wages)` | NOTE: this used to be named updateIndustrialWages() - a copy-paste of EconomyManager's method name that had nothing to do with what this does. |
| 375 | 3 | `public void updateJobFillRate(double[] fillRate)` |  |
| 383 | 3 | `public UtilitiesHandler getUtilitiesHandler()` | =============================== GETTERS =============================== |
| 387 | 3 | `public InfrastructureManager getInfrastructureManager()` |  |
| 391 | 3 | `public double getEnergyRatio()` |  |
| 395 | 3 | `public double getWaterRatio()` |  |
| 406 | 3 | `public double getRoadRatio()` | What congestion lets the city actually get done, 0.35 to 1. |
| 419 | 3 | `public double getServiceNetIncome()` | What the CITY earns from the services it owns - now utilities only. |
| 423 | 3 | `public double getPricePerWatt()` |  |
| 428 | 3 | `public void setFuelPrice(ToDoubleFunction<Good> cityPrice)` | The city's price of a fuel the plants burn (PW1); null: the world's. |
| 433 | 3 | `public void setExchangeRate(DoubleSupplier rate)` | City money per world thousand, for the plants' upkeep (PW1); null: 1, at par. |
| 438 | 3 | `public void setCalendarMonth(IntSupplier month)` | The calendar month, 1 to 12, for the season of the month's load (PW1); null: none. |
| 442 | 3 | `public double getPricePerWaterUnit()` |  |
| 447 | 3 | `public double getMeanPricePerWaterUnit()` | The water's price a planner reads, the year's mean (UtilitiesHandler.getMeanPricePerWaterUnit(), PW1-R). |
| 452 | 3 | `public void setPopulation(long population)` | The people's water draw. |
| 461 | 3 | `public void printUtilityInfo()` | =============================== PRINTERS =============================== |
| 469 | 9 | `public void updateByCategoryHandlerDouble(BuildingType category, DoubleConsumer setter, ToDoubleFunction<BuildingsTemplate> get...` | =============================== GENERIC BUILDING AGGREGATION =============================== |
| 479 | 8 | `public void updateHandlerDouble(DoubleConsumer setter, ToDoubleFunction<BuildingsTemplate> getter)` |  |
| 492 | 3 | `public void updateFromGame(DoubleConsumer setter, double value)` | =============================== GAME → HANDLER HELPERS =============================== |
| 496 | 3 | `public void updateFromGameInt(IntConsumer setter, int value)` |  |
| 504 | 3 | `private void copyArray(double[] source, double[] target)` | =============================== ARRAY HELPERS =============================== |
| 508 | 3 | `private void copyArray(long[] source, long[] target)` |  |

