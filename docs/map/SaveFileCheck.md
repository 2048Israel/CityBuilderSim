# SaveFileCheck.java - 6,704 lines · 95 methods · 10 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (321), [GameFiles](GameFiles.md) (109), [Founding](Founding.md) (54), [GameVersion](GameVersion.md) (43), [ForeignAccounts](ForeignAccounts.md) (41), [CityLand](CityLand.md) (40), [Bank](Bank.md) (40), [HomeMarketCheck](HomeMarketCheck.md) (39), [Sectors](Sectors.md) (38), [DataSave](DataSave.md) (35), [Household](Household.md) (33), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [HouseholdBalance](HouseholdBalance.md) (26), [Exchange](Exchange.md) (24), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [TreasuryFund](TreasuryFund.md) (21), [ParkingCheck](ParkingCheck.md) (21), [Nations](Nations.md) (19), [Equity](Equity.md) (19), [MoneyAudit](MoneyAudit.md) (16), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [PayTier](PayTier.md) (14), [World](World.md) (14), [Good](Good.md) (13), [BuildingManager](BuildingManager.md) (12), [PriceLevel](PriceLevel.md) (12), [OldMetal](OldMetal.md) (12)... and 114 more

**Used by (17):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [ReadPathCheck](ReadPathCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 217 | · 1. where it goes |
| 265 | · 2. writing safely |
| 298 | · 3. a write that cannot possibly work |
| 325 | · 4. the old folder |
| 358 | · 5. it never overwrites a newer save |
| 393 | · 6. a real round trip |
| 656 | · 7. construction survives a save |
| 784 | · 7b. the warning survives a save |
| 868 | · 8. a save with nothing else built |
| 892 | · 8b. a stack emptied keeps its place (0.7.103) |
| 922 | · 9. the headline income does not move |
| 962 | · 10. the whole figure, to the cent |
| 1141 | · 11. a city that is still MOVING |
| 1252 | · 12. a city that OWES money |
| 1360 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1464 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2689 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2728 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3081 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3119 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3465 | · the oldest format this build loads (0.7.108) |
| 4120 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 5227 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 5313 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 5735 | LE1: the city book's weight crosses a save |
| 6527 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 6596 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 4135 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 4404 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 4435 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 5215 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |
| 5490 | `SaveFileCheck.FRW1_DUST_MONTHS` | `12` | The most months FRW1's village plays on past its four billings for one whose rent halves carry subtraction dust (MED2: m23 carried none on its path). |
| 5738 | `SaveFileCheck.CITY_WEIGHT_SEED` | `22` | The seed of the city the weight is caused in (WholesaleFundingCheck's), on the Random path. |
| 5744 | `SaveFileCheck.CITY_WEIGHT_BORROW` | `1200` | ...the par of each of its three Term bonds, in thousands... |
| 5746 | `SaveFileCheck.CITY_WEIGHT_YEARS` | `{ 30, 10, 5 }, CITY_WEIGHT_MONTHS = { 12, 20, 28 }` | ...their terms in years, and the month each is sold in: pieces of three maturities in the bank's book. |
| 5748 | `SaveFileCheck.CITY_WEIGHT_LAST_MONTH` | `120` | ...and the last month the city plays looking for a month the desk bought onto that book. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 6458 | `static int fails` |  |
| 6459 | `static PrintStream out` |  |
| 6460 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 6677 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 35 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 40 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 52 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 63 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 68 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 80 | 99 | `static Game controlledFundWithdrawal(GameFiles files) throws IOException` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 180 | 3439 | `public static void main(String[] args) throws Exception` |  |
| 3621 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 3626 | 84 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 3711 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 3721 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 3725 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 3733 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 3735 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 3742 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 3749 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 3755 | 3 | `static byte[] nativeReservePolicyBoundaryBytes(String name) throws IOException` |  |
| 3759 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 3778 | 15 | `static boolean nativeReservePolicy67Refusal(boolean readPaths)` | A native format-67 pair keeps the old CHOSEN ordinal and is refused before either load path applies it. |
| 3794 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 3821 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 3827 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 3851 | 39 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 3892 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 3915 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 3974 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 3984 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 4019 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 4027 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 4088 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 4120-5226)

| line | len | member | says |
|---:|---:|---|---|
| 4137 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 4208 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 4233 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 4240 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 4249 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 4279 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 4285 | 5 | `static void groundForAPlant(Game g)` |  |
| 4291 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 4296 | 4 | `static void reformed(Game g)` |  |
| 4302 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 4313 | 4 | `static void takeBack(Game g, String name)` |  |
| 4319 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 4331 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 4336 | 29 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 4371 | 14 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and the two ... |
| 4386 | 3 | `static String fuelOf(Game g)` |  |
| 4390 | 3 | `static String handBytes(Game g) throws IOException` |  |
| 4402 | 152 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 4406 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 4408 | 25 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 4438 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 4514 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 4528 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 4530 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 4536 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 4538 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 4540 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 4542 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4548 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4555 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 4559 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 4566 | 13 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every leaf of two saves that is not the same, but for when each was written. |
| 4581 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 4672 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 4687 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 4756 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 5155 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 5203 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 5218 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 5227-5312)

| line | len | member | says |
|---:|---:|---|---|
| 5234 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 5305 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 5313-5734)

| line | len | member | says |
|---:|---:|---|---|
| 5324 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 5428 | 60 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 5499 | 75 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 5575 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 5581 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 5595 | 127 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |
| 5724 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |

### LE1: the city book's weight crosses a save (lines 5735-6704)

| line | len | member | says |
|---:|---:|---|---|
| 5751 | 4 | `static Bank.WeightRow cityRow(Bank b)` | The bank's city book as its weight table shows it. |
| 5757 | 5 | `static double cityWeightRederived(Game g)` | The city book weighed paper by paper at each piece's months left, as Game.refreshBank() weighs it. |
| 5770 | 69 | `static void cityWeightCrossesASave()` | LE1 (the orchestrator's, from LQ2's ReloadCheck): the desk's trades after the month's last refreshBank() reweigh the city book in proportion (Bank.addToCityBook()), the load's refresh re-derived it paper by paper at e... |
| 5847 | 83 | `static boolean creditRulesSave() throws Exception` | HO4: the city's lending rules (CreditRules) cross the real writer and loader on a scratch folder, on the current save format (no bump): every dial moved, saved to the autosave slot and loaded into another city; a save... |
| 5932 | 6 | `static boolean movedTo(Game city, double[] values)` | Sets every lending rule of a city to the values given, and says whether it now reads them (the fixture's precondition). |
| 5940 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 5945 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 5965 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 5977 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 5994 | 348 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 6344 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 6352 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 6361 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 6456 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 6465 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 6472 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 6478 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 6522 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 6684 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 6696 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

