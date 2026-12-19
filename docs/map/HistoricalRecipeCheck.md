# HistoricalRecipeCheck.java - 989 lines · 36 methods · 2 constants · harnesses

`ham/citybuildersim/HistoricalRecipeCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Each sourced 1900 undo runs before its entry, knowledge alone does not fit
> equipment, independent pieces compose, and the default city stays modern.
> WHY (R2d): catalogue dates alone left 1900 templates running modern figures.
> Every row fixture stands the affected template, with all other discoveries
> known and pieces fitted, and crosses this entry's actual month. This harness
> also compiles against pre-R2d code, so its before failures are model failures.

**Uses:** [JobType](JobType.md) (79), [Good](Good.md) (78), [RecipeCheck](RecipeCheck.md) (33), [Game](Game.md) (30), [BuildingsTemplate](BuildingsTemplate.md) (28), [Recipes](Recipes.md) (17), [Refining](Refining.md) (15), [RefineryFlow](RefineryFlow.md) (15), [ResearchCatalog](ResearchCatalog.md) (14), [BuildingsStacks](BuildingsStacks.md) (14), [EquipmentCheck](EquipmentCheck.md) (11), [PolicyDates](PolicyDates.md) (10), [Recipe](Recipe.md) (8), [RecipeChanges](RecipeChanges.md) (8), [Resource](Resource.md) (8), [Trade](Trade.md) (6), [StackCrew](StackCrew.md) (5), [JobQualifications](JobQualifications.md) (4), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (4), [FittingCheck](FittingCheck.md) (4), [DataSave](DataSave.md) (4), [Deposit](Deposit.md) (4), [BuildCard](BuildCard.md) (4), [Equipment](Equipment.md) (3), [NewUnit](NewUnit.md) (3), [EquipmentFit](EquipmentFit.md) (3), [Traffic](Traffic.md) (3), [RefineryView](RefineryView.md) (3), [OilView](OilView.md) (3), [ResearchView](ResearchView.md) (3)... and 11 more

**Used by (17):** [BuildCardCheck](BuildCardCheck.md), [ElectrolyserCheck](ElectrolyserCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FitoutCheck](FitoutCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [InvestCheck](InvestCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeCheck](RecipeCheck.md), [StandingThroughputCheck](StandingThroughputCheck.md), [WaterPowerCheck](WaterPowerCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `HistoricalRecipeCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 29 | `HistoricalRecipeCheck.month` |  |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 26 | `static int fails, checks` |  |
| 27 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 25 | 965 | **type** `public final class HistoricalRecipeCheck` | Each sourced 1900 undo runs before its entry, knowledge alone does not fit equipment, independent pieces compose, and the default city stays modern. |
| 30 | 6 | `static { ... }` |  |
| 37 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 43 | 5 | `static void silent(Runnable action)` |  |
| 49 | 1 | `static void at(Game g, int m) throws Exception` |  |
| 51 | 6 | `static void allExcept(Game g, String except)` |  |
| 58 | 1 | `static void run(Game g)` |  |
| 60 | 3 | `static void fitted(BuildingsTemplate t, BuildingsStacks stack)` |  |
| 64 | 18 | `static Map<String, Double> figures(BuildingsTemplate t)` |  |
| 84 | 5 | `static double extra(Object t, String method, double beforeValue)` | Missing pre-R2d read methods expose main's actual modern value, not a compile failure. |
| 90 | 17 | `static boolean matchesUndo(Map<String, Double> old, Map<String, Double> modern, JsonObject d)` |  |
| 108 | 3 | `static Game town(String label, boolean historical)` |  |
| 112 | 42 | `static void rows(JsonObject data) throws Exception` |  |
| 155 | 46 | `static void composition() throws Exception` |  |
| 202 | 81 | `static void qualifications(Game g) throws Exception` |  |
| 285 | 48 | `static void qualificationConservation(Game game) throws Exception` | A fitting reassigns existing work, including an odd number of posts shared across two sites. |
| 334 | 3 | `private static int basicCrew(Recipe recipe)` |  |
| 338 | 15 | `static void defaults(JsonObject data) throws Exception` |  |
| 354 | 17 | `static void clock() throws Exception` |  |
| 373 | 30 | `static void railFuel() throws Exception` |  |
| 404 | 38 | `static void depotFuel() throws Exception` |  |
| 443 | 27 | `static void cracking() throws Exception` |  |
| 471 | 25 | `static void supersedingProcess() throws Exception` |  |
| 498 | 61 | `static void completedPiece() throws Exception` |  |
| 561 | 29 | `static void savedPriceChoice() throws Exception` |  |
| 592 | 27 | `static void utilityUnits(JsonObject data) throws Exception` |  |
| 621 | 61 | `static void oneRounding() throws Exception` |  |
| 683 | 15 | `private static void coalCrew(Game game, BuildingsStacks mines, int quantity, int cutters, int loaders, int physical, int diplomas)` |  |
| 699 | 26 | `private static void checkFleetCrew(Game game, BuildingsStacks stack, Recipe recipe, String label, int physical, int diplomas)` |  |
| 726 | 36 | `static void recoveryDepletion() throws Exception` |  |
| 763 | 26 | `static void boundedCrackingMean() throws Exception` |  |
| 790 | 44 | `static void thermalAppraisal() throws Exception` |  |
| 837 | 12 | `static Map<Good, Double> thermalProducts(double litres)` | Expected thermal yields: the study's 0.24 petrol, leaving the modern difference as fuel oil. |
| 850 | 6 | `static double thermalSpread(double[] values)` |  |
| 857 | 4 | `static void priceForBothReaders(Game g, Good good, double price)` |  |
| 862 | 67 | `static void thermalReaders() throws Exception` |  |
| 931 | 30 | `static void compositeResearchReader() throws Exception` |  |
| 962 | 27 | `public static void main(String[] args) throws Exception` |  |

