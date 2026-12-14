# SaveFileCheck.java - 7,446 lines · 120 methods · 12 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (367), [GameFiles](GameFiles.md) (113), [Founding](Founding.md) (55), [LoanPackage](LoanPackage.md) (53), [TaxPolicy](TaxPolicy.md) (48), [ForeignAccounts](ForeignAccounts.md) (48), [Sectors](Sectors.md) (47), [GameVersion](GameVersion.md) (47), [HomeMarketCheck](HomeMarketCheck.md) (44), [Bank](Bank.md) (43), [CityLand](CityLand.md) (40), [DataSave](DataSave.md) (35), [Household](Household.md) (34), [TreasuryFund](TreasuryFund.md) (33), [ParkingCheck](ParkingCheck.md) (28), [HouseholdBalance](HouseholdBalance.md) (27), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Exchange](Exchange.md) (24), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [Nations](Nations.md) (19), [Equity](Equity.md) (19), [MoneyAudit](MoneyAudit.md) (17), [PriceLevel](PriceLevel.md) (15), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [PayTier](PayTier.md) (14), [AgeBand](AgeBand.md) (14), [World](World.md) (14)... and 129 more

**Used by (19):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [FirstHourCheck](FirstHourCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PackageCheck](PackageCheck.md), [ReadPathCheck](ReadPathCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 225 | · 1. where it goes |
| 273 | · 2. writing safely |
| 306 | · 3. a write that cannot possibly work |
| 333 | · 4. the old folder |
| 366 | · 5. it never overwrites a newer save |
| 401 | · 6. a real round trip |
| 664 | · 7. construction survives a save |
| 792 | · 7b. the warning survives a save |
| 876 | · 8. a save with nothing else built |
| 900 | · 8b. a stack emptied keeps its place (0.7.103) |
| 930 | · 9. the headline income does not move |
| 970 | · 10. the whole figure, to the cent |
| 1149 | · 11. a city that is still MOVING |
| 1260 | · 12. a city that OWES money |
| 1368 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1472 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2734 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2773 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3134 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3172 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3524 | · the oldest format this build loads (0.7.108) |
| 4526 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 5635 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 5721 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 6219 | LP1: the bank's sold packages cross a save |
| 6458 | LE1: the city book's weight crosses a save |
| 7269 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 7338 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 37 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 4541 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 4810 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 4843 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 5623 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |
| 5942 | `SaveFileCheck.HOME_POWER_GAP` | `MoneyAudit.CENT` | The most one figure of the loaded city's power may differ from the live city's: a cent (MoneyAudit's), the unit the money is kept to. |
| 5986 | `SaveFileCheck.FRW1_DUST_MONTHS` | `12` | The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). |
| 6259 | `SaveFileCheck.BY_KIND` | `{ 3, 5, 7 }` | LP4: the orders of each kind the city that saves has standing (thousands), insured, uninsured and cards: each more than a month of its kind sells here. |
| 6461 | `SaveFileCheck.CITY_WEIGHT_SEED` | `22` | The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. |
| 6467 | `SaveFileCheck.CITY_WEIGHT_BORROW` | `1200` | ...the par of each of its three Term bonds, in thousands... |
| 6469 | `SaveFileCheck.CITY_WEIGHT_YEARS` | `{ 30, 10, 5 }, CITY_WEIGHT_MONTHS = { 12, 20, 28 }` | ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. |
| 6471 | `SaveFileCheck.CITY_WEIGHT_LAST_MONTH` | `120` | ...and the last month the city plays looking for a month the desk bought onto that book. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 34 | `static int fails` |  |
| 7200 | `static int fails` |  |
| 7201 | `static PrintStream out` |  |
| 7202 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 32 | 7415 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 39 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 44 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 56 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 67 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 72 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 84 | 99 | `static Game controlledFundWithdrawal(GameFiles files) throws IOException` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 184 | 3494 | `public static void main(String[] args) throws Exception` |  |
| 3679 | 146 | `private static void monthlyPolicyCrossesASave(Game live, Game college) throws IOException` |  |
| 3826 | 5 | `private static boolean payingTransitWithRoom(Game city)` |  |
| 3832 | 14 | `private static void savedTransitFares(Game live, double paid, double chargedDial, double freeRiders) throws IOException` |  |
| 3847 | 13 | `private static double tuitionGrantAt(Game city, Function<EducationType, Double> scale)` |  |
| 3861 | 6 | `private static void assertTuitionGrant(String label, Game live, Game back, double expected)` |  |
| 3868 | 4 | `private static Game taxDialCrossesASave(String dial, Game live, Function<TaxPolicy, ?> read, Consumer<TaxPolicy> move)` |  |
| 3873 | 4 | `private static double[] transitSplit(Game city)` |  |
| 3878 | 3 | `private static double policyBillAsk(Game city)` |  |
| 3883 | 42 | `private static Game policyDialCrossesASave(String dial, Game live, Function<Game, ?> read, Runnable move)` | Change one dial between presses, then compare the completed books and the next press with the live city. |
| 3926 | 14 | `private static void samePolicyBooks(String label, Game got, Game want)` |  |
| 3941 | 12 | `private static List<Double> policyAmounts(Game city)` |  |
| 3954 | 10 | `private static void samePolicyAmounts(String label, List<String> names, List<Double> got, List<Double> want)` |  |
| 3966 | 21 | `static void payrollDeductionsCrossASave()` | A policy change after the strike must leave the completed month's payroll intact through a save and its settlement. |
| 3988 | 37 | `private static void payrollDeductionCrossesASave(String dial, Game live)` |  |
| 4027 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 4032 | 84 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 4117 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 4127 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 4131 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 4139 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 4141 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 4148 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 4155 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 4161 | 3 | `static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException` |  |
| 4165 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 4184 | 15 | `static boolean nativeReservePolicy67Refusal(boolean readPaths)` | A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. |
| 4200 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 4227 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 4233 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 4257 | 39 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 4298 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 4321 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 4380 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 4390 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 4425 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 4433 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 4494 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 4526-5634)

| line | len | member | says |
|---:|---:|---|---|
| 4543 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 4614 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 4639 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 4646 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 4655 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 4685 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 4691 | 5 | `static void groundForAPlant(Game g)` |  |
| 4697 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 4702 | 4 | `static void reformed(Game g)` |  |
| 4708 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 4719 | 4 | `static void takeBack(Game g, String name)` |  |
| 4725 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 4737 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 4742 | 29 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 4777 | 14 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and the two ... |
| 4792 | 3 | `static String fuelOf(Game g)` |  |
| 4796 | 3 | `static String handBytes(Game g) throws IOException` |  |
| 4808 | 154 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 4812 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 4814 | 27 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 4846 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 4922 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 4936 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 4938 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 4944 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 4946 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 4948 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 4950 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4956 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4963 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 4967 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 4974 | 13 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every leaf of two saves that is not the same, but for when each was written. |
| 4989 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 5080 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 5095 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 5164 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 5563 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 5611 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 5626 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 5635-5720)

| line | len | member | says |
|---:|---:|---|---|
| 5642 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 5713 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 5721-6218)

| line | len | member | says |
|---:|---:|---|---|
| 5732 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 5836 | 60 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 5905 | 35 | `static void homePowerCrossesASave() throws Exception` | PW8: the homes' power crosses a save. |
| 5945 | 30 | `static void homePowerReadsAlike(String who, Game live, Game back)` | The homes' power as the two cities hold it: the struck and the settled bills by cell, the settlement's total and rows, and the utility's electricity revenue. |
| 5977 | 7 | `static double mapGap(java.util.Map<String, Double> a, java.util.Map<String, Double> b)` | The worst gap between two maps' figures over the cells of both (a cell one lacks reads as nothing). |
| 5995 | 75 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 6071 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 6077 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 6091 | 127 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |

### LP1: the bank's sold packages cross a save (lines 6219-6457)

| line | len | member | says |
|---:|---:|---|---|
| 6222 | 5 | `static boolean[] packageKinds(Game g)` | Which kinds of package a bank has live, by LoanPackage.Kind.ordinal(). |
| 6229 | 1 | `static boolean cents(double a, double b)` | Two sums of money the same to the cent (the books are in thousands of dollars: a cent is 1e-5). |
| 6231 | 5 | `static double sumOf(double[][] a)` |  |
| 6237 | 4 | `static boolean packageRefused(LoanPackage.Book into, LoanPackage.Book saved)` |  |
| 6247 | 10 | `static Game sellingCity(String label)` | A played city whose bank has sold packages of all three kinds to the fund and abroad (LP1; PackageCheck plays on from it): the owners' village with its households buying homes for three months; then the bank is short ... |
| 6262 | 4 | `static boolean byKind(TreasuryFund f, double[] want)` | Whether a fund's orders by kind are these, to the bit. |
| 6267 | 178 | `static void packagesCrossASave() throws Exception` |  |
| 6447 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |

### LE1: the city book's weight crosses a save (lines 6458-7446)

| line | len | member | says |
|---:|---:|---|---|
| 6474 | 4 | `static Bank.WeightRow cityRow(Bank b)` | The bank's city book as its weight table shows it. |
| 6480 | 5 | `static double cityWeightRederived(Game g)` | The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. |
| 6490 | 14 | `static void feesUnpaidCrossesASave()` | HL2 (REV-HL2 r2): the budget's line for the fees nobody paid (NationalAccounts.getFeesUnpaid()) is the government block's 59th entry. |
| 6512 | 69 | `static void cityWeightCrossesASave()` | LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at e... |
| 6589 | 83 | `static boolean creditRulesSave() throws Exception` | HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump): every dial moved, saved to the autosave slot and loaded into another city; a save... |
| 6674 | 6 | `static boolean movedTo(Game city, double[] values)` | Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). |
| 6682 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 6687 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 6707 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 6719 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 6736 | 348 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 7086 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 7094 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 7103 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 7198 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 7207 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7214 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7220 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 7264 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 7426 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 7438 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

