# Game.java - 26,599 lines · 1288 methods · 43 constants · model

`ham/citybuildersim/Game.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (181), [Debt](Debt.md) (118), [Auction](Auction.md) (100), [DebtQuote](DebtQuote.md) (88), [DecisionLog](DecisionLog.md) (86), [Equity](Equity.md) (83), [ForeignAccounts](ForeignAccounts.md) (74), [TreasuryLine](TreasuryLine.md) (71), [BusinessDebtManager](BusinessDebtManager.md) (62), [MoneyText](MoneyText.md) (57), [LandManager](LandManager.md) (55), [GameLog](GameLog.md) (52), [Good](Good.md) (48), [ConstructionControl](ConstructionControl.md) (47), [AgeBand](AgeBand.md) (47), [ResearchCatalog](ResearchCatalog.md) (42), [GameFiles](GameFiles.md) (41), [DebtManager](DebtManager.md) (41), [Rollover](Rollover.md) (40), [Landmasses](Landmasses.md) (40), [TreasuryJournal](TreasuryJournal.md) (39), [Sector](Sector.md) (38), [CityMap](CityMap.md) (37), [BusinessInvestment](BusinessInvestment.md) (33), [Markets](Markets.md) (33), [PriceIndex](PriceIndex.md) (32), [Resource](Resource.md) (31), [TreasuryFund](TreasuryFund.md) (30), [JobType](JobType.md) (29), [WorldMoneys](WorldMoneys.md) (29)... and 179 more

**Used by (467):** [AdviceValueOracle](AdviceValueOracle.md), [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [Alerts](Alerts.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankScreen](BankScreen.md), [BankStanceCheck](BankStanceCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowBench](BorrowBench.md), [BorrowCheck](BorrowCheck.md), [BorrowScreen](BorrowScreen.md), [BorrowScreenCheck](BorrowScreenCheck.md), [Borrowing](Borrowing.md), [BottomConsole](BottomConsole.md), [BridgeCheck](BridgeCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServices](BusinessServices.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CementConcrete](CementConcrete.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankScreen](CentralBankScreen.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [CentralDials](CentralDials.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [ChartCheck](ChartCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityBasket](CityBasket.md), [CityNeeds](CityNeeds.md), [ClockCheck](ClockCheck.md), [CoalMining](CoalMining.md), [CoalMiningCheck](CoalMiningCheck.md), [ConsoleBench](ConsoleBench.md), [Construction](Construction.md), [ConstructionBench](ConstructionBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMining](CopperMining.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefining](CopperRefining.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CreditRulesPane](CreditRulesPane.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [Debt](Debt.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DebtManager](DebtManager.md), [DebtMoneysCheck](DebtMoneysCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeskCheck](DeskCheck.md), [DeterminismCheck](DeterminismCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EconomyManager](EconomyManager.md), [EdgeBench](EdgeBench.md), [EducationCheck](EducationCheck.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquipmentFit](EquipmentFit.md), [EquipmentForms](EquipmentForms.md), [EquityCheck](EquityCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [ExtractionSector](ExtractionSector.md), [FB13Check](FB13Check.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FinanceFigures](FinanceFigures.md), [FinanceSheets](FinanceSheets.md), [FinancesBench](FinancesBench.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FirstGoal](FirstGoal.md), [FirstHour](FirstHour.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [Fitout](Fitout.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FloatingRateNote](FloatingRateNote.md), [FloorView](FloorView.md), [FollowBench](FollowBench.md), [FoodIndustry](FoodIndustry.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessing](FoodProcessing.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [Forestry](Forestry.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [Founding](Founding.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [FundLedger](FundLedger.md), [FundLedgerCheck](FundLedgerCheck.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [FundingBench](FundingBench.md), [FundingPageCheck](FundingPageCheck.md), [GameFiles](GameFiles.md), [GapFunding](GapFunding.md), [GapFundingCheck](GapFundingCheck.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMining](GoldMining.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayer](GovernmentPlayer.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundInputCheck](GroundInputCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeavyIndustry](HeavyIndustry.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HistoryCheck](HistoryCheck.md), [HistoryInstallFailure](HistoryInstallFailure.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HoldingsRulesPane](HoldingsRulesPane.md), [HomeFuel](HomeFuel.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HomeRowsCheck](HomeRowsCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdDebtPanel](HouseholdDebtPanel.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [IndustryPicture](IndustryPicture.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InflationLinkedBond](InflationLinkedBond.md), [InfrastructureCheck](InfrastructureCheck.md), [InputRecorder](InputRecorder.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InterventionCheck](InterventionCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandRailCheck](IslandRailCheck.md), [IssueCapCheck](IssueCapCheck.md), [Kept](Kept.md), [KeptBench](KeptBench.md), [KeptBondMarket](KeptBondMarket.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandClassView](LandClassView.md), [LandMap](LandMap.md), [LandNationsCheck](LandNationsCheck.md), [LandScreen](LandScreen.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LicenceFees](LicenceFees.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LoanPackage](LoanPackage.md), [LongPlaytest](LongPlaytest.md), [LongTermBond](LongTermBond.md), [LuxuryCounter](LuxuryCounter.md), [LuxuryRetail](LuxuryRetail.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MagnitudeSteps](MagnitudeSteps.md), [Manufacturing](Manufacturing.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCards](MapCards.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MapLenses](MapLenses.md), [MapView](MapView.md), [MapWaitBench](MapWaitBench.md), [MarketClearCheck](MarketClearCheck.md), [Markets](Markets.md), [MaterialsCheck](MaterialsCheck.md), [MedicineCheck](MedicineCheck.md), [MediumTermBond](MediumTermBond.md), [Mining](Mining.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyAudit](MoneyAudit.md), [MoneyBench](MoneyBench.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [Motoring](Motoring.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [Offending](Offending.md), [Oil](Oil.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OreView](OreView.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PartnersPage](PartnersPage.md), [PartnersView](PartnersView.md), [PassThroughCheck](PassThroughCheck.md), [PegAnchorCheck](PegAnchorCheck.md), [Pieces](Pieces.md), [PlanCheck](PlanCheck.md), [PlantFreightCheck](PlantFreightCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyBench](PolicyBench.md), [PolicyCheck](PolicyCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PortDivision](PortDivision.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerView](PowerView.md), [PowerViewCheck](PowerViewCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [ProcessingSector](ProcessingSector.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Quarrying](Quarrying.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [Rankings](Rankings.md), [RankingsBench](RankingsBench.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md), [RateRuleCheck](RateRuleCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [RealEstate](RealEstate.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [Recipes](Recipes.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [Refining](Refining.md), [ReformDials](ReformDials.md), [ReformFields](ReformFields.md), [ReformFlowTwin](ReformFlowTwin.md), [ReformPanelTwin](ReformPanelTwin.md), [ReformPayments](ReformPayments.md), [ReformTwin](ReformTwin.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayMode](ReplayMode.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [ResearchScreen](ResearchScreen.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [Restaurants](Restaurants.md), [RestaurantsCheck](RestaurantsCheck.md), [RestructureCheck](RestructureCheck.md), [Retail](Retail.md), [RoadCheck](RoadCheck.md), [RobustnessCheck](RobustnessCheck.md), [RunRenders](RunRenders.md), [RunWorksCheck](RunWorksCheck.md), [SalesFoot](SalesFoot.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SavedCities](SavedCities.md), [SavedHistory](SavedHistory.md), [ScaleCheck](ScaleCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [Sector](Sector.md), [SectorBooks](SectorBooks.md), [SectorFlow](SectorFlow.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorView](SectorView.md), [Sectors](Sectors.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [ShortTermTBill](ShortTermTBill.md), [SicknessCheck](SicknessCheck.md), [SimulationEngine](SimulationEngine.md), [SingleEdgesBench](SingleEdgesBench.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SoundCheck](SoundCheck.md), [SpreadPlanner](SpreadPlanner.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StaffingTieCheck](StaffingTieCheck.md), [SteadyBench](SteadyBench.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [Substations](Substations.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeBand](TradeBand.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TradeFoot](TradeFoot.md), [TradeScreen](TradeScreen.md), [TreasuryCheck](TreasuryCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [UtilitiesHandler](UtilitiesHandler.md), [VanCheck](VanCheck.md), [VaultMoneysCheck](VaultMoneysCheck.md), [VaultTable](VaultTable.md), [VaultView](VaultView.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProducts](WoodProducts.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBookCheck](YearBookCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 266 | A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) |
| 1320 | THE CITY FOUNDED THE 1900 WAY, AND WHAT A NEW BUILDING COMES WITH (R1b, 2026-11-05; docs/studies/research-design.md 2... |
| 1347 | THE FOUNDERS' GOLD (FB14, 2026-11-20; GD3-F, spec-gold-money 4.3) |
| 1459 | THE FITTING ORDERED, PAID, BOUGHT AND WORKED (R1b, 2026-11-05; docs/studies/research-design.md 2.2 step 5) |
| 1485 | THE CITY'S RESEARCH IN THE MONTH (R3, 2026-11-06; docs/studies/research-design.md 5.1, 5.2) |
| 1856 | THE FOUNDING RESERVE (2026-09-21) |
| 1913 | · THE FOUNDING RECORD (0.7.10) |
| 1955 | THE WORLD MARKET (WN3, 2026-10-28; docs/studies/spec-nations.md 4, 6 and D28) |
| 2207 | THE WORLD'S MONEYS IN THE MONTH (WN4, 2026-10-30; docs/studies/spec-exchange-rates.md 3.5 and 3.7) |
| 2671 | THE REAL US DOLLAR (WN4, D29; RealDollar, docs/studies/spec-exchange-rates.md 3.9) |
| 2774 | THE CITY MAP (0.7.60, batch J3; the project's spec-land.md 2.5) |
| 2956 | · THE FIRST DRAW, AWAY FROM THE SCREEN (0.7.61, batch J4) |
| 3158 | THE CONSTRUCTION SUBSIDY - removed in 0.7.1 |
| 3181 | STANDING POLICY: NEVER LET THIS SECTOR SHRINK |
| 3416 | LAND IS BOUGHT IN DOLLARS (0.7.6) |
| 3558 | THE NATIONS THAT SELL THE LAND (WN5, 2026-11-01; docs/studies/spec-nations.md 6.2-6.4) |
| 3757 | · AN ORDER PAID FROM ITS OWN BOND'S PROCEEDS (OA1, 2026-11-25) |
| 3780 | · AN ORDER PAID ON THE OVERDRAFT (UX16, 2026-12-03) |
| 3842 | · WHEN THE CITY IS SHORT, AND SEVERAL AT ONCE (0.7.13) |
| 4036 | · THE BEST OFFER FOR WHAT THE CITY NEEDS (0.7.57, spec-land star 14) |
| 4205 | PRIVATE INVESTMENT |
| 4891 | · AND THE BALANCE SHEET |
| 5178 | THE HOUSEHOLDS BUY CARS - its own class since 2026-09-18: Motoring.java. |
| 5303 | THE LUXURY COUNTER (2026-09-17) - its own class since 2026-09-18: LuxuryCounter.java. |
| 5337 | THE BANK AND THE EXCHANGE, FROM THE MONTH'S SIDE |
| 6024 | THE CITY'S FUND AND THE BANK'S RESCUE (0.7.14) |
| 6183 | · the preferred offer |
| 6366 | · what the fund is worth |
| 6443 | · the dial |
| 6634 | · the hand |
| 6787 | · an Insane founding |
| 6931 | WHAT THE D$ IS HELD TO (XR2, 2026-10-22; ForeignAccounts, THE REGIMES) |
| 7100 | THE STRATEGIC RESERVE (0.7.85, batch O8; docs/studies/spec-oil.md 2.8) |
| 7259 | ZONING (0.7.107, batch Z1; Jerus, 2026-10-08, the project's |
| 7358 | SHRINKING |
| 7707 | THE CONSTRUCTION WARNING |
| 7757 | PRIVATE INVESTMENT WITH NOWHERE TO GO |
| 8209 | THE LARGEST SLICE, WITHOUT COUNTING TO IT (0.7.54) |
| 8657 | THE LANDLORDS' MORTGAGES (0.7.11) |
| 8784 | · the lender's test for one home, for the build card (I13-L) |
| 9032 | · a project's order at the door (FB15, HN1-B) |
| 9127 | THE PLANT'S MATERIAL, TO THE BUILDERS (0.7.8) |
| 9215 | A BOND OR THE BANK, FOR A BUILDING (0.7.12) |
| 9574 | · THE FOREIGN CREWS (FC1; always on offer since FC2) |
| 9662 | THE CHOICES THAT USE THE FOREIGN CREWS (FC2b, 2026-11-24) |
| 10433 | THE BUILDERS' PRICE (0.7.19) |
| 10838 | · BITUMEN FOR THE PAVING (0.7.83, batch O6; docs/studies/spec-oil.md 2.5) |
| 11131 | MATERIAL AT THE PRICE WHEN IT IS USED (0.7.19) |
| 11225 | THE PLAYER'S HAND ON THE QUEUE (0.7.22) |
| 11699 | · F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70; ConstructionControl, F) |
| 11878 | · in the month |
| 12187 | HALF THE PRACTICE, BEFORE THE DOORS OPEN (2026-09-12) |
| 12507 | · THE FRESH WATER LIMIT AND THE COAST (0.7.59, batch J2; spec-land 2.3) |
| 12577 | THE PORT'S LANDMASS (ET5, 2026-10-25; the ET5 design, D10) |
| 12596 | THE HYDRO STATION'S RIVER (HY1, 2026-10-26; docs/queue/HY1-notes.md 1.2 and 1.3) |
| 12623 | THE STEAM PLANTS' COOLING WATER (PW2, 2026-11-23; spec-electricity 2.3; BuildingsTemplate, THE COOLING WATER) |
| 12636 | THE LONG BRIDGES' CROSSING (ET6, 2026-10-26; BridgeSurvey, BridgeWorks, Bridges) |
| 12771 | DEEP WATER'S WORKS (DW1, 2026-10-31; sectors.Oil's DEEP WATER) |
| 13202 | · A RUN OF ORDERS (0.7.40) |
| 13453 | THE CITY'S PAPER, SOLD AT AUCTION (CD2, spec-city-debt.md section 4) |
| 14162 | · A BOND SIZED TO THE CASH IT BRINGS (0.7.10, CD2) |
| 14216 | THE FLOATING-RATE NOTE AND THE INFLATION-LINKED BOND (CD5, |
| 14374 | BORROWING IN SOMEBODY ELSE'S MONEY |
| 14794 | · THE AMORTIZING BOND AND THE DOLLAR PAPER, SIZED TO THE CASH THEY BRING (0.7.13) |
| 14879 | ROLLING WHAT FALLS DUE (0.7.13) |
| 15541 | · THE BANK PAYS FOR THE CITY'S PAPER (2026-09-21) |
| 15877 | · AND THE MONEY THAT LEAVES BECAUSE THE RATE IS BAD. |
| 16079 | · AND THE MONEY THAT IS HERE BECAUSE THE RATE IS GOOD. |
| 16350 | · NOTHING AFTER THE AUDIT MAY MOVE A POOL. |
| 16832 | WHAT IT COSTS TO GO TO MARKET AT ALL |
| 16955 | THE CITY'S CREDIT, IN THE LANGUAGE PEOPLE USE |
| 17388 | DEMOGRAPHICS - LOAD-BEARING SINCE THE SWITCH |
| 18120 | · the owner line's ensemble columns (BO1-S): no argument, so -Densemble.extra reads them by name |
| 18134 | WHO IS AT RISK OF OFFENDING (2026-09-11) - its own class since 2026-09-18: Offending.java. |
| 18147 | THE READINGS THE MONTH TAKES OF THE CITY |
| 18573 | · the price of a place (2026-09-21) |
| 18688 | THE FLOOR UNDER THE VAULT (UX22, docs/queue/UX22.md; mockup 15) |
| 18763 | THE ANCHOR (0.7.42): what the city expects prices to do, and the |
| 18790 | · what the price index is handed (0.7.43; PriceIndex, WHAT IS IN THE BASKET) |
| 18936 | WHAT THE CITY EATS - its own class since 2026-09-18: CityBasket.java. |
| 18981 | THE WORLD, THE BANK, AND THE FIELDS THE MONTH KEEPS |
| 19488 | the save system |
| 19559 | THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) |
| 19670 | THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) |
| 20225 | THE RECORDING (TR1, 2026-10-31) |
| 20676 | PAYING THE WORLD BACK |
| 20853 | THE HOLDERS ARE PAID (0.7.1) |
| 20979 | · the desk, for the households |
| 21104 | · THE HOUSEHOLDS TAKE THEIR SHARE (0.7.1) |
| 21290 | THE HOLDINGS DIAL, AT THE TOP OF THE MONTH (0.7.1) |
| 21788 | · THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE (0.7.15, round 2) |
| 22113 | · a buyback's holders outside the pools |
| 22141 | WHAT THE TREASURY ACTUALLY DID |
| 22393 | · FROM EARNED TO THE BUDGET (0.7.31) |
| 22589 | THE CENTRAL BANK AND THE TREASURY (0.7.0) |
| 22903 | BUYING YOUR OWN DEBT BACK |
| 23212 | · the call (CD4, spec-city-debt.md section 6.4; D22, D23, D24) |
| 23353 | WHY LAND IS NOT IN THE RENT FLOOR |
| 23442 | THE FOUNDING MONTH (HBS1, 2026-11-29) |
| 23796 | · · the three the monthly path sets and this did not |
| 25881 | THE CURRENCY REFORM |
| 25912 | · THE MONEY'S EPOCH (REV-CUR1 delta 3, A, 2026-12-14) |
| 26002 | · the bank's offer, the overdraft and the call, in the money of their press (REV-CUR1 delta 6, B): no money-moving call |
| 26028 | · the screens' money-moving calls, each sum as a draft (REV-CUR1 delta 4): the gate is here, whatever page or path presses |
| 26068 | · every money-moving call a screen makes, in the money of its gesture (REV-CUR1 delta 7, 2026-12-15) |
| 26528 | THE MONEYS REFORM THEMSELVES (CUR1, Jerus 2026-12-13, desk chat) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 4073 | `Game.LandNeed.Kind.ROOM` |  |
| 4073 | `Game.LandNeed.Kind.SHORTFALL` |  |
| 4073 | `Game.LandNeed.Kind.DEPOSIT` |  |
| 4073 | `Game.LandNeed.Kind.COAST` |  |
| 10996 | `Game.SiteProgress.BUILDING` |  |
| 10996 | `Game.SiteProgress.WAITING_FOR_CREWS` |  |
| 10996 | `Game.SiteProgress.STALLED` |  |
| 12185 | `Game.BuildResult.SUCCESS` |  |
| 12185 | `Game.BuildResult.NEEDS_FUNDING` |  |
| 12185 | `Game.BuildResult.NO_LAND` |  |
| 12185 | `Game.BuildResult.NO_DEPOSIT` |  |
| 12185 | `Game.BuildResult.NO_LICENCE` |  |
| 12185 | `Game.BuildResult.FAILED` |  |
| 12185 | `Game.BuildResult.NO_COAST` |  |
| 12185 | `Game.BuildResult.NO_RIVER` |  |
| 12185 | `Game.BuildResult.NO_BRIDGE` |  |
| 12185 | `Game.BuildResult.NOT_KNOWN` |  |
| 12185 | `Game.BuildResult.NO_WATER` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 255 | `Game.MARKET_SEED_SALT` | `0x4D41524B45545852L` | Salt for the D$'s market seed, so the market's path is not the world's own seed spelled again ("MARKETXR"). |
| 286 | `Game.THE_CITYS` | `theCitysFields()` | Every field a founding puts back: each one that does not say it outlives the city. |
| 832 | `Game.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |
| 963 | `Game.FOUNDING_YARD` | `"Builders' Yard"` | The builders' building a city is founded with (PT1-M4): see foundingYard(). |
| 1905 | `Game.FOUNDING_CASH` | `100_000 * PriceLevel.FACTOR` | What the founders leave in the treasury, in thousands: D$100M since 0.7.10 (D$2.5B before) - the founding village and one of the first big works; the city borrows for the rest. |
| 1908 | `Game.FOUNDING_RESERVE_USD` | `25_000 * PriceLevel.FACTOR` | What the founders leave in the vault, in thousands of US dollars: US$25M since 0.7.10 (US$1B before), bought on day one at the opening rate - years of a young city's imports, three months of a town of 8-10k. |
| 1911 | `Game.FOUNDERS_NOTE_MONTHS` | `120` | For this many months the screens say where the vault's first dollars came from; after that they are the city's own. |
| 2253 | `Game.RISK_OFF_NAMED` | `{ "JPY", "CHF", "AUD" }` | The three the log names in a risk-off: the yen and the franc rise, the Australian dollar falls. |
| 2797 | `Game.MAX_PENDING_MAP_BYTES` | `16 * 1024 * 1024` | Maximum compressed sidecar retained by a load: 16 MiB bounds optional map input independently of its expanded size. |
| 3592 | `Game.LAND_FILES` | `new java.util.HashMap<>()` | The world files opened for the land office, by path: opened once per JVM and never closed (MapView keeps its own open the same way), so the cities of a JVM share them. |
| 4185 | `Game.FOUNDING_MONTH` | `1` | The month a city is founded in, which its first press runs. |
| 4423 | `Game.STATIONS_SLOT` | `"Filling stations"` | Where the forecourts' word is filed among the month's investment lines (0.7.83): apart from the shops', as the bank's is. |
| 4426 | `Game.LABS_SLOT` | `"Research labs"` | Where the Research Labs' word is filed among the month's investment lines (R4): apart from Business Services' own, as the forecourts' is. |
| 8352 | `Game.COUNTDOWN_SLICES` | `16` | The countdown's own slices consider() asks before it searches: an order trimmed by fewer is decided slice by slice, as before 0.7.54. |
| 8355 | `Game.PRIME_SCAN_SLICES` | `4096` | The largest order whose refusal asks every slice whether it would carry its interest at prime, as the countdown did; a larger one asks the four that decide it. |
| 9594 | `Game.ForeignOffer.NONE` | `new ForeignOffer(0, 0, 0, 0)` | No trade at all: every figure nothing. |
| 10596 | `Game.NO_GROUND_AHEAD` | `new GroundAhead(0, 0, 0, 0)` |  |
| 10856 | `Game.BITUMEN_BINDER_SHARE` | `.05` | The share of an asphalt surface's weight that is bitumen: five per cent [R18]. |
| 11394 | `Game.HOMES_FAMILIES_OWN` | `"families own homes in them"` | Why homes that stand are not the landlords' to sell to the city (HO1). |
| 11487 | `Game.LAST_DEPOT_WORDS` | `"the last one builds"` | The words for the builders' last depot that demolishable() keeps (PT1-M4): what Construction's Pull down and the lit card say beside "17 of 18 can go". |
| 12199 | `Game.LICENCE_COVER_TO_OPEN` | `.5` |  |
| 12806 | `Game.BRIDGE_FOR_GOOD` | `"A bridge stands for good: taking one down is not built yet"` | Why a bridge cannot be demolished (ET6-C): one that stands is for good until the demolition of a bridge is built. |
| 13769 | `Game.CENTS_PER_UNIT` | `100 / PriceLevel.FACTOR` | How many of the model's proceeds granules go to a unit of money: a hundred at today's prices, and a hundred over the founding's price level (PriceLevel.FACTOR) at the founding's, so a proceeds figure is rounded to the... |
| 14436 | `Game.DEFAULT_OVERDRAFT_YEARS` | `1.0` | How deep the city may go before its foreign creditors are not paid. |
| 14606 | `Game.NO_DOLLAR_FLOAT_OR_LINKED` | `"Floating-rate notes and inflation-linked bonds are issued at home only."` | What the treasury is told when it asks for a dollar floater or linker. |
| 14650 | `Game.FOREIGN_QUOTE_ITERATIONS` | `50` | The most times the dollar quote's fixed point is walked; it settles to 1e-13 in a handful. |
| 14811 | `Game.BUILD_NOTE_GRANULE` | `1000 * PriceLevel.FACTOR` | A founding-price bill granule retained for explicit quote fixtures; live funding and rollover use fundingLot() (SZ1). |
| 16854 | `Game.BUILD_NOTE_MONTHS` | `6` | The term of the note the build screen offers when the treasury cannot pay for an order - the player's choice, and the only note sized to a gap since 0.7.0. |
| 16866 | `Game.BUILD_BOND_YEARS` | `20` | The term of the bond the build screen offers beside the note (0.7.10): a long-lived asset financed with long-lived debt, the matching principle, so a plant is paid for over the years the city uses it. |
| 16869 | `Game.BUILD_BOND_GRANULE` | `100 * PriceLevel.FACTOR` | A founding-price bond granule retained for explicit quote fixtures; live funding and rollover use fundingLot() (SZ1). |
| 16897 | `Game.FIXED_ISSUE_COST` | `12 * PriceLevel.FACTOR` | Bond counsel, rating and printing. |
| 16908 | `Game.UNDERWRITING_SPREAD` | `.0075` | Underwriter's spread, as a fraction of face: 0.75%, inside the 0.5-1% gross spread investment-grade issues pay (Melnik & Nissim, 2003). |
| 16948 | `Game.MINIMUM_ISSUE_FLOOR` | `50 * PriceLevel.FACTOR` | The floor under minimumIssueSize(), in thousands: $50k, so a brand new city can still borrow. |
| 19004 | `Game.SHORTFALL_DUST` | `1e-9` | Monetary rounding, as a share of the amount or of one founding thousand, whichever is larger. |
| 19495 | `Game.AUTOSAVE_MONTHS` | `12` | How many months between autosaves. |
| 20240 | `Game.RECORD_BACKLOG` | `6` | The most recording writes the writer may be behind by (months and histories not yet on disk): the clock then records nothing that month, and a skip waits. |
| 20243 | `Game.RECORDING_NAME` | `"Recording"` | The name a recorded month's save carries in its header (the slot name a save has): the same whether the month was filled for the recording or shared with the autosave's. |
| 20246 | `Game.RECORD_WAIT_MS` | `30_000` | The longest a skip waits for the writer to get inside RECORD_BACKLOG, in milliseconds, before it records nothing that month: a writer that cannot write must not hold the skip for ever. |
| 21420 | `Game.HoldingsPlan.NONE` | `new HoldingsPlan(0, 0, 0, 0, 0, java.util.List.of(), new double [ 0 ], new do...` | A step that moves nothing. |
| 21455 | `Game.HoldingsPlan.PRICE_WORDS` | `"the price is set at the press"` | Why every move of the press is quoted as an estimate (saleWords(), buyWords()). |
| 21458 | `Game.HoldingsPlan.ESTIMATE_WORDS` | `"the month's repayments to the central bank come first, and " + PRICE_WORDS` | ...and a sale's, which the reserves may cut (saleWords()). |
| 22722 | `Game.CENTRAL_BANK_LENT_BACK` | `"Advanced by the central bank to pay it(printed)"` | The treasury journal's line for what the central bank lent the treasury back of a payment to it past its reserves (centralBankLentBack()). |
| 26081 | `Game.REFORMED_SINCE` | `"Not done: the money was reformed"` | What a page shows beside a call the gate refused; the inbox's line says why. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 23 | `private boolean isRunning` |  |
| 30 | `private int month` | Game state fields |
| 32 | `private transient boolean settlingMonth` | The press has passed its opening transactions and will publish the market at close. |
| 33 | `private double cash` |  |
| 34 | `private long population` |  |
| 35 | `private long[] jobs` |  |
| 36 | `private BuildingManager buildingManager` |  |
| 37 | `private EconomyManager economyManager` |  |
| 38 | `private PopulationManager populationManager` |  |
| 39 | `private ServicesManager servicesManager` |  |
| 40 | `private DataSave dataSave` |  |
| 41 | `private HistorySave historySave` |  |
| 42 | `private List<SavedHistory.Reference> earlierHistories` |  |
| 51 | `private Inbox inbox` | What the city has had to say for itself. |
| 54 | `private Alerts alerts` | Every open condition the alert row shows, and what the player has put away (UX3; Alerts): beside the inbox, which keeps its stories. |
| 61 | `private SectorBooks sectorBooks` | The sector statements. |
| 73 | `private DecisionLog decisions` | What the player decided, and when (0.7.23; DecisionLog): every change of a policy and every spend at scale, at the month it was made. |
| 84 | `private AutoBuilder autoBuilder` | Automatic building (0.7.73; AutoBuilder): the player's switch and two sliders, the orders it placed and what held it back. |
| 96 | `private StrategicReserve reserve` | The city's strategic reserve of crude (0.7.85, batch O8; StrategicReserve): what its tanks hold and cost, the fill ordered and the release standing, and the month's trades the next strike settles. |
| 108 | `private OldMetal oldMetal` | The city's old steel (0.7.123, batch I4; OldMetal): what its scrapped cars, its demolitions, its fabricators' offcuts and its worn-out wagon sets throw out each month, which Iron & Steel's Scrap Yards buy at 70% of sc... |
| 119 | `private Ports ports` | The city's ports (0.7.86, batch O9; Ports): the berths' shares of each kind of cargo in force, and the month's tonnes by sea, struck with the railway's month (chargeFreight()). |
| 139 | `java.util.function.Consumer<Boolean> autoBuildProbeForTest` | A harness's look at the city either side of automatic building's pass (AutoBuildCheck): false before, true after. |
| 141 | `transient java.util.function.IntConsumer historyRecordProbeForTest` | A scoped check's look before recording (0), after current prices/rates (1), and after recording (2). |
| 142 | `private transient boolean volatilityHistoryPending` |  |
| 151 | `private final GameFiles gameFiles` | Where saves live and how they are written. |
| 152 | `private HistoryGrapher historyGrapher` |  |
| 153 | `private DebtManager debtManager` |  |
| 155 | `private SimulationEngine simulationEngine` |  |
| 157 | `long materialsConsumed` |  |
| 161 | `double receiptMaterials` | The last order's material, in units - drawn by the crews as they build. |
| 162 | `double totalBuildingCost` |  |
| 163 | `private boolean hasNewReceipt` |  |
| 164 | `String lastBuildingName` |  |
| 173 | `long lastBuildQuantity` | How MANY of them, so the receipt can say "3 x Walk-in Clinic". |
| 187 | `private int receiptSerial` | WHICH receipt this is, counted up forever. |
| 214 | `boolean reports` | Console output per month: seven sector income statements and three 12x60 ASCII graphs. |
| 215 | `boolean graphs` |  |
| 218 | `boolean initialized` | boolean |
| 1187 | `private String loadFailure` | Why the last load did not happen, or null. |
| 1191 | `private boolean validatingSave` | Validation belongs to this throwaway Game, including the city its restore rebuilds. |
| 1278 | `private Recipes recipes` | The recipes each template's buildings run, chosen in a city founded the 1900 way and saved there (R1c): nothing in any other. |
| 1281 | `private volatile java.util.Map<Integer, Double> licenceFees` | The last dispatched royalty per building, immutable and saved because production rows do not survive a load (R2c). |
| 1297 | `private double publicIpPending, publicIpPaid` | The month's bill on the city's own patented works, struck at production and paid at the next strike, and what that strike paid (R2c-P; LicenceFees.capturePublic()). |
| 1315 | `private EquipmentForms equipmentForms` | The shares of the 1900 forms (steam, the farms' horses, the carts') set from the buildings still without the equipment that ends them (R1). |
| 1470 | `private Fittings fittings` | The fittings on site: ordered and paid, not yet worked (R1b). |
| 1480 | `private Research research` | The city's research (R3): the grants, the posts, the work piled on each open problem and the discoveries found here. |
| 1546 | `private double[] researchFill` | The job fill by JobType ordinal the month's research bill was struck at (settleResearchBill()), or null before any month; for the harnesses and the screens that show the posts filled. |
| 1555 | `private double prizePaid` | The prize the treasury paid the Research Labs this month (finalUpdateEconomy(), TreasuryLine.PRIZES), the labs' part of the finds' purses less what the ceiling refused (that is owed as arrears). |
| 1928 | `private Founding founding` |  |
| 1953 | `private transient Nations nations` | The nations on this city's path, built the first time getNations() is asked and again when the founding's path or seed differs (not saved: the path and seed are, in the founding). |
| 1991 | `private transient volatile WorldMarket worldMarket` | The market the city trades in, or null: built where a world file is there, the first time the month (or a load) needs it. |
| 1994 | `private transient boolean worldMarketTried` | Whether the market has been looked for in this city, so a file that will not open is said once and not every month. |
| 1998 | `private transient boolean onLiterals` | Whether this city plays on the goods' literals whatever world file is there (playOnLiterals()). |
| 2027 | `private transient volatile PartnerTrade partnerTrade` | The city's trade by partner, built with the market; null with none. |
| 2245 | `private transient volatile WorldMoneys worldMoneys` | The world's moneys against the US$, built with the market (null where it is null) and stepped in the month; not saved itself: DataSave.worldMoneys is its state. |
| 2248 | `private transient boolean worldRiskOffStarted` | What the month's step found, for the log after the reprice: whether a risk-off began, the yen's, the franc's and the Australian dollar's moves against the US$ in it, and the lines of the world pegs that broke. |
| 2249 | `private transient double[] worldRiskOffMoves` |  |
| 2250 | `private transient List<String> worldPegBreaks` |  |
| 2259 | `private transient volatile PolicyRates policyRates` | The eight central banks' policy rates over the world's moneys (XR4), built with them and stepped in the month; not saved itself: DataSave.policyRates is its state. |
| 2266 | `private transient boolean worldQuietForTheD` | Whether the world's moneys are kept from the D$ in this city (quietTheWorldForTheD()). |
| 2431 | `private transient GoldPrice goldPrice` | Gold's price (GD2), built from the nations the first time it is asked and again when their path or seed differs; pure, so never saved. |
| 2794 | `private CityMap cityMap` | The city map, or null until it is asked for. |
| 2799 | `private static volatile Runnable testingMapRead` |  |
| 2809 | `private PendingMap pendingCityMap` | A loaded map's compressed snapshot, untouched until a map operation needs it. |
| 2812 | `private boolean mapLandDirty` | Purchases since the map was last reconciled, coalesced until a map request, save or month end. |
| 2842 | `private int mapFailures` | How many months the map failed to keep up and was dropped (each one logged): what a harness asserts is none. |
| 2866 | `private boolean mapAtSeaStale` | Whether the map's oil at sea is to be handed over again before it is next read (0.7.97): set by a draw and a load. |
| 2978 | `private int mapGeneration` | Bumped whenever the city's map is thrown away (a new city, a load): a draft from before it is another city's. |
| 2982 | `private final Game game` |  |
| 2983 | `private final int generation` |  |
| 2984 | `private final CityLand land` |  |
| 2985 | `private final java.util.Map<Resource, double[]> remaining` |  |
| 2986 | `private final BuildingVisual.Type[] types` |  |
| 2987 | `private final long[] counts` |  |
| 2989 | `private final int month` | The game's month when the draft was made: what the map's logs date the deal by (CL3). |
| 2991 | `private final Landmasses.Picture landmasses` | The landmasses as they stood (ET5): what the map is measured under; null for a city on one landmass. |
| 2993 | `private final java.util.List<CityMap.BridgeRun> bridges` | The long bridges standing when it was copied (ET6), null for none. |
| 2994 | `private final PendingMap pending` |  |
| 2995 | `private volatile CityMap map` |  |
| 3143 | `private java.util.List<BuildingsTemplate> catalogueBeforeFounding` |  |
| 3216 | `private java.util.Map<String, Boolean> autoSubsidy` | Keyed by the sector's name since the sector template - a seventh sector is a seventh key. |
| 3217 | `private java.util.Map<String, Double> subsidyPaid` |  |
| 3454 | `private boolean landPaidFromVault` | Whether the land office pays out of the vault rather than converting cash (0.7.6). |
| 3582 | `private transient LandSellers landSellers` | The sellers of this city's ground, built the first time they are asked (landSellers()); null where none sells. |
| 3583 | `private transient boolean landSellersTried` |  |
| 3586 | `private transient int landNations` | How many nations the world file names, -1 until asked (landNationCount()), 0 for no file. |
| 3589 | `private double[] landBoughtKm2, landBoughtUsd` | What the city has bought from each nation, km2 and thousands of US dollars, by the nation's number; index 0 is a purchase with no seller named. |
| 3773 | `private double proceedsUnder` | How far the order AutoBuilder is placing may take the cash under, paid from its own bond's proceeds (OA1); 0 otherwise. |
| 4023 | `private MoneyText lastLandReceipt` | What the last land purchase cost and how it was paid, in the player's words - the land office shows it under ON OFFER (under the toggle until 0.7.26), and a short vault says here that the rest was converted. |
| 4024 | `private int lastLandReceiptMonth` |  |
| 4130 | `private BusinessInvestment.OrderWatch orderWatch` | Harnesses only (0.7.54): what every order search decides is told here as well - see BusinessInvestment.OrderWatch. |
| 4182 | `private boolean monthRun` | WHETHER A MONTH HAS RUN SINCE THE CITY WAS FOUNDED OR LOADED (0.7.102). |
| 4458 | `private java.util.Map<ResearchCatalog.Field, LabQuote> labQuotes` |  |
| 5175 | `private double feesUnpaidToCity` | What the city gave back of the fees, fares and fuel duty it banked that no household could fund, at this month's settlement (HL2, REV-HL2; routeUnpaid()). |
| 5196 | `private double carriedCarOwnership` | The ownership rate the save was taken at, applied inside the rebuild. |
| 5205 | `private double carriedTransitBill` | ...and the month's transit bill as 6d struck it (0.7.49), applied inside the rebuild for the same reason: the rebuild would strike it at the fill the month ended on, not the one it was paid at. |
| 5206 | `private double carriedTransitFares` |  |
| 5217 | `private double carriedCaptiveShare` | ...and the commute as 6d struck it (0.7.49): the share of the working cells' workers with no car of their own, because the cells are not back when the road ratio is first struck (carriedCarOwnership's reason), and a j... |
| 5220 | `private double carriedFare` | The fare dial the network was told by the saved month (DataSave.appliedFare, REV-CUR1 12); NaN for a save from before it, told the policy's. |
| 5223 | `private double[] carriedFuelMonth` | ...and the drivers' fuel as 6d drew it (0.7.62): bill, imported part, litres - DataSave.householdFuel; null for a save from before it. |
| 5226 | `private double[] carriedHomeFuelSale` | ...and the homes' lamp oil and coal as 6d struck them (R0e): the sale held for the next bill, DataSave.homeFuelSale; null for a month that struck none. |
| 5229 | `private Motoring motoring` | The households' car market; runs once a month, after the ledger. |
| 5235 | `private HomeFuel homeFuel` | The homes' lamp oil and coal (R0c, the home form); both shares the year's in a city founded the 1900 way (R0e, basketHearsTheYear()), 0 in every other, and then nothing in it runs. |
| 5241 | `private HomePower homePower` | The power the households' homes draw and pay the utility for (PW8): measured when the sectors' draw is struck, struck at the month's end, billed at the next settlement. |
| 5280 | `private double[] rowFeesSettled` | Each row's fees as the last month's waterfall was handed them: the clinic's, the schools', the fares and the fuel (0.7.49). |
| 5308 | `private LuxuryCounter luxuryCounter` | The boutiques and the kitchens; each runs once a month, after the cars. |
| 5664 | `private final Exchange.Companies exchangeCompanies` | What the exchange reads of a company that is not on the register: its till, its sheet and its costs. |
| 6065 | `private double ownersWipedAbroadThisMonth` | The world's shares a resolution wiped out, at their last price: this month's valuation abroad, declared to MoneyAudit and cleared after the strike. |
| 7539 | `private long wellsWornOut` | Wells retired worn out over the run (0.7.84): a count for the playtest, not saved. |
| 7567 | `private long branchesClosed` | Branches the bank has closed over the run (0.7.11, round 2): a count for the playtest, not saved. |
| 7715 | `private int constructionShedMonth` |  |
| 7716 | `private double constructionShedPoints` |  |
| 7775 | `private java.util.Set<String> landBlockedSectors` | Sectors that wanted to build this month and had no land to build on. |
| 7787 | `private java.util.Map<String, String> landBlockedNeeds` | The ground each waiting sector asked for this month (PT1-M2): sector key to "needs 743 m², 301 m² free", the numbers its own refusal gave, kept beside landBlockedSectors and cleared with it, so the inbox's yearly noti... |
| 7808 | `private java.util.Set<String> refusedOnPrice` | The sectors whose plan this month was declined on its price (0.7.8): not one of it would carry its interest at the rate the loan would be written at, where it would have at prime and its record alone - so what refused... |
| 7828 | `private int landWarningAcknowledged` | Whether to warn that the private sector is out of room. |
| 7845 | `private double lastWriteOff` | Written off in the most recent insolvency sweep, for the credit screen. |
| 8466 | `final BusinessInvestment.Decision decision` |  |
| 8467 | `final double cash, perUnitProfit` |  |
| 8468 | `final BusinessDebtManager credit` |  |
| 8469 | `final boolean banned` |  |
| 8470 | `boolean atPrime` |  |
| 8471 | `double firstRate` |  |
| 8472 | `int deskCalls` |  |
| 8473 | `boolean unstaffed` | a count carried its interest and the planner's staffing gate refused it (REV-ASH3's third look) |
| 8647 | `private ham.citybuildersim.sectors.SpreadPlanner.MoneyGate orderGate` | What consider() tests an order on (0.7.113): the amount the interest is struck on, as sectors.SpreadPlanner's money gate is one replaceable piece - ON_ITS_WHOLE_COST, Jerus's decision A, unless a check or a probe set ... |
| 9085 | `private java.util.Set<String> refusedByLender` | The sectors whose plan this month the mortgage lender declined, and those that held for the down payment (0.7.11) - the month's, cleared with the land's, for the playtest's count by reason. |
| 9086 | `private java.util.Set<String> heldForDownPayment` |  |
| 9171 | `private transient java.util.function.Consumer<Retirement> retirementWatch` |  |
| 9175 | `private java.util.List<Salvage> salvageThisMonth` |  |
| 9176 | `private java.util.Map<String, Double> salvageBySector` |  |
| 9177 | `private double salvageUsedThisMonth` |  |
| 9235 | `private java.util.Map<String, BusinessDebtManager.Plan> projectFinancing` | The plan each sector's last building was financed on this month, for the advisor's line. |
| 9386 | `private double bankedClearedAtLoad` | Construction points the last load cleared from stacks that carried them past what they owed (0.7.17; see the load path and BuildingManager.clearBankedProgress()). |
| 9989 | `private double cityMaintenancePaid` | What the treasury paid this month to keep the city's own buildings up. |
| 9994 | `private double bankMaintenanceDue` | The bank's repair bill for its branches this month, charged with its running costs. |
| 10201 | `public final long quantity` |  |
| 10202 | `public final double sticker` |  |
| 10203 | `public final double materialsNeeded` |  |
| 10205 | `public final double materialsInStock` | What the city's own yard covers, free. |
| 10207 | `public final double materialsFromPlant` | What the materials plant sells the order, at the market price. |
| 10208 | `public final double plantPrice` |  |
| 10209 | `public final double plantCost` |  |
| 10210 | `public final double materialsImported` |  |
| 10211 | `public final double materialsPrice` |  |
| 10212 | `public final double importCost` |  |
| 10218 | `public final double salesTax` | The sales tax in the price (0.7.19): what the builders remit on it, less what they claim back on the plant's material - passed on, as a shop's shelf price passes it on. |
| 10225 | `public final double allowance` | What the price allows for the material beyond the yard (0.7.19): the plant's and the world's at today's prices, net of the credit on the plant's and with the builders' tax on it - the part of the total an escalation c... |
| 10226 | `public final double total` |  |
| 10227 | `public final double landNeeded` |  |
| 10228 | `public final double landFree` |  |
| 10234 | `public final double months` | Months to finish at this month's shares of the site output, the planners' own reading (quoteMonths()), or NaN when the builders have no site output. |
| 10246 | `public final double bitumenNeeded, bitumenFromRefiners, bitumenImported, bitumenLocalCost, bitumenImportCos...` | The bitumen the order's paving takes (0.7.83, batch O6; spec-oil 2.5), in tonnes - none for anything but a paved road, a highway and a paving (Game.bitumenFor()) - what of it the refiners' tanks would sell and what th... |
| 10256 | `public final double prepSqFt, prepPoints, prepCost` | The foothill the order has to prepare (ET2; SitePreparation, LandManager.foothillToPrepareSqFt()), square feet; the construction points that is, owed by the order's site before its first building finishes; and its mon... |
| 10267 | `public final double worksSqFt, worksPoints, worksCost` | The cuts, viaducts and tunnels a highway or a railway order needs (ET4; RunWorks, spec-earth2-terrain 4.3): the run's land the works are priced on, square feet; the construction points they are, owed by the order's si... |
| 10268 | `public final double[] worksMix` |  |
| 10277 | `public final double bridgeLengthM, bridgePoints, bridgeCost` | The span of a long bridge order (ET6; BridgeWorks, spec-earth2-terrain 6.4): the crossing's length, metres; the construction points its deck is, owed by the order's site before its first bridge finishes, as a pad's an... |
| 10286 | `public final double deepWaterDepthM, deepWaterPoints, deepWaterCost` | The deep-water works of a floating platform or its well (DW1; Game.deepWater()): the depth of the sea the order's first unit stands in, metres (every unit of the order is priced at it); the construction points of the ... |
| 10398 | `private Fitout fitout` | The equipment the order's buildings come with (R1e, Fitout.of()): chosen at the quote, priced in its sticker and its wait, and frozen on site when the order is accepted (BuildingManager.addStack()). |
| 10412 | `public double abroadPoints, abroadShare, abroadPricePerPoint` | The order's work past the threshold (REV-FC2; BuildingManager.abroadOfOrder(), Game.abroadWork()): its points, its buildings' and the same share of its other parts', the foreign crews' share on them and what the stick... |
| 10496 | `private boolean contractsToInfer` | Set by the load path when a save carries no payers, and read once the land price is back. |
| 10512 | `private final BuildingManager.BuildersWages buildersWages` | What the builders' crews cost a point, today and at founding. |
| 10764 | `private int preparationOrders` | The foothill preparation billed over this game's life (ET2, SlopeCheck 9 and LongPlaytest's summary): the orders that carried one, the points they owed, and their money before the builders' tax (BuildQuote.prepCost). |
| 10765 | `private double preparationPointsBilled, preparationMoneyBilled` |  |
| 10820 | `private int runWorksOrders` | The cuts, viaducts and tunnels billed over this game's life (ET4, RunWorksCheck 10 and LongPlaytest's summary): the highway and railway orders that carried works, the points they owed, and their money before the build... |
| 10821 | `private double runWorksPointsBilled, runWorksMoneyBilled` |  |
| 10882 | `private double bitumenTonnes, bitumenCost, bitumenImported` | The bitumen drawn for roads since this game was founded or loaded, in tonnes, what it cost the builders and the part bought abroad (0.7.83): running totals for the checks and the playtest, never reset and not saved - ... |
| 11129 | `private double siteDrawBillable` | What the month's site draw cost the builders, as they bill it on (billableMaterial()): what the owners' escalation is struck against. |
| 11392 | `private String lastHandRefusal` | Why a demolition or a buy-out was not made, or null when it was. |
| 11881 | `private ConstructionControl.Events controlThisMonth` | This month's events, kept for the screens and the inbox: what the advance left, settled. |
| 11883 | `private double overtimePaidThisMonth` | What the treasury paid the builders this month for overtime, with their tax in it. |
| 11885 | `private double demolitionSalvageThisMonth` | What a finished demolition's material fetched this month, from the builders. |
| 12529 | `private double freshRights` | Units a month of fresh water the city may treat past what its lakes and river yield: an older city's (0.7.59). |
| 12537 | `private WaterSettled waterSettled` | The city's water as its last month settled it (SW2): what its crews' order reads, and nothing but a month's settlement moves. |
| 12657 | `private BridgeSurvey.Ground bridgeGroundForTest` |  |
| 12664 | `private java.util.HashMap<Integer, BridgeSurvey.Result> bridgeKept` | The surveys kept, one per far landmass, all under the one key below: the landmasses' version, the land's stamp, the CityLand and the harness's ground, which stamp everything a survey reads (BridgeGround). |
| 12665 | `private int bridgeKeptVersion` |  |
| 12666 | `private long bridgeKeptStamp` |  |
| 12667 | `private CityLand bridgeKeptLand` |  |
| 12668 | `private BridgeSurvey.Ground bridgeKeptTest` |  |
| 12670 | `private BridgeGround.Seeds bridgeKeptSeeds` | The seed tiles the surveys under the key read (BridgeGround.Seeds: one pass over the owned tiles for every landmass); null until the key is first read. |
| 13079 | `private final Investor government` | The city itself, as a payer. |
| 13725 | `java.util.function.BiConsumer<Auction.Bidders, Auction.Result> auctionProbeForTest` | A harness's look at every auction the city runs, a sale or only a quote, with the bidders it ran on (IssueCapCheck, ASH4-A). |
| 13950 | `private String saleHow` | How the sale being booked reads on the piece it makes or joins (Debt.getSales(), CD6): "auction", or "the rollover" while the treasury's rollover sells what falls due (issueForRollover()). |
| 14965 | `private Rollover rollover` |  |
| 14968 | `private java.util.List<MoneyText> rolloverShortNotes` | What the month's rollover sold short and did not raise (CD2), in words, for the inbox; the record of a month that has finished, not saved. |
| 14978 | `private java.util.List<MoneyText> rolloverTailNotes` | What the month's rollover paid a tail past the default cap for (D29, Filled or capped higher), in words, for the inbox; not saved. |
| 14992 | `private java.util.List<TimeSkipReport.AutoSale> autoSalesThisMonth` | Every automatic sale this month - the rollover's issues and automatic building's bonds - for the time skip's report (CD2, slice 6): a record of a month that has finished, cleared at the top of the next, not saved. |
| 17377 | `private BusinessInvestment businessInvestment` | Needed by the JavaFX sector screens. |
| 17378 | `private LandManager landManager` |  |
| 17382 | `private boolean loadingSave` | True while loadGameSave() runs initialize(), which then founds no land: the save brings its own (0.7.57). |
| 17385 | `private DemolitionLog demolitionLog` | What businesses have scrapped, so the panel can say what went and when. |
| 17386 | `private BuildLog buildLog` |  |
| 17413 | `private PopulationCohorts cohorts` |  |
| 17414 | `private FamilyModel families` |  |
| 17422 | `private Migration migration` |  |
| 17428 | `private LabourMarket labourMarket` | What labour costs. |
| 17434 | `private WantedPosts wantedPosts` | The posts the staffing gate refused for want of workers that the wage is priced on as if they were offered (LD1): see WantedPosts, and noteStaffingHold(), settleWantedPosts() and repriceLabour() below. |
| 17440 | `private Education education` | The schools. |
| 17449 | `private Health health` | How much of the workforce is off sick. |
| 17457 | `private Healthcare healthcare` | The health SERVICE - its payroll, its fees, and its cemeteries. |
| 18139 | `private Offending offending` | Who is at risk of offending, and the thefts; runs in the crime step of the month. |
| 18289 | `private TimeSkipReport skipReport` | What happened during the last fast-forward. |
| 18296 | `private HouseholdAccounts households` | The residents' own books. |
| 18305 | `private HouseholdBalance householdBalance` | What the households have saved and what they owe. |
| 18315 | `private Unemployment unemployment` | THE PEOPLE OUTSIDE THE FAMILIES (2026-09-11). |
| 18319 | `private Sickness sickness` | Who has been sick how long, and who it kills. |
| 18323 | `private CausesOfDeath causesOfDeath` | What people die of: the causes of 1900 and how history takes them away (R0b). |
| 18327 | `private KidneyPool kidneyPool` | The people living with kidney failure, whom dialysis serves (MED5). |
| 18349 | `private Crime crime` | Crime, the police and the prisons (2026-09-11). |
| 18353 | `private double lastOrphanDeaths, lastUnhousedDeaths` | Last month's dead who were orphans, and who had no home. |
| 18466 | `private java.util.Map<String, Double> housingIncomes` | Each working cell's housing income as the month's clearing struck it, by its key (HF1, OutsideCheck): a quote's, not saved. |
| 18554 | `private double studentLoansLent, studentLoansRepaid, studentLoansWrittenOff` | Student loans the treasury lent and was repaid this month, and wrote off with graduates who left. |
| 18560 | `private double studentLoanInterest` | Interest the graduates paid the treasury on their loans this month (2026-09-21): revenue, beside the principal above. |
| 18638 | `private ForeignAccounts foreign` | The city's account with the rest of the world. |
| 18648 | `private CapitalFlows hotMoney` | Hot money, and the run on it. |
| 18654 | `private OutwardInvestment outward` | The city's own savings abroad, the mirror of the crowd above. |
| 18661 | `private Equity equity` | Who owns the city's companies. |
| 18665 | `private Exchange exchange` | Where the shares change hands, with the bank as the dealer. |
| 18673 | `private BondMarket bondMarket` | The businesses' bonds and the order book each trades on (0.7.12): who issued what, who holds it, and the rule each participant trades by. |
| 18674 | `private EstateCustody estateCustody` |  |
| 18685 | `private TreasuryFund fund` | The city's fund (0.7.14): its cash, its dial and its rescue setting, the bank's preferred offer, its rescues and the player's orders. |
| 18695 | `private VaultFloor vaultFloor` |  |
| 18739 | `private final BondMarket.Readings bondReadings` | What the bond market reads of the city, read live. |
| 18761 | `private PriceIndex priceIndex` | What a month costs a household, against founding. |
| 18779 | `private Expectations expectations` |  |
| 18942 | `private Consumption consumption` |  |
| 18943 | `private boolean consumptionLoaded` |  |
| 18973 | `private CityBasket cityBasket` | The basket per head, struck from the household statements each time the shops ask. |
| 18991 | `private WorldEconomy world` | The rest of the world, which has its own inflation. |
| 19000 | `private double[] rateHistory` | The rate a year ago, for spotting a run. |
| 19001 | `private int rateHistoryFilled` |  |
| 19120 | `private Bank bank` | The city's commercial bank - every loan in it, and every default. |
| 19136 | `private CentralBank centralBank` | The central bank - the balance sheet money is made on (0.7.0). |
| 19220 | `private double cityCapitalSpending` | What the CITY spent on buildings this month - its own capital budget. |
| 19233 | `private double monthlyMaterialImports` | Construction materials bought in from outside this month, in units. |
| 19247 | `private double monthlyMaterialImportBill` | The same imports in MONEY, at the price each was charged at. |
| 19265 | `private double carriedRentWeight` | What a save carried about next month's shopping and rent. |
| 19268 | `private double carriedOccupiedHomes` | Doors let, as the save recorded them. |
| 19270 | `private double carriedStudioWeight` | ...and the studio half of it. |
| 19272 | `private double carriedFamilyWeight` | The exact family half already saved in Real Estate's sector extras. |
| 19273 | `private double carriedRetailCapacity` |  |
| 19274 | `private double carriedRetailWant` |  |
| 19277 | `private double cityInterestPaid` | Interest the city paid this month, accumulated by InterestExpense(). |
| 19278 | `private java.util.Map<String, MoneyText> lastInvestment` |  |
| 19281 | `private java.util.Map<String, Double> sectorInvested` | What each sector spent on buildings this month, less what it sold back. |
| 19361 | `private double lastAdultMortality` | This month's adult death rate with the clinics applied. |
| 19497 | `private int monthsSinceAutosave` |  |
| 19595 | `private java.util.concurrent.ConcurrentLinkedQueue<Written> savesWritten` | Results the writer's thread has finished, waiting for the FX thread to take them: see reportSaves(). |
| 19600 | `private java.util.function.LongSupplier saveClock` | The clock the floor is measured on (nanoseconds); checks give a city their own. |
| 19604 | `private long lastAutosaveAt` | When the last autosave was asked for, on saveClock; meaningless until autosavedYet. |
| 19607 | `private boolean autosavedYet` |  |
| 19694 | `private final java.util.concurrent.atomic.AtomicInteger playerSavesInWriter` | The player's Saves handed to the writer and not yet reported back by it. |
| 20249 | `private String recordingId` | The recording's id, which names its folder under recordings/; null in a city that never recorded. |
| 20251 | `private boolean recording` | Whether "Record this city" is on. |
| 20253 | `private volatile boolean recordedSinceLoad` | False from a load or from switching on until the first month is written: that write drops the months past it (the rewind) and takes the history with it. |
| 20254 | `private volatile boolean recordingStartQueued` |  |
| 20257 | `private boolean replayCopy` | True for the throwaway copy a replay shows (markReplayCopy): it never records and never writes the player's folder. |
| 20260 | `private boolean skipping` | True while simulateMonths() runs its months: the recorder then waits for the writer rather than skipping a month. |
| 20262 | `private long recordingStartedAt` | When the recording was started, in epoch milliseconds (its meta); 0 in a city loaded from a save, whose meta is on disk already. |
| 20265 | `private final java.util.Set<Path> recordingsWaiting` | The files the recorder has handed the writer that are not yet written, by target: a task replaced while it waited is counted once, and its replacement removes it. |
| 20267 | `private final Object recordingRoom` |  |
| 20269 | `private int monthsNotRecorded` | Months the clock did not record because the writer was behind, since the city was built or loaded. |
| 20271 | `private boolean inUnrecordedRun` | True while the clock is in a run of unrecorded months: the first of a run prints one line. |
| 20274 | `private volatile long lastRecordNanos` | What the last recorded month cost the FX thread: the fill, the snapshot and the hand-over, in nanoseconds. |
| 20287 | `private int recordingTimeline` | The recording's timeline: a load or switching on starts the next (TR2's review: a task of the one before cannot end this one). |
| 20291 | `private final java.util.Set<Integer> brokenTimelines` | The timelines whose first write could not clear the old months: added on the writer's thread (Recording.monthTask), read by every recording task as it writes (submitRecording) and by recordForReplay(), which then ends... |
| 20302 | `private int recordedFromAutosave` |  |
| 20493 | `private final Game owner` |  |
| 20494 | `private final CityMap map` |  |
| 20544 | `private String skipFailure` | Why the last fast-forward stopped early, or null. |
| 20547 | `private boolean ranThrough` | The skip's completion guard (UP6b), shared by every autosave; only a new or loaded city restores it after failure. |
| 20563 | `private GameFiles.Result lastSaveResult` | What the last write attempt did. |
| 20699 | `private double foreignDebtRaisedThisMonth` |  |
| 20700 | `private double foreignPrincipalRepaidThisMonth` |  |
| 20701 | `private double foreignInterestPaidThisMonth` |  |
| 20789 | `private double cityDebtRaisedThisMonth` | WHAT THE CITY HAS SOLD ITS BANK AND THE BANK HAS NOT YET PAID FOR. |
| 20809 | `private double cityDiscountThisMonth` | Face value less cash paid, on everything the city issued this month. |
| 20810 | `private double cityPrincipalRepaidThisMonth` |  |
| 20824 | `private double cityDebtRaisedForBank` | What the treasury raised, as it stood when the month began. |
| 20825 | `private double cityDiscountForBank` |  |
| 20828 | `private double legacyDiscountDue` | A 0.7.0 save's discount on paper saved between its issue and its settle, booked whole at the settle as that save's bank would have. |
| 20845 | `private double cityPaperSettled` | What the bank handed the treasury for its paper at this month's settle. |
| 20851 | `private double bankPrincipalRepaidThisMonth` |  |
| 20889 | `private double couponsToHouseholds, principalToHouseholds, householdsBoughtPaper` | Coupons and principal paid to the households on their paper, and what they paid for it at issue - this month's, for MoneyAudit. |
| 20898 | `private double couponsToFirms, principalToFirms, firmsBoughtPaper` | ...and the businesses' (CD2, slice 4): the same three figures, for the playtest and the harness. |
| 20908 | `private double couponsToWorld, principalToWorld, worldBoughtPaper, paperBoughtFromWorld` | ...and the world's (CD2, slice 5), which are declared: its coupon (an income debit) and its principal (a financial outflow) leave the pools for abroad, what it paid at the settle (worldBoughtPaper) is a financial infl... |
| 21123 | `java.util.function.Consumer<Boolean> settleProbeForTest` | A harness's look at the households either side of their share of the settle (HoldersCheck): false before, true after. |
| 21126 | `boolean restrikeOffForTest` | HoldersCheck's twin (BK1): true books no re-strike, as main did, so the harness can hold the two cities' figures side by side. |
| 21580 | `private boolean treasuryAhead` | True from the end of a month's press until settleTreasury() in the next has settled its interest and repayment with the central bank (pressRoom()): a month's phase, not saved, since a save is between months. |
| 21583 | `private double pressRoomMet` | The room the last press met (pressRoom() at openMarketOperation()), for the checks: CentralBankCheck holds every played month's quote under it. |
| 21589 | `private HoldingsPlan pressPlanMet` | The plan the last press executed, for the checks: CentralBankCheck holds a quote's words to the face and price booked. |
| 21887 | `private double centralBankTender` | What the central bank rolls of its own this month: struck at the press (rollMaturities()), taken in the window (rollCentralBankAtIssue()). |
| 21890 | `private double centralBankRanOff` | ...and what of its own falling due runs off past its dial instead (CBK2), struck at the same press and read once by the holdings step, which counts it against a pace the player set. |
| 21893 | `private java.util.List<ParAlone> centralBankAlone` | ...and, with none of the city's term paper sold to add it on to, its par alone, quoted at the press: one issue per paper. |
| 22126 | `private double buybackToHouseholdsUnsettled, buybackAbroadUnsettled` | What a buyback between two presses paid the households and the world (the holders of a dollar bond among them), carried in the treasury's pool until the next month declares it leaving (MoneyAudit.pools()) - the shape ... |
| 22128 | `private double buybackToHouseholds, buybackAbroad` | ...and declared this month. |
| 22184 | `private double treasuryOpening` |  |
| 22185 | `private double treasuryClosing` |  |
| 22186 | `private double treasuryRaised` |  |
| 22187 | `private double treasuryRepaid` |  |
| 22188 | `private double treasurySurplus` |  |
| 22189 | `private boolean treasuryRecorded` |  |
| 22208 | `private double treasuryRaisedSoFar` | What the treasury has raised by issuing paper since the last strike, in local money - the bridge's own counter, press to press. |
| 22220 | `private double retiredGainSoFar` | The gain (below nothing, a loss) on paper the treasury has retired since the last strike, in local money - the carrying value less the price paid, counted as each buyback happens (repurchaseDebt()), press to press lik... |
| 22231 | `private double treasuryNotCash` | The part of the month's budget balance that is not cash (CD3): the discount amortised, which the budget charges and the treasury never pays, less the gain on paper retired, which the budget books and the treasury neve... |
| 22234 | `private TreasuryJournal treasuryJournal` | The named non-budget movements, this month and last. |
| 22510 | `private double[] loadedGovernmentMonth` | The government's month as the save carried it, waiting for the rebuild. |
| 22513 | `private MoneyAudit.Result lastMoneyAudit` | Last month's money-conservation residual. |
| 22516 | `private MoneyAudit.Households lastHouseholdsAudit` | Last month's households' identity, struck beside the pools' (HL1, 2026-11-11). |
| 22529 | `private double handOnPublicPay` | WHAT THE PAYERS PAID, HANDED ON AS PAID (HL2, item 4, 2026-12-10). |
| 22532 | `private double[] handOnWageTaxPerTier` | The levy by pay tier, kept in case there is no live levy to apportion it by. |
| 22559 | `private double postAuditDrift` | How much moved after the audit struck, which must be nothing. |
| 22560 | `private String postAuditDriftPool` |  |
| 22561 | `private double postAuditDriftWorst` |  |
| 22627 | `private java.util.Map<String, Double> arrears` | What the treasury owes and has not paid, by line and by whom it is owed - "LINE" or "LINE:sector" - in thousands. |
| 22630 | `private double arrearsRefusedThisMonth, arrearsPaidThisMonth` | This month's arrears: refused and booked, and paid down. |
| 22633 | `private double arrearsRefusedLifetime, arrearsPaidLifetime` | Refused and paid down since founding, for the playtest's record. |
| 22641 | `private java.util.Map<String, Double> arrearsPaidTo` | This month's arrears paid down, by the sector whose till they reached (0.7.55): what its statement's arrears line reads (SectorBooks, arrearsPaid), struck at the settle and read when the month is recorded, both inside... |
| 23351 | `private long pendingWorkforce` | Set by loadGame() from the save, consumed by the next rebuildSimulationState(). |
| 25688 | `private double warrantsCutAtLoad` | The warrant shares the last load cancelled (Bank.repairWarrants()): 0 for a city saved under Bank.WARRANT_MAX_SHARE. |
| 25694 | `private double[] transferCutAtLoad` | The fund's pending transfer the last load reduced to the line (TreasuryFund.capPendingTransfer()): {due, due', toRaise, toRaise', most, base, paid}, or null. |
| 25734 | `private boolean bankAllowanceToOpen` | True between reading a save from before 0.7.8 and the end of its load: its bank's allowance is set up there. |
| 25885 | `private Denomination denomination` |  |
| 25920 | `private int moneyEpoch` | Raised by every reform: a figure drawn in an earlier epoch is in a money that has gone. |
| 25982 | `private int toldOfEpoch` | The reform the inbox last told of: one line for each reform, however many presses it refuses, early or late (REV-CUR1 delta 7, 10). |
| 25985 | `private long refusals` | Every refusal or reset under a reform, told or not: what a harness reads to see one path refused when the line already stands. |
| 26084 | `private long gatesPassed` | How many money-moving calls have passed the gate: the window's watch reads it round each input. |
| 26090 | `private long gatesRefused` | How many the gate has refused, a reform having moved the money since their gesture: MoneyReformCheck reads it, call by call. |
| 26523 | `private boolean forcedReform` |  |
| 26526 | `private boolean moneysReforming` | The automatic reform is under way: it raised the money's epoch itself, so reformCurrency() does not raise it twice. |
| 26533 | `private MoneyReform moneyReform` | The automatic reform's switch and every foreign money's unit (MoneyReform). |
| 26591 | `private int cityZerosForTest` |  |
| 26592 | `private java.util.Map<String, Double> levelsForTest` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 21 | 26574 | **type** `public class Game` |  |
| 76 | 1 | `public DecisionLog getDecisions()` | The player's decisions, oldest first (0.7.23): what the chart's flags are drawn from. |
| 87 | 1 | `public AutoBuilder getAutoBuilder()` | Automatic building (0.7.73): its settings, its log and its last pass. |
| 99 | 1 | `public StrategicReserve getReserve()` | The city's strategic reserve (0.7.85). |
| 111 | 1 | `public OldMetal getOldMetal()` | The city's old steel (0.7.123). |
| 122 | 1 | `public Ports getPorts()` | The city's ports (0.7.86). |
| 132 | 4 | `public BoatSchedule boats(java.util.List<BoatSchedule.Berth> quays)` | The month's ships (0.7.86, batch O9; BoatSchedule): the calls the ports' month billed makes, on these quays, with the lanes run away from the founding site. |
| 220 | 3 | `public Game()` |  |
| 232 | 3 | `public Game(GameFiles gameFiles)` | Lets a test point the game at a temporary folder. |
| 241 | 5 | `public Game(GameFiles gameFiles, Founding founding)` | ...founded as the player chose (0.7.10): a name, its money, a treasury, a vault and a world. |
| 248 | 5 | `private static Founding foundable(Founding founding)` | The founding, if it can found a city; otherwise why not, as an exception - the screen never offers one that cannot. |
| 262 | 3 | `static long marketSeedFor(long worldSeed)` | The seed of the D$'s market swing for a world seed (XR1; ForeignAccounts, THE FLOAT): a splitmix64 of the world seed XOR a salt. |

### A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) (lines 266-1319)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 11 | `private static List<java.lang.reflect.Field> theCitysFields()` |  |
| 301 | 3 | `private Game(List<java.lang.reflect.Field> citys)` | The fields' initialisers and nothing else: what forgetTheCity() puts this game's fields back to. |
| 306 | 13 | `private void forgetTheCity()` | Puts every field that is the city's back as a new Game has it. |
| 352 | 418 | `private void buildWorld(Founding founding)` | Builds the entire simulation from nothing. |
| 771 | 15 | `public void run()` |  |
| 787 | 44 | `private void initialize()` |  |
| 834 | 4 | `static { ... }` |  |
| 842 | 3 | `public void newGame()` | A new city on the defaults, as "Found with defaults" founded one until 0.7.21; the harnesses' new game since. |
| 851 | 51 | `public void newGame(Founding choices)` | A new city, founded as the player chose on the founding screen (0.7.10). |
| 932 | 29 | `private void foundingBank()` | The city opens with a bank already standing. |
| 1018 | 11 | `private void foundingYard()` | The city opens with the builders' yard already standing (PT1-M4). |
| 1030 | 8 | `public void resumeGame()` |  |
| 1038 | 12 | `public void loadGameSave(int slot)` |  |
| 1052 | 69 | `private void restorePrepared(int slot, SaveConversions.Prepared prepared, BuildingsTemplate[] validationCatalogue)` | The complete restore, shared with the isolated validation before the active city is changed. |
| 1130 | 6 | `public GameFiles.Result saveGame(int slot, String slotName)` | Returns what actually happened rather than announcing success regardless. |
| 1138 | 4 | `public GameFiles.Result saveGame(int slot)` | Saves to a slot, keeping whatever name that slot already carried. |
| 1153 | 1 | `public boolean isRunning()` | True once a city exists to go back to. |
| 1155 | 6 | `public void toggleQuit()` |  |
| 1167 | 3 | `public void saveForQuit()` | The quit's autosave (UP1): asked for, and on disk when this returns - System.exit does not wait for the writer's thread, so quitting waits for it here. |
| 1176 | 3 | `public void saveForClose()` | The window's close autosave (UP6; Jerus, 2026-10-23, on UP1's star 1: "Yes, autosave on close"): Quit's, under its own name, and on disk when this returns unless a broken skip has suspended autosaves. |
| 1181 | 4 | `private void saveForExit(String reason)` | Both exits keep the skip's return point when its last month stopped part-way (UP6b). |
| 1193 | 1 | `public String getLoadFailure()` |  |
| 1195 | 7 | `public void toggleGraphs()` |  |
| 1202 | 5 | `public void toggleReports()` |  |
| 1208 | 3 | `public void toggleNextMonth()` |  |
| 1216 | 12 | `private void ourMonth()` | A month, whatever it keeps in words written in this city's money and not in the one the window shows (Currency.using(), UX8). |
| 1230 | 1 | `SimulationEngine getSimulationEngineForTest()` | The month's spine, for CalendarCheck: it must not move the calendar itself - the press does. |
| 1232 | 3 | `public int getMonth()` |  |
| 1242 | 4 | `void moneyHearsTheMonth()` | Canada's gold years (R0f; OP1 call 2: history's regime, not a lever) at founding, both halves of the month, and after the saved books return: a city founded the 1900 way hears its month, so the dollar goes on gold at ... |
| 1253 | 14 | `private void policyHearsTheMonth()` | Tells the dollar its gold years (moneyHearsTheMonth()), the households what a pensioner is paid, and the sectors the 1900 forms their unfitted buildings leave (R1; EquipmentForms): the one place the three callers (fou... |
| 1273 | 3 | `private void bankHearsTheRule()` | Tells the bank which capital rule stands (R6f, L8; Bank, BASEL III IS A DATE): the conservation buffer from the month L8 is known, the minimum alone before it; today's rule in a city founded the default way, which kno... |
| 1283 | 1 | `public double getLicenceFee(int templateId)` |  |
| 1285 | 1 | `java.util.Map<Integer, Double> licenceFeesForSave()` |  |
| 1288 | 7 | `void restoreLicenceFees(java.util.Map<Integer, Double> saved)` | Publish a complete capture or restore its saved memo; it is a cost reading, never a second payment. |
| 1300 | 1 | `public double getPublicIpPending()` | The licence the city's own works accrued this month, to be paid at the next strike (R2c-P). |
| 1303 | 1 | `public double getPublicIpPaid()` | The licence the city's own works were paid out of the treasury at the last strike (R2c-P). |
| 1306 | 4 | `public void restorePublicLicences(double pending, double paid)` | Restores the public works' licence bill from a save (R2c-P): a figure that is not finite and not below 0 reads 0, as an old save's does. |
| 1312 | 1 | `public Recipes getRecipes()` | The recipes' driver, for the harnesses and the screens that read which way each template runs (R1c). |
| 1318 | 1 | `public EquipmentForms getEquipmentForms()` | The 1900 forms' driver, for the harnesses that read which shares the counts hold (R1). |

### THE CITY FOUNDED THE 1900 WAY, AND WHAT A NEW BUILDING COMES WITH (R1b, 2026-11-05; docs/studies/research-design.md 2... (lines 1320-1346)

| line | len | member | says |
|---:|---:|---|---|
| 1328 | 1 | `public boolean foundedUnfitted()` | Whether the city was founded the 1900 way, its buildings' equipment unfitted (R1b; Founding.isUnfitted()): the founding screen's "1900" chip and the playtest's flag since R1d. |
| 1337 | 9 | `void unfitTheFounding()` | Every building standing without every piece of equipment its template carries, and the forms set from it, so that the first month opens on them (R1b): on every stack, each piece's unfitted count is the stack. |

### THE FOUNDERS' GOLD (FB14, 2026-11-20; GD3-F, spec-gold-money 4.3) (lines 1347-1458)

| line | len | member | says |
|---:|---:|---|---|
| 1362 | 27 | `void foundOnGold()` |  |
| 1398 | 4 | `private void layTheLadder(boolean atFounding)` | The wage ladder a city founded the 1900 way is paid on (R0d; research-1900 5.2): 1901's, the census's, about a quarter of today's real wage, on the labour market (its ratios, the minimum wage's bounds), the population... |
| 1408 | 15 | `void layTheLadder(WageLadder ladder, boolean atFounding)` | The same, on a ladder named rather than the founding's: package-private so that a harness whose premise is not the wages can found its 1900 city on today's ladder (PrizeCheck's lab villages, R0d ★7: an investors' orde... |
| 1438 | 20 | `void fitWhatFinished(java.util.List<BuildingManager.Completion> finished)` | What a new building comes with (R1b; research-design 2.2 step 6): since R1e, what its order froze. |

### THE FITTING ORDERED, PAID, BOUGHT AND WORKED (R1b, 2026-11-05; docs/studies/research-design.md 2.2 step 5) (lines 1459-1484)

| line | len | member | says |
|---:|---:|---|---|
| 1473 | 1 | `public Fittings getFittings()` | The fittings on site, for the order's rule, the screens and the harnesses (R1b). |
| 1483 | 1 | `public Research getResearch()` | The city's research, for the planners' and the screens' reading of what is known, and for the harnesses (R3). |

### THE CITY'S RESEARCH IN THE MONTH (R3, 2026-11-06; docs/studies/research-design.md 5.1, 5.2) (lines 1485-1855)

| line | len | member | says |
|---:|---:|---|---|
| 1502 | 20 | `java.util.EnumMap<ResearchCatalog.Field, Double> researchStaff(double[] fill)` | The university-band staff of the standing schools by field (R3): each school's UNIV_* jobs times the stack's standing quantity, split over the fields as Research.staffByField() says. |
| 1527 | 7 | `java.util.EnumMap<ResearchCatalog.Field, Double> foundingFaculty()` | The founding faculty by field (EDU2; FoundingSchools): split as a University's staff are, and whole whatever the fill, for nobody is on the payroll for it. |
| 1536 | 8 | `private void strikeResearchPosts()` | The posts the month's grants buy are struck at the top of the month (nextMonth()), after the demolitions ordered close (closeDemolished(): a school pulled down gives no room), at the wages the labour market has now. |
| 1548 | 1 | `public double[] getResearchFill()` |  |
| 1558 | 1 | `public double getPrizePaid()` | The prize the treasury paid the Research Labs this month, which Business Services' till received in full (R4). |
| 1561 | 4 | `public BuildingsTemplate labTemplate(ResearchCatalog.Field f)` | The Research Lab template of a field (R4): the building whose getResearches() is the field, or null for a catalogue without one. |
| 1567 | 5 | `public long labsStanding(ResearchCatalog.Field f)` | The Research Labs of a field standing: the quantity of every stack whose template researches it, several stacks adding up (R4). |
| 1574 | 5 | `public long labsOnSite(ResearchCatalog.Field f)` | The Research Labs of a field on site, not yet standing (R4). |
| 1581 | 5 | `private void addResearchPosts(long[] jobs)` | Adds the jobs the month's research posts are to `jobs`, by JobType ordinal: a city with none held adds nothing (getJobs(), refreshJobs() and the load path's rebuild all count the posts through here). |
| 1593 | 15 | `private void settleResearchBill(double[] fill)` | What the posts cost this month, struck beside the schools' bill at the same wages and fill (R3; advanceDemographics()): the pay of the filled posts, and the laboratories' other costs on top of it (Research.bill() less... |
| 1615 | 19 | `private void workTheResearch(double[] fill)` | The research's month (R3), after the schools' (their staff are the faculty): the researchers the faculty and the filled posts give each field work the open problems in a city founded the 1900 way, and have nothing to ... |
| 1640 | 4 | `private void hearTheFinds()` | What the month's finds change at once (R6f review, REV-R6f P1 and P2): a row found this month is known all of it (Research.known()), so the bank hears its capital rule again and the sickness its medicine, at the cover... |
| 1650 | 3 | `public boolean knows(BuildingsTemplate t)` | Whether a building is known in this city this month (R3): history's month for its "since", or the month the city found its code. |
| 1655 | 3 | `public MedicalRows medicalRows()` | The medical rows this city knows (R2f): its research in a city founded the 1900 way, MedicalRows.TODAY in any other. |
| 1660 | 10 | `private double fittingSupplierRate(Good good)` | The suppliers' sales tax credited on a local draw, weighted exactly as Markets.draw() divides their stock (R1d). |
| 1672 | 8 | `public double quoteFitting(Equipment piece)` | A fitting's exact goods and work quote, including builders' sales tax and their suppliers' input credits (R1d). |
| 1693 | 4 | `public String fit(Investor payer, BuildingsStacks stack, Equipment piece)` | Orders the fitting of ONE building of `stack` with `piece`, for `payer` (R1b): refuses with the reason in words and nothing drawn or paid, or returns null once it is ordered. |
| 1698 | 58 | `private MoneyText fitWithReason(Investor payer, BuildingsStacks stack, Equipment piece)` |  |
| 1762 | 4 | `public String fitForCity(BuildingsTemplate t, String pieceId)` | The player's Fit (R1b): the city pays for ONE building of the template to be fitted with the piece, whatever its verdict says (it is the player's money), through fit(); more than one may be on site at a time. |
| 1768 | 10 | `public MoneyText fitForCityWords(BuildingsTemplate t, String pieceId)` | Orders the same fitting and returns any refusal with its monetary amounts intact. |
| 1780 | 3 | `private int buildingOutputAfterRepairs()` | What the builders have left of the month after the repairs, before the fittings (R1b): getBuildingOutput() as it was. |
| 1785 | 3 | `private int fittingPoints(int afterRepairs)` | The points of the builders' month the fittings on site take: what they owe, rounded up to a whole point, never more than `afterRepairs`. |
| 1800 | 15 | `public int workTheFittings()` | THE FITTINGS WORKED, and the sites' output struck (R1b; SimulationEngine.simulateMonth(), where it stands in place of getBuildingOutput()): the builders' crews work the fittings on site after the repairs and before th... |
| 1821 | 11 | `private void considerFitting(BusinessInvestment.Decision decision, Investor payer, String slot)` | What a fitting makes of a sector's month in the round (R1b): the choice between its next building and its best fitting is EquipmentFit.choose(); a decision with a piece is sent here from consider(). |
| 1837 | 4 | `public boolean setMinimumWage(double value)` | The player's hand on the minimum-wage dial, the Policy screen's way in: open from the founding (OP1; R0 refused it until 1918). |
| 1843 | 4 | `public boolean setFloorTie(LabourMarket.FloorTie tie, double share)` | What the floor is tied to (WG1), open with the dial. |
| 1849 | 4 | `public boolean setMinimumWageAdjustment(double share)` | The player's nudge on the floor, open with the dial. |
| 1853 | 3 | `public double getCash()` |  |

### THE FOUNDING RESERVE (2026-09-21) (lines 1856-1912)

### THE FOUNDING RECORD (0.7.10) (lines 1913-1954)

| line | len | member | says |
|---:|---:|---|---|
| 1931 | 3 | `public Founding getFounding()` | How this city was founded. |
| 1936 | 15 | `public synchronized Nations getNations()` | The nations beyond the city on this founding's path and seed, from the game's world file; null where the file is not here. |

### THE WORLD MARKET (WN3, 2026-10-28; docs/studies/spec-nations.md 4, 6 and D28) (lines 1955-2206)

| line | len | member | says |
|---:|---:|---|---|
| 2006 | 16 | `public void playOnLiterals()` | This city plays on the goods' literals, as a city with no world file does, whatever file is there: no market is built or restored, and the markets keep the literal band (WN3). |
| 2024 | 1 | `public boolean isOnLiterals()` | Whether playOnLiterals() was called. |
| 2030 | 1 | `public WorldMarket getWorldMarket()` | The world market of this city, or null where there is no world file (the city then plays on the goods' literals) or it has not been built yet: the first month builds it, a load builds it. |
| 2033 | 4 | `public PartnerTrade.Snapshot getPartnerTrade()` | The city's trade by partner as of the last month tallied - a whole, immutable snapshot, safe from any thread; null with no market. |
| 2039 | 4 | `public TradeLanes.Feed getTradeFeed()` | The map's feed over the city's trade by partner: last month's and the year to date (the snapshot is the feed); TradeLanes.Feed.NONE with no market. |
| 2045 | 1 | `PartnerTrade partnerTradeForTest()` | For a harness: the live record behind the snapshot (its history, its state), or null. |
| 2048 | 4 | `private boolean hasBerth()` | Whether any sea terminal stands: the berth the market gives the city a sea leg by. |
| 2058 | 48 | `private WorldMarket ensureWorldMarket()` | The market of this city, built the first time it is asked (once a city): over the world file, the nations on this founding's path and seed, the city at its site - an Earth city at its spot, a generated world's at the ... |
| 2111 | 31 | `private void strikeTheWorldMarket()` | Steps 1 and 2 of the month (startOfMonthUpdate(), right after the world's price level and the exchange rate): the January solve when the year has turned, and the band of every good from last month's trade. |
| 2148 | 25 | `private void tallyThePartners()` | Step 3: the month's trade with the world split to the nations (PartnerTrade.tally()), from the month's own fills - the clearing's and every draw, with the world as the other side - at the prices they were struck at, i... |
| 2180 | 26 | `private void restoreWorldMarket(DataSave loaded)` | A load's half of the market (the load path, after the buildings are back): built where a file is there, the berth read, the solved state put back as saved (WorldMarket.restore() - not solved again), and the trade by p... |

### THE WORLD'S MONEYS IN THE MONTH (WN4, 2026-10-30; docs/studies/spec-exchange-rates.md 3.5 and 3.7) (lines 2207-2670)

| line | len | member | says |
|---:|---:|---|---|
| 2256 | 1 | `public WorldMoneys getWorldMoneys()` | The world's moneys of this city, or null where there is no world file or the market was not built (the D$ then feels no world). |
| 2262 | 1 | `public PolicyRates getPolicyRates()` | The policy rates of the eight central banks, or null where the world's moneys are null. |
| 2274 | 4 | `void quietTheWorldForTheD()` | The D$ of this city is not reached by the world: it is handed zeros and no terms of trade, so it moves to the bit as it did before the world's moneys (WN4), while the moneys are built, stepped, saved and charted as ever. |
| 2280 | 10 | `private WorldMoneys buildWorldMoneys(Path file, Nations beyond, WorldMarket.Base base, int nationCount)` | The moneys over the world file and the nations of this founding's path, with each nation's commodity share of exports from the market's base; null, and a line, if they will not build. |
| 2292 | 9 | `private PolicyRates buildPolicyRates(WorldMoneys moneys)` | The eight central banks' policy rates over these moneys, standing in the first January (Nations.FIRST_YEAR); null, and a line, if they will not build (the city then reads the constant world rate). |
| 2307 | 8 | `private void handTheUsRate()` | THE US'S RATE TO THE CITY (XR4): the US's policy rate is the world's price of money to the DebtManager (worldRate()); the constant (DebtManager.WORLD_BASE_RATE) where there are no policy rates, or where the city's wor... |
| 2317 | 3 | `private static double valueMove(double before, double after)` | A money's value against the US$ in a month, a fraction: its rate before over its rate after, less one (a rate is units to the dollar, so a falling rate is a rising money). |
| 2328 | 43 | `private void stepTheWorldMoneys(WorldMarket market, boolean solved, int year)` | Steps the moneys to the month the city is in (strikeTheWorldMarket(), after the January solve): each month in turn, handing the market's terms of trade in the January it solved and null in every other month. |
| 2373 | 5 | `private void stepThePolicyRates(int target)` | Steps the eight banks' policy rates, each month in turn, to month index target (WorldMoneys.monthIndex); none ahead of it are stepped back. |
| 2385 | 24 | `private void handTheMoneysToTheVault()` | THE MONEYS TO THE VAULT (WN4, right after the step, before anything buys or sells): the eight's US$ per unit - 1 / rate(code), NaN for a money with no rate this month - and, as the ninth, gold's US$ an ounce (GD2: Gol... |
| 2417 | 12 | `private void takeTheDollarsGoldDates()` | THE US$'S GOLD DATES (GD3, spec-gold-money 4.3), right after the moneys are handed to the vault: a city on Gold has a decision opened in the month the US$ left gold (April 1933, GoldPrice.FLOAT_START), in the month it... |
| 2433 | 9 | `private synchronized GoldPrice goldPrice()` |  |
| 2444 | 3 | `public double goldUsdPerOunce(int month)` | Gold's price in a month, US$ a troy ounce (GoldPrice): the month is an index as the moneys' are, months since January of Nations.FIRST_YEAR (WorldMoneys.monthIndex). |
| 2452 | 8 | `static double priceOrNaN(GoldPrice gold, int month)` | Gold's price in a month, or NaN where there is none (GD2's review, finding 1): no price (null), a month before the calendar, or a world whose US price level is not positive and finite (GoldPrice.level() throws Illegal... |
| 2462 | 6 | `public double getGoldMove()` | Gold's move against the US$ in the last month, at the month the vault's rates stand at: its price over last month's, less one (a rise is +, as VaultView.move's). |
| 2470 | 4 | `private double worldRiskOffLevel()` | The risk-off level the carry and the hot money are told this month (XR4): the moneys' own, 0 with no moneys or a world quieted for the D$. |
| 2479 | 5 | `private double[] tradeSharesByMoney(WorldMoneys moneys)` | The city's trade by money (MATCH_TRADE): each partner nation's exports plus imports with the city over the last finished year (PartnerTrade's history), else the year to date, else none - all US$ - mapped to the eight ... |
| 2490 | 27 | `private double[] tradeByNation()` | The city's trade with each nation: exports plus imports over the last finished year (PartnerTrade's history), else the year to date, else nothing (all zero); weight[n] for nation n, 1-based, index 0 unused, in thousan... |
| 2522 | 11 | `static double[] tradeSharesByMoney(WorldMoneys moneys, Nations beyond, int year, double[] weight)` | The eight's shares of a trade given by nation (weight[n] for nation n, 1-based, index 0 unused), summing to 1 - or all zero with no weight: each nation's money mapped to the eight by eightOf(). |
| 2539 | 9 | `static int eightOf(WorldMoneys moneys, String code)` | Which of the eight a money stands in for in the city's trade: itself if it is one of them; else the money it is pegged to or uses, followed through the chain (WorldMoneys.pegAnchor) if that is one of them; else the US... |
| 2556 | 24 | `private double cityExportPriceLevel(int year)` | The city's export-weighted ln world price of what it sells, each good against its normal (WN4, the D$'s terms of trade): for each good, its share of the value the city sold abroad in the last finished year (PartnerTra... |
| 2582 | 4 | `private static int goodNumber(Nations beyond, Good good)` | The number the file gives a good (1..goodCount(): its key is the Good constant's name), 0 for one the file does not price. |
| 2591 | 6 | `private void handTheWorldToTheD()` | What the world is this month, handed to the D$ right before its reprice: the moneys' dollar cycle and risk-off level and the hot money held; zeros with no moneys, and then the D$ is what it was. |
| 2599 | 17 | `private void noteTheWorldMoneys(double rateBeforeReprice)` | The log's lines about the world, after the reprice: money running to safety abroad (with where the city's money went in it) and the world pegs that broke. |
| 2621 | 18 | `private void restoreWorldMoneys(DataSave loaded)` | A load's half of the moneys (restoreWorldMarket()): the saved state put back where it fits this world file, else the moneys stand at the first January (Nations.FIRST_YEAR) and are caught up to the city's month with no... |
| 2645 | 25 | `private void restorePolicyRates(DataSave loaded)` | A load's half of the policy rates (restoreWorldMarket(), after the moneys): the saved state put back where it fits, else the rates are rebuilt by stepping from the first January (Nations.FIRST_YEAR) to the city's mont... |

### THE REAL US DOLLAR (WN4, D29; RealDollar, docs/studies/spec-exchange-rates.md 3.9) (lines 2671-2773)

| line | len | member | says |
|---:|---:|---|---|
| 2686 | 3 | `public double dollarsPer2015Usd()` | What a real 2015 US$ costs in D$ now: the rate (D$ per US$) times the US$'s price level since founding (RealDollar.dollarsPer2015Usd); the rate at founding. |
| 2691 | 4 | `public double struckFromRate()` | How far the D$ the goods are struck at (EconomyManager.getStruckRate(), AN1) sits from today's D$: the struck rate over the D$, less one - below nothing while the goods trail a D$ that has weakened, above while they t... |
| 2700 | 4 | `public double realGdp2015Usd()` | The last finished month's GDP in real 2015 US$: the month's GDP over the city's price index (YearBook.realGdp's division) over the founding's rate in today's money (RealDollar.realGdp2015Usd). |
| 2709 | 1 | `public double realGdp2015UsdYear()` | The city's GDP in real 2015 US$ a year, in whole US$: the last finished month's (realGdp2015Usd(), thousands) at that month's pace, times 12 and 1,000. |
| 2720 | 7 | `public double realEffectiveRate()` | The D$'s real effective rate, 100 at founding (RealDollar.realEffectiveRate): the weights are the city's trade with each nation over the last finished year, else the year to date, else the US alone. |
| 2734 | 25 | `public List<RealDollar.Weighed> realEffectivePartners()` | The partners the real effective rate weighs (WN5b), in nation order: every nation the city traded with over the last finished year (else the year to date) whose money, rate and prices are all there to weigh (RealDolla... |
| 2761 | 1 | `public long getWorldSeed()` | The seed of the world this city stands on (0.7.56): chosen at founding, or derived from an older save. |
| 2769 | 1 | `public World getWorld()` | The world this city stands on (0.7.56): its terrain, its founding site and river, its fields of ore and oil. |
| 2772 | 1 | `public CityLand getCityLand()` | The city's land on the world (0.7.57): its centre and every purchase since, whole blocks of a grid since 0.7.67 (CityLand). |

### THE CITY MAP (0.7.60, batch J3; the project's spec-land.md 2.5) (lines 2774-2955)

| line | len | member | says |
|---:|---:|---|---|
| 2802 | 5 | `static AutoCloseable testingMapRead(Runnable read)` | Exercise optional map exhaustion without exhausting the check JVM. |
| 2814 | 9 | **type** `private record PendingMap(byte[] bytes, long stamp, int month)` |  |
| 2815 | 1 | `{ ... }` _(in Game.PendingMap)_ |  |
| 2816 | 1 | `public byte[] bytes()` _(in Game.PendingMap)_ |  |
| 2817 | 5 | `CityMap read(CityLand land, java.util.function.Function<Resource, double[]> remaining, BuildingVisual.Type[] types, Landmasses....` _(in Game.PendingMap)_ |  |
| 2825 | 15 | `private boolean restorePendingMap()` | Consumes the optional source once; failure leaves drawing to an explicit map request. |
| 2845 | 19 | `public CityMap getCityMap()` | The city map: drawn canonically the first time it is asked for, then kept up month by month. |
| 2879 | 49 | `CityMap.AtSea mapAtSea()` | The oil at sea as the map draws it (0.7.97, batch O13; CityMap's THE OIL AT SEA, docs/studies/spec-oil.md 2.12): each platform's jacket in the middle of the sea sites its slots hold on its field - the platforms on a f... |
| 2940 | 6 | `CityMap.RailPicture mapRail()` | The railway as the map draws its yard (0.8.1, batch FR0; CityMap's railPicture, spec-freight 4.3): whether the railway carries goods, and the share of its track's wagon sets the fleet has standing. |
| 2948 | 4 | `private static Deposit seaFieldOf(List<LandManager.SeaField> fields, int cell, int index)` | A sea field in the list by its world cell and index, or null. |
| 2954 | 1 | `public boolean hasCityMap()` | Whether the city map has been drawn: a city never asked for it has none, and its months pay nothing for it. |

### THE FIRST DRAW, AWAY FROM THE SCREEN (0.7.61, batch J4) (lines 2956-3157)

| line | len | member | says |
|---:|---:|---|---|
| 2981 | 53 | **type** `public static final class MapDraft` | A map to be drawn away from the screen's thread: the city's land, remains and counts as they stood, copied. |
| 2997 | 12 | `private MapDraft(Game game)` _(in Game.MapDraft)_ |  |
| 3011 | 13 | `public void draw()` _(in Game.MapDraft)_ | Draws the map on the copy: any thread, once. |
| 3026 | 1 | `public boolean drawn()` _(in Game.MapDraft)_ | Whether it has been drawn. |
| 3029 | 1 | `CityMap map()` _(in Game.MapDraft)_ | The map drawn, or null: a harness's (MapCheck 7). |
| 3032 | 1 | `public Game game()` _(in Game.MapDraft)_ | The game it was taken from. |
| 3036 | 3 | `public MapDraft mapDraft()` | A draft of the city's map, for drawing away from the screen's thread; null when the map is drawn already. |
| 3047 | 25 | `public boolean adoptMap(MapDraft draft)` | Keeps a drawn draft as the city's map, bound to its own land and kept up to the month (reconcile()), and says whether it is the city's map now. |
| 3074 | 1 | `public int getMapFailures()` | How many months the map failed to keep up and was dropped. |
| 3077 | 1 | `public BuildingVisual.Type[] getMapTypes()` | The building types as the map draws them, by id. |
| 3080 | 7 | `public long[] getMapCounts()` | Every type's standing count, by id: what the map's districts sum to. |
| 3089 | 4 | `private CityMap drawMap()` | The map drawn canonically from the city as it stands. |
| 3101 | 19 | `private void reconcileMap()` | The month's change placed on the map (CityMap.reconcile()), after the month's construction and demolitions; the land drawn again (a restatement) draws the map again. |
| 3122 | 1 | `public String getCityName()` | The city's name. |
| 3125 | 1 | `public Currency getCurrency()` | The city's money: its name, code and symbols. |
| 3128 | 1 | `public double getFoundingCash()` | The treasury this city was founded with, in thousands. |
| 3131 | 1 | `public double getFoundingReserveUsd()` | The vault this city was founded with, in thousands of US dollars - what the founders' note says they left. |
| 3134 | 9 | `private java.util.List<BuildingsTemplate> catalogue()` | The catalogue the founding is priced over: this city's, or the file's own before any city has loaded one. |
| 3152 | 5 | `public Founding.Buys whatItBuys(double cash, double reserveUsd)` | What a founding of this treasury and vault buys, at a new city's invoices over the catalogue - the founding screen's line under each preset until 0.7.20, when the screen stopped saying what the money buys; NewGameChec... |

### THE CONSTRUCTION SUBSIDY - removed in 0.7.1 (lines 3158-3180)

### STANDING POLICY: NEVER LET THIS SECTOR SHRINK (lines 3181-3415)

| line | len | member | says |
|---:|---:|---|---|
| 3219 | 1 | `public boolean isAutoSubsidised(Sector sector)` |  |
| 3220 | 1 | `public boolean isAutoSubsidised(String key)` |  |
| 3222 | 1 | `public void setAutoSubsidised(Sector sector, boolean on)` |  |
| 3223 | 9 | `public void setAutoSubsidised(String key, boolean on)` |  |
| 3234 | 1 | `public double getSubsidyPaid(Sector sector)` | What this sector was paid this month. |
| 3235 | 1 | `public double getSubsidyPaid(String key)` |  |
| 3238 | 3 | `public double getPrizePaidTo(String key)` | What the treasury paid this sector this month of the research prizes (R4): the month's prizePaid for Business Services, whose Research Labs earned it; 0 for every other. |
| 3242 | 5 | `public double getTotalSubsidyPaid()` |  |
| 3249 | 5 | `public java.util.List<String> getSubsidisedSectors()` | The protected sectors, by name, for the save. |
| 3262 | 3 | `double subsidiseForTest(Sector sector, double netIncome)` | One subsidy payment against a stated loss, for PolicyCheck. |
| 3265 | 3 | `double subsidiseForTest(String key, double netIncome)` |  |
| 3270 | 4 | `void flowsForTest(String key, double subsidy, double repairs)` | The month's subsidy to a sector and the city's share of the repairs put at stated figures, for MoneyReformCheck's reform to scale. |
| 3290 | 4 | `void setCashForTest(double amount)` | Puts the treasury at a stated figure, for a fixture that needs to CAUSE a condition rather than wait for one. |
| 3301 | 27 | `private double paySubsidyIfOwed(Sector sector, double netIncome)` | Tops a protected sector up to break-even. |
| 3336 | 3 | `public double getSubsidisedCapacity()` | Construction capacity the current subsidy keeps alive. |
| 3353 | 5 | `public double protectedConstructionCapacity()` | Construction capacity the standing policy keeps alive. |
| 3369 | 5 | `public double getIncome()` | EARNED (0.7.31's name for it): the tax take less the running programmes, plus the utilities' net, at today's dials - the header's "+$X earned a month". |
| 3375 | 3 | `public double getEnergyRatio()` | Read-only passthrough for the city overview panel. |
| 3379 | 3 | `public double getWaterRatio()` |  |
| 3383 | 3 | `public double getRoadRatio()` |  |
| 3388 | 3 | `public Sectors getSectors()` | Every sector, in the registry's order. |
| 3393 | 3 | `public Markets getMarkets()` | Every goods market. |
| 3398 | 3 | `public InfrastructureManager getInfrastructureManager()` | The road network itself, for the infrastructure screen. |
| 3402 | 3 | `public LandManager getLandManager()` |  |
| 3407 | 8 | `public boolean buyLandBlock()` | Buys the cheapest plot on offer, if the city can afford it. |

### LAND IS BOUGHT IN DOLLARS (0.7.6) (lines 3416-3557)

| line | len | member | says |
|---:|---:|---|---|
| 3457 | 1 | `public boolean isLandPaidFromVault()` | True when land is paid for out of the vault; false - the default - converts cash. |
| 3460 | 6 | `public void setLandPaidFromVault(boolean fromVault)` | The land office's toggle, applied at once to the next purchase. |
| 3475 | 3 | `public boolean buyLandParcel(int parcelId)` | Buys one specific listed plot - the land office screen's action - in US dollars at today's rate, paid the way the toggle says. |
| 3479 | 78 | `private boolean buyLandParcel(int parcelId, boolean deferSiteSummaries)` |  |

### THE NATIONS THAT SELL THE LAND (WN5, 2026-11-01; docs/studies/spec-nations.md 6.2-6.4) (lines 3558-3756)

| line | len | member | says |
|---:|---:|---|---|
| 3594 | 9 | `private static synchronized WorldData landFile(Path path) throws IOException` |  |
| 3608 | 20 | `private LandSellers landSellers()` | The nations that sell this city's ground, built once and kept: null when the city plays on the literals, when the world file is not here, when its world is not the Earth, and (with one line) when they would not build. |
| 3630 | 1 | `public LandSellers getLandSellers()` | The nations that sell the city's ground, or null where none does (a generated world, no world file, the literals). |
| 3633 | 5 | `private void handLandSellers()` | Hands the land office the nations that sell its ground, before the offers are listed or restored (LandMarket.setSellers()). |
| 3640 | 9 | `private String moneyOf(int nation)` | The ISO code of the money a nation uses this month (the path's), or null where it is not known. |
| 3651 | 16 | `private int landNationCount()` | How many nations the world file names, for the tally of what was bought from whom; 0 for no file (and on the literals). |
| 3669 | 3 | `public int landSellerCount()` | How many nations the tally of the land bought counts: the world file's, 0 where there is no file. |
| 3674 | 3 | `public double getLandBoughtKm2(int nation)` | What the city has bought from a nation since founding, in square kilometres (0 for index 0, a purchase with no seller named, the host's on a generated world; 0 for a nation it has bought nothing from and for a number ... |
| 3679 | 3 | `public double getLandBoughtUsd(int nation)` | ...and what it paid them, in thousands of US dollars. |
| 3684 | 4 | `void setLandBoughtForTest(double[] km2, double[] usd)` | Harnesses only (WN5): the tally of what was bought from whom, set by hand (a nation count + 1 long each, or null for nothing bought). |
| 3690 | 18 | `private void tallyLandBought(LandParcel parcel, List<LandParcel.Sale> sold)` | A purchase added to the tally: each part to its seller, a purchase with no seller named (or a seller the tally does not count) to index 0. |
| 3710 | 11 | `private void restoreLandBought(DataSave loaded)` | The tally as a save read it: kept only when both rows are the file's nation count + 1 long, else nothing bought (zeros). |
| 3729 | 3 | `private String soldByWords(List<LandParcel.Sale> sold)` | "Sold by United States (62%, US$1.3M) and Canada (38%, C$1.1M)." - each part's share of the offer's area and its price in its own money at today's rate (WorldMoneys.rate(); in US$ where the moneys are not built or the... |
| 3734 | 9 | `private String inSellersMoney(LandParcel.Sale s)` | A part's price in the seller's own money at today's rate: "C$1.1M", "MXN 2.3M"; in US$ where the money or its rate is not known. |
| 3746 | 1 | `private String usdWords(double thousands)` | CUR1: a sentence the city keeps is written in its day's units, so the founding dollar the model keeps is said in today's (MoneyReform). |
| 3749 | 1 | `private String usdPaid(double thousands)` | ...what one plot was paid for with, a price (Formats.usdPrice()): "US$948,454". |
| 3752 | 1 | `private String localPaid(double thousands)` | ...and what went for it in thousands of its own money, a price too: "$72.0M", "$948,454". |
| 3755 | 1 | `private String localPaid(double thousands, long count)` | An order invoice in local money, with unit-price precision for a single item. |

### AN ORDER PAID FROM ITS OWN BOND'S PROCEEDS (OA1, 2026-11-25) (lines 3757-3779)

| line | len | member | says |
|---:|---:|---|---|
| 3776 | 3 | `void allowProceeds(double under)` | Lets the order AutoBuilder places next draw `under` past the cash, its bond's proceeds the month's bills drew (OA1); 0 clears it. |

### AN ORDER PAID ON THE OVERDRAFT (UX16, 2026-12-03) (lines 3780-3841)

| line | len | member | says |
|---:|---:|---|---|
| 3793 | 3 | `public double overdraftUnder()` | How far an order the player pays on the overdraft may take the cash under (UX16): the central bank's headroom, none once its ceiling has bound or arrears are owed. |
| 3798 | 3 | `public double overdraftRoom()` | The room left on the overdraft for an order (UX16): what the headroom has left after the overdraft the treasury already runs; discretionaryRoom() past the cash. |
| 3803 | 3 | `public double overdraftDrawn(double invoice)` | What an order of this invoice would add to the overdraft (UX16): its invoice past what cash there is. |
| 3813 | 9 | `public<T> T onTheOverdraft(double invoice, java.util.function.Supplier<T> order)` | Runs the player's order on the overdraft (UX16): `order` places as it always does, the cash let under for it alone by what an order of `invoice` takes it under - so the overdraft grows by the figure its card shows (ov... |
| 3831 | 5 | `private double landPayable(LandParcel parcel)` | The most the city can pay for this parcel today, in local money: its cash, and - paying from the vault - the vault's part of the parcel at today's rate. |
| 3838 | 3 | `public boolean canAffordParcel(LandParcel parcel)` | Whether buyLandParcel() would buy this parcel today, paid the way the toggle says - what the land office colours a plot's price by (red when not, since 0.7.26 the only verdict on it); since 0.7.13 its button asks land... |

### WHEN THE CITY IS SHORT, AND SEVERAL AT ONCE (0.7.13) (lines 3842-4035)

| line | len | member | says |
|---:|---:|---|---|
| 3875 | 5 | `public java.util.List<LandParcel> landShelf()` | The offers standing in the land office's order: cheapest ground first, per square foot of dry ground in US dollars (0.7.57: all forty) - the top-left card first. |
| 3882 | 8 | `public java.util.List<Integer> nextLandParcels(int n)` | The first n plots of landShelf(), by id: what "Buy the next N plots" buys. |
| 3892 | 8 | `public double landPriceUsd(java.util.List<Integer> ids)` | What these plots are listed at together, in US dollars; an id not on offer counts nothing. |
| 3902 | 8 | `public double landPriceLocal(java.util.List<Integer> ids)` | ...and what that is in local money at today's rate - what converting pays. |
| 3917 | 3 | `public double landCashGap(java.util.List<Integer> ids)` | Converting: what the treasury's cash is short of these plots' local price, never below nothing - an overdraft included, as the build screen's buildFundingGap() counts it, so a loan of this much leaves the cash buyLand... |
| 3922 | 11 | `public java.util.List<Integer> landCovered(java.util.List<Integer> ids)` | Converting: the first of these plots, in turn, whose local price together the cash covers, nothing borrowed (UX16, the land office's "only what the cash covers"); an overdrawn treasury covers none. |
| 3935 | 3 | `public double landVaultGapUsd(java.util.List<Integer> ids)` | From the vault: what the vault is short of these plots' dollar price, never below nothing. |
| 3940 | 3 | `public boolean landNeedsFunding(java.util.List<Integer> ids)` | True when buying these the way the toggle pays needs money the city does not have: the land office's funding page. |
| 3952 | 4 | `public boolean canAffordLandParcels(java.util.List<Integer> ids)` | True when buyLandParcels() would buy every one of these today: paying from the vault, the cash covers at today's rate the dollars the vault lacks, so what the vault has goes and the rest is converted - each purchase p... |
| 3958 | 3 | `public boolean landTopUpCovers(java.util.List<Integer> ids)` | From the vault: the third way on the funding page - take what the vault has and convert the rest from cash - is on offer, the cash covering it. |
| 3963 | 3 | `public double landTopUpLocal(java.util.List<Integer> ids)` | ...and what that third way converts out of cash: the dollars the vault lacks, in local money at today's rate. |
| 3973 | 8 | `public double landCashFor(java.util.List<LandParcel> parcels)` | What buying these offers one after another moves of the treasury's cash, in local money, paid the way the toggle says (PW3, REV-PW3 #1): converting, their local prices at today's rate; from the vault, the dollars the ... |
| 3988 | 26 | `public int buyLandParcels(java.util.List<Integer> ids)` | Buys these plots in the order given, each through buyLandParcel() - paid the way the toggle says, one at a time, as the market's rule has it - and stops at the first it cannot. |
| 4027 | 3 | `public String getLastLandReceipt()` | The last land purchase's receipt, or "" once the month it was made in has turned. |
| 4032 | 3 | `public java.util.List<LandParcel> getLandListing()` | The offers standing. |

### THE BEST OFFER FOR WHAT THE CITY NEEDS (0.7.57, spec-land star 14) (lines 4036-4204)

| line | len | member | says |
|---:|---:|---|---|
| 4070 | 17 | **type** `public record LandNeed(Kind kind, double drySqFt, Resource resource)` | What the city needs ground for: room in general, a shortfall of dry ground, a resource's deposit, or a coast. |
| 4073 | 1 | **type** `public enum Kind` _(in Game.LandNeed)_ | The four needs. |
| 4076 | 1 | `public static LandNeed room()` _(in Game.LandNeed)_ | Room to grow. |
| 4079 | 1 | `public static LandNeed shortfall(double drySqFt)` _(in Game.LandNeed)_ | This much more dry ground than the city has free. |
| 4082 | 1 | `public static LandNeed deposit(Resource resource)` _(in Game.LandNeed)_ | A site of this resource to stand a mine or a well on. |
| 4085 | 1 | `public static LandNeed coast()` _(in Game.LandNeed)_ | Sea, for a desalination plant (batch J2). |
| 4089 | 34 | `public LandParcel bestOffer(LandNeed need)` | The offer that best meets a need, by THE BEST OFFER's rules; null when none does. |
| 4124 | 3 | `public BusinessInvestment getBusinessInvestment()` |  |
| 4133 | 4 | `public void watchOrders(BusinessInvestment.OrderWatch watch)` | Harnesses only: tell this watch every order the three searches decide; null to stop. |
| 4138 | 4 | `public String getLastInvestment(String sector)` |  |
| 4144 | 4 | `String getLastInvestmentForTrace(String sector)` | Investment wording for LongPlaytest's bank and housing CSV comparisons. |
| 4161 | 11 | `private void deferBorrowingCosts()` | WHAT EACH BUSINESS'S BORROWING COST IT UP FRONT THIS MONTH (0.7.102, Jerus's A16): the fees the bank kept out of its loans, its mortgages' insurance premiums and its bonds' issuing costs - the month's own figures, the... |
| 4188 | 1 | `private boolean inFoundingMonth()` | Whether the city is still in the month it was founded in, no month run in any session of it: a load's question, where monthRun is the session's (HBS1). |
| 4191 | 1 | `public boolean hasMonthRun()` | True once a month has run since the city was founded or loaded; false until then (0.7.102). |
| 4194 | 6 | `public java.util.Map<String, String> getLastInvestments()` | Every word the investors left last month, by the slot it was filed under (a sector's key, or the bank branch's label) - saved since 0.7.102 (A22); read-only. |
| 4201 | 3 | `private void keepInvestment(String slot, String words)` |  |

### PRIVATE INVESTMENT (lines 4205-5177)

| line | len | member | says |
|---:|---:|---|---|
| 4215 | 136 | `private void runPrivateInvestment()` |  |
| 4364 | 9 | `void noteStaffingHold(Sector.Staffing held)` | A planner was refused by the staffing gate (LD1; Decision.heldForStaff): sorts the hold for WantedPosts. |
| 4375 | 31 | `private void noteStaffingHold(Sector.Staffing held, int ways)` | One building of a hold, one of {@code ways} tied (TQ1): sorted as above, and its ask its part of its posts. |
| 4412 | 9 | `void settleWantedPosts()` | The month's asks settled into the posts per band the same month's reprice prices the wage on (LD1; WantedPosts.settle()). |
| 4434 | 16 | `private void considerLabs()` | THE INVESTORS BUILD A LAB (R4; research-design 5.3: "Investors build one while the purse pays its posts"). |
| 4456 | 1 | **type** `public record LabQuote(int month, double cost, double stake)` | What a field's lab order reckoned in the month it was made: the lab's cost and the stake its owners were asked to make up with the till. |
| 4461 | 4 | `public LabQuote getLabQuote(ResearchCatalog.Field f)` | The quote of the lab field f's investors ordered or asked their owners for this month, or null in a month that reckoned none. |
| 4474 | 49 | `private String orderLab(ResearchCatalog.Field f, BuildingsTemplate lab, ResearchCatalog.Entry target, double stake, MoneyText.W...` | One lab ordered for Business Services, and the word on it. |
| 4529 | 12 | `private void shedIdleLabs()` | THE LABS NOTHING IS LEFT FOR ARE SHED (R4; runRetirement()): a field that has had a lab too many for Research.LAB_IDLE_MONTHS months running (Research.labTooMany()) sells one lab back, through the path the distress ru... |
| 4559 | 4 | `private void updateHouseholdAccounts()` | The residents' side of the month. |
| 4569 | 19 | `private void wireTypedStatements()` | The typed rents and the parking the residents' statement reads, wired onto the accounts on the month's path and on the load path alike (REV-RES4): a load builds new HouseholdAccounts and refreshes them without a press... |
| 4593 | 5 | `public double getLastParkingCommonReceived()` | RES4: what the common parking accounts took in at the month's settlement (Parking.settleCommon()), summed from the pools' own saved figures: a flow of the month, reset at each settlement and saved with the pools, so a... |
| 4608 | 4 | `void refreshHouseholdAccounts()` | The same figures, for the load path, without booking a month twice. |
| 4621 | 5 | `private void tellTheSchoolsTheirPrices(TaxPolicy tax)` | Every school kind's tuition scale, from the policy to the schools (0.7.6) - at the month's education step and on the load path, where one scale was told until the nine parted. |
| 4631 | 10 | `private static double[] shiftedBy(double[] perTier, double by)` | A copy of the tiers' figures moved by `by` in proportion to each (HL2, item 4): the rows take a handed-on figure's difference from the live one as they take the figure. |
| 4642 | 489 | `private void syncHouseholdAccounts(boolean accrue)` |  |
| 5146 | 27 | `private void routeUnpaid(double[] fees)` | EACH BILL NOBODY PAID GOES BACK TO ITS OWN SELLER (HL2, REV-HL2 P2, 2026-12-10). |
| 5176 | 1 | `public double getFeesUnpaidToCity()` |  |

### THE HOUSEHOLDS BUY CARS - its own class since 2026-09-18: Motoring.java. (lines 5178-5302)

| line | len | member | says |
|---:|---:|---|---|
| 5232 | 1 | `public Motoring getMotoring()` | The car market, for the screens and the harnesses that read past the getters below. |
| 5238 | 1 | `public HomeFuel getHomeFuel()` | The homes' lamp oil and coal, for the harnesses that set its shares and the screens that will read its sale. |
| 5244 | 1 | `public HomePower getHomePower()` | The households' homes' power, for the harnesses and the screens that read its bills. |
| 5250 | 8 | `private double measureHomePower()` | Reads the kW the households' homes draw off the leases and the homes held, each at its building's own draw (Sector.powerBought()), and the share of them the grid lights: what Real Estate is not billed for since PW8 is... |
| 5260 | 5 | `private double homeFuelHomes()` | The homes the lamp oil and the coal are asked of: the doors the households pay rent on, the sum of the rows' doors the books split the rent and the home fuel bill by (HouseholdAccounts.rowDoors). |
| 5267 | 1 | `public double getHouseholdCarsBought()` | Cars the households bought this month. |
| 5270 | 1 | `public double getHouseholdCarSpend()` | ...what they paid for them, and what of that left the country. |
| 5271 | 1 | `public double getHouseholdCarImports()` |  |
| 5274 | 1 | `public double getHouseholdFuel()` | ...and what they paid for fuel this month (0.7.49): what the cells paid - the refiners' shelf and the world's (0.7.62). |
| 5277 | 1 | `public double getHouseholdFuelImports()` | ...and what of it they paid the world (0.7.62): every litre with no refinery; the money audit's FuelFunded and FuelImports. |
| 5283 | 1 | `public double getRowFeesSettled(int row)` | ...one row's. |
| 5286 | 1 | `public double getHouseholdCarCredit()` | ...and what of it the bank advanced rather than the household finding. |
| 5289 | 1 | `public double getUsedCarsTraded()` | Cars that changed hands second-hand this month. |
| 5292 | 1 | `public double getUsedCarsOffered()` | ...against what was put up for sale, which in a crash is far more. |
| 5295 | 1 | `public double getUsedCarPrice()` | What one went for. |
| 5298 | 1 | `public double getUsedCarSpend()` | What the buyers paid for them, all in. |
| 5301 | 1 | `public double getUsedCarCredit()` | ...and what of that a lender advanced. |

### THE LUXURY COUNTER (2026-09-17) - its own class since 2026-09-18: LuxuryCounter.java. (lines 5303-5336)

| line | len | member | says |
|---:|---:|---|---|
| 5311 | 1 | `public LuxuryCounter getLuxuryCounter()` | The luxury counter, for the screens and the harnesses that read past the getters below. |
| 5314 | 1 | `public double getMealsServed()` | Meals the kitchens served the households this month. |
| 5317 | 1 | `public double getMealSpend()` | ...and what the households paid for them. |
| 5320 | 1 | `public double getMealPrice()` | ...at this price a meal, struck against the queue at the door. |
| 5323 | 1 | `public double getMealsWanted()` | ...against this many meals they came for. |
| 5326 | 1 | `public double getLuxuriesSold()` | Pieces the households bought over a counter this month. |
| 5329 | 1 | `public double getLuxurySpend()` | ...what they paid for them... |
| 5332 | 1 | `public double getLuxuryPrice()` | ...what one went for... |
| 5335 | 1 | `public double getLuxuryWanted()` | ...and how many they came for, which in a city short of shops is more. |

### THE BANK AND THE EXCHANGE, FROM THE MONTH'S SIDE (lines 5337-6023)

| line | len | member | says |
|---:|---:|---|---|
| 5363 | 3 | `private double capitaliseBank(double wanted)` | Sells the bank's paid-in capital as shares. |
| 5372 | 11 | `private double capitaliseBankAt(double wanted, double price)` | ...at `price` a share, or off the bank's book at 0 (Equity.offer()). |
| 5385 | 1 | `double capitaliseBankForTest(double wanted)` | capitaliseBank() for a harness (KeptCheck's panel paper, UX22, REV-UX22 3): the bank's new shares offered as the model offers them, the households first and the world for the rest. |
| 5388 | 1 | `double capitaliseBankForTest(double wanted, double price)` | ...and at a stated price a share, as the repayment's offerings sell at the city's mark (FundCheck's twins, REV-FWR1 delta 3). |
| 5396 | 3 | `private double bankProfitTaxRate()` | What the bank's profit is taxed at: a Commercial Bank is a commercial building, so retail's rate. |
| 5407 | 3 | `public double bankTaxUnder(TaxPolicy p)` | The bank's profit tax under another policy (0.7.36, the Policy spec's M2): Bank.taxAt() at that policy's retail rate, bankProfitTaxRate()'s rule - so NEXT month's bill, the tax being in arrears. |
| 5420 | 8 | `private void restoreCellBonds(DataSave loaded)` | Each household cell's own bonds, by the cell's name (0.7.12 round 2). |
| 5437 | 6 | `public double dividendDueFor(String sector)` | What a company's owners are due this month off its books, before its till is asked: payDividends()'s figure, which the clearing reads ahead of it (0.7.12 round 6) - the owners are paid out of the till after the market... |
| 5445 | 22 | `private double dividendDue(int c)` | One company's (not the bank's): see payDividends(). |
| 5473 | 3 | `public double purchaseBudget(Sector s)` | What a sector can pay for as the markets clear this month (0.7.12 round 6): EconomyManager.purchaseBudget(), with the dividend the month will pay its owners first. |
| 5478 | 3 | `public double readPurchaseBudget(Sector s)` | ...as a reading, which opens no supplier's credit (EconomyManager.readPurchaseBudget()): what it could pay for with its power whole (Markets.clearMonth(), PL1). |
| 5483 | 35 | `private void creditSectorDepositInterest(double sectorInterest)` | Credit the sectors' and trust accounts' shares of the interest the bank paid. |
| 5547 | 72 | `private void payDividends()` | Pays every company's owners on its last closed month. |
| 5627 | 13 | `private void tradeShares()` | The exchange's month: the desk quotes, the leavers, the world, the households and the companies trade, and the bank carries what is left at the closing mark. |
| 5642 | 8 | `private void followTheSplits()` | The exchange's splits this month, followed: a line each, and the city's preferred's warrants and dividend cap with the bank's shares (0.7.14). |
| 5652 | 4 | `void splitSharesForCheck()` | The splits the exchange would make now, made and followed as the month follows them, between two presses: for FundCheck's warrants through a split (FWR1). |
| 5730 | 1 | `public double getCompanyReserved(int company)` | The company's investment reserve, as read by the Exchange before a buyback (R3b-R). |
| 5749 | 118 | `private void refreshBank()` | Re-reads the bank off the city it is banking. |
| 5880 | 11 | `private void strikeBankBonds()` | THE BANK'S BONDS AND ITS BOOK'S CONCENTRATION (0.7.12), re-read off the market and the lender: the bonds at what they cost it, weighed as loans to their issuers for the months left (RISK_BUSINESS, Bank.maturityWeight(... |
| 5899 | 3 | `double bankExposureOf(String sector)` | What the bank is owed by an industry's firms across its instruments (LE1; the concentration below reads the same two parts): its uninsured loans - term, interim and any uninsured mortgage - and the industry's bonds it... |
| 5904 | 25 | `private java.util.Map<String, Bank.Exposure> bankExposures()` | Every sector's exposure as the bank's concentration reads it. |
| 5931 | 8 | `private java.util.Map<String, Double> concentrationCharges()` | What the book's concentration adds to each sector's loans this month, a year (Bank.concentrationCharge() at a business loan's term). |
| 5948 | 16 | `private void provideForLosses()` | THE BANK SETS ASIDE FOR WHAT IT WILL LOSE (0.7.8): every book's allowance struck from its borrowers as they stand at the month's end, and the month's write-offs drawn against what each book held - see Bank, THE ALLOWA... |
| 5969 | 4 | `private double keptLossAllowance()` | What the bank sets aside against the families' cards (LP1): the whole allowance, times the share of the card book it still holds. |
| 5984 | 17 | `private java.util.Map<String, double[]> bankReadings()` | What the bank provides on, per sector (0.7.8): {what the sector owed over its last quarter, what it owned over it, what it owes now} - the quarter's leverage, the curve its allowance and stage are read at, and the deb... |
| 6013 | 10 | `private java.util.Map<String, double[]> sectorPositions()` | Each sector's name to {what it owes, its assets} - the month-end reading the bank files (provideForLosses()): the figures the restructure rule judged it on this month (BusinessDebtManager.getAssets(), struck at the in... |

### THE CITY'S FUND AND THE BANK'S RESCUE (0.7.14) (lines 6024-6182)

| line | len | member | says |
|---:|---:|---|---|
| 6068 | 1 | `public double getOwnersWipedAbroadThisMonth()` | What the audit declares as the world's shares wiped out since its last strike (0.7.14). |
| 6071 | 3 | `public double bankRecapitalisationNeeded()` | What it would cost to put the bank back on its feet, right now: the hole and the capital to reopen for a failed bank; what takes a standing one under its minimum back to its target. |
| 6076 | 3 | `public double bankResolutionAdvance()` | What the central bank would advance of a resolution now: what the treasury's cash does not cover of it. |
| 6081 | 3 | `public boolean canResolveBank()` | True while the bank is failed and waiting for the city: what the Bank tab's button is shown on, and what resolveBank() resolves. |
| 6086 | 3 | `private void resolveIfAutomatic()` | When the treasury's setting is automatic and the bank has failed, the city resolves it now. |
| 6113 | 55 | `public double resolveBank()` | THE CITY RESOLVES A FAILED BANK FOR ITS SHARES: the Bank tab's button, and the automatic setting's month. |
| 6170 | 3 | `private String localMoney(double thousands)` | A total in local thousands, with the city's currency sign. |
| 6175 | 4 | `public TreasuryFund.Resolution getLastResolution()` | The city's last resolution, or null if it has never resolved the bank. |
| 6181 | 1 | `public double cityStakeInBank()` | The city's stake in its bank, 0-1: both of the fund's books over the shares in issue. |

### the preferred offer (lines 6183-6365)

| line | len | member | says |
|---:|---:|---|---|
| 6194 | 14 | `private void considerPreferredOffer()` | A STANDING BANK UNDER ITS MINIMUM ASKS, AND AN ANSWERED OFFER WAITS A QUARTER: at the bottom of the month, once the bank's month is final and its close struck. |
| 6210 | 1 | `public boolean isPreferredOfferPending()` | True while the bank's offer waits for the player's answer. |
| 6213 | 1 | `public double preferredOfferSize()` | What the bank asks for now: Bank.preferredOfferSize(). |
| 6216 | 4 | `public double preferredOfferWarrantValue()` | The warrants' reach, in money at the strike: Bank.WARRANT_SHARE of the offer - "warrants on D$Y of its shares" - or what the room under Bank.WARRANT_MAX_SHARE of the shares in issue reaches at it, if less (FWR1). |
| 6222 | 1 | `public double preferredOfferStrike()` | ...and their strike: a share at the city's mark (Exchange.cityMark()), the one price every path of the warrants reads (REV-FWR1). |
| 6229 | 3 | `public String preferredOfferNoWarrants()` | Why the offer comes with no warrants, as its terms say it (REV-FWR1 10): the bank has no shares in issue to write them on, its shares have no price, the city's already reach Bank.WARRANT_MAX_SHARE of them, or it asks ... |
| 6234 | 7 | `private String noWarrantsWords(double shares, double price)` | ...the words for a bank with these shares in issue, at this price. |
| 6243 | 4 | `public double preferredOfferShortBy()` | What the treasury is short of the offer: what the funding page raises first. |
| 6256 | 26 | `public boolean acceptPreferredOffer()` | THE CITY ACCEPTS: the treasury buys the preferred, a purchase (TreasuryLine.BANK_CAPITAL), into the fund's rescue book. |
| 6284 | 7 | `public void declinePreferredOffer()` | THE CITY DECLINES: the offer comes back after a quarter while the bank's capital plan holds. |
| 6304 | 24 | `void settleThePreferred()` | THE PREFERRED'S MONTH, after the shares have traded (0.7.14; Jerus: "Sell new shares to repay"): every block at its third anniversary redeemed whole at par with its arrears (Bank.redeemDuePreferred()), from the bank's... |
| 6337 | 14 | `private double exerciseTheWarrants(double price)` | The city's warrants at their expiry, still out, at the city's mark on a share (Bank.exerciseExpiredWarrants()): the shares a cash exercise at the strike nets, every block due together, into the rescue book; and the ba... |
| 6353 | 1 | `double exerciseWarrantsForCheck()` | ...for FundCheck, between presses: the exercise alone, as settleThePreferred() runs it, at the city's mark. |
| 6356 | 4 | `public double bankVolatility()` | The bank share's volatility a year, off the history's monthly prices (TreasuryFund.annualVolatility()): the warrants' value reads it. |
| 6362 | 3 | `private int volatilityThroughMonth()` | During a close, prices and rates still end at the previous completed month until recording starts. |

### what the fund is worth (lines 6366-6442)

| line | len | member | says |
|---:|---:|---|---|
| 6369 | 1 | `public double fundSharesValue()` | Its shares, both books, at the city's mark (Exchange.cityMark(): the last trade, fair value once that is a year old). |
| 6371 | 1 | `public double fundMarketSharesValue()` | ...its market book's alone. |
| 6373 | 5 | `public double fundRescueSharesValue()` | ...its rescue book's shares. |
| 6379 | 1 | `public double fundBondsValue()` | Its bonds, at the market's valuation. |
| 6381 | 1 | `public double fundPreferredValue()` | Its preferred, at par. |
| 6383 | 1 | `public double fundWarrantsValue()` | Its warrants, at Black-Scholes, on the bank's share at the city's mark, diluted against the shares it does not hold (FWR1). |
| 6385 | 4 | `public double fundWarrantsValueAt(double price)` | ...at any price of a share: Bank.warrantValue() on the register as it stands. |
| 6390 | 1 | `public double fundRescueValue()` | Its rescue book: the rescue shares, the preferred and the warrants. |
| 6392 | 4 | `public double fundValue()` | Everything it holds, both books, and its cash: gross value, before a withdrawal reserves last month's toRaise (RB2). |
| 6397 | 4 | `public double fundEquityShare()` | Its market book's equity share, 0-1, of its market book and cash: what its rebalancing band reads. |
| 6407 | 3 | `public double fundIdleCash()` | The fund's idle cash (RB1): the cash its caps leave no room for - TreasuryFund.idleCash() on its cash less the hand's reserve, past the room its share bids (Exchange.fundShareRoom()) and bond bids (BondMarket.fundBond... |
| 6411 | 1 | `public double fundTransferDue()` | This month's transfer at the dial in force, on value after last month's toRaise and the idle cash it holds (RB1, RB2). |
| 6413 | 3 | `public double fundTransferFromIdleDue()` | ...the idle cash's part, at the larger of the dial and IDLE_TRANSFER_SHARE, clamped to the same value after toRaise; 0 with none idle (RB1, RB2). |
| 6418 | 3 | `public double fundCompanyValue(int company)` | One company's shares in the fund, both books, at the city's mark: the Holdings page's line for it until 0.7.39 (FundView reads each book itself now). |
| 6422 | 3 | `public double fundCompanyRescueValue(int company)` | ...its rescue book's part. |
| 6426 | 1 | `public double fundCompanyShare(int company)` | The share of a company the city owns, 0-1, both books over the shares in issue. |
| 6428 | 4 | `public double fundCompanyMarketShare(int company)` | ...its market book's alone: what the rule's cap, TreasuryFund.OWNERSHIP_LIMIT, reads. |
| 6433 | 3 | `public double fundBondValue(CorporateBond b)` | One bond's face in the fund, at the market's valuation (BondMarket.modelPrice()). |
| 6437 | 5 | `public double fundBondsValueOf(String issuer)` | ...and one issuer's bonds in the fund, all of them. |

### the dial (lines 6443-6633)

| line | len | member | says |
|---:|---:|---|---|
| 6446 | 1 | `public double getFundDial()` | The fund's dial, 0 to TreasuryFund.MAX_DIAL of the year's surplus. |
| 6447 | 7 | `public void setFundDial(double dial)` |  |
| 6456 | 1 | `public double getFundWithdrawal()` | The fund's withdrawal, a share of its whole value a month (0.7.48, C1): TreasuryFund.getWithdrawal(), Norway's rule by default. |
| 6458 | 8 | `public void setFundWithdrawal(double share)` | ...set by the player in whole steps of TreasuryFund.WITHDRAWAL_STEP, from nothing to 10% a month, and recorded. |
| 6468 | 1 | `public TreasuryFund.WithdrawalRule getFundWithdrawalRule()` | The fund's withdrawal rule (UX22): the share of its worth (the dial above) or what it earns. |
| 6470 | 9 | `public void setFundWithdrawalRule(TreasuryFund.WithdrawalRule rule)` | ...set by the player (Finances > The city's fund, its docked rules), and recorded. |
| 6481 | 1 | `public TreasuryFund.RescueMode getRescueMode()` | The treasury's setting for a failed bank. |
| 6482 | 8 | `public void setRescueMode(TreasuryFund.RescueMode mode)` |  |
| 6504 | 18 | `public double monthOfSpending()` | ONE MONTH OF THE TREASURY'S OWN SPENDING: the budget's expenses over the last Rollover.NETTING_MONTHS, as the history keeps them (revenue less the surplus, plus the gain on debt retired that the surplus carries and sp... |
| 6528 | 4 | `private static double exchangeFromEnd(double[] exchange, int n, int i)` | The exchange gain (CD7) the history kept for the month at index {@code i} of a series {@code n} long that ends on the same month: the exchange series is read from its end as the retired gain is, 0 for a month it does ... |
| 6539 | 10 | `public double surplusThisYearSoFar()` | The budget surplus of this calendar year's closed months so far, as the history keeps it: what the fund's year-end pay-in will read. |
| 6556 | 10 | `public double debtExchangeThisYearSoFar()` | CD7: the exchange gain (loss) on the foreign debt that {@link #surplusThisYearSoFar()} leaves out, over the same months (this calendar year's closed ones, in the months the surplus is recorded), a gain positive: what ... |
| 6574 | 7 | `public double debtExchangeSinceFounding()` | CD9 (CD8-R, 2026-11-08): what the currency has done to the city's foreign debt since founding, a gain positive, a loss below nothing: the sum of the history's "debtExchange" series, CD7's booked line month by month, t... |
| 6587 | 4 | `public double fundReservation()` | WHAT THE ROLLOVER LEAVES FOR THE FUND, now: the dial's share of this calendar year's surplus so far (TreasuryFund.reservedFor()) - nothing once this year's pay-in is made, and nothing at a dial of 0. |
| 6615 | 18 | `private void fundYearEnd()` | THE DIAL'S PAY-IN, ONCE A YEAR, AT THE CALENDAR'S YEAR END: the first press after December has closed, before the rollover runs. |

### the hand (lines 6634-6786)

| line | len | member | says |
|---:|---:|---|---|
| 6637 | 11 | `public double fundPayIn(double amount)` | The player pays into the fund from the treasury's cash: a transfer, journalled, not spending. |
| 6650 | 12 | `public double fundDrawOut(double amount)` | ...and draws out of it, what its cash holds: a transfer, journalled, not revenue. |
| 6668 | 1 | `public void fundBuyShares(int company, double money)` | Buys a company's shares with this much of the fund's cash, at fair value, at the next step: good for the month. |
| 6671 | 8 | `public void fundBuyShares(int company, double money, double limit)` | ...at a price a share the player names (0.7.39, the spec's D2): 0 is fair value, what the rule asks at (it bids TreasuryFund.RULE_PREMIUM over since 0.7.48). |
| 6681 | 1 | `public void fundSellShares(int company, double shares)` | Sells this many of the fund's shares of a company - its market book first, then its rescue book - at fair value, at the next step. |
| 6684 | 8 | `public void fundSellShares(int company, double shares, double limit)` | ...at a price a share the player names (0.7.39): 0 is fair value. |
| 6694 | 1 | `public void fundBuyBond(int bondId, double money)` | Buys a bond with this much of the fund's cash, at its value, at the next step. |
| 6697 | 6 | `public void fundBuyBond(int bondId, double money, double limit)` | ...at a price a unit of face the player names (0.7.39): 0 is the bond's value. |
| 6705 | 6 | `public void fundBuyPackages(double money)` | Orders this much of the fund's cash spent on the bank's loan packages (LP1), of any kind, at the next month's sale at their price; what is not spent that month is dropped. |
| 6713 | 6 | `public void fundBuyPackages(LoanPackage.Kind kind, double money)` | LP4: orders this much of the fund's cash spent on the bank's loan packages of one kind alone, at the next month's sale at their price; what is not spent that month is dropped. |
| 6721 | 6 | `public boolean fundCancelPackages(LoanPackage.Kind kind)` | LP4: withdraws the order for packages of one kind before the month's sale takes it; its cash is the rule's again. |
| 6729 | 7 | `private static String packageWords(LoanPackage.Kind kind)` | A kind of loan package in the decisions' words (LP4). |
| 6738 | 1 | `public void fundSellBond(int bondId, double face)` | Sells this much face of a bond the fund holds, at its value, at the next step. |
| 6741 | 7 | `public void fundSellBond(int bondId, double face, double limit)` | ...at a price a unit of face the player names (0.7.39): 0 is the bond's value. |
| 6750 | 3 | `public double fundCashFree()` | The fund's cash a new buy may hold: its cash less what the hand's buys already hold (TreasuryFund.handReserve(), 0.7.39). |
| 6755 | 4 | `private static String shareCount(double n)` | A count of shares in a decision's words: whole from a hundred, else to two places, and four under one - a consolidated holding is a fraction (0.7.39). |
| 6761 | 5 | `private static String atLimit(MoneyText.Writer w, double limit, boolean bond)` | A decision's words for a named price: " at $101,350", " at 102.80 per 100"; nothing at fair value. |
| 6775 | 11 | `public boolean fundCancelOrder(int i)` | CANCELS ONE OF THE PLAYER'S ORDERS before the step posts it (0.7.39, the spec's D3): the order at this place in TreasuryFund.getHandOrders(). |

### an Insane founding (lines 6787-6930)

| line | len | member | says |
|---:|---:|---|---|
| 6804 | 8 | `private void foundTheLandBond()` | AN INSANE CITY OWES THE WORLD FOR ITS GROUND (0.7.14): the model's own twenty-year dollar bond (a term loan until CD2), LongTermBond abroad, its coupon fixed at Founding.INSANE_LAND_COUPON (Jerus's 3%) on Founding.lan... |
| 6845 | 13 | `public static DebtQuote[] dayZeroQuotes(Founding founding, double cashNeeded)` | WHAT A FIRST BOND COSTS A CITY WITH NOTHING (0.7.14): the build screen's two offers - the Game.BUILD_BOND_YEARS bond and the Game.BUILD_NOTE_MONTHS note - for `cashNeeded`, quoted on a city founded as given and not ye... |
| 6868 | 1 | `public double buyForeignCurrency(double amount)` | The treasury buys foreign currency, adding to the city's reserves. |
| 6874 | 10 | `public double buyForeignCurrency(double amount, String code)` | ...into one money of the eight (the Reserves page's money picker; WN4, THE VAULT IN EIGHT); null goes in by the reserve mix, as the one-argument purchase does. |
| 6892 | 8 | `private double payForReserves(double amount, String code)` | The purchase itself, without the player's logs: the treasury pays what it can (its reserve purchases), the journal records it, and the vault takes it by the mix or into the named money. |
| 6912 | 1 | `public double sellForeignCurrency(double amount)` | ...and sells it, which is what defending a currency actually consists of. |
| 6918 | 12 | `public double sellForeignCurrency(double amount, String code)` | ...out of one money of the eight (WN4, THE VAULT IN EIGHT): the clamp is what that money alone holds, and no other gives up anything; null sells from the largest holding, as the one-argument sale does. |

### WHAT THE D$ IS HELD TO (XR2, 2026-10-22; ForeignAccounts, THE REGIMES) (lines 6931-7099)

| line | len | member | says |
|---:|---:|---|---|
| 6945 | 14 | `public void setCurrencyRegime(ForeignAccounts.Regime regime)` | Chooses how the D$ is held: Float, Lean against falls (the default), Band, Peg or Gold. |
| 6961 | 7 | `public void setMintPrice(double price)` | Sets the mint price under Gold, D$ a troy ounce (Britain's 1925 "old par"); nothing outside Gold. |
| 6973 | 11 | `public void answerGoldEvent(ForeignAccounts.GoldChoice choice)` | Answers the open gold date (GD3): stay on gold at the mint price, move the mint price with the dollar, or leave gold (the regime goes to Lean, through setCurrencyRegime() so the central bank's aim follows). |
| 6989 | 1 | `public double getGoldBase()` | M0 as the gold's cover reads it (FB14; REV-FB14; CentralBank.m0AfterGoldDue()): less what the last reprice's sale of gold will retire at the next top, so the cover, the free gold and the pace shown between months are ... |
| 6992 | 1 | `public double getGoldCover()` | The gold cover: the vault's gold at the mint price over M0 as getGoldBase() reads it (ForeignAccounts.goldCover()); infinite with gold and no M0, 0 without gold. |
| 6995 | 1 | `public double getGoldCoverAt(double price)` | The cover the vault's gold would make at this par, D$ an ounce, over M0 (ForeignAccounts.goldCoverAt()): what entering Gold at a staged par would give. |
| 6998 | 1 | `public double getFreeGoldUsd()` | The gold above the law's cover, in US$ at gold's price (ForeignAccounts.freeGoldUsd()), over getGoldBase(); 0 outside Gold. |
| 7004 | 1 | `public double getMonthsToFloor()` | How many months the vault lasts at the last reprice's sales (ForeignAccounts.monthsToFloor()), under Gold over M0 as getFreeGoldUsd() reads it and retiring no more than the reserves can (CentralBank.goldRetirable(); F... |
| 7007 | 1 | `public ForeignAccounts.GoldEvent getGoldEvent()` | The US$ gold date open for the city to answer; NONE when none is. |
| 7010 | 8 | `public void repeg(double rate)` | Moves the peg (a higher rate is a devaluation); nothing outside a peg. |
| 7020 | 1 | `private double pegShown()` | The peg in its anchor's money as a decision's line says it: in today's unit of that money (CUR1; an ounce has none). |
| 7023 | 4 | `private String anchorMark()` | The mark the peg's anchor is written with in a decision's line: "US$" for the US$, the money's own mark ("€") for another (WN4b). |
| 7033 | 13 | `public void setPegAnchor(String code)` | Chooses the money the peg is kept in (WN4b): one of the eight, by code ("EUR"); nothing for a code that is none of them or a money with no rate this month. |
| 7048 | 12 | `public void setBand(double centre, double slopeAYear, double width)` | Sets the band: its centre, the log a year it crawls and the share either side its edges sit. |
| 7062 | 8 | `public void setEdgePayer(ForeignAccounts.EdgePayer payer)` | Chooses who pays for the dollars the vault buys at the strong edge. |
| 7083 | 16 | `private void settleTheEdge()` | THE STRONG EDGE'S BILL (XR2, star 6), at the top of the month, inside the audit's window, after the redemptions: the dollars the vault took at the last reprice (ForeignAccounts.edgeBuy()) are paid for here, at the loc... |

### THE STRATEGIC RESERVE (0.7.85, batch O8; docs/studies/spec-oil.md 2.8) (lines 7100-7258)

| line | len | member | says |
|---:|---:|---|---|
| 7127 | 10 | `public double fillReserve(double tonnes)` | Orders crude for the strategic reserve: `tonnes`, cut to the room its tanks have left and to what the treasury could pay at crude's import price (what no tonne costs more than) - bought in the month's crude market and... |
| 7144 | 6 | `public double reserveFillMost()` | The most a fill order would take now (fillReserve()'s cut): the room the reserve's tanks have left, and what the treasury could pay at crude's import price - the reach of the Fill lever on Oil's page (0.7.96, OilView). |
| 7158 | 12 | `public double releaseReserve(double tonnesAMonth)` | Releases the strategic reserve's crude, `tonnesAMonth` a month from the next clearing on, as long as it holds any; nothing stops it. |
| 7184 | 24 | `private void buyPowerFuel()` | The fuel the plants burned, bought (PW1; UtilitiesHandler, THE MERIT ORDER; PW2 for every fuel), at the top of the month beside the railway's diesel: the struck book's fuel by good - thermal coal, fuel oil, diesel and... |
| 7216 | 12 | `private void settleReserve()` | The reserve's month, settled at the strike beside the businesses it traded with (StrategicReserve.settle()): the treasury pays for the crude bought - a promise, the crude having landed - and takes in what the refiners... |
| 7233 | 6 | `private void settlePublicLicences()` | The licence the city's own patented works accrued last month, paid abroad at the strike (R2c-P; LicenceFees.capturePublic()): a promise, the service having been used, on the city's services line. |
| 7241 | 11 | `private void refreshLand()` | Tells the investment engine what land is left to sell, right now - and since 0.7.107 what each zone holds and at what share of the price (BusinessInvestment, THE INVESTORS' GROUND BY ZONE). |
| 7254 | 4 | `private String unlinkedClause()` | The clause the "Could not build" words end with while the city owns ground it cannot build on (ET5): "; 12.0 km² is free on Island 2, which no port links"; empty while it owns none. |

### ZONING (0.7.107, batch Z1; Jerus, 2026-10-08, the project's (lines 7259-7357)

| line | len | member | says |
|---:|---:|---|---|
| 7274 | 1 | `public Zoning getZoning()` | The city's zones and its forest law. |
| 7284 | 11 | `public void setZone(String sector, Zoning.Size kind, double size, double priceShare)` | Zones a sector's ground, or re-sizes or re-prices its zone: `size` a share of the city's dry ground (Zoning.Size.SHARE, 0 to 1) or square kilometres (KM2); `priceShare` 0 to 1 of the going business price, what the nex... |
| 7304 | 11 | `public void setFarmlandReserve(boolean on)` | The farmland reserve (RG1; Zoning's THE FARMLAND RESERVE): the fields' zone at the sellers' farmland price, outside the crowding premium, and holding ground for the city's Wind and Solar Farms too - or, off, back at i... |
| 7317 | 4 | `static String zoneSizeWords(Zoning.Zone z)` | A zone's size as the log writes it: "2% of the dry ground", "40 km²". |
| 7323 | 3 | `public void removeZone(String sector)` | Un-zones a sector: what its zone held goes back to everyone; what was sold in it stays with its owner at what it paid. |
| 7328 | 9 | `public void setForestLaw(double protectedShare, double keptShare)` | The forest law (Z6): `protectedShare` of the city's forest ground never cut nor built on, `keptShare` - at least that - never built on. |
| 7339 | 8 | `public void setZoneTax(String sector, Zoning.Tax tax, double points)` | A zone's tax row moved (Z5): the sector's own offset, in rate points - annual points for property - exactly as Policy > Taxes moves it (TaxPolicy's setters, their clamps and their log lines). |
| 7349 | 8 | `public double zoneTaxRate(String sector, Zoning.Tax tax)` | ...and what a zone's tax row reads: the sector's effective rate (TaxPolicy.effective*(), the property rate annual). |

### SHRINKING (lines 7358-7706)

| line | len | member | says |
|---:|---:|---|---|
| 7377 | 83 | `private void runRetirement()` |  |
| 7476 | 28 | `private long retireWornOutWells()` | THE WELLS PAST THEIR LIFE (0.7.84, batch O7; spec-oil 2.6): every land well lifting under ten barrels a day (sectors.Oil.wornOut(): 263 months on land) is retired this month, oldest first, by the path any retired buil... |
| 7515 | 22 | `private long decommissionAtSea(ham.citybuildersim.sectors.Oil wells)` | THE OIL AT SEA DECOMMISSIONED (0.7.91, batch O10): once the city's oil is worked out, every platform's jacket that holds no well, and - with no jacket left standing - every kilometre of pipeline, retired by the path a... |
| 7540 | 1 | `public long getWellsWornOut()` |  |
| 7549 | 16 | `private void closeBranches(int wanted)` | Closes branches (0.7.19: as many as the rule says, at once; one at a time from 0.7.11 round 2 until then): the buildings retired by the path any retired building takes (retire()), sold by their owner, retail. |
| 7568 | 1 | `public long getBranchesClosed()` |  |
| 7571 | 3 | `long retireForCheck(BusinessInvestment.Decision decision, boolean distress)` | RES5Check's door to the funnel the month's retirement rules go through: a decision retired as runRetirement() would. |
| 7586 | 91 | `private long retire(BusinessInvestment.Decision decision, Investor seller, boolean distress)` | Scraps what the decision named, sells the plot back to the city, and sells the building's material to the builders (0.7.8 - see THE PLANT'S MATERIAL, TO THE BUILDERS). |
| 7685 | 21 | `public long homesDestroyed(BuildingsTemplate t, long wanted)` | HOMES DESTROYED (HO1, REV-HO1 8): `wanted` structures of a housing template are lost where they stand, the people in them put out and the ground released, whoever owned the homes - a fire spares no house for its title. |

### THE CONSTRUCTION WARNING (lines 7707-7756)

| line | len | member | says |
|---:|---:|---|---|
| 7727 | 4 | `public void restoreConstructionShedding(int month, double points)` | Puts the warning back where it stood. |
| 7739 | 8 | `public boolean isConstructionShedding()` | Whether the city should be told construction is dismantling itself. |
| 7748 | 1 | `public int getConstructionShedMonth()` |  |
| 7749 | 1 | `public double getConstructionShedPoints()` |  |
| 7752 | 4 | `public void acknowledgeConstructionShedding()` | The player has seen it. |

### PRIVATE INVESTMENT WITH NOWHERE TO GO (lines 7757-8208)

| line | len | member | says |
|---:|---:|---|---|
| 7777 | 3 | `public java.util.Set<String> getLandBlockedSectors()` |  |
| 7790 | 3 | `public java.util.Map<String, String> getLandBlockedNeeds()` | Sector key to the ground it asked for this month, for every sector in getLandBlockedSectors(). |
| 7795 | 5 | `private void blockOnLand(String sector, String needs)` | A sector waiting on ground, and what it needs: a land refusal's reason less its "no land - " (BusinessInvestment.landReason()). |
| 7810 | 3 | `public java.util.Set<String> getRefusedOnPrice()` |  |
| 7830 | 8 | `public boolean isPrivateInvestmentLandLocked()` |  |
| 7840 | 3 | `public void acknowledgeLandLock()` | The player has seen it. |
| 7847 | 3 | `public double getLastWriteOff()` |  |
| 7890 | 3 | `private void consider(BusinessInvestment.Decision decision, Investor payer)` | Applies the brake, then builds. |
| 7900 | 308 | `private void consider(BusinessInvestment.Decision decision, Investor payer, String label)` | more than one question a month. |

### THE LARGEST SLICE, WITHOUT COUNTING TO IT (0.7.54) (lines 8209-8656)

| line | len | member | says |
|---:|---:|---|---|
| 8347 | 3 | `private static double grownOver(double on, double carry)` | `on` grown by an order's carry; `on` itself where nothing is struck on it (a till that pays, under ON_ITS_BORROWING), so an endless carry never makes NaN of nothing. |
| 8358 | 4 | `public static int deskCallsMost(long quantity)` | The most times an order of this many may ask the bond desk: the countdown's slices, then doubling down, halving and halving again above the first slice that borrows, each at most once a bit of the order, and that slic... |
| 8371 | 4 | **type** `public record Afford(long quantity, boolean atPrime, double firstRate, int deskCalls, boolean unstaffed)` | What consider() decided of an order (0.7.54): the largest slice that carries its interest, 0 for none; whether any slice would have carried it at prime and its record, for the refusal; the rate at the whole order; how... |
| 8373 | 1 | `public Afford(long quantity, boolean atPrime, double firstRate, int deskCalls)` _(in Game.Afford)_ | ...for an order no staffing gate was asked of (OrderSearchCheck's count). |
| 8377 | 3 | `Afford sliceFor(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | Harnesses only (InvestCheck, 0.7.113; BuildCardCheck 11, 0.7.122): consider()'s answer to an order with `cash` in the till and `perUnitProfit` a building - the largest slice that carries the interest on its whole cost. |
| 8387 | 3 | `private boolean passesItsGates(BusinessInvestment.Decision decision, double cash, double perUnitProfit, long n)` | Whether n of the order pass every gate it was ordered under, asked of n itself just before buildFor() buys it (EVERY GATE, ASKED OF THE COUNT ITSELF; REV-ASH3's third look): no more than the planner asked for, the int... |
| 8392 | 6 | `private Afford largestSliceThatCarries(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` | The largest slice of the order that carries its interest, and that the planner's staffing gate passes (REV-ASH3's third look) - see THE LARGEST SLICE, WITHOUT COUNTING TO IT. |
| 8400 | 3 | `static long largestSlice(long quantity, java.util.function.LongPredicate passes)` | largestSlice() for a test with no first slice that borrows to look at: the countdown's slices, doubling down and halving. |
| 8422 | 41 | `static long largestSlice(long quantity, java.util.function.LongPredicate passes, java.util.function.LongSupplier borrowsFrom)` | The largest n from 1 to quantity that passes, 0 for none, found as THE LARGEST SLICE, WITHOUT COUNTING TO IT says: the countdown's first COUNTDOWN_SLICES, then doubling down, then halving - and, when the caller names ... |
| 8465 | 90 | **type** `private final class Slices` | One order's slices, each asked as the countdown asked it (until 0.7.54, consider()'s loop). |
| 8475 | 6 | `Slices(BusinessInvestment.Decision decision, double cash, double perUnitProfit)` _(in Game.Slices)_ | a count carried its interest and the planner's staffing gate refused it (REV-ASH3's third look) |
| 8483 | 4 | `long firstThatBorrows(long q)` _(in Game.Slices)_ | The first slice the till does not pay for, which largestSlice() looks at (OS1): one more than the largest whose cost the till covers, quantity + 1 when it covers the order, 0 under a ban (no slice that borrows is built). |
| 8489 | 21 | `boolean passes(long n)` _(in Game.Slices)_ | Whether n of them carry the interest on their whole cost (0.7.113); what failed at prime and the rate at the whole order are kept for the refusal. |
| 8518 | 6 | `boolean passesAll(long n)` _(in Game.Slices)_ | Whether n of them pass every gate the order was ordered under, each asked of n itself (REV-ASH3's third look): the interest on their whole cost and the money gate (passes()), then the planner's own staffing gate (Busi... |
| 8526 | 5 | `boolean carriesAtPrime(long n, double on)` _(in Game.Slices)_ | Whether n of them would carry the interest on `on` at prime and the sector's record - their whole cost since 0.7.113 (orderGate()), grown over the wait at that rate since BA1. |
| 8533 | 12 | `void askPrimeOfTheRest(long q)` _(in Game.Slices)_ | When none passes: whether any of the q slices would have carried it at prime - every slice to PRIME_SCAN_SLICES, the four that decide it past that, and under a ban the last the till pays for. |
| 8547 | 5 | `void askPrime(long n)` _(in Game.Slices)_ | Whether n of them would have carried it at prime, as the countdown asked it of a slice that failed. |
| 8553 | 1 | `Afford result(long quantity)` _(in Game.Slices)_ |  |
| 8557 | 1 | **type** `private record Judged(double rate, double tested, boolean askedDesk)` | The rate a slice is judged at: the loan's, and the one tested - a bond's blended with the bank's where one is cheaper and raises it all; and whether the bond desk was asked. |
| 8560 | 25 | `private Judged judged(String sector, double borrowed)` | ...for a slice of `sector`'s that borrows `borrowed`. |
| 8600 | 4 | `public boolean carriesItsWholeCost(String sector, BuildingsTemplate t, long n, double earns, double cost)` | Whether an order by `sector` costing `cost` and earning `earns` a month would carry the interest on its whole cost, as consider() asks each slice (ON ITS WHOLE COST, 0.7.113): it earns something, and at least PROFIT_O... |
| 8618 | 6 | **type** `public record InterestTest(double earns, double cost, double on, double carry, double rate, double real, do...` | carriesItsWholeCost()'s question with its figures (0.7.122, batch C1), for the build card's interest gate (BuildCard, INTEREST), so the card says what consider() would and works none of it out itself: what the order e... |
| 8622 | 1 | `public double needs()` _(in Game.InterestTest)_ | What it must earn a month to carry it: PROFIT_OVER_INTEREST times a month's interest (on the cost grown over the wait, BA1), the bar servicesItsOwnDebt() holds it to. |
| 8626 | 11 | `public InterestTest interestTest(String sector, BuildingsTemplate t, long n, double earns, double cost)` | ...for an order of `n` of `t` by `sector` costing `cost` and earning `earns` a month, its till and what it holds abroad paying first; the cost grown over that order's wait (BA1). |
| 8650 | 1 | `public ham.citybuildersim.sectors.SpreadPlanner.MoneyGate orderGate()` | The rule consider() tests orders by: ON_ITS_WHOLE_COST unless a check or a probe set another. |
| 8653 | 3 | `public void setOrderGate(ham.citybuildersim.sectors.SpreadPlanner.MoneyGate gate)` | A check's or a probe's: tests every order consider() weighs by another rule (the counterfactual); null puts the whole cost back. |

### THE LANDLORDS' MORTGAGES (0.7.11) (lines 8657-8783)

| line | len | member | says |
|---:|---:|---|---|
| 8714 | 3 | `private boolean buysOnMortgage(BusinessInvestment.Decision decision)` | True for an order bought on an insured mortgage: a residential building the landlords order. |
| 8719 | 4 | `public boolean buysOnMortgage(String sector, BuildingsTemplate t)` | Whether this sector buys this building on an insured mortgage: a landlord's home (0.7.11) - the rule consider() and financingOf() share. |
| 8740 | 4 | `private double orderCostOf(BusinessInvestment.Decision decision, long quantity)` | What consider() sizes an order of `quantity` at and raises its owners' money on: a landlord's home at the door's own price (doorPriceOf()), every other order at the planner's (BusinessInvestment.getCostOf()). |
| 8746 | 4 | `public double doorPriceOf(BuildingsTemplate t, long quantity)` | What buildFor() charges for `quantity` of these, as it reads them: the quote's total and the plot at its zone's price. |
| 8764 | 19 | `public double[] financingOf(String sector, BuildingsTemplate t)` | HOW ONE OF THESE WOULD BE PAID FOR (0.7.75, the sector statements' R4): consider()'s split of an order of one, read and never acted on - what it would cost (BusinessInvestment.getCostOf(); a landlord's home at the doo... |

### the lender's test for one home, for the build card (I13-L) (lines 8784-9031)

| line | len | member | says |
|---:|---:|---|---|
| 8787 | 2 | **type** `private record LenderReading(java.util.function.LongToDoubleFunction costOf, double insured, double tested,...` | What the lender reads for an order: what n cost, the insured rate and the real rate it is tested at, one's rent net of carrying it, and Mortgage.decide()'s answer. |
| 8791 | 5 | `private LenderReading lenderReads(BuildingsTemplate t, long quantity, double cash, double perUnitRent)` | The lender's reading of an order of `quantity` with `cash` in hand - the one call the landlords' order (considerOnMortgage()) and the build card (lenderTest()) both make, so they cannot disagree. |
| 8798 | 12 | `private LenderReading lenderReads(BuildingsTemplate t, long quantity, double cash, double perUnitRent, HousingMarket.Forecast f...` | ...on a forecast in hand (KT3), {@code perUnitRent} what one of the {@code quantity} lets for on it. |
| 8822 | 29 | **type** `public record LenderTest(double cost, double cash, double rent, double noi, double insured, double tested, ...` | THE LENDER'S TEST FOR ONE LANDLORD'S HOME (I13-L; the card's door, as interestTest() is the INTEREST gate's): its cost, the funds the landlord would put in (financingOf(): its till, its money abroad and what its owner... |
| 8826 | 1 | `public boolean passes()` _(in Game.LenderTest)_ | Whether the lender writes it (or the landlord's funds buy it outright). |
| 8829 | 1 | `public boolean outright()` _(in Game.LenderTest)_ | The landlord's own funds cover the whole cost: no lender to ask. |
| 8832 | 1 | `public boolean shortOfDown()` _(in Game.LenderTest)_ | Not even one: the funds do not put the down payment on it. |
| 8835 | 1 | `public double down()` _(in Game.LenderTest)_ | The down payment the lender asks of the landlord's own funds on this cost (Mortgage.ownFundsFor()). |
| 8838 | 1 | `public double loan()` _(in Game.LenderTest)_ | What the lender lends against it: the shortfall the funds leave, once the fee is paid (Mortgage.loanFor()); nothing outright. |
| 8841 | 1 | `public double payment()` _(in Game.LenderTest)_ | The monthly payment the test reads, on that loan with the premium added, the shortfall grown over the wait by the carry (BA1); nothing outright. |
| 8844 | 3 | `public double coverage()` _(in Game.LenderTest)_ | The rent's cover of that payment (net operating income over it), the figure the lender asks asks() of; NaN where it is not read - outright, or short of the down payment. |
| 8849 | 1 | `public double asks()` _(in Game.LenderTest)_ | What the lender asks of that cover: Mortgage.MORTGAGE_DEBT_COVERAGE. |
| 8853 | 5 | `public LenderTest lenderTest(String sector, BuildingsTemplate t)` | The lender's test for one of this landlord sector's homes, as the order would meet it now; null for a building the sector does not buy on a mortgage (buysOnMortgage()). |
| 8860 | 9 | `LenderTest lenderTest(String sector, BuildingsTemplate t, double rent, HousingMarket.Forecast forecast)` | ...on what one lets for and the housing forecast it was read on, in hand (KT3): what a draw that has just weighed the home hands it; no forecast off the typed market. |
| 8876 | 4 | `private boolean lendsOn(BusinessInvestment.Decision decision, double cash, double perUnitRent, long n, HousingMarket.Forecast f...` | Whether the landlords' n pass every gate they were ordered under, asked of n itself just before buildFor() buys them (EVERY GATE, ASKED OF THE COUNT ITSELF; REV-ASH3's third look): no more than the planner asked for, ... |
| 8889 | 109 | `private void considerOnMortgage(BusinessInvestment.Decision decision, String slot, double cash, double perUnitRent)` | The landlords' order, on a mortgage: the largest slice of it the landlord's own funds can put down on and the lender's test passes, of what the planner asked for (Mortgage.decide(), which halves since 0.7.54) - and th... |
| 9005 | 26 | `private String doorTrimmed(String refusal, long asked, long built, boolean mortgaged)` | The advisor's words for an order the door cut down (HN1): from what the planner asked, by the door's first no, to what was built - on a mortgage, or bought outright when the smaller order needed none (REV-HN1-1: "15% ... |

### a project's order at the door (FB15, HN1-B) (lines 9032-9126)

| line | len | member | says |
|---:|---:|---|---|
| 9035 | 18 | `private static Investor lenderWatched(Investor payer, boolean[] door)` | The payer, with its lender's no and its borrowing noted in `door` ({said no, borrowed}): consider() asks a smaller order again only after the lender's no. |
| 9055 | 8 | `private static String projectRefusal(BusinessDebtManager credit, String sector)` | Which of canFundProject()'s refusals the lender's no to a project's order was, in its own order: the default point is read before the capital rule. |
| 9065 | 4 | `private static boolean halfMayPass(String refusal)` | Whether the lender's no lets half the order be asked again (REV-FB15): a ban, as a banned sector builds what its till buys, the bank's capital rule, and the large-exposure limit, which a smaller loan the firms have ro... |
| 9071 | 8 | `private static String projectDoorTrimmed(String refusal, long asked, boolean borrowed)` | The advisor's words for a project's order the door cut down (HN1-B): for the bank's capital or its large-exposure limit (REV-LE1), on a smaller loan or bought outright, or for a ban, bought outright. |
| 9088 | 3 | `public java.util.Set<String> getRefusedByLender()` |  |
| 9092 | 3 | `public java.util.Set<String> getHeldForDownPayment()` |  |
| 9105 | 21 | `private Investor mortgageInvestor(final String sector, final String[] refusal)` | One sector's cash and its insured-mortgage lender, as a payer: what sectorInvestor() does with its till, and a mortgage where that would borrow a loan. |

### THE PLANT'S MATERIAL, TO THE BUILDERS (0.7.8) (lines 9127-9214)

| line | len | member | says |
|---:|---:|---|---|
| 9165 | 2 | **type** `public record Salvage(String seller, String building, long buildings, double units, double price, double pa...` | One building type's material, sold this month: whose, how many buildings, the units, the price a unit, what the builders paid for what they could afford, the units they could not pay for, and which rule retired it. |
| 9169 | 1 | **type** `public record Retirement(String sector, long buildings, boolean distress, double plotPaid, double materialP...` | Actual retirement receipts before debt repayment, including plant with no saleable material (QR1); observed as paid, not reconstructed from closing cash. |
| 9173 | 1 | `public void watchRetirements(java.util.function.Consumer<Retirement> watch)` | A run's observer, not saved state: receives each completed retirement once, including zero receipts (QR1). |
| 9180 | 3 | `public java.util.List<Salvage> getSalvageThisMonth()` | Every sale of scrapped plant's material this month. |
| 9185 | 3 | `public double getSalvageThisMonth(String sector)` | What this sector's cash moved by on scrapped plant's material this month: paid out by the builders, received by the seller as a negative - signed like what it spent on premises, of which it is a part. |
| 9190 | 1 | `public double getSalvageUsedThisMonth()` | Units of material the builders drew from their salvage this month instead of buying. |
| 9193 | 21 | `private double sellMaterialToTheBuilders(BusinessInvestment.Decision decision, long scrapped, Investor seller, boolean distress)` |  |

### A BOND OR THE BANK, FOR A BUILDING (0.7.12) (lines 9215-9573)

| line | len | member | says |
|---:|---:|---|---|
| 9228 | 5 | `private BusinessDebtManager.Plan financeProject(String sector, double amount, double loanRate)` | How a building's borrowing would be financed now: a bond, the bank, or both. |
| 9245 | 4 | `public static String financingWords(BusinessDebtManager.Plan plan)` | THE ADVISOR'S WORDS FOR HOW A BUILDING WAS FINANCED (0.7.12): the bond and its coupon against the bank's rate when a bond was no dearer, and the bank's part beside it; the bank, and what the book would have cleared at... |
| 9250 | 20 | `private static String financingWords(BusinessDebtManager.Plan plan, MoneyText.Writer w)` |  |
| 9272 | 3 | `public static double grossedForFee(double purpose)` | The loan that hands `purpose` once its fee is kept back (0.7.12, round 5): the shortfall desk's gross-up (0.7.7), for a building's loan. |
| 9277 | 102 | `private Investor sectorInvestor(final String sector)` | Wraps one sector's cash and credit line as a payer. |
| 9388 | 1 | `public double getBankedClearedAtLoad()` |  |
| 9391 | 3 | `public ServicesManager getServicesManager()` | Read-only access for the utilities and construction screens. |
| 9413 | 27 | `public int getConstructionOutput()` | This month's effective construction output: the sector's capacity scaled by how well it is staffed and by what the roads will carry. |
| 9449 | 5 | `public int getConstructionOutputAtEveryPost()` | What the builders would do this month with every post offered, at the city's fill (0.7.17): the figure getConstructionOutput() was before the builders laid idle crews off. |
| 9456 | 6 | `public int getBuildingOutputAtEveryPost()` | ...and what that leaves for the sites after repairs with every post offered; fittings add a finite priority delay to the wait, not a permanent capacity loss (R1d). |
| 9464 | 4 | `private int buildingOutputAtEveryPostNow()` | getBuildingOutputAtEveryPost()'s figure, found as the city stands. |
| 9478 | 3 | `public double orderWaitOutput()` | The site output an order's wait is read at, for the interest on it (BA1; BusinessInvestment.carryOf(), THE INTEREST ON THE WAIT): the builders' output for the sites after the repairs, every post offered, plus the fore... |
| 9491 | 11 | `void strikeBuildersCrews()` | The builders strike the month's crews (0.7.17): the work ahead - the repairs of the city standing now and every point still owed on site after this month's advance - against what their depots would do with every post ... |
| 9514 | 5 | `public double getHousingMaintenancePoints()` | Construction points the housing stock consumes just standing there. |
| 9531 | 3 | `public double getMaintenancePoints()` | The same figure for EVERY category, which is what comes off the month. |
| 9568 | 5 | `public int getBuildingOutput()` | What is left of the month's output for the SITES. |

### THE FOREIGN CREWS (FC1; always on offer since FC2) (lines 9574-9661)

| line | len | member | says |
|---:|---:|---|---|
| 9592 | 4 | **type** `public record ForeignOffer(int points, double pricePerPoint, double excessShare, double exportPricePerPoint)` | What the foreign contractor puts into the sites this month, as it was offered before the advance: the points (a whole number, as the sites' output is), his price a point and the excess share in it - the price and shar... |
| 9603 | 4 | `public BuildingManager.OrderAbroad abroadOfOrder(BuildingsTemplate t, long n)` | The foreign crews' part of an order of {@code n} of {@code t} placed now (REV-FC2): its buildings past the threshold, their points and the share they go to the crews at (BuildingManager.abroadOfOrder(), on the order's... |
| 9620 | 13 | `public ForeignOffer foreignCrewsOffer()` | The contractor's month, offered: his book cut first to what is still owed on site (Construction.capForeignBook(); a cancelled order left it when it stopped, FC1b), the points the orders billed since the last offer han... |
| 9643 | 18 | `public void settleForeignCrews(ForeignOffer offer, double pastOwnMonth)` | The contractor's month settled, after the sites advanced: he built what the sites took past the city's own month (`pastOwnMonth`, the points built less the builders' site output), never more than he offered; his book ... |

### THE CHOICES THAT USE THE FOREIGN CREWS (FC2b, 2026-11-24) (lines 9662-10432)

| line | len | member | says |
|---:|---:|---|---|
| 9684 | 44 | `public void investorsHandAbroad()` | The businesses' choice, once a month, before the month's offer (SimulationEngine.simulateMonth(): so the offer prices the crews' load with any new site in it): each payer that is a sector (not the city, not the builde... |
| 9730 | 3 | `private static String abroadCount(double n)` | A count of buildings for the log: whole when it is, one place otherwise (a share of a stack is not always whole). |
| 9735 | 3 | `private static String abroadMonths(double months)` | A wait for the log: "12 months", or "never" for one that does not end. |
| 9740 | 7 | **type** `public record AbroadCard(boolean open, String why, String key, String building, double points, double pace,...` | The city's card for one of its sites (abroadPreview()): open with its figures, or not open with the reason in {@code why}; the months saved are endless when the wait at home is. |
| 9743 | 3 | `static AbroadCard closed(String why, String key, String building)` _(in Game.AbroadCard)_ | A card that is not open: the reason, the site's key and name, every figure nothing. |
| 9756 | 18 | `public AbroadCard abroadPreview(String key)` | The city's card for one of its sites (FC2b; the Construction screen): what handing the site to the foreign crews would take and bring, as handSiteAbroad() would strike it now. |
| 9776 | 4 | `private BuildingManager.AbroadTerms cityAbroadTerms(String key)` | The terms the city's share of a site would be handed on now (abroadPreview(), handSiteAbroad()): null for no stack or nothing to hand. |
| 9789 | 30 | `public String handSiteAbroad(String key)` | The city hands one of its sites to the foreign crews (FC2b), per building, as the player chooses it (Jerus: "if roads are causing the issues then you could pay more to get just roads fixed"): null once handed, else wh... |
| 9826 | 8 | `public void settleCrewsOnSites()` | The crews on the sites handed them, settled after the sites advanced (FC2b): the builders pay the foreign crews for the points they built this month on those sites (BuildingManager.getAbroadPointsBuilt(), getAbroadBil... |
| 9849 | 10 | `private void chargeFreight()` | THE RAILWAY'S MONTH, and the band it leaves behind. |
| 9871 | 3 | `double portsBill()` | The sea terminals' repairs, a month: their upkeep, the berths the city keeps as landlord, paid with transit's bill (TreasuryLine.TRANSIT); nothing with no terminal. |
| 9900 | 81 | `private void chargeBuildingMaintenance()` | The month's repairs: real estate pays, construction is paid, and the materials are actually consumed. |
| 9991 | 1 | `public double getCityMaintenancePaid()` |  |
| 9996 | 4 | `public long getConstructionMaterials()` |  |
| 10000 | 4 | `public double getInterestRate()` |  |
| 10004 | 3 | `public boolean isGraphsEnabled()` |  |
| 10007 | 3 | `public boolean isReportsEnabled()` |  |
| 10034 | 118 | `public int simulateMonths(int months)` | Runs up to {@code months} monthly cycles, stopping early only if a month throws (below). |
| 10154 | 29 | `private void captureSkipSnapshot(boolean atStart)` | One end of the fast-forward diff. |
| 10183 | 1 | `public boolean hasNewReceipt()` |  |
| 10184 | 1 | `public void clearReceipt()` |  |
| 10186 | 3 | `public double calculateTotalCost(BuildingsTemplate selected, int quantity)` |  |
| 10200 | 232 | **type** `public static final class BuildQuote` | Everything the build screen shows about an order, worked out ONCE. |
| 10288 | 7 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ |  |
| 10297 | 7 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the bitumen its paving takes, quoted (Markets.quote()), and the refiners' sales tax rate it is credited at (0.7.83). |
| 10306 | 9 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the foothill preparation an order carries (ET2): the sticker already holds prepCost, the money for prepPoints. |
| 10317 | 10 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the works a run's land needs on the city's ground (ET4): the sticker already holds worksCost, the money for worksPoints. |
| 10329 | 12 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the span of a long bridge (ET6): the sticker already holds bridgeCost, the money for bridgePoints. |
| 10343 | 50 | `BuildQuote(long quantity, double sticker, double materialsNeeded, double materialsInStock, Markets.Draw boughtIn, double plantP...` _(in Game.BuildQuote)_ | ...with the deep-water works of a floating platform or its well (DW1): the sticker already holds deepWaterCost, the money for deepWaterPoints. |
| 10400 | 4 | `BuildQuote withFitout(Fitout fit)` _(in Game.BuildQuote)_ |  |
| 10414 | 1 | `BuildQuote withAbroad(double[] work)` _(in Game.BuildQuote)_ |  |
| 10416 | 6 | `BuildQuote withAbroad(double points, double share, double pricePerPoint)` _(in Game.BuildQuote)_ |  |
| 10424 | 1 | `public Fitout fitout()` _(in Game.BuildQuote)_ | ...that equipment; null for a quote of no template's order (a shell's restart: its buildings keep their own). |
| 10427 | 1 | `public double boughtInCost()` _(in Game.BuildQuote)_ | What had to be bought beyond the yard - the plant's and the world's together. |
| 10430 | 1 | `public double unitsBeyondYard()` _(in Game.BuildQuote)_ | The material units the crews will draw beyond the yard, which the allowance was priced on. |

### THE BUILDERS' PRICE (0.7.19) (lines 10433-10837)

| line | len | member | says |
|---:|---:|---|---|
| 10489 | 5 | `private String ownerOfOrder(BuildingsTemplate t)` | Who ordered a building of this kind, for a save that did not say (OLD CONTRACTS): its sector; retail for the bank's branch, as it pays for them (BusinessInvestment.planBank()); the city for the rest. |
| 10503 | 6 | `private double recoveredOnOldContract(String payer, BuildingsTemplate t)` | ...and the share of the tax on it that owner gets back, for the same save (revised 0.7.19): on the tax a building of it carries at today's price (EconomyManager.taxRecoveredShare()). |
| 10523 | 18 | `private double depotWageBillPerPoint(boolean today)` | A Construction Depot's posts - the builders' own job mix - at today's wages or at the founding ladder (PayTier, in today's unit), over the points it makes. |
| 10543 | 3 | `private double buildersSalesRate()` | The builders' sales tax rate, and the materials plant's: the two the quote is grossed up and credited at. |
| 10546 | 3 | `private double plantSalesRate()` |  |
| 10557 | 5 | `private double billableMaterial(double salvageCost, double plantCost, double importCost)` | What a draw of material cost the builders, as they bill it on (0.7.19): the salvage at what they paid for it, the plant's net of the credit they claim on it, the world's at its landed cost (its tax is charged and cred... |
| 10573 | 6 | `public BuildQuote quoteBuild(BuildingsTemplate selected, long quantity)` | THE INVOICE. |
| 10581 | 3 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds)` | ...against a yard holding `yardHolds` units (0.7.40): an order in a run, priced on the yard the orders before it leave (buildRunInvoice()). |
| 10586 | 3 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead)` | ...and with `bitumenAhead` tonnes of the refiners' bitumen taken by the orders before it in a run (0.7.83; drawBitumen()). |
| 10591 | 4 | **type** `private record GroundAhead(double ground, double works, double runs, double prepared, java.util.Map<Integer...` | What the orders before one in a run have taken of the ground (ET2): their square feet, the part of it works's (and, ET4, the part runs'), and the foothill their orders prepare (buildRunInvoice()); and (FC1) the points... |
| 10593 | 1 | `GroundAhead(double ground, double works, double runs, double prepared)` _(in Game.GroundAhead)_ |  |
| 10599 | 4 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead, GroundAhead ahead)` | ...and with the ground the orders before it in a run take (ET2): the foothill it prepares is what placing it after them would ask. |
| 10610 | 3 | `public BuildQuote quoteBuildOn(BuildingsTemplate selected, long quantity, int asked)` | What an order for a landmass costs (ET5): the quote of a sea terminal ordered for `asked` - Landmasses.CHOSEN (the card's pick, else the rule), RULE or an id - priced on that landmass's pad and the room it stands on, ... |
| 10614 | 76 | `private BuildQuote quoteBuild(BuildingsTemplate selected, long quantity, long yardHolds, double bitumenAhead, GroundAhead ahead...` |  |
| 10703 | 10 | `private double[] abroadWork(BuildingManager.OrderAbroad abroad, Fitout fit, long quantity, double prepPoints, double worksPoint...` | An order's work abroad as its quote hands it (REV-FC2, the second review): its buildings' points past the threshold (BuildingManager.abroadOfOrder()) and the same share of its preparation, works, bridge and deep water... |
| 10715 | 4 | `private static double pointsEach(BuildingsTemplate t, BuildQuote quote)` | One building's construction points as an order's quote froze them (R1e): its fitout's, the template's own without one. |
| 10724 | 3 | `private static double leftOffPoints(Fitout fit, long quantity)` | The work an order of `quantity` with this fitout does not owe (R1e): its pieces' left off, negative, as the extra points the waits take beside a pad's preparation (BuildingManager.orderPoints()); 0, to add nothing, fo... |
| 10733 | 4 | `private BuildingsTemplate preparationAnchor()` | The House the foothill's preparation is priced on (ET2; SitePreparation): the template named "House", with points to build it and a founding price. |
| 10742 | 5 | `public double preparationPoints(double sqFt)` | Construction points to prepare `sqFt` square feet of foothill: SitePreparation's dollars a m2 over the House's founding cash cost a point, so the points move with nothing but the work. |
| 10753 | 4 | `public double preparationCost(double points)` | What those points cost the builders' customer, before the builders' tax: the builders' price for house work today - the House's non-material cost over its points (BuildingManager.nonMaterialCost()) - so it keeps up wi... |
| 10767 | 5 | `private void notePreparation(BuildQuote quote)` |  |
| 10774 | 1 | `public int preparationOrders()` | How many orders carried a foothill preparation over this game's life: counted from this game's start, not saved. |
| 10777 | 1 | `public double preparationPointsBilled()` | ...the construction points they owed. |
| 10780 | 1 | `public double preparationMoneyBilled()` | ...and their money, before the builders' tax. |
| 10783 | 1 | **type** `private record RunWorksNeed(double sqFt, double points, double cost, double[] mix)` | What a run's order needs built on the city's slopes (ET4): the land priced, the construction points, their money before the builders' tax, and the shares of {flat, foothill, steep, very steep} they were priced at. |
| 10793 | 14 | `private RunWorksNeed runWorksFor(BuildingsTemplate run, long quantity)` | The cuts, viaducts and tunnels a highway or a railway order needs (ET4; RunWorks, spec-earth2-terrain 4.3): the run's land times the works a m2 needs at the city's own mix of dry ground (RunWorks.usdPerM2OfMix(): the ... |
| 10809 | 4 | `public double runWorksCost(BuildingsTemplate run, long quantity)` | What the cuts, viaducts and tunnels of an order of these would cost, before the builders' tax (runWorksFor()); 0 for every order but a run's on a city with ground above flat. |
| 10823 | 5 | `private void noteRunWorks(BuildQuote quote)` |  |
| 10830 | 1 | `public int runWorksOrders()` | How many orders carried the works of a run over a city's slopes over this game's life: counted from this game's start, not saved. |
| 10833 | 1 | `public double runWorksPointsBilled()` | ...the construction points they owed. |
| 10836 | 1 | `public double runWorksMoneyBilled()` | ...and their money, before the builders' tax. |

### BITUMEN FOR THE PAVING (0.7.83, batch O6; docs/studies/spec-oil.md 2.5) (lines 10838-11130)

| line | len | member | says |
|---:|---:|---|---|
| 10864 | 6 | `public double bitumenFor(BuildingsTemplate t)` | Tonnes of bitumen one of these takes (0.7.83): a road - INFRASTRUCTURE with road capacity - past a Gravel Road's material, its surface's tonnes at BITUMEN_BINDER_SHARE; none for anything else, and none in a catalogue ... |
| 10872 | 3 | `public double bitumenForPaving()` | ...and one gravel road paved (0.7.83): a Paved Road's less a Gravel Road's, which is a Paved Road's - the bed has none. |
| 10877 | 3 | `private double refinersSalesRate()` | The refiners' sales tax rate: the builders' credit on the bitumen they buy from them (0.7.83). |
| 10884 | 1 | `public double getBitumenTonnes()` |  |
| 10885 | 1 | `public double getBitumenCost()` |  |
| 10886 | 1 | `public double getBitumenImported()` |  |
| 10895 | 8 | `public Markets.Draw drawBitumen(double tonnes)` | Draws an order's bitumen (0.7.83): the builders buy it as they buy the material beyond the yard (drawMaterials()), off the refiners' tanks and the rest from the world (Markets.draw()), booked in their ledger and bille... |
| 10913 | 8 | `public double quoteMonths(BuildingsTemplate template, long quantity)` | Months an order would take to finish (0.7.17): the wait every planner reads for its lead time and order size - BuildingManager.waitFor(), the order's points over the share of the site output it would get beside everyt... |
| 10930 | 5 | `public double onSiteMonths(BuildingsTemplate template)` | Months what is on site of one building would take to finish (0.7.20): the same wait at the same output as quoteMonths(), with no order added - BuildingManager.waitOnSite(). |
| 10942 | 4 | `public BuildingManager.Plan sitesPlan()` | The month's crews site by site as the month's advance takes them (ASH1): the city's crews at the builders' output and the foreign contractor's month as last settled (Construction.getForeignPointsThisMonth(), a saved r... |
| 10962 | 15 | `public double sitePaceMonths(String key, BuildingManager.Plan plan)` | ASH1 finding 8: months a site's points still owed take at this month's pace, with its own PW2 floor (REV-SW3), not the rule's wait (siteMonths(): its points over its weight's share with every other site held at its sh... |
| 10979 | 4 | `private double abroadWorkOf(String key)` | The foreign crews' month on the part of a site handed to them, as BuildingManager.advanceConstruction() builds it: the least of what is owed abroad and their pace; 0 with none handed. |
| 10985 | 1 | `public double sitePaceMonths(String key)` | ...at this month's plan of the sites (sitesPlan()); a reader of many sites strikes the plan once and passes it. |
| 10988 | 3 | `public double onSitePaceMonths(BuildingsTemplate template, BuildingManager.Plan plan)` | ...a building's site, by its key; 0 for none. |
| 10993 | 1 | `public double onSitePaceMonths(BuildingsTemplate template)` | ...at this month's plan of the sites. |
| 10996 | 1 | **type** `public enum SiteProgress` | How a site stands in this month's plan of the sites: built on, waiting while the order gives the crews the rule would give it to a site ahead, or given no crews at all. |
| 10999 | 1 | **type** `public record SiteLeft(SiteProgress progress, double months)` | A site's standing and its months left (sitePaceMonths()), the pair a screen's line on a site reads. |
| 11011 | 7 | `public SiteLeft siteLeft(String key, BuildingManager.Plan plan)` | A site's standing this month and its months left, decided on the month's plan as the advance takes it (sitesPlan(): the city's crews and the foreign contractor's month), so a site his crews build is built on whatever ... |
| 11031 | 4 | `public double siteMonths(String key)` | ONE WAIT FOR A SITE (0.7.22, after the docs pass): months a site on site would take at today's queue - a stack's by its key, or a demolition's - at the output the quote reads. |
| 11044 | 3 | `public double quoteCityMonths(BuildingsTemplate template, long quantity)` | ...and what a city order of n of these would wait if placed now (0.7.22, after the docs pass): quoteMonths() exactly with no order set and no rush on its site; otherwise where the order would land in the player's orde... |
| 11049 | 4 | `public double quoteCityMonths(BuildingsTemplate template, long quantity, double extraPoints)` | ...with `extraPoints` more owed on its site than its buildings' own (ET2: a foothill pad's preparation, BuildQuote.prepPoints); quoteCityMonths() exactly for none. |
| 11080 | 22 | `Markets.Draw drawMaterials(double units, boolean yardFirst)` | Package-private since SQ1b: BuildingStackCheck draws through it yard first, as the month's maintenance does, which nothing public reaches. |
| 11113 | 9 | `public void drawSiteMaterials(double units)` | The month's draw for the sites: what the work the crews just delivered was owed in material, summed by BuildingManager.advanceConstruction() over every stack in proportion to the points it advanced. |

### MATERIAL AT THE PRICE WHEN IT IS USED (0.7.19) (lines 11131-11224)

| line | len | member | says |
|---:|---:|---|---|
| 11161 | 31 | `public void settleSiteContracts(java.util.List<BuildingsStacks.Due> dues)` | Settles the month's site work with the owners who ordered it. |
| 11198 | 7 | `private double deliverYardToSites(BuildingsTemplate template, double needed)` | The yard's share of a new order, delivered to the sites the day it is placed - the units the quote priced as free (see quoteBuild), taken off what the sites still owe so the monthly draws buy only the rest. |
| 11221 | 3 | `public void recogniseSiteWork(double earned, double pointsBuilt, double pointsAvailable)` | ...and the work those sites delivered is recognised in the same breath, into the same ledger. |

### THE PLAYER'S HAND ON THE QUEUE (0.7.22) (lines 11225-11698)

| line | len | member | says |
|---:|---:|---|---|
| 11258 | 3 | `public boolean isCitysToDemolish(BuildingsTemplate t)` | What can be demolished as the city's own: a building nobody in the private sector owns - but not the bank's branch, which retail paid for and the bank closes by its own rule (closeBranches()). |
| 11263 | 3 | `public boolean isBuyOutable(BuildingsTemplate t)` | What the city may buy out and demolish: a building a sector owns. |
| 11272 | 7 | **type** `public record DemolitionQuote(BuildingsTemplate template, long buildings, double points, BuildQuote price, ...` | A demolition, priced and laid out BEFORE the player commits: its work, its price, what it closes, what comes back and when. |
| 11277 | 1 | `public double salvageProceeds()` _(in Game.DemolitionQuote)_ | What the builders would pay for the material today, for as much as their cash covers. |
| 11281 | 8 | **type** `public record BuyOutQuote(DemolitionQuote demolition, String sector, double buildingValue, double ground, d...` | A buy-out, priced: the compensation, part by part, and the demolition after it. |
| 11285 | 1 | `public double compensation()` _(in Game.BuyOutQuote)_ | What the owner is paid. |
| 11287 | 1 | `public double total()` _(in Game.BuyOutQuote)_ | ...and what it all costs the city, the demolition included. |
| 11300 | 10 | `private BuildQuote demolitionPrice(BuildingsTemplate t, double workPoints, double points, double months)` | D. |
| 11312 | 29 | `public DemolitionQuote quoteDemolition(BuildingsTemplate t, long n)` | What demolishing n standing buildings of this kind would do and cost. |
| 11343 | 16 | `public DemolitionQuote quoteShellDemolition(ConstructionControl.Shell shell)` | A shell's demolition: DEMOLITION_SHARE of the work it holds, SALVAGE_SHARE of the material it drew to salvage (since 0.7.106; all of it until then), its ground. |
| 11361 | 4 | `private double demolitionMonths(BuildingsTemplate t, long n, double points)` | Months a demolition of these points would take at today's queue, at the output the quote reads. |
| 11374 | 16 | `public BuyOutQuote quoteBuyOut(BuildingsTemplate t, long n)` | E. |
| 11395 | 1 | `public String getLastHandRefusal()` |  |
| 11398 | 18 | `public boolean demolish(BuildingsTemplate t, long n)` | D. |
| 11418 | 42 | `public boolean buyOutAndDemolish(BuildingsTemplate t, long n)` | E. |
| 11462 | 23 | `public long demolishable(BuildingsTemplate t)` | How many of this kind stand that no demolition has been ordered for - nor, a gravel road, its paving (0.7.70). |
| 11490 | 3 | `public long standingToDemolish(BuildingsTemplate t)` | How many of a kind stand and are not already coming down: the count demolishable() takes its share of (UX23: the "of 18" in "17 of 18 can go"). |
| 11499 | 5 | `public String demolishHeldBack(BuildingsTemplate t)` | Why fewer of a kind can go than stand, in the model's words (UX23): LAST_DEPOT_WORDS for the builders' last depot (PT1-M4), and the port's own, "it is the port that links Island 2" (ET5 D11); null where none is held b... |
| 11506 | 6 | `private String linkingWords(BuildingsTemplate t, long n)` | Why a port cannot be demolished, if it is the one that links a landmass (ET5 D11): "it is the port that links Island 2"; null when it is not. |
| 11514 | 4 | `private boolean isBuildersDepot(BuildingsTemplate t)` | Whether this template is a builders' depot: owned by Construction and making building work. |
| 11524 | 10 | `private long otherBuildersDepotsStanding(BuildingsTemplate t)` | How many builders' yards and depots of any other Construction template stand and are not closing: one bought out and ordered demolished this month still stands until the month starts (closeDemolished()), and counting ... |
| 11536 | 17 | `private void placeDemolition(DemolitionQuote q, String from, double groundPaid)` | The demolition order every path shares: paid as a building order is, and the site put up, its buildings to close as the month starts (closeDemolished()). |
| 11564 | 13 | `private void closeDemolished()` | D. |
| 11579 | 24 | `public boolean demolishShell(int templateId)` | C. |
| 11611 | 20 | `public BuildQuote quoteRestart(ConstructionControl.Shell shell)` | C. |
| 11637 | 11 | `private static double shellPoints(ConstructionControl.Shell shell, BuildingsTemplate t)` | The points a shell's buildings take before any progress (R1e): those its orders fitted out (Shell.lots) at their fitout's, the rest at the template's; its buildings times the template's points, to the bit, with no lot... |
| 11650 | 10 | `private double shellValue(ConstructionControl.Shell shell, BuildingsTemplate t)` | ...and their work's non-material price today, before progress and scarcity: each at its fitout's (BuildingManager.nonMaterialCost()). |
| 11662 | 4 | `private double restartMonths(BuildingsTemplate t, long n, double pointsLeft, double ownPoints)` | A restart's wait, by the one wait (BuildingManager.restartWait()). |
| 11668 | 30 | `public boolean restartShell(int templateId)` | C. |

### F. PAVE: A GRAVEL ROAD UPGRADED TO A PAVED ROAD (0.7.70; ConstructionControl, F) (lines 11699-11877)

| line | len | member | says |
|---:|---:|---|---|
| 11702 | 1 | `private BuildingsTemplate paveFrom()` | The road the city can pave and the road it becomes, as this city's catalogue has them; null for one it has not. |
| 11703 | 1 | `private BuildingsTemplate paveTo()` |  |
| 11706 | 6 | `public long paveable()` | Gravel roads the city could pave now: standing, not ordered demolished, and not already being paved. |
| 11714 | 1 | `public long pavingNow()` | Gravel roads being paved now: their Paved Roads on site, the gravel roads still standing and carrying traffic. |
| 11717 | 4 | `public boolean isPavingSite(String key)` | Whether a site is the Paved Road site with paving on it, which is not stopped (ConstructionControl, F). |
| 11736 | 18 | `public BuildQuote quotePave(long n)` | F. |
| 11767 | 30 | `public boolean paveRoads(long n)` | F. |
| 11799 | 13 | `public boolean cancelSite(String key, boolean cancel)` | C. |
| 11820 | 8 | `public double[] cancelRefundNow(String key)` | C. |
| 11830 | 10 | `public boolean rushSite(String key, boolean on)` | B. |
| 11842 | 11 | `public boolean moveSite(String key, int by)` | A. |
| 11855 | 5 | `public void resetSiteOrder()` | A. |
| 11868 | 9 | `public double[] rushPreview(String key)` | B. |

### in the month (lines 11878-12186)

| line | len | member | says |
|---:|---:|---|---|
| 11887 | 1 | `public ConstructionControl.Events getControlThisMonth()` |  |
| 11888 | 1 | `public double getOvertimePaidThisMonth()` |  |
| 11889 | 1 | `public double getDemolitionSalvageThisMonth()` |  |
| 11896 | 91 | `public void settleConstructionControl(ConstructionControl.Events ev)` | Settles the month's events of THE PLAYER'S HAND ON THE QUEUE. |
| 11989 | 14 | `private double[] overtimeWagesByType(double premium)` | The overtime's wages by job type: the premium in the mix of a Construction Depot's posts at today's wages - the bill the premium was struck on (depotWageBillPerPoint()). |
| 12023 | 159 | `private void processBuildOrder(BuildingsTemplate selected, long quantity, boolean noConstruction, int landmass)` | them, and charge nothing for the construction. |
| 12185 | 1 | **type** `public enum BuildResult` |  |

### HALF THE PRACTICE, BEFORE THE DOORS OPEN (2026-09-12) (lines 12187-12506)

| line | len | member | says |
|---:|---:|---|---|
| 12202 | 4 | `public double licencesNeededFor(BuildingsTemplate template, long quantity)` | Spare licences the city holds against what this order would need staffed. |
| 12208 | 4 | `public double licencesNeededFor(NewUnit unit, long quantity)` | ...for one new building already resolved (QN1): its own licensed posts. |
| 12220 | 5 | `public boolean hasLicencesFor(BuildingsTemplate template, long quantity)` | Can the city staff the core of this building's practice? |
| 12238 | 1 | `public long minesCommitted()` | Mines standing, being built, or already ordered. |
| 12241 | 1 | `public long wellsCommitted()` | ...and the Oil Wells standing, being built or ordered (0.7.62): one an oil site - since 0.7.91 the land wells and the platforms' wells. |
| 12244 | 1 | `public long landWellsCommitted()` | The land wells standing, being built or ordered (0.7.91): what the dry sites are counted against - every oil well until the platforms' came. |
| 12247 | 1 | `public long platformWellsCommitted()` | ...and the platforms' wells (0.7.91): what the platforms' slots are counted against. |
| 12250 | 12 | `private long committedWhere(java.util.function.Predicate<BuildingsTemplate> which)` | The buildings `which` picks, standing, on site or ordered. |
| 12272 | 3 | `public long committedOn(Resource r)` | The buildings that stand on a resource's sites - standing, on site or ordered (0.7.62): every template whose site is the resource's (siteOf()) - and since 0.7.91 not an offshore platform's jacket, which stands on its ... |
| 12282 | 3 | `public long committedOn(Resource r, Deposit.FieldType type)` | ...and the sites taken by the buildings that stand on one type of the resource's fields (0.7.110, batch I1; spec-materials 2.4): `type` null counts those on ANY - the Iron Mine's until batch I5, none of iron's since (... |
| 12294 | 12 | `public java.util.List<LandManager.Claim> claimsOn(Resource r)` | The works standing on a resource's sites, by template (0.7.124, batch I5; spec-materials 2.4): each one's type (null for ANY), the sites it takes and how many stand, are on site or ordered - the standing claims LandMa... |
| 12315 | 3 | `static boolean packs(BuildingsTemplate t)` | Whether an order for this building is placed on the city's fields by packing (0.7.124, batch I5): a works on the sites of a resource whose fields have types (Resource.hasTypes() - iron, and coal, stone and copper sinc... |
| 12319 | 15 | `private long committedOn(Resource r, Deposit.FieldType type, boolean everyType)` |  |
| 12343 | 10 | `public long committedFor(BuildingsTemplate t)` | What an order for this building is counted against its sites with (0.7.91, batch O10): a land well the land wells, a platform's well the platforms' wells, a platform's jacket the jackets on site (those standing have t... |
| 12365 | 3 | `public static Resource siteOf(BuildingsTemplate t)` | The resource whose sites a building stands on (0.7.62): iron for an Iron Mine, oil for an Oil Well; null for anything else. |
| 12376 | 3 | `public static boolean standsAnywhere(BuildingsTemplate t)` | Whether a building is a works that may stand on any ground (ET2, spec-earth2-terrain 3.2 and 4.4): every template with a site (siteOf()) - the mines, the quarries, the wells and the platforms, a pit and its benches be... |
| 12388 | 5 | `public static boolean isRun(BuildingsTemplate t)` | Whether a building is a run (ET4, spec-earth2-terrain 4.3): a highway or a railway line, laid in a line across the land - the Elevated Highway, and the rail TRACK (the Rail Spur, the Freight Line), not the Rail Termin... |
| 12395 | 3 | `public static LandManager.Use groundUse(BuildingsTemplate t)` | What a template's ground is used for (ET4): a works's if it stands anywhere (standsAnywhere()), a run's if it is a highway or a railway line (isRun()), a building's otherwise. |
| 12405 | 5 | `void pushLandByRelief()` | Hands the books the land office's classes of ground (ET3, spec-earth2-terrain 5.3): the prices of a square foot of foothill and of steep ground (flat's is the land's price, pushed beside it), whether the city owns onl... |
| 12412 | 4 | `private void pushLandUse()` | ...and the ground in use alone, as the month closes (the buildings its orders put up included), the prices staying the ones the month began with. |
| 12435 | 3 | `public boolean hasDepositFor(BuildingsTemplate template, long quantity)` | Whether this order can go ahead on the ore the city owns. |
| 12445 | 14 | `private boolean hasDepositFor(BuildingsTemplate template, long quantity, long before, java.util.List<LandManager.Claim> ahead)` | ...with `before` more on the same sites already put on site by the orders ahead of it in a run (0.7.40, buildRunAhead()) - and since 0.7.124 a packed works with `ahead`, the claims those orders make on its resource's ... |
| 12468 | 9 | `public double remainingFor(BuildingsTemplate template)` | What is left in the ground for a building that stands on a resource's sites (siteOf()): its resource's remainder - and since 0.7.93 (THE TWO OIL POOLS, LandManager) a land well's the ground pool's, a platform's jacket... |
| 12493 | 13 | `public long sitesFor(BuildingsTemplate template)` | The sites the city owns that a building may stand on (0.7.84, batch O7; spec-oil 2.6): its resource's sites (siteOf()) - and for a land well (sectors.Oil.isLandWell()) only the dry ones, a field whose centre is on lan... |

### THE FRESH WATER LIMIT AND THE COAST (0.7.59, batch J2; spec-land 2.3) (lines 12507-12576)

| line | len | member | says |
|---:|---:|---|---|
| 12532 | 3 | `public double getFreshRights()` | The city's water rights, units a month (see THE FRESH WATER LIMIT AND THE COAST). |
| 12540 | 1 | `public WaterSettled getWaterSettled()` | The city's water as its last month settled it. |
| 12543 | 1 | `void settleWater()` | Strikes it of the services as they stand: the month, once they have settled, and an older save's load; harnesses that strike the services by hand. |
| 12546 | 3 | `void setFreshRights(double units)` | Harnesses and the load only: sets the rights, never below nothing. |
| 12551 | 3 | `public double getFreshCap()` | The fresh water limit, units a month: what the owned lakes and river yield plus the rights. |
| 12563 | 8 | `double derivedFreshRights()` | The rights an older save is given (spec-land 2.9): the fresh plants' nameplate standing less what the city's lakes and river yield, never below nothing - raised by the last unit in the last place when the limit they m... |
| 12573 | 3 | `public boolean hasCoastFor(BuildingsTemplate template, long quantity)` | Whether this order can stand on the city's coast: true for everything but a desalination plant and a sea terminal (0.7.86), which need owned sea. |

### THE PORT'S LANDMASS (ET5, 2026-10-25; the ET5 design, D10) (lines 12577-12595)

| line | len | member | says |
|---:|---:|---|---|
| 12588 | 7 | `public boolean hasCoastFor(BuildingsTemplate template, long quantity, int asked)` | Whether this order can stand on the city's coast, on the landmass asked for (Landmasses.CHOSEN, RULE or an id). |

### THE HYDRO STATION'S RIVER (HY1, 2026-10-26; docs/queue/HY1-notes.md 1.2 and 1.3) (lines 12596-12622)

| line | len | member | says |
|---:|---:|---|---|
| 12606 | 3 | `public long hydroSlots(BuildingsTemplate t)` | How many stations of this template the city's linked hydro sites hold in all (HydroSites.slots()); 0 for a template that is not a hydro station. |
| 12611 | 1 | `public long hydroCommitted()` | The hydro stations standing, on site or ordered: what the slots are counted against. |
| 12614 | 3 | `public long hydroSlotsFree(BuildingsTemplate t)` | The slots left for this template: the slots less the stations committed, never below nothing - a site lost never stops a station standing, it only holds new orders. |
| 12619 | 3 | `public boolean hasRiverFor(BuildingsTemplate t, long n)` | Whether this order has a river: true for every building but a hydro station, whose order of n needs n slots free. |

### THE STEAM PLANTS' COOLING WATER (PW2, 2026-11-23; spec-electricity 2.3; BuildingsTemplate, THE COOLING WATER) (lines 12623-12635)

| line | len | member | says |
|---:|---:|---|---|
| 12632 | 3 | `public boolean hasCoolingFor(BuildingsTemplate t)` | Whether this order has water to cool it: true for every building but a steam plant, which needs owned sea, lake or river. |

### THE LONG BRIDGES' CROSSING (ET6, 2026-10-26; BridgeSurvey, BridgeWorks, Bridges) (lines 12636-12770)

| line | len | member | says |
|---:|---:|---|---|
| 12654 | 1 | **type** `public record BridgeSpan(double lengthM, double usd, double points, double cost)` | What a long bridge order's span is: the crossing's length (metres, one bridge's), the span's dollars at the founding for the whole order, the construction points that is, and their money before the builders' tax, at t... |
| 12673 | 5 | `public void setBridgeGroundForTest(BridgeSurvey.Ground ground)` | Harnesses only: hands the survey a ground of the harness's making in place of the World and the land (null restores the real one), so that a crossing can be made to exist where the map holds none. |
| 12684 | 16 | `BridgeSurvey.Ground bridgeGround()` | The ground a survey reads now, the kept surveys' key checked first: when the landmasses' version, the land's stamp, the CityLand or the harness's ground has moved, every kept survey and the kept seed tiles are dropped. |
| 12702 | 7 | `public java.util.List<Landmasses.Row> bridgeChoices(BuildingsTemplate t)` | The landmasses the card offers a bridge to be ordered toward: those the city owns but home, and home alone where it owns no other; empty for a building that is no bridge. |
| 12711 | 3 | `public void chooseBridgeLandmass(BuildingsTemplate t, int landmass)` | The card's pick of the far landmass for the next order of this bridge (ONE order's: spent by it, forgotten at the month's settle); a pick that is not among the choices is passed over by the rule. |
| 12716 | 9 | `public int bridgeLandmass(BuildingsTemplate t)` | The landmass this bridge's order is for now: the card's pick if it is among the choices, else the rule - the first landmass no port links, else the first that is not home, else home. |
| 12732 | 11 | `public BridgeSurvey.Result bridgeSurvey(BuildingsTemplate t)` | The crossing this bridge's next order would be built over (BridgeSurvey): the shortest chain of fresh or shallow water from the city's own dry ground on the far landmass to its own buildable ground on a linked one, or... |
| 12745 | 5 | `public boolean hasBridgeFor(BuildingsTemplate t, long n)` | Whether this order has a crossing: true for every building but a bridge, whose order needs the survey to find one (before land and money: no bond for an impossible bridge). |
| 12757 | 3 | `public BridgeSpan bridgeSpan(BuildingsTemplate t, int quantity)` | What the span of an order of these costs (BridgeWorks): the surveyed crossing's dollars for each bridge of the order, as construction points at the template's own founding price a point, and their money at the builder... |
| 12761 | 9 | `private BridgeSpan bridgeWorksFor(BuildingsTemplate t, long quantity)` |  |

### DEEP WATER'S WORKS (DW1, 2026-10-31; sectors.Oil's DEEP WATER) (lines 12771-13201)

| line | len | member | says |
|---:|---:|---|---|
| 12782 | 1 | **type** `public record DeepWater(double depthM, double factor, double points, double cost)` | What the deep-water works of an order are: the sea the first unit stands in (metres), the price factor against a jacket's, the construction points of the premium, and their money before the builders' tax at the builde... |
| 12790 | 5 | `public DeepWater deepWater(BuildingsTemplate t, long quantity)` | The deep-water works of an order of these: (factor - 1) times the template's construction points for each unit, their money at the builders' price a point today (the template's non-material cost over its points, so it... |
| 12796 | 5 | `private DeepWater deepWaterAt(BuildingsTemplate t, long quantity, double depthM, double factor)` |  |
| 12803 | 1 | `public Bridges getBridges()` | The city's long bridges (ET6): each one built or building, where it runs and whether it stands. |
| 12809 | 19 | `private Bridges.Stock bridgeStock()` | What Bridges reads of the buildings (ET6): the counts of each bridge's template - standing, on site, stopped. |
| 12834 | 7 | `private int islandPortLandmass(BuildingsTemplate t, int asked)` | The landmass a sea terminal's order stands on when it is an island no port links (so that it takes that island's own room, not the linked pool's), else Landmasses.NO_LANDMASS: for every other building, for a city on o... |
| 12843 | 4 | `private int portLandmassOf(BuildingsTemplate t, int asked)` | The landmass a sea terminal's order stands on, linked or not: home for a city on one landmass; NO_LANDMASS for a building that is no sea terminal or when none will do. |
| 12849 | 3 | `public void choosePortLandmass(BuildingsTemplate t, int landmass)` | The card's pick of a landmass for the next order of this sea terminal (ONE order's: spent by it, forgotten at the month's settle); the order then stands there if the city owns shore on it (hasCoastFor()). |
| 12854 | 3 | `public java.util.List<Landmasses.Row> portLandmassChoices(BuildingsTemplate t)` | The landmasses the card offers a sea terminal: those the city owns shore on, home first; empty for a building that is no sea terminal and for a city on one landmass. |
| 12859 | 3 | `public double freeGroundFor(BuildingsTemplate t)` | The ground this building's order has to stand on, square feet: an island's room for a sea terminal ordered for an island no port links, else what its sector may build on (LandManager.freeFor()). |
| 12864 | 5 | `public double freeGroundFor(BuildingsTemplate t, int asked)` | ...for the landmass asked (Landmasses.CHOSEN, RULE or an id): the room an order placed there stands on, as quoteBuildOn() reads it. |
| 12875 | 3 | `public boolean isIslandPortOrder(BuildingsTemplate t)` | Whether this building's next order is a sea terminal for an island no port links (ET5): the order that takes that island's own room (freeGroundFor()), not the linked pool's, and that the not-enough-land page measures so. |
| 12884 | 14 | `public java.util.List<CityMap.BridgeRun> getBridgePicture()` | The long bridges that stand, as the map is handed them (ET6; CityMap's LONG BRIDGES ON THE MAP): each its kind and its path's corner plots, the two landings first and last; null while none stands - every generated wor... |
| 12900 | 3 | `public Landmasses.Picture getLandmassPicture()` | The city's ground by landmass and its linked set as the map is handed them; null while the city owns nothing off its home landmass (Landmasses.picture()). |
| 12905 | 41 | `private Landmasses.Stock portStock()` | What Landmasses reads of the buildings (ET5): the counts of each sea terminal's template - standing, on site, stopped, being demolished. |
| 12956 | 120 | `public boolean buildFor(Investor payer, BuildingsTemplate template, long quantity)` | A build order paid for by someone other than the city. |
| 13090 | 1 | `public Investor getGovernmentInvestor()` |  |
| 13093 | 1 | `public Investor getSectorInvestor(String sector)` | One sector's till and credit as a payer, as the month's investment builds with it (sectorInvestor()): what a harness borrows a building's loan through. |
| 13095 | 3 | `public BuildResult buildStack(BuildingsTemplate template, long quantity, boolean noConstruction)` |  |
| 13104 | 42 | `public BuildResult blocker(BuildingsTemplate template, long quantity, int asked)` | What refuses an order before land and before money (PW3, REV-PW3 #2): buildStack()'s refusals that are neither the ground nor the cash, in its order - null when none does. |
| 13153 | 33 | `public BuildResult buildStack(BuildingsTemplate template, long quantity, boolean noConstruction, int asked)` | ...for a landmass (ET5): a sea terminal stands on `asked` - Landmasses.CHOSEN (the card's pick, else the rule), RULE (the rule alone: the automatic builder never links an island) or an id - resolved once here, after t... |
| 13187 | 3 | `public double landNeededFor(BuildingsTemplate template, long quantity)` | Square feet a build order of this size would need. |
| 13198 | 3 | `public double buildFundingGap(BuildingsTemplate template, int quantity)` | What the treasury is short of for this order: its invoice less the cash on hand, never below nothing. |

### A RUN OF ORDERS (0.7.40) (lines 13202-13452)

| line | len | member | says |
|---:|---:|---|---|
| 13242 | 46 | `public double buildRunInvoice(java.util.Map<BuildingsTemplate, Long> run)` | What placing these orders in turn would charge altogether: each one's quote on the yard the ones before it leave. |
| 13294 | 20 | `public java.util.LinkedHashMap<BuildingsTemplate, Long> buildRunCovered(java.util.Map<BuildingsTemplate, Long> run)` | The run cut to what the cash covers, nothing borrowed (UX16, the funding page's "only what the cash covers"): its orders in turn while the run's invoice (buildRunInvoice()) is within the cash, and the first that is no... |
| 13316 | 3 | `public double buildFundingGap(java.util.Map<BuildingsTemplate, Long> run)` | What the treasury is short of for the whole run: its invoice less the cash, never below nothing - an overdraft counted in full, as one order's buildFundingGap(template, quantity) counts it. |
| 13321 | 3 | `public int buildRunAhead(java.util.Map<BuildingsTemplate, Long> run)` | How many of the run's orders, from the first, would pass the checks money cannot fix - ore, the coast, the river (HY1), licences, ground - each placed after the ones before it. |
| 13326 | 5 | `public BuildResult buildRunStop(java.util.Map<BuildingsTemplate, Long> run)` | What the first order that would not go ahead is refused for - NO_DEPOSIT, NO_COAST, NO_RIVER, NO_WATER (PW2), NO_BRIDGE (ET6), NO_LICENCE or NO_LAND - or SUCCESS when every order passes. |
| 13332 | 61 | `private int runAhead(java.util.Map<BuildingsTemplate, Long> run, BuildResult[] stop)` |  |
| 13395 | 7 | `static int sitePool(BuildingsTemplate t)` | The sites an order is counted against in a run (0.7.91): its resource's (siteOf()), a platform's well and a platform's jacket each a pool of their own after the resources; -1 for none. |
| 13404 | 3 | `public double cashShortfall()` | What the treasury is overdrawn by right now (0.7.40): the cash below nothing, or nothing - Finances' "overdrawn by" ask. |
| 13409 | 3 | `public double deficitOverLastYear()` | What the last twelve months' operations cost over what they brought in, nothing in a year that paid its way (UX15): operatingSurplusOverLastYear() under nothing. |
| 13417 | 4 | `public double getCityDebt()` | Everything the city owes, live (UX15): its paper at face, what the treasury is overdrawn, its central bank's advances and the linked bonds' indexation past their face - what the market prices it on (DebtManager.getPri... |
| 13423 | 3 | `public double getDebtToGdp()` | The city's debt to GDP (UX15): getCityDebt() over a year's output as the strip reads it (NationalAccounts.getAnnualisedGdp()), as a fraction; 0 with no output recorded. |
| 13428 | 4 | `public double debtToGdp(double debt)` | ...at any other debt: what a quote reads for the debt it leads to. |
| 13434 | 3 | `public double getMaterialsUsed()` | Units of material the last order will draw, for the receipt (the build screen's showed it until 0.7.20; NewGameCheck reads it). |
| 13437 | 3 | `public double getTotalBuildingCost()` |  |
| 13440 | 3 | `public String getBuildingName()` |  |
| 13443 | 3 | `public long getBuildQuantity()` |  |
| 13448 | 3 | `public int getReceiptSerial()` | Which receipt this is. |

### THE CITY'S PAPER, SOLD AT AUCTION (CD2, spec-city-debt.md section 4) (lines 13453-14161)

| line | len | member | says |
|---:|---:|---|---|
| 13495 | 3 | `public Auction.Bidders auctionBidders()` | The bidders as they stand, for a sale of paper of any term: the figure the screen's chart of the bids reads. |
| 13532 | 3 | `public Auction.Bidders auctionBidders(int months)` | The bidders as they stand for paper of this many months (0 for none in particular): each reading the model, none holding anything of its own. |
| 13542 | 6 | `public Auction.Bidders auctionBidders(int months, double face)` | ...for a sale of this face, which only matters to a bank not yet capitalised: it then stands as the residual buyer for the whole of the face (below). |
| 13550 | 41 | `private Auction.Bidders biddersNow(int months, double face)` | auctionBidders()'s reading, as the city stands. |
| 13593 | 3 | `private Auction.Result runAuction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap)` | The auction for this paper, now: fair with the issue on the books, the bidders as they stand, the cap given (the default if none). |
| 13609 | 8 | `private Auction.Result runAuction(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCall...` | ...of a bond that may be called (CD4): firstCallAhead is the month, counted from now, the city may first call it - under 0 for paper that cannot be. |
| 13619 | 48 | `private Auction.Result auctionNow(Auction.Kind kind, int months, double face, double lineCoupon, Auction.Cap cap, int firstCall...` | runAuction()'s auction, run as the city stands. |
| 13680 | 11 | `public double rateAskingNothing(DebtQuote q)` | The same paper at the same term with nothing asked (WGB1): fair on the curve the city stands on now, as Finances > Borrow gives a term with nothing asked (DebtManager.fairYield() at no face), plus what the call costs ... |
| 13698 | 24 | `public DebtQuote.Baseline askBaseline(DebtQuote q, int...choices)` | The credit line's baseline for a quote (REV-WGB1): rateAskingNothing(), and the cheapest of the card's own shorter terms (`choices`, in months as the card offers them) for the same paper with nothing asked, a bond's a... |
| 13738 | 3 | `private boolean isTinySale(Auction.Result r, double received)` | A sale that is no sale (CD2): the bids fell short of the issue at the city's cap and what they did buy is under the smallest deal worth arranging (minimumIssueSize()), or it settles for no cash. |
| 13749 | 3 | `private static DebtQuote tinySaleQuote(String instrument, int duration, double requested, double before, Auction.Result r)` | The quote of a tiny sale: empty - no face, no cash, nothing to book, which every caller already reads as nothing to be had - and carrying the auction's result, so its summary can say what the bids would have bought an... |
| 13754 | 3 | `private static DebtQuote tinySaleQuote(String instrument, int duration, double requested, double before, Auction.Result r, bool...` | ...of paper that may be called (REV-WGB1): its call terms kept, so the credit line prices the same callable paper against its stop, and callSpread() reads the call the auction priced. |
| 13759 | 3 | `private static DebtQuote emptyQuote(String instrument, int duration, double before)` | A quote of nothing: the standing rate before and after, no face. |
| 13777 | 3 | `double cents(double v)` | Money to the cent, as every proceeds figure has been (the cent of today's money, at the founding's price level), in the city's unit: after a reform by a hundred the cent is a hundredth of the old one, as MINIMUM_ISSUE... |
| 13786 | 4 | `static double cents(double v, double unit)` | ...in a money whose unit is this. |
| 13795 | 3 | `static double foreignCents(double v)` | A foreign sale's proceeds to the cent, in its own money's unit: the model keeps a foreign figure in founding units whatever the city's reforms (MoneyReform), so a city-only reform leaves its cent where it was (REV-CUR... |
| 13800 | 3 | `private static double issueGranule(double rounding, double proceedsScale)` | A requested lot, with one thousand in the paper's base unit as the fallback. |
| 13822 | 38 | `private DebtQuote solveForCash(double cash, double rounding, double proceedsScale, java.util.function.DoubleFunction<DebtQuote>...` | The smallest face whose proceeds cover `cash`: a first face at par and the fee, then as many granules more as the shortfall needs at what a unit of that sale banked, until it covers - hard bounded (64 turns), because ... |
| 13862 | 3 | `private static boolean covers(DebtQuote q, double cash)` | A quote that raises the cash and sold what it was asked to: the test the solver's descent keeps. |
| 13873 | 3 | `public DebtQuote quoteTBill(double amount, int duration, double rounding)` | What a bill, sold at auction for this much cash, would cost. |
| 13878 | 8 | `public DebtQuote quoteTBill(double amount, int duration, double rounding, Auction.Cap cap)` | ...with the highest yield the city will take, a cap of the caller's. |
| 13888 | 8 | `private DebtQuote billQuote(double requested, int months, double face, double before, Auction.Cap cap)` | The bill's quote at a face: the auction run on it, what it sold and raised. |
| 13904 | 3 | `public String handleTBillLogic(double amount, int duration, double rounding)` | Books a bill on exactly the terms quoted. |
| 13909 | 6 | `public String handleTBillLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13922 | 8 | `private String issueNote(DebtQuote quote)` | The booking every bill shares - handleTBillLogic()'s, and the rollover's (issueForRollover()). |
| 13937 | 7 | `private void bookProceeds(DebtQuote quote)` | The treasury is paid what a sale at home raised, and the market owes it until the settle: the counters the settle and the audit read. |
| 13953 | 5 | `private void bookNewPiece(Debt paper, DebtQuote quote)` | A new piece, sold: told what it raised and at what yield, given its allotment, and the treasury paid. |
| 13966 | 3 | `public DebtQuote quoteMediumBond(double requestedAmount, int duration, double rounding)` | What an amortizing bond, sold at auction for this face, would cost. |
| 13971 | 10 | `public DebtQuote quoteMediumBond(double requestedAmount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 13983 | 12 | `private DebtQuote mediumQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The amortizing bond's quote at a face: the auction run on it, the coupon its stop sets, the cost of the credit over the schedule. |
| 14001 | 3 | `public String handleMediumBondLogic(double requestedAmount, int duration, double rounding)` | Books an amortizing bond on exactly the terms quoted. |
| 14006 | 6 | `public String handleMediumBondLogic(double requestedAmount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14014 | 8 | `private String issueMediumBond(DebtQuote quote)` | The booking an amortizing bond shares: a new line at the quote's coupon. |
| 14033 | 3 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding)` | What a bond, sold at auction for this face, would cost. |
| 14038 | 3 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14053 | 12 | `public DebtQuote quoteLongBond(double amount, int duration, double rounding, Auction.Cap cap, boolean callable)` | ...sold callable if asked (CD4, spec-city-debt.md section 2.6): a bond of ten years or more with the city's right to call it whole at 100 from its first call date (CallTree.firstCallYears()). |
| 14075 | 6 | `public double callSpread(DebtQuote quote)` | What the call adds to a callable sale's yield (CD4, spec-city-debt.md section 2.6): the price of the option on the tree, which runAuction() puts on the fair yield of the same bullet without it - read off the quote's o... |
| 14083 | 3 | `private DebtQuote bondQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The bond's quote at a face: the benchmark line it reopens, or the new line it opens, and what the auction made of it. |
| 14088 | 22 | `private DebtQuote bondQuote(double requested, double face, int years, double before, Auction.Cap cap, boolean callable)` | ...of paper that may be called, if it is (CD4): priced from the months the line, or the new line, has to its first call. |
| 14112 | 3 | `public String handleLongBondLogic(double amount, int duration, double rounding)` | Books a bond on exactly the terms quoted. |
| 14117 | 3 | `public String handleLongBondLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14122 | 8 | `public String handleLongBondLogic(double amount, int duration, double rounding, Auction.Cap cap, boolean callable)` | ...sold callable if asked (quoteLongBond()): refused with CallTree.REFUSAL for a term that may not be. |
| 14137 | 24 | `private String issueLongBond(DebtQuote quote)` | The booking both bond issues share. |

### A BOND SIZED TO THE CASH IT BRINGS (0.7.10, CD2) (lines 14162-14215)

| line | len | member | says |
|---:|---:|---|---|
| 14188 | 3 | `public DebtQuote quoteLongBondForCash(double cashNeeded, int duration, double rounding)` | What a bond whose CASH covers cashNeeded would cost. |
| 14193 | 8 | `public DebtQuote quoteLongBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14203 | 3 | `public String handleLongBondForCash(double cashNeeded, int duration, double rounding)` | Books a bond sized to the cash, on exactly the terms quoted - the build screen's bond. |
| 14208 | 7 | `public String handleLongBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |

### THE FLOATING-RATE NOTE AND THE INFLATION-LINKED BOND (CD5, (lines 14216-14373)

| line | len | member | says |
|---:|---:|---|---|
| 14239 | 3 | `public DebtQuote quoteFloatingNote(double amount, int duration, double rounding)` | What a floating-rate note, sold at auction for this face, would cost. |
| 14244 | 9 | `public DebtQuote quoteFloatingNote(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14255 | 10 | `private DebtQuote floatingQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The floater's quote at a face: the auction run on it, the margin its stop sets, the monthly coupon at today's dial. |
| 14267 | 3 | `public String handleFloatingNoteLogic(double amount, int duration, double rounding)` | Books a floating-rate note on exactly the terms quoted. |
| 14272 | 7 | `public String handleFloatingNoteLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's: refused with FloatingRateNote.REFUSAL for any term but 2 or 5 years. |
| 14281 | 9 | `private String issueFloatingNote(DebtQuote quote)` | The booking a floating-rate note shares with the rollover: a new line at the margin the quote carries, the policy rate now its first index. |
| 14292 | 3 | `public DebtQuote quoteFloatingNoteForCash(double cashNeeded, int duration, double rounding)` | What a floating-rate note whose CASH covers cashNeeded would cost: the quote at the face that brings it (solveForCash()). |
| 14297 | 8 | `public DebtQuote quoteFloatingNoteForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14307 | 3 | `public DebtQuote quoteLinkedBond(double amount, int duration, double rounding)` | What an inflation-linked bond, sold at auction for this face, would cost. |
| 14312 | 9 | `public DebtQuote quoteLinkedBond(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14323 | 10 | `private DebtQuote linkedQuote(double requested, double face, int years, double before, Auction.Cap cap)` | The linker's quote at a face: the auction run on it, the real coupon its stop sets, the monthly coupon on the face as the index stands. |
| 14335 | 3 | `public String handleLinkedBondLogic(double amount, int duration, double rounding)` | Books an inflation-linked bond on exactly the terms quoted. |
| 14340 | 7 | `public String handleLinkedBondLogic(double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's: refused with InflationLinkedBond.REFUSAL for any term but 10 or 30 years. |
| 14349 | 9 | `private String issueLinkedBond(DebtQuote quote)` | The booking an inflation-linked bond shares with the rollover: a new line at the real coupon the quote carries, the price index now its base. |
| 14360 | 3 | `public DebtQuote quoteLinkedBondForCash(double cashNeeded, int duration, double rounding)` | What an inflation-linked bond whose CASH covers cashNeeded would cost: the quote at the face that brings it (solveForCash()). |
| 14365 | 8 | `public DebtQuote quoteLinkedBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |

### BORROWING IN SOMEBODY ELSE'S MONEY (lines 14374-14793)

| line | len | member | says |
|---:|---:|---|---|
| 14419 | 15 | `public double defaultOnForeignDebt(String because)` | WALKING AWAY FROM THE DOLLARS. |
| 14458 | 11 | `private void checkForeignSolvency()` | The city cannot pay, so it does not. |
| 14484 | 4 | `public double realRateDifferential()` | The city's real rate against the world's, on today's figures (0.7.2): the dial less the city's inflation - expected, since 0.7.42 (below) - less the world's rate (the US's policy rate where the city has the world file... |
| 14497 | 5 | `public double realDepositRate()` | What savers earn after inflation (0.7.3): the bank's deposit rate less the inflation savers expect (Expectations, since 0.7.42 - the same expected inflation the real rate differential reads; the year's, as the parity ... |
| 14504 | 3 | `public double realPolicyRate()` | The policy rate less the inflation people expect (0.7.45): the dial in real terms, ex ante as every real rate here is since 0.7.42. |
| 14516 | 3 | `public double spendFactor()` | The share of their spending above subsistence the households plan at today's real deposit rate (0.7.3): HouseholdBalance.spendFactor() on realDepositRate(). |
| 14521 | 1 | `public boolean foreignWindowOpen()` | True if anybody abroad will lend the city a dollar today. |
| 14524 | 1 | `public String foreignWindowReason()` | Why not, in words, or null. |
| 14539 | 3 | `public DebtQuote quoteForeign(String type, double requestedUsd, int duration, double rounding)` | What a USD bill or bond of this size would cost. |
| 14552 | 47 | `public DebtQuote quoteForeign(String type, String money, double requested, int duration, double rounding)` | ...in any money of the eight (CD8, Jerus 2026-10-23): the same quote on THAT money's curve - its central bank's policy rate (the world's price of money in it, DebtManager.worldRate(code)) plus the city's country premi... |
| 14601 | 3 | `private static boolean isFloatOrLinked(String type)` | True for the two instruments that are written at home only (CD5): the floating-rate note and the inflation-linked bond. |
| 14613 | 4 | `private static double dollarCoupon(YieldCurve world, int months)` | A foreign bond's coupon on a world curve: its par yield at the term, rounded down to Auction.COUPON_STEP, and not under DebtManager.MIN_FOREIGN_COUPON (CD9, 2026-11-08): a yield under zero is paid in the price, the bo... |
| 14636 | 12 | `private YieldCurve selfPricedWorldCurve(String code, double face, int months, java.util.function.Function<YieldCurve, Debt> shape)` | THE DOLLAR QUOTE'S FIXED POINT ON THE WORLD'S CURVE (CD1; the walk of 0.7.2 on a single rate before it): the world's price of paper that is priced payment by payment. |
| 14653 | 4 | `private static Debt inMoney(Debt shape, String code)` | A piece not yet booked, told the money it is written in (CD8) so the world's quote prices it at that money's rate: the shape of selfPricedWorldCurve(). |
| 14659 | 3 | `private double issueCostIn(String code, double face)` | The fixed cost of an issue (costOfIssuance(), local money) in the money the paper is written in: over localPer(code), the US$ included - localPer("USD") is the D$'s rate (CD9, 2026-11-08; the US$ took the local figure... |
| 14669 | 4 | `public String handleForeignLogic(String type, double requestedUsd, int duration, double rounding, boolean holdAsReserves)` | Books a USD bond on exactly the terms quoted. |
| 14680 | 89 | `public String handleForeignLogic(String type, String money, double requested, int duration, double rounding, boolean holdAsRese...` | ...in any money of the eight (CD8): the piece is booked in {@code money} (Debt.getMoney()), opens its books and notes its sale in that money's units, and what it raised reaches the treasury in local money at that mone... |
| 14776 | 3 | `public DebtQuote quoteDebt(String type, double amount, int duration, double rounding)` | The quote for whichever instrument, by the name the menus use. |
| 14781 | 12 | `public DebtQuote quoteDebt(String type, double amount, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's (CD2). |

### THE AMORTIZING BOND AND THE DOLLAR PAPER, SIZED TO THE CASH THEY BRING (0.7.13) (lines 14794-14878)

| line | len | member | says |
|---:|---:|---|---|
| 14818 | 3 | `public DebtQuote quoteMediumBondForCash(double cashNeeded, int duration, double rounding)` | An amortizing bond whose CASH covers cashNeeded: the quote at the face that brings it. |
| 14823 | 8 | `public DebtQuote quoteMediumBondForCash(double cashNeeded, int duration, double rounding, Auction.Cap cap)` | ...at a cap of the caller's. |
| 14837 | 3 | `public DebtQuote quoteForeignForCash(String type, double cashNeededUsd, int duration, double rounding)` | A dollar note or bond whose CASH covers cashNeededUsd: quoteForeign() at the face that brings it, on the world's curve at its maturity. |
| 14842 | 4 | `public DebtQuote quoteForeignForCash(String type, String money, double cashNeeded, int duration, double rounding)` | ...in any money of the eight (CD8): the cash needed and the face are in that money's units, the quote on its curve (quoteForeign(type, money, ...)). |
| 14848 | 4 | `public String handleForeignForCash(String type, double cashNeededUsd, int duration, double rounding, boolean holdAsReserves)` | Books the dollar paper quoteForeignForCash() quotes, on exactly its terms - the land office's dollar offers. |
| 14854 | 9 | `public String handleForeignForCash(String type, String money, double cashNeeded, int duration, double rounding, boolean holdAsR...` | ...in any money of the eight (CD8). |
| 14865 | 4 | `private static String noLenderIn(String code)` | What the treasury is told when it asks to sell paper in a money the world has no rate for this month (CD8). |
| 14871 | 7 | `public double minimumIssueSizeIn(String money)` | The smallest deal worth arranging in one money's own units (CD8): minimumIssueSizeUsd() over its US$ per unit - the US$ figure itself for the US$. |

### ROLLING WHAT FALLS DUE (0.7.13) (lines 14879-16831)

| line | len | member | says |
|---:|---:|---|---|
| 14971 | 3 | `public java.util.List<String> getRolloverShortNotes()` | The rollover's sales that came up short this month, one sentence each; empty when none did. |
| 14975 | 1 | `java.util.List<MoneyText> rolloverShortWords()` |  |
| 14981 | 3 | `public java.util.List<String> getRolloverTailNotes()` | The rollover's sales that cleared past the default cap this month, one sentence each; empty when none did. |
| 14985 | 1 | `java.util.List<MoneyText> rolloverTailWords()` |  |
| 14995 | 1 | `public java.util.List<TimeSkipReport.AutoSale> getAutoSalesThisMonth()` | The month's automatic sales, in the order they were made. |
| 14998 | 3 | `void noteAutoSale(TimeSkipReport.AutoSale sale)` | Automatic building enters its bond sales here as it makes them. |
| 15003 | 1 | `public Rollover getRollover()` | The treasury's rollover: its setting, the ledger of what it netted, and its record. |
| 15006 | 1 | `public Auction.Cap getRolloverCap()` | The cap its auctions take (CD2, D28), as the rollover card's chips read it. |
| 15009 | 7 | `public void setRolloverCap(Auction.Cap cap)` | ...and as they set it, applied at the next press; the change is a decision. |
| 15018 | 1 | `public Rollover.Mode getRolloverMode()` | The setting, as the Finances tab's chips read it. |
| 15021 | 11 | `public void setRolloverMode(Rollover.Mode mode)` | ...and as they set it, applied at the next press. |
| 15043 | 9 | `public double surplusOverLastYear()` | The budget surplus the city ran over the last Rollover.NETTING_MONTHS, in local money: the national accounts' balance month by month, as the history keeps it (HistorySave's "surplus"), over as many months as the city ... |
| 15066 | 9 | `public double operatingSurplusOverLastYear()` | The OPERATING surplus over the last Rollover.NETTING_MONTHS, what the rollover nets a maturity against since ASH3 (Ashbourne finding 10): the surplus above with the city's capital spending added back, month by month (... |
| 15077 | 1 | **type** `private record RollsInto(String type, int term, boolean foreign, String money, boolean atHomeForDollars)` | What a piece falling due rolls into: the quote functions' instrument, its term in their units, abroad or not and in which money (null at home), and whether it is foreign paper rolled at home. |
| 15079 | 30 | `private RollsInto rollsInto(Debt paper, Rollover.Mode mode, boolean windowOpen)` |  |
| 15111 | 7 | `static int nearestTermMaturity(int years)` | The one of LongTermBond.MATURITIES nearest this many years; the shorter on a tie. |
| 15125 | 69 | `public Rollover.Plan rolloverPlan()` | What the rollover will do at the next press, on the city as it stands: what falls due, the year's surplus and what earlier rollovers netted of it, S, and the issues. |
| 15196 | 66 | `private void rollMaturities()` | The rollover, at the press: rolloverPlan() booked, issue by issue, through the existing quotes, and printed to the log. |
| 15271 | 3 | `private DebtQuote rolloverQuote(String type, int term, boolean abroad, double cash)` | The paper whose CASH covers a rollover issue's share, on the existing quotes, at the build screen's granules: a note by quoteTBill(), whose ask is the cash; an amortizing bond (the serial until CD2) by quoteMediumBond... |
| 15276 | 13 | `private DebtQuote rolloverQuote(String type, int term, boolean abroad, String money, double cash)` | ...abroad in a money of the eight (CD8): the share in that money's units at the day's rate (localPer()), the quote on its curve. |
| 15291 | 1 | **type** `private record RolloverSale(Rollover.Issue issue, DebtQuote quote, double brought)` | One of the rollover's issues sold at auction, with the cash it brought. |
| 15294 | 9 | `private static String saleName(Rollover.Issue issue)` | An issue in the words of a sale: "10-year bond", "6-month bill", "10-year amortizing bond". |
| 15321 | 41 | `private void noteRolloverSales(java.util.List<RolloverSale> sales, Rollover.Plan plan)` | WHAT THE ROLLOVER'S SALES DID, said (CD2, D29). |
| 15364 | 4 | `private double localFace(boolean abroad, String money, DebtQuote quote)` | A rollover quote's face in local money: a foreign quote's at the day's rate for its money (localPer(); the D$'s rate to the US$ for a dollar quote). |
| 15375 | 22 | `private String issueForRollover(Rollover.Issue issue, DebtQuote quote)` | One of the rollover's issues, booked on exactly the terms of its quote (rolloverQuote()). |
| 15400 | 3 | `private void printPopulationInfo()` | printers |
| 15405 | 12 | `private void printSectorInfo()` | Every sector's operations page, as text - the same lines the screen draws. |
| 15418 | 3 | `private void printUtilityInfo()` |  |
| 15422 | 3 | `private void printCityStats()` |  |
| 15429 | 1027 | `private void nextMonth()` |  |
| 16457 | 344 | `private void startOfMonthUpdate()` |  |
| 16801 | 28 | `private void printStartOfMonth()` |  |

### WHAT IT COSTS TO GO TO MARKET AT ALL (lines 16832-16954)

| line | len | member | says |
|---:|---:|---|---|
| 16872 | 3 | `public double issueLot(String kind)` | The player's lot for city paper in local money, rounded and capped by the smallest issue. |
| 16877 | 3 | `public double fundingLot(String kind)` | The model's exact price-level lot, capped by the smallest issue, preserves EP1's scaling. |
| 16900 | 4 | `private double issuanceFee()` | The fee in today's money: founding / unit, at the expected price level since 0.7.42 (THE ANCHOR, beside restrikeMoneyConstants()). |
| 16924 | 4 | `public double costOfIssuance(double faceValue)` | Taken off the proceeds at issue, never added to what is owed. |
| 16942 | 4 | `public double minimumIssueSize()` | The smallest deal worth doing, which grows with the city. |
| 16951 | 3 | `public double minimumIssueSizeUsd()` | ...in US dollars at today's rate (0.7.40): Finances' "the minimum" on the ask abroad, which is asked in dollars. |

### THE CITY'S CREDIT, IN THE LANGUAGE PEOPLE USE (lines 16955-17387)

| line | len | member | says |
|---:|---:|---|---|
| 16969 | 3 | `public String getCreditRating()` |  |
| 16974 | 14 | `public static String ratingOf(double rate, double floor, double ceiling)` | The rating of a rate between this floor and this ceiling: getCreditRating()'s bands, which a quote reads for the rate it leads to (UX15). |
| 16990 | 11 | `public String getCreditOutlook()` | What the rating means, in one line, for the screen. |
| 17013 | 3 | `private void pushCostOfFundsToTheDebtMarket()` | Hands the debt market what money costs the bank, from the one struck figure - the floor under the city's paper. |
| 17027 | 7 | `void priceTheDebtMarket()` | Hands the debt market everything it prices against. |
| 17036 | 4 | `void publishDebtMarket()` | Publishes the inputs and the standing short rate together. |
| 17042 | 3 | `void publishDebtMarketBetweenPresses()` | A standalone simulation ends after services. |
| 17047 | 5 | `private void publishOverdraftChange()` | A cash movement between presses matters to the market when it changes the overdraft. |
| 17064 | 5 | `void strikeTheCurve()` | THE CURVE'S EXPECTATIONS (CD1, spec-city-debt section 3.1): the inflation the rule reads - the year's, or the target before there is one - and the inflation the city expects to settle at, handed to the debt market, wh... |
| 17079 | 7 | `boolean theRuleCanHoldTheDial()` | Whether the inflation rule sets the dial at the month's top when the autopilot is on (ASH2, REV-ASH2): a year of prices to read, and no peg, no gold under any aim but inflation, no band under the currency's aim - the ... |
| 17101 | 54 | `private void strikeGovernmentBooks()` | The government's books, struck once, at the bottom of the month. |
| 17156 | 126 | `private void finalUpdateEconomy()` |  |
| 17285 | 5 | `private double prizesOwedToLabs()` | The labs' share of the month's prizes, the sum of Research.toLabs() over the fields (R4): what the finds of the month owe the Research Labs that worked them. |
| 17298 | 5 | `private void buyUpkeep()` | THE CITY'S UPKEEP IS BOUGHT (HL1, 2026-11-11; finalUpdateEconomy()): what the treasury has just paid inside the care, schools, research, safety and transit bills that is not a wage - the hospitals', schools', laborato... |
| 17305 | 9 | `private void payPrizes()` | The labs' share of the month's prizes, paid to Business Services' till (finalUpdateEconomy(); R4): the sum of Research.toLabs() over the fields, through the prizes' line. |
| 17321 | 5 | `private void owePrizes()` | THE LABS' SHARE IN A MONTH THE BOOKS DID NOT CLOSE (R3b; finalUpdateEconomy()'s guard): the month's cash update is blocked when its figure is not finite, and payPrizes() sat inside it, so a find that month was neither... |
| 17327 | 4 | `private void updateConstructionCost()` |  |
| 17338 | 7 | `void refreshJobs()` | Recounts the jobs the city's buildings offer. |
| 17351 | 3 | `void updatePopulation()` | Recounts the posts on offer. |
| 17355 | 4 | `public long getHouseholdCapacity()` |  |
| 17359 | 4 | `public long getStoreCapacity()` |  |
| 17364 | 5 | `public long[] getJobs()` | Every job the city offers this month by JobType ordinal: its buildings' and the research posts' (R3). |
| 17371 | 3 | `public BuildingManager getBuildingManager()` |  |

### DEMOGRAPHICS - LOAD-BEARING SINCE THE SWITCH (lines 17388-18119)

| line | len | member | says |
|---:|---:|---|---|
| 17417 | 5 | `private static FamilyModel rememberingFamilies()` | The game's families keep what still fits from month to month; a bare model does not. |
| 17459 | 1 | `public PopulationCohorts getCohorts()` |  |
| 17460 | 1 | `public FamilyModel getFamilies()` |  |
| 17470 | 4 | `public double getHouseholdsWantingAHome()` | The households wanting a home of their own: those with no door at all (FamilyModel.getStillUnplaced()) and those living past the census line, overcrowded (HousingMarket.overcrowded()), and those boarding or lodging wi... |
| 17474 | 1 | `public HouseholdBalance getHouseholdBalance()` |  |
| 17475 | 1 | `public Migration getMigration()` |  |
| 17476 | 1 | `public Health getHealth()` |  |
| 17477 | 1 | `public Healthcare getHealthcare()` |  |
| 17501 | 604 | `void advanceDemographics()` | Ages the city, moves people in and out, and rebuilds the households. |
| 18116 | 3 | `double ownerAdultsWanted()` | The owner families' adults this month: two a company with a family (HouseholdBalance.ownerFamilies(), a family reserved by the founders' grant counted), at most OwnerHousehold.OWNER_ADULT_SHARE of the city's adults (B... |

### the owner line's ensemble columns (BO1-S): no argument, so -Densemble.extra reads them by name (lines 18120-18133)

| line | len | member | says |
|---:|---:|---|---|
| 18123 | 4 | `public double getOwnersShareOfSavings()` | The owner families' part of the households' savings at the bank: nothing while their cell holds none. |
| 18129 | 1 | `public double getRetiredDisposable()` | A retired household's disposable income this month: HouseholdBalance.getDisposable(Household.RETIRED_ROW). |
| 18132 | 1 | `public double getSeniorCareAffordability()` | Senior care's affordability this month: careAffordability(CareType.SENIOR). |

### WHO IS AT RISK OF OFFENDING (2026-09-11) - its own class since 2026-09-18: Offending.java. (lines 18134-18146)

| line | len | member | says |
|---:|---:|---|---|
| 18142 | 1 | `public Offending getOffending()` | The offenders' sort, for the harnesses that read past the getter below. |
| 18145 | 1 | `public double unhousedShareOfCity()` | The share of the city with no home: the unhoused, and the orphans. |

### THE READINGS THE MONTH TAKES OF THE CITY (lines 18147-18572)

| line | len | member | says |
|---:|---:|---|---|
| 18163 | 5 | `private double careCoverage(CareType care, double[] fill)` | How much of the people who need a kind of care the city can actually give. |
| 18182 | 11 | `public double careAffordability(CareType care)` | Of the people a kind of care would serve, the share who live in a household that can pay its fee (2026-09-19). |
| 18203 | 22 | `double careHeads(Household c, CareType care)` | The places one household of a cell needs of a kind of care: its shape's members in the bands the care serves, at the care's places per head. |
| 18245 | 15 | `private double burialShare()` | The share of the dead whose families would choose a plot over an urn. |
| 18262 | 1 | `double burialThreshold()` | What a household's month of saving must reach for burialShare(): the founding's fee over BURIAL_SAVING_MONTHS in today's unit, so the same households afford it after a reform (REV-CUR1 delta 2, 3). |
| 18274 | 9 | `public void recordCompletions(java.util.List<BuildingManager.Completion> finished)` | Files the month's finished buildings. |
| 18284 | 3 | `public BuildLog getBuildLog()` |  |
| 18291 | 3 | `public TimeSkipReport getSkipReport()` |  |
| 18316 | 1 | `public Unemployment getUnemployment()` |  |
| 18320 | 1 | `public Sickness getSickness()` |  |
| 18324 | 1 | `public CausesOfDeath getCausesOfDeath()` |  |
| 18328 | 1 | `public KidneyPool getKidneyPool()` |  |
| 18339 | 4 | `public void holdCausesOfDeathOff()` | Today's deaths, as before R0b: no cause of 1900 kills, the swing stays whole and the influenza takes nobody off work. |
| 18350 | 1 | `public Crime getCrime()` |  |
| 18354 | 1 | `public double getLastOrphanDeaths()` |  |
| 18355 | 1 | `public double getLastUnhousedDeaths()` |  |
| 18358 | 28 | `private void wireTheHouseholds()` | What the households' books read of the city, live: said of the new books, after forgetTheCity(). |
| 18388 | 17 | `private double outsideHouseholds(Household c)` | How many households are in a cell the family matrix does not hold. |
| 18415 | 11 | `private double outsideDependantsOf(Household c)` | Dependants in one household of a cell the family matrix does not hold. |
| 18428 | 3 | `private double outOfWorkAloneShare()` | Of the housed out of work, the share who live alone, their own households (HF1); every one of them without a family model. |
| 18433 | 13 | `private double rentShareOf(Household c)` | The share of a door's rent one household of a cell pays: see HouseholdBalance.setRentShares(). |
| 18448 | 6 | `private double housingCellCount(Household c)` | The existing stage/shape/tier census, shared by typed housing and its actual bills. |
| 18459 | 5 | `private double housingIncomeOf(Household c, double[] netWages, double[] tableEiEach)` | What a working cell's household has a month to bid on a home with (HF1, REV-HF1 P1): its earners at the tier's net wage, and its grown-ups out of work at its table at the EI each of them is paid. |
| 18467 | 1 | `private double struckHousingIncome(Household c, double income)` |  |
| 18469 | 1 | `double getStruckHousingIncome(String key)` | ...read: NaN for a cell the month's clearing priced no income for. |
| 18472 | 47 | `private void clearTypedHousing()` | Once after the raw census; read-only rebuilds never quote or clear. |
| 18527 | 9 | `private double housedShareOf(Household c)` | How much of a cell has a home, for the bank's account fee (0.7.7): all of a household that has one - alone or sharing - and none of the orphans, the prisoners or the unhoused. |
| 18538 | 14 | `private double[] rowDoors()` | The doors each row of the household books pays rent on. |
| 18555 | 1 | `public double getStudentLoansLent()` |  |
| 18556 | 1 | `public double getStudentLoansRepaid()` |  |
| 18557 | 1 | `public double getStudentLoansWrittenOff()` |  |
| 18561 | 1 | `public double getStudentLoanInterest()` |  |
| 18564 | 5 | `private double unskilledWage()` | What an unskilled post pays a month, today: EI's cap and the grant are struck against it. |
| 18571 | 1 | `public double getUnskilledWage()` | The same wage, for the Schools page to name what a share of it is. |

### the price of a place (2026-09-21) (lines 18573-18687)

| line | len | member | says |
|---:|---:|---|---|
| 18590 | 4 | `public double studentGrantBill()` | The month's grant bill under the city's basis and amount. |
| 18596 | 8 | `public double studentGrantBillUnder(TaxPolicy.GrantBasis basis, double amount)` | ...and under any basis and amount, for a preview: the same rule, the same four figures. |
| 18606 | 4 | `public double grantPerStudentUnder(TaxPolicy.GrantBasis basis, double amount)` | What that comes to per student - the bill over this month's students, or nothing with none. |
| 18618 | 15 | `public double grantAmountAs(TaxPolicy.GrantBasis basis)` | Today's grant per student, re-expressed as an amount under another basis: the number the Schools page starts the amount dial at when a basis is picked, so picking one changes nothing until the amount is moved. |
| 18662 | 1 | `public Equity getEquity()` |  |
| 18666 | 1 | `public Exchange getExchange()` |  |
| 18675 | 1 | `public EstateCustody getEstateCustody()` |  |
| 18676 | 1 | `public BondMarket getBondMarket()` |  |
| 18686 | 1 | `public TreasuryFund getFund()` |  |

### THE FLOOR UNDER THE VAULT (UX22, docs/queue/UX22.md; mockup 15) (lines 18688-18762)

| line | len | member | says |
|---:|---:|---|---|
| 18697 | 1 | `public VaultFloor getVaultFloor()` | The floor's order and its figures. |
| 18700 | 3 | `public double vaultFloorWouldBuy()` | What the floor's order would buy this month on today's figures (the dock's "this month it would buy"): VaultFloor.buy() on the order, the trailing imports, the vault at today's rate and the treasury's cash - the step'... |
| 18705 | 11 | `public void setVaultFloor(int months, double share)` | ...set by the player (Trade > The vault and the $, the floor's dock): months off, 3 or 6, a share of the cash a month; recorded. |
| 18724 | 9 | `void buyToTheFloor()` | The step: what the floor lacks, bought through the exchange's own purchase (payForReserves(), the money path of Buy); nothing with the order off. |
| 18735 | 1 | `BondMarket.Readings bondReadings()` | The readings the bond market is attached to, for a harness (CurveCheck, CD1). |
| 18752 | 1 | `public OutwardInvestment getOutwardInvestment()` |  |

### THE ANCHOR (0.7.42): what the city expects prices to do, and the (lines 18763-18789)

| line | len | member | says |
|---:|---:|---|---|
| 18782 | 1 | `public Expectations getExpectations()` | Expected inflation, credibility and the expected price level. |
| 18785 | 1 | `public double getExpectedInflation()` | What the city expects inflation to be, a fraction a year. |
| 18788 | 1 | `public double getCredibility()` | How far the city believes the central bank, Expectations.KMIN to KMAX. |

### what the price index is handed (0.7.43; PriceIndex, WHAT IS IN THE BASKET) (lines 18790-18935)

| line | len | member | says |
|---:|---:|---|---|
| 18793 | 35 | `double[] indexPrices()` | Each component's price this month, in PriceIndex's order: the shelf, the average rent paid, a meal, a luxury piece; the services' price is struck by the index from the fees. |
| 18830 | 14 | `double[] indexSpends()` | Current completed acquisitions: groceries and billed rent, meals/luxury from actual purchases, plus transport; services retain their existing household billed-fee convention. |
| 18851 | 14 | `double[] indexFees()` | ...each fee line's price: the clinic's fee for a general visit at the player's scale, a seat's tuition (the adult kinds' fees averaged - a price, so a shift in who studies what is not inflation), the fare a ride is ch... |
| 18867 | 8 | `double[] indexFeeSpends()` | ...and what the households paid on each fee line, off their books. |
| 18904 | 24 | `void restrikeMoneyConstants()` | Every money constant that prices something, struck at the expected price level: founding / unit x Expectations.getStruckLevel(), the level the last month ended on. |
| 18930 | 5 | `private void handOnExpectations()` | ...and what the month hands on from the anchor that is not a constant: the investors' expected inflation (0 before the basket is based) and - since 0.7.43 - the drift every sticky seller's price carries (Retail.sticky... |

### WHAT THE CITY EATS - its own class since 2026-09-18: CityBasket.java. (lines 18936-18980)

| line | len | member | says |
|---:|---:|---|---|
| 18946 | 4 | `public Consumption getConsumption()` | Loaded on first ask, so a caller never gets an empty model by arriving early. |
| 18956 | 3 | `public Consumption.YearPoint basketYear()` | The household's basket of this month (R0e; research-1900 5.4 item 5): the year's figures in a city founded the 1900 way, null in every other city and in a 1900 one from the last knot's January on, where the basket is ... |
| 18965 | 6 | `private void basketHearsTheYear()` | The homes' lamp and stove shares of the year (R0e): in a city founded the 1900 way HomeFuel's two shares are the year's (0 and 0 once the year is today's), set at the founding, at the top of every month and after a lo... |
| 18976 | 1 | `public CityBasket getCityBasket()` | The basket's maker, for the harnesses that read past the getter below. |
| 18979 | 1 | `public java.util.Map<Good, Double> cityBasketPerHead()` | Kilograms of each of the thirteen in ONE person-month, averaged over the city by headcount. |

### THE WORLD, THE BANK, AND THE FIELDS THE MONTH KEEPS (lines 18981-19487)

| line | len | member | says |
|---:|---:|---|---|
| 18993 | 1 | `public WorldEconomy getWorldEconomy()` |  |
| 18995 | 1 | `public PriceIndex getPriceIndex()` |  |
| 18997 | 1 | `public CapitalFlows getCapitalFlows()` |  |
| 19006 | 3 | `private double localMoneyDust(double amount)` |  |
| 19011 | 3 | `private boolean needsInvoiceFunding(double invoice, double shortfall)` | A positive bill needs funding when the till is empty, even below the arithmetic tolerance. |
| 19023 | 6 | `double[] rateHistoryToSave()` | The ring and how full it is, for the save (XR1, found by AutoBuildCheck's reload twin): a FLOW, twelve months of rates the state a month ended in cannot give back. |
| 19031 | 7 | `private void restoreRateHistory(double[] saved)` | ...and back: an array of any other length (an older save) leaves the ring empty, as it always loaded. |
| 19040 | 6 | `public double yearlyDepreciation()` | How far the currency has fallen over the last year, as a share. |
| 19047 | 1 | `public ForeignAccounts getForeignAccounts()` |  |
| 19058 | 11 | `public Sectors.TradeByGood getTradeByGood()` | The month across the city's edge, good by good (0.7.35): the businesses' struck statements split by good, an import with no good behind it by the sector that bought it, the households' cars among the cars bought and, ... |
| 19080 | 3 | `public double getOwnReserves()` | What is left of the vault once everything owed against it is taken off: the dollar paper outstanding and the foreign money parked in the bank, both claims on the one pot (0.7.35; the Trade tab's own subtraction until ... |
| 19085 | 5 | `public double getSharesHeldAbroad()` | The city's shares in foreign hands, at each company's price - its last trade, or its fair value before one (0.7.35; the Trade tab's own sum until then). |
| 19099 | 3 | `public double getHeldAbroadPrivately()` | The businesses' and the households' paper abroad, at today's rate: what is held abroad outside the vault. |
| 19104 | 3 | `public double getHeldAbroad()` | ...and the vault with it: everything the city holds abroad. |
| 19109 | 4 | `public double getHeldHereByTheWorld()` | What the world holds here: the city's shares at their price, the businesses' bonds at face, the foreign money parked in the bank, the city's own paper it bought at the auction (CD2, slice 5; at face) and the city's do... |
| 19121 | 1 | `public Bank getBank()` |  |
| 19124 | 1 | `public long getBankBranchesStanding()` | Commercial Banks standing now, counted from the buildings: a founded city has one before its first month opens it (bank.getBranches() is 0 until the month runs). |
| 19137 | 1 | `public CentralBank getCentralBank()` |  |
| 19151 | 4 | `public double getM2()` | M2: what the public holds - the bank's deposits, the households', the sectors' and the world's, plus currency, which is none. |
| 19157 | 1 | `public double getHouseholdDeposits()` | What the households have banked - their savings, which are their deposits. |
| 19164 | 5 | `public double getSectorDeposits()` | What the businesses have banked: each sector's cash, counted only when in credit (an overdraft is a loan, not a negative deposit), and the parking pools' trust accounts (REV-RES4 4), which are bank deposits held for t... |
| 19171 | 3 | `public HistorySave getHistorySave()` | For tests and for the graph screen. |
| 19176 | 1 | `boolean ownsSavedHistory(HistorySave history)` | Replay validates its full graph master against the identity of the month actually loaded. |
| 19178 | 1 | `String savedCityId()` |  |
| 19179 | 1 | `String savedPairToken()` |  |
| 19180 | 5 | `SavedTimeline.Context savedTimeline()` |  |
| 19187 | 1 | `public boolean hasEarlierHistory()` | A separate, lazy graph source; model readers continue to see only getHistorySave(). |
| 19190 | 1 | `public int earlierHistoryCount()` | Every distinct retained generation is reachable without loading any of its observations in advance. |
| 19193 | 7 | `public String earlierHistoryLabel(int index)` | A source name and its actual recorded span, for the separate graph selector. |
| 19201 | 1 | `public HistorySave loadEarlierHistory()` |  |
| 19205 | 5 | `public HistorySave loadEarlierHistory(int index)` | Read only the clicked immutable subject; accepted history and every model control remain untouched. |
| 19211 | 3 | `public DemolitionLog getDemolitionLog()` |  |
| 19215 | 3 | `public HouseholdAccounts getHouseholds()` |  |
| 19284 | 3 | `public double getInvestedThisMonth(String sector)` |  |
| 19288 | 3 | `public EconomyManager getEconomyManager()` |  |
| 19291 | 3 | `public PopulationManager getPopulationManager()` |  |
| 19295 | 1 | `public LabourMarket getLabourMarket()` |  |
| 19296 | 1 | `public WantedPosts getWantedPosts()` |  |
| 19297 | 1 | `public Education getEducation()` |  |
| 19305 | 8 | `void strikeTheFloor()` | The top of the labour market's month (startOfMonthUpdate(); WGB1 drew it out unchanged): the cost of living moved on the price index, and on expected inflation once the basket is based (LabourMarket, HALF WHAT PEOPLE ... |
| 19320 | 4 | `public double costOfLivingNext()` | The cost of living strikeTheFloor() moves the labour market to, read today (WGB1, REV-WGB1): LabourMarket.costOfLivingNext() on the price index and expected inflation as they stand, the same branch on whether the bask... |
| 19339 | 20 | `public void repriceLabour()` | Re-prices labour, then hands the new wages to everyone who pays them. |
| 19373 | 42 | `private void applyMigrationSkills()` | Moves the workforce's skill mix by who arrived and who left. |
| 19416 | 6 | `private static double[] scaled(double[] values, double by)` |  |
| 19434 | 49 | `public void recordMonth()` | Files this month in the graph history. |
| 19484 | 1 | `public Inbox getInbox()` |  |
| 19486 | 1 | `public Alerts getAlerts()` | The alert row's model (UX3). |
| 19487 | 1 | `public SectorBooks getSectorBooks()` |  |

### the save system (lines 19488-19558)

| line | len | member | says |
|---:|---:|---|---|
| 19499 | 3 | `public int getMonthsUntilAutosave()` |  |
| 19504 | 4 | `public String autosaveStatus()` | What the failure page, inbox and Quit say about the one autosave guard (UP6b). |
| 19530 | 3 | `public void autosave(String reason)` | Writes the autosave slot, if there is a city to write and no skip has left a partial month. |
| 19535 | 23 | `private SaveWriter.Job autosaveJob(String reason)` | The autosave, returning its job (null before a city is initialised or after a broken skip) so the month that autosaves can hand its fill to the recording (TR2). |

### THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) (lines 19559-19669)

| line | len | member | says |
|---:|---:|---|---|
| 19592 | 1 | **type** `private record Written(int slot, int month, String cityId, String pairToken, GameFiles.Result result)` | A result the writer finished, with its slot and snapshot's month (UP6b): the report may arrive in a later month. |
| 19609 | 3 | `void useSaveClockForChecks(java.util.function.LongSupplier nanos)` |  |
| 19618 | 4 | `private static Notice.SaveContext writtenContext(GameFiles.Result result, String cityId)` | Takes what the writer has finished onto the calling thread: each result becomes the last save result, and a failed one is said as an autosave has always said it. |
| 19623 | 23 | `private void reportSaves()` |  |
| 19652 | 4 | `public void awaitSaves()` | Waits for the save writer, then reports what it wrote. |
| 19662 | 7 | `public void save(int slot, String slotName)` | Saves to a slot, now, on the calling thread: the live objects, after any background write has finished. |

### THE PLAYER'S SAVE OFF THE CLOCK (UP6, 2026-11-06) (lines 19670-20224)

| line | len | member | says |
|---:|---:|---|---|
| 19705 | 19 | `public void saveInBackground(int slot, String slotName, java.util.function.Consumer<GameFiles.Result> done)` | Saves to a numbered slot without holding the caller (UP6): filled now, on the calling thread, written on the writer's. |
| 19730 | 3 | `SaveWriter.Job prepareSaveForChecks(int slot, String slotName)` | For SaveSlotCheck (UP1): the save filled as an autosave fills it, the snapshot taken and nothing written, so a check can read what the writer thread would be handed. |
| 19735 | 3 | `DataSave liveSaveForChecks()` | For SaveSlotCheck (UP1): the persistent save the setters fill, to measure what a snapshot shares with it. |
| 19745 | 11 | `private SaveWriter.Job prepareSave(int slot, String slotName, boolean snapshot)` | Fills the save from the city as it stands, asks the map for its bytes and stamps it; everything save() did before it wrote anything. |
| 19763 | 461 | `private byte[] fillSave(String slotName)` | Fills the save from the city as it stands, asks the map for its bytes and stamps it (TR1: split out of prepareSave(), so the recording fills the same save and snapshots it without the history). |

### THE RECORDING (TR1, 2026-10-31) (lines 20225-20675)

| line | len | member | says |
|---:|---:|---|---|
| 20276 | 1 | `public boolean isRecording()` |  |
| 20278 | 1 | `public String getRecordingId()` |  |
| 20281 | 3 | `public Path recordingFolder()` | The recording's folder, or null in a city with no id (or one that is not the shape Recording.newId writes: a hand-edited save cannot point outside recordings/). |
| 20294 | 1 | `public int getMonthsNotRecorded()` | Months the clock left out of the recording because the writer was behind (RECORD_BACKLOG). |
| 20297 | 1 | `long lastRecordNanos()` | For ReplayCheck: the FX-thread cost of the last recorded month, in nanoseconds. |
| 20300 | 1 | `int recordedFromAutosave()` | For ReplayCheck: how many months the recording took from the autosave's fill instead of making a second one (TR2). |
| 20308 | 25 | `public void setRecording(boolean on)` | Switches "Record this city" on or off. |
| 20335 | 4 | `private Recording.Meta recordingMeta()` | The meta of the recording being written: who the city is, and what wrote it. |
| 20345 | 19 | `private void submitRecording(int timeline, SaveWriter.Task task)` | Hands the writer a recording file of {@code timeline} and counts it until it is written (a failure is printed there). |
| 20366 | 16 | `private boolean awaitRecordingRoom()` | Waits, at most RECORD_WAIT_MS, for the writer to get inside RECORD_BACKLOG; true when it has. |
| 20392 | 66 | `private void recordForReplay(SaveWriter.Job autosaved)` | Keeps the month that has just ended, when "Record this city" is on (called by nextMonth(), after the autosave: the counter and every month-end record agree). |
| 20460 | 4 | `private void recordHistoryFrom(SaveWriter.Job job)` | The autosave's history, handed to the recording from the snapshot the save made (autosave()); only once a month of this timeline is on disk. |
| 20466 | 4 | `public void markReplayCopy()` | Makes this game the replay's throwaway copy: recording off, and never on again. |
| 20471 | 1 | `public boolean isReplayCopy()` |  |
| 20478 | 12 | `public boolean replayMap(byte[] sidecar, int month)` | Replay's quick step: the map of a recorded month read from its sidecar and put in place of the city's, nothing else moved. |
| 20492 | 9 | **type** `public static final class ReplayMap` | A prepared replay map and its owning copy (CM2): never transferable to another Game or the normal game. |
| 20496 | 4 | `private ReplayMap(Game owner, CityMap map)` _(in Game.ReplayMap)_ |  |
| 20503 | 3 | `public ReplayMap keepReplayMap()` | Keeps the map with its lazy sea, rail and land pictures already handed over, on the replay's calling thread. |
| 20508 | 9 | `public boolean replayMap(ReplayMap prepared)` | Puts back this copy's prepared map without decoding or rebuilding its pictures (CM2's loaded move, FX thread only). |
| 20519 | 6 | `public void replayHistory(HistorySave h, int shownMonth)` | Replay's history: a parsed history put in place of the copy's, as loadHistory() does with the file's, and the partner trade's years with it. |
| 20527 | 1 | `void replayWriteAuthority(Path folder)` | The scratch city's exact source remains the original recording when Resume later writes a native save. |
| 20529 | 8 | `void replayHistory(HistorySave h, int shownMonth, String sourceHash)` |  |
| 20549 | 5 | `public String takeSkipFailure()` |  |
| 20565 | 1 | `public GameFiles.Result getLastSaveResult()` |  |
| 20567 | 1 | `public GameFiles getGameFiles()` |  |
| 20586 | 17 | `public GameFiles.Result[][] writeBooks()` | Writes the run out as plain text, one row a year and one row a decade, and each book's two tables again as CSV beside it (0.7.16). |
| 20614 | 18 | `public void sendBuildingSave()` | EVERY ID TO THE HIGHEST, NOT AS MANY AS THERE ARE (FR3, 2026-10-19). |
| 20635 | 17 | `public void loadBuildings()` |  |
| 20666 | 9 | `public void subtractCash(double amount)` | calculations |

### PAYING THE WORLD BACK (lines 20676-20852)

| line | len | member | says |
|---:|---:|---|---|
| 20703 | 1 | `double getForeignDebtRaisedThisMonth()` |  |
| 20704 | 1 | `public double getForeignPrincipalRepaidThisMonth()` |  |
| 20705 | 1 | `public double getForeignInterestPaidThisMonth()` |  |
| 20712 | 5 | `public void repayForeignPrincipal(double usd)` | A slice of USD principal, repaid. |
| 20723 | 8 | `public double localPer(String money)` | Local money per unit of one of the eight (CD8): the D$'s rate to the US$ for the US$ - the vault's, the figure every dollar path has always read - and that times the money's US$ per unit (the vault's cross rate, the d... |
| 20733 | 9 | `public void repayForeignPrincipal(double own, String money)` | A slice of principal repaid, in the money it is written in (CD8: the US$ goes through the one-argument form, as it always did). |
| 20759 | 5 | `public void payForeignInterest(double usd)` | A USD coupon. |
| 20766 | 9 | `public void payForeignInterest(double own, String money)` | A coupon, likewise, in the money it is written in (CD8: the US$ goes through the one-argument form, as it always did). |
| 20837 | 1 | `public double getCityPaperUnsettled()` | What the bank owes the treasury for paper it has taken and not yet settled: sold between the presses and not yet paid for at the bottom of a month. |
| 20846 | 1 | `public double getCityPaperSettled()` |  |
| 20847 | 1 | `double getCityDebtRaisedThisMonth()` |  |
| 20848 | 1 | `public double getCityPrincipalRepaidThisMonth()` |  |
| 20850 | 1 | `public double getBankPrincipalRepaidThisMonth()` | ...of which the commercial bank's share, which is what it takes at the settle (0.7.1). |

### THE HOLDERS ARE PAID (0.7.1) (lines 20853-20978)

| line | len | member | says |
|---:|---:|---|---|
| 20910 | 1 | `public double getCouponsToHouseholds()` |  |
| 20911 | 1 | `public double getPrincipalToHouseholds()` |  |
| 20912 | 1 | `public double getHouseholdsBoughtPaper()` |  |
| 20913 | 1 | `public double getCouponsToFirms()` |  |
| 20914 | 1 | `public double getPrincipalToFirms()` |  |
| 20915 | 1 | `public double getFirmsBoughtPaper()` |  |
| 20916 | 1 | `public double getCouponsToWorld()` |  |
| 20917 | 1 | `public double getPrincipalToWorld()` |  |
| 20918 | 1 | `public double getWorldBoughtPaper()` |  |
| 20919 | 1 | `public double getPaperBoughtFromWorld()` |  |
| 20930 | 7 | `private double[] holderShares(Debt paper, double owed)` | Of a payment on this paper, the households', the central bank's and (CD2, slice 4) the businesses' and (slice 5) the world's shares, struck before it: each holder's principal over what is outstanding, times the payment. |
| 20939 | 16 | `public void payDomesticCoupon(Debt paper, double owed)` | A coupon on the city's own paper, split by holder. |
| 20957 | 21 | `public void payDomesticPrincipal(Debt paper, double owed)` | Principal on the city's own paper, split by holder: the bank's through subtractCash(), the rest paid now and taken off their holdings. |

### the desk, for the households (lines 20979-21103)

| line | len | member | says |
|---:|---:|---|---|
| 20989 | 28 | `private void desksBuysHouseholdPaper(double face, double cash, double heldBefore)` | THE BANK BUYS THE HOUSEHOLDS' PAPER (0.7.1), for the waterfall, the spread gone, or a household on its way out of the city: the fraction face / heldBefore for this much cash, off each line's household face, onto the b... |
| 21026 | 26 | `private void desksBuysFirmPaper(double face, double cash)` | THE BANK BUYS THE BUSINESSES' PAPER (CD2, slice 4), for the spread gone, a sector that borrows, or one that wants the money: this much face for this much cash, off every piece's businesses' share pro rata, onto the ba... |
| 21066 | 24 | `private double desksBuysWorldPaper(double face)` | THE BANK BUYS THE WORLD'S PAPER (CD2, slice 5), when the hot money leaves and takes it with it (worldPaperLeavesWithTheMoney()): this much face, off every piece's world share pro rata, onto the bank's book with the un... |
| 21099 | 4 | `private void worldPaperLeavesWithTheMoney(double stockBefore)` | ...AND THE PAPER LEAVES WITH THE MONEY (CD2, slice 5, D7). |

### THE HOUSEHOLDS TAKE THEIR SHARE (0.7.1) (lines 21104-21289)

| line | len | member | says |
|---:|---:|---|---|
| 21128 | 42 | `private double householdsTakeTheirShare()` |  |
| 21180 | 8 | `private void restrikeBankDiscount(double unearnedBefore, double faceBefore, double bankPaid)` | BK1: books the bank's gain or loss from a line's pooled discount re-blending (Bank.restrikeDiscount()): what its paper gained in face since the snapshot, less what it paid for it, less what its unearned discount rose ... |
| 21201 | 8 | `private void restrikeBankDiscountCarried(double carriedBefore, double bookBefore)` | BD1: books the bank's gain or loss from a line's discount moving the book's figure outside the settle (Bank.restrikeCarriedDiscount()): a reopening at a premium, or the desk handing the bank the whole line's discount ... |
| 21226 | 34 | `private double firmsTakeTheirShare(java.util.List<Debt> settling)` | THE BUSINESSES TAKE THEIR SHARE (CD2, slice 4, D33), at the same settle and from the same allotment (Debt.allotFirmsCash(), the auction's fill for them at the clearing yield). |
| 21277 | 12 | `private double worldTakesItsShare(java.util.List<Debt> settling)` | THE WORLD TAKES ITS SHARE (CD2, slice 5, D7; star 2), at the same settle and from the same allotment (Debt.allotWorldCash(), the auction's fill for the world at the clearing yield - CapitalFlows' rule, the stock it wo... |

### THE HOLDINGS DIAL, AT THE TOP OF THE MONTH (0.7.1) (lines 21290-21787)

| line | len | member | says |
|---:|---:|---|---|
| 21362 | 44 | `private void openMarketOperation()` |  |
| 21416 | 44 | **type** `public record HoldingsPlan(double move, double face, double price, double unearned, double weight, java.uti...` | WHAT THE HOLDINGS DIAL WOULD MOVE (ASH3, Jerus's Ashbourne finding 13): the decision of openMarketOperation(), struck apart from its trade so the Bank's side of it can be read before the press as the press books it. |
| 21423 | 1 | `public boolean isEmpty()` _(in Game.HoldingsPlan)_ | True when the dial moves nothing at the press. |
| 21426 | 1 | `public boolean centralBankBuys()` _(in Game.HoldingsPlan)_ | True when the central bank is the buyer: the bank gives the paper up. |
| 21429 | 1 | `public boolean movesTheBank()` _(in Game.HoldingsPlan)_ | True when some face changes hands with the commercial bank. |
| 21442 | 3 | `public String saleWords(String face)` _(in Game.HoldingsPlan)_ | The central bank's sale in the Policy screen's words, after "the commercial bank takes" (PolicyScreen.holdingsBankWords()), with `face` the face as the screen writes money: an estimate at today's prices and no bound, ... |
| 21450 | 3 | `public String buyWords(String face)` _(in Game.HoldingsPlan)_ | The central bank's purchase in the same words, after "the commercial bank gives up" (PolicyScreen.holdingsBankWords()): an estimate, as the sale's is (REV-GM1, delta 4: no exact face on the screen), since the press bo... |
| 21466 | 13 | `public HoldingsPlan holdingsPlan()` | What the dial would do at the next press, read now: the plan openMarketOperation() executes, on the book as it stands. |
| 21481 | 71 | `private HoldingsPlan holdingsPlan(double ranOff)` | The step given what ran off past the dial at this press: pure, and the whole of openMarketOperation()'s deciding. |
| 21571 | 7 | `public double pressRoom()` | The most the next open-market sale may fetch, the one figure the Policy screen's quote and the press's sale both read (holdingsPlan()): the central bank's reserves, projected in the month's own order from where the mo... |
| 21586 | 1 | `double getPressRoomMet()` | ...read. |
| 21592 | 1 | `HoldingsPlan getPressPlanMet()` | ...read. |
| 21595 | 1 | `boolean isTreasuryAhead()` | Whether the next press's settlement with the treasury is still ahead (treasuryAhead), for the checks. |
| 21598 | 1 | `void interruptPressForTest()` | A month left between the treasury's settlement and the press (an exception, a stopped run), for the checks: the phase it leaves. |
| 21607 | 5 | `private void startBetweenMonths()` | The month's phase for the press, put back where a city begins between months: a new world (buildWorld()) and a load (readTheSave()). |
| 21622 | 13 | `static double[] cutSaleToRoom(double room, double price, double[] faceOf, double[] priceOf, int[] months)` | A central bank's sale of its paper cut to the reserves it is paid in (NO MORE THAN IT MADE, GM1): every piece's face cut in place by one share, a billionth under room / price, and its price with it (a piece's price is... |
| 21641 | 1 | `public double bankGainOnHoldingsMove()` | What the dial's move at the next press books to the commercial bank, struck now: its gain on the face it gives up to the central bank (negative: its loss, the paper being worth less than the book carries it at), or wh... |
| 21644 | 5 | `public double bankGainOnHoldingsMove(HoldingsPlan plan)` | ...on a plan already read. |
| 21651 | 1 | `public double bankRatioAfterHoldingsMove()` | Its capital on the measure the Bank tab shows (Bank.bindingRatio()) once the dial's move at the next press is booked and the book re-weighed; as it stands where the dial moves nothing of the bank's. |
| 21654 | 6 | `public double bankRatioAfterHoldingsMove(HoldingsPlan plan)` | ...on a plan already read. |
| 21670 | 30 | `private double buyPaperFromHouseholds(double wanted)` | The rest of a purchase the bank could not fill, from the households' term paper (0.7.15; see THE HOLDINGS DIAL, AT THE TOP OF THE MONTH): pro rata across the pieces they hold that are settled and pay no principal this... |
| 21713 | 30 | `private double buyPaperFromFirms(double wanted)` | The rest of a purchase the bank and the households could not fill, from the businesses' term paper (CD2, slice 4): the households' path with the businesses' share in its place - pro rata across the pieces they hold th... |
| 21757 | 30 | `private double buyPaperFromWorld(double wanted)` | The rest of a purchase the others could not fill, from the world (CD2, slice 5): the businesses' path with the world's share in its place - pro rata across the pieces it holds that are settled and pay no principal thi... |

### THE CENTRAL BANK ROLLS ITS OWN, AT ISSUE (0.7.15, round 2) (lines 21788-22112)

| line | len | member | says |
|---:|---:|---|---|
| 21896 | 1 | **type** `private record ParAlone(RollsInto into, double par, DebtQuote quote)` | Its par alone in one paper, on the terms of the rollover's quote for it. |
| 21899 | 5 | `private static double centralBankShareOf(Debt paper, double principal)` | Its share of a payment of this much principal on this paper: the principal times what it holds over what is outstanding - the split the payment makes (holderShares()). |
| 21906 | 6 | `public double centralBankParFallingDue()` | The central bank's par in what falls due next month, whether it rolls it or not. |
| 21918 | 5 | `public double centralBankOverItsDial()` | How far the central bank's holding is over its dial: what it holds past the dial's share of the term paper, or nothing within the holdings step's own tolerance (openMarketOperation()). |
| 21930 | 4 | `private double centralBankRolls(double par)` | Of this much par of its own falling due, what it rolls at issue: all of it, less what it holds over its dial - and since CBK2 no more of that than the runoff's cap (CentralBank.runoffCap(): the pace, under runoff only... |
| 21936 | 4 | `private boolean termPaperSoldBetweenPresses()` | True if any of the city's own term paper has been sold between the presses and not yet settled: what the central bank's par is added on to. |
| 21949 | 23 | `private void strikeParAlone()` | At the press, with nothing to add its par on to: the paper each maturing piece it holds part of rolls into in the same structure (rollsInto(), at home), its par in each, priced at the rollover's quote for that paper a... |
| 21980 | 103 | `private void rollCentralBankAtIssue()` | THE CENTRAL BANK'S ADD-ON, inside the month's window: the par struck at the press, added on to the city's term paper sold between the presses, pro rata to its face, each at its issue's price on each unit of face; or i... |
| 22095 | 17 | `private double auctionShareTake(double wanted, double rolled)` | THE AUCTION SHARE INSIDE THE CAP (CBK2). |

### a buyback's holders outside the pools (lines 22113-22140)

| line | len | member | says |
|---:|---:|---|---|
| 22131 | 3 | `public double getBuybackUnsettled()` | What the treasury has paid out of the pools for a buyback and the audit has not yet seen leave. |
| 22136 | 1 | `public double getBuybackToHouseholdsUnsettled()` | ...and the households' part of it, which the press has already credited to their savings (MoneyAudit.householdsHeld(), HL1). |
| 22138 | 1 | `public double getBuybackToHouseholds()` |  |
| 22139 | 1 | `public double getBuybackAbroad()` |  |

### WHAT THE TREASURY ACTUALLY DID (lines 22141-22392)

| line | len | member | says |
|---:|---:|---|---|
| 22237 | 5 | `private void receiveUnclaimedCash(double amount)` | Actual unclaimed property or issuer cash; no receivable/mark credits this sink (HT1). |
| 22244 | 5 | `private void receiveInvestmentTax(String line, double amount)` | The household has paid this cash already, from a fill or its dividend (HT1). |
| 22255 | 6 | `void receiveHomeMarketCash(String line, double amount)` | HO1: cash the owners and their market pay the treasury (the property tax, at a closing the land transfer tax and the insurer's premium, a forced sale's property tax), named in the journal (TreasuryJournal's home lines... |
| 22263 | 5 | `double payHomeClaims(double amount)` | ...and what its insurance pays the bank on the owners' insured loans: a promise, as the landlords' claims are, journalled for the budget's line. |
| 22270 | 6 | `private void strikeHomeLines()` | The budget's home lines, from what the journal recorded since the last strike, press to press: the cash the bridge measures and no other (HO1). |
| 22278 | 19 | `private void takeTreasuryMonth()` |  |
| 22299 | 1 | `public boolean hasTreasuryMonth()` | True once a month has closed. |
| 22301 | 1 | `public double getTreasuryOpening()` |  |
| 22302 | 1 | `public double getTreasuryClosing()` |  |
| 22303 | 1 | `public double getTreasuryRaised()` |  |
| 22304 | 1 | `public double getTreasuryRepaid()` |  |
| 22305 | 1 | `public double getTreasurySurplus()` |  |
| 22308 | 1 | `public double getTreasuryNotCash()` | What the balance charged or booked that the cash did not (CD3, CD7): the discount amortised, less the gain on paper retired and the exchange gain on the foreign debt. |
| 22319 | 1 | `public double getTreasuryCashSurplus()` | The part of last month's surplus that moved cash (SG1): the balance and the bridge's not-cash row, which is the bridge's own identity (surplus + not cash + raised - repaid + the rest = the cash's change). |
| 22322 | 1 | `public double getTreasuryChange()` | What the balance actually did, which is the figure a player watches. |
| 22332 | 3 | `public double getNetPosition()` | The city's net position (0.7.32, the Finances tab's THE BALANCE): its cash - below nothing when it is overdrawn - less the paper it owes and what its central bank has advanced it. |
| 22342 | 3 | `public double getNetPositionAtCarrying()` | The same net position with the paper at what the books carry it at (CD3, spec-city-debt.md 5.4): its face less the discount not yet worn off, plus any premium. |
| 22364 | 4 | `public double getTreasuryUnexplained()` | Everything the three named flows do not explain - the whole of the bridge's last row, "Everything else the treasury did". |
| 22376 | 3 | `public java.util.List<TreasuryJournal.Entry> getTreasuryJournal()` | Last month's journal: the non-budget movements by name, in the order they happened, signed as the treasury sees them. |
| 22381 | 1 | `public TreasuryJournal getTreasuryJournalBook()` | The journal itself, for the harnesses that read past the getter above. |
| 22389 | 3 | `public double getTreasuryResidual()` | What the journal does not explain: the residual after the three named rows AND the journal's lines. |

### FROM EARNED TO THE BUDGET (0.7.31) (lines 22393-22588)

| line | len | member | says |
|---:|---:|---|---|
| 22431 | 44 | `public java.util.List<TreasuryJournal.Entry> getEarnedToBudget()` | The steps from EARNED to the budget's balance, in the Government bridge's order, signed as they move EARNED (+ adds, - takes away); every line, at nothing too. |
| 22477 | 5 | `public double getEarnedResidual()` | What the steps leave between EARNED and the budget: the dials moved since the month was struck, and nothing in a month nobody moved one. |
| 22483 | 7 | `double[] treasuryMonthToSave()` |  |
| 22491 | 10 | `void restoreTreasuryMonth(double[] saved)` |  |
| 22535 | 1 | `double getHandOnPublicPay()` | The public payrolls the last strike debited, which the next sync hands the households (HL2); NaN before any strike. |
| 22537 | 1 | `double getHandOnPensions()` | ...the pensions the treasury paid. |
| 22539 | 1 | `double getHandOnWageTax()` | ...and the wage tax it struck, which the next sync charges. |
| 22542 | 10 | `private void keepHandOn(MoneyAudit.Result struck)` | Keeps what the households are handed on at the next sync from the strike that read it (HL2, item 4). |
| 22564 | 1 | `public double getPostAuditDrift()` | Money that moved after the audit struck. |
| 22567 | 1 | `public String getPostAuditDriftPool()` | Which pool moved most after the strike, for naming the culprit. |
| 22569 | 1 | `public double getPostAuditDriftWorst()` |  |
| 22570 | 1 | `public MoneyAudit.Result getLastMoneyAudit()` |  |
| 22571 | 1 | `public MoneyAudit.Households getLastHouseholdsAudit()` |  |
| 22572 | 4 | `public void InterestExpense(double amount)` |  |
| 22577 | 3 | `public DebtManager getDebtManager()` |  |
| 22582 | 5 | `public void printEndOfTurn()` |  |

### THE CENTRAL BANK AND THE TREASURY (0.7.0) (lines 22589-22902)

| line | len | member | says |
|---:|---:|---|---|
| 22657 | 52 | `private void settleTreasury()` | The treasury's month with its central bank, first thing - inside the audit's window, so every dollar made or destroyed here is one the month declares. |
| 22715 | 5 | `private void centralBankLentBack(double x)` | What the central bank lent the treasury back of a payment to it past its reserves (CentralBank, NO MORE THAN IT MADE; GM1): the treasury paid the whole, and the part past the money the bank has made is an advance on i... |
| 22735 | 3 | `public double treasuryPays(TreasuryLine line, double amount)` | EVERY PAYMENT THE TREASURY MAKES, through one door (0.7.0). |
| 22740 | 10 | `double treasuryPays(TreasuryLine line, double amount, String payee)` | ...and with whom a refusal is owed to - a sector's key, or null. |
| 22752 | 5 | `private void oweArrears(TreasuryLine line, String payee, double refused)` | Books what a discretionary line refused as owed on its key, and in the month's and the lifetime's refused counters: the one place arrears are made (treasuryPays(); owePrizes() in a month the books did not close). |
| 22766 | 4 | `public double discretionaryRoom()` | What the treasury may spend on something that is not a promise, now. |
| 22778 | 19 | `private void payDownArrears()` | Pays down what is owed, oldest first, out of cash above zero. |
| 22806 | 17 | `private double payStudentGrants(double bill)` | The month's student grants, arrears first. |
| 22833 | 6 | `private double payEiBenefits()` | The month's EI, struck again on the pool the month opens with at the dial as the player left it (Unemployment.restrikeBenefits()) and paid in full - a promise - at the top of the month, where the out of work are credi... |
| 22840 | 3 | `private static String arrearsKey(TreasuryLine line, String payee)` |  |
| 22844 | 8 | `private static TreasuryLine arrearsLine(String key)` |  |
| 22854 | 8 | `private Sector arrearsPayee(String key)` | Whose till an arrear is owed to: the named sector, or the builders for the construction lines. |
| 22864 | 1 | `public boolean hasArrears()` | True while anything is owed and unpaid. |
| 22867 | 5 | `public double getArrearsTotal()` | Everything owed and unpaid. |
| 22874 | 8 | `public java.util.Map<TreasuryLine, Double> getArrearsByLine()` | Owed and unpaid, by line - the Government tab's list, in TreasuryLine's order. |
| 22884 | 10 | `public double getArrearsOwedTo(String sectorKey)` | Owed and unpaid to one sector's till (0.7.55): every line payDownArrears() would pay it, by the payee it would pay. |
| 22896 | 1 | `public double getArrearsPaidTo(String sectorKey)` | What the treasury paid this sector's till of its arrears this month (0.7.55) - its statement's arrears line. |
| 22898 | 1 | `public double getArrearsRefusedThisMonth()` |  |
| 22899 | 1 | `public double getArrearsPaidThisMonth()` |  |
| 22900 | 1 | `public double getArrearsRefusedLifetime()` |  |
| 22901 | 1 | `public double getArrearsPaidLifetime()` |  |

### BUYING YOUR OWN DEBT BACK (lines 22903-23211)

| line | len | member | says |
|---:|---:|---|---|
| 22920 | 4 | `public double fairValueOf(Debt debt)` | What one piece is worth to somebody who does not care to hold it, right now: at the curve's rate for the months it has left (0.7.1) - DebtManager.marketValue(), the same curve it was issued on. |
| 22928 | 3 | `public BookDesk bookDesk()` | THE DEBT DESK (CD6): the book page's figures, a line a piece (BookDesk), at the published market. |
| 22936 | 4 | `public CityBalance cityBalance()` | The city's balance sheet (UX22, Finances' hub): the treasury and the fund against the book as carried. |
| 22942 | 3 | `public double bookCashCovers(Debt debt)` | What the cash pays of closing one line now at the holders' asks (UX22, the book's ticket): BookDesk.cashCovers() on the whole offerable face, quoted at rest. |
| 22947 | 3 | `public BookDesk.Line bookLine(Debt debt)` | ...and one line of it, for a line's page (CD6): at the same published market as bookDesk() (BookDesk.line()). |
| 22961 | 3 | `public double quoteRepurchase(Debt debt)` | What clearing the whole of one piece that can be cleared would cost right now (CD4): the reverse auction's price for everything its holders offer, the central bank's face excepted (D18), at any price - the sum of the ... |
| 22973 | 3 | `public double repurchaseGain(Debt debt)` | What the city would book as a gain (positive) or loss (negative) from clearing what quoteRepurchase() clears: the carrying value of that face less the price (CD3) - what the books hold it at against what buying it bac... |
| 22978 | 5 | `public double buybackOfferable(Debt debt)` | The face of a piece its holders can offer: the principal less the central bank's, which does not sell (D18); a dollar piece's all of it, the world's alone (D26). |
| 23007 | 3 | `public Buyback.Result quoteBuyback(Debt debt, double face, double maxPer100)` | THE REVERSE AUCTION, QUOTED (CD4, spec-city-debt.md section 6.2): what buying back this much face of one piece, at no more than this per 100, would take and cost, struck once on the market as it stands - nothing is mo... |
| 23014 | 27 | `public Buyback.Result quoteBuybackAtRest(Debt debt, double face, double maxPer100)` | The CD4 quote at the published market, shared by the dealing page and government advice. |
| 23048 | 4 | `public double bankBuybackGain(Debt debt, Buyback.Result q)` | What this buyback would book to the commercial bank, struck from its quote before it is paid (ASH3, Jerus's Ashbourne finding 13): the bank's price for the face it sells, less what its book carries that face at - the ... |
| 23054 | 4 | `public double bankRatioAfterBuyback(Debt debt, Buyback.Result q)` | The commercial bank's capital on the measure its tab shows (Bank.bindingRatio()) once the buyback is paid and the book re-weighed at the next press; as it stands where it sells nothing. |
| 23066 | 7 | `public Buyback.HonestLine honestLine(Debt debt, Buyback.Result q)` | THE HONEST LINE (CD6, spec-city-debt.md section 6.3), struck from a quote: a buyback's gain is real on the statement, but the cash to pay for it costs today's rate. |
| 23075 | 3 | `private static boolean takesTheWholePiece(double taken, double principal)` | True when this much face is the whole of a piece's principal: all of it but the dust that slices of a holding leave. |
| 23104 | 97 | `public Buyback.Result buyBack(Debt debt, double face, double maxPer100)` | Buys one bond back, in whole or in part, and takes what it bought off the books: the reverse auction of quoteBuyback(), struck and paid. |
| 23208 | 3 | `public double repurchaseDebt(Debt debt)` | Buys back everything the holders offer of one bond, at any price: the thin form of buyBack() the buttons before CD4 knew. |

### the call (CD4, spec-city-debt.md section 6.4; D22, D23, D24) (lines 23212-23352)

| line | len | member | says |
|---:|---:|---|---|
| 23225 | 3 | `public double rateVolatility()` | The volatility of the city's own short rate, a year (D23): the standard deviation of the monthly changes of History's "interestRate" series over the last CallTree.VOL_MONTHS, times the square root of twelve, never und... |
| 23236 | 7 | `public boolean canCall(Debt debt)` | True when this piece can be called now: a callable bond of the city's own, on the books, whose first call month has come (LongTermBond .isCallableNow()) and which has nothing unsettled - a line sold last month has buy... |
| 23245 | 3 | `public double callCost(Debt debt)` | What calling this piece costs: its outstanding principal, 100 per 100 (CallTree.CALL_PRICE), paid to every holder, the central bank's too. |
| 23255 | 3 | `public double callGain(Debt debt)` | What calling the line books as a gain (a loss below nothing) against its carrying value (CD6): what it is carried at less callCost() - the figure callLine() adds to the month's gain on debt retired (NationalAccounts.g... |
| 23266 | 4 | `public double callSaving(Debt debt)` | The present value a call would save (D24): the line's remaining payments at today's curve, as a bond that cannot be called, less what the call pays and less what selling the paper again costs - the auction's fee (issu... |
| 23277 | 4 | `public boolean worthCalling(Debt debt)` | True when calling this callable line is worth it (D24): the saving (callSaving()) passes CallTree.WORTH_CALLING of the face, 3%. |
| 23304 | 40 | `public double callLine(Debt debt)` | Calls one line whole at 100 (CD4): every holder is paid its face - the bank, the households, the businesses, the world and the central bank, which has no say in it (a call is the paper's own term, not a sale a holder ... |

### WHY LAND IS NOT IN THE RENT FLOOR (lines 23353-23441)

| line | len | member | says |
|---:|---:|---|---|
| 23421 | 20 | `public double marginalHousingCost()` | What it costs to supply one more person of dwelling capacity, today. |

### THE FOUNDING MONTH (HBS1, 2026-11-29) (lines 23442-25880)

| line | len | member | says |
|---:|---:|---|---|
| 23463 | 21 | `private void keepTheFoundingState()` |  |
| 23485 | 349 | `private void rebuildSimulationState()` |  |
| 23876 | 15 | `private static String refusal(int slot, DataSave loaded)` | Refuse a city whose ground cannot be drawn from the saved land centre and Earth data (E4). |
| 23901 | 27 | `private SaveConversions.Prepared prepareLoad(int slot, boolean reuseManagers)` | Why loadGameSave() must not rebuild the world for this slot, or null when it may (FW1, 0.8.37). |
| 23933 | 17 | `private void validatePrepared(int slot, SaveConversions.Prepared prepared, boolean reuseManagers) throws IOException` | Exercise every restore and derived rebuild before changing the city in play. |
| 23952 | 11 | `public void loadGame(int slot)` | Load game |
| 23965 | 10 | `private void loadGame(int slot, SaveConversions.Prepared prepared)` | Both public loaders consume the same completed parse; no converter runs twice during a load. |
| 23983 | 16 | `private OptionalReads.Outcome<byte[]> captureSavedMap(int slot)` | THE CITY MAP, READ BACK (0.7.60): the load pins the sidecar's compressed bytes, stamp and saved month. |
| 24000 | 22 | `private void readTheMap(int slot, Long stamp, Notice.SaveContext context)` |  |
| 24032 | 11 | `private void restoreOilPools(DataSave loaded)` | THE TWO OIL POOLS ON A LOAD (0.7.93, batch O10b; LandManager's THE TWO OIL POOLS): once the land is in place, the offshore pool's E as saved - or, on a save from before SAVE_FORMAT 35, the one pool's E charged to the ... |
| 24044 | 35 | `private void restoreLandOnTheWorld(DataSave loaded, double owned)` |  |
| 24081 | 1605 | `private void readTheSave(int slot, SaveConversions.Prepared prepared)` | The load itself; see loadGame(). |
| 25691 | 1 | `double warrantsCutAtLoadForCheck()` | ...for a harness: what the load in hand cancelled. |
| 25697 | 1 | `double[] transferCutAtLoadForCheck()` | ...for a harness: what the load in hand cut, or null. |
| 25714 | 7 | `private void afterTheRepair(double cut, double[] transfer)` | WHAT A SAVE FROM BEFORE THE RULE CARRIED, PUT RIGHT AT ITS LOAD (REV-FWR1 2, 6, 9; delta 3; delta 4 2): run once, at the load of a save that did not record what its transfer was struck on, whatever was cut (TreasuryFu... |
| 25728 | 4 | `void seedFundLedger()` | THE FUND'S COST BASIS FOR A SAVE FROM BEFORE IT (0.7.39; the project's spec-fund-0739.md, 3.5): each market lot and bond at its market value this month, flagged as such, the rescue lot exact from the counters, one TRA... |
| 25738 | 30 | `private boolean loadHistory(int slot, SaveConversions.Prepared prepared)` | The history already parsed and converted before the world was rebuilt. |
| 25770 | 8 | `private void clearLoadedHistory()` | An optional history that cannot be read starts empty, including the partner years already in memory. |
| 25780 | 3 | `private boolean restoreOwnedHistory(HistorySave loaded)` | Only observations proven to belong to this city reach model readers or the partner record. |
| 25784 | 17 | `private boolean restoreOwnedHistory(HistorySave loaded, int throughMonth)` |  |
| 25802 | 1 | **type** `private record HistoryInput(SavedHistory.Recovery selected, SavedHistory.Reference source, String hash, boo...` |  |
| 25805 | 14 | `private OptionalReads.Outcome<HistoryInput> historyInput(int slot)` |  |
| 25820 | 60 | `public void loadHistory(int slot)` |  |

### THE CURRENCY REFORM (lines 25881-25911)

| line | len | member | says |
|---:|---:|---|---|
| 25891 | 18 | `private void seedMoneyConstants(double unit)` | Seeds every money constant struck in founding dollars at a unit: the load path's list since the reform. |
| 25910 | 1 | `public Denomination getDenomination()` |  |

### THE MONEY'S EPOCH (REV-CUR1 delta 3, A, 2026-12-14) (lines 25912-26001)

| line | len | member | says |
|---:|---:|---|---|
| 25923 | 1 | `public int moneyEpoch()` | The money's epoch now, taken by a screen with the figures it draws. |
| 25930 | 8 | `public boolean inMoneyOf(int epoch, Runnable action)` | Runs a money-taking action whose figures were drawn in `epoch`, or refuses it when a reform has moved the money since: nothing is done and the inbox says to enter it again. |
| 25940 | 5 | `public boolean inToday(int epoch)` | Whether a gesture begun in `epoch` is of today's money; where not, the inbox's one line. |
| 25947 | 1 | `public MoneyDraft draft(double amount)` | A sum worked out now, in today's money (MoneyDraft): typed into a box on show, or read off the model as it is set. |
| 25954 | 10 | `public boolean current(MoneyDraft...sums)` | Whether every one of these sums is in today's money (REV-CUR1 delta 4), both of a pair together; where one was worked out before a reform, the inbox says to enter it again. |
| 25966 | 8 | `public boolean gate(MoneyDraft...sums)` | The gate a money-moving call passes its drafted sums through (Gated): current(), counted as a gate passed or refused, which the watch reads. |
| 25976 | 1 | `public boolean gate(int epoch)` | The gate for a quote or a gesture struck in `epoch`, whatever its sum, nothing included (REV-CUR1 delta 9, P2): counted, passed or refused. |
| 25979 | 1 | `public void moneyRefused()` | A money-moving call refused for a sum that is not the one its ask was quoted with (REV-CUR1 delta 5): the inbox says to enter it again. |
| 25986 | 1 | `public long refusals()` |  |
| 25989 | 6 | `private void refused()` | The inbox's one line for this reform, once. |
| 26000 | 1 | `public boolean reformCurrency(double factor, int epoch)` | reformCurrency() for a preview drawn in the money's `epoch` (REV-CUR1 delta 5, 3): a reform since, the automatic one included, refuses it with the inbox's line, its factor being of a money that has gone. |

### the bank's offer, the overdraft and the call, in the money of their press (REV-CUR1 delta 6, B): no money-moving call (lines 26002-26027)

| line | len | member | says |
|---:|---:|---|---|
| 26006 | 1 | `public boolean acceptPreferredOffer(int epoch)` | acceptPreferredOffer() for a press taken in the money's `epoch`: refused, with the inbox's line, when a reform has moved it since. |
| 26009 | 8 | `public boolean fundPreferredOffer(int epoch, boolean bond)` | The offer's shortfall raised on the build bond (`bond`) or the build bill and the offer accepted, for a press taken in `epoch`. |
| 26019 | 3 | `public<T> T onTheOverdraft(int epoch, double invoice, java.util.function.Supplier<T> order, T refused)` | onTheOverdraft() for a press taken in `epoch`: `refused`, nothing ordered, when a reform has moved the money since. |
| 26024 | 3 | `public double callLine(Debt debt, int epoch)` | callLine() for a press taken in `epoch`: nothing paid when a reform has moved the money since. |

### the screens' money-moving calls, each sum as a draft (REV-CUR1 delta 4): the gate is here, whatever page or path presses (lines 26028-26067)

| line | len | member | says |
|---:|---:|---|---|
| 26031 | 1 | `public double fundPayIn(MoneyDraft sum)` | fundPayIn() for a drafted sum, or nothing when it is of another money. |
| 26034 | 1 | `public double fundDrawOut(MoneyDraft sum)` | fundDrawOut() for a drafted sum, or nothing when it is of another money. |
| 26037 | 5 | `private boolean fundBuyShares(int company, MoneyDraft money, double limit)` | fundBuyShares() for a drafted sum, the gated door's body. |
| 26044 | 5 | `private boolean fundBuyBond(int bondId, MoneyDraft money, double limit)` | fundBuyBond() for a drafted sum, the gated door's body. |
| 26051 | 5 | `public boolean fundBuyPackages(LoanPackage.Kind kind, MoneyDraft money)` | fundBuyPackages() for a drafted sum. |
| 26058 | 1 | `public double buyForeignCurrency(MoneyDraft amount, String code)` | buyForeignCurrency() for a drafted local sum, or nothing when it is of another money. |
| 26061 | 1 | `public double sellForeignCurrency(MoneyDraft amount, String code)` | sellForeignCurrency() for a drafted sum, or nothing when it is of another money. |
| 26064 | 3 | `public Buyback.Result buyBack(Debt debt, MoneyDraft face, double maxPer100)` | buyBack() for a drafted face: nothing taken when it is of another money. |

### every money-moving call a screen makes, in the money of its gesture (REV-CUR1 delta 7, 2026-12-15) (lines 26068-26527)

| line | len | member | says |
|---:|---:|---|---|
| 26078 | 1 | **type** `public @ interface Gated` | A money-moving call in the money of its gesture: it takes the epoch first, and refuses one a reform has gone from. |
| 26087 | 1 | `public long gatesPassed()` | How many money-moving calls have passed the gate. |
| 26093 | 1 | `public long gatesRefused()` | How many money-moving calls the gate has refused. |
| 26096 | 5 | `public double[] moneyPrint()` | The city's money as the window's watch reads it round an input: its cash, its vault, what it owes, its stake in the bank and its fund, the fund's orders waiting and the cash they hold, and the bank's cash. |
| 26103 | 9 | `private<T> T gated(int epoch, java.util.function.Supplier<T> call, T refused)` | `call` for a gesture begun in the money's `epoch`; `refused`, nothing done and the inbox's line, when a reform has moved it since. |
| 26114 | 1 | `public int buyLandParcels(int epoch, java.util.List<Integer> ids)` | buyLandParcels() for a gesture begun in `epoch`: none bought when a reform has moved the money since. |
| 26117 | 3 | `public String handleForeignForCash(int epoch, String type, double cashNeededUsd, int duration, double rounding, boolean holdAsR...` | handleForeignForCash() for a gesture begun in `epoch`. |
| 26122 | 3 | `public String handleForeignForCash(int epoch, String type, String money, double cashNeeded, int duration, double rounding, bool...` | handleForeignForCash() in any of the eight moneys, for a gesture begun in `epoch`. |
| 26127 | 1 | `public boolean paveRoads(int epoch, long n)` | paveRoads() for a gesture begun in `epoch`. |
| 26130 | 3 | `public BuildResult buildStack(int epoch, BuildingsTemplate template, long quantity, boolean noConstruction)` | buildStack() for a gesture begun in `epoch`: FAILED, nothing built, when a reform has moved the money since. |
| 26135 | 1 | `public double resolveBank(int epoch)` | resolveBank() for a gesture begun in `epoch`: nothing paid when a reform has moved the money since. |
| 26138 | 1 | `public double defaultOnForeignDebt(int epoch, String because)` | defaultOnForeignDebt() for a gesture begun in `epoch`. |
| 26141 | 1 | `public String fitForCity(int epoch, BuildingsTemplate t, String pieceId)` | fitForCity() for a gesture begun in `epoch`: the refusal's words when a reform has moved the money since. |
| 26144 | 3 | `public MoneyText fitForCityWords(int epoch, BuildingsTemplate t, String pieceId)` | fitForCityWords() for a gesture begun in the supplied epoch. |
| 26149 | 1 | `public String handSiteAbroad(int epoch, String key)` | handSiteAbroad() for a gesture begun in `epoch`. |
| 26152 | 1 | `public boolean demolish(int epoch, BuildingsTemplate t, long n)` | demolish() for a gesture begun in `epoch`; refused, the hand's refusal says why. |
| 26155 | 1 | `public boolean buyOutAndDemolish(int epoch, BuildingsTemplate t, long n)` | buyOutAndDemolish() for a gesture begun in `epoch`. |
| 26158 | 1 | `public boolean restartShell(int epoch, int templateId)` | restartShell() for a gesture begun in `epoch`. |
| 26161 | 1 | `public boolean demolishShell(int epoch, int templateId)` | demolishShell() for a gesture begun in `epoch`. |
| 26164 | 5 | `private boolean handGated(int epoch, java.util.function.Supplier<Boolean> call)` | A hand on the city's buildings, gated: refused, getLastHandRefusal() gives the page its words. |
| 26171 | 3 | `public boolean fundBuyShares(int epoch, int company, MoneyDraft money, double limit)` | fundBuyShares() for a gesture begun in `epoch`, the sum drafted and the limit a price in it. |
| 26176 | 3 | `public boolean fundBuyBond(int epoch, int bondId, MoneyDraft money, double limit)` | fundBuyBond() for a gesture begun in `epoch`. |
| 26181 | 3 | `public boolean fundSellShares(int epoch, int company, double shares, double limit)` | fundSellShares() for a gesture begun in `epoch`, its limit a price in that money. |
| 26186 | 3 | `public boolean fundSellBond(int epoch, int bondId, double face, double limit)` | fundSellBond() for a gesture begun in `epoch`. |
| 26194 | 1 | `public boolean fundCancelOrder(int epoch, int i)` | fundCancelOrder() for a gesture begun in `epoch`. |
| 26197 | 1 | `public boolean fundCancelPackages(int epoch, LoanPackage.Kind kind)` | fundCancelPackages() for a gesture begun in `epoch`: the same. |
| 26200 | 3 | `public boolean canReformCurrency()` | Whether the reform button should be showing. |
| 26209 | 5 | `public static double afterReform(double figure, double factor)` | The reform's preview (UX22, the dials' reform row): what a figure in the city's money would read after reformCurrency(factor), struck as the reform strikes it (times 1 / factor), so the dials do not divide; the figure... |
| 26242 | 265 | `public boolean reformCurrency(double factor)` | Lops zeros off the currency: one new dollar for `factor` old ones. |
| 26518 | 4 | `boolean reformCurrencyForTest(double factor)` | The reform without the player's eligibility gates (price level and dated Bank of Canada), for a harness. |

### THE MONEYS REFORM THEMSELVES (CUR1, Jerus 2026-12-13, desk chat) (lines 26528-26599)

| line | len | member | says |
|---:|---:|---|---|
| 26535 | 1 | `public MoneyReform getMoneyReform()` |  |
| 26548 | 33 | `private void reformTheMoneys()` | The moneys' own reform, at the start of a month (nextMonth). |
| 26583 | 1 | `void reformTheMoneysNextMonthForTest(int cityZeros)` | The next month's start as a shared date with the city dropping this many zeros, for DenominationCheck's skip across it (the count is MoneyReformCheck's). |
| 26586 | 4 | `void reformTheMoneysNextMonthForTest(int cityZeros, java.util.Map<String, Double> levels)` | The same, with these moneys' prices against their founding's in place of the world's, for MoneyReformCheck's foreign drop alone. |

