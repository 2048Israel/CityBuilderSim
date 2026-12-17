# Trade.java - 40 lines · 4 methods · 3 constants · model

`ham/citybuildersim/Trade.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One fill: somebody sold somebody some units of a good at a price.
> 
> The month's trades are the ledger everything downstream reads. A sector's
> revenue is the trades it sold, its input cost the trades it bought; the
> sales tax is struck from who sold to whom (a local sale at the seller's
> rate, an export zero-rated, an import charged to the buyer); the balance
> of payments and the national accounts read the trades with the world.
> Nothing is computed twice, so nothing can disagree about a month - which
> is the rule this codebase kept being caught breaking while every sector
> booked its own version of the same sale.
> 
> SELLER AND BUYER ARE KEYS, not objects: a sector's saved name, or one of
> the three parties that are not sectors - WORLD, HOUSEHOLDS, CITY. Money is
> in thousands, as everywhere.

**Uses:** [Good](Good.md) (1)

**Used by (57):** [BooksCheck](BooksCheck.md), [CarCheck](CarCheck.md), [ChainView](ChainView.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperRefining](CopperRefining.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [FittingCheck](FittingCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FreightViewCheck](FreightViewCheck.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GoodsMarket](GoodsMarket.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HeavyIndustry](HeavyIndustry.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [IndustryPicture](IndustryPicture.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [LuxuryRetail](LuxuryRetail.md), [MarketClearCheck](MarketClearCheck.md), [Markets](Markets.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [MoneyAudit](MoneyAudit.md), [Motoring](Motoring.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [OldMetal](OldMetal.md), [OrderSettlementCases](OrderSettlementCases.md), [PlantFreightCheck](PlantFreightCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [ProcessingSector](ProcessingSector.md), [RealEstate](RealEstate.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [Refining](Refining.md), [ReloadCheck](ReloadCheck.md), [Restaurants](Restaurants.md), [Retail](Retail.md), [SalesFoot](SalesFoot.md), [SaveFileCheck](SaveFileCheck.md), [Sector](Sector.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorView](SectorView.md), [StandingThroughputCheck](StandingThroughputCheck.md), [StrategicReserve](StrategicReserve.md), [SupplierCreditCheck](SupplierCreditCheck.md), [UtilitiesHandler](UtilitiesHandler.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 25 | `Trade.WORLD` | `"world"` | The other side of every export and every import. |
| 28 | `Trade.HOUSEHOLDS` | `"households"` | The households, as a buyer of the basket. |
| 31 | `Trade.CITY` | `"city"` | The treasury, as a buyer of its own buildings' materials and repairs. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 22 | 19 | **type** `public record Trade(Good good, String seller, String buyer, double units, double price)` | One fill: somebody sold somebody some units of a good at a price. |
| 33 | 1 | `public double value()` |  |
| 35 | 1 | `public boolean isExport()` |  |
| 36 | 1 | `public boolean isImport()` |  |
| 39 | 1 | `public boolean isLocalSale()` | Sold to a local buyer - a sector, the households or the city. |

