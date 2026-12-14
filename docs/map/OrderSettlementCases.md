# OrderSettlementCases.java - 305 lines · 18 methods · 4 constants · model

`ham/citybuildersim/OrderSettlementCases.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Compare whole-order estimates with the production and sale ledgers of delivered fleets.

**Uses:** [Good](Good.md) (23), [Game](Game.md) (17), [BuildingsTemplate](BuildingsTemplate.md) (12), [Sector](Sector.md) (8), [BusinessInvestment](BusinessInvestment.md) (8), [LicenceFees](LicenceFees.md) (7), [Fitout](Fitout.md) (6), [HistoricalRecipeCheck](HistoricalRecipeCheck.md) (5), [Retail](Retail.md) (4), [BuildCard](BuildCard.md) (4), [JobType](JobType.md) (2), [Founding](Founding.md) (2), [ResearchCatalog](ResearchCatalog.md) (2), [GoodsMarket](GoodsMarket.md) (2), [BuildingManager](BuildingManager.md) (2), [BuildingsStacks](BuildingsStacks.md) (2), [GameFiles](GameFiles.md) (1), [MaterialsCheck](MaterialsCheck.md) (1), [Trade](Trade.md) (1)

**Used by (1):** [FleetOrderSweepCheck](FleetOrderSweepCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 10 | `OrderSettlementCases.CENT` | `.00001` | The books keep thousands of dollars. |
| 11 | `OrderSettlementCases.HANDS` | `JobType.NO_DIPLOMA.ordinal()` | The books keep thousands of dollars. |
| 12 | `OrderSettlementCases.ORDINARY_WAGE` | `.347` |  |
| 13 | `OrderSettlementCases.MILKER` | `"milking-machine"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 14 | `private static int failures` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 297 | **type** `final class OrderSettlementCases` | Compare whole-order estimates with the production and sale ledgers of delivered fleets. |
| 16 | 4 | `private static void check(String label, boolean ok, String detail)` |  |
| 21 | 4 | `private static void dollars(String label, double expected, double actual)` |  |
| 26 | 21 | `private static Game town(String label, String importedPatent) throws Exception` |  |
| 48 | 10 | `private static void mark(Game city, Good good, double price)` |  |
| 59 | 3 | `private static BuildingsTemplate template(Game city, String name)` |  |
| 63 | 3 | `private static Fitout without(BuildingsTemplate t, String...ids)` |  |
| 67 | 8 | `private static void deliver(Game city, BuildingsTemplate t, int count, Fitout fit)` |  |
| 76 | 8 | `private static void complete(Game city, BuildingsTemplate t)` |  |
| 85 | 13 | `private static void tune(Game city)` |  |
| 99 | 1 | **type** `private record Petrol(double pump, double margin)` |  |
| 101 | 13 | `private static Petrol petrol(Game city, double litres)` |  |
| 115 | 57 | `private static void stations() throws Exception` |  |
| 173 | 16 | `private static double capturedPatent(Game city, BuildingsTemplate mixed)` |  |
| 190 | 6 | `private static long posts(Game city, BuildingsTemplate mixed, int missing)` |  |
| 197 | 27 | `private static void royalty() throws Exception` |  |
| 225 | 1 | **type** `private record Crops(double feed, double units, double revenue)` |  |
| 227 | 14 | `private static Crops settleCrops(Game city)` |  |
| 242 | 1 | **type** `private record CropOrders(double profit, double floor, double investor, double valueAdded)` |  |
| 244 | 6 | `private static CropOrders quoteCrops(Game city, BuildingsTemplate livestock, BusinessInvestment.OpeningOrder opening)` |  |
| 251 | 45 | `private static void releasedFeed(int count) throws Exception` |  |
| 297 | 8 | `static int run() throws Exception` |  |

