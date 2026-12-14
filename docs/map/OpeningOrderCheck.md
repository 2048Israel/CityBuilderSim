# OpeningOrderCheck.java - 472 lines · 31 methods · 6 constants · harnesses

`ham/citybuildersim/OpeningOrderCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> R7. Quote the batch, deliver it through the building queue, and measure the crew the owner pays.

**Uses:** [Game](Game.md) (33), [BuildingsTemplate](BuildingsTemplate.md) (19), [Good](Good.md) (16), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (15), [BusinessInvestment](BusinessInvestment.md) (10), [Sector](Sector.md) (7), [Agriculture](Agriculture.md) (7), [BuildingsStacks](BuildingsStacks.md) (6), [BuildAdvice](BuildAdvice.md) (6), [ResearchCatalog](ResearchCatalog.md) (4), [GoodsMarket](GoodsMarket.md) (4), [BuildingManager](BuildingManager.md) (3), [SpreadPlanner](SpreadPlanner.md) (3), [NewUnit](NewUnit.md) (3), [JobType](JobType.md) (2), [Founding](Founding.md) (2), [FitoutCheck](FitoutCheck.md) (2), [OrderDoorCheck](OrderDoorCheck.md) (2), [GameFiles](GameFiles.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [Equipment](Equipment.md) (1), [Fitout](Fitout.md) (1), [EconomyManager](EconomyManager.md) (1)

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
| 12 | 461 | **type** `public final class OpeningOrderCheck` | R7. |
| 21 | 1 | `private OpeningOrderCheck()` |  |
| 23 | 12 | `public static void main(String[] args) throws Exception` |  |
| 36 | 4 | `private static void check(String label, boolean passed, String details)` |  |
| 41 | 3 | `private static boolean near(double expected, double actual)` |  |
| 45 | 12 | `private static Game town(String label, int month) throws Exception` |  |
| 58 | 5 | `private static Set<String> pieces(BuildingsTemplate template)` |  |
| 64 | 16 | `private static BuildingsTemplate standing(Game city, String name, int count, Set<String> missing)` |  |
| 81 | 4 | `private static void ready(Game city)` |  |
| 86 | 13 | `private static void wages(Game city, double ordinary, double diploma)` |  |
| 100 | 1 | `private static long[] posts(Sector owner)` |  |
| 102 | 5 | `private static long[] difference(long[] before, long[] after)` |  |
| 108 | 4 | `private static boolean matches(double[] quote, long[] staff)` |  |
| 113 | 8 | `private static double fullPayroll(Game city, Sector owner)` |  |
| 122 | 1 | `private static String grades(long[] posts)` |  |
| 124 | 8 | `private static void finish(Game city, BuildingsTemplate template)` |  |
| 134 | 16 | `private static long[] deliveredFit(Game city, BuildingsTemplate template, long n, Set<String> missing, Sector owner)` | Observe a specified lot through normal completion without using the investment estimate being tested. |
| 151 | 13 | `private static double quotedHorsePayroll(Game city, BuildingsTemplate farm)` |  |
| 165 | 22 | `private static void horseOpening() throws Exception` |  |
| 188 | 26 | `private static void tractorWatchOpening() throws Exception` |  |
| 215 | 31 | `private static void groceryScanner() throws Exception` |  |
| 247 | 9 | `private static Game scannerTown(String label) throws Exception` |  |
| 257 | 3 | `private static long[] scannerSaving(Game city, BuildingsTemplate shop, long n, Sector owner)` |  |
| 261 | 1 | **type** `private record Lot(double attached, double total)` |  |
| 262 | 1 | **type** `private record Scan(Lot one, Lot pair)` |  |
| 264 | 6 | `private static Scan scanAt(String label, Game city, BuildingsTemplate shop, long[] oneSaving, long[] pairSaving, double wage, b...` |  |
| 271 | 20 | `private static Lot scannerLot(String label, Game city, BuildingsTemplate shop, long n, long[] jobs, double wage, boolean should...` |  |
| 293 | 5 | `private static double scannerSticker(Game city, BuildingsTemplate shop, Set<String> missing, long n)` | Independently strike the catalogue shell as the builders bill it, at this same wage and queue. |
| 299 | 8 | `private static void buyScannerLot(Game city, BuildingsTemplate shop, long n, long missing)` |  |
| 307 | 3 | `private static double saving(long[] delta, double ordinary, double diploma)` |  |
| 311 | 47 | `private static void milkingMachine() throws Exception` |  |
| 359 | 13 | `private static void fillCropDemand(Game city, BuildingsTemplate farm, double added)` |  |
| 373 | 23 | `private static void farmFloorAndFinance() throws Exception` |  |
| 397 | 75 | `private static void financeTrim() throws Exception` |  |

