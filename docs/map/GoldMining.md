# GoldMining.java - 172 lines · 16 methods · 2 constants · sectors

`ham/citybuildersim/sectors/GoldMining.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Gold mines and their mills recover fine ounces at a geology-dependent grade.
> 
> WHY (GD4, spec-gold-money 4.4). Bullion can be made at home. The same
> ore throughput costs the same as its grade falls. Under Gold the mint
> buys the output with new money and keeps the metal in the vault.

**Uses:** [Good](Good.md) (19), [ForeignAccounts](ForeignAccounts.md) (5), [Sectors](Sectors.md) (2), [Resource](Resource.md) (2), [BuildingsTemplate](BuildingsTemplate.md) (2), [BusinessInvestment](BusinessInvestment.md) (2), [GoodsMarket](GoodsMarket.md) (2), [ExtractionSector](ExtractionSector.md) (1), [BuildingType](BuildingType.md) (1), [Game](Game.md) (1), [BuildCard](BuildCard.md) (1), [NewUnit](NewUnit.md) (1)

**Used by (4):** [BuildingDataCheck](BuildingDataCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GroundInputCheck](GroundInputCheck.md), [Sectors](Sectors.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `GoldMining.MINE_AND_MILL` | `152` | Permanent catalogue id, after R4's research labs at 148 through 151. |
| 18 | `GoldMining.ORE_PER_MONTH` | `30_000` | Ore milled a month at nameplate, tonnes (GD4, estimate). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 21 | `private double mintOunces, mintPayment` | The accepted mint offer waiting for the next strike, ounces and thousands of D$. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 161 | **type** `public final class GoldMining extends ExtractionSector` | Gold mines and their mills recover fine ounces at a geology-dependent grade. |
| 23 | 9 | `public GoldMining()` |  |
| 35 | 10 | `public java.util.List<Line> ownLines(Game game)` | The deposits and the buyer of the mill's fine ounces. |
| 48 | 4 | `protected double madeAtRate(Good g)` | Fixed ore throughput, recovered at the fields' declining grades. |
| 60 | 4 | `protected double groundShare(BuildingsTemplate t)` | The share of the mill's ore throughput its ground still gives it this month (Sector.groundShare(), NG1; LandManager.goldOreShare(), the walk madeAtRate() reads): exactly 1 while the fields hold the month's ore, whatev... |
| 67 | 3 | `public double getPlannedOutput(Good g)` | Bullion is offered straight from the mill to its buyer. |
| 73 | 5 | `public double getExportBoundOutput(Good g)` | The mint takes the offer at M. |
| 81 | 4 | `public double getCostPerUnit(Good g)` | Ore-based costs divided by the ounces that ore actually recovers. |
| 88 | 4 | `public double getMarginalCostPerUnit(Good g)` | The grade also decides whether another tonne of ore is worth milling. |
| 95 | 11 | `protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order)` | The plan's revenue follows the next field's grade, with ore costs held. |
| 109 | 14 | `protected void sellDirectOutput(Good g, GoodsMarket market, double units)` | A mint purchase is a domestic receipt funded by new base money. |
| 126 | 8 | `protected void beforeBank()` | Settles the accepted offer in the same audit window as its sale reaches cash. |
| 137 | 5 | `protected void saveExtras(java.util.Map<String, Double> extras)` | An accepted offer survives the gap between production and the next strike. |
| 144 | 5 | `protected void restoreExtras(java.util.Map<String, Double> extras)` |  |
| 152 | 4 | `protected void redenominateExtras(double scale)` | A change of currency unit changes the accepted payment and keeps its fine ounces. |
| 158 | 4 | `protected void resetExtras()` |  |
| 165 | 7 | `public void produceStock(Good g, GoodsMarket market)` | Deplete precisely what was made, once, after the input-order machinery ran. |

