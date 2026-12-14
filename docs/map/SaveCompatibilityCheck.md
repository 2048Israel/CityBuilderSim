# SaveCompatibilityCheck.java - 3,146 lines · 104 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (164), [Game](Game.md) (147), [SaveWriter](SaveWriter.md) (59), [SaveConversions](SaveConversions.md) (55), [Currency](Currency.md) (24), [HistorySave](HistorySave.md) (24), [GameVersion](GameVersion.md) (22), [Alerts](Alerts.md) (22), [ReplayCheck](ReplayCheck.md) (20), [CityMap](CityMap.md) (14), [SaveHeader](SaveHeader.md) (11), [Notice](Notice.md) (7), [LongPlaytest](LongPlaytest.md) (5), [TaxPolicy](TaxPolicy.md) (5), [Rollover](Rollover.md) (4), [Recording](Recording.md) (4), [HousingRecipe](HousingRecipe.md) (4), [CityCalendar](CityCalendar.md) (3), [PartnerTrade](PartnerTrade.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Auction](Auction.md) (2), [ReplayCity](ReplayCity.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Debt](Debt.md) (2), [TreasuryFund](TreasuryFund.md) (1)... and 6 more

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
| 38 | 3109 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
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
| 940 | 71 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1013 | 95 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1110 | 101 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1213 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1221 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1233 | 46 | `private static void sameOwnerFutureYearChecks(Game owner) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 1281 | 34 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 1317 | 18 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 1336 | 5 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 1342 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 1349 | 1 | `private static Path backupOf(Path path)` |  |
| 1351 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 1355 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 1361 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 1368 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 1374 | 117 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 1492 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 1498 | 35 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 1534 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 1541 | 23 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 1566 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 1616 | 69 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 1687 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 1705 | 69 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 1775 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 1778 | 26 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 1806 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 1830 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 1835 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 1841 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 1846 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 1850 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 1855 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 1862 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 1905 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 1912 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 1970 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 2024 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 2031 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 2037 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 2044 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 2142 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 2151 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 2157 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 2168 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 2172 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 2224 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 2230 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 2306 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 2361 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 2369 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 2426 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 2434 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 2439 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 2440 | 12 | `private static JsonObject stackState(Game city)` |  |
| 2454 | 44 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 2500 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 2630 | 61 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 2693 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 2758 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 2762 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 2770 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 2775 | 14 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 2791 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 2828 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 2880 | 49 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 2931 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 3016 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 3032 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 3049 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 3054 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 3059 | 6 | `private static boolean audited(Game city)` |  |
| 3067 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 3079 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 3106 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 3122 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 3125 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 3128 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 3131 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 3134 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 3135 | 1 | **type** `private interface Action<T>` |  |
| 3135 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 3136 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 3142 | 1 | **type** `private interface Run` |  |
| 3142 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 3143 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

