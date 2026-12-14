# OpeningOrderCheck.java - 737 lines · 41 methods · 6 constants · harnesses

`ham/citybuildersim/OpeningOrderCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> R7. Quote the batch, deliver it through the building queue, and measure the crew the owner pays.

**Uses:** [Game](Game.md) (50), [Good](Good.md) (42), [BuildingsTemplate](BuildingsTemplate.md) (31), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (29), [BusinessInvestment](BusinessInvestment.md) (18), [Sector](Sector.md) (15), [Fitout](Fitout.md) (11), [BuildingsStacks](BuildingsStacks.md) (10), [ResearchCatalog](ResearchCatalog.md) (8), [Agriculture](Agriculture.md) (7), [NewUnit](NewUnit.md) (7), [BuildAdvice](BuildAdvice.md) (6), [Equipment](Equipment.md) (5), [JobType](JobType.md) (4), [GoodsMarket](GoodsMarket.md) (4), [BuildingManager](BuildingManager.md) (3), [Investor](Investor.md) (3), [OrderDoorCheck](OrderDoorCheck.md) (3), [SpreadPlanner](SpreadPlanner.md) (3), [Founding](Founding.md) (2), [Sectors](Sectors.md) (2), [FleetPlan](FleetPlan.md) (2), [EquipmentFit](EquipmentFit.md) (2), [FitoutCheck](FitoutCheck.md) (2), [GameFiles](GameFiles.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [FleetEconomics](FleetEconomics.md) (1), [EconomyManager](EconomyManager.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 13 | `OpeningOrderCheck.HANDS` | `JobType.NO_DIPLOMA.ordinal()` |  |
| 14 | `OpeningOrderCheck.WATCH` | `JobType.DIPLOMA.ordinal()` |  |
| 15 | `OpeningOrderCheck.SCANNER` | `"barcode-scanner"` |  |
| 16 | `OpeningOrderCheck.MILKER` | `"milking-machine"` |  |
| 17 | `OpeningOrderCheck.BUYING_WAGE` | `.0109` |  |
| 18 | `OpeningOrderCheck.MACHINERY_MARK` | `.55` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private static int failed` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 726 | **type** `public final class OpeningOrderCheck` | R7. |
| 21 | 1 | `private OpeningOrderCheck()` |  |
| 23 | 24 | `public static void main(String[] args) throws Exception` |  |
| 48 | 4 | `private static void check(String label, boolean passed, String details)` |  |
| 53 | 3 | `private static boolean near(double expected, double actual)` |  |
| 57 | 12 | `private static Game town(String label, int month) throws Exception` |  |
| 70 | 5 | `private static Set<String> pieces(BuildingsTemplate template)` |  |
| 76 | 16 | `private static BuildingsTemplate standing(Game city, String name, int count, Set<String> missing)` |  |
| 93 | 4 | `private static void ready(Game city)` |  |
| 98 | 13 | `private static void wages(Game city, double ordinary, double diploma)` |  |
| 112 | 1 | `private static long[] posts(Sector owner)` |  |
| 114 | 5 | `private static long[] difference(long[] before, long[] after)` |  |
| 120 | 4 | `private static boolean matches(double[] quote, long[] staff)` |  |
| 125 | 8 | `private static double fullPayroll(Game city, Sector owner)` |  |
| 134 | 1 | `private static String grades(long[] posts)` |  |
| 136 | 4 | `private static void pendingCaster() throws Exception` |  |
| 141 | 18 | `private static void pendingCaster(boolean fitted) throws Exception` |  |
| 160 | 19 | `private static void legacyScanner() throws Exception` |  |
| 180 | 24 | `private static void openingDrive() throws Exception` |  |
| 205 | 33 | `private static void carriedMachinery() throws Exception` |  |
| 239 | 42 | `private static void carriedTrucks() throws Exception` |  |
| 282 | 5 | `private static long[] freightPosts(Game city)` |  |
| 288 | 21 | `private static void pendingDepotRefit() throws Exception` |  |
| 310 | 27 | `private static void selectedRefit() throws Exception` |  |
| 338 | 29 | `private static void mixedDeliveryRun() throws Exception` |  |
| 368 | 8 | `private static void finish(Game city, BuildingsTemplate template)` |  |
| 378 | 16 | `private static long[] deliveredFit(Game city, BuildingsTemplate template, long n, Set<String> missing, Sector owner)` | Observe a specified lot through normal completion without using the investment estimate being tested. |
| 395 | 13 | `private static double quotedHorsePayroll(Game city, BuildingsTemplate farm)` |  |
| 409 | 22 | `private static void horseOpening() throws Exception` |  |
| 432 | 26 | `private static void tractorWatchOpening() throws Exception` |  |
| 459 | 52 | `private static void groceryScanner() throws Exception` |  |
| 512 | 9 | `private static Game scannerTown(String label) throws Exception` |  |
| 522 | 3 | `private static long[] scannerSaving(Game city, BuildingsTemplate shop, long n, Sector owner)` |  |
| 526 | 1 | **type** `private record Lot(double attached, double total)` |  |
| 527 | 1 | **type** `private record Scan(Lot one, Lot pair)` |  |
| 529 | 6 | `private static Scan scanAt(String label, Game city, BuildingsTemplate shop, long[] oneSaving, long[] pairSaving, double wage, b...` |  |
| 536 | 20 | `private static Lot scannerLot(String label, Game city, BuildingsTemplate shop, long n, long[] jobs, double wage, boolean should...` |  |
| 558 | 5 | `private static double scannerSticker(Game city, BuildingsTemplate shop, Set<String> missing, long n)` | Independently strike the catalogue shell as the builders bill it, at this same wage and queue. |
| 564 | 8 | `private static void buyScannerLot(Game city, BuildingsTemplate shop, long n, long missing)` |  |
| 572 | 3 | `private static double saving(long[] delta, double ordinary, double diploma)` |  |
| 576 | 47 | `private static void milkingMachine() throws Exception` |  |
| 624 | 13 | `private static void fillCropDemand(Game city, BuildingsTemplate farm, double added)` |  |
| 638 | 23 | `private static void farmFloorAndFinance() throws Exception` |  |
| 662 | 75 | `private static void financeTrim() throws Exception` |  |

