# SaveCompatibilityCheck.java - 2,051 lines · 70 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (106), [Game](Game.md) (78), [SaveConversions](SaveConversions.md) (47), [Currency](Currency.md) (24), [GameVersion](GameVersion.md) (14), [CityMap](CityMap.md) (14), [SaveWriter](SaveWriter.md) (13), [SaveHeader](SaveHeader.md) (11), [ReplayCheck](ReplayCheck.md) (7), [HousingRecipe](HousingRecipe.md) (4), [LongPlaytest](LongPlaytest.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Recording](Recording.md) (2), [ReplayCity](ReplayCity.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [HistorySave](HistorySave.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [Notice](Notice.md) (1), [Founding](Founding.md) (1), [LandParcel](LandParcel.md) (1), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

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
| 740 | `private final long pauseMillis` |  |
| 741 | `private int attempts, acquired` |  |
| 742 | `private long pausedNanos` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 2014 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 170 | `private static void rawChainChecks() throws Exception` |  |
| 251 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 273 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 279 | 111 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 392 | 78 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 472 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 519 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 527 | 87 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 615 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 621 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 631 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 670 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 739 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 744 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 746 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 748 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 753 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 766 | 75 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 842 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 849 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 907 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 961 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 968 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 974 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 981 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 1079 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1088 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1094 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 1105 | 51 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 1157 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 1163 | 68 | `private static void nativeFixtures() throws Exception` |  |
| 1233 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 1288 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 1296 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 1353 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 1361 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 1366 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 1367 | 12 | `private static JsonObject stackState(Game city)` |  |
| 1381 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 1424 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 1433 | 108 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 1543 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 1603 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 1668 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 1672 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 1680 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 1685 | 7 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 1694 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 1731 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 1783 | 51 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 1836 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 1921 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 1937 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 1954 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 1959 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 1964 | 6 | `private static boolean audited(Game city)` |  |
| 1972 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 1984 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 2011 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 2027 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 2030 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 2033 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 2036 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 2039 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 2040 | 1 | **type** `private interface Action<T>` |  |
| 2040 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 2041 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 2047 | 1 | **type** `private interface Run` |  |
| 2047 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 2048 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

