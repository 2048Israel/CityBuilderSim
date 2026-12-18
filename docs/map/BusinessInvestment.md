# BusinessInvestment.java - 2,646 lines · 216 methods · 13 constants · model

`ham/citybuildersim/BusinessInvestment.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Capacity planning for the private sector.
> 
> Each month every business looks at the demand it can see, forecasts where
> that demand will be by the time a new building could actually open, and
> expands if the extra capacity would pay for itself. This is the ordinary
> operations question - how much capacity do I need, and when do I have to
> start building it - rather than anything clever.
> 
> THREE PIECES
> 
>   1. DEMAND. Each sector measures a different thing, and getting this right
>      matters more than the forecast does. Real estate looks at JOBS, not
>      population - population is min(housing, jobs x 2.25), so a landlord
>      that watched population would conclude demand had stopped exactly
>      when it was the one causing the shortage. Retail looks at customers
>      against store coverage. A maker looks at what its market wants
>      against what it can make.
> 
>   2. LEAD TIME. A building takes as long as its share of the builders'
>      site output needs to finish it (leadTime(), BuildingManager.waitFor();
>      constructionPoints / cityOutput until 0.7.17), so demand is projected
>      to completion plus a planning horizon.
> 
>   3. THE BRAKE. Businesses here borrow freely, so something has to stop a
>      loss-making expansion spiral: a project must service its own debt -
>      since 0.7.113 the interest on its whole cost, whoever pays (Jerus's
>      decisions A and A13; Game.consider(), ON ITS WHOLE COST), where until
>      then a project the till paid for was asked nothing.
>      That is a business test rather than a credit limit, which is the
>      honest place for it - the lender is willing, the business shouldn't be.
>      Since 0.7.11 a landlord's home is asked the mortgage lender's test
>      instead (Mortgage.decide()); every other order still asks this one.
>      Both read the rate less the inflation the owners expect since 0.7.42
>      and 0.7.44 (THE HURDLE IS REAL, realTestRate()).
> 
> SINCE THE SECTOR TEMPLATE (2026-09-11) this class is the shared
> arithmetic and the two generic rules - the maker's expansion and the two
> ways to shrink. Each sector's own decision is Sector.plan(); the landlords,
> the shops, the builders, the mills and the mines override it, and a
> sector that is a factory does not. The bank's branch has its own planner
> here because the bank is not a sector.

**Uses:** [NewUnit](NewUnit.md) (64), [BuildingsTemplate](BuildingsTemplate.md) (58), [Sector](Sector.md) (53), [Game](Game.md) (31), [Fitout](Fitout.md) (29), [RecipeChanges](RecipeChanges.md) (24), [Good](Good.md) (21), [FleetEconomics](FleetEconomics.md) (18), [FleetPlan](FleetPlan.md) (12), [MoneyText](MoneyText.md) (11), [StackCrew](StackCrew.md) (8), [Sectors](Sectors.md) (5), [BuildingsStacks](BuildingsStacks.md) (5), [GoodsMarket](GoodsMarket.md) (5), [EquipmentFit](EquipmentFit.md) (5), [BuildingManager](BuildingManager.md) (4), [Equipment](Equipment.md) (4), [Retail](Retail.md) (4), [LandManager](LandManager.md) (3), [Formats](Formats.md) (3), [FamilyModel](FamilyModel.md) (3), [LicenceFees](LicenceFees.md) (3), [EconomyManager](EconomyManager.md) (2), [Mortgage](Mortgage.md) (2), [ProcessingSector](ProcessingSector.md) (2), [Markets](Markets.md) (2), [Bank](Bank.md) (2), [Landmasses](Landmasses.md) (2), [JobType](JobType.md) (2), [Recipes](Recipes.md) (2)... and 9 more

**Used by (120):** [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuilder](AutoBuilder.md), [Automotive](Automotive.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankScreen](BankScreen.md), [BuildAdvice](BuildAdvice.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCard](BuildCard.md), [BuildCardCheck](BuildCardCheck.md), [BuildScreen](BuildScreen.md), [BuildersFirstCheck](BuildersFirstCheck.md), [BuildersShort](BuildersShort.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingManager](BuildingManager.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessServices](BusinessServices.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CarCheck](CarCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CoalMining](CoalMining.md), [CoalMiningCheck](CoalMiningCheck.md), [Construction](Construction.md), [ConstructionScreen](ConstructionScreen.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CurrencyCheck](CurrencyCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [ER1Check](ER1Check.md), [EquipmentCheck](EquipmentCheck.md), [EquipmentFit](EquipmentFit.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExtractionSector](ExtractionSector.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessing](FoodProcessing.md), [FoodProcessingCheck](FoodProcessingCheck.md), [Forestry](Forestry.md), [ForestryCheck](ForestryCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [Freight](Freight.md), [FreightViewCheck](FreightViewCheck.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GoldMining](GoldMining.md), [HaulageCheck](HaulageCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HousingCheck](HousingCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HungerCheck](HungerCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [IndustryView](IndustryView.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFees](LicenceFees.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetail](LuxuryRetail.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [Manufacturing](Manufacturing.md), [ManufacturingCheck](ManufacturingCheck.md), [Materials](Materials.md), [MaterialsCheck](MaterialsCheck.md), [MortgageCheck](MortgageCheck.md), [NewUnitCheck](NewUnitCheck.md), [Oil](Oil.md), [OilCheck](OilCheck.md), [OilView](OilView.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [PolicyCheck](PolicyCheck.md), [PortCheck](PortCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerPlanCheck](PowerPlanCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PrizeCheck](PrizeCheck.md), [ProcessingSector](ProcessingSector.md), [Quarrying](Quarrying.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealEstate](RealEstate.md), [RefineryCheck](RefineryCheck.md), [Refining](Refining.md), [ReformDials](ReformDials.md), [Research](Research.md), [ResearchCheck](ResearchCheck.md), [Restaurants](Restaurants.md), [RestaurantsCheck](RestaurantsCheck.md), [Retail](Retail.md), [RunWorksCheck](RunWorksCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorScreen](SectorScreen.md), [SpreadPlanner](SpreadPlanner.md), [StaffingTieCheck](StaffingTieCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [TownGridCheck](TownGridCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WellCheck](WellCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 91 | SECTORS A FIXTURE HAS ASKED TO SIT OUT (2026-09-13) |
| 693 | EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02) |
| 815 | RETIREMENT |
| 1144 | THE MAKER'S RULE - the default Sector.plan() |
| 1507 | THE BANK'S BRANCH - not a sector, so its planner lives here |
| 1564 | THE BRAKE |
| 1642 | THE INTEREST ON THE WAIT (BA1, 2026-11-02) |
| 1709 | DEAR CONTRACTS (BA1, 2026-11-04) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `BusinessInvestment.PLANNING_HORIZON` | `6` | The least months of demand growth to build ahead of, on top of the lead time: what a building that opens inside it plans for (horizonFor() grows it with a lead time past it, since BA1). |
| 58 | `BusinessInvestment.TREND_WINDOW` | `12` | How many months of population history to measure the trend over. |
| 61 | `BusinessInvestment.HORIZON_MOST` | `TREND_WINDOW` | The furthest past an order's opening that a sector plans its demand growth: a trend read over TREND_WINDOW months is not projected further than that past the opening (BA1). |
| 86 | `BusinessInvestment.TARGET_HEADROOM` | `.05` | Below this much spare capacity (as a fraction of demand), start building. |
| 89 | `BusinessInvestment.PROFIT_OVER_INTEREST` | `1.25` | A project must clear its interest by this much to be worth doing. |
| 147 | `BusinessInvestment.BACKLOG_MONTHS_BEFORE_EXPANDING` | `9` | Months of construction backlog above which the builders build themselves more capacity. |
| 571 | `BusinessInvestment.MIN_MONTHS_OF_SITE_WORK` | `TREND_WINDOW / 2` | The months of site work kept before the builders size an order to their median (OG1): half the window. |
| 829 | `BusinessInvestment.RETIREMENT_LOSS_MONTHS` | `6` | Consecutive loss-making months before a sector starts selling capacity. |
| 832 | `BusinessInvestment.RETIREMENT_SLACK` | `.25` | Capacity has to exceed demand by this much before any of it is spare. |
| 835 | `BusinessInvestment.MAX_RETIREMENT_FRACTION` | `.25` | Most of its excess a sector will scrap in one month. |
| 846 | `BusinessInvestment.DISTRESS_LOSS_MONTHS` | `24` | Months of operating and net losses before a sector that is overdrawn and refused credit starts liquidating plant it is actually using. |
| 855 | `BusinessInvestment.BLEED_MONTHS` | `DISTRESS_LOSS_MONTHS` | The months a price taker takes to sell its biggest holding once its plant has run at an operating loss DISTRESS_LOSS_MONTHS running (its own saved streak, getOperatingLossMonths(), the old metal it sold left out, not ... |
| 1629 | `BusinessInvestment.REAL_HURDLE_FLOOR` | `.25` | The least of the rate a project is tested against, however much inflation its owners expect: a quarter of it. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 117 | `private final java.util.Set<String> held` |  |
| 138 | `private boolean branchesHeld` | THE BANK'S BRANCHES, HELD (ST3, 2026-11-09). |
| 149 | `private final BuildingManager buildingManager` |  |
| 150 | `private final EconomyManager economyManager` |  |
| 152 | `private final List<Long> populationHistory` |  |
| 155 | `private final java.util.Map<String, Integer> lossMonths` | Consecutive months each sector has lost money. |
| 158 | `private final java.util.Map<String, Integer> operatingLossMonths` | Consecutive months each sector's plant has run at an operating loss, the old metal it sold left out (AQ1): the streak both distress rules read (QR1), apart from lossMonths, which interest alone can keep climbing. |
| 161 | `private double landAvailable` | What the city has left to sell, and what it is charging for it. |
| 162 | `private double landPricePerSqFt` |  |
| 176 | `private double landAvailableForWorks` | ...and what a works that may stand anywhere has (ET2, Game.standsAnywhere(); LandManager.freeForAnyone(true)): the steep ground no building may have too. |
| 188 | `private double landAvailableForRuns` | ...and what a run has (ET4, Game.isRun(); LandManager.freeForAnyone(Use.RUN)): a railway line is laid across every class of ground in the city's proportions, as much of it as the room the buildings leave it. |
| 212 | `private java.util.Map<String, double[]> zoneLand` | THE INVESTORS' GROUND BY ZONE (0.7.107, batch Z1; Jerus's Z3 and Z4). |
| 237 | `public final String sector` |  |
| 238 | `public final BuildingsTemplate template` |  |
| 239 | `public final long quantity` |  |
| 240 | `public final String reason` |  |
| 241 | `private final MoneyText reasonText` |  |
| 242 | `public final boolean build` |  |
| 248 | `public final boolean landBlocked` | True when the ONLY thing stopping this was nowhere to put it - the one refusal the player can personally clear, by annexing. |
| 256 | `public final Sector.Staffing heldForStaff` | The staffing test that refused this, when it was a hold for want of workers (Sector.Staffing), with the building and the sector it was asked of; null for every other decision. |
| 276 | `public final Equipment piece` | The piece of equipment this decision FITS to a standing building of `template` instead of building one (R1b; EquipmentFit.choose()); null for every decision that builds or holds. |
| 277 | `final FleetPlan refitPlan` |  |
| 315 | `public final long closes` | The count that closes the town's gap of a shop's order at or past it (Retail.plan(); the advisor's words); 0 for every other order. |
| 318 | `private final Sector staffingSector` | The planner's staffing test, asked of each count that might be built. |
| 319 | `private final StaffingWindow staffingWindow` |  |
| 320 | `final boolean farmFloor` |  |
| 574 | `private final List<Double> siteWorkOrdered` | The points each recent month ordered of the builders, their own depots left out, oldest first (OG1). |
| 576 | `private double othersOwedAfterAdvance` | What everyone else's sites owed when the last advance ended; NaN before the first (OG1). |
| 686 | `private OrderWatch orderWatch` |  |
| 801 | `private double unlinkedFree` | THE GROUND ACROSS THE WATER (ET5, 2026-10-25). |
| 802 | `private String unlinkedNames` |  |
| 1632 | `private double expectedInflation` | Expected inflation, a fraction a year, as Game last handed it; 0 for the nominal test. |
| 1675 | `private java.util.function.DoubleSupplier orderWaitOutput` | The site output an order's wait is read at (Game.orderWaitOutput()); null in a bare fixture, where no wait is known and every carry is 1. |
| 1756 | `private FamilyModel families` | The household mix, so a residential building can be priced on who would actually live in it. |
| 1761 | `private Bank bank` | The bank, so the advisor can see when credit has got dear. |
| 1773 | `private Game newUnitGame` | A NEW BUILDING'S FIGURES (QN1, 2026-11-19): every estimate, gate and future total here reads one new building of a template as a NewUnit - the recipe, posts, draw, output and input the building would open with - resol... |
| 1820 | `private final Sector owner` |  |
| 1821 | `private final NewUnit unit` |  |
| 1822 | `private final long count` |  |
| 1823 | `private final Fitout fit` |  |
| 1824 | `private final FleetPlan physicalPlan` |  |
| 1825 | `private final Good promisedGood` |  |
| 1826 | `private final double promisedOutput` |  |
| 1827 | `private Game.BuildQuote paidInvoice` |  |
| 1828 | `private Double land` |  |
| 1829 | `private Double earned` |  |
| 1830 | `private Double running` |  |
| 1831 | `private Double farmFloorProfit` |  |
| 1832 | `private Sector.Staffing staffing` |  |
| 2106 | `private final Game game` |  |
| 2107 | `private final Sector owner` |  |
| 2108 | `private final NewUnit priced` |  |
| 2109 | `private final OpeningCrew crew` |  |
| 2110 | `private final boolean quantityFit` |  |
| 2111 | `private List<OrderEarnings> fitAlternatives` |  |
| 2112 | `private boolean fixed` |  |
| 2113 | `private final double profitPerUnit` |  |
| 2114 | `private boolean readBounds` |  |
| 2115 | `private boolean payrollOnly` |  |
| 2116 | `private boolean branch` |  |
| 2117 | `private double standingBranchPayroll` |  |
| 2118 | `private double equipmentRoyalty` |  |
| 2119 | `private double cropFeedValue` |  |
| 2120 | `private OperatingCeiling ceiling` |  |
| 2121 | `private double[] wages` |  |
| 2286 | `private final Game game` |  |
| 2287 | `private final NewUnit unit` |  |
| 2288 | `private final long count` |  |
| 2289 | `private long[] posts` |  |
| 2290 | `private double perUnit` |  |
| 2291 | `private StackCrew.Opening projection` |  |
| 2292 | `private FleetEconomics economics` |  |
| 2293 | `private final FleetPlan plan` |  |
| 2294 | `private final OpeningOrder order` |  |
| 2355 | `private java.util.function.ToDoubleFunction<NewUnit> licenceCost` |  |
| 2356 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> standingLicenceCost` |  |
| 2357 | `private boolean nativeLicence` |  |
| 2477 | `private final BuildingsTemplate template` |  |
| 2478 | `private final double minimumPoints` |  |
| 2479 | `private final BuildingManager.ForeignTerms foreign` |  |
| 2480 | `private final double deepFactor` |  |
| 2481 | `private final double output` |  |
| 2482 | `private final boolean canWorkOvertime` |  |
| 2532 | `private java.util.function.BiFunction<BuildingsTemplate, Long, Fitout> fitout` | The equipment a new building of a template would come with if ordered now (R1e; Fitout.of(), wired by Game): what the quote prices and the site keeps, so what a business reckons is what it is charged. |
| 2549 | `private java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> runWorksCost` | What the cuts, viaducts and tunnels of an order of a run would cost the builders' customer before the builders' tax (ET4; Game.runWorksCost(), wired by Game): the Freight sector's investor sees what a rail line costs ... |
| 2609 | `private DeepWaterPrice deepWaterPrice` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 2595 | **type** `public class BusinessInvestment` | Capacity planning for the private sector. |
| 69 | 4 | `public static double horizonFor(double lead)` | The months of demand growth a sector plans past an order's opening, for a building that takes {@code lead} months (BA1): a horizon that grows with how long its buildings take. |
| 79 | 5 | `public static double leadFor(double months)` | The lead whose demand growth is planned over {@code months} (BA1): the inverse of {@code lead + horizonFor(lead)}, which rises strictly with the lead, so a figure that only carries the sum (BuildAdvice.Ahead.months())... |

### SECTORS A FIXTURE HAS ASKED TO SIT OUT (2026-09-13) (lines 91-692)

| line | len | member | says |
|---:|---:|---|---|
| 120 | 1 | `public void holdSector(String key)` | Harnesses only: this sector will not ask to build for the rest of the run. |
| 123 | 1 | `public void releaseSector(String key)` | Harnesses only (0.7.91, WellCheck): this sector asks to build again. |
| 126 | 1 | `public boolean isHeld(String key)` | Whether a sector has been held out by a fixture. |
| 141 | 1 | `public void holdBranches()` | Harnesses only (ST3): the bank's branches neither open nor close for the rest of the run. |
| 144 | 1 | `public boolean areBranchesHeld()` | Whether a fixture has held the bank's branches (holdBranches()). |
| 164 | 6 | `public void setLandAvailable(double sqFt, double pricePerSqFt)` |  |
| 179 | 3 | `public void setLandAvailableForWorks(double sqFt)` | The ground free for anyone for a works that may stand anywhere, square feet - handed in after setLandAvailable(). |
| 191 | 3 | `public void setLandAvailableForRuns(double sqFt)` | The ground free for anyone for a run, square feet - handed in after setLandAvailable(). |
| 196 | 5 | `private double landAvailableFor(BuildingsTemplate template)` | The ground free for anyone that this building may take: a works's (ET2) or a run's (ET4) where one is handed in, the buildings' otherwise. |
| 215 | 3 | `public void setZoneLand(java.util.Map<String, double[]> zones)` | Each zoned sector's {held square feet, price share} (LandManager.zoneLand()); empty or null for none. |
| 220 | 4 | `public double zoneHeldFor(String sector)` | What a sector's zone holds for it, square feet; 0 with none. |
| 226 | 7 | `private double zonedForOthers(String sector)` | ...and what the other sectors' zones hold: ground this one cannot have. |
| 235 | 176 | **type** `public static class Decision` | What the engine decided, and why - surfaced on the sector screens. |
| 258 | 4 | `public Decision(String sector, BuildingsTemplate template, long quantity, String reason, boolean build)` _(in BusinessInvestment.Decision)_ |  |
| 263 | 3 | `public Decision(String sector, BuildingsTemplate template, long quantity, MoneyText reason, boolean build)` _(in BusinessInvestment.Decision)_ |  |
| 267 | 4 | `public Decision(String sector, BuildingsTemplate template, long quantity, String reason, boolean build, boolean landBlocked)` _(in BusinessInvestment.Decision)_ |  |
| 279 | 4 | `private Decision(String sector, BuildingsTemplate template, long quantity, String reason, boolean build, boolean landBlocked, S...` _(in BusinessInvestment.Decision)_ |  |
| 284 | 18 | `private Decision(String sector, BuildingsTemplate template, long quantity, String reason, MoneyText reasonText, boolean build, ...` _(in BusinessInvestment.Decision)_ |  |
| 323 | 4 | `public Decision atFarmFloor()` _(in BusinessInvestment.Decision)_ | The fields underwrite every count at the export floor, including a cash-funded trim. |
| 329 | 4 | `Decision staffedBy(Sector employer, long closes)` _(in BusinessInvestment.Decision)_ | This order, carrying its planner's staffing test and the count that closes the town's gap (zero for none). |
| 335 | 4 | `Decision withStaffingWindow(long staffedThrough, long closes)` _(in BusinessInvestment.Decision)_ | AshbourneMendsCheck's two deliberate staffing windows. |
| 340 | 3 | **type** `private record StaffingWindow(long through, long from)` _(in BusinessInvestment.Decision)_ |  |
| 341 | 1 | `boolean includes(long lo, long hi)` _(in BusinessInvestment.Decision.StaffingWindow)_ |  |
| 345 | 4 | `public Decision withQuantity(long count)` _(in BusinessInvestment.Decision)_ | A planner's smaller limit on this order, with the gate it was ordered under. |
| 351 | 4 | `public boolean staffs(long n)` _(in BusinessInvestment.Decision)_ | Whether `n` of this order pass the staffing test it was ordered under, asked of `n` itself where the planner gave its test. |
| 356 | 3 | `Sector.StaffingSearch staffingSearch()` _(in BusinessInvestment.Decision)_ |  |
| 360 | 1 | `boolean hasStaffingGate()` _(in BusinessInvestment.Decision)_ |  |
| 362 | 3 | `boolean staffs(long n, Sector.StaffingSearch search)` _(in BusinessInvestment.Decision)_ |  |
| 366 | 5 | `boolean staffs(OpeningOrder order, Sector.StaffingSearch search)` _(in BusinessInvestment.Decision)_ |  |
| 372 | 3 | `boolean mayStaff(long lo, long hi, Sector.StaffingSearch search)` _(in BusinessInvestment.Decision)_ |  |
| 377 | 3 | `public static Decision fit(String sector, BuildingsTemplate t, Equipment piece, String reason)` _(in BusinessInvestment.Decision)_ | The month's decision is to fit one building of `t` with `piece` (R1b; quantity 1, and `build` is true: it spends); the reason in the planner's words. |
| 381 | 4 | `static Decision fit(String sector, FleetPlan plan, MoneyText reason)` _(in BusinessInvestment.Decision)_ |  |
| 386 | 3 | `public static Decision fit(String sector, BuildingsTemplate t, Equipment piece, MoneyText reason)` _(in BusinessInvestment.Decision)_ |  |
| 391 | 1 | `public MoneyText reasonText()` _(in BusinessInvestment.Decision)_ | The advisor can file this reason and later read it in the city's current unit. |
| 393 | 3 | `public static Decision no(String sector, String reason)` _(in BusinessInvestment.Decision)_ |  |
| 397 | 3 | `public static Decision no(String sector, MoneyText reason)` _(in BusinessInvestment.Decision)_ |  |
| 402 | 3 | `public static Decision unstaffed(String sector, Sector.Staffing held, String reason)` _(in BusinessInvestment.Decision)_ | Held back by the staffing test; the reason is the test's own words, and the test rides along (LD1). |
| 407 | 3 | `public static Decision noLand(String sector, String reason)` _(in BusinessInvestment.Decision)_ | Wanted to build, had nowhere to put it. |
| 412 | 4 | `public BusinessInvestment(BuildingManager buildingManager, EconomyManager economyManager)` |  |
| 418 | 6 | `public void recordMonth(long population)` | Call once a month, before the sectors are asked what they want to build. |
| 430 | 6 | `public double getPopulationGrowth()` | Average monthly population change over the window. |
| 446 | 4 | `public double reachablePopulation()` | The most people this city could physically hold once everything on site is finished. |
| 467 | 5 | `public double leadTime(BuildingsTemplate template, long quantity, double siteOutput)` | Months before an order of this building would actually open: the wait it would have at this month's shares of the site output (BuildingManager.waitFor() - everything on site plus the order, by the crew each can use, u... |
| 473 | 5 | `public double leadTime(BuildingsTemplate template, long quantity, double siteOutput, Fitout fit)` |  |
| 495 | 4 | `public int orderSize(double shortfall, double capacityPerUnit, BuildingsTemplate template)` | How many of a building to order: enough to close the gap, floored at one and never more plots than the city has land to sell. |
| 531 | 8 | `public static long largestThatPasses(long most, java.util.function.LongPredicate passes)` | The largest n of up to {@code most} for which {@code passes} holds, a test that holds of an order of n only if it holds of every smaller one (the n-th building passes with the n - 1 before it counted); at least one, w... |
| 545 | 3 | `public long gapOrder(Sector sector, BuildingsTemplate t, long wanted)` | An order of {@code wanted} of {@code t} for {@code sector}, the gap its plan measured (OG1, THE ORDER IS THE GAP): no more than the plots the city has for it nor than it could staff together (Sector.staffableCount()),... |
| 579 | 4 | `public double othersOwedOnSite()` | The points owed on every site but the builders' own depots and yards (OG1): the queue less pointsOwedBySector(CONSTRUCTION). |
| 585 | 5 | `public void beforeSitesAdvance()` | Call once a month as the sites' advance begins (SimulationEngine): the month's orders join the record. |
| 592 | 3 | `public void afterSitesAdvance()` | ...and once as it ends: what the sites still owe is where the next month's orders are counted from. |
| 600 | 6 | `public double typicalMonthOfSiteWork()` | The work a typical month orders of the builders (OG1): the median of the months kept, so one month's spike - a playtest move of 18 million points - is worked off rather than built for; NaN under MIN_MONTHS_OF_SITE_WORK. |
| 607 | 1 | `public List<Double> getSiteWorkOrdered()` |  |
| 610 | 1 | `public Double getOthersOwedAfterAdvance()` | The point the next month's orders count from, null before the first advance (a save's form: a JSON number is never NaN). |
| 613 | 6 | `public void restoreSiteWork(List<Double> ordered, Double owedAfterAdvance)` | A save's record (DataSave.buildersWork); a save from before OG1 has none and starts it again. |
| 660 | 25 | **type** `public interface OrderWatch` | HARNESSES ONLY (0.7.54): told every order the searches decide - Game.consider() and Mortgage.decide() through Game.watchOrders() (and orderSize() here, until BA1 took the wait out of it) - with what each was asked, so... |
| 662 | 1 | `default void proposalRead(NewUnit unit)` _(in BusinessInvestment.OrderWatch)_ | BusinessInvestment.newUnit(): the proposal the planner actually received. |
| 664 | 1 | `default void invested(Decision decision, double cash, double perUnitProfit, Game.Afford found)` _(in BusinessInvestment.OrderWatch)_ | Game.consider(): the order, the till it was judged on, one building's profit, and what was found. |
| 666 | 3 | `default void invested(Decision decision, double cash, java.util.function.LongToDoubleFunction earns, Game.Afford found)` _(in BusinessInvestment.OrderWatch)_ | ...with the earnings the buyer reads for each candidate count. |
| 670 | 1 | `default void sliceSearched(Decision decision, Game.SlicePhase phase, Game.SliceWork work)` _(in BusinessInvestment.OrderWatch)_ | Work done by each independent financing search, with the actual order's kind. |
| 672 | 1 | `default void fundingRetried(Decision decision, Game.FundingRetry work)` _(in BusinessInvestment.OrderWatch)_ | Actual build attempts, and the cheaper paid-invoice tests between them. |
| 674 | 1 | `default void staffingSearched(Sector sector, BuildingsTemplate template, Sector.StaffingWork work)` _(in BusinessInvestment.OrderWatch)_ | The planner's own staffing search, before offering the order to the lender. |
| 676 | 2 | `default void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, double cash, double noiPerUnit, double annua...` _(in BusinessInvestment.OrderWatch)_ | Game.considerOnMortgage(): what Mortgage.decide() was asked, and its answer. |
| 680 | 4 | `default void mortgaged(long asked, java.util.function.LongToDoubleFunction costOf, java.util.function.LongToDoubleFunction noiO...` _(in BusinessInvestment.OrderWatch)_ | ...with the lender's own reading of each size it was shown, noiOf(n) a building's rent less its carry in an order of n (Mortgage.decide() reads each slice at its own rent roll, RES3c); noiPerUnit is the whole order's. |
| 689 | 1 | `public void watchOrders(OrderWatch watch)` | Harnesses only: see OrderWatch; Game.watchOrders() sets it. |
| 691 | 1 | `OrderWatch orderWatch()` |  |

### EVERY BUSINESS MAY BUILD AHEAD (BA1, 2026-11-02) (lines 693-814)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 4 | `public double monthsOfWorkOnSite(String sector, double siteOutput)` | Months of the builders' site output a sector's sites owe (0.7.17): the points owed over the output. |
| 750 | 7 | `public int ordersOnSite(String sector)` | How many orders a sector holds on site (BA1): its stacks with buildings under construction. |
| 765 | 10 | `public double monthsAheadOf(String sector, double siteOutput)` | How far ahead a sector is building (BA1): the longest wait any of its stacks on site has at this month's shares of the site output (BuildingManager.waitOnSite(), the build card's "N on site"), in months. |
| 777 | 7 | `public int plotsAvailableFor(BuildingsTemplate template)` | How many of these the city currently has room for. |
| 786 | 8 | `public String landReason(BuildingsTemplate template)` | Why a sector could not build, when land is what stopped it - with the numbers, because the player can fix this one: "no land - needs 743 m\u00b2, 301 m\u00b2 free" (in square feet until 0.7.68; LandManager.areaWords()... |
| 805 | 4 | `public void setUnlinkedLand(double sqFt, String names)` | The unbuilt dry ground the city owns on landmasses it has not linked, square feet, and their names for a sentence (LandManager.getUnlinkedFreeSqFt(), getUnlinkedNames()); 0 and empty for none. |
| 811 | 3 | `public static String zonedForOthersWords(double sqFt)` | What the other sectors' zones hold, as a land refusal names it (0.7.107's words, shared since 0.7.109 with the build card's own land gate and the "Could not build" word): "55.9 km² is zoned for others". |

### RETIREMENT (lines 815-1143)

| line | len | member | says |
|---:|---:|---|---|
| 858 | 7 | `public void recordSectorResult(String sector, double netIncome)` | Call once a month with each sector's net income. |
| 869 | 10 | `public void recordOperatingResult(Sector sector)` | Call once a month with each sector, after its statement is closed: adds a month to its operating-loss streak when its running result (operating income less the old metal it sold to the Scrap Yards, the sale of a scrap... |
| 892 | 6 | `public void noteOpened(String sector)` | A sector that has just opened something starts its count again. |
| 906 | 3 | `public java.util.Map<String, Integer> getLossMonthsState()` | THE TWO HISTORIES, CARRIED. |
| 910 | 4 | `public void restoreLossMonths(java.util.Map<String, Integer> saved)` |  |
| 916 | 3 | `public java.util.Map<String, Integer> getOperatingLossMonthsState()` | The operating-loss streaks as saved, keyed by sector name (AQ1). |
| 921 | 4 | `public void restoreOperatingLossMonths(java.util.Map<String, Integer> saved)` | Puts the saved operating-loss streaks back; a save written before AQ1 has none and the streak starts again at 0 (AQ1). |
| 926 | 3 | `public java.util.List<Long> getPopulationHistory()` |  |
| 930 | 6 | `public void restorePopulationHistory(java.util.List<Long> saved)` |  |
| 937 | 3 | `public int getLossMonths(String sector)` |  |
| 942 | 3 | `public int getOperatingLossMonths(String sector)` | The months in a row a sector's plant has run at an operating loss, the old metal it sold left out (AQ1). |
| 955 | 69 | `public Decision planRetirement(Sector sector, double demand, double capacity, long ordersInFlight)` | Whether a sector should sell capacity, and how much. |
| 1044 | 4 | `private static boolean makesWhatItSells(Sector sector, BuildingsTemplate template)` | WHAT A SECTOR IN DISTRESS MAY SELL IS ANYTHING IT MAKES WITH (0.7.12 round 7). |
| 1068 | 75 | `public Decision planDistressRetirement(Sector sector, double cash, long ordersInFlight)` | Whether a sector that cannot pay its way and cannot borrow should shed capacity anyway. |

### THE MAKER'S RULE - the default Sector.plan() (lines 1144-1506)

| line | len | member | says |
|---:|---:|---|---|
| 1152 | 170 | `public Decision planMaker(Sector sector, Game game)` |  |
| 1346 | 3 | `public double forecast(Sector sector, GoodsMarket market)` | The demand a maker plans against: the smaller of the trend and this month (high AND been high - see planMaker), and no more than the sector can see on its customers' books over the months the trend looks back (Good.pl... |
| 1357 | 6 | `public Forecast forecastTerms(Sector sector, GoodsMarket market)` | The three readings forecast() takes the smallest of, and that figure: the take's trend over the months the good plans on (GoodsMarket.getDemandTrend(), every unit filled at home or abroad and every draw); this month's... |
| 1370 | 4 | **type** `public record Forecast(double trend, double month, double visible, double value)` | What a maker's investors count, a month (MTI1): the three readings and the smallest, which is the forecast. |
| 1372 | 1 | `public boolean book()` _(in BusinessInvestment.Forecast)_ | Whether the customers' book is the reading that held the forecast: below both takes. |
| 1383 | 5 | `public double growthFactor(double months)` | THE CITY'S FUTURE, READ ONE WAY (0.7.51): how much bigger demand will be in `months`, by the population trend over the window - never below today, and never past where the people could live (the cap above planMaker()'... |
| 1390 | 4 | `private double growthShare()` | The population trend as a share a month, for projecting a good's demand forward. |
| 1401 | 3 | `private static double knownCost(double raw)` | A break-even that a sector with nothing running cannot state. |
| 1410 | 3 | `double makerMarginAtMost(Sector sector, NewUnit t)` | The resolved unit's traded output less traded inputs at full planned production. |
| 1415 | 3 | `double makerMarginPerBuilding(Sector sector, NewUnit unit, long count)` | A fixed recipe's full-output margin per building at this opening count. |
| 1419 | 47 | `private double makerMargin(Sector sector, NewUnit t, Map<Good, Double> made, long count, OpeningOrder order)` |  |
| 1467 | 4 | `double makerRoom(Sector sector, Good good)` |  |
| 1473 | 3 | `public double marginAtMost(Sector sector, NewUnit unit, double fullMargin)` | The operating rate lies in [0,1] for the first unit and is fixed for a sector already running. |
| 1484 | 22 | `public double standingCostOf(Sector sector, BuildingsTemplate t)` | What a building costs its owner just for standing: the repairs and the property tax, at today's prices and the sector's own rate. |

### THE BANK'S BRANCH - not a sector, so its planner lives here (lines 1507-1563)

| line | len | member | says |
|---:|---:|---|---|
| 1531 | 32 | `public Decision planBank()` | Whether to open another bank branch. |

### THE BRAKE (lines 1564-1641)

| line | len | member | says |
|---:|---:|---|---|
| 1583 | 4 | `public boolean servicesItsOwnDebt(double estimatedMonthlyProfit, double amountBorrowed, double annualRate)` | Whether a project can carry the debt it needs: if the new capacity cannot out-earn the interest on the money that built it, by a margin, the business declines the project even though the lender would fund it. |
| 1596 | 5 | `public double interestHurdle(double amountBorrowed, double annualRate)` | The monthly profit servicesItsOwnDebt() asks for on {@code amountBorrowed} at {@code annualRate}: the interest at the real rate, times PROFIT_OVER_INTEREST; minus infinity when nothing is borrowed (anything carries it). |
| 1624 | 3 | `public double realTestRate(double annualRate)` | The rate a project is tested at: this one less the inflation its owners expect, never under REAL_HURDLE_FLOOR of it. |
| 1635 | 3 | `public void setExpectedInflation(double expected)` | Told each month by Game (Expectations.getExpectedInflation() once the basket is based, 0 before). |
| 1640 | 1 | `public double getExpectedInflation()` | What servicesItsOwnDebt() takes off the rate, a fraction a year. |

### THE INTEREST ON THE WAIT (BA1, 2026-11-02) (lines 1642-1708)

| line | len | member | says |
|---:|---:|---|---|
| 1678 | 1 | `public void setOrderWaitOutput(java.util.function.DoubleSupplier output)` | Hands in the site output an order's wait is read at (Game.orderWaitOutput()); null clears it, and every carry is exactly 1 again. |
| 1686 | 7 | `public double waitCarry(double annualRate, double months)` | What a cost grows to over a wait of `months` at the real test rate of `annualRate`: (1 + i)^months for i the monthly real rate (realTestRate()). |
| 1703 | 5 | `public double carryOf(BuildingsTemplate t, long n, double annualRate)` | The carry of an order of `n` of `t` (waitCarry() over leadTime(): the whole wait, the months until its last building opens, at this month's site output as Game hands it in), times dearOf() while contracts are dear (DE... |

### DEAR CONTRACTS (BA1, 2026-11-04) (lines 1709-2646)

| line | len | member | says |
|---:|---:|---|---|
| 1749 | 5 | `public double dearOf(BuildingsTemplate t, long n)` | What a money test grows an order's cost by while contracts are dear (DEAR CONTRACTS): the order's own multiple on the builders' price (BuildingManager.orderPriceMultiplier() for `n` of `t`'s points), counted once more. |
| 1757 | 1 | `public void setFamilies(FamilyModel families)` |  |
| 1758 | 1 | `public FamilyModel families()` |  |
| 1762 | 5 | `public void setBank(Bank bank)` |  |
| 1776 | 3 | `void setNewUnitGame(Game game)` | The city whose fittings and committed stacks the planner reads. |
| 1781 | 3 | `public OpeningOrder order(Sector owner, BuildingsTemplate template, long count)` | A read of one exact order, with the equipment selected for that count. |
| 1785 | 3 | `public OpeningOrder order(String payer, BuildingsTemplate template, long count)` |  |
| 1789 | 3 | `public OpeningOrder order(BuildingsTemplate template, long count)` |  |
| 1793 | 3 | `public OpeningOrder order(NewUnit unit, long count)` |  |
| 1798 | 3 | `public OpeningOrder order(Sector owner, NewUnit unit, long count)` | Read an exact order whose physical alternative has already been supplied. |
| 1802 | 3 | `OpeningOrder orderAfter(Sector owner, BuildingsTemplate template, long count, Good promisedGood, double promisedOutput)` |  |
| 1806 | 3 | `final OpeningOrder order(Sector owner, long count, Fitout fit)` |  |
| 1810 | 4 | `public OpeningOrder order(Sector owner, Game.BuildQuote invoice)` |  |
| 1819 | 138 | **type** `public final class OpeningOrder` | Short-lived opening appraisal. |
| 1834 | 3 | `private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1838 | 3 | `private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit, Good promisedGood, double promisedOutput)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1842 | 16 | `private OpeningOrder(Sector owner, NewUnit physical, long count, Fitout fit, Good promisedGood, double promisedOutput, Game.Bui...` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1859 | 1 | `public NewUnit unit()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1860 | 1 | `public BuildingsTemplate template()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1861 | 1 | `public Fitout fit()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1862 | 1 | `public long count()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1863 | 1 | `public FleetPlan plan()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1864 | 1 | `FleetEconomics economics()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1866 | 3 | `boolean matchesPayer(Game game, Investor payer)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1870 | 3 | `public long[] crew()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1874 | 4 | `public Sector.Staffing staffing()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1879 | 3 | `public double payroll()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1883 | 4 | `public double runningCosts()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1888 | 1 | `FleetEconomics.PowerChange power()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1890 | 1 | `public double goodsUsed(Good good)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1892 | 5 | `public double marketable(Good good)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1899 | 4 | `Game.BuildQuote invoice()` _(in BusinessInvestment.OpeningOrder)_ | The invoice charged at the build door. |
| 1904 | 4 | `public double landCost()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1909 | 3 | `public double cashCost()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1913 | 3 | `double testedCapital(ham.citybuildersim.sectors.SpreadPlanner.MoneyGate gate, double till)` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1917 | 4 | `public double profit()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1923 | 4 | `public double makerProfit(Map<Good, Double> outputPerBuilding)` _(in BusinessInvestment.OpeningOrder)_ | Traded goods valued once against the maker's common market, then the full operating bill. |
| 1928 | 1 | `public double makerProfit()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1931 | 14 | `public double monthlyAtFarmFloor()` _(in BusinessInvestment.OpeningOrder)_ | Underwrite the whole crop order at the export price it can receive after it fills the local market. |
| 1946 | 4 | `public boolean passesFarmFloor()` _(in BusinessInvestment.OpeningOrder)_ |  |
| 1952 | 4 | `public double haulageContribution()` _(in BusinessInvestment.OpeningOrder)_ | The regulated freight account's marginal variable contribution at current held trucks and demand. |
| 1959 | 5 | `public NewUnit newUnit(BuildingsTemplate t, long count)` |  |
| 1970 | 4 | `double newBranchExtra(NewUnit branch)` | What a new branch's own crew costs over a later branch's cached cost (QN1; Bank.newBranchCost()): the proposed branch's added payroll less one share of the standing branches' payroll. |
| 1977 | 8 | `private double wageBillFor(NewUnit t)` | The marginal payroll per building of the opening quote, or of one fresh order. |
| 1986 | 3 | `private boolean hasOpeningChange(NewUnit unit)` |  |
| 1991 | 9 | `double standingWageBill(BuildingsTemplate t)` | One share of the payroll of the supplied operating fleet. |
| 2001 | 3 | `private double wageBill(long[] crew)` |  |
| 2010 | 7 | `NewUnit openedUnit(Game game, NewUnit unit, long count)` | The settlement and crew for the requested count. |
| 2019 | 3 | `NewUnit quotedOpeningUnit(Game game, NewUnit unit)` | A per-building read uses the order's quoted or selected count. |
| 2023 | 5 | `private static NewUnit openingUnitAt(Game game, NewUnit unit, long count)` |  |
| 2030 | 4 | `OrderEarnings orderEarnings(Game game, Decision decision)` | Earnings of each slice, at the resolved unit's operating figures and the crew the slice adds. |
| 2036 | 40 | `double siteEarnings(Game game, BuildingsStacks stack, String payer, double shareBuildings)` | A payer owns a points share of the joint site. |
| 2077 | 7 | `private double siteProfit(OpeningOrder order)` |  |
| 2085 | 1 | **type** `private record SiteCrew(long[] crew, double payrollPerUnit, FleetEconomics economics, long count) implement...` |  |
| 2087 | 16 | `private double profitAsGiven(OpeningOrder order)` |  |
| 2105 | 159 | **type** `final class OrderEarnings` | The sector's estimate calls for payroll only where its own formula pays it. |
| 2123 | 3 | `OrderEarnings(Game game, Sector owner, NewUnit unit)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2127 | 8 | `private OrderEarnings(Game game, Sector owner, NewUnit unit, boolean quantityFit)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2136 | 9 | `OrderEarnings(double fixedProfit)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2146 | 1 | `double fixedProfitPerUnit()` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2148 | 1 | `boolean hasFixedProfit()` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2150 | 43 | `private void readBounds()` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2194 | 4 | `boolean hasRange()` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2199 | 44 | `double upperPerUnit(long lo, long hi)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2244 | 3 | `double profitAt(long n)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2248 | 4 | `double profitAt(long n, Fitout fit)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2254 | 3 | `NewUnit candidateAt(long quantity)` _(in BusinessInvestment.OrderEarnings)_ | The chosen operating recipe, with the crew and fleet change of the entire candidate. |
| 2258 | 5 | `OpeningOrder candidate(long quantity, Fitout fit)` _(in BusinessInvestment.OrderEarnings)_ |  |
| 2266 | 18 | **type** `public record OperatingCeiling(double revenue, double standing, double otherCost, double freight, Double pa...` | An upper operating margin followed by lower costs, subtracted in the same order as the estimate. |
| 2268 | 3 | `public OperatingCeiling(double revenue, double standing, double otherCost, double freight)` _(in BusinessInvestment.OperatingCeiling)_ |  |
| 2273 | 3 | `public static OperatingCeiling payrollOnly(double revenue, double standing, double payrollShare)` _(in BusinessInvestment.OperatingCeiling)_ | Use the payroll share directly where every other running cost can only decrease earnings. |
| 2277 | 6 | `private double lessRunningCosts(RecipeChanges.CrewRange running)` _(in BusinessInvestment.OperatingCeiling)_ |  |
| 2285 | 60 | **type** `private final class OpeningCrew implements NewUnit.OpeningQuote` |  |
| 2296 | 3 | `OpeningCrew(Game game, NewUnit unit, long count)` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2300 | 3 | `OpeningCrew(Game game, NewUnit unit, long count, FleetPlan plan)` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2304 | 7 | `OpeningCrew(Game game, NewUnit unit, long count, FleetPlan plan, OpeningOrder order)` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2312 | 4 | `double capitalPerUnit()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2317 | 8 | `public long[] crew()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2326 | 4 | `private StackCrew.Opening projection()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2331 | 4 | `public double payrollPerUnit()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2336 | 4 | `public FleetEconomics economics()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2341 | 3 | `public long count()` _(in BusinessInvestment.OpeningCrew)_ |  |
| 2351 | 3 | `public static double operatingRateOf(double rate)` | A sector's operating rate as a planning figure: what it is, unless the sector has nothing running yet, in which case a plant that does not exist runs at nameplate on paper. |
| 2360 | 4 | `void useLicenceCosts()` | The city's typed opening royalty. |
| 2366 | 4 | `public void setLicenceCost(java.util.function.ToDoubleFunction<NewUnit> cost)` | A harness can supply its own rent, with no bound inferred from the native royalty. |
| 2372 | 3 | `public void setStandingLicenceCost(java.util.function.ToDoubleFunction<BuildingsTemplate> cost)` | The corresponding royalty for an installed building's standing valuation. |
| 2378 | 5 | `private double runningCostOf(NewUnit t)` | ...for one new building already resolved (QN1): its own posts, draw and water, and the rent LicenceFees.forNew() strikes on it. |
| 2385 | 3 | `public double openingRunningCostPerUnit(NewUnit unit)` | A sector's per-building operating bill at the selected count. |
| 2390 | 5 | `public double openingCapitalPerUnit(NewUnit unit)` | One building's share of capital at the selected count. |
| 2398 | 3 | `public double standingRunningCostOf(BuildingsTemplate t)` | The same operating costs with the installed entry's standing royalty (R2c). |
| 2402 | 3 | `private double runningCostOf(NewUnit t, double fee)` |  |
| 2406 | 16 | `private double runningCostOf(NewUnit t, double payroll, double fee)` |  |
| 2423 | 1 | `private double coalPrice()` |  |
| 2425 | 6 | `private static FleetEconomics.PowerChange projectedPower(NewUnit unit)` |  |
| 2445 | 11 | `private double totalCostOf(BuildingsTemplate t, long quantity, double deepFactor)` | Cash price of a building, matching what Game charges: the builders' price for the work - its labour at today's wages (0.7.19) - plus any materials that have to be bought beyond the city's yard, at the market price, wi... |
| 2457 | 15 | `private double totalCostOf(Fitout fit, long quantity, double deepFactor, double scarcity)` |  |
| 2473 | 1 | **type** `record OrderTerms(double scarcity, Fitout fit)` |  |
| 2476 | 51 | **type** `final class OrderCosts` | One quantity search observes the same builders and works until it returns. |
| 2484 | 11 | `OrderCosts(BuildingsTemplate template)` _(in BusinessInvestment.OrderCosts)_ |  |
| 2496 | 1 | `double estimatedCost(long quantity)` _(in BusinessInvestment.OrderCosts)_ |  |
| 2498 | 3 | `double estimatedCost(long quantity, OrderTerms terms)` _(in BusinessInvestment.OrderCosts)_ |  |
| 2502 | 6 | `OrderTerms terms(long quantity)` _(in BusinessInvestment.OrderCosts)_ |  |
| 2509 | 5 | `java.util.function.DoubleUnaryOperator carryByRate(long quantity, OrderTerms quote)` _(in BusinessInvestment.OrderCosts)_ |  |
| 2516 | 10 | `double waitCarryFloor(long quantity, long hi, double annualRate, boolean sharedSite)` _(in BusinessInvestment.OrderCosts)_ | Every ordinary crew together gives a minimum wait, unless a joined city site can run on overtime. |
| 2535 | 3 | `public void setFitout(java.util.function.BiFunction<BuildingsTemplate, Long, Fitout> fit)` | Hands in the fitout of a new building (Game: Fitout.of()); null clears it. |
| 2539 | 4 | `private Fitout fitoutOf(BuildingsTemplate t, long quantity)` |  |
| 2552 | 3 | `public void setRunWorksCost(java.util.function.ToDoubleBiFunction<BuildingsTemplate, Long> price)` | Hands in the price of a run's works on the city's slopes (Game.runWorksCost()); null clears it. |
| 2562 | 7 | `private double groundCostOf(BuildingsTemplate t, long quantity)` | The ground under an order, as Game.buildFor() charges it: the part its sector's zone holds at the zone's price, the rest at the going price (0.7.107, LandManager.priceFor(sqFt, sector)); with no zone, the going price. |
| 2570 | 3 | `public double getCostOf(BuildingsTemplate t, long quantity)` |  |
| 2575 | 6 | `boolean hasMonotoneOrderCost(BuildingsTemplate t)` | With plain ground and no special works or variable builder premium, all three cost terms only grow. |
| 2583 | 15 | `double orderCostPerUnitFloor(BuildingsTemplate t, long n)` | A lower bound on the cost per unit at this or any larger plain order. |
| 2605 | 3 | **type** `public interface DeepWaterPrice` | What the deep-water works of an order of `quantity` of a platform or its well cost the builders' customer before the builders' tax at `factor` times a jacket's price (DW1; Game.deepWater(), wired by Game): the quote's... |
| 2606 | 1 | `double moneyBeforeTax(BuildingsTemplate t, long quantity, double factor)` _(in BusinessInvestment.DeepWaterPrice)_ |  |
| 2612 | 3 | `public void setDeepWaterPrice(DeepWaterPrice price)` | Hands in the price of a floating platform's deep-water works (Game.deepWater()); null clears it. |
| 2617 | 6 | `private double deepWaterFactorOf(BuildingsTemplate t)` | How many times a jacket's price the next unit of an order of this costs at sea (DW1; sectors.Oil.deepWaterFactor()): 1 for every template but an Offshore Platform and its well, and for those in a sea a jacket stands in. |
| 2629 | 3 | `public double getCostOfAt(BuildingsTemplate t, long quantity, double deepFactor)` | getCostOf() with the deep-water works priced at `deepFactor` times a jacket's price rather than at the depth of the next unit (DW1): the Oil planner judges a platform and its wells together, on the field it would stan... |
| 2640 | 6 | `public int yardCovers(BuildingsTemplate t)` | How many of this building the city's yard of construction materials covers before getCostOf() buys the rest at the market - where its cost turns steeper; Integer.MAX_VALUE for a building that needs none. |

