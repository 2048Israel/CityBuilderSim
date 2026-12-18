# FleetEconomics.java - 454 lines · 50 methods · 0 constants · model

`ham/citybuildersim/FleetEconomics.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The economics of changing one template's fleet, at today's prices.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (37), [Sectors](Sectors.md) (15), [Game](Game.md) (14), [EquipmentForms](EquipmentForms.md) (11), [Haulage](Haulage.md) (10), [JobType](JobType.md) (9), [Agriculture](Agriculture.md) (9), [RecipeChanges](RecipeChanges.md) (8), [Good](Good.md) (8), [LicenceFees](LicenceFees.md) (6), [Recipes](Recipes.md) (5), [Equipment](Equipment.md) (4), [StackCrew](StackCrew.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (2), [FleetPlan](FleetPlan.md) (2), [Sector](Sector.md) (1), [Recipe](Recipe.md) (1)

**Used by (14):** [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildingManager](BuildingManager.md), [BusinessInvestment](BusinessInvestment.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FleetPlan](FleetPlan.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [LicenceFees](LicenceFees.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [RecipeChanges](RecipeChanges.md), [StackCrew](StackCrew.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game game` |  |
| 39 | `private final BuildingsTemplate template` |  |
| 40 | `private final State before, after` |  |
| 41 | `private final long[] beforeCrew` |  |
| 42 | `private final Map<BuildingsTemplate, State> surroundings` |  |
| 43 | `private final double beforeTrucks, afterTrucks` |  |
| 44 | `private long[] addedCrew` |  |
| 45 | `private Projection oldSector, newSector` |  |
| 46 | `private double oldCropCapacity` |  |
| 231 | `private final Game game` |  |
| 232 | `private final String sector` |  |
| 233 | `private final EquipmentForms.Weights forms` |  |
| 234 | `private final long[] crew` |  |
| 235 | `private long ownedDiploma` |  |
| 236 | `private double crops, room` |  |
| 393 | `private final EquipmentForms.Weight weight` |  |
| 394 | `private double bought, bill` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 444 | **type** `final class FleetEconomics` | The economics of changing one template's fleet, at today's prices. |
| 13 | 20 | **type** `record State(long quantity, Map<String, Long> unfitted, String[] recipes)` | Equipment absences and the two recipes of an absolute fleet state. |
| 14 | 4 | `{ ... }` _(in FleetEconomics.State)_ |  |
| 19 | 1 | `long missing(String piece)` _(in FleetEconomics.State)_ |  |
| 21 | 5 | `State withMissing(String piece, long count)` _(in FleetEconomics.State)_ |  |
| 27 | 5 | `State withOpening(Map<String, Long> perBuilding, long count)` _(in FleetEconomics.State)_ |  |
| 34 | 3 | `static State installed(BuildingsStacks stack, String[] recipes)` |  |
| 48 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after)` |  |
| 52 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew)` |  |
| 56 | 4 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew, Map<BuildingsTemplate, Stat...` |  |
| 61 | 11 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew, Map<BuildingsTemplate, Stat...` |  |
| 73 | 3 | `static double currentTrucks(Game game, BuildingsTemplate t)` |  |
| 77 | 1 | `State before()` |  |
| 78 | 1 | `State after()` |  |
| 79 | 1 | `double beforeTrucks()` |  |
| 80 | 1 | `double afterTrucks()` |  |
| 81 | 1 | `Map<BuildingsTemplate, State> beforeFleets()` |  |
| 82 | 1 | `Map<BuildingsTemplate, State> afterFleets()` |  |
| 84 | 5 | `private Map<BuildingsTemplate, State> fleetsWith(State here)` |  |
| 90 | 7 | `static double openingTrucks(BuildingsTemplate template, Map<String, Long> without, long count)` |  |
| 98 | 10 | `long[] crew()` |  |
| 109 | 3 | `static boolean hasSectorForms(BuildingsTemplate t)` |  |
| 113 | 3 | `static boolean hasSectorForms(String sector)` |  |
| 117 | 7 | `static boolean changesSectorForm(Equipment piece)` |  |
| 126 | 3 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites)` | Other physical fleets remain the same through a refit, or move to their saved sites before a new order. |
| 130 | 13 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites, boolean ...` |  |
| 144 | 3 | `static boolean covers(BuildingsTemplate t, String sector)` |  |
| 148 | 12 | `private void projectSector()` |  |
| 161 | 9 | `static long[] sectorChange(Game game, String sector, Map<BuildingsTemplate, State> before, Map<BuildingsTemplate, State> after)` |  |
| 172 | 50 | `static CrewRange[] sectorRange(Game game, BuildingsTemplate t, Map<BuildingsTemplate, State> otherFleets, State before, State f...` | Conservative grade bounds for the whole sector, including signed layoffs at partial hiring. |
| 223 | 3 | `private static CrewRange between(double a, double b)` |  |
| 227 | 2 | **type** `private record Projection(long[] posts, double horseShare, double operated, double machines, double drivers...` |  |
| 230 | 48 | **type** `private static final class SectorTotals` |  |
| 238 | 5 | `SectorTotals(Game game, String sector, Map<BuildingsTemplate, State> fleets)` _(in FleetEconomics.SectorTotals)_ |  |
| 244 | 13 | `void add(BuildingsTemplate t, State fleet)` _(in FleetEconomics.SectorTotals)_ |  |
| 258 | 19 | `Projection project(SectorTotals before, double trucks)` _(in FleetEconomics.SectorTotals)_ |  |
| 279 | 4 | `private static double outputAt(Game game, BuildingsTemplate t, State state, Good good)` |  |
| 284 | 8 | `double marketable(Good good)` |  |
| 293 | 4 | `static long[] crewAt(Game game, BuildingsTemplate template, State state)` |  |
| 298 | 3 | `double payroll(double[] wages)` |  |
| 302 | 7 | `static double payroll(long[] posts, double[] wages, double[] fill)` |  |
| 310 | 3 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets)` |  |
| 314 | 12 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets, double rate)` |  |
| 327 | 9 | `private double freightValue(Recipes.Prices prices, Projection fleet)` |  |
| 337 | 6 | `double haulageContribution()` |  |
| 344 | 4 | `double marketableCropsBefore()` |  |
| 349 | 5 | `double horseFeedBefore()` |  |
| 356 | 3 | **type** `record PowerChange(double gridCost, double steamCoal, double steamShare)` | The order's grid and steam cost change, with the share its new plant will run under. |
| 357 | 1 | `double cost(double coalPrice)` _(in FleetEconomics.PowerChange)_ |  |
| 360 | 24 | `PowerChange openingPower(FleetPlan.ProjectedCity ahead)` |  |
| 385 | 6 | `private static boolean hasSteam(BuildingsTemplate t, State state)` |  |
| 392 | 19 | **type** `private final class SteamTotals` |  |
| 396 | 14 | `void add(BuildingsTemplate t, State state)` _(in FleetEconomics.SteamTotals)_ |  |
| 412 | 4 | `double royalty()` |  |
| 417 | 5 | `double equipmentRoyalty(double rate, java.util.Set<String> charged)` |  |
| 423 | 4 | `double equipmentRoyaltyBefore(double rate)` |  |
| 429 | 25 | `private double sharedFormRoyalty(double rate, boolean change)` | Price incumbent fitted cohorts in the same absolute before and after states as the added crew. |

