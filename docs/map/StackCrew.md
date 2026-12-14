# StackCrew.java - 207 lines · 24 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [FleetEconomics](FleetEconomics.md) (15), [Game](Game.md) (14), [BuildingsTemplate](BuildingsTemplate.md) (13), [BuildingsStacks](BuildingsStacks.md) (11), [NewUnit](NewUnit.md) (11), [RecipeChanges](RecipeChanges.md) (11), [JobType](JobType.md) (5), [LicenceFees](LicenceFees.md) (1), [Equipment](Equipment.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (23):** [AdviceValueOracle](AdviceValueOracle.md), [AutoBuilder](AutoBuilder.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [FleetEconomics](FleetEconomics.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [NewUnitCheck](NewUnitCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [RecipeChanges](RecipeChanges.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 14 | `StackCrew.JOBS` | `JobType.values()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private final Game game` |  |
| 39 | `private final BuildingsTemplate template` |  |
| 40 | `private final long[] before` |  |
| 41 | `private final long committed` |  |
| 42 | `private final FleetEconomics.State fleet` |  |
| 43 | `private final Map<String, Long> offTheOrder` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 195 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 16 | 1 | `private StackCrew()` |  |
| 19 | 9 | `static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids)` | The standing and saved on-site equipment to which either opening alternative is added. |
| 30 | 5 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 37 | 63 | **type** `static final class Opening` | Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. |
| 45 | 3 | `Opening(Game game, NewUnit unit)` _(in StackCrew.Opening)_ |  |
| 50 | 19 | `Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes)` _(in StackCrew.Opening)_ | Also used by equipment-only templates, whose new units keep the template's operating figures. |
| 70 | 1 | `long room()` _(in StackCrew.Opening)_ |  |
| 72 | 5 | `long[] at(long count)` _(in StackCrew.Opening)_ |  |
| 78 | 3 | `FleetEconomics economics(long count)` _(in StackCrew.Opening)_ |  |
| 82 | 3 | `double equipmentRoyaltyBefore(double rate)` _(in StackCrew.Opening)_ |  |
| 86 | 12 | `RecipeChanges.CrewRange[] range(long lo, long hi)` _(in StackCrew.Opening)_ |  |
| 101 | 5 | `private static long[] installedCrew(BuildingsStacks stack)` |  |
| 108 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 117 | 11 | `static FleetEconomics siteEconomics(Game game, BuildingsStacks stack, NewUnit loose, String[] ids)` | The standing fleet and the same fleet after the frozen lots on its site open. |
| 130 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 136 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 143 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 149 | 5 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 155 | 5 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 161 | 16 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 178 | 7 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing, long remainin...` |  |
| 186 | 5 | `static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts)` |  |
| 192 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 197 | 5 | `static long[] linear(BuildingsTemplate t, long count)` |  |
| 203 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

