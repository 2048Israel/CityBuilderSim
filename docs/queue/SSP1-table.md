# SSP1: every harness of main 0.9.310's whole suite on the quiet gate box (12-10, 04:01-05:12 UTC)

Wall seconds from AllChecks' times.tsv; CPU seconds from a sampler reading /proc every 2 s (a JVM a harness starts counts as
the harness's); where the CPU went from JFR on every harness, its samples shared out by the frames they stood in: month (a model
month played), model (the rest of the model), found (founding a city), render (Prism), fxlayout (JavaFX layout and CSS), ui (the
interface's own code), save, canvas (the map's). See docs/queue/SSP1-notes.md, Step 5.

319 harnesses, 12135 s of wall summed, 23784 s of CPU summed (the JVMs each harness started).
CPU by where it went, weighted by each harness's CPU: month 16456 s (69%), model 1827 s (8%), found 1649 s (7%), render 1276 s (5%), fxlayout 839 s (4%), ui 837 s (4%), save 463 s (2%), canvas 409 s (2%), other 22 s (0%)

| harness | wall s | CPU s | CPU/wall | where the CPU went (JFR samples) |
|---|---:|---:|---:|---|
| KeptCheck | 1299 | 2278 | 1.75 | month 72%, fxlayout 13%, ui 9% |
| PanelPagesCheck | 818 | 325 | 0.40 | render 39%, ui 31%, fxlayout 15% |
| CentralBankCheck | 717 | 981 | 1.37 | month 93%, model 6% |
| UiSteadyCheck | 524 | 224 | 0.43 | render 50%, fxlayout 19%, canvas 18% |
| MoneyPagesCheck | 460 | 403 | 0.88 | render 50%, fxlayout 24%, canvas 11% |
| FinancesPanelCheck | 393 | 227 | 0.58 | render 59%, fxlayout 21%, canvas 7% |
| CopperRefiningCheck (exit 1) | 362 | 737 | 2.04 | month 94% |
| DrawnEdgeCheck | 352 | 268 | 0.76 | ui 90% |
| PolicyPagesCheck | 312 | 243 | 0.78 | render 48%, fxlayout 18%, ui 13% |
| LongPlaytest | 304 | 548 | 1.80 | month 92%, model 6% |
| MapHooksCheck | 294 | 215 | 0.73 | render 29%, found 23%, canvas 20% |
| BooksPanelCheck | 244 | 360 | 1.48 | render 50%, fxlayout 20%, ui 15% |
| SlopeCheck | 232 | 401 | 1.73 | month 95% |
| BorrowScreenCheck | 225 | 155 | 0.69 | render 44%, canvas 21%, fxlayout 16% |
| PriceLevelCheck (exit 1) | 222 | 1091 | 4.92 | month 85%, model 7%, found 7% |
| ChainPictureCheck (exit 1) | 202 | 337 | 1.67 | month 97% |
| ConstructionPageCheck | 200 | 122 | 0.61 | render 28%, ui 24%, fxlayout 17% |
| SectorPictureCheck | 183 | 332 | 1.81 | month 95% |
| ShortSellingCheck | 171 | 318 | 1.86 | month 96% |
| FrameCheck | 160 | 85 | 0.53 | render 49%, canvas 23%, fxlayout 12% |
| MonetaryCheck (exit 1) | 132 | 248 | 1.89 | month 97% |
| OpeningPoliciesCheck | 127 | 95 | 0.75 | render 35%, found 25%, canvas 20% |
| AlertsCheck | 126 | 77 | 0.62 | render 26%, ui 23%, canvas 16% |
| ReloadCheck | 100 | 245 | 2.45 | month 81%, model 9%, save 9% |
| NeedsBarCheck | 99 | 45 | 0.46 | render 30%, canvas 21%, month 16% |
| MapCheck | 99 | 220 | 2.23 | model 51%, found 46% |
| OrderSearchCheck | 96 | 212 | 2.20 | month 96% |
| LandmassCheck | 93 | 240 | 2.58 | month 83%, found 10%, model 6% |
| RankingsCheck | 84 | 94 | 1.12 | month 28%, render 24%, ui 15% |
| SaveFileCheck | 76 | 265 | 3.51 | month 58%, model 31%, found 6% |
| GoldStandardCheck | 75 | 199 | 2.64 | month 70%, model 21%, save 8% |
| CausesOfDeathCheck (exit 1) | 66 | 193 | 2.90 | month 93%, model 5% |
| PassThroughCheck | 66 | 166 | 2.51 | month 89%, model 8% |
| HomeRailCheck | 65 | 174 | 2.67 | month 95% |
| GlobeCheck | 65 | 80 | 1.23 | found 100% |
| DeterminismCheck | 56 | 164 | 2.92 | month 84%, found 10% |
| AuctionCheck | 53 | 166 | 3.14 | month 94%, model 5% |
| BankFailureCheck | 51 | 142 | 2.77 | month 98% |
| PrizeCheck | 50 | 148 | 2.93 | month 96% |
| AutoBuildCheck | 46 | 140 | 3.03 | month 91%, model 5% |
| MapWaitCheck | 41 | 75 | 1.82 | model 36%, found 34%, render 10% |
| ReplayCheck | 41 | 118 | 2.86 | month 34%, render 19%, model 16% |
| PowerPlantsCheck | 39 | 89 | 2.27 | found 86%, month 11% |
| HousingDoorCheck | 38 | 146 | 3.81 | month 92%, model 6% |
| ExchangeRateCheck | 38 | 132 | 3.49 | month 93%, model 5% |
| SaveSlotCheck | 37 | 125 | 3.37 | month 47%, save 37%, model 16% |
| WorldMarketCheck | 36 | 45 | 1.25 | model 100% |
| BondPremiumCheck | 32 | 138 | 4.35 | month 94% |
| EducationCheck | 32 | 130 | 4.12 | month 94% |
| EssentialWorksCheck | 31 | 97 | 3.11 | month 51%, found 40%, model 7% |
| FundingPageCheck | 31 | 68 | 2.17 | render 33%, canvas 28%, fxlayout 15% |
| ScaleCheck | 31 | 120 | 3.87 | month 79%, model 17% |
| ForeignChoiceCheck | 31 | 104 | 3.38 | month 92% |
| NewGameCheck | 30 | 124 | 4.11 | month 74%, model 11%, found 10% |
| DenominationCheck (exit 1) | 30 | 110 | 3.67 | month 92% |
| ReadPathCheck | 30 | 120 | 4.01 | month 43%, model 42%, found 10% |
| PowerWiresCheck | 30 | 95 | 3.17 | found 65%, month 21%, model 12% |
| HomePowerCheck | 29 | 105 | 3.57 | month 98% |
| MoneyDatesCheck | 29 | 129 | 4.44 | month 91%, model 8% |
| DeathRecordCheck | 28 | 98 | 3.51 | month 78%, model 11%, save 9% |
| HealthCheck | 28 | 110 | 3.98 | month 96% |
| CurrencyRegimeCheck | 27 | 111 | 4.05 | month 94% |
| PlanCheck (exit 1) | 27 | 109 | 4.08 | model 52%, month 27%, found 21% |
| IssueCapCheck | 25 | 108 | 4.31 | month 91%, model 7% |
| HomeMarketCheck | 25 | 115 | 4.63 | month 64%, model 23%, found 8% |
| PackageCheck | 24 | 90 | 3.72 | month 88%, found 10% |
| FundCheck | 23 | 86 | 3.73 | month 69%, model 26% |
| HoldersCheck | 23 | 111 | 4.86 | month 89%, model 7% |
| SectorStatementCheck (exit 1) | 23 | 98 | 4.31 | month 86%, model 11% |
| GroundSkipCheck (exit 1) | 23 | 91 | 4.02 | month 91%, model 6% |
| HeldQuotesCheck | 22 | 70 | 3.14 | month 45%, model 33%, found 20% |
| LandNationsCheck | 22 | 80 | 3.64 | found 52%, model 33%, month 14% |
| BankCheck | 22 | 90 | 4.11 | month 89%, model 7% |
| InvestCheck | 22 | 87 | 4.03 | month 91%, model 7% |
| ForeignCheck | 21 | 106 | 4.93 | month 95% |
| LabourCheck | 21 | 93 | 4.37 | month 92% |
| CentralBankStatementCheck | 21 | 95 | 4.50 | month 93%, model 5% |
| EarthTerrainCheck | 21 | 33 | 1.59 | found 100% |
| HousingCheck | 21 | 101 | 4.84 | month 92% |
| PowerPlanCheck (exit 1) | 21 | 49 | 2.37 | found 67%, month 17%, model 15% |
| IslandLinkCheck | 21 | 100 | 4.83 | month 91% |
| BridgeCheck | 21 | 75 | 3.63 | model 50%, month 27%, found 21% |
| BuildAdviceCheck | 20 | 94 | 4.64 | month 67%, model 24% |
| SubstationCheck | 20 | 101 | 5.17 | month 82%, model 9%, found 8% |
| ForeignDebtCheck | 19 | 90 | 4.64 | month 94% |
| WorksFinanceCheck | 19 | 45 | 2.41 | found 70%, month 15%, model 14% |
| TreasuryCheck | 18 | 91 | 4.92 | month 90%, model 5% |
| OrderDoorCheck (exit 1) | 18 | 96 | 5.24 | month 91%, model 7% |
| CurveCheck | 18 | 79 | 4.36 | month 93% |
| DeskCheck | 18 | 77 | 4.34 | month 88%, save 6% |
| Village1900Check | 18 | 91 | 5.18 | month 82%, model 12% |
| ParkingCheck | 18 | 72 | 4.09 | month 85%, found 10% |
| FloatLinkCheck | 17 | 71 | 4.10 | month 92% |
| EarthFoundingCheck | 17 | 33 | 1.96 | found 95%, month 5% |
| HousingMarketCheck | 16 | 78 | 4.75 | month 71%, model 16%, found 11% |
| CapitalGainsCheck | 16 | 73 | 4.52 | month 76%, model 11%, found 11% |
| OilCheck (exit 1) | 16 | 74 | 4.54 | month 80%, model 10%, found 6% |
| SankeyCheck | 16 | 78 | 4.84 | month 72%, fxlayout 11%, found 6% |
| CreditCrunchCheck | 16 | 82 | 5.20 | month 88%, model 8% |
| MaterialsCheck | 16 | 75 | 4.81 | month 85%, found 8%, model 6% |
| BorrowCheck | 15 | 28 | 1.82 | model 88%, month 11% |
| ForeignCrewsCheck | 15 | 62 | 4.04 | month 91% |
| ResearchViewCheck | 15 | 68 | 4.46 | month 88%, model 6% |
| BankStanceCheck | 15 | 40 | 2.64 | model 60%, month 34% |
| MainLineCheck | 15 | 23 | 1.51 | found 57%, model 43% |
| CentralBankPaceCheck | 15 | 54 | 3.65 | month 55%, model 38% |
| RoadCheck (exit 1) | 15 | 65 | 4.41 | month 86%, found 6% |
| CapitalFlowCheck | 15 | 75 | 5.16 | month 94% |
| PromisesFlowCheck | 14 | 76 | 5.30 | month 87%, model 9% |
| TownGridCheck | 14 | 65 | 4.54 | month 90% |
| PopulationCheck | 14 | 74 | 5.25 | month 92% |
| FoundingSchoolsCheck | 14 | 64 | 4.62 | month 86%, found 7%, model 6% |
| KnownRedsCheck | 14 | 3 | 0.18 |  |
| WholesaleFundingCheck | 14 | 70 | 5.17 | month 93% |
| AshbourneMendsCheck | 13 | 69 | 5.14 | month 94% |
| HydrogenSteelCheck | 13 | 58 | 4.45 | month 87%, found 8% |
| InterventionCheck | 13 | 62 | 4.80 | month 97% |
| ClockCheck | 13 | 59 | 4.51 | month 87%, model 7% |
| HistoryCheck | 13 | 60 | 4.65 | month 47%, fxlayout 26%, model 12% |
| MoneyWordsCheck | 13 | 44 | 3.48 | month 40%, fxlayout 40%, model 7% |
| RES5Check | 12 | 46 | 3.69 | month 58%, found 27%, model 12% |
| WorldMoneysCheck | 12 | 61 | 4.93 | model 86%, month 12% |
| PartnersCheck | 12 | 63 | 5.15 | month 79%, model 13%, found 8% |
| ConstructionTrapCheck | 12 | 58 | 4.67 | month 91% |
| BuybackCheck | 12 | 57 | 4.65 | month 92% |
| BondCheck | 12 | 54 | 4.39 | month 83%, model 10% |
| LargeExposureCheck | 12 | 59 | 4.89 | month 89%, model 5% |
| HaulageCheck | 12 | 59 | 4.98 | month 78%, model 11%, found 8% |
| WantedPostsCheck | 12 | 53 | 4.48 | month 88%, model 7% |
| RealDollarCheck | 12 | 56 | 4.75 | month 90% |
| CrimeCheck | 12 | 62 | 5.29 | month 91% |
| Forms1900Check | 12 | 50 | 4.28 | month 80%, found 12%, model 5% |
| FoodProcessingCheck | 12 | 46 | 3.97 | month 82%, model 13% |
| LuxuryRetailCheck | 12 | 75 | 6.40 | month 91%, found 5% |
| ConstructionControlCheck | 12 | 56 | 4.86 | month 84%, model 9%, found 5% |
| LandCheck | 11 | 28 | 2.50 | found 49%, month 31%, model 19% |
| CallCheck | 11 | 54 | 4.92 | month 86%, model 7% |
| GatewayCheck | 11 | 17 | 1.59 | found 95%, model 5% |
| PolicyPreviewCheck | 11 | 46 | 4.34 | month 79%, model 9%, found 6% |
| WaterStaffCheck | 11 | 38 | 3.63 | month 65%, found 26% |
| InfrastructureCheck | 10 | 62 | 5.90 | month 86%, model 7% |
| InboxCheck | 10 | 52 | 5.04 | month 85%, found 10% |
| StaleCheck | 10 | 20 | 1.93 | model 100% |
| CurrencyCheck | 10 | 53 | 5.16 | month 90%, found 5% |
| GdpCheck | 10 | 56 | 5.53 | month 87%, found 6% |
| LandlordPortCheck | 10 | 46 | 4.56 | month 85%, found 9% |
| PostwarRecipeCheck | 10 | 40 | 3.97 | month 57%, found 25%, model 12% |
| PowerDrawCheck | 10 | 37 | 3.73 | month 59%, found 20%, model 17% |
| WaterFirstCheck | 10 | 41 | 4.09 | month 68%, model 17%, found 10% |
| BridgeMapCheck | 10 | 19 | 1.90 | found 92%, model 8% |
| ExchangeCheck | 10 | 56 | 5.69 | month 91% |
| InterestAbroadCheck | 10 | 43 | 4.44 | month 62%, model 30%, found 6% |
| FundLedgerCheck | 10 | 41 | 4.22 | month 70%, model 23%, found 5% |
| CardCheck | 10 | 44 | 4.58 | month 74%, model 13%, found 12% |
| FittingCheck | 10 | 49 | 5.02 | month 66%, model 17%, found 12% |
| BasketYearCheck | 10 | 53 | 5.55 | month 79%, found 10%, model 8% |
| RestructureCheck | 9 | 47 | 5.00 | month 88%, found 5% |
| SectorFlowCheck | 9 | 40 | 4.35 | month 85%, model 8%, found 5% |
| EquityCheck | 9 | 53 | 5.82 | month 95% |
| CentralBankCostCheck | 9 | 43 | 4.74 | month 86%, found 7%, model 5% |
| TruckRouteCheck | 9 | 15 | 1.66 | found 83%, model 9%, month 7% |
| CreditCheck | 9 | 38 | 4.38 | month 54%, found 38%, model 7% |
| GovernmentViewCheck | 9 | 50 | 5.76 | month 85%, found 5% |
| ModernRowsCheck | 9 | 34 | 3.92 | month 64%, found 18%, model 10% |
| SchoolAttendanceCheck | 8 | 45 | 5.27 | month 86%, found 6% |
| BuildCardCheck | 8 | 28 | 3.35 | month 48%, found 33%, model 15% |
| RefineryCheck | 8 | 37 | 4.43 | month 76%, model 15%, found 7% |
| ModernEngineeringCheck | 8 | 36 | 4.35 | month 39%, model 39%, found 18% |
| BusinessServicesCheck | 8 | 37 | 4.46 | month 86%, found 8% |
| HousingViewCheck | 8 | 35 | 4.20 | month 71%, model 16%, found 11% |
| EquipmentCheck | 8 | 33 | 4.00 | month 70%, model 13%, found 11% |
| WellCheck | 8 | 41 | 5.01 | month 79%, found 10%, model 8% |
| StaffingDrawCheck | 8 | 35 | 4.28 | month 76%, found 12%, model 9% |
| StaffingTieCheck | 8 | 38 | 4.70 | month 91%, found 6% |
| OilViewCheck | 8 | 37 | 4.65 | month 76%, found 14%, model 7% |
| SulphideLeachCheck | 8 | 37 | 4.66 | month 85%, found 10% |
| RateRuleCheck | 8 | 37 | 4.66 | month 75%, model 18%, found 6% |
| BankRulesCheck | 8 | 28 | 3.64 | month 81%, found 14% |
| GroceryCheck | 8 | 39 | 5.03 | month 72%, model 20%, found 5% |
| LicenceFeesCheck | 8 | 33 | 4.32 | month 51%, model 22%, found 21% |
| AshbourneCheck | 8 | 39 | 5.04 | month 89%, found 6% |
| OwnerCheck | 8 | 46 | 6.12 | month 91% |
| RailCheck | 7 | 33 | 4.50 | month 94% |
| YearBookCheck | 7 | 24 | 3.18 | month 88%, found 6% |
| SicknessCheck | 7 | 35 | 4.75 | month 86%, found 7%, model 7% |
| ManufacturingCheck | 7 | 40 | 5.52 | month 87%, found 10% |
| FoundingYardCheck | 7 | 32 | 4.46 | month 89%, found 8% |
| BuildersFirstCheck | 7 | 32 | 4.46 | month 90% |
| ChildcareCheck | 7 | 25 | 3.59 | month 84%, found 8%, model 8% |
| ZoningCheck | 7 | 36 | 5.23 | month 65%, found 25%, model 7% |
| ExpectationsCheck | 7 | 35 | 5.12 | month 81%, found 12%, model 6% |
| HouseholdFlowCheck | 7 | 28 | 4.04 | month 90%, found 7% |
| CarCheck | 7 | 22 | 3.36 | month 82%, found 13%, model 5% |
| BuildingStackCheck | 6 | 27 | 4.09 | month 77%, found 10%, model 10% |
| WorldCheck | 6 | 10 | 1.59 | found 96% |
| RefineryViewCheck | 6 | 21 | 3.35 | month 82%, found 9%, model 7% |
| ResearchPreviewCheck | 6 | 8 | 1.21 | model 100% |
| YoungBankCheck | 6 | 23 | 3.62 | month 83%, found 11% |
| DeathCareFirstCheck | 6 | 32 | 5.10 | month 87%, found 9% |
| GovernmentPlayerCheck | 6 | 25 | 4.05 | month 79%, found 12%, model 5% |
| WageLadderCheck | 6 | 22 | 3.75 | month 75%, found 15%, model 9% |
| PublicLicenceCheck | 6 | 21 | 3.60 | month 64%, found 18%, model 10% |
| RecipeCheck | 6 | 24 | 4.12 | month 71%, found 15%, model 13% |
| HistoricalLicenceCheck | 6 | 19 | 3.36 | month 46%, model 30%, found 18% |
| ArrivalMixCheck | 6 | 19 | 3.38 | month 89%, found 8% |
| HydroCheck | 5 | 27 | 4.93 | month 69%, found 24%, model 5% |
| GapFundingCheck | 5 | 16 | 2.93 | month 87%, found 7%, model 7% |
| HouseholdStageCheck | 5 | 21 | 3.93 | month 85%, found 11% |
| SectorsViewCheck | 5 | 16 | 3.02 | month 77%, found 18%, model 5% |
| PortCheck | 5 | 18 | 3.49 | model 47%, month 43%, found 9% |
| TradeBandCheck | 5 | 18 | 3.43 | month 78%, found 12%, model 7% |
| RunWorksCheck | 5 | 13 | 2.42 | month 74%, found 14%, model 12% |
| GoldMiningCheck | 5 | 14 | 2.65 | month 77%, found 17% |
| IslandRailCheck | 5 | 14 | 2.71 | found 77%, model 12%, month 11% |
| FreightViewCheck | 5 | 19 | 3.75 | month 87%, found 10% |
| DriverlessTruckCheck | 5 | 22 | 4.39 | month 73%, found 18%, model 9% |
| MortgageCheck | 5 | 14 | 2.90 | month 66%, found 17%, model 14% |
| ForestryCheck | 5 | 7 | 1.36 | found 73%, month 14%, model 13% |
| NewUnitCheck | 5 | 18 | 3.66 | month 49%, found 22%, model 13% |
| FarmlandReserveCheck | 5 | 16 | 3.33 | month 52%, found 36%, model 12% |
| HouseholdCheck | 5 | 20 | 4.12 | month 81%, found 13% |
| RobustnessCheck | 5 | 13 | 2.57 | month 72%, model 15%, found 8% |
| TimingCheck | 5 | 4 | 0.73 | model 100% |
| RailDrawCheck (exit 1) | 5 | 12 | 2.57 | found 79%, model 21% |
| IslandNetCheck | 5 | 8 | 1.78 | found 68%, model 32% |
| FieldOperatorsCheck | 5 | 15 | 3.17 | month 74%, found 16%, model 7% |
| EarthDepositsCheck | 4 | 6 | 1.44 | found 100% |
| OutsideCheck | 4 | 20 | 4.36 | month 77%, found 14%, model 7% |
| ER1Check | 4 | 18 | 4.11 | month 73%, found 15%, save 6% |
| PlantFreightCheck | 4 | 8 | 1.73 | month 76%, found 19%, model 5% |
| PowerViewCheck | 4 | 7 | 1.61 | month 61%, found 22%, model 12% |
| WoodProductsCheck | 4 | 11 | 2.43 | found 48%, month 45%, model 8% |
| PowerPriceCheck | 4 | 12 | 2.84 | month 81%, found 18% |
| PolicyCheck | 4 | 13 | 3.09 | month 78%, model 13%, found 10% |
| ChainViewCheck | 4 | 12 | 2.84 | month 75%, found 14%, model 10% |
| ChartCheck | 4 | 15 | 3.56 | month 74%, found 10%, model 8% |
| DiscoveryCheck | 4 | 18 | 4.14 | month 66%, found 17%, model 17% |
| ZoningViewCheck | 4 | 10 | 2.45 | month 78%, found 15% |
| AskProceedsCheck | 4 | 13 | 3.00 | month 60%, found 21%, model 11% |
| CarryTradeCheck | 4 | 9 | 2.24 | month 83%, found 12% |
| GapOrderCheck | 4 | 14 | 3.29 | month 83%, found 13% |
| AgricultureCheck | 4 | 12 | 2.85 | month 79%, found 11%, model 10% |
| RailDepotCheck | 4 | 15 | 3.56 | month 74%, found 18%, model 8% |
| IndustryViewCheck | 4 | 12 | 2.88 | found 53%, month 29%, model 17% |
| TradeCostCheck | 4 | 24 | 5.90 | month 96% |
| HouseholdMemoryCheck | 4 | 8 | 2.05 | month 79%, found 15% |
| FB13Check | 4 | 17 | 4.46 | month 42%, found 36%, model 22% |
| WaterPowerCheck | 4 | 13 | 3.42 | model 52%, month 34%, found 13% |
| DebtMoneysCheck | 4 | 12 | 3.22 | month 71%, found 18%, model 9% |
| SkipReportCheck | 4 | 12 | 3.36 | month 77%, found 19% |
| VaultMoneysCheck | 3 | 12 | 3.56 | month 55%, model 33%, found 12% |
| DebtExchangeCheck | 3 | 6 | 1.88 | month 71%, found 19%, model 8% |
| StepsCheck | 3 | 12 | 3.59 | month 43%, found 29%, ui 19% |
| FitoutCheck | 3 | 7 | 2.00 | month 46%, found 27%, model 19% |
| ElectrolyserCheck | 3 | 9 | 2.75 | month 72%, found 26% |
| PolicyOpenCheck | 3 | 6 | 1.84 | month 68%, found 20%, model 12% |
| RestaurantsCheck | 3 | 5 | 1.63 | month 78%, found 16% |
| MedicineCheck | 3 | 5 | 1.62 | month 67%, found 18%, model 15% |
| WorldDataCheck | 3 | 8 | 2.68 | model 96% |
| HungerCheck | 3 | 7 | 2.64 | month 80%, found 18% |
| SupplierCreditCheck | 3 | 8 | 2.78 | month 76%, model 14%, found 11% |
| HistoricalRecipeCheck | 3 | 10 | 4.04 | found 41%, month 39%, model 17% |
| QuarryingCheck | 2 | 5 | 2.12 | month 65%, found 29% |
| HousingChoiceCheck | 2 | 5 | 2.12 | month 51%, found 26%, model 23% |
| MonthPostsCheck | 2 | 5 | 2.25 | month 64%, found 23%, model 13% |
| PartnerCallsCheck | 2 | 3 | 1.48 | found 77%, model 23% |
| WaterCheck | 2 | 2 | 0.73 | month 70%, found 15%, model 12% |
| CementConcreteCheck | 2 | 3 | 1.50 | month 77%, found 16%, model 7% |
| CopperMiningCheck | 2 | 2 | 0.95 | month 59%, found 38% |
| CalendarCheck | 2 | 2 | 1.25 | month 75%, found 20%, model 5% |
| PegAnchorCheck | 2 | 2 | 1.15 | month 79%, found 18% |
| CoalMiningCheck | 2 | 4 | 1.90 | month 53%, found 39%, model 8% |
| HousingInventoryCheck | 2 | 2 | 1.00 | month 73%, found 22% |
| PlaytestFixCheck | 2 | 2 | 1.16 | month 73%, found 21%, model 6% |
| BuildMenuCheck | 2 | 2 | 0.89 | month 71%, found 23% |
| ChartFitCheck | 2 | 7 | 3.74 | fxlayout 89%, ui 11% |
| VanCheck | 2 | 2 | 0.84 | month 74%, found 24% |
| ObservationCheck | 2 | 2 | 1.00 |  |
| CrossingCheck | 2 | 3 | 2.00 | model 97% |
| NationsCheck | 1 | 2 | 1.79 | model 100% |
| EarthCheck | 1 | 3 | 2.46 | found 100% |
| GroundInputCheck | 1 | 0 | 0.00 | found 72%, model 28% |
| LandClassCheck | 1 | 0 | 0.00 | found 73%, model 27% |
| MarketClearCheck | 1 | 0 | 0.00 | found 92%, model 8% |
| MoneySignCheck | 1 | 0 | 0.09 | found 71%, save 12%, model 12% |
| ResearchCheck | 1 | 0 | 0.00 | found 79%, model 21% |
| CopperBufferCheck | 1 | 0 | 0.10 | found 67%, model 33% |
| UndemandedFeedCheck | 1 | 2 | 1.50 | found 57%, model 43% |
| GridCheck | 1 | 0 | 0.00 | model 71%, found 29% |
| WorldMeasuresCheck | 1 | 4 | 3.90 | model 100% |
| MiningCheck | 1 | 1 | 0.60 | found 92%, model 8% |
| BondFacesCheck | 1 | 0 | 0.10 | model 100% |
| JunctionCheck | 1 | 0 | 0.00 | model 100% |
| DistressBleedCheck | 1 | 0 | 0.00 | found 92%, model 8% |
| EnsembleCheck | 1 | 0 | 0.00 | model 100% |
| PowerFloorCheck | 1 | 0 | 0.00 | found 90%, model 10% |
| ToastCheck | 1 | 0 | 0.37 | fxlayout 100% |
| FoodIndustryCheck | 1 | 1 | 1.12 | found 90%, save 10% |
| CreditsCheck | 1 | 0 | 0.00 | model 100% |
| PackagingCheck | 1 | 0 | 0.00 |  |
| KeptSizesCheck | 1 | 0 | 0.00 | fxlayout 100% |
| KeptTextCheck | 1 | 0 | 0.43 | render 60%, fxlayout 20%, ui 20% |
| BuildingDataCheck | 1 | 0 | 0.00 | model 100% |
| GoldPriceCheck | 1 | 0 | 0.00 | model 100% |
| FormatsCheck | 1 | 0 | 0.83 | fxlayout 50%, ui 50% |
| QuayRailCheck | 0 | 0 | 0.00 | model 100% |
| BrandingCheck | 0 | 0 | 0.00 |  |
| BooksCheck | 0 | 0 | 0.00 |  |
| PowerDispatchCheck | 0 | 1 | 1.50 |  |
| MarketCheck | 0 | 0 | 0.00 |  |
| OrderBookCheck | 0 | 0 | 0.00 |  |
| DebtStatisticsCheck | 0 | 0 | 0.00 | model 100% |
| IndustryRingCheck | 0 | 0 | 0.00 | model 100% |
| QuayCraneCheck | 0 | 0 | 0.00 |  |
| SchoolingPageCheck | 0 | 0 | 0.75 |  |
| KeptTimingCheck | 0 | 0 | 0.33 |  |
| ConsumptionCheck | 0 | 0 | 0.00 |  |
| DialysisCheck | 0 | 0 | 0.00 | model 100% |
| SchoolingLadderCheck | 0 | 0 | 0.00 |  |
