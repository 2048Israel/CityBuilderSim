# StackCrew.java - 195 lines · 21 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [Game](Game.md) (12), [BuildingsTemplate](BuildingsTemplate.md) (12), [NewUnit](NewUnit.md) (11), [RecipeChanges](RecipeChanges.md) (11), [BuildingsStacks](BuildingsStacks.md) (10), [JobType](JobType.md) (5), [Equipment](Equipment.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (19):** [AdviceValueOracle](AdviceValueOracle.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [NewUnitCheck](NewUnitCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [RecipeChanges](RecipeChanges.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 14 | `StackCrew.JOBS` | `JobType.values()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `private final Game game` |  |
| 49 | `private final NewUnit unit` |  |
| 50 | `private final BuildingsTemplate template` |  |
| 51 | `private final long[] before` |  |
| 52 | `private final long committed` |  |
| 53 | `private final Map<String, Long> unfitted` |  |
| 54 | `private final String[] ids` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 183 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 16 | 1 | `private StackCrew()` |  |
| 19 | 7 | **type** `record Committed(long quantity, Map<String, Long> unfitted)` | The standing and saved on-site equipment to which either opening alternative is added. |
| 20 | 5 | `Map<String, Long> afterOpening(Map<String, Long> perBuilding, long count)` _(in StackCrew.Committed)_ |  |
| 27 | 8 | `static Committed committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing)` |  |
| 37 | 8 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 47 | 56 | **type** `static final class Opening` | Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. |
| 56 | 19 | `Opening(Game game, NewUnit unit)` _(in StackCrew.Opening)_ |  |
| 76 | 1 | `long room()` _(in StackCrew.Opening)_ |  |
| 78 | 5 | `long[] at(long count)` _(in StackCrew.Opening)_ |  |
| 84 | 12 | `RecipeChanges.CrewRange[] range(long lo, long hi)` _(in StackCrew.Opening)_ |  |
| 97 | 5 | `private Map<String, Long> with(long count)` _(in StackCrew.Opening)_ |  |
| 105 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 114 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 120 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 127 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 133 | 5 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 139 | 5 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 145 | 20 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 166 | 7 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing, long remainin...` |  |
| 174 | 5 | `static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts)` |  |
| 180 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 185 | 5 | `private static long[] linear(BuildingsTemplate t, long count)` |  |
| 191 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

