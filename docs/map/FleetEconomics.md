# FleetEconomics.java - 394 lines · 45 methods · 0 constants · model

`ham/citybuildersim/FleetEconomics.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The economics of changing one template's fleet, at today's prices.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (33), [Sectors](Sectors.md) (15), [Game](Game.md) (13), [Haulage](Haulage.md) (10), [JobType](JobType.md) (9), [Agriculture](Agriculture.md) (9), [Good](Good.md) (8), [RecipeChanges](RecipeChanges.md) (7), [LicenceFees](LicenceFees.md) (6), [Recipes](Recipes.md) (5), [StackCrew](StackCrew.md) (3), [BuildingManager](BuildingManager.md) (3), [EquipmentForms](EquipmentForms.md) (3), [BuildingsStacks](BuildingsStacks.md) (2), [Equipment](Equipment.md) (2), [FleetPlan](FleetPlan.md) (1)

**Used by (13):** [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildingManager](BuildingManager.md), [BusinessInvestment](BusinessInvestment.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FleetPlan](FleetPlan.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [LicenceFees](LicenceFees.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [RecipeChanges](RecipeChanges.md), [StackCrew](StackCrew.md)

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
| 228 | `private final Game game` |  |
| 229 | `private final String sector` |  |
| 230 | `private final EquipmentForms.Weights forms` |  |
| 231 | `private final long[] crew` |  |
| 232 | `private long ownedDiploma` |  |
| 233 | `private double crops, room` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 384 | **type** `final class FleetEconomics` | The economics of changing one template's fleet, at today's prices. |
| 13 | 20 | **type** `record State(long quantity, Map<String, Long> unfitted, String[] recipes)` | Equipment absences and the two recipes of an absolute fleet state. |
| 14 | 4 | `{ ... }` _(in FleetEconomics.State)_ |  |
| 19 | 1 | `long missing(String piece)` _(in FleetEconomics.State)_ |  |
| 21 | 5 | `State withMissing(String piece, long count)` _(in FleetEconomics.State)_ |  |
| 27 | 5 | `State withOpening(Map<String, Long> perBuilding, long count)` _(in FleetEconomics.State)_ |  |
| 34 | 3 | `static State installed(BuildingsStacks stack, String[] recipes)` |  |
| 48 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after)` |  |
| 52 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew)` |  |
| 56 | 4 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew, Map<BuildingsTemplate, Stat...` |  |
| 61 | 12 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew, Map<BuildingsTemplate, Stat...` |  |
| 74 | 1 | `State before()` |  |
| 75 | 1 | `State after()` |  |
| 76 | 1 | `double beforeTrucks()` |  |
| 77 | 1 | `double afterTrucks()` |  |
| 78 | 1 | `Map<BuildingsTemplate, State> beforeFleets()` |  |
| 79 | 1 | `Map<BuildingsTemplate, State> afterFleets()` |  |
| 81 | 5 | `private Map<BuildingsTemplate, State> fleetsWith(State here)` |  |
| 87 | 7 | `static double openingTrucks(BuildingsTemplate template, Map<String, Long> without, long count)` |  |
| 95 | 10 | `long[] crew()` |  |
| 106 | 3 | `static boolean hasSectorForms(BuildingsTemplate t)` |  |
| 110 | 3 | `static boolean hasSectorForms(String sector)` |  |
| 114 | 7 | `static boolean changesSectorForm(Equipment piece)` |  |
| 123 | 3 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites)` | Other physical fleets remain the same through a refit, or move to their saved sites before a new order. |
| 127 | 13 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites, boolean ...` |  |
| 141 | 3 | `static boolean covers(BuildingsTemplate t, String sector)` |  |
| 145 | 12 | `private void projectSector()` |  |
| 158 | 9 | `static long[] sectorChange(Game game, String sector, Map<BuildingsTemplate, State> before, Map<BuildingsTemplate, State> after)` |  |
| 169 | 50 | `static CrewRange[] sectorRange(Game game, BuildingsTemplate t, Map<BuildingsTemplate, State> otherFleets, State before, State f...` | Conservative grade bounds for the whole sector, including signed layoffs at partial hiring. |
| 220 | 3 | `private static CrewRange between(double a, double b)` |  |
| 224 | 2 | **type** `private record Projection(long[] posts, double horseShare, double operated, double machines, double drivers...` |  |
| 227 | 48 | **type** `private static final class SectorTotals` |  |
| 235 | 5 | `SectorTotals(Game game, String sector, Map<BuildingsTemplate, State> fleets)` _(in FleetEconomics.SectorTotals)_ |  |
| 241 | 13 | `void add(BuildingsTemplate t, State fleet)` _(in FleetEconomics.SectorTotals)_ |  |
| 255 | 19 | `Projection project(SectorTotals before, double trucks)` _(in FleetEconomics.SectorTotals)_ |  |
| 276 | 4 | `private static double outputAt(Game game, BuildingsTemplate t, State state, Good good)` |  |
| 281 | 8 | `double marketable(Good good)` |  |
| 290 | 4 | `static long[] crewAt(Game game, BuildingsTemplate template, State state)` |  |
| 295 | 3 | `double payroll(double[] wages)` |  |
| 299 | 7 | `static double payroll(long[] posts, double[] wages, double[] fill)` |  |
| 307 | 3 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets)` |  |
| 311 | 12 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets, double rate)` |  |
| 324 | 9 | `private double freightValue(Recipes.Prices prices, Projection fleet)` |  |
| 334 | 6 | `double haulageContribution()` |  |
| 341 | 4 | `double marketableCropsBefore()` |  |
| 346 | 5 | `double horseFeedBefore()` |  |
| 352 | 4 | `double royalty()` |  |
| 357 | 5 | `double equipmentRoyalty(double rate, java.util.Set<String> charged)` |  |
| 363 | 4 | `double equipmentRoyaltyBefore(double rate)` |  |
| 369 | 25 | `private double sharedFormRoyalty(double rate, boolean change)` | Price incumbent fitted cohorts in the same absolute before and after states as the added crew. |

