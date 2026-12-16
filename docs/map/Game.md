# Game.java - 26,495 lines · 1273 methods · 43 constants · model

`ham/citybuildersim/Game.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (179), [Debt](Debt.md) (118), [Auction](Auction.md) (100), [DebtQuote](DebtQuote.md) (88), [DecisionLog](DecisionLog.md) (86), [Equity](Equity.md) (83), [ForeignAccounts](ForeignAccounts.md) (74), [TreasuryLine](TreasuryLine.md) (71), [BusinessDebtManager](BusinessDebtManager.md) (61), [LandManager](LandManager.md) (56), [GameLog](GameLog.md) (52), [Good](Good.md) (48), [ConstructionControl](ConstructionControl.md) (47), [AgeBand](AgeBand.md) (47), [GameFiles](GameFiles.md) (43), [ResearchCatalog](ResearchCatalog.md) (42), [DebtManager](DebtManager.md) (41), [Rollover](Rollover.md) (40), [Landmasses](Landmasses.md) (40), [TreasuryJournal](TreasuryJournal.md) (39), [Sector](Sector.md) (38), [CityMap](CityMap.md) (37), [BusinessInvestment](BusinessInvestment.md) (33), [Markets](Markets.md) (33), [PriceIndex](PriceIndex.md) (32), [Resource](Resource.md) (31), [TreasuryFund](TreasuryFund.md) (30), [JobType](JobType.md) (29), [WorldMoneys](WorldMoneys.md) (29), [LandParcel](LandParcel.md) (28)... and 178 more

**Used by (460):** [AdviceValueOracle](AdviceValueOracle.md), [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [Alerts](Alerts.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankStanceCheck](BankStanceCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowBench](BorrowBench.md), [BorrowCheck](BorrowCheck.md), [BorrowScreen](BorrowScreen.md), [BorrowScreenCheck](BorrowScreenCheck.md), [Borrowing](Borrowing.md), [BottomConsole](BottomConsole.md), [BridgeCheck](BridgeCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServices](BusinessServices.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CementConcrete](CementConcrete.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankScreen](CentralBankScreen.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [CentralDials](CentralDials.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [ChartCheck](ChartCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityBasket](CityBasket.md), [CityNeeds](CityNeeds.md), [ClockCheck](ClockCheck.md), [CoalMining](CoalMining.md), [CoalMiningCheck](CoalMiningCheck.md), [ConsoleBench](ConsoleBench.md), [Construction](Construction.md), [ConstructionBench](ConstructionBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMining](CopperMining.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefining](CopperRefining.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CreditRulesPane](CreditRulesPane.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [Debt](Debt.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DebtManager](DebtManager.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeskCheck](DeskCheck.md), [DeterminismCheck](DeterminismCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EconomyManager](EconomyManager.md), [EdgeBench](EdgeBench.md), [EducationCheck](EducationCheck.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquipmentFit](EquipmentFit.md), [EquipmentForms](EquipmentForms.md), [EquityCheck](EquityCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [ExtractionSector](ExtractionSector.md), [FB13Check](FB13Check.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FirstGoal](FirstGoal.md), [FirstHour](FirstHour.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [Fitout](Fitout.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FloatingRateNote](FloatingRateNote.md), [FloorView](FloorView.md), [FollowBench](FollowBench.md), [FoodIndustry](FoodIndustry.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessing](FoodProcessing.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [Forestry](Forestry.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [Founding](Founding.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [FundLedger](FundLedger.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [GameFiles](GameFiles.md), [GapFunding](GapFunding.md), [GapFundingCheck](GapFundingCheck.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMining](GoldMining.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayer](GovernmentPlayer.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundInputCheck](GroundInputCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeavyIndustry](HeavyIndustry.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HistoryCheck](HistoryCheck.md), [HistoryInstallFailure](HistoryInstallFailure.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HoldingsRulesPane](HoldingsRulesPane.md), [HomeFuel](HomeFuel.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HomeRowsCheck](HomeRowsCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [IndustryPicture](IndustryPicture.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InflationLinkedBond](InflationLinkedBond.md), [InfrastructureCheck](InfrastructureCheck.md), [InputRecorder](InputRecorder.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InterventionCheck](InterventionCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [IssueCapCheck](IssueCapCheck.md), [Kept](Kept.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandClassView](LandClassView.md), [LandMap](LandMap.md), [LandNationsCheck](LandNationsCheck.md), [LandScreen](LandScreen.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LicenceFees](LicenceFees.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [LongTermBond](LongTermBond.md), [LuxuryCounter](LuxuryCounter.md), [LuxuryRetail](LuxuryRetail.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [Manufacturing](Manufacturing.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapLenses](MapLenses.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MarketClearCheck](MarketClearCheck.md), [Markets](Markets.md), [MaterialsCheck](MaterialsCheck.md), [MedicineCheck](MedicineCheck.md), [MediumTermBond](MediumTermBond.md), [Mining](Mining.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyBench](MoneyBench.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [Motoring](Motoring.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [Offending](Offending.md), [Oil](Oil.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OreView](OreView.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PassThroughCheck](PassThroughCheck.md), [PegAnchorCheck](PegAnchorCheck.md), [Pieces](Pieces.md), [PlanCheck](PlanCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyBench](PolicyBench.md), [PolicyCheck](PolicyCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PortDivision](PortDivision.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerView](PowerView.md), [PowerViewCheck](PowerViewCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [ProcessingSector](ProcessingSector.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Quarrying](Quarrying.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [Rankings](Rankings.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md), [RateRuleCheck](RateRuleCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [RealEstate](RealEstate.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [Refining](Refining.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [ResearchScreen](ResearchScreen.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [Restaurants](Restaurants.md), [RestaurantsCheck](RestaurantsCheck.md), [RestructureCheck](RestructureCheck.md), [Retail](Retail.md), [RoadCheck](RoadCheck.md), [RobustnessCheck](RobustnessCheck.md), [RunRenders](RunRenders.md), [RunWorksCheck](RunWorksCheck.md), [SalesFoot](SalesFoot.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SavedCities](SavedCities.md), [SavedHistory](SavedHistory.md), [ScaleCheck](ScaleCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [Sector](Sector.md), [SectorBooks](SectorBooks.md), [SectorFlow](SectorFlow.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorView](SectorView.md), [Sectors](Sectors.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [ShortTermTBill](ShortTermTBill.md), [SicknessCheck](SicknessCheck.md), [SimulationEngine](SimulationEngine.md), [SingleEdgesBench](SingleEdgesBench.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SoundCheck](SoundCheck.md), [SpreadPlanner](SpreadPlanner.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StaffingTieCheck](StaffingTieCheck.md), [SteadyBench](SteadyBench.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [Substations](Substations.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeBand](TradeBand.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TradeFoot](TradeFoot.md), [TradeScreen](TradeScreen.md), [TreasuryCheck](TreasuryCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [UtilitiesHandler](UtilitiesHandler.md), [VanCheck](VanCheck.md), [VaultMoneysCheck](VaultMoneysCheck.md), [VaultTable](VaultTable.md), [VaultView](VaultView.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProducts](WoodProducts.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBookCheck](YearBookCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 264 | A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) |
| 1312 | THE CITY FOUNDED THE 1900 WAY, AND WHAT A NEW BUILDING COMES WITH (R1b, 2026-11-05; docs/studies/research-design.md 2... |
| 1339 | THE FOUNDERS' GOLD (FB14, 2026-11-20; GD3-F, spec-gold-money 4.3) |
| 1451 | THE FITTING ORDERED, PAID, BOUGHT AND WORKED (R1b, 2026-11-05; docs/studies/research-design.md 2.2 step 5) |
| 1477 | THE CITY'S RESEARCH IN THE MONTH (R3, 2026-11-06; docs/studies/research-design.md 5.1, 5.2) |
| 1827 | THE FOUNDING RESERVE (2026-09-21) |
| 1884 | · THE FOUNDING RECORD (0.7.10) |
| 1926 | THE WORLD MARKET (WN3, 2026-10-28; docs/studies/spec-nations.md 4, 6 and D28) |
| 2178 | THE WORLD'S MONEYS IN THE MONTH (WN4, 2026-10-30; docs/studies/spec-exchange-rates.md 3.5 and 3.7) |
| 2641 | THE REAL US DOLLAR (WN4, D29; RealDollar, docs/studies/spec-exchange-rates.md 3.9) |
| 2744 | THE CITY MAP (0.7.60, batch J3; the project's spec-land.md 2.5) |
| 2927 | · THE FIRST DRAW, AWAY FROM THE SCREEN (0.7.61, batch J4) |
| 3129 | THE CONSTRUCTION SUBSIDY - removed in 0.7.1 |
| 3152 | STANDING POLICY: NEVER LET THIS SECTOR SHRINK |
| 3386 | LAND IS BOUGHT IN DOLLARS (0.7.6) |
| 3525 | THE NATIONS THAT SELL THE LAND (WN5, 2026-11-01; docs/studies/spec-nations.md 6.2-6.4) |
| 3721 | · AN ORDER PAID FROM ITS OWN BOND'S PROCEEDS (OA1, 2026-11-25) |
| 3744 | · AN ORDER PAID ON THE OVERDRAFT (UX16, 2026-12-03) |
| 3806 | · WHEN THE CITY IS SHORT, AND SEVERAL AT ONCE (0.7.13) |
| 3999 | · THE BEST OFFER FOR WHAT THE CITY NEEDS (0.7.57, spec-land star 14) |
| 4154 | PRIVATE INVESTMENT |
| 4837 | · AND THE BALANCE SHEET |
| 5124 | THE HOUSEHOLDS BUY CARS - its own class since 2026-09-18: Motoring.java. |
| 5248 | THE LUXURY COUNTER (2026-09-17) - its own class since 2026-09-18: LuxuryCounter.java. |
| 5282 | THE BANK AND THE EXCHANGE, FROM THE MONTH'S SIDE |
| 5969 | THE CITY'S FUND AND THE BANK'S RESCUE (0.7.14) |
| 6128 | · the preferred offer |
| 6311 | · what the fund is worth |
| 6388 | · the dial |
| 6579 | · the hand |
| 6729 | · an Insane founding |
| 6872 | WHAT THE D$ IS HELD TO (XR2, 2026-10-22; ForeignAccounts, THE REGIMES) |
| 7039 | THE STRATEGIC RESERVE (0.7.85, batch O8; docs/studies/spec-oil.md 2.8) |
| 7198 | ZONING (0.7.107, batch Z1; Jerus, 2026-10-08, the project's |
| 7297 | SHRINKING |
| 7650 | THE CONSTRUCTION WARNING |
| 7700 | PRIVATE INVESTMENT WITH NOWHERE TO GO |
| 8151 | THE LARGEST SLICE, WITHOUT COUNTING TO IT (0.7.54) |
| 8599 | THE LANDLORDS' MORTGAGES (0.7.11) |
| 8726 | · the lender's test for one home, for the build card (I13-L) |
| 8973 | · a project's order at the door (FB15, HN1-B) |
| 9068 | THE PLANT'S MATERIAL, TO THE BUILDERS (0.7.8) |
| 9156 | A BOND OR THE BANK, FOR A BUILDING (0.7.12) |
| 9510 | · THE FOREIGN CREWS (FC1; always on offer since FC2) |
| 9598 | THE CHOICES THAT USE THE FOREIGN CREWS (FC2b, 2026-11-24) |
| 10369 | THE BUILDERS' PRICE (0.7.19) |
| 10774 | · BITUMEN FOR THE PAVING (0.7.83, batch O6; docs/studies/spec-oil.md 2.5) |
| 11067 | MATERIAL AT THE PRICE WHEN IT IS USED (0.7.19) |
| 11161 | THE PLAYER'S HAND ON THE QUEUE (0.7.22) |
| 11634 | · F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70; ConstructionControl, F) |
| 11813 | · in the month |
| 12123 | HALF THE PRACTICE, BEFORE THE DOORS OPEN (2026-09-12) |
| 12443 | · THE FRESH WATER LIMIT AND THE COAST (0.7.59, batch J2; spec-land 2.3) |
| 12513 | THE PORT'S LANDMASS (ET5, 2026-10-25; the ET5 design, D10) |
| 12532 | THE HYDRO STATION'S RIVER (HY1, 2026-10-26; docs/queue/HY1-notes.md 1.2 and 1.3) |
| 12559 | THE STEAM PLANTS' COOLING WATER (PW2, 2026-11-23; spec-electricity 2.3; BuildingsTemplate, THE COOLING WATER) |
| 12572 | THE LONG BRIDGES' CROSSING (ET6, 2026-10-26; BridgeSurvey, BridgeWorks, Bridges) |
| 12707 | DEEP WATER'S WORKS (DW1, 2026-10-31; sectors.Oil's DEEP WATER) |
| 13134 | · A RUN OF ORDERS (0.7.40) |
| 13385 | THE CITY'S PAPER, SOLD AT AUCTION (CD2, spec-city-debt.md section 4) |
| 14089 | · A BOND SIZED TO THE CASH IT BRINGS (0.7.10, CD2) |
| 14144 | THE FLOATING-RATE NOTE AND THE INFLATION-LINKED BOND (CD5, |
| 14306 | BORROWING IN SOMEBODY ELSE'S MONEY |
| 14725 | · THE AMORTIZING BOND AND THE DOLLAR PAPER, SIZED TO THE CASH THEY BRING (0.7.13) |
| 14811 | ROLLING WHAT FALLS DUE (0.7.13) |
| 15458 | · THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21) |
| 15794 | · AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD. |
| 15996 | · AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD. |
| 16267 | · NOTHING AFTER THE AUDIT MAY MOVE A POOL. |
| 16747 | WHAT IT COSTS TO GO TO MARKET AT ALL |
| 16870 | THE CITY'S CREDIT, IN THE LANGUAGE PEOPLE USE |
| 17285 | DEMOGRAPHICS - LOAD-BEARING SINCE THE SWITCH |
| 18017 | · the owner line's ensemble columns (BO1-S): no argument, so -Densemble.extra reads them by name |
| 18031 | WHO IS AT RISK OF OFFENDING (2026-09-11) - its own class since 2026-09-18: Offending.java. |
| 18044 | THE READINGS THE MONTH TAKES OF THE CITY |
| 18470 | · the price of a place (2026-09-21) |
| 18584 | THE FLOOR UNDER THE VAULT (UX22, docs/queue/UX22.md; mockup 15) |
| 18659 | THE ANCHOR (0.7.42): what the city expects prices to do, and the |
| 18686 | · what the price index is handed (0.7.43; PriceIndex, WHAT IS IN THE BASKET) |
| 18832 | WHAT THE CITY EATS - its own class since 2026-09-18: CityBasket.java. |
| 18877 | THE WORLD, THE BANK, AND THE FIELDS THE MONTH KEEPS |
| 19375 | the save system |
| 19446 | THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) |
| 19557 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 20108 | THE RECORDING (TR1, 2026-10-31) |
| 20559 | PAYING THE WORLD BACK |
| 20736 | THE HOLDERS ARE PAID (0.7.1) |
| 20862 | · the desk, for the households |
| 20987 | · THE HOUSEHOLDS TAKE THEIR SHARE (0.7.1) |
| 21173 | THE HOLDINGS DIAL, AT THE TOP OF THE MONTH (0.7.1) |
| 21671 | · THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE (0.7.15, round 2) |
| 21996 | · a buyback's holders outside the pools |
| 22024 | WHAT THE TREASURY ACTUALLY DID |
| 22272 | · FROM EARNED TO THE BUDGET (0.7.31) |
| 22461 | THE CENTRAL BANK AND THE TREASURY (0.7.0) |
| 22774 | BUYING YOUR OWN DEBT BACK |
| 23098 | · the call (CD4, spec-city-debt.md section 6.4; D22, D23, D24) |
| 23241 | WHY LAND IS NOT IN THE RENT FLOOR |
| 23330 | THE FOUNDING MONTH (HBS1, 2026-11-29) |
| 23690 | · · the three the monthly path sets and this did not |
| 25806 | THE CURRENCY REFORM |
| 25837 | · THE MONEY'S EPOCH (REV-CUR1 delta 3, A, 2026-12-14) |
| 25927 | · the bank's offer, the overdraft and the call, in the money of their press (REV-CUR1 delta 6, B): no money-moving call |
| 25953 | · the screens' money-moving calls, each sum as a draft (REV-CUR1 delta 4): the gate is here, whatever page or path presses |
| 25993 | · every money-moving call a screen makes, in the money of its gesture (REV-CUR1 delta 7, 2026-12-15) |
| 26424 | THE MONEYS REFORM THEMSELVES (CUR1, Jerus 2026-12-13, desk chat) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 4036 | `Game.LandNeed.Kind.ROOM` |  |
| 4036 | `Game.LandNeed.Kind.SHORTFALL` |  |
| 4036 | `Game.LandNeed.Kind.DEPOSIT` |  |
| 4036 | `Game.LandNeed.Kind.COAST` |  |
| 10932 | `Game.SiteProgress.BUILDING` |  |
| 10932 | `Game.SiteProgress.WAITING_FOR_CREWS` |  |
| 10932 | `Game.SiteProgress.STALLED` |  |
| 12121 | `Game.BuildResult.SUCCESS` |  |
| 12121 | `Game.BuildResult.NEEDS_FUNDING` |  |
| 12121 | `Game.BuildResult.NO_LAND` |  |
| 12121 | `Game.BuildResult.NO_DEPOSIT` |  |
| 12121 | `Game.BuildResult.NO_LICENCE` |  |
| 12121 | `Game.BuildResult.FAILED` |  |
| 12121 | `Game.BuildResult.NO_COAST` |  |
| 12121 | `Game.BuildResult.NO_RIVER` |  |
| 12121 | `Game.BuildResult.NO_BRIDGE` |  |
| 12121 | `Game.BuildResult.NOT_KNOWN` |  |
| 12121 | `Game.BuildResult.NO_WATER` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 253 | `Game.MARKET_SEED_SALT` | `0x4D41524B45545852L` | Salt for the D$'s market seed, so the market's path is not the world's own seed spelled again ("MARKETXR"). |
| 284 | `Game.THE_CITYS` | `theCitysFields()` | Every field a founding puts back: each one that does not say it outlives the city. |
| 826 | `Game.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |
| 956 | `Game.FOUNDING_YARD` | `"Builders' Yard"` | The builders' building a city is founded with (PT1-M4): see foundingYard(). |
| 1876 | `Game.FOUNDING_CASH` | `100_000 * PriceLevel.FACTOR` | What the founders leave in the treasury, in thousands: D$100M since 0.7.10 (D$2.5B before) - the founding village and one of the first big works; the city borrows for the rest. |
| 1879 | `Game.FOUNDING_RESERVE_USD` | `25_000 * PriceLevel.FACTOR` | What the founders leave in the vault, in thousands of US dollars: US$25M since 0.7.10 (US$1B before), bought on day one at the opening rate - years of a young city's imports, three months of a town of 8-10k. |
| 1882 | `Game.FOUNDERS_NOTE_MONTHS` | `120` | For this many months the screens say where the vault's first dollars came from; after that they are the city's own. |
| 2224 | `Game.RISK_OFF_NAMED` | `{ "JPY", "CHF", "AUD" }` | The three the log names in a risk-off: the yen and the franc rise, the Australian dollar falls. |
| 2767 | `Game.MAX_PENDING_MAP_BYTES` | `16 * 1024 * 1024` | Maximum compressed sidecar retained by a load: 16 MiB bounds optional map input independently of its expanded size. |
| 3559 | `Game.LAND_FILES` | `new java.util.HashMap<>()` | The world files opened for the land office, by path: opened once per JVM and never closed (MapView keeps its own open the same way), so the cities of a JVM share them. |
| 4141 | `Game.FOUNDING_MONTH` | `1` | The month a city is founded in, which its first press runs. |
| 4372 | `Game.STATIONS_SLOT` | `"Filling stations"` | Where the forecourts' word is filed among the month's investment lines (0.7.83): apart from the shops', as the bank's is. |
| 4375 | `Game.LABS_SLOT` | `"Research labs"` | Where the Research Labs' word is filed among the month's investment lines (R4): apart from Business Services' own, as the forecourts' is. |
| 8294 | `Game.COUNTDOWN_SLICES` | `16` | The countdown's own slices consider() asks before it searches: an order trimmed by fewer is decided slice by slice, as before 0.7.54. |
| 8297 | `Game.PRIME_SCAN_SLICES` | `4096` | The largest order whose refusal asks every slice whether it would carry its interest at prime, as the countdown did; a larger one asks the four that decide it. |
| 9530 | `Game.ForeignOffer.NONE` | `new ForeignOffer(0, 0, 0, 0)` | No trade at all: every figure nothing. |
| 10532 | `Game.NO_GROUND_AHEAD` | `new GroundAhead(0, 0, 0, 0)` |  |
| 10792 | `Game.BITUMEN_BINDER_SHARE` | `.05` | The share of an asphalt surface's weight that is bitumen: five per cent [R18]. |
| 11330 | `Game.HOMES_FAMILIES_OWN` | `"families own homes in them"` | Why homes that stand are not the landlords' to sell to the city (HO1). |
| 11422 | `Game.LAST_DEPOT_WORDS` | `"the last one builds"` | The words for the builders' last depot that demolishable() keeps (PT1-M4): what Construction's Pull down and the lit card say beside "17 of 18 can go". |
| 12135 | `Game.LICENCE_COVER_TO_OPEN` | `.5` |  |
| 12742 | `Game.BRIDGE_FOR_GOOD` | `"A bridge stands for good: taking one down is not built yet"` | Why a bridge cannot be demolished (ET6-C): one that stands is for good until the demolition of a bridge is built. |
| 13701 | `Game.CENTS_PER_UNIT` | `100 / PriceLevel.FACTOR` | How many of the model's proceeds granules go to a unit of money: a hundred at today's prices, and a hundred over the founding's price level (PriceLevel.FACTOR) at the founding's, so a proceeds figure is rounded to the... |
| 14367 | `Game.DEFAULT_OVERDRAFT_YEARS` | `1.0` | How deep the city may go before its foreign creditors are not paid. |
| 14537 | `Game.NO_DOLLAR_FLOAT_OR_LINKED` | `"Floating-rate notes and inflation-linked bonds are issued at home only."` | What the treasury is told when it asks for a dollar floater or linker. |
| 14581 | `Game.FOREIGN_QUOTE_ITERATIONS` | `50` | The most times the dollar quote's fixed point is walked; it settles to 1e-13 in a handful. |
| 14742 | `Game.BUILD_NOTE_GRANULE` | `1000 * PriceLevel.FACTOR` | A founding-price bill granule retained for explicit quote fixtures; live funding and rollover use fundingLot() (SZ1). |
| 16769 | `Game.BUILD_NOTE_MONTHS` | `6` | The term of the note the build screen offers when the treasury cannot pay for an order - the player's choice, and the only note sized to a gap since 0.7.0. |
| 16781 | `Game.BUILD_BOND_YEARS` | `20` | The term of the bond the build screen offers beside the note (0.7.10): a long-lived asset financed with long-lived debt, the matching principle, so a plant is paid for over the years the city uses it. |
| 16784 | `Game.BUILD_BOND_GRANULE` | `100 * PriceLevel.FACTOR` | A founding-price bond granule retained for explicit quote fixtures; live funding and rollover use fundingLot() (SZ1). |
| 16812 | `Game.FIXED_ISSUE_COST` | `12 * PriceLevel.FACTOR` | Bond counsel, rating and printing. |
| 16823 | `Game.UNDERWRITING_SPREAD` | `.0075` | Underwriter's spread, as a fraction of face: 0.75%, inside the 0.5-1% gross spread investment-grade issues pay (Melnik & Nissim, 2003). |
| 16863 | `Game.MINIMUM_ISSUE_FLOOR` | `50 * PriceLevel.FACTOR` | The floor under minimumIssueSize(), in thousands: $50k, so a brand new city can still borrow. |
| 18900 | `Game.SHORTFALL_DUST` | `1e-9` | A shortfall smaller than this share of an order's cost is rounding, not a want of cash: buildFor() borrows nothing for it. |
| 19382 | `Game.AUTOSAVE_MONTHS` | `12` | How many months between autosaves. |
| 20123 | `Game.RECORD_BACKLOG` | `6` | The most recording writes the writer may be behind by (months and histories not yet on disk): the clock then records nothing that month, and a skip waits. |
| 20126 | `Game.RECORDING_NAME` | `"Recording"` | The name a recorded month's save carries in its header (the slot name a save has): the same whether the month was filled for the recording or shared with the autosave's. |
| 20129 | `Game.RECORD_WAIT_MS` | `30_000` | The longest a skip waits for the writer to get inside RECORD_BACKLOG, in milliseconds, before it records nothing that month: a writer that cannot write must not hold the skip for ever. |
| 21303 | `Game.HoldingsPlan.NONE` | `new HoldingsPlan(0, 0, 0, 0, 0, java.util.List.of(), new double [ 0 ], new do...` | A step that moves nothing. |
| 21338 | `Game.HoldingsPlan.PRICE_WORDS` | `"the price is set at the press"` | Why every move of the press is quoted as an estimate (saleWords(), buyWords()). |
| 21341 | `Game.HoldingsPlan.ESTIMATE_WORDS` | `"the month's repayments to the central bank come first, and " + PRICE_WORDS` | ...and a sale's, which the reserves may cut (saleWords()). |
| 22594 | `Game.CENTRAL_BANK_LENT_BACK` | `"Advanced by the central bank to pay it(printed)"` | The treasury journal's line for what the central bank lent the treasury back of a payment to it past its reserves (centralBankLentBack()). |
| 26006 | `Game.REFORMED_SINCE` | `"Not done: the money was reformed"` | What a page shows beside a call the gate refused; the inbox's line says why. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private boolean isRunning` |  |
| 30 | `private int month` | Game state fields |
| 31 | `private double cash` |  |
| 32 | `private long population` |  |
| 33 | `private long[] jobs` |  |
| 34 | `private BuildingManager buildingManager` |  |
| 35 | `private EconomyManager economyManager` |  |
| 36 | `private PopulationManager populationManager` |  |
| 37 | `private ServicesManager servicesManager` |  |
| 38 | `private DataSave dataSave` |  |
| 39 | `private HistorySave historySave` |  |
| 40 | `private List<SavedHistory.Reference> earlierHistories` |  |
| 49 | `private Inbox inbox` | What the city has had to say for itself. |
| 52 | `private Alerts alerts` | Every open condition the alert row shows, and what the player has put away (UX3; Alerts): beside the inbox, which keeps its stories. |
| 59 | `private SectorBooks sectorBooks` | The sector statements. |
| 71 | `private DecisionLog decisions` | What the player decided, and when (0.7.23; DecisionLog): every change of a policy and every spend at scale, at the month it was made. |
| 82 | `private AutoBuilder autoBuilder` | Automatic building (0.7.73; AutoBuilder): the player's switch and two sliders, the orders it placed and what held it back. |
| 94 | `private StrategicReserve reserve` | The city's strategic reserve of crude (0.7.85, batch O8; StrategicReserve): what its tanks hold and cost, the fill ordered and the release standing, and the month's trades the next strike settles. |
| 106 | `private OldMetal oldMetal` | The city's old steel (0.7.123, batch I4; OldMetal): what its scrapped cars, its demolitions, its fabricators' offcuts and its worn-out wagon sets throw out each month, which Iron & Steel's Scrap Yards buy at 70% of sc... |
| 117 | `private Ports ports` | The city's ports (0.7.86, batch O9; Ports): the berths' shares of each kind of cargo in force, and the month's tonnes by sea, struck with the railway's month (chargeFreight()). |
| 137 | `java.util.function.Consumer<Boolean> autoBuildProbeForTest` | A harness's look at the city either side of automatic building's pass (AutoBuildCheck): false before, true after. |
| 139 | `transient java.util.function.IntConsumer historyRecordProbeForTest` | A scoped check's look before recording (0), after current prices/rates (1), and after recording (2). |
| 140 | `private transient boolean volatilityHistoryPending` |  |
| 149 | `private final GameFiles gameFiles` | Where saves live and how they are written. |
| 150 | `private HistoryGrapher historyGrapher` |  |
| 151 | `private DebtManager debtManager` |  |
| 153 | `private SimulationEngine simulationEngine` |  |
| 155 | `long materialsConsumed` |  |
| 159 | `double receiptMaterials` | The last order's material, in units - drawn by the crews as they build. |
| 160 | `double totalBuildingCost` |  |
| 161 | `private boolean hasNewReceipt` |  |
| 162 | `String lastBuildingName` |  |
| 171 | `long lastBuildQuantity` | How MANY of them, so the receipt can say "3 x Walk-in Clinic". |
| 185 | `private int receiptSerial` | WHICH receipt this is, counted up forever. |
| 212 | `boolean reports` | Console output per month: seven sector income statements and three 12x60 ASCII graphs. |
| 213 | `boolean graphs` |  |
| 216 | `boolean initialized` | boolean |
| 1180 | `private String loadFailure` | Why the last load did not happen, or null. |
| 1184 | `private boolean validatingSave` | Validation belongs to this throwaway Game, including the city its restore rebuilds. |
| 1270 | `private Recipes recipes` | The recipes each template's buildings run, chosen in a city founded the 1900 way and saved there (R1c): nothing in any other. |
| 1273 | `private volatile java.util.Map<Integer, Double> licenceFees` | The last dispatched royalty per building, immutable and saved because production rows do not survive a load (R2c). |
| 1289 | `private double publicIpPending, publicIpPaid` | The month's bill on the city's own patented works, struck at production and paid at the next strike, and what that strike paid (R2c-P; LicenceFees.capturePublic()). |
| 1307 | `private EquipmentForms equipmentForms` | The shares of the 1900 forms (steam, the farms' horses, the carts') set from the buildings still without the equipment that ends them (R1). |
| 1462 | `private Fittings fittings` | The fittings on site: ordered and paid, not yet worked (R1b). |
| 1472 | `private Research research` | The city's research (R3): the grants, the posts, the work piled on each open problem and the discoveries found here. |
| 1538 | `private double[] researchFill` | The job fill by JobType ordinal the month's research bill was struck at (settleResearchBill()), or null before any month; for the harnesses and the screens that show the posts filled. |
| 1547 | `private double prizePaid` | The prize the treasury paid the Research Labs this month (finalUpdateEconomy(), TreasuryLine.PRIZES), the labs' part of the finds' purses less what the ceiling refused (that is owed as arrears). |
| 1899 | `private Founding founding` |  |
| 1924 | `private transient Nations nations` | The nations on this city's path, built the first time getNations() is asked and again when the founding's path or seed differs (not saved: the path and seed are, in the founding). |
| 1962 | `private transient volatile WorldMarket worldMarket` | The market the city trades in, or null: built where a world file is there, the first time the month (or a load) needs it. |
| 1965 | `private transient boolean worldMarketTried` | Whether the market has been looked for in this city, so a file that will not open is said once and not every month. |
| 1969 | `private transient boolean onLiterals` | Whether this city plays on the goods' literals whatever world file is there (playOnLiterals()). |
| 1998 | `private transient volatile PartnerTrade partnerTrade` | The city's trade by partner, built with the market; null with none. |
| 2216 | `private transient volatile WorldMoneys worldMoneys` | The world's moneys against the US$, built with the market (null where it is null) and stepped in the month; not saved itself: DataSave.worldMoneys is its state. |
| 2219 | `private transient boolean worldRiskOffStarted` | What the month's step found, for the log after the reprice: whether a risk-off began, the yen's, the franc's and the Australian dollar's moves against the US$ in it, and the lines of the world pegs that broke. |
| 2220 | `private transient double[] worldRiskOffMoves` |  |
| 2221 | `private transient List<String> worldPegBreaks` |  |
| 2230 | `private transient volatile PolicyRates policyRates` | The eight central banks' policy rates over the world's moneys (XR4), built with them and stepped in the month; not saved itself: DataSave.policyRates is its state. |
| 2237 | `private transient boolean worldQuietForTheD` | Whether the world's moneys are kept from the D$ in this city (quietTheWorldForTheD()). |
| 2402 | `private transient GoldPrice goldPrice` | Gold's price (GD2), built from the nations the first time it is asked and again when their path or seed differs; pure, so never saved. |
| 2764 | `private CityMap cityMap` | The city map, or null until it is asked for. |
| 2769 | `private static volatile Runnable testingMapRead` |  |
| 2779 | `private PendingMap pendingCityMap` | A loaded map's compressed snapshot, untouched until a map operation needs it. |
| 2782 | `private boolean mapLandDirty` | Purchases since the map was last reconciled, coalesced until a map request, save or month end. |
| 2812 | `private int mapFailures` | How many months the map failed to keep up and was dropped (each one logged): what a harness asserts is none. |
| 2837 | `private boolean mapAtSeaStale` | Whether the map's oil at sea is to be handed over again before it is next read (0.7.97): set by a draw and a load. |
| 2949 | `private int mapGeneration` | Bumped whenever the city's map is thrown away (a new city, a load): a draft from before it is another city's. |
| 2953 | `private final Game game` |  |
| 2954 | `private final int generation` |  |
| 2955 | `private final CityLand land` |  |
| 2956 | `private final java.util.Map<Resource, double[]> remaining` |  |
| 2957 | `private final BuildingVisual.Type[] types` |  |
| 2958 | `private final long[] counts` |  |
| 2960 | `private final int month` | The game's month when the draft was made: what the map's logs date the deal by (CL3). |
| 2962 | `private final Landmasses.Picture landmasses` | The landmasses as they stood (ET5): what the map is measured under; null for a city on one landmass. |
| 2964 | `private final java.util.List<CityMap.BridgeRun> bridges` | The long bridges standing when it was copied (ET6), null for none. |
| 2965 | `private final PendingMap pending` |  |
| 2966 | `private volatile CityMap map` |  |
| 3114 | `private java.util.List<BuildingsTemplate> catalogueBeforeFounding` |  |
| 3187 | `private java.util.Map<String, Boolean> autoSubsidy` | Keyed by the sector's name since the sector template - a seventh sector is a seventh key. |
| 3188 | `private java.util.Map<String, Double> subsidyPaid` |  |
| 3424 | `private boolean landPaidFromVault` | Whether the land office pays out of the vault rather than converting cash (0.7.6). |
| 3549 | `private transient LandSellers landSellers` | The sellers of this city's ground, built the first time they are asked (landSellers()); null where none sells. |
| 3550 | `private transient boolean landSellersTried` |  |
| 3553 | `private transient int landNations` | How many nations the world file names, -1 until asked (landNationCount()), 0 for no file. |
| 3556 | `private double[] landBoughtKm2, landBoughtUsd` | What the city has bought from each nation, km2 and thousands of US dollars, by the nation's number; index 0 is a purchase with no seller named. |
| 3737 | `private double proceedsUnder` | How far the order AutoBuilder is placing may take the cash under, paid from its own bond's proceeds (OA1); 0 otherwise. |
| 3986 | `private String lastLandReceipt` | What the last land purchase cost and how it was paid, in the player's words - the land office shows it under ON OFFER (under the toggle until 0.7.26), and a short vault says here that the rest was converted. |
| 3987 | `private int lastLandReceiptMonth` |  |
| 4093 | `private BusinessInvestment.OrderWatch orderWatch` | Harnesses only (0.7.54): what every order search decides is told here as well - see BusinessInvestment.OrderWatch. |
| 4138 | `private boolean monthRun` | WHETHER A MONTH HAS RUN SINCE THE CITY WAS FOUNDED OR LOADED (0.7.102). |
| 4406 | `private java.util.Map<ResearchCatalog.Field, LabQuote> labQuotes` |  |
| 5121 | `private double feesUnpaidToCity` | What the city gave back of the fees, fares and fuel duty it banked that no household could fund, at this month's settlement (HL2, REV-HL2; routeUnpaid()). |
| 5142 | `private double carriedCarOwnership` | The ownership rate the save was taken at, applied inside the rebuild. |
| 5151 | `private double carriedTransitBill` | ...and the month's transit bill as 6d struck it (0.7.49), applied inside the rebuild for the same reason: the rebuild would strike it at the fill the month ended on, not the one it was paid at. |
| 5162 | `private double carriedCaptiveShare` | ...and the commute as 6d struck it (0.7.49): the share of the working cells' workers with no car of their own, because the cells are not back when the road ratio is first struck (carriedCarOwnership's reason), and a j... |
| 5165 | `private double carriedFare` | The fare dial the network was told by the saved month (DataSave.appliedFare, REV-CUR1 12); NaN for a save from before it, told the policy's. |
| 5168 | `private double[] carriedFuelMonth` | ...and the drivers' fuel as 6d drew it (0.7.62): bill, imported part, litres - DataSave.householdFuel; null for a save from before it. |
| 5171 | `private double[] carriedHomeFuelSale` | ...and the homes' lamp oil and coal as 6d struck them (R0e): the sale held for the next bill, DataSave.homeFuelSale; null for a month that struck none. |
| 5174 | `private Motoring motoring` | The households' car market; runs once a month, after the ledger. |
| 5180 | `private HomeFuel homeFuel` | The homes' lamp oil and coal (R0c, the home form); both shares the year's in a city founded the 1900 way (R0e, basketHearsTheYear()), 0 in every other, and then nothing in it runs. |
| 5186 | `private HomePower homePower` | The power the households' homes draw and pay the utility for (PW8): measured when the sectors' draw is struck, struck at the month's end, billed at the next settlement. |
| 5225 | `private double[] rowFeesSettled` | Each row's fees as the last month's waterfall was handed them: the clinic's, the schools', the fares and the fuel (0.7.49). |
| 5253 | `private LuxuryCounter luxuryCounter` | The boutiques and the kitchens; each runs once a month, after the cars. |
| 5609 | `private final Exchange.Companies exchangeCompanies` | What the exchange reads of a company that is not on the register: its till, its sheet and its costs. |
| 6010 | `private double ownersWipedAbroadThisMonth` | The world's shares a resolution wiped out, at their last price: this month's valuation abroad, declared to MoneyAudit and cleared after the strike. |
| 7478 | `private long wellsWornOut` | Wells retired worn out over the run (0.7.84): a count for the playtest, not saved. |
| 7505 | `private long branchesClosed` | Branches the bank has closed over the run (0.7.11, round 2): a count for the playtest, not saved. |
| 7658 | `private int constructionShedMonth` |  |
| 7659 | `private double constructionShedPoints` |  |
| 7718 | `private java.util.Set<String> landBlockedSectors` | Sectors that wanted to build this month and had no land to build on. |
| 7730 | `private java.util.Map<String, String> landBlockedNeeds` | The ground each waiting sector asked for this month (PT1-M2): sector key to "needs 743 m², 301 m² free", the numbers its own refusal gave, kept beside landBlockedSectors and cleared with it, so the inbox's yearly noti... |
| 7751 | `private java.util.Set<String> refusedOnPrice` | The sectors whose plan this month was declined on its price (0.7.8): not one of it would carry its interest at the rate the loan would be written at, where it would have at prime and its record alone - so what refused... |
| 7771 | `private int landWarningAcknowledged` | Whether to warn that the private sector is out of room. |
| 7788 | `private double lastWriteOff` | Written off in the most recent insolvency sweep, for the credit screen. |
| 8408 | `final BusinessInvestment.Decision decision` |  |
| 8409 | `final double cash, perUnitProfit` |  |
| 8410 | `final BusinessDebtManager credit` |  |
| 8411 | `final boolean banned` |  |
| 8412 | `boolean atPrime` |  |
| 8413 | `double firstRate` |  |
| 8414 | `int deskCalls` |  |
| 8415 | `boolean unstaffed` | a count carried its interest and the planner's staffing gate refused it (REV-ASH3's third look) |
| 8589 | `private ham.citybuildersim.sectors.SpreadPlanner.MoneyGate orderGate` | What consider() tests an order on (0.7.113): the amount the interest is struck on, as sectors.SpreadPlanner's money gate is one replaceable piece - ON_ITS_WHOLE_COST, Jerus's decision A, unless a check or a probe set ... |
| 9026 | `private java.util.Set<String> refusedByLender` | The sectors whose plan this month the mortgage lender declined, and those that held for the down payment (0.7.11) - the month's, cleared with the land's, for the playtest's count by reason. |
| 9027 | `private java.util.Set<String> heldForDownPayment` |  |
| 9112 | `private transient java.util.function.Consumer<Retirement> retirementWatch` |  |
| 9116 | `private java.util.List<Salvage> salvageThisMonth` |  |
| 9117 | `private java.util.Map<String, Double> salvageBySector` |  |
| 9118 | `private double salvageUsedThisMonth` |  |
| 9176 | `private java.util.Map<String, BusinessDebtManager.Plan> projectFinancing` | The plan each sector's last building was financed on this month, for the advisor's line. |
| 9322 | `private double bankedClearedAtLoad` | Construction points the last load cleared from stacks that carried them past what they owed (0.7.17; see the load path and BuildingManager.clearBankedProgress()). |
| 9925 | `private double cityMaintenancePaid` | What the treasury paid this month to keep the city's own buildings up. |
| 9930 | `private double bankMaintenanceDue` | The bank's repair bill for its branches this month, charged with its running costs. |
| 10137 | `public final long quantity` |  |
| 10138 | `public final double sticker` |  |
| 10139 | `public final double materialsNeeded` |  |
| 10141 | `public final double materialsInStock` | What the city's own yard covers, free. |
| 10143 | `public final double materialsFromPlant` | What the materials plant sells the order, at the market price. |
| 10144 | `public final double plantPrice` |  |
| 10145 | `public final double plantCost` |  |
| 10146 | `public final double materialsImported` |  |
| 10147 | `public final double materialsPrice` |  |
| 10148 | `public final double importCost` |  |
| 10154 | `public final double salesTax` | The sales tax in the price (0.7.19): what the builders remit on it, less what they claim back on the plant's material - passed on, as a shop's shelf price passes it on. |
| 10161 | `public final double allowance` | What the price allows for the material beyond the yard (0.7.19): the plant's and the world's at today's prices, net of the credit on the plant's and with the builders' tax on it - the part of the total an escalation c... |
| 10162 | `public final double total` |  |
| 10163 | `public final double landNeeded` |  |
| 10164 | `public final double landFree` |  |
| 10170 | `public final double months` | Months to finish at this month's shares of the site output, the planners' own reading (quoteMonths()), or NaN when the builders have no site output. |
| 10182 | `public final double bitumenNeeded, bitumenFromRefiners, bitumenImported, bitumenLocalCost, bitumenImportCos...` | The bitumen the order's paving takes (0.7.83, batch O6; spec-oil 2.5), in tonnes - none for anything but a paved road, a highway and a paving (Game.bitumenFor()) - what of it the refiners' tanks would sell and what th... |
| 10192 | `public final double prepSqFt, prepPoints, prepCost` | The foothill the order has to prepare (ET2; SitePreparation, LandManager.foothillToPrepareSqFt()), square feet; the construction points that is, owed by the order's site before its first building finishes; and its mon... |
| 10203 | `public final double worksSqFt, worksPoints, worksCost` | The cuts, viaducts and tunnels a highway or a railway order needs (ET4; RunWorks, spec-earth2-terrain 4.3): the run's land the works are priced on, square feet; the construction points they are, owed by the order's si... |
| 10204 | `public final double[] worksMix` |  |
| 10213 | `public final double bridgeLengthM, bridgePoints, bridgeCost` | The span of a long bridge order (ET6; BridgeWorks, spec-earth2-terrain 6.4): the crossing's length, metres; the construction points its deck is, owed by the order's site before its first bridge finishes, as a pad's an... |
| 10222 | `public final double deepWaterDepthM, deepWaterPoints, deepWaterCost` | The deep-water works of a floating platform or its well (DW1; Game.deepWater()): the depth of the sea the order's first unit stands in, metres (every unit of the order is priced at it); the construction points of the ... |
| 10334 | `private Fitout fitout` | The equipment the order's buildings come with (R1e, Fitout.of()): chosen at the quote, priced in its sticker and its wait, and frozen on site when the order is accepted (BuildingManager.addStack()). |
| 10348 | `public double abroadPoints, abroadShare, abroadPricePerPoint` | The order's work past the threshold (REV-FC2; BuildingManager.abroadOfOrder(), Game.abroadWork()): its points, its buildings' and the same share of its other parts', the foreign crews' share on them and what the stick... |
| 10432 | `private boolean contractsToInfer` | Set by the load path when a save carries no payers, and read once the land price is back. |
| 10448 | `private final BuildingManager.BuildersWages buildersWages` | What the builders' crews cost a point, today and at founding. |
| 10700 | `private int preparationOrders` | The foothill preparation billed over this game's life (ET2, SlopeCheck 9 and LongPlaytest's summary): the orders that carried one, the points they owed, and their money before the builders' tax (BuildQuote.prepCost). |
| 10701 | `private double preparationPointsBilled, preparationMoneyBilled` |  |
| 10756 | `private int runWorksOrders` | The cuts, viaducts and tunnels billed over this game's life (ET4, RunWorksCheck 10 and LongPlaytest's summary): the highway and railway orders that carried works, the points they owed, and their money before the build... |
| 10757 | `private double runWorksPointsBilled, runWorksMoneyBilled` |  |
| 10818 | `private double bitumenTonnes, bitumenCost, bitumenImported` | The bitumen drawn for roads since this game was founded or loaded, in tonnes, what it cost the builders and the part bought abroad (0.7.83): running totals for the checks and the playtest, never reset and not saved - ... |
| 11065 | `private double siteDrawBillable` | What the month's site draw cost the builders, as they bill it on (billableMaterial()): what the owners' escalation is struck against. |
| 11328 | `private String lastHandRefusal` | Why a demolition or a buy-out was not made, or null when it was. |
| 11816 | `private ConstructionControl.Events controlThisMonth` | This month's events, kept for the screens and the inbox: what the advance left, settled. |
| 11818 | `private double overtimePaidThisMonth` | What the treasury paid the builders this month for overtime, with their tax in it. |
| 11820 | `private double demolitionSalvageThisMonth` | What a finished demolition's material fetched this month, from the builders. |
| 12465 | `private double freshRights` | Units a month of fresh water the city may treat past what its lakes and river yield: an older city's (0.7.59). |
| 12473 | `private WaterSettled waterSettled` | The city's water as its last month settled it (SW2): what its crews' order reads, and nothing but a month's settlement moves. |
| 12593 | `private BridgeSurvey.Ground bridgeGroundForTest` |  |
| 12600 | `private java.util.HashMap<Integer, BridgeSurvey.Result> bridgeKept` | The surveys kept, one per far landmass, all under the one key below: the landmasses' version, the land's stamp, the CityLand and the harness's ground, which stamp everything a survey reads (BridgeGround). |
| 12601 | `private int bridgeKeptVersion` |  |
| 12602 | `private long bridgeKeptStamp` |  |
| 12603 | `private CityLand bridgeKeptLand` |  |
| 12604 | `private BridgeSurvey.Ground bridgeKeptTest` |  |
| 12606 | `private BridgeGround.Seeds bridgeKeptSeeds` | The seed tiles the surveys under the key read (BridgeGround.Seeds: one pass over the owned tiles for every landmass); null until the key is first read. |
| 13014 | `private final Investor government` | The city itself, as a payer. |
| 13657 | `java.util.function.BiConsumer<Auction.Bidders, Auction.Result> auctionProbeForTest` | A harness's look at every auction the city runs, a sale or only a quote, with the bidders it ran on (IssueCapCheck, ASH4-A). |
| 13875 | `private String saleHow` | How the sale being booked reads on the piece it makes or joins (Debt.getSales(), CD6): "auction", or "the rollover" while the treasury's rollover sells what falls due (issueForRollover()). |
| 14897 | `private Rollover rollover` |  |
| 14900 | `private java.util.List<String> rolloverShortNotes` | What the month's rollover sold short and did not raise (CD2), in words, for the inbox; the record of a month that has finished, not saved. |
| 14906 | `private java.util.List<String> rolloverTailNotes` | What the month's rollover paid a tail past the default cap for (D29, Filled or capped higher), in words, for the inbox; not saved. |
| 14916 | `private java.util.List<TimeSkipReport.AutoSale> autoSalesThisMonth` | Every automatic sale this month - the rollover's issues and automatic building's bonds - for the time skip's report (CD2, slice 6): a record of a month that has finished, cleared at the top of the next, not saved. |
| 17274 | `private BusinessInvestment businessInvestment` | Needed by the JavaFX sector screens. |
| 17275 | `private LandManager landManager` |  |
| 17279 | `private boolean loadingSave` | True while loadGameSave() runs initialize(), which then founds no land: the save brings its own (0.7.57). |
| 17282 | `private DemolitionLog demolitionLog` | What businesses have scrapped, so the panel can say what went and when. |
| 17283 | `private BuildLog buildLog` |  |
| 17310 | `private PopulationCohorts cohorts` |  |
| 17311 | `private FamilyModel families` |  |
| 17319 | `private Migration migration` |  |
| 17325 | `private LabourMarket labourMarket` | What labour costs. |
| 17331 | `private WantedPosts wantedPosts` | The posts the staffing gate refused for want of workers that the wage is priced on as if they were offered (LD1): see WantedPosts, and noteStaffingHold(), settleWantedPosts() and repriceLabour() below. |
| 17337 | `private Education education` | The schools. |
| 17346 | `private Health health` | How much of the workforce is off sick. |
| 17354 | `private Healthcare healthcare` | The health SERVICE - its payroll, its fees, and its cemeteries. |
| 18036 | `private Offending offending` | Who is at risk of offending, and the thefts; runs in the crime step of the month. |
| 18186 | `private TimeSkipReport skipReport` | What happened during the last fast-forward. |
| 18193 | `private HouseholdAccounts households` | The residents' own books. |
| 18202 | `private HouseholdBalance householdBalance` | What the households have saved and what they owe. |
| 18212 | `private Unemployment unemployment` | THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11). |
| 18216 | `private Sickness sickness` | Who has been sick how long, and who it kills. |
| 18220 | `private CausesOfDeath causesOfDeath` | What people die of: the causes of 1900 and how history takes them away (R0b). |
| 18224 | `private KidneyPool kidneyPool` | The people living with kidney failure, whom dialysis serves (MED5). |
| 18246 | `private Crime crime` | Crime, the police and the prisons (2026-09-11). |
| 18250 | `private double lastOrphanDeaths, lastUnhousedDeaths` | Last month's dead who were orphans, and who had no home. |
| 18363 | `private java.util.Map<String, Double> housingIncomes` | Each working cell's housing income as the month's clearing struck it, by its key (HF1, OutsideCheck): a quote's, not saved. |
| 18451 | `private double studentLoansLent, studentLoansRepaid, studentLoansWrittenOff` | Student loans the treasury lent and was repaid this month, and wrote off with graduates who left. |
| 18457 | `private double studentLoanInterest` | Interest the graduates paid the treasury on their loans this month (2026-09-21): revenue, beside the principal above. |
| 18534 | `private ForeignAccounts foreign` | The city's account with the rest of the world. |
| 18544 | `private CapitalFlows hotMoney` | Hot money, and the run on it. |
| 18550 | `private OutwardInvestment outward` | The city's own savings abroad, the mirror of the crowd above. |
| 18557 | `private Equity equity` | Who owns the city's companies. |
| 18561 | `private Exchange exchange` | Where the shares change hands, with the bank as the dealer. |
| 18569 | `private BondMarket bondMarket` | The businesses' bonds and the order book each trades on (0.7.12): who issued what, who holds it, and the rule each participant trades by. |
| 18570 | `private EstateCustody estateCustody` |  |
| 18581 | `private TreasuryFund fund` | The city's fund (0.7.14): its cash, its dial and its rescue setting, the bank's preferred offer, its rescues and the player's orders. |
| 18591 | `private VaultFloor vaultFloor` |  |
| 18635 | `private final BondMarket.Readings bondReadings` | What the bond market reads of the city, read live. |
| 18657 | `private PriceIndex priceIndex` | What a month costs a household, against founding. |
| 18675 | `private Expectations expectations` |  |
| 18838 | `private Consumption consumption` |  |
| 18839 | `private boolean consumptionLoaded` |  |
| 18869 | `private CityBasket cityBasket` | The basket per head, struck from the household statements each time the shops ask. |
| 18887 | `private WorldEconomy world` | The rest of the world, which has its own inflation. |
| 18896 | `private double[] rateHistory` | The rate a year ago, for spotting a run. |
| 18897 | `private int rateHistoryFilled` |  |
| 19007 | `private Bank bank` | The city's commercial bank - every loan in it, and every default. |
| 19023 | `private CentralBank centralBank` | The central bank - the balance sheet money is made on (0.7.0). |
| 19107 | `private double cityCapitalSpending` | What the CITY spent on buildings this month - its own capital budget. |
| 19120 | `private double monthlyMaterialImports` | Construction materials bought in from outside this month, in units. |
| 19134 | `private double monthlyMaterialImportBill` | The same imports in MONEY, at the price each was charged at. |
| 19152 | `private double carriedRentWeight` | What a save carried about next month's shopping and rent. |
| 19155 | `private double carriedOccupiedHomes` | Doors let, as the save recorded them. |
| 19157 | `private double carriedStudioWeight` | ...and the studio half of it. |
| 19159 | `private double carriedFamilyWeight` | The exact family half already saved in Real Estate's sector extras. |
| 19160 | `private double carriedRetailCapacity` |  |
| 19161 | `private double carriedRetailWant` |  |
| 19164 | `private double cityInterestPaid` | Interest the city paid this month, accumulated by InterestExpense(). |
| 19165 | `private java.util.Map<String, String> lastInvestment` |  |
| 19168 | `private java.util.Map<String, Double> sectorInvested` | What each sector spent on buildings this month, less what it sold back. |
| 19248 | `private double lastAdultMortality` | This month's adult death rate with the clinics applied. |
| 19384 | `private int monthsSinceAutosave` |  |
| 19482 | `private java.util.concurrent.ConcurrentLinkedQueue<Written> savesWritten` | Results the writer's thread has finished, waiting for the FX thread to take them: see reportSaves(). |
| 19487 | `private java.util.function.LongSupplier saveClock` | The clock the floor is measured on (nanoseconds); checks give a city their own. |
| 19491 | `private long lastAutosaveAt` | When the last autosave was asked for, on saveClock; meaningless until autosavedYet. |
| 19494 | `private boolean autosavedYet` |  |
| 19581 | `private final java.util.concurrent.atomic.AtomicInteger playerSavesInWriter` | The player's Saves handed to the writer and not yet reported back by it. |
| 20132 | `private String recordingId` | The recording's id, which names its folder under recordings/; null in a city that never recorded. |
| 20134 | `private boolean recording` | Whether "Record this city" is on. |
| 20136 | `private volatile boolean recordedSinceLoad` | False from a load or from switching on until the first month is written: that write drops the months past it (the rewind) and takes the history with it. |
| 20137 | `private volatile boolean recordingStartQueued` |  |
| 20140 | `private boolean replayCopy` | True for the throwaway copy a replay shows (markReplayCopy): it never records and never writes the player's folder. |
| 20143 | `private boolean skipping` | True while simulateMonths() runs its months: the recorder then waits for the writer rather than skipping a month. |
| 20145 | `private long recordingStartedAt` | When the recording was started, in epoch milliseconds (its meta); 0 in a city loaded from a save, whose meta is on disk already. |
| 20148 | `private final java.util.Set<Path> recordingsWaiting` | The files the recorder has handed the writer that are not yet written, by target: a task replaced while it waited is counted once, and its replacement removes it. |
| 20150 | `private final Object recordingRoom` |  |
| 20152 | `private int monthsNotRecorded` | Months the clock did not record because the writer was behind, since the city was built or loaded. |
| 20154 | `private boolean inUnrecordedRun` | True while the clock is in a run of unrecorded months: the first of a run prints one line. |
| 20157 | `private volatile long lastRecordNanos` | What the last recorded month cost the FX thread: the fill, the snapshot and the hand-over, in nanoseconds. |
| 20170 | `private int recordingTimeline` | The recording's timeline: a load or switching on starts the next (TR2's review: a task of the one before cannot end this one). |
| 20174 | `private final java.util.Set<Integer> brokenTimelines` | The timelines whose first write could not clear the old months: added on the writer's thread (Recording.monthTask), read by every recording task as it writes (submitRecording) and by recordForReplay(), which then ends... |
| 20185 | `private int recordedFromAutosave` |  |
| 20376 | `private final Game owner` |  |
| 20377 | `private final CityMap map` |  |
| 20427 | `private String skipFailure` | Why the last fast-forward stopped early, or null. |
| 20430 | `private boolean ranThrough` | The skip's completion guard (UP6b), shared by every autosave; only a new or loaded city restores it after failure. |
| 20446 | `private GameFiles.Result lastSaveResult` | What the last write attempt did. |
| 20582 | `private double foreignDebtRaisedThisMonth` |  |
| 20583 | `private double foreignPrincipalRepaidThisMonth` |  |
| 20584 | `private double foreignInterestPaidThisMonth` |  |
| 20672 | `private double cityDebtRaisedThisMonth` | WHAT THE CITY HAS SOLD ITS BANK AND THE BANK HAS NOT YET PAID FOR. |
| 20692 | `private double cityDiscountThisMonth` | Face value less cash paid, on everything the city issued this month. |
| 20693 | `private double cityPrincipalRepaidThisMonth` |  |
| 20707 | `private double cityDebtRaisedForBank` | What the treasury raised, as it stood when the month began. |
| 20708 | `private double cityDiscountForBank` |  |
| 20711 | `private double legacyDiscountDue` | A 0.7.0 save's discount on paper saved between its issue and its settle, booked whole at the settle as that save's bank would have. |
| 20728 | `private double cityPaperSettled` | What the bank handed the treasury for its paper at this month's settle. |
| 20734 | `private double bankPrincipalRepaidThisMonth` |  |
| 20772 | `private double couponsToHouseholds, principalToHouseholds, householdsBoughtPaper` | Coupons and principal paid to the households on their paper, and what they paid for it at issue - this month's, for MoneyAudit. |
| 20781 | `private double couponsToFirms, principalToFirms, firmsBoughtPaper` | ...and the businesses' (CD2, slice 4): the same three figures, for the playtest and the harness. |
| 20791 | `private double couponsToWorld, principalToWorld, worldBoughtPaper, paperBoughtFromWorld` | ...and the world's (CD2, slice 5), which are declared: its coupon (an income debit) and its principal (a financial outflow) leave the pools for abroad, what it paid at the settle (worldBoughtPaper) is a financial infl... |
| 21006 | `java.util.function.Consumer<Boolean> settleProbeForTest` | A harness's look at the households either side of their share of the settle (HoldersCheck): false before, true after. |
| 21009 | `boolean restrikeOffForTest` | HoldersCheck's twin (BK1): true books no re-strike, as main did, so the harness can hold the two cities' figures side by side. |
| 21463 | `private boolean treasuryAhead` | True from the end of a month's press until settleTreasury() in the next has settled its interest and repayment with the central bank (pressRoom()): a month's phase, not saved, since a save is between months. |
| 21466 | `private double pressRoomMet` | The room the last press met (pressRoom() at openMarketOperation()), for the checks: CentralBankCheck holds every played month's quote under it. |
| 21472 | `private HoldingsPlan pressPlanMet` | The plan the last press executed, for the checks: CentralBankCheck holds a quote's words to the face and price booked. |
| 21770 | `private double centralBankTender` | What the central bank rolls of its own this month: struck at the press (rollMaturities()), taken in the window (rollCentralBankAtIssue()). |
| 21773 | `private double centralBankRanOff` | ...and what of its own falling due runs off past its dial instead (CBK2), struck at the same press and read once by the holdings step, which counts it against a pace the player set. |
| 21776 | `private java.util.List<ParAlone> centralBankAlone` | ...and, with none of the city's term paper sold to add it on to, its par alone, quoted at the press: one issue per paper. |
| 22009 | `private double buybackToHouseholdsUnsettled, buybackAbroadUnsettled` | What a buyback between two presses paid the households and the world (the holders of a dollar bond among them), carried in the treasury's pool until the next month declares it leaving (MoneyAudit.pools()) - the shape ... |
| 22011 | `private double buybackToHouseholds, buybackAbroad` | ...and declared this month. |
| 22067 | `private double treasuryOpening` |  |
| 22068 | `private double treasuryClosing` |  |
| 22069 | `private double treasuryRaised` |  |
| 22070 | `private double treasuryRepaid` |  |
| 22071 | `private double treasurySurplus` |  |
| 22072 | `private boolean treasuryRecorded` |  |
| 22091 | `private double treasuryRaisedSoFar` | What the treasury has raised by issuing paper since the last strike, in local money - the bridge's own counter, press to press. |
| 22103 | `private double retiredGainSoFar` | The gain (below nothing, a loss) on paper the treasury has retired since the last strike, in local money - the carrying value less the price paid, counted as each buyback happens (repurchaseDebt()), press to press lik... |
| 22114 | `private double treasuryNotCash` | The part of the month's budget balance that is not cash (CD3): the discount amortised, which the budget charges and the treasury never pays, less the gain on paper retired, which the budget books and the treasury neve... |
| 22117 | `private TreasuryJournal treasuryJournal` | The named non-budget movements, this month and last. |
| 22389 | `private double[] loadedGovernmentMonth` | The government's month as the save carried it, waiting for the rebuild. |
| 22392 | `private MoneyAudit.Result lastMoneyAudit` | Last month's money-conservation residual. |
| 22395 | `private MoneyAudit.Households lastHouseholdsAudit` | Last month's households' identity, struck beside the pools' (HL1, 2026-11-11). |
| 22408 | `private double handOnPublicPay` | WHAT THE PAYERS PAID, HANDED ON AS PAID (HL2, item 4, 2026-12-10). |
| 22431 | `private double postAuditDrift` | How much moved after the audit struck, which must be nothing. |
| 22432 | `private String postAuditDriftPool` |  |
| 22433 | `private double postAuditDriftWorst` |  |
| 22499 | `private java.util.Map<String, Double> arrears` | What the treasury owes and has not paid, by line and by whom it is owed - "LINE" or "LINE:sector" - in thousands. |
| 22502 | `private double arrearsRefusedThisMonth, arrearsPaidThisMonth` | This month's arrears: refused and booked, and paid down. |
| 22505 | `private double arrearsRefusedLifetime, arrearsPaidLifetime` | Refused and paid down since founding, for the playtest's record. |
| 22513 | `private java.util.Map<String, Double> arrearsPaidTo` | This month's arrears paid down, by the sector whose till they reached (0.7.55): what its statement's arrears line reads (SectorBooks, arrearsPaid), struck at the settle and read when the month is recorded, both inside... |
| 23239 | `private long pendingWorkforce` | Set by loadGame() from the save, consumed by the next rebuildSimulationState(). |
| 25614 | `private double warrantsCutAtLoad` | The warrant shares the last load cancelled (Bank.repairWarrants()): 0 for a city saved under Bank.WARRANT_MAX_SHARE. |
| 25620 | `private double[] transferCutAtLoad` | The fund's pending transfer the last load reduced to the line (TreasuryFund.capPendingTransfer()): {due, due', toRaise, toRaise', most, base, paid}, or null. |
| 25659 | `private boolean bankAllowanceToOpen` | True between reading a save from before 0.7.8 and the end of its load: its bank's allowance is set up there. |
| 25810 | `private Denomination denomination` |  |
| 25845 | `private int moneyEpoch` | Raised by every reform: a figure drawn in an earlier epoch is in a money that has gone. |
| 25907 | `private int toldOfEpoch` | The reform the inbox last told of: one line for each reform, however many presses it refuses, early or late (REV-CUR1 delta 7, 10). |
| 25910 | `private long refusals` | Every refusal or reset under a reform, told or not: what a harness reads to see one path refused when the line already stands. |
| 26009 | `private long gatesPassed` | How many money-moving calls have passed the gate: the window's watch reads it round each input. |
| 26015 | `private long gatesRefused` | How many the gate has refused, a reform having moved the money since their gesture: MoneyReformCheck reads it, call by call. |
| 26419 | `private boolean forcedReform` |  |
| 26422 | `private boolean moneysReforming` | The automatic reform is under way: it raised the money's epoch itself, so reformCurrency() does not raise it twice. |
| 26429 | `private MoneyReform moneyReform` | The automatic reform's switch and every foreign money's unit (MoneyReform). |
| 26487 | `private int cityZerosForTest` |  |
| 26488 | `private java.util.Map<String, Double> levelsForTest` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 21 | 26470 | **type** `public class Game` |  |
| 74 | 1 | `public DecisionLog getDecisions()` | The player's decisions, oldest first (0.7.23): what the chart's flags are drawn from. |
| 85 | 1 | `public AutoBuilder getAutoBuilder()` | Automatic building (0.7.73): its settings, its log and its last pass. |
| 97 | 1 | `public StrategicReserve getReserve()` | The city's strategic reserve (0.7.85). |
| 109 | 1 | `public OldMetal getOldMetal()` | The city's old steel (0.7.123). |
| 120 | 1 | `public Ports getPorts()` | The city's ports (0.7.86). |
| 130 | 4 | `public BoatSchedule boats(java.util.List<BoatSchedule.Berth> quays)` | The month's ships (0.7.86, batch O9; BoatSchedule): the calls the ports' month billed makes, on these quays, with the lanes run away from the founding site. |
| 218 | 3 | `public Game()` |  |
| 230 | 3 | `public Game(GameFiles gameFiles)` | Lets a test point the game at a temporary folder. |
| 239 | 5 | `public Game(GameFiles gameFiles, Founding founding)` | ...founded as the player chose (0.7.10): a name, its money, a treasury, a vault and a world. |
| 246 | 5 | `private static Founding foundable(Founding founding)` | The founding, if it can found a city; otherwise why not, as an exception - the screen never offers one that cannot. |
| 260 | 3 | `static long marketSeedFor(long worldSeed)` | The seed of the D$'s market swing for a world seed (XR1; ForeignAccounts, THE FLOAT): a splitmix64 of the world seed XOR a salt. |

### A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) (lines 264-1311)

| line | len | member | says |
|---:|---:|---|---|
| 286 | 11 | `private static List<java.lang.reflect.Field> theCitysFields()` |  |
| 299 | 3 | `private Game(List<java.lang.reflect.Field> citys)` | The fields' initialisers and nothing else: what forgetTheCity() puts this game's fields back to. |
| 304 | 13 | `private void forgetTheCity()` | Puts every field that is the city's back as a new Game has it. |
| 350 | 417 | `private void buildWorld(Founding founding)` | Builds the entire simulation from nothing. |
| 768 | 12 | `public void run()` |  |
| 781 | 44 | `private void initialize()` |  |
| 828 | 4 | `static { ... }` |  |
| 836 | 3 | `public void newGame()` | A new city on the defaults, as "Found with defaults" founded one until 0.7.21; the harnesses' new game since. |
| 845 | 50 | `public void newGame(Founding choices)` | A new city, founded as the player chose on the founding screen (0.7.10). |
| 925 | 29 | `private void foundingBank()` | The city opens with a bank already standing. |
| 1011 | 11 | `private void foundingYard()` | The city opens with the builders' yard already standing (PT1-M4). |
| 1023 | 8 | `public void resumeGame()` |  |
| 1031 | 12 | `public void loadGameSave(int slot)` |  |
| 1045 | 69 | `private void restorePrepared(int slot, SaveConversions.Prepared prepared, BuildingsTemplate[] validationCatalogue)` | The complete restore, shared with the isolated validation before the active city is changed. |
| 1123 | 6 | `public GameFiles.Result saveGame(int slot, String slotName)` | Returns what actually happened rather than announcing success regardless. |
| 1131 | 4 | `public GameFiles.Result saveGame(int slot)` | Saves to a slot, keeping whatever name that slot already carried. |
| 1146 | 1 | `public boolean isRunning()` | True once a city exists to go back to. |
| 1148 | 6 | `public void toggleQuit()` |  |
| 1160 | 3 | `public void saveForQuit()` | The quit's autosave (UP1): asked for, and on disk when this returns - System.exit does not wait for the writer's thread, so quitting waits for it here. |
| 1169 | 3 | `public void saveForClose()` | The window's close autosave (UP6; Jerus, 2026-10-23, on UP1's star 1: "Yes, autosave on close"): Quit's, under its own name, and on disk when this returns unless a broken skip has suspended autosaves. |
| 1174 | 4 | `private void saveForExit(String reason)` | Both exits keep the skip's return point when its last month stopped part-way (UP6b). |
| 1186 | 1 | `public String getLoadFailure()` |  |
| 1188 | 7 | `public void toggleGraphs()` |  |
| 1195 | 5 | `public void toggleReports()` |  |
| 1201 | 3 | `public void toggleNextMonth()` |  |
| 1209 | 11 | `private void ourMonth()` | A month, whatever it keeps in words written in this city's money and not in the one the window shows (Currency.using(), UX8). |
| 1222 | 1 | `SimulationEngine getSimulationEngineForTest()` | The month's spine, for CalendarCheck: it must not move the calendar itself - the press does. |
| 1224 | 3 | `public int getMonth()` |  |
| 1234 | 4 | `void moneyHearsTheMonth()` | Canada's gold years (R0f; OP1 call 2: history's regime, not a lever) at founding, both halves of the month, and after the saved books return: a city founded the 1900 way hears its month, so the dollar goes on gold at ... |
| 1245 | 14 | `private void policyHearsTheMonth()` | Tells the dollar its gold years (moneyHearsTheMonth()), the households what a pensioner is paid, and the sectors the 1900 forms their unfitted buildings leave (R1; EquipmentForms): the one place the three callers (fou... |
| 1265 | 3 | `private void bankHearsTheRule()` | Tells the bank which capital rule stands (R6f, L8; Bank, BASEL III IS A DATE): the conservation buffer from the month L8 is known, the minimum alone before it; today's rule in a city founded the default way, which kno... |
| 1275 | 1 | `public double getLicenceFee(int templateId)` |  |
| 1277 | 1 | `java.util.Map<Integer, Double> licenceFeesForSave()` |  |
| 1280 | 7 | `void restoreLicenceFees(java.util.Map<Integer, Double> saved)` | Publish a complete capture or restore its saved memo; it is a cost reading, never a second payment. |
| 1292 | 1 | `public double getPublicIpPending()` | The licence the city's own works accrued this month, to be paid at the next strike (R2c-P). |
| 1295 | 1 | `public double getPublicIpPaid()` | The licence the city's own works were paid out of the treasury at the last strike (R2c-P). |
| 1298 | 4 | `public void restorePublicLicences(double pending, double paid)` | Restores the public works' licence bill from a save (R2c-P): a figure that is not finite and not below 0 reads 0, as an old save's does. |
| 1304 | 1 | `public Recipes getRecipes()` | The recipes' driver, for the harnesses and the screens that read which way each template runs (R1c). |
| 1310 | 1 | `public EquipmentForms getEquipmentForms()` | The 1900 forms' driver, for the harnesses that read which shares the counts hold (R1). |

### THE CITY FOUNDED THE 1900 WAY, AND WHAT A NEW BUILDING COMES WITH (R1b, 2026-11-05; docs/studies/research-design.md 2... (lines 1312-1338)

| line | len | member | says |
|---:|---:|---|---|
| 1320 | 1 | `public boolean foundedUnfitted()` | Whether the city was founded the 1900 way, its buildings' equipment unfitted (R1b; Founding.isUnfitted()): the founding screen's "1900" chip and the playtest's flag since R1d. |
| 1329 | 9 | `void unfitTheFounding()` | Every building standing without every piece of equipment its template carries, and the forms set from it, so that the first month opens on them (R1b): on every stack, each piece's unfitted count is the stack. |

### THE FOUNDERS' GOLD (FB14, 2026-11-20; GD3-F, spec-gold-money 4.3) (lines 1339-1450)

| line | len | member | says |
|---:|---:|---|---|
| 1354 | 27 | `void foundOnGold()` |  |
| 1390 | 4 | `private void layTheLadder(boolean atFounding)` | The wage ladder a city founded the 1900 way is paid on (R0d; research-1900 5.2): 1901's, the census's, about a quarter of today's real wage, on the labour market (its ratios, the minimum wage's bounds), the population... |
| 1400 | 15 | `void layTheLadder(WageLadder ladder, boolean atFounding)` | The same, on a ladder named rather than the founding's: package-private so that a harness whose premise is not the wages can found its 1900 city on today's ladder (PrizeCheck's lab villages, R0d ★7: an investors' orde... |
| 1430 | 20 | `void fitWhatFinished(java.util.List<BuildingManager.Completion> finished)` | What a new building comes with (R1b; research-design 2.2 step 6): since R1e, what its order froze. |

### THE FITTING ORDERED, PAID, BOUGHT AND WORKED (R1b, 2026-11-05; docs/studies/research-design.md 2.2 step 5) (lines 1451-1476)

| line | len | member | says |
|---:|---:|---|---|
| 1465 | 1 | `public Fittings getFittings()` | The fittings on site, for the order's rule, the screens and the harnesses (R1b). |
| 1475 | 1 | `public Research getResearch()` | The city's research, for the planners' and the screens' reading of what is known, and for the harnesses (R3). |

### THE CITY'S RESEARCH IN THE MONTH (R3, 2026-11-06; docs/studies/research-design.md 5.1, 5.2) (lines 1477-1826)

| line | len | member | says |
|---:|---:|---|---|
| 1494 | 20 | `java.util.EnumMap<ResearchCatalog.Field, Double> researchStaff(double[] fill)` | The university-band staff of the standing schools by field (R3): each school's UNIV_* jobs times the stack's standing quantity, split over the fields as Research.staffByField() says. |
| 1519 | 7 | `java.util.EnumMap<ResearchCatalog.Field, Double> foundingFaculty()` | The founding faculty by field (EDU2; FoundingSchools): split as a University's staff are, and whole whatever the fill, for nobody is on the payroll for it. |
| 1528 | 8 | `private void strikeResearchPosts()` | The posts the month's grants buy are struck at the top of the month (nextMonth()), after the demolitions ordered close (closeDemolished(): a school pulled down gives no room), at the wages the labour market has now. |
| 1540 | 1 | `public double[] getResearchFill()` |  |
| 1550 | 1 | `public double getPrizePaid()` | The prize the treasury paid the Research Labs this month, which Business Services' till received in full (R4). |
| 1553 | 4 | `public BuildingsTemplate labTemplate(ResearchCatalog.Field f)` | The Research Lab template of a field (R4): the building whose getResearches() is the field, or null for a catalogue without one. |
| 1559 | 5 | `public long labsStanding(ResearchCatalog.Field f)` | The Research Labs of a field standing: the quantity of every stack whose template researches it, several stacks adding up (R4). |
| 1566 | 5 | `public long labsOnSite(ResearchCatalog.Field f)` | The Research Labs of a field on site, not yet standing (R4). |
| 1573 | 5 | `private void addResearchPosts(long[] jobs)` | Adds the jobs the month's research posts are to `jobs`, by JobType ordinal: a city with none held adds nothing (getJobs(), refreshJobs() and the load path's rebuild all count the posts through here). |
| 1585 | 15 | `private void settleResearchBill(double[] fill)` | What the posts cost this month, struck beside the schools' bill at the same wages and fill (R3; advanceDemographics()): the pay of the filled posts, and the laboratories' other costs on top of it (Research.bill() less... |
| 1607 | 19 | `private void workTheResearch(double[] fill)` | The research's month (R3), after the schools' (their staff are the faculty): the researchers the faculty and the filled posts give each field work the open problems in a city founded the 1900 way, and have nothing to ... |
| 1632 | 4 | `private void hearTheFinds()` | What the month's finds change at once (R6f review, REV-R6f P1 and P2): a row found this month is known all of it (Research.known()), so the bank hears its capital rule again and the sickness its medicine, at the cover... |
| 1642 | 3 | `public boolean knows(BuildingsTemplate t)` | Whether a building is known in this city this month (R3): history's month for its "since", or the month the city found its code. |
| 1647 | 3 | `public MedicalRows medicalRows()` | The medical rows this city knows (R2f): its research in a city founded the 1900 way, MedicalRows.TODAY in any other. |
| 1652 | 10 | `private double fittingSupplierRate(Good good)` | The suppliers' sales tax credited on a local draw, weighted exactly as Markets.draw() divides their stock (R1d). |
| 1664 | 8 | `public double quoteFitting(Equipment piece)` | A fitting's exact goods and work quote, including builders' sales tax and their suppliers' input credits (R1d). |
| 1685 | 51 | `public String fit(Investor payer, BuildingsStacks stack, Equipment piece)` | Orders the fitting of ONE building of `stack` with `piece`, for `payer` (R1b): refuses with the reason in words and nothing drawn or paid, or returns null once it is ordered. |
| 1742 | 10 | `public String fitForCity(BuildingsTemplate t, String pieceId)` | The player's Fit (R1b): the city pays for ONE building of the template to be fitted with the piece, whatever its verdict says (it is the player's money), through fit(); more than one may be on site at a time. |
| 1754 | 3 | `private int buildingOutputAfterRepairs()` | What the builders have left of the month after the repairs, before the fittings (R1b): getBuildingOutput() as it was. |
| 1759 | 3 | `private int fittingPoints(int afterRepairs)` | The points of the builders' month the fittings on site take: what they owe, rounded up to a whole point, never more than `afterRepairs`. |
| 1774 | 15 | `public int workTheFittings()` | THE FITTINGS WORKED, and the sites' output struck (R1b; SimulationEngine.simulateMonth(), where it stands in place of getBuildingOutput()): the builders' crews work the fittings on site after the repairs and before th... |
| 1795 | 8 | `private void considerFitting(BusinessInvestment.Decision decision, Investor payer, String slot)` | What a fitting makes of a sector's month in the round (R1b): the choice between its next building and its best fitting is EquipmentFit.choose(); a decision with a piece is sent here from consider(). |
| 1808 | 4 | `public boolean setMinimumWage(double value)` | The player's hand on the minimum-wage dial, the Policy screen's way in: open from the founding (OP1; R0 refused it until 1918). |
| 1814 | 4 | `public boolean setFloorTie(LabourMarket.FloorTie tie, double share)` | What the floor is tied to (WG1), open with the dial. |
| 1820 | 4 | `public boolean setMinimumWageAdjustment(double share)` | The player's nudge on the floor, open with the dial. |
| 1824 | 3 | `public double getCash()` |  |

### THE FOUNDING RESERVE (2026-09-21) (lines 1827-1883)

### THE FOUNDING RECORD (0.7.10) (lines 1884-1925)

| line | len | member | says |
|---:|---:|---|---|
| 1902 | 3 | `public Founding getFounding()` | How this city was founded. |
| 1907 | 15 | `public synchronized Nations getNations()` | The nations beyond the city on this founding's path and seed, from the game's world file; null where the file is not here. |

### THE WORLD MARKET (WN3, 2026-10-28; docs/studies/spec-nations.md 4, 6 and D28) (lines 1926-2177)

| line | len | member | says |
|---:|---:|---|---|
| 1977 | 16 | `public void playOnLiterals()` | This city plays on the goods' literals, as a city with no world file does, whatever file is there: no market is built or restored, and the markets keep the literal band (WN3). |
| 1995 | 1 | `public boolean isOnLiterals()` | Whether playOnLiterals() was called. |
| 2001 | 1 | `public WorldMarket getWorldMarket()` | The world market of this city, or null where there is no world file (the city then plays on the goods' literals) or it has not been built yet: the first month builds it, a load builds it. |
| 2004 | 4 | `public PartnerTrade.Snapshot getPartnerTrade()` | The city's trade by partner as of the last month tallied - a whole, immutable snapshot, safe from any thread; null with no market. |
| 2010 | 4 | `public TradeLanes.Feed getTradeFeed()` | The map's feed over the city's trade by partner: last month's and the year to date (the snapshot is the feed); TradeLanes.Feed.NONE with no market. |
| 2016 | 1 | `PartnerTrade partnerTradeForTest()` | For a harness: the live record behind the snapshot (its history, its state), or null. |
| 2019 | 4 | `private boolean hasBerth()` | Whether any sea terminal stands: the berth the market gives the city a sea leg by. |
| 2029 | 48 | `private WorldMarket ensureWorldMarket()` | The market of this city, built the first time it is asked (once a city): over the world file, the nations on this founding's path and seed, the city at its site - an Earth city at its spot, a generated world's at the ... |
| 2082 | 31 | `private void strikeTheWorldMarket()` | Steps 1 and 2 of the month (startOfMonthUpdate(), right after the world's price level and the exchange rate): the January solve when the year has turned, and the band of every good from last month's trade. |
| 2119 | 25 | `private void tallyThePartners()` | Step 3: the month's trade with the world split to the nations (PartnerTrade.tally()), from the month's own fills - the clearing's and every draw, with the world as the other side - at the prices they were struck at, i... |
| 2151 | 26 | `private void restoreWorldMarket(DataSave loaded)` | A load's half of the market (the load path, after the buildings are back): built where a file is there, the berth read, the solved state put back as saved (WorldMarket.restore() - not solved again), and the trade by p... |

### THE WORLD'S MONEYS IN THE MONTH (WN4, 2026-10-30; docs/studies/spec-exchange-rates.md 3.5 and 3.7) (lines 2178-2640)

| line | len | member | says |
|---:|---:|---|---|
| 2227 | 1 | `public WorldMoneys getWorldMoneys()` | The world's moneys of this city, or null where there is no world file or the market was not built (the D$ then feels no world). |
| 2233 | 1 | `public PolicyRates getPolicyRates()` | The policy rates of the eight central banks, or null where the world's moneys are null. |
| 2245 | 4 | `void quietTheWorldForTheD()` | The D$ of this city is not reached by the world: it is handed zeros and no terms of trade, so it moves to the bit as it did before the world's moneys (WN4), while the moneys are built, stepped, saved and charted as ever. |
| 2251 | 10 | `private WorldMoneys buildWorldMoneys(Path file, Nations beyond, WorldMarket.Base base, int nationCount)` | The moneys over the world file and the nations of this founding's path, with each nation's commodity share of exports from the market's base; null, and a line, if they will not build. |
| 2263 | 9 | `private PolicyRates buildPolicyRates(WorldMoneys moneys)` | The eight central banks' policy rates over these moneys, standing in the first January (Nations.FIRST_YEAR); null, and a line, if they will not build (the city then reads the constant world rate). |
| 2278 | 8 | `private void handTheUsRate()` | THE US'S RATE TO THE CITY (XR4): the US's policy rate is the world's price of money to the DebtManager (worldRate()); the constant (DebtManager.WORLD_BASE_RATE) where there are no policy rates, or where the city's wor... |
| 2288 | 3 | `private static double valueMove(double before, double after)` | A money's value against the US$ in a month, a fraction: its rate before over its rate after, less one (a rate is units to the dollar, so a falling rate is a rising money). |
| 2299 | 43 | `private void stepTheWorldMoneys(WorldMarket market, boolean solved, int year)` | Steps the moneys to the month the city is in (strikeTheWorldMarket(), after the January solve): each month in turn, handing the market's terms of trade in the January it solved and null in every other month. |
| 2344 | 5 | `private void stepThePolicyRates(int target)` | Steps the eight banks' policy rates, each month in turn, to month index target (WorldMoneys.monthIndex); none ahead of it are stepped back. |
| 2356 | 24 | `private void handTheMoneysToTheVault()` | THE MONEYS TO THE VAULT (WN4, right after the step, before anything buys or sells): the eight's US$ per unit - 1 / rate(code), NaN for a money with no rate this month - and, as the ninth, gold's US$ an ounce (GD2: Gol... |
| 2388 | 12 | `private void takeTheDollarsGoldDates()` | THE US$'S GOLD DATES (GD3, spec-gold-money 4.3), right after the moneys are handed to the vault: a city on Gold has a decision opened in the month the US$ left gold (April 1933, GoldPrice.FLOAT_START), in the month it... |
| 2404 | 9 | `private synchronized GoldPrice goldPrice()` |  |
| 2415 | 3 | `public double goldUsdPerOunce(int month)` | Gold's price in a month, US$ a troy ounce (GoldPrice): the month is an index as the moneys' are, months since January of Nations.FIRST_YEAR (WorldMoneys.monthIndex). |
| 2423 | 8 | `static double priceOrNaN(GoldPrice gold, int month)` | Gold's price in a month, or NaN where there is none (GD2's review, finding 1): no price (null), a month before the calendar, or a world whose US price level is not positive and finite (GoldPrice.level() throws Illegal... |
| 2433 | 6 | `public double getGoldMove()` | Gold's move against the US$ in the last month, at the month the vault's rates stand at: its price over last month's, less one (a rise is +, as VaultView.move's). |
| 2441 | 4 | `private double worldRiskOffLevel()` | The risk-off level the carry and the hot money are told this month (XR4): the moneys' own, 0 with no moneys or a world quieted for the D$. |
| 2450 | 5 | `private double[] tradeSharesByMoney(WorldMoneys moneys)` | The city's trade by money (MATCH_TRADE): each partner nation's exports plus imports with the city over the last finished year (PartnerTrade's history), else the year to date, else none - all US$ - mapped to the eight ... |
| 2461 | 27 | `private double[] tradeByNation()` | The city's trade with each nation: exports plus imports over the last finished year (PartnerTrade's history), else the year to date, else nothing (all zero); weight[n] for nation n, 1-based, index 0 unused, in thousan... |
| 2493 | 11 | `static double[] tradeSharesByMoney(WorldMoneys moneys, Nations beyond, int year, double[] weight)` | The eight's shares of a trade given by nation (weight[n] for nation n, 1-based, index 0 unused), summing to 1 - or all zero with no weight: each nation's money mapped to the eight by eightOf(). |
| 2510 | 9 | `static int eightOf(WorldMoneys moneys, String code)` | Which of the eight a money stands in for in the city's trade: itself if it is one of them; else the money it is pegged to or uses, followed through the chain (WorldMoneys.pegAnchor) if that is one of them; else the US... |
| 2527 | 24 | `private double cityExportPriceLevel(int year)` | The city's export-weighted ln world price of what it sells, each good against its normal (WN4, the D$'s terms of trade): for each good, its share of the value the city sold abroad in the last finished year (PartnerTra... |
| 2553 | 4 | `private static int goodNumber(Nations beyond, Good good)` | The number the file gives a good (1..goodCount(): its key is the Good constant's name), 0 for one the file does not price. |
| 2562 | 6 | `private void handTheWorldToTheD()` | What the world is this month, handed to the D$ right before its reprice: the moneys' dollar cycle and risk-off level and the hot money held; zeros with no moneys, and then the D$ is what it was. |
| 2570 | 16 | `private void noteTheWorldMoneys(double rateBeforeReprice)` | The log's lines about the world, after the reprice: money running to safety abroad (with where the city's money went in it) and the world pegs that broke. |
| 2591 | 18 | `private void restoreWorldMoneys(DataSave loaded)` | A load's half of the moneys (restoreWorldMarket()): the saved state put back where it fits this world file, else the moneys stand at the first January (Nations.FIRST_YEAR) and are caught up to the city's month with no... |
| 2615 | 25 | `private void restorePolicyRates(DataSave loaded)` | A load's half of the policy rates (restoreWorldMarket(), after the moneys): the saved state put back where it fits, else the rates are rebuilt by stepping from the first January (Nations.FIRST_YEAR) to the city's mont... |

### THE REAL US DOLLAR (WN4, D29; RealDollar, docs/studies/spec-exchange-rates.md 3.9) (lines 2641-2743)

| line | len | member | says |
|---:|---:|---|---|
| 2656 | 3 | `public double dollarsPer2015Usd()` | What a real 2015 US$ costs in D$ now: the rate (D$ per US$) times the US$'s price level since founding (RealDollar.dollarsPer2015Usd); the rate at founding. |
| 2661 | 4 | `public double struckFromRate()` | How far the D$ the goods are struck at (EconomyManager.getStruckRate(), AN1) sits from today's D$: the struck rate over the D$, less one - below nothing while the goods trail a D$ that has weakened, above while they t... |
| 2670 | 4 | `public double realGdp2015Usd()` | The last finished month's GDP in real 2015 US$: the month's GDP over the city's price index (YearBook.realGdp's division) over the founding's rate in today's money (RealDollar.realGdp2015Usd). |
| 2679 | 1 | `public double realGdp2015UsdYear()` | The city's GDP in real 2015 US$ a year, in whole US$: the last finished month's (realGdp2015Usd(), thousands) at that month's pace, times 12 and 1,000. |
| 2690 | 7 | `public double realEffectiveRate()` | The D$'s real effective rate, 100 at founding (RealDollar.realEffectiveRate): the weights are the city's trade with each nation over the last finished year, else the year to date, else the US alone. |
| 2704 | 25 | `public List<RealDollar.Weighed> realEffectivePartners()` | The partners the real effective rate weighs (WN5b), in nation order: every nation the city traded with over the last finished year (else the year to date) whose money, rate and prices are all there to weigh (RealDolla... |
| 2731 | 1 | `public long getWorldSeed()` | The seed of the world this city stands on (0.7.56): chosen at founding, or derived from an older save. |
| 2739 | 1 | `public World getWorld()` | The world this city stands on (0.7.56): its terrain, its founding site and river, its fields of ore and oil. |
| 2742 | 1 | `public CityLand getCityLand()` | The city's land on the world (0.7.57): its centre and every purchase since, whole blocks of a grid since 0.7.67 (CityLand). |

### THE CITY MAP (0.7.60, batch J3; the project's spec-land.md 2.5) (lines 2744-2926)

| line | len | member | says |
|---:|---:|---|---|
| 2772 | 5 | `static AutoCloseable testingMapRead(Runnable read)` | Exercise optional map exhaustion without exhausting the check JVM. |
| 2784 | 9 | **type** `private record PendingMap(byte[] bytes, long stamp, int month)` |  |
| 2785 | 1 | `{ ... }` _(in Game.PendingMap)_ |  |
| 2786 | 1 | `public byte[] bytes()` _(in Game.PendingMap)_ |  |
| 2787 | 5 | `CityMap read(CityLand land, java.util.function.Function<Resource, double[]> remaining, BuildingVisual.Type[] types, Landmasses....` _(in Game.PendingMap)_ |  |
| 2795 | 15 | `private boolean restorePendingMap()` | Consumes the optional source once; failure leaves drawing to an explicit map request. |
| 2815 | 20 | `public CityMap getCityMap()` | The city map: drawn canonically the first time it is asked for, then kept up month by month. |
| 2850 | 49 | `CityMap.AtSea mapAtSea()` | The oil at sea as the map draws it (0.7.97, batch O13; CityMap's THE OIL AT SEA, docs/studies/spec-oil.md 2.12): each platform's jacket in the middle of the sea sites its slots hold on its field - the platforms on a f... |
| 2911 | 6 | `CityMap.RailPicture mapRail()` | The railway as the map draws its yard (0.8.1, batch FR0; CityMap's railPicture, spec-freight 4.3): whether the railway carries goods, and the share of its track's wagon sets the fleet has standing. |
| 2919 | 4 | `private static Deposit seaFieldOf(List<LandManager.SeaField> fields, int cell, int index)` | A sea field in the list by its world cell and index, or null. |
| 2925 | 1 | `public boolean hasCityMap()` | Whether the city map has been drawn: a city never asked for it has none, and its months pay nothing for it. |

### THE FIRST DRAW, AWAY FROM THE SCREEN (0.7.61, batch J4) (lines 2927-3128)

| line | len | member | says |
|---:|---:|---|---|
| 2952 | 53 | **type** `public static final class MapDraft` | A map to be drawn away from the screen's thread: the city's land, remains and counts as they stood, copied. |
| 2968 | 12 | `private MapDraft(Game game)` _(in Game.MapDraft)_ |  |
| 2982 | 13 | `public void draw()` _(in Game.MapDraft)_ | Draws the map on the copy: any thread, once. |
| 2997 | 1 | `public boolean drawn()` _(in Game.MapDraft)_ | Whether it has been drawn. |
| 3000 | 1 | `CityMap map()` _(in Game.MapDraft)_ | The map drawn, or null: a harness's (MapCheck 7). |
| 3003 | 1 | `public Game game()` _(in Game.MapDraft)_ | The game it was taken from. |
| 3007 | 3 | `public MapDraft mapDraft()` | A draft of the city's map, for drawing away from the screen's thread; null when the map is drawn already. |
| 3018 | 25 | `public boolean adoptMap(MapDraft draft)` | Keeps a drawn draft as the city's map, bound to its own land and kept up to the month (reconcile()), and says whether it is the city's map now. |
| 3045 | 1 | `public int getMapFailures()` | How many months the map failed to keep up and was dropped. |
| 3048 | 1 | `public BuildingVisual.Type[] getMapTypes()` | The building types as the map draws them, by id. |
| 3051 | 7 | `public long[] getMapCounts()` | Every type's standing count, by id: what the map's districts sum to. |
| 3060 | 4 | `private CityMap drawMap()` | The map drawn canonically from the city as it stands. |
| 3072 | 19 | `private void reconcileMap()` | The month's change placed on the map (CityMap.reconcile()), after the month's construction and demolitions; the land drawn again (a restatement) draws the map again. |
| 3093 | 1 | `public String getCityName()` | The city's name. |
| 3096 | 1 | `public Currency getCurrency()` | The city's money: its name, code and symbols. |
| 3099 | 1 | `public double getFoundingCash()` | The treasury this city was founded with, in thousands. |
| 3102 | 1 | `public double getFoundingReserveUsd()` | The vault this city was founded with, in thousands of US dollars - what the founders' note says they left. |
| 3105 | 9 | `private java.util.List<BuildingsTemplate> catalogue()` | The catalogue the founding is priced over: this city's, or the file's own before any city has loaded one. |
| 3123 | 5 | `public Founding.Buys whatItBuys(double cash, double reserveUsd)` | What a founding of this treasury and vault buys, at a new city's invoices over the catalogue - the founding screen's line under each preset until 0.7.20, when the screen stopped saying what the money buys; NewGameChec... |

### THE CONSTRUCTION SUBSIDY - removed in 0.7.1 (lines 3129-3151)

### STANDING POLICY: NEVER LET THIS SECTOR SHRINK (lines 3152-3385)

| line | len | member | says |
|---:|---:|---|---|
| 3190 | 1 | `public boolean isAutoSubsidised(Sector sector)` |  |
| 3191 | 1 | `public boolean isAutoSubsidised(String key)` |  |
| 3193 | 1 | `public void setAutoSubsidised(Sector sector, boolean on)` |  |
| 3194 | 9 | `public void setAutoSubsidised(String key, boolean on)` |  |
| 3205 | 1 | `public double getSubsidyPaid(Sector sector)` | What this sector was paid this month. |
| 3206 | 1 | `public double getSubsidyPaid(String key)` |  |
| 3209 | 3 | `public double getPrizePaidTo(String key)` | What the treasury paid this sector this month of the research prizes (R4): the month's prizePaid for Business Services, whose Research Labs earned it; 0 for every other. |
| 3213 | 5 | `public double getTotalSubsidyPaid()` |  |
| 3220 | 5 | `public java.util.List<String> getSubsidisedSectors()` | The protected sectors, by name, for the save. |
| 3233 | 3 | `double subsidiseForTest(Sector sector, double netIncome)` | One subsidy payment against a stated loss, for PolicyCheck. |
| 3236 | 3 | `double subsidiseForTest(String key, double netIncome)` |  |
| 3241 | 4 | `void flowsForTest(String key, double subsidy, double repairs)` | The month's subsidy to a sector and the city's share of the repairs put at stated figures, for MoneyReformCheck's reform to scale. |
| 3261 | 3 | `void setCashForTest(double amount)` | Puts the treasury at a stated figure, for a fixture that needs to CAUSE a condition rather than wait for one. |
| 3271 | 27 | `private double paySubsidyIfOwed(Sector sector, double netIncome)` | Tops a protected sector up to break-even. |
| 3306 | 3 | `public double getSubsidisedCapacity()` | Construction capacity the current subsidy keeps alive. |
| 3323 | 5 | `public double protectedConstructionCapacity()` | Construction capacity the standing policy keeps alive. |
| 3339 | 5 | `public double getIncome()` | EARNED (0.7.31's name for it): the tax take less the running programmes, plus the utilities' net, at today's dials - the header's "+$X earned a month". |
| 3345 | 3 | `public double getEnergyRatio()` | Read-only passthrough for the city overview panel. |
| 3349 | 3 | `public double getWaterRatio()` |  |
| 3353 | 3 | `public double getRoadRatio()` |  |
| 3358 | 3 | `public Sectors getSectors()` | Every sector, in the registry's order. |
| 3363 | 3 | `public Markets getMarkets()` | Every goods market. |
| 3368 | 3 | `public InfrastructureManager getInfrastructureManager()` | The road network itself, for the infrastructure screen. |
| 3372 | 3 | `public LandManager getLandManager()` |  |
| 3377 | 8 | `public boolean buyLandBlock()` | Buys the cheapest plot on offer, if the city can afford it. |

### LAND IS BOUGHT IN DOLLARS (0.7.6) (lines 3386-3524)

| line | len | member | says |
|---:|---:|---|---|
| 3427 | 1 | `public boolean isLandPaidFromVault()` | True when land is paid for out of the vault; false - the default - converts cash. |
| 3430 | 6 | `public void setLandPaidFromVault(boolean fromVault)` | The land office's toggle, applied at once to the next purchase. |
| 3445 | 3 | `public boolean buyLandParcel(int parcelId)` | Buys one specific listed plot - the land office screen's action - in US dollars at today's rate, paid the way the toggle says. |
| 3449 | 75 | `private boolean buyLandParcel(int parcelId, boolean deferSiteSummaries)` |  |

### THE NATIONS THAT SELL THE LAND (WN5, 2026-11-01; docs/studies/spec-nations.md 6.2-6.4) (lines 3525-3720)

| line | len | member | says |
|---:|---:|---|---|
| 3561 | 9 | `private static synchronized WorldData landFile(Path path) throws IOException` |  |
| 3575 | 20 | `private LandSellers landSellers()` | The nations that sell this city's ground, built once and kept: null when the city plays on the literals, when the world file is not here, when its world is not the Earth, and (with one line) when they would not build. |
| 3597 | 1 | `public LandSellers getLandSellers()` | The nations that sell the city's ground, or null where none does (a generated world, no world file, the literals). |
| 3600 | 5 | `private void handLandSellers()` | Hands the land office the nations that sell its ground, before the offers are listed or restored (LandMarket.setSellers()). |
| 3607 | 9 | `private String moneyOf(int nation)` | The ISO code of the money a nation uses this month (the path's), or null where it is not known. |
| 3618 | 16 | `private int landNationCount()` | How many nations the world file names, for the tally of what was bought from whom; 0 for no file (and on the literals). |
| 3636 | 3 | `public int landSellerCount()` | How many nations the tally of the land bought counts: the world file's, 0 where there is no file. |
| 3641 | 3 | `public double getLandBoughtKm2(int nation)` | What the city has bought from a nation since founding, in square kilometres (0 for index 0, a purchase with no seller named, the host's on a generated world; 0 for a nation it has bought nothing from and for a number ... |
| 3646 | 3 | `public double getLandBoughtUsd(int nation)` | ...and what it paid them, in thousands of US dollars. |
| 3651 | 4 | `void setLandBoughtForTest(double[] km2, double[] usd)` | Harnesses only (WN5): the tally of what was bought from whom, set by hand (a nation count + 1 long each, or null for nothing bought). |
| 3657 | 18 | `private void tallyLandBought(LandParcel parcel, List<LandParcel.Sale> sold)` | A purchase added to the tally: each part to its seller, a purchase with no seller named (or a seller the tally does not count) to index 0. |
| 3677 | 11 | `private void restoreLandBought(DataSave loaded)` | The tally as a save read it: kept only when both rows are the file's nation count + 1 long, else nothing bought (zeros). |
| 3696 | 3 | `private String soldByWords(List<LandParcel.Sale> sold)` | "Sold by United States (62%, US$1.3M) and Canada (38%, C$1.1M)." - each part's share of the offer's area and its price in its own money at today's rate (WorldMoneys.rate(); in US$ where the moneys are not built or the... |
| 3701 | 9 | `private String inSellersMoney(LandParcel.Sale s)` | A part's price in the seller's own money at today's rate: "C$1.1M", "MXN 2.3M"; in US$ where the money or its rate is not known. |
| 3713 | 1 | `private String usdWords(double thousands)` | CUR1: a sentence the city keeps is written in its day's units, so the founding dollar the model keeps is said in today's (MoneyReform). |
| 3716 | 1 | `private String usdPaid(double thousands)` | ...what one plot was paid for with, a price (Formats.usdPrice()): "US$948,454". |
| 3719 | 1 | `private String localPaid(double thousands)` | ...and what went for it in thousands of its own money, a price too: "$72.0M", "$948,454". |

### AN ORDER PAID FROM ITS OWN BOND'S PROCEEDS (OA1, 2026-11-25) (lines 3721-3743)

| line | len | member | says |
|---:|---:|---|---|
| 3740 | 3 | `void allowProceeds(double under)` | Lets the order AutoBuilder places next draw `under` past the cash, its bond's proceeds the month's bills drew (OA1); 0 clears it. |

### AN ORDER PAID ON THE OVERDRAFT (UX16, 2026-12-03) (lines 3744-3805)

| line | len | member | says |
|---:|---:|---|---|
| 3757 | 3 | `public double overdraftUnder()` | How far an order the player pays on the overdraft may take the cash under (UX16): the central bank's headroom, none once its ceiling has bound or arrears are owed. |
| 3762 | 3 | `public double overdraftRoom()` | The room left on the overdraft for an order (UX16): what the headroom has left after the overdraft the treasury already runs; discretionaryRoom() past the cash. |
| 3767 | 3 | `public double overdraftDrawn(double invoice)` | What an order of this invoice would add to the overdraft (UX16): its invoice past what cash there is. |
| 3777 | 9 | `public<T> T onTheOverdraft(double invoice, java.util.function.Supplier<T> order)` | Runs the player's order on the overdraft (UX16): `order` places as it always does, the cash let under for it alone by what an order of `invoice` takes it under - so the overdraft grows by the figure its card shows (ov... |
| 3795 | 5 | `private double landPayable(LandParcel parcel)` | The most the city can pay for this parcel today, in local money: its cash, and - paying from the vault - the vault's part of the parcel at today's rate. |
| 3802 | 3 | `public boolean canAffordParcel(LandParcel parcel)` | Whether buyLandParcel() would buy this parcel today, paid the way the toggle says - what the land office colours a plot's price by (red when not, since 0.7.26 the only verdict on it); since 0.7.13 its button asks land... |

### WHEN THE CITY IS SHORT, AND SEVERAL AT ONCE (0.7.13) (lines 3806-3998)

| line | len | member | says |
|---:|---:|---|---|
| 3839 | 5 | `public java.util.List<LandParcel> landShelf()` | The offers standing in the land office's order: cheapest ground first, per square foot of dry ground in US dollars (0.7.57: all forty) - the top-left card first. |
| 3846 | 8 | `public java.util.List<Integer> nextLandParcels(int n)` | The first n plots of landShelf(), by id: what "Buy the next N plots" buys. |
| 3856 | 8 | `public double landPriceUsd(java.util.List<Integer> ids)` | What these plots are listed at together, in US dollars; an id not on offer counts nothing. |
| 3866 | 8 | `public double landPriceLocal(java.util.List<Integer> ids)` | ...and what that is in local money at today's rate - what converting pays. |
| 3881 | 3 | `public double landCashGap(java.util.List<Integer> ids)` | Converting: what the treasury's cash is short of these plots' local price, never below nothing - an overdraft included, as the build screen's buildFundingGap() counts it, so a loan of this much leaves the cash buyLand... |
| 3886 | 11 | `public java.util.List<Integer> landCovered(java.util.List<Integer> ids)` | Converting: the first of these plots, in turn, whose local price together the cash covers, nothing borrowed (UX16, the land office's "only what the cash covers"); an overdrawn treasury covers none. |
| 3899 | 3 | `public double landVaultGapUsd(java.util.List<Integer> ids)` | From the vault: what the vault is short of these plots' dollar price, never below nothing. |
| 3904 | 3 | `public boolean landNeedsFunding(java.util.List<Integer> ids)` | True when buying these the way the toggle pays needs money the city does not have: the land office's funding page. |
| 3916 | 4 | `public boolean canAffordLandParcels(java.util.List<Integer> ids)` | True when buyLandParcels() would buy every one of these today: paying from the vault, the cash covers at today's rate the dollars the vault lacks, so what the vault has goes and the rest is converted - each purchase p... |
| 3922 | 3 | `public boolean landTopUpCovers(java.util.List<Integer> ids)` | From the vault: the third way on the funding page - take what the vault has and convert the rest from cash - is on offer, the cash covering it. |
| 3927 | 3 | `public double landTopUpLocal(java.util.List<Integer> ids)` | ...and what that third way converts out of cash: the dollars the vault lacks, in local money at today's rate. |
| 3937 | 8 | `public double landCashFor(java.util.List<LandParcel> parcels)` | What buying these offers one after another moves of the treasury's cash, in local money, paid the way the toggle says (PW3, REV-PW3 #1): converting, their local prices at today's rate; from the vault, the dollars the ... |
| 3952 | 25 | `public int buyLandParcels(java.util.List<Integer> ids)` | Buys these plots in the order given, each through buyLandParcel() - paid the way the toggle says, one at a time, as the market's rule has it - and stops at the first it cannot. |
| 3990 | 3 | `public String getLastLandReceipt()` | The last land purchase's receipt, or "" once the month it was made in has turned. |
| 3995 | 3 | `public java.util.List<LandParcel> getLandListing()` | The offers standing. |

### THE BEST OFFER FOR WHAT THE CITY NEEDS (0.7.57, spec-land star 14) (lines 3999-4153)

| line | len | member | says |
|---:|---:|---|---|
| 4033 | 17 | **type** `public record LandNeed(Kind kind, double drySqFt, Resource resource)` | What the city needs ground for: room in general, a shortfall of dry ground, a resource's deposit, or a coast. |
| 4036 | 1 | **type** `public enum Kind` _(in Game.LandNeed)_ | The four needs. |
| 4039 | 1 | `public static LandNeed room()` _(in Game.LandNeed)_ | Room to grow. |
| 4042 | 1 | `public static LandNeed shortfall(double drySqFt)` _(in Game.LandNeed)_ | This much more dry ground than the city has free. |
| 4045 | 1 | `public static LandNeed deposit(Resource resource)` _(in Game.LandNeed)_ | A site of this resource to stand a mine or a well on. |
| 4048 | 1 | `public static LandNeed coast()` _(in Game.LandNeed)_ | Sea, for a desalination plant (batch J2). |
| 4052 | 34 | `public LandParcel bestOffer(LandNeed need)` | The offer that best meets a need, by THE BEST OFFER's rules; null when none does. |
| 4087 | 3 | `public BusinessInvestment getBusinessInvestment()` |  |
| 4096 | 4 | `public void watchOrders(BusinessInvestment.OrderWatch watch)` | Harnesses only: tell this watch every order the three searches decide; null to stop. |
| 4101 | 3 | `public String getLastInvestment(String sector)` |  |
| 4117 | 11 | `private void deferBorrowingCosts()` | WHAT EACH BUSINESS'S BORROWING COST IT UP FRONT THIS MONTH (0.7.102, Jerus's A16): the fees the bank kept out of its loans, its mortgages' insurance premiums and its bonds' issuing costs - the month's own figures, the... |
| 4144 | 1 | `private boolean inFoundingMonth()` | Whether the city is still in the month it was founded in, no month run in any session of it: a load's question, where monthRun is the session's (HBS1). |
| 4147 | 1 | `public boolean hasMonthRun()` | True once a month has run since the city was founded or loaded; false until then (0.7.102). |
| 4150 | 3 | `public java.util.Map<String, String> getLastInvestments()` | Every word the investors left last month, by the slot it was filed under (a sector's key, or the bank branch's label) - saved since 0.7.102 (A22); read-only. |

### PRIVATE INVESTMENT (lines 4154-5123)

| line | len | member | says |
|---:|---:|---|---|
| 4164 | 136 | `private void runPrivateInvestment()` |  |
| 4313 | 9 | `void noteStaffingHold(Sector.Staffing held)` | A planner was refused by the staffing gate (LD1; Decision.heldForStaff): sorts the hold for WantedPosts. |
| 4324 | 31 | `private void noteStaffingHold(Sector.Staffing held, int ways)` | One building of a hold, one of {@code ways} tied (TQ1): sorted as above, and its ask its part of its posts. |
| 4361 | 9 | `void settleWantedPosts()` | The month's asks settled into the posts per band the same month's reprice prices the wage on (LD1; WantedPosts.settle()). |
| 4383 | 15 | `private void considerLabs()` | THE INVESTORS BUILD A LAB (R4; research-design 5.3: "Investors build one while the purse pays its posts"). |
| 4404 | 1 | **type** `public record LabQuote(int month, double cost, double stake)` | What a field's lab order reckoned in the month it was made: the lab's cost and the stake its owners were asked to make up with the till. |
| 4409 | 4 | `public LabQuote getLabQuote(ResearchCatalog.Field f)` | The quote of the lab field f's investors ordered or asked their owners for this month, or null in a month that reckoned none. |
| 4422 | 49 | `private String orderLab(ResearchCatalog.Field f, BuildingsTemplate lab, ResearchCatalog.Entry target, double stake)` | One lab ordered for Business Services, and the word on it. |
| 4477 | 12 | `private void shedIdleLabs()` | THE LABS NOTHING IS LEFT FOR ARE SHED (R4; runRetirement()): a field that has had a lab too many for Research.LAB_IDLE_MONTHS months running (Research.labTooMany()) sells one lab back, through the path the distress ru... |
| 4507 | 4 | `private void updateHouseholdAccounts()` | The residents' side of the month. |
| 4517 | 19 | `private void wireTypedStatements()` | The typed rents and the parking the residents' statement reads, wired onto the accounts on the month's path and on the load path alike (REV-RES4): a load builds new HouseholdAccounts and refreshes them without a press... |
| 4541 | 5 | `public double getLastParkingCommonReceived()` | RES4: what the common parking accounts took in at the month's settlement (Parking.settleCommon()), summed from the pools' own saved figures: a flow of the month, reset at each settlement and saved with the pools, so a... |
| 4556 | 4 | `void refreshHouseholdAccounts()` | The same figures, for the load path, without booking a month twice. |
| 4569 | 5 | `private void tellTheSchoolsTheirPrices(TaxPolicy tax)` | Every school kind's tuition scale, from the policy to the schools (0.7.6) - at the month's education step and on the load path, where one scale was told until the nine parted. |
| 4579 | 10 | `private static double[] shiftedBy(double[] perTier, double by)` | A copy of the tiers' figures moved by `by` in proportion to each (HL2, item 4): the rows take a handed-on figure's difference from the live one as they take the figure. |
| 4590 | 487 | `private void syncHouseholdAccounts(boolean accrue)` |  |
| 5092 | 27 | `private void routeUnpaid(double[] fees)` | EACH BILL NOBODY PAID GOES BACK TO ITS OWN SELLER (HL2, REV-HL2 P2, 2026-12-10). |
| 5122 | 1 | `public double getFeesUnpaidToCity()` |  |

### THE HOUSEHOLDS BUY CARS - its own class since 2026-09-18: Motoring.java. (lines 5124-5247)

| line | len | member | says |
|---:|---:|---|---|
| 5177 | 1 | `public Motoring getMotoring()` | The car market, for the screens and the harnesses that read past the getters below. |
| 5183 | 1 | `public HomeFuel getHomeFuel()` | The homes' lamp oil and coal, for the harnesses that set its shares and the screens that will read its sale. |
| 5189 | 1 | `public HomePower getHomePower()` | The households' homes' power, for the harnesses and the screens that read its bills. |
| 5195 | 8 | `private double measureHomePower()` | Reads the kW the households' homes draw off the leases and the homes held, each at its building's own draw (Sector.powerBought()), and the share of them the grid lights: what Real Estate is not billed for since PW8 is... |
| 5205 | 5 | `private double homeFuelHomes()` | The homes the lamp oil and the coal are asked of: the doors the households pay rent on, the sum of the rows' doors the books split the rent and the home fuel bill by (HouseholdAccounts.rowDoors). |
| 5212 | 1 | `public double getHouseholdCarsBought()` | Cars the households bought this month. |
| 5215 | 1 | `public double getHouseholdCarSpend()` | ...what they paid for them, and what of that left the country. |
| 5216 | 1 | `public double getHouseholdCarImports()` |  |
| 5219 | 1 | `public double getHouseholdFuel()` | ...and what they paid for fuel this month (0.7.49): what the cells paid - the refiners' shelf and the world's (0.7.62). |
| 5222 | 1 | `public double getHouseholdFuelImports()` | ...and what of it they paid the world (0.7.62): every litre with no refinery; the money audit's FuelFunded and FuelImports. |
| 5228 | 1 | `public double getRowFeesSettled(int row)` | ...one row's. |
| 5231 | 1 | `public double getHouseholdCarCredit()` | ...and what of it the bank advanced rather than the household finding. |
| 5234 | 1 | `public double getUsedCarsTraded()` | Cars that changed hands second-hand this month. |
| 5237 | 1 | `public double getUsedCarsOffered()` | ...against what was put up for sale, which in a crash is far more. |
| 5240 | 1 | `public double getUsedCarPrice()` | What one went for. |
| 5243 | 1 | `public double getUsedCarSpend()` | What the buyers paid for them, all in. |
| 5246 | 1 | `public double getUsedCarCredit()` | ...and what of that a lender advanced. |

### THE LUXURY COUNTER (2026-09-17) - its own class since 2026-09-18: LuxuryCounter.java. (lines 5248-5281)

| line | len | member | says |
|---:|---:|---|---|
| 5256 | 1 | `public LuxuryCounter getLuxuryCounter()` | The luxury counter, for the screens and the harnesses that read past the getters below. |
| 5259 | 1 | `public double getMealsServed()` | Meals the kitchens served the households this month. |
| 5262 | 1 | `public double getMealSpend()` | ...and what the households paid for them. |
| 5265 | 1 | `public double getMealPrice()` | ...at this price a meal, struck against the queue at the door. |
| 5268 | 1 | `public double getMealsWanted()` | ...against this many meals they came for. |
| 5271 | 1 | `public double getLuxuriesSold()` | Pieces the households bought over a counter this month. |
| 5274 | 1 | `public double getLuxurySpend()` | ...what they paid for them... |
| 5277 | 1 | `public double getLuxuryPrice()` | ...what one went for... |
| 5280 | 1 | `public double getLuxuryWanted()` | ...and how many they came for, which in a city short of shops is more. |

### THE BANK AND THE EXCHANGE, FROM THE MONTH'S SIDE (lines 5282-5968)

| line | len | member | says |
|---:|---:|---|---|
| 5308 | 3 | `private double capitaliseBank(double wanted)` | Sells the bank's paid-in capital as shares. |
| 5317 | 11 | `private double capitaliseBankAt(double wanted, double price)` | ...at `price` a share, or off the bank's book at 0 (Equity.offer()). |
| 5330 | 1 | `double capitaliseBankForTest(double wanted)` | capitaliseBank() for a harness (KeptCheck's panel paper, UX22, REV-UX22 3): the bank's new shares offered as the model offers them, the households first and the world for the rest. |
| 5333 | 1 | `double capitaliseBankForTest(double wanted, double price)` | ...and at a stated price a share, as the repayment's offerings sell at the city's mark (FundCheck's twins, REV-FWR1 delta 3). |
| 5341 | 3 | `private double bankProfitTaxRate()` | What the bank's profit is taxed at: a Commercial Bank is a commercial building, so retail's rate. |
| 5352 | 3 | `public double bankTaxUnder(TaxPolicy p)` | The bank's profit tax under another policy (0.7.36, the Policy spec's M2): Bank.taxAt() at that policy's retail rate, bankProfitTaxRate()'s rule - so NEXT month's bill, the tax being in arrears. |
| 5365 | 8 | `private void restoreCellBonds(DataSave loaded)` | Each household cell's own bonds, by the cell's name (0.7.12 round 2). |
| 5382 | 6 | `public double dividendDueFor(String sector)` | What a company's owners are due this month off its books, before its till is asked: payDividends()'s figure, which the clearing reads ahead of it (0.7.12 round 6) - the owners are paid out of the till after the market... |
| 5390 | 22 | `private double dividendDue(int c)` | One company's (not the bank's): see payDividends(). |
| 5418 | 3 | `public double purchaseBudget(Sector s)` | What a sector can pay for as the markets clear this month (0.7.12 round 6): EconomyManager.purchaseBudget(), with the dividend the month will pay its owners first. |
| 5423 | 3 | `public double readPurchaseBudget(Sector s)` | ...as a reading, which opens no supplier's credit (EconomyManager.readPurchaseBudget()): what it could pay for with its power whole (Markets.clearMonth(), PL1). |
| 5428 | 35 | `private void creditSectorDepositInterest(double sectorInterest)` | Credit the sectors' and trust accounts' shares of the interest the bank paid. |
| 5492 | 72 | `private void payDividends()` | Pays every company's owners on its last closed month. |
| 5572 | 13 | `private void tradeShares()` | The exchange's month: the desk quotes, the leavers, the world, the households and the companies trade, and the bank carries what is left at the closing mark. |
| 5587 | 8 | `private void followTheSplits()` | The exchange's splits this month, followed: a line each, and the city's preferred's warrants and dividend cap with the bank's shares (0.7.14). |
| 5597 | 4 | `void splitSharesForCheck()` | The splits the exchange would make now, made and followed as the month follows them, between two presses: for FundCheck's warrants through a split (FWR1). |
| 5675 | 1 | `public double getCompanyReserved(int company)` | The company's investment reserve, as read by the Exchange before a buyback (R3b-R). |
| 5694 | 118 | `private void refreshBank()` | Re-reads the bank off the city it is banking. |
| 5825 | 11 | `private void strikeBankBonds()` | THE BANK'S BONDS AND ITS BOOK'S CONCENTRATION (0.7.12), re-read off the market and the lender: the bonds at what they cost it, weighed as loans to their issuers for the months left (RISK_BUSINESS, Bank.maturityWeight(... |
| 5844 | 3 | `double bankExposureOf(String sector)` | What the bank is owed by an industry's firms across its instruments (LE1; the concentration below reads the same two parts): its uninsured loans - term, interim and any uninsured mortgage - and the industry's bonds it... |
| 5849 | 25 | `private java.util.Map<String, Bank.Exposure> bankExposures()` | Every sector's exposure as the bank's concentration reads it. |
| 5876 | 8 | `private java.util.Map<String, Double> concentrationCharges()` | What the book's concentration adds to each sector's loans this month, a year (Bank.concentrationCharge() at a business loan's term). |
| 5893 | 16 | `private void provideForLosses()` | THE BANK SETS ASIDE FOR WHAT IT WILL LOSE (0.7.8): every book's allowance struck from its borrowers as they stand at the month's end, and the month's write-offs drawn against what each book held - see Bank, THE ALLOWA... |
| 5914 | 4 | `private double keptLossAllowance()` | What the bank sets aside against the families' cards (LP1): the whole allowance, times the share of the card book it still holds. |
| 5929 | 17 | `private java.util.Map<String, double[]> bankReadings()` | What the bank provides on, per sector (0.7.8): {what the sector owed over its last quarter, what it owned over it, what it owes now} - the quarter's leverage, the curve its allowance and stage are read at, and the deb... |
| 5958 | 10 | `private java.util.Map<String, double[]> sectorPositions()` | Each sector's name to {what it owes, its assets} - the month-end reading the bank files (provideForLosses()): the figures the restructure rule judged it on this month (BusinessDebtManager.getAssets(), struck at the in... |

### THE CITY'S FUND AND THE BANK'S RESCUE (0.7.14) (lines 5969-6127)

| line | len | member | says |
|---:|---:|---|---|
| 6013 | 1 | `public double getOwnersWipedAbroadThisMonth()` | What the audit declares as the world's shares wiped out since its last strike (0.7.14). |
| 6016 | 3 | `public double bankRecapitalisationNeeded()` | What it would cost to put the bank back on its feet, right now: the hole and the capital to reopen for a failed bank; what takes a standing one under its minimum back to its target. |
| 6021 | 3 | `public double bankResolutionAdvance()` | What the central bank would advance of a resolution now: what the treasury's cash does not cover of it. |
| 6026 | 3 | `public boolean canResolveBank()` | True while the bank is failed and waiting for the city: what the Bank tab's button is shown on, and what resolveBank() resolves. |
| 6031 | 3 | `private void resolveIfAutomatic()` | When the treasury's setting is automatic and the bank has failed, the city resolves it now. |
| 6058 | 55 | `public double resolveBank()` | THE CITY RESOLVES A FAILED BANK FOR ITS SHARES: the Bank tab's button, and the automatic setting's month. |
| 6115 | 3 | `private String cityK(String format, double figure)` | A figure of the city's money as the log writes it: the format given the number, in the city's sign - cityK("%,.0fk", 12) is "$12k" (FM1). |
| 6120 | 4 | `public TreasuryFund.Resolution getLastResolution()` | The city's last resolution, or null if it has never resolved the bank. |
| 6126 | 1 | `public double cityStakeInBank()` | The city's stake in its bank, 0-1: both of the fund's books over the shares in issue. |

### the preferred offer (lines 6128-6310)

| line | len | member | says |
|---:|---:|---|---|
| 6139 | 14 | `private void considerPreferredOffer()` | A STANDING BANK UNDER ITS MINIMUM ASKS, AND AN ANSWERED OFFER WAITS A QUARTER: at the bottom of the month, once the bank's month is final and its close struck. |
| 6155 | 1 | `public boolean isPreferredOfferPending()` | True while the bank's offer waits for the player's answer. |
| 6158 | 1 | `public double preferredOfferSize()` | What the bank asks for now: Bank.preferredOfferSize(). |
| 6161 | 4 | `public double preferredOfferWarrantValue()` | The warrants' reach, in money at the strike: Bank.WARRANT_SHARE of the offer - "warrants on D$Y of its shares" - or what the room under Bank.WARRANT_MAX_SHARE of the shares in issue reaches at it, if less (FWR1). |
| 6167 | 1 | `public double preferredOfferStrike()` | ...and their strike: a share at the city's mark (Exchange.cityMark()), the one price every path of the warrants reads (REV-FWR1). |
| 6174 | 3 | `public String preferredOfferNoWarrants()` | Why the offer comes with no warrants, as its terms say it (REV-FWR1 10): the bank has no shares in issue to write them on, its shares have no price, the city's already reach Bank.WARRANT_MAX_SHARE of them, or it asks ... |
| 6179 | 7 | `private String noWarrantsWords(double shares, double price)` | ...the words for a bank with these shares in issue, at this price. |
| 6188 | 4 | `public double preferredOfferShortBy()` | What the treasury is short of the offer: what the funding page raises first. |
| 6201 | 26 | `public boolean acceptPreferredOffer()` | THE CITY ACCEPTS: the treasury buys the preferred, a purchase (TreasuryLine.BANK_CAPITAL), into the fund's rescue book. |
| 6229 | 7 | `public void declinePreferredOffer()` | THE CITY DECLINES: the offer comes back after a quarter while the bank's capital plan holds. |
| 6249 | 24 | `void settleThePreferred()` | THE PREFERRED'S MONTH, after the shares have traded (0.7.14; Jerus: "Sell new shares to repay"): every block at its third anniversary redeemed whole at par with its arrears (Bank.redeemDuePreferred()), from the bank's... |
| 6282 | 14 | `private double exerciseTheWarrants(double price)` | The city's warrants at their expiry, still out, at the city's mark on a share (Bank.exerciseExpiredWarrants()): the shares a cash exercise at the strike nets, every block due together, into the rescue book; and the ba... |
| 6298 | 1 | `double exerciseWarrantsForCheck()` | ...for FundCheck, between presses: the exercise alone, as settleThePreferred() runs it, at the city's mark. |
| 6301 | 4 | `public double bankVolatility()` | The bank share's volatility a year, off the history's monthly prices (TreasuryFund.annualVolatility()): the warrants' value reads it. |
| 6307 | 3 | `private int volatilityThroughMonth()` | During a close, prices and rates still end at the previous completed month until recording starts. |

### what the fund is worth (lines 6311-6387)

| line | len | member | says |
|---:|---:|---|---|
| 6314 | 1 | `public double fundSharesValue()` | Its shares, both books, at the city's mark (Exchange.cityMark(): the last trade, fair value once that is a year old). |
| 6316 | 1 | `public double fundMarketSharesValue()` | ...its market book's alone. |
| 6318 | 5 | `public double fundRescueSharesValue()` | ...its rescue book's shares. |
| 6324 | 1 | `public double fundBondsValue()` | Its bonds, at the market's valuation. |
| 6326 | 1 | `public double fundPreferredValue()` | Its preferred, at par. |
| 6328 | 1 | `public double fundWarrantsValue()` | Its warrants, at Black-Scholes, on the bank's share at the city's mark, diluted against the shares it does not hold (FWR1). |
| 6330 | 4 | `public double fundWarrantsValueAt(double price)` | ...at any price of a share: Bank.warrantValue() on the register as it stands. |
| 6335 | 1 | `public double fundRescueValue()` | Its rescue book: the rescue shares, the preferred and the warrants. |
| 6337 | 4 | `public double fundValue()` | Everything it holds, both books, and its cash: gross value, before a withdrawal reserves last month's toRaise (RB2). |
| 6342 | 4 | `public double fundEquityShare()` | Its market book's equity share, 0-1, of its market book and cash: what its rebalancing band reads. |
| 6352 | 3 | `public double fundIdleCash()` | The fund's idle cash (RB1): the cash its caps leave no room for - TreasuryFund.idleCash() on its cash less the hand's reserve, past the room its share bids (Exchange.fundShareRoom()) and bond bids (BondMarket.fundBond... |
| 6356 | 1 | `public double fundTransferDue()` | This month's transfer at the dial in force, on value after last month's toRaise and the idle cash it holds (RB1, RB2). |
| 6358 | 3 | `public double fundTransferFromIdleDue()` | ...the idle cash's part, at the larger of the dial and IDLE_TRANSFER_SHARE, clamped to the same value after toRaise; 0 with none idle (RB1, RB2). |
| 6363 | 3 | `public double fundCompanyValue(int company)` | One company's shares in the fund, both books, at the city's mark: the Holdings page's line for it until 0.7.39 (FundView reads each book itself now). |
| 6367 | 3 | `public double fundCompanyRescueValue(int company)` | ...its rescue book's part. |
| 6371 | 1 | `public double fundCompanyShare(int company)` | The share of a company the city owns, 0-1, both books over the shares in issue. |
| 6373 | 4 | `public double fundCompanyMarketShare(int company)` | ...its market book's alone: what the rule's cap, TreasuryFund.OWNERSHIP_LIMIT, reads. |
| 6378 | 3 | `public double fundBondValue(CorporateBond b)` | One bond's face in the fund, at the market's valuation (BondMarket.modelPrice()). |
| 6382 | 5 | `public double fundBondsValueOf(String issuer)` | ...and one issuer's bonds in the fund, all of them. |

### the dial (lines 6388-6578)

| line | len | member | says |
|---:|---:|---|---|
| 6391 | 1 | `public double getFundDial()` | The fund's dial, 0 to TreasuryFund.MAX_DIAL of the year's surplus. |
| 6392 | 7 | `public void setFundDial(double dial)` |  |
| 6401 | 1 | `public double getFundWithdrawal()` | The fund's withdrawal, a share of its whole value a month (0.7.48, C1): TreasuryFund.getWithdrawal(), Norway's rule by default. |
| 6403 | 8 | `public void setFundWithdrawal(double share)` | ...set by the player in whole steps of TreasuryFund.WITHDRAWAL_STEP, from nothing to 10% a month, and recorded. |
| 6413 | 1 | `public TreasuryFund.WithdrawalRule getFundWithdrawalRule()` | The fund's withdrawal rule (UX22): the share of its worth (the dial above) or what it earns. |
| 6415 | 9 | `public void setFundWithdrawalRule(TreasuryFund.WithdrawalRule rule)` | ...set by the player (Finances > The city's fund, its docked rules), and recorded. |
| 6426 | 1 | `public TreasuryFund.RescueMode getRescueMode()` | The treasury's setting for a failed bank. |
| 6427 | 8 | `public void setRescueMode(TreasuryFund.RescueMode mode)` |  |
| 6449 | 18 | `public double monthOfSpending()` | ONE MONTH OF THE TREASURY'S OWN SPENDING: the budget's expenses over the last Rollover.NETTING_MONTHS, as the history keeps them (revenue less the surplus, plus the gain on debt retired that the surplus carries and sp... |
| 6473 | 4 | `private static double exchangeFromEnd(double[] exchange, int n, int i)` | The exchange gain (CD7) the history kept for the month at index {@code i} of a series {@code n} long that ends on the same month: the exchange series is read from its end as the retired gain is, 0 for a month it does ... |
| 6484 | 10 | `public double surplusThisYearSoFar()` | The budget surplus of this calendar year's closed months so far, as the history keeps it: what the fund's year-end pay-in will read. |
| 6501 | 10 | `public double debtExchangeThisYearSoFar()` | CD7: the exchange gain (loss) on the foreign debt that {@link #surplusThisYearSoFar()} leaves out, over the same months (this calendar year's closed ones, in the months the surplus is recorded), a gain positive: what ... |
| 6519 | 7 | `public double debtExchangeSinceFounding()` | CD9 (CD8-R, 2026-11-08): what the currency has done to the city's foreign debt since founding, a gain positive, a loss below nothing: the sum of the history's "debtExchange" series, CD7's booked line month by month, t... |
| 6532 | 4 | `public double fundReservation()` | WHAT THE ROLLOVER LEAVES FOR THE FUND, now: the dial's share of this calendar year's surplus so far (TreasuryFund.reservedFor()) - nothing once this year's pay-in is made, and nothing at a dial of 0. |
| 6560 | 18 | `private void fundYearEnd()` | THE DIAL'S PAY-IN, ONCE A YEAR, AT THE CALENDAR'S YEAR END: the first press after December has closed, before the rollover runs. |

### the hand (lines 6579-6728)

| line | len | member | says |
|---:|---:|---|---|
| 6582 | 11 | `public double fundPayIn(double amount)` | The player pays into the fund from the treasury's cash: a transfer, journalled, not spending. |
| 6595 | 11 | `public double fundDrawOut(double amount)` | ...and draws out of it, what its cash holds: a transfer, journalled, not revenue. |
| 6612 | 1 | `public void fundBuyShares(int company, double money)` | Buys a company's shares with this much of the fund's cash, at fair value, at the next step: good for the month. |
| 6615 | 8 | `public void fundBuyShares(int company, double money, double limit)` | ...at a price a share the player names (0.7.39, the spec's D2): 0 is fair value, what the rule asks at (it bids TreasuryFund.RULE_PREMIUM over since 0.7.48). |
| 6625 | 1 | `public void fundSellShares(int company, double shares)` | Sells this many of the fund's shares of a company - its market book first, then its rescue book - at fair value, at the next step. |
| 6628 | 8 | `public void fundSellShares(int company, double shares, double limit)` | ...at a price a share the player names (0.7.39): 0 is fair value. |
| 6638 | 1 | `public void fundBuyBond(int bondId, double money)` | Buys a bond with this much of the fund's cash, at its value, at the next step. |
| 6641 | 6 | `public void fundBuyBond(int bondId, double money, double limit)` | ...at a price a unit of face the player names (0.7.39): 0 is the bond's value. |
| 6649 | 6 | `public void fundBuyPackages(double money)` | Orders this much of the fund's cash spent on the bank's loan packages (LP1), of any kind, at the next month's sale at their price; what is not spent that month is dropped. |
| 6657 | 6 | `public void fundBuyPackages(LoanPackage.Kind kind, double money)` | LP4: orders this much of the fund's cash spent on the bank's loan packages of one kind alone, at the next month's sale at their price; what is not spent that month is dropped. |
| 6665 | 6 | `public boolean fundCancelPackages(LoanPackage.Kind kind)` | LP4: withdraws the order for packages of one kind before the month's sale takes it; its cash is the rule's again. |
| 6673 | 7 | `private static String packageWords(LoanPackage.Kind kind)` | A kind of loan package in the decisions' words (LP4). |
| 6682 | 1 | `public void fundSellBond(int bondId, double face)` | Sells this much face of a bond the fund holds, at its value, at the next step. |
| 6685 | 7 | `public void fundSellBond(int bondId, double face, double limit)` | ...at a price a unit of face the player names (0.7.39): 0 is the bond's value. |
| 6694 | 3 | `public double fundCashFree()` | The fund's cash a new buy may hold: its cash less what the hand's buys already hold (TreasuryFund.handReserve(), 0.7.39). |
| 6699 | 4 | `private static String shareCount(double n)` | A count of shares in a decision's words: whole from a hundred, else to two places, and four under one - a consolidated holding is a fraction (0.7.39). |
| 6705 | 5 | `private String atLimit(double limit, boolean bond)` | A decision's words for a named price: " at $101,350", " at 102.80 per 100"; nothing at fair value. |
| 6719 | 9 | `public boolean fundCancelOrder(int i)` | CANCELS ONE OF THE PLAYER'S ORDERS before the step posts it (0.7.39, the spec's D3): the order at this place in TreasuryFund.getHandOrders(). |

### an Insane founding (lines 6729-6871)

| line | len | member | says |
|---:|---:|---|---|
| 6746 | 8 | `private void foundTheLandBond()` | AN INSANE CITY OWES THE WORLD FOR ITS GROUND (0.7.14): the model's own twenty-year dollar bond (a term loan until CD2), LongTermBond abroad, its coupon fixed at Founding.INSANE_LAND_COUPON (Jerus's 3%) on Founding.lan... |
| 6787 | 13 | `public static DebtQuote[] dayZeroQuotes(Founding founding, double cashNeeded)` | WHAT A FIRST BOND COSTS A CITY WITH NOTHING (0.7.14): the build screen's two offers - the Game.BUILD_BOND_YEARS bond and the Game.BUILD_NOTE_MONTHS note - for `cashNeeded`, quoted on a city founded as given and not ye... |
| 6810 | 1 | `public double buyForeignCurrency(double amount)` | The treasury buys foreign currency, adding to the city's reserves. |
| 6816 | 10 | `public double buyForeignCurrency(double amount, String code)` | ...into one money of the eight (the Reserves page's money picker; WN4, THE VAULT IN EIGHT); null goes in by the reserve mix, as the one-argument purchase does. |
| 6834 | 8 | `private double payForReserves(double amount, String code)` | The purchase itself, without the player's logs: the treasury pays what it can (its reserve purchases), the journal records it, and the vault takes it by the mix or into the named money. |
| 6854 | 1 | `public double sellForeignCurrency(double amount)` | ...and sells it, which is what defending a currency actually consists of. |
| 6860 | 11 | `public double sellForeignCurrency(double amount, String code)` | ...out of one money of the eight (WN4, THE VAULT IN EIGHT): the clamp is what that money alone holds, and no other gives up anything; null sells from the largest holding, as the one-argument sale does. |

### WHAT THE D$ IS HELD TO (XR2, 2026-10-22; ForeignAccounts, THE REGIMES) (lines 6872-7038)

| line | len | member | says |
|---:|---:|---|---|
| 6886 | 14 | `public void setCurrencyRegime(ForeignAccounts.Regime regime)` | Chooses how the D$ is held: Float, Lean against falls (the default), Band, Peg or Gold. |
| 6902 | 7 | `public void setMintPrice(double price)` | Sets the mint price under Gold, D$ a troy ounce (Britain's 1925 "old par"); nothing outside Gold. |
| 6914 | 11 | `public void answerGoldEvent(ForeignAccounts.GoldChoice choice)` | Answers the open gold date (GD3): stay on gold at the mint price, move the mint price with the dollar, or leave gold (the regime goes to Lean, through setCurrencyRegime() so the central bank's aim follows). |
| 6930 | 1 | `public double getGoldBase()` | M0 as the gold's cover reads it (FB14; REV-FB14; CentralBank.m0AfterGoldDue()): less what the last reprice's sale of gold will retire at the next top, so the cover, the free gold and the pace shown between months are ... |
| 6933 | 1 | `public double getGoldCover()` | The gold cover: the vault's gold at the mint price over M0 as getGoldBase() reads it (ForeignAccounts.goldCover()); infinite with gold and no M0, 0 without gold. |
| 6936 | 1 | `public double getGoldCoverAt(double price)` | The cover the vault's gold would make at this par, D$ an ounce, over M0 (ForeignAccounts.goldCoverAt()): what entering Gold at a staged par would give. |
| 6939 | 1 | `public double getFreeGoldUsd()` | The gold above the law's cover, in US$ at gold's price (ForeignAccounts.freeGoldUsd()), over getGoldBase(); 0 outside Gold. |
| 6945 | 1 | `public double getMonthsToFloor()` | How many months the vault lasts at the last reprice's sales (ForeignAccounts.monthsToFloor()), under Gold over M0 as getFreeGoldUsd() reads it and retiring no more than the reserves can (CentralBank.goldRetirable(); F... |
| 6948 | 1 | `public ForeignAccounts.GoldEvent getGoldEvent()` | The US$ gold date open for the city to answer; NONE when none is. |
| 6951 | 8 | `public void repeg(double rate)` | Moves the peg (a higher rate is a devaluation); nothing outside a peg. |
| 6961 | 1 | `private double pegShown()` | The peg in its anchor's money as a decision's line says it: in today's unit of that money (CUR1; an ounce has none). |
| 6964 | 4 | `private String anchorMark()` | The mark the peg's anchor is written with in a decision's line: "US$" for the US$, the money's own mark ("€") for another (WN4b). |
| 6974 | 14 | `public void setPegAnchor(String code)` | Chooses the money the peg is kept in (WN4b): one of the eight, by code ("EUR"); nothing for a code that is none of them or a money with no rate this month. |
| 6990 | 9 | `public void setBand(double centre, double slopeAYear, double width)` | Sets the band: its centre, the log a year it crawls and the share either side its edges sit. |
| 7001 | 8 | `public void setEdgePayer(ForeignAccounts.EdgePayer payer)` | Chooses who pays for the dollars the vault buys at the strong edge. |
| 7022 | 16 | `private void settleTheEdge()` | THE STRONG EDGE'S BILL (XR2, star 6), at the top of the month, inside the audit's window, after the redemptions: the dollars the vault took at the last reprice (ForeignAccounts.edgeBuy()) are paid for here, at the loc... |

### THE STRATEGIC RESERVE (0.7.85, batch O8; docs/studies/spec-oil.md 2.8) (lines 7039-7197)

| line | len | member | says |
|---:|---:|---|---|
| 7066 | 10 | `public double fillReserve(double tonnes)` | Orders crude for the strategic reserve: `tonnes`, cut to the room its tanks have left and to what the treasury could pay at crude's import price (what no tonne costs more than) - bought in the month's crude market and... |
| 7083 | 6 | `public double reserveFillMost()` | The most a fill order would take now (fillReserve()'s cut): the room the reserve's tanks have left, and what the treasury could pay at crude's import price - the reach of the Fill lever on Oil's page (0.7.96, OilView). |
| 7097 | 12 | `public double releaseReserve(double tonnesAMonth)` | Releases the strategic reserve's crude, `tonnesAMonth` a month from the next clearing on, as long as it holds any; nothing stops it. |
| 7123 | 24 | `private void buyPowerFuel()` | The fuel the plants burned, bought (PW1; UtilitiesHandler, THE MERIT ORDER; PW2 for every fuel), at the top of the month beside the railway's diesel: the struck book's fuel by good - thermal coal, fuel oil, diesel and... |
| 7155 | 12 | `private void settleReserve()` | The reserve's month, settled at the strike beside the businesses it traded with (StrategicReserve.settle()): the treasury pays for the crude bought - a promise, the crude having landed - and takes in what the refiners... |
| 7172 | 6 | `private void settlePublicLicences()` | The licence the city's own patented works accrued last month, paid abroad at the strike (R2c-P; LicenceFees.capturePublic()): a promise, the service having been used, on the city's services line. |
| 7180 | 11 | `private void refreshLand()` | Tells the investment engine what land is left to sell, right now - and since 0.7.107 what each zone holds and at what share of the price (BusinessInvestment, THE INVESTORS' GROUND BY ZONE). |
| 7193 | 4 | `private String unlinkedClause()` | The clause the "Could not build" words end with while the city owns ground it cannot build on (ET5): "; 12.0 km² is free on Island 2, which no port links"; empty while it owns none. |

### ZONING (0.7.107, batch Z1; Jerus, 2026-10-08, the project's (lines 7198-7296)

| line | len | member | says |
|---:|---:|---|---|
| 7213 | 1 | `public Zoning getZoning()` | The city's zones and its forest law. |
| 7223 | 11 | `public void setZone(String sector, Zoning.Size kind, double size, double priceShare)` | Zones a sector's ground, or re-sizes or re-prices its zone: `size` a share of the city's dry ground (Zoning.Size.SHARE, 0 to 1) or square kilometres (KM2); `priceShare` 0 to 1 of the going business price, what the nex... |
| 7243 | 11 | `public void setFarmlandReserve(boolean on)` | The farmland reserve (RG1; Zoning's THE FARMLAND RESERVE): the fields' zone at the sellers' farmland price, outside the crowding premium, and holding ground for the city's Wind and Solar Farms too - or, off, back at i... |
| 7256 | 4 | `static String zoneSizeWords(Zoning.Zone z)` | A zone's size as the log writes it: "2% of the dry ground", "40 km²". |
| 7262 | 3 | `public void removeZone(String sector)` | Un-zones a sector: what its zone held goes back to everyone; what was sold in it stays with its owner at what it paid. |
| 7267 | 9 | `public void setForestLaw(double protectedShare, double keptShare)` | The forest law (Z6): `protectedShare` of the city's forest ground never cut nor built on, `keptShare` - at least that - never built on. |
| 7278 | 8 | `public void setZoneTax(String sector, Zoning.Tax tax, double points)` | A zone's tax row moved (Z5): the sector's own offset, in rate points - annual points for property - exactly as Policy > Taxes moves it (TaxPolicy's setters, their clamps and their log lines). |
| 7288 | 8 | `public double zoneTaxRate(String sector, Zoning.Tax tax)` | ...and what a zone's tax row reads: the sector's effective rate (TaxPolicy.effective*(), the property rate annual). |

### SHRINKING (lines 7297-7649)

| line | len | member | says |
|---:|---:|---|---|
| 7316 | 83 | `private void runRetirement()` |  |
| 7415 | 28 | `private long retireWornOutWells()` | THE WELLS PAST THEIR LIFE (0.7.84, batch O7; spec-oil 2.6): every land well lifting under ten barrels a day (sectors.Oil.wornOut(): 263 months on land) is retired this month, oldest first, by the path any retired buil... |
| 7454 | 22 | `private long decommissionAtSea(ham.citybuildersim.sectors.Oil wells)` | THE OIL AT SEA DECOMMISSIONED (0.7.91, batch O10): once the city's oil is worked out, every platform's jacket that holds no well, and - with no jacket left standing - every kilometre of pipeline, retired by the path a... |
| 7479 | 1 | `public long getWellsWornOut()` |  |
| 7488 | 15 | `private void closeBranches(int wanted)` | Closes branches (0.7.19: as many as the rule says, at once; one at a time from 0.7.11 round 2 until then): the buildings retired by the path any retired building takes (retire()), sold by their owner, retail. |
| 7506 | 1 | `public long getBranchesClosed()` |  |
| 7509 | 3 | `long retireForCheck(BusinessInvestment.Decision decision, boolean distress)` | RES5Check's door to the funnel the month's retirement rules go through: a decision retired as runRetirement() would. |
| 7524 | 96 | `private long retire(BusinessInvestment.Decision decision, Investor seller, boolean distress)` | Scraps what the decision named, sells the plot back to the city, and sells the building's material to the builders (0.7.8 - see THE PLANT'S MATERIAL, TO THE BUILDERS). |
| 7628 | 21 | `public long homesDestroyed(BuildingsTemplate t, long wanted)` | HOMES DESTROYED (HO1, REV-HO1 8): `wanted` structures of a housing template are lost where they stand, the people in them put out and the ground released, whoever owned the homes - a fire spares no house for its title. |

### THE CONSTRUCTION WARNING (lines 7650-7699)

| line | len | member | says |
|---:|---:|---|---|
| 7670 | 4 | `public void restoreConstructionShedding(int month, double points)` | Puts the warning back where it stood. |
| 7682 | 8 | `public boolean isConstructionShedding()` | Whether the city should be told construction is dismantling itself. |
| 7691 | 1 | `public int getConstructionShedMonth()` |  |
| 7692 | 1 | `public double getConstructionShedPoints()` |  |
| 7695 | 4 | `public void acknowledgeConstructionShedding()` | The player has seen it. |

### PRIVATE INVESTMENT WITH NOWHERE TO GO (lines 7700-8150)

| line | len | member | says |
|---:|---:|---|---|
| 7720 | 3 | `public java.util.Set<String> getLandBlockedSectors()` |  |
| 7733 | 3 | `public java.util.Map<String, String> getLandBlockedNeeds()` | Sector key to the ground it asked for this month, for every sector in getLandBlockedSectors(). |
| 7738 | 5 | `private void blockOnLand(String sector, String needs)` | A sector waiting on ground, and what it needs: a land refusal's reason less its "no land - " (BusinessInvestment.landReason()). |
| 7753 | 3 | `public java.util.Set<String> getRefusedOnPrice()` |  |
| 7773 | 8 | `public boolean isPrivateInvestmentLandLocked()` |  |
| 7783 | 3 | `public void acknowledgeLandLock()` | The player has seen it. |
| 7790 | 3 | `public double getLastWriteOff()` |  |
| 7833 | 3 | `private void consider(BusinessInvestment.Decision decision, Investor payer)` | Applies the brake, then builds. |
| 7843 | 307 | `private void consider(BusinessInvestment.Decision decision, Investor payer, String label)` | more than one question a month. |

### THE LARGEST SLICE, WITHOUT COUNTING TO IT (0.7.54) (lines 8151-8598)

| line | len | member | says |
|---:|---:|---|---|
| 8289 | 3 | `private static double grownOver(double on, double carry)` | `on` grown by an order's carry; `on` itself where nothing is struck on it (a till that pays, under ON_ITS_BORROWING), so an endless carry never makes NaN of nothing. |
| 8300 | 4 | `public static int deskCallsMost(long quantity)` | The most times an order of this many may ask the bond desk: the countdown's slices, then doubling down, halving and halving again above the first slice that borrows, each at most once a bit of the order, and that slic... |
| 8313 | 4 | **type** `public record Afford(long quantity, boolean atPrime, double firstRate, int deskCalls, boolean unstaffed)` | What consider() decided of an order (0.7.54): the largest slice that carries its interest, 0 for none; whether any slice would have carried it at prime and its record, for the refusal; the rate at the whole order; how... |
| 8315 | 1 | `public Afford(long quantity, boolean atPrime, double firstRate, int deskCalls)` _(in Game.Afford)_ | ...for an order no staffing gate was asked of (OrderSearchCheck's count). |
| 8319 | 3 | `Afford sliceFor(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | Harnesses only (InvestCheck, 0.7.113; BuildCardCheck 11, 0.7.122): consider()'s answer to an order with `cash` in the till and `perUnitProfit` a building - the largest slice that carries the interest on its whole cost. |
| 8329 | 3 | `private boolean passesItsGates(BusinessInvestment.Decision decision, double cash, double perUnitProfit, long n)` | Whether n of the order pass every gate it was ordered under, asked of n itself just before buildFor() buys it (EVERY GATE, ASKED OF THE COUNT ITSELF; REV-ASH3's third look): no more than the planner asked for, the int... |
| 8334 | 6 | `private Afford largestSliceThatCarries(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | The largest slice of the order that carries its interest, and that the planner's staffing gate passes (REV-ASH3's third look) - see THE LARGEST SLICE, WITHOUT COUNTING TO IT. |
| 8342 | 3 | `static long largestSlice(long quantity, java.util.function.LongPredicate passes)` | largestSlice() for a test with no first slice that borrows to look at: the countdown's slices, doubling down and halving. |
| 8364 | 41 | `static long largestSlice(long quantity, java.util.function.LongPredicate passes, java.util.function.LongSupplier borrowsFrom)` | The largest n from 1 to quantity that passes, 0 for none, found as THE LARGEST SLICE, WITHOUT COUNTING TO IT says: the countdown's first COUNTDOWN_SLICES, then doubling down, then halving - and, when the caller names ... |
| 8407 | 90 | **type** `private final class Slices` | One order's slices, each asked as the countdown asked it (until 0.7.54, consider()'s loop). |
| 8417 | 6 | `Slices(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` _(in Game.Slices)_ | a count carried its interest and the planner's staffing gate refused it (REV-ASH3's third look) |
| 8425 | 4 | `long firstThatBorrows(long q)` _(in Game.Slices)_ | The first slice the till does not pay for, which largestSlice() looks at (OS1): one more than the largest whose cost the till covers, quantity + 1 when it covers the order, 0 under a ban (no slice that borrows is built). |
| 8431 | 21 | `boolean passes(long n)` _(in Game.Slices)_ | Whether n of them carry the interest on their whole cost (0.7.113); what failed at prime and the rate at the whole order are kept for the refusal. |
| 8460 | 6 | `boolean passesAll(long n)` _(in Game.Slices)_ | Whether n of them pass every gate the order was ordered under, each asked of n itself (REV-ASH3's third look): the interest on their whole cost and the money gate (passes()), then the planner's own staffing gate (Busi... |
| 8468 | 5 | `boolean carriesAtPrime(long n, double on)` _(in Game.Slices)_ | Whether n of them would carry the interest on `on` at prime and the sector's record - their whole cost since 0.7.113 (orderGate()), grown over the wait at that rate since BA1. |
| 8475 | 12 | `void askPrimeOfTheRest(long q)` _(in Game.Slices)_ | When none passes: whether any of the q slices would have carried it at prime - every slice to PRIME_SCAN_SLICES, the four that decide it past that, and under a ban the last the till pays for. |
| 8489 | 5 | `void askPrime(long n)` _(in Game.Slices)_ | Whether n of them would have carried it at prime, as the countdown asked it of a slice that failed. |
| 8495 | 1 | `Afford result(long quantity)` _(in Game.Slices)_ |  |
| 8499 | 1 | **type** `private record Judged(double rate, double tested, boolean askedDesk)` | The rate a slice is judged at: the loan's, and the one tested - a bond's blended with the bank's where one is cheaper and raises it all; and whether the bond desk was asked. |
| 8502 | 25 | `private Judged judged(String sector, double borrowed)` | ...for a slice of `sector`'s that borrows `borrowed`. |
| 8542 | 4 | `public boolean carriesItsWholeCost(String sector, BuildingsTemplate t, long n, double earns, double cost)` | Whether an order by `sector` costing `cost` and earning `earns` a month would carry the interest on its whole cost, as consider() asks each slice (ON ITS WHOLE COST, 0.7.113): it earns something, and at least PROFIT_O... |
| 8560 | 6 | **type** `public record InterestTest(double earns, double cost, double on, double carry, double rate, double real, do...` | carriesItsWholeCost()'s question with its figures (0.7.122, batch C1), for the build card's interest gate (BuildCard, INTEREST), so the card says what consider() would and works none of it out itself: what the order e... |
| 8564 | 1 | `public double needs()` _(in Game.InterestTest)_ | What it must earn a month to carry it: PROFIT_OVER_INTEREST times a month's interest (on the cost grown over the wait, BA1), the bar servicesItsOwnDebt() holds it to. |
| 8568 | 11 | `public InterestTest interestTest(String sector, BuildingsTemplate t, long n, double earns, double cost)` | ...for an order of `n` of `t` by `sector` costing `cost` and earning `earns` a month, its till and what it holds abroad paying first; the cost grown over that order's wait (BA1). |
| 8592 | 1 | `public ham.citybuildersim.sectors.SpreadPlanner.MoneyGate orderGate()` | The rule consider() tests orders by: ON_ITS_WHOLE_COST unless a check or a probe set another. |
| 8595 | 3 | `public void setOrderGate(ham.citybuildersim.sectors.SpreadPlanner.MoneyGate gate)` | A check's or a probe's: tests every order consider() weighs by another rule (the counterfactual); null puts the whole cost back. |

### THE LANDLORDS' MORTGAGES (0.7.11) (lines 8599-8725)

| line | len | member | says |
|---:|---:|---|---|
| 8656 | 3 | `private boolean buysOnMortgage(BusinessInvestment.Decision decision)` | True for an order bought on an insured mortgage: a residential building the landlords order. |
| 8661 | 4 | `public boolean buysOnMortgage(String sector, BuildingsTemplate t)` | Whether this sector buys this building on an insured mortgage: a landlord's home (0.7.11) - the rule consider() and financingOf() share. |
| 8682 | 4 | `private double orderCostOf(BusinessInvestment.Decision decision, long quantity)` | What consider() sizes an order of `quantity` at and raises its owners' money on: a landlord's home at the door's own price (doorPriceOf()), every other order at the planner's (BusinessInvestment.getCostOf()). |
| 8688 | 4 | `public double doorPriceOf(BuildingsTemplate t, long quantity)` | What buildFor() charges for `quantity` of these, as it reads them: the quote's total and the plot at its zone's price. |
| 8706 | 19 | `public double[] financingOf(String sector, BuildingsTemplate t)` | HOW ONE OF THESE WOULD BE PAID FOR (0.7.75, the sector statements' R4): consider()'s split of an order of one, read and never acted on - what it would cost (BusinessInvestment.getCostOf(); a landlord's home at the doo... |

### the lender's test for one home, for the build card (I13-L) (lines 8726-8972)

| line | len | member | says |
|---:|---:|---|---|
| 8729 | 2 | **type** `private record LenderReading(java.util.function.LongToDoubleFunction costOf, double insured, double tested,...` | What the lender reads for an order: what n cost, the insured rate and the real rate it is tested at, one's rent net of carrying it, and Mortgage.decide()'s answer. |
| 8733 | 5 | `private LenderReading lenderReads(BuildingsTemplate t, long quantity, double cash, double perUnitRent)` | The lender's reading of an order of `quantity` with `cash` in hand - the one call the landlords' order (considerOnMortgage()) and the build card (lenderTest()) both make, so they cannot disagree. |
| 8740 | 12 | `private LenderReading lenderReads(BuildingsTemplate t, long quantity, double cash, double perUnitRent, HousingMarket.Forecast f...` | ...on a forecast in hand (KT3), {@code perUnitRent} what one of the {@code quantity} lets for on it. |
| 8764 | 29 | **type** `public record LenderTest(double cost, double cash, double rent, double noi, double insured, double tested, ...` | THE LENDER'S TEST FOR ONE LANDLORD'S HOME (I13-L; the card's door, as interestTest() is the INTEREST gate's): its cost, the funds the landlord would put in (financingOf(): its till, its money abroad and what its owner... |
| 8768 | 1 | `public boolean passes()` _(in Game.LenderTest)_ | Whether the lender writes it (or the landlord's funds buy it outright). |
| 8771 | 1 | `public boolean outright()` _(in Game.LenderTest)_ | The landlord's own funds cover the whole cost: no lender to ask. |
| 8774 | 1 | `public boolean shortOfDown()` _(in Game.LenderTest)_ | Not even one: the funds do not put the down payment on it. |
| 8777 | 1 | `public double down()` _(in Game.LenderTest)_ | The down payment the lender asks of the landlord's own funds on this cost (Mortgage.ownFundsFor()). |
| 8780 | 1 | `public double loan()` _(in Game.LenderTest)_ | What the lender lends against it: the shortfall the funds leave, once the fee is paid (Mortgage.loanFor()); nothing outright. |
| 8783 | 1 | `public double payment()` _(in Game.LenderTest)_ | The monthly payment the test reads, on that loan with the premium added, the shortfall grown over the wait by the carry (BA1); nothing outright. |
| 8786 | 3 | `public double coverage()` _(in Game.LenderTest)_ | The rent's cover of that payment (net operating income over it), the figure the lender asks asks() of; NaN where it is not read - outright, or short of the down payment. |
| 8791 | 1 | `public double asks()` _(in Game.LenderTest)_ | What the lender asks of that cover: Mortgage.MORTGAGE_DEBT_COVERAGE. |
| 8795 | 5 | `public LenderTest lenderTest(String sector, BuildingsTemplate t)` | The lender's test for one of this landlord sector's homes, as the order would meet it now; null for a building the sector does not buy on a mortgage (buysOnMortgage()). |
| 8802 | 9 | `LenderTest lenderTest(String sector, BuildingsTemplate t, double rent, HousingMarket.Forecast forecast)` | ...on what one lets for and the housing forecast it was read on, in hand (KT3): what a draw that has just weighed the home hands it; no forecast off the typed market. |
| 8818 | 4 | `private boolean lendsOn(BusinessInvestment.Decision decision, double cash, double perUnitRent, long n, HousingMarket.Forecast f...` | Whether the landlords' n pass every gate they were ordered under, asked of n itself just before buildFor() buys them (EVERY GATE, ASKED OF THE COUNT ITSELF; REV-ASH3's third look): no more than the planner asked for, ... |
| 8831 | 108 | `private void considerOnMortgage(BusinessInvestment.Decision decision, String slot, double cash, double perUnitRent)` | The landlords' order, on a mortgage: the largest slice of it the landlord's own funds can put down on and the lender's test passes, of what the planner asked for (Mortgage.decide(), which halves since 0.7.54) - and th... |
| 8946 | 26 | `private String doorTrimmed(String refusal, long asked, long built, boolean mortgaged)` | The advisor's words for an order the door cut down (HN1): from what the planner asked, by the door's first no, to what was built - on a mortgage, or bought outright when the smaller order needed none (REV-HN1-1: "15% ... |

### a project's order at the door (FB15, HN1-B) (lines 8973-9067)

| line | len | member | says |
|---:|---:|---|---|
| 8976 | 18 | `private static Investor lenderWatched(Investor payer, boolean[] door)` | The payer, with its lender's no and its borrowing noted in `door` ({said no, borrowed}): consider() asks a smaller order again only after the lender's no. |
| 8996 | 8 | `private static String projectRefusal(BusinessDebtManager credit, String sector)` | Which of canFundProject()'s refusals the lender's no to a project's order was, in its own order: the default point is read before the capital rule. |
| 9006 | 4 | `private static boolean halfMayPass(String refusal)` | Whether the lender's no lets half the order be asked again (REV-FB15): a ban, as a banned sector builds what its till buys, the bank's capital rule, and the large-exposure limit, which a smaller loan the firms have ro... |
| 9012 | 8 | `private static String projectDoorTrimmed(String refusal, long asked, boolean borrowed)` | The advisor's words for a project's order the door cut down (HN1-B): for the bank's capital or its large-exposure limit (REV-LE1), on a smaller loan or bought outright, or for a ban, bought outright. |
| 9029 | 3 | `public java.util.Set<String> getRefusedByLender()` |  |
| 9033 | 3 | `public java.util.Set<String> getHeldForDownPayment()` |  |
| 9046 | 21 | `private Investor mortgageInvestor(final String sector, final String[] refusal)` | One sector's cash and its insured-mortgage lender, as a payer: what sectorInvestor() does with its till, and a mortgage where that would borrow a loan. |

### THE PLANT'S MATERIAL, TO THE BUILDERS (0.7.8) (lines 9068-9155)

| line | len | member | says |
|---:|---:|---|---|
| 9106 | 2 | **type** `public record Salvage(String seller, String building, long buildings, double units, double price, double pa...` | One building type's material, sold this month: whose, how many buildings, the units, the price a unit, what the builders paid for what they could afford, the units they could not pay for, and which rule retired it. |
| 9110 | 1 | **type** `public record Retirement(String sector, long buildings, boolean distress, double plotPaid, double materialP...` | Actual retirement receipts before debt repayment, including plant with no saleable material (QR1); observed as paid, not reconstructed from closing cash. |
| 9114 | 1 | `public void watchRetirements(java.util.function.Consumer<Retirement> watch)` | A run's observer, not saved state: receives each completed retirement once, including zero receipts (QR1). |
| 9121 | 3 | `public java.util.List<Salvage> getSalvageThisMonth()` | Every sale of scrapped plant's material this month. |
| 9126 | 3 | `public double getSalvageThisMonth(String sector)` | What this sector's cash moved by on scrapped plant's material this month: paid out by the builders, received by the seller as a negative - signed like what it spent on premises, of which it is a part. |
| 9131 | 1 | `public double getSalvageUsedThisMonth()` | Units of material the builders drew from their salvage this month instead of buying. |
| 9134 | 21 | `private double sellMaterialToTheBuilders(BusinessInvestment.Decision decision, long scrapped, Investor seller, boolean distress)` |  |

### A BOND OR THE BANK, FOR A BUILDING (0.7.12) (lines 9156-9509)

| line | len | member | says |
|---:|---:|---|---|
| 9169 | 5 | `private BusinessDebtManager.Plan financeProject(String sector, double amount, double loanRate)` | How a building's borrowing would be financed now: a bond, the bank, or both. |
| 9186 | 20 | `public static String financingWords(BusinessDebtManager.Plan plan)` | THE ADVISOR'S WORDS FOR HOW A BUILDING WAS FINANCED (0.7.12): the bond and its coupon against the bank's rate when a bond was no dearer, and the bank's part beside it; the bank, and what the book would have cleared at... |
| 9208 | 3 | `public static double grossedForFee(double purpose)` | The loan that hands `purpose` once its fee is kept back (0.7.12, round 5): the shortfall desk's gross-up (0.7.7), for a building's loan. |
| 9213 | 102 | `private Investor sectorInvestor(final String sector)` | Wraps one sector's cash and credit line as a payer. |
| 9324 | 1 | `public double getBankedClearedAtLoad()` |  |
| 9327 | 3 | `public ServicesManager getServicesManager()` | Read-only access for the utilities and construction screens. |
| 9349 | 27 | `public int getConstructionOutput()` | This month's effective construction output: the sector's capacity scaled by how well it is staffed and by what the roads will carry. |
| 9385 | 5 | `public int getConstructionOutputAtEveryPost()` | What the builders would do this month with every post offered, at the city's fill (0.7.17): the figure getConstructionOutput() was before the builders laid idle crews off. |
| 9392 | 6 | `public int getBuildingOutputAtEveryPost()` | ...and what that leaves for the sites after repairs with every post offered; fittings add a finite priority delay to the wait, not a permanent capacity loss (R1d). |
| 9400 | 4 | `private int buildingOutputAtEveryPostNow()` | getBuildingOutputAtEveryPost()'s figure, found as the city stands. |
| 9414 | 3 | `public double orderWaitOutput()` | The site output an order's wait is read at, for the interest on it (BA1; BusinessInvestment.carryOf(), THE INTEREST ON THE WAIT): the builders' output for the sites after the repairs, every post offered, plus the fore... |
| 9427 | 11 | `void strikeBuildersCrews()` | The builders strike the month's crews (0.7.17): the work ahead - the repairs of the city standing now and every point still owed on site after this month's advance - against what their depots would do with every post ... |
| 9450 | 5 | `public double getHousingMaintenancePoints()` | Construction points the housing stock consumes just standing there. |
| 9467 | 3 | `public double getMaintenancePoints()` | The same figure for EVERY category, which is what comes off the month. |
| 9504 | 5 | `public int getBuildingOutput()` | What is left of the month's output for the SITES. |

### THE FOREIGN CREWS (FC1; always on offer since FC2) (lines 9510-9597)

| line | len | member | says |
|---:|---:|---|---|
| 9528 | 4 | **type** `public record ForeignOffer(int points, double pricePerPoint, double excessShare, double exportPricePerPoint)` | What the foreign contractor puts into the sites this month, as it was offered before the advance: the points (a whole number, as the sites' output is), his price a point and the excess share in it - the price and shar... |
| 9539 | 4 | `public BuildingManager.OrderAbroad abroadOfOrder(BuildingsTemplate t, long n)` | The foreign crews' part of an order of {@code n} of {@code t} placed now (REV-FC2): its buildings past the threshold, their points and the share they go to the crews at (BuildingManager.abroadOfOrder(), on the order's... |
| 9556 | 13 | `public ForeignOffer foreignCrewsOffer()` | The contractor's month, offered: his book cut first to what is still owed on site (Construction.capForeignBook(); a cancelled order left it when it stopped, FC1b), the points the orders billed since the last offer han... |
| 9579 | 18 | `public void settleForeignCrews(ForeignOffer offer, double pastOwnMonth)` | The contractor's month settled, after the sites advanced: he built what the sites took past the city's own month (`pastOwnMonth`, the points built less the builders' site output), never more than he offered; his book ... |

### THE CHOICES THAT USE THE FOREIGN CREWS (FC2b, 2026-11-24) (lines 9598-10368)

| line | len | member | says |
|---:|---:|---|---|
| 9620 | 44 | `public void investorsHandAbroad()` | The businesses' choice, once a month, before the month's offer (SimulationEngine.simulateMonth(): so the offer prices the crews' load with any new site in it): each payer that is a sector (not the city, not the builde... |
| 9666 | 3 | `private static String abroadCount(double n)` | A count of buildings for the log: whole when it is, one place otherwise (a share of a stack is not always whole). |
| 9671 | 3 | `private static String abroadMonths(double months)` | A wait for the log: "12 months", or "never" for one that does not end. |
| 9676 | 7 | **type** `public record AbroadCard(boolean open, String why, String key, String building, double points, double pace,...` | The city's card for one of its sites (abroadPreview()): open with its figures, or not open with the reason in {@code why}; the months saved are endless when the wait at home is. |
| 9679 | 3 | `static AbroadCard closed(String why, String key, String building)` _(in Game.AbroadCard)_ | A card that is not open: the reason, the site's key and name, every figure nothing. |
| 9692 | 18 | `public AbroadCard abroadPreview(String key)` | The city's card for one of its sites (FC2b; the Construction screen): what handing the site to the foreign crews would take and bring, as handSiteAbroad() would strike it now. |
| 9712 | 4 | `private BuildingManager.AbroadTerms cityAbroadTerms(String key)` | The terms the city's share of a site would be handed on now (abroadPreview(), handSiteAbroad()): null for no stack or nothing to hand. |
| 9725 | 30 | `public String handSiteAbroad(String key)` | The city hands one of its sites to the foreign crews (FC2b), per building, as the player chooses it (Jerus: "if roads are causing the issues then you could pay more to get just roads fixed"): null once handed, else wh... |
| 9762 | 8 | `public void settleCrewsOnSites()` | The crews on the sites handed them, settled after the sites advanced (FC2b): the builders pay the foreign crews for the points they built this month on those sites (BuildingManager.getAbroadPointsBuilt(), getAbroadBil... |
| 9785 | 10 | `private void chargeFreight()` | THE RAILWAY'S MONTH, and the band it leaves behind. |
| 9807 | 3 | `double portsBill()` | The sea terminals' repairs, a month: their upkeep, the berths the city keeps as landlord, paid with transit's bill (TreasuryLine.TRANSIT); nothing with no terminal. |
| 9836 | 81 | `private void chargeBuildingMaintenance()` | The month's repairs: real estate pays, construction is paid, and the materials are actually consumed. |
| 9927 | 1 | `public double getCityMaintenancePaid()` |  |
| 9932 | 4 | `public long getConstructionMaterials()` |  |
| 9936 | 4 | `public double getInterestRate()` |  |
| 9940 | 3 | `public boolean isGraphsEnabled()` |  |
| 9943 | 3 | `public boolean isReportsEnabled()` |  |
| 9970 | 118 | `public int simulateMonths(int months)` | Runs up to {@code months} monthly cycles, stopping early only if a month throws (below). |
| 10090 | 29 | `private void captureSkipSnapshot(boolean atStart)` | One end of the fast-forward diff. |
| 10119 | 1 | `public boolean hasNewReceipt()` |  |
| 10120 | 1 | `public void clearReceipt()` |  |
| 10122 | 3 | `public double calculateTotalCost(BuildingsTemplate selected, int quantity)` |  |
| 10136 | 232 | **type** `public static final class BuildQuote` | Everything the build screen shows about an order, worked out ONCE. |
| 10224 | 7 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ |  |
| 10233 | 7 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the bitumen its paving takes, quoted (Markets.quote()), and the refiners' sales tax rate it is credited at (0.7.83). |
| 10242 | 9 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the foothill preparation an order carries (ET2): the sticker already holds prepCost, the money for prepPoints. |
| 10253 | 10 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the works a run's land needs on the city's ground (ET4): the sticker already holds worksCost, the money for worksPoints. |
| 10265 | 12 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the span of a long bridge (ET6): the sticker already holds bridgeCost, the money for bridgePoints. |
| 10279 | 50 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the deep-water works of a floating platform or its well (DW1): the sticker already holds deepWaterCost, the money for deepWaterPoints. |
| 10336 | 4 | `BuildQuote withFitout(Fitout fit)` _(in Game.BuildQuote)_ |  |
| 10350 | 1 | `BuildQuote withAbroad(double[] work)` _(in Game.BuildQuote)_ |  |
| 10352 | 6 | `BuildQuote withAbroad(double points, double share, double pricePerPoint)` _(in Game.BuildQuote)_ |  |
| 10360 | 1 | `public Fitout fitout()` _(in Game.BuildQuote)_ | ...that equipment; null for a quote of no template's order (a shell's restart: its buildings keep their own). |
| 10363 | 1 | `public double boughtInCost()` _(in Game.BuildQuote)_ | What had to be bought beyond the yard - the plant's and the world's together. |
| 10366 | 1 | `public double unitsBeyondYard()` _(in Game.BuildQuote)_ | The material units the crews will draw beyond the yard, which the allowance was priced on. |

### THE BUILDERS' PRICE (0.7.19) (lines 10369-10773)

| line | len | member | says |
|---:|---:|---|---|
| 10425 | 5 | `private String ownerOfOrder(BuildingsTemplate t)` | Who ordered a building of this kind, for a save that did not say (OLD CONTRACTS): its sector; retail for the bank's branch, as it pays for them (BusinessInvestment.planBank()); the city for the rest. |
| 10439 | 6 | `private double recoveredOnOldContract(String payer, BuildingsTemplate t)` | ...and the share of the tax on it that owner gets back, for the same save (revised 0.7.19): on the tax a building of it carries at today's price (EconomyManager.taxRecoveredShare()). |
| 10459 | 18 | `private double depotWageBillPerPoint(boolean today)` | A Construction Depot's posts - the builders' own job mix - at today's wages or at the founding ladder (PayTier, in today's unit), over the points it makes. |
| 10479 | 3 | `private double buildersSalesRate()` | The builders' sales tax rate, and the materials plant's: the two the quote is grossed up and credited at. |
| 10482 | 3 | `private double plantSalesRate()` |  |
| 10493 | 5 | `private double billableMaterial(double salvageCost, double plantCost, double importCost)` | What a draw of material cost the builders, as they bill it on (0.7.19): the salvage at what they paid for it, the plant's net of the credit they claim on it, the world's at its landed cost (its tax is charged and cred... |
| 10509 | 6 | `public BuildQuote quoteBuild(BuildingsTemplate selected, long quantity)` | THE INVOICE. |
| 10517 | 3 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds)` | ...against a yard holding `yardHolds` units (0.7.40): an order in a run, priced on the yard the orders before it leave (buildRunInvoice()). |
| 10522 | 3 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead)` | ...and with `bitumenAhead` tonnes of the refiners' bitumen taken by the orders before it in a run (0.7.83; drawBitumen()). |
| 10527 | 4 | **type** `private record GroundAhead(double ground, double works, double runs, double prepared, java.util.Map<Integer...` | What the orders before one in a run have taken of the ground (ET2): their square feet, the part of it works's (and, ET4, the part runs'), and the foothill their orders prepare (buildRunInvoice()); and (FC1) the points... |
| 10529 | 1 | `GroundAhead(double ground, double works, double runs, double prepared)` _(in Game.GroundAhead)_ |  |
| 10535 | 4 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead, GroundAhead ahead)` | ...and with the ground the orders before it in a run take (ET2): the foothill it prepares is what placing it after them would ask. |
| 10546 | 3 | `public BuildQuote quoteBuildOn(BuildingsTemplate selected, long quantity, int asked)` | What an order for a landmass costs (ET5): the quote of a sea terminal ordered for `asked` - Landmasses.CHOSEN (the card's pick, else the rule), RULE or an id - priced on that landmass's pad and the room it stands on, ... |
| 10550 | 76 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead, GroundAhead ahead...` |  |
| 10639 | 10 | `private double[] abroadWork(BuildingManager.OrderAbroad abroad, Fitout fit, long quantity, double prepPoints, double worksPoint...` | An order's work abroad as its quote hands it (REV-FC2, the second review): its buildings' points past the threshold (BuildingManager.abroadOfOrder()) and the same share of its preparation, works, bridge and deep water... |
| 10651 | 4 | `private static double pointsEach(BuildingsTemplate t, BuildQuote quote)` | One building's construction points as an order's quote froze them (R1e): its fitout's, the template's own without one. |
| 10660 | 3 | `private static double leftOffPoints(Fitout fit, long quantity)` | The work an order of `quantity` with this fitout does not owe (R1e): its pieces' left off, negative, as the extra points the waits take beside a pad's preparation (BuildingManager.orderPoints()); 0, to add nothing, fo... |
| 10669 | 4 | `private BuildingsTemplate preparationAnchor()` | The House the foothill's preparation is priced on (ET2; SitePreparation): the template named "House", with points to build it and a founding price. |
| 10678 | 5 | `public double preparationPoints(double sqFt)` | Construction points to prepare `sqFt` square feet of foothill: SitePreparation's dollars a m2 over the House's founding cash cost a point, so the points move with nothing but the work. |
| 10689 | 4 | `public double preparationCost(double points)` | What those points cost the builders' customer, before the builders' tax: the builders' price for house work today - the House's non-material cost over its points (BuildingManager.nonMaterialCost()) - so it keeps up wi... |
| 10703 | 5 | `private void notePreparation(BuildQuote quote)` |  |
| 10710 | 1 | `public int preparationOrders()` | How many orders carried a foothill preparation over this game's life: counted from this game's start, not saved. |
| 10713 | 1 | `public double preparationPointsBilled()` | ...the construction points they owed. |
| 10716 | 1 | `public double preparationMoneyBilled()` | ...and their money, before the builders' tax. |
| 10719 | 1 | **type** `private record RunWorksNeed(double sqFt, double points, double cost, double[] mix)` | What a run's order needs built on the city's slopes (ET4): the land priced, the construction points, their money before the builders' tax, and the shares of {flat, foothill, steep, very steep} they were priced at. |
| 10729 | 14 | `private RunWorksNeed runWorksFor(BuildingsTemplate run, long quantity)` | The cuts, viaducts and tunnels a highway or a railway order needs (ET4; RunWorks, spec-earth2-terrain 4.3): the run's land times the works a m2 needs at the city's own mix of dry ground (RunWorks.usdPerM2OfMix(): the ... |
| 10745 | 4 | `public double runWorksCost(BuildingsTemplate run, long quantity)` | What the cuts, viaducts and tunnels of an order of these would cost, before the builders' tax (runWorksFor()); 0 for every order but a run's on a city with ground above flat. |
| 10759 | 5 | `private void noteRunWorks(BuildQuote quote)` |  |
| 10766 | 1 | `public int runWorksOrders()` | How many orders carried the works of a run over a city's slopes over this game's life: counted from this game's start, not saved. |
| 10769 | 1 | `public double runWorksPointsBilled()` | ...the construction points they owed. |
| 10772 | 1 | `public double runWorksMoneyBilled()` | ...and their money, before the builders' tax. |

### BITUMEN FOR THE PAVING (0.7.83, batch O6; docs/studies/spec-oil.md 2.5) (lines 10774-11066)

| line | len | member | says |
|---:|---:|---|---|
| 10800 | 6 | `public double bitumenFor(BuildingsTemplate t)` | Tonnes of bitumen one of these takes (0.7.83): a road - INFRASTRUCTURE with road capacity - past a Gravel Road's material, its surface's tonnes at BITUMEN_BINDER_SHARE; none for anything else, and none in a catalogue ... |
| 10808 | 3 | `public double bitumenForPaving()` | ...and one gravel road paved (0.7.83): a Paved Road's less a Gravel Road's, which is a Paved Road's - the bed has none. |
| 10813 | 3 | `private double refinersSalesRate()` | The refiners' sales tax rate: the builders' credit on the bitumen they buy from them (0.7.83). |
| 10820 | 1 | `public double getBitumenTonnes()` |  |
| 10821 | 1 | `public double getBitumenCost()` |  |
| 10822 | 1 | `public double getBitumenImported()` |  |
| 10831 | 8 | `public Markets.Draw drawBitumen(double tonnes)` | Draws an order's bitumen (0.7.83): the builders buy it as they buy the material beyond the yard (drawMaterials()), off the refiners' tanks and the rest from the world (Markets.draw()), booked in their ledger and bille... |
| 10849 | 8 | `public double quoteMonths(BuildingsTemplate template, long quantity)` | Months an order would take to finish (0.7.17): the wait every planner reads for its lead time and order size - BuildingManager.waitFor(), the order's points over the share of the site output it would get beside everyt... |
| 10866 | 5 | `public double onSiteMonths(BuildingsTemplate template)` | Months what is on site of one building would take to finish (0.7.20): the same wait at the same output as quoteMonths(), with no order added - BuildingManager.waitOnSite(). |
| 10878 | 4 | `public BuildingManager.Plan sitesPlan()` | The month's crews site by site as the month's advance takes them (ASH1): the city's crews at the builders' output and the foreign contractor's month as last settled (Construction.getForeignPointsThisMonth(), a saved r... |
| 10898 | 15 | `public double sitePaceMonths(String key, BuildingManager.Plan plan)` | ASH1 finding 8: months a site's points still owed take at this month's pace, with its own PW2 floor (REV-SW3), not the rule's wait (siteMonths(): its points over its weight's share with every other site held at its sh... |
| 10915 | 4 | `private double abroadWorkOf(String key)` | The foreign crews' month on the part of a site handed to them, as BuildingManager.advanceConstruction() builds it: the least of what is owed abroad and their pace; 0 with none handed. |
| 10921 | 1 | `public double sitePaceMonths(String key)` | ...at this month's plan of the sites (sitesPlan()); a reader of many sites strikes the plan once and passes it. |
| 10924 | 3 | `public double onSitePaceMonths(BuildingsTemplate template, BuildingManager.Plan plan)` | ...a building's site, by its key; 0 for none. |
| 10929 | 1 | `public double onSitePaceMonths(BuildingsTemplate template)` | ...at this month's plan of the sites. |
| 10932 | 1 | **type** `public enum SiteProgress` | How a site stands in this month's plan of the sites: built on, waiting while the order gives the crews the rule would give it to a site ahead, or given no crews at all. |
| 10935 | 1 | **type** `public record SiteLeft(SiteProgress progress, double months)` | A site's standing and its months left (sitePaceMonths()), the pair a screen's line on a site reads. |
| 10947 | 7 | `public SiteLeft siteLeft(String key, BuildingManager.Plan plan)` | A site's standing this month and its months left, decided on the month's plan as the advance takes it (sitesPlan(): the city's crews and the foreign contractor's month), so a site his crews build is built on whatever ... |
| 10967 | 4 | `public double siteMonths(String key)` | ONE WAIT FOR A SITE (0.7.22, after the docs pass): months a site on site would take at today's queue - a stack's by its key, or a demolition's - at the output the quote reads. |
| 10980 | 3 | `public double quoteCityMonths(BuildingsTemplate template, long quantity)` | ...and what a city order of n of these would wait if placed now (0.7.22, after the docs pass): quoteMonths() exactly with no order set and no rush on its site; otherwise where the order would land in the player's orde... |
| 10985 | 4 | `public double quoteCityMonths(BuildingsTemplate template, long quantity, double extraPoints)` | ...with `extraPoints` more owed on its site than its buildings' own (ET2: a foothill pad's preparation, BuildQuote.prepPoints); quoteCityMonths() exactly for none. |
| 11016 | 22 | `Markets.Draw drawMaterials(double units, boolean yardFirst)` | Package-private since SQ1b: BuildingStackCheck draws through it yard first, as the month's maintenance does, which nothing public reaches. |
| 11049 | 9 | `public void drawSiteMaterials(double units)` | The month's draw for the sites: what the work the crews just delivered was owed in material, summed by BuildingManager.advanceConstruction() over every stack in proportion to the points it advanced. |

### MATERIAL AT THE PRICE WHEN IT IS USED (0.7.19) (lines 11067-11160)

| line | len | member | says |
|---:|---:|---|---|
| 11097 | 31 | `public void settleSiteContracts(java.util.List<BuildingsStacks.Due> dues)` | Settles the month's site work with the owners who ordered it. |
| 11134 | 7 | `private double deliverYardToSites(BuildingsTemplate template, double needed)` | The yard's share of a new order, delivered to the sites the day it is placed - the units the quote priced as free (see quoteBuild), taken off what the sites still owe so the monthly draws buy only the rest. |
| 11157 | 3 | `public void recogniseSiteWork(double earned, double pointsBuilt, double pointsAvailable)` | ...and the work those sites delivered is recognised in the same breath, into the same ledger. |

### THE PLAYER'S HAND ON THE QUEUE (0.7.22) (lines 11161-11633)

| line | len | member | says |
|---:|---:|---|---|
| 11194 | 3 | `public boolean isCitysToDemolish(BuildingsTemplate t)` | What can be demolished as the city's own: a building nobody in the private sector owns - but not the bank's branch, which retail paid for and the bank closes by its own rule (closeBranches()). |
| 11199 | 3 | `public boolean isBuyOutable(BuildingsTemplate t)` | What the city may buy out and demolish: a building a sector owns. |
| 11208 | 7 | **type** `public record DemolitionQuote(BuildingsTemplate template, long buildings, double points, BuildQuote price, ...` | A demolition, priced and laid out BEFORE the player commits: its work, its price, what it closes, what comes back and when. |
| 11213 | 1 | `public double salvageProceeds()` _(in Game.DemolitionQuote)_ | What the builders would pay for the material today, for as much as their cash covers. |
| 11217 | 8 | **type** `public record BuyOutQuote(DemolitionQuote demolition, String sector, double buildingValue, double ground, d...` | A buy-out, priced: the compensation, part by part, and the demolition after it. |
| 11221 | 1 | `public double compensation()` _(in Game.BuyOutQuote)_ | What the owner is paid. |
| 11223 | 1 | `public double total()` _(in Game.BuyOutQuote)_ | ...and what it all costs the city, the demolition included. |
| 11236 | 10 | `private BuildQuote demolitionPrice(BuildingsTemplate t, double workPoints, double points, double months)` | D. |
| 11248 | 29 | `public DemolitionQuote quoteDemolition(BuildingsTemplate t, long n)` | What demolishing n standing buildings of this kind would do and cost. |
| 11279 | 16 | `public DemolitionQuote quoteShellDemolition(ConstructionControl.Shell shell)` | A shell's demolition: DEMOLITION_SHARE of the work it holds, SALVAGE_SHARE of the material it drew to salvage (since 0.7.106; all of it until then), its ground. |
| 11297 | 4 | `private double demolitionMonths(BuildingsTemplate t, long n, double points)` | Months a demolition of these points would take at today's queue, at the output the quote reads. |
| 11310 | 16 | `public BuyOutQuote quoteBuyOut(BuildingsTemplate t, long n)` | E. |
| 11331 | 1 | `public String getLastHandRefusal()` |  |
| 11334 | 18 | `public boolean demolish(BuildingsTemplate t, long n)` | D. |
| 11354 | 41 | `public boolean buyOutAndDemolish(BuildingsTemplate t, long n)` | E. |
| 11397 | 23 | `public long demolishable(BuildingsTemplate t)` | How many of this kind stand that no demolition has been ordered for - nor, a gravel road, its paving (0.7.70). |
| 11425 | 3 | `public long standingToDemolish(BuildingsTemplate t)` | How many of a kind stand and are not already coming down: the count demolishable() takes its share of (UX23: the "of 18" in "17 of 18 can go"). |
| 11434 | 5 | `public String demolishHeldBack(BuildingsTemplate t)` | Why fewer of a kind can go than stand, in the model's words (UX23): LAST_DEPOT_WORDS for the builders' last depot (PT1-M4), and the port's own, "it is the port that links Island 2" (ET5 D11); null where none is held b... |
| 11441 | 6 | `private String linkingWords(BuildingsTemplate t, long n)` | Why a port cannot be demolished, if it is the one that links a landmass (ET5 D11): "it is the port that links Island 2"; null when it is not. |
| 11449 | 4 | `private boolean isBuildersDepot(BuildingsTemplate t)` | Whether this template is a builders' depot: owned by Construction and making building work. |
| 11459 | 10 | `private long otherBuildersDepotsStanding(BuildingsTemplate t)` | How many builders' yards and depots of any other Construction template stand and are not closing: one bought out and ordered demolished this month still stands until the month starts (closeDemolished()), and counting ... |
| 11471 | 17 | `private void placeDemolition(DemolitionQuote q, String from, double groundPaid)` | The demolition order every path shares: paid as a building order is, and the site put up, its buildings to close as the month starts (closeDemolished()). |
| 11499 | 13 | `private void closeDemolished()` | D. |
| 11514 | 24 | `public boolean demolishShell(int templateId)` | C. |
| 11546 | 20 | `public BuildQuote quoteRestart(ConstructionControl.Shell shell)` | C. |
| 11572 | 11 | `private static double shellPoints(ConstructionControl.Shell shell, BuildingsTemplate t)` | The points a shell's buildings take before any progress (R1e): those its orders fitted out (Shell.lots) at their fitout's, the rest at the template's; its buildings times the template's points, to the bit, with no lot... |
| 11585 | 10 | `private double shellValue(ConstructionControl.Shell shell, BuildingsTemplate t)` | ...and their work's non-material price today, before progress and scarcity: each at its fitout's (BuildingManager.nonMaterialCost()). |
| 11597 | 4 | `private double restartMonths(BuildingsTemplate t, long n, double pointsLeft, double ownPoints)` | A restart's wait, by the one wait (BuildingManager.restartWait()). |
| 11603 | 30 | `public boolean restartShell(int templateId)` | C. |

### F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70; ConstructionControl, F) (lines 11634-11812)

| line | len | member | says |
|---:|---:|---|---|
| 11637 | 1 | `private BuildingsTemplate paveFrom()` | The road the city can pave and the road it becomes, as this city's catalogue has them; null for one it has not. |
| 11638 | 1 | `private BuildingsTemplate paveTo()` |  |
| 11641 | 6 | `public long paveable()` | Gravel roads the city could pave now: standing, not ordered demolished, and not already being paved. |
| 11649 | 1 | `public long pavingNow()` | Gravel roads being paved now: their Paved Roads on site, the gravel roads still standing and carrying traffic. |
| 11652 | 4 | `public boolean isPavingSite(String key)` | Whether a site is the Paved Road site with paving on it, which is not stopped (ConstructionControl, F). |
| 11671 | 18 | `public BuildQuote quotePave(long n)` | F. |
| 11702 | 30 | `public boolean paveRoads(long n)` | F. |
| 11734 | 13 | `public boolean cancelSite(String key, boolean cancel)` | C. |
| 11755 | 8 | `public double[] cancelRefundNow(String key)` | C. |
| 11765 | 10 | `public boolean rushSite(String key, boolean on)` | B. |
| 11777 | 11 | `public boolean moveSite(String key, int by)` | A. |
| 11790 | 5 | `public void resetSiteOrder()` | A. |
| 11803 | 9 | `public double[] rushPreview(String key)` | B. |

### in the month (lines 11813-12122)

| line | len | member | says |
|---:|---:|---|---|
| 11822 | 1 | `public ConstructionControl.Events getControlThisMonth()` |  |
| 11823 | 1 | `public double getOvertimePaidThisMonth()` |  |
| 11824 | 1 | `public double getDemolitionSalvageThisMonth()` |  |
| 11831 | 91 | `public void settleConstructionControl(ConstructionControl.Events ev)` | Settles the month's events of THE PLAYER'S HAND ON THE QUEUE. |
| 11924 | 14 | `private double[] overtimeWagesByType(double premium)` | The overtime's wages by job type: the premium in the mix of a Construction Depot's posts at today's wages - the bill the premium was struck on (depotWageBillPerPoint()). |
| 11958 | 160 | `private void processBuildOrder(BuildingsTemplate selected, long quantity, boolean noConstruction, int landmass)` | them, and charge nothing for the construction. |
| 12121 | 1 | **type** `public enum BuildResult` |  |

### HALF THE PRACTICE, BEFORE THE DOORS OPEN (2026-09-12) (lines 12123-12442)

| line | len | member | says |
|---:|---:|---|---|
| 12138 | 4 | `public double licencesNeededFor(BuildingsTemplate template, long quantity)` | Spare licences the city holds against what this order would need staffed. |
| 12144 | 4 | `public double licencesNeededFor(NewUnit unit, long quantity)` | ...for one new building already resolved (QN1): its own licensed posts. |
| 12156 | 5 | `public boolean hasLicencesFor(BuildingsTemplate template, long quantity)` | Can the city staff the core of this building's practice? |
| 12174 | 1 | `public long minesCommitted()` | Mines standing, being built, or already ordered. |
| 12177 | 1 | `public long wellsCommitted()` | ...and the Oil Wells standing, being built or ordered (0.7.62): one an oil site - since 0.7.91 the land wells and the platforms' wells. |
| 12180 | 1 | `public long landWellsCommitted()` | The land wells standing, being built or ordered (0.7.91): what the dry sites are counted against - every oil well until the platforms' came. |
| 12183 | 1 | `public long platformWellsCommitted()` | ...and the platforms' wells (0.7.91): what the platforms' slots are counted against. |
| 12186 | 12 | `private long committedWhere(java.util.function.Predicate<BuildingsTemplate> which)` | The buildings `which` picks, standing, on site or ordered. |
| 12208 | 3 | `public long committedOn(Resource r)` | The buildings that stand on a resource's sites - standing, on site or ordered (0.7.62): every template whose site is the resource's (siteOf()) - and since 0.7.91 not an offshore platform's jacket, which stands on its ... |
| 12218 | 3 | `public long committedOn(Resource r, Deposit.FieldType type)` | ...and the sites taken by the buildings that stand on one type of the resource's fields (0.7.110, batch I1; spec-materials 2.4): `type` null counts those on ANY - the Iron Mine's until batch I5, none of iron's since (... |
| 12230 | 12 | `public java.util.List<LandManager.Claim> claimsOn(Resource r)` | The works standing on a resource's sites, by template (0.7.124, batch I5; spec-materials 2.4): each one's type (null for ANY), the sites it takes and how many stand, are on site or ordered - the standing claims LandMa... |
| 12251 | 3 | `static boolean packs(BuildingsTemplate t)` | Whether an order for this building is placed on the city's fields by packing (0.7.124, batch I5): a works on the sites of a resource whose fields have types (Resource.hasTypes() - iron, and coal, stone and copper sinc... |
| 12255 | 15 | `private long committedOn(Resource r, Deposit.FieldType type, boolean everyType)` |  |
| 12279 | 10 | `public long committedFor(BuildingsTemplate t)` | What an order for this building is counted against its sites with (0.7.91, batch O10): a land well the land wells, a platform's well the platforms' wells, a platform's jacket the jackets on site (those standing have t... |
| 12301 | 3 | `public static Resource siteOf(BuildingsTemplate t)` | The resource whose sites a building stands on (0.7.62): iron for an Iron Mine, oil for an Oil Well; null for anything else. |
| 12312 | 3 | `public static boolean standsAnywhere(BuildingsTemplate t)` | Whether a building is a works that may stand on any ground (ET2, spec-earth2-terrain 3.2 and 4.4): every template with a site (siteOf()) - the mines, the quarries, the wells and the platforms, a pit and its benches be... |
| 12324 | 5 | `public static boolean isRun(BuildingsTemplate t)` | Whether a building is a run (ET4, spec-earth2-terrain 4.3): a highway or a railway line, laid in a line across the land - the Elevated Highway, and the rail TRACK (the Rail Spur, the Freight Line), not the Rail Termin... |
| 12331 | 3 | `public static LandManager.Use groundUse(BuildingsTemplate t)` | What a template's ground is used for (ET4): a works's if it stands anywhere (standsAnywhere()), a run's if it is a highway or a railway line (isRun()), a building's otherwise. |
| 12341 | 5 | `void pushLandByRelief()` | Hands the books the land office's classes of ground (ET3, spec-earth2-terrain 5.3): the prices of a square foot of foothill and of steep ground (flat's is the land's price, pushed beside it), whether the city owns onl... |
| 12348 | 4 | `private void pushLandUse()` | ...and the ground in use alone, as the month closes (the buildings its orders put up included), the prices staying the ones the month began with. |
| 12371 | 3 | `public boolean hasDepositFor(BuildingsTemplate template, long quantity)` | Whether this order can go ahead on the ore the city owns. |
| 12381 | 14 | `private boolean hasDepositFor(BuildingsTemplate template, long quantity, long before, java.util.List<LandManager.Claim> ahead)` | ...with `before` more on the same sites already put on site by the orders ahead of it in a run (0.7.40, buildRunAhead()) - and since 0.7.124 a packed works with `ahead`, the claims those orders make on its resource's ... |
| 12404 | 9 | `public double remainingFor(BuildingsTemplate template)` | What is left in the ground for a building that stands on a resource's sites (siteOf()): its resource's remainder - and since 0.7.93 (THE TWO OIL POOLS, LandManager) a land well's the ground pool's, a platform's jacket... |
| 12429 | 13 | `public long sitesFor(BuildingsTemplate template)` | The sites the city owns that a building may stand on (0.7.84, batch O7; spec-oil 2.6): its resource's sites (siteOf()) - and for a land well (sectors.Oil.isLandWell()) only the dry ones, a field whose centre is on lan... |

### THE FRESH WATER LIMIT AND THE COAST (0.7.59, batch J2; spec-land 2.3) (lines 12443-12512)

| line | len | member | says |
|---:|---:|---|---|
| 12468 | 3 | `public double getFreshRights()` | The city's water rights, units a month (see THE FRESH WATER LIMIT AND THE COAST). |
| 12476 | 1 | `public WaterSettled getWaterSettled()` | The city's water as its last month settled it. |
| 12479 | 1 | `void settleWater()` | Strikes it of the services as they stand: the month, once they have settled, and an older save's load; harnesses that strike the services by hand. |
| 12482 | 3 | `void setFreshRights(double units)` | Harnesses and the load only: sets the rights, never below nothing. |
| 12487 | 3 | `public double getFreshCap()` | The fresh water limit, units a month: what the owned lakes and river yield plus the rights. |
| 12499 | 8 | `double derivedFreshRights()` | The rights an older save is given (spec-land 2.9): the fresh plants' nameplate standing less what the city's lakes and river yield, never below nothing - raised by the last unit in the last place when the limit they m... |
| 12509 | 3 | `public boolean hasCoastFor(BuildingsTemplate template, long quantity)` | Whether this order can stand on the city's coast: true for everything but a desalination plant and a sea terminal (0.7.86), which need owned sea. |

### THE PORT'S LANDMASS (ET5, 2026-10-25; the ET5 design, D10) (lines 12513-12531)

| line | len | member | says |
|---:|---:|---|---|
| 12524 | 7 | `public boolean hasCoastFor(BuildingsTemplate template, long quantity, int asked)` | Whether this order can stand on the city's coast, on the landmass asked for (Landmasses.CHOSEN, RULE or an id). |

### THE HYDRO STATION'S RIVER (HY1, 2026-10-26; docs/queue/HY1-notes.md 1.2 and 1.3) (lines 12532-12558)

| line | len | member | says |
|---:|---:|---|---|
| 12542 | 3 | `public long hydroSlots(BuildingsTemplate t)` | How many stations of this template the city's linked hydro sites hold in all (HydroSites.slots()); 0 for a template that is not a hydro station. |
| 12547 | 1 | `public long hydroCommitted()` | The hydro stations standing, on site or ordered: what the slots are counted against. |
| 12550 | 3 | `public long hydroSlotsFree(BuildingsTemplate t)` | The slots left for this template: the slots less the stations committed, never below nothing - a site lost never stops a station standing, it only holds new orders. |
| 12555 | 3 | `public boolean hasRiverFor(BuildingsTemplate t, long n)` | Whether this order has a river: true for every building but a hydro station, whose order of n needs n slots free. |

### THE STEAM PLANTS' COOLING WATER (PW2, 2026-11-23; spec-electricity 2.3; BuildingsTemplate, THE COOLING WATER) (lines 12559-12571)

| line | len | member | says |
|---:|---:|---|---|
| 12568 | 3 | `public boolean hasCoolingFor(BuildingsTemplate t)` | Whether this order has water to cool it: true for every building but a steam plant, which needs owned sea, lake or river. |

### THE LONG BRIDGES' CROSSING (ET6, 2026-10-26; BridgeSurvey, BridgeWorks, Bridges) (lines 12572-12706)

| line | len | member | says |
|---:|---:|---|---|
| 12590 | 1 | **type** `public record BridgeSpan(double lengthM, double usd, double points, double cost)` | What a long bridge order's span is: the crossing's length (metres, one bridge's), the span's dollars at the founding for the whole order, the construction points that is, and their money before the builders' tax, at t... |
| 12609 | 5 | `public void setBridgeGroundForTest(BridgeSurvey.Ground ground)` | Harnesses only: hands the survey a ground of the harness's making in place of the World and the land (null restores the real one), so that a crossing can be made to exist where the map holds none. |
| 12620 | 16 | `BridgeSurvey.Ground bridgeGround()` | The ground a survey reads now, the kept surveys' key checked first: when the landmasses' version, the land's stamp, the CityLand or the harness's ground has moved, every kept survey and the kept seed tiles are dropped. |
| 12638 | 7 | `public java.util.List<Landmasses.Row> bridgeChoices(BuildingsTemplate t)` | The landmasses the card offers a bridge to be ordered toward: those the city owns but home, and home alone where it owns no other; empty for a building that is no bridge. |
| 12647 | 3 | `public void chooseBridgeLandmass(BuildingsTemplate t, int landmass)` | The card's pick of the far landmass for the next order of this bridge (ONE order's: spent by it, forgotten at the month's settle); a pick that is not among the choices is passed over by the rule. |
| 12652 | 9 | `public int bridgeLandmass(BuildingsTemplate t)` | The landmass this bridge's order is for now: the card's pick if it is among the choices, else the rule - the first landmass no port links, else the first that is not home, else home. |
| 12668 | 11 | `public BridgeSurvey.Result bridgeSurvey(BuildingsTemplate t)` | The crossing this bridge's next order would be built over (BridgeSurvey): the shortest chain of fresh or shallow water from the city's own dry ground on the far landmass to its own buildable ground on a linked one, or... |
| 12681 | 5 | `public boolean hasBridgeFor(BuildingsTemplate t, long n)` | Whether this order has a crossing: true for every building but a bridge, whose order needs the survey to find one (before land and money: no bond for an impossible bridge). |
| 12693 | 3 | `public BridgeSpan bridgeSpan(BuildingsTemplate t, int quantity)` | What the span of an order of these costs (BridgeWorks): the surveyed crossing's dollars for each bridge of the order, as construction points at the template's own founding price a point, and their money at the builder... |
| 12697 | 9 | `private BridgeSpan bridgeWorksFor(BuildingsTemplate t, long quantity)` |  |

### DEEP WATER'S WORKS (DW1, 2026-10-31; sectors.Oil's DEEP WATER) (lines 12707-13133)

| line | len | member | says |
|---:|---:|---|---|
| 12718 | 1 | **type** `public record DeepWater(double depthM, double factor, double points, double cost)` | What the deep-water works of an order are: the sea the first unit stands in (metres), the price factor against a jacket's, the construction points of the premium, and their money before the builders' tax at the builde... |
| 12726 | 5 | `public DeepWater deepWater(BuildingsTemplate t, long quantity)` | The deep-water works of an order of these: (factor - 1) times the template's construction points for each unit, their money at the builders' price a point today (the template's non-material cost over its points, so it... |
| 12732 | 5 | `private DeepWater deepWaterAt(BuildingsTemplate t, long quantity, double depthM, double factor)` |  |
| 12739 | 1 | `public Bridges getBridges()` | The city's long bridges (ET6): each one built or building, where it runs and whether it stands. |
| 12745 | 19 | `private Bridges.Stock bridgeStock()` | What Bridges reads of the buildings (ET6): the counts of each bridge's template - standing, on site, stopped. |
| 12770 | 7 | `private int islandPortLandmass(BuildingsTemplate t, int asked)` | The landmass a sea terminal's order stands on when it is an island no port links (so that it takes that island's own room, not the linked pool's), else Landmasses.NO_LANDMASS: for every other building, for a city on o... |
| 12779 | 4 | `private int portLandmassOf(BuildingsTemplate t, int asked)` | The landmass a sea terminal's order stands on, linked or not: home for a city on one landmass; NO_LANDMASS for a building that is no sea terminal or when none will do. |
| 12785 | 3 | `public void choosePortLandmass(BuildingsTemplate t, int landmass)` | The card's pick of a landmass for the next order of this sea terminal (ONE order's: spent by it, forgotten at the month's settle); the order then stands there if the city owns shore on it (hasCoastFor()). |
| 12790 | 3 | `public java.util.List<Landmasses.Row> portLandmassChoices(BuildingsTemplate t)` | The landmasses the card offers a sea terminal: those the city owns shore on, home first; empty for a building that is no sea terminal and for a city on one landmass. |
| 12795 | 3 | `public double freeGroundFor(BuildingsTemplate t)` | The ground this building's order has to stand on, square feet: an island's room for a sea terminal ordered for an island no port links, else what its sector may build on (LandManager.freeFor()). |
| 12800 | 5 | `public double freeGroundFor(BuildingsTemplate t, int asked)` | ...for the landmass asked (Landmasses.CHOSEN, RULE or an id): the room an order placed there stands on, as quoteBuildOn() reads it. |
| 12811 | 3 | `public boolean isIslandPortOrder(BuildingsTemplate t)` | Whether this building's next order is a sea terminal for an island no port links (ET5): the order that takes that island's own room (freeGroundFor()), not the linked pool's, and that the not-enough-land page measures so. |
| 12820 | 14 | `public java.util.List<CityMap.BridgeRun> getBridgePicture()` | The long bridges that stand, as the map is handed them (ET6; CityMap's LONG BRIDGES ON THE MAP): each its kind and its path's corner plots, the two landings first and last; null while none stands - every generated wor... |
| 12836 | 3 | `public Landmasses.Picture getLandmassPicture()` | The city's ground by landmass and its linked set as the map is handed them; null while the city owns nothing off its home landmass (Landmasses.picture()). |
| 12841 | 41 | `private Landmasses.Stock portStock()` | What Landmasses reads of the buildings (ET5): the counts of each sea terminal's template - standing, on site, stopped, being demolished. |
| 12892 | 119 | `public boolean buildFor(Investor payer, BuildingsTemplate template, long quantity)` | A build order paid for by someone other than the city. |
| 13022 | 1 | `public Investor getGovernmentInvestor()` |  |
| 13025 | 1 | `public Investor getSectorInvestor(String sector)` | One sector's till and credit as a payer, as the month's investment builds with it (sectorInvestor()): what a harness borrows a building's loan through. |
| 13027 | 3 | `public BuildResult buildStack(BuildingsTemplate template, long quantity, boolean noConstruction)` |  |
| 13036 | 42 | `public BuildResult blocker(BuildingsTemplate template, long quantity, int asked)` | What refuses an order before land and before money (PW3, REV-PW3 #2): buildStack()'s refusals that are neither the ground nor the cash, in its order - null when none does. |
| 13085 | 33 | `public BuildResult buildStack(BuildingsTemplate template, long quantity, boolean noConstruction, int asked)` | ...for a landmass (ET5): a sea terminal stands on `asked` - Landmasses.CHOSEN (the card's pick, else the rule), RULE (the rule alone: the automatic builder never links an island) or an id - resolved once here, after t... |
| 13119 | 3 | `public double landNeededFor(BuildingsTemplate template, long quantity)` | Square feet a build order of this size would need. |
| 13130 | 3 | `public double buildFundingGap(BuildingsTemplate template, int quantity)` | What the treasury is short of for this order: its invoice less the cash on hand, never below nothing. |

### A RUN OF ORDERS (0.7.40) (lines 13134-13384)

| line | len | member | says |
|---:|---:|---|---|
| 13174 | 46 | `public double buildRunInvoice(java.util.Map<BuildingsTemplate, Long> run)` | What placing these orders in turn would charge altogether: each one's quote on the yard the ones before it leave. |
| 13226 | 20 | `public java.util.LinkedHashMap<BuildingsTemplate, Long> buildRunCovered(java.util.Map<BuildingsTemplate, Long> run)` | The run cut to what the cash covers, nothing borrowed (UX16, the funding page's "only what the cash covers"): its orders in turn while the run's invoice (buildRunInvoice()) is within the cash, and the first that is no... |
| 13248 | 3 | `public double buildFundingGap(java.util.Map<BuildingsTemplate, Long> run)` | What the treasury is short of for the whole run: its invoice less the cash, never below nothing - an overdraft counted in full, as one order's buildFundingGap(template, quantity) counts it. |
| 13253 | 3 | `public int buildRunAhead(java.util.Map<BuildingsTemplate, Long> run)` | How many of the run's orders, from the first, would pass the checks money cannot fix - ore, the coast, the river (HY1), licences, ground - each placed after the ones before it. |
| 13258 | 5 | `public BuildResult buildRunStop(java.util.Map<BuildingsTemplate, Long> run)` | What the first order that would not go ahead is refused for - NO_DEPOSIT, NO_COAST, NO_RIVER, NO_WATER (PW2), NO_BRIDGE (ET6), NO_LICENCE or NO_LAND - or SUCCESS when every order passes. |
| 13264 | 61 | `private int runAhead(java.util.Map<BuildingsTemplate, Long> run, BuildResult[] stop)` |  |
| 13327 | 7 | `static int sitePool(BuildingsTemplate t)` | The sites an order is counted against in a run (0.7.91): its resource's (siteOf()), a platform's well and a platform's jacket each a pool of their own after the resources; -1 for none. |
| 13336 | 3 | `public double cashShortfall()` | What the treasury is overdrawn by right now (0.7.40): the cash below nothing, or nothing - Finances' "overdrawn by" ask. |
| 13341 | 3 | `public double deficitOverLastYear()` | What the last twelve months' operations cost over what they brought in, nothing in a year that paid its way (UX15): operatingSurplusOverLastYear() under nothing. |
| 13349 | 4 | `public double getCityDebt()` | Everything the city owes, live (UX15): its paper at face, what the treasury is overdrawn, its central bank's advances and the linked bonds' indexation past their face - what the market prices it on (DebtManager.getPri... |
| 13355 | 3 | `public double getDebtToGdp()` | The city's debt to GDP (UX15): getCityDebt() over a year's output as the strip reads it (NationalAccounts.getAnnualisedGdp()), as a fraction; 0 with no output recorded. |
| 13360 | 4 | `public double debtToGdp(double debt)` | ...at any other debt: what a quote reads for the debt it leads to. |
| 13366 | 3 | `public double getMaterialsUsed()` | Units of material the last order will draw, for the receipt (the build screen's showed it until 0.7.20; NewGameCheck reads it). |
| 13369 | 3 | `public double getTotalBuildingCost()` |  |
| 13372 | 3 | `public String getBuildingName()` |  |
| 13375 | 3 | `public long getBuildQuantity()` |  |
| 13380 | 3 | `public int getReceiptSerial()` | Which receipt this is. |

### THE CITY'S PAPER, SOLD AT AUCTION (CD2, spec-city-debt.md section 4) (lines 13385-14088)

| line | len | member | says |
|---:|---:|---|---|
| 13427 | 3 | `public Auction.Bidders auctionBidders()` | The bidders as they stand, for a sale of paper of any term: the figure the screen's chart of the bids reads. |
| 13464 | 3 | `public Auction.Bidders auctionBidders(int months)` | The bidders as they stand for paper of this many months (0 for none in particular): each reading the model, none holding anything of its own. |
| 13474 | 6 | `public Auction.Bidders auctionBidders(int months, double face)` | ...for a sale of this face, which only matters to a bank not yet capitalised: it then stands as the residual buyer for the whole of the face (below). |
| 13482 | 41 | `private Auction.Bidders biddersNow(int months, double face)` | auctionBidders()'s reading, as the city stands. |
| 13525 | 3 | `private Auction.Result runAuction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap)` | The auction for this paper, now: fair with the issue on the books, the bidders as they stand, the cap given (the default if none). |
| 13541 | 8 | `private Auction.Result runAuction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCall...` | ...of a bond that may be called (CD4): firstCallAhead is the month, counted from now, the city may first call it - under 0 for paper that cannot be. |
| 13551 | 48 | `private Auction.Result auctionNow(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCall...` | runAuction()'s auction, run as the city stands. |
| 13612 | 11 | `public double rateAskingNothing(DebtQuote q)` | The same paper at the same term with nothing asked (WGB1): fair on the curve the city stands on now, as Finances > Borrow gives a term with nothing asked (DebtManager.fairYield() at no face), plus what the call costs ... |
| 13630 | 24 | `public DebtQuote.Baseline askBaseline(DebtQuote q, int...choices)` | The credit line's baseline for a quote (REV-WGB1): rateAskingNothing(), and the cheapest of the card's own shorter terms (`choices`, in months as the card offers them) for the same paper with nothing asked, a bond's a... |
| 13670 | 3 | `private boolean isTinySale(Auction.Result r)` | A sale that is no sale (CD2): the bids fell short of the issue at the city's cap and what they did buy is under the smallest deal worth arranging (minimumIssueSize()), or the fixed fee eats all it raises. |
| 13681 | 3 | `private static DebtQuote tinySaleQuote(String instrument, int duration, double requested, double before, Auction.Result r)` | The quote of a tiny sale: empty - no face, no cash, nothing to book, which every caller already reads as nothing to be had - and carrying the auction's result, so its summary can say what the bids would have bought an... |
| 13686 | 3 | `private static DebtQuote tinySaleQuote(String instrument, int duration, double requested, double before, Auction.Result r, bool...` | ...of paper that may be called (REV-WGB1): its call terms kept, so the credit line prices the same callable paper against its stop, and callSpread() reads the call the auction priced. |
| 13691 | 3 | `private static DebtQuote emptyQuote(String instrument, int duration, double before)` | A quote of nothing: the standing rate before and after, no face. |
| 13709 | 3 | `double cents(double v)` | Money to the cent, as every proceeds figure has been (the cent of today's money, at the founding's price level), in the city's unit: after a reform by a hundred the cent is a hundredth of the old one, as MINIMUM_ISSUE... |
| 13718 | 4 | `static double cents(double v, double unit)` | ...in a money whose unit is this. |
| 13727 | 3 | `static double foreignCents(double v)` | A foreign sale's proceeds to the cent, in its own money's unit: the model keeps a foreign figure in founding units whatever the city's reforms (MoneyReform), so a city-only reform leaves its cent where it was (REV-CUR... |
| 13748 | 36 | `private DebtQuote solveForCash(double cash, double rounding, java.util.function.DoubleFunction<DebtQuote> at)` | The smallest face whose proceeds cover `cash`: a first face at par and the fee, then as many granules more as the shortfall needs at what a unit of that sale banked, until it covers - hard bounded (64 turns), because ... |
| 13786 | 3 | `private static boolean covers(DebtQuote q, double cash)` | A quote that raises the cash and sold what it was asked to: the test the solver's descent keeps. |
| 13797 | 3 | `public DebtQuote quoteTBill(double amount, int duration, double rounding)` | What a bill, sold at auction for this much cash, would cost. |
| 13802 | 9 | `public DebtQuote quoteTBill(double amount, int duration, double rounding, Auction.Cap cap)` | ...with the highest yield the city will take, a cap of the caller's. |
| 13813 | 8 | `private DebtQuote billQuote(double requested, int months, double face, double before, Auction.Cap cap)` | The bill's quote at a face: the auction run on it, what it sold and raised. |
| 13829 | 3 | `public String handleTBillLogic(double amount, int duration, double rounding)` | Books a bill on exactly the terms quoted. |
| 13834 | 6 | `public String handleTBillLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13847 | 8 | `private String issueNote(DebtQuote quote)` | The booking every bill shares - handleTBillLogic()'s, and the rollover's (issueForRollover()). |
| 13862 | 7 | `private void bookProceeds(DebtQuote quote)` | The treasury is paid what a sale at home raised, and the market owes it until the settle: the counters the settle and the audit read. |
| 13878 | 5 | `private void bookNewPiece(Debt paper, DebtQuote quote)` | A new piece, sold: told what it raised and at what yield, given its allotment, and the treasury paid. |
| 13891 | 3 | `public DebtQuote quoteMediumBond(double requestedAmount, int duration, double rounding)` | What an amortizing bond, sold at auction for this face, would cost. |
| 13896 | 10 | `public DebtQuote quoteMediumBond(double requestedAmount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13908 | 12 | `private DebtQuote mediumQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The amortizing bond's quote at a face: the auction run on it, the coupon its stop sets, the cost of the credit over the schedule. |
| 13926 | 3 | `public String handleMediumBondLogic(double requestedAmount, int duration, double rounding)` | Books an amortizing bond on exactly the terms quoted. |
| 13931 | 6 | `public String handleMediumBondLogic(double requestedAmount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13939 | 8 | `private String issueMediumBond(DebtQuote quote)` | The booking an amortizing bond shares: a new line at the quote's coupon. |
| 13958 | 3 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding)` | What a bond, sold at auction for this face, would cost. |
| 13963 | 3 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13978 | 13 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding, Auction.Cap cap, boolean callable)` | ...sold callable if asked (CD4, spec-city-debt.md section 2.6): a bond of ten years or more with the city's right to call it whole at 100 from its first call date (CallTree.firstCallYears()). |
| 14001 | 7 | `public double callSpread(DebtQuote quote)` | What the call adds to a callable sale's yield (CD4, spec-city-debt.md section 2.6): the price of the option on the tree, which runAuction() puts on the fair yield of the same bullet without it - read off the quote's o... |
| 14010 | 3 | `private DebtQuote bondQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The bond's quote at a face: the benchmark line it reopens, or the new line it opens, and what the auction made of it. |
| 14015 | 22 | `private DebtQuote bondQuote(double requested, double face, int years, double before, Auction.Cap cap, boolean callable)` | ...of paper that may be called, if it is (CD4): priced from the months the line, or the new line, has to its first call. |
| 14039 | 3 | `public String handleLongBondLogic(double amount, int duration, double rounding)` | Books a bond on exactly the terms quoted. |
| 14044 | 3 | `public String handleLongBondLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14049 | 8 | `public String handleLongBondLogic(double amount, int duration, double rounding, Auction.Cap cap, boolean callable)` | ...sold callable if asked (quoteLongBond()): refused with CallTree.REFUSAL for a term that may not be. |
| 14064 | 24 | `private String issueLongBond(DebtQuote quote)` | The booking both bond issues share. |

### A BOND SIZED TO THE CASH IT BRINGS (0.7.10, CD2) (lines 14089-14143)

| line | len | member | says |
|---:|---:|---|---|
| 14115 | 3 | `public DebtQuote quoteLongBondForCash(double cashNeeded, int duration, double rounding)` | What a bond whose CASH covers cashNeeded would cost. |
| 14120 | 9 | `public DebtQuote quoteLongBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14131 | 3 | `public String handleLongBondForCash(double cashNeeded, int duration, double rounding)` | Books a bond sized to the cash, on exactly the terms quoted - the build screen's bond. |
| 14136 | 7 | `public String handleLongBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |

### THE FLOATING-RATE NOTE AND THE INFLATION-LINKED BOND (CD5, (lines 14144-14305)

| line | len | member | says |
|---:|---:|---|---|
| 14167 | 3 | `public DebtQuote quoteFloatingNote(double amount, int duration, double rounding)` | What a floating-rate note, sold at auction for this face, would cost. |
| 14172 | 10 | `public DebtQuote quoteFloatingNote(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14184 | 10 | `private DebtQuote floatingQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The floater's quote at a face: the auction run on it, the margin its stop sets, the monthly coupon at today's dial. |
| 14196 | 3 | `public String handleFloatingNoteLogic(double amount, int duration, double rounding)` | Books a floating-rate note on exactly the terms quoted. |
| 14201 | 7 | `public String handleFloatingNoteLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's: refused with FloatingRateNote.REFUSAL for any term but 2 or 5 years. |
| 14210 | 9 | `private String issueFloatingNote(DebtQuote quote)` | The booking a floating-rate note shares with the rollover: a new line at the margin the quote carries, the policy rate now its first index. |
| 14221 | 3 | `public DebtQuote quoteFloatingNoteForCash(double cashNeeded, int duration, double rounding)` | What a floating-rate note whose CASH covers cashNeeded would cost: the quote at the face that brings it (solveForCash()). |
| 14226 | 9 | `public DebtQuote quoteFloatingNoteForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14237 | 3 | `public DebtQuote quoteLinkedBond(double amount, int duration, double rounding)` | What an inflation-linked bond, sold at auction for this face, would cost. |
| 14242 | 10 | `public DebtQuote quoteLinkedBond(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14254 | 10 | `private DebtQuote linkedQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The linker's quote at a face: the auction run on it, the real coupon its stop sets, the monthly coupon on the face as the index stands. |
| 14266 | 3 | `public String handleLinkedBondLogic(double amount, int duration, double rounding)` | Books an inflation-linked bond on exactly the terms quoted. |
| 14271 | 7 | `public String handleLinkedBondLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's: refused with InflationLinkedBond.REFUSAL for any term but 10 or 30 years. |
| 14280 | 9 | `private String issueLinkedBond(DebtQuote quote)` | The booking an inflation-linked bond shares with the rollover: a new line at the real coupon the quote carries, the price index now its base. |
| 14291 | 3 | `public DebtQuote quoteLinkedBondForCash(double cashNeeded, int duration, double rounding)` | What an inflation-linked bond whose CASH covers cashNeeded would cost: the quote at the face that brings it (solveForCash()). |
| 14296 | 9 | `public DebtQuote quoteLinkedBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |

### BORROWING IN SOMEBODY ELSE'S MONEY (lines 14306-14724)

| line | len | member | says |
|---:|---:|---|---|
| 14351 | 14 | `public double defaultOnForeignDebt(String because)` | WALKING AWAY FROM THE DOLLARS. |
| 14389 | 11 | `private void checkForeignSolvency()` | The city cannot pay, so it does not. |
| 14415 | 4 | `public double realRateDifferential()` | The city's real rate against the world's, on today's figures (0.7.2): the dial less the city's inflation - expected, since 0.7.42 (below) - less the world's rate (the US's policy rate where the city has the world file... |
| 14428 | 5 | `public double realDepositRate()` | What savers earn after inflation (0.7.3): the bank's deposit rate less the inflation savers expect (Expectations, since 0.7.42 - the same expected inflation the real rate differential reads; the year's, as the parity ... |
| 14435 | 3 | `public double realPolicyRate()` | The policy rate less the inflation people expect (0.7.45): the dial in real terms, ex ante as every real rate here is since 0.7.42. |
| 14447 | 3 | `public double spendFactor()` | The share of their spending above subsistence the households plan at today's real deposit rate (0.7.3): HouseholdBalance.spendFactor() on realDepositRate(). |
| 14452 | 1 | `public boolean foreignWindowOpen()` | True if anybody abroad will lend the city a dollar today. |
| 14455 | 1 | `public String foreignWindowReason()` | Why not, in words, or null. |
| 14470 | 3 | `public DebtQuote quoteForeign(String type, double requestedUsd, int duration, double rounding)` | What a USD bill or bond of this size would cost. |
| 14483 | 47 | `public DebtQuote quoteForeign(String type, String money, double requested, int duration, double rounding)` | ...in any money of the eight (CD8, Jerus 2026-10-23): the same quote on THAT money's curve - its central bank's policy rate (the world's price of money in it, DebtManager.worldRate(code)) plus the city's country premi... |
| 14532 | 3 | `private static boolean isFloatOrLinked(String type)` | True for the two instruments that are written at home only (CD5): the floating-rate note and the inflation-linked bond. |
| 14544 | 4 | `private static double dollarCoupon(YieldCurve world, int months)` | A foreign bond's coupon on a world curve: its par yield at the term, rounded down to Auction.COUPON_STEP, and not under DebtManager.MIN_FOREIGN_COUPON (CD9, 2026-11-08): a yield under zero is paid in the price, the bo... |
| 14567 | 12 | `private YieldCurve selfPricedWorldCurve(String code, double face, int months, java.util.function.Function<YieldCurve, Debt> shape)` | THE DOLLAR QUOTE'S FIXED POINT ON THE WORLD'S CURVE (CD1; the walk of 0.7.2 on a single rate before it): the world's price of paper that is priced payment by payment. |
| 14584 | 4 | `private static Debt inMoney(Debt shape, String code)` | A piece not yet booked, told the money it is written in (CD8) so the world's quote prices it at that money's rate: the shape of selfPricedWorldCurve(). |
| 14590 | 3 | `private double issueCostIn(String code, double face)` | The fixed cost of an issue (costOfIssuance(), local money) in the money the paper is written in: over localPer(code), the US$ included - localPer("USD") is the D$'s rate (CD9, 2026-11-08; the US$ took the local figure... |
| 14600 | 4 | `public String handleForeignLogic(String type, double requestedUsd, int duration, double rounding, boolean holdAsReserves)` | Books a USD bond on exactly the terms quoted. |
| 14611 | 89 | `public String handleForeignLogic(String type, String money, double requested, int duration, double rounding, boolean holdAsRese...` | ...in any money of the eight (CD8): the piece is booked in {@code money} (Debt.getMoney()), opens its books and notes its sale in that money's units, and what it raised reaches the treasury in local money at that mone... |
| 14707 | 3 | `public DebtQuote quoteDebt(String type, double amount, int duration, double rounding)` | The quote for whichever instrument, by the name the menus use. |
| 14712 | 12 | `public DebtQuote quoteDebt(String type, double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's (CD2). |

### THE AMORTIZING BOND AND THE DOLLAR PAPER, SIZED TO THE CASH THEY BRING (0.7.13) (lines 14725-14810)

| line | len | member | says |
|---:|---:|---|---|
| 14749 | 3 | `public DebtQuote quoteMediumBondForCash(double cashNeeded, int duration, double rounding)` | An amortizing bond whose CASH covers cashNeeded: the quote at the face that brings it. |
| 14754 | 9 | `public DebtQuote quoteMediumBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14769 | 3 | `public DebtQuote quoteForeignForCash(String type, double cashNeededUsd, int duration, double rounding)` | A dollar note or bond whose CASH covers cashNeededUsd: quoteForeign() at the face that brings it, on the world's curve at its maturity. |
| 14774 | 4 | `public DebtQuote quoteForeignForCash(String type, String money, double cashNeeded, int duration, double rounding)` | ...in any money of the eight (CD8): the cash needed and the face are in that money's units, the quote on its curve (quoteForeign(type, money, ...)). |
| 14780 | 4 | `public String handleForeignForCash(String type, double cashNeededUsd, int duration, double rounding, boolean holdAsReserves)` | Books the dollar paper quoteForeignForCash() quotes, on exactly its terms - the land office's dollar offers. |
| 14786 | 9 | `public String handleForeignForCash(String type, String money, double cashNeeded, int duration, double rounding, boolean holdAsR...` | ...in any money of the eight (CD8). |
| 14797 | 4 | `private static String noLenderIn(String code)` | What the treasury is told when it asks to sell paper in a money the world has no rate for this month (CD8). |
| 14803 | 7 | `public double minimumIssueSizeIn(String money)` | The smallest deal worth arranging in one money's own units (CD8): minimumIssueSizeUsd() over its US$ per unit - the US$ figure itself for the US$. |

### ROLLING WHAT FALLS DUE (0.7.13) (lines 14811-16746)

| line | len | member | says |
|---:|---:|---|---|
| 14903 | 1 | `public java.util.List<String> getRolloverShortNotes()` | The rollover's sales that came up short this month, one sentence each; empty when none did. |
| 14909 | 1 | `public java.util.List<String> getRolloverTailNotes()` | The rollover's sales that cleared past the default cap this month, one sentence each; empty when none did. |
| 14919 | 1 | `public java.util.List<TimeSkipReport.AutoSale> getAutoSalesThisMonth()` | The month's automatic sales, in the order they were made. |
| 14922 | 3 | `void noteAutoSale(TimeSkipReport.AutoSale sale)` | Automatic building enters its bond sales here as it makes them. |
| 14927 | 1 | `public Rollover getRollover()` | The treasury's rollover: its setting, the ledger of what it netted, and its record. |
| 14930 | 1 | `public Auction.Cap getRolloverCap()` | The cap its auctions take (CD2, D28), as the rollover card's chips read it. |
| 14933 | 7 | `public void setRolloverCap(Auction.Cap cap)` | ...and as they set it, applied at the next press; the change is a decision. |
| 14942 | 1 | `public Rollover.Mode getRolloverMode()` | The setting, as the Finances tab's chips read it. |
| 14945 | 11 | `public void setRolloverMode(Rollover.Mode mode)` | ...and as they set it, applied at the next press. |
| 14967 | 9 | `public double surplusOverLastYear()` | The budget surplus the city ran over the last Rollover.NETTING_MONTHS, in local money: the national accounts' balance month by month, as the history keeps it (HistorySave's "surplus"), over as many months as the city ... |
| 14990 | 9 | `public double operatingSurplusOverLastYear()` | The OPERATING surplus over the last Rollover.NETTING_MONTHS, what the rollover nets a maturity against since ASH3 (Ashbourne finding 10): the surplus above with the city's capital spending added back, month by month (... |
| 15001 | 1 | **type** `private record RollsInto(String type, int term, boolean foreign, String money, boolean atHomeForDollars)` | What a piece falling due rolls into: the quote functions' instrument, its term in their units, abroad or not and in which money (null at home), and whether it is foreign paper rolled at home. |
| 15003 | 30 | `private RollsInto rollsInto(Debt paper, Rollover.Mode mode, boolean windowOpen)` |  |
| 15035 | 7 | `static int nearestTermMaturity(int years)` | The one of LongTermBond.MATURITIES nearest this many years; the shorter on a tie. |
| 15049 | 69 | `public Rollover.Plan rolloverPlan()` | What the rollover will do at the next press, on the city as it stands: what falls due, the year's surplus and what earlier rollovers netted of it, S, and the issues. |
| 15120 | 65 | `private void rollMaturities()` | The rollover, at the press: rolloverPlan() booked, issue by issue, through the existing quotes, and printed to the log. |
| 15194 | 3 | `private DebtQuote rolloverQuote(String type, int term, boolean abroad, double cash)` | The paper whose CASH covers a rollover issue's share, on the existing quotes, at the build screen's granules: a note by quoteTBill(), whose ask is the cash; an amortizing bond (the serial until CD2) by quoteMediumBond... |
| 15199 | 13 | `private DebtQuote rolloverQuote(String type, int term, boolean abroad, String money, double cash)` | ...abroad in a money of the eight (CD8): the share in that money's units at the day's rate (localPer()), the quote on its curve. |
| 15214 | 1 | **type** `private record RolloverSale(Rollover.Issue issue, DebtQuote quote, double brought)` | One of the rollover's issues sold at auction, with the cash it brought. |
| 15217 | 9 | `private static String saleName(Rollover.Issue issue)` | An issue in the words of a sale: "10-year bond", "6-month bill", "10-year amortizing bond". |
| 15244 | 36 | `private void noteRolloverSales(java.util.List<RolloverSale> sales, Rollover.Plan plan)` | WHAT THE ROLLOVER'S SALES DID, said (CD2, D29). |
| 15282 | 4 | `private double localFace(boolean abroad, String money, DebtQuote quote)` | A rollover quote's face in local money: a foreign quote's at the day's rate for its money (localPer(); the D$'s rate to the US$ for a dollar quote). |
| 15293 | 22 | `private String issueForRollover(Rollover.Issue issue, DebtQuote quote)` | One of the rollover's issues, booked on exactly the terms of its quote (rolloverQuote()). |
| 15318 | 3 | `private void printPopulationInfo()` | printers |
| 15323 | 12 | `private void printSectorInfo()` | Every sector's operations page, as text - the same lines the screen draws. |
| 15336 | 3 | `private void printUtilityInfo()` |  |
| 15340 | 3 | `private void printCityStats()` |  |
| 15347 | 1024 | `private void nextMonth()` |  |
| 16372 | 344 | `private void startOfMonthUpdate()` |  |
| 16716 | 28 | `private void printStartOfMonth()` |  |

### WHAT IT COSTS TO GO TO MARKET AT ALL (lines 16747-16869)

| line | len | member | says |
|---:|---:|---|---|
| 16787 | 3 | `public double issueLot(String kind)` | The player's lot for city paper in local money, rounded and capped by the smallest issue. |
| 16792 | 3 | `public double fundingLot(String kind)` | The model's exact price-level lot, capped by the smallest issue, preserves EP1's scaling. |
| 16815 | 4 | `private double issuanceFee()` | The fee in today's money: founding / unit, at the expected price level since 0.7.42 (THE ANCHOR, beside restrikeMoneyConstants()). |
| 16839 | 4 | `public double costOfIssuance(double faceValue)` | Taken off the proceeds at issue, never added to what is owed. |
| 16857 | 4 | `public double minimumIssueSize()` | The smallest deal worth doing, which grows with the city. |
| 16866 | 3 | `public double minimumIssueSizeUsd()` | ...in US dollars at today's rate (0.7.40): Finances' "the minimum" on the ask abroad, which is asked in dollars. |

### THE CITY'S CREDIT, IN THE LANGUAGE PEOPLE USE (lines 16870-17284)

| line | len | member | says |
|---:|---:|---|---|
| 16884 | 3 | `public String getCreditRating()` |  |
| 16889 | 14 | `public static String ratingOf(double rate, double floor, double ceiling)` | The rating of a rate between this floor and this ceiling: getCreditRating()'s bands, which a quote reads for the rate it leads to (UX15). |
| 16905 | 11 | `public String getCreditOutlook()` | What the rating means, in one line, for the screen. |
| 16928 | 3 | `private void pushCostOfFundsToTheDebtMarket()` | Hands the debt market what money costs the bank, from the one struck figure - the floor under the city's paper. |
| 16942 | 7 | `void priceTheDebtMarket()` | Hands the debt market everything it prices against. |
| 16961 | 5 | `void strikeTheCurve()` | THE CURVE'S EXPECTATIONS (CD1, spec-city-debt section 3.1): the inflation the rule reads - the year's, or the target before there is one - and the inflation the city expects to settle at, handed to the debt market, wh... |
| 16976 | 7 | `boolean theRuleCanHoldTheDial()` | Whether the inflation rule sets the dial at the month's top when the autopilot is on (ASH2, REV-ASH2): a year of prices to read, and no peg, no gold under any aim but inflation, no band under the currency's aim - the ... |
| 16998 | 54 | `private void strikeGovernmentBooks()` | The government's books, struck once, at the bottom of the month. |
| 17053 | 126 | `private void finalUpdateEconomy()` |  |
| 17182 | 5 | `private double prizesOwedToLabs()` | The labs' share of the month's prizes, the sum of Research.toLabs() over the fields (R4): what the finds of the month owe the Research Labs that worked them. |
| 17195 | 5 | `private void buyUpkeep()` | THE CITY'S UPKEEP IS BOUGHT (HL1, 2026-11-11; finalUpdateEconomy()): what the treasury has just paid inside the care, schools, research, safety and transit bills that is not a wage - the hospitals', schools', laborato... |
| 17202 | 9 | `private void payPrizes()` | The labs' share of the month's prizes, paid to Business Services' till (finalUpdateEconomy(); R4): the sum of Research.toLabs() over the fields, through the prizes' line. |
| 17218 | 5 | `private void owePrizes()` | THE LABS' SHARE IN A MONTH THE BOOKS DID NOT CLOSE (R3b; finalUpdateEconomy()'s guard): the month's cash update is blocked when its figure is not finite, and payPrizes() sat inside it, so a find that month was neither... |
| 17224 | 4 | `private void updateConstructionCost()` |  |
| 17235 | 7 | `void refreshJobs()` | Recounts the jobs the city's buildings offer. |
| 17248 | 3 | `void updatePopulation()` | Recounts the posts on offer. |
| 17252 | 4 | `public long getHouseholdCapacity()` |  |
| 17256 | 4 | `public long getStoreCapacity()` |  |
| 17261 | 5 | `public long[] getJobs()` | Every job the city offers this month by JobType ordinal: its buildings' and the research posts' (R3). |
| 17268 | 3 | `public BuildingManager getBuildingManager()` |  |

### DEMOGRAPHICS - LOAD-BEARING SINCE THE SWITCH (lines 17285-18016)

| line | len | member | says |
|---:|---:|---|---|
| 17314 | 5 | `private static FamilyModel rememberingFamilies()` | The game's families keep what still fits from month to month; a bare model does not. |
| 17356 | 1 | `public PopulationCohorts getCohorts()` |  |
| 17357 | 1 | `public FamilyModel getFamilies()` |  |
| 17367 | 4 | `public double getHouseholdsWantingAHome()` | The households wanting a home of their own: those with no door at all (FamilyModel.getStillUnplaced()) and those living past the census line, overcrowded (HousingMarket.overcrowded()), and those boarding or lodging wi... |
| 17371 | 1 | `public HouseholdBalance getHouseholdBalance()` |  |
| 17372 | 1 | `public Migration getMigration()` |  |
| 17373 | 1 | `public Health getHealth()` |  |
| 17374 | 1 | `public Healthcare getHealthcare()` |  |
| 17398 | 604 | `void advanceDemographics()` | Ages the city, moves people in and out, and rebuilds the households. |
| 18013 | 3 | `double ownerAdultsWanted()` | The owner families' adults this month: two a company with a family (HouseholdBalance.ownerFamilies(), a family reserved by the founders' grant counted), at most OwnerHousehold.OWNER_ADULT_SHARE of the city's adults (B... |

### the owner line's ensemble columns (BO1-S): no argument, so -Densemble.extra reads them by name (lines 18017-18030)

| line | len | member | says |
|---:|---:|---|---|
| 18020 | 4 | `public double getOwnersShareOfSavings()` | The owner families' part of the households' savings at the bank: nothing while their cell holds none. |
| 18026 | 1 | `public double getRetiredDisposable()` | A retired household's disposable income this month: HouseholdBalance.getDisposable(Household.RETIRED_ROW). |
| 18029 | 1 | `public double getSeniorCareAffordability()` | Senior care's affordability this month: careAffordability(CareType.SENIOR). |

### WHO IS AT RISK OF OFFENDING (2026-09-11) - its own class since 2026-09-18: Offending.java. (lines 18031-18043)

| line | len | member | says |
|---:|---:|---|---|
| 18039 | 1 | `public Offending getOffending()` | The offenders' sort, for the harnesses that read past the getter below. |
| 18042 | 1 | `public double unhousedShareOfCity()` | The share of the city with no home: the unhoused, and the orphans. |

### THE READINGS THE MONTH TAKES OF THE CITY (lines 18044-18469)

| line | len | member | says |
|---:|---:|---|---|
| 18060 | 5 | `private double careCoverage(CareType care, double[] fill)` | How much of the people who need a kind of care the city can actually give. |
| 18079 | 11 | `public double careAffordability(CareType care)` | Of the people a kind of care would serve, the share who live in a household that can pay its fee (2026-09-19). |
| 18100 | 22 | `double careHeads(Household c, CareType care)` | The places one household of a cell needs of a kind of care: its shape's members in the bands the care serves, at the care's places per head. |
| 18142 | 15 | `private double burialShare()` | The share of the dead whose families would choose a plot over an urn. |
| 18159 | 1 | `double burialThreshold()` | What a household's month of saving must reach for burialShare(): the founding's fee over BURIAL_SAVING_MONTHS in today's unit, so the same households afford it after a reform (REV-CUR1 delta 2, 3). |
| 18171 | 9 | `public void recordCompletions(java.util.List<BuildingManager.Completion> finished)` | Files the month's finished buildings. |
| 18181 | 3 | `public BuildLog getBuildLog()` |  |
| 18188 | 3 | `public TimeSkipReport getSkipReport()` |  |
| 18213 | 1 | `public Unemployment getUnemployment()` |  |
| 18217 | 1 | `public Sickness getSickness()` |  |
| 18221 | 1 | `public CausesOfDeath getCausesOfDeath()` |  |
| 18225 | 1 | `public KidneyPool getKidneyPool()` |  |
| 18236 | 4 | `public void holdCausesOfDeathOff()` | Today's deaths, as before R0b: no cause of 1900 kills, the swing stays whole and the influenza takes nobody off work. |
| 18247 | 1 | `public Crime getCrime()` |  |
| 18251 | 1 | `public double getLastOrphanDeaths()` |  |
| 18252 | 1 | `public double getLastUnhousedDeaths()` |  |
| 18255 | 28 | `private void wireTheHouseholds()` | What the households' books read of the city, live: said of the new books, after forgetTheCity(). |
| 18285 | 17 | `private double outsideHouseholds(Household c)` | How many households are in a cell the family matrix does not hold. |
| 18312 | 11 | `private double outsideDependantsOf(Household c)` | Dependants in one household of a cell the family matrix does not hold. |
| 18325 | 3 | `private double outOfWorkAloneShare()` | Of the housed out of work, the share who live alone, their own households (HF1); every one of them without a family model. |
| 18330 | 13 | `private double rentShareOf(Household c)` | The share of a door's rent one household of a cell pays: see HouseholdBalance.setRentShares(). |
| 18345 | 6 | `private double housingCellCount(Household c)` | The existing stage/shape/tier census, shared by typed housing and its actual bills. |
| 18356 | 5 | `private double housingIncomeOf(Household c, double[] netWages, double[] tableEiEach)` | What a working cell's household has a month to bid on a home with (HF1, REV-HF1 P1): its earners at the tier's net wage, and its grown-ups out of work at its table at the EI each of them is paid. |
| 18364 | 1 | `private double struckHousingIncome(Household c, double income)` |  |
| 18366 | 1 | `double getStruckHousingIncome(String key)` | ...read: NaN for a cell the month's clearing priced no income for. |
| 18369 | 47 | `private void clearTypedHousing()` | Once after the raw census; read-only rebuilds never quote or clear. |
| 18424 | 9 | `private double housedShareOf(Household c)` | How much of a cell has a home, for the bank's account fee (0.7.7): all of a household that has one - alone or sharing - and none of the orphans, the prisoners or the unhoused. |
| 18435 | 14 | `private double[] rowDoors()` | The doors each row of the household books pays rent on. |
| 18452 | 1 | `public double getStudentLoansLent()` |  |
| 18453 | 1 | `public double getStudentLoansRepaid()` |  |
| 18454 | 1 | `public double getStudentLoansWrittenOff()` |  |
| 18458 | 1 | `public double getStudentLoanInterest()` |  |
| 18461 | 5 | `private double unskilledWage()` | What an unskilled post pays a month, today: EI's cap and the grant are struck against it. |
| 18468 | 1 | `public double getUnskilledWage()` | The same wage, for the Schools page to name what a share of it is. |

### the price of a place (2026-09-21) (lines 18470-18583)

| line | len | member | says |
|---:|---:|---|---|
| 18487 | 4 | `public double studentGrantBill()` | The month's grant bill under the city's basis and amount. |
| 18493 | 7 | `public double studentGrantBillUnder(TaxPolicy.GrantBasis basis, double amount)` | ...and under any basis and amount, for a preview: the same rule, the same four figures. |
| 18502 | 4 | `public double grantPerStudentUnder(TaxPolicy.GrantBasis basis, double amount)` | What that comes to per student - the bill over this month's students, or nothing with none. |
| 18514 | 15 | `public double grantAmountAs(TaxPolicy.GrantBasis basis)` | Today's grant per student, re-expressed as an amount under another basis: the number the Schools page starts the amount dial at when a basis is picked, so picking one changes nothing until the amount is moved. |
| 18558 | 1 | `public Equity getEquity()` |  |
| 18562 | 1 | `public Exchange getExchange()` |  |
| 18571 | 1 | `public EstateCustody getEstateCustody()` |  |
| 18572 | 1 | `public BondMarket getBondMarket()` |  |
| 18582 | 1 | `public TreasuryFund getFund()` |  |

### THE FLOOR UNDER THE VAULT (UX22, docs/queue/UX22.md; mockup 15) (lines 18584-18658)

| line | len | member | says |
|---:|---:|---|---|
| 18593 | 1 | `public VaultFloor getVaultFloor()` | The floor's order and its figures. |
| 18596 | 3 | `public double vaultFloorWouldBuy()` | What the floor's order would buy this month on today's figures (the dock's "this month it would buy"): VaultFloor.buy() on the order, the trailing imports, the vault at today's rate and the treasury's cash - the step'... |
| 18601 | 11 | `public void setVaultFloor(int months, double share)` | ...set by the player (Trade > The vault and the $, the floor's dock): months off, 3 or 6, a share of the cash a month; recorded. |
| 18620 | 9 | `void buyToTheFloor()` | The step: what the floor lacks, bought through the exchange's own purchase (payForReserves(), the money path of Buy); nothing with the order off. |
| 18631 | 1 | `BondMarket.Readings bondReadings()` | The readings the bond market is attached to, for a harness (CurveCheck, CD1). |
| 18648 | 1 | `public OutwardInvestment getOutwardInvestment()` |  |

### THE ANCHOR (0.7.42): what the city expects prices to do, and the (lines 18659-18685)

| line | len | member | says |
|---:|---:|---|---|
| 18678 | 1 | `public Expectations getExpectations()` | Expected inflation, credibility and the expected price level. |
| 18681 | 1 | `public double getExpectedInflation()` | What the city expects inflation to be, a fraction a year. |
| 18684 | 1 | `public double getCredibility()` | How far the city believes the central bank, Expectations.KMIN to KMAX. |

### what the price index is handed (0.7.43; PriceIndex, WHAT IS IN THE BASKET) (lines 18686-18831)

| line | len | member | says |
|---:|---:|---|---|
| 18689 | 35 | `double[] indexPrices()` | Each component's price this month, in PriceIndex's order: the shelf, the average rent paid, a meal, a luxury piece; the services' price is struck by the index from the fees. |
| 18726 | 14 | `double[] indexSpends()` | Current completed acquisitions: groceries and billed rent, meals/luxury from actual purchases, plus transport; services retain their existing household billed-fee convention. |
| 18747 | 14 | `double[] indexFees()` | ...each fee line's price: the clinic's fee for a general visit at the player's scale, a seat's tuition (the adult kinds' fees averaged - a price, so a shift in who studies what is not inflation), the fare a ride is ch... |
| 18763 | 8 | `double[] indexFeeSpends()` | ...and what the households paid on each fee line, off their books. |
| 18800 | 24 | `void restrikeMoneyConstants()` | Every money constant that prices something, struck at the expected price level: founding / unit x Expectations.getStruckLevel(), the level the last month ended on. |
| 18826 | 5 | `private void handOnExpectations()` | ...and what the month hands on from the anchor that is not a constant: the investors' expected inflation (0 before the basket is based) and - since 0.7.43 - the drift every sticky seller's price carries (Retail.sticky... |

### WHAT THE CITY EATS - its own class since 2026-09-18: CityBasket.java. (lines 18832-18876)

| line | len | member | says |
|---:|---:|---|---|
| 18842 | 4 | `public Consumption getConsumption()` | Loaded on first ask, so a caller never gets an empty model by arriving early. |
| 18852 | 3 | `public Consumption.YearPoint basketYear()` | The household's basket of this month (R0e; research-1900 5.4 item 5): the year's figures in a city founded the 1900 way, null in every other city and in a 1900 one from the last knot's January on, where the basket is ... |
| 18861 | 6 | `private void basketHearsTheYear()` | The homes' lamp and stove shares of the year (R0e): in a city founded the 1900 way HomeFuel's two shares are the year's (0 and 0 once the year is today's), set at the founding, at the top of every month and after a lo... |
| 18872 | 1 | `public CityBasket getCityBasket()` | The basket's maker, for the harnesses that read past the getter below. |
| 18875 | 1 | `public java.util.Map<Good, Double> cityBasketPerHead()` | Kilograms of each of the thirteen in ONE person-month, averaged over the city by headcount. |

### THE WORLD, THE BANK, AND THE FIELDS THE MONTH KEEPS (lines 18877-19374)

| line | len | member | says |
|---:|---:|---|---|
| 18889 | 1 | `public WorldEconomy getWorldEconomy()` |  |
| 18891 | 1 | `public PriceIndex getPriceIndex()` |  |
| 18893 | 1 | `public CapitalFlows getCapitalFlows()` |  |
| 18910 | 6 | `double[] rateHistoryToSave()` | The ring and how full it is, for the save (XR1, found by AutoBuildCheck's reload twin): a FLOW, twelve months of rates the state a month ended in cannot give back. |
| 18918 | 7 | `private void restoreRateHistory(double[] saved)` | ...and back: an array of any other length (an older save) leaves the ring empty, as it always loaded. |
| 18927 | 6 | `public double yearlyDepreciation()` | How far the currency has fallen over the last year, as a share. |
| 18934 | 1 | `public ForeignAccounts getForeignAccounts()` |  |
| 18945 | 11 | `public Sectors.TradeByGood getTradeByGood()` | The month across the city's edge, good by good (0.7.35): the businesses' struck statements split by good, an import with no good behind it by the sector that bought it, the households' cars among the cars bought and, ... |
| 18967 | 3 | `public double getOwnReserves()` | What is left of the vault once everything owed against it is taken off: the dollar paper outstanding and the foreign money parked in the bank, both claims on the one pot (0.7.35; the Trade tab's own subtraction until ... |
| 18972 | 5 | `public double getSharesHeldAbroad()` | The city's shares in foreign hands, at each company's price - its last trade, or its fair value before one (0.7.35; the Trade tab's own sum until then). |
| 18986 | 3 | `public double getHeldAbroadPrivately()` | The businesses' and the households' paper abroad, at today's rate: what is held abroad outside the vault. |
| 18991 | 3 | `public double getHeldAbroad()` | ...and the vault with it: everything the city holds abroad. |
| 18996 | 4 | `public double getHeldHereByTheWorld()` | What the world holds here: the city's shares at their price, the businesses' bonds at face, the foreign money parked in the bank, the city's own paper it bought at the auction (CD2, slice 5; at face) and the city's do... |
| 19008 | 1 | `public Bank getBank()` |  |
| 19011 | 1 | `public long getBankBranchesStanding()` | Commercial Banks standing now, counted from the buildings: a founded city has one before its first month opens it (bank.getBranches() is 0 until the month runs). |
| 19024 | 1 | `public CentralBank getCentralBank()` |  |
| 19038 | 4 | `public double getM2()` | M2: what the public holds - the bank's deposits, the households', the sectors' and the world's, plus currency, which is none. |
| 19044 | 1 | `public double getHouseholdDeposits()` | What the households have banked - their savings, which are their deposits. |
| 19051 | 5 | `public double getSectorDeposits()` | What the businesses have banked: each sector's cash, counted only when in credit (an overdraft is a loan, not a negative deposit), and the parking pools' trust accounts (REV-RES4 4), which are bank deposits held for t... |
| 19058 | 3 | `public HistorySave getHistorySave()` | For tests and for the graph screen. |
| 19063 | 1 | `boolean ownsSavedHistory(HistorySave history)` | Replay validates its full graph master against the identity of the month actually loaded. |
| 19065 | 1 | `String savedCityId()` |  |
| 19066 | 1 | `String savedPairToken()` |  |
| 19067 | 5 | `SavedTimeline.Context savedTimeline()` |  |
| 19074 | 1 | `public boolean hasEarlierHistory()` | A separate, lazy graph source; model readers continue to see only getHistorySave(). |
| 19077 | 1 | `public int earlierHistoryCount()` | Every distinct retained generation is reachable without loading any of its observations in advance. |
| 19080 | 7 | `public String earlierHistoryLabel(int index)` | A source name and its actual recorded span, for the separate graph selector. |
| 19088 | 1 | `public HistorySave loadEarlierHistory()` |  |
| 19092 | 5 | `public HistorySave loadEarlierHistory(int index)` | Read only the clicked immutable subject; accepted history and every model control remain untouched. |
| 19098 | 3 | `public DemolitionLog getDemolitionLog()` |  |
| 19102 | 3 | `public HouseholdAccounts getHouseholds()` |  |
| 19171 | 3 | `public double getInvestedThisMonth(String sector)` |  |
| 19175 | 3 | `public EconomyManager getEconomyManager()` |  |
| 19178 | 3 | `public PopulationManager getPopulationManager()` |  |
| 19182 | 1 | `public LabourMarket getLabourMarket()` |  |
| 19183 | 1 | `public WantedPosts getWantedPosts()` |  |
| 19184 | 1 | `public Education getEducation()` |  |
| 19192 | 8 | `void strikeTheFloor()` | The top of the labour market's month (startOfMonthUpdate(); WGB1 drew it out unchanged): the cost of living moved on the price index, and on expected inflation once the basket is based (LabourMarket, HALF WHAT PEOPLE ... |
| 19207 | 4 | `public double costOfLivingNext()` | The cost of living strikeTheFloor() moves the labour market to, read today (WGB1, REV-WGB1): LabourMarket.costOfLivingNext() on the price index and expected inflation as they stand, the same branch on whether the bask... |
| 19226 | 20 | `public void repriceLabour()` | Re-prices labour, then hands the new wages to everyone who pays them. |
| 19260 | 42 | `private void applyMigrationSkills()` | Moves the workforce's skill mix by who arrived and who left. |
| 19303 | 6 | `private static double[] scaled(double[] values, double by)` |  |
| 19321 | 49 | `public void recordMonth()` | Files this month in the graph history. |
| 19371 | 1 | `public Inbox getInbox()` |  |
| 19373 | 1 | `public Alerts getAlerts()` | The alert row's model (UX3). |
| 19374 | 1 | `public SectorBooks getSectorBooks()` |  |

### the save system (lines 19375-19445)

| line | len | member | says |
|---:|---:|---|---|
| 19386 | 3 | `public int getMonthsUntilAutosave()` |  |
| 19391 | 4 | `public String autosaveStatus()` | What the failure page, inbox and Quit say about the one autosave guard (UP6b). |
| 19417 | 3 | `public void autosave(String reason)` | Writes the autosave slot, if there is a city to write and no skip has left a partial month. |
| 19422 | 23 | `private SaveWriter.Job autosaveJob(String reason)` | The autosave, returning its job (null before a city is initialised or after a broken skip) so the month that autosaves can hand its fill to the recording (TR2). |

### THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) (lines 19446-19556)

| line | len | member | says |
|---:|---:|---|---|
| 19479 | 1 | **type** `private record Written(int slot, int month, String cityId, String pairToken, GameFiles.Result result)` | A result the writer finished, with its slot and snapshot's month (UP6b): the report may arrive in a later month. |
| 19496 | 3 | `void useSaveClockForChecks(java.util.function.LongSupplier nanos)` |  |
| 19505 | 4 | `private static Notice.SaveContext writtenContext(GameFiles.Result result, String cityId)` | Takes what the writer has finished onto the calling thread: each result becomes the last save result, and a failed one is said as an autosave has always said it. |
| 19510 | 23 | `private void reportSaves()` |  |
| 19539 | 4 | `public void awaitSaves()` | Waits for the save writer, then reports what it wrote. |
| 19549 | 7 | `public void save(int slot, String slotName)` | Saves to a slot, now, on the calling thread: the live objects, after any background write has finished. |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 19557-20107)

| line | len | member | says |
|---:|---:|---|---|
| 19592 | 19 | `public void saveInBackground(int slot, String slotName, java.util.function.Consumer<GameFiles.Result> done)` | Saves to a numbered slot without holding the caller (UP6): filled now, on the calling thread, written on the writer's. |
| 19617 | 3 | `SaveWriter.Job prepareSaveForChecks(int slot, String slotName)` | For SaveSlotCheck (UP1): the save filled as an autosave fills it, the snapshot taken and nothing written, so a check can read what the writer thread would be handed. |
| 19622 | 3 | `DataSave liveSaveForChecks()` | For SaveSlotCheck (UP1): the persistent save the setters fill, to measure what a snapshot shares with it. |
| 19632 | 11 | `private SaveWriter.Job prepareSave(int slot, String slotName, boolean snapshot)` | Fills the save from the city as it stands, asks the map for its bytes and stamps it; everything save() did before it wrote anything. |
| 19650 | 457 | `private byte[] fillSave(String slotName)` | Fills the save from the city as it stands, asks the map for its bytes and stamps it (TR1: split out of prepareSave(), so the recording fills the same save and snapshots it without the history). |

### THE RECORDING (TR1, 2026-10-31) (lines 20108-20558)

| line | len | member | says |
|---:|---:|---|---|
| 20159 | 1 | `public boolean isRecording()` |  |
| 20161 | 1 | `public String getRecordingId()` |  |
| 20164 | 3 | `public Path recordingFolder()` | The recording's folder, or null in a city with no id (or one that is not the shape Recording.newId writes: a hand-edited save cannot point outside recordings/). |
| 20177 | 1 | `public int getMonthsNotRecorded()` | Months the clock left out of the recording because the writer was behind (RECORD_BACKLOG). |
| 20180 | 1 | `long lastRecordNanos()` | For ReplayCheck: the FX-thread cost of the last recorded month, in nanoseconds. |
| 20183 | 1 | `int recordedFromAutosave()` | For ReplayCheck: how many months the recording took from the autosave's fill instead of making a second one (TR2). |
| 20191 | 25 | `public void setRecording(boolean on)` | Switches "Record this city" on or off. |
| 20218 | 4 | `private Recording.Meta recordingMeta()` | The meta of the recording being written: who the city is, and what wrote it. |
| 20228 | 19 | `private void submitRecording(int timeline, SaveWriter.Task task)` | Hands the writer a recording file of {@code timeline} and counts it until it is written (a failure is printed there). |
| 20249 | 16 | `private boolean awaitRecordingRoom()` | Waits, at most RECORD_WAIT_MS, for the writer to get inside RECORD_BACKLOG; true when it has. |
| 20275 | 66 | `private void recordForReplay(SaveWriter.Job autosaved)` | Keeps the month that has just ended, when "Record this city" is on (called by nextMonth(), after the autosave: the counter and every month-end record agree). |
| 20343 | 4 | `private void recordHistoryFrom(SaveWriter.Job job)` | The autosave's history, handed to the recording from the snapshot the save made (autosave()); only once a month of this timeline is on disk. |
| 20349 | 4 | `public void markReplayCopy()` | Makes this game the replay's throwaway copy: recording off, and never on again. |
| 20354 | 1 | `public boolean isReplayCopy()` |  |
| 20361 | 12 | `public boolean replayMap(byte[] sidecar, int month)` | Replay's quick step: the map of a recorded month read from its sidecar and put in place of the city's, nothing else moved. |
| 20375 | 9 | **type** `public static final class ReplayMap` | A prepared replay map and its owning copy (CM2): never transferable to another Game or the normal game. |
| 20379 | 4 | `private ReplayMap(Game owner, CityMap map)` _(in Game.ReplayMap)_ |  |
| 20386 | 3 | `public ReplayMap keepReplayMap()` | Keeps the map with its lazy sea, rail and land pictures already handed over, on the replay's calling thread. |
| 20391 | 9 | `public boolean replayMap(ReplayMap prepared)` | Puts back this copy's prepared map without decoding or rebuilding its pictures (CM2's loaded move, FX thread only). |
| 20402 | 6 | `public void replayHistory(HistorySave h, int shownMonth)` | Replay's history: a parsed history put in place of the copy's, as loadHistory() does with the file's, and the partner trade's years with it. |
| 20410 | 1 | `void replayWriteAuthority(Path folder)` | The scratch city's exact source remains the original recording when Resume later writes a native save. |
| 20412 | 8 | `void replayHistory(HistorySave h, int shownMonth, String sourceHash)` |  |
| 20432 | 5 | `public String takeSkipFailure()` |  |
| 20448 | 1 | `public GameFiles.Result getLastSaveResult()` |  |
| 20450 | 1 | `public GameFiles getGameFiles()` |  |
| 20469 | 17 | `public GameFiles.Result[][] writeBooks()` | Writes the run out as plain text, one row a year and one row a decade, and each book's two tables again as CSV beside it (0.7.16). |
| 20497 | 18 | `public void sendBuildingSave()` | EVERY ID TO THE HIGHEST, NOT AS MANY AS THERE ARE (FR3, 2026-10-19). |
| 20518 | 17 | `public void loadBuildings()` |  |
| 20549 | 9 | `public void subtractCash(double amount)` | calculations |

### PAYING THE WORLD BACK (lines 20559-20735)

| line | len | member | says |
|---:|---:|---|---|
| 20586 | 1 | `double getForeignDebtRaisedThisMonth()` |  |
| 20587 | 1 | `public double getForeignPrincipalRepaidThisMonth()` |  |
| 20588 | 1 | `public double getForeignInterestPaidThisMonth()` |  |
| 20595 | 5 | `public void repayForeignPrincipal(double usd)` | A slice of USD principal, repaid. |
| 20606 | 8 | `public double localPer(String money)` | Local money per unit of one of the eight (CD8): the D$'s rate to the US$ for the US$ - the vault's, the figure every dollar path has always read - and that times the money's US$ per unit (the vault's cross rate, the d... |
| 20616 | 9 | `public void repayForeignPrincipal(double own, String money)` | A slice of principal repaid, in the money it is written in (CD8: the US$ goes through the one-argument form, as it always did). |
| 20642 | 5 | `public void payForeignInterest(double usd)` | A USD coupon. |
| 20649 | 9 | `public void payForeignInterest(double own, String money)` | A coupon, likewise, in the money it is written in (CD8: the US$ goes through the one-argument form, as it always did). |
| 20720 | 1 | `public double getCityPaperUnsettled()` | What the bank owes the treasury for paper it has taken and not yet settled: sold between the presses and not yet paid for at the bottom of a month. |
| 20729 | 1 | `public double getCityPaperSettled()` |  |
| 20730 | 1 | `double getCityDebtRaisedThisMonth()` |  |
| 20731 | 1 | `public double getCityPrincipalRepaidThisMonth()` |  |
| 20733 | 1 | `public double getBankPrincipalRepaidThisMonth()` | ...of which the commercial bank's share, which is what it takes at the settle (0.7.1). |

### THE HOLDERS ARE PAID (0.7.1) (lines 20736-20861)

| line | len | member | says |
|---:|---:|---|---|
| 20793 | 1 | `public double getCouponsToHouseholds()` |  |
| 20794 | 1 | `public double getPrincipalToHouseholds()` |  |
| 20795 | 1 | `public double getHouseholdsBoughtPaper()` |  |
| 20796 | 1 | `public double getCouponsToFirms()` |  |
| 20797 | 1 | `public double getPrincipalToFirms()` |  |
| 20798 | 1 | `public double getFirmsBoughtPaper()` |  |
| 20799 | 1 | `public double getCouponsToWorld()` |  |
| 20800 | 1 | `public double getPrincipalToWorld()` |  |
| 20801 | 1 | `public double getWorldBoughtPaper()` |  |
| 20802 | 1 | `public double getPaperBoughtFromWorld()` |  |
| 20813 | 7 | `private double[] holderShares(Debt paper, double owed)` | Of a payment on this paper, the households', the central bank's and (CD2, slice 4) the businesses' and (slice 5) the world's shares, struck before it: each holder's principal over what is outstanding, times the payment. |
| 20822 | 16 | `public void payDomesticCoupon(Debt paper, double owed)` | A coupon on the city's own paper, split by holder. |
| 20840 | 21 | `public void payDomesticPrincipal(Debt paper, double owed)` | Principal on the city's own paper, split by holder: the bank's through subtractCash(), the rest paid now and taken off their holdings. |

### the desk, for the households (lines 20862-20986)

| line | len | member | says |
|---:|---:|---|---|
| 20872 | 28 | `private void desksBuysHouseholdPaper(double face, double cash, double heldBefore)` | THE BANK BUYS THE HOUSEHOLDS' PAPER (0.7.1), for the waterfall, the spread gone, or a household on its way out of the city: the fraction face / heldBefore for this much cash, off each line's household face, onto the b... |
| 20909 | 26 | `private void desksBuysFirmPaper(double face, double cash)` | THE BANK BUYS THE BUSINESSES' PAPER (CD2, slice 4), for the spread gone, a sector that borrows, or one that wants the money: this much face for this much cash, off every piece's businesses' share pro rata, onto the ba... |
| 20949 | 24 | `private double desksBuysWorldPaper(double face)` | THE BANK BUYS THE WORLD'S PAPER (CD2, slice 5), when the hot money leaves and takes it with it (worldPaperLeavesWithTheMoney()): this much face, off every piece's world share pro rata, onto the bank's book with the un... |
| 20982 | 4 | `private void worldPaperLeavesWithTheMoney(double stockBefore)` | ...AND THE PAPER LEAVES WITH THE MONEY (CD2, slice 5, D7). |

### THE HOUSEHOLDS TAKE THEIR SHARE (0.7.1) (lines 20987-21172)

| line | len | member | says |
|---:|---:|---|---|
| 21011 | 42 | `private double householdsTakeTheirShare()` |  |
| 21063 | 8 | `private void restrikeBankDiscount(double unearnedBefore, double faceBefore, double bankPaid)` | BK1: books the bank's gain or loss from a line's pooled discount re-blending (Bank.restrikeDiscount()): what its paper gained in face since the snapshot, less what it paid for it, less what its unearned discount rose ... |
| 21084 | 8 | `private void restrikeBankDiscountCarried(double carriedBefore, double bookBefore)` | BD1: books the bank's gain or loss from a line's discount moving the book's figure outside the settle (Bank.restrikeCarriedDiscount()): a reopening at a premium, or the desk handing the bank the whole line's discount ... |
| 21109 | 34 | `private double firmsTakeTheirShare(java.util.List<Debt> settling)` | THE BUSINESSES TAKE THEIR SHARE (CD2, slice 4, D33), at the same settle and from the same allotment (Debt.allotFirmsCash(), the auction's fill for them at the clearing yield). |
| 21160 | 12 | `private double worldTakesItsShare(java.util.List<Debt> settling)` | THE WORLD TAKES ITS SHARE (CD2, slice 5, D7; star 2), at the same settle and from the same allotment (Debt.allotWorldCash(), the auction's fill for the world at the clearing yield - CapitalFlows' rule, the stock it wo... |

### THE HOLDINGS DIAL, AT THE TOP OF THE MONTH (0.7.1) (lines 21173-21670)

| line | len | member | says |
|---:|---:|---|---|
| 21245 | 44 | `private void openMarketOperation()` |  |
| 21299 | 44 | **type** `public record HoldingsPlan(double move, double face, double price, double unearned, double weight, java.uti...` | WHAT THE HOLDINGS DIAL WOULD MOVE (ASH3, Jerus's Ashbourne finding 13): the decision of openMarketOperation(), struck apart from its trade so the Bank's side of it can be read before the press as the press books it. |
| 21306 | 1 | `public boolean isEmpty()` _(in Game.HoldingsPlan)_ | True when the dial moves nothing at the press. |
| 21309 | 1 | `public boolean centralBankBuys()` _(in Game.HoldingsPlan)_ | True when the central bank is the buyer: the bank gives the paper up. |
| 21312 | 1 | `public boolean movesTheBank()` _(in Game.HoldingsPlan)_ | True when some face changes hands with the commercial bank. |
| 21325 | 3 | `public String saleWords(String face)` _(in Game.HoldingsPlan)_ | The central bank's sale in the Policy screen's words, after "the commercial bank takes" (PolicyScreen.holdingsBankWords()), with `face` the face as the screen writes money: an estimate at today's prices and no bound, ... |
| 21333 | 3 | `public String buyWords(String face)` _(in Game.HoldingsPlan)_ | The central bank's purchase in the same words, after "the commercial bank gives up" (PolicyScreen.holdingsBankWords()): an estimate, as the sale's is (REV-GM1, delta 4: no exact face on the screen), since the press bo... |
| 21349 | 13 | `public HoldingsPlan holdingsPlan()` | What the dial would do at the next press, read now: the plan openMarketOperation() executes, on the book as it stands. |
| 21364 | 71 | `private HoldingsPlan holdingsPlan(double ranOff)` | The step given what ran off past the dial at this press: pure, and the whole of openMarketOperation()'s deciding. |
| 21454 | 7 | `public double pressRoom()` | The most the next open-market sale may fetch, the one figure the Policy screen's quote and the press's sale both read (holdingsPlan()): the central bank's reserves, projected in the month's own order from where the mo... |
| 21469 | 1 | `double getPressRoomMet()` | ...read. |
| 21475 | 1 | `HoldingsPlan getPressPlanMet()` | ...read. |
| 21478 | 1 | `boolean isTreasuryAhead()` | Whether the next press's settlement with the treasury is still ahead (treasuryAhead), for the checks. |
| 21481 | 1 | `void interruptPressForTest()` | A month left between the treasury's settlement and the press (an exception, a stopped run), for the checks: the phase it leaves. |
| 21490 | 5 | `private void startBetweenMonths()` | The month's phase for the press, put back where a city begins between months: a new world (buildWorld()) and a load (readTheSave()). |
| 21505 | 13 | `static double[] cutSaleToRoom(double room, double price, double[] faceOf, double[] priceOf, int[] months)` | A central bank's sale of its paper cut to the reserves it is paid in (NO MORE THAN IT MADE, GM1): every piece's face cut in place by one share, a billionth under room / price, and its price with it (a piece's price is... |
| 21524 | 1 | `public double bankGainOnHoldingsMove()` | What the dial's move at the next press books to the commercial bank, struck now: its gain on the face it gives up to the central bank (negative: its loss, the paper being worth less than the book carries it at), or wh... |
| 21527 | 5 | `public double bankGainOnHoldingsMove(HoldingsPlan plan)` | ...on a plan already read. |
| 21534 | 1 | `public double bankRatioAfterHoldingsMove()` | Its capital on the measure the Bank tab shows (Bank.bindingRatio()) once the dial's move at the next press is booked and the book re-weighed; as it stands where the dial moves nothing of the bank's. |
| 21537 | 6 | `public double bankRatioAfterHoldingsMove(HoldingsPlan plan)` | ...on a plan already read. |
| 21553 | 30 | `private double buyPaperFromHouseholds(double wanted)` | The rest of a purchase the bank could not fill, from the households' term paper (0.7.15; see THE HOLDINGS DIAL, AT THE TOP OF THE MONTH): pro rata across the pieces they hold that are settled and pay no principal this... |
| 21596 | 30 | `private double buyPaperFromFirms(double wanted)` | The rest of a purchase the bank and the households could not fill, from the businesses' term paper (CD2, slice 4): the households' path with the businesses' share in its place - pro rata across the pieces they hold th... |
| 21640 | 30 | `private double buyPaperFromWorld(double wanted)` | The rest of a purchase the others could not fill, from the world (CD2, slice 5): the businesses' path with the world's share in its place - pro rata across the pieces it holds that are settled and pay no principal thi... |

### THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE (0.7.15, round 2) (lines 21671-21995)

| line | len | member | says |
|---:|---:|---|---|
| 21779 | 1 | **type** `private record ParAlone(RollsInto into, double par, DebtQuote quote)` | Its par alone in one paper, on the terms of the rollover's quote for it. |
| 21782 | 5 | `private static double centralBankShareOf(Debt paper, double principal)` | Its share of a payment of this much principal on this paper: the principal times what it holds over what is outstanding - the split the payment makes (holderShares()). |
| 21789 | 6 | `public double centralBankParFallingDue()` | The central bank's par in what falls due next month, whether it rolls it or not. |
| 21801 | 5 | `public double centralBankOverItsDial()` | How far the central bank's holding is over its dial: what it holds past the dial's share of the term paper, or nothing within the holdings step's own tolerance (openMarketOperation()). |
| 21813 | 4 | `private double centralBankRolls(double par)` | Of this much par of its own falling due, what it rolls at issue: all of it, less what it holds over its dial - and since CBK2 no more of that than the runoff's cap (CentralBank.runoffCap(): the pace, under runoff only... |
| 21819 | 4 | `private boolean termPaperSoldBetweenPresses()` | True if any of the city's own term paper has been sold between the presses and not yet settled: what the central bank's par is added on to. |
| 21832 | 23 | `private void strikeParAlone()` | At the press, with nothing to add its par on to: the paper each maturing piece it holds part of rolls into in the same structure (rollsInto(), at home), its par in each, priced at the rollover's quote for that paper a... |
| 21863 | 103 | `private void rollCentralBankAtIssue()` | THE CENTRAL BANK'S ADD-ON, inside the month's window: the par struck at the press, added on to the city's term paper sold between the presses, pro rata to its face, each at its issue's price on each unit of face; or i... |
| 21978 | 17 | `private double auctionShareTake(double wanted, double rolled)` | THE AUCTION SHARE INSIDE THE CAP (CBK2). |

### a buyback's holders outside the pools (lines 21996-22023)

| line | len | member | says |
|---:|---:|---|---|
| 22014 | 3 | `public double getBuybackUnsettled()` | What the treasury has paid out of the pools for a buyback and the audit has not yet seen leave. |
| 22019 | 1 | `public double getBuybackToHouseholdsUnsettled()` | ...and the households' part of it, which the press has already credited to their savings (MoneyAudit.householdsHeld(), HL1). |
| 22021 | 1 | `public double getBuybackToHouseholds()` |  |
| 22022 | 1 | `public double getBuybackAbroad()` |  |

### WHAT THE TREASURY ACTUALLY DID (lines 22024-22271)

| line | len | member | says |
|---:|---:|---|---|
| 22120 | 3 | `private void receiveUnclaimedCash(double amount)` | Actual unclaimed property or issuer cash; no receivable/mark credits this sink (HT1). |
| 22125 | 4 | `private void receiveInvestmentTax(String line, double amount)` | The household has paid this cash already, from a fill or its dividend (HT1). |
| 22135 | 5 | `void receiveHomeMarketCash(String line, double amount)` | HO1: cash the owners and their market pay the treasury (the property tax, at a closing the land transfer tax and the insurer's premium, a forced sale's property tax), named in the journal (TreasuryJournal's home lines... |
| 22142 | 5 | `double payHomeClaims(double amount)` | ...and what its insurance pays the bank on the owners' insured loans: a promise, as the landlords' claims are, journalled for the budget's line. |
| 22149 | 6 | `private void strikeHomeLines()` | The budget's home lines, from what the journal recorded since the last strike, press to press: the cash the bridge measures and no other (HO1). |
| 22157 | 19 | `private void takeTreasuryMonth()` |  |
| 22178 | 1 | `public boolean hasTreasuryMonth()` | True once a month has closed. |
| 22180 | 1 | `public double getTreasuryOpening()` |  |
| 22181 | 1 | `public double getTreasuryClosing()` |  |
| 22182 | 1 | `public double getTreasuryRaised()` |  |
| 22183 | 1 | `public double getTreasuryRepaid()` |  |
| 22184 | 1 | `public double getTreasurySurplus()` |  |
| 22187 | 1 | `public double getTreasuryNotCash()` | What the balance charged or booked that the cash did not (CD3, CD7): the discount amortised, less the gain on paper retired and the exchange gain on the foreign debt. |
| 22198 | 1 | `public double getTreasuryCashSurplus()` | The part of last month's surplus that moved cash (SG1): the balance and the bridge's not-cash row, which is the bridge's own identity (surplus + not cash + raised - repaid + the rest = the cash's change). |
| 22201 | 1 | `public double getTreasuryChange()` | What the balance actually did, which is the figure a player watches. |
| 22211 | 3 | `public double getNetPosition()` | The city's net position (0.7.32, the Finances tab's THE BALANCE): its cash - below nothing when it is overdrawn - less the paper it owes and what its central bank has advanced it. |
| 22221 | 3 | `public double getNetPositionAtCarrying()` | The same net position with the paper at what the books carry it at (CD3, spec-city-debt.md 5.4): its face less the discount not yet worn off, plus any premium. |
| 22243 | 4 | `public double getTreasuryUnexplained()` | Everything the three named flows do not explain - the whole of the bridge's last row, "Everything else the treasury did". |
| 22255 | 3 | `public java.util.List<TreasuryJournal.Entry> getTreasuryJournal()` | Last month's journal: the non-budget movements by name, in the order they happened, signed as the treasury sees them. |
| 22260 | 1 | `public TreasuryJournal getTreasuryJournalBook()` | The journal itself, for the harnesses that read past the getter above. |
| 22268 | 3 | `public double getTreasuryResidual()` | What the journal does not explain: the residual after the three named rows AND the journal's lines. |

### FROM EARNED TO THE BUDGET (0.7.31) (lines 22272-22460)

| line | len | member | says |
|---:|---:|---|---|
| 22310 | 44 | `public java.util.List<TreasuryJournal.Entry> getEarnedToBudget()` | The steps from EARNED to the budget's balance, in the Government bridge's order, signed as they move EARNED (+ adds, - takes away); every line, at nothing too. |
| 22356 | 5 | `public double getEarnedResidual()` | What the steps leave between EARNED and the budget: the dials moved since the month was struck, and nothing in a month nobody moved one. |
| 22362 | 7 | `double[] treasuryMonthToSave()` |  |
| 22370 | 10 | `void restoreTreasuryMonth(double[] saved)` |  |
| 22411 | 1 | `double getHandOnPublicPay()` | The public payrolls the last strike debited, which the next sync hands the households (HL2); NaN before any strike. |
| 22413 | 1 | `double getHandOnPensions()` | ...the pensions the treasury paid. |
| 22415 | 1 | `double getHandOnWageTax()` | ...and the wage tax it struck, which the next sync charges. |
| 22418 | 6 | `private void keepHandOn(MoneyAudit.Result struck)` | Keeps the three figures the households are handed on at the next sync from the strike that read them (HL2, item 4). |
| 22436 | 1 | `public double getPostAuditDrift()` | Money that moved after the audit struck. |
| 22439 | 1 | `public String getPostAuditDriftPool()` | Which pool moved most after the strike, for naming the culprit. |
| 22441 | 1 | `public double getPostAuditDriftWorst()` |  |
| 22442 | 1 | `public MoneyAudit.Result getLastMoneyAudit()` |  |
| 22443 | 1 | `public MoneyAudit.Households getLastHouseholdsAudit()` |  |
| 22444 | 4 | `public void InterestExpense(double amount)` |  |
| 22449 | 3 | `public DebtManager getDebtManager()` |  |
| 22454 | 5 | `public void printEndOfTurn()` |  |

### THE CENTRAL BANK AND THE TREASURY (0.7.0) (lines 22461-22773)

| line | len | member | says |
|---:|---:|---|---|
| 22529 | 52 | `private void settleTreasury()` | The treasury's month with its central bank, first thing - inside the audit's window, so every dollar made or destroyed here is one the month declares. |
| 22587 | 5 | `private void centralBankLentBack(double x)` | What the central bank lent the treasury back of a payment to it past its reserves (CentralBank, NO MORE THAN IT MADE; GM1): the treasury paid the whole, and the part past the money the bank has made is an advance on i... |
| 22607 | 3 | `public double treasuryPays(TreasuryLine line, double amount)` | EVERY PAYMENT THE TREASURY MAKES, through one door (0.7.0). |
| 22612 | 9 | `double treasuryPays(TreasuryLine line, double amount, String payee)` | ...and with whom a refusal is owed to - a sector's key, or null. |
| 22623 | 5 | `private void oweArrears(TreasuryLine line, String payee, double refused)` | Books what a discretionary line refused as owed on its key, and in the month's and the lifetime's refused counters: the one place arrears are made (treasuryPays(); owePrizes() in a month the books did not close). |
| 22637 | 4 | `public double discretionaryRoom()` | What the treasury may spend on something that is not a promise, now. |
| 22649 | 19 | `private void payDownArrears()` | Pays down what is owed, oldest first, out of cash above zero. |
| 22677 | 17 | `private double payStudentGrants(double bill)` | The month's student grants, arrears first. |
| 22704 | 6 | `private double payEiBenefits()` | The month's EI, struck again on the pool the month opens with at the dial as the player left it (Unemployment.restrikeBenefits()) and paid in full - a promise - at the top of the month, where the out of work are credi... |
| 22711 | 3 | `private static String arrearsKey(TreasuryLine line, String payee)` |  |
| 22715 | 8 | `private static TreasuryLine arrearsLine(String key)` |  |
| 22725 | 8 | `private Sector arrearsPayee(String key)` | Whose till an arrear is owed to: the named sector, or the builders for the construction lines. |
| 22735 | 1 | `public boolean hasArrears()` | True while anything is owed and unpaid. |
| 22738 | 5 | `public double getArrearsTotal()` | Everything owed and unpaid. |
| 22745 | 8 | `public java.util.Map<TreasuryLine, Double> getArrearsByLine()` | Owed and unpaid, by line - the Government tab's list, in TreasuryLine's order. |
| 22755 | 10 | `public double getArrearsOwedTo(String sectorKey)` | Owed and unpaid to one sector's till (0.7.55): every line payDownArrears() would pay it, by the payee it would pay. |
| 22767 | 1 | `public double getArrearsPaidTo(String sectorKey)` | What the treasury paid this sector's till of its arrears this month (0.7.55) - its statement's arrears line. |
| 22769 | 1 | `public double getArrearsRefusedThisMonth()` |  |
| 22770 | 1 | `public double getArrearsPaidThisMonth()` |  |
| 22771 | 1 | `public double getArrearsRefusedLifetime()` |  |
| 22772 | 1 | `public double getArrearsPaidLifetime()` |  |

### BUYING YOUR OWN DEBT BACK (lines 22774-23097)

| line | len | member | says |
|---:|---:|---|---|
| 22791 | 6 | `public double fairValueOf(Debt debt)` | What one piece is worth to somebody who does not care to hold it, right now: at the curve's rate for the months it has left (0.7.1) - DebtManager.marketValue(), the same curve it was issued on. |
| 22803 | 5 | `public BookDesk bookDesk()` | THE DEBT DESK (CD6): the book page's figures, a line a piece (BookDesk). |
| 22814 | 4 | `public CityBalance cityBalance()` | The city's balance sheet (UX22, Finances' hub): the treasury and the fund against the book as carried, on the desk as bookDesk() strikes it. |
| 22820 | 3 | `public double bookCashCovers(Debt debt)` | What the cash pays of closing one line now at the holders' asks (UX22, the book's ticket): BookDesk.cashCovers() on the whole offerable face, quoted at rest. |
| 22825 | 5 | `public BookDesk.Line bookLine(Debt debt)` | ...and one line of it, for a line's page (CD6): the market struck once, as bookDesk() strikes it, and the line read (BookDesk.line()). |
| 22841 | 3 | `public double quoteRepurchase(Debt debt)` | What clearing the whole of one piece that can be cleared would cost right now (CD4): the reverse auction's price for everything its holders offer, the central bank's face excepted (D18), at any price - the sum of the ... |
| 22853 | 3 | `public double repurchaseGain(Debt debt)` | What the city would book as a gain (positive) or loss (negative) from clearing what quoteRepurchase() clears: the carrying value of that face less the price (CD3) - what the books hold it at against what buying it bac... |
| 22858 | 5 | `public double buybackOfferable(Debt debt)` | The face of a piece its holders can offer: the principal less the central bank's, which does not sell (D18); a dollar piece's all of it, the world's alone (D26). |
| 22887 | 6 | `public Buyback.Result quoteBuyback(Debt debt, double face, double maxPer100)` | THE REVERSE AUCTION, QUOTED (CD4, spec-city-debt.md section 6.2): what buying back this much face of one piece, at no more than this per 100, would take and cost, struck once on the market as it stands - nothing is mo... |
| 22899 | 27 | `public Buyback.Result quoteBuybackAtRest(Debt debt, double face, double maxPer100)` | The same CD4 quote on the market already struck, without repricing it (GV1). |
| 22933 | 4 | `public double bankBuybackGain(Debt debt, Buyback.Result q)` | What this buyback would book to the commercial bank, struck from its quote before it is paid (ASH3, Jerus's Ashbourne finding 13): the bank's price for the face it sells, less what its book carries that face at - the ... |
| 22939 | 4 | `public double bankRatioAfterBuyback(Debt debt, Buyback.Result q)` | The commercial bank's capital on the measure its tab shows (Bank.bindingRatio()) once the buyback is paid and the book re-weighed at the next press; as it stands where it sells nothing. |
| 22951 | 7 | `public Buyback.HonestLine honestLine(Debt debt, Buyback.Result q)` | THE HONEST LINE (CD6, spec-city-debt.md section 6.3), struck from a quote: a buyback's gain is real on the statement, but the cash to pay for it costs today's rate. |
| 22960 | 3 | `private static boolean takesTheWholePiece(double taken, double principal)` | True when this much face is the whole of a piece's principal: all of it but the dust that slices of a holding leave. |
| 22989 | 98 | `public Buyback.Result buyBack(Debt debt, double face, double maxPer100)` | Buys one bond back, in whole or in part, and takes what it bought off the books: the reverse auction of quoteBuyback(), struck and paid. |
| 23094 | 3 | `public double repurchaseDebt(Debt debt)` | Buys back everything the holders offer of one bond, at any price: the thin form of buyBack() the buttons before CD4 knew. |

### the call (CD4, spec-city-debt.md section 6.4; D22, D23, D24) (lines 23098-23240)

| line | len | member | says |
|---:|---:|---|---|
| 23111 | 3 | `public double rateVolatility()` | The volatility of the city's own short rate, a year (D23): the standard deviation of the monthly changes of History's "interestRate" series over the last CallTree.VOL_MONTHS, times the square root of twelve, never und... |
| 23122 | 7 | `public boolean canCall(Debt debt)` | True when this piece can be called now: a callable bond of the city's own, on the books, whose first call month has come (LongTermBond .isCallableNow()) and which has nothing unsettled - a line sold last month has buy... |
| 23131 | 3 | `public double callCost(Debt debt)` | What calling this piece costs: its outstanding principal, 100 per 100 (CallTree.CALL_PRICE), paid to every holder, the central bank's too. |
| 23141 | 3 | `public double callGain(Debt debt)` | What calling the line books as a gain (a loss below nothing) against its carrying value (CD6): what it is carried at less callCost() - the figure callLine() adds to the month's gain on debt retired (NationalAccounts.g... |
| 23152 | 5 | `public double callSaving(Debt debt)` | The present value a call would save (D24): the line's remaining payments at today's curve, as a bond that cannot be called, less what the call pays and less what selling the paper again costs - the auction's fee (issu... |
| 23164 | 4 | `public boolean worthCalling(Debt debt)` | True when calling this callable line is worth it (D24): the saving (callSaving()) passes CallTree.WORTH_CALLING of the face, 3%. |
| 23191 | 41 | `public double callLine(Debt debt)` | Calls one line whole at 100 (CD4): every holder is paid its face - the bank, the households, the businesses, the world and the central bank, which has no say in it (a call is the paper's own term, not a sale a holder ... |

### WHY LAND IS NOT IN THE RENT FLOOR (lines 23241-23329)

| line | len | member | says |
|---:|---:|---|---|
| 23309 | 20 | `public double marginalHousingCost()` | What it costs to supply one more person of dwelling capacity, today. |

### THE FOUNDING MONTH (HBS1, 2026-11-29) (lines 23330-25805)

| line | len | member | says |
|---:|---:|---|---|
| 23351 | 21 | `private void keepTheFoundingState()` |  |
| 23373 | 355 | `private void rebuildSimulationState()` |  |
| 23792 | 31 | `private static String refusal(int slot, DataSave loaded)` | Why a save would not load, or null when it would: the three refusals below, each logged, its file untouched. |
| 23833 | 27 | `private SaveConversions.Prepared prepareLoad(int slot, boolean reuseManagers)` | Why loadGameSave() must not rebuild the world for this slot, or null when it may (FW1, 0.8.37). |
| 23865 | 17 | `private void validatePrepared(int slot, SaveConversions.Prepared prepared, boolean reuseManagers) throws IOException` | Exercise every restore and derived rebuild before changing the city in play. |
| 23884 | 11 | `public void loadGame(int slot)` | Load game |
| 23897 | 10 | `private void loadGame(int slot, SaveConversions.Prepared prepared)` | Both public loaders consume the same completed parse; no converter runs twice during a load. |
| 23915 | 16 | `private OptionalReads.Outcome<byte[]> captureSavedMap(int slot)` | THE CITY MAP, READ BACK (0.7.60): the load pins the sidecar's compressed bytes, stamp and saved month. |
| 23932 | 22 | `private void readTheMap(int slot, Long stamp, Notice.SaveContext context)` |  |
| 23964 | 11 | `private void restoreOilPools(DataSave loaded)` | THE TWO OIL POOLS ON A LOAD (0.7.93, batch O10b; LandManager's THE TWO OIL POOLS): once the land is in place, the offshore pool's E as saved - or, on a save from before SAVE_FORMAT 35, the one pool's E charged to the ... |
| 23976 | 35 | `private void restoreLandOnTheWorld(DataSave loaded, double owned)` |  |
| 24013 | 1599 | `private void readTheSave(int slot, SaveConversions.Prepared prepared)` | The load itself; see loadGame(). |
| 25617 | 1 | `double warrantsCutAtLoadForCheck()` | ...for a harness: what the load in hand cancelled. |
| 25623 | 1 | `double[] transferCutAtLoadForCheck()` | ...for a harness: what the load in hand cut, or null. |
| 25640 | 6 | `private void afterTheRepair(double cut, double[] transfer)` | WHAT A SAVE FROM BEFORE THE RULE CARRIED, PUT RIGHT AT ITS LOAD (REV-FWR1 2, 6, 9; delta 3; delta 4 2): run once, at the load of a save that did not record what its transfer was struck on, whatever was cut (TreasuryFu... |
| 25653 | 4 | `void seedFundLedger()` | THE FUND'S COST BASIS FOR A SAVE FROM BEFORE IT (0.7.39; the project's spec-fund-0739.md, 3.5): each market lot and bond at its market value this month, flagged as such, the rescue lot exact from the counters, one TRA... |
| 25663 | 30 | `private boolean loadHistory(int slot, SaveConversions.Prepared prepared)` | The history already parsed and converted before the world was rebuilt. |
| 25695 | 8 | `private void clearLoadedHistory()` | An optional history that cannot be read starts empty, including the partner years already in memory. |
| 25705 | 3 | `private boolean restoreOwnedHistory(HistorySave loaded)` | Only observations proven to belong to this city reach model readers or the partner record. |
| 25709 | 17 | `private boolean restoreOwnedHistory(HistorySave loaded, int throughMonth)` |  |
| 25727 | 1 | **type** `private record HistoryInput(SavedHistory.Recovery selected, SavedHistory.Reference source, String hash, boo...` |  |
| 25730 | 14 | `private OptionalReads.Outcome<HistoryInput> historyInput(int slot)` |  |
| 25745 | 60 | `public void loadHistory(int slot)` |  |

### THE CURRENCY REFORM (lines 25806-25836)

| line | len | member | says |
|---:|---:|---|---|
| 25816 | 18 | `private void seedMoneyConstants(double unit)` | Seeds every money constant struck in founding dollars at a unit: the load path's list since the reform. |
| 25835 | 1 | `public Denomination getDenomination()` |  |

### THE MONEY'S EPOCH (REV-CUR1 delta 3, A, 2026-12-14) (lines 25837-25926)

| line | len | member | says |
|---:|---:|---|---|
| 25848 | 1 | `public int moneyEpoch()` | The money's epoch now, taken by a screen with the figures it draws. |
| 25855 | 8 | `public boolean inMoneyOf(int epoch, Runnable action)` | Runs a money-taking action whose figures were drawn in `epoch`, or refuses it when a reform has moved the money since: nothing is done and the inbox says to enter it again. |
| 25865 | 5 | `public boolean inToday(int epoch)` | Whether a gesture begun in `epoch` is of today's money; where not, the inbox's one line. |
| 25872 | 1 | `public MoneyDraft draft(double amount)` | A sum worked out now, in today's money (MoneyDraft): typed into a box on show, or read off the model as it is set. |
| 25879 | 10 | `public boolean current(MoneyDraft...sums)` | Whether every one of these sums is in today's money (REV-CUR1 delta 4), both of a pair together; where one was worked out before a reform, the inbox says to enter it again. |
| 25891 | 8 | `public boolean gate(MoneyDraft...sums)` | The gate a money-moving call passes its drafted sums through (Gated): current(), counted as a gate passed or refused, which the watch reads. |
| 25901 | 1 | `public boolean gate(int epoch)` | The gate for a quote or a gesture struck in `epoch`, whatever its sum, nothing included (REV-CUR1 delta 9, P2): counted, passed or refused. |
| 25904 | 1 | `public void moneyRefused()` | A money-moving call refused for a sum that is not the one its ask was quoted with (REV-CUR1 delta 5): the inbox says to enter it again. |
| 25911 | 1 | `public long refusals()` |  |
| 25914 | 6 | `private void refused()` | The inbox's one line for this reform, once. |
| 25925 | 1 | `public boolean reformCurrency(double factor, int epoch)` | reformCurrency() for a preview drawn in the money's `epoch` (REV-CUR1 delta 5, 3): a reform since, the automatic one included, refuses it with the inbox's line, its factor being of a money that has gone. |

### the bank's offer, the overdraft and the call, in the money of their press (REV-CUR1 delta 6, B): no money-moving call (lines 25927-25952)

| line | len | member | says |
|---:|---:|---|---|
| 25931 | 1 | `public boolean acceptPreferredOffer(int epoch)` | acceptPreferredOffer() for a press taken in the money's `epoch`: refused, with the inbox's line, when a reform has moved it since. |
| 25934 | 8 | `public boolean fundPreferredOffer(int epoch, boolean bond)` | The offer's shortfall raised on the build bond (`bond`) or the build bill and the offer accepted, for a press taken in `epoch`. |
| 25944 | 3 | `public<T> T onTheOverdraft(int epoch, double invoice, java.util.function.Supplier<T> order, T refused)` | onTheOverdraft() for a press taken in `epoch`: `refused`, nothing ordered, when a reform has moved the money since. |
| 25949 | 3 | `public double callLine(Debt debt, int epoch)` | callLine() for a press taken in `epoch`: nothing paid when a reform has moved the money since. |

### the screens' money-moving calls, each sum as a draft (REV-CUR1 delta 4): the gate is here, whatever page or path presses (lines 25953-25992)

| line | len | member | says |
|---:|---:|---|---|
| 25956 | 1 | `public double fundPayIn(MoneyDraft sum)` | fundPayIn() for a drafted sum, or nothing when it is of another money. |
| 25959 | 1 | `public double fundDrawOut(MoneyDraft sum)` | fundDrawOut() for a drafted sum, or nothing when it is of another money. |
| 25962 | 5 | `private boolean fundBuyShares(int company, MoneyDraft money, double limit)` | fundBuyShares() for a drafted sum, the gated door's body. |
| 25969 | 5 | `private boolean fundBuyBond(int bondId, MoneyDraft money, double limit)` | fundBuyBond() for a drafted sum, the gated door's body. |
| 25976 | 5 | `public boolean fundBuyPackages(LoanPackage.Kind kind, MoneyDraft money)` | fundBuyPackages() for a drafted sum. |
| 25983 | 1 | `public double buyForeignCurrency(MoneyDraft amount, String code)` | buyForeignCurrency() for a drafted local sum, or nothing when it is of another money. |
| 25986 | 1 | `public double sellForeignCurrency(MoneyDraft amount, String code)` | sellForeignCurrency() for a drafted sum, or nothing when it is of another money. |
| 25989 | 3 | `public Buyback.Result buyBack(Debt debt, MoneyDraft face, double maxPer100)` | buyBack() for a drafted face: nothing taken when it is of another money. |

### every money-moving call a screen makes, in the money of its gesture (REV-CUR1 delta 7, 2026-12-15) (lines 25993-26423)

| line | len | member | says |
|---:|---:|---|---|
| 26003 | 1 | **type** `public @ interface Gated` | A money-moving call in the money of its gesture: it takes the epoch first, and refuses one a reform has gone from. |
| 26012 | 1 | `public long gatesPassed()` | How many money-moving calls have passed the gate. |
| 26018 | 1 | `public long gatesRefused()` | How many money-moving calls the gate has refused. |
| 26021 | 5 | `public double[] moneyPrint()` | The city's money as the window's watch reads it round an input: its cash, its vault, what it owes, its stake in the bank and its fund, the fund's orders waiting and the cash they hold, and the bank's cash. |
| 26028 | 9 | `private<T> T gated(int epoch, java.util.function.Supplier<T> call, T refused)` | `call` for a gesture begun in the money's `epoch`; `refused`, nothing done and the inbox's line, when a reform has moved it since. |
| 26039 | 1 | `public int buyLandParcels(int epoch, java.util.List<Integer> ids)` | buyLandParcels() for a gesture begun in `epoch`: none bought when a reform has moved the money since. |
| 26042 | 3 | `public String handleForeignForCash(int epoch, String type, double cashNeededUsd, int duration, double rounding, boolean holdAsR...` | handleForeignForCash() for a gesture begun in `epoch`. |
| 26047 | 3 | `public String handleForeignForCash(int epoch, String type, String money, double cashNeeded, int duration, double rounding, bool...` | handleForeignForCash() in any of the eight moneys, for a gesture begun in `epoch`. |
| 26052 | 1 | `public boolean paveRoads(int epoch, long n)` | paveRoads() for a gesture begun in `epoch`. |
| 26055 | 3 | `public BuildResult buildStack(int epoch, BuildingsTemplate template, long quantity, boolean noConstruction)` | buildStack() for a gesture begun in `epoch`: FAILED, nothing built, when a reform has moved the money since. |
| 26060 | 1 | `public double resolveBank(int epoch)` | resolveBank() for a gesture begun in `epoch`: nothing paid when a reform has moved the money since. |
| 26063 | 1 | `public double defaultOnForeignDebt(int epoch, String because)` | defaultOnForeignDebt() for a gesture begun in `epoch`. |
| 26066 | 1 | `public String fitForCity(int epoch, BuildingsTemplate t, String pieceId)` | fitForCity() for a gesture begun in `epoch`: the refusal's words when a reform has moved the money since. |
| 26069 | 1 | `public String handSiteAbroad(int epoch, String key)` | handSiteAbroad() for a gesture begun in `epoch`. |
| 26072 | 1 | `public boolean demolish(int epoch, BuildingsTemplate t, long n)` | demolish() for a gesture begun in `epoch`; refused, the hand's refusal says why. |
| 26075 | 1 | `public boolean buyOutAndDemolish(int epoch, BuildingsTemplate t, long n)` | buyOutAndDemolish() for a gesture begun in `epoch`. |
| 26078 | 1 | `public boolean restartShell(int epoch, int templateId)` | restartShell() for a gesture begun in `epoch`. |
| 26081 | 1 | `public boolean demolishShell(int epoch, int templateId)` | demolishShell() for a gesture begun in `epoch`. |
| 26084 | 5 | `private boolean handGated(int epoch, java.util.function.Supplier<Boolean> call)` | A hand on the city's buildings, gated: refused, getLastHandRefusal() gives the page its words. |
| 26091 | 3 | `public boolean fundBuyShares(int epoch, int company, MoneyDraft money, double limit)` | fundBuyShares() for a gesture begun in `epoch`, the sum drafted and the limit a price in it. |
| 26096 | 3 | `public boolean fundBuyBond(int epoch, int bondId, MoneyDraft money, double limit)` | fundBuyBond() for a gesture begun in `epoch`. |
| 26101 | 3 | `public boolean fundSellShares(int epoch, int company, double shares, double limit)` | fundSellShares() for a gesture begun in `epoch`, its limit a price in that money. |
| 26106 | 3 | `public boolean fundSellBond(int epoch, int bondId, double face, double limit)` | fundSellBond() for a gesture begun in `epoch`. |
| 26114 | 1 | `public boolean fundCancelOrder(int epoch, int i)` | fundCancelOrder() for a gesture begun in `epoch`. |
| 26117 | 1 | `public boolean fundCancelPackages(int epoch, LoanPackage.Kind kind)` | fundCancelPackages() for a gesture begun in `epoch`: the same. |
| 26120 | 3 | `public boolean canReformCurrency()` | Whether the reform button should be showing. |
| 26129 | 5 | `public static double afterReform(double figure, double factor)` | The reform's preview (UX22, the dials' reform row): what a figure in the city's money would read after reformCurrency(factor), struck as the reform strikes it (times 1 / factor), so the dials do not divide; the figure... |
| 26162 | 241 | `public boolean reformCurrency(double factor)` | Lops zeros off the currency: one new dollar for `factor` old ones. |
| 26414 | 4 | `boolean reformCurrencyForTest(double factor)` | The reform without the player's eligibility gates (price level and dated Bank of Canada), for a harness. |

### THE MONEYS REFORM THEMSELVES (CUR1, Jerus 2026-12-13, desk chat) (lines 26424-26495)

| line | len | member | says |
|---:|---:|---|---|
| 26431 | 1 | `public MoneyReform getMoneyReform()` |  |
| 26444 | 33 | `private void reformTheMoneys()` | The moneys' own reform, at the start of a month (nextMonth). |
| 26479 | 1 | `void reformTheMoneysNextMonthForTest(int cityZeros)` | The next month's start as a shared date with the city dropping this many zeros, for DenominationCheck's skip across it (the count is MoneyReformCheck's). |
| 26482 | 4 | `void reformTheMoneysNextMonthForTest(int cityZeros, java.util.Map<String, Double> levels)` | The same, with these moneys' prices against their founding's in place of the world's, for MoneyReformCheck's foreign drop alone. |

