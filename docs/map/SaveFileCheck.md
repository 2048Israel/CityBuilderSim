# SaveFileCheck.java - 5,561 lines · 54 methods · 2 constants · harnesses

`ham/citybuildersim/SaveFileCheck.java` - generated 2026-11-29 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (224), [GameFiles](GameFiles.md) (88), [Founding](Founding.md) (41), [ForeignAccounts](ForeignAccounts.md) (41), [CityLand](CityLand.md) (40), [GameVersion](GameVersion.md) (39), [DataSave](DataSave.md) (34), [Sectors](Sectors.md) (31), [OrderBook](OrderBook.md) (26), [LandParcel](LandParcel.md) (26), [Household](Household.md) (26), [Exchange](Exchange.md) (24), [Migration](Migration.md) (22), [HouseholdBalance](HouseholdBalance.md) (21), [BuildingsTemplate](BuildingsTemplate.md) (20), [Equity](Equity.md) (19), [Nations](Nations.md) (18), [Good](Good.md) (18), [TreasuryFund](TreasuryFund.md) (15), [CurrencyRegimeCheck](CurrencyRegimeCheck.md) (14), [LandManager](LandManager.md) (14), [Sector](Sector.md) (14), [PayTier](PayTier.md) (14), [World](World.md) (14), [Bank](Bank.md) (13), [BuildingManager](BuildingManager.md) (12), [PriceLevel](PriceLevel.md) (12), [OldMetal](OldMetal.md) (12), [CareType](CareType.md) (12), [Ports](Ports.md) (11)... and 98 more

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
| 4624 | ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) |
| 5384 | · 4. A CITY IS THE SAME CITY AFTER YOU LOAD IT |
| 5453 | · 5. WHAT A RELOAD MUST NOT FORGET |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SaveFileCheck.OTHER_PATH` | `Nations.DEFAULT_PATH = = Nations.Path.RANDOM ? Nations.Path.HISTORICAL : Nati...` | The path a fixture founds on to be off the default, whichever Nations.DEFAULT_PATH is (WN3: the default became Random, Jerus 2026-10-29). |
| 4612 | `SaveFileCheck.REAL_OUT` | `System.out` | The console, as the harness found it: where quietly() puts the narration back. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `static int fails` |  |
| 5315 | `static int fails` |  |
| 5316 | `static PrintStream out` |  |
| 5317 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 5534 | **type** `public class SaveFileCheck` | Verifies where saves go and how they are written. |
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
| 3813 | 9 | `static List<?> shedRest(Sector s, Good g)` | What a shed holds past its stock's last digit (Sector.getStockRest, MKR1), read by reflection: this compiles on a Sector from before the rest, which has none and reads 0, so a harness can be run against the older code... |
| 3824 | 5 | `static java.math.BigDecimal shedHeld(Sector s, Good g)` | A shed, exactly: its stock and its rest (shedRest()). |
| 3836 | 6 | `static void shedRestCrossesASave() throws IOException` | A SHED'S REST CROSSES A SAVE (MKR1, REV-MKR1 2). |
| 3843 | 32 | `private static void shedRestCrosses(String what, int atLeast, double held, double...sales) throws IOException` |  |
| 3876 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 3884 | 59 | `static void allocatedLandCrossesASave() throws IOException` | AW2: the ordinary loader keeps the live ledger even when raw fixture stacks exceed its ground. |
| 3945 | 31 | `static void landPlotsCrossASave()` | AW2: catalogue edits change the occupied ground, while the fixture's unallocated gap stays the same. |
| 3978 | 90 | `static void constructionContinuesAfterALoad(Path root)` | AW2: cause automatic land buying and private orders, then play live and ordinary-loaded twins together. |
| 4069 | 4 | `private static long standingAndOnSite(Game game, BuildingsTemplate template)` |  |
| 4084 | 41 | `static void everyIdCrossesASave(Path root)` | EVERY ID CROSSES A SAVE, THE HIGHEST PAST A GAP TOO (FR3, 2026-10-19). |
| 4153 | 387 | `static void onEarth(Path root) throws IOException` | A CITY ON THE REAL EARTH (0.7.121, batch E4; spec-earth 6). |
| 4552 | 46 | `static void refusedIntoARunningCity(GameFiles files, Game running, String olderBuild, com.google.gson.JsonObject newerSave) thr...` | A REFUSED LOAD LEAVES THE CITY IN PLAY ALONE (FW1, 0.8.37). |
| 4600 | 10 | `static java.util.List<String> jsonDiff(com.google.gson.JsonObject a, com.google.gson.JsonObject b, java.util.Set<String> except)` | The keys two saves differ on, by name and value, but those left out. |
| 4615 | 8 | `static boolean restoredWithoutSellers(LandMarket from)` | Whether a market's offers, restored with no sellers (a save from before WN5, or without its key), come back as many offers all the host's whole. |

### ASH4: each cell's outgoings cross a save (REV-ASH4's fourth look) (lines 4624-5561)

| line | len | member | says |
|---:|---:|---|---|
| 4635 | 97 | `static void outgoingsChecks() throws Exception` |  |
| 4739 | 60 | `static void parkingCrossesASave() throws Exception` | RES4 (REV-RES4): the parking the month's households were billed crosses a save, and a loaded city's statement carries the parking line (and the typed rents' wiring) before any press, as the live city's does. |
| 4801 | 4 | `static void quietly(Runnable r)` | Runs a piece of the city with the game's narration off. |
| 4806 | 6 | `static<T> T quietlyGet(java.util.function.Supplier<T> s)` |  |
| 4826 | 10 | `static boolean refusedAtTheFloor(GameFiles files, int slot, Game loaded, byte[] before)` | Whether a load of `slot` from `files` into `loaded` was refused at the floor (0.7.120, batch I3): the save's format below GameVersion.OLDEST_LOADABLE_FORMAT, the game told in P7's words naming the build that saved it ... |
| 4838 | 9 | `static java.util.Map<String, byte[]> folderBytes(Path dir) throws IOException` | Every file under a folder and its bytes, by its path within it - to say nothing in it moved. |
| 4855 | 344 | `static void worldMarketCrossesASave(Path root) throws IOException` | THE WORLD MARKET CROSSES A SAVE (WN3, format 48; Game, THE WORLD MARKET). |
| 5201 | 6 | `static String printedMonths(Game city, int months)` | The narration of some months of a city, as text. |
| 5209 | 7 | `static void cleanUp(Path root)` | Temp directory only - nothing here ever points at a real save folder. |
| 5218 | 46 | `static void landLoadFallbacks() throws Exception` | HA1: current-format land is repaired, or refused before a live city is rebuilt. |
| 5313 | 248 | **type** `static final class LoadConservation` | Nothing is created and nothing is destroyed. |
| 5322 | 6 | `static void check(String label, double actual, double expected, double tol)` _(in SaveFileCheck.LoadConservation)_ |  |
| 5329 | 4 | `static void assertTrue(String label, boolean ok)` _(in SaveFileCheck.LoadConservation)_ |  |
| 5335 | 43 | `static Game city(Path root, String name, int months) throws Exception` _(in SaveFileCheck.LoadConservation)_ | A city with something of everything in it, so every law has something to test. |
| 5379 | 160 | `static void run(String[] args) throws Exception` _(in SaveFileCheck.LoadConservation)_ |  |
| 5541 | 11 | `static double[] snapshot(Game g)` _(in SaveFileCheck.LoadConservation)_ | The figures a load must not move. |
| 5553 | 7 | `static void cleanUp(Path root)` _(in SaveFileCheck.LoadConservation)_ |  |

