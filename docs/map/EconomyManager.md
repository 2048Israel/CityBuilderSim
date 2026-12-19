# EconomyManager.java - 3,124 lines · 313 methods · 10 constants · model

`ham/citybuildersim/EconomyManager.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The private economy: every sector, every market, the credit desk, the
> tax policy and the national accounts, and the month they run in.
> 
> SINCE THE SECTOR TEMPLATE (2026-09-11) this class holds a REGISTRY and
> loops it. It used to hold five handlers by name and loop them by hand in
> eleven places - pricing credit, charging property tax, pushing balance
> sheets, settling loans, striking VAT, banking the month, restoring a save
> - and each of those was a place a seventh sector would have been
> forgotten. See Sectors, Sector and claude/the-sector-template.md.
> 
> WHAT IS STILL HERE BY NAME: the two housing figures the landlords need
> from the family model and the land office (see updateHousing()), and
> the shops' budget constraint, which Game hands in from the households.
> Both are inputs to a sector that is not a factory, and they arrive here
> because this class already talks to everything that produces them.

**Uses:** [Sector](Sector.md) (72), [BuildingsTemplate](BuildingsTemplate.md) (40), [Good](Good.md) (16), [BuildingType](BuildingType.md) (15), [Currency](Currency.md) (14), [TaxPolicy](TaxPolicy.md) (12), [NationalAccounts](NationalAccounts.md) (11), [BusinessDebtManager](BusinessDebtManager.md) (7), [JobType](JobType.md) (6), [Markets](Markets.md) (5), [SalesTaxLedger](SalesTaxLedger.md) (5), [BuildingManager](BuildingManager.md) (4), [Traffic](Traffic.md) (4), [Zoning](Zoning.md) (4), [RealEstate](RealEstate.md) (4), [HousingInventory](HousingInventory.md) (4), [SectorState](SectorState.md) (4), [Sectors](Sectors.md) (3), [LandManager](LandManager.md) (3), [PriceLevel](PriceLevel.md) (3), [Statement](Statement.md) (3), [OutwardInvestment](OutwardInvestment.md) (3), [Retail](Retail.md) (3), [BondMarket](BondMarket.md) (3), [Equity](Equity.md) (3), [WageBand](WageBand.md) (3), [GoodsMarket](GoodsMarket.md) (2), [FamilyModel](FamilyModel.md) (2), [PowerDispatch](PowerDispatch.md) (2), [SupplierCredit](SupplierCredit.md) (2)... and 13 more

**Used by (111):** [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowCheck](BorrowCheck.md), [Borrowing](Borrowing.md), [BuildAdvice](BuildAdvice.md), [BuildCardCheck](BuildCardCheck.md), [BuildingDataCheck](BuildingDataCheck.md), [BusinessInvestment](BusinessInvestment.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CityNeeds](CityNeeds.md), [CopperBufferCheck](CopperBufferCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [DataSave](DataSave.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EducationCheck](EducationCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FitoutCheck](FitoutCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GdpOverYearCheck](GdpOverYearCheck.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundInputCheck](GroundInputCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRowsCheck](HomeRowsCheck.md), [HousingCheck](HousingCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LabourCheck](LabourCheck.md), [LandClassCheck](LandClassCheck.md), [LongPlaytest](LongPlaytest.md), [Materials](Materials.md), [MaterialsCheck](MaterialsCheck.md), [MoneyAudit](MoneyAudit.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [Offending](Offending.md), [OilCheck](OilCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OutsideCheck](OutsideCheck.md), [OutwardInvestment](OutwardInvestment.md), [PanelPagesCheck](PanelPagesCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [PassThroughCheck](PassThroughCheck.md), [PeopleScreen](PeopleScreen.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlow](PromisesFlow.md), [PromisesFlowCheck](PromisesFlowCheck.md), [RES5Check](RES5Check.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recipes](Recipes.md), [ReformFields](ReformFields.md), [ReformFlowTwin](ReformFlowTwin.md), [ResearchViewCheck](ResearchViewCheck.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SaveFileCheck](SaveFileCheck.md), [ScaleCheck](ScaleCheck.md), [Sector](Sector.md), [SectorBooks](SectorBooks.md), [SectorStatementCheck](SectorStatementCheck.md), [SimulationEngine](SimulationEngine.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TradeScreen](TradeScreen.md), [TreasuryCheck](TreasuryCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [WellCheck](WellCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 31 | THE CITY'S PARTS |
| 62 | WHAT THE CITY TELLS THE ECONOMY EACH MONTH |
| 166 | · utilities |
| 345 | · the world |
| 364 | THE D$ THE GOODS ARE STRUCK AT (AN1, 2026-10-22) |
| 427 | · the land |
| 502 | · the land by class of ground (ET3, 2026-10-25) |
| 594 | HOUSING - what the landlords need from the family model and the land office |
| 801 | CASH BY NAME - the seam almost everything routes through |
| 815 | THE MONTH, AT THE TOP |
| 920 | · the statements' splits (0.7.74, R1 and R2) |
| 971 | · property tax |
| 1023 | · THE HOMES REAL ESTATE NO LONGER OWNS (HO1) |
| 1121 | · maintenance |
| 1241 | · the builders' sales tax |
| 1323 | THE REBATES ON A NEW HOME, AND THE CITY'S (0.7.19, revised) |
| 1539 | · the strike |
| 1701 | INSOLVENCY, at the bottom of the investment step |
| 1837 | WHAT THE BANK PAID THE SECTORS FOR THE MONEY IN THEIR TILLS |
| 1854 | THE OWNERS AND THE MONEY ABROAD |
| 2020 | THE MONTH, IN THE MIDDLE AND AT THE BOTTOM |
| 2046 | THE CITY'S BOOKS |
| 2170 | · WHAT THE POLICY TAB ASKS (0.7.36) |
| 2237 | · EI and the student grant (2026-09-11) |
| 2336 | · the services |
| 2379 | THE TRANSIT BOOKS (2026-09-16) |
| 2446 | · pensions |
| 2489 | THE NATIONAL ACCOUNTS |
| 2904 | CONVENIENCES - the prices the screens and the harnesses ask for by name |
| 2921 | SAVE AND RESTORE |
| 2954 | PRINTERS, RESET, THE REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 394 | `EconomyManager.PASS_THROUGH` | `1 / 36.0` | How much of the gap, in logs, between the D$ the city's goods were last struck at and today's D$ they close in a month: a thirty-sixth, so half of a move in two years and 29% of it in the first - the dock's 64% in a y... |
| 1132 | `EconomyManager.CITY_MAINTAINED` | `{ BuildingType.ELECTRICITY, BuildingType.WATER, BuildingType.INFRASTRUCTURE, ...` | EVERY BUILDING IN THE CITY, BILLED FOR STANDING THERE. |
| 1146 | `EconomyManager.MAINTENANCE_RATE` | `ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12` |  |
| 1382 | `EconomyManager.PBRH_MIN_UNITS` | `4` | A building with this many dwellings or more is purpose-built rental housing (CRA: "at least 4 residential units each with a private kitchen, a private bathroom, and a private living area"). |
| 1384 | `EconomyManager.NRRP_SHARE` | `.36` | The new residential rental property rebate's share of the tax on a unit: 36% (Excise Tax Act section 256.2(3)(a); CRA RC4231). |
| 1386 | `EconomyManager.NRRP_CAP` | `6.3 * PriceLevel.FACTOR` | ...and its most a unit, in founding thousands: $6,300. |
| 1388 | `EconomyManager.NRRP_FULL_BELOW` | `350 * PriceLevel.FACTOR` | ...in full for a unit worth up to this, in founding thousands: $350,000. |
| 1390 | `EconomyManager.NRRP_NONE_FROM` | `450 * PriceLevel.FACTOR` | ...and none for a unit worth this or more: $450,000. |
| 1863 | `EconomyManager.BUDGET_NOISE` | `1e-12` | The share of its terms (what the settle leaves it, what it could raise) under which a purchase budget is arithmetic noise and reads nothing (est.: a double carries sixteen digits, and a budget is the sum of two figure... |
| 3025 | `EconomyManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `private final BuildingManager buildingManager` |  |
| 36 | `private final Markets markets` |  |
| 37 | `private final Sectors sectors` |  |
| 38 | `private final BusinessDebtManager businessDebtManager` |  |
| 39 | `private final TaxPolicy taxPolicy` |  |
| 40 | `private final SalesTaxLedger salesTaxLedger` |  |
| 41 | `private final NationalAccounts nationalAccounts` |  |
| 66 | `private double cash` |  |
| 67 | `private long totalJobs` |  |
| 68 | `private long population` |  |
| 69 | `private long households` |  |
| 70 | `private double totalWage` |  |
| 71 | `private final double[] fillRate` |  |
| 74 | `private final double[] wageRates` | What ONE job of each tier costs a month, as PopulationManager last set it. |
| 77 | `private double[] staffedWagePerType` | The wage bill per job type, staffed, for the banded wage tax. |
| 80 | `private long[] bankJobs` | The bank's posts, so its tellers can be charged to the bank and not to the shops. |
| 95 | `private double cityCrudeTonnes, cityCrudeImports, cityCrudeExports` | The city's own crude for the month's accounts (0.7.85; StrategicReserve): the tonnes its strategic reserve holds - among the goods held, beside the sectors' - and what the strike settled of its fill bought abroad and ... |
| 104 | `private double utilityImports` | What the utility bought across the edge this month, city money: the coal from the world and the plants' variable upkeep (PW1). |
| 168 | `private double pricePerWatt` |  |
| 170 | `private double pricePerWattIndustry, pricePerWattWorks` | The struck book's other two prices (PW1): Heavy Industry and Mining, and what a works' surplus is paid. |
| 171 | `private double pricePerWaterUnit` |  |
| 250 | `private java.util.function.DoubleSupplier householdsHomesKw` | The kW of the households' homes the grid lights (HomePower.electrifiedKw()), which they pay for and Real Estate does not; 0 until the game wires it (PW8). |
| 255 | `private java.util.function.DoubleSupplier homesTariff` | The homes' tariff, city money a kWh delivered (HomePower.rateCase(), PW8): what a home's power is valued at in its carry; 0 until the game wires it. |
| 260 | `private java.util.function.DoubleSupplier homesElectrified` | The share of the households' homes the grid lights (HomePower.electrifiedShare(), PW8): the share of a home's power its tenant pays the utility; 1 until the game wires it. |
| 275 | `private boolean tenantsWholeCost` | Whether a new home is held to the tenant's whole cost of it (housingBuildHurdle(), PW8): true in every game. |
| 354 | `private double exchangeRate` | Every world price in the game is quoted by the world in ITS money and converted at this rate - times the world's own price level, which is how world inflation rides in. |
| 397 | `private double struckRate` | The D$ per US$ the goods were last struck at; 0 until the first strike, which strikes at the D$ itself. |
| 400 | `private double passThroughSpeed` | The speed the goods follow the D$ at: PASS_THROUGH, unless a harness's twin is told otherwise (not saved; a reload strikes at PASS_THROUGH). |
| 434 | `private double landPricePerSqFt` | What the city currently charges for a square foot, so assessed values track the price the player sets. |
| 463 | `private Zoning zoning` | The city's zones, and what each holds of the free ground (LandManager.heldBy()); Game wires both, a bare economy has none. |
| 464 | `private java.util.function.ToDoubleFunction<String> zoneHeld` |  |
| 515 | `private boolean landFlatOnly` |  |
| 516 | `private double foothillPricePerSqFt, steepPricePerSqFt` |  |
| 517 | `private LandManager.ReliefUse landUse` |  |
| 518 | `private java.util.function.Predicate<BuildingsTemplate> worksTest` |  |
| 519 | `private java.util.function.Predicate<BuildingsTemplate> runsTest` |  |
| 520 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> plotPrice` |  |
| 598 | `private double householdCount` |  |
| 599 | `private double marginalHousingCost` |  |
| 600 | `private double occupiedHomes` |  |
| 601 | `private double studioSeekers, familySeekers, studioSeekerHeads, familySeekerHeads` |  |
| 935 | `private final Map<String, double[]> interestByKind` |  |
| 936 | `private final Map<String, double[][]> debtByKind` |  |
| 939 | `private int creditMonth` | The month of the last credit settle, which the bonds' maturities are read against (settleBusinessCredit()). |
| 958 | `private final Map<String, double[][]> debtMovedAtSheet` | ...AND, SINCE 0.7.75, WHAT HAD MOVED IT AND WHAT THE SHEET WAS PRICED AT (the sector statements' R7 and R6), read at the same push: the running totals of its principal borrowed, repaid and written off by kind (Busines... |
| 959 | `private final Map<String, double[]> valuedAt` |  |
| 960 | `private final Map<String, double[]> valuedByClass` |  |
| 973 | `private double totalPropertyTax` |  |
| 974 | `private final Map<String, Double> propertyTaxBySector` |  |
| 1039 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> homesHeldElsewhere` |  |
| 1139 | `private double maintenanceBillTotal` |  |
| 1140 | `private double maintenanceMaterialsTotal` |  |
| 1141 | `private double maintenancePointsTotal` |  |
| 1142 | `private double cityMaintenanceBill` |  |
| 1143 | `private double bankMaintenanceBill` |  |
| 1144 | `private final Map<String, Double> maintenanceBySector` |  |
| 1182 | `private java.util.function.DoubleSupplier streetUtilisation` | GRAVEL'S REPAIRS RISE WITH ITS TRAFFIC (FR7 2.2, Jerus's star 5, 2026-10-18): a Gravel Road is charged at the share of BuildingsTemplate.gravelRepairsAt() at the streets' utilisation as it stands (InfrastructureManage... |
| 1393 | `private java.util.function.DoubleSupplier foundingToToday` | Today's money for a founding dollar: the month's price index over the unit. |
| 1705 | `private double overdraftForgivenThisMonth` |  |
| 1706 | `private final Map<String, Double> overdraftForgivenBySector` |  |
| 1707 | `private final Map<String, Double> overdraftForgivenThisMonthBySector` |  |
| 1841 | `private final Map<String, Double> depositInterestPaid` |  |
| 1858 | `private OutwardInvestment outward` |  |
| 1973 | `private BondMarket bondMarket` | The bond market (0.7.12), wired by Game: its maturities are paid at the credit settle, and the other sectors' bonds a company holds are among its assets. |
| 1987 | `private Equity equity` |  |
| 1991 | `private final Map<String, Double> equityRaised` |  |
| 1992 | `private final Map<String, Double> dividendsPaid` |  |
| 1993 | `private final Map<String, Double> sharesBoughtBack` |  |
| 1998 | `private final Map<String, Double> stolen` | Taken from each sector's till by thieves this month. |
| 2050 | `private double salesTax` |  |
| 2051 | `private double totalWageTax` |  |
| 2052 | `private double totalBankTax` |  |
| 2053 | `private double totalContributions` |  |
| 2054 | `private double interest` |  |
| 2058 | `private double foreignInterest` | CD9 (CD7-E, 2026-11-08): the month's coupons abroad, every money's, in D$: the foreign paper's interest, paid at once (Game.payForeignInterest through TreasuryLine.FOREIGN_INTEREST) and handed here where the budget's ... |
| 2059 | `private double utilityIncome` |  |
| 2060 | `private double debt` |  |
| 2061 | `private double GDP` |  |
| 2062 | `private double yearGDP` |  |
| 2239 | `private double totalEiPremiums` |  |
| 2240 | `private double eiBenefits` |  |
| 2241 | `private double studentGrants` |  |
| 2244 | `private double totalHealthPremiums` | The month's health premium off every wage, struck in getTaxIncome() beside the EI premium (2026-09-19). |
| 2257 | `private double studentLoanInterest` | The interest the graduates paid the treasury on their student loans this month (2026-09-21): a revenue line beside the premiums, set by Game off the household ledger the month it is struck. |
| 2266 | `private double centralBankRemittance, centralBankInterest` | THE CENTRAL BANK'S TWO BUDGET LINES (0.7.0), set by Game where the central bank settles with the treasury at the top of the month: the remittance in, the interest on the advances out. |
| 2277 | `private double fundTransfer` | THE TRANSFER FROM THE CITY'S FUND (0.7.14), set by Game where the treasury settles, for the central bank's lines' reason: Game moves the cash there. |
| 2283 | `private double foodAssistance` | FOOD ASSISTANCE (0.7.43), set by Game where the treasury pays it, after the month's sale - for the central bank's lines' reason: Game moves the cash there. |
| 2297 | `private double cityRepairsPaid, arrearsPaidDown, reserveCrudeBought, reserveCrudeSold` | THE FOUR LINES 0.7.102 TOOK INSIDE THE BUDGET'S TOTALS (A15), set by Game where the treasury pays or takes them, for the central bank's lines' reason: the repairs to the city's own buildings as paid (chargeBuildingMai... |
| 2309 | `private double publicIpCharges` | The licence the city's own patented works paid abroad at the last strike (R2c-P; Game.settlePublicLicences()), a budget line, an import and part of the services valued at cost. |
| 2338 | `private double healthcareBill, healthcareFees` |  |
| 2347 | `private double educationBill, educationFees` |  |
| 2360 | `private double safetyBill` | What the police and the prisons cost this month: payroll and upkeep, no fees - nobody pays to be policed or jailed. |
| 2370 | `private double researchPayroll, researchCosts` | What the city's research grants cost this month (R3; Game.settleResearchBill()): the pay of the posts they bought (inside the households' wage bill already, PopulationManager.getTotalWage() counts the posts as jobs) a... |
| 2413 | `private double transitBill, transitFares` |  |
| 2421 | `private double transitUpkeep` | The part of the transit bill that is upkeep (HL1): the infrastructure's and the ports', bought of Business Services; the rest is the crews' wages. |
| 2442 | `private double subsidiesPaid` | What the city paid this month to hold protected sectors at break-even. |
| 2448 | `private double seniors` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 3096 | **type** `public class EconomyManager` | The private economy: every sector, every market, the credit desk, the tax policy and the national accounts, and the month they run in. |

### THE CITY'S PARTS (lines 31-61)

| line | len | member | says |
|---:|---:|---|---|
| 43 | 6 | `public EconomyManager(BuildingManager buildingManager)` |  |
| 50 | 1 | `public Sectors getSectors()` |  |
| 51 | 1 | `public Markets getMarkets()` |  |
| 52 | 1 | `public GoodsMarket getMarket(Good g)` |  |
| 53 | 1 | `public BusinessDebtManager getBusinessDebtManager()` |  |
| 54 | 1 | `public TaxPolicy getTaxPolicy()` |  |
| 55 | 1 | `public SalesTaxLedger getSalesTaxLedger()` |  |
| 56 | 1 | `public NationalAccounts getNationalAccounts()` |  |
| 57 | 1 | `public BuildingManager getBuildingManager()` |  |
| 60 | 1 | `public Sector sector(String key)` | A sector by its saved name, or null. |

### WHAT THE CITY TELLS THE ECONOMY EACH MONTH (lines 62-165)

| line | len | member | says |
|---:|---:|---|---|
| 82 | 1 | `public void setTotalJobs(long jobs)` |  |
| 83 | 1 | `public void setPopulation(long pop)` |  |
| 84 | 1 | `public void setHouseholds(long houseCap)` |  |
| 85 | 1 | `public void setCash(int money)` |  |
| 86 | 1 | `public void setTotalWage(double wage)` |  |
| 97 | 5 | `public void setCityCrude(double tonnes, double imports, double exports)` |  |
| 106 | 3 | `public void setUtilityImports(double imports)` |  |
| 109 | 3 | `public void setWageDetail(double[] staffedPerType)` |  |
| 112 | 1 | `public double[] getStaffedWagePerType()` |  |
| 115 | 1 | **type** `record TaxPayroll(double total, double[] staffed)` | The payroll bases are kept separately because overtime is summed differently in the total. |
| 117 | 3 | `TaxPayroll taxPayrollForSave()` |  |
| 121 | 5 | `void restoreTaxPayroll(TaxPayroll saved)` |  |
| 126 | 1 | `public long getPopulation()` |  |
| 128 | 5 | `public void updateJobFillRate(double[] fill)` |  |
| 140 | 9 | `public void updateWages(double[] wagePerType, long[] bankPosts)` | The wage schedule, handed to every sector with its own posts. |
| 151 | 1 | `public double[] getWageRates()` | A copy, so nothing downstream can quietly rewrite the schedule. |
| 158 | 7 | `public double getBankPayroll()` | What the bank's own staff cost this month. |

### utilities (lines 166-344)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 1 | `public double getPricePerWatt()` |  |
| 174 | 1 | `public double getIndustryPricePerWatt()` |  |
| 175 | 1 | `public double getWorksPricePerWatt()` |  |
| 177 | 1 | `public double getPricePerWaterUnit()` | The water's price a unit as the planners read it (and Recipes.pricesOf() with them): the year's mean, the season out (PW1-R); the sectors are billed at their own, the season in. |
| 180 | 3 | `public double getPowerPriceFor(BuildingsTemplate t)` | What a planner values a building's power draw at: the industry price for Heavy Industry and Mining, the commerce price for the rest. |
| 185 | 3 | `public void setPricePerWatt(double price)` | One price for all three (a fixture's): commerce, industry and the works' surplus. |
| 190 | 6 | `public void setPowerPrices(double commerce, double industry, double works)` | The utility's struck book (PW1): what commerce and light industry pay, what Heavy Industry and Mining pay, what a works' surplus is paid; each city money a kW a month. |
| 198 | 3 | `public void setPowerSeason(double season)` | The struck book's season (PW1-R), the month's load over the year's mean: each sector's bill is its draw x ratio x season x its price. |
| 203 | 3 | `public void setPricePerWaterUnit(double price)` | One water price for the bills and the planners (a fixture's, or a city with no season to tell them apart). |
| 208 | 4 | `public void setPricePerWaterUnit(double billed, double planned)` | The water's two prices (PW1-R, REV-PW1-R): each sector billed at the month's, the works' power served at the book's season; the planners at the year's mean, so a works' choice does not swing with the month. |
| 213 | 1 | `public void setEnergyRatio(double ratio)` |  |
| 214 | 1 | `public void setWaterRatio(double ratio)` |  |
| 216 | 1 | `public void setRoadRatio(double ratio)` | The road network's throughput, handed to everyone whose goods move on it. |
| 232 | 11 | `public void setRoadRatio(InfrastructureManager roads, BuildingManager buildings)` | ...and the same thing done properly, once the streams exist: each sector feels the congestion IT generates. |
| 244 | 1 | `public void setHealthRatio(double ratio)` | What is left of the workforce once this month's illness is taken off. |
| 247 | 1 | `public double getHealthRatio()` | What the sectors are currently running at, for the harnesses. |
| 252 | 1 | `public void setHouseholdsHomesKw(java.util.function.DoubleSupplier kw)` |  |
| 257 | 1 | `public void setHomesTariff(java.util.function.DoubleSupplier perKwh)` |  |
| 262 | 1 | `public void setHomesElectrifiedShare(java.util.function.DoubleSupplier share)` |  |
| 265 | 4 | `public double homesElectrifiedShare()` | The share of a home's power its tenant pays the utility, the homes the grid lights: 0 to 1, the nearest end outside it, 0 for not a number (HomePower.measure()'s rule). |
| 278 | 1 | `public void setTenantsWholeCost(boolean on)` | A check's or a probe's: see tenantsWholeCost. |
| 281 | 1 | `public boolean tenantsWholeCost()` | Whether a new home is held to its tenant's whole cost: true unless a check or a probe said otherwise. |
| 295 | 28 | `public void setElectricityConsumption()` | Every sector's draw, off its own buildings. |
| 325 | 5 | `public double getSectorPowerSold()` | The month's power the works sold the grid, as the sectors' statements booked it (0.7.112): what the city's utility pays them. |
| 332 | 5 | `public double getSectorElectricityCharges()` | The month's power bills, as the sectors' statements booked them. |
| 339 | 5 | `public double getSectorWaterCharges()` | The month's water bills, likewise. |

### the world (lines 345-363)

| line | len | member | says |
|---:|---:|---|---|
| 356 | 5 | `public void setExchangeRate(double rate)` |  |
| 362 | 1 | `public double getExchangeRate()` |  |

### THE D$ THE GOODS ARE STRUCK AT (AN1, 2026-10-22) (lines 364-426)

| line | len | member | says |
|---:|---:|---|---|
| 408 | 4 | `public void strikeExchangeRate(double rate, double worldLevel)` | The month's strike: the goods' D$ moves PASS_THROUGH of the way to `rate` in logs (at once on the first strike, or after a save that did not carry it), and every world price is struck at it times the world's own price... |
| 414 | 3 | `public static double passThrough(double struck, double rate, double speed)` | The rule alone: `struck` moved `speed` of the way to `rate`, in logs. |
| 419 | 1 | `public double getStruckRate()` | The D$ per US$ the goods were last struck at (0 before the first strike). |
| 422 | 1 | `public void setStruckRate(double rate)` | The load path's half: the D$ the goods were struck at when the city was saved (0 on a save without it: the next strike is at the D$). |
| 425 | 1 | `void setPassThroughForTest(double speed)` | For a harness's twin only: the speed its goods follow the D$ at (one is the rule before AN1). |

### the land (lines 427-501)

| line | len | member | says |
|---:|---:|---|---|
| 436 | 1 | `public void setLandPricePerSqFt(double price)` |  |
| 437 | 1 | `public double getLandPricePerSqFt()` |  |
| 444 | 4 | `public double landValueOf(Sector s)` | What a sector's land is worth at the city's current price - on its books; the roll reads assessedLandValueOf() since 0.7.107. |
| 466 | 4 | `public void setZoning(Zoning zoning, java.util.function.ToDoubleFunction<String> held)` |  |
| 472 | 9 | `public double assessedLandValueOf(Sector s)` | A sector's land as the roll values it, before the share the roll carries: its zone's used ground at the zone's price, the rest at the going price. |
| 483 | 12 | `public double groundPriceFor(BuildingsTemplate t)` | What a square foot of ground under one more of these costs its owner and is assessed at: its zone's price while the zone holds its plot, the going price past it - never below nothing. |
| 497 | 4 | `public double landValueOf(BuildingType category)` | What a city-owned category's land is worth (by the ground it stands on in a city with foothill or steep ground, ET3). |

### the land by class of ground (ET3, 2026-10-25) (lines 502-593)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 7 | `public void wireLandByRelief(java.util.function.Predicate<BuildingsTemplate> works, java.util.function.Predicate<BuildingsTempl...` | Wired once by Game: which templates are works (Game.standsAnywhere()) and which are runs (Game.isRun(), ET4), and what a square foot of one more of a template's plot costs where it would fall (LandManager.priceFor() o... |
| 536 | 5 | `public void setLandByRelief(boolean flatOnly, double foothillPrice, double steepPrice, LandManager.ReliefUse use)` | The land office's classes of ground as the books are to read them: whether the city owns only flat ground, what a square foot of foothill and of steep ground sells at (LandManager.getFoothillPricePerSqFt(), getSteepPr... |
| 543 | 4 | `public void setLandUse(boolean flatOnly, LandManager.ReliefUse use)` | ...the ground alone, the prices as they were pushed: Game reads it again as the month closes, when the month's orders have put up their buildings. |
| 549 | 1 | `public boolean valuesByRelief()` | Whether the books value land by class: the city owns foothill or steep ground and its use has been pushed. |
| 552 | 3 | `public double priceOfClass(int c)` | The price a square foot of one class of ground is valued at: 0 flat (getLandPricePerSqFt()), 1 foothill, 2 steep and very steep. |
| 557 | 13 | `private double[] landByRelief(double buildings, double works, double runs)` | The class areas {flat, foothill, slope} of `buildings` square feet of buildings' ground, `works` of works' and `runs` of runs' (ET4), pro rata to the city's use of each. |
| 572 | 7 | `public double[] landByReliefOf(Sector s)` | A sector's land, square feet, by the ground it stands on: {flat, foothill, slope} - its buildings' ground at the city's buildings' mix, its works' at the city's works', its runs' (ET4) at the city's runs' (above). |
| 581 | 7 | `public double[] landByReliefOf(BuildingType category)` | ...and a city-owned category's, the same way. |
| 590 | 3 | `private double valueOfAreas(double[] a)` | Areas {flat, foothill, slope} at the three class prices. |

### HOUSING - what the landlords need from the family model and the land office (lines 594-800)

| line | len | member | says |
|---:|---:|---|---|
| 603 | 1 | `public void setHouseholdCount(double count)` |  |
| 604 | 1 | `public void setMarginalHousingCost(double perCap)` |  |
| 605 | 1 | `public double getMarginalHousingCost()` |  |
| 606 | 1 | `public void setOccupiedHomes(double occupied)` |  |
| 607 | 6 | `public void setHousingSeekers(double studio, double family, double studioHeads, double familyHeads)` |  |
| 613 | 1 | `public double getStudioSeekers()` |  |
| 614 | 1 | `public double getFamilySeekers()` |  |
| 622 | 21 | `public void updateHousing()` | Hands the landlords and the shops what the month looks like: how many people there are, how many doors, who is chasing them and what a new home costs. |
| 677 | 5 | `public double housingBuildHurdle(BuildingsTemplate t)` | What one of these has to earn a month before it is worth putting up. |
| 688 | 3 | `public double housingTenantsBill(BuildingsTemplate t)` | What the tenants of one of these, every door let, pay the utility a month for its power: the carry's power part at the share of the homes the grid lights (the lamp-lit share's power is Real Estate's own, setElectricit... |
| 697 | 3 | `public double homesBillPerKw()` | What a door's tenant pays the utility a month for a kW of its home's draw, the year's mean month at the homes' tariff and the share the grid lights: housingTenantsBill() a kW, for the doors a forecast lets (HousingMar... |
| 709 | 3 | `public double housingCarry(BuildingsTemplate t)` | WHAT ONE OF THESE COSTS TO HOLD A MONTH, before any interest: its maintenance, RealEstate.MAINTENANCE_PER_YEAR on the structure, and its property tax, the property rate on the structure and its plot. |
| 719 | 3 | **type** `public record CarryParts(double repairs, double tax, double payroll, double power, double water)` | housingCarry()'s five parts (HO1), so that what an owner reimburses Real Estate at cost - the repairs, the staff, the power and the water - and what it pays the treasury itself, the property tax, can be told apart. |
| 720 | 1 | `public double total()` _(in EconomyManager.CarryParts)_ |  |
| 724 | 24 | `public CarryParts housingCarryParts(BuildingsTemplate t)` | housingCarry()'s parts for one template: all nothing for a null one, a bare economy, or a template with no value. |
| 757 | 4 | `public double housingStructureValue(BuildingsTemplate t)` | A landlord's home's structure at its market value (RES3c, the orchestrator's call on REV-RES3z's block, 2026-11-25): its cash cost with every material at the market's price, the base housingCarry() strikes the repairs... |
| 763 | 4 | `public double housingLandValue(BuildingsTemplate t)` | ...and its plot at its zone's price while the landlords' zone holds it (0.7.107, groundPriceFor()). |
| 769 | 31 | `public void repriceHousingCosts()` | The cheapest way to house one more person, land included, per segment. |

### CASH BY NAME - the seam almost everything routes through (lines 801-814)

| line | len | member | says |
|---:|---:|---|---|
| 805 | 4 | `public double getSectorCash(String key)` |  |
| 810 | 4 | `public void setSectorCash(String key, double cash)` |  |

### THE MONTH, AT THE TOP (lines 815-919)

| line | len | member | says |
|---:|---:|---|---|
| 828 | 3 | `public void updateBusinessCredit(double primeRate)` | Prices this month's business credit and hands every sector its interest bill BEFORE the statements run, so the figures they bank are net of it. |
| 837 | 32 | `public void updateBusinessCredit(double primeRate, double insuredMortgageRate)` | ...and the insured mortgage's rate beside prime (0.7.11, Bank.insuredMortgageRate()): what a landlord's new mortgage is written at and a term that ends renews at. |
| 878 | 10 | `public void refreshCreditAssets()` | Tells the credit manager what each sector is worth right now - its own sheet plus what it holds abroad, which a lender that ignored would call a rich sector broke. |
| 890 | 29 | `public void pushBalanceSheetInputs()` | Book values and outstanding debt, refreshed onto each set of books. |

### the statements' splits (0.7.74, R1 and R2) (lines 920-970)

| line | len | member | says |
|---:|---:|---|---|
| 942 | 1 | `public double[] getInterestByKind(String key)` | One sector's interest bill this month by kind (BusinessDebtManager.DEBT_KINDS), or null before one was handed. |
| 945 | 1 | `public double[][] getDebtByKind(String key)` | One sector's debt by kind as its sheet was last pushed - {owed, within a year, within five} and since 0.7.75 its rate and when the last of it falls due (BusinessDebtManager.OWED to RUNS_TO) - or null before one was. |
| 963 | 1 | `public double[][] getDebtMovedAtSheet(String key)` | What had moved one sector's debt so far when its sheet was last pushed (R7): {borrowed, repaid, written off} by kind, or null before one was. |
| 966 | 1 | `public double[] getValuedAt(String key)` | ...and its land and buildings as the sheet priced them (R6): {land, sq ft; its price a sq ft; the materials in its buildings, units; their price a unit}, or null. |
| 969 | 1 | `public double[] getValuedByClass(String key)` | ...and, where the city has foothill or steep ground (ET3), the same land by class as the sheet valued it: {flat, foothill, slope square feet; flat, foothill, slope price a square foot}, or null. |

### property tax (lines 971-1022)

| line | len | member | says |
|---:|---:|---|---|
| 986 | 6 | `public double getAssessedValue(Sector s)` | Land at today's price plus FINISHED buildings at replacement cost. |
| 994 | 3 | `public double getAssessedValue(BuildingType category)` | The same for a city-owned category, which the city does not tax but a screen may want to show. |
| 999 | 3 | `public double getPropertyTaxFor(Sector s)` | One month's property tax on a sector, at its own rate. |
| 1008 | 10 | `public void chargePropertyTax()` | Hands each sector its property tax bill for the month. |
| 1019 | 1 | `public double getTotalPropertyTax()` |  |
| 1020 | 1 | `public void setTotalPropertyTax(double value)` |  |
| 1021 | 1 | `public double getPropertyTaxCharged(String key)` |  |

### THE HOMES REAL ESTATE NO LONGER OWNS (HO1) (lines 1023-1120)

| line | len | member | says |
|---:|---:|---|---|
| 1047 | 3 | `public void setHomesHeldElsewhere(java.util.function.ToDoubleFunction<BuildingsTemplate> share)` | Wires the share of each residential template's finished homes that Real Estate no longer owns, 0 to 1 of their whole capital (null: none). |
| 1052 | 3 | `public boolean mayRetireForMoney(BuildingsTemplate t)` | Whether a building of this template may be retired for money: never a home, held with its carrying bills (HO1; the one test Game.retire() and Real Estate's rules ask). |
| 1057 | 1 | **type** `private record Held(double book, double materials, double sqFt)` | What Real Estate no longer owns, summed over its residential templates: their book value (finished, at today's materials), the materials in it and its ground. |
| 1060 | 16 | `private Held heldOf(Sector s)` | The share x finished homes of every residential template Real Estate has sold, or null when it has sold none (or this is not Real Estate). |
| 1078 | 6 | `private double heldLandValue(Sector s, double heldSqFt, boolean asTheRollValuesIt)` | What that ground is worth of the sector's land: at the books' price, or as the roll values it (assessedLandValueOf(), before the share the roll carries) - pro rata over all of its ground. |
| 1086 | 4 | `private double heldRoll(Sector s, TaxPolicy p)` | What the roll loses of one sector under a policy: the homes' book value and their ground at the roll's value, on that policy's share of the land. |
| 1092 | 5 | `public double homesHeldElsewhereValue()` | The structure and land of the homes Real Estate has sold, as its books value them: what has left its balance sheet. |
| 1099 | 1 | `public double propertyTaxOnHomesHeldElsewhere()` | One month's property tax on those homes at Real Estate's own rate: what it no longer pays, and the owners will pay the treasury themselves. |
| 1102 | 1 | `public double assessedHomesHeldElsewhere()` | What their owners are assessed on for it: the roll that is not Real Estate's. |
| 1105 | 4 | `public double propertyTaxOnHomesHeldElsewhere(TaxPolicy p)` | ...and under a policy: the owners' line of the preview (PolicyPreview.taxTake()), as propertyTaxUnder() is each sector's. |
| 1115 | 5 | `public double prepayMortgagesFromCash(String sector, double amount)` | Pays principal off a sector's mortgages from its own till (HO1): what BusinessDebtManager.prepayMortgages() pays, taken out of the sector's cash as a scheduled principal is, and handed to the bank at the month's settl... |

### maintenance (lines 1121-1240)

| line | len | member | says |
|---:|---:|---|---|
| 1185 | 3 | `public void setStreetUtilisation(java.util.function.DoubleSupplier utilisation)` | Where the streets' utilisation the road repairs are charged at is read from (FR7 2.2): Game's InfrastructureManager, live. |
| 1190 | 4 | `private double streetUtilisation()` | The streets' utilisation as the repairs read it: 0 when it is not a number. |
| 1196 | 7 | `private double repaired(java.util.function.ToDoubleFunction<java.util.function.ToDoubleFunction<BuildingsTemplate>> total, java...` | A month's repairs of `cost` over the buildings `total` sums: the house rate on those without a share of their own, and each with one at its own over twelve. |
| 1205 | 6 | `public double maintenanceBillFor(Sector s, double materialPrice)` | The month's repair bill for one sector, in money - materials priced in, and the builders' sales tax. |
| 1213 | 8 | `public double maintenanceBillFor(BuildingType category, double materialPrice)` | The same for a city-owned category - since 0.7.103 each road kind at its own share. |
| 1223 | 3 | `public double getRoadUpkeep()` | The month's repair bill for the city's roads and transit lines (BuildingType.INFRASTRUCTURE) at today's material price: the roads' upkeep, the first line of Infrastructure's books (UX9). |
| 1228 | 3 | `public double getPortUpkeep()` | ...and for the city's sea terminals (BuildingType.PORTS): the ports' upkeep, which their dues (getPortDues()) come back against (UX9). |
| 1237 | 3 | `public double getInfrastructureNet()` | What the city's roads, transit and ports leave it in a month (UX9): the fares and the port dues, less the roads' upkeep, the transit bill and the ports' upkeep. |

### the builders' sales tax (lines 1241-1322)

| line | len | member | says |
|---:|---:|---|---|
| 1244 | 3 | `public double buildersSalesRate()` | What the builders charge their sales tax at. |
| 1254 | 3 | `public double withBuildersTax(double beforeTax)` | A price before the builders' sales tax, with it passed on (0.7.19): the builders remit their rate on what they bill, so what they bill for a price p that is theirs to keep is p / (1 - rate). |
| 1262 | 3 | `public double managementBill(double payroll)` | What Real Estate bills owners for its own people's work on their homes (HO1): a taxable service at cost, so the bill is the pay with the sector's sales tax passed on, as withBuildersTax() passes the builders', and wha... |
| 1283 | 5 | `public boolean claimsTaxOnBuildings(String owner, BuildingsTemplate t)` | WHETHER AN OWNER CLAIMS THE TAX ON ITS BUILDINGS BACK (0.7.19). |
| 1290 | 4 | `private static boolean makesTaxableSupplies(Sector s)` | A sector with a good the sales tax touches. |
| 1303 | 7 | `public double ownersBuildCost(BuildingsTemplate t, String owner, double beforeTax)` | What a building's price before the builders' tax costs this owner in the end: the price, and whatever of the tax on it the owner does not get back - none of it for a business that claims it, none for a landlord's purp... |
| 1319 | 3 | `public double ownersRepairCost(BuildingsTemplate t, String owner, double beforeTax)` | ...and a REPAIR bill's (0.7.19, revised): the bill itself when the owner claims the tax on it back as an input, the bill with the tax when it cannot. |

### THE REBATES ON A NEW HOME, AND THE CITY'S (0.7.19, revised) (lines 1323-1538)

| line | len | member | says |
|---:|---:|---|---|
| 1394 | 1 | `public void setFoundingToToday(java.util.function.DoubleSupplier s)` |  |
| 1397 | 3 | `public boolean isLandlordsHome(String owner, BuildingsTemplate t)` | Whether this building is one of the landlords' homes. |
| 1402 | 3 | `public static boolean isPurposeBuiltRental(BuildingsTemplate t)` | Whether a home of this template is purpose-built rental housing. |
| 1412 | 13 | `public double rentalPropertyRebate(BuildingsTemplate t, double taxPerBuilding)` | The new residential rental property rebate on one building of this template, on this much tax paid on it, in today's money: A x ($450,000 - B) / $100,000 a unit (THE REBATES ON A NEW HOME). |
| 1437 | 7 | `public double taxRecoveredShare(String owner, BuildingsTemplate t, double taxPerBuilding)` | The share of the builders' tax on a new building that its owner gets back (0.7.19, revised): all of it for a business that claims it as a credit (claimsTaxOnBuildings()) and for a landlord's purpose-built rental; the ... |
| 1446 | 4 | `public double maintenanceMaterialsTotal()` | The material UNITS the whole city's repairs consume this month - each road kind at its own share (0.7.103). |
| 1452 | 4 | `public double maintenancePointsTotal()` | The builders' time the whole city's repairs consume this month - each road kind at its own share (0.7.103). |
| 1466 | 31 | `public void chargeMaintenance(double materialPrice)` | Hands every owner its repair bill for the month. |
| 1499 | 1 | `public double getMaintenanceBillTotal()` | Every owner's repair bill added up - what the builders are owed. |
| 1501 | 1 | `public double getCityMaintenanceBill()` | The share of it the treasury pays, because the city owns those buildings. |
| 1503 | 1 | `public double getBankMaintenanceBill()` | The share the bank pays, for its branches. |
| 1519 | 5 | `public double bankOperatingCost(long branches)` | ...AND WHAT THESE BRANCHES COST TO RUN (0.7.19): the template's upkeep, a branch's rent, systems and supplies, which was charged to nobody until then. |
| 1526 | 6 | `public double bankOperatingCostPerLaterBranch()` | ...what one branch past the charter carries of it: the template's upkeep. |
| 1533 | 1 | `public double getMaintenanceMaterialsTotal()` | Material UNITS, not money - the yard has to find these. |
| 1535 | 1 | `public double getMaintenancePointsTotal()` | Builders' time, which comes straight off what the city can put up. |
| 1537 | 1 | `public double getMaintenanceCharge(String key)` | One sector's bill, for the screens. |

### the strike (lines 1539-1700)

| line | len | member | says |
|---:|---:|---|---|
| 1547 | 8 | `public void strikeSectors()` | Strikes every sector's statement, settles the VAT from the same figures, and banks the month. |
| 1569 | 16 | `void settleSupplierCredit()` | THE SUPPLIERS' CREDIT, SETTLED AT THE STRIKE (0.7.44; SupplierCredit). |
| 1595 | 56 | `public double settleSalesTax()` | The month's sales tax, STRUCK FROM THE TRADES. |
| 1653 | 3 | `private double exemptSales(Sector s)` | The exempt part of a sector's local sales: what it sold of goods the tax never touches. |
| 1658 | 9 | `private static double exemptOf(Sector s, double localSales)` | ...of these local sales: all of them for a sector making only exempt goods, none otherwise. |
| 1677 | 18 | `private double salesTaxSoFar(Sector s, Sector.Ledger p)` | The sales tax a sector's month owes SO FAR, off its ledger as it stands (0.7.12 round 6): settleSalesTax()'s arithmetic for one sector - its taxable sales at its own rate, less the credit on what it bought at each sup... |
| 1697 | 1 | `public String getDeepestRefundSector()` | Whoever the city owes this month, or null. |
| 1698 | 1 | `public double getSectorSalesTax(String key)` |  |
| 1699 | 1 | `public double getSectorSalesTax(Sector s)` |  |

### INSOLVENCY, at the bottom of the investment step (lines 1701-1836)

| line | len | member | says |
|---:|---:|---|---|
| 1723 | 36 | `public double settleInsolvency()` | End of the month: work out who is beyond saving and write their debt down to what their assets support - since 0.7.8 each sector's slice of defaulted firms, since 0.7.12 round 4 the part that could not pay its month w... |
| 1760 | 1 | `public double getOverdraftForgiven()` |  |
| 1761 | 1 | `public double getOverdraftForgivenThisMonth(String key)` |  |
| 1762 | 1 | `public double getOverdraftForgivenTotal(String key)` |  |
| 1778 | 38 | `public void settleBusinessCredit(int month)` | Repay what matured - and since 0.7.11 the principal a mortgage's payment took - then borrow if that left the sector short. |
| 1824 | 12 | `double monthObligations(Sector s, double matured)` | What the month asked a sector to pay (round 4): the costs on this month's statement - the goods it paid for this month, its payroll, utilities and repairs - its interest and its taxes, and the principal that fell due,... |

### WHAT THE BANK PAID THE SECTORS FOR THE MONEY IN THEIR TILLS (lines 1837-1853)

| line | len | member | says |
|---:|---:|---|---|
| 1843 | 1 | `public void clearDepositInterest()` |  |
| 1845 | 4 | `public void recordDepositInterest(String sector, double amount)` |  |
| 1850 | 3 | `public double getDepositInterestPaid(String sector)` |  |

### THE OWNERS AND THE MONEY ABROAD (lines 1854-2019)

| line | len | member | says |
|---:|---:|---|---|
| 1859 | 1 | `public void setOutwardInvestment(OutwardInvestment outward)` |  |
| 1860 | 1 | `public OutwardInvestment getOutwardInvestment()` |  |
| 1904 | 14 | `public double purchaseBudget(Sector s, double dividend, int month)` | WHAT A SECTOR CAN PAY FOR AS THE MARKETS CLEAR (0.7.12 round 6) - see Sector, BUY ONLY WHAT IT CAN PAY FOR. |
| 1920 | 5 | `public double readPurchaseBudget(Sector s, double dividend, int month)` | purchaseBudget() as a reading (PL1): the same figure, and no supplier's credit opened, so a budget that is not the clearing's leaves the clearing's credit as it stands. |
| 1927 | 34 | `private double[] ownBudget(Sector s, double dividend, int month)` | {what its till and its lender cover, to no less than nothing or infinite; the till the settle will find}: purchaseBudget() before its suppliers' credit, read and nothing moved. |
| 1963 | 3 | `private static double supplierCreditLimit(Sector s)` | What a buyer's suppliers will wait for this clearing: the grocers' (Retail.supplierCreditLimit()); nothing for anybody else. |
| 1968 | 3 | `public double getForeignAssets(String sector)` | What one sector holds abroad, in the city's money at the rate it was last valued at. |
| 1974 | 1 | `public void setBondMarket(BondMarket market)` |  |
| 1975 | 1 | `public BondMarket getBondMarket()` |  |
| 1982 | 4 | `public double getBondAssets(String sector)` | What one sector holds of the other sectors' bonds, at face - an asset beside its cash and what it holds abroad (0.7.12) - and, since CD2 (slice 4), of the city's own paper, at face: the books carry both as bonds it ho... |
| 1988 | 1 | `public void setEquity(Equity equity)` |  |
| 1989 | 1 | `public Equity getEquity()` |  |
| 1995 | 1 | `public void clearEquityFlows()` |  |
| 1999 | 4 | `public void recordStolen(String sector, double amount)` |  |
| 2003 | 1 | `public double getStolen(String sector)` |  |
| 2004 | 4 | `public void recordSharesBoughtBack(String sector, double amount)` |  |
| 2008 | 1 | `public double getSharesBoughtBack(String sector)` |  |
| 2009 | 4 | `public void recordEquityRaised(String sector, double amount)` |  |
| 2013 | 4 | `public void recordDividendPaid(String sector, double amount)` |  |
| 2017 | 1 | `public double getEquityRaised(String sector)` |  |
| 2018 | 1 | `public double getDividendsPaid(String sector)` |  |

### THE MONTH, IN THE MIDDLE AND AT THE BOTTOM (lines 2020-2045)

| line | len | member | says |
|---:|---:|---|---|
| 2025 | 3 | `public void updateEcon()` | The economy's inputs for the month, set from the simulation. |
| 2035 | 5 | `public void finalEconUpdate(Game game)` | The bottom of the month: every market clears, every maker produces. |
| 2042 | 3 | `public void refreshEconPrices()` | What the load path needs of the bottom of the month, and nothing else: the draw the expense lines need. |

### THE CITY'S BOOKS (lines 2046-2169)

| line | len | member | says |
|---:|---:|---|---|
| 2064 | 1 | `public void setBankTax(double amount)` |  |
| 2065 | 1 | `public double getBankTax()` |  |
| 2068 | 1 | `public double getProfitTax(Sector s)` | The profit tax one sector paid this month, as its statement carries it. |
| 2071 | 5 | `public double getBusinessTax()` | Every sector's profit tax but the food industry's, plus the bank's - the "business tax" line. |
| 2078 | 1 | `public double getIndustrialTax()` | The food industry's, on its own line, as the screens have always shown it. |
| 2079 | 1 | `public double getHeavyIndustryTax()` |  |
| 2080 | 1 | `public double getConstructionTax()` |  |
| 2081 | 1 | `public double getSalesTax()` |  |
| 2082 | 1 | `public double getWageTax()` |  |
| 2083 | 1 | `public double getUtilityIncome()` |  |
| 2086 | 3 | `public double wageTaxOnPayroll(double[] payrollPerType)` | The banded wage tax on one sector's payroll, asked of the policy rather than multiplied out in the UI. |
| 2090 | 1 | `public double getTaxIncome()` |  |
| 2101 | 1 | `public double getTaxIncomeNow()` | The same take at today's rates, WRITING NOTHING (0.7.31, the Government spec's B8): what Game.getIncome() - the header's EARNED - reads every time the header draws. |
| 2104 | 37 | `private double taxTake(boolean strike)` | The tax take, summed; struck into the month's fields only when `strike`. |
| 2149 | 4 | `public double getFuelDuty()` | THE FUEL DUTY (0.7.103, batch P4; Jerus's A7): what the drivers paid the treasury a litre on their petrol this month, struck at the pump (sectors.Retail.sellFuel(), at 6d) and read from the forecourts' month - saved a... |
| 2164 | 5 | `public double getPortDues()` | THE PORT DUES (FR3, docs/queue/FR3.md 1 and 3; D9): what Freight's Ports division paid the city this month on the tonnes that crossed its berths (sectors.PortDivision.getDuesPaid()), struck in Freight.haul() before th... |

### WHAT THE POLICY TAB ASKS (0.7.36) (lines 2170-2236)

| line | len | member | says |
|---:|---:|---|---|
| 2184 | 3 | `public double profitTaxUnder(Sector s, TaxPolicy p)` | One sector's profit tax under a policy (M2): its last struck pre-tax income at that policy's rate, nothing on a loss - Sector.strike()'s rule. |
| 2197 | 6 | `public double salesTaxUnder(Sector s, TaxPolicy p)` | One sector's sales tax under a policy (M2): its net remittance scaled by the ratio of the two rates, or its taxable sales at the rate when it was charged nothing. |
| 2205 | 5 | `public double propertyTaxUnder(Sector s, TaxPolicy p)` | One sector's property tax under a policy (M2): its land at today's price on that policy's roll share - its zone's ground at the zone's since 0.7.107 - and its finished buildings, at that policy's monthly rate - getPro... |
| 2212 | 3 | `public double wageTaxUnder(WageBand band, TaxPolicy p)` | One wage band's wage tax under a policy (M2): every job type in it, staffed, at that policy's rate for the band - TaxPolicy.wageTaxPerTier()'s rule. |
| 2217 | 7 | `public double payrollIn(WageBand band)` | The staffed payroll one wage band carries this month: what its wage tax is struck on. |
| 2226 | 1 | `public double getWageBill()` | The wage bill the pension contribution and both premiums are struck on (M3): the month's total wage, as getTaxIncome() reads it. |
| 2229 | 1 | `public double premiumAt(double rate)` | A premium at this rate off that bill (M3): the EI and health premiums' own rule. |
| 2232 | 1 | `public double contributionsAt(double rate)` | Pension contributions at this rate off that bill (M3): SocialSecurity's own rule. |
| 2235 | 1 | `public double pensionsPaidUnder(TaxPolicy p)` | What the pensions would come to under a policy (M4): today's seniors at its pension. |

### EI and the student grant (2026-09-11) (lines 2237-2335)

| line | len | member | says |
|---:|---:|---|---|
| 2247 | 1 | `public double getHealthPremiums()` | What the health premium raised this month, employee side, off the whole wage bill. |
| 2268 | 4 | `public void setCentralBankLines(double remittance, double interest)` |  |
| 2273 | 1 | `public double getCentralBankRemittance()` |  |
| 2274 | 1 | `public double getCentralBankInterest()` |  |
| 2279 | 1 | `public void setFundTransfer(double transfer)` |  |
| 2280 | 1 | `public double getFundTransfer()` |  |
| 2285 | 1 | `public void setFoodAssistance(double paid)` |  |
| 2286 | 1 | `public double getFoodAssistance()` |  |
| 2299 | 1 | `public void setCityRepairsPaid(double paid)` |  |
| 2300 | 1 | `public void setArrearsPaidDown(double paid)` |  |
| 2301 | 4 | `public void setReserveCrude(double bought, double sold)` |  |
| 2305 | 1 | `public double getCityRepairsPaid()` |  |
| 2306 | 1 | `public double getArrearsPaidDown()` |  |
| 2312 | 1 | `public void setPublicIpCharges(double charges)` | Sets the month's public works' licence (R2c-P); a figure that is not finite or is below 0 is 0. |
| 2313 | 1 | `public double getPublicIpCharges()` |  |
| 2316 | 1 | `public void setStudentLoanInterest(double interest)` | Sets the month's student-loan interest, the treasury's. |
| 2319 | 1 | `public double getStudentLoanInterest()` | What the graduates paid in interest on their student loans this month. |
| 2322 | 4 | `public void setOutsidePayments(double eiBenefits, double studentGrants)` | The month's EI bill and grant bill as the treasury paid them: set by Game where it pays them, at the top of the month (payEiBenefits() since 0.7.3, payStudentGrants() since 0.7.1), and on the load path. |
| 2327 | 1 | `public double getEiPremiums()` |  |
| 2328 | 1 | `public double getEiBenefits()` |  |
| 2329 | 1 | `public double getStudentGrants()` |  |
| 2332 | 3 | `public double getEiCoverage()` | What the premiums cover of the EI bill. |

### the services (lines 2336-2378)

| line | len | member | says |
|---:|---:|---|---|
| 2339 | 4 | `public void setHealthcare(double grossCost, double fees)` |  |
| 2343 | 1 | `public double getHealthcareBill()` |  |
| 2344 | 1 | `public double getHealthcareFees()` |  |
| 2345 | 1 | `public double getHealthcareNet()` |  |
| 2348 | 4 | `public void setEducation(double grossCost, double fees)` |  |
| 2352 | 1 | `public double getEducationBill()` |  |
| 2353 | 1 | `public double getEducationFees()` |  |
| 2354 | 1 | `public double getEducationNet()` |  |
| 2361 | 1 | `public void setSafety(double grossCost)` |  |
| 2362 | 1 | `public double getSafetyBill()` |  |
| 2371 | 4 | `public void setResearch(double payroll, double costs)` |  |
| 2375 | 1 | `public double getResearchPayroll()` |  |
| 2376 | 1 | `public double getResearchCosts()` |  |
| 2377 | 1 | `public double getResearchBill()` |  |

### THE TRANSIT BOOKS (2026-09-16) (lines 2379-2445)

| line | len | member | says |
|---:|---:|---|---|
| 2414 | 4 | `public void setTransit(double grossCost, double fares)` |  |
| 2418 | 1 | `public double getTransitBill()` |  |
| 2424 | 3 | `public void setTransitUpkeep(double upkeep)` | Sets the month's transit upkeep, clamped to [0, the bill] (HL1). |
| 2429 | 1 | `public double getTransitUpkeep()` | The transit bill's upkeep (HL1), never more than the bill. |
| 2432 | 1 | `public double getTransitWages()` | The transit bill's wages (HL1): what is left of the bill once the upkeep is taken out. |
| 2433 | 1 | `public double getTransitFares()` |  |
| 2436 | 1 | `public double getTransitNet()` | Negative when the fare more than covers the wages, which a player can arrange. |
| 2439 | 1 | `public double transitNetAt(double fares)` | ...with another month of fares against this month's bill (0.7.38): the fare dial card's net, its fares InfrastructureManager.faresAt(). |
| 2443 | 1 | `public void setSubsidiesPaid(double v)` |  |
| 2444 | 1 | `public double getSubsidiesPaid()` |  |

### pensions (lines 2446-2488)

| line | len | member | says |
|---:|---:|---|---|
| 2449 | 1 | `public void setSeniors(double seniors)` |  |
| 2450 | 1 | `public double getSeniors()` |  |
| 2451 | 1 | `public double getContributions()` |  |
| 2452 | 1 | `public double getPensionsPaid()` |  |
| 2453 | 1 | `public double getPensionShortfall()` |  |
| 2454 | 5 | `public double getPensionCoverage()` |  |
| 2461 | 8 | `public double getExpenses()` | What the city pays out this month. |
| 2476 | 1 | `public double getForeignInterest()` | The month's coupons abroad, every money's, in D$ (CD9, CD7-E): in getExpenses(), so EARNED carries the interest the budget does - the foreign coupon is in the budget's interest and was not in EARNED, which left getEar... |
| 2477 | 1 | `public void setForeignInterest(double value)` |  |
| 2480 | 1 | `public double getInterestAccrued()` | The interest alone, which is the only part of getExpenses() that is CARRIED (CD9: the domestic coupon's, not the foreign one in getForeignInterest()). |
| 2481 | 1 | `public void setInterest(double value)` |  |
| 2482 | 1 | `public void updateInterestExpense(double interest)` |  |
| 2484 | 1 | `public double getTotalIncome()` |  |
| 2486 | 1 | `public void setUtilityIncome(double income)` |  |
| 2487 | 1 | `public void setDebt(double debt)` |  |

### THE NATIONAL ACCOUNTS (lines 2489-2903)

| line | len | member | says |
|---:|---:|---|---|
| 2504 | 186 | `public void updateNationalAccounts(double constructionWorkDone, double governmentServices, double interest, double capitalSpend...` | Measures the month's output and the government's books, from the statements the sectors have just struck. |
| 2698 | 7 | `static double heldPrice(GoodsMarket m)` | What one unit of a held good is counted at (0.7.58): what one costs to bring in this month (GoodsMarket.landedPrice()) - the local price while somebody in the city has it on offer, the import price while nobody does -... |
| 2714 | 6 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid, doub...` | The month's strike, with the debt's two lines (CD3): the discount the city's paper amortised (DebtManager.getAmortisedBooked()), which is the non-cash part of the budget's interest, and the gain on paper retired in th... |
| 2728 | 7 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid, doub...` | ...and the inflation uplift on linked bonds (CD5): the month's indexation booked (DebtManager.getUpliftBooked()), an expense that is not cash, and the part of it paid in cash in a linker's last month (getUpliftPaid()). |
| 2746 | 27 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid)` | Repopulates the government's revenue and expenditure block after a load, and nothing else - running the whole measure would be running a month of the economy with the calendar standing still. |
| 2783 | 4 | `private void setMortgageInsuranceLines()` | THE MORTGAGE INSURANCE'S TWO BUDGET LINES (0.7.11), off the lender's month: the premiums on the mortgages written, which the treasury took as each was written, and the claims - what the month's write-downs took off in... |
| 2788 | 1 | `public double getLastFoodVolume()` |  |
| 2800 | 32 | `public void restoreNationalAccounts(double[] a)` | A NEW SLOT RATHER THAN A CHANGED ONE, because slot 11 changed SCALE. |
| 2834 | 1 | `public void bookHomesPower(double billed)` | The homes' power the month's settlement billed, into the month's C (PW8, REV-PW8 P1-3; NationalAccounts.bookHomesPower()). |
| 2836 | 26 | `public double[] getNationalAccountsState()` |  |
| 2863 | 1 | `double[] governmentMonthToSave()` |  |
| 2865 | 9 | `void restoreGovernmentMonth(double[] m)` |  |
| 2875 | 1 | `public double getMonthGdp()` |  |
| 2888 | 1 | `public double getMonthGdpOverYear()` | A month of output over the last twelve (GDV2): NationalAccounts.getAnnualisedGdp() over twelve - the year the strip shows and the city's debt is set against, a younger city's scaled up to a year. |
| 2889 | 1 | `public double getYearGdp()` |  |
| 2890 | 1 | `public double getGDP()` |  |
| 2892 | 1 | `public double getTaxRate()` | The income rate - the three income taxes together, TaxPolicy.getIncomeTaxRate(): the profit rate once they have parted (0.7.4). |
| 2894 | 9 | `public void setPreviousGdp(HistorySave historySave, int currentMonth)` |  |

### CONVENIENCES - the prices the screens and the harnesses ask for by name (lines 2904-2920)

| line | len | member | says |
|---:|---:|---|---|
| 2909 | 1 | `public double getFoodLocalPrice()` | What one person-month of food costs the shops at today's market prices. |
| 2910 | 1 | `public double getIronLocalPrice()` |  |
| 2913 | 7 | `public long getFoodUnitsHeld()` | Every warehouse and shelf of food in the city, in KILOGRAMS across the thirteen. |

### SAVE AND RESTORE (lines 2921-2953)

| line | len | member | says |
|---:|---:|---|---|
| 2925 | 1 | `public List<SectorState> getSectorStates()` |  |
| 2926 | 1 | `public void restoreSectorStates(List<SectorState> s)` |  |
| 2929 | 13 | `public void restoreSectorBills(List<SectorState> saved)` | The month's bills back over the rebuild's re-derivation, and the total they add to. |
| 2942 | 1 | `public List<Markets.State> getMarketStates()` |  |
| 2943 | 1 | `public void restoreMarketStates(List<Markets.State> s)` |  |
| 2945 | 1 | `public SalesTaxLedger.State getSalesTaxState()` |  |
| 2948 | 5 | `public boolean restoreSalesTaxState(SalesTaxLedger.State state)` | The month's VAT back, AND the total that came out of it - one fact. |

### PRINTERS, RESET, THE REFORM (lines 2954-3124)

| line | len | member | says |
|---:|---:|---|---|
| 2958 | 3 | `public void printWageTaxInfo()` |  |
| 2963 | 36 | `public void printCityStats(double gdpPerPerson)` | The financial report the Reports setting prints each month; its GDP lines read what the screens show (GDV2, REV-GDV2 10): the month, the year (NationalAccounts.getAnnualisedGdp()) and per person over the year's people... |
| 3001 | 4 | `static String debtToGdpLine(double debt, double yearGdp)` | The report's debt-to-GDP line: a dash, not "NaN%", while there is no GDP to divide by (months 1 and 2). |
| 3006 | 18 | `public void resetEconomyManager()` |  |
| 3027 | 4 | `static { ... }` |  |
| 3039 | 80 | `public void redenominate(double scale)` | Every figure the economy manager holds, and every sector and market under it, in the new unit. |
| 3120 | 4 | `private static void scaleArray(double[] values, double scale)` |  |

