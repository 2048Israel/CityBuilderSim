# NewUnit.java - 303 lines · 41 methods · 2 constants · model

`ham/citybuildersim/NewUnit.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> One new building of a template, as it would run (QN1): the recipe, posts, utility draw, output and input of a building
> ordered now - the pieces it would be fitted with (EquipmentFit.fittedForNew()) on the process the month's production
> applies (RecipeChanges.newChoices(): the saved choice once a recipe list has run, a fresh one before) - held as a value
> beside the template it is of. The template stays the one every stack, site, order, map key and kept action holds.
> 
> WHY (QN1, 2026-11-19; docs/queue/QN1.md, R2e's fifth review). The investors, the Build card, the advice, the
> auto-builder, the staffing gate, the licences, the future posts and power ahead all valued a new building on the live
> template, whose figures are the standing fleet's mix (Recipes.apply()); EquipmentFit.verdictForNew() could meanwhile
> reject a piece the fleet has, so a robot-fitted Vehicle Works's 100 unskilled posts were quoted for a new plant that
> would open without the robot and need 300. R2e's first repair handed every reader a COPIED template with the new
> building's figures; the copies leaked into what is keyed by identity (BuildingManager.getStack(), WorksValue's pending
> loads, the Build card's kept order callbacks, BuildAdvice's custom clinics looked up by id) and it was taken out. A
> value cannot be ordered, stacked or used as a key: a reader resolves one where it reads a figure (of()) and keeps
> passing the template.
> 
> A city founded the default way fits every piece to every building and runs no recipe choice, so there the unit is the
> template's own figures, read live (standing()): the same numbers, in the same arithmetic, as before.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (10), [Good](Good.md) (8), [Game](Game.md) (7), [JobType](JobType.md) (6), [Recipe](Recipe.md) (5), [PowerDraw](PowerDraw.md) (5), [JobQualifications](JobQualifications.md) (2), [LicenceFees](LicenceFees.md) (1), [RecipeChanges](RecipeChanges.md) (1), [EquipmentFit](EquipmentFit.md) (1)

**Used by (50):** [AdviceValueOracle](AdviceValueOracle.md), [Agriculture](Agriculture.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildScreen](BuildScreen.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingManager](BuildingManager.md), [BuildingsStacks](BuildingsStacks.md), [BusinessInvestment](BusinessInvestment.md), [CarCheck](CarCheck.md), [CityNeeds](CityNeeds.md), [CoalMining](CoalMining.md), [Construction](Construction.md), [EquipmentFit](EquipmentFit.md), [ExtractionSector](ExtractionSector.md), [Fitout](Fitout.md), [FoodProcessing](FoodProcessing.md), [Forestry](Forestry.md), [Freight](Freight.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GoldMining](GoldMining.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HomePowerCheck](HomePowerCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [LuxuryRetail](LuxuryRetail.md), [Manufacturing](Manufacturing.md), [MapHooksCheck](MapHooksCheck.md), [NewUnitCheck](NewUnitCheck.md), [Oil](Oil.md), [PowerPlanCheck](PowerPlanCheck.md), [ProcessingSector](ProcessingSector.md), [Quarrying](Quarrying.md), [RealEstate](RealEstate.md), [RecipeChanges](RecipeChanges.md), [Refining](Refining.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [Sector](Sector.md), [SpreadPlanner](SpreadPlanner.md), [StackCrew](StackCrew.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 132 | · held while one piece of advice reads the city (R1g) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 104 | `NewUnit.RESOLVING` | `ThreadLocal.withInitial(() -> false)` | Set while a proposal is being resolved: the pricing inside fittedForNew() reads the templates as they stand. |
| 145 | `NewUnit.HELD` | `new ThreadLocal<>()` | The new units of() has fitted in the reading under way on this thread (heldWhile()); null outside one. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `private final BuildingsTemplate template` |  |
| 32 | `private final Recipe recipe` | The new building's recipe; null when the unit is the template's own figures as they stand. |
| 33 | `private final String[] recipeIds` |  |
| 34 | `private final int calendarDiplomaTransfer` |  |
| 36 | `private final Set<String> fitted` | The pieces it would be fitted with; null when the unit is the template as it stands. |
| 37 | `private final Map<Good, Double> made, used` |  |
| 39 | `private final boolean extras` | RecipeChanges' extras (apply()'s runRecipeExtras()), only for a template whose changes carry them. |
| 40 | `private final double production, steamRail, petrol, dig` |  |
| 41 | `private final DoubleSupplier quotedWages` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 276 | **type** `public final class NewUnit` | One new building of a template, as it would run (QN1): the recipe, posts, utility draw, output and input of a building ordered now - the pieces it would be fitted with (EquipmentFit.fittedForNew()) on the process the ... |
| 43 | 24 | `private NewUnit(BuildingsTemplate template, Recipe recipe, Set<String> fitted, String[] recipeIds, double diplomaShare, boolean...` |  |
| 69 | 15 | `NewUnit(NewUnit unit, DoubleSupplier quotedWages)` | Quote a representative unit with the order's marginal payroll per unit. |
| 85 | 1 | `DoubleSupplier quotedWages()` |  |
| 88 | 3 | `public static NewUnit standing(BuildingsTemplate t)` | The template's own figures, read live: an installed building's, and every new one's where nothing is chosen. |
| 93 | 3 | `static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids, double diplomaShare)` | A proposal on a recipe list with no changes of its own: the chosen recipe's figures, the template's extras. |
| 98 | 4 | `static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids, double diplomaShare, double produ...` | A proposal composed from RecipeChanges, with the extras its changes move. |
| 113 | 13 | `public static NewUnit of(Game game, BuildingsTemplate t)` | One new building of `t` in this city now, evaluated afresh from this call's inputs: the template as it stands in a city founded the default way, for a building with one way to run, for no game, and inside another pric... |
| 128 | 3 | `private static NewUnit fitted(Game game, BuildingsTemplate t)` | The fit itself: the pieces fittedForNew() keeps, on newChoices()' process, summed by RecipeChanges.newUnit(). |

### held while one piece of advice reads the city (R1g) (lines 132-303)

| line | len | member | says |
|---:|---:|---|---|
| 135 | 1 | **type** `private record Held(Game game, Map<BuildingsTemplate, NewUnit> units)` | One reading's fitted units, by template, for the one game it reads. |
| 151 | 9 | `static<T> T heldWhile(Game game, java.util.function.Supplier<T> reading)` | Runs a reading of the city that changes nothing in it (BuildAdvice.suggestFor()) with each template's fitted unit held after of() first builds it, and lets them go at its end. |
| 165 | 9 | `static<T> T standingWhile(java.util.function.Supplier<T> pricing)` | Runs a pricing with every proposal it asks for read as the template stands: fittedForNew()'s verdicts and the process choice price the states they are given, exactly as before QN1, wherever they are asked from. |
| 176 | 1 | `static boolean resolving()` | Whether a proposal is being resolved on this thread (inside fittedForNew()'s pricing): Fitout.of() reads the whole template there, as of() reads it standing (R1e). |
| 179 | 1 | `public BuildingsTemplate template()` | The template it is of: what is ordered, stacked and looked up. |
| 182 | 1 | `public boolean proposed()` | Whether it carries a chosen recipe of its own (a city founded the 1900 way), rather than the template as it stands. |
| 185 | 1 | `public Recipe recipe()` | Its recipe; null for the template as it stands. |
| 188 | 1 | `String[] recipeIds()` | The selected processes for either state of the recipe piece, before applying this unit's fittings. |
| 191 | 1 | `public Set<String> fitted()` | The pieces it would be fitted with; null for the template as it stands (every piece, in a city founded the default way). |
| 193 | 3 | `public int getJobs(JobType type)` |  |
| 197 | 3 | `double averageJobs(JobType type)` |  |
| 202 | 6 | `public int getTotalJobs()` | The sum of its posts, as BuildingsTemplate.getTotalJobs() sums them. |
| 210 | 4 | `public int getLicensedPosts()` | Its posts that need the template's licence (BuildingsTemplate.getLicensedPosts()). |
| 215 | 1 | `public int getElectricityConsumption()` |  |
| 224 | 3 | `public double drawIn(Game game, double months)` | PW8: the kW this unit will draw when it stands `months` from now: its draw, a home's at the year's (RealEstate.drawScaleAt() at standsIn()), the draw it is billed when it stands. |
| 229 | 4 | `public static double drawScaleIn(Game game, BuildingsTemplate t, double months)` | ...the share of its draw a building of `t` draws when it stands `months` from now (RealEstate.drawScaleAt()): 1 where no game holds the year. |
| 235 | 3 | `public static int standsIn(Game game, double months)` | The game month a unit `months` from now stands in: this month at no lead, else the month its last part reaches (the forecasts' completedAt() counts it by then). |
| 239 | 1 | `public double getWaterConsumption()` |  |
| 241 | 1 | `public double getGen()` |  |
| 243 | 1 | `public double getConsumables()` |  |
| 246 | 6 | `public double powerBought()` | kW it buys from the grid, as BuildingsTemplate.powerBought() reads it. |
| 254 | 5 | `public double powerSold()` | kW it sells the grid, as BuildingsTemplate.powerSold() reads it. |
| 261 | 1 | `private double drawAt(double activity)` | kW it draws at an activity (PL1), as BuildingsTemplate.drawAt() reads it: its template's standing share of its own draw. |
| 264 | 6 | `public double powerBought(double activity)` | kW it buys from the grid at an activity, as BuildingsTemplate.powerBought(activity) reads it. |
| 272 | 6 | `public double powerSold(double activity)` | kW it sells the grid at an activity, as BuildingsTemplate.powerSold(activity) reads it. |
| 279 | 1 | `public Map<Good, Double> goodsMade()` |  |
| 281 | 1 | `public Map<Good, Double> goodsUsed()` |  |
| 283 | 1 | `public double makes(Good good)` |  |
| 285 | 1 | `public double uses(Good good)` |  |
| 287 | 1 | `public double getProduction1()` |  |
| 289 | 1 | `public double steamRailShare()` |  |
| 291 | 1 | `public double crackerPetrol()` |  |
| 294 | 4 | `public double dig()` | The dig of the site it stands on (BuildingsTemplate.Site.dig()); 0 for a building on no resource's sites. |
| 300 | 3 | `public String toString()` |  |

