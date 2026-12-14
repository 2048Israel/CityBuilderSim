# StackCrew.java - 291 lines · 32 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [FleetEconomics](FleetEconomics.md) (36), [Game](Game.md) (19), [NewUnit](NewUnit.md) (18), [BuildingsTemplate](BuildingsTemplate.md) (17), [BuildingsStacks](BuildingsStacks.md) (15), [RecipeChanges](RecipeChanges.md) (14), [JobType](JobType.md) (5), [EquipmentFit](EquipmentFit.md) (2), [Equipment](Equipment.md) (2), [Fitout](Fitout.md) (1), [LicenceFees](LicenceFees.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (25):** [AdviceValueOracle](AdviceValueOracle.md), [AutoBuilder](AutoBuilder.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [NewUnitCheck](NewUnitCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [RecipeChanges](RecipeChanges.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 17 | `StackCrew.JOBS` | `JobType.values()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private final Game game` |  |
| 97 | `private final BuildingsTemplate template` |  |
| 98 | `private final long[] before` |  |
| 99 | `private final long committed` |  |
| 100 | `private final FleetEconomics.State fleet` |  |
| 101 | `private final Map<String, Long> offTheOrder` |  |
| 102 | `private final Map<BuildingsTemplate, FleetEconomics.State> surroundings` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 276 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 19 | 1 | `private StackCrew()` |  |
| 22 | 3 | `static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids)` | The standing and saved on-site equipment to which either opening alternative is added. |
| 26 | 12 | `static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids, b...` |  |
| 39 | 5 | `static Set<String> looseFit(Game game, BuildingsStacks stack)` |  |
| 45 | 6 | `static FleetEconomics.State remaining(Game game, BuildingsTemplate t, String[] ids)` |  |
| 53 | 5 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 60 | 3 | `static List<Opening> openingAlternatives(Game game, NewUnit unit)` | Every fit the opening decision could select. |
| 64 | 17 | `static List<NewUnit> openingUnits(Game game, NewUnit unit)` |  |
| 82 | 11 | `static RecipeChanges.CrewRange[] openingRange(List<Opening> choices, long lo, long hi)` |  |
| 95 | 69 | **type** `static final class Opening` | Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. |
| 104 | 3 | `Opening(Game game, NewUnit unit)` _(in StackCrew.Opening)_ |  |
| 109 | 22 | `Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes)` _(in StackCrew.Opening)_ | Also used by equipment-only templates, whose new units keep the template's operating figures. |
| 132 | 1 | `long room()` _(in StackCrew.Opening)_ |  |
| 134 | 5 | `long[] at(long count)` _(in StackCrew.Opening)_ |  |
| 140 | 3 | `FleetEconomics economics(long count)` _(in StackCrew.Opening)_ |  |
| 144 | 3 | `double equipmentRoyaltyBefore(double rate)` _(in StackCrew.Opening)_ |  |
| 148 | 14 | `RecipeChanges.CrewRange[] range(long lo, long hi)` _(in StackCrew.Opening)_ |  |
| 165 | 5 | `private static long[] installedCrew(BuildingsStacks stack)` |  |
| 172 | 8 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 182 | 11 | `static FleetEconomics siteEconomics(Game game, BuildingsStacks stack, NewUnit loose, String[] ids)` | The standing fleet and the same fleet after the frozen lots on its site open. |
| 195 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 201 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 208 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 214 | 6 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 221 | 13 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 235 | 12 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 248 | 8 | `private static FleetEconomics.State stateFor(BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, Set<String> loose, long ...` |  |
| 257 | 4 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing, long remainin...` |  |
| 262 | 7 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing, long remainin...` |  |
| 270 | 5 | `static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts)` |  |
| 276 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 281 | 5 | `static long[] linear(BuildingsTemplate t, long count)` |  |
| 287 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

