# SaveCompatibilityCheck.java - 2,275 lines · 76 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (120), [Game](Game.md) (92), [SaveConversions](SaveConversions.md) (49), [Currency](Currency.md) (24), [SaveWriter](SaveWriter.md) (22), [GameVersion](GameVersion.md) (15), [CityMap](CityMap.md) (14), [SaveHeader](SaveHeader.md) (11), [Alerts](Alerts.md) (11), [ReplayCheck](ReplayCheck.md) (9), [Notice](Notice.md) (6), [HousingRecipe](HousingRecipe.md) (4), [LongPlaytest](LongPlaytest.md) (3), [HistorySave](HistorySave.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Recording](Recording.md) (2), [ReplayCity](ReplayCity.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [Founding](Founding.md) (1), [LandParcel](LandParcel.md) (1), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 42 | `SaveCompatibilityCheck.CONTINUATION_MONTHS` | `3` | Only the newest readable pair runs months; older pairs keep a constant-cost load check. |
| 44 | `SaveCompatibilityCheck.GROWN_MONTH` | `120` | A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `private static int fails` |  |
| 40 | `private static boolean oldHeadersAvoidFullConversion` |  |
| 785 | `private final long pauseMillis` |  |
| 786 | `private int attempts, acquired` |  |
| 787 | `private long pausedNanos` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 2238 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 171 | `private static void rawChainChecks() throws Exception` |  |
| 252 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 274 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 280 | 111 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 393 | 42 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | History-first autosave may retain its known intermediate history, never an unknown old-format original. |
| 437 | 78 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 517 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 564 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 572 | 87 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 660 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 666 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 676 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 715 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 784 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 789 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 791 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 793 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 798 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 811 | 115 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 928 | 77 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 1007 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 1011 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 1016 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 1023 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 1066 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 1073 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 1131 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 1185 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 1192 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 1198 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 1205 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 1303 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1312 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1318 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 1329 | 51 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 1381 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 1387 | 68 | `private static void nativeFixtures() throws Exception` |  |
| 1457 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 1512 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 1520 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 1577 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 1585 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 1590 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 1591 | 12 | `private static JsonObject stackState(Game city)` |  |
| 1605 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 1648 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 1657 | 108 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 1767 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 1827 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 1892 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 1896 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 1904 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 1909 | 7 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 1918 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 1955 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 2007 | 51 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 2060 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 2145 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 2161 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 2178 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 2183 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 2188 | 6 | `private static boolean audited(Game city)` |  |
| 2196 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 2208 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 2235 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 2251 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 2254 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 2257 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 2260 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 2263 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 2264 | 1 | **type** `private interface Action<T>` |  |
| 2264 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 2265 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 2271 | 1 | **type** `private interface Run` |  |
| 2271 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 2272 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

