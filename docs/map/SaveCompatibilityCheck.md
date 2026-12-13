# SaveCompatibilityCheck.java - 2,815 lines · 95 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (142), [Game](Game.md) (124), [SaveConversions](SaveConversions.md) (51), [SaveWriter](SaveWriter.md) (45), [Currency](Currency.md) (24), [Alerts](Alerts.md) (22), [GameVersion](GameVersion.md) (21), [CityMap](CityMap.md) (14), [ReplayCheck](ReplayCheck.md) (13), [SaveHeader](SaveHeader.md) (11), [HistorySave](HistorySave.md) (9), [Notice](Notice.md) (7), [Recording](Recording.md) (4), [HousingRecipe](HousingRecipe.md) (4), [LongPlaytest](LongPlaytest.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [ReplayCity](ReplayCity.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [Founding](Founding.md) (1), [LandParcel](LandParcel.md) (1), [BuildingType](BuildingType.md) (1), [HousingInventory](HousingInventory.md) (1), [BusinessDebt](BusinessDebt.md) (1), [Auction](Auction.md) (1)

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
| 784 | `private final long pauseMillis` |  |
| 785 | `private int attempts, acquired` |  |
| 786 | `private long pausedNanos` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 2778 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 172 | `private static void rawChainChecks() throws Exception` |  |
| 253 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 275 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 281 | 111 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 394 | 40 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 436 | 78 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 516 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 563 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 571 | 87 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 659 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 665 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 675 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 714 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 783 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 788 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 790 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 792 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 797 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 810 | 128 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 940 | 64 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1006 | 88 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Equal dates cannot prove that two independently played cities own one another's graphs. |
| 1095 | 1 | `private static Path backupOf(Path path)` |  |
| 1097 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 1101 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 1107 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 1114 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 1120 | 88 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 1209 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 1214 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 1221 | 18 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Old unmarked pairs stay quiet, but actual recorded failures still require proof of repair. |
| 1241 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 1291 | 69 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 1362 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 1380 | 69 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 1450 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 1453 | 26 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 1481 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 1505 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 1510 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 1516 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 1521 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 1525 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 1530 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 1537 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 1580 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 1587 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 1645 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 1699 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 1706 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 1712 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 1719 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 1817 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1826 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 1832 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 1843 | 51 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 1895 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 1901 | 68 | `private static void nativeFixtures() throws Exception` |  |
| 1971 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 2026 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 2034 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 2091 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 2099 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 2104 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 2105 | 12 | `private static JsonObject stackState(Game city)` |  |
| 2119 | 42 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 2162 | 7 | `private static boolean emptyHistory(Game city)` |  |
| 2171 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 2301 | 58 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 2361 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 2426 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 2430 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 2438 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 2443 | 13 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 2458 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 2495 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 2547 | 51 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 2600 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 2685 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 2701 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 2718 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 2723 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 2728 | 6 | `private static boolean audited(Game city)` |  |
| 2736 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 2748 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 2775 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 2791 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 2794 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 2797 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 2800 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 2803 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 2804 | 1 | **type** `private interface Action<T>` |  |
| 2804 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 2805 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 2811 | 1 | **type** `private interface Run` |  |
| 2811 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 2812 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

