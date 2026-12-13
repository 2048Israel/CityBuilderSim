# StackCrew.java - 137 lines · 15 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [NewUnit](NewUnit.md) (12), [Game](Game.md) (10), [BuildingsTemplate](BuildingsTemplate.md) (10), [BuildingsStacks](BuildingsStacks.md) (9), [JobType](JobType.md) (4), [RecipeChanges](RecipeChanges.md) (2), [Equipment](Equipment.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (17):** [AdviceValueOracle](AdviceValueOracle.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CityNeeds](CityNeeds.md), [Game](Game.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [NewUnitCheck](NewUnitCheck.md), [Sector](Sector.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 14 | `StackCrew.JOBS` | `JobType.values()` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 125 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 16 | 1 | `private StackCrew()` |  |
| 19 | 8 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 29 | 16 | `static LongFunction<long[]> openingProjection(Game game, NewUnit unit)` | A sequence of fresh quotes against the same standing and committed fleet. |
| 47 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 56 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 62 | 5 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 69 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 75 | 5 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 81 | 5 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 87 | 20 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 108 | 7 | `private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, NewUnit unit, long standing, long remaining, long onS...` |  |
| 116 | 5 | `static void countAbsences(NewUnit unit, long count, Map<String, Long> counts)` |  |
| 122 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 127 | 5 | `private static long[] linear(BuildingsTemplate t, long count)` |  |
| 133 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

