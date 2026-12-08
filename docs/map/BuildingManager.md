# BuildingManager.java - 10,484 lines · 364 methods · 8 constants · model

`ham/citybuildersim/BuildingManager.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> The city's buildings: the catalogue of templates, the stacks standing and
> on site with the contracts the builders are working to and who placed
> them, the yard's material, and what the work costs today
> (nonMaterialCost(), since 0.7.19).

**Uses:** [JobType](JobType.md) (563), [BuildingsTemplate](BuildingsTemplate.md) (438), [Good](Good.md) (230), [BuildingType](BuildingType.md) (180), [BuildingsStacks](BuildingsStacks.md) (171), [ConstructionControl](ConstructionControl.md) (95), [CareType](CareType.md) (24), [BuildersShort](BuildersShort.md) (23), [EducationType](EducationType.md) (20), [Resource](Resource.md) (18), [RefineryFlow](RefineryFlow.md) (14), [WorksValue](WorksValue.md) (13), [Deposit](Deposit.md) (13), [SafetyType](SafetyType.md) (13), [Ports](Ports.md) (10), [Substations](Substations.md) (8), [WaterSettled](WaterSettled.md) (6), [NewUnit](NewUnit.md) (6), [FoundingSchools](FoundingSchools.md) (5), [BuildingInstance](BuildingInstance.md) (4), [Automotive](Automotive.md) (4), [ResearchCatalog](ResearchCatalog.md) (4), [HousingInventory](HousingInventory.md) (4), [BusinessInvestment](BusinessInvestment.md) (4), [Fitout](Fitout.md) (3), [Manufacturing](Manufacturing.md) (3), [BridgeWorks](BridgeWorks.md) (3), [HousingRecipe](HousingRecipe.md) (2), [Healthcare](Healthcare.md) (2), [BuildingCatalog](BuildingCatalog.md) (1)... and 4 more

**Used by (213):** [AdviceValueOracle](AdviceValueOracle.md), [AgricultureCheck](AgricultureCheck.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AshbourneCheck](AshbourneCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [AutoBuilder](AutoBuilder.md), [BankFailureCheck](BankFailureCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksCheck](BooksCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildScreen](BuildScreen.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BuildingsStacks](BuildingsStacks.md), [BuildingsTemplate](BuildingsTemplate.md), [BusinessInvestment](BusinessInvestment.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CarCheck](CarCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [ChainPictureCheck](ChainPictureCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityNeeds](CityNeeds.md), [CoalMiningCheck](CoalMiningCheck.md), [Construction](Construction.md), [ConstructionBench](ConstructionBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EconomyManager](EconomyManager.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [Founding](Founding.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [Freight](Freight.md), [FreightView](FreightView.md), [FreightViewCheck](FreightViewCheck.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundInputCheck](GroundInputCheck.md), [Haulage](Haulage.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HousingCheck](HousingCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingView](HousingView.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LongPlaytest](LongPlaytest.md), [ManufacturingCheck](ManufacturingCheck.md), [MapBuildings](MapBuildings.md), [MapHooksCheck](MapHooksCheck.md), [MaterialsCheck](MaterialsCheck.md), [MedicineCheck](MedicineCheck.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OilViewCheck](OilViewCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [PlantFreightCheck](PlantFreightCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PortDivision](PortDivision.md), [Ports](Ports.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [RankingsCheck](RankingsCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recipes](Recipes.md), [RefineryCheck](RefineryCheck.md), [RefineryView](RefineryView.md), [RefineryViewCheck](RefineryViewCheck.md), [ResearchCheck](ResearchCheck.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [RestructureCheck](RestructureCheck.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [SchoolAttendanceCheck](SchoolAttendanceCheck.md), [Sector](Sector.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md), [Sectors](Sectors.md), [SectorsViewCheck](SectorsViewCheck.md), [ServicesManager](ServicesManager.md), [ServicesScreen](ServicesScreen.md), [SicknessCheck](SicknessCheck.md), [SimulationEngine](SimulationEngine.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StrategicReserve](StrategicReserve.md), [SubstationCheck](SubstationCheck.md), [Substations](Substations.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeCostCheck](TradeCostCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [VanCheck](VanCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterSettled](WaterSettled.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorksValue](WorksValue.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 83 | THE LABOUR IN A PRICE KEEPS UP WITH WAGES (0.7.19) |
| 324 | · WATER DRAW, per building, in units of 10,000 gallons/month. |
| 526 | · HEALTHCARE |
| 566 | · · childcare, resized (0.7.71, batch N2) |
| 930 | · WHAT A LIGHT-INDUSTRY WORKER MAKES IN A MONTH |
| 1054 | · A FIFTH OF THE SIZE, EVERYTHING IN PROPORTION. The morning of |
| 1089 | · THE MATERIALS PLANT MAKES 160 UNITS A MONTH, from 400 (2026-09-10). |
| 1164 | · · THE COAL POWER PLANT, refigured (PW2; spec-electricity 2.3). A 325 MW |
| 1203 | · · WIND |
| 1339 | · · STEEL |
| 1405 | · · INFRASTRUCTURE |
| 1542 | · THE THINGS THAT CARRY PEOPLE (2026-09-16) |
| 1634 | · · RAIL |
| 1745 | · · AUTOMOTIVE |
| 1797 | · THE LUXURY SHOPS (2026-09-17) |
| 1873 | · THE KITCHENS (2026-09-18) |
| 2066 | · · MINING |
| 2150 | · · FUEL (0.7.62) |
| 2206 | · · THE REFINERY'S UNITS (0.7.80, batch O4) |
| 2478 | · · THE FILLING STATION (0.7.83) |
| 2508 | · · THE TANK FARM AND THE STRATEGIC RESERVE (0.7.85) |
| 2555 | · · THE PORTS (0.7.86) |
| 2673 | · · THE OIL AT SEA (0.7.91) |
| 2730 | · · THE INTEGRATED ROUTE (0.7.123, batch I4) |
| 2899 | · · IRON MINING BY TYPE AND SIZE (0.7.124, batch I5) |
| 2987 | · · COAL MINING (0.7.126, batch I6) |
| 3101 | · · QUARRYING AND CEMENT & CONCRETE (0.7.131, batch I7) |
| 3256 | · · COPPER MINING AND COPPER REFINING (0.7.133, batch I8) |
| 3449 | · · FORESTRY (0.7.138, batch I9) |
| 3535 | · · WOOD PRODUCTS (0.7.140, batch I10) |
| 3693 | · · HAULAGE (FR2, 2026-10-18) |
| 3753 | · · THE RAIL DEPOT (FR7, 2026-10-18) |
| 3792 | · · EDUCATION |
| 4005 | · · SAFETY |
| 4116 | · THE BANK |
| 4145 | · TWENTY-NINE STAFF - 278, then 69, now the figure the world has |
| 4206 | · BUSINESS SERVICES - THE THREE THE WORLD PAYS FOR |
| 4294 | · · And the one with a gate on it. Seventy-eight licensed engineers, at |
| 4326 | · MANUFACTURING - WHAT THE CITY MAKES OUT OF ITS OWN STEEL |
| 4487 | · · The machine plant, and the one that does NOT want a yard. Eight |
| 4526 | · · And the same trade at scale. Two and a half times the shop's output |
| 4555 | · AGRICULTURE - THE GROUND UNDER THE LOAF |
| 4658 | · · And the same thing at three times the size on two and a half times as |
| 4678 | · · And the one that escapes the clock. Twenty times a field's yield off |
| 4714 | · THE LIVESTOCK FARM, AND WHY IT IS THE DEAREST THING IN THE CATALOGUE |
| 4752 | · THE ELEVENTH SECTOR'S THREE PLANTS (2026-09-16) |
| 4910 | · · HYDRO STATION (HY1, id 144). Canada's power was mostly hydro from |
| 4962 | · · THE LONG BRIDGES (ET6, ids 145 to 147). A Highway Bridge, a Rail |
| 5008 | · · THE RESEARCH LABS (R4, ids 148 to 151; docs/studies/research-design.md 5.3). A Business Services building of Research... |
| 5080 | · · GOLD MINE AND MILL (GD4, next permanent id after R4) |
| 5100 | · · THE NEAR FUTURE (R6b, 2026-11-16; docs/studies/research-near-future.md 3, docs/queue/R6b-notes.md) |
| 5164 | · · THE POWER PLANTS AND THEIR FUELS (PW2, ids 167 to 171; RES3 takes |
| 5415 | EVERY BUILDING GETS THE CREW IT CAN USE (0.7.17) |
| 5660 | · the build-time floor (PW2) |
| 6161 | THE PLAYER'S HAND ON THE QUEUE (0.7.22) |
| 6488 | · DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129, batch T1-B) |
| 6643 | · THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2, 2026-11-30) |
| 6851 | · THE BUILDERS' OWN DEPOTS FIRST (0.7.130, batch T1-C) |
| 7700 | · ONE WAIT FOR A SITE (0.7.22, after the docs pass). Everything that |
| 8373 | · THE POSTS A SECTOR OFFERS (0.7.17, revised to Jerus's answer): the |
| 8751 | · THE POSTS HELD FOR ONE PASS (AP5, 2026-11-26) |
| 8804 | · THE MONTH'S SECTOR WALKS (AP6, 2026-11-26) |
| 8909 | · THE GRID UNITS' POSTS (ASH1 finding 9, 2026-11-27) |
| 9124 | BY SECTOR (2026-09-11, the sector template) |
| 9703 | THE SAME TWO SUMS, NARROWED TO ONE SERVICE. |
| 10132 | · Construction state for the save, keyed by template id. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 80 | `BuildingManager.MATERIALS_WORLD_PRICE` | `Good.MATERIALS.worldImportPrice()` | What a unit of construction material costs, in the city's money. |
| 5510 | `BuildingManager.CREW_SCALE_EXPONENT` | `0.70` | The power of a building's construction points its crew grows by: 1 - Bromilow's B. |
| 6533 | `BuildingManager.DEATH_CARE_FIRST` | `"Death care first while the dead wait"` | The page's words for the rule, which Plan.line() opens with: what it does and when. |
| 6718 | `BuildingManager.WATER_FIRST` | `"Water works first while water is short"` | The page's words for the rule, which Plan.line() gives its sentence under. |
| 6941 | `BuildingManager.BUILDERS_FIRST` | `"The builders' own depots first"` | The page's words for the rule, which Plan.line() opens with when a depot is on site. |
| 8764 | `BuildingManager.POSTS_EDITS` | `new java.util.concurrent.atomic.AtomicLong()` | Raised after every change to the stacks' posts or the list of stacks, in any city (AP5): transient, never saved. |
| 9073 | `BuildingManager.BASE_MATERIALS` | `36` | The public works yard: it produces this many units of materials a month on its own. |
| 10446 | `BuildingManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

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
| 217 | `private double expectedLevel` | The expected price level the templates' cash was last struck at (Expectations.getStruckLevel(), the level the last month ended on); 1.0 until Game re-strikes. |
| 316 | `private double exchangeRate` | The rate the goods are struck at (FC2): 1 until EconomyManager hands one. |
| 5281 | `private java.util.function.Consumer<BuildingsStacks> onScrap` |  |
| 5282 | `private final HousingInventory housing` |  |
| 5364 | `private java.util.function.Predicate<BuildingsTemplate> templateKnown` | The city's live knowledge (R2b); a standalone catalogue keeps every template available. |
| 5370 | `private java.util.function.BiPredicate<BuildingsTemplate, Integer> templateKnownIn` | ...and whether the city will know a template a number of months from now, by the calendar as it stands (PW3, THE NEED DATE in BuildAdvice: a plant the menu brings in time is one a planner can weigh). |
| 6039 | `private double materialsDue` | Units of material this month's building work drew on, summed over the sites by advanceConstruction() - the builders' purchase for the month, which Game.drawSiteMaterials() takes from the yard, the plant and the world. |
| 6048 | `private double revenueDue` | ...and what the same work earned of the builders' contracts. |
| 6055 | `private double pointsBuilt` | The points this month's advance actually put into buildings (0.7.17): the site output less what no site could use. |
| 6064 | `private double abroadPointsBuilt, abroadBill` | The foreign crews' work on the sites handed them this month, in points, and what the builders owe them for it (FC2b; ConstructionControl, G. |
| 6098 | `public static boolean HIS_PRICE` | R1g's switch (on unless -Dr1g.hisprice=off; ForeignCrewsCheck section 9 plays a twin with it off): the sites earn the contractor's points at his price. |
| 6101 | `private double homeEarned` | What the month's points earned of the sites' contracts at their own rates, the parts handed abroad (FC2b) apart: the stacks' home parts and the demolitions. |
| 6104 | `private double homeAllowance` | ...and of it the material allowance the home contracts priced in (BuildingsStacks.getLastHomeAllowance(); a demolition draws none). |
| 6107 | `private double foreignEarned` | ...and what the sites earned for the contractor's points this month, their material apart (R1g): his bill, but where the claiming sites' contracts ran out first. |
| 6110 | `private double foreignMaterial` | ...and the material allowance his share of the month's points earned with it, on top. |
| 6183 | `private final ConstructionControl control` | The player's hand on the queue: the order, the rushes, the shells, the demolitions and the buy-outs. |
| 6188 | `private ConstructionControl.Events controlEvents` | What this month's advance left for Game to settle: the overtime worked, the orders stopped, the demolitions done. |
| 6212 | `public final java.util.List<String> keys` |  |
| 6214 | `public final double output` | The site output it was struck on. |
| 6216 | `public final double[] owed, rule, share, work` | Points owed; the rule's share (siteShares()); the share after the first group and the city's order; the work, overtime in. |
| 6217 | `public final java.util.List<ConstructionControl.Overtime> overtime` |  |
| 6218 | `public final double overtimePoints` |  |
| 6220 | `public final java.util.List<String> deathCareFirst` | The city's death-care sites served first because the dead wait, in the order served (0.7.129); empty when the rule is off. |
| 6222 | `public final double unburied` | ...and the dead lying unburied that put them there, as Healthcare counted them last month; 0 when the rule is off. |
| 6224 | `public final java.util.List<String> buildersFirst` | The builders' own sites served off the top of the month (0.7.130), in the stacks' order; empty when none is on site. |
| 6226 | `public final long buildersOnSite` | ...and the buildings on them: the depots the line counts. |
| 6228 | `public final java.util.Map<String, Double> waterFirst` | The city's water works served first because water is short (SW2), in the order served, and the points of each served first; empty when the rule is off. |
| 6230 | `public final double waterServed` | ...and the share of the water asked that was served, which put them there; 1 when the rule is off. |
| 6401 | `private Plan lastPlan` | The plan the last month's advance applied, or null when the player's hand was not on the queue and nothing was served first - no death care (0.7.129), no depot of the builders' (0.7.130), no water works (SW2): a month... |
| 6536 | `private java.util.function.DoubleSupplier unburied` | The dead lying unburied, as Game hands them (Healthcare.getUnburied()); null - a harness's bare manager - reads none. |
| 6721 | `private java.util.function.Supplier<WaterSettled> water` | The city's water as its last month settled it, as Game hands it; null - a harness's bare manager - reads none short. |
| 6935 | `private boolean buildersFirstOn` | Whether the rule is on: always, in the game; a harness's twin turns it off to measure the city without it. |
| 6955 | `private java.util.function.BiPredicate<BuildingsTemplate, Long> buildersCouldStaff` | Whether the city could staff n of the builders' depots, by their own plan's test (Sector.staffing(), MIN_STAFFABLE_TO_ORDER), as Game hands it; null - a bare manager - says yes. |
| 6963 | `private java.util.function.DoubleSupplier sitesAtEveryPost` | The builders' month for the sites with every post offered, as Game hands it (Game.getBuildingOutputAtEveryPost(), their planner's figure); null - a bare manager - reads none, and every depot is starved. |
| 6969 | `private java.util.function.DoubleSupplier priorityWork` | Finite work done ahead of sites, rather than a permanent reduction in throughput (R1d review). |
| 6987 | `private java.util.function.DoubleSupplier outputAtEveryPost` | The builders' whole month with every post offered, before the repairs, as Game hands it (Game.getConstructionOutputAtEveryPost(), FC1); null - a bare manager - reads none, and the premium and the foreign contractor ar... |
| 7004 | `static boolean buildersShortOn` | Whether the builders' scarcity price and the foreign contractor are on (FC1): always, in the game. |
| 7007 | `private java.util.function.DoubleSupplier foreignBook` | Where the foreign crews' book is read from (FC2; sectors.Construction.getForeignBook()), as Game hands it; null - a bare manager - reads none. |
| 8392 | `private java.util.function.ToDoubleBiFunction<String, JobType> offeredShare` | The share of a sector's posts of a job type it offers this month; null offers every post. |
| 8463 | `private final java.util.List<BuildingsStacks.Due> contractsDue` | ...and payer by payer (0.7.19): each order's share of the month's work, units and allowance. |
| 8474 | `public final String building` |  |
| 8475 | `public final long quantity` |  |
| 8477 | `public final HousingRecipe housingRecipe` | This one completion delivers quantity times this mix; null for non-housing. |
| 8479 | `public final long loose` | Of those, the ones no order fitted out (loose on site, BuildingsStacks): what they come with is decided at the finish (R1e). |
| 8481 | `public final java.util.Map<String, Long> without` | ...and of the rest, how many came without each piece, by id, as their orders froze them: unmodifiable (R1e). |
| 8722 | `private java.util.function.Supplier<long[]> postsPast` | The posts per job type the sectors run past their buildings' (R0c, the horse form; sectors.Agriculture): Game hands in Sectors.postsPastBuildings(), null for none. |
| 8771 | `final long at` |  |
| 8773 | `final long[] everyPost` | Each job type's posts over the stacks, by ordinal. |
| 8775 | `final long[] grid` | The grid units' posts (Substations.isSubstation) of each job type, by ordinal: a stack sum like the sectors', the share applied live (ASH1). |
| 8777 | `final java.util.Map<String, long[]> bySector` | Each owning sector's posts of each job type, by ordinal. |
| 8779 | `final java.util.Map<String, List<BuildingsStacks>> stacksOf` | Each owning sector's stacks, in the list's order. |
| 8811 | `private transient volatile HeldPosts monthPosts` | Owned by the manager (not a thread's map, which could retain a discarded city through stack callbacks). |
| 8922 | `private java.util.function.DoubleSupplier gridShare` | The share of the grid units' posts the wires call for: handed in by Game; null offers every post. |
| 9197 | `private java.util.function.Function<BuildingsTemplate, NewUnit> newUnits` | WHAT IS ON SITE, AS IT WILL OPEN (QN1, 2026-11-19). |
| 10230 | `public int templateId` |  |
| 10231 | `public String payer` |  |
| 10232 | `public boolean creditable` |  |
| 10234 | `public Double recovered` | The share of the tax on it the payer gets back; absent from a save written before the rebates, which read it off creditable. |
| 10235 | `public double value, units, allowance` |  |
| 10237 | `public double points` | The points of work its orders put on site still owed (FC2b); absent from an older save, which reads none. |
| 10239 | `public boolean abroad` | Whether it is a contract handed to the foreign crews (FC2b; BuildingsStacks.getAbroadContracts()), not a home one. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 19 | 10466 | **type** `public class BuildingManager` | The city's buildings: the catalogue of templates, the stacks standing and on site with the contracts the builders are working to and who placed them, the yard's material, and what the work costs today (nonMaterialCost... |

### THE LABOUR IN A PRICE KEEPS UP WITH WAGES (0.7.19) (lines 83-323)

| line | len | member | says |
|---:|---:|---|---|
| 137 | 6 | **type** `public interface BuildersWages` | What the builders' crews cost a point of output, today and at the founding ladder, both in today's money. |
| 139 | 1 | `double perPointToday()` _(in BuildingManager.BuildersWages)_ | A depot's posts at today's wages, over its points. |
| 141 | 1 | `double perPointAtFounding()` _(in BuildingManager.BuildersWages)_ | ...and at the founding ladder, PayTier, in today's unit. |
| 146 | 1 | `public void setBuildersWages(BuildersWages wages)` |  |
| 149 | 3 | `public double buildersWagePerPoint()` | What the builders' crews cost a point today (a depot's posts at today's wages, over its points): the bill a rushed site's overtime premium is struck on (0.7.22). |
| 154 | 8 | `public double buildersWageIndex()` | The builders' labour index: their wage bill a point today over at founding. |
| 170 | 3 | `public double nonMaterialCost(BuildingsTemplate t)` | The non-material part of what one of these costs to build today (0.7.19): its cash cost, with its labour - its points at the builders' founding wage bill a point, never more than the whole cash cost - at today's build... |
| 178 | 3 | `public double nonMaterialCost(Fitout fit)` | ...for one building of an order's fitout (R1e): the same arithmetic on its own cash cost and points, the template's shell and the pieces it comes with (Fitout); the template's own figures, to the bit, for the whole te... |
| 182 | 11 | `private double nonMaterialCost(double cash, double points)` |  |
| 195 | 7 | `public double labourCost(BuildingsTemplate t)` | ...its labour part alone, at today's wages. |
| 220 | 3 | `public void setExpectedLevel(double level)` | Told by Game with every re-strike of the templates; anything not positive is ignored. |
| 225 | 1 | `public double getExpectedLevel()` | The level the cash costs are struck at. |
| 228 | 3 | `public double structureCost(BuildingsTemplate t)` | ...and with its materials at the world's price today: what it would cost to put up now, before the sales tax. |
| 242 | 6 | `public double basePricePerPoint()` | What the builders are paid for a point of work, beyond its material and its sales tax (0.7.19): the non-material price of the work on site, averaged over the points still owed; with nothing on site, of the repairs - t... |
| 258 | 3 | `public double basePricePerPointAtFounding()` | ...the same work at the founding's wages and level (FC2): each template's cash cost as the catalogue states it, in founding dollars (BuildingsTemplate.getFoundingCashCost(), which the price level and a currency reform... |
| 263 | 20 | `private double pricePerPointOf(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf)` | basePricePerPoint()'s average, each template's non-material cost read by `costOf`: over the points owed on site, or the standing city's mix with nothing on site. |
| 291 | 3 | `public double worldPricePerPoint()` | The world's base price for a point of the same work, in the city's money (FC2): the founding's price for it (basePricePerPointAtFounding(); the D$ opened at par, ForeignAccounts.OPENING_PARITY) carried at the world's ... |
| 296 | 1 | `public double getExchangeRate()` | The rate the goods are struck at, as EconomyManager last handed it (setExchangeRate()): the D$ per US$ times the world's level. |
| 305 | 3 | `public double nonMaterialPricePerPoint()` | What a depot earns a point of work (FC1): basePricePerPoint() with the scarcity premium the orders pay while the builders are short (scarcityPremium()) - what Construction.estimatedMonthlyProfit() reads, so the premiu... |
| 309 | 5 | `public void setExchangeRate(double rate)` |  |
| 318 | 5 | `public BuildingManager()` |  |

### WATER DRAW, per building, in units of 10,000 gallons/month. (lines 324-5414)

| line | len | member | says |
|---:|---:|---|---|
| 353 | 12 | `public void initializeTemplates()` | Loads every building the game knows about. |
| 370 | 4872 | `public void initializeBuiltInTemplates()` | The definitions as code. |
| 5243 | 6 | `public void finalUpdateBuildings()` |  |
| 5251 | 3 | `public double getConstructionMaterialPrice()` | getters |
| 5257 | 5 | `public int[] stackOrder()` | The template ids of the stacks, in the order they stand: the order each was first bought (0.7.43; DataSave.getStackOrder()). |
| 5269 | 11 | `public void orderStacks(int[] ids)` | Stands the stacks in a saved order (0.7.43): each in the place its id holds in `ids`, any the order does not name after them in the order they stand. |
| 5285 | 1 | `public HousingInventory getHousingInventory()` | Physical recipe cohorts and their aggregate titles/occupants (RES2). |
| 5288 | 4 | `public void setOnScrap(java.util.function.Consumer<BuildingsStacks> listener)` | The fitting queue follows every stack's removals, told the stack after its counts fell; installed again by Game when its world is rebuilt (R1d). |
| 5293 | 3 | `public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction)` |  |
| 5302 | 8 | `public void addStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit)` | ...with the order's fitout (R1e; Fitout): a fitout the order chose goes on site as the stack's newest lot (BuildingsStacks, THE ORDERS' EQUIPMENT ON SITE), which keeps its set and owes its points until it finishes. |
| 5311 | 35 | `private void placeStack(BuildingsTemplate template, long quantity, boolean noConstruction, Fitout fit)` |  |
| 5352 | 5 | `public void addPreparation(BuildingsTemplate template, double points)` | Puts a foothill site's preparation on the template's stack as owed work (ET2; SitePreparation): called by Game once the order's stack exists (addStack()), with the points its quote carried. |
| 5359 | 3 | `public List<BuildingsTemplate> getTemplates()` | Every template, in load order. |
| 5373 | 4 | `public void setTemplateKnown(java.util.function.Predicate<BuildingsTemplate> known)` | Supplied by Game once, reading the current month and local discoveries on every query; a menu fixed here stays fixed ahead. |
| 5379 | 3 | `public void setTemplateKnownIn(java.util.function.BiPredicate<BuildingsTemplate, Integer> knownIn)` | The calendar ahead, supplied by Game after setTemplateKnown(): whether `t` is known `months` from now. |
| 5384 | 1 | `public boolean isTemplateKnown(BuildingsTemplate t)` | One rule for candidate lists and orders; the complete catalogue remains available for saves and accounting. |
| 5387 | 3 | `public boolean isTemplateKnownIn(BuildingsTemplate t, int months)` | Whether `t` will be known `months` from now (now itself for 0 or less). |
| 5392 | 5 | `public List<BuildingsTemplate> getKnownTemplates()` | Every building the city knows how to build now, in catalogue order (R2b). |
| 5398 | 11 | `public List<BuildingsTemplate> getTemplatesByCategory(EnumSet<BuildingType> categories)` |  |
| 5410 | 4 | `public void addInstance(BuildingsTemplate template)` |  |

### EVERY BUILDING GETS THE CREW IT CAN USE (0.7.17) (lines 5415-5659)

| line | len | member | says |
|---:|---:|---|---|
| 5526 | 39 | `public double[] siteShares(double siteOutput, BuildingsTemplate extra, int extraCount)` | Each stack's share of the month's site output, in the order of the stacks, by the rule above. |
| 5571 | 4 | `static double demolitionWeight(ConstructionControl.Demolition site)` | A demolition's crew by the rule above (0.7.22): its buildings times the crew one of them can use, by the points its own demolition is - the whole of them, as a building's crew is struck on the whole building. |
| 5577 | 4 | `public double[] siteShares(double siteOutput)` | The month's site output by the rule above, one share per stack. |
| 5588 | 25 | `static double[] waterFill(double output, double[] weight, double[] owed)` | One rate per unit of weight, each claimant capped at what it is owed, and what a capped claimant leaves shared among the rest by the same rule - the order a claimant runs out in is the order of owed over weight, so th... |
| 5615 | 3 | `static double weightOf(BuildingsTemplate t, long buildingsOnSite)` | A stack's crew by the rule above: its buildings on site times the crew one of them can use, its points to CREW_SCALE_EXPONENT. |
| 5631 | 3 | `public double waitFor(BuildingsTemplate t, long quantity, double siteOutput)` | Months an order would wait at this month's shares (0.7.17): what its stack would owe with it - the order's points, and whatever of the same building is on site ahead of it - over the share that stack would get of the ... |
| 5636 | 4 | `public double waitFor(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | ...with `extraPoints` more owed on the order's site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); waitFor() exactly for none. |
| 5649 | 4 | `public double waitOnSite(BuildingsTemplate t, double siteOutput)` | Months what is already on site of one building would wait at this month's shares (0.7.20): waitFor()'s rule with no order added - the stack's own points still owed over its weight's share of everything on site. |
| 5655 | 4 | `private double waitWith(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | waitFor()'s arithmetic, for an order of `quantity` - none, for what is on site alone - and `extraPoints` more owed on its site (ET2); never sooner than its build time allows (PW2, floorWait()). |

### the build-time floor (PW2) (lines 5660-6160)

| line | len | member | says |
|---:|---:|---|---|
| 5680 | 4 | `static double monthCap(BuildingsTemplate t, double pointsOnSite)` | The most a site of this building may be worked in a month: its points on site over its build time; unbounded for a building with none (PW2). |
| 5686 | 3 | `static double siteCap(BuildingsStacks s, double extraPoints)` | A site's cap (PW2): its buildings' points on site, and `extraPoints` more of them, over their build time, and all the preparation it still owes. |
| 5694 | 5 | `private double homeOwedOf(BuildingsStacks s)` | The points a stack owes that the city's crews' rule shares (FC2b): all it owes, less what is handed to the foreign crews on it (ConstructionControl, G. |
| 5705 | 5 | `private double homeCapOf(BuildingsStacks s, double extraPoints)` | siteCap() less the foreign crews' month on the site (FC2b): a site's build time is the site's, both crews together (PW2), so what they build of it in a month - the least of what they owe and their pace - is not the ci... |
| 5712 | 3 | `static double capped(double owed, double cap)` | What a site may take this month: all it owes when that is within its cap (a hair over is rounding, and taken, so the last month finishes it rather than holding it a month for the hair), else the cap. |
| 5717 | 9 | `double floorWait(BuildingsTemplate t, long quantity, double extraPoints)` | The order's own build-time floor (PW2), including the cap shrinking as units open; preparation stays in the crews' wait and negative extra points are equipment left off. |
| 5731 | 35 | `private static double siteFloor(BuildingsTemplate t, BuildingsStacks s, long more, double added, double progress, long first)` | The site's own build-time clock, projecting the existing monthly cap as completed units leave it (SW4). |
| 5768 | 4 | `private static double floorMonth(double months)` | A clock's integer month kept whole past floating-point arithmetic, as the opening readers' ceil(months - 1e-9). |
| 5774 | 12 | `private double crewWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | waitWith() before PW2: the crews' wait alone, no build time counted. |
| 5791 | 5 | `private static double orderPoints(BuildingsTemplate t, long quantity, double extraPoints)` | The points an order of `quantity` owes: its buildings' own, and `extraPoints` more on its site (ET2) - the buildings' alone, to the bit, for none. |
| 5798 | 47 | `private double ruleWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | The crews' rule's own wait, held steady, for an order of `quantity` - none, for what is on site alone: waitWith() before 0.7.130, and still, with no depot served first - and `extraPoints` more owed on its site (ET2). |
| 5847 | 4 | `public double shareOf(BuildingsStacks site, double siteOutput)` | One stack's share of the month's site output, by the rule above. |
| 5864 | 9 | `public double siteShareOfSector(String sector, double siteOutput, BuildingsTemplate extra, int extraCount)` | What one sector's sites would get of the month's site output, with an order counted as though it were already on site (0.7.17). |
| 5875 | 9 | `public double pointsOwedBySector(String sector)` | Points one sector's sites still owe (0.7.17). |
| 5892 | 6 | `public double monthsLeft(BuildingsStacks site, double perSiteOutput)` | Months until a site's last building finishes at a given per-site output: the points still owed over the pace. |
| 5912 | 3 | `public java.util.List<Completion> advanceConstruction(int constructionOutput)` | Runs the month's construction and reports what actually opened. |
| 5921 | 3 | `public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints)` | ...with `foreignPoints` of the month the foreign contractor's (FC1b; SimulationEngine passes his offer): the sites take the whole month as before, and a rushed site's overtime is struck on the city's own crews' part o... |
| 5930 | 102 | `public java.util.List<Completion> advanceConstruction(int constructionOutput, int foreignPoints, double foreignPrice)` | ...and his book's price a point, {@code foreignPrice} (R1g; SimulationEngine passes his offer's): the sites earn his points at it - THE CONTRACTOR'S POINTS EARNED AT HIS PRICE, below. |
| 6041 | 5 | `public double takeMaterialsDue()` |  |
| 6057 | 1 | `public double getPointsBuilt()` |  |
| 6067 | 1 | `public double getAbroadPointsBuilt()` | The foreign crews' work on the sites handed them this month, in points (FC2b). |
| 6070 | 1 | `public double getAbroadBill()` | What the builders owe the foreign crews for it, in the city's money (FC2b): the points built at each site's price. |
| 6112 | 1 | `public double getForeignEarned()` |  |
| 6114 | 1 | `public double getForeignMaterial()` |  |
| 6117 | 43 | `private void earnAtHisPrice(int siteOutput, int foreignPoints, double foreignPrice)` | The premium, his bill less what his share of the month earned at the sites' rates, its material apart, earned ahead from the claiming sites. |

### THE PLAYER'S HAND ON THE QUEUE (0.7.22) (lines 6161-6487)

| line | len | member | says |
|---:|---:|---|---|
| 6185 | 1 | `public ConstructionControl getControl()` |  |
| 6190 | 5 | `public ConstructionControl.Events takeControlEvents()` |  |
| 6197 | 1 | `public double getOvertimePoints()` | The overtime's points this month past the sites' shares - negative from a rush's third month on. |
| 6211 | 80 | **type** `public static final class Plan` | One month's crews, site by site, as the advance applies them: the rule's share, the city's in the city's order, and a rushed site's month on overtime. |
| 6231 | 14 | `Plan(java.util.List<String> keys, double output, double[] owed, double[] rule, double[] share, double[] work, java.util.List<Co...` _(in BuildingManager.Plan)_ |  |
| 6252 | 8 | `public String line()` _(in BuildingManager.Plan)_ | The construction page's line where the order shows: DEATH_CARE_FIRST and how many lie unburied (0.7.129); BUILDERS_FIRST and their depots on site, with the death care beside them while the dead wait (0.7.130); WATER_F... |
| 6260 | 17 | `private String deadAndDepotsLine()` _(in BuildingManager.Plan)_ |  |
| 6278 | 1 | `public double shareOf(String key)` _(in BuildingManager.Plan)_ | This month's share of the crews, before any overtime. |
| 6280 | 1 | `public double workOf(String key)` _(in BuildingManager.Plan)_ | ...and the work the site does on it, overtime included. |
| 6282 | 1 | `public double owedOf(String key)` _(in BuildingManager.Plan)_ | Points still owed. |
| 6284 | 1 | `public double ruleOf(String key)` _(in BuildingManager.Plan)_ | The crews' rule's share, before the city's order. |
| 6286 | 4 | `public ConstructionControl.Overtime overtimeOf(String key)` _(in BuildingManager.Plan)_ | The month's overtime on one site, or null. |
| 6299 | 1 | `public Plan plan(double siteOutput)` | The month's crews at this site output, as the advance would apply them: siteShares(), then the city's share in the city's order (applyPriority()), then each rushed site's month on overtime. |
| 6306 | 93 | `public Plan plan(double siteOutput, double foreignPoints)` | ...with `foreignPoints` of `siteOutput` the foreign contractor's (FC1b): the shares are the whole month's, and a rushed site's overtime is struck on the city's own crews' part of its share alone - the month's own poin... |
| 6403 | 1 | `public Plan getLastPlan()` |  |
| 6411 | 14 | `static void applyPriority(double[] share, double[] owed, java.util.List<String> keys, java.util.List<String> order)` | A. |
| 6427 | 6 | `public java.util.List<String> citySiteKeys()` | The city's own sites on site, in the stacks' order and then the demolitions': the ones its order is set over. |
| 6440 | 19 | `java.util.List<String> citySiteKeysWith(String...ordered)` | ...and with these sites of the city's ordered (null for none): the order citySiteKeys() gives once they are placed, so a quote and the plan that follows it read one (SW2) - a building standing at its stack's place, on... |
| 6469 | 8 | `public java.util.List<String> cityOrder()` | ...in the order the city's crews serve them: the player's, or the stacks' order with none set - and while the dead wait, the city's death care at its top (0.7.129, DEATH CARE FIRST WHILE THE DEAD WAIT); and a depot of... |
| 6479 | 8 | `public int cityOrderFirst()` | How many of the city's order head it because they are served first (0.7.130): its death care while the dead wait, and its depots - what the page's arrows keep within. |

### DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129, batch T1-B) (lines 6488-6642)

| line | len | member | says |
|---:|---:|---|---|
| 6539 | 1 | `public void setUnburied(java.util.function.DoubleSupplier unburied)` | Told by Game: where the dead lying unburied are read from (0.7.129). |
| 6542 | 5 | `public double unburiedNow()` | The dead lying unburied, as last month settled them; 0 without the hook. |
| 6549 | 3 | `public static boolean servesTheDead(BuildingsTemplate t)` | Whether a template serves the dead: its care type is burial or cremation. |
| 6554 | 4 | `public boolean servesTheDead(String key)` | ...and a site's key: a stack of such a template. |
| 6563 | 6 | `java.util.List<String> deathCareAmong(java.util.List<String> sites)` | Of these sites, the ones served first while the dead wait - those that serve the dead, in the order given - or none when nobody lies unburied. |
| 6575 | 7 | `public java.util.List<String> deathCareFirst()` | The city's death-care sites served first this month, in the order served: empty when nobody lies unburied or none is on site - the rule is then off, and nothing it touches moves. |
| 6584 | 7 | `static java.util.List<String> firstTheDead(java.util.List<String> order, java.util.List<String> dead)` | An order with `dead` taken to its top, each group in the order it had; the order itself with none. |
| 6600 | 4 | `static void applyDeathCareFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys, java.util.List<Str...` | The city's share with no order of the player's, while the dead wait: what the rule gave the city's sites, together, handed first to the death care top down - each what it still owes, at most, of what is left - and wha... |
| 6611 | 31 | `static void applyCityFirst(double[] share, double[] owed, double[] weight, java.util.List<String> keys, java.util.List<String> ...` | ...and after the death care the water works while water is short (SW2): each the points it is served first, at most, of what is left, and the rest of what it owes beside the city's other sites by the crews' rule. |

### THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2, 2026-11-30) (lines 6643-6850)

| line | len | member | says |
|---:|---:|---|---|
| 6724 | 1 | `public void setWater(java.util.function.Supplier<WaterSettled> water)` | Told by Game: where the city's settled water is read from (SW2). |
| 6727 | 4 | `private WaterSettled waterNow()` | The city's water as its last month settled it; none short without the hook. |
| 6733 | 1 | `public double waterShortNow()` | The units of water a month asked and not served, as last month settled them; 0 without the hook. |
| 6736 | 1 | `private double waterServedNow()` | The share of the water asked that was served then; 1 without the hook. |
| 6739 | 1 | `private boolean waterRuleOn()` | Whether the rule may run: water is short, and the player has set no order of the city's sites. |
| 6742 | 1 | `public static boolean treatsWater(BuildingsTemplate t)` | Whether a template treats water: a water works, fresh or sea. |
| 6749 | 6 | `public java.util.Map<String, Double> waterFirst()` | The city's water works served first this month, in the order served, and the points of each: empty when water is not short, when the player has set an order, or when none of the city's on site would add any. |
| 6765 | 45 | `private java.util.Map<String, Double> waterFirst(java.util.List<String> city, java.util.Map<String, double[]> by, BuildingsTemp...` | ...of these city sites, as `by` has them ({crew's weight, points owed}, a quoted site's in place of what is on site): works by works, the buildings that would cover what is still short at what one would treat, the fre... |
| 6818 | 13 | `static long[] worksToCover(double shortUnits, double freshLeft, long[] on, double[] each, boolean[] sea)` | How many of each works on site would cover what is short, works by works in this order: `on` of each, one of which treats `each` a month, the `sea` ones without limit and the others, whatever their kind, no more betwe... |
| 6833 | 10 | `private static double behindTheFirst(String key, double owed, double deadOwed, java.util.Map<String, Double> water)` | The city's points ahead of a site's own by the rule, the part of its own served first with them: the death care's and the works' served first, or for one of those works no more than what comes before it and its own wh... |
| 6845 | 4 | `private static double restOf(String key, double owed, java.util.Map<String, Double> water)` | ...and what a site owes past what is served first: all of it for any but the works served first (SW2). |

### THE BUILDERS' OWN DEPOTS FIRST (0.7.130, batch T1-C) (lines 6851-7699)

| line | len | member | says |
|---:|---:|---|---|
| 6938 | 1 | `void setBuildersFirstForTest(boolean on)` | Harnesses only (BuildersFirstCheck): the twin without the rule, its depots crewed by the crews' rule alone - the counterfactual. |
| 6944 | 3 | `public static boolean addsToTheBuilders(BuildingsTemplate t)` | Whether a template adds to the builders' capacity: the Construction sector's, and it makes building work - a depot. |
| 6949 | 4 | `public boolean addsToTheBuilders(String key)` | ...and a site's key: a stack of such a template. |
| 6958 | 3 | `public void setBuildersCouldStaff(java.util.function.BiPredicate<BuildingsTemplate, Long> couldStaff)` | Told by Game: how the builders' planner tests a depot's posts against the city's workers (0.7.130). |
| 6966 | 1 | `public void setSitesAtEveryPost(java.util.function.DoubleSupplier sites)` | Told by Game: where the builders' month for the sites, every post offered, is read from (0.7.130). |
| 6971 | 1 | `public void setPriorityWork(java.util.function.DoubleSupplier points)` |  |
| 6973 | 1 | `private double priorityPoints()` |  |
| 6976 | 9 | `private double priorityWait(double wait, double siteOutput)` | The local crews alone fit equipment; a foreign contractor cannot work this delay off. |
| 6990 | 1 | `public void setOutputAtEveryPost(java.util.function.DoubleSupplier output)` | Told by Game: where the builders' whole month, every post offered, is read from (FC1). |
| 6993 | 1 | `private boolean buildersMonthKnown()` | Whether both months are known (FC1): with either unset - a bare manager in a harness - there is no premium and no foreign contractor, and every price reads what it read before. |
| 7010 | 1 | `public void setForeignBook(java.util.function.DoubleSupplier book)` | Told by Game: where the points the foreign crews have taken and not yet built are read from (FC2). |
| 7013 | 4 | `public double foreignBookPoints()` | The points the foreign crews have taken and not yet built (FC2): nothing with no book to read. |
| 7023 | 3 | `public double queueAtHome()` | The queue the city's own builders hold (FC2): everything owed on site and the work ahead of the sites, less the foreign crews' book - their points are theirs to build, at their own month - and the work handed to them ... |
| 7032 | 4 | `public double monthsQueued()` | The months of work queued at the pace the builders leave the sites (BuildersShort.monthsQueued(): the queue at home as it stands over the sites' month, every post offered); 0 with no month to read. |
| 7042 | 4 | `public double scarcityPremium()` | The premium a point's work carries over its price for the queue as it stands (BuildersShort.premium()), as a share of the price; 0 with no month to read, and 0 while the builders have no month at all, every post offer... |
| 7052 | 1 | `public double homePriceMultiplier()` | What work built at home is multiplied by (REV-FC2, the second review): one and the builders' own premium on the queue at home, never the foreign crews' share - a restart's shell, a demolition and a paving, which no qu... |
| 7060 | 13 | `public void noteAbroad(BuildingsTemplate t, double billed, double abroad)` | An order just billed on t's site (REV-FC2, the second review): {@code billed} points of it on site, {@code abroad} of them handed to the foreign crews' book (Game.processBuildOrder(), buildFor(), after Construction.ha... |
| 7075 | 5 | `private double liveClaims()` | The claims on the foreign crews' book of every site with points owed (noteAbroad()), in their own unit. |
| 7082 | 4 | `private double claimedPoints(BuildingsStacks s, double claims)` | A site's work on the foreign crews' book, in points (REV-FC2, the second review): his book in proportion to its claim; nothing for a site with no points owed. |
| 7092 | 4 | `public double abroadOwedOf(BuildingsTemplate t)` | The points of t's site on the foreign crews' book (REV-FC2, the second review): his book in proportion to the site's claim, never more than the points the site owes - what a cancel of it takes off his book once his mo... |
| 7098 | 9 | `public java.util.Map<Integer, Double> getAbroadOwedById()` | Each site's work on the foreign crews' book in points, by template id, for the save: only the sites with some. |
| 7114 | 6 | `public java.util.Map<Integer, Double> getAbroadClaimById()` | ...and the claims themselves, in their own unit, for the save (R1g): the sites the points above carry. |
| 7122 | 7 | `public void restoreAbroadClaims(java.util.Map<Integer, Double> byId)` | ...restored over the points where the save carries them (R1g); a save from before the key (null) keeps the points as the claims. |
| 7134 | 6 | `public void restoreAbroadOwed(java.util.Map<Integer, Double> byId)` | ...and restored from it, the points the claims. |
| 7146 | 3 | `public boolean foreignTradeOn()` | Whether the builders' price and the foreign crews are in force (FC2): both months known (buildersMonthKnown()) and a month of the builders' at all, every post offered. |
| 7158 | 5 | **type** `public record ForeignTerms(double sites, double output, double queueAtHome, double base, double world, doub...` | The foreign crews' terms as the city stands (FC2), each month read once - a read of the sites' month is the city's repairs worked out again, and a quote is struck often: the sites' and the builders' month at every pos... |
| 7161 | 1 | `public double monthsQueued()` _(in BuildingManager.ForeignTerms)_ | The months queued at home (BuildersShort.monthsQueued()). |
| 7176 | 2 | **type** `public record OrderAbroad(double fromMonths, double stepMonths, double thresholdMonths, long buildings, dou...` | An order's work abroad (REV-FC2's P1): its work past the threshold, point for point (BuildersShort.homeUnits(): the building the threshold falls in split, its points past it abroad), the buildings with any of it, and ... |
| 7179 | 3 | `public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of)` |  |
| 7190 | 27 | `public OrderAbroad abroadOfOrder(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of, java....` | ...with {@code siteAhead}, the points the orders before it in a run put on site, by template (REV-FC2, the second review; Game.buildRunInvoice()): each on its own template's stack, as placing them would, so the thresh... |
| 7219 | 4 | `public double basePerPointOf(BuildingsTemplate t)` | The base a point of t's work is priced on, before any premium: its non-material cost over its points, as basePricePerPoint() weighs each stack on site; NaN for no template or no points. |
| 7233 | 27 | `private double pricePerPointWith(java.util.function.ToDoubleFunction<BuildingsTemplate> costOf, java.util.Map<BuildingsTemplate...` | pricePerPointOf() with {@code added} more owed on site, points by template (REV-FC2): what it reads once the orders are placed - the base a point (basePricePerPoint()) and, at the founding's, the world's (worldPricePe... |
| 7262 | 15 | `public ForeignTerms foreignTerms()` | The terms now; null with no trade on. |
| 7287 | 3 | **type** `public record AbroadTerms(String key, int templateId, String building, String payer, double share, double p...` | What a payer's share of one site's work would cost and take abroad now (FC2b; ConstructionControl, G. |
| 7297 | 28 | `public AbroadTerms abroadTermsOf(BuildingsTemplate t, String payer, double waitOutput)` | The terms a payer's share of template t's site would be handed to the foreign crews on, now (FC2b), its months at home read at {@code waitOutput} (siteMonths()). |
| 7334 | 27 | `public ConstructionControl.Abroad handSiteAbroad(AbroadTerms a, int month, double paid, double interestSaved, double earningsFo...` | The books' half of a handover (FC2b): the part of the payer's home contract the points handed are of its own points of the site moves to the foreign crews' part (BuildingsStacks.handAbroad(); FC3: the rest stays at ho... |
| 7363 | 1 | `private static double finiteOr0(double x)` | A figure for the saved record (REV-FC2b-1): itself when finite, else nothing - the save's Gson refuses an infinity or a NaN. |
| 7366 | 3 | `public double foreignExcessShare()` | The foreign crews' excess share at the curve's first point (BuildersShort.excessShare(): E x / p, capped). |
| 7371 | 3 | `public double thresholdMonths()` | The months queued at home past which an order's work goes abroad (BuildersShort.thresholdMonths() at foreignExcessShare()). |
| 7376 | 4 | `public double overflowAtHome()` | The queue at home past the threshold, in points (BuildersShort.overflow()): work its payers were quoted at home, which the city's builders keep (REV-FC2); nothing with no trade on. |
| 7388 | 5 | `public double foreignMonthNow()` | The foreign crews' month as the next offer would strike it now (BuildersShort.foreignMonth()): their book, in the threshold's months, never under the builders' largest depot; nothing with no trade on. |
| 7395 | 4 | `public double foreignExcessNow()` | Their excess share at that month (BuildersShort.excessAt(), the supply curve): what the work an order sends abroad now pays over the base price; the first point's with no trade on. |
| 7401 | 4 | `public double foreignPricePerPoint()` | What the foreign crews ask a point of work now, in the city's money (FC2): the base price and their excess at their month; nothing with no trade on. |
| 7411 | 4 | `public double exportPricePerPoint()` | What a point the city's builders sell abroad fetches now, in the city's money (FC2): the world's base for the work and the city's own excess on it (BuildersShort.exportShare()); nothing with no trade on, or while the ... |
| 7417 | 4 | `public static double exportPriceOf(ForeignTerms t)` | ...on these terms: nothing past the knee. |
| 7423 | 5 | `public boolean ordersGoAbroad()` | Whether an order placed now sends work abroad (FC2): the queue at home is at the threshold or past it; never with no trade on. |
| 7430 | 1 | `public double orderPriceMultiplier()` | What an order's non-material price (the work, the foothill's preparation, a run's works, a span, deep water) is multiplied by, struck once per quote on the queue as it stands: one and the premium at home, or the forei... |
| 7433 | 1 | `public double orderPriceMultiplier(double pointsAhead)` | ...with `pointsAhead` more on the queue than it holds: what the orders before this one in a run put there, which a run's invoice prices it on (Game.buildRunInvoice()). |
| 7436 | 3 | `public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n)` | ...for an order of `n` buildings of `pointsEach` points on the base as it stands (the founding's village, Founding.whatItBuys()): the four-figure form with no base a point to read. |
| 7448 | 3 | `public double orderPriceMultiplier(double pointsAhead, double pointsEach, long n, BuildingsTemplate of)` | ...for an order of `n` buildings of `pointsEach` points (BA1): each building priced on the queue at home the ones before it in the order leave, at the premium while it stands within the threshold and at the foreign cr... |
| 7453 | 3 | `public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of)` | ...with {@code abroadAhead} of the points ahead handed abroad by the orders before it in a run (abroadOfOrder(); Game.buildRunInvoice()): what placing it after them asks. |
| 7458 | 4 | `public double orderPriceMultiplier(double pointsAhead, double abroadAhead, double pointsEach, long n, BuildingsTemplate of, jav...` | ...with the points the orders before it in a run put on site, by template (abroadOfOrder()'s six-argument form). |
| 7468 | 4 | `public double orderPriceMultiplier(OrderAbroad a, long n)` | ...on the order's terms abroad already read (AP8): Game.quoteBuild() reads abroadOfOrder() once for the multiple and the quote's work abroad, the same arguments, rather than once each (AP7's profile: 6.0% of slot 9's ... |
| 7474 | 10 | `public double buildersOwnOwed()` | Points still owed on the builders' own sites served first (buildersOwnOnSite()): buildings on site over their points, less progress, as basePricePerPoint() counts each stack. |
| 7486 | 7 | `public double largestDepotPoints()` | The points to build the builders' largest depot: the most construction points among the templates that add to their capacity (addsToTheBuilders()); 0 with none. |
| 7502 | 3 | `public boolean goesFirst(BuildingsTemplate t, long extra)` | Whether t's site, with `extra` more of it ordered, goes first: the rule on, t a template that adds to the builders, the city able to staff what would be on site (buildersCouldStaff()), and that site starved - the crew... |
| 7507 | 18 | `private boolean goesFirst(BuildingsTemplate t, long extra, java.util.Map<String, double[]> projected)` | The same eligibility and starvation test on a quoted queue, before first-unit progress replaces full-site points. |
| 7527 | 10 | `public java.util.List<String> buildersOwnOnSite()` | The builders' own sites served first, in the stacks' order: every stack that adds to their capacity with buildings on site, whoever paid for them, while the city could staff them (goesFirst()). |
| 7544 | 8 | `public java.util.List<String> firstGroup()` | The first group this month, in the order the sites stand: the builders' own sites on site, and while the dead wait the city's death care beside them - or none, when no depot is on site (death care first is then the ci... |
| 7560 | 14 | `static double[] firstOffTheTop(double output, double[] weight, double[] owed, java.util.List<String> keys, java.util.List<Strin...` | The month with the first group served off its top: of the whole output, the group takes what it owes, or all of it if less, shared among its sites by the crews' rule (waterFill(), each by its crew's weight and no more... |
| 7576 | 6 | `public java.util.List<String> siteKeysOnSite()` | Every site with work on it: the stacks with buildings on site, and the demolitions. |
| 7584 | 5 | `public boolean isCitySite(String key)` | Whether a site is the city's own: a stack whose every order on site is the city's, or a demolition. |
| 7591 | 5 | `public BuildingsStacks stackOfKey(String key)` | The stack a site's key names, or null. |
| 7598 | 6 | `public String nameOfSite(String key)` | A site's name: its building's, "Demolishing" before a demolition's. |
| 7606 | 21 | `private void advanceDemolitions(Plan plan)` | D. |
| 7635 | 28 | `private void stopCancelled()` | C. |
| 7674 | 11 | `private void retirePaved(BuildingsStacks stack)` | F. |
| 7687 | 12 | `public void resumeShell(ConstructionControl.Shell shell)` | A shell put back on site (Game.restartShell()): its buildings, the work in them and what they still owe, onto its stack. |

### ONE WAIT FOR A SITE (0.7.22, after the docs pass). Everything that (lines 7700-8372)

| line | len | member | says |
|---:|---:|---|---|
| 7736 | 4 | `private boolean handOn(String key)` | Whether the player's hand times this site: a city site while an order is set, or a rushed one - or, since 0.7.129, any city site while the city's death care is served first (DEATH CARE FIRST WHILE THE DEAD WAIT), or i... |
| 7747 | 12 | `public double siteMonths(String key, double siteOutput)` | Months a site on site would take at today's queue: its points over its weight's share of everything on site, by the rule held steady - or as the player's hand times it (handWait()). |
| 7761 | 3 | `private static double floored(double wait, double floor)` | A wait no sooner than its build time's floor (PW2); NaN and MAX_VALUE pass as they are. |
| 7771 | 17 | `public double siteUnitMonths(BuildingsTemplate t, long units, double siteOutput)` | The quoted opening of the nth unit already on a site. |
| 7793 | 3 | `private static double unitFloor(BuildingsStacks s, long units, long more)` | The first `units` on a site's own build-time clock (PW2), with `more` ordered: floorWait()'s monthly cap, shrinking as completed units leave; preparation stays in the crews' wait. |
| 7798 | 5 | `private static double unitFloor(BuildingsStacks s, long units, long more, double added)` | The future lot's own points, with equipment left off counted once; preparation does not raise its cap. |
| 7812 | 30 | `java.util.List<Object> siteStamp()` | What siteUnitMonths() reads that can be read cheaply, as values a later stamp equals only if none of it has moved (AP1: WorksValue holds the site's completion schedule while the stamp holds): each stack on site, its b... |
| 7844 | 31 | `public double siteUnitMonthsAfter(BuildingsTemplate t, long units, double siteOutput, BuildingsTemplate additional, long quanti...` | Completion of currently pending units after one additional city order, with its full preparation points. |
| 7877 | 30 | `public double cityOrderUnitMonths(BuildingsTemplate t, long quantity, long unit, double siteOutput, double points, double ownPo...` | A prefix of the combined old and prospective city site: full batch crew load and queue ahead, and the shared prefix clock. |
| 7916 | 12 | `public double abroadUnitFloor(BuildingsTemplate t, long units)` | The soonest the first `units` on t's site can open with part of the site handed to the foreign crews (FC2b, G. |
| 7936 | 3 | `public double cityOrderWait(BuildingsTemplate t, long quantity, double siteOutput)` | Months n buildings of t would take if the city ordered them now: with no order set and no rush on t's site, waitFor() exactly - the quote's wait since 0.7.17; otherwise as the hand times it, the order joining t's site... |
| 7941 | 15 | `public double cityOrderWait(BuildingsTemplate t, long quantity, double extraPoints, double siteOutput)` | ...with `extraPoints` more owed on its site than its buildings' own (ET2: a foothill pad's preparation, SitePreparation); cityOrderWait() exactly for none. |
| 7963 | 3 | `public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` | Months a shell of n buildings owing `owedPoints` would take if it were restarted now (0.7.22), beside whatever of it is on site already: by the rule as waitFor() times an order, or as the hand times it, as cityOrderWa... |
| 7968 | 9 | `public double restartWait(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints)` | A fitted shell's own points before progress, supplied by Game.shellPoints (R1e, REV-SW3). |
| 7979 | 7 | `private double shellFloor(BuildingsTemplate t, long n, double owedPoints, double ownPoints)` | A restarted shell keeps the build time of its unbuilt buildings; preparation stays in the crews' wait (SW4). |
| 7988 | 1 | `private static double[] aShells(double[] site)` | A site with a shell's buildings on it, marked: the points built of them are its site's, off its front, where an order's left off are each building's (waterFirst()). |
| 7990 | 4 | `private boolean isOnSite(BuildingsTemplate t)` |  |
| 8004 | 18 | `private double[] joined(BuildingsTemplate t, long n, double owed)` | What t's site would be with n more of it owing `owed` more points on it - {its crew's weight, its points owed} - when the player's hand times it: a city site (or none, which the city's order would make one) while an o... |
| 8024 | 1 | `public double pointsOwedOnSite()` | Points owed on every site, demolitions included: everything owed. |
| 8033 | 10 | `public double waitForDemolition(long n, double points, double siteOutput)` | Months a demolition of `points` over n buildings would take if ordered now, at today's queue (0.7.22): its own crew (demolitionWeight()) by the rule held steady - and with the city's order set, behind everything the c... |
| 8050 | 3 | `public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` | Months n buildings of t owing `owedPoints` would take if put on site now - a shell restarted (0.7.22): beside whatever of it is on site already, as waitFor() times an order. |
| 8055 | 4 | `public double siteMonthsWith(BuildingsTemplate t, long n, double owedPoints, double siteOutput, double ownPoints)` | A shell whose fitout leaves equipment off keeps only its actual own points in the floor (REV-SW3). |
| 8060 | 7 | `private double siteMonthsWithRaw(BuildingsTemplate t, long n, double owedPoints, double siteOutput)` |  |
| 8069 | 20 | `private java.util.Map<String, double[]> quotedSites(BuildingsTemplate additional, long quantity, double points)` | Full pending crew weights and points after one quoted additional city order. |
| 8105 | 3 | `private double handWait(String key, double[] mine, boolean isNew, double siteOutput)` | THE HAND'S ARITHMETIC: every site on site, its crew's weight and its points owed - `key`'s replaced by `mine` when it is given, and added at the bottom of the city's order when it is a new site of the city's - then th... |
| 8109 | 41 | `private double handWait(String key, double[] mine, boolean isNew, double siteOutput, BuildingsTemplate additional, long quantit...` |  |
| 8152 | 14 | `private double quotedCap(String key, double owed, BuildingsTemplate additional, long quantity, double points)` | A site's monthly cap in this quotation; preparation is crews' work, equipment left off is not (SW4). |
| 8171 | 35 | `private double queuedWait(java.util.List<String> order, java.util.Map<String, double[]> by, String key, double pace, BuildingsT...` | The city's held pool through its prefix: a capped site ahead takes its cap and leaves the rest for the next (REV-SW3). |
| 8208 | 30 | `private java.util.Map<String, Double> cappedWaitRates(java.util.Map<String, double[]> by, String key, double output, BuildingsT...` | Rule-held rates with the other sites' build-time caps, as ruleWait counts them; null preserves its uncapped arithmetic (SW4). |
| 8240 | 11 | `private double onOvertime(String key, double owed, double months, boolean isNew, java.util.List<String> city)` | A wait worked on overtime when the site is a rushed city site on site: the same pace, at each coming month's factor; the wait itself otherwise. |
| 8253 | 5 | `private boolean firstOn(BuildingsTemplate t, long quantity)` | Whether a wait is the first group's (0.7.130): a depot of the builders' on site served first, or `quantity` more of `t` that would be. |
| 8260 | 10 | `private java.util.Set<String> buildersFirstAfter(java.util.Map<String, double[]> projected, BuildingsTemplate additional, long ...` | Builders promoted by the complete prospective queue, including depots starved only by the additional reserve. |
| 8272 | 6 | `private double[] withMore(BuildingsTemplate t, long n, double owed)` | t's site with n more of it owing `owed` more points on it: {its crew's weight, its points owed}. |
| 8294 | 3 | `private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput)` | THE FIRST GROUP'S ARITHMETIC (0.7.130): every site on site with its crew's weight and its points owed - `key`'s replaced by `mine` when it is given, a new one added - and the first group: the builders' own sites, and ... |
| 8298 | 74 | `private double firstWait(String key, double[] mine, boolean isNew, boolean cityOrder, double siteOutput, BuildingsTemplate addi...` |  |

### THE POSTS A SECTOR OFFERS (0.7.17, revised to Jerus's answer): the (lines 8373-8750)

| line | len | member | says |
|---:|---:|---|---|
| 8395 | 3 | `public void setOfferedShare(java.util.function.ToDoubleFunction<String> offeredShare)` | A share for every job type of a sector alike (the builders'). |
| 8400 | 3 | `public void setOfferedShareByType(java.util.function.ToDoubleBiFunction<String, JobType> offeredShare)` | ...and one a job type at a time (FR2: Freight's drivers). |
| 8405 | 4 | `public static long postsOffered(long posts, double share)` | The whole posts offered of a job type's posts at a share: rounded once, the same way everywhere. |
| 8411 | 5 | `public double offeredShareOf(String sector, JobType type)` | A sector's share of its posts of a job type on offer: 1 without the hook. |
| 8423 | 11 | `public long[] getPostsOfferedBySector(String sector)` | The posts a sector offers this month, per job type - the posts of the buildings it owns at its share of each, and the crews it works for the city (the ports', FR3) whole: a lay-off is struck on a sector's own building... |
| 8450 | 5 | `public double clearBankedProgress()` | Clears progress a stack carries past what it owes - all of it on a stack with nothing on site - and says how many points that was (0.7.17). |
| 8456 | 5 | `public double takeRevenueDue()` |  |
| 8465 | 5 | `public java.util.List<BuildingsStacks.Due> takeContractsDue()` |  |
| 8472 | 29 | **type** `public static final class Completion` | One building type and how many of it opened this month. |
| 8484 | 3 | `Completion(String building, long quantity)` _(in BuildingManager.Completion)_ | `quantity` opened, every one loose: a finish decided at the finish, as before R1e. |
| 8488 | 3 | `Completion(String building, long quantity, long loose, java.util.Map<String, Long> without)` _(in BuildingManager.Completion)_ |  |
| 8492 | 8 | `Completion(String building, long quantity, long loose, java.util.Map<String, Long> without, HousingRecipe housingRecipe)` _(in BuildingManager.Completion)_ |  |
| 8502 | 7 | `public void displayAllBuildings()` |  |
| 8512 | 7 | `public long countByName(String name)` | How many finished buildings of this name the city has. |
| 8530 | 7 | `public long underConstructionByName(String name)` | How many of one named building are on site right now. |
| 8538 | 8 | `public BuildingsTemplate getTemplateByName(String name)` |  |
| 8547 | 16 | `public long[] getTotalJobs()` |  |
| 8570 | 9 | `public List<BuildingsStacks> getStacksUnderConstruction()` | The stacks that currently have at least one building in progress, for the construction panel in the UI. |
| 8586 | 13 | `public double getRemainingConstructionPoints()` | Construction points still owed on everything on site. |
| 8615 | 8 | `public double productionUnderConstruction(BuildingType category)` | Production capacity of one category that is ON SITE but not finished. |
| 8632 | 10 | `public int getUnderConstructionByCategory(BuildingType category)` | Stacks of one category with work still on site. |
| 8657 | 8 | `public double getMaterialsInProgress()` | Materials already bought for buildings that are not finished yet. |
| 8677 | 7 | `public long getJobsUnderConstruction()` | Jobs that will exist once everything on site is finished. |
| 8686 | 9 | `public long getHouseCapacityUnderConstruction()` | Homes that will exist once everything on site is finished. |
| 8696 | 10 | `public int getUnderConstruction()` |  |
| 8706 | 3 | `public String getName(BuildingsTemplate selected)` |  |
| 8710 | 5 | `public long getTotalJobs(JobType type)` |  |
| 8724 | 3 | `public void setPostsPast(java.util.function.Supplier<long[]> hook)` |  |
| 8729 | 5 | `public long getPostsPast(JobType type)` | The posts of a job type the sectors run past their buildings' (setPostsPast()): 0 with none. |
| 8736 | 7 | `public long getTotalJobsAtEveryPost(JobType type)` | Every post of a job type the city's buildings have, offered this month or not (0.7.17). |
| 8745 | 5 | `private long stacksPosts(JobType type)` | Every post of a job type the stacks have, summed afresh. |

### THE POSTS HELD FOR ONE PASS (AP5, 2026-11-26) (lines 8751-8803)

| line | len | member | says |
|---:|---:|---|---|
| 8767 | 1 | `static void postsMoved()` | A stack's buildings, a building's posts or the list of stacks has changed: posts held for a pass are read afresh (AP5). |
| 8770 | 33 | **type** `static final class HeldPosts` | The stacks' posts and ordered sector groups (AP5/AP6), with the count of edits they were read at. |
| 8781 | 21 | `HeldPosts(long at, List<BuildingsStacks> stacks)` _(in BuildingManager.HeldPosts)_ |  |

### THE MONTH'S SECTOR WALKS (AP6, 2026-11-26) (lines 8804-8908)

| line | len | member | says |
|---:|---:|---|---|
| 8814 | 18 | `private HeldPosts heldPosts()` | The pass's posts, or the month's outside it, rebuilt after an edit; null only for an explicit bare reading. |
| 8854 | 27 | `public long getPostsWithheld(JobType type)` | The posts of a job type the sectors are not offering this month (0.7.17): the builders' laid-off crews. |
| 8886 | 22 | `public long getPostsWithheld(String sector, JobType type)` | The posts of a job type one sector does not offer this month: getPostsWithheld(type) for that sector alone (IC1). |

### THE GRID UNITS' POSTS (ASH1 finding 9, 2026-11-27) (lines 8909-9123)

| line | len | member | says |
|---:|---:|---|---|
| 8925 | 3 | `public void setGridShare(java.util.function.DoubleSupplier share)` | The hook for the share of the wires' carry the last dispatch used (ASH1); null offers every post of the grid units. |
| 8930 | 5 | `private double gridShareNow()` | The share of the grid units' posts offered this month: 1 without the hook or for a reading that is not a share. |
| 8937 | 3 | `private static boolean isGridSector(String sector)` | The posts of the grid units' sector are the city's: a building nobody in the private sector owns. |
| 8942 | 3 | `private long gridWithheld(long posts)` | The posts of a job type the grid units are not offering this month, from their whole count. |
| 8947 | 9 | `private long gridPosts(JobType type)` | Every post of a job type the grid units have, offered or not: the held stack sum in a pass, the walk of the stacks otherwise. |
| 8958 | 3 | `public long getGridPostsOffered(JobType type)` | The posts of a job type the grid units offer this month, at the share of the wires' carry used: what their payroll is struck on (Substations.costs()). |
| 8963 | 5 | `public long getPostsWithheld()` | getPostsWithheld() over every job type. |
| 8984 | 3 | `public long getTotalHomes()` | How many separate HOMES the city has, each holding one household. |
| 8995 | 3 | `public long[] homesBySize()` | The city's finished homes, counted by how big a household each one takes. |
| 9000 | 3 | `public long getHomesUnderConstruction()` | Homes that will exist once everything on site is finished. |
| 9005 | 1 | `public long getFoundingEndowments()` | How many founding endowments the city holds: 1 for a founded city, K for a harness's copy K times over (FW9; see the field). |
| 9008 | 1 | `public void setFoundingEndowments(long endowments)` | The load's (and ScaleCheck's) way to hold K endowments: the city's hundred places and its founding care and police, K times over. |
| 9011 | 1 | `public FoundingSchools getFoundingSchools()` | The schools and the faculty the city was founded with (EDU2; FoundingSchools). |
| 9014 | 1 | `public void setFoundingSchools(FoundingSchools schools)` | The founding's (Game.buildWorld()) and the load's way to say which founding schools the city holds. |
| 9017 | 1 | `public double foundingPlaces(EducationType type)` | The founding schools' places at a level, every endowment's (EDU2): the part of getStaffedEducationPlaces() and getBuiltEducationPlaces() no building gives. |
| 9020 | 1 | `public double foundingStaff(JobType type)` | The founding faculty of a university-band kind, every endowment's (EDU2). |
| 9023 | 3 | `public long getTotalHouseCapacity()` | The household places: the founding hundred (per endowment, FW9) and every residential building's. |
| 9034 | 3 | `public long getTotalStoreCoverage()` | Commercial Methods |
| 9039 | 3 | `public long getTotalStoreCapacity()` | Shelf room across the shops, in units. |
| 9087 | 6 | `public long getTotalConstructionCapacity()` | The nameplate of the builders' yards and depots, and nothing else since PT1-M4 (2026-10-23): the municipal works department's free 400 points are retired, and the city founds with a Builders' Yard instead (Game.foundi... |
| 9100 | 3 | `public int getConstructionMaterialsProduction()` | THE YARD'S OWN OUTPUT, and only that, since the sector template. |
| 9116 | 3 | `public long getFoodProduction()` | Kilograms of bakery goods the city's own ovens turn out a month. |
| 9120 | 3 | `public long getFoodCapacity()` |  |

### BY SECTOR (2026-09-11, the sector template) (lines 9124-9702)

| line | len | member | says |
|---:|---:|---|---|
| 9134 | 7 | `public double totalBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | Finished buildings only: quantity times the getter, over the sector's stacks. |
| 9143 | 9 | `double totalBySectorDrawn(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | The ungrouped sum, in the original list order (AP6): the bare figure held readings are checked against. |
| 9157 | 9 | `public List<BuildingsStacks> getSectorStacks(String sector)` | A sector's own stacks, in the city's list order; immutable grouping, live stacks (AP6). |
| 9171 | 7 | `public long standingWhere(java.util.function.Predicate<BuildingsTemplate> which)` | How many finished buildings, in every sector, have a template this accepts (FR7): Freight counts the bulk works a spur could be laid into. |
| 9180 | 9 | `public double underConstructionBySector(String sector, ToDoubleFunction<BuildingsTemplate> getter)` | Buildings on site only - what is coming. |
| 9200 | 3 | `public void setNewUnits(java.util.function.Function<BuildingsTemplate, NewUnit> resolve)` | Game hands in how a new building of a template is resolved (NewUnit.of()); null puts back the template as it stands. |
| 9205 | 1 | `public NewUnit newUnit(BuildingsTemplate t)` | One new building of `t` as it would open now (NewUnit.of()); null for none. |
| 9208 | 9 | `public double underConstructionOfNew(String sector, java.util.function.ToDoubleFunction<NewUnit> getter)` | Buildings on site only, each read as the new building it will open as (QN1): a sector's posts, output and input to come. |
| 9219 | 7 | `public long getUnderConstructionBySector(String sector)` | Orders on site for a sector, in buildings. |
| 9232 | 3 | `public double postsOnSite(String sector, JobType job)` | The posts of one tier that a sector's buildings under construction will offer when they open: buildings on site times the jobs of that tier each will open with (BA1; QN1, newUnit()). |
| 9243 | 9 | `public long[] getJobArrayBySector(String sector)` | The posts a sector's finished buildings offer, per tier: the buildings it OPERATES (BuildingsTemplate.getOperator()), which are its own and, for Freight, the city's sea terminals (FR3, the landlord port, docs/queue /F... |
| 9254 | 9 | `public long[] getOwnedJobArrayBySector(String sector)` | ...the posts of the buildings the sector OWNS (the old reading, before the ports' crews moved): its depots' and its track's, not the berths' crews it works for the city (FR3). |
| 9265 | 9 | `public long[] getCrewArrayBySector(String sector)` | ...and the posts it works but does not own, per tier: the crews of the city's berths for Freight (FR3), none for any other sector. |
| 9276 | 9 | `public long[] getCrewArrayByCargo(Ports.Cargo kind)` | The posts of the city's sea terminals that handle one kind of cargo, per tier (FR3): the crews of that kind's berths, for the Ports division's per-kind figures. |
| 9287 | 9 | `public double getLandSqFtBySector(String sector)` | Square feet a sector holds, standing and on site - the plot is occupied the day it is bought. |
| 9301 | 9 | `public double getWorksLandSqFtBySector(String sector, java.util.function.Predicate<BuildingsTemplate> works)` | ...the part of it that works stand on (ET3: `works` is Game.standsAnywhere()), which the books attribute to the steep ground first (EconomyManager.landByReliefOf()); getLandSqFtBySector() less this is its buildings'. |
| 9312 | 10 | `public double getBuildingsValueBySector(String sector)` | Finished and unfinished together, at cash plus materials at market - what the sector's buildings are worth. |
| 9329 | 9 | `public double getBuildingMaterialsBySector(String sector)` | The construction materials in a sector's buildings, finished and on site, in units (0.7.75, the sector statements' R6): what getBuildingsValueBySector() prices at today's materials, so a move in that price moves the s... |
| 9340 | 11 | `public long getCapacityInPortfolioBySector(String sector)` | People a sector's buildings hold, sites included. |
| 9353 | 5 | `public List<BuildingsTemplate> getTemplatesBySector(String sector)` | Every template a sector may build now: unknown buildings never reach any sector's planner (R2b). |
| 9360 | 5 | `public java.util.Set<String> sectorsNamed()` | Every sector name any template answers to, for the catalogue check. |
| 9377 | 13 | `public double getTotalByCategoryDouble(BuildingType category, ToDoubleFunction<BuildingsTemplate> getter)` | Universal methods |
| 9391 | 13 | `public long getTotalByCategoryInteger(BuildingType category, ToIntFunction<BuildingsTemplate> getter)` |  |
| 9405 | 12 | `public double getTotalDouble(ToDoubleFunction<BuildingsTemplate> getter)` |  |
| 9431 | 9 | `public long getCapacityInPortfolio(BuildingType category)` | People a category's buildings hold, plus those its SITES will hold. |
| 9448 | 10 | `public double getLandSqFtByCategory(BuildingType category)` | Square feet of lot held by one category, standing and under construction. |
| 9460 | 9 | `public double getWorksLandSqFtByCategory(BuildingType category, java.util.function.Predicate<BuildingsTemplate> works)` | ...the part of a category's land that works stand on (ET3: `works` is Game.standsAnywhere()); getLandSqFtByCategory() less this is its buildings'. |
| 9487 | 16 | `public double getCareCapacity(CareType care)` | How many people the city's finished buildings of one care type have room for. |
| 9524 | 26 | `public double getStaffedCareCapacity(CareType care, double[] jobFillRate)` | The same capacity, discounted by how much of it is actually staffed. |
| 9567 | 24 | `public double[] getStaffedEducationPlaces(double[] jobFillRate)` | School places, discounted by how much of the teaching staff turned up. |
| 9604 | 20 | `public double getStaffedSafetyCapacity(SafetyType safety, double[] jobFillRate)` | Officers or cells, discounted by how much of the staff turned up. |
| 9626 | 10 | `public double getSafetyCapacity(SafetyType safety)` | ...and without the discount: what the buildings would hold, the founding constabulary included (one for each founding endowment, FW9). |
| 9638 | 1 | `public double getFoundingOfficers()` | The officers of the founding constabulary (UX9): not a building, on nobody's payroll (SafetyType.foundingCapacity()), one endowment's for each founding the city holds (FW9). |
| 9641 | 10 | `public double getSafetyPayroll(SafetyType safety, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the police, or just the prisons. |
| 9653 | 9 | `public double getSafetyUpkeep(SafetyType safety)` | ...and their upkeep. |
| 9664 | 5 | `private double[] foundingPlaces()` | The founding schools' places by level, every endowment's (EDU2). |
| 9671 | 10 | `public double[] getBuiltEducationPlaces()` | Places without the staffing discount - what the buildings would seat, and the founding schools' (EDU2). |
| 9690 | 12 | `public double getCategoryPayroll(BuildingType category, double[] wagePerType, double[] jobFillRate)` | The healthcare service's wage bill, with the fill rate applied. |

### THE SAME TWO SUMS, NARROWED TO ONE SERVICE. (lines 9703-10131)

| line | len | member | says |
|---:|---:|---|---|
| 9718 | 10 | `public double getCarePayroll(CareType care, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the buildings providing one kind of care. |
| 9730 | 9 | `public double getCareUpkeep(CareType care)` | ...and what those same buildings cost to keep standing. |
| 9741 | 11 | `public double getSchoolPayroll(EducationType teaches, double[] wagePerType, double[] jobFillRate)` | The wage bill of just the schools teaching one course. |
| 9754 | 9 | `public double getSchoolUpkeep(EducationType teaches)` | ...and their upkeep. |
| 9765 | 12 | `private static double jobBill(BuildingsTemplate t, double[] wagePerType, double[] jobFillRate)` | One building's monthly wage bill, with the fill rate applied per post. |
| 9779 | 3 | `public double getUpkeepByCategory(BuildingType category)` | What the standing buildings of one category cost to run each month. |
| 9795 | 5 | `public double getBookValueByCategory(BuildingType category)` | Gross book value of everything standing in a category: cash paid plus the materials it consumed, valued at market. |
| 9802 | 4 | `public double getBookValueBySector(String sector)` | The same, for the buildings one sector owns - finished ones only. |
| 9814 | 9 | `public double getPortBookValueByCargo(Ports.Cargo kind)` | What the terminals of one kind of cargo standing are worth on the books (FR3, docs/queue/FR3.md 2, port dues): each PORTS building with a berth of this kind at its cash cost plus its materials at market, as getBookVal... |
| 9843 | 10 | `public double getWorkInProgressByCategory(BuildingType category)` | What a category has PAID FOR and not yet got: buildings on site, at the same valuation the finished ones carry. |
| 9855 | 3 | `public double getBuildingsValueByCategory(BuildingType category)` | Finished and unfinished together - what the sector's buildings are worth. |
| 9867 | 10 | `public long[] getJobArrayByName(String name)` | The same array, for one named building rather than a whole category. |
| 9878 | 22 | `public long[] getJobArrayPerCategory(BuildingType category)` |  |
| 9904 | 3 | `public long getConstructionMaterials()` | --------------------------------------------------------------------------- |
| 9908 | 4 | `public int getStackIndex(BuildingsTemplate template)` |  |
| 9913 | 8 | `public BuildingsTemplate getTemplate(int i)` |  |
| 9923 | 8 | `public long getQuantity(int i)` | How many of template id {@code i} are finished and standing. |
| 9932 | 3 | `public int getTemplateCount()` |  |
| 9936 | 9 | `public double[] getConstructionProgress()` |  |
| 9954 | 27 | `public double getTotalLandFootprint()` | Every square foot the city has committed to buildings - standing and on site both, since a half-built plant is occupying its plot. |
| 9988 | 16 | `public double getWorksLandFootprint(java.util.function.Predicate<BuildingsTemplate> works)` | The part of getTotalLandFootprint() that the buildings `works` picks stand on (ET2): the same sum, over the standing and on site, the stopped shells and the demolitions on site, of those templates alone - the ground L... |
| 10023 | 18 | `public long retire(BuildingsTemplate template, long quantity)` | Scraps finished buildings. |
| 10043 | 4 | `public long removable(BuildingsTemplate template)` | How many of this kind may be taken down: all that stand, less the structures of homes a family or an estate holds the title to (HO1). |
| 10049 | 3 | `public int getStackCount()` | How many stacks exist, for callers checking a save's arrays line up. |
| 10057 | 3 | `public List<BuildingsStacks> getStacksView()` | Every stack, in the order the month shares the crews out over them (R1; EquipmentForms): a read-only view of the live list, so a caller that adds a stack while walking it is walking a changed list. |
| 10066 | 7 | `public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById()` | The buildings each stack lacks a piece of equipment on, by template id and then by the piece's id, for the save (R1; BuildingsStacks' unfitted counts): only the templates with any, so a city with none unfitted writes ... |
| 10079 | 13 | `public void restoreUnfitted(java.util.Map<Integer, java.util.Map<String, Long>> byId)` | ...and back onto the stacks the load path has put up (R1): each template's counts, clamped to what stands. |
| 10098 | 8 | `public java.util.Map<Integer, List<BuildingsStacks.Lot>> getLotsById()` | The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots), for the save: only the sites with a lot, so a city founded the default way writes none and an old save, which has none, reads every ... |
| 10112 | 9 | `public void restoreLots(java.util.Map<Integer, List<BuildingsStacks.Lot>> byId)` | ...and back onto the sites the load path has put up (R1e), after their counts (restoreConstruction()): each lot clamped to what is on site, a piece the template no longer carries dropped (Fitout.without()); a template... |
| 10122 | 9 | `public long[] getUnderConstructionArray()` |  |

### Construction state for the save, keyed by template id. (lines 10132-10484)

| line | len | member | says |
|---:|---:|---|---|
| 10156 | 7 | `public int getMaxTemplateId()` | The highest id in the catalogue, not the number of templates. |
| 10164 | 10 | `public double[] getConstructionProgressById()` |  |
| 10175 | 10 | `public long[] getUnderConstructionById()` |  |
| 10187 | 10 | `public double[] getMaterialsOwedById()` | Material the sites still have to draw, by template id. |
| 10199 | 4 | `public void deliverToSites(BuildingsTemplate template, double units)` | Material delivered to a template's sites from the yard: off what they owe. |
| 10205 | 4 | `public void bookContract(BuildingsTemplate template, double amount)` | The builders' price for an order, on the stack it was placed on. |
| 10211 | 7 | `public void bookContract(BuildingsTemplate template, String payer, double recovered, double amount, double units, double allowa...` | ...and who placed it, with the material units it will draw beyond the yard and the allowance priced in for them (0.7.19), and the share of the tax on it the payer gets back (EconomyManager.taxRecoveredShare()). |
| 10223 | 4 | `public void noteContractPoints(BuildingsTemplate t, String payer, double points)` | The points an order of {@code payer}'s put on site (FC2b), booked after its contract (bookContract()): what a payer's share of a shared site is read by (BuildingsStacks.homePointsShare()). |
| 10229 | 12 | **type** `public static final class ContractRecord` | One payer's contract on one template's sites, as the save carries it (0.7.19). |
| 10243 | 32 | `public java.util.List<ContractRecord> getContractRecords()` | Every payer's contract on site, for the save. |
| 10277 | 10 | `public void restoreContractRecords(java.util.List<ContractRecord> records)` | ...and back onto the stacks the load path has put up. |
| 10296 | 15 | `public void inferContracts(java.util.function.Function<BuildingsTemplate, String> payerOf, java.util.function.ToDoubleBiFunctio...` | Every stack's contract read as one payer's, for a save from before the payers were kept (0.7.19; Game, OLD CONTRACTS): the whole contract left, the material its sites still owe, and an allowance of the contract less t... |
| 10313 | 10 | `public void spreadContracts(double unearned)` | One order book, spread over the sites by the points they still owe. |
| 10325 | 10 | `public double[] getContractValueById()` | The builders' contracts still on site, by template id. |
| 10337 | 5 | `public double getMaterialsOwed()` | ...and in total, for the screens. |
| 10350 | 13 | `public boolean restoreConstruction(int templateId, long underConstruction, double progress, double materialsOwed, double contra...` | Puts a template's in-progress work back onto its stack. |
| 10364 | 9 | `public void setConstructionProgress(double[] progress)` |  |
| 10374 | 9 | `public void setUnderConstructionArray(int[] progress)` |  |
| 10384 | 3 | `public void setConstructionMaterials(long constructionMaterials)` |  |
| 10388 | 5 | `public void clearStacks()` |  |
| 10419 | 3 | `public void handleConstructionMaterials(long required)` | Takes the order's materials out of the yard, importing whatever is short. |
| 10430 | 5 | `public long takeFromYard(long required)` | Takes what the yard has, up to what was asked. |
| 10436 | 9 | `public BuildingsStacks getStack(BuildingsTemplate template)` |  |
| 10448 | 4 | `static { ... }` |  |
| 10453 | 7 | `public void resetBuildingManager()` |  |
| 10463 | 12 | `public void redenominate(double scale)` | Every template's price, and the materials the city is holding, in the new unit. |
| 10478 | 5 | `public void seedConstants(double unit)` | Re-seeds every template's price at a given unit - since 0.7.42 the unit over the expected price level, every month (Game.restrikeMoneyConstants()). |

