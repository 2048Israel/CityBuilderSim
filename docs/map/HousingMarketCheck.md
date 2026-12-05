# HousingMarketCheck.java - 2,115 lines · 70 methods · 2 constants · harnesses

`ham/citybuildersim/HousingMarketCheck.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> Integrated quotes, funded sites, rental receipts, budgets and reload evidence.
> WHY (RES3): a synthetic catalogue quote does not prove an actual funded project
> or a month whose occupied rents and household cash reconcile.

**Uses:** [HousingChoice](HousingChoice.md) (215), [Game](Game.md) (115), [FamilyStructure](FamilyStructure.md) (47), [HousingInventory](HousingInventory.md) (45), [HousingMarket](HousingMarket.md) (45), [PayTier](PayTier.md) (44), [HouseholdBalance](HouseholdBalance.md) (36), [GameFiles](GameFiles.md) (35), [Household](Household.md) (33), [FamilyModel](FamilyModel.md) (31), [HousingForms](HousingForms.md) (24), [AgeBand](AgeBand.md) (24), [WorkingHousehold](WorkingHousehold.md) (20), [Sectors](Sectors.md) (20), [RealEstate](RealEstate.md) (18), [LongPlaytest](LongPlaytest.md) (15), [PopulationCohorts](PopulationCohorts.md) (11), [MoneyAudit](MoneyAudit.md) (10), [HouseholdAccounts](HouseholdAccounts.md) (10), [AdultStage](AdultStage.md) (9), [Founding](Founding.md) (9), [Mortgage](Mortgage.md) (7), [UnemployedHousehold](UnemployedHousehold.md) (7), [TaxPolicy](TaxPolicy.md) (6), [JobType](JobType.md) (6), [Equity](Equity.md) (4), [HousingRecipe](HousingRecipe.md) (3), [StudentHousehold](StudentHousehold.md) (3), [PriceLevel](PriceLevel.md) (2), [BusinessInvestment](BusinessInvestment.md) (2)... and 9 more

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `HousingMarketCheck.JSON` | `new Gson()` |  |
| 18 | `HousingMarketCheck.SECTOR_ENDOWMENT` | `2_000_000 * PriceLevel.FACTOR` | Two billion present-day dollars of fixture equity, before the first audit opens. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 14 | `static PrintStream out` |  |
| 15 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 2103 | **type** `public final class HousingMarketCheck` | Integrated quotes, funded sites, rental receipts, budgets and reload evidence. |
| 19 | 1 | `static void check(String label, boolean ok)` |  |
| 20 | 1 | `static void near(String label, double a, double b)` |  |
| 21 | 5 | `static void audits(Game g)` |  |
| 26 | 27 | `static void classes(Game g)` |  |
| 53 | 12 | `static HousingMarket.State priceInputs(double studioCarry)` |  |
| 66 | 11 | `static HousingMarket.State mixedSharingPrices(double singleBudget)` | Five old shared households at twenty, joined by five groups of five singles, preserve their actual resources. |
| 77 | 13 | `static void mergedBudgetPressure()` |  |
| 90 | 44 | `static void rentPriceIndex()` |  |
| 134 | 46 | `static void plannerInputs()` |  |
| 180 | 119 | `static void netOperatingChoice() throws Exception` |  |
| 299 | 48 | `static void classPrices()` |  |
| 347 | 36 | `static void unbuiltGrossQuotes()` |  |
| 383 | 81 | `static void fractionalSettlement()` |  |
| 464 | 57 | `static void fractionalClaims()` |  |
| 523 | 28 | `static void fractionalDividends()` | REV-RES3z: a cell under EMPTY_CELL keeps its shares, so its dividend and lending fee are paid to it at home, where Equity books as abroad what creditDividend() does not pay and Exchange pays the cells only what credit... |
| 551 | 11 | `static void foundingBudgets()` |  |
| 562 | 14 | `static void fractionalPressure()` |  |
| 576 | 44 | `static void sharingOrder()` |  |
| 620 | 33 | `static void doubledDoors()` |  |
| 653 | 23 | `static void doubledDemand()` |  |
| 676 | 11 | `static void studentFacility()` |  |
| 687 | 35 | `static void scarceFreeHost()` |  |
| 722 | 45 | `static void fundedHost()` |  |
| 767 | 5 | `static double[] cardPositions(HouseholdBalance balances)` |  |
| 772 | 15 | `static void retiredRoom()` |  |
| 791 | 9 | `static void takeTheTitlesBack(Game g)` | HO1 (4c1): a city played some months now has households that own homes (the market runs in the month), and a home with a household's title cannot be taken down. |
| 800 | 4 | `static void holdHousingFixture(Game g)` |  |
| 805 | 4 | `static void holdLoadedFixture(Game g)` | HO1 (4c2): a city loaded from a save keeps the households' homes the save held (they cross it now), so a reloaded twin is held but not made owner-free; its twin is the city that saved it. |
| 809 | 66 | `static void loadedDoorCensus() throws Exception` |  |
| 876 | 179 | `static void causedStrandedDebtContinuation() throws Exception` | A paid Bank mortgage, vacant-title closure, then the real capacity/share writer and native twins. |
| 1056 | 30 | `static void savingHousingBudget()` |  |
| 1086 | 19 | `static void cardHousingBudget()` |  |
| 1105 | 33 | `static void aggregatePackingRemainder()` |  |
| 1138 | 36 | `static void familyHostReservation()` |  |
| 1175 | 9 | `static boolean withinLine(HousingMarket market, HousingChoice.Result result)` | Every class's occupied doors hold at most their census line of people (HousingChoice.line, RES3c). |
| 1184 | 32 | `static void writeReport(StringBuilder report, Game g, String label, Map<Integer, Long> starts, Map<Integer, Long> completions, ...` |  |
| 1216 | 74 | `static void city(StringBuilder report, boolean historical) throws Exception` |  |
| 1290 | 34 | `static void retainedFundedGuest()` |  |
| 1325 | 12 | `static Game oneHouseTown(String scratch)` | A founded town a year on for its household cells, its homes taken down and one House left: the only door standing. |
| 1337 | 1 | `static double held(Household c)` |  |
| 1345 | 47 | `static void boardOwedAtTheClearing()` | REV-RES3b P1-1 and P1-4: a boarder owes its host board, half the door's ask, billed to no landlord, and the clearing moves no money (the next month's settlement bills it with the rents, boardWithTheRents()); and the c... |
| 1393 | 4 | `static Game twin(Game g)` | A loaded twin of a game saved to slot 10 of its scratch folder. |
| 1398 | 4 | `static void play(Game g, int months)` | The game's own months. |
| 1402 | 4 | `static void saveTen(Game g)` |  |
| 1406 | 1 | `static HousingMarket marketOf(Game g)` |  |
| 1408 | 5 | `static boolean audited(Game g)` | The month's two audits closed, the pools' and the households' own, as HousingDoorCheck reads them. |
| 1414 | 4 | `static double gap(Map<String, Double> a, Map<String, Double> b)` | The largest gap between two maps of money, key by key (a key one lacks reads zero). |
| 1431 | 95 | `static void boardWithTheRents()` | REV-RES3b on 0925f4661: the board goes the rents' own way, through the game's own months. |
| 1532 | 32 | `static void boardThroughAReform()` | REV-RES3b on 19fcb37f0, P1 2, played through (REV-RES3b on 0925f4661: its fixture settled the original city, not the loaded one). |
| 1570 | 21 | `static void trimHeldToStock()` | REV-RES3b P1-3: the trim to the standing stock (HousingMarket.holdToStock(), overcrowding()'s) cannot throw. |
| 1591 | 54 | `static void stagedHousingStocks()` |  |
| 1647 | 8 | `static HouseholdAccounts paidHousingRow(int row, double people, double income, double fees)` | An actually paid non-wage row and its billed source population, before the next census. |
| 1655 | 36 | `static void stagedHousingFlows()` |  |
| 1691 | 34 | `static void carriedStudentService()` |  |
| 1726 | 30 | `static void rentCommitmentBudgets()` |  |
| 1758 | 48 | `static void independentDoorPressure()` |  |
| 1807 | 39 | `static void committedDoorBoundaries()` |  |
| 1847 | 1 | `static HousingInventory.Key lateHome()` |  |
| 1848 | 1 | `static HousingChoice.Demand lateDemand(String key, double count, double budget)` |  |
| 1849 | 20 | `static HousingMarket lateFixture(String label, int stock, List<HousingChoice.Demand> current, List<HousingChoice.Demand> previo...` |  |
| 1869 | 43 | `static void latePaidFootprints()` |  |
| 1914 | 1 | **type** `private record FundingFixture(Game game, HousingMarket market, BuildingsTemplate house, BuildingsTemplate s...` |  |
| 1915 | 3 | `static HousingChoice.Demand fundingDemand(String key, double count, boolean retired, double budget)` |  |
| 1918 | 24 | `static FundingFixture fundingFixture(String label, List<HousingChoice.Demand> demand, boolean pair, boolean cheap)` |  |
| 1942 | 24 | `static void fundedPressureAndForecast()` |  |
| 1967 | 29 | `static void coalescedSponsored()` |  |
| 1996 | 43 | `static void sharingForecastSources()` |  |
| 2039 | 22 | `static void crossClassPaidExcess()` |  |
| 2061 | 35 | `static void savedContractModes() throws Exception` |  |
| 2096 | 10 | `public static void main(String[] args) throws Exception` |  |
| 2106 | 9 | `static void smallProfile(StringBuilder report)` |  |

