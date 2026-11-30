# SaveFileCheck.java - 5,833 lines · 72 methods · 6 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (248), [GameFiles](GameFiles.md) (89), [Founding](Founding.md) (49), [ForeignAccounts](ForeignAccounts.md) (41), [CityLand](CityLand.md) (40), [GameVersion](GameVersion.md) (39), [DataSave](DataSave.md) (34), [Sectors](Sectors.md) (33), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Household](Household.md) (26), [Exchange](Exchange.md) (24), [Migration](Migration.md) (22), [BuildingsTemplate](BuildingsTemplate.md) (21), [HouseholdBalance](HouseholdBalance.md) (21), [Equity](Equity.md) (19), [Nations](Nations.md) (18), [TreasuryFund](TreasuryFund.md) (15), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [PayTier](PayTier.md) (14), [World](World.md) (14), [Good](Good.md) (13), [Bank](Bank.md) (13), [BuildingManager](BuildingManager.md) (12), [PriceLevel](PriceLevel.md) (12), [OldMetal](OldMetal.md) (12), [CareType](CareType.md) (12), [MoneyAudit](MoneyAudit.md) (12), [Ports](Ports.md) (11)... and 101 more

**Used by (13):** [BridgeCheck](BridgeCheck.md), [CardCheck](CardCheck.md), [ChartCheck](ChartCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [LandCheck](LandCheck.md), [LandmassCheck](LandmassCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [OilCheck](OilCheck.md), [ReadPathCheck](ReadPathCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SubstationCheck](SubstationCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md)

## Sections

| line | section |
|---:|---|
| 189 | · 1. where it goes |
| 237 | · 2. writing safely |
| 270 | · 3. a write that cannot possibly work |
| 297 | · 4. the old folder |
| 330 | · 5. it never overwrites a newer save |
| 365 | · 6. a real round trip |
| 616 | · 7. construction survives a save |
| 744 | · 7b. the warning survives a save |
| 828 | · 8. a save with nothing else built |
| 852 | · 8b. a stack emptied keeps its place (0.7.103) |
| 882 | · 9. the headline income does not move |
| 922 | · 10. the whole figure, to the cent |
| 1101 | · 11. a city that is still MOVING |
| 1212 | · 12. a city that OWES money |
| 1317 | · 12b. ...AND ONE THAT OWES ABROAD (2026-09-21) |
| 1421 | · 13. AND NOTHING READS ZERO ON A FRESHLY LOADED CITY |
| 2633 | · 13b. a bond in the saved history (HD1, 2026-10-29) |
| 2672 | · 14. a reloaded city PLAYS ON as the one it was saved from |
| 3023 | · a recording's switch and id cross a save (TR1, 2026-10-31) |
| 3061 | · the city's fund, its rescue setting and the bank's preferred (0.7.14) |
| 3369 | · the oldest format this build loads (0.7.108) |
| 3910 | HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING |
| 4896 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 5656 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 5725 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 3925 | `SaveFileCheck.HAND_SLOT` | `10` |  |
| 4104 | `SaveFileCheck.WholeState.NAMED` | `new java.util.LinkedHashMap<>()` | What may differ at a founding's load, each with its reason; a name ending in a star covers all that starts with it. |
| 4133 | `SaveFileCheck.WholeState.PLAYED` | `java.util.Set.of("bank.allowanceReadings", "bank.monthsPayoutHeld", "bank.new...` | ...and what stands besides in a game that has played another city, at a founding as at a load (NGR1, queued): the next month strikes each. |
| 4144 | `SaveFileCheck.WholeState.RESEEDED` | `java.util.Set.of("bank.paidInPerBranch", "buildingManager.templates[].cashCos...` | The founding constants a load divides by the unit (seedConstants()) where the reform multiplied the live city's by its scale: a rounding step apart in a reformed city, at any month. |
| 4884 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 5587 | `static int fails` |  |
| 5588 | `static PrintStream out` |  |
| 5589 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 5806 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
| 35 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 40 | 10 | `static void assertEquals(String label, Object actual, Object expected)` |  |
| 52 | 9 | `static void same(String label, double actual, double expected)` | Two readings of one month, which must not differ at all. |
| 63 | 3 | `static String flat(Path p)` | Forward slashes, so the assertions read the same on any host. |
| 68 | 10 | `static double controlledFundTransfer(Game g)` | The fund's native transfer phase, with the treasury side settled as Game settles it. |
| 80 | 79 | `static Game controlledFundWithdrawal(GameFiles files)` | A known earned record and a real market lot cause the withdrawal sale, independent of the played city's holdings. |
| 160 | 3362 | `public static void main(String[] args) throws Exception` |  |
| 3524 | 3 | `static byte[] native60Bytes(String name) throws IOException` | Exact native .188 bytes, shared with HC1; no current JSON is converted. |
| 3528 | 3 | `static byte[] nativeCardBytes(int format, String name) throws IOException` |  |
| 3532 | 6 | `private static byte[] nativeFixtureBytes(String directory, String name) throws IOException` |  |
| 3540 | 1 | `static boolean nativeCard60Refusal()` | A native .188 record, with the actual 128-slot old cell layout and old history. |
| 3542 | 5 | `static boolean nativeCard60Refusal(boolean readPaths)` |  |
| 3549 | 5 | `static boolean nativeGrid61Refusal(boolean readPaths)` | Native RES2 saves carry housing inventory but no PW5 closing grid costs. |
| 3556 | 5 | `static boolean nativeCard61Refusal(boolean readPaths)` | Keep HC1's independently captured RES2 pair and its refusal assertion. |
| 3562 | 3 | `static byte[] nativeHousingBoundaryBytes(String name) throws IOException` |  |
| 3566 | 17 | `static boolean nativeHousingBoundaryRefusal(boolean readPaths)` |  |
| 3584 | 25 | `private static boolean nativeHousingFixtureRefusal(int format, String version, String saveHash, String historyHash, boolean rea...` |  |
| 3611 | 5 | `static boolean nativeGrid62Refusal(boolean readPaths)` | HC1's published native card layout still has no PW5 closing grid costs. |
| 3617 | 22 | `private static boolean nativeOldFormatRefusal(boolean readPaths, int format, String version, String directory, String saveHash,...` |  |
| 3641 | 39 | `private static boolean nativePairRefusal(int format, String version, byte[] save, byte[] history, boolean readPaths)` | The same byte, manager, city and history guards for each native previous-layout artifact. |
| 3682 | 9 | `static void bits(String label, double actual, double expected)` | Two readings that must be the same double, to the bit. |
| 3705 | 57 | `static void brakeThresholdCrossesASave(Path root) throws IOException` | THE BRAKE'S THRESHOLD THROUGH A SAVE (WG2-R). |
| 3764 | 8 | `private static void sameBrake(String at, Game twin, Game city, int monthsSlot)` | The reading of the brake a twin must share with its original: whether it applies, the jobs' pull, the brake, the arrivals and the months recorded. |
| 3774 | 34 | `static void acuteSicknessCrossesASave() throws IOException` | R0h: nonzero acute shares cross JSON and the actual load, and a missing old field clears them. |
| 3809 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 3817 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 3878 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |

### HBS1 (2026-11-29): A SAVE RIGHT AFTER A HAND BUILD, OR THE FOUNDING (lines 3910-4895)

| line | len | member | says |
|---:|---:|---|---|
| 3927 | 46 | `static void handBuildsCrossASave(Path root) throws IOException` |  |
| 3975 | 22 | `static void usedCity(Path root, String kind, Founding founding, Founding played, java.util.function.Consumer<Game> orders) thro...` | A city founded and ordered, loaded into a game whose own city has played a year: today's, its drivers burning fuel, or 1900's, its homes lamp oil. |
| 3998 | 5 | `static Game handFounded(Path root, String name, Founding founding)` |  |
| 4004 | 5 | `static void groundForAPlant(Game g)` |  |
| 4010 | 4 | `static void order(Game g, String name, long n, boolean standing)` |  |
| 4015 | 4 | `static void reformed(Game g)` |  |
| 4020 | 4 | `static void takeBack(Game g, String name)` |  |
| 4026 | 10 | `static void handCity(Path root, String kind, Founding founding, java.util.function.Consumer<Game> orders, int sites) throws IOE...` | One city: founded, its orders given and counted, saved, loaded and played on beside itself. |
| 4038 | 29 | `static void handPlaysOn(String kind, Game live, Game twin, boolean played) throws IOException` | Saves the live city, loads a copy of the save into the other game, and presses both twice. |
| 4073 | 14 | `static void handStandsAs(String kind, Game live, Game twin, boolean played) throws IOException` | The loaded city beside the live one BEFORE any press (REV-HBS1): the wages the household tables read, the month's fuel, every field of the two games in the founding month (where the load strikes nothing), and the two ... |
| 4088 | 3 | `static String fuelOf(Game g)` |  |
| 4092 | 3 | `static String handBytes(Game g) throws IOException` |  |
| 4102 | 121 | **type** `static final class WholeState` | Every field of two games side by side (REV-HBS1): objects of the game's own classes field by field, collections and maps by their parts, the numbers to the bit. |
| 4106 | 1 | `static void named(String reason, String...paths)` _(in SaveFileCheck.WholeState)_ |  |
| 4108 | 23 | `static { ... }` _(in SaveFileCheck.WholeState)_ |  |
| 4147 | 57 | `static java.util.List<String> off(Game live, Game twin, boolean played)` _(in SaveFileCheck.WholeState)_ |  |
| 4205 | 5 | `private static boolean isNamed(String path, java.util.Set<String> names)` _(in SaveFileCheck.WholeState)_ |  |
| 4211 | 1 | `private static String cut(String s)` _(in SaveFileCheck.WholeState)_ |  |
| 4213 | 1 | `private static String name(Object key)` _(in SaveFileCheck.WholeState)_ |  |
| 4215 | 1 | `private static String names(java.util.Collection<?> keys)` _(in SaveFileCheck.WholeState)_ |  |
| 4217 | 5 | `private static java.util.List<Object> inOrder(java.util.Map<?, ?> m)` _(in SaveFileCheck.WholeState)_ |  |
| 4224 | 3 | `static String firstOff(java.util.List<String> off)` |  |
| 4228 | 5 | `static com.google.gson.JsonElement handSave(Game g) throws IOException` |  |
| 4235 | 13 | `static void leavesOff(String at, com.google.gson.JsonElement a, com.google.gson.JsonElement b, java.util.List<String> off)` | Every leaf of two saves that is not the same, but for when each was written. |
| 4250 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 4341 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 4356 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 4425 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 4824 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 4872 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 4887 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 4896-5833)

| line | len | member | says |
|---:|---:|---|---|
| 4907 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 5011 | 60 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 5073 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 5078 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 5098 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 5110 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 5127 | 344 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 5473 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 5481 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 5490 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 5585 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 5594 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 5601 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 5607 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 5651 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 5813 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 5825 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

