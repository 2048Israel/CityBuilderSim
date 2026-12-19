# BuildingManager.java - 10,728 lines · 382 methods · 9 constants · model

`ham/citybuildersim/BuildingManager.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The city's buildings: the catalogue of templates, the stacks standing and
> on site with the contracts the builders are working to and who placed
> them, the yard's material, and what the work costs today
> (nonMaterialCost(), since 0.7.19).

**Uses:** [JobType](JobType.md) (572), [BuildingsTemplate](BuildingsTemplate.md) (455), [Good](Good.md) (230), [BuildingType](BuildingType.md) (180), [BuildingsStacks](BuildingsStacks.md) (176), [ConstructionControl](ConstructionControl.md) (96), [BuildersShort](BuildersShort.md) (32), [CareType](CareType.md) (24), [EducationType](EducationType.md) (20), [Resource](Resource.md) (18), [RefineryFlow](RefineryFlow.md) (14), [WorksValue](WorksValue.md) (13), [Deposit](Deposit.md) (13), [SafetyType](SafetyType.md) (13), [Substations](Substations.md) (11), [Ports](Ports.md) (10), [FleetEconomics](FleetEconomics.md) (8), [StackCrew](StackCrew.md) (7), [WaterSettled](WaterSettled.md) (6), [FoundingSchools](FoundingSchools.md) (5), [Fitout](Fitout.md) (5), [BuildingInstance](BuildingInstance.md) (4), [Automotive](Automotive.md) (4), [ResearchCatalog](ResearchCatalog.md) (4), [HousingInventory](HousingInventory.md) (4), [BusinessInvestment](BusinessInvestment.md) (4), [Manufacturing](Manufacturing.md) (3), [BridgeWorks](BridgeWorks.md) (3), [HousingRecipe](HousingRecipe.md) (3), [Game](Game.md) (3)... and 7 more

**Used by (225):** [AdviceValueOracle](AdviceValueOracle.md), [AgricultureCheck](AgricultureCheck.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AshbourneCheck](AshbourneCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankFailureCheck](BankFailureCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksCheck](BooksCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BuildingsStacks](BuildingsStacks.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CarCheck](CarCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [Construction](Construction.md), [ConstructionBench](ConstructionBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EconomyManager](EconomyManager.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FleetEconomics](FleetEconomics.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [Founding](Founding.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundInputCheck](GroundInputCheck.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HousingCheck](HousingCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LongPlaytest](LongPlaytest.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBuildings](MapBuildings.md), [MapHooksCheck](MapHooksCheck.md), [MaterialsCheck](MaterialsCheck.md), [MedicineCheck](MedicineCheck.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [PackageCheck](PackageCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PlantFreightCheck](PlantFreightCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PortDivision](PortDivision.md), [Ports](Ports.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [RankingsCheck](RankingsCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recipes](Recipes.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [ReformPanelTwin](ReformPanelTwin.md), [ReformPayments](ReformPayments.md), [ResearchCheck](ResearchCheck.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [RestructureCheck](RestructureCheck.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SankeyCheck](SankeyCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [Sector](Sector.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md), [Sectors](Sectors.md), [SectorsViewCheck](SectorsViewCheck.md), [ServicesManager](ServicesManager.md), [ServicesScreen](ServicesScreen.md), [SicknessCheck](SicknessCheck.md), [SimulationEngine](SimulationEngine.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StrategicReserve](StrategicReserve.md), [SubstationCheck](SubstationCheck.md), [Substations](Substations.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeCostCheck](TradeCostCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [UtilitiesHandler](UtilitiesHandler.md), [VanCheck](VanCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 83 | THE LABOUR IN A PRICE KEEPS UP WITH WAGES (0.7.19) |
| 354 | · WATER DRAW, per building, in units of 10,000 gallons/month. |
| 556 | · HEALTHCARE |
| 596 | · · childcare, resized (0.7.71, batch N2) |
| 960 | · WHAT A LIGHT-INDUSTRY WORKER MAKES IN A MONTH |
| 1084 | · A FIFTH OF THE SIZE, EVERYTHING IN PROPORTION. The morning of |
| 1119 | · THE MATERIALS PLANT MAKES 160 UNITS A MONTH, from 400 (2026-09-10). |
| 1194 | · · THE COAL POWER PLANT, refigured (PW2; spec-electricity 2.3). A 325 MW |
| 1233 | · · WIND |
| 1369 | · · STEEL |
| 1435 | · · INFRASTRUCTURE |
| 1572 | · THE THINGS THAT CARRY PEOPLE (2026-09-16) |
| 1664 | · · RAIL |
| 1775 | · · AUTOMOTIVE |
| 1828 | · THE LUXURY SHOPS (2026-09-17) |
| 1904 | · THE KITCHENS (2026-09-18) |
| 2100 | · · MINING |
| 2184 | · · FUEL (0.7.62) |
| 2240 | · · THE REFINERY'S UNITS (0.7.80, batch O4) |
| 2512 | · · THE FILLING STATION (0.7.83) |
| 2542 | · · THE TANK FARM AND THE STRATEGIC RESERVE (0.7.85) |
| 2589 | · · THE PORTS (0.7.86) |
| 2707 | · · THE OIL AT SEA (0.7.91) |
| 2764 | · · THE INTEGRATED ROUTE (0.7.123, batch I4) |
| 2933 | · · IRON MINING BY TYPE AND SIZE (0.7.124, batch I5) |
| 3021 | · · COAL MINING (0.7.126, batch I6) |
| 3135 | · · QUARRYING AND CEMENT & CONCRETE (0.7.131, batch I7) |
| 3290 | · · COPPER MINING AND COPPER REFINING (0.7.133, batch I8) |
| 3483 | · · FORESTRY (0.7.138, batch I9) |
| 3569 | · · WOOD PRODUCTS (0.7.140, batch I10) |
| 3727 | · · HAULAGE (FR2, 2026-10-18) |
| 3788 | · · THE RAIL DEPOT (FR7, 2026-10-18) |
| 3827 | · · EDUCATION |
| 4040 | · · SAFETY |
| 4151 | · THE BANK |
| 4180 | · TWENTY-NINE STAFF - 278, then 69, now the figure the world has |
| 4241 | · BUSINESS SERVICES - THE THREE THE WORLD PAYS FOR |
| 4329 | · · And the one with a gate on it. Seventy-eight licensed engineers, at |
| 4361 | · MANUFACTURING - WHAT THE CITY MAKES OUT OF ITS OWN STEEL |
| 4531 | · · The machine plant, and the one that does NOT want a yard. Eight |
| 4573 | · · And the same trade at scale. Two and a half times the shop's output |
| 4603 | · AGRICULTURE - THE GROUND UNDER THE LOAF |
| 4706 | · · And the same thing at three times the size on two and a half times as |
| 4726 | · · And the one that escapes the clock. Twenty times a field's yield off |
| 4762 | · THE LIVESTOCK FARM, AND WHY IT IS THE DEAREST THING IN THE CATALOGUE |
| 4800 | · THE ELEVENTH SECTOR'S THREE PLANTS (2026-09-16) |
| 4958 | · · HYDRO STATION (HY1, id 144). Canada's power was mostly hydro from |
| 5010 | · · THE LONG BRIDGES (ET6, ids 145 to 147). A Highway Bridge, a Rail |
| 5056 | · · THE RESEARCH LABS (R4, ids 148 to 151; docs/studies/research-design.md 5.3). A Business Services building of Research... |
| 5128 | · · GOLD MINE AND MILL (GD4, next permanent id after R4) |
| 5148 | · · THE NEAR FUTURE (R6b, 2026-11-16; docs/studies/research-near-future.md 3, docs/queue/R6b-notes.md) |
| 5212 | · · THE POWER PLANTS AND THEIR FUELS (PW2, ids 167 to 171; RES3 takes |
| 5461 | EVERY BUILDING GETS THE CREW IT CAN USE (0.7.17) |
| 5706 | · the build-time floor (PW2) |
| 6220 | THE PLAYER'S HAND ON THE QUEUE (0.7.22) |
| 6547 | · DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129, batch T1-B) |
| 6702 | · THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2, 2026-11-30) |
| 6910 | · THE BUILDERS' OWN DEPOTS FIRST (0.7.130, batch T1-C) |
| 7840 | · ONE WAIT FOR A SITE (0.7.22, after the docs pass). Everything that |
| 8525 | · THE POSTS A SECTOR OFFERS (0.7.17, revised to Jerus's answer): the |
| 8914 | · THE POSTS HELD FOR ONE PASS (AP5, 2026-11-26) |
| 8967 | · THE MONTH'S SECTOR WALKS (AP6, 2026-11-26) |
| 9087 | · THE GRID UNITS' POSTS (ASH1 finding 9, 2026-11-27) |
| 9315 | BY SECTOR (2026-09-11, the sector template) |
| 9945 | THE SAME TWO SUMS, NARROWED TO ONE SERVICE. |
| 10374 | · Construction state for the save, keyed by template id. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 80 | `BuildingManager.MATERIALS_WORLD_PRICE` | `Good.MATERIALS.worldImportPrice()` | What a unit of construction material costs, in the city's money. |
| 5556 | `BuildingManager.CREW_SCALE_EXPONENT` | `0.70` | The power of a building's construction points its crew grows by: 1 - Bromilow's B. |
| 6168 | `BuildingManager.PREMIUM_DUST` | `1e-9` | The founding-money rounding cutoff for the premium left to distribute to sites. |
| 6592 | `BuildingManager.DEATH_CARE_FIRST` | `"Death care first while the dead wait"` | The page's words for the rule, which Plan.line() opens with: what it does and when. |
| 6777 | `BuildingManager.WATER_FIRST` | `"Water works first while water is short"` | The page's words for the rule, which Plan.line() gives its sentence under. |
| 7000 | `BuildingManager.BUILDERS_FIRST` | `"The builders' own depots first"` | The page's words for the rule, which Plan.line() opens with when a depot is on site. |
| 8927 | `BuildingManager.POSTS_EDITS` | `new java.util.concurrent.atomic.AtomicLong()` | Raised after every change to the stacks' posts or the list of stacks, in any city (AP5): transient, never saved. |
| 9264 | `BuildingManager.BASE_MATERIALS` | `36` | The public works yard: it produces this many units of materials a month on its own. |
| 10688 | `BuildingManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 21 | `private List<BuildingsTemplate> templates` |  |
| 22 | `private List<BuildingsStacks> stacks` |  |
| 23 | `private List<BuildingInstance> instances` |  |
| 24 | `private JobType[] jobTypes` |  |
| 37 | `private long foundingEndowments` | How many founding endowments the city holds (FW9, 2026-10-25): the hundred household places, the doctor, the nursery, the almshouse, the churchyard and the constabulary a city is founded with (getTotalHouseCapacity(),... |
| 42 | `private FoundingSchools foundingSchools` | The schools and the faculty the city was founded with (EDU2; FoundingSchools): one set for each founding endowment, as the care and the police are. |
| 47 | `private long constructionMaterials` | The yard's stock, in units: a long since SQ1b, as every figure a draw reads or reduces is (takeFromYard()), so that a month's draw past 2^31 units takes its share of it without a narrowing on the way. |
| 81 | `private double materialsCost` |  |
| 144 | `private BuildersWages buildersWages` |  |
| 237 | `private double expectedLevel` | The expected price level the templates' cash was last struck at (Expectations.getStruckLevel(), the level the last month ended on); 1.0 until Game re-strikes. |
| 346 | `private double exchangeRate` | The rate the goods are struck at (FC2): 1 until EconomyManager hands one. |
| 5326 | `private java.util.function.Consumer<BuildingsStacks> onScrap` |  |
| 5327 | `private final HousingInventory housing` |  |
| 5410 | `private java.util.function.Predicate<BuildingsTemplate> templateKnown` | The city's live knowledge (R2b); a standalone catalogue keeps every template available. |
| 5416 | `private java.util.function.BiPredicate<BuildingsTemplate, Integer> templateKnownIn` | ...and whether the city will know a template a number of months from now, by the calendar as it stands (PW3, THE NEED DATE in BuildAdvice: a plant the menu brings in time is one a planner can weigh). |
| 6090 | `private double materialsDue` | Units of material this month's building work drew on, summed over the sites by advanceConstruction() - the builders' purchase for the month, which Game.drawSiteMaterials() takes from the yard, the plant and the world. |
| 6099 | `private double revenueDue` | ...and what the same work earned of the builders' contracts. |
| 6106 | `private double pointsBuilt` | The points this month's advance actually put into buildings (0.7.17): the site output less what no site could use. |
| 6115 | `private double abroadPointsBuilt, abroadBill` | The foreign crews' work on the sites handed them this month, in points, and what the builders owe them for it (FC2b; ConstructionControl, G. |
| 6149 | `public static boolean HIS_PRICE` | R1g's switch (on unless -Dr1g.hisprice=off; ForeignCrewsCheck section 9 plays a twin with it off): the sites earn the contractor's points at his price. |
| 6152 | `private double homeEarned` | What the month's points earned of the sites' contracts at their own rates, the parts handed abroad (FC2b) apart: the stacks' home parts and the demolitions. |
| 6155 | `private double homeAllowance` | ...and of it the material allowance the home contracts priced in (BuildingsStacks.getLastHomeAllowance(); a demolition draws none). |
| 6158 | `private double foreignEarned` | ...and what the sites earned for the contractor's points this month, their material apart (R1g): his bill, but where the claiming sites' contracts ran out first. |
| 6161 | `private double foreignMaterial` | ...and the material allowance his share of the month's points earned with it, on top. |
| 6169 | `private double premiumDust` |  |
| 6242 | `private final ConstructionControl control` | The player's hand on the queue: the order, the rushes, the shells, the demolitions and the buy-outs. |
| 6247 | `private ConstructionControl.Events controlEvents` | What this month's advance left for Game to settle: the overtime worked, the orders stopped, the demolitions done. |
| 6271 | `public final java.util.List<String> keys` |  |
| 6273 | `public final double output` | The site output it was struck on. |
| 6275 | `public final double[] owed, rule, share, work` | Points owed; the rule's share (siteShares()); the share after the first group and the city's order; the work, overtime in. |
| 6276 | `public final java.util.List<ConstructionControl.Overtime> overtime` |  |
| 6277 | `public final double overtimePoints` |  |
| 6279 | `public final java.util.List<String> deathCareFirst` | The city's death-care sites served first because the dead wait, in the order served (0.7.129); empty when the rule is off. |
| 6281 | `public final double unburied` | ...and the dead lying unburied that put them there, as Healthcare counted them last month; 0 when the rule is off. |
| 6283 | `public final java.util.List<String> buildersFirst` | The builders' own sites served off the top of the month (0.7.130), in the stacks' order; empty when none is on site. |
| 6285 | `public final long buildersOnSite` | ...and the buildings on them: the depots the line counts. |
| 6287 | `public final java.util.Map<String, Double> waterFirst` | The city's water works served first because water is short (SW2), in the order served, and the points of each served first; empty when the rule is off. |
| 6289 | `public final double waterServed` | ...and the share of the water asked that was served, which put them there; 1 when the rule is off. |
| 6460 | `private Plan lastPlan` | The plan the last month's advance applied, or null when the player's hand was not on the queue and nothing was served first - no death care (0.7.129), no depot of the builders' (0.7.130), no water works (SW2): a month... |
| 6595 | `private java.util.function.DoubleSupplier unburied` | The dead lying unburied, as Game hands them (Healthcare.getUnburied()); null - a harness's bare manager - reads none. |
| 6780 | `private java.util.function.Supplier<WaterSettled> water` | The city's water as its last month settled it, as Game hands it; null - a harness's bare manager - reads none short. |
| 6994 | `private boolean buildersFirstOn` | Whether the rule is on: always, in the game; a harness's twin turns it off to measure the city without it. |
| 7014 | `private java.util.function.BiPredicate<BuildingsTemplate, Long> buildersCouldStaff` | Whether the city could staff n of the builders' depots, by their own plan's test (Sector.staffing(), MIN_STAFFABLE_TO_ORDER), as Game hands it; null - a bare manager - says yes. |
| 7022 | `private java.util.function.DoubleSupplier sitesAtEveryPost` | The builders' month for the sites with every post offered, as Game hands it (Game.getBuildingOutputAtEveryPost(), their planner's figure); null - a bare manager - reads none, and every depot is starved. |
| 7028 | `private java.util.function.DoubleSupplier priorityWork` | Finite work done ahead of sites, rather than a permanent reduction in throughput (R1d review). |
| 7046 | `private java.util.function.DoubleSupplier outputAtEveryPost` | The builders' whole month with every post offered, before the repairs, as Game hands it (Game.getConstructionOutputAtEveryPost(), FC1); null - a bare manager - reads none, and the premium and the foreign contractor ar... |
| 7063 | `static boolean buildersShortOn` | Whether the builders' scarcity price and the foreign contractor are on (FC1): always, in the game. |
| 7066 | `private java.util.function.DoubleSupplier foreignBook` | Where the foreign crews' book is read from (FC2; sectors.Construction.getForeignBook()), as Game hands it; null - a bare manager - reads none. |
| 8544 | `private java.util.function.ToDoubleBiFunction<String, JobType> offeredShare` | The share of a sector's posts of a job type it offers this month; null offers every post. |
| 8615 | `private final java.util.List<BuildingsStacks.Due> contractsDue` | ...and payer by payer (0.7.19): each order's share of the month's work, units and allowance. |
| 8626 | `public final String building` |  |
| 8627 | `public final long quantity` |  |
| 8629 | `public final HousingRecipe housingRecipe` | This one completion delivers quantity times this mix; null for non-housing. |
| 8631 | `public final long loose` | Of those, the ones no order fitted out (loose on site, BuildingsStacks): what they come with is decided at the finish (R1e). |
| 8633 | `public final java.util.Map<String, Long> without` | ...and of the rest, how many came without each piece, by id, as their orders froze them: unmodifiable (R1e). |
| 8635 | `final java.util.Set<String> looseFit` | Legacy fit at the start of its opening pass, before newer lots from this stack finish. |
| 8885 | `private java.util.function.Supplier<long[]> postsPast` | The posts per job type the sectors run past their buildings' (R0c, the horse form; sectors.Agriculture): Game hands in Sectors.postsPastBuildings(), null for none. |
| 8934 | `final long at` |  |
| 8936 | `final long[] everyPost` | Each job type's posts over the stacks, by ordinal. |
| 8938 | `final long[] grid` | The grid units' posts (Substations.isSubstation) of each job type, by ordinal: a stack sum like the sectors', the share applied live (ASH1). |
| 8940 | `final java.util.Map<String, long[]> bySector` | Each owning sector's posts of each job type, by ordinal. |
| 8942 | `final java.util.Map<String, List<BuildingsStacks>> stacksOf` | Each owning sector's stacks, in the list's order. |
| 8974 | `private transient volatile HeldPosts monthPosts` | Owned by the manager (not a thread's map, which could retain a discarded city through stack callbacks). |
| 9100 | `private java.util.function.DoubleSupplier gridShare` | The share of the grid units' posts the wires call for: handed in by Game; null offers every post. |
| 9388 | `private Game newUnitGame` | WHAT IS ON SITE, AS IT WILL OPEN (QN1, 2026-11-19). |
| 10472 | `public int templateId` |  |
| 10473 | `public String payer` |  |
| 10474 | `public boolean creditable` |  |
| 10476 | `public Double recovered` | The share of the tax on it the payer gets back; absent from a save written before the rebates, which read it off creditable. |
| 10477 | `public double value, units, allowance` |  |
| 10479 | `public double points` | The points of work its orders put on site still owed (FC2b); absent from an older save, which reads none. |
| 10481 | `public boolean abroad` | Whether it is a contract handed to the foreign crews (FC2b; BuildingsStacks.getAbroadContracts()), not a home one. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 19 | 10710 | **type** `public class BuildingManager` | The city's buildings: the catalogue of templates, the stacks standing and on site with the contracts the builders are working to and who placed them, the yard's material, and what the work costs today (nonMaterialCost... |

### THE LABOUR IN A PRICE KEEPS UP WITH WAGES (0.7.19) (lines 83-353)

| line | len | member | says |
|---:|---:|---|---|
| 137 | 6 | **type** `public interface BuildersWages` | What the builders' crews cost a point of output, today and at the founding ladder, both in today's money. |
| 139 | 1 | `double perPointToday()` _(in BuildingManager.BuildersWages)_ | A depot's posts at today's wages, over its points. |
| 141 | 1 | `double perPointAtFounding()` _(in BuildingManager.BuildersWages)_ | ...and at the founding ladder, PayTier, in today's unit. |
| 146 | 1 | `public void setBuildersWages(BuildersWages wages)` |  |
| 149 | 3 | `public double buildersWagePerPoint()` | What the builders' crews cost a point today (a depot's posts at today's wages, over its points): the bill a rushed site's overtime premium is struck on (0.7.22). |
| 154 | 4 | `public double buildersWageIndex()` | The builders' labour index: their wage bill a point today over at founding. |
| 159 | 6 | `private double buildersWageIndex(double then)` |  |
| 173 | 3 | `public double nonMaterialCost(BuildingsTemplate t)` | The non-material part of what one of these costs to build today (0.7.19): its cash cost, with its labour - its points at the builders' founding wage bill a point, never more than the whole cash cost - at today's build... |
| 181 | 3 | `public double nonMaterialCost(Fitout fit)` | ...for one building of an order's fitout (R1e): the same arithmetic on its own cash cost and points, the template's shell and the pieces it comes with (Fitout); the template's own figures, to the bit, for the whole te... |
| 186 | 3 | `double nonMaterialFloor(Fitout bare)` | A lower shell bill at either side of the builders' founding wages, valid for every equipment choice. |
| 190 | 6 | `private double nonMaterialCost(double cash, double points)` |  |
| 197 | 8 | `private double nonMaterialCost(double cash, double points, double then, double wageIndex)` |  |
| 207 | 6 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> nonMaterialCosts()` | Each template in one price calculation uses the same depot crew and wages. |
| 215 | 7 | `public double labourCost(BuildingsTemplate t)` | ...its labour part alone, at today's wages. |
| 240 | 3 | `public void setExpectedLevel(double level)` | Told by Game with every re-strike of the templates; anything not positive is ignored. |
| 245 | 1 | `public double getExpectedLevel()` | The level the cash costs are struck at. |
| 248 | 3 | `public double structureCost(BuildingsTemplate t)` | ...and with its materials at the world's price today: what it would cost to put up now, before the sales tax. |
| 262 | 6 | `public double basePricePerPoint()` | What the builders are paid for a point of work, beyond its material and its sales tax (0.7.19): the non-material price of the work on site, averaged over the points still owed; with nothing on site, of the repairs - t... |
| 278 | 3 | `public double basePricePerPointAtFounding()` | ...the same work at the founding's wages and level (FC2): each template's cash cost as the catalogue states it, in founding dollars (BuildingsTemplate.getFoundingCashCost(), which the price level and a currency reform... |
| 283 | 14 | `private double pricePerPointOf(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf)` | basePricePerPoint()'s average, each template's non-material cost read by `costOf`: over the points owed on site, or the standing city's mix with nothing on site. |
| 303 | 10 | `private double standingPricePerPointOf(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf)` | ...over the standing city's mix alone, whatever is on site (GDV2): each template's cost by its count standing, over their points; zero with nothing standing. |
| 321 | 3 | `public double worldPricePerPoint()` | The world's base price for a point of the same work, in the city's money (FC2): the founding's price for it (basePricePerPointAtFounding(); the D$ opened at par, ForeignAccounts.OPENING_PARITY) carried at the world's ... |
| 326 | 1 | `public double getExchangeRate()` | The rate the goods are struck at, as EconomyManager last handed it (setExchangeRate()): the D$ per US$ times the world's level. |
| 335 | 3 | `public double nonMaterialPricePerPoint()` | What a depot earns a point of work (FC1): basePricePerPoint() with the scarcity premium the orders pay while the builders are short (scarcityPremium()) - what Construction.estimatedMonthlyProfit() reads, so the premiu... |
| 339 | 5 | `public void setExchangeRate(double rate)` |  |
| 348 | 5 | `public BuildingManager()` |  |

### WATER DRAW, per building, in units of 10,000 gallons/month. (lines 354-5460)

| line | len | member | says |
|---:|---:|---|---|
| 383 | 12 | `public void initializeTemplates()` | Loads every building the game knows about. |
| 400 | 4890 | `public void initializeBuiltInTemplates()` | The definitions as code. |
| 5291 | 3 | `public void finalUpdateBuildings()` |  |
| 5296 | 3 | `public double getConstructionMaterialPrice()` | getters |
| 5302 | 5 | `public int[] stackOrder()` | The template ids of the stacks, in the order they stand: the order each was first bought (0.7.43; DataSave.getStackOrder()). |
| 5314 | 11 | `public void orderStacks(int[] ids)` | Stands the stacks in a saved order (0.7.43): each in the place its id holds in `ids`, any the order does not name after them in the order they stand. |
| 5330 | 1 | `public HousingInventory getHousingInventory()` | Physical recipe cohorts and their aggregate titles/occupants (RES2). |
| 5333 | 4 | `public void setOnScrap(java.util.function.Consumer<BuildingsStacks> listener)` | The fitting queue follows every stack's removals, told the stack after its counts fell; installed again by Game when its world is rebuilt (R1d). |
| 5338 | 3 | `public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction)` |  |
| 5347 | 8 | `public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit)` | ...with the order's fitout (R1e; Fitout): a fitout the order chose goes on site as the stack's newest lot (BuildingsStacks, THE ORDERS' EQUIPMENT ON SITE), which keeps its set and owes its points until it finishes. |
| 5356 | 36 | `private void placeStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit)` |  |
| 5398 | 5 | `public void addPreparation(BuildingsTemplate template, double points)` | Puts a foothill site's preparation on the template's stack as owed work (ET2; SitePreparation): called by Game once the order's stack exists (addStack()), with the points its quote carried. |
| 5405 | 3 | `public List<BuildingsTemplate> getTemplates()` | Every template, in load order. |
| 5419 | 4 | `public void setTemplateKnown(java.util.function.Predicate<BuildingsTemplate> known)` | Supplied by Game once, reading the current month and local discoveries on every query; a menu fixed here stays fixed ahead. |
| 5425 | 3 | `public void setTemplateKnownIn(java.util.function.BiPredicate<BuildingsTemplate, Integer> knownIn)` | The calendar ahead, supplied by Game after setTemplateKnown(): whether `t` is known `months` from now. |
| 5430 | 1 | `public boolean isTemplateKnown(BuildingsTemplate t)` | One rule for candidate lists and orders; the complete catalogue remains available for saves and accounting. |
| 5433 | 3 | `public boolean isTemplateKnownIn(BuildingsTemplate t, int months)` | Whether `t` will be known `months` from now (now itself for 0 or less). |
| 5438 | 5 | `public List<BuildingsTemplate> getKnownTemplates()` | Every building the city knows how to build now, in catalogue order (R2b). |
| 5444 | 11 | `public List<BuildingsTemplate> getTemplatesByCategory(EnumSet<BuildingType> categories)` |  |
| 5456 | 4 | `public void addInstance(BuildingsTemplate template)` |  |

### EVERY BUILDING GETS THE CREW IT CAN USE (0.7.17) (lines 5461-5705)

| line | len | member | says |
|---:|---:|---|---|
| 5572 | 39 | `public double[] siteShares(double siteOutput, BuildingsTemplate extra, int extraCount)` | Each stack's share of the month's site output, in the order of the stacks, by the rule above. |
| 5617 | 4 | `static double demolitionWeight(ConstructionControl.Demolition site)` | A demolition's crew by the rule above (0.7.22): its buildings times the crew one of them can use, by the points its own demolition is - the whole of them, as a building's crew is struck on the whole building. |
| 5623 | 4 | `public double[] siteShares(double siteOutput)` | The month's site output by the rule above, one share per stack. |
| 5634 | 25 | `static double[] waterFill(double output, double[] weight, double[] owed)` | One rate per unit of weight, each claimant capped at what it is owed, and what a capped claimant leaves shared among the rest by the same rule - the order a claimant runs out in is the order of owed over weight, so th... |
| 5661 | 3 | `static double weightOf(BuildingsTemplate t, long buildingsOnSite)` | A stack's crew by the rule above: its buildings on site times the crew one of them can use, its points to CREW_SCALE_EXPONENT. |
| 5677 | 3 | `public double waitFor(BuildingsTemplate t, long quantity, double siteOutput)` | Months an order would wait at this month's shares (0.7.17): what its stack would owe with it - the order's points, and whatever of the same building is on site ahead of it - over the share that stack would get of the ... |
| 5682 | 4 | `public double waitFor(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | ...with `extraPoints` more owed on the order's site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); waitFor() exactly for none. |
| 5695 | 4 | `public double waitOnSite(BuildingsTemplate t, double siteOutput)` | Months what is already on site of one building would wait at this month's shares (0.7.20): waitFor()'s rule with no order added - the stack's own points still owed over its weight's share of everything on site. |
| 5701 | 4 | `private double waitWith(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | waitFor()'s arithmetic, for an order of `quantity` - none, for what is on site alone - and `extraPoints` more owed on its site (ET2); never sooner than its build time allows (PW2, floorWait()). |

### the build-time floor (PW2) (lines 5706-6219)

| line | len | member | says |
|---:|---:|---|---|
| 5726 | 4 | `static double monthCap(BuildingsTemplate t, double pointsOnSite)` | The most a site of this building may be worked in a month: its points on site over its build time; unbounded for a building with none (PW2). |
| 5732 | 3 | `static double siteCap(BuildingsStacks s, double extraPoints)` | A site's cap (PW2): its buildings' points on site, and `extraPoints` more of them, over their build time, and all the preparation it still owes. |
| 5740 | 5 | `private double homeOwedOf(BuildingsStacks s)` | The points a stack owes that the city's crews' rule shares (FC2b): all it owes, less what is handed to the foreign crews on it (ConstructionControl, G. |
| 5751 | 5 | `private double homeCapOf(BuildingsStacks s, double extraPoints)` | siteCap() less the foreign crews' month on the site (FC2b): a site's build time is the site's, both crews together (PW2), so what they build of it in a month - the least of what they owe and their pace - is not the ci... |
| 5758 | 3 | `static double capped(double owed, double cap)` | What a site may take this month: all it owes when that is within its cap (a hair over is rounding, and taken, so the last month finishes it rather than holding it a month for the hair), else the cap. |
| 5763 | 9 | `double floorWait(BuildingsTemplate t, long quantity, double extraPoints)` | The order's own build-time floor (PW2), including the cap shrinking as units open; preparation stays in the crews' wait and negative extra points are equipment left off. |
| 5777 | 35 | `private static double siteFloor(BuildingsTemplate t, BuildingsStacks s, long more, double added, double progress, long first)` | The site's own build-time clock, projecting the existing monthly cap as completed units leave it (SW4). |
| 5814 | 4 | `private static double floorMonth(double months)` | A clock's integer month kept whole past floating-point arithmetic, as the opening readers' ceil(months - 1e-9). |
| 5820 | 12 | `private double crewWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | waitWith() before PW2: the crews' wait alone, no build time counted. |
| 5837 | 5 | `private static double orderPoints(BuildingsTemplate t, long quantity, double extraPoints)` | The points an order of `quantity` owes: its buildings' own, and `extraPoints` more on its site (ET2) - the buildings' alone, to the bit, for none. |
| 5844 | 47 | `private double ruleWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | The crews' rule's own wait, held steady, for an order of `quantity` - none, for what is on site alone: waitWith() before 0.7.130, and still, with no depot served first - and `extraPoints` more owed on its site (ET2). |
| 5893 | 4 | `public double shareOf(BuildingsStacks site, double siteOutput)` | One stack's share of the month's site output, by the rule above. |
| 5910 | 9 | `public double siteShareOfSector(String sector, double siteOutput, BuildingsTemplate extra, int extraCount)` | What one sector's sites would get of the month's site output, with an order counted as though it were already on site (0.7.17). |
| 5921 | 9 | `public double pointsOwedBySector(String sector)` | Points one sector's sites still owe (0.7.17). |
| 5938 | 6 | `public double monthsLeft(BuildingsStacks site, double perSiteOutput)` | Months until a site's last building finishes at a given per-site output: the points still owed over the pace. |
| 5958 | 3 | `public java.util.List<Completion> advanceConstruction(int constructionOutput)` | Runs the month's construction and reports what actually opened. |
| 5967 | 3 | `public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints)` | ...with `foreignPoints` of the month the foreign contractor's (FC1b; SimulationEngine passes his offer): the sites take the whole month as before, and a rushed site's overtime is struck on the city's own crews' part o... |
| 5976 | 107 | `public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints, double foreignPrice)` | ...and his book's price a point, {@code foreignPrice} (R1g; SimulationEngine passes his offer's): the sites earn his points at it - THE CONTRACTOR'S POINTS EARNED AT HIS PRICE, below. |
| 6092 | 5 | `public double takeMaterialsDue()` |  |
| 6108 | 1 | `public double getPointsBuilt()` |  |
| 6118 | 1 | `public double getAbroadPointsBuilt()` | The foreign crews' work on the sites handed them this month, in points (FC2b). |
| 6121 | 1 | `public double getAbroadBill()` | What the builders owe the foreign crews for it, in the city's money (FC2b): the points built at each site's price. |
| 6163 | 1 | `public double getForeignEarned()` |  |
| 6165 | 1 | `public double getForeignMaterial()` |  |
| 6171 | 3 | `void seedMoneyTolerance(double unit)` |  |
| 6176 | 43 | `private void earnAtHisPrice(int siteOutput, int foreignPoints, double foreignPrice)` | The premium, his bill less what his share of the month earned at the sites' rates, its material apart, earned ahead from the claiming sites. |

### THE PLAYER'S HAND ON THE QUEUE (0.7.22) (lines 6220-6546)

| line | len | member | says |
|---:|---:|---|---|
| 6244 | 1 | `public ConstructionControl getControl()` |  |
| 6249 | 5 | `public ConstructionControl.Events takeControlEvents()` |  |
| 6256 | 1 | `public double getOvertimePoints()` | The overtime's points this month past the sites' shares - negative from a rush's third month on. |
| 6270 | 80 | **type** `public static final class Plan` | One month's crews, site by site, as the advance applies them: the rule's share, the city's in the city's order, and a rushed site's month on overtime. |
| 6290 | 14 | `Plan(java.util.List<String> keys, double output, double[] owed, double[] rule, double[] share, double[] work, java.util.List<Co...` _(in BuildingManager.Plan)_ |  |
| 6311 | 8 | `public String line()` _(in BuildingManager.Plan)_ | The construction page's line where the order shows: DEATH_CARE_FIRST and how many lie unburied (0.7.129); BUILDERS_FIRST and their depots on site, with the death care beside them while the dead wait (0.7.130); WATER_F... |
| 6319 | 17 | `private String deadAndDepotsLine()` _(in BuildingManager.Plan)_ |  |
| 6337 | 1 | `public double shareOf(String key)` _(in BuildingManager.Plan)_ | This month's share of the crews, before any overtime. |
| 6339 | 1 | `public double workOf(String key)` _(in BuildingManager.Plan)_ | ...and the work the site does on it, overtime included. |
| 6341 | 1 | `public double owedOf(String key)` _(in BuildingManager.Plan)_ | Points still owed. |
| 6343 | 1 | `public double ruleOf(String key)` _(in BuildingManager.Plan)_ | The crews' rule's share, before the city's order. |
| 6345 | 4 | `public ConstructionControl.Overtime overtimeOf(String key)` _(in BuildingManager.Plan)_ | The month's overtime on one site, or null. |
| 6358 | 1 | `public Plan plan(double siteOutput)` | The month's crews at this site output, as the advance would apply them: siteShares(), then the city's share in the city's order (applyPriority()), then each rushed site's month on overtime. |
| 6365 | 93 | `public Plan plan(double siteOutput, double foreignPoints)` | ...with `foreignPoints` of `siteOutput` the foreign contractor's (FC1b): the shares are the whole month's, and a rushed site's overtime is struck on the city's own crews' part of its share alone - the month's own poin... |
| 6462 | 1 | `public Plan getLastPlan()` |  |
| 6470 | 14 | `static void applyPriority(double[] share, double[] owed, java.util.List<String> keys, java.util.List<String> order)` | A. |
| 6486 | 6 | `public java.util.List<String> citySiteKeys()` | The city's own sites on site, in the stacks' order and then the demolitions': the ones its order is set over. |
| 6499 | 19 | `java.util.List<String> citySiteKeysWith(String...ordered)` | ...and with these sites of the city's ordered (null for none): the order citySiteKeys() gives once they are placed, so a quote and the plan that follows it read one (SW2) - a building standing at its stack's place, on... |
| 6528 | 8 | `public java.util.List<String> cityOrder()` | ...in the order the city's crews serve them: the player's, or the stacks' order with none set - and while the dead wait, the city's death care at its top (0.7.129, DEATH CARE FIRST WHILE THE DEAD WAIT); and a depot of... |
| 6538 | 8 | `public int cityOrderFirst()` | How many of the city's order head it because they are served first (0.7.130): its death care while the dead wait, and its depots - what the page's arrows keep within. |

### DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129, batch T1-B) (lines 6547-6701)

| line | len | member | says |
|---:|---:|---|---|
| 6598 | 1 | `public void setUnburied(java.util.function.DoubleSupplier unburied)` | Told by Game: where the dead lying unburied are read from (0.7.129). |
| 6601 | 5 | `public double unburiedNow()` | The dead lying unburied, as last month settled them; 0 without the hook. |
| 6608 | 3 | `public static boolean servesTheDead(BuildingsTemplate t)` | Whether a template serves the dead: its care type is burial or cremation. |
| 6613 | 4 | `public boolean servesTheDead(String key)` | ...and a site's key: a stack of such a template. |
| 6622 | 6 | `java.util.List<String> deathCareAmong(java.util.List<String> sites)` | Of these sites, the ones served first while the dead wait - those that serve the dead, in the order given - or none when nobody lies unburied. |
| 6634 | 7 | `public java.util.List<String> deathCareFirst()` | The city's death-care sites served first this month, in the order served: empty when nobody lies unburied or none is on site - the rule is then off, and nothing it touches moves. |
| 6643 | 7 | `static java.util.List<String> firstTheDead(java.util.List<String> order, java.util.List<String> dead)` | An order with `dead` taken to its top, each group in the order it had; the order itself with none. |
| 6659 | 4 | `static void applyDeathCareFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys, java.util.List<Str...` | The city's share with no order of the player's, while the dead wait: what the rule gave the city's sites, together, handed first to the death care top down - each what it still owes, at most, of what is left - and wha... |
| 6670 | 31 | `static void applyCityFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys, java.util.List<String> ...` | ...and after the death care the water works while water is short (SW2): each the points it is served first, at most, of what is left, and the rest of what it owes beside the city's other sites by the crews' rule. |

### THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2, 2026-11-30) (lines 6702-6909)

| line | len | member | says |
|---:|---:|---|---|
| 6783 | 1 | `public void setWater(java.util.function.Supplier<WaterSettled> water)` | Told by Game: where the city's settled water is read from (SW2). |
| 6786 | 4 | `private WaterSettled waterNow()` | The city's water as its last month settled it; none short without the hook. |
| 6792 | 1 | `public double waterShortNow()` | The units of water a month asked and not served, as last month settled them; 0 without the hook. |
| 6795 | 1 | `private double waterServedNow()` | The share of the water asked that was served then; 1 without the hook. |
| 6798 | 1 | `private boolean waterRuleOn()` | Whether the rule may run: water is short, and the player has set no order of the city's sites. |
| 6801 | 1 | `public static boolean treatsWater(BuildingsTemplate t)` | Whether a template treats water: a water works, fresh or sea. |
| 6808 | 6 | `public java.util.Map<String, Double> waterFirst()` | The city's water works served first this month, in the order served, and the points of each: empty when water is not short, when the player has set an order, or when none of the city's on site would add any. |
| 6824 | 45 | `private java.util.Map<String, Double> waterFirst(java.util.List<String> city, java.util.Map<String, double[]> by, BuildingsTemp...` | ...of these city sites, as `by` has them ({crew's weight, points owed}, a quoted site's in place of what is on site): works by works, the buildings that would cover what is still short at what one would treat, the fre... |
| 6877 | 13 | `static long[] worksToCover(double shortUnits, double freshLeft, long[] on, double[] each, boolean[] sea)` | How many of each works on site would cover what is short, works by works in this order: `on` of each, one of which treats `each` a month, the `sea` ones without limit and the others, whatever their kind, no more betwe... |
| 6892 | 10 | `private static double behindTheFirst(String key, double owed, double deadOwed, java.util.Map<String, Double> water)` | The city's points ahead of a site's own by the rule, the part of its own served first with them: the death care's and the works' served first, or for one of those works no more than what comes before it and its own wh... |
| 6904 | 4 | `private static double restOf(String key, double owed, java.util.Map<String, Double> water)` | ...and what a site owes past what is served first: all of it for any but the works served first (SW2). |

### THE BUILDERS' OWN DEPOTS FIRST (0.7.130, batch T1-C) (lines 6910-7839)

| line | len | member | says |
|---:|---:|---|---|
| 6997 | 1 | `void setBuildersFirstForTest(boolean on)` | Harnesses only (BuildersFirstCheck): the twin without the rule, its depots crewed by the crews' rule alone - the counterfactual. |
| 7003 | 3 | `public static boolean addsToTheBuilders(BuildingsTemplate t)` | Whether a template adds to the builders' capacity: the Construction sector's, and it makes building work - a depot. |
| 7008 | 4 | `public boolean addsToTheBuilders(String key)` | ...and a site's key: a stack of such a template. |
| 7017 | 3 | `public void setBuildersCouldStaff(java.util.function.BiPredicate<BuildingsTemplate, Long> couldStaff)` | Told by Game: how the builders' planner tests a depot's posts against the city's workers (0.7.130). |
| 7025 | 1 | `public void setSitesAtEveryPost(java.util.function.DoubleSupplier sites)` | Told by Game: where the builders' month for the sites, every post offered, is read from (0.7.130). |
| 7030 | 1 | `public void setPriorityWork(java.util.function.DoubleSupplier points)` |  |
| 7032 | 1 | `private double priorityPoints()` |  |
| 7035 | 9 | `private double priorityWait(double wait, double siteOutput)` | The local crews alone fit equipment; a foreign contractor cannot work this delay off. |
| 7049 | 1 | `public void setOutputAtEveryPost(java.util.function.DoubleSupplier output)` | Told by Game: where the builders' whole month, every post offered, is read from (FC1). |
| 7052 | 1 | `private boolean buildersMonthKnown()` | Whether both months are known (FC1): with either unset - a bare manager in a harness - there is no premium and no foreign contractor, and every price reads what it read before. |
| 7069 | 1 | `public void setForeignBook(java.util.function.DoubleSupplier book)` | Told by Game: where the points the foreign crews have taken and not yet built are read from (FC2). |
| 7072 | 4 | `public double foreignBookPoints()` | The points the foreign crews have taken and not yet built (FC2): nothing with no book to read. |
| 7082 | 3 | `public double queueAtHome()` | The queue the city's own builders hold (FC2): everything owed on site and the work ahead of the sites, less the foreign crews' book - their points are theirs to build, at their own month - and the work handed to them ... |
| 7091 | 4 | `public double monthsQueued()` | The months of work queued at the pace the builders leave the sites (BuildersShort.monthsQueued(): the queue at home as it stands over the sites' month, every post offered); 0 with no month to read. |
| 7101 | 4 | `public double scarcityPremium()` | The premium a point's work carries over its price for the queue as it stands (BuildersShort.premium()), as a share of the price; 0 with no month to read, and 0 while the builders have no month at all, every post offer... |
| 7111 | 1 | `public double homePriceMultiplier()` | What work built at home is multiplied by (REV-FC2, the second review): one and the builders' own premium on the queue at home, never the foreign crews' share - a restart's shell, a demolition and a paving, which no qu... |
| 7119 | 13 | `public void noteAbroad(BuildingsTemplate t, double billed, double abroad)` | An order just billed on t's site (REV-FC2, the second review): {@code billed} points of it on site, {@code abroad} of them handed to the foreign crews' book (Game.processBuildOrder(), buildFor(), after Construction.ha... |
| 7134 | 5 | `private double liveClaims()` | The claims on the foreign crews' book of every site with points owed (noteAbroad()), in their own unit. |
| 7141 | 4 | `private double claimedPoints(BuildingsStacks s, double claims)` | A site's work on the foreign crews' book, in points (REV-FC2, the second review): his book in proportion to its claim; nothing for a site with no points owed. |
| 7151 | 4 | `public double abroadOwedOf(BuildingsTemplate t)` | The points of t's site on the foreign crews' book (REV-FC2, the second review): his book in proportion to the site's claim, never more than the points the site owes - what a cancel of it takes off his book once his mo... |
| 7157 | 9 | `public java.util.Map<Integer, Double> getAbroadOwedById()` | Each site's work on the foreign crews' book in points, by template id, for the save: only the sites with some. |
| 7173 | 6 | `public java.util.Map<Integer, Double> getAbroadClaimById()` | ...and the claims themselves, in their own unit, for the save (R1g): the sites the points above carry. |
| 7181 | 7 | `public void restoreAbroadClaims(java.util.Map<Integer, Double> byId)` | ...restored over the points where the save carries them (R1g); a save from before the key (null) keeps the points as the claims. |
| 7193 | 6 | `public void restoreAbroadOwed(java.util.Map<Integer, Double> byId)` | ...and restored from it, the points the claims. |
| 7205 | 3 | `public boolean foreignTradeOn()` | Whether the builders' price and the foreign crews are in force (FC2): both months known (buildersMonthKnown()) and a month of the builders' at all, every post offered. |
| 7217 | 5 | **type** `public record ForeignTerms(double sites, double output, double queueAtHome, double base, double world, doub...` | The foreign crews' terms as the city stands (FC2), each month read once - a read of the sites' month is the city's repairs worked out again, and a quote is struck often: the sites' and the builders' month at every pos... |
| 7220 | 1 | `public double monthsQueued()` _(in BuildingManager.ForeignTerms)_ | The months queued at home (BuildersShort.monthsQueued()). |
| 7235 | 2 | **type** `public record OrderAbroad(double fromMonths, double stepMonths, double thresholdMonths, long buildings, dou...` | An order's work abroad (REV-FC2's P1): its work past the threshold, point for point (BuildersShort.homeUnits(): the building the threshold falls in split, its points past it abroad), the buildings with any of it, and ... |
| 7238 | 3 | `public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of)` |  |
| 7249 | 4 | `public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of, java....` | ...with {@code siteAhead}, the points the orders before it in a run put on site, by template (REV-FC2, the second review; Game.buildRunInvoice()): each on its own template's stack, as placing them would, so the thresh... |
| 7255 | 3 | `OrderAbroad abroadOfOrder(ForeignTerms now, double pointsEach, long n, BuildingsTemplate of)` | One read-only quantity search shares the current terms across all its quotes. |
| 7260 | 26 | `OrderAbroad abroadOfOrder(ForeignTerms now, double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplat...` | A fit decision holds the current terms while each alternative projects its own order and the run's earlier sites. |
| 7288 | 4 | `public double basePerPointOf(BuildingsTemplate t)` | The base a point of t's work is priced on, before any premium: its non-material cost over its points, as basePricePerPoint() weighs each stack on site; NaN for no template or no points. |
| 7302 | 27 | `private double pricePerPointWith(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf, java.util.Map<BuildingsTemplate...` | pricePerPointOf() with {@code added} more owed on site, points by template (REV-FC2): what it reads once the orders are placed - the base a point (basePricePerPoint()) and, at the founding's, the world's (worldPricePe... |
| 7331 | 15 | `public ForeignTerms foreignTerms()` | The terms now; null with no trade on. |
| 7356 | 3 | **type** `public record AbroadTerms(String key, int templateId, String building, String payer, double share, double p...` | What a payer's share of one site's work would cost and take abroad now (FC2b; ConstructionControl, G. |
| 7366 | 28 | `public AbroadTerms abroadTermsOf(BuildingsTemplate t, String payer, double waitOutput)` | The terms a payer's share of template t's site would be handed to the foreign crews on, now (FC2b), its months at home read at {@code waitOutput} (siteMonths()). |
| 7403 | 27 | `public ConstructionControl.Abroad handSiteAbroad(AbroadTerms a, int month, double paid, double interestSaved, double earningsFo...` | The books' half of a handover (FC2b): the part of the payer's home contract the points handed are of its own points of the site moves to the foreign crews' part (BuildingsStacks.handAbroad(); FC3: the rest stays at ho... |
| 7432 | 1 | `private static double finiteOr0(double x)` | A figure for the saved record (REV-FC2b-1): itself when finite, else nothing - the save's Gson refuses an infinity or a NaN. |
| 7435 | 3 | `public double foreignExcessShare()` | The foreign crews' excess share at the curve's first point (BuildersShort.excessShare(): E x / p, capped). |
| 7440 | 3 | `public double thresholdMonths()` | The months queued at home past which an order's work goes abroad (BuildersShort.thresholdMonths() at foreignExcessShare()). |
| 7445 | 4 | `public double overflowAtHome()` | The queue at home past the threshold, in points (BuildersShort.overflow()): work its payers were quoted at home, which the city's builders keep (REV-FC2); nothing with no trade on. |
| 7457 | 5 | `public double foreignMonthNow()` | The foreign crews' month as the next offer would strike it now (BuildersShort.foreignMonth()): their book, in the threshold's months, never under the builders' largest depot; nothing with no trade on. |
| 7464 | 4 | `public double foreignExcessNow()` | Their excess share at that month (BuildersShort.excessAt(), the supply curve): what the work an order sends abroad now pays over the base price; the first point's with no trade on. |
| 7470 | 4 | `public double foreignPricePerPoint()` | What the foreign crews ask a point of work now, in the city's money (FC2): the base price and their excess at their month; nothing with no trade on. |
| 7480 | 3 | `public double exportPricePerPoint()` | What a point the city's builders sell abroad fetches now, in the city's money (FC2): the world's base for the work and the city's own excess on it (BuildersShort.exportShare()); nothing with no trade on, or while the ... |
| 7488 | 4 | `public double exportPriceOf(ForeignTerms t)` | ...on these terms: nothing with no trade on or past the knee; else exportPriceAtFounding() converted at the rate the goods are struck at (getExchangeRate()), the city's money. |
| 7505 | 6 | `public double exportPriceAtFounding()` | What a point the builders sell abroad fetches, in founding dollars (GDV2): the world's base price for the standing city's mix of work (its founding cost a point, BuildingsTemplate.getFoundingCashCost()) and the city's... |
| 7513 | 5 | `public boolean ordersGoAbroad()` | Whether an order placed now sends work abroad (FC2): the queue at home is at the threshold or past it; never with no trade on. |
| 7520 | 1 | `public double orderPriceMultiplier()` | What an order's non-material price (the work, the foothill's preparation, a run's works, a span, deep water) is multiplied by, struck once per quote on the queue as it stands: one and the premium at home, or the forei... |
| 7523 | 1 | `public double orderPriceMultiplier(double pointsAhead)` | ...with `pointsAhead` more on the queue than it holds: what the orders before this one in a run put there, which a run's invoice prices it on (Game.buildRunInvoice()). |
| 7526 | 3 | `public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n)` | ...for an order of `n` buildings of `pointsEach` points on the base as it stands (the founding's village, Founding.whatItBuys()): the four-figure form with no base a point to read. |
| 7538 | 3 | `public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n, BuildingsTemplate of)` | ...for an order of `n` buildings of `pointsEach` points (BA1): each building priced on the queue at home the ones before it in the order leave, at the premium while it stands within the threshold and at the foreign cr... |
| 7543 | 3 | `public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of)` | ...with {@code abroadAhead} of the points ahead handed abroad by the orders before it in a run (abroadOfOrder(); Game.buildRunInvoice()): what placing it after them asks. |
| 7548 | 4 | `public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of, jav...` | ...with the points the orders before it in a run put on site, by template (abroadOfOrder()'s six-argument form). |
| 7558 | 4 | `public double orderPriceMultiplier(OrderAbroad a, long n)` | ...on the order's terms abroad already read (AP8): Game.quoteBuild() reads abroadOfOrder() once for the multiple and the quote's work abroad, the same arguments, rather than once each (AP7's profile: 6.0% of slot 9's ... |
| 7568 | 28 | `double lowerOrderScarcityMultiplier(ForeignTerms terms, Fitout fit, long low, long high)` | Lower scarcity multiple for a fixed fit throughout a count interval. |
| 7599 | 13 | `double orderWaitFloor(BuildingsTemplate t, long lo, long hi, double points, double output)` | Even the largest eligible crew share in the range must finish the points already on the site and the smallest order in the range. |
| 7614 | 10 | `public double buildersOwnOwed()` | Points still owed on the builders' own sites served first (buildersOwnOnSite()): buildings on site over their points, less progress, as basePricePerPoint() counts each stack. |
| 7626 | 7 | `public double largestDepotPoints()` | The points to build the builders' largest depot: the most construction points among the templates that add to their capacity (addsToTheBuilders()); 0 with none. |
| 7642 | 3 | `public boolean goesFirst(BuildingsTemplate t, long extra)` | Whether t's site, with `extra` more of it ordered, goes first: the rule on, t a template that adds to the builders, the city able to staff what would be on site (buildersCouldStaff()), and that site starved - the crew... |
| 7647 | 18 | `private boolean goesFirst(BuildingsTemplate t, long extra, java.util.Map<String, double[]> projected)` | The same eligibility and starvation test on a quoted queue, before first-unit progress replaces full-site points. |
| 7667 | 10 | `public java.util.List<String> buildersOwnOnSite()` | The builders' own sites served first, in the stacks' order: every stack that adds to their capacity with buildings on site, whoever paid for them, while the city could staff them (goesFirst()). |
| 7684 | 8 | `public java.util.List<String> firstGroup()` | The first group this month, in the order the sites stand: the builders' own sites on site, and while the dead wait the city's death care beside them - or none, when no depot is on site (death care first is then the ci... |
| 7700 | 14 | `static double[] firstOffTheTop(double output, double[] weight, double[] owed, java.util.List<String> keys, java.util.List<Strin...` | The month with the first group served off its top: of the whole output, the group takes what it owes, or all of it if less, shared among its sites by the crews' rule (waterFill(), each by its crew's weight and no more... |
| 7716 | 6 | `public java.util.List<String> siteKeysOnSite()` | Every site with work on it: the stacks with buildings on site, and the demolitions. |
| 7724 | 5 | `public boolean isCitySite(String key)` | Whether a site is the city's own: a stack whose every order on site is the city's, or a demolition. |
| 7731 | 5 | `public BuildingsStacks stackOfKey(String key)` | The stack a site's key names, or null. |
| 7738 | 6 | `public String nameOfSite(String key)` | A site's name: its building's, "Demolishing" before a demolition's. |
| 7746 | 21 | `private void advanceDemolitions(Plan plan)` | D. |
| 7775 | 28 | `private void stopCancelled()` | C. |
| 7814 | 11 | `private void retirePaved(BuildingsStacks stack)` | F. |
| 7827 | 12 | `public void resumeShell(ConstructionControl.Shell shell)` | A shell put back on site (Game.restartShell()): its buildings, the work in them and what they still owe, onto its stack. |

### ONE WAIT FOR A SITE (0.7.22, after the docs pass). Everything that (lines 7840-8524)

| line | len | member | says |
|---:|---:|---|---|
| 7876 | 4 | `private boolean handOn(String key)` | Whether the player's hand times this site: a city site while an order is set, or a rushed one - or, since 0.7.129, any city site while the city's death care is served first (DEATH CARE FIRST WHILE THE DEAD WAIT), or i... |
| 7887 | 12 | `public double siteMonths(String key, double siteOutput)` | Months a site on site would take at today's queue: its points over its weight's share of everything on site, by the rule held steady - or as the player's hand times it (handWait()). |
| 7901 | 3 | `private static double floored(double wait, double floor)` | A wait no sooner than its build time's floor (PW2); NaN and MAX_VALUE pass as they are. |
| 7911 | 17 | `public double siteUnitMonths(BuildingsTemplate t, long units, double siteOutput)` | The quoted opening of the nth unit already on a site. |
| 7933 | 3 | `private static double unitFloor(BuildingsStacks s, long units, long more)` | The first `units` on a site's own build-time clock (PW2), with `more` ordered: floorWait()'s monthly cap, shrinking as completed units leave; preparation stays in the crews' wait. |
| 7938 | 5 | `private static double unitFloor(BuildingsStacks s, long units, long more, double added)` | The future lot's own points, with equipment left off counted once; preparation does not raise its cap. |
| 7952 | 30 | `java.util.List<Object> siteStamp()` | What siteUnitMonths() reads that can be read cheaply, as values a later stamp equals only if none of it has moved (AP1: WorksValue holds the site's completion schedule while the stamp holds): each stack on site, its b... |
| 7984 | 31 | `public double siteUnitMonthsAfter(BuildingsTemplate t, long units, double siteOutput, BuildingsTemplate additional, long quanti...` | Completion of currently pending units after one additional city order, with its full preparation points. |
| 8017 | 30 | `public double cityOrderUnitMonths(BuildingsTemplate t, long quantity, long unit, double siteOutput, double points, double ownPo...` | A prefix of the combined old and prospective city site: full batch crew load and queue ahead, and the shared prefix clock. |
| 8049 | 10 | `double ordinaryNewSiteOtherWeight(BuildingsTemplate t)` | The competing weight for a new ordinary site. |
| 8068 | 12 | `public double abroadUnitFloor(BuildingsTemplate t, long units)` | The soonest the first `units` on t's site can open with part of the site handed to the foreign crews (FC2b, G. |
| 8088 | 3 | `public double cityOrderWait(BuildingsTemplate t, long quantity, double siteOutput)` | Months n buildings of t would take if the city ordered them now: with no order set and no rush on t's site, waitFor() exactly - the quote's wait since 0.7.17; otherwise as the hand times it, the order joining t's site... |
| 8093 | 15 | `public double cityOrderWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | ...with `extraPoints` more owed on its site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); cityOrderWait() exactly for none. |
| 8115 | 3 | `public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` | Months a shell of n buildings owing `owedPoints` would take if it were restarted now (0.7.22), beside whatever of it is on site already: by the rule as waitFor() times an order, or as the hand times it, as cityOrderWa... |
| 8120 | 9 | `public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints)` | A fitted shell's own points before progress, supplied by Game.shellPoints (R1e, REV-SW3). |
| 8131 | 7 | `private double shellFloor(BuildingsTemplate t, long n, double owedPoints, double ownPoints)` | A restarted shell keeps the build time of its unbuilt buildings; preparation stays in the crews' wait (SW4). |
| 8140 | 1 | `private static double[] aShells(double[] site)` | A site with a shell's buildings on it, marked: the points built of them are its site's, off its front, where an order's left off are each building's (waterFirst()). |
| 8142 | 4 | `private boolean isOnSite(BuildingsTemplate t)` |  |
| 8156 | 18 | `private double[] joined(BuildingsTemplate t, long n, double owed)` | What t's site would be with n more of it owing `owed` more points on it - {its crew's weight, its points owed} - when the player's hand times it: a city site (or none, which the city's order would make one) while an o... |
| 8176 | 1 | `public double pointsOwedOnSite()` | Points owed on every site, demolitions included: everything owed. |
| 8185 | 10 | `public double waitForDemolition(long n, double points, double siteOutput)` | Months a demolition of `points` over n buildings would take if ordered now, at today's queue (0.7.22): its own crew (demolitionWeight()) by the rule held steady - and with the city's order set, behind everything the c... |
| 8202 | 3 | `public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` | Months n buildings of t owing `owedPoints` would take if put on site now - a shell restarted (0.7.22): beside whatever of it is on site already, as waitFor() times an order. |
| 8207 | 4 | `public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints)` | A shell whose fitout leaves equipment off keeps only its actual own points in the floor (REV-SW3). |
| 8212 | 7 | `private double siteMonthsWithRaw(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` |  |
| 8221 | 20 | `private java.util.Map<String, double[]> quotedSites(BuildingsTemplate additional, long quantity, double points)` | Full pending crew weights and points after one quoted additional city order. |
| 8257 | 3 | `private double handWait(String key, double[] mine, boolean isNew, double siteOutput)` | THE HAND'S ARITHMETIC: every site on site, its crew's weight and its points owed - `key`'s replaced by `mine` when it is given, and added at the bottom of the city's order when it is a new site of the city's - then th... |
| 8261 | 41 | `private double handWait(String key, double[] mine, boolean isNew, double siteOutput, BuildingsTemplate additional, long quantit...` |  |
| 8304 | 14 | `private double quotedCap(String key, double owed, BuildingsTemplate additional, long quantity, double points)` | A site's monthly cap in this quotation; preparation is crews' work, equipment left off is not (SW4). |
| 8323 | 35 | `private double queuedWait(java.util.List<String> order, java.util.Map<String, double[]> by, String key, double pace, BuildingsT...` | The city's held pool through its prefix: a capped site ahead takes its cap and leaves the rest for the next (REV-SW3). |
| 8360 | 30 | `private java.util.Map<String, Double> cappedWaitRates(java.util.Map<String, double[]> by, String key, double output, BuildingsT...` | Rule-held rates with the other sites' build-time caps, as ruleWait counts them; null preserves its uncapped arithmetic (SW4). |
| 8392 | 11 | `private double onOvertime(String key, double owed, double months, boolean isNew, java.util.List<String> city)` | A wait worked on overtime when the site is a rushed city site on site: the same pace, at each coming month's factor; the wait itself otherwise. |
| 8405 | 5 | `private boolean firstOn(BuildingsTemplate t, long quantity)` | Whether a wait is the first group's (0.7.130): a depot of the builders' on site served first, or `quantity` more of `t` that would be. |
| 8412 | 10 | `private java.util.Set<String> buildersFirstAfter(java.util.Map<String, double[]> projected, BuildingsTemplate additional, long ...` | Builders promoted by the complete prospective queue, including depots starved only by the additional reserve. |
| 8424 | 6 | `private double[] withMore(BuildingsTemplate t, long n, double owed)` | t's site with n more of it owing `owed` more points on it: {its crew's weight, its points owed}. |
| 8446 | 3 | `private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput)` | THE FIRST GROUP'S ARITHMETIC (0.7.130): every site on site with its crew's weight and its points owed - `key`'s replaced by `mine` when it is given, a new one added - and the first group: the builders' own sites, and ... |
| 8450 | 74 | `private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput, BuildingsTemplate addi...` |  |

### THE POSTS A SECTOR OFFERS (0.7.17, revised to Jerus's answer): the (lines 8525-8913)

| line | len | member | says |
|---:|---:|---|---|
| 8547 | 3 | `public void setOfferedShare(java.util.function.ToDoubleFunction<String> offeredShare)` | A share for every job type of a sector alike (the builders'). |
| 8552 | 3 | `public void setOfferedShareByType(java.util.function.ToDoubleBiFunction<String, JobType> offeredShare)` | ...and one a job type at a time (FR2: Freight's drivers). |
| 8557 | 4 | `public static long postsOffered(long posts, double share)` | The whole posts offered of a job type's posts at a share: rounded once, the same way everywhere. |
| 8563 | 5 | `public double offeredShareOf(String sector, JobType type)` | A sector's share of its posts of a job type on offer: 1 without the hook. |
| 8575 | 11 | `public long[] getPostsOfferedBySector(String sector)` | The posts a sector offers this month, per job type - the posts of the buildings it owns at its share of each, and the crews it works for the city (the ports', FR3) whole: a lay-off is struck on a sector's own building... |
| 8602 | 5 | `public double clearBankedProgress()` | Clears progress a stack carries past what it owes - all of it on a stack with nothing on site - and says how many points that was (0.7.17). |
| 8608 | 5 | `public double takeRevenueDue()` |  |
| 8617 | 5 | `public java.util.List<BuildingsStacks.Due> takeContractsDue()` |  |
| 8624 | 37 | **type** `public static final class Completion` | One building type and how many of it opened this month. |
| 8638 | 3 | `Completion(String building, long quantity)` _(in BuildingManager.Completion)_ | `quantity` opened, every one loose: a finish decided at the finish, as before R1e. |
| 8642 | 3 | `Completion(String building, long quantity, long loose, java.util.Map<String, Long> without)` _(in BuildingManager.Completion)_ |  |
| 8646 | 3 | `Completion(String building, long quantity, long loose, java.util.Map<String, Long> without, HousingRecipe housingRecipe)` _(in BuildingManager.Completion)_ |  |
| 8650 | 10 | `Completion(String building, long quantity, long loose, java.util.Map<String, Long> without, HousingRecipe housingRecipe, java.u...` _(in BuildingManager.Completion)_ |  |
| 8662 | 7 | `public void displayAllBuildings()` |  |
| 8672 | 7 | `public long countByName(String name)` | How many finished buildings of this name the city has. |
| 8690 | 7 | `public long underConstructionByName(String name)` | How many of one named building are on site right now. |
| 8698 | 8 | `public BuildingsTemplate getTemplateByName(String name)` |  |
| 8707 | 16 | `public long[] getTotalJobs()` |  |
| 8730 | 9 | `public List<BuildingsStacks> getStacksUnderConstruction()` | The stacks that currently have at least one building in progress, for the construction panel in the UI. |
| 8746 | 13 | `public double getRemainingConstructionPoints()` | Construction points still owed on everything on site. |
| 8775 | 8 | `public double productionUnderConstruction(BuildingType category)` | Production capacity of one category that is ON SITE but not finished. |
| 8792 | 10 | `public int getUnderConstructionByCategory(BuildingType category)` | Stacks of one category with work still on site. |
| 8817 | 8 | `public double getMaterialsInProgress()` | Materials already bought for buildings that are not finished yet. |
| 8837 | 10 | `public long getJobsUnderConstruction()` | Jobs that will exist once everything on site is finished. |
| 8849 | 9 | `public long getHouseCapacityUnderConstruction()` | Homes that will exist once everything on site is finished. |
| 8859 | 10 | `public int getUnderConstruction()` |  |
| 8869 | 3 | `public String getName(BuildingsTemplate selected)` |  |
| 8873 | 5 | `public long getTotalJobs(JobType type)` |  |
| 8887 | 3 | `public void setPostsPast(java.util.function.Supplier<long[]> hook)` |  |
| 8892 | 5 | `public long getPostsPast(JobType type)` | The posts of a job type the sectors run past their buildings' (setPostsPast()): 0 with none. |
| 8899 | 7 | `public long getTotalJobsAtEveryPost(JobType type)` | Every post of a job type the city's buildings have, offered this month or not (0.7.17). |
| 8908 | 5 | `private long stacksPosts(JobType type)` | Every post of a job type the stacks have, summed afresh. |

### THE POSTS HELD FOR ONE PASS (AP5, 2026-11-26) (lines 8914-8966)

| line | len | member | says |
|---:|---:|---|---|
| 8930 | 1 | `static void postsMoved()` | A stack's buildings, a building's posts or the list of stacks has changed: posts held for a pass are read afresh (AP5). |
| 8933 | 33 | **type** `static final class HeldPosts` | The stacks' posts and ordered sector groups (AP5/AP6), with the count of edits they were read at. |
| 8944 | 21 | `HeldPosts(long at, List<BuildingsStacks> stacks)` _(in BuildingManager.HeldPosts)_ |  |

### THE MONTH'S SECTOR WALKS (AP6, 2026-11-26) (lines 8967-9086)

| line | len | member | says |
|---:|---:|---|---|
| 8977 | 18 | `private HeldPosts heldPosts()` | The pass's posts, or the month's outside it, rebuilt after an edit; null only for an explicit bare reading. |
| 9017 | 3 | `public long getPostsWithheld(JobType type)` | The posts of a job type the sectors are not offering this month (0.7.17): the builders' laid-off crews. |
| 9021 | 26 | `private long getPostsWithheld(JobType type, HeldPosts held)` |  |
| 9049 | 10 | `long getPostsWithheld(JobType[] jobs, long[] byJob)` | Read the job counts and their total together, with the same rounding as a single job's count. |
| 9064 | 22 | `public long getPostsWithheld(String sector, JobType type)` | The posts of a job type one sector does not offer this month: getPostsWithheld(type) for that sector alone (IC1). |

### THE GRID UNITS' POSTS (ASH1 finding 9, 2026-11-27) (lines 9087-9314)

| line | len | member | says |
|---:|---:|---|---|
| 9103 | 3 | `public void setGridShare(java.util.function.DoubleSupplier share)` | The hook for the share of the wires' carry the last dispatch used (ASH1); null offers every post of the grid units. |
| 9108 | 5 | `private double gridShareNow()` | The share of the grid units' posts offered this month: 1 without the hook or for a reading that is not a share. |
| 9115 | 3 | `private static boolean isGridSector(String sector)` | The posts of the grid units' sector are the city's: a building nobody in the private sector owns. |
| 9120 | 3 | `private long gridWithheld(long posts)` | The posts of a job type the grid units are not offering this month, from their whole count. |
| 9125 | 9 | `long gridPosts(JobType type)` | Every post of a job type the grid units have, offered or not: the held stack sum in a pass, the walk of the stacks otherwise. |
| 9136 | 3 | `public long getGridPostsOffered(JobType type)` | The posts of a job type the grid units offer this month, at the share of the wires' carry used: what their payroll is struck on (Substations.costs()). |
| 9141 | 11 | `long[] gridPostsOfferedChange(Game game, BuildingsTemplate unit, long count)` | Signed change in grid posts offered at today's share, after both templates' ordered closures. |
| 9154 | 5 | `public long getPostsWithheld()` | getPostsWithheld() over every job type. |
| 9175 | 3 | `public long getTotalHomes()` | How many separate HOMES the city has, each holding one household. |
| 9186 | 3 | `public long[] homesBySize()` | The city's finished homes, counted by how big a household each one takes. |
| 9191 | 3 | `public long getHomesUnderConstruction()` | Homes that will exist once everything on site is finished. |
| 9196 | 1 | `public long getFoundingEndowments()` | How many founding endowments the city holds: 1 for a founded city, K for a harness's copy K times over (FW9; see the field). |
| 9199 | 1 | `public void setFoundingEndowments(long endowments)` | The load's (and ScaleCheck's) way to hold K endowments: the city's hundred places and its founding care and police, K times over. |
| 9202 | 1 | `public FoundingSchools getFoundingSchools()` | The schools and the faculty the city was founded with (EDU2; FoundingSchools). |
| 9205 | 1 | `public void setFoundingSchools(FoundingSchools schools)` | The founding's (Game.buildWorld()) and the load's way to say which founding schools the city holds. |
| 9208 | 1 | `public double foundingPlaces(EducationType type)` | The founding schools' places at a level, every endowment's (EDU2): the part of getStaffedEducationPlaces() and getBuiltEducationPlaces() no building gives. |
| 9211 | 1 | `public double foundingStaff(JobType type)` | The founding faculty of a university-band kind, every endowment's (EDU2). |
| 9214 | 3 | `public long getTotalHouseCapacity()` | The household places: the founding hundred (per endowment, FW9) and every residential building's. |
| 9225 | 3 | `public long getTotalStoreCoverage()` | Commercial Methods |
| 9230 | 3 | `public long getTotalStoreCapacity()` | Shelf room across the shops, in units. |
| 9278 | 6 | `public long getTotalConstructionCapacity()` | The nameplate of the builders' yards and depots, and nothing else since PT1-M4 (2026-10-23): the municipal works department's free 400 points are retired, and the city founds with a Builders' Yard instead (Game.foundi... |
| 9291 | 3 | `public int getConstructionMaterialsProduction()` | THE YARD'S OWN OUTPUT, and only that, since the sector template. |
| 9307 | 3 | `public long getFoodProduction()` | Kilograms of bakery goods the city's own ovens turn out a month. |
| 9311 | 3 | `public long getFoodCapacity()` |  |

### BY SECTOR (2026-09-11, the sector template) (lines 9315-9944)

| line | len | member | says |
|---:|---:|---|---|
| 9325 | 7 | `public double totalBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | Finished buildings only: quantity times the getter, over the sector's stacks. |
| 9334 | 9 | `double totalBySectorDrawn(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | The ungrouped sum, in the original list order (AP6): the bare figure held readings are checked against. |
| 9348 | 9 | `public List<BuildingsStacks> getSectorStacks(String sector)` | A sector's own stacks, in the city's list order; immutable grouping, live stacks (AP6). |
| 9362 | 7 | `public long standingWhere(java.util.function.Predicate<BuildingsTemplate> which)` | How many finished buildings, in every sector, have a template this accepts (FR7): Freight counts the bulk works a spur could be laid into. |
| 9371 | 9 | `public double underConstructionBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | Buildings on site only - what is coming. |
| 9391 | 3 | `void setNewUnitGame(Game game)` | The game resolves a new building and the eventual crew of its construction sites. |
| 9396 | 1 | `public NewUnit newUnit(BuildingsTemplate t)` | One new building of `t` as it would open now (NewUnit.of()); null for none. |
| 9399 | 9 | `public double underConstructionOfNew(String sector, java.util.function.ToDoubleFunction<NewUnit> getter)` | Buildings on site only, each read as the new building it will open as (QN1): a sector's posts, output and input to come. |
| 9410 | 7 | `public long getUnderConstructionBySector(String sector)` | Orders on site for a sector, in buildings. |
| 9423 | 3 | `public double postsOnSite(String sector, JobType job)` | The posts of one tier that a sector's buildings under construction will offer when they open. |
| 9428 | 43 | `double[] siteJobArray(String sector, BuildingsTemplate excluded)` | Committed crew change since the last hiring pass, with any site in the request omitted. |
| 9472 | 5 | `double committedLicencePosts(JobType licence)` |  |
| 9485 | 9 | `public long[] getJobArrayBySector(String sector)` | The posts a sector's finished buildings offer, per tier: the buildings it OPERATES (BuildingsTemplate.getOperator()), which are its own and, for Freight, the city's sea terminals (FR3, the landlord port, docs/queue /F... |
| 9496 | 9 | `public long[] getOwnedJobArrayBySector(String sector)` | ...the posts of the buildings the sector OWNS (the old reading, before the ports' crews moved): its depots' and its track's, not the berths' crews it works for the city (FR3). |
| 9507 | 9 | `public long[] getCrewArrayBySector(String sector)` | ...and the posts it works but does not own, per tier: the crews of the city's berths for Freight (FR3), none for any other sector. |
| 9518 | 9 | `public long[] getCrewArrayByCargo(Ports.Cargo kind)` | The posts of the city's sea terminals that handle one kind of cargo, per tier (FR3): the crews of that kind's berths, for the Ports division's per-kind figures. |
| 9529 | 9 | `public double getLandSqFtBySector(String sector)` | Square feet a sector holds, standing and on site - the plot is occupied the day it is bought. |
| 9543 | 9 | `public double getWorksLandSqFtBySector(String sector, java.util.function.Predicate<BuildingsTemplate> works)` | ...the part of it that works stand on (ET3: `works` is Game.standsAnywhere()), which the books attribute to the steep ground first (EconomyManager.landByReliefOf()); getLandSqFtBySector() less this is its buildings'. |
| 9554 | 10 | `public double getBuildingsValueBySector(String sector)` | Finished and unfinished together, at cash plus materials at market - what the sector's buildings are worth. |
| 9571 | 9 | `public double getBuildingMaterialsBySector(String sector)` | The construction materials in a sector's buildings, finished and on site, in units (0.7.75, the sector statements' R6): what getBuildingsValueBySector() prices at today's materials, so a move in that price moves the s... |
| 9582 | 11 | `public long getCapacityInPortfolioBySector(String sector)` | People a sector's buildings hold, sites included. |
| 9595 | 5 | `public List<BuildingsTemplate> getTemplatesBySector(String sector)` | Every template a sector may build now: unknown buildings never reach any sector's planner (R2b). |
| 9602 | 5 | `public java.util.Set<String> sectorsNamed()` | Every sector name any template answers to, for the catalogue check. |
| 9619 | 13 | `public double getTotalByCategoryDouble(BuildingType category, ToDoubleFunction<BuildingsTemplate> getter)` | Universal methods |
| 9633 | 13 | `public long getTotalByCategoryInteger(BuildingType category, ToIntFunction<BuildingsTemplate> getter)` |  |
| 9647 | 12 | `public double getTotalDouble(ToDoubleFunction<BuildingsTemplate> getter)` |  |
| 9673 | 9 | `public long getCapacityInPortfolio(BuildingType category)` | People a category's buildings hold, plus those its SITES will hold. |
| 9690 | 10 | `public double getLandSqFtByCategory(BuildingType category)` | Square feet of lot held by one category, standing and under construction. |
| 9702 | 9 | `public double getWorksLandSqFtByCategory(BuildingType category, java.util.function.Predicate<BuildingsTemplate> works)` | ...the part of a category's land that works stand on (ET3: `works` is Game.standsAnywhere()); getLandSqFtByCategory() less this is its buildings'. |
| 9729 | 16 | `public double getCareCapacity(CareType care)` | How many people the city's finished buildings of one care type have room for. |
| 9766 | 26 | `public double getStaffedCareCapacity(CareType care, double[] jobFillRate)` | The same capacity, discounted by how much of it is actually staffed. |
| 9809 | 24 | `public double[] getStaffedEducationPlaces(double[] jobFillRate)` | School places, discounted by how much of the teaching staff turned up. |
| 9846 | 20 | `public double getStaffedSafetyCapacity(SafetyType safety, double[] jobFillRate)` | Officers or cells, discounted by how much of the staff turned up. |
| 9868 | 10 | `public double getSafetyCapacity(SafetyType safety)` | ...and without the discount: what the buildings would hold, the founding constabulary included (one for each founding endowment, FW9). |
| 9880 | 1 | `public double getFoundingOfficers()` | The officers of the founding constabulary (UX9): not a building, on nobody's payroll (SafetyType.foundingCapacity()), one endowment's for each founding the city holds (FW9). |
| 9883 | 10 | `public double getSafetyPayroll(SafetyType safety, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the police, or just the prisons. |
| 9895 | 9 | `public double getSafetyUpkeep(SafetyType safety)` | ...and their upkeep. |
| 9906 | 5 | `private double[] foundingPlaces()` | The founding schools' places by level, every endowment's (EDU2). |
| 9913 | 10 | `public double[] getBuiltEducationPlaces()` | Places without the staffing discount - what the buildings would seat, and the founding schools' (EDU2). |
| 9932 | 12 | `public double getCategoryPayroll(BuildingType category, double[] wagePerType, double[] jobFillRate)` | The healthcare service's wage bill, with the fill rate applied. |

### THE SAME TWO SUMS, NARROWED TO ONE SERVICE. (lines 9945-10373)

| line | len | member | says |
|---:|---:|---|---|
| 9960 | 10 | `public double getCarePayroll(CareType care, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the buildings providing one kind of care. |
| 9972 | 9 | `public double getCareUpkeep(CareType care)` | ...and what those same buildings cost to keep standing. |
| 9983 | 11 | `public double getSchoolPayroll(EducationType teaches, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the schools teaching one course. |
| 9996 | 9 | `public double getSchoolUpkeep(EducationType teaches)` | ...and their upkeep. |
| 10007 | 12 | `private static double jobBill(BuildingsTemplate t, double[] wagePerType, double[] jobFillRate)` | One building's monthly wage bill, with the fill rate applied per post. |
| 10021 | 3 | `public double getUpkeepByCategory(BuildingType category)` | What the standing buildings of one category cost to run each month. |
| 10037 | 5 | `public double getBookValueByCategory(BuildingType category)` | Gross book value of everything standing in a category: cash paid plus the materials it consumed, valued at market. |
| 10044 | 4 | `public double getBookValueBySector(String sector)` | The same, for the buildings one sector owns - finished ones only. |
| 10056 | 9 | `public double getPortBookValueByCargo(Ports.Cargo kind)` | What the terminals of one kind of cargo standing are worth on the books (FR3, docs/queue/FR3.md 2, port dues): each PORTS building with a berth of this kind at its cash cost plus its materials at market, as getBookVal... |
| 10085 | 10 | `public double getWorkInProgressByCategory(BuildingType category)` | What a category has PAID FOR and not yet got: buildings on site, at the same valuation the finished ones carry. |
| 10097 | 3 | `public double getBuildingsValueByCategory(BuildingType category)` | Finished and unfinished together - what the sector's buildings are worth. |
| 10109 | 10 | `public long[] getJobArrayByName(String name)` | The same array, for one named building rather than a whole category. |
| 10120 | 22 | `public long[] getJobArrayPerCategory(BuildingType category)` |  |
| 10146 | 3 | `public long getConstructionMaterials()` | --------------------------------------------------------------------------- |
| 10150 | 4 | `public int getStackIndex(BuildingsTemplate template)` |  |
| 10155 | 8 | `public BuildingsTemplate getTemplate(int i)` |  |
| 10165 | 8 | `public long getQuantity(int i)` | How many of template id {@code i} are finished and standing. |
| 10174 | 3 | `public int getTemplateCount()` |  |
| 10178 | 9 | `public double[] getConstructionProgress()` |  |
| 10196 | 27 | `public double getTotalLandFootprint()` | Every square foot the city has committed to buildings - standing and on site both, since a half-built plant is occupying its plot. |
| 10230 | 16 | `public double getWorksLandFootprint(java.util.function.Predicate<BuildingsTemplate> works)` | The part of getTotalLandFootprint() that the buildings `works` picks stand on (ET2): the same sum, over the standing and on site, the stopped shells and the demolitions on site, of those templates alone - the ground L... |
| 10265 | 18 | `public long retire(BuildingsTemplate template, long quantity)` | Scraps finished buildings. |
| 10285 | 4 | `public long removable(BuildingsTemplate template)` | How many of this kind may be taken down: all that stand, less the structures of homes a family or an estate holds the title to (HO1). |
| 10291 | 3 | `public int getStackCount()` | How many stacks exist, for callers checking a save's arrays line up. |
| 10299 | 3 | `public List<BuildingsStacks> getStacksView()` | Every stack, in the order the month shares the crews out over them (R1; EquipmentForms): a read-only view of the live list, so a caller that adds a stack while walking it is walking a changed list. |
| 10308 | 7 | `public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById()` | The buildings each stack lacks a piece of equipment on, by template id and then by the piece's id, for the save (R1; BuildingsStacks' unfitted counts): only the templates with any, so a city with none unfitted writes ... |
| 10321 | 13 | `public void restoreUnfitted(java.util.Map<Integer, java.util.Map<String, Long>> byId)` | ...and back onto the stacks the load path has put up (R1): each template's counts, clamped to what stands. |
| 10340 | 8 | `public java.util.Map<Integer, List<BuildingsStacks.Lot>> getLotsById()` | The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots), for the save: only the sites with a lot, so a city founded the default way writes none and an old save, which has none, reads every ... |
| 10354 | 9 | `public void restoreLots(java.util.Map<Integer, List<BuildingsStacks.Lot>> byId)` | ...and back onto the sites the load path has put up (R1e), after their counts (restoreConstruction()): each lot clamped to what is on site, a piece the template no longer carries dropped (Fitout.without()); a template... |
| 10364 | 9 | `public long[] getUnderConstructionArray()` |  |

### Construction state for the save, keyed by template id. (lines 10374-10728)

| line | len | member | says |
|---:|---:|---|---|
| 10398 | 7 | `public int getMaxTemplateId()` | The highest id in the catalogue, not the number of templates. |
| 10406 | 10 | `public double[] getConstructionProgressById()` |  |
| 10417 | 10 | `public long[] getUnderConstructionById()` |  |
| 10429 | 10 | `public double[] getMaterialsOwedById()` | Material the sites still have to draw, by template id. |
| 10441 | 4 | `public void deliverToSites(BuildingsTemplate template, double units)` | Material delivered to a template's sites from the yard: off what they owe. |
| 10447 | 4 | `public void bookContract(BuildingsTemplate template, double amount)` | The builders' price for an order, on the stack it was placed on. |
| 10453 | 7 | `public void bookContract(BuildingsTemplate template, String payer, double recovered, double amount, double units, double allowa...` | ...and who placed it, with the material units it will draw beyond the yard and the allowance priced in for them (0.7.19), and the share of the tax on it the payer gets back (EconomyManager.taxRecoveredShare()). |
| 10465 | 4 | `public void noteContractPoints(BuildingsTemplate t, String payer, double points)` | The points an order of {@code payer}'s put on site (FC2b), booked after its contract (bookContract()): what a payer's share of a shared site is read by (BuildingsStacks.homePointsShare()). |
| 10471 | 12 | **type** `public static final class ContractRecord` | One payer's contract on one template's sites, as the save carries it (0.7.19). |
| 10485 | 32 | `public java.util.List<ContractRecord> getContractRecords()` | Every payer's contract on site, for the save. |
| 10519 | 10 | `public void restoreContractRecords(java.util.List<ContractRecord> records)` | ...and back onto the stacks the load path has put up. |
| 10538 | 15 | `public void inferContracts(java.util.function.Function<BuildingsTemplate, String> payerOf, java.util.function.ToDoubleBiFunctio...` | Every stack's contract read as one payer's, for a save from before the payers were kept (0.7.19; Game, OLD CONTRACTS): the whole contract left, the material its sites still owe, and an allowance of the contract less t... |
| 10555 | 10 | `public void spreadContracts(double unearned)` | One order book, spread over the sites by the points they still owe. |
| 10567 | 10 | `public double[] getContractValueById()` | The builders' contracts still on site, by template id. |
| 10579 | 5 | `public double getMaterialsOwed()` | ...and in total, for the screens. |
| 10592 | 13 | `public boolean restoreConstruction(int templateId, long underConstruction, double progress, double materialsOwed, double contra...` | Puts a template's in-progress work back onto its stack. |
| 10606 | 9 | `public void setConstructionProgress(double[] progress)` |  |
| 10616 | 9 | `public void setUnderConstructionArray(int[] progress)` |  |
| 10626 | 3 | `public void setConstructionMaterials(long constructionMaterials)` |  |
| 10630 | 5 | `public void clearStacks()` |  |
| 10661 | 3 | `public void handleConstructionMaterials(long required)` | Takes the order's materials out of the yard, importing whatever is short. |
| 10672 | 5 | `public long takeFromYard(long required)` | Takes what the yard has, up to what was asked. |
| 10678 | 9 | `public BuildingsStacks getStack(BuildingsTemplate template)` |  |
| 10690 | 4 | `static { ... }` |  |
| 10695 | 7 | `public void resetBuildingManager()` |  |
| 10705 | 14 | `public void redenominate(double scale)` | Every template's price, and the materials the city is holding, in the new unit. |
| 10722 | 5 | `public void seedConstants(double unit)` | Re-seeds every template's price at a given unit - since 0.7.42 the unit over the expected price level, every month (Game.restrikeMoneyConstants()). |

