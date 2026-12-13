# StackCrew.java - 112 lines · 13 methods · 1 constants · model

`ham/citybuildersim/StackCrew.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The whole crew of a projected stack and the signed change between two states.
> 
> WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
> fractional qualification requirement on the other side of a whole post.

**Uses:** [NewUnit](NewUnit.md) (10), [Game](Game.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (9), [BuildingsStacks](BuildingsStacks.md) (7), [JobType](JobType.md) (4), [RecipeChanges](RecipeChanges.md) (1), [Equipment](Equipment.md) (1), [ConstructionControl](ConstructionControl.md) (1)

**Used by (8):** [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [Game](Game.md), [Sector](Sector.md), [WorksValue](WorksValue.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 13 | `StackCrew.JOBS` | `JobType.values()` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 101 | **type** `final class StackCrew` | The whole crew of a projected stack and the signed change between two states. |
| 15 | 1 | `private StackCrew()` |  |
| 18 | 7 | `static long[] opening(Game game, NewUnit unit, long count)` | A fresh order after the committed site opens. |
| 27 | 7 | `static long[] onSite(Game game, BuildingsStacks stack)` | The site's opening crew by itself, after closures already ordered. |
| 36 | 4 | `static long[] withOwnSites(Game game, NewUnit unit, long count)` | A gate that asks for units on this site and any new units after them. |
| 42 | 4 | `static long[] staged(Game game, NewUnit unit, long before, long after)` | Open a prefix of the queue, then any new units in the plan, or close units with a negative count. |
| 48 | 4 | `static long[] standing(Game game, BuildingsTemplate t, long count)` | Raw crew of standing units after committed closures and an additional signed change. |
| 54 | 5 | `static long[] standingChange(Game game, BuildingsTemplate t, long count)` | Difference from the standing crew after committed closures. |
| 60 | 7 | `private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after)` |  |
| 68 | 22 | `private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long count, long pending)` |  |
| 91 | 5 | `static void countAbsences(NewUnit unit, long count, Map<String, Long> counts)` |  |
| 97 | 4 | `private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack)` |  |
| 102 | 5 | `private static long[] linear(BuildingsTemplate t, long count)` |  |
| 108 | 4 | `private static long[] subtract(long[] after, long[] before)` |  |

