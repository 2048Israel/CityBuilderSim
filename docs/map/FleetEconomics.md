# FleetEconomics.java - 314 lines · 32 methods · 0 constants · model

`ham/citybuildersim/FleetEconomics.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The economics of changing one template's fleet, at today's prices.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (23), [Game](Game.md) (12), [Sectors](Sectors.md) (10), [Haulage](Haulage.md) (10), [JobType](JobType.md) (9), [Agriculture](Agriculture.md) (9), [Good](Good.md) (8), [RecipeChanges](RecipeChanges.md) (7), [Recipes](Recipes.md) (5), [StackCrew](StackCrew.md) (3), [BuildingManager](BuildingManager.md) (3), [EquipmentForms](EquipmentForms.md) (3), [BuildingsStacks](BuildingsStacks.md) (2), [LicenceFees](LicenceFees.md) (2), [Equipment](Equipment.md) (1)

**Used by (10):** [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BusinessInvestment](BusinessInvestment.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [LicenceFees](LicenceFees.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [RecipeChanges](RecipeChanges.md), [StackCrew](StackCrew.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game game` |  |
| 39 | `private final BuildingsTemplate template` |  |
| 40 | `private final State before, after` |  |
| 41 | `private final long[] beforeCrew` |  |
| 42 | `private final Map<BuildingsTemplate, State> surroundings` |  |
| 43 | `private long[] addedCrew` |  |
| 44 | `private Projection oldSector, newSector` |  |
| 193 | `private final Game game` |  |
| 194 | `private final String sector` |  |
| 195 | `private final EquipmentForms.Weights forms` |  |
| 196 | `private final long[] crew` |  |
| 197 | `private long ownedDiploma` |  |
| 198 | `private double crops, room` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 304 | **type** `final class FleetEconomics` | The economics of changing one template's fleet, at today's prices. |
| 13 | 20 | **type** `record State(long quantity, Map<String, Long> unfitted, String[] recipes)` | Equipment absences and the two recipes of an absolute fleet state. |
| 14 | 4 | `{ ... }` _(in FleetEconomics.State)_ |  |
| 19 | 1 | `long missing(String piece)` _(in FleetEconomics.State)_ |  |
| 21 | 5 | `State withMissing(String piece, long count)` _(in FleetEconomics.State)_ |  |
| 27 | 5 | `State withOpening(Map<String, Long> perBuilding, long count)` _(in FleetEconomics.State)_ |  |
| 34 | 3 | `static State installed(BuildingsStacks stack, String[] recipes)` |  |
| 46 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after)` |  |
| 50 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew)` |  |
| 54 | 9 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew, Map<BuildingsTemplate, Stat...` |  |
| 64 | 10 | `long[] crew()` |  |
| 75 | 3 | `static boolean hasSectorForms(BuildingsTemplate t)` |  |
| 79 | 3 | `static boolean hasSectorForms(String sector)` |  |
| 83 | 7 | `static boolean changesSectorForm(Equipment piece)` |  |
| 92 | 3 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites)` | Other physical fleets remain the same through a refit, or move to their saved sites before a new order. |
| 96 | 13 | `static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites, boolean ...` |  |
| 110 | 3 | `static boolean covers(BuildingsTemplate t, String sector)` |  |
| 114 | 11 | `private void projectSector()` |  |
| 126 | 8 | `static long[] sectorChange(Game game, String sector, Map<BuildingsTemplate, State> before, Map<BuildingsTemplate, State> after)` |  |
| 136 | 48 | `static CrewRange[] sectorRange(Game game, BuildingsTemplate t, Map<BuildingsTemplate, State> otherFleets, State before, State f...` | Conservative grade bounds for the whole sector, including signed layoffs at partial hiring. |
| 185 | 3 | `private static CrewRange between(double a, double b)` |  |
| 189 | 2 | **type** `private record Projection(long[] posts, double horseShare, double operated, double machines, double drivers...` |  |
| 192 | 48 | **type** `private static final class SectorTotals` |  |
| 200 | 5 | `SectorTotals(Game game, String sector, Map<BuildingsTemplate, State> fleets)` _(in FleetEconomics.SectorTotals)_ |  |
| 206 | 13 | `void add(BuildingsTemplate t, State fleet)` _(in FleetEconomics.SectorTotals)_ |  |
| 220 | 19 | `Projection project(SectorTotals before)` _(in FleetEconomics.SectorTotals)_ |  |
| 241 | 4 | `private static double outputAt(Game game, BuildingsTemplate t, State state, Good good)` |  |
| 246 | 8 | `double marketable(Good good)` |  |
| 255 | 4 | `static long[] crewAt(Game game, BuildingsTemplate template, State state)` |  |
| 260 | 3 | `double payroll(double[] wages)` |  |
| 264 | 7 | `static double payroll(long[] posts, double[] wages, double[] fill)` |  |
| 272 | 3 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets)` |  |
| 276 | 12 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets, double rate)` |  |
| 289 | 9 | `private double freightValue(Recipes.Prices prices, Projection fleet)` |  |
| 299 | 6 | `double haulageContribution()` |  |
| 306 | 3 | `double royalty()` |  |
| 310 | 4 | `double equipmentRoyalty(double rate, java.util.Set<String> charged)` |  |

