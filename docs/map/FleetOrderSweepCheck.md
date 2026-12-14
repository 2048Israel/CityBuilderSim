# FleetOrderSweepCheck.java - 463 lines · 18 methods · 5 constants · harnesses

`ham/citybuildersim/FleetOrderSweepCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Whole-order card versus completed mixed fleet, through the labour market and employer wage books.

**Uses:** [Game](Game.md) (16), [Good](Good.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (8), [StackCrew](StackCrew.md) (7), [FitoutCheck](FitoutCheck.md) (6), [Equipment](Equipment.md) (6), [BuildingType](BuildingType.md) (6), [JobType](JobType.md) (5), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (4), [BuildingManager](BuildingManager.md) (4), [Sector](Sector.md) (4), [BuildCard](BuildCard.md) (3), [WageBand](WageBand.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [Investor](Investor.md) (3), [Fitout](Fitout.md) (3), [Sectors](Sectors.md) (3), [PopulationManager](PopulationManager.md) (2), [FleetEconomics](FleetEconomics.md) (2), [GoodsMarket](GoodsMarket.md) (2), [Trade](Trade.md) (2), [FittingCheck](FittingCheck.md) (1), [OrderSettlementCases](OrderSettlementCases.md) (1), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (1), [ResearchCheck](ResearchCheck.md) (1), [ResearchCatalog](ResearchCatalog.md) (1), [RecipeChanges](RecipeChanges.md) (1), [BuildAdvice](BuildAdvice.md) (1), [FleetPlan](FleetPlan.md) (1), [Markets](Markets.md) (1)... and 4 more

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `FleetOrderSweepCheck.GRADES` | `JobType.values()` |  |
| 17 | `FleetOrderSweepCheck.OUT` | `System.out` |  |
| 18 | `FleetOrderSweepCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 19 | `FleetOrderSweepCheck.BASELINE` | `9` |  |
| 22 | `FleetOrderSweepCheck.CASES` | `List.of(new Case("Mixed Farm", "Agriculture"), new Case("Grain Farm", "Agricu...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 449 | **type** `public final class FleetOrderSweepCheck` | Whole-order card versus completed mixed fleet, through the labour market and employer wage books. |
| 21 | 1 | **type** `private record Case(String name, String sector)` |  |
| 49 | 1 | **type** `private record Books(long[] offered, long[] cityOffered, double hires, double payroll, double fullPayroll)` |  |
| 50 | 2 | **type** `private record Quote(Game.BuildQuote invoice, long[] offered, double payroll, BuildCard.Figures card, doubl...` |  |
| 52 | 1 | **type** `private record DrawStart(int trades, double requested)` |  |
| 53 | 2 | **type** `private record OrderReceipt(String door, double due, double debit, double land, double fitting, int goods, ...` |  |
| 56 | 31 | `public static void main(String[] args) throws Exception` |  |
| 88 | 24 | `private static Game town(int n) throws Exception` |  |
| 113 | 73 | `private static boolean sweep(Game game, Case fixture, long n, boolean fixedForms)` |  |
| 187 | 4 | `private static double marketableCrops(Game game)` |  |
| 192 | 37 | `private static void legacyFarmSite(Game game)` |  |
| 230 | 11 | `private static void seed(Game game, BuildingsTemplate template)` |  |
| 242 | 33 | `private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n, boolean fixedForms)` |  |
| 276 | 39 | `private static OrderReceipt place(Game game, BuildingsTemplate template, long n, Game.BuildQuote invoice, Investor payer, boole...` |  |
| 316 | 6 | `private static boolean placePaid(Game game, BuildingsTemplate template, long n, Investor payer)` |  |
| 323 | 19 | `private static void checkDraw(GoodsMarket market, DrawStart start, Markets.Draw quote, boolean paid)` |  |
| 343 | 4 | `private static void cents(String line, double expected, double actual)` |  |
| 348 | 5 | `private static double payrollAtFill(long[] actualCrew, double[] wages, double[] fill)` |  |
| 354 | 26 | `private static void fixedOracle(Case fixture, int n, long[] offered, double paid)` |  |
| 381 | 16 | `private static String forms(Game game, Case fixture)` |  |
| 398 | 49 | `private static Books books(Game game, BuildingsTemplate template, Sector owner, boolean bank)` |  |
| 448 | 5 | `private static double hires(long[] offered, double[] fill)` |  |
| 454 | 3 | `private static boolean near(double a, double b)` |  |
| 458 | 5 | `private static long[] minus(long[] after, long[] before)` |  |

