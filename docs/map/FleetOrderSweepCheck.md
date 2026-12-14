# FleetOrderSweepCheck.java - 403 lines · 16 methods · 5 constants · harnesses

`ham/citybuildersim/FleetOrderSweepCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Whole-order card versus completed mixed fleet, through the labour market and employer wage books.

**Uses:** [Game](Game.md) (14), [BuildingsTemplate](BuildingsTemplate.md) (9), [StackCrew](StackCrew.md) (8), [FitoutCheck](FitoutCheck.md) (6), [Equipment](Equipment.md) (6), [BuildingType](BuildingType.md) (6), [JobType](JobType.md) (5), [Fitout](Fitout.md) (5), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (4), [Good](Good.md) (4), [BuildingManager](BuildingManager.md) (4), [Sector](Sector.md) (4), [FleetEconomics](FleetEconomics.md) (4), [WageBand](WageBand.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [PopulationManager](PopulationManager.md) (2), [BuildCard](BuildCard.md) (2), [Sectors](Sectors.md) (2), [FittingCheck](FittingCheck.md) (1), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (1), [ResearchCheck](ResearchCheck.md) (1), [ResearchCatalog](ResearchCatalog.md) (1), [RecipeChanges](RecipeChanges.md) (1), [BuildAdvice](BuildAdvice.md) (1), [NewUnit](NewUnit.md) (1), [EconomyManager](EconomyManager.md) (1), [Bank](Bank.md) (1), [ServicesManager](ServicesManager.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `FleetOrderSweepCheck.GRADES` | `JobType.values()` |  |
| 16 | `FleetOrderSweepCheck.OUT` | `System.out` |  |
| 17 | `FleetOrderSweepCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 18 | `FleetOrderSweepCheck.BASELINE` | `9` |  |
| 21 | `FleetOrderSweepCheck.CASES` | `List.of(new Case("Mixed Farm", "Agriculture"), new Case("Grain Farm", "Agricu...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 14 | 385 | **type** `public final class FleetOrderSweepCheck` | Whole-order card versus completed mixed fleet, through the labour market and employer wage books. |
| 20 | 1 | **type** `private record Case(String name, String sector)` |  |
| 48 | 1 | **type** `private record Books(long[] offered, long[] cityOffered, double hires, double payroll, double fullPayroll)` |  |
| 49 | 2 | **type** `private record Quote(Fitout fitout, double price, long[] offered, double payroll, long[] oneCard, double on...` |  |
| 52 | 30 | `public static void main(String[] args) throws Exception` |  |
| 83 | 24 | `private static Game town(int n) throws Exception` |  |
| 108 | 66 | `private static boolean sweep(Game game, Case fixture, long n, boolean fixedForms)` |  |
| 175 | 4 | `private static double marketableCrops(Game game)` |  |
| 180 | 37 | `private static void legacyFarmSite(Game game)` |  |
| 218 | 11 | `private static void seed(Game game, BuildingsTemplate template)` |  |
| 230 | 34 | `private static Quote quote(Game game, BuildingsTemplate template, long n, boolean fixedForms)` |  |
| 265 | 3 | `private static double farmOutput(BuildingsTemplate t, FleetEconomics change)` |  |
| 269 | 14 | `private static String place(Game game, BuildingsTemplate template, Sector owner, long n, Fitout fitout)` |  |
| 284 | 4 | `private static String placePhysical(Game game, BuildingsTemplate template, long n, Fitout fitout)` |  |
| 289 | 26 | `private static void fixedOracle(Case fixture, int n, long[] offered, double paid)` |  |
| 316 | 16 | `private static String forms(Game game, Case fixture)` |  |
| 333 | 49 | `private static Books books(Game game, BuildingsTemplate template, Sector owner, boolean bank)` |  |
| 383 | 5 | `private static double hires(long[] offered, double[] fill)` |  |
| 389 | 3 | `private static boolean near(double a, double b)` |  |
| 393 | 5 | `private static long[] minus(long[] after, long[] before)` |  |

