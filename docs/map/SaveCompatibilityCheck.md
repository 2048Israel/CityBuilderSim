# SaveCompatibilityCheck.java - 3,917 lines · 132 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (204), [Game](Game.md) (193), [SaveWriter](SaveWriter.md) (103), [SaveConversions](SaveConversions.md) (55), [HistorySave](HistorySave.md) (49), [Recording](Recording.md) (38), [ReplayCheck](ReplayCheck.md) (31), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [GameVersion](GameVersion.md) (22), [CityMap](CityMap.md) (14), [ReplayCity](ReplayCity.md) (14), [SavedHistory](SavedHistory.md) (12), [SaveHeader](SaveHeader.md) (11), [ReplayGraphs](ReplayGraphs.md) (8), [Notice](Notice.md) (7), [TaxPolicy](TaxPolicy.md) (6), [LongPlaytest](LongPlaytest.md) (5), [Rollover](Rollover.md) (4), [DataSave](DataSave.md) (4), [PartnerTrade](PartnerTrade.md) (4), [HousingRecipe](HousingRecipe.md) (4), [CityCalendar](CityCalendar.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Auction](Auction.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2), [Timing](Timing.md) (2)... and 9 more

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
| 797 | `private final long pauseMillis` |  |
| 798 | `private int attempts, acquired` |  |
| 799 | `private long pausedNanos` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 3880 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 172 | `private static void rawChainChecks() throws Exception` |  |
| 253 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 275 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 281 | 117 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 400 | 40 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 442 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 527 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 574 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 582 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 672 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 678 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 688 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 727 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 796 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 801 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 803 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 805 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 810 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 823 | 128 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 953 | 74 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1029 | 106 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1137 | 113 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1252 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1309 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1315 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1327 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1336 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1360 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1403 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1411 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1424 | 45 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1470 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 1487 | 20 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 1508 | 21 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 1530 | 19 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 1550 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 1571 | 15 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 1587 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 1605 | 6 | `private static String r15Unmarked(Object source)` |  |
| 1612 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 1619 | 4 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 1624 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 1633 | 45 | `private static void r15Cut(GameFiles files, int slot, SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 1679 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 1683 | 80 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 1764 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 1788 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 1798 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 1815 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 1827 | 39 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 1868 | 50 | `private static void sameOwnerFutureYearChecks(Game owner, SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 1920 | 48 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 1970 | 18 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 1989 | 5 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 1995 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 2002 | 1 | `private static Path backupOf(Path path)` |  |
| 2004 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 2008 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 2014 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 2021 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 2027 | 117 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 2145 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 2151 | 35 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 2187 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 2194 | 26 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 2222 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 2272 | 70 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 2344 | 51 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 2397 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 2415 | 69 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 2485 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 2488 | 26 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 2516 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 2540 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 2545 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 2551 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 2556 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 2560 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 2565 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 2572 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 2615 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 2622 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 2680 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 2734 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 2741 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 2747 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 2754 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 2852 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 2861 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 2867 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 2878 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 2882 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 2934 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 2940 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 3016 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 3038 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 3093 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 3101 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 3158 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 3166 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 3171 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 3172 | 12 | `private static JsonObject stackState(Game city)` |  |
| 3186 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 3234 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 3364 | 77 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 3443 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 3458 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 3523 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 3527 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 3535 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 3540 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 3557 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 3594 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 3646 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 3702 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 3787 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 3803 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 3820 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 3825 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 3830 | 6 | `private static boolean audited(Game city)` |  |
| 3838 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 3850 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 3877 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 3893 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 3896 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 3899 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 3902 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 3905 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 3906 | 1 | **type** `private interface Action<T>` |  |
| 3906 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 3907 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 3913 | 1 | **type** `private interface Run` |  |
| 3913 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 3914 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

