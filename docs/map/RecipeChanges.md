# RecipeChanges.java - 833 lines · 67 methods · 1 constants · model

`ham/citybuildersim/RecipeChanges.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Composes independent discovery changes on the selected process recipe.
> 
> WHY (R2d): a second whole recipe erased the first piece's effect. Each undo
> is summed from an immutable anchor, in code order, and rounded only once.
> Recipe decisions are saved in the existing recipe ids after "~"; fitting
> counts are read on application, including after a construction site opens.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (56), [Recipes](Recipes.md) (40), [Recipe](Recipe.md) (40), [Game](Game.md) (35), [FleetEconomics](FleetEconomics.md) (32), [RecipeChange](RecipeChange.md) (24), [JobType](JobType.md) (23), [Equipment](Equipment.md) (18), [LicenceFees](LicenceFees.md) (14), [Good](Good.md) (14), [JobQualifications](JobQualifications.md) (11), [BuildingsStacks](BuildingsStacks.md) (8), [NewUnit](NewUnit.md) (8), [FleetPlan](FleetPlan.md) (7), [Sector](Sector.md) (5), [StackCrew](StackCrew.md) (3), [EquipmentFit](EquipmentFit.md) (3), [Freight](Freight.md) (3), [ResearchCatalog](ResearchCatalog.md) (2), [SpreadPlanner](SpreadPlanner.md) (2), [Research](Research.md) (1), [ProcessingSector](ProcessingSector.md) (1), [BuildAdvice](BuildAdvice.md) (1), [BuildingType](BuildingType.md) (1), [Refining](Refining.md) (1), [RefineryFlow](RefineryFlow.md) (1)

**Used by (23):** [BuildingDataCheck](BuildingDataCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [EquipmentFit](EquipmentFit.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FleetPlan](FleetPlan.md), [Freight](Freight.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewUnit](NewUnit.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [Sector](Sector.md), [StackCrew](StackCrew.md), [StandingThroughputCheck](StandingThroughputCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 22 | `RecipeChanges.RAIL_COAL_TONNES_PER_DIESEL_LITRE` | `36.0 / 24000 * 28 / 7.5` | Coal tonnes replacing a modern litre of rail diesel: 36 MJ/L, 24 GJ/t, and the study's 28% / 7.5% efficiencies (research-1900 PE21, estimate). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 817 | **type** `public final class RecipeChanges` | Composes independent discovery changes on the selected process recipe. |
| 18 | 1 | `private RecipeChanges()` |  |
| 25 | 15 | `static String choose(BuildingsTemplate t, String base, int month, Research found, Recipes.Prices p)` | Saved recipe decisions only; equipment remains on the stack's own counts. |
| 42 | 18 | `static Recipe decode(BuildingsTemplate t, String id)` | Resolves a saved composite recipe id without reading a new month's prices. |
| 62 | 3 | `public static Recipe compose(BuildingsTemplate t, Recipe base, Map<String, Double> absent, String id)` | A fresh recipe with the stated fractions of each undo. |
| 67 | 5 | `public static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Map<String, Long> absent, String id)` | Mixes the unrounded process contributions given the actual missing counts, before dependencies limit their overlap. |
| 73 | 40 | `private static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent, String id)` |  |
| 115 | 12 | **type** `private record Crew(int[] jobs, long[] fleetJobs, double diplomaPosts)` | The rounded one-building figures and the whole-stack qualification count. |
| 116 | 10 | `long[] posts(long quantity, double diplomaShare)` _(in RecipeChanges.Crew)_ |  |
| 128 | 37 | `private static Crew crew(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent)` |  |
| 167 | 25 | **type** `record CrewRange(double low, double high)` | Outward-rounded intervals in the same operations as the fleet's crew calculation. |
| 168 | 1 | `static CrewRange point(double value)` _(in RecipeChanges.CrewRange)_ |  |
| 170 | 3 | `CrewRange plus(CrewRange other)` _(in RecipeChanges.CrewRange)_ |  |
| 174 | 3 | `CrewRange minus(CrewRange other)` _(in RecipeChanges.CrewRange)_ |  |
| 178 | 1 | `CrewRange times(double factor)` _(in RecipeChanges.CrewRange)_ |  |
| 180 | 5 | `CrewRange times(CrewRange other)` _(in RecipeChanges.CrewRange)_ |  |
| 186 | 3 | `CrewRange over(CrewRange positive)` _(in RecipeChanges.CrewRange)_ |  |
| 190 | 1 | `CrewRange rounded()` _(in RecipeChanges.CrewRange)_ |  |
| 194 | 56 | `static CrewRange[] crewRange(Game game, BuildingsTemplate t, Map<String, Long> first, Map<String, Long> last, long lo, long hi,...` | Bounds on each job over a sequence of openings against fixed saved equipment counts. |
| 251 | 6 | `private static CrewRange fractions(Absences first, Absences last, String code)` |  |
| 258 | 3 | `private static boolean has(String id, String code)` |  |
| 263 | 21 | **type** `private record Absences(long quantity, Map<String, ? extends Number> counts)` | Missing buildings are counted directly. |
| 264 | 4 | `double count(String code)` _(in RecipeChanges.Absences)_ |  |
| 269 | 4 | `double share(RecipeChange change)` _(in RecipeChanges.Absences)_ |  |
| 274 | 3 | `double affected(RecipeChange change, double share)` _(in RecipeChanges.Absences)_ |  |
| 278 | 5 | `Absences with(String code, long count)` _(in RecipeChanges.Absences)_ |  |
| 285 | 4 | `private static Recipe base(BuildingsTemplate t, String id)` |  |
| 291 | 22 | `static boolean apply(Game game, BuildingsTemplate t, BuildingsStacks stack, String[] picked)` | Applies the complete unrounded mix; false leaves an unchanged legacy template to its driver. |
| 315 | 4 | `public static double gainOf(Game game, BuildingsTemplate t, Equipment piece)` | Gross monthly contribution of one independent piece, before R2c's rent. |
| 321 | 10 | `static double gainOf(Game game, BuildingsTemplate t, RecipeChange entry)` | The actual process with this entry present minus the process without it. |
| 333 | 3 | `static double netGainForRefit(Game game, BuildingsTemplate t, Equipment piece)` | The next actual one-building refit, over the fleet's same rounded figures as payroll. |
| 337 | 3 | `static double netGainForRefit(Game game, BuildingsTemplate t, Equipment piece, FleetPlan plan)` |  |
| 342 | 3 | `static double grossGainForRefit(Game game, BuildingsTemplate t, Equipment piece)` | The same actual one-building counterfactual before patent rent (R1d). |
| 346 | 11 | `private static double gainForRefit(Game game, BuildingsTemplate t, Equipment piece, boolean net, FleetPlan plan)` |  |
| 359 | 5 | `static double gainForStanding(Game game, BuildingsTemplate t, Equipment piece)` | The whole actual production fleet's benefit from the pieces it really has. |
| 366 | 3 | `static double fleetGain(Game game, BuildingsTemplate t, Equipment piece, FleetEconomics.State with, Recipes.Prices prices)` | The benefit on which the whole fitted cohort's patent is struck. |
| 370 | 7 | `static double fleetGain(Game game, BuildingsTemplate t, Equipment piece, FleetEconomics.State with, Recipes.Prices prices, Map<...` |  |
| 379 | 10 | `private static double fittingGross(BuildingsTemplate t, Equipment piece, FleetEconomics change, Recipes.Prices prices, FleetEco...` | R1d values the end of steam on the same process. |
| 390 | 6 | `static double netGainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted, java.util.Set<String...` |  |
| 398 | 3 | `static double gainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted)` | Gross gain of one piece on a fresh opening, for the form's own valuation. |
| 402 | 26 | `private static double gainForOpening(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted, java.util.S...` |  |
| 429 | 4 | `static Recipe recipeForNew(Game game, BuildingsTemplate t, java.util.Set<String> fitted)` |  |
| 434 | 4 | `static Recipe recipeForNew(BuildingsTemplate t, java.util.Set<String> fitted, String[] ids)` |  |
| 440 | 10 | `static String[] newChoices(Game game, BuildingsTemplate t, Recipes.Prices prices)` | The recipes a new building of this template would run, the fitted part's and the unfitted part's (R2c-P, REV-R2c-P-1: the planners' licence prices the state they run in). |
| 457 | 4 | `static NewUnit newUnit(Game game, BuildingsTemplate t, java.util.Set<String> fitted)` | One new building's figures (QN1, NewUnit.of()): apply()'s own sum for a stack of one with exactly the pieces `fitted`, on the process newChoices() gives, the template untouched. |
| 463 | 5 | `static NewUnit siteUnit(Game game, BuildingsTemplate t, java.util.Set<String> without, String[] ids)` | One queued building with its saved equipment, on the processes of the projected operating stack. |
| 470 | 5 | `static NewUnit siteUnit(Game game, BuildingsTemplate t, Map<String, Long> missing, long count, String[] ids)` | Process figures per building over the whole saved site. |
| 476 | 12 | `private static NewUnit unitWithEquipment(Game game, BuildingsTemplate t, java.util.Set<String> fitted, String[] ids, boolean pr...` |  |
| 489 | 13 | `private static NewUnit unitWithRecipe(BuildingsTemplate t, Set<String> fitted, String[] ids, Absences absent, Recipe composed)` |  |
| 503 | 5 | `static Map<String, Long> counts(BuildingsTemplate t, java.util.Set<String> fitted)` |  |
| 514 | 8 | `static double productionAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The nameplate production of a building with these unfitted counts and these running recipes, by apply()'s own sum (R2c-P; package-private for LicenceFees.billOf(), REV-R2c-P-1). |
| 528 | 5 | `static double electricityAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The draw of a building with these unfitted counts and these running recipes, in kW, by compose()'s own sum (R6e-rest; package-private for LicenceFees.entryGain(), whose public gain of a piece that saves power, E22's p... |
| 534 | 5 | `static Recipe physicalRecipe(Game game, BuildingsTemplate t, FleetEconomics.State state)` |  |
| 540 | 24 | `static double valueBeforePayroll(Game game, BuildingsTemplate t, FleetEconomics.State state, Recipes.Prices prices, double rate)` |  |
| 565 | 7 | `static double outputAt(Game game, BuildingsTemplate t, FleetEconomics.State state, Good good)` |  |
| 573 | 9 | `private static Recipe recipeAt(BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, Absences absent)` |  |
| 584 | 21 | `static long[] crewAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` | The same crew as a running recipe, without composing its goods, draw or other figures. |
| 606 | 3 | `private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids)` |  |
| 610 | 14 | `private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, boole...` |  |
| 626 | 44 | `static double feesAt(Game game, BuildingsTemplate t, FleetEconomics.State state, Map<BuildingsTemplate, FleetEconomics.State> s...` | Every royalty on the same rounded physical state used to judge a fitting. |
| 672 | 3 | `public static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p)` | The benefit of removing this undo at the stated prices, without mutating a template. |
| 676 | 4 | `private static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, Absences absent, Recipe base)` |  |
| 682 | 10 | `private static double gain(BuildingsTemplate t, RecipeChange entry, Absences absent, java.util.function.Function<Absences, Reci...` | One counterfactual for choices, fitting, appraisal and captured rent, including every scoped dependent. |
| 693 | 7 | `private static double extraValue(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, double crackerFeed)` |  |
| 702 | 4 | `static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe, boolean standing, double rate, java.util.S...` | Imported rent on independent recipe changes actually used by this part of a stack. |
| 707 | 40 | `static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe, boolean standing, double rate, java.util.S...` |  |
| 749 | 9 | `private static double standingValue(BuildingsTemplate t, Sector owner, Recipe r, Recipes.Prices p, ham.citybuildersim.sectors.S...` | R2c's standing price roles: dispatched goods and consumables, fixed posts and utilities. |
| 764 | 29 | `public static void railService(Game game, ham.citybuildersim.sectors.Freight rail, double fuelEquivalent, double steamShare, bo...` | Capture PE21 where the private railway invoices its real service, before the common monthly strike. |
| 795 | 8 | `static Map<Integer, Double> serviceFeeMemo(Game game)` | Earlier service invoices survive the later goods-production capture. |
| 805 | 11 | `public static double railSteamShare(Game game)` | Capacity-weighted steam engines on the railway; default cities read no stacks. |
| 818 | 15 | `static void declareGoods(Game game, BuildingsTemplate t)` | Each possible old recipe's goods, for the owner's declaration and reload parity. |

