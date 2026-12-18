# OpeningOrderCheck.java - 1,056 lines · 50 methods · 6 constants · harnesses

`ham/citybuildersim/OpeningOrderCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> R7. Quote the batch, deliver it through the building queue, and measure the crew the owner pays.

**Uses:** [Game](Game.md) (80), [Good](Good.md) (67), [BuildingsTemplate](BuildingsTemplate.md) (48), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (39), [Sector](Sector.md) (20), [BusinessInvestment](BusinessInvestment.md) (19), [Fitout](Fitout.md) (14), [BuildingsStacks](BuildingsStacks.md) (13), [ResearchCatalog](ResearchCatalog.md) (13), [Agriculture](Agriculture.md) (9), [JobType](JobType.md) (8), [NewUnit](NewUnit.md) (8), [BuildingManager](BuildingManager.md) (7), [BuildAdvice](BuildAdvice.md) (7), [Equipment](Equipment.md) (6), [GoodsMarket](GoodsMarket.md) (6), [FleetPlan](FleetPlan.md) (4), [Investor](Investor.md) (4), [LicenceFees](LicenceFees.md) (4), [Sectors](Sectors.md) (3), [EquipmentFit](EquipmentFit.md) (3), [OrderDoorCheck](OrderDoorCheck.md) (3), [SpreadPlanner](SpreadPlanner.md) (3), [Founding](Founding.md) (2), [FleetEconomics](FleetEconomics.md) (2), [BuildCard](BuildCard.md) (2), [Auction](Auction.md) (2), [GapFunding](GapFunding.md) (2), [FitoutCheck](FitoutCheck.md) (2), [GameFiles](GameFiles.md) (1)... and 7 more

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
| 12 | 1045 | **type** `public final class OpeningOrderCheck` | R7. |
| 21 | 1 | `private OpeningOrderCheck()` |  |
| 23 | 35 | `public static void main(String[] args) throws Exception` |  |
| 59 | 4 | `private static void check(String label, boolean passed, String details)` |  |
| 64 | 3 | `private static boolean near(double expected, double actual)` |  |
| 68 | 12 | `private static Game town(String label, int month) throws Exception` |  |
| 81 | 5 | `private static Set<String> pieces(BuildingsTemplate template)` |  |
| 87 | 16 | `private static BuildingsTemplate standing(Game city, String name, int count, Set<String> missing)` |  |
| 104 | 4 | `private static void ready(Game city)` |  |
| 109 | 13 | `private static void wages(Game city, double ordinary, double diploma)` |  |
| 123 | 1 | `private static long[] posts(Sector owner)` |  |
| 125 | 5 | `private static long[] difference(long[] before, long[] after)` |  |
| 131 | 4 | `private static boolean matches(double[] quote, long[] staff)` |  |
| 136 | 8 | `private static double fullPayroll(Game city, Sector owner)` |  |
| 145 | 1 | `private static String grades(long[] posts)` |  |
| 147 | 4 | `private static void pendingCaster() throws Exception` |  |
| 152 | 18 | `private static void pendingCaster(boolean fitted) throws Exception` |  |
| 171 | 32 | `private static void casterReservation() throws Exception` |  |
| 204 | 28 | `private static void neighboringTractors() throws Exception` |  |
| 233 | 19 | `private static void legacyScanner() throws Exception` |  |
| 253 | 43 | `private static void openingDrive() throws Exception` |  |
| 297 | 8 | `private static void fullRun(Game city, Sector owner)` |  |
| 306 | 33 | `private static void carriedMachinery() throws Exception` |  |
| 340 | 42 | `private static void carriedTrucks() throws Exception` |  |
| 383 | 48 | `private static void driverlessOpening() throws Exception` |  |
| 432 | 5 | `private static long[] freightPosts(Game city)` |  |
| 438 | 21 | `private static void pendingDepotRefit() throws Exception` |  |
| 460 | 27 | `private static void selectedRefit() throws Exception` |  |
| 488 | 29 | `private static void cityRefitConsent() throws Exception` |  |
| 518 | 47 | `private static void mixedDeliveryRun() throws Exception` |  |
| 566 | 8 | `private static void finish(Game city, BuildingsTemplate template)` |  |
| 576 | 16 | `private static long[] deliveredFit(Game city, BuildingsTemplate template, long n, Set<String> missing, Sector owner)` | Observe a specified lot through normal completion without using the investment estimate being tested. |
| 593 | 13 | `private static double quotedHorsePayroll(Game city, BuildingsTemplate farm)` |  |
| 607 | 22 | `private static void horseOpening() throws Exception` |  |
| 630 | 20 | `private static void horseBasket() throws Exception` |  |
| 651 | 26 | `private static void tractorWatchOpening() throws Exception` |  |
| 678 | 53 | `private static void groceryScanner() throws Exception` |  |
| 732 | 22 | `private static void scannerInvoices(Game city, BuildingsTemplate shop)` |  |
| 755 | 9 | `private static Game scannerTown(String label) throws Exception` |  |
| 765 | 3 | `private static long[] scannerSaving(Game city, BuildingsTemplate shop, long n, Sector owner)` |  |
| 769 | 1 | **type** `private record Lot(double attached, double total)` |  |
| 770 | 1 | **type** `private record Scan(Lot one, Lot pair)` |  |
| 772 | 6 | `private static Scan scanAt(String label, Game city, BuildingsTemplate shop, long[] oneSaving, long[] pairSaving, double wage, b...` |  |
| 779 | 20 | `private static Lot scannerLot(String label, Game city, BuildingsTemplate shop, long n, long[] jobs, double wage, boolean should...` |  |
| 801 | 5 | `private static double scannerSticker(Game city, BuildingsTemplate shop, Set<String> missing, long n)` | Independently strike the catalogue shell as the builders bill it, at this same wage and queue. |
| 807 | 8 | `private static void buyScannerLot(Game city, BuildingsTemplate shop, long n, long missing)` |  |
| 815 | 3 | `private static double saving(long[] delta, double ordinary, double diploma)` |  |
| 819 | 47 | `private static void milkingMachine() throws Exception` |  |
| 867 | 29 | `private static void milkerBasket() throws Exception` |  |
| 897 | 45 | `private static void materialsBasket() throws Exception` |  |
| 943 | 13 | `private static void fillCropDemand(Game city, BuildingsTemplate farm, double added)` |  |
| 957 | 23 | `private static void farmFloorAndFinance() throws Exception` |  |
| 981 | 75 | `private static void financeTrim() throws Exception` |  |

