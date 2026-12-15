# StackCrew.java - 332 lines · 38 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [FleetEconomics](FleetEconomics.md) (46), [Game](Game.md) (26), [BuildingsTemplate](BuildingsTemplate.md) (20), [NewUnit](NewUnit.md) (17), [RecipeChanges](RecipeChanges.md) (17), [BuildingsStacks](BuildingsStacks.md) (16), [JobType](JobType.md) (5), [FleetPlan](FleetPlan.md) (4), [EquipmentFit](EquipmentFit.md) (2), [Equipment](Equipment.md) (2), [Fitout](Fitout.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (26):** [AdviceValueOracle](AdviceValueOracle.md), [AutoBuilder](AutoBuilder.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FleetPlan](FleetPlan.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [NewUnitCheck](NewUnitCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [RecipeChanges](RecipeChanges.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `StackCrew.JOBS` | `JobType.values()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 108 | `private final Game game` |  |
| 109 | `private final BuildingsTemplate template` |  |
| 110 | `private final long[] before` |  |
| 111 | `private final long committed` |  |
| 112 | `private final FleetEconomics.State fleet` |  |
| 113 | `private final Map<String, Long> offTheOrder` |  |
| 114 | `private final Map<BuildingsTemplate, FleetEconomics.State> surroundings` |  |
| 115 | `private final double trucksAhead` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 317 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 19 | 1 | `private StackCrew()` |  |
| 22 | 3 | `static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids)` | The standing and saved on-site equipment to which either opening alternative is added. |
| 26 | 12 | `static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids, b...` |  |
| 39 | 6 | `static Set<String> looseFit(Game game, BuildingsStacks stack)` |  |
| 46 | 3 | `static FleetEconomics.State remaining(Game game, BuildingsTemplate t, String[] ids)` |  |
| 51 | 5 | `static FleetEconomics.State committed(Game game, BuildingsStacks stack, boolean includeSite, String[] ids)` | Everything already paid for, with an optional site left for the staffing request itself. |
| 57 | 6 | `static FleetEconomics.State committedStanding(Game game, BuildingsTemplate t, long completing, String[] ids)` |  |
| 65 | 5 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 72 | 3 | `static List<Opening> openingAlternatives(Game game, NewUnit unit)` | Every fit the opening decision could select. |
| 76 | 17 | `static List<NewUnit> openingUnits(Game game, NewUnit unit)` |  |
| 94 | 11 | `static RecipeChanges.CrewRange[] openingRange(List<Opening> choices, long lo, long hi)` |  |
| 107 | 93 | **type** `static final class Opening` | Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. |
| 117 | 3 | `Opening(Game game, NewUnit unit)` _(in StackCrew.Opening)_ |  |
| 121 | 3 | `Opening(Game game, NewUnit unit, FleetPlan.ProjectedCity ahead)` _(in StackCrew.Opening)_ |  |
| 126 | 3 | `Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes)` _(in StackCrew.Opening)_ | Also used by equipment-only templates, whose new units keep the template's operating figures. |
| 130 | 25 | `private Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes, FleetPlan.ProjectedCity ahead)` _(in StackCrew.Opening)_ |  |
| 156 | 1 | `long room()` _(in StackCrew.Opening)_ |  |
| 158 | 5 | `long[] at(long count)` _(in StackCrew.Opening)_ |  |
| 164 | 3 | `FleetEconomics economics(long count)` _(in StackCrew.Opening)_ |  |
| 168 | 5 | `FleetEconomics economics(long count, double deliveredTrucks)` _(in StackCrew.Opening)_ |  |
| 174 | 3 | `double equipmentRoyaltyBefore(double rate)` _(in StackCrew.Opening)_ |  |
| 178 | 3 | `RecipeChanges.CrewRange[] range(long lo, long hi)` _(in StackCrew.Opening)_ |  |
| 182 | 16 | `RecipeChanges.CrewRange[] range(long lo, long hi, boolean delivery)` _(in StackCrew.Opening)_ |  |
| 201 | 5 | `private static long[] installedCrew(BuildingsStacks stack)` |  |
| 208 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 217 | 11 | `static FleetEconomics siteEconomics(Game game, BuildingsStacks stack, NewUnit loose, String[] ids)` | The standing fleet and the same fleet after the frozen lots on its site open. |
| 230 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 236 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 243 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 249 | 6 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 256 | 17 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 274 | 12 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 287 | 8 | `private static FleetEconomics.State stateFor(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, Set<String> l...` |  |
| 296 | 4 | `private static Map<String, Long> equipmentAbsences(Game game, BuildingsStacks stack, Set<String> looseFitted, long standing, lo...` |  |
| 301 | 9 | `private static Map<String, Long> equipmentAbsences(Game game, BuildingsStacks stack, Set<String> looseFitted, long standing, lo...` |  |
| 311 | 5 | `static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts)` |  |
| 317 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 322 | 5 | `static long[] linear(BuildingsTemplate t, long count)` |  |
| 328 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

