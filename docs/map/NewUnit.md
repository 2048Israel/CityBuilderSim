# NewUnit.java - 349 lines · 51 methods · 2 constants · model

`ham/citybuildersim/NewUnit.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (14), [Game](Game.md) (13), [Good](Good.md) (8), [PowerDraw](PowerDraw.md) (5), [Recipe](Recipe.md) (4), [LicenceFees](LicenceFees.md) (2), [EquipmentFit](EquipmentFit.md) (2), [RecipeChanges](RecipeChanges.md) (2), [FleetEconomics](FleetEconomics.md) (1), [Fitout](Fitout.md) (1), [Equipment](Equipment.md) (1)

**Used by (55):** [AdviceValueOracle](AdviceValueOracle.md), [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BuildingManager](BuildingManager.md), [BusinessInvestment](BusinessInvestment.md), [CarCheck](CarCheck.md), [CoalMining](CoalMining.md), [Construction](Construction.md), [CurrencyCheck](CurrencyCheck.md), [EquipmentFit](EquipmentFit.md), [ExtractionSector](ExtractionSector.md), [Fitout](Fitout.md), [FleetPlan](FleetPlan.md), [FoodProcessing](FoodProcessing.md), [Forestry](Forestry.md), [Freight](Freight.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GoldMining](GoldMining.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HomePowerCheck](HomePowerCheck.md), [InvestCheck](InvestCheck.md), [LicenceFees](LicenceFees.md), [LuxuryRetail](LuxuryRetail.md), [Manufacturing](Manufacturing.md), [MapHooksCheck](MapHooksCheck.md), [Materials](Materials.md), [NewUnitCheck](NewUnitCheck.md), [Oil](Oil.md), [OpeningOrderCheck](OpeningOrderCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [ProcessingSector](ProcessingSector.md), [Quarrying](Quarrying.md), [RealEstate](RealEstate.md), [RecipeChanges](RecipeChanges.md), [Refining](Refining.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [Sector](Sector.md), [SpreadPlanner](SpreadPlanner.md), [StackCrew](StackCrew.md), [StaffingDrawCheck](StaffingDrawCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 169 | · held while advice or an investment decision reads the city (R1g, AP9) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 128 | `NewUnit.RESOLVING` | `ThreadLocal.withInitial(() -> false)` | Set while a proposal is being resolved: the pricing inside fittedForNew() reads the templates as they stand. |
| 195 | `NewUnit.HELD` | `new ThreadLocal<>()` | The new units of() has fitted in the reading under way on this thread (heldWhile()); null outside one. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `private final BuildingsTemplate template` |  |
| 34 | `private final Recipe recipe` | The new building's recipe; null when the unit is the template's own figures as they stand. |
| 35 | `private final String[] recipeIds` |  |
| 37 | `private final Set<String> fitted` | The pieces it would be fitted with; null when the unit is the template as it stands. |
| 38 | `private final Map<Good, Double> made, used` |  |
| 40 | `private final boolean extras` | RecipeChanges' extras (apply()'s runRecipeExtras()), only for a template whose changes carry them. |
| 41 | `private final double production, steamRail, petrol, dig` |  |
| 42 | `private final OpeningQuote quote` |  |
| 44 | `private final long fitCount` | Positive for a fit chosen by the planner at that count. |
| 172 | `Set<String> pieces` |  |
| 173 | `NewUnit unit` |  |
| 178 | `private final Game game` |  |
| 179 | `private final Map<BuildingsTemplate, Map<Long, HeldFit>> fits` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 320 | **type** `public final class NewUnit` | One new building of a template, as it would run (QN1): the recipe, posts, utility draw, output and input of a building ordered now - the pieces it would be fitted with (EquipmentFit.fittedForNew()) on the process the ... |
| 46 | 8 | **type** `interface OpeningQuote` |  |
| 47 | 1 | `long[] crew()` _(in NewUnit.OpeningQuote)_ |  |
| 48 | 1 | `double payrollPerUnit()` _(in NewUnit.OpeningQuote)_ |  |
| 51 | 1 | `default FleetEconomics economics()` _(in NewUnit.OpeningQuote)_ | The fleet change and number of buildings sharing its bill. |
| 52 | 1 | `default long count()` _(in NewUnit.OpeningQuote)_ |  |
| 55 | 24 | `private NewUnit(BuildingsTemplate template, Recipe recipe, Set<String> fitted, String[] recipeIds, boolean extras, double produ...` |  |
| 81 | 3 | `NewUnit(NewUnit unit, OpeningQuote quote)` | Give a per-building sector formula the crew of the whole order. |
| 85 | 15 | `private NewUnit(NewUnit unit, OpeningQuote quote, long fitCount)` |  |
| 101 | 1 | `OpeningQuote quote()` |  |
| 104 | 1 | `long openingCount()` | The fleet this unit represents when a reader needs a per-building figure. |
| 106 | 4 | `NewUnit atOpeningCount(Game game, long count)` |  |
| 112 | 3 | `public static NewUnit standing(BuildingsTemplate t)` | The template's own figures, read live: an installed building's, and every new one's where nothing is chosen. |
| 117 | 3 | `static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids)` | A proposal on a recipe list with no changes of its own: the chosen recipe's figures, the template's extras. |
| 122 | 4 | `static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids, double production, double steamRa...` | A proposal composed from RecipeChanges, with the extras its changes move. |
| 137 | 11 | `public static NewUnit of(Game game, BuildingsTemplate t, long quantity)` | One new building of `t` in this city now, evaluated afresh from this call's inputs: the template as it stands in a city founded the default way, for a building with one way to run, for no game, and inside another pric... |
| 150 | 5 | `private static NewUnit fitted(Game game, BuildingsTemplate t, long quantity)` | The fit itself: the pieces fittedForNew() keeps, on newChoices()' process, summed by RecipeChanges.newUnit(). |
| 157 | 7 | `static NewUnit withFit(Game game, Fitout fit)` | Evaluate the recipe of an order whose equipment has already been selected. |
| 165 | 3 | `private static boolean choosesPhysicalState(BuildingsTemplate t)` |  |

### held while advice or an investment decision reads the city (R1g, AP9) (lines 169-349)

| line | len | member | says |
|---:|---:|---|---|
| 171 | 4 | **type** `private static final class HeldFit` |  |
| 177 | 8 | **type** `static final class Held implements AutoCloseable` | One reading's equipment choices and fitted units, by template identity and order size. |
| 181 | 1 | `private Held(Game game)` _(in NewUnit.Held)_ |  |
| 183 | 1 | `public void close()` _(in NewUnit.Held)_ |  |
| 201 | 6 | `static Held hold(Game game)` | Holds fits through one reading that changes nothing in the city. |
| 208 | 5 | `static<T> T heldWhile(Game game, Supplier<T> reading)` |  |
| 214 | 6 | `private static HeldFit heldFit(Game game, BuildingsTemplate t, long quantity)` |  |
| 222 | 6 | `static Set<String> fittedPieces(Game game, BuildingsTemplate t, long quantity, Supplier<Set<String>> price)` | Shares the chosen pieces between quotes and proposals at the top level of a reading. |
| 233 | 9 | `static<T> T standingWhile(Supplier<T> pricing)` | Runs a pricing with every proposal it asks for read as the template stands: fittedForNew()'s verdicts and the process choice price the states they are given, exactly as before QN1, wherever they are asked from. |
| 244 | 1 | `static boolean resolving()` | Whether a proposal is being resolved on this thread (inside fittedForNew()'s pricing): Fitout.of() reads the whole template there, as of() reads it standing (R1e). |
| 247 | 1 | `public BuildingsTemplate template()` | The template it is of: what is ordered, stacked and looked up. |
| 250 | 1 | `public boolean proposed()` | Whether it carries a chosen recipe of its own (a city founded the 1900 way), rather than the template as it stands. |
| 253 | 1 | `String recipeId()` | Its selected recipe's name; null for the template as it stands. |
| 256 | 1 | `String[] recipeIds()` | The selected processes for either state of the recipe piece, before applying this unit's fittings. |
| 259 | 1 | `public Set<String> fitted()` | The pieces it would be fitted with; null for the template as it stands (every piece, in a city founded the default way). |
| 261 | 1 | `public int getElectricityConsumption()` |  |
| 270 | 3 | `public double drawIn(Game game, double months)` | PW8: the kW this unit will draw when it stands `months` from now: its draw, a home's at the year's (RealEstate.drawScaleAt() at standsIn()), the draw it is billed when it stands. |
| 275 | 4 | `public static double drawScaleIn(Game game, BuildingsTemplate t, double months)` | ...the share of its draw a building of `t` draws when it stands `months` from now (RealEstate.drawScaleAt()): 1 where no game holds the year. |
| 281 | 3 | `public static int standsIn(Game game, double months)` | The game month a unit `months` from now stands in: this month at no lead, else the month its last part reaches (the forecasts' completedAt() counts it by then). |
| 285 | 1 | `public double getWaterConsumption()` |  |
| 287 | 1 | `public double getGen()` |  |
| 289 | 1 | `public double getConsumables()` |  |
| 292 | 6 | `public double powerBought()` | kW it buys from the grid, as BuildingsTemplate.powerBought() reads it. |
| 300 | 5 | `public double powerSold()` | kW it sells the grid, as BuildingsTemplate.powerSold() reads it. |
| 307 | 1 | `private double drawAt(double activity)` | kW it draws at an activity (PL1), as BuildingsTemplate.drawAt() reads it: its template's standing share of its own draw. |
| 310 | 6 | `public double powerBought(double activity)` | kW it buys from the grid at an activity, as BuildingsTemplate.powerBought(activity) reads it. |
| 318 | 6 | `public double powerSold(double activity)` | kW it sells the grid at an activity, as BuildingsTemplate.powerSold(activity) reads it. |
| 325 | 1 | `public Map<Good, Double> goodsMade()` |  |
| 327 | 1 | `public Map<Good, Double> goodsUsed()` |  |
| 329 | 1 | `public double makes(Good good)` |  |
| 331 | 1 | `public double uses(Good good)` |  |
| 333 | 1 | `public double getProduction1()` |  |
| 335 | 1 | `public double steamRailShare()` |  |
| 337 | 1 | `public double crackerPetrol()` |  |
| 340 | 4 | `public double dig()` | The dig of the site it stands on (BuildingsTemplate.Site.dig()); 0 for a building on no resource's sites. |
| 346 | 3 | `public String toString()` |  |

