# SaveFileCheck.java - 8,118 lines · 145 methods · 12 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Verifies where saves go and how they are written.
> 
> This is the only part of the game where a bug destroys something the player
> cannot get back. Everything else can be re-simulated; a save written over
> badly is a city that no longer exists. So the tests here are deliberately
> mean: they fill the target with junk, point the writer at a path it cannot
> write to, and check that in every case the file that was already on disk is
> still exactly what it was.
> 
> Path resolution is tested through the pure resolveDirectory() rather than the
> real environment, because a chooser that reads System.getenv can only be
> tested on the machine it is running on - which is precisely the machine where
> a mistake in the other two branches would never show up.

**Uses:** [Game](Game.md) (420), [GameFiles](GameFiles.md) (121), [ForeignAccounts](ForeignAccounts.md) (62), [TaxPolicy](TaxPolicy.md) (56), [Founding](Founding.md) (55), [LoanPackage](LoanPackage.md) (53), [GameVersion](GameVersion.md) (51), [Sectors](Sectors.md) (48), [HomeMarketCheck](HomeMarketCheck.md) (44), [Bank](Bank.md) (43), [Household](Household.md) (42), [CityLand](CityLand.md) (40), [TreasuryFund](TreasuryFund.md) (38), [DataSave](DataSave.md) (36), [HouseholdBalance](HouseholdBalance.md) (28), [ParkingCheck](ParkingCheck.md) (28), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Exchange](Exchange.md) (24), [Zoning](Zoning.md) (23), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [Nations](Nations.md) (19), [Equity](Equity.md) (19), [LandManager](LandManager.md) (17), [MoneyAudit](MoneyAudit.md) (17), [HouseholdAccounts](HouseholdAccounts.md) (16), [NationalAccounts](NationalAccounts.md) (15), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [EconomyManager](EconomyManager.md) (14)... and 142 more

**Used by (20):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [FirstHourCheck](FirstHourCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PackageCheck](PackageCheck.md), [PolicySaveInventory](PolicySaveInventory.md), [ReadPathCheck](ReadPathCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 239 | · 1. where it goes |
| 287 | · 2. writing safely |
| 320 | · 3. a write that cannot possibly work |
| 347 | · 4. the old folder |
| 380 | · 5. it never overwrites a newer save |
| 415 | · 6. a real round trip |
| 678 | · 7. construction survives a save |
| 806 | · 7b. the warning survives a save |
| 890 | · 8. a save with nothing else built |
| 914 | · 8b. a stack emptied keeps its place (0.7.103) |
| 944 | · 9. the headline income does not move |
| 984 | · 10. the whole figure, to the cent |
| 1163 | · 11. a city that is still MOVING |
| 1274 | · 12. a city that OWES money |
| 1390 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1494 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2763 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2802 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3167 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3205 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3557 | · the oldest format this build loads (0.7.108) |
| 5014 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 6128 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 6214 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 6891 | LP1: the bank's sold packages cross a save |
| 7130 | LE1: the city book's weight crosses a save |
| 7941 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 8010 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Enum constants

| line | constant | says |
|---:|---|---|
| 4118 | `SaveFileCheck.PolicyDial.FARE` |  |
| 4118 | `SaveFileCheck.PolicyDial.RESEARCH_GRANT` |  |
| 4118 | `SaveFileCheck.PolicyDial.RESEARCH_PRIZE` |  |
| 4118 | `SaveFileCheck.PolicyDial.WAGE_TAX` |  |
| 4118 | `SaveFileCheck.PolicyDial.WAGE_TAX_ZERO` |  |
| 4118 | `SaveFileCheck.PolicyDial.COMBINED_TAX` |  |
| 4118 | `SaveFileCheck.PolicyDial.PROFIT_TAX` |  |
| 4118 | `SaveFileCheck.PolicyDial.SALES_TAX` |  |
| 4118 | `SaveFileCheck.PolicyDial.PROPERTY_TAX` |  |
| 4119 | `SaveFileCheck.PolicyDial.WAGE_OFFSET` |  |
| 4119 | `SaveFileCheck.PolicyDial.PROFIT_OFFSET` |  |
| 4119 | `SaveFileCheck.PolicyDial.SALES_OFFSET` |  |
| 4119 | `SaveFileCheck.PolicyDial.PROPERTY_OFFSET` |  |
| 4119 | `SaveFileCheck.PolicyDial.FARMLAND_RELIEF` |  |
| 4119 | `SaveFileCheck.PolicyDial.CPP` |  |
| 4119 | `SaveFileCheck.PolicyDial.PENSION` |  |
| 4119 | `SaveFileCheck.PolicyDial.EI_PREMIUM` |  |
| 4120 | `SaveFileCheck.PolicyDial.EI_BENEFIT` |  |
| 4120 | `SaveFileCheck.PolicyDial.HEALTH_PREMIUM` |  |
| 4120 | `SaveFileCheck.PolicyDial.HEALTH_FEE` |  |
| 4120 | `SaveFileCheck.PolicyDial.FOOD_ASSISTANCE` |  |
| 4120 | `SaveFileCheck.PolicyDial.FUEL_DUTY` |  |
| 4120 | `SaveFileCheck.PolicyDial.PORT_DUES` |  |
| 4121 | `SaveFileCheck.PolicyDial.CAPITAL_GAINS_INCLUSION` |  |
| 4121 | `SaveFileCheck.PolicyDial.STUDENT_GRANT_BASIS` |  |
| 4121 | `SaveFileCheck.PolicyDial.STUDENT_GRANT_AMOUNT` |  |
| 4121 | `SaveFileCheck.PolicyDial.STUDENT_LOAN_RATE` |  |
| 4122 | `SaveFileCheck.PolicyDial.COLLEGE_TUITION` |  |
| 4122 | `SaveFileCheck.PolicyDial.ALL_TUITION` |  |
| 4122 | `SaveFileCheck.PolicyDial.TUITION_SUBSIDY` |  |
| 4122 | `SaveFileCheck.PolicyDial.SECTOR_SUPPORT` |  |
| 4122 | `SaveFileCheck.PolicyDial.MINIMUM_WAGE` |  |
| 4122 | `SaveFileCheck.PolicyDial.WAGE_FLOOR_INDEX` |  |
| 4123 | `SaveFileCheck.PolicyDial.WAGE_FLOOR_ADJUSTMENT` |  |
| 4123 | `SaveFileCheck.PolicyDial.FUND_PAY_IN` |  |
| 4123 | `SaveFileCheck.PolicyDial.FUND_DRAW` |  |
| 4123 | `SaveFileCheck.PolicyDial.FUND_DRAW_RULE` |  |
| 4123 | `SaveFileCheck.PolicyDial.POLICY_RATE` |  |
| 4123 | `SaveFileCheck.PolicyDial.CENTRAL_BANK_HOLDINGS` |  |
| 4124 | `SaveFileCheck.PolicyDial.CENTRAL_BANK_ADVANCES` |  |
| 4125 | `SaveFileCheck.PolicyDial.WAGE_TIE_SHARE` |  |
| 4125 | `SaveFileCheck.PolicyDial.AUTOPILOT` |  |
| 4125 | `SaveFileCheck.PolicyDial.INFLATION_TARGET` |  |
| 4125 | `SaveFileCheck.PolicyDial.STRICTNESS` |  |
| 4125 | `SaveFileCheck.PolicyDial.POLICY_AIM` |  |
| 4125 | `SaveFileCheck.PolicyDial.ROLLOVER_MODE` |  |
| 4125 | `SaveFileCheck.PolicyDial.ROLLOVER_CAP` |  |
| 4126 | `SaveFileCheck.PolicyDial.RESCUE_MODE` |  |
| 4126 | `SaveFileCheck.PolicyDial.CURRENCY_REGIME` |  |
| 4126 | `SaveFileCheck.PolicyDial.BAND_CENTRE` |  |
| 4126 | `SaveFileCheck.PolicyDial.BAND_CRAWL` |  |
| 4126 | `SaveFileCheck.PolicyDial.BAND_WIDTH` |  |
| 4126 | `SaveFileCheck.PolicyDial.EDGE_PAYER` |  |
| 4126 | `SaveFileCheck.PolicyDial.RESERVE_MIX` |  |
| 4127 | `SaveFileCheck.PolicyDial.RESERVE_SHARES` |  |
| 4127 | `SaveFileCheck.PolicyDial.VAULT_FLOOR_MONTHS` |  |
| 4127 | `SaveFileCheck.PolicyDial.VAULT_FLOOR_SHARE` |  |
| 4127 | `SaveFileCheck.PolicyDial.PEG_ANCHOR` |  |
| 4127 | `SaveFileCheck.PolicyDial.PEG_PARITY` |  |
| 4127 | `SaveFileCheck.PolicyDial.PEG_SPREAD` |  |
| 4128 | `SaveFileCheck.PolicyDial.MINT_PRICE` |  |
| 4128 | `SaveFileCheck.PolicyDial.LAND_PAYMENT_SOURCE` |  |
| 4128 | `SaveFileCheck.PolicyDial.ZONE_SIZE` |  |
| 4128 | `SaveFileCheck.PolicyDial.ZONE_PRICE` |  |
| 4128 | `SaveFileCheck.PolicyDial.FARMLAND_RESERVE` |  |
| 4128 | `SaveFileCheck.PolicyDial.ZONE_SIZE_UNIT` |  |
| 4128 | `SaveFileCheck.PolicyDial.ZONE_REMOVAL` |  |
| 4129 | `SaveFileCheck.PolicyDial.FOREST_KEPT` |  |
| 4129 | `SaveFileCheck.PolicyDial.FOREST_PROTECTED` |  |
| 4129 | `SaveFileCheck.PolicyDial.BUILD_SLACK` |  |
| 4129 | `SaveFileCheck.PolicyDial.BUILD_DEBT_LIMIT` |  |
| 4129 | `SaveFileCheck.PolicyDial.BUILD_FROM_CASH` |  |
| 4129 | `SaveFileCheck.PolicyDial.BUILD_CAP` |  |
| 4129 | `SaveFileCheck.PolicyDial.AUTO_BUILD` |  |
| 4130 | `SaveFileCheck.PolicyDial.OIL_RESERVE_FILL` |  |
| 4130 | `SaveFileCheck.PolicyDial.OIL_RESERVE_RELEASE` |  |
| 4130 | `SaveFileCheck.PolicyDial.CURRENCY_REFORM` |  |
| 4131 | `SaveFileCheck.PolicyDial.RESEARCH_GRANT_KEYS` |  |
| 4131 | `SaveFileCheck.PolicyDial.RESEARCH_PRIZE_KEYS` |  |
| 4131 | `SaveFileCheck.PolicyDial.WAGE_OFFSET_KEYS` |  |
| 4131 | `SaveFileCheck.PolicyDial.PROFIT_OFFSET_KEYS` |  |
| 4131 | `SaveFileCheck.PolicyDial.SALES_OFFSET_KEYS` |  |
| 4132 | `SaveFileCheck.PolicyDial.PROPERTY_OFFSET_KEYS` |  |
| 4132 | `SaveFileCheck.PolicyDial.SCHOOL_TUITION_KEYS` |  |
| 4132 | `SaveFileCheck.PolicyDial.SECTOR_SUPPORT_KEYS` |  |
| 4132 | `SaveFileCheck.PolicyDial.ZONE_SIZE_KEYS` |  |
| 4132 | `SaveFileCheck.PolicyDial.ZONE_PRICE_KEYS` |  |
| 4133 | `SaveFileCheck.PolicyDial.ZONE_UNIT_KEYS` |  |
| 4133 | `SaveFileCheck.PolicyDial.ZONE_REMOVAL_KEYS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 5029 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 5302 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 5336 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 6116 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |
| 6614 | `SaveFileCheck.HOME_POWER_GAP` | `MoneyAudit.CENT` | The most one figure of the loaded city's power may differ from the live city's: a cent (MoneyAudit's), the unit the money is kept to. |
| 6658 | `SaveFileCheck.FRW1_DUST_MONTHS` | `12` | The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). |
| 6931 | `SaveFileCheck.BY_KIND` | `{ 3, 5, 7 }` | LP4: the orders of each kind the city that saves has standing (thousands), insured, uninsured and cards: each more than a month of its kind sells here. |
| 7133 | `SaveFileCheck.CITY_WEIGHT_SEED` | `22` | The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. |
| 7139 | `SaveFileCheck.CITY_WEIGHT_BORROW` | `1200` | ...the par of each of its three Term bonds, in thousands... |
| 7141 | `SaveFileCheck.CITY_WEIGHT_YEARS` | `{ 30, 10, 5 }, CITY_WEIGHT_MONTHS = { 12, 20, 28 }` | ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. |
| 7143 | `SaveFileCheck.CITY_WEIGHT_LAST_MONTH` | `120` | ...and the last month the city plays looking for a month the desk bought onto that book. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `static int fails` |  |
| 4147 | `private final LinkedHashSet<Enum<?>> remaining` |  |
| 7872 | `static int fails` |  |
| 7873 | `static PrintStream out` |  |
| 7874 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 8082 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 44 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 49 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 61 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 72 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 77 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 89 | 107 | `static Game controlledFundWithdrawal(GameFiles files) throws IOException` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 197 | 3501 | `public static void main(String[] args) throws Exception` |  |
| 3699 | 156 | `private static void monthlyPolicyCrossesASave(Game live, Game college) throws IOException` |  |
| 3856 | 35 | `private static void indexedPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3892 | 11 | `private static void indexedSchoolPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3904 | 32 | `private static void indexedZonePoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3938 | 45 | `private static void otherBudgetPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3984 | 3 | `private static double otherDialValue(double current, double min, double max, double step)` |  |
| 3988 | 48 | `private static void currencyPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4037 | 50 | `private static void constructionPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4088 | 11 | `private static void currencyReformCrossesASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4101 | 14 | `private static Game policySaveBranch(Game source, String label) throws IOException` | Leave the preceding city and its slot alone while a group takes its own path. |
| 4117 | 27 | **type** `enum PolicyDial` | Replay cases matched to their saved keys and slots by PolicySaveInventory. |
| 4135 | 8 | `String label()` _(in SaveFileCheck.PolicyDial)_ |  |
| 4146 | 82 | **type** `private static final class PolicySaveSweep` | A removed call is a failure even when every remaining replay matches. |
| 4149 | 6 | `PolicySaveSweep()` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4156 | 4 | `Game taxDialCrossesASave(PolicyDial dial, Game live, Function<TaxPolicy, ?> read, Consumer<TaxPolicy> move)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4161 | 8 | `Game policyDialCrossesASave(Enum<?> dial, Game live, Function<Game, ?> read, Runnable move)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4170 | 18 | `<K, V> Game indexedDialCrossesASave(PolicyDial dial, Game live, List<K> keys, BiFunction<Game, K, V> read, BiConsumer<K, V> set...` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4189 | 29 | `void sectorSupportKeysCrossASave(Game city)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4219 | 3 | `private void recordReplay(Enum<?> dial, String label, int before)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4223 | 4 | `void complete(DataSave saved)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4229 | 5 | `private static boolean payingTransitWithRoom(Game city)` |  |
| 4235 | 49 | `private static void savedTransitFares(Game live, double paid, double chargedDial, double[] pricedMarket) throws IOException` |  |
| 4285 | 23 | `private static void zeroWageTaxCrossesASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4309 | 6 | `private static void settledWageTax(String label, Game city, double levy)` |  |
| 4316 | 5 | `private static double wageTaxOnRows(HouseholdAccounts households)` |  |
| 4322 | 13 | `private static double tuitionGrantAt(Game city, Function<EducationType, Double> scale)` |  |
| 4336 | 6 | `private static void assertTuitionGrant(String label, Game live, Game back, double expected)` |  |
| 4343 | 4 | `private static double[] transitSplit(Game city)` |  |
| 4348 | 3 | `private static double policyBillAsk(Game city)` |  |
| 4352 | 3 | `private static double policyBillRounding(Game city)` |  |
| 4357 | 53 | `private static Game policyDialCrossesASave(String dial, Game live, Function<Game, ?> read, Runnable move, boolean reform)` | Change one dial between presses, then compare the completed books and the next press with the live city. |
| 4411 | 17 | `private static void samePolicyBooks(String label, Game got, Game want)` |  |
| 4429 | 12 | `private static List<Double> policyAmounts(Game city)` |  |
| 4442 | 10 | `private static void samePolicyAmounts(String label, List<String> names, List<Double> got, List<Double> want)` |  |
| 4454 | 21 | `static void payrollDeductionsCrossASave()` | A policy change after the strike must leave the completed month's payroll intact through a save and its settlement. |
| 4476 | 37 | `private static void payrollDeductionCrossesASave(String dial, Game live)` |  |
| 4515 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 4520 | 84 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 4605 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 4615 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 4619 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 4627 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 4629 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 4636 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 4643 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 4649 | 3 | `static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException` |  |
| 4653 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 4672 | 15 | `static boolean nativeReservePolicy67Refusal(boolean readPaths)` | A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. |
| 4688 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 4715 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 4721 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 4745 | 39 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 4786 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 4809 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 4868 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 4878 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 4913 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 4921 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 4982 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 5014-6127)

| line | len | member | says |
|---:|---:|---|---|
| 5031 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 5102 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 5127 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 5134 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 5143 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 5173 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 5179 | 5 | `static void groundForAPlant(Game g)` |  |
| 5185 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 5190 | 4 | `static void reformed(Game g)` |  |
| 5196 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 5207 | 4 | `static void takeBack(Game g, String name)` |  |
| 5213 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 5225 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 5230 | 29 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 5265 | 18 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and the two ... |
| 5284 | 3 | `static String fuelOf(Game g)` |  |
| 5288 | 3 | `static String handBytes(Game g) throws IOException` |  |
| 5300 | 155 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 5304 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 5306 | 28 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 5339 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 5415 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 5429 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 5431 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 5437 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 5439 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 5441 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 5443 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 5449 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 5456 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 5460 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 5467 | 13 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every leaf of two saves that is not the same, but for when each was written. |
| 5482 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 5573 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 5588 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 5657 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 6056 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 6104 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 6119 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 6128-6213)

| line | len | member | says |
|---:|---:|---|---|
| 6135 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 6206 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 6214-6890)

| line | len | member | says |
|---:|---:|---|---|
| 6225 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 6325 | 33 | `static java.util.Map<String, Object> householdLines(Game g)` | The same lines Household money reads, including both flows, the plan, trades and closing marks. |
| 6359 | 10 | `static void sameHouseholdLines(String what, java.util.Map<String, Object> before, Game back)` |  |
| 6370 | 37 | `static void householdJournalCrossesASave() throws Exception` |  |
| 6408 | 59 | `static void journalRoundTrip(Game live) throws Exception` |  |
| 6468 | 7 | `static boolean sameTotals(HouseholdAccounts.Statement full, HouseholdAccounts.Statement old)` |  |
| 6482 | 86 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 6577 | 35 | `static void homePowerCrossesASave() throws Exception` | PW8: the homes' power crosses a save. |
| 6617 | 30 | `static void homePowerReadsAlike(String who, Game live, Game back)` | The homes' power as the two cities hold it: the struck and the settled bills by cell, the settlement's total and rows, and the utility's electricity revenue. |
| 6649 | 7 | `static double mapGap(java.util.Map<String, Double> a, java.util.Map<String, Double> b)` | The worst gap between two maps' figures over the cells of both (a cell one lacks reads as nothing). |
| 6667 | 75 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 6743 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 6749 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 6763 | 127 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |

### LP1: the bank's sold packages cross a save (lines 6891-7129)

| line | len | member | says |
|---:|---:|---|---|
| 6894 | 5 | `static boolean[] packageKinds(Game g)` | Which kinds of package a bank has live, by LoanPackage.Kind.ordinal(). |
| 6901 | 1 | `static boolean cents(double a, double b)` | Two sums of money the same to the cent (the books are in thousands of dollars: a cent is 1e-5). |
| 6903 | 5 | `static double sumOf(double[][] a)` |  |
| 6909 | 4 | `static boolean packageRefused(LoanPackage.Book into, LoanPackage.Book saved)` |  |
| 6919 | 10 | `static Game sellingCity(String label)` | A played city whose bank has sold packages of all three kinds to the fund and abroad (LP1; PackageCheck plays on from it): the owners' village with its households buying homes for three months; then the bank is short ... |
| 6934 | 4 | `static boolean byKind(TreasuryFund f, double[] want)` | Whether a fund's orders by kind are these, to the bit. |
| 6939 | 178 | `static void packagesCrossASave() throws Exception` |  |
| 7119 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |

### LE1: the city book's weight crosses a save (lines 7130-8118)

| line | len | member | says |
|---:|---:|---|---|
| 7146 | 4 | `static Bank.WeightRow cityRow(Bank b)` | The bank's city book as its weight table shows it. |
| 7152 | 5 | `static double cityWeightRederived(Game g)` | The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. |
| 7162 | 14 | `static void feesUnpaidCrossesASave()` | HL2 (REV-HL2 r2): the budget's line for the fees nobody paid (NationalAccounts.getFeesUnpaid()) is the government block's 59th entry. |
| 7184 | 69 | `static void cityWeightCrossesASave()` | LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at e... |
| 7261 | 83 | `static boolean creditRulesSave() throws Exception` | HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump): every dial moved, saved to the autosave slot and loaded into another city; a save... |
| 7346 | 6 | `static boolean movedTo(Game city, double[] values)` | Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). |
| 7354 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 7359 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 7379 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 7391 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 7408 | 348 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 7758 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 7766 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 7775 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 7870 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 7879 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7886 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7892 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 7936 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 8098 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 8110 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

