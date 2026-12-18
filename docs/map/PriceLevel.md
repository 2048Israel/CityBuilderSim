# PriceLevel.java - 84 lines · 5 methods · 6 constants · model

`ham/citybuildersim/PriceLevel.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The price level a city is founded at, 1900's: the US consumer price index of the calendar's first year over its 2025, and the series it is
> read from, the US CPI-U a year from 1900 to 2025 (EP1; docs/studies/spec-1900-start.md 1 and its calls 1 and 3).
> 
> WHY THIS EXISTS. The game opened in January 2000 at today's prices. From 1900 (Jerus, 2026-10-30: "1900 price level") every nominal anchor -
> the world's prices, the wage rungs, the building costs, the opening money - is today's real economy priced at 1900's level, so the game's
> own inflation compounds from there and reaches today's prices about when history did. One factor reaches them all (FACTOR, read where each
> anchor is struck: PayTier, Good, BuildingCatalog and the named literals), and it comes from the same series the world's US dollar follows
> before the world file's own years (WorldData's stand-in century), so the dollar the world inflates on and the factor that set the opening
> prices are one dollar.
> 
> THE SOURCES. 1913-2025: the US Bureau of Labor Statistics, CPI-U, all items, US city average, series CUUR0000SA0, 1982-84 = 100, the
> annual average (US public domain); 2025 is the mean of the 11 months published (October 2025 was not collected). 1900-1912 (est.): Albert
> Rees's cost-of-living index as the BLS compiled it, Historical Statistics of the United States, Colonial Times to 1970 (US Census Bureau,
> 1975), series E 135, 1967 = 100 in whole numbers (US public domain; licences.md, LC1), joined at 1913 (BLS 9.9 over E 135's 29.7: divided
> by 3). The table is docs/studies/1900-start/price-level-us.csv.

**Uses:** [CityCalendar](CityCalendar.md) (2)

**Used by (151):** [AgricultureCheck](AgricultureCheck.md), [AshbourneCheck](AshbourneCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [Bank](Bank.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BridgeCheck](BridgeCheck.md), [BridgeWorks](BridgeWorks.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CapitalFlows](CapitalFlows.md), [CarCheck](CarCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [Consumption](Consumption.md), [ConsumptionCheck](ConsumptionCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DenominationCheck](DenominationCheck.md), [DeskCheck](DeskCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EconomyManager](EconomyManager.md), [Education](Education.md), [EducationCheck](EducationCheck.md), [Equity](Equity.md), [Exchange](Exchange.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignAccounts](ForeignAccounts.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [Founding](Founding.md), [Freight](Freight.md), [FundCheck](FundCheck.md), [FundView](FundView.md), [Game](Game.md), [GapFundingCheck](GapFundingCheck.md), [GoldPrice](GoldPrice.md), [GoldPriceCheck](GoldPriceCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [Good](Good.md), [GroceryCheck](GroceryCheck.md), [Haulage](Haulage.md), [HealthCheck](HealthCheck.md), [Healthcare](Healthcare.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HousingCheck](HousingCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InvestCheck](InvestCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandManager](LandManager.md), [LandMarket](LandMarket.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [MonetaryCheck](MonetaryCheck.md), [Money](Money.md), [MoneyAudit](MoneyAudit.md), [MoneyReformCheck](MoneyReformCheck.md), [Motoring](Motoring.md), [NationsCheck](NationsCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OrderBookCheck](OrderBookCheck.md), [OutsideCheck](OutsideCheck.md), [OutwardInvestment](OutwardInvestment.md), [OwnerCheck](OwnerCheck.md), [ParkingCheck](ParkingCheck.md), [PartnerTrade](PartnerTrade.md), [PayTier](PayTier.md), [PolicyCheck](PolicyCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PortCheck](PortCheck.md), [PowerDispatch](PowerDispatch.md), [PowerDispatchCheck](PowerDispatchCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollar](RealDollar.md), [RecipeChange](RecipeChange.md), [RecipeCheck](RecipeCheck.md), [RefineryCheck](RefineryCheck.md), [ReformFields](ReformFields.md), [ReformTwin](ReformTwin.md), [RestaurantsCheck](RestaurantsCheck.md), [RestructureCheck](RestructureCheck.md), [Retail](Retail.md), [RunWorks](RunWorks.md), [SaveFileCheck](SaveFileCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SitePreparation](SitePreparation.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [TaxPolicy](TaxPolicy.md), [TownGridCheck](TownGridCheck.md), [TradeCostCheck](TradeCostCheck.md), [TradeLanes](TradeLanes.md), [TreasuryCheck](TreasuryCheck.md), [UtilitiesHandler](UtilitiesHandler.md), [VanCheck](VanCheck.md), [Village1900Check](Village1900Check.md), [WageLadder](WageLadder.md), [WaterCheck](WaterCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorldData](WorldData.md), [WorldDataCheck](WorldDataCheck.md), [WorldMarket](WorldMarket.md), [WorldMarketCheck](WorldMarketCheck.md), [YearBookCheck](YearBookCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 23 | `PriceLevel.FIRST_YEAR` | `1900` | The series' first year, the calendar's (CityCalendar.EPOCH_YEAR). |
| 26 | `PriceLevel.LAST_YEAR` | `2025` | The series' last year, the year the game's literals are priced in (WorldMarket.REFERENCE_YEAR). |
| 29 | `PriceLevel.FIRST_PUBLISHED_YEAR` | `1913` | The first year the BLS published the index; the years before it are Rees's index joined at it (est.). |
| 32 | `PriceLevel.US_CPI` | `{ 8.333, 8.333, 8.667, 9.000, 9.000, 9.000, 9.000, 9.333, 9.000, 9.000, 9.333...` | The US CPI-U a year, 1900 to 2025, 1982-84 = 100 (the class's sources). |
| 52 | `PriceLevel.FACTOR` | `factor()` | Every nominal anchor's multiplier, the US CPI of the calendar's first year over its 2025: 8.333 / 321.943 = 0.02588, 1/38.6 (call 1). |
| 55 | `PriceLevel.HISTORICAL_FACTOR` | `usCpi(CityCalendar.EPOCH_YEAR) / usCpi(LAST_YEAR)` | The calendar's actual US CPI ratio, independent of a counterfactual price-level override. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 65 | **type** `public final class PriceLevel` | The price level a city is founded at, 1900's: the US consumer price index of the calendar's first year over its 2025, and the series it is read from, the US CPI-U a year from 1900 to 2025 (EP1; docs/studies/spec-1900-... |
| 57 | 1 | `private PriceLevel()` |  |
| 59 | 9 | `private static double factor()` |  |
| 70 | 4 | `public static double usCpi(int year)` | The US CPI-U in a year, FIRST_YEAR to LAST_YEAR, 1982-84 = 100; refused outside them. |
| 76 | 3 | `public static boolean isPublished(int year)` | Whether that year's figure is the BLS's own (true) or Rees's joined at 1913 (false, est.). |
| 81 | 3 | `public static double atFounding(double today)` | A nominal amount priced at today's (2025's) level, priced at the founding's: amount times FACTOR. |

