# SaveCompatibilityCheck.java - 4,482 lines · 155 methods · 2 constants · harnesses

`ham/citybuildersim/SaveCompatibilityCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Native cities carried across save formats, and failures that must leave a running city alone.
> WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
> --capture writes a release's unedited scratch bytes for the publisher.

**Uses:** [GameFiles](GameFiles.md) (241), [Game](Game.md) (239), [SaveWriter](SaveWriter.md) (117), [HistorySave](HistorySave.md) (62), [SaveConversions](SaveConversions.md) (58), [Recording](Recording.md) (39), [ReplayCheck](ReplayCheck.md) (36), [GameVersion](GameVersion.md) (25), [Alerts](Alerts.md) (25), [Currency](Currency.md) (24), [DataSave](DataSave.md) (20), [Notice](Notice.md) (16), [ReplayCity](ReplayCity.md) (16), [CityMap](CityMap.md) (14), [SavedHistory](SavedHistory.md) (13), [SaveHeader](SaveHeader.md) (11), [ReplayGraphs](ReplayGraphs.md) (8), [TaxPolicy](TaxPolicy.md) (7), [LongPlaytest](LongPlaytest.md) (6), [Rollover](Rollover.md) (4), [PartnerTrade](PartnerTrade.md) (4), [HousingRecipe](HousingRecipe.md) (4), [CityCalendar](CityCalendar.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (3), [Auction](Auction.md) (2), [SavedTimeline](SavedTimeline.md) (2), [BuildingManager](BuildingManager.md) (2), [CapitalFlows](CapitalFlows.md) (2), [TempDirs](TempDirs.md) (2)... and 10 more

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
| 801 | `private final long pauseMillis` |  |
| 802 | `private int attempts, acquired` |  |
| 803 | `private long pausedNanos` |  |
| 1520 | `int auditedCloses` |  |
| 1521 | `boolean everyClose` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 38 | 4445 | **type** `public final class SaveCompatibilityCheck` | Native cities carried across save formats, and failures that must leave a running city alone. |
| 46 | 1 | `private SaveCompatibilityCheck()` |  |
| 48 | 4 | `private static void check(String label, boolean passed)` |  |
| 53 | 7 | `public static void main(String[] args) throws Exception` |  |
| 62 | 16 | `static boolean checks()` | Registered by AllChecks; native capture is a separate publisher operation. |
| 79 | 174 | `private static void rawChainChecks() throws Exception` |  |
| 255 | 21 | `private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore, SaveConversions.HeaderStep restoreH...` | Menu projection must neither run a full converter nor open optional history. |
| 277 | 4 | `private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population)` |  |
| 283 | 118 | `private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from, ...` | A conversion becomes a write obligation only when one of its three source files is first overwritten. |
| 403 | 41 | `private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws E...` | Converted autosave preserves the accepted bundle without creating an intermediate original generation. |
| 446 | 83 | `private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from...` | Keeping one converted city never grants permission to overwrite another old city arriving in that slot. |
| 531 | 46 | `private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from)...` | A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. |
| 578 | 6 | `private static boolean noBundleWriteArtifacts(GameFiles files)` |  |
| 586 | 89 | `private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map, SaveConversions.Step restore, int from) throw...` | Every instance and process shares the same slot boundary through preservation, Body and final replacement. |
| 676 | 5 | `private static void awaitWriterLatch(CountDownLatch latch) throws IOException` |  |
| 682 | 8 | `private static void joinWriter(Thread thread) throws InterruptedException` |  |
| 692 | 37 | `private static void stalledWriterChecks() throws Exception` | A stopped writer must return a busy result promptly even if its slot's owner never makes progress. |
| 731 | 67 | `private static void delayedFreeLockChecks() throws Exception` | Setup time may exhaust the contention budget without either lock ever having been busy. |
| 800 | 25 | **type** `private static final class SetupDelayLock extends ReentrantLock` | Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. |
| 805 | 1 | `SetupDelayLock(long pauseMillis)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 807 | 1 | `public boolean tryLock()` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 809 | 4 | `public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 814 | 10 | `private boolean afterAcquire(boolean locked)` _(in SaveCompatibilityCheck.SetupDelayLock)_ |  |
| 827 | 128 | `private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception` | A refused outer Job never reaches any of its three writes; its actual autosave report must say so. |
| 957 | 74 | `private static void futureHistoryContinuationChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Continuing a city behind its graphs must never append a smaller month after their future. |
| 1033 | 110 | `private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception` | Alternate timelines of one founding retain ownership while still requiring a complete matching pair. |
| 1145 | 113 | `private static void foreignHistoryEconomyChecks() throws Exception` | Foreign graphs must never become the running city's permanent economic memory. |
| 1260 | 56 | `private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a, byte[] recordedB, String recordedD...` | Resume must recover B's own complete recording before a short fresh history can erase it. |
| 1317 | 4 | `private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException` |  |
| 1322 | 5 | `private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception` |  |
| 1329 | 10 | `private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exc...` | Either complete native checkpoint may carry the extra month; every original observation must remain exact. |
| 1341 | 7 | `private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception` | Opening the reachable separate graph source must preserve every observation without changing accepted model history. |
| 1350 | 22 | `private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception` | Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. |
| 1374 | 41 | `private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception` | Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. |
| 1417 | 6 | `private static boolean independentCityIds(JsonObject a, JsonObject b)` | Native foundings mint different stable identities without fixture stamping. |
| 1425 | 10 | `private static boolean recordsOwnMonth(Game city, HistorySave own)` | A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. |
| 1438 | 47 | `private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | SAVE1 R15: native observations are shared by the six regressions and the path table. |
| 1487 | 16 | `private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception` | Real native writes exercise stale windows, lost sidecars and a selected rotating backup. |
| 1504 | 4 | `private static void r16Diverge(Game city)` |  |
| 1509 | 8 | `private static boolean r16Months(Game city, int through) throws Exception` |  |
| 1519 | 10 | **type** `private static final class R17AuditedGame extends Game` | Observe the real skip's audit at every close, after the model has struck it. |
| 1522 | 1 | `R17AuditedGame(GameFiles files)` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1523 | 5 | `public void recordMonth()` _(in SaveCompatibilityCheck.R17AuditedGame)_ |  |
| 1531 | 47 | `private static void r17BackupBundle(SaveWriter.Job early) throws Exception` | Resume, three clock turns and one actual skip must rotate one complete return point. |
| 1580 | 36 | `private static void r17ExactShortPair(SaveWriter.Job early) throws Exception` | A complete short native pair outranks a longer ancestor brought in through another slot. |
| 1618 | 25 | `private static void r17ResumeQuit(SaveWriter.Job early) throws Exception` | Reopening the latest whole city is a continuation even when Quit writes at that same month. |
| 1644 | 38 | `private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception` |  |
| 1683 | 36 | `private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception` |  |
| 1720 | 4 | `private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written)` |  |
| 1725 | 34 | `private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception` |  |
| 1760 | 15 | `private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception` |  |
| 1776 | 61 | `private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception` |  |
| 1838 | 16 | `private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception` |  |
| 1856 | 56 | `private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | The city can be native while the first converted history replacement is still owed. |
| 1913 | 33 | `private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception` |  |
| 1947 | 21 | `private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 1969 | 37 | `private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2008 | 6 | `private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords)` | Scoped failure words survive saves until a complete read proves that particular founding and target. |
| 2015 | 20 | `private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception` |  |
| 2036 | 8 | `private static Set<String> r15EarlierDigests(Game city) throws Exception` |  |
| 2045 | 17 | `private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception` |  |
| 2063 | 6 | `private static String r15Unmarked(Object source)` |  |
| 2070 | 6 | `private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException` |  |
| 2077 | 4 | `private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception` |  |
| 2082 | 7 | `private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception` |  |
| 2091 | 9 | `private static void r15Cut(SaveWriter.Job job, String phase) throws Exception` | The existing Job's real file boundaries, with no forged disk outcome or completed report. |
| 2101 | 2 | **type** `private record R15Path(GameFiles files, Game city, int slot, Path recording, Map<String, String> recordingB...` |  |
| 2105 | 105 | `private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception` | Each cell starts from a real native source namespace, then takes exactly the named player/write path. |
| 2212 | 28 | `private static void r16MatrixFork(String source, R15Path path, int slot, SaveWriter.Job early, SaveWriter.Job later) throws Exc...` | Prefix proof above is followed by the first real divergent month and a completed player write. |
| 2241 | 23 | `private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early, SaveWriter.Job later, boolean legacy)...` |  |
| 2265 | 9 | `private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception` |  |
| 2275 | 16 | `private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exce...` |  |
| 2292 | 11 | `private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception` |  |
| 2304 | 39 | `private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception` |  |
| 2345 | 51 | `private static void sameOwnerFutureYearChecks(Game owner, SaveWriter.Job early) throws Exception` | Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. |
| 2398 | 48 | `private static void directHistoryAfterPartialChecks(Game seed) throws Exception` | Reloading a history alone cannot certify the city bytes left by a later partial write. |
| 2448 | 22 | `private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throw...` | No load-time state may be needed to protect unsafe destination bytes at the first actual write. |
| 2471 | 10 | `private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception` |  |
| 2482 | 6 | `private static boolean freshOwnPoint(Game city)` |  |
| 2489 | 1 | `private static Path backupOf(Path path)` |  |
| 2491 | 3 | `private static boolean hasFutureHistory(Game city)` |  |
| 2495 | 5 | `private static boolean strictlyOrdered(HistorySave history)` |  |
| 2501 | 6 | `private static boolean strictlyOrdered(JsonObject history)` |  |
| 2508 | 4 | `private static boolean autosaveWarning(Game city)` |  |
| 2514 | 120 | `private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception` | Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. |
| 2635 | 4 | `private static boolean jobPairMatches(SaveWriter.Job job)` |  |
| 2641 | 35 | `private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception` | A public repair drops only its superseded history digest; an accepted conversion still owes its old input. |
| 2677 | 5 | `private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException` |  |
| 2684 | 39 | `private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed, HistorySave ownPre...` | Ownership and proof of a whole write are separate, including in legacy byte shapes. |
| 2725 | 48 | `private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception` | A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. |
| 2775 | 70 | `private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception` | A whole retry must stay repaired when Quit and Resume run before another monthly autosave. |
| 2847 | 51 | `private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception` | A successful queued U/U result cannot certify the externally replaced V/U disk pair. |
| 2900 | 17 | `private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception` | Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. |
| 2918 | 70 | `private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throw...` |  |
| 2989 | 1 | **type** `private static final class InterruptedAutosave extends Error` |  |
| 2992 | 26 | `private static void firstAbsentHistoryChecks(Game city) throws Exception` | A first-write history failure cannot promise an older graph or a city backup that never existed. |
| 3020 | 23 | `private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception` | Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. |
| 3044 | 4 | `private static int lastHistoryMonth(JsonObject history)` |  |
| 3049 | 5 | `private static boolean savedPairWords(String words, int cityMonth, int historyMonth)` |  |
| 3055 | 3 | `private static boolean noHistoryBackupClaim(String words)` |  |
| 3060 | 3 | `private static String liveAutosaveWords(Game city)` | Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. |
| 3064 | 4 | `private static String savedAutosaveWords(GameFiles files, int slot) throws IOException` |  |
| 3069 | 5 | `private static String autosaveWords(List<Notice> notices)` |  |
| 3076 | 42 | `private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception` | A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. |
| 3119 | 5 | `private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed)` |  |
| 3126 | 56 | `private static void stalledOsWriterCheck() throws Exception` | A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. |
| 3184 | 53 | `private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception` | Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. |
| 3238 | 5 | `private static long cachedWriteLocksUnder(Path folder) throws Exception` |  |
| 3245 | 5 | `private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception` |  |
| 3251 | 5 | `private static long permanentWriteLockFiles(Path folder) throws IOException` |  |
| 3258 | 97 | `private static void deferredMapGenerationChecks() throws Exception` | A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. |
| 3356 | 8 | `private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 3365 | 5 | `private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException` |  |
| 3371 | 9 | `private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOEx...` |  |
| 3382 | 3 | `private static void withReadOnlySource(GameFiles files, Run action) throws Exception` | Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. |
| 3386 | 51 | `private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception` |  |
| 3438 | 5 | `private static long originalCount(GameFiles files) throws IOException` |  |
| 3445 | 9 | `private static Map<Path, String> originalHashes(GameFiles files) throws Exception` | Read-only operations must preserve the exact inventory already created by earlier real writes. |
| 3456 | 6 | `private static long rawOriginalCount(GameFiles files) throws IOException` | Raw source inventory is separate from the forced current-schema interpretations that also end in .original. |
| 3464 | 3 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception` | Exact native archive names and hashes, including the accepted prefix and every full converted source. |
| 3468 | 27 | `private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws...` |  |
| 3497 | 7 | `private static String nativeHistoryHash(HistorySave history) throws Exception` | The complete current-schema bytes, retaining every identifier and every figure. |
| 3505 | 74 | `private static void nativeFixtures() throws Exception` |  |
| 3581 | 20 | `private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception` | The same unmarked founding gets one identity before any source write, then retains it through Save As. |
| 3603 | 53 | `private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Native bytes loaded over a live city must replace its state and validate its actual catalogue. |
| 3658 | 7 | `private static double floorStock(Game city)` | A floor must change a public capital-flow outcome, rather than merely a private field. |
| 3666 | 56 | `private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception` |  |
| 3723 | 7 | `private static Object[] activeManagers(Game city)` |  |
| 3731 | 4 | `private static boolean sameManagers(Object[] before, Object[] after)` |  |
| 3736 | 1 | **type** `private record StackRow(int id, long quantity, long construction, double progress, double materials, double...` |  |
| 3737 | 12 | `private static JsonObject stackState(Game city)` |  |
| 3751 | 46 | `private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception` | Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. |
| 3799 | 128 | `private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception` | Resource refusal is tested before the large real-payload probe can exhaust the harness heap. |
| 3929 | 77 | `private static void oldTownRegression() throws Exception` | Frozen native bytes replace thousands of repeated simulation months in this old-age regression. |
| 4008 | 13 | `private static void foldedCoverageChecks(HistorySave nativeHistory)` | Native folded width, expanded months and a real gap distinguish coverage from physical point count. |
| 4023 | 64 | `private static void largeHeaderPair(GameFiles files) throws Exception` | Compare the real native header against the old streaming DTO path on identical warmed input. |
| 4088 | 3 | `private static void inflateFixture(Path archive, Path target) throws IOException` |  |
| 4092 | 7 | `private static String fileHash(Path path) throws Exception` |  |
| 4100 | 4 | `private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception` |  |
| 4105 | 15 | `private static String historyDigest(HistorySave history) throws Exception` |  |
| 4122 | 35 | `private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected, Game running) thro...` | The native city stays loadable when only its optional sidecar has a real OS read failure. |
| 4159 | 50 | `private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. |
| 4211 | 54 | `private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception` | A backup repaired before the first write must supersede the damaged history's old protection digest. |
| 4267 | 84 | `private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception` | An optional compressed map must not allocate its expanded tail while a city is being restored. |
| 4352 | 14 | `private static byte[] compressedMapExpansion(int rawBytes) throws IOException` |  |
| 4368 | 16 | `private static void withUnreadableFile(Path path, Run action) throws Exception` | Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. |
| 4385 | 4 | `private static void requireReadFailure(Path path) throws IOException` |  |
| 4390 | 4 | `private static boolean fileReadFails(Path path)` |  |
| 4395 | 6 | `private static boolean audited(Game city)` |  |
| 4403 | 10 | `private static JsonObject figures(Game city)` | The game's own outstanding-principal getters supply both capture and load checks. |
| 4415 | 26 | `private static void capture(Path directory) throws Exception` | The publisher passes a new numeric format directory; every file uses CREATE_NEW. |
| 4442 | 15 | `private static JsonObject captureCity(Path directory, String age, Game city) throws Exception` |  |
| 4458 | 3 | `private static byte[] unzip(Path path) throws IOException` |  |
| 4461 | 3 | `private static void gzip(Path path, byte[] bytes) throws IOException` |  |
| 4464 | 3 | `private static String hash(byte[] bytes) throws Exception` |  |
| 4467 | 3 | `private static JsonObject object(byte[] bytes)` |  |
| 4470 | 1 | `private static byte[] bytes(JsonObject json)` |  |
| 4471 | 1 | **type** `private interface Action<T>` |  |
| 4471 | 1 | `T run() throws Exception` _(in SaveCompatibilityCheck.Action)_ |  |
| 4472 | 6 | `private static<T> T quiet(Action<T> action) throws Exception` |  |
| 4478 | 1 | **type** `private interface Run` |  |
| 4478 | 1 | `void run() throws Exception` _(in SaveCompatibilityCheck.Run)_ |  |
| 4479 | 3 | `private static boolean rejects(Run action) throws Exception` |  |

