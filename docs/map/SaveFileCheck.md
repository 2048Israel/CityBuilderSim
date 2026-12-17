# SaveFileCheck.java - 7,541 lines · 125 methods · 13 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (360), [GameFiles](GameFiles.md) (131), [Founding](Founding.md) (54), [LoanPackage](LoanPackage.md) (53), [ForeignAccounts](ForeignAccounts.md) (48), [GameVersion](GameVersion.md) (48), [HomeMarketCheck](HomeMarketCheck.md) (44), [Bank](Bank.md) (43), [DataSave](DataSave.md) (42), [Household](Household.md) (41), [CityLand](CityLand.md) (40), [Sectors](Sectors.md) (38), [TreasuryFund](TreasuryFund.md) (32), [HouseholdBalance](HouseholdBalance.md) (28), [ParkingCheck](ParkingCheck.md) (28), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Exchange](Exchange.md) (24), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [Nations](Nations.md) (19), [Equity](Equity.md) (19), [HistorySave](HistorySave.md) (17), [MoneyAudit](MoneyAudit.md) (17), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [PayTier](PayTier.md) (14), [AgeBand](AgeBand.md) (14), [SavedTimeline](SavedTimeline.md) (14), [World](World.md) (14)... and 135 more

**Used by (23):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [FirstHourCheck](FirstHourCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [PackageCheck](PackageCheck.md), [ReadPathCheck](ReadPathCheck.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 229 | · 1. where it goes |
| 277 | · 2. writing safely |
| 310 | · 3. a write that cannot possibly work |
| 337 | · 4. the old folder |
| 370 | · 5. it never overwrites a newer save |
| 405 | · 6. a real round trip |
| 674 | · 7. construction survives a save |
| 802 | · 7b. the warning survives a save |
| 886 | · 8. a save with nothing else built |
| 910 | · 8b. a stack emptied keeps its place (0.7.103) |
| 940 | · 9. the headline income does not move |
| 980 | · 10. the whole figure, to the cent |
| 1159 | · 11. a city that is still MOVING |
| 1270 | · 12. a city that OWES money |
| 1378 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1482 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2749 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2788 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3141 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3179 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3525 | · the oldest format this build loads (0.7.108) |
| 4197 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 5549 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 5635 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 6305 | LP1: the bank's sold packages cross a save |
| 6541 | LE1: the city book's weight crosses a save |
| 7364 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 7433 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 4212 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 4482 | `SaveFileCheck.branchSources` | `new java.util.WeakHashMap<>()` |  |
| 4651 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 4687 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 5537 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |
| 6031 | `SaveFileCheck.HOME_POWER_GAP` | `MoneyAudit.CENT` | The most one figure of the loaded city's power may differ from the live city's: a cent (MoneyAudit's), the unit the money is kept to. |
| 6075 | `SaveFileCheck.FRW1_DUST_MONTHS` | `12` | The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). |
| 6345 | `SaveFileCheck.BY_KIND` | `{ 3, 5, 7 }` | LP4: the orders of each kind the city that saves has standing (thousands), insured, uninsured and cards: each more than a month of its kind sells here. |
| 6544 | `SaveFileCheck.CITY_WEIGHT_SEED` | `22` | The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. |
| 6550 | `SaveFileCheck.CITY_WEIGHT_BORROW` | `1200` | ...the par of each of its three Term bonds, in thousands... |
| 6552 | `SaveFileCheck.CITY_WEIGHT_YEARS` | `{ 30, 10, 5 }, CITY_WEIGHT_MONTHS = { 12, 20, 28 }` | ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. |
| 6554 | `SaveFileCheck.CITY_WEIGHT_LAST_MONTH` | `120` | ...and the last month the city plays looking for a month the desk bought onto that book. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 3914 | `private static NativeRefusalCity nativeRefusalCity` |  |
| 7295 | `static int fails` |  |
| 7296 | `static PrintStream out` |  |
| 7297 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 7514 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 35 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 40 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 52 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 63 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 68 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 80 | 107 | `static Game controlledFundWithdrawal(GameFiles files) throws IOException` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 188 | 3493 | `public static void main(String[] args) throws Exception` |  |
| 3683 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 3688 | 85 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 3774 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 3784 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 3788 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 3796 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 3798 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 3805 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 3812 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 3818 | 3 | `static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException` |  |
| 3822 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 3841 | 15 | `static boolean nativeReservePolicy67Refusal(boolean readPaths)` | A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. |
| 3857 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 3884 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 3890 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 3913 | 1 | **type** `private record NativeRefusalCity(GameFiles files, Game running)` |  |
| 3917 | 12 | `private static NativeRefusalCity nativeRefusalCity() throws Exception` | Every refusal must leave the same played city intact; founding its identical nineteen months per old format proved nothing extra. |
| 3931 | 36 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 3969 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 3992 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 4051 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 4061 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 4096 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 4104 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 4165 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 4197-5548)

| line | len | member | says |
|---:|---:|---|---|
| 4214 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 4285 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 4310 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 4317 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 4326 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 4356 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 4362 | 5 | `static void groundForAPlant(Game g)` |  |
| 4368 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 4373 | 4 | `static void reformed(Game g)` |  |
| 4379 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 4390 | 4 | `static void takeBack(Game g, String name)` |  |
| 4396 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 4408 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 4413 | 30 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 4449 | 20 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and every se... |
| 4470 | 3 | `static String fuelOf(Game g)` |  |
| 4474 | 5 | `static String handBytes(Game g) throws IOException` |  |
| 4481 | 1 | **type** `private record ContinuationSource(SavedTimeline.Loaded loaded, boolean requiresOrigin, String origin, java....` | Capture the actual source generation and immutable files independently of its production write session. |
| 4484 | 9 | `private static java.util.Map<Path, String> continuationOrigins(GameFiles files) throws IOException` |  |
| 4494 | 10 | `static boolean childOf(SavedTimeline.Context parent, SavedTimeline.Context child)` |  |
| 4505 | 3 | `static boolean loadedChild(SavedTimeline.Loaded parent, DataSave child)` |  |
| 4509 | 8 | `static java.util.Map<Path, String> immutableSaveArchives(GameFiles files) throws IOException` |  |
| 4518 | 13 | `static void rememberBranchSource(Game game, int slot) throws IOException` |  |
| 4533 | 78 | `static boolean writtenContinuationPair(Game written, int slot)` | Every loaded sitting stamps an exact child; genuine adoption/repair alone requires a new full origin. |
| 4613 | 7 | `private static boolean sameOwnedHistory(HistorySave first, HistorySave second)` | The origin and current pair may have different write tokens; their ownership and every history figure must agree. |
| 4621 | 9 | `private static boolean sameHistoryObservations(HistorySave first, HistorySave second)` |  |
| 4632 | 8 | `static boolean writeContinuationPair(Game loaded, int sourceSlot)` | Exercise the loaded continuation's first real output before its next simulated month. |
| 4649 | 157 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 4653 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 4655 | 30 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 4690 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 4766 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 4780 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 4782 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 4788 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 4790 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 4792 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 4794 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4800 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4807 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 4811 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 4818 | 14 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every city figure, apart from write metadata and the independent load's separately proved native continuation. |
| 4834 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 4925 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 4940 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 4983 | 18 | `static byte[] datedMapSidecar(Game city)` | A highway was laid and removed on otherwise empty ground: valid dated history absent from a canonical redraw. |
| 5003 | 4 | `static CityMap readMapSidecar(Game city, byte[] bytes)` | Validate fixture bytes through the production reader with the city's actual world, land and stamps. |
| 5009 | 15 | `static boolean droppedPendingMapDiffers(GameFiles files, int slot, byte[] dated) throws IOException` | Prove these fixtures reject losing the pending sidecar, even though a canonical map still draws successfully. |
| 5052 | 413 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 5477 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 5525 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 5540 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 5549-5634)

| line | len | member | says |
|---:|---:|---|---|
| 5556 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 5627 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 5635-6304)

| line | len | member | says |
|---:|---:|---|---|
| 5646 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 5746 | 32 | `static java.util.Map<String, Object> householdLines(Game g)` | The same lines Household money reads, including both flows, the plan, trades and closing marks. |
| 5779 | 10 | `static void sameHouseholdLines(String what, java.util.Map<String, Object> before, Game back)` |  |
| 5790 | 37 | `static void householdJournalCrossesASave() throws Exception` |  |
| 5828 | 59 | `static void journalRoundTrip(Game live) throws Exception` |  |
| 5888 | 7 | `static boolean sameTotals(HouseholdAccounts.Statement full, HouseholdAccounts.Statement old)` |  |
| 5902 | 83 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 5994 | 35 | `static void homePowerCrossesASave() throws Exception` | PW8: the homes' power crosses a save. |
| 6034 | 30 | `static void homePowerReadsAlike(String who, Game live, Game back)` | The homes' power as the two cities hold it: the struck and the settled bills by cell, the settlement's total and rows, and the utility's electricity revenue. |
| 6066 | 7 | `static double mapGap(java.util.Map<String, Double> a, java.util.Map<String, Double> b)` | The worst gap between two maps' figures over the cells of both (a cell one lacks reads as nothing). |
| 6084 | 75 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 6160 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 6166 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 6180 | 124 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |

### LP1: the bank's sold packages cross a save (lines 6305-6540)

| line | len | member | says |
|---:|---:|---|---|
| 6308 | 5 | `static boolean[] packageKinds(Game g)` | Which kinds of package a bank has live, by LoanPackage.Kind.ordinal(). |
| 6315 | 1 | `static boolean cents(double a, double b)` | Two sums of money the same to the cent (the books are in thousands of dollars: a cent is 1e-5). |
| 6317 | 5 | `static double sumOf(double[][] a)` |  |
| 6323 | 4 | `static boolean packageRefused(LoanPackage.Book into, LoanPackage.Book saved)` |  |
| 6333 | 10 | `static Game sellingCity(String label)` | A played city whose bank has sold packages of all three kinds to the fund and abroad (LP1; PackageCheck plays on from it): the owners' village with its households buying homes for three months; then the bank is short ... |
| 6348 | 4 | `static boolean byKind(TreasuryFund f, double[] want)` | Whether a fund's orders by kind are these, to the bit. |
| 6353 | 175 | `static void packagesCrossASave() throws Exception` |  |
| 6530 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |

### LE1: the city book's weight crosses a save (lines 6541-7541)

| line | len | member | says |
|---:|---:|---|---|
| 6557 | 4 | `static Bank.WeightRow cityRow(Bank b)` | The bank's city book as its weight table shows it. |
| 6563 | 5 | `static double cityWeightRederived(Game g)` | The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. |
| 6573 | 14 | `static void feesUnpaidCrossesASave()` | HL2 (REV-HL2 r2): the budget's line for the fees nobody paid (NationalAccounts.getFeesUnpaid()) is the government block's 59th entry. |
| 6595 | 69 | `static void cityWeightCrossesASave()` | LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at e... |
| 6672 | 83 | `static boolean creditRulesSave() throws Exception` | HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump): every dial moved, saved to the autosave slot and loaded into another city; a save... |
| 6757 | 6 | `static boolean movedTo(Game city, double[] values)` | Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). |
| 6765 | 10 | `static Game loadEditedNativeSave(GameFiles source, com.google.gson.JsonObject city, String label) throws IOException` | An edited native city loads from a valid slot in its own root, beside its actual history and map. |
| 6777 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 6782 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 6802 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 6814 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 6831 | 348 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 7181 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 7189 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 7198 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 7293 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 7302 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7309 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 7315 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 7359 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 7521 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 7533 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

