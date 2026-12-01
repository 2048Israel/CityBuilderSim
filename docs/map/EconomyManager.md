# EconomyManager.java - 2,958 lines · 296 methods · 10 constants · model

`ham/citybuildersim/EconomyManager.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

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

**Uses:** [Sector](Sector.md) (72), [BuildingsTemplate](BuildingsTemplate.md) (39), [Good](Good.md) (16), [Currency](Currency.md) (16), [BuildingType](BuildingType.md) (13), [TaxPolicy](TaxPolicy.md) (11), [NationalAccounts](NationalAccounts.md) (11), [Markets](Markets.md) (5), [SalesTaxLedger](SalesTaxLedger.md) (5), [JobType](JobType.md) (5), [BuildingManager](BuildingManager.md) (4), [BusinessDebtManager](BusinessDebtManager.md) (4), [Traffic](Traffic.md) (4), [Zoning](Zoning.md) (4), [HousingInventory](HousingInventory.md) (4), [SectorState](SectorState.md) (4), [Sectors](Sectors.md) (3), [LandManager](LandManager.md) (3), [RealEstate](RealEstate.md) (3), [PriceLevel](PriceLevel.md) (3), [Statement](Statement.md) (3), [OutwardInvestment](OutwardInvestment.md) (3), [Retail](Retail.md) (3), [BondMarket](BondMarket.md) (3), [Equity](Equity.md) (3), [WageBand](WageBand.md) (3), [GoodsMarket](GoodsMarket.md) (2), [FamilyModel](FamilyModel.md) (2), [SupplierCredit](SupplierCredit.md) (2), [GameLog](GameLog.md) (2)... and 10 more

**Used by (84):** [Agriculture](Agriculture.md), [AgricultureCheck](AgricultureCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BondCheck](BondCheck.md), [BondMarket](BondMarket.md), [BuildAdvice](BuildAdvice.md), [BuildCardCheck](BuildCardCheck.md), [BusinessInvestment](BusinessInvestment.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CityNeeds](CityNeeds.md), [CopperBufferCheck](CopperBufferCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EducationCheck](EducationCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroundInputCheck](GroundInputCheck.md), [HealthCheck](HealthCheck.md), [HistorySave](HistorySave.md), [HoldersCheck](HoldersCheck.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HousingCheck](HousingCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LabourCheck](LabourCheck.md), [LandClassCheck](LandClassCheck.md), [LongPlaytest](LongPlaytest.md), [Materials](Materials.md), [MaterialsCheck](MaterialsCheck.md), [MoneyAudit](MoneyAudit.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [Offending](Offending.md), [OilCheck](OilCheck.md), [OpeningPolicies](OpeningPolicies.md), [OrderDoorCheck](OrderDoorCheck.md), [OutsideCheck](OutsideCheck.md), [OutwardInvestment](OutwardInvestment.md), [Parking](Parking.md), [PassThroughCheck](PassThroughCheck.md), [PeopleScreen](PeopleScreen.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md), [PopulationCheck](PopulationCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PrizeCheck](PrizeCheck.md), [RailDepotCheck](RailDepotCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recipes](Recipes.md), [ResearchViewCheck](ResearchViewCheck.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SaveFileCheck](SaveFileCheck.md), [Sector](Sector.md), [SectorBooks](SectorBooks.md), [SectorStatementCheck](SectorStatementCheck.md), [SimulationEngine](SimulationEngine.md), [SummaryScreen](SummaryScreen.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TradeScreen](TradeScreen.md), [TreasuryCheck](TreasuryCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [WellCheck](WellCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningView](ZoningView.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 31 | THE CITY'S PARTS |
| 62 | WHAT THE CITY TELLS THE ECONOMY EACH MONTH |
| 153 | · utilities |
| 285 | · the world |
| 304 | THE D$ THE GOODS ARE STRUCK AT (AN1, 2026-10-22) |
| 367 | · the land |
| 442 | · the land by class of ground (ET3, 2026-10-25) |
| 534 | HOUSING - what the landlords need from the family model and the land office |
| 697 | CASH BY NAME - the seam almost everything routes through |
| 711 | THE MONTH, AT THE TOP |
| 816 | · the statements' splits (0.7.74, R1 and R2) |
| 867 | · property tax |
| 919 | · THE HOMES REAL ESTATE NO LONGER OWNS (HO1) |
| 1011 | · maintenance |
| 1112 | · the builders' sales tax |
| 1194 | THE REBATES ON A NEW HOME, AND THE CITY'S (0.7.19, revised) |
| 1410 | · the strike |
| 1571 | INSOLVENCY, at the bottom of the investment step |
| 1707 | WHAT THE BANK PAID THE SECTORS FOR THE MONEY IN THEIR TILLS |
| 1724 | THE OWNERS AND THE MONEY ABROAD |
| 1890 | THE MONTH, IN THE MIDDLE AND AT THE BOTTOM |
| 1916 | THE CITY'S BOOKS |
| 2040 | · WHAT THE POLICY TAB ASKS (0.7.36) |
| 2107 | · EI and the student grant (2026-09-11) |
| 2206 | · the services |
| 2249 | THE TRANSIT BOOKS (2026-09-16) |
| 2316 | · pensions |
| 2359 | THE NATIONAL ACCOUNTS |
| 2747 | CONVENIENCES - the prices the screens and the harnesses ask for by name |
| 2764 | SAVE AND RESTORE |
| 2797 | PRINTERS, RESET, THE REFORM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 334 | `EconomyManager.PASS_THROUGH` | `1 / 36.0` | How much of the gap, in logs, between the D$ the city's goods were last struck at and today's D$ they close in a month: a thirty-sixth, so half of a move in two years and 29% of it in the first - the dock's 64% in a y... |
| 1022 | `EconomyManager.CITY_MAINTAINED` | `{ BuildingType.ELECTRICITY, BuildingType.WATER, BuildingType.INFRASTRUCTURE, ...` | EVERY BUILDING IN THE CITY, BILLED FOR STANDING THERE. |
| 1036 | `EconomyManager.MAINTENANCE_RATE` | `ham.citybuildersim.sectors.RealEstate.MAINTENANCE_PER_YEAR / 12` |  |
| 1253 | `EconomyManager.PBRH_MIN_UNITS` | `4` | A building with this many dwellings or more is purpose-built rental housing (CRA: "at least 4 residential units each with a private kitchen, a private bathroom, and a private living area"). |
| 1255 | `EconomyManager.NRRP_SHARE` | `.36` | The new residential rental property rebate's share of the tax on a unit: 36% (Excise Tax Act section 256.2(3)(a); CRA RC4231). |
| 1257 | `EconomyManager.NRRP_CAP` | `6.3 * PriceLevel.FACTOR` | ...and its most a unit, in founding thousands: $6,300. |
| 1259 | `EconomyManager.NRRP_FULL_BELOW` | `350 * PriceLevel.FACTOR` | ...in full for a unit worth up to this, in founding thousands: $350,000. |
| 1261 | `EconomyManager.NRRP_NONE_FROM` | `450 * PriceLevel.FACTOR` | ...and none for a unit worth this or more: $450,000. |
| 1733 | `EconomyManager.BUDGET_NOISE` | `1e-12` | The share of its terms (what the settle leaves it, what it could raise) under which a purchase budget is arithmetic noise and reads nothing (est.: a double carries sixteen digits, and a budget is the sum of two figure... |
| 2866 | `EconomyManager.formatter` | `NumberFormat.getNumberInstance(Locale.CANADA)` |  |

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
| 155 | `private double pricePerWatt` |  |
| 157 | `private double pricePerWattIndustry, pricePerWattWorks` | The struck book's other two prices (PW1): Heavy Industry and Mining, and what a works' surplus is paid. |
| 158 | `private double pricePerWaterUnit` |  |
| 294 | `private double exchangeRate` | Every world price in the game is quoted by the world in ITS money and converted at this rate - times the world's own price level, which is how world inflation rides in. |
| 337 | `private double struckRate` | The D$ per US$ the goods were last struck at; 0 until the first strike, which strikes at the D$ itself. |
| 340 | `private double passThroughSpeed` | The speed the goods follow the D$ at: PASS_THROUGH, unless a harness's twin is told otherwise (not saved; a reload strikes at PASS_THROUGH). |
| 374 | `private double landPricePerSqFt` | What the city currently charges for a square foot, so assessed values track the price the player sets. |
| 403 | `private Zoning zoning` | The city's zones, and what each holds of the free ground (LandManager.heldBy()); Game wires both, a bare economy has none. |
| 404 | `private java.util.function.ToDoubleFunction<String> zoneHeld` |  |
| 455 | `private boolean landFlatOnly` |  |
| 456 | `private double foothillPricePerSqFt, steepPricePerSqFt` |  |
| 457 | `private LandManager.ReliefUse landUse` |  |
| 458 | `private java.util.function.Predicate<BuildingsTemplate> worksTest` |  |
| 459 | `private java.util.function.Predicate<BuildingsTemplate> runsTest` |  |
| 460 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> plotPrice` |  |
| 538 | `private double householdCount` |  |
| 539 | `private double marginalHousingCost` |  |
| 540 | `private double occupiedHomes` |  |
| 541 | `private double studioSeekers, familySeekers, studioSeekerHeads, familySeekerHeads` |  |
| 831 | `private final Map<String, double[]> interestByKind` |  |
| 832 | `private final Map<String, double[][]> debtByKind` |  |
| 835 | `private int creditMonth` | The month of the last credit settle, which the bonds' maturities are read against (settleBusinessCredit()). |
| 854 | `private final Map<String, double[][]> debtMovedAtSheet` | ...AND, SINCE 0.7.75, WHAT HAD MOVED IT AND WHAT THE SHEET WAS PRICED AT (the sector statements' R7 and R6), read at the same push: the running totals of its principal borrowed, repaid and written off by kind (Busines... |
| 855 | `private final Map<String, double[]> valuedAt` |  |
| 856 | `private final Map<String, double[]> valuedByClass` |  |
| 869 | `private double totalPropertyTax` |  |
| 870 | `private final Map<String, Double> propertyTaxBySector` |  |
| 935 | `private java.util.function.ToDoubleFunction<BuildingsTemplate> homesHeldElsewhere` |  |
| 1029 | `private double maintenanceBillTotal` |  |
| 1030 | `private double maintenanceMaterialsTotal` |  |
| 1031 | `private double maintenancePointsTotal` |  |
| 1032 | `private double cityMaintenanceBill` |  |
| 1033 | `private double bankMaintenanceBill` |  |
| 1034 | `private final Map<String, Double> maintenanceBySector` |  |
| 1072 | `private java.util.function.DoubleSupplier streetUtilisation` | GRAVEL'S REPAIRS RISE WITH ITS TRAFFIC (FR7 2.2, Jerus's star 5, 2026-10-18): a Gravel Road is charged at the share of BuildingsTemplate.gravelRepairsAt() at the streets' utilisation as it stands (InfrastructureManage... |
| 1264 | `private java.util.function.DoubleSupplier foundingToToday` | Today's money for a founding dollar: the month's price index over the unit. |
| 1575 | `private double overdraftForgivenThisMonth` |  |
| 1576 | `private final Map<String, Double> overdraftForgivenBySector` |  |
| 1577 | `private final Map<String, Double> overdraftForgivenThisMonthBySector` |  |
| 1711 | `private final Map<String, Double> depositInterestPaid` |  |
| 1728 | `private OutwardInvestment outward` |  |
| 1843 | `private BondMarket bondMarket` | The bond market (0.7.12), wired by Game: its maturities are paid at the credit settle, and the other sectors' bonds a company holds are among its assets. |
| 1857 | `private Equity equity` |  |
| 1861 | `private final Map<String, Double> equityRaised` |  |
| 1862 | `private final Map<String, Double> dividendsPaid` |  |
| 1863 | `private final Map<String, Double> sharesBoughtBack` |  |
| 1868 | `private final Map<String, Double> stolen` | Taken from each sector's till by thieves this month. |
| 1920 | `private double salesTax` |  |
| 1921 | `private double totalWageTax` |  |
| 1922 | `private double totalBankTax` |  |
| 1923 | `private double totalContributions` |  |
| 1924 | `private double interest` |  |
| 1928 | `private double foreignInterest` | CD9 (CD7-E, 2026-11-08): the month's coupons abroad, every money's, in D$: the foreign paper's interest, paid at once (Game.payForeignInterest through TreasuryLine.FOREIGN_INTEREST) and handed here where the budget's ... |
| 1929 | `private double utilityIncome` |  |
| 1930 | `private double debt` |  |
| 1931 | `private double GDP` |  |
| 1932 | `private double yearGDP` |  |
| 2109 | `private double totalEiPremiums` |  |
| 2110 | `private double eiBenefits` |  |
| 2111 | `private double studentGrants` |  |
| 2114 | `private double totalHealthPremiums` | The month's health premium off every wage, struck in getTaxIncome() beside the EI premium (2026-09-19). |
| 2127 | `private double studentLoanInterest` | The interest the graduates paid the treasury on their student loans this month (2026-09-21): a revenue line beside the premiums, set by Game off the household ledger the month it is struck. |
| 2136 | `private double centralBankRemittance, centralBankInterest` | THE CENTRAL BANK'S TWO BUDGET LINES (0.7.0), set by Game where the central bank settles with the treasury at the top of the month: the remittance in, the interest on the advances out. |
| 2147 | `private double fundTransfer` | THE TRANSFER FROM THE CITY'S FUND (0.7.14), set by Game where the treasury settles, for the central bank's lines' reason: Game moves the cash there. |
| 2153 | `private double foodAssistance` | FOOD ASSISTANCE (0.7.43), set by Game where the treasury pays it, after the month's sale - for the central bank's lines' reason: Game moves the cash there. |
| 2167 | `private double cityRepairsPaid, arrearsPaidDown, reserveCrudeBought, reserveCrudeSold` | THE FOUR LINES 0.7.102 TOOK INSIDE THE BUDGET'S TOTALS (A15), set by Game where the treasury pays or takes them, for the central bank's lines' reason: the repairs to the city's own buildings as paid (chargeBuildingMai... |
| 2179 | `private double publicIpCharges` | The licence the city's own patented works paid abroad at the last strike (R2c-P; Game.settlePublicLicences()), a budget line, an import and part of the services valued at cost. |
| 2208 | `private double healthcareBill, healthcareFees` |  |
| 2217 | `private double educationBill, educationFees` |  |
| 2230 | `private double safetyBill` | What the police and the prisons cost this month: payroll and upkeep, no fees - nobody pays to be policed or jailed. |
| 2240 | `private double researchPayroll, researchCosts` | What the city's research grants cost this month (R3; Game.settleResearchBill()): the pay of the posts they bought (inside the households' wage bill already, PopulationManager.getTotalWage() counts the posts as jobs) a... |
| 2283 | `private double transitBill, transitFares` |  |
| 2291 | `private double transitUpkeep` | The part of the transit bill that is upkeep (HL1): the infrastructure's and the ports', bought of Business Services; the rest is the crews' wages. |
| 2312 | `private double subsidiesPaid` | What the city paid this month to hold protected sectors at break-even. |
| 2318 | `private double seniors` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 2930 | **type** `public class EconomyManager` | The private economy: every sector, every market, the credit desk, the tax policy and the national accounts, and the month they run in. |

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

### WHAT THE CITY TELLS THE ECONOMY EACH MONTH (lines 62-152)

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
| 113 | 1 | `public long getPopulation()` |  |
| 115 | 5 | `public void updateJobFillRate(double[] fill)` |  |
| 127 | 9 | `public void updateWages(double[] wagePerType, long[] bankPosts)` | The wage schedule, handed to every sector with its own posts. |
| 138 | 1 | `public double[] getWageRates()` | A copy, so nothing downstream can quietly rewrite the schedule. |
| 145 | 7 | `public double getBankPayroll()` | What the bank's own staff cost this month. |

### utilities (lines 153-284)

| line | len | member | says |
|---:|---:|---|---|
| 160 | 1 | `public double getPricePerWatt()` |  |
| 161 | 1 | `public double getIndustryPricePerWatt()` |  |
| 162 | 1 | `public double getWorksPricePerWatt()` |  |
| 164 | 1 | `public double getPricePerWaterUnit()` | The water's price a unit as the planners read it (and Recipes.pricesOf() with them): the year's mean, the season out (PW1-R); the sectors are billed at their own, the season in. |
| 167 | 3 | `public double getPowerPriceFor(BuildingsTemplate t)` | What a planner values a building's power draw at: the industry price for Heavy Industry and Mining, the commerce price for the rest. |
| 172 | 3 | `public void setPricePerWatt(double price)` | One price for all three (a fixture's): commerce, industry and the works' surplus. |
| 177 | 6 | `public void setPowerPrices(double commerce, double industry, double works)` | The utility's struck book (PW1): what commerce and light industry pay, what Heavy Industry and Mining pay, what a works' surplus is paid; each city money a kW a month. |
| 185 | 3 | `public void setPowerSeason(double season)` | The struck book's season (PW1-R), the month's load over the year's mean: each sector's bill is its draw x ratio x season x its price. |
| 190 | 3 | `public void setPricePerWaterUnit(double price)` | One water price for the bills and the planners (a fixture's, or a city with no season to tell them apart). |
| 195 | 4 | `public void setPricePerWaterUnit(double billed, double planned)` | The water's two prices (PW1-R, REV-PW1-R): each sector billed at the month's, the works' power served at the book's season; the planners at the year's mean, so a works' choice does not swing with the month. |
| 200 | 1 | `public void setEnergyRatio(double ratio)` |  |
| 201 | 1 | `public void setWaterRatio(double ratio)` |  |
| 203 | 1 | `public void setRoadRatio(double ratio)` | The road network's throughput, handed to everyone whose goods move on it. |
| 219 | 11 | `public void setRoadRatio(InfrastructureManager roads, BuildingManager buildings)` | ...and the same thing done properly, once the streams exist: each sector feels the congestion IT generates. |
| 231 | 1 | `public void setHealthRatio(double ratio)` | What is left of the workforce once this month's illness is taken off. |
| 234 | 1 | `public double getHealthRatio()` | What the sectors are currently running at, for the harnesses. |
| 244 | 19 | `public void setElectricityConsumption()` | Every sector's draw, off its own buildings. |
| 265 | 5 | `public double getSectorPowerSold()` | The month's power the works sold the grid, as the sectors' statements booked it (0.7.112): what the city's utility pays them. |
| 272 | 5 | `public double getSectorElectricityCharges()` | The month's power bills, as the sectors' statements booked them. |
| 279 | 5 | `public double getSectorWaterCharges()` | The month's water bills, likewise. |

### the world (lines 285-303)

| line | len | member | says |
|---:|---:|---|---|
| 296 | 5 | `public void setExchangeRate(double rate)` |  |
| 302 | 1 | `public double getExchangeRate()` |  |

### THE D$ THE GOODS ARE STRUCK AT (AN1, 2026-10-22) (lines 304-366)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 4 | `public void strikeExchangeRate(double rate, double worldLevel)` | The month's strike: the goods' D$ moves PASS_THROUGH of the way to `rate` in logs (at once on the first strike, or after a save that did not carry it), and every world price is struck at it times the world's own price... |
| 354 | 3 | `public static double passThrough(double struck, double rate, double speed)` | The rule alone: `struck` moved `speed` of the way to `rate`, in logs. |
| 359 | 1 | `public double getStruckRate()` | The D$ per US$ the goods were last struck at (0 before the first strike). |
| 362 | 1 | `public void setStruckRate(double rate)` | The load path's half: the D$ the goods were struck at when the city was saved (0 on a save without it: the next strike is at the D$). |
| 365 | 1 | `void setPassThroughForTest(double speed)` | For a harness's twin only: the speed its goods follow the D$ at (one is the rule before AN1). |

### the land (lines 367-441)

| line | len | member | says |
|---:|---:|---|---|
| 376 | 1 | `public void setLandPricePerSqFt(double price)` |  |
| 377 | 1 | `public double getLandPricePerSqFt()` |  |
| 384 | 4 | `public double landValueOf(Sector s)` | What a sector's land is worth at the city's current price - on its books; the roll reads assessedLandValueOf() since 0.7.107. |
| 406 | 4 | `public void setZoning(Zoning zoning, java.util.function.ToDoubleFunction<String> held)` |  |
| 412 | 9 | `public double assessedLandValueOf(Sector s)` | A sector's land as the roll values it, before the share the roll carries: its zone's used ground at the zone's price, the rest at the going price. |
| 423 | 12 | `public double groundPriceFor(BuildingsTemplate t)` | What a square foot of ground under one more of these costs its owner and is assessed at: its zone's price while the zone holds its plot, the going price past it - never below nothing. |
| 437 | 4 | `public double landValueOf(BuildingType category)` | What a city-owned category's land is worth (by the ground it stands on in a city with foothill or steep ground, ET3). |

### the land by class of ground (ET3, 2026-10-25) (lines 442-533)

| line | len | member | says |
|---:|---:|---|---|
| 463 | 7 | `public void wireLandByRelief(java.util.function.Predicate<BuildingsTemplate> works, java.util.function.Predicate<BuildingsTempl...` | Wired once by Game: which templates are works (Game.standsAnywhere()) and which are runs (Game.isRun(), ET4), and what a square foot of one more of a template's plot costs where it would fall (LandManager.priceFor() o... |
| 476 | 5 | `public void setLandByRelief(boolean flatOnly, double foothillPrice, double steepPrice, LandManager.ReliefUse use)` | The land office's classes of ground as the books are to read them: whether the city owns only flat ground, what a square foot of foothill and of steep ground sells at (LandManager.getFoothillPricePerSqFt(), getSteepPr... |
| 483 | 4 | `public void setLandUse(boolean flatOnly, LandManager.ReliefUse use)` | ...the ground alone, the prices as they were pushed: Game reads it again as the month closes, when the month's orders have put up their buildings. |
| 489 | 1 | `public boolean valuesByRelief()` | Whether the books value land by class: the city owns foothill or steep ground and its use has been pushed. |
| 492 | 3 | `public double priceOfClass(int c)` | The price a square foot of one class of ground is valued at: 0 flat (getLandPricePerSqFt()), 1 foothill, 2 steep and very steep. |
| 497 | 13 | `private double[] landByRelief(double buildings, double works, double runs)` | The class areas {flat, foothill, slope} of `buildings` square feet of buildings' ground, `works` of works' and `runs` of runs' (ET4), pro rata to the city's use of each. |
| 512 | 7 | `public double[] landByReliefOf(Sector s)` | A sector's land, square feet, by the ground it stands on: {flat, foothill, slope} - its buildings' ground at the city's buildings' mix, its works' at the city's works', its runs' (ET4) at the city's runs' (above). |
| 521 | 7 | `public double[] landByReliefOf(BuildingType category)` | ...and a city-owned category's, the same way. |
| 530 | 3 | `private double valueOfAreas(double[] a)` | Areas {flat, foothill, slope} at the three class prices. |

### HOUSING - what the landlords need from the family model and the land office (lines 534-696)

| line | len | member | says |
|---:|---:|---|---|
| 543 | 1 | `public void setHouseholdCount(double count)` |  |
| 544 | 1 | `public void setMarginalHousingCost(double perCap)` |  |
| 545 | 1 | `public double getMarginalHousingCost()` |  |
| 546 | 1 | `public void setOccupiedHomes(double occupied)` |  |
| 547 | 6 | `public void setHousingSeekers(double studio, double family, double studioHeads, double familyHeads)` |  |
| 553 | 1 | `public double getStudioSeekers()` |  |
| 554 | 1 | `public double getFamilySeekers()` |  |
| 562 | 21 | `public void updateHousing()` | Hands the landlords and the shops what the month looks like: how many people there are, how many doors, who is chasing them and what a new home costs. |
| 596 | 3 | `public double housingBuildHurdle(BuildingsTemplate t)` | What one of these has to earn a month before it is worth putting up. |
| 608 | 3 | `public double housingCarry(BuildingsTemplate t)` | WHAT ONE OF THESE COSTS TO HOLD A MONTH, before any interest: its maintenance, RealEstate.MAINTENANCE_PER_YEAR on the structure, and its property tax, the property rate on the structure and its plot. |
| 617 | 3 | **type** `public record CarryParts(double repairs, double tax, double payroll, double power, double water)` | housingCarry()'s five parts (HO1), so that what an owner reimburses Real Estate at cost - the repairs, the staff, the power and the water - and what it pays the treasury itself, the property tax, can be told apart. |
| 618 | 1 | `public double total()` _(in EconomyManager.CarryParts)_ |  |
| 622 | 22 | `public CarryParts housingCarryParts(BuildingsTemplate t)` | housingCarry()'s parts for one template: all nothing for a null one, a bare economy, or a template with no value. |
| 653 | 4 | `public double housingStructureValue(BuildingsTemplate t)` | A landlord's home's structure at its market value (RES3c, the orchestrator's call on REV-RES3z's block, 2026-11-25): its cash cost with every material at the market's price, the base housingCarry() strikes the repairs... |
| 659 | 4 | `public double housingLandValue(BuildingsTemplate t)` | ...and its plot at its zone's price while the landlords' zone holds it (0.7.107, groundPriceFor()). |
| 665 | 31 | `public void repriceHousingCosts()` | The cheapest way to house one more person, land included, per segment. |

### CASH BY NAME - the seam almost everything routes through (lines 697-710)

| line | len | member | says |
|---:|---:|---|---|
| 701 | 4 | `public double getSectorCash(String key)` |  |
| 706 | 4 | `public void setSectorCash(String key, double cash)` |  |

### THE MONTH, AT THE TOP (lines 711-815)

| line | len | member | says |
|---:|---:|---|---|
| 724 | 3 | `public void updateBusinessCredit(double primeRate)` | Prices this month's business credit and hands every sector its interest bill BEFORE the statements run, so the figures they bank are net of it. |
| 733 | 32 | `public void updateBusinessCredit(double primeRate, double insuredMortgageRate)` | ...and the insured mortgage's rate beside prime (0.7.11, Bank.insuredMortgageRate()): what a landlord's new mortgage is written at and a term that ends renews at. |
| 774 | 10 | `public void refreshCreditAssets()` | Tells the credit manager what each sector is worth right now - its own sheet plus what it holds abroad, which a lender that ignored would call a rich sector broke. |
| 786 | 29 | `public void pushBalanceSheetInputs()` | Book values and outstanding debt, refreshed onto each set of books. |

### the statements' splits (0.7.74, R1 and R2) (lines 816-866)

| line | len | member | says |
|---:|---:|---|---|
| 838 | 1 | `public double[] getInterestByKind(String key)` | One sector's interest bill this month by kind (BusinessDebtManager.DEBT_KINDS), or null before one was handed. |
| 841 | 1 | `public double[][] getDebtByKind(String key)` | One sector's debt by kind as its sheet was last pushed - {owed, within a year, within five} and since 0.7.75 its rate and when the last of it falls due (BusinessDebtManager.OWED to RUNS_TO) - or null before one was. |
| 859 | 1 | `public double[][] getDebtMovedAtSheet(String key)` | What had moved one sector's debt so far when its sheet was last pushed (R7): {borrowed, repaid, written off} by kind, or null before one was. |
| 862 | 1 | `public double[] getValuedAt(String key)` | ...and its land and buildings as the sheet priced them (R6): {land, sq ft; its price a sq ft; the materials in its buildings, units; their price a unit}, or null. |
| 865 | 1 | `public double[] getValuedByClass(String key)` | ...and, where the city has foothill or steep ground (ET3), the same land by class as the sheet valued it: {flat, foothill, slope square feet; flat, foothill, slope price a square foot}, or null. |

### property tax (lines 867-918)

| line | len | member | says |
|---:|---:|---|---|
| 882 | 6 | `public double getAssessedValue(Sector s)` | Land at today's price plus FINISHED buildings at replacement cost. |
| 890 | 3 | `public double getAssessedValue(BuildingType category)` | The same for a city-owned category, which the city does not tax but a screen may want to show. |
| 895 | 3 | `public double getPropertyTaxFor(Sector s)` | One month's property tax on a sector, at its own rate. |
| 904 | 10 | `public void chargePropertyTax()` | Hands each sector its property tax bill for the month. |
| 915 | 1 | `public double getTotalPropertyTax()` |  |
| 916 | 1 | `public void setTotalPropertyTax(double value)` |  |
| 917 | 1 | `public double getPropertyTaxCharged(String key)` |  |

### THE HOMES REAL ESTATE NO LONGER OWNS (HO1) (lines 919-1010)

| line | len | member | says |
|---:|---:|---|---|
| 943 | 3 | `public void setHomesHeldElsewhere(java.util.function.ToDoubleFunction<BuildingsTemplate> share)` | Wires the share of each residential template's finished homes that Real Estate no longer owns, 0 to 1 of their whole capital (null: none). |
| 948 | 3 | `public boolean mayRetireForMoney(BuildingsTemplate t)` | Whether a building of this template may be retired for money: never a home, held with its carrying bills (HO1; the one test Game.retire() and Real Estate's rules ask). |
| 953 | 1 | **type** `private record Held(double book, double materials, double sqFt)` | What Real Estate no longer owns, summed over its residential templates: their book value (finished, at today's materials), the materials in it and its ground. |
| 956 | 16 | `private Held heldOf(Sector s)` | The share x finished homes of every residential template Real Estate has sold, or null when it has sold none (or this is not Real Estate). |
| 974 | 6 | `private double heldLandValue(Sector s, double heldSqFt, boolean asTheRollValuesIt)` | What that ground is worth of the sector's land: at the books' price, or as the roll values it (assessedLandValueOf(), before the share the roll carries) - pro rata over all of its ground. |
| 982 | 4 | `private double heldRoll(Sector s, TaxPolicy p)` | What the roll loses of one sector under a policy: the homes' book value and their ground at the roll's value, on that policy's share of the land. |
| 988 | 5 | `public double homesHeldElsewhereValue()` | The structure and land of the homes Real Estate has sold, as its books value them: what has left its balance sheet. |
| 995 | 4 | `public double propertyTaxOnHomesHeldElsewhere()` | One month's property tax on those homes at Real Estate's own rate: what it no longer pays, and the owners will pay the treasury themselves. |
| 1005 | 5 | `public double prepayMortgagesFromCash(String sector, double amount)` | Pays principal off a sector's mortgages from its own till (HO1): what BusinessDebtManager.prepayMortgages() pays, taken out of the sector's cash as a scheduled principal is, and handed to the bank at the month's settl... |

### maintenance (lines 1011-1111)

| line | len | member | says |
|---:|---:|---|---|
| 1075 | 3 | `public void setStreetUtilisation(java.util.function.DoubleSupplier utilisation)` | Where the streets' utilisation the road repairs are charged at is read from (FR7 2.2): Game's InfrastructureManager, live. |
| 1080 | 4 | `private double streetUtilisation()` | The streets' utilisation as the repairs read it: 0 when it is not a number. |
| 1086 | 7 | `private double repaired(java.util.function.ToDoubleFunction<java.util.function.ToDoubleFunction<BuildingsTemplate>> total, java...` | A month's repairs of `cost` over the buildings `total` sums: the house rate on those without a share of their own, and each with one at its own over twelve. |
| 1095 | 6 | `public double maintenanceBillFor(Sector s, double materialPrice)` | The month's repair bill for one sector, in money - materials priced in, and the builders' sales tax. |
| 1103 | 8 | `public double maintenanceBillFor(BuildingType category, double materialPrice)` | The same for a city-owned category - since 0.7.103 each road kind at its own share. |

### the builders' sales tax (lines 1112-1193)

| line | len | member | says |
|---:|---:|---|---|
| 1115 | 3 | `public double buildersSalesRate()` | What the builders charge their sales tax at. |
| 1125 | 3 | `public double withBuildersTax(double beforeTax)` | A price before the builders' sales tax, with it passed on (0.7.19): the builders remit their rate on what they bill, so what they bill for a price p that is theirs to keep is p / (1 - rate). |
| 1133 | 3 | `public double managementBill(double payroll)` | What Real Estate bills owners for its own people's work on their homes (HO1): a taxable service at cost, so the bill is the pay with the sector's sales tax passed on, as withBuildersTax() passes the builders', and wha... |
| 1154 | 5 | `public boolean claimsTaxOnBuildings(String owner, BuildingsTemplate t)` | WHETHER AN OWNER CLAIMS THE TAX ON ITS BUILDINGS BACK (0.7.19). |
| 1161 | 4 | `private static boolean makesTaxableSupplies(Sector s)` | A sector with a good the sales tax touches. |
| 1174 | 7 | `public double ownersBuildCost(BuildingsTemplate t, String owner, double beforeTax)` | What a building's price before the builders' tax costs this owner in the end: the price, and whatever of the tax on it the owner does not get back - none of it for a business that claims it, none for a landlord's purp... |
| 1190 | 3 | `public double ownersRepairCost(BuildingsTemplate t, String owner, double beforeTax)` | ...and a REPAIR bill's (0.7.19, revised): the bill itself when the owner claims the tax on it back as an input, the bill with the tax when it cannot. |

### THE REBATES ON A NEW HOME, AND THE CITY'S (0.7.19, revised) (lines 1194-1409)

| line | len | member | says |
|---:|---:|---|---|
| 1265 | 1 | `public void setFoundingToToday(java.util.function.DoubleSupplier s)` |  |
| 1268 | 3 | `public boolean isLandlordsHome(String owner, BuildingsTemplate t)` | Whether this building is one of the landlords' homes. |
| 1273 | 3 | `public static boolean isPurposeBuiltRental(BuildingsTemplate t)` | Whether a home of this template is purpose-built rental housing. |
| 1283 | 13 | `public double rentalPropertyRebate(BuildingsTemplate t, double taxPerBuilding)` | The new residential rental property rebate on one building of this template, on this much tax paid on it, in today's money: A x ($450,000 - B) / $100,000 a unit (THE REBATES ON A NEW HOME). |
| 1308 | 7 | `public double taxRecoveredShare(String owner, BuildingsTemplate t, double taxPerBuilding)` | The share of the builders' tax on a new building that its owner gets back (0.7.19, revised): all of it for a business that claims it as a credit (claimsTaxOnBuildings()) and for a landlord's purpose-built rental; the ... |
| 1317 | 4 | `public double maintenanceMaterialsTotal()` | The material UNITS the whole city's repairs consume this month - each road kind at its own share (0.7.103). |
| 1323 | 4 | `public double maintenancePointsTotal()` | The builders' time the whole city's repairs consume this month - each road kind at its own share (0.7.103). |
| 1337 | 31 | `public void chargeMaintenance(double materialPrice)` | Hands every owner its repair bill for the month. |
| 1370 | 1 | `public double getMaintenanceBillTotal()` | Every owner's repair bill added up - what the builders are owed. |
| 1372 | 1 | `public double getCityMaintenanceBill()` | The share of it the treasury pays, because the city owns those buildings. |
| 1374 | 1 | `public double getBankMaintenanceBill()` | The share the bank pays, for its branches. |
| 1390 | 5 | `public double bankOperatingCost(long branches)` | ...AND WHAT THESE BRANCHES COST TO RUN (0.7.19): the template's upkeep, a branch's rent, systems and supplies, which was charged to nobody until then. |
| 1397 | 6 | `public double bankOperatingCostPerLaterBranch()` | ...what one branch past the charter carries of it: the template's upkeep. |
| 1404 | 1 | `public double getMaintenanceMaterialsTotal()` | Material UNITS, not money - the yard has to find these. |
| 1406 | 1 | `public double getMaintenancePointsTotal()` | Builders' time, which comes straight off what the city can put up. |
| 1408 | 1 | `public double getMaintenanceCharge(String key)` | One sector's bill, for the screens. |

### the strike (lines 1410-1570)

| line | len | member | says |
|---:|---:|---|---|
| 1418 | 8 | `public void strikeSectors()` | Strikes every sector's statement, settles the VAT from the same figures, and banks the month. |
| 1440 | 16 | `void settleSupplierCredit()` | THE SUPPLIERS' CREDIT, SETTLED AT THE STRIKE (0.7.44; SupplierCredit). |
| 1466 | 55 | `public double settleSalesTax()` | The month's sales tax, STRUCK FROM THE TRADES. |
| 1523 | 3 | `private double exemptSales(Sector s)` | The exempt part of a sector's local sales: what it sold of goods the tax never touches. |
| 1528 | 9 | `private static double exemptOf(Sector s, double localSales)` | ...of these local sales: all of them for a sector making only exempt goods, none otherwise. |
| 1547 | 18 | `private double salesTaxSoFar(Sector s, Sector.Ledger p)` | The sales tax a sector's month owes SO FAR, off its ledger as it stands (0.7.12 round 6): settleSalesTax()'s arithmetic for one sector - its taxable sales at its own rate, less the credit on what it bought at each sup... |
| 1567 | 1 | `public String getDeepestRefundSector()` | Whoever the city owes this month, or null. |
| 1568 | 1 | `public double getSectorSalesTax(String key)` |  |
| 1569 | 1 | `public double getSectorSalesTax(Sector s)` |  |

### INSOLVENCY, at the bottom of the investment step (lines 1571-1706)

| line | len | member | says |
|---:|---:|---|---|
| 1593 | 36 | `public double settleInsolvency()` | End of the month: work out who is beyond saving and write their debt down to what their assets support - since 0.7.8 each sector's slice of defaulted firms, since 0.7.12 round 4 the part that could not pay its month w... |
| 1630 | 1 | `public double getOverdraftForgiven()` |  |
| 1631 | 1 | `public double getOverdraftForgivenThisMonth(String key)` |  |
| 1632 | 1 | `public double getOverdraftForgivenTotal(String key)` |  |
| 1648 | 38 | `public void settleBusinessCredit(int month)` | Repay what matured - and since 0.7.11 the principal a mortgage's payment took - then borrow if that left the sector short. |
| 1694 | 12 | `double monthObligations(Sector s, double matured)` | What the month asked a sector to pay (round 4): the costs on this month's statement - the goods it paid for this month, its payroll, utilities and repairs - its interest and its taxes, and the principal that fell due,... |

### WHAT THE BANK PAID THE SECTORS FOR THE MONEY IN THEIR TILLS (lines 1707-1723)

| line | len | member | says |
|---:|---:|---|---|
| 1713 | 1 | `public void clearDepositInterest()` |  |
| 1715 | 4 | `public void recordDepositInterest(String sector, double amount)` |  |
| 1720 | 3 | `public double getDepositInterestPaid(String sector)` |  |

### THE OWNERS AND THE MONEY ABROAD (lines 1724-1889)

| line | len | member | says |
|---:|---:|---|---|
| 1729 | 1 | `public void setOutwardInvestment(OutwardInvestment outward)` |  |
| 1730 | 1 | `public OutwardInvestment getOutwardInvestment()` |  |
| 1774 | 14 | `public double purchaseBudget(Sector s, double dividend, int month)` | WHAT A SECTOR CAN PAY FOR AS THE MARKETS CLEAR (0.7.12 round 6) - see Sector, BUY ONLY WHAT IT CAN PAY FOR. |
| 1790 | 5 | `public double readPurchaseBudget(Sector s, double dividend, int month)` | purchaseBudget() as a reading (PL1): the same figure, and no supplier's credit opened, so a budget that is not the clearing's leaves the clearing's credit as it stands. |
| 1797 | 34 | `private double[] ownBudget(Sector s, double dividend, int month)` | {what its till and its lender cover, to no less than nothing or infinite; the till the settle will find}: purchaseBudget() before its suppliers' credit, read and nothing moved. |
| 1833 | 3 | `private static double supplierCreditLimit(Sector s)` | What a buyer's suppliers will wait for this clearing: the grocers' (Retail.supplierCreditLimit()); nothing for anybody else. |
| 1838 | 3 | `public double getForeignAssets(String sector)` | What one sector holds abroad, in the city's money at the rate it was last valued at. |
| 1844 | 1 | `public void setBondMarket(BondMarket market)` |  |
| 1845 | 1 | `public BondMarket getBondMarket()` |  |
| 1852 | 4 | `public double getBondAssets(String sector)` | What one sector holds of the other sectors' bonds, at face - an asset beside its cash and what it holds abroad (0.7.12) - and, since CD2 (slice 4), of the city's own paper, at face: the books carry both as bonds it ho... |
| 1858 | 1 | `public void setEquity(Equity equity)` |  |
| 1859 | 1 | `public Equity getEquity()` |  |
| 1865 | 1 | `public void clearEquityFlows()` |  |
| 1869 | 4 | `public void recordStolen(String sector, double amount)` |  |
| 1873 | 1 | `public double getStolen(String sector)` |  |
| 1874 | 4 | `public void recordSharesBoughtBack(String sector, double amount)` |  |
| 1878 | 1 | `public double getSharesBoughtBack(String sector)` |  |
| 1879 | 4 | `public void recordEquityRaised(String sector, double amount)` |  |
| 1883 | 4 | `public void recordDividendPaid(String sector, double amount)` |  |
| 1887 | 1 | `public double getEquityRaised(String sector)` |  |
| 1888 | 1 | `public double getDividendsPaid(String sector)` |  |

### THE MONTH, IN THE MIDDLE AND AT THE BOTTOM (lines 1890-1915)

| line | len | member | says |
|---:|---:|---|---|
| 1895 | 3 | `public void updateEcon()` | The economy's inputs for the month, set from the simulation. |
| 1905 | 5 | `public void finalEconUpdate(Game game)` | The bottom of the month: every market clears, every maker produces. |
| 1912 | 3 | `public void refreshEconPrices()` | What the load path needs of the bottom of the month, and nothing else: the draw the expense lines need. |

### THE CITY'S BOOKS (lines 1916-2039)

| line | len | member | says |
|---:|---:|---|---|
| 1934 | 1 | `public void setBankTax(double amount)` |  |
| 1935 | 1 | `public double getBankTax()` |  |
| 1938 | 1 | `public double getProfitTax(Sector s)` | The profit tax one sector paid this month, as its statement carries it. |
| 1941 | 5 | `public double getBusinessTax()` | Every sector's profit tax but the food industry's, plus the bank's - the "business tax" line. |
| 1948 | 1 | `public double getIndustrialTax()` | The food industry's, on its own line, as the screens have always shown it. |
| 1949 | 1 | `public double getHeavyIndustryTax()` |  |
| 1950 | 1 | `public double getConstructionTax()` |  |
| 1951 | 1 | `public double getSalesTax()` |  |
| 1952 | 1 | `public double getWageTax()` |  |
| 1953 | 1 | `public double getUtilityIncome()` |  |
| 1956 | 3 | `public double wageTaxOnPayroll(double[] payrollPerType)` | The banded wage tax on one sector's payroll, asked of the policy rather than multiplied out in the UI. |
| 1960 | 1 | `public double getTaxIncome()` |  |
| 1971 | 1 | `public double getTaxIncomeNow()` | The same take at today's rates, WRITING NOTHING (0.7.31, the Government spec's B8): what Game.getIncome() - the header's EARNED - reads every time the header draws. |
| 1974 | 37 | `private double taxTake(boolean strike)` | The tax take, summed; struck into the month's fields only when `strike`. |
| 2019 | 4 | `public double getFuelDuty()` | THE FUEL DUTY (0.7.103, batch P4; Jerus's A7): what the drivers paid the treasury a litre on their petrol this month, struck at the pump (sectors.Retail.sellFuel(), at 6d) and read from the forecourts' month - saved a... |
| 2034 | 5 | `public double getPortDues()` | THE PORT DUES (FR3, docs/queue/FR3.md 1 and 3; D9): what Freight's Ports division paid the city this month on the tonnes that crossed its berths (sectors.PortDivision.getDuesPaid()), struck in Freight.haul() before th... |

### WHAT THE POLICY TAB ASKS (0.7.36) (lines 2040-2106)

| line | len | member | says |
|---:|---:|---|---|
| 2054 | 3 | `public double profitTaxUnder(Sector s, TaxPolicy p)` | One sector's profit tax under a policy (M2): its last struck pre-tax income at that policy's rate, nothing on a loss - Sector.strike()'s rule. |
| 2067 | 6 | `public double salesTaxUnder(Sector s, TaxPolicy p)` | One sector's sales tax under a policy (M2): its net remittance scaled by the ratio of the two rates, or its taxable sales at the rate when it was charged nothing. |
| 2075 | 5 | `public double propertyTaxUnder(Sector s, TaxPolicy p)` | One sector's property tax under a policy (M2): its land at today's price on that policy's roll share - its zone's ground at the zone's since 0.7.107 - and its finished buildings, at that policy's monthly rate - getPro... |
| 2082 | 3 | `public double wageTaxUnder(WageBand band, TaxPolicy p)` | One wage band's wage tax under a policy (M2): every job type in it, staffed, at that policy's rate for the band - TaxPolicy.wageTaxPerTier()'s rule. |
| 2087 | 7 | `public double payrollIn(WageBand band)` | The staffed payroll one wage band carries this month: what its wage tax is struck on. |
| 2096 | 1 | `public double getWageBill()` | The wage bill the pension contribution and both premiums are struck on (M3): the month's total wage, as getTaxIncome() reads it. |
| 2099 | 1 | `public double premiumAt(double rate)` | A premium at this rate off that bill (M3): the EI and health premiums' own rule. |
| 2102 | 1 | `public double contributionsAt(double rate)` | Pension contributions at this rate off that bill (M3): SocialSecurity's own rule. |
| 2105 | 1 | `public double pensionsPaidUnder(TaxPolicy p)` | What the pensions would come to under a policy (M4): today's seniors at its pension. |

### EI and the student grant (2026-09-11) (lines 2107-2205)

| line | len | member | says |
|---:|---:|---|---|
| 2117 | 1 | `public double getHealthPremiums()` | What the health premium raised this month, employee side, off the whole wage bill. |
| 2138 | 4 | `public void setCentralBankLines(double remittance, double interest)` |  |
| 2143 | 1 | `public double getCentralBankRemittance()` |  |
| 2144 | 1 | `public double getCentralBankInterest()` |  |
| 2149 | 1 | `public void setFundTransfer(double transfer)` |  |
| 2150 | 1 | `public double getFundTransfer()` |  |
| 2155 | 1 | `public void setFoodAssistance(double paid)` |  |
| 2156 | 1 | `public double getFoodAssistance()` |  |
| 2169 | 1 | `public void setCityRepairsPaid(double paid)` |  |
| 2170 | 1 | `public void setArrearsPaidDown(double paid)` |  |
| 2171 | 4 | `public void setReserveCrude(double bought, double sold)` |  |
| 2175 | 1 | `public double getCityRepairsPaid()` |  |
| 2176 | 1 | `public double getArrearsPaidDown()` |  |
| 2182 | 1 | `public void setPublicIpCharges(double charges)` | Sets the month's public works' licence (R2c-P); a figure that is not finite or is below 0 is 0. |
| 2183 | 1 | `public double getPublicIpCharges()` |  |
| 2186 | 1 | `public void setStudentLoanInterest(double interest)` | Sets the month's student-loan interest, the treasury's. |
| 2189 | 1 | `public double getStudentLoanInterest()` | What the graduates paid in interest on their student loans this month. |
| 2192 | 4 | `public void setOutsidePayments(double eiBenefits, double studentGrants)` | The month's EI bill and grant bill as the treasury paid them: set by Game where it pays them, at the top of the month (payEiBenefits() since 0.7.3, payStudentGrants() since 0.7.1), and on the load path. |
| 2197 | 1 | `public double getEiPremiums()` |  |
| 2198 | 1 | `public double getEiBenefits()` |  |
| 2199 | 1 | `public double getStudentGrants()` |  |
| 2202 | 3 | `public double getEiCoverage()` | What the premiums cover of the EI bill. |

### the services (lines 2206-2248)

| line | len | member | says |
|---:|---:|---|---|
| 2209 | 4 | `public void setHealthcare(double grossCost, double fees)` |  |
| 2213 | 1 | `public double getHealthcareBill()` |  |
| 2214 | 1 | `public double getHealthcareFees()` |  |
| 2215 | 1 | `public double getHealthcareNet()` |  |
| 2218 | 4 | `public void setEducation(double grossCost, double fees)` |  |
| 2222 | 1 | `public double getEducationBill()` |  |
| 2223 | 1 | `public double getEducationFees()` |  |
| 2224 | 1 | `public double getEducationNet()` |  |
| 2231 | 1 | `public void setSafety(double grossCost)` |  |
| 2232 | 1 | `public double getSafetyBill()` |  |
| 2241 | 4 | `public void setResearch(double payroll, double costs)` |  |
| 2245 | 1 | `public double getResearchPayroll()` |  |
| 2246 | 1 | `public double getResearchCosts()` |  |
| 2247 | 1 | `public double getResearchBill()` |  |

### THE TRANSIT BOOKS (2026-09-16) (lines 2249-2315)

| line | len | member | says |
|---:|---:|---|---|
| 2284 | 4 | `public void setTransit(double grossCost, double fares)` |  |
| 2288 | 1 | `public double getTransitBill()` |  |
| 2294 | 3 | `public void setTransitUpkeep(double upkeep)` | Sets the month's transit upkeep, clamped to [0, the bill] (HL1). |
| 2299 | 1 | `public double getTransitUpkeep()` | The transit bill's upkeep (HL1), never more than the bill. |
| 2302 | 1 | `public double getTransitWages()` | The transit bill's wages (HL1): what is left of the bill once the upkeep is taken out. |
| 2303 | 1 | `public double getTransitFares()` |  |
| 2306 | 1 | `public double getTransitNet()` | Negative when the fare more than covers the wages, which a player can arrange. |
| 2309 | 1 | `public double transitNetAt(double fares)` | ...with another month of fares against this month's bill (0.7.38): the fare dial card's net, its fares InfrastructureManager.faresAt(). |
| 2313 | 1 | `public void setSubsidiesPaid(double v)` |  |
| 2314 | 1 | `public double getSubsidiesPaid()` |  |

### pensions (lines 2316-2358)

| line | len | member | says |
|---:|---:|---|---|
| 2319 | 1 | `public void setSeniors(double seniors)` |  |
| 2320 | 1 | `public double getSeniors()` |  |
| 2321 | 1 | `public double getContributions()` |  |
| 2322 | 1 | `public double getPensionsPaid()` |  |
| 2323 | 1 | `public double getPensionShortfall()` |  |
| 2324 | 5 | `public double getPensionCoverage()` |  |
| 2331 | 8 | `public double getExpenses()` | What the city pays out this month. |
| 2346 | 1 | `public double getForeignInterest()` | The month's coupons abroad, every money's, in D$ (CD9, CD7-E): in getExpenses(), so EARNED carries the interest the budget does - the foreign coupon is in the budget's interest and was not in EARNED, which left getEar... |
| 2347 | 1 | `public void setForeignInterest(double value)` |  |
| 2350 | 1 | `public double getInterestAccrued()` | The interest alone, which is the only part of getExpenses() that is CARRIED (CD9: the domestic coupon's, not the foreign one in getForeignInterest()). |
| 2351 | 1 | `public void setInterest(double value)` |  |
| 2352 | 1 | `public void updateInterestExpense(double interest)` |  |
| 2354 | 1 | `public double getTotalIncome()` |  |
| 2356 | 1 | `public void setUtilityIncome(double income)` |  |
| 2357 | 1 | `public void setDebt(double debt)` |  |

### THE NATIONAL ACCOUNTS (lines 2359-2746)

| line | len | member | says |
|---:|---:|---|---|
| 2374 | 186 | `public void updateNationalAccounts(double constructionWorkDone, double governmentServices, double interest, double capitalSpend...` | Measures the month's output and the government's books, from the statements the sectors have just struck. |
| 2568 | 7 | `static double heldPrice(GoodsMarket m)` | What one unit of a held good is counted at (0.7.58): what one costs to bring in this month (GoodsMarket.landedPrice()) - the local price while somebody in the city has it on offer, the import price while nobody does -... |
| 2584 | 6 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid, doub...` | The month's strike, with the debt's two lines (CD3): the discount the city's paper amortised (DebtManager.getAmortisedBooked()), which is the non-cash part of the budget's interest, and the gain on paper retired in th... |
| 2598 | 7 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid, doub...` | ...and the inflation uplift on linked bonds (CD5): the month's indexation booked (DebtManager.getUpliftBooked()), an expense that is not cash, and the part of it paid in cash in a linker's last month (getUpliftPaid()). |
| 2616 | 27 | `public void refreshGovernmentAccounts(double landSales, double capitalSpending, double landPurchases, double interestPaid)` | Repopulates the government's revenue and expenditure block after a load, and nothing else - running the whole measure would be running a month of the economy with the calendar standing still. |
| 2653 | 4 | `private void setMortgageInsuranceLines()` | THE MORTGAGE INSURANCE'S TWO BUDGET LINES (0.7.11), off the lender's month: the premiums on the mortgages written, which the treasury took as each was written, and the claims - what the month's write-downs took off in... |
| 2658 | 1 | `public double getLastFoodVolume()` |  |
| 2670 | 30 | `public void restoreNationalAccounts(double[] a)` | A NEW SLOT RATHER THAN A CHANGED ONE, because slot 11 changed SCALE. |
| 2701 | 25 | `public double[] getNationalAccountsState()` |  |
| 2727 | 1 | `double[] governmentMonthToSave()` |  |
| 2728 | 1 | `void restoreGovernmentMonth(double[] m)` |  |
| 2730 | 1 | `public double getMonthGdp()` |  |
| 2731 | 1 | `public double getYearGdp()` |  |
| 2732 | 1 | `public double getGDP()` |  |
| 2734 | 1 | `public double getTaxRate()` | The income rate - the three income taxes together, TaxPolicy.getIncomeTaxRate(): the profit rate once they have parted (0.7.4). |
| 2736 | 10 | `public void setPreviousGdp(HistorySave historySave)` |  |

### CONVENIENCES - the prices the screens and the harnesses ask for by name (lines 2747-2763)

| line | len | member | says |
|---:|---:|---|---|
| 2752 | 1 | `public double getFoodLocalPrice()` | What one person-month of food costs the shops at today's market prices. |
| 2753 | 1 | `public double getIronLocalPrice()` |  |
| 2756 | 7 | `public long getFoodUnitsHeld()` | Every warehouse and shelf of food in the city, in KILOGRAMS across the thirteen. |

### SAVE AND RESTORE (lines 2764-2796)

| line | len | member | says |
|---:|---:|---|---|
| 2768 | 1 | `public List<SectorState> getSectorStates()` |  |
| 2769 | 1 | `public void restoreSectorStates(List<SectorState> s)` |  |
| 2772 | 13 | `public void restoreSectorBills(List<SectorState> saved)` | The month's bills back over the rebuild's re-derivation, and the total they add to. |
| 2785 | 1 | `public List<Markets.State> getMarketStates()` |  |
| 2786 | 1 | `public void restoreMarketStates(List<Markets.State> s)` |  |
| 2788 | 1 | `public SalesTaxLedger.State getSalesTaxState()` |  |
| 2791 | 5 | `public boolean restoreSalesTaxState(SalesTaxLedger.State state)` | The month's VAT back, AND the total that came out of it - one fact. |

### PRINTERS, RESET, THE REFORM (lines 2797-2958)

| line | len | member | says |
|---:|---:|---|---|
| 2801 | 3 | `public void printWageTaxInfo()` |  |
| 2805 | 35 | `public void printCityStats()` |  |
| 2842 | 4 | `static String debtToGdpLine(double debt, double yearGdp)` | The report's debt-to-GDP line: a dash, not "NaN%", while there is no GDP to divide by (months 1 and 2). |
| 2847 | 18 | `public void resetEconomyManager()` |  |
| 2868 | 4 | `static { ... }` |  |
| 2880 | 73 | `public void redenominate(double scale)` | Every figure the economy manager holds, and every sector and market under it, in the new unit. |
| 2954 | 4 | `private static void scaleArray(double[] values, double scale)` |  |

