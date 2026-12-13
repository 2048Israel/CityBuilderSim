# StackCrew.java - 201 lines · 22 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [Game](Game.md) (13), [BuildingsTemplate](BuildingsTemplate.md) (12), [NewUnit](NewUnit.md) (12), [RecipeChanges](RecipeChanges.md) (11), [BuildingsStacks](BuildingsStacks.md) (10), [JobType](JobType.md) (5), [Equipment](Equipment.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (18):** [AdviceValueOracle](AdviceValueOracle.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [NewUnitCheck](NewUnitCheck.md), [RecipeChanges](RecipeChanges.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `StackCrew.JOBS` | `JobType.values()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private final Game game` |  |
| 55 | `private final NewUnit unit` |  |
| 56 | `private final BuildingsTemplate template` |  |
| 57 | `private final long[] before` |  |
| 58 | `private final long committed` |  |
| 59 | `private final Map<String, Long> unfitted` |  |
| 60 | `private final String[] ids` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 188 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 17 | 1 | `private StackCrew()` |  |
| 20 | 7 | **type** `record Committed(long quantity, Map<String, Long> unfitted)` | The standing and saved on-site equipment to which either opening alternative is added. |
| 21 | 5 | `Map<String, Long> afterOpening(Map<String, Long> perBuilding, long count)` _(in StackCrew.Committed)_ |  |
| 28 | 8 | `static Committed committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing)` |  |
| 38 | 8 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 48 | 3 | `static LongFunction<long[]> openingProjection(Game game, NewUnit unit)` | A sequence of fresh quotes against the same standing and committed fleet. |
| 53 | 56 | **type** `static final class Opening` | Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. |
| 62 | 19 | `Opening(Game game, NewUnit unit)` _(in StackCrew.Opening)_ |  |
| 82 | 1 | `long room()` _(in StackCrew.Opening)_ |  |
| 84 | 5 | `long[] at(long count)` _(in StackCrew.Opening)_ |  |
| 90 | 12 | `RecipeChanges.CrewRange[] range(long lo, long hi)` _(in StackCrew.Opening)_ |  |
| 103 | 5 | `private Map<String, Long> with(long count)` _(in StackCrew.Opening)_ |  |
| 111 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 120 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 126 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 133 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 139 | 5 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 145 | 5 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 151 | 20 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 172 | 7 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing, long remainin...` |  |
| 180 | 5 | `static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts)` |  |
| 186 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 191 | 5 | `private static long[] linear(BuildingsTemplate t, long count)` |  |
| 197 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

