# Sectors.java - 516 lines · 49 methods · 5 constants · model

`ham/citybuildersim/Sectors.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Every sector in the city, in one order, by one name.
> 
> THE REGISTRY. A sector is added here and nowhere else: the credit desk,
> the register, the exchange, the savings abroad, the tax policy, the VAT,
> the books, the audit, the screens and the save all enumerate this list.
> Until 2026-09-11 the same six were named in eleven loops in
> EconomyManager, a six-way switch in SectorBooks, thirteen enumerations in
> UserInterface and a hundred and ninety reaches in the harnesses - see
> claude/the-sector-template.md.
> 
> THE ORDER IS THE ORDER. Equity's company index, the households' share
> arrays and the audit's pool list all follow it, so a sector goes on the
> END like a BuildingType. The first six are the six the game had, in the
> order BusinessDebtManager.SECTORS listed them; Materials is the seventh
> (Jerus: "a seventh sector"), Business Services the eighth and Manufacturing
> the ninth - the two whose customer is not in the city - and Agriculture the
> tenth, which is the only one whose cost is the ground it stands on.
> 
> THE UNUSUAL ONES have typed accessors, because the households pay rent to
> one and buy groceries from another, the city hands its build orders to a
> third, and the two export sectors each answer a question no other sector
> can. Everything else reaches a sector by name.

**Uses:** [Good](Good.md) (23), [Sector](Sector.md) (19), [SectorState](SectorState.md) (4), [Retail](Retail.md) (3), [RealEstate](RealEstate.md) (3), [FoodIndustry](FoodIndustry.md) (3), [Construction](Construction.md) (3), [HeavyIndustry](HeavyIndustry.md) (3), [Mining](Mining.md) (3), [Materials](Materials.md) (3), [BusinessServices](BusinessServices.md) (3), [Manufacturing](Manufacturing.md) (3), [Agriculture](Agriculture.md) (3), [FoodProcessing](FoodProcessing.md) (3), [Freight](Freight.md) (3), [Automotive](Automotive.md) (3), [LuxuryRetail](LuxuryRetail.md) (3), [Restaurants](Restaurants.md) (3), [Oil](Oil.md) (3), [Refining](Refining.md) (3), [CoalMining](CoalMining.md) (3), [Quarrying](Quarrying.md) (3), [CementConcrete](CementConcrete.md) (3), [CopperMining](CopperMining.md) (3), [CopperRefining](CopperRefining.md) (3), [Forestry](Forestry.md) (3), [WoodProducts](WoodProducts.md) (3), [GoldMining](GoldMining.md) (3), [BuildingManager](BuildingManager.md) (2), [Markets](Markets.md) (2)... and 3 more

**Used by (228):** [AgricultureCheck](AgricultureCheck.md), [Bank](Bank.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankView](BankView.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksCheck](BooksCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdvice](BuildAdvice.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingManager](BuildingManager.md), [BuildingVisual](BuildingVisual.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessDebtManager](BusinessDebtManager.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CementConcrete](CementConcrete.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [ChartCheck](ChartCheck.md), [CityNeeds](CityNeeds.md), [CoalMining](CoalMining.md), [CoalMiningCheck](CoalMiningCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperMining](CopperMining.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefining](CopperRefining.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurveCheck](CurveCheck.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DenominationCheck](DenominationCheck.md), [DeterminismCheck](DeterminismCheck.md), [EconomyManager](EconomyManager.md), [EconomyPage](EconomyPage.md), [EducationCheck](EducationCheck.md), [EquipmentForms](EquipmentForms.md), [Equity](Equity.md), [EquityCheck](EquityCheck.md), [ExchangeCheck](ExchangeCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [Forestry](Forestry.md), [ForestryCheck](ForestryCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [Freight](Freight.md), [FreightViewCheck](FreightViewCheck.md), [FuelSplit](FuelSplit.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMining](GoldMining.md), [GoldMiningCheck](GoldMiningCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HistoryScreen](HistoryScreen.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdCheck](HouseholdCheck.md), [HousingCheck](HousingCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Icons](Icons.md), [IndustryPicture](IndustryPicture.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InvestCheck](InvestCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandMap](LandMap.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LargeExposures](LargeExposures.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MarketCheck](MarketCheck.md), [Markets](Markets.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [Offending](Offending.md), [Oil](Oil.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OutsideCheck](OutsideCheck.md), [OutwardInvestment](OutwardInvestment.md), [OwnerCheck](OwnerCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PartnersView](PartnersView.md), [PlantFreightCheck](PlantFreightCheck.md), [PolicyCheck](PolicyCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PowerDraw](PowerDraw.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [Quarrying](Quarrying.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [Refining](Refining.md), [ReformDials](ReformDials.md), [ReformFields](ReformFields.md), [ReformPanelTwin](ReformPanelTwin.md), [ResearchCheck](ResearchCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RunWorksCheck](RunWorksCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorBooks](SectorBooks.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorView](SectorView.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md), [ServicesManager](ServicesManager.md), [ShortSellingCheck](ShortSellingCheck.md), [SlopeCheck](SlopeCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TaxPolicy](TaxPolicy.md), [TownGridCheck](TownGridCheck.md), [TradeBand](TradeBand.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TradeRiver](TradeRiver.md), [TradeScreen](TradeScreen.md), [TreasuryCheck](TreasuryCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [VanCheck](VanCheck.md), [Village1900Check](Village1900Check.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WellCheck](WellCheck.md), [WoodProducts](WoodProducts.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [YearBookCheck](YearBookCheck.md), [YoungBankCheck](YoungBankCheck.md), [Zoning](Zoning.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 323 | · the loops |
| 337 | · the month across the edge, by good |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 68 | `Sectors.RETAIL` | `"Retail", REAL_ESTATE = "Real Estate", INDUSTRY = "Industry", CONSTRUCTION = ...` | The names, in the order, known before any instance exists - for the things that size an array by the count at construction (Equity's company list, the households' share cells) and cannot wait for a registry to be built. |
| 97 | `Sectors.KEYS` | `{ RETAIL, REAL_ESTATE, INDUSTRY, CONSTRUCTION, HEAVY_INDUSTRY, MINING, MATERI...` | ON THE END, AND IT HAS TO STAY THAT WAY - but for a softer reason than BuildingType's. |
| 340 | `Sectors.HOUSEHOLDS` | `"Households"` | The name the households' own imports are kept under among a good's buyers: the cars they buy from the world (Game.getHouseholdCarImports()). |
| 343 | `Sectors.CITY` | `"City"` | ...and the city's, among crude's buyers and sellers: its strategic reserve (0.7.85; StrategicReserve). |
| 346 | `Sectors.UTILITY` | `"Utility"` | ...and the power plants', among their fuels' buyers and the services: the coal from the world and the upkeep abroad (PW1; Game.buyPowerFuel()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 114 | `private final List<Sector> all` |  |
| 115 | `private final Map<String, Sector> byKey` |  |
| 117 | `private final Retail retail` |  |
| 118 | `private final RealEstate realEstate` |  |
| 119 | `private final FoodIndustry industry` |  |
| 120 | `private final Construction construction` |  |
| 121 | `private final HeavyIndustry heavyIndustry` |  |
| 122 | `private final Mining mining` |  |
| 123 | `private final Materials materials` |  |
| 124 | `private final BusinessServices businessServices` |  |
| 125 | `private final Manufacturing manufacturing` |  |
| 126 | `private final Agriculture agriculture` |  |
| 127 | `private final FoodProcessing foodProcessing` |  |
| 128 | `private final Freight freight` |  |
| 129 | `private final Automotive automotive` |  |
| 130 | `private final LuxuryRetail luxuryRetail` |  |
| 131 | `private final Restaurants restaurants` |  |
| 132 | `private final Oil oil` |  |
| 133 | `private final Refining refining` |  |
| 134 | `private final CoalMining coalMining` |  |
| 135 | `private final Quarrying quarrying` |  |
| 136 | `private final CementConcrete cementConcrete` |  |
| 137 | `private final CopperMining copperMining` |  |
| 138 | `private final CopperRefining copperRefining` |  |
| 139 | `private final Forestry forestry` |  |
| 140 | `private final WoodProducts woodProducts` |  |
| 141 | `private final GoldMining goldMining` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 60 | 457 | **type** `public final class Sectors` | Every sector in the city, in one order, by one name. |
| 143 | 35 | `public Sectors(BuildingManager buildings, Markets markets)` |  |
| 179 | 9 | `private<T extends Sector> T add(T sector, BuildingManager buildings, Markets markets)` |  |
| 189 | 1 | `public List<Sector> all()` |  |
| 190 | 1 | `public int size()` |  |
| 191 | 1 | `public Sector get(int i)` |  |
| 194 | 1 | `public Sector byKey(String key)` | The sector with this saved name, or null - a name from a save this build does not have loses that line, not the load. |
| 197 | 10 | `public long[] postsPastBuildings()` | The posts per job type the sectors run past their buildings' (R0c, the horse form; Sector.postsPastBuildings()), summed: null while none does. |
| 208 | 4 | `public int indexOf(String key)` |  |
| 214 | 5 | `public String[] keys()` | The keys, in order. |
| 220 | 1 | `public Retail retail()` |  |
| 221 | 1 | `public RealEstate realEstate()` |  |
| 222 | 1 | `public FoodIndustry industry()` |  |
| 223 | 1 | `public Construction construction()` |  |
| 224 | 1 | `public HeavyIndustry heavyIndustry()` |  |
| 225 | 1 | `public Mining mining()` |  |
| 226 | 1 | `public Materials materials()` |  |
| 233 | 1 | `public BusinessServices businessServices()` | Typed, unlike the rest of the ordinary six, because the labour market and the playtest both want to ask it a question no other sector answers: what share of what the world pays is going out in wages. |
| 241 | 1 | `public Manufacturing manufacturing()` | Typed for the same reason, and for one more: it is the only sector that BUYS a traded good another sector makes, so the mills' screen and the playtest both want to ask it what it is paying for steel. |
| 248 | 1 | `public Agriculture agriculture()` | Typed, because the fields answer a question no other sector can: what share of its own dinner the city grows, and what the ground under it is costing. |
| 255 | 1 | `public FoodProcessing foodProcessing()` | Typed, because it is the second sector that BUYS a traded good another sector makes - the Livestock Farm's meat - so the farms' screen and the playtest both want to ask it what it is paying for it. |
| 265 | 1 | `public Freight freight()` | The Freight sector, the railway's slot (FR2, 2026-10-18). |
| 273 | 1 | `public Automotive automotive()` | Typed, because it is the only sector that buys what Manufacturing makes, and the mills' screen and the planner both want to ask what the parts are costing. |
| 276 | 1 | `public LuxuryRetail luxuryRetail()` | ...and the shops that sell the city its watches. |
| 279 | 1 | `public Restaurants restaurants()` | ...and the kitchens, which sell the city its own food cooked. |
| 286 | 1 | `public Oil oil()` | Typed, as Mining is, because the ground is its limit: the wells ask the land for the oil they lift, and the refinery's crude comes from them first (0.7.62). |
| 289 | 1 | `public Refining refining()` | ...and the refinery, whose tanks the drivers and the railway draw their fuel from before the world (0.7.62). |
| 292 | 1 | `public CoalMining coalMining()` | ...and the coal mines (0.7.126, batch I6), whose two coals come off one flow - the surface mines', and the underground mines' raw coal through the preparation plants. |
| 295 | 1 | `public Quarrying quarrying()` | ...and the quarries (0.7.131, batch I7), whose limestone the kilns and furnaces buy and the rest sells as aggregate. |
| 298 | 1 | `public CementConcrete cementConcrete()` | ...and the kilns and cement plants (0.7.131, batch I7), which burn limestone into lime and cement. |
| 301 | 1 | `public CopperMining copperMining()` | ...and the copper mines (0.7.133, batch I8): a sulphide field's concentrate floated at the mine, an oxide field's cathode leached there. |
| 304 | 1 | `public CopperRefining copperRefining()` | ...and the smelters, refineries and rod mills (0.7.133, batch I8), which take the mines' concentrate and the city's old copper to cathode and rod. |
| 307 | 1 | `public Forestry forestry()` | ...and the forest's crews (0.7.138, batch I9), who cut the forest the law lets them and plant on its zone - and sell the wood a building clears. |
| 310 | 1 | `public WoodProducts woodProducts()` | ...and the mills (0.7.140, batch I10), which saw, press, pulp and pellet the crews' logs, their chips and pulp to their own mills first. |
| 311 | 1 | `public GoldMining goldMining()` |  |
| 314 | 3 | `public void attachGame(Game game)` | The city, handed to every sector once it exists. |
| 319 | 3 | `public Sector ownerOf(BuildingsTemplate t)` | The sector that owns a building, or null for the city's own. |

### the loops (lines 323-336)

| line | len | member | says |
|---:|---:|---|---|
| 325 | 5 | `public double totalCash()` |  |
| 331 | 5 | `public double totalPayroll()` |  |

### the month across the edge, by good (lines 337-516)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 5 | **type** `public record GoodTrade(Good good, double sold, double bought, Map<String, Double> sellers, Map<String, Dou...` | One good across the city's edge in the month the books last struck: what was sold of it abroad and bought of it abroad, in money, and by whom - sector keys, and HOUSEHOLDS among the buyers of cars. |
| 356 | 1 | `public double net()` _(in Sectors.GoodTrade)_ | What the city sold of it abroad less what it bought: its row's net. |
| 368 | 19 | **type** `public record TradeByGood(Map<Good, GoodTrade> goods, Map<String, Double> services, double householdCars, d...` | The month across the edge by good (0.7.35): every good that crossed it, the imports with no good behind them by the sector that bought them, and the households' cars and - since 0.7.62, when fuel became a good - their... |
| 371 | 6 | `public double sold()` _(in Sectors.TradeByGood)_ | Everything sold abroad - the goods and the services with no good: the balance of payments' exports, by its own construction. |
| 378 | 6 | `public double bought()` _(in Sectors.TradeByGood)_ | Everything bought abroad - the goods, the households' cars among them, and the services with no good: its imports. |
| 385 | 1 | `public double balance()` _(in Sectors.TradeByGood)_ | ...the one less the other: the trade balance. |
| 406 | 3 | `public TradeByGood tradeByGood(double householdCars, double householdFuel)` | WHAT THE CITY SOLD AND BOUGHT ABROAD, GOOD BY GOOD (0.7.35), read off the statements every sector struck - each line of revenue and of cost split home and abroad as the trade was booked (Sector.Split) - so it foots to... |
| 418 | 4 | `public TradeByGood tradeByGood(double householdCars, double householdFuel, double cityCrudeBought, double cityCrudeSold)` | ...and the city's own crude across the edge (0.7.85): its strategic reserve's fill bought from the world and - until 0.7.103, when a release the refiners do not take stays in the tanks (Jerus's A8) - its release shipp... |
| 431 | 62 | `public TradeByGood tradeByGood(double householdCars, double householdFuel, double cityCrudeBought, double cityCrudeSold, Map<Go...` | ...and the power plants' (PW1, 2026-11-11): the fuel they bought from the world, good by good, UTILITY among its buyers, and their upkeep abroad and their outside haulage (REV-PFR1 P2), UTILITY's imports with no good ... |
| 494 | 5 | `public List<SectorState> toState()` |  |
| 500 | 8 | `public void restore(List<SectorState> saved)` |  |
| 509 | 3 | `public void reset()` |  |
| 513 | 3 | `public void redenominate(double scale)` |  |

