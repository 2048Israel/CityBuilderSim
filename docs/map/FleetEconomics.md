# FleetEconomics.java - 98 lines · 14 methods · 0 constants · model

`ham/citybuildersim/FleetEconomics.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> The economics of changing one template's fleet, at today's prices.

**Uses:** [RecipeChanges](RecipeChanges.md) (7), [Game](Game.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [Recipes](Recipes.md) (2), [LicenceFees](LicenceFees.md) (2), [BuildingsStacks](BuildingsStacks.md) (1), [StackCrew](StackCrew.md) (1)

**Used by (7):** [BuildCard](BuildCard.md), [BusinessInvestment](BusinessInvestment.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [LicenceFees](LicenceFees.md), [NewUnit](NewUnit.md), [RecipeChanges](RecipeChanges.md), [StackCrew](StackCrew.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `private final Game game` |  |
| 35 | `private final BuildingsTemplate template` |  |
| 36 | `private final State before, after` |  |
| 37 | `private final long[] beforeCrew` |  |
| 38 | `private long[] addedCrew` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 7 | 92 | **type** `final class FleetEconomics` | The economics of changing one template's fleet, at today's prices. |
| 9 | 20 | **type** `record State(long quantity, Map<String, Long> unfitted, String[] recipes)` | Equipment absences and the two recipes of an absolute fleet state. |
| 10 | 4 | `{ ... }` _(in FleetEconomics.State)_ |  |
| 15 | 1 | `long missing(String piece)` _(in FleetEconomics.State)_ |  |
| 17 | 5 | `State withMissing(String piece, long count)` _(in FleetEconomics.State)_ |  |
| 23 | 5 | `State withOpening(Map<String, Long> perBuilding, long count)` _(in FleetEconomics.State)_ |  |
| 30 | 3 | `static State installed(BuildingsStacks stack, String[] recipes)` |  |
| 40 | 3 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after)` |  |
| 44 | 7 | `FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew)` |  |
| 52 | 8 | `long[] crew()` |  |
| 61 | 4 | `static long[] crewAt(Game game, BuildingsTemplate template, State state)` |  |
| 66 | 3 | `double payroll(double[] wages)` |  |
| 70 | 7 | `static double payroll(long[] posts, double[] wages, double[] fill)` |  |
| 78 | 3 | `double gross(Recipes.Prices prices)` |  |
| 82 | 7 | `double gross(Recipes.Prices prices, State beforeAssets, State afterAssets)` |  |
| 90 | 3 | `double royalty()` |  |
| 94 | 4 | `double equipmentRoyalty(double rate, java.util.Set<String> charged)` |  |

