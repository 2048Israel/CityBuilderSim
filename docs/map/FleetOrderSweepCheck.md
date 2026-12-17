# FleetOrderSweepCheck.java - 894 lines · 40 methods · 8 constants · harnesses

`ham/citybuildersim/FleetOrderSweepCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Whole-order card versus completed mixed fleet, through the labour market and employer wage books.

**Uses:** [Game](Game.md) (51), [Good](Good.md) (30), [Sector](Sector.md) (14), [BuildingsTemplate](BuildingsTemplate.md) (13), [Investor](Investor.md) (9), [World](World.md) (9), [JobType](JobType.md) (8), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (8), [Fitout](Fitout.md) (6), [Equipment](Equipment.md) (6), [StackCrew](StackCrew.md) (6), [BuildingType](BuildingType.md) (6), [Markets](Markets.md) (5), [BusinessInvestment](BusinessInvestment.md) (4), [BuildingManager](BuildingManager.md) (4), [FitoutCheck](FitoutCheck.md) (4), [Auction](Auction.md) (4), [GapFunding](GapFunding.md) (4), [BuildCard](BuildCard.md) (3), [WageBand](WageBand.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [Sectors](Sectors.md) (3), [PopulationManager](PopulationManager.md) (2), [FleetEconomics](FleetEconomics.md) (2), [GoodsMarket](GoodsMarket.md) (2), [Deposit](Deposit.md) (2), [Trade](Trade.md) (2), [FittingCheck](FittingCheck.md) (1), [OrderSettlementCases](OrderSettlementCases.md) (1), [HistoricalLicenceCheck](HistoricalLicenceCheck.md) (1)... and 13 more

**Used by (2):** [OrderSettlementCases](OrderSettlementCases.md), [Village1900Check](Village1900Check.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `FleetOrderSweepCheck.GRADES` | `JobType.values()` |  |
| 17 | `FleetOrderSweepCheck.OUT` | `System.out` |  |
| 18 | `FleetOrderSweepCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 19 | `FleetOrderSweepCheck.BASELINE` | `9` |  |
| 20 | `FleetOrderSweepCheck.CENT` | `.00001` |  |
| 21 | `FleetOrderSweepCheck.UNITS` | `.0000001` |  |
| 22 | `FleetOrderSweepCheck.SITE_OUTPUT` | `100_000_000` |  |
| 25 | `FleetOrderSweepCheck.CASES` | `List.of(new Case("Mixed Farm", "Agriculture"), new Case("Grain Farm", "Agricu...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 15 | 880 | **type** `public final class FleetOrderSweepCheck` | Whole-order card versus completed mixed fleet, through the labour market and employer wage books. |
| 24 | 1 | **type** `private record Case(String name, String sector)` |  |
| 52 | 2 | **type** `private record Books(long[] offered, long[] cityOffered, double[] cityWages, double hires, double payroll, ...` |  |
| 54 | 2 | **type** `private record Quote(Game.BuildRun run, BusinessInvestment.OpeningOrder opening, Game.BuildQuote invoice, l...` |  |
| 56 | 1 | **type** `private record DrawStart(int trades, double requested, Map<String, Double> inventory)` |  |
| 57 | 2 | **type** `private record OrderReceipt(String door, double due, double debit, double land, double fitting, long yard, ...` |  |
| 60 | 39 | `public static void main(String[] args) throws Exception` |  |
| 100 | 3 | `private static boolean selected(List<String> filter, Case fixture)` |  |
| 104 | 29 | `private static Game town(int n) throws Exception` |  |
| 134 | 19 | `private static void prepareMixedBaselines(Game game, List<String> filter, boolean fixedForms)` |  |
| 154 | 83 | `private static boolean sweep(Game game, Case fixture, long n, boolean fixedForms)` |  |
| 238 | 4 | `private static double marketableCrops(Game game)` |  |
| 243 | 38 | `private static void legacyFarmSite(Game game)` |  |
| 282 | 46 | `private static void seed(Game game, BuildingsTemplate template, Sector owner)` |  |
| 329 | 33 | `private static void prepareBaselineLot(Game game, Fitout fit, long count, Sector owner)` |  |
| 363 | 4 | `private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n, boolean fixedForms)` |  |
| 368 | 26 | `private static Quote quote(Game game, BuildingsTemplate template, Sector owner, long n, boolean fixedForms, Game.BuildRun run)` |  |
| 395 | 14 | **type** `private record Balance(double treasury, double payer, double landSales, double allocated, double unearned, ...` |  |
| 398 | 10 | `static Balance read(Game game, Investor payer)` _(in FleetOrderSweepCheck.Balance)_ |  |
| 410 | 12 | `private static Map<Good, DrawStart> markets(Game game)` |  |
| 423 | 3 | `private static void compareDraws(Game game, Map<Good, DrawStart> before, Map<Good, Markets.Draw> expected)` |  |
| 427 | 7 | `private static void unchanged(Game game, Investor payer, Balance balance, Map<Good, DrawStart> draws, long[] jobs, List<String>...` |  |
| 435 | 6 | `private static List<String> sites(Game game)` |  |
| 442 | 12 | `private static void refusal(Game game, BuildingsTemplate template, long n, Investor payer)` |  |
| 455 | 38 | `private static void licenceControl(Game game, int n)` |  |
| 494 | 28 | `private static void mineralGround(Game game, BuildingsTemplate.Site site, long sites)` |  |
| 523 | 18 | `private static Quote staleCityOffer(Game game, BuildingsTemplate template, Quote previous)` |  |
| 542 | 68 | `private static OrderReceipt place(Game game, Game.BuildRun run, BusinessInvestment.OpeningOrder opening, Investor payer, boolea...` |  |
| 611 | 4 | `static void deliver(Game game, Game.BuildQuote invoice, Sector owner)` |  |
| 616 | 4 | `static void deliver(Game game, BusinessInvestment.OpeningOrder opening, Sector owner)` |  |
| 621 | 4 | `static void queue(Game game, Game.BuildQuote invoice, Sector owner)` |  |
| 626 | 4 | `static void finish(Game game, Game.BuildQuote invoice, Sector owner)` |  |
| 631 | 8 | `private static void prepareMaterials(Game game, BuildingsTemplate template, long count)` |  |
| 640 | 46 | `private static int complete(Game game, Game.BuildQuote invoice, Investor payer, boolean measured, boolean changedMarks)` |  |
| 687 | 1 | **type** `private record Work(double materials, Markets.Draw draw, double escalation)` |  |
| 690 | 38 | `static Work work(Game game, int limit)` | The construction phase of SimulationEngine, with controlled domestic site output. |
| 729 | 27 | `private static void checkDraw(Game game, Good good, DrawStart start, Markets.Draw quote)` |  |
| 757 | 4 | `private static void cents(String line, double expected, double actual)` |  |
| 762 | 3 | `private static boolean moneyMatches(double expected, double actual)` |  |
| 766 | 4 | `private static void units(String line, double expected, double actual)` |  |
| 771 | 5 | `private static double payrollAtFill(long[] actualCrew, double[] wages, double[] fill)` |  |
| 777 | 5 | `private static void checkIncome(long[] crew, double[] wages, Books before, Books after)` |  |
| 783 | 26 | `private static void fixedOracle(Case fixture, int n, long[] offered, double paid)` |  |
| 810 | 16 | `private static String forms(Game game, Case fixture)` |  |
| 827 | 51 | `private static Books books(Game game, BuildingsTemplate template, Sector owner, boolean bank)` |  |
| 879 | 5 | `private static double hires(long[] offered, double[] fill)` |  |
| 885 | 3 | `private static boolean sameUnits(double expected, double actual)` |  |
| 889 | 5 | `private static long[] minus(long[] after, long[] before)` |  |

