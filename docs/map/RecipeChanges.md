# RecipeChanges.java - 712 lines · 56 methods · 1 constants · model

`ham/citybuildersim/RecipeChanges.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Composes independent discovery changes on the selected process recipe.
> 
> WHY (R2d): a second whole recipe erased the first piece's effect. Each undo
> is summed from an immutable anchor, in code order, and rounded only once.
> Recipe decisions are saved in the existing recipe ids after "~"; fitting
> counts are read on application, including after a construction site opens.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (51), [Recipes](Recipes.md) (40), [Recipe](Recipe.md) (36), [Game](Game.md) (34), [RecipeChange](RecipeChange.md) (23), [JobType](JobType.md) (23), [Good](Good.md) (15), [Equipment](Equipment.md) (15), [LicenceFees](LicenceFees.md) (12), [BuildingsStacks](BuildingsStacks.md) (9), [JobQualifications](JobQualifications.md) (7), [NewUnit](NewUnit.md) (5), [Sector](Sector.md) (4), [Freight](Freight.md) (3), [ResearchCatalog](ResearchCatalog.md) (2), [EquipmentFit](EquipmentFit.md) (2), [Agriculture](Agriculture.md) (2), [SpreadPlanner](SpreadPlanner.md) (2), [Research](Research.md) (1), [BuildAdvice](BuildAdvice.md) (1), [BuildingType](BuildingType.md) (1), [Refining](Refining.md) (1), [RefineryFlow](RefineryFlow.md) (1)

**Used by (17):** [BuildingDataCheck](BuildingDataCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [EquipmentFit](EquipmentFit.md), [FittingCheck](FittingCheck.md), [Freight](Freight.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewUnit](NewUnit.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [StackCrew](StackCrew.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `RecipeChanges.RAIL_COAL_TONNES_PER_DIESEL_LITRE` | `36.0 / 24000 * 28 / 7.5` | Coal tonnes replacing a modern litre of rail diesel: 36 MJ/L, 24 GJ/t, and the study's 28% / 7.5% efficiencies (research-1900 PE21, estimate). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 698 | **type** `public final class RecipeChanges` | Composes independent discovery changes on the selected process recipe. |
| 16 | 1 | `private RecipeChanges()` |  |
| 23 | 15 | `static String choose(BuildingsTemplate t, String base, int month, Research found, Recipes.Prices p)` | Saved recipe decisions only; equipment remains on the stack's own counts. |
| 40 | 18 | `static Recipe decode(BuildingsTemplate t, String id)` | Resolves a saved composite recipe id without reading a new month's prices. |
| 60 | 3 | `public static Recipe compose(BuildingsTemplate t, Recipe base, Map<String, Double> absent, String id)` | A fresh recipe with the stated fractions of each undo. |
| 65 | 5 | `public static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Map<String, Long> absent, String id)` | Mixes the unrounded process contributions given the actual missing counts, before dependencies limit their overlap. |
| 71 | 40 | `private static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent, String id)` |  |
| 113 | 12 | **type** `private record Crew(int[] jobs, long[] fleetJobs, double diplomaPosts)` | The rounded one-building figures and the whole-stack qualification count. |
| 114 | 10 | `long[] posts(long quantity, double diplomaShare)` _(in RecipeChanges.Crew)_ |  |
| 126 | 37 | `private static Crew crew(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent)` |  |
| 164 | 3 | `private static boolean has(String id, String code)` |  |
| 169 | 21 | **type** `private record Absences(long quantity, Map<String, ? extends Number> counts)` | Missing buildings are counted directly. |
| 170 | 4 | `double count(String code)` _(in RecipeChanges.Absences)_ |  |
| 175 | 4 | `double share(RecipeChange change)` _(in RecipeChanges.Absences)_ |  |
| 180 | 3 | `double affected(RecipeChange change, double share)` _(in RecipeChanges.Absences)_ |  |
| 184 | 5 | `Absences with(String code, long count)` _(in RecipeChanges.Absences)_ |  |
| 191 | 4 | `private static Recipe base(BuildingsTemplate t, String id)` |  |
| 197 | 22 | `static boolean apply(Game game, BuildingsTemplate t, BuildingsStacks stack, String[] picked)` | Applies the complete unrounded mix; false leaves an unchanged legacy template to its driver. |
| 221 | 4 | `public static double gainOf(Game game, BuildingsTemplate t, Equipment piece)` | Gross monthly contribution of one independent piece, before R2c's rent. |
| 227 | 10 | `static double gainOf(Game game, BuildingsTemplate t, RecipeChange entry)` | The actual process with this entry present minus the process without it. |
| 239 | 3 | `static double netGainForRefit(Game game, BuildingsTemplate t, Equipment piece)` | The next actual one-building refit, over the fleet's same rounded figures as payroll. |
| 244 | 3 | `static double grossGainForRefit(Game game, BuildingsTemplate t, Equipment piece)` | The same actual one-building counterfactual before patent rent (R1d). |
| 248 | 10 | `private static double gainForRefit(Game game, BuildingsTemplate t, Equipment piece, boolean net)` |  |
| 260 | 7 | `static double gainForStanding(Game game, BuildingsTemplate t, Equipment piece)` | The whole actual production fleet's benefit from the pieces it really has. |
| 269 | 3 | `static double gainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted)` | One proposed building, with exactly the chosen pieces, compared with the same set lacking this piece. |
| 273 | 3 | `static double netGainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted)` |  |
| 277 | 9 | `private static double gainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted, boolean net)` |  |
| 287 | 4 | `private static double netDifferenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without, long q...` |  |
| 292 | 5 | `private static double netDifferenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without, long q...` |  |
| 298 | 4 | `private static double differenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without, long quan...` |  |
| 303 | 4 | `private static double differenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without, long quan...` |  |
| 308 | 6 | `static Recipe recipeForNew(Game game, BuildingsTemplate t, java.util.Set<String> fitted)` |  |
| 316 | 10 | `static String[] newChoices(Game game, BuildingsTemplate t, Recipes.Prices prices)` | The recipes a new building of this template would run, the fitted part's and the unfitted part's (R2c-P, REV-R2c-P-1: the planners' licence prices the state they run in). |
| 333 | 4 | `static NewUnit newUnit(Game game, BuildingsTemplate t, java.util.Set<String> fitted)` | One new building's figures (QN1, NewUnit.of()): apply()'s own sum for a stack of one with exactly the pieces `fitted`, on the process newChoices() gives, the template untouched. |
| 339 | 5 | `static NewUnit siteUnit(Game game, BuildingsTemplate t, java.util.Set<String> without, String[] ids)` | One queued building with its saved equipment, on the processes of the projected operating stack. |
| 345 | 21 | `private static NewUnit unitWithEquipment(Game game, BuildingsTemplate t, java.util.Set<String> fitted, String[] ids, boolean pr...` |  |
| 367 | 5 | `static Map<String, Long> counts(BuildingsTemplate t, java.util.Set<String> fitted)` |  |
| 378 | 8 | `static double productionAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The nameplate production of a building with these unfitted counts and these running recipes, by apply()'s own sum (R2c-P; package-private for LicenceFees.billOf(), REV-R2c-P-1). |
| 392 | 5 | `static double electricityAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The draw of a building with these unfitted counts and these running recipes, in kW, by compose()'s own sum (R6e-rest; package-private for LicenceFees.entryGain(), whose public gain of a piece that saves power, E22's p... |
| 398 | 15 | `private static double valueAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, Recipes.Pr...` |  |
| 415 | 28 | `private static double horseCostAt(Game game, BuildingsTemplate target, Map<String, Long> counts, long quantity, Recipe recipe, ...` | Agriculture's actual form uses one land-weighted share on the whole sector's crops and rounded posts (R1d review). |
| 444 | 6 | `private static long missingHorses(BuildingsTemplate t, Map<String, Long> counts, long quantity)` |  |
| 451 | 9 | `private static Recipe recipeAt(BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, Absences absent)` |  |
| 462 | 21 | `static long[] crewAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The same crew as a running recipe, without composing its goods, draw or other figures. |
| 484 | 3 | `private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` |  |
| 488 | 14 | `private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, boole...` |  |
| 504 | 3 | `static double feesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | Every royalty on the same rounded physical state used to judge a fitting. |
| 508 | 41 | `private static double feesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, boolean pro...` |  |
| 551 | 3 | `public static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p)` | The benefit of removing this undo at the stated prices, without mutating a template. |
| 555 | 4 | `private static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, Absences absent, Recipe base)` |  |
| 561 | 10 | `private static double gain(BuildingsTemplate t, RecipeChange entry, Absences absent, java.util.function.Function<Absences, Reci...` | One counterfactual for choices, fitting, appraisal and captured rent, including every scoped dependent. |
| 572 | 7 | `private static double extraValue(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, double crackerFeed)` |  |
| 581 | 4 | `static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe, boolean standing, double rate, java.util.S...` | Imported rent on independent recipe changes actually used by this part of a stack. |
| 586 | 40 | `static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe, boolean standing, double rate, java.util.S...` |  |
| 628 | 9 | `private static double standingValue(BuildingsTemplate t, Sector owner, Recipe r, Recipes.Prices p, ham.citybuildersim.sectors.S...` | R2c's standing price roles: dispatched goods and consumables, fixed posts and utilities. |
| 643 | 29 | `public static void railService(Game game, ham.citybuildersim.sectors.Freight rail, double fuelEquivalent, double steamShare, bo...` | Capture PE21 where the private railway invoices its real service, before the common monthly strike. |
| 674 | 8 | `static Map<Integer, Double> serviceFeeMemo(Game game)` | The earlier rail invoice's saved cost survives the later goods-production capture. |
| 684 | 11 | `public static double railSteamShare(Game game)` | Capacity-weighted steam engines on the railway; default cities read no stacks. |
| 697 | 15 | `static void declareGoods(Game game, BuildingsTemplate t)` | Each possible old recipe's goods, for the owner's declaration and reload parity. |

