# SaveFileCheck.java - 6,399 lines · 90 methods · 6 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (304), [GameFiles](GameFiles.md) (99), [Founding](Founding.md) (53), [ForeignAccounts](ForeignAccounts.md) (41), [CityLand](CityLand.md) (40), [GameVersion](GameVersion.md) (40), [Sectors](Sectors.md) (38), [HomeMarketCheck](HomeMarketCheck.md) (37), [DataSave](DataSave.md) (35), [Household](Household.md) (33), [Bank](Bank.md) (31), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [HouseholdBalance](HouseholdBalance.md) (26), [Exchange](Exchange.md) (24), [BuildingsTemplate](BuildingsTemplate.md) (22), [Migration](Migration.md) (22), [ParkingCheck](ParkingCheck.md) (21), [Equity](Equity.md) (19), [Nations](Nations.md) (18), [MoneyAudit](MoneyAudit.md) (16), [TreasuryFund](TreasuryFund.md) (15), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [PayTier](PayTier.md) (14), [World](World.md) (14), [Good](Good.md) (13), [BuildingManager](BuildingManager.md) (12), [PriceLevel](PriceLevel.md) (12), [OldMetal](OldMetal.md) (12)... and 112 more

**Used by (17):** [BankStanceCheck](BankStanceCheck.md), [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewGameCheck](NewGameCheck.md), [OilCheck](OilCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [ReadPathCheck](ReadPathCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 194 | · 1. where it goes |
| 242 | · 2. writing safely |
| 275 | · 3. a write that cannot possibly work |
| 302 | · 4. the old folder |
| 335 | · 5. it never overwrites a newer save |
| 370 | · 6. a real round trip |
| 633 | · 7. construction survives a save |
| 761 | · 7b. the warning survives a save |
| 845 | · 8. a save with nothing else built |
| 869 | · 8b. a stack emptied keeps its place (0.7.103) |
| 899 | · 9. the headline income does not move |
| 939 | · 10. the whole figure, to the cent |
| 1118 | · 11. a city that is still MOVING |
| 1229 | · 12. a city that OWES money |
| 1337 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1441 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2653 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2692 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3043 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3081 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3389 | · the oldest format this build loads (0.7.108) |
| 4027 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 5144 | MKR2: the people the hunger was measured on cross a save (REV-MKR2) |
| 5230 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 6222 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 6291 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 4042 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 4193 | `SaveFileCheck.FRW1_MONTHS` | `12` | The months FRW1's city plays on at most for a month whose rent weights carry the subtraction's dust (HF1). |
| 4321 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 4352 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 5132 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 6153 | `static int fails` |  |
| 6154 | `static PrintStream out` |  |
| 6155 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 6372 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 35 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 40 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 52 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 63 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 68 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 80 | 79 | `static Game controlledFundWithdrawal(GameFiles files)` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 160 | 3383 | `public static void main(String[] args) throws Exception` |  |
| 3545 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 3550 | 84 | `static void bankHoldCrossesASave() throws IOException` | BKH1: the full loader, including a warm game, carries the bank's capital plan and its next native closes. |
| 3635 | 9 | `static void copyBankSave(Game from, Game to) throws IOException` |  |
| 3645 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 3649 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 3657 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 3659 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 3666 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 3673 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 3679 | 3 | `static byte[] nativeHousingBoundaryBytes(String name) throws IOException` |  |
| 3683 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 3701 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 3728 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 3734 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 3758 | 39 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 3799 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 3822 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 3881 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 3891 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 3926 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 3934 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 3995 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 4027-5143)

| line | len | member | says |
|---:|---:|---|---|
| 4044 | 69 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 4115 | 24 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 4140 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 4147 | 7 | `static void plot(Game g, int plots)` | The land office's first plots, bought by hand as the player buys them. |
| 4156 | 21 | `static void anOldSaveBoughtNone(Path root) throws IOException` | A save from before LPM1 carries no key, and reads as none bought: what its load always read. |
| 4186 | 5 | `static void handCars(Game g)` | The played town's drivers, handed their cars (HF1, 2026-12-02). |
| 4196 | 5 | `static boolean carriesDust(Game g)` | True if the native typed match is active and its total less the studios' misses the families' by a bit (FRW1's fixture). |
| 4202 | 5 | `static void groundForAPlant(Game g)` |  |
| 4208 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 4213 | 4 | `static void reformed(Game g)` |  |
| 4219 | 10 | `static void promises(Game g)` | The opening policies' five dials and two sectors, as their Start leaves them (PolicyScreen.applyOpening()): the model's pensions and EI, half of a voucher. |
| 4230 | 4 | `static void takeBack(Game g, String name)` |  |
| 4236 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 4248 | 3 | `static void handPlaysOn(String kind, Game live, Game twin) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 4253 | 29 | `static void handPlaysOn(String kind, Game live, Game twin, boolean drawn) throws IOException` | ...a city a window has drawn (FO2) beside one none has: what the drawing left cached on it is not the city, so it is compared by its saves. |
| 4288 | 14 | `static void handStandsAs(String kind, Game live, Game twin, boolean drawn) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and the two ... |
| 4303 | 3 | `static String fuelOf(Game g)` |  |
| 4307 | 3 | `static String handBytes(Game g) throws IOException` |  |
| 4319 | 152 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit, and an object held in two places is one object in both g... |
| 4323 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 4325 | 25 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 4355 | 75 | `static java.util.List<String> off(Game live, Game twin, java.util.Set<String> named)` _(in SaveFileCheck.WholeState)_ |  |
| 4431 | 13 | `private static java.util.List<Object> held(Object lambda)` _(in SaveFileCheck.WholeState)_ |  |
| 4445 | 1 | `private static boolean ours(Object o)` _(in SaveFileCheck.WholeState)_ |  |
| 4447 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 4453 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 4455 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 4457 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 4459 | 5 | `private static java.util.List<Object> keysInOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4465 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4472 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 4476 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 4483 | 13 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every leaf of two saves that is not the same, but for when each was written. |
| 4498 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 4589 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 4604 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 4673 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 5072 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 5120 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 5135 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### MKR2: the people the hunger was measured on cross a save (REV-MKR2) (lines 5144-5229)

| line | len | member | says |
|---:|---:|---|---|
| 5151 | 69 | `static void hungerMeasuredChecks() throws Exception` |  |
| 5222 | 7 | `private static Game loadWithout(GameFiles files, int from, com.google.gson.JsonObject json) throws Exception` | A save's JSON written over slot 5 and loaded: the history is the slot's it came from. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 5230-6399)

| line | len | member | says |
|---:|---:|---|---|
| 5241 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 5345 | 60 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 5413 | 73 | `static void rentWeightsCrossASave() throws Exception` | FRW1: the independently accumulated rent weights need not subtract exactly. |
| 5487 | 4 | `static boolean rentAuditCloses(Game game)` |  |
| 5493 | 7 | `static void rentBits(String at, Game back, Game live)` | Each model's own aggregate, without deriving either segment from the other. |
| 5507 | 118 | `static void homesCrossASave() throws Exception` | HO1 (4c2): the homes the households own, the market that sells them and its sellers cross a save, and a load trades nothing. |
| 5627 | 10 | `static void sameJson(String label, Object live, Object loaded)` | Asserts two saved forms are the same to the bit and, if not, prints where they first differ (what the load did not carry). |
| 5639 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 5644 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 5664 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 5676 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 5693 | 344 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 6039 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 6047 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 6056 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 6151 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 6160 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 6167 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 6173 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 6217 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 6379 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 6391 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

