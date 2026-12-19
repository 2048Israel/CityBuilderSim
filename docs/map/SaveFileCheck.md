# SaveFileCheck.java - 8,448 lines · 160 methods · 13 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (437), [GameFiles](GameFiles.md) (142), [ForeignAccounts](ForeignAccounts.md) (62), [TaxPolicy](TaxPolicy.md) (57), [Founding](Founding.md) (55), [GameVersion](GameVersion.md) (54), [LoanPackage](LoanPackage.md) (53), [Sectors](Sectors.md) (48), [DataSave](DataSave.md) (44), [HomeMarketCheck](HomeMarketCheck.md) (44), [Bank](Bank.md) (43), [Household](Household.md) (42), [CityLand](CityLand.md) (40), [TreasuryFund](TreasuryFund.md) (38), [HouseholdBalance](HouseholdBalance.md) (28), [ParkingCheck](ParkingCheck.md) (28), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Exchange](Exchange.md) (24), [Zoning](Zoning.md) (23), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [Nations](Nations.md) (19), [Equity](Equity.md) (19), [LandManager](LandManager.md) (17), [HistorySave](HistorySave.md) (17), [MoneyAudit](MoneyAudit.md) (17), [HouseholdAccounts](HouseholdAccounts.md) (16), [EconomyManager](EconomyManager.md) (15), [NationalAccounts](NationalAccounts.md) (15)... and 148 more

**Used by (24):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [FirstHourCheck](FirstHourCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PackageCheck](PackageCheck.md), [PolicySaveInventory](PolicySaveInventory.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 239 | · 1. where it goes |
| 287 | · 2. writing safely |
| 320 | · 3. a write that cannot possibly work |
| 347 | · 4. the old folder |
| 380 | · 5. it never overwrites a newer save |
| 415 | · 6. a real round trip |
| 684 | · 7. construction survives a save |
| 812 | · 7b. the warning survives a save |
| 896 | · 8. a save with nothing else built |
| 920 | · 8b. a stack emptied keeps its place (0.7.103) |
| 950 | · 9. the headline income does not move |
| 990 | · 10. the whole figure, to the cent |
| 1169 | · 11. a city that is still MOVING |
| 1280 | · 12. a city that OWES money |
| 1396 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1500 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2769 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2808 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3173 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3211 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3563 | · the oldest format this build loads (0.7.108) |
| 5096 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 6450 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 6536 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 7207 | LP1: the bank's sold packages cross a save |
| 7443 | LE1: the city book's weight crosses a save |
| 8271 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 8340 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Enum constants

| line | constant | says |
|---:|---|---|
| 4160 | `SaveFileCheck.PolicyDial.FARE` |  |
| 4160 | `SaveFileCheck.PolicyDial.RESEARCH_GRANT` |  |
| 4160 | `SaveFileCheck.PolicyDial.RESEARCH_PRIZE` |  |
| 4160 | `SaveFileCheck.PolicyDial.WAGE_TAX` |  |
| 4160 | `SaveFileCheck.PolicyDial.WAGE_TAX_ZERO` |  |
| 4160 | `SaveFileCheck.PolicyDial.COMBINED_TAX` |  |
| 4160 | `SaveFileCheck.PolicyDial.PROFIT_TAX` |  |
| 4160 | `SaveFileCheck.PolicyDial.SALES_TAX` |  |
| 4160 | `SaveFileCheck.PolicyDial.PROPERTY_TAX` |  |
| 4161 | `SaveFileCheck.PolicyDial.WAGE_OFFSET` |  |
| 4161 | `SaveFileCheck.PolicyDial.PROFIT_OFFSET` |  |
| 4161 | `SaveFileCheck.PolicyDial.SALES_OFFSET` |  |
| 4161 | `SaveFileCheck.PolicyDial.PROPERTY_OFFSET` |  |
| 4161 | `SaveFileCheck.PolicyDial.FARMLAND_RELIEF` |  |
| 4161 | `SaveFileCheck.PolicyDial.CPP` |  |
| 4161 | `SaveFileCheck.PolicyDial.PENSION` |  |
| 4161 | `SaveFileCheck.PolicyDial.EI_PREMIUM` |  |
| 4162 | `SaveFileCheck.PolicyDial.EI_BENEFIT` |  |
| 4162 | `SaveFileCheck.PolicyDial.HEALTH_PREMIUM` |  |
| 4162 | `SaveFileCheck.PolicyDial.HEALTH_FEE` |  |
| 4162 | `SaveFileCheck.PolicyDial.CARE_FEE_WAIVER` |  |
| 4162 | `SaveFileCheck.PolicyDial.FOOD_ASSISTANCE` |  |
| 4162 | `SaveFileCheck.PolicyDial.FUEL_DUTY` |  |
| 4162 | `SaveFileCheck.PolicyDial.PORT_DUES` |  |
| 4163 | `SaveFileCheck.PolicyDial.CAPITAL_GAINS_INCLUSION` |  |
| 4163 | `SaveFileCheck.PolicyDial.STUDENT_GRANT_BASIS` |  |
| 4163 | `SaveFileCheck.PolicyDial.STUDENT_GRANT_AMOUNT` |  |
| 4163 | `SaveFileCheck.PolicyDial.STUDENT_LOAN_RATE` |  |
| 4164 | `SaveFileCheck.PolicyDial.COLLEGE_TUITION` |  |
| 4164 | `SaveFileCheck.PolicyDial.ALL_TUITION` |  |
| 4164 | `SaveFileCheck.PolicyDial.TUITION_SUBSIDY` |  |
| 4164 | `SaveFileCheck.PolicyDial.SECTOR_SUPPORT` |  |
| 4164 | `SaveFileCheck.PolicyDial.MINIMUM_WAGE` |  |
| 4164 | `SaveFileCheck.PolicyDial.WAGE_FLOOR_INDEX` |  |
| 4165 | `SaveFileCheck.PolicyDial.WAGE_FLOOR_ADJUSTMENT` |  |
| 4165 | `SaveFileCheck.PolicyDial.FUND_PAY_IN` |  |
| 4165 | `SaveFileCheck.PolicyDial.FUND_DRAW` |  |
| 4165 | `SaveFileCheck.PolicyDial.FUND_DRAW_RULE` |  |
| 4165 | `SaveFileCheck.PolicyDial.POLICY_RATE` |  |
| 4165 | `SaveFileCheck.PolicyDial.CENTRAL_BANK_HOLDINGS` |  |
| 4166 | `SaveFileCheck.PolicyDial.CENTRAL_BANK_ADVANCES` |  |
| 4167 | `SaveFileCheck.PolicyDial.WAGE_TIE_SHARE` |  |
| 4167 | `SaveFileCheck.PolicyDial.AUTOPILOT` |  |
| 4167 | `SaveFileCheck.PolicyDial.INFLATION_TARGET` |  |
| 4167 | `SaveFileCheck.PolicyDial.STRICTNESS` |  |
| 4167 | `SaveFileCheck.PolicyDial.POLICY_AIM` |  |
| 4167 | `SaveFileCheck.PolicyDial.ROLLOVER_MODE` |  |
| 4167 | `SaveFileCheck.PolicyDial.ROLLOVER_CAP` |  |
| 4168 | `SaveFileCheck.PolicyDial.RESCUE_MODE` |  |
| 4168 | `SaveFileCheck.PolicyDial.CURRENCY_REGIME` |  |
| 4168 | `SaveFileCheck.PolicyDial.BAND_CENTRE` |  |
| 4168 | `SaveFileCheck.PolicyDial.BAND_CRAWL` |  |
| 4168 | `SaveFileCheck.PolicyDial.BAND_WIDTH` |  |
| 4168 | `SaveFileCheck.PolicyDial.EDGE_PAYER` |  |
| 4168 | `SaveFileCheck.PolicyDial.RESERVE_MIX` |  |
| 4169 | `SaveFileCheck.PolicyDial.RESERVE_SHARES` |  |
| 4169 | `SaveFileCheck.PolicyDial.VAULT_FLOOR_MONTHS` |  |
| 4169 | `SaveFileCheck.PolicyDial.VAULT_FLOOR_SHARE` |  |
| 4169 | `SaveFileCheck.PolicyDial.PEG_ANCHOR` |  |
| 4169 | `SaveFileCheck.PolicyDial.PEG_PARITY` |  |
| 4169 | `SaveFileCheck.PolicyDial.PEG_SPREAD` |  |
| 4170 | `SaveFileCheck.PolicyDial.MINT_PRICE` |  |
| 4170 | `SaveFileCheck.PolicyDial.LAND_PAYMENT_SOURCE` |  |
| 4170 | `SaveFileCheck.PolicyDial.ZONE_SIZE` |  |
| 4170 | `SaveFileCheck.PolicyDial.ZONE_PRICE` |  |
| 4170 | `SaveFileCheck.PolicyDial.FARMLAND_RESERVE` |  |
| 4170 | `SaveFileCheck.PolicyDial.ZONE_SIZE_UNIT` |  |
| 4170 | `SaveFileCheck.PolicyDial.ZONE_REMOVAL` |  |
| 4171 | `SaveFileCheck.PolicyDial.FOREST_KEPT` |  |
| 4171 | `SaveFileCheck.PolicyDial.FOREST_PROTECTED` |  |
| 4171 | `SaveFileCheck.PolicyDial.BUILD_SLACK` |  |
| 4171 | `SaveFileCheck.PolicyDial.BUILD_DEBT_LIMIT` |  |
| 4171 | `SaveFileCheck.PolicyDial.BUILD_FROM_CASH` |  |
| 4171 | `SaveFileCheck.PolicyDial.BUILD_CAP` |  |
| 4171 | `SaveFileCheck.PolicyDial.AUTO_BUILD` |  |
| 4172 | `SaveFileCheck.PolicyDial.OIL_RESERVE_FILL` |  |
| 4172 | `SaveFileCheck.PolicyDial.OIL_RESERVE_RELEASE` |  |
| 4172 | `SaveFileCheck.PolicyDial.CURRENCY_REFORM` |  |
| 4173 | `SaveFileCheck.PolicyDial.RESEARCH_GRANT_KEYS` |  |
| 4173 | `SaveFileCheck.PolicyDial.RESEARCH_PRIZE_KEYS` |  |
| 4173 | `SaveFileCheck.PolicyDial.WAGE_OFFSET_KEYS` |  |
| 4173 | `SaveFileCheck.PolicyDial.PROFIT_OFFSET_KEYS` |  |
| 4173 | `SaveFileCheck.PolicyDial.SALES_OFFSET_KEYS` |  |
| 4174 | `SaveFileCheck.PolicyDial.PROPERTY_OFFSET_KEYS` |  |
| 4174 | `SaveFileCheck.PolicyDial.SCHOOL_TUITION_KEYS` |  |
| 4174 | `SaveFileCheck.PolicyDial.SECTOR_SUPPORT_KEYS` |  |
| 4174 | `SaveFileCheck.PolicyDial.ZONE_SIZE_KEYS` |  |
| 4174 | `SaveFileCheck.PolicyDial.ZONE_PRICE_KEYS` |  |
| 4175 | `SaveFileCheck.PolicyDial.ZONE_UNIT_KEYS` |  |
| 4175 | `SaveFileCheck.PolicyDial.ZONE_REMOVAL_KEYS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 5111 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 5381 | `SaveFileCheck.branchSources` | `new java.util.WeakHashMap<>()` |  |
| 5550 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 5588 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 6438 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |
| 6933 | `SaveFileCheck.HOME_POWER_GAP` | `MoneyAudit.CENT` | The most one figure of the loaded city's power may differ from the live city's: a cent (MoneyAudit's), the unit the money is kept to. |
| 6977 | `SaveFileCheck.FRW1_DUST_MONTHS` | `12` | The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). |
| 7247 | `SaveFileCheck.BY_KIND` | `{ 3, 5, 7 }` | LP4: the orders of each kind the city that saves has standing (thousands), insured, uninsured and cards: each more than a month of its kind sells here. |
| 7446 | `SaveFileCheck.CITY_WEIGHT_SEED` | `22` | The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. |
| 7451 | `SaveFileCheck.CITY_WEIGHT_BORROW` | `400` | Each auction's requested face in thousands. |
| 7453 | `SaveFileCheck.CITY_WEIGHT_YEARS` | `{ 30, 5, 2 }, CITY_WEIGHT_MONTHS = { 12, 20, 28 }` | ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. |
| 7455 | `SaveFileCheck.CITY_WEIGHT_LAST_MONTH` | `60` | ...and the last month the city plays looking for a month the desk bought onto that book. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `static int fails` |  |
| 4189 | `private final LinkedHashSet<Enum<?>> remaining` |  |
| 4813 | `private static NativeRefusalCity nativeRefusalCity` |  |
| 8202 | `static int fails` |  |
| 8203 | `static PrintStream out` |  |
| 8204 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 8412 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 44 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 49 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 61 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 72 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 77 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 89 | 107 | `static Game controlledFundWithdrawal(GameFiles files) throws IOException` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 197 | 3525 | `public static void main(String[] args) throws Exception` |  |
| 3723 | 164 | `private static void monthlyPolicyCrossesASave(Game live, Game college) throws IOException` |  |
| 3888 | 35 | `private static void indexedPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3924 | 11 | `private static void indexedSchoolPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3936 | 32 | `private static void indexedZonePoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 3970 | 45 | `private static void otherBudgetPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4016 | 3 | `private static double otherDialValue(double current, double min, double max, double step)` |  |
| 4020 | 48 | `private static void currencyPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4069 | 50 | `private static void constructionPoliciesCrossASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4120 | 21 | `private static void currencyReformCrossesASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4143 | 14 | `private static Game policySaveBranch(Game source, String label) throws IOException` | Leave the preceding city and its slot alone while a group takes its own path. |
| 4159 | 27 | **type** `enum PolicyDial` | Replay cases matched to their saved keys and slots by PolicySaveInventory. |
| 4177 | 8 | `String label()` _(in SaveFileCheck.PolicyDial)_ |  |
| 4188 | 90 | **type** `private static final class PolicySaveSweep` | A removed call is a failure even when every remaining replay matches. |
| 4191 | 6 | `PolicySaveSweep()` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4198 | 4 | `Game taxDialCrossesASave(PolicyDial dial, Game live, Function<TaxPolicy, ?> read, Consumer<TaxPolicy> move)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4203 | 8 | `Game policyDialCrossesASave(Enum<?> dial, Game live, Function<Game, ?> read, Runnable move)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4212 | 18 | `<K, V> Game indexedDialCrossesASave(PolicyDial dial, Game live, List<K> keys, BiFunction<Game, K, V> read, BiConsumer<K, V> set...` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4231 | 29 | `void sectorSupportKeysCrossASave(Game city)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4261 | 3 | `private void recordReplay(Enum<?> dial, String label, int before)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4265 | 12 | `void complete(DataSave saved)` _(in SaveFileCheck.PolicySaveSweep)_ |  |
| 4279 | 5 | `private static boolean payingTransitWithRoom(Game city)` |  |
| 4285 | 49 | `private static void savedTransitFares(Game live, double paid, double chargedDial, double[] pricedMarket) throws IOException` |  |
| 4335 | 23 | `private static void zeroWageTaxCrossesASave(PolicySaveSweep sweep, Game source) throws IOException` |  |
| 4359 | 6 | `private static void settledWageTax(String label, Game city, double levy)` |  |
| 4366 | 5 | `private static double wageTaxOnRows(HouseholdAccounts households)` |  |
| 4372 | 13 | `private static double tuitionGrantAt(Game city, Function<EducationType, Double> scale)` |  |
| 4386 | 6 | `private static void assertTuitionGrant(String label, Game live, Game back, double expected)` |  |
| 4393 | 4 | `private static double[] transitSplit(Game city)` |  |
| 4398 | 3 | `private static double policyBillAsk(Game city)` |  |
| 4402 | 3 | `private static double policyBillRounding(Game city)` |  |
| 4407 | 62 | `private static Game policyDialCrossesASave(String dial, Game live, Function<Game, ?> read, Runnable move, boolean reform)` | Change one dial between presses, then compare the completed books and the next press with the live city. |
| 4470 | 17 | `private static void samePolicyBooks(String label, Game got, Game want)` |  |
| 4488 | 12 | `private static List<Double> policyAmounts(Game city)` |  |
| 4501 | 10 | `private static void samePolicyAmounts(String label, List<String> names, List<Double> got, List<Double> want)` |  |
| 4513 | 21 | `static void payrollDeductionsCrossASave()` | A policy change after the strike must leave the completed month's payroll intact through a save and its settlement. |
| 4535 | 37 | `private static void payrollDeductionCrossesASave(String dial, Game live)` |  |
| 4574 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 4579 | 85 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 4665 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 4675 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 4679 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 4687 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 4689 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 4696 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 4703 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 4709 | 3 | `static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException` |  |
| 4714 | 6 | `static byte[] syntheticBoundaryHeaderBytes(String citySaved)` | Synthetic header guard fixture only: the scratch city's schema is never presented as a native older save. |
| 4721 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 4740 | 15 | `static boolean nativeReservePolicy67Refusal(boolean readPaths)` | A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. |
| 4756 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 4783 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 4789 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 4812 | 1 | **type** `private record NativeRefusalCity(GameFiles files, Game running)` |  |
| 4816 | 12 | `private static NativeRefusalCity nativeRefusalCity() throws Exception` | Every refusal must leave the same played city intact; founding its identical nineteen months per old format proved nothing extra. |
| 4830 | 36 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 4868 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 4891 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 4950 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 4960 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 4995 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 5003 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 5064 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 5096-6449)

| line | len | member | says |
|---:|---:|---|---|
| 5113 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 5184 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 5209 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 5216 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 5225 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 5255 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 5261 | 5 | `static void groundForAPlant(Game g)` |  |
| 5267 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 5272 | 4 | `static void reformed(Game g)` |  |
| 5278 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 5289 | 4 | `static void takeBack(Game g, String name)` |  |
| 5295 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 5307 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 5312 | 30 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 5348 | 20 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and every se... |
| 5369 | 3 | `static String fuelOf(Game g)` |  |
| 5373 | 5 | `static String handBytes(Game g) throws IOException` |  |
| 5380 | 1 | **type** `private record ContinuationSource(SavedTimeline.Loaded loaded, boolean requiresOrigin, String origin, java....` | Capture the actual source generation and immutable files independently of its production write session. |
| 5383 | 9 | `private static java.util.Map<Path, String> continuationOrigins(GameFiles files) throws IOException` |  |
| 5393 | 10 | `static boolean childOf(SavedTimeline.Context parent, SavedTimeline.Context child)` |  |
| 5404 | 3 | `static boolean loadedChild(SavedTimeline.Loaded parent, DataSave child)` |  |
| 5408 | 8 | `static java.util.Map<Path, String> immutableSaveArchives(GameFiles files) throws IOException` |  |
| 5417 | 13 | `static void rememberBranchSource(Game game, int slot) throws IOException` |  |
| 5432 | 78 | `static boolean writtenContinuationPair(Game written, int slot)` | Every loaded sitting stamps an exact child; genuine adoption/repair alone requires a new full origin. |
| 5512 | 7 | `private static boolean sameOwnedHistory(HistorySave first, HistorySave second)` | The origin and current pair may have different write tokens; their ownership and every history figure must agree. |
| 5520 | 9 | `private static boolean sameHistoryObservations(HistorySave first, HistorySave second)` |  |
| 5531 | 8 | `static boolean writeContinuationPair(Game loaded, int sourceSlot)` | Exercise the loaded continuation's first real output before its next simulated month. |
| 5548 | 159 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 5552 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 5554 | 32 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 5591 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 5667 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 5681 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 5683 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 5689 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 5691 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 5693 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 5695 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 5701 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 5708 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 5712 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 5719 | 14 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every city figure, apart from write metadata and the independent load's separately proved native continuation. |
| 5735 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 5826 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 5841 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 5884 | 18 | `static byte[] datedMapSidecar(Game city)` | A highway was laid and removed on otherwise empty ground: valid dated history absent from a canonical redraw. |
| 5904 | 4 | `static CityMap readMapSidecar(Game city, byte[] bytes)` | Validate fixture bytes through the production reader with the city's actual world, land and stamps. |
| 5910 | 15 | `static boolean droppedPendingMapDiffers(GameFiles files, int slot, byte[] dated) throws IOException` | Prove these fixtures reject losing the pending sidecar, even though a canonical map still draws successfully. |
| 5953 | 413 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 6378 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 6426 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 6441 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 6450-6535)

| line | len | member | says |
|---:|---:|---|---|
| 6457 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 6528 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 6536-7206)

| line | len | member | says |
|---:|---:|---|---|
| 6547 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 6647 | 33 | `static java.util.Map<String, Object> householdLines(Game g)` | The same lines Household money reads, including both flows, the plan, trades and closing marks. |
| 6681 | 10 | `static void sameHouseholdLines(String what, java.util.Map<String, Object> before, Game back)` |  |
| 6692 | 37 | `static void householdJournalCrossesASave() throws Exception` |  |
| 6730 | 59 | `static void journalRoundTrip(Game live) throws Exception` |  |
| 6790 | 7 | `static boolean sameTotals(HouseholdAccounts.Statement full, HouseholdAccounts.Statement old)` |  |
| 6804 | 83 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 6896 | 35 | `static void homePowerCrossesASave() throws Exception` | PW8: the homes' power crosses a save. |
| 6936 | 30 | `static void homePowerReadsAlike(String who, Game live, Game back)` | The homes' power as the two cities hold it: the struck and the settled bills by cell, the settlement's total and rows, and the utility's electricity revenue. |
| 6968 | 7 | `static double mapGap(java.util.Map<String, Double> a, java.util.Map<String, Double> b)` | The worst gap between two maps' figures over the cells of both (a cell one lacks reads as nothing). |
| 6986 | 75 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 7062 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 7068 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 7082 | 124 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |

### LP1: the bank's sold packages cross a save (lines 7207-7442)

| line | len | member | says |
|---:|---:|---|---|
| 7210 | 5 | `static boolean[] packageKinds(Game g)` | Which kinds of package a bank has live, by LoanPackage.Kind.ordinal(). |
| 7217 | 1 | `static boolean cents(double a, double b)` | Two sums of money the same to the cent (the books are in thousands of dollars: a cent is 1e-5). |
| 7219 | 5 | `static double sumOf(double[][] a)` |  |
| 7225 | 4 | `static boolean packageRefused(LoanPackage.Book into, LoanPackage.Book saved)` |  |
| 7235 | 10 | `static Game sellingCity(String label)` | A played city whose bank has sold packages of all three kinds to the fund and abroad (LP1; PackageCheck plays on from it): the owners' village with its households buying homes for three months; then the bank is short ... |
| 7250 | 4 | `static boolean byKind(TreasuryFund f, double[] want)` | Whether a fund's orders by kind are these, to the bit. |
| 7255 | 175 | `static void packagesCrossASave() throws Exception` |  |
| 7432 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |

### LE1: the city book's weight crosses a save (lines 7443-8448)

| line | len | member | says |
|---:|---:|---|---|
| 7458 | 4 | `static Bank.WeightRow cityRow(Bank b)` | The bank's city book as its weight table shows it. |
| 7464 | 5 | `static double cityWeightRederived(Game g)` | The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. |
| 7474 | 14 | `static void feesUnpaidCrossesASave()` | HL2 (REV-HL2 r2): the budget's line for the fees nobody paid (NationalAccounts.getFeesUnpaid()) is the government block's 59th entry. |
| 7496 | 75 | `static void cityWeightCrossesASave()` | LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at e... |
| 7579 | 83 | `static boolean creditRulesSave() throws Exception` | HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump): every dial moved, saved to the autosave slot and loaded into another city; a save... |
| 7664 | 6 | `static boolean movedTo(Game city, double[] values)` | Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). |
| 7672 | 10 | `static Game loadEditedNativeSave(GameFiles source, com.google.gson.JsonObject city, String label) throws IOException` | An edited native city loads from a valid slot in its own root, beside its actual history and map. |
| 7684 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 7689 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 7709 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 7721 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 7738 | 348 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 8088 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 8096 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 8105 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 8200 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 8209 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 8216 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 8222 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 8266 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 8428 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 8440 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

